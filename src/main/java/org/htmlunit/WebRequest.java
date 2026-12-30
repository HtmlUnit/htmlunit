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
package org.htmlunit;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.IDN;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import org.apache.http.auth.Credentials;
import org.htmlunit.http.HttpUtils;
import org.htmlunit.httpclient.HtmlUnitUsernamePasswordCredentials;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.UrlUtils;

/**
 * Parameter object for making web requests.
 *
 * @author Brad Clarke
 * @author Hans Donner
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Rodney Gitzel
 * @author Ronald Brill
 * @author Adam Afeltowicz
 * @author Joerg Werner
 * @author Michael Lueck
 * @author Lai Quang Duong
 * @author Kristof Neirynck
 * @author Vidya m
 */
@SuppressWarnings("PMD.TooManyFields")
public class WebRequest implements Serializable {

    /**
     * Enum to configure request creation.
     */
    public enum HttpHint {
        /** Force to include the charset. */
        IncludeCharsetInContentTypeHeader,

        /** Disable sending of stored cookies and receiving of new cookies. */
        BlockCookies,

        /** Do not follow redirects; the response of the redirect is returned as it is. */
        DoNotFollowRedirects
    }

    /**
     * The destination of a request, as defined by the Fetch spec
     * (<a href="https://fetch.spec.whatwg.org/#concept-request-destination">
     * https://fetch.spec.whatwg.org/#concept-request-destination</a>).
     * <p>
     * This is used to compute the value of the {@code Sec-Fetch-Dest} request
     * header (see <a href="https://www.w3.org/TR/fetch-metadata/">
     * https://www.w3.org/TR/fetch-metadata/</a>) and also determines the default
     * {@link FetchMode} to be used, unless explicitly overridden via
     * {@link #setFetchModeOverride(FetchMode)}.
     * </p>
     */
    public enum FetchDestination {
        /** A top-level document, e.g. loaded by the address bar, a link, or a form submission. */
        DOCUMENT("document"),
        /** A nested browsing context of type {@code <iframe>}. */
        IFRAME("iframe"),
        /** A nested browsing context of type {@code <frame>}. */
        FRAME("frame"),
        /** An {@code <object>} element. */
        OBJECT("object"),
        /** An {@code <embed>} element. */
        EMBED("embed"),
        /** An image, e.g. {@code <img>}, a CSS background-image, or a favicon. */
        IMAGE("image"),
        /** A classic or module script, e.g. {@code <script src>}. */
        SCRIPT("script"),
        /** A stylesheet, e.g. {@code <link rel=stylesheet>} or a CSS {@code @import}. */
        STYLE("style"),
        /** A font resource, e.g. loaded via {@code @font-face}. */
        FONT("font"),
        /** An {@code <audio>} resource. */
        AUDIO("audio"),
        /** A {@code <video>} resource. */
        VIDEO("video"),
        /** A {@code <track>} resource. */
        TRACK("track"),
        /** A dedicated worker script. */
        WORKER("worker"),
        /** A shared worker script. */
        SHARED_WORKER("sharedworker"),
        /** A service worker script. */
        SERVICE_WORKER("serviceworker"),
        /** A web app manifest, e.g. {@code <link rel=manifest>}. */
        MANIFEST("manifest"),
        /** A reporting endpoint request. */
        REPORT("report"),
        /** A WebSocket handshake request. */
        WEBSOCKET("websocket"),
        /** No specific destination, e.g. {@code XMLHttpRequest} or {@code fetch()}. */
        EMPTY("empty");

        private final String value_;

        FetchDestination(final String value) {
            value_ = value;
        }

        /**
         * Returns the value to be used for the {@code Sec-Fetch-Dest} header.
         *
         * @return the value to be used for the {@code Sec-Fetch-Dest} header
         */
        public String getValue() {
            return value_;
        }
    }

    /**
     * The cache mode of a request, as defined by the Fetch spec; used by {@code fetch()}.
     *
     * @see <a href="https://fetch.spec.whatwg.org/#concept-request-cache-mode">Fetch Standard - cache mode</a>
     */
    public enum CacheMode {
        /** Use the cache like the browser does it for normal requests. */
        DEFAULT,
        /** Do not use the cache: no lookup and the response is not stored. */
        NO_STORE,
        /** No lookup in the cache, but the response is stored. */
        RELOAD,
        /** A cached response is always validated with a conditional request. */
        NO_CACHE,
        /** A cached response is used also if it is stale. */
        FORCE_CACHE,
        /** Only a cached response (also a stale one) is used; without one this is a network error. */
        ONLY_IF_CACHED
    }

    /**
     * The mode of a request, as defined by the Fetch spec
     * (<a href="https://fetch.spec.whatwg.org/#concept-request-mode">
     * https://fetch.spec.whatwg.org/#concept-request-mode</a>).
     * <p>
     * This is used to compute the value of the {@code Sec-Fetch-Mode} request
     * header. Most {@link FetchDestination}s imply a fixed mode; this only needs
     * to be set explicitly to override that default - e.g. for a {@code fetch()}
     * call using an explicit {@code mode} option, or a subresource request using
     * the {@code crossorigin} attribute.
     * </p>
     */
    public enum FetchMode {
        /** Same-origin requests, e.g. worker scripts, or {@code fetch()} with {@code mode: 'same-origin'}. */
        SAME_ORIGIN("same-origin"),
        /** Subresource requests without CORS, e.g. {@code <img>} without {@code crossorigin}. */
        NO_CORS("no-cors"),
        /** CORS-enabled requests, e.g. {@code XMLHttpRequest}, {@code fetch()} default, or module scripts. */
        CORS("cors"),
        /** Navigations, e.g. top-level document loads, {@code <iframe>}/{@code <frame>} loads. */
        NAVIGATE("navigate"),
        /** WebSocket handshake requests. */
        WEBSOCKET("websocket");

