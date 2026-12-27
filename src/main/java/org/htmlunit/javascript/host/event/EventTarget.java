/*
 * Copyright (c) 2002-2026 Gargoyle Software Inc.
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

import static org.htmlunit.BrowserVersionFeatures.EVENT_LISTENER_SIGNAL_REMOVES_BY_CALLBACK;
import static org.htmlunit.BrowserVersionFeatures.EVENT_NON_NODE_LISTENERS_IN_REGISTRATION_ORDER;
import static org.htmlunit.BrowserVersionFeatures.EVENT_TOUCH_LISTENER_PASSIVE_BY_DEFAULT;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.htmlunit.BrowserVersion;
import org.htmlunit.Page;
import org.htmlunit.ScriptResult;
import org.htmlunit.SgmlPage;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlLabel;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.abort.AbortSignal;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.dom.Document;
import org.htmlunit.javascript.host.dom.Node;

/**
 * JavaScript host object for {@code EventTarget}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Atsushi Nakagawa
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/EventTarget">MDN Documentation</a>
 */
@JsxClass
public class EventTarget extends HtmlUnitScriptable {

    private EventListenersContainer eventListenersContainer_;

    /**
     * Creates an instance of this object.
     */
    @JsxConstructor
    public void jsConstructor() {
        // nothing to do
    }

    /**
     * Registers an event listener on this event target.
     *
     * @param type the event type to listen for (e.g. {@code "click"})
     * @param listener the event listener
     * @param options the options; a boolean (useCapture) or an object with the (optional)
     *        properties {@code capture}, {@code once}, {@code passive} and {@code signal}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/EventTarget/addEventListener">MDN Documentation</a>
     * @see <a href="https://dom.spec.whatwg.org/#dom-eventtarget-addeventlistener">DOM Standard</a>
     */
    @JsxFunction
    public void addEventListener(final String type, final Scriptable listener, final Object options) {
        boolean capture = false;
        boolean once = false;
        Boolean passive = null;
        AbortSignal signal = null;

        if (options instanceof Scriptable optionsObject && !JavaScriptEngine.isUndefined(options)) {
            // the members of the dictionary are read in lexicographic order
            capture = JavaScriptEngine.toBoolean(getOption(optionsObject, "capture"));
            once = JavaScriptEngine.toBoolean(getOption(optionsObject, "once"));

            final Object passiveValue = getOption(optionsObject, "passive");
            if (!JavaScriptEngine.isUndefined(passiveValue)) {
                passive = JavaScriptEngine.toBoolean(passiveValue);
            }

            final Object signalValue = getOption(optionsObject, "signal");
            if (!JavaScriptEngine.isUndefined(signalValue)) {
                if (!(signalValue instanceof AbortSignal abortSignal)) {
                    throw JavaScriptEngine.typeError("Failed to execute 'addEventListener' on 'EventTarget': "
                            + "Failed to read the 'signal' property from 'AddEventListenerOptions': "
                            + "Failed to convert value to 'AbortSignal'.");
                }
                signal = abortSignal;
            }
        }
        else {
            capture = JavaScriptEngine.toBoolean(options);
        }

        // a listener registered with an aborted signal is not added
        if (signal != null && signal.isAborted()) {
            return;
        }

        if (passive == null) {
            passive = isPassiveByDefault(type);
        }

        final EventListenersContainer container = getEventListenersContainer();
        final EventListenersContainer.ListenerEntry entry =
                container.addEventListener(type, listener, capture, once, passive.booleanValue());
        if (entry != null && signal != null) {
            if (getBrowserVersion().hasFeature(EVENT_LISTENER_SIGNAL_REMOVES_BY_CALLBACK)) {
                final boolean useCapture = capture;
                signal.addAbortAlgorithm(() -> container.removeEventListener(type, listener, useCapture));
            }
            else {
                signal.addAbortAlgorithm(() -> container.removeEventListener(type, entry));
            }
        }
    }

    /**
     * Returns the value of the given member of the options dictionary ({@code undefined} if missing).
     */
    private static Object getOption(final Scriptable options, final String name) {
        final Object value = ScriptableObject.getProperty(options, name);
        if (value == Scriptable.NOT_FOUND) {
            return JavaScriptEngine.UNDEFINED;
        }
        return value;
    }

