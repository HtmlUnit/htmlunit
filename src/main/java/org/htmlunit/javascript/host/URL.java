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
package org.htmlunit.javascript.host;

import static org.htmlunit.BrowserVersionFeatures.JS_URL_FILE_WITHOUT_HOST;
import static org.htmlunit.BrowserVersionFeatures.JS_URL_PORT_HEX_LETTER_INVALID;

import java.net.MalformedURLException;
import java.util.List;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.htmlunit.BrowserVersion;
import org.htmlunit.Page;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxConstructorAlias;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.configuration.JsxStaticFunction;
import org.htmlunit.javascript.host.file.Blob;
import org.htmlunit.javascript.host.file.File;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.UrlUtils;

/**
 * JavaScript host object for {@code URL}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author cd alexndr
 * @author Lai Quang Duong
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/URL">MDN Documentation</a>
 */
@JsxClass
public class URL extends HtmlUnitScriptable {

    private java.net.URL url_;

    /**
     * Creates an instance of this object.
     *
     * @param url a string representing an absolute or relative URL.
     *        If {@code url} is a relative URL, {@code base} is required and will be used
     *        as the base URL. If {@code url} is an absolute URL, a given {@code base} will be ignored.
     * @param base a string representing the base URL to use when {@code url}
     *        is a relative URL. If not specified, it defaults to {@code ''}.
     */
    @JsxConstructor(requiredArguments = 1)
    @JsxConstructorAlias(alias = "webkitURL")
    public void jsConstructor(final String url, final Object base) {
        try {
            setUrl(parse(url, base));
        }
        catch (final MalformedURLException e) {
            throw JavaScriptEngine.typeError(e.toString(), e);
        }
    }

    /**
     * Parses the given url string.
     *
     * @param url a string representing an absolute or relative URL
     * @param base the optional base URL ({@code undefined} if missing)
     * @return the parsed URL
     * @throws MalformedURLException if the url or the base is not valid
     * @see <a href="https://url.spec.whatwg.org/#api-url-parser">URL Standard - API URL parser</a>
     */
    private static java.net.URL parse(final String url, final Object base) throws MalformedURLException {
        if (JavaScriptEngine.isUndefined(base)) {
            return UrlUtils.parseAbsoluteUrl(url);
        }
        return UrlUtils.parseUrl(url, JavaScriptEngine.toString(base));
    }

    /**
     * Sets the parsed url; in Firefox a file url has no host 'localhost', and Chrome encodes a '|' inside of the path.
     *
     * @param url the parsed url
     */
    private void setUrl(final java.net.URL url) {
        if ("file".equals(url.getProtocol()) && fileWithoutHost()) {
            url_ = UrlUtils.removeLocalhostFromFileUrl(url);
        }
        else if (url.getPath().indexOf('|') > -1) {
            // the internal url of URLSearchParams has no scope and therefore no browser version
            url_ = UrlUtils.encodePipeInPath(url, getBrowserVersion());
        }
        else {
            url_ = url;
        }
    }

    /**
     * Checks if the given url string is valid.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj the scriptable this object
     * @param args the arguments; the url and the optional base url
     * @param funObj the function object
     * @return {@code true} if the constructor accepts the arguments
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/URL/canParse_static">MDN Documentation</a>
     */
    @JsxStaticFunction
    public static boolean canParse(final Context cx, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function funObj) {
        return parseOrNull("canParse", args) != null;
    }

    /**
     * Creates a {@link URL} object; in contrast to the constructor this does not throw an exception
     * if the url is not valid.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj the scriptable this object
     * @param args the arguments; the url and the optional base url
     * @param funObj the function object
     * @return the new {@link URL} or {@code null} if the url is not valid
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/URL/parse_static">MDN Documentation</a>
     */
    @JsxStaticFunction
    public static URL parse(final Context cx, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function funObj) {
        final java.net.URL parsedUrl = parseOrNull("parse", args);
        if (parsedUrl == null) {
            return null;
        }

        final URL url = new URL();
        url.setParentScope(scope);
        url.setPrototype(ScriptableObject.getClassPrototype(scope, "URL"));
        url.setUrl(parsedUrl);
        return url;
    }

