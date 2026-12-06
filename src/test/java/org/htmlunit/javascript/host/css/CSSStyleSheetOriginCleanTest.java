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
package org.htmlunit.javascript.host.css;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.htmlunit.HttpHeader;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;

/**
 * Tests for the origin-clean flag of a stylesheet; the rules of a stylesheet loaded from
 * another origin can't be read by script.
 *
 * @author Vidya m
 * @see <a href="https://drafts.csswg.org/cssom/#concept-css-style-sheet-origin-clean-flag">
 *     CSSOM - origin-clean flag</a>
 */
public class CSSStyleSheetOriginCleanTest extends WebDriverTestCase {

    private static final String CSS = "#tester { color: red; }";

    // reads the rules of the sheet back
    private static final String READ_JS =
            "function read(sheet) {\n"
            + "  try { log('cssRules ' + (sheet.cssRules[0].cssText.indexOf('red') > -1)); }\n"
            + "  catch(e) { log('cssRules ' + e.name); }\n"
            + "  try { log('rules ' + (sheet.rules.length > 0)); } catch(e) { log('rules ' + e.name); }\n"
            + "  try { sheet.insertRule('a { color: blue; }', 0); log('insertRule ok'); }\n"
            + "  catch(e) { log('insertRule ' + e.name); }\n"
            + "  try { sheet.deleteRule(0); log('deleteRule ok'); } catch(e) { log('deleteRule ' + e.name); }\n"
            + "  try { sheet.addRule('a', 'color: blue'); log('addRule ok'); } catch(e) { log('addRule ' + e.name); }\n"
            + "  try { sheet.removeRule(0); log('removeRule ok'); } catch(e) { log('removeRule ' + e.name); }\n"
            + "}\n";

    @Override
    protected boolean needThreeConnections() {
        return true;
    }

