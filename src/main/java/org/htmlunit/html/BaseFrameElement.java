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
package org.htmlunit.html;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.FailingHttpStatusCodeException;
import org.htmlunit.FrameContentHandler;
import org.htmlunit.Page;
import org.htmlunit.ScriptException;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebWindow;
import org.htmlunit.html.csp.ContentSecurityPolicy;
import org.htmlunit.javascript.AbstractJavaScriptEngine;
import org.htmlunit.javascript.PostponedAction;
import org.htmlunit.javascript.host.CrossOriginAccess;
import org.htmlunit.protocol.javascript.JavaScriptURLConnection;
import org.htmlunit.util.UrlUtils;
import org.w3c.dom.Attr;

/**
 * Base class for frame and iframe.
 *
 * @author Mike Bowler
 * @author David K. Taylor
 * @author Christian Sell
 * @author Marc Guillemot
 * @author David D. Kilzer
 * @author Stefan Anzinger
 * @author Ahmed Ashour
 * @author Dmitri Zoubkov
 * @author Daniel Gredler
 * @author Ronald Brill
 * @author Frank Danek
 * @author Lai Quang Duong
 */
public abstract class BaseFrameElement extends HtmlElement {

    /** The 'srcdoc' attribute (iframe only); the content of the document of the frame. */
    public static final String SRCDOC_ATTRIBUTE = "srcdoc";

    /** The 'sandbox' attribute (iframe only); the restrictions of the document of the frame. */
    public static final String SANDBOX_ATTRIBUTE = "sandbox";

    private static final Log LOG = LogFactory.getLog(BaseFrameElement.class);
    private FrameWindow enclosedWindow_;
    private boolean contentLoaded_;
    /** Incremented if the pending navigations are aborted (document.open()). */
    private int navigationId_;
    private boolean loadSrcWhenAddedToPage_;

    /**
     * Creates an instance of BaseFrame.
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the HtmlPage that contains this element
     * @param attributes the initial attributes
     */
    protected BaseFrameElement(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);

        init();

