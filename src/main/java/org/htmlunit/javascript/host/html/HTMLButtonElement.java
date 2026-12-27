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

import static org.htmlunit.BrowserVersionFeatures.HTMLELEMENT_POPOVER_TARGET_ACTION_EMPTY;

import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlButton;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.NodeList;

/**
 * The JavaScript object that represents a {@link HtmlButton} (&lt;button type=...&gt;).
 *
 * @author Mike Bowler
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLButtonElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlButton.class)
public class HTMLButtonElement extends HTMLElement {

    /** "Live" labels collection; has to be a member to have equality (==) working. */
    private NodeList labels_;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Sets the value of the attribute {@code type}.
     * <p>Note that there is no GUI change in the shape of the button,
     * so we don't treat it like {@link HTMLInputElement#setType(String)}.</p>
     * @param newType the new type to set
     */
    @JsxSetter
    public void setType(final String newType) {
        getDomNodeOrDie().setAttribute(DomElement.TYPE_ATTRIBUTE, newType);
    }

    /**
     * Returns the {@code type} property.
     * @return the {@code type} property
     */
    @JsxGetter
    public String getType() {
        return getDomNodeOrDie().getType();
    }

    /**
     * Returns the labels associated with the element.
     * @return the labels associated with the element
     */
    @JsxGetter
    public NodeList getLabels() {
        if (labels_ == null) {
            labels_ = new LabelsNodeList(getDomNodeOrDie());
        }
        return labels_;
    }

    /**
     * {@inheritDoc}
     */
    @JsxGetter
    @Override
    public String getName() {
        return super.getName();
    }

    /**
     * {@inheritDoc}
     */
    @JsxSetter
    @Override
    public void setName(final String newName) {
        super.setName(newName);
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxGetter
    public boolean isDisabled() {
        return super.isDisabled();
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxSetter
    public void setDisabled(final boolean disabled) {
        super.setDisabled(disabled);
    }

    /**
     * {@inheritDoc}
     */
    @JsxGetter
    @Override
    public HTMLFormElement getForm() {
        return super.getForm();
    }

    /**
     * {@inheritDoc}
     */
    @JsxGetter
    @JsxAnyReturnType
    @Override
    public Object getValue() {
        return super.getValue();
    }

    /**
     * {@inheritDoc}
     */
    @JsxSetter
    @Override
    public void setValue(final Object newValue) {
        super.setValue(newValue);
    }

    /**
     * Checks whether the element has any constraints and whether it satisfies them.
     * @return {@code true} if the element is valid
     */
    @JsxFunction
    public boolean checkValidity() {
        return ValidatableHTMLElement.doCheckValidity(getDomNodeOrDie());
    }

    /**
     * Performs the same validity checking steps as the checkValidity() method.
     * @return {@code true} if the element is valid
     */
    @JsxFunction
    public boolean reportValidity() {
        return ValidatableHTMLElement.doReportValidity(getDomNodeOrDie());
    }

    /**
     * Returns a {@link ValidityState} object representing the validity states of this element.
     * @return a {@link ValidityState} object representing the validity states of this element
     */
    @JsxGetter
    public ValidityState getValidity() {
        final ValidityState validityState = initHostObject(new ValidityState());
        validityState.setDomNode(getDomNodeOrDie());
        return validityState;
    }

    /**
     * Returns the message describing why the element's value fails constraint
     * validation, or "" if it's valid or barred from validation.
     * @return the validation message
     */
    @JsxGetter
    public String getValidationMessage() {
        return ValidatableHTMLElement.getValidationMessage(getDomNodeOrDie());
    }

    @Override
    public HtmlButton getDomNodeOrDie() {
        return (HtmlButton) super.getDomNodeOrDie();
    }

    /**
     * Returns whether this element will be validated when the form is submitted.
     * @return always {@code false}
     */
    @JsxGetter
    public boolean isWillValidate() {
        return getDomNodeOrDie().willValidate();
    }

    /**
     * Sets the custom validity message for the element to the specified message.
     * @param message the new message
     */
    @JsxFunction
    public void setCustomValidity(final String message) {
        getDomNodeOrDie().setCustomValidity(message);
    }

    /**
     * Returns the value of the property {@code formnovalidate}.
     * @return the value of the {@code formnovalidate} property
     */
    @JsxGetter
    public boolean isFormNoValidate() {
        return getDomNodeOrDie().isFormNoValidate();
    }

    /**
     * Sets the value of the property {@code formnovalidate}.
     * @param value the new value of the {@code formnovalidate} property
     */
    @JsxSetter
    public void setFormNoValidate(final boolean value) {
        getDomNodeOrDie().setFormNoValidate(value);
    }

    /**
     * Returns the {@code formTarget} property.
     *
     * @return the value of the {@code formtarget} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLButtonElement/formTarget">MDN Documentation</a>
     */
    @JsxGetter
    public String getFormTarget() {
        return getDomNodeOrDie().getAttributeDirect("formtarget");
    }

    /**
     * Sets the {@code formTarget} property.
     *
     * @param formTarget the new value
     */
    @JsxSetter
    public void setFormTarget(final String formTarget) {
        getDomNodeOrDie().setAttribute("formtarget", formTarget);
    }

    /**
     * Returns the {@code command} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLButtonElement/command">MDN Documentation</a>
     */
    @JsxGetter
    public String getCommand() {
        final String command = getDomNodeOrDie().getAttributeDirect("command");
        if (command.startsWith("--")) {
            // custom command
            return command;
        }
        return getKeywordAttribute("command", "", "",
                "toggle-popover", "show-popover", "hide-popover", "close", "request-close", "show-modal");
    }

    /**
     * Sets the {@code command} property.
     *
     * @param command the new value
     */
    @JsxSetter
    public void setCommand(final String command) {
        getDomNodeOrDie().setAttribute("command", command);
    }

    /**
     * Returns the {@code formAction} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLButtonElement/formAction">MDN Documentation</a>
     */
    @JsxGetter
    public String getFormAction() {
        return getFormActionAttribute();
    }

    /**
     * Sets the {@code formAction} property.
     *
     * @param formAction the new value
     */
    @JsxSetter
    public void setFormAction(final String formAction) {
        getDomNodeOrDie().setAttribute("formaction", formAction);
    }

    /**
     * Returns the {@code formEnctype} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLButtonElement/formEnctype">MDN Documentation</a>
     */
    @JsxGetter
    public String getFormEnctype() {
        return getKeywordAttribute("formenctype", "", "application/x-www-form-urlencoded",
                "multipart/form-data", "text/plain");
    }

    /**
     * Sets the {@code formEnctype} property.
     *
     * @param formEnctype the new value
     */
    @JsxSetter
    public void setFormEnctype(final String formEnctype) {
        getDomNodeOrDie().setAttribute("formenctype", formEnctype);
    }

    /**
     * Returns the {@code formMethod} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLButtonElement/formMethod">MDN Documentation</a>
     */
    @JsxGetter
    public String getFormMethod() {
        return getKeywordAttribute("formmethod", "", "get", "post", "dialog");
    }

    /**
     * Sets the {@code formMethod} property.
     *
     * @param formMethod the new value
     */
    @JsxSetter
    public void setFormMethod(final String formMethod) {
        getDomNodeOrDie().setAttribute("formmethod", formMethod);
    }

    /**
     * Returns the {@code popoverTargetAction} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLButtonElement/popoverTargetAction">MDN Documentation</a>
     */
    @JsxGetter
    public String getPopoverTargetAction() {
        final String missingValue =
                getBrowserVersion().hasFeature(HTMLELEMENT_POPOVER_TARGET_ACTION_EMPTY) ? "" : "toggle";
        return getKeywordAttribute("popovertargetaction", missingValue, "toggle", "show", "hide");
    }

    /**
     * Sets the {@code popoverTargetAction} property.
     *
     * @param popoverTargetAction the new value
     */
    @JsxSetter
    public void setPopoverTargetAction(final String popoverTargetAction) {
        getDomNodeOrDie().setAttribute("popovertargetaction", popoverTargetAction);
    }

    /**
     * Returns the popover controlled by this element.
     *
     * @return the element or {@code null}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLButtonElement/popoverTargetElement">MDN Documentation</a>
     */
    @JsxGetter
    public HTMLElement getPopoverTargetElement() {
        final HtmlElement target = getDomNodeOrDie().getPopoverTargetElement();
        return target == null ? null : target.getScriptableObject();
    }

    /**
     * Sets the popover controlled by this element.
     *
     * @param element the element or {@code null}
     */
    @JsxSetter
    public void setPopoverTargetElement(final Object element) {
        HtmlElement target = null;
        if (element != null && !JavaScriptEngine.isUndefined(element)) {
            if (!(element instanceof HTMLElement htmlElement)) {
                throw JavaScriptEngine.typeError(
                        "Failed to set the 'popoverTargetElement' property on 'HTMLButtonElement': "
                        + "Failed to convert value to 'Element'.");
            }
            target = htmlElement.getDomNodeOrDie();
        }
        getDomNodeOrDie().setPopoverTargetElement(target);
    }
}
