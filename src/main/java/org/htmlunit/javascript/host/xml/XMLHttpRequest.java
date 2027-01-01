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
package org.htmlunit.javascript.host.xml;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.htmlunit.BrowserVersionFeatures.XHR_HANDLE_SYNC_NETWORK_ERRORS;
import static org.htmlunit.BrowserVersionFeatures.XHR_LOAD_ALWAYS_AFTER_DONE;
import static org.htmlunit.BrowserVersionFeatures.XHR_PROGRESS_EVENT_WITHOUT_DATA;
import static org.htmlunit.BrowserVersionFeatures.XHR_RESPONSE_TEXT_EMPTY_UNSENT;
import static org.htmlunit.BrowserVersionFeatures.XHR_SEND_NETWORK_ERROR_IF_ABORTED;
import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF_ESR;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.apache.commons.io.IOUtils;
import org.htmlunit.AjaxController;
import org.htmlunit.BrowserVersion;
import org.htmlunit.DocumentOrigin;
import org.htmlunit.FormEncodingType;
import org.htmlunit.HttpHeader;
import org.htmlunit.HttpMethod;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebRequest.FetchMode;
import org.htmlunit.WebRequest.HttpHint;
import org.htmlunit.WebResponse;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.ContextAction;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.json.JsonParser;
import org.htmlunit.corejs.javascript.json.JsonParser.ParseException;
import org.htmlunit.corejs.javascript.typedarrays.NativeArrayBuffer;
import org.htmlunit.corejs.javascript.typedarrays.NativeArrayBufferView;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.csp.ContentSecurityPolicy;
import org.htmlunit.html.serializer.XmlMarkupSerializer;
import org.htmlunit.javascript.HtmlUnitContextFactory;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.background.BackgroundJavaScriptFactory;
import org.htmlunit.javascript.background.JavaScriptJob;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.Element;
import org.htmlunit.javascript.host.URLSearchParams;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.dom.DOMParser;
import org.htmlunit.javascript.host.dom.Document;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.ProgressEvent;
import org.htmlunit.javascript.host.fetch.CorsLoader;
import org.htmlunit.javascript.host.fetch.Headers;
import org.htmlunit.javascript.host.file.Blob;
import org.htmlunit.javascript.host.html.HTMLDocument;
import org.htmlunit.util.EncodingSniffer;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.WebResponseWrapper;
import org.htmlunit.util.XUserDefinedCharset;
import org.htmlunit.xml.XmlPage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.DocumentType;

/**
 * JavaScript host object for {@code XMLHttpRequest}.
 *
 * @author Daniel Gredler
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Stuart Begg
 * @author Ronald Brill
 * @author Sebastian Cato
 * @author Frank Danek
 * @author Jake Cobb
 * @author Thorsten Wendelmuth
 * @author Lai Quang Duong
 * @author Sven Strickroth
 * @author Ashutosh Panda
 * @author Vidya m
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/XMLHttpRequest">MDN Documentation</a>
 */
@JsxClass
public class XMLHttpRequest extends XMLHttpRequestEventTarget {

    private static final Logger LOG = LoggerFactory.getLogger(XMLHttpRequest.class);

    /** The object has been created, but not initialized (the {@code open()} method has not been called). */
    @JsxConstant
    public static final int UNSENT = 0;

    /** The object has been created, but the {@code send()} method has not been called. */
    @JsxConstant
    public static final int OPENED = 1;

    /** The {@code send()} method has been called, but the status and headers are not yet available. */
    @JsxConstant
    public static final int HEADERS_RECEIVED = 2;

    /** Some data has been received. */
    @JsxConstant
    public static final int LOADING = 3;

    /** All the data has been received; the complete data is available in responseBody and responseText. */
    @JsxConstant
    public static final int DONE = 4;

    private static final String RESPONSE_TYPE_DEFAULT = "";
    private static final String RESPONSE_TYPE_ARRAYBUFFER = "arraybuffer";
    private static final String RESPONSE_TYPE_BLOB = "blob";
    private static final String RESPONSE_TYPE_DOCUMENT = "document";
    private static final String RESPONSE_TYPE_JSON = "json";
    private static final String RESPONSE_TYPE_TEXT = "text";

    private int state_;
    private WebRequest webRequest_;
    private boolean async_;
    private int jobID_;
    private WebResponse webResponse_;
    private String overriddenMimeType_;
    private boolean withCredentials_;
    private boolean isSameOrigin_;
    // true if the response has the response tainting 'cors' (only the CORS-safelisted
    // and the exposed headers are visible)
    private boolean corsResponseTainting_;
    private int timeout_;
    private boolean aborted_;
    private String responseType_;

    private Document responseXML_;
    private XMLHttpRequestUpload upload_;

    /**
     * Creates a new instance.
     */
    public XMLHttpRequest() {
        state_ = UNSENT;
        responseType_ = RESPONSE_TYPE_DEFAULT;
    }

    /**
     * Creates an instance of this object.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        // don't call super here
    }

    /**
     * Sets the state as specified and invokes the state change handler if one has been set.
     *
     * @param state the new state
     */
    private void setState(final int state) {
        if (state == UNSENT
                || state == OPENED
                || state == HEADERS_RECEIVED
                || state == LOADING
                || state == DONE) {
            state_ = state;
            if (LOG.isDebugEnabled()) {
                LOG.debug("State changed to : " + state);
            }
            return;
        }

        LOG.error("Received an unknown state " + state
                        + ", the state is not implemented, please check setState() implementation.");
    }

    private void fireJavascriptEvent(final String eventName) {
        if (aborted_) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("Firing javascript XHR event: " + eventName + " for an already aborted request - ignored.");
            }

