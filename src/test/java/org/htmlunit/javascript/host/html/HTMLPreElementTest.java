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
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link HTMLPreElement}.
 *
 * @author Ronald Brill
 */
public class HTMLPreElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "number", "100", "77", "number", "123"})
    public void width() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var testPre = document.getElementById('testPre');\n"
            + "        log(testPre.width);\n"
            + "        log(typeof testPre.width);\n"
            + "        testPre.width = 100;\n"
            + "        log(testPre.width);\n"

            + "        var testPre = document.getElementById('testPreWidth');\n"
            + "        log(testPreWidth.width);\n"
            + "        log(typeof testPreWidth.width);\n"
            + "        testPreWidth.width = 123;\n"
            + "        log(testPreWidth.width);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <pre id='testPre'>pre content</pre>\n"
            + "    <pre id='testPreWidth' width='77'>pre content</pre>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"undefined", "undefined", "undefined", "undefined", "undefined", "undefined",
             "undefined", "left", "none", "right", "all", "2", "abc", "8"})
    public void clear() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<pre id='p1'>pre1</pre>\n"
            + "<pre id='p2' clear='left'>pre2</pre>\n"
            + "<pre id='p3' clear='all'>pre3</pre>\n"
            + "<pre id='p4' clear='right'>pre4</pre>\n"
            + "<pre id='p5' clear='none'>pre5</pre>\n"
            + "<pre id='p6' clear='2'>pre6</pre>\n"
            + "<pre id='p7' clear='foo'>pre7</pre>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function set(p, value) {\n"
            + "  try {\n"
            + "    p.clear = value;\n"
            + "  } catch(e) {\n"
            + "    log('!');\n"
            + "  }\n"
            + "}\n"
            + "var p1 = document.getElementById('p1');\n"
            + "var p2 = document.getElementById('p2');\n"
            + "var p3 = document.getElementById('p3');\n"
            + "var p4 = document.getElementById('p4');\n"
            + "var p5 = document.getElementById('p5');\n"
            + "var p6 = document.getElementById('p6');\n"
            + "var p7 = document.getElementById('p7');\n"
            + "log(p1.clear);\n"
            + "log(p2.clear);\n"
            + "log(p3.clear);\n"
            + "log(p4.clear);\n"
            + "log(p5.clear);\n"
            + "log(p6.clear);\n"
            + "log(p7.clear);\n"
            + "set(p1, 'left');\n"
            + "set(p2, 'none');\n"
            + "set(p3, 'right');\n"
            + "set(p4, 'all');\n"
            + "set(p5, 2);\n"
            + "set(p6, 'abc');\n"
            + "set(p7, '8');\n"
            + "log(p1.clear);\n"
            + "log(p2.clear);\n"
            + "log(p3.clear);\n"
            + "log(p4.clear);\n"
            + "log(p5.clear);\n"
            + "log(p6.clear);\n"
            + "log(p7.clear);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("5 5 5 -5 0 5 5 1 0 0 2147483647 0 0")
    public void parseWidth() throws Exception {
        parseAttribute("pre", "width", "width");
    }

    private void parseAttribute(final String tag, final String attribute, final String property) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var values = ['5', ' 5', '+5', '-5', '-0', '5px', '5.9', '1e3', '', 'abc',\n"
            + "        '2147483647', '2147483648', '99999999999999999999999'];\n"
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

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("5 0 -1 3 -2147483648 7 7 0 0 0 1")
    public void setWidthNumbers() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test(name, property) {\n"
            + "    var values = [5, 0, -1, 3.7, 2147483648, '7', ' 7 ', 'abc', null, undefined, true];\n"
            + "    log(values.map(function(value) {\n"
            + "      var elem = document.createElement(name);\n"
            + "      elem.setAttribute(property, '3');\n"
            + "      try {\n"
            + "        elem[property] = value;\n"
            + "        return elem.getAttribute(property);\n"
            + "      } catch(e) {\n"
            + "        return e.name + (e instanceof DOMException ? '' : '!') + elem.getAttribute(property);\n"
            + "      }\n"
            + "    }).join(' '));\n"
            + "  }\n"
            + "  test('pre', 'width');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
