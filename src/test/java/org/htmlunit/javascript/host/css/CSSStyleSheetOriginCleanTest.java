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
        loadPageVerify("<link rel='stylesheet' href='data:text/css," + CSS.replace(" ", "%20") + "'>\n");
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
                "read(document.styleSheets[0].cssRules[0].styleSheet);\n");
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
                "read(document.styleSheets[0].cssRules[0].styleSheet);\n");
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
            + testJs
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
