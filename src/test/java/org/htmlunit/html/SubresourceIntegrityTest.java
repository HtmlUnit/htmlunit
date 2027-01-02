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

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.htmlunit.HttpHeader;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@code integrity} attribute of script and link elements.
 *
 * @author koumei7s (github.com/koumei7s)
 * @see <a href="https://w3c.github.io/webappsec-subresource-integrity/">Subresource Integrity</a>
 */
public class SubresourceIntegrityTest extends WebDriverTestCase {

    private static final String JS = "log('executed');";
    private static final String CSS = "#tester { color: rgb(255, 0, 0); }";
    private static final String LOG_COLOR = "<script>\n"
            + "  window.addEventListener('load', function() {\n"
            + "    log(window.getComputedStyle(document.getElementById('tester'), null).color);\n"
            + "  });\n"
            + "</script>\n";

    @Override
    protected boolean needThreeConnections() {
        return true;
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "load"})
    public void scriptMatch() throws Exception {
        script(hash("SHA-256", JS));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void scriptMismatch() throws Exception {
        script(hash("SHA-256", "other"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "load"})
    public void scriptOneOfTwoHashesMatches() throws Exception {
        script(hash("SHA-384", "other") + " " + hash("SHA-384", JS));
    }

    /**
     * Only the hashes of the strongest algorithm are used.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void scriptOnlyWeakerHashMatches() throws Exception {
        script(hash("SHA-256", JS) + " " + hash("SHA-512", "other"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "load"})
    public void scriptUnsupportedAlgorithm() throws Exception {
        script("md5-AAAA");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "load"})
    public void scriptEmptyIntegrity() throws Exception {
        script("");
    }

    /**
     * The content of another origin can't be checked without CORS.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void scriptCrossOriginWithoutCors() throws Exception {
        resource(URL_CROSS_ORIGIN, JS, MimeType.TEXT_JAVASCRIPT, "*");
        load(scriptTag(URL_CROSS_ORIGIN.toExternalForm(), hash("SHA-256", JS), ""));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "load"})
    public void scriptCrossOriginCorsAllowed() throws Exception {
        resource(URL_CROSS_ORIGIN, JS, MimeType.TEXT_JAVASCRIPT, "*");
        load(scriptTag(URL_CROSS_ORIGIN.toExternalForm(), hash("SHA-256", JS), "crossorigin"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void scriptCrossOriginCorsMismatch() throws Exception {
        resource(URL_CROSS_ORIGIN, JS, MimeType.TEXT_JAVASCRIPT, "*");
        load(scriptTag(URL_CROSS_ORIGIN.toExternalForm(), hash("SHA-256", "other"), "crossorigin"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void scriptCrossOriginCorsNotAllowed() throws Exception {
        resource(URL_CROSS_ORIGIN, JS, MimeType.TEXT_JAVASCRIPT, null);
        load(scriptTag(URL_CROSS_ORIGIN.toExternalForm(), hash("SHA-256", JS), "crossorigin"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void scriptRedirectToCrossOriginWithoutCors() throws Exception {
        resource(URL_CROSS_ORIGIN, JS, MimeType.TEXT_JAVASCRIPT, "*");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "redirect"), "", 302, "Found", null,
                List.of(new NameValuePair("Location", URL_CROSS_ORIGIN.toExternalForm())));
        load(scriptTag("redirect", hash("SHA-256", JS), ""));
    }

    /**
     * The second script has the same url but another hash.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "load", "error", "executed", "load"})
    public void scriptUsedMoreThanOnce() throws Exception {
        resource(new URL(URL_FIRST, "res"), JS, MimeType.TEXT_JAVASCRIPT, null);
        load(scriptTag("res", hash("SHA-256", JS), "")
                + scriptTag("res", hash("SHA-256", "other"), "")
                + scriptTag("res", hash("SHA-256", JS), ""));
    }

    /**
     * The response is from the cache.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "load", "error"})
    public void scriptFromCache() throws Exception {
        final List<NameValuePair> headers = List.of(new NameValuePair("Cache-Control", "max-age=3600"));
        final URL url = new URL(URL_FIRST, "res");
        getMockWebConnection().setResponse(url, JS, 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);
        final String[] expected = getExpectedAlerts();

        loadPage2(page(scriptTag(url.toExternalForm(), hash("SHA-256", JS), "")));
        verifyTitle2(getWebDriver(), expected[0], expected[1]);

        loadPage2(page(scriptTag(url.toExternalForm(), hash("SHA-256", "other"), "")), URL_SECOND);
        verifyTitle2(getWebDriver(), expected[2]);
        assertEquals(3, getMockWebConnection().getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"appended", "error"})
    public void scriptAddedByScript() throws Exception {
        resource(new URL(URL_FIRST, "res"), JS, MimeType.TEXT_JAVASCRIPT, null);
        load("<script>\n"
                + "  var s = document.createElement('script');\n"
                + "  s.integrity = '" + hash("SHA-256", "other") + "';\n"
                + "  s.onload = function() { log('load'); };\n"
                + "  s.onerror = function() { log('error'); };\n"
                + "  s.src = 'res';\n"
                + "  document.head.appendChild(s);\n"
                + "  log('appended');\n"
                + "</script>\n");
    }

    /**
     * A policy is able to allow external scripts by hash; this relies on the check of the content.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void scriptMismatchAllowedByPolicy() throws Exception {
        policy(JS + " // changed");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "load"})
    public void scriptMatchAllowedByPolicy() throws Exception {
        policy(JS);
    }

    private void policy(final String content) throws Exception {
        final String integrity = hash("SHA-256", JS);
        resource(new URL(URL_FIRST, "res"), content, MimeType.TEXT_JAVASCRIPT, null);

        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script nonce='n'>\n"
                + LOG_TITLE_FUNCTION
                + "  var s = document.createElement('script');\n"
                + "  s.integrity = '" + integrity + "';\n"
                + "  s.onload = function() { log('load'); };\n"
                + "  s.onerror = function() { log('error'); };\n"
                + "  s.src = 'res';\n"
                + "  document.head.appendChild(s);\n"
                + "</script>\n"
                + "</head><body></body></html>";
        getMockWebConnection().setResponse(URL_FIRST, html, 200, "OK", MimeType.TEXT_HTML,
                List.of(new NameValuePair("Content-Security-Policy", "script-src 'nonce-n' '" + integrity + "'")));
        loadPage2(URL_FIRST, StandardCharsets.UTF_8);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"load", "rgb(255, 0, 0)"})
    public void styleSheetMatch() throws Exception {
        styleSheet(hash("SHA-512", CSS));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"error", "rgb(0, 0, 0)"})
    public void styleSheetMismatch() throws Exception {
        styleSheet(hash("SHA-512", "other"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"error", "rgb(0, 0, 0)"})
    public void styleSheetCrossOriginWithoutCors() throws Exception {
        resource(URL_CROSS_ORIGIN, CSS, MimeType.TEXT_CSS, "*");
        load(linkTag(URL_CROSS_ORIGIN.toExternalForm(), hash("SHA-256", CSS), "") + LOG_COLOR);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"load", "rgb(255, 0, 0)"})
    public void styleSheetCrossOriginCorsAllowed() throws Exception {
        resource(URL_CROSS_ORIGIN, CSS, MimeType.TEXT_CSS, "*");
        load(linkTag(URL_CROSS_ORIGIN.toExternalForm(), hash("SHA-256", CSS), "crossorigin") + LOG_COLOR);

        final String origin = URL_FIRST.toExternalForm().substring(0, URL_FIRST.toExternalForm().length() - 1);
        assertEquals(origin, getMockWebConnection().getLastAdditionalHeaders().get(HttpHeader.ORIGIN));
    }

    /**
     * The second style sheet has the same url but another hash.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"load", "error"})
    public void styleSheetUsedMoreThanOnce() throws Exception {
        resource(new URL(URL_FIRST, "res"), CSS, MimeType.TEXT_CSS, null);
        load(linkTag("res", hash("SHA-256", CSS), "") + linkTag("res", hash("SHA-256", "other"), ""));
    }

    private void script(final String integrity) throws Exception {
        resource(new URL(URL_FIRST, "res"), JS, MimeType.TEXT_JAVASCRIPT, null);
        load(scriptTag("res", integrity, ""));
    }

    private void styleSheet(final String integrity) throws Exception {
        resource(new URL(URL_FIRST, "res"), CSS, MimeType.TEXT_CSS, null);
        load(linkTag("res", integrity, "") + LOG_COLOR);
    }

    private static String scriptTag(final String src, final String integrity, final String attributes) {
        return "<script src='" + src + "' integrity='" + integrity + "' " + attributes
                + " onload='log(\"load\")' onerror='log(\"error\")'></script>\n";
    }

    private static String linkTag(final String href, final String integrity, final String attributes) {
        return "<link rel='stylesheet' href='" + href + "' integrity='" + integrity + "' " + attributes
                + " onload='log(\"load\")' onerror='log(\"error\")'>\n";
    }

    private void resource(final URL url, final String content, final String contentType, final String allowOrigin)
            throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        if (allowOrigin != null) {
            headers.add(new NameValuePair(HttpHeader.ACCESS_CONTROL_ALLOW_ORIGIN, allowOrigin));
        }
        getMockWebConnection().setResponse(url, content, 200, "OK", contentType, headers);
    }

    private static String page(final String head) {
        return DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n" + LOG_TITLE_FUNCTION + "</script>\n"
                + head
                + "</head><body><div id='tester'>tester</div></body></html>";
    }

    private void load(final String head) throws Exception {
        loadPage2(page(head));
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    private static String hash(final String algorithm, final String content) throws Exception {
        final byte[] digest = MessageDigest.getInstance(algorithm).digest(content.getBytes(StandardCharsets.UTF_8));
        return algorithm.replace("SHA-", "sha") + '-' + Base64.getEncoder().encodeToString(digest);
    }
}
