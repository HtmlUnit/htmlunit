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
package org.htmlunit;

import static org.htmlunit.BrowserVersionFeatures.HTTP_HEADER_CH_UA;
import static org.htmlunit.BrowserVersionFeatures.HTTP_HEADER_PRIORITY;
import static org.htmlunit.BrowserVersionFeatures.HTTP_MULTIPART_BOUNDARY_GECKO;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import javax.net.ssl.SSLException;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.ClientProtocolException;
import org.apache.hc.client5.http.ConnectTimeoutException;
import org.apache.hc.client5.http.DnsResolver;
import org.apache.hc.client5.http.SchemePortResolver;
import org.apache.hc.client5.http.auth.AuthCache;
import org.apache.hc.client5.http.auth.AuthScheme;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.Credentials;
import org.apache.hc.client5.http.auth.CredentialsProvider;
import org.apache.hc.client5.http.auth.CredentialsStore;
import org.apache.hc.client5.http.auth.StandardAuthScheme;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpHead;
import org.apache.hc.client5.http.classic.methods.HttpOptions;
import org.apache.hc.client5.http.classic.methods.HttpPatch;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.classic.methods.HttpTrace;
import org.apache.hc.client5.http.classic.methods.HttpUriRequest;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.config.TlsConfig;
import org.apache.hc.client5.http.cookie.Cookie;
import org.apache.hc.client5.http.cookie.CookieOrigin;
import org.apache.hc.client5.http.cookie.CookieSpec;
import org.apache.hc.client5.http.cookie.CookieStore;
import org.apache.hc.client5.http.cookie.MalformedCookieException;
import org.apache.hc.client5.http.entity.mime.ByteArrayBody;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.DefaultRequestRetryStrategy;
import org.apache.hc.client5.http.impl.async.CloseableHttpAsyncClient;
import org.apache.hc.client5.http.impl.async.HttpAsyncClientBuilder;
import org.apache.hc.client5.http.impl.auth.BasicAuthCache;
import org.apache.hc.client5.http.impl.auth.BasicScheme;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManagerBuilder;
import org.apache.hc.client5.http.impl.routing.DefaultRoutePlanner;
import org.apache.hc.client5.http.nio.AsyncClientConnectionOperator;
import org.apache.hc.client5.http.protocol.HttpClientContext;
import org.apache.hc.core5.concurrent.CancellableDependency;
import org.apache.hc.core5.concurrent.FutureCallback;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ConnectionClosedException;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.EntityDetails;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.HttpRequest;
import org.apache.hc.core5.http.HttpRequestInterceptor;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.HttpResponseInterceptor;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.apache.hc.core5.http.NoHttpResponseException;
import org.apache.hc.core5.http.ProtocolVersion;
import org.apache.hc.core5.http.RequestNotExecutedException;
import org.apache.hc.core5.http.config.CharCodingConfig;
import org.apache.hc.core5.http.config.Http1Config;
import org.apache.hc.core5.http.io.entity.BasicHttpEntity;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.core5.http.message.BasicClassicHttpResponse;
import org.apache.hc.core5.http.message.BasicHeader;
import org.apache.hc.core5.http.message.BasicHttpRequest;
import org.apache.hc.core5.http.nio.AsyncEntityProducer;
import org.apache.hc.core5.http.nio.AsyncResponseConsumer;
import org.apache.hc.core5.http.nio.CapacityChannel;
import org.apache.hc.core5.http.nio.DataStreamChannel;
import org.apache.hc.core5.http.nio.entity.AsyncEntityProducerWrapper;
import org.apache.hc.core5.http.nio.entity.BasicAsyncEntityProducer;
import org.apache.hc.core5.http.nio.ssl.TlsStrategy;
import org.apache.hc.core5.http.nio.support.BasicRequestProducer;
import org.apache.hc.core5.http.nio.support.classic.SharedInputBuffer;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.apache.hc.core5.http2.H2ConnectionException;
import org.apache.hc.core5.http2.H2Error;
import org.apache.hc.core5.http2.H2StreamResetException;
import org.apache.hc.core5.http2.H2StreamTimeoutException;
import org.apache.hc.core5.http2.HttpVersionPolicy;
import org.apache.hc.core5.http2.config.H2Config;
import org.apache.hc.core5.io.CloseMode;
import org.apache.hc.core5.reactor.IOReactorConfig;
import org.apache.hc.core5.util.TextUtils;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.htmlunit.WebRequest.HttpHint;
import org.htmlunit.http.HttpUtils;
import org.htmlunit.httpclient.HtmlUnitAuthSchemes;
import org.htmlunit.httpclient.HtmlUnitConnectionOperator;
import org.htmlunit.httpclient.HtmlUnitCookieSpecProvider;
import org.htmlunit.httpclient.HtmlUnitCookieStore;
import org.htmlunit.httpclient.HtmlUnitHeaderCharset;
import org.htmlunit.httpclient.HtmlUnitIOSession;
import org.htmlunit.httpclient.HtmlUnitInsecureOriginCookieStore;
import org.htmlunit.httpclient.HtmlUnitSameSiteCookieStore;
import org.htmlunit.httpclient.HtmlUnitTlsStrategy;
import org.htmlunit.httpclient.HttpClientConverter;
import org.htmlunit.util.KeyDataPair;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.UrlUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Default implementation of {@link WebConnection}, using the HttpClient library to perform HTTP requests.
 * <p>
 * The requests are executed by the asynchronous HttpClient; like the browsers HTTP/2 is used if the
 * server supports it (negotiated by ALPN for https connections), HTTP/1.1 otherwise.
 * </p>
 *
 * @author Mike Bowler
 * @author Noboru Sinohara
 * @author David D. Kilzer
 * @author Marc Guillemot
 * @author Brad Clarke
 * @author Ahmed Ashour
 * @author Nicolas Belisle
 * @author Ronald Brill
 * @author John J Murdoch
 * @author Carsten Steul
 * @author Hartmut Arlt
 * @author Lai Quang Duong
 */
public class HttpWebConnection implements WebConnection {

    private static final Logger LOG = LoggerFactory.getLogger(HttpWebConnection.class);

    /** The size of the buffer used for reading the content. */
    private static final int DOWNLOAD_BUFFER_SIZE = 8 * 1024;

    /** The max size for the initial buffer (from the content length). */
    private static final int MAX_INITIAL_DOWNLOAD_SIZE = 64 * 1024 * 1024;

    /** The context attribute holding the {@link RequestState}. */
    private static final String REQUEST_STATE = "htmlunit.requestState";

    /** The key of the client without a SOCKS proxy for the servers that require HTTP/1.1. */
    private static final ClientKey DIRECT_HTTP1_CLIENT = new ClientKey(null, -1, null, null, true);

    /** The key of the client without a SOCKS proxy. */
    private static final ClientKey DIRECT_CLIENT = new ClientKey(null, -1, null, null, false);

    private static final Pattern NTLM_CHALLENGE_PATTERN
            = Pattern.compile("(?:^|,)\\s*NTLM(?:\\s|,|$)", Pattern.CASE_INSENSITIVE);

    private static final int INITIAL_BUFFER_SIZE = 32 * 1024;

    /** The size of the flow control window of a HTTP/2 stream, the same as Chrome. */
    private static final int HTTP2_WINDOW_SIZE = 6 * 1024 * 1024;

    private static final String BOUNDARY_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final String FORM_URL_ENCODED = "application/x-www-form-urlencoded";

    private final WebClient webClient_;

    private String virtualHost_;
    private final HtmlUnitCookieSpecProvider htmlUnitCookieSpecProvider_;
    private final WebClientOptions usedOptions_;

    /** Guards the builder and the clients. */
    private final Object clientLock_ = new Object();
    private HttpAsyncClientBuilder httpClientBuilder_;
    /**
     * The started clients, one per SOCKS proxy (the key) and one without (key {@link #DIRECT_CLIENT});
     * there is a second one for the servers that require HTTP/1.1.
     */
    private final Map<ClientKey, CloseableHttpAsyncClient> httpClients_ = new HashMap<>();
    /** Whether the clients are closed also if {@link #close()} is never called. */
    private boolean cleanerRegistered_;

    /** Authentication cache shared among all threads of a web client. */
    // BasicAuthCache is thread-safe (ConcurrentHashMap based)
    private final AuthCache sharedAuthCache_ = new BasicAuthCache();

    /**
     * The user tokens of the hosts. HttpClient reuses a connection bound to a user (NTLM or
     * a TLS client certificate) only for requests with the same token.
     */
    private final Map<HttpHost, Object> userTokens_ = new ConcurrentHashMap<>();

    /** The servers (scheme, host, and port) supporting HTTP/2 but requiring HTTP/1.1 for the requests. */
    private final Set<String> http1Servers_ = ConcurrentHashMap.newKeySet();

    /**
     * Creates a new HTTP web connection instance.
     * @param webClient the WebClient that is using this connection
     */
    public HttpWebConnection(final WebClient webClient) {
        super();
        webClient_ = webClient;
        htmlUnitCookieSpecProvider_ = new HtmlUnitCookieSpecProvider(webClient.getBrowserVersion());
        usedOptions_ = new WebClientOptions();
    }

    /**
     * Returns whether the timeout occurred during the connect to the server or the (http) proxy.
     *
     * @param failure the reason of the failed request
     * @return {@code true} if there was no connection, therefore nothing was sent
     */
    static boolean isConnectTimeout(final IOException failure) {
        return failure instanceof ConnectTimeoutException;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public WebResponse getResponse(final WebRequest webRequest) throws IOException {
        final URL url = webRequest.getUrl();
        final String server = url.getProtocol() + "://" + url.getHost() + ":"
                                + (url.getPort() == -1 ? url.getDefaultPort() : url.getPort());

        if (!http1Servers_.contains(server)) {
            try {
                return getResponse(webRequest, server, false);
            }
            catch (final Http11RequiredException e) {
                // like the browsers, the request is sent again
                if (LOG.isDebugEnabled()) {
                    LOG.debug("HTTP/1.1 is used for '" + server + "': " + e.getMessage());
                }
            }
        }
        return getResponse(webRequest, server, true);
    }

    /**
     * Sends the request.
     *
     * @param webRequest the request
     * @param server the key of the server for {@link #http1Servers_}
     * @param http1 whether only HTTP/1.1 has to be used
     * @return the response
     * @throws Http11RequiredException if the server requires HTTP/1.1, it is safe to send the request again
     * @throws IOException in case of error
     */
    @SuppressWarnings("PMD.CloseResource") // the shared clients are closed by close()
    private WebResponse getResponse(final WebRequest webRequest, final String server, final boolean http1)
            throws IOException {
        final CloseableHttpAsyncClient httpClient = getHttpClient(webRequest, http1);

        HttpUriRequestBase httpMethod = null;
        try {
            try {
                httpMethod = makeHttpMethod(webRequest);
            }
            catch (final URISyntaxException e) {
                throw new IOException("Unable to create URI from URL: " + webRequest.getUrl().toExternalForm()
                        + " (reason: " + e.getMessage() + ")", e);
            }

            final URL url = webRequest.getUrl();
            final HttpHost httpHost = new HttpHost(url.getProtocol(), url.getHost(), url.getPort());
            final long startTime = System.currentTimeMillis();

            final InactivityTimeout inactivityTimeout = new InactivityTimeout(getTimeout(webRequest));
            final ResponseConsumer consumer = new ResponseConsumer(inactivityTimeout);
            final HttpClientContext httpContext =
                    createHttpContext(webRequest, httpMethod, inactivityTimeout, consumer);
            httpContext.setUserToken(userTokens_.get(httpHost));
            final Future<Void> future = httpClient.execute(httpHost,
                    createRequestProducer(httpMethod, inactivityTimeout), consumer,
                    null, httpContext, new FutureCallback<>() {
                        @Override
                        public void completed(final Void result) {
                            // nothing
                        }

                        @Override
                        public void failed(final Exception ex) {
                            consumer.failed(ex);
                        }

                        @Override
                        public void cancelled() {
                            consumer.failed(new CancellationException("Request cancelled"));
                        }
                    });
            httpMethod.setDependency(() -> future.cancel(true));

            try {
                final ClassicHttpResponse httpResponse = consumer.awaitResponse();
                return downloadResponse(httpMethod, webRequest, httpResponse, startTime);
            }
            catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
                final InterruptedIOException ex = new InterruptedIOException(
                        "Interrupted while waiting for the response of " + url.toExternalForm());
                ex.initCause(e);
                throw ex;
            }
            catch (final IOException e) {
                if (!http1 && isHttp11Required(e)) {
                    http1Servers_.add(server);
                    if (!consumer.isResponseStarted()) {
                        throw new Http11RequiredException("Required by the server", e);
                    }
                }
                throw e;
            }
            finally {
                final Object userToken = httpContext.getUserToken();
                if (userToken != null) {
                    userTokens_.put(httpHost, userToken);
                }

                if (consumer.isBodyConsumed()) {
                    // wait for the end of the exchange; the connection is reused by the next request
                    consumer.awaitRelease();
                }
                else {
                    // the body was not read completely (e.g. the download was blocked) - close the connection
                    future.cancel(true);
                }
            }
        }
        catch (final Error e) {
            // in case of an error (e.g. a StackOverflowError) the clients might be in an inconsistent state
            // => best solution, discard the HttpClient instances.
            closeHttpClients();
            throw e;
        }
        finally {
            if (httpMethod != null) {
                onResponseGenerated(httpMethod);
            }
        }
    }

