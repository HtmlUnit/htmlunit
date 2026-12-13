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

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.htmlunit.HttpHeader;
import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.WebClient;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlInlineFrame;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;

/**
 * Tests for the option {@link org.htmlunit.WebClientOptions#setContentSecurityPolicyEnabled(boolean)}.
 *
 * @author Ronald Brill
 */
public class ContentSecurityPolicyOptionTest extends SimpleWebTestCase {

    private static final String HEADER_REPORT_ONLY = "Content-Security-Policy-Report-Only";
    private static final String STRICT_POLICY = "default-src 'self'; script-src 'self'; report-uri /csp-report";

    /**
     * The option is enabled by default.
     */
    @Test
    public void enabledByDefault() {
        assertTrue(getWebClient().getOptions().isContentSecurityPolicyEnabled());
    }

    /**
     * Enabled: the inline script is blocked and the violation is reported.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void inlineScriptEnabled() throws Exception {
        final CollectingContentSecurityPolicyViolationListener listener = setListener();
        final HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, STRICT_POLICY, "",
                "<script>document.title = 'executed';</script>\n");

        assertEquals("", page.getTitleText());
        assertNotNull(page.getContentSecurityPolicy());
        assertEquals(1, listener.getViolations().size());
        assertEquals(2, getMockWebConnection().getRequestCount());
    }

    /**
     * Disabled: the inline script is executed, nothing is reported.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void inlineScriptDisabled() throws Exception {
        final CollectingContentSecurityPolicyViolationListener listener = setListener();
        disable();
        final HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, STRICT_POLICY, "",
                "<script>document.title = 'executed';</script>\n");

        assertEquals("executed", page.getTitleText());
        assertNull(page.getContentSecurityPolicy());
        assertEquals(0, listener.getViolations().size());
        assertEquals(1, getMockWebConnection().getRequestCount());
    }

    /**
     * Disabled: eval() and new Function() are allowed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void evalDisabled() throws Exception {
        disable();
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.js"),
                "document.title = eval('1 + 1') + ' ' + new Function('return 3')();", MimeType.TEXT_JAVASCRIPT);
        final HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, STRICT_POLICY, "",
                "<script src='test.js'></script>\n");

        assertEquals("2 3", page.getTitleText());
    }

    /**
     * Disabled: an event handler attribute is executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void eventHandlerDisabled() throws Exception {
        disable();
        final HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, STRICT_POLICY, "",
                "<div id='d' onclick=\"document.title = 'clicked'\">d</div>\n");
        page.getHtmlElementById("d").click();

        assertEquals("clicked", page.getTitleText());
    }

    /**
     * Disabled: an external script from another origin is loaded.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void externalScriptDisabled() throws Exception {
        disable();
        final URL scriptUrl = new URL(URL_CROSS_ORIGIN, "test.js");
        getMockWebConnection().setResponse(scriptUrl, "document.title = 'external';", MimeType.TEXT_JAVASCRIPT);
        final HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, STRICT_POLICY, "",
                "<script src='" + scriptUrl + "'></script>\n");

        assertEquals("external", page.getTitleText());
    }

    /**
     * Disabled: a policy of a meta element is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void metaDisabled() throws Exception {
        disable();
        final HtmlPage page = loadPage(null, null,
                "<meta http-equiv='Content-Security-Policy' content=\"script-src 'self'\">\n",
                "<script>document.title = 'executed';</script>\n");

        assertEquals("executed", page.getTitleText());
        assertNull(page.getContentSecurityPolicy());
    }

    /**
     * Enabled: a policy of a meta element blocks the inline script.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void metaEnabled() throws Exception {
        final HtmlPage page = loadPage(null, null,
                "<meta http-equiv='Content-Security-Policy' content=\"script-src 'self'\">\n",
                "<script>document.title = 'executed';</script>\n");

        assertEquals("", page.getTitleText());
    }

    /**
     * Disabled: a report only policy is not reported.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void reportOnlyDisabled() throws Exception {
        final CollectingContentSecurityPolicyViolationListener listener = setListener();
        disable();
        final HtmlPage page = loadPage(HEADER_REPORT_ONLY, STRICT_POLICY, "",
                "<script>document.title = 'executed';</script>\n");

        assertEquals("executed", page.getTitleText());
        assertEquals(0, listener.getViolations().size());
        assertEquals(1, getMockWebConnection().getRequestCount());
    }

    /**
     * Disabled: the securitypolicyviolation event is not fired.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void violationEventDisabled() throws Exception {
        disable();
        final HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY,
                "img-src 'none'; script-src 'self' 'unsafe-inline'", "",
                "<script>\n"
                + "  document.title = 'start';\n"
                + "  document.addEventListener('securitypolicyviolation', function() {\n"
                + "    document.title += ' violation';\n"
                + "  });\n"
                + "</script>\n"
                + "<img src='img.png'>\n");

        assertEquals("start", page.getTitleText());
    }

    /**
     * Enabled: the sandbox directive of the header blocks the form submission.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void sandboxEnabled() throws Exception {
        final HtmlPage page = loadSandboxedForm();
        final HtmlForm form = page.getForms().get(0);
        final HtmlPage result = (HtmlPage) form.getInputByName("s").click();

        assertSame(page, result);
        assertEquals(1, getMockWebConnection().getRequestCount());
    }

    /**
     * Disabled: the sandbox directive of the header is ignored; the form is submitted
     * (like the userContent pages of Jenkins delivered with 'sandbox').
     *
     * @throws Exception if the test fails
     */
    @Test
    public void sandboxDisabled() throws Exception {
        disable();
        final HtmlPage page = loadSandboxedForm();
        final HtmlForm form = page.getForms().get(0);
        final HtmlPage result = (HtmlPage) form.getInputByName("s").click();

        assertEquals("target", result.getTitleText());
        assertEquals(2, getMockWebConnection().getRequestCount());
    }

