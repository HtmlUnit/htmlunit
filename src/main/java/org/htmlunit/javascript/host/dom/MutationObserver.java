/*
 * Copyright (c) 2002-2027 Gargoyle Software Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.htmlunit.javascript.host.dom;

import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicLong;

import org.htmlunit.ScriptException;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.NativeArray;
import org.htmlunit.corejs.javascript.NativeObject;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.CharacterDataChangeEvent;
import org.htmlunit.html.CharacterDataChangeListener;
import org.htmlunit.html.HtmlAttributeChangeEvent;
import org.htmlunit.html.HtmlAttributeChangeListener;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.PostponedAction;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxConstructorAlias;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.host.Window;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A JavaScript object for {@code MutationObserver}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Atsushi Nakagawa
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MutationObserver">MDN Documentation</a>
 */
@JsxClass
public class MutationObserver extends HtmlUnitScriptable implements HtmlAttributeChangeListener,
        CharacterDataChangeListener {

    private static final Logger LOG = LoggerFactory.getLogger(MutationObserver.class);

    /** Key used to store the observers waiting for the microtask at the context. */
    private static final String KEY_PENDING_OBSERVERS = "pendingMutationObservers";

    private static final AtomicLong CREATION_COUNTER = new AtomicLong();

    private Function function_;
    private Node node_;
    private boolean attributes_;
    private boolean attributeOldValue_;
    private NativeArray attributeFilter_;
    private boolean characterData_;
    private boolean characterDataOldValue_;
    private boolean subtree_;

    /** The records not delivered so far. */
    private final List<MutationRecord> records_ = new ArrayList<>();

    /** The browsers are calling the observers in the order of their creation. */
    private final long creationOrder_ = CREATION_COUNTER.getAndIncrement();

    /**
     * Creates an instance.
     * @param callback the function to observe
     */
    @JsxConstructor(requiredArguments = 1)
    @JsxConstructorAlias(value = {CHROME, EDGE}, alias = "WebKitMutationObserver")
    public void jsConstructor(final Object callback) {
        if (!(callback instanceof Function function)) {
            throw JavaScriptEngine.typeError(
                    "Failed to construct 'MutationObserver': parameter 1 is not of type 'Function'.");
        }
        function_ = function;
    }

    /**
     * Registers the {@link MutationObserver} instance to receive notifications of DOM mutations on the specified node.
     * @param node the node
     * @param options the options
     */
    @JsxFunction(length = 1)
    public void observe(final Node node, final NativeObject options) {
        if (node == null) {
            throw JavaScriptEngine.typeError("Node is undefined");
        }
        if (options == null) {
            throw JavaScriptEngine.typeError("Options is undefined");
        }

        node_ = node;
        attributes_ = Boolean.TRUE.equals(options.get("attributes"));
        attributeOldValue_ = Boolean.TRUE.equals(options.get("attributeOldValue"));
        characterData_ = Boolean.TRUE.equals(options.get("characterData"));
        characterDataOldValue_ = Boolean.TRUE.equals(options.get("characterDataOldValue"));
        subtree_ = Boolean.TRUE.equals(options.get("subtree"));
        attributeFilter_ = (NativeArray) options.get("attributeFilter");

        final boolean childList = Boolean.TRUE.equals(options.get("childList"));

        if (!attributes_ && !childList && !characterData_) {
            throw JavaScriptEngine.typeError("One of childList, attributes, or characterData must be set");
        }

        if (attributes_ && node_.getDomNodeOrDie() instanceof HtmlElement) {
            ((HtmlElement) node_.getDomNodeOrDie()).addHtmlAttributeChangeListener(this);
        }
        if (characterData_) {
            node.getDomNodeOrDie().addCharacterDataChangeListener(this);
        }
    }

    /**
     * Stops the MutationObserver instance from receiving notifications of DOM mutations.
     */
    @JsxFunction
    public void disconnect() {
        if (attributes_ && node_.getDomNodeOrDie() instanceof HtmlElement) {
            ((HtmlElement) node_.getDomNodeOrDie()).removeHtmlAttributeChangeListener(this);
        }
        if (characterData_) {
            node_.getDomNodeOrDie().removeCharacterDataChangeListener(this);
        }
        records_.clear();
    }

    /**
     * Empties the MutationObserver instance's record queue and returns what was in there. The callback
     * is not called for these records.
     * @return a {@link NativeArray} of {@link MutationRecord}s
     */
    @JsxFunction
    public Scriptable takeRecords() {
        final Scriptable records = JavaScriptEngine.newArray(getParentScope(), records_.toArray());
        records_.clear();
        return records;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void characterDataChanged(final CharacterDataChangeEvent event) {
        final HtmlUnitScriptable target = event.getCharacterData().getScriptableObject();
        if (subtree_ || target == node_) {
            final MutationRecord mutationRecord = new MutationRecord();
            final VarScope scope = getParentScope();
            mutationRecord.setParentScope(scope);
            mutationRecord.setPrototype(getPrototype(mutationRecord.getClass()));

            mutationRecord.setType("characterData");
            mutationRecord.setTarget(target);
            if (characterDataOldValue_) {
                mutationRecord.setOldValue(event.getOldValue());
            }

            queueRecord(mutationRecord);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void attributeAdded(final HtmlAttributeChangeEvent event) {
        attributeChanged(event, false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void attributeRemoved(final HtmlAttributeChangeEvent event) {
        attributeChanged(event, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void attributeReplaced(final HtmlAttributeChangeEvent event) {
        attributeChanged(event, true);
    }

    private void attributeChanged(final HtmlAttributeChangeEvent event, final boolean includeOldValue) {
        final HtmlElement target = event.getHtmlElement();
        if (subtree_ || target == node_.getDomNodeOrDie()) {
            final String attributeName = event.getName();
            if (attributeFilter_ == null || attributeFilter_.contains(attributeName)) {
                final MutationRecord mutationRecord = new MutationRecord();
                final VarScope scope = getParentScope();
                mutationRecord.setParentScope(scope);
                mutationRecord.setPrototype(getPrototype(mutationRecord.getClass()));

                mutationRecord.setAttributeName(attributeName);
                mutationRecord.setType("attributes");
                mutationRecord.setTarget(target.getScriptableObject());
                if (includeOldValue && attributeOldValue_) {
                    mutationRecord.setOldValue(event.getValue());
                }

                queueRecord(mutationRecord);
            }
        }
    }

    /**
     * Queues the record; all the records queued until the running script is done are delivered with one call
     * of the callback.
     *
     * @see <a href="https://dom.spec.whatwg.org/#queue-a-mutation-observer-compound-microtask">DOM Standard -
     *     queue a mutation observer microtask</a>
     */
    private void queueRecord(final MutationRecord mutationRecord) {
        records_.add(mutationRecord);

        final Context cx = Context.getCurrentContext();
        if (cx == null) {
            // changed from outside (e.g. by the user); there is no script and therefore no microtask checkpoint
            if (records_.size() == 1) {
                final Window window = getWindow();
                final HtmlPage owningPage = (HtmlPage) window.getDocument().getPage();
                getJavaScriptEngine(window).addPostponedAction(
                        new PostponedAction(owningPage, "MutationObserver.deliverRecords") {
                            @Override
                            public void execute() {
                                deliverRecords();
                            }
                        });
            }
            return;
        }

        @SuppressWarnings("unchecked")
        Set<MutationObserver> pending = (Set<MutationObserver>) cx.getThreadLocal(KEY_PENDING_OBSERVERS);
        if (pending == null) {
            pending = new TreeSet<>(Comparator.comparingLong(observer -> observer.creationOrder_));
            cx.putThreadLocal(KEY_PENDING_OBSERVERS, pending);
            JavaScriptEngine.enqueueMicrotask(cx, () -> notifyObservers(cx));
        }
        pending.add(this);
    }

    private static void notifyObservers(final Context cx) {
        @SuppressWarnings("unchecked")
        final Set<MutationObserver> pending = (Set<MutationObserver>) cx.getThreadLocal(KEY_PENDING_OBSERVERS);
        // changes done by the callbacks are delivered by the next microtask
        cx.removeThreadLocal(KEY_PENDING_OBSERVERS);

        for (final MutationObserver observer : pending) {
            observer.deliverRecords();
        }
    }

    private void deliverRecords() {
        if (records_.isEmpty()) {
            return;
        }

        final Window window = getWindow();
        final HtmlPage owningPage = (HtmlPage) window.getDocument().getPage();
        final VarScope scope = getParentScope();
        final Scriptable records = takeRecords();
        try {
            getJavaScriptEngine(window).callFunction(owningPage, function_, scope, this, new Object[] {records, this});
        }
        catch (final ScriptException e) {
            // already reported; this must not prevent the other observers from being called
            if (LOG.isDebugEnabled()) {
                LOG.debug("Exception in the callback of a MutationObserver", e);
            }
        }
    }

    private static JavaScriptEngine getJavaScriptEngine(final Window window) {
        return (JavaScriptEngine) window.getWebWindow().getWebClient().getJavaScriptEngine();
    }
}
