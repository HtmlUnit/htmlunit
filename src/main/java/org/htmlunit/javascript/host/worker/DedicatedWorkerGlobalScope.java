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
package org.htmlunit.javascript.host.worker;

import static org.htmlunit.BrowserVersionFeatures.JS_WORKER_IMPORT_SCRIPTS_LOCAL_FILE_SECURITY_ERROR;
import static org.htmlunit.BrowserVersionFeatures.JS_WORKER_SCRIPT_HONORS_CHARSET_HEADER;
import static org.htmlunit.BrowserVersionFeatures.JS_WORKER_WRONG_MIME_TYPE_FIRES_ERROR;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.htmlunit.BrowserVersion;
import org.htmlunit.DocumentOrigin;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.ContextAction;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.FunctionObject;
import org.htmlunit.corejs.javascript.NativePromise;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.TopLevel;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.AbstractJavaScriptEngine;
import org.htmlunit.javascript.HostConstructor;
import org.htmlunit.javascript.HtmlUnitContextFactory;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.background.JavaScriptJob;
import org.htmlunit.javascript.configuration.ClassConfiguration;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.configuration.WorkerJavaScriptConfiguration;
import org.htmlunit.javascript.host.URLSearchParams;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.WindowOrWorkerGlobalScopeMixin;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.EventTarget;
import org.htmlunit.javascript.host.event.MessageEvent;
import org.htmlunit.javascript.host.event.SecurityPolicyViolationEvent;
import org.htmlunit.javascript.host.fetch.Fetch;
import org.htmlunit.javascript.host.fetch.Headers;
import org.htmlunit.javascript.host.media.MediaSource;
import org.htmlunit.javascript.host.media.SourceBuffer;
import org.htmlunit.javascript.host.media.SourceBufferList;
import org.htmlunit.javascript.host.xml.FormData;
import org.htmlunit.util.MimeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The scope for the execution of {@link Worker}s.
 *
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Rural Hunter
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/DedicatedWorkerGlobalScope">MDN Documentation</a>
 */
@JsxClass
public class DedicatedWorkerGlobalScope extends WorkerGlobalScope {

    private static final Logger LOG = LoggerFactory.getLogger(DedicatedWorkerGlobalScope.class);

    private static final Method GETTER_NAME;
    private static final Method SETTER_NAME;

    private Map<Class<? extends Scriptable>, Scriptable> prototypes_ = new HashMap<>();
    private final Window owningWindow_;
    private String origin_;
    private String name_;
    private final Worker worker_;
    private WorkerLocation workerLocation_;
    private URL workerUrl_;
    private WorkerNavigator workerNavigator_;