    private static boolean isHttp11Required(final IOException failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof Http11RequiredException
                    || cause instanceof H2StreamResetException reset
                        && reset.getCode() == H2Error.HTTP_1_1_REQUIRED.getCode()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Called when the response has been generated. Default action is to release
     * the HttpMethod's connection. Subclasses may override.
     * @param httpMethod the httpMethod used (can be null)
     */
    protected void onResponseGenerated(final HttpUriRequest httpMethod) {
        // nothing to do
    }

    /**
     * Creates the {@link HttpClientContext} for the request; every request has its own context but all
     * contexts share the authentication cache.
     */
    private HttpClientContext createHttpContext(final WebRequest webRequest, final HttpUriRequestBase httpMethod,
            final InactivityTimeout inactivityTimeout, final ResponseConsumer consumer) {
        final HttpClientContext httpContext = HttpClientContext.create();

        // Tell the client where to get its credentials from
        // (it may have changed on the webClient since last call to getHttpClientFor(...))
        final CredentialsStore credentialsProvider = webClient_.getCredentialsProvider();
        httpContext.setAuthCache(new CredentialsAwareAuthCache(sharedAuthCache_, credentialsProvider));

        // if the used url contains credentials, we have to add this
        final Credentials requestUrlCredentials = webRequest.getUrlCredentials();
        if (null != requestUrlCredentials) {
            final URL requestUrl = webRequest.getUrl();
            final AuthScope authScope = new AuthScope(requestUrl.getHost(), requestUrl.getPort());
            // updating our client to keep the credentials for the next request
            credentialsProvider.setCredentials(authScope, requestUrlCredentials);
        }

        // if someone has set credentials to this request, we have to add this
        final Credentials requestCredentials = webRequest.getCredentials();
        if (null != requestCredentials) {
            final URL requestUrl = webRequest.getUrl();
            final AuthScope authScope = new AuthScope(requestUrl.getHost(), requestUrl.getPort());
            // updating our client to keep the credentials for the next request
            credentialsProvider.setCredentials(authScope, requestCredentials);
        }
        httpContext.setCredentialsProvider(credentialsProvider);

        httpContext.setRequestConfig(createRequestConfig(getTimeout(webRequest)));

        httpContext.setAttribute(HtmlUnitRoutePlanner.LOCAL_ADDRESS, webClient_.getOptions().getLocalAddress());

        // the proxy; SOCKS proxies are handled by the client (see getHttpClient())
        if (webRequest.getProxyHost() != null && !webRequest.isSocksProxy()) {
            httpContext.setAttribute(HtmlUnitRoutePlanner.PROXY, new HttpHost(webRequest.getProxyScheme(),
                    webRequest.getProxyHost(), webRequest.getProxyPort()));
        }

        httpContext.setAttribute(REQUEST_STATE, new RequestState(webRequest, getHeaderSetters(webRequest),
                createCookieOrigin(webRequest, httpMethod), inactivityTimeout, consumer));
        return httpContext;
    }

    private static RequestConfig createRequestConfig(final int timeout) {
        final Timeout t = Timeout.ofMilliseconds(timeout);
        @SuppressWarnings("deprecation") // the connect timeout per request
        final RequestConfig.Builder builder = RequestConfig.custom()
                .setRedirectsEnabled(false)
                .setProtocolUpgradeEnabled(false)
                .setContentCompressionEnabled(false)
                .setTargetPreferredAuthSchemes(HtmlUnitAuthSchemes.PREFERRED)
                .setProxyPreferredAuthSchemes(HtmlUnitAuthSchemes.PREFERRED)

                // timeout
                .setConnectTimeout(t)
                .setConnectionRequestTimeout(t)
                .setResponseTimeout(t);
        return builder.build();
    }

    /**
     * Creates the origin used to select the cookies for the request.
     *
     * @param webRequest the request
     * @param httpMethod the method; the path is used like it is sent (without any decoding)
     * @return the origin
     */
    private static CookieOrigin createCookieOrigin(final WebRequest webRequest, final HttpUriRequestBase httpMethod) {
        final URL url = webRequest.getUrl();
        final int port = UrlUtils.getEffectivePort(url);

        String path = httpMethod.getPath();
        final int queryStart = path.indexOf('?');
        if (queryStart != -1) {
            path = path.substring(0, queryStart);
        }
        return new CookieOrigin(url.getHost(), Math.max(port, 0), path, "https".equals(url.getProtocol()));
    }

    /**
     * Creates an <code>HttpMethod</code> instance according to the specified parameters.
     * @param webRequest the request
     * @return the <code>HttpMethod</code> instance constructed according to the specified parameters
     * @throws URISyntaxException in case of syntax problems
     */
    private HttpUriRequestBase makeHttpMethod(final WebRequest webRequest) throws URISyntaxException {
        final Charset charset = webRequest.getCharset();
        // Make sure that the URL is fully encoded. IE actually sends some Unicode chars in request
        // URLs; because of this we allow some Unicode chars in URLs. However, at this point we're
        // handing things over the HttpClient, and HttpClient will blow up if we leave these Unicode
        // chars in the URL.
        final URL url = UrlUtils.encodeUrl(webRequest.getUrl(), charset, webClient_.getBrowserVersion());

        String requestQuery = url.getQuery();
        final URI uri = getVirtualHost() == null
                ? UrlUtils.toURI(url, requestQuery) : URI.create(getVirtualHost());
        final HttpUriRequestBase httpMethod = buildHttpMethod(webRequest.getHttpMethod(), uri);

        // developer note:
        // this has to be in sync with org.htmlunit.WebRequest.getRequestParameters()

        // POST, PUT, PATCH, DELETE, OPTIONS
        final HttpMethod method = webRequest.getHttpMethod();
        if (method == HttpMethod.POST
                || method == HttpMethod.PUT
                || method == HttpMethod.PATCH
                || method == HttpMethod.DELETE
                || method == HttpMethod.OPTIONS) {

            if (FormEncodingType.URL_ENCODED == webRequest.getEncodingType()) {
                if (webRequest.getRequestBody() == null) {
                    final List<NameValuePair> pairs = webRequest.getRequestParameters();
                    final String query = HttpUtils.toQueryFormFields(pairs, charset);

                    if (webRequest.hasHint(HttpHint.IncludeCharsetInContentTypeHeader)) {
                        httpMethod.setEntity(createEntity(query, charset,
                                ContentType.create(FORM_URL_ENCODED, charset)));
                    }
                    else {
                        httpMethod.setEntity(createEntity(query, charset,
                                ContentType.create(FORM_URL_ENCODED)));
                    }
                }
                else {
                    final String body = StringUtils.defaultString(webRequest.getRequestBody());
                    httpMethod.setEntity(createEntity(body, charset, ContentType.create(FORM_URL_ENCODED)));
                }
            }
            else if (FormEncodingType.TEXT_PLAIN == webRequest.getEncodingType()) {
                if (webRequest.getRequestBody() == null) {
                    final StringBuilder body = new StringBuilder();
                    for (final NameValuePair pair : webRequest.getRequestParameters()) {
                        body.append(StringUtils.remove(StringUtils.remove(pair.getName(), '\r'), '\n'))
                            .append('=')
                            .append(StringUtils.remove(StringUtils.remove(pair.getValue(), '\r'), '\n'))
                            .append("\r\n");
                    }
                    httpMethod.setEntity(createEntity(body.toString(), charset,
                            ContentType.create(MimeType.TEXT_PLAIN)));
                }
                else {
                    final String body = StringUtils.defaultString(webRequest.getRequestBody());
                    httpMethod.setEntity(createEntity(body, charset, ContentType.create(MimeType.TEXT_PLAIN, charset)));
                }
            }
            else if (FormEncodingType.MULTIPART == webRequest.getEncodingType()) {
                final MultipartEntityBuilder builder = MultipartEntityBuilder.create().setLaxMode();
                builder.setCharset(charset);
                builder.setBoundary(createBoundary());
                // like the browsers, without the charset parameter
                // (ContentType.MULTIPART_FORM_DATA, the default, has the charset ISO-8859-1)
                builder.setContentType(ContentType.create(FormEncodingType.MULTIPART.getName()));

                for (final NameValuePair pair : webRequest.getRequestParameters()) {
                    if (pair instanceof KeyDataPair dataPair) {
                        buildFilePart(dataPair, builder);
                    }
                    else {
                        builder.addTextBody(escapeMimeField(pair.getName()), pair.getValue(),
                                ContentType.create(MimeType.TEXT_PLAIN, charset));
                    }
                }
                httpMethod.setEntity(builder.build());
            }
            else {
                // for instance a PATCH request
                final String body = webRequest.getRequestBody();
                if (body != null) {
                    httpMethod.setEntity(createEntity(body, charset, ContentType.create(MimeType.TEXT_PLAIN, charset)));
                }
            }
        }
        else {
            // GET, TRACE, HEAD
            final List<NameValuePair> pairs = webRequest.getRequestParameters();
            if (!pairs.isEmpty()) {
                requestQuery = HttpUtils.toQueryFormFields(pairs, charset);
                httpMethod.setUri(UrlUtils.toURI(url, requestQuery));
            }
        }

        if (getVirtualHost() == null) {
            // the URI is only a normalized version of the url, the request has to contain the url like it is;
            // the browsers are sending a '%' that is not part of a valid escape sequence without any change
            final String path = url.getPath();
            String requestTarget = path.startsWith("/") ? path : "/" + path;
            if (requestQuery != null) {
                requestTarget += "?" + requestQuery;
            }
            httpMethod.setPath(requestTarget);
        }
        else {
            // the request is sent to the host of the url
            httpMethod.setScheme(webRequest.getUrl().getProtocol());
            httpMethod.setAuthority(new org.apache.hc.core5.net.URIAuthority(webRequest.getUrl().getHost(),
                    webRequest.getUrl().getPort()));
        }
        return httpMethod;
    }

    private static HttpEntity createEntity(final String content, final Charset charset,
            final ContentType contentType) {
        return new ByteArrayEntity(content.getBytes(charset), contentType);
    }

    /**
     * Creates the producer sending the request; the content of the request entity is buffered,
     * this makes the request repeatable.
     */
    @SuppressWarnings("PMD.CloseResource") // writeTo() releases the resources of the entity content
    private static BasicRequestProducer createRequestProducer(final HttpUriRequestBase httpMethod,
            final InactivityTimeout inactivityTimeout) throws IOException {
        final HttpEntity entity = httpMethod.getEntity();
        AsyncEntityProducer entityProducer = null;
        if (entity != null) {
            final byte[] content;
            try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                entity.writeTo(bos);
                content = bos.toByteArray();
            }
            final String contentType = entity.getContentType();
            entityProducer = new AsyncEntityProducerWrapper(new BasicAsyncEntityProducer(content,
                    contentType == null ? null : ContentType.parse(contentType))) {
                @Override
                public void produce(final DataStreamChannel channel) throws IOException {
                    // sending (a part of) the content
                    inactivityTimeout.restart();
                    super.produce(channel);
                }
            };
        }
        return new BasicRequestProducer(httpMethod, entityProducer);
    }

