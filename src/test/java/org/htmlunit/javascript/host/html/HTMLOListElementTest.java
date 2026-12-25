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
package org.htmlunit.javascript.host.html;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.html.HtmlOrderedList;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Unit tests for {@link HTMLOListElement}.
 *
 * @author Daniel Gredler
 * @author Ronald Brill
 * @author Frank Danek
 */
public class HTMLOListElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLOListElement]")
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
            + "  <ol id='myId'/>\n"
            + "</body></html>";

        final WebDriver driver = loadPageVerifyTitle2(html);
        if (driver instanceof HtmlUnitDriver) {
            final WebElement element = driver.findElement(By.id("myId"));
            assertTrue(toHtmlElement(element) instanceof HtmlOrderedList);
        }
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "true", "true", "true", "null", "", "blah", "2",
             "true", "false", "true", "false", "", "null", "", "null"})
    public void compact() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "  <head>\n"
                + "    <script>\n"
                + LOG_TITLE_FUNCTION
                + "      function test() {\n"
                + "        log(document.getElementById('o1').compact);\n"
                + "        log(document.getElementById('o2').compact);\n"
                + "        log(document.getElementById('o3').compact);\n"
                + "        log(document.getElementById('o4').compact);\n"
                + "        log(document.getElementById('o1').getAttribute('compact'));\n"
                + "        log(document.getElementById('o2').getAttribute('compact'));\n"
                + "        log(document.getElementById('o3').getAttribute('compact'));\n"
                + "        log(document.getElementById('o4').getAttribute('compact'));\n"

                + "        document.getElementById('o1').compact = true;\n"
                + "        document.getElementById('o2').compact = false;\n"
                + "        document.getElementById('o3').compact = 'xyz';\n"
                + "        document.getElementById('o4').compact = null;\n"
                + "        log(document.getElementById('o1').compact);\n"
                + "        log(document.getElementById('o2').compact);\n"
                + "        log(document.getElementById('o3').compact);\n"
                + "        log(document.getElementById('o4').compact);\n"
                + "        log(document.getElementById('o1').getAttribute('compact'));\n"
                + "        log(document.getElementById('o2').getAttribute('compact'));\n"
                + "        log(document.getElementById('o3').getAttribute('compact'));\n"
                + "        log(document.getElementById('o4').getAttribute('compact'));\n"
                + "      }\n"
                + "    </script>\n"
                + "  </head>\n"
                + "  <body onload='test()'>\n"
                + "    <ol id='o1'><li>a</li><li>b</li></ol>\n"
                + "    <ol compact='' id='o2'><li>a</li><li>b</li></ol>\n"
                + "    <ol compact='blah' id='o3'><li>a</li><li>b</li></ol>\n"
                + "    <ol compact='2' id='o4'><li>a</li><li>b</li></ol>\n"
                + "  </body>\n"
                + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "", "blah", "A", "null", "", "blah", "A", "1", "a", "A", "i", "I", "u"})
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "  <head>\n"
                + "    <script>\n"
                + LOG_TITLE_FUNCTION
                + "      function test() {\n"
                + "        log(document.getElementById('o1').type);\n"
                + "        log(document.getElementById('o2').type);\n"
                + "        log(document.getElementById('o3').type);\n"
                + "        log(document.getElementById('o4').type);\n"
                + "        log(document.getElementById('o1').getAttribute('type'));\n"
                + "        log(document.getElementById('o2').getAttribute('type'));\n"
                + "        log(document.getElementById('o3').getAttribute('type'));\n"
                + "        log(document.getElementById('o4').getAttribute('type'));\n"

                + "        document.getElementById('o1').type = '1';\n"
                + "        log(document.getElementById('o1').type);\n"

                + "        document.getElementById('o1').type = 'a';\n"
                + "        log(document.getElementById('o1').type);\n"

                + "        document.getElementById('o1').type = 'A';\n"
                + "        log(document.getElementById('o1').type);\n"

                + "        document.getElementById('o1').type = 'i';\n"
                + "        log(document.getElementById('o1').type);\n"

                + "        document.getElementById('o1').type = 'I';\n"
                + "        log(document.getElementById('o1').type);\n"

                + "        try { document.getElementById('o1').type = 'u' } catch(e) {logEx(e);}\n"
                + "        log(document.getElementById('o1').type);\n"
                + "      }\n"
                + "    </script>\n"
                + "  </head>\n"
                + "  <body onload='test()'>\n"
                + "    <ol id='o1'><li>a</li><li>b</li></ol>\n"
                + "    <ol type='' id='o2'><li>a</li><li>b</li></ol>\n"
                + "    <ol type='blah' id='o3'><li>a</li><li>b</li></ol>\n"
                + "    <ol type='A' id='o4'><li>a</li><li>b</li></ol>\n"
                + "  </body>\n"
                + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"reversed: [false][true][true][true]", "[][null][][null][null][null]"})
    public void booleanProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['reversed', 'reversed']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('ol');\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'true', 'false'].forEach(v => {\n"
            + "        e.setAttribute(p[1], v);\n"
            + "        res.push(e[p[0]]);\n"
            + "      });\n"
            + "      log(p[0] + ': ' + res.map(v => '[' + v + ']').join(''));\n"
            + "\n"
            + "      res = [];\n"
            + "      [true, false, 'x', '', null, 0].forEach(v => {\n"
            + "        e.setAttribute(p[1], 'old');\n"
            + "        e[p[0]] = v;\n"
            + "        res.push(e.getAttribute(p[1]));\n"
            + "      });\n"
            + "      log(res.map(v => '[' + v + ']').join(''));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"start: [1][1][1][7][8][9][10][-7][7][50][1]", "[7][-7][7][0][0][0]"})
    public void numberProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['start', 'start']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('ol');\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'abc', '7', ' 8', '+9', '10px', '-7', '7.9', '50%', '99999999999'].forEach(v => {\n"
            + "        e.setAttribute(p[1], v);\n"
            + "        res.push(e[p[0]]);\n"
            + "      });\n"
            + "      log(p[0] + ': ' + res.map(v => '[' + v + ']').join(''));\n"
            + "\n"
            + "      res = [];\n"
            + "      [7, -7, 7.9, 'x', null, NaN].forEach(v => {\n"
            + "        e.setAttribute(p[1], 'old');\n"
            + "        e[p[0]] = v;\n"
            + "        res.push(e.getAttribute(p[1]));\n"
            + "      });\n"
            + "      log(res.map(v => '[' + v + ']').join(''));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("5 5 5 -5 0 0 5 5 1 1 1 40000 2147483647 1 -2147483648 1 1")
    public void parseStart() throws Exception {
        parseAttribute("ol", "start", "start");
    }

    private void parseAttribute(final String tag, final String attribute, final String property) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var values = ['5', ' 5', '+5', '-5', '-0', '0', '5px', '5.9', '1e3', '', 'abc', '40000',\n"
            + "        '2147483647', '2147483648', '-2147483648', '-2147483649', '99999999999999999999999'];\n"
            + "  var result = values.map(function(value) {\n"
            + "    var elem = document.createElement('" + tag + "');\n"
            + "    elem.setAttribute('" + attribute + "', value);\n"
            + "    return elem." + property + ";\n"
            + "  });\n"
            + "  log(result.join(' '));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
