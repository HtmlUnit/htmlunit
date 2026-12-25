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

import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;

import org.htmlunit.html.HtmlVideo;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.util.HtmlUtils;

/**
 * The JavaScript object {@code HTMLVideoElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLVideoElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlVideo.class)
public class HTMLVideoElement extends HTMLMediaElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the {@code width} property.
     * @return the {@code width} property
     */
    @JsxGetter
    public int getWidth() {
        return HtmlUtils.parseNonNegativeInteger(getDomNodeOrDie().getAttributeDirect("width"), 0);
    }

    /**
     * Sets the {@code width} property.
     * @param width the {@code width} property
     */
    @JsxSetter
    public void setWidth(final int width) {
        // values greater than 2147483647 are negative here
        getDomNodeOrDie().setAttribute("width", Integer.toString(Math.max(0, width)));
    }

    /**
     * Returns the {@code height} property.
     * @return the {@code height} property
     */
    @JsxGetter
    public int getHeight() {
        return HtmlUtils.parseNonNegativeInteger(getDomNodeOrDie().getAttributeDirect("height"), 0);
    }

    /**
     * Sets the {@code height} property.
     * @param height the {@code height} property
     */
    @JsxSetter
    public void setHeight(final int height) {
        // values greater than 2147483647 are negative here
        getDomNodeOrDie().setAttribute("height", Integer.toString(Math.max(0, height)));
    }

    @Override
    protected String getNodeNameCustomize() {
        return "VIDEO";
    }

    /**
     * Returns the {@code playsInline} property.
     *
     * @return {@code true} if the {@code playsinline} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLVideoElement/playsInline">MDN Documentation</a>
     */
    @JsxGetter({CHROME, EDGE})
    public boolean isPlaysInline() {
        return getDomNodeOrDie().hasAttribute("playsinline");
    }

    /**
     * Sets the {@code playsInline} property.
     *
     * @param playsInline the new value
     */
    @JsxSetter({CHROME, EDGE})
    public void setPlaysInline(final boolean playsInline) {
        setBooleanAttribute("playsinline", playsInline);
    }

    /**
     * Returns the {@code poster} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLVideoElement/poster">MDN Documentation</a>
     */
    @JsxGetter
    public String getPoster() {
        return getUrlAttribute("poster");
    }

    /**
     * Sets the {@code poster} property.
     *
     * @param poster the new value
     */
    @JsxSetter
    public void setPoster(final String poster) {
        getDomNodeOrDie().setAttribute("poster", poster);
    }
}