        private final String value_;

        FetchMode(final String value) {
            value_ = value;
        }

        /**
         * Returns the value to be used for the {@code Sec-Fetch-Mode} header.
         *
         * @return the value to be used for the {@code Sec-Fetch-Mode} header
         */
        public String getValue() {
            return value_;
        }
    }

    // String instead of java.net.URL because "about:blank" URLs don't serialize correctly
    private String url_;

    private String proxyHost_;
    private int proxyPort_;
    private String proxyScheme_;
    private boolean isSocksProxy_;
    private HttpMethod httpMethod_ = HttpMethod.GET;
    private FormEncodingType encodingType_ = FormEncodingType.URL_ENCODED;
    private Map<String, String> additionalHeaders_ = new HashMap<>();
    private Credentials urlCredentials_;
    private Credentials credentials_;
    private int timeout_;
    private transient Set<HttpHint> httpHints_;

    private transient Charset charset_ = StandardCharsets.ISO_8859_1;
    // https://datatracker.ietf.org/doc/html/rfc6838#section-4.2.1
    // private transient Charset defaultResponseContentCharset_ = StandardCharsets.UTF_8;
    private transient Charset defaultResponseContentCharset_ = StandardCharsets.ISO_8859_1;

    /*
     * These two are mutually exclusive; additionally, requestBody_ should only be
     * set for POST requests.
     */
    private List<NameValuePair> requestParameters_ = Collections.emptyList();
    private String requestBody_;

    // Sec-Fetch-* support; see https://www.w3.org/TR/fetch-metadata/
    private FetchDestination fetchDestination_ = FetchDestination.EMPTY;
    private FetchMode fetchModeOverride_;
    private boolean userActivation_;
    private CacheMode cacheMode_ = CacheMode.DEFAULT;

    // String instead of java.net.URL for the same serialization reason as url_ above;
    // null means "no initiator" (e.g. a browser-chrome-initiated navigation), which
    // maps to Sec-Fetch-Site: none.
    private String requestingUrl_;
    // the full referrer (without user info and ref) and the policy used to determine the Referer header
    private String referrer_;
    private ReferrerPolicy referrerPolicy_;
    private String siteForCookies_;

    // e.g. the CSP form-action check
    private transient Predicate<URL> redirectFilter_;
    private transient UnaryOperator<URL> redirectUrlMapper_;

    /**
     * Instantiates a {@link WebRequest} for the specified URL,
     * setting the Accept and Accept-Encoding headers if provided.
     *
     * @param url                  the target URL
     * @param acceptHeader         the accept header to use
     * @param acceptEncodingHeader the accept encoding header to use
     */
    public WebRequest(final URL url, final String acceptHeader, final String acceptEncodingHeader) {
        setUrl(url);
        if (acceptHeader != null) {
            setAdditionalHeader(HttpHeader.ACCEPT, acceptHeader);
        }
        if (acceptEncodingHeader != null) {
            setAdditionalHeader(HttpHeader.ACCEPT_ENCODING, acceptEncodingHeader);
        }
        timeout_ = -1;

        // for backward compatibility
        setFetchDestination(FetchDestination.DOCUMENT);
        setFetchModeOverride(FetchMode.NAVIGATE);
        setUserActivation(true);
    }

    /**
     * Instantiates a {@link WebRequest} for the specified URL,
     * using the given charset and referer.
     *
     * @param url        the target URL
     * @param charset    the charset to use
     * @param refererUrl the url be used by the referer header
     */
    public WebRequest(final URL url, final Charset charset, final URL refererUrl) {
        setUrl(url);
        setCharset(charset);
        setRefererHeader(refererUrl);
    }

    /**
     * Returns a new request for about:blank.
     *
     * @return a new request for about:blank
     */
    public static WebRequest newAboutBlankRequest() {
        return new WebRequest(UrlUtils.URL_ABOUT_BLANK, "*/*", "gzip, deflate");
    }

    /**
     * Instantiates a {@link WebRequest} for the specified URL.
     *
     * @param url the target URL
     */
    public WebRequest(final URL url) {
        this(url, "*/*", "gzip, deflate");
    }

    /**
     * Instantiates a {@link WebRequest} for the specified URL
     * using the given HTTP submit method.
     *
     * @param url          the target URL
     * @param submitMethod the HTTP submit method to use
     */
    public WebRequest(final URL url, final HttpMethod submitMethod) {
        this(url);
        setHttpMethod(submitMethod);
    }

    /**
     * Creates a copy of the given request.
     *
     * @param request the request to be copied
     */
    WebRequest(final WebRequest request) {
        url_ = request.url_;
        proxyHost_ = request.proxyHost_;
        proxyPort_ = request.proxyPort_;
        proxyScheme_ = request.proxyScheme_;
        isSocksProxy_ = request.isSocksProxy_;
        httpMethod_ = request.httpMethod_;
        encodingType_ = request.encodingType_;
        additionalHeaders_ = new HashMap<>(request.additionalHeaders_);
        urlCredentials_ = request.urlCredentials_;
        credentials_ = request.credentials_;
        timeout_ = request.timeout_;
        httpHints_ = request.httpHints_ == null ? null : EnumSet.copyOf(request.httpHints_);
        charset_ = request.charset_;
        defaultResponseContentCharset_ = request.defaultResponseContentCharset_;
        requestParameters_ = request.requestParameters_;
        requestBody_ = request.requestBody_;
        fetchDestination_ = request.fetchDestination_;
        fetchModeOverride_ = request.fetchModeOverride_;
        userActivation_ = request.userActivation_;
        cacheMode_ = request.cacheMode_;
        requestingUrl_ = request.requestingUrl_;
        referrer_ = request.referrer_;
        referrerPolicy_ = request.referrerPolicy_;
        siteForCookies_ = request.siteForCookies_;
        redirectFilter_ = request.redirectFilter_;
        redirectUrlMapper_ = request.redirectUrlMapper_;
    }

