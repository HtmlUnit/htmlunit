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

import static org.htmlunit.BrowserVersionFeatures.HTTP_HEADER_CH_UA;
import static org.htmlunit.BrowserVersionFeatures.HTTP_HEADER_PRIORITY;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSocketFactory;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.ConnectionClosedException;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpException;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.HttpResponse;
import org.apache.http.HttpResponseInterceptor;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.Credentials;
import org.apache.http.client.AuthCache;
import org.apache.http.client.CookieStore;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.methods.HttpTrace;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.client.protocol.RequestAcceptEncoding;
import org.apache.http.client.protocol.RequestAddCookies;
import org.apache.http.client.protocol.RequestAuthCache;
import org.apache.http.client.protocol.RequestDefaultHeaders;
import org.apache.http.client.protocol.RequestExpectContinue;
import org.apache.http.client.protocol.ResponseProcessCookies;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.config.ConnectionConfig;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.config.SocketConfig;
import org.apache.http.conn.DnsResolver;
import org.apache.http.conn.routing.RouteInfo;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.LayeredConnectionSocketFactory;
import org.apache.http.conn.ssl.DefaultHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.util.PublicSuffixMatcher;
import org.apache.http.conn.util.PublicSuffixMatcherLoader;
import org.apache.http.cookie.CookieSpecProvider;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.InputStreamBody;
import org.apache.http.impl.client.BasicAuthCache;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpProcessorBuilder;
import org.apache.http.protocol.RequestContent;
import org.apache.http.protocol.RequestTargetHost;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.TextUtils;
import org.htmlunit.WebRequest.HttpHint;
import org.htmlunit.http.HttpUtils;
import org.htmlunit.httpclient.HtmlUnitCookieSpecProvider;
import org.htmlunit.httpclient.HtmlUnitCookieStore;
import org.htmlunit.httpclient.HtmlUnitHttpRequestExecutor;
import org.htmlunit.httpclient.HtmlUnitInsecureOriginCookieStore;
import org.htmlunit.httpclient.HtmlUnitRedirectStrategie;
import org.htmlunit.httpclient.HtmlUnitSSLConnectionSocketFactory;
import org.htmlunit.httpclient.HtmlUnitSameSiteCookieStore;
import org.htmlunit.httpclient.HttpClientConverter;
import org.htmlunit.httpclient.SocksConnectionSocketFactory;
import org.htmlunit.util.KeyDataPair;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.UrlUtils;