            return;
        }
        fireJavascriptEventIgnoreAbort(eventName);
    }

    private void fireJavascriptEventIgnoreAbort(final String eventName) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Firing javascript XHR event: " + eventName);
        }

        final boolean isReadyStateChange = Event.TYPE_READY_STATE_CHANGE.equalsIgnoreCase(eventName);
        final Event event;
        if (isReadyStateChange) {
            event = new Event(this, Event.TYPE_READY_STATE_CHANGE);
        }
        else {
            final ProgressEvent progressEvent = new ProgressEvent(this, eventName);

            if (webResponse_ != null) {
                final long contentLength = webResponse_.getContentLength();
                progressEvent.setLoaded(contentLength);
            }
            event = progressEvent;
        }

        executeEventLocally(event);
    }

    /**
     * Returns the current state of the HTTP request. The possible values are:
     * <ul>
     *   <li>0 = unsent</li>
     *   <li>1 = opened</li>
     *   <li>2 = headers_received</li>
     *   <li>3 = loading</li>
     *   <li>4 = done</li>
     * </ul>
     *
     * @return the current state of the HTTP request
     */
    @JsxGetter
    public int getReadyState() {
        return state_;
    }

    /**
     * Returns the {@code responseType} property.
     *
     * @return the {@code responseType} property
     */
    @JsxGetter
    public String getResponseType() {
        return responseType_;
    }

    /**
     * Sets the {@code responseType} property.
     *
     * @param responseType the {@code responseType} property
     */
    @JsxSetter
    public void setResponseType(final String responseType) {
        if (state_ == LOADING || state_ == DONE) {
            throw JavaScriptEngine.reportRuntimeError("InvalidStateError");
        }

        if (RESPONSE_TYPE_DEFAULT.equals(responseType)
                || RESPONSE_TYPE_ARRAYBUFFER.equals(responseType)
                || RESPONSE_TYPE_BLOB.equals(responseType)
                || RESPONSE_TYPE_DOCUMENT.equals(responseType)
                || RESPONSE_TYPE_JSON.equals(responseType)
                || RESPONSE_TYPE_TEXT.equals(responseType)) {

            if (state_ == OPENED && !async_) {
                throw JavaScriptEngine.asJavaScriptException(
                        getWindow(),
                        "synchronous XMLHttpRequests do not support responseType",
                        DOMException.INVALID_ACCESS_ERR);
            }

            responseType_ = responseType;
        }
    }

    /**
     * Returns the response body as an {@code ArrayBuffer}, {@code Blob}, {@code Document},
     * JavaScript object, or {@code DOMString}, depending on the value of the {@code responseType} property.
     *
     * @return the response body
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getResponse() {
        if (RESPONSE_TYPE_DEFAULT.equals(responseType_) || RESPONSE_TYPE_TEXT.equals(responseType_)) {
            if (webResponse_ != null) {
                final Charset encoding = webResponse_.getContentCharset();
                final String content = webResponse_.getContentAsString(encoding);
                if (content == null) {
                    return "";
                }
                return content;
            }
        }

        if (state_ != DONE) {
            return null;
        }

        if (webResponse_ instanceof NetworkErrorWebResponse response) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("XMLHttpRequest.responseXML returns because of a network error ("
                        + response.getError() + ")");
            }
            return null;
        }

        if (RESPONSE_TYPE_ARRAYBUFFER.equals(responseType_)) {
            long contentLength = webResponse_.getContentLength();
            NativeArrayBuffer nativeArrayBuffer = new NativeArrayBuffer(JavaScriptEngine.toArrayLength(contentLength));

            try {
                final int bufferLength = Math.min(1024, (int) contentLength);
                final byte[] buffer = new byte[bufferLength];
                int offset = 0;
                try (InputStream inputStream = webResponse_.getContentAsStream()) {
                    int readLen;
                    while ((readLen = inputStream.read(buffer, 0, bufferLength)) != -1) {
                        final long newLength = offset + readLen;
                        // gzip content and the unzipped content is larger
                        if (newLength > contentLength) {
                            final NativeArrayBuffer expanded =
                                    new NativeArrayBuffer(JavaScriptEngine.toArrayLength(newLength));
                            expanded.getByteBuffer().put(0, nativeArrayBuffer.getByteBuffer(), 0, (int) contentLength);
                            contentLength = newLength;
                            nativeArrayBuffer = expanded;
                        }

                        // Copy the newly read chunk into the buffer at the specified offset
                        nativeArrayBuffer.getByteBuffer().put(offset, buffer, 0, readLen);
                        offset = (int) newLength;
                    }
                }

                // for small responses the gzipped content might be larger than the original
                if (offset < contentLength) {
                    final NativeArrayBuffer shrinked = new NativeArrayBuffer(offset);
                    shrinked.getByteBuffer().put(0, nativeArrayBuffer.getByteBuffer(), 0, offset);
                    nativeArrayBuffer = shrinked;
                }

                nativeArrayBuffer.setParentScope(getParentScope());
                nativeArrayBuffer.setPrototype(
                        ScriptableObject.getClassPrototype(getParentScope(), nativeArrayBuffer.getClassName()));

                return nativeArrayBuffer;
            }
            catch (final IOException e) {
                webResponse_ = new NetworkErrorWebResponse(webRequest_, e);
                return null;
            }
        }
        else if (RESPONSE_TYPE_BLOB.equals(responseType_)) {
            try {
                if (webResponse_ != null) {
                    try (InputStream inputStream = webResponse_.getContentAsStream()) {
                        final Blob blob = new Blob(IOUtils.toByteArray(inputStream), webResponse_.getContentType());
                        blob.setParentScope(getParentScope());
                        blob.setPrototype(ScriptableObject.getClassPrototype(getParentScope(), blob.getClassName()));

                        return blob;
                    }
                }
            }
            catch (final IOException e) {
                webResponse_ = new NetworkErrorWebResponse(webRequest_, e);
                return null;
            }
        }
        else if (RESPONSE_TYPE_DOCUMENT.equals(responseType_)) {
            if (responseXML_ != null) {
                return responseXML_;
            }

            if (webResponse_ != null) {
                String contentType = webResponse_.getContentType();
                if (org.htmlunit.util.StringUtils.isEmptyOrNull(contentType)) {
                    contentType = MimeType.TEXT_XML;
                }
                return buildResponseXML(contentType);
            }
        }
        else if (RESPONSE_TYPE_JSON.equals(responseType_)) {
            if (webResponse_ != null) {
                final Charset encoding = webResponse_.getContentCharset();
                final String content = webResponse_.getContentAsString(encoding);
                if (content == null) {
                    return null;
                }

                try {
                    return new JsonParser(Context.getCurrentContext(), getParentScope()).parseValue(content);
                }
                catch (final ParseException e) {
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("XMLHttpRequest json parsing faild (" + e.getMessage() + ")", e);
                    }
                    return null;
                }
            }
        }

        return "";
    }

    private Document buildResponseXML(final String contentType) {
        try {
            if (MimeType.TEXT_XML.equals(contentType)
                    || MimeType.APPLICATION_XML.equals(contentType)
                    || MimeType.APPLICATION_XHTML.equals(contentType)
                    || "image/svg+xml".equals(contentType)) {
                final XMLDocument document = new XMLDocument();
                document.setParentScope(getParentScope());
                document.setPrototype(getPrototype(XMLDocument.class));
                final XmlPage page = new XmlPage(webResponse_, getWindow().getWebWindow(), false);
                if (!page.hasChildNodes()) {
                    return null;
                }
                document.setDomNode(page);
                responseXML_ = document;
                return responseXML_;
            }

            if (MimeType.TEXT_HTML.equals(contentType)) {
                responseXML_ = DOMParser.parseHtmlDocument(this, webResponse_, getWindow().getWebWindow());
                return responseXML_;
            }
            return null;
        }
        catch (final IOException e) {
            webResponse_ = new NetworkErrorWebResponse(webRequest_, e);
            return null;
        }
    }

    /**
     * Returns the response body as a string.
     *
     * @return a string version of the data retrieved from the server
     */
    @JsxGetter
    public String getResponseText() {
        if ((state_ == UNSENT || state_ == OPENED) && getBrowserVersion().hasFeature(XHR_RESPONSE_TEXT_EMPTY_UNSENT)) {
            return "";
        }

        if (!RESPONSE_TYPE_DEFAULT.equals(responseType_) && !RESPONSE_TYPE_TEXT.equals(responseType_)) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    "InvalidStateError: Failed to read the 'responseText' property from 'XMLHttpRequest': "
                            + "The value is only accessible if the object's 'responseType' is '' or 'text' "
                            + "(was '" + getResponseType() + "').",
                    DOMException.INVALID_STATE_ERR);
        }

        if (state_ == UNSENT || state_ == OPENED) {
            return "";
        }

        if (webResponse_ instanceof NetworkErrorWebResponse resp) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("XMLHttpRequest.responseXML returns because of a network error ("
                        + resp.getError() + ")");
            }
            if (resp.getError() instanceof CorsLoader.NoPermittedHeaderException
                    || resp.getError() instanceof CorsLoader.RedirectException) {
                return "";
            }
            return null;
        }

        if (webResponse_ != null) {
            final Charset encoding = webResponse_.getContentCharset();
            final String content = webResponse_.getContentAsString(encoding);
            if (content == null) {
                return "";
            }
            return content;
        }

        LOG.debug("XMLHttpRequest.responseText was retrieved before the response was available.");
        return "";
    }

    /**
     * Returns a DOM-compatible document object version of the data retrieved from the server.
     *
     * @return a DOM-compatible document object, or {@code null}
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getResponseXML() {
        if (responseXML_ != null) {
            return responseXML_;
        }

        if (!RESPONSE_TYPE_DEFAULT.equals(responseType_) && !RESPONSE_TYPE_DOCUMENT.equals(responseType_)) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    "InvalidStateError: Failed to read the 'responseText' property from 'XMLHttpRequest': "
                            + "The value is only accessible if the object's 'responseType' is '' or 'document' "
                            + "(was '" + getResponseType() + "').",
                    DOMException.INVALID_STATE_ERR);
        }

        if (webResponse_ == null) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("XMLHttpRequest.responseXML returns null because there "
                        + "is no web response so far (has send() been called?)");
            }
            return null;
        }

        if (webResponse_ instanceof NetworkErrorWebResponse response) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("XMLHttpRequest.responseXML returns because of a network error ("
                        + response.getError() + ")");
            }
            return null;
        }

        String contentType = webResponse_.getContentType();
        if (org.htmlunit.util.StringUtils.isEmptyOrNull(contentType)) {
            contentType = MimeType.TEXT_XML;
        }

        if (MimeType.TEXT_HTML.equalsIgnoreCase(contentType)) {
            if (!async_ || !RESPONSE_TYPE_DOCUMENT.equals(responseType_)) {
                return null;
            }
        }

        return buildResponseXML(contentType);
    }

    /**
     * Returns the numeric HTTP status code returned by the server (e.g. 404 for "Not Found"
     * or 200 for "OK").
     *
     * @return the numeric HTTP status code
     */
    @JsxGetter
    public int getStatus() {
        if (state_ == UNSENT || state_ == OPENED) {
            return 0;
        }
        if (webResponse_ != null) {
            return webResponse_.getStatusCode();
        }

        if (LOG.isErrorEnabled()) {
            LOG.error("XMLHttpRequest.status was retrieved without a response available (readyState: "
                + state_ + ").");
        }
        return 0;
    }

    /**
     * Returns the serialized url of the response (the final url after all redirects, without the fragment).
     *
     * @return the url of the response or an empty string if there is no response
     */
    @JsxGetter
    public String getResponseURL() {
        if (state_ == UNSENT || state_ == OPENED
                || webResponse_ == null
                || webResponse_ instanceof NetworkErrorWebResponse) {
            return "";
        }

        final String url = webResponse_.getWebRequest().getUrl().toExternalForm();
        final int fragment = url.indexOf('#');
        return fragment < 0 ? url : url.substring(0, fragment);
    }

    /**
     * Returns the HTTP status message accompanying the status code (e.g. "Not Found" or "OK").
     *
     * @return the HTTP status message
     */
    @JsxGetter
    public String getStatusText() {
        if (state_ == UNSENT || state_ == OPENED) {
            return "";
        }
        if (webResponse_ != null) {
            return webResponse_.getStatusMessage();
        }

        if (LOG.isErrorEnabled()) {
            LOG.error("XMLHttpRequest.statusText was retrieved without a response available (readyState: "
                + state_ + ").");
        }
        return "";
    }

    /**
     * Cancels the current HTTP request.
     */
    @JsxFunction
    public void abort() {
        getWindow().getWebWindow().getJobManager().stopJob(jobID_);

        if (state_ == OPENED
                || state_ == HEADERS_RECEIVED
                || state_ == LOADING) {
            setState(DONE);
            webResponse_ = new NetworkErrorWebResponse(webRequest_, null);
            fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);
            fireJavascriptEvent(Event.TYPE_ABORT);
            fireJavascriptEvent(Event.TYPE_LOAD_END);
        }

        setState(UNSENT);
        webResponse_ = new NetworkErrorWebResponse(webRequest_, null);
        aborted_ = true;
    }

    /**
     * Returns all the HTTP response headers as a string.
     *
     * @return all response header names and values as a string
     */
    @JsxFunction
    public String getAllResponseHeaders() {
        if (state_ == UNSENT || state_ == OPENED) {
            return "";
        }
        if (webResponse_ != null) {
            final StringBuilder builder = new StringBuilder();
            for (final NameValuePair header : webResponse_.getResponseHeaders()) {
                if (!isExposedResponseHeader(header.getName())) {
                    continue;
                }
                builder
                    .append(header.getName())
                    .append(": ")
                    .append(header.getValue())
                    .append("\r\n");
            }
            return builder.toString();
        }

        if (LOG.isErrorEnabled()) {
            LOG.error("XMLHttpRequest.getAllResponseHeaders() was called without a response available (readyState: "
                + state_ + ").");
        }
        return "";
    }

    /**
     * Returns the value of the specified HTTP response header.
     *
     * @param headerName the case-insensitive name of the header to retrieve
     * @return the value of the specified HTTP header, or {@code null} if not found
     */
    @JsxFunction
    public String getResponseHeader(final String headerName) {
        if (state_ == UNSENT || state_ == OPENED) {
            return null;
        }
        if (webResponse_ instanceof NetworkErrorWebResponse) {
            return null;
        }
        if (webResponse_ != null) {
            if (!isExposedResponseHeader(headerName)) {
                return null;
            }
            return webResponse_.getResponseHeaderValue(headerName);
        }

        if (LOG.isErrorEnabled()) {
            LOG.error("XMLHttpRequest.getAllResponseHeaders(..) was called without a response available (readyState: "
                + state_ + ").");
        }
        return null;
    }

    /**
     * Returns whether the response header is visible for scripts.
     *
     * @param name the header name
     * @return {@code true} if the header is visible
     */
    private boolean isExposedResponseHeader(final String name) {
        return CorsLoader.isExposedResponseHeader(webResponse_, name, corsResponseTainting_, isWithCredentials());
    }

    /**
     * Initializes the request by specifying the destination URL, method, and other optional attributes.
     *
     * @param method the HTTP method to use (e.g. GET, POST)
     * @param urlParam the URL to send the request to
     * @param asyncParam whether to send the request asynchronously; defaults to {@code true}
     * @param user the username to use for authentication, if required
     * @param password the password to use for authentication, if required
     */
    @JsxFunction(length = 2)
    public void open(final String method, final Object urlParam, final Object asyncParam,
        final Object user, final Object password) {

        // async defaults to true if not specified
        boolean async = true;
        if (!JavaScriptEngine.isUndefined(asyncParam)) {
            async = JavaScriptEngine.toBoolean(asyncParam);
        }

        final String url = JavaScriptEngine.toString(urlParam);

        // (URL + Method + User + Password) become a WebRequest instance.
        final HtmlPage containingPage = (HtmlPage) getWindow().getWebWindow().getEnclosedPage();

        try {
            final URL pageUrl = containingPage.getUrl();
            // about:blank documents have the origin of their creator
            final URL originUrl = containingPage.getOriginUrl();
            // the origin of the page; opaque for a sandboxed document
            final DocumentOrigin origin = DocumentOrigin.of(containingPage);
            // upgrade-insecure-requests of the Content-Security-Policy
            final URL fullUrl = ContentSecurityPolicy.upgradeInsecureRequest(containingPage,
                                    containingPage.getFullyQualifiedUrl(url));
            final WebRequest request = new WebRequest(fullUrl, getBrowserVersion().getXmlHttpRequestAcceptHeader(),
                                                                getBrowserVersion().getAcceptEncodingHeader());
            request.setCharset(UTF_8);
            // https://xhr.spec.whatwg.org/#response-body
            request.setDefaultResponseContentCharset(UTF_8);
            request.setRefererHeader(pageUrl);
            request.setReferrerPolicy(containingPage.getReferrerPolicy());

            request.setFetchDestination(WebRequest.FetchDestination.EMPTY);
            request.setFetchModeOverride(FetchMode.CORS);
            request.setRequestingUrl(originUrl);
            request.setSiteForCookies(containingPage.getSiteForCookiesUrl());

            try {
                HttpMethod.validateHttpMethodName(method);
            }
            catch (final IllegalArgumentException e) {
                throw JavaScriptEngine.asJavaScriptException(
                        getWindow(),
                        e.getMessage(),
                        DOMException.SYNTAX_ERR, e);
            }

            final String methodUC = method.toUpperCase(Locale.ROOT);
            if ("TRACE".equals(methodUC)) {
                throw JavaScriptEngine.asJavaScriptException(
                        getWindow(),
                        "HTTP Method '" + method + "' not allowed.",
                        DOMException.SECURITY_ERR);
            }

            try {
                request.setHttpMethod(HttpMethod.valueOf(methodUC));
            }
            catch (final IllegalArgumentException e) {
                if (LOG.isInfoEnabled()) {
                    LOG.info("Incorrect HTTP Method '" + method + "'");
                }
                return;
            }

            isSameOrigin_ = origin.isSameOriginRequest(fullUrl);
            if (!"data".equals(fullUrl.getProtocol()) && !"blob".equals(fullUrl.getProtocol())) {
                final boolean alwaysAddOrigin = HttpMethod.GET != request.getHttpMethod()
                                                && HttpMethod.HEAD != request.getHttpMethod();
                if (alwaysAddOrigin || !isSameOrigin_) {
                    request.setAdditionalHeader(HttpHeader.ORIGIN, origin.serialize());
                }

                // password is ignored if no user defined
                if (user != null && !JavaScriptEngine.isUndefined(user)) {
                    final String userCred = user.toString();

                    String passwordCred = "";
                    if (password != null && !JavaScriptEngine.isUndefined(password)) {
                        passwordCred = password.toString();
                    }

                    request.setCredentials(userCred, passwordCred.toCharArray());
                }
            }
            webRequest_ = request;
        }
        catch (final MalformedURLException e) {
            if (LOG.isErrorEnabled()) {
                LOG.error("Unable to initialize XMLHttpRequest using malformed URL '" + url + "'.");
            }
            return;
        }

        // Async stays a boolean.
        async_ = async;

        // Change the state!
        setState(OPENED);
        fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);
    }

    /**
     * Sends the request to the server with the specified content as the request body.
     *
     * @param content the body of the message being sent with the request
     */
    @JsxFunction(length = 0)
    public void send(final Object content) {
        responseXML_ = null;

        if (webRequest_ == null) {
            return;
        }
        if (!async_ && timeout_ > 0) {
            throw JavaScriptEngine.throwAsScriptRuntimeEx(
                    new RuntimeException("Synchronous requests must not set a timeout."));
        }

        prepareRequestContent(content);
        if (timeout_ > 0) {
            webRequest_.setTimeout(timeout_);
        }

        final Window w = getWindow();
        final WebWindow ww = w.getWebWindow();
        final WebClient client = ww.getWebClient();
        final AjaxController ajaxController = client.getAjaxController();
        final HtmlPage page = (HtmlPage) ww.getEnclosedPage();
        final boolean synchron = ajaxController.processSynchron(page, webRequest_, async_);
        if (synchron) {
            doSend();
        }
        else {
            // Create and start a thread in which to execute the request.
            final HtmlUnitContextFactory cf = client.getJavaScriptEngine().getContextFactory();
            final ContextAction<Object> action = new ContextAction<>() {
                @Override
                public Object run(final Context cx) {
                    doSend();
                    return null;
                }

                @Override
                public String toString() {
                    return "XMLHttpRequest " + webRequest_.getHttpMethod() + " '" + webRequest_.getUrl() + "'";
                }
            };
            final JavaScriptJob job = BackgroundJavaScriptFactory.theFactory().
                    createJavascriptXMLHttpRequestJob(cf, action);
            LOG.debug("Starting XMLHttpRequest thread for asynchronous request");
            jobID_ = ww.getJobManager().addJob(job, page);

            fireJavascriptEvent(Event.TYPE_LOAD_START);
        }
    }

    /**
     * Prepares the {@link WebRequest} that will be sent.
     *
     * @param content the content to send
     */
    private void prepareRequestContent(final Object content) {
        if (content != null
            && (HttpMethod.POST == webRequest_.getHttpMethod()
                    || HttpMethod.PUT == webRequest_.getHttpMethod()
                    || HttpMethod.PATCH == webRequest_.getHttpMethod()
                    || HttpMethod.DELETE == webRequest_.getHttpMethod()
                    || HttpMethod.OPTIONS == webRequest_.getHttpMethod())
            && !JavaScriptEngine.isUndefined(content)) {

            final boolean setEncodingType = webRequest_.getAdditionalHeader(HttpHeader.CONTENT_TYPE) == null;

            if (content instanceof HTMLDocument document) {
                // the HTML serialization of the document (fragment serializing algorithm)
                final Element docElement = document.getDocumentElement();
                String body = docElement.getOuterHTML();

                final SgmlPage page = docElement.getDomNodeOrDie().getPage();
                final DocumentType doctype = page.getDoctype();
                if (doctype != null && !StringUtils.isEmptyOrNull(doctype.getName())) {
                    body = "<!DOCTYPE " + doctype.getName() + ">" + body;
                }
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Setting request body to: " + body);
                }

                webRequest_.setRequestBody(body);
                if (setEncodingType) {
                    webRequest_.setAdditionalHeader(HttpHeader.CONTENT_TYPE, "text/html;charset=UTF-8");
                }
            }
            else if (content instanceof XMLDocument xmlDocument) {
                // the XML serialization of the document (like XMLSerializer)
                final String body = XmlMarkupSerializer.serialize(xmlDocument.getDomNodeOrDie(), getBrowserVersion());
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Setting request body to: " + body);
                }
                webRequest_.setRequestBody(body);
                if (setEncodingType) {
                    webRequest_.setAdditionalHeader(HttpHeader.CONTENT_TYPE,
                                    MimeType.APPLICATION_XML + ";charset=UTF-8");
                }
            }
            else if (content instanceof FormData data) {
                data.fillRequest(webRequest_);
            }
            else if (content instanceof NativeArrayBufferView view) {
                webRequest_.setRequestBody(
                        UTF_8.decode(
                            view.getBuffer()
                                .getByteBuffer()
                                .position(view.getByteOffset())
                                .limit(view.getByteOffset() + view.getByteLength())
                        ).toString());
                if (setEncodingType) {
                    webRequest_.setEncodingType(null);
                }
            }
            else if (content instanceof URLSearchParams params) {
                params.fillRequest(webRequest_);
                webRequest_.addHint(HttpHint.IncludeCharsetInContentTypeHeader);
            }
            else if (content instanceof Blob blob) {
                blob.fillRequest(webRequest_);
            }
            else {
                final String body = JavaScriptEngine.toString(content);
                if (!body.isEmpty()) {
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Setting request body to: " + body);
                    }
                    webRequest_.setRequestBody(body);
                    webRequest_.setCharset(UTF_8);
                    if (setEncodingType) {
                        webRequest_.setEncodingType(FormEncodingType.TEXT_PLAIN);
                    }
                }
            }
        }
    }

    /**
     * Performs the actual send operation.
     * <p>For an asynchronous request this runs in the thread of the event loop. The network part runs
     * without a lock; the changes of the state and the events are done while holding the script lock of the page
     * (see {@link SgmlPage#getScriptLock()}). Like in the browsers, they are therefore never processed while
     * a script of the page is running; e.g. a handler assigned after send() in the same script is called
     * and the script does not see the state changing.</p>
     */
    void doSend() {
        final Window window = getWindow();
        final WebWindow webWindow = window.getWebWindow();
        final WebClient wc = webWindow.getWebClient();
        final Object pageLock = getPageScriptLock(webWindow);

        // accessing to local resource is forbidden for security reason
        if (!wc.getOptions().isFileProtocolForXMLHttpRequestsAllowed()
                && "file".equals(webRequest_.getUrl().getProtocol())) {

            if (LOG.isDebugEnabled()) {
                LOG.debug("Not allowed to load local resource: " + webRequest_.getUrl());
            }

            if (async_) {
                synchronized (pageLock) {
                    setState(DONE);
                    fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);
                    fireJavascriptEvent(Event.TYPE_ERROR);
                    fireJavascriptEvent(Event.TYPE_LOAD_END);
                }
                return;
            }

            throw JavaScriptEngine.asJavaScriptException(
                    window,
                    "Not allowed to load local resource: " + webRequest_.getUrl(),
                    DOMException.NETWORK_ERR);
        }

        final BrowserVersion browserVersion = getBrowserVersion();
        final long sendStart = System.nanoTime();
        try {
            final CorsLoader loader = new CorsLoader("XMLHttpRequest", webWindow,
                    isWithCredentials() ? CorsLoader.CredentialsMode.INCLUDE : CorsLoader.CredentialsMode.SAME_ORIGIN,
                    CorsLoader.RedirectMode.FOLLOW, timeout_);
            loader.ensureConnectionAllowed(webRequest_.getUrl(), webRequest_.getUrl());

            if (!isSameOrigin_ && CorsLoader.isPreflight(webRequest_)) {
                final WebResponse preflightResponse = loader.sendPreflight(webRequest_);
                final String blocked = loader.checkPreflight(webRequest_, preflightResponse, null);
                if (blocked != null) {
                    synchronized (pageLock) {
                        setState(DONE);
                        if (async_ || browserVersion.hasFeature(XHR_HANDLE_SYNC_NETWORK_ERRORS)) {
                            fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);
                            fireJavascriptEvent(Event.TYPE_ERROR);
                            fireJavascriptEvent(Event.TYPE_LOAD_END);
                        }
                    }

                    // the blocked request is logged by the CorsLoader
                    throw JavaScriptEngine.asJavaScriptException(window, blocked, DOMException.NETWORK_ERR);
                }
            }

            // follows the redirects like the fetch standard describes it
            // and checks the CORS headers of all responses of a cross origin request
            final WebResponse loadedResponse = loadWebResponseFollowingRedirects(loader);
            if (loadedResponse.isContentEncodingError()) {
                // like the browsers, a content that can't be decoded is a network error
                throw new IOException("Decoding the content of '" + loadedResponse.getWebRequest().getUrl()
                        + "' failed (content encoding error).");
            }
            if (isTimeoutExceeded(sendStart)) {
                // the browsers would have stopped waiting for the response
                throw new SocketTimeoutException("The XMLHttpRequest timeout of " + timeout_ + "ms has elapsed.");
            }
            LOG.debug("Web response loaded successfully.");

            synchronized (pageLock) {
                webResponse_ = loadedResponse;
                if (overriddenMimeType_ != null) {
                    final int index = overriddenMimeType_.toLowerCase(Locale.ROOT).indexOf("charset=");
                    String charsetName = "";
                    if (index != -1) {
                        charsetName = overriddenMimeType_.substring(index + "charset=".length());
                    }

                    final String charsetNameFinal = charsetName;
                    final Charset charset;
                    if (XUserDefinedCharset.NAME.equalsIgnoreCase(charsetName)) {
                        charset = XUserDefinedCharset.INSTANCE;
                    }
                    else {
                        charset = EncodingSniffer.toCharset(charsetName);
                    }
                    webResponse_ = new WebResponseWrapper(webResponse_) {
                        @Override
                        public String getContentType() {
                            return overriddenMimeType_;
                        }

                        @Override
                        public Charset getContentCharset() {
                            if (charsetNameFinal.isEmpty() || charset == null) {
                                return super.getContentCharset();
                            }
                            return charset;
                        }
                    };
                }

                // check this before the first handler is called; the handler may abort the request
                final boolean hasResponseBody = async_ && hasResponseBody();

                setState(HEADERS_RECEIVED);
                if (async_) {
                    fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);

                    // the state is only changed to loading if there is some data
                    if (hasResponseBody) {
                        setState(LOADING);
                        fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);
                    }
                    // fired before the state is changed to done
                    if (hasResponseBody || browserVersion.hasFeature(XHR_PROGRESS_EVENT_WITHOUT_DATA)) {
                        fireJavascriptEvent(Event.TYPE_PROGRESS);
                    }
                }

                setState(DONE);
                fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);

                if (!async_ && aborted_
                        && browserVersion.hasFeature(XHR_SEND_NETWORK_ERROR_IF_ABORTED)) {
                    throw JavaScriptEngine.constructError("Error",
                            "Failed to execute 'send' on 'XMLHttpRequest': Failed to load '"
                            + webRequest_.getUrl() + "'");
                }

                if (browserVersion.hasFeature(XHR_LOAD_ALWAYS_AFTER_DONE)) {
                    fireJavascriptEventIgnoreAbort(Event.TYPE_LOAD);
                    fireJavascriptEventIgnoreAbort(Event.TYPE_LOAD_END);
                }
                else {
                    fireJavascriptEvent(Event.TYPE_LOAD);
                    fireJavascriptEvent(Event.TYPE_LOAD_END);
                }
            }
        }
        catch (final IOException e) {
            LOG.debug("IOException: returning a network error response.", e);

            synchronized (pageLock) {
                webResponse_ = new NetworkErrorWebResponse(webRequest_, e);
                corsResponseTainting_ = false;
                if (async_) {
                    setState(DONE);
                    fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);
                    // the browsers use a timer for the timeout; if the request was not done in time
                    // it is a timeout, regardless of the reason the network part failed
                    // (e.g. a connect timeout or an unknown host)
                    if (e instanceof SocketTimeoutException || isTimeoutExceeded(sendStart)) {
                        fireJavascriptEvent(Event.TYPE_TIMEOUT);
                    }
                    else {
                        fireJavascriptEvent(Event.TYPE_ERROR);
                    }
                    fireJavascriptEvent(Event.TYPE_LOAD_END);
                    // violations of the Content-Security-Policy delayed until the request has failed
                    ContentSecurityPolicy.firePendingViolations();
                }
                else {
                    setState(DONE);
                    if (browserVersion.hasFeature(XHR_HANDLE_SYNC_NETWORK_ERRORS)) {
                        fireJavascriptEvent(Event.TYPE_READY_STATE_CHANGE);
                        if (e instanceof SocketTimeoutException) {
                            fireJavascriptEvent(Event.TYPE_TIMEOUT);
                        }
                        else {
                            fireJavascriptEvent(Event.TYPE_ERROR);
                        }
                        fireJavascriptEvent(Event.TYPE_LOAD_END);
                    }

                    throw JavaScriptEngine.asJavaScriptException(window,
                            e.getMessage(), DOMException.NETWORK_ERR, e);
                }
            }
        }
    }

    /**
     * Returns whether the response has a (decoded) body with at least one byte.
     *
     * @return {@code true} if there is some data
     * @throws IOException if the content can't be read
     */
    private boolean hasResponseBody() throws IOException {
        if (webResponse_.getContentLength() == 0) {
            return false;
        }

        if (webResponse_.getResponseHeaderValue("Content-Encoding") == null) {
            return true;
        }

        // the content length is the length of the encoded content; this is never 0
        try (InputStream content = webResponse_.getContentAsStream()) {
            return content != null && content.read() != -1;
        }
    }

    /**
     * Returns whether the {@code timeout} of this asynchronous request has elapsed.
     *
     * @param sendStart the start of the request ({@link System#nanoTime()})
     * @return {@code true} if the timeout has elapsed
     */
    private boolean isTimeoutExceeded(final long sendStart) {
        return async_ && timeout_ > 0 && (System.nanoTime() - sendStart) / 1_000_000L >= timeout_;
    }

    /**
     * Returns the lock held while the scripts of the page are running.
     *
     * @param webWindow the window
     * @return the lock
     * @see SgmlPage#getScriptLock()
     */
    private Object getPageScriptLock(final WebWindow webWindow) {
        if (webWindow.getEnclosedPage() instanceof SgmlPage page) {
            return page.getScriptLock();
        }
        return this;
    }

    /**
     * Loads the response of the request (following the redirects) and checks the CORS headers.
     *
     * @param loader the loader
     * @return the final response
     * @throws IOException in case of a network error
     */
    private WebResponse loadWebResponseFollowingRedirects(final CorsLoader loader) throws IOException {
        final CorsLoader.Result result = loader.load(webRequest_, isSameOrigin_);
        corsResponseTainting_ = result.corsTainting();
        return result.response();
    }

    /**
     * Sets the specified header to the specified value. The {@code open()} method must be
     * called before this method, or an error will occur.
     *
     * @param name the name of the header to set
     * @param value the value of the header to set
     */
    @JsxFunction
    public void setRequestHeader(final String name, final String value) {
        if (!isAuthorizedHeader(name, value, getBrowserVersion())) {
            if (LOG.isWarnEnabled()) {
                LOG.warn("Ignoring XMLHttpRequest.setRequestHeader for " + name
                    + ": it is a restricted header");
            }
            return;
        }

        if (webRequest_ != null) {
            webRequest_.setAdditionalHeader(name, value);
        }
        else {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    "The open() method must be called before setRequestHeader().",
                    DOMException.INVALID_STATE_ERR);
        }
    }

    /**
     * Checks whether the specified request header may be set from JavaScript; the forbidden
     * request headers are the same as for {@code fetch()}.
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/XMLHttpRequest/setRequestHeader">MDN Documentation</a>
     * @param name the header name
     * @param value the header value (the method override headers are forbidden for some values)
     * @param browserVersion the browser version
     * @return {@code true} if the header can be set from JavaScript
     */
    static boolean isAuthorizedHeader(final String name, final String value, final BrowserVersion browserVersion) {
        return !Headers.isForbiddenRequestHeader(name, value == null ? "" : value, browserVersion);
    }

    /**
     * Sets the private state token options of the request
     * (<a href="https://developer.mozilla.org/en-US/docs/Web/API/XMLHttpRequest/setPrivateToken">MDN</a>).
     * <p>
     * Private state tokens are not supported, so this only validates the argument.
     * </p>
     *
     * @param options the options ({@code version}, {@code operation}, ...)
     */
    @JsxFunction({CHROME, EDGE})
    public void setPrivateToken(final Object options) {
        if (!(options instanceof ScriptableObject)) {
            throw JavaScriptEngine.typeError("Failed to execute 'setPrivateToken' on 'XMLHttpRequest': "
                    + "parameter 1 is not of type 'PrivateToken'.");
        }
    }

    /**
     * Overrides the MIME type returned by the server. This must be called before {@code send()}.
     * This may be used, for example, to force a stream to be treated and parsed as {@code text/xml},
     * even if the server does not report it as such.
     *
     * @param mimeType the MIME type to use instead of the one returned by the server
     */
    @JsxFunction
    public void overrideMimeType(final String mimeType) {
        if (state_ != UNSENT && state_ != OPENED) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    "Property 'overrideMimeType' not writable after sent.",
                    DOMException.INVALID_STATE_ERR);
        }
        overriddenMimeType_ = mimeType;
    }

    /**
     * Returns the {@code withCredentials} property.
     *
     * @return the {@code withCredentials} property
     */
    @JsxGetter
    public boolean isWithCredentials() {
        return withCredentials_;
    }

    /**
     * Sets the {@code withCredentials} property.
     *
     * @param withCredentials the {@code withCredentials} property
     */
    @JsxSetter
    public void setWithCredentials(final boolean withCredentials) {
        withCredentials_ = withCredentials;
    }

    /**
     * Returns the {@code mozAnon} property; a normal web page can't create an anonymous request,
     * therefore this is always {@code false}.
     *
     * @return {@code false}
     */
    @JsxGetter({FF, FF_ESR})
    public boolean isMozAnon() {
        return false;
    }

    /**
     * Returns the {@code mozSystem} property; only privileged code can create a system request,
     * therefore this is always {@code false}.
     *
     * @return {@code false}
     */
    @JsxGetter({FF, FF_ESR})
    public boolean isMozSystem() {
        return false;
    }

    /**
     * Returns the {@code upload} property.
     *
     * @return the {@code upload} property
     */
    @JsxGetter
    public XMLHttpRequestUpload getUpload() {
        if (upload_ != null) {
            return upload_;
        }

        final XMLHttpRequestUpload upload = initHostObject(new XMLHttpRequestUpload());

        upload_ = upload;
        return upload_;
    }

    /**
     * {@inheritDoc}
     */
    @JsxGetter
    @Override
    public Function getOnreadystatechange() {
        return super.getOnreadystatechange();
    }

    /**
     * {@inheritDoc}
     */
    @JsxSetter
    @Override
    public void setOnreadystatechange(final Function readyStateChangeHandler) {
        super.setOnreadystatechange(readyStateChangeHandler);
    }

    /**
     * Returns the number of milliseconds a request can take before automatically being terminated.
     * A value of {@code 0} means there is no timeout.
     *
     * @return the timeout in milliseconds
     */
    @JsxGetter
    public int getTimeout() {
        return timeout_;
    }

    /**
     * Sets the number of milliseconds a request can take before automatically being terminated.
     *
     * @param timeout the timeout in milliseconds
     */
    @JsxSetter
    public void setTimeout(final int timeout) {
        timeout_ = timeout;
    }

    private static final class NetworkErrorWebResponse extends WebResponse {
        private final WebRequest request_;
        private final IOException error_;

        NetworkErrorWebResponse(final WebRequest webRequest, final IOException error) {
            super(null, null, 0);
            request_ = webRequest;
            error_ = error;
        }

        @Override
        public int getStatusCode() {
            return 0;
        }

        @Override
        public String getStatusMessage() {
            return "";
        }

        @Override
        public String getContentType() {
            return "";
        }

        @Override
        public String getContentAsString() {
            return "";
        }

        @Override
        public InputStream getContentAsStream() {
            return null;
        }

        @Override
        public List<NameValuePair> getResponseHeaders() {
            return Collections.emptyList();
        }

        @Override
        public String getResponseHeaderValue(final String headerName) {
            return "";
        }

        @Override
        public long getLoadTime() {
            return 0;
        }

        @Override
        public Charset getContentCharset() {
            return null;
        }

        @Override
        public WebRequest getWebRequest() {
            return request_;
        }

        /**
         * Returns the I/O error that caused this network error response.
         *
         * @return the error
         */
        IOException getError() {
            return error_;
        }
    }
}
