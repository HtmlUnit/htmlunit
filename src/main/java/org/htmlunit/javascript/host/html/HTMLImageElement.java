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

import java.io.IOException;

import org.htmlunit.SgmlPage;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlImage;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;

/**
 * The JavaScript object {@code HTMLImageElement}.
 *
 * @author Mike Bowler
 * @author George Murnock
 * @author Chris Erskine
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlImage.class)
public class HTMLImageElement extends HTMLElement {

    private boolean endTagForbidden_ = true;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeError("Invalid constructor.");
    }

    /**
     * The constructor {@code Image()}.
     *
     * @param width the optional width
     * @param height the optional height
     * @see <a href="https://html.spec.whatwg.org/multipage/embedded-content.html#dom-image">HTML Standard -
     *        Image()</a>
     */
    public void jsConstructorImage(final Object width, final Object height) {
        final SgmlPage page = (SgmlPage) getWindow().getWebWindow().getEnclosedPage();
        final DomElement fake =
                page.getWebClient().getPageCreator().getHtmlParser()
                    .getFactory(HtmlImage.TAG_NAME)
                    .createElement(page, HtmlImage.TAG_NAME, null);
        setDomNode(fake);

        if (!JavaScriptEngine.isUndefined(width)) {
            fake.setAttribute("width", Integer.toString(Math.max(0, JavaScriptEngine.toInt32(width))));
        }
        if (!JavaScriptEngine.isUndefined(height)) {
            fake.setAttribute("height", Integer.toString(Math.max(0, JavaScriptEngine.toInt32(height))));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setDomNode(final DomNode domNode) {
        super.setDomNode(domNode);
        if ("image".equalsIgnoreCase(domNode.getLocalName())) {
            endTagForbidden_ = false;
        }
    }

    /**
     * Sets the {@code src} attribute.
     * @param src the {@code src} attribute value
     */
    @JsxSetter
    public void setSrc(final String src) {
        final HtmlElement img = getDomNodeOrDie();
        img.setAttribute(DomElement.SRC_ATTRIBUTE, src);
    }

    /**
     * Returns the value of the {@code src} attribute.
     * @return the value of the {@code src} attribute
     */
    @JsxGetter
    public String getSrc() {
        return getUrlAttribute("src");
    }

    /**
     * Sets the {@code onload} event handler for this element.
     * @param onload the {@code onload} event handler for this element
     */
    @Override
    public void setOnload(final Object onload) {
        super.setOnload(onload);

        // maybe the onload handler was not called so far
        final HtmlImage img = (HtmlImage) getDomNodeOrDie();
        img.doOnLoad();
    }

    /**
     * Returns the value of the {@code alt} property.
     * @return the value of the {@code alt} property
     */
    @JsxGetter
    public String getAlt() {
        return getDomNodeOrDie().getAttributeDirect("alt");
    }

    /**
     * Sets the value of the {@code alt} property.
     * @param alt the {@code alt} property value
     */
    @JsxSetter
    public void setAlt(final String alt) {
        getDomNodeOrDie().setAttribute("alt", alt);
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
    @JsxGetter
    public int getWidth() {
        final HtmlImage img = (HtmlImage) getDomNodeOrDie();
        return img.getWidthOrDefault();
    }

    /**
     * Sets the value of the {@code width} property.
     * @param width the value of the {@code width} property
     */
    @JsxSetter
    public void setWidth(final int width) {
        setUnsignedIntAttribute("width", width, 0);
    }

    /**
     * Returns the value of the {@code height} property.
     * @return the value of the {@code height} property
     */
    @JsxGetter
    public int getHeight() {
        final HtmlImage img = (HtmlImage) getDomNodeOrDie();
        return img.getHeightOrDefault();
    }

    /**
     * Sets the value of the {@code height} property.
     * @param height the value of the {@code height} property
     */
    @JsxSetter
    public void setHeight(final int height) {
        setUnsignedIntAttribute("height", height, 0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isEndTagForbidden() {
        return endTagForbidden_;
    }

    /**
     * Support for the image.complete() property.
     * @return the value of the {@code complete} property
     */
    @JsxGetter
    public boolean isComplete() {
        return ((HtmlImage) getDomNodeOrDie()).isComplete();
    }

    /**
     * Returns the value of the {@code naturalWidth} property.
     * @return the value of the {@code naturalWidth} property
     */
    @JsxGetter
    public int getNaturalWidth() {
        final HtmlImage img = (HtmlImage) getDomNodeOrDie();
        try {
            return img.getWidth();
        }
        catch (final IOException e) {
            return 0;
        }
    }

    /**
     * Returns the value of the {@code naturalHeight} property.
     * @return the value of the {@code naturalHeight} property
     */
    @JsxGetter
    public int getNaturalHeight() {
        final HtmlImage img = (HtmlImage) getDomNodeOrDie();
        try {
            return img.getHeight();
        }
        catch (final IOException e) {
            return 0;
        }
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
     * Returns the {@code sizes} property.
     *
     * @return the value of the {@code sizes} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/sizes">MDN Documentation</a>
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
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/srcset">MDN Documentation</a>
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
     * Returns the {@code useMap} property.
     *
     * @return the value of the {@code usemap} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/useMap">MDN Documentation</a>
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
     * Returns the {@code isMap} property.
     *
     * @return {@code true} if the {@code ismap} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/isMap">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isIsMap() {
        return getDomNodeOrDie().hasAttribute("ismap");
    }

    /**
     * Sets the {@code isMap} property.
     *
     * @param isMap the new value
     */
    @JsxSetter
    public void setIsMap(final boolean isMap) {
        setBooleanAttribute("ismap", isMap);
    }

    /**
     * Returns the {@code hspace} property.
     *
     * @return the number or 0 if there is no valid value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/hspace">MDN Documentation</a>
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
        setUnsignedIntAttribute("hspace", hspace, 0);
    }

    /**
     * Returns the {@code vspace} property.
     *
     * @return the number or 0 if there is no valid value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/vspace">MDN Documentation</a>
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
        setUnsignedIntAttribute("vspace", vspace, 0);
    }

    /**
     * Returns the {@code crossOrigin} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/crossOrigin">MDN Documentation</a>
     */
    @JsxGetter
    public String getCrossOrigin() {
        return getCrossOriginAttribute();
    }

    /**
     * Sets the {@code crossOrigin} property.
     *
     * @param crossOrigin the new value
     */
    @JsxSetter
    public void setCrossOrigin(final Object crossOrigin) {
        setNullableAttribute("crossorigin", crossOrigin);
    }

    /**
     * Returns the {@code decoding} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/decoding">MDN Documentation</a>
     */
    @JsxGetter
    public String getDecoding() {
        return getKeywordAttribute("decoding", "auto", "auto", "sync", "async");
    }

    /**
     * Sets the {@code decoding} property.
     *
     * @param decoding the new value
     */
    @JsxSetter
    public void setDecoding(final String decoding) {
        getDomNodeOrDie().setAttribute("decoding", decoding);
    }

    /**
     * Returns the {@code fetchPriority} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/fetchPriority">MDN Documentation</a>
     */
    @JsxGetter
    public String getFetchPriority() {
        return getKeywordAttribute("fetchpriority", "auto", "auto", "high", "low");
    }

    /**
     * Sets the {@code fetchPriority} property.
     *
     * @param fetchPriority the new value
     */
    @JsxSetter
    public void setFetchPriority(final String fetchPriority) {
        getDomNodeOrDie().setAttribute("fetchpriority", fetchPriority);
    }

    /**
     * Returns the {@code loading} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/loading">MDN Documentation</a>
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
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/longDesc">MDN Documentation</a>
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
     * Returns the {@code lowsrc} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/lowsrc">MDN Documentation</a>
     */
    @JsxGetter
    public String getLowsrc() {
        return getUrlAttribute("lowsrc");
    }

    /**
     * Sets the {@code lowsrc} property.
     *
     * @param lowsrc the new value
     */
    @JsxSetter
    public void setLowsrc(final String lowsrc) {
        getDomNodeOrDie().setAttribute("lowsrc", lowsrc);
    }

    /**
     * Returns the {@code referrerPolicy} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLImageElement/referrerPolicy">MDN Documentation</a>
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
