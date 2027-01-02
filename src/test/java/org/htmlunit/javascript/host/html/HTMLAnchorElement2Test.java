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
package org.htmlunit.javascript.host.html;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringWriter;
import java.net.URL;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.apache.commons.io.IOUtils;
import org.htmlunit.HttpHeader;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.BuggyWebDriver;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.UrlUtils;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import jakarta.servlet.Servlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Unit tests for {@link HTMLAnchorElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Marc Guillemot
 * @author Frank Danek
 * @author Lai Quang Duong
 */
public class HTMLAnchorElement2Test extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "", "", "§§URL§§test.css", "stylesheet", "stylesheet1"})
    public void attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <body onload='test()'>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var a = document.createElement('a');\n"
            + "        log(a.href);\n"
            + "        log(a.rel);\n"
            + "        log(a.rev);\n"
            + "        a.href = 'test.css';\n"
            + "        a.rel  = 'stylesheet';\n"
            + "        a.rev  = 'stylesheet1';\n"
            + "        log(a.href);\n"
            + "        log(a.rel);\n"
            + "        log(a.rev);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"attachEvent not available", "href"})
    public void javaScriptPreventDefaultIE() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('link');\n"
            + "    if (!a.attachEvent) { log('attachEvent not available'); return }\n"
            + "    a.attachEvent('onclick', handler);\n"
            + "  }\n"
            + "  function handler() {\n"
            + "    event.returnValue = false;\n"
            + "    log('onclick');\n"
            + "  }\n"
            + "</script>\n"
            + "<body onload='test()'>\n"
            + "  <a id='link' href='javascript: log(\"href\");'>link</a>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, getExpectedAlerts()[0]);

        driver.findElement(By.id("link")).click();
        sleepRealBrowser(400);

        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("onclick")
    public void javaScriptPreventDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('link');\n"
            + "    a.addEventListener('click', handler);\n"
            + "  }\n"
            + "  function handler(event) {\n"
            + "    event.preventDefault();\n"
            + "    log('onclick');\n"
            + "  }\n"
            + "</script>\n"
            + "<body onload='test()'>\n"
            + "<a id='link' href='javascript: log(\"href\");'>link</a>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("link")).click();

        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "§§URL§§foo.html", "javascript:void(0)", "§§URL§§#", "mailto:"})
    public void defaultConversionToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.getElementById('myAnchor'));\n"
            + "  for (var i = 0; i < document.links.length; i++)\n"
            + "  {\n"
            + "    log(document.links[i]);\n"
            + "  }\n"
            + "}</script></head>\n"
            + "<body onload='test()'>\n"
            + "<a name='start' id='myAnchor'/>\n"
            + "<a href='foo.html'>foo</a>\n"
            + "<a href='javascript:void(0)'>void</a>\n"
            + "<a href='#'>#</a>\n"
            + "<a href='mailto:'>mail</a>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Second")
    public void javaScriptAnchorClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>First</title><script>\n"
            + "function delegateClick() {\n"
            + "  try {\n"
            + "    document.getElementById(\"link1\").click();\n"
            + "  } catch(e) {}\n"
            + "}\n"
            + "</script></head><body>\n"
            + "<a id='link1' href='#' onclick='document.form1.submit()'>link 1</a>\n"
            + "<form name='form1' action='" + URL_SECOND + "' method='post'>\n"
            + "<input type=button id='button1' value='Test' onclick='delegateClick()'>\n"
            + "<input name='testText'>\n"
            + "</form>\n"
            + "</body></html>";

        final String secondHtml = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>Second</title></head>\n"
            + "</html>";

        getMockWebConnection().setResponse(URL_SECOND, secondHtml);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("button1")).click();

        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§testsite1.html", "testsite1.html", "§§URL§§testsite2.html",
             "testsite2.html", "13", "testanchor", "mailto:"})
    public void getAttribute_and_href() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function doTest(anchorElement) {\n"
            + "    log(anchorElement.href);\n"
            + "    log(anchorElement.getAttribute('href'));\n"
            + "    anchorElement.href = 'testsite2.html';\n"
            + "    log(anchorElement.href);\n"
            + "    log(anchorElement.getAttribute('href'));\n"
            + "    log(anchorElement.getAttribute('id'));\n"
            + "    log(anchorElement.getAttribute('name'));\n"
            + "    var link2 = document.getElementById('link2');\n"
            + "    log(link2.href);\n"
            + "  }\n</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <a href='testsite1.html' id='13' name='testanchor' onClick='doTest(this);return false'>bla</a>\n"
            + "  <a href='mailto:' id='link2'>mail</a>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.name("testanchor")).click();

        expandExpectedAlertsVariables(URL_FIRST);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://htmlunit.sourceforge.net/", "§§URL§§test", "§§URL§§#test",
             "§§URL§§#", "§§URL§§"})
    public void getDefaultValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('absolute'));\n"
            + "    log(document.getElementById('relative'));\n"
            + "    log(document.getElementById('hash'));\n"
            + "    log(document.getElementById('hashOnly'));\n"
            + "    log(document.getElementById('empty'));\n"
            + "  }\n</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a href='http://htmlunit.sourceforge.net/' id='absolute'>bla</a>\n"
            + "  <a href='test' id='relative'>bla</a>\n"
            + "  <a href='#test' id='hash'>bla</a>\n"
            + "  <a href='#' id='hashOnly'>bla</a>\n"
            + "  <a href='' id='empty'>bla</a>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);

        expandExpectedAlertsVariables(URL_FIRST);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://htmlunit.sourceforge.net/", "§§URL§§test", "§§URL§§#test",
             "§§URL§§#", "§§URL§§"})
    public void getDefaultValueWithHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('absolute'));\n"
            + "    log(document.getElementById('relative'));\n"
            + "    log(document.getElementById('hash'));\n"
            + "    log(document.getElementById('hashOnly'));\n"
            + "    log(document.getElementById('empty'));\n"
            + "  }\n</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a href='http://htmlunit.sourceforge.net/' id='absolute'>bla</a>\n"
            + "  <a href='test' id='relative'>bla</a>\n"
            + "  <a href='#test' id='hash'>bla</a>\n"
            + "  <a href='#' id='hashOnly'>bla</a>\n"
            + "  <a href='' id='empty'>bla</a>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(html, UrlUtils.getUrlWithNewRef(URL_FIRST, "ref"));

        expandExpectedAlertsVariables(URL_FIRST);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://htmlunit.sourceforge.net/", "§§URL§§test", "§§URL§§index.html#test",
             "§§URL§§index.html#", "§§URL§§index.html"})
    public void getDefaultValueWithHashAndFileName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "  function test() {\n"
            + LOG_TITLE_FUNCTION
            + "    log(document.getElementById('absolute'));\n"
            + "    log(document.getElementById('relative'));\n"
            + "    log(document.getElementById('hash'));\n"
            + "    log(document.getElementById('hashOnly'));\n"
            + "    log(document.getElementById('empty'));\n"
            + "  }\n</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a href='http://htmlunit.sourceforge.net/' id='absolute'>bla</a>\n"
            + "  <a href='test' id='relative'>bla</a>\n"
            + "  <a href='#test' id='hash'>bla</a>\n"
            + "  <a href='#' id='hashOnly'>bla</a>\n"
            + "  <a href='' id='empty'>bla</a>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(html, UrlUtils.getUrlWithNewPath(URL_FIRST, "/index.html"));

        expandExpectedAlertsVariables(URL_FIRST);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function onclick(event) { log(\"on click\") }§not defined")
    public void onclickToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    for (var i = 0; i < document.links.length; i++) {\n"
            + "      var onclick = document.links[i].onclick;\n"
            + "      log(onclick ? onclick.toString() : 'not defined');\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a href='foo.html' onClick='log(\"on click\")'>a1</a>\n"
            + "  <a href='foo2.html'>a2</a>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "A", "a", "A", "a8", "8Afoo", "8", "@"})
    public void readWriteAccessKey() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "  <a id='a1' href='#'></a><a id='a2' href='#' accesskey='A'></a>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"
                + "  log(a1.accessKey);\n"
                + "  log(a2.accessKey);\n"
                + "  a1.accessKey = 'a';\n"
                + "  a2.accessKey = 'A';\n"
                + "  log(a1.accessKey);\n"
                + "  log(a2.accessKey);\n"
                + "  a1.accessKey = 'a8';\n"
                + "  a2.accessKey = '8Afoo';\n"
                + "  log(a1.accessKey);\n"
                + "  log(a2.accessKey);\n"
                + "  a1.accessKey = '8';\n"
                + "  a2.accessKey = '@';\n"
                + "  log(a1.accessKey);\n"
                + "  log(a2.accessKey);\n"
                + "</script>\n"
                + "</body>\n"
                + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that anchor href attributes are trimmed of whitespace (bug 1658064),
     * just like they are in IE and Firefox.
     * Verifies that href of anchor without href is empty string.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"9", "9", "true", "false"})
    public void hrefTrimmed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('a').href.length);\n"
            + "    log(document.getElementById('b').href.length);\n"
            + "    log(document.getElementById('c').href === '');\n"
            + "    log(document.getElementById('d').href === '');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a href=' http://a/ ' id='a'>a</a> "
            + "  <a href='  http://b/    ' id='b'>b</a>\n"
            + "  <a name='myAnchor' id='c'>c</a>\n"
            + "  <a href='' id='d'>d</a>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"# inner", "main"})
    public void javascriptTargetNone() throws Exception {
        javascriptTarget("", 0, getExpectedAlerts()[0], getExpectedAlerts()[1]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"# inner", "main"})
    public void javascriptTargetEmpty() throws Exception {
        javascriptTarget("target=''", 0, getExpectedAlerts()[0], getExpectedAlerts()[1]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "inner", "# "})
    @BuggyWebDriver({"1", "Please run manually", ""})
    public void javascriptTargetWhitespace() throws Exception {
        final String[] alerts = getExpectedAlerts();
        javascriptTarget("target='  '",
                            Integer.parseInt(alerts[0]),
                            alerts[1], alerts[2]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"# inner", "main"})
    public void javascriptTargetSelf() throws Exception {
        javascriptTarget("target='_self'", 0, getExpectedAlerts()[0], getExpectedAlerts()[1]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "inner", "# "})
    @BuggyWebDriver({"1", "Please run manually", ""})
    public void javascriptTargetBlank() throws Exception {
        final String[] alerts = getExpectedAlerts();
        javascriptTarget("target='_blank'",
                            Integer.parseInt(alerts[0]),
                            alerts[1], alerts[2]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inner", "# main"})
    public void javascriptTargetTop() throws Exception {
        javascriptTarget("target='_top'", 0, getExpectedAlerts()[0], getExpectedAlerts()[1]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inner", "# main"})
    public void javascriptTargetParent() throws Exception {
        javascriptTarget("target='_parent'", 0, getExpectedAlerts()[0], getExpectedAlerts()[1]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "inner", "# "})
    @BuggyWebDriver({"1", "Please run manually", ""})
    public void javascriptTargetUnknown() throws Exception {
        final String[] alerts = getExpectedAlerts();
        javascriptTarget("target='unknown'",
                            Integer.parseInt(alerts[0]),
                            alerts[1], alerts[2]);
    }

    private void javascriptTarget(final String target, final int newWindows,
                    final String frameAlerts, final String windowAlerts) throws Exception {
        assertTrue(newWindows < 2);

        // real browsers (selenium) are getting confused by this scenario
        // and as result the stuck in the code that tries to get the body
        if (newWindows > 0 && useRealBrowser()) {
            assertEquals(frameAlerts, "Please run manually");
            return;
        }

        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>main</title></head>\n"
            + "<body title='main'>\n"
            + "  <iframe id='testFrame' src='" + URL_SECOND + "'></iframe>\n"
            + "</body></html>";

        final String secondHtml = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>inner</title></head>\n"
            + "<body title='inner'>\n"
            + "  <a id='tester' " + target
                + " href='javascript: try { document.body.setAttribute(\"title\", \"# \" + document.title); } "
                + "catch(e) { alert(e); }'>no href</a>\n"
            + "</body>\n"
            + "</html>";

        getMockWebConnection().setResponse(URL_SECOND, secondHtml);

        final WebDriver driver = loadPage2(html);

        final String firstWindow = driver.getWindowHandle();

        driver.switchTo().frame("testFrame");
        assertEquals(1, driver.getWindowHandles().size());
        driver.findElement(By.id("tester")).click();

        String titleVal = driver.findElement(By.tagName("body")).getAttribute("title");
        assertEquals(frameAlerts, titleVal);

        // we have to switch back to the outer content
        // otherwise selenium gets confused
        driver.switchTo().defaultContent();

        final Set<String> windows = driver.getWindowHandles();
        assertEquals(1 + newWindows, windows.size());

        if (newWindows > 0) {
            windows.remove(firstWindow);
            driver.switchTo().window(windows.iterator().next());
        }

        titleVal = driver.findElement(By.tagName("body")).getAttribute("title");
        assertEquals(windowAlerts, titleVal);
    }

    /**
     * Regression test for
     * <a href="https://sourceforge.net/tracker/?func=detail&atid=448266&aid=1689798&group_id=47038">448</a>.
     * In href, "this" should be the window and not the link.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void thisInJavascriptHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <a href='javascript:log(this === window)'>link 1</a>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.tagName("a")).click();

        assertEquals(1, getMockWebConnection().getRequestCount());
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§second/", "object", "function HTMLAnchorElement() { [native code] }"})
    public void typeof() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      log(document.links[0]);\n"
            + "      log(typeof document.links[0]);\n"
            + "      log(HTMLAnchorElement);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a id='link' href='" + URL_SECOND + "'>link</a>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "", "text/html", "TExT/hTMl", " text/html ", "application/pdf", "unknown"})
    public void getType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    alertType('idWithout');\n"
            + "    alertType('idEmpty');\n"
            + "    alertType('idText');\n"
            + "    alertType('idCase');\n"
            + "    alertType('idWhitespace');\n"
            + "    alertType('idPdf');\n"
            + "    alertType('idUnknown');\n"
            + "  }\n"
            + "  function alertType(id) {\n"
            + "    var anchor = document.getElementById(id);\n"
            + "    log(anchor.type);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a id='idWithout' href='" + URL_SECOND + "'>link</a>\n"
            + "  <a id='idEmpty' href='" + URL_SECOND + "' type=''>link</a>\n"
            + "  <a id='idText' href='" + URL_SECOND + "' type='text/html'>link</a>\n"
            + "  <a id='idCase' href='" + URL_SECOND + "' type='TExT/hTMl'>link</a>\n"
            + "  <a id='idWhitespace' href='" + URL_SECOND + "' type=' text/html '>link</a>\n"
            + "  <a id='idPdf' href='" + URL_SECOND + "' type='application/pdf'>link</a>\n"
            + "  <a id='idUnknown' href='" + URL_SECOND + "' type='unknown'>link</a>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/html", "", " TExT/hTMl  ", "unknown", "application/pdf"})
    public void setType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    var anchor = document.getElementById('id');\n"
            + "    log(anchor.type);\n"

            + "    anchor.type = '';\n"
            + "    log(anchor.type);\n"

            + "    anchor.type = ' TExT/hTMl  ';\n"
            + "    log(anchor.type);\n"

            + "    anchor.type = 'unknown';\n"
            + "    log(anchor.type);\n"

            + "    anchor.type = 'application/pdf';\n"
            + "    log(anchor.type);\n"

            + "  }\n"
            + "  function alertType(id) {\n"
            + "    var anchor = document.getElementById(id);\n"
            + "    log(anchor.type);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a id='id' href='" + URL_SECOND + "' type='text/html'>link</a>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = {":||||||", ":||||||", "mailto:||||||foo@foo.com", "tel:||||||123456",
                      "foo:||||||blabla", "file:||||||/P://", "file:||||||/P:/", "file:||||||/P:/TeMp"},
            EDGE = {":||||||", ":||||||", "mailto:||||||foo@foo.com", "tel:||||||123456",
                    "foo:||||||blabla", "file:||||||/P://", "file:||||||/P:/", "file:||||||/P:/TeMp"},
            FF = {":||||||", ":||||||", "mailto:||||||foo@foo.com", "tel:||||||123456",
                  "foo:||||||blabla", "p:||||||", "p:||||||/", "p:||||||/TeMp"},
            FF_ESR = {":||||||", ":||||||", "mailto:||||||foo@foo.com", "tel:||||||123456",
                      "foo:||||||blabla", "p:||||||", "p:||||||/", "p:||||||/TeMp"})
    public void propertiesNonStandardHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <a href='http://'>http://</a>\n"
            + "  <a href='https://'>https://</a>\n"
            + "  <a href='mailto:foo@foo.com'>foo@foo.com</a>\n"
            + "  <a href='tel:123456'>tel:123456</a>\n"
            + "  <a href='foo:blabla'>foo:blabla</a>\n"
            + "  <a href='p://'>p://</a>\n"
            + "  <a href='p:/'>p:/</a>\n"
            + "  <a href='p:/TeMp'>p:/TeMp</a>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "  var links = document.getElementsByTagName('a');\n"
            + "  for (var i = 0; i < links.length; i++) {\n"
            + "    var link = links[i];\n"
            + "    var props = [link.protocol, link.host, link.hostname, \n"
            + "           link.search, link.hash, link.port, link.pathname];\n"
            + "    log(props.join('|'));\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "hi"})
    public void charset() throws Exception {
        attribute("charset", "hi");
    }

    private void attribute(final String attribute, final String value) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <body onload='test()'>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var a = document.createElement('a');\n"
            + "        log(a." + attribute + ");\n"
            + "        a." + attribute + " = '" + value + "';\n"
            + "        log(a." + attribute + ");\n"
            + "      }\n"
            + "    </script>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "0,0"})
    public void coords() throws Exception {
        attribute("coords", "0,0");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "en"})
    public void hreflang() throws Exception {
        attribute("hreflang", "en");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", ""})
    public void origin() throws Exception {
        attribute(HttpHeader.ORIGIN_LC, "something");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "§§URL§§", "§§URL§§", "§§URL§§", "http://www.htmlunit.org",
             "http://www.htmlunit.org:1234", "https://www.htmlunit.org:1234"})
    public void originAttrib() throws Exception {
        expandExpectedAlertsVariables(new URL("http://localhost:" + PORT));

        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "  <head>\n"
                + "    <script>\n"
                + LOG_TITLE_FUNCTION
                + "      function test() {\n"
                + "        for(i=0; i<7; i++) {\n"
                + "          var a = document.getElementById('a'+i);\n"
                + "          log(a.origin);\n"
                + "        }\n"
                + "      }\n"
                + "    </script>\n"
                + "  </head>\n"
                + "  <body onload='test()'>\n"
                + "    <a id='a0'>a0</a>\n"
                + "    <a id='a1' href=''>a1</a>\n"
                + "    <a id='a2' href='  \t '>a2</a>\n"
                + "    <a id='a3' href='relative.html'>a3</a>\n"
                + "    <a id='a4' href='http://www.htmlunit.org/index.html'>a4</a>\n"
                + "    <a id='a5' href='http://www.htmlunit.org:1234/index.html'>a5</a>\n"
                + "    <a id='a6' href='https://www.htmlunit.org:1234/index.html'>a6</a>\n"
                + "  </body>\n"
                + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"-null", "-", "-  \t ", "no-referrer-no-referrer",
             "origin-origin", "unsafe-url-unsafe-url", "-unknown"})
    public void referrerPolicy() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "  <head>\n"
                + "    <script>\n"
                + LOG_TEXTAREA_FUNCTION
                + "      function test() {\n"
                + "        for(i=0; i<7; i++) {\n"
                + "          var a = document.getElementById('a'+i);\n"
                + "          log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"
                + "        }\n"
                + "      }\n"
                + "    </script>\n"
                + "  </head>\n"
                + "  <body onload='test()'>\n"
                + "    <a id='a0'>a0</a>\n"
                + "    <a id='a1' referrerPolicy=''>a1</a>\n"
                + "    <a id='a2' referrerPolicy='  \t '>a2</a>\n"
                + "    <a id='a3' referrerPolicy='no-referrer'>a3</a>\n"
                + "    <a id='a4' referrerPolicy='origin'>a4</a>\n"
                + "    <a id='a5' referrerPolicy='unsafe-url'>a5</a>\n"
                + "    <a id='a6' referrerPolicy='unknown'>a6</a>\n"
                + LOG_TEXTAREA
                + "  </body>\n"
                + "</html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"origin-origin", "-unknown", "no-referrer-no-referrer",
             "-", "no-referrer-NO-reFerrer", "origin-origin", "- ", "-unknown"})
    public void setReferrerPolicy() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "  <head>\n"
                + "    <script>\n"
                + LOG_TITLE_FUNCTION
                + "      function test() {\n"
                + "        var a = document.getElementById('tester');\n"
                + "        log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"

                + "        a.referrerPolicy = 'unknown';\n"
                + "        log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"

                + "        a.referrerPolicy = 'no-referrer';\n"
                + "        log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"

                + "        a.referrerPolicy = '';\n"
                + "        log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"

                + "        a.referrerPolicy = 'NO-reFerrer';\n"
                + "        log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"

                + "        a.setAttribute('referrerPolicy', 'origin');\n"
                + "        log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"

                + "        a.setAttribute('referrerPolicy', ' ');\n"
                + "        log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"

                + "        a.setAttribute('referrerPolicy', 'unknown');\n"
                + "        log(a.referrerPolicy + '-' + a.getAttribute('referrerPolicy'));\n"
                + "      }\n"
                + "    </script>\n"
                + "  </head>\n"
                + "  <body onload='test()'>\n"
                + "    <a id='tester' referrerPolicy='origin'>a4</a>\n"
                + "  </body>\n"
                + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLButtonElement]", "[object HTMLButtonElement]",
             "§§URL§§", "http://srv/htmlunit.org"})
    public void focus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var testNode = document.getElementById('myButton');\n"
            + "      testNode.focus();\n"
            + "      log(document.activeElement);\n"

            + "      testNode = document.getElementById('myA');\n"
            + "      testNode.focus();\n"
            + "      log(document.activeElement);\n"

            + "      testNode = document.getElementById('myHrefEmpty');\n"
            + "      testNode.focus();\n"
            + "      log(document.activeElement);\n"

            + "      testNode = document.getElementById('myHref');\n"
            + "      testNode.focus();\n"
            + "      log(document.activeElement);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <button id='myButton'>Press</button>\n"
            + "  <a id='myA'>anchor</a>\n"
            + "  <a id='myHrefEmpty' href=''>anchor</a>\n"
            + "  <a id='myHref' href='http://srv/htmlunit.org'>anchor</a>\n"
            + "</body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {},
            CHROME = "PING",
            EDGE = "PING")
    public void ping() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <a href='" + URL_SECOND + "' ping='test2?h'>clickMe</a>\n"
            + "</body></html>";

        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/test2", PingServlet.class);

        PingServlet.HEADERS_.clear();
        PingServlet.BODY_ = null;

        getMockWebConnection().setResponse(URL_SECOND, "something");
        final WebDriver driver = loadPage2(html, servlets);
        driver.findElement(By.linkText("clickMe")).click();

        final String[] expectedAlerts = getExpectedAlerts();
        final String firstString;
        final String secondString;
        final String body;
        if (expectedAlerts.length != 0) {
            firstString = URL_FIRST.toString();
            secondString = URL_SECOND.toString();
            body = PingServlet.BODY_;
        }
        else {
            firstString = null;
            secondString = null;
            body = null;
        }
        assertEquals(firstString, PingServlet.HEADERS_.get(HttpHeader.PING_FROM));
        assertEquals(secondString, PingServlet.HEADERS_.get(HttpHeader.PING_TO));
        assertEquals(body, PingServlet.BODY_);
    }

    /**
     * Servlet for {@link #ping()}.
     */
    public static class PingServlet extends HttpServlet {

        private static final Map<String, String> HEADERS_ = new HashMap<>();
        private static String BODY_;

        /**
         * {@inheritDoc}
         */
        @Override
        protected void doPost(final HttpServletRequest request, final HttpServletResponse response)
            throws ServletException, IOException {
            request.setCharacterEncoding(UTF_8.name());
            response.setContentType(MimeType.TEXT_HTML);

            for (final Enumeration<String> en = request.getHeaderNames(); en.hasMoreElements();) {
                final String key = en.nextElement();
                HEADERS_.put(key, request.getHeader(key));
            }

            final BufferedReader reader = request.getReader();
            final StringWriter stringSriter = new StringWriter();
            IOUtils.copy(reader, stringSriter);
            BODY_ = stringSriter.toString();
        }
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "alternate help", "prefetch", "prefetch", "not supported", "notsupported"})
    public void readWriteRel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><a id='a1'>a1</a><a id='a2' rel='alternate help'>a2</a><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"

            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "a1.rel = 'prefetch';\n"
            + "a2.rel = 'prefetch';\n"
            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "a1.rel = 'not supported';\n"
            + "a2.rel = 'notsupported';\n"
            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "alternate", "help"})
    public void relList() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><a id='a1'>a1</a><a id='a2' rel='alternate help'>a2</a><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "2", "1", "alternate", "help", "abc", "alternate help", "abc"})
    public void setRelListString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><a id='a1'>a1</a><a id='a2' rel='alternate help'>a2</a><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = 'alternate help';\n"
            + "  a2.relList = 'abc';\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "0", "0", "", "\\s\\s\\t"})
    public void setRelListStringBlank() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><a id='a1'>a1</a><a id='a2' rel='alternate help'>a2</a><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = '';\n"
            + "  a2.relList = '  \t';\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "1", "1", "null", "null", "null", "null"})
    public void setRelListNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><a id='a1'>a1</a><a id='a2' rel='alternate help'>a2</a><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = null;\n"
            + "  a2.relList = null;\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "1", "1", "undefined", "undefined", "undefined", "undefined"})
    public void setRelListUndefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><a id='a1'>a1</a><a id='a2' rel='alternate help'>a2</a><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = undefined;\n"
            + "  a2.relList = undefined;\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "user", "user", "",
             "", "",
             "Tester", "https://Tester:password@developer.mozilla.org/",
             "Tester", "https://Tester@developer.mozilla.org/",
             "Tester", "https://Tester@developer.mozilla.org/"})
    @HtmlUnitNYI(CHROME = {"", "user", "user", "",
                           "", "",
                           "Tester", "https://Tester:password@developer.mozilla.org",
                           "Tester", "https://Tester@developer.mozilla.org",
                           "Tester", "https://Tester@developer.mozilla.org"},
            EDGE = {"", "user", "user", "",
                    "", "",
                    "Tester", "https://Tester:password@developer.mozilla.org",
                    "Tester", "https://Tester@developer.mozilla.org",
                    "Tester", "https://Tester@developer.mozilla.org"},
            FF_ESR = {"", "user", "user", "",
                      "", "",
                      "Tester", "https://Tester:password@developer.mozilla.org",
                      "Tester", "https://Tester@developer.mozilla.org",
                      "Tester", "https://Tester@developer.mozilla.org"},
            FF = {"", "user", "user", "",
                  "", "",
                  "Tester", "https://Tester:password@developer.mozilla.org",
                  "Tester", "https://Tester@developer.mozilla.org",
                  "Tester", "https://Tester@developer.mozilla.org"})
    public void readWriteUsername() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><a id='a1'>a1</a>"
                + "<a id='a2' href='https://user:password@developer.mozilla.org'>a2</a>"
                + "<a id='a3' href='https://user@developer.mozilla.org'>a3</a>"
                + "<a id='a4' href='https://developer.mozilla.org'>a3</a>"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "var a1 = document.getElementById('a1'),"
                    + "a2 = document.getElementById('a2'),"
                    + "a3 = document.getElementById('a3'),"
                    + "a4 = document.getElementById('a4');\n"

                + "log(a1.username);\n"
                + "log(a2.username);\n"
                + "log(a3.username);\n"
                + "log(a4.username);\n"

                + "if (a1.username != undefined) {\n"

                + "a1.username = 'Tester';\n"
                + "a2.username = 'Tester';\n"
                + "a3.username = 'Tester';\n"
                + "a4.username = 'Tester';\n"

                + "log(a1.username);\n"
                + "log(a1.href);\n"
                + "log(a2.username);\n"
                + "log(a2.href);\n"
                + "log(a3.username);\n"
                + "log(a3.href);\n"
                + "log(a4.username);\n"
                + "log(a4.href);\n"

                + "}\n"

                + "</script></body></html>";
        loadPage2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "password", "password", "",
             "", "",
             "Tester", "https://user:Tester@developer.mozilla.org/",
             "Tester", "https://:Tester@developer.mozilla.org/",
             "Tester", "https://:Tester@developer.mozilla.org/"})
    @HtmlUnitNYI(CHROME = {"", "password", "password", "",
                           "", "",
                           "Tester", "https://user:Tester@developer.mozilla.org",
                           "Tester", "https://:Tester@developer.mozilla.org",
                           "Tester", "https://:Tester@developer.mozilla.org"},
            EDGE = {"", "password", "password", "",
                    "", "",
                    "Tester", "https://user:Tester@developer.mozilla.org",
                    "Tester", "https://:Tester@developer.mozilla.org",
                    "Tester", "https://:Tester@developer.mozilla.org"},
            FF_ESR = {"", "password", "password", "",
                      "", "",
                      "Tester", "https://user:Tester@developer.mozilla.org",
                      "Tester", "https://:Tester@developer.mozilla.org",
                      "Tester", "https://:Tester@developer.mozilla.org"},
            FF = {"", "password", "password", "",
                  "", "",
                  "Tester", "https://user:Tester@developer.mozilla.org",
                  "Tester", "https://:Tester@developer.mozilla.org",
                  "Tester", "https://:Tester@developer.mozilla.org"})
    public void readWritePassword() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><a id='a1'>a1</a>"
                + "<a id='a2' href='https://user:password@developer.mozilla.org'>a2</a>"
                + "<a id='a3' href='https://:password@developer.mozilla.org'>a3</a>"
                + "<a id='a4' href='https://developer.mozilla.org'>a3</a>"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "var a1 = document.getElementById('a1'),"
                    + "a2 = document.getElementById('a2'),"
                    + "a3 = document.getElementById('a3'),"
                    + "a4 = document.getElementById('a4');\n"

                + "log(a1.password);\n"
                + "log(a2.password);\n"
                + "log(a3.password);\n"
                + "log(a4.password);\n"

                + "if (a1.password != undefined) {\n"

                + "a1.password = 'Tester';\n"
                + "a2.password = 'Tester';\n"
                + "a3.password = 'Tester';\n"
                + "a4.password = 'Tester';\n"

                + "log(a1.password);\n"
                + "log(a1.href);\n"
                + "log(a2.password);\n"
                + "log(a2.href);\n"
                + "log(a3.password);\n"
                + "log(a3.href);\n"
                + "log(a4.password);\n"
                + "log(a4.href);\n"

                + "}\n"

                + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"http:", "https:", "https://§§URL§§/foo.html#O"})
    public void readWriteProtocol() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tester = document.getElementById('tester');\n"
            + "        log(tester.protocol);\n"

            + "        tester.protocol = 'httPS';\n"
            + "        log(tester.protocol);\n"
            + "        log(tester.href);\n"
            + "      }\n"
            + "    </script>\n"
            + "  <head>\n"
            + "  <body onload='test()'>\n"
            + "    <a id='tester' href='foo.html#O'>link 1</a>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables("localhost:" + PORT);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"http:", "http:", "http://§§URL§§/foo.html#O"})
    public void readWriteProtocolUnknown() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tester = document.getElementById('tester');\n"
            + "        log(tester.protocol);\n"

            + "        tester.protocol = 'axdeg';\n"
            + "        log(tester.protocol);\n"
            + "        log(tester.href);\n"
            + "      }\n"
            + "    </script>\n"
            + "  <head>\n"
            + "  <body onload='test()'>\n"
            + "    <a id='tester' href='foo.html#O'>link 1</a>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables("localhost:" + PORT);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"http:", "https:", "https://§§URL§§/foo.html#O"})
    public void readWriteProtocolIncludingColon() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tester = document.getElementById('tester');\n"
            + "        log(tester.protocol);\n"

            + "        tester.protocol = 'https:';\n"
            + "        log(tester.protocol);\n"
            + "        log(tester.href);\n"
            + "      }\n"
            + "    </script>\n"
            + "  <head>\n"
            + "  <body onload='test()'>\n"
            + "    <a id='tester' href='foo.html#O'>link 1</a>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables("localhost:" + PORT);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"http:", "https:", "https://§§URL§§/foo.html#O"})
    public void readWriteProtocolWithUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tester = document.getElementById('tester');\n"
            + "        log(tester.protocol);\n"

            + "        tester.protocol = 'https://www.htmlunit.org';\n"
            + "        log(tester.protocol);\n"
            + "        log(tester.href);\n"
            + "      }\n"
            + "    </script>\n"
            + "  <head>\n"
            + "  <body onload='test()'>\n"
            + "    <a id='tester' href='foo.html#O'>link 1</a>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables("localhost:" + PORT);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"http:", "http:", "http://§§URL§§/foo.html#O",
             "http:", "http://§§URL§§/abc_xyz://localhost/foo.html"})
    public void readWriteProtocolBroken() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tester = document.getElementById('tester');\n"
            + "        log(tester.protocol);\n"

            + "        try {\n"
            + "          tester.protocol = ' axdeg ';\n"
            + "          log(tester.protocol);\n"
            + "          log(tester.href);\n"
            + "        } catch(e) { log('invalid argument') }\n"

            + "        tester = document.getElementById('invalidHref');\n"
            + "        log(tester.protocol);\n"
            + "        log(tester.href);\n"
            + "      }\n"
            + "    </script>\n"
            + "  <head>\n"
            + "  <body onload='test()'>\n"
            + "    <a id='tester' href='foo.html#O'>link 1</a>\n"
            + "    <a id='invalidHref' href='abc_xyz://localhost/foo.html'>link 1</a>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables("localhost:" + PORT);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"localhost", "motion", "http://§§URL§§/foo.html#O"})
    public void readWriteAnchorHostname() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tester = document.getElementById('tester');\n"
            + "        log(tester.hostname);\n"

            + "        tester.hostname = 'motion';\n"
            + "        log(tester.hostname);\n"
            + "        log(tester.href);\n"
            + "      }\n"
            + "    </script>\n"
            + "  <head>\n"
            + "  <body onload='test()'>\n"
            + "    <a id='tester' href='foo.html#O'>link 1</a>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables("motion:" + PORT);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"localhost", "localhost", "http://localhost:§§URL§§/foo.html#O",
                       "localhost", "http://localhost:§§URL§§/foo.html#O",
                       "localhost", "http://localhost:§§URL§§/foo.html#O"},
            CHROME =  {"localhost", "localhost", "http://localhost:§§URL§§/foo.html#O",
                       "%20%20", "http://%20%20:§§URL§§/foo.html#O",
                       "html%20unit", "http://html%20unit:§§URL§§/foo.html#O"},
            EDGE =  {"localhost", "localhost", "http://localhost:§§URL§§/foo.html#O",
                     "%20%20", "http://%20%20:§§URL§§/foo.html#O",
                     "html%20unit", "http://html%20unit:§§URL§§/foo.html#O"})
    @HtmlUnitNYI(
            CHROME = {"localhost", "localhost", "http://localhost:§§URL§§/foo.html#O",
                      "localhost", "http://localhost:§§URL§§/foo.html#O",
                    "localhost", "http://localhost:§§URL§§/foo.html#O"},
            EDGE = {"localhost", "localhost", "http://localhost:§§URL§§/foo.html#O",
                    "localhost", "http://localhost:§§URL§§/foo.html#O",
                    "localhost", "http://localhost:§§URL§§/foo.html#O"})
    public void readWriteAnchorHostnameEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tester = document.getElementById('tester');\n"
            + "        log(tester.hostname);\n"

            + "        tester.hostname = '';\n"
            + "        log(tester.hostname);\n"
            + "        log(tester.href);\n"

            + "        tester.hostname = '  ';\n"
            + "        log(tester.hostname);\n"
            + "        log(tester.href);\n"

            + "        tester.hostname = 'html unit';\n"
            + "        log(tester.hostname);\n"
            + "        log(tester.href);\n"
            + "      }\n"
            + "    </script>\n"
            + "  <head>\n"
            + "  <body onload='test()'>\n"
            + "    <a id='tester' href='foo.html#O'>link 1</a>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables("" + PORT);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"localhost",
             "html", "http://html:§§PORT§§/foo.html#O",
             "html", "http://html:§§PORT§§/foo.html#O"})
    public void readWriteAnchorHostnameInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tester = document.getElementById('tester');\n"
            + "        log(tester.hostname);\n"

            + "        tester.hostname = 'html#unit';\n"
            + "        log(tester.hostname);\n"
            + "        log(tester.href);\n"

            + "        tester.hostname = '#htmlunit';\n"
            + "        log(tester.hostname);\n"
            + "        log(tester.href);\n"
            + "      }\n"
            + "    </script>\n"
            + "  <head>\n"
            + "  <body onload='test()'>\n"
            + "    <a id='tester' href='foo.html#O'>link 1</a>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables("");
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "example.com", "", "example.com", "https://example.com",
             "", "example.com", "https://example.com"})
    public void defaultPortStripping() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            // http:80 should be stripped
            + "    var a = document.getElementById('a1');\n"
            + "    log(a.port);\n"
            + "    log(a.hostname);\n"
            // https:443 should be stripped
            + "    var b = document.getElementById('a2');\n"
            + "    log(b.port);\n"
            + "    log(b.host);\n"
            + "    log(b.origin);\n"
            // setPort to default should strip
            + "    var c = document.getElementById('a3');\n"
            + "    c.port = '443';\n"
            + "    log(c.port);\n"
            + "    log(c.host);\n"
            + "    log(c.origin);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <a id='a1' href='http://example.com:80/path'>link 1</a>\n"
            + "  <a id='a2' href='https://example.com:443/path'>link 2</a>\n"
            + "  <a id='a3' href='https://example.com:9000/path'>link 3</a>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Sets the protocol of a link to 'file' for an url with a port.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://localhost:8080/a")
    public void protocolFileWithPort() throws Exception {
        setProtocol("http://localhost:8080/a", "file");
    }

    /**
     * Sets the protocol of a link to 'file' for an url without port and credentials.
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
     * Sets the protocol of a link from 'file' for an url with an empty host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("file:///C:/a")
    public void protocolFromFileEmptyHost() throws Exception {
        setProtocol("file:///C:/a", "http");
    }

    private void setProtocol(final String url, final String protocol) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var a = document.getElementById('a');\n"
            + "      a.protocol = '" + protocol + "';\n"
            + "      log(a.href);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<a id='a' href='" + url + "'>link</a>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("#arg")
    public void readAnchorHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <a id='a' href='http://blah.com/abc.html#arg'>foo</a>\n"
            + "  <script>alert(document.getElementById('a').hash);</script>\n"
            + "</body></html>";

        loadPageWithAlerts2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void setPortInvalid() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "http://example.com/p?q#h"})
    public void setPortEmpty() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"8081", "http://example.com:8081/p?q#h"},
            FF = {"8080", "http://example.com:8080/p?q#h"},
            FF_ESR = {"8080", "http://example.com:8080/p?q#h"})
    public void setPortLeadingDigits() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "8081abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void setPortTrailingSpace() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "8081 ");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"example.org:8081", "http://example.org:8081/p?q#h"})
    public void setHostPortTrailingSpace() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org:8081 ");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void setPortOverflow() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "65536");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"example.org:8080", "http://example.org:8080/p?q#h"})
    public void setHostInvalidPort() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org:abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"example.org:8080", "http://example.org:8080/p?q#h"})
    public void setHostEmptyPort() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org:");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"example.org:8080", "http://example.org:8080/p?q#h"})
    public void setHostWithoutPort() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"example.org:81", "http://example.org:81/p?q#h"},
            FF = {"example.org:8080", "http://example.org:8080/p?q#h"},
            FF_ESR = {"example.org:8080", "http://example.org:8080/p?q#h"})
    public void setHostLeadingDigitsPort() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org:81abc");
    }

    private void setProperty(final String property, final String url, final String value) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var elem = document.createElement('a');\n"
            + "    elem.href = '" + url + "';\n"
            + "    elem." + property + " = '" + value + "';\n"
            + "    log(elem." + property + ");\n"
            + "    log(elem.getAttribute('href'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void setPortAndHostWithoutHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var elem = document.createElement('a');\n"
            + "    elem.port = '81';\n"
            + "    log(elem.getAttribute('href'));\n"
            + "    elem.host = 'example.org:81';\n"
            + "    log(elem.getAttribute('href'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://a%20b:p@x.y:81/p?q#h",
             "http://a%3Ab%40c:p@x.y:81/p?q#h",
             "http://:p@x.y:81/p?q#h",
             "http://EXAMPLE.org:p@x.y:81/p?q#h",
             "http://a%2Fb:p@x.y:81/p?q#h",
             "http://a%3Fb:p@x.y:81/p?q#h",
             "http://1.2.3:p@x.y:81/p?q#h",
             "http://%C3%BC:p@x.y:81/p?q#h",
             "http://%2Fa%23b%2F..%2Fc:p@x.y:81/p?q#h"})
    public void setUsernameNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a b\",\n"
            + "    \"a:b@c\",\n"
            + "    \"\",\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"1.2.3\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"/a#b/../c\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var elem = document.createElement('a');\n"
            + "    elem.href = 'http://u:p@x.y:81/p?q#h';\n"
            + "    elem.username = value;\n"
            + "    log(elem.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://u:a%20b@x.y:81/p?q#h",
             "http://u:a%3Ab%40c@x.y:81/p?q#h",
             "http://u@x.y:81/p?q#h",
             "http://u:EXAMPLE.org@x.y:81/p?q#h",
             "http://u:a%2Fb@x.y:81/p?q#h",
             "http://u:a%3Fb@x.y:81/p?q#h",
             "http://u:1.2.3@x.y:81/p?q#h",
             "http://u:%C3%BC@x.y:81/p?q#h",
             "http://u:%2Fa%23b%2F..%2Fc@x.y:81/p?q#h"})
    public void setPasswordNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a b\",\n"
            + "    \"a:b@c\",\n"
            + "    \"\",\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"1.2.3\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"/a#b/../c\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var elem = document.createElement('a');\n"
            + "    elem.href = 'http://u:p@x.y:81/p?q#h';\n"
            + "    elem.password = value;\n"
            + "    log(elem.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://u:p@x.y:81/p?q#h",
             "http://u:p@x.y:81/p?q#h",
             "http://u:p@example.org:81/p?q#h",
             "http://u:p@a:81/p?q#h",
             "http://u:p@a:81/p?q#h",
             "http://u:p@1.2.0.3:81/p?q#h",
             "http://u:p@xn--tda:81/p?q#h",
             "http://u:p@x.y:81/p?q#h"})
    public void setHostnameNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a:b@c\",\n"
            + "    \"\",\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"1.2.3\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"/a#b/../c\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var elem = document.createElement('a');\n"
            + "    elem.href = 'http://u:p@x.y:81/p?q#h';\n"
            + "    elem.hostname = value;\n"
            + "    log(elem.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://u:p@x.y:81/a%20b?q#h",
             "http://u:p@x.y:81/a:b@c?q#h",
             "http://u:p@x.y:81/?q#h",
             "http://u:p@x.y:81/EXAMPLE.org?q#h",
             "http://u:p@x.y:81/a/b?q#h",
             "http://u:p@x.y:81/a%3Fb?q#h",
             "http://u:p@x.y:81/1.2.3?q#h",
             "http://u:p@x.y:81/%C3%BC?q#h",
             "http://u:p@x.y:81/c?q#h"})
    public void setPathnameNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a b\",\n"
            + "    \"a:b@c\",\n"
            + "    \"\",\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"1.2.3\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"/a#b/../c\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var elem = document.createElement('a');\n"
            + "    elem.href = 'http://u:p@x.y:81/p?q#h';\n"
            + "    elem.pathname = value;\n"
            + "    log(elem.href);\n"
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
    @Alerts(DEFAULT = {"/a%7Cb",
                       "http://x.y/a%7Cb?c|d",
                       "http://x.y/a|b?c|d",
                       "http://x.y/e%7Cf?c|d",
                       "http://x.y/e%7Cf?c|d"},
            FF = {"/a|b",
                       "http://x.y/a|b?c|d",
                       "http://x.y/a|b?c|d",
                       "http://x.y/e|f?c|d",
                       "http://x.y/e|f?c|d"},
            FF_ESR = {"/a|b",
                       "http://x.y/a|b?c|d",
                       "http://x.y/a|b?c|d",
                       "http://x.y/e|f?c|d",
                       "http://x.y/e|f?c|d"})
    public void pipeInPath() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('a');\n"
            + "  elem.href = 'http://x.y/a|b?c|d';\n"
            + "  log(elem.pathname);\n"
            + "  log(elem.href);\n"
            + "  log(elem.getAttribute('href'));\n"
            + "  elem.pathname = '/e|f';\n"
            + "  log(elem.href);\n"
            + "  log(elem.getAttribute('href'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Without a href attribute the properties can not be changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void setPropertiesWithoutHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var elem = document.createElement('a');\n"
            + "    ['protocol', 'username', 'password', 'host', 'hostname', 'port', 'pathname', 'search', 'hash']\n"
            + "      .forEach(p => { elem[p] = p == 'protocol' ? 'https' : '8'; });\n"
            + "    log(elem.getAttribute('href'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * With an invalid url the properties can not be changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://")
    public void setPropertiesInvalidHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var elem = document.createElement('a');\n"
            + "    elem.href = 'http://';\n"
            + "    ['protocol', 'username', 'password', 'host', 'hostname', 'port', 'pathname', 'search', 'hash']\n"
            + "      .forEach(p => { elem[p] = p == 'protocol' ? 'https' : '8'; });\n"
            + "    log(elem.getAttribute('href'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Without a href there is no url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[] [:, , , , , , , , , ]")
    public void propertiesWithoutHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('a');\n"
            + "  var values = ['protocol', 'host', 'hostname', 'port', 'pathname',\n"
            + "      'search', 'hash', 'origin', 'username', 'password']\n"
            + "    .map(name => elem[name]);\n"
            + "  log('[' + elem.href + '] [' + values.join(', ') + ']');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The same if the url is invalid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[http://] [:, , , , , , , , , ]")
    public void propertiesInvalidHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('a');\n"
            + "  elem.href = 'http://';\n"
            + "  var values = ['protocol', 'host', 'hostname', 'port', 'pathname',\n"
            + "      'search', 'hash', 'origin', 'username', 'password']\n"
            + "    .map(name => elem[name]);\n"
            + "  log('[' + elem.href + '] [' + values.join(', ') + ']');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An empty value removes the hash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://h/p?q", "http://h/p?q#", "http://h/p?q", "mailto:x"})
    public void setHashEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('a');\n"
            + "  elem.href = 'http://h/p?q#r';\n"
            + "  elem.hash = '';\n"
            + "  log(elem.getAttribute('href'));\n"
            + "  elem.hash = '#';\n"
            + "  log(elem.getAttribute('href'));\n"
            + "  elem.hash = '';\n"
            + "  log(elem.getAttribute('href'));\n"
            + "  elem.href = 'mailto:x#y';\n"
            + "  elem.hash = '';\n"
            + "  log(elem.getAttribute('href'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The value is empty if there is nothing after the delimiter.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://h/?# [] []")
    public void emptySearchAndHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('a');\n"
            + "  elem.href = 'http://h/?#';\n"
            + "  log(elem.href + ' [' + elem.search + '] [' + elem.hash + ']');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The origin of the urls without a tuple origin is null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null", "null", "null", "null", "null", "null", "http://h", "null"})
    public void originOpaque() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('a');\n"
            + "  ['mailto:a@b.c', 'javascript:void(0)', 'tel:1', 'data:,x', 'about:blank', 'foo://h:1/x', 'urn:x',\n"
            + "      'blob:http://h/x', 'blob:x'].forEach(url => {\n"
            + "    elem.href = url;\n"
            + "    log(elem.origin);\n"
            + "  });\n"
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
            + "  var elem = document.createElement('a');\n"
            + "  elem.href = 'file:///x/y';\n"
            + "  log(elem.origin);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The origin contains only a port that is not the default one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://h", "http://h:81", "https://h", "ftp://h"})
    public void originTuple() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('a');\n"
            + "  ['http://u:p@h:80/x', 'http://h:81/', 'https://h:443/', 'ftp://h/x'].forEach(url => {\n"
            + "    elem.href = url;\n"
            + "    log(elem.origin);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"origin", "origin", "referrerpolicy", "<a id=\"a\" referrerpolicy=\"origin\">a</a>",
                "no-referrer", "2"})
    public void referrerPolicyAttributeName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<a id='a'>a</a>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var a = document.getElementById('a');\n"
            + "a.referrerPolicy = 'origin';\n"
            + "log(a.referrerPolicy);\n"
            + "log(a.getAttribute('referrerpolicy'));\n"
            + "log(a.attributes[1].name);\n"
            + "log(a.outerHTML);\n"
            + "a.setAttribute('referrerpolicy', 'no-referrer');\n"
            + "log(a.referrerPolicy);\n"
            + "log(a.attributes.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "no-referrer", "no-referrer-when-downgrade", "same-origin", "origin", "strict-origin",
                "origin-when-cross-origin", "strict-origin-when-cross-origin", "unsafe-url", "same-origin",
                "", ""})
    public void referrerPolicyKeywords() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<a id='a'>a</a>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var a = document.getElementById('a');\n"
            + "['', 'no-referrer', 'no-referrer-when-downgrade', 'same-origin', 'origin', 'strict-origin',\n"
            + " 'origin-when-cross-origin', 'strict-origin-when-cross-origin', 'unsafe-url', 'Same-Origin', ' origin', 'x'].forEach(function(p) {\n"
            + "  a.referrerPolicy = p;\n"
            + "  log(a.referrerPolicy);\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
