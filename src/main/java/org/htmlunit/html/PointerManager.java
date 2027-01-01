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

import org.htmlunit.Page;
import org.htmlunit.ScriptResult;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.MouseEvent;
import org.htmlunit.javascript.host.event.PointerEvent;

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

    PointerManager(final HtmlPage page) {
        page_ = page;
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
        buttons_ = toButtons(button);
        pendingCaptureTarget_ = null;
        captureTarget_ = null;
        releaseTarget_ = null;
        final boolean attached = element.isAttachedToPage();

        final PointerEvent event = new PointerEvent(element, Event.TYPE_POINTERDOWN,
                shiftKey, ctrlKey, altKey, button, 0);
        event.setPressure(PRESSURE_BUTTON_PRESSED);
        event.setButtons(buttons_);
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
        buttons_ = 0;
        processPendingCapture();
        final DomElement pointerTarget = getTarget(element);

        final boolean attached = element.isAttachedToPage();

        final PointerEvent event = new PointerEvent(pointerTarget, Event.TYPE_POINTERUP,
                shiftKey, ctrlKey, altKey, button, 0);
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
        processPendingCapture();
        return page;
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
        return result == null ? page_ : page_.getWebClient().getCurrentWindow().getEnclosedPage();
    }

    private DomElement getTarget(final DomElement element) {
        return captureTarget_ != null && captureTarget_.isAttachedToPage() ? captureTarget_ : element;
    }

    /**
     * Fires gotpointercapture and lostpointercapture if the capturing element has changed.
     */
    private void processPendingCapture() {
        if (pendingCaptureTarget_ != null && !pendingCaptureTarget_.isAttachedToPage()) {
            pendingCaptureTarget_ = null;
        }

        final DomElement previous = captureTarget_;
        final DomElement next = pendingCaptureTarget_;
        if (previous == next || isPageReplaced()) {
            return;
        }

        if (previous != null) {
            fireCaptureEvent(previous, Event.TYPE_LOSTPOINTERCAPTURE);
        }
        captureTarget_ = next;
        if (next != null) {
            fireCaptureEvent(next, Event.TYPE_GOTPOINTERCAPTURE);
        }
    }

    private void fireCaptureEvent(final DomElement element, final String type) {
        final boolean attached = element.isAttachedToPage();
        final PointerEvent event = new PointerEvent(attached ? element : page_, type,
                false, false, false, MouseEvent.BUTTON_LEFT, 0);
        event.setCancelable(false);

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
