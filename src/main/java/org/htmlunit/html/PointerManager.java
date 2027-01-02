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
package org.htmlunit.html;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.htmlunit.Page;
import org.htmlunit.ScriptResult;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.MouseEvent;
import org.htmlunit.javascript.host.event.PointerEvent;
import org.htmlunit.javascript.host.html.HTMLElement;

/**
 * Manages the state of the pointer (the mouse) of a page: fires the pointer events together with the
 * (compatibility) mouse events, and supports the capturing of the pointer.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://w3c.github.io/pointerevents/">Pointer Events</a>
 */
class PointerManager implements Serializable {

    private static final double PRESSURE_BUTTON_PRESSED = 0.5d;

    /** The button code if the state of the buttons has not changed. */
    private static final int BUTTON_NONE = -1;

    private final HtmlPage page_;

    /** The bitmask of the pressed buttons. */
    private int buttons_;

    /** The number of clicks in a row, 2 for the second click of a double click. */
    private int clickCount_ = 1;

    /** True if pointerdown was canceled; there are no mouse events until the button is released. */
    private boolean mouseEventsSuppressed_;

    /** True if pointerdown or mousedown was canceled. */
    private boolean focusSuppressed_;

    /** The element requested by setPointerCapture(); this is used from the next pointer event on. */
    private DomElement pendingCaptureTarget_;
    private DomElement captureTarget_;

    /** The element the button was released on. */
    private DomElement releaseTarget_;

    /** The element the pointer is over and all ancestors, starting with the outermost one. */
    private List<DomElement> hoveredElements_ = new ArrayList<>();

    /** The element the pointer is over, used for the position of the events. */
    private DomElement positionElement_;

    PointerManager(final HtmlPage page) {
        page_ = page;
    }

    /**
     * Moves the mouse over the element.
     *
     * @param element the element
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     * @param button the button code
     * @return the page that occupies the current window afterwards
     */
    Page mouseOver(final DomElement element, final boolean shiftKey, final boolean ctrlKey,
            final boolean altKey, final int button) {
        positionElement_ = element;
        if (isCaptured()) {
            return page_;
        }

        final List<DomElement> hovered = new ArrayList<>();
        for (DomNode node = element; node instanceof DomElement domElement; node = node.getParentNode()) {
            hovered.add(domElement);
        }
        Collections.reverse(hovered);

        // the ancestors of the last element if the pointer has not moved to one of them
        final List<DomElement> leaving = new ArrayList<>(hoveredElements_);
        leaving.removeAll(hovered);
        Collections.reverse(leaving);
        final List<DomElement> entering = new ArrayList<>(hovered);
        entering.removeAll(hoveredElements_);
        hoveredElements_ = hovered;

        firePointerEvents(leaving, Event.TYPE_POINTERLEAVE, shiftKey, ctrlKey, altKey);
        firePointerEvents(List.of(element), Event.TYPE_POINTEROVER, shiftKey, ctrlKey, altKey);
        firePointerEvents(entering, Event.TYPE_POINTERENTER, shiftKey, ctrlKey, altKey);

        fireMouseEvents(leaving, Event.TYPE_MOUSELEAVE, shiftKey, ctrlKey, altKey, button);
        if (isPageReplaced()) {
            return getCurrentPage();
        }
        final Page page = element.doMouseEvent(MouseEvent.TYPE_MOUSE_OVER, shiftKey, ctrlKey, altKey, button);
        return fireMouseEvents(entering, Event.TYPE_MOUSEENTER, shiftKey, ctrlKey, altKey, button) ? getCurrentPage()
                                                                                                    : page;
    }

