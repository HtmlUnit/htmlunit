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
    @Alerts(DEFAULT = {"8081", "http://example.com:8081/p?q#h"},
            FF = {"8080", "http://example.com:8080/p?q#h"},
            FF_ESR = {"8080", "http://example.com:8080/p?q#h"})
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
    @Alerts(DEFAULT = {"", "http://example.com/p?q#h"},
            FF = {"8080", "http://example.com:8080/p?q#h"},
            FF_ESR = {"8080", "http://example.com:8080/p?q#h"})
    public void portLeadingDigitsDefault() throws Exception {
        setPort("http://example.com:8080/p?q#h", "80abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portPath() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081/x");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portQuery() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081?x");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portHash() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081#x");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portBackslash() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081\\\\x");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portTrailingSpace() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081 ");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"8081", "http://example.com:8081/p?q#h"},
            FF = {"8080", "http://example.com:8080/p?q#h"},
            FF_ESR = {"8080", "http://example.com:8080/p?q#h"})
    public void portLeadingDigitsUpperCase() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081F");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portLeadingDigitsOtherLetter() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081gab");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portSpaceAndLetter() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081 a");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portDecimalPoint() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081.5");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void portMinus() throws Exception {
        setPort("http://example.com:8080/p?q#h", "8081-2");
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
    @Alerts(DEFAULT = "http://example.org:81/p?q#h",
            FF = "http://example.org:8080/p?q#h",
            FF_ESR = "http://example.org:8080/p?q#h")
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

    /**
     * The host is lower case and ASCII only.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://USER:Pw@example.org/A",
             "http://example.org/",
             "http://xn--mnchen-3ya.de/",
             "http://a_b.c/",
             "http://a.b./",
             "http://a..b/",
             "http://a.b/",
             "ws://a.b/"})
    public void ctorHost() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"HTTP://USER:Pw@EXAMPLE.org:80/A\",\n"
            + "    \"http://ex%41mple.org/\",\n"
            + "    \"http://m\\u00fcnchen.de/\",\n"
            + "    \"http://a_b.c/\",\n"
            + "    \"http://a.b./\",\n"
            + "    \"http://a..b/\",\n"
            + "    \"http://a\\u3002b/\",\n"
            + "    \"ws://A.b/\"\n"
            + "  ].forEach(function(url) {\n"
            + "    try { log(new URL(url).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Numbers are converted to an IPv4 address.
     * Firefox does not support 0x without a digit; this is different from the URL Standard.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http://1.2.0.3/", "http://127.0.0.1/", "http://0.0.1.0/", "http://1.2.3.4/", "http://255.255.255.255/",
                       "http://0.0.0.0/", "http://a.0x1g/", "http://1../", "http://127.0.0.1/"},
            FF = {"http://1.2.0.3/", "http://127.0.0.1/", "http://0.0.1.0/", "http://1.2.3.4/", "http://255.255.255.255/",
                  "TypeError", "http://a.0x1g/", "http://1../", "http://127.0.0.1/"},
            FF_ESR = {"http://1.2.0.3/", "http://127.0.0.1/", "http://0.0.1.0/", "http://1.2.3.4/", "http://255.255.255.255/",
                      "TypeError", "http://a.0x1g/", "http://1../", "http://127.0.0.1/"})
    @HtmlUnitNYI(FF = {"http://1.2.0.3/", "http://127.0.0.1/", "http://0.0.1.0/", "http://1.2.3.4/",
                       "http://255.255.255.255/", "http://0.0.0.0/", "http://a.0x1g/", "http://1../",
                       "http://127.0.0.1/"},
            FF_ESR = {"http://1.2.0.3/", "http://127.0.0.1/", "http://0.0.1.0/", "http://1.2.3.4/",
                      "http://255.255.255.255/", "http://0.0.0.0/", "http://a.0x1g/", "http://1../",
                      "http://127.0.0.1/"})
    public void ctorHostIPv4() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"http://1.2.3/\",\n"
            + "    \"http://0x7f.1/\",\n"
            + "    \"http://256/\",\n"
            + "    \"http://1.2.3.4./\",\n"
            + "    \"http://4294967295/\",\n"
            + "    \"http://0x/\",\n"
            + "    \"http://a.0x1g/\",\n"
            + "    \"http://1../\",\n"
            + "    \"http://\\uff11\\uff12\\uff17.0.0.1/\"\n"
            + "  ].forEach(function(url) {\n"
            + "    try { log(new URL(url).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The last part of the host is a number but this is not a valid IPv4 address.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void ctorHostIPv4Invalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"http://1.2.3.256/\",\n"
            + "    \"http://1.2.3.4.5/\",\n"
            + "    \"http://4294967296/\",\n"
            + "    \"http://08/\",\n"
            + "    \"http://1.2.3.09/\",\n"
            + "    \"http://a.1/\"\n"
            + "  ].forEach(function(url) {\n"
            + "    try { log(new URL(url).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The host contains a forbidden character.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError",
             "TypeError",
             "TypeError",
             "TypeError",
             "TypeError",
             "TypeError",
             "TypeError",
             "TypeError",
             "TypeError",
             "TypeError"})
    public void ctorHostInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"http://\",\n"
            + "    \"http://%/\",\n"
            + "    \"http://a<b/\",\n"
            + "    \"http://a^b/\",\n"
            + "    \"http://a|b/\",\n"
            + "    \"http://a%zz/\",\n"
            + "    \"http://a%00b/\",\n"
            + "    \"http://a\\u007fb/\",\n"
            + "    \"http://a%2Fb/\",\n"
            + "    \"http://[1::x]/\"\n"
            + "  ].forEach(function(url) {\n"
            + "    try { log(new URL(url).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * User name and password are percent-encoded; empty ones are removed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://a%20b:p%20q@x.y/",
             "http://%C3%BC:%C3%9F@x.y/",
             "http://a%40b@c.d/",
             "http://a.b/",
             "http://a.b/",
             "http://u@a.b/",
             "http://:p@a.b/"})
    public void ctorUserInfo() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"http://a b:p q@x.y/\",\n"
            + "    \"http://\\u00fc:\\u00df@x.y/\",\n"
            + "    \"http://a@b@c.d/\",\n"
            + "    \"http://@a.b/\",\n"
            + "    \"http://:@a.b/\",\n"
            + "    \"http://u:@a.b/\",\n"
            + "    \"http://:p@a.b/\"\n"
            + "  ].forEach(function(url) {\n"
            + "    try { log(new URL(url).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://a.b/x",
             "http://a.b:0/x",
             "http://a.b/",
             "https://a.b/",
             "https://a.b:80/",
             "ftp://a.b/x%20y",
             "wss://a.b/x%20y",
             "TypeError",
             "TypeError"})
    public void ctorPort() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"http://a.b:/x\",\n"
            + "    \"http://a.b:0/x\",\n"
            + "    \"http://a.b:080/\",\n"
            + "    \"https://a.b:443/\",\n"
            + "    \"https://a.b:80/\",\n"
            + "    \"ftp://A.b:21/x y\",\n"
            + "    \"wss://A.b:443/x y\",\n"
            + "    \"http://a.b:65536/\",\n"
            + "    \"http://a.b:8x/\"\n"
            + "  ].forEach(function(url) {\n"
            + "    try { log(new URL(url).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The path is percent-encoded and the dot segments are resolved.
     * Chrome and Edge on Windows handle the first part of the path of a file url as host (UNC path); this is
     * different from the URL Standard and from Chrome on Linux.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http://a.b/a%20b/%C3%BC?%C3%A4%20b#%C3%BC%20c", "http://a.b/y/z", "http://a.b/y",
                       "http://a.b/", "http://a.b/x/", "http://a.b/", "http://a.b/x/y", "http://a.b/p%q",
                       "http://a.b/a+b,c!$&()*~", "http://a.b/?x","http://a.b/#x", "file://x/y"},
            FF = {"http://a.b/a%20b/%C3%BC?%C3%A4%20b#%C3%BC%20c", "http://a.b/y/z", "http://a.b/y",
                  "http://a.b/", "http://a.b/x/", "http://a.b/", "http://a.b/x/y", "http://a.b/p%q",
                  "http://a.b/a+b,c!$&()*~", "http://a.b/?x","http://a.b/#x", "file:///y"},
            FF_ESR = {"http://a.b/a%20b/%C3%BC?%C3%A4%20b#%C3%BC%20c", "http://a.b/y/z", "http://a.b/y",
                      "http://a.b/", "http://a.b/x/", "http://a.b/", "http://a.b/x/y", "http://a.b/p%q",
                      "http://a.b/a+b,c!$&()*~", "http://a.b/?x","http://a.b/#x", "file:///y"})
    @HtmlUnitNYI(CHROME = {"http://a.b/a%20b/%C3%BC?%C3%A4%20b#%C3%BC%20c", "http://a.b/y/z", "http://a.b/y",
                           "http://a.b/", "http://a.b/x/", "http://a.b/", "http://a.b/x/y", "http://a.b/p%q",
                           "http://a.b/a+b,c!$&()*~", "http://a.b/?x", "http://a.b/#x", "file:///y"},
            EDGE = {"http://a.b/a%20b/%C3%BC?%C3%A4%20b#%C3%BC%20c", "http://a.b/y/z", "http://a.b/y",
                    "http://a.b/", "http://a.b/x/", "http://a.b/", "http://a.b/x/y", "http://a.b/p%q",
                    "http://a.b/a+b,c!$&()*~", "http://a.b/?x", "http://a.b/#x", "file:///y"})
    public void ctorPath() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"http://a.b/a b/\\u00fc?\\u00e4 b#\\u00fc c\",\n"
            + "    \"http://a.b/x/../y/./z\",\n"
            + "    \"http://a.b/%7Ex/%2e%2E/y\",\n"
            + "    \"http://a.b/..\",\n"
            + "    \"http://a.b/x/.\",\n"
            + "    \"http://a.b/x/..\",\n"
            + "    \"http://a.b/x//../y\",\n"
            + "    \"http://a.b/p%q\",\n"
            + "    \"http://a.b/a+b,c!$&()*~\",\n"
            + "    \"http://a.b?x\",\n"
            + "    \"http://a.b#x\",\n"
            + "    \"file:/x/../y\"\n"
            + "  ].forEach(function(url) {\n"
            + "    try { log(new URL(url).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://a.b/x", "http://a/b", "http://a.b/c/d", "http://a.b/ab"})
    public void ctorSlashes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"http:a.b/x\",\n"
            + "    \"http:///a/b\",\n"
            + "    \"http:\\\\\\\\a.b\\\\c\\\\d\",\n"
            + "    \"http://a.b/\\ta\\nb\"\n"
            + "  ].forEach(function(url) {\n"
            + "    try { log(new URL(url).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The url is resolved with the base url.
     * Chrome and Edge on Windows handle a scheme with only one letter as drive; this is different from the
     * URL Standard and from Chrome on Linux.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"TypeError", "TypeError", "TypeError", "mailto:y#x", "http://a.b/p/q?x", "http://a.b/p?q",
                       "http://u:p@a.b/x", "https://c.d/e", "http://a.b/p/x", "http://x/", "file:///C:/d", "http://a.b/x/y"},
            FF = {"TypeError", "TypeError", "TypeError", "mailto:y#x", "http://a.b/p/q?x", "http://a.b/p?q",
                  "http://u:p@a.b/x", "https://c.d/e", "http://a.b/p/x", "http://x/", "c:d", "http://a.b/x/y"},
            FF_ESR = {"TypeError", "TypeError", "TypeError", "mailto:y#x", "http://a.b/p/q?x", "http://a.b/p?q",
                      "http://u:p@a.b/x", "https://c.d/e", "http://a.b/p/x", "http://x/", "c:d", "http://a.b/x/y"})
    @HtmlUnitNYI(CHROME = {"TypeError", "TypeError", "TypeError", "mailto:y#x", "http://a.b/p/q?x",
                           "http://a.b/p?q", "http://u:p@a.b/x", "https://c.d/e", "http://a.b/p/x", "http://x/",
                           "c:d", "http://a.b/x/y"},
            EDGE = {"TypeError", "TypeError", "TypeError", "mailto:y#x", "http://a.b/p/q?x", "http://a.b/p?q",
                    "http://u:p@a.b/x", "https://c.d/e", "http://a.b/p/x", "http://x/", "c:d", "http://a.b/x/y"})
    public void ctorBase() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    [\"http://a.b\", \"\"],\n"
            + "    [\"http://a.b\", \"x\"],\n"
            + "    [\"/x\", \"mailto:y\"],\n"
            + "    [\"#x\", \"mailto:y\"],\n"
            + "    [\"?x\", \"http://A.b/p/q?z#h\"],\n"
            + "    [\"\", \"http://a.b/p?q#h\"],\n"
            + "    [\"../x\", \"http://u:p@A.b:80/p/q\"],\n"
            + "    [\"//C.d/e\", \"https://a.b/\"],\n"
            + "    [\"http:x\", \"http://a.b/p/q\"],\n"
            + "    [\"http:x\", \"https://a.b/p/q\"],\n"
            + "    [\"c:d\", \"http://a.b\"],\n"
            + "    [\"\\\\x\\\\y\", \"http://a.b/z\"]\n"
            + "  ].forEach(function(args) {\n"
            + "    try { log(new URL(args[0], args[1]).href); } catch(e) { logEx(e); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://a@x.y/p",
             "http://a%20b@x.y/p",
             "http://a%3Ab@x.y/p",
             "http://a%40b@x.y/p",
             "http://a%2Fb@x.y/p",
             "http://a%20b@x.y/p",
             "http://a%b@x.y/p",
             "http://%C3%BC@x.y/p",
             "http://x.y/p",
             "http://a%09b@x.y/p"})
    public void usernameEncoding() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a\",\n"
            + "    \"a b\",\n"
            + "    \"a:b\",\n"
            + "    \"a@b\",\n"
            + "    \"a/b\",\n"
            + "    \"a%20b\",\n"
            + "    \"a%b\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"\",\n"
            + "    \"a\\tb\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var url = new URL('http://x.y/p');\n"
            + "    url.username = value;\n"
            + "    log(url.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://:a@x.y/p",
             "http://:a%20b@x.y/p",
             "http://:a%3Ab@x.y/p",
             "http://:a%40b@x.y/p",
             "http://:a%2Fb@x.y/p",
             "http://:a%20b@x.y/p",
             "http://:a%b@x.y/p",
             "http://:%C3%BC@x.y/p",
             "http://x.y/p",
             "http://:a%09b@x.y/p"})
    public void passwordEncoding() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a\",\n"
            + "    \"a b\",\n"
            + "    \"a:b\",\n"
            + "    \"a@b\",\n"
            + "    \"a/b\",\n"
            + "    \"a%20b\",\n"
            + "    \"a%b\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"\",\n"
            + "    \"a\\tb\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var url = new URL('http://x.y/p');\n"
            + "    url.password = value;\n"
            + "    log(url.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Chrome encodes a '|' inside of the path.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http://x.y/a%7Cb[1]?c|d#e|f",
                       "/a%7Cb[1]",
                       "http://x.y/p%7Cq/aa%7Cb",
                       "http://x.y/%7C"},
            FF = {"http://x.y/a|b[1]?c|d#e|f",
                       "/a|b[1]",
                       "http://x.y/p|q/aa|b",
                       "http://x.y/|"},
            FF_ESR = {"http://x.y/a|b[1]?c|d#e|f",
                       "/a|b[1]",
                       "http://x.y/p|q/aa|b",
                       "http://x.y/|"})
    public void pipeInPath() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var url = new URL('http://x.y/a|b[1]?c|d#e|f');\n"
            + "  log(url.href);\n"
            + "  log(url.pathname);\n"
            + "  log(new URL('aa|b', 'http://x.y/p|q/').href);\n"
            + "  log(URL.parse('http://x.y/|').href);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Chrome and Edge on Windows handle a letter followed by a '|' as drive; this is different from the
     * URL Standard and not supported.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "file:///A:/b",
            FF = "http://x.y/p/a|b",
            FF_ESR = "http://x.y/p/a|b")
    @HtmlUnitNYI(CHROME = "http://x.y/p/a%7Cb",
            EDGE = "http://x.y/p/a%7Cb")
    public void ctorBaseDriveLetterPipe() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(new URL('a|b', 'http://x.y/p/').href);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Chrome encodes a '|' inside of the path.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http://x.y/a%7C%7Cb?q",
                       "http://x.y/c%7C"},
            FF = {"http://x.y/a||b?q",
                       "http://x.y/c|"},
            FF_ESR = {"http://x.y/a||b?q",
                       "http://x.y/c|"})
    public void pipeInPathSetter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var url = new URL('http://x.y/?q');\n"
            + "  url.pathname = '/a||b';\n"
            + "  log(url.href);\n"
            + "  url.href = 'http://x.y/c|';\n"
            + "  log(url.href);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Chrome encodes a '|' inside of the path of all hierarchical urls.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"foo://x.y/a%7Cb",
                       "foo:/a%7Cb"},
            FF = {"foo://x.y/a|b",
                       "foo:/a|b"},
            FF_ESR = {"foo://x.y/a|b",
                       "foo:/a|b"})
    public void pipeInPathNotSpecial() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(new URL('foo://x.y/a|b').href);\n"
            + "  log(new URL('foo:/a|b').href);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A '|' inside of an opaque path is not encoded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"data:a|b", "foo:a|b", "blob:http://x.y/a|b"})
    public void pipeInOpaquePath() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(new URL('data:a|b').href);\n"
            + "  log(new URL('foo:a|b').href);\n"
            + "  log(new URL('blob:http://x.y/a|b').href);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An already encoded '|' is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://x.y/a%7Cb%7cc")
    public void pipeInPathEncoded() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(new URL('http://x.y/a%7Cb%7cc').href);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://x.y/a?q#h",
             "http://x.y/a%20b?q#h",
             "http://x.y/a%3Fb?q#h",
             "http://x.y/a%23b?q#h",
             "http://x.y/b?q#h",
             "http://x.y/a/b/?q#h",
             "http://x.y/?q#h",
             "http://x.y/a/b?q#h",
             "http://x.y/?q#h",
             "http://x.y/%C3%BC?q#h",
             "http://x.y/c?q#h",
             "http://x.y//a//b?q#h",
             "http://x.y/a%b?q#h",
             "http://x.y/ab?q#h"})
    public void pathnameEncoding() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a\",\n"
            + "    \"/a b\",\n"
            + "    \"/a?b\",\n"
            + "    \"/a#b\",\n"
            + "    \"/a/../b\",\n"
            + "    \"/a/./b/\",\n"
            + "    \"..\",\n"
            + "    \"\\\\a\\\\b\",\n"
            + "    \"\",\n"
            + "    \"/\\u00fc\",\n"
            + "    \"/%7e/%2e%2e/c\",\n"
            + "    \"//a//b\",\n"
            + "    \"/a%b\",\n"
            + "    \"/a\\tb\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var url = new URL('http://x.y/p?q#h');\n"
            + "    url.pathname = value;\n"
            + "    log(url.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://example.org:81/p",
             "http://example.org:81/p",
             "http://xn--mnchen-3ya.de:81/p",
             "http://1.2.0.3:81/p",
             "http://127.0.0.1:81/p",
             "http://x.y:81/p",
             "http://a:81/p",
             "http://a:81/p",
             "http://a:81/p",
             "http://x.y:81/p",
             "http://x.y:81/p",
             "http://[::1]:81/p",
             "http://a_b:81/p",
             "http://x.y:81/p",
             "http://x.y:81/p",
             "http://a:81/p"})
    public void hostnameNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"ex%41mple.org\",\n"
            + "    \"m\\u00fcnchen.de\",\n"
            + "    \"1.2.3\",\n"
            + "    \"0x7f.1\",\n"
            + "    \"a:82\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"a#b\",\n"
            + "    \"a@b\",\n"
            + "    \"\",\n"
            + "    \"[::1]\",\n"
            + "    \"a_b\",\n"
            + "    \"a<b\",\n"
            + "    \"256.1.1.1\",\n"
            + "    \"a\\\\b\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var url = new URL('http://x.y:81/p');\n"
            + "    url.hostname = value;\n"
            + "    log(url.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://example.org:82/p",
             "http://example.org:81/p",
             "http://xn--mnchen-3ya.de/p",
             "http://1.2.0.3:4/p",
             "http://x.y:81/p",
             "http://x.y:81/p",
             "http://x.y:81/p"})
    public void hostNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"EXAMPLE.org:82\",\n"
            + "    \"ex%41mple.org\",\n"
            + "    \"m\\u00fcnchen.de:80\",\n"
            + "    \"1.2.3:4\",\n"
            + "    \"a<b:4\",\n"
            + "    \"256.1.1.1\",\n"
            + "    \"a%zz\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var url = new URL('http://x.y:81/p');\n"
            + "    url.host = value;\n"
            + "    log(url.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://x.y/p?{}|^`%22%3C%3E\\%20%zz%",
             "http://x.y/p?ab",
             "http://x.y/p?%C3%BC",
             "http://x.y/p?%23",
             "http://x.y/p?a?b",
             "http://x.y/p??a"})
    public void searchSpecialChars() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"{}|^`\\\"<>\\\\ %zz%\",\n"
            + "    \"a\\tb\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"#\",\n"
            + "    \"a?b\",\n"
            + "    \"??a\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var url = new URL('http://x.y/p');\n"
            + "    url.search = value;\n"
            + "    log(url.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mailto:x", "mailto:x", "file:///x", "foo://a%20b@x/y", "foo://A/y", "foo://x/a%20b"})
    public void settersNotSpecial() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test(href, prop, value) {\n"
            + "    var url = new URL(href);\n"
            + "    url[prop] = value;\n"
            + "    log(url.href);\n"
            + "  }\n"
            + "  test('mailto:x', 'username', 'a');\n"
            + "  test('mailto:x', 'pathname', 'a');\n"
            + "  test('file:///x', 'username', 'a');\n"
            + "  test('foo://x/y', 'username', 'a b');\n"
            + "  test('foo://x/y', 'hostname', 'A');\n"
            + "  test('foo://x/y', 'pathname', 'a b');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://a.b/", "TypeError", "http://a.b/"})
    public void hrefInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var url = new URL('http://x.y/');\n"
            + "  url.href = 'HTTP://A.B';\n"
            + "  log(url.href);\n"
            + "  try { url.href = 'x'; } catch(e) { logEx(e); }\n"
            + "  log(url.href);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null", "null", "null", "http://a.b", "null"})
    public void originNotSpecial() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['mailto:x', 'foo://a/b', 'about:blank', 'data:,x', 'blob:http://a.b/x', 'blob:x']"
            + ".forEach(function(url) {\n"
            + "    log(new URL(url).origin);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://a.b/?#", "", ""})
    public void emptySearchAndHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var url = new URL('http://a.b/?#');\n"
            + "  log(url.href);\n"
            + "  log(url.search);\n"
            + "  log(url.hash);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "true", "false", "true", "false", "true"})
    public void canParse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(URL.canParse('http://a.b'));\n"
            + "  log(URL.canParse('/x'));\n"
            + "  log(URL.canParse('/x', 'http://a.b'));\n"
            + "  log(URL.canParse('/x', 'y'));\n"
            + "  log(URL.canParse('mailto:x'));\n"
            + "  log(URL.canParse('/x', undefined));\n"
            + "  log(URL.canParse('', 'http://a.b'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "TypeError", "TypeError"})
    public void canParseNoArgument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(URL.canParse.length);\n"
            + "  log(URL.parse.length);\n"
            + "  try { log(URL.canParse()); } catch(e) { logEx(e); }\n"
            + "  try { log(URL.parse()); } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://a.b/x", "null", "http://a.b/x", "null", "true", "[object URL]"})
    public void parse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(URL.parse('http://A.b/x').href);\n"
            + "  log(URL.parse('/x'));\n"
            + "  log(URL.parse('/x', 'http://a.b/y').href);\n"
            + "  log(URL.parse('/x', 'y'));\n"
            + "  log(URL.parse('http://a.b') instanceof URL);\n"
            + "  log(Object.prototype.toString.call(URL.parse('mailto:x')));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The origin of a file url is opaque in Firefox.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "file://",
            FF = "null",
            FF_ESR = "null")
    public void originFile() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(new URL('file:///x/y').origin);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
