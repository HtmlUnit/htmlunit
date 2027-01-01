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
package org.htmlunit.javascript.host.css;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.htmlunit.MockWebConnection;
import org.htmlunit.WebClient;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Unit tests for {@link CSSStyleSheet}.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 * @author Carsten Steul
 */
public class CSSStyleSheetTest extends WebDriverTestCase {

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"[object CSSStyleSheet]", "[object HTMLStyleElement]", "true", "undefined", "false"})
    public void owningNodeOwningElement() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  var myStyle = document.getElementById('myStyle');\n"
                + "  var stylesheet = document.styleSheets[0];\n"
                + "  log(stylesheet);\n"
                + "  log(stylesheet.ownerNode);\n"
                + "  log(stylesheet.ownerNode == myStyle);\n"
                + "  log(stylesheet.owningElement);\n"
                + "  log(stylesheet.owningElement == myStyle);\n"
                + "}\n"
                + "</script>\n"
                + "<style id='myStyle' type='text/css'></style>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts(DEFAULT = {"4", "0", "1", "2", "3", "length", "item"},
            FF = {"4", "0", "1", "2", "3", "item", "length"},
            FF_ESR = {"4", "0", "1", "2", "3", "item", "length"})
    public void rules() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  BODY { background-color: white; color: black; }\n"
                + "  H1 { font: 8pt Arial bold; }\n"
                + "  P  { font: 10pt Arial; text-indent: 0.5in; }\n"
                + "  A  { text-decoration: none; color: blue; }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var rules;\n"
                + "    if (document.styleSheets[0].cssRules)\n"
                + "      rules = document.styleSheets[0].cssRules;\n"
                + "    else\n"
                + "      rules = document.styleSheets[0].rules;\n"
                + "    log(rules.length);\n"
                + "    for (var i in rules)\n"
                + "      log(i);\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test for bug #680 (missing href attribute).
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"4", "§§URL§§style2.css", "§§URL§§style4.css", "null", "null"})
    public void href() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <link href='" + URL_FIRST + "style1.css' type='text/css'></link>\n"
            + "    <link href='" + URL_FIRST + "style2.css' rel='stylesheet'></link>\n"
            + "    <link href='" + URL_FIRST + "style3.css'></link>\n"
            + "    <link href='style4.css' rel='stylesheet'></link>\n"
            + "    <style>div.x { color: red; }</style>\n"
            + "  </head>\n"
            + "  <body>\n"
            + "    <style>div.y { color: green; }</style>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      log(document.styleSheets.length);\n"
            + "      for (i = 0; i < document.styleSheets.length; i++) {\n"
            + "        log(document.styleSheets[i].href);\n"
            + "      }\n"
            + "    </script>\n" + "  </body>\n"
            + "</html>";

        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(new URL(URL_FIRST, "style1.css"), "", MimeType.TEXT_CSS);
        conn.setResponse(new URL(URL_FIRST, "style2.css"), "", MimeType.TEXT_CSS);
        conn.setResponse(new URL(URL_FIRST, "style3.css"), "", MimeType.TEXT_CSS);
        conn.setResponse(new URL(URL_FIRST, "style4.css"), "", MimeType.TEXT_CSS);

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"8", "§§URL§§style1.css 1", "§§URL§§style2.css 0",
             "§§URL§§style3.css 0", "§§URL§§style4.css 1",
             "§§URL§§style5.css 1", "§§URL§§style6.css 0",
             "§§URL§§style7.css 0", "§§URL§§style8.css 1"})
    public void hrefWrongContentType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <link href='" + URL_FIRST + "style1.css' rel='stylesheet' type='text/css'></link>\n"
            + "    <link href='" + URL_FIRST + "style2.css' rel='stylesheet' type='text/css'></link>\n"
            + "    <link href='" + URL_FIRST + "style3.css' rel='stylesheet' type='text/css'></link>\n"
            + "    <link href='" + URL_FIRST + "style4.css' rel='stylesheet' type='text/css'></link>\n"
            + "    <link href='" + URL_FIRST + "style5.css' rel='stylesheet' ></link>\n"
            + "    <link href='" + URL_FIRST + "style6.css' rel='stylesheet' ></link>\n"
            + "    <link href='" + URL_FIRST + "style7.css' rel='stylesheet' ></link>\n"
            + "    <link href='" + URL_FIRST + "style8.css' rel='stylesheet' ></link>\n"
            + "  </head>\n" + "  <body>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      log(document.styleSheets.length);\n"
            + "      for (i = 0; i < document.styleSheets.length; i++) {\n"
            + "        var sheet = document.styleSheets[i];\n"
            + "        log(sheet.href + ' ' + sheet.cssRules.length);\n"
            + "      }\n"
            + "    </script>\n" + "  </body>\n"
            + "</html>";

        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(new URL(URL_FIRST, "style1.css"), "div { color: red; }", MimeType.TEXT_CSS);
        conn.setResponse(new URL(URL_FIRST, "style2.css"), "div { color: red; }", MimeType.TEXT_HTML);
        conn.setResponse(new URL(URL_FIRST, "style3.css"), "div { color: red; }", MimeType.TEXT_PLAIN);
        conn.setResponse(new URL(URL_FIRST, "style4.css"), "div { color: red; }", "");
        conn.setResponse(new URL(URL_FIRST, "style5.css"), "div { color: red; }", MimeType.TEXT_CSS);
        conn.setResponse(new URL(URL_FIRST, "style6.css"), "div { color: red; }", MimeType.TEXT_HTML);
        conn.setResponse(new URL(URL_FIRST, "style7.css"), "div { color: red; }", MimeType.TEXT_PLAIN);
        conn.setResponse(new URL(URL_FIRST, "style8.css"), "div { color: red; }", "");

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * Minimal test for addRule / insertRule.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "false", "-1", "div", "color: red;", "2"})
    public void addRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function doTest() {\n"
            + "    var f = document.getElementById('myStyle');\n"
            + "    var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "    var rules = s.cssRules || s.rules;\n"
            + "    log(rules.length);\n"
            + "    log(s.addRule == undefined);\n"
            + "    if (s.addRule) {\n"
            + "      log(s.addRule('div', 'color: red;'));\n"
            + "      log(rules[rules.length - 1].selectorText);\n"
            + "      log(rules[rules.length - 1].style.cssText);\n"
            + "    }\n"
            + "    log(rules.length);\n"
            + "  }\n"
            + "</script>\n"
            + "<style id='myStyle'>p { vertical-align:top }</style>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "-1", "div", "", "3"})
    public void addRuleInvalidRule() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function doTest() {\n"
                + "    var f = document.getElementById('myStyle');\n"
                + "    var s = f.sheet ? f.sheet : f.styleSheet;\n"
                + "    var rules = s.cssRules || s.rules;\n"
                + "    log(rules.length);\n"
                + "    if (s.addRule) {\n"
                + "      log(s.addRule('div', 'invalid'));\n"
                + "      log(rules[rules.length - 1].selectorText);\n"
                + "      log(rules[rules.length - 1].style.cssText);\n"
                + "    }\n"
                + "    log(rules.length);\n"
                + "  }\n"
                + "  </script>\n"
                + "  <style id='myStyle'>p { vertical-align: top } h1 { color: blue; }</style>\n"
                + "</head>\n"
                + "<body onload='doTest()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that exception handling in addRule.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void addInvalidRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('myStyle');\n"
            + "  var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "  var rules = s.cssRules || s.rules;\n"
            + "  try {\n"
            + "    if (s.addRule)\n"
            + "      s.addRule('.testStyle1;', '', 0);\n"
            + "    log('added');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}</script>\n"
            + "<style id='myStyle'></style>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Minimal test for insertRule.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "false", "0", "div", "color: red;", "2"})
    public void insertRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function doTest() {\n"
            + "    var f = document.getElementById('myStyle');\n"
            + "    var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "    var rules = s.cssRules || s.rules;\n"
            + "    log(rules.length);\n"
            + "    log(s.insertRule == undefined);\n"
            + "    if (s.insertRule) {\n"
            + "      log(s.insertRule('div { color: red; }', 0));\n"
            + "      log(rules[0].selectorText);\n"
            + "      log(rules[0].style.cssText);\n"
            + "    }\n"
            + "    log(rules.length);\n"
            + "  }\n"
            + "</script>\n"
            + "<style id='myStyle'>p { vertical-align:top }</style>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "false", "0", "div", "", "2"})
    public void insertRuleInvalidRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function doTest() {\n"
            + "    var f = document.getElementById('myStyle');\n"
            + "    var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "    var rules = s.cssRules || s.rules;\n"
            + "    log(rules.length);\n"
            + "    log(s.insertRule == undefined);\n"
            + "    if (s.insertRule) {\n"
            + "      log(s.insertRule('div {invalid}', 0));\n"
            + "      log(rules[0].selectorText);\n"
            + "      log(rules[0].style.cssText);\n"
            + "    }\n"
            + "    log(rules.length);\n"
            + "  }\n"
            + "</script>\n"
            + "<style id='myStyle'>p { vertical-align:top }</style>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that exception handling in insertRule.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void insertInvalidRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('myStyle');\n"
            + "  var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "  var rules = s.cssRules || s.rules;\n"
            + "  try {\n"
            + "    if (s.insertRule)\n"
            + "      s.insertRule('.testStyle1', 0);\n"
            + "    log('inserted');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}</script>\n"
            + "<style id='myStyle'></style>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Minimal test for removeRule / deleteRule.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "false", "false", "undefined", "1", "div", "color: red;"})
    public void removeRule_deleteRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('myStyle');\n"
            + "  var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "  var rules = s.cssRules || s.rules;\n"
            + "  log(rules.length);\n"
            + "  log(s.deleteRule == undefined);\n"
            + "  log(s.removeRule == undefined);\n"
            + "  if (s.deleteRule)\n"
            + "    log(s.deleteRule(0));\n"
            + "  else\n"
            + "    log(s.removeRule(0));\n"
            + "  log(rules.length);\n"
            + "  log(rules[0].selectorText);\n"
            + "  log(rules[0].style.cssText);\n"
            + "}</script>\n"
            + "<style id='myStyle'>p { vertical-align:top } div { color: red; }</style>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test exception handling in deletRule / removeRule.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void deleteRuleInvalidParam() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('myStyle');\n"
            + "  var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "  var rules = s.cssRules || s.rules;\n"
            + "  try {\n"
            + "    if (s.deleteRule)\n"
            + "      s.deleteRule(19);\n"
            + "    else\n"
            + "      s.removeRule(19);\n"
            + "    log('deleted');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}</script>\n"
            + "<style id='myStyle'></style>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "1", "div", "color: red;"})
    public void deleteRuleIgnored() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('myStyle');\n"
            + "  var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "  var rules = s.cssRules || s.rules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    if (s.deleteRule)\n"
            + "      s.deleteRule(0);\n"
            + "    else\n"
            + "      s.removeRule(0);\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n"
            + "    log(rules[0].style.cssText);\n"
            + "  } catch(err) { logEx(e); }\n"
            + "}</script>\n"
            + "<style id='myStyle'>\n"
            + "  p { vertical-align:top }\n"
            + "  @unknown div { color: red; }\n"
            + "  div { color: red; }\n"
            + "</style>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "1", "p", "vertical-align: top;"})
    public void deleteRuleIgnoredLast() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('myStyle');\n"
            + "  var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "  var rules = s.cssRules || s.rules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    if (s.deleteRule)\n"
            + "      s.deleteRule(1);\n"
            + "    else\n"
            + "      s.removeRule(1);\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n"
            + "    log(rules[0].style.cssText);\n"
            + "  } catch(err) { logEx(e); }\n"
            + "}</script>\n"
            + "<style id='myStyle'>\n"
            + "  p { vertical-align:top }\n"
            + "  @unknown div { color: red; }\n"
            + "  div { color: red; }\n"
            + "</style>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that CSSParser can handle leading whitespace in insertRule.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", ".testStyleDef", "height: 42px;", ".testStyle", "width: 24px;"})
    public void insertRuleLeadingWhitespace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('myStyle');\n"
            + "  var s = f.sheet ? f.sheet : f.styleSheet;\n"
            + "  var rules = s.cssRules || s.rules;\n"
            + "  if (s.insertRule) {\n"
            + "    s.insertRule('.testStyle { width: 24px; }', 0);\n"
            + "    s.insertRule(' .testStyleDef { height: 42px; }', 0);\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n"
            + "    log(rules[0].style.cssText);\n"
            + "    log(rules[1].selectorText);\n"
            + "    log(rules[1].style.cssText);\n"
            + "  }\n"
            + "}</script>\n"
            + "<style id='myStyle'></style>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"false", "false", "true", "true", "false"})
    public void langCondition() throws Exception {
        final String htmlSnippet = "<div id='elt2' lang='en'></div>\n"
                + "  <div id='elt3' lang='en-GB'></div>\n"
                + "  <div id='elt4' lang='english'></div>\n";
        doTest(":lang(en)", htmlSnippet);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"false", "false", "true", "false", "true"})
    public void langConditionParent() throws Exception {
        final String htmlSnippet =
                "<div id='elt2' lang='en'>\n"
                + "  <div id='elt3' lang='de'></div>\n"
                + "  <div id='elt4' ></div>\n"
                + "</div>\n";
        doTest(":lang(en)", htmlSnippet);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"true", "false"})
    public void css2_root() throws Exception {
        doTest(":root", "");
    }

    /**
     * CSS3 pseudo selector :not is not yet supported.
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"true", "true", "false"})
    public void css3_not() throws Exception {
        doTest(":not(span)", "<span id='elt2'></span>");
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"false", "false", "true", "false", "true", "true", "true", "true"})
    public void css3_enabled() throws Exception {
        final String htmlSnippet = "<input id='elt2'>\n"
            + "<input id='elt3' disabled>\n"
            + "<input id='elt4' type='checkbox'>\n"
            + "<button id='elt5' ></button>\n"
            + "<select id='elt6' ></select>\n"
            + "<textarea id='elt7' ></textarea>\n";
        doTest(":enabled", htmlSnippet);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"false", "false", "true", "false", "true", "true", "true", "true"})
    public void css3_disabled() throws Exception {
        final String htmlSnippet = "<input id='elt2' disabled>\n"
            + "<input id='elt3'>\n"
            + "<input id='elt4' type='checkbox' disabled>\n"
            + "<button id='elt5' disabled></button>\n"
            + "<select id='elt6' disabled></select>\n"
            + "<textarea id='elt7' disabled></textarea>\n";
        doTest(":disabled", htmlSnippet);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"false", "false", "false", "false", "true", "false", "true", "false"})
    public void css3_checked() throws Exception {
        final String htmlSnippet = "  <input id='elt2'>\n"
            + "  <input id='elt3' checked>\n"
            + "  <input id='elt4' type='checkbox' checked>\n"
            + "  <input id='elt5' type='checkbox'>\n"
            + "  <input id='elt6' type='radio' checked>\n"
            + "  <input id='elt7' type='radio'>\n";
        doTest(":checked", htmlSnippet);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"false", "false", "true", "false", "false", "false", "true", "true", "false", "false"})
    public void css3_required() throws Exception {
        final String htmlSnippet =
            "  <input id='elt2' required>\n"
            + "  <input id='elt3' type='text'>\n"
            + "  <select id='elt4'></select>\n"
            + "  <textarea id='elt5'></textarea>\n"
            + "  <textarea id='elt6' required=false></textarea>\n"
            + "  <textarea id='elt7' required=true></textarea>\n"
            + "  <div id='elt8'></div>\n"
            + "  <div id='elt9' required=true></div>\n";
        doTest(":required", htmlSnippet);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"false", "false", "false", "true", "true", "true", "false", "false", "false", "false"})
    public void css3_optional() throws Exception {
        final String htmlSnippet =
            "  <input id='elt2' required>\n"
            + "  <input id='elt3' type='text'>\n"
            + "  <select id='elt4'></select>\n"
            + "  <textarea id='elt5'></textarea>\n"
            + "  <textarea id='elt6' required=false></textarea>\n"
            + "  <textarea id='elt7' required=true></textarea>\n"
            + "  <div id='elt8'></div>\n"
            + "  <div id='elt9' required=true></div>\n";
        doTest(":optional", htmlSnippet);
    }

    private void doTest(final String cssSelector, final String htmlSnippet) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html id='elt0'><head>\n"
                + "<style>\n"
                + cssSelector + " { z-index: 10 }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var getStyle = function(e) {\n"
                + "      return window.getComputedStyle(e, '');\n"
                + "    };\n"
                + "    var i = 0;\n"
                + "    while (true) {\n"
                + "      var elt = document.getElementById('elt' + i++);\n"
                + "      if (!elt) return;\n"
                + "      log(getStyle(elt).zIndex == 10);\n"
                + "    }\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "  <div id='elt1'></div>\n"
                + htmlSnippet
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test for handling priority !important.
     * @see <a href="http://sf.net/support/tracker.php?aid=2880057">Bug 2880057</a>
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("width=100")
    public void important() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var e = document.getElementById('style1');\n"
            + "  log('width=' + e.clientWidth);\n"
            + "}\n"
            + "</script>\n"
            + "<style>\n"
            + "#style1 {left: 25px; width: 100px !important;}\n"
            + "#style1 {position: absolute; left: 100px; width: 50px; height: 50px;}\n"
            + "</style>\n"
            + "</head><body onload='doTest()'>\n"
            + "<div id='style1'>Hello</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for handling/ignoring @font-face.
     * see bug 2984265
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("none")
    public void fontFace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var e = document.getElementById('div1');\n"
            + "  var s = window.getComputedStyle(e, '');\n"
            + "  log(s.display);\n"
            + "}\n"
            + "</script>\n"
            + "<style>\n"
            + "  @font-face { font-family: YanoneKaffeesatz; src: url(/YanoneKaffeesatz-Regular.otf); }\n"
            + "  body { font-family: YanoneKaffeesatz; }\n"
            + "  div { display: none; }\n"
            + "</style>\n"
            + "</head><body onload='doTest()'>\n"
            + "<div id='div1'>invisible</div>\n"
            + "visible\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that the rule with higher specificity wins.
     * @throws Exception on test failure
     */
    @Test
    @Alerts("60")
    public void rulePriority_specificity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "div { z-index: 60 }\n"
            + "* { z-index: 10 }\n"
            + "</style></head>\n"
            + "<body>\n"
            + "<div id='it'>hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var getStyle = function(e) {\n"
            + "    return window.getComputedStyle(e, '');\n"
            + "  };\n"
            + "  log(getStyle(document.getElementById('it')).zIndex);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that the rule with higher specificity wins. More complete case.
     * @throws Exception on test failure
     */
    @Test
    @Alerts("60")
    public void rulePriority_specificity2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + ".classA .classB .classC { z-index: 60 }\n"
            + ".classA .classC { z-index: 10 }\n"
            + "</style></head>\n"
            + "<body>\n"
            + "<div class='classA'>\n"
            + "<div class='classB'>\n"
            + "<div id='it' class='classC'>hello</div>\n"
            + "</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var getStyle = function(e) {\n"
            + "    return window.getComputedStyle(e, '');\n"
            + "  };\n"
            + "  log(getStyle(document.getElementById('it')).zIndex);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that the last one wins when selectors have the same specificity.
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"10", "10"})
    public void rulePriority_position() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + ".classA { z-index: 60 }\n"
            + ".classB { z-index: 10 }\n"
            + "</style></head>\n"
            + "<body>\n"
            + "<div id='it1' class='classA classB'>hello</div>\n"
            + "<div id='it2' class='classA classB'>hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var getStyle = function(e) {\n"
            + "    return window.getComputedStyle(e, '');\n"
            + "  };\n"
            + "  log(getStyle(document.getElementById('it1')).zIndex);\n"
            + "  log(getStyle(document.getElementById('it2')).zIndex);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnStyleTag_noMedia() throws Exception {
        mediaOnStyleTag("");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnStyleTag_whitespace() throws Exception {
        mediaOnStyleTag(" ");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnStyleTag_all() throws Exception {
        mediaOnStyleTag("all");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnStyleTag_screen() throws Exception {
        mediaOnStyleTag("screen");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaOnStyleTag_print() throws Exception {
        mediaOnStyleTag("print");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnStyleTag_print_not() throws Exception {
        mediaOnStyleTag("not print");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnStyleTag_multipleWithScreen() throws Exception {
        mediaOnStyleTag("print, screen, tv");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaOnStyleTag_multipleWithoutScreen() throws Exception {
        mediaOnStyleTag("print, projection, tv");
    }

    private void mediaOnStyleTag(final String media) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style media='" + media + "'> div { display: none }</style>\n"
            + "</head><body>\n"
            + "<div id='d'>hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var getStyle = function(e) {\n"
            + "    return window.getComputedStyle(e, '');\n"
            + "  };\n"
            + "  log(getStyle(document.getElementById('d')).display);\n"
            + "  log(document.styleSheets.length);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnLinkTag_noMedia() throws Exception {
        mediaOnLinkTag("");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnLinkTag_whitespace() throws Exception {
        mediaOnLinkTag(" ");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnLinkTag_all() throws Exception {
        mediaOnLinkTag("all");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnLinkTag_screen() throws Exception {
        mediaOnLinkTag("screen");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "0"})
    public void mediaOnLinkTag_notScreen() throws Exception {
        mediaOnLinkTag("print");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaOnLinkTag_multipleWithScreen() throws Exception {
        mediaOnLinkTag("print, screen, tv");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "0"})
    public void mediaOnLinkTag_multipleWithoutScreen() throws Exception {
        mediaOnLinkTag("print, projection, tv");
    }

    private void mediaOnLinkTag(final String media) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' media='" + media + "' href='" + URL_SECOND + "'></link>\n"
            + "</head><body>\n"
            + "<div id='d'>hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var getStyle = function(e) {\n"
            + "    return window.getComputedStyle(e, '');\n"
            + "  };\n"
            + "  log(getStyle(document.getElementById('d')).display);\n"
            + "  log(document.styleSheets.length);\n"
            + "</script></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, "div { display: none }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_screen() throws Exception {
        mediaRule("screen");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_notScreen() throws Exception {
        mediaRule("print");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_multipleWithScreen() throws Exception {
        mediaRule("print, screen, tv");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_multipleWithoutScreen() throws Exception {
        mediaRule("print, projection, tv");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_width() throws Exception {
        mediaRule("screen and (max-width: 123px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_max_width_match() throws Exception {
        mediaRule("screen and (max-width: 10000px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_width_invalid() throws Exception {
        mediaRule("screen and (max-width: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_width_without_unit() throws Exception {
        mediaRule("screen and (max-width: 10000)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_width_without_value() throws Exception {
        mediaRule("screen and (max-width)");
        mediaRule("screen and (max-width:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_width() throws Exception {
        mediaRule("screen and (min-width: 10000px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_min_width_match() throws Exception {
        mediaRule("screen and (min-width: 123px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_width_invalid() throws Exception {
        mediaRule("screen and (min-width: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_width_without_unit() throws Exception {
        mediaRule("screen and (min-width: 123)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_width_calc() throws Exception {
        mediaRule("screen and (max-width: calc(123px - 0.02px))");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_max_width_calc_match() throws Exception {
        mediaRule("screen and (max-width: calc(10000px - 0.02px))");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_width_calc() throws Exception {
        mediaRule("screen and (min-width: calc(10000px - 1px))");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_min_width_calc_match() throws Exception {
        mediaRule("screen and (min-width: calc(123px + 1px))");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_max_width_min_match() throws Exception {
        mediaRule("screen and (max-width: min(10000px, 20000px))");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_width_max() throws Exception {
        mediaRule("screen and (min-width: max(123px, 10000px))");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_min_width_clamp_match() throws Exception {
        mediaRule("screen and (min-width: clamp(100px, 123px, 200px))");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_width_without_value() throws Exception {
        mediaRule("screen and (min-width)");
        mediaRule("screen and (min-width:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_device_width() throws Exception {
        mediaRule("screen and (max-device-width: 123px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_max_device_width_match() throws Exception {
        mediaRule("screen and (max-device-width: 10000px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_device_width_invalid() throws Exception {
        mediaRule("screen and (max-device-width: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_device_width_without_unit() throws Exception {
        mediaRule("screen and (max-device-width: 10000)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_device_width_without_value() throws Exception {
        mediaRule("screen and (max-device-width)");
        mediaRule("screen and (max-device-width:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_device_width() throws Exception {
        mediaRule("screen and (min-device-width: 10000px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_min_device_width_match() throws Exception {
        mediaRule("screen and (min-device-width: 123px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_device_width_invalid() throws Exception {
        mediaRule("screen and (min-device-width: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_device_width_without_unit() throws Exception {
        mediaRule("screen and (min-device-width: 123)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_device_width_without_value() throws Exception {
        mediaRule("screen and (min-device-width)");
        mediaRule("screen and (min-device-width:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_height() throws Exception {
        mediaRule("screen and (max-height: 123px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_max_height_match() throws Exception {
        mediaRule("screen and (max-height: 10000px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_height_invalid() throws Exception {
        mediaRule("screen and (max-height: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_height_without_unit() throws Exception {
        mediaRule("screen and (max-height: 10000)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_height_without_value() throws Exception {
        mediaRule("screen and (max-height)");
        mediaRule("screen and (max-height:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_height() throws Exception {
        mediaRule("screen and (min-height: 10000px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_min_height_match() throws Exception {
        mediaRule("screen and (min-height: 123px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_height_invalid() throws Exception {
        mediaRule("screen and (min-height: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_height_without_unit() throws Exception {
        mediaRule("screen and (min-height: 123)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_height_without_value() throws Exception {
        mediaRule("screen and (min-height)");
        mediaRule("screen and (min-height:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_device_height() throws Exception {
        mediaRule("screen and (max-device-height: 123px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_max_device_height_match() throws Exception {
        mediaRule("screen and (max-device-height: 10000px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_device_height_invalid() throws Exception {
        mediaRule("screen and (max-device-height: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_device_height_without_unit() throws Exception {
        mediaRule("screen and (max-device-height: 10000)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_device_height_without_value() throws Exception {
        mediaRule("screen and (max-device-height)");
        mediaRule("screen and (max-device-height:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_device_height() throws Exception {
        mediaRule("screen and (min-device-height: 10000px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_min_device_height_match() throws Exception {
        mediaRule("screen and (min-device-height: 123px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_device_height_invalid() throws Exception {
        mediaRule("screen and (min-device-height: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_device_height_without_unit() throws Exception {
        mediaRule("screen and (min-device-height: 123)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_device_height_without_value() throws Exception {
        mediaRule("screen and (min-device-height)");
        mediaRule("screen and (min-device-height:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_resolution() throws Exception {
        mediaRule("screen and (resolution: 4dpi)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_resolution_match() throws Exception {
        mediaRule("screen and (resolution: 96dpi)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_resolution_invalid() throws Exception {
        mediaRule("screen and (resolution: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_resolution_without_unit() throws Exception {
        mediaRule("screen and (resolution: 96)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_resolution_without_value() throws Exception {
        mediaRule("screen and (resolution)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_resolution_without_value_empty() throws Exception {
        mediaRule("screen and (resolution:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_resolution() throws Exception {
        mediaRule("screen and (max-resolution: 90dpi)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_max_resolution_match() throws Exception {
        mediaRule("screen and (max-resolution: 10000dpi)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_resolution_invalid() throws Exception {
        mediaRule("screen and (max-resolution: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_resolution_without_unit() throws Exception {
        mediaRule("screen and (max-resolution: 10000)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_resolution_without_value() throws Exception {
        mediaRule("screen and (max-resolution)");
        mediaRule("screen and (max-resolution:)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_resolution() throws Exception {
        mediaRule("screen and (min-resolution: 10000dpi)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_min_resolution_match() throws Exception {
        mediaRule("screen and (min-resolution: 10dpi)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_resolution_invalid() throws Exception {
        mediaRule("screen and (min-resolution: 5kilo)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_resolution_without_unit() throws Exception {
        mediaRule("screen and (min-resolution: 10)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_resolution_without_value() throws Exception {
        mediaRule("screen and (min-resolution)");
        mediaRule("screen and (min-resolution:)");
    }

    /**
     * 'x' is an alias for 'dppx'.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_min_resolution_x() throws Exception {
        mediaRule("screen and (min-resolution: 0.5x)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_min_resolution_x_noMatch() throws Exception {
        mediaRule("screen and (min-resolution: 100x)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_max_resolution_x() throws Exception {
        mediaRule("screen and (max-resolution: 100x)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_max_resolution_x_noMatch() throws Exception {
        mediaRule("screen and (max-resolution: 0.5x)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_portrait() throws Exception {
        mediaRule("screen and (orientation: portrait)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_portrait_not() throws Exception {
        mediaRule("not screen and (orientation: portrait)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_landscape() throws Exception {
        mediaRule("screen and (orientation: landscape)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_landscape_not() throws Exception {
        mediaRule("not screen and (orientation: landscape)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_invalidOrientation() throws Exception {
        mediaRule("screen and (orientation: unknown)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "1"})
    public void mediaRule_orientation_without_value() throws Exception {
        mediaRule("screen and (orientation)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "1"})
    public void mediaRule_orientation_without_value_empty() throws Exception {
        mediaRule("screen and (orientation:)");
    }

    private void mediaRule(final String media) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <style> @media " + media + " { div { display: none } }</style>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <div id='d'>hello</div>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    var getStyle = function(e) {\n"
            + "      return window.getComputedStyle(e, '');\n"
            + "    };\n"
            + "    log(getStyle(document.getElementById('d')).display);\n"
            + "    log(document.styleSheets.length);\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("rgb(255, 0, 0)")
    public void veryBig() throws Exception {
        // the cache of the real browsers is used for all the tests
        final String id = UUID.randomUUID().toString();
        final String cssFile = "style-" + id + ".css";
        final String targetFile = "style2-" + id + ".css";

        final WebDriver driver = getWebDriver();

        int maxInMemory = 0;
        if (driver instanceof HtmlUnitDriver) {
            final WebClient webClient = getWebClient();
            maxInMemory = webClient.getOptions().getMaxInMemory();
        }

        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <link href='" + URL_FIRST + cssFile + "' rel='stylesheet'></link>\n"
            + "  </head>\n"
            + "  <body>\n"
            + "    <a href='second.html'>second page</a>\n"
            + "  </body>\n"
            + "</html>";

        final String html2 = "<html>\n"
                + "  <head>\n"
                + "    <link href='" + URL_FIRST + cssFile + "' rel='stylesheet'></link>\n"
                + "  </head>\n"
                + "  <body class='someRed'>\n"
                + "    <script>\n"
                + "      var getStyle = function(e) {\n"
                + "        return window.getComputedStyle(e, '');\n"
                + "      };\n"
                + "      alert(getStyle(document.body).color);\n"
                + "    </script>\n"
                + "  </body>\n"
                + "</html>";

        final MockWebConnection conn = getMockWebConnection();
        final List<NameValuePair> headers2 = new ArrayList<>();
        headers2.add(new NameValuePair("Last-Modified", "Sun, 15 Jul 2007 20:46:27 GMT"));
        final String bigContent = ".someRed { color: red; }" + StringUtils.repeat(' ', maxInMemory);
        conn.setResponse(new URL(URL_FIRST, targetFile), bigContent, 200, "OK", MimeType.TEXT_CSS, headers2);
        conn.setResponse(new URL(URL_FIRST, "second.html"), html2);

        final List<NameValuePair> headers1 = new ArrayList<>();
        headers1.add(new NameValuePair("Location", targetFile));
        conn.setResponse(new URL(URL_FIRST, cssFile), "", 302, "Moved", MimeType.TEXT_CSS, headers1);

        loadPage2(html, new URL(URL_FIRST, "test.html"));
        driver.findElement(By.linkText("second page")).click();
        verifyAlerts(driver, getExpectedAlerts());
    }

    /**
     * Test that calling insertRule before retrieving the rules works.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("inserted")
    public void insertRuleWithoutGetRules() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function doTest() {\n"
                + "  var f = document.getElementById('myStyle');\n"
                + "  var s = f.sheet ? f.sheet : f.styleSheet;\n"
                + "  try {\n"
                + "    if (s.insertRule) {\n"
                + "      s.insertRule('.testStyle1 { color: red; }', 0);\n"
                + "    } else {\n"
                + "      s.addRule('.testStyle1', 'color: red;', 0);\n"
                + "    }\n"
                + "    log('inserted');\n"
                + "  } catch(err) { logEx(e); }\n"
                + "}</script>\n"
                + "<style id='myStyle'></style>\n"
                + "</head>\n"
                + "<body onload='doTest()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isDisplayed() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  .tab div {\n"
                + "    display: none;\n"
                + "  }\n"
                + "\n"
                + "  .tab div:target {\n"
                + "    display: block;\n"
                + "  }\n"
                + "</style></head><body>\n"
                + "<div class='tab'>\n"
                + "  <div id='anchor'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</div>\n"
                + "</body></html>";
        getMockWebConnection().setDefaultResponse(html);
        final WebDriver webDriver = loadPage2(html);
        assertFalse(webDriver.findElement(By.id("anchor")).isDisplayed());
        webDriver.get(URL_FIRST + "#anchor");
        assertTrue(webDriver.findElement(By.id("anchor")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexLowercaseElement() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  div { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <div id='di'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertFalse(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexUppercaseElement() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  div { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <DIV id='di'>\n"
                + "    <p>Content</p>\n"
                + "  </DIV>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertFalse(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexUppercaseRule() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  DIV { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <div id='di'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertFalse(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexLowercaseClass() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  .cls { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <div id='di' class='cls'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertFalse(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexUppercaseElementClass() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  .cls { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <div id='di' class='CLS'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertTrue(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexUppercaseRuleClass() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  .CLS { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <div id='di' class='cls'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertTrue(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexUppercaseClass() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  .CLS { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <div id='di' class='CLS'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertFalse(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexLowercase2Class() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  div.cls { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <div id='di' class='cls'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertFalse(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexUppercase2ElementClass() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  div.cls { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <DIV id='di' class='CLS'>\n"
                + "    <p>Content</p>\n"
                + "  </DIV>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertTrue(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexUppercase2RuleClass() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  div.CLS { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <diV id='di' class='cls'>\n"
                + "    <p>Content</p>\n"
                + "  </diV>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertTrue(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void indexUppercase2Class() throws Exception {
        final String html = "<!DOCTYPE html>\n"
                + "<head>\n"
                + "<style>\n"
                + "  DiV.CLS { display: none; }\n"
                + "</style>"
                + "</head>\n"
                + "<body>\n"
                + "  <div id='di' class='CLS'>\n"
                + "    <p>Content</p>\n"
                + "  </div>\n"
                + "</body></html>";

        final WebDriver webDriver = loadPage2(html);
        assertFalse(webDriver.findElement(By.id("di")).isDisplayed());
    }

    /**
     * Test for #1300.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void brokenExternalCSS() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' type='text/css' href='" + URL_SECOND + "'/>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(document.body.currentStyle);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";

        getMockWebConnection().setResponse(URL_SECOND, "body { font-weight: 900\\9; }");
        loadPageVerifyTitle2(html);
    }

    /**
     * Test for #941.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    @HtmlUnitNYI(
            CHROME = {"true", "true"},
            EDGE = {"true", "true"},
            FF = {"true", "true"},
            FF_ESR = {"true", "true"})
    public void widthHeightPercent() throws Exception {
        widthHeightPercent(DOCTYPE_HTML);
    }

    /**
     * Test for #941.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void widthHeightPercentQuirks() throws Exception {
        widthHeightPercent("");
    }

    private void widthHeightPercent(final String doctype) throws Exception {
        final String html = doctype
            + "<html>\n"
            + "  <head>"
            + "    <style>#testDiv { width: 50%; height: 50%; background-color: blue; }</style>\n"
            + "  </head>"
            + "  <body>\n"
            + "    <div id='testDiv'>Test Div</div>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  let elem = document.getElementById('testDiv');\n"
            + "  let sty = window.getComputedStyle(elem, null);\n"
            + "  let w = (window.innerWidth / 2) - parseInt(sty.width, 10);\n"
            + "  log(10 > w);\n"
            + "  let h = (window.innerHeight / 2) - parseInt(sty.height, 10);\n"
            + "  log(10 > h);\n"
            + "</script>\n"

            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for #942.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "break at: 10 664.25 / 621",
            EDGE = "break at: 10 664.25 / 630",
            FF = "break at: 10 675.2000122070312 / 674",
            FF_ESR = "break at: 10 675.2000122070312 / 674")
    @HtmlUnitNYI(CHROME = "break at: 16 637 / 605",
            EDGE = "break at: 16 637 / 605",
            FF = "break at: 15 616 / 605",
            FF_ESR = "break at: 15 616 / 605")
    public void endlessLoop() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>"
            + "  </head>"
            + "  <body>\n"
            + "    <h1>Scroll me</h1>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION

            + "  var lastBottom = 0;\n"
            + "  for (let i = 0; i < 70; i++) {\n"
            + "    let windowRelativeBottom = document.documentElement.getBoundingClientRect().bottom;\n"
            + "    let stop = document.documentElement.clientHeight;"
            + "    if (windowRelativeBottom > stop) {\n"
            + "      log('break at: ' + i + ' ' + windowRelativeBottom + ' / ' + stop);\n"
            + "      break;\n"
            + "    }\n"
            + "    if (lastBottom >= windowRelativeBottom) {\n"
            + "      log('error at: ' + i + ' ' + windowRelativeBottom + ' / ' + lastBottom);\n"
            + "      break;\n"
            + "    }\n"
            + "    lastBottom = windowRelativeBottom;\n"

            + "    document.body.insertAdjacentHTML('beforeend', '<h1>H 1</h1>');\n"
            + "  }\n"
            + "</script>\n"

            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "", "true"})
    public void sheetMedia_styleWithoutMedia() throws Exception {
        sheetMedia("<style>div { color: red }</style>\n");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "screen, print", "true"})
    public void sheetMedia_style() throws Exception {
        sheetMedia("<style media='screen, print'>div { color: red }</style>\n");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "print", "true"})
    public void sheetMedia_link() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "simple.css"), "div { color: red }", "text/css");
        sheetMedia("<link rel='stylesheet' href='simple.css' media='print'>\n");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "print", "2", "screen, print"})
    public void sheetMedia_attributeChanged() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='s' media='print'>div { color: red }</style>\n"
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var sheet = document.getElementById('s').sheet;\n"
            + "  var media = sheet.media;\n"
            + "  log(media.length);\n"
            + "  log(media.mediaText);\n"
            + "  document.getElementById('s').media = 'screen, print';\n"
            + "  sheet = document.getElementById('s').sheet;\n"
            + "  log(sheet.media.length);\n"
            + "  log(sheet.media.mediaText);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    private void sheetMedia(final String sheet) throws Exception {
        // a link with a not matching media does not block the scripts;
        // the stylesheet is available after the load event
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + sheet
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.onload = function() {\n"
            + "    var media = document.styleSheets[0].media;\n"
            + "    log(media.length);\n"
            + "    log(media.mediaText);\n"
            + "    log(media === document.styleSheets[0].media);\n"
            + "  };\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"text/css", "text/css", "text/css"})
    public void sheetType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='s1'>#tester { color: red; }</style>\n"
            + "<style id='s2' title='green'>@import url('imp.css');</style>\n"
            + "</head><body>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "log(document.styleSheets[0].type);\n"
            + "log(document.styleSheets[1].cssRules[0].styleSheet.type);\n"
            + "log(new CSSStyleSheet().type);\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "imp.css"), "p { color: blue; }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "green", "null"})
    public void sheetTitle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='s1'>#tester { color: red; }</style>\n"
            + "<style id='s2' title='green'>@import url('imp.css');</style>\n"
            + "</head><body>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "log(document.styleSheets[0].title);\n"
            + "log(document.styleSheets[1].title);\n"
            + "log(document.styleSheets[1].cssRules[0].styleSheet.title);\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "imp.css"), "p { color: blue; }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * An empty title attribute is no title.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("null")
    public void sheetTitleEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='s1'>#tester { color: red; }</style>\n"
            + "<style id='s2' title='green'>@import url('imp.css');</style>\n"
            + "</head><body>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "document.getElementById('s1').title = '';\n"
            + "log(document.styleSheets[0].title);\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "imp.css"), "p { color: blue; }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object CSSImportRule]", "true", "true", "null"})
    public void sheetOwnerRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='s1'>#tester { color: red; }</style>\n"
            + "<style id='s2' title='green'>@import url('imp.css');</style>\n"
            + "</head><body>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "log(document.styleSheets[0].ownerRule);\n"
            + "log(document.styleSheets[0].parentStyleSheet);\n"
            + "var imported = document.styleSheets[1].cssRules[0].styleSheet;\n"
            + "log(imported.ownerRule);\n"
            + "log(imported.ownerRule === document.styleSheets[1].cssRules[0]);\n"
            + "log(imported.parentStyleSheet === document.styleSheets[1]);\n"
            + "log(imported.ownerNode);\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "imp.css"), "p { color: blue; }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * Disabling the stylesheet removes the styles; the style element reflects the state.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "rgb(255, 0, 0)", "true", "true", "rgb(0, 0, 0)", "false", "false", "rgb(255, 0, 0)"})
    public void sheetDisabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='s1'>#tester { color: red; }</style>\n"
            + "<style id='s2' title='green'>@import url('imp.css');</style>\n"
            + "</head><body>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var sheet = document.styleSheets[0];\n"
            + "var tester = document.getElementById('tester');\n"
            + "log(sheet.disabled);\n"
            + "log(getComputedStyle(tester).color);\n"
            + "sheet.disabled = true;\n"
            + "log(sheet.disabled);\n"
            + "log(document.getElementById('s1').disabled);\n"
            + "log(getComputedStyle(tester).color);\n"
            + "document.getElementById('s1').disabled = false;\n"
            + "log(sheet.disabled);\n"
            + "log(document.getElementById('s1').disabled);\n"
            + "log(getComputedStyle(tester).color);\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "imp.css"), "p { color: blue; }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "true"})
    public void sheetDisabledConstructed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='s1'>#tester { color: red; }</style>\n"
            + "<style id='s2' title='green'>@import url('imp.css');</style>\n"
            + "</head><body>\n"
            + "<div id='tester'>tester</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var sheet = new CSSStyleSheet();\n"
            + "log(sheet.disabled);\n"
            + "sheet.disabled = true;\n"
            + "log(sheet.disabled);\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "imp.css"), "p { color: blue; }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * Two style elements with the same content are independent (the parsed css is cached).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "2"})
    public void sameInlineStyleInsertRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var css = '.x { color: red; } @media screen { .x { margin: 1px; } }';\n"
            + "  for (var i = 0; i < 2; i++) {\n"
            + "    var style = document.createElement('style');\n"
            + "    style.appendChild(document.createTextNode(css));\n"
            + "    document.body.appendChild(style);\n"
            + "  }\n"
            + "  var div = document.createElement('div');\n"
            + "  div.className = 'x';\n"
            + "  document.body.appendChild(div);\n"
            + "  var sheet1 = document.styleSheets[0];\n"
            + "  var sheet2 = document.styleSheets[1];\n"
            + "  sheet1.insertRule('.y { color: blue; }', 0);\n"
            + "  log(sheet1.cssRules.length);\n"
            + "  log(sheet2.cssRules.length);\n"
            + "  sheet2.deleteRule(0);\n"
            + "  sheet2.insertRule('.z { }', 0);\n"
            + "  sheet1.deleteRule(0);\n"
            + "  log(sheet1.cssRules.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Two style elements with the same content are independent (the parsed css is cached).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({".x { color: red; }", "rgb(255, 0, 0)", ".x { color: green; }", "rgb(0, 0, 255)"})
    public void sameInlineStyleChangeRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var css = '.x { color: red; } @media screen { .x { margin: 1px; } }';\n"
            + "  for (var i = 0; i < 2; i++) {\n"
            + "    var style = document.createElement('style');\n"
            + "    style.appendChild(document.createTextNode(css));\n"
            + "    document.body.appendChild(style);\n"
            + "  }\n"
            + "  var div = document.createElement('div');\n"
            + "  div.className = 'x';\n"
            + "  document.body.appendChild(div);\n"
            + "  var sheet1 = document.styleSheets[0];\n"
            + "  var sheet2 = document.styleSheets[1];\n"
            + "  sheet1.cssRules[0].style.color = 'green';\n"
            + "  log(sheet2.cssRules[0].cssText);\n"
            + "  log(getComputedStyle(div).color);\n"
            + "  sheet2.cssRules[0].style.color = 'blue';\n"
            + "  log(sheet1.cssRules[0].cssText);\n"
            + "  log(getComputedStyle(div).color);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Two style elements with the same content are independent (the parsed css is cached).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "0", "1px"})
    public void sameInlineStyleChangeMediaRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var css = '.x { color: red; } @media screen { .x { margin: 1px; } }';\n"
            + "  for (var i = 0; i < 2; i++) {\n"
            + "    var style = document.createElement('style');\n"
            + "    style.appendChild(document.createTextNode(css));\n"
            + "    document.body.appendChild(style);\n"
            + "  }\n"
            + "  var div = document.createElement('div');\n"
            + "  div.className = 'x';\n"
            + "  document.body.appendChild(div);\n"
            + "  var sheet1 = document.styleSheets[0];\n"
            + "  var sheet2 = document.styleSheets[1];\n"
            + "  sheet1.cssRules[1].deleteRule(0);\n"
            + "  log(sheet2.cssRules[1].cssRules.length);\n"
            + "  log(sheet1.cssRules[1].cssRules.length);\n"
            + "  log(getComputedStyle(div).marginTop);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Two link elements with the same (cached) stylesheet are independent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1"})
    public void sameCachedLinkInsertRule() throws Exception {
        // the cache of the real browsers is used for all the tests
        final String cssFile = "style-" + UUID.randomUUID() + ".css";

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' href='" + cssFile + "'>\n"
            + "<link rel='stylesheet' href='" + cssFile + "'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.styleSheets[0].insertRule('.y { color: blue; }', 0);\n"
            + "    log(document.styleSheets[0].cssRules.length);\n"
            + "    log(document.styleSheets[1].cssRules.length);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Cache-Control", "max-age=600"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, cssFile), ".x { color: red; }",
                200, "OK", MimeType.TEXT_CSS, headers);

        loadPageVerifyTitle2(html);
    }

    /**
     * The changes made by a script are not visible for the next page using the same (cached) stylesheet.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "1", "2"})
    public void cachedLinkChangedByPreviousPage() throws Exception {
        // the cache of the real browsers is used for all the tests
        final String cssFile = "style-" + UUID.randomUUID() + ".css";

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<link rel='stylesheet' href='" + cssFile + "'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var sheet = document.styleSheets[0];\n"
            + "    log(sheet.cssRules.length);\n"
            + "    sheet.insertRule('.y { color: blue; }', 0);\n"
            + "    log(sheet.cssRules.length);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Cache-Control", "max-age=600"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, cssFile), ".x { color: red; }",
                200, "OK", MimeType.TEXT_CSS, headers);

        final String[] expected = getExpectedAlerts();
        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, expected[0], expected[1]);

        getMockWebConnection().setResponse(new URL(URL_FIRST, "page2.html"), html);
        driver.get(new URL(URL_FIRST, "page2.html").toExternalForm());
        verifyTitle2(driver, expected[2], expected[3]);

        // the stylesheet is taken from the cache
        assertEquals(1L, getMockWebConnection().getRequestedUrls(URL_FIRST).stream()
                            .filter(cssFile::equals).count());
    }

    /**
     * The same inline style on two pages imports different stylesheets, because the url is relative.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 128, 0)"})
    public void sameInlineStyleWithImport() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>@import url('imp.css');</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(getComputedStyle(document.getElementById('tester')).color);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><p id='tester'>HtmlUnit</p></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "a/imp.css"), "p { color: red; }", MimeType.TEXT_CSS);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "b/imp.css"), "p { color: green; }", MimeType.TEXT_CSS);

        final String[] expected = getExpectedAlerts();
        final WebDriver driver = loadPage2(html, new URL(URL_FIRST, "a/index.html"));
        verifyTitle2(driver, expected[0]);

        getMockWebConnection().setResponse(new URL(URL_FIRST, "b/index.html"), html);
        driver.get(new URL(URL_FIRST, "b/index.html").toExternalForm());
        verifyTitle2(driver, expected[1]);
    }
}