    /**
     * Escapes the field name and the file name of a multipart/form-data part like the browsers do:
     * a line feed is replaced by '%0A', a carriage return by '%0D' and a double quote by '%22'.
     * Without this a carriage return or line feed breaks out of the Content-Disposition header and
     * a double quote out of the quoted name, so a script controlling a field name or a file name
     * (e.g. via FormData) could inject additional part headers or parts into the request body.
     *
     * @see <a href="https://html.spec.whatwg.org/multipage/form-control-infrastructure.html#multipart-form-data">
     *     HTML Living Standard - multipart/form-data encoding algorithm</a>
     * @param value the field name or file name
     * @return the escaped value
     */
    private static String escapeMimeField(final String value) {
        if (value == null) {
            return null;
        }
        return value.replace("\n", "%0A").replace("\r", "%0D").replace("\"", "%22");
    }

    /**
     * Creates the boundary of a multipart/form-data request in the format of the browser.
     *
     * @return the boundary
     */
    private String createBoundary() {
        final ThreadLocalRandom random = ThreadLocalRandom.current();
        if (webClient_.getBrowserVersion().hasFeature(HTTP_MULTIPART_BOUNDARY_GECKO)) {
            return "----geckoformboundary" + Long.toHexString(random.nextLong()) + Long.toHexString(random.nextLong());
        }

        final StringBuilder boundary = new StringBuilder("----WebKitFormBoundary");
        for (int i = 0; i < 16; i++) {
            boundary.append(BOUNDARY_CHARS.charAt(random.nextInt(BOUNDARY_CHARS.length())));
        }
        return boundary.toString();
    }

    void buildFilePart(final KeyDataPair pairWithFile, final MultipartEntityBuilder builder) {
        String mimeType = pairWithFile.getMimeType();
        if (mimeType == null) {
            mimeType = MimeType.APPLICATION_OCTET_STREAM;
        }

        final ContentType contentType = ContentType.create(mimeType);

        final String name = escapeMimeField(pairWithFile.getName());

        final File file = pairWithFile.getFile();
        if (file != null) {
            String filename = pairWithFile.getFileName();
            if (filename == null) {
                filename = pairWithFile.getFile().getName();
            }
            builder.addBinaryBody(name, file, contentType, escapeMimeField(filename));
            return;
        }

        final byte[] data = pairWithFile.getData();
        if (data != null) {
            String filename = pairWithFile.getFileName();
            if (filename == null) {
                filename = pairWithFile.getValue();
            }

            builder.addBinaryBody(name, data, contentType, escapeMimeField(filename));
            return;
        }

        builder.addPart(name, new ByteArrayBody(new byte[0], contentType, escapeMimeField(pairWithFile.getValue())));
    }

    /**
     * Creates and returns a new HttpClient HTTP method based on the specified parameters.
     * @param submitMethod the submit method being used
     * @param uri the uri being used
     * @return a new HttpClient HTTP method based on the specified parameters
     */
    private static HttpUriRequestBase buildHttpMethod(final HttpMethod submitMethod, final URI uri) {
        final HttpUriRequestBase method = switch (submitMethod) {
            case GET -> new HttpGet(uri);
            case POST -> new HttpPost(uri);
            case PUT -> new HttpPut(uri);
            case DELETE -> new HttpDelete(uri);
            case OPTIONS -> new HttpOptions(uri);
            case HEAD -> new HttpHead(uri);
            case TRACE -> new HttpTrace(uri);
            case PATCH -> new HttpPatch(uri);
        };
        return method;
    }

    /**
     * Lazily initializes the builder used to create the internal HTTP clients.
     *
     * @return the initialized builder
     */
    protected HttpAsyncClientBuilder getHttpClientBuilder() {
        synchronized (clientLock_) {
            if (httpClientBuilder_ == null) {
                final HttpAsyncClientBuilder builder = createHttpClientBuilder();

                builder.setUserAgent(webClient_.getBrowserVersion().getUserAgent());

                // the headers in the order of the browser, the cookies
                builder.addRequestInterceptorFirst(new RequestHeadersInterceptor());
                builder.addRequestInterceptorLast(new RequestHeadersLastInterceptor());
                builder.addResponseInterceptorLast(new ResponseCookiesInterceptor());
                builder.addResponseInterceptorLast(new NtlmRequiresHttp11Interceptor());

                builder.setRoutePlanner(new HtmlUnitRoutePlanner());
                builder.setDefaultAuthSchemeRegistry(HtmlUnitAuthSchemes.createRegistry());

                httpClientBuilder_ = builder;
            }
            return httpClientBuilder_;
        }
    }

    /**
     * Returns the timeout to use for socket and connection timeouts for HttpConnectionManager.
     * Is overridden to 0 by StreamingWebConnection which keeps reading after a timeout and
     * must have long running connections explicitly terminated.
     * @param webRequest the request might have his own timeout
     * @return the WebClient's timeout
     */
    protected int getTimeout(final WebRequest webRequest) {
        if (webRequest == null || webRequest.getTimeout() < 0) {
            return webClient_.getOptions().getTimeout();
        }

        return webRequest.getTimeout();
    }

    /**
     * Creates the <code>HttpAsyncClientBuilder</code> that will be used by this WebClient.
     * Extensions may override this method in order to create a customized
     * <code>HttpAsyncClientBuilder</code> instance.
     * <p>
     * HtmlUnit handles the redirects, the cookies and the content decoding itself; the
     * returned builder should have this disabled.
     * </p>
     * @return the <code>HttpAsyncClientBuilder</code> that will be used by this WebConnection
     */
    protected HttpAsyncClientBuilder createHttpClientBuilder() {
        final HttpAsyncClientBuilder builder = HttpAsyncClientBuilder.create()
                // no limits like HttpClient 4; the default for HttpClient 5 are 100 headers and 8192 chars per line
                .setHttp1Config(Http1Config.custom()
                                    .setMaxHeaderCount(-1)
                                    .setMaxLineLength(-1)
                                    .build())
                // like the browsers, no push; the default window size limits the throughput
                .setH2Config(H2Config.custom()
                                    .setPushEnabled(false)
                                    .setInitialWindowSize(HTTP2_WINDOW_SIZE)
                                    .build())
                // accept the same headers as the browsers
                .setCharCodingConfig(CharCodingConfig.custom()
                                    .setCharset(HtmlUnitHeaderCharset.INSTANCE)
                                    .setMalformedInputAction(CodingErrorAction.REPLACE)
                                    .setUnmappableInputAction(CodingErrorAction.REPLACE)
                                    .build())
                .disableRedirectHandling()
                .disableCookieManagement()
                .disableContentCompression()
                .disableRequestPriority()
                .setRequestRetryStrategy(new HtmlUnitRetryStrategy());

        // the wire log of HttpClient is written by the default decorator
        if (!LoggerFactory.getLogger("org.apache.hc.client5.http.wire").isDebugEnabled()) {
            builder.setIoSessionDecorator(HtmlUnitIOSession::decorate);
        }
        return builder;
    }

    /**
     * Returns the (started) client to be used for the request. React on changes that may have
     * occurred on the WebClient settings. Registering as a listener would be probably better.
     */
    private CloseableHttpAsyncClient getHttpClient(final WebRequest webRequest, final boolean http1) {
        final WebClientOptions options = webClient_.getOptions();

        synchronized (clientLock_) {
            // new clients if the settings have changed
            if (options.isUseInsecureSSL() != usedOptions_.isUseInsecureSSL()
                    || options.getSSLClientCertificateStore() != usedOptions_.getSSLClientCertificateStore()
                    || options.getSSLTrustStore() != usedOptions_.getSSLTrustStore()
                    || options.getSSLClientCipherSuites() != usedOptions_.getSSLClientCipherSuites()
                    || options.getSSLClientProtocols() != usedOptions_.getSSLClientProtocols()
                    || options.getSSLContext() != usedOptions_.getSSLContext()
                    || options.getProxyConfig() != usedOptions_.getProxyConfig()
                    || options.getConnectionTimeToLive() != usedOptions_.getConnectionTimeToLive()) {
                closeHttpClients();

                usedOptions_.setUseInsecureSSL(options.isUseInsecureSSL());
                usedOptions_.setSSLClientCertificateKeyStore(options.getSSLClientCertificateStore(),
                                options.getSSLClientCertificatePassword());
                usedOptions_.setSSLTrustStore(options.getSSLTrustStore());
                usedOptions_.setSSLClientCipherSuites(options.getSSLClientCipherSuites());
                usedOptions_.setSSLClientProtocols(options.getSSLClientProtocols());
                usedOptions_.setSSLContext(options.getSSLContext());
                usedOptions_.setProxyConfig(options.getProxyConfig());
                usedOptions_.setConnectionTimeToLive(options.getConnectionTimeToLive());
            }

            ClientKey key = http1 ? DIRECT_HTTP1_CLIENT : DIRECT_CLIENT;
            if (isSocksProxy(webRequest)) {
                // the credentials are part of the setup of the client
                final Credentials credentials = getSocksCredentials(webRequest);
                key = new ClientKey(webRequest.getProxyHost(), webRequest.getProxyPort(),
                        credentials == null ? null : credentials.getUserPrincipal().getName(),
                        credentials == null ? null : String.valueOf(HttpClientConverter.getPassword(credentials)),
                        http1);
            }

            CloseableHttpAsyncClient httpClient = httpClients_.get(key);
            if (httpClient == null) {
                httpClient = buildHttpClient(webRequest, http1);
                httpClient.start();
                httpClients_.put(key, httpClient);

                if (!cleanerRegistered_) {
                    cleanerRegistered_ = true;
                    WebClient.registerCleanerAction(this, new CloseClientsAction(httpClients_));
                }
            }
            return httpClient;
        }
    }