        if (null != page && page.isHtmlPage() && ((HtmlPage) page).isParsingHtmlSnippet()) {
            // if created by the HTMLParser the src attribute is not set via setAttribute() or some other method but is
            // part of the given attributes already.
            final String src = getSrcAttribute();

            // src-less IFrame or src='about:blank'
            // these are loaded sync
            if (hasSrcdocAttribute()
                    || (isAttributeDefined(src) && !UrlUtils.ABOUT_BLANK.equals(src.trim()))) {
                loadSrcWhenAddedToPage_ = true;
            }
        }
    }

    /**
     * Creates the enclosed window; there is no enclosed window if the document of this frame has no window.
     */
    private void init() {
        FrameWindow enclosedWindow = null;
        try {
            final HtmlPage htmlPage = getHtmlPageOrNull();
            // no window if loaded as part of XHR.responseXML, or if the document itself has no window
            // (e.g. created by DOMParser)
            if (null != htmlPage && null != htmlPage.getEnclosingWindow()) {
                enclosedWindow = new FrameWindow(this);
                // put about:blank in the window to allow JS to run on this frame before the
                // real content is loaded
                final WebClient webClient = htmlPage.getWebClient();
                final HtmlPage temporaryPage = webClient.getPage(enclosedWindow, WebRequest.newAboutBlankRequest());
                temporaryPage.setReadyState(READY_STATE_LOADING);
            }
        }
        catch (final FailingHttpStatusCodeException | IOException ignored) {
            // should never occur
        }
        enclosedWindow_ = enclosedWindow;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Called after the node for the {@code frame} or {@code iframe} has been added to the containing page.
     * The node needs to be added first to allow JavaScript in the frame to see the frame in the parent.
     * @throws FailingHttpStatusCodeException if the server returns a failing status code AND the property
     *      {@link org.htmlunit.WebClientOptions#setThrowExceptionOnFailingStatusCode(boolean)} is
     *      set to true
     */

    public void loadInnerPage() throws FailingHttpStatusCodeException {
        if (enclosedWindow_ == null && !ensureWindow()) {
            // the document has no window, load the content if this frame is moved to another document
            loadSrcWhenAddedToPage_ = true;
            return;
        }
        loadInnerPage(isScriptRunning());
    }

    /**
     * Loads the content of the frame.
     * @param triggeredByScript whether the load was triggered by a script (see
     *        {@link #loadInnerPageIfPossible(String, boolean)})
     */
    private void loadInnerPage(final boolean triggeredByScript) throws FailingHttpStatusCodeException {
        String source = getSrcAttribute();
        if (source.isEmpty()) {
            source = UrlUtils.ABOUT_BLANK;
        }

        loadInnerPageIfPossible(source, triggeredByScript);

        final Page enclosedPage = getEnclosedPage();
        if (enclosedPage != null && enclosedPage.isHtmlPage()) {
            final HtmlPage htmlPage = (HtmlPage) enclosedPage;

            final AbstractJavaScriptEngine<?> jsEngine = htmlPage.getWebClient().getJavaScriptEngine();
            if (jsEngine != null && jsEngine.isScriptRunning()) {
                final PostponedAction action = new PostponedAction(getPage(), "BaseFrame.loadInnerPage") {
                    @Override
                    public void execute() {
                        htmlPage.setReadyState(READY_STATE_COMPLETE);
                    }
                };
                jsEngine.addPostponedAction(action);
            }
            else {
                htmlPage.setReadyState(READY_STATE_COMPLETE);
            }
        }
    }

    private boolean isScriptRunning() {
        final AbstractJavaScriptEngine<?> jsEngine = getPage().getWebClient().getJavaScriptEngine();
        return jsEngine != null && jsEngine.isScriptRunning();
    }

    /**
     * Indicates if the content specified by the {@code src} attribute has been loaded or not.
     * The initial state of a frame contains an "about:blank" that is not loaded like
     * something specified in {@code src} attribute.
     * @return {@code false} if the frame is still in its initial state.
     */
    boolean isContentLoaded() {
        return contentLoaded_;
    }

    /**
     * Changes the state of the {@code contentLoaded_} attribute to true.
     * This is needed, if the content is set from javascript to avoid
     * later overwriting from method org.htmlunit.html.HtmlPage.loadFrames().
     */
    void setContentLoaded() {
        contentLoaded_ = true;
    }

    /**
     * Aborts the pending (postponed) navigations of this frame; called if the document of the frame
     * gets opened by <code>document.open()</code>.
     */
    void abortPendingNavigations() {
        contentLoaded_ = true;
        navigationId_++;
    }

    /**
     * Loads the given url into the frame.
     *
     * @param src the url
     * @param triggeredByScript whether the load was triggered by a script (the frame was inserted or
     *        the src was changed by a script); like in the browsers a script error of the frame document
     *        is only reported in this case (JavaScriptErrorListener, onerror) but not thrown into the
     *        script (or the postponed actions) of the page that triggered the load
     */
    private void loadInnerPageIfPossible(final String src, final boolean triggeredByScript)
            throws FailingHttpStatusCodeException {
        setContentLoaded();

        String source = src;
        final SgmlPage page = getPage();
        final WebClient webClient = page.getWebClient();
        final FrameContentHandler handler = webClient.getFrameContentHandler();
        if (null != handler && !handler.loadFrameDocument(this)) {
            source = UrlUtils.ABOUT_BLANK;
        }
        else if (hasSrcdocAttribute()) {
            // the srcdoc attribute has precedence over the src attribute; the content
            // of the attribute is loaded as about:srcdoc (see WebClient)
            source = UrlUtils.ABOUT_SRCDOC;
        }

        if (!source.isEmpty()) {
            final URL url;
            try {
                // upgrade-insecure-requests of the Content-Security-Policy (nested navigation)
                url = ContentSecurityPolicy.upgradeInsecureRequest((HtmlPage) page,
                        ((HtmlPage) page).getFullyQualifiedUrl(source));
            }
            catch (final MalformedURLException e) {
                notifyIncorrectness("Invalid src attribute of " + getTagName() + ": url=[" + source + "]. Ignored.");
                return;
            }

            final URL pageUrl = page.getUrl();

            // accessing to local resource is forbidden for security reason
            if (!((HtmlPage) page).isLocalResourceAccessAllowed(url)) {
                notifyIncorrectness("Not allowed to load local resource: " + source);
                return;
            }

            final Charset pageCharset = page.getCharset();

            if (!UrlUtils.ABOUT_SRCDOC.equals(source) && isAlreadyLoadedByAncestor(url, pageCharset)) {
                notifyIncorrectness("Recursive src attribute of " + getTagName() + ": url=[" + source + "]. Ignored.");
                return;
            }

            final WebRequest webRequest = new WebRequest(url, webClient.getBrowserVersion().getHtmlAcceptHeader(),
                                                            webClient.getBrowserVersion().getAcceptEncodingHeader());
            webRequest.setCharset(pageCharset);
            webRequest.setRefererHeader(pageUrl);
            if (page instanceof HtmlPage containingPage) {
                webRequest.setReferrerPolicy(containingPage.getReferrerPolicy(this));
            }

            // Use parent document's charset as container charset if same origin
            // https://html.spec.whatwg.org/multipage/parsing.html#determining-the-character-encoding
            if (Objects.equals(pageUrl.getProtocol(), url.getProtocol())
                    && Objects.equals(pageUrl.getAuthority(), url.getAuthority())) {
                webRequest.setDefaultResponseContentCharset(pageCharset);
            }

            // Sec-Fetch-* support (https://www.w3.org/TR/fetch-metadata/): a frame/iframe
            // load is a navigation initiated by the containing page, but - unlike a click
            // or form submission - never carries user activation, since there is no
            // gesture involved in an automatic <iframe>/<frame> load.
            final WebRequest.FetchDestination fetchDestination = this instanceof HtmlInlineFrame
                    ? WebRequest.FetchDestination.IFRAME
                    : WebRequest.FetchDestination.FRAME;
            webRequest.markAsNavigation(fetchDestination, pageUrl, false);
            // the site for cookies of a frame is the one of its container document
            webRequest.setSiteForCookies(((HtmlPage) page).getSiteForCookiesUrl());

            // the sandbox flags are determined when the frame starts loading; this is also
            // done if the javascript: url is blocked (the frame keeps its about:blank document)
            enclosedWindow_.setSandboxTokens(getEffectiveSandboxTokens((HtmlPage) page));

            // about:blank is not fetched and javascript: urls are checked against script-src and
            // against the origin of the document of the frame; both are not checked against frame-src
            final String protocol = url.getProtocol();
            if ("javascript".equals(protocol)
                    && (!ContentSecurityPolicy.allowsJavaScriptUrl((HtmlPage) page, this, url.toExternalForm())
                        || !isJavaScriptUrlAllowed(url))) {
                // like the browsers, the frame keeps the document it has (initially about:blank)
                return;
            }
            final boolean[] redirectBlocked = {false};
            if (!"about".equals(protocol) && !"javascript".equals(protocol)) {
                final HtmlPage htmlPage = (HtmlPage) page;
                final boolean allowed = ContentSecurityPolicy.allowsFrame(htmlPage, url);
                // like the browsers, the violation event (also for report only policies)
                // is fired before the frame is loaded
                ContentSecurityPolicy.firePendingViolations();
                if (!allowed) {
                    loadDeniedPage(webClient);
                    return;
                }

                // like the browsers, redirects are checked (and upgraded) also
                ContentSecurityPolicy.upgradeInsecureRedirects(htmlPage, webRequest);
                webRequest.setRedirectFilter(redirectUrl -> {
                    if (ContentSecurityPolicy.allowsFrame(htmlPage, redirectUrl)) {
                        return true;
                    }
                    redirectBlocked[0] = true;
                    return false;
                });
            }

            enclosedWindow_.setLoadTriggeredByScript(triggeredByScript);
            try {
                webClient.getPage(enclosedWindow_, webRequest);
            }
            catch (final ScriptException e) {
                if (!triggeredByScript) {
                    throw e;
                }
                // already reported by the JavaScriptEngine (listener, onerror)
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Script error in " + getTagName() + " (url=[" + url + "]) not propagated to the "
                            + "script that triggered the load", e);
                }
            }
            catch (final IOException e) {
                if (LOG.isErrorEnabled()) {
                    LOG.error("IOException when getting content for " + getTagName() + ": url=[" + url + "]", e);
                }
            }

            if (redirectBlocked[0]) {
                loadDeniedPage(webClient);
            }
        }
    }

    /**
     * Returns whether the script of the {@code javascript:} url may be run in the current document of
     * this frame; the document containing this frame is the initiator of the navigation.
     *
     * @param url the {@code javascript:} url
     * @return true if the script may be run
     */
    private boolean isJavaScriptUrlAllowed(final URL url) {
        // the initial about:blank document is created before the sandbox attribute is evaluated
        final Page pageInFrame = getEnclosedPage();
        final Set<String> sandboxTokens = enclosedWindow_.getSandboxTokens();
        if (sandboxTokens != null && !sandboxTokens.contains("allow-same-origin")
                && pageInFrame != null && UrlUtils.URL_ABOUT_BLANK.equals(pageInFrame.getUrl())) {
            return false;
        }

        return CrossOriginAccess.allowsJavaScriptUrl(getPage().getEnclosingWindow().getScriptableObject(),
                enclosedWindow_, url.toExternalForm(), this);
    }

    /**
     * Loads about:blank into the frame and marks the frame as denied by the
     * Content-Security-Policy (like the error page shown by the browsers, the content
     * of the frame is not accessible).
     *
     * @param webClient the web client
     */
    private void loadDeniedPage(final WebClient webClient) {
        // like the browsers, the violation event is fired before the load event of the frame
        ContentSecurityPolicy.firePendingViolations();
        try {
            webClient.loadDeniedPageInto(enclosedWindow_, FrameWindow.PageDenied.BY_CONTENT_SECURIRY_POLICY);
        }
        catch (final IOException e) {
            if (LOG.isErrorEnabled()) {
                LOG.error("IOException when loading about:blank into " + getTagName(), e);
            }
        }
    }

    /**
     * Test if the provided URL is the one of the parents which would cause an infinite loop.
     * @param url the URL to test
     * @param charset the request charset
     * @return {@code false} if no parent has already this URL
     */
    private boolean isAlreadyLoadedByAncestor(final URL url, final Charset charset) {
        WebWindow window = getPage().getEnclosingWindow();
        int nesting = 0;
        while (window instanceof FrameWindow) {
            nesting++;
            if (nesting > 9) {
                return true;
            }

            final URL encUrl = UrlUtils.encodeUrl(url, charset, getPage().getWebClient().getBrowserVersion());
            if (UrlUtils.sameFile(encUrl, window.getEnclosedPage().getUrl())) {
                return true;
            }

            if (window == window.getParentWindow()) {
                // TODO: should getParentWindow() return null on top windows?
                window = null;
            }
            else {
                window = window.getParentWindow();
            }
        }
        return false;
    }

    /**
     * Returns the value of the attribute {@code longdesc}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code longdesc} or an empty string if that attribute isn't defined
     */
    public final String getLongDescAttribute() {
        return getAttributeDirect("longdesc");
    }

    /**
     * Returns the value of the attribute {@code name}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code name} or an empty string if that attribute isn't defined
     */
    public final String getNameAttribute() {
        return getAttributeDirect(NAME_ATTRIBUTE);
    }

    /**
     * Sets the value of the {@code name} attribute.
     *
     * @param name the new window name
     */
    public final void setNameAttribute(final String name) {
        setAttribute(NAME_ATTRIBUTE, name);
    }

    /**
     * Returns the value of the attribute {@code src}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code src} or an empty string if that attribute isn't defined
     */
    public final String getSrcAttribute() {
        return getSrcAttributeNormalized();
    }

    /**
     * Returns the value of the attribute {@code frameborder}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code frameborder} or an empty string if that attribute isn't defined
     */
    public final String getFrameBorderAttribute() {
        return getAttributeDirect("frameborder");
    }

    /**
     * Returns the value of the attribute {@code marginwidth}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code marginwidth} or an empty string if that attribute isn't defined
     */
    public final String getMarginWidthAttribute() {
        return getAttributeDirect("marginwidth");
    }

    /**
     * Returns the value of the attribute {@code marginheight}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code marginheight} or an empty string if that attribute isn't defined
     */
    public final String getMarginHeightAttribute() {
        return getAttributeDirect("marginheight");
    }

    /**
     * Returns the value of the attribute {@code noresize}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code noresize} or an empty string if that attribute isn't defined
     */
    public final String getNoResizeAttribute() {
        return getAttributeDirect("noresize");
    }

    /**
     * Returns the value of the attribute {@code scrolling}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code scrolling} or an empty string if that attribute isn't defined
     */
    public final String getScrollingAttribute() {
        return getAttributeDirect("scrolling");
    }

    /**
     * Returns the value of the attribute {@code onload}. This attribute is not
     * actually supported by the HTML specification however it is supported
     * by the popular browsers.
     *
     * @return the value of the attribute {@code onload} or an empty string if that attribute isn't defined
     */
    public final String getOnLoadAttribute() {
        return getAttributeDirect("onload");
    }

    /**
     * Returns the currently loaded page in the enclosed window.
     * This is a facility method for <code>getEnclosedWindow().getEnclosedPage()</code>.
     * @see WebWindow#getEnclosedPage()
     * @return the currently loaded page in the enclosed window, or {@code null} if no page has been loaded
     *         or there is no enclosed window
     */
    public Page getEnclosedPage() {
        final FrameWindow enclosedWindow = getEnclosedWindow();
        return enclosedWindow == null ? null : enclosedWindow.getEnclosedPage();
    }

    /**
     * Gets the window enclosed in this frame.
     * @return the window enclosed in this frame, or {@code null} if the document of this frame
     *         has no window (e.g. created by DOMParser)
     */
    public FrameWindow getEnclosedWindow() {
        return enclosedWindow_;
    }

    /**
     * Sets the value of the {@code src} attribute. Also loads the frame with the specified URL, if possible.
     * @param attribute the new value of the {@code src} attribute
     */
    public final void setSrcAttribute(final String attribute) {
        setAttribute(SRC_ATTRIBUTE, attribute);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("PMD.UseEqualsToCompareStrings") // see the comment for ABOUT_BLANK
    protected void setAttributeNS(final String namespaceURI, final String qualifiedName, final String attributeValue,
            final boolean notifyAttributeChangeListeners, final boolean notifyMutationObserver) {
        final String qualifiedNameLC = org.htmlunit.util.StringUtils.toRootLowerCase(qualifiedName);

        if (null != attributeValue && SRCDOC_ATTRIBUTE.equals(qualifiedNameLC) && this instanceof HtmlInlineFrame) {
            super.setAttributeNS(namespaceURI, qualifiedNameLC, attributeValue, notifyAttributeChangeListeners,
                    notifyMutationObserver);

            // setting the srcdoc attribute (also to the same value) loads the content
            if (isAttachedToPage()) {
                loadSrcdoc();
            }
            else {
                loadSrcWhenAddedToPage_ = true;
            }
            return;
        }

        if (null != attributeValue && SRC_ATTRIBUTE.equals(qualifiedNameLC)) {
            final String attributeValueTrimmed = attributeValue.trim();

            super.setAttributeNS(namespaceURI, qualifiedNameLC, attributeValueTrimmed, notifyAttributeChangeListeners,
                    notifyMutationObserver);

            // do not use equals() here
            // see HTMLIFrameElement2Test.documentCreateElement_onLoad_srcAboutBlank()
            if (UrlUtils.ABOUT_BLANK != attributeValueTrimmed) {
                if (isAttachedToPage()) {
                    loadSrc();
                }
                else {
                    loadSrcWhenAddedToPage_ = true;
                }
            }

            return;
        }

        super.setAttributeNS(namespaceURI, qualifiedNameLC, attributeValue, notifyAttributeChangeListeners,
                notifyMutationObserver);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Attr setAttributeNode(final Attr attribute) {
        final String qualifiedName = attribute.getName();
        String attributeValue = null;
        if (SRC_ATTRIBUTE.equals(qualifiedName)) {
            attributeValue = attribute.getValue().trim();
        }

        final Attr result = super.setAttributeNode(attribute);

        if (SRC_ATTRIBUTE.equals(qualifiedName) && !UrlUtils.ABOUT_BLANK.equals(attributeValue)) {
            if (isAttachedToPage()) {
                loadSrc();
            }
            else {
                loadSrcWhenAddedToPage_ = true;
            }
        }

        return result;
    }

    /**
     * Creates the window if there is none (e.g. the document this frame was moved from has no window) or if the
     * old one was closed.
     *
     * @return {@code false} if the document of this frame has no window
     */
    private boolean ensureWindow() {
        if (enclosedWindow_ == null || enclosedWindow_.isClosed()) {
            init();
        }
        return enclosedWindow_ != null;
    }

    private void loadSrc() {
        if (!ensureWindow()) {
            loadSrcWhenAddedToPage_ = true;
            return;
        }
        loadSrcWhenAddedToPage_ = false;
        final String src = getSrcAttribute();

        final AbstractJavaScriptEngine<?> jsEngine = getPage().getWebClient().getJavaScriptEngine();
        // When src is set from a script, loading is postponed until script finishes
        // in fact this implementation is probably wrong: JavaScript URL should be
        // first evaluated and only loading, when any, should be postponed.
        if (jsEngine == null || !jsEngine.isScriptRunning()
                || JavaScriptURLConnection.getScript(src) != null) {
            loadInnerPageIfPossible(src, jsEngine != null && jsEngine.isScriptRunning());
        }
        else {
            final Page pageInFrame = getEnclosedPage();
            final int navigationId = navigationId_;
            final PostponedAction action = new PostponedAction(getPage(), "BaseFrame.loadSrc") {
                @Override
                public void execute() throws Exception {
                    if (!src.isEmpty() && getSrcAttribute().equals(src)) {
                        loadInnerPage(true);
                    }
                }

                @Override
                public boolean isStillAlive() {
                    // skip if page in frame has already been changed or document.open() was called
                    return super.isStillAlive() && pageInFrame == getEnclosedPage()
                            && navigationId == navigationId_;
                }
            };
            jsEngine.addPostponedAction(action);
        }
    }

    /**
     * Loads the content of the srcdoc attribute into the frame; like loadSrc(), the loading is
     * postponed if a script is running.
     */
    private void loadSrcdoc() {
        if (!ensureWindow()) {
            loadSrcWhenAddedToPage_ = true;
            return;
        }
        loadSrcWhenAddedToPage_ = false;

        final AbstractJavaScriptEngine<?> jsEngine = getPage().getWebClient().getJavaScriptEngine();
        if (jsEngine == null || !jsEngine.isScriptRunning()) {
            loadInnerPage(false);
        }
        else {
            final Page pageInFrame = getEnclosedPage();
            final int navigationId = navigationId_;
            final PostponedAction action = new PostponedAction(getPage(), "BaseFrame.loadSrcdoc") {
                @Override
                public void execute() throws Exception {
                    if (hasSrcdocAttribute()) {
                        loadInnerPage(true);
                    }
                }

                @Override
                public boolean isStillAlive() {
                    // skip if page in frame has already been changed or document.open() was called
                    return super.isStillAlive() && pageInFrame == getEnclosedPage()
                            && navigationId == navigationId_;
                }
            };
            jsEngine.addPostponedAction(action);
        }
    }

    /**
     * Returns the sandbox tokens for the document of this frame: the tokens of the sandbox attribute
     * (iframe only) restricted by the sandbox of the containing document.
     *
     * @param containingPage the page containing this frame
     * @return the allowed tokens or {@code null} if the document is not sandboxed
     */
    private Set<String> getEffectiveSandboxTokens(final HtmlPage containingPage) {
        Set<String> tokens = null;
        if (this instanceof HtmlInlineFrame) {
            final String sandbox = getAttributeDirect(SANDBOX_ATTRIBUTE);
            if (isAttributeDefined(sandbox)) {
                tokens = new HashSet<>();
                for (final String token : org.htmlunit.util.StringUtils.splitAtJavaWhitespace(sandbox)) {
                    if (!token.isEmpty()) {
                        tokens.add(org.htmlunit.util.StringUtils.toRootLowerCase(token));
                    }
                }
            }
        }

        // a frame of a sandboxed document is sandboxed also
        final Set<String> containingTokens = containingPage.getSandboxTokens();
        if (containingTokens != null) {
            if (tokens == null) {
                tokens = new HashSet<>(containingTokens);
            }
            else {
                tokens.retainAll(containingTokens);
            }
        }
        return tokens;
    }

    /**
     * Returns whether this is an iframe with srcdoc attribute; the srcdoc attribute
     * has precedence over the src attribute.
     *
     * @return true if the srcdoc attribute is defined
     */
    public boolean hasSrcdocAttribute() {
        return this instanceof HtmlInlineFrame && isAttributeDefined(getAttributeDirect(SRCDOC_ATTRIBUTE));
    }

    /**
     * Creates a new {@link WebWindow} for the new clone.
     * {@inheritDoc}
     */
    @Override
    public DomNode cloneNode(final boolean deep) {
        final BaseFrameElement clone = (BaseFrameElement) super.cloneNode(deep);
        clone.init();
        return clone;
    }

    @Override
    protected void onAddedToPage() {
        super.onAddedToPage();

        if (loadSrcWhenAddedToPage_) {
            if (hasSrcdocAttribute()) {
                loadSrcdoc();
            }
            else {
                loadSrc();
            }
        }
    }

    @Override
    public void remove() {
        super.remove();
        loadSrcWhenAddedToPage_ = true;

        final FrameWindow enclosedWindow = getEnclosedWindow();
        if (enclosedWindow != null) {
            enclosedWindow.close();
        }
    }

    @Override
    public final void removeAttribute(final String attributeName) {
        super.removeAttribute(attributeName);

        // TODO find a better implementation without all the code duplication
        if (isAttachedToPage() && enclosedWindow_ != null) {
            loadSrcWhenAddedToPage_ = false;
            final String src = getSrcAttribute();

            final AbstractJavaScriptEngine<?> jsEngine = getPage().getWebClient().getJavaScriptEngine();
            // When src is set from a script, loading is postponed until script finishes
            // in fact this implementation is probably wrong: JavaScript URL should be
            // first evaluated and only loading, when any, should be postponed.
            if (jsEngine == null || !jsEngine.isScriptRunning()) {
                loadInnerPageIfPossible(src, false);
            }
            else {
                final Page pageInFrame = getEnclosedPage();
                final int navigationId = navigationId_;
                final PostponedAction action = new PostponedAction(getPage(), "BaseFrame.removeAttribute") {
                    @Override
                    public void execute() throws Exception {
                        loadInnerPage(true);
                    }

                    @Override
                    public boolean isStillAlive() {
                        // skip if page in frame has already been changed or document.open() was called
                        return super.isStillAlive() && pageInFrame == getEnclosedPage()
                                && navigationId == navigationId_;
                    }
                };
                jsEngine.addPostponedAction(action);
            }
        }
        else {
            loadSrcWhenAddedToPage_ = true;
        }
    }
}
