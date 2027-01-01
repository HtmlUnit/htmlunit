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
package org.htmlunit.javascript.host;

import static org.htmlunit.BrowserVersionFeatures.JS_LOCATION_JAVASCRIPT_URL_CROSS_ORIGIN_THROWS;
import static org.htmlunit.BrowserVersionFeatures.JS_LOCATION_PROTOCOL_UNCHANGED_NO_NAVIGATION;
import static org.htmlunit.BrowserVersionFeatures.JS_LOCATION_RELOAD_REFERRER;
import static org.htmlunit.BrowserVersionFeatures.JS_URL_PORT_HEX_LETTER_INVALID;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;

import org.htmlunit.BrowserVersion;
import org.htmlunit.Page;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.FunctionObject;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.TopLevel;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.FrameWindow;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.csp.ContentSecurityPolicy;
import org.htmlunit.javascript.HostFunction;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.HashChangeEvent;
import org.htmlunit.protocol.javascript.JavaScriptURLConnection;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.UrlUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JavaScript host object for {@code Location}.
 *
 * @author Mike Bowler
 * @author Michael Ottati
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Daniel Gredler
 * @author David K. Taylor
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 * @author Adam Afeltowicz
 * @author Atsushi Nakagawa
 * @author Lai Quang Duong
 * @author Kanoko Yamamoto
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location">MDN Documentation</a>
 */
@JsxClass
public class Location extends HtmlUnitScriptable {

    private static final Logger LOG = LoggerFactory.getLogger(Location.class);
    private static final String UNKNOWN = "null";

    /**
     * The window which owns this location object.
     */
    private Window window_;

    private static final Method METHOD_ASSIGN;
    private static final Method METHOD_RELOAD;
    private static final Method METHOD_REPLACE;
    private static final Method METHOD_TO_STRING;

    private static final Method GETTER_HASH;
    private static final Method SETTER_HASH;

    private static final Method GETTER_HOST;
    private static final Method SETTER_HOST;

    private static final Method GETTER_HOSTNAME;
    private static final Method SETTER_HOSTNAME;

    private static final Method GETTER_HREF;
    private static final Method SETTER_HREF;

    private static final Method GETTER_ORIGIN;

    private static final Method GETTER_PATHNAME;
    private static final Method SETTER_PATHNAME;

    private static final Method GETTER_PORT;
    private static final Method SETTER_PORT;

    private static final Method GETTER_PROTOCOL;
    private static final Method SETTER_PROTOCOL;

    private static final Method GETTER_SEARCH;
    private static final Method SETTER_SEARCH;

