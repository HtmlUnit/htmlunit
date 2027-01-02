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

import static org.htmlunit.BrowserVersionFeatures.JS_AREA_WITHOUT_HREF_FOCUSABLE;
import static org.htmlunit.BrowserVersionFeatures.JS_URL_FILE_WITHOUT_HOST;
import static org.htmlunit.html.DomElement.isAttributeDefined;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF_ESR;

import java.net.MalformedURLException;
import java.net.URL;

import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlArea;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.DOMTokenList;
import org.htmlunit.util.UrlUtils;

/**
 * The JavaScript object {@code HTMLAreaElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 * @author Lai Quang Duong
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLAreaElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlArea.class)
public class HTMLAreaElement extends HTMLElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Called, for instance, for implicit conversion to a string.
     * @see org.htmlunit.javascript.HtmlUnitScriptable#getDefaultValue(java.lang.Class)
     * @param hint the type hint
     * @return the default value
     */
    @Override
    public Object getDefaultValue(final Class<?> hint) {
        final HtmlElement element = getDomNodeOrNull();
        if (element == null) {
            return super.getDefaultValue(null);
        }
        return HTMLAnchorElement.getDefaultValue(element);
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
     * {@inheritDoc}
     */
    @Override
    protected boolean isEndTagForbidden() {
        return true;
    }

    /**
     * Returns the {@code type} attribute.
     * @return the {@code type} attribute
     */
    @JsxGetter({FF, FF_ESR})
    public String getType() {
        return getDomNodeOrDie().getAttributeDirect(DomElement.TYPE_ATTRIBUTE);
    }

    /**
     * Sets the {@code type} attribute.
     * @param type the {@code type} attribute value
     */
    @JsxSetter({FF, FF_ESR})
    public void setType(final String type) {
        getDomNodeOrDie().setAttribute(DomElement.TYPE_ATTRIBUTE, type);
    }

    /**
     * Returns the value of the {@code rel} property.
     * @return the value of the {@code rel} property
     */
    @JsxGetter
    public String getRel() {
        return getDomNodeOrDie().getAttributeDirect("rel");
    }

    /**
     * Sets the value of the {@code rel} property.
     * @param rel the {@code rel} property value
     */
    @JsxSetter
    public void setRel(final String rel) {
        getDomNodeOrDie().setAttribute("rel", rel);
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
     * Sets the focus to this element.
     */
    @Override
    public void focus() {
        // in reality this depends also on the visibility of the area itself
        final HtmlArea area = (HtmlArea) getDomNodeOrDie();
        final String hrefAttr = area.getHrefAttribute();

        if (isAttributeDefined(hrefAttr)
                || getBrowserVersion().hasFeature(JS_AREA_WITHOUT_HREF_FOCUSABLE)) {
            area.focus();
        }
    }

    /**
     * Returns the {@code coords} attribute.
     * @return the {@code coords} attribute
     */
    @JsxGetter
    public String getCoords() {
        return getDomNodeOrDie().getAttributeDirect("coords");
    }

    /**
     * Sets the {@code coords} attribute.
     * @param coords the {@code coords} attribute value
     */
    @JsxSetter
    public void setCoords(final String coords) {
        getDomNodeOrDie().setAttribute("coords", coords);
    }

    /**
     * Returns the {@code href} property.
     * @return the {@code href} property
     */
    @JsxGetter
    public String getHref() {
        return HTMLHyperlinkElementUtils.getHref(this);
    }

    /**
     * Sets the {@code href} property.
     * @param href the {@code href} value
     */
    @JsxSetter
    public void setHref(final String href) {
        getDomNodeOrDie().setAttribute("href", href);
    }

    /**
     * Returns the {@code protocol} property.
     * @return the {@code protocol} property
     */
    @JsxGetter
    public String getProtocol() {
        try {
            return HTMLHyperlinkElementUtils.getUrl(this).getProtocol() + ":";
        }
        catch (final MalformedURLException e) {
            return ":";
        }
    }

    /**
     * Sets the {@code protocol} property.
     * @param protocol the {@code protocol} value
     */
    @JsxSetter
    public void setProtocol(final String protocol) {
        HTMLHyperlinkElementUtils.changeUrl(this, url -> HTMLHyperlinkElementUtils.setProtocol(url, protocol,
                getBrowserVersion().hasFeature(JS_URL_FILE_WITHOUT_HOST)));
    }

    /**
     * Returns the {@code hostname} property.
     * @return the {@code hostname} property
     */
    @JsxGetter
    public String getHostname() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, HTMLHyperlinkElementUtils::getHostname);
    }

    /**
     * Sets the {@code hostname} property.
     * @param hostname the {@code hostname} value
     */
    @JsxSetter
    public void setHostname(final String hostname) {
        HTMLHyperlinkElementUtils.changeUrl(this, url -> HTMLHyperlinkElementUtils.setHostname(url, hostname));
    }

    /**
     * Returns the {@code host} property.
     * @return the {@code host} property
     */
    @JsxGetter
    public String getHost() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, HTMLHyperlinkElementUtils::getHost);
    }

    /**
     * Sets the {@code host} property.
     * @param host the {@code host} value
     */
    @JsxSetter
    public void setHost(final String host) {
        HTMLHyperlinkElementUtils.changeUrl(this, url ->
                HTMLHyperlinkElementUtils.setHost(url, host, getBrowserVersion()));
    }

    /**
     * Returns the {@code port} property.
     * @return the {@code port} property
     */
    @JsxGetter
    public String getPort() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, HTMLHyperlinkElementUtils::getPort);
    }

    /**
     * Sets the {@code port} property.
     * @param port the {@code port} value
     */
    @JsxSetter
    public void setPort(final String port) {
        HTMLHyperlinkElementUtils.changeUrl(this, url ->
                HTMLHyperlinkElementUtils.setPort(url, port, getBrowserVersion()));
    }

    /**
     * Returns the {@code pathname} property.
     * @return the {@code pathname} property
     */
    @JsxGetter
    public String getPathname() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, URL::getPath);
    }

    /**
     * Sets the {@code pathname} property.
     * @param pathname the {@code pathname} value
     */
    @JsxSetter
    public void setPathname(final String pathname) {
        HTMLHyperlinkElementUtils.changeUrl(this, url -> HTMLHyperlinkElementUtils.setPathname(url, pathname));
    }

    /**
     * Returns the {@code search} property.
     * @return the {@code search} property
     */
    @JsxGetter
    public String getSearch() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, HTMLHyperlinkElementUtils::getSearch);
    }

    /**
     * Sets the {@code search} property.
     * @param search the {@code search} value
     */
    @JsxSetter
    public void setSearch(final String search) {
        HTMLHyperlinkElementUtils.changeUrl(this, url -> HTMLHyperlinkElementUtils.setSearch(url, search));
    }

    /**
     * Returns the {@code hash} property.
     * @return the {@code hash} property
     */
    @JsxGetter
    public String getHash() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, HTMLHyperlinkElementUtils::getHash);
    }

    /**
     * Sets the {@code hash} property.
     * @param hash the {@code hash} value
     */
    @JsxSetter
    public void setHash(final String hash) {
        HTMLHyperlinkElementUtils.changeUrl(this, url -> HTMLHyperlinkElementUtils.setHash(url, hash));
    }

    /**
     * Returns the {@code origin} property.
     * @return the {@code origin} property
     */
    @JsxGetter
    public String getOrigin() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, url -> UrlUtils.getOriginOfUrl(url, getBrowserVersion()));
    }

    /**
     * Returns the {@code username} property.
     * @return the {@code username} property
     */
    @JsxGetter
    public String getUsername() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, HTMLHyperlinkElementUtils::getUsername);
    }

    /**
     * Sets the {@code username} property.
     * @param username the {@code username} value
     */
    @JsxSetter
    public void setUsername(final String username) {
        HTMLHyperlinkElementUtils.changeUrl(this, url -> UrlUtils.getUrlWithNewUserNameLikeSetter(url, username));
    }

    /**
     * Returns the {@code password} property.
     * @return the {@code password} property
     */
    @JsxGetter
    public String getPassword() {
        return HTMLHyperlinkElementUtils.getUrlPart(this, HTMLHyperlinkElementUtils::getPassword);
    }

    /**
     * Sets the {@code password} property.
     * @param password the {@code password} value
     */
    @JsxSetter
    public void setPassword(final String password) {
        HTMLHyperlinkElementUtils.changeUrl(this, url -> UrlUtils.getUrlWithNewUserPasswordLikeSetter(url, password));
    }

    /**
     * Returns the {@code download} property.
     *
     * @return the value of the {@code download} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLAreaElement/download">MDN Documentation</a>
     */
    @JsxGetter
    public String getDownload() {
        return getDomNodeOrDie().getAttributeDirect("download");
    }

    /**
     * Sets the {@code download} property.
     *
     * @param download the new value
     */
    @JsxSetter
    public void setDownload(final String download) {
        getDomNodeOrDie().setAttribute("download", download);
    }

    /**
     * Returns the {@code ping} property.
     *
     * @return the value of the {@code ping} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLAreaElement/ping">MDN Documentation</a>
     */
    @JsxGetter
    public String getPing() {
        return getDomNodeOrDie().getAttributeDirect("ping");
    }

    /**
     * Sets the {@code ping} property.
     *
     * @param ping the new value
     */
    @JsxSetter
    public void setPing(final String ping) {
        getDomNodeOrDie().setAttribute("ping", ping);
    }

    /**
     * Returns the {@code shape} property.
     *
     * @return the value of the {@code shape} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLAreaElement/shape">MDN Documentation</a>
     */
    @JsxGetter
    public String getShape() {
        return getDomNodeOrDie().getAttributeDirect("shape");
    }

    /**
     * Sets the {@code shape} property.
     *
     * @param shape the new value
     */
    @JsxSetter
    public void setShape(final String shape) {
        getDomNodeOrDie().setAttribute("shape", shape);
    }

    /**
     * Returns the {@code target} property.
     *
     * @return the value of the {@code target} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLAreaElement/target">MDN Documentation</a>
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
     * Returns the {@code noHref} property.
     *
     * @return {@code true} if the {@code nohref} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLAreaElement/noHref">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isNoHref() {
        return getDomNodeOrDie().hasAttribute("nohref");
    }

    /**
     * Sets the {@code noHref} property.
     *
     * @param noHref the new value
     */
    @JsxSetter
    public void setNoHref(final boolean noHref) {
        setBooleanAttribute("nohref", noHref);
    }

    /**
     * Returns the {@code referrerPolicy} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLAreaElement/referrerPolicy">MDN Documentation</a>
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
