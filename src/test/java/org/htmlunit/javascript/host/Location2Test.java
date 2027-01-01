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
package org.htmlunit.javascript.host;

import java.net.URL;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.htmlunit.HttpHeader;
import org.htmlunit.HttpMethod;
import org.htmlunit.MockWebConnection;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.BuggyWebDriver;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.ArrayUtils;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link Location}.
 *
 * @author Mike Bowler
 * @author Michael Ottati
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 * @author Atsushi Nakagawa
 * @author Lai Quang Duong
 * @author Kanoko Yamamoto
 */
public class Location2Test extends WebDriverTestCase {

    /**
     * Regression test for bug 742902.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void documentLocationGet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(top.document.location);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ok")
    public void documentLocationSet() throws Exception {
        final String html1 = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <title>test1</title>\n"
            + "  <script>\n"
            + "    function test() {\n"
            + "      document.location = 'foo.html';\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'></body>\n"
            + "</html>";
        final String html2 = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      log('ok');\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'></body>\n"
            + "</html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "foo.html"), html2);

        final WebDriver driver = loadPage2(html1);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void documentLocationHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(top.document.location.href);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "about:blank", "blank", "", "about:", ""})
    public void about_blank_attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var location = frames[0].document.location;\n"
            + "  log(location.hash);\n"
            + "  log(location.href);\n"
            + "  log(location.pathname);\n"
            + "  log(location.port);\n"
            + "  log(location.protocol);\n"
            + "  log(location.search);\n"
            + "}\n</script></head>\n"
            + "<body onload='doTest()'>\n"
            + "  <iframe src='about:blank'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "about:blank?query", "blank", "", "about:", "?query"})
    public void about_blank_query_attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var doc = frames[0].document;\n"
            + "        var location = doc.location;\n"
            + "        log(location.hash);\n"
            + "        log(location.href);\n"
            + "        log(location.pathname);\n"
            + "        log(location.port);\n"
            + "        log(location.protocol);\n"
            + "        log(location.search);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <iframe src='about:blank?query'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "about:blank?", "blank", "", "about:", ""})
    public void about_blank_emptyquery_attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var doc = frames[0].document;\n"
            + "        var location = doc.location;\n"
            + "        log(location.hash);\n"
            + "        log(location.href);\n"
            + "        log(location.pathname);\n"
            + "        log(location.port);\n"
            + "        log(location.protocol);\n"
            + "        log(location.search);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <iframe src='about:blank?'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#hash", "about:blank#hash", "blank", "", "about:", ""})
    public void about_blank_hash_attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var doc = frames[0].document;\n"
            + "        var location = doc.location;\n"
            + "        log(location.hash);\n"
            + "        log(location.href);\n"
            + "        log(location.pathname);\n"
            + "        log(location.port);\n"
            + "        log(location.protocol);\n"
            + "        log(location.search);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <iframe src='about:blank#hash'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }


    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#hash", "about:blank?#hash", "blank", "", "about:", ""})
    public void about_blank_emptyquery_hash_attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var doc = frames[0].document;\n"
            + "        var location = doc.location;\n"
            + "        log(location.hash);\n"
            + "        log(location.href);\n"
            + "        log(location.pathname);\n"
            + "        log(location.port);\n"
            + "        log(location.protocol);\n"
            + "        log(location.search);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <iframe src='about:blank?#hash'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#hash", "about:blank?query#hash", "blank", "", "about:", "?query"})
    public void about_blank_query_hash_attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var doc = frames[0].document;\n"
            + "        var location = doc.location;\n"
            + "        log(location.hash);\n"
            + "        log(location.href);\n"
            + "        log(location.pathname);\n"
            + "        log(location.port);\n"
            + "        log(location.protocol);\n"
            + "        log(location.search);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <iframe src='about:blank?query#hash'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "about:blank", "#foo", "about:blank#foo"})
    public void about_blank_set_hash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var doc = frames[0].document;\n"
            + "        var location = doc.location;\n"

            + "        log(location.hash);\n"
            + "        log(location.href);\n"
            + "        location.hash = 'foo';\n"
            + "        log(location.hash);\n"
            + "        log(location.href);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <iframe src='about:blank'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("?foobar")
    public void search() throws Exception {
        checkSearch(URL_FIRST + "?foobar");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("")
    public void emptySearch() throws Exception {
        checkSearch(URL_FIRST + "?");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("")
    public void noSearch() throws Exception {
        checkSearch(URL_FIRST.toExternalForm());
    }

    private void checkSearch(final String url) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.location.search);\n"
            + "}\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(html);
        loadPage2(html, new URL(url));
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"#a%20b", "§§URL§§#a%20b", "#a%20b", "§§URL§§#a%20b", "#abc;,/?:@&=+$-_.!~*()ABC123foo",
             "#%25%20%5E%5B%5D%7C%22%3C%3E%7B%7D%5C"})
    public void hashEncoding() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    window.location.hash = 'a b';\n"
            + "    log(window.location.hash);\n"
            + "    log(window.location.href);\n"
            + "    window.location.hash = 'a%20b';\n"
            + "    log(window.location.hash);\n"
            + "    log(window.location.href);\n"
            + "    window.location.hash = 'abc;,/?:@&=+$-_.!~*()ABC123foo';\n"
            + "    log(window.location.hash);\n"
            + "    window.location.hash = '%25%20%5E%5B%5D%7C%22%3C%3E%7B%7D%5C';\n"
            + "    log(window.location.hash);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"#myDataTable=foo%3Dojkoj", "§§URL§§#myDataTable=foo%3Dojkoj"})
    public void hashEncoding2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "window.location.hash = 'myDataTable=foo%3Dojkoj';\n"
            + "log(window.location.hash);\n"
            + "log(window.location.href);\n"
            + "</script></body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"#%C3%BC%C3%B6%C3%A4", "§§URL§§#%C3%BC%C3%B6%C3%A4"})
    public void hashEncoding3() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "window.location.hash = 'üöä';\n"
            + "log(window.location.hash);\n"
            + "log(window.location.href);\n"
            + "</script></body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * A '%' is never changed by the hash setter.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"#100%", "§§URL§§#100%", "#a+b%", "#x%zz", "#%41", "§§URL§§#%41", "#%c3%A4", "#50%25", "#%C3%A4%"})
    public void hashPercent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    location.hash = '100%';\n"
            + "    log(location.hash);\n"
            + "    log(location.href);\n"
            + "    location.hash = 'a+b%';\n"
            + "    log(location.hash);\n"
            + "    location.hash = 'x%zz';\n"
            + "    log(location.hash);\n"
            + "    location.hash = '%41';\n"
            + "    log(location.hash);\n"
            + "    log(location.href);\n"
            + "    location.hash = '%c3%A4';\n"
            + "    log(location.hash);\n"
            + "    location.hash = '50%25';\n"
            + "    log(location.hash);\n"
            + "    location.hash = '\\u00E4%';\n"
            + "    log(location.hash);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * Only a few characters are encoded.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"#!%22#$%&'()*+,-./:;%3C=%3E?@[\\]^_%60{|}~", "true", "#abc", "#%01%7F", "#x%EF%BF%BDy",
             "#%E2%82%AC%F0%9F%98%80"})
    public void hashSpecialChars() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    location.hash = '!\"#$%&\\'()*+,-./:;<=>?@[\\\\]^_`{|}~';\n"
            + "    log(location.hash);\n"
            + "    log(location.href.endsWith(location.hash) && document.URL === location.href);\n"
            + "    location.hash = 'a\\tb\\r\\nc';\n"
            + "    log(location.hash);\n"
            + "    location.hash = '\\u0001\\u007F';\n"
            + "    log(location.hash);\n"
            + "    location.hash = 'x\\uD800y';\n"
            + "    log(location.hash);\n"
            + "    location.hash = '\\u20AC\\uD83D\\uDE00';\n"
            + "    log(location.hash);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * Only one leading '#' is removed by the hash setter; the href setter keeps the second one also.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"##a", "§§URL§§##a", "#a#b", "##b", "§§URL§§##b", "##", "§§URL§§##"})
    public void hashWithHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    location.hash = '##a';\n"
            + "    log(location.hash);\n"
            + "    log(location.href);\n"
            + "    location.hash = 'a#b';\n"
            + "    log(location.hash);\n"
            + "    location.href = '##b';\n"
            + "    log(location.hash);\n"
            + "    log(location.href);\n"
            + "    location.href = '##';\n"
            + "    log(location.hash);\n"
            + "    log(location.href);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * An empty hash.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"-", "§§URL§§", "-", "§§URL§§", "#a", "-", "§§URL§§#", "-", "§§URL§§#"})
    public void hashEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function logHash() {\n"
            + "    log(location.hash ? location.hash : '-');\n"
            + "  }\n"
            + "  function test() {\n"
            + "    location.hash = '';\n"
            + "    logHash();\n"
            + "    log(location.href);\n"
            + "    location.hash = '#';\n"
            + "    logHash();\n"
            + "    log(location.href);\n"
            + "    location.hash = 'a';\n"
            + "    logHash();\n"
            + "    location.hash = '';\n"
            + "    logHash();\n"
            + "    log(location.href);\n"
            + "    location.hash = '#';\n"
            + "    logHash();\n"
            + "    log(location.href);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * The href setter and pushState() are using the same encoding.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"#a%20b%41+%", "§§URL§§#a%20b%41+%", "true", "#[%5B|%", "§§URL§§#[%5B|%", "true"})
    public void hashEncodingHrefPushState() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    location.hash = 'a%20b%41+%';\n"
            + "    location.href = '#a b%41+%';\n"
            + "    log(location.hash);\n"
            + "    log(location.href);\n"
            + "    log(document.URL === location.href);\n"
            + "    history.pushState(null, '', '#[%5B|%');\n"
            + "    log(location.hash);\n"
            + "    log(location.href);\n"
            + "    log(document.URL === location.href);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * The hashchange event is only fired if the encoded hash is different.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"->a%20b", "a%20b->%41", "%41->A", "A->%C3%A4", "%C3%A4->"})
    public void onHashChangeEncoded() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var ref = function(url) { return url.split('#')[1] || ''; };\n"
            + "    window.onhashchange = function(e) { log(ref(e.oldURL) + '->' + ref(e.newURL)); };\n"
            + "    location.hash = '';\n"
            + "    location.hash = 'a b';\n"
            + "    location.hash = 'a%20b';\n"
            + "    location.hash = '#a b';\n"
            + "    location.hash = '%41';\n"
            + "    location.hash = 'A';\n"
            + "    location.hash = '\\u00E4';\n"
            + "    location.hash = '%C3%A4';\n"
            + "    location.hash = '';\n"
            + "    location.hash = '#';\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"#%5B[|a%20b%", "§§URL§§#%5B[|a%20b%"})
    public void hashFromLoadedUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(location.hash);\n"
            + "    log(location.href);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        getMockWebConnection().setDefaultResponse(html);
        loadPage2(html, new URL(URL_FIRST, "#%5B[|a b%"));
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("#%3Ca%3Efoobar%3C/a%3E")
    public void hash() throws Exception {
        checkHash(URL_FIRST + "?#<a>foobar</a>");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("")
    public void emptyHash() throws Exception {
        checkHash(URL_FIRST + "#");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("")
    public void noHash() throws Exception {
        checkHash(URL_FIRST.toExternalForm());
    }

    private void checkHash(final String url) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.location.hash);\n"
            + "}\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(html);
        loadPage2(html, new URL(url));
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#hello", "#hi"})
    public void setHash2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    window.location.hash = 'hello';\n"
            + "    log(window.location.hash);\n"
            + "    window.location.hash = '#hi';\n"
            + "    log(window.location.hash);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that setting <tt>location.href</tt> to a hash behaves like setting <tt>location.hash</tt>
     * (ie doesn't result in a server hit). See bug #688.
     * @throws Exception if an error occurs
     */
    @Test
    public void setHrefWithOnlyHash() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><script>document.location.href = '#x';</script></body></html>";
        loadPage2(html);
    }

    /**
     * Verifies that setting <tt>location.href</tt> to a new URL with a hash, where the only difference between the
     * new URL and the old URL is the hash, behaves like setting <tt>location.hash</tt> (ie doesn't result in a
     * server hit). See bug 2101735.
     * @throws Exception if an error occurs
     */
    @Test
    public void setHrefWithOnlyHash2() throws Exception {
        final String html = "<script>document.location.href = '" + URL_FIRST + "#x';</script>";
        loadPage2(html);
    }

    /**
     * Test for <tt>replace</tt>.
     * @throws Exception if the test fails
     */
    @Test
    public void replace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>First</title><script>\n"
            + "function doTest() {\n"
            + "  location.replace('" + URL_SECOND + "');\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "</body></html>";

        final String secondContent = DOCTYPE_HTML
                + "<html><head><title>Second</title></head><body></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondContent);
        final WebDriver driver = loadPage2(html);

        assertTitle(driver, "Second");
    }

    /**
     * Test for <tt>replace</tt>.
     * @throws Exception if the test fails
     */
    @Test
    public void replaceLastInHistory() throws Exception {
        final String startContent = DOCTYPE_HTML
                + "<html><head><title>First Page</title></head><body></body></html>";

        final String secondContent = DOCTYPE_HTML
            + "<html><head><title>Second Page</title><script>\n"
            + "function doTest() {\n"
            + "  location.replace('" + URL_THIRD + "');\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "</body></html>";

        final String thirdContent = DOCTYPE_HTML
                + "<html><head><title>Third Page§</title></head><body></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondContent);
        getMockWebConnection().setResponse(URL_THIRD, thirdContent);

        final WebDriver driver = loadPage2(startContent);
        driver.get(URL_SECOND.toExternalForm());

        verifyTitle2(DEFAULT_WAIT_TIME, driver, "Third Page");

        // navigate back
        driver.navigate().back();
        assertTitle(driver, "First Page");
    }

    /**
     * Test for <tt>replace</tt>.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("on-load")
    public void replaceOnload() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>First</title>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "function doTest() {\n"
            + "  location.replace('" + URL_SECOND + "');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"
            + "</body></html>";

        final String secondContent = DOCTYPE_HTML
                + "<html><head><title>Second</title></head>\n"
                + "<body onload='window.top.name += \"on-load\" + \"\\u00a7\";'></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondContent);

        final WebDriver driver = loadPage2(html);

        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
        assertTitle(driver, "Second");
        assertEquals(2, getMockWebConnection().getRequestCount());
    }

    /**
     * Test for <tt>replace</tt>.
     * @throws Exception if the test fails
     */
    @Test
    public void replaceFirstInHistory() throws Exception {
        final String firstContent = DOCTYPE_HTML
            + "<html><head><title>First Page</title><script>\n"
            + "function doTest() {\n"
            + "  location.replace('" + URL_SECOND + "');\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "</body></html>";

        final String secondContent = DOCTYPE_HTML
                + "<html><head><title>Second Page</title></head><body></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondContent);

        final WebDriver driver = loadPageWithAlerts2(firstContent);
        assertTitle(driver, "Second Page");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void assign() throws Exception {
        final String firstContent = DOCTYPE_HTML
            + "<html><head><title>First</title><script>\n"
            + "  function test() {\n"
            + "    location.assign('" + URL_SECOND + "');\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final String secondContent = DOCTYPE_HTML
                + "<html><head><title>Second</title></head><body></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondContent);

        final WebDriver driver = loadPage2(firstContent, URL_FIRST);
        assertTitle(driver, "Second");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("on-load")
    public void assignOnload() throws Exception {
        final String firstContent = DOCTYPE_HTML
            + "<html><head><title>First</title><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    location.assign('" + URL_SECOND + "');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        final String secondContent = DOCTYPE_HTML
                + "<html><head><title>Second</title></head>\n"
                + "<body onload='window.top.name += \"on-load\" + \"\\u00a7\";'></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondContent);

        final WebDriver driver = loadPage2(firstContent);

        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
        assertTitle(driver, "Second");
        assertEquals(2, getMockWebConnection().getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void assingByEquals() throws Exception {
        final String firstContent = DOCTYPE_HTML
            + "<html><head><title>First</title><script>\n"
            + "  function test() {\n"
            + "    location = '" + URL_SECOND + "';\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final String secondContent = DOCTYPE_HTML
                + "<html><head><title>Second</title></head><body></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondContent);

        final WebDriver driver = loadPage2(firstContent, URL_FIRST);
        assertTitle(driver, "Second");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("on-load")
    public void assingByEqualsOnload() throws Exception {
        final String firstContent = DOCTYPE_HTML
            + "<html><head><title>First</title><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    location  = '" + URL_SECOND + "';\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        final String secondContent = DOCTYPE_HTML
                + "<html><head><title>Second</title></head>\n"
                + "<body onload='window.top.name += \"on-load\" + \"\\u00a7\";'></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondContent);

        final WebDriver driver = loadPage2(firstContent);

        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
        assertTitle(driver, "Second");
        assertEquals(2, getMockWebConnection().getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void changeLocationToNonHtml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + "      document.location.href = 'foo.txt';\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "foo.txt"), "bla bla", MimeType.TEXT_PLAIN);
        final WebDriver driver = loadPage2(html, URL_FIRST);
        assertTrue(driver.getPageSource().contains("bla bla"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo")
    public void jsLocation() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "      document.location.href = 'javascript:log(\"foo\")';\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§", "§§URL§§", "§§URL§§"})
    public void testToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var l = window.location;\n"
            + "  log(l);\n"
            + "  log('' + l);\n"
            + "  log(l.toString());\n"
            + "</script>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1 2 3")
    public void href_postponed() throws Exception {
        final String firstHtml = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function test() {\n"
            + "  document.title += ' 1';\n"
            + "  self.frames['frame1'].document.location.href = '" + URL_SECOND + "';\n"
            + "  document.title += ' 2';\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <iframe name='frame1' id='frame1'/>\n"
            + "</body></html>";
        final String secondHtml = DOCTYPE_HTML
                + "<html><body><script>top.document.title += ' 3';</script></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondHtml);

        final WebDriver driver = loadPage2(firstHtml);

        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * The navigation started by the script is replaced by the one of the link. Firefox cancels the first one
     * before the request is sent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"", "foo3.html", "foo2.html"},
            FF = {"", "foo2.html"},
            FF_ESR = {"", "foo2.html"})
    @HtmlUnitNYI(FF = {"", "foo3.html", "foo2.html"},
            FF_ESR = {"", "foo3.html", "foo2.html"})
    public void onlick_set_location_WithHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "  <a href='foo2.html' onclick='document.location = \"foo3.html\"'>click me</a>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("");
        final WebDriver driver = loadPage2(html);

        assertEquals(ArrayUtils.EMPTY_STRING_ARRAY, getMockWebConnection().getRequestedUrls(URL_FIRST));
        driver.findElement(By.tagName("a")).click();

        assertEquals(getExpectedAlerts(), getMockWebConnection().getRequestedUrls(URL_FIRST));
        assertEquals(URL_FIRST + "foo2.html", driver.getCurrentUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "foo3.html"})
    public void onlick_set_location_WithoutHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "  <a onclick='document.location = \"foo3.html\"'>click me</a>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("");
        final WebDriver driver = loadPage2(html);
        driver.findElement(By.tagName("a")).click();

        assertEquals(getExpectedAlerts(), getMockWebConnection().getRequestedUrls(URL_FIRST));
        assertEquals(URL_FIRST + "foo3.html", driver.getCurrentUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"supported", "onhashchange §§URL§§#1 §§URL§§"})
    public void onHashChange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + " if ('onhashchange' in window) { log('supported') }\n"
            + " function locationHashChanged(event) {\n"
            + "   if (event) {\n"
            + "     log('onhashchange ' + event.newURL + ' ' + event.oldURL);\n"
            + "   } else {\n"
            + "     log('onhashchange -');\n"
            + "   }\n"
            + " }\n"
            + " window.onhashchange = locationHashChanged;\n"
            + "</script>\n"
            + "<body>\n"
            + "  <a id='click' href='#1'>change hash</a>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);

        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, getExpectedAlerts()[0]);
        Thread.sleep(100);

        driver.findElement(By.id("click")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("onhashchange #/foo")
    public void getNextPageWithOnlyHashChangeShouldTriggerHashChangeEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + " window.onhashchange = function(event) {\n"
            + "    log('onhashchange ' + window.location.hash);\n"
            + " }\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.navigate().to(driver.getCurrentUrl() + "#/foo");

        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"supported", "onhashchange §§URL§§#1  §§URL§§"})
    public void onHashChangeJS() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + " if ('onhashchange' in window) { log('supported') }\n"
            + " function locationHashChanged(event) {\n"
            + "   if (event) {\n"
            + "     log('onhashchange ' + event.newURL + '  ' + event.oldURL);\n"
            + "   } else {\n"
            + "     log('onhashchange -');\n"
            + "   }\n"
            + " }\n"
            + " window.onhashchange = locationHashChanged;\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <button id='click' onclick='location.hash=1'>change hash</button>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts()[0]);
        sleepRealBrowser(100);

        driver.findElement(By.id("click")).click();
        sleepRealBrowser(100);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"opened", "closed", "href changed", "§§URL§§test.html"})
    public void locationAfterOpenClosePopup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <title>test</title>\n"
            + "  <script>\n"
            + LOG_SESSION_STORAGE_FUNCTION
            + "    function test() {\n"
            + "      var win = window.open('" + URL_SECOND + "','test','',true);\n"
            + "      log('opened');\n"
            + "      win.close();\n"
            + "      log('closed');\n"
            + "      location.href = 'test.html';\n"
            + "      log('href changed');\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <button id='click' onclick='test()'>Test</button>\n"
            + "</body>\n"
            + "</html>";
        final String popup = DOCTYPE_HTML
              + "<html>\n"
              + "<head>\n"
              + "  <title>popup with script</title>\n"
              + "  <script>\n"
              + LOG_SESSION_STORAGE_FUNCTION
              + "    log('the root of all evil');\n"
              + "  </script>\n"
              + "</head>\n"
              + "<body>Popup</body>\n"
              + "</html>";
        final String target = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <title>target</title>\n"
            + "</head>\n"
            + "<body>Target</body>\n"
            + "</html>";

        getMockWebConnection().setResponse(URL_SECOND, popup);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "test.html"), target);

        expandExpectedAlertsVariables(URL_FIRST);
        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("click")).click();

        sleepRealBrowser(400);

        verifySessionStorage2(driver, getExpectedAlerts()[0], getExpectedAlerts()[1], getExpectedAlerts()[2]);
        assertEquals(getExpectedAlerts()[3], driver.getCurrentUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void refererHeaderWhenSettingLocation() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><title>Base</title></head>\n"
                + "<body>\n"
                + "  <a id='link' href='content.html' target='content'>Link</a>\n"
                + "  <a id='jsLink' href='#' onclick=\"javascript:window.location='content.html';\">jsLink</a>\n"
                + "</body></html>";

        final String content = DOCTYPE_HTML
                + "<html><head><title>Content</title></head><body><p>content</p></body></html>";

        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(new URL(URL_FIRST, "content.html"), content);

        expandExpectedAlertsVariables(URL_FIRST);
        final WebDriver driver = loadPage2(html);

        assertEquals(1, conn.getRequestCount());

        // click an anchor with href and target
        driver.findElement(By.id("link")).click();

        // because real browsers are doing the open async, we have to be a bit patient
        sleepRealBrowser(DEFAULT_WAIT_TIME.toMillis());

        assertEquals(2, conn.getRequestCount());
        Map<String, String> lastAdditionalHeaders = conn.getLastAdditionalHeaders();
        assertEquals(getExpectedAlerts()[0], lastAdditionalHeaders.get(HttpHeader.REFERER));

        loadPage2(html);
        assertEquals(3, conn.getRequestCount());
        // click an anchor with onclick which sets frame.location
        driver.findElement(By.id("jsLink")).click();
        assertEquals(4, conn.getRequestCount());
        lastAdditionalHeaders = conn.getLastAdditionalHeaders();
        assertEquals(getExpectedAlerts()[0], lastAdditionalHeaders.get(HttpHeader.REFERER));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§path1/newContent.html", "§§URL§§path1/menu.html"})
    public void settingRelativeLocation() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><title>Frameset</title></head>\n"
                + "<frameset rows='20%,80%'>\n"
                + "  <frame src='path1/menu.html' name='menu'>\n"
                + "  <frame src='path2/content.html' name='content'>\n"
                + "</frameset></html>";

        final String menu = DOCTYPE_HTML
                + "<html><head><title>Menu</title></head>\n"
                + "<body>\n"
                + "  <a id='link' href='newContent.html' target='content'>Link</a>\n"
                + "  <a id='jsLink' href='#' "
                        + "onclick=\"javascript:top.content.location='newContent.html';\">jsLink</a>\n"
                + "</body></html>";

        final String content = DOCTYPE_HTML
                + "<html><head><title>Content</title></head><body><p>content</p></body></html>";
        final String newContent = DOCTYPE_HTML
                + "<html><head><title>New Content</title></head><body><p>new content</p></body></html>";

        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(new URL(URL_FIRST, "path1/menu.html"), menu);
        conn.setResponse(new URL(URL_FIRST, "path2/content.html"), content);
        conn.setResponse(new URL(URL_FIRST, "path1/newContent.html"), newContent);

        expandExpectedAlertsVariables(URL_FIRST);
        final WebDriver driver = loadPage2(html);

        assertEquals(3, conn.getRequestCount());

        // click an anchor with href and target
        driver.switchTo().frame(0);
        driver.findElement(By.id("link")).click();
        sleepRealBrowser(400);

        assertEquals(4, conn.getRequestCount());
        assertEquals(getExpectedAlerts()[0], conn.getLastWebRequest().getUrl());
        Map<String, String> lastAdditionalHeaders = conn.getLastAdditionalHeaders();
        assertEquals(getExpectedAlerts()[1], lastAdditionalHeaders.get(HttpHeader.REFERER));

        // click an anchor with onclick which sets frame.location
        driver.findElement(By.id("jsLink")).click();
        sleepRealBrowser(400);

        assertEquals(5, conn.getRequestCount());
        assertEquals(getExpectedAlerts()[0], conn.getLastWebRequest().getUrl());
        lastAdditionalHeaders = conn.getLastAdditionalHeaders();
        assertEquals(getExpectedAlerts()[1], lastAdditionalHeaders.get(HttpHeader.REFERER));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§newContent.html", "§§URL§§menu.html"})
    public void refererHeaderWhenSettingFrameLocation() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><title>Frameset</title></head>\n"
                + "<frameset rows='20%,80%'>\n"
                + "  <frame src='menu.html' name='menu'>\n"
                + "  <frame src='content.html' name='content'>\n"
                + "</frameset></html>";

        final String menu = DOCTYPE_HTML
                + "<html><head><title>Menu</title></head>\n"
                + "<body>\n"
                + "  <a id='link' href='newContent.html' target='content'>Link</a>\n"
                + "  <a id='jsLink' href='#' "
                        + "onclick=\"javascript:top.content.location='newContent.html';\">jsLink</a>\n"
                + "</body></html>";

        final String content = DOCTYPE_HTML
                + "<html><head><title>Content</title></head><body><p>content</p></body></html>";
        final String newContent = DOCTYPE_HTML
                + "<html><head><title>New Content</title></head><body><p>new content</p></body></html>";

        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(new URL(URL_FIRST, "menu.html"), menu);
        conn.setResponse(new URL(URL_FIRST, "content.html"), content);
        conn.setResponse(new URL(URL_FIRST, "newContent.html"), newContent);

        expandExpectedAlertsVariables(URL_FIRST);
        final WebDriver driver = loadPage2(html);

        assertEquals(3, conn.getRequestCount());

        // click an anchor with href and target
        driver.switchTo().frame(0);
        driver.findElement(By.id("link")).click();
        sleepRealBrowser(400);

        assertEquals(4, conn.getRequestCount());
        assertEquals(getExpectedAlerts()[0], conn.getLastWebRequest().getUrl());
        Map<String, String> lastAdditionalHeaders = conn.getLastAdditionalHeaders();
        assertEquals(getExpectedAlerts()[1], lastAdditionalHeaders.get(HttpHeader.REFERER));

        // click an anchor with onclick which sets frame.location
        driver.findElement(By.id("jsLink")).click();
        sleepRealBrowser(400);

        assertEquals(5, conn.getRequestCount());
        assertEquals(getExpectedAlerts()[0], conn.getLastWebRequest().getUrl());
        lastAdditionalHeaders = conn.getLastAdditionalHeaders();
        assertEquals(getExpectedAlerts()[1], lastAdditionalHeaders.get(HttpHeader.REFERER));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void origin() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><script>\n"
                + LOG_TITLE_FUNCTION
                + "  log(window.location.origin);\n"
                + "</script></body></html>";

        final URL url = URL_FIRST;
        final String origin = url.getProtocol() + "://" + url.getHost() + ':' + url.getPort();
        expandExpectedAlertsVariables(origin);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void documentOrigin() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><script>\n"
                + LOG_TITLE_FUNCTION
                + "  log(document.location.origin);\n"
                + "</script></body></html>";

        final URL url = URL_FIRST;
        final String origin = url.getProtocol() + "://" + url.getHost() + ':' + url.getPort();
        expandExpectedAlertsVariables(origin);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "null",
            CHROME = "§§URL§§a.html?p1=sieben&p2",
            EDGE = "§§URL§§a.html?p1=sieben&p2")
    public void reloadGet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head></head>\n"
            + "  <body>\n"
            + "    <a href='javascript:window.location.reload(true);' id='link'>reload</a>\n"
            + "  </body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(html, new URL(URL_FIRST + "a.html?p1=sieben&p2"));
        assertEquals(1, getMockWebConnection().getRequestCount());

        driver.findElement(By.id("link")).click();
        sleepRealBrowser(400);

        assertEquals(2, getMockWebConnection().getRequestCount());

        assertEquals(HttpMethod.GET, getMockWebConnection().getLastWebRequest().getHttpMethod());
        assertEquals(URL_FIRST + "a.html?p1=sieben&p2", getMockWebConnection().getLastWebRequest().getUrl());

        final List<NameValuePair> params = getMockWebConnection().getLastWebRequest().getRequestParameters();
        assertEquals(2, params.size());
        assertEquals("p1", params.get(0).getName());
        assertEquals("sieben", params.get(0).getValue());
        assertEquals("p2", params.get(1).getName());
        assertEquals("", params.get(1).getValue());

        expandExpectedAlertsVariables(URL_FIRST);
        final Map<String, String> additionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        assertNull(additionalHeaders.get(HttpHeader.ORIGIN));
        assertEquals(getExpectedAlerts()[0], "" + additionalHeaders.get(HttpHeader.REFERER));
        assertEquals("localhost:" + PORT, additionalHeaders.get(HttpHeader.HOST));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "§§URL§§a.html",
            FF = "null",
            FF_ESR = "null")
    public void reloadGetNoHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head></head>\n"
            + "  <body>\n"
            + "    <button onclick='window.location.reload();' id='reload'>reload</button>\n"
            + "    <button onclick='window.document.title=window.location.toString();' "
                        + "id='log'>log location</button>\n"
            + "  </body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(html, new URL(URL_FIRST + "a.html"));
        assertEquals(1, getMockWebConnection().getRequestCount());

        driver.findElement(By.id("reload")).click();
        assertEquals(2, getMockWebConnection().getRequestCount());

        assertEquals(HttpMethod.GET, getMockWebConnection().getLastWebRequest().getHttpMethod());
        assertEquals(URL_FIRST + "a.html", getMockWebConnection().getLastWebRequest().getUrl());
        expandExpectedAlertsVariables(URL_FIRST);
        final Map<String, String> additionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        assertNull(additionalHeaders.get(HttpHeader.ORIGIN));
        assertEquals(getExpectedAlerts()[0], "" + additionalHeaders.get(HttpHeader.REFERER));
        assertEquals("localhost:" + PORT, additionalHeaders.get(HttpHeader.HOST));

        assertEquals(URL_FIRST + "a.html", driver.getCurrentUrl());
        driver.findElement(By.id("log")).click();
        assertEquals(URL_FIRST + "a.html", driver.getTitle());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = { "1", "2", "§§URL§§a.html", "§§URL§§a.html", "§§URL§§a.html#1",
                        "load",
                        "1 http://localhost:§§PORT§§/a.html",
                        "2 http://localhost:§§PORT§§/a.html#1",
                        "3 http://localhost:§§PORT§§/a.html#1",
                        "load",
                        "4 http://localhost:§§PORT§§/a.html#1"},
            FF = { "1", "2", "§§URL§§a.html", "null", "§§URL§§a.html#1",
                   "load",
                   "1 http://localhost:§§PORT§§/a.html",
                   "2 http://localhost:§§PORT§§/a.html#1",
                   "3 http://localhost:§§PORT§§/a.html#1",
                   "load",
                   "4 http://localhost:§§PORT§§/a.html#1"},
            FF_ESR = { "1", "2", "§§URL§§a.html", "null", "§§URL§§a.html#1",
                       "load",
                       "1 http://localhost:§§PORT§§/a.html",
                       "2 http://localhost:§§PORT§§/a.html#1",
                       "3 http://localhost:§§PORT§§/a.html#1",
                       "load",
                        "4 http://localhost:§§PORT§§/a.html#1"})
    public void reloadGetHashDetails() throws Exception {
        shutDownAll();

        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_SESSION_STORAGE_FUNCTION
            + "      function test() {\n"
            + "        log('1 ' + window.location);\n"
            + "        window.location.hash='1';\n"
            + "        log('2 ' + window.location);\n"
            + "        window.location.reload();\n"
            + "        log('3 ' + window.location);"
            + "      }\n"
            + "      log('load');\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body>\n"
            + "    <button onclick='test()' id='reload'>reload</button>\n"
            + "    <button onclick='log(\"4 \" + window.location.toString());' id='log'>log location</button>\n"
            + "  </body>\n"
            + "</html>";
        expandExpectedAlertsVariables(URL_FIRST);

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(html, new URL(URL_FIRST + "a.html"));
        assertEquals(Integer.parseInt(getExpectedAlerts()[0]), getMockWebConnection().getRequestCount());

        driver.findElement(By.id("reload")).click();
        // real ff seems to process the reload a bit async
        assertEquals(Integer.parseInt(getExpectedAlerts()[1]), () -> getMockWebConnection().getRequestCount(), Duration.ofMillis(100));

        assertEquals(HttpMethod.GET, getMockWebConnection().getLastWebRequest().getHttpMethod());

        assertEquals(getExpectedAlerts()[2], getMockWebConnection().getLastWebRequest().getUrl());
        final Map<String, String> additionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        assertNull(additionalHeaders.get(HttpHeader.ORIGIN));
        assertEquals(getExpectedAlerts()[3], "" + additionalHeaders.get(HttpHeader.REFERER));
        assertEquals("localhost:" + PORT, additionalHeaders.get(HttpHeader.HOST));

        assertEquals(getExpectedAlerts()[4], driver.getCurrentUrl());
        driver.findElement(By.id("log")).click();

        verifySessionStorage2(driver, Arrays.copyOfRange(getExpectedAlerts(), 5, getExpectedAlerts().length));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "§§URL§§a.html",
            FF = "null",
            FF_ESR = "null")
    public void reloadGetHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head></head>\n"
            + "  <body>\n"
            + "    <button onclick='window.location.hash=\"1\";' id='changeHash'>change hash</button>\n"
            + "    <button onclick='window.location.reload();' id='reload'>reload</button>\n"
            + "    <button onclick='window.document.title=window.location.toString();' id='log'>log location</button>\n"
            + "  </body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(html, new URL(URL_FIRST + "a.html"));
        assertEquals(1, getMockWebConnection().getRequestCount());

        // make sure changing the hash itself does not trigger the reload
        driver.findElement(By.id("changeHash")).click();
        assertEquals(1, getMockWebConnection().getRequestCount());

        // reload
        driver.findElement(By.id("reload")).click();
        assertEquals(2, getMockWebConnection().getRequestCount());

        assertEquals(HttpMethod.GET, getMockWebConnection().getLastWebRequest().getHttpMethod());
        assertEquals(URL_FIRST + "a.html", getMockWebConnection().getLastWebRequest().getUrl());
        expandExpectedAlertsVariables(URL_FIRST);
        final Map<String, String> additionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        assertNull(additionalHeaders.get(HttpHeader.ORIGIN));
        assertEquals(getExpectedAlerts()[0], "" + additionalHeaders.get(HttpHeader.REFERER));
        assertEquals("localhost:" + PORT, additionalHeaders.get(HttpHeader.HOST));

        assertEquals(URL_FIRST + "a.html#1", driver.getCurrentUrl());
        driver.findElement(By.id("log")).click();
        assertEquals(URL_FIRST + "a.html#1", driver.getTitle());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "§§URL§§a.html",
            FF = "null",
            FF_ESR = "null")
    public void reloadGetHashChanged() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head></head>\n"
            + "  <body>\n"
            + "    <button onclick='window.location.hash=\"1\";' id='changeHash'>change hash</button>\n"
            + "    <button onclick='window.location.reload();' id='reload'>reload</button>\n"
            + "    <button onclick='window.document.title=window.location.toString();' id='log'>log location</button>\n"
            + "  </body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(html, new URL(URL_FIRST + "a.html#abc"));
        assertEquals(1, getMockWebConnection().getRequestCount());

        // make sure changing the hash itself does not trigger the reload
        driver.findElement(By.id("changeHash")).click();
        assertEquals(1, getMockWebConnection().getRequestCount());

        // reload
        driver.findElement(By.id("reload")).click();
        assertEquals(2, getMockWebConnection().getRequestCount());

        assertEquals(HttpMethod.GET, getMockWebConnection().getLastWebRequest().getHttpMethod());
        assertEquals(URL_FIRST + "a.html", getMockWebConnection().getLastWebRequest().getUrl());
        expandExpectedAlertsVariables(URL_FIRST);
        final Map<String, String> additionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        assertNull(additionalHeaders.get(HttpHeader.ORIGIN));
        assertEquals(getExpectedAlerts()[0], "" + additionalHeaders.get(HttpHeader.REFERER));
        assertEquals("localhost:" + PORT, additionalHeaders.get(HttpHeader.HOST));

        assertEquals(URL_FIRST + "a.html#1", driver.getCurrentUrl());
        driver.findElement(By.id("log")).click();
        assertEquals(URL_FIRST + "a.html#1", driver.getTitle());
    }

    /**
     * Reloads the result of a POST request; the POST request is sent again.
     * Firefox asks whether to resend the data; the driver dismisses this prompt
     * (unhandledPromptBehavior), therefore there is no reload with the real Firefox.
     * When the prompt is accepted, Firefox sends the referrer of the original request
     * (HtmlUnit simulates that).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"1", "2", "3", "a.html?urlParam=urlVal",
                       "4", "http://§§URL§§", "http://§§URL§§/second/a.html?urlParam=urlVal", "§§URL§§"},
            FF = {"1", "2", "3", "a.html?urlParam=urlVal",
                  "4", "http://§§URL§§", "http://§§URL§§/", "§§URL§§"},
            FF_ESR = {"1", "2", "3", "a.html?urlParam=urlVal",
                      "4", "http://§§URL§§", "http://§§URL§§/", "§§URL§§"})
    @BuggyWebDriver(FF = {"1", "2", "2", "a.html?urlParam=urlVal",
                          "4", "http://§§URL§§", "http://§§URL§§/", "§§URL§§"},
            FF_ESR = {"1", "2", "2", "a.html?urlParam=urlVal",
                      "4", "http://§§URL§§", "http://§§URL§§/", "§§URL§§"})
    public void reloadPost() throws Exception {
        final String form = DOCTYPE_HTML
              + "<html>\n"
              + "  <head></head>\n"
              + "  <body>\n"
              + "    <form method='POST' name='form' action='" + URL_SECOND + "a.html?urlParam=urlVal'>\n"
              + "      <input type='hidden' name='p1' value='seven'>\n"
              + "      <input type='hidden' name='p2' value=''>\n"
              + "      <input type='submit' id='enter' name='sub' value='ok'>\n"
              + "    </form>\n"
              + "  </body>\n"
              + "</html>";

        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head></head>\n"
            + "  <body>\n"
            + "    <a href='javascript:window.location.reload(true);' id='link'>reload</a>\n"
            + "  </body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse(html);

        final WebDriver driver = loadPage2(form, URL_FIRST);
        assertEquals(Integer.parseInt(getExpectedAlerts()[0]), getMockWebConnection().getRequestCount());

        driver.findElement(By.id("enter")).click();
        sleepRealBrowser(400);

        assertEquals(Integer.parseInt(getExpectedAlerts()[1]), getMockWebConnection().getRequestCount());

        driver.findElement(By.id("link")).click();
        sleepRealBrowser(400);

        assertEquals(Integer.parseInt(getExpectedAlerts()[2]), getMockWebConnection().getRequestCount());

        assertEquals(HttpMethod.POST, getMockWebConnection().getLastWebRequest().getHttpMethod());
        assertEquals(URL_SECOND + getExpectedAlerts()[3], getMockWebConnection().getLastWebRequest().getUrl());

        final List<NameValuePair> params = getMockWebConnection().getLastWebRequest().getRequestParameters();
        assertEquals(Integer.parseInt(getExpectedAlerts()[4]), params.size());

        assertEquals("urlParam", params.get(0).getName());
        assertEquals("urlVal", params.get(0).getValue());

        assertEquals("p1", params.get(1).getName());
        assertEquals("seven", params.get(1).getValue());
        assertEquals("p2", params.get(2).getName());
        assertEquals("", params.get(2).getValue());

        assertEquals("sub", params.get(3).getName());
        assertEquals("ok", params.get(3).getValue());

        expandExpectedAlertsVariables("localhost:" + PORT);
        final Map<String, String> additionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        assertEquals(getExpectedAlerts()[5], additionalHeaders.get(HttpHeader.ORIGIN));
        assertEquals(getExpectedAlerts()[6], additionalHeaders.get(HttpHeader.REFERER));
        assertEquals(getExpectedAlerts()[7], additionalHeaders.get(HttpHeader.HOST));
    }

    /**
     * Tests that location.reload() works correctly when invoked across frames.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§upper.html", "§§URL§§lower.html"})
    public void reloadAcrossFrames() throws Exception {
        final String framesetContent = DOCTYPE_HTML
            + "<html>\n"
            + "  <frameset rows='100,*'>\n"
            + "    <frame name='upper' src='upper.html'/>\n"
            + "    <frame name='lower' src='lower.html'/>\n"
            + "  </frameset>\n"
            + "</html>";

        final String upperContent = DOCTYPE_HTML
            + "<html><body><h1>upper</h1></body></html>";
        final String lowerContent = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "function test() {\n"
            + "  parent.upper.location.reload();\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body><h1>lower</h1><button id='tester' onclick='test()'>test</button></body></html>";

        getMockWebConnection().setResponse(URL_FIRST, framesetContent);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "upper.html"), upperContent);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "lower.html"), lowerContent);

        final WebDriver driver = loadPage2(framesetContent, URL_FIRST);

        expandExpectedAlertsVariables(URL_FIRST);
        driver.switchTo().frame("upper");
        assertEquals(getExpectedAlerts()[0],
                ((JavascriptExecutor) driver).executeScript("return document.location.href"));
        driver.switchTo().defaultContent();
        driver.switchTo().frame("lower");
        assertEquals(getExpectedAlerts()[1],
                ((JavascriptExecutor) driver).executeScript("return document.location.href"));

        driver.findElement(By.id("tester")).click();

        driver.switchTo().defaultContent();
        driver.switchTo().frame("upper");
        assertEquals(getExpectedAlerts()[0],
                ((JavascriptExecutor) driver).executeScript("return document.location.href"));
        driver.switchTo().defaultContent();
        driver.switchTo().frame("lower");
        assertEquals(getExpectedAlerts()[1],
                ((JavascriptExecutor) driver).executeScript("return document.location.href"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ancestorOrigins,assign,hash,host,hostname,href,origin,"
            + "pathname,port,protocol,reload,replace,search,toString")
    @HtmlUnitNYI(
            CHROME = "assign,hash,host,hostname,href,origin,"
                    + "pathname,port,protocol,reload,replace,search,toString",
            EDGE = "assign,hash,host,hostname,href,origin,"
                    + "pathname,port,protocol,reload,replace,search,toString",
            FF = "assign,hash,host,hostname,href,origin,"
                    + "pathname,port,protocol,reload,replace,search,toString",
            FF_ESR = "assign,hash,host,hostname,href,origin,"
                    + "pathname,port,protocol,reload,replace,search,toString")
    public void keys() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var keys = Object.keys(location);\n"
            + "  keys.sort();\n"
            + "  log(keys);\n"
            + "</script></head>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    public void protoKeys() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var keys = Object.keys(location.__proto__);\n"
            + "  keys.sort();\n"
            + "  log(keys);\n"
            + "</script></head>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"assign - {\"writable\":false,\"enumerable\":true,\"configurable\":false}",
             "hash - {\"enumerable\":true,\"configurable\":false}",
             "host - {\"enumerable\":true,\"configurable\":false}",
             "hostname - {\"enumerable\":true,\"configurable\":false}",
             "href - {\"enumerable\":true,\"configurable\":false}",
             "origin - {\"enumerable\":true,\"configurable\":false}",
             "pathname - {\"enumerable\":true,\"configurable\":false}",
             "port - {\"enumerable\":true,\"configurable\":false}",
             "protocol - {\"enumerable\":true,\"configurable\":false}",
             "reload - {\"writable\":false,\"enumerable\":true,\"configurable\":false}",
             "replace - {\"writable\":false,\"enumerable\":true,\"configurable\":false}",
             "search - {\"enumerable\":true,\"configurable\":false}",
             "toString - {\"writable\":false,\"enumerable\":true,\"configurable\":false}"})
    public void ownPropertyDescriptor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var props = ['assign', 'hash', 'host', 'hostname', 'href', "
                    + "'origin', 'pathname', 'port', 'protocol', 'reload', 'replace', 'search', 'toString'];\n"
            + "  props.forEach("
            + "    item => log(item + ' - ' + JSON.stringify(Object.getOwnPropertyDescriptor(window.location, item)))"
            + "  );\n"
            + "</script></head>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that modifying <tt>window.location.hash</tt> works, but that it doesn't
     * force the page to reload from the server. This is very important for the Dojo
     * unit tests, which will keep reloading themselves if the page gets reloaded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "#b"})
    public void setHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<a id='a' onclick='log(location.hash);location.hash=\"b\";log(location.hash);'>go</a>\n"
            + "<h2 id='b'>...</h2>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();

        verifyTitle2(driver, getExpectedAlerts());

        assertEquals(URL_FIRST, getMockWebConnection().getLastWebRequest().getUrl());
        assertEquals(1, getMockWebConnection().getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§#newHash")
    public void setHashUpdatesPageUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<a id='a' onclick='location.hash=\"newHash\"'>go</a>'>go</a>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();

        expandExpectedAlertsVariables(URL_FIRST);

        assertEquals(getExpectedAlerts()[0], driver.getCurrentUrl());
        assertEquals(1, getMockWebConnection().getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"about:blank", "about:blank#foo", "about:blank#foo"})
    public void setHashAboutBlank() throws Exception {
        WebDriver driver = getWebDriver();
        driver.get("about:blank");

        assertEquals(getExpectedAlerts()[0], driver.getCurrentUrl());
        assertEquals(0, getMockWebConnection().getRequestCount());

        ((JavascriptExecutor) driver).executeScript("location.hash = 'foo'");
        assertEquals(getExpectedAlerts()[1], driver.getCurrentUrl());
        assertEquals(0, getMockWebConnection().getRequestCount());

        driver.navigate().refresh();
        assertEquals(getExpectedAlerts()[2], driver.getCurrentUrl());
        assertEquals(0, getMockWebConnection().getRequestCount());
    }

    /**
     * Setting location.protocol to an invalid scheme.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException",
                      "loads 1"})
    public void setProtocolInvalid() throws Exception {
        setFrameProtocol("1x");
    }

    /**
     * Setting location.protocol to an empty string.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException",
                      "loads 1"})
    public void setProtocolEmpty() throws Exception {
        setFrameProtocol("");
    }

    /**
     * Setting location.protocol to 'ftp' (no http(s) scheme, no navigation).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http:",
                      "loads 1"})
    public void setProtocolFtp() throws Exception {
        setFrameProtocol("ftp");
    }

    /**
     * Setting location.protocol to 'file' for an url with a port (the scheme is not changed,
     * the url is navigated again).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http:",
                                "loads 2"},
            FF = {"http:",
                  "loads 1"},
            FF_ESR = {"http:",
                      "loads 1"})
    public void setProtocolFileWithPort() throws Exception {
        setFrameProtocol("file");
    }

    /**
     * Setting location.protocol to a not special scheme (the scheme is not changed).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http:",
                                "loads 2"},
            FF = {"http:",
                  "loads 1"},
            FF_ESR = {"http:",
                      "loads 1"})
    public void setProtocolNotSpecial() throws Exception {
        setFrameProtocol("foo");
    }

    /**
     * Sets the protocol of the location of a frame; logs the exception, the protocol and
     * the number of loads of the frame.
     */
    private void setFrameProtocol(final String protocol) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var loads = 0;\n"
            + "  function test() {\n"
            + "    try {\n"
            + "      frames.f.location.protocol = '" + protocol + "';\n"
            + "      log(frames.f.location.protocol);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    setTimeout(function() { log('loads ' + loads); }, 500);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<iframe name='f' src='" + URL_SECOND + "' onload='loads++'></iframe>\n"
            + "</body></html>";
        getMockWebConnection().setResponse(URL_SECOND, DOCTYPE_HTML + "<html><body>frame</body></html>");

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The port is not changed, but the page is loaded again.
     * Firefox throws one of its internal exceptions and does not navigate.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"§§URL§§second/", "loads 2"},
            FF = {"NS_ERROR_PORT_ACCESS_NOT_ALLOWED/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_PORT_ACCESS_NOT_ALLOWED/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"§§URL§§second/", "loads 2"},
            FF_ESR = {"§§URL§§second/", "loads 2"})
    public void setPortInvalid() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("port", "abc");
    }

    /**
     * The port is not changed, but the page is loaded again.
     * Firefox throws one of its internal exceptions and does not navigate.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"§§URL§§second/", "loads 2"},
            FF = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"§§URL§§second/", "loads 2"},
            FF_ESR = {"§§URL§§second/", "loads 2"})
    public void setPortOverflow() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("port", "99999");
    }

    /**
     * Only the leading digits are used.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/", "loads 2"})
    public void setPortLeadingDigits() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("port", PORT + "abc");
    }

    /**
     * The port is not changed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://127.0.0.1:§§PORT§§/second/", "loads 2"})
    public void setHostInvalidPort() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "127.0.0.1:abc");
    }

    /**
     * The port is not changed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://127.0.0.1:§§PORT§§/second/", "loads 2"})
    public void setHostEmptyPort() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "127.0.0.1:");
    }

    /**
     * The port is not changed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://127.0.0.1:§§PORT§§/second/", "loads 2"})
    public void setHostKeepsPort() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "127.0.0.1");
    }

    /**
     * One leading question mark is ignored.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/?x=1", "loads 2"})
    public void setSearch() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("search", "?x=1");
    }

    /**
     * The question mark is added.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/?x=1", "loads 2"})
    public void setSearchWithoutQuestionMark() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("search", "x=1");
    }

    /**
     * Only one leading question mark is ignored.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/??x=1", "loads 2"})
    public void setSearchTwoQuestionMarks() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("search", "??x=1");
    }

    /**
     * The question mark is still there.
     * Firefox removes it.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"§§URL§§second/?", "loads 2"},
            FF = {"§§URL§§second/", "loads 2"},
            FF_ESR = {"§§URL§§second/", "loads 2"})
    @HtmlUnitNYI(FF = {"§§URL§§second/?", "loads 2"},
            FF_ESR = {"§§URL§§second/?", "loads 2"})
    public void setSearchEmpty() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("search", "");
    }

    /**
     * The question mark is still there.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/?", "loads 2"})
    public void setSearchOnlyQuestionMark() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("search", "?");
    }

    /**
     * The hash sign is part of the search.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/?a%23b", "loads 2"})
    public void setSearchHash() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("search", "?a#b");
    }

    /**
     * Already encoded characters are not encoded again.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/?a=%20%C3%BC&b=1", "loads 2"})
    public void setSearchEncoded() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("search", "?a=%20%C3%BC&b=1");
    }

    /**
     * Test case.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/?a%20b", "loads 2"})
    public void setSearchBlank() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("search", "?a b");
    }

    /**
     * The host is required.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostEmpty() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "");
    }

    /**
     * Tabs are removed, the host is empty.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostOnlyTab() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "\\t");
    }

    /**
     * The host in front of the slash is empty.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostOnlyPath() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "/x");
    }

    /**
     * The host contains a forbidden character.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostInvalid() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "a<b");
    }

    /**
     * The last part of the address is too large.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_FAILURE/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_FAILURE/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostInvalidIPv4() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "1.2.3.256");
    }

    /**
     * The closing bracket is missing.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostInvalidIPv6() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", "[::1");
    }

    /**
     * The url is not changed, but loaded again.
     * Firefox throws one of its internal exceptions and does not navigate.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"§§URL§§second/", "loads 2"},
            FF = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"§§URL§§second/", "loads 2"},
            FF_ESR = {"§§URL§§second/", "loads 2"})
    public void setHostOnlyPort() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("host", ":81");
    }

    /**
     * The host is required.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_UNEXPECTED/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostnameEmpty() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("hostname", "");
    }

    /**
     * The host contains a forbidden character.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostnameInvalid() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("hostname", "a<b");
    }

    /**
     * A port is not allowed.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostnameWithPort() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("hostname", "127.0.0.1:81");
    }

    /**
     * A port is not allowed.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"},
            FF_ESR = {"NS_ERROR_MALFORMED_URI/Exception", "§§URL§§second/", "loads 1"})
    @HtmlUnitNYI(FF = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"},
            FF_ESR = {"SyntaxError/DOMException", "§§URL§§second/", "loads 1"})
    public void setHostnameOnlyPort() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("hostname", ":81");
    }

    /**
     * The url is not changed, but loaded again.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/", "loads 2"})
    public void setHostnameSame() throws Exception {
        expandExpectedAlertsVariables(URL_FIRST.toExternalForm(), PORT);
        setFrameLocation("hostname", "localhost");
    }

    /**
     * There is no host to change and no error.
     * Firefox throws one of its internal exceptions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"about:blank", "about:blank"},
            FF = "NS_ERROR_FAILURE/Exception",
            FF_ESR = "NS_ERROR_FAILURE/Exception")
    @HtmlUnitNYI(FF = {"about:blank", "about:blank"},
            FF_ESR = {"about:blank", "about:blank"})
    public void setHostEmptyAboutBlank() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<iframe name='f'></iframe>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    frames.f.location.host = '';\n"
            + "    log(frames.f.location.href);\n"
            + "    frames.f.location.hostname = '';\n"
            + "    log(frames.f.location.href);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Sets a property of the location of a frame; logs the url and the number of loads of the frame.
     */
    private void setFrameLocation(final String property, final String value) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var loads = 0;\n"
            + "  window.onmessage = function(e) {\n"
            + "    loads++;\n"
            + "    window.url = e.data;\n"
            + "    if (loads == 1) {\n"
            + "      try {\n"
            + "        frames.f.location." + property + " = '" + value + "';\n"
            + "      } catch(ex) { logEx(ex); }\n"
            + "    }\n"
            + "  };\n"
            + "  setTimeout(function() { log(window.url); log('loads ' + loads); }, 800);\n"
            + "</script></head><body>\n"
            + "<iframe name='f' src='" + URL_SECOND + "'></iframe>\n"
            + "</body></html>";
        getMockWebConnection().setDefaultResponse(DOCTYPE_HTML
            + "<html><body><script>parent.postMessage(location.href, '*');</script></body></html>");

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }
}
