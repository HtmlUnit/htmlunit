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

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.htmlunit.MockWebConnection;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Tests for {@link HTMLDocument}'s write(ln) function.
 *
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Frank Danek
 * @author Ronald Brill
 */
public class HTMLDocumentWrite2Test extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLDocument]")
    public void openResult() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "function test() {\n"
            + "  var res = document.open();\n"
            + "  log(res);\n"
            + "  document.close();\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "</body>\n"
            + "</html>";

        loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Hello There")
    public void write() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<title>Test</title>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "function test() {\n"
            + "  document.write('<html><body><scr'+'ipt>log(\"Hello There\")</scr'+'ipt></body></html>');\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "</body>\n"
            + "</html>";

        loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void writeSomeTags() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<script>\n"
            + "document.write(\"<div id='div1'></div>\");\n"
            + "document.write('<div', \" id='div2'>\", '</div>');\n"
            + "document.writeln('<p', \" id='p3'>\", '</p>');\n"
            + "</script>\n"
            + "</form></body></html>";

        final WebDriver driver = loadPage2(html);

        assertEquals("div", driver.findElement(By.id("div1")).getTagName());
        assertEquals("div", driver.findElement(By.id("div2")).getTagName());
        assertEquals("p", driver.findElement(By.id("p3")).getTagName());
    }

    /**
     * <a href="https://sourceforge.net/tracker/?func=detail&aid=2855731&group_id=47038&atid=448266">Bug 2855731</a>.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("1")
    public void write_nested() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "var s = '\"<script>log(1);<\\/scr\" + \"ipt>\"';\n"
            + "document.write('<script><!--\\ndocument.write(' + s + ');\\n--><\\/script>');\n"
            + "</script></body></html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * Caused infinite loop at some point of 2.6 snapshot.
     * See <a href="http://sourceforge.net/support/tracker.php?aid=2824922">Bug 2824922</a>
     * @throws Exception if the test fails
     */
    @Test
    public void write2_html_endhtml_in_head() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "document.write('<HTML></HTML>');\n"
            + "</script>\n"
            + "</head><body>\n"
            + "</body></html>\n";

        loadPage2(html);
    }

    /**
     * We couldn't document.write() script elements that contained the '&lt;' character...
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void writeScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  document.write('<scr'+'ipt>log(1<2)</sc'+'ript>');\n"
            + "</script></body></html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void writeUnicode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "document.open();\n"
            + "document.write('<div id=\"assert\">Hello worl\u0414</div>');\n"
            + "document.close();\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html, URL_FIRST, "text/html; charset=UTF-8", UTF_8);
        final String result = driver.findElement(By.id("assert")).getText();
        assertEquals("Hello worl\u0414", result);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void writeISO_8859_1() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "document.open();\n"
            + "document.write('<div id=\"assert\">\u00e4\u00f6\u00fc\u00c4\u00d6\u00dc</div>');\n"
            + "document.close();\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html, URL_FIRST, "text/html; charset=ISO-8859-1", ISO_8859_1);
        final String result = driver.findElement(By.id("assert")).getText();
        assertEquals("\u00e4\u00f6\u00fc\u00c4\u00d6\u00dc", result);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void open_FF() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + "  function performAction() {\n"
            + "    actionwindow = window.open('', '1205399746518', "
            + "'location=no,scrollbars=no,resizable=no,width=200,height=275');\n"
            + "    actionwindow.document.writeln('Please wait while connecting to server...');\n"
            + "    actionwindow.focus();\n"
            + "    actionwindow.close();\n"
            + "  }\n"
            + "</script></head><body>\n"
            + "  <input value='Click Me' type=button onclick='performAction()'>\n"
            + "</body></html>";

        final WebDriver driver = loadPageWithAlerts2(html);
        driver.findElement(By.xpath("//input")).click();
    }

    /**
     * Regression test for bug 2884585.
     * As of HtmlUnit-2.7-SNAPSHOT 17.01.2010 &lt;script src="..."... written
     * by document.write was not loaded and executed after the &lt;/script&gt;
     * when the page was loaded as result of a click.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after-write§js§Hello", "after-write§js§Hello"})
    public void writeExternalScriptAfterClick() throws Exception {
        shutDownAll();

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  document.write('<scr'+'ipt src=\"script.js\"></scr'+'ipt>');\n"
            + "  log('after-write');\n"
            + "</script>\n"
            + "<script>\n"
            + "  log(window.foo);\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<a href='?again'>a link</a>\n"
            + "</body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse("log('js'); window.foo = 'Hello'", MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts()[0]);

        driver.findElement(By.linkText("a link")).click();
        verifyWindowName2(driver, getExpectedAlerts()[1]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after-write§undefined§js", "after-write§undefined§js"})
    public void writeExternalAsyncScriptAfterClick() throws Exception {
        shutDownAll();

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  document.write('<scr'+'ipt async src=\"script.js\"></scr'+'ipt>');\n"
            + "  log('after-write');\n"
            + "</script>\n"
            + "<script>\n"
            + "  log(window.foo);\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<a href='?again'>a link</a>\n"
            + "</body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse("log('js'); window.foo = 'Hello'", MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[0]);

        driver.findElement(By.linkText("a link")).click();
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[1]);
    }

    /**
     * Regression test for bug 2921851.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("#1")
    public void writeInNewWindowAndReadFormCollection() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "function test() {\n"
            + "  var newWin = window.open('', 'myPopup', '');\n"
            + "  var newDoc = newWin.document;\n"
            + "  newDoc.write('<html><body><form name=newForm></form></body></html>');\n"
            + "  document.title = '#' + newDoc.forms.length;\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * Partial regression test for bug 2921851: use opener URL as base URL
     * for resolution of relative URLs in document.write.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "§§URL§§foo"})
    public void urlResolutionInWriteForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "function test() {\n"
            + "  var newWin = window.open('', 'myPopup', '');\n"
            + "  var d = newWin.document;\n"
            + "  d.write('<html><body><form action=foo method=post><input type=submit id=it></form></body></html>');\n"
            + "  d.close();\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        final int startCount = getMockWebConnection().getRequestCount();
        expandExpectedAlertsVariables(URL_FIRST);

        getMockWebConnection().setDefaultResponse("");
        final WebDriver driver = loadPage2(html);
        driver.switchTo().window("myPopup");
        driver.findElement(By.id("it")).click();
        sleepRealBrowser(400);

        assertEquals(Integer.parseInt(getExpectedAlerts()[0]),
                getMockWebConnection().getRequestCount() - startCount);
        assertEquals(getExpectedAlerts()[1], getMockWebConnection().getLastWebRequest().getUrl());
    }

    /**
     * Partial regression test for bug 2921851: the window returned by <tt>window.open()</tt> should
     * be proxied (i.e. "live").
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("<form></form>#[object HTMLFormElement]")
    public void writeOnOpenedWindow_WindowIsProxied() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function test() {\n"
            + "  var w = window.open('','blah','width=460,height=420');\n"
            + "  w.document.write('<html><body><form></form></body></html>');\n"
            + "  w.document.close();\n"
            + "  document.title = w.document.body.innerHTML;\n"
            + "  document.title += '#' + w.document.forms[0];\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * Partial regression test for bug 2921851: the document returned by <tt>window.document</tt> should
     * be proxied (i.e. "live").
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("<form></form>#[object HTMLFormElement]")
    public void writeOnOpenedWindow_DocumentIsProxied() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function test() {\n"
            + "  var w = window.open('','blah','width=460,height=420');\n"
            + "  var d = w.document;\n"
            + "  d.write('<html><body><form></form></body></html>');\n"
            + "  d.close();\n"
            + "  document.title = d.body.innerHTML;\n"
            + "  document.title += '#' + d.forms[0];\n"
            + "}\n"
            + "</script></head><body onload='test()'>foo</body></html>";

        try {
            final WebDriver driver = loadPage2(html);
            assertTitle(driver, getExpectedAlerts()[0]);
        }
        finally {
            shutDownAll();
        }
    }

    /**
     * This was causing a StackOverflowError.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void writeInFrameWithOnload() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<iframe id='theIframe' src='about:blank'></iframe>\n"
            + "<script>\n"
            + "var doc = document.getElementById('theIframe').contentWindow.document;\n"
            + "doc.open();\n"
            + "doc.write('<html>');\n"
            + "doc.write('<body onload=\"document.getElementById(\\'foo\\')\">');\n"
            + "doc.write('</body></html>');\n"
            + "doc.close();\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";
        loadPageWithAlerts2(html);
    }

    /**
     * Regression test for bug 743241.
     * @throws Exception if the test fails
     */
    @Test
    public void write_loadScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>First</title></head><body>\n"
            + "<script src='script.js'></script>\n"
            + "</form></body></html>";

        final String script = "document.write(\"<div id='div1'>hello</div>\");\n";
        getMockWebConnection().setDefaultResponse(script, MimeType.TEXT_JAVASCRIPT);

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, "First");

        assertEquals("hello", driver.findElement(By.id("div1")).getText());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void write_fromScriptAddedWithAppendChild_inline() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<div id='it'><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "try {\n"
            + "  var s = document.createElement('script');\n"
            + "  var t = document.createTextNode(\"document.write('in inline script'); document.title = 'done';\");\n"
            + "  s.appendChild(t);\n"
            + "  document.body.appendChild(s);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></div></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());

        assertTitle(driver, "done");
        assertEquals("in inline script", driver.findElement(By.id("it")).getText());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void write_fromScriptAddedWithAppendChild_external() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body>\n"
                + "<div id='it'>here</div><script>\n"
                + "  var s = document.createElement('script');\n"
                + "  s.src = 'foo.js';\n"
                + "  document.body.appendChild(s);\n"
                + "</script></body></html>";

        final String js = "document.write('from external script');\n"
                    + "document.title = 'done';";

        getMockWebConnection().setDefaultResponse(js, MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage2(html);

        assertTitle(driver, "done");
        assertEquals("here", driver.findElement(By.id("it")).getText());
        assertEquals("here", driver.findElement(By.tagName("body")).getText());
    }

    /**
     * Verifies that document.write() sends content to the correct destination (always somewhere in the body).
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "[object HTMLBodyElement]", "s1 s2 s3 s4 s5"})
    public void write_Destination() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>" + LOG_WINDOW_NAME_FUNCTION + "</script>\n"
            + "    <script>log(document.body);</script>\n"
            + "    <script>document.write('<span id=\"s1\">1</span>');</script>\n"
            + "    <script>log(document.body);</script>\n"
            + "    <title>test</title>\n"
            + "    <script>document.write('<span id=\"s2\">2</span>');</script>\n"
            + "  </head>\n"
            + "  <body id='foo'>\n"
            + "    <script>document.write('<span id=\"s3\">3</span>');</script>\n"
            + "    <span id='s4'>4</span>\n"
            + "    <script>document.write('<span id=\"s5\">5</span>');</script>\n"
            + "    <script>\n"
            + "      var s = '';\n"
            + "      for(var n = document.body.firstChild; n; n = n.nextSibling) {\n"
            + "        if(n.id) {\n"
            + "          if(s.length > 0) s+= ' ';\n"
            + "            s += n.id;\n"
            + "        }\n"
            + "      }\n"
            + "      log(s);\n"
            + "    </script>\n"
            + "  </body>\n"
            + "</html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * Verifies that document.write() sends content to the correct destination (always somewhere in the body),
     * and that if a synthetic temporary body needs to be created, the attributes of the real body are eventually
     * used once the body is parsed.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "[object HTMLBodyElement]", "", "foo"})
    public void write_BodyAttributesKept() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>" + LOG_WINDOW_NAME_FUNCTION + "</script>\n"
            + "    <script>log(document.body);</script>\n"
            + "    <script>document.write('<span id=\"s1\">1</span>');</script>\n"
            + "    <script>log(document.body);</script>\n"
            + "    <script>log(document.body.id);</script>\n"
            + "    <title>test</title>\n"
            + "  </head>\n"
            + "  <body id='foo'>\n"
            + "    <script>log(document.body.id);</script>\n"
            + "  </body>\n"
            + "</html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * Verifies that document.write() sends content to the correct destination (always somewhere in the body),
     * and that script elements written to the document are executed in the correct order.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "2", "3"})
    public void write_ScriptExecutionOrder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <title>test</title>\n"
            + "    <script>" + LOG_WINDOW_NAME_FUNCTION + "</script>\n"
            + "    <script>log('1');</script>\n"
            + "    <script>document.write('<scrip'+'t>log(\"2\")</s'+'cript>');</script>\n"
            + "  </head>\n"
            + "  <body>\n"
            + "    <script>document.write('<scrip'+'t>log(\"3\")</s'+'cript>');</script>\n"
            + "  </body>\n"
            + "</html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("outer")
    public void writeInManyTimes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "function doTest() {\n"
            + "  log(document.getElementById('inner').parentNode.id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"
            + "<script>\n"
            + "document.write('<div id=\"outer\">');\n"
            + "document.write('<div id=\"inner\"/>');\n"
            + "document.write('</div>');\n"
            + "</script>\n"
            + "</body></html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * Test for bug 1185389.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"theBody", "theBody", "theBody"})
    public void writeAddNodesToCorrectParent() throws Exception {
        final String html = DOCTYPE_HTML
             + "<html><head><title>foo</title></head>\n"
             + "<body id=\"theBody\">\n"
             + "<script>\n"
             + LOG_WINDOW_NAME_FUNCTION
             + "document.write('<p id=\"para1\">Paragraph #1</p>');\n"
             + "document.write('<p id=\"para2\">Paragraph #2</p>');\n"
             + "document.write('<p id=\"para3\">Paragraph #3</p>');\n"
             + "log(document.getElementById('para1').parentNode.id);\n"
             + "log(document.getElementById('para2').parentNode.id);\n"
             + "log(document.getElementById('para3').parentNode.id);\n"
             + "</script>\n"
             + "</body></html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * Test for bug 436.
     * http://sourceforge.net/p/htmlunit/bugs/436/
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"outer", "inner1"})
    public void writeAddNodesToCorrectParent_Bug1678826() throws Exception {
        final String html = DOCTYPE_HTML
             + "<html><head><title>foo</title><script>\n"
             + LOG_WINDOW_NAME_FUNCTION
             + "function doTest() {\n"
             + "  log(document.getElementById('inner1').parentNode.id);\n"
             + "  log(document.getElementById('inner2').parentNode.id);\n"
             + "}\n"
             + "</script></head>\n"
             + "<body onload='doTest()'>\n"
             + "<script>\n"
             + "document.write('<div id=\"outer\">');\n"
             + "document.write('<br id=\"br1\">');\n"
             + "document.write('<div id=\"inner1\"/>');\n"
             + "document.write('<hr id=\"hr1\"/>');\n"
             + "document.write('<div id=\"inner2\"/>');\n"
             + "document.write('</div>');\n"
             + "</script>\n"
             + "</body></html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());

        releaseResources();
        shutDownAll();
    }

     /**
      * @throws Exception if the test fails
      */
    @Test
    @Alerts({"STYLE", "SCRIPT"})
    public void writeStyle() throws Exception {
        final String html = DOCTYPE_HTML
             + "<html><head><title>foo</title></head><body>\n"
             + "<script>\n"
             + LOG_WINDOW_NAME_FUNCTION
             + "  document.write('<style type=\"text/css\" id=\"myStyle\">');\n"
             + "  document.write('  .nwr {white-space: nowrap;}');\n"
             + "  document.write('</style>');\n"
             + "  document.write('<div id=\"myDiv\">');\n"
             + "  document.write('</div>');\n"
             + "  log(document.getElementById('myDiv').previousSibling.nodeName);\n"
             + "  log(document.getElementById('myStyle').previousSibling.nodeName);\n"
             + "</script>\n"
             + "</body></html>";

        loadPage2(html);
        verifyWindowName2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void openReplace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <title>Test</title>\n"
            + "<script>\n"
            + "function test() {\n"
            + "  var htmlDocument = '<html><head>"
                    + "<script>document.title = \"parsed script executed\";</' + 'script>"
                    + "</head><body>After</body</head>';\n"
            + "  var newHTML = document.open('text/html', 'replace');\n"
            + "  newHTML.write(htmlDocument);\n"
            + "  newHTML.close();\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + " Before\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPageWithAlerts2(html);
        assertTitle(driver, "parsed script executed");
        assertEquals("After", driver.findElement(By.tagName("body")).getText());
    }

    /**
     * Verifies that scripts added to the document via document.write(...) don't execute until the current script
     * finishes executing; bug found at <a href="http://code.google.com/apis/maps/">the Google Maps API site</a>.
     * @throws Exception if an error occurs
     */
    @Test
    public void write_scriptExecutionPostponed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'></div>\n"
            + "<script>function log(s) { document.getElementById('d').innerHTML += s + ' '; }</script>\n"
            + "<script src='a.js'></script>\n"
            + "<script>log(2);document.write('<scr'+'ipt src=\"b.js\"></scr'+'ipt>');log(3);</script>\n"
            + "<script src='c.js'></script>\n"
            + "<script>\n"
            + "  log(6);document.write('<scr'+'ipt src=\"d.js\"></scr'+'ipt>');log(7);\n"
            + "  log(8);document.write('<scr'+'ipt src=\"e.js\"></scr'+'ipt>');log(9);\n"
            + "</script>\n"
            + "<script src='f.js'></script>\n"
            + "</body></html>";
        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(URL_FIRST, html);
        conn.setResponse(new URL(URL_FIRST, "a.js"), "log(1)", MimeType.TEXT_JAVASCRIPT);
        conn.setResponse(new URL(URL_FIRST, "b.js"), "log(4)", MimeType.TEXT_JAVASCRIPT);
        conn.setResponse(new URL(URL_FIRST, "c.js"), "log(5)", MimeType.TEXT_JAVASCRIPT);
        conn.setResponse(new URL(URL_FIRST, "d.js"), "log(10)", MimeType.TEXT_JAVASCRIPT);
        conn.setResponse(new URL(URL_FIRST, "e.js"), "log(11)", MimeType.TEXT_JAVASCRIPT);
        conn.setResponse(new URL(URL_FIRST, "f.js"), "log(12)", MimeType.TEXT_JAVASCRIPT);

        final WebDriver driver = loadPage2(html);
        assertEquals("1 2 3 4 5 6 7 8 9 10 11 12", driver.findElement(By.tagName("body")).getText());
    }

    /**
     * Regression test for Bug #71.
     * @throws Exception if the test fails
     */
    @Test
    public void write_script() throws Exception {
        final URL mainUrl = new URL(URL_FIRST, "main.html");
        final URL firstUrl = new URL(URL_FIRST, "first.html");
        final URL secondUrl = new URL(URL_FIRST, "second.html");
        final URL scriptUrl = new URL(URL_FIRST, "script.js");

        final String mainHtml = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>Main</title></head>\n"
            + "<body>\n"
            + "  <iframe name='iframe' id='iframe' src='" + firstUrl + "'></iframe>\n"
            + "  <script type='text/javascript'>\n"
            + "    document.write('<script type=\"text/javascript\" src=\"" + scriptUrl + "\"></' + 'script>');\n"
            + "  </script>"
            + "</body></html>";

        getMockWebConnection().setResponse(mainUrl, mainHtml);

        final String firstHtml = DOCTYPE_HTML + "<html><body><h1 id='first'>First</h1></body></html>";
        getMockWebConnection().setResponse(firstUrl, firstHtml);

        final String secondHtml = DOCTYPE_HTML + "<html><body><h1 id='second'>Second</h1></body></html>";
        getMockWebConnection().setResponse(secondUrl, secondHtml);

        final String script = "document.getElementById('iframe').src = '" + secondUrl + "';\n";
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script.js"), script, MimeType.TEXT_JAVASCRIPT);

        final WebDriver driver = loadPage2(mainUrl, StandardCharsets.UTF_8);
        assertEquals("Main", driver.getTitle());

        final WebElement iframe = driver.findElement(By.id("iframe"));
        assertEquals(secondUrl.toExternalForm(), iframe.getAttribute("src"));

        driver.switchTo().frame(iframe);
        assertEquals("Second", driver.findElement(By.id("second")).getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"A", "A"})
    public void write_InDOM() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head></head>\n"
            + "<body>\n"
            + "  <script type='text/javascript'>\n"
            + LOG_TITLE_FUNCTION
            + "    document.write('<a id=\"blah\">Hello World</a>');\n"
            + "    document.write('<a id=\"blah2\">Hello World 2</a>');\n"
            + "    log(document.getElementById('blah').tagName);\n"
            + "    log(document.getElementById('blah2').tagName);\n"
            + "  </script>\n"
            + "  <a id='blah3'>Hello World 3</a>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, getExpectedAlerts());

        final List<WebElement> anchors = driver.findElements(By.tagName("a"));
        assertEquals(3, anchors.size());
        assertEquals("Hello World", anchors.get(0).getText());
        assertEquals("Hello World 2", anchors.get(1).getText());
        assertEquals("Hello World 3", anchors.get(2).getText());
    }

    /**
     * Test for bug 1950462: calling document.write inside a function (after assigning
     * document.write to a local variable) tries to invoke document.write on the prototype
     * document instance, rather than the actual document host object. This leads to an
     * {@link IllegalStateException} (DomNode has not been set for this SimpleScriptable).
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"foo called", "exception occurred"})
    public void write_AssignedToVar2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head></head>\n"
            + "<body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function foo() { log('foo called'); var d = document.write; d(4); }\n"
            + "  try {\n"
            + "    foo();\n"
            + "  } catch(e) { log('exception occurred'); document.write(7); }\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, getExpectedAlerts());

        assertEquals("7", driver.findElement(By.tagName("body")).getText());
    }

    /**
     * Verifies that calling document.write() after document parsing has finished results in a whole
     * new page being loaded.
     * @throws Exception if an error occurs
     */
    @Test
    public void write_WhenParsingFinished() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + "  function test() { document.write(1); document.write(2); document.close(); }\n"
            + "</script></head>\n"
            + "<body>\n"
            + "  <span id='s' onclick='test()'>click</span>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertEquals("click", driver.findElement(By.tagName("body")).getText());

        driver.findElement(By.id("s")).click();
        assertEquals("12", driver.findElement(By.tagName("body")).getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void writeWithSplitAnchorTag() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body><script>\n"
            + "document.write(\"<a href=\'start.html\");\n"
            + "document.write(\"\'>\");\n"
            + "document.write('click here</a>');\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);

        final List<WebElement> anchors = driver.findElements(By.tagName("a"));
        assertEquals(1, anchors.size());
        assertEquals("http://localhost:" + PORT + "/start.html", anchors.get(0).getAttribute("href"));
        assertEquals("click here", anchors.get(0).getText());
    }

    /**
     * Verifies that calls to document.open() are ignored while the page's HTML is being parsed.
     * @throws Exception if an error occurs
     */
    @Test
    public void open_IgnoredDuringParsing() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body>1<script>document.open();document.write('2');</script>3</body></html>";

        final WebDriver driver = loadPage2(html);
        assertEquals("123", driver.findElement(By.tagName("body")).getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void writeWithSpace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <script>\n"
            + "    document.write('Hello ');\n"
            + "    document.write('World');\n"
            + "  </script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertEquals("Hello World", driver.findElement(By.tagName("body")).getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "foo1", "1", "2", "3", "4", "5", "A", "B", "foo3"})
    public void writeScriptInManyTimes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log('0');\n"
            + "  document.write('<script>log(\"foo1\");</' + 'script>');\n"

            + "  log('1');\n"
            + "  document.write('<script src=\"scriptA.js\"></' + 'script>');\n"
            + "  log('2');\n"

            + "  document.write('<script src=\"scriptB.js\">');\n"
            + "  log('3');\n"
            + "  document.write('<' + '/script>');\n"
            + "  log('4');\n"
            + "  document.write('<script>log(\"foo3\");</' + 'script>');\n"
            + "  log('5');\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        final URL scriptUrlA = new URL(URL_FIRST, "scriptA.js");
        final URL scriptUrlB = new URL(URL_FIRST, "scriptB.js");

        getMockWebConnection().setDefaultResponse(html);
        getMockWebConnection().setResponse(scriptUrlA, "log('A');\n", MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(scriptUrlB, "log('B');\n", MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "foo1", "1", "foo2", "2", "3", "4", "A", "foo3"})
    public void writeScriptPostponed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log('0');\n"
            + "</script>\n"

            + "<script>log(\"foo1\");</script>'\n"

            + "<script>\n"
            + "  log('1');\n"
            + "  document.write('<script>log(\"foo2\");</' + 'script>');\n"
            + "  log('2');\n"
            + "  document.write('<script src=\"scriptA.js\"></' + 'script>');\n"
            + "  log('3');\n"
            + "  document.write('<script>log(\"foo3\");</' + 'script>');\n"
            + "  log('4');\n"
            + "</script>\n"

            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        final URL scriptUrlA = new URL(URL_FIRST, "scriptA.js");

        getMockWebConnection().setDefaultResponse(html);
        getMockWebConnection().setResponse(scriptUrlA, "log('A');\n", MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "A", "1", "foo2", "2", "3", "4", "B", "foo3"})
    public void writeScriptPostponedBeforeWrite() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log('0');\n"
            + "</script>\n"

            + "<script src='scriptA.js'></script>'\n"

            + "<script>\n"
            + "  log('1');\n"
            + "  document.write('<script>log(\"foo2\");</' + 'script>');\n"
            + "  log('2');\n"
            + "  document.write('<script src=\"scriptB.js\"></' + 'script>');\n"
            + "  log('3');\n"
            + "  document.write('<script>log(\"foo3\");</' + 'script>');\n"
            + "  log('4');\n"
            + "</script>\n"

            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        final URL scriptUrlA = new URL(URL_FIRST, "scriptA.js");
        final URL scriptUrlB = new URL(URL_FIRST, "scriptB.js");

        getMockWebConnection().setDefaultResponse(html);
        getMockWebConnection().setResponse(scriptUrlA, "log('A');\n", MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(scriptUrlB, "log('B');\n", MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for bug 1613119.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"scr1", "scr2", "null", "null", "[object HTMLScriptElement]", "[object HTMLScriptElement]"})
    public void writeAddNodesInCorrectPositions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head></head>\n"
            + "<body id=\"theBody\">\n"
            + "<div id='target1'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "document.write(\""
            + "<div>"
            + "  <sc\"+\"ript id='scr1'>document.write('<div id=\\\"div1\\\" />');</s\"+\"cript>"
            + "  <sc\"+\"ript id='scr2'>document.write('<div id=\\\"div2\\\" />');</s\"+\"cript>"
            + "</div>"
            + "\");\n"
            + "let html = \""
            + "<div>"
            + "  <sc\"+\"ript id='scr3'>document.write('<div id=\\\"div3\\\" />');</s\"+\"cript>"
            + "  <sc\"+\"ript id='scr4'>document.write('<div id=\\\"div4\\\" />');</s\"+\"cript>"
            + "</div>"
            + "\";"
            + "document.getElementById('target1').innerHTML = html;\n"
            + "</script>\n"
            + "<script>\n"
            + "function logId(obj) { log(obj != null ? obj.id : 'null'); }\n"
            + "logId(document.getElementById('div1').previousSibling);\n"
            + "logId(document.getElementById('div2').previousSibling);\n"
            + "log(document.getElementById('div3'));\n"
            + "log(document.getElementById('div4'));\n"
            + "log(document.getElementById('scr3'));\n"
            + "log(document.getElementById('scr4'));\n"

            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void aboutURL() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script language='JavaScript'>\n"
            + "w2 = window.open('about:blank', 'AboutBlank');\n"
            + "w2.document.open();\n"
            + "w2.document.write('<html><head><title>hello</title></head><body></body></html>');\n"
            + "w2.document.close();\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.switchTo().window("AboutBlank");
        assertEquals("hello", driver.getTitle());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("§§URL§§")
    public void locationAfterWrite() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><script>\n"
            + "function test() {\n"
            + "  window.document.title += 'abcd';\n"
            + "  document.open();\n"
            + "  document.write("
                    + "'<html><body onload=\"window.document.title += document.location + \\'§\\'\"></body></html>');\n"
            + "  document.close();\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='setTimeout(test, 4);'></body></html>";

        loadPage2(html);
        expandExpectedAlertsVariables(URL_FIRST);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"", "First", "First", "FORM", "true", "true"},
            FF = {"", "First", "FORM", "true", "true", "First"},
            FF_ESR = {"", "First", "FORM", "true", "true", "First"})
    @HtmlUnitNYI(FF = {"", "First", "First", "FORM", "true", "true"},
            FF_ESR = {"", "First", "First", "FORM", "true", "true"})
    public void newElementsAfterWrite() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>"
            + "<head><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "function test() {\n"
            + "  log(document.title);\n"
            + "  document.open();\n"
            + "  document.write('<html><head><title>First</title></head>');\n"
            + "  document.write('<body onload=\"log(document.title)\">');\n"
            + "  document.write('<form name=\"submitForm\" method=\"post\">');\n"
            + "  document.write('</form></body></html>');\n"
            + "  document.close();\n"
            + "  log(document.title);\n"
            + "  log(document.submitForm.tagName);\n"
            + "  log(window.document == document);\n"
            + "  log(document.submitForm == document.getElementsByTagName('form')[0]);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='setTimeout(test, 4);'></body></html>";

        loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * Document.open() removes the event listeners of the document and the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "done"})
    public void openRemovesListenersFrame() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var frame = document.createElement('iframe');\n"
            + "  document.body.appendChild(frame);\n"
            + "  var doc = frame.contentDocument;\n"
            + "  var win = frame.contentWindow;\n"
            + "  doc.addEventListener('custom', function() { log('doc listener'); });\n"
            + "  win.addEventListener('custom', function() { log('win listener'); });\n"
            + "  doc.open();\n"
            + "  doc.write('<html><body><p>written</p></body></html>');\n"
            + "  doc.close();\n"
            + "  log(doc === frame.contentDocument);\n"
            + "  log(win === frame.contentWindow);\n"
            + "  doc.dispatchEvent(new Event('custom'));\n"
            + "  frame.contentWindow.dispatchEvent(new Event('custom'));\n"
            + "  log('done');\n"
            + "}\n"
            + "</script></head><body onload='test()'></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Document.open() removes the event listeners of the document, the window
     * and all nodes of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "done"})
    public void openRemovesListeners() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function test() {\n"
            + "  var doc = document;\n"
            + "  window.name = '';\n"
            + "  doc.addEventListener('custom', function() { window.name += 'doc listener\u00a7'; });\n"
            + "  window.addEventListener('custom', function() { window.name += 'win listener\u00a7'; });\n"
            + "  var div = document.getElementById('d');\n"
            + "  div.addEventListener('custom', function() { window.name += 'div listener\u00a7'; });\n"
            + "  doc.open();\n"
            + "  doc.write('<html><body><p>written</p></body></html>');\n"
            + "  doc.close();\n"
            + "  window.name += (doc === document) + '\u00a7';\n"
            + "  doc.dispatchEvent(new Event('custom'));\n"
            + "  window.dispatchEvent(new Event('custom'));\n"
            + "  div.dispatchEvent(new Event('custom'));\n"
            + "  window.name += 'done\u00a7';\n"
            + "}\n"
            + "</script></head><body onload='setTimeout(test, 10)'><div id='d'></div></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * IE accepts the use of detached functions.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("exception occurred")
    public void write_AssignedToVar() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + "function doTheFoo() {\n"
            + "var d = document.writeln;\n"
            + "try {\n"
            + "  d('foo');\n"
            + "} catch(e) { alert('exception occurred') }\n"
            + "  document.writeln('foo');\n"
            + "}\n"
            + "</script></head><body onload='doTheFoo()'>\n"
            + "<p>hello world</p>\n"
            + "</body></html>";

        loadPageWithAlerts2(html);
    }

    /**
     * An async script written by document.write() does not block the parser.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after-write", "s1 undefined", "s2 undefined", "js"})
    public void writeExternalAsyncScriptFollowedByTwoScripts() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  document.write('<scr' + 'ipt async src=\"script.js\"></scr' + 'ipt>');\n"
            + "  log('after-write');\n"
            + "</script>\n"
            + "<script>log('s1 ' + window.foo);</script>\n"
            + "<script>log('s2 ' + window.foo);</script>\n"
            + "</head>\n"
            + "<body></body></html>";

        getMockWebConnection().setDefaultResponse("log('js'); window.foo = 'Hello'", MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The parser stops after an external script written by document.write(); an inline
     * script written by the same call is executed after the external one.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after-write", "js", "inline Hello"})
    public void writeExternalAndInlineScriptInOneCall() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  document.write('<scr' + 'ipt src=\"script.js\"></scr' + 'ipt>'\n"
            + "      + '<scr' + 'ipt>log(\"inline \" + window.foo);</scr' + 'ipt>');\n"
            + "  log('after-write');\n"
            + "</script>\n"
            + "</head>\n"
            + "<body></body></html>";

        getMockWebConnection().setDefaultResponse("log('js'); window.foo = 'Hello'", MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Content written by an external script (written by document.write()) is inserted
     * before the content written by the script that wrote the external script.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SCRIPT SCRIPT B I")
    public void writeFromWrittenExternalScriptOrder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<div id='d'><script>\n"
            + "  document.write('<scr' + 'ipt src=\"script.js\"></scr' + 'ipt>');\n"
            + "  document.write('<i>i</i>');\n"
            + "</script></div>\n"
            + "<script>\n"
            + "  var tags = [];\n"
            + "  var children = document.getElementById('d').children;\n"
            + "  for (var i = 0; i < children.length; i++) {\n"
            + "    tags.push(children[i].tagName);\n"
            + "  }\n"
            + "  log(tags.join(' '));\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("document.write('<b>b</b>');", MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Calls of document.write() from async external scripts are ignored.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "onload null"})
    public void writeFromAsyncScriptIgnored() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "<script async src='script.js'></script>\n"
            + "</head>\n"
            + "<body onload='log(\"onload \" + document.getElementById(\"w\"))'>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(
                "document.write('<p id=\"w\">written</p>'); log(document.getElementById('w'));",
                MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Calls of document.write() from deferred external scripts are ignored.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "onload null"})
    public void writeFromDeferScriptIgnored() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "<script defer src='script.js'></script>\n"
            + "</head>\n"
            + "<body onload='log(\"onload \" + document.getElementById(\"w\"))'>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(
                "document.write('<p id=\"w\">written</p>'); log(document.getElementById('w'));",
                MimeType.TEXT_JAVASCRIPT);
        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * After the page is loaded, document.write() opens a new document; the written
     * content is parsed directly (not only when calling close()).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLParagraphElement]", "null", "[object HTMLParagraphElement]"})
    public void writeAfterLoadElementsAvailableBeforeClose() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    document.write('<p id=\"w\">written</p>');\n"
            + "    log(document.getElementById('w'));\n"
            + "    log(document.getElementById('old'));\n"
            + "    document.close();\n"
            + "    log(document.getElementById('w'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "<p id='old'>old</p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLBodyElement]", "0"})
    public void openCloseWithoutWrite() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    document.open();\n"
            + "    document.close();\n"
            + "    log(document.body);\n"
            + "    log(document.body.childNodes.length);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "<p id='old'>old</p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLParagraphElement]", "<p id=\"p\">x</p>"})
    public void writeIntoIframeElementsAvailableBeforeClose() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    var frame = document.createElement('iframe');\n"
            + "    document.body.appendChild(frame);\n"
            + "    var doc = frame.contentDocument;\n"
            + "    doc.open();\n"
            + "    doc.write('<p id=\"p\">x</p>');\n"
            + "    log(doc.getElementById('p'));\n"
            + "    doc.close();\n"
            + "    log(doc.body.innerHTML);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Document.close() is ignored while the page is parsed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLElement]", "[object HTMLParagraphElement]"})
    public void closeIgnoredDuringParsing() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  document.write('<b id=\"b\">b</b>');\n"
            + "  document.close();\n"
            + "  log(document.getElementById('b'));\n"
            + "</script>\n"
            + "<p id='p'>p</p>\n"
            + "<script>log(document.getElementById('p'));</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"ab1nullundefinedtrue", "2"})
    public void writeManyArguments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<span id='s'><script>document.write('a', 'b', 1, null, undefined, true);</script></span>\n"
            + "<script>\n"
            + "  var s = document.getElementById('s');\n"
            + "  log(s.lastChild.data);\n"
            + "  log(s.childNodes.length);\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SCRIPT", "1"})
    public void writeNoArguments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<span id='s'><script>document.write(); document.writeln;</script></span>\n"
            + "<script>\n"
            + "  var s = document.getElementById('s');\n"
            + "  log(s.lastChild.nodeName);\n"
            + "  log(s.childNodes.length);\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"\"ab\\n\"", "2"})
    public void writelnManyArguments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<span id='s'><script>document.writeln('a', 'b');</script></span>\n"
            + "<script>\n"
            + "  var s = document.getElementById('s');\n"
            + "  log(JSON.stringify(s.lastChild.data));\n"
            + "  log(s.childNodes.length);\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLElement]")
    public void writeObjectWithToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  document.write({ toString: function() { return '<b id=\"b\">b</b>'; } });\n"
            + "</script>\n"
            + "<script>log(document.getElementById('b'));</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function", "InvalidStateError"})
    public void writeXmlDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  var doc = document.implementation.createDocument(null, 'root', null);\n"
            + "  log(typeof doc.write);\n"
            + "  try {\n"
            + "    doc.write('<b>b</b>');\n"
            + "  } catch(e) { log(e.name); }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLParagraphElement]", "3", "#comment"})
    public void writeCommentInManyCalls() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<div id='d'><script>\n"
            + "  document.write('<!-- ');\n"
            + "  document.write('x -->');\n"
            + "  document.write('<p id=\"p\">t</p>');\n"
            + "</script></div>\n"
            + "<script>\n"
            + "  var d = document.getElementById('d');\n"
            + "  log(document.getElementById('p'));\n"
            + "  log(d.childNodes.length);\n"
            + "  log(d.childNodes[1].nodeName);\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 < 2 and 3 > 2", "2"})
    public void writeLessThanInText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<span id='s'><script>\n"
            + "  document.write('1 < 2');\n"
            + "  document.write(' and 3 > 2');\n"
            + "</script></span>\n"
            + "<script>\n"
            + "  var s = document.getElementById('s');\n"
            + "  log(s.lastChild.data);\n"
            + "  log(s.childNodes.length);\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inner", "after", "[object HTMLElement]"})
    public void writeFromWrittenInlineScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  document.write('<scr' + 'ipt>document.write(\"<b id=n>n</b>\"); log(\"inner\");</scr' + 'ipt>');\n"
            + "  log('after');\n"
            + "</script>\n"
            + "<script>log(document.getElementById('n'));</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * Document.open() is ignored while the page is parsed but returns the document.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "1", "[object HTMLParagraphElement]"})
    public void openDuringParsingReturnsDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<p id='p1'>1</p>\n"
            + "<script>\n"
            + "  log(document.open() === document);\n"
            + "  log(document.getElementById('p1').textContent);\n"
            + "</script>\n"
            + "<p id='p2'>2</p>\n"
            + "<script>log(document.getElementById('p2'));</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * After the page is loaded, all the content written before document.close() ends up
     * in the new document - also if the document is accessed in between.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLParagraphElement]", "ab"})
    public void writeAfterLoadInterleavedWithDomAccess() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    document.write('<p id=\"a\">a</p>');\n"
            + "    log(document.getElementById('a'));\n"
            + "    document.write('<p id=\"b\">b</p>');\n"
            + "    document.close();\n"
            + "    log(document.body.textContent);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "<p id='old'>old</p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError")
    public void writelnXmlDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  var doc = document.implementation.createDocument(null, 'root', null);\n"
            + "  try {\n"
            + "    doc.writeln('<b>b</b>');\n"
            + "    log('done');\n"
            + "  } catch(e) { log(e.name); }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError")
    public void openXmlDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  var doc = document.implementation.createDocument(null, 'root', null);\n"
            + "  try {\n"
            + "    doc.open();\n"
            + "    log('done');\n"
            + "  } catch(e) { log(e.name); }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError")
    public void closeXmlDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  var doc = document.implementation.createDocument(null, 'root', null);\n"
            + "  try {\n"
            + "    doc.close();\n"
            + "    log('done');\n"
            + "  } catch(e) { log(e.name); }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "false", "false"})
    public void dynamicMarkupInsertionFunctionsDefinedAtDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  log(Document.prototype.hasOwnProperty('write'));\n"
            + "  log(Document.prototype.hasOwnProperty('close'));\n"
            + "  log(HTMLDocument.prototype.hasOwnProperty('open'));\n"
            + "  log(HTMLDocument.prototype.hasOwnProperty('writeln'));\n"
            + "</script>\n"
            + "</head>\n"
            + "<body></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * Document.open() called with three arguments works like window.open().
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "myWin"})
    public void openWithThreeArgumentsOpensWindow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    var w = document.open('', 'myWin', '');\n"
            + "    log(w === document);\n"
            + "    log(w.name);\n"
            + "    w.close();\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<button id='b' onclick='test()'>open</button>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The content of a textarea is raw text, also if written by many calls.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<b>x</b>")
    public void writeTextareaInManyCalls() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  document.write('<textarea id=\"t\">');\n"
            + "  document.write('<b>x</b>');\n"
            + "  document.write('</textarea>');\n"
            + "  log(document.getElementById('t').value);\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * The content of a style is raw text, also if written by many calls.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("p { color: red; }")
    public void writeStyleInManyCalls() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  document.write('<style id=\"s\">');\n"
            + "  document.write('p { color: red; }');\n"
            + "  document.write('</style>');\n"
            + "  log(document.getElementById('s').textContent);\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * The written script is executed when the end tag is complete.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2"})
    public void writeScriptEndTagInManyCalls() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  document.write('<scr' + 'ipt>log(1);</scr');\n"
            + "  document.write('ipt>');\n"
            + "  log(2);\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * Incomplete markup written by a script is continued by the content of the document.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLSpanElement]")
    public void writeIncompleteTagContinuedByDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>document.write('<span');</script> id='s'>x</span>\n"
            + "<script>log(document.getElementById('s'));</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * An element written by a script contains the following content of the document.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement]", "abc"})
    public void writeUnclosedElementContainsDocumentContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  document.write('<div id=\"x\">');\n"
            + "  log(document.getElementById('x'));\n"
            + "</script>abc</div>\n"
            + "<script>log(document.getElementById('x').textContent);</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(driver, getExpectedAlerts());
    }

    /**
     * Document.open() keeps the document object.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "[object HTMLParagraphElement]", "null"})
    public void openKeepsDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    var d = document;\n"
            + "    document.open();\n"
            + "    document.write('<p id=\"n\">n</p>');\n"
            + "    log(d === document);\n"
            + "    log(d.getElementById('n'));\n"
            + "    log(d.getElementById('old'));\n"
            + "    document.close();\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "<p id='old'>old</p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Document.open() keeps the window (and the global variables).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string", "string"})
    public void openKeepsGlobals() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    window.myGlobal = 'global';\n"
            + "    document.open();\n"
            + "    document.write('<scr' + 'ipt>log(typeof myGlobal);</scr' + 'ipt>');\n"
            + "    document.close();\n"
            + "    log(typeof myGlobal);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "<p id='old'>old</p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Without document.close() the document stays in state loading.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"loading", "loading"})
    public void writeWithoutCloseStaysLoading() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    document.write('<p>x</p>');\n"
            + "    log(document.readyState);\n"
            + "    setTimeout(function() { log(document.readyState); }, 10);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "<p id='old'>old</p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Document.close() ends the document; the load event is fired.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"before close", "onload", "after close", "complete"},
            FF = {"before close", "after close", "interactive", "onload"},
            FF_ESR = {"before close", "after close", "interactive", "onload"})
    @HtmlUnitNYI(FF = {"before close", "onload", "after close", "complete"},
            FF_ESR = {"before close", "onload", "after close", "complete"})
    public void closeFiresLoad() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    document.open();\n"
            + "    document.write('<body onload=\"log(\\'onload\\')\">');\n"
            + "    log('before close');\n"
            + "    document.close();\n"
            + "    log('after close');\n"
            + "    log(document.readyState);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='setTimeout(test, 4);'>\n"
            + "<p id='old'>old</p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The document element is replaced (by an adopted clone) after write() and before close();
     * the parser finishes the old (detached) tree, the body of the new document element
     * has to stay (html2canvas does this).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "BODY", "d", "HEAD,#text,BODY", "c"})
    public void replaceDocumentElementBeforeClose() throws Exception {
        replaceDocumentElementBeforeClose("<!DOCTYPE html><html></html>");
    }

    /**
     * The document element is replaced after write() and before close(); the written html
     * is incomplete.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "BODY", "d", "HEAD,#text,BODY", "c"})
    public void replaceDocumentElementBeforeCloseIncomplete() throws Exception {
        replaceDocumentElementBeforeClose("<html>");
    }

    /**
     * The body is replaced after write() and before close().
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "x", "HEAD,BODY"})
    public void replaceBodyBeforeClose() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<iframe id='f'></iframe>\n"
            + "<script>\n"
            + "  var d = document.getElementById('f').contentWindow.document;\n"
            + "  d.open();\n"
            + "  d.write('<!DOCTYPE html><html><body></body></html>');\n"
            + "  var body = d.createElement('body');\n"
            + "  body.id = 'x';\n"
            + "  d.documentElement.replaceChild(body, d.body);\n"
            + "  d.close();\n"
            + "  log(d.body === body);\n"
            + "  log(d.body.id);\n"
            + "  log([].map.call(d.documentElement.childNodes, function(n) { return n.nodeName; }).join());\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Open(), write() of an empty html element and close() create head and body.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<html><head></head><body></body></html>", "BODY"})
    public void openWriteEmptyHtmlClose() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<iframe id='f'></iframe>\n"
            + "<script>\n"
            + "  var d = document.getElementById('f').contentWindow.document;\n"
            + "  d.open();\n"
            + "  d.write('<!DOCTYPE html><html></html>');\n"
            + "  d.close();\n"
            + "  log(d.documentElement.outerHTML);\n"
            + "  log(d.body.nodeName);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void replaceDocumentElementBeforeClose(final String written) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html class='c'><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<div id='d'>HelloWorld</div>\n"
            + "<iframe id='f'></iframe>\n"
            + "<script>\n"
            + "  var d = document.getElementById('f').contentWindow.document;\n"
            + "  d.open();\n"
            + "  d.write('" + written + "');\n"
            + "  var clone = d.adoptNode(document.documentElement.cloneNode(true));\n"
            + "  d.replaceChild(clone, d.documentElement);\n"
            + "  d.close();\n"
            + "  log(d.documentElement === clone);\n"
            + "  log(d.body.nodeName);\n"
            + "  log(d.body.firstElementChild.id);\n"
            + "  log([].map.call(clone.childNodes, function(n) { return n.nodeName; }).join());\n"
            + "  log(d.documentElement.className);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Inline scripts (with html comments) write a part of the page that is not closed;
     * every script has to be executed only once (issue #698).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "external", "second", "written", "main"})
    public void writeUnclosedPartsFromManyScripts() throws Exception {
        final String html = "<html dir='ltr'>\n"
            + "<script language='javascript'>\n"
            + "<!--\n"
            + LOG_TITLE_FUNCTION
            + "log('first');\n"
            + "// <head><script src='ext.js'></script></head><body><div id='outer'>\n"
            + "document.write(unescape('%3Chead%3E%3Cscript%20src=%22ext.js%22%3E%3C/script%3E%3C/head%3E'\n"
            + "    + '%3Cbody%3E%3Cdiv%20id=%22outer%22%3E'));\n"
            + "//-->\n"
            + "</script>\n"
            + "<div id='main'>\n"
            + "<script language='javascript'>\n"
            + "<!--\n"
            + "log('second');\n"
            + "// <p id='written'>text</p>\n"
            + "document.write(unescape('%3Cp%20id=%22written%22%3Etext%3C/p%3E'));\n"
            + "//-->\n"
            + "</script>\n"
            + "</div>\n"
            + "<script>\n"
            + "  log(document.querySelector('#outer #main #written').id);\n"
            + "  log(document.getElementById('written').parentNode.id);\n"
            + "</script>\n"
            + "</html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "ext.js"), "log('external');", MimeType.TEXT_JAVASCRIPT);
        loadPageVerifyTitle2(html);
    }
}
