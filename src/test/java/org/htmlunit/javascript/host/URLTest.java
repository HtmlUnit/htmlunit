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
package org.htmlunit.javascript.host;

import static java.nio.charset.StandardCharsets.ISO_8859_1;

import java.io.File;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link URL}.
 *
 * @author Ronald Brill
 * @author Lai Quang Duong
 */
public class URLTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("function URL() { [native code] }")
    public void windowURL() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      log(window.URL);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"https://developer.mozilla.org/", "https://developer.mozilla.org/",
             "https://developer.mozilla.org/en-US/docs", "https://developer.mozilla.org/en-US/docs",
             "https://developer.mozilla.org/en-US/docs", "https://developer.mozilla.org/en-US/docs",
             "http://www.example.com/"})
    public void ctor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (typeof window.URL === 'function') {\n"
            + "        log(new URL('/', 'https://developer.mozilla.org'));\n"
            + "        var b = new URL('https://developer.mozilla.org');\n"
            + "        log(b);\n"
            + "        log(new URL('en-US/docs', b));\n"
            + "        var d = new URL('/en-US/docs', b);\n"
            + "        log(d);\n"
            + "        log(new URL('/en-US/docs', d));\n"
            + "        log(new URL('/en-US/docs', 'https://developer.mozilla.org/fr-FR/toto'));\n"
            + "        log(new URL('http://www.example.com', 'https://developers.mozilla.com'));\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"data:,foo", "data:,foo"})
    public void ctorDataUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (typeof window.URL === 'function') {\n"
            + "        log(new URL('data:,foo'));\n"
            + "        log(new URL('data:,foo', 'http://localhost:" + PORT + "/test/index.html'));\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"TypeError", "TypeError"})
    public void ctorInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (typeof window.URL === 'function') {\n"
            + "        try {\n"
            + "          new URL('/en-US/docs', '');\n"
            + "        } catch(e) { logEx(e); }\n"
            + "        try {\n"
            + "          new URL('/en-US/docs');\n"
            + "        } catch(e) { logEx(e); }\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("http://developer.mozilla.org")
    public void origin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (typeof window.URL === 'function') {\n"
            + "        var u = new URL('http://developer.mozilla.org/en-US/docs');\n"
            + "        log(u.origin);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("http://developer.mozilla.org")
    public void originDefaultPort() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (typeof window.URL === 'function') {\n"
            + "        var u = new URL('http://developer.mozilla.org:80/en-US/docs');\n"
            + "        log(u.origin);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("http://developer.mozilla.org:1234")
    public void originPort() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (typeof window.URL === 'function') {\n"
            + "        var u = new URL('http://developer.mozilla.org:1234/en-US/docs');\n"
            + "        log(u.origin);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(
            DEFAULT = {"§§URL§§", "200:Hello HtmlUnit", "200:Hello HtmlUnit",
                       "Failed to execute 'send' on 'XMLHttpRequest': Failed to load '§§URL§§'."},
            FF = {"§§URL§§", "200:Hello HtmlUnit", "200:Hello HtmlUnit",
                  "A network error occurred."},
            FF_ESR = {"§§URL§§", "200:Hello HtmlUnit", "200:Hello HtmlUnit",
                      "A network error occurred."})
    @HtmlUnitNYI(
            CHROME = {"§§URL§§", "200:Hello HtmlUnit", "200:Hello HtmlUnit",
                      "No entry for '§§URL§§' in the BlobUrlStore."},
            EDGE = {"§§URL§§", "200:Hello HtmlUnit", "200:Hello HtmlUnit",
                    "No entry for '§§URL§§' in the BlobUrlStore."},
            FF = {"§§URL§§", "200:Hello HtmlUnit", "200:Hello HtmlUnit",
                  "No entry for '§§URL§§' in the BlobUrlStore."},
            FF_ESR = {"§§URL§§", "200:Hello HtmlUnit", "200:Hello HtmlUnit",
                      "No entry for '§§URL§§' in the BlobUrlStore."})
    public void createObjectURL() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function get(url) {\n"
            + "  try {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.open('GET', url, false);\n"
            + "    xhr.send();\n"
            + "    return xhr.status + ':' + xhr.responseText;\n"
            + "  } catch (e) { return e.message; }\n"
            + "}\n"
            + "function test() {\n"
            + "  if (document.testForm.fileupload.files) {\n"
            + "    var files = document.testForm.fileupload.files;\n"

            + "    var url = window.URL.createObjectURL(files[0]);\n"
            + "    log(url);\n"
            + "    log(get(url));\n"
            + "    log(get(url + '#ignored'));\n"
            + "    window.URL.revokeObjectURL(url);\n"
            + "    log(get(url));\n"
            + "  }\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <form name='testForm'>\n"
            + "    <input type='file' id='fileupload' name='fileupload'>\n"
            + "  </form>\n"
            + "  <button id='testBtn' onclick='test()'>Tester</button>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);

        final File tstFile = File.createTempFile("HtmlUnitUploadTest", ".txt");
        try {
            FileUtils.writeStringToFile(tstFile, "Hello HtmlUnit", ISO_8859_1);

            final String path = tstFile.getCanonicalPath();
            driver.findElement(By.name("fileupload")).sendKeys(path);

            driver.findElement(By.id("testBtn")).click();

            final String[] alerts = StringUtils.split(driver.getTitle(), "§");
            final String blobUrl = alerts[0];

            expandExpectedAlertsVariables(blobUrl);

            assertEquals("blob:http://localhost:" + PORT + "/", blobUrl.substring(0, blobUrl.lastIndexOf('/') + 1));
            assertEquals(getExpectedAlerts()[0], blobUrl);
            assertEquals(getExpectedAlerts()[1], alerts[1]);
            assertEquals(getExpectedAlerts()[2], alerts[2]);
            assertEquals(getExpectedAlerts()[3], alerts[3]);
        }
        finally {
            FileUtils.deleteQuietly(tstFile);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§", "200:Hello HtmlUnit", "200:Hello HtmlUnit"})
    public void createObjectURL_revokeWithFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function get(url) {\n"
            + "  try {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.open('GET', url, false);\n"
            + "    xhr.send();\n"
            + "    return xhr.status + ':' + xhr.responseText;\n"
            + "  } catch (e) { return e.message; }\n"
            + "}\n"
            + "function test() {\n"
            + "  if (document.testForm.fileupload.files) {\n"
            + "    var files = document.testForm.fileupload.files;\n"

            + "    var url = window.URL.createObjectURL(files[0]);\n"
            + "    log(url);\n"
            + "    log(get(url + '#section1'));\n"
            + "    window.URL.revokeObjectURL(url + '#section1');\n"
            + "    log(get(url));\n"
            + "  }\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <form name='testForm'>\n"
            + "    <input type='file' id='fileupload' name='fileupload'>\n"
            + "  </form>\n"
            + "  <button id='testBtn' onclick='test()'>Tester</button>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);

        final File tstFile = File.createTempFile("HtmlUnitUploadTest", ".txt");
        try {
            FileUtils.writeStringToFile(tstFile, "Hello HtmlUnit", ISO_8859_1);

            final String path = tstFile.getCanonicalPath();
            driver.findElement(By.name("fileupload")).sendKeys(path);

            driver.findElement(By.id("testBtn")).click();

            final String[] alerts = StringUtils.split(driver.getTitle(), "§");
            final String blobUrl = alerts[0];

            expandExpectedAlertsVariables(blobUrl);

            assertEquals("blob:http://localhost:" + PORT + "/", blobUrl.substring(0, blobUrl.lastIndexOf('/') + 1));
            assertEquals(getExpectedAlerts()[0], blobUrl);
            assertEquals(getExpectedAlerts()[1], alerts[1]);
            assertEquals(getExpectedAlerts()[2], alerts[2]);
        }
        finally {
            FileUtils.deleteQuietly(tstFile);
        }
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "a=u&x="})
    public void searchParams() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (typeof window.URL === 'function') {\n"
            + "        var u = new URL('http://developer.mozilla.org/en-US/docs');\n"
            + "        log(u.searchParams);\n"
            + "        u = new URL('http://developer.mozilla.org/en-US/docs?a=u&x');\n"
            + "        log(u.searchParams);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "a=u&x=", "x=22", "x=22"})
    public void searchParamsSyncedWithUrlChanges() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (typeof window.URL === 'function') {\n"
            + "        var u = new URL('http://developer.mozilla.org/en-US/docs');\n"
            + "        log(u.searchParams);\n"
            + "        u = new URL('http://developer.mozilla.org/en-US/docs?a=u&x');\n"

            + "        var param = u.searchParams;\n"
            + "        log(param);\n"

            + "        u.search = 'x=22';\n"
            + "        log(u.searchParams);\n"
            + "        log(param);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"/", "/en-US/docs", "/en-US/docs"})
    public void getPathName() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('http://developer.mozilla.org');\n"
                        + "        log(u.pathname);\n"
                        + "        u = new URL('http://developer.mozilla.org/en-US/docs');\n"
                        + "        log(u.pathname);\n"
                        + "        u = new URL('http://developer.mozilla.org/en-US/docs?a=u&x');\n"
                        + "        log(u.pathname);\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"/path", "/path",
             "http://developer.mozilla.org/new/path?a=u&x",
             "http://developer.mozilla.org/?a=u&x"})
    public void setPathName() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('http://developer.mozilla.org');\n"
                        + "        u.pathname = 'path';\n"
                        + "        log(u.pathname);\n"
                        + "        u.pathname = '/path';\n"
                        + "        log(u.pathname);\n"
                        + "        u = new URL('http://developer.mozilla.org/en-US/docs?a=u&x');\n"
                        + "        u.pathname = 'new/path';"
                        + "        log(u.toString());\n"
                        + "        u.pathname='';\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "#abcd", "#bcd",
             "#hash", "http://developer.mozilla.org/?a=b#hash",
             "", "http://developer.mozilla.org/?a=b",
             "#undefined", "http://developer.mozilla.org/#undefined",
             "#null", "http://developer.mozilla.org/#null"})
    public void hash() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('http://developer.mozilla.org');\n"
                        + "        log(u.hash);\n"

                        + "        u = new URL('http://developer.mozilla.org#abcd');\n"
                        + "        log(u.hash);\n"

                        + "        u = new URL('http://developer.mozilla.org?a=b#bcd');\n"
                        + "        log(u.hash);\n"

                        + "        u.hash = 'hash';\n"
                        + "        log(u.hash);\n"
                        + "        log(u.toString());\n"

                        + "        u.hash = '';\n"
                        + "        log(u.hash);\n"
                        + "        log(u.toString());\n"

                        + "        u = new URL('http://developer.mozilla.org#bcd');\n"
                        + "        u.hash = undefined;\n"
                        + "        log(u.hash);\n"
                        + "        log(u.toString());\n"

                        + "        u = new URL('http://developer.mozilla.org#bcd');\n"
                        + "        u.hash = null;\n"
                        + "        log(u.hash);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"developer.mozilla.org", "developer.mozilla.org",
             "new.host", "new.host:1234", "new.host:1234", "0.0.91.160:80",
             "0.0.0.17:80", "0.0.6.182:80",
             "new.host", "new.host",
             "developer.mozilla.org", "developer.mozilla.org:4097", "developer.mozilla.org:80"})
    public void host() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://developer.mozilla.org/en-US/docs/Web/API/URL/host');\n"
                        + "        log(u.host);\n"

                        + "        u.host = '';\n"
                        + "        log(u.host);\n"

                        + "        u.host = 'new.host';\n"
                        + "        log(u.host);\n"

                        + "        u.host = 'new.host:1234';\n"
                        + "        log(u.host);\n"

                        + "        u.host = ':447';\n"
                        + "        log(u.host);\n"

                        + "        u.host = '23456:80';\n"
                        + "        log(u.host);\n"

                        + "        u.host = 17;\n"
                        + "        log(u.host);\n"

                        + "        u.host = 1718;\n"
                        + "        log(u.host);\n"

                        + "        var u = new URL('https://host.com');\n"
                        + "        u.host = 'new.host:443';\n" //same port as protocol
                        + "        log(u.host);\n"

                        + "        var u = new URL('http://host.com');\n"
                        + "        u.host = 'new.host:80';\n" //same port as protocol
                        + "        log(u.host);\n"

                        + "        u = new URL('https://developer.mozilla.org/en-US/docs/Web/API/URL/host');\n"
                        + "        log(u.host);"

                        + "        u = new URL('https://developer.mozilla.org:4097/en-US/docs/Web/API/URL/host');\n"
                        + "        log(u.host);"

                        + "        u = new URL('https://developer.mozilla.org:80/en-US/docs/Web/API/URL/host');\n"
                        + "        log(u.host);"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"developer.mozilla.org",
             "developer.mozilla.org", "https://developer.mozilla.org/en-US/docs/Web/API/URL/host",
             "htmlunit-dev.org", "https://htmlunit-dev.org/en-US/docs/Web/API/URL/host"})
    public void hostname() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://developer.mozilla.org:443/en-US/docs/Web/API/URL/host');\n"
                        + "        log(u.hostname);\n"

                        + "        u.hostname = '';\n"
                        + "        log(u.hostname);\n"
                        + "        log(u.toString());\n"

                        + "        u.hostname = 'htmlunit-dev.org';\n"
                        + "        log(u.hostname);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"developer.mozilla.org",
                       "developer.mozilla.org", "https://developer.mozilla.org/en-US/docs/Web/API/URL/host",
                       "developer.mozilla.org", "https://developer.mozilla.org/en-US/docs/Web/API/URL/host"},
            CHROME =  {"developer.mozilla.org",
                       "%20%20", "https://%20%20/en-US/docs/Web/API/URL/host",
                       "html%20unit", "https://html%20unit/en-US/docs/Web/API/URL/host"},
            EDGE = {"developer.mozilla.org",
                    "%20%20", "https://%20%20/en-US/docs/Web/API/URL/host",
                    "html%20unit", "https://html%20unit/en-US/docs/Web/API/URL/host"})
    @HtmlUnitNYI(
            CHROME =  {"developer.mozilla.org",
                       "developer.mozilla.org", "https://developer.mozilla.org/en-US/docs/Web/API/URL/host",
                       "developer.mozilla.org", "https://developer.mozilla.org/en-US/docs/Web/API/URL/host"},
            EDGE = {"developer.mozilla.org",
                    "developer.mozilla.org", "https://developer.mozilla.org/en-US/docs/Web/API/URL/host",
                    "developer.mozilla.org", "https://developer.mozilla.org/en-US/docs/Web/API/URL/host"})
    public void hostnameBlank() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://developer.mozilla.org:443/en-US/docs/Web/API/URL/host');\n"
                        + "        log(u.hostname);\n"

                        + "        u.hostname = '  ';\n"
                        + "        log(u.hostname);\n"
                        + "        log(u.toString());\n"

                        + "        u.hostname = 'html unit';\n"
                        + "        log(u.hostname);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"developer.mozilla.org",
             "html", "https://html/en-US/docs/Web/API/URL/host",
             "html", "https://html/en-US/docs/Web/API/URL/host"})
    public void hostnameInvalid() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://developer.mozilla.org:443/en-US/docs/Web/API/URL/host');\n"
                        + "        log(u.hostname);\n"

                        + "        u.hostname = 'html#unit';\n"
                        + "        log(u.hostname);\n"
                        + "        log(u.toString());\n"

                        + "        u.hostname = '#htmlunit';\n"
                        + "        log(u.hostname);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https://developer.mozilla.org/en-US/docs/Web/API/URL/host",
             "http://new.com/href", "http://new.com/hrefWithPort"})
    public void href() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://developer.mozilla.org:443/en-US/docs/Web/API/URL/host');\n"
                        + "        log(u.href);\n"

                        + "        u.href = 'http://new.com/href';\n"
                        + "        log(u.href);\n"

                        + "        u.href = 'http://new.com:80/hrefWithPort';\n"
                        + "        log(u.href);\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"flabada",
             "", "https://anonymous@developer.mozilla.org/",
             "pass", "https://anonymous:pass@developer.mozilla.org/",
             "17", "https://anonymous:17@developer.mozilla.org/",
             "undefined", "https://anonymous:undefined@developer.mozilla.org/",
             "null", "https://anonymous:null@developer.mozilla.org/"})
    public void password() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://anonymous:flabada@developer.mozilla.org');\n"
                        + "        log(u.password);\n"

                        + "        u.password = '';\n"
                        + "        log(u.password);\n"
                        + "        log(u.toString());\n"

                        + "        u.password = 'pass';\n"
                        + "        log(u.password);\n"
                        + "        log(u.toString());\n"

                        + "        u.password = 17;\n"
                        + "        log(u.password);\n"
                        + "        log(u.toString());\n"

                        + "        u.password = undefined;\n"
                        + "        log(u.password);\n"
                        + "        log(u.toString());\n"

                        + "        u.password = null;\n"
                        + "        log(u.password);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"80", "123", "", "https://mydomain.com/svn/Repos/",
             "", "http://mydomain.com/svn/Repos/"})
    public void port() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://mydomain.com:80/svn/Repos/');\n"
                        + "        log(u.port);\n"
                        + "        u.port = '123';\n"
                        + "        log(u.port);\n"
                        + "        u.port = '443';\n"
                        + "        log(u.port);\n"
                        + "        log(u.toString());\n"
                        + "        u = new URL('http://mydomain.com:123/svn/Repos/');\n"
                        + "        u.port = '80';\n"
                        + "        log(u.port);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https:",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "ex-unknown", "ReferenceError"})
    public void protocol() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://mydomain.com:80/svn/Repos/');\n"
                        + "        log(u.protocol);\n"

                        + "        u.protocol = 'http';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = '';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'axdeg';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'hTTp';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = ' http ';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'axdeg ';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = ' axdeg ';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        try {\n"
                        + "          u.protocol = null;\n"
                        + "          log(u.protocol);\n"
                        + "          log(u.toString());\n"
                        + "        } catch(e) { log('ex-null'); logEx(e); }\n"

                        + "        try {\n"
                        + "          u.protocol = unknown;\n"
                        + "          log(u.protocol);\n"
                        + "          log(u.toString());\n"
                        + "        } catch(e) { log('ex-unknown'); logEx(e); }\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https:",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "ex-unknown", "ReferenceError"})
    public void protocol2() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://mydomain.com:80/svn/Repos/');\n"
                        + "        log(u.protocol);\n"

                        + "        u.protocol = 'http:';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = '';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'axdeg:';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'hTTp:';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'axdeg: ';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = ' axdeg: ';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        try {\n"
                        + "          u.protocol = null;\n"
                        + "          log(u.protocol);\n"
                        + "          log(u.toString());\n"
                        + "        } catch(e) { log('ex-null'); logEx(e); }\n"

                        + "        try {\n"
                        + "          u.protocol = unknown;\n"
                        + "          log(u.protocol);\n"
                        + "          log(u.toString());\n"
                        + "        } catch(e) { log('ex-unknown'); logEx(e); }\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https:",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "http:", "http://mydomain.com/svn/Repos/",
             "ex-unknown", "ReferenceError"})
    public void protocol3() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://mydomain.com:80/svn/Repos/');\n"
                        + "        log(u.protocol);\n"

                        + "        u.protocol = 'http://www.htmlunit.org';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = '';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'axdeg://www.htmlunit.org';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'hTTp://www.htmlunit.org';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'axdeg://www.htmlunit.org ';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = ' axdeg://www.htmlunit.org ';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        try {\n"
                        + "          u.protocol = null;\n"
                        + "          log(u.protocol);\n"
                        + "          log(u.toString());\n"
                        + "        } catch(e) { log('ex-null'); logEx(e); }\n"

                        + "        try {\n"
                        + "          u.protocol = unknown;\n"
                        + "          log(u.protocol);\n"
                        + "          log(u.toString());\n"
                        + "        } catch(e) { log('ex-unknown'); logEx(e); }\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"https:",
                       "http:", "http://mydomain.com/svn/Repos/",
                       "https:", "https://mydomain.com/svn/Repos/",
                       "ftp:", "ftp://mydomain.com/svn/Repos/",
                       "ftp:", "ftp://mydomain.com/svn/Repos/",
                       "ws:", "ws://mydomain.com/svn/Repos/",
                       "wss:", "wss://mydomain.com/svn/Repos/",
                       "file:", "file://mydomain.com/svn/Repos/"},
            FF = {"https:",
                  "http:", "http://mydomain.com/svn/Repos/",
                  "https:", "https://mydomain.com/svn/Repos/",
                  "ftp:", "ftp://mydomain.com/svn/Repos/",
                  "ftp:", "ftp://mydomain.com/svn/Repos/",
                  "ws:", "ws://mydomain.com/svn/Repos/",
                  "wss:", "wss://mydomain.com/svn/Repos/",
                  "file:", "file:///svn/Repos/"},
            FF_ESR = {"https:",
                      "http:", "http://mydomain.com/svn/Repos/",
                      "https:", "https://mydomain.com/svn/Repos/",
                      "ftp:", "ftp://mydomain.com/svn/Repos/",
                      "ftp:", "ftp://mydomain.com/svn/Repos/",
                      "ws:", "ws://mydomain.com/svn/Repos/",
                      "wss:", "wss://mydomain.com/svn/Repos/",
                      "file:", "file:///svn/Repos/"})
    public void specialScheme() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://mydomain.com:80/svn/Repos/');\n"
                        + "        log(u.protocol);\n"

                        + "        u.protocol = 'http';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'https';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'ftp';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'ftps';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'ws';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'wss';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"

                        + "        u.protocol = 'file';\n"
                        + "        log(u.protocol);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"?q=123",
             "?a=b&c=d", "https://developer.mozilla.org/search?a=b&c=d",
             "?a=7", "https://developer.mozilla.org/search?a=7",
             "?17", "https://developer.mozilla.org/search?17",
             "", "https://developer.mozilla.org/search",
             "?Html%20Unit", "https://developer.mozilla.org/search?Html%20Unit",
             "?Html?Unit", "https://developer.mozilla.org/search?Html?Unit",
             "?Html/Unit", "https://developer.mozilla.org/search?Html/Unit",
             "?undefined", "https://developer.mozilla.org/search?undefined",
             "?null", "https://developer.mozilla.org/search?null"})
    public void search() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://developer.mozilla.org/search?q=123');\n"
                        + "        log(u.search);\n"

                        + "        u.search = 'a=b&c=d';\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"

                        + "        u.search = '?a=7';\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"

                        + "        u.search = 17;\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"

                        + "        u.search = '';\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"

                        + "        u.search = 'Html Unit';\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"

                        + "        u.search = 'Html?Unit';\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"

                        + "        u.search = 'Html/Unit';\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"

                        + "        u = new URL('https://developer.mozilla.org/search?q=123');\n"
                        + "        u.search = undefined;\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"

                        + "        u.search = null;\n"
                        + "        log(u.search);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https://developer.mozilla.org/search?q%20a=1%202%203", "?q%20a=1%202%203"})
    @HtmlUnitNYI(CHROME = {"https://developer.mozilla.org/search?q a=1 2 3", "?q a=1 2 3"},
                 EDGE = {"https://developer.mozilla.org/search?q a=1 2 3", "?q a=1 2 3"},
                 FF = {"https://developer.mozilla.org/search?q a=1 2 3", "?q a=1 2 3"},
                 FF_ESR = {"https://developer.mozilla.org/search?q a=1 2 3", "?q a=1 2 3"})
    public void searchEncoding() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://developer.mozilla.org/search?q a=1 2 3');\n"
                        + "        log(u);\n"
                        + "        log(u.search);\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"anonymous",
             "user", "https://user:flabada@developer.mozilla.org/",
             "", "https://:flabada@developer.mozilla.org/",
             "anonymous", "anonymous", "", "",
             "user", "https://user:pass@developer.mozilla.org/",
             "17", "https://17:pass@developer.mozilla.org/",
             "undefined", "https://undefined:pass@developer.mozilla.org/",
             "null", "https://null:pass@developer.mozilla.org/"})
    public void username() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "<head>\n"
                        + "  <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "    function test() {\n"
                        + "      if (typeof window.URL === 'function') {\n"
                        + "        var u = new URL('https://anonymous:flabada@developer.mozilla.org');\n"
                        + "        log(u.username);\n"

                        + "        u.username = 'user';\n"
                        + "        log(u.username);\n"
                        + "        log(u.toString());\n"

                        + "        u.username = '';\n"
                        + "        log(u.username);\n"
                        + "        log(u.toString());\n"

                        + "        u = new URL('https://anonymous@developer.mozilla.org');\n"
                        + "        log(u.username);\n"

                        + "        u = new URL('https://anonymous:@developer.mozilla.org');\n"
                        + "        log(u.username);\n"

                        + "        u = new URL('https://developer.mozilla.org:443');\n"
                        + "        log(u.username);\n"

                        + "        u = new URL('https://:pass@developer.mozilla.org:443');\n"
                        + "        log(u.username);\n"

                        + "        u.username = 'user';\n"
                        + "        log(u.username);\n"
                        + "        log(u.toString());\n"

                        + "        u.username = 17;\n"
                        + "        log(u.username);\n"
                        + "        log(u.toString());\n"

                        + "        u.username = undefined;\n"
                        + "        log(u.username);\n"
                        + "        log(u.toString());\n"

                        + "        u.username = null;\n"
                        + "        log(u.username);\n"
                        + "        log(u.toString());\n"
                        + "      }\n"
                        + "    }\n"
                        + "  </script>\n"
                        + "</head>\n"
                        + "<body onload='test()'>\n"
                        + "</body>\n"
                        + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function URL() { [native code] }",
             "function URL() { [native code] }",
             "function URL() { [native code] }",
             "https://developer.mozilla.org/",
             "https://developer.mozilla.org/",
             "https://developer.mozilla.org/"})
    public void testToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  if (typeof window.URL === 'function') {\n"
            + "    log(URL);\n"
            + "    log('' + URL);\n"
            + "    log(URL.toString());\n"

            + "    var u = new URL('/', 'https://developer.mozilla.org');\n"
            + "    log(u);\n"
            + "    log('' + u);\n"
            + "    log(u.toString());\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("https://developer.mozilla.org/")
    public void toJSON() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  if (typeof window.URL === 'function') {\n"
                + "    var u = new URL('/', 'https://developer.mozilla.org');\n"
                + "    log(u.toJSON());\n"
                + "  }\n"
                + "</script>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https://htmlunit.org/", "https://htmlunit.org/", "true"})
    public void webkitURL() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  if (typeof window.URL === 'function') {\n"
            + "    var url = new URL('https://htmlunit.org');\n"
            + "    var wkUrl = new webkitURL('https://htmlunit.org');\n"
            + "    log(url);\n"
            + "    log(wkUrl);\n"
            + "    log(Object.getPrototypeOf(url) == Object.getPrototypeOf(wkUrl));\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Sets the protocol to 'file' for an url with a port.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://localhost:8080/a")
    public void protocolFileWithPort() throws Exception {
        setProtocol("http://localhost:8080/a", "file");
    }

    /**
     * Sets the protocol to 'file' for an url with credentials.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://user:pwd@localhost/a")
    public void protocolFileWithCredentials() throws Exception {
        setProtocol("http://user:pwd@localhost/a", "file");
    }

    /**
     * Sets the protocol to 'file' for an url without port and credentials.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "file://localhost/a",
            FF = "file:///a",
            FF_ESR = "file:///a")
    public void protocolFile() throws Exception {
        setProtocol("http://localhost/a", "file");
    }

    /**
     * Sets the protocol from 'file' for an url with an empty host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("file:///C:/a")
    public void protocolFromFileEmptyHost() throws Exception {
        setProtocol("file:///C:/a", "http");
    }

    /**
     * Sets the protocol from 'file' for an url with a host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "http://localhost/a",
            FF = "file:///a",
            FF_ESR = "file:///a")
    public void protocolFromFileWithHost() throws Exception {
        setProtocol("file://localhost/a", "http");
    }

    /**
     * Sets the protocol from a special scheme to a not special one.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://localhost/a")
    public void protocolNotSpecial() throws Exception {
        setProtocol("http://localhost/a", "foo");
    }

    /**
     * Sets the protocol to an invalid scheme.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://localhost/a")
    public void protocolInvalid() throws Exception {
        setProtocol("http://localhost/a", "1x");
    }

    /**
     * Sets the protocol to a scheme with the port as default port.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("https://localhost/a")
    public void protocolDefaultPort() throws Exception {
        setProtocol("http://localhost:443/a", "https");
    }

    private void setProtocol(final String url, final String protocol) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var u = new URL('" + url + "');\n"
            + "    u.protocol = '" + protocol + "';\n"
            + "    log(u.href);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void portInvalid() throws Exception {
        setPort("http://example.com:8080/p?q#h", "abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "http://example.com/p?q#h"})
    public void portEmpty() throws Exception {
        setPort("http://example.com:8080/p?q#h", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "http://example.com:0/p?q#h"})
    public void portZero() throws Exception {
        setPort("http://example.com:8080/p?q#h", "0");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portLeadingDigits() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"90", "http://example.com:90/p?q#h"})
    public void portLeadingZeros() throws Exception {
        setPort("http://example.com:8080/p?q#h", "00090");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "http://example.com/p?q#h"})
    public void portLeadingDigitsDefault() throws Exception {
        setPort("http://example.com:8080/p?q#h", "80abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void portNegative() throws Exception {
        setPort("http://example.com:8080/p?q#h", "-1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void portLeadingSpace() throws Exception {
        setPort("http://example.com:8080/p?q#h", " 81");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"81", "http://example.com:81/p?q#h"})
    public void portTabAndNewline() throws Exception {
        setPort("http://example.com:8080/p?q#h", "\\t8\\n1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"65535", "http://example.com:65535/p?q#h"})
    public void portMax() throws Exception {
        setPort("http://example.com:8080/p?q#h", "65535");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void portOverflow() throws Exception {
        setPort("http://example.com:8080/p?q#h", "65536");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void portOverflowInt() throws Exception {
        setPort("http://example.com:8080/p?q#h", "99999999999");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "mailto:a@b.c"})
    public void portNoHost() throws Exception {
        setPort("mailto:a@b.c", "81");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "file:///tmp/a"})
    public void portFile() throws Exception {
        setPort("file:///tmp/a", "81");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.org:8080/p?q#h")
    public void hostInvalidPort() throws Exception {
        setHost("http://example.com:8080/p?q#h", "example.org:abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.org:8080/p?q#h")
    public void hostEmptyPort() throws Exception {
        setHost("http://example.com:8080/p?q#h", "example.org:");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.org:8080/p?q#h")
    public void hostWithoutPort() throws Exception {
        setHost("http://example.com:8080/p?q#h", "example.org");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.org:8080/p?q#h")
    public void hostOverflowPort() throws Exception {
        setHost("http://example.com:8080/p?q#h", "example.org:65536");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.org:81/p?q#h")
    public void hostLeadingDigitsPort() throws Exception {
        setHost("http://example.com:8080/p?q#h", "example.org:81abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.org/p?q#h")
    public void hostDefaultPort() throws Exception {
        setHost("http://example.com:8080/p?q#h", "example.org:80");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.org:81/p?q#h")
    public void hostPath() throws Exception {
        setHost("http://example.com:8080/p?q#h", "example.org:81/x");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.org:8080/p?q#h")
    public void hostPathBeforePort() throws Exception {
        setHost("http://example.com:8080/p?q#h", "example.org/x:81");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.com:8080/p?q#h")
    public void hostEmpty() throws Exception {
        setHost("http://example.com:8080/p?q#h", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.com:8080/p?q#h")
    public void hostOnlyPort() throws Exception {
        setHost("http://example.com:8080/p?q#h", ":81");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://[::1]:81/p?q#h")
    public void hostIPv6() throws Exception {
        setHost("http://example.com:8080/p?q#h", "[::1]:81");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://example.com:8080/p?q#h")
    public void hostUserInfo() throws Exception {
        setHost("http://example.com:8080/p?q#h", "user@example.org:81");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("mailto:a@b.c")
    public void hostNoHost() throws Exception {
        setHost("mailto:a@b.c", "example.org:81");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("example.com:0")
    public void hostPortZero() throws Exception {
        getHost("http://example.com:0/");
    }

    private void setPort(final String url, final String port) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var u = new URL('" + url + "');\n"
            + "    u.port = '" + port + "';\n"
            + "    log(u.port);\n"
            + "    log(u.href);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    private void setHost(final String url, final String host) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var u = new URL('" + url + "');\n"
            + "    u.host = '" + host + "';\n"
            + "    log(u.href);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    private void getHost(final String url) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var u = new URL('" + url + "');\n"
            + "    log(u.host);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></head><body></body></html>";

        loadPageVerifyTitle2(html);
    }
}
