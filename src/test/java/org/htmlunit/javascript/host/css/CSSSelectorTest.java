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

import java.nio.charset.StandardCharsets;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.UrlUtils;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for CSS selectors.
 *
 * @author Ronald Brill
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 */
public class CSSSelectorTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0"})
    public void querySelectorAll_nullUndefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll(null).length);\n"
            + "  log(document.querySelectorAll(undefined).length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "SyntaxError/DOMException"})
    public void querySelectorAll_emptyString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    log(document.querySelectorAll(''));\n"
            + "  } catch(e) { logEx(e) }\n"
            + "  try {\n"
            + "    log(document.querySelectorAll('  '));\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for bug 1287.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"li2", "li1", "li2", "li1", "li3", "li1", "2", "li1", "li2"})
    public void nth_child() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('li:nth-child(2)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-child(n)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-child(2n)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-child(2n+1)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-child(2n+1)')[1].id);\n"
            + "  log(document.querySelectorAll('li:nth-child(2n-1)')[0].id);\n"

            + "  log(document.querySelectorAll('li:nth-child(-n+2)').length);\n"
            + "  log(document.querySelectorAll('li:nth-child(-n+2)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-child(-n+2)')[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "li2", "2", "li1", "li3"})
    public void nth_child_even_odd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('li:nth-child(even)').length);\n"
            + "  log(document.querySelectorAll('li:nth-child(eVen)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-child(odd)').length);\n"
            + "  log(document.querySelectorAll('li:nth-child(OdD)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-child(ODD)')[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "[object HTMLBodyElement]", "1", "0"})
    public void childSelector_html_body() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('html > body').length);\n"
            + "  log(document.querySelectorAll('html > body')[0]);\n"
            + "  log(document.querySelectorAll('  \\t\\r\\n  html > body  \\t\\r\\n  ').length);\n"

            + "  elem = document.getElementById('root');\n"
            + "  log(elem.querySelectorAll('html > body').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='root'>\n"
            + "</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void nth_child_no_argument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    log(document.querySelectorAll('li:nth-child()'));\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"li1", "li4", "li7", "li10"})
    public void nth_child_equation() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('li:nth-child(3n+1)');\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "  <li id='li4'></li>\n"
            + "  <li id='li5'></li>\n"
            + "  <li id='li6'></li>\n"
            + "  <li id='li7'></li>\n"
            + "  <li id='li8'></li>\n"
            + "  <li id='li9'></li>\n"
            + "  <li id='li10'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Exception should be thrown for an invalid selector.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void invalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    log(document.querySelectorAll('td:gt(4)').length);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "ul2"})
    public void directAdjacentSelector() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('p+ul');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='ul1'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='ul2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "thing1"})
    public void prefixAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id^=\"thing\"]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='something'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thing1'></ul>\n"
            + "  <ul id='tHIng2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "thing1", "tHIng2"})
    public void prefixAttributeCaseInSensitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id^=\"thing\" i]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "  log(list[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='something'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thing1'></ul>\n"
            + "  <ul id='tHIng2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void prefixAttributeEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id^=\"\"]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].outerHTML.replace(/^\\s+|\\s+$/g, ''));\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='something'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thing1'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "something"})
    public void suffixAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id$=\"thing\"]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='something'></ul>\n"
            + "  <ul id='AnyThinG'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thing2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "something", "AnyThinG"})
    public void suffixAttributeCaseInSensitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id$=\"thing\" I]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "  log(list[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='something'></ul>\n"
            + "  <ul id='AnyThinG'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thing2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void suffixAttributeEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id$=\"\"]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].outerHTML.replace(/^\\s+|\\s+$/g, ''));\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='something'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thing2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "something", "thing2"})
    public void substringAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id*=\"thing\"]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "  log(list[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='something'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thing2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "sometHIng", "thinG2"})
    public void substringAttributeInSensitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id*=\"thin\" i ]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "  log(list[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='sometHIng'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thinG2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void substringAttributeEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[id*=\"\"]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].outerHTML.replace(/^\\s+|\\s+$/g, ''));\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='something'></ul>\n"
            + "  <p></p>\n"
            + "  <ul id='thing2'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "id1", "id2"})
    public void oneOfAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title~=\"w2\"]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "  log(list[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1' title='w1 w2 w3'></ul>\n"
            + "  <p id='id2' title='w2'></p>\n"
            + "  <ul id='id3' title='w1w2 w3'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "id1", "id2"})
    public void oneOfAttributeInSensitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title~=\"W2\"i]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "  log(list[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1' title='w1 w2 w3'></ul>\n"
            + "  <p id='id2' title='W2'></p>\n"
            + "  <ul id='id3' title='w1w2 w3'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void oneOfAttributeEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title~=\"\"]');\n"
            + "  log(list.length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1' title='w1 w2 w3'></ul>\n"
            + "  <p id='id2' title='w2'></p>\n"
            + "  <ul id='id3' title='w1w2 w3'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "id2", "id3"})
    public void hasAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1'></ul>\n"
            + "  <p id='id2' title='w2'></p>\n"
            + "  <ul id='id3' title=''></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"5", "id1", "id2", "id5", "id6", "id7"})
    public void hyphenSeparatedAttributeValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title|=\"abc\"]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1' title='abc'></ul>\n"
            + "  <p id='id2' title='abc-def'></p>\n"
            + "  <p id='id3' title='x-abc-def'></p>\n"
            + "  <p id='id4' title='abc -def'></p>\n"
            + "  <p id='id5' title='abc- def'></p>\n"
            + "  <p id='id6' title='abc-def gh'></p>\n"
            + "  <p id='id7' title='abc-def-gh'></p>\n"
            + "  <p id='id8' title='xabc'></p>\n"
            + "  <ul id='id9' title='abcd'></ul>\n"
            + "  <p id='id10' title='abc def'></p>\n"
            + "  <p id='id11' title=' abc-def gh'></p>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"5", "id1", "id2", "id5", "id6", "id7"})
    public void hyphenSeparatedAttributeValueInSensitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title|=\"Abc\" i]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1' title='abc'></ul>\n"
            + "  <p id='id2' title='abc-def'></p>\n"
            + "  <p id='id3' title='x-aBc-def'></p>\n"
            + "  <p id='id4' title='abc -def'></p>\n"
            + "  <p id='id5' title='aBc- def'></p>\n"
            + "  <p id='id6' title='abc-def gh'></p>\n"
            + "  <p id='id7' title='abC-def-gh'></p>\n"
            + "  <p id='id8' title='xabc'></p>\n"
            + "  <ul id='id9' title='abcd'></ul>\n"
            + "  <p id='id10' title='abc def'></p>\n"
            + "  <p id='id11' title=' abc-def gh'></p>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "id1", "id4"})
    public void hyphenSeparatedAttributeValueHyphenInSelector() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title|=\"ab-c\"]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1' title='ab-c'></ul>\n"
            + "  <p id='id2' title='ab-cd'></p>\n"
            + "  <ul id='id3' title='ab-c d'></ul>\n"
            + "  <p id='id4' title='ab-c-d'></p>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "id2", "id6"})
    public void hyphenSeparatedAttributeValueEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title|=\"\"]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1' title='abc'></ul>\n"
            + "  <p id='id2' title=''></p>\n"
            + "  <ul id='id3' title=' '></ul>\n"
            + "  <p id='id4' title=' -abc'></p>\n"
            + "  <p id='id5' title=' -abc'></p>\n"
            + "  <p id='id6' title='-abc'></p>\n"
            + "  <p id='id7' title='\\t'></p>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "id3"})
    public void emptyAttributeValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('[title=\"\"]');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <ul id='id1' title='w1'></ul>\n"
            + "  <p id='id2' title=' '></p>\n"
            + "  <ul id='id3' title=''></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "ul2", "ul3"})
    public void generalAdjacentSelector() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('div~ul');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "  <p></p>\n"
            + "  <ul id='ul2'></ul>\n"
            + "  <ul id='ul3'></ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"li3", "2", "li1", "li3"})
    public void nth_last_child() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('li:nth-last-child(1)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-last-child(odd)').length);\n"
            + "  log(document.querySelectorAll('li:nth-last-child(odd)')[0].id);\n"
            + "  log(document.querySelectorAll('li:nth-last-child(odd)')[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "div1", "div3", "2", "div1", "div3", "2", "div1", "div3", "0"})
    public void nth_last_child2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('.nthchild1 > :nth-last-child(odd)').length);\n"
            + "  log(document.querySelectorAll('.nthchild1 > :nth-last-child(odd)')[0].id);\n"
            + "  log(document.querySelectorAll('.nthchild1 > :nth-last-child(odd)')[1].id);\n"

            + "  elem = document.getElementById('root');\n"
            + "  log(elem.querySelectorAll('.nthchild1 > :nth-last-child(odd)').length);\n"
            + "  log(elem.querySelectorAll('.nthchild1 > :nth-last-child(odd)')[0].id);\n"
            + "  log(elem.querySelectorAll('.nthchild1 > :nth-last-child(odd)')[1].id);\n"

            + "  elem = document.getElementById('parent');\n"
            + "  log(elem.querySelectorAll('.nthchild1 > :nth-last-child(odd)').length);\n"
            + "  log(elem.querySelectorAll('.nthchild1 > :nth-last-child(odd)')[0].id);\n"
            + "  log(elem.querySelectorAll('.nthchild1 > :nth-last-child(odd)')[1].id);\n"

            + "  elem = document.getElementById('div1');\n"
            + "  log(elem.querySelectorAll('.nthchild1 > :nth-last-child(odd)').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='root'>\n"
            + "  <div id='parent' class='nthchild1'>\n"
            + "    <div id='div1'>1</div>\n"
            + "    <div id='div2'>2</div>\n"
            + "    <div id='div3'>3</div>\n"
            + "  </div>\n"
            + "</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id3")
    public void nth_of_type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('p:nth-of-type(2)')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<section>\n"
            + "  <h1 id='id11'></h1>\n"
            + "  <p id='id2'></p>\n"
            + "  <p id='id3'></p>\n"
            + "</section>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id3")
    public void nth_last_of_type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('p:nth-last-of-type(1)')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<section>\n"
            + "  <h1 id='id1'></h1>\n"
            + "  <p  id='id2'></p>\n"
            + "  <p  id='id3'></p>\n"
            + "</section>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void pseudoAfter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('#li1:after');\n"
            + "  for (var i = 0 ; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "checkbox2", "1", "checkbox2"})
    public void pseudoCheckboxChecked() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('input[type=checkbox]:checked');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"

            + "  var list = document.querySelectorAll('#t2 > input[type=checkbox]:checked');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='t2'>\n"
            + "    <input type='checkbox' name='checkbox1' id='checkbox1' value='foo'>\n"
            + "    <input type='checkbox' name='checkbox2' id='checkbox2' value='bar' checked>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "radio2", "1", "radio2"})
    public void pseudoRadioChecked() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('input[type=radio]:checked');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"

            + "  var list = document.querySelectorAll('#t2 > input[type=radio]:checked');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='t2'>\n"
            + "    <input type='radio' name='radio1' id='radio1' value='foo'>\n"
            + "    <input type='radio' name='radio2' id='radio2' value='bar' checked>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * See https://www.w3.org/TR/selectors-4/#validity-pseudos.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"theform", "id3"})
    public void pseudoInvalid() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  var list = document.querySelectorAll(':invalid');\n"
                + "  for (var i = 0 ; i < list.length; i++) {\n"
                + "    log(list[i].id);\n"
                + "  }\n"
                + "}\n"
                + "</script></head>\n"
                + "<body onload='test()'>\n"
                + "<form id='theform'>\n"
                + "  <input id='id1' type='text' value='foo' required>\n"
                + "  <input id='id2' type='text' value=''>\n"
                + "  <input id='id3' type='text' value='' required>\n"
                + "  <input id='id4' type='text' minLength='2' maxLength='5' value='foo'>\n"
                + "  <input id='id5' type='text' maxLength='2' value='foo'>\n"
                + "  <input id='id6' type='text' minLength='5' value='foo'>\n"
                + "  <p id='id7'>foo</p>\n"
                + "</form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * See https://www.w3.org/TR/selectors-4/#validity-pseudos.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"id1", "id2", "id4", "id5", "id6"})
    public void pseudoValid() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  var list = document.querySelectorAll(':valid');\n"
                + "  for (var i = 0 ; i < list.length; i++) {\n"
                + "    log(list[i].id);\n"
                + "  }\n"
                + "}\n"
                + "</script></head>\n"
                + "<body onload='test()'>\n"
                + "<form id='theform'>\n"
                + "  <input id='id1' type='text' value='foo' required>\n"
                + "  <input id='id2' type='text' value=''>\n"
                + "  <input id='id3' type='text' value='' required>\n"
                + "  <input id='id4' type='text' minLength='2' maxLength='5' value='foo'>\n"
                + "  <input id='id5' type='text' maxLength='2' value='foo'>\n"
                + "  <input id='id6' type='text' minLength='5' value='foo'>\n"
                + "  <p id='id7'>foo</p>\n"
                + "</form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("li1")
    public void first_child() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('li:first-child')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("li3")
    public void last_child() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('li:last-child')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id2")
    public void first_of_type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('p:first-of-type')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<section>\n"
            + "  <h1 id='id1'></h1>\n"
            + "  <p  id='id2'></p>\n"
            + "  <h1 id='id3'></h1>\n"
            + "  <p  id='id4'></p>\n"
            + "  <h1 id='id5'></h1>\n"
            + "</section>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * See http://dev.w3.org/csswg/selectors3/#negation and
     * http://dev.w3.org/csswg/selectors3/#simple-selectors-dfn.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "link_2", "link_3"})
    public void invalid_not() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    var found = document.querySelectorAll('p a:not(a:first-of-type)');\n"
            + "    log(found.length);\n"
            + "    log(found[0].id);\n"
            + "    log(found[1].id);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<p>\n"
            + "  <strong id='strong'>This</strong> is a short blurb\n"
            + "  <a id='link_1' href='#'>with a link</a> or\n"
            + "  <a id='link_2' href='#'>two</a>.\n"
            + "  <a id='link_3' href='#'>three</a>.\n"
            + "  Or <cite id='with_title' title='hello world!'>a citation</cite>.\n"
            + "</p>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id4")
    public void last_of_type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('p:last-of-type')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<section>\n"
            + "  <h1 id='id1'></h1>\n"
            + "  <p  id='id2'></p>\n"
            + "  <h1 id='id3'></h1>\n"
            + "  <p  id='id4'></p>\n"
            + "  <h1 id='id5'></h1>\n"
            + "</section>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id3")
    public void only_child() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('h1:only-child')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<section>\n"
            + "  <h1 id='id1'></h1>\n"
            + "  <p  id='id2'></p>\n"
            + "</section>\n"
            + "<section>\n"
            + "  <h1 id='id3'></h1>\n"
            + "</section>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id3")
    public void only_of_type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('p:only-of-type')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<section>\n"
            + "  <p  id='id1'></p>\n"
            + "  <p  id='id2'></p>\n"
            + "</section>\n"
            + "<section>\n"
            + "  <p  id='id3'></p>\n"
            + "</section>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"id2", "span1"})
    public void empty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('p:empty')[0].id);\n"
            + "  log(document.querySelectorAll('span:empty')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <p id='id1'>Hello, World!</p>\n"
            + "  <p id='id2'></p>\n"
            + "  <span id='span1'><!-- a comment --></span>\n"
            + "  <span id='span2'>a text</span>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id2")
    public void not() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll('input:not([type=\"file\"])')[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='id1' type='file'>\n"
            + "  <input id='id2'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id2")
    public void notWithFirstOfType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    log(document.querySelectorAll('div:not(div:first-of-type)')[0].id);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='id1'>1</div>\n"
            + "  <div id='id2'>2</div>\n"
            + "  <div id='id3'>3</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "id2", "id3", "2", "id1", "id3", "2", "id1", "id2",
             "3", "id1", "id2", "id3"})
    public void notWithNthOfType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    var res = document.querySelectorAll('div:not(div:nth-of-type(1))');\n"
            + "    log(res.length);\n"
            + "    log(res[0].id);\n"
            + "    log(res[1].id);\n"

            + "    res = document.querySelectorAll('div:not(div:nth-of-type(2))');\n"
            + "    log(res.length);\n"
            + "    log(res[0].id);\n"
            + "    log(res[1].id);\n"

            + "    res = document.querySelectorAll('div:not(div:nth-of-type(3))');\n"
            + "    log(res.length);\n"
            + "    log(res[0].id);\n"
            + "    log(res[1].id);\n"

            + "    res = document.querySelectorAll('div:not(div:nth-of-type(4))');\n"
            + "    log(res.length);\n"
            + "    log(res[0].id);\n"
            + "    log(res[1].id);\n"
            + "    log(res[2].id);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='id1'>1</div>\n"
            + "  <div id='id2'>2</div>\n"
            + "  <div id='id3'>3</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id2")
    public void notWithLastOfType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    log(document.querySelectorAll('div:not(div:last-of-type)')[1].id);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='id1'>1</div>\n"
            + "  <div id='id2'>2</div>\n"
            + "  <div id='id3'>3</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "id1", "id2", "2", "id1", "id3", "2", "id2", "id3",
             "3", "id1", "id2", "id3"})
    public void notWithNthLastOfType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    var res = document.querySelectorAll('div:not(div:nth-last-of-type(1))');\n"
            + "    log(res.length);\n"
            + "    log(res[0].id);\n"
            + "    log(res[1].id);\n"

            + "    res = document.querySelectorAll('div:not(div:nth-last-of-type(2))');\n"
            + "    log(res.length);\n"
            + "    log(res[0].id);\n"
            + "    log(res[1].id);\n"

            + "    res = document.querySelectorAll('div:not(div:nth-last-of-type(3))');\n"
            + "    log(res.length);\n"
            + "    log(res[0].id);\n"
            + "    log(res[1].id);\n"

            + "    res = document.querySelectorAll('div:not(div:nth-last-of-type(4))');\n"
            + "    log(res.length);\n"
            + "    log(res[0].id);\n"
            + "    log(res[1].id);\n"
            + "    log(res[2].id);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='id1'>1</div>\n"
            + "  <div id='id2'>2</div>\n"
            + "  <div id='id3'>3</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "item_2", "item_3"})
    public void childNot() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var res = document.querySelectorAll('#list li:not(#item_1)');\n"
            + "  log(res.length);\n"
            + "  log(res[0].id);\n"
            + "  log(res[1].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <ul id='list'>\n"
            + "    <li id='item_1'>1</li>\n"
            + "    <li id='item_2'>2</li>\n"
            + "    <li id='item_3'>3</li>\n"
            + "  </ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "item_2"})
    public void childNotNot() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var res = document.querySelectorAll('#list li:not(#item_1):not(#item_3)');\n"
            + "  log(res.length);\n"
            + "  log(res[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <ul id='list'>\n"
            + "    <li id='item_1'>1</li>\n"
            + "    <li id='item_2'>2</li>\n"
            + "    <li id='item_3'>3</li>\n"
            + "  </ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "undefined", "1", "[object HTMLInputElement]", "id2"})
    public void focus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':focus');\n"
            + "  log(found.length);\n"
            + "  log(found[0]);\n"
            + "\n"
            + "  document.getElementById('id2').focus();\n"
            + "\n"
            + "  found = document.querySelectorAll(':focus');\n"
            + "  log(found.length);\n"
            + "  log(found[0]);\n"
            + "  log(found[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='setTimeout(test, 10);'>\n"
            + "  <form id='id0'>\n"
            + "    <input id='id1'>\n"
            + "    <input id='id2'>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "undefined",
             "4", "[object HTMLHtmlElement]", "[object HTMLBodyElement]",
             "[object HTMLFormElement]", "id0",
             "[object HTMLInputElement]", "id2"})
    public void focusWithin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':focus-within');\n"
            + "  log(found.length);\n"
            + "  log(found[0]);\n"
            + "\n"
            + "  document.getElementById('id2').focus();\n"
            + "\n"
            + "  found = document.querySelectorAll(':focus-within');\n"
            + "  log(found.length);\n"
            + "  log(found[0]);\n"
            + "  log(found[1]);\n"
            + "  log(found[2]);\n"
            + "  log(found[2].id);\n"
            + "  log(found[3]);\n"
            + "  log(found[3].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='setTimeout(test, 10);'>\n"
            + "  <form id='id0'>\n"
            + "    <input id='id1'>\n"
            + "    <input id='id2'>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "undefined", "1", "[object HTMLInputElement]", "id2"})
    public void focusVisible() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':focus-visible');\n"
            + "  log(found.length);\n"
            + "  log(found[0]);\n"
            + "\n"
            + "  document.getElementById('id2').focus();\n"
            + "\n"
            + "  found = document.querySelectorAll(':focus-visible');\n"
            + "  log(found.length);\n"
            + "  log(found[0]);\n"
            + "  log(found[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='setTimeout(test, 10);'>\n"
            + "  <form id='id0'>\n"
            + "    <input id='id1'>\n"
            + "    <input id='id2'>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"5", "cb1", "rd1", "sl1", "ml1", "ml3"})
    public void checked() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':checked');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='id1'>\n"
            + "  <input id='id2' disabled='disabled'>\n"
            + "  <input id='id3' type'hidden'>\n"
            + "  <input type='checkbox' name='checkboxes' id='cb1' checked='checked' value='On' />\n"
            + "  <input type='checkbox' name='checkboxes' id='cb2' value='Off' />\n"
            + "  <input type='radio' name='radiobuttons' id='rd1' checked='checked' value='On' />\n"
            + "  <input type='radio' name='radiobuttons' id='rd2' value='Off' />\n"
            + "  <select name='sl'>\n"
            + "    <option value='sl1' id='sl1' selected='selected'>SL One</option>\n"
            + "    <option value='sl2' id='sl2' >SL Two</option>\n"
            + "  </select>\n"
            + "  <select name='ml'  multiple=multiple'>\n"
            + "    <option value='ml1' id='ml1' selected='selected'>ML One</option>\n"
            + "    <option value='ml2' id='ml2' >ML Two</option>\n"
            + "    <option value='ml3' id='ml3' selected='selected'>ML Three</option>\n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "cb1", "rd1", "2", "cb2", "rd2"})
    public void checkedChanged() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':checked');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"

            + "  document.getElementById('cb1').checked = false;\n"
            + "  document.getElementById('cb2').checked = true;\n"
            + "  document.getElementById('rd1').checked = false;\n"
            + "  document.getElementById('rd2').checked = true;\n"
            + "  found = document.querySelectorAll(':checked');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input type='checkbox' name='checkboxes' id='cb1' checked='checked' value='On' />\n"
            + "  <input type='checkbox' name='checkboxes' id='cb2' value='Off' />\n"
            + "  <input type='radio' name='radiobuttons' id='rd1' checked='checked' value='On' />\n"
            + "  <input type='radio' name='radiobuttons' id='rd2' value='Off' />\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "cb1", "rd1", "2", "cb1", "rd1"})
    public void checkedAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll('[checked]');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"

            + "  document.getElementById('cb1').checked = false;\n"
            + "  document.getElementById('cb2').checked = true;\n"
            + "  document.getElementById('rd1').checked = false;\n"
            + "  document.getElementById('rd2').checked = true;\n"
            + "  found = document.querySelectorAll('[checked]');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input type='checkbox' name='checkboxes' id='cb1' checked='checked' value='On' />\n"
            + "  <input type='checkbox' name='checkboxes' id='cb2' value='Off' />\n"
            + "  <input type='radio' name='radiobuttons' id='rd1' checked='checked' value='On' />\n"
            + "  <input type='radio' name='radiobuttons' id='rd2' value='Off' />\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "1-iy", "1-iy", "2", "1-iy", "1-iz"})
    public void selectedChecked() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.getElementById('s1').selectedIndex);\n"
            + "  var sel = document.querySelectorAll('[selected]');\n"
            + "  log(sel.length + '-' + sel[0].id);\n"
            + "  sel = document.querySelectorAll(':checked');\n"
            + "  log(sel.length + '-' + sel[0].id);\n"

            + "  document.getElementById('iz').selected = 'selected';\n"
            + "  log(document.getElementById('s1').selectedIndex);\n"
            + "  var sel = document.querySelectorAll('[selected]');\n"
            + "  log(sel.length + '-' + sel[0].id);\n"
            + "  sel = document.querySelectorAll(':checked');\n"
            + "  log(sel.length + '-' + sel[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='s1'>\n"
            + "    <option id='ix' value='x'>x</option>\n"
            + "    <option id='iy' value='y' selected>y</option> \n"
            + "    <option id='iz' value='z'>z</option> \n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "id1", "id3"})
    public void enabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll('input:enabled');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='id1'>\n"
            + "  <input id='id2' disabled='disabled'>\n"
            + "  <input id='id3' type'hidden'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "id2"})
    public void disabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll('input:disabled');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='id1' >\n"
            + "  <input id='id2' disabled='disabled'>\n"
            + "  <input id='id3' type'hidden'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "fs"})
    public void disabledFieldset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll('fieldset[disabled]');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input name='foo' value='bar'/>\n"
            + "    <fieldset id='fs' disabled>\n"
            + "      <input name='do' value='rey'/>\n"
            + "    </fieldset>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "fs", "i2"})
    public void disabledFieldsetDisables() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':disabled');\n"
            + "  log(found.length);\n"
            + "  for (var i = 0; i < found.length; i++) { log(found[i].id); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input id='i1' name='foo' value='bar'/>\n"
            + "    <fieldset id='fs' disabled>\n"
            + "      <input id='i2' name='do' value='rey'/>\n"
            + "    </fieldset>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "id2"})
    public void target() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':target');\n"
            + "  log(found.length);\n"
            + "  if (found.length > 0) { log(found[0].id); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='id1' >\n"
            + "  <input id='id2'>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(UrlUtils.getUrlWithNewRef(URL_FIRST, "id2"), StandardCharsets.UTF_8);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void targetNoHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':target');\n"
            + "  log(found.length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='id1' >\n"
            + "  <input id='id2'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void targetUnknown() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  found = document.querySelectorAll(':target');\n"
            + "  log(found.length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='id1' >\n"
            + "  <input id='id2'>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(html);
        final WebDriver driver = loadPage2(UrlUtils.getUrlWithNewRef(URL_FIRST, "id3"), StandardCharsets.UTF_8);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "[object HTMLHtmlElement]"})
    public void root() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll(':root');\n"
            + "  log(list.length);\n"
            + "  log(list[0]);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "[object HTMLHeadingElement]"})
    public void has() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    var list = document.querySelectorAll('h1:has(p)');\n"
            + "    log(list.length);\n"
            + "    log(list[0]);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<h1>abc</h1>\n"
            + "<h1><p>de</p></h1>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"first", "second"})
    public void escapedAttributeValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "  <input id='first' name='foo[bar]'>\n"
            + "  <input id='second' name='foo.bar'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  log(document.querySelectorAll('input[name=foo\\\\[bar\\\\]]')[0].id);\n"
            + "} catch(e) {log(e)}\n"
            + "try {\n"
            + "  log(document.querySelectorAll('input[name=foo\\\\.bar]')[0].id);\n"
            + "} catch(e) {log(e)}\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * See issue #1685.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"6", "3"})
    public void differentWhitespaceClassName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "  <input id='first' class='foo'>\n"
            + "  <input id='first' class='\tfoo\n'>\n"
            + "  <input id='first' class='foo bar'>\n"
            + "  <input id='second' class='foo\tbar'>\n"
            + "  <input id='third' class='foo\r\nbar'>\n"

            + "  <input id='third' class='foobar foo'>\n"

            + "  <input id='third' class='foobar'>\n"
            + "  <input id='third' class='abcfoobar'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  log(document.querySelectorAll('.foo').length);\n"
            + "  log(document.querySelectorAll('.bar').length);\n"
            + "} catch(e) { logEx(e) }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"first", "second", "third"})
    public void escapedClassName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "  <input id='first' class='foo[bar]'>\n"
            + "  <input id='second' class='foo.bar'>\n"
            + "  <input id='third' class='foo:bar'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  log(document.querySelectorAll('.foo\\\\[bar\\\\]')[0].id);\n"
            + "  log(document.querySelectorAll('.foo\\\\.bar')[0].id);\n"
            + "  log(document.querySelectorAll('.foo\\\\:bar')[0].id);\n"
            + "} catch(e) { logEx(e) }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"silly:id::with:colons", "silly:id::with:colons", "silly~id", "silly~id"})
    public void escapedId() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "  <input id='silly:id::with:colons'>\n"
            + "  <input id='silly~id'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  log(document.querySelectorAll('#silly\\\\:id\\\\:\\\\:with\\\\:colons')[0].id);\n"
            + "  log(document.querySelectorAll(\"#silly\\\\:id\\\\:\\\\:with\\\\:colons\")[0].id);\n"

            + "  log(document.querySelectorAll('#silly\\\\~id')[0].id);\n"
            + "  log(document.querySelectorAll(\"#silly\\\\~id\")[0].id);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void invalidSelectors() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    var list = document.querySelectorAll('li:foo() ~ li');\n"
            + "    log(list.length);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul id='ul'>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void activeEmptyDetached() throws Exception {
        emptyAndDetached("*:active");
        emptyAndDetached(":active");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void checkedEmptyDetached() throws Exception {
        emptyAndDetached("*:checked");
        emptyAndDetached(":checked");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void disabledEmptyDetached() throws Exception {
        emptyAndDetached("*:disabled");
        emptyAndDetached(":disabled");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object HTMLSpanElement]"})
    public void emptyEmptyDetached() throws Exception {
        emptyAndDetached("*:empty");
        emptyAndDetached(":empty");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void enabledEmptyDetached() throws Exception {
        emptyAndDetached("*:enabled");
        emptyAndDetached(":enabled");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object HTMLSpanElement]"})
    public void firstchildEmptyDetached() throws Exception {
        emptyAndDetached("*:first-child");
        emptyAndDetached(":first-child");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object HTMLSpanElement]"})
    public void firstoftypeEmptyDetached() throws Exception {
        emptyAndDetached("*:first-of-type");
        emptyAndDetached(":first-of-type");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void focusEmptyDetached() throws Exception {
        emptyAndDetached("*:focus");
        emptyAndDetached(":focus");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void focusWithinEmptyDetached() throws Exception {
        emptyAndDetached("*:focus-within");
        emptyAndDetached(":focus-within");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void focusVisibleEmptyDetached() throws Exception {
        emptyAndDetached("*:focus-visible");
        emptyAndDetached(":focus-visible");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void hoverEmptyDetached() throws Exception {
        emptyAndDetached("*:hover");
        emptyAndDetached(":hover");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object HTMLSpanElement]"})
    public void lastchildEmptyDetached() throws Exception {
        emptyAndDetached("*:last-child");
        emptyAndDetached(":last-child");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object HTMLSpanElement]"})
    public void lastoftypeEmptyDetached() throws Exception {
        emptyAndDetached("*:last-of-type");
        emptyAndDetached(":last-of-type");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void linkEmptyDetached() throws Exception {
        emptyAndDetached("*:link");
        emptyAndDetached(":link");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object HTMLSpanElement]"})
    public void notEmptyDetached() throws Exception {
        emptyAndDetached("*:not(p)");
        emptyAndDetached(":not(p)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void nthchildEmptyDetached() throws Exception {
        emptyAndDetached("*:nth-child(2n)");
        emptyAndDetached(":nth-child(2n)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void nthlastchildEmptyDetached() throws Exception {
        emptyAndDetached("*:nth-last-child(2n)");
        emptyAndDetached(":nth-last-child(2n)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void nthoftypeEmptyDetached() throws Exception {
        emptyAndDetached("*:nth-of-type(2n)");
        emptyAndDetached(":nth-of-type(2n)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object HTMLSpanElement]"})
    public void onlychildEmptyDetached() throws Exception {
        emptyAndDetached("*:only-child");
        emptyAndDetached(":only-child");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "[object HTMLSpanElement]"})
    public void onlyoftypeEmptyDetached() throws Exception {
        emptyAndDetached("*:only-of-type");
        emptyAndDetached(":only-of-type");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void rootEmptyDetached() throws Exception {
        emptyAndDetached("*:root");
        emptyAndDetached(":root");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "null", "null"})
    public void visitedEmptyDetached() throws Exception {
        emptyAndDetached("*:visited");
        emptyAndDetached(":visited");
    }

    private void emptyAndDetached(final String selector) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  try {\n"
            + "    found = div.querySelector('" + selector + "');\n"
            + "    log(found);\n"
            + "  } catch(e) { logEx(e) }\n"

            + "  div = document.createElement('div');\n"
            + "  try {\n"
            + "    found = div.querySelector('" + selector + "');\n"
            + "    log(found);\n"
            + "  } catch(e) { logEx(e) }\n"

            + "  var input = document.createElement('span');\n"
            + "  div.appendChild(input);\n"
            + "  try {\n"
            + "    found = div.querySelector('" + selector + "');\n"
            + "    log(found);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'></myDiv>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "<nested>Three</nested>", "Four",
             "1", "Two", "0", "0"})
    public void xmlTagName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var xmlString = [\n"
            + "                 '<ResultSet>',\n"
            + "                 '<Result>One</Result>',\n"
            + "                 '<RESULT>Two</RESULT>',\n"
            + "                 '<result><nested>Three</nested></result>',\n"
            + "                 '<result>Four</result>',\n"
            + "                 '</ResultSet>'\n"
            + "                ].join('');\n"
            + "  var parser = new DOMParser();\n"
            + "  xml = parser.parseFromString(xmlString, 'text/xml');\n"
            + "  var xmlDoc = parser.parseFromString(xmlString, 'text/xml');\n"
            + "  var de = xmlDoc.documentElement;\n"
            + "  try {\n"

            + "    var res = de.querySelectorAll('result');\n"
            + "    log(res.length);\n"
            + "    log(res[0].innerHTML);\n"
            + "    log(res[1].innerHTML);\n"

            + "    res = de.querySelectorAll('RESULT');\n"
            + "    log(res.length);\n"
            + "    log(res[0].innerHTML);\n"

            + "    res = de.querySelectorAll('resulT');\n"
            + "    log(res.length);\n"

            + "    res = de.querySelectorAll('rEsulT');\n"
            + "    log(res.length);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "ONE", "<CHILD>Two</CHILD>",
             "0",
             "2", "ONE", "<CHILD>Two</CHILD>",
             "1", "ONE",
             "1", "Two"})
    public void xmlAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var xmlString = [\n"
            + "                 '<ResultSet>',\n"
            + "                 '<RESULT thinger=\"blah\">ONE</RESULT>',\n"
            + "                 '<RESULT thinger=\"gadzooks\"><CHILD>Two</CHILD></RESULT>',\n"
            + "                 '</ResultSet>'\n"
            + "                ].join('');\n"
            + "  var parser = new DOMParser();\n"
            + "  xml = parser.parseFromString(xmlString, 'text/xml');\n"
            + "  var xmlDoc = parser.parseFromString(xmlString, 'text/xml');\n"
            + "  var de = xmlDoc.documentElement;\n"
            + "  try {\n"

            + "    var res = de.querySelectorAll('RESULT');\n"
            + "    log(res.length);\n"
            + "    log(res[0].innerHTML);\n"
            + "    log(res[1].innerHTML);\n"

            + "    res = de.querySelectorAll('RESULT[THINGER]');\n"
            + "    log(res.length);\n"

            + "    res = de.querySelectorAll('RESULT[thinger]');\n"
            + "    log(res.length);\n"
            + "    log(res[0].innerHTML);\n"
            + "    log(res[1].innerHTML);\n"

            + "    res = de.querySelectorAll('RESULT[thinger=blah]');\n"
            + "    log(res.length);\n"
            + "    log(res[0].innerHTML);\n"

            + "    res = de.querySelectorAll('RESULT > CHILD');\n"
            + "    log(res.length);\n"
            + "    log(res[0].innerHTML);\n"

            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "SyntaxError/DOMException"})
    public void querySelector_invalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    log(document.querySelectorAll('#foo > :not(:first)'));\n"
            + "  } catch(e) { logEx(e) }\n"
            + "  try {\n"
            + "    log(document.querySelector('#foo > :not(:first)'));\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul id='foo'>\n"
            + "  <li id='li1'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "S1", "S2",
             "2", "S1", "S2",
             "2", "S1", "S2",
             "2", "S1", "S2"})
    public void typeSubmit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('button[type=\"submit\"]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].innerHTML);\n"
            + "  log(list[1].innerHTML );\n"

            + "  var list = document.querySelectorAll('button[type=\"SubMit\"]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].innerHTML);\n"
            + "  log(list[1].innerHTML );\n"

            + "  var list = document.querySelectorAll('button[type=\"SUBmit\"]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].innerHTML);\n"
            + "  log(list[1].innerHTML );\n"

            + "  var list = document.querySelectorAll('button[type=\"SUBmit\" i]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].innerHTML);\n"
            + "  log(list[1].innerHTML );\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <button>None</button>\n"
            + "  <button type=''>Empty</button>\n"
            + "  <button type='submit'>S1</button>\n"
            + "  <button type='SubMit'>S2</button>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "I1"})
    public void buttonTypeInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll('button[type=\"invalid\"]');\n"
            + "  log(list.length);\n"
            + "  log(list[0].innerHTML);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <button>None</button>\n"
            + "  <button type=''>Empty</button>\n"
            + "  <button type='submit'>S1</button>\n"
            + "  <button type='invalid'>I1</button>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Baseline: a default (type='submit') button with no custom validity issue
     * matches :valid and not :invalid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void cssValidMatchesSubmitButtonWithNoError() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='submit'>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A default (type='submit') button with a custom validity message matches
     * :invalid and not :valid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void cssInvalidMatchesSubmitButtonWithCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='submit'>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A type='button' element is barred from constraint validation --
     * it must match NEITHER :valid NOR :invalid, even with no custom validity
     * issue at all.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesPlainButtonType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='button'>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Same as above, but ALSO with a custom validity message set -- the barring
     * must take priority over the (otherwise would-be-invalid) custom error;
     * neither pseudo-class should match.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesPlainButtonTypeEvenWithCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='button'>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A type='reset' is barred the same way as type='button' -- neither
     * pseudo-class should match, custom validity or not.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesResetButtonType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='reset'>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A DISABLED submit button is also barred from constraint
     * validation -- neither pseudo-class should match, even with a custom
     * validity message set.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesDisabledSubmitButton() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='submit' disabled>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Redundant-barring sanity check: type='button' AND disabled AND a custom
     * validity message all at once -- still neither pseudo-class should match.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesDisabledPlainButtonWithCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='button' disabled>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Dynamic transition: a button barred via type='button' (with a leftover
     * custom validity message set while barred) is switched to type='submit' at
     * runtime. It must now correctly participate in validation and show
     * :invalid -- confirms the barred/not-barred state is evaluated fresh each
     * time, not cached from whatever it was when setCustomValidity() was
     * originally called.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "false", "true"})
    public void cssMatchingUpdatesWhenTypeChangesFromButtonToSubmit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"

            + "    b.type = 'submit';\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='button'>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Dynamic transition, the other direction: an initially-valid submit button
     * is switched to type='button' at runtime -- it must stop matching :valid
     * (or :invalid) entirely once barred, even though it was clean before the
     * change.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "false", "false"})
    public void cssMatchingUpdatesWhenTypeChangesFromSubmitToButton() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"

            + "    b.type = 'button';\n"
            + "    log(b.matches(':valid'));\n"
            + "    log(b.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='b' type='submit'>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A textarea with no 'required' and no custom validity issue
     * matches :valid and not :invalid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void cssValidMatchesTextareaWithNoError() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t'>content</textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A textarea with a custom validity message matches :invalid and not
     * :valid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void cssInvalidMatchesTextareaWithCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    t.setCustomValidity('some error');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t'>content</textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A required, empty textarea matches :invalid (valueMissing).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void cssInvalidMatchesRequiredEmptyTextarea() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t' required></textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A required, non-empty textarea matches :valid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void cssValidMatchesRequiredNonEmptyTextarea() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t' required>content</textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A DISABLED, required,
     * empty textarea must match NEITHER :valid NOR :invalid -- disabled bars it
     * from constraint validation entirely, regardless of the would-be
     * valueMissing violation.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesDisabledRequiredEmptyTextarea() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t' required disabled></textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A READONLY, required, empty textarea. Per spec, readonly bars an element
     * from constraint validation the same way disabled does.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesReadonlyRequiredEmptyTextarea() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t' required readonly></textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Same as above but with a custom validity message set as well -- readonly
     * barring must take priority over the custom error too, same as disabled
     * does.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesReadonlyTextareaEvenWithCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    t.setCustomValidity('some error');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t' readonly>content</textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Redundant-barring sanity check: disabled AND readonly AND required AND a
     * custom validity message, all at once -- still neither pseudo-class should
     * match.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesDisabledAndReadonlyTextarea() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    t.setCustomValidity('some error');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t' required disabled readonly></textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Dynamic transition: a required, empty textarea starts out correctly
     * :invalid, then is made readonly at runtime -- must stop matching
     * :invalid (or :valid) once barred, confirming the barred state is
     * evaluated fresh rather than cached from page load.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "false", "false", "false", "true"})
    public void cssMatchingUpdatesWhenReadonlyToggledAtRuntime() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"

            + "    t.readOnly = true;\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"

            + "    t.readOnly = false;\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t' required></textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Dynamic transition, disabled variant: same idea as above but toggling
     * disabled instead of readonly.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "false", "false", "false", "true"})
    public void cssMatchingUpdatesWhenDisabledToggledAtRuntime() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"

            + "    t.disabled = true;\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"

            + "    t.disabled = false;\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <textarea id='t' required></textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Disabled propagated via an enclosing &lt;fieldset disabled&gt; must bar
     * the textarea from validation the same way an own 'disabled' attribute
     * does -- exercises the isDisabled() parent-chain walk in combination with
     * CSS matching, not just the element's own attribute.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesTextareaInDisabledFieldset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <fieldset disabled>\n"
            + "      <textarea id='t' required></textarea>\n"
            + "    </fieldset>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A text input with no 'required' and no custom validity issue
     * matches :valid and not :invalid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void cssValidMatchesInputTextWithNoError() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' value='content'>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A text input with a custom validity message matches :invalid and not
     * :valid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void cssInvalidMatchesInputTextWithCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    t.setCustomValidity('some error');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' value='content'>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A required, empty text input matches :invalid (valueMissing).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void cssInvalidMatchesRequiredEmptyInputText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A required, non-empty text input matches :valid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void cssValidMatchesRequiredNonEmptyInputText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' required value='content'>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A DISABLED, required,
     * empty text input must match NEITHER :valid NOR :invalid -- disabled bars it
     * from constraint validation entirely, regardless of the would-be
     * valueMissing violation.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesDisabledRequiredEmptyInputText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' required disabled>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A READONLY, required, empty text input. Per spec, readonly bars an element
     * from constraint validation the same way disabled does.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesReadonlyRequiredEmptyInputText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' required readonly>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Same as above but with a custom validity message set as well -- readonly
     * barring must take priority over the custom error too, same as disabled
     * does.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesReadonlyInputTextEvenWithCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    t.setCustomValidity('some error');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' readonly>content\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Redundant-barring sanity check: disabled AND readonly AND required AND a
     * custom validity message, all at once -- still neither pseudo-class should
     * match.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesDisabledAndReadonlyInputText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    t.setCustomValidity('some error');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' required disabled readonly>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Dynamic transition: a required, empty text starts out correctly
     * :invalid, then is made readonly at runtime -- must stop matching
     * :invalid (or :valid) once barred, confirming the barred state is
     * evaluated fresh rather than cached from page load.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "false", "false", "false", "true"})
    public void cssMatchingUpdatesInputTestWhenReadonlyToggledAtRuntime() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"

            + "    t.readOnly = true;\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"

            + "    t.readOnly = false;\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Dynamic transition, disabled variant: same idea as above but toggling
     * disabled instead of readonly.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "false", "false", "false", "true"})
    public void cssMatchingInputTextUpdatesWhenDisabledToggledAtRuntime() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"

            + "    t.disabled = true;\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"

            + "    t.disabled = false;\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input type='text' id='t' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Disabled propagated via an enclosing &lt;fieldset disabled&gt; must bar
     * the text input from validation the same way an own 'disabled' attribute
     * does -- exercises the isDisabled() parent-chain walk in combination with
     * CSS matching, not just the element's own attribute.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void cssNeitherMatchesInputTextInDisabledFieldset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('t');\n"
            + "    log(t.matches(':valid'));\n"
            + "    log(t.matches(':invalid'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <fieldset disabled>\n"
            + "      <input type='text' id='t' required>\n"
            + "    </fieldset>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "[object HTMLHtmlElement]"})
    public void scopeDocumentQuery() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll(':scope');\n"
            + "  log(list.length);\n"
            + "  log(list[0]);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "container"})
    public void scopeElementQuery() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var body = document.body;\n"
            + "  var list = body.querySelectorAll(':scope > #container');\n"
            + "  log(list.length);\n"
            + "  log(list[0].id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "child1", "child2"})
    public void scopeChildCombinator() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  var list = container.querySelectorAll(':scope > .target');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='child1' class='target'></div>\n"
            + "    <div>\n"
            + "      <div id='grandchild' class='target'></div>\n"
            + "    </div>\n"
            + "    <div id='child2' class='target'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true"})
    public void scopeMatchesMethod() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  var other = document.getElementById('other');\n"
            + "  log(container.matches(':scope'));\n"
            + "  log(other.matches(':scope'));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='other'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "[object HTMLHtmlElement]"})
    public void scopeDocumentFallbackQuery() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var list = document.querySelectorAll(':scope');\n"
            + "  log(list.length);\n"
            + "  log(list[0]);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void scopeDetachedFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var fragment = document.createDocumentFragment();\n"
            + "  var div = document.createElement('div');\n"
            + "  div.id = 'child';\n"
            + "  fragment.appendChild(div);\n"
            + "  log(div.matches(':scope'));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true"})
    public void scopeDocumentDefaultIsRoot() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var htmlEl = document.documentElement;\n"
            + "  log(document.querySelector(':scope') === htmlEl);\n"
            + "  log(document.querySelectorAll(':scope')[0] === htmlEl);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"middle", "deep"})
    public void scopeNestedContexts() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var outer = document.getElementById('outer');\n"
            + "  var inner = document.getElementById('inner');\n"
            + "  log(outer.querySelector(':scope > div').id);\n"
            + "  log(inner.querySelector(':scope > div').id);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='outer'>\n"
            + "    <div id='middle'>\n"
            + "      <div id='inner'>\n"
            + "        <div id='deep'></div>\n"
            + "      </div>\n"
            + "    </div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"child1", "null"})
    public void scopeQuerySelector() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  log(container.querySelector(':scope > .target').id);\n"
            + "  log(container.querySelector(':scope > .missing'));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='child1' class='target'></div>\n"
            + "    <div>\n"
            + "      <div id='grandchild' class='target'></div>\n"
            + "    </div>\n"
            + "    <div id='child2' class='target'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The scoping element itself is never part of the result of an element query.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "null"})
    public void scopeAloneInElementQuery() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  log(container.querySelectorAll(':scope').length);\n"
            + "  log(container.querySelector(':scope'));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='child'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"3", "child1", "grandchild", "child2", "3", "4"})
    public void scopeDescendantCombinator() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  var list = container.querySelectorAll(':scope .target');\n"
            + "  log(list.length);\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    log(list[i].id);\n"
            + "  }\n"
            + "  log(container.querySelectorAll(':scope > *').length);\n"
            + "  log(container.querySelectorAll(':scope *').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='child1' class='target'></div>\n"
            + "    <div>\n"
            + "      <div id='grandchild' class='target'></div>\n"
            + "    </div>\n"
            + "    <div id='child2' class='target'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"b", "b,c", "a", "c", "b", "a,c"})
    public void scopeSiblingCombinatorsAndPseudoClasses() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  log(ids(container.querySelectorAll(':scope > #a + .item')));\n"
            + "  log(ids(container.querySelectorAll(':scope > #a ~ .item')));\n"
            + "  log(ids(container.querySelectorAll(':scope > .item:first-child')));\n"
            + "  log(ids(container.querySelectorAll(':scope > .item:last-child')));\n"
            + "  log(ids(container.querySelectorAll(':scope > .item:nth-child(2)')));\n"
            + "  log(ids(container.querySelectorAll(':scope > :not(#b)')));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='a' class='item'></div>\n"
            + "    <div id='b' class='item'></div>\n"
            + "    <div id='c' class='item'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"a,c", "a,inner"})
    public void scopeSelectorList() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  log(ids(container.querySelectorAll(':scope > #a, :scope > #c')));\n"
            // the result is in document order, not in the order of the selector list
            + "  log(ids(container.querySelectorAll('#inner, :scope > #a')));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='a'></div>\n"
            + "    <div id='b'>\n"
            + "      <div id='inner'></div>\n"
            + "    </div>\n"
            + "    <div id='c'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Siblings of the scoping element are not descendants and therefore never found by an element query.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0", "1"})
    public void scopeSiblingOfContextIsNotFound() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  log(container.querySelectorAll(':scope + div').length);\n"
            + "  log(container.querySelectorAll(':scope ~ div').length);\n"
            + "  log(document.body.querySelectorAll(':scope > #container + #next').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='child'></div>\n"
            + "  </div>\n"
            + "  <div id='next'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "0", "true"})
    public void scopeInsideNot() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  log(document.querySelectorAll(':not(:scope)').length == document.querySelectorAll('*').length - 1);\n"
            + "  log(document.querySelectorAll('html:not(:scope)').length);\n"
            + "  log(container.querySelectorAll('div:not(:scope)').length == container.querySelectorAll('div').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='child1'></div>\n"
            + "    <div id='child2'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "2"})
    public void scopeCaseInsensitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var container = document.getElementById('container');\n"
            + "  log(container.querySelectorAll(':SCOPE > .target').length);\n"
            + "  log(container.querySelectorAll(':Scope > .target').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='child1' class='target'></div>\n"
            + "    <div>\n"
            + "      <div id='grandchild' class='target'></div>\n"
            + "    </div>\n"
            + "    <div id='child2' class='target'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException"})
    @HtmlUnitNYI(
            CHROME = {"SyntaxError/DOMException", "[object NodeList]", "SyntaxError/DOMException"},
            EDGE = {"SyntaxError/DOMException", "[object NodeList]", "SyntaxError/DOMException"},
            FF = {"SyntaxError/DOMException", "[object NodeList]", "SyntaxError/DOMException"},
            FF_ESR = {"SyntaxError/DOMException", "[object NodeList]", "SyntaxError/DOMException"})
    public void scopeInvalidForms() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    log(document.querySelectorAll(':scope()'));\n"
            + "  } catch(e) { logEx(e) }\n"
            + "  try {\n"
            + "    log(document.querySelectorAll('::scope'));\n"
            + "  } catch(e) { logEx(e) }\n"
            + "  try {\n"
            + "    log(document.querySelectorAll(':scopes'));\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * For matches() the element itself is the scoping element.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "false", "true", "true", "true", "false", "true", "true"})
    public void scopeMatchesWithCombinators() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var other = document.getElementById('other');\n"
            + "  log(other.matches(':scope > div'));\n"
            + "  log(other.matches(':scope div'));\n"
            + "  log(other.matches('div:scope'));\n"
            + "  log(other.matches(':scope.inner'));\n"
            + "  log(other.matches(':scope, .nope'));\n"
            + "  log(other.matches(':not(:scope)'));\n"
            + "  log(other.matches('#container > :scope'));\n"
            + "  log(other.matches('#container :scope'));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container' class='outer'>\n"
            + "    <div id='other' class='inner'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true"})
    public void scopeClosest() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var other = document.getElementById('other');\n"
            + "  log(other.closest(':scope') === other);\n"
            + "  log(other.closest('#container > :scope') === other);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <div id='other'></div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "3", "p2", "true"})
    public void scopeDetachedElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.createElement('div');\n"
            + "  div.innerHTML = '<p id=\"p1\"></p><div><p id=\"p2\"></p></div><p id=\"p3\"></p>';\n"
            + "  log(div.querySelectorAll(':scope > p').length);\n"
            + "  log(div.querySelectorAll(':scope p').length);\n"
            + "  log(div.querySelector(':scope > div > p').id);\n"
            + "  log(div.matches(':scope'));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * For a document query the scoping element is the root element.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "2", "true", "0", "1", "1"})
    public void scopeDocumentChildCombinator() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.querySelectorAll(':scope > body').length);\n"
            + "  log(document.querySelectorAll(':scope > head, :scope > body').length);\n"
            + "  log(document.querySelector(':scope > body') === document.body);\n"
            + "  log(document.querySelectorAll(':scope > div').length);\n"
            + "  log(document.querySelectorAll(':scope body').length);\n"
            + "  log(document.documentElement.querySelectorAll(':scope > body').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='container'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Inside of a style sheet there is no scoping element, :scope matches the root element.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 255)", "rgb(255, 0, 0)"})
    public void scopeInStyleSheet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  :scope { color: red; }\n"
            + "  :scope > body { background-color: blue; }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(getComputedStyle(document.documentElement).color);\n"
            + "  log(getComputedStyle(document.body).backgroundColor);\n"
            + "  log(getComputedStyle(document.body).color);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The scoping element of a document query is the root element of this very document,
     * not the one of the current page.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "true", "false", "1"})
    public void scopeCreatedDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var doc = document.implementation.createHTMLDocument('test');\n"
            + "  log(doc.querySelectorAll(':scope').length);\n"
            + "  log(doc.querySelector(':scope') === doc.documentElement);\n"
            + "  log(doc.querySelector(':scope') === document.documentElement);\n"
            + "  log(doc.querySelectorAll(':scope > body').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "false", "1"})
    public void scopeIframeDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var frameDoc = document.getElementById('frame').contentDocument;\n"
            + "  log(frameDoc.querySelector(':scope') === frameDoc.documentElement);\n"
            + "  log(frameDoc.querySelector(':scope') === document.documentElement);\n"
            + "  log(frameDoc.querySelectorAll(':scope > body').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <iframe id='frame'></iframe>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The root element is looked up for every query.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "newRoot", "1"})
    public void scopeReplacedRootElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var html = document.createElement('html');\n"
            + "  html.id = 'newRoot';\n"
            // logging uses the document title, this requires a head
            + "  html.appendChild(document.createElement('head'));\n"
            + "  html.appendChild(document.createElement('body'));\n"
            + "  document.replaceChild(html, document.documentElement);\n"
            + "  log(document.querySelectorAll(':scope').length);\n"
            + "  log(document.querySelector(':scope').id);\n"
            + "  log(document.querySelectorAll(':scope > body').length);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Without a root element there is nothing the document query can match.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "null"})
    public void scopeWithoutRootElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var results = [];\n"
            + "  document.removeChild(document.documentElement);\n"
            + "  results.push(document.querySelectorAll(':scope').length);\n"
            + "  results.push(String(document.querySelector(':scope')));\n"
            // logging uses the document title, this requires a root element with a head
            + "  var html = document.createElement('html');\n"
            + "  html.appendChild(document.createElement('head'));\n"
            + "  document.appendChild(html);\n"
            + "  for (var i = 0; i < results.length; i++) {\n"
            + "    log(results[i]);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * :scope has the specificity of a pseudo-class, like :root.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 128, 0)"})
    public void scopeInStyleSheetSpecificity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            // the pseudo-class wins against the type selector, even if it is defined first
            + "  :scope { color: red; }\n"
            + "  html { color: blue; }\n"
            // same specificity, the later rule wins
            + "  :root { background-color: blue; }\n"
            + "  :scope { background-color: green; }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var style = getComputedStyle(document.documentElement);\n"
            + "  log(style.color);\n"
            + "  log(style.backgroundColor);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The names of pseudo classes (and the keywords inside of the arguments) are ASCII case insensitive.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"li1", "li3", "li2", "li3", "li1,li3", "li1,li3", "li2", "c", "t", "empty", "true"})
    public void pseudoClassNamesAreCaseInsensitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function test() {\n"
            + "  log(ids(document.querySelectorAll('li:FIRST-CHILD')));\n"
            + "  log(ids(document.querySelectorAll('li:Last-Child')));\n"
            + "  log(ids(document.querySelectorAll('li:NTH-CHILD(2)')));\n"
            + "  log(ids(document.querySelectorAll('li:Nth-Last-Child(1)')));\n"
            + "  log(ids(document.querySelectorAll('li:nth-child(2N+1)')));\n"
            + "  log(ids(document.querySelectorAll('li:nth-child(ODD)')));\n"
            + "  log(ids(document.querySelectorAll('li:NOT(.a)')));\n"
            + "  log(ids(document.querySelectorAll('input:CHECKED')));\n"
            + "  log(ids(document.querySelectorAll('input:Disabled')));\n"
            + "  log(ids(document.querySelectorAll('p:EMPTY')));\n"
            + "  log(document.querySelector(':ROOT') === document.documentElement);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <ul id='list'>\n"
            + "    <li id='li1' class='a'></li>\n"
            + "    <li id='li2'></li>\n"
            + "    <li id='li3' class='a'></li>\n"
            + "  </ul>\n"
            + "  <input id='c' type='checkbox' checked>\n"
            + "  <input id='t' type='text' disabled>\n"
            + "  <p id='empty'></p>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * :nth-child(An+B of S) counts only the siblings matching S.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"li1", "li3", "li1,li4,li7", "li3,li6", "li1,li4,li7", "li1,li3", "li2", "li1", "li4", "",
                       "li7", "", "SyntaxError/DOMException"},
            FF = {"li1", "li3", "li1,li4,li7", "li3,li6", "li1,li4,li7", "li1,li3", "li2", "li1", "li4", "",
                  "li7", "", "li1"},
            FF_ESR = {"li1", "li3", "li1,li4,li7", "li3,li6", "li1,li4,li7", "li1,li3", "li2", "li1", "li4", "",
                      "li7", "", "li1"})
    @HtmlUnitNYI(
            CHROME = {"li1", "li3", "li1,li4,li7", "li3,li6", "li1,li4,li7", "li1,li3", "li2", "li1", "li4", "",
                      "li7", "", "li1"},
            EDGE = {"li1", "li3", "li1,li4,li7", "li3,li6", "li1,li4,li7", "li1,li3", "li2", "li1", "li4", "",
                    "li7", "", "li1"})
    public void nth_child_of() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function q(selector) {\n"
            + "  try { log(ids(document.querySelectorAll(selector))); } catch(e) { logEx(e); }\n"
            + "}\n"
            + "function test() {\n"
            + "  q(\'li:nth-child(1 of .x)\');\n"
            + "  q(\'li:nth-child(2 of .x)\');\n"
            + "  q(\'li:nth-child(odd of .x)\');\n"
            + "  q(\'li:nth-child(even of .x)\');\n"
            + "  q(\'li:nth-child(2n+1 of .x)\');\n"
            + "  q(\'li:nth-child(-n+2 of .x)\');\n"
            + "  q(\'li:nth-child(1 of .y, li:not(.x))\');\n"
            + "  q(\'li:nth-child(1 of li)\');\n"
            + "  q(\':nth-child(3 of .x)\');\n"
            + "  q(\'li:nth-child(2 of .x):not(#li3)\');\n"
            + "  q(\'li.y:nth-child(5 of .x)\');\n"
            + "  q(\'li:nth-child(1 of .unknown)\');\n"
            + "  q(\'li:NTH-CHILD(1 OF .x)\');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1' class='x'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3' class='x'></li>\n"
            + "  <li id='li4' class='x'></li>\n"
            + "  <li id='li5'></li>\n"
            + "  <li id='li6' class='x'></li>\n"
            + "  <li id='li7' class='x y'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * :nth-last-child(An+B of S) counts only the siblings matching S.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"li7", "li6", "li1,li4,li7", "li6,li7", "li5"})
    public void nth_last_child_of() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function q(selector) {\n"
            + "  try { log(ids(document.querySelectorAll(selector))); } catch(e) { logEx(e); }\n"
            + "}\n"
            + "function test() {\n"
            + "  q(\'li:nth-last-child(1 of .x)\');\n"
            + "  q(\'li:nth-last-child(2 of .x)\');\n"
            + "  q(\'li:nth-last-child(odd of .x)\');\n"
            + "  q(\'li:nth-last-child(-n+2 of .x)\');\n"
            + "  q(\'li:nth-last-child(1 of :not(.x))\');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1' class='x'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3' class='x'></li>\n"
            + "  <li id='li4' class='x'></li>\n"
            + "  <li id='li5'></li>\n"
            + "  <li id='li6' class='x'></li>\n"
            + "  <li id='li7' class='x y'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Whitespace inside of :nth-child(An+B of S).
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"li1,li4,li7", "li1,li3,li6", "li1,li4,li7"})
    public void nth_child_of_spaces() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function q(selector) {\n"
            + "  try { log(ids(document.querySelectorAll(selector))); } catch(e) { logEx(e); }\n"
            + "}\n"
            + "function test() {\n"
            + "  q(\'li:nth-child( 2n + 1 of .x )\');\n"
            + "  q(\'li:nth-child(2n+1   of   .x,   #li2)\');\n"
            + "  q(\'li:nth-child(  odd  of  .x  )\');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1' class='x'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3' class='x'></li>\n"
            + "  <li id='li4' class='x'></li>\n"
            + "  <li id='li5'></li>\n"
            + "  <li id='li6' class='x'></li>\n"
            + "  <li id='li7' class='x y'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Invalid usages of the 'of S' syntax.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
                       "SyntaxError/DOMException", "SyntaxError/DOMException", "",
                       "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException"},
            FF = {"SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
                  "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
                  "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException"},
            FF_ESR = {"SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
                      "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
                      "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException"})
    @HtmlUnitNYI(
            FF = {"SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
                  "SyntaxError/DOMException", "SyntaxError/DOMException", "",
                  "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException"},
            FF_ESR = {"SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
                      "SyntaxError/DOMException", "SyntaxError/DOMException", "",
                      "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException"})
    public void nth_child_of_invalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function q(selector) {\n"
            + "  try { log(ids(document.querySelectorAll(selector))); } catch(e) { logEx(e); }\n"
            + "}\n"
            + "function test() {\n"
            + "  q(\'li:nth-of-type(1 of .x)\');\n"
            + "  q(\'li:nth-last-of-type(1 of .x)\');\n"
            + "  q(\'li:nth-child(of .x)\');\n"
            + "  q(\'li:nth-child(1 of)\');\n"
            + "  q(\'li:nth-child(1 of .x,)\');\n"
            + "  q(\'li:nth-child(1 of ::before)\');\n"
            + "  q(\'li:nth-child(1 of :unknown)\');\n"
            + "  q(\'li:nth-child(1 .x)\');\n"
            + "  q(\'li:nth-child(1of .x)\');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1' class='x'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3' class='x'></li>\n"
            + "  <li id='li4' class='x'></li>\n"
            + "  <li id='li5'></li>\n"
            + "  <li id='li6' class='x'></li>\n"
            + "  <li id='li7' class='x y'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The whitespace rules of the An+B microsyntax.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"li1,li3,li5,li7", "li1,li3,li5,li7", "li1,li3,li5,li7", "li1,li2,li3", "li6,li7", "li5", "", "li2",
             "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
             "SyntaxError/DOMException", "li6,li7", "li2,li5"})
    public void nth_child_anb() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function q(selector) {\n"
            + "  try { log(ids(document.querySelectorAll(selector))); } catch(e) { logEx(e); }\n"
            + "}\n"
            + "function test() {\n"
            + "  q(\'li:nth-child(2n + 1)\');\n"
            + "  q(\'li:nth-child(2n- 1)\');\n"
            + "  q(\'li:nth-child(2n -1)\');\n"
            + "  q(\'li:nth-child(-n + 3)\');\n"
            + "  q(\'li:nth-child(+n+6)\');\n"
            + "  q(\'li:nth-child(+5)\');\n"
            + "  q(\'li:nth-child(-1)\');\n"
            + "  q(\'li:nth-child(0n+2)\');\n"
            + "  q(\'li:nth-child(+ 2n)\');\n"
            + "  q(\'li:nth-child(2 n)\');\n"
            + "  q(\'li:nth-child(2n + + 1)\');\n"
            + "  q(\'li:nth-child(2n+ -1)\');\n"
            + "  q(\'li:nth-last-child( -n + 2 )\');\n"
            + "  q(\'li:nth-of-type( 3n - 1 )\');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1' class='x'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3' class='x'></li>\n"
            + "  <li id='li4' class='x'></li>\n"
            + "  <li id='li5'></li>\n"
            + "  <li id='li6' class='x'></li>\n"
            + "  <li id='li7' class='x y'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * :nth-child(An+B of S) and matches() / closest().
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "false", "true", "UL"})
    public void nth_child_of_matchesClosest() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function q(selector) {\n"
            + "  try { log(ids(document.querySelectorAll(selector))); } catch(e) { logEx(e); }\n"
            + "}\n"
            + "function test() {\n"
            + "  var li4 = document.getElementById('li4');\n"
            + "  log(li4.matches(':nth-child(3 of .x)'));\n"
            + "  log(li4.matches(':nth-child(2 of .x)'));\n"
            + "  log(li4.matches(':nth-last-child(3 of .x)'));\n"
            + "  log(li4.closest(':nth-child(1 of ul)').tagName);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1' class='x'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3' class='x'></li>\n"
            + "  <li id='li4' class='x'></li>\n"
            + "  <li id='li5'></li>\n"
            + "  <li id='li6' class='x'></li>\n"
            + "  <li id='li7' class='x y'></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The specificity of :nth-child(An+B of S) is the one of the pseudo-class plus S.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 128, 0)", "rgb(255, 0, 0)", "rgb(0, 0, 255)"})
    public void nth_child_of_style() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function ids(list) {\n"
            + "  var result = [];\n"
            + "  for (var i = 0; i < list.length; i++) {\n"
            + "    result.push(list[i].id);\n"
            + "  }\n"
            + "  return result.join(',');\n"
            + "}\n"
            + "function q(selector) {\n"
            + "  try { log(ids(document.querySelectorAll(selector))); } catch(e) { logEx(e); }\n"
            + "}\n"
            + "function test() {\n"
            + "  log(getComputedStyle(document.getElementById('li1')).color);\n"
            + "  log(getComputedStyle(document.getElementById('li3')).color);\n"
            + "  log(getComputedStyle(document.getElementById('li4')).color);\n"
            + "  log(getComputedStyle(document.getElementById('li7')).color);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<ul>\n"
            + "  <li id='li1' class='x'></li>\n"
            + "  <li id='li2'></li>\n"
            + "  <li id='li3' class='x'></li>\n"
            + "  <li id='li4' class='x'></li>\n"
            + "  <li id='li5'></li>\n"
            + "  <li id='li6' class='x'></li>\n"
            + "  <li id='li7' class='x y'></li>\n"
            + "</ul>\n"
            + "<style>\n"
            + "  li:nth-child(odd of .x) { color: rgb(255, 0, 0); }\n"
            + "  li.x { color: rgb(0, 128, 0); }\n"
            + "  li:nth-last-child(1 of .x) { color: rgb(0, 0, 255); }\n"
            + "</style>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"r1,r2,p1", "c1,c2,r1,r2,p1", "c2,p1"})
    public void indeterminate() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump() {\n"
            + "    log(Array.from(document.querySelectorAll(':indeterminate')).map(e => e.id));\n"
            + "  }\n"
            + "  function test() {\n"
            + "    dump();\n"
            + "    document.getElementById('c1').indeterminate = true;\n"
            + "    document.getElementById('c2').indeterminate = true;\n"
            + "    document.getElementById('t1').indeterminate = true;\n"
            + "    document.getElementById('r3').indeterminate = true;\n"
            + "    dump();\n"
            + "    document.getElementById('c1').click();\n"
            + "    document.getElementById('r1').click();\n"
            + "    dump();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input type='checkbox' id='c1'><input type='checkbox' id='c2' checked><input id='t1'>\n"
            + "  <form><input type='radio' name='r' id='r1'><input type='radio' name='r' id='r2'></form>\n"
            + "  <form><input type='radio' name='r' id='r3'><input type='radio' name='r' id='r4' checked></form>\n"
            + "  <progress id='p1'></progress><progress id='p2' value='0.5'></progress>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b")
    public void nestingSelectorChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var e = a.querySelector('& > div');\n"
            + "    log(e ? e.id : 'null');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("c")
    public void nestingSelectorChildPath() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var e = a.querySelector('& > div > p');\n"
            + "    log(e ? e.id : 'null');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void nestingSelectorChildNotFound() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var e = a.querySelector('& > p');\n"
            + "    log(e ? e.id : 'null');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b")
    public void nestingSelectorDescendant() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var e = a.querySelector('& .k');\n"
            + "    log(e ? e.id : 'null');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void nestingSelectorOnly() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var e = a.querySelector('&');\n"
            + "    log(e ? e.id : 'null');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b")
    public void nestingSelectorInsideIs() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var e = a.querySelector(':is(&) > div');\n"
            + "    log(e ? e.id : 'null');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b")
    public void nestingSelectorInsideNot() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var e = a.querySelector(':not(&)');\n"
            + "    log(e ? e.id : 'null');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void nestingSelectorMatches() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('a').matches('&'));\n"
            + "    log(document.getElementById('b').matches('&'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void nestingSelectorMatchesClass() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('a').matches('&.k'));\n"
            + "    log(document.getElementById('b').matches('&.k'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void nestingSelectorMatchesElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('a').matches('div&'));\n"
            + "    log(document.getElementById('b').matches('div&'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void nestingSelectorMatchesChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('a').matches('& > div'));\n"
            + "    log(document.getElementById('b').matches('& > div'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"c", "null"})
    public void nestingSelectorClosest() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var c = document.getElementById('c');\n"
            + "    log(c.closest('&').id);\n"
            + "    log(c.closest('& div'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "HTML", "1"})
    public void nestingSelectorDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var list = document.querySelectorAll('&');\n"
            + "    log(list.length);\n"
            + "    log(list[0].nodeName);\n"
            + "    log(document.querySelectorAll('& > body').length);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void nestingSelectorBeforeElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      log(document.getElementById('a').querySelector('&div'));\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='a'><div id='b' class='k'><p id='c'></p></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"&", "& #b", "rgb(1, 2, 3)", "rgb(0, 128, 0)"})
    public void nestingSelectorStyleSheet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  html { color: green; }\n"
            + "  & { color: red; }\n"
            + "  & #b { color: rgb(1, 2, 3); }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules[1].selectorText);\n"
            + "    log(rules[2].selectorText);\n"
            + "    log(getComputedStyle(document.getElementById('b')).color);\n"
            + "    // the specificity of the nesting selector is 0\n"
            + "    log(getComputedStyle(document.documentElement).color);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='b'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A missing closing bracket is added at the end (#577).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "2", "1", "2", "1"})
    public void notClosedAttribute() throws Exception {
        notClosed("[abc",
                "p[abc",
                "[abc=x",
                "[abc~=x",
                "[abc='x' i");
    }

    /**
     * An open string is closed at the end.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1"})
    public void notClosedString() throws Exception {
        notClosed("[abc='x",
                "[abc=\\\"x y");
    }

    /**
     * All open brackets are closed at the end.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "0", "1", "1"})
    public void notClosedFunction() throws Exception {
        notClosed("p:not(.c",
                "p:is(.c",
                "p:not([abc",
                "p:not(:is(.c",
                "p:nth-child(1");
    }

    /**
     * An open comment is closed at the end.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void notClosedComment() throws Exception {
        notClosed("p/* x");
    }

    /**
     * Closing the open parts does not make an invalid selector valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
             "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException"})
    public void notClosedInvalid() throws Exception {
        notClosed("[",
                "[abc=",
                "[abc=x, p",
                "[abc]]",
                "p)",
                "p:not(");
    }

    private void notClosed(final String... selectors) throws Exception {
        final StringBuilder html = new StringBuilder(DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body><p abc='x' class='c'>1</p><p abc='x y'>2</p>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION);
        for (final String selector : selectors) {
            html.append("try { log(document.querySelectorAll(\"")
                .append(selector)
                .append("\").length); } catch(e) { logEx(e); }\n");
        }
        html.append("</script></body></html>");

        loadPageVerifyTitle2(html.toString());
    }

    /**
     * The same for matches(), closest(), querySelector(), and selectorText.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "P", "P", "[abc]"})
    public void notClosedOtherMethods() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><style>p { color: red }</style></head>\n"
            + "<body><p id='p' abc='x'>1</p>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var p = document.getElementById('p');\n"
            + "  log(p.matches('[abc'));\n"
            + "  log(p.closest('[abc').tagName);\n"
            + "  log(document.querySelector('[abc').tagName);\n"
            + "  var rule = document.styleSheets[0].cssRules[0];\n"
            + "  rule.selectorText = '[abc';\n"
            + "  log(rule.selectorText);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