    static {
        try {
            METHOD_ASSIGN = Location.class.getDeclaredMethod("assign", String.class);
            METHOD_RELOAD = Location.class.getDeclaredMethod("reload", boolean.class);
            METHOD_REPLACE = Location.class.getDeclaredMethod("replace", String.class);
            METHOD_TO_STRING = Location.class.getDeclaredMethod("jsToString");

            GETTER_HASH = Location.class.getDeclaredMethod("getHash");
            SETTER_HASH = Location.class.getDeclaredMethod("setHash", String.class);

            GETTER_HOST = Location.class.getDeclaredMethod("getHost");
            SETTER_HOST = Location.class.getDeclaredMethod("setHost", String.class);

            GETTER_HOSTNAME = Location.class.getDeclaredMethod("getHostname");
            SETTER_HOSTNAME = Location.class.getDeclaredMethod("setHostname", String.class);

            GETTER_HREF = Location.class.getDeclaredMethod("getHref");
            SETTER_HREF = Location.class.getDeclaredMethod("setHref", String.class);

            GETTER_ORIGIN = Location.class.getDeclaredMethod("getOrigin");

            GETTER_PATHNAME = Location.class.getDeclaredMethod("getPathname");
            SETTER_PATHNAME = Location.class.getDeclaredMethod("setPathname", String.class);

            GETTER_PORT = Location.class.getDeclaredMethod("getPort");
            SETTER_PORT = Location.class.getDeclaredMethod("setPort", String.class);

            GETTER_PROTOCOL = Location.class.getDeclaredMethod("getProtocol");
            SETTER_PROTOCOL = Location.class.getDeclaredMethod("setProtocol", String.class);

            GETTER_SEARCH = Location.class.getDeclaredMethod("getSearch");
            SETTER_SEARCH = Location.class.getDeclaredMethod("setSearch", String.class);
        }
        catch (NoSuchMethodException | SecurityException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * The current hash (already encoded, without the leading '#'); cached locally to avoid modifying
     * the page's URL and forcing a page reload each time this changes.
     */
    private String hash_;

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Initializes this {@code Location}.
     *
     * @param scope the scope
     * @param window the window that this location belongs to
     * @param page the page that will become the enclosing page
     */
    public void initialize(final VarScope scope, final Window window, final Page page) {
        final int attributes = ScriptableObject.PERMANENT | ScriptableObject.READONLY;

        FunctionObject functionObject = new FunctionObject(METHOD_ASSIGN.getName(), METHOD_ASSIGN, scope);
        defineProperty(METHOD_ASSIGN.getName(), functionObject, attributes);

        functionObject = new HostFunction(METHOD_RELOAD.getName(), METHOD_RELOAD, scope, 0);
        defineProperty(METHOD_RELOAD.getName(), functionObject, attributes);

        functionObject = new FunctionObject(METHOD_REPLACE.getName(), METHOD_REPLACE, scope);
        defineProperty(METHOD_REPLACE.getName(), functionObject, attributes);

        functionObject = new FunctionObject(METHOD_TO_STRING.getName(), METHOD_TO_STRING, scope);
        defineProperty("toString", functionObject, attributes);

        defineProperty(scope, "hash", null, GETTER_HASH, SETTER_HASH, attributes);
        defineProperty(scope, "host", null, GETTER_HOST, SETTER_HOST, attributes);
        defineProperty(scope, "hostname", null, GETTER_HOSTNAME, SETTER_HOSTNAME, attributes);
        defineProperty(scope, "href", null, GETTER_HREF, SETTER_HREF, attributes);
        defineProperty(scope, "origin", null, GETTER_ORIGIN, null, attributes);
        defineProperty(scope, "pathname", null, GETTER_PATHNAME, SETTER_PATHNAME, attributes);
        defineProperty(scope, "port", null, GETTER_PORT, SETTER_PORT, attributes);
        defineProperty(scope, "protocol", null, GETTER_PROTOCOL, SETTER_PROTOCOL, attributes);
        defineProperty(scope, "search", null, GETTER_SEARCH, SETTER_SEARCH, attributes);

        window_ = window;
        if (window_ != null && page != null) {
            final String ref = page.getUrl().getRef();
            setHash(null, ref == null ? null : "#" + ref);
        }
    }

    /**
     * {@inheritDoc}
     * A script of a window that is not same origin-domain can only call {@code replace()}
     * (see {@link CrossOriginAccess}).
     */
    @Override
    public Object get(final String name, final Scriptable start) {
        if (!CrossOriginAccess.checkLocationRead(window_, name)) {
            return JavaScriptEngine.UNDEFINED;
        }
        return super.get(name, start);
    }

    /**
     * {@inheritDoc}
     * A script of a window that is not same origin-domain can only call {@code replace()}
     * (see {@link CrossOriginAccess}).
     */
    @Override
    public boolean has(final String name, final Scriptable start) {
        CrossOriginAccess.checkLocationHas(window_, name);
        return super.has(name, start);
    }

    /**
     * {@inheritDoc}
     * A script of a window that is not same origin-domain can only set {@code href}
     * (see {@link CrossOriginAccess}).
     */
    @Override
    public void put(final String name, final Scriptable start, final Object value) {
        CrossOriginAccess.checkLocationWrite(window_, name);
        super.put(name, start, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object getDefaultValue(final Class<?> hint) {
        if (getPrototype() != null
                && window_ != null
                && (hint == null || String.class.equals(hint))) {
            // toString() is not accessible for a script of a window that is not same origin-domain
            CrossOriginAccess.checkLocationRead(window_, "toString");
            return getHref();
        }
        return super.getDefaultValue(hint);
    }

    /**
     * Loads the new HTML document corresponding to the specified URL.
     *
     * @param url the URL of the new HTML document to load
     * @throws IOException if loading the specified location fails
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/assign">MDN Documentation</a>
     */
    public void assign(final String url) throws IOException {
        setHref(url);
    }

    /**
     * Reloads the current page, optionally forcing retrieval from the server even if
     * the browser cache contains the latest version of the document.
     *
     * @param force if {@code true}, force reload from the server; otherwise, the browser may reload from cache
     * @throws IOException if there is a problem reloading the page
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/reload">MDN Documentation</a>
     */
    public void reload(final boolean force) throws IOException {
        final WebWindow webWindow = window_.getWebWindow();
        final HtmlPage htmlPage = (HtmlPage) webWindow.getEnclosedPage();
        final WebRequest request = htmlPage.getWebResponse().getWebRequest();

        // update request url with location.href in case hash was changed;
        // toUrlUnsafe() supports the about: urls (e.g. about:srcdoc)
        request.setUrl(UrlUtils.toUrlUnsafe(getHref()));
        if (getBrowserVersion().hasFeature(JS_LOCATION_RELOAD_REFERRER)) {
            request.setRefererHeader(htmlPage.getUrl());
            request.setReferrerPolicy(htmlPage.getReferrerPolicy());
        }

        // the browsers always ask the server for the page (not for the scripts, ...)
        request.setCacheMode(WebRequest.CacheMode.NO_CACHE);

        webWindow.getWebClient().download(webWindow, "", request, false, null, "JS location.reload");
    }

    /**
     * Loads the document at the specified URL, replacing the current entry in the session history
     * so that the previous page cannot be reached via the back button.
     *
     * @param url the new URL to load
     * @throws IOException if loading the specified location fails
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/replace">MDN Documentation</a>
     */
    public void replace(final String url) throws IOException {
        window_.getWebWindow().getHistory().removeCurrent();
        setHref(url);
    }

    /**
     * Returns the location URL as a string.
     *
     * @return the location URL
     */
    public String jsToString() {
        if (window_ != null) {
            return getHref();
        }
        return "";
    }

    /**
     * Returns the full URL of the current page.
     *
     * @return the location URL
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/href">MDN Documentation</a>
     */
    public String getHref() {
        final WebWindow webWindow = window_.getWebWindow();
        final Page page = webWindow.getEnclosedPage();
        if (page == null) {
            return UNKNOWN;
        }
        try {
            URL url = page.getUrl();
            if (url.getUserInfo() != null) {
                // like the browsers, location never contains the credentials (document.URL does)
                url = UrlUtils.getUrlWithoutUserInfo(url);
            }
            if (hash_ != null) {
                // with '#' because the hash itself might start with a '#'
                url = UrlUtils.getUrlWithNewRef(url, "#" + hash_);
            }
            String s = url.toExternalForm();
            if (s.startsWith("file:/") && !s.startsWith("file:///")) {
                // Java (sometimes?) returns file URLs with a single slash; however, browsers return
                // three slashes. See http://www.cyanwerks.com/file-url-formats.html for more info.
                s = "file:///" + s.substring("file:/".length());
            }
            return s;
        }
        catch (final MalformedURLException e) {
            if (LOG.isErrorEnabled()) {
                LOG.error(e.getMessage(), e);
            }
            return page.getUrl().toExternalForm();
        }
    }

    /**
     * Sets the location URL to an entirely new value, navigating to the new page.
     *
     * @param newLocation the new location URL
     * @throws IOException if loading the specified location fails
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/href">MDN Documentation</a>
     */
    public void setHref(final String newLocation) throws IOException {
        final String script = JavaScriptURLConnection.getScript(newLocation);
        if (script != null) {
            final String jsUrl = JavaScriptURLConnection.JAVASCRIPT_PREFIX + script;

            // like the browsers, the script is only run if the page starting the navigation is
            // same origin-domain with the document of the navigated window
            final WebWindow targetWindow = window_.getWebWindow();
            if (!CrossOriginAccess.allowsJavaScriptUrl(CrossOriginAccess.getCurrentWindow(),
                    targetWindow, jsUrl, this)) {
                if (getBrowserVersion().hasFeature(JS_LOCATION_JAVASCRIPT_URL_CROSS_ORIGIN_THROWS)) {
                    throw JavaScriptEngine.asJavaScriptException(CrossOriginAccess.getCurrentWindow(),
                            "The current window does not have permission to navigate the target frame to '"
                            + jsUrl + "'.", DOMException.SECURITY_ERR);
                }
                return;
            }

            if (!(targetWindow.getEnclosedPage() instanceof HtmlPage page)) {
                return;
            }
            // like the browsers, the javascript: url is checked against the policy of the page
            // starting the navigation (e.g. the parent setting the location of a frame)
            // and against the policy of the page in the navigated window (the script runs there)
            final HtmlPage initiatorPage = getInitiatorPage(page);
            if (ContentSecurityPolicy.allowsJavaScriptUrl(initiatorPage, null, jsUrl)
                    && (initiatorPage == page
                        || ContentSecurityPolicy.allowsJavaScriptUrl(page, null, jsUrl))) {
                page.executeJavaScript(JavaScriptURLConnection.decodeScript(script), "new location value", 1);
            }
            return;
        }

        try {
            // we need to get the caller window to get the calling page
            WebWindow webWindow = ((Window) JavaScriptEngine.getTopCallScope().getGlobalThis()).getWebWindow();
            final HtmlPage callingPage = (HtmlPage) webWindow.getEnclosedPage();
            checkSandboxedNavigation(callingPage, window_.getWebWindow());

            final BrowserVersion browserVersion = webWindow.getWebClient().getBrowserVersion();

            URL url = callingPage.getFullyQualifiedUrl(newLocation);
            // fix for empty url
            if (StringUtils.isEmptyOrNull(newLocation)) {
                url = UrlUtils.getUrlWithNewRef(url, null);
            }
            url = upgradeInsecureRequest(callingPage, window_.getWebWindow(), url);

            // accessing to local resource is forbidden for security reason
            if (!callingPage.isLocalResourceAccessAllowed(url)) {
                webWindow.getWebClient().getIncorrectnessListener()
                        .notify("Not allowed to load local resource: " + url, this);
                return;
            }

            final WebRequest webRequest = new WebRequest(url,
                        browserVersion.getHtmlAcceptHeader(), browserVersion.getAcceptEncodingHeader());
            webRequest.setRefererHeader(callingPage.getUrl());
            webRequest.setReferrerPolicy(callingPage.getReferrerPolicy());

            webRequest.markAsNavigation(getUrl(), false);
            webRequest.setFetchModeOverride(WebRequest.FetchMode.NAVIGATE);
            upgradeInsecureRedirects(callingPage, window_.getWebWindow(), webRequest);

            webWindow = window_.getWebWindow();
            webWindow.getWebClient().download(webWindow, "", webRequest, true, null, "JS set location");
        }
        catch (final MalformedURLException e) {
            if (LOG.isErrorEnabled()) {
                LOG.error("setHref('" + newLocation + "') got MalformedURLException", e);
            }
            throw e;
        }
    }

    /**
     * Returns the page of the running script (the page starting a navigation).
     *
     * @param defaultPage the page to use if no script is running (or the page is not a html page)
     * @return the page
     */
    private static HtmlPage getInitiatorPage(final HtmlPage defaultPage) {
        final TopLevel scope = JavaScriptEngine.getTopCallScope();
        if (scope != null && scope.getGlobalThis() instanceof Window callingWindow
                && callingWindow.getWebWindow().getEnclosedPage() instanceof HtmlPage callingPage) {
            return callingPage;
        }
        return defaultPage;
    }

    /**
     * A sandboxed document is only allowed to navigate its own window and the windows of its
     * descendants; the top window only with 'allow-top-navigation'.
     *
     * @param callingPage the page navigating
     * @param targetWindow the window to be navigated
     */
    private void checkSandboxedNavigation(final HtmlPage callingPage, final WebWindow targetWindow) {
        if (!callingPage.isSandboxedNavigationAllowed(targetWindow)) {
            throw JavaScriptEngine.asJavaScriptException(window_,
                    "The document is sandboxed and lacks the 'allow-top-navigation' flag.",
                    DOMException.SECURITY_ERR);
        }
    }

    /**
     * Returns the search portion of the location URL (the portion following the {@code ?}).
     *
     * @return the search portion of the location URL
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/search">MDN Documentation</a>
     */
    public String getSearch() {
        final URL url = getUrl();
        final String search = url.getQuery();
        if (StringUtils.isEmptyOrNull(search)) {
            return "";
        }
        return "?" + search;
    }

    /**
     * Sets the search portion of the location URL (the portion following the {@code ?}).
     *
     * @param search the new search portion of the location URL; one leading '?' is ignored
     * @throws Exception if an error occurs
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/search">MDN Documentation</a>
     */
    public void setSearch(final String search) throws Exception {
        final String query = search.startsWith("?") ? search.substring(1) : search;
        setUrl(UrlUtils.getUrlWithNewQuery(getUrl(), UrlUtils.encodeQuery(query)));
    }

    /**
     * Returns the hash portion of the location URL (the portion following the {@code #}).
     *
     * @return the hash portion of the location URL
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/hash">MDN Documentation</a>
     */
    public String getHash() {
        if (StringUtils.isEmptyOrNull(hash_)) {
            return "";
        }
        return "#" + hash_;
    }

    /**
     * Sets the hash portion of the location URL (the portion following the {@code #}).
     * This method does not cause a server hit.
     *
     * @param hash the new hash portion of the location URL
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/hash">MDN Documentation</a>
     */
    public void setHash(final String hash) {
        // IMPORTANT: This method must not call setUrl(), because
        // we must not hit the server just to change the hash!

        // like the browsers, an empty hash does not add a '#' to an url without a hash
        if (StringUtils.isEmptyOrNull(hash_) && (StringUtils.isEmptyOrNull(hash) || "#".equals(hash))) {
            return;
        }
        setHash(getHref(), hash, true);
    }

    /**
     * Sets the hash portion of the location URL (the portion following the {@code #}).
     *
     * @param oldURL the old URL
     * @param hash the new hash portion of the location URL; one leading '#' is ignored
     */
    public void setHash(final String oldURL, final String hash) {
        setHash(oldURL, hash, true);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the hash portion of the location URL (the portion following the {@code #}).
     *
     * @param oldURL the old URL
     * @param hash the new hash portion of the location URL; one leading '#' is ignored
     * @param triggerHashChanged option to disable event triggering
     */
    public void setHash(final String oldURL, final String hash, final boolean triggerHashChanged) {
        // IMPORTANT: This method must not call setUrl(), because
        // we must not hit the server just to change the hash!
        final String newHash = UrlUtils.encodeHash(
                                    hash != null && !hash.isEmpty() && hash.charAt(0) == '#'
                                        ? hash.substring(1)
                                        : hash);
        final boolean hasChanged = newHash != null && !newHash.equals(hash_);
        hash_ = newHash;

        if (hasChanged) {
            final Window w = getWindow();
            final Page page = w.getWebWindow().getEnclosedPage();
            if (page != null) {
                final WebRequest request = page.getWebResponse().getWebRequest();
                request.setUrl(UrlUtils.toUrlSafe(getHref()));
            }

            if (triggerHashChanged) {
                final Event event = new HashChangeEvent(w, Event.TYPE_HASH_CHANGE, oldURL, getHref());
                w.executeEventLocally(event);
            }
        }
    }

    /**
     * Returns the hostname portion of the location URL.
     *
     * @return the hostname portion of the location URL
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/hostname">MDN Documentation</a>
     */
    public String getHostname() {
        return getUrl().getHost();
    }

    /**
     * Sets the hostname portion of the location URL.
     * An empty or invalid host, or a host with a port throws a SyntaxError.
     *
     * @param hostname the new hostname portion of the location URL
     * @throws Exception if an error occurs
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/hostname">MDN Documentation</a>
     */
    public void setHostname(final String hostname) throws Exception {
        final URL url = getUrl();
        if (StringUtils.isEmptyOrNull(url.getHost())) {
            return;
        }

        final URL newUrl = UrlUtils.getUrlWithNewHostnameLikeSetter(url, hostname);
        if (newUrl == url) {
            throw invalidHost("hostname", hostname);
        }
        setUrl(newUrl);
    }

    /**
     * Returns the host portion of the location URL (the {@code [hostname]:[port]} portion).
     *
     * @return the host portion of the location URL
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/host">MDN Documentation</a>
     */
    public String getHost() {
        final URL url = getUrl();
        final int port = url.getPort();
        final String host = url.getHost();

        if (port == -1) {
            return host;
        }
        return host + ":" + port;
    }

    /**
     * Sets the host portion of the location URL (the {@code [hostname]:[port]} portion).
     * An empty or invalid host throws a SyntaxError; a value with a port only does not change the URL,
     * but this is still a navigation.
     *
     * @param host the new host portion of the location URL
     * @throws Exception if an error occurs
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/host">MDN Documentation</a>
     */
    public void setHost(final String host) throws Exception {
        final URL url = getUrl();
        if (StringUtils.isEmptyOrNull(url.getHost())) {
            return;
        }

        final URL newUrl = UrlUtils.getUrlWithNewHostLikeSetter(url, host,
                getBrowserVersion().hasFeature(JS_URL_PORT_HEX_LETTER_INVALID));
        if (newUrl == url && !host.startsWith(":")) {
            throw invalidHost("host", host);
        }
        setUrl(newUrl);
    }

    /**
     * Creates the SyntaxError for an invalid host.
     *
     * @param property the name of the property
     * @param value the invalid value
     * @return the exception to throw
     */
    private RuntimeException invalidHost(final String property, final String value) {
        return JavaScriptEngine.asJavaScriptException(this,
                "Failed to set the '" + property + "' property on 'Location': '" + value
                + "' is an invalid host.", DOMException.SYNTAX_ERR);
    }

    /**
     * Returns the pathname portion of the location URL.
     *
     * @return the pathname portion of the location URL
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/pathname">MDN Documentation</a>
     */
    public String getPathname() {
        if (UrlUtils.URL_ABOUT_BLANK == getUrl()) {
            return "blank";
        }
        return getUrl().getPath();
    }

    /**
     * Sets the pathname portion of the location URL.
     *
     * @param pathname the new pathname portion of the location URL
     * @throws Exception if an error occurs
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/pathname">MDN Documentation</a>
     */
    public void setPathname(final String pathname) throws Exception {
        final URL url = getUrl();
        final URL newUrl = UrlUtils.getUrlWithNewPathLikeSetter(url, pathname);
        if (newUrl != url) {
            setUrl(newUrl);
        }
    }

    /**
     * Returns the port portion of the location URL.
     *
     * @return the port portion of the location URL, or an empty string if no port is specified
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/port">MDN Documentation</a>
     */
    public String getPort() {
        final int port = getUrl().getPort();
        if (port == -1) {
            return "";
        }
        return Integer.toString(port);
    }

    /**
     * Sets the port portion of the location URL.
     *
     * @param port the new port portion of the location URL
     * @throws Exception if an error occurs
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/port">MDN Documentation</a>
     */
    public void setPort(final String port) throws Exception {
        final URL url = getUrl();
        if (StringUtils.isEmptyOrNull(url.getHost())) {
            return;
        }
        setUrl(UrlUtils.getUrlWithNewPortLikeSetter(url, port,
                getBrowserVersion().hasFeature(JS_URL_PORT_HEX_LETTER_INVALID)));
    }

    /**
     * Returns the protocol portion of the location URL, including the trailing {@code :}.
     *
     * @return the protocol portion of the location URL
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Location/protocol">MDN Documentation</a>
     */
    public String getProtocol() {
        return getUrl().getProtocol() + ":";
    }

    /**
     * Sets the protocol portion of the location URL.
     * Like the HTML Standard, an invalid scheme throws a SyntaxError and only http(s) urls are
     * navigated (e.g. setting 'file:' or 'ftp:' does nothing); the URL Standard rules of the
     * {@code protocol} setter apply (see {@link UrlUtils#getUrlWithNewProtocolLikeSetter(URL, String)}).
     *
     * @param protocol the new protocol portion of the location URL
     * @throws Exception if an error occurs
     * @see <a href="https://html.spec.whatwg.org/multipage/nav-history-apis.html#dom-location-protocol">
     *      HTML Standard - location.protocol</a>
     */
    public void setProtocol(final String protocol) throws Exception {
        final URL url = getUrl();
        final URL newUrl = UrlUtils.getUrlWithNewProtocolLikeSetter(url, protocol);
        if (newUrl == null) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "Failed to set the 'protocol' property on 'Location': '" + protocol
                    + "' is an invalid scheme.", DOMException.SYNTAX_ERR);
        }
        final String scheme = newUrl.getProtocol();
        if (!"http".equals(scheme) && !"https".equals(scheme)) {
            return;
        }
        if (newUrl == url
                && window_.getWebWindow().getWebClient().getBrowserVersion()
                        .hasFeature(JS_LOCATION_PROTOCOL_UNCHANGED_NO_NAVIGATION)) {
            // Firefox does not navigate if nothing was changed
            return;
        }
        setUrl(newUrl);
    }

    /**
     * Returns this location's current URL.
     *
     * @return this location's current URL
     */
    private URL getUrl() {
        return window_.getWebWindow().getEnclosedPage().getUrl();
    }

    /**
     * Upgrade-insecure-requests of the Content-Security-Policy; navigations of frames
     * are always upgraded, top level navigations only for the host of the page.
     */
    private static URL upgradeInsecureRequest(final HtmlPage page, final WebWindow targetWindow, final URL url) {
        if (targetWindow instanceof FrameWindow) {
            return ContentSecurityPolicy.upgradeInsecureRequest(page, url);
        }
        return ContentSecurityPolicy.upgradeInsecureNavigation(page, url);
    }

    private static void upgradeInsecureRedirects(final HtmlPage page, final WebWindow targetWindow,
            final WebRequest webRequest) {
        if (targetWindow instanceof FrameWindow) {
            ContentSecurityPolicy.upgradeInsecureRedirects(page, webRequest);
        }
        else {
            ContentSecurityPolicy.upgradeInsecureNavigationRedirects(page, webRequest);
        }
    }

    /**
     * Sets this location's URL, triggering a server request and loading the resulting document
     * into this location's window.
     *
     * @param url this location's new URL
     * @throws IOException if there is a problem loading the new location
     */
    private void setUrl(final URL url) throws IOException {
        final WebWindow webWindow = window_.getWebWindow();
        final WebClient webClient = webWindow.getWebClient();
        final BrowserVersion browserVersion = webClient.getBrowserVersion();

        URL requestUrl = url;
        if (webWindow.getEnclosedPage() instanceof HtmlPage page) {
            requestUrl = upgradeInsecureRequest(page, webWindow, url);
        }

        // accessing to local resource is forbidden for security reason;
        // like in setHref() the page of the running script decides, not the page shown in this window
        final WebWindow callingWindow = ((Window) JavaScriptEngine.getTopCallScope().getGlobalThis()).getWebWindow();
        final boolean allowed;
        if (callingWindow.getEnclosedPage() instanceof HtmlPage callingPage) {
            allowed = callingPage.isLocalResourceAccessAllowed(requestUrl);
        }
        else {
            allowed = webClient.getOptions().isLocalFileAccessFromRemotePagesAllowed()
                    || UrlUtils.isLocalResourceAccessAllowed(callingWindow.getEnclosedPage().getUrl(), requestUrl);
        }
        if (!allowed) {
            webClient.getIncorrectnessListener().notify("Not allowed to load local resource: " + requestUrl, this);
            return;
        }

        final WebRequest webRequest = new WebRequest(requestUrl,
                browserVersion.getHtmlAcceptHeader(), browserVersion.getAcceptEncodingHeader());

        webRequest.markAsNavigation(getUrl(), false);
        webRequest.setFetchModeOverride(WebRequest.FetchMode.NAVIGATE);

        webRequest.setRefererHeader(getUrl());
        if (webWindow.getEnclosedPage() instanceof HtmlPage referrerPage) {
            webRequest.setReferrerPolicy(referrerPage.getReferrerPolicy());
        }

        if (webWindow.getEnclosedPage() instanceof HtmlPage page) {
            upgradeInsecureRedirects(page, webWindow, webRequest);
        }

        webClient.getPage(webWindow, webRequest);
    }

    /**
     * Returns the {@code origin} property.
     *
     * @return the {@code origin} property
     */
    public String getOrigin() {
        return UrlUtils.serializeOrigin(getUrl());
    }

    /**
     * Overridden because valueOf() is 'LegacyUnforgeable'.
     * {@inheritDoc}
     */
    @Override
    protected boolean isPermanent(final String name) {
        return "valueOf".equals(name);
    }
}
