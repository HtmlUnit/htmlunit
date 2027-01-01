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
package org.htmlunit.javascript;

import java.net.URL;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.BuggyWebDriver;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Same scope as {@link JavaScriptEngineTest} but extending {@link WebDriverTestCase}.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class JavaScriptEngine2Test extends WebDriverTestCase {

    /**
     * All browsers except Opera seem to have a single JS execution thread for all windows.
     * @throws Exception if the test fails
     */
    @Test
    public void jsRunSingleThreadedBrowserWide() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function test(prefix) {\n"
            + "  parent.document.getElementById('theArea').value += prefix + ' start\\n';\n"
            + "  var end = new Date().valueOf() + 1 * 1000;\n"
            + "  var t = [];\n"
            + "  while (new Date().valueOf() < end) {\n"
            + "    var x = document.createElement('iframe');\n"
            + "    t.push(x);\n"
            + "  }\n"
            + "  parent.document.getElementById('theArea').value += prefix + ' end\\n';\n"
            + "}\n"
            + "function checkResults() {\n"
            + "  var value = document.getElementById('theArea').value;\n"
            + "  var lines = value.split('\\n');\n"
            + "  if (lines.length < 5)\n"
            + "    setTimeout(checkResults, 100); // not yet ready, check later\n"
            + "  value = value.replace(/frame \\d /gi, '').replace(/\\W/gi, '');\n"
            + "  var singleThreaded = (value == 'startendstartend');\n"
            + "  document.getElementById('result').innerHTML = (singleThreaded ? 'single threaded' : 'in parallel');\n"
            + "}\n"
            + "function doTest() {\n"
            + "  parent.document.getElementById('theArea').value = '';\n"
            + "  document.getElementById('frame1').contentWindow.setTimeout(function() {test('frame 1'); }, 10);\n"
            + "  document.getElementById('frame2').contentWindow.setTimeout(function() {test('frame 2'); }, 10);\n"
            + "  setTimeout(checkResults, 1000);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"
            + "<iframe id='frame1' src='about:blank'></iframe>\n"
            + "<iframe id='frame2' src='about:blank'></iframe>\n"
            + "<textarea id='theArea' rows='5'></textarea>\n"
            + "script execution occured: <span id='result'></span>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement element = driver.findElement(By.id("result"));

        // give time to the script to execute: normally ~2 seconds when scripts are run sequentially
        int nbWait = 0;
        while (element.getText().isEmpty()) {
            Thread.sleep(100);
            if (nbWait++ > 50) {
                break;
            }
        }

        assertEquals("single threaded", element.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "false", "true"})
    public void functionCaller() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function myFunc() {\n"
            + "  log(myFunc.caller == null);\n"
            + "  log(myFunc.caller == foo);\n"
            + "}\n"
            + "myFunc()\n"
            + "function foo() { myFunc() }\n"
            + "foo()\n"
            + "</script>\n"
            + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"in goo", "in hoo", "in foo"})
    public void functionDeclaredForwardInBlock() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  if (true) {\n"
            + "    goo();\n"
            + "    function hoo() { log('in hoo'); }\n"
            + "    try {\n"
            + "      hoo();\n"
            + "      foo();\n"
            + "    } catch(e) {\n"
            + "      log('foo error');\n"
            + "    }\n"
            + "    function foo() { log('in foo'); }\n"
            + "  }\n"
            + "  function goo() { log('in goo'); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "function foo() {}", "function foo() {}", "function foo() {}"})
    @HtmlUnitNYI(CHROME = {"function foo() {}", "function foo() {}", "function foo() {}", "function foo() {}"},
            EDGE = {"function foo() {}", "function foo() {}", "function foo() {}", "function foo() {}"},
            FF = {"function foo() {}", "function foo() {}", "function foo() {}", "function foo() {}"},
            FF_ESR = {"function foo() {}", "function foo() {}", "function foo() {}", "function foo() {}"})
    public void variableNotDefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "if (true) {\n"
            + "  try {\n"
            + "    log(window.foo);\n"
            + "    log(foo);\n"
            + "  } catch(e) {\n"
            + "    log('foo error');\n"
            + "  }\n"
            + "  function foo() {}\n"
            + "  try {\n"
            + "    log(window.foo);\n"
            + "    log(foo);\n"
            + "  } catch(e) {\n"
            + "    log('foo error');\n"
            + "  }\n"
            + "}\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "foo error", "undefined", "foo error"})
    public void variableNotDefinedExpression() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "if (true) {\n"
            + "  try {\n"
            + "    log(window.foo);\n"
            + "    log(foo);\n"
            + "  } catch(e) {\n"
            + "    log('foo error');\n"
            + "  }\n"
            + "  var fo = function foo() {}\n"
            + "  try {\n"
            + "    log(window.foo);\n"
            + "    log(foo);\n"
            + "  } catch(e) {\n"
            + "    log('foo error');\n"
            + "  }\n"
            + "}\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function Window() { [native code] }", "function Window() { [native code] }", "true",
             "function HTMLDocument() { [native code] }", "function HTMLDocument() { [native code] }",
             "true", "function"})
    public void constructor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try { log(Window); } catch(e) { log('ex window'); }\n"
            + "  log(window.constructor);\n"
            + "  try {\n"
            + "    log(window.constructor === Window);\n"
            + "  } catch(e) {\n"
            + "    log('ex win const');\n"
            + "  }\n"

            + "  try { log(HTMLDocument); } catch(e) { log('ex doc'); }\n"
            + "  log(document.constructor);\n"
            + "  try {\n"
            + "    log(document.constructor === HTMLDocument);\n"
            + "  } catch(e) {\n"
            + "    log('exception doc const');\n"
            + "  }\n"
            + "  log(typeof new Object().constructor);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void packages() throws Exception {
        object("Packages");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void java() throws Exception {
        object("java");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void object_getClass() throws Exception {
        object("window.getClass");
    }

    private void object(final String object) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  log(" + object + ");\n"
            + "} catch(e) {\n"
            + "  logEx(e);\n"
            + "}\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function", "function"})
    public void inline() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "log(typeof Array.prototype.filter);\n"
                + "  function test() {\n"
                + "    log(typeof Array.prototype.filter);\n"
                + "  }\n"
                + "</script></head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("found")
    public void enumerateMethods() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    for (var x in document) {\n"
            + "      if (x == 'getElementById')\n"
            + "        log('found');\n"
            + "    }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Unit tests for bug 2531218 reported by Rhino as
     * <a href="https://bugzilla.mozilla.org/show_bug.cgi?id=477604">Bug 477604 -
     * Array.concat causes ArrayIndexOutOfBoundException with non dense array</a>.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void array_concat() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = [1, 2, 3];\n"
            + "    for (var i = 10; i < 20; i++)\n"
            + "      a[i] = 't' + i;\n"
            + "    var b = [1, 2, 3];\n"
            + "    b.concat(a);\n"
            + "    log(b.length);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function f() {}")
    public void function_toStringValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function f() {}\n"
            + "  function test() {\n"
            + "    log(String(f));\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("WebDriverException thrown")
    @BuggyWebDriver("WebDriverException NOT thrown")
    public void function_object_method() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + "  try {\n"
                + "    log('1');\n"
                + "    function document.onclick() {\n"
                + "      log('hi');\n"
                + "    }\n"
                + "    log('2');\n"
                + "  } catch(e) { log(e); }\n"
                + "</script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        final String[] expected = getExpectedAlerts();

        try {
            setExpectedAlerts();
            loadPageWithAlerts2(html);

            // at the moment we do not get the syntax exception when running in selenium
            assertEquals("WebDriverException NOT thrown", expected[0]);
        }
        catch (final WebDriverException e) {
            assertEquals("WebDriverException thrown", expected[0]);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("that's it")
    public void quoteAsUnicodeInString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "log('that\\x27s it');\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "RangeError",
            FF = "InternalError/InternalError",
            FF_ESR = "InternalError/InternalError")
    @HtmlUnitNYI(CHROME = "InternalError/InternalError",
            EDGE = "InternalError/InternalError")
    public void recursion() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function recurse(c) {\n"
            + LOG_TITLE_FUNCTION
            + "    try {\n"
            + "      recurse(c++);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='recurse(1)'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * String value of native functions starts with \n on IE.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "false", "0"})
    public void nativeFunction_toStringValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(String(window.alert).indexOf('function'));\n"
            + "    log(String(window.alert).charAt(0) == '\\n');\n"
            + "    log(String(document.getElementById).indexOf('function'));\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for bug <a href="https://sf.net/tracker/?func=detail&atid=448266&aid=1609944&group_id=47038">
     * https://sf.net/tracker/?func=detail&amp;atid=448266&amp;aid=1609944&amp;group_id=47038</a>.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    @HtmlUnitNYI(CHROME = "1",
            EDGE = "1",
            FF = "1",
            FF_ESR = "1")
    public void onloadJavascriptFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "function onload() { alert('foo'); }\n"
            + "</script></head>\n"
            + "<body>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertEquals(Integer.parseInt(getExpectedAlerts()[0]), getCollectedAlerts(driver, 1).size());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo")
    public void alert() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + "  alert('foo');\n"
            + "</script></head><body>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='text' name='textfield1' id='textfield1' value='foo' />\n"
            + "  <input type='text' name='textfield2' id='textfield2'/>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageWithAlerts2(html);
    }

    /**
     * Checks that a dynamically compiled function works in the scope of its birth.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo")
    public void scopeOfNewFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var f = new Function('log(\"foo\")');\n"
            + "  f();\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo")
    public void scopeOfNestedNewFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var foo = 'foo';\n"
            + "  var f1 = new Function('f = new Function(\"log(foo)\"); f()');\n"
            + "  f1();\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Sets value on input expects a string. If you pass in a value that isn't a string
     * this used to blow up.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void setValuesThatAreNotStrings() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  document.form1.textfield1.value = 1;\n"
            + "  log(document.form1.textfield1.value);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='text' name='textfield1' id='textfield1' value='foo' />\n"
            + "  <input type='text' name='textfield2' id='textfield2'/>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo")
    public void javaScriptWrappedInHtmlComments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script language='javascript'><!--\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log('foo');\n"
            + "}\n"
            + "-->\n</script></head>\n"
            + "<body onload='doTest()'></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void javaScriptWrappedInHtmlComments2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "<script><!--\n"
            + " log('1');\n"
            + "--></script>\n"
            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void javaScriptWrappedInHtmlComments_commentOnOpeningLine() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script language='javascript'><!-- Some comment here\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log('1');\n"
            + "}\n"
            + "-->\n</script></head>\n"
            + "<body onload='doTest()'></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for bug 1714762.
     * @throws Exception if the test fails
     */
    @Test
    public void javaScriptWrappedInHtmlComments_commentNotClosed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title>\n"
            + "<script language='javascript'><!-- log(1);</script>\n"
            + "<script language='javascript'><!-- </script>\n"
            + "</head>\n"
            + "<body></body></html>";

        loadPageWithAlerts2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void javaScriptWrappedInHtmlComments_allOnOneLine() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <title>test</title>\n"
            + "    <script>var test;</script>\n"
            + "    <!-- var test should be undefined since it's on first line -->\n"
            + "    <!-- but there should be no index out of bounds exception  -->\n"
            + "    <script> <!-- test = 'abc'; // --> </script>\n"
            + "  </head>\n"
            + "  <body onload='alert(test)'>\n"
            + "  </body>\n"
            + "</html>";

        loadPageWithAlerts2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test")
    public void eventHandlerWithComment() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body onLoad='alert(\"test\"); // xxx'></body></html>";
        loadPageWithAlerts2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "3"})
    public void comment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    </script>\n"
            + "<script><!-- log(1);\n"
            + " log(2);\n"
            + "log(3)//--></script>\n"
            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rstlne-rstlne-rstlne", "rstlno-rstlne-rstlne",
             "rstlna-rstlne-rstlne", "rstlne-rstlne-rstlne",
             "rstlni-rstlni-rstlni", "rstlna-rstlna-rstlna"})
    public void regExpSupport() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script id='a'>\n"
            + LOG_TITLE_FUNCTION
            + "       var s = new String('rstlne-rstlne-rstlne');\n"
            + "       log(s);\n"
            + "       s = s.replace('e', 'o');\n"
            + "       log(s);\n"
            + "       s = s.replace(/o/, 'a');\n"
            + "       log(s);\n"
            + "       s = s.replace(new RegExp('a'), 'e');\n"
            + "       log(s);\n"
            + "       s = s.replace(new RegExp('e', 'g'), 'i');\n"
            + "       log(s);\n"
            + "       s = s.replace(/i/g, 'a');\n"
            + "       log(s);\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body>abc</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test ECMA reserved keywords... that are accepted by "normal" browsers
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("123")
    public void ecmaReservedKeywords() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var o = {float: 123};\n"
            + "  log(o.float);\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Window]")
    public void boundFunction() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    if (focusMe.bind) {\n"
                + "      var boundFunction = focusMe.bind(null);\n"
                + "      document.getElementById('myId').addEventListener('focus', boundFunction, true);\n"
                + "    }\n"
                + "  }\n"
                + "  function focusMe() {\n"
                + "    log(this);\n"
                + "  }\n"
                + "</script></head>\n"
                + "<body onload='test()'>\n"
                + "  <button id='myId'>Click me</button>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final String[] expectedAlerts = getExpectedAlerts();

        driver.findElement(By.id("myId")).click();
        verifyTitle2(driver, expectedAlerts);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"t=undefined", "inside"})
    public void functionHasNameOfVar() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    log('t=' + t);\n"
                + "    var t = 42;\n"
                + "    ! function t() { log('inside'); } ();\n"
                + "  }\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"outer abc = 1", "inner abc = function"})
    public void functionHasNameOfVarStrictMode() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + "  'use strict';\n"
                + LOG_TITLE_FUNCTION
                + "  var abc = 1;\n"
                + "  var foo = function abc() { log('inner abc = ' + typeof abc); }\n"
                + "  log('outer abc = ' + abc);\n"
                + "  foo()\n"
                + "</script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "b"})
    public void innerFunctionWithSameName() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  var a = function () {\n"
                + "    var x = (function x () { log('a') });\n"
                + "    return function () { x() };\n"
                + "  }();\n"

                + "  var b = function () {\n"
                + "    var x = (function x () { log('b') });\n"
                + "    return function () { x() };\n"
                + "  }();\n"

                + "  a();\n"
                + "  b();\n"
                + "</script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a")
    public void innerFunctionWithSameNameAsOutsideStrict() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + "  'use strict';\n"
                + LOG_TITLE_FUNCTION
                + "  var a = function () {\n"
                + "    var x = (function x () { log('a') });\n"
                + "    return function () { x() };\n"
                + "  }();\n"

                + "  var x = function () { log('x') };\n"

                + "  a();\n"
                + "</script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"functionfunc(){log(norm(func));}", "outer"})
    public void secondFunctionWithSameNameStrict() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + "  'use strict';\n"
                + LOG_TITLE_FUNCTION
                + "  function norm(foo) { return ('' + foo).replace(/(\\s)/gm,'') }\n"

                + "  function func () { log('outer'); }\n"

                + "  var x = function func() { log(norm(func)); }\n"

                + "  x();\n"
                + "  func();\n"
                + "</script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"f1", "f2", "f3", "!f4", "f5", "!f6", "!f7", "!f8", "f10", "f11", "f12", "!f10", "f11", "f12", "f13"})
    public void functioNamesExceptionsStrict() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + "  'use strict';\n"
                + LOG_TITLE_FUNCTION

                + "  function f1() {"
                + "    log('f1');"
                + "    function f9() { log('f9'); }"
                + "  }\n"

                + "  var f2 = function () { log('f2'); }\n"
                + "  var f3 = function f4() { log('f3'); }\n"
                + "  var f5 = function f5() { log('f5'); }\n"

                + "  !function f6() { log('f6'); };\n"
                + "  (function f7() { log('f7'); });\n"

                + "  void function f8() { log('f8'); }\n"

                + "  try { f1() } catch(e) { log('!f1'); }"
                + "  try { f2() } catch(e) { log('!f2'); }"
                + "  try { f3() } catch(e) { log('!f3'); }"
                + "  try { f4() } catch(e) { log('!f4'); }"
                + "  try { f5() } catch(e) { log('!f5'); }"
                + "  try { f6() } catch(e) { log('!f6'); }"
                + "  try { f7() } catch(e) { log('!f7'); }"
                + "  try { f8() } catch(e) { log('!f8'); }"

                + "  {\n"
                + "    function f10() { log('f10'); }\n"
                + "    var f11 = function () { log('f11'); }\n"
                + "    var f12 = function f12() { log('f12'); }\n"
                + "    f10();\n"
                + "    f11();\n"
                + "    f12();\n"
                + "  }\n"

                + "  try { f10() } catch(e) { log('!f10'); }"
                + "  try { f11() } catch(e) { log('!f11'); }"
                + "  try { f12() } catch(e) { log('!f12'); }"

                + "  function f13() { log('f13') } + 1;"
                + "  try { f13() } catch(e) { log('!f13'); }"

                + "</script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void ctorBooleanDocumentAll() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(Boolean(document.all))\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void falsyDocumentAll() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  if (document.all) log('true'); else log('false');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLAllCollection]")
    public void falsyAndDocumentAll() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var res = document.all && 'Html';\n"
            + "  log(res);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void javaNotAccessable() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  try {\n"
                + "    log(java.lang.Math.PI);\n"
                + "  } catch(e) { logEx(e); }\n"
                + "}\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received: from worker - exception")
    public void javaNotAccessableFromWorker() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received: ' + e.data);\n"
            + "  };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "var pi = 'from worker';\n"
                + "try {\n"
                + "  pi = pi + ' - ' + java.lang.Math.PI\n"
                + "} catch(e) { pi = pi + ' - ' + 'exception'; }\n"
                + "postMessage(pi);\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#0", "#1", "2"})
    public void constInLoop() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  var i;\n"
                + "  for (i = 0; i < 2; i++) {\n"
                + "    const x = '#' + i;\n"
                + "    log(x);\n"
                + "  }\n"
                + "  log(i);\n"
                + "}\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2"})
    public void constInOfLoop() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  var arr = [1, 2];\n"
                + "  for(const elem of arr) {\n"
                + "    log(elem);\n"
                + "  }\n"
                + "}\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("seven")
    public void constInIfElse() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  let abcd = '1234';"
                + "  if('abcd' === abcd) {\n"
                + "    const constant = 7;\n"
                + "    log(constant);\n"
                + "  } else {\n"
                + "    const constant = 'seven';\n"
                + "    log(constant);\n"
                + "  }\n"
                + "}\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 ready", "2 ready", "3 ready", "4 ready",
        "5 ready", "6 ready", "7 ready", "8 ready", "9 ready", "10 ready"})
    public void ensureOrder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function timeoutFunction(nr) {\n"
            + "    return function () {\n"
            + "      log(nr + ' ready');\n"
            + "    }\n"
            + "  }\n"

            + "  for (let i = 1; i <= 10; i++) {\n"
            + "    setTimeout(timeoutFunction(i));\n"
            + "  }\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "aa", "0", "aabbc", "false", "bb", "2", "aabbc", "true", "undefined"})
    public void matchAll() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "const s = 'aabbc';\n"
            + "const re = /([a-z])\\1/g;\n"
            + "const matches = s.matchAll(re);\n"

            + "var match = matches.next();\n"
            + "log(match.done);\n"
            + "log(match.value[0]);\n"
            + "log(match.value.index);\n"
            + "log(match.value.input);\n"

            + "match = matches.next();\n"
            + "log(match.done);\n"
            + "log(match.value[0]);\n"
            + "log(match.value.index);\n"
            + "log(match.value.input);\n"

            + "match = matches.next();\n"
            + "log(match.done);\n"
            + "log(match.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Make sure we use the TopScope, otherwise some GeneratorFunction stuff
     * does not work.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"anonymous", "false", "false", "true"})
    public void generatorFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var GeneratorFunction = Object.getPrototypeOf(function*() {}).constructor;\n"

            + "log(GeneratorFunction().name);\n"
            + "log(Object.getOwnPropertyDescriptor(GeneratorFunction(), 'name').enumerable);\n"
            + "log(Object.getOwnPropertyDescriptor(GeneratorFunction(), 'name').writable);\n"
            + "log(Object.getOwnPropertyDescriptor(GeneratorFunction(), 'name').configurable);\n"
            + "</script></body></html>";

        try {
            loadPageVerifyTitle2(html);
        }
        catch (final WebDriverException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith(getExpectedAlerts()[0]));
        }
    }

    /**
     * Test for https://github.com/HtmlUnit/htmlunit/issues/239.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pt1 = [object Promise]", "pt2 = [object Object]", "true"})
    public void symbolSpecies() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var emptyFunc=function() {};\n"
            + "  var p = Promise.resolve(1);\n"
            + "  p.constructor = {};\n"
            + "  var pt1 = p.then(emptyFunc);\n"
            + "  log('pt1 = ' + pt1);\n"

            + "  var t = function(e) { e(emptyFunc, emptyFunc); };\n"
            + "  p.constructor[Symbol.species] = t;\n"
            + "  var pt2 = p.then(emptyFunc);\n"
            + "  log('pt2 = ' + pt2);\n"
            + "  log(pt2 instanceof t);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Some samples from
     * <a href="https://stackoverflow.com/questions/10480108/is-there-any-way-to-check-if-strict-mode-is-enforced">
     * https://stackoverflow.com/questions/10480108/is-there-any-way-to-check-if-strict-mode-is-enforced</a>.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void isStrict_GlobalThis() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<script>\n"
            + "  'use strict'\n"
            + LOG_TITLE_FUNCTION

            + "  var isStrict = (function() { return !this; })();\n"
            + "  log(isStrict);\n"

            + "  isStrict = (function() { return !!!this; })();\n"
            + "  log(isStrict);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void isStrict_evalVar() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<script>\n"
            + "  'use strict'\n"
            + LOG_TITLE_FUNCTION

            + "  function isStrict() {\n"
            + "    var x = true;\n"
            + "    eval('var x = false');\n"
            + "    return x;\n"
            + "  }\n"

            + "  log(isStrict());\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void isStrict_argumentsCallee() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<script>\n"
            + "  'use strict'\n"
            + LOG_TITLE_FUNCTION

            + "  function isStrict() {\n"
            + "    try { arguments.callee } catch(e) { return true; };"
            + "    return false;\n"
            + "  }\n"

            + "  log(isStrict());\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true"})
    public void isStrict_constructor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<script>\n"
            + "  'use strict'\n"
            + LOG_TITLE_FUNCTION

            + "  function Foo () {}\n"

            + "  try {\n"
            + "    true.constructor = Foo;\n"
            + "    log('true.constructor');\n"
            + "  } catch(e) { log(e instanceof TypeError); }\n"

            + "  try {\n"
            + "    var o = 1;\n"
            + "    o.constructor = Foo;\n"
            + "    log('1.constructor');\n"
            + "  } catch(e) { log(e instanceof TypeError); }\n"

            + "  try {\n"
            + "    'test'.constructor = Foo;\n"
            + "    log('test.constructor');\n"
            + "  } catch(e) { log(e instanceof TypeError); }\n"

            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("from script")
    public void consStringAsSetterFunctionParam() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "  <head>\n"
                + "    <script>\n"
                + LOG_TITLE_FUNCTION
                + "      function test() {\n"

                + "        var script = document.createElement('script');\n"
                + "        script.id = 'b';\n"
                + "        script.type = 'text/javascript';\n"
                + "        Object.defineProperty(script, 'source', {\n"
                + "          get: function() { return this.src },\n"
                + "          set: function(source) {\n"
                + "            var srcDesc = Object.getOwnPropertyDescriptor(Object.getPrototypeOf(script), 'src');\n"
                + "            srcDesc.set.call(this, source);\n"
                + "          }\n"
                + "        });\n"

                + "        var part1 = 'sc';\n"
                + "        script.source = part1 + 'r' + 'ipt.js';\n"
                + "        document.body.appendChild(script);\n"
                + "      }\n"
                + "    </script>\n"
                + "  </head>\n"
                + "  <body onload='test()'>\n"
                + "  </body></html>";

        final String js = "log('from script');";
        getMockWebConnection().setDefaultResponse(js, MimeType.TEXT_JAVASCRIPT);

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for issues #1040.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("4")
    public void forSwitchLet() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION

                + "  var sum = 0;\n"
                + "  for (let i = 0; i < 1; i++)\n"
                + "    switch (i) {\n"
                + "      case 0:\n"
                + "        let test = 7;\n"
                + "        sum += 4;\n"
                + "        break;\n"
                + "      }"

                + "  log(sum);"

                + "</script>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Two scripts declaring the same const; the second one fails.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first one", "onerror", "string", "one"})
    public void constRedeclarationTwoScripts() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  window.onerror = function() { log('onerror'); return true; };\n"
                + "</script>\n"
                + "<script>const ABC = 'one'; log('first ' + ABC);</script>\n"
                + "<script>const ABC = 'two'; log('second ' + ABC);</script>\n"
                + "<script>log(typeof ABC); log(ABC);</script>\n"
                + "</head><body></body></html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        loadPageVerifyTitle2(html);
    }

    /**
     * Two external scripts declaring the same const; the second one fails.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first one", "onerror", "string", "one"})
    public void constRedeclarationTwoExternalScripts() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  window.onerror = function() { log('onerror'); return true; };\n"
                + "</script>\n"
                + "<script src='script1.js'></script>\n"
                + "<script src='script2.js'></script>\n"
                + "<script>log(typeof ABC); log(ABC);</script>\n"
                + "</head><body></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "script1.js"),
                "const ABC = 'one'; log('first ' + ABC);", MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script2.js"),
                "const ABC = 'two'; log('second ' + ABC);", MimeType.TEXT_JAVASCRIPT);

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        loadPageVerifyTitle2(html);
    }

    /**
     * Issue #244: a const declared by code evaluated with an indirect eval
     * (like jQuery 1.x globalEval does) is local to the evaluated code.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first one", "second two", "undefined"})
    @HtmlUnitNYI(CHROME = {"first one", "TypeError", "string"},
            EDGE = {"first one", "TypeError", "string"},
            FF = {"first one", "TypeError", "string"},
            FF_ESR = {"first one", "TypeError", "string"})
    public void constIndirectEvalTwice() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  try {\n"
                + "    window['eval'].call(window, \"const ABC = 'one'; log('first ' + ABC);\");\n"
                + "  } catch(e) { log(e.name); }\n"
                + "  try {\n"
                + "    window['eval'].call(window, \"const ABC = 'two'; log('second ' + ABC);\");\n"
                + "  } catch(e) { log(e.name); }\n"
                + "  log(typeof ABC);\n"
                + "</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A const declared by code evaluated with a direct eval is local to the evaluated code.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first one", "second two", "undefined"})
    @HtmlUnitNYI(CHROME = {"first one", "TypeError", "string"},
            EDGE = {"first one", "TypeError", "string"},
            FF = {"first one", "TypeError", "string"},
            FF_ESR = {"first one", "TypeError", "string"})
    public void constDirectEvalTwice() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  try {\n"
                + "    eval(\"const ABC = 'one'; log('first ' + ABC);\");\n"
                + "  } catch(e) { log(e.name); }\n"
                + "  try {\n"
                + "    eval(\"const ABC = 'two'; log('second ' + ABC);\");\n"
                + "  } catch(e) { log(e.name); }\n"
                + "  log(typeof ABC);\n"
                + "</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A const declared by a script and the same const declared by code evaluated
     * with an indirect eval.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first one", "second two", "one"})
    @HtmlUnitNYI(CHROME = {"first one", "TypeError", "one"},
            EDGE = {"first one", "TypeError", "one"},
            FF = {"first one", "TypeError", "one"},
            FF_ESR = {"first one", "TypeError", "one"})
    public void constScriptAndIndirectEval() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script>const ABC = 'one'; log('first ' + ABC);</script>\n"
                + "<script>\n"
                + "  try {\n"
                + "    window['eval'].call(window, \"const ABC = 'two'; log('second ' + ABC);\");\n"
                + "  } catch(e) { log(e.name); }\n"
                + "  log(ABC);\n"
                + "</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A global const is not a property of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"one", "undefined", "false", "false", "false", "undefined"})
    public void globalConstNotWindowProperty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script>const ABC = 'one';</script>\n"
                + "<script>\n"
                + "  log(ABC);\n"
                + "  log(window.ABC);\n"
                + "  log('ABC' in window);\n"
                + "  log(window.hasOwnProperty('ABC'));\n"
                + "  log(Object.getOwnPropertyNames(window).indexOf('ABC') >= 0);\n"
                + "  log(this.ABC);\n"
                + "</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A global let is not a property of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"one", "undefined", "false", "false"})
    @HtmlUnitNYI(CHROME = {"one", "one", "true", "true"},
            EDGE = {"one", "one", "true", "true"},
            FF = {"one", "one", "true", "true"},
            FF_ESR = {"one", "one", "true", "true"})
    public void globalLetNotWindowProperty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script>let ABC = 'one';</script>\n"
                + "<script>\n"
                + "  log(ABC);\n"
                + "  log(window.ABC);\n"
                + "  log('ABC' in window);\n"
                + "  log(window.hasOwnProperty('ABC'));\n"
                + "</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A global class is not a property of the window.
     * HtmlUnit does not support class declarations at the moment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function", "undefined", "false"})
    @HtmlUnitNYI(CHROME = {"undefined", "undefined", "false"},
            EDGE = {"undefined", "undefined", "false"},
            FF = {"undefined", "undefined", "false"},
            FF_ESR = {"undefined", "undefined", "false"})
    public void globalClassNotWindowProperty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script>class ABC { };</script>\n"
                + "<script>\n"
                + "  log(typeof ABC);\n"
                + "  log(typeof window.ABC);\n"
                + "  log('ABC' in window);\n"
                + "</script>\n"
                + "</head><body></body></html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        loadPageVerifyTitle2(html);
    }

    /**
     * A global var is a property of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"one", "one", "true", "true"})
    public void globalVarIsWindowProperty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script>var ABC = 'one';</script>\n"
                + "<script>\n"
                + "  log(ABC);\n"
                + "  log(window.ABC);\n"
                + "  log('ABC' in window);\n"
                + "  log(window.hasOwnProperty('ABC'));\n"
                + "</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Deleting the window property does not remove a global const.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "one"})
    public void globalConstDeleteWindowProperty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script>const ABC = 'one';</script>\n"
                + "<script>\n"
                + "  log(delete window.ABC);\n"
                + "  log(ABC);\n"
                + "</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A global const shadows a configurable window property with the same name.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"lex", "win", "lex", "win"})
    @HtmlUnitNYI(CHROME = {"onerror", "win", "win"},
            EDGE = {"onerror", "win", "win"},
            FF = {"onerror", "win", "win"},
            FF_ESR = {"onerror", "win", "win"})
    public void globalConstShadowsWindowProperty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  window.onerror = function() { log('onerror'); return true; };\n"
                + "</script>\n"
                + "<script>window.ABC = 'win';</script>\n"
                + "<script>const ABC = 'lex'; log(ABC); log(window.ABC);</script>\n"
                + "<script>log(ABC); log(window.ABC);</script>\n"
                + "</head><body></body></html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        loadPageVerifyTitle2(html);
    }

    /**
     * Assigning a window property with the name of a global let.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"lex", "win"})
    @HtmlUnitNYI(CHROME = {"win", "win"},
            EDGE = {"win", "win"},
            FF = {"win", "win"},
            FF_ESR = {"win", "win"})
    public void globalLetAssignWindowProperty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script>let ABC = 'lex';</script>\n"
                + "<script>\n"
                + "  window.ABC = 'win';\n"
                + "  log(ABC);\n"
                + "  log(window.ABC);\n"
                + "</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A global let with the name of a global var declared by another script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"onerror", "var", "var"})
    @HtmlUnitNYI(CHROME = {"let let", "let", "let"},
            EDGE = {"let let", "let", "let"},
            FF = {"let let", "let", "let"},
            FF_ESR = {"let let", "let", "let"})
    public void globalLetAfterVar() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  window.onerror = function() { log('onerror'); return true; };\n"
                + "</script>\n"
                + "<script>var ABC = 'var';</script>\n"
                + "<script>let ABC = 'let'; log('let ' + ABC);</script>\n"
                + "<script>log(ABC); log(window.ABC);</script>\n"
                + "</head><body></body></html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        loadPageVerifyTitle2(html);
    }

    /**
     * A global var with the name of a global let declared by another script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"onerror", "let", "undefined"})
    @HtmlUnitNYI(CHROME = {"var var", "var", "var"},
            EDGE = {"var var", "var", "var"},
            FF = {"var var", "var", "var"},
            FF_ESR = {"var var", "var", "var"})
    public void globalVarAfterLet() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  window.onerror = function() { log('onerror'); return true; };\n"
                + "</script>\n"
                + "<script>let ABC = 'let';</script>\n"
                + "<script>var ABC = 'var'; log('var ' + ABC);</script>\n"
                + "<script>log(ABC); log(window.ABC);</script>\n"
                + "</head><body></body></html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        loadPageVerifyTitle2(html);
    }

    /**
     * A function declared by one script uses a global const declared later by another script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("one")
    public void globalConstUsedByFunctionOfOtherScript() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script>function f() { return ABC; }</script>\n"
                + "<script>const ABC = 'one'; log(f());</script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The minified code from the issue.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "a"})
    public void functionInFor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  for(var n=0;n<2;n++)!function(){function a(){log('a')}a()}();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A function called by a loop without braces.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "ab"})
    public void letAndConstInFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  for (var i of [1, 2]) (function() { let x = i; const y = x; log(y); })();\n"
            + "  var s = '';\n"
            + "  for (var k in { a: 1, b: 2 }) [k].forEach(e => { const c = e; s += c; });\n"
            + "  log(s);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A function called by an if statement without braces.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"if", "else"})
    public void functionInIfElse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  if (true) (function() { let x = 'if'; log(x); })();\n"
            + "  if (false); else (function() { function f() { log('else'); } f(); })();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A function called by a while loop without braces.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "6"})
    public void functionInWhile() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var i = 0;\n"
            + "  while (i < 3) (function() { let x = 1; function f() { i += x; } f(); })();\n"
            + "  log(i);\n"
            + "  do (() => { const x = 1; i += x; })(); while (i < 6);\n"
            + "  log(i);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * All kinds of declarations inside of a catch block.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"e0", "e1"})
    public void catchBlockInFor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  for (var i = 0; i < 2; i++) try { throw 'e' + i; } catch (e) {\n"
            + "    let x = e; const y = x; function f() { return y; }\n"
            + "    log(f());\n"
            + "  }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * All kinds of declarations inside of a catch block.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("if")
    public void catchBlockInIf() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  if (true) try { throw 'if'; } catch (e) { let x = e; const y = x; log(y); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The closures have their own variables.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0,1,2")
    public void newVariableForEveryIteration() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var l = [];\n"
            + "  for (var i = 0; i < 3; i++) (function() { let x = i; l.push(() => x); })();\n"
            + "  log(l.map(f => f()).join());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The declaration itself is still not allowed as body.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError", "SyntaxError", "SyntaxError", "SyntaxError", "SyntaxError"})
    public void declarationAsBody() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['while (false) let x = 1;', 'for (;false;) const x = 1;', 'if (false) let x = 1;', 'for (;false;) function f() {}',\n"
            + "    'while (false) try { throw 1; } catch (e) { let a; } while (false) let x = 1;'].forEach(code => {\n"
            + "    try { new Function(code); log('no error'); } catch (e) { log(e.name); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Directly inside of the method.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("proto")
    public void evalInMethod() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var obj = {\n"
            + "    f() {\n"
            + "      return eval('super.x');\n"
            + "    }\n"
            + "  };\n"
            + "  Object.setPrototypeOf(obj, { x: 'proto' });\n"
            + "  log(obj.f());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Inside of a catch block.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("proto")
    public void evalInCatch() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var obj = {\n"
            + "    f() {\n"
            + "      try { throw 1; } catch (e) { return eval('super.x'); }\n"
            + "    }\n"
            + "  };\n"
            + "  Object.setPrototypeOf(obj, { x: 'proto' });\n"
            + "  log(obj.f());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Inside of a with statement.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("proto")
    public void evalInWith() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var obj = {\n"
            + "    f() {\n"
            + "      with ({ }) { return eval('super.x'); }\n"
            + "    }\n"
            + "  };\n"
            + "  Object.setPrototypeOf(obj, { x: 'proto' });\n"
            + "  log(obj.f());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Inside of a block with a lexical declaration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("proto")
    public void evalInBlock() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var obj = {\n"
            + "    f() {\n"
            + "      { let n = 0; return eval('super.x'); }\n"
            + "    }\n"
            + "  };\n"
            + "  Object.setPrototypeOf(obj, { x: 'proto' });\n"
            + "  log(obj.f());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Inside of a loop with a lexical declaration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("proto")
    public void evalInForLet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var obj = {\n"
            + "    f() {\n"
            + "      for (let i = 0; i < 1; i++) { return eval('super.x'); }\n"
            + "    }\n"
            + "  };\n"
            + "  Object.setPrototypeOf(obj, { x: 'proto' });\n"
            + "  log(obj.f());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An arrow function uses the home object of the method.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("proto")
    public void evalInArrowFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var obj = {\n"
            + "    f() {\n"
            + "      { let n = 0; return (() => eval('super.x'))(); }\n"
            + "    }\n"
            + "  };\n"
            + "  Object.setPrototypeOf(obj, { x: 'proto' });\n"
            + "  log(obj.f());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A nested function has no home object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError")
    public void evalInNestedFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var obj = {\n"
            + "    f() {\n"
            + "      { let n = 0; return (function() { try { return eval('super.x'); } catch (e) { return e.name; } })(); }\n"
            + "    }\n"
            + "  };\n"
            + "  log(obj.f());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