    /**
     * Parses the arguments of the static functions.
     *
     * @param functionName the name of the calling function for the error message
     * @param args the arguments; the url and the optional base url
     * @return the parsed URL or {@code null} if the url is not valid
     */
    private static java.net.URL parseOrNull(final String functionName, final Object[] args) {
        if (args.length == 0) {
            throw JavaScriptEngine.typeError(
                    "URL." + functionName + ": At least 1 argument required, but only 0 passed.");
        }

        final String url = JavaScriptEngine.toString(args[0]);
        try {
            return parse(url, args.length > 1 ? args[1] : JavaScriptEngine.UNDEFINED);
        }
        catch (final MalformedURLException e) {
            return null;
        }
    }

    /**
     * The URL.createObjectURL() static method creates a {@code DOMString} containing a URL
     * representing the object given as parameter.
     * The new object URL represents the specified {@link File} object or {@link Blob} object
     * and is registered in the {@link org.htmlunit.BlobUrlStore user-agent-wide blob URL store},
     * so it can be resolved from any document of the same client.
     *
     * @param fileOrBlob the {@link File} or {@link Blob} to create an object URL for
     * @return the object URL, or {@code null} if the argument is not a supported type
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/URL/createObjectURL_static">MDN Documentation</a>
     */
    @JsxStaticFunction
    public static String createObjectURL(final Object fileOrBlob) {
        if (!(fileOrBlob instanceof Blob blob)) {
            throw JavaScriptEngine.typeError("URL.createObjectURL: argument 1 is not a Blob.");
        }

        final WebWindow webWindow = getWindow(blob).getWebWindow();
        final Page page = webWindow.getEnclosedPage();
        final java.net.URL pageUrl = page.getUrl();

        String origin = "null";
        if (pageUrl != UrlUtils.URL_ABOUT_BLANK) {
            origin = UrlUtils.serializeOrigin(pageUrl);
        }

        final String blobUrl = "blob:" + origin + "/" + UUID.randomUUID();
        webWindow.getWebClient().getBlobUrlStore().put(blobUrl, blob, page);
        return blobUrl;
    }

    /**
     * Revokes a {@code blob:} URL, removing its entry from the blob URL store.
     *
     * @param objectURL the object URL previously returned by {@link #createObjectURL(Object)}
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/URL/revokeObjectURL_static">MDN Documentation</a>
     */
    @JsxStaticFunction
    public static void revokeObjectURL(final Scriptable objectURL) {
        final String url = JavaScriptEngine.toString(objectURL);
        if (!url.startsWith("blob:")) {
            return;
        }
        getWindow(objectURL).getWebWindow().getWebClient().getBlobUrlStore().remove(url);
    }

    /**
     * Returns the hash portion of the URL, containing a {@code #} followed by the fragment identifier.
     *
     * @return the hash portion of the URL, or an empty string if there is no fragment
     */
    @JsxGetter
    public String getHash() {
        if (url_ == null) {
            return null;
        }
        final String ref = url_.getRef();
        return org.htmlunit.util.StringUtils.isEmptyOrNull(ref) ? "" : "#" + ref;
    }

    /**
     * Sets the {@code hash} property.
     *
     * @param fragment the new hash value
     * @throws MalformedURLException if the resulting URL is malformed
     */
    @JsxSetter
    public void setHash(final String fragment) throws MalformedURLException {
        if (url_ == null) {
            return;
        }
        url_ = UrlUtils.getUrlWithNewRef(url_, org.htmlunit.util.StringUtils.isEmptyOrNull(fragment) ? null : fragment);
    }

    /**
     * Returns the host portion of the URL, consisting of the hostname and, if the port is non-empty,
     * a {@code :} followed by the port.
     *
     * @return the host
     */
    @JsxGetter
    public String getHost() {
        if (url_ == null) {
            return null;
        }
        final int port = url_.getPort();
        return url_.getHost() + (port == -1 ? "" : ":" + port);
    }

    /**
     * Sets the {@code host} property.
     *
     * @param host the new host value
     */
    @JsxSetter
    public void setHost(final String host) {
        if (url_ == null) {
            return;
        }

        url_ = UrlUtils.getUrlWithNewHostLikeSetter(url_, host,
                getBrowserVersion().hasFeature(JS_URL_PORT_HEX_LETTER_INVALID));
    }

    /**
     * Returns the hostname portion of the URL.
     *
     * @return the hostname
     */
    @JsxGetter
    public String getHostname() {
        if (url_ == null) {
            return null;
        }

        return url_.getHost();
    }

    /**
     * Sets the {@code hostname} property.
     *
     * @param hostname the new hostname value
     */
    @JsxSetter
    public void setHostname(final String hostname) {
        if (url_ == null) {
            return;
        }

        url_ = UrlUtils.getUrlWithNewHostnameLikeSetter(url_, hostname);
    }