    /**
     * Moves the mouse out of the element. The ancestors are only left if the
     * pointer is moved over an element outside of them.
     *
     * @param element the element
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     * @param button the button code
     * @return the page that occupies the current window afterwards
     */
    Page mouseOut(final DomElement element, final boolean shiftKey, final boolean ctrlKey,
            final boolean altKey, final int button) {
        positionElement_ = element;
        if (isCaptured()) {
            return page_;
        }

        final List<DomElement> leaving = new ArrayList<>();
        for (final DomElement hovered : hoveredElements_) {
            if (element.isAncestorOf(hovered)) {
                leaving.add(hovered);
            }
        }
        hoveredElements_.removeAll(leaving);
        if (!leaving.contains(element)) {
            leaving.add(0, element);
        }
        Collections.reverse(leaving);

        firePointerEvents(List.of(element), Event.TYPE_POINTEROUT, shiftKey, ctrlKey, altKey);
        firePointerEvents(leaving, Event.TYPE_POINTERLEAVE, shiftKey, ctrlKey, altKey);
        if (isPageReplaced()) {
            return getCurrentPage();
        }

        final Page page = element.doMouseEvent(MouseEvent.TYPE_MOUSE_OUT, shiftKey, ctrlKey, altKey, button);
        return fireMouseEvents(leaving, Event.TYPE_MOUSELEAVE, shiftKey, ctrlKey, altKey, button) ? getCurrentPage()
                                                                                                  : page;
    }

    /**
     * Moves the mouse inside the element.
     *
     * @param element the element
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     * @param button the button code
     * @return the page that occupies the current window afterwards
     */
    Page mouseMove(final DomElement element, final boolean shiftKey, final boolean ctrlKey,
            final boolean altKey, final int button) {
        positionElement_ = element;
        processPendingCapture(BUTTON_NONE);
        final DomElement pointerTarget = getTarget(element);

        final boolean fired = firePointerEvents(List.of(pointerTarget), Event.TYPE_POINTERMOVE,
                                    shiftKey, ctrlKey, altKey);
        if (mouseEventsSuppressed_ || isPageReplaced()) {
            return fired ? getCurrentPage() : page_;
        }
        return getTarget(element).doMouseEvent(MouseEvent.TYPE_MOUSE_MOVE, shiftKey, ctrlKey, altKey, button);
    }

    private boolean isCaptured() {
        return captureTarget_ != null && captureTarget_.isAttachedToPage()
                || pendingCaptureTarget_ != null && pendingCaptureTarget_.isAttachedToPage();
    }

    private boolean firePointerEvents(final List<DomElement> elements, final String type,
            final boolean shiftKey, final boolean ctrlKey, final boolean altKey) {
        boolean fired = false;
        for (final DomElement element : elements) {
            final PointerEvent event = new PointerEvent(element, type,
                    shiftKey, ctrlKey, altKey, MouseEvent.BUTTON_LEFT, 0);
            event.setButton(BUTTON_NONE);
            event.setButtons(buttons_);
            event.setPressure(buttons_ == 0 ? 0 : PRESSURE_BUTTON_PRESSED);
            fired |= fire(element, event);
        }
        return fired;
    }

    private boolean fireMouseEvents(final List<DomElement> elements, final String type,
            final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final int button) {
        boolean fired = false;
        for (final DomElement element : elements) {
            final MouseEvent event = new MouseEvent(element, type, shiftKey, ctrlKey, altKey, button, 0);
            event.setButtons(buttons_);
            fired |= fire(element, event);
        }
        return fired;
    }

    private boolean fire(final DomElement element, final MouseEvent event) {
        if (isPageReplaced() || !element.isAttachedToPage()) {
            return false;
        }

        switch (event.getType()) {
            case Event.TYPE_POINTERENTER:
            case Event.TYPE_POINTERLEAVE:
            case Event.TYPE_MOUSEENTER:
            case Event.TYPE_MOUSELEAVE:
                event.setBubbles(false);
                event.setCancelable(false);
                event.setComposed(false);
                break;
            default:
                break;
        }
        initPosition(event, element);
        return element.fireEvent(event) != null;
    }