/**
 * Default implementation of {@link WebConnection}, using the HttpClient library to perform HTTP requests.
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

    private static final Log LOG = LogFactory.getLog(HttpWebConnection.class);

    /** The size of the buffer used for reading the content. */
    private static final int DOWNLOAD_BUFFER_SIZE = 8 * 1024;

    /** The max size for the initial buffer (from the content length). */
    private static final int MAX_INITIAL_DOWNLOAD_SIZE = 64 * 1024 * 1024;

    private static final String HACKED_COOKIE_POLICY = "mine";

    // have one per thread because this is (re)configured for every call (see configureHttpProcessorBuilder)
    // do not use a ThreadLocal because this in only accessed form this class, but we still need it synchronized
    private final Map<Thread, HttpClientBuilder> httpClientBuilder_ = new WeakHashMap<>();
    private final WebClient webClient_;

    private String virtualHost_;
    private final HtmlUnitCookieSpecProvider htmlUnitCookieSpecProvider_;
    private final WebClientOptions usedOptions_;
    private PoolingHttpClientConnectionManager connectionManager_;

    /** Authentication cache shared among all threads of a web client. */
    // BasicAuthCache is thread-safe (ConcurrentHashMap based)
    private final AuthCache sharedAuthCache_ = new BasicAuthCache();

    /** Maintains a separate {@link HttpClientContext} object per HttpWebConnection and thread. */
    private final Map<Thread, HttpClientContext> httpClientContextByThread_ = new WeakHashMap<>();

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
     * {@inheritDoc}
     */
    @Override
    public WebResponse getResponse(final WebRequest webRequest) throws IOException {
        final HttpClientBuilder builder = reconfigureHttpClientIfNeeded(getHttpClientBuilder(), webRequest);

        HttpUriRequest httpMethod = null;
        try {
            try {
                httpMethod = makeHttpMethod(webRequest, builder);
            }
            catch (final URISyntaxException e) {
                throw new IOException("Unable to create URI from URL: " + webRequest.getUrl().toExternalForm()
                        + " (reason: " + e.getMessage() + ")", e);
            }

            final URL url = webRequest.getUrl();
            final HttpHost httpHost = new HttpHost(url.getHost(), url.getPort(), url.getProtocol());
            final long startTime = System.currentTimeMillis();

            final HttpContext httpContext = getHttpContext();
            try {
                try (CloseableHttpClient closeableHttpClient = builder.build()) {
                    try (CloseableHttpResponse httpResponse =
                            closeableHttpClient.execute(httpHost, httpMethod, httpContext)) {
                        return downloadResponse(httpMethod, webRequest, httpResponse, startTime);
                    }
                }
            }
            catch (final SSLPeerUnverifiedException ex) {
                // Try to use only SSLv3 instead
                if (webClient_.getOptions().isUseInsecureSSL()) {
                    HtmlUnitSSLConnectionSocketFactory.setUseSSL3Only(httpContext, true);
                    try (CloseableHttpClient closeableHttpClient = builder.build()) {
                        try (CloseableHttpResponse httpResponse =
                                closeableHttpClient.execute(httpHost, httpMethod, httpContext)) {
                            return downloadResponse(httpMethod, webRequest, httpResponse, startTime);
                        }
                    }
                }
                throw ex;
            }
            catch (final Error e) {
                // in case a StackOverflowError occurs while the connection is leased, it won't get released.
                // Calling code may catch the StackOverflowError, but due to the leak, the httpClient_ may
                // come out of connections and throw a ConnectionPoolTimeoutException.
                // => best solution, discard the HttpClient instance.
                synchronized (httpClientBuilder_) {
                    httpClientBuilder_.remove(Thread.currentThread());
                }
                throw e;
            }
        }
        finally {
            if (httpMethod != null) {
                onResponseGenerated(httpMethod);
            }
        }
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
     * Returns the {@link HttpClientContext} for the current thread. Creates a new one if necessary.
     */
    private HttpContext getHttpContext() {
        synchronized (httpClientContextByThread_) {
            HttpClientContext httpClientContext = httpClientContextByThread_.get(Thread.currentThread());
            if (httpClientContext == null) {
                httpClientContext = new HttpClientContext();

                // set the shared authentication cache
                httpClientContext.setAttribute(HttpClientContext.AUTH_CACHE, sharedAuthCache_);

                httpClientContextByThread_.put(Thread.currentThread(), httpClientContext);
            }
            return httpClientContext;
        }
    }

    private void setProxy(final HttpRequestBase httpRequest, final WebRequest webRequest) {
        final InetAddress localAddress = webClient_.getOptions().getLocalAddress();
        final RequestConfig.Builder requestBuilder = createRequestConfigBuilder(getTimeout(webRequest), localAddress);

        if (webRequest.getProxyHost() == null) {
            requestBuilder.setProxy(null);
            httpRequest.setConfig(requestBuilder.build());
            return;
        }

        final HttpHost proxy = new HttpHost(webRequest.getProxyHost(),
                                    webRequest.getProxyPort(), webRequest.getProxyScheme());
        if (webRequest.isSocksProxy()) {
            SocksConnectionSocketFactory.setSocksProxy(getHttpContext(), proxy);
        }
        else {
            requestBuilder.setProxy(proxy);
        }
        httpRequest.setConfig(requestBuilder.build());
    }

    /**
     * Creates an <code>HttpMethod</code> instance according to the specified parameters.
     * @param webRequest the request
     * @param httpClientBuilder the httpClientBuilder that will be configured
     * @return the <code>HttpMethod</code> instance constructed according to the specified parameters
     * @throws URISyntaxException in case of syntax problems
     */
    private HttpUriRequest makeHttpMethod(final WebRequest webRequest, final HttpClientBuilder httpClientBuilder)
        throws URISyntaxException {

        final HttpContext httpContext = getHttpContext();
        final Charset charset = webRequest.getCharset();
        // Make sure that the URL is fully encoded. IE actually sends some Unicode chars in request
        // URLs; because of this we allow some Unicode chars in URLs. However, at this point we're
        // handing things over the HttpClient, and HttpClient will blow up if we leave these Unicode
        // chars in the URL.
        final URL url = UrlUtils.encodeUrl(webRequest.getUrl(), charset, webClient_.getBrowserVersion());

        String requestQuery = url.getQuery();
        URI uri = UrlUtils.toURI(url, requestQuery);
        if (getVirtualHost() != null) {
            uri = URI.create(getVirtualHost());
        }
        final HttpRequestBase httpMethod = buildHttpMethod(webRequest.getHttpMethod(), uri);
        setProxy(httpMethod, webRequest);

        // developer note:
        // this has to be in sync with org.htmlunit.WebRequest.getRequestParameters()

        // POST, PUT, PATCH, DELETE, OPTIONS
        if (httpMethod instanceof HttpPost
                || httpMethod instanceof HttpPut
                || httpMethod instanceof HttpPatch
                || httpMethod instanceof org.htmlunit.httpclient.HttpDelete
                || httpMethod instanceof org.htmlunit.httpclient.HttpOptions) {

            final HttpEntityEnclosingRequest method = (HttpEntityEnclosingRequest) httpMethod;

            if (FormEncodingType.URL_ENCODED == webRequest.getEncodingType()) {
                if (webRequest.getRequestBody() == null) {
                    final List<NameValuePair> pairs = webRequest.getRequestParameters();
                    final String query = HttpUtils.toQueryFormFields(pairs, charset);

                    final StringEntity urlEncodedEntity;
                    if (webRequest.hasHint(HttpHint.IncludeCharsetInContentTypeHeader)) {
                        urlEncodedEntity = new StringEntity(query,
                                ContentType.create(URLEncodedUtils.CONTENT_TYPE, charset));

                    }
                    else {
                        urlEncodedEntity = new StringEntity(query, charset);
                        urlEncodedEntity.setContentType(URLEncodedUtils.CONTENT_TYPE);
                    }
                    method.setEntity(urlEncodedEntity);
                }
                else {
                    final String body = StringUtils.defaultString(webRequest.getRequestBody());
                    final StringEntity urlEncodedEntity = new StringEntity(body, charset);
                    urlEncodedEntity.setContentType(URLEncodedUtils.CONTENT_TYPE);
                    method.setEntity(urlEncodedEntity);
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
                    final StringEntity bodyEntity = new StringEntity(body.toString(), charset);
                    bodyEntity.setContentType(MimeType.TEXT_PLAIN);
                    method.setEntity(bodyEntity);
                }
                else {
                    final String body = StringUtils.defaultString(webRequest.getRequestBody());
                    final StringEntity bodyEntity =
                            new StringEntity(body, ContentType.create(MimeType.TEXT_PLAIN, charset));
                    method.setEntity(bodyEntity);
                }
            }
            else if (FormEncodingType.MULTIPART == webRequest.getEncodingType()) {
                final Charset c = getCharset(charset, webRequest.getRequestParameters());
                final MultipartEntityBuilder builder = MultipartEntityBuilder.create().setLaxMode();
                builder.setCharset(c);

                for (final NameValuePair pair : webRequest.getRequestParameters()) {
                    if (pair instanceof KeyDataPair dataPair) {
                        buildFilePart(dataPair, builder);
                    }
                    else {
                        builder.addTextBody(escapeMimeField(pair.getName()), pair.getValue(),
                                ContentType.create(MimeType.TEXT_PLAIN, charset));
                    }
                }
                method.setEntity(builder.build());
            }
            else {
                // for instance a PATCH request
                final String body = webRequest.getRequestBody();
                if (body != null) {
                    method.setEntity(new StringEntity(body, charset));
                }
            }
        }
        else {
            // GET, TRACE, HEAD
            final List<NameValuePair> pairs = webRequest.getRequestParameters();
            if (!pairs.isEmpty()) {
                requestQuery = HttpUtils.toQueryFormFields(pairs, charset);
                uri = UrlUtils.toURI(url, requestQuery);
                httpMethod.setURI(uri);
            }
        }

        // the URI is only a normalized version of the url, the request has to contain the url like it is
        final String path = url.getPath();
        String requestTarget = path.startsWith("/") ? path : "/" + path;
        if (requestQuery != null) {
            requestTarget += "?" + requestQuery;
        }
        httpContext.setAttribute(HtmlUnitHttpRequestExecutor.REQUEST_TARGET,
                getVirtualHost() == null ? requestTarget : null);

        configureHttpProcessorBuilder(httpClientBuilder, webRequest);

        // Tell the client where to get its credentials from
        // (it may have changed on the webClient since last call to getHttpClientFor(...))
        final CredentialsProvider credentialsProvider = webClient_.getCredentialsProvider();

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
        httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
        httpContext.removeAttribute(HttpClientContext.CREDS_PROVIDER);
        httpContext.removeAttribute(HttpClientContext.TARGET_AUTH_STATE);
        return httpMethod;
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

    private static Charset getCharset(final Charset charset, final List<NameValuePair> pairs) {
        for (final NameValuePair pair : pairs) {
            if (pair instanceof KeyDataPair pairWithFile) {
                if (pairWithFile.getData() == null && pairWithFile.getFile() != null) {
                    final String fileName = pairWithFile.getFile().getName();
                    final int length = fileName.length();
                    for (int i = 0; i < length; i++) {
                        if (fileName.codePointAt(i) > 127) {
                            return charset;
                        }
                    }
                }
            }
        }
        return null;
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

        builder.addPart(name,
                // Overridden in order not to have a chunked response.
                new InputStreamBody(new ByteArrayInputStream(new byte[0]), contentType,
                        escapeMimeField(pairWithFile.getValue())) {
                @Override
                public long getContentLength() {
                    return 0;
                }
            });
    }

    /**
     * Creates and returns a new HttpClient HTTP method based on the specified parameters.
     * @param submitMethod the submit method being used
     * @param uri the uri being used
     * @return a new HttpClient HTTP method based on the specified parameters
     */
    private static HttpRequestBase buildHttpMethod(final HttpMethod submitMethod, final URI uri) {
        final HttpRequestBase method = switch (submitMethod) {
            case GET -> new HttpGet(uri);
            case POST -> new HttpPost(uri);
            case PUT -> new HttpPut(uri);
            case DELETE -> new org.htmlunit.httpclient.HttpDelete(uri);
            case OPTIONS -> new org.htmlunit.httpclient.HttpOptions(uri);
            case HEAD -> new HttpHead(uri);
            case TRACE -> new HttpTrace(uri);
            case PATCH -> new HttpPatch(uri);
        };
        return method;
    }

    /**
     * Lazily initializes the internal HTTP client.
     *
     * @return the initialized HTTP client
     */
    protected HttpClientBuilder getHttpClientBuilder() {
        final Thread currentThread = Thread.currentThread();

        synchronized (httpClientBuilder_) {
            HttpClientBuilder builder = httpClientBuilder_.get(currentThread);
            if (builder == null) {
                builder = createHttpClientBuilder();

                // this factory is required later
                // to be sure this is done, we do it outside the createHttpClient() call
                final RegistryBuilder<CookieSpecProvider> registeryBuilder
                    = RegistryBuilder.<CookieSpecProvider>create()
                                .register(HACKED_COOKIE_POLICY, htmlUnitCookieSpecProvider_);
                builder.setDefaultCookieSpecRegistry(registeryBuilder.build());

                builder.setDefaultCookieStore(new HtmlUnitCookieStore(webClient_.getCookieManager()));
                builder.setUserAgent(webClient_.getBrowserVersion().getUserAgent());
                httpClientBuilder_.put(currentThread, builder);
            }

            return builder;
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
     * Creates the <code>HttpClientBuilder</code> that will be used by this WebClient.
     * Extensions may override this method in order to create a customized
     * <code>HttpClientBuilder</code> instance (e.g. with a custom
     * {@link org.apache.http.conn.ClientConnectionManager} to perform
     * some tracking; see feature request 1438216).
     * @return the <code>HttpClientBuilder</code> that will be used by this WebConnection
     */
    protected HttpClientBuilder createHttpClientBuilder() {
        final HttpClientBuilder builder = HttpClientBuilder.create();
        builder.setRedirectStrategy(new HtmlUnitRedirectStrategie());
        builder.setRequestExecutor(new HtmlUnitHttpRequestExecutor());
        configureTimeout(builder, getTimeout(null));
        configureHttpsScheme(builder);
        builder.setMaxConnPerRoute(6);

        builder.setConnectionManagerShared(true);
        return builder;
    }

    private void configureTimeout(final HttpClientBuilder builder, final int timeout) {
        final InetAddress localAddress = webClient_.getOptions().getLocalAddress();
        final RequestConfig.Builder requestBuilder = createRequestConfigBuilder(timeout, localAddress);
        builder.setDefaultRequestConfig(requestBuilder.build());

        builder.setDefaultSocketConfig(createSocketConfigBuilder(timeout).build());

        getHttpContext().removeAttribute(HttpClientContext.REQUEST_CONFIG);
        usedOptions_.setTimeout(timeout);
    }

    private static RequestConfig.Builder createRequestConfigBuilder(final int timeout, final InetAddress localAddress) {
        return RequestConfig.custom()
                .setCookieSpec(HACKED_COOKIE_POLICY)
                .setRedirectsEnabled(false)
                .setLocalAddress(localAddress)

                // timeout
                .setConnectTimeout(timeout)
                .setConnectionRequestTimeout(timeout)
                .setSocketTimeout(timeout);
    }

    private static SocketConfig.Builder createSocketConfigBuilder(final int timeout) {
        return SocketConfig.custom()
                // timeout
                .setSoTimeout(timeout);
    }

    /**
     * React on changes that may have occurred on the WebClient settings.
     * Registering as a listener would be probably better.
     */
    private HttpClientBuilder reconfigureHttpClientIfNeeded(final HttpClientBuilder httpClientBuilder,
            final WebRequest webRequest) {
        final WebClientOptions options = webClient_.getOptions();

        // register new SSL factory only if settings have changed
        if (options.isUseInsecureSSL() != usedOptions_.isUseInsecureSSL()
                || options.getSSLClientCertificateStore() != usedOptions_.getSSLClientCertificateStore()
                || options.getSSLTrustStore() != usedOptions_.getSSLTrustStore()
                || options.getSSLClientCipherSuites() != usedOptions_.getSSLClientCipherSuites()
                || options.getSSLClientProtocols() != usedOptions_.getSSLClientProtocols()
                || options.getProxyConfig() != usedOptions_.getProxyConfig()) {
            configureHttpsScheme(httpClientBuilder);

            if (connectionManager_ != null) {
                connectionManager_.shutdown();
                connectionManager_ = null;
            }
        }

        final int timeout = getTimeout(webRequest);
        if (timeout != usedOptions_.getTimeout()) {
            configureTimeout(httpClientBuilder, timeout);
        }

        final long connectionTimeToLive = webClient_.getOptions().getConnectionTimeToLive();
        if (connectionTimeToLive != usedOptions_.getConnectionTimeToLive()) {
            httpClientBuilder.setConnectionTimeToLive(connectionTimeToLive, TimeUnit.MILLISECONDS);
            usedOptions_.setConnectionTimeToLive(connectionTimeToLive);
        }

        if (connectionManager_ == null) {
            connectionManager_ = createConnectionManager(httpClientBuilder);
        }
        httpClientBuilder.setConnectionManager(connectionManager_);

        return httpClientBuilder;
    }

    private void configureHttpsScheme(final HttpClientBuilder builder) {
        final WebClientOptions options = webClient_.getOptions();

        final SSLConnectionSocketFactory socketFactory =
                HtmlUnitSSLConnectionSocketFactory.buildSSLSocketFactory(options);

        builder.setSSLSocketFactory(socketFactory);

        usedOptions_.setUseInsecureSSL(options.isUseInsecureSSL());
        usedOptions_.setSSLClientCertificateKeyStore(options.getSSLClientCertificateStore(),
                        options.getSSLClientCertificatePassword());
        usedOptions_.setSSLTrustStore(options.getSSLTrustStore());
        usedOptions_.setSSLClientCipherSuites(options.getSSLClientCipherSuites());
        usedOptions_.setSSLClientProtocols(options.getSSLClientProtocols());
        usedOptions_.setProxyConfig(options.getProxyConfig());
    }

    private void configureHttpProcessorBuilder(final HttpClientBuilder builder, final WebRequest webRequest) {
        final HttpProcessorBuilder b = HttpProcessorBuilder.create();
        for (final HttpRequestInterceptor i : getHttpRequestInterceptors(webRequest)) {
            b.add(i);
        }

        // These are the headers used in HttpClientBuilder, excluding the already added ones
        // (RequestClientConnControl and RequestAddCookies)
        b.addAll(new RequestDefaultHeaders(null),
                new RequestContent(),
                new RequestTargetHost(),
                new RequestExpectContinue());
        b.add(new RequestAcceptEncoding());
        b.add(new RequestAuthCache());

        if (!webRequest.hasHint(HttpHint.BlockCookies)) {
            if (HttpClientConverter.isSecureCookieOrigin(HttpClientConverter.buildCookieOrigin(webRequest.getUrl()))) {
                b.add(new ResponseProcessCookies());
            }
            else {
                b.add(new InsecureOriginResponseProcessCookies());
            }
        }
        builder.setHttpProcessor(b.build());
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

        String statusMessage = httpResponse.getStatusLine().getReasonPhrase();
        if (statusMessage == null) {
            statusMessage = "Unknown status message";
        }
        final int statusCode = httpResponse.getStatusLine().getStatusCode();
        final List<NameValuePair> headers = new ArrayList<>();
        for (final Header header : httpResponse.getAllHeaders()) {
            headers.add(new NameValuePair(header.getName(), header.getValue()));
        }
        final WebResponseData responseData = new WebResponseData(responseBody, statusCode, statusMessage, headers);
        return newWebResponseInstance(responseData, loadTime, webRequest);
    }

    /**
     * Downloads the response.
     * This calls {@link #downloadResponseBody(HttpResponse)} and constructs the {@link WebResponse}.
     * @param httpMethod the HttpUriRequest
     * @param webRequest the {@link WebRequest}
     * @param httpResponse the web server's response
     * @param startTime the download start time
     * @return a wrapper for the downloaded body.
     * @throws IOException in case of problem reading/saving the body
     */
    protected WebResponse downloadResponse(final HttpUriRequest httpMethod,
            final WebRequest webRequest, final HttpResponse httpResponse,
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
    protected DownloadedContent downloadResponseBody(final HttpResponse httpResponse) throws IOException {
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

    private List<HttpRequestInterceptor> getHttpRequestInterceptors(final WebRequest webRequest) {
        final List<HttpRequestInterceptor> list = new ArrayList<>();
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
                list.add(new HostHeaderHttpRequestInterceptor(host.toString()));
            }
            else if (HttpHeader.USER_AGENT.equals(header)) {
                String headerValue = webRequest.getAdditionalHeader(HttpHeader.USER_AGENT);
                if (headerValue == null) {
                    headerValue = browserVersion.getUserAgent();
                }
                list.add(new UserAgentHeaderHttpRequestInterceptor(headerValue));
                requestHeaders.remove(HttpHeader.USER_AGENT);
            }
            else if (HttpHeader.ACCEPT.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.ACCEPT);
                if (headerValue != null) {
                    list.add(new AcceptHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.ACCEPT);
                }
            }
            else if (HttpHeader.ACCEPT_LANGUAGE.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.ACCEPT_LANGUAGE);
                if (headerValue != null) {
                    list.add(new AcceptLanguageHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.ACCEPT_LANGUAGE);
                }
            }
            else if (HttpHeader.ACCEPT_ENCODING.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.ACCEPT_ENCODING);
                if (headerValue != null) {
                    list.add(new AcceptEncodingHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.ACCEPT_ENCODING);
                }
            }
            else if (HttpHeader.SEC_FETCH_DEST.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_FETCH_DEST);
                if (headerValue != null) {
                    list.add(new SecFetchDestHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.SEC_FETCH_DEST);
                }
                else if (isSecureContext) {
                    list.add(new SecFetchDestHeaderHttpRequestInterceptor(webRequest.getFetchDestination().getValue()));
                }
            }
            else if (HttpHeader.SEC_FETCH_MODE.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_FETCH_MODE);
                if (headerValue != null) {
                    list.add(new SecFetchModeHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.SEC_FETCH_MODE);
                }
                else if (isSecureContext) {
                    list.add(new SecFetchModeHeaderHttpRequestInterceptor(secFetchMode));
                }
            }
            else if (HttpHeader.SEC_FETCH_SITE.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_FETCH_SITE);
                if (headerValue != null) {
                    list.add(new SecFetchSiteHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.SEC_FETCH_SITE);
                }
                else if (isSecureContext) {
                    list.add(new SecFetchSiteHeaderHttpRequestInterceptor(computeSecFetchSite(webRequest, url)));
                }
            }
            else if (HttpHeader.SEC_FETCH_USER.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_FETCH_USER);
                if (headerValue != null) {
                    list.add(new SecFetchUserHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.SEC_FETCH_USER);
                }

                // Per spec, sent only for navigations backed by real user activation;
                // real browsers omit it entirely otherwise (never send "?0").
                else if (isSecureContext
                        && WebRequest.FetchMode.NAVIGATE.getValue().equals(secFetchMode)
                        && webRequest.isUserActivation()) {
                    list.add(new SecFetchUserHeaderHttpRequestInterceptor("?1"));
                }
            }
            else if (HttpHeader.SEC_CH_UA.equals(header)) {
                // Client Hints require a secure context, same as Sec-Fetch-*
                // (https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Sec-CH-UA)
                if (isSecureContext) {
                    String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_CH_UA);
                    if (headerValue != null) {
                        list.add(new SecClientHintUserAgentHeaderHttpRequestInterceptor(headerValue));
                        requestHeaders.remove(HttpHeader.SEC_CH_UA);
                    }
                    else {
                        if (browserVersion.hasFeature(HTTP_HEADER_CH_UA)) {
                            headerValue = browserVersion.getSecClientHintUserAgentHeader();
                            list.add(new SecClientHintUserAgentHeaderHttpRequestInterceptor(headerValue));
                        }
                    }
                }
            }
            else if (HttpHeader.SEC_CH_UA_MOBILE.equals(header)) {
                if (isSecureContext) {
                    final String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_CH_UA_MOBILE);
                    if (headerValue != null) {
                        list.add(new SecClientHintUserAgentMobileHeaderHttpRequestInterceptor(headerValue));
                        requestHeaders.remove(HttpHeader.SEC_CH_UA_MOBILE);
                    }
                    else {
                        if (browserVersion.hasFeature(HTTP_HEADER_CH_UA)) {
                            list.add(new SecClientHintUserAgentMobileHeaderHttpRequestInterceptor("?0"));
                        }
                    }
                }
            }
            else if (HttpHeader.SEC_CH_UA_PLATFORM.equals(header)) {
                if (isSecureContext) {
                    String headerValue = webRequest.getAdditionalHeader(HttpHeader.SEC_CH_UA_PLATFORM);
                    if (headerValue != null) {
                        list.add(new SecClientHintUserAgentPlatformHeaderHttpRequestInterceptor(headerValue));
                        requestHeaders.remove(HttpHeader.SEC_CH_UA_PLATFORM);
                    }
                    else {
                        if (browserVersion.hasFeature(HTTP_HEADER_CH_UA)) {
                            headerValue = browserVersion.getSecClientHintUserAgentPlatformHeader();
                            list.add(new SecClientHintUserAgentPlatformHeaderHttpRequestInterceptor(headerValue));
                        }
                    }
                }
            }
            else if (HttpHeader.PRIORITY.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.PRIORITY);
                if (headerValue != null) {
                    list.add(new PriorityHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.PRIORITY);
                }
                else {
                    if (browserVersion.hasFeature(HTTP_HEADER_PRIORITY)) {
                        list.add(new PriorityHeaderHttpRequestInterceptor("u=0, i"));
                    }
                }
            }
            else if (HttpHeader.UPGRADE_INSECURE_REQUESTS.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.UPGRADE_INSECURE_REQUESTS);
                if (headerValue != null) {
                    list.add(new UpgradeInsecureRequestHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.UPGRADE_INSECURE_REQUESTS);
                }

                // Real browsers only send this for navigations (top-level, iframe, frame),
                // never for subresource fetches (image/script/style/xhr/...).
                else if (WebRequest.FetchMode.NAVIGATE.getValue().equals(secFetchMode)
                            && HttpMethod.OPTIONS != webRequest.getHttpMethod()) {
                    list.add(new UpgradeInsecureRequestHeaderHttpRequestInterceptor("1"));
                }
            }
            else if (HttpHeader.REFERER.equals(header)) {
                final String headerValue = webRequest.getAdditionalHeader(HttpHeader.REFERER);
                if (headerValue != null) {
                    list.add(new RefererHeaderHttpRequestInterceptor(headerValue));
                    requestHeaders.remove(HttpHeader.REFERER);
                }
            }
            else if (HttpHeader.CONNECTION.equals(header)) {
                list.add(new RequestClientConnControl());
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
                        list.add(new CrossSiteRequestAddCookies(webRequest));
                    }
                    else {
                        list.add(new RequestAddCookies());
                    }
                }
            }
            else if (HttpHeader.DNT.equals(header) && webClient_.getOptions().isDoNotTrackEnabled()) {
                list.add(new DntHeaderHttpRequestInterceptor("1"));
            }
        }

        // not all browser versions have DNT by default as part of getHeaderNamesOrdered()
        // so we add it again, in case
        if (webClient_.getOptions().isDoNotTrackEnabled()) {
            list.add(new DntHeaderHttpRequestInterceptor("1"));
        }

        synchronized (requestHeaders) {
            list.add(new MultiHttpRequestInterceptor(new HashMap<>(requestHeaders)));
        }
        return list;
    }

    /** We must have a separate class per header, because of org.apache.http.protocol.ChainBuilder. */
    private static final class HostHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        HostHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.HOST, value_);
        }
    }

    private static final class UserAgentHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        UserAgentHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.USER_AGENT, value_);
        }
    }

    private static final class AcceptHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        AcceptHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.ACCEPT, value_);
        }
    }

    private static final class AcceptLanguageHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        AcceptLanguageHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.ACCEPT_LANGUAGE, value_);
        }
    }

    private static final class UpgradeInsecureRequestHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        UpgradeInsecureRequestHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.UPGRADE_INSECURE_REQUESTS, value_);
        }
    }

    private static final class AcceptEncodingHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        AcceptEncodingHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader("Accept-Encoding", value_);
        }
    }

    private static final class RefererHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        RefererHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.REFERER, value_);
        }
    }

    private static final class DntHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        DntHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.DNT, value_);
        }
    }

    private static final class SecFetchModeHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        SecFetchModeHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.SEC_FETCH_MODE, value_);
        }
    }

    /**
     * Processes the cookies of a response from an insecure origin; cookies that would overwrite
     * or shadow a secure cookie are ignored (see {@link HtmlUnitInsecureOriginCookieStore}).
     */
    private static final class InsecureOriginResponseProcessCookies implements HttpResponseInterceptor {
        private final ResponseProcessCookies delegate_ = new ResponseProcessCookies();

        @Override
        public void process(final HttpResponse response, final HttpContext context)
                throws HttpException, IOException {
            final HttpClientContext clientContext = HttpClientContext.adapt(context);
            final CookieStore cookieStore = clientContext.getCookieStore();
            if (cookieStore == null) {
                delegate_.process(response, context);
                return;
            }

            clientContext.setCookieStore(new HtmlUnitInsecureOriginCookieStore(cookieStore));
            try {
                delegate_.process(response, context);
            }
            finally {
                clientContext.setCookieStore(cookieStore);
            }
        }
    }

    /**
     * Adds the cookies to a cross-site request; the cookies are filtered based on
     * their SameSite attribute (see {@link HtmlUnitSameSiteCookieStore}).
     */
    private static final class CrossSiteRequestAddCookies implements HttpRequestInterceptor {
        private final RequestAddCookies delegate_ = new RequestAddCookies();
        private final boolean topLevelNavigation_;
        private final boolean safeMethod_;

        CrossSiteRequestAddCookies(final WebRequest webRequest) {
            topLevelNavigation_ = webRequest.getFetchDestination() == WebRequest.FetchDestination.DOCUMENT;

            final HttpMethod method = webRequest.getHttpMethod();
            safeMethod_ = method == HttpMethod.GET
                    || method == HttpMethod.HEAD
                    || method == HttpMethod.OPTIONS
                    || method == HttpMethod.TRACE;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            final HttpClientContext clientContext = HttpClientContext.adapt(context);
            final CookieStore cookieStore = clientContext.getCookieStore();
            if (cookieStore == null) {
                delegate_.process(request, context);
                return;
            }

            clientContext.setCookieStore(
                    new HtmlUnitSameSiteCookieStore(cookieStore, topLevelNavigation_, safeMethod_));
            try {
                delegate_.process(request, context);
            }
            finally {
                clientContext.setCookieStore(cookieStore);
            }
        }
    }

    private static final class SecFetchSiteHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        SecFetchSiteHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.SEC_FETCH_SITE, value_);
        }
    }

    private static final class SecFetchUserHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        SecFetchUserHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.SEC_FETCH_USER, value_);
        }
    }

    private static final class SecFetchDestHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        SecFetchDestHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.SEC_FETCH_DEST, value_);
        }
    }

    private static final class SecClientHintUserAgentHeaderHttpRequestInterceptor implements HttpRequestInterceptor {
        private final String value_;

        SecClientHintUserAgentHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.SEC_CH_UA, value_);
        }
    }

    private static final class SecClientHintUserAgentMobileHeaderHttpRequestInterceptor
            implements HttpRequestInterceptor {
        private final String value_;

        SecClientHintUserAgentMobileHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.SEC_CH_UA_MOBILE, value_);
        }
    }

    private static final class SecClientHintUserAgentPlatformHeaderHttpRequestInterceptor
            implements HttpRequestInterceptor {
        private final String value_;

        SecClientHintUserAgentPlatformHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.SEC_CH_UA_PLATFORM, value_);
        }
    }

    private static final class PriorityHeaderHttpRequestInterceptor
            implements HttpRequestInterceptor {
        private final String value_;

        PriorityHeaderHttpRequestInterceptor(final String value) {
            value_ = value;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context) throws HttpException, IOException {
            request.setHeader(HttpHeader.PRIORITY, value_);
        }
    }

    private static class MultiHttpRequestInterceptor implements HttpRequestInterceptor {
        private final Map<String, String> map_;

        MultiHttpRequestInterceptor(final Map<String, String> map) {
            map_ = map;
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context)
            throws HttpException, IOException {
            for (final Map.Entry<String, String> entry : map_.entrySet()) {
                request.setHeader(entry.getKey(), entry.getValue());
            }
        }
    }

    private static class RequestClientConnControl implements HttpRequestInterceptor {

        private static final String PROXY_CONN_DIRECTIVE = "Proxy-Connection";
        private static final String CONN_DIRECTIVE = "Connection";
        private static final String CONN_KEEP_ALIVE = "keep-alive";

        /**
         * Ctor.
         */
        RequestClientConnControl() {
            super();
        }

        @Override
        public void process(final HttpRequest request, final HttpContext context)
            throws HttpException, IOException {
            final String method = request.getRequestLine().getMethod();
            if ("CONNECT".equalsIgnoreCase(method)) {
                request.setHeader(PROXY_CONN_DIRECTIVE, CONN_KEEP_ALIVE);
                return;
            }

            final HttpClientContext clientContext = HttpClientContext.adapt(context);

            // Obtain the client connection (required)
            final RouteInfo route = clientContext.getHttpRoute();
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
     * {@inheritDoc}
     */
    @Override
    public void close() {
        synchronized (httpClientBuilder_) {
            httpClientBuilder_.clear();
        }
        sharedAuthCache_.clear();
        synchronized (httpClientContextByThread_) {
            httpClientContextByThread_.clear();
        }

        if (connectionManager_ != null) {
            connectionManager_.shutdown();
            connectionManager_ = null;
        }
    }

    /**
     * Has the exact logic in {@link HttpClientBuilder#build()} which sets the {@code connManager} part,
     * but with the ability to configure {@code socketFactory}.
     */
    private static PoolingHttpClientConnectionManager createConnectionManager(final HttpClientBuilder builder) {
        try {
            PublicSuffixMatcher publicSuffixMatcher = getField(builder, "publicSuffixMatcher");
            if (publicSuffixMatcher == null) {
                publicSuffixMatcher = PublicSuffixMatcherLoader.getDefault();
            }

            LayeredConnectionSocketFactory sslSocketFactory = getField(builder, "sslSocketFactory");
            final SocketConfig defaultSocketConfig = getField(builder, "defaultSocketConfig");
            final ConnectionConfig defaultConnectionConfig = getField(builder, "defaultConnectionConfig");
            final boolean systemProperties = getField(builder, "systemProperties");
            final int maxConnTotal = getField(builder, "maxConnTotal");
            final int maxConnPerRoute = getField(builder, "maxConnPerRoute");
            HostnameVerifier hostnameVerifier = getField(builder, "hostnameVerifier");
            final SSLContext sslcontext = getField(builder, "sslContext");
            final DnsResolver dnsResolver = getField(builder, "dnsResolver");
            final long connTimeToLive = getField(builder, "connTimeToLive");
            final TimeUnit connTimeToLiveTimeUnit = getField(builder, "connTimeToLiveTimeUnit");

            if (sslSocketFactory == null) {
                final String[] supportedProtocols = systemProperties
                        ? split(System.getProperty("https.protocols")) : null;
                final String[] supportedCipherSuites = systemProperties
                        ? split(System.getProperty("https.cipherSuites")) : null;
                if (hostnameVerifier == null) {
                    hostnameVerifier = new DefaultHostnameVerifier(publicSuffixMatcher);
                }
                if (sslcontext == null) {
                    if (systemProperties) {
                        sslSocketFactory = new SSLConnectionSocketFactory(
                                (SSLSocketFactory) SSLSocketFactory.getDefault(),
                                supportedProtocols, supportedCipherSuites, hostnameVerifier);
                    }
                    else {
                        sslSocketFactory = new SSLConnectionSocketFactory(
                                SSLContexts.createDefault(),
                                hostnameVerifier);
                    }
                }
                else {
                    sslSocketFactory = new SSLConnectionSocketFactory(
                            sslcontext, supportedProtocols, supportedCipherSuites, hostnameVerifier);
                }
            }

            final PoolingHttpClientConnectionManager poolingmgr = new PoolingHttpClientConnectionManager(
                    RegistryBuilder.<ConnectionSocketFactory>create()
                        .register("http", new SocksConnectionSocketFactory())
                        .register("https", sslSocketFactory)
                        .build(),
                        null,
                        null,
                        dnsResolver,
                        connTimeToLive,
                        connTimeToLiveTimeUnit != null ? connTimeToLiveTimeUnit : TimeUnit.MILLISECONDS);
            if (defaultSocketConfig != null) {
                poolingmgr.setDefaultSocketConfig(defaultSocketConfig);
            }
            if (defaultConnectionConfig != null) {
                poolingmgr.setDefaultConnectionConfig(defaultConnectionConfig);
            }
            if (systemProperties) {
                String s = System.getProperty("http.keepAlive", "true");
                if ("true".equalsIgnoreCase(s)) {
                    s = System.getProperty("http.maxConnections", "5");
                    final int max = Integer.parseInt(s);
                    poolingmgr.setDefaultMaxPerRoute(max);
                    poolingmgr.setMaxTotal(2 * max);
                }
            }
            if (maxConnTotal > 0) {
                poolingmgr.setMaxTotal(maxConnTotal);
            }
            if (maxConnPerRoute > 0) {
                poolingmgr.setDefaultMaxPerRoute(maxConnPerRoute);
            }
            return poolingmgr;
        }
        catch (final IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static String[] split(final String s) {
        if (TextUtils.isBlank(s)) {
            return null;
        }
        return s.split(" *, *");
    }

    @SuppressWarnings("unchecked")
    private static <T> T getField(final Object target, final String fieldName) throws IllegalAccessException {
        return (T) FieldUtils.readDeclaredField(target, fieldName, true);
    }
}
