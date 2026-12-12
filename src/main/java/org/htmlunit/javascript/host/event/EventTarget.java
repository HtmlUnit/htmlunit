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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.htmlunit.Page;
import org.htmlunit.ScriptResult;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomShadowRoot;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlLabel;
import org.htmlunit.html.HtmlSlot;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.dom.Document;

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
     * @param useCapture if {@code true}, indicates that the listener should be added for the capture phase
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/EventTarget/addEventListener">MDN Documentation</a>
     */
    @JsxFunction
    public void addEventListener(final String type, final Scriptable listener, final boolean useCapture) {
        getEventListenersContainer().addEventListener(type, listener, useCapture);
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
            eventListenersContainer.executeAtTargetListeners(event, args);
        }
        finally {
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

        // the target before the dispatch; inside of shadow trees the target is changed (retargeted)
        final EventTarget originalTarget = event.getTarget() instanceof EventTarget et ? et : this;
        boolean shadowTreeInvolved = false;
        List<DomNode> pathNodes = null;

        try {
            // These can be null if we aren't tied to a DOM node
            final DomNode ourNode = getDomNodeOrNull();
            final DomNode ourParentNode = (ourNode != null) ? ourNode.getParentNode() : null;

            // Determine the propagation path which is fixed here and not affected by
            // DOM tree modification from intermediate listeners (tested in Chrome)
            final List<EventTarget> propagationPath = new ArrayList<>();
            pathNodes = new ArrayList<>();
            final List<Boolean> rootOfClosedTree = new ArrayList<>();
            final List<Boolean> slotInClosedTree = new ArrayList<>();

            // We're added to the propagation path first
            propagationPath.add(this);
            pathNodes.add(ourNode);
            rootOfClosedTree.add(ourNode instanceof DomShadowRoot root && root.isClosed());
            slotInClosedTree.add(Boolean.FALSE);
            if (ourNode instanceof DomShadowRoot) {
                shadowTreeInvolved = true;
            }

            // Then add all our parents if we have any (pure JS object such as XMLHttpRequest
            // and MessagePort, etc. will not have any parents)
            final DomNode ourRoot = ourNode == null ? null : ourNode.getRootNode(false);
            DomNode current = ourNode;
            while (current != null) {
                // get the parent
                final DomNode parent;
                boolean isSlotInClosedTree = false;
                final HtmlSlot slot = current.getAssignedSlot(false);
                if (slot != null) {
                    // an assigned slottable propagates to the slot
                    parent = slot;
                    isSlotInClosedTree = slot.getRootNode(false) instanceof DomShadowRoot root && root.isClosed();
                    shadowTreeInvolved = true;
                }
                else if (current instanceof DomShadowRoot shadowRoot) {
                    // a not composed event does not leave the shadow tree of the target
                    shadowTreeInvolved = true;
                    parent = !event.isComposed() && shadowRoot == ourRoot ? null : shadowRoot.getHost();
                }
                else {
                    parent = current.getParentNode();
                }

                if (parent == null) {
                    break;
                }

                // scroll does not bubble into the document/window
                if (Event.TYPE_SCROLL.equals(event.getType()) && parent instanceof Page) {
                    break;
                }

                propagationPath.add(parent.getScriptableObject());
                pathNodes.add(parent);
                rootOfClosedTree.add(parent instanceof DomShadowRoot root && root.isClosed());
                slotInClosedTree.add(isSlotInClosedTree);
                current = parent;
            }

            // The load event has some unnatural behavior that we need to handle specially
            // The load event for other elements target that element but path only
            // up to Document and not Window, so do nothing here
            // (see Note in https://www.w3.org/TR/DOM-Level-3-Events/#event-type-load)
            if (!Event.TYPE_LOAD.equals(event.getType())) {
                // Add Window if the propagation path reached Document
                if (window != null && propagationPath.get(propagationPath.size() - 1) instanceof Document) {
                    propagationPath.add(window);
                    // the target is retargeted against the document
                    pathNodes.add(pathNodes.get(pathNodes.size() - 1));
                    rootOfClosedTree.add(Boolean.FALSE);
                    slotInClosedTree.add(Boolean.FALSE);
                }
            }

            final int size = propagationPath.size();
            final boolean[] rootOfClosedTreeArray = new boolean[size];
            final boolean[] slotInClosedTreeArray = new boolean[size];
            for (int i = 0; i < size; i++) {
                rootOfClosedTreeArray[i] = rootOfClosedTree.get(i);
                slotInClosedTreeArray[i] = slotInClosedTree.get(i);
            }
            event.setPath(propagationPath, rootOfClosedTreeArray, slotInClosedTreeArray);

            // the shadow hosts on the path are 'at target' (the retargeted target is the host itself)
            final boolean[] atTarget = new boolean[size];
            if (shadowTreeInvolved) {
                for (int i = 1; i < size; i++) {
                    final DomNode node = pathNodes.get(i);
                    atTarget[i] = node == pathNodes.get(i - 1) ? atTarget[i - 1]
                                    : node != null && DomNode.retarget(ourNode, node) == node;
                }
            }

            // capturing phase
            event.setEventPhase(Event.CAPTURING_PHASE);

            for (int i = size - 1; i >= 1; i--) {
                final EventTarget jsNode = propagationPath.get(i);
                final EventListenersContainer elc = jsNode.eventListenersContainer_;
                if (elc != null) {
                    if (shadowTreeInvolved) {
                        retarget(event, ourNode, pathNodes.get(i), originalTarget);
                        event.setEventPhase(atTarget[i] ? Event.AT_TARGET : Event.CAPTURING_PHASE);
                    }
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
                    if (shadowTreeInvolved) {
                        event.setRetargetedTarget(originalTarget);
                    }
                    elc.executeAtTargetListeners(event, new Object[] {event});
                    if (event.isPropagationStopped()) {
                        return new ScriptResult(null);
                    }
                }
            }

            // bubbling phase
            if (event.isBubbles() || shadowTreeInvolved) {
                // This belongs here inside the block because events that don't bubble never set
                // eventPhase = 3 (tested in Chrome)
                if (event.isBubbles()) {
                    event.setEventPhase(Event.BUBBLING_PHASE);
                }

                for (int i = 1; i < size; i++) {
                    // the shadow hosts are 'at target' also for events not bubbling
                    if (!event.isBubbles() && !atTarget[i]) {
                        continue;
                    }

                    final EventTarget jsNode = propagationPath.get(i);
                    final EventListenersContainer elc = jsNode.eventListenersContainer_;
                    if (elc != null) {
                        if (shadowTreeInvolved) {
                            retarget(event, ourNode, pathNodes.get(i), originalTarget);
                            event.setEventPhase(atTarget[i] ? Event.AT_TARGET : Event.BUBBLING_PHASE);
                        }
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
            event.setPath(null, null, null);
            if (shadowTreeInvolved) {
                // the target is the target in the outermost tree of the path;
                // the target is cleared if this is still inside a shadow tree
                final DomNode targetNode = originalTarget.getDomNodeOrNull();
                final DomNode last = pathNodes.get(pathNodes.size() - 1);
                if (targetNode == null || last == null) {
                    event.setRetargetedTarget(originalTarget);
                }
                else {
                    final DomNode retargeted = DomNode.retarget(targetNode, last);
                    if (retargeted.getRootNode(false) instanceof DomShadowRoot) {
                        event.setRetargetedTarget(null);
                    }
                    else {
                        event.setRetargetedTarget(retargeted.getScriptableObject());
                    }
                }
            }

            event.endFire();
            if (window != null) {
                window.setCurrentEvent(previousEvent); // reset event
            }
        }

        return new ScriptResult(null);
    }

    /**
     * Sets the target of the event retargeted against the given node of the path.
     *
     * @param event the event
     * @param targetNode the dom node of the target
     * @param pathNode the node of the path
     * @param originalTarget the target before the dispatch
     */
    private static void retarget(final Event event, final DomNode targetNode, final DomNode pathNode,
            final EventTarget originalTarget) {
        if (targetNode == null || pathNode == null) {
            event.setRetargetedTarget(originalTarget);
            return;
        }
        final DomNode retargeted = DomNode.retarget(targetNode, pathNode);
        if (retargeted == targetNode) {
            event.setRetargetedTarget(originalTarget);
            return;
        }
        event.setRetargetedTarget(retargeted.getScriptableObject());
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
     * @param useCapture if {@code true}, the listener is removed from the capture phase
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/EventTarget/removeEventListener">MDN Documentation</a>
     */
    @JsxFunction
    public void removeEventListener(final String type, final Scriptable listener, final boolean useCapture) {
        if (eventListenersContainer_ == null) {
            return;
        }
        eventListenersContainer_.removeEventListener(type, listener, useCapture);
    }

    /**
     * Defines an event handler (or any other object) for the given event name.
     *
     * @param eventName the event name (e.g. {@code "click"})
     * @param value the handler ({@code null} to reset it)
     */
    public void setEventHandler(final String eventName, final Object value) {
        if (isEventHandlerOnWindow()) {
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
