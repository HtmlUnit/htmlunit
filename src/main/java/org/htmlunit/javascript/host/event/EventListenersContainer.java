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
package org.htmlunit.javascript.host.event;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.htmlunit.ScriptResult;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.NativeObject;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.html.HTMLDocument;
import org.htmlunit.javascript.host.html.HTMLElement;
import org.htmlunit.javascript.host.worker.DedicatedWorkerGlobalScope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Container for event listeners.
 *
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 * @author Atsushi Nakagawa
 */
public class EventListenersContainer implements Serializable {

    private static final Logger LOG = LoggerFactory.getLogger(EventListenersContainer.class);

    // Refactoring note: This seems ad-hoc. Shouldn't synchronization be orchestrated between
    // JS thread and main thread at a much higher layer?  Anyway, to preserve behaviour of prior
    // coding where 'synchronized' was used more explicitly, we're using a ConcurrentHashMap here
    // and using ConcurrentMap.compute() to mutate below so that mutations are atomic.  This for
    // example avoids the case where two concurrent addListener()s can result in either being lost.
    private final ConcurrentMap<String, TypeContainer> typeContainers_ = new ConcurrentHashMap<>();
    private final EventTarget jsNode_;

    /**
     * A registered listener (the 'event listener' struct of the DOM Standard); the identity of a
     * listener is the combination of the callback and the capture flag.
     */
    static final class ListenerEntry implements Serializable {
        private final Scriptable listener_;
        private final boolean capture_;
        private final boolean once_;
        private final boolean passive_;
        private volatile boolean removed_;

        ListenerEntry(final Scriptable listener, final boolean capture, final boolean once, final boolean passive) {
            listener_ = listener;
            capture_ = capture;
            once_ = once;
            passive_ = passive;
        }

        boolean matches(final Scriptable listener, final boolean capture) {
            return listener_ == listener && capture_ == capture;
        }

        /**
         * Returns the listener (callback).
         * @return the listener
         */
        Scriptable getListener() {
            return listener_;
        }

        /**
         * Returns the capture flag.
         * @return the capture flag
         */
        boolean isCapture() {
            return capture_;
        }

        /**
         * Returns the once flag.
         * @return the once flag
         */
        boolean isOnce() {
            return once_;
        }

        /**
         * Returns the passive flag.
         * @return the passive flag
         */
        boolean isPassive() {
            return passive_;
        }
    }

    private record TypeContainer(List<ListenerEntry> capturingListeners_, List<ListenerEntry> bubblingListeners_,
                                 List<ListenerEntry> atTargetListeners_, Function handler_) implements Serializable {
        static final TypeContainer EMPTY = new TypeContainer();

        // the position of the event handler (on... property) in the list of listeners
        private static final ListenerEntry EVENT_HANDLER_PLACEHOLDER = new ListenerEntry(null, false, false, false);

        TypeContainer() {
            this(Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), null);
        }

        List<ListenerEntry> getListeners(final int eventPhase) {
            return switch (eventPhase) {
                case Event.CAPTURING_PHASE -> capturingListeners_;
                case Event.AT_TARGET -> atTargetListeners_;
                case Event.BUBBLING_PHASE -> bubblingListeners_;
                default -> throw new UnsupportedOperationException("eventPhase: " + eventPhase);
            };
        }

        TypeContainer setPropertyHandler(final Function propertyHandler) {
            if (propertyHandler != null) {
                // If we already have a handler then the position of the existing
                // placeholder should not be changed so just change the handler
                if (handler_ != null) {
                    if (propertyHandler == handler_) {
                        return this;
                    }
                    return withPropertyHandler(propertyHandler);
                }

                // Insert the placeholder and set the handler
                return withPropertyHandler(propertyHandler).addListener(EVENT_HANDLER_PLACEHOLDER);
            }
            if (handler_ == null) {
                return this;
            }
            return removeListener(EVENT_HANDLER_PLACEHOLDER).withPropertyHandler(null);
        }

        private TypeContainer withPropertyHandler(final Function propertyHandler) {
            return new TypeContainer(capturingListeners_, bubblingListeners_, atTargetListeners_, propertyHandler);
        }

        private static ListenerEntry find(final List<ListenerEntry> listeners,
                final Scriptable listener, final boolean capture) {
            for (final ListenerEntry entry : listeners) {
                if (entry != EVENT_HANDLER_PLACEHOLDER && entry.matches(listener, capture)) {
                    return entry;
                }
            }
            return null;
        }

        ListenerEntry find(final Scriptable listener, final boolean capture) {
            return find(capture ? capturingListeners_ : bubblingListeners_, listener, capture);
        }

