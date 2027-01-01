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

import static org.htmlunit.HttpHeader.CACHE_CONTROL;
import static org.htmlunit.HttpHeader.ETAG;
import static org.htmlunit.HttpHeader.EXPIRES;
import static org.htmlunit.HttpHeader.IF_MODIFIED_SINCE;
import static org.htmlunit.HttpHeader.IF_NONE_MATCH;
import static org.htmlunit.HttpHeader.LAST_MODIFIED;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.htmlunit.cssparser.dom.CSSStyleSheetImpl;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.http.HttpStatus;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.UrlUtils;
import org.htmlunit.util.WebConnectionWrapper;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Cache}.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Anton Demydenko
 * @author Ronald Brill
 * @author Ashley Frieze
 * @author Lai Quang Duong
 * @author Enez Meriç Karakaya
 */
public class CacheTest extends SimpleWebTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void usage() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<script src='foo1.js'></script>\n"
            + "<script src='foo2.js'></script>\n"
            + "</head><body>\n"
            + "<a href='page2.html'>to page 2</a>\n"
            + "</body></html>";

        final String content2 = DOCTYPE_HTML
            + "<html><head><title>page 2</title>\n"
            + "<script src='foo2.js'></script>\n"
            + "</head><body>\n"
            + "<a href='page1.html'>to page 1</a>\n"
            + "</body></html>";

        final String script1 = "alert('in foo1');";
        final String script2 = "alert('in foo2');";

        final WebClient webClient = getWebClient();
        final MockWebConnection connection = new MockWebConnection();
        webClient.setWebConnection(connection);

        final URL urlPage1 = new URL(URL_FIRST, "page1.html");
        connection.setResponse(urlPage1, content);
        final URL urlPage2 = new URL(URL_FIRST, "page2.html");
        connection.setResponse(urlPage2, content2);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        connection.setResponse(new URL(URL_FIRST, "foo1.js"), script1, 200, "ok",
                MimeType.TEXT_JAVASCRIPT, headers);
        connection.setResponse(new URL(URL_FIRST, "foo2.js"), script2, 200, "ok",
                MimeType.TEXT_JAVASCRIPT, headers);

        final List<String> collectedAlerts = new ArrayList<>();
        webClient.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        final HtmlPage page1 = webClient.getPage(urlPage1);
        final String[] expectedAlerts = {"in foo1", "in foo2"};
        assertEquals(expectedAlerts, collectedAlerts);

        collectedAlerts.clear();
        page1.getAnchors().get(0).click();

        assertEquals(new String[] {"in foo2"}, collectedAlerts);
        assertEquals("no request for scripts should have been performed",
                urlPage2, connection.getLastWebRequest().getUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void jsUrlEncoded() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <title>page 1</title>\n"
            + "  <script src='foo1.js'></script>\n"
            + "  <script src='foo2.js?foo[1]=bar/baz'></script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <a href='page2.html'>to page 2</a>\n"
            + "</body>\n"
            + "</html>";

        final String content2 = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <title>page 2</title>\n"
            + "  <script src='foo2.js?foo[1]=bar/baz'></script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <a href='page1.html'>to page 1</a>\n"
            + "</body>\n"
            + "</html>";

        final String script1 = "alert('in foo1');";
        final String script2 = "alert('in foo2');";

        final URL urlPage1 = new URL(URL_FIRST, "page1.html");
        getMockWebConnection().setResponse(urlPage1, content);
        final URL urlPage2 = new URL(URL_FIRST, "page2.html");
        getMockWebConnection().setResponse(urlPage2, content2);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "foo1.js"), script1,
                200, "ok", MimeType.TEXT_JAVASCRIPT, headers);
        getMockWebConnection().setDefaultResponse(script2, 200, "ok", MimeType.TEXT_JAVASCRIPT, headers);

        final WebClient webClient = getWebClientWithMockWebConnection();

        final List<String> collectedAlerts = new ArrayList<>();
        webClient.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        final HtmlPage page1 = webClient.getPage(urlPage1);
        final String[] expectedAlerts = {"in foo1", "in foo2"};
        assertEquals(expectedAlerts, collectedAlerts);

        collectedAlerts.clear();
        page1.getAnchors().get(0).click();

        assertEquals(new String[] {"in foo2"}, collectedAlerts);
        assertEquals("no request for scripts should have been performed",
                urlPage2, getMockWebConnection().getLastWebRequest().getUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void cssUrlEncoded() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <title>page 1</title>\n"
            + "  <link href='foo1.css' type='text/css' rel='stylesheet'>\n"
            + "  <link href='foo2.js?foo[1]=bar/baz' type='text/css' rel='stylesheet'>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <a href='page2.html'>to page 2</a>\n"
            + "  <script>\n"
            + "    var sheets = document.styleSheets;\n"
            + "    alert(sheets.length);\n"
            + "    var rules = sheets[0].cssRules || sheets[0].rules;\n"
            + "    alert(rules.length);\n"
            + "    rules = sheets[1].cssRules || sheets[1].rules;\n"
            + "    alert(rules.length);\n"
            + "  </script>\n"
            + "</body>\n"
            + "</html>";

        final String content2 = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <title>page 2</title>\n"
            + "  <link href='foo2.js?foo[1]=bar/baz' type='text/css' rel='stylesheet'>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <a href='page1.html'>to page 1</a>\n"
            + "  <script>\n"
            + "    var sheets = document.styleSheets;\n"
            + "    alert(sheets.length);\n"
            + "    var rules = sheets[0].cssRules || sheets[0].rules;\n"
            + "    alert(rules.length);\n"
            + "  </script>\n"
            + "</body>\n"
            + "</html>";

        final URL urlPage1 = new URL(URL_FIRST, "page1.html");
        getMockWebConnection().setResponse(urlPage1, content);
        final URL urlPage2 = new URL(URL_FIRST, "page2.html");
        getMockWebConnection().setResponse(urlPage2, content2);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "foo1.js"), "",
                200, "ok", MimeType.TEXT_CSS, headers);
        getMockWebConnection().setDefaultResponse("", 200, "ok", MimeType.TEXT_CSS, headers);

        final WebClient webClient = getWebClientWithMockWebConnection();

        final List<String> collectedAlerts = new ArrayList<>();
        webClient.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        final HtmlPage page1 = webClient.getPage(urlPage1);
        final String[] expectedAlerts = {"2", "0", "0"};
        assertEquals(expectedAlerts, collectedAlerts);
        assertEquals(3, getMockWebConnection().getRequestCount());

        collectedAlerts.clear();
        page1.getAnchors().get(0).click();

        assertEquals(new String[] {"1", "0"}, collectedAlerts);
        assertEquals(4, getMockWebConnection().getRequestCount());
        assertEquals("no request for scripts should have been performed",
                urlPage2, getMockWebConnection().getLastWebRequest().getUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void maxSizeMaintained() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<script src='foo1.js' type='text/javascript'/>\n"
            + "<script src='foo2.js' type='text/javascript'/>\n"
            + "</head><body>abc</body></html>";

        final WebClient client = getWebClient();
        client.getCache().setMaxSize(1);

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html);

        final List<NameValuePair> headers =
            Collections.singletonList(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        connection.setResponse(new URL(URL_FIRST, "foo1.js"), ";", 200, "ok", MimeType.TEXT_JAVASCRIPT, headers);
        connection.setResponse(new URL(URL_FIRST, "foo2.js"), ";", 200, "ok", MimeType.TEXT_JAVASCRIPT, headers);

        client.getPage(pageUrl);
        assertEquals(1, client.getCache().getSize());

        client.getCache().clear();
        assertEquals(0, client.getCache().getSize());
    }

    /**
     * The parsed css is cached (inline and external).
     * @throws Exception if the test fails
     */
    @Test
    public void cssIsCached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<style>.x { color: red; }</style>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body onload='document.styleSheets.item(0); document.styleSheets.item(1);'>x</body>\n"
            + "</html>";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html);

        final List<NameValuePair> headers =
            Collections.singletonList(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        connection.setResponse(new URL(URL_FIRST, "foo.css"), "", 200, "OK", MimeType.TEXT_CSS, headers);

        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
    }

    /**
     * Check for correct caching if the css request gets redirected.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void cssIsCachedIfUrlWasRedirected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body onload='document.styleSheets.item(0); document.styleSheets.item(1);'>x</body>\n"
            + "</html>";

        final String css = ".x { color: red; }";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html);

        final URL cssUrl = new URL(URL_FIRST, "foo.css");
        final URL redirectUrl = new URL(URL_FIRST, "fooContent.css");

        List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", redirectUrl.toExternalForm()));
        connection.setResponse(cssUrl, "", 301, "Redirect", null, headers);

        headers = Collections.singletonList(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        connection.setResponse(redirectUrl, css, 200, "OK", MimeType.TEXT_CSS, headers);

        client.getPage(pageUrl);
        client.getPage(pageUrl);

        // page1.html - foo.css - fooContent.css - page1.html
        assertEquals(4, connection.getRequestCount());
        // foo.css - fooContent.css
        assertEquals(2, client.getCache().getSize());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void cssFromCacheIsUsed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body>x</body>\n"
            + "</html>";

        final String css = ".x { color: red; }";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html);

        final URL cssUrl = new URL(URL_FIRST, "foo.css");
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        connection.setResponse(cssUrl, css, 200, "OK", MimeType.TEXT_CSS, headers);

        client.getPage(pageUrl);

        assertEquals(2, connection.getRequestCount());
        assertEquals(1, client.getCache().getSize());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void cssManuallyAddeToCache() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body>\n"
            + "abc <div class='test'>def</div>\n"
            + "</body>\n"
            + "</html>";

        final String css = ".test { visibility: hidden; }";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html);

        final URL cssUrl = new URL(URL_FIRST, "foo.css");
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        final WebRequest request = new WebRequest(cssUrl);
        final WebResponseData data = new WebResponseData(css.getBytes(StandardCharsets.UTF_8),
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        final WebResponse response = new WebResponse(data, request, 100);
        client.getCache().cacheIfPossible(new WebRequest(cssUrl), response, headers);

        final HtmlPage page = client.getPage(pageUrl);
        assertEquals("abc", page.asNormalizedText());

        assertEquals(1, connection.getRequestCount());
        assertEquals(1, client.getCache().getSize());
    }

    /**
     * Test that content retrieved with XHR is cached when right headers are here.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"hello", "hello"})
    public void xhrContentCached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<script>\n"
            + "  function doTest() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.open('GET', 'foo.txt', false);\n"
            + "    xhr.send('');\n"
            + "    alert(xhr.responseText);\n"
            + "    xhr.send('');\n"
            + "    alert(xhr.responseText);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>x</body>\n"
            + "</html>";

        final MockWebConnection connection = getMockWebConnection();

        final List<NameValuePair> headers =
            Collections.singletonList(new NameValuePair(LAST_MODIFIED, "Sun, 15 Jul 2007 20:46:27 GMT"));
        connection.setResponse(new URL(URL_FIRST, "foo.txt"), "hello", 200, "OK", MimeType.TEXT_PLAIN, headers);

        loadPageWithAlerts(html);

        assertEquals(2, connection.getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void testNoStoreCacheControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body>x</body>\n"
            + "</html>";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CACHE_CONTROL, "some-other-value, no-store"));

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html, 200, "OK", "text/html;charset=ISO-8859-1", headers);
        connection.setResponse(new URL(URL_FIRST, "foo.css"), "", 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        client.getPage(pageUrl);
        assertEquals(0, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());

        client.getPage(pageUrl);
        assertEquals(0, client.getCache().getSize());
        assertEquals(4, connection.getRequestCount());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void testNoCacheCacheControl() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><title>page 1</title>\n"
                + "</head>\n"
                + "<body>x</body>\n"
                + "</html>";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final String date = "Thu, 02 Mar 2023 02:00:00 GMT";
        final String etag = "foo";
        final String lastModified = "Wed, 01 Mar 2023 01:00:00 GMT";

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Date", date));
        headers.add(new NameValuePair(CACHE_CONTROL, "some-other-value, no-cache"));
        headers.add(new NameValuePair(ETAG, etag));
        headers.add(new NameValuePair(LAST_MODIFIED, lastModified));

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html, 200, "OK", "text/html;charset=ISO-8859-1", headers);

        client.getPage(pageUrl);
        assertEquals(1, client.getCache().getSize());

        final String updatedDate = "Thu, 02 Mar 2023 02:00:10 GMT";
        final List<NameValuePair> headers2 = new ArrayList<>();
        headers2.add(new NameValuePair("Date", updatedDate));
        headers2.add(new NameValuePair("Proxy-Authorization", "Basic YWxhZGRpbjpvcGVuc2VzYW1l"));
        headers2.add(new NameValuePair("X-Content-Type-Options", "nosniff"));
        connection.setResponse(pageUrl, html, 304, "Not Modified", "text/html;charset=ISO-8859-1", headers2);

        client.getPage(pageUrl);
        assertEquals(2, connection.getRequestCount());

        final WebRequest lastRequest = connection.getLastWebRequest();
        assertEquals(etag, lastRequest.getAdditionalHeader(IF_NONE_MATCH));
        assertEquals(lastModified, lastRequest.getAdditionalHeader(IF_MODIFIED_SINCE));
        assertEquals(1, client.getCache().getSize());

        // the response has to be validated every time
        assertNull(client.getCache().getCachedResponse(connection.getLastWebRequest()));
        WebResponse cached = client.getCache().getEntry(connection.getLastWebRequest()).getResponse();
        assertEquals(updatedDate, cached.getResponseHeaderValue("Date"));
        assertEquals(null, cached.getResponseHeaderValue("Proxy-Authorization"));
        assertEquals(null, cached.getResponseHeaderValue("X-Content-Type-Options"));

        final String updatedEtag = "bar";
        final String updatedLastModified = "Wed, 01 Mar 2023 02:00:00 GMT";

        final List<NameValuePair> headers3 = new ArrayList<>();
        headers3.add(new NameValuePair(CACHE_CONTROL, "some-other-value, no-cache"));
        headers3.add(new NameValuePair(ETAG, updatedEtag));
        headers3.add(new NameValuePair(LAST_MODIFIED, updatedLastModified));
        connection.setResponse(pageUrl, html, 200, "OK", "text/html;charset=ISO-8859-1", headers3);

        client.getPage(pageUrl);
        assertEquals(3, connection.getRequestCount());
        assertEquals(1, client.getCache().getSize());

        cached = client.getCache().getEntry(connection.getLastWebRequest()).getResponse();
        assertEquals(null, cached.getResponseHeaderValue("Date"));
        assertEquals(updatedEtag, cached.getResponseHeaderValue(ETAG));
        assertEquals(updatedLastModified, cached.getResponseHeaderValue(LAST_MODIFIED));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void testMaxAgeCacheControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body>x</body>\n"
            + "</html>";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Tue, 20 Feb 2018 10:00:00 GMT"));
        headers.add(new NameValuePair(CACHE_CONTROL, "some-other-value, max-age=1"));

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html, 200, "OK", "text/html;charset=ISO-8859-1", headers);
        connection.setResponse(new URL(URL_FIRST, "foo.css"), "", 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
        // resources should be still in cache
        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
        // wait for max-age seconds + 1 for recache
        Thread.sleep(2 * 1000);
        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(4, connection.getRequestCount());

        // wait for max-age seconds + 1 for recache
        Thread.sleep(2 * 1000);
        client.getCache().clearOutdated();
        assertEquals(0, client.getCache().getSize());
        assertEquals(4, connection.getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void testSMaxageCacheControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body>x</body>\n"
            + "</html>";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Tue, 20 Feb 2018 10:00:00 GMT"));
        headers.add(new NameValuePair(CACHE_CONTROL, "public, s-maxage=1, some-other-value, max-age=10"));

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html, 200, "OK", "text/html;charset=ISO-8859-1", headers);
        connection.setResponse(new URL(URL_FIRST, "foo.css"), "", 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
        // resources should be still in cache
        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
        // s-maxage is only for shared caches; the browsers ignore it
        Thread.sleep(2 * 1000);
        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void testExpiresCacheControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body>x</body>\n"
            + "</html>";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Tue, 20 Feb 2018 10:00:00 GMT"));
        final Date expi = new Date(System.currentTimeMillis() + 4 * 1000);
        headers.add(new NameValuePair(EXPIRES, new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz").format(expi)));
        headers.add(new NameValuePair(CACHE_CONTROL, "public, some-other-value"));

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html, 200, "OK", "text/html;charset=ISO-8859-1", headers);
        connection.setResponse(new URL(URL_FIRST, "foo.css"), "", 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
        // resources should be still in cache
        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
        // wait for expires; the responses are requested again and stored, because they can be validated
        Thread.sleep(4 * 1000);
        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(4, connection.getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void testMaxAgeOverrulesExpiresCacheControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>page 1</title>\n"
            + "<link rel='stylesheet' type='text/css' href='foo.css' />\n"
            + "</head>\n"
            + "<body>x</body>\n"
            + "</html>";

        final WebClient client = getWebClient();

        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(LAST_MODIFIED, "Tue, 20 Feb 2018 10:00:00 GMT"));
        headers.add(new NameValuePair(EXPIRES, "0"));
        headers.add(new NameValuePair(CACHE_CONTROL, "max-age=20"));

        final URL pageUrl = new URL(URL_FIRST, "page1.html");
        connection.setResponse(pageUrl, html, 200, "OK", "text/html;charset=ISO-8859-1", headers);
        connection.setResponse(new URL(URL_FIRST, "foo.css"), "", 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
        // resources should be still in cache
        client.getPage(pageUrl);
        assertEquals(2, client.getCache().getSize());
        assertEquals(2, connection.getRequestCount());
    }

    /**
     * The content of a removed response is deleted if it is no longer used.
     */
    @Test
    public void cleanUpOverflow() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");

        final WebRequest request1 = new WebRequest(URL_FIRST, HttpMethod.GET);
        final WebResponse response1 = response(request1, headers);
        final WebRequest request2 = new WebRequest(URL_SECOND, HttpMethod.GET);
        final WebResponse response2 = response(request2, headers);

        final Cache cache = new Cache();
        cache.setMaxSize(1);
        assertTrue(cache.cacheIfPossible(request1, response1, null));
        assertTrue(cache.cacheIfPossible(request2, response2, null));
        assertEquals(1, cache.getSize());

        // removed but still in use
        assertNull(cache.getCachedResponse(request1));
        assertEquals("content", response1.getContentAsString());

        response1.cleanUp();
        assertEquals("deleted", response1.getContentAsString());
        assertEquals("content", response2.getContentAsString());
    }

    /**
     * The content of a stored response is not deleted if one of the users is done.
     */
    @Test
    public void cleanUpStored() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request = new WebRequest(URL_FIRST, HttpMethod.GET);
        final WebResponse response = response(request, headers);

        final Cache cache = new Cache();
        cache.cacheIfPossible(request, response, null);
        response.cleanUp();
        assertEquals("content", cache.getCachedResponse(request).getContentAsString());
    }

    /**
     * There are more users of a removed response.
     */
    @Test
    public void cleanUpMoreUsers() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request = new WebRequest(URL_FIRST, HttpMethod.GET);
        final WebResponse response1 = response(request, headers);

        final Cache cache = new Cache();
        cache.cacheIfPossible(request, response1, null);
        final WebResponse response2 = cache.getEntry(request).createResponse(request);
        cache.setMaxSize(0);
        assertEquals(0, cache.getSize());

        response1.cleanUp();
        // done twice, but this is still only one user
        response1.cleanUp();
        assertEquals("content", response2.getContentAsString());

        response2.cleanUp();
        assertEquals("deleted", response2.getContentAsString());
    }

    /**
     * The content is deleted if the cache is cleared.
     */
    @Test
    public void cleanUpOnClear() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request = new WebRequest(URL_FIRST, HttpMethod.GET);
        final WebResponse response = response(request, headers);

        final Cache cache = new Cache();
        cache.cacheIfPossible(request, response, null);
        cache.clear();

        assertEquals(0, cache.getSize());
        assertEquals("deleted", response.getContentAsString());
    }

    /**
     * Without space nothing is stored, and the response is still usable.
     */
    @Test
    public void maxSizeZero() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request = new WebRequest(URL_FIRST, HttpMethod.GET);
        final WebResponse response = response(request, headers);

        final Cache cache = new Cache();
        cache.setMaxSize(0);
        assertFalse(cache.cacheIfPossible(request, response, null));
        assertEquals("content", response.getContentAsString());
    }

    /**
     * The least recently used response is removed first.
     */
    @Test
    public void leastRecentlyUsed() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request1 = new WebRequest(URL_FIRST, HttpMethod.GET);
        final WebRequest request2 = new WebRequest(URL_SECOND, HttpMethod.GET);
        final WebRequest request3 = new WebRequest(URL_THIRD, HttpMethod.GET);

        final Cache cache = new Cache();
        cache.setMaxSize(2);
        cache.cacheIfPossible(request1, response(request1, headers), null);
        cache.cacheIfPossible(request2, response(request2, headers), null);
        assertNotNull(cache.getCachedResponse(request1));
        cache.cacheIfPossible(request3, response(request3, headers), null);

        assertNotNull(cache.getCachedResponse(request1));
        assertNull(cache.getCachedResponse(request2));
        assertNotNull(cache.getCachedResponse(request3));
    }

    /**
     * The inline style sheets do not displace the responses.
     */
    @Test
    public void inlineStyleSheetsHaveOwnSpace() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request = new WebRequest(URL_FIRST, HttpMethod.GET);

        final Cache cache = new Cache();
        cache.setMaxSize(1);
        cache.cacheIfPossible(request, response(request, headers), null);
        cache.cache(".a {}", new CSSStyleSheetImpl());
        cache.cache(".b {}", new CSSStyleSheetImpl());

        assertNotNull(cache.getCachedResponse(request));
        assertNull(cache.getCachedStyleSheet(".a {}"));
        assertNotNull(cache.getCachedStyleSheet(".b {}"));
        assertEquals(2, cache.getSize());
    }

    /**
     * A css snippet looking like the key of a response.
     */
    @Test
    public void inlineStyleSheetIsNotAnUrl() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request = new WebRequest(URL_FIRST, HttpMethod.GET);

        final Cache cache = new Cache();
        cache.cacheIfPossible(request, response(request, headers), "script");

        assertNull(cache.getCachedStyleSheet(UrlUtils.normalize(URL_FIRST)));
    }

    /**
     * The deprecated way to store an object.
     */
    @Test
    @SuppressWarnings("deprecation")
    public void getCachedObject() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request = new WebRequest(URL_FIRST, HttpMethod.GET);

        final Cache cache = new Cache();
        cache.cacheIfPossible(request, response(request, headers), "object");

        assertEquals("object", cache.getCachedObject(request));
        assertNull(cache.getCachedObject(new WebRequest(URL_SECOND)));
    }

    /**
     * The objects made from the content depend on the type and the variant.
     */
    @Test
    public void cacheContent() {
        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        final WebRequest request = new WebRequest(URL_FIRST, HttpMethod.GET);
        final WebResponse response = response(request, headers);

        final Cache cache = new Cache();
        cache.cacheContent(response, String.class, "UTF-8", "ignored");
        assertNull(cache.getCachedContent(response, String.class, "UTF-8"));

        cache.cacheIfPossible(request, response, null);
        cache.cacheContent(response, String.class, "UTF-8", "one");

        final WebResponse fromCache = cache.getEntry(request).createResponse(request);
        assertEquals("one", cache.getCachedContent(fromCache, String.class, "UTF-8"));
        assertNull(cache.getCachedContent(fromCache, String.class, "ISO-8859-1"));
        assertNull(cache.getCachedContent(fromCache, Integer.class, "UTF-8"));
    }

    /**
     * A page with a large content (stored in a temporary file) is still usable
     * after the response was displaced from the cache.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void largePageDisplaced() throws Exception {
        final WebClient client = getWebClientWithMockWebConnection();
        client.getCache().setMaxSize(1);

        final Map<String, String> headers = new HashMap<>();
        headers.put(CACHE_CONTROL, "max-age=600");
        client.setWebConnection(new WebConnectionWrapper(client) {
            @Override
            public WebResponse getResponse(final WebRequest request) {
                return response(request, headers);
            }
        });

        final Page page1 = client.getPage(client.openWindow(null, "one"), new WebRequest(URL_FIRST));
        final Page page2 = client.getPage(client.openWindow(null, "two"), new WebRequest(URL_SECOND));

        assertEquals("content", page1.getWebResponse().getContentAsString());
        assertEquals("content", page2.getWebResponse().getContentAsString());
    }

    /**
     * The compiled script is used again after the validation of the response.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void scriptIsCompiledOnce() throws Exception {
        final MockWebConnection connection = getMockWebConnection();
        final URL scriptUrl = new URL(URL_FIRST, "script.js");
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CACHE_CONTROL, "no-cache"));
        headers.add(new NameValuePair(ETAG, "a"));
        connection.setResponse(scriptUrl, "alert('one')", 200, "OK", MimeType.TEXT_JAVASCRIPT, headers);
        connection.setDefaultResponse(DOCTYPE_HTML + "<html><head><script src='script.js'></script></head></html>");

        final List<Object> compiled = new ArrayList<>();
        final WebClient client = getWebClientWithMockWebConnection();
        client.setCache(new Cache() {
            @Override
            public <T> void cacheContent(final WebResponse response, final Class<T> type,
                        final String variant, final T content) {
                compiled.add(content);
                super.cacheContent(response, type, variant, content);
            }
        });
        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        client.getPage(URL_FIRST);
        // no content, the script has to come from the cache
        connection.setResponse(scriptUrl, "", 304, "Not Modified", MimeType.TEXT_JAVASCRIPT, headers);
        client.getPage(URL_FIRST);
        assertEquals(new String[] {"one", "one"}, collectedAlerts);

        assertEquals(1, compiled.size());
    }

    /**
     * The charset of the script tag is used also for a cached script.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void scriptCharset() throws Exception {
        final MockWebConnection connection = getMockWebConnection();
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CACHE_CONTROL, "max-age=600"));
        connection.setResponse(new URL(URL_FIRST, "script.js"), "alert('\u00e4')".getBytes(StandardCharsets.UTF_8),
                200, "OK", MimeType.TEXT_JAVASCRIPT, headers);
        connection.setResponse(URL_FIRST, DOCTYPE_HTML
                + "<html><head><script src='script.js' charset='utf-8'></script></head></html>");
        connection.setResponse(new URL(URL_FIRST, "page2.html"), DOCTYPE_HTML
                + "<html><head><script src='script.js' charset='iso-8859-1'></script></head></html>");

        final WebClient client = getWebClientWithMockWebConnection();
        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        client.getPage(URL_FIRST);
        client.getPage(new URL(URL_FIRST, "page2.html"));
        client.getPage(URL_FIRST);
        assertEquals(new String[] {"\u00e4", "\u00c3\u00a4", "\u00e4"}, collectedAlerts);
        assertEquals(4, connection.getRequestCount());
    }

    /**
     * A local file is used from the cache until it is changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void localFile() throws Exception {
        final File file = File.createTempFile("htmlunit", ".txt");
        try {
            final WebRequest request = new WebRequest(file.toURI().toURL());
            Files.writeString(file.toPath(), "one");
            assertTrue(file.setLastModified(System.currentTimeMillis() - 60_000));

            final WebClient client = getWebClient();
            assertEquals("one", client.loadWebResponse(request).getContentAsString());
            final Cache.Entry entry = client.getCache().getEntry(request);
            assertNotNull(entry);
            assertEquals("one", client.loadWebResponse(request).getContentAsString());
            assertSame(entry, client.getCache().getEntry(request));

            Files.writeString(file.toPath(), "two");
            assertTrue(file.setLastModified(System.currentTimeMillis() - 30_000));
            assertEquals("two", client.loadWebResponse(request).getContentAsString());
            assertNotSame(entry, client.getCache().getEntry(request));
        }
        finally {
            assertTrue(file.delete());
        }
    }

    /**
     * A local file changed right now is maybe changed again within the same second.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void localFileChangedRightNow() throws Exception {
        final File file = File.createTempFile("htmlunit", ".txt");
        try {
            final WebRequest request = new WebRequest(file.toURI().toURL());
            Files.writeString(file.toPath(), "one");
            assertTrue(file.setLastModified(System.currentTimeMillis()));

            final WebClient client = getWebClient();
            assertEquals("one", client.loadWebResponse(request).getContentAsString());
            assertNull(client.getCache().getEntry(request));
        }
        finally {
            assertTrue(file.delete());
        }
    }

    /**
     * Creates a response with a content that can be deleted like a temporary file.
     */
    private static WebResponse response(final WebRequest request, final Map<String, String> headers) {
        final List<NameValuePair> responseHeaders = new ArrayList<>();
        headers.forEach((name, value) -> responseHeaders.add(new NameValuePair(name, value)));
        final DownloadedContent content = new DownloadedContent() {
            private String content_ = "content";

            @Override
            public InputStream getInputStream() {
                return new ByteArrayInputStream(content_.getBytes(StandardCharsets.UTF_8));
            }

            @Override
            public void cleanUp() {
                content_ = "deleted";
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public long length() {
                return content_.length();
            }
        };
        return new WebResponse(new WebResponseData(content, 200, "OK", responseHeaders), request, 0);
    }

    /**
     * The server is always asked for the page; the headers to validate the page are not
     * sent with the request for the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void refresh() throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CACHE_CONTROL, "max-age=600"));
        headers.add(new NameValuePair(ETAG, "a"));

        final MockWebConnection connection = getMockWebConnection();
        connection.setResponse(URL_FIRST, DOCTYPE_HTML + "<html><head><script src='script.js'></script></head></html>",
                200, "OK", MimeType.TEXT_HTML, headers);
        connection.setResponse(new URL(URL_FIRST, "script.js"), "", MimeType.TEXT_JAVASCRIPT);

        final WebClient client = getWebClientWithMockWebConnection();
        final List<String> requests = new ArrayList<>();
        client.setWebConnection(new WebConnectionWrapper(connection) {
            @Override
            public WebResponse getResponse(final WebRequest request) throws IOException {
                requests.add(request.getUrl().getPath() + ' ' + request.getAdditionalHeader(CACHE_CONTROL)
                                + ' ' + request.getAdditionalHeader(IF_NONE_MATCH));
                return super.getResponse(request);
            }
        });

        final HtmlPage page = client.getPage(URL_FIRST);
        ((HtmlPage) page.refresh()).refresh();
        assertEquals(new String[] {
            "/ null null", "/script.js null null",
            "/ max-age=0 a", "/script.js null null",
            "/ max-age=0 a", "/script.js null null"
        }, requests);
    }

    /**
     * Test for {@link Cache#parseDateHeader(WebResponse, String)}.
     */
    @Test
    public void parseDateHeader() {
        final Map<String, String> headers = new HashMap<>();
        final WebRequest request = new WebRequest(URL_FIRST);
        assertNull(Cache.parseDateHeader(response(request, headers), EXPIRES));

        for (final String invalid : new String[] {"0", "-1", "17", "", "tomorrow"}) {
            headers.put(EXPIRES, invalid);
            assertNull(Cache.parseDateHeader(response(request, headers), EXPIRES));
        }

        headers.put(EXPIRES, "Sun, 15 Jul 2007 20:46:27 GMT");
        assertEquals(1184532387000L, Cache.parseDateHeader(response(request, headers), EXPIRES).getTime());
    }
}
