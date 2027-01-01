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

import static org.htmlunit.BrowserVersionFeatures.HTMLELEMENT_POPOVER_REMOVED_DROPS_TOGGLE_EVENT;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.htmlunit.WebWindow;
import org.htmlunit.javascript.background.BackgroundJavaScriptFactory;
import org.htmlunit.javascript.background.JavaScriptJob;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.ToggleEvent;

/**
 * Manages the open popovers of a page.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/popover.html">HTML Standard</a>
 */
class PopoverManager implements Serializable {

    /** The popover is closed if another one is opened or the user clicks outside. */
    static final String AUTO = "auto";

    /** Like auto, but does not close the auto popovers. */
    static final String HINT = "hint";

    /** The popover is only closed by a script or a control. */
    static final String MANUAL = "manual";

    private static final String POPOVER_ATTRIBUTE = "popover";
    private static final String OPEN = "open";
    private static final String CLOSED = "closed";

    private record OpenPopover(HtmlElement element, String type, HtmlElement source, DomElement previouslyFocused)
            implements Serializable {

        boolean isManual() {
            return MANUAL.equals(type);
        }
    }

    private record PendingToggle(String oldState, String newState, HtmlElement source) implements Serializable {
    }

    private final HtmlPage page_;

    /** The open popovers in the order they are opened. */
    private final List<OpenPopover> openPopovers_ = new ArrayList<>();

    private final Map<HtmlElement, PendingToggle> pendingToggles_ = new LinkedHashMap<>();

    PopoverManager(final HtmlPage page) {
        page_ = page;
    }

    /**
     * Returns the type of the popover.
     *
     * @param element the element
     * @return {@code auto}, {@code hint}, {@code manual}, or {@code null} if this is not a popover
     */
    static String getType(final HtmlElement element) {
        if (!element.hasAttribute(POPOVER_ATTRIBUTE)) {
            return null;
        }
        return switch (element.getAttributeDirect(POPOVER_ATTRIBUTE).toLowerCase(Locale.ROOT)) {
            case "", AUTO -> AUTO;
            case HINT -> HINT;
            default -> MANUAL;
        };
    }

    private OpenPopover getOpenPopover(final DomNode node) {
        for (final OpenPopover popover : openPopovers_) {
            if (popover.element() == node) {
                return popover;
            }
        }
        return null;
    }

    boolean isOpen(final HtmlElement element) {
        return getOpenPopover(element) != null;
    }

    /**
     * Shows the popover.
     *
     * @param element the popover, has to be part of the page
     * @param source the control that triggered this or {@code null}
     */
    void show(final HtmlElement element, final HtmlElement source) {
        final String type = getType(element);
        if (!isShowable(element, type)
                || !fire(element, Event.TYPE_BEFORETOGGLE, true, CLOSED, OPEN, source)
                || !isShowable(element, type)) {
            return;
        }

        DomElement previouslyFocused = null;
        if (!MANUAL.equals(type)) {
            if (openPopovers_.stream().allMatch(OpenPopover::isManual)) {
                previouslyFocused = page_.getFocusedElement();
            }

            final OpenPopover ancestor = getTopmostAncestor(element, source);
            if (AUTO.equals(type)) {
                hideAllAfter(ancestor, HINT);
            }
            hideAllAfter(ancestor, type);

            if (!isShowable(element, type)) {
                return;
            }
        }

        openPopovers_.add(new OpenPopover(element, type, source, previouslyFocused));
        page_.clearComputedStyles();
        focusAutofocusDelegate(element);
        queueToggle(element, CLOSED, OPEN, source);
    }

    private boolean isShowable(final HtmlElement element, final String type) {
        return type != null
                && type.equals(getType(element))
                && element.isAttachedToPage()
                && !isOpen(element);
    }

    private static void focusAutofocusDelegate(final HtmlElement element) {
        HtmlElement delegate = null;
        if (element.hasAttribute("autofocus")) {
            delegate = element;
        }
        else {
            for (final HtmlElement descendant : element.getHtmlElementDescendants()) {
                if (descendant.hasAttribute("autofocus")) {
                    delegate = descendant;
                    break;
                }
            }
        }
        if (delegate != null) {
            delegate.focus();
        }
    }