    /**
     * The default passive value of the DOM Standard: {@code true} for wheel and mousewheel
     * (and in Chrome/Edge touchstart and touchmove) listeners of the window, the document, the document
     * element and the body.
     */
    private boolean isPassiveByDefault(final String type) {
        final boolean touch = "touchstart".equals(type) || "touchmove".equals(type);
        if (touch) {
            if (!getBrowserVersion().hasFeature(EVENT_TOUCH_LISTENER_PASSIVE_BY_DEFAULT)) {
                return false;
            }
        }
        else if (!"wheel".equals(type) && !"mousewheel".equals(type)) {
            return false;
        }
        if (this instanceof Window || this instanceof Document) {
            return true;
        }
        final DomNode node = getDomNodeOrNull();
        if (node == null) {
            return false;
        }
        final Page page = node.getPage();
        if (page instanceof SgmlPage sgmlPage) {
            final DomElement documentElement = sgmlPage.getDocumentElement();
            if (node == documentElement) {
                return true;
            }
            if (page instanceof HtmlPage htmlPage && node == htmlPage.getBody()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the container for event listeners, creating it if necessary.
     *
     * @return the event listeners container
     */
    public final EventListenersContainer getEventListenersContainer() {
        if (eventListenersContainer_ == null) {
            eventListenersContainer_ = new EventListenersContainer(this);
        }
        return eventListenersContainer_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Removes all event listeners and event handlers of this event target
     * (e.g. done by document.open()).
     */
    public void removeAllEventListeners() {
        eventListenersContainer_ = null;
    }

    /**
     * Returns whether the listeners of this target are called in the order they are registered; the capture flag
     * and {@link Event#stopPropagation()} have no effect. Chrome and Edge do this for all targets that are not a
     * node; the DOM Standard makes no difference, the capturing listeners are always called first.
     *
     * @return {@code true} if the listeners are called in the order they are registered
     */
    boolean isListenerRegistrationOrderUsed() {
        if (this instanceof Node) {
            return false;
        }

        // null if e.g. the window is already closed
        final BrowserVersion browserVersion = getBrowserVersion();
        return browserVersion != null && browserVersion.hasFeature(EVENT_NON_NODE_LISTENERS_IN_REGISTRATION_ORDER);
    }

    /**
     * Executes the event on this object only (needed for instance for {@code onload} on {@code (i)frame} tags).
     *
     * @param event the event to execute
     * @see #fireEvent(Event)
     */
    public void executeEventLocally(final Event event) {
        final EventListenersContainer eventListenersContainer = getEventListenersContainer();
        final Window window = getWindowIfAvailable();
        final Object[] args = {event};

        final Event previousEvent = window == null ? null : window.getCurrentEvent();
        if (window != null) {
            window.setCurrentEvent(event);
        }
        try {
            event.setEventPhase(Event.AT_TARGET);
            event.setPropagationPath(List.of(this));
            if (!event.isPropagationStopped() || isListenerRegistrationOrderUsed()) {
                eventListenersContainer.executeAtTargetListeners(event, args);
            }
        }
        finally {
            event.endDispatch();
            if (!isListenerRegistrationOrderUsed()) {
                event.resetPropagationFlags();
            }
            if (window != null) {
                window.setCurrentEvent(previousEvent); // reset event
            }
        }
    }

    /**
     * Returns the window of this object; {@code null} for objects of a worker.
     *
     * @return the window or {@code null}
     */
    private Window getWindowIfAvailable() {
        if (getWindowOrWorkerGlobalScope(this) instanceof Window window) {
            return window;
        }
        return null;
    }

    /**
     * Fires the event on this node with capturing and bubbling phases.
     *
     * @param event the event to fire
     * @return the script result
     */
    public ScriptResult fireEvent(final Event event) {
        // null inside of workers
        final Window window = getWindowIfAvailable();

        event.startFire();
        final Event previousEvent = window == null ? null : window.getCurrentEvent();
        if (window != null) {
            window.setCurrentEvent(event);
        }

        try {
            if (event.isPropagationStopped() && !isListenerRegistrationOrderUsed()) {
                // stopped before the dispatch
                return new ScriptResult(null);
            }

            // These can be null if we aren't tied to a DOM node
            final DomNode ourNode = getDomNodeOrNull();
            final DomNode ourParentNode = (ourNode != null) ? ourNode.getParentNode() : null;

            // Determine the propagation path which is fixed here and not affected by
            // DOM tree modification from intermediate listeners (tested in Chrome)
            final List<EventTarget> propagationPath = new ArrayList<>();

            // We're added to the propagation path first
            propagationPath.add(this);

            // Then add all our parents if we have any (pure JS object such as XMLHttpRequest
            // and MessagePort, etc. will not have any parents)
            for (DomNode parent = ourParentNode; parent != null; parent = parent.getParentNode()) {
                // scroll does not bubble into the document/window
                if (Event.TYPE_SCROLL.equals(event.getType()) && parent instanceof Page) {
                    break;
                }

                propagationPath.add(parent.getScriptableObject());
            }

            // The load event has some unnatural behavior that we need to handle specially
            // The load event for other elements target that element but path only
            // up to Document and not Window, so do nothing here
            // (see Note in https://www.w3.org/TR/DOM-Level-3-Events/#event-type-load)
            if (!Event.TYPE_LOAD.equals(event.getType())) {
                // Add Window if the propagation path reached Document
                if (window != null && propagationPath.get(propagationPath.size() - 1) instanceof Document) {
                    propagationPath.add(window);
                }
            }

            event.setPropagationPath(propagationPath);

            // capturing phase
            event.setEventPhase(Event.CAPTURING_PHASE);

            for (int i = propagationPath.size() - 1; i >= 1; i--) {
                final EventTarget jsNode = propagationPath.get(i);
                final EventListenersContainer elc = jsNode.eventListenersContainer_;
                if (elc != null) {
                    elc.executeCapturingListeners(event, new Object[] {event});
                    if (event.isPropagationStopped()) {
                        return new ScriptResult(null);
                    }
                }
            }

            // at target phase
            event.setEventPhase(Event.AT_TARGET);

            if (!propagationPath.isEmpty()) {
                // Note: This element is not always the same as event.getTarget():
                // e.g. the 'load' event targets Document but "at target" is on Window.
                final EventTarget jsNode = propagationPath.get(0);
                final EventListenersContainer elc = jsNode.eventListenersContainer_;
                if (elc != null) {
                    elc.executeAtTargetListeners(event, new Object[] {event});
                    if (event.isPropagationStopped()) {
                        return new ScriptResult(null);
                    }
                }
            }

            // bubbling phase
            if (event.isBubbles()) {
                // This belongs here inside the block because events that don't bubble never set
                // eventPhase = 3 (tested in Chrome)
                event.setEventPhase(Event.BUBBLING_PHASE);

                final int size = propagationPath.size();
                for (int i = 1; i < size; i++) {
                    final EventTarget jsNode = propagationPath.get(i);
                    final EventListenersContainer elc = jsNode.eventListenersContainer_;
                    if (elc != null) {
                        elc.executeBubblingListeners(event, new Object[] {event});
                        if (event.isPropagationStopped()) {
                            return new ScriptResult(null);
                        }
                    }
                }
            }

            HtmlLabel label = null;
            if (event.processLabelAfterBubbling()) {
                for (DomNode parent = ourParentNode; parent != null; parent = parent.getParentNode()) {
                    if (parent instanceof HtmlLabel htmlLabel) {
                        label = htmlLabel;
                        break;
                    }
                }
            }

            if (label != null) {
                final HtmlElement element = label.getLabeledElement();
                if (element != null && element != getDomNodeOrNull()) {
                    try {
                        element.click(event.isShiftKey(), event.isCtrlKey(), event.isAltKey(),
                                        false, true, true, true, true);
                    }
                    catch (final IOException ignored) {
                        // ignore for now
                    }
                }
            }

        }
        finally {
            event.endDispatch();
            if (!isListenerRegistrationOrderUsed()) {
                event.resetPropagationFlags();
            }
            event.endFire();
            if (window != null) {
                window.setCurrentEvent(previousEvent); // reset event
            }
        }

        return new ScriptResult(null);
    }

    /**
     * Returns whether there are any event handlers for the specified event name.
     *
     * @param eventName the event name (e.g. {@code "onclick"})
     * @return {@code true} if there are any event handlers, {@code false} otherwise
     */
    public boolean hasEventHandlers(final String eventName) {
        if (eventListenersContainer_ == null) {
            return false;
        }
        return eventListenersContainer_.hasEventListeners(StringUtils.substring(eventName, 2));
    }

    /**
     * Returns the specified event handler function.
     *
     * @param eventType the event type (e.g. {@code "click"})
     * @return the handler function, or {@code null} if not set
     */
    public Function getEventHandler(final String eventType) {
        if (eventListenersContainer_ == null) {
            return null;
        }
        return eventListenersContainer_.getEventHandler(eventType);
    }

    /**
     * Dispatches an event into the event system.
     *
     * @param event the event to be dispatched
     * @return {@code false} if at least one of the event handlers called {@code preventDefault()};
     *         {@code true} otherwise
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/EventTarget/dispatchEvent">MDN Documentation</a>
     */
    @JsxFunction
    public boolean dispatchEvent(final Event event) {
        if (event == null) {
            throw JavaScriptEngine.typeError("Failed to execute 'dispatchEvent' on 'EventTarget': "
                    + "parameter 1 is not of type 'Event'.");
        }
        if (event.isDispatched() || !event.isInitialized()) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "Failed to execute 'dispatchEvent' on 'EventTarget': "
                    + (event.isDispatched() ? "The event is already being dispatched."
                            : "The event provided is uninitialized."),
                    DOMException.INVALID_STATE_ERR);
        }

        // DOM Standard: an event dispatched by a script is not trusted
        event.setIsTrusted(false);
        event.setTarget(this);

        ScriptResult result = null;
        final DomNode domNode = getDomNodeOrNull();
        if (MouseEvent.TYPE_CLICK.equals(event.getType()) && (domNode instanceof DomElement element)) {
            try {
                element.click(event, event.isShiftKey(), event.isCtrlKey(), event.isAltKey(), true);
            }
            catch (final IOException e) {
                throw JavaScriptEngine.reportRuntimeError("Error calling click(): " + e.getMessage(), e);
            }
        }
        else {
            result = fireEvent(event);
        }
        return !event.isAborted(result);
    }

    /**
     * Removes a previously registered event listener from this event target.
     *
     * @param type the event type (e.g. {@code "click"})
     * @param listener the listener to remove
     * @param options a boolean (useCapture) or an object with the (optional) property {@code capture}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/EventTarget/removeEventListener">MDN Documentation</a>
     */
    @JsxFunction
    public void removeEventListener(final String type, final Scriptable listener, final Object options) {
        final boolean capture;
        if (options instanceof Scriptable optionsObject && !JavaScriptEngine.isUndefined(options)) {
            capture = JavaScriptEngine.toBoolean(getOption(optionsObject, "capture"));
        }
        else {
            capture = JavaScriptEngine.toBoolean(options);
        }

        if (eventListenersContainer_ == null) {
            return;
        }
        eventListenersContainer_.removeEventListener(type, listener, capture);
    }

    /**
     * Defines an event handler (or any other object) for the given event name.
     *
     * @param eventName the event name (e.g. {@code "click"})
     * @param value the handler ({@code null} to reset it)
     */
    public void setEventHandler(final String eventName, final Object value) {
        if (isEventHandlerOnWindow()) {
            final DomNode node = getDomNodeOrNull();
            if (node != null && node.getPage().getEnclosingWindow() == null) {
                // the document has no window (e.g. created by DOMParser)
                return;
            }
            getWindow().getEventListenersContainer().setEventHandler(eventName, value);
            return;
        }
        getEventListenersContainer().setEventHandler(eventName, value);
    }

    /**
     * Returns whether the event handler property should be set at the window level.
     *
     * @return {@code true} if the event handler should be set at window level
     */
    protected boolean isEventHandlerOnWindow() {
        return false;
    }

    /**
     * Clears the event listener container.
     */
    protected void clearEventListenersContainer() {
        eventListenersContainer_ = null;
    }
}
