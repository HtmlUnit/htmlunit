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

import java.nio.charset.StandardCharsets;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for {@link HTMLStyleElement}.
 *
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Frank Danek
 */
public class HTMLStyleElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLStyleElement]", "[object CSSStyleSheet]", "undefined"})
    public void stylesheet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('myStyle');\n"
            + "  log(f);\n"
            + "  log(f.sheet);\n"
            + "  log(f.styleSheet);\n"
            + "}</script>\n"
            + "<style id='myStyle'>p: vertical-align:top</style>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * As of HtmlUnit-2.5 only the first child node of a STYLE was parsed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void styleChildren() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var doc = document;\n"
            + "  var style = doc.createElement('style');\n"
            + "  doc.documentElement.firstChild.appendChild(style);\n"
            + "  style.appendChild(doc.createTextNode('* { z-index: 0; }\\\n'));\n"
            + "  style.appendChild(doc.createTextNode('DIV { z-index: 10; position: absolute; }\\\n'));\n"
            + "  if (doc.styleSheets[0].cssRules)\n"
            + "    rules = doc.styleSheets[0].cssRules;\n"
            + "  else\n"
            + "    rules = doc.styleSheets[0].rules;\n"
            + "  log(rules.length);\n"
            + "}</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({".a > .t { }", ".b > .t { }", ".c > .t { }"})
    public void innerHtml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"

            + "<style id='style_none'>.a > .t { }</style>\n"
            + "<style type='text/test' id='style_text'>.b > .t { }</style>\n"
            + "<style type='text/html' id='style_html'>.c > .t { }</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  style = document.getElementById('style_none');\n"
            + "  log(style.innerHTML);\n"
            + "  style = document.getElementById('style_text');\n"
            + "  log(style.innerHTML);\n"
            + "  style = document.getElementById('style_html');\n"
            + "  log(style.innerHTML);\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "text/test", "text/css"})
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"

            + "<style id='style_none'>my { }</style>\n"
            + "<style type='text/test' id='style_text'>my { }</style>\n"
            + "<style type='text/css' id='style_css'>my { }</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  style = document.getElementById('style_none');\n"
            + "  log(style.type);\n"
            + "  style = document.getElementById('style_text');\n"
            + "  log(style.type);\n"
            + "  style = document.getElementById('style_css');\n"
            + "  log(style.type);\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "all", "screen, print,test"})
    public void media() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"

            + "<style id='style_none'>my { }</style>\n"
            + "<style media='all' id='style_all'>my { }</style>\n"
            + "<style media='screen, print,test' id='style_some'>my { }</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  style = document.getElementById('style_none');\n"
            + "  log(style.media);\n"
            + "  style = document.getElementById('style_all');\n"
            + "  log(style.media);\n"
            + "  style = document.getElementById('style_some');\n"
            + "  log(style.media);\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"all", "", "screen:screen", "priNT", "screen, print"})
    public void media_setter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"

            + "<style id='myStyle' media='all'>my { }</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  style = document.getElementById('myStyle');\n"

            + "  log(style.media);\n"

            + "  style.media = '';\n"
            + "  log(style.media);\n"

            + "  style.media = 'screen';\n"
            + "  log(style.media + ':' + style.attributes['media'].value);\n"

            + "  style.media = 'priNT';\n"
            + "  log(style.media);\n"

            + "  style.media = 'screen, print';\n"
            + "  log(style.media);\n"

            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined"})
    public void scoped() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"

            + "<style id='style_none'>my { }</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  style = document.getElementById('style_none');\n"
            + "  log(style.scoped);\n"
            + "  style = document.getElementById('style_scoped');\n"
            + "  log(style.scoped);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <style id='style_scoped' scoped>my { }</style>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "true", "false"})
    public void scoped_setter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"

            + "<style id='myStyle' media='all'>my { }</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  style = document.getElementById('myStyle');\n"

            + "  log(style.scoped);\n"

            + "  style.scoped = true;\n"
            + "  log(style.scoped);\n"

            + "  style.media = false;\n"
            + "  log(style.media);\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "text/css"})
    public void type_setter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='style_none'></style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  style = document.getElementById('style_none');\n"
            + "  log(style.type);\n"
            + "  style.type = 'text/css';\n"
            + "  log(style.type);\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 128, 0)", "false", "rgb(0, 0, 0)"})
    public void disabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='myStyle'> .abc { color: green; }</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var style = document.getElementById('myStyle');\n"
            + "  log(window.getComputedStyle(div, '').color);\n"
            + "  log(style.disabled);\n"
            + "  style.disabled = true;\n"
            + "  log(window.getComputedStyle(div, '').color);\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "  <div id='myDiv' class='abc'>abcd</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(0, 128, 0)", "rgb(0, 0, 255)"})
    public void styleInCdataXHtml() throws Exception {
        final String html =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            + "<!DOCTYPE html PUBLIC \n"
            + "  \"-//W3C//DTD XHTML 1.0 Strict//EN\" \n"
            + "  \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">\n"
            + "<html xmlns='http://www.w3.org/1999/xhtml' xmlns:xhtml='http://www.w3.org/1999/xhtml'>\n"
            + "<head>\n"
            + "  <style>\n"
            + "    //<![CDATA[\n"
            + "      #one {color: red;}\n"
            + "    //]]>\n"
            + "  </style>\n"
            + "  <style>/*<![CDATA[*/ #two {color: green;} /*]]>*/</style>\n"
            + "  <style>\n"
            + "    <![CDATA[\n"
            + "      #three {color: blue;}\n"
            + "    ]]>\n"
            + "  </style>\n"
            + "  <script>\n"

            // do not use LOG_TITLE_FUNCTION here
            + "    function log(msg) { window.document.title += msg + '\\u00a7'; }\n"
            + "    function doTest() {\n"
            + "      var div = document.getElementById('one');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "      div = document.getElementById('two');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "      div = document.getElementById('three');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <div id='one'>one</div>\n"
            + "  <div id='two'>two</div>\n"
            + "  <div id='three'>three</div>\n"
            + "</body></html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        final WebDriver driver = loadPage2(html, URL_FIRST, MimeType.APPLICATION_XHTML, StandardCharsets.UTF_8);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(0, 128, 0)", "rgb(0, 0, 255)"})
    public void scriptInCdataXml() throws Exception {
        final String html =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            + "<!DOCTYPE html PUBLIC \n"
            + "  \"-//W3C//DTD XHTML 1.0 Strict//EN\" \n"
            + "  \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">\n"
            + "<html xmlns='http://www.w3.org/1999/xhtml' xmlns:xhtml='http://www.w3.org/1999/xhtml'>\n"
            + "<head>\n"
            + "  <style>\n"
            + "    //<![CDATA[\n"
            + "      #one {color: red;}\n"
            + "    //]]>\n"
            + "  </style>\n"
            + "  <style>/*<![CDATA[*/ #two {color: green;} /*]]>*/</style>\n"
            + "  <style>\n"
            + "    <![CDATA[\n"
            + "      #three {color: blue;}\n"
            + "    ]]>\n"
            + "  </style>\n"
            + "  <script>\n"

            // do not use LOG_TITLE_FUNCTION here
            + "    function log(msg) { window.document.title += msg + '\\u00a7'; }\n"
            + "    function doTest() {\n"
            + "      var div = document.getElementById('one');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "      div = document.getElementById('two');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "      div = document.getElementById('three');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <div id='one'>one</div>\n"
            + "  <div id='two'>two</div>\n"
            + "  <div id='three'>three</div>\n"
            + "</body></html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        final WebDriver driver = loadPage2(html, URL_FIRST, MimeType.TEXT_XML, StandardCharsets.UTF_8);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(0, 128, 0)", "rgb(0, 0, 0)"})
    public void scriptInCdataHtml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <style>\n"
            + "    //<![CDATA[\n"
            + "      #one {color: red;}\n"
            + "    //]]>\n"
            + "  </style>\n"
            + "  <style>/*<![CDATA[*/ #two {color: green;} /*]]>*/</style>\n"
            + "  <style>\n"
            + "    <![CDATA[\n"
            + "      #three {color: blue;}\n"
            + "    ]]>\n"
            + "  </style>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var div = document.getElementById('one');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "      div = document.getElementById('two');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "      div = document.getElementById('three');\n"
            + "      log(window.getComputedStyle(div, null).color);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <div id='one'>one</div>\n"
            + "  <div id='two'>two</div>\n"
            + "  <div id='three'>three</div>\n"
            + "</body></html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#id { color: red }", ":before { content: \"</> HtmlUnit\" }"})
    public void innerHtml1() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <style>#id { color: red }</style>\n"
            + "    <script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "      function test() {\n"
            + "        var style = document.getElementsByTagName('style')[0];\n"
            + "        log(style.innerHTML);\n"
            + "        style.innerHTML = ':before { content: \"</> HtmlUnit\" }';\n"
            + "        log(style.innerHTML);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + LOG_TEXTAREA
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#id { color: red }", ":before { content: \"<span>Html</span>Unit\" }"})
    public void innerHtmlTag() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <style>#id { color: red }</style>\n"
            + "    <script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "      function test() {\n"
            + "        var style = document.getElementsByTagName('style')[0];\n"
            + "        log(style.innerHTML);\n"
            + "        style.innerHTML = ':before { content: \"<span>Html</span>Unit\" }';\n"
            + "        log(style.innerHTML);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + LOG_TEXTAREA
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", ":before { content: \"&lt;/> HtmlUnit\" }"})
    public void innerHtmlEscaping() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <style></style>\n"
            + "    <script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "      function test() {\n"
            + "        var style = document.getElementsByTagName('style')[0];\n"
            + "        log(style.innerHTML);\n"
            + "        style.innerHTML = ':before { content: \"&lt;/> HtmlUnit\" }';\n"
            + "        log(style.innerHTML);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + LOG_TEXTAREA
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"[object DOMTokenList]", "", "0", "render", "1", "true",
                       "render foo", "render foo", "2"},
            FF_ESR = "undefined")
    @HtmlUnitNYI(CHROME = {"[object DOMTokenList]", "null", "0", "render", "1", "true",
                           "render foo", "render foo", "2"},
            EDGE = {"[object DOMTokenList]", "null", "0", "render", "1", "true",
                    "render foo", "render foo", "2"},
            FF = {"[object DOMTokenList]", "null", "0", "render", "1", "true",
                  "render foo", "render foo", "2"})
    public void blocking() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style id='myStyle'></style>\n"
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var style = document.getElementById('myStyle');\n"
            + "  if (style.blocking) {\n"
            + "    log(Object.prototype.toString.call(style.blocking));\n"
            + "    log(style.blocking.value);\n"
            + "    log(style.blocking.length);\n"
            + "    style.setAttribute('blocking', 'render');\n"
            + "    log(style.blocking.value);\n"
            + "    log(style.blocking.length);\n"
            + "    log(style.blocking.contains('render'));\n"
            + "    style.blocking = 'render foo';\n"
            + "    log(style.getAttribute('blocking'));\n"
            + "    log(style.blocking.value);\n"
            + "    log(style.blocking.length);\n"
            + "  } else {\n"
            + "    log(style.blocking);\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The blocking attribute is parsed from the style element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render", "1", "render", "true"},
            FF_ESR = "not supported")
    public void blockingFromAttribute() throws Exception {
        final String script =
            "    log(s.blocking.value);\n"
            + "    log(s.blocking.length);\n"
            + "    log(s.blocking.item(0));\n"
            + "    log(s.blocking.contains('render'));\n";
        blockingTest("<style id='s' blocking='render'></style>", script);
    }

    /**
     * Multiple tokens in the blocking attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render foo bar", "3", "render", "foo", "bar", "null"},
            FF_ESR = "not supported")
    public void blockingFromAttributeMultiple() throws Exception {
        final String script =
            "    log(s.blocking.value);\n"
            + "    log(s.blocking.length);\n"
            + "    log(s.blocking.item(0));\n"
            + "    log(s.blocking.item(1));\n"
            + "    log(s.blocking.item(2));\n"
            + "    log(s.blocking.item(3));\n";
        blockingTest("<style id='s' blocking='render foo bar'></style>", script);
    }

    /**
     * The attribute name is case-insensitive in html.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render", "1", "render"},
            FF_ESR = "not supported")
    public void blockingAttributeNameCaseInsensitive() throws Exception {
        final String script =
            "    log(s.blocking.value);\n"
            + "    log(s.blocking.length);\n"
            + "    log(s.getAttribute('BLOCKING'));\n";
        blockingTest("<style id='s' BLOCKING='render'></style>", script);
    }

    /**
     * The tokens are case-sensitive.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"Render FOO", "2", "Render", "FOO", "false", "true", "false"},
            FF_ESR = "not supported")
    public void blockingTokensCaseSensitive() throws Exception {
        final String script =
            "    log(s.blocking.value);\n"
            + "    log(s.blocking.length);\n"
            + "    log(s.blocking.item(0));\n"
            + "    log(s.blocking.item(1));\n"
            + "    log(s.blocking.contains('render'));\n"
            + "    log(s.blocking.contains('Render'));\n"
            + "    log(s.blocking.contains('foo'));\n";
        blockingTest("<style id='s' blocking='Render FOO'></style>", script);
    }

    /**
     * Whitespace is ignored, duplicates are removed; the value is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"\"  render\\trender\\n foo \"", "2", "render", "foo", "render,foo"},
            FF_ESR = "not supported")
    public void blockingWhitespaceAndDuplicates() throws Exception {
        final String script =
            "    log(JSON.stringify(s.blocking.value));\n"
            + "    log(s.blocking.length);\n"
            + "    log(s.blocking.item(0));\n"
            + "    log(s.blocking.item(1));\n"
            + "    log(Array.from(s.blocking).join());\n";
        blockingTest("<style id='s' blocking='  render&#9;render&#10; foo '></style>", script);
    }

    /**
     * No blocking attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"\"\"", "0", "null", "false", "", "null"},
            FF_ESR = "not supported")
    @HtmlUnitNYI(CHROME = {"null", "0", "null", "false", "", "null"},
            EDGE = {"null", "0", "null", "false", "", "null"},
            FF = {"null", "0", "null", "false", "", "null"})
    public void blockingNoAttribute() throws Exception {
        final String script =
            "    log(JSON.stringify(s.blocking.value));\n"
            + "    log(s.blocking.length);\n"
            + "    log(s.blocking.item(0));\n"
            + "    log(s.blocking.contains('render'));\n"
            + "    log('' + s.blocking);\n"
            + "    log(s.getAttribute('blocking'));\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * An empty blocking attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"\"\"", "0", "null"},
            FF_ESR = "not supported")
    public void blockingEmptyAttribute() throws Exception {
        final String script =
            "    log(JSON.stringify(s.blocking.value));\n"
            + "    log(s.blocking.length);\n"
            + "    log(s.blocking.item(0));\n";
        blockingTest("<style id='s' blocking=''></style>", script);
    }

    /**
     * The blocking of a style element created by script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "0", "render", "1"},
            FF_ESR = "not supported")
    public void blockingCreateElement() throws Exception {
        final String script =
            "    var style = document.createElement('style');\n"
            + "    log(style.blocking instanceof DOMTokenList);\n"
            + "    log(style.blocking.length);\n"
            + "    style.setAttribute('blocking', 'render');\n"
            + "    log(style.blocking.value);\n"
            + "    log(style.blocking.length);\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * The type of the blocking property.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"[object DOMTokenList]", "true", "object"},
            FF_ESR = "not supported")
    public void blockingType() throws Exception {
        final String script =
            "    log(Object.prototype.toString.call(s.blocking));\n"
            + "    log(s.blocking instanceof DOMTokenList);\n"
            + "    log(typeof s.blocking);\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * The blocking property returns always the same object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true", "true"},
            FF_ESR = "not supported")
    public void blockingSameObject() throws Exception {
        final String script =
            "    var list = s.blocking;\n"
            + "    log(list === s.blocking);\n"
            + "    s.setAttribute('blocking', 'render');\n"
            + "    log(list === s.blocking);\n"
            + "    s.blocking = 'foo';\n"
            + "    log(list === s.blocking);\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * The DOMTokenList reflects changes of the attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"0", "1", "render", "2", "0"},
            FF_ESR = "not supported")
    public void blockingLive() throws Exception {
        final String script =
            "    var list = s.blocking;\n"
            + "    log(list.length);\n"
            + "    s.setAttribute('blocking', 'render');\n"
            + "    log(list.length);\n"
            + "    log(list.value);\n"
            + "    s.setAttribute('blocking', 'render foo');\n"
            + "    log(list.length);\n"
            + "    s.removeAttribute('blocking');\n"
            + "    log(list.length);\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * Setting blocking sets the attribute (PutForwards=value).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render", "render", "1", "foo bar", "2"},
            FF_ESR = "not supported")
    public void blockingSetter() throws Exception {
        final String script =
            "    s.blocking = 'render';\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.value);\n"
            + "    log(s.blocking.length);\n"
            + "    s.blocking = 'foo bar';\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.length);\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * Setting blocking to null/undefined/a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"null", "undefined", "42", "", ""},
            FF_ESR = "not supported")
    public void blockingSetterNull() throws Exception {
        final String script =
            "    s.blocking = null;\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    s.blocking = undefined;\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    s.blocking = 42;\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    s.blocking = '';\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.value);\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * Setting the value of the DOMTokenList sets the attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render foo", "2"},
            FF_ESR = "not supported")
    public void blockingValueSetter() throws Exception {
        final String script =
            "    s.blocking.value = 'render foo';\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.length);\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * DOMTokenList.add() updates the attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render", "render foo bar", "render foo bar"},
            FF_ESR = "not supported")
    public void blockingAdd() throws Exception {
        final String script =
            "    s.blocking.add('render');\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    s.blocking.add('foo', 'bar');\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    s.blocking.add('render');\n"
            + "    log(s.getAttribute('blocking'));\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * DOMTokenList.add() serializes the token set.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render foo"},
            FF_ESR = "not supported")
    public void blockingAddNormalizes() throws Exception {
        final String script =
            "    s.blocking.add('foo');\n"
            + "    log(s.getAttribute('blocking'));\n";
        blockingTest("<style id='s' blocking='  render   render  '></style>", script);
    }

    /**
     * DOMTokenList.remove() updates the attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"foo", "", "true"},
            FF_ESR = "not supported")
    public void blockingRemove() throws Exception {
        final String script =
            "    s.blocking.remove('render');\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    s.blocking.remove('foo');\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.hasAttribute('blocking'));\n";
        blockingTest("<style id='s' blocking='render foo'></style>", script);
    }

    /**
     * DOMTokenList.remove() does not create the attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"false"},
            FF_ESR = "not supported")
    public void blockingRemoveNoAttribute() throws Exception {
        final String script =
            "    s.blocking.remove('render');\n"
            + "    log(s.hasAttribute('blocking'));\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * DOMTokenList.toggle().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "render", "false", "", "true", "render", "true", "render"},
            FF_ESR = "not supported")
    public void blockingToggle() throws Exception {
        final String script =
            "    log(s.blocking.toggle('render'));\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.toggle('render'));\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.toggle('render', true));\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.toggle('render', true));\n"
            + "    log(s.getAttribute('blocking'));\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * DOMTokenList.replace().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "render bar", "false", "render bar"},
            FF_ESR = "not supported")
    public void blockingReplace() throws Exception {
        final String script =
            "    log(s.blocking.replace('foo', 'bar'));\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.replace('unknown', 'x'));\n"
            + "    log(s.getAttribute('blocking'));\n";
        blockingTest("<style id='s' blocking='render foo'></style>", script);
    }

    /**
     * Only 'render' is a supported token (ASCII case-insensitive).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true", "false", "false"},
            FF_ESR = "not supported")
    public void blockingSupports() throws Exception {
        final String script =
            "    log(s.blocking.supports('render'));\n"
            + "    log(s.blocking.supports('RENDER'));\n"
            + "    log(s.blocking.supports('foo'));\n"
            + "    log(s.blocking.supports(''));\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * Adding an empty token is a SyntaxError.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "null"},
            FF_ESR = "not supported")
    public void blockingAddEmptyToken() throws Exception {
        final String script =
            "    try {\n"
            + "      s.blocking.add('');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(s.getAttribute('blocking'));\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * Adding a token with whitespace is an InvalidCharacterError.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"InvalidCharacterError/DOMException", "null"},
            FF_ESR = "not supported")
    public void blockingAddWhitespaceToken() throws Exception {
        final String script =
            "    try {\n"
            + "      s.blocking.add('render foo');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(s.getAttribute('blocking'));\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * Iterating, forEach(), keys(), entries().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render,foo", "render-0,foo-1", "0,1", "0:render,1:foo"},
            FF_ESR = "not supported")
    public void blockingIteration() throws Exception {
        final String script =
            "    log([...s.blocking].join());\n"
            + "    var res = [];\n"
            + "    s.blocking.forEach(function(t, i) { res.push(t + '-' + i); });\n"
            + "    log(res.join());\n"
            + "    log([...s.blocking.keys()].join());\n"
            + "    log([...s.blocking.entries()].map(function(e) { return e[0] + ':' + e[1]; }).join());\n";
        blockingTest("<style id='s' blocking='render foo'></style>", script);
    }

    /**
     * Indexed access.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render", "foo", "undefined"},
            FF_ESR = "not supported")
    public void blockingIndexed() throws Exception {
        final String script =
            "    log(s.blocking[0]);\n"
            + "    log(s.blocking[1]);\n"
            + "    log(s.blocking[2]);\n";
        blockingTest("<style id='s' blocking='render foo'></style>", script);
    }

    /**
     * String conversion returns the value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render  foo", "render  foo", "render  foo"},
            FF_ESR = "not supported")
    public void blockingToString() throws Exception {
        final String script =
            "    log('' + s.blocking);\n"
            + "    log(String(s.blocking));\n"
            + "    log(s.blocking.toString());\n";
        blockingTest("<style id='s' blocking='render  foo'></style>", script);
    }

    /**
     * The clone has the attribute but its own DOMTokenList.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"render", "false", "render", "render"},
            FF_ESR = "not supported")
    public void blockingCloneNode() throws Exception {
        final String script =
            "    var clone = s.cloneNode(true);\n"
            + "    log(clone.blocking.value);\n"
            + "    log(clone.blocking === s.blocking);\n"
            + "    clone.blocking.add('foo');\n"
            + "    log(s.getAttribute('blocking'));\n"
            + "    log(s.blocking.value);\n";
        blockingTest("<style id='s' blocking='render'></style>", script);
    }

    /**
     * The blocking property is defined on the prototype.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "false", "true"},
            FF_ESR = "not supported")
    public void blockingInPrototype() throws Exception {
        final String script =
            "    log('blocking' in HTMLStyleElement.prototype);\n"
            + "    log(s.hasOwnProperty('blocking'));\n"
            + "    var desc = Object.getOwnPropertyDescriptor(HTMLStyleElement.prototype, 'blocking');\n"
            + "    log(typeof desc.get === 'function' && typeof desc.set === 'function');\n";
        blockingTest("<style id='s'></style>", script);
    }

    /**
     * The blocking property is not available for a div.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"undefined"},
            FF_ESR = "not supported")
    public void blockingNotOnOtherElements() throws Exception {
        final String script =
            "    log(document.createElement('div').blocking);\n";
        blockingTest("<style id='s'></style>", script);
    }

    private void blockingTest(final String style, final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + style + "\n"
            + "</head>\n"
            + "<body>\n"
            + LOG_TEXTAREA
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  var s = document.getElementById('s');\n"
            + "  if (!('blocking' in s)) {\n"
            + "    log('not supported');\n"
            + "  } else {\n"
            + script
            + "  }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * There is only a sheet if the element is part of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "1", "null"})
    public void sheetNotAttached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var style = document.createElement('style');\n"
            + "  style.textContent = '.a { color: red }';\n"
            + "  log(style.sheet);\n"
            + "  document.head.appendChild(style);\n"
            + "  log(style.sheet.cssRules.length);\n"
            + "  style.remove();\n"
            + "  log(style.sheet);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only css is supported.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "true", "true", "null"})
    public void sheetType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var style = document.createElement('style');\n"
            + "  style.type = 'text/x';\n"
            + "  document.head.appendChild(style);\n"
            + "  log(style.sheet);\n"
            + "  style.type = 'TEXT/css';\n"
            + "  log(style.sheet != null);\n"
            + "  style.type = '';\n"
            + "  log(style.sheet != null);\n"
            + "  style.type = 'css';\n"
            + "  log(style.sheet);\n"
            + "  style.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is a new sheet if the content is changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "2"})
    public void sheetNewAfterContentChange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var style = document.createElement('style');\n"
            + "  style.textContent = '.a { color: red }';\n"
            + "  document.head.appendChild(style);\n"
            + "  var sheet = style.sheet;\n"
            + "  log(sheet === style.sheet);\n"
            + "  style.textContent = '.b { } .c { }';\n"
            + "  log(sheet === style.sheet);\n"
            + "  log(style.sheet.cssRules.length);\n"
            + "  style.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The changes done by a script are lost if the element is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "false", "1"})
    public void sheetNewAfterAddedAgain() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var style = document.createElement('style');\n"
            + "  style.textContent = '.a { color: red }';\n"
            + "  document.head.appendChild(style);\n"
            + "  var sheet = style.sheet;\n"
            + "  sheet.insertRule('.b { }', 0);\n"
            + "  log(sheet.cssRules.length);\n"
            + "  style.remove();\n"
            + "  document.head.appendChild(style);\n"
            + "  log(sheet === style.sheet);\n"
            + "  log(style.sheet.cssRules.length);\n"
            + "  style.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Disabled is a property of the sheet.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "true", "false"})
    public void disabledNotAttached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var style = document.createElement('style');\n"
            + "  style.disabled = true;\n"
            + "  log(style.disabled);\n"
            + "  document.head.appendChild(style);\n"
            + "  log(style.disabled);\n"
            + "  style.disabled = true;\n"
            + "  log(style.disabled);\n"
            + "  style.textContent = '.a { }';\n"
            + "  log(style.disabled);\n"
            + "  style.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The new content is used.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(255, 0, 0)", "rgb(0, 128, 0)", "rgb(0, 0, 0)"})
    public void changeTextContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.className = 'a';\n"
            + "  document.body.appendChild(div);\n"
            + "  var style = document.createElement('style');\n"
            + "  function color() { return getComputedStyle(div).color; }\n"
            + "  document.head.appendChild(style);\n"
            + "  log(color());\n"
            + "  style.textContent = '.a { color: red }';\n"
            + "  log(color());\n"
            + "  style.textContent = '.a { color: green }';\n"
            + "  log(color());\n"
            + "  style.textContent = '';\n"
            + "  log(color());\n"
            + "  style.remove();\n"
            + "  div.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The new content is used.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 128, 0)"})
    public void changeInnerHTML() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.className = 'a';\n"
            + "  document.body.appendChild(div);\n"
            + "  var style = document.createElement('style');\n"
            + "  function color() { return getComputedStyle(div).color; }\n"
            + "  document.head.appendChild(style);\n"
            + "  style.innerHTML = '.a { color: red }';\n"
            + "  log(color());\n"
            + "  style.innerHTML = '.a { color: green }';\n"
            + "  log(color());\n"
            + "  style.remove();\n"
            + "  div.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Many libraries add the css this way.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 128, 0)", "rgb(255, 0, 0)"})
    public void appendTextNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.className = 'a';\n"
            + "  document.body.appendChild(div);\n"
            + "  var style = document.createElement('style');\n"
            + "  function color() { return getComputedStyle(div).color; }\n"
            + "  document.head.appendChild(style);\n"
            + "  style.appendChild(document.createTextNode('.a { color: red }'));\n"
            + "  log(color());\n"
            + "  style.appendChild(document.createTextNode('.a { color: green }'));\n"
            + "  log(color());\n"
            + "  style.lastChild.remove();\n"
            + "  log(color());\n"
            + "  style.remove();\n"
            + "  div.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The text node itself is changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 128, 0)", "rgb(0, 0, 255)"})
    public void changeCharacterData() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.className = 'a';\n"
            + "  document.body.appendChild(div);\n"
            + "  var style = document.createElement('style');\n"
            + "  function color() { return getComputedStyle(div).color; }\n"
            + "  style.textContent = '.a { color: red }';\n"
            + "  document.head.appendChild(style);\n"
            + "  log(color());\n"
            + "  style.firstChild.data = '.a { color: green }';\n"
            + "  log(color());\n"
            + "  style.firstChild.appendData('.a { color: blue }');\n"
            + "  log(color());\n"
            + "  style.remove();\n"
            + "  div.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The type decides whether the content is used.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 0)", "1", "rgb(255, 0, 0)"})
    public void changeType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.className = 'a';\n"
            + "  document.body.appendChild(div);\n"
            + "  var style = document.createElement('style');\n"
            + "  function color() { return getComputedStyle(div).color; }\n"
            + "  style.textContent = '.a { color: red }';\n"
            + "  document.head.appendChild(style);\n"
            + "  log(color());\n"
            + "  var count = document.styleSheets.length;\n"
            + "  style.type = 'text/x';\n"
            + "  log(color());\n"
            + "  log(count - document.styleSheets.length);\n"
            + "  style.type = 'text/css';\n"
            + "  log(color());\n"
            + "  style.remove();\n"
            + "  div.remove();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
