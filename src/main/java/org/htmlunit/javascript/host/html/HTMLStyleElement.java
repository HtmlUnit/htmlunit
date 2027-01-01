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
package org.htmlunit.javascript.host.html;

import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;

import org.htmlunit.css.CssStyleSheet;
import org.htmlunit.html.HtmlStyle;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.css.CSSStyleSheet;
import org.htmlunit.javascript.host.dom.DOMTokenList;

/**
 * The JavaScript object {@code HTMLStyleElement}.
 *
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLStyleElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlStyle.class)
public class HTMLStyleElement extends HTMLElement {

    private CSSStyleSheet sheet_;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the {@code sheet} property.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLStyleElement/sheet">MDN Documentation</a>
     * @return the associated sheet or {@code null} if this element is not part of the document or the
     *         type is not {@code text/css}
     */
    @JsxGetter(propertyName = "sheet")
    public CSSStyleSheet getSheet_js() {
        return hasSheet() ? getSheet() : null;
    }

    private boolean hasSheet() {
        final HtmlStyle style = (HtmlStyle) getDomNodeOrDie();
        return style.isAttachedToPage() && style.isStyleSheet();
    }

    /**
     * Gets the associated sheet.
     * @return the sheet
     */
    public CSSStyleSheet getSheet() {
        final CssStyleSheet sheet = ((HtmlStyle) getDomNodeOrDie()).getSheet();
        // there is a new one if the content was changed
        if (sheet_ == null || sheet_.getCssStyleSheet() != sheet) {
            sheet_ = new CSSStyleSheet(this, getTopLevelScope(getParentScope()), sheet);
        }
        return sheet_;
    }

    /**
     * Returns the value of the {@code type} property.
     * @return the value of the {@code type} property
     */
    @JsxGetter
    public String getType() {
        final HtmlStyle style = (HtmlStyle) getDomNodeOrDie();
        return style.getTypeAttribute();
    }

    /**
     * Sets the value of the {@code type} property.
     * @param type the {@code type} property value
     */
    @JsxSetter
    public void setType(final String type) {
        final HtmlStyle style = (HtmlStyle) getDomNodeOrDie();
        style.setTypeAttribute(type);
    }

    /**
     * Returns the value of the {@code media} property.
     * @return the value of the {@code media} property
     */
    @JsxGetter
    public String getMedia() {
        final HtmlStyle style = (HtmlStyle) getDomNodeOrDie();
        return style.getAttributeDirect("media");
    }

    /**
     * Sets the value of the {@code media} property.
     * @param media the {@code media} property value
     */
    @JsxSetter
    public void setMedia(final String media) {
        final HtmlStyle style = (HtmlStyle) getDomNodeOrDie();
        style.setAttribute("media", media);
    }

    /**
     * Returns the {@code disabled} property.
     * @return the {@code disabled} property
     */
    @Override
    @JsxGetter
    public boolean isDisabled() {
        return hasSheet() && !getSheet().getCssStyleSheet().isEnabled();
    }

    /**
     * Sets the {@code disabled} property.
     * @param disabled the {@code disabled} property value
     */
    @Override
    @JsxSetter
    public void setDisabled(final boolean disabled) {
        if (!hasSheet()) {
            return;
        }

        final CssStyleSheet sheet = getSheet().getCssStyleSheet();
        final boolean modified = disabled == sheet.isEnabled();
        sheet.setEnabled(!disabled);

        if (modified) {
            getDomNodeOrDie().getPage().clearComputedStyles();
        }
    }

    /**
     * Returns the {@code blocking} attribute.
     * @return the {@code blocking} attribute
     */
    @JsxGetter({CHROME, EDGE, FF})
    public DOMTokenList getBlocking() {
        return getTokenList("blocking");
    }

    /**
     * Sets the {@code blocking} attribute.
     * @param blocking the new value
     */
    @JsxSetter({CHROME, EDGE, FF})
    public void setBlocking(final Object blocking) {
        getDomNodeOrDie().setAttribute("blocking", JavaScriptEngine.toString(blocking));
    }
}
