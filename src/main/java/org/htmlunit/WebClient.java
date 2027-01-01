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

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.htmlunit.BrowserVersionFeatures.DATA_URL_MIME_TYPE_STANDARD_SERIALIZATION;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.lang.ref.Cleaner;
import java.lang.ref.Cleaner.Cleanable;
import java.lang.ref.WeakReference;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import org.apache.hc.client5.http.auth.CredentialsStore;
import org.apache.hc.client5.http.cookie.MalformedCookieException;
import org.apache.hc.core5.http.NoHttpResponseException;
import org.htmlunit.attachment.Attachment;
import org.htmlunit.attachment.AttachmentHandler;
import org.htmlunit.csp.Policy;
import org.htmlunit.csp.PolicyList;
import org.htmlunit.csp.url.URI;
import org.htmlunit.css.ComputedCssStyleDeclaration;
import org.htmlunit.cssparser.parser.CSSErrorHandler;
import org.htmlunit.cssparser.parser.javacc.CSS3Parser;
import org.htmlunit.html.BaseFrameElement;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.FrameWindow;
import org.htmlunit.html.FrameWindow.PageDenied;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlInlineFrame;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.XHtmlPage;
import org.htmlunit.html.csp.ContentSecurityPolicyViolation;
import org.htmlunit.html.csp.ContentSecurityPolicyViolationListener;
import org.htmlunit.html.parser.HTMLParser;
import org.htmlunit.html.parser.HTMLParserListener;
import org.htmlunit.http.Cookie;
import org.htmlunit.http.HttpStatus;
import org.htmlunit.http.HttpUtils;
import org.htmlunit.httpclient.HttpClientConverter;
import org.htmlunit.javascript.AbstractJavaScriptEngine;
import org.htmlunit.javascript.DefaultJavaScriptErrorListener;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.JavaScriptErrorListener;
import org.htmlunit.javascript.background.JavaScriptJobManager;
import org.htmlunit.javascript.host.BroadcastChannel;
import org.htmlunit.javascript.host.Location;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.dom.Node;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.FocusEvent;
import org.htmlunit.javascript.host.file.Blob;
import org.htmlunit.javascript.host.html.HTMLIFrameElement;
import org.htmlunit.protocol.data.DataURLConnection;
import org.htmlunit.protocol.javascript.JavaScriptURLConnection;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.SerializableLock;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.UrlUtils;
import org.htmlunit.webauthn.VirtualAuthenticator;
import org.htmlunit.webauthn.VirtualAuthenticatorOptions;
import org.htmlunit.webstart.WebStartHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The main starting point in HtmlUnit: this class simulates a web browser.
 * <p>
 * A standard usage of HtmlUnit will start with using the {@link #getPage(String)} method
 * (or {@link #getPage(URL)}) to load a first {@link Page}
 * and will continue with further processing on this page depending on its type.
 * </p>
 * <b>Example:</b><br>
 * <br>
 * <code>
 * final WebClient webClient = new WebClient();<br>
 * final {@link HtmlPage} startPage = webClient.getPage("http://htmlunit.sf.net");<br>
 * assertEquals("HtmlUnit - Welcome to HtmlUnit", startPage.{@link HtmlPage#getTitleText() getTitleText}());
 * </code>
 * <p>
 * Note: a {@link WebClient} instance is <b>not thread safe</b>. It is intended to be used from a single thread.
 * </p>
 * @author Mike Bowler
 * @author Mike J. Bresnahan
 * @author Dominique Broeglin
 * @author Noboru Sinohara
 * @author Chen Jun
 * @author David K. Taylor
 * @author Christian Sell
 * @author Ben Curren
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Daniel Gredler
 * @author Sergey Gorelkin
 * @author Hans Donner
 * @author Paul King
 * @author Ahmed Ashour
 * @author Bruce Chapman
 * @author Sudhan Moghe
 * @author Martin Tamme
 * @author Amit Manjhi
 * @author Nicolas Belisle
 * @author Ronald Brill
 * @author Frank Danek
 * @author Joerg Werner
 * @author Anton Demydenko
 * @author Sergio Moreno
 * @author Lai Quang Duong
 * @author René Schwietzke
 * @author Sven Strickroth
 * @author Ashutosh Panda
 * @author Vidya m
 * @author Sannidhya TheGuyDangerous
 */
@SuppressWarnings("PMD.TooManyFields")
public class WebClient implements Serializable, AutoCloseable {

    /** Logging support. */
    private static final Logger LOG = LoggerFactory.getLogger(WebClient.class);

    /** Like the Firefox default value for {@code network.http.redirection-limit}. */
    private static final int ALLOWED_REDIRECTIONS_SAME_URL = 20;
    /** The time (in ms) other proxies are preferred if a proxy was not available; the same as Chrome. */
    private static final long UNAVAILABLE_PROXY_RETRY_DELAY = 5 * 60 * 1000L;
    private static final WebResponseData RESPONSE_DATA_NO_HTTP_RESPONSE = new WebResponseData(
            0, "No HTTP Response", Collections.emptyList());

    static final Cleaner CLEANER = Cleaner.create();

    private transient WebConnection webConnection_;
    private CredentialsStore credentialsProvider_ = new DefaultCredentialsProvider();
    private CookieManager cookieManager_ = new CookieManager();
    private transient AbstractJavaScriptEngine<?> scriptEngine_;
    private transient List<LoadJob> loadQueue_;
    // the proxies selected by the proxy auto-config script but not available, and the time of the last attempt
    private final Map<ProxyServer, Long> unavailableProxies_ = new ConcurrentHashMap<>();
    // true during the load of the proxy auto-config script; guarded by the ProxyConfig
    private transient boolean proxyAutoConfigLoading_;
    private final Map<String, String> requestHeaders_ = Collections.synchronizedMap(new HashMap<>(89));
    private IncorrectnessListener incorrectnessListener_ = new IncorrectnessListenerImpl();
    private WebConsole webConsole_;
    private transient ExecutorService executor_;
    /** Guards the lazy creation and the shutdown of the {@link #executor_}. */
    private final SerializableLock executorLock_ = new SerializableLock();
    /** The lock held while scripts are running, see {@link #getScriptLock()}. */
    private final SerializableLock scriptLock_ = new SerializableLock();

    private AlertHandler alertHandler_;
    private ContentSecurityPolicyViolationListener contentSecurityPolicyViolationListener_;
    private ConfirmHandler confirmHandler_;
    private PromptHandler promptHandler_;
    private StatusHandler statusHandler_;
    private AttachmentHandler attachmentHandler_;
    private ClipboardHandler clipboardHandler_;
    private PrintHandler printHandler_;
    private WebStartHandler webStartHandler_;
    private FrameContentHandler frameContentHandler_;

    private AjaxController ajaxController_ = new AjaxController();

    private final BrowserVersion browserVersion_;
    private PageCreator pageCreator_ = new DefaultPageCreator();

    // we need a separate one to be sure the one is always informed as first
    // one. Only then we can make sure our state is consistent when the others
    // are informed.
    private CurrentWindowTracker currentWindowTracker_;
    private final Set<WebWindowListener> webWindowListeners_ = new HashSet<>(5);

    private final List<TopLevelWindow> topLevelWindows_ =
            Collections.synchronizedList(new ArrayList<>()); // top-level windows
    private final List<WebWindow> windows_ = Collections.synchronizedList(new ArrayList<>()); // all windows
    private transient List<WeakReference<JavaScriptJobManager>> jobManagers_ =
            Collections.synchronizedList(new ArrayList<>());
    private WebWindow currentWindow_;

    private transient BlobUrlStore blobUrlStore_ = new BlobUrlStore();

    private HTMLParserListener htmlParserListener_;
    private CSSErrorHandler cssErrorHandler_ = new DefaultCssErrorHandler();
    private OnbeforeunloadHandler onbeforeunloadHandler_;
    private Cache cache_ = new Cache();

    // mini pool to save resource when parsing CSS
    private transient CSS3ParserPool css3ParserPool_ = new CSS3ParserPool();

    /** target "_blank". */
    public static final String TARGET_BLANK = "_blank";

    /** target "_self". */
    public static final String TARGET_SELF = "_self";

    /** target "_parent". */
    private static final String TARGET_PARENT = "_parent";
    /** target "_top". */
    private static final String TARGET_TOP = "_top";

    private ScriptPreProcessor scriptPreProcessor_;

    private RefreshHandler refreshHandler_ = new NiceRefreshHandler(2);
    private JavaScriptErrorListener javaScriptErrorListener_ = new DefaultJavaScriptErrorListener();

    private final WebClientOptions options_ = new WebClientOptions();
    private final boolean javaScriptEngineEnabled_;
    private final StorageHolder storageHolder_ = new StorageHolder();

    private transient Set<BroadcastChannel> broadcastChannel_ = new HashSet<>();

    private final List<VirtualAuthenticator> virtualAuthenticators_ = new CopyOnWriteArrayList<>();

    /**
     * Creates a web client instance using the browser version returned by
     * {@link BrowserVersion#getDefault()}.
     */
    public WebClient() {
        this(BrowserVersion.getDefault());
    }

    /**
     * Creates a web client instance using the specified {@link BrowserVersion}.
     * @param browserVersion the browser version to simulate
     */
    public WebClient(final BrowserVersion browserVersion) {
        this(browserVersion, null, -1);
    }

    /**
     * Creates an instance that will use the specified {@link BrowserVersion} and proxy server.
     * @param browserVersion the browser version to simulate
     * @param proxyHost the server that will act as proxy or null for no proxy
     * @param proxyPort the port to use on the proxy server
     */
    public WebClient(final BrowserVersion browserVersion, final String proxyHost, final int proxyPort) {
        this(browserVersion, true, proxyHost, proxyPort, null);
    }

    /**
     * Creates an instance that will use the specified {@link BrowserVersion} and proxy server.
     * @param browserVersion the browser version to simulate
     * @param proxyHost the server that will act as proxy or null for no proxy
     * @param proxyPort the port to use on the proxy server
     * @param proxyScheme the scheme http/https
     */
    public WebClient(final BrowserVersion browserVersion,
            final String proxyHost, final int proxyPort, final String proxyScheme) {
        this(browserVersion, true, proxyHost, proxyPort, proxyScheme);
    }

    /**
     * Creates an instance that will use the specified {@link BrowserVersion} and proxy server.
     * @param browserVersion the browser version to simulate
     * @param javaScriptEngineEnabled set to false if the simulated browser should not support javaScript
     * @param proxyHost the server that will act as proxy or null for no proxy
     * @param proxyPort the port to use on the proxy server
     */
    public WebClient(final BrowserVersion browserVersion, final boolean javaScriptEngineEnabled,
            final String proxyHost, final int proxyPort) {
        this(browserVersion, javaScriptEngineEnabled, proxyHost, proxyPort, null);
    }

    /**
     * Creates an instance that will use the specified {@link BrowserVersion} and proxy server.
     * @param browserVersion the browser version to simulate
     * @param javaScriptEngineEnabled set to false if the simulated browser should not support javaScript
     * @param proxyHost the server that will act as proxy or null for no proxy
     * @param proxyPort the port to use on the proxy server
     * @param proxyScheme the scheme http/https
     */
    public WebClient(final BrowserVersion browserVersion, final boolean javaScriptEngineEnabled,
            final String proxyHost, final int proxyPort, final String proxyScheme) {
        WebAssert.notNull("browserVersion", browserVersion);

        browserVersion_ = browserVersion;
        javaScriptEngineEnabled_ = javaScriptEngineEnabled;

        if (proxyHost == null) {
            getOptions().setProxyConfig(new ProxyConfig());
        }
        else {
            getOptions().setProxyConfig(new ProxyConfig(proxyHost, proxyPort, proxyScheme));
        }

        webConnection_ = new HttpWebConnection(this); // this has to be done after the browser version was set
        if (javaScriptEngineEnabled_) {
            scriptEngine_ = new JavaScriptEngine(this);
        }
        loadQueue_ = new ArrayList<>();

        // The window must be constructed AFTER the script engine.
        currentWindowTracker_ = new CurrentWindowTracker(this, true);
        currentWindow_ = new TopLevelWindow("", this);
    }

    /**
     * Our simple impl of a ThreadFactory (decorator) to be able to name
     * our threads.
     */
    private static final class ThreadNamingFactory implements ThreadFactory {
        private static int ID_ = 1;
        private final ThreadFactory baseFactory_;

        ThreadNamingFactory(final ThreadFactory aBaseFactory) {
            baseFactory_ = aBaseFactory;
        }

        @Override
        public Thread newThread(final Runnable aRunnable) {
            final Thread thread = baseFactory_.newThread(aRunnable);
            thread.setName("WebClient Thread " + ID_++);
            return thread;
        }
    }

    /**
     * Returns the object that will resolve all URL requests.
     *
     * @return the connection that will be used
     */
    public WebConnection getWebConnection() {
        return webConnection_;
    }

    /**
     * Sets the object that will resolve all URL requests.
     *
     * @param webConnection the new web connection
     */
    public void setWebConnection(final WebConnection webConnection) {
        WebAssert.notNull("webConnection", webConnection);
        webConnection_ = webConnection;
    }

    /**
     * Send a request to a server and return a Page that represents the
     * response from the server. This page will be used to populate the provided window.
     * <p>
     * The returned {@link Page} will be created by the {@link PageCreator}
     * configured by {@link #setPageCreator(PageCreator)}, if any.
     * </p>
     * <p>
     * The {@link DefaultPageCreator} will create a {@link Page} depending on the content type of the HTTP response,
     * basically {@link HtmlPage} for HTML content, {@link org.htmlunit.xml.XmlPage} for XML content,
     * {@link TextPage} for other text content and {@link UnexpectedPage} for anything else.
     * </p>
     *
     * @param webWindow the WebWindow to load the result of the request into
     * @param webRequest the web request
     * @param <P> the page type
     * @return the page returned by the server when the specified request was made in the specified window
     * @throws IOException if an IO error occurs
     * @throws FailingHttpStatusCodeException if the server returns a failing status code AND the property
     *         {@link WebClientOptions#setThrowExceptionOnFailingStatusCode(boolean)} is set to true
     *
     * @see WebRequest
     */
    public <P extends Page> P getPage(final WebWindow webWindow, final WebRequest webRequest)
            throws IOException, FailingHttpStatusCodeException {
        return getPage(webWindow, webRequest, true);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Send a request to a server and return a Page that represents the
     * response from the server. This page will be used to populate the provided window.
     * <p>
     * The returned {@link Page} will be created by the {@link PageCreator}
     * configured by {@link #setPageCreator(PageCreator)}, if any.
     * </p>
     * <p>
     * The {@link DefaultPageCreator} will create a {@link Page} depending on the content type of the HTTP response,
     * basically {@link HtmlPage} for HTML content, {@link org.htmlunit.xml.XmlPage} for XML content,
     * {@link TextPage} for other text content and {@link UnexpectedPage} for anything else.
     * </p>
     *
     * @param webWindow the WebWindow to load the result of the request into
     * @param webRequest the web request
     * @param addToHistory true if the page should be part of the history
     * @param <P> the page type
     * @return the page returned by the server when the specified request was made in the specified window
     * @throws IOException if an IO error occurs
     * @throws FailingHttpStatusCodeException if the server returns a failing status code AND the property
     *         {@link WebClientOptions#setThrowExceptionOnFailingStatusCode(boolean)} is set to true
     *
     * @see WebRequest
     */
    @SuppressWarnings("unchecked")
    <P extends Page> P getPage(final WebWindow webWindow, final WebRequest webRequest,
            final boolean addToHistory)
        throws IOException, FailingHttpStatusCodeException {

        final Page page = webWindow.getEnclosedPage();

        if (page != null) {
            final URL prev = page.getUrl();
            final URL current = webRequest.getUrl();
            if (UrlUtils.sameFile(current, prev)
                        && current.getRef() != null
                        && !Objects.equals(current.getRef(), prev.getRef())) {
                // We're just navigating to an anchor within the current page.
                page.getWebResponse().getWebRequest().setUrl(current);
                if (addToHistory) {
                    webWindow.getHistory().addPage(page);
                }

                // clear the cache because the anchors are now matched by
                // the target pseudo style
                if (page instanceof HtmlPage htmlPage) {
                    htmlPage.clearComputedStyles();
                }

                final Window window = webWindow.getScriptableObject();
                if (window != null) { // js enabled
                    final Location location = window.getLocation();
                    location.setHash(location.getHref(), "#" + current.getRef());
                }
                return (P) page;
            }

            if (page.isHtmlPage()) {
                final HtmlPage htmlPage = (HtmlPage) page;
                if (!htmlPage.isOnbeforeunloadAccepted()) {
                    LOG.debug("The registered OnbeforeunloadHandler rejected to load a new page.");
                    return (P) page;
                }
            }
        }

        if (LOG.isDebugEnabled()) {
            LOG.debug("Get page for window named '" + webWindow.getName() + "', using " + webRequest);
        }

        WebResponse webResponse;
        final String protocol = webRequest.getUrl().getProtocol();
        if ("javascript".equals(protocol)) {
            webResponse = makeWebResponseForJavaScriptUrl(webWindow, webRequest.getUrl(), webRequest.getCharset());
            if (webWindow.getEnclosedPage() != null && webWindow.getEnclosedPage().getWebResponse() == webResponse) {
                // a javascript:... url with result of type undefined didn't changed the page
                return (P) webWindow.getEnclosedPage();
            }
        }
        else {
            // the document of an iframe with srcdoc attribute is not fetched (the content is the attribute)
            webResponse = makeWebResponseForSrcdoc(webWindow, webRequest);
            try {
                if (webResponse == null) {
                    webResponse = loadWebResponse(webRequest);
                }
            }
            catch (final NoHttpResponseException e) {
                webResponse = new WebResponse(RESPONSE_DATA_NO_HTTP_RESPONSE, webRequest, 0);
            }

            if (webResponse == null) {
                // blocked by the redirect filter of the request; the window content is not changed
                return (P) webWindow.getEnclosedPage();
            }
        }

        printContentIfNecessary(webResponse);
        loadWebResponseInto(webResponse, webWindow);

        // start execution here
        // note: we have to do this also if the server reports an error!
        //       e.g. if the server returns a 404 error page that includes javascript
        if (scriptEngine_ != null) {
            scriptEngine_.registerWindowAndMaybeStartEventLoop(webWindow);
        }

        // check and report problems if needed
        throwFailingHttpStatusCodeExceptionIfNecessary(webResponse);
        return (P) webWindow.getEnclosedPage();
    }

    /**
     * Convenient method to build a URL and load it into the current WebWindow as it would be done
     * by {@link #getPage(WebWindow, WebRequest)}.
     * @param url the URL of the new content; in contrast to real browsers plain file url's are not supported.
     *        You have to use the 'file', 'data', 'blob', 'http' or 'https' protocol.
     * @param <P> the page type
     * @return the new page
     * @throws FailingHttpStatusCodeException if the server returns a failing status code AND the property
     *         {@link WebClientOptions#setThrowExceptionOnFailingStatusCode(boolean)} is set to true.
     * @throws IOException if an IO problem occurs
     * @throws MalformedURLException if no URL can be created from the provided string
     */
    public <P extends Page> P getPage(final String url) throws IOException, FailingHttpStatusCodeException,
        MalformedURLException {
        return getPage(UrlUtils.toUrlUnsafe(url));
    }

    /**
     * Convenient method to load a URL into the current top WebWindow as it would be done
     * by {@link #getPage(WebWindow, WebRequest)}.
     * @param url the URL of the new content; in contrast to real browsers plain file url's are not supported.
     *        You have to use the 'file', 'data', 'blob', 'http' or 'https' protocol.
     * @param <P> the page type
     * @return the new page
     * @throws FailingHttpStatusCodeException if the server returns a failing status code AND the property
     *         {@link WebClientOptions#setThrowExceptionOnFailingStatusCode(boolean)} is set to true.
     * @throws IOException if an IO problem occurs
     */
    public <P extends Page> P getPage(final URL url) throws IOException, FailingHttpStatusCodeException {
        final WebRequest request = new WebRequest(url, getBrowserVersion().getHtmlAcceptHeader(),
                                                          getBrowserVersion().getAcceptEncodingHeader());
        request.setCharset(UTF_8);
        return getPage(getCurrentWindow().getTopWindow(), request);
    }

    /**
     * Convenient method to load a web request into the current top WebWindow.
     * @param request the request parameters
     * @param <P> the page type
     * @return the new page
     * @throws FailingHttpStatusCodeException if the server returns a failing status code AND the property
     *         {@link WebClientOptions#setThrowExceptionOnFailingStatusCode(boolean)} is set to true.
     * @throws IOException if an IO problem occurs
     * @see #getPage(WebWindow,WebRequest)
     */
    public <P extends Page> P getPage(final WebRequest request) throws IOException,
        FailingHttpStatusCodeException {
        return getPage(getCurrentWindow().getTopWindow(), request);
    }

    /**
     * <p>Creates a page based on the specified response and inserts it into the specified window. All page
     * initialization and event notification is handled here.</p>
     *
     * <p>Note that if the page created is an attachment page, and an {@link AttachmentHandler} has been
     * registered with this client, the page is <b>not</b> loaded into the specified window; in this case,
     * the page is loaded into a new window, and attachment handling is delegated to the registered
     * <code>AttachmentHandler</code>.</p>
     *
     * @param webResponse the response that will be used to create the new page
     * @param webWindow the window that the new page will be placed within
     * @throws IOException if an IO error occurs
     * @throws FailingHttpStatusCodeException if the server returns a failing status code AND the property
     *         {@link WebClientOptions#setThrowExceptionOnFailingStatusCode(boolean)} is set to true
     * @return the newly created page
     * @see #setAttachmentHandler(AttachmentHandler)
     */
    public Page loadWebResponseInto(final WebResponse webResponse, final WebWindow webWindow)
        throws IOException, FailingHttpStatusCodeException {
        return loadWebResponseInto(webResponse, webWindow, null);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * <p>Creates a page based on the specified response and inserts it into the specified window. All page
     * initialization and event notification is handled here.</p>
     *
     * <p>Note that if the page created is an attachment page, and an {@link AttachmentHandler} has been
     * registered with this client, the page is <b>not</b> loaded into the specified window; in this case,
     * the page is loaded into a new window, and attachment handling is delegated to the registered
     * <code>AttachmentHandler</code>.</p>
     *
     * @param webResponse the response that will be used to create the new page
     * @param webWindow the window that the new page will be placed within
     * @param forceAttachmentWithFilename if not {@code null}, handle this as an attachment with the specified name
     *        or if an empty string ("") use the filename provided in the response
     * @throws IOException if an IO error occurs
     * @throws FailingHttpStatusCodeException if the server returns a failing status code AND the property
     *         {@link WebClientOptions#setThrowExceptionOnFailingStatusCode(boolean)} is set to true
     * @return the newly created page
     * @see #setAttachmentHandler(AttachmentHandler)
     */
    public Page loadWebResponseInto(final WebResponse webResponse, final WebWindow webWindow,
            final String forceAttachmentWithFilename)
            throws IOException, FailingHttpStatusCodeException {
        return loadWebResponseInto(webResponse, webWindow, forceAttachmentWithFilename, null);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Loads about:blank into the given frame window and marks the content as denied
     * (e.g. if the url of the frame is blocked by the frame-src directive of the
     * Content-Security-Policy). Like for a page denied by frame-ancestors or X-Frame-Options,
     * the content of the frame is not accessible and the load event is fired.
     *
     * @param frameWindow the frame window
     * @param pageDenied the reason the page is denied
     * @throws IOException if an IO error occurs
     */
    public void loadDeniedPageInto(final FrameWindow frameWindow, final PageDenied pageDenied)
            throws IOException {
        final WebResponse aboutBlank = loadWebResponse(WebRequest.newAboutBlankRequest());
        loadWebResponseInto(aboutBlank, frameWindow, null, pageDenied);
        if (scriptEngine_ != null) {
            scriptEngine_.registerWindowAndMaybeStartEventLoop(frameWindow);
        }
    }

    private Page loadWebResponseInto(final WebResponse webResponse, final WebWindow webWindow,
            final String forceAttachmentWithFilename, final PageDenied forcedPageDenied)
            throws IOException, FailingHttpStatusCodeException {
        WebAssert.notNull("webResponse", webResponse);
        WebAssert.notNull("webWindow", webWindow);

        if (webResponse.getStatusCode() == HttpStatus.NO_CONTENT_204) {
            return webWindow.getEnclosedPage();
        }

        if (webStartHandler_ != null && "application/x-java-jnlp-file".equals(webResponse.getContentType())) {
            webStartHandler_.handleJnlpResponse(webResponse);
            return webWindow.getEnclosedPage();
        }

        if (attachmentHandler_ != null
                && (forceAttachmentWithFilename != null || attachmentHandler_.isAttachment(webResponse))) {

            // check content disposition header for nothing provided
            String filename = forceAttachmentWithFilename;
            if (StringUtils.isEmptyOrNull(filename)) {
                filename = Attachment.getSuggestedFilenameFrom(webResponse.getContentDisposition());
            }
            if (StringUtils.isEmptyOrNull(filename)) {
                filename = null;
            }

            if (attachmentHandler_.handleAttachment(webResponse, filename)) {
                // the handling is done by the attachment handler;
                // do not open a new window
                return webWindow.getEnclosedPage();
            }

            final WebWindow w = openWindow(null, null, webWindow);
            final Page page = pageCreator_.createPage(webResponse, w);
            attachmentHandler_.handleAttachment(page, filename);
            return page;
        }

        final Page oldPage = webWindow.getEnclosedPage();
        if (oldPage != null) {
            // Remove the old page before create new one.
            oldPage.cleanUp();
        }

        Page newPage = null;
        FrameWindow.PageDenied pageDenied = PageDenied.NONE;
        if (windows_.contains(webWindow)) {
            if (forcedPageDenied != null) {
                pageDenied = forcedPageDenied;
            }
            else if (webWindow instanceof FrameWindow window) {
                pageDenied = getPageDenied(webResponse, window);
            }

            if (pageDenied == PageDenied.NONE) {
                newPage = pageCreator_.createPage(webResponse, webWindow);
            }
            else {
                try {
                    final WebResponse aboutBlank = loadWebResponse(WebRequest.newAboutBlankRequest());
                    newPage = pageCreator_.createPage(aboutBlank, webWindow);
                    // TODO - maybe we have to attach to original request/response to the page

                    ((FrameWindow) webWindow).setPageDenied(pageDenied);
                }
                catch (final IOException ignored) {
                    // ignore
                }
            }

            if (windows_.contains(webWindow)) {
                fireWindowContentChanged(new WebWindowEvent(webWindow, WebWindowEvent.CHANGE, oldPage, newPage));

                // The page being loaded may already have been replaced by another page via JavaScript code.
                if (webWindow.getEnclosedPage() == newPage) {
                    newPage.initialize();
                    // hack: onload should be fired the same way for all type of pages
                    // here is a hack to handle non HTML pages
                    if (isJavaScriptEnabled()
                            && webWindow instanceof FrameWindow fw && !newPage.isHtmlPage()) {
                        final BaseFrameElement frame = fw.getFrameElement();
                        if (frame.hasEventHandlers("onload")) {
                            if (LOG.isDebugEnabled()) {
                                LOG.debug("Executing onload handler for " + frame);
                            }
                            final Event event = new Event(frame, Event.TYPE_LOAD);
                            ((Node) frame.getScriptableObject()).executeEventLocally(event);
                        }
                    }
                }
            }
        }
        return newPage;
    }

    /**
     * Checks if the given response is allowed to be shown in the given frame window.
     * Like in the browsers
     * <ul>
     *   <li>the frame-ancestors directives of all Content-Security-Policy headers
     *       (each header may contain a comma separated list of policies) have to allow
     *       all ancestors of the frame (up to the top window)</li>
     *   <li>the X-Frame-Options header is ignored if one of the policies contains
     *       a frame-ancestors directive</li>
     *   <li>X-Frame-Options SAMEORIGIN requires all ancestors to be same origin
     *       with the response; unknown values (e.g. ALLOW-FROM) are ignored</li>
     * </ul>
     *
     * @param webResponse the response to check
     * @param window the frame window the response should be loaded into
     * @return the reason the page is denied or {@link PageDenied#NONE}
     * @throws MalformedURLException if an URL is invalid
     */
    private static PageDenied getPageDenied(final WebResponse webResponse, final FrameWindow window)
            throws MalformedURLException {
        final URL url = webResponse.getWebRequest().getUrl();

        final boolean cspEnabled = window.getWebClient().getOptions().isContentSecurityPolicyEnabled();
        final List<Policy> policies = new ArrayList<>();
        final Set<String> xFrameOptions = new LinkedHashSet<>();
        for (final NameValuePair header : webResponse.getResponseHeaders()) {
            final String value = header.getValue();
            if (StringUtils.isBlank(value)) {
                continue;
            }

            if (cspEnabled && HttpHeader.CONTENT_SECURIRY_POLICY.equalsIgnoreCase(header.getName())) {
                policies.addAll(Policy.parseSerializedCSPList(value,
                        Policy.PolicyListErrorConsumer.ignored).getPolicies());
            }
            else if (HttpHeader.X_FRAME_OPTIONS.equalsIgnoreCase(header.getName())) {
                for (final String option : value.split(",")) {
                    final String trimmed = option.trim().toLowerCase(Locale.ROOT);
                    if (!trimmed.isEmpty()) {
                        xFrameOptions.add(trimmed);
                    }
                }
            }
        }

        final List<URL> ancestors = getFrameAncestorUrls(window);

        boolean hasFrameAncestors = false;
        for (final Policy policy : policies) {
            if (policy.frameAncestors().isPresent()) {
                hasFrameAncestors = true;
                break;
            }
        }

        if (hasFrameAncestors) {
            final String origin = UrlUtils.getUrlWithoutPathRefQuery(url).toExternalForm();
            final PolicyList policyList = new PolicyList(policies);
            for (final URL ancestor : ancestors) {
                final String ancestorOrigin = UrlUtils.getUrlWithoutPathRefQuery(ancestor).toExternalForm();
                if (!policyList.allowsFrameAncestor(URI.parseURI(ancestorOrigin), URI.parseURI(origin))) {
                    if (LOG.isWarnEnabled()) {
                        LOG.warn("Load denied by Content-Security-Policy: '" + policyList + "' - '"
                                + url + "' does not permit framing by '" + ancestorOrigin + "'.");
                    }

                    final ContentSecurityPolicyViolationListener listener =
                            window.getWebClient().getContentSecurityPolicyViolationListener();
                    if (listener != null) {
                        final ContentSecurityPolicyViolation violation = new ContentSecurityPolicyViolation(
                                url.toExternalForm(), ancestorOrigin, "frame-ancestors", policyList.toString(),
                                "", "", 0, 0, webResponse.getStatusCode(), false);
                        listener.violation(window.getEnclosingPage(), violation);
                    }
                    return PageDenied.BY_CONTENT_SECURIRY_POLICY;
                }
            }

            // X-Frame-Options is ignored if there is a frame-ancestors directive
            return PageDenied.NONE;
        }

        if (xFrameOptions.isEmpty()) {
            return PageDenied.NONE;
        }

        if (xFrameOptions.size() > 1) {
            // conflicting values
            if (xFrameOptions.contains("deny")
                    || xFrameOptions.contains("sameorigin")
                    || xFrameOptions.contains("allowall")) {
                return logXFrameOptionsDenied(url, xFrameOptions);
            }
            return PageDenied.NONE;
        }

        final String xFrameOption = xFrameOptions.iterator().next();
        if ("deny".equals(xFrameOption)) {
            return logXFrameOptionsDenied(url, xFrameOptions);
        }
        if ("sameorigin".equals(xFrameOption)) {
            for (final URL ancestor : ancestors) {
                if (!UrlUtils.isSameOrigin(ancestor, url)) {
                    return logXFrameOptionsDenied(url, xFrameOptions);
                }
            }
        }
        return PageDenied.NONE;
    }

    private static PageDenied logXFrameOptionsDenied(final URL url, final Set<String> xFrameOptions) {
        if (LOG.isWarnEnabled()) {
            LOG.warn("Load denied by X-Frame-Options: " + xFrameOptions + " - '"
                    + url + "' does not permit framing.");
        }
        return PageDenied.BY_X_FRAME_OPTIONS;
    }

    /**
     * Returns the urls of all ancestors of the given frame window (starting with the
     * page containing the frame up to the page of the top window) used as origin when
     * checking the frame-ancestors directive or the X-Frame-Options header.
     *
     * @param window the frame window
     * @return the urls
     */
    private static List<URL> getFrameAncestorUrls(final FrameWindow window) {
        final List<URL> urls = new ArrayList<>();
        WebWindow current = window;
        while (current instanceof FrameWindow frameWindow) {
            final Page page = frameWindow.getEnclosingPage();
            urls.add(getFrameAncestorUrl(page));
            current = page.getEnclosingWindow();
        }
        return urls;
    }

    /**
     * Returns the url of the given page used as origin when checking the frame-ancestors
     * directive of a content security policy. Like in the browsers, an about:blank (or about:srcdoc)
     * frame inherits the origin of its parent.
     *
     * @param page the page containing the frame
     * @return the url
     */
    private static URL getFrameAncestorUrl(final Page page) {
        Page current = page;
        URL url = current.getUrl();
        while ((UrlUtils.ABOUT_BLANK.equals(url.toExternalForm())
                    || UrlUtils.ABOUT_SRCDOC.equals(url.toExternalForm()))
                && current.getEnclosingWindow() instanceof FrameWindow frameWindow) {
            current = frameWindow.getEnclosingPage();
            url = current.getUrl();
        }
        return url;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     *
     * <p>Logs the response's content if its status code indicates a request failure and
     * {@link WebClientOptions#isPrintContentOnFailingStatusCode()} returns {@code true}.
     * </p>
     *
     * @param webResponse the response whose content may be logged
     */
    public void printContentIfNecessary(final WebResponse webResponse) {
        if (getOptions().isPrintContentOnFailingStatusCode()
                && !webResponse.isSuccess() && LOG.isInfoEnabled()) {
            final String contentType = webResponse.getContentType();
            LOG.info("statusCode=[" + webResponse.getStatusCode() + "] contentType=[" + contentType + "]");
            LOG.info(webResponse.getContentAsString());
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     *
     * <p>Throws a {@link FailingHttpStatusCodeException} if the request's status code indicates a request
     * failure and {@link WebClientOptions#isThrowExceptionOnFailingStatusCode()} returns {@code true}.
     * </p>
     *
     * @param webResponse the response which may trigger a {@link FailingHttpStatusCodeException}
     */
    public void throwFailingHttpStatusCodeExceptionIfNecessary(final WebResponse webResponse) {
        if (getOptions().isThrowExceptionOnFailingStatusCode() && !webResponse.isSuccessOrUseProxyOrNotModified()) {
            throw new FailingHttpStatusCodeException(webResponse);
        }
    }

    /**
     * Adds a header which will be sent with EVERY request from this client.
     * This list is empty per default; use this to add specific headers for your
     * case.
     * @param name the name of the header to add
     * @param value the value of the header to add
     * @see #removeRequestHeader(String)
     */
    public void addRequestHeader(final String name, final String value) {
        if (HttpHeader.COOKIE_LC.equalsIgnoreCase(name)) {
            throw new IllegalArgumentException("Do not add 'Cookie' header, use .getCookieManager() instead");
        }
        requestHeaders_.put(name, value);
    }

    /**
     * Removes a header from being sent with EVERY request from this client.
     * This list is empty per default; use this method to remove specific headers
     * your have added using {{@link #addRequestHeader(String, String)} before.<br>
     * You can't use this to avoid sending standard headers like "Accept-Language"
     * or "Sec-Fetch-Dest".
     * @param name the name of the header to remove
     * @see #addRequestHeader
     */
    public void removeRequestHeader(final String name) {
        requestHeaders_.remove(name);
    }

    /**
     * Sets the credentials provider that will provide authentication information when
     * trying to access protected information on a web server. This information is
     * required when the server is using Basic HTTP authentication, NTLM authentication,
     * or Digest authentication.
     * @param credentialsProvider the new credentials provider to use to authenticate
     */
    public void setCredentialsProvider(final CredentialsStore credentialsProvider) {
        WebAssert.notNull("credentialsProvider", credentialsProvider);
        credentialsProvider_ = credentialsProvider;
    }

    /**
     * Returns the credentials provider for this client instance. By default, this
     * method returns an instance of {@link DefaultCredentialsProvider}.
     * @return the credentials provider for this client instance
     */
    public CredentialsStore getCredentialsProvider() {
        return credentialsProvider_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the lock held while scripts are running (including the event handlers and the timers).
     * There is one lock for all pages of this client: the scripts of a page can run code in
     * the pages of other windows (frames, opener, opened windows); with one lock per page two
     * threads could lock the pages in a different order and block each other.
     *
     * @return the lock
     * @see SgmlPage#getScriptLock()
     */
    public Object getScriptLock() {
        return scriptLock_;
    }

    /**
     * This method is intended for testing only - use at your own risk.
     * @return the current JavaScript engine (never {@code null})
     */
    public AbstractJavaScriptEngine<?> getJavaScriptEngine() {
        return scriptEngine_;
    }

    /**
     * This method is intended for testing only - use at your own risk.
     *
     * @param engine the new script engine to use
     */
    public void setJavaScriptEngine(final AbstractJavaScriptEngine<?> engine) {
        if (engine == null) {
            throw new IllegalArgumentException("Can't set JavaScriptEngine to null");
        }
        scriptEngine_ = engine;
    }

    /**
     * Returns the cookie manager used by this web client.
     * @return the cookie manager used by this web client
     */
    public CookieManager getCookieManager() {
        return cookieManager_;
    }

    /**
     * Sets the cookie manager used by this web client.
     * @param cookieManager the cookie manager used by this web client
     */
    public void setCookieManager(final CookieManager cookieManager) {
        WebAssert.notNull("cookieManager", cookieManager);
        cookieManager_ = cookieManager;
    }

    /**
     * Sets the alert handler for this webclient.
     * @param alertHandler the new alerthandler or null if none is specified
     */
    public void setAlertHandler(final AlertHandler alertHandler) {
        alertHandler_ = alertHandler;
    }

    /**
     * Returns the alert handler for this webclient.
     * @return the alert handler or null if one hasn't been set
     */
    public AlertHandler getAlertHandler() {
        return alertHandler_;
    }

    /**
     * Sets the listener informed about violations of the Content-Security-Policy of the pages.
     * @param listener the new listener or null if none is specified
     * @see ContentSecurityPolicyViolationListener
     */
    public void setContentSecurityPolicyViolationListener(final ContentSecurityPolicyViolationListener listener) {
        contentSecurityPolicyViolationListener_ = listener;
    }

    /**
     * Returns the listener informed about violations of the Content-Security-Policy of the pages.
     * @return the listener or null if one hasn't been set
     */
    public ContentSecurityPolicyViolationListener getContentSecurityPolicyViolationListener() {
        return contentSecurityPolicyViolationListener_;
    }

    /**
     * Sets the handler that will be executed when the JavaScript method Window.confirm() is called.
     * @param handler the new handler or null if no handler is to be used
     */
    public void setConfirmHandler(final ConfirmHandler handler) {
        confirmHandler_ = handler;
    }

    /**
     * Returns the confirm handler.
     * @return the confirm handler or null if one hasn't been set
     */
    public ConfirmHandler getConfirmHandler() {
        return confirmHandler_;
    }

    /**
     * Sets the handler that will be executed when the JavaScript method Window.prompt() is called.
     * @param handler the new handler or null if no handler is to be used
     */
    public void setPromptHandler(final PromptHandler handler) {
        promptHandler_ = handler;
    }

    /**
     * Returns the prompt handler.
     * @return the prompt handler or null if one hasn't been set
     */
    public PromptHandler getPromptHandler() {
        return promptHandler_;
    }

    /**
     * Sets the status handler for this webclient.
     * @param statusHandler the new status handler or null if none is specified
     */
    public void setStatusHandler(final StatusHandler statusHandler) {
        statusHandler_ = statusHandler;
    }

    /**
     * Returns the status handler for this {@link WebClient}.
     * @return the status handler or null if one hasn't been set
     */
    public StatusHandler getStatusHandler() {
        return statusHandler_;
    }

    /**
     * Returns the executor for this {@link WebClient}.
     * @return the executor
     */
    @SuppressWarnings("PMD.CloseResource") // the executor is shut down in close()
    public Executor getExecutor() {
        synchronized (executorLock_) {
            if (executor_ == null) {
                final ThreadPoolExecutor threadPoolExecutor = (ThreadPoolExecutor) Executors.newCachedThreadPool();
                threadPoolExecutor.setThreadFactory(new ThreadNamingFactory(threadPoolExecutor.getThreadFactory()));
                // threadPoolExecutor.prestartAllCoreThreads();
                executor_ = threadPoolExecutor;
            }

            return executor_;
        }
    }

    /**
     * Changes the ExecutorService for this {@link WebClient}.
     * You have to call this before the first use of the executor, otherwise
     * an IllegalStateExceptions is thrown.
     * @param executor the new Executor.
     */
    public void setExecutor(final ExecutorService executor) {
        synchronized (executorLock_) {
            if (executor_ != null) {
                throw new IllegalStateException("Can't change the executor after first use.");
            }

            executor_ = executor;
        }
    }

    /**
     * Sets the javascript error listener for this {@link WebClient}.
     * When setting to null, the {@link DefaultJavaScriptErrorListener} is used.
     * @param javaScriptErrorListener the new JavaScriptErrorListener or null if none is specified
     */
    public void setJavaScriptErrorListener(final JavaScriptErrorListener javaScriptErrorListener) {
        if (javaScriptErrorListener == null) {
            javaScriptErrorListener_ = new DefaultJavaScriptErrorListener();
        }
        else {
            javaScriptErrorListener_ = javaScriptErrorListener;
        }
    }

    /**
     * Returns the javascript error listener for this {@link WebClient}.
     * @return the javascript error listener or null if one hasn't been set
     */
    public JavaScriptErrorListener getJavaScriptErrorListener() {
        return javaScriptErrorListener_;
    }

    /**
     * Returns the current browser version.
     * @return the current browser version
     */
    public BrowserVersion getBrowserVersion() {
        return browserVersion_;
    }

    /**
     * Returns the "current" window for this client. This window (or its top window) will be used
     * when <code>getPage(...)</code> is called without specifying a window.
     * @return the "current" window for this client
     */
    public WebWindow getCurrentWindow() {
        return currentWindow_;
    }

    /**
     * Sets the "current" window for this client. This is the window that will be used when
     * <code>getPage(...)</code> is called without specifying a window.
     * @param window the new "current" window for this client
     */
    public void setCurrentWindow(final WebWindow window) {
        WebAssert.notNull("window", window);
        if (currentWindow_ == window) {
            return;
        }
        // onBlur event is triggered for focused element of old current window
        if (currentWindow_ != null && !currentWindow_.isClosed()) {
            final Page enclosedPage = currentWindow_.getEnclosedPage();
            if (enclosedPage != null && enclosedPage.isHtmlPage()) {
                final DomElement focusedElement = ((HtmlPage) enclosedPage).getFocusedElement();
                if (focusedElement != null && isJavaScriptEnabled()) {
                    focusedElement.fireEvent(new FocusEvent(focusedElement, Event.TYPE_BLUR, null));
                }
            }
        }
        currentWindow_ = window;

        // when marking an iframe window as current we have no need to move the focus
        final boolean isIFrame = currentWindow_ instanceof FrameWindow fw
                && fw.getFrameElement() instanceof HtmlInlineFrame;
        if (!isIFrame) {
            //1. activeElement becomes focused element for new current window
            //2. onFocus event is triggered for focusedElement of new current window
            final Page enclosedPage = currentWindow_.getEnclosedPage();
            if (enclosedPage != null && enclosedPage.isHtmlPage()) {
                final HtmlPage enclosedHtmlPage = (HtmlPage) enclosedPage;
                final HtmlElement activeElement = enclosedHtmlPage.getActiveElement();
                if (activeElement != null) {
                    enclosedHtmlPage.setFocusedElement(activeElement, true);
                }
            }
        }
    }

    /**
     * Returns the blob URL store for this client.
     * @return the {@link BlobUrlStore} for this client
     */
    public BlobUrlStore getBlobUrlStore() {
        return blobUrlStore_;
    }

    /**
     * Adds a listener for {@link WebWindowEvent}s. All events from all windows associated with this
     * client will be sent to the specified listener.
     * @param listener a listener
     */
    public void addWebWindowListener(final WebWindowListener listener) {
        WebAssert.notNull("listener", listener);
        webWindowListeners_.add(listener);
    }

    /**
     * Removes a listener for {@link WebWindowEvent}s.
     * @param listener a listener
     */
    public void removeWebWindowListener(final WebWindowListener listener) {
        WebAssert.notNull("listener", listener);
        webWindowListeners_.remove(listener);
    }

    private void fireWindowContentChanged(final WebWindowEvent event) {
        if (currentWindowTracker_ != null) {
            currentWindowTracker_.webWindowContentChanged(event);
        }
        for (final WebWindowListener listener : new ArrayList<>(webWindowListeners_)) {
            listener.webWindowContentChanged(event);
        }

        blobUrlStore_.removeForPage(event.getOldPage());
    }

    private void fireWindowOpened(final WebWindowEvent event) {
        if (currentWindowTracker_ != null) {
            currentWindowTracker_.webWindowOpened(event);
        }
        for (final WebWindowListener listener : new ArrayList<>(webWindowListeners_)) {
            listener.webWindowOpened(event);
        }
    }

    private void fireWindowClosed(final WebWindowEvent event) {
        if (currentWindowTracker_ != null) {
            currentWindowTracker_.webWindowClosed(event);
        }

        for (final WebWindowListener listener : new ArrayList<>(webWindowListeners_)) {
            listener.webWindowClosed(event);
        }

        blobUrlStore_.removeForPage(event.getOldPage());

        // to open a new top level window if all others are gone
        if (currentWindowTracker_ != null) {
            currentWindowTracker_.afterWebWindowClosedListenersProcessed(event);
        }
    }

    /**
     * Open a new window with the specified name. If the URL is non-null then attempt to load
     * a page from that location and put it in the new window.
     *
     * @param url the URL to load content from or null if no content is to be loaded
     * @param windowName the name of the new window
     * @return the new window
     */
    public WebWindow openWindow(final URL url, final String windowName) {
        WebAssert.notNull("windowName", windowName);
        return openWindow(url, windowName, getCurrentWindow());
    }

    /**
     * Open a new window with the specified name. If the URL is non-null then attempt to load
     * a page from that location and put it in the new window.
     *
     * @param url the URL to load content from or null if no content is to be loaded
     * @param windowName the name of the new window
     * @param opener the web window that is calling openWindow
     * @return the new window
     */
    public WebWindow openWindow(final URL url, final String windowName, final WebWindow opener) {
        return openWindow(url, windowName, opener, false, false);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Open a new window with the specified name. If the URL is non-null then attempt to load
     * a page from that location and put it in the new window.
     *
     * @param url the URL to load content from or null if no content is to be loaded
     * @param windowName the name of the new window
     * @param opener the web window that is calling openWindow
     * @param noOpener if true and a new window is opened, the scripts of this window have no access to the opener
     * @param noReferrer if true the request has no referrer
     * @return the new window
     */
    public WebWindow openWindow(final URL url, final String windowName, final WebWindow opener,
            final boolean noOpener, final boolean noReferrer) {
        final boolean hideOpener = noOpener
                && (StringUtils.isEmptyOrNull(windowName) || findTargetWindow(opener, windowName) == null);
        final WebWindow window = openTargetWindow(opener, windowName, TARGET_BLANK);
        if (hideOpener && window instanceof TopLevelWindow topLevelWindow) {
            topLevelWindow.setNoOpener(true);
        }
        else {
            // a new auxiliary browsing context gets a copy of the opener's session storage
            getStorageHolder().copySessionStorage(opener, window);
        }
        if (url == null) {
            initializeEmptyWindow(window, window.getEnclosedPage());
        }
        else {
            try {
                final WebRequest request = new WebRequest(url, getBrowserVersion().getHtmlAcceptHeader(),
                                                                getBrowserVersion().getAcceptEncodingHeader());
                request.setCharset(UTF_8);

                final Page openerPage = opener.getEnclosedPage();
                if (!noReferrer && openerPage != null && openerPage.getUrl() != null) {
                    request.setRefererHeader(openerPage.getUrl());
                    if (openerPage instanceof HtmlPage openerHtmlPage) {
                        request.setReferrerPolicy(openerHtmlPage.getReferrerPolicy());
                    }
                }
                getPage(window, request);
            }
            catch (final IOException e) {
                LOG.error("Error loading content into window", e);
            }
        }
        return window;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Open the window with the specified name. The name may be a special
     * target name of _self, _parent, _top, or _blank. An empty or null
     * name is set to the default. The special target names are relative to
     * the opener window.
     *
     * @param opener the web window that is calling openWindow
     * @param windowName the name of the new window
     * @param defaultName the default target if no name is given
     * @return the new window
     */
    public WebWindow openTargetWindow(
            final WebWindow opener, final String windowName, final String defaultName) {

        WebAssert.notNull("opener", opener);
        WebAssert.notNull("defaultName", defaultName);

        String windowToOpen = windowName;
        if (windowToOpen == null || windowToOpen.isEmpty()) {
            windowToOpen = defaultName;
        }

        WebWindow webWindow = resolveWindow(opener, windowToOpen, true);

        if (webWindow == null) {
            if (TARGET_BLANK.equals(windowToOpen)) {
                windowToOpen = "";
            }
            webWindow = new TopLevelWindow(windowToOpen, this);
        }

        if (webWindow instanceof TopLevelWindow window && webWindow != opener.getTopWindow()) {
            window.setOpener(opener);
        }

        return webWindow;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the existing window for the given target name (e.g. a frame or a window opened before);
     * the name may be a special target name of _self, _parent or _top (relative to the opener window).
     * Unlike {@link #openTargetWindow(WebWindow, String, String)} no new window is created.
     *
     * @param opener the web window that is looking for the target
     * @param name the target name
     * @return the window or {@code null} if there is no window with this name
     */
    public WebWindow findTargetWindow(final WebWindow opener, final String name) {
        return resolveWindow(opener, name, false);
    }

    private WebWindow resolveWindow(final WebWindow opener, final String name, final boolean loadsContent) {
        if (name == null || name.isEmpty() || TARGET_SELF.equals(name)) {
            return opener;
        }

        if (TARGET_PARENT.equals(name)) {
            return opener.getParentWindow();
        }

        if (TARGET_TOP.equals(name)) {
            return opener.getTopWindow();
        }

        if (TARGET_BLANK.equals(name)) {
            return null;
        }

        // first search for frame windows inside our window hierarchy
        WebWindow window = opener;
        while (true) {
            final Page page = window.getEnclosedPage();
            if (page != null && page.isHtmlPage()) {
                try {
                    final FrameWindow frame = ((HtmlPage) page).getFrameByName(name);
                    final HtmlUnitScriptable scriptable = frame.getFrameElement().getScriptableObject();
                    if (loadsContent && scriptable instanceof HTMLIFrameElement element) {
                        element.onRefresh();
                    }
                    return frame;
                }
                catch (final ElementNotFoundException expected) {
                    // Fall through
                }
            }

            if (window == window.getParentWindow()) {
                // TODO: should getParentWindow() return null on top windows?
                break;
            }
            window = window.getParentWindow();
        }

        try {
            return getWebWindowByName(name);
        }
        catch (final WebWindowNotFoundException expected) {
            // Fall through - a new window will be created below
        }
        return null;
    }

    /**
     * <p><span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span></p>
     *
     * Opens a new dialog window.
     * @param url the URL of the document to load and display
     * @param opener the web window that is opening the dialog
     * @param dialogArguments the object to make available inside the dialog via <code>window.dialogArguments</code>
     * @return the new dialog window
     * @throws IOException if there is an IO error
     */
    public DialogWindow openDialogWindow(final URL url, final WebWindow opener, final Object dialogArguments)
        throws IOException {

        WebAssert.notNull("url", url);
        WebAssert.notNull("opener", opener);

        final DialogWindow window = new DialogWindow(this, dialogArguments);

        final HtmlPage openerPage = (HtmlPage) opener.getEnclosedPage();
        final WebRequest request = new WebRequest(url, getBrowserVersion().getHtmlAcceptHeader(),
                                                        getBrowserVersion().getAcceptEncodingHeader());
        request.setCharset(UTF_8);

        if (openerPage != null) {
            request.setRefererHeader(openerPage.getUrl());
            request.setReferrerPolicy(openerPage.getReferrerPolicy());
        }

        getPage(window, request);

        return window;
    }

    /**
     * Sets the object that will be used to create pages. Set this if you want
     * to customize the type of page that is returned for a given content type.
     *
     * @param pageCreator the new page creator
     */
    public void setPageCreator(final PageCreator pageCreator) {
        WebAssert.notNull("pageCreator", pageCreator);
        pageCreator_ = pageCreator;
    }

    /**
     * Returns the current page creator.
     *
     * @return the page creator
     */
    public PageCreator getPageCreator() {
        return pageCreator_;
    }

    /**
     * Returns the first {@link WebWindow} that matches the specified name.
     *
     * @param name the name to search for
     * @return the {@link WebWindow} with the specified name
     * @throws WebWindowNotFoundException if the {@link WebWindow} can't be found
     * @see #getWebWindows()
     * @see #getTopLevelWindows()
     */
    public WebWindow getWebWindowByName(final String name) throws WebWindowNotFoundException {
        WebAssert.notNull("name", name);

        for (final WebWindow webWindow : windows_) {
            if (name.equals(webWindow.getName())) {
                return webWindow;
            }
        }

        throw new WebWindowNotFoundException(name);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Initializes a new web window for JavaScript.
     * @param webWindow the new WebWindow
     * @param page the page that will become the enclosing page
     */
    public void initialize(final WebWindow webWindow, final Page page) {
        WebAssert.notNull("webWindow", webWindow);

        if (isJavaScriptEngineEnabled()) {
            scriptEngine_.initialize(webWindow, page);
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Initializes a new empty window for JavaScript.
     *
     * @param webWindow the new WebWindow
     * @param page the page that will become the enclosing page
     */
    public void initializeEmptyWindow(final WebWindow webWindow, final Page page) {
        WebAssert.notNull("webWindow", webWindow);

        if (isJavaScriptEngineEnabled()) {
            initialize(webWindow, page);
            ((Window) webWindow.getScriptableObject()).initialize();
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Adds a new window to the list of available windows.
     *
     * @param webWindow the new WebWindow
     */
    public void registerWebWindow(final WebWindow webWindow) {
        WebAssert.notNull("webWindow", webWindow);
        if (windows_.add(webWindow)) {
            fireWindowOpened(new WebWindowEvent(webWindow, WebWindowEvent.OPEN, webWindow.getEnclosedPage(), null));
        }
        // register JobManager here but don't deregister in deregisterWebWindow as it can live longer
        jobManagers_.add(new WeakReference<>(webWindow.getJobManager()));
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Removes a window from the list of available windows.
     *
     * @param webWindow the window to remove
     */
    public void deregisterWebWindow(final WebWindow webWindow) {
        WebAssert.notNull("webWindow", webWindow);
        if (windows_.remove(webWindow)) {
            fireWindowClosed(new WebWindowEvent(webWindow, WebWindowEvent.CLOSE, webWindow.getEnclosedPage(), null));
        }
    }

    /**
     * Registers an object and a cleaning action to run when the object
     * becomes phantom reachable. This forwards the call to our static {@link Cleaner}.
     *
     * @param obj   the object to monitor
     * @param action a {@code Runnable} to invoke when the object becomes phantom reachable
     * @return a {@code Cleanable} instance
     */
    public static Cleanable registerCleanerAction(final Object obj, final Runnable action) {
        return CLEANER.register(obj, action);
    }

    /**
     * Expands a relative URL relative to the specified base. In most situations
     * this is the same as <code>new URL(baseUrl, relativeUrl)</code> but
     * there are some cases that URL doesn't handle correctly. See
     * <a href="http://www.faqs.org/rfcs/rfc1808.html">RFC1808</a>
     * regarding Relative Uniform Resource Locators for more information.
     *
     * @param baseUrl the base URL
     * @param relativeUrl the relative URL
     * @return the expansion of the specified base and relative URLs
     * @throws MalformedURLException if an error occurred when creating a URL object
     */
    public static URL expandUrl(final URL baseUrl, final String relativeUrl) throws MalformedURLException {
        final String newUrl = UrlUtils.resolveUrl(baseUrl, relativeUrl);
        return UrlUtils.toUrlUnsafe(newUrl);
    }

    private WebResponse makeWebResponseForDataUrl(final WebRequest webRequest) throws IOException {
        final URL url = webRequest.getUrl();

        final DataURLConnection connection = new DataURLConnection(url);

        final List<NameValuePair> responseHeaders = new ArrayList<>();
        final boolean standardSerialization =
                getBrowserVersion().hasFeature(DATA_URL_MIME_TYPE_STANDARD_SERIALIZATION);
        responseHeaders.add(new NameValuePair(HttpHeader.CONTENT_TYPE_LC,
                connection.getContentType(standardSerialization)));

        if (HttpMethod.HEAD.equals(webRequest.getHttpMethod())) {
            final WebResponseData data = new WebResponseData(200, "OK", responseHeaders);
            return new WebResponse(data, webRequest, 0);
        }

        try (InputStream is = connection.getInputStream()) {
            final DownloadedContent downloadedContent =
                    HttpWebConnection.downloadContent(is,
                            getOptions().getMaxInMemory(),
                            getOptions().getTempFileDirectory());
            final WebResponseData data = new WebResponseData(downloadedContent, 200, "OK", responseHeaders);
            // the request is used for the default charset (e.g. UTF-8 for XMLHttpRequest)
            return new WebResponse(data, webRequest, 0);
        }
    }

    /**
     * Builds the response for the document of an iframe with srcdoc attribute (about:srcdoc);
     * the content is the value of the srcdoc attribute.
     *
     * @param webWindow the window the response is loaded into
     * @param webRequest the request
     * @return the response or {@code null} if the request is not for the srcdoc of a frame
     */
    private static WebResponse makeWebResponseForSrcdoc(final WebWindow webWindow, final WebRequest webRequest) {
        if (webWindow instanceof FrameWindow frameWindow
                && UrlUtils.ABOUT_SRCDOC.equals(webRequest.getUrl().toExternalForm())) {
            final String srcdoc = frameWindow.getFrameElement().getAttributeDirect(BaseFrameElement.SRCDOC_ATTRIBUTE);
            if (DomElement.isAttributeDefined(srcdoc)) {
                return new StringWebResponse(srcdoc, UrlUtils.URL_ABOUT_SRCDOC);
            }
        }
        return null;
    }

    private static WebResponse makeWebResponseForAboutUrl(final WebRequest webRequest) throws MalformedURLException {
        final URL url = webRequest.getUrl();
        if (UrlUtils.ABOUT.equals(url.getProtocol())) {
            if ("blank".equalsIgnoreCase(url.getPath())) {
                if (url.getRef() == null && url.getQuery() == null) {
                    return new StringWebResponse("", UrlUtils.URL_ABOUT_BLANK);
                }
                return new StringWebResponse("", url);
            }
        }

        throw new MalformedURLException(url + " is not supported, only about:blank is supported at the moment.");
    }

    /**
     * Builds a WebResponse for a file URL.
     * This first implementation is basic.
     * It assumes that the file contains an HTML page encoded with the specified encoding.
     * @param webRequest the request
     * @return the web response
     * @throws IOException if an IO problem occurs
     */
    private WebResponse makeWebResponseForFileUrl(final WebRequest webRequest) throws IOException {
        URL cleanUrl = webRequest.getUrl();
        if (cleanUrl.getQuery() != null) {
            // Get rid of the query portion before trying to load the file.
            cleanUrl = UrlUtils.getUrlWithNewQuery(cleanUrl, null);
        }
        if (cleanUrl.getRef() != null) {
            // Get rid of the ref portion before trying to load the file.
            cleanUrl = UrlUtils.getUrlWithNewRef(cleanUrl, null);
        }

        // only the percent encoding has to be decoded; a '+' is part of the file name (this is not form data)
        final byte[] fileUrl = cleanUrl.toExternalForm().getBytes(UTF_8);
        final File file = new File(new String(UrlUtils.decodeDataUrl(fileUrl, false), UTF_8).substring(5));
        if (!file.exists()) {
            // construct 404
            final List<NameValuePair> compiledHeaders = new ArrayList<>();
            compiledHeaders.add(new NameValuePair(HttpHeader.CONTENT_TYPE, MimeType.TEXT_HTML));
            final WebResponseData responseData =
                new WebResponseData(
                        StringUtils
                            .toByteArray("File: " + file.getAbsolutePath(), UTF_8),
                    404, "Not Found", compiledHeaders);
            return new WebResponse(responseData, webRequest, 0);
        }

        // a local file is never stale, the cached one is used until the file is changed
        final String lastModified = HttpUtils.formatDate(new Date(file.lastModified()));
        final Cache.Entry cacheEntry = getCache().getEntry(webRequest);
        if (cacheEntry != null
                && lastModified.equals(cacheEntry.getResponse().getResponseHeaderValue(HttpHeader.LAST_MODIFIED))) {
            return cacheEntry.createResponse(webRequest);
        }

        final String contentType = guessContentType(file);

        final DownloadedContent content = new DownloadedContent.OnFile(file, false);
        final List<NameValuePair> compiledHeaders = new ArrayList<>();
        compiledHeaders.add(new NameValuePair(HttpHeader.CONTENT_TYPE, contentType));
        compiledHeaders.add(new NameValuePair(HttpHeader.LAST_MODIFIED, lastModified));
        final WebResponseData responseData = new WebResponseData(content, 200, "OK", compiledHeaders);
        final WebResponse webResponse = new WebResponse(responseData, webRequest, 0);
        // the date has no milliseconds, another change within the same second is not detected
        if (System.currentTimeMillis() - file.lastModified() > 2_000) {
            getCache().cacheIfPossible(webRequest, webResponse, null);
        }
        return webResponse;
    }

    private WebResponse makeWebResponseForBlobUrl(final WebRequest webRequest) throws IOException {
        final Blob fileOrBlob = blobUrlStore_.resolve(webRequest.getUrl().toString());
        if (fileOrBlob == null) {
            throw new FileNotFoundException("No entry for '" + webRequest.getUrl() + "' in the BlobUrlStore.");
        }

        final List<NameValuePair> headers = new ArrayList<>();
        final String type = fileOrBlob.getType();
        if (!StringUtils.isEmptyOrNull(type)) {
            headers.add(new NameValuePair(HttpHeader.CONTENT_TYPE, fileOrBlob.getType()));
        }
        if (fileOrBlob instanceof org.htmlunit.javascript.host.file.File file) {
            final String fileName = file.getName();
            if (!StringUtils.isEmptyOrNull(fileName)) {
                // https://datatracker.ietf.org/doc/html/rfc6266#autoid-10
                headers.add(new NameValuePair(HttpHeader.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\""));
            }
        }

        final DownloadedContent content = new DownloadedContent.InMemory(fileOrBlob.getBytes());
        final WebResponseData responseData = new WebResponseData(content, 200, "OK", headers);
        return new WebResponse(responseData, webRequest, 0);
    }

    /**
     * Tries to guess the content type of the file.<br>
     * This utility could be located in a helper class but we can compare this functionality
     * for instance with the "Helper Applications" settings of Mozilla and therefore see it as a
     * property of the "browser".
     * @param file the file
     * @return "application/octet-stream" if nothing could be guessed
     */
    public String guessContentType(final File file) {
        final String fileName = file.getName();
        final String fileNameLC = fileName.toLowerCase(Locale.ROOT);
        if (fileNameLC.endsWith(".xhtml")) {
            // Java's mime type map returns application/xml in JDK8.
            return MimeType.APPLICATION_XHTML;
        }

        // Java's mime type map does not know these in JDK8.
        if (fileNameLC.endsWith(".js")) {
            return MimeType.TEXT_JAVASCRIPT;
        }

        if (fileNameLC.endsWith(".css")) {
            return MimeType.TEXT_CSS;
        }

        String contentType = null;
        if (!fileNameLC.endsWith(".php")) {
            contentType = URLConnection.guessContentTypeFromName(fileName);
        }
        if (contentType == null) {
            try (InputStream inputStream = new BufferedInputStream(Files.newInputStream(file.toPath()))) {
                contentType = URLConnection.guessContentTypeFromStream(inputStream);
            }
            catch (final IOException ignored) {
                // Ignore silently.
            }
        }
        if (contentType == null) {
            contentType = MimeType.APPLICATION_OCTET_STREAM;
        }
        return contentType;
    }

    private WebResponse makeWebResponseForJavaScriptUrl(final WebWindow webWindow, final URL url,
        final Charset charset) throws FailingHttpStatusCodeException, IOException {

        HtmlPage page = null;
        if (webWindow instanceof FrameWindow frameWindow) {
            page = (HtmlPage) frameWindow.getEnclosedPage();
        }
        else {
            final Page currentPage = webWindow.getEnclosedPage();
            if (currentPage instanceof HtmlPage htmlPage) {
                page = htmlPage;
            }
        }

        if (page == null) {
            page = getPage(webWindow, WebRequest.newAboutBlankRequest());
        }
        final ScriptResult r = page.executeJavaScript(
                JavaScriptURLConnection.decodeScript(url.toExternalForm()), "JavaScript URL", 1);
        if (r.getJavaScriptResult() == null || ScriptResult.isUndefined(r)) {
            // No new WebResponse to produce.
            return webWindow.getEnclosedPage().getWebResponse();
        }

        final String contentString = r.getJavaScriptResult().toString();
        final StringWebResponse response = new StringWebResponse(contentString, charset, url);
        response.setFromJavascript(true);
        return response;
    }

    /**
     * Loads a {@link WebResponse} from the server.
     * @param webRequest the request
     * @throws IOException if an IO problem occurs
     * @return the WebResponse
     */
    public WebResponse loadWebResponse(final WebRequest webRequest) throws IOException {
        final String protocol = webRequest.getUrl().getProtocol();
        return switch (protocol) {
            case UrlUtils.ABOUT -> makeWebResponseForAboutUrl(webRequest);
            case "file" -> makeWebResponseForFileUrl(webRequest);
            case "data" -> makeWebResponseForDataUrl(webRequest);
            case "blob" -> makeWebResponseForBlobUrl(webRequest);
            case "http", "https" -> loadWebResponseFromWebConnection(webRequest, ALLOWED_REDIRECTIONS_SAME_URL);
            default -> throw new IOException("Unsupported protocol '" + protocol + "'");
        };
    }

    /**
     * Sets the {@code Referer} header of the request according to its referrer policy
     * (if the request has a referrer and a policy).
     *
     * @param webRequest the request
     */
    private void applyReferrerPolicy(final WebRequest webRequest) {
        final URL referrer = webRequest.getReferrer();
        final ReferrerPolicy policy = webRequest.getReferrerPolicy();
        if (referrer == null || policy == null) {
            return;
        }

        final String value = policy.getReferrer(referrer, webRequest.getUrl(), getBrowserVersion());
        if (value == null) {
            webRequest.removeAdditionalHeader(HttpHeader.REFERER);
        }
        else {
            webRequest.setAdditionalHeader(HttpHeader.REFERER, value);
        }
    }

    /**
     * Loads a {@link WebResponse} from the server through the WebConnection.
     * @param webRequest the request
     * @param allowedRedirects the number of allowed redirects remaining
     * @throws IOException if an IO problem occurs
     * @return the resultant {@link WebResponse}
     */
    private WebResponse loadWebResponseFromWebConnection(final WebRequest webRequest,
        final int allowedRedirects) throws IOException {

        URL url = webRequest.getUrl();
        final HttpMethod method = webRequest.getHttpMethod();
        final List<NameValuePair> parameters = webRequest.getRequestParameters();

        WebAssert.notNull("url", url);
        WebAssert.notNull("method", method);
        WebAssert.notNull("parameters", parameters);

        url = UrlUtils.encodeUrl(url, webRequest.getCharset(), getBrowserVersion());
        webRequest.setUrl(url);
        applyReferrerPolicy(webRequest);

        if (LOG.isDebugEnabled()) {
            LOG.debug("Load response for " + method + " " + url.toExternalForm());
        }

        // If the request settings don't specify a custom proxy, use the default client proxy...
        List<ProxyServer> proxies = Collections.emptyList();
        if (webRequest.getProxyHost() == null) {
            proxies = selectProxies(url);
            if (getOptions().getProxyConfig().getProxyAutoConfigUrl() == null) {
                // only one, there is no alternative
                proxies.get(0).applyTo(webRequest);
                proxies = Collections.emptyList();
            }
        }

        // Add the headers that are sent with every request.
        addDefaultHeaders(webRequest);

        // Retrieve the response, either from the cache or from the server.
        final WebResponse webResponse = loadResponse(webRequest, proxies);

        // Continue according to the HTTP status code.
        final int status = webResponse.getStatusCode();
        if (status == HttpStatus.USE_PROXY_305) {
            getIncorrectnessListener().notify("Ignoring HTTP status code [305] 'Use Proxy'", this);
        }
        else if (status >= HttpStatus.MOVED_PERMANENTLY_301
            && status <= HttpStatus.PERMANENT_REDIRECT_308
            && status != HttpStatus.NOT_MODIFIED_304
            && getOptions().isRedirectEnabled()
            && !webRequest.hasHint(WebRequest.HttpHint.DoNotFollowRedirects)) {

            URL newUrl;
            String locationString = null;
            try {
                locationString = webResponse.getResponseHeaderValue("Location");
                if (locationString == null) {
                    return webResponse;
                }
                locationString = new String(locationString.getBytes(ISO_8859_1), UTF_8);
                newUrl = expandUrl(url, locationString);
            }
            catch (final MalformedURLException e) {
                getIncorrectnessListener().notify("Got a redirect status code [" + status + " "
                    + webResponse.getStatusMessage()
                    + "] but the location is not a valid URL [" + locationString
                    + "]. Skipping redirection processing.", this);
                return webResponse;
            }

            if (LOG.isDebugEnabled()) {
                LOG.debug("Got a redirect status code [" + status + "] new location = [" + locationString + "]");
            }

            if (allowedRedirects == 0) {
                throw new FailingHttpStatusCodeException("Too many redirects for "
                    + webResponse.getWebRequest().getUrl(), webResponse);
            }

            final UnaryOperator<URL> redirectUrlMapper = webRequest.getRedirectUrlMapper();
            if (redirectUrlMapper != null) {
                newUrl = redirectUrlMapper.apply(newUrl);
            }

            // Fetch standard: a redirect to an url that is not http(s) (e.g. a local file) is a network error
            final String newProtocol = newUrl.getProtocol();
            if (!"http".equals(newProtocol) && !"https".equals(newProtocol)) {
                throw new IOException("Redirect to the non HTTP(S) url '" + newUrl + "' is not allowed ("
                        + webResponse.getWebRequest().getUrl() + ")");
            }

            final Predicate<URL> redirectFilter = webRequest.getRedirectFilter();
            if (redirectFilter != null && !redirectFilter.test(newUrl)) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Redirect to [" + newUrl + "] blocked by the redirect filter");
                }
                return null;
            }

            if (status == HttpStatus.MOVED_PERMANENTLY_301
                    || status == HttpStatus.FOUND_302
                    || status == HttpStatus.SEE_OTHER_303
                    || status == HttpStatus.TEMPORARY_REDIRECT_307
                    || status == HttpStatus.PERMANENT_REDIRECT_308) {
                final WebRequest wrs = webRequest.createRedirectRequest(status, newUrl);
                return loadWebResponseFromWebConnection(wrs, allowedRedirects - 1);
            }
        }

        return webResponse;
    }

    /**
     * Loads the response using the first available proxy.
     *
     * @param webRequest the request
     * @param proxies the proxies selected by the proxy auto-config script; if empty the request is sent as it is
     * @return the response
     * @throws IOException in case of error
     */
    private WebResponse loadResponse(final WebRequest webRequest, final List<ProxyServer> proxies)
            throws IOException {
        if (proxies.isEmpty()) {
            return new CachingResponseHandler(this).load(webRequest);
        }

        IOException failure = null;
        for (final ProxyServer proxy : proxies) {
            proxy.applyTo(webRequest);
            try {
                return new CachingResponseHandler(this).load(webRequest);
            }
            catch (final IOException e) {
                if (failure != null && failure != e) {
                    e.addSuppressed(failure);
                }
                failure = e;

                if (!proxy.isUnavailable(e)) {
                    throw e;
                }
                proxyUnavailable(proxy, e);
            }
        }

        // start again with the script if the request is sent a second time
        ProxyServer.DIRECT.applyTo(webRequest);
        throw failure;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Remembers that the proxy is not available; for the next requests the other proxies are preferred.
     *
     * @param proxy the proxy
     * @param cause the reason
     */
    public void proxyUnavailable(final ProxyServer proxy, final IOException cause) {
        if (LOG.isWarnEnabled()) {
            LOG.warn("Proxy '" + proxy + "' is not available (" + cause.getMessage() + ")");
        }
        unavailableProxies_.put(proxy, System.currentTimeMillis());
    }

    /**
     * Moves the proxies recently not available to the end, like the browsers.
     *
     * @param proxies the proxies
     * @return the sorted proxies
     */
    private List<ProxyServer> sortByAvailability(final List<ProxyServer> proxies) {
        final long limit = System.currentTimeMillis() - UNAVAILABLE_PROXY_RETRY_DELAY;
        unavailableProxies_.values().removeIf(time -> time < limit);

        // this sort is stable
        final List<ProxyServer> sorted = new ArrayList<>(proxies);
        sorted.sort(Comparator.comparing(proxy -> unavailableProxies_.containsKey(proxy)));
        return sorted;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Selects the proxies for the url based on the options.
     *
     * @param url the url (http, https, ws, or wss)
     * @return the proxies in the order to be used, at least one; the result has more than one
     *         entry only if there is a proxy auto-config script
     * @throws IOException if the proxy can't be determined
     */
    public List<ProxyServer> selectProxies(final URL url) throws IOException {
        final ProxyConfig proxyConfig = getOptions().getProxyConfig();
        if (proxyConfig.getProxyAutoConfigUrl() != null) {
            return evaluateProxyAutoConfig(url, proxyConfig);
        }

        // ...unless the host needs to bypass the configured client proxy!
        if (proxyConfig.shouldBypassProxy(url.getHost())) {
            return List.of(ProxyServer.DIRECT);
        }
        if (proxyConfig.getProxyHost() == null) {
            return List.of(getOptions().isUseSystemProxyProperties() ? selectSystemProxy(url) : ProxyServer.DIRECT);
        }
        return List.of(new ProxyServer(proxyConfig.getProxyHost(), proxyConfig.getProxyPort(),
                            proxyConfig.getProxyScheme(), proxyConfig.isSocksProxy()));
    }

    /**
     * Returns the proxies selected by the proxy auto-config script.
     *
     * @param url the url
     * @param proxyConfig the configuration
     * @return the proxies, always a direct connection for the script itself
     * @throws IOException if the script can't be loaded or there is no supported proxy
     */
    private List<ProxyServer> evaluateProxyAutoConfig(final URL url, final ProxyConfig proxyConfig)
            throws IOException {
        final String content = getProxyAutoConfigContent(url, proxyConfig);
        if (content == null) {
            return List.of(ProxyServer.DIRECT);
        }

        final URL scriptArgument = getProxyAutoConfigArgument(url);
        final String result = JavaScriptEngine.evaluateProxyAutoConfig(getBrowserVersion(), content, scriptArgument);
        if (LOG.isDebugEnabled()) {
            LOG.debug("Proxy Auto-Config: value '" + result + "' for URL " + scriptArgument);
        }

        return sortByAvailability(ProxyServer.parse(result));
    }

    /**
     * Returns the url for the proxy auto-config script. Like in the browsers, the script never gets the user info
     * and the hash, and for an encrypted connection neither the path nor the query.
     *
     * @param url the url of the request
     * @return the url for the script
     * @throws MalformedURLException in case of error
     */
    private static URL getProxyAutoConfigArgument(final URL url) throws MalformedURLException {
        switch (url.getProtocol()) {
            case "https", "wss":
                return new URL(UrlUtils.getUrlWithoutUserInfo(url), "/");
            case "http", "ws":
                return UrlUtils.getUrlWithoutUserInfoAndRef(url);
            default:
                return url;
        }
    }

    /**
     * Returns the proxy auto-config script, loads the script if required.
     *
     * @param url the url of the request
     * @param proxyConfig the configuration
     * @return the script or {@code null} if this is the request for the script itself
     * @throws IOException if the script can't be loaded
     */
    private String getProxyAutoConfigContent(final URL url, final ProxyConfig proxyConfig) throws IOException {
        final URL scriptUrl = new URL(proxyConfig.getProxyAutoConfigUrl());
        if (UrlUtils.sameFile(scriptUrl, url)) {
            return null;
        }

        // the requests of the other threads have to wait for the script
        synchronized (proxyConfig) {
            String content = proxyConfig.getProxyAutoConfigContent();
            if (content == null) {
                if (proxyAutoConfigLoading_) {
                    // the request for the script was redirected
                    return null;
                }

                proxyAutoConfigLoading_ = true;
                try {
                    // do not use getPage(), this replaces the content of the current window
                    final WebResponse response = loadWebResponse(new WebRequest(scriptUrl));
                    if (!response.isSuccess()) {
                        throw new FailingHttpStatusCodeException(response);
                    }
                    content = response.getContentAsString();
                    proxyConfig.setProxyAutoConfigContent(content);
                    unavailableProxies_.clear();
                }
                finally {
                    proxyAutoConfigLoading_ = false;
                }
            }
            return content;
        }
    }

    /**
     * Selects the proxy based on the Java system properties. There are no special ones for WebSockets, therefore
     * the proxy for https is used, or the one for http if there is none; this is what the browsers do.
     *
     * @param url the url
     * @return the proxy
     * @throws IOException if the proxy can't be determined
     */
    private static ProxyServer selectSystemProxy(final URL url) throws IOException {
        if (!"ws".equals(url.getProtocol()) && !"wss".equals(url.getProtocol())) {
            return callProxySelector(url);
        }

        final ProxyServer proxy = callProxySelector(UrlUtils.getUrlWithNewProtocol(url, "https"));
        return proxy.isDirect() ? callProxySelector(UrlUtils.getUrlWithNewProtocol(url, "http")) : proxy;
    }

    private static ProxyServer callProxySelector(final URL url) throws IOException {
        final ProxySelector proxySelector = ProxySelector.getDefault();
        if (proxySelector == null) {
            return ProxyServer.DIRECT;
        }

        final Proxy proxy;
        try {
            proxy = proxySelector.select(UrlUtils.toURI(url, url.getQuery())).get(0);
        }
        catch (final URISyntaxException e) {
            throw new IOException("Unable to select the proxy for '" + url + "'", e);
        }

        if (proxy.address() instanceof InetSocketAddress address) {
            return new ProxyServer(address.getHostString(), address.getPort(), null,
                                    proxy.type() == Proxy.Type.SOCKS);
        }
        return ProxyServer.DIRECT;
    }

    /**
     * Adds the headers that are sent with every request to the specified {@link WebRequest} instance.
     * @param wrs the <code>WebRequestSettings</code> instance to modify
     */
    private void addDefaultHeaders(final WebRequest wrs) {
        // Add user-specified headers to the web request if not present there yet.
        requestHeaders_.forEach((name, value) -> {
            if (!wrs.isAdditionalHeader(name)) {
                wrs.setAdditionalHeader(name, value);
            }
        });

        // Add standard HtmlUnit headers to the web request if still not present there yet.
        if (!wrs.isAdditionalHeader(HttpHeader.ACCEPT_LANGUAGE)) {
            wrs.setAdditionalHeader(HttpHeader.ACCEPT_LANGUAGE, getBrowserVersion().getAcceptLanguageHeader());
        }

        // the sec- stuff is done later in the HttpWebConnection
        // this implies that stuff is not visible in the MockWebConnection
    }

    /**
     * Returns an immutable list of open web windows (whether they are top level windows or not).
     * This is a snapshot; future changes are not reflected by this list.
     * <p>
     * The list is ordered by age, the oldest one first.
     * </p>
     *
     * @return an immutable list of open web windows (whether they are top level windows or not)
     * @see #getWebWindowByName(String)
     * @see #getTopLevelWindows()
     */
    public List<WebWindow> getWebWindows() {
        return List.copyOf(windows_);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns true if the list of WebWindows contains the provided one.
     * This method is there to improve the performance of some internal checks because
     * calling getWebWindows().contains(.) creates some objects without any need.
     *
     * @param webWindow the window to check
     * @return true or false
     */
    public boolean containsWebWindow(final WebWindow webWindow) {
        return windows_.contains(webWindow);
    }

    /**
     * Returns an immutable list of open top level windows.
     * This is a snapshot; future changes are not reflected by this list.
     * <p>
     * The list is ordered by age, the oldest one first.
     * </p>
     *
     * @return an immutable list of open top level windows
     * @see #getWebWindowByName(String)
     * @see #getWebWindows()
     */
    public List<TopLevelWindow> getTopLevelWindows() {
        return List.copyOf(topLevelWindows_);
    }

    /**
     * Sets the handler to be used whenever a refresh is triggered. Refer
     * to the documentation for {@link RefreshHandler} for more details.
     * @param handler the new handler
     */
    public void setRefreshHandler(final RefreshHandler handler) {
        if (handler == null) {
            refreshHandler_ = new NiceRefreshHandler(2);
        }
        else {
            refreshHandler_ = handler;
        }
    }

    /**
     * Returns the current refresh handler.
     * The default refresh handler is a {@link NiceRefreshHandler NiceRefreshHandler(2)}.
     * @return the current RefreshHandler
     */
    public RefreshHandler getRefreshHandler() {
        return refreshHandler_;
    }

    /**
     * Sets the script pre processor for this {@link WebClient}.
     * @param scriptPreProcessor the new preprocessor or null if none is specified
     */
    public void setScriptPreProcessor(final ScriptPreProcessor scriptPreProcessor) {
        scriptPreProcessor_ = scriptPreProcessor;
    }

    /**
     * Returns the script pre processor for this {@link WebClient}.
     * @return the pre processor or null of one hasn't been set
     */
    public ScriptPreProcessor getScriptPreProcessor() {
        return scriptPreProcessor_;
    }

    /**
     * Sets the listener for messages generated by the HTML parser.
     * @param listener the new listener, {@code null} if messages should be totally ignored
     */
    public void setHTMLParserListener(final HTMLParserListener listener) {
        htmlParserListener_ = listener;
    }

    /**
     * Gets the configured listener for messages generated by the HTML parser.
     * @return {@code null} if no listener is defined (default value)
     */
    public HTMLParserListener getHTMLParserListener() {
        return htmlParserListener_;
    }

    /**
     * Returns the CSS error handler used by this web client when CSS problems are encountered.
     * @return the CSS error handler used by this web client when CSS problems are encountered
     * @see DefaultCssErrorHandler
     * @see SilentCssErrorHandler
     */
    public CSSErrorHandler getCssErrorHandler() {
        return cssErrorHandler_;
    }

    /**
     * Sets the CSS error handler used by this web client when CSS problems are encountered.
     * @param cssErrorHandler the CSS error handler used by this web client when CSS problems are encountered
     * @see DefaultCssErrorHandler
     * @see SilentCssErrorHandler
     */
    public void setCssErrorHandler(final CSSErrorHandler cssErrorHandler) {
        WebAssert.notNull("cssErrorHandler", cssErrorHandler);
        cssErrorHandler_ = cssErrorHandler;
    }

    /**
     * Sets the number of milliseconds that a script is allowed to execute before being terminated.
     * A value of 0 or less means no timeout.
     *
     * @param timeout the timeout value, in milliseconds
     */
    public void setJavaScriptTimeout(final long timeout) {
        scriptEngine_.setJavaScriptTimeout(timeout);
    }

    /**
     * Returns the number of milliseconds that a script is allowed to execute before being terminated.
     * A value of 0 or less means no timeout.
     *
     * @return the timeout value, in milliseconds
     */
    public long getJavaScriptTimeout() {
        return scriptEngine_.getJavaScriptTimeout();
    }

    /**
     * Gets the current listener for encountered incorrectness (except HTML parsing messages that
     * are handled by the HTML parser listener). Default value is an instance of
     * {@link IncorrectnessListenerImpl}.
     * @return the current listener (not {@code null})
     */
    public IncorrectnessListener getIncorrectnessListener() {
        return incorrectnessListener_;
    }

    /**
     * Returns the current HTML incorrectness listener.
     * @param listener the new value (not {@code null})
     */
    public void setIncorrectnessListener(final IncorrectnessListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Null is not a valid IncorrectnessListener");
        }
        incorrectnessListener_ = listener;
    }

    /**
     * Adds a virtual WebAuthn authenticator; {@code navigator.credentials.create()} and
     * {@code navigator.credentials.get()} use the added authenticators (the first suitable one
     * in the order they were added). This follows {@code HasVirtualAuthenticator} of Selenium WebDriver.
     *
     * @param options the options of the authenticator
     * @return the new authenticator
     */
    public VirtualAuthenticator addVirtualAuthenticator(final VirtualAuthenticatorOptions options) {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(options);
        virtualAuthenticators_.add(authenticator);
        return authenticator;
    }

    /**
     * Removes a virtual WebAuthn authenticator (including all its credentials).
     *
     * @param authenticator the authenticator to remove
     */
    public void removeVirtualAuthenticator(final VirtualAuthenticator authenticator) {
        virtualAuthenticators_.remove(authenticator);
    }

    /**
     * Returns the virtual WebAuthn authenticators.
     *
     * @return an unmodifiable list of the authenticators in the order they were added
     */
    public List<VirtualAuthenticator> getVirtualAuthenticators() {
        return Collections.unmodifiableList(virtualAuthenticators_);
    }

    /**
     * Returns the WebConsole.
     * @return the web console
     */
    public WebConsole getWebConsole() {
        if (webConsole_ == null) {
            webConsole_ = new WebConsole();
        }
        return webConsole_;
    }

    /**
     * Gets the current AJAX controller.
     * @return the controller
     */
    public AjaxController getAjaxController() {
        return ajaxController_;
    }

    /**
     * Sets the current AJAX controller.
     * @param newValue the controller
     */
    public void setAjaxController(final AjaxController newValue) {
        if (newValue == null) {
            throw new IllegalArgumentException("Null is not a valid AjaxController");
        }
        ajaxController_ = newValue;
    }

    /**
     * Sets the attachment handler.
     * @param handler the new attachment handler
     */
    public void setAttachmentHandler(final AttachmentHandler handler) {
        attachmentHandler_ = handler;
    }

    /**
     * Returns the current attachment handler.
     * @return the current attachment handler
     */
    public AttachmentHandler getAttachmentHandler() {
        return attachmentHandler_;
    }

    /**
     * Sets the WebStart handler.
     * @param handler the new WebStart handler
     */
    public void setWebStartHandler(final WebStartHandler handler) {
        webStartHandler_ = handler;
    }

    /**
     * Returns the current WebStart handler.
     * @return the current WebStart handler
     */
    public WebStartHandler getWebStartHandler() {
        return webStartHandler_;
    }

    /**
     * Returns the current clipboard handler.
     * @return the current clipboard handler
     */
    public ClipboardHandler getClipboardHandler() {
        return clipboardHandler_;
    }

    /**
     * Sets the clipboard handler.
     * @param handler the new clipboard handler
     */
    public void setClipboardHandler(final ClipboardHandler handler) {
        clipboardHandler_ = handler;
    }

    /**
     * Returns the current {@link PrintHandler}.
     * @return the current {@link PrintHandler} or null if print
     *         requests are ignored
     */
    public PrintHandler getPrintHandler() {
        return printHandler_;
    }

    /**
     * Sets the {@link PrintHandler} to be used if Windoe.print() is called
     * (<a href="https://html.spec.whatwg.org/multipage/timers-and-user-prompts.html#printing">Printing Spec</a>).
     *
     * @param handler the new {@link PrintHandler} or null if you like to
     *        ignore print requests (default is null)
     */
    public void setPrintHandler(final PrintHandler handler) {
        printHandler_ = handler;
    }

    /**
     * Returns the current FrameContent handler.
     * @return the current FrameContent handler
     */
    public FrameContentHandler getFrameContentHandler() {
        return frameContentHandler_;
    }

    /**
     * Sets the FrameContent handler.
     * @param handler the new FrameContent handler
     */
    public void setFrameContentHandler(final FrameContentHandler handler) {
        frameContentHandler_ = handler;
    }

    /**
     * Sets the onbeforeunload handler for this {@link WebClient}.
     * @param onbeforeunloadHandler the new onbeforeunloadHandler or null if none is specified
     */
    public void setOnbeforeunloadHandler(final OnbeforeunloadHandler onbeforeunloadHandler) {
        onbeforeunloadHandler_ = onbeforeunloadHandler;
    }

    /**
     * Returns the onbeforeunload handler for this {@link WebClient}.
     * @return the onbeforeunload handler or null if one hasn't been set
     */
    public OnbeforeunloadHandler getOnbeforeunloadHandler() {
        return onbeforeunloadHandler_;
    }

    /**
     * Gets the cache currently being used.
     * @return the cache (may not be null)
     */
    public Cache getCache() {
        return cache_;
    }

    /**
     * Sets the cache to use.
     * @param cache the new cache (must not be {@code null})
     */
    public void setCache(final Cache cache) {
        if (cache == null) {
            throw new IllegalArgumentException("cache should not be null!");
        }
        cache_ = cache;
    }

    /**
     * Keeps track of the current window. Inspired by WebTest's logic to track the current response.
     */
    private static final class CurrentWindowTracker implements WebWindowListener, Serializable {
        private final WebClient webClient_;
        private final boolean ensureOneTopLevelWindow_;

        CurrentWindowTracker(final WebClient webClient, final boolean ensureOneTopLevelWindow) {
            webClient_ = webClient;
            ensureOneTopLevelWindow_ = ensureOneTopLevelWindow;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void webWindowClosed(final WebWindowEvent event) {
            final WebWindow window = event.getWebWindow();
            if (window instanceof TopLevelWindow) {
                webClient_.topLevelWindows_.remove(window);
                if (window == webClient_.getCurrentWindow()) {
                    if (!webClient_.topLevelWindows_.isEmpty()) {
                        // The current window is now the previous top-level window.
                        webClient_.setCurrentWindow(
                                webClient_.topLevelWindows_.get(webClient_.topLevelWindows_.size() - 1));
                    }
                }
            }
            else if (window == webClient_.getCurrentWindow()) {
                // The current window is now the last top-level window.
                if (webClient_.topLevelWindows_.isEmpty()) {
                    webClient_.setCurrentWindow(null);
                }
                else {
                    webClient_.setCurrentWindow(
                            webClient_.topLevelWindows_.get(webClient_.topLevelWindows_.size() - 1));
                }
            }
        }

        /**
         * Postprocessing to make sure we have always one top level window open.
         */
        void afterWebWindowClosedListenersProcessed(final WebWindowEvent event) {
            if (!ensureOneTopLevelWindow_) {
                return;
            }

            if (webClient_.topLevelWindows_.isEmpty()) {
                // Must always have at least window, and there are no top-level windows left; must create one.
                final TopLevelWindow newWindow = new TopLevelWindow("", webClient_);
                webClient_.setCurrentWindow(newWindow);
            }
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void webWindowContentChanged(final WebWindowEvent event) {
            final WebWindow window = event.getWebWindow();
            boolean use = false;
            if (window instanceof DialogWindow) {
                use = true;
            }
            else if (window instanceof TopLevelWindow) {
                use = event.getOldPage() == null;
            }
            else if (window instanceof FrameWindow fw) {
                final String enclosingPageState = fw.getEnclosingPage().getDocumentElement().getReadyState();
                final URL frameUrl = fw.getEnclosedPage().getUrl();
                if (!DomNode.READY_STATE_COMPLETE.equals(enclosingPageState) || frameUrl == UrlUtils.URL_ABOUT_BLANK) {
                    return;
                }

                // now looks at the visibility of the frame window
                final BaseFrameElement frameElement = fw.getFrameElement();
                if (webClient_.isJavaScriptEnabled() && frameElement.isDisplayed()) {
                    final ComputedCssStyleDeclaration style = fw.getComputedStyle(frameElement, null);
                    use = style.getCalculatedWidth(false, false) != 0
                            && style.getCalculatedHeight(false, false) != 0;
                }
            }
            if (use) {
                webClient_.setCurrentWindow(window);
            }
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void webWindowOpened(final WebWindowEvent event) {
            final WebWindow window = event.getWebWindow();
            if (window instanceof TopLevelWindow tlw) {
                webClient_.topLevelWindows_.add(tlw);
            }
            // Page is not loaded yet, don't set it now as current window.
        }
    }

    /**
     * Closes all opened windows, stopping all background JavaScript processing.
     * The WebClient is not really usable after this - you have to create a new one or
     * use WebClient.reset() instead.
     */
    @Override
    public void close() {
        // avoid attaching new windows to the js engine
        if (scriptEngine_ != null) {
            scriptEngine_.prepareShutdown();
        }

        // stop the CurrentWindowTracker from making sure there is still one window available
        currentWindowTracker_ = new CurrentWindowTracker(this, false);

        // Hint: a new TopLevelWindow may be opened by some JS script while we are closing the others
        // but the prepareShutdown() call will prevent the new window form getting js support
        List<WebWindow> windows = new ArrayList<>(windows_);
        for (final WebWindow window : windows) {
            if (window instanceof TopLevelWindow topLevelWindow) {

                try {
                    topLevelWindow.close(true);
                }
                catch (final Exception e) {
                    LOG.error("Exception while closing a TopLevelWindow", e);
                }
            }
            else if (window instanceof DialogWindow dialogWindow) {

                try {
                    dialogWindow.close();
                }
                catch (final Exception e) {
                    LOG.error("Exception while closing a DialogWindow", e);
                }
            }
        }

        // second round, none of the remaining windows should be registered to
        // the js engine because of prepareShutdown()
        windows = new ArrayList<>(windows_);
        for (final WebWindow window : windows) {
            if (window instanceof TopLevelWindow topLevelWindow) {

                try {
                    topLevelWindow.close(true);
                }
                catch (final Exception e) {
                    LOG.error("Exception while closing a TopLevelWindow", e);
                }
            }
            else if (window instanceof DialogWindow dialogWindow) {

                try {
                    dialogWindow.close();
                }
                catch (final Exception e) {
                    LOG.error("Exception while closing a DialogWindow", e);
                }
            }
        }

        // now both lists have to be empty
        if (!topLevelWindows_.isEmpty()) {
            LOG.error("Sill " + topLevelWindows_.size() + " top level windows are open. Please report this error!");
            topLevelWindows_.clear();
        }

        if (!windows_.isEmpty()) {
            LOG.error("Sill " + windows_.size() + " windows are open. Please report this error!");
            windows_.clear();
        }
        currentWindow_ = null;

        ThreadDeath toThrow = null;
        if (scriptEngine_ != null) {
            try {
                scriptEngine_.shutdown();
            }
            catch (final ThreadDeath ex) {
                // make sure the following cleanup is performed to avoid resource leaks
                toThrow = ex;
            }
            catch (final Exception e) {
                LOG.error("Exception while shutdown the scriptEngine", e);
            }
        }
        scriptEngine_ = null;

        if (webConnection_ != null) {
            try {
                webConnection_.close();
            }
            catch (final Exception e) {
                LOG.error("Exception while closing the connection", e);
            }
        }
        webConnection_ = null;

        synchronized (executorLock_) {
            if (executor_ != null) {
                try {
                    executor_.shutdownNow();
                }
                catch (final Exception e) {
                    LOG.error("Exception while shutdown the executor service", e);
                }
            }
            executor_ = null;
        }

        cache_.clear();
        if (toThrow != null) {
            throw toThrow;
        }
    }

    /**
     * <p><span style="color:red">Experimental API: May be changed in next release
     * and may not yet work perfectly!.</span></p>
     *
     * <p>This shuts down the whole client and restarts with a new empty window.
     * Cookies and other states are preserved.
     * </p>
     */
    public void reset() {
        close();

        // this has to be done after the browser version was set
        webConnection_ = new HttpWebConnection(this);
        if (javaScriptEngineEnabled_) {
            scriptEngine_ = new JavaScriptEngine(this);
        }

        // The window must be constructed AFTER the script engine.
        currentWindowTracker_ = new CurrentWindowTracker(this, true);
        currentWindow_ = new TopLevelWindow("", this);
    }

    /**
     * <p>Blocks until all background JavaScript tasks have finished executing or until the specified
     * timeout is reached, whichever occurs first. Background JavaScript tasks include:</p>
     * <ul>
     *   <li>JavaScript scheduled via <code>window.setTimeout()</code></li>
     *   <li>JavaScript scheduled via <code>window.setInterval()</code></li>
     *   <li>Asynchronous <code>XMLHttpRequest</code> operations</li>
     *   <li>Other asynchronous JavaScript operations across all windows managed by this WebClient</li>
     * </ul>
     *
     * <p><strong>Timeout Behavior:</strong> If background tasks are scheduled to execute after
     * <code>(now + timeoutMillis)</code>, this method will wait for the full timeout duration
     * and then return the number of remaining jobs. The method guarantees it will never block
     * longer than the specified timeout.</p>
     *
     * <p><strong>Use Case:</strong> Use this method when you don't know the exact timing of when
     * background JavaScript will start, but you have a reasonable estimate of how long all
     * tasks should take to complete. For scenarios where you know when tasks should start
     * executing, consider using {@link #waitForBackgroundJavaScriptStartingBefore(long)} instead.</p>
     *
     * <p><strong>Thread Safety:</strong> This method is thread-safe and handles concurrent
     * modifications to the internal job manager list gracefully.</p>
     *
     * <p><strong>Example Usage:</strong></p>
     * <pre><code>
     * // Wait up to 5 seconds for all background JavaScript to complete
     * int remainingJobs = webClient.waitForBackgroundJavaScript(5000);
     * if (remainingJobs == 0) {
     *     log("All background JavaScript completed");
     * } else {
     *     log("Timeout reached, " + remainingJobs + " jobs still pending");
     * }
     * </code></pre>
     *
     * <p>If the current thread is interrupted, this method returns immediately
     * (the interrupted status of the thread is kept).</p>
     *
     * @param timeoutMillis the maximum amount of time to wait in milliseconds; must be positive
     * @return the number of background JavaScript jobs still executing or waiting to be executed
     *         when this method returns; returns <code>0</code> if all jobs completed successfully
     *         within the timeout period
     * @throws IllegalArgumentException if timeoutMillis is negative
     * @see #waitForBackgroundJavaScriptStartingBefore(long)
     * @see #waitForBackgroundJavaScriptStartingBefore(long, long)
     */
    public int waitForBackgroundJavaScript(final long timeoutMillis) {
        int count = 0;
        final long endTime = System.currentTimeMillis() + timeoutMillis;
        for (Iterator<WeakReference<JavaScriptJobManager>> i = jobManagers_.iterator(); i.hasNext();) {
            final JavaScriptJobManager jobManager;
            final WeakReference<JavaScriptJobManager> reference;
            try {
                reference = i.next();
                jobManager = reference.get();
                if (jobManager == null) {
                    i.remove();
                    continue;
                }
            }
            catch (final ConcurrentModificationException e) {
                i = jobManagers_.iterator();
                count = 0;
                continue;
            }

            final long newTimeout = endTime - System.currentTimeMillis();
            count += jobManager.waitForJobs(newTimeout);
        }
        // the job managers have changed while waiting (e.g. a window was opened);
        // wait again for the remaining time, if any
        final long remaining = endTime - System.currentTimeMillis();
        if (remaining > 0 && !Thread.currentThread().isInterrupted() && count != getAggregateJobCount()) {
            return waitForBackgroundJavaScript(remaining);
        }
        return getAggregateJobCount();
    }

    /**
     * <p>Blocks until all background JavaScript tasks scheduled to start executing before
     * <code>(now + delayMillis)</code> have finished executing. Background JavaScript tasks include:</p>
     * <ul>
     *   <li>JavaScript scheduled via <code>window.setTimeout()</code></li>
     *   <li>JavaScript scheduled via <code>window.setInterval()</code></li>
     *   <li>Asynchronous <code>XMLHttpRequest</code> operations</li>
     *   <li>Other asynchronous JavaScript operations across all windows managed by this WebClient</li>
     * </ul>
     *
     * <p><strong>Method Behavior:</strong></p>
     * <ul>
     *   <li>If no background JavaScript tasks are currently executing and none are scheduled
     *       to start within <code>delayMillis</code>, this method returns immediately</li>
     *   <li>Tasks scheduled to execute after <code>(now + delayMillis)</code> are ignored
     *       and do not affect the waiting behavior</li>
     *   <li>The method waits for tasks to complete execution, not just to start</li>
     *   <li>This method waits indefinitely for qualifying tasks to complete (no timeout)</li>
     * </ul>
     *
     * <p><strong>Use Case:</strong> This method is ideal when you know approximately when
     * background JavaScript should start executing but are uncertain about execution duration.
     * Use this when you don't need a timeout and want to ensure all relevant tasks complete.
     * For scenarios where you need to wait for all background tasks regardless of timing,
     * use {@link #waitForBackgroundJavaScript(long)} instead. For timeout control, use
     * {@link #waitForBackgroundJavaScriptStartingBefore(long, long)} instead.</p>
     *
     * <p><strong>Thread Safety:</strong> This method is thread-safe and handles concurrent
     * modifications to the internal job manager list gracefully.</p>
     *
     * <p><strong>Example Usage:</strong></p>
     * <pre><code>
     * // Wait indefinitely for JavaScript tasks starting within 1 second
     * int remainingJobs = webClient.waitForBackgroundJavaScriptStartingBefore(1000);
     * if (remainingJobs == 0) {
     *     log("All relevant background JavaScript completed");
     * } else {
     *     log("Some tasks may still be pending: " + remainingJobs + " jobs");
     * }
     *
     * // Common pattern: wait for tasks that should start soon
     * // (useful after triggering an action that schedules JavaScript)
     * webClient.waitForBackgroundJavaScriptStartingBefore(500);
     * </code></pre>
     *
     * @param delayMillis the delay which determines the background tasks to wait for (in milliseconds);
     *                   must be non-negative
     * @return the number of background JavaScript jobs still executing or waiting to be executed
     *         when this method returns; returns <code>0</code> if all qualifying jobs completed
     *         successfully
     * @see #waitForBackgroundJavaScript(long)
     * @see #waitForBackgroundJavaScriptStartingBefore(long, long)
     */
    public int waitForBackgroundJavaScriptStartingBefore(final long delayMillis) {
        return waitForBackgroundJavaScriptStartingBefore(delayMillis, -1);
    }

    /**
     * <p>Blocks until all background JavaScript tasks scheduled to start executing before
     * <code>(now + delayMillis)</code> have finished executing, or until the specified timeout
     * is reached, whichever occurs first. Background JavaScript tasks include:</p>
     * <ul>
     *   <li>JavaScript scheduled via <code>window.setTimeout()</code></li>
     *   <li>JavaScript scheduled via <code>window.setInterval()</code></li>
     *   <li>Asynchronous <code>XMLHttpRequest</code> operations</li>
     *   <li>Other asynchronous JavaScript operations across all windows managed by this WebClient</li>
     * </ul>
     *
     * <p><strong>Method Behavior:</strong></p>
     * <ul>
     *   <li>If no background JavaScript tasks are currently executing and none are scheduled
     *       to start within <code>delayMillis</code>, this method returns immediately</li>
     *   <li>Tasks scheduled to execute after <code>(now + delayMillis)</code> are ignored
     *       and do not affect the waiting behavior</li>
     *   <li>The method waits for tasks to complete execution, not just to start</li>
     * </ul>
     *
     * <p><strong>Timeout Behavior:</strong></p>
     * <ul>
     *   <li>If <code>timeoutMillis</code> is negative or less than <code>delayMillis</code>,
     *       the timeout is ignored and the method waits indefinitely</li>
     *   <li>When a valid timeout is specified, the method will never block longer than
     *       <code>timeoutMillis</code> milliseconds</li>
     *   <li>The timeout applies to the total waiting time, not per task</li>
     * </ul>
     *
     * <p><strong>Use Case:</strong> This method is ideal when you know approximately when
     * background JavaScript should start executing but are uncertain about execution duration.
     * For scenarios where you need to wait for all background tasks regardless of timing,
     * use {@link #waitForBackgroundJavaScript(long)} instead.</p>
     *
     * <p><strong>Thread Safety:</strong> This method is thread-safe and handles concurrent
     * modifications to the internal job manager list gracefully.</p>
     *
     * <p><strong>Example Usage:</strong></p>
     * <pre><code>
     * // Wait for JavaScript tasks starting within 1 second, with 10 second max timeout
     * int remainingJobs = webClient.waitForBackgroundJavaScriptStartingBefore(1000, 10000);
     * if (remainingJobs == 0) {
     *     log("All relevant background JavaScript completed");
     * } else {
     *     log("Timeout reached or tasks still pending: " + remainingJobs + " jobs");
     * }
     *
     * // Wait indefinitely for tasks starting within 500ms (timeout ignored)
     * webClient.waitForBackgroundJavaScriptStartingBefore(500, 100); // timeout &lt; delay
     * </code></pre>
     *
     * <p>If the current thread is interrupted, this method returns immediately
     * (the interrupted status of the thread is kept).</p>
     *
     * @param delayMillis the delay which determines the background tasks to wait for (in milliseconds);
     *                   must be non-negative
     * @param timeoutMillis the maximum amount of time to wait (in milliseconds); if negative or
     *                     less than <code>delayMillis</code>, the timeout is ignored and the method
     *                     waits indefinitely for qualifying tasks to complete
     * @return the number of background JavaScript jobs still executing or waiting to be executed
     *         when this method returns; returns <code>0</code> if all qualifying jobs completed
     *         successfully within the specified constraints
     * @see #waitForBackgroundJavaScript(long)
     * @see #waitForBackgroundJavaScriptStartingBefore(long)
     */
    public int waitForBackgroundJavaScriptStartingBefore(final long delayMillis, final long timeoutMillis) {
        return waitForBackgroundJavaScriptStartingBefore(delayMillis, timeoutMillis, null);
    }

    /**
     * <p>Like {@link #waitForBackgroundJavaScriptStartingBefore(long, long)} but only the background
     * JavaScript tasks passing the filter are waited for and counted.</p>
     *
     * <p><strong>Use Case:</strong> Many pages run endless <code>window.setInterval()</code> tasks
     * (clocks, carousels, analytics, keep alive requests). As long as such an interval is active,
     * the other wait methods always wait for the whole timeout (or delay) and report the interval as
     * a pending job. With {@link JavaScriptJobManager.JavaScriptJobFilter#NOT_PERIODIC} the intervals
     * are ignored; the method returns as soon as all other tasks (<code>setTimeout()</code>,
     * asynchronous XMLHttpRequests, ...) are done.</p>
     *
     * <p><strong>Note:</strong> Don't ignore the intervals if the page uses an interval to wait for
     * something (polling) and clears it afterwards; the method may return before the polling is done.
     * Use {@link #waitForBackgroundJavaScript(long)} for such pages.</p>
     *
     * <p><strong>Example Usage:</strong></p>
     * <pre><code>
     * // wait max 10 seconds for all tasks except the intervals
     * int remainingJobs = webClient.waitForBackgroundJavaScriptStartingBefore(10_000, 10_000,
     *                         JavaScriptJobManager.JavaScriptJobFilter.NOT_PERIODIC);
     * </code></pre>
     *
     * @param delayMillis the delay which determines the background tasks to wait for (in milliseconds);
     *                   must be non-negative
     * @param timeoutMillis the maximum amount of time to wait (in milliseconds); if negative or
     *                     less than <code>delayMillis</code>, the timeout is ignored and the method
     *                     waits indefinitely for qualifying tasks to complete
     * @param filter the filter for the tasks to wait for and to count; <code>null</code> for all tasks
     * @return the number of background JavaScript jobs passing the filter still executing or waiting
     *         to be executed when this method returns
     * @see #waitForBackgroundJavaScriptStartingBefore(long, long)
     */
    public int waitForBackgroundJavaScriptStartingBefore(final long delayMillis, final long timeoutMillis,
            final JavaScriptJobManager.JavaScriptJobFilter filter) {
        int count = 0;
        long now = System.currentTimeMillis();
        final long endTime = now + delayMillis;
        long endTimeout = now + timeoutMillis;
        if (timeoutMillis < 0 || timeoutMillis < delayMillis) {
            endTimeout = -1;
        }

        for (Iterator<WeakReference<JavaScriptJobManager>> i = jobManagers_.iterator(); i.hasNext();) {
            final JavaScriptJobManager jobManager;
            final WeakReference<JavaScriptJobManager> reference;
            try {
                reference = i.next();
                jobManager = reference.get();
                if (jobManager == null) {
                    i.remove();
                    continue;
                }
            }
            catch (final ConcurrentModificationException e) {
                i = jobManagers_.iterator();
                count = 0;
                continue;
            }
            now = System.currentTimeMillis();
            final long newDelay = endTime - now;
            final long newTimeout = (endTimeout == -1) ? -1 : endTimeout - now;
            count += jobManager.waitForJobsStartingBefore(newDelay, newTimeout, filter);
        }
        // the job managers have changed while waiting (e.g. a window was opened);
        // wait again for the remaining time, if any
        now = System.currentTimeMillis();
        final long newDelay = endTime - now;
        final long newTimeout = (endTimeout == -1) ? -1 : endTimeout - now;
        if (newDelay > 0 && (endTimeout == -1 || newTimeout > 0)
                && !Thread.currentThread().isInterrupted()
                && count != getAggregateJobCount(filter)) {
            return waitForBackgroundJavaScriptStartingBefore(newDelay, newTimeout, filter);
        }
        return count;
    }

    /**
     * Returns the aggregate background JavaScript job count across all windows.
     * @return the aggregate background JavaScript job count across all windows
     */
    private int getAggregateJobCount() {
        return getAggregateJobCount(null);
    }

    /**
     * Returns the aggregate background JavaScript job count across all windows.
     * @param filter the filter for the jobs to count; <code>null</code> for all jobs
     * @return the aggregate background JavaScript job count across all windows
     */
    private int getAggregateJobCount(final JavaScriptJobManager.JavaScriptJobFilter filter) {
        int count = 0;
        for (Iterator<WeakReference<JavaScriptJobManager>> i = jobManagers_.iterator(); i.hasNext();) {
            final JavaScriptJobManager jobManager;
            final WeakReference<JavaScriptJobManager> reference;
            try {
                reference = i.next();
                jobManager = reference.get();
                if (jobManager == null) {
                    i.remove();
                    continue;
                }
            }
            catch (final ConcurrentModificationException e) {
                i = jobManagers_.iterator();
                count = 0;
                continue;
            }
            final int jobCount = filter == null ? jobManager.getJobCount() : jobManager.getJobCount(filter);
            count += jobCount;
        }
        return count;
    }

    /**
     * When we deserialize, re-initializie transient fields.
     * @param in the object input stream
     * @throws IOException if an error occurs
     * @throws ClassNotFoundException if an error occurs
     */
    private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();

        webConnection_ = new HttpWebConnection(this);
        scriptEngine_ = new JavaScriptEngine(this);
        jobManagers_ = Collections.synchronizedList(new ArrayList<>());
        loadQueue_ = new ArrayList<>();
        css3ParserPool_ = new CSS3ParserPool();
        broadcastChannel_ = new HashSet<>();
        blobUrlStore_ = new BlobUrlStore();

        // the job managers are not part of the serialized state; register them again
        // (the event loop is started by the job manager as soon as a new job is added)
        for (final WebWindow window : new ArrayList<>(windows_)) {
            jobManagers_.add(new WeakReference<>(window.getJobManager()));
        }
    }

    private static class LoadJob {
        private final WebWindow requestingWindow_;
        private final String target_;
        private final WebResponse response_;
        private final WeakReference<Page> originalPage_;
        private final WebRequest request_;
        private final String forceAttachmentWithFilename_;
        private final boolean noOpener_;

        // we can't us the WebRequest from the WebResponse because
        // we need the original request e.g. after a redirect
        LoadJob(final WebRequest request, final WebResponse response,
                final WebWindow requestingWindow, final String target, final String forceAttachmentWithFilename,
                final boolean noOpener) {
            request_ = request;
            requestingWindow_ = requestingWindow;
            target_ = target;
            response_ = response;
            originalPage_ = new WeakReference<>(requestingWindow.getEnclosedPage());
            forceAttachmentWithFilename_ = forceAttachmentWithFilename;
            noOpener_ = noOpener;
        }

        boolean isOutdated() {
            if (target_ != null && !target_.isEmpty()) {
                return false;
            }

            if (requestingWindow_.isClosed()) {
                return true;
            }

            return requestingWindow_.getEnclosedPage() != originalPage_.get();
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Perform the downloads and stores it for loading later into a window.
     * In the future downloads should be performed in parallel in separated threads.
     * TODO: refactor it before next release.
     * @param requestingWindow the window from which the request comes
     * @param target the name of the target window
     * @param request the request to perform
     * @param checkHash if true check for hashChenage
     * @param forceAttachmentWithFilename if not {@code null} the AttachmentHandler isAttachment() method is not called,
     *        the response has to be handled as attachment in any case
     * @param description information about the origin of the request. Useful for debugging.
     */
    public void download(final WebWindow requestingWindow, final String target,
        final WebRequest request, final boolean checkHash,
        final String forceAttachmentWithFilename, final String description) {
        download(requestingWindow, target, request, checkHash, forceAttachmentWithFilename, false, description);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Perform the downloads and stores it for loading later into a window.
     *
     * @param requestingWindow the window from which the request comes
     * @param target the name of the target window
     * @param request the request to perform
     * @param checkHash if true check for hashChenage
     * @param forceAttachmentWithFilename if not {@code null} the AttachmentHandler isAttachment() method is not called,
     *        the response has to be handled as attachment in any case
     * @param noOpener if true and a new window is opened, the scripts of this window have no access to the opener
     * @param description information about the origin of the request. Useful for debugging.
     */
    public void download(final WebWindow requestingWindow, final String target,
        final WebRequest request, final boolean checkHash,
        final String forceAttachmentWithFilename, final boolean noOpener, final String description) {

        // a sandboxed document may navigate its own window, the windows of its descendants and the
        // popups it has opened, the top window only with 'allow-top-navigation' (or with
        // 'allow-top-navigation-by-user-activation' for a navigation started by the user);
        // opening a new window (e.g. target '_blank') needs 'allow-popups'.
        // This is checked before resolveWindow(), the frame found there gets refreshed.
        if (requestingWindow.getEnclosedPage() instanceof HtmlPage requestingPage
                && requestingPage.getSandboxTokens() != null) {
            final WebWindow window = findTargetWindow(requestingWindow, target);
            if (window == null) {
                if (!requestingPage.isSandboxAllowed("allow-popups")) {
                    getIncorrectnessListener().notify("Blocked opening '" + request.getUrl()
                            + "' in a new window because the document is sandboxed"
                            + " and lacks the 'allow-popups' flag.", this);
                    return;
                }
            }
            else if (!requestingPage.isSandboxedNavigationAllowed(window, request.isUserActivation())) {
                getIncorrectnessListener().notify("Unsafe attempt to initiate navigation to '"
                        + request.getUrl() + "' from a sandboxed document.", this);
                return;
            }
        }

        final WebWindow targetWindow = resolveWindow(requestingWindow, target, true);
        final URL url = request.getUrl();

        if (targetWindow != null && HttpMethod.POST != request.getHttpMethod()) {
            final Page page = targetWindow.getEnclosedPage();
            if (page != null) {
                if (page.isHtmlPage() && !((HtmlPage) page).isOnbeforeunloadAccepted()) {
                    return;
                }

                if (checkHash) {
                    final URL current = page.getUrl();
                    final boolean justHashJump =
                            HttpMethod.GET == request.getHttpMethod()
                            && UrlUtils.sameFile(url, current)
                            && null != url.getRef();

                    if (justHashJump) {
                        processOnlyHashChange(targetWindow, url);
                        return;
                    }
                }
            }
        }

        synchronized (loadQueue_) {
            // verify if this load job doesn't already exist
            for (final LoadJob otherLoadJob : loadQueue_) {
                if (otherLoadJob.response_ == null) {
                    continue;
                }
                final WebRequest otherRequest = otherLoadJob.request_;
                final URL otherUrl = otherRequest.getUrl();

                if (url.getPath().equals(otherUrl.getPath()) // fail fast
                    && url.toString().equals(otherUrl.toString())
                    && request.getRequestParameters().equals(otherRequest.getRequestParameters())
                    && Objects.equals(request.getRequestBody(), otherRequest.getRequestBody())) {
                    return; // skip it;
                }
            }
        }

        final LoadJob loadJob;
        try {
            WebResponse response = makeWebResponseForSrcdoc(targetWindow, request);
            try {
                if (response == null) {
                    response = loadWebResponse(request);
                }
                if (response == null) {
                    // blocked by the redirect filter of the request
                    return;
                }
            }
            catch (final NoHttpResponseException e) {
                LOG.error("NoHttpResponseException while downloading; generating a NoHttpResponse", e);
                response = new WebResponse(RESPONSE_DATA_NO_HTTP_RESPONSE, request, 0);
            }
            loadJob = new LoadJob(request, response, requestingWindow, target, forceAttachmentWithFilename,
                                    noOpener);
        }
        catch (final IOException e) {
            throw new RuntimeException(e);
        }

        synchronized (loadQueue_) {
            loadQueue_.add(loadJob);
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Loads downloaded responses into the corresponding windows.
     * TODO: refactor it before next release.
     * @throws IOException in case of exception
     * @throws FailingHttpStatusCodeException in case of exception
     */
    public void loadDownloadedResponses() throws FailingHttpStatusCodeException, IOException {
        final List<LoadJob> queue;

        // synchronize access to the loadQueue_,
        // to be sure no job is ignored
        synchronized (loadQueue_) {
            if (loadQueue_.isEmpty()) {
                return;
            }
            queue = new ArrayList<>(loadQueue_);
            loadQueue_.clear();
        }

        final HashSet<WebWindow> updatedWindows = new HashSet<>();
        for (int i = queue.size() - 1; i >= 0; --i) {
            final LoadJob loadJob = queue.get(i);
            if (loadJob.isOutdated()) {
                if (LOG.isInfoEnabled()) {
                    LOG.info("No usage of download: " + loadJob);
                }
                continue;
            }

            final WebWindow window = resolveWindow(loadJob.requestingWindow_, loadJob.target_, true);
            if (updatedWindows.contains(window)) {
                if (LOG.isInfoEnabled()) {
                    LOG.info("No usage of download: " + loadJob);
                }
                continue;
            }

            final WebWindow win = openTargetWindow(loadJob.requestingWindow_, loadJob.target_, TARGET_SELF);
            if (window == null && loadJob.noOpener_ && win instanceof TopLevelWindow topLevelWindow) {
                topLevelWindow.setNoOpener(true);
            }
            final Page pageBeforeLoad = win.getEnclosedPage();
            loadWebResponseInto(loadJob.response_, win, loadJob.forceAttachmentWithFilename_);

            // start execution here.
            if (scriptEngine_ != null) {
                scriptEngine_.registerWindowAndMaybeStartEventLoop(win);
            }

            if (pageBeforeLoad != win.getEnclosedPage()) {
                updatedWindows.add(win);
            }

            // check and report problems if needed
            throwFailingHttpStatusCodeExceptionIfNecessary(loadJob.response_);
        }
    }

    private static void processOnlyHashChange(final WebWindow window, final URL urlWithOnlyHashChange) {
        final Page page = window.getEnclosedPage();
        final String oldURL = page.getUrl().toExternalForm();

        // update request url
        final String hash = "#" + UrlUtils.encodeHash(urlWithOnlyHashChange.getRef());
        final WebRequest req = page.getWebResponse().getWebRequest();
        try {
            req.setUrl(UrlUtils.getUrlWithNewRef(urlWithOnlyHashChange, hash));
        }
        catch (final MalformedURLException e) {
            // should never happen, only the hash of a valid url is replaced
            throw new RuntimeException(e);
        }

        // update location.hash
        final Window jsWindow = window.getScriptableObject();
        if (null != jsWindow) {
            final Location location = jsWindow.getLocation();
            location.setHash(oldURL, hash);
        }

        // add to history
        window.getHistory().addPage(page);
    }

    /**
     * Returns the options object of this WebClient.
     * @return the options object
     */
    public WebClientOptions getOptions() {
        return options_;
    }

    /**
     * Gets the holder for the different storages.
     * <p><span style="color:red">Experimental API: May be changed in next release!</span></p>
     * @return the holder
     */
    public StorageHolder getStorageHolder() {
        return storageHolder_;
    }

    /**
     * Returns the currently configured cookies applicable to the specified URL, in an unmodifiable set.
     * If disabled, this returns an empty set.
     * @param url the URL on which to filter the returned cookies
     * @return the currently configured cookies applicable to the specified URL, in an unmodifiable set
     */
    public Set<Cookie> getCookies(final URL url) {
        final CookieManager cookieManager = getCookieManager();

        if (!cookieManager.isCookiesEnabled()) {
            return Collections.emptySet();
        }

        final URL normalizedUrl = HttpClientConverter.replaceForCookieIfNecessary(url);

        final String host = normalizedUrl.getHost();
        // URLs like "about:blank" don't have cookies and we need to catch these
        // cases here before HttpClient complains
        if (host.isEmpty()) {
            return Collections.emptySet();
        }

        // discard expired cookies
        cookieManager.clearExpired(new Date());

        final Set<Cookie> matchingCookies = new LinkedHashSet<>();
        HttpClientConverter.addMatching(cookieManager.getCookies(), normalizedUrl,
                getBrowserVersion(), matchingCookies);
        return Collections.unmodifiableSet(matchingCookies);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Same-site comparison per the HTML "same site" algorithm: same scheme and same
     * registrable domain (eTLD+1, based on the public suffix list), ignoring port and subdomain.
     *
     * @param url1 the first url
     * @param url2 the second url
     * @return whether both urls are same-site
     */
    public static boolean isSameSite(final URL url1, final URL url2) {
        return HttpClientConverter.isSameSite(url1, url2);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the registrable domain (eTLD+1, based on the public suffix list) of the given host.
     * An ip address, a single label host (e.g. localhost) and a public suffix are returned unchanged.
     *
     * @param host the host part of a url
     * @return the registrable domain or the host itself if it doesn't have one
     */
    public static String getRegistrableDomain(final String host) {
        return HttpClientConverter.registrableDomain(host);
    }

    /**
     * Parses the given cookie and adds this to our cookie store.
     * The cookie is treated as set by a non-HTTP API (e.g. document.cookie);
     * HttpOnly cookies are ignored and existing HttpOnly cookies are not replaced.
     * @param cookieString the string to parse
     * @param pageUrl the url of the page that likes to set the cookie
     * @param origin the requester
     */
    public void addCookie(final String cookieString, final URL pageUrl, final Object origin) {
        addCookie(cookieString, pageUrl, origin, false);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Parses the given cookie and adds this to our cookie store.
     * The cookie is treated as set by a non-HTTP API (e.g. document.cookie);
     * HttpOnly cookies are ignored and existing HttpOnly cookies are not replaced.
     * @param cookieString the string to parse
     * @param pageUrl the url of the page that likes to set the cookie
     * @param origin the requester
     * @param sameSiteNoneOnly if {@code true} only 'SameSite=None' cookies are added; like the browsers,
     *        a document in a cross-site context (e.g. a cross-site iframe) can set only these cookies
     */
    public void addCookie(final String cookieString, final URL pageUrl, final Object origin,
            final boolean sameSiteNoneOnly) {
        final CookieManager cookieManager = getCookieManager();
        if (!cookieManager.isCookiesEnabled()) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("Skipped adding cookie: '" + cookieString
                        + "' because cookies are not enabled for the CookieManager.");
            }
            return;
        }

        try {
            final List<Cookie> cookies = HttpClientConverter.parseCookie(cookieString, pageUrl, getBrowserVersion());
            final boolean secureOrigin = HttpClientConverter.isSecureCookieOrigin(
                                            HttpClientConverter.buildCookieOrigin(pageUrl));
            // final List<Cookie> cookies = CookieParser.parseCookie(cookieString, pageUrl, getBrowserVersion());

            for (final Cookie cookie : cookies) {
                if (sameSiteNoneOnly && !"none".equalsIgnoreCase(cookie.getSameSite())) {
                    continue;
                }

                // RFC 6265 5.3 steps 10 and 11: a non-HTTP API must neither
                // create an HttpOnly cookie nor replace an existing one
                if (cookie.isHttpOnly()) {
                    continue;
                }
                boolean replacesHttpOnly = false;
                for (final Cookie existing : cookieManager.getCookies()) {
                    if (existing.isHttpOnly() && existing.equals(cookie)) {
                        replacesHttpOnly = true;
                        break;
                    }
                }
                if (replacesHttpOnly) {
                    continue;
                }

                // RFC 6265bis 5.7 step 16: an insecure origin must not overwrite (or shadow) a secure cookie
                if (!secureOrigin && !cookie.isSecure()
                        && HttpClientConverter.shadowsSecureCookie(cookie, cookieManager.getCookies())) {
                    continue;
                }

                cookieManager.addCookie(cookie);

                if (LOG.isDebugEnabled()) {
                    LOG.debug("Added cookie: '" + cookieString + "'");
                }
            }
        }
        catch (final MalformedCookieException e) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("Adding cookie '" + cookieString + "' failed.", e);
            }
            getIncorrectnessListener().notify("Adding cookie '" + cookieString
                        + "' failed; reason: '" + e.getMessage() + "'.", origin);
        }
    }

    /**
     * Returns true if the javaScript support is enabled.
     * To disable the javascript support (eg. temporary)
     * you have to use the {@link WebClientOptions#setJavaScriptEnabled(boolean)} setter.
     * @see #isJavaScriptEngineEnabled()
     * @see WebClientOptions#isJavaScriptEnabled()
     * @return true if the javaScript engine and the javaScript support is enabled.
     */
    public boolean isJavaScriptEnabled() {
        return javaScriptEngineEnabled_ && getOptions().isJavaScriptEnabled();
    }

    /**
     * Returns true if the javaScript engine is enabled.
     * To disable the javascript engine you have to use the
     * {@link WebClient#WebClient(BrowserVersion, boolean, String, int)} constructor.
     * @return true if the javaScript engine is enabled.
     */
    public boolean isJavaScriptEngineEnabled() {
        return javaScriptEngineEnabled_;
    }

    /**
     * Parses the given XHtml code string and loads the resulting XHtmlPage into
     * the current window.
     *
     * @param htmlCode the html code as string
     * @return the HtmlPage
     * @throws IOException in case of error
     */
    public HtmlPage loadHtmlCodeIntoCurrentWindow(final String htmlCode) throws IOException {
        final HTMLParser htmlParser = getPageCreator().getHtmlParser();
        final WebWindow webWindow = getCurrentWindow();

        final StringWebResponse webResponse =
                new StringWebResponse(htmlCode, new URL("https://www.htmlunit.org/dummy.html"));
        final HtmlPage page = new HtmlPage(webResponse, webWindow);
        webWindow.setEnclosedPage(page);

        htmlParser.parse(this, webResponse, page, false, false);
        return page;
    }

    /**
     * Parses the given XHtml code string and loads the resulting XHtmlPage into
     * the current window.
     *
     * @param xhtmlCode the xhtml code as string
     * @return the XHtmlPage
     * @throws IOException in case of error
     */
    public XHtmlPage loadXHtmlCodeIntoCurrentWindow(final String xhtmlCode) throws IOException {
        final HTMLParser htmlParser = getPageCreator().getHtmlParser();
        final WebWindow webWindow = getCurrentWindow();

        final StringWebResponse webResponse =
                new StringWebResponse(xhtmlCode, new URL("https://www.htmlunit.org/dummy.html"));
        final XHtmlPage page = new XHtmlPage(webResponse, webWindow);
        webWindow.setEnclosedPage(page);

        htmlParser.parse(this, webResponse, page, true, false);
        return page;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * @return a CSS3Parser that will return to an internal pool for reuse if closed using the
     *         try-with-resource concept
     */
    public PooledCSS3Parser getCSS3Parser() {
        return this.css3ParserPool_.get();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * @return the set of known {@link BroadcastChannel}s
     */
    public Set<BroadcastChannel> getBroadcastChannels() {
        return broadcastChannel_;
    }

    /**
     * Our pool of CSS3Parsers. If you need a parser, get it from here and use the AutoCloseable
     * functionality with a try-with-resource block. If you don't want to do that at all, continue
     * to build CSS3Parsers the old fashioned way.
     * <p>
     * Fetching a parser is thread safe. This API is built to minimize synchronization overhead,
     * hence it is possible to miss a returned parser from another thread under heavy pressure,
     * but because that is unlikely, we keep it simple and efficient. Caches are not supposed
     * to give cutting-edge guarantees.
     * </p>
     * <p>
     * This concept avoids a resource leak when someone does not close the fetched
     * parser because the pool does not know anything about the parser unless
     * it returns. We are not running a checkout-checkin concept.
     * </p>
     * <p>
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * </p>
     */
    static class CSS3ParserPool {
        /*
         * Our pool. We only hold data when it is available. In addition, synchronization against
         * this deque is cheap.
         */
        private final ConcurrentLinkedDeque<PooledCSS3Parser> parsers_ = new ConcurrentLinkedDeque<>();

        /**
         * Fetch a new or recycled CSS3parser. Make sure you use the try-with-resource concept
         * to automatically return it after use because a parser creation is expensive.
         * We won't get a leak, if you don't do so, but that will remove the advantage.
         *
         * @return a parser
         */
        PooledCSS3Parser get() {
            // see if we have one, LIFO
            final PooledCSS3Parser parser = parsers_.pollLast();

            // if we don't have one, get us one
            return parser != null ? parser.markInUse(this) : new PooledCSS3Parser(this);
        }

        /**
         * Return a parser. Normally you don't have to use that method explicitly.
         * Prefer to user the AutoCloseable interface of the PooledParser by
         * using a try-with-resource statement.
         *
         * @param parser the parser to recycle
         */
        protected void recycle(final PooledCSS3Parser parser) {
            parsers_.addLast(parser);
        }
    }

    /**
     * This is a poolable CSS3Parser which can be reused automatically when closed.
     * A regular CSS3Parser is not thread-safe, hence also our pooled parser
     * is not thread-safe.
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     */
    public static class PooledCSS3Parser extends CSS3Parser implements AutoCloseable {
        /**
         * The pool we want to return us to. Because multiple threads can use this, we
         * have to ensure that we see the action here.
         */
        private CSS3ParserPool pool_;

        /**
         * Create a new poolable parser.
         *
         * @param pool the pool the parser should return to when it is closed
         */
        protected PooledCSS3Parser(final CSS3ParserPool pool) {
            super();
            this.pool_ = pool;
        }

        /**
         * Resets the parser's pool state so it can be safely returned again.
         *
         * @param pool the pool the parser should return to when it is closed
         * @return this parser for fluid programming
         */
        protected PooledCSS3Parser markInUse(final CSS3ParserPool pool) {
            // ensure we detect programming mistakes
            if (this.pool_ == null) {
                this.pool_ = pool;
            }
            else {
                throw new IllegalStateException("This PooledParser was not returned to the pool properly");
            }

            return this;
        }

        /**
         * Implements the AutoClosable interface. The return method ensures that
         * we are notified when we incorrectly close it twice which indicates a
         * programming flow defect.
         *
         * @throws IllegalStateException in case the parser is closed several times
         */
        @Override
        public void close() {
            if (this.pool_ != null) {
                final CSS3ParserPool oldPool = this.pool_;
                // set null first and recycle later to avoid exposing a broken state
                // volatile guarantees visibility
                this.pool_ = null;

                // return
                oldPool.recycle(this);
            }
            else {
                throw new IllegalStateException("This PooledParser was returned already");
            }
        }
    }
}