    /**
     * Returns the target URL.
     *
     * @return the target URL
     */
    public URL getUrl() {
        return UrlUtils.toUrlSafe(url_);
    }

    /**
     * Sets the target URL. The URL may be simplified if needed (for instance
     * eliminating irrelevant path portions like "/./").
     *
     * @param url the target URL
     */
    public void setUrl(final URL url) {
        if (url == null) {
            url_ = null;
            return;
        }

        URL normalizedUrl = url;
        final String path = normalizedUrl.getPath();
        if (path.isEmpty()) {
            if (!normalizedUrl.getFile().isEmpty() || normalizedUrl.getProtocol().startsWith("http")) {
                normalizedUrl = buildUrlWithNewPath(normalizedUrl, "/");
            }
        }
        else if (path.contains("/.")) {
            normalizedUrl = buildUrlWithNewPath(normalizedUrl, StringUtils.removeDots(path));
        }

        try {
            final String idn = IDN.toASCII(normalizedUrl.getHost());
            if (!idn.equals(normalizedUrl.getHost())) {
                normalizedUrl = UrlUtils.getUrlWithNewHost(normalizedUrl, idn);
            }
        }
        catch (final Exception e) {
            throw new IllegalArgumentException(
                    "Cannot convert the hostname of URL: '" + normalizedUrl.toExternalForm() + "' to ASCII.", e);
        }

        try {
            url_ = UrlUtils.removeRedundantPort(normalizedUrl).toExternalForm();
        }
        catch (final MalformedURLException e) {
            throw new RuntimeException("Cannot strip default port of URL: " + normalizedUrl.toExternalForm(), e);
        }

        // http://john.smith:secret@localhost
        final String userInfo = normalizedUrl.getUserInfo();
        if (userInfo != null) {
            final int splitPos = userInfo.indexOf(':');
            if (splitPos == -1) {
                urlCredentials_ = new HtmlUnitUsernamePasswordCredentials(userInfo, new char[0]);
            }
            else {
                final String username = userInfo.substring(0, splitPos);
                final String password = userInfo.substring(splitPos + 1);
                urlCredentials_ = new HtmlUnitUsernamePasswordCredentials(username, password.toCharArray());
            }
        }
    }

    private static URL buildUrlWithNewPath(final URL url, final String newPath) {
        try {
            return UrlUtils.getUrlWithNewPath(url, newPath);
        }
        catch (final Exception e) {
            throw new RuntimeException("Cannot change path of URL: " + url.toExternalForm(), e);
        }
    }

    /**
     * Returns the proxy host to use.
     *
     * @return the proxy host to use
     */
    public String getProxyHost() {
        return proxyHost_;
    }

    /**
     * Sets the proxy host to use.
     *
     * @param proxyHost the proxy host to use
     */
    public void setProxyHost(final String proxyHost) {
        proxyHost_ = proxyHost;
    }

    /**
     * Returns the proxy port to use.
     *
     * @return the proxy port to use
     */
    public int getProxyPort() {
        return proxyPort_;
    }

    /**
     * Sets the proxy port to use.
     *
     * @param proxyPort the proxy port to use
     */
    public void setProxyPort(final int proxyPort) {
        proxyPort_ = proxyPort;
    }

    /**
     * Returns the proxy scheme to use.
     *
     * @return the proxy scheme to use
     */
    public String getProxyScheme() {
        return proxyScheme_;
    }

    /**
     * Sets the proxy scheme to use.
     *
     * @param proxyScheme the proxy scheme to use
     *
     */
    public void setProxyScheme(final String proxyScheme) {
        proxyScheme_ = proxyScheme;
    }

    /**
     * Returns whether SOCKS proxy or not.
     *
     * Returns whether SOCKS proxy or not.
     *
     * @return whether SOCKS proxy or not
     *
     */
    public boolean isSocksProxy() {
        return isSocksProxy_;
    }

    /**
     * Sets whether SOCKS proxy or not.
     *
     * @param isSocksProxy whether SOCKS proxy or not
     *
     */
    public void setSocksProxy(final boolean isSocksProxy) {
        isSocksProxy_ = isSocksProxy;
    }

    /**
     * Returns the timeout to use.
     *
     * @return the timeout to use
     *
     */
    public int getTimeout() {
        return timeout_;
    }

    /**
     * Sets the timeout to use.
     *
     * @param timeout the timeout to use
     *
     */
    public void setTimeout(final int timeout) {
        timeout_ = timeout;
    }

    /**
     * Returns the form encoding type to use.
     *
     * Returns the form encoding type to use.
     *
     * @return the form encoding type to use
     *
     */
    public FormEncodingType getEncodingType() {
        return encodingType_;
    }

    /**
     * Sets the form encoding type to use.
     *
     * @param encodingType the form encoding type to use
     *
     */
    public void setEncodingType(final FormEncodingType encodingType) {
        encodingType_ = encodingType;
    }