    /**
     * Hides the popover and all the popovers opened from this one.
     *
     * @param element the popover
     * @param restoreFocus whether to focus the element that had the focus before
     * @param source the control that triggered this or {@code null}
     */
    void hide(final HtmlElement element, final boolean restoreFocus, final HtmlElement source) {
        final OpenPopover popover = getOpenPopover(element);
        if (popover == null) {
            return;
        }

        if (!popover.isManual()) {
            final int index = openPopovers_.indexOf(popover);
            for (final OpenPopover other : getOpenedAfter(index)) {
                if (!other.isManual() && getTopmostAncestorIndex(other) >= index) {
                    hide(other.element(), false, null);
                }
            }
        }
        fire(element, Event.TYPE_BEFORETOGGLE, false, OPEN, CLOSED, source);
        if (!openPopovers_.remove(popover)) {
            // already closed by the event handler
            return;
        }

        page_.clearComputedStyles();
        queueToggle(element, OPEN, CLOSED, source);

        final DomElement previouslyFocused = popover.previouslyFocused();
        if (restoreFocus && previouslyFocused != null) {
            final DomElement focused = page_.getFocusedElement();
            if (focused != null && isInclusiveAncestor(element, focused)) {
                previouslyFocused.focus();
            }
        }
    }

    /**
     * Hides the topmost popover because the user pressed the escape key.
     */
    void hideByEscape() {
        for (int i = openPopovers_.size() - 1; i >= 0; i--) {
            final OpenPopover popover = openPopovers_.get(i);
            if (!popover.isManual()) {
                hide(popover.element(), true, null);
                return;
            }
        }
    }

    /**
     * Hides all popovers not related to the element clicked by the user.
     *
     * @param clicked the element
     */
    void hideByClick(final DomNode clicked) {
        OpenPopover related = null;
        for (DomNode node = clicked; node != null; node = node.getParentNode()) {
            related = getLater(related, getOpenPopover(node));

            // the control of an open popover
            if (node instanceof HtmlElement control) {
                final HtmlElement target = getControlledPopover(control);
                if (target != null) {
                    related = getLater(related, getOpenPopover(target));
                }
            }
        }
        hideAllAfter(related, HINT);
        hideAllAfter(related, AUTO);
    }

    /**
     * Forgets the removed popovers without firing the beforetoggle event.
     *
     * @param removed the root of the removed tree
     */
    void nodeRemoved(final DomNode removed) {
        openPopovers_.removeIf(popover -> isInclusiveAncestor(removed, popover.element()));
    }

    /**
     * Hides the popover if the type was changed.
     *
     * @param element the element with the changed popover attribute
     */
    void typeChanged(final HtmlElement element) {
        final OpenPopover popover = getOpenPopover(element);
        if (popover != null && !popover.type().equals(getType(element))) {
            hide(element, true, null);
            page_.clearComputedStyles();
        }

        if (getType(element) == null
                && page_.getWebClient().getBrowserVersion()
                        .hasFeature(HTMLELEMENT_POPOVER_REMOVED_DROPS_TOGGLE_EVENT)) {
            pendingToggles_.remove(element);
        }
    }

    private void hideAllAfter(final OpenPopover ancestor, final String type) {
        final List<OpenPopover> after = getOpenedAfter(ancestor == null ? -1 : openPopovers_.indexOf(ancestor));
        for (final OpenPopover popover : after) {
            if (type.equals(popover.type())) {
                hide(popover.element(), false, null);
            }
        }
    }

    /** The last opened is the first one. */
    private List<OpenPopover> getOpenedAfter(final int index) {
        final List<OpenPopover> result = new ArrayList<>();
        for (int i = openPopovers_.size() - 1; i > index; i--) {
            result.add(openPopovers_.get(i));
        }
        return result;
    }

    private int getTopmostAncestorIndex(final OpenPopover popover) {
        final OpenPopover ancestor = getTopmostAncestor(popover.element(), popover.source());
        return ancestor == null ? -1 : openPopovers_.indexOf(ancestor);
    }

    /**
     * Returns the last opened popover containing the element or the control used to open it.
     */
    private OpenPopover getTopmostAncestor(final HtmlElement element, final HtmlElement source) {
        OpenPopover ancestor = null;
        for (DomNode node = element.getParentNode(); node != null; node = node.getParentNode()) {
            ancestor = getLater(ancestor, getOpenPopover(node));
        }
        for (DomNode node = source; node != null; node = node.getParentNode()) {
            ancestor = getLater(ancestor, getOpenPopover(node));
        }
        return ancestor;
    }

