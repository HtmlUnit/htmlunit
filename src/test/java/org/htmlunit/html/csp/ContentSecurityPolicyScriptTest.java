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
package org.htmlunit.html.csp;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.htmlunit.HttpHeader;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for the Content-Security-Policy directives controlling scripts
 * (script-src, script-src-elem, default-src, nonces, hashes, 'unsafe-inline', 'unsafe-eval',
 * 'strict-dynamic') and the securitypolicyviolation event.
 * <p>
 * Every page includes the external script 'harness.js'; it defines the log() function
 * and logs all securitypolicyviolation events. The policies used by the tests
 * allow this script ('self', {@link #HARNESS_SRC} or 'nonce-harness').
 * </p>
 *
 * @author Ronald Brill
 */
public class ContentSecurityPolicyScriptTest extends WebDriverTestCase {

    private static final String INLINE_SCRIPT = "<script>log('inline');</script>\n";

    private static final String HEADER_REPORT_ONLY = "Content-Security-Policy-Report-Only";

    /** Source expression matching only the harness script. */
    private static final String HARNESS_SRC = "http://localhost:" + PORT + "/harness.js";

    private static final String HARNESS_JS = LOG_WINDOW_NAME_FUNCTION
            + "document.addEventListener('securitypolicyviolation', function(e) {\n"
            + "  log('violation ' + e.violatedDirective + ' ' + e.blockedURI);\n"
            + "});\n";

    @Override
    protected boolean needThreeConnections() {
        return true;
    }

    /**
     * Without a policy all scripts are executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void noPolicy() throws Exception {
        loadPageVerify(null, "", INLINE_SCRIPT);
    }

    /**
     * Inline scripts are blocked by script-src 'self'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void inline_scriptSrcSelf() throws Exception {
        loadPageVerify("script-src 'self'", "", INLINE_SCRIPT);
    }

    /**
     * Inline scripts are allowed by 'unsafe-inline'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void inline_scriptSrcUnsafeInline() throws Exception {
        loadPageVerify("script-src 'self' 'unsafe-inline'", "", INLINE_SCRIPT);
    }

    /**
     * The default-src directive is used if there is no script-src.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void inline_defaultSrcSelf() throws Exception {
        loadPageVerify("default-src 'self'", "", INLINE_SCRIPT);
    }

    /**
     * The script-src directive overrides default-src.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void inline_defaultSrcUnsafeInlineScriptSrcSelf() throws Exception {
        loadPageVerify("default-src 'self' 'unsafe-inline'; script-src 'self'", "", INLINE_SCRIPT);
    }

    /**
     * The script-src-elem directive overrides script-src for script elements.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void inline_scriptSrcElem() throws Exception {
        loadPageVerify("script-src 'self'; script-src-elem 'self' 'unsafe-inline'", "", INLINE_SCRIPT);
    }

    /**
     * Inline script with matching nonce.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void inline_nonce() throws Exception {
        loadPageVerify("script-src 'self' 'nonce-abc123'", "",
                "<script nonce='abc123'>log('inline');</script>\n");
    }

    /**
     * Inline script with an invalid nonce (not base64); the source expression is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void inline_nonceInvalid() throws Exception {
        loadPageVerify("script-src 'self' 'nonce-abc!d'", "",
                "<script nonce='abc!d'>log('inline');</script>\n");
    }

    /**
     * Inline script with wrong nonce.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void inline_nonceWrong() throws Exception {
        loadPageVerify("script-src 'self' 'nonce-abc123'", "",
                "<script nonce='xyz'>log('inline');</script>\n");
    }

    /**
     * 'unsafe-inline' is ignored if the policy contains a nonce.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void inline_nonceDisablesUnsafeInline() throws Exception {
        loadPageVerify("script-src 'self' 'unsafe-inline' 'nonce-abc123'", "", INLINE_SCRIPT);
    }

    /**
     * Inline script with matching hash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void inline_hash() throws Exception {
        final String script = "log('inline');";
        loadPageVerify("script-src 'self' '" + sha256(script) + "'", "",
                "<script>" + script + "</script>\n");
    }

    /**
     * Inline script with not matching hash (whitespace is part of the hash).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void inline_hashWrong() throws Exception {
        final String script = "log('inline');";
        loadPageVerify("script-src 'self' '" + sha256(script) + "'", "",
                "<script> " + script + "</script>\n");
    }

    /**
     * Inline script created by an allowed script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"external", "violation script-src-elem inline"})
    public void inline_dynamicallyCreated() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "var s = document.createElement('script');\n"
                + "s.text = \"log('dynamic');\";\n"
                + "document.body.appendChild(s);\n"
                + "log('external');\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * External script from the same origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("external")
    public void external_self() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"), "log('external');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * External script from a different origin, 'self' only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem http://localhost:22223/test.js")
    public void external_selfCrossOrigin() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_CROSS_ORIGIN_BASE, "test.js"), "log('external');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "",
                "<script src='" + URL_CROSS_ORIGIN_BASE + "test.js'></script>\n");
    }

    /**
     * External script from a different origin listed as host source.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("external")
    public void external_hostSource() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_CROSS_ORIGIN_BASE, "test.js"), "log('external');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' http://localhost:" + PORT2, "",
                "<script src='" + URL_CROSS_ORIGIN_BASE + "test.js'></script>\n");
    }

    /**
     * External script, script-src 'none' (the harness script is allowed by its url).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem http://localhost:22222/test.js")
    public void external_none() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"), "log('external');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src " + HARNESS_SRC, "", "<script src='test.js'></script>\n");
    }

    /**
     * External script from a different origin with matching nonce.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("external")
    public void external_nonce() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_CROSS_ORIGIN_BASE, "test.js"), "log('external');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' 'nonce-abc123'", "",
                "<script src='" + URL_CROSS_ORIGIN_BASE + "test.js' nonce='abc123'></script>\n");
    }

    /**
     * 'strict-dynamic': scripts created by a trusted script are allowed,
     * parser inserted scripts without nonce are blocked.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"violation script-src-elem http://localhost:22222/parser.js", "dynamic"})
    public void external_strictDynamic() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "loader.js"),
                "var s = document.createElement('script');\n"
                + "s.src = 'dynamic.js';\n"
                + "document.head.appendChild(s);\n",
                MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "dynamic.js"), "log('dynamic');",
                MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "parser.js"), "log('parser');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' 'nonce-harness' 'nonce-abc123' 'strict-dynamic'", "",
                "<script src='parser.js'></script>\n"
                + "<script src='loader.js' nonce='abc123'></script>\n");
    }

    /**
     * Inline script with matching sha384 hash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void inline_hashSha384() throws Exception {
        final String script = "log('inline');";
        loadPageVerify("script-src 'self' '" + hash("SHA-384", "sha384", script) + "'", "",
                "<script>" + script + "</script>\n");
    }

    /**
     * Inline script with matching sha512 hash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void inline_hashSha512() throws Exception {
        final String script = "log('inline');";
        loadPageVerify("script-src 'self' '" + hash("SHA-512", "sha512", script) + "'", "",
                "<script>" + script + "</script>\n");
    }

    /**
     * Inline script containing non ASCII characters; the hash is calculated from the UTF-8 bytes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline \u00E4\u00F6\u00FC")
    public void inline_hashNonAscii() throws Exception {
        final String script = "log('inline \u00e4\u00f6\u00fc');";
        loadPageVerify("script-src 'self' '" + sha256(script) + "'", "",
                "<script>" + script + "</script>\n");
    }

    /**
     * Inline script with a hash in upper case notation of the algorithm.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void inline_hashAlgorithmUpperCase() throws Exception {
        final String script = "log('inline');";
        loadPageVerify("script-src 'self' '" + sha256(script).replace("sha256-", "SHA256-") + "'", "",
                "<script>" + script + "</script>\n");
    }

    /**
     * A hash disables 'unsafe-inline'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inline",
             "violation script-src-elem inline"})
    public void inline_hashDisablesUnsafeInline() throws Exception {
        final String script = "log('inline');";
        loadPageVerify("script-src 'self' 'unsafe-inline' '" + sha256(script) + "'", "",
                "<script>" + script + "</script>\n"
                + "<script>log('other');</script>\n");
    }

    /**
     * 'strict-dynamic': a script written by document.write() of a trusted script is parser inserted
     * and therefore blocked.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem http://localhost:22222/written.js")
    public void strictDynamic_documentWrite() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "loader.js"),
                "document.write(\"<script src='written.js'><\\/script>\");\n",
                MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "written.js"), "log('written');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'nonce-harness' 'nonce-abc123' 'strict-dynamic'", "",
                "<script src='loader.js' nonce='abc123'></script>\n");
    }

    /**
     * 'strict-dynamic': 'self' is ignored for parser inserted scripts.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem http://localhost:22222/test.js")
    public void strictDynamic_ignoresSelf() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"), "log('external');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' 'nonce-harness' 'strict-dynamic'", "",
                "<script src='test.js'></script>\n");
    }

    /**
     * 'strict-dynamic': 'unsafe-inline' is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void strictDynamic_ignoresUnsafeInline() throws Exception {
        loadPageVerify("script-src 'nonce-harness' 'unsafe-inline' 'strict-dynamic'", "", INLINE_SCRIPT);
    }

    /**
     * 'strict-dynamic': a script created by a trusted script is allowed even from an other origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dynamic")
    public void strictDynamic_crossOrigin() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "loader.js"),
                "var s = document.createElement('script');\n"
                + "s.src = '" + URL_CROSS_ORIGIN_BASE + "dynamic.js';\n"
                + "document.head.appendChild(s);\n",
                MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_CROSS_ORIGIN_BASE, "dynamic.js"), "log('dynamic');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'nonce-harness' 'nonce-abc123' 'strict-dynamic'", "",
                "<script src='loader.js' nonce='abc123'></script>\n");
    }

    /**
     * 'strict-dynamic': an inline script created by a trusted script (text instead of src).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dynamic inline")
    public void strictDynamic_inlineCreated() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "loader.js"),
                "var s = document.createElement('script');\n"
                + "s.text = \"log('dynamic inline');\";\n"
                + "document.head.appendChild(s);\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'nonce-harness' 'nonce-abc123' 'strict-dynamic'", "",
                "<script src='loader.js' nonce='abc123'></script>\n");
    }

    /**
     * 'strict-dynamic' in default-src (without script-src); img-src allows the favicon
     * requested by Firefox.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dynamic")
    public void strictDynamic_defaultSrc() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "loader.js"),
                "var s = document.createElement('script');\n"
                + "s.src = 'dynamic.js';\n"
                + "document.head.appendChild(s);\n",
                MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "dynamic.js"), "log('dynamic');",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("default-src 'nonce-harness' 'nonce-abc123' 'strict-dynamic'; img-src 'self'", "",
                "<script src='loader.js' nonce='abc123'></script>\n");
    }

    /**
     * Event handler attributes are blocked by script-src 'self'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-attr inline")
    public void eventHandlerAttribute_scriptSrcSelf() throws Exception {
        final WebDriver driver = loadPage("script-src 'self'", "",
                "<button id='btn' onclick=\"log('click')\">click</button>\n");
        driver.findElement(By.id("btn")).click();
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Event handler attributes are allowed by 'unsafe-inline'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("click")
    public void eventHandlerAttribute_unsafeInline() throws Exception {
        final WebDriver driver = loadPage("script-src 'self' 'unsafe-inline'", "",
                "<button id='btn' onclick=\"log('click')\">click</button>\n");
        driver.findElement(By.id("btn")).click();
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Event handler attributes are allowed by 'unsafe-hashes' and the hash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("click")
    public void eventHandlerAttribute_unsafeHashes() throws Exception {
        final String handler = "log('click')";
        final WebDriver driver = loadPage("script-src 'self' 'unsafe-hashes' '" + sha256(handler) + "'", "",
                "<button id='btn' onclick=\"" + handler + "\">click</button>\n");
        driver.findElement(By.id("btn")).click();
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Event handlers set by an allowed script are not affected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("click")
    public void eventHandlerProperty() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "document.getElementById('btn').onclick = function() { log('click'); };",
                MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage("script-src 'self'", "",
                "<button id='btn'>click</button>\n"
                + "<script src='test.js'></script>\n");
        driver.findElement(By.id("btn")).click();
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Javascript urls are blocked by script-src 'self'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void javascriptUrl() throws Exception {
        final WebDriver driver = loadPage("script-src 'self'", "",
                "<a id='lnk' href=\"javascript:log('href')\">click</a>\n");
        driver.findElement(By.id("lnk")).click();
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Javascript urls are allowed by 'unsafe-inline'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("href")
    public void javascriptUrl_unsafeInline() throws Exception {
        final WebDriver driver = loadPage("script-src 'self' 'unsafe-inline'", "",
                "<a id='lnk' href=\"javascript:log('href')\">click</a>\n");
        driver.findElement(By.id("lnk")).click();
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Javascript urls as src of an iframe are blocked by script-src 'self'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void javascriptUrl_iframeSrc() throws Exception {
        loadPageVerify("script-src 'self'", "",
                "<iframe src=\"javascript:parent.log('iframe')\"></iframe>\n");
    }

    /**
     * Javascript urls opened by window.open() are blocked by script-src 'self'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void javascriptUrl_windowOpen() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "var w = window.open(\"javascript:opener.log('open')\", 'w');\n"
                + "setTimeout(function() { w.close(); }, 100);\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * Javascript urls as src of an iframe are allowed by 'unsafe-inline'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("iframe")
    public void javascriptUrl_iframeSrc_unsafeInline() throws Exception {
        loadPageVerify("script-src 'self' 'unsafe-inline'", "",
                "<iframe src=\"javascript:parent.log('iframe')\"></iframe>\n");
    }

    /**
     * A report only policy reports the javascript url of an iframe but does not block it.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"violation script-src-elem inline", "violation script-src-elem inline", "iframe"},
            FF = {"iframe", "violation script-src-elem inline", "violation script-src-elem inline"},
            FF_ESR = {"iframe", "violation script-src-elem inline", "violation script-src-elem inline"})
    @HtmlUnitNYI(CHROME = {"violation script-src-elem inline", "iframe"},
            EDGE = {"violation script-src-elem inline", "iframe"},
            FF = {"violation script-src-elem inline", "iframe"},
            FF_ESR = {"violation script-src-elem inline", "iframe"})
    public void javascriptUrl_iframeSrc_reportOnly() throws Exception {
        loadPageVerify(HEADER_REPORT_ONLY, "script-src 'self'", "",
                "<iframe src=\"javascript:parent.log('iframe')\"></iframe>\n");
    }

    /**
     * A blocked javascript url as src of an iframe; the iframe keeps its about:blank document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"violation script-src-elem inline", "about:blank", ""},
            FF = {"about:blank", "", "violation script-src-elem inline"},
            FF_ESR = {"about:blank", "", "violation script-src-elem inline"})
    public void javascriptUrl_iframeSrc_content() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.addEventListener('load', function() {\n"
                + "  var doc = document.getElementById('f').contentDocument;\n"
                + "  log(doc.URL);\n"
                + "  log(doc.body ? doc.body.innerHTML : 'no body');\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "",
                "<iframe id='f' src=\"javascript:'<b>executed</b>'\"></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * The result of the javascript url is the content of the iframe.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<b>executed</b>")
    public void javascriptUrl_iframeSrc_contentUnsafeInline() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.addEventListener('load', function() {\n"
                + "  var doc = document.getElementById('f').contentDocument;\n"
                + "  log(doc.body ? doc.body.innerHTML : 'no body');\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' 'unsafe-inline'", "",
                "<iframe id='f' src=\"javascript:'<b>executed</b>'\"></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * A blocked javascript url as src of a sandboxed iframe; the sandbox flags are applied to the about:blank document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"violation script-src-elem inline", "null"},
            FF = "null",
            FF_ESR = "null")
    @HtmlUnitNYI(CHROME = {"violation script-src-elem inline", "[object HTMLDocument]"},
            EDGE = {"violation script-src-elem inline", "[object HTMLDocument]"},
            FF = {"violation script-src-elem inline", "[object HTMLDocument]"},
            FF_ESR = {"violation script-src-elem inline", "[object HTMLDocument]"})
    public void javascriptUrl_iframeSrc_sandbox() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.addEventListener('load', function() {\n"
                + "  log(document.getElementById('f').contentDocument);\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "",
                "<iframe id='f' sandbox src=\"javascript:parent.log('iframe')\"></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * Setting a javascript url as src of an iframe from a script; the violation is reported after the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after", "violation script-src-elem inline"})
    public void javascriptUrl_iframeSrcFromScript() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "document.getElementById('f').src = \"javascript:parent.log('iframe')\";\n"
                + "log('after');\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "",
                "<iframe id='f'></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * Setting a javascript url as src of an iframe from a script; the javascript url is evaluated after the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after", "iframe"})
    @HtmlUnitNYI(CHROME = {"iframe", "after"},
            EDGE = {"iframe", "after"},
            FF = {"iframe", "after"},
            FF_ESR = {"iframe", "after"})
    public void javascriptUrl_iframeSrcFromScript_unsafeInline() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "document.getElementById('f').src = \"javascript:parent.log('iframe')\";\n"
                + "log('after');\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' 'unsafe-inline'", "",
                "<iframe id='f'></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * Javascript urls as src of a frame are blocked by script-src 'self'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void javascriptUrl_frameSrc() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script src='harness.js' nonce='harness'></script>\n"
            + "</head>\n"
            + "<frameset cols='50%,50%'>\n"
            + "  <frame src=\"javascript:parent.log('frame')\">\n"
            + "  <frame src='about:blank'>\n"
            + "</frameset></html>";

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(HttpHeader.CONTENT_SECURIRY_POLICY, "script-src 'self'"));
        getMockWebConnection().setResponse(URL_FIRST, html, 200, "OK", MimeType.TEXT_HTML, headers);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "harness.js"), HARNESS_JS,
                MimeType.TEXT_JAVASCRIPT);

        final WebDriver driver = loadPage2(URL_FIRST, ISO_8859_1);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Javascript urls opened by window.open() are allowed by 'unsafe-inline'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("open")
    public void javascriptUrl_windowOpen_unsafeInline() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "var w = window.open(\"javascript:opener.log('open')\", 'w');\n"
                + "setTimeout(function() { w.close(); }, 100);\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' 'unsafe-inline'", "", "<script src='test.js'></script>\n");
    }

    /**
     * A report only policy reports the javascript url opened by window.open() but does not block it.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"violation script-src-elem inline", "violation script-src-elem inline", "open"},
            FF = {"open", "violation script-src-elem inline", "violation script-src-elem inline"},
            FF_ESR = {"open", "violation script-src-elem inline", "violation script-src-elem inline"})
    @HtmlUnitNYI(CHROME = {"open", "violation script-src-elem inline"},
            EDGE = {"open", "violation script-src-elem inline"},
            FF = {"open", "violation script-src-elem inline"},
            FF_ESR = {"open", "violation script-src-elem inline"})
    public void javascriptUrl_windowOpen_reportOnly() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "var w = window.open(\"javascript:opener.log('open')\", 'w');\n"
                + "setTimeout(function() { w.close(); }, 100);\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify(HEADER_REPORT_ONLY, "script-src 'self'", "",
                "<script src='test.js'></script>\n");
    }

    /**
     * A blocked javascript url opened by window.open(); Firefox opens the window with about:blank,
     * Chrome returns null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"null", "violation script-src-elem inline"},
            FF = {"about:blank", "violation script-src-elem inline"},
            FF_ESR = {"about:blank", "violation script-src-elem inline"})
    public void javascriptUrl_windowOpen_result() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "var w = window.open(\"javascript:opener.log('open')\", 'w');\n"
                + "log(w == null ? 'null' : w.location.href);\n"
                + "if (w) { setTimeout(function() { w.close(); }, 100); }\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * A blocked javascript url opened by window.open() in an existing window; the window is returned but not navigated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "about:blank", "violation script-src-elem inline"})
    public void javascriptUrl_windowOpen_existingWindow() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "var w = window.open('', 'w');\n"
                + "var w2 = window.open(\"javascript:opener.log('open')\", 'w');\n"
                + "log(w === w2);\n"
                + "log(w2.location.href);\n"
                + "setTimeout(function() { w.close(); }, 100);\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * A blocked javascript url opened by window.open() in the current window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after", "violation script-src-elem inline"})
    public void javascriptUrl_windowOpen_self() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.open(\"javascript:log('self')\", '_self');\n"
                + "log('after');\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * A javascript url set as location of a frame is checked against the policy of the page
     * starting the navigation (the parent).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after", "violation script-src-elem inline"})
    public void javascriptUrl_locationOfFrame_policyOfParent() throws Exception {
        setFrameResponse(null, "");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.addEventListener('load', function() {\n"
                + "  var frame = document.getElementById('f').contentWindow;\n"
                + "  frame.location.href = \"javascript:parent.log('frame')\";\n"
                + "  log('after');\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "",
                "<iframe id='f' src='frame.html'></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * A javascript url set as location of a frame is also checked against the policy of the frame
     * (the script runs there); the violation is reported to the frame.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("after")
    public void javascriptUrl_locationOfFrame_policyOfFrame() throws Exception {
        setFrameResponse("script-src 'self'", "");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.addEventListener('load', function() {\n"
                + "  var frame = document.getElementById('f').contentWindow;\n"
                + "  frame.location.href = \"javascript:parent.log('frame')\";\n"
                + "  log('after');\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify(null, "",
                "<iframe id='f' src='frame.html'></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * A javascript url passed to location.assign() of a frame is checked against the policy of the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after", "violation script-src-elem inline"})
    public void javascriptUrl_locationOfFrame_assign() throws Exception {
        setFrameResponse(null, "");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.addEventListener('load', function() {\n"
                + "  var frame = document.getElementById('f').contentWindow;\n"
                + "  frame.location.assign(\"javascript:parent.log('frame')\");\n"
                + "  log('after');\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "",
                "<iframe id='f' src='frame.html'></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * A javascript url passed to location.replace() of a frame is checked against the policy of the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after", "violation script-src-elem inline"})
    public void javascriptUrl_locationOfFrame_replace() throws Exception {
        setFrameResponse(null, "");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.addEventListener('load', function() {\n"
                + "  var frame = document.getElementById('f').contentWindow;\n"
                + "  frame.location.replace(\"javascript:parent.log('frame')\");\n"
                + "  log('after');\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "",
                "<iframe id='f' src='frame.html'></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * A javascript url assigned to window.location of a frame is checked against the policy of the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after", "violation script-src-elem inline"})
    public void javascriptUrl_locationOfFrame_window() throws Exception {
        setFrameResponse(null, "");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "window.addEventListener('load', function() {\n"
                + "  var frame = document.getElementById('f').contentWindow;\n"
                + "  frame.location = \"javascript:parent.log('frame')\";\n"
                + "  log('after');\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "",
                "<iframe id='f' src='frame.html'></iframe>\n"
                + "<script src='test.js'></script>\n");
    }

    /**
     * A frame sets a javascript url as location of the parent; the url is checked against the policy
     * of the frame and the violation is reported to the frame.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("frame violation script-src-elem")
    public void javascriptUrl_locationOfParent_policyOfFrame() throws Exception {
        setFrameResponse("script-src 'self'", "<script src='frame.js'></script>\n");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.js"),
                "document.addEventListener('securitypolicyviolation', function(e) {\n"
                + "  parent.log('frame violation ' + e.violatedDirective);\n"
                + "});\n"
                + "parent.location.href = \"javascript:log('parent')\";\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify(null, "", "<iframe id='f' src='frame.html'></iframe>\n");
    }

    /**
     * A frame sets a javascript url as location of the parent; the url is also checked against
     * the policy of the parent (the script runs there).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void javascriptUrl_locationOfParent_policyOfParent() throws Exception {
        setFrameResponse(null, "<script src='frame.js'></script>\n");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.js"),
                "parent.location.href = \"javascript:log('parent')\";\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "", "<iframe id='f' src='frame.html'></iframe>\n");
    }

    /**
     * Calls of eval(), new Function() and setTimeout(string) are blocked by script-src 'self'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"EvalError",
             "EvalError",
             "violation script-src eval",
             "violation script-src eval",
             "violation script-src eval",
             "timeout function"})
    public void eval_scriptSrcSelf() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "try { eval(\"log('eval')\"); } catch(e) { logEx(e); }\n"
                + "try { new Function(\"log('function')\")(); } catch(e) { logEx(e); }\n"
                + "setTimeout(\"log('timeout string')\", 0);\n"
                + "setTimeout(function() { log('timeout function'); }, 10);\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * Calls of eval(), new Function() and setTimeout(string) are allowed by 'unsafe-eval'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"eval", "function", "timeout string", "timeout function"})
    public void eval_unsafeEval() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "try { eval(\"log('eval')\"); } catch(e) { logEx(e); }\n"
                + "try { new Function(\"log('function')\")(); } catch(e) { logEx(e); }\n"
                + "setTimeout(\"log('timeout string')\", 0);\n"
                + "setTimeout(function() { log('timeout function'); }, 10);\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' 'unsafe-eval'", "", "<script src='test.js'></script>\n");
    }

    /**
     * Calling eval() is allowed if the policy has no script-src/default-src.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"eval", "function", "timeout string", "timeout function"})
    public void eval_noScriptSrc() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "try { eval(\"log('eval')\"); } catch(e) { logEx(e); }\n"
                + "try { new Function(\"log('function')\")(); } catch(e) { logEx(e); }\n"
                + "setTimeout(\"log('timeout string')\", 0);\n"
                + "setTimeout(function() { log('timeout function'); }, 10);\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("img-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * A Content-Security-Policy-Report-Only policy does not block, but reports.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inline", "violation script-src-elem inline"})
    public void reportOnly() throws Exception {
        loadPageVerify(HEADER_REPORT_ONLY, "script-src 'self'", "", INLINE_SCRIPT);
    }

    /**
     * Policy defined by a meta element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void meta() throws Exception {
        loadPageVerify(null,
                "<meta http-equiv='Content-Security-Policy' content=\"script-src 'self'\">\n",
                INLINE_SCRIPT);
    }

    /**
     * A meta policy is not applied to scripts executed before.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"before", "violation script-src-elem inline"})
    public void metaAfterScript() throws Exception {
        loadPageVerify(null,
                "<script>log('before');</script>\n"
                + "<meta http-equiv='Content-Security-Policy' content=\"script-src 'self'\">\n",
                "<script>log('after');</script>\n");
    }

    /**
     * A meta policy in the body is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void metaInBody() throws Exception {
        loadPageVerify(null, "",
                "<meta http-equiv='Content-Security-Policy' content=\"script-src 'self'\">\n"
                + INLINE_SCRIPT);
    }

    /**
     * Content-Security-Policy-Report-Only is not supported in meta elements.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void metaReportOnly() throws Exception {
        loadPageVerify(null,
                "<meta http-equiv='Content-Security-Policy-Report-Only' content=\"script-src 'self'\">\n",
                INLINE_SCRIPT);
    }

    /**
     * The sandbox directive delivered by the header blocks all scripts.
     * The window name can't be used for the check because no script is running
     * (the browsers keep the window name of the previous test); the content of the
     * div is checked instead.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("initial")
    public void headerSandbox() throws Exception {
        final WebDriver driver = loadPage("sandbox", "",
                "<div id='d'>initial</div>\n"
                + "<script>document.getElementById('d').textContent = 'changed';</script>\n");
        assertEquals(getExpectedAlerts()[0], driver.findElement(By.id("d")).getText());
    }

    /**
     * The sandbox directive delivered by the header with allow-scripts.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void headerSandboxAllowScripts() throws Exception {
        loadPageVerify("sandbox allow-scripts", "", INLINE_SCRIPT);
    }

    /**
     * The sandbox directive delivered by the header with allow-scripts; the document has an
     * opaque origin but 'self' still matches the url of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("external ")
    public void headerSandboxAllowScriptsSelf() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"), "log('external ' + document.domain);",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("sandbox allow-scripts; script-src 'self'", "", "<script src='test.js'></script>\n");
    }

    /**
     * The sandbox directive is ignored in a report only policy.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void headerSandboxReportOnly() throws Exception {
        loadPageVerify(HEADER_REPORT_ONLY, "sandbox", "", INLINE_SCRIPT);
    }

    /**
     * The sandbox directive (header) without allow-scripts; event handlers are not executed
     * and no violation is reported.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("initial")
    public void headerSandboxEventHandler() throws Exception {
        final WebDriver driver = loadPage("sandbox", "",
                "<div id='d'>initial</div>\n"
                + "<button id='btn' onclick=\"document.getElementById('d').textContent = 'clicked';\">"
                + "click</button>\n");
        driver.findElement(By.id("btn")).click();
        assertEquals(getExpectedAlerts()[0], driver.findElement(By.id("d")).getText());
    }

    /**
     * The sandbox directive (header) with allow-scripts and a script-src directive in the same policy.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void headerSandboxAllowScriptsInlineBlocked() throws Exception {
        loadPageVerify("sandbox allow-scripts; script-src 'self'", "", INLINE_SCRIPT);
    }

    /**
     * The sandbox directive is ignored when delivered via a meta element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("inline")
    public void metaSandbox() throws Exception {
        loadPageVerify(null,
                "<meta http-equiv='Content-Security-Policy' content=\"sandbox\">\n",
                INLINE_SCRIPT);
    }

    /**
     * The sandbox directive is ignored when delivered via a meta element,
     * the other directives are still enforced.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void metaSandboxAndScriptSrc() throws Exception {
        loadPageVerify(null,
                "<meta http-equiv='Content-Security-Policy' content=\"sandbox; script-src 'self'\">\n",
                INLINE_SCRIPT);
    }

    /**
     * Commas in the content of a meta element; Chrome splits the content into
     * two policies, Firefox parses one policy.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "violation script-src-elem inline",
            FF = "inline",
            FF_ESR = "inline")
    public void metaComma() throws Exception {
        loadPageVerify(null,
                "<meta http-equiv='Content-Security-Policy' "
                        + "content=\"script-src 'self' 'unsafe-inline' ,script-src 'self'\">\n",
                INLINE_SCRIPT);
    }

    /**
     * Commas in the content of a meta element (without whitespace).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void metaCommaNoWhitespace() throws Exception {
        loadPageVerify(null,
                "<meta http-equiv='Content-Security-Policy' "
                        + "content=\"script-src 'self' 'unsafe-inline',script-src 'self'\">\n",
                INLINE_SCRIPT);
    }

    /**
     * Commas in the content of a meta element; the second part is no policy.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void metaCommaTrailing() throws Exception {
        loadPageVerify(null,
                "<meta http-equiv='Content-Security-Policy' content=\"script-src 'self',\">\n",
                INLINE_SCRIPT);
    }

    /**
     * Header and meta policy, both have to allow the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("violation script-src-elem inline")
    public void headerAndMeta() throws Exception {
        loadPageVerify("script-src 'self' 'unsafe-inline'",
                "<meta http-equiv='Content-Security-Policy' content=\"script-src 'self'\">\n",
                INLINE_SCRIPT);
    }

    /**
     * Properties of the securitypolicyviolation event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"violation script-src-elem inline",
             "script-src-elem script-src-elem inline enforce log('inline'); 7"})
    public void violationEvent() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "document.addEventListener('securitypolicyviolation', function(e) {\n"
                + "  log(e.violatedDirective + ' ' + e.effectiveDirective + ' ' + e.blockedURI"
                + " + ' ' + e.disposition + ' ' + e.sample + ' ' + e.lineNumber);\n"
                + "});\n",
                MimeType.TEXT_JAVASCRIPT);
        loadPageVerify("script-src 'self' 'report-sample'", "<script src='test.js'></script>\n",
                INLINE_SCRIPT);
    }

    private void loadPageVerify(final String policy, final String head, final String body) throws Exception {
        loadPageVerify(HttpHeader.CONTENT_SECURIRY_POLICY, policy, head, body);
    }

    private void loadPageVerify(final String header, final String policy,
            final String head, final String body) throws Exception {
        final WebDriver driver = loadPage(header, policy, head, body);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    private WebDriver loadPage(final String policy, final String head, final String body) throws Exception {
        return loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, policy, head, body);
    }

    /**
     * Loads a page containing the harness script, the given head and the given body;
     * the page is delivered with the given policy header.
     */
    private WebDriver loadPage(final String header, final String policy,
            final String head, final String body) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script src='harness.js' nonce='harness'></script>\n"
            + head
            + "</head>\n"
            + "<body>\n"
            + body
            + "</body></html>";

        final List<NameValuePair> headers = new ArrayList<>();
        if (policy != null) {
            headers.add(new NameValuePair(header, policy));
        }
        getMockWebConnection().setResponse(URL_FIRST, html, 200, "OK", MimeType.TEXT_HTML, headers);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "harness.js"), HARNESS_JS,
                MimeType.TEXT_JAVASCRIPT);

        return loadPage2(URL_FIRST, ISO_8859_1);
    }

    /**
     * Delivers frame.html with the given policy header and body.
     */
    private void setFrameResponse(final String policy, final String body) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + body
            + "</body></html>";

        final List<NameValuePair> headers = new ArrayList<>();
        if (policy != null) {
            headers.add(new NameValuePair(HttpHeader.CONTENT_SECURIRY_POLICY, policy));
        }
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), html, 200, "OK",
                MimeType.TEXT_HTML, headers);
    }

    /**
     * Returns the CSP hash source (without quotes) of the given script.
     */
    private static String sha256(final String script) throws Exception {
        return hash("SHA-256", "sha256", script);
    }

    /**
     * Returns the CSP hash source (without quotes) of the given script using the given algorithm.
     */
    private static String hash(final String algorithm, final String prefix, final String script)
            throws Exception {
        final byte[] digest = MessageDigest.getInstance(algorithm).digest(script.getBytes(UTF_8));
        return prefix + "-" + Base64.getEncoder().encodeToString(digest);
    }
}