    /**
     * Retrieves the request parameters used. Similar to the servlet api function
     * getParameterMap() this works depending on the request type and collects the
     * url parameters and the body stuff.<br>
     * The value is also normalized - null is converted to an empty string.
     * <p>In contrast to the servlet api this creates a separate KeyValuePair for every
     * parameter. This means that pairs with the same name can be part of the list. The
     * servlet api will return a string[] as value for the key in this case.<br>
     * Additionally this method includes also the uploaded files for multipart post
     * requests.</p>
     *
     * @return the request parameters to use
     */
    public List<NameValuePair> getParameters() {
        // developer note:
        // this has to be in sync with org.htmlunit.HttpWebConnection.makeHttpMethod(WebRequest, HttpClientBuilder)

        // developer note:
        // the spring org.springframework.test.web.servlet.htmlunitHtmlUnitRequestBuilder uses
        // this method and is sensitive to all the details of the current implementation.

        final List<NameValuePair> allParameters = new ArrayList<>(
                HttpUtils.parseUrlQuery(getUrl().getQuery(), getCharset()));

        // the servlet api ignores these parameters but to make spring happy we include them
        final HttpMethod httpMethod = getHttpMethod();
        if (httpMethod == HttpMethod.POST
            || httpMethod == HttpMethod.PUT
            || httpMethod == HttpMethod.PATCH
            || httpMethod == HttpMethod.DELETE
            || httpMethod == HttpMethod.OPTIONS) {
            if (FormEncodingType.URL_ENCODED == getEncodingType()
                && httpMethod != HttpMethod.OPTIONS) {
                // spring ignores URL_ENCODED parameters for OPTIONS requests
                // getRequestParameters and getRequestBody are mutually exclusive
                if (getRequestBody() == null) {
                    allParameters.addAll(getRequestParameters());
                }
                else {
                    allParameters.addAll(HttpUtils.parseUrlQuery(getRequestBody(), getCharset()));
                }
            }
            else if (FormEncodingType.MULTIPART == getEncodingType()) {
                if (httpMethod == HttpMethod.POST) {
                    allParameters.addAll(getRequestParameters());
                }
                else {
                    // for PUT, PATCH, DELETE and OPTIONS spring moves the parameters up to the query
                    // it doesn't replace the query
                    allParameters.addAll(0, getRequestParameters());
                }
            }
        }

        return normalize(allParameters);
    }