    /**
     * Presses a button of the mouse.
     *
     * @param element the element
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     * @param button the button code
     * @return the page that occupies the current window afterwards
     */
    Page mouseDown(final DomElement element, final boolean shiftKey, final boolean ctrlKey,
            final boolean altKey, final int button) {
        positionElement_ = element;
        buttons_ = toButtons(button);
        pendingCaptureTarget_ = null;
        captureTarget_ = null;
        releaseTarget_ = null;
        final boolean attached = element.isAttachedToPage();

        final PointerEvent event = new PointerEvent(element, Event.TYPE_POINTERDOWN,
                shiftKey, ctrlKey, altKey, button, 0);
        event.setPressure(PRESSURE_BUTTON_PRESSED);
        event.setButtons(buttons_);
        initPosition(event, element);
        final ScriptResult result = element.fireEvent(event);

        mouseEventsSuppressed_ = event.isAborted(result);
        focusSuppressed_ = mouseEventsSuppressed_;

        if (mouseEventsSuppressed_ || isPageReplaced() || attached && !element.isAttachedToPage()) {
            return getCurrentPage(result);
        }
        return element.doMouseEvent(MouseEvent.TYPE_MOUSE_DOWN, shiftKey, ctrlKey, altKey, button);
    }

    /**
     * Releases a button of the mouse.
     *
     * @param element the element
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     * @param button the button code
     * @return the page that occupies the current window afterwards
     */
    Page mouseUp(final DomElement element, final boolean shiftKey, final boolean ctrlKey,
            final boolean altKey, final int button) {
        positionElement_ = element;
        buttons_ = 0;
        processPendingCapture(MouseEvent.BUTTON_LEFT);
        final DomElement pointerTarget = getTarget(element);

        final boolean attached = element.isAttachedToPage();

        final PointerEvent event = new PointerEvent(pointerTarget, Event.TYPE_POINTERUP,
                shiftKey, ctrlKey, altKey, button, 0);
        initPosition(event, pointerTarget);
        final ScriptResult result = pointerTarget.fireEvent(event);

        final boolean suppressed = mouseEventsSuppressed_;
        mouseEventsSuppressed_ = false;
        releaseTarget_ = getTarget(element);

        final Page page;
        if (suppressed || isPageReplaced() || attached && !releaseTarget_.isAttachedToPage()) {
            page = getCurrentPage(result);
        }
        else {
            page = releaseTarget_.doMouseEvent(MouseEvent.TYPE_MOUSE_UP, shiftKey, ctrlKey, altKey, button);
        }

        // the pointer is released implicitly
        pendingCaptureTarget_ = null;
        processPendingCapture(MouseEvent.BUTTON_LEFT);
        return page;
    }

    /**
     * Fires the auxclick event; this replaces the click event if another button than the left one was used.
     *
     * @param element the clicked element
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     * @param button the button code
     * @return the page that occupies the current window afterwards
     */
    Page auxClick(final DomElement element, final boolean shiftKey, final boolean ctrlKey,
            final boolean altKey, final int button) {
        final DomElement target = getClickTarget(element);
        if (!target.isAttachedToPage()) {
            return page_;
        }
        final PointerEvent event = new PointerEvent(target, Event.TYPE_AUXCLICK,
                shiftKey, ctrlKey, altKey, button, clickCount_);
        initPosition(event, target);
        return getCurrentPage(target.fireEvent(event));
    }

    /**
     * Returns the pressed buttons.
     *
     * @return the bitmask of the pressed buttons
     */
    int getButtons() {
        return buttons_;
    }

    /**
     * Returns the number of clicks in a row.
     *
     * @return the number of clicks, 2 for the second click of a double click
     */
    int getClickCount() {
        return clickCount_;
    }

    void setClickCount(final int clickCount) {
        clickCount_ = clickCount;
    }