    /**
     * Disabled: the sandbox directive of the header does not block the scripts.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void sandboxScriptsDisabled() throws Exception {
        disable();
        final HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, "sandbox", "",
                "<script>document.title = 'executed ' + window.origin;</script>\n");

        assertEquals("executed http://localhost:" + PORT, page.getTitleText());
    }

    /**
     * Enabled: frame-ancestors 'none' denies the frame.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void frameAncestorsEnabled() throws Exception {
        final HtmlInlineFrame frame = loadFrame("Content-Security-Policy", "frame-ancestors 'none'");
        assertTrue(((HtmlPage) frame.getEnclosedPage()).getTitleText().isEmpty());
    }

    /**
     * Disabled: frame-ancestors is ignored, the frame is shown.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void frameAncestorsDisabled() throws Exception {
        disable();
        final HtmlInlineFrame frame = loadFrame("Content-Security-Policy", "frame-ancestors 'none'");
        assertEquals("frame", ((HtmlPage) frame.getEnclosedPage()).getTitleText());
    }

    /**
     * Disabled: X-Frame-Options is not part of the Content-Security-Policy and still applies.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void xFrameOptionsStillApplied() throws Exception {
        disable();
        final HtmlInlineFrame frame = loadFrame("X-Frame-Options", "DENY");
        assertTrue(((HtmlPage) frame.getEnclosedPage()).getTitleText().isEmpty());
    }

    /**
     * Disabled: an about:blank frame does not inherit a policy.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void aboutBlankFrameDisabled() throws Exception {
        disable();
        final HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, "script-src 'self' 'unsafe-inline'", "",
                "<iframe id='f'></iframe>\n"
                + "<script>\n"
                + "  var w = document.getElementById('f').contentWindow;\n"
                + "  document.title = w.eval('1 + 2');\n"
                + "</script>\n");

        assertEquals("3", page.getTitleText());
        final HtmlInlineFrame frame = page.getHtmlElementById("f");
        assertNull(((HtmlPage) frame.getEnclosedPage()).getContentSecurityPolicy());
    }

    /**
     * The option is applied to the pages loaded after the change.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void changeBetweenPages() throws Exception {
        HtmlPage page = loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, STRICT_POLICY, "",
                "<script>document.title = 'executed';</script>\n");
        assertEquals("", page.getTitleText());

        disable();
        page = getWebClientWithMockWebConnection().getPage(URL_FIRST);
        assertEquals("executed", page.getTitleText());

        getWebClientWithMockWebConnection().getOptions().setContentSecurityPolicyEnabled(true);
        page = getWebClientWithMockWebConnection().getPage(URL_FIRST);
        assertEquals("", page.getTitleText());
    }

    private void disable() {
        getWebClientWithMockWebConnection().getOptions().setContentSecurityPolicyEnabled(false);
    }

    private CollectingContentSecurityPolicyViolationListener setListener() {
        final CollectingContentSecurityPolicyViolationListener listener =
                new CollectingContentSecurityPolicyViolationListener();
        getWebClientWithMockWebConnection().setContentSecurityPolicyViolationListener(listener);
        return listener;
    }

    private HtmlPage loadSandboxedForm() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "target.html"),
                DOCTYPE_HTML + "<html><head><title>target</title></head><body></body></html>");
        return loadPage(HttpHeader.CONTENT_SECURIRY_POLICY, "sandbox; default-src 'none'", "",
                "<form action='target.html' method='post'><input type='submit' name='s'></form>\n");
    }

    private HtmlInlineFrame loadFrame(final String header, final String value) throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(header, value));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"),
                DOCTYPE_HTML + "<html><head><title>frame</title></head><body></body></html>",
                200, "OK", MimeType.TEXT_HTML, headers);

        final HtmlPage page = loadPage(null, null, "", "<iframe id='f' src='frame.html'></iframe>\n");
        return page.getHtmlElementById("f");
    }

    private HtmlPage loadPage(final String header, final String policy, final String head, final String body)
            throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + head
            + "</head><body>\n"
            + body
            + "</body></html>";

        final List<NameValuePair> headers = new ArrayList<>();
        if (header != null) {
            headers.add(new NameValuePair(header, policy));
        }
        getMockWebConnection().setResponse(URL_FIRST, html, 200, "OK", MimeType.TEXT_HTML, headers);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "/csp-report"), "");
        getMockWebConnection().setDefaultResponse("");

        final WebClient client = getWebClientWithMockWebConnection();
        return client.getPage(URL_FIRST);
    }
}