    /**
     * Returns the full URL as a string.
     *
     * @return the full URL
     */
    @JsxGetter
    public String getHref() {
        if (url_ == null) {
            return null;
        }

        return jsToString();
    }

    /**
     * Sets the {@code href} property, navigating to the new URL.
     *
     * @param href the new URL string
     */
    @JsxSetter
    public void setHref(final String href) {
        if (url_ == null) {
            return;
        }

        try {
            setUrl(parse(href, JavaScriptEngine.UNDEFINED));
        }
        catch (final MalformedURLException e) {
            throw JavaScriptEngine.typeError(e.toString(), e);
        }
    }

    /**
     * Returns the origin of the URL.
     *
     * @return the origin
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getOrigin() {
        if (url_ == null) {
            return null;
        }

        final String protocol = url_.getProtocol();
        if ("blob".equals(protocol)) {
            // the origin of the url following 'blob:'
            try {
                final java.net.URL blobUrl =
                        UrlUtils.parseAbsoluteUrl(url_.toExternalForm().substring("blob:".length()));
                return blobUrl.getProtocol().startsWith("http") ? UrlUtils.serializeOrigin(blobUrl) : "null";
            }
            catch (final MalformedURLException e) {
                return "null";
            }
        }

        // an opaque origin is serialized as 'null'
        return UrlUtils.isSpecialScheme(protocol) ? UrlUtils.serializeOrigin(url_) : "null";
    }

    /**
     * Returns a {@link URLSearchParams} object providing access to the decoded query arguments of the URL.
     *
     * @return the search params
     */
    @JsxGetter
    public URLSearchParams getSearchParams() {
        if (url_ == null) {
            return null;
        }

        return initHostObject(new URLSearchParams(this));
    }

    /**
     * Returns the password specified before the domain name.
     *
     * @return the password, or an empty string if none is specified
     */
    @JsxGetter
    public String getPassword() {
        if (url_ == null) {
            return null;
        }

        final String userInfo = url_.getUserInfo();
        if (userInfo != null) {
            final int idx = userInfo.indexOf(':');
            if (idx > -1) {
                return userInfo.substring(idx + 1);
            }
        }

        return "";
    }

    /**
     * Sets the {@code password} property.
     *
     * @param password the new password value
     */
    @JsxSetter
    public void setPassword(final String password) {
        if (url_ == null) {
            return;
        }

        url_ = UrlUtils.getUrlWithNewUserPasswordLikeSetter(url_, password);
    }

    /**
     * Returns the pathname portion of the URL.
     *
     * @return the pathname
     */
    @JsxGetter
    public String getPathname() {
        if (url_ == null) {
            return null;
        }

        final String path = url_.getPath();
        return path.isEmpty() ? "/" : path;
    }

    /**
     * Sets the {@code pathname} property.
     *
     * @param path the new pathname value
     */
    @JsxSetter
    public void setPathname(final String path) {
        if (url_ == null) {
            return;
        }

        setUrl(UrlUtils.getUrlWithNewPathLikeSetter(url_, path));
    }

    /**
     * Returns the port number of the URL, or an empty string if no explicit port is specified.
     *
     * @return the port, or an empty string
     */
    @JsxGetter
    public String getPort() {
        if (url_ == null) {
            return null;
        }

        final int port = url_.getPort();
        return port == -1 ? "" : Integer.toString(port);
    }

    /**
     * Sets the {@code port} property.
     *
     * @param port the new port value, or an empty string to remove the port
     */
    @JsxSetter
    public void setPort(final String port) {
        if (url_ == null) {
            return;
        }

        url_ = UrlUtils.getUrlWithNewPortLikeSetter(url_, port,
                getBrowserVersion().hasFeature(JS_URL_PORT_HEX_LETTER_INVALID));
    }

    /**
     * Returns the protocol scheme of the URL, including the trailing {@code :}.
     *
     * @return the protocol
     */
    @JsxGetter
    public String getProtocol() {
        if (url_ == null) {
            return null;
        }
        final String protocol = url_.getProtocol();
        return protocol.isEmpty() ? "" : (protocol + ":");
    }

    /**
     * Sets the {@code protocol} property.
     *
     * @param protocol the new protocol value
     * @throws MalformedURLException if the resulting URL is malformed
     */
    @JsxSetter
    public void setProtocol(final String protocol) throws MalformedURLException {
        if (url_ == null || protocol.isEmpty()) {
            return;
        }

        final java.net.URL newUrl = UrlUtils.getUrlWithNewProtocolLikeSetter(url_, protocol, fileWithoutHost());
        if (newUrl != null) {
            url_ = newUrl;
        }
    }

