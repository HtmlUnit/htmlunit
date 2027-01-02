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
package org.htmlunit.html;

import static org.htmlunit.html.DomElement.isAttributeDefined;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;

import org.htmlunit.FailingHttpStatusCodeException;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.WebWindow;
import org.htmlunit.html.HtmlPage.JavaScriptLoadResult;
import org.htmlunit.html.csp.ContentSecurityPolicy;
import org.htmlunit.javascript.AbstractJavaScriptEngine;
import org.htmlunit.javascript.PostponedAction;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.dom.Document;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.EventTarget;
import org.htmlunit.protocol.javascript.JavaScriptURLConnection;
import org.htmlunit.util.EncodingSniffer;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.StringUtils;
import org.htmlunit.xml.XmlPage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * A helper class to be used by elements which support {@link ScriptElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Ronny Shapiro
 * @author Sven Strickroth
 */
public final class ScriptElementSupport {

    private static final Logger LOG = LoggerFactory.getLogger(ScriptElementSupport.class);

    /** Invalid source attribute which should be ignored (used by JS libraries like jQuery). */
    private static final String SLASH_SLASH_COLON = "//:";

    private ScriptElementSupport() {
        // util class
    }

    /**
     * Support method that is called from the (html or svg) script and the link tag.
     *
     * @param script the ScriptElement to work for
     * @param postponed whether to use {@link org.htmlunit.javascript.PostponedAction} or not
     */
    public static void onAllChildrenAddedToPage(final ScriptElement script, final boolean postponed) {
        final DomElement element = (DomElement) script;
        if (element.getOwnerDocument() instanceof XmlPage) {
            preventExecutionIfComplete(script);
            return;
        }
        if (LOG.isDebugEnabled()) {
            LOG.debug("Script node added: " + element.asXml());
        }

        final SgmlPage page = element.getPage();
        final WebClient webClient = page.getWebClient();
        if (!webClient.isJavaScriptEngineEnabled()) {
            LOG.debug("Script found but not executed because javascript engine is disabled");
            return;
        }

        final String srcAttrib = script.getScriptSource();
        final boolean hasNoSrcAttrib = !isAttributeDefined(srcAttrib);
        // the defer attribute has only an effect for parser-inserted scripts; scripts inserted
        // by javascript (e.g. createElement() and appendChild()) ignore it (like the browsers)
        if (!hasNoSrcAttrib && script.isDeferred() && script.wasParserInserted()) {
            // HtmlPage.executeDeferredScriptsIfNeeded() will process these
            // directly after the load
            return;
        }

        final WebWindow webWindow = page.getEnclosingWindow();
        if (webWindow == null) {
            // e.g. a document created by DOMImplementation.createHTMLDocument()
            preventExecutionIfComplete(script);
        }
        else {
            final StringBuilder description = new StringBuilder()
                    .append("Execution of ")
                    .append(hasNoSrcAttrib ? "inline " : "external ")
                    .append(element.getClass().getSimpleName());
            if (!hasNoSrcAttrib) {
                description.append(" (").append(srcAttrib).append(')');
            }

            final HtmlPage htmlPage = page instanceof HtmlPage hp ? hp : null;
            final DocumentWriteState writeState = htmlPage == null ? null : htmlPage.getDocumentWriteState();

            final PostponedAction action = new PostponedAction(page, description.toString()) {
                @Override
                public void execute() {
                    // external scripts that are not parser-blocking (async, dynamically added)
                    // are not allowed to call document.write()
                    final boolean ignoreWrites = writeState != null && !hasNoSrcAttrib
                            && (element.getStartLineNumber() == -1 || element.hasAttribute("async"));
                    if (ignoreWrites) {
                        writeState.incrementIgnoreDestructiveWritesCounter();
                    }
                    try {
                        executeScriptIfNeeded(script, false, false);
                    }
                    finally {
                        if (ignoreWrites) {
                            writeState.decrementIgnoreDestructiveWritesCounter();
                        }
                    }
                }
            };

            final AbstractJavaScriptEngine<?> engine = webClient.getJavaScriptEngine();
            if (element.hasAttribute("async") && !hasNoSrcAttrib) {
                if (htmlPage != null && script.wasParserInserted() && htmlPage.isBeingParsed()) {
                    // real browsers continue parsing while the async script is downloaded
                    htmlPage.addScriptToExecuteAsSoonAsPossible(action);
                }
                else {
                    engine.addPostponedAction(action);
                }
            }
            else if (postponed && !hasNoSrcAttrib) {
                if (writeState != null && script.wasParserInserted()) {
                    // external script written by document.write(); blocks the parser until executed
                    engine.addPostponedAction(writeState.registerParsingBlockingScript(action));
                }
                else {
                    // scripts added by javascript (e.g. appendChild()) are not parser-blocking
                    engine.addPostponedAction(action);
                }
            }
            else if (postponed && writeState != null && script.wasParserInserted()
                        && writeState.postponeIfParserBlocked(action)) {
                // inline script written by document.write() while the parser
                // is blocked by an external script; an inline script added by javascript
                // is always executed immediately
                LOG.debug("Execution of written inline script postponed; parser is blocked by an external script");
            }
            else {
                final boolean parserScript = writeState != null && script.wasParserInserted();
                // added by the running script (e.g. appendChild() or document.write()); this is different from
                // the scripts of a document (e.g. in a frame) that is loaded while a script is running
                final boolean addedByRunningScript = engine != null && engine.isScriptRunning()
                        && (!parserScript || writeState.isInsertionPointDefined());
                if (parserScript) {
                    writeState.enterParserScript();
                }
                try {
                    action.execute();
                    // the postponed actions are processed at the end of the running script
                    if (engine != null && !addedByRunningScript) {
                        engine.processPostponedActions();
                    }
                }
                catch (final RuntimeException e) {
                    throw e;
                }
                catch (final Exception e) {
                    throw new RuntimeException(e);
                }
                finally {
                    if (parserScript) {
                        writeState.leaveParserScript();
                    }
                }
            }
        }
    }

    /**
     * The script was added to a document without scripting. From now on it is handled like an executed one; only
     * scripts without code or with a different type have another chance.
     */
    private static void preventExecutionIfComplete(final ScriptElement script) {
        final DomElement element = (DomElement) script;
        if ((isAttributeDefined(script.getScriptSource()) || !getScriptCode(element).isEmpty())
                && isJavaScript(element.getAttributeDirect("type"), element.getAttributeDirect("language"))
                // not inside of a template
                && element.getPage().isAncestorOf(element)) {
            script.setExecuted(true);
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Marks all (complete) scripts of the document as executed, they will never run. The content of templates is not
     * part of the document.
     *
     * @param page the document without scripting
     */
    public static void preventExecution(final SgmlPage page) {
        for (final DomNode node : page.getDescendants()) {
            if (node instanceof ScriptElement script) {
                preventExecutionIfComplete(script);
            }
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Marks all scripts inside the node (including the content of templates) as not executed; they will run when
     * they are added to the document.
     *
     * @param parent the node
     */
    public static void allowExecution(final DomNode parent) {
        for (final DomNode node : parent.getDescendants()) {
            if (node instanceof ScriptElement script) {
                script.setExecuted(false);
            }
            else if (node instanceof HtmlTemplate template) {
                allowExecution(template.getContent());
            }
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Executes this script node if necessary and/or possible.
     *
     * @param script the ScriptElement to work for
     * @param ignoreAttachedToPage don't do the isAttachedToPage check
     * @param ignorePageIsAncestor don't do the element.getPage().isAncestorOf(element) check
     */
    public static void executeScriptIfNeeded(final ScriptElement script, final boolean ignoreAttachedToPage,
            final boolean ignorePageIsAncestor) {
        try {
            doExecuteScriptIfNeeded(script, ignoreAttachedToPage, ignorePageIsAncestor);
        }
        finally {
            // fire the securitypolicyviolation events after the script was processed;
            // if a script is running, this is done at the end of the script execution
            final AbstractJavaScriptEngine<?> engine =
                    ((DomElement) script).getPage().getWebClient().getJavaScriptEngine();
            if (engine == null || !engine.isScriptRunning()) {
                ContentSecurityPolicy.firePendingViolations();
            }
        }
    }

    private static void doExecuteScriptIfNeeded(final ScriptElement script, final boolean ignoreAttachedToPage,
            final boolean ignorePageIsAncestor) {
        if (!isExecutionNeeded(script, ignoreAttachedToPage, ignorePageIsAncestor)) {
            return;
        }

        final String src = script.getScriptSource();
        final DomElement element = (DomElement) script;
        if (SLASH_SLASH_COLON.equals(src)) {
            executeEvent(element, Event.TYPE_ERROR);
            return;
        }

        final HtmlPage page = (HtmlPage) element.getPage();
        if (isAttributeDefined(src)) {
            if (!src.startsWith(JavaScriptURLConnection.JAVASCRIPT_PREFIX)) {
                // <script src="[url]"></script>
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Loading external JavaScript: " + src);
                }
                try {
                    script.setExecuted(true);

                    String scriptSrc = src;
                    if (page.getContentSecurityPolicy() != null) {
                        URL scriptUrl = null;
                        try {
                            // upgrade-insecure-requests of the Content-Security-Policy
                            final URL resolvedUrl = page.getFullyQualifiedUrl(src);
                            scriptUrl = ContentSecurityPolicy.upgradeInsecureRequest(page, resolvedUrl);
                            if (scriptUrl != resolvedUrl) {
                                scriptSrc = scriptUrl.toExternalForm();
                            }
                        }
                        catch (final MalformedURLException ignored) {
                            // handled by loadExternalJavaScriptFile()
                        }
                        if (scriptUrl != null
                                && !ContentSecurityPolicy.allowsExternalScript(page, element, scriptUrl)) {
                            executeEvent(element, Event.TYPE_ERROR);
                            return;
                        }
                    }

                    Charset charset = EncodingSniffer.toCharset(script.getScriptCharset());
                    if (charset == null) {
                        charset = page.getCharset();
                    }

                    final JavaScriptLoadResult result;
                    final Window win = page.getEnclosingWindow().getScriptableObject();
                    final Document doc = win.getDocument();
                    try {
                        doc.setCurrentScript(element.getScriptableObject());
                        result = page.loadExternalJavaScriptFile(scriptSrc, charset, script.isCrossorigin(), element);
                    }
                    finally {
                        doc.setCurrentScript(null);
                    }

                    if (result == JavaScriptLoadResult.SUCCESS) {
                        executeEvent(element, Event.TYPE_LOAD);
                    }
                    else if (result == JavaScriptLoadResult.DOWNLOAD_ERROR) {
                        executeEvent(element, Event.TYPE_ERROR);
                    }
                    else if (result == JavaScriptLoadResult.NO_CONTENT) {
                        executeEvent(element, Event.TYPE_LOAD);
                    }
                }
                catch (final FailingHttpStatusCodeException e) {
                    executeEvent(element, Event.TYPE_ERROR);
                    throw e;
                }
            }
        }
        else if (!getScriptCode(element).isEmpty()) {
            // <script>[code]</script>
            final Window win = page.getEnclosingWindow().getScriptableObject();
            final Document doc = win.getDocument();
            try {
                doc.setCurrentScript(element.getScriptableObject());
                executeInlineScript(script);
            }
            finally {
                doc.setCurrentScript(null);
            }
        }
    }

    /**
     * Indicates if script execution is necessary and/or possible.
     *
     * @param script the ScriptElement to work for
     * @param ignoreAttachedToPage don't do the isAttachedToPage check
     * @param ignorePageIsAncestor don't do the element.getPage().isAncestorOf(element) check
     * @return {@code true} if the script should be executed
     */
    private static boolean isExecutionNeeded(final ScriptElement script, final boolean ignoreAttachedToPage,
            final boolean ignorePageIsAncestor) {
        if (script.isExecuted() || script.wasCreatedByDomParser()) {
            return false;
        }

        final DomElement element = (DomElement) script;
        if (!ignoreAttachedToPage && !element.isAttachedToPage()) {
            return false;
        }

        // If JavaScript is disabled, we don't need to execute.
        final SgmlPage page = element.getPage();
        if (!page.getWebClient().isJavaScriptEnabled()) {
            return false;
        }

        // If innerHTML or outerHTML is being parsed
        final HtmlPage htmlPage = element.getHtmlPageOrNull();
        if (htmlPage != null && htmlPage.isParsingHtmlSnippet()) {
            return false;
        }

        // scripting is disabled for sandboxed documents without 'allow-scripts'
        // (iframe sandbox attribute or sandbox directive of the Content-Security-Policy)
        if (htmlPage != null && !htmlPage.isSandboxAllowed("allow-scripts")) {
            return false;
        }

        // If the script node is nested in an iframe, a noframes, or a noscript node, we don't need to execute.
        for (DomNode o = element; o != null; o = o.getParentNode()) {
            if (o instanceof HtmlInlineFrame || o instanceof HtmlNoFrames) {
                return false;
            }
        }

        // If the underlying page no longer owns its window, the client has moved on (possibly
        // because another script set window.location.href), and we don't need to execute.
        // Scripting is also disabled for documents without a window (e.g. created by DOMParser).
        if (page.getEnclosingWindow() == null || page.getEnclosingWindow().getEnclosedPage() != page) {
            return false;
        }

        // If the script language is not JavaScript, we can't execute.
        final String t = element.getAttributeDirect("type");
        final String l = element.getAttributeDirect("language");
        if (!isJavaScript(t, l)) {
            // Was at warn level before 2.46 but other types or tricky implementations with unsupported types
            // are common out there and too many peoples out there thinking the is the root of problems.
            // Browsers are also not warning about this.
            if (LOG.isDebugEnabled()) {
                LOG.debug("Script is not JavaScript (type: '" + t + "', language: '" + l + "'). Skipping execution.");
            }
            return false;
        }

        // If the script's root ancestor node is not the page, then the script is not a part of the page.
        // If it isn't yet part of the page, don't execute the script; it's probably just being cloned.
        return ignorePageIsAncestor || element.getPage().isAncestorOf(element);
    }

    /**
     * Returns true if a script with the specified type and language attributes is actually JavaScript.
     * According to <a href="http://www.w3.org/TR/REC-html40/types.html#h-6.7">W3C recommendation</a>
     * are content types case insensitive.<br>
     *
     * @param typeAttribute the type attribute specified in the script tag
     * @param languageAttribute the language attribute specified in the script tag
     * @return true if the script is JavaScript
     */
    public static boolean isJavaScript(final String typeAttribute, final String languageAttribute) {
        final String type = typeAttribute.trim();
        if (!StringUtils.isEmptyOrNull(type)) {
            return MimeType.isJavascriptMimeType(type);
        }

        if (!StringUtils.isEmptyOrNull(languageAttribute)) {
            return StringUtils.startsWithIgnoreCase(languageAttribute, "javascript");
        }
        return true;
    }

    private static void executeEvent(final DomElement element, final String type) {
        final EventTarget eventTarget = element.getScriptableObject();
        final Event event = new Event(element, type);

        eventTarget.initHostObject(event);

        eventTarget.executeEventLocally(event);
    }

    /**
     * Executes this script node as inline script.
     */
    private static void executeInlineScript(final ScriptElement script) {
        final DomElement element = (DomElement) script;
        final String forr = element.getAttributeDirect("for");
        String event = element.getAttributeDirect("event");
        // The event name can be like "onload" or "onload()".
        if (event.endsWith("()")) {
            event = event.substring(0, event.length() - 2);
        }

        final String scriptCode = getScriptCode(element);
        if (!isAttributeDefined(forr) || "onload".equals(event)) {
            final HtmlPage page = (HtmlPage) element.getPage();
            if (!ContentSecurityPolicy.allowsInlineScript(page, element, scriptCode)) {
                script.setExecuted(true);
                return;
            }

            final String url = element.getPage().getUrl().toExternalForm();
            final int line1 = element.getStartLineNumber();
            final int line2 = element.getEndLineNumber();
            final int col1 = element.getStartColumnNumber();
            final int col2 = element.getEndColumnNumber();
            final String desc = "script in " + url + " from (" + line1 + ", " + col1
                + ") to (" + line2 + ", " + col2 + ")";

            script.setExecuted(true);
            page.executeJavaScript(scriptCode, desc, line1);
        }
    }

    /**
     * Gets the script held within the script tag.
     */
    private static String getScriptCode(final DomElement element) {
        final StringBuilder scriptCode = new StringBuilder();
        for (final DomNode node : element.getChildren()) {
            if (node instanceof DomText domText) {
                scriptCode.append(domText.getData());
            }
        }
        return scriptCode.toString();
    }
}
