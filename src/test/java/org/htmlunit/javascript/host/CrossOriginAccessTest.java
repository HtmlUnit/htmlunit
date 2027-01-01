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

import java.net.URL;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for the access to the window and the location of a window with a document of
 * another origin (see {@link CrossOriginAccess}). The page is loaded from localhost,
 * the cross-origin frames from 127.0.0.1.
 *
 * @author Ronald Brill
 * @author Vidya m
 */
public class CrossOriginAccessTest extends WebDriverTestCase {

    private static final String FRAME_HTML = DOCTYPE_HTML
            + "<html><body><p>frame</p></body></html>";

    private static final String LINK =
            "<a id='a' target='%s' href=\"javascript:void(top.postMessage('executed', '*'))\">link</a>\n";

    // posts the result of the function (or the name of the exception) to the parent
    private static final String REPORT_JS =
            "function r(v) { parent.postMessage(String(v), '*'); }\n"
            + "function t(f) { try { r(f()); } catch(e) { r(e.name); } }\n";

    /**
     * The document of a cross-origin window is not accessible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void document() throws Exception {
        loadPageVerify(FRAME_HTML, "t(function() { return win.document; });\n");
    }

    /**
     * The contentDocument of a cross-origin frame is null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void contentDocument() throws Exception {
        loadPageVerify(FRAME_HTML, "log(frame.contentDocument);\n");
    }

    /**
     * Other properties of a cross-origin window are not accessible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SecurityError", "SecurityError", "SecurityError"})
    public void otherProperties() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { return win.name; });\n"
                + "t(function() { return win.history; });\n"
                + "t(function() { return win.addEventListener; });\n");
    }

    /**
     * The window properties accessible for every window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "0", "false", "true", "true", "null", "object"})
    public void allowedProperties() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { return win.window === win; });\n"
                + "t(function() { return win.self === win; });\n"
                + "t(function() { return win.frames === win; });\n"
                + "t(function() { return win.length; });\n"
                + "t(function() { return win.closed; });\n"
                + "t(function() { return win.top === window; });\n"
                + "t(function() { return win.parent === window; });\n"
                + "t(function() { return win.opener; });\n"
                + "t(function() { return typeof win.location; });\n");
    }

    /**
     * The window methods accessible for every window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function", "function", "function", "function"})
    public void allowedMethods() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { return typeof win.postMessage; });\n"
                + "t(function() { return typeof win.close; });\n"
                + "t(function() { return typeof win.focus; });\n"
                + "t(function() { return typeof win.blur; });\n");
    }

    /**
     * Setting a property of a cross-origin window is not allowed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void setProperty() throws Exception {
        loadPageVerify(FRAME_HTML, "t(function() { win.foo = 1; return 'set'; });\n");
    }

    /**
     * The in operator for a cross-origin window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "SecurityError"})
    public void inOperator() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { return 'postMessage' in win; });\n"
                + "t(function() { return 'document' in win; });\n");
    }

    /**
     * A cross-origin window is no thenable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "resolved true"})
    public void then() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { return win.then; });\n"
                + "Promise.resolve(win).then(function(w) { log('resolved ' + (w === win)); });\n");
    }

    /**
     * Converting a cross-origin window to a string calls toString().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    @HtmlUnitNYI(CHROME = "[object Window]",
            EDGE = "[object Window]",
            FF = "[object Window]",
            FF_ESR = "[object Window]")
    public void windowToString() throws Exception {
        loadPageVerify(FRAME_HTML, "t(function() { return String(win); });\n");
    }

    /**
     * The child windows of a cross-origin window are accessible by index and by name.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "object", "true"})
    public void childWindows() throws Exception {
        loadPageVerify(DOCTYPE_HTML
                + "<html><body><iframe name='inner' src='about:blank'></iframe></body></html>",
                "t(function() { return win.length; });\n"
                + "t(function() { return typeof win.inner; });\n"
                + "t(function() { return win[0] === win.inner; });\n");
    }

    /**
     * The href of a cross-origin location is not readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SecurityError", "SecurityError", "SecurityError"})
    public void locationRead() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { return win.location.href; });\n"
                + "t(function() { return win.location.pathname; });\n"
                + "t(function() { return String(win.location); });\n");
    }

    /**
     * Setting the href of a cross-origin location navigates the frame.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"set", "navigated"})
    public void locationHrefWrite() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { win.location.href = '" + navigatedUrl() + "'; return 'set'; });\n");
    }

    /**
     * The href of a cross-origin location is visible (it can be set).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void locationHrefIn() throws Exception {
        loadPageVerify(FRAME_HTML, "t(function() { return 'href' in win.location; });\n");
    }

    /**
     * Setting the location of a cross-origin window navigates the frame.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"set", "navigated"})
    public void windowLocationWrite() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { win.location = '" + navigatedUrl() + "'; return 'set'; });\n");
    }

    /**
     * The replace() method of a cross-origin location can be called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"replaced", "navigated"})
    public void locationReplace() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { win.location.replace('" + navigatedUrl() + "'); return 'replaced'; });\n");
    }

    /**
     * Setting other properties of a cross-origin location is not allowed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void locationHashWrite() throws Exception {
        loadPageVerify(FRAME_HTML, "t(function() { win.location.hash = 'abc'; return 'set'; });\n");
    }

    /**
     * Setting the location of a cross-origin window to a javascript: url does not run the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "SecurityError",
            FF = "set",
            FF_ESR = "set")
    public void locationJavaScriptUrlWrite() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { win.location = \"javascript:parent.postMessage('executed', '*')\";"
                + " return 'set'; });\n");
    }

    /**
     * The replace() method of a cross-origin location does not run a javascript: url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "SecurityError",
            FF = "replaced",
            FF_ESR = "replaced")
    public void locationReplaceJavaScriptUrl() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { win.location.replace(\"javascript:parent.postMessage('executed', '*')\");"
                + " return 'replaced'; });\n");
    }

    /**
     * Setting the src of a frame with a document of another origin to a javascript: url
     * does not run the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("set")
    public void frameSrcJavaScriptUrl() throws Exception {
        loadPageVerify(FRAME_HTML,
                "t(function() { frame.src = \"javascript:parent.postMessage('executed', '*')\";"
                + " return 'set'; });\n");
    }

    /**
     * Calling window.open() with a javascript: url for the cross-origin top window does not run
     * the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void frameWindowOpenJavaScriptUrlTop() throws Exception {
        loadPageVerify(frameScript("window.open(\"javascript:top.log('executed')\", '_top');\n"
                + "r('done');\n"), "");
    }

    /**
     * A link of a frame with a javascript: url and the cross-origin top window as target
     * does not run the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void frameAnchorJavaScriptUrlTop() throws Exception {
        loadPageVerify(DOCTYPE_HTML
                + "<html><head><script>\n"
                + REPORT_JS
                + "</script></head><body>\n"
                + "<a id='a' href=\"javascript:top.log('executed')\" target='_top'>a</a>\n"
                + "<script>\n"
                + "  document.getElementById('a').click();\n"
                + "  r('done');\n"
                + "</script></body></html>", "");
    }

    /**
     * The frame has no access to the document of the cross-origin parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void frameParentDocument() throws Exception {
        loadPageVerify(frameScript("t(function() { return parent.document; });\n"), "");
    }

    /**
     * The frame can't read the location of the cross-origin parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void frameParentLocationHref() throws Exception {
        loadPageVerify(frameScript("t(function() { return parent.location.href; });\n"), "");
    }

    /**
     * The frame can't call functions of the cross-origin parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void frameParentFunction() throws Exception {
        loadPageVerify(frameScript("t(function() { return parent.log('called'); });\n"), "");
    }

    /**
     * The frameElement of a frame with a cross-origin parent is null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void frameElement() throws Exception {
        loadPageVerify(frameScript("t(function() { return window.frameElement; });\n"), "");
    }

    /**
     * The scripts of a cross-origin frame added by a script of the parent have
     * access to their own document; the microtasks of the parent have access to
     * the document of the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"microtask 1", "frame 2"})
    public void frameAddedByScript() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_THIRD, "frame.html"),
                frameScript("r('frame ' + document.getElementsByTagName('p').length);\n"));

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "  function test() {\n"
            + "    Promise.resolve().then(function() {\n"
            + "      log('microtask ' + document.getElementsByTagName('p').length);\n"
            + "    });\n"
            + "    var frame = document.createElement('iframe');\n"
            + "    frame.src = '" + new URL(URL_THIRD, "frame.html") + "';\n"
            + "    document.body.appendChild(frame);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<p>parent</p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * A popup with a document of another origin has no access to the document of the opener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void popupOpenerDocument() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_THIRD, "popup.html"), DOCTYPE_HTML
                + "<html><head><script>\n"
                + "  try {\n"
                + "    opener.document;\n"
                + "    opener.postMessage('accessible', '*');\n"
                + "  } catch(e) { opener.postMessage(e.name, '*'); }\n"
                + "  window.close();\n"
                + "</script></head><body></body></html>");

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<a id='open' href='#' onclick='window.open(\"" + new URL(URL_THIRD, "popup.html")
                    + "\"); return false;'>open</a>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("open")).click();
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * A frame of the same origin is still accessible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"BODY", "false", "IFRAME"})
    public void sameOriginFrame() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), FRAME_HTML);

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test(frame) {\n"
            + "    var win = frame.contentWindow;\n"
            + "    log(win.document.body.tagName);\n"
            + "    log(frame.contentDocument == null);\n"
            + "    log(win.frameElement.tagName);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe src='frame.html' onload='test(this)'></iframe>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A document cannot relax its origin to a domain that is not a registrable domain suffix
     * of its host; the frame of the other origin stays inaccessible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SecurityError", "SecurityError"})
    public void documentDomainNoRegistrableDomainSuffix() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_THIRD, "frame.html"), DOCTYPE_HTML
                + "<html><head><script>\n"
                + "  try { document.domain = '127.0.0.1'; } catch(e) { /* ignore */ }\n"
                + "</script></head><body><p>frame</p></body></html>");

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function t(f) { try { log(f()); } catch(e) { log(e.name); } }\n"
            + "  function test(frame) {\n"
            + "    t(function() { document.domain = '127.0.0.1'; return 'relaxed'; });\n"
            + "    t(function() { return frame.contentWindow.document.body.tagName; });\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe src='" + new URL(URL_THIRD, "frame.html") + "' onload='test(this)'></iframe>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    private static String navigatedUrl() throws Exception {
        return new URL(URL_THIRD, "navigated.html").toExternalForm();
    }

    private static String frameScript(final String js) {
        return DOCTYPE_HTML
            + "<html><head><script>\n"
            + REPORT_JS
            + "</script></head><body><p>frame</p><p>frame</p>\n"
            + "<script>\n"
            + js
            + "</script></body></html>";
    }

    /**
     * Loads a page with a frame from 127.0.0.1 containing the given html; the given test code is
     * executed (once) when the frame is loaded. The variables 'frame' (the iframe element)
     * and 'win' (the contentWindow) are available; t(f) logs the result of f or the name of the
     * exception. All messages posted to the window are logged.
     */
    private void loadPageVerify(final String frameHtml, final String testJs) throws Exception {
        getMockWebConnection().setResponse(new URL(URL_THIRD, "frame.html"), frameHtml);
        getMockWebConnection().setResponse(new URL(URL_THIRD, "navigated.html"),
                frameScript("r('navigated');\n"));

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function t(f) { try { log(f()); } catch(e) { log(e.name); } }\n"
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "  var done = false;\n"
            + "  function test(frame) {\n"
            + "    if (done) { return; }\n"
            + "    done = true;\n"
            + "    var win = frame.contentWindow;\n"
            + testJs
            + "  }\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe src='" + new URL(URL_THIRD, "frame.html") + "' onload='test(this)'></iframe>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The case of the protocol, leading whitespace, and tabs or line breaks inside of the protocol are ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SecurityError", "SecurityError", "SecurityError", "SecurityError", "SecurityError"},
            FF = {"set", "set", "set", "set", "set"},
            FF_ESR = {"set", "set", "set", "set", "set"})
    public void locationJavaScriptUrlSpelling() throws Exception {
        loadPageVerify(FRAME_HTML, spellings("win.location = url;"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"set", "set", "set", "set", "set"})
    public void frameSrcJavaScriptUrlSpelling() throws Exception {
        loadPageVerify(FRAME_HTML, spellings("frame.src = url;"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "executed", "executed", "executed", "executed"})
    public void locationJavaScriptUrlSpellingSameOrigin() throws Exception {
        loadPageSameOriginVerify(spellings("win.location = url;"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "executed", "executed", "executed", "executed"})
    public void frameSrcJavaScriptUrlSpellingSameOrigin() throws Exception {
        loadPageSameOriginVerify(spellings("frame.src = url;"));
    }

    private static String spellings(final String js) {
        return "['javascript:', 'JavaScript:', ' javascript:', 'java\\tscript:', 'java\\nscript:'].forEach("
                + "function(protocol) {\n"
                + "  var url = protocol + \"void(parent.postMessage('executed', '*'))\";\n"
                + "  t(function() { " + js + " return 'set'; });\n"
                + "});\n";
    }

    /**
     * If the user clicks a link no script is running; the initiator of the navigation is the page of the link.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void userClicksFrameLinkTop() throws Exception {
        userClick(URL_THIRD, LINK.formatted("_top"), "", true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "done"})
    public void userClicksFrameLinkTopSameOrigin() throws Exception {
        userClick(URL_FIRST, LINK.formatted("_top"), "", true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "done"})
    public void userClicksFrameLinkSelf() throws Exception {
        userClick(URL_THIRD, LINK.formatted("_self"), "", true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void userClicksLinkToFrame() throws Exception {
        userClick(URL_THIRD, "", LINK.formatted("frame"), false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "done"})
    public void userClicksLinkToFrameSameOrigin() throws Exception {
        userClick(URL_FIRST, "", LINK.formatted("frame"), false);
    }

    // clicks the element with the id 'a'; the click on the button is the end of the test
    private void userClick(final URL frameOrigin, final String frameBody, final String body,
            final boolean clickInFrame) throws Exception {
        final URL frameUrl = new URL(frameOrigin, "frame.html");
        getMockWebConnection().setResponse(frameUrl,
                DOCTYPE_HTML + "<html><body><p>frame</p>\n" + frameBody + "</body></html>");

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<button id='done' onclick=\"window.postMessage('done', '*')\">done</button>\n"
            + body
            + "<iframe name='frame' src='" + frameUrl + "'></iframe>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        if (clickInFrame) {
            driver.switchTo().frame("frame");
        }
        driver.findElement(By.id("a")).click();
        driver.switchTo().defaultContent();
        driver.findElement(By.id("done")).click();
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The document of a sandboxed frame has an opaque origin if there is no 'allow-same-origin'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"allow-scripts allow-same-origin", "done"})
    public void sandboxedFrameJavaScriptUrl() throws Exception {
        final StringBuilder frames = new StringBuilder();
        for (final String sandbox : new String[] {"allow-scripts", "allow-scripts allow-same-origin"}) {
            frames.append("<iframe sandbox='").append(sandbox)
                .append("' src=\"javascript:void(parent.postMessage('").append(sandbox).append("', '*'))\"></iframe>\n");
        }

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "</script>\n"
            + "</head><body onload=\"setTimeout(function() { log('done'); }, 200)\">\n"
            + frames
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * A script loads a page of another origin into a frame; the initiator of the navigation of the
     * inner frame is this page and not the one of the running script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"set", "executed"})
    public void innerFrameJavaScriptUrl() throws Exception {
        final URL innerUrl = new URL(URL_THIRD, "inner.html");
        getMockWebConnection().setResponse(innerUrl, DOCTYPE_HTML
                + "<html><body><iframe src=\"javascript:void(top.postMessage('executed', '*'))\"></iframe>"
                + "</body></html>");
        loadPageVerify(FRAME_HTML, "t(function() { frame.src = '" + innerUrl + "'; return 'set'; });\n");
    }

    private void loadPageSameOriginVerify(final String testJs) throws Exception {
        final URL frameUrl = new URL(URL_FIRST, "frame.html");
        getMockWebConnection().setResponse(frameUrl, FRAME_HTML);

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function t(f) { try { f(); } catch(e) { log(e.name); } }\n"
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "  var done = false;\n"
            + "  function test(frame) {\n"
            + "    if (done) { return; }\n"
            + "    done = true;\n"
            + "    var win = frame.contentWindow;\n"
            + testJs
            + "  }\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe name='frame' src='" + frameUrl + "' onload='test(this)'></iframe>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The script of a form action runs in the target window; this is not done for a document of another origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void userSubmitsFormToFrame() throws Exception {
        userClick(URL_THIRD, "",
                "<form target='frame' action=\"javascript:void(top.postMessage('executed', '*'))\">"
                + "<button id='a'>submit</button></form>\n", false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "done"})
    public void userSubmitsFormToFrameSameOrigin() throws Exception {
        userClick(URL_FIRST, "",
                "<form target='frame' action=\"javascript:void(top.postMessage('executed', '*'))\">"
                + "<button id='a'>submit</button></form>\n", false);
    }
}
