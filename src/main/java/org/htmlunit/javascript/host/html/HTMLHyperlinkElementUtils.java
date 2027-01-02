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

import static org.htmlunit.BrowserVersionFeatures.JS_URL_PORT_HEX_LETTER_INVALID;

import java.net.MalformedURLException;
import java.net.URL;

import org.htmlunit.BrowserVersion;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.UrlUtils;

/**
 * Implementation of the {@code HTMLHyperlinkElementUtils} mixin.
 * Provides URL decomposition property logic.
 * @see <a href="https://html.spec.whatwg.org/multipage/links.html#htmlhyperlinkelementutils">
 *      HTMLHyperlinkElementUtils</a>
 *
 * @author Lai Quang Duong
 * @author Ronald Brill
 */
final class HTMLHyperlinkElementUtils {

    /** A change of the url. */
    @FunctionalInterface
    interface UrlChange {

        /**
         * Creates the changed url.
         *
         * @param url the current url
         * @return the new url or {@code null} if there is nothing to change
         * @throws MalformedURLException if the new url is not valid
         */
        URL apply(URL url) throws MalformedURLException;
    }

    /**
     * Reads a part of the url.
     */
    @FunctionalInterface
    interface UrlPart {

        /**
         * Returns the part of the url.
         *
         * @param url the current url
         * @return the part
         * @throws MalformedURLException if the url is not valid
         */
        String get(URL url) throws MalformedURLException;
    }

    /**
     * Private ctor to keep Checkstyle happy.
     */
    private HTMLHyperlinkElementUtils() {
    }

    private static String getHrefAttribute(final HTMLElement element) {
        return element.getDomNodeOrDie().getAttributeDirect("href").trim();
    }

    /**
     * Returns the value of the {@code href} property.
     *
     * @param element the link
     * @return the serialized url, the value of the attribute if the url is not valid, or an empty string
     *         if there is no {@code href} attribute
     */
    static String getHref(final HTMLElement element) {
        final String href = getHrefAttribute(element);
        if (!DomElement.isAttributeDefined(href)) {
            return "";
        }

        try {
            return UrlUtils.serialize(getUrl(element));
        }
        catch (final MalformedURLException e) {
            return href;
        }
    }

    /**
     * Returns the current url of the link.
     *
     * @param element the link
     * @return the url
     * @throws MalformedURLException if there is no {@code href} attribute or the url is invalid
     */
    static URL getUrl(final HTMLElement element) throws MalformedURLException {
        final String href = getHrefAttribute(element);
        if (!DomElement.isAttributeDefined(href)) {
            throw new MalformedURLException("no href attribute");
        }

        final HtmlPage page = (HtmlPage) element.getDomNodeOrDie().getPage();
        return UrlUtils.encodePipeInPath(page.getFullyQualifiedUrl(href), element.getBrowserVersion());
    }

    /**
     * Returns a part of the url of the link.
     *
     * @param element the link
     * @param part the part to return
     * @return the part or an empty string if there is no valid url
     */
    static String getUrlPart(final HTMLElement element, final UrlPart part) {
        try {
            return part.get(getUrl(element));
        }
        catch (final MalformedURLException e) {
            return "";
        }
    }

    /**
     * Changes the url of the link; without a valid {@code href} this does nothing.
     *
     * @param element the link
     * @param change creates the new url
     */
    static void changeUrl(final HTMLElement element, final UrlChange change) {
        if (!element.getDomNodeOrDie().hasAttribute("href")) {
            return;
        }

        try {
            final URL newUrl = change.apply(getUrl(element));
            if (newUrl != null) {
                element.getDomNodeOrDie().setAttribute("href",
                        UrlUtils.encodePipeInPath(newUrl, element.getBrowserVersion()).toString());
            }
        }
        catch (final MalformedURLException ignored) {
            // the url is not changed
        }
    }

    /**
     * Returns the {@code host} component of the URL.
     * @param url the URL
     * @return the hostname and (if this is not the default one) the port
     */
    static String getHost(final URL url) {
        final String port = getPort(url);
        return port.isEmpty() ? url.getHost() : url.getHost() + ":" + port;
    }

    /**
     * Returns a new URL with the {@code host} set, or {@code null} if nothing changed.
     * @param url the current URL
     * @param host the new host (with or without port)
     * @param browserVersion the {@link BrowserVersion}
     * @return the new URL or {@code null}
     * @throws MalformedURLException if an error occurs
     */
    static URL setHost(final URL url, final String host, final BrowserVersion browserVersion)
            throws MalformedURLException {
        final URL newUrl = UrlUtils.getUrlWithNewHostLikeSetter(url, host,
                browserVersion.hasFeature(JS_URL_PORT_HEX_LETTER_INVALID));
        return newUrl == url ? null : newUrl;
    }

    /**
     * Returns a new URL with the {@code hostname} set, or {@code null} if nothing changed.
     * @param url the current URL
     * @param hostname the new hostname
     * @return the new URL or {@code null}
     * @throws MalformedURLException if an error occurs
     */
    static URL setHostname(final URL url, final String hostname) throws MalformedURLException {
        final URL newUrl = UrlUtils.getUrlWithNewHostnameLikeSetter(url, hostname);
        return newUrl == url ? null : newUrl;
    }