    /**
     * Returns the query string, containing a {@code ?} followed by the URL's parameters.
     *
     * @return the search string, or an empty string if none
     */
    @JsxGetter
    public String getSearch() {
        if (url_ == null) {
            return null;
        }
        final String search = url_.getQuery();
        return org.htmlunit.util.StringUtils.isEmptyOrNull(search) ? "" : "?" + search;
    }

    /**
     * Sets the {@code search} property.
     *
     * @param search the new search string
     * @throws MalformedURLException if the resulting URL is malformed
     */
    @JsxSetter
    public void setSearch(final String search) throws MalformedURLException {
        if (url_ == null) {
            return;
        }

        String query;
        if (search == null
                || org.htmlunit.util.StringUtils.equalsChar('?', search)
                || org.htmlunit.util.StringUtils.isEmptyString(search)) {
            query = null;
        }
        else {
            if (search.charAt(0) == '?') {
                query = search.substring(1);
            }
            else {
                query = search;
            }
            query = UrlUtils.encodeQuery(query);
        }

        url_ = UrlUtils.getUrlWithNewQuery(url_, query);
    }

    /**
     * Sets the {@code search} property from a list of {@link NameValuePair}s.
     *
     * @param nameValuePairs the pairs to encode as the query string
     * @throws MalformedURLException if the resulting URL is malformed
     */
    public void setSearch(final List<NameValuePair> nameValuePairs) throws MalformedURLException {
        final StringBuilder newSearch = new StringBuilder();
        for (final NameValuePair nameValuePair : nameValuePairs) {
            if (newSearch.length() > 0) {
                newSearch.append('&');
            }
            newSearch
                .append(UrlUtils.encodeQueryPart(nameValuePair.getName()))
                .append('=')
                .append(UrlUtils.encodeQueryPart(nameValuePair.getValue()));
        }

        url_ = UrlUtils.getUrlWithNewQuery(url_, newSearch.toString());
    }

    /**
     * Returns the username specified before the domain name.
     *
     * @return the username, or an empty string if none is specified
     */
    @JsxGetter
    public String getUsername() {
        if (url_ == null) {
            return null;
        }

        final String userInfo = url_.getUserInfo();
        if (userInfo == null) {
            return "";
        }

        return StringUtils.substringBefore(userInfo, ':');
    }

    /**
     * Sets the {@code username} property.
     *
     * @param username the new username value
     */
    @JsxSetter
    public void setUsername(final String username) {
        if (url_ == null) {
            return;
        }
        url_ = UrlUtils.getUrlWithNewUserNameLikeSetter(url_, username);
    }

    /**
     * Returns the default string representation of this URL.
     *
     * @param hint the type hint
     * @return the URL as a string
     * @see org.htmlunit.javascript.HtmlUnitScriptable#getDefaultValue(java.lang.Class)
     */
    @Override
    public Object getDefaultValue(final Class<?> hint) {
        if (url_ == null) {
            return super.getDefaultValue(hint);
        }

        if (org.htmlunit.util.StringUtils.isEmptyOrNull(url_.getPath())) {
            return url_.toExternalForm() + "/";
        }
        return url_.toExternalForm();
    }

    /**
     * Returns a serialized version of the URL. In practice this is equivalent to {@link #jsToString()}.
     *
     * @return the serialized URL string
     */
    @JsxFunction
    public String toJSON() {
        return jsToString();
    }

    /**
     * Returns the URL as a string.
     *
     * @return the URL string
     */
    @JsxFunction(functionName = "toString")
    public String jsToString() {
        if (org.htmlunit.util.StringUtils.isEmptyOrNull(url_.getPath())) {
            try {
                return UrlUtils.serialize(UrlUtils.getUrlWithNewPath(url_, "/"));
            }
            catch (final MalformedURLException e) {
                return UrlUtils.serialize(url_);
            }
        }
        return UrlUtils.serialize(url_);
    }

    private boolean fileWithoutHost() {
        // the browser version is not available for internal instances without scope (e.g. of URLSearchParams)
        final BrowserVersion browserVersion = getBrowserVersion();
        return browserVersion != null && browserVersion.hasFeature(JS_URL_FILE_WITHOUT_HOST);
    }
}