    /**
     * Creates the builder for the connection manager that will be used for the given request (and all the
     * following ones using the same proxy). Extensions may override this method in order to customize the
     * connection manager, e.g. to use a different {@link DnsResolver}. Everything depending on the
     * {@link WebClientOptions} is set by this class later on.
     *
     * @param webRequest the first request
     * @return the builder
     */
    protected PoolingAsyncClientConnectionManagerBuilder createConnectionManagerBuilder(final WebRequest webRequest) {
        return isSocksProxy(webRequest)
                ? new SocksConnectionManagerBuilder() : new ConnectionManagerBuilder();
    }

    /**
     * Returns whether the request has to be sent using a SOCKS proxy.
     *
     * @param webRequest the request
     * @return {@code true} if there is a SOCKS proxy
     */
    private static boolean isSocksProxy(final WebRequest webRequest) {
        return webRequest.isSocksProxy() && webRequest.getProxyHost() != null;
    }

    /**
     * Returns the credentials for the SOCKS proxy of the request.
     *
     * @param webRequest the request
     * @return the credentials or {@code null}
     */
    private Credentials getSocksCredentials(final WebRequest webRequest) {
        return webClient_.getCredentialsProvider().getCredentials(
                new AuthScope(webRequest.getProxyHost(), webRequest.getProxyPort()), null);
    }

    /**
     * Builds the client for the request (and all the following ones using the same proxy).
     *
     * @param webRequest the first request
     * @param http1 whether only HTTP/1.1 has to be used
     * @return the client (not started)
     */
    private CloseableHttpAsyncClient buildHttpClient(final WebRequest webRequest, final boolean http1) {
        final WebClientOptions options = webClient_.getOptions();
        final HttpAsyncClientBuilder builder = getHttpClientBuilder();

        final ConnectionConfig.Builder connectionConfig = ConnectionConfig.custom();
        final long connectionTimeToLive = options.getConnectionTimeToLive();
        if (connectionTimeToLive > 0) {
            connectionConfig.setTimeToLive(TimeValue.ofMilliseconds(connectionTimeToLive));
        }

        // the connection manager is closed by the client
        builder.setConnectionManager(createConnectionManagerBuilder(webRequest)
                    .setTlsStrategy(HtmlUnitTlsStrategy.build(options))
                    .setDefaultTlsConfig(TlsConfig.custom()
                                            .setVersionPolicy(http1
                                                    ? HttpVersionPolicy.FORCE_HTTP_1 : HttpVersionPolicy.NEGOTIATE)
                                            .build())
                    .setDefaultConnectionConfig(connectionConfig.build())
                    .setMaxConnPerRoute(6)
                    // HttpClient 5.7 closes the (shared) connection if one of the requests fails, is aborted
                    // or runs into a timeout; all the other running requests using it would fail also
                    .setMessageMultiplexing(false)
                    .build());

        // the timeouts are checked in the select interval (default 1 second)
        // one I/O dispatcher thread is enough for one WebClient (the default is one thread per cpu core);
        // every thread has its own selector, creating them for every WebClient is expensive
        final IOReactorConfig.Builder ioReactorConfig = IOReactorConfig.custom()
                .setSelectInterval(TimeValue.ofMilliseconds(100))
                .setIoThreadCount(1);
        if (isSocksProxy(webRequest)) {
            ioReactorConfig.setSocksProxyAddress(
                    new InetSocketAddress(webRequest.getProxyHost(), webRequest.getProxyPort()));

            final Credentials credentials = getSocksCredentials(webRequest);
            if (credentials != null) {
                ioReactorConfig.setSocksProxyUsername(credentials.getUserPrincipal().getName());
                ioReactorConfig.setSocksProxyPassword(String.valueOf(HttpClientConverter.getPassword(credentials)));
            }
        }
        builder.setIOReactorConfig(ioReactorConfig.build());

        return builder.build();
    }

    private void closeHttpClients() {
        final List<CloseableHttpAsyncClient> clients;
        synchronized (clientLock_) {
            clients = new ArrayList<>(httpClients_.values());
            httpClients_.clear();
        }
        userTokens_.clear();
        clients.forEach(client -> client.close(CloseMode.GRACEFUL));
    }

    /**
     * Sets the virtual host.
     * @param virtualHost the virtualHost to set
     */
    public void setVirtualHost(final String virtualHost) {
        virtualHost_ = virtualHost;
    }

    /**
     * Gets the virtual host.
     * @return virtualHost The current virtualHost
     */
    public String getVirtualHost() {
        return virtualHost_;
    }

    /**
     * Converts an HttpMethod into a {@link WebResponse}.
     * @param httpResponse the web server's response
     * @param webRequest the {@link WebRequest}
     * @param responseBody the {@link DownloadedContent}
     * @param loadTime the download time
     * @return a wrapper for the downloaded body.
     */
    protected WebResponse makeWebResponse(final HttpResponse httpResponse,
            final WebRequest webRequest, final DownloadedContent responseBody, final long loadTime) {

        String statusMessage = httpResponse.getReasonPhrase();
        if (statusMessage == null) {
            // HTTP/2 has no reason phrase
            statusMessage = "";
        }
        final int statusCode = httpResponse.getCode();
        final List<NameValuePair> headers = new ArrayList<>();
        for (final Header header : httpResponse.getHeaders()) {
            headers.add(new NameValuePair(header.getName(), header.getValue()));
        }
        final WebResponseData responseData = new WebResponseData(responseBody, statusCode, statusMessage, headers);
        return newWebResponseInstance(responseData, loadTime, webRequest);
    }

    /**
     * Downloads the response.
     * This calls {@link #downloadResponseBody(ClassicHttpResponse)} and constructs the {@link WebResponse}.
     * @param httpMethod the HttpUriRequest
     * @param webRequest the {@link WebRequest}
     * @param httpResponse the web server's response; the entity streams the content
     * @param startTime the download start time
     * @return a wrapper for the downloaded body.
     * @throws IOException in case of problem reading/saving the body
     */
    protected WebResponse downloadResponse(final HttpUriRequest httpMethod,
            final WebRequest webRequest, final ClassicHttpResponse httpResponse,
            final long startTime) throws IOException {

        final DownloadedContent downloadedBody = downloadResponseBody(httpResponse);
        final long endTime = System.currentTimeMillis();

        return makeWebResponse(httpResponse, webRequest, downloadedBody, endTime - startTime);
    }

    /**
     * Downloads the response body.
     * @param httpResponse the web server's response
     * @return a wrapper for the downloaded body.
     * @throws IOException in case of problem reading/saving the body
     */
    @SuppressWarnings("PMD.CloseResource") // the content stream of the entity is closed by downloadContent()
    protected DownloadedContent downloadResponseBody(final ClassicHttpResponse httpResponse) throws IOException {
        final HttpEntity httpEntity = httpResponse.getEntity();
        if (httpEntity == null) {
            return new DownloadedContent.InMemory(null);
        }

        try (InputStream is = httpEntity.getContent()) {
            // the content length is -1 if unknown or if the content gets decompressed
            return downloadContent(is, webClient_.getOptions().getMaxInMemory(),
                        webClient_.getOptions().getTempFileDirectory(), httpEntity.getContentLength());
        }
    }

    /**
     * Reads the content of the stream and saves it in memory or on the file system.
     * @param is the stream to read
     * @param maxInMemory the maximumBytes to store in memory, after which save to a local file
     * @param tempFileDirectory the directory to be used or null for the system default
     * @return a wrapper around the downloaded content
     * @throws IOException in case of read issues
     */
    public static DownloadedContent downloadContent(final InputStream is, final int maxInMemory,
            final File tempFileDirectory) throws IOException {
        return downloadContent(is, maxInMemory, tempFileDirectory, -1);
    }

    /**
     * Reads the content of the stream and saves it in memory or on the file system.
     * @param is the stream to read
     * @param maxInMemory the maximumBytes to store in memory, after which save to a local file
     * @param tempFileDirectory the directory to be used or null for the system default
     * @param expectedLength the expected length of the content (e.g. from the content-length header);
     *        used as initial buffer size to avoid growing and copying the buffer; -1 if unknown
     * @return a wrapper around the downloaded content
     * @throws IOException in case of read issues
     */
    public static DownloadedContent downloadContent(final InputStream is, final int maxInMemory,
            final File tempFileDirectory, final long expectedLength) throws IOException {
        if (is == null) {
            return new DownloadedContent.InMemory(null);
        }

        // the content length is sent by the server; don't trust it too much
        // if the content has exactly the expected length, the buffer is used without copying
        int initialSize = 1024;
        if (expectedLength > 0 && expectedLength <= MAX_INITIAL_DOWNLOAD_SIZE
                && (maxInMemory <= 0 || expectedLength <= maxInMemory)) {
            initialSize = (int) expectedLength;
        }

        try (DownloadBuffer bos = new DownloadBuffer(initialSize)) {
            final byte[] buffer = new byte[DOWNLOAD_BUFFER_SIZE];
            int nbRead;
            try {
                while ((nbRead = is.read(buffer)) != -1) {
                    bos.write(buffer, 0, nbRead);
                    if (maxInMemory > 0 && bos.size() > maxInMemory) {
                        // we have exceeded the max for memory, let's write everything to a temporary file;
                        // Files.createTempFile() restricts the access to the owner of the file
                        final Path path = tempFileDirectory == null
                                ? Files.createTempFile("htmlunit", ".tmp")
                                : Files.createTempFile(tempFileDirectory.toPath(), "htmlunit", ".tmp");
                        final File file = path.toFile();
                        file.deleteOnExit();
                        try (OutputStream fos = Files.newOutputStream(path)) {
                            bos.writeTo(fos); // what we have already read
                            IOUtils.copyLarge(is, fos); // what remains from the server response
                        }
                        return new DownloadedContent.OnFile(file, true);
                    }
                }
            }
            catch (final ConnectionClosedException e) {
                LOG.warn("Connection was closed while reading from stream.", e);
                return new DownloadedContent.InMemory(bos.toByteArray());
            }
            catch (final EOFException e) {
                // this might happen with broken gzip content
                LOG.warn("EOFException while reading from stream.", e);
                return new DownloadedContent.InMemory(bos.toByteArray());
            }

            return new DownloadedContent.InMemory(bos.toByteArray());
        }
    }

    /**
     * A {@link ByteArrayOutputStream} without synchronization that returns the internal
     * buffer (without copying) if the content fills the buffer completely.
     */
    private static final class DownloadBuffer extends ByteArrayOutputStream {

        DownloadBuffer(final int size) {
            super(size);
        }

        @Override
        @SuppressWarnings("PMD.AvoidSynchronizedAtMethodLevel") // overridden to remove the synchronization
        public void write(final byte[] b, final int off, final int len) {
            final int newCount = count + len;
            if (newCount > buf.length) {
                buf = Arrays.copyOf(buf, Math.max(newCount, buf.length << 1));
            }
            System.arraycopy(b, off, buf, count, len);
            count = newCount;
        }

        @Override
        @SuppressWarnings("PMD.AvoidSynchronizedAtMethodLevel") // overridden to remove the synchronization
        public byte[] toByteArray() {
            if (count == buf.length) {
                return buf;
            }
            return Arrays.copyOf(buf, count);
        }
    }

    /**
     * Constructs an appropriate WebResponse.
     * May be overridden by subclasses to return a specialized WebResponse.
     * @param responseData Data that was sent back
     * @param webRequest the request used to get this response
     * @param loadTime How long the response took to be sent
     * @return the new WebResponse
     */
    protected WebResponse newWebResponseInstance(
            final WebResponseData responseData,
            final long loadTime,
            final WebRequest webRequest) {
        return new WebResponse(responseData, webRequest, loadTime);
    }