    private OpenPopover getLater(final OpenPopover first, final OpenPopover second) {
        if (second == null || second.isManual()) {
            return first;
        }
        return first == null || openPopovers_.indexOf(first) < openPopovers_.indexOf(second) ? second : first;
    }

    private static boolean isInclusiveAncestor(final DomNode ancestor, final DomNode node) {
        for (DomNode current = node; current != null; current = current.getParentNode()) {
            if (current == ancestor) {
                return true;
            }
        }
        return false;
    }

    /**
     * Fires the event.
     *
     * @return {@code false} if the event was canceled
     */
    private boolean fire(final HtmlElement element, final String type, final boolean cancelable,
            final String oldState, final String newState, final HtmlElement source) {
        if (!page_.getWebClient().isJavaScriptEnabled()) {
            return true;
        }
        final ToggleEvent event = new ToggleEvent(element, type, cancelable, oldState, newState, source);
        element.fireEvent(event);
        return !event.isDefaultPrevented();
    }

    /**
     * The toggle event is asynchronous; there is only one event for many changes.
     */
    private void queueToggle(final HtmlElement element, final String oldState, final String newState,
            final HtmlElement source) {
        if (!page_.getWebClient().isJavaScriptEnabled()) {
            return;
        }

        final PendingToggle previous = pendingToggles_.remove(element);
        final PendingToggle pending =
                new PendingToggle(previous == null ? oldState : previous.oldState(), newState, source);
        pendingToggles_.put(element, pending);

        final WebWindow window = page_.getEnclosingWindow();
        if (window == null) {
            return;
        }
        final JavaScriptJob job = BackgroundJavaScriptFactory.theFactory().createJavaScriptJob(0, null,
                () -> {
                    // not in the middle of a running script
                    synchronized (page_.getScriptLock()) {
                        if (pendingToggles_.get(element) == pending) {
                            pendingToggles_.remove(element);
                            fire(element, Event.TYPE_TOGGLE, false,
                                    pending.oldState(), pending.newState(), pending.source());
                        }
                    }
                });
        window.getJobManager().addJob(job, page_);
    }

    /**
     * Returns the popover controlled by a button.
     *
     * @param control the control
     * @return the popover target element or {@code null}
     */
    private static HtmlElement getControlledPopover(final HtmlElement control) {
        final HtmlElement target;
        if (control instanceof HtmlButton button) {
            target = button.getPopoverTargetElement();
        }
        else if (control instanceof HtmlButtonInput
                || control instanceof HtmlSubmitInput
                || control instanceof HtmlResetInput
                || control instanceof HtmlImageInput) {
            target = ((HtmlInput) control).getPopoverTargetElement();
        }
        else {
            return null;
        }
        return target == null || getType(target) == null ? null : target;
    }

    /**
     * Processes the click on a control having a {@code popovertarget}.
     *
     * @param control the control
     */
    static void controlClicked(final HtmlElement control) {
        final HtmlElement target = getControlledPopover(control);
        if (target == null) {
            return;
        }

        final String action = control.getAttributeDirect("popovertargetaction");
        if (target.isPopoverOpen()) {
            if (!"show".equalsIgnoreCase(action)) {
                target.hidePopover(control);
            }
        }
        else if (!"hide".equalsIgnoreCase(action)) {
            target.showPopover(control);
        }
    }

    /**
     * Returns the element the {@code popovertarget} attribute points to.
     *
     * @param control the control
     * @param explicitTarget the element set by a script
     * @return the element or {@code null}
     */
    static HtmlElement getTargetElement(final HtmlElement control, final HtmlElement explicitTarget) {
        if (!control.hasAttribute("popovertarget")) {
            return null;
        }

        final String id = control.getAttributeDirect("popovertarget");
        if (id.isEmpty()) {
            return explicitTarget;
        }
        if (control.isAttachedToPage()
                && control.getPage() instanceof HtmlPage page
                && page.getElementById(id) instanceof HtmlElement target) {
            return target;
        }
        return null;
    }
}
