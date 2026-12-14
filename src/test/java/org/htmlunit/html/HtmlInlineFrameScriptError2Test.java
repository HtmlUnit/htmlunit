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

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.htmlunit.ScriptException;
import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.WebClient;
import org.htmlunit.javascript.SilentJavaScriptErrorListener;
import org.junit.jupiter.api.Test;

/**
 * Tests for script errors in frames with
 * {@link org.htmlunit.WebClientOptions#setThrowExceptionOnScriptError(boolean)} enabled.
 * A script error of a frame loaded with the page is thrown (getPage() fails), the error of
 * a frame created (or navigated) by script is only reported to the
 * {@link org.htmlunit.javascript.JavaScriptErrorListener} and not thrown into the script.
 *
 * @author Ronald Brill
 */
public class HtmlInlineFrameScriptError2Test extends SimpleWebTestCase {

    private static final String FRAME_WITH_ERROR = DOCTYPE_HTML
            + "<html><head><script>unknownFunction();</script></head><body></body></html>";

    /**
     * A script error of a frame of the page is thrown by getPage().
     *
     * @throws Exception if the test fails
     */
    @Test
    public void staticFrameThrows() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), FRAME_WITH_ERROR);
        final String html = DOCTYPE_HTML
            + "<html><head></head><body><iframe src='frame.html'></iframe></body></html>";

        final ScriptException e = assertThrows(ScriptException.class, () -> loadPageWithAlerts(html));
        assertEquals(new URL(URL_FIRST, "frame.html"), e.getPage().getUrl());
    }

    /**
     * A script error of a frame appended by script is reported but not thrown.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void scriptFrameReported() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), FRAME_WITH_ERROR);
        final List<ScriptException> errors = collectErrors();

        final String html = DOCTYPE_HTML
            + "<html><head></head><body><script>\n"
            + "  var f = document.createElement('iframe');\n"
            + "  f.src = 'frame.html';\n"
            + "  document.body.appendChild(f);\n"
            + "  document.title = 'continued';\n"
            + "</script></body></html>";

        final HtmlPage page = loadPage(html);
        assertEquals("continued", page.getTitleText());
        assertEquals(1, errors.size());
        assertEquals(new URL(URL_FIRST, "frame.html"), errors.get(0).getPage().getUrl());
    }

    /**
     * A SecurityError of a data: url frame created by script is reported (with name and message)
     * but not thrown.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void dataUrlFrameSecurityErrorReported() throws Exception {
        final List<ScriptException> errors = collectErrors();

        final String html = DOCTYPE_HTML
            + "<html><head></head><body><script>\n"
            + "  var f = document.createElement('iframe');\n"
            + "  f.src = 'data:text/html,<script>window.parent.document.title = \"accessed\";<\\/script>';\n"
            + "  document.body.appendChild(f);\n"
            + "  document.title = 'continued';\n"
            + "</script></body></html>";

        final HtmlPage page = loadPage(html);
        getWebClient().waitForBackgroundJavaScript(1000);
        assertEquals("continued", page.getTitleText());
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getMessage(), errors.get(0).getMessage().startsWith("SecurityError: "));
    }

    private List<ScriptException> collectErrors() {
        final List<ScriptException> errors = new ArrayList<>();
        final WebClient client = getWebClientWithMockWebConnection();
        client.setJavaScriptErrorListener(new SilentJavaScriptErrorListener() {
            @Override
            public void scriptException(final HtmlPage page, final ScriptException scriptException) {
                errors.add(scriptException);
            }
        });
        return errors;
    }
}
