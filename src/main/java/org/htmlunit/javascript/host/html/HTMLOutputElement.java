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

import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlOutput;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.DOMTokenList;
import org.htmlunit.javascript.host.dom.NodeList;

/**
 * The JavaScript object {@code HTMLOutputElement}.
 *
 * @author Ronald Brill
 * @author Ahmed Ashour
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLOutputElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlOutput.class)
public class HTMLOutputElement extends HTMLElement {

    private DOMTokenList htmlFor_;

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
     * Returns the {@code name} attribute.
     * @return the {@code name} attribute
     */
    @JsxGetter
    @Override
    public String getName() {
        return getDomNodeOrDie().getAttributeDirect(DomElement.NAME_ATTRIBUTE);
    }

    /**
     * Sets the {@code name} attribute.
     * @param name the {@code name} attribute
     */
    @JsxSetter
    @Override
    public void setName(final String name) {
        getDomNodeOrDie().setAttribute(DomElement.NAME_ATTRIBUTE, name);
    }

    /**
     * Returns the value of the JavaScript {@code form} attribute.
     *
     * @return the value of the JavaScript {@code form} attribute
     */
    @JsxGetter
    @Override
    public HTMLFormElement getForm() {
        final HtmlForm form = getDomNodeOrDie().getEnclosingForm();
        if (form == null) {
            return null;
        }
        return (HTMLFormElement) getScriptableFor(form);
    }

    /**
     * Returns the type of this element.
     *
     * @return the string "output"
     */
    @JsxGetter
    public String getType() {
        return "output";
    }

    /**
     * {@inheritDoc}
     */
    @JsxGetter
    @Override
    public String getValue() {
        return getDomNodeOrDie().getValue();
    }

    /**
     * {@inheritDoc}
     */
    @JsxSetter
    @Override
    public void setValue(final Object newValue) {
        getDomNodeOrDie().setValue(JavaScriptEngine.toString(newValue));
    }

    /**
     * Returns the default value.
     *
     * @return the default value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLOutputElement/defaultValue">MDN Documentation</a>
     */
    @JsxGetter
    public String getDefaultValue() {
        return getDomNodeOrDie().getDefaultValue();
    }

    /**
     * Sets the default value.
     *
     * @param defaultValue the new default value
     */
    @JsxSetter
    public void setDefaultValue(final String defaultValue) {
        getDomNodeOrDie().setDefaultValue(defaultValue);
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
     * Returns the message describing why the element's value fails constraint
     * validation, or "" if it's valid or barred from validation.
     * @return the validation message
     */
    @JsxGetter
    public String getValidationMessage() {
        return ValidatableHTMLElement.getValidationMessage(getDomNodeOrDie());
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
     * Returns whether the element is a candidate for constraint validation.
     * @return whether the element is a candidate for constraint validation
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
     * {@inheritDoc}
     */
    @Override
    public HtmlOutput getDomNodeOrDie() {
        return (HtmlOutput) super.getDomNodeOrDie();
    }

    /**
     * Returns the {@code htmlFor} property.
     *
     * @return the live list with the tokens of the {@code for} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLOutputElement/htmlFor">MDN Documentation</a>
     */
    @JsxGetter
    public DOMTokenList getHtmlFor() {
        if (htmlFor_ == null) {
            htmlFor_ = new DOMTokenList(this, "for");
        }
        return htmlFor_;
    }

    /**
     * Sets the {@code htmlFor} property; like in the browsers this sets the attribute.
     *
     * @param htmlFor the new value
     */
    @JsxSetter
    public void setHtmlFor(final Object htmlFor) {
        getDomNodeOrDie().setAttribute("for", JavaScriptEngine.toString(htmlFor));
    }
}