    /**
     * Returns the {@code Sec-Fetch-Mode} value to use for this request: the explicit
     * override set on the request if any, otherwise the default mode implied by its
     * {@link WebRequest.FetchDestination}.
     * @param webRequest the request
     * @return the {@code Sec-Fetch-Mode} header value
     */
    private static String computeSecFetchMode(final WebRequest webRequest) {
        final WebRequest.FetchMode override = webRequest.getFetchModeOverride();
        if (override != null) {
            return override.getValue();
        }
        return defaultFetchModeFor(webRequest.getFetchDestination()).getValue();
    }

    /**
     * The default {@link WebRequest.FetchMode} implied by a given
     * {@link WebRequest.FetchDestination}, absent an explicit override.
     * @param destination the destination
     * @return the default mode for that destination
     */
    private static WebRequest.FetchMode defaultFetchModeFor(final WebRequest.FetchDestination destination) {
        switch (destination) {
            case DOCUMENT:
            case IFRAME:
            case FRAME:
                return WebRequest.FetchMode.NAVIGATE;

            // fonts are always fetched in CORS mode regardless of crossorigin attribute;
            // XHR/fetch() default to CORS mode too (fetch() can override to no-cors/same-origin,
            // via WebRequest.setFetchModeOverride)
            case FONT:
            case MANIFEST:
            case EMPTY:
                return WebRequest.FetchMode.CORS;

            // workers can never be cross-origin
            case WORKER:
            case SHARED_WORKER:
            case SERVICE_WORKER:
                return WebRequest.FetchMode.SAME_ORIGIN;

            case WEBSOCKET:
                return WebRequest.FetchMode.WEBSOCKET;

            // image, script, style, object, embed, audio, video, track, report
            default:
                return WebRequest.FetchMode.NO_CORS;
        }
    }

    /**
     * Computes the {@code Sec-Fetch-Site} value for this request by comparing the
     * request's {@link WebRequest#getRequestingUrl() initiator} against the target
     * URL.
     * @param webRequest the request
     * @param targetUrl the target URL (passed separately since callers already have it)
     * @return one of {@code none}, {@code same-origin}, {@code same-site} or {@code cross-site}
     */
    private static String computeSecFetchSite(final WebRequest webRequest, final URL targetUrl) {
        final URL requestingUrl = webRequest.getRequestingUrl();
        if (requestingUrl == null) {
            // no initiator - e.g. a typed URL, bookmark, or other browser-chrome-initiated navigation
            return "none";
        }
        if (UrlUtils.isSameOrigin(requestingUrl, targetUrl)) {
            return "same-origin";
        }
        if (HttpClientConverter.isSameSite(requestingUrl, targetUrl)) {
            return "same-site";
        }
        return "cross-site";
    }

