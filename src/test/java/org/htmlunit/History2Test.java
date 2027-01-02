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
package org.htmlunit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.htmlunit.html.HtmlPage;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link History} with {@link WebClient}.
 *
 * @author Madis Pärn
 * @author Ronald Brill
 * @author Vidya m
 */
public class History2Test extends SimpleWebTestCase {

    /**
     * Tests history {@link WebClientOptions#setHistorySizeLimit(int) sizeLimit}.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("5")
    public void historyCacheLimit() throws Exception {
        final String content = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + "function log(msg) { window.document.title = msg; }\n"
                + "function test() {\n"
                + "  for(var idx = 0; idx < 100; idx++) {\n"
                + "    history.pushState({}, 'Page '+idx, 'page_'+idx+'.html');\n"
                + "  }\n"
                + "  log(history.length);\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        final WebClient webClient = getWebClientWithMockWebConnection();
        webClient.getOptions().setHistorySizeLimit(5);
        final HtmlPage page = loadPage(content);
        assertEquals(getExpectedAlerts()[0], page.getTitleText());
    }

    /**
     * Tests going back in history should use the page cache.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void historyCacheSize() throws Exception {
        final String content = DOCTYPE_HTML
                + "<html><head><title></title>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        final int startCount = getMockWebConnection().getRequestCount();
        getMockWebConnection().setDefaultResponse(content);
        final WebClient webClient = getWebClientWithMockWebConnection();
        webClient.getOptions().setHistorySizeLimit(5);

        final TopLevelWindow window = (TopLevelWindow) webClient.getCurrentWindow();
        final History history = window.getHistory();

        loadPage(content);
        loadPage(content);
        loadPage(content);
        loadPage(content);
        history.back();
        history.back();
        history.back();
        history.back();

        assertEquals(4, getMockWebConnection().getRequestCount() - startCount);
    }

    /**
     * Tests going back in history should use the page cache, but we have
     * to respect the HistoryPageCacheLimit.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void historyPageCacheLimit() throws Exception {
        final String content = DOCTYPE_HTML
                + "<html><head>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        final int startCount = getMockWebConnection().getRequestCount();
        getMockWebConnection().setDefaultResponse(content);
        final WebClient webClient = getWebClientWithMockWebConnection();
        webClient.getOptions().setHistorySizeLimit(5);
        webClient.getOptions().setHistoryPageCacheLimit(2);

        final TopLevelWindow window = (TopLevelWindow) webClient.getCurrentWindow();
        final History history = window.getHistory();

        loadPage(content);
        loadPage(content);
        loadPage(content);
        loadPage(content);
        history.back();
        history.back();
        history.back();

        assertEquals(6, getMockWebConnection().getRequestCount() - startCount);
    }

    /**
     * Tests going back in history should use the page cache, but we have
     * to respect the HistoryPageCacheLimit.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void historyPageCacheLimitZero() throws Exception {
        final String content = DOCTYPE_HTML
                + "<html><head>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        final int startCount = getMockWebConnection().getRequestCount();
        getMockWebConnection().setDefaultResponse(content);
        final WebClient webClient = getWebClientWithMockWebConnection();
        webClient.getOptions().setHistorySizeLimit(5);
        webClient.getOptions().setHistoryPageCacheLimit(0);

        final TopLevelWindow window = (TopLevelWindow) webClient.getCurrentWindow();
        final History history = window.getHistory();

        loadPage(content);
        loadPage(content);
        loadPage(content);
        loadPage(content);
        history.back();
        history.back();
        history.back();

        assertEquals(7, getMockWebConnection().getRequestCount() - startCount);
    }

    /**
     * Tests going back in history should use the page cache, but we have
     * to respect the HistoryPageCacheLimit.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void historyPageCacheLimitMinusOne() throws Exception {
        final String content = DOCTYPE_HTML
                + "<html><head>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        final int startCount = getMockWebConnection().getRequestCount();
        getMockWebConnection().setDefaultResponse(content);
        final WebClient webClient = getWebClientWithMockWebConnection();
        webClient.getOptions().setHistorySizeLimit(5);
        webClient.getOptions().setHistoryPageCacheLimit(-1);

        final TopLevelWindow window = (TopLevelWindow) webClient.getCurrentWindow();
        final History history = window.getHistory();

        loadPage(content);
        loadPage(content);
        loadPage(content);
        loadPage(content);
        history.back();
        history.back();
        history.back();

        assertEquals(7, getMockWebConnection().getRequestCount() - startCount);
    }

    /**
     * The OnbeforeunloadHandler is able to cancel the traversal of the history
     * to another document.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void beforeunloadCancelsBackAndForward() throws Exception {
        final String firstContent = DOCTYPE_HTML
                + "<html><head><title>first</title></head>\n"
                + "<body onbeforeunload='return \"leave?\"'>\n"
                + "  <a id='link' href='" + URL_SECOND + "'>link</a>\n"
                + "</body></html>";
        final String secondContent = DOCTYPE_HTML
                + "<html><head><title>second</title></head>\n"
                + "<body onbeforeunload='return \"leave?\"'></body></html>";

        final WebClient client = getWebClient();
        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(URL_FIRST, firstContent);
        conn.setResponse(URL_SECOND, secondContent);
        client.setWebConnection(conn);

        final List<String> dialogs = new ArrayList<>();
        final boolean[] accept = {true};
        client.setOnbeforeunloadHandler((page, message) -> {
            dialogs.add(((HtmlPage) page).getTitleText());
            return accept[0];
        });

        final HtmlPage first = client.getPage(URL_FIRST);
        first.getHtmlElementById("link").click();
        final WebWindow window = first.getEnclosingWindow();
        assertEquals("second", ((HtmlPage) window.getEnclosedPage()).getTitleText());

        // rejected: stay on the current page
        accept[0] = false;
        window.getHistory().back();
        assertEquals("second", ((HtmlPage) window.getEnclosedPage()).getTitleText());
        assertEquals(1, window.getHistory().getIndex());

        // accepted
        accept[0] = true;
        window.getHistory().back();
        assertEquals("first", ((HtmlPage) window.getEnclosedPage()).getTitleText());
        assertEquals(0, window.getHistory().getIndex());

        // TODO: leaving the restored page (forward()) should ask again; but the page restored
        // from the history cache lost its JavaScript state (incl. the beforeunload handler)

        assertEquals(Arrays.asList("first", "second", "second"), dialogs);
    }
}
