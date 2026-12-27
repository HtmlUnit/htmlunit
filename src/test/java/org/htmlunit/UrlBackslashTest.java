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

import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for backslashes in urls. For the special schemes (http, https, ws, wss, ftp, file)
 * the URL Standard treats a backslash like a slash in the authority and the path; the query
 * and the fragment are not changed.
 *
 * @author Ronald Brill
 * @see <a href="https://url.spec.whatwg.org/#concept-basic-url-parser">URL Standard - basic URL parser</a>
 */
public class UrlBackslashTest extends WebDriverTestCase {

    /**
     * Backslashes in the path of a relative url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§x/y/z.html", "/x/y/z.html"})
    public void anchorHrefPath() throws Exception {
        anchor("x\\y\\z.html");
    }

    /**
     * Backslashes with dot segments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§b/d.html", "/b/d.html"})
    public void anchorHrefDotSegments() throws Exception {
        anchor("a\\..\\b\\c\\.\\..\\d.html");
    }

    /**
     * A leading backslash is a path-absolute url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§abs.html", "/abs.html"})
    public void anchorHrefLeadingBackslash() throws Exception {
        anchor("\\abs.html");
    }

    /**
     * Two leading backslashes start a scheme relative url (with a host).
     * Chrome and Edge on Windows create a file url for this (UNC path); this is different from the URL Standard and
     * from Chrome on Linux.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"file://example.com/a/b.html", "/a/b.html"},
            FF = {"http://example.com/a/b.html", "/a/b.html"},
            FF_ESR = {"http://example.com/a/b.html", "/a/b.html"})
    @HtmlUnitNYI(CHROME = {"http://example.com/a/b.html", "/a/b.html"},
            EDGE = {"http://example.com/a/b.html", "/a/b.html"})
    public void anchorHrefSchemeRelative() throws Exception {
        anchor("\\\\example.com\\a\\b.html");
    }

    /**
     * A slash followed by a backslash also starts a scheme relative url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://example.com/a.html", "/a.html"})
    public void anchorHrefSlashBackslash() throws Exception {
        anchor("/\\example.com\\a.html");
    }

    /**
     * Backslashes in an absolute url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://example.com/a/b.html", "/a/b.html"})
    public void anchorHrefAbsolute() throws Exception {
        anchor("http:\\\\example.com\\a\\b.html");
    }

    /**
     * The backslashes of the query and the fragment are not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§x/y.html?a\\b#c\\d", "/x/y.html", "?a\\b", "#c\\d"})
    public void anchorHrefQueryFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    log(a.href);\n"
            + "    log(a.pathname);\n"
            + "    log(a.search);\n"
            + "    log(a.hash);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <a id='a' href='x\\y.html?a\\b#c\\d'>a</a>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * The url of a javascript: link keeps the backslashes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("javascript:log('a\\\\b')")
    public void anchorHrefJavascript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "  <a id='a' href=\"javascript:log('a\\\\b')\">a</a>\n"
            + "  <script>log(document.getElementById('a').href);</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The URL constructor with a base url.
     * Chrome and Edge on Windows create a file url for two leading backslashes (UNC path); this is different from the
     * URL Standard and from Chrome on Linux.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http://h/x/a/b", "http://h/a", "file://other/a", "http://h/x/c?d\\e#f\\g"},
            FF = {"http://h/x/a/b", "http://h/a", "http://other/a", "http://h/x/c?d\\e#f\\g"},
            FF_ESR = {"http://h/x/a/b", "http://h/a", "http://other/a", "http://h/x/c?d\\e#f\\g"})
    @HtmlUnitNYI(CHROME = {"http://h/x/a/b", "http://h/a", "http://other/a", "http://h/x/c?d\\e#f\\g"},
            EDGE = {"http://h/x/a/b", "http://h/a", "http://other/a", "http://h/x/c?d\\e#f\\g"})
    public void urlCtorRelative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(new URL('a\\\\b', 'http://h/x/').href);\n"
            + "  log(new URL('\\\\a', 'http://h/x/').href);\n"
            + "  log(new URL('\\\\\\\\other\\\\a', 'http://h/x/').href);\n"
            + "  log(new URL('c?d\\\\e#f\\\\g', 'http://h/x/').href);\n"
            + "</script></head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The URL constructor with an absolute url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://h/a/b", "h", "/a/b", "https://h/a"})
    public void urlCtorAbsolute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var u = new URL('http://h\\\\a\\\\b');\n"
            + "  log(u.href);\n"
            + "  log(u.host);\n"
            + "  log(u.pathname);\n"
            + "  log(new URL('https:\\\\\\\\h\\\\a').href);\n"
            + "</script></head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An external script with backslashes in the src is loaded from the url with slashes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("loaded")
    public void scriptSrc() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "js/sub/test.js"),
                "log('loaded');", MimeType.TEXT_JAVASCRIPT);

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "<script src='js\\sub\\test.js'></script>\n"
            + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
        assertEquals(new URL(URL_FIRST, "js/sub/test.js"), getMockWebConnection().getLastWebRequest().getUrl());
    }

    /**
     * XMLHttpRequest with backslashes in the url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"data", "§§URL§§sub/data.txt"})
    public void xhr() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "sub/data.txt"), "data", MimeType.TEXT_PLAIN);

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('GET', 'sub\\\\data.txt', false);\n"
            + "  xhr.send();\n"
            + "  log(xhr.responseText);\n"
            + "  log(xhr.responseURL);\n"
            + "</script></head><body></body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * Setting the location to an url with backslashes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("/sub/page.html")
    public void location() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "sub/page.html"), DOCTYPE_HTML
                + "<html><head><title>page</title><script>\n"
                + "  document.title = location.pathname;\n"
                + "</script></head><body></body></html>");

        final String html = DOCTYPE_HTML
            + "<html><head><title>first</title><script>\n"
            + "  location.href = 'sub\\\\page.html';\n"
            + "</script></head><body></body></html>";

        final WebDriver driver = loadPage2(html);
        assertEquals(getExpectedAlerts()[0], () -> driver.getTitle(), DEFAULT_WAIT_TIME);
    }

    /**
     * Clicking a link with backslashes in the href.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("/sub/page.html")
    public void anchorClick() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "sub/page.html"), DOCTYPE_HTML
                + "<html><head><title>page</title><script>\n"
                + "  document.title = location.pathname;\n"
                + "</script></head><body></body></html>");

        final String html = DOCTYPE_HTML
            + "<html><head><title>first</title></head>\n"
            + "<body><a id='a' href='sub\\page.html'>a</a></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();
        assertEquals(getExpectedAlerts()[0], () -> driver.getTitle(), DEFAULT_WAIT_TIME);
    }

    /**
     * Submitting a form with backslashes in the action.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("/sub/page.html")
    public void formAction() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "sub/page.html"), DOCTYPE_HTML
                + "<html><head><title>page</title><script>\n"
                + "  document.title = location.pathname;\n"
                + "</script></head><body></body></html>");

        final String html = DOCTYPE_HTML
            + "<html><head><title>first</title></head>\n"
            + "<body><form action='sub\\page.html'>\n"
            + "  <input type='submit' id='s'>\n"
            + "</form></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("s")).click();
        assertEquals(getExpectedAlerts()[0], () -> driver.getTitle(), DEFAULT_WAIT_TIME);
    }

    private void anchor(final String href) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    log(a.href);\n"
            + "    log(a.pathname);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <a id='a' href='" + href + "'>a</a>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }
}
