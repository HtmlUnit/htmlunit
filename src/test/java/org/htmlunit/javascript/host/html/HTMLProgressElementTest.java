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
 * Tests for {@link HTMLProgressElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class HTMLProgressElementTest extends WebDriverTestCase {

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
            + "  <progress id='e1'>e 1</progress><br>\n"
            + "  <label>something <label> click here <progress id='e2'>e 2</progress></label></label><br>\n"
            + "  <label for='e3'> and here</label>\n"
            + "  <progress id='e3'>e 3</progress><br>\n"
            + "  <label id='l4' for='e4'> what about</label>\n"
            + "  <label> this<progress id='e4'>e 4</progress></label><br>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "number"})
    public void value() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value);\n"
            + "      log(typeof e1.value);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0 1 -1 null null")
    public void valueDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.25 1 0.25 0.25 null")
    public void valueAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='0.25'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("1 1 1 7 null")
    public void valueAttributeGreaterMax() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='7'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0 1 0 -3 null")
    public void valueAttributeNegative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='-3'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "0 1 0 abc null",
            FF = "0 1 -1 abc null",
            FF_ESR = "0 1 -1 abc null")
    @HtmlUnitNYI(FF = "0 1 0 abc null",
            FF_ESR = "0 1 0 abc null")
    public void valueAttributeInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='abc'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "0 1 0 NaN null",
            FF = "0 1 -1 NaN null",
            FF_ESR = "0 1 -1 NaN null")
    @HtmlUnitNYI(FF = "0 1 0 NaN null",
            FF_ESR = "0 1 0 NaN null")
    public void valueAttributeNaN() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='NaN'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "0 1 0 Infinity null",
            FF = "0 1 -1 Infinity null",
            FF_ESR = "0 1 -1 Infinity null")
    @HtmlUnitNYI(FF = "0 1 0 Infinity null",
            FF_ESR = "0 1 0 Infinity null")
    public void valueAttributeInfinity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='Infinity'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.5 1 0.5 0.5 null")
    public void valueSet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = 0.5;\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.3 1 0.3 0.3 null")
    public void valueSetString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = '0.3';\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("1 1 1 5 null")
    public void valueSetGreaterMax() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = 5;\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "0 1 0 0 null",
            FF = "0 1 0 -1 null",
            FF_ESR = "0 1 0 -1 null")
    @HtmlUnitNYI(CHROME = "0 1 0 -1 null",
            EDGE = "0 1 0 -1 null")
    public void valueSetNegative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = -1;\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("2 4 0.5 2 4")
    public void valueSetInteger() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.value = 2;\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' max='4'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"TypeError", "0 1 -1 null null"})
    public void valueSetNaN() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      try { e1.value = NaN; } catch(e) { logEx(e); }\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"TypeError", "0 1 -1 null null"})
    public void valueSetInfinity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      try { e1.value = Infinity; } catch(e) { logEx(e); }\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("3 10 0.3 3 10")
    public void maxAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='3' max='10'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.5 1 0.5 0.5 0")
    public void maxAttributeZero() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='0.5' max='0'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.5 1 0.5 0.5 -2")
    public void maxAttributeNegative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='0.5' max='-2'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.5 1 0.5 0.5 abc")
    public void maxAttributeInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='0.5' max='abc'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("3 4 0.75 3 4")
    public void maxSet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.max = 4;\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='3'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("3 10 0.3 3 10")
    public void maxSetZero() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.max = 0;\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='3' max='10'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("3 10 0.3 3 10")
    public void maxSetNegative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.max = -1;\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='3' max='10'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"TypeError", "3 10 0.3 3 10"})
    public void maxSetNaN() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      try { e1.max = NaN; } catch(e) { logEx(e); }\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position + ' ' + e1.getAttribute('value') + ' ' + e1.getAttribute('max'));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='3' max='10'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("-1")
    public void positionAfterRemoveValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      e1.removeAttribute('value');\n"
            + "      log(e1.position);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='0.5'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.5 1 0.5")
    public void valueAttributeWhitespace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value=' 0.5'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "0.5 1 0.5",
            FF = "0 1 -1",
            FF_ESR = "0 1 -1")
    @HtmlUnitNYI(FF = "0.5 1 0.5",
            FF_ESR = "0.5 1 0.5")
    public void valueAttributeTrailingChars() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='0.5abc'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.5 1 0.5")
    public void valueAttributePlus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='+0.5'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0.5 1 0.5")
    public void valueAttributeExponent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='5e-1'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "2 4 0.5",
            FF = "1 1 1",
            FF_ESR = "1 1 1")
    @HtmlUnitNYI(FF = "2 4 0.5",
            FF_ESR = "2 4 0.5")
    public void maxAttributeTrailingChars() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e1 = document.getElementById('e1');\n"
            + "      log(e1.value + ' ' + e1.max + ' ' + e1.position);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <progress id='e1' value='2' max='4px'>e 1</progress>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