    /**
     * Returns the {@code port} component of the URL.
     * @param url the URL
     * @return the port or an empty string if this is the default one
     */
    static String getPort(final URL url) {
        final int port = url.getPort();
        return port == -1 || isDefaultPort(url.getProtocol(), port) ? "" : Integer.toString(port);
    }

    /**
     * Returns a new URL with the {@code port} set.
     * @param url the current URL
     * @param port the new port
     * @param browserVersion the {@link BrowserVersion}
     * @return the new URL
     * @throws MalformedURLException if an error occurs
     */
    static URL setPort(final URL url, final String port, final BrowserVersion browserVersion)
            throws MalformedURLException {
        return UrlUtils.getUrlWithNewPortLikeSetter(url, port,
                browserVersion.hasFeature(JS_URL_PORT_HEX_LETTER_INVALID));
    }

    /**
     * Returns the {@code search} component of the URL.
     * @param url the URL
     * @return the query string prefixed with {@code ?}, or empty string if no query
     */
    static String getSearch(final URL url) {
        final String query = url.getQuery();
        if (StringUtils.isEmptyOrNull(query)) {
            return "";
        }
        return "?" + query;
    }

    /**
     * Returns a new URL with the {@code search} component set.
     * @param url the current URL
     * @param search the new search value (with or without leading {@code ?})
     * @return the new URL
     * @throws MalformedURLException if an error occurs
     */
    static URL setSearch(final URL url, final String search) throws MalformedURLException {
        final String query;
        if (search == null
                || StringUtils.isEmptyString(search)
                || StringUtils.equalsChar('?', search)) {
            query = null;
        }
        else if (search.charAt(0) == '?') {
            query = search.substring(1);
        }
        else {
            query = search;
        }
        return UrlUtils.getUrlWithNewQuery(url, query);
    }

    /**
     * Returns the {@code hash} component of the URL.
     * @param url the URL
     * @return the fragment prefixed with {@code #}, or empty string if no fragment
     */
    static String getHash(final URL url) {
        final String hash = url.getRef();
        if (StringUtils.isEmptyOrNull(hash)) {
            return "";
        }
        return "#" + hash;
    }

    /**
     * Returns a new URL with the {@code hash} component set.
     * @param url the current URL
     * @param hash the new hash value; an empty value removes the hash
     * @return the new URL
     * @throws MalformedURLException if an error occurs
     */
    static URL setHash(final URL url, final String hash) throws MalformedURLException {
        return UrlUtils.getUrlWithNewRef(url, StringUtils.isEmptyOrNull(hash) ? null : hash);
    }

    /**
     * Returns the {@code hostname} component of the URL.
     * @param url the URL
     * @return the hostname
     */
    static String getHostname(final URL url) {
        return url.getHost();
    }

    /**
     * Returns a new URL with the {@code protocol} set, or {@code null}
     * if the protocol is invalid or should not be applied.
     * @param url the current URL
     * @param protocol the new protocol value (with or without trailing {@code :})
     * @param fileWithoutHost whether the host is removed if the scheme is changed to 'file' (like Firefox)
     * @return the new URL, or {@code null} if the protocol is invalid
     */
    static URL setProtocol(final URL url, final String protocol, final boolean fileWithoutHost) {
        if (protocol.isEmpty()) {
            return null;
        }

        final URL result = UrlUtils.getUrlWithNewProtocolLikeSetter(url, protocol, fileWithoutHost);
        if (result == null || result == url) {
            return null;
        }
        return result;
    }

    /**
     * Returns a new URL with the {@code pathname} set.
     * @param url the current URL
     * @param pathname the new pathname value
     * @return the new URL
     * @throws MalformedURLException if an error occurs
     */
    static URL setPathname(final URL url, final String pathname) throws MalformedURLException {
        return UrlUtils.getUrlWithNewPathLikeSetter(url, pathname);
    }

    /**
     * Returns the {@code username} component of the URL.
     * @param url the URL
     * @return the username, or empty string if no user info
     */
    static String getUsername(final URL url) {
        final String userInfo = url.getUserInfo();
        if (userInfo == null) {
            return "";
        }
        return StringUtils.substringBefore(userInfo, ":");
    }

    /**
     * Returns the {@code password} component of the URL.
     * @param url the URL
     * @return the password, or empty string if no user info
     */
    static String getPassword(final URL url) {
        final String userInfo = url.getUserInfo();
        if (userInfo == null) {
            return "";
        }
        return StringUtils.substringAfter(userInfo, ":");
    }

    /**
     * Checks whether the given port is the default port for the protocol.
     * @param protocol the protocol (e.g. {@code "http"}, {@code "https"})
     * @param port the port number
     * @return {@code true} if the port is the default for the protocol
     */
    static boolean isDefaultPort(final String protocol, final int port) {
        return ("http".equals(protocol) && port == 80)
                || ("https".equals(protocol) && port == 443);
    }
}
