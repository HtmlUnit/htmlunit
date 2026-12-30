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

import static org.htmlunit.BrowserVersionFeatures.HTMLLINK_AS_AUDIO_VIDEO;
import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;

import java.net.MalformedURLException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.css.CssStyleSheet;
import org.htmlunit.html.HtmlLink;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.css.CSSStyleSheet;
import org.htmlunit.javascript.host.dom.DOMTokenList;

/**
 * The JavaScript object {@code HTMLLinkElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Sven Strickroth
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlLink.class)
public class HTMLLinkElement extends HTMLElement {

    private static final Log LOG = LogFactory.getLog(HTMLLinkElement.class);

    /**
     * The associated style sheet (only valid for links of type
     * <code>&lt;link rel="stylesheet" type="text/css" href="..." /&gt;</code>).
     */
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
     * {@inheritDoc}
     */
    @Override
    public HtmlLink getDomNodeOrDie() {
        return (HtmlLink) super.getDomNodeOrDie();
    }

    /**
     * Sets the {@code href} property.
     * @param href the {@code href} property value
     */
    @JsxSetter
    public void setHref(final String href) {
        getDomNodeOrDie().setAttribute("href", href);
    }

    /**
     * Returns the value of the {@code href} property.
     * @return the value of the {@code href} property
     */
    @JsxGetter
    public String getHref() {
        final HtmlLink link = getDomNodeOrDie();
        final String href = link.getHrefAttribute();
        if (href.isEmpty()) {
            return href;
        }
        try {
            return ((HtmlPage) link.getPage()).getFullyQualifiedUrl(href).toString();
        }
        catch (final MalformedURLException e) {
            return href;
        }
    }

    /**
     * Sets the {@code rel} property.
     * @param rel the {@code rel} property value
     */
    @JsxSetter
    public void setRel(final String rel) {
        getDomNodeOrDie().setAttribute("rel", rel);
    }

    /**
     * Returns the value of the {@code rel} property.
     * @return the value of the {@code rel} property
     */
    @JsxGetter
    public String getRel() {
        return getDomNodeOrDie().getRelAttribute();
    }

    /**
     * Sets the {@code rev} property.
     * @param rel the {@code rev} property value
     */
    @JsxSetter
    public void setRev(final String rel) {
        getDomNodeOrDie().setAttribute("rev", rel);
    }

    /**
     * Returns the value of the {@code rev} property.
     * @return the value of the {@code rev} property
     */
    @JsxGetter
    public String getRev() {
        return getDomNodeOrDie().getRevAttribute();
    }

    /**
     * Sets the {@code type} property.
     * @param type the {@code type} property value
     */
    @JsxSetter
    public void setType(final String type) {
        getDomNodeOrDie().setAttribute("type", type);
    }

    /**
     * Returns the value of the {@code type} property.
     * @return the value of the {@code type} property
     */
    @JsxGetter
    public String getType() {
        return getDomNodeOrDie().getTypeAttribute();
    }

    /**
     * Returns the {@code sheet} property.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/sheet">MDN Documentation</a>
     * @return the associated style sheet or {@code null} if this is not a link to a style sheet, the link
     *         is disabled or not part of the document, or the style sheet is not loaded so far
     */
    @JsxGetter(propertyName = "sheet")
    public CSSStyleSheet getSheet_js() {
        final HtmlLink link = getDomNodeOrDie();
        if (link.isAttachedToPage()
                && link.isStyleSheetLink()
                && !isDisabled()
                && link.isSheetLoaded()
                && link.getPage().getWebClient().getOptions().isCssEnabled()) {
            return getSheet();
        }
        return null;
    }

    /**
     * Returns the associated style sheet (only valid for links of type
     * <code>&lt;link rel="stylesheet" type="text/css" href="..." /&gt;</code>).
     * @return the associated style sheet
     */
    public CSSStyleSheet getSheet() {
        try {
            final CssStyleSheet sheet = getDomNodeOrDie().getSheet();
            // there is a new one if the link was removed and added again
            if (sheet_ == null || sheet_.getCssStyleSheet() != sheet) {
                sheet_ = new CSSStyleSheet(this, getTopLevelScope(getParentScope()), sheet);
            }
        }
        catch (final RuntimeException e) {
            // Got something unexpected; we can throw an exception in this case.
            LOG.error("RuntimeException loading stylesheet", e);
            throw JavaScriptEngine.reportRuntimeError("Exception: " + e, e);
        }
        catch (final Exception e) {
            // Got something unexpected; we can throw an exception in this case.
            LOG.error("Exception loading stylesheet", e);
            throw JavaScriptEngine.reportRuntimeError("Exception: " + e, e);
        }
        return sheet_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isEndTagForbidden() {
        return true;
    }

    /**
     * Returns the {@code relList} attribute.
     * @return the {@code relList} attribute
     */
    @JsxGetter
    public DOMTokenList getRelList() {
        return getTokenList("rel");
    }

    /**
     * Sets the {@code relList} attribute.
     * @param rel the {@code relList} attribute value
     */
    @JsxSetter
    public void setRelList(final Object rel) {
        if (JavaScriptEngine.isUndefined(rel)) {
            setRel("undefined");
            return;
        }
        setRel(JavaScriptEngine.toString(rel));
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxGetter
    public boolean isDisabled() {
        return super.isDisabled();
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxSetter
    public void setDisabled(final boolean disabled) {
        super.setDisabled(disabled);
    }

    /**
     * Returns the {@code charset} property.
     *
     * @return the value of the {@code charset} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/charset">MDN Documentation</a>
     */
    @JsxGetter
    public String getCharset() {
        return getDomNodeOrDie().getAttributeDirect("charset");
    }

    /**
     * Sets the {@code charset} property.
     *
     * @param charset the new value
     */
    @JsxSetter
    public void setCharset(final String charset) {
        getDomNodeOrDie().setAttribute("charset", charset);
    }

    /**
     * Returns the {@code hreflang} property.
     *
     * @return the value of the {@code hreflang} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/hreflang">MDN Documentation</a>
     */
    @JsxGetter
    public String getHreflang() {
        return getDomNodeOrDie().getAttributeDirect("hreflang");
    }

    /**
     * Sets the {@code hreflang} property.
     *
     * @param hreflang the new value
     */
    @JsxSetter
    public void setHreflang(final String hreflang) {
        getDomNodeOrDie().setAttribute("hreflang", hreflang);
    }

    /**
     * Returns the {@code imageSizes} property.
     *
     * @return the value of the {@code imagesizes} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/imageSizes">MDN Documentation</a>
     */
    @JsxGetter
    public String getImageSizes() {
        return getDomNodeOrDie().getAttributeDirect("imagesizes");
    }

    /**
     * Sets the {@code imageSizes} property.
     *
     * @param imageSizes the new value
     */
    @JsxSetter
    public void setImageSizes(final String imageSizes) {
        getDomNodeOrDie().setAttribute("imagesizes", imageSizes);
    }

    /**
     * Returns the {@code imageSrcset} property.
     *
     * @return the value of the {@code imagesrcset} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/imageSrcset">MDN Documentation</a>
     */
    @JsxGetter
    public String getImageSrcset() {
        return getDomNodeOrDie().getAttributeDirect("imagesrcset");
    }

    /**
     * Sets the {@code imageSrcset} property.
     *
     * @param imageSrcset the new value
     */
    @JsxSetter
    public void setImageSrcset(final String imageSrcset) {
        getDomNodeOrDie().setAttribute("imagesrcset", imageSrcset);
    }

    /**
     * Returns the {@code integrity} property.
     *
     * @return the value of the {@code integrity} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/integrity">MDN Documentation</a>
     */
    @JsxGetter
    public String getIntegrity() {
        return getDomNodeOrDie().getAttributeDirect("integrity");
    }

    /**
     * Sets the {@code integrity} property.
     *
     * @param integrity the new value
     */
    @JsxSetter
    public void setIntegrity(final String integrity) {
        getDomNodeOrDie().setAttribute("integrity", integrity);
    }

    /**
     * Returns the {@code media} property.
     *
     * @return the value of the {@code media} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/media">MDN Documentation</a>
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
     * Returns the {@code target} property.
     *
     * @return the value of the {@code target} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/target">MDN Documentation</a>
     */
    @JsxGetter
    public String getTarget() {
        return getDomNodeOrDie().getAttributeDirect("target");
    }

    /**
     * Sets the {@code target} property.
     *
     * @param target the new value
     */
    @JsxSetter
    public void setTarget(final String target) {
        getDomNodeOrDie().setAttribute("target", target);
    }

    /**
     * Returns the {@code as} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/as">MDN Documentation</a>
     */
    @JsxGetter
    public String getAs() {
        if (getBrowserVersion().hasFeature(HTMLLINK_AS_AUDIO_VIDEO)) {
            return getKeywordAttribute("as", "", "",
                    "audio", "fetch", "font", "image", "script", "style", "track", "video");
        }
        return getKeywordAttribute("as", "", "", "fetch", "font", "image", "script", "style", "track");
    }

    /**
     * Sets the {@code as} property.
     *
     * @param as the new value
     */
    @JsxSetter
    public void setAs(final String as) {
        getDomNodeOrDie().setAttribute("as", as);
    }

    /**
     * Returns the {@code crossOrigin} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/crossOrigin">MDN Documentation</a>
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
     * Returns the {@code fetchPriority} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/fetchPriority">MDN Documentation</a>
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
     * Returns the {@code referrerPolicy} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/referrerPolicy">MDN Documentation</a>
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

    /**
     * Returns the {@code sizes} property.
     *
     * @return the live list with the tokens of the {@code sizes} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/sizes">MDN Documentation</a>
     */
    @JsxGetter
    public DOMTokenList getSizes() {
        return getTokenList("sizes");
    }

    /**
     * Sets the {@code sizes} property; like in the browsers this sets the attribute.
     *
     * @param sizes the new value
     */
    @JsxSetter
    public void setSizes(final Object sizes) {
        getDomNodeOrDie().setAttribute("sizes", JavaScriptEngine.toString(sizes));
    }

    /**
     * Returns the {@code blocking} property.
     *
     * @return the live list with the tokens of the {@code blocking} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLLinkElement/blocking">MDN Documentation</a>
     */
    @JsxGetter({CHROME, EDGE, FF})
    public DOMTokenList getBlocking() {
        return getTokenList("blocking");
    }

    /**
     * Sets the {@code blocking} property; like in the browsers this sets the attribute.
     *
     * @param blocking the new value
     */
    @JsxSetter({CHROME, EDGE, FF})
    public void setBlocking(final Object blocking) {
        getDomNodeOrDie().setAttribute("blocking", JavaScriptEngine.toString(blocking));
    }
}
