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

import org.htmlunit.html.BaseFrameElement;
import org.htmlunit.html.FrameWindow;
import org.htmlunit.html.FrameWindow.PageDenied;
import org.htmlunit.html.HtmlFrame;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.CrossOriginAccess;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.WindowProxy;

/**
 * The JavaScript object {@code HTMLFrameElement}.
 *
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/frame">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlFrame.class)
public class HTMLFrameElement extends HTMLElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the value of the URL loaded in the frame.
     * @return the value of this attribute
     */
    @JsxGetter
    public String getSrc() {
        return getUrlAttribute("src");
    }

    /**
     * Sets the value of the source of the contained frame.
     * @param src the new value
     */
    @JsxSetter
    public void setSrc(final String src) {
        getFrame().setSrcAttribute(src);
    }

    /**
     * Returns the document the frame contains, if any.
     * @return {@code null} if no document is contained
     * @see <a href="http://www.mozilla.org/docs/dom/domref/dom_frame_ref4.html">Gecko DOM Reference</a>
     */
    @JsxGetter
    public DocumentProxy getContentDocument() {
        final FrameWindow frameWindow = getFrame().getEnclosedWindow();
        if (frameWindow == null || frameWindow.isClosed() || !getFrame().isAttachedToPage()
                || PageDenied.NONE != frameWindow.getPageDenied()) {
            return null;
        }
        // null if the document of the frame is not same origin-domain with the document
        // of the running script (e.g. a cross-origin, sandboxed or data: url frame)
        final Window frameJsWindow = frameWindow.getScriptableObject();
        if (!CrossOriginAccess.isAccessAllowed(frameJsWindow, getWindow())) {
            return null;
        }
        return frameJsWindow.getDocument_js();
    }

    /**
     * Returns the window the frame contains, if any.
     * @return the window
     * @see <a href="http://www.mozilla.org/docs/dom/domref/dom_frame_ref5.html">Gecko DOM Reference</a>
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/frame">MDN Documentation</a>
     */
    @JsxGetter
    public WindowProxy getContentWindow() {
        final FrameWindow frameWindow = getFrame().getEnclosedWindow();
        if (frameWindow == null || frameWindow.isClosed() || !getFrame().isAttachedToPage()) {
            return null;
        }
        return Window.getProxy(frameWindow);
    }

    /**
     * Returns the value of the name attribute.
     * @return the value of this attribute
     */
    @JsxGetter
    @Override
    public String getName() {
        return getFrame().getNameAttribute();
    }

    /**
     * Sets the value of the name attribute.
     * @param name the new value
     */
    @JsxSetter
    @Override
    public void setName(final String name) {
        getFrame().setNameAttribute(name);
    }

    private BaseFrameElement getFrame() {
        return (BaseFrameElement) getDomNodeOrDie();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isEndTagForbidden() {
        return true;
    }

    /**
     * Returns the {@code frameBorder} property.
     *
     * @return the value of the {@code frameborder} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFrameElement/frameBorder">MDN Documentation</a>
     */
    @JsxGetter
    public String getFrameBorder() {
        return getDomNodeOrDie().getAttributeDirect("frameborder");
    }

    /**
     * Sets the {@code frameBorder} property.
     *
     * @param frameBorder the new value
     */
    @JsxSetter
    public void setFrameBorder(final String frameBorder) {
        getDomNodeOrDie().setAttribute("frameborder", frameBorder);
    }

    /**
     * Returns the {@code marginHeight} property.
     *
     * @return the value of the {@code marginheight} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFrameElement/marginHeight">MDN Documentation</a>
     */
    @JsxGetter
    public String getMarginHeight() {
        return getDomNodeOrDie().getAttributeDirect("marginheight");
    }

    /**
     * Sets the {@code marginHeight} property.
     *
     * @param marginHeight the new value
     */
    @JsxSetter
    public void setMarginHeight(final Object marginHeight) {
        getDomNodeOrDie().setAttribute("marginheight",
                marginHeight == null ? "" : JavaScriptEngine.toString(marginHeight));
    }

    /**
     * Returns the {@code marginWidth} property.
     *
     * @return the value of the {@code marginwidth} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFrameElement/marginWidth">MDN Documentation</a>
     */
    @JsxGetter
    public String getMarginWidth() {
        return getDomNodeOrDie().getAttributeDirect("marginwidth");
    }

    /**
     * Sets the {@code marginWidth} property.
     *
     * @param marginWidth the new value
     */
    @JsxSetter
    public void setMarginWidth(final Object marginWidth) {
        getDomNodeOrDie().setAttribute("marginwidth",
                marginWidth == null ? "" : JavaScriptEngine.toString(marginWidth));
    }

    /**
     * Returns the {@code scrolling} property.
     *
     * @return the value of the {@code scrolling} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFrameElement/scrolling">MDN Documentation</a>
     */
    @JsxGetter
    public String getScrolling() {
        return getDomNodeOrDie().getAttributeDirect("scrolling");
    }

    /**
     * Sets the {@code scrolling} property.
     *
     * @param scrolling the new value
     */
    @JsxSetter
    public void setScrolling(final String scrolling) {
        getDomNodeOrDie().setAttribute("scrolling", scrolling);
    }

    /**
     * Returns the {@code noResize} property.
     *
     * @return {@code true} if the {@code noresize} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFrameElement/noResize">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isNoResize() {
        return getDomNodeOrDie().hasAttribute("noresize");
    }

    /**
     * Sets the {@code noResize} property.
     *
     * @param noResize the new value
     */
    @JsxSetter
    public void setNoResize(final boolean noResize) {
        setBooleanAttribute("noresize", noResize);
    }

    /**
     * Returns the {@code longDesc} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFrameElement/longDesc">MDN Documentation</a>
     */
    @JsxGetter
    public String getLongDesc() {
        return getUrlAttribute("longdesc");
    }

    /**
     * Sets the {@code longDesc} property.
     *
     * @param longDesc the new value
     */
    @JsxSetter
    public void setLongDesc(final String longDesc) {
        getDomNodeOrDie().setAttribute("longdesc", longDesc);
    }
}
