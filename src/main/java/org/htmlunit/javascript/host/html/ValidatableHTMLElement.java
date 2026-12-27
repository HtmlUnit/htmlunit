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
package org.htmlunit.javascript.host.html;

import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.ValidatableHtmlElement;
import org.htmlunit.javascript.host.event.Event;

/**
 * An {@link HTMLElement} that supports client-side validation using the Constraint Validation API.
 * This works together with {@link ValidatableHtmlElement}.
 * <p>
 * Shared implementation of the HTML Constraint Validation API's
 * checkValidity()/reportValidity() behavior, for JS host objects wrapping
 * an {@link ValidatableHtmlElement}. Centralizes 'invalid'
 * event dispatch and the interactive-vs-static distinction between the two
 * methods (reportValidity() additionally focuses the element on failure)
 * so this isn't duplicated per element type -- each implementing class
 * only needs to supply the underlying DOM element.
 * </p>
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Constraint_validation">
 *      Constraint Validation API</a>
 *
 * @author Ronald Brill
 */
public interface ValidatableHTMLElement {

    /**
     * Statically validates the underlying element's constraints, firing a
     * cancelable 'invalid' event on it if invalid. Does not move focus.
     * @param elem the {@link HtmlElement} to work on
     * @return {@code true} if valid or barred from validation, {@code false} otherwise
     */
    static boolean doCheckValidity(final HtmlElement elem) {
        if (isInvalid(elem)) {
            fireInvalidEvent(elem);
            return false;
        }
        return true;
    }

    /**
     * Interactively validates -- same static check and 'invalid' event as
     * {@link #doCheckValidity(HtmlElement)}, but additionally focuses the element if
     * it's invalid and the 'invalid' event was not canceled.
     * @param elem the {@link HtmlElement} to work on
     * @return {@code true} if valid or barred from validation, {@code false} otherwise
     */
    static boolean doReportValidity(final HtmlElement elem) {
        if (isInvalid(elem)) {
            if (fireInvalidEvent(elem)) {
                elem.focus();
            }
            return false;
        }
        return true;
    }

    /**
     * Interactively validates all the given elements (the controls of a form in tree order):
     * fires the 'invalid' event at every invalid element and focuses the first one whose
     * 'invalid' event was not canceled.
     * @param elements the {@link HtmlElement}s to work on
     * @return {@code true} if all elements are valid or barred from validation, {@code false} otherwise
     */
    static boolean doReportValidity(final Iterable<HtmlElement> elements) {
        boolean allValid = true;
        HtmlElement toFocus = null;
        for (final HtmlElement elem : elements) {
            if (isInvalid(elem)) {
                allValid = false;
                if (fireInvalidEvent(elem) && toFocus == null) {
                    toFocus = elem;
                }
            }
        }
        if (toFocus != null) {
            toFocus.focus();
        }
        return allValid;
    }

    /**
     * Returns whether the element is a candidate for constraint validation and does not
     * satisfy its constraints.
     * @param elem the {@link HtmlElement} to check
     * @return {@code true} if invalid
     */
    static boolean isInvalid(final HtmlElement elem) {
        return elem instanceof ValidatableHtmlElement valElem
                && valElem.willValidate()
                && !elem.isValid();
    }

    /**
     * Fires the 'invalid' event (cancelable) at the element.
     * @param elem the {@link HtmlElement} to work on
     * @return {@code true} if the event was not canceled
     */
    static boolean fireInvalidEvent(final HtmlElement elem) {
        if (!elem.getPage().getWebClient().isJavaScriptEnabled()) {
            return true;
        }
        final Event event = new Event(elem, Event.TYPE_INVALID);
        event.setBubbles(false);
        elem.fireEvent(event);
        return !event.isDefaultPrevented();
    }

    /**
     * Returns the validation message describing the currently failing
     * constraint, or "" if valid or barred from validation.
     * @param elem the {@link HtmlElement} to work on
     * @return the validation message
     */
    static String getValidationMessage(final HtmlElement elem) {
        if (!(elem instanceof ValidatableHtmlElement valElem)) {
            return "";
        }
        return valElem.getValidationMessage();
    }
}