    /**
     * The rules of a stylesheet of the same origin are readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules true", "rules true", "insertRule ok", "deleteRule ok", "addRule ok", "removeRule ok"})
    public void sameOrigin() throws Exception {
        setCss(URL_FIRST, "style.css", CSS);
        loadPageVerify("<link rel='stylesheet' href='style.css'>\n");
    }

    /**
     * The rules of a stylesheet of another origin are not readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void crossOrigin() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS);
        loadPageVerify("<link rel='stylesheet' href='" + URL_CROSS_ORIGIN_BASE + "style.css'>\n");
    }

    /**
     * A stylesheet of another origin is applied like before; only the rules are not readable.
     * The members that are not the rules stay readable also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "true", "stylesheet", "rgb(255, 0, 0)"})
    public void crossOriginIsStillApplied() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS);

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' href='" + URL_CROSS_ORIGIN_BASE + "style.css'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head><body>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + "  log(document.styleSheets.length);\n"
            + "  log(document.styleSheets[0].href.indexOf('style.css') > -1);\n"
            + "  log(document.styleSheets[0].ownerNode.rel);\n"
            + "  log(window.getComputedStyle(document.getElementById('tester'), null).color);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A stylesheet of the same origin redirecting to another origin is not readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void redirectToCrossOrigin() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS);
        setRedirect(new URL(URL_FIRST, "redirect"), new URL(URL_CROSS_ORIGIN_BASE, "style.css"));
        loadPageVerify("<link rel='stylesheet' href='redirect'>\n");
    }

    /**
     * A redirect chain from the origin of the page over another origin back to the origin of the
     * page is not readable (the response tainting stays opaque); only the redirect filter sees
     * the url in the middle.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void redirectOverCrossOriginBackToSameOrigin() throws Exception {
        setCss(URL_FIRST, "style.css", CSS);
        setRedirect(new URL(URL_FIRST, "redirect"), new URL(URL_CROSS_ORIGIN_BASE, "redirect"));
        setRedirect(new URL(URL_CROSS_ORIGIN_BASE, "redirect"), new URL(URL_FIRST, "style.css"));
        loadPageVerify("<link rel='stylesheet' href='redirect'>\n");
    }

    /**
     * With a Content-Security-Policy the redirect filter checks the policy and records the
     * cross-origin redirect.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void redirectOverCrossOriginBackToSameOriginWithPolicy() throws Exception {
        setCss(URL_FIRST, "style.css", CSS);
        setRedirect(new URL(URL_FIRST, "redirect"), new URL(URL_CROSS_ORIGIN_BASE, "redirect"));
        setRedirect(new URL(URL_CROSS_ORIGIN_BASE, "redirect"), new URL(URL_FIRST, "style.css"));
        loadPageVerify("<meta http-equiv='Content-Security-Policy' "
                    + "content=\"style-src 'self' http://localhost:" + PORT2 + "\">\n"
                + "<link rel='stylesheet' href='redirect'>\n");
    }

    /**
     * A redirect inside the origin of the page stays readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules true", "rules true", "insertRule ok", "deleteRule ok", "addRule ok", "removeRule ok"})
    public void redirectSameOrigin() throws Exception {
        setCss(URL_FIRST, "style.css", CSS);
        setRedirect(new URL(URL_FIRST, "redirect"), new URL(URL_FIRST, "style.css"));
        loadPageVerify("<link rel='stylesheet' href='redirect'>\n");
    }

    /**
     * A stylesheet of another origin with a matching Access-Control-Allow-Origin header and a
     * crossorigin attribute is readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules true", "rules true", "insertRule ok", "deleteRule ok", "addRule ok", "removeRule ok"})
    public void crossOriginAttributeWithCorsHeader() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS,
                new NameValuePair(HttpHeader.ACCESS_CONTROL_ALLOW_ORIGIN, "*"));
        loadPageVerify("<link rel='stylesheet' crossorigin='anonymous' href='"
                + URL_CROSS_ORIGIN_BASE + "style.css'>\n");
    }

    /**
     * The Access-Control-Allow-Origin header without crossorigin attribute; the stylesheet is
     * loaded in no-cors mode and is not readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void corsHeaderWithoutCrossOriginAttribute() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS,
                new NameValuePair(HttpHeader.ACCESS_CONTROL_ALLOW_ORIGIN, "*"));
        loadPageVerify("<link rel='stylesheet' href='" + URL_CROSS_ORIGIN_BASE + "style.css'>\n");
    }

    /**
     * The rules of a style element are readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules true", "rules true", "insertRule ok", "deleteRule ok", "addRule ok", "removeRule ok"})
    public void styleElement() throws Exception {
        loadPageVerify("<style>" + CSS + "</style>\n");
    }

    /**
     * The rules of a stylesheet of a data url are readable (the fetch of a data url is a
     * basic response).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules true", "rules true", "insertRule ok", "deleteRule ok", "addRule ok", "removeRule ok"})
    public void dataUrl() throws Exception {
        // '#' starts the fragment of the url, therefore it has to be encoded
        loadPageVerify("<link rel='stylesheet' href='data:text/css,"
                + CSS.replace(" ", "%20").replace("#", "%23") + "'>\n");
    }

    /**
     * A stylesheet imported from another origin is not readable, also if the importing
     * stylesheet has the origin of the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void crossOriginImport() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "imported.css", CSS);
        setCss(URL_FIRST, "style.css", "@import url('" + URL_CROSS_ORIGIN_BASE + "imported.css');");
        loadPageVerify("<link rel='stylesheet' href='style.css'>\n",
                "read(document.styleSheets[0].cssRules[0].styleSheet);\n", true);
    }

    /**
     * A stylesheet imported from the origin of the page is readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules true", "rules true", "insertRule ok", "deleteRule ok", "addRule ok", "removeRule ok"})
    public void sameOriginImport() throws Exception {
        setCss(URL_FIRST, "imported.css", CSS);
        setCss(URL_FIRST, "style.css", "@import url('imported.css');");
        loadPageVerify("<link rel='stylesheet' href='style.css'>\n",
                "read(document.styleSheets[0].cssRules[0].styleSheet);\n", true);
    }

    /**
     * A stylesheet of another origin redirecting back to the origin of the page is not readable
     * (the request url is cross-origin).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void crossOriginRedirectToSameOrigin() throws Exception {
        setCss(URL_FIRST, "style.css", CSS);
        setRedirect(new URL(URL_CROSS_ORIGIN_BASE, "redirect"), new URL(URL_FIRST, "style.css"));
        loadPageVerify("<link rel='stylesheet' href='" + URL_CROSS_ORIGIN_BASE + "redirect'>\n");
    }

    /**
     * A crossorigin attribute with an Access-Control-Allow-Origin header naming the origin of the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules true", "rules true", "insertRule ok", "deleteRule ok", "addRule ok", "removeRule ok"})
    public void crossOriginAttributeWithMatchingOrigin() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS,
                new NameValuePair(HttpHeader.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:" + PORT));
        loadPageVerify("<link rel='stylesheet' crossorigin href='" + URL_CROSS_ORIGIN_BASE + "style.css'>\n");
    }

    /**
     * crossorigin='use-credentials' needs the origin and Access-Control-Allow-Credentials.
     * Uses an own file name; a cached response of an earlier test would influence the result.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules true", "rules true", "insertRule ok", "deleteRule ok", "addRule ok", "removeRule ok"})
    public void crossOriginUseCredentials() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "credentials.css", CSS,
                new NameValuePair(HttpHeader.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:" + PORT),
                new NameValuePair(HttpHeader.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
        loadPageVerify("<link rel='stylesheet' crossorigin='use-credentials' href='"
                + URL_CROSS_ORIGIN_BASE + "credentials.css'>\n");
    }

    /**
     * With a crossorigin attribute a response failing the CORS check is a network error;
     * the stylesheet is empty (not only unreadable) and the error event is fired.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "false", "rgb(0, 0, 0)", "error"})
    @HtmlUnitNYI(CHROME = {"1", "false", "rgb(255, 0, 0)", "load"},
            EDGE = {"1", "false", "rgb(255, 0, 0)", "load"},
            FF = {"1", "false", "rgb(255, 0, 0)", "load"},
            FF_ESR = {"1", "false", "rgb(255, 0, 0)", "load"})
    public void crossOriginAttributeWithoutCorsHeader() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS);
        loadPageVerifyNotLoaded("<link id='l' rel='stylesheet' crossorigin='anonymous' href='"
                + URL_CROSS_ORIGIN_BASE + "style.css' onload='ev = \"load\"' onerror='ev = \"error\"'>\n");
    }

    /**
     * crossorigin='use-credentials' does not accept the wildcard origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "false", "rgb(0, 0, 0)", "error"})
    @HtmlUnitNYI(CHROME = {"1", "false", "rgb(255, 0, 0)", "load"},
            EDGE = {"1", "false", "rgb(255, 0, 0)", "load"},
            FF = {"1", "false", "rgb(255, 0, 0)", "load"},
            FF_ESR = {"1", "false", "rgb(255, 0, 0)", "load"})
    public void crossOriginUseCredentialsWildcard() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS,
                new NameValuePair(HttpHeader.ACCESS_CONTROL_ALLOW_ORIGIN, "*"),
                new NameValuePair(HttpHeader.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
        loadPageVerifyNotLoaded("<link id='l' rel='stylesheet' crossorigin='use-credentials' href='"
                + URL_CROSS_ORIGIN_BASE + "style.css' onload='ev = \"load\"' onerror='ev = \"error\"'>\n");
    }

    /**
     * A stylesheet imported by a style element from another origin is not readable
     * (the import is loaded without link).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void crossOriginImportFromStyleElement() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "imported.css", CSS);
        loadPageVerify("<style>@import url('" + URL_CROSS_ORIGIN_BASE + "imported.css');</style>\n",
                "read(document.styleSheets[0].cssRules[0].styleSheet);\n", true);
    }

    /**
     * An import redirected over another origin back to the origin of the page is not readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void importRedirectOverCrossOriginBackToSameOrigin() throws Exception {
        setCss(URL_FIRST, "imported.css", CSS);
        setCss(URL_FIRST, "style.css", "@import url('redirect');");
        setRedirect(new URL(URL_FIRST, "redirect"), new URL(URL_CROSS_ORIGIN_BASE, "redirect"));
        setRedirect(new URL(URL_CROSS_ORIGIN_BASE, "redirect"), new URL(URL_FIRST, "imported.css"));
        loadPageVerify("<link rel='stylesheet' href='style.css'>\n",
                "read(document.styleSheets[0].cssRules[0].styleSheet);\n", true);
    }

    /**
     * Same as above with a Content-Security-Policy (both redirect checks are combined).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cssRules SecurityError", "rules SecurityError", "insertRule SecurityError",
             "deleteRule SecurityError", "addRule SecurityError", "removeRule SecurityError"})
    public void importRedirectOverCrossOriginBackToSameOriginWithPolicy() throws Exception {
        setCss(URL_FIRST, "imported.css", CSS);
        setCss(URL_FIRST, "style.css", "@import url('redirect');");
        setRedirect(new URL(URL_FIRST, "redirect"), new URL(URL_CROSS_ORIGIN_BASE, "redirect"));
        setRedirect(new URL(URL_CROSS_ORIGIN_BASE, "redirect"), new URL(URL_FIRST, "imported.css"));
        loadPageVerify("<meta http-equiv='Content-Security-Policy' "
                    + "content=\"style-src 'self' http://localhost:" + PORT2 + "\">\n"
                + "<link rel='stylesheet' href='style.css'>\n",
                "read(document.styleSheets[0].cssRules[0].styleSheet);\n", true);
    }

    /**
     * The same cacheable stylesheet of another origin used twice; the second one
     * is taken from the cache and is not readable also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SecurityError", "SecurityError"})
    public void crossOriginCached() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "cached.css", CSS,
                new NameValuePair(HttpHeader.CACHE_CONTROL, "max-age=3600"));
        loadPageVerify("<link rel='stylesheet' href='" + URL_CROSS_ORIGIN_BASE + "cached.css'>\n"
                + "<link rel='stylesheet' href='" + URL_CROSS_ORIGIN_BASE + "cached.css'>\n",
                "for (var i = 0; i < 2; i++) {\n"
                + "  try { log(document.styleSheets[i].cssRules.length); } catch(e) { log(e.name); }\n"
                + "}\n");
    }

    /**
     * A cacheable stylesheet is readable for a page of its origin but not for a frame
     * of another origin using the same (cached) stylesheet.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "frame SecurityError"})
    public void cachedSheetInCrossOriginFrame() throws Exception {
        setCss(URL_FIRST, "cached.css", CSS, new NameValuePair(HttpHeader.CACHE_CONTROL, "max-age=3600"));

        final String frame = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' href='" + URL_FIRST + "cached.css'>\n"
            + "</head><body>\n"
            + "<script>\n"
            + "  var res;\n"
            + "  try { res = 'frame ' + document.styleSheets[0].cssRules.length; }\n"
            + "  catch(e) { res = 'frame ' + e.name; }\n"
            + "  parent.postMessage(res, '*');\n"
            + "</script>\n"
            + "</body></html>";
        getMockWebConnection().setResponse(new URL(URL_CROSS_ORIGIN_BASE, "frame.html"), frame);

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' href='cached.css'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<script>\n"
            + "  log(document.styleSheets[0].cssRules.length);\n"
            + "</script>\n"
            + "<iframe src='" + URL_CROSS_ORIGIN_BASE + "frame.html'></iframe>\n"
            + "</body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME.multipliedBy(4), getWebDriver(), getExpectedAlerts());
    }

    /**
     * A sandboxed frame (without allow-same-origin) has an opaque origin; also a stylesheet
     * from the url of the frame is not CORS-same-origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("frame SecurityError")
    @HtmlUnitNYI(CHROME = "frame 1", EDGE = "frame 1", FF = "frame 1", FF_ESR = "frame 1")
    public void sandboxedFrame() throws Exception {
        setCss(URL_FIRST, "style.css", CSS);

        final String frame = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' href='style.css'>\n"
            + "</head><body>\n"
            + "<script>\n"
            + "  var res;\n"
            + "  try { res = 'frame ' + document.styleSheets[0].cssRules.length; }\n"
            + "  catch(e) { res = 'frame ' + e.name; }\n"
            + "  parent.postMessage(res, '*');\n"
            + "</script>\n"
            + "</body></html>";
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), frame);

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe sandbox='allow-scripts' src='frame.html'></iframe>\n"
            + "</body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME.multipliedBy(4), getWebDriver(), getExpectedAlerts());
    }

    /**
     * A srcdoc frame has the origin of the parent; the stylesheet of the parent origin is readable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("frame 1")
    public void srcdocFrame() throws Exception {
        setCss(URL_FIRST, "style.css", CSS);

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe srcdoc=\"<link rel='stylesheet' href='" + URL_FIRST + "style.css'>"
            + "<script>try { parent.log('frame ' + document.styleSheets[0].cssRules.length); }"
            + "catch(e) { parent.log('frame ' + e.name); }</script>\"></iframe>\n"
            + "</body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME.multipliedBy(4), getWebDriver(), getExpectedAlerts());
    }

    /**
     * The error is a DOMException with the code SECURITY_ERR.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "18", "SecurityError"})
    public void crossOriginException() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS);
        loadPageVerify("<link rel='stylesheet' href='" + URL_CROSS_ORIGIN_BASE + "style.css'>\n",
                "try { document.styleSheets[0].cssRules; }\n"
                + "catch(e) { log(e instanceof DOMException); log(e.code); log(e.name); }\n");
    }

    /**
     * The members that are not rules stay usable for a stylesheet of another origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/css", "screen", "null", "null", "rgb(255, 0, 0)", "false", "true", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"undefined", "screen", "undefined", "undefined", "rgb(255, 0, 0)",
                           "undefined", "true", "rgb(255, 0, 0)"},
            EDGE = {"undefined", "screen", "undefined", "undefined", "rgb(255, 0, 0)",
                    "undefined", "true", "rgb(255, 0, 0)"},
            FF = {"undefined", "screen", "undefined", "undefined", "rgb(255, 0, 0)",
                  "undefined", "true", "rgb(255, 0, 0)"},
            FF_ESR = {"undefined", "screen", "undefined", "undefined", "rgb(255, 0, 0)",
                      "undefined", "true", "rgb(255, 0, 0)"})
    public void crossOriginOtherMembers() throws Exception {
        setCss(URL_CROSS_ORIGIN_BASE, "style.css", CSS);
        loadPageVerify("<link rel='stylesheet' media='screen' href='" + URL_CROSS_ORIGIN_BASE + "style.css'>\n",
                "var sheet = document.styleSheets[0];\n"
                + "var tester = document.getElementById('tester');\n"
                + "log(sheet.type);\n"
                + "log(sheet.media.mediaText);\n"
                + "log(sheet.ownerRule);\n"
                + "log(sheet.parentStyleSheet);\n"
                + "log(window.getComputedStyle(tester, null).color);\n"
                + "log(sheet.disabled);\n"
                + "sheet.disabled = true;\n"
                + "log(sheet.disabled);\n"
                + "log(window.getComputedStyle(tester, null).color);\n");
    }

    private void setCss(final URL base, final String path, final String css,
            final NameValuePair... headers) throws Exception {
        final List<NameValuePair> responseHeaders = new ArrayList<>();
        for (final NameValuePair header : headers) {
            responseHeaders.add(header);
        }
        getMockWebConnection().setResponse(new URL(base, path), css, 200, "OK", MimeType.TEXT_CSS, responseHeaders);
    }

    private void setRedirect(final URL from, final URL to) {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", to.toExternalForm()));
        getMockWebConnection().setResponse(from, "", 302, "Found", MimeType.TEXT_HTML, headers);
    }

    private void loadPageVerify(final String head) throws Exception {
        loadPageVerify(head, "read(document.styleSheets[0]);\n");
    }

    private void loadPageVerify(final String head, final String testJs) throws Exception {
        loadPageVerify(head, testJs, false);
    }

    /**
     * @param head the content of the head
     * @param testJs the script to run
     * @param onload if true the script runs after the load event (the imports of a linked
     *        stylesheet are not available before)
     */
    private void loadPageVerify(final String head, final String testJs, final boolean onload) throws Exception {
        final String js = onload ? "window.onload = function() {\n" + testJs + "};\n" : testJs;
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + head
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + READ_JS
            + "</script>\n"
            + "</head><body>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + js
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void loadPageVerifyNotLoaded(final String head) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var ev = 'none';\n"
            + "</script>\n"
            + head
            + "</head><body onload='log(ev)'>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + "  log(document.styleSheets.length);\n"
            + "  log(document.getElementById('l').sheet === null);\n"
            + "  log(window.getComputedStyle(document.getElementById('tester'), null).color);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}