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
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HTMLMeterElement}.
 *
 * @author Marc Guillemot
 * @author Frank Danek
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class HTMLMeterElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("[object HTMLMeterElement]")
    public void tag() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<meter id='it' min='200' max='500' value='350'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(document.getElementById('it'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"number200", "number500", "number200", "number500", "number350", "number350"})
    public void properties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<meter id='it' min='200' max='500' value='350'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var elt = document.getElementById('it');\n"
            + "if (window.HTMLMeterElement) {\n"
            + "  log(typeof(elt.min) + elt.min);\n"
            + "  log(typeof(elt.max) + elt.max);\n"
            + "  log(typeof(elt.low) + elt.low);\n"
            + "  log(typeof(elt.high) + elt.high);\n"
            + "  log(typeof(elt.value) + elt.value);\n"
            + "  log(typeof(elt.optimum) + elt.optimum);\n"
            + "}\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "1", "2", "1", "1"})
    public void labels() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      debug(document.getElementById('e1'));\n"
            + "      debug(document.getElementById('e2'));\n"
            + "      debug(document.getElementById('e3'));\n"
            + "      debug(document.getElementById('e4'));\n"
            + "      var labels = document.getElementById('e4').labels;\n"
            + "      document.body.removeChild(document.getElementById('l4'));\n"
            + "      debug(document.getElementById('e4'));\n"
            + "      log(labels ? labels.length : labels);\n"
            + "    }\n"
            + "    function debug(e) {\n"
            + "      log(e.labels ? e.labels.length : e.labels);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1'>e 1</meter><br>\n"
            + "  <label>something <label> click here <meter id='e2'>e 2</meter></label></label><br>\n"
            + "  <label for='e3'> and here</label>\n"
            + "  <meter id='e3'>e 3</meter><br>\n"
            + "  <label id='l4' for='e4'> what about</label>\n"
            + "  <label> this<meter id='e4'>e 4</meter></label><br>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0 0 1 0 1 0.5")
    public void defaults() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("500 0 500 0 500 250")
    public void valueGreaterMax() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' max='500' value='600'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("10 10 20 10 20 15")
    public void valueLessMin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' min='10' max='20' value='5'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("10 10 10 10 10 10")
    public void maxLessMin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' min='10' max='5' value='7'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("5 0 10 0 10 5")
    public void lowHighOutOfRange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' max='10' value='5' low='-5' high='20'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("5 0 10 6 6 5")
    public void highLessLow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' max='10' value='5' low='6' high='4'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("5 0 10 10 10 5")
    public void lowGreaterMax() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' max='10' value='5' low='20'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("2 2 8 2 8 5")
    public void optimumDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' min='2' max='8'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0 0 8 0 8 8")
    public void optimumOutOfRange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' max='8' optimum='20'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0 0 1 0 1 0.5")
    public void attributesInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' value='abc' min='x' max='NaN' low='Infinity' high='' optimum='-'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "3 1 10 2 9 4",
            FF = "1 1 10 2 9 5.5",
            FF_ESR = "1 1 10 2 9 5.5")
    @HtmlUnitNYI(FF = "3 1 10 2 9 4",
            FF_ESR = "3 1 10 2 9 4")
    public void attributesLenient() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' value='3px' min=' 1' max='+10' low='2.' high='9e0' optimum='4abc'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"3 1 10 2 9 4", "3 1 10 2 9 4"})
    public void setters() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = 3;\n"
            + "      e1.min = 1;\n"
            + "      e1.max = 10;\n"
            + "      e1.low = 2;\n"
            + "      e1.high = 9;\n"
            + "      e1.optimum = 4;\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "      log(e1.getAttribute('value') + ' ' + e1.getAttribute('min') + ' ' + e1.getAttribute('max')\n"
            + "          + ' ' + e1.getAttribute('low') + ' ' + e1.getAttribute('high')\n"
            + "          + ' ' + e1.getAttribute('optimum'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0.5 0 1 0 1 0.5", "0.5 null null null null null"})
    public void settersString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = '0.5';\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "      log(e1.getAttribute('value') + ' ' + e1.getAttribute('min') + ' ' + e1.getAttribute('max')\n"
            + "          + ' ' + e1.getAttribute('low') + ' ' + e1.getAttribute('high')\n"
            + "          + ' ' + e1.getAttribute('optimum'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1 0 1 0 1 0.5", "7 null null null null null"})
    public void setterOutOfRange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = 7;\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "      log(e1.getAttribute('value') + ' ' + e1.getAttribute('min') + ' ' + e1.getAttribute('max')\n"
            + "          + ' ' + e1.getAttribute('low') + ' ' + e1.getAttribute('high')\n"
            + "          + ' ' + e1.getAttribute('optimum'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0 0 1 0 1 0.5", "-2 null null null null null"})
    public void setterNegative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = -2;\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "      log(e1.getAttribute('value') + ' ' + e1.getAttribute('min') + ' ' + e1.getAttribute('max')\n"
            + "          + ' ' + e1.getAttribute('low') + ' ' + e1.getAttribute('high')\n"
            + "          + ' ' + e1.getAttribute('optimum'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"TypeError", "0.5 0 1 0 1 0.5", "0.5 null null null null null"})
    public void setterNaN() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      try { e1.value = NaN; } catch(e) { logEx(e); }\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "      log(e1.getAttribute('value') + ' ' + e1.getAttribute('min') + ' ' + e1.getAttribute('max')\n"
            + "          + ' ' + e1.getAttribute('low') + ' ' + e1.getAttribute('high')\n"
            + "          + ' ' + e1.getAttribute('optimum'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1' value='0.5'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"TypeError", "0 0 1 0 1 0.5", "null null null null null null"})
    public void setterInfinity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      try { e1.max = Infinity; } catch(e) { logEx(e); }\n"
            + "      log(e1.value + ' ' + e1.min + ' ' + e1.max + ' ' + e1.low + ' ' + e1.high + ' ' + e1.optimum);\n"
            + "      log(e1.getAttribute('value') + ' ' + e1.getAttribute('min') + ' ' + e1.getAttribute('max')\n"
            + "          + ' ' + e1.getAttribute('low') + ' ' + e1.getAttribute('high')\n"
            + "          + ' ' + e1.getAttribute('optimum'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <meter id='e1'>e 1</meter>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
