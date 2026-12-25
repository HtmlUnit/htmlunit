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

import org.htmlunit.html.HtmlOrderedList;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;

/**
 * The JavaScript object {@code HTMLOListElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLOListElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlOrderedList.class)
public class HTMLOListElement extends HTMLElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the value of the {@code type} property.
     * @return the value of the {@code type} property
     */
    @JsxGetter
    public String getType() {
        return getDomNodeOrDie().getAttributeDirect("type");
    }

    /**
     * Sets the value of the {@code type} property.
     * @param type the value of the {@code type} property
     */
    @JsxSetter
    public void setType(final String type) {
        getDomNodeOrDie().setAttribute("type", type);
    }

    /**
     * Returns the value of the {@code compact} attribute.
     * @return the value of the {@code compact} attribute
     */
    @JsxGetter
    public boolean isCompact() {
        return getDomNodeOrDie().hasAttribute("compact");
    }

    /**
     * Sets the value of the {@code compact} attribute.
     * @param compact the value of the {@code compact} attribute
     */
    @JsxSetter
    public void setCompact(final Object compact) {
        if (JavaScriptEngine.toBoolean(compact)) {
            getDomNodeOrDie().setAttribute("compact", "");
        }
        else {
            getDomNodeOrDie().removeAttribute("compact");
        }
    }

    /**
     * Returns the {@code reversed} property.
     *
     * @return {@code true} if the {@code reversed} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLOListElement/reversed">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isReversed() {
        return getDomNodeOrDie().hasAttribute("reversed");
    }

    /**
     * Sets the {@code reversed} property.
     *
     * @param reversed the new value
     */
    @JsxSetter
    public void setReversed(final boolean reversed) {
        setBooleanAttribute("reversed", reversed);
    }

    /**
     * Returns the {@code start} property.
     *
     * @return the number or 1 if there is no valid value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLOListElement/start">MDN Documentation</a>
     */
    @JsxGetter
    public int getStart() {
        return getIntAttribute("start", 1);
    }

    /**
     * Sets the {@code start} property.
     *
     * @param start the new value
     */
    @JsxSetter
    public void setStart(final int start) {
        getDomNodeOrDie().setAttribute("start", Integer.toString(start));
    }
}