    static {
        try {
            GETTER_NAME = DedicatedWorkerGlobalScope.class.getDeclaredMethod("jsGetName");
            SETTER_NAME = DedicatedWorkerGlobalScope.class.getDeclaredMethod("jsSetName", Scriptable.class);
        }
        catch (NoSuchMethodException | SecurityException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * For prototype instantiation.
     */
    public DedicatedWorkerGlobalScope() {
        // prototype constructor
        super();
        owningWindow_ = null;
        origin_ = null;
        name_ = null;
        worker_ = null;
        workerLocation_ = null;
    }

    /**
     * Creates an instance of this object.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        // nothing to do
    }

    /**
     * Constructor.
     *
     * @param owningWindow the owning window
     * @param context the current context
     * @param webClient the {@link WebClient}
     * @param name the worker name
     * @param worker the started worker
     * @throws Exception in case of problem
     */
    DedicatedWorkerGlobalScope(final Window owningWindow, final Context context, final WebClient webClient,
            final String name, final Worker worker) throws Exception {
        super();

        final BrowserVersion browserVersion = webClient.getBrowserVersion();

        final TopLevel scope = context.initSafeStandardObjects(new TopLevel(this));
        this.setParentScope(scope);

        JavaScriptEngine.configureRhino(webClient, browserVersion, scope, this);

        final WorkerJavaScriptConfiguration jsConfig = WorkerJavaScriptConfiguration.getInstance(browserVersion);

        final ClassConfiguration config = jsConfig.getDedicatedWorkerGlobalScopeClassConfiguration();
        final HtmlUnitScriptable prototype = JavaScriptEngine.configureClass(config, scope);
        setPrototype(prototype);

        final Map<Class<? extends Scriptable>, Scriptable> prototypes = new HashMap<>();
        final Map<String, Scriptable> prototypesPerJSName = new HashMap<>();

        prototypes.put(config.getHostClass(), prototype);
        prototypesPerJSName.put(config.getClassName(), prototype);

        // configureGlobalThis() adds the function as constructor
        final FunctionObject functionObject =
                new HostConstructor(DedicatedWorkerGlobalScope.class.getSimpleName(),
                        config.getJsConstructor().getValue(), scope, config.getJsConstructorRequiredArguments());

        JavaScriptEngine.configureGlobalThis(scope, this, config, functionObject, jsConfig,
                browserVersion, prototypes, prototypesPerJSName);
        // remove some aliases
        delete("webkitURL");
        delete("WebKitCSSMatrix");

        // hack for the moment
        if (browserVersion.isFirefox()) {
            delete(MediaSource.class.getSimpleName());
            delete(SecurityPolicyViolationEvent.class.getSimpleName());
            delete(SourceBuffer.class.getSimpleName());
            delete(SourceBufferList.class.getSimpleName());
        }

        if (!webClient.getOptions().isWebSocketEnabled()) {
            delete("WebSocket");
        }

        URLSearchParams.NativeParamsIterator.init(context, scope, "URLSearchParams Iterator");
        FormData.FormDataIterator.init(context, scope, "FormData Iterator");
        Headers.HeadersIterator.init(context, scope);

        setPrototypes(prototypes);

        owningWindow_ = owningWindow;
        // the origin of the worker is the origin of the document creating it
        origin_ = DocumentOrigin.of(owningWindow.getWebWindow().getEnclosedPage()).serialize();

        name_ = name;
        defineProperty(scope, "name", null, GETTER_NAME, SETTER_NAME, ScriptableObject.READONLY);

        worker_ = worker;
        workerLocation_ = null;
    }

    /**
     * Returns the scope itself.
     *
     * @return this scope
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getSelf() {
        return this;
    }

    /**
     * Returns the {@code onmessage} event handler.
     *
     * @return the {@code onmessage} event handler
     */
    @JsxGetter
    public Function getOnmessage() {
        return getEventHandler(Event.TYPE_MESSAGE);
    }

    /**
     * Sets the {@code onmessage} event handler.
     *
     * @param onmessage the {@code onmessage} event handler
     */
    @JsxSetter
    public void setOnmessage(final Object onmessage) {
        setEventHandler(Event.TYPE_MESSAGE, onmessage);
    }

    /**
     * Returns the {@link WorkerLocation} associated with the worker.
     *
     * @return the worker location
     */
    @JsxGetter
    public WorkerLocation getLocation() {
        return workerLocation_;
    }

    /**
     * Returns the serialized origin of the worker (the origin of the creating document,
     * {@code null} for a worker created from a data: url).
     *
     * @return the origin
     */
    @JsxGetter
    public String getOrigin() {
        return origin_;
    }

    /**
     * Returns the {@link WorkerNavigator} associated with the worker.
     *
     * @return the worker navigator
     */
    @JsxGetter
    public WorkerNavigator getNavigator() {
        return workerNavigator_;
    }

    /**
     * Returns the {@code name} of the worker.
     *
     * @return the worker name
     */
    public String jsGetName() {
        return name_;
    }

    /**
     * Sets the {@code name} of the worker.
     *
     * @param name the new name
     */
    public void jsSetName(final Scriptable name) {
        name_ = JavaScriptEngine.toString(name);
    }

    /**
     * Posts a message to the {@link Worker} in the page's context.
     *
     * @param message the message to post
     */
    @JsxFunction
    public void postMessage(final Object message) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[DedicatedWorker] postMessage: " + message);
        }
        fireMessageEvent(worker_, owningWindow_.getPrototype(MessageEvent.class), message, "postMessage");
    }

    /**
     * Fires the message event at this scope; called for a message posted by the page.
     *
     * @param message the posted message
     */
    void messagePosted(final Object message) {
        fireMessageEvent(this, getPrototype(MessageEvent.class), message, "messagePosted");
    }

    /**
     * Fires the message event (async).
     *
     * @param target the target of the event, the {@link Worker} or the global scope of the worker
     * @param prototype the prototype of the event in the scope of the target
     * @param message the posted message
     * @param description the description of the job
     */
    private void fireMessageEvent(final EventTarget target, final Scriptable prototype, final Object message,
            final String description) {
        final TopLevel scope = getTopLevelScope(target.getParentScope());

        final MessageEvent event = new MessageEvent();
        event.setParentScope(scope);
        event.setPrototype(prototype);
        // the origin of a message between a worker and its owner is the empty string, there is no source
        event.initMessageEvent(Event.TYPE_MESSAGE, false, false, message, "", "",
                                    null, JavaScriptEngine.newArray(scope, 0));
        event.setTarget(target);

        final HtmlUnitContextFactory cf =
                owningWindow_.getWebWindow().getWebClient().getJavaScriptEngine().getContextFactory();
        final HtmlPage page = (HtmlPage) owningWindow_.getDocument().getPage();
        final ContextAction<Object> action = cx -> {
            // not while a script is running, the script might register the listeners
            synchronized (page.getScriptLock()) {
                target.fireEvent(event);
            }
            return null;
        };
        final JavaScriptJob job = new WorkerJob(cf, action,
                description + ": " + JavaScriptEngine.toString(message));

        owningWindow_.getWebWindow().getJobManager().addJob(job, page);
    }

