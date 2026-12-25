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

import static org.htmlunit.BrowserVersionFeatures.HTMLTRACK_END_TAG_FORBIDDEN;

import org.htmlunit.html.HtmlTrack;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;

/**
 * The JavaScript object {@code HTMLTrackElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTrackElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlTrack.class)
public class HTMLTrackElement extends HTMLElement {

    /** Constant. */
    @JsxConstant
    public static final int NONE = 0;

    /** Constant. */
    @JsxConstant
    public static final int LOADING = 1;

    /** Constant. */
    @JsxConstant
    public static final int LOADED = 2;

    /** Constant. */
    @JsxConstant
    public static final int ERROR = 3;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isEndTagForbidden() {
        if (getBrowserVersion().hasFeature(HTMLTRACK_END_TAG_FORBIDDEN)) {
            return true;
        }
        return super.isEndTagForbidden();
    }

    /**
     * Returns the {@code label} property.
     *
     * @return the value of the {@code label} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTrackElement/label">MDN Documentation</a>
     */
    @JsxGetter
    public String getLabel() {
        return getDomNodeOrDie().getAttributeDirect("label");
    }

    /**
     * Sets the {@code label} property.
     *
     * @param label the new value
     */
    @JsxSetter
    public void setLabel(final String label) {
        getDomNodeOrDie().setAttribute("label", label);
    }

    /**
     * Returns the {@code srclang} property.
     *
     * @return the value of the {@code srclang} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTrackElement/srclang">MDN Documentation</a>
     */
    @JsxGetter
    public String getSrclang() {
        return getDomNodeOrDie().getAttributeDirect("srclang");
    }

    /**
     * Sets the {@code srclang} property.
     *
     * @param srclang the new value
     */
    @JsxSetter
    public void setSrclang(final String srclang) {
        getDomNodeOrDie().setAttribute("srclang", srclang);
    }

    /**
     * Returns the {@code default} property.
     *
     * @return {@code true} if the {@code default} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTrackElement/default">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isDefault() {
        return getDomNodeOrDie().hasAttribute("default");
    }

    /**
     * Sets the {@code default} property.
     *
     * @param defaultValue the new value
     */
    @JsxSetter
    public void setDefault(final boolean defaultValue) {
        setBooleanAttribute("default", defaultValue);
    }

    /**
     * Returns the {@code kind} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTrackElement/kind">MDN Documentation</a>
     */
    @JsxGetter
    public String getKind() {
        return getKeywordAttribute("kind", "subtitles", "metadata",
                "subtitles", "captions", "descriptions", "chapters");
    }

    /**
     * Sets the {@code kind} property.
     *
     * @param kind the new value
     */
    @JsxSetter
    public void setKind(final String kind) {
        getDomNodeOrDie().setAttribute("kind", kind);
    }

    /**
     * Returns the {@code src} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTrackElement/src">MDN Documentation</a>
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