    /**
     * Sets the element used to calculate the position of the event if this is not the target.
     *
     * @param event the event
     * @param target the target of the event
     */
    void initPosition(final MouseEvent event, final DomNode target) {
        if (positionElement_ != null && positionElement_ != target
                && positionElement_.getScriptableObject() instanceof HTMLElement element) {
            event.setPositionElement(element);
        }
    }

    private static int toButtons(final int button) {
        return switch (button) {
            case MouseEvent.BUTTON_RIGHT -> 2;
            case MouseEvent.BUTTON_MIDDLE -> 4;
            default -> 1;
        };
    }

    private boolean isPageReplaced() {
        return page_.getEnclosingWindow().getEnclosedPage() != page_;
    }

    private Page getCurrentPage(final ScriptResult result) {
        return result == null ? page_ : getCurrentPage();
    }

    private Page getCurrentPage() {
        return page_.getWebClient().getCurrentWindow().getEnclosedPage();
    }

    private DomElement getTarget(final DomElement element) {
        return captureTarget_ != null && captureTarget_.isAttachedToPage() ? captureTarget_ : element;
    }

    /**
     * Fires gotpointercapture and lostpointercapture if the capturing element has changed.
     *
     * @param button the button code of the event that triggers this
     */
    private void processPendingCapture(final int button) {
        if (pendingCaptureTarget_ != null && !pendingCaptureTarget_.isAttachedToPage()) {
            pendingCaptureTarget_ = null;
        }

        final DomElement previous = captureTarget_;
        final DomElement next = pendingCaptureTarget_;
        if (previous == next || isPageReplaced()) {
            return;
        }

        if (previous != null) {
            fireCaptureEvent(previous, Event.TYPE_LOSTPOINTERCAPTURE, button);
        }
        captureTarget_ = next;
        if (next != null) {
            fireCaptureEvent(next, Event.TYPE_GOTPOINTERCAPTURE, button);
        }
    }

    private void fireCaptureEvent(final DomElement element, final String type, final int button) {
        final boolean attached = element.isAttachedToPage();
        final PointerEvent event = new PointerEvent(attached ? element : page_, type,
                false, false, false, MouseEvent.BUTTON_LEFT, 0);
        event.setCancelable(false);
        event.setButton(button);
        event.setButtons(buttons_);
        event.setPressure(buttons_ == 0 ? 0 : PRESSURE_BUTTON_PRESSED);

        initPosition(event, element);

        if (attached) {
            element.fireEvent(event);
        }
        else {
            page_.fireDocumentEvent(event);
        }
    }

    /**
     * Informs about a canceled mousedown event.
     */
    void mouseDownCanceled() {
        focusSuppressed_ = true;
    }

    /**
     * Returns whether pressing the button changes the focus.
     *
     * @return {@code true} if the last pointerdown or mousedown event was canceled
     */
    boolean isFocusSuppressed() {
        return focusSuppressed_;
    }

    /**
     * Returns the element the click event is dispatched to.
     *
     * @param element the clicked element
     * @return the element that had captured the pointer when the button was released, or the clicked element
     */
    DomElement getClickTarget(final DomElement element) {
        return releaseTarget_ == null ? element : releaseTarget_;
    }

    /**
     * Returns whether the element, or the one capturing the pointer, is still part of the page.
     *
     * @param element the clicked element
     * @return {@code true} if there is an element for the click event
     */
    boolean isClickTargetAttached(final DomElement element) {
        return getClickTarget(element).isAttachedToPage()
                || releaseTarget_ == null
                    && pendingCaptureTarget_ != null && pendingCaptureTarget_.isAttachedToPage();
    }

    void setCapture(final DomElement element) {
        // has no effect if no button is pressed
        if (buttons_ != 0) {
            pendingCaptureTarget_ = element;
        }
    }

    void releaseCapture(final DomElement element) {
        if (pendingCaptureTarget_ == element) {
            pendingCaptureTarget_ = null;
        }
    }

    boolean hasCapture(final DomElement element) {
        return pendingCaptureTarget_ == element;
    }
}