    /**
     * Starts the process of fetching a resource from the network.
     *
     * @param input the resource to fetch - a url or a {@code Request}
     * @param init the options (optional)
     * @return a promise for the {@code Response}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WorkerGlobalScope/fetch">MDN Documentation</a>
     */
    @JsxFunction(length = 1)
    public NativePromise fetch(final Object input, final Object init) {
        return Fetch.fetch(this, input, init);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BrowserVersion getBrowserVersion() {
        if (owningWindow_ == null) {
            return null;
        }
        return owningWindow_.getBrowserVersion();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the window that created this worker.
     *
     * @return the window
     */
    public Window getOwningWindow() {
        return owningWindow_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the url of the worker script.
     *
     * @return the url or {@code null} if the script is not loaded so far
     */
    public URL getWorkerUrl() {
        return workerUrl_;
    }

    /**
     * Imports one or more external scripts into the worker's scope.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the script URL(s) to import
     * @param funObj the JS function called
     * @throws IOException in case of problem loading or executing the scripts
     */
    @JsxFunction(length = 0)
    public static void importScripts(final Context cx, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function funObj) throws IOException {
        final DedicatedWorkerGlobalScope workerScope =
                JavaScriptEngine.checkThis(thisObj, DedicatedWorkerGlobalScope.class);

        final WebClient webClient = workerScope.owningWindow_.getWebWindow().getWebClient();
        for (final Object arg : args) {
            final String url = JavaScriptEngine.toString(arg);
            workerScope.loadAndExecute(webClient, url, cx, true);
        }
    }

    void loadAndExecute(final WebClient webClient, final String url,
            final Context context, final boolean checkMimeType) throws IOException {
        final HtmlPage page = (HtmlPage) owningWindow_.getDocument().getPage();
        final URL fullUrl = page.getFullyQualifiedUrl(url);

        // like the browsers, a page not loaded from a file is not allowed to load a local file
        if (!page.isLocalResourceAccessAllowed(fullUrl)) {
            webClient.getIncorrectnessListener().notify("Not allowed to load local resource: " + fullUrl, this);
            if (webClient.getBrowserVersion().hasFeature(JS_WORKER_IMPORT_SCRIPTS_LOCAL_FILE_SECURITY_ERROR)) {
                throw JavaScriptEngine.asJavaScriptException(this,
                        "The operation is insecure.", DOMException.SECURITY_ERR);
            }
            throw JavaScriptEngine.asJavaScriptException(this,
                    "Failed to execute 'importScripts' on 'WorkerGlobalScope': The script at '" + fullUrl
                    + "' failed to load.", DOMException.NETWORK_ERR);
        }

        // the worker script itself (and not a script imported with importScripts())
        final boolean workerScript = workerUrl_ == null;
        if (workerScript) {
            workerUrl_ = fullUrl;
            if ("data".equals(fullUrl.getProtocol())) {
                // a worker created from a data: url has a new opaque origin
                origin_ = DocumentOrigin.NULL_ORIGIN;
            }
        }

        final WebRequest webRequest = new WebRequest(fullUrl);
        final WebResponse response = webClient.loadWebResponse(webRequest);

        if (workerScript) {
            // the worker script is fetched in mode 'same-origin'; a redirect to another
            // origin is a network error, the error event is fired and the script is not executed
            final URL responseUrl = response.getWebRequest().getUrl();
            if (!DocumentOrigin.of(page).isSameOriginRequest(responseUrl)) {
                webClient.getIncorrectnessListener().notify(
                        "Worker script redirected to another origin: " + responseUrl, this);
                worker_.fireErrorEvent(webClient, owningWindow_, page, "worker script redirected to another origin");
                return;
            }

            // blob: and data: urls are not checked
            if (responseUrl.getProtocol().startsWith("http")
                    && !MimeType.isJavascriptMimeType(response.getContentType())
                    && webClient.getBrowserVersion().hasFeature(JS_WORKER_WRONG_MIME_TYPE_FIRES_ERROR)) {
                webClient.getIncorrectnessListener().notify(
                        "Worker script '" + responseUrl + "' blocked because of the mime type '"
                        + response.getContentType() + "'", this);
                worker_.fireErrorEvent(webClient, owningWindow_, page, "worker script with a wrong mime type");
                return;
            }

            // location and base url are the url of the response (after a redirect)
            workerUrl_ = responseUrl;
            workerLocation_ = new WorkerLocation(responseUrl, origin_);
            initHostObject(workerLocation_);

            workerNavigator_ = new WorkerNavigator(webClient.getBrowserVersion());
            initHostObject(workerNavigator_);
        }
        if (checkMimeType && !MimeType.isJavascriptMimeType(response.getContentType())) {
            throw JavaScriptEngine.reportRuntimeError(
                    "NetworkError: importScripts response is not a javascript response");
        }

        Charset scriptCharset = StandardCharsets.UTF_8;
        if (webClient.getBrowserVersion().hasFeature(JS_WORKER_SCRIPT_HONORS_CHARSET_HEADER)) {
            final Charset headerCharset = response.getHeaderContentCharset();
            if (headerCharset != null) {
                scriptCharset = headerCharset;
            }
        }
        final String scriptCode = response.getContentAsString(scriptCharset);
        final AbstractJavaScriptEngine<?> javaScriptEngine = webClient.getJavaScriptEngine();

        final ContextAction<Object> action =
                cx -> javaScriptEngine.execute(page, getParentScope(), scriptCode, fullUrl.toExternalForm(), 1);

        final HtmlUnitContextFactory cf = javaScriptEngine.getContextFactory();

        if (context != null) {
            action.run(context);
        }
        else {
            final JavaScriptJob job = new WorkerJob(cf, action, "loadAndExecute " + url);
            owningWindow_.getWebWindow().getJobManager().addJob(job, page);
        }
    }

    /**
     * Sets a chunk of JavaScript to be invoked after the specified delay.
     * The invocation occurs only if the window is still open after the delay
     * and has not been replaced by another page.
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WorkerGlobalScope/setTimeout">MDN Documentation</a>
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method
     * @param function the function
     * @return the id of the created timer
     */
    @JsxFunction
    @JsxAnyReturnType
    public static Object setTimeout(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        return WindowOrWorkerGlobalScopeMixin.setTimeout(context,
                JavaScriptEngine.checkThis(thisObj, DedicatedWorkerGlobalScope.class).owningWindow_, args, function);
    }

    /**
     * Sets a chunk of JavaScript to be invoked repeatedly at the specified interval.
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WorkerGlobalScope/setInterval">MDN Documentation</a>
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method
     * @param function the function
     * @return the id of the created interval
     */
    @JsxFunction
    @JsxAnyReturnType
    public static Object setInterval(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        return WindowOrWorkerGlobalScopeMixin.setInterval(context,
                JavaScriptEngine.checkThis(thisObj, DedicatedWorkerGlobalScope.class).owningWindow_, args, function);
    }

    /**
     * Cancels a timeout set with
     * {@link #setTimeout(Context, VarScope, Scriptable, Object[], Function)}; unknown ids are ignored.
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WorkerGlobalScope/clearTimeout">MDN Documentation</a>
     *
     * @param timeoutId the id of the timeout
     */
    @JsxFunction(length = 0)
    public void clearTimeout(final int timeoutId) {
        owningWindow_.clearTimeout(timeoutId);
    }

    /**
     * Cancels an interval set with
     * {@link #setInterval(Context, VarScope, Scriptable, Object[], Function)}; unknown ids are ignored.
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WorkerGlobalScope/clearInterval">MDN Documentation</a>
     *
     * @param intervalId the id of the interval
     */
    @JsxFunction(length = 0)
    public void clearInterval(final int intervalId) {
        owningWindow_.clearInterval(intervalId);
    }

    /**
     * Returns the prototype object corresponding to the specified HtmlUnit class inside the worker scope.
     *
     * @param jsClass the class whose prototype is to be returned
     * @return the prototype object corresponding to the specified class
     */
    @Override
    public Scriptable getPrototype(final Class<? extends HtmlUnitScriptable> jsClass) {
        return prototypes_.get(jsClass);
    }

    /**
     * Sets the prototypes for HtmlUnit host classes.
     *
     * @param map a map of ({@link Class}, {@link Scriptable}) prototype entries
     */
    public void setPrototypes(final Map<Class<? extends Scriptable>, Scriptable> map) {
        prototypes_ = map;
    }
}
