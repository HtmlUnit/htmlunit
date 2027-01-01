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

import static org.htmlunit.httpclient.HtmlUnitBrowserCompatCookieSpec.EMPTY_COOKIE_NAME;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.SerializationUtils;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.parser.HTMLParserListener;
import org.htmlunit.http.Cookie;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link WebClient} that run with BrowserRunner.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Sven Strickroth
 */
public class WebClient2Test extends SimpleWebTestCase {

    /**
     * Test for 3151939. The Browser removes leading '/..' from the path.
     * @throws Exception if something goes wrong
     */
    @Test
    public void loadPage_HandleDoubleDotsAtRoot() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "</body></html>";

        final WebClient client = getWebClient();

        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setDefaultResponse(htmlContent);
        client.setWebConnection(webConnection);

        HtmlPage page = client.getPage("http://www.somewhere.org/..");
        assertEquals("http://www.somewhere.org/", page.getUrl());

        page = client.getPage("http://www.somewhere.org/../test");
        assertEquals("http://www.somewhere.org/test", page.getUrl());

        // many
        page = client.getPage("http://www.somewhere.org/../../..");
        assertEquals("http://www.somewhere.org/", page.getUrl());
    }

    /**
     * Verifies that a WebClient can be serialized and deserialized before it has been used.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_beforeUse() throws Exception {
        final WebClient client = getWebClient();
        final WebClient copy = clone(client);
        assertNotNull(copy);
    }

    /**
     * Verifies that the script pre processor, the html parser listener and the
     * frame content handler survive the serialization.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_handlers() throws Exception {
        try (WebClient client = getWebClient()) {
            client.setScriptPreProcessor(
                    (page, sourceCode, sourceName, lineNumber, htmlElement) -> "pre " + sourceCode);
            client.setHTMLParserListener(HTMLParserListener.LOG_REPORTER);
            client.setFrameContentHandler(element -> false);

            try (WebClient copy = clone(client)) {
                assertEquals("pre code",
                        copy.getScriptPreProcessor().preProcess(null, "code", "name", 1, null));
                assertNotNull(copy.getHTMLParserListener());
                assertFalse(copy.getFrameContentHandler().loadFrameDocument(null));
            }
        }
    }

    /**
     * Verifies that the content security policy violation listener survives the serialization.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_contentSecurityPolicyViolationListener() throws Exception {
        try (WebClient client = getWebClient()) {
            client.setContentSecurityPolicyViolationListener((page, violation) -> { });

            try (WebClient copy = clone(client)) {
                assertNotNull(copy.getContentSecurityPolicyViolationListener());
            }
        }
    }

    /**
     * Regression test for bug 2833433.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_pageLoad() throws Exception {
        final String page1Content = DOCTYPE_HTML + "<html><body>hello 1</body></html>";
        try (WebClient client = getWebClient()) {
            final HtmlPage page1 = loadPage(client, page1Content, null, URL_FIRST);
            assertEquals("hello 1", page1.asNormalizedText());

            final String page2Content = DOCTYPE_HTML + "<html><body>hello 2</body></html>";
            try (WebClient copy = clone(client)) {
                final HtmlPage page2 = loadPage(copy, page2Content, null, URL_SECOND);
                assertEquals("hello 2", page2.asNormalizedText());
            }
        }
    }

    /**
     * An empty attribute value has still to be detected as empty value (and not as missing attribute)
     * after the serialization.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_emptyAttributeValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d' contenteditable=''>hello</div>\n"
            + "</body></html>";

        try (WebClient client = getWebClient()) {
            final HtmlPage page = loadPage(client, html, null, URL_FIRST);
            assertEquals("true", page.executeJavaScript(
                    "document.getElementById('d').contentEditable").getJavaScriptResult());

            try (WebClient copy = clone(client)) {
                final HtmlPage copyPage = (HtmlPage) copy.getCurrentWindow().getEnclosedPage();
                assertEquals("true", copyPage.executeJavaScript(
                        "document.getElementById('d').contentEditable").getJavaScriptResult());
                assertEquals(Boolean.TRUE, copyPage.executeJavaScript(
                        "document.getElementById('d').isContentEditable").getJavaScriptResult());
            }
        }
    }

    /**
     * The filter of a NodeIterator created by javascript has to survive the serialization.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_nodeIteratorFilter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a'></div><div id='b'></div><div id='c'></div>\n"
            + "<script>\n"
            + "  var it = document.createNodeIterator(document.body, NodeFilter.SHOW_ELEMENT,\n"
            + "    function(n) { return n.id == 'b' ? NodeFilter.FILTER_ACCEPT : NodeFilter.FILTER_SKIP; });\n"
            + "</script>\n"
            + "</body></html>";

        try (WebClient client = getWebClient()) {
            final HtmlPage page = loadPage(client, html, null, URL_FIRST);

            try (WebClient copy = clone(client)) {
                final HtmlPage copyPage = (HtmlPage) copy.getCurrentWindow().getEnclosedPage();
                assertEquals("b", copyPage.executeJavaScript("it.nextNode().id").getJavaScriptResult());
                assertEquals("true", copyPage.executeJavaScript(
                        "String(it.nextNode() === null)").getJavaScriptResult());
            }

            assertEquals("b", page.executeJavaScript("it.nextNode().id").getJavaScriptResult());
        }
    }

    /**
     * The filter of a TreeWalker created by javascript has to survive the serialization.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_treeWalkerFilter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a'></div><div id='b'></div><div id='c'></div>\n"
            + "<script>\n"
            + "  var tw = document.createTreeWalker(document.body, NodeFilter.SHOW_ELEMENT,\n"
            + "    function(n) { return n.id == 'b' ? NodeFilter.FILTER_ACCEPT : NodeFilter.FILTER_SKIP; }, false);\n"
            + "</script>\n"
            + "</body></html>";

        try (WebClient client = getWebClient()) {
            final HtmlPage page = loadPage(client, html, null, URL_FIRST);

            try (WebClient copy = clone(client)) {
                final HtmlPage copyPage = (HtmlPage) copy.getCurrentWindow().getEnclosedPage();
                assertEquals("b", copyPage.executeJavaScript("tw.nextNode().id").getJavaScriptResult());
                assertEquals("true", copyPage.executeJavaScript(
                        "String(tw.nextNode() === null)").getJavaScriptResult());
            }

            assertEquals("b", page.executeJavaScript("tw.nextNode().id").getJavaScriptResult());
        }
    }

    /**
     * Regression test for bug 2836355.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_withClickAfterwards() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "  function foo() {\n"
            + "    document.getElementById('mybox').innerHTML='hello world';\n"
            + "    return false;\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body><div id='mybox'></div>\n"
            + "<a href='#' onclick='foo()' id='clicklink'>say hello world</a>\n"
            + "</body></html>";
        final HtmlPage page = loadPageWithAlerts(html);
        assertEquals("", page.getElementById("mybox").getTextContent());

        final WebClient clientCopy = clone(page.getWebClient());
        final HtmlPage pageCopy = (HtmlPage) clientCopy.getCurrentWindow().getTopWindow().getEnclosedPage();
        pageCopy.getHtmlElementById("clicklink").click();
        assertEquals("hello world", pageCopy.getElementById("mybox").getTextContent());
    }

    /**
     * Timers registered after the deserialization have to work.
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization_setTimeoutAfterwards() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "  function later() {\n"
            + "    setTimeout(function() { document.getElementById('mybox').innerHTML += 'timeout'; }, 10);\n"
            + "    var count = 0;\n"
            + "    var id = setInterval(function() {\n"
            + "      if (++count == 3) {\n"
            + "        clearInterval(id);\n"
            + "        document.getElementById('mybox').innerHTML += ' interval';\n"
            + "      }\n"
            + "    }, 10);\n"
            + "    return false;\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body><div id='mybox'></div>\n"
            + "<a href='#' onclick='later()' id='clicklink'>start</a>\n"
            + "</body></html>";
        final HtmlPage page = loadPageWithAlerts(html);

        // the copy runs its own event loop; close it to stop the thread
        try (WebClient clientCopy = clone(page.getWebClient())) {
            final HtmlPage pageCopy = (HtmlPage) clientCopy.getCurrentWindow().getTopWindow().getEnclosedPage();
            assertEquals(0, pageCopy.getEnclosingWindow().getJobManager().getJobCount());

            pageCopy.getHtmlElementById("clicklink").click();
            assertEquals(0, clientCopy.waitForBackgroundJavaScript(2_000));
            assertEquals("timeout interval", pageCopy.getElementById("mybox").getTextContent());
        }
    }

    /**
     * Background tasks that have been registered before the serialization should
     * wake up and run normally after the deserialization.
     * Until now (2.7-SNAPSHOT 17.09.09) HtmlUnit has probably never supported it.
     * This is currently not requested and this test is just to document the current status.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "1", "exiting"})
    @HtmlUnitNYI(CHROME = {"1", "0", ""},
            EDGE = {"1", "0", ""},
            FF = {"1", "0", ""},
            FF_ESR = {"1", "0", ""})
    public void serialization_withJSBackgroundTasks() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "  function foo() {\n"
            + "    if (window.name == 'hello') {\n"
            + "      alert('exiting');\n"
            + "      clearInterval(intervalId);\n"
            + "    }\n"
            + "  }\n"
            + "  var intervalId = setInterval(foo, 10);\n"
            + "</script></head>\n"
            + "<body></body></html>";

        final String[] expected = getExpectedAlerts();

        setExpectedAlerts();
        final HtmlPage page = loadPageWithAlerts(html);
        // verify that 1 background job exists
        assertEquals(Integer.parseInt(expected[0]), page.getEnclosingWindow().getJobManager().getJobCount());

        final byte[] bytes = SerializationUtils.serialize(page);
        page.getWebClient().close();

        // deserialize page and verify that 1 background job exists
        final HtmlPage clonedPage = SerializationUtils.deserialize(bytes);
        assertEquals(Integer.parseInt(expected[1]), clonedPage.getEnclosingWindow().getJobManager().getJobCount());

        // configure a new CollectingAlertHandler (in fact it has surely already one and we could get and cast it)
        final List<String> collectedAlerts = Collections.synchronizedList(new ArrayList<>());
        final AlertHandler alertHandler = new CollectingAlertHandler(collectedAlerts);
        clonedPage.getWebClient().setAlertHandler(alertHandler);

        // make some change in the page on which background script reacts
        clonedPage.getEnclosingWindow().setName("hello");

        clonedPage.getWebClient().waitForBackgroundJavaScriptStartingBefore(100);
        assertEquals(0, clonedPage.getEnclosingWindow().getJobManager().getJobCount());

        final String[] expectedAlerts = {expected[2]};
        assertEquals(expectedAlerts, collectedAlerts);
    }

    /**
     * Regression test for bug 2812769.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("en-US,en;q=0.9")
    public void acceptLanguage() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body></body></html>";
        loadPage(html);
        assertEquals(getExpectedAlerts()[0],
                getMockWebConnection().getLastAdditionalHeaders().get(HttpHeader.ACCEPT_LANGUAGE));
    }

    /**
     * Regression test for bug 2812769.
     * @throws Exception if an error occurs
     */
    @Test
    public void acceptLanguageFr() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body></body></html>";

        final BrowserVersion frBrowser =
                new BrowserVersion.BrowserVersionBuilder(getBrowserVersion())
                        .setAcceptLanguageHeader("fr")
                        .build();

        setBrowserVersion(frBrowser);
        loadPageWithAlerts(html);
        // browsers are using different casing, but this is not relevant for this test
        assertEquals("fr",
                getMockWebConnection().getLastAdditionalHeaders()
                    .get(HttpHeader.ACCEPT_LANGUAGE).toLowerCase(Locale.ROOT));
    }

    /**
     * As of HtmlUnit-2.7-SNAPSHOT from 24.09.09, loading about:blank in a page didn't
     * reinitialized the window host object.
     * @throws Exception if an error occurs
     */
    @Test
    public void newWindowScopeForAboutBlank() throws Exception {
        final HtmlPage p = loadPage(DOCTYPE_HTML + "<html><body></body></html>");
        p.executeJavaScript("top.foo = 'hello';");
        final ScriptResult result = p.executeJavaScript("top.foo");
        assertEquals("hello", result.getJavaScriptResult());

        final HtmlPage page2 = p.getWebClient().getPage("about:blank");
        final ScriptResult result2 = page2.executeJavaScript("String(top.foo)");
        assertEquals("undefined", result2.getJavaScriptResult());
    }

  /**
   * @throws Exception if the test fails
   */
    @Test
    public void buildCookie() throws Exception {
        checkCookie("", EMPTY_COOKIE_NAME, "", "/", false, null);
        checkCookie("toto", EMPTY_COOKIE_NAME, "toto", "/", false, null);
        checkCookie("toto=", "toto", "", "/", false, null);
        checkCookie("toto=foo", "toto", "foo", "/", false, null);
        checkCookie("toto=foo;secure", "toto", "foo", "/", true, null);
        checkCookie("toto=foo;path=/myPath;secure", "toto", "foo", "/myPath", true, null);

        // Check that leading and trailing whitespaces are ignored
        checkCookie("  toto", EMPTY_COOKIE_NAME, "toto", "/", false, null);
        checkCookie("  = toto", EMPTY_COOKIE_NAME, "toto", "/", false, null);
        checkCookie("   toto=foo;  path=/myPath  ; secure  ",
              "toto", "foo", "/myPath", true, null);

        // Check that we accept reserved attribute names (e.g expires, domain) in any case
        checkCookie("toto=foo; PATH=/myPath; SeCURE",
              "toto", "foo", "/myPath", true, null);

        // Check that we are able to parse and set the expiration date correctly
        final ZonedDateTime inOneYear = ZonedDateTime.now().plusYears(1).truncatedTo(ChronoUnit.SECONDS);
        final String dateString = DateTimeFormatter.RFC_1123_DATE_TIME.format(inOneYear);
        final Date date = Date.from(inOneYear.toInstant());
        checkCookie("toto=foo; expires=" + dateString, "toto", "foo", "/", false, date);
    }

    private void checkCookie(final String cookieString, final String name, final String value,
            final String path, final boolean secure, final Date date) {

        final String domain = URL_FIRST.getHost();

        getWebClient().getCookieManager().clearCookies();
        getWebClient().addCookie(cookieString, URL_FIRST, this);
        final Cookie cookie = getWebClient().getCookieManager().getCookies().iterator().next();

        assertEquals(name, cookie.getName());
        assertEquals(value, cookie.getValue());
        assertEquals(path, cookie.getPath());
        assertEquals(domain, cookie.getDomain());
        assertEquals(secure, cookie.isSecure());
        // special handling for null case, because Date cannot be compared using assertEquals
        if (date == null || cookie.getExpires() == null) {
            assertEquals(date, cookie.getExpires());
        }
        else {
            assertEquals(date.toInstant(), cookie.getExpires().toInstant());
        }
    }

    /**
     * The script of page 1 is still running when page 2 arrives; page 1 is not replaced before the script is done.
     *
     * @throws Exception if something goes wrong
     */
    @Test
    @Alerts({"loadExtraContent started at Page 1", " loadExtraContent finished at Page 1"})
    public void makeSureTheCurrentJobHasEndedBeforeReplaceWindowPage() throws Exception {
        final String htmlContent1 = DOCTYPE_HTML
            + "<html>\n"
            + "<head>"
            + "  <title>Page 1</title>\n"
            + "  <script>\n"
            + "    function loadExtraContent() {\n"
            + "      window.name += 'loadExtraContent started at ' + window.document.title;\n"
            // blocks until page 2 is requested
            + "      var xhr = new XMLHttpRequest();\n"
            + "      xhr.open('GET', 'block', false);\n"
            + "      xhr.send();\n"

            + "      for (var i = 0; i < 100; i++) {\n"
            + "        var p = document.createElement('p');\n"
            + "        p.innerHTML = 'new content';\n"
            + "        document.body.appendChild(p);\n"
            + "      }\n"
            + "      window.name += ' loadExtraContent finished at ' + window.document.title;\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body></body>\n"
            + "</html>";

        final String htmlContent2 = DOCTYPE_HTML
            + "<html>\n"
            + "<head>"
            + "  <title>Page 2</title>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <h1>Page2</h1>\n"
            + "  <p>This is page 2</p>\n"
            + "</body>\n"
            + "</html>";

        final URL blockUrl = new URL(URL_FIRST, "block");
        final CountDownLatch scriptStarted = new CountDownLatch(1);
        final CountDownLatch page2Requested = new CountDownLatch(1);

        final MockWebConnection webConnection = new MockWebConnection() {
            @Override
            public WebResponse getResponse(final WebRequest request) throws IOException {
                try {
                    if (blockUrl.toExternalForm().equals(request.getUrl().toExternalForm())) {
                        scriptStarted.countDown();
                        page2Requested.await(10, TimeUnit.SECONDS);
                        // some time for the other thread to replace the page
                        Thread.sleep(200);
                    }
                    else if (URL_SECOND.toExternalForm().equals(request.getUrl().toExternalForm())) {
                        page2Requested.countDown();
                    }
                }
                catch (final InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return super.getResponse(request);
            }
        };
        webConnection.setResponse(URL_FIRST, htmlContent1);
        webConnection.setResponse(URL_SECOND, htmlContent2);
        webConnection.setResponse(blockUrl, "", MimeType.TEXT_PLAIN);

        final WebClient client = getWebClient();
        client.setWebConnection(webConnection);

        // start the job after the page is loaded, a running script blocks the processing of the load event
        final HtmlPage page1 = client.getPage(URL_FIRST);
        page1.executeJavaScript("setTimeout(loadExtraContent, 1);");
        assertTrue(scriptStarted.await(10, TimeUnit.SECONDS));
        assertEquals(getExpectedAlerts()[0], page1.getEnclosingWindow().getName());

        final HtmlPage page2 = client.getPage(URL_SECOND);
        assertEquals(getExpectedAlerts()[0] + getExpectedAlerts()[1], page1.getEnclosingWindow().getName());

        assertSame(page2, page1.getEnclosingWindow().getEnclosedPage());
        assertEquals(100, page1.querySelectorAll("p").size());
        assertEquals(1, page2.querySelectorAll("p").size());
    }

    /**
     * @throws Exception if something goes wrong
     */
    @Test
    @Alerts({"loadExtraContent started at Page 1", " loadExtraContent finished at Page 1"})
    public void buttonClickReachesPageWithJScompileError() throws Exception {
        final String htmlStartPage = DOCTYPE_HTML
            + "<html>\n"
            + "<head>"
            + "  <title>Page 1</title>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <form method='post' action='" + URL_SECOND + "'>\n"
            + "    <input id='btnNext' type='submit' value='Next'>\n"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        final String htmlSecondPage = DOCTYPE_HTML
            + "<html>\n"
            + "<head>"
            + "  <title>Page 2</title>\n"
            + "  <script>\n"
            + "    this script does not compile!"
            + "  </script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <h1>Page2</h1>\n"
            + "  <p>This is page 2</p>\n"
            + "</body>\n"
            + "</html>";

        final WebClient client = getWebClient();

        final MockWebConnection webConnection = getMockWebConnection();
        client.setWebConnection(webConnection);

        webConnection.setDefaultResponse(htmlStartPage);
        webConnection.setResponse(URL_SECOND, htmlSecondPage);

        final HtmlPage page1 = client.getPage(URL_FIRST);
        assertEquals("Page 1", page1.getTitleText());

        assertThrows(ScriptException.class, () -> page1.getElementById("btnNext").click());
    }

    /**
     * @throws Exception if something goes wrong
     */
    @Test
    public void toLocaleLowerCase() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function doTest() {\n"
            + "    window.document.title = '\\u0130'.toLocaleLowerCase();\n"
            + "  }\n"
            + "</script></head>"
            + "<body onload='doTest()'>\n"
            + "</body></html>";

        HtmlPage page = loadPage(html);
        assertEquals("\u0069\u0307", page.getTitleText());

        releaseResources();
        final BrowserVersion trBrowser =
                new BrowserVersion.BrowserVersionBuilder(getBrowserVersion())
                        .setBrowserLanguage("tr")
                        .build();

        setBrowserVersion(trBrowser);
        page = loadPage(html);
        assertEquals("\u0069", page.getTitleText());
    }

    /**
     * This is supported by reals browsers but not with HtmlUnit.
     * @throws Exception if the test fails
     */
    @Test
    public void localFile() throws Exception {
        final URL url = getClass().getClassLoader().getResource("simple.html");
        String file = URLDecoder.decode(url.getFile(), StandardCharsets.UTF_8);
        if (file.startsWith("/") && file.contains(":")) {
            // we have to remove the trailing slash to test the c:\.... case.
            file = file.substring(1);
        }

        assertTrue("File '" + file + "' does not exist", new File(file).exists());

        final String fileName = file;
        try (WebClient webClient = new WebClient(getBrowserVersion())) {
            final IOException e = assertThrows(IOException.class, () -> webClient.getPage(fileName));
            assertTrue(e.getMessage(),
                    e.getMessage().startsWith("Unsupported protocol '")
                    || e.getMessage().startsWith("no protocol: /"));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("titel - simple.html")
    public void localFileFile() throws Exception {
        final URL url = getClass().getClassLoader().getResource("simple.html");
        String file = URLDecoder.decode(url.getFile(), StandardCharsets.UTF_8);
        if (file.startsWith("/") && file.contains(":")) {
            // we have to remove the trailing slash to test the c:\.... case.
            file = file.substring(1);
        }

        assertTrue("File '" + file + "' does not exist", new File(file).exists());

        try (WebClient webClient = new WebClient(getBrowserVersion())) {
            final HtmlPage page = webClient.getPage("file://" + file);
            assertEquals(getExpectedAlerts()[0], page.getTitleText());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void unknownProtocol() throws Exception {
        try (WebClient webClient = new WebClient(getBrowserVersion())) {
            final IOException e = assertThrows(IOException.class, () -> webClient.getPage("unknown://simple.html"));
            assertEquals("Unsupported protocol 'unknown'", e.getMessage());
        }
    }
}