    private static List<NameValuePair> normalize(final List<NameValuePair> pairs) {
        if (pairs == null || pairs.isEmpty()) {
            return pairs;
        }

        final List<NameValuePair> resultingPairs = new ArrayList<>();
        for (final NameValuePair pair : pairs) {
            resultingPairs.add(pair.normalized());
        }

        return resultingPairs;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT
     * YOUR OWN RISK.</span><br>
     *
     * Returns the request parameters to use. If set, these request parameters
     * will overwrite any request parameters which may be present in the
     * {@link #getUrl() URL}. Should not be used in combination with the
     * {@link #setRequestBody(String) request body}.
     *
     * @return the request parameters to use
     */
    public List<NameValuePair> getRequestParameters() {
        return requestParameters_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT
     * YOUR OWN RISK.</span><br>
     *
     * Sets the request parameters to use. If set, these request parameters will
     * overwrite any request parameters which may be present in the {@link #getUrl()
     * URL}. Should not be used in combination with the
     * {@link #setRequestBody(String) request body}.
     *
     * @param requestParameters the request parameters to use
     * @throws RuntimeException if the request body has already been set
     */
    public void setRequestParameters(final List<NameValuePair> requestParameters) throws RuntimeException {
        if (requestBody_ != null) {
            final String msg = "Trying to set the request parameters, but the request body has already been specified;"
                    + "the two are mutually exclusive!";
            throw new RuntimeException(msg);
        }
        requestParameters_ = requestParameters;
    }

    /**
     * Returns the body content to be submitted if this is a {@code POST}
     * request. Ignored for all other request types. Should not be used in
     * combination with {@link #setRequestParameters(List) request parameters}.
     *
     * @return the body content, or {@code null} if not set
     */
    public String getRequestBody() {
        return requestBody_;
    }

    /**
     * Sets the body content to be submitted if this is a {@code POST}, {@code PUT}
     * or {@code PATCH} request. Other request types result in
     * {@link IllegalStateException}. Should not be used in combination with
     * {@link #setRequestParameters(List) request parameters}.
     *
     * @param requestBody the body content to be submitted if this is a
     *                    {@code POST}, {@code PUT} or {@code PATCH} request
     * @throws IllegalStateException if the request parameters have already been set or
     *                          this is not a {@code POST}, {@code PUT} or
     *                          {@code PATCH} request.
     *
     */
    public void setRequestBody(final String requestBody) throws IllegalStateException {
        if (requestParameters_ != null && !requestParameters_.isEmpty()) {
            final String msg = "Trying to set the request body, but the request parameters have already been specified;"
                       + "the two are mutually exclusive!";
            throw new IllegalStateException(msg);
        }
        if (httpMethod_ != HttpMethod.POST
                && httpMethod_ != HttpMethod.PUT
                && httpMethod_ != HttpMethod.PATCH
                && httpMethod_ != HttpMethod.DELETE
                && httpMethod_ != HttpMethod.OPTIONS) {
            final String msg = "The request body may only be set for POST, PUT, PATCH, DELETE or OPTIONS requests!";
            throw new IllegalStateException(msg);
        }
        requestBody_ = requestBody;
    }

    /**
     * Returns the HTTP submit method to use.
     *
     * @return the HTTP submit method to use
     */
    public HttpMethod getHttpMethod() {
        return httpMethod_;
    }

    /**
     * Sets the HTTP submit method to use.
     *
     * @param submitMethod the HTTP submit method to use
     */
    public void setHttpMethod(final HttpMethod submitMethod) {
        httpMethod_ = submitMethod;
    }

    /**
     * Returns the additional HTTP headers to use.
     *
     * @return the additional HTTP headers to use
     */
    public Map<String, String> getAdditionalHeaders() {
        return additionalHeaders_;
    }

    /**
     * Sets the additional HTTP headers to use.
     *
     * @param additionalHeaders the additional HTTP headers to use
     */
    public void setAdditionalHeaders(final Map<String, String> additionalHeaders) {
        additionalHeaders_ = additionalHeaders;
    }

    /**
     * Returns whether the specified header name is already included in the
     * additional HTTP headers. The comparison is case-insensitive.
     *
     * @param name the header name to look up
     * @return {@code true} if the header is present; {@code false} otherwise
     */
    public boolean isAdditionalHeader(final String name) {
        for (final String key : additionalHeaders_.keySet()) {
            if (name.equalsIgnoreCase(key)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the value of the specified additional HTTP header,
     * or {@code null} if the header is not set. The name comparison
     * is case-insensitive.
     *
     * @param name the header name to look up
     * @return the header value, or {@code null} if not present
     */
    public String getAdditionalHeader(final String name) {
        final String val = additionalHeaders_.get(name);
        if (val != null) {
            return val;
        }

        // fall back to case-insensitive scan
        for (final Map.Entry<String, String> entry : additionalHeaders_.entrySet()) {
            if (name.equalsIgnoreCase(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * Sets the {@code Referer} HTTP header to the external form of the given
     * URL. Does nothing if the URL is {@code null} or does not use the
     * {@code http} or {@code https} scheme.
     *
     * @param url the URL to use as the referer, or {@code null}
     */
    public void setRefererHeader(final URL url) {
        if (url == null || !url.getProtocol().startsWith("http")) {
            return;
        }

        try {
            // the referrer never contains the credentials and the ref
            referrer_ = UrlUtils.getUrlWithoutUserInfoAndRef(url).toExternalForm();
            setAdditionalHeader(HttpHeader.REFERER, referrer_);
        }
        catch (final MalformedURLException ignored) {
            // bad luck use the whole url from the pager
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the full referrer (without user info and ref) set by {@link #setRefererHeader(URL)};
     * the {@code Referer} header is determined from this url and the {@link #getReferrerPolicy() referrer policy}.
     *
     * @return the referrer url or {@code null}
     */
    public URL getReferrer() {
        return referrer_ == null ? null : UrlUtils.toUrlSafe(referrer_);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the referrer policy used to determine the {@code Referer} header when the request is sent.
     *
     * @return the referrer policy or {@code null} if the {@code Referer} header is sent as set
     */
    public ReferrerPolicy getReferrerPolicy() {
        return referrerPolicy_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the referrer policy used to determine the {@code Referer} header when the request is sent
     * (for the final url, also after redirects).
     *
     * @param referrerPolicy the referrer policy or {@code null} if the {@code Referer} header is sent as set
     */
    public void setReferrerPolicy(final ReferrerPolicy referrerPolicy) {
        referrerPolicy_ = referrerPolicy;
    }

    /**
     * Returns the destination of this request, used to compute the
     * {@code Sec-Fetch-Dest} header (and, unless overridden, the default
     * {@code Sec-Fetch-Mode}). Defaults to {@link FetchDestination#EMPTY},
     * which is correct for plain {@code XMLHttpRequest}/{@code fetch()} calls.
     *
     * @return the destination of this request
     */
    public FetchDestination getFetchDestination() {
        return fetchDestination_;
    }

    /**
     * Sets the destination of this request.
     *
     * @param fetchDestination the destination of this request, or {@code null}
     *                         to reset to {@link FetchDestination#EMPTY}
     */
    public void setFetchDestination(final FetchDestination fetchDestination) {
        fetchDestination_ = fetchDestination == null ? FetchDestination.EMPTY : fetchDestination;
    }

    /**
     * Returns the cache mode of this request.
     *
     * @return the cache mode
     */
    public CacheMode getCacheMode() {
        return cacheMode_;
    }

    /**
     * Sets the cache mode of this request.
     *
     * @param cacheMode the cache mode, or {@code null} to reset to {@link CacheMode#DEFAULT}
     */
    public void setCacheMode(final CacheMode cacheMode) {
        cacheMode_ = cacheMode == null ? CacheMode.DEFAULT : cacheMode;
    }

    /**
     * Returns the explicit mode override for this request, if any. When
     * {@code null} (the default), the mode is derived from the
     * {@link #getFetchDestination() destination}.
     *
     * @return the mode override, or {@code null} if none was set
     */
    public FetchMode getFetchModeOverride() {
        return fetchModeOverride_;
    }

    /**
     * Sets an explicit mode override for this request, e.g. for a {@code fetch()}
     * call using an explicit {@code mode} option, or a subresource request using
     * the {@code crossorigin} attribute (which forces CORS mode).
     *
     * @param fetchMode the mode to use, or {@code null} to derive it from the
     *                  {@link #getFetchDestination() destination}
     */
    public void setFetchModeOverride(final FetchMode fetchMode) {
        fetchModeOverride_ = fetchMode;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the filter called before a redirect is followed.
     *
     * @return the filter or {@code null}
     * @see #setRedirectFilter(Predicate)
     */
    public Predicate<URL> getRedirectFilter() {
        return redirectFilter_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets a filter that is called with the target url before a redirect is followed
     * (e.g. to check the redirect against the form-action directive of the
     * Content-Security-Policy). The filter is passed on to the requests of all following
     * redirects. If the filter returns {@code false}, the redirect is blocked and
     * {@link WebClient#loadWebResponse(WebRequest)} returns {@code null}.
     * The filter is not serialized.
     *
     * @param redirectFilter the filter or {@code null}
     */
    public void setRedirectFilter(final Predicate<URL> redirectFilter) {
        redirectFilter_ = redirectFilter;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the mapper applied to the target url of a redirect.
     *
     * @return the mapper or {@code null}
     * @see #setRedirectUrlMapper(UnaryOperator)
     */
    public UnaryOperator<URL> getRedirectUrlMapper() {
        return redirectUrlMapper_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets a mapper that is applied to the target url of a redirect before the redirect filter
     * is called and the redirect is followed (e.g. to upgrade the url because of the
     * upgrade-insecure-requests directive of the Content-Security-Policy). The mapper is passed
     * on to the requests of all following redirects. The mapper is not serialized.
     *
     * @param redirectUrlMapper the mapper or {@code null}
     */
    public void setRedirectUrlMapper(final UnaryOperator<URL> redirectUrlMapper) {
        redirectUrlMapper_ = redirectUrlMapper;
    }

    /**
     * Returns whether this request is the result of a navigation backed by
     * genuine user activation (e.g. a click on a link, a typed URL, or a form
     * submitted via a click on its submit button) as opposed to one triggered
     * purely by script (e.g. {@code location.href = ...}, a {@code <meta
     * http-equiv="refresh">}, or an automatically-loaded {@code <iframe>}).
     * <p>
     * Only relevant for requests whose {@code Sec-Fetch-Mode} is {@code
     * navigate}; used to compute the presence of the {@code Sec-Fetch-User}
     * header, which real browsers omit entirely (never send as {@code ?0})
     * whenever this is {@code false}.
     * </p>
     *
     * @return whether this request was triggered by a real user gesture
     */
    public boolean isUserActivation() {
        return userActivation_;
    }

    /**
     * Sets whether this request is the result of a navigation backed by genuine
     * user activation.
     *
     * @param userActivation whether this request was triggered by a real user
     *                       gesture
     */
    public void setUserActivation(final boolean userActivation) {
        userActivation_ = userActivation;
    }

    /**
     * Returns the URL of the document or script that initiated this request, used
     * to compute the {@code Sec-Fetch-Site} header. {@code null} means there is
     * no initiator (e.g. a browser-chrome-initiated navigation such as a typed
     * URL or bookmark), which maps to {@code Sec-Fetch-Site: none}.
     * <p>
     * Note this is tracked separately from the {@code Referer} header: unlike
     * the referrer, it must not be affected by referrer-policy stripping, since
     * {@code Sec-Fetch-Site} always reflects the true relationship between the
     * initiator and the target, even when no {@code Referer} header is sent.
     * </p>
     *
     * @return the URL of the initiator, or {@code null} if there is none
     */
    public URL getRequestingUrl() {
        return requestingUrl_ == null ? null : UrlUtils.toUrlSafe(requestingUrl_);
    }

    /**
     * Sets the URL of the document or script that initiated this request.
     *
     * @param requestingUrl the URL of the initiator, or {@code null} if there is
     *                      none
     */
    public void setRequestingUrl(final URL requestingUrl) {
        requestingUrl_ = requestingUrl == null ? null : requestingUrl.toExternalForm();
    }

    /**
     * Returns the url of the 'site for cookies' of the document that initiated this
     * (non top-level) request; this is the url of the top-level document if all
     * ancestors of the document are same-site with it, otherwise 'about:blank'
     * (no site, never same-site). Used for the SameSite handling of the cookies.
     *
     * @return the url of the site for cookies or {@code null} if not set
     *         (the {@link #getRequestingUrl() requesting url} is used)
     * @see <a href="https://html.spec.whatwg.org/multipage/browsers.html#site-for-cookies">site for cookies</a>
     */
    public URL getSiteForCookies() {
        return siteForCookies_ == null ? null : UrlUtils.toUrlSafe(siteForCookies_);
    }

    /**
     * Sets the url of the 'site for cookies' of the document that initiated this request.
     *
     * @param siteForCookies the url or {@code null}
     * @see #getSiteForCookies()
     */
    public void setSiteForCookies(final URL siteForCookies) {
        siteForCookies_ = siteForCookies == null ? null : siteForCookies.toExternalForm();
    }

    /**
     * Convenience method for the common case of a top-level navigation (an
     * anchor/area click, a form submission, a script-driven location change, ...):
     * sets {@link FetchDestination#DOCUMENT}, the initiator URL, and whether the
     * navigation was backed by genuine user activation, all in one call.
     * <p>
     * Every navigation-triggering call site needs all three of these set
     * together for correct {@code Sec-Fetch-*} headers; bundling them here
     * makes it harder for a call site to set some of them and forget the rest.
     * </p>
     * <p>
     * For navigations whose destination is not {@link FetchDestination#DOCUMENT}
     * (e.g. an {@code <iframe>}/{@code <frame>} load), use
     * {@link #markAsNavigation(FetchDestination, URL, boolean)} instead.
     * </p>
     *
     * @param requestingUrl the URL of the page initiating this navigation, or
     *                      {@code null} if there is none (e.g. a typed URL)
     * @param userActivation whether this navigation was triggered by a real
     *                       user gesture as opposed to script
     */
    public void markAsNavigation(final URL requestingUrl, final boolean userActivation) {
        markAsNavigation(FetchDestination.DOCUMENT, requestingUrl, userActivation);
    }

    /**
     * Same as {@link #markAsNavigation(URL, boolean)}, but for navigations whose
     * destination isn't a top-level {@link FetchDestination#DOCUMENT} - currently
     * only {@code <iframe>}/{@code <frame>} loads ({@link FetchDestination#IFRAME}/
     * {@link FetchDestination#FRAME}).
     *
     * @param destination the navigation's destination
     * @param requestingUrl the URL of the page initiating this navigation, or
     *                      {@code null} if there is none
     * @param userActivation whether this navigation was triggered by a real
     *                       user gesture as opposed to script
     */
    public void markAsNavigation(final FetchDestination destination, final URL requestingUrl,
            final boolean userActivation) {
        setFetchDestination(destination);
        setRequestingUrl(requestingUrl);
        setUserActivation(userActivation);
    }

    /**
     * Sets the specified name/value pair in the additional HTTP headers,
     * replacing any existing header with the same name (case-insensitive).
     *
     * @param name  the header name
     * @param value the header value
     */
    public void setAdditionalHeader(final String name, final String value) {
        if (additionalHeaders_.containsKey(name)) {
            additionalHeaders_.put(name, value);
            return;
        }

        // fall back to case-insensitive scan
        for (final String key : additionalHeaders_.keySet()) {
            if (name.equalsIgnoreCase(key)) {
                additionalHeaders_.put(key, value);
                return;
            }
        }

        // no existing header found, insert with the given name
        additionalHeaders_.put(name, value);
    }

    /**
     * Removes the specified header from the additional HTTP headers.
     * The name comparison is case-insensitive. Does nothing if the
     * header is not present.
     *
     * @param name the header name to remove
     */
    public void removeAdditionalHeader(final String name) {
        if (additionalHeaders_.remove(name) != null) {
            return;
        }

        // fall back to case-insensitive scan
        for (final String key : additionalHeaders_.keySet()) {
            if (name.equalsIgnoreCase(key)) {
                additionalHeaders_.remove(key);
                return;
            }
        }
    }

    /**
     * Returns the credentials extracted from the URL's userinfo component
     * (e.g. {@code http://user:secret@host/}), or {@code null} if none were present.
     *
     * @return the URL-embedded credentials, or {@code null}
     */
    public Credentials getUrlCredentials() {
        return urlCredentials_;
    }

    /**
     * Returns the credentials explicitly set via {@link #setCredentials(Credentials)},
     * or {@code null} if none were set.
     *
     * @return the explicitly configured credentials, or {@code null}
     */
    public Credentials getCredentials() {
        return credentials_;
    }

    /**
     * Sets the credentials to use.
     *
     * @param credentials the credentials to use
     */
    public void setCredentials(final Credentials credentials) {
        credentials_ = credentials;
    }

    /**
     * Sets the credentials (user name and password) to use.
     *
     * @param username the user name
     * @param password the password
     */
    public void setCredentials(final String username, final char[] password) {
        credentials_ = new HtmlUnitUsernamePasswordCredentials(username, password);
    }

    /**
     * Returns the character set to use to perform the request.
     *
     * @return the character set to use to perform the request
     */
    public Charset getCharset() {
        return charset_;
    }

    /**
     * Sets the character set to use to perform the request. The default value is
     * {@link java.nio.charset.StandardCharsets#ISO_8859_1}.
     *
     * @param charset the character set to use to perform the request
     */
    public void setCharset(final Charset charset) {
        charset_ = charset;
    }

    /**
     * Returns the default character set to use for the response when it does not
     * specify one.
     *
     * @return the default character set to use for the response when it does not
     *         specify one.
     */
    public Charset getDefaultResponseContentCharset() {
        return defaultResponseContentCharset_;
    }

    /**
     * Sets the default character set to use when the response does not declare
     * one explicitly.
     * <p>
     * Unless overridden, the default is
     * {@link java.nio.charset.StandardCharsets#ISO_8859_1} (per HTTP/1.1).
     * </p>
     *
     * @param defaultResponseContentCharset the fallback charset; must not be {@code null}
     */
    public void setDefaultResponseContentCharset(final Charset defaultResponseContentCharset) {
        WebAssert.notNull("defaultResponseContentCharset", defaultResponseContentCharset);
        defaultResponseContentCharset_ = defaultResponseContentCharset;
    }

    /**
     * Returns whether the given {@link HttpHint} is currently enabled for this request.
     *
     * @param hint the hint to check
     * @return {@code true} if the hint is enabled; {@code false} otherwise
     */
    public boolean hasHint(final HttpHint hint) {
        if (httpHints_ == null) {
            return false;
        }
        return httpHints_.contains(hint);
    }

    /**
     * Enables the given {@link HttpHint} for this request.
     *
     * @param hint the hint to enable
     */
    public void addHint(final HttpHint hint) {
        if (httpHints_ == null) {
            httpHints_ = EnumSet.noneOf(HttpHint.class);
        }
        httpHints_.add(hint);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Creates the request for the target of a redirect of this request
     * (see <a href="https://fetch.spec.whatwg.org/#http-redirect-fetch">Fetch Standard - HTTP-redirect fetch</a>).
     * <p>The new request is the same request with another url; the initiator (destination, mode,
     * requesting url, site for cookies, user activation), the referrer, the headers and the settings
     * (charsets, timeout, cache mode, hints, credentials, redirect filter and url mapper) are taken over.
     * Except:</p>
     * <ul>
     *   <li>a 301 or 302 redirect of a POST request and a 303 redirect of a request that is not GET or HEAD
     *       is a GET request without the body and without the headers describing the body; all other redirects
     *       keep the method and the body</li>
     *   <li>the {@code Authorization} header and the credentials are not taken over for a redirect to
     *       another origin</li>
     *   <li>the {@code Origin} header is removed if the method is changed to GET; it is {@code null}
     *       after a redirect to another origin from an url that does not have the origin of the request
     *       (the tainted origin of the fetch standard)</li>
     * </ul>
     *
     * @param status the status code of the redirect response
     * @param url the target of the redirect
     * @return the new request
     */
    public WebRequest createRedirectRequest(final int status, final URL url) {
        final HttpMethod method = getHttpMethod();
        final boolean toGet = ((status == 301 || status == 302) && method == HttpMethod.POST)
                || (status == 303 && method != HttpMethod.GET && method != HttpMethod.HEAD);
        final boolean crossOriginRedirect = !UrlUtils.isSameOrigin(getUrl(), url);

        // the constructor sets the defaults of a navigation; all of them are overwritten here
        final WebRequest next = new WebRequest(url, toGet ? HttpMethod.GET : method);
        next.setCharset(getCharset());
        next.setDefaultResponseContentCharset(getDefaultResponseContentCharset());
        next.setTimeout(getTimeout());
        next.setCacheMode(getCacheMode());

        next.setFetchDestination(getFetchDestination());
        next.setFetchModeOverride(getFetchModeOverride());
        next.setRequestingUrl(getRequestingUrl());
        next.setSiteForCookies(getSiteForCookies());
        next.setUserActivation(isUserActivation());

        next.setRedirectFilter(getRedirectFilter());
        next.setRedirectUrlMapper(getRedirectUrlMapper());

        // DoNotFollowRedirects is a setting of the caller for this single request
        if (hasHint(HttpHint.IncludeCharsetInContentTypeHeader)) {
            next.addHint(HttpHint.IncludeCharsetInContentTypeHeader);
        }
        if (hasHint(HttpHint.BlockCookies)) {
            next.addHint(HttpHint.BlockCookies);
        }

        for (final Map.Entry<String, String> header : getAdditionalHeaders().entrySet()) {
            next.setAdditionalHeader(header.getKey(), header.getValue());
        }
        // the Referer header is determined again for the new url
        next.setRefererHeader(getReferrer());
        next.setReferrerPolicy(getReferrerPolicy());

        if (toGet) {
            // the body is gone, and the headers describing it
            next.removeAdditionalHeader(HttpHeader.CONTENT_TYPE);
            next.removeAdditionalHeader(HttpHeader.CONTENT_LENGTH);
            next.removeAdditionalHeader("Content-Encoding");
            next.removeAdditionalHeader("Content-Language");
            next.removeAdditionalHeader("Content-Location");
        }
        else if (method != HttpMethod.GET && method != HttpMethod.HEAD) {
            // the request parameters of a GET or HEAD request are the query of the url;
            // the redirect target has a query of its own
            next.setEncodingType(getEncodingType());
            if (getRequestBody() != null) {
                next.setRequestBody(getRequestBody());
            }
            else {
                next.setRequestParameters(getRequestParameters());
            }
        }

        if (crossOriginRedirect) {
            // credentials are not forwarded to another origin
            next.removeAdditionalHeader("Authorization");
        }
        else {
            next.setCredentials(getCredentials());
        }

        // the Origin header (e.g. of a form submission or a fetch() request)
        final String origin = next.getAdditionalHeader(HttpHeader.ORIGIN);
        if (origin != null) {
            if (toGet) {
                // a GET navigation has no Origin header
                // (for a cors request the fetch implementation sets it again)
                next.removeAdditionalHeader(HttpHeader.ORIGIN);
            }
            else if (crossOriginRedirect && !isSameOrigin(origin, getUrl())) {
                // the tainted origin flag of the fetch standard: the request leaves an origin that is not the
                // origin of the request; the origin is 'null' from now on
                next.setAdditionalHeader(HttpHeader.ORIGIN, DocumentOrigin.NULL_ORIGIN);
            }
        }
        return next;
    }

    /**
     * Returns whether the url has the given (serialized) origin; never for the 'null' origin.
     *
     * @param origin the serialized origin
     * @param url the url
     * @return whether the url has the given origin
     */
    private static boolean isSameOrigin(final String origin, final URL url) {
        // the 'null' origin is never same origin
        return origin.equalsIgnoreCase(UrlUtils.serializeOrigin(url));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder(100)
                .append(getClass().getSimpleName())
                .append("[<url=\"")
                .append(url_)
                .append("\", ").append(httpMethod_)
                .append(", ").append(encodingType_)
                .append(", ").append(requestParameters_)
                .append(", ").append(additionalHeaders_)
                .append(", ").append(credentials_)
                .append(">]");
        return builder.toString();
    }

    private void writeObject(final ObjectOutputStream oos) throws IOException {
        oos.defaultWriteObject();
        oos.writeObject(charset_ == null ? null : charset_.name());
        oos.writeObject(defaultResponseContentCharset_ == null ? null : defaultResponseContentCharset_.name());
    }

    private void readObject(final ObjectInputStream ois) throws ClassNotFoundException, IOException {
        ois.defaultReadObject();
        final String charsetName = (String) ois.readObject();
        if (charsetName != null) {
            charset_ = Charset.forName(charsetName);
        }
        final String defaultResponseContentCharset = (String) ois.readObject();
        if (defaultResponseContentCharset != null) {
            defaultResponseContentCharset_ = Charset.forName(defaultResponseContentCharset);
        }
    }
}
