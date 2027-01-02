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
package org.htmlunit.html;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.ByteOrderMark;
import org.htmlunit.HttpHeader;
import org.htmlunit.MockWebConnection;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.WebRequest;
import org.htmlunit.http.HttpStatus;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link HtmlScript}, but as WebDriverTestCase.
 *
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Daniel Wagner-Hall
 * @author Frank Danek
 * @author Vidya m
 */
public class HtmlScript2Test extends WebDriverTestCase {

    private static final String AUTHORIZATION = "Bearer secret";

    private int uniqueId_;

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("myValue")
    public void insertBefore() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var script = document.createElement('script');\n"
            + "    script.text = \"foo = 'myValue';\";\n"
            + "    document.body.insertBefore(script, document.body.firstChild);\n"
            + "    log(foo);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"created", "hello", "replaced"})
    public void addedFromDocumentFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<span id='A'></span>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var text = '<script>log(\"hello\");</sc' + 'ript>';\n"
            + "var element = document.getElementById('A');\n"
            + "try {\n"
            + "  var range = element.ownerDocument.createRange();\n"
            + "  range.selectNode(element);\n"
            + "  var fragment = range.createContextualFragment(text);\n"
            + "  log('created');\n"
            + "  element.parentNode.replaceChild(fragment, element);\n"
            + "  log('replaced');\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLScriptElement]")
    public void simpleScriptable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('myId'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "  <script id='myId'></script>\n"
            + "</body></html>";

        final WebDriver driver = loadPageVerifyTitle2(html);
        assertEquals("script", driver.findElement(By.id("myId")).getTagName());
    }

    /**
     * @throws Exception If the test fails
     */
    @Test
    @Alerts("Hello")
    public void type_case_sensitivity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <script type='text/JavaScript'>\n"
            + LOG_TITLE_FUNCTION
            + "    log('Hello');\n"
            + "  </script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * See https://developer.mozilla.org/en-US/docs/Web/HTTP/Basics_of_HTTP/MIME_types#JavaScript_types.
     * @throws Exception If the test fails
     */
    @Test
    @Alerts({"1", "2", "3", "4", "5", "6", "7", "8", "9", "A", "B", "C", "D", "E", "F", "G"})
    public void typeValues() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <script type='application/javascript'>log('1');</script>\n"
            + "  <script type='application/ecmascript'>log('2');</script>\n"
            + "  <script type='application/x-ecmascript'>log('3');</script>\n"
            + "  <script type='application/x-javascript'>log('4');</script>\n"
            + "  <script type='text/javascript'>log('5');</script>\n"
            + "  <script type='text/ecmascript'>log('6');</script>\n"
            + "  <script type='text/javascript1.0'>log('7');</script>\n"
            + "  <script type='text/javascript1.1'>log('8');</script>\n"
            + "  <script type='text/javascript1.2'>log('9');</script>\n"
            + "  <script type='text/javascript1.3'>log('A');</script>\n"
            + "  <script type='text/javascript1.4'>log('B');</script>\n"
            + "  <script type='text/javascript1.5'>log('C');</script>\n"
            + "  <script type='text/jscript'>log('D');</script>\n"
            + "  <script type='text/livescript'>log('E');</script>\n"
            + "  <script type='text/x-ecmascript'>log('F');</script>\n"
            + "  <script type='text/x-javascript'>log('G');</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception If the test fails
     */
    @Test
    @Alerts({"1", "5", "7"})
    public void type_language() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <script>\n"
            + "    log('1');\n"
            + "  </script>\n"
            + "  <script language='anything'>\n"
            + "    log('2');\n"
            + "  </script>\n"
            + "  <script type='anything'>\n"
            + "    log('3');\n"
            + "  </script>\n"
            + "  <script language='anything' type='anything'>\n"
            + "    log('4');\n"
            + "  </script>\n"
            + "  <script language='anything' type='text/javascript'>\n"
            + "    log('5');\n"
            + "  </script>\n"
            + "  <script language='javascript' type='anything'>\n"
            + "    log('6');\n"
            + "  </script>\n"
            + "  <script language='javascript'>\n"
            + "    log('7');\n"
            + "  </script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that a script element is not run when it is cloned.
     * See bug #469.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("a")
    public void scriptIsNotRunWhenCloned() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body onload='document.body.cloneNode(true)'>\n"
            + "<script>log('a')</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"deferred", "start", "dcl listener added", "end", "dcLoaded", "onload"})
    public void deferInline() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "  </script>\n"
            + "  <script defer>log('deferred')</script>\n"
            + "  <script>log('start')</script>"
            + "  <script>\n"
            + "    document.addEventListener('DOMContentLoaded', function(event) { log('dcLoaded') });\n"
            + "    log('dcl listener added')</script>"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='log(\"onload\")'>\n"
            + "</body>\n"
            + "<script>log('end')</script>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"start", "dcl listener added", "end", "deferred-1", "deferred-2", "deferred-3", "dcLoaded", "onload"})
    public void deferExternal() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "  </script>\n"
            + "  <script defer src='script1.js'></script>\n"
            + "  <script>log('start')</script>"
            + "  <script>\n"
            + "    document.addEventListener('DOMContentLoaded', function(event) { log('dcLoaded') });\n"
            + "    log('dcl listener added')</script>"
            + "  </script>\n"
            + "  <script defer src='script2.js'></script>\n"
            + "</head>\n"
            + "<body onload='log(\"onload\")'>\n"
            + "  <div id='abc'>Test</div>\n"
            + "</body>\n"
            + "<script defer src='script3.js'></script>\n"
            + "<script>log('end')</script>\n"
            + "</html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "script1.js"), "log('deferred-1');");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script2.js"), "log('deferred-2');");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script3.js"), "log('deferred-3');");

        loadPageVerifyTitle2(html);
    }


    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"dcl listener added", "head-end", "end",
                       "deferred-2", "deferred-1", "deferred-3", "dcLoaded", "onload"},
            CHROME = {"dcl listener added", "head-end", "end",
                      "deferred-1", "deferred-3", "dcLoaded", "deferred-2", "onload"},
            EDGE = {"dcl listener added", "head-end", "end",
                    "deferred-1", "deferred-3", "dcLoaded", "deferred-2", "onload"})
    @HtmlUnitNYI(CHROME = {"dcl listener added", "deferred-2", "head-end", "end",
                           "deferred-1", "deferred-3", "dcLoaded", "onload"},
            EDGE = {"dcl listener added", "deferred-2", "head-end", "end",
                    "deferred-1", "deferred-3", "dcLoaded", "onload"},
            FF = {"dcl listener added", "deferred-2", "head-end", "end",
                  "deferred-1", "deferred-3", "dcLoaded", "onload"},
            FF_ESR = {"dcl listener added", "deferred-2", "head-end", "end",
                      "deferred-1", "deferred-3", "dcLoaded", "onload"})
    public void deferDynamicExternal() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    document.addEventListener('DOMContentLoaded', function(event) { log('dcLoaded') });\n"
            + "    log('dcl listener added')</script>"
            + "  </script>\n"
            + "  <script defer src='script1.js'></script>\n"
            + "  <script>\n"
            + "    head = document.getElementsByTagName('head')[0];\n"

            + "    script = document.createElement('script');\n"
            + "    script.setAttribute('defer', 'defer');\n"
            + "    script.setAttribute('src', 'script2.js');\n"
            + "    head.appendChild(script);\n"
            + "  </script>\n"
            + "  <script defer src='script3.js'></script>\n"
            + "  <script>log('head-end')</script>\n"
            + "</head>\n"
            + "<body onload='log(\"onload\")'>\n"
            + "  <div id='abc'>Test</div>\n"
            + "</body>\n"
            + "<script>log('end')</script>\n"
            + "</html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "script1.js"), "log('deferred-1');");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script2.js"), "log('deferred-2');");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script3.js"), "log('deferred-3');");

        loadPageVerifyTitle2(html);
    }

    /**
     * The defer attribute has no effect for scripts inserted by javascript after the page was loaded.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"end", "onload", "script1", "script2"})
    public void deferDynamicAfterLoad() throws Exception {
        deferDynamic("window.addEventListener('load', function() {\n"
                + "  log('onload');\n"
                + "  addScript('script1.js', true);\n"
                + "  addScript('script2.js', false);\n"
                + "});\n");
    }

    /**
     * The defer attribute has no effect for scripts inserted by javascript from a timer.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"end", "onload", "timeout", "script1"})
    public void deferDynamicFromTimeout() throws Exception {
        deferDynamic("window.addEventListener('load', function() {\n"
                + "  log('onload');\n"
                + "  setTimeout(function() {\n"
                + "    log('timeout');\n"
                + "    addScript('script1.js', true);\n"
                + "  }, 10);\n"
                + "});\n");
    }

    /**
     * Scripts from createContextualFragment() are not parser-inserted; the defer
     * attribute has no effect.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"end", "onload", "script1"})
    public void deferDynamicContextualFragment() throws Exception {
        deferDynamic("window.addEventListener('load', function() {\n"
                + "  log('onload');\n"
                + "  var range = document.createRange();\n"
                + "  range.selectNode(document.body);\n"
                + "  var frag = range.createContextualFragment("
                + "\"<script defer src='script1.js'><\\/script>\");\n"
                + "  document.body.appendChild(frag);\n"
                + "});\n");
    }

    /**
     * Scripts written by document.write() during parsing are parser-inserted; the defer
     * attribute is respected.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"written", "end", "script1", "dcLoaded", "onload"})
    public void deferDocumentWrite() throws Exception {
        deferDynamic("document.addEventListener('DOMContentLoaded', function() { log('dcLoaded'); });\n"
                + "window.addEventListener('load', function() { log('onload'); });\n"
                + "document.write(\"<script defer src='script1.js'><\\/script>\");\n"
                + "log('written');\n");
    }

    private void deferDynamic(final String js) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "    function addScript(src, defer) {\n"
            + "      var script = document.createElement('script');\n"
            + "      if (defer) script.defer = true;\n"
            + "      script.src = src;\n"
            + "      document.head.appendChild(script);\n"
            + "    }\n"
            + js
            + "  </script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <script>log('end')</script>\n"
            + "</body>\n"
            + "</html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "script1.js"), "log('script1');");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script2.js"), "log('script2');");

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"end", "s0 6", "5", "deferred-1", "deferred-2", "deferred-3", "onload"})
    public void deferRemovesScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "  </script>\n"
            + "  <script defer id='s0' src='script0.js'></script>\n"
            + "  <script defer id='s1' src='script1.js'></script>\n"
            + "  <script defer id='s2' src='script2.js'></script>\n"
            + "  <script defer id='s3' src='script3.js'></script>\n"
            + "</head>\n"
            + "<body onload='log(\"onload\")'>\n"
            + "</body>\n"
            + "<script>log('end')</script>\n"
            + "</html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "script0.js"),
                "log('s0 ' + document.getElementsByTagName('script').length);\n"
                + "var scr = document.getElementById('s3');\n"
                + "scr.parentNode.removeChild(scr);\n"
                + " log(document.getElementsByTagName('script').length);\n");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script1.js"), "log('deferred-1');");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script2.js"), "log('deferred-2');");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script3.js"), "log('deferred-3');");

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for replaceChild.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void appendChild_newIdAndScriptAddedInOnce() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div1 = document.createElement('div');\n"
            + "  div1.id = 'div1';\n"
            + "  var script = document.createElement('script');\n"
            + "  script.text = 'log(document.getElementById(\"div1\") == null)';\n"
            + "  div1.appendChild(script);\n"
            + "  document.body.appendChild(div1);\n"
            + "  log(document.getElementById('div1') == null);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "2"})
    public void executesMultipleTextNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var script = document.createElement('script');\n"
            + "  try {\n"
            + "    script.appendChild(document.createTextNode('log(\"1\");'));\n"
            + "    script.appendChild(document.createTextNode('log(\"2\");'));\n"
            + "  } catch(e) {\n"
            + "    script.text = 'log(\"1\");log(\"2\");';\n"
            + "  }\n"
            + "  document.body.appendChild(script);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("var x=1;x=2;")
    public void getTextMultipleTextNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var script = document.createElement('script');\n"
            + "  try {\n"
            + "  script.appendChild(document.createTextNode('var x=1;'));\n;\n"
            + "  script.appendChild(document.createTextNode('x=2;'));\n;\n"
            + "  } catch(e) {\n"
            + "    script.text = 'var x=1;x=2;';\n;\n"
            + "  }\n"
            + "  document.body.appendChild(script);\n"
            + "  log(script.text);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("3")
    public void setTextMultipleTextNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var script = document.createElement('script');\n"
            + "    script.appendChild(document.createTextNode('log(\"1\");'));\n"
            + "    script.appendChild(document.createTextNode('log(\"2\");'));\n"
            + "    script.text = 'log(\"3\");';\n"
            + "    document.body.appendChild(script);\n"
            + "  } catch(e) {logEx(e);}\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that setting a script's <tt>src</tt> attribute behaves correctly.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "2", "3"})
    public void settingSrcAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "    </script>\n"
            + "    <script id='a'></script>\n"
            + "    <script id='b'>log('1');</script>\n"
            + "    <script id='c' src='script2.js'></script>\n"
            + "    <script>\n"
            + "      function test() {\n"
            + "        document.getElementById('a').src = 'script3.js';\n"
            + "        document.getElementById('b').src = 'script4.js';\n"
            + "        document.getElementById('c').src = 'script5.js';\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "      test\n"
            + "  </body>\n"
            + "</html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "script2.js"), "log(2);");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script3.js"), "log(3);");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script4.js"), "log(4);");
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script5.js"), "log(5);");

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"s-x", "z"})
    public void addEventListener_load() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s1 = document.createElement('script');\n"
            + "    s1.text = 'log(\"s-x\")';\n"
            + "    s1.addEventListener('load', function() {log('x')}, false);\n"
            + "    document.body.insertBefore(s1, document.body.firstChild);\n"
            + "    \n"
            + "    var s2 = document.createElement('script');\n"
            + "    s2.src = '//:';\n"
            + "    s2.addEventListener('load', function() {log('y')}, false);\n"
            + "    document.body.insertBefore(s2, document.body.firstChild);\n"
            + "    \n"
            + "    var s3 = document.createElement('script');\n"
            + "    s3.src = 'script.js';\n"
            + "    s3.addEventListener('load', function() {log('z')}, false);\n"
            + "    document.body.insertBefore(s3, document.body.firstChild);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse("", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("load")
    public void addEventListener_NoContent() throws Exception {
        addEventListener(HttpStatus.NO_CONTENT_204);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_BadRequest() throws Exception {
        addEventListener(HttpStatus.BAD_REQUEST_400);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_Forbidden() throws Exception {
        addEventListener(HttpStatus.FORBIDDEN_403);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_NotFound() throws Exception {
        addEventListener(HttpStatus.NOT_FOUND_404);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_MethodNotAllowed() throws Exception {
        addEventListener(HttpStatus.METHOD_NOT_ALLOWED_405);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_NotAcceptable() throws Exception {
        addEventListener(HttpStatus.NOT_ACCEPTABLE_406);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_ProxyAuthRequired() throws Exception {
        addEventListener(HttpStatus.PROXY_AUTHENTICATION_REQUIRED_407);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_RequestTimeout() throws Exception {
        addEventListener(HttpStatus.REQUEST_TIMEOUT_408);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_Conflict() throws Exception {
        addEventListener(HttpStatus.CONFLICT_409);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_Gone() throws Exception {
        addEventListener(HttpStatus.GONE_410);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_LengthRequired() throws Exception {
        addEventListener(HttpStatus.LENGTH_REQUIRED_411);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_PreconditionFailed() throws Exception {
        addEventListener(HttpStatus.PRECONDITION_FAILED_412);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_PayloadTooLarge() throws Exception {
        addEventListener(HttpStatus.PAYLOAD_TOO_LARGE_413);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_UriTooLong() throws Exception {
        addEventListener(HttpStatus.URI_TOO_LONG_414);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_UnsupportedMediaType() throws Exception {
        addEventListener(HttpStatus.UNSUPPORTED_MEDIA_TYPE_415);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_RangeNotSatisfiable() throws Exception {
        addEventListener(HttpStatus.RANGE_NOT_SATISFIABLE_416);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_ExpectationFailed() throws Exception {
        addEventListener(HttpStatus.EXPECTATION_FAILED_417);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_ImaTeapot() throws Exception {
        addEventListener(HttpStatus.IM_A_TEAPOT_418);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_EnhanceYourCalm() throws Exception {
        addEventListener(HttpStatus.ENHANCE_YOUR_CALM_420);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_MisdirectedRequest() throws Exception {
        addEventListener(HttpStatus.MISDIRECTED_REQUEST_421);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_UnprocessableEntity() throws Exception {
        addEventListener(HttpStatus.UNPROCESSABLE_ENTITY_422);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_Locked() throws Exception {
        addEventListener(HttpStatus.LOCKED_423);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_FailedDependency() throws Exception {
        addEventListener(HttpStatus.FAILED_DEPENDENCY_424);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_UpgradeRequired() throws Exception {
        addEventListener(HttpStatus.UPGRADE_REQUIRED_426);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_PreconditionRequired() throws Exception {
        addEventListener(HttpStatus.PRECONDITION_REQUIRED_428);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_TooManyRedirects() throws Exception {
        addEventListener(HttpStatus.TOO_MANY_REQUESTS_429);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_RequestHeaderFieldsTooLarge() throws Exception {
        addEventListener(HttpStatus.REQUEST_HEADER_FIELDS_TOO_LARGE_431);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_UnavailableForLegalReasons() throws Exception {
        addEventListener(HttpStatus.UNAVAILABLE_FOR_LEGAL_REASONS_451);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_InternalServerError() throws Exception {
        addEventListener(HttpStatus.INTERNAL_SERVER_ERROR_500);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_NotImplemented() throws Exception {
        addEventListener(HttpStatus.NOT_IMPLEMENTED_501);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_BadGateway() throws Exception {
        addEventListener(HttpStatus.BAD_GATEWAY_502);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_ServiceUnavailable() throws Exception {
        addEventListener(HttpStatus.SERVICE_UNAVAILABLE_503);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_GatewayTimeout() throws Exception {
        addEventListener(HttpStatus.GATEWAY_TIMEOUT_504);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_HttpVersionNotSupported() throws Exception {
        addEventListener(HttpStatus.HTTP_VERSION_NOT_SUPPORTED_505);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_InsufficientStrorage() throws Exception {
        addEventListener(HttpStatus.INSUFFICIENT_STORAGE_507);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_LoopDetected() throws Exception {
        addEventListener(HttpStatus.LOOP_DETECTED_508);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_NotExtended() throws Exception {
        addEventListener(HttpStatus.NOT_EXTENDED_510);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("error [object HTMLScriptElement]")
    public void addEventListener_NetworkAuthenticationRequired() throws Exception {
        addEventListener(HttpStatus.NETWORK_AUTHENTICATION_REQUIRED_511);
    }

    private void addEventListener(final int statusCode) throws Exception {
        // use always a different url to avoid caching effects
        final URL scriptUrl = new URL(URL_SECOND, System.currentTimeMillis() + ".js");

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s1 = document.createElement('script');\n"
            + "    s1.src = '" + scriptUrl + "';\n"
            + "    s1.addEventListener('load', function() { log('load'); }, false);\n"
            + "    s1.addEventListener('error', function(event) { log(event.type + ' ' + event.target); }, false);\n"
            + "    document.body.insertBefore(s1, document.body.firstChild);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body>\n"
            + "</html>";

        getMockWebConnection().setResponse(scriptUrl, (String) null,
                statusCode, "test", MimeType.TEXT_JAVASCRIPT, null);
        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for bug #1267.
     * @throws Exception if an error occurs
     */
    @Test
    public void badSrcUrl() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script src='http://'>log(1)</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that the weird script src attribute used by the jQuery JavaScript library is
     * ignored silently (bug #455).
     * @throws Exception if the test fails
     */
    @Test
    public void invalidJQuerySrcAttribute() throws Exception {
        loadPage2(DOCTYPE_HTML + "<html><body><script src='//:'></script></body></html>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"loaded", "§§URL§§abcd"})
    public void lineBreaksInUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  </script>\n"
            + "  <script id='myScript' src='" + URL_SECOND + "a\rb\nc\r\nd'></script>\n"
            + "</head>\n"
            + "<body onload='log(document.getElementById(\"myScript\").src);'>Test</body>\n"
            + "</html>";

        getMockWebConnection().setResponse(new URL(URL_SECOND, "abcd"), "log('loaded')");
        expandExpectedAlertsVariables(URL_SECOND);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"\u0623\u0647\u0644\u0627\u064b\u0623\u0647\u0644\u0627"
            + "\u064b\u0623\u0647\u0644\u0627\u064b\u0623\u0647\u0644\u0627\u064b", "§§URL§§"})
    public void incorrectCharset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  </script>\n"
            + "  <script id='myScript' src='" + URL_SECOND + "' charset='" + ISO_8859_1 + "'></script>\n"
            + "</head>\n"
            + "<body onload='log(document.getElementById(\"myScript\").src);'></body>\n"
            + "</html>";

        final String script = new String(ByteOrderMark.UTF_8.getBytes(), UTF_8)
                + "log('" + "\u0623\u0647\u0644\u0627\u064b\u0623\u0647\u0644\u0627"
                            + "\u064b\u0623\u0647\u0644\u0627\u064b\u0623\u0647\u0644\u0627\u064b" + "');";
        getMockWebConnection().setResponse(URL_SECOND, script, MimeType.TEXT_JAVASCRIPT, UTF_8);
        expandExpectedAlertsVariables(URL_SECOND);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"onLoad", "body onLoad"})
    public void onLoad() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "simple.js"), "");
        onLoadOnError("src='simple.js' type='text/javascript'");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"onLoad", "body onLoad"})
    public void onLoadTypeWhitespace() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "simple.js"), "");
        onLoadOnError("src='simple.js' type='\t  text/javascript     '");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"onError", "body onLoad"})
    public void onError() throws Exception {
        onLoadOnError("src='unknown.js' type='text/javascript'");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"onError", "body onLoad"})
    public void onLoadOnErrorWithoutType() throws Exception {
        onLoadOnError("src='unknown.js'");
    }

    private void onLoadOnError(final String attribs) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "  </script>\n"
                + "  <script " + attribs
                        + " onload='log(\"onLoad\")' onerror='log(\"onError\")'></script>\n"
                + "</head>\n"
                + "<body onload='log(\"body onLoad\")'>\n"
                + "</body>\n"
                + "</html>";
        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"from script", "onLoad [object Event]"})
    public void onLoadDynamic() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "simple.js"), "log('from script');");
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var dynScript = document.createElement('script');\n"
                + "      dynScript.type = 'text/javascript';\n"
                + "      dynScript.onload = function (e) { log(\"onLoad \" + e) };\n"
                + "      document.head.appendChild(dynScript);\n"
                + "      dynScript.src = 'simple.js';"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'></body>\n"
                + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("[object HTMLScriptElement]")
    public void currentScriptInline() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <script id='tester'>\n"
                + LOG_TITLE_FUNCTION
                + "    log(document.currentScript);\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body>\n"
                + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("null")
    public void currentScriptFunction() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <script id='tester'>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      log(document.currentScript);\n"
                + "  }\n"
                + "</script>\n"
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
    @Alerts("[object HTMLScriptElement]")
    public void currentScriptExternal() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "simple.js"), "log(document.currentScript);");
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "  </script>\n"
                + "  <script id='tester' src='simple.js' type='text/javascript'></script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body>\n"
                + "</html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 "
            + "21 22 23 24 25 26 27 28 29 30 31 32 33 34 35 36 37 38 39")
    public void scriptExecutionOrder() throws Exception {
        final StringBuilder html = new StringBuilder();
        html.append(DOCTYPE_HTML + "<html>\n<head>\n");
        int i = 0;
        for ( ; i < 20; i++) {
            html.append("  <script type='text/javascript'>document.title += ' ")
                .append(i)
                .append("'</script>\n");
        }
        html.append("</head>\n<body>\n");
        for ( ; i < 40; i++) {
            html.append("  <script type='text/javascript'>document.title += ' ")
                .append(i)
                .append("'</script>\n");
        }
        html.append("</body>\n</html>");

        final WebDriver driver = loadPage2(html.toString());
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * Tests the 'Referer' HTTP header.
     * @throws Exception on test failure
     */
    @Test
    @Alerts("§§URL§§index.html?test")
    public void refererHeader() throws Exception {
        final String firstContent = DOCTYPE_HTML
            + "<html><head><title>Page A</title></head>\n"
            + "<body><script src='" + URL_SECOND + "'/></body>\n"
            + "</html>";

        final String secondContent = "var i = 7;";

        expandExpectedAlertsVariables(URL_FIRST);

        final URL indexUrl = new URL(URL_FIRST + "index.html");

        getMockWebConnection().setResponse(indexUrl, firstContent);
        getMockWebConnection().setResponse(URL_SECOND, secondContent);

        loadPage2(firstContent, new URL(URL_FIRST + "index.html?test#ref"));

        assertEquals(2, getMockWebConnection().getRequestCount());

        final Map<String, String> lastAdditionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        assertEquals(getExpectedAlerts()[0], lastAdditionalHeaders.get(HttpHeader.REFERER));
    }

    /**
     * Verifies that we're lenient about whitespace before and after URLs in the "src" attribute.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"loaded", "§§URL§§"})
    public void whitespaceInSrc() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>"
                + "  <script>" + LOG_TITLE_FUNCTION_NORMALIZE + "</script>"
                + "<script id='myScript' src=' " + URL_SECOND + " '></script></head>"
                + "<body onload='log(document.getElementById(\"myScript\").src);'>abc</body></html>";

        final String js = "log('loaded')";
        getMockWebConnection().setResponse(URL_SECOND, js);
        expandExpectedAlertsVariables(URL_SECOND);

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that we're lenient about control characters before and after URLs in the "src" attribute.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"loaded", "§§URL§§"})
    public void controlCharsInSrc() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>"
                + "  <script>" + LOG_TITLE_FUNCTION_NORMALIZE + "</script>"
                + "<script id='myScript' src=' " + URL_SECOND + "\u001d'></script></head>"
                + "<body onload='log(document.getElementById(\"myScript\").src);'>abc</body></html>";

        final String js = "log('loaded')";
        getMockWebConnection().setResponse(URL_SECOND, js);
        expandExpectedAlertsVariables(URL_SECOND);

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that we're lenient about control characters before and after URLs in the "src" attribute.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"loaded", "§§URL§§"})
    public void tabCharInSrc() throws Exception {
        String url = URL_SECOND.toExternalForm();
        url = url.replace("http", "http\t");

        final String html = DOCTYPE_HTML
                + "<html><head>"
                + "  <script>" + LOG_TITLE_FUNCTION_NORMALIZE + "</script>"
                + "<script id='myScript' src=' " + url + "\u001d'></script></head>"
                + "<body onload='log(document.getElementById(\"myScript\").src);'>abc</body></html>";

        final String js = "log('loaded')";
        getMockWebConnection().setResponse(URL_SECOND, js);
        expandExpectedAlertsVariables(URL_SECOND);

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that we're lenient about empty "src" attributes.
     * @throws Exception if an error occurs
     */
    @Test
    public void emptySrc() throws Exception {
        final String html1 = DOCTYPE_HTML + "<html><head><script src=''></script></head><body>abc</body></html>";
        final String html2 = DOCTYPE_HTML + "<html><head><script src='  '></script></head><body>abc</body></html>";

        loadPageWithAlerts2(html1);
        loadPageWithAlerts2(html2);
    }

    /**
     * Verifies that 204 (No Content) responses for script resources are handled gracefully.
     * @throws Exception on test failure
     * @see <a href="https://sourceforge.net/tracker/?func=detail&atid=448266&aid=2815903&group_id=47038">2815903</a>
     */
    @Test
    public void noContent() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body><script src='" + URL_SECOND + "'/></body></html>";

        final ArrayList<NameValuePair> headers = new ArrayList<>();
        getMockWebConnection().setResponse(URL_SECOND, (String) null,
                HttpStatus.NO_CONTENT_204, HttpStatus.NO_CONTENT_204_MSG,
                MimeType.TEXT_JAVASCRIPT,
                headers);

        loadPageWithAlerts2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("script")
    public void srcAndContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script src='foo.js'>window.document.title += 'content' + '\\u00a7';</script>\n";

        final String js = "window.document.title += 'script' + '\\u00a7';";

        getMockWebConnection().setDefaultResponse(js, MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void emptySrcAndContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script src=''>window.document.title += 'content' + '\\u00a7';</script>\n";

        final String js = "window.document.title += 'script' + '\\u00a7';";

        getMockWebConnection().setDefaultResponse(js, MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void blankSrcAndContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script src=' '>window.document.title += 'content' + '\\u00a7';</script>\n";

        final String js = "window.document.title += 'script' + '\\u00a7';";

        getMockWebConnection().setDefaultResponse(js, MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void attribSrcAndContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script src>window.document.title += 'content' + '\\u00a7';</script>\n";

        final String js = "window.document.title += 'script' + '\\u00a7';";

        getMockWebConnection().setDefaultResponse(js, MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }


    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"first script", "second script"})
    public void content() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script src='foo.js'>window.document.title += 'content' + '\\u00a7';</script>\n"
            + "    <script>window.document.title += 'second script' + '\\u00a7';</script>\n";

        final String js = "window.document.title += 'first script' + '\\u00a7';";

        getMockWebConnection().setDefaultResponse(js, MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that the "Authorization" header of the page request is only sent
     * with the request for an external script if the script has the same origin.
     * @throws Exception if an error occurs
     */
    @Test
    public void authorizationHeaderNotSentToCrossOriginScript() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        externalScriptAuthorizationHeader(conn, "Authorization", URL_FIRST, AUTHORIZATION);
        externalScriptAuthorizationHeader(conn, "Authorization", URL_THIRD, null);
    }

    /**
     * Header names are case-insensitive; the "Authorization" header has to be dropped
     * for cross-origin scripts regardless of the spelling used by the caller.
     * @throws Exception if an error occurs
     */
    @Test
    public void authorizationHeaderLowercaseNotSentToCrossOriginScript() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        externalScriptAuthorizationHeader(conn, "authorization", URL_FIRST, AUTHORIZATION);
        externalScriptAuthorizationHeader(conn, "authorization", URL_THIRD, null);
    }

    private void externalScriptAuthorizationHeader(final MockWebConnection conn, final String headerName,
            final URL scriptBase, final String expectedAuthorization) throws Exception {
        final String id = nextId();
        final URL page = new URL(URL_FIRST, "page_" + id + ".html");
        final URL script = new URL(scriptBase, "script_" + id + ".js");

        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script src='" + script + "'></script>\n"
                + "</head><body></body></html>";
        conn.setResponse(page, html);
        conn.setResponse(script, "var i = 7;", MimeType.TEXT_JAVASCRIPT);

        getWebClient().getPage(authorizedRequest(page, headerName));

        verifyLastRequest(conn, script, expectedAuthorization);
    }

    /**
     * Dropping the "Authorization" header for a cross-origin script must not
     * change the headers used for the following same-origin scripts of the page.
     * @throws Exception if an error occurs
     */
    @Test
    public void authorizationHeaderSentToSameOriginScriptAfterCrossOriginScript() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        final String id = nextId();
        final URL page = new URL(URL_FIRST, "page_" + id + ".html");
        final URL crossOriginScript = new URL(URL_THIRD, "script_" + id + "_1.js");
        final URL sameOriginScript = new URL(URL_FIRST, "script_" + id + "_2.js");

        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script src='" + crossOriginScript + "'></script>\n"
                + "<script src='" + sameOriginScript + "'></script>\n"
                + "</head><body></body></html>";
        conn.setResponse(page, html);
        conn.setResponse(crossOriginScript, "var i = 7;", MimeType.TEXT_JAVASCRIPT);
        conn.setResponse(sameOriginScript, "var j = 8;", MimeType.TEXT_JAVASCRIPT);

        getWebClient().getPage(authorizedRequest(page, "Authorization"));

        assertTrue(conn.getRequestedUrls().contains(crossOriginScript));
        verifyLastRequest(conn, sameOriginScript, AUTHORIZATION);
    }

    /**
     * Same as {@link #authorizationHeaderNotSentToCrossOriginScript()} but the
     * script element is created and added by javascript.
     * @throws Exception if an error occurs
     */
    @Test
    public void authorizationHeaderNotSentToCrossOriginDynamicScript() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        dynamicScriptAuthorizationHeader(conn, URL_FIRST, AUTHORIZATION);
        dynamicScriptAuthorizationHeader(conn, URL_THIRD, null);
    }

    private void dynamicScriptAuthorizationHeader(final MockWebConnection conn,
            final URL scriptBase, final String expectedAuthorization) throws Exception {
        final String id = nextId();
        final URL page = new URL(URL_FIRST, "page_" + id + ".html");
        final URL script = new URL(scriptBase, "script_" + id + ".js");

        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + "  var s = document.createElement('script');\n"
                + "  s.src = '" + script + "';\n"
                + "  document.head.appendChild(s);\n"
                + "</script>\n"
                + "</head><body></body></html>";
        conn.setResponse(page, html);
        conn.setResponse(script, "var i = 7;", MimeType.TEXT_JAVASCRIPT);

        getWebClient().getPage(authorizedRequest(page, "Authorization"));

        verifyLastRequest(conn, script, expectedAuthorization);
    }

    /**
     * If the page request was redirected, the scripts are loaded using the headers of
     * the redirected request; after a cross-origin redirect the "Authorization" header is gone,
     * even for scripts from the original origin.
     * @throws Exception if an error occurs
     */
    @Test
    public void authorizationHeaderNotSentToScriptAfterCrossOriginPageRedirect() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        // page stays at the origin
        redirectedPageScriptAuthorizationHeader(conn, URL_SECOND, URL_FIRST, AUTHORIZATION);
        redirectedPageScriptAuthorizationHeader(conn, URL_SECOND, URL_THIRD, null);

        // page moved to another origin
        redirectedPageScriptAuthorizationHeader(conn, URL_THIRD, URL_THIRD, null);
        redirectedPageScriptAuthorizationHeader(conn, URL_THIRD, URL_FIRST, null);
    }

    private void redirectedPageScriptAuthorizationHeader(final MockWebConnection conn, final URL pageBase,
            final URL scriptBase, final String expectedAuthorization) throws Exception {
        final String id = nextId();
        final URL start = new URL(URL_FIRST, "redirect_" + id);
        final URL page = new URL(pageBase, "page_" + id + ".html");
        final URL script = new URL(scriptBase, "script_" + id + ".js");

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", page.toString()));
        conn.setResponse(start, "", 302, "Found", MimeType.TEXT_HTML, headers);

        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script src='" + script + "'></script>\n"
                + "</head><body></body></html>";
        conn.setResponse(page, html);
        conn.setResponse(script, "var i = 7;", MimeType.TEXT_JAVASCRIPT);

        getWebClient().getPage(authorizedRequest(start, "Authorization"));

        assertTrue(conn.getRequestedUrls().contains(page));
        verifyLastRequest(conn, script, expectedAuthorization);
    }

    // Real browsers offer no way to add an "Authorization" header to a navigation,
    // therefore these tests are using the HtmlUnit api of the driver's WebClient;
    // the responses are still delivered by the test server.
    private MockWebConnection startHtmlUnitOnly() throws Exception {
        Assumptions.assumeFalse(useRealBrowser(),
                "a real browser can not add an Authorization header to a navigation request");

        getWebDriver();
        startWebServer(getMockWebConnection(), null);
        return getMockWebConnection();
    }

    private static WebRequest authorizedRequest(final URL url, final String headerName) {
        final WebRequest request = new WebRequest(url);
        request.setAdditionalHeader(headerName, AUTHORIZATION);
        request.setAdditionalHeader("foo", "bar");
        return request;
    }

    private static void verifyLastRequest(final MockWebConnection conn, final URL expectedUrl,
            final String expectedAuthorization) {
        final WebRequest last = conn.getLastWebRequest();
        assertEquals(expectedUrl, last.getUrl());
        assertEquals(expectedAuthorization, last.getAdditionalHeader("Authorization"));
        assertEquals("bar", last.getAdditionalHeader("foo"));
    }

    private String nextId() {
        uniqueId_++;
        return Integer.toString(uniqueId_);
    }

    /**
     * The Origin header of a crossorigin script request is the origin of the document,
     * not the origin of the script.
     * The alert is the Origin header received by the server ('null' if not sent).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void crossoriginScriptFromOtherOriginOriginHeader() throws Exception {
        expandExpectedAlertsVariables(new URL("http://localhost:" + PORT));

        // 127.0.0.1 is another origin than localhost, but the same server
        final URL scriptUrl = new URL("http://127.0.0.1:" + PORT + "/script.js");
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Access-Control-Allow-Origin", "*"));
        getMockWebConnection().setResponse(scriptUrl, "document.title = 'loaded';",
                200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script crossorigin='anonymous' src='" + scriptUrl + "'></script>\n"
                + "</head><body></body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, "loaded");

        // the script is the last request (favicon.ico is not recorded)
        assertEquals(scriptUrl.toExternalForm(), getMockWebConnection().getLastWebRequest().getUrl().toExternalForm());
        assertEquals(getExpectedAlerts()[0],
                String.valueOf(getMockWebConnection().getLastAdditionalHeaders().get(HttpHeader.ORIGIN)));
    }

    /**
     * Verifies what happens with the subsequent script tags and the onload handler
     * if a script element executes "window.location.href=someotherpage".
     * HtmlUnit stops processing the page, real browsers continue until the new page arrives.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"First script executes", "Second page loading"})
    public void changingLocationSkipsFurtherScriptsOnPage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body onload='alert(\"body onload executing but should be skipped\")'>\n"
            + "<script>alert('First script executes')</script>\n"
            + "<script>window.location.href='" + URL_SECOND + "'</script>\n"
            + "<script>alert('Third script executing but should be skipped')</script>\n"
            + "</body></html>";

        final String secondPage = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>alert('Second page loading')</script>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(URL_SECOND, secondPage);
        loadPageWithAlerts2(html);
    }

    /**
     * A slow script blocks the scripts behind (issue #431).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"library", "common library", "inline library", "ready library"})
    public void slowScriptBlocksTheNextOnes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "<script src='delay400/library.js'></script>\n"
            + "<script src='common.js'></script>\n"
            + "</head><body>\n"
            + "<script>log('inline ' + lib());</script>\n"
            + "</body></html>";

        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(new URL(URL_FIRST, "delay400/library.js"),
                "function lib() { return 'library'; }; log(lib());", MimeType.TEXT_JAVASCRIPT);
        conn.setResponse(new URL(URL_FIRST, "common.js"),
                "log('common ' + lib());"
                + "document.addEventListener('DOMContentLoaded', () => log('ready ' + lib()));",
                MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }
}