        TypeContainer addListener(final ListenerEntry entry) {
            final boolean capture = entry.isCapture();
            List<ListenerEntry> capturingListeners = capturingListeners_;
            List<ListenerEntry> bubblingListeners = bubblingListeners_;
            final List<ListenerEntry> listeners = capture ? capturingListeners : bubblingListeners;

            if (entry != EVENT_HANDLER_PLACEHOLDER && find(listeners, entry.getListener(), capture) != null) {
                return this;
            }

            List<ListenerEntry> newListeners = new ArrayList<>(listeners.size() + 1);
            newListeners.addAll(listeners);
            newListeners.add(entry);
            newListeners = Collections.unmodifiableList(newListeners);

            if (capture) {
                capturingListeners = newListeners;
            }
            else {
                bubblingListeners = newListeners;
            }

            List<ListenerEntry> atTargetListeners = new ArrayList<>(atTargetListeners_.size() + 1);
            atTargetListeners.addAll(atTargetListeners_);
            atTargetListeners.add(entry);
            atTargetListeners = Collections.unmodifiableList(atTargetListeners);

            return new TypeContainer(capturingListeners, bubblingListeners, atTargetListeners, handler_);
        }

        TypeContainer removeListener(final ListenerEntry entry) {
            List<ListenerEntry> capturingListeners = capturingListeners_;
            List<ListenerEntry> bubblingListeners = bubblingListeners_;
            final List<ListenerEntry> listeners = entry.isCapture() ? capturingListeners : bubblingListeners;

            final int idx = listeners.indexOf(entry);
            if (idx < 0) {
                return this;
            }
            // a dispatch in progress (iterating over the old list) skips removed listeners;
            // the placeholder of the event handler is shared, a removed handler is null
            if (entry != EVENT_HANDLER_PLACEHOLDER) {
                entry.removed_ = true;
            }

            List<ListenerEntry> newListeners = new ArrayList<>(listeners);
            newListeners.remove(idx);
            newListeners = Collections.unmodifiableList(newListeners);

            if (entry.isCapture()) {
                capturingListeners = newListeners;
            }
            else {
                bubblingListeners = newListeners;
            }

            List<ListenerEntry> atTargetListeners = new ArrayList<>(atTargetListeners_);
            atTargetListeners.remove(entry);
            atTargetListeners = Collections.unmodifiableList(atTargetListeners);

            return new TypeContainer(capturingListeners, bubblingListeners, atTargetListeners, handler_);
        }
    }

    /**
     * Creates a new container for the given event target node.
     *
     * @param jsNode the node
     */
    public EventListenersContainer(final EventTarget jsNode) {
        jsNode_ = jsNode;
    }

    /**
     * Adds an event listener (for the bubbling phase or the capture phase).
     *
     * @param type the event type to listen for (e.g. {@code "load"})
     * @param listener the event listener
     * @param useCapture if {@code true}, the listener is added for the capture phase
     * @return {@code true} if the listener was added; {@code false} if it was already registered
     */
    public boolean addEventListener(final String type, final Scriptable listener, final boolean useCapture) {
        return addEventListener(type, listener, useCapture, false, false) != null;
    }

    /**
     * Adds an event listener.
     *
     * @param type the event type to listen for (e.g. {@code "load"})
     * @param listener the event listener
     * @param useCapture if {@code true}, the listener is added for the capture phase
     * @param once if {@code true}, the listener is removed before it is invoked the first time
     * @param passive if {@code true}, preventDefault() has no effect while the listener runs
     * @return the added listener or {@code null} if the listener was already registered
     */
    ListenerEntry addEventListener(final String type, final Scriptable listener, final boolean useCapture,
            final boolean once, final boolean passive) {
        if (listener == null) {
            return null;
        }

        final ListenerEntry entry = new ListenerEntry(listener, useCapture, once, passive);
        final boolean[] added = {false};
        typeContainers_.compute(type.toLowerCase(Locale.ROOT), (k, container) -> {
            if (container == null) {
                container = TypeContainer.EMPTY;
            }
            final TypeContainer newContainer = container.addListener(entry);
            added[0] = newContainer != container;
            return newContainer;
        });

        if (!added[0]) {
            if (LOG.isDebugEnabled()) {
                LOG.debug(type + " listener already registered, skipping it (" + listener + ")");
            }
            return null;
        }
        return entry;
    }

    private TypeContainer getTypeContainer(final String type) {
        final String typeLC = type.toLowerCase(Locale.ROOT);
        return typeContainers_.getOrDefault(typeLC, TypeContainer.EMPTY);
    }

    /**
     * Returns the listeners for the given event type and capture mode
     * ({@code null} entries mark the position of the event handler property).
     *
     * @param eventType the event type
     * @param useCapture whether to return capture-phase listeners
     * @return the list of listeners (empty list if none)
     */
    public List<Scriptable> getListeners(final String eventType, final boolean useCapture) {
        final List<ListenerEntry> entries = getTypeContainer(eventType)
                .getListeners(useCapture ? Event.CAPTURING_PHASE : Event.BUBBLING_PHASE);
        final List<Scriptable> listeners = new ArrayList<>(entries.size());
        for (final ListenerEntry entry : entries) {
            listeners.add(entry.getListener());
        }
        return listeners;
    }

    /**
     * Removes an event listener.
     *
     * @param eventType the event type
     * @param listener the listener to remove
     * @param useCapture whether to remove from the capture phase
     */
    void removeEventListener(final String eventType, final Scriptable listener, final boolean useCapture) {
        if (listener == null) {
            return;
        }

        typeContainers_.computeIfPresent(eventType.toLowerCase(Locale.ROOT),
            (k, container) -> {
                final ListenerEntry entry = container.find(listener, useCapture);
                return entry == null ? container : container.removeListener(entry);
            });
    }

    /**
     * Removes exactly this registered listener (e.g. the one registered with an AbortSignal
     * that is aborted now); does nothing if it is already removed.
     *
     * @param eventType the event type
     * @param entry the registered listener
     */
    void removeEventListener(final String eventType, final ListenerEntry entry) {
        typeContainers_.computeIfPresent(eventType.toLowerCase(Locale.ROOT),
            (k, container) -> container.removeListener(entry));
    }

    /**
     * Sets the property handler for the given event type.
     *
     * @param eventType the event type (e.g. {@code "click"})
     * @param value the new handler, or {@code null} to remove it
     */
    public void setEventHandler(final String eventType, final Object value) {
        final Function handler;

        // Otherwise, ignore silently.
        if (JavaScriptEngine.isUndefined(value) || !(value instanceof Function)) {
            handler = null;
        }
        else {
            handler = (Function) value;
        }

        typeContainers_.compute(eventType.toLowerCase(Locale.ROOT), (k, container) -> {
            if (container == null) {
                container = TypeContainer.EMPTY;
            }
            return container.setPropertyHandler(handler);
        });
    }

    /**
     * Executes the listeners registered for the given phase.
     *
     * @param eventPhase selects the listeners: only the capturing ones ({@link Event#CAPTURING_PHASE}),
     *        only the others ({@link Event#BUBBLING_PHASE}), or all in the order they are registered
     *        ({@link Event#AT_TARGET}); this is not always the phase of the event
     * @param event the event
     * @param args the arguments
     */
    private void executeEventListeners(final int eventPhase, final Event event, final Object[] args) {
        final DomNode node = jsNode_.getDomNodeOrNull();
        // already stopped before the dispatch
        if (event.isImmediatePropagationStopped()) {
            return;
        }

        // some event don't apply on all kind of nodes, for instance "blur"
        if (node != null && !node.handles(event)) {
            return;
        }

        final TypeContainer container = getTypeContainer(event.getType());
        final List<ListenerEntry> listeners = container.getListeners(eventPhase);
        if (!listeners.isEmpty()) {
            event.setCurrentTarget(jsNode_);

            HtmlPage page;
            if (jsNode_ instanceof Window) {
                page = (HtmlPage) jsNode_.getDomNodeOrDie();
            }
            else {
                final Scriptable scriptableObj = HtmlUnitScriptable.getScopeObject(jsNode_.getParentScope());

                if (scriptableObj instanceof Window window) {
                    page = (HtmlPage) window.getDomNodeOrDie();
                }
                else if (scriptableObj instanceof HTMLDocument document) {
                    page = document.getPage();
                }
                else if (scriptableObj instanceof DedicatedWorkerGlobalScope worker) {
                    // the listeners of the objects of a worker run in the page of the window that created it
                    page = (HtmlPage) worker.getOwningWindow().getDomNodeOrDie();
                }
                else if (scriptableObj != null) {
                    page = ((HTMLElement) scriptableObj).getDomNodeOrDie().getHtmlPageOrNull();
                }
                else {
                    throw new IllegalStateException("No scope for the event target " + jsNode_.getClassName());
                }
            }

            if (page != null && page.getEnclosingWindow() == null) {
                // the document has no window (e.g. created by DOMParser), the listeners run in the
                // page of the script that created the document
                page = (HtmlPage) jsNode_.getWindow().getDomNodeOrDie();
            }

            // no need for a copy, listeners are copy on write
            for (final ListenerEntry entry : listeners) {
                // removed while dispatching
                if (entry.removed_) {
                    continue;
                }

                Scriptable listener = entry.getListener();
                boolean isPropertyHandler = false;
                if (entry == TypeContainer.EVENT_HANDLER_PLACEHOLDER) {
                    listener = container.handler_;
                    isPropertyHandler = true;
                }
                else if (entry.isOnce()) {
                    // removed before it is invoked
                    removeEventListener(event.getType(), entry);
                }
                Function function = null;
                Scriptable thisObject = null;
                if (listener instanceof Function function2) {
                    function = function2;
                    thisObject = jsNode_;
                }
                else if (listener instanceof NativeObject) {
                    final Object handleEvent = ScriptableObject.getProperty(listener, "handleEvent");
                    if (handleEvent instanceof Function function1) {
                        function = function1;
                        thisObject = listener;
                    }
                }
                if (function != null) {
                    // HTML Standard: the onerror handler of the global object (OnErrorEventHandler) is called
                    // with message, source, lineno, colno and error; returning true cancels the event
                    final boolean isOnErrorEventHandler = isPropertyHandler
                            && event instanceof ErrorEvent && jsNode_ instanceof Window;
                    final Object[] functionArgs = isOnErrorEventHandler
                            ? ((ErrorEvent) event).getOnErrorHandlerArgs()
                            : args;
                    final ScriptResult result;
                    if (entry.isPassive()) {
                        event.setInPassiveListener(true);
                        try {
                            result = page.executeJavaScriptFunction(function, thisObject, functionArgs, node);
                        }
                        finally {
                            event.setInPassiveListener(false);
                        }
                    }
                    else {
                        result = page.executeJavaScriptFunction(function, thisObject, functionArgs, node);
                    }
                    // Return value is only honored for property handlers (Tested in Chrome/FF/IE11)
                    if (isPropertyHandler && !ScriptResult.isUndefined(result)) {
                        if (isOnErrorEventHandler) {
                            if (Boolean.TRUE.equals(result.getJavaScriptResult())) {
                                event.preventDefault();
                            }
                        }
                        else {
                            event.handlePropertyHandlerReturnValue(result.getJavaScriptResult());
                        }
                    }
                }
                if (event.isImmediatePropagationStopped()) {
                    return;
                }
            }
        }
    }

    /**
     * Executes bubbling listeners for the given event.
     *
     * @param event the event
     * @param args the arguments
     */
    public void executeBubblingListeners(final Event event, final Object[] args) {
        executeEventListeners(Event.BUBBLING_PHASE, event, args);
    }

    /**
     * Executes capturing listeners for the given event.
     *
     * @param event the event
     * @param args the arguments
     */
    public void executeCapturingListeners(final Event event, final Object[] args) {
        executeEventListeners(Event.CAPTURING_PHASE, event, args);
    }

    /**
     * Executes the listeners for events targeting this node (non-propagation phase); first the capturing
     * listeners and then, if the propagation is not stopped, all others. The listeners to execute are determined
     * for each of the two steps separately; a capturing listener is able to add or remove the others.
     *
     * @param event the event
     * @param args the arguments
     * @see <a href="https://dom.spec.whatwg.org/#concept-event-dispatch">DOM Standard - dispatch</a>
     */
    public void executeAtTargetListeners(final Event event, final Object[] args) {
        if (jsNode_.isListenerRegistrationOrderUsed()) {
            executeEventListeners(Event.AT_TARGET, event, args);
            return;
        }

        executeEventListeners(Event.CAPTURING_PHASE, event, args);
        if (!event.isPropagationStopped()) {
            executeEventListeners(Event.BUBBLING_PHASE, event, args);
        }
    }

    /**
     * Returns the event handler function for the given event type.
     *
     * @param eventType the event type (e.g. {@code "click"})
     * @return the handler function, or {@code null} if not set
     */
    public Function getEventHandler(final String eventType) {
        return getTypeContainer(eventType).handler_;
    }

    /**
     * Returns whether there are any event listeners registered for the given event type.
     *
     * @param eventType the event type (e.g. {@code "click"})
     * @return {@code true} if there are any listeners, {@code false} otherwise
     */
    boolean hasEventListeners(final String eventType) {
        return !getTypeContainer(eventType).atTargetListeners_.isEmpty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[node=" + jsNode_ + " handlers=" + typeContainers_.keySet() + "]";
    }
}