    private List<HeaderSetter> getHeaderSetters(final WebRequest webRequest) {
        final List<HeaderSetter> list = new ArrayList<>();
        final Map<String, String> requestHeaders = new HashMap<>(webRequest.getAdditionalHeaders());
        final URL url = webRequest.getUrl();
        final StringBuilder host = new StringBuilder(url.getHost());

        final BrowserVersion browserVersion = webClient_.getBrowserVersion();

        final int port = url.getPort();
        if (port > 0 && port != url.getDefaultPort()) {
            host.append(':').append(port);
        }

        // Both Sec-Fetch-* (https://www.w3.org/TR/fetch-metadata/) and Client Hints
        // (https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Sec-CH-UA) are
        // only sent to potentially-trustworthy target origins; computed once up front.
        final boolean isSecureContext = UrlUtils.isPotentiallyTrustworthy(url);

        // computed unconditionally: also drives Upgrade-Insecure-Requests below,
        // which is not gated by origin trustworthiness the way Sec-Fetch-*/Client
        // Hints are
        final String secFetchMode = computeSecFetchMode(webRequest);

        // make sure the headers are added in the right order
        final String[] headerNames = browserVersion.getHeaderNamesOrdered();
        for (final String header : headerNames) {
            if (HttpHeader.HOST.equals(header)) {
                list.add(new HostHeaderSetter(host.toString()));
            }
            else if (HttpHeader.USER_AGENT.equals(header)) {
                String headerValue = webRequest.getAdditionalHeader(HttpHeader.USER_AGENT);
                if (headerValue == null) {
                    headerValue = browserVersion.getUserAgent();
                }
                list.add(new FixedHeaderSetter(HttpHeader.USER_AGENT, headerValue));
                requestHeaders.remove(HttpHeader.USER_AGENT);
            }
            else if (HttpHeader.ACCEPT.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.ACCEPT);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.ACCEPT, headerValue));
                    requestHeaders.remove(HttpHeader.ACCEPT);
                }
            }
            else if (HttpHeader.ACCEPT_LANGUAGE.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.ACCEPT_LANGUAGE);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.ACCEPT_LANGUAGE, headerValue));
                    requestHeaders.remove(HttpHeader.ACCEPT_LANGUAGE);
                }
            }
            else if (HttpHeader.ACCEPT_ENCODING.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.ACCEPT_ENCODING);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.ACCEPT_ENCODING, headerValue));
                    requestHeaders.remove(HttpHeader.ACCEPT_ENCODING);
                }
            }
            else if (HttpHeader.SEC_FETCH_DEST.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_FETCH_DEST);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.SEC_FETCH_DEST, headerValue));
                    requestHeaders.remove(HttpHeader.SEC_FETCH_DEST);
                }
                else if (isSecureContext) {
                    list.add(new FixedHeaderSetter(HttpHeader.SEC_FETCH_DEST,
                            webRequest.getFetchDestination().getValue()));
                }
            }
            else if (HttpHeader.SEC_FETCH_MODE.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_FETCH_MODE);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.SEC_FETCH_MODE, headerValue));
                    requestHeaders.remove(HttpHeader.SEC_FETCH_MODE);
                }
                else if (isSecureContext) {
                    list.add(new FixedHeaderSetter(HttpHeader.SEC_FETCH_MODE, secFetchMode));
                }
            }
            else if (HttpHeader.SEC_FETCH_SITE.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_FETCH_SITE);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.SEC_FETCH_SITE, headerValue));
                    requestHeaders.remove(HttpHeader.SEC_FETCH_SITE);
                }
                else if (isSecureContext) {
                    list.add(new FixedHeaderSetter(HttpHeader.SEC_FETCH_SITE, computeSecFetchSite(webRequest, url)));
                }
            }
            else if (HttpHeader.SEC_FETCH_USER.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_FETCH_USER);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.SEC_FETCH_USER, headerValue));
                    requestHeaders.remove(HttpHeader.SEC_FETCH_USER);
                }

                // Per spec, sent only for navigations backed by real user activation;
                // real browsers omit it entirely otherwise (never send "?0").
                else if (isSecureContext
                        && WebRequest.FetchMode.NAVIGATE.getValue().equals(secFetchMode)
                        && webRequest.isUserActivation()) {
                    list.add(new FixedHeaderSetter(HttpHeader.SEC_FETCH_USER, "?1"));
                }
            }
            else if (HttpHeader.SEC_CH_UA.equals(header)) {
                // Client Hints require a secure context, same as Sec-Fetch-*
                // (https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Sec-CH-UA)
                if (isSecureContext) {
                    String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_CH_UA);
                    if (headerValue != null) {
                        list.add(new FixedHeaderSetter(HttpHeader.SEC_CH_UA, headerValue));
                        requestHeaders.remove(HttpHeader.SEC_CH_UA);
                    }
                    else {
                        if (browserVersion.hasFeature(HTTP_HEADER_CH_UA)) {
                            headerValue = browserVersion.getSecClientHintUserAgentHeader();
                            list.add(new FixedHeaderSetter(HttpHeader.SEC_CH_UA, headerValue));
                        }
                    }
                }
            }
            else if (HttpHeader.SEC_CH_UA_MOBILE.equals(header)) {
                if (isSecureContext) {
                    final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_CH_UA_MOBILE);
                    if (headerValue != null) {
                        list.add(new FixedHeaderSetter(HttpHeader.SEC_CH_UA_MOBILE, headerValue));
                        requestHeaders.remove(HttpHeader.SEC_CH_UA_MOBILE);
                    }
                    else {
                        if (browserVersion.hasFeature(HTTP_HEADER_CH_UA)) {
                            list.add(new FixedHeaderSetter(HttpHeader.SEC_CH_UA_MOBILE, "?0"));
                        }
                    }
                }
            }
            else if (HttpHeader.SEC_CH_UA_PLATFORM.equals(header)) {
                if (isSecureContext) {
                    String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_CH_UA_PLATFORM);
                    if (headerValue != null) {
                        list.add(new FixedHeaderSetter(HttpHeader.SEC_CH_UA_PLATFORM, headerValue));
                        requestHeaders.remove(HttpHeader.SEC_CH_UA_PLATFORM);
                    }
                    else {
                        if (browserVersion.hasFeature(HTTP_HEADER_CH_UA)) {
                            headerValue = browserVersion.getSecClientHintUserAgentPlatformHeader();
                            list.add(new FixedHeaderSetter(HttpHeader.SEC_CH_UA_PLATFORM, headerValue));
                        }
                    }
                }
            }
            else if (HttpHeader.PRIORITY.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.PRIORITY);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.PRIORITY, headerValue));
                    requestHeaders.remove(HttpHeader.PRIORITY);
                }
                else {
                    if (browserVersion.hasFeature(HTTP_HEADER_PRIORITY)) {
                        list.add(new FixedHeaderSetter(HttpHeader.PRIORITY, "u=0, i"));
                    }
                }
            }
            else if (HttpHeader.UPGRADE_INSECURE_REQUESTS.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.UPGRADE_INSECURE_REQUESTS);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.UPGRADE_INSECURE_REQUESTS, headerValue));
                    requestHeaders.remove(HttpHeader.UPGRADE_INSECURE_REQUESTS);
                }

                // Real browsers only send this for navigations (top-level, iframe, frame),
                // never for subresource fetches (image/script/style/xhr/...).
                else if (WebRequest.FetchMode.NAVIGATE.getValue().equals(secFetchMode)
                            && HttpMethod.OPTIONS != webRequest.getHttpMethod()) {
                    list.add(new FixedHeaderSetter(HttpHeader.UPGRADE_INSECURE_REQUESTS, "1"));
                }
            }
            else if (HttpHeader.REFERER.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.REFERER);
                if (headerValue != null) {
                    list.add(new FixedHeaderSetter(HttpHeader.REFERER, headerValue));
                    requestHeaders.remove(HttpHeader.REFERER);
                }
            }
            else if (HttpHeader.CONNECTION.equals(header)) {
                list.add(new ConnectionHeaderSetter());
            }
            else if (HttpHeader.COOKIE.equals(header)) {
                if (!webRequest.hasHint(HttpHint.BlockCookies)) {
                    // top-level navigations: the initiator decides (Lax);
                    // other requests: the site for cookies of the initiating document
                    // (the top-level document if all ancestors are same-site)
                    URL siteForCookies = webRequest.getRequestingUrl();
                    if (webRequest.getFetchDestination() != WebRequest.FetchDestination.DOCUMENT
                            && webRequest.getSiteForCookies() != null) {
                        siteForCookies = webRequest.getSiteForCookies();
                    }
                    if (siteForCookies != null && !HttpClientConverter.isSameSite(siteForCookies, url)) {
                        list.add(new CookieHeaderSetter(webRequest, true));
                    }
                    else {
                        list.add(new CookieHeaderSetter(webRequest, false));
                    }
                }
            }
            else if (HttpHeader.DNT.equals(header) && webClient_.getOptions().isDoNotTrackEnabled()) {
                list.add(new FixedHeaderSetter(HttpHeader.DNT, "1"));
            }
        }

        // not all browser versions have DNT by default as part of getHeaderNamesOrdered()
        // so we add it again, in case
        if (webClient_.getOptions().isDoNotTrackEnabled()) {
            list.add(new FixedHeaderSetter(HttpHeader.DNT, "1"));
        }

        synchronized (requestHeaders) {
            list.add(new MultiHeaderSetter(new HashMap<>(requestHeaders)));
        }
        return list;
    }

    /**
     * Sets a header of the request; this is done in the order of the browser.
     */
    @FunctionalInterface
    private interface HeaderSetter {
        /**
         * Sets the header(s).
         * @param request the request
         * @param context the context
         * @param state the state of the request
         * @param http2 true if the request is sent using HTTP/2
         * @throws IOException in case of error
         */
        void apply(HttpRequest request, HttpClientContext context, RequestState state, boolean http2)
                throws IOException;
    }

    /** Sets a header with a fixed value. */
    private static final class FixedHeaderSetter implements HeaderSetter {
        private final String name_;
        private final String value_;

        FixedHeaderSetter(final String name, final String value) {
            name_ = name;
            value_ = value;
        }

        @Override
        public void apply(final HttpRequest request, final HttpClientContext context, final RequestState state,
                final boolean http2) {
            request.setHeader(name_, value_);
        }
    }

    /** Sets the 'Host' header; HTTP/2 uses the ':authority' pseudo header instead. */
    private static final class HostHeaderSetter implements HeaderSetter {
        private final String value_;

        HostHeaderSetter(final String value) {
            value_ = value;
        }

        @Override
        public void apply(final HttpRequest request, final HttpClientContext context, final RequestState state,
                final boolean http2) {
            if (!http2) {
                request.setHeader(HttpHeader.HOST, value_);
            }
        }
    }

    /** Sets all the remaining (additional) headers. */
    private static final class MultiHeaderSetter implements HeaderSetter {
        private final Map<String, String> map_;

        MultiHeaderSetter(final Map<String, String> map) {
            map_ = map;
        }

        @Override
        public void apply(final HttpRequest request, final HttpClientContext context, final RequestState state,
                final boolean http2) {
            for (final Map.Entry<String, String> entry : map_.entrySet()) {
                request.setHeader(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * Sets the 'Connection' (or 'Proxy-Connection') header; HTTP/2 does not support
     * connection specific headers.
     */
    private static final class ConnectionHeaderSetter implements HeaderSetter {
        static final String PROXY_CONN_DIRECTIVE = "Proxy-Connection";
        private static final String CONN_DIRECTIVE = "Connection";
        private static final String CONN_KEEP_ALIVE = "keep-alive";

        @Override
        public void apply(final HttpRequest request, final HttpClientContext context, final RequestState state,
                final boolean http2) {
            if (http2) {
                return;
            }

            final org.apache.hc.client5.http.RouteInfo route = context.getHttpRoute();
            if (route == null) {
                return;
            }

            if ((route.getHopCount() == 1 || route.isTunnelled())
                    && !request.containsHeader(CONN_DIRECTIVE)) {
                request.addHeader(CONN_DIRECTIVE, CONN_KEEP_ALIVE);
            }
            if (route.getHopCount() == 2
                    && !route.isTunnelled()
                    && !request.containsHeader(PROXY_CONN_DIRECTIVE)) {
                request.addHeader(PROXY_CONN_DIRECTIVE, CONN_KEEP_ALIVE);
            }
        }
    }

    /**
     * Adds the 'Cookie' header; the cookies of a cross-site request are filtered based on
     * their SameSite attribute (see {@link HtmlUnitSameSiteCookieStore}).
     */
    private static final class CookieHeaderSetter implements HeaderSetter {
        private final boolean crossSite_;
        private final boolean topLevelNavigation_;
        private final boolean safeMethod_;

        CookieHeaderSetter(final WebRequest webRequest, final boolean crossSite) {
            crossSite_ = crossSite;
            topLevelNavigation_ = webRequest.getFetchDestination() == WebRequest.FetchDestination.DOCUMENT;

            final HttpMethod method = webRequest.getHttpMethod();
            safeMethod_ = method == HttpMethod.GET
                    || method == HttpMethod.HEAD
                    || method == HttpMethod.OPTIONS
                    || method == HttpMethod.TRACE;
        }

        @Override
        public void apply(final HttpRequest request, final HttpClientContext context, final RequestState state,
                final boolean http2) {
            CookieStore cookieStore = state.cookieStore_;
            if (crossSite_) {
                cookieStore = new HtmlUnitSameSiteCookieStore(cookieStore, topLevelNavigation_, safeMethod_);
            }

            final CookieSpec cookieSpec = state.cookieSpec_;
            final CookieOrigin cookieOrigin = state.cookieOrigin_;

            // Find cookies matching the given origin
            final List<Cookie> matchedCookies = new ArrayList<>();
            final Instant now = Instant.now();
            boolean expired = false;
            for (final Cookie cookie : cookieStore.getCookies()) {
                if (cookie.isExpired(now)) {
                    expired = true;
                }
                else if (cookieSpec.match(cookie, cookieOrigin)) {
                    matchedCookies.add(cookie);
                }
            }
            // Per RFC 6265, 5.3
            // The user agent must evict all expired cookies if, at any time, an expired cookie
            // exists in the cookie store
            if (expired) {
                cookieStore.clearExpired(now);
            }

            // Generate Cookie request headers
            if (!matchedCookies.isEmpty()) {
                for (final Header header : cookieSpec.formatCookies(matchedCookies)) {
                    request.addHeader(header);
                }
            }
        }
    }

    /**
     * Closes the clients of a garbage collected connection. Every client has an I/O thread; without
     * this the thread and the open connections would stay forever if the {@link WebClient} is not closed.
     * The clients (and therefore everything passed to the builder) must not have a reference to the {@link WebClient}.
     *
     * @param httpClients the clients
     */
    private record CloseClientsAction(Map<ClientKey, CloseableHttpAsyncClient> httpClients) implements Runnable {
        @Override
        public void run() {
            httpClients.values().forEach(client -> client.close(CloseMode.IMMEDIATE));
            httpClients.clear();
        }
    }

    /**
     * The key of a client.
     *
     * @param socksProxyHost the host of the SOCKS proxy or {@code null}
     * @param socksProxyPort the port of the SOCKS proxy
     * @param socksUser the user name for the SOCKS proxy or {@code null}
     * @param socksPassword the password for the SOCKS proxy or {@code null}
     * @param http1 whether only HTTP/1.1 is used
     */
    private record ClientKey(String socksProxyHost, int socksProxyPort, String socksUser, String socksPassword,
                                boolean http1) {
        // nothing to do
    }

    /**
     * The server supports HTTP/2, but HTTP/1.1 is required for the request.
     */
    private static final class Http11RequiredException extends IOException {
        Http11RequiredException(final String message, final Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * NTLM authenticates the connection and not the request, this is not possible with HTTP/2. Like in Chrome
     * the authentication is done using HTTP/1.1.
     */
    private static final class NtlmRequiresHttp11Interceptor implements HttpResponseInterceptor {
        @Override
        @SuppressWarnings("deprecation") // NTLM is deprecated by HttpClient 5
        public void process(final HttpResponse response, final EntityDetails entity, final HttpContext context)
                throws HttpException, IOException {
            final HttpClientContext clientContext = HttpClientContext.cast(context);
            if (response.getCode() != HttpStatus.SC_UNAUTHORIZED || !isHttp2(clientContext)
                    || clientContext.getHttpRoute() == null) {
                return;
            }

            for (final Header header : response.getHeaders("WWW-Authenticate")) {
                // maybe followed by a token or other challenges
                if (NTLM_CHALLENGE_PATTERN.matcher(header.getValue()).find()) {
                    final AuthScope authScope = new AuthScope(
                            clientContext.getHttpRoute().getTargetHost(), null, StandardAuthScheme.NTLM);
                    if (clientContext.getCredentialsProvider().getCredentials(authScope, clientContext)
                                instanceof org.apache.hc.client5.http.auth.NTCredentials) {
                        throw new Http11RequiredException("NTLM authentication", null);
                    }
                    return;
                }
            }
        }
    }

    /**
     * The state of a request, stored in the context.
     */
    private final class RequestState {
        private final List<HeaderSetter> headerSetters_;
        private final boolean blockCookies_;
        private final CookieStore cookieStore_;
        private final CookieSpec cookieSpec_;
        private final CookieOrigin cookieOrigin_;
        private final boolean secureCookieOrigin_;
        private final InactivityTimeout inactivityTimeout_;
        private final ResponseConsumer consumer_;

        /** Whether the 'Connection' header is one of the additional headers. */
        private boolean connectionHeader_;
        /** The headers added to the request before our interceptor; they are moved to the end. */
        private Header[] earlyHeaders_;
        private Header contentTypePlaceholder_;

        RequestState(final WebRequest webRequest, final List<HeaderSetter> headerSetters,
                final CookieOrigin cookieOrigin, final InactivityTimeout inactivityTimeout,
                final ResponseConsumer consumer) {
            headerSetters_ = headerSetters;
            inactivityTimeout_ = inactivityTimeout;
            consumer_ = consumer;
            blockCookies_ = webRequest.hasHint(HttpHint.BlockCookies);
            cookieStore_ = new HtmlUnitCookieStore(webClient_.getCookieManager());
            cookieSpec_ = htmlUnitCookieSpecProvider_.create(null);
            cookieOrigin_ = cookieOrigin;
            secureCookieOrigin_ = HttpClientConverter.isSecureCookieOrigin(
                    HttpClientConverter.buildCookieOrigin(webRequest.getUrl()));
        }
    }

    private static boolean isHttp2(final HttpClientContext context) {
        final ProtocolVersion version = context.getProtocolVersion();
        return version != null && version.getMajor() >= 2;
    }

    /**
     * Sets the headers of the request in the order of the browser.
     */
    private static final class RequestHeadersInterceptor implements HttpRequestInterceptor {
        @Override
        public void process(final HttpRequest request, final EntityDetails entity, final HttpContext context)
                throws HttpException, IOException {
            if (!(context.getAttribute(REQUEST_STATE) instanceof RequestState state)) {
                return;
            }
            encodeProxyRequestUri(request);

            final HttpClientContext clientContext = HttpClientContext.cast(context);
            final boolean http2 = isHttp2(clientContext);

            // the headers already added (e.g. the authorization) are moved to the end like in HttpClient 4
            state.earlyHeaders_ = request.getHeaders();
            request.setHeaders();

            for (final HeaderSetter headerSetter : state.headerSetters_) {
                headerSetter.apply(request, clientContext, state, http2);
            }
            state.connectionHeader_ = request.containsHeader(HttpHeader.CONNECTION);

            // HttpCore requires a Content-Type header for an OPTIONS request with content (RFC 9110)
            // but the browsers send no Content-Type if the content has no type;
            // the placeholder is replaced by the RequestHeadersLastInterceptor
            if (entity != null && Method.OPTIONS.isSame(request.getMethod())
                    && !request.containsHeader(HttpHeader.CONTENT_TYPE)) {
                state.contentTypePlaceholder_ = new BasicHeader(HttpHeader.CONTENT_TYPE, "placeholder");
                request.addHeader(state.contentTypePlaceholder_);
            }
        }

        /**
         * The request line of a plain request to a proxy contains the complete url. HttpCore 5.5.1 decodes
         * the name of an internationalized host (punycode) and uses the decoded one for this url.
         *
         * @param request the request, this is already the copy made for the proxy
         */
        private static void encodeProxyRequestUri(final HttpRequest request) {
            if (request instanceof BasicHttpRequest basicRequest
                    && !request.getRequestUri().startsWith("/")
                    && !TextUtils.isAllASCII(request.getRequestUri())) {
                // toString() encodes the name of the host
                basicRequest.setPath(request.getScheme() + "://" + request.getAuthority() + request.getPath());
                basicRequest.setAbsoluteRequestUri(false);
            }
        }
    }

    /**
     * Adds the default headers after all other headers.
     */
    private static final class RequestHeadersLastInterceptor implements HttpRequestInterceptor {
        private static final String[] HTTP2_FORBIDDEN_HEADERS =
            {"Connection", "Keep-Alive", "Proxy-Connection", "Transfer-Encoding", "Upgrade"};

        @Override
        public void process(final HttpRequest request, final EntityDetails entity, final HttpContext context)
                throws HttpException, IOException {
            if (!(context.getAttribute(REQUEST_STATE) instanceof RequestState state)) {
                return;
            }

            final Header contentTypePlaceholder = state.contentTypePlaceholder_;
            if (contentTypePlaceholder != null) {
                state.contentTypePlaceholder_ = null;
                request.removeHeader(contentTypePlaceholder);
                if (entity != null && entity.getContentType() != null) {
                    request.addHeader(HttpHeader.CONTENT_TYPE, entity.getContentType());
                }
            }

            final boolean http2 = isHttp2(HttpClientContext.cast(context));
            if (http2) {
                // the request is sent now
                state.inactivityTimeout_.start();

                // HTTP/2 does not support connection specific headers (RFC 9113 8.2.2),
                // e.g. set as additional headers
                for (final String name : HTTP2_FORBIDDEN_HEADERS) {
                    request.removeHeaders(name);
                }
                final Header te = request.getFirstHeader("TE");
                if (te != null && !"trailers".equalsIgnoreCase(te.getValue())) {
                    request.removeHeaders("TE");
                }
            }

            // like the browsers, a HTTP/2 request has a content-length header (HTTP/1.1 order)
            if (http2 && entity != null && entity.getContentLength() >= 0
                    && !request.containsHeader(HttpHeader.CONTENT_LENGTH)) {
                // the content type of the entity is the last header
                final Header[] headers = request.getHeaders();
                final Header last = headers.length == 0 ? null : headers[headers.length - 1];
                if (last != null && HttpHeader.CONTENT_TYPE.equalsIgnoreCase(last.getName())) {
                    request.removeHeader(last);
                    request.addHeader(HttpHeader.CONTENT_LENGTH, Long.toString(entity.getContentLength()));
                    request.addHeader(last);
                }
                else {
                    request.addHeader(HttpHeader.CONTENT_LENGTH, Long.toString(entity.getContentLength()));
                }
            }

            if (!request.containsHeader(HttpHeader.ACCEPT_ENCODING)) {
                request.addHeader(HttpHeader.ACCEPT_ENCODING, "gzip,deflate");
            }

            // like the browsers, only 'Proxy-Connection' if the request is sent to a proxy
            if (!state.connectionHeader_ && request.containsHeader(ConnectionHeaderSetter.PROXY_CONN_DIRECTIVE)) {
                request.removeHeaders(HttpHeader.CONNECTION);
            }

            final Header[] earlyHeaders = state.earlyHeaders_;
            if (earlyHeaders != null) {
                for (final Header header : earlyHeaders) {
                    if (!request.containsHeader(header.getName())) {
                        request.addHeader(header);
                    }
                }
                state.earlyHeaders_ = null;
            }
        }
    }

    /**
     * Processes the 'Set-Cookie' headers of the response; the cookies of a response from an insecure
     * origin that would overwrite or shadow a secure cookie are ignored
     * (see {@link HtmlUnitInsecureOriginCookieStore}).
     */
    private static final class ResponseCookiesInterceptor implements HttpResponseInterceptor {
        @Override
        @SuppressWarnings("PMD.UseCorrectExceptionLogging") // like HttpClient 4, only the message is logged
        public void process(final HttpResponse response, final EntityDetails entity, final HttpContext context)
                throws HttpException, IOException {
            if (!(context.getAttribute(REQUEST_STATE) instanceof RequestState state) || state.blockCookies_) {
                return;
            }

            CookieStore cookieStore = state.cookieStore_;
            if (!state.secureCookieOrigin_) {
                cookieStore = new HtmlUnitInsecureOriginCookieStore(cookieStore);
            }

            final CookieSpec cookieSpec = state.cookieSpec_;
            final CookieOrigin cookieOrigin = state.cookieOrigin_;
            for (final Header header : response.getHeaders("Set-Cookie")) {
                try {
                    final List<Cookie> cookies = cookieSpec.parse(header, cookieOrigin);
                    for (final Cookie cookie : cookies) {
                        try {
                            cookieSpec.validate(cookie, cookieOrigin);
                            cookieStore.addCookie(cookie);
                        }
                        catch (final MalformedCookieException e) {
                            if (LOG.isWarnEnabled()) {
                                LOG.warn("Cookie rejected [" + cookie.getName() + "=" + cookie.getValue()
                                        + "] " + e.getMessage());
                            }
                        }
                    }
                }
                catch (final MalformedCookieException e) {
                    if (LOG.isWarnEnabled()) {
                        LOG.warn("Invalid cookie header: \"" + header + "\". " + e.getMessage());
                    }
                }
            }
        }
    }

    /**
     * The route planner; uses the proxy of the request and the local address of the options.
     */
    private static final class HtmlUnitRoutePlanner extends DefaultRoutePlanner {
        /** The context attribute holding the proxy. */
        static final String PROXY = "htmlunit.proxy";
        /** The context attribute holding the local address. */
        static final String LOCAL_ADDRESS = "htmlunit.localAddress";

        HtmlUnitRoutePlanner() {
            super(null);
        }

        @Override
        protected HttpHost determineProxy(final HttpHost target, final HttpContext context) throws HttpException {
            if (context.getAttribute(PROXY) instanceof HttpHost proxy) {
                return proxy;
            }
            return null;
        }

        @Override
        protected InetAddress determineLocalAddress(final HttpHost firstHop, final HttpContext context)
                throws HttpException {
            return (InetAddress) context.getAttribute(LOCAL_ADDRESS);
        }
    }

    /**
     * View of the shared {@link AuthCache} used for the preemptive authentication. Like HttpClient 4,
     * the cached basic scheme uses the current credentials of the credentials provider (e.g. the
     * credentials from the url) and no preemptive authentication is done if there are no credentials.
     * Without this, HttpClient 5 uses the credentials of the request the scheme was cached for.
     */
    private static final class CredentialsAwareAuthCache implements AuthCache {
        private final AuthCache cache_;
        private final CredentialsProvider credentialsProvider_;

        CredentialsAwareAuthCache(final AuthCache cache, final CredentialsProvider credentialsProvider) {
            cache_ = cache;
            credentialsProvider_ = credentialsProvider;
        }

        @Override
        public void put(final HttpHost host, final AuthScheme authScheme) {
            cache_.put(host, authScheme);
        }

        @Override
        public void put(final HttpHost host, final String pathPrefix, final AuthScheme authScheme) {
            cache_.put(host, pathPrefix, authScheme);
        }

        @Override
        public AuthScheme get(final HttpHost host) {
            return withCurrentCredentials(host, cache_.get(host));
        }

        @Override
        public AuthScheme get(final HttpHost host, final String pathPrefix) {
            return withCurrentCredentials(host, cache_.get(host, pathPrefix));
        }

        @Override
        public void remove(final HttpHost host) {
            cache_.remove(host);
        }

        @Override
        public void remove(final HttpHost host, final String pathPrefix) {
            cache_.remove(host, pathPrefix);
        }

        @Override
        public void clear() {
            cache_.clear();
        }

        private AuthScheme withCurrentCredentials(final HttpHost host, final AuthScheme authScheme) {
            // the cache returns a new instance for every call
            if (authScheme instanceof BasicScheme basicScheme) {
                final Credentials credentials = credentialsProvider_.getCredentials(
                        new AuthScope(host, basicScheme.getRealm(), basicScheme.getName()), null);
                if (!(credentials instanceof UsernamePasswordCredentials)) {
                    return null;
                }
                basicScheme.initPreemptive(credentials);
            }
            return authScheme;
        }
    }

    /**
     * Retries idempotent requests in case of an I/O error (like HttpClient 4 did); responses
     * are never retried.
     */
    private static final class HtmlUnitRetryStrategy extends DefaultRequestRetryStrategy {
        HtmlUnitRetryStrategy() {
            // like HttpClient 4 (DefaultHttpRequestRetryHandler): 3 retries without a delay
            super(3, TimeValue.ZERO_MILLISECONDS);
        }

        @Override
        public Optional<TimeValue> retryRequest(final HttpRequest request, final IOException exception,
                final int execCount, final HttpContext context) {
            if (context != null && context.getAttribute(REQUEST_STATE) instanceof RequestState state) {
                // no retry if the response is already (partly) received; the response stored in the context can't
                // be used for this check, this might be the one asking for the authentication
                if (state.consumer_.isResponseStarted()) {
                    return Optional.empty();
                }
                // the retry has to connect again
                state.inactivityTimeout_.stop();
            }
            if (isNotProcessed(exception)) {
                // safe for every method
                final boolean cancelled = request instanceof CancellableDependency dependency
                                            && dependency.isCancelled();
                return cancelled || !isRetriable(execCount)
                        ? Optional.empty() : Optional.of(TimeValue.ZERO_MILLISECONDS);
            }
            return super.retryRequest(request, exception, execCount, context);
        }

        @Override
        public Optional<TimeValue> retryRequest(final HttpRequest request, final HttpResponse response,
                final int execCount, final HttpContext context) {
            return Optional.empty();
        }

        /**
         * Returns whether the server has not processed the request for sure.
         */
        private static boolean isNotProcessed(final IOException exception) {
            return exception instanceof RequestNotExecutedException
                    || exception instanceof H2StreamResetException reset
                        && reset.getCode() == H2Error.REFUSED_STREAM.getCode();
        }

        @Override
        protected boolean isRetriable(final Exception exception) {
            // the same as HttpClient 4; in contrast to the default of HttpClient 5 a closed connection
            // (e.g. a reused connection closed by the server) is retried
            // like the browsers, there is no retry for the errors of HTTP/2
            return !(exception instanceof InterruptedIOException
                        || exception instanceof Http11RequiredException
                        || exception instanceof H2StreamResetException
                        || exception instanceof H2ConnectionException
                        || exception instanceof UnknownHostException
                        || exception instanceof ConnectException
                        || exception instanceof NoRouteToHostException
                        || exception instanceof SSLException);
        }
    }

    /**
     * The response timeout for HTTP/2. HttpClient uses the socket timeout for HTTP/1.1 but only a timeout
     * for the stream for HTTP/2. HttpCore (5.5.1) checks the latter only if some data is sent or received;
     * a server not answering at all is never detected.
     * <p>
     * Like the socket timeout, this is the max time without any activity. It is started when the
     * request is sent, the time to connect is limited by the connect timeout.
     * </p>
     * <p>
     * It is also used for connecting to a SOCKS proxy (see {@link SocksConnectionManagerBuilder}).
     * </p>
     */
    private static final class InactivityTimeout {
        private final int millis_;
        /** The time of the last activity ({@link System#nanoTime()}); null if not started. */
        private volatile Long lastActivity_;

        /**
         * Creates an instance (not started).
         * @param millis the timeout in milliseconds, 0 for no timeout
         */
        InactivityTimeout(final int millis) {
            millis_ = millis;
        }

        void start() {
            lastActivity_ = System.nanoTime();
        }

        void restart() {
            if (lastActivity_ != null) {
                start();
            }
        }

        void stop() {
            lastActivity_ = null;
        }

        /**
         * Waits for the latch.
         * @param latch the latch
         * @throws SocketTimeoutException in case of a timeout
         * @throws InterruptedException if interrupted
         */
        void await(final CountDownLatch latch) throws SocketTimeoutException, InterruptedException {
            if (millis_ <= 0) {
                latch.await();
                return;
            }

            final long timeout = TimeUnit.MILLISECONDS.toNanos(millis_);
            long remaining = timeout;
            while (!latch.await(remaining, TimeUnit.NANOSECONDS)) {
                final Long lastActivity = lastActivity_;
                // not started -> check again later
                remaining = lastActivity == null ? timeout : timeout - (System.nanoTime() - lastActivity);
                if (remaining <= 0) {
                    throw createException();
                }
            }
        }

        /**
         * Returns the timeout for reading the content.
         * @return the timeout or null if there is no timeout or this is not started
         */
        Timeout getReadTimeout() {
            return millis_ <= 0 || lastActivity_ == null ? null : Timeout.ofMilliseconds(millis_);
        }

        /**
         * Creates the exception for a timeout.
         * @return the same exception HttpClient uses for HTTP/1.1
         */
        SocketTimeoutException createException() {
            return new SocketTimeoutException(Timeout.ofMilliseconds(millis_).toString());
        }
    }

    /**
     * Supports https pages using a https proxy.
     */
    private static final class ConnectionManagerBuilder extends PoolingAsyncClientConnectionManagerBuilder {

        ConnectionManagerBuilder() {
            super();
        }

        @Override
        protected AsyncClientConnectionOperator createConnectionOperator(final TlsStrategy tlsStrategy,
                final SchemePortResolver schemePortResolver, final DnsResolver dnsResolver,
                final boolean happyEyeballsEnabled, final TimeValue connectionAttemptDelay) {
            return new HtmlUnitConnectionOperator(tlsStrategy, schemePortResolver, dnsResolver,
                    happyEyeballsEnabled, connectionAttemptDelay);
        }
    }

    /**
     * Applies the timeout of the request to the connect using a SOCKS proxy. The connect timeout of HttpCore (5.5.1)
     * ends with the connection to the proxy; the time for the communication with the proxy is only limited by
     * {@link IOReactorConfig#getSoTimeout()}, but this one is the same for all the requests of a client.
     */
    private static final class SocksConnectionManagerBuilder extends PoolingAsyncClientConnectionManagerBuilder {

        SocksConnectionManagerBuilder() {
            super();
        }

        @Override
        protected AsyncClientConnectionOperator createConnectionOperator(final TlsStrategy tlsStrategy,
                final SchemePortResolver schemePortResolver, final DnsResolver dnsResolver,
                final boolean happyEyeballsEnabled, final TimeValue connectionAttemptDelay) {
            return new HtmlUnitConnectionOperator(tlsStrategy, schemePortResolver, dnsResolver,
                    happyEyeballsEnabled, connectionAttemptDelay) {

                @Override
                protected void onBeforeSocketConnect(final HttpContext httpContext, final HttpHost endpointHost) {
                    if (httpContext.getAttribute(REQUEST_STATE) instanceof RequestState state) {
                        state.inactivityTimeout_.start();
                    }
                }

                @Override
                protected void onAfterSocketConnect(final HttpContext httpContext, final HttpHost endpointHost) {
                    if (httpContext.getAttribute(REQUEST_STATE) instanceof RequestState state) {
                        // the TLS handshake has its own timeout
                        state.inactivityTimeout_.stop();
                    }
                }
            };
        }
    }

    /**
     * Consumes the response; the head of the response is available as soon as it is received,
     * the content is streamed to the reading thread.
     */
    private static final class ResponseConsumer implements AsyncResponseConsumer<Void> {
        private final CountDownLatch headLatch_ = new CountDownLatch(1);
        private final CountDownLatch releaseLatch_ = new CountDownLatch(1);
        private volatile HttpResponse response_;
        private volatile EntityDetails entityDetails_;
        private volatile SharedInputBuffer buffer_;
        private volatile FutureCallback<Void> resultCallback_;
        private volatile Exception failure_;
        private volatile boolean bodyConsumed_;
        private volatile boolean completed_;
        private final InactivityTimeout inactivityTimeout_;

        ResponseConsumer(final InactivityTimeout inactivityTimeout) {
            inactivityTimeout_ = inactivityTimeout;
        }

        @Override
        public void consumeResponse(final HttpResponse response, final EntityDetails entityDetails,
                final HttpContext context, final FutureCallback<Void> resultCallback) {
            HtmlUnitHeaderCharset.restoreHeaders(response);
            resultCallback_ = resultCallback;
            entityDetails_ = entityDetails;
            final ProtocolVersion version = context.getProtocolVersion();
            if (version != null && response.getVersion() == null) {
                response.setVersion(version);
            }
            if (entityDetails != null) {
                buffer_ = new SharedInputBuffer(INITIAL_BUFFER_SIZE);
            }
            else {
                bodyConsumed_ = true;
                completed_ = true;
                resultCallback.completed(null);
            }
            response_ = response;
            headLatch_.countDown();
        }

        @Override
        public void informationResponse(final HttpResponse response, final HttpContext context) {
            // ignore 1xx responses
            inactivityTimeout_.restart();
        }

        @Override
        public void updateCapacity(final CapacityChannel capacityChannel) throws IOException {
            final SharedInputBuffer buffer = buffer_;
            if (buffer != null) {
                buffer.updateCapacity(capacityChannel);
            }
        }

        @Override
        public void consume(final ByteBuffer src) throws IOException {
            final SharedInputBuffer buffer = buffer_;
            if (buffer != null) {
                buffer.fill(src);
            }
        }

        @Override
        public void streamEnd(final List<? extends Header> trailers) {
            final SharedInputBuffer buffer = buffer_;
            if (buffer != null) {
                buffer.markEndStream();
            }
            completed_ = true;
            final FutureCallback<Void> resultCallback = resultCallback_;
            if (resultCallback != null) {
                resultCallback.completed(null);
            }
        }

        @Override
        public void failed(final Exception cause) {
            // the response is complete; HttpClient cancels the exchange (InterruptedIOException)
            // if the future is already completed when the exchange is started (race condition
            // for fast responses)
            if (completed_) {
                return;
            }
            if (failure_ == null) {
                failure_ = cause;
            }
            // the content received so far is still readable; the reader gets the failure
            // at the end of the content
            final SharedInputBuffer buffer = buffer_;
            if (buffer != null) {
                buffer.markEndStream();
            }
            headLatch_.countDown();
        }

        @Override
        public void releaseResources() {
            headLatch_.countDown();
            releaseLatch_.countDown();
        }

        /**
         * Waits (at most one second) for the end of the exchange. HttpClient releases the
         * connection (to the pool) before the resources of the consumer are released; the
         * completion of the future is signaled before.
         */
        void awaitRelease() {
            try {
                releaseLatch_.await(1, TimeUnit.SECONDS);
            }
            catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        boolean isResponseStarted() {
            return resultCallback_ != null;
        }

        boolean isBodyConsumed() {
            return bodyConsumed_;
        }

        /**
         * Waits for the head of the response.
         * @return the response; the entity streams the content
         * @throws IOException in case of failure
         * @throws InterruptedException if interrupted
         */
        ClassicHttpResponse awaitResponse() throws IOException, InterruptedException {
            inactivityTimeout_.await(headLatch_);

            final HttpResponse response = response_;
            if (response == null) {
                throw toIOException(failure_, true);
            }

            // HTTP/2 has no reason phrase (HttpCore uses the english default in this case)
            final ProtocolVersion version = response.getVersion();
            final String reasonPhrase = version != null && version.getMajor() >= 2 ? "" : response.getReasonPhrase();
            final BasicClassicHttpResponse classicResponse =
                    new BasicClassicHttpResponse(response.getCode(), reasonPhrase);
            classicResponse.setVersion(response.getVersion());
            classicResponse.setHeaders(response.getHeaders());

            final EntityDetails entityDetails = entityDetails_;
            if (entityDetails != null && response.getCode() != HttpStatus.SC_RESET_CONTENT) {
                final String contentType = entityDetails.getContentType();
                // the lenient parser does not throw
                final ContentType ct = contentType == null ? null : ContentType.parseLenient(contentType);
                classicResponse.setEntity(new BasicHttpEntity(new ContentStream(), entityDetails.getContentLength(),
                        ct, entityDetails.getContentEncoding(), entityDetails.isChunked()));
            }
            return classicResponse;
        }

        /**
         * Converts the failure into an IOException.
         */
        static IOException toIOException(final Exception failure, final boolean beforeResponse) {
            if (failure == null) {
                return new IOException("No response");
            }
            if (failure instanceof ConnectionClosedException && beforeResponse) {
                final NoHttpResponseException e = new NoHttpResponseException(failure.getMessage());
                e.initCause(failure);
                return e;
            }
            if (failure instanceof H2StreamTimeoutException) {
                final SocketTimeoutException e = new SocketTimeoutException(failure.getMessage());
                e.initCause(failure);
                return e;
            }
            if (failure instanceof IOException ioe) {
                return ioe;
            }
            if (failure instanceof HttpException) {
                return new ClientProtocolException(failure.getMessage(), failure);
            }
            if (failure instanceof CancellationException) {
                final InterruptedIOException e = new InterruptedIOException(failure.getMessage());
                e.initCause(failure);
                return e;
            }
            return new IOException(failure.getMessage(), failure);
        }

        /** The content of the response. */
        private final class ContentStream extends InputStream {
            @Override
            public int read() throws IOException {
                final byte[] b = new byte[1];
                final int read = read(b, 0, 1);
                return read == -1 ? -1 : b[0] & 0xff;
            }

            @Override
            @SuppressWarnings("PMD.PreserveStackTrace") // the failure of the exchange is the cause
            public int read(final byte[] b, final int off, final int len) throws IOException {
                if (len == 0) {
                    return 0;
                }
                final int read;
                try {
                    read = buffer_.read(b, off, len, inactivityTimeout_.getReadTimeout());
                }
                catch (final InterruptedIOException e) {
                    if (failure_ != null) {
                        throw toIOException(failure_, false);
                    }
                    if (!Thread.currentThread().isInterrupted()) {
                        // the buffer is never aborted, this is the timeout
                        throw inactivityTimeout_.createException();
                    }
                    throw e;
                }
                if (read == -1) {
                    if (failure_ != null) {
                        throw toIOException(failure_, false);
                    }
                    bodyConsumed_ = true;
                }
                return read;
            }

            @Override
            public int available() {
                return buffer_.length();
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void close() {
        closeHttpClients();
        synchronized (clientLock_) {
            httpClientBuilder_ = null;
        }
        sharedAuthCache_.clear();
    }
}
