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

import java.net.MalformedURLException;

import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlObject;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;

/**
 * The JavaScript object {@code HTMLObjectElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlObject.class)
public class HTMLObjectElement extends HTMLElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the {@code data} property; the url of the data attribute resolved against the
     * base url of the page (an empty attribute is resolved to the base url, a missing attribute
     * returns an empty string).
     * @return the {@code data} property
     */
    @JsxGetter
    public String getData() {
        final DomElement element = getDomNodeOrDie();
        final String data = element.getAttributeDirect("data");
        if (!DomElement.isAttributeDefined(data)) {
            return "";
        }
        if (element.getPage() instanceof HtmlPage page) {
            try {
                return page.getFullyQualifiedUrl(data).toExternalForm();
            }
            catch (final MalformedURLException e) {
                return data;
            }
        }
        return data;
    }

    /**
     * Sets the {@code data} attribute.
     * @param data the {@code data} attribute value
     */
    @JsxSetter
    public void setData(final String data) {
        getDomNodeOrDie().setAttribute("data", data);
    }

    /**
     * Gets the {@code border} attribute.
     * @return the {@code border} attribute
     */
    @JsxGetter
    public String getBorder() {
        return getDomNodeOrDie().getAttributeDirect("border");
    }

    /**
     * Sets the {@code border} attribute.
     * @param border the {@code border} attribute value
     */
    @JsxSetter
    public void setBorder(final String border) {
        getDomNodeOrDie().setAttribute("border", border);
    }

    /**
     * Gets the {@code classid} attribute.
     * @return the {@code classid} attribute
     */
    public String getClassid() {
        return getDomNodeOrDie().getAttributeDirect("classid");
    }

    /**
     * Sets the {@code classid} attribute.
     * @param classid the {@code classid} attribute value
     */
    public void setClassid(final String classid) {
        getDomNodeOrDie().setAttribute("classid", classid);
    }

    /**
     * Returns the value of the {@code width} property.
     * @return the value of the {@code width} property
     */
    @JsxGetter(propertyName = "width")
    public String getWidth_js() {
        return getWidthOrHeight("width", Boolean.TRUE);
    }

    /**
     * Sets the value of the {@code width} property.
     * @param width the value of the {@code width} property
     */
    @JsxSetter(propertyName = "width")
    public void setWidth_js(final String width) {
        setWidthOrHeight("width", width, true);
    }

    /**
     * Returns the value of the {@code height} property.
     * @return the value of the {@code height} property
     */
    @JsxGetter(propertyName = "height")
    public String getHeight_js() {
        return getWidthOrHeight("height", Boolean.TRUE);
    }

    /**
     * Sets the value of the {@code height} property.
     * @param height the value of the {@code height} property
     */
    @JsxSetter(propertyName = "height")
    public void setHeight_js(final String height) {
        setWidthOrHeight("height", height, true);
    }

    /**
     * Returns the value of the {@code align} property.
     * @return the value of the {@code align} property
     */
    @JsxGetter
    public String getAlign() {
        return getAlign(true);
    }

    /**
     * Sets the value of the {@code align} property.
     * @param align the value of the {@code align} property
     */
    @JsxSetter
    public void setAlign(final String align) {
        setAlign(align, false);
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
    public HtmlObject getDomNodeOrDie() {
        return (HtmlObject) super.getDomNodeOrDie();
    }

    /**
     * Returns the {@code archive} property.
     *
     * @return the value of the {@code archive} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/archive">MDN Documentation</a>
     */
    @JsxGetter
    public String getArchive() {
        return getDomNodeOrDie().getAttributeDirect("archive");
    }

    /**
     * Sets the {@code archive} property.
     *
     * @param archive the new value
     */
    @JsxSetter
    public void setArchive(final String archive) {
        getDomNodeOrDie().setAttribute("archive", archive);
    }

    /**
     * Returns the {@code code} property.
     *
     * @return the value of the {@code code} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/code">MDN Documentation</a>
     */
    @JsxGetter
    public String getCode() {
        return getDomNodeOrDie().getAttributeDirect("code");
    }

    /**
     * Sets the {@code code} property.
     *
     * @param code the new value
     */
    @JsxSetter
    public void setCode(final String code) {
        getDomNodeOrDie().setAttribute("code", code);
    }

    /**
     * Returns the {@code codeType} property.
     *
     * @return the value of the {@code codetype} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/codeType">MDN Documentation</a>
     */
    @JsxGetter
    public String getCodeType() {
        return getDomNodeOrDie().getAttributeDirect("codetype");
    }

    /**
     * Sets the {@code codeType} property.
     *
     * @param codeType the new value
     */
    @JsxSetter
    public void setCodeType(final String codeType) {
        getDomNodeOrDie().setAttribute("codetype", codeType);
    }

    /**
     * Returns the {@code standby} property.
     *
     * @return the value of the {@code standby} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/standby">MDN Documentation</a>
     */
    @JsxGetter
    public String getStandby() {
        return getDomNodeOrDie().getAttributeDirect("standby");
    }

    /**
     * Sets the {@code standby} property.
     *
     * @param standby the new value
     */
    @JsxSetter
    public void setStandby(final String standby) {
        getDomNodeOrDie().setAttribute("standby", standby);
    }

    /**
     * Returns the {@code type} property.
     *
     * @return the value of the {@code type} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/type">MDN Documentation</a>
     */
    @JsxGetter
    public String getType() {
        return getDomNodeOrDie().getAttributeDirect("type");
    }

    /**
     * Sets the {@code type} property.
     *
     * @param type the new value
     */
    @JsxSetter
    public void setType(final String type) {
        getDomNodeOrDie().setAttribute("type", type);
    }

    /**
     * Returns the {@code useMap} property.
     *
     * @return the value of the {@code usemap} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/useMap">MDN Documentation</a>
     */
    @JsxGetter
    public String getUseMap() {
        return getDomNodeOrDie().getAttributeDirect("usemap");
    }

    /**
     * Sets the {@code useMap} property.
     *
     * @param useMap the new value
     */
    @JsxSetter
    public void setUseMap(final String useMap) {
        getDomNodeOrDie().setAttribute("usemap", useMap);
    }

    /**
     * Returns the {@code declare} property.
     *
     * @return {@code true} if the {@code declare} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/declare">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isDeclare() {
        return getDomNodeOrDie().hasAttribute("declare");
    }

    /**
     * Sets the {@code declare} property.
     *
     * @param declare the new value
     */
    @JsxSetter
    public void setDeclare(final boolean declare) {
        setBooleanAttribute("declare", declare);
    }

    /**
     * Returns the {@code hspace} property.
     *
     * @return the number or 0 if there is no valid value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/hspace">MDN Documentation</a>
     */
    @JsxGetter
    public int getHspace() {
        return getUnsignedIntAttribute("hspace", 0);
    }

    /**
     * Sets the {@code hspace} property.
     *
     * @param hspace the new value
     */
    @JsxSetter
    public void setHspace(final int hspace) {
        getDomNodeOrDie().setAttribute("hspace", Integer.toString(Math.max(hspace, 0)));
    }

    /**
     * Returns the {@code vspace} property.
     *
     * @return the number or 0 if there is no valid value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/vspace">MDN Documentation</a>
     */
    @JsxGetter
    public int getVspace() {
        return getUnsignedIntAttribute("vspace", 0);
    }

    /**
     * Sets the {@code vspace} property.
     *
     * @param vspace the new value
     */
    @JsxSetter
    public void setVspace(final int vspace) {
        getDomNodeOrDie().setAttribute("vspace", Integer.toString(Math.max(vspace, 0)));
    }

    /**
     * Returns the {@code codeBase} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLObjectElement/codeBase">MDN Documentation</a>
     */
    @JsxGetter
    public String getCodeBase() {
        return getUrlAttribute("codebase");
    }

    /**
     * Sets the {@code codeBase} property.
     *
     * @param codeBase the new value
     */
    @JsxSetter
    public void setCodeBase(final String codeBase) {
        getDomNodeOrDie().setAttribute("codebase", codeBase);
    }
}
