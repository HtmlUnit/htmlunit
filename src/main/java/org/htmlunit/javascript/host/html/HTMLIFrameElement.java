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

import static org.htmlunit.BrowserVersionFeatures.JS_IFRAME_ALWAYS_EXECUTE_ONLOAD;

import org.htmlunit.html.BaseFrameElement;
import org.htmlunit.html.FrameWindow;
import org.htmlunit.html.FrameWindow.PageDenied;
import org.htmlunit.html.HtmlInlineFrame;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.CrossOriginAccess;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.WindowProxy;
import org.htmlunit.javascript.host.dom.DOMTokenList;
import org.htmlunit.javascript.host.event.Event;

/**
 * A JavaScript object for {@link HtmlInlineFrame}.
 *
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlInlineFrame.class)
public class HTMLIFrameElement extends HTMLElement {

    /** During {@link #setOnload(Object)}, was the element attached to the page. */
    private boolean isAttachedToPageDuringOnload_;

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
        isAttachedToPageDuringOnload_ = false;
    }

    /**
     * Returns the token list of the {@code sandbox} attribute.
     * @return the token list of the {@code sandbox} attribute
     */
    @JsxGetter
    public DOMTokenList getSandbox() {
        return getTokenList(BaseFrameElement.SANDBOX_ATTRIBUTE);
    }

    /**
     * Sets the value of the {@code sandbox} attribute; this does not affect the current document.
     * @param sandbox the new value
     */
    @JsxSetter
    public void setSandbox(final Object sandbox) {
        getDomNodeOrDie().setAttribute(BaseFrameElement.SANDBOX_ATTRIBUTE, JavaScriptEngine.toString(sandbox));
    }

    /**
     * Returns the value of the {@code srcdoc} attribute.
     * @return the value of the {@code srcdoc} attribute
     */
    @JsxGetter
    public String getSrcdoc() {
        return getDomNodeOrDie().getAttribute(BaseFrameElement.SRCDOC_ATTRIBUTE);
    }

    /**
     * Sets the value of the {@code srcdoc} attribute; this loads the content.
     * @param srcdoc the new value
     */
    @JsxSetter
    public void setSrcdoc(final String srcdoc) {
        getDomNodeOrDie().setAttribute(BaseFrameElement.SRCDOC_ATTRIBUTE, srcdoc);
        isAttachedToPageDuringOnload_ = false;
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
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/contentWindow">MDN Documentation</a>
     */
    @JsxGetter
    public WindowProxy getContentWindow() {
        final FrameWindow frameWin = getFrame().getEnclosedWindow();
        if (frameWin == null || frameWin.isClosed() || !getFrame().isAttachedToPage()) {
            return null;
        }
        return Window.getProxy(frameWin);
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
    public void setOnload(final Object eventHandler) {
        super.setOnload(eventHandler);
        isAttachedToPageDuringOnload_ = getDomNodeOrDie().isAttachedToPage();
    }

    /**
     * Returns the value of the {@code align} property.
     * @return the value of the {@code align} property
     */
    @JsxGetter
    public String getAlign() {
        return getDomNodeOrDie().getAttributeDirect("align");
    }

    /**
     * Sets the value of the {@code align} property.
     * @param align the value of the {@code align} property
     */
    @JsxSetter
    public void setAlign(final String align) {
        getDomNodeOrDie().setAttribute("align", align);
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
     * {@inheritDoc}
     */
    @Override
    public void executeEventLocally(final Event event) {
        // a load event dispatched by a script is always executed
        if (!Event.TYPE_LOAD.equals(event.getType()) || !event.isIsTrusted()
                || !isAttachedToPageDuringOnload_ || getBrowserVersion().hasFeature(JS_IFRAME_ALWAYS_EXECUTE_ONLOAD)) {
            super.executeEventLocally(event);
        }
    }

    /**
     * To be called when the frame is being refreshed.
     */
    public void onRefresh() {
        isAttachedToPageDuringOnload_ = false;
    }

    /**
     * Returns the {@code allow} property.
     *
     * @return the value of the {@code allow} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/allow">MDN Documentation</a>
     */
    @JsxGetter
    public String getAllow() {
        return getDomNodeOrDie().getAttributeDirect("allow");
    }

    /**
     * Sets the {@code allow} property.
     *
     * @param allow the new value
     */
    @JsxSetter
    public void setAllow(final String allow) {
        getDomNodeOrDie().setAttribute("allow", allow);
    }

    /**
     * Returns the {@code frameBorder} property.
     *
     * @return the value of the {@code frameborder} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/frameBorder">MDN Documentation</a>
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
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/marginHeight">MDN Documentation</a>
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
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/marginWidth">MDN Documentation</a>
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
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/scrolling">MDN Documentation</a>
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
     * Returns the {@code allowFullscreen} property.
     *
     * @return {@code true} if the {@code allowfullscreen} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/allowFullscreen">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isAllowFullscreen() {
        return getDomNodeOrDie().hasAttribute("allowfullscreen");
    }

    /**
     * Sets the {@code allowFullscreen} property.
     *
     * @param allowFullscreen the new value
     */
    @JsxSetter
    public void setAllowFullscreen(final boolean allowFullscreen) {
        setBooleanAttribute("allowfullscreen", allowFullscreen);
    }

    /**
     * Returns the {@code loading} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/loading">MDN Documentation</a>
     */
    @JsxGetter
    public String getLoading() {
        return getLoadingAttribute();
    }

    /**
     * Sets the {@code loading} property.
     *
     * @param loading the new value
     */
    @JsxSetter
    public void setLoading(final String loading) {
        getDomNodeOrDie().setAttribute("loading", loading);
    }

    /**
     * Returns the {@code longDesc} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/longDesc">MDN Documentation</a>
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

    /**
     * Returns the {@code referrerPolicy} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLIFrameElement/referrerPolicy">MDN Documentation</a>
     */
    @JsxGetter
    public String getReferrerPolicy() {
        return getReferrerPolicyAttribute();
    }

    /**
     * Sets the {@code referrerPolicy} property.
     *
     * @param referrerPolicy the new value
     */
    @JsxSetter
    public void setReferrerPolicy(final String referrerPolicy) {
        getDomNodeOrDie().setAttribute("referrerpolicy", referrerPolicy);
    }
}
