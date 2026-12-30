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
package org.htmlunit;

import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.htmlunit.http.HttpUtils;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests the caching with real browsers. The content is requested two times from the same page; the first
 * expected value is the number of requests, followed by the header used to validate the response (if there is one).
 *
 * @author Ronald Brill
 */
public class CacheWebDriverTest extends WebDriverTestCase {

    /**
     * The real browsers (and their caches) are used for all the tests, therefore
     * every test needs its own urls.
     */
    private final String id_ = UUID.randomUUID().toString();
    private final String contentFile_ = "content-" + id_ + ".txt";
    private final String scriptFile_ = "script-" + id_ + ".js";
    private final String cssFile_ = "style-" + id_ + ".css";

    /**
     * Without headers there is nothing stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void noHeaders() throws Exception {
        test();
    }

    /**
     * Fresh for 10 minutes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void maxAge() throws Exception {
        test("Cache-Control", "max-age=600");
    }

    /**
     * Always stale.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void maxAgeZero() throws Exception {
        test("Cache-Control", "max-age=0");
    }

    /**
     * Always stale but there is a validator.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "If-None-Match=\"a\""})
    public void maxAgeZeroETag() throws Exception {
        test("Cache-Control", "max-age=0", "ETag", "\"a\"");
    }

    /**
     * Only for shared caches.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void sMaxage() throws Exception {
        test("Cache-Control", "s-maxage=600");
    }

    /**
     * Only for shared caches.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void maxAgeSMaxageZero() throws Exception {
        test("Cache-Control", "max-age=600, s-maxage=0");
    }

    /**
     * Never stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void noStore() throws Exception {
        test("Cache-Control", "no-store", "ETag", "\"a\"");
    }

    /**
     * Always validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "If-None-Match=\"a\""})
    public void noCache() throws Exception {
        test("Cache-Control", "no-cache, max-age=600", "ETag", "\"a\"");
    }

    /**
     * Always validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "If-Modified-Since"})
    public void noCacheLastModified() throws Exception {
        test("Cache-Control", "no-cache", "Last-Modified", "Sun, 15 Jul 2007 20:46:27 GMT");
    }

    /**
     * Chrome ignores the heuristic lifetime if there is a {@code must-revalidate}. Firefox uses it,
     * because this directive is only for stale responses; both are valid for RFC 9111.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"2", "If-Modified-Since"},
            FF = "1",
            FF_ESR = "1")
    @HtmlUnitNYI(FF = {"2", "If-Modified-Since"},
            FF_ESR = {"2", "If-Modified-Since"})
    public void mustRevalidateLastModified() throws Exception {
        test("Cache-Control", "must-revalidate", "Last-Modified", "Sun, 15 Jul 2007 20:46:27 GMT");
    }

    /**
     * There is a heuristic lifetime.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void lastModified() throws Exception {
        test("Last-Modified", "Sun, 15 Jul 2007 20:46:27 GMT");
    }

    /**
     * Validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "If-None-Match=\"a\""})
    public void eTag() throws Exception {
        test("ETag", "\"a\"");
    }

    /**
     * Fresh for 5 minutes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void expiresInFiveMinutes() throws Exception {
        test("Expires", date(300));
    }

    /**
     * Stale.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "If-None-Match=\"a\""})
    public void expiresInThePast() throws Exception {
        test("Expires", date(-300), "ETag", "\"a\"");
    }

    /**
     * Stale.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "If-None-Match=\"a\""})
    public void expiresZero() throws Exception {
        test("Expires", "0", "ETag", "\"a\"");
    }

    /**
     * Already stale.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void ageGreaterThanMaxAge() throws Exception {
        test("Cache-Control", "max-age=600", "Age", "700");
    }

    /**
     * The header is respected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void pragmaNoCache() throws Exception {
        test("Cache-Control", "max-age=600", "Pragma", "no-cache");
    }

    /**
     * There is no heuristic lifetime for this status.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void status404LastModified() throws Exception {
        final String html = html(null, null, null, null);
        test(html, 404, "Last-Modified", "Sun, 15 Jul 2007 20:46:27 GMT");
    }

    /**
     * An error is stored if there is a lifetime. Firefox never uses a stored error (except 410) without
     * asking the server.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "1",
            FF = "2",
            FF_ESR = "2")
    @HtmlUnitNYI(FF = "1",
            FF_ESR = "1")
    public void status404MaxAge() throws Exception {
        final String html = html(null, null, null, null);
        test(html, 404, "Cache-Control", "max-age=600");
    }

    /**
     * The header has another value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void varyOther() throws Exception {
        final String html = html("X-Test", "one", "X-Test", "two");
        test(html, 200, "Cache-Control", "max-age=600", "Vary", "X-Test");
    }

    /**
     * The header has the same value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void varySame() throws Exception {
        final String html = html("X-Test", "one", "X-Test", "one");
        test(html, 200, "Cache-Control", "max-age=600", "Vary", "X-Test");
    }

    /**
     * Never matches.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void varyStar() throws Exception {
        test("Cache-Control", "max-age=600", "Vary", "*");
    }

    /**
     * The request has a header.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void requestNoCache() throws Exception {
        final String html = html(null, null, "Cache-Control", "no-cache");
        test(html, 200, "Cache-Control", "max-age=600");
    }

    /**
     * The request has a header.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "If-None-Match=\"b\""})
    public void requestIfNoneMatch() throws Exception {
        final String html = html(null, null, "If-None-Match", "\"b\"");
        test(html, 200, "Cache-Control", "max-age=600", "ETag", "\"a\"");
    }

    /**
     * A POST request invalidates the stored content.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void invalidatedByPost() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "  function load(method) {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.open(method, '" + contentFile_ + "', false);\n"
            + "    xhr.send(method == 'POST' ? 'data' : null);\n"
            + "  }\n"
            + "  load('GET');\n"
            + "  load('POST');\n"
            + "  load('GET');\n"
            + "  document.title = 'done';\n"
            + "</script></body></html>";
        test(html, 200, "Cache-Control", "max-age=600");
    }

    private void test(final String... namesAndValues) throws Exception {
        test(html(null, null, null, null), 200, namesAndValues);
    }

    private void test(final String html, final int status, final String... namesAndValues) throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            headers.add(new NameValuePair(namesAndValues[i], namesAndValues[i + 1]));
        }
        final MockWebConnection connection = getMockWebConnection();
        connection.setResponse(new URL(URL_FIRST, contentFile_), "content", status, "Status",
                MimeType.TEXT_PLAIN, headers);

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, "done");

        final List<String> actual = new ArrayList<>();
        actual.add(Long.toString(connection.getRequestedUrls(URL_FIRST).stream()
                                    .filter(contentFile_::equals).count()));

        final WebRequest last = connection.getLastWebRequest();
        final String eTag = last.getAdditionalHeader(HttpHeader.IF_NONE_MATCH);
        if (eTag != null) {
            actual.add("If-None-Match=" + eTag);
        }
        if (last.getAdditionalHeader(HttpHeader.IF_MODIFIED_SINCE) != null) {
            actual.add("If-Modified-Since");
        }
        assertEquals(getExpectedAlerts(), actual);
    }

    private String html(final String name1, final String value1, final String name2, final String value2) {
        return DOCTYPE_HTML
            + "<html><body><script>\n"
            + "  function load(name, value) {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.open('GET', '" + contentFile_ + "', false);\n"
            + "    if (name) { xhr.setRequestHeader(name, value); }\n"
            + "    xhr.send(null);\n"
            + "  }\n"
            + "  load(" + quote(name1) + ", " + quote(value1) + ");\n"
            + "  load(" + quote(name2) + ", " + quote(value2) + ");\n"
            + "  document.title = 'done';\n"
            + "</script></body></html>";
    }

    private static String quote(final String value) {
        return value == null ? "null" : "'" + value + "'";
    }

    private static String date(final int secondsFromNow) {
        return HttpUtils.formatDate(new Date(System.currentTimeMillis() + secondsFromNow * 1000L));
    }

    /**
     * The server is always asked for the page, but the script is taken from the cache.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1"})
    public void reload() throws Exception {
        final String pageFile = "page-" + id_ + ".html";

        final String html = DOCTYPE_HTML
            + "<html><head><script src='" + scriptFile_ + "'></script></head>\n"
            + "<body><script>\n"
            + "  if (window.name == 'reloaded') {\n"
            + "    document.title = 'done';\n"
            + "  } else {\n"
            + "    window.name = 'reloaded';\n"
            + "    window.onload = function() { setTimeout(function() { location.reload(); }, 10); }\n"
            + "  }\n"
            + "</script></body></html>";

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Cache-Control", "max-age=600"));
        final MockWebConnection connection = getMockWebConnection();
        connection.setResponse(new URL(URL_FIRST, pageFile), html, 200, "OK", MimeType.TEXT_HTML, headers);
        connection.setResponse(new URL(URL_FIRST, scriptFile_), "", 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        final WebDriver driver = loadPage2(new URL(URL_FIRST, pageFile), null);
        assertTitle(driver, "done");

        final List<String> urls = connection.getRequestedUrls(URL_FIRST);
        final List<String> actual = new ArrayList<>();
        actual.add(Long.toString(urls.stream().filter(pageFile::equals).count()));
        actual.add(Long.toString(urls.stream().filter(scriptFile_::equals).count()));
        assertEquals(getExpectedAlerts(), actual);
    }

    /**
     * The same script used two times by a page without caching headers.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "1",
            FF = "2",
            FF_ESR = "2")
    public void sameDocumentScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script src='" + scriptFile_ + "'></script>\n"
            + "<script src='" + scriptFile_ + "'></script>\n"
            + "<script>window.onload = function() { document.title = 'done'; }</script>\n"
            + "</head><body></body></html>";
        testSameDocument(html, scriptFile_, null);
    }

    /**
     * The same style sheet used two times by a page without caching headers.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void sameDocumentStyleSheet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' href='" + cssFile_ + "'>\n"
            + "<link rel='stylesheet' href='" + cssFile_ + "'>\n"
            + "<script>window.onload = function() { document.title = 'done'; }</script>\n"
            + "</head><body></body></html>";
        testSameDocument(html, cssFile_, null);
    }

    /**
     * With no-store there is a request for every use.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void sameDocumentScriptNoStore() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script src='" + scriptFile_ + "'></script>\n"
            + "<script src='" + scriptFile_ + "'></script>\n"
            + "<script>window.onload = function() { document.title = 'done'; }</script>\n"
            + "</head><body></body></html>";
        testSameDocument(html, scriptFile_, "no-store");
    }

    /**
     * With no-store there is a request for every use.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "2",
            FF = "1",
            FF_ESR = "1")
    @HtmlUnitNYI(FF = "2",
            FF_ESR = "2")
    public void sameDocumentStyleSheetNoStore() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "  function load(callback) {\n"
            + "    var elem = document.createElement('link');\n"
            + "    elem.rel = 'stylesheet';\n"
            + "    elem.href = '" + cssFile_ + "';\n"
            + "    elem.onload = callback;\n"
            + "    document.head.appendChild(elem);\n"
            + "  }\n"
            + "  load(function() { load(function() { document.title = 'done'; }); });\n"
            + "</script>\n"
            + "</head><body></body></html>";
        testSameDocument(html, cssFile_, "no-store");
    }

    /**
     * The style sheet is imported two times.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void sameDocumentImport() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>@import url('" + cssFile_ + "');</style>\n"
            + "<style>@import url('" + cssFile_ + "'); p { }</style>\n"
            + "<script>window.onload = function() {\n"
            + "  getComputedStyle(document.body).color;\n"
            + "  document.title = 'done';\n"
            + "}</script>\n"
            + "</head><body></body></html>";
        testSameDocument(html, cssFile_, null);
    }

    /**
     * The script is added by a script; the page is still loading.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "1",
            FF = "2",
            FF_ESR = "2")
    public void sameDocumentAddedScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "  function load(callback) {\n"
            + "    var elem = document.createElement('script'); elem.src = '" + scriptFile_ + "';\n"
            + "    elem.onload = callback;\n"
            + "    document.head.appendChild(elem);\n"
            + "  }\n"
            + "  load(function() { load(function() { document.title = 'done'; }); });\n"
            + "</script>\n"
            + "</head><body></body></html>";
        testSameDocument(html, scriptFile_, null);
    }

    /**
     * The load handler of the page is still part of the loading.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "1",
            FF = "2",
            FF_ESR = "2")
    public void sameDocumentScriptAddedByLoadHandler() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script src='" + scriptFile_ + "'></script>\n"
            + "<script>\n"
            + "  function load(callback) {\n"
            + "    var elem = document.createElement('script'); elem.src = '" + scriptFile_ + "';\n"
            + "    elem.onload = callback;\n"
            + "    document.head.appendChild(elem);\n"
            + "  }\n"
            + "  window.onload = function() { load(function() { document.title = 'done'; }); };\n"
            + "</script>\n"
            + "</head><body></body></html>";
        testSameDocument(html, scriptFile_, null);
    }

    /**
     * The page is already loaded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void sameDocumentScriptAddedLater() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script src='" + scriptFile_ + "'></script>\n"
            + "<script>\n"
            + "  function load(callback) {\n"
            + "    var elem = document.createElement('script'); elem.src = '" + scriptFile_ + "';\n"
            + "    elem.onload = callback;\n"
            + "    document.head.appendChild(elem);\n"
            + "  }\n"
            + "  window.onload = function() {\n"
            + "    setTimeout(function() { load(function() { document.title = 'done'; }); }, 100);\n"
            + "  };\n"
            + "</script>\n"
            + "</head><body></body></html>";
        testSameDocument(html, scriptFile_, null);
    }

    private void testSameDocument(final String html, final String file, final String cacheControl) throws Exception {
        final MockWebConnection connection = getMockWebConnection();
        final List<NameValuePair> headers = new ArrayList<>();
        if (cacheControl != null) {
            headers.add(new NameValuePair("Cache-Control", cacheControl));
        }
        connection.setResponse(new URL(URL_FIRST, scriptFile_), "", 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);
        connection.setResponse(new URL(URL_FIRST, cssFile_), "p { color: red }", 200, "OK", MimeType.TEXT_CSS, headers);

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, "done");

        assertEquals(getExpectedAlerts()[0], Long.toString(connection.getRequestedUrls(URL_FIRST).stream()
                                                            .filter(file::equals).count()));
    }
}
