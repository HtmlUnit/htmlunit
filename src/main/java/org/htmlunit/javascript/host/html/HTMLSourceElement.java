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

import org.htmlunit.html.HtmlSource;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;

/**
 * The JavaScript object {@code HTMLSourceElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSourceElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlSource.class)
public class HTMLSourceElement extends HTMLElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns whether the end tag is forbidden or not.
     * @see <a href="http://www.w3.org/TR/html4/index/elements.html">HTML 4 specs</a>
     * @return whether the end tag is forbidden or not
     */
    @Override
    protected boolean isEndTagForbidden() {
        return true;
    }

    /**
     * Returns the {@code media} property.
     *
     * @return the value of the {@code media} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSourceElement/media">MDN Documentation</a>
     */
    @JsxGetter
    public String getMedia() {
        return getDomNodeOrDie().getAttributeDirect("media");
    }

    /**
     * Sets the {@code media} property.
     *
     * @param media the new value
     */
    @JsxSetter
    public void setMedia(final String media) {
        getDomNodeOrDie().setAttribute("media", media);
    }

    /**
     * Returns the {@code sizes} property.
     *
     * @return the value of the {@code sizes} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSourceElement/sizes">MDN Documentation</a>
     */
    @JsxGetter
    public String getSizes() {
        return getDomNodeOrDie().getAttributeDirect("sizes");
    }

    /**
     * Sets the {@code sizes} property.
     *
     * @param sizes the new value
     */
    @JsxSetter
    public void setSizes(final String sizes) {
        getDomNodeOrDie().setAttribute("sizes", sizes);
    }

    /**
     * Returns the {@code srcset} property.
     *
     * @return the value of the {@code srcset} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSourceElement/srcset">MDN Documentation</a>
     */
    @JsxGetter
    public String getSrcset() {
        return getDomNodeOrDie().getAttributeDirect("srcset");
    }

    /**
     * Sets the {@code srcset} property.
     *
     * @param srcset the new value
     */
    @JsxSetter
    public void setSrcset(final String srcset) {
        getDomNodeOrDie().setAttribute("srcset", srcset);
    }

    /**
     * Returns the {@code type} property.
     *
     * @return the value of the {@code type} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSourceElement/type">MDN Documentation</a>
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
     * Returns the {@code height} property.
     *
     * @return the number or 0 if there is no valid value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSourceElement/height">MDN Documentation</a>
     */
    @JsxGetter
    public int getHeight() {
        return getUnsignedIntAttribute("height", 0);
    }

    /**
     * Sets the {@code height} property.
     *
     * @param height the new value
     */
    @JsxSetter
    public void setHeight(final int height) {
        getDomNodeOrDie().setAttribute("height", Integer.toString(Math.max(height, 0)));
    }

    /**
     * Returns the {@code width} property.
     *
     * @return the number or 0 if there is no valid value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSourceElement/width">MDN Documentation</a>
     */
    @JsxGetter
    public int getWidth() {
        return getUnsignedIntAttribute("width", 0);
    }

    /**
     * Sets the {@code width} property.
     *
     * @param width the new value
     */
    @JsxSetter
    public void setWidth(final int width) {
        getDomNodeOrDie().setAttribute("width", Integer.toString(Math.max(width, 0)));
    }

    /**
     * Returns the {@code src} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSourceElement/src">MDN Documentation</a>
     */
    @JsxGetter
    public String getSrc() {
        return getUrlAttribute("src");
    }

    /**
     * Sets the {@code src} property.
     *
     * @param src the new value
     */
    @JsxSetter
    public void setSrc(final String src) {
        getDomNodeOrDie().setAttribute("src", src);
    }
}
