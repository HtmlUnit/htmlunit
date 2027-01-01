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

import java.util.List;

import org.htmlunit.HttpMethod;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.junit.annotation.BuggyWebDriver;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * Tests for {@link HTMLSelectElement}.
 *
 * @author Mike Bowler
 * @author David K. Taylor
 * @author Marc Guillemot
 * @author Bruce Faulkner
 * @author Ahmed Ashour
 * @author Daniel Gredler
 * @author Ronald Brill
 * @author Frank Danek
 * @author Carsten Steul
 */
public class HTMLSelectElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "1", "3", "0"})
    public void getSelectedIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      log(document.form1.select1.length);\n"
            + "      log(document.form1.select1.selectedIndex);\n"

            + "      log(document.form1.selectMulti.length);\n"
            + "      log(document.form1.selectMulti.selectedIndex);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1'>One</option>\n"
            + "      <option name='option2' selected>Two</option>\n"
            + "      <option name='option3'>Three</option>\n"
            + "    </select>\n"

            + "    <select name='selectMulti' multiple>\n"
            + "      <option name='option1' selected>One</option>\n"
            + "      <option name='option2'>Two</option>\n"
            + "      <option name='option3' selected>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "0", "3", "-1"})
    public void getSelectedIndexNothingSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      log(document.form1.select1.length);\n"
            + "      log(document.form1.select1.selectedIndex);\n"

            + "      log(document.form1.selectMulti.length);\n"
            + "      log(document.form1.selectMulti.selectedIndex);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1'>One</option>\n"
            + "      <option name='option2'>Two</option>\n"
            + "      <option name='option3'>Three</option>\n"
            + "    </select>\n"

            + "    <select name='selectMulti' multiple>\n"
            + "      <option name='option1'>One</option>\n"
            + "      <option name='option2'>Two</option>\n"
            + "      <option name='option3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "-1", "0", "-1"})
    public void getSelectedIndexNoOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      log(document.form1.select1.length);\n"
            + "      log(document.form1.select1.selectedIndex);\n"

            + "      log(document.form1.selectMulti.length);\n"
            + "      log(document.form1.selectMulti.selectedIndex);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "    </select>\n"
            + "    <select name='selectMulti' multiple>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "1", "3", "2"})
    public void setSelectedIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      log(document.form1.select1.length);\n"
            + "      log(document.form1.select1.selectedIndex);\n"

            + "      document.form1.select1.selectedIndex = 2;\n"
            + "      log(document.form1.select1.length);\n"
            + "      log(document.form1.select1.selectedIndex);\n"
            + "      document.form1.select1.selectedIndex = -1;\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1' action='/foo' method='get'>\n"
            + "    <select name='select1'>\n"
            + "      <option value='option1' name='option1'>One</option>\n"
            + "      <option value='option2' name='option2' selected>Two</option>\n"
            + "      <option value='option3' name='option3'>Three</option>\n"
            + "    </select>\n"
            + "    <input type='submit' id='clickMe' name='submit' value='button'>\n"
            + "</form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("");

        final WebDriver webdriver = loadPageVerifyTitle2(html);
        webdriver.findElement(By.id("clickMe")).click();

        sleepRealBrowser(DEFAULT_WAIT_TIME.toMillis());

        assertEquals(URL_FIRST + "foo?submit=button", webdriver.getCurrentUrl());
        assertSame("method", HttpMethod.GET, getMockWebConnection().getLastMethod());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void selectedIndex2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var oSelect = document.getElementById('main');\n"
            + "      var oOption = new Option('bla', 1);\n"
            + "      oSelect.options[oSelect.options.length] = oOption;\n"
            + "      oOption.selected = false;\n"
            + "      log(oSelect.selectedIndex);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form action=''>\n"
            + "    <select id='main'/>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "2", "-1", "-1"})
    public void setSelectedIndexInvalidValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var s = document.form1.select1;\n"
            + "      s.selectedIndex = -1;\n"
            + "      log(s.selectedIndex);\n"

            + "      s.selectedIndex = 2;\n"
            + "      log(s.selectedIndex);\n"

            + "      try { s.selectedIndex = 25; } catch(e) { logEx(e) }\n"
            + "      log(s.selectedIndex);\n"

            + "      try { s.selectedIndex = -14; } catch(e) { logEx(e) }\n"
            + "      log(s.selectedIndex);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1' action='http://test' method='get'>\n"
            + "    <select name='select1'>\n"
            + "      <option value='option1' name='option1'>One</option>\n"
            + "      <option value='option2' name='option2' selected>Two</option>\n"
            + "      <option value='option3' name='option3'>Three</option>\n"
            + "    </select>\n"
            + "    <input type='submit' id='clickMe' name='submit' value='button'>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "value1", "One", "value2", "Two", "value3", "Three"})
    public void getOptions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var options = document.form1.select1.options;\n"
            + "      log(options.length);\n"
            + "      for (var i = 0; i < options.length; i++) {\n"
            + "        log(options[i].value);\n"
            + "        log(options[i].text);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "      <option name='option2' value='value2' selected>Two</option>\n"
            + "      <option name='option3' value='value3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "value1", "One", "value2", "Two", "value3", "Three"})
    public void getOptionLabel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var options = document.form1.select1.options;\n"
            + "      log(options.length);\n"
            + "      for (var i = 0; i < options.length; i++) {\n"
            + "        log(options[i].value);\n"
            + "        log(options[i].text);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1' label='OneLabel'>One</option>\n"
            + "      <option name='option2' value='value2' label='TwoLabel' selected>Two</option>\n"
            + "      <option name='option3' value='value3' label='ThreeLabel'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "true", "false"})
    public void getOptionSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var options = document.form1.select1.options;\n"
            + "      log(options[0].selected);\n"
            + "      log(options[1].selected);\n"
            + "      options[0].selected = true;\n"
            + "      log(options[0].selected);\n"
            + "      log(options[1].selected);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "      <option name='option2' value='value2' selected>Two</option>\n"
            + "      <option name='option3' value='value3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void getOptionByIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var option1 = document.f1.elements['select'][0];\n"
            + "      log(option1 != null);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='f1' action='xxx.html'>\n"
            + "    <SELECT name='select'>\n"
            + "      <OPTION value='A'>111</OPTION>\n"
            + "      <OPTION value='B'>222</OPTION>\n"
            + "    </SELECT>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("One")
    public void getOptionByOptionIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var option1 = document.form1.select1.options[0];\n"
            + "      log(option1.text);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "      <option name='option2' value='value2' selected>Two</option>\n"
            + "      <option name='option3' value='value3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "Four", "value4"})
    public void addOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var options = document.form1.select1.options;\n"
            + "      var index = options.length;\n"
            + "      options[index] = new Option('Four','value4');\n"
            + "      log(options.length);\n"
            + "      log(options[index].text);\n"
            + "      log(options[index].value);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "      <option name='option2' value='value2' selected>Two</option>\n"
            + "      <option name='option3' value='value3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "true", "4", "Four", "value4", "true", "3", "false"})
    public void addOptionSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var oSelect = document.form1.select1;\n"
            + "      var options = oSelect.options;\n"
            + "      var firstSelectedIndex = oSelect.selectedIndex;\n"
            + "      log(firstSelectedIndex);\n"
            + "      log(options[firstSelectedIndex].selected);\n"

            + "      var index = options.length;\n"
            + "      var oOption = new Option('Four','value4');\n"
            + "      oOption.selected = true;\n"
            + "      options[index] = oOption;\n"

            + "      log(options.length);\n"
            + "      log(options[index].text);\n"
            + "      log(options[index].value);\n"
            + "      log(options[index].selected);\n"
            + "      log(oSelect.selectedIndex);\n"
            + "      log(options[firstSelectedIndex].selected);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "      <option name='option2' value='value2' selected>Two</option>\n"
            + "      <option name='option3' value='value3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "Four", "value4"})
    public void addOptionWithAddMethodIndexNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var options = document.form1.select1;\n"
            + "      try {\n"
            + "        options.add(new Option('Four','value4'), null);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "      log(options.length);\n"
            + "      var index = options.length - 1;\n"
            + "      log(options[index].text);\n"
            + "      log(options[index].value);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "      <option name='option2' value='value2' selected>Two</option>\n"
            + "      <option name='option3' value='value3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for bug 1570478.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "Four", "value4", "Three b", "value3b"})
    public void addOptionWithAddMethodNoSecondParameter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var oSelect = document.form1.select1;\n"
            + "      try {\n"
            + "        oSelect.add(new Option('Four', 'value4'));\n"
            + "        log(oSelect.length);\n"
            + "        log(oSelect[oSelect.length-1].text);\n"
            + "        log(oSelect[oSelect.length-1].value);\n"

            + "        oSelect.add(new Option('Three b', 'value3b'), 3);\n"
            + "        log(oSelect[3].text);\n"
            + "        log(oSelect[3].value);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "      <option name='option2' value='value2' selected>Two</option>\n"
            + "      <option name='option3' value='value3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for bug 3319397.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "test", "testValue"})
    public void addOptionTooEmptySelectWithAddMethodIndexNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var oSelect = document.form1.select1;\n"
            + "      try {\n"
            + "        log(oSelect.length);\n"
            + "        oSelect.add(new Option('test', 'testValue'), null);\n"
            + "        log(oSelect[oSelect.length-1].text);\n"
            + "        log(oSelect[oSelect.length-1].value);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "0", "foo*"})
    public void addOptionMethodIndexMinusOneEmptySelect() throws Exception {
        addOptionMethod(", -1", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "-1", "foo"})
    public void addOptionMethodIndexMinusOneEmptySelectMulti() throws Exception {
        addOptionMethod(", -1", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "0", "foo*"})
    public void addOptionMethodIndexZeroEmptySelect() throws Exception {
        addOptionMethod(", 0", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "-1", "foo"})
    public void addOptionMethodIndexZeroEmptySelectMulti() throws Exception {
        addOptionMethod(", 0", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "0", "foo*"})
    public void addOptionMethodIndexOneEmptySelect() throws Exception {
        addOptionMethod(", 1", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "-1", "foo"})
    public void addOptionMethodIndexOneEmptySelectMulti() throws Exception {
        addOptionMethod(", 1", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "0", "foo*"})
    public void addOptionMethodIndexFourEmptySelect() throws Exception {
        addOptionMethod(", 4", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "-1", "foo"})
    public void addOptionMethodIndexFourEmptySelectMulti() throws Exception {
        addOptionMethod(", 4", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three", "foo"})
    public void addOptionMethodIndexMinusOne() throws Exception {
        addOptionMethod(", -1", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three*", "foo"})
    public void addOptionMethodIndexMinusOneMulti() throws Exception {
        addOptionMethod(", -1", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "2", "foo", "One", "Two*", "Three"})
    public void addOptionMethodIndexZero() throws Exception {
        addOptionMethod(", 0", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "2", "foo", "One", "Two*", "Three*"})
    public void addOptionMethodIndexZeroMulti() throws Exception {
        addOptionMethod(", 0", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "2", "One", "foo", "Two*", "Three"})
    public void addOptionMethodIndexOne() throws Exception {
        addOptionMethod(", 1", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "2", "One", "foo", "Two*", "Three*"})
    public void addOptionMethodIndexOneMulti() throws Exception {
        addOptionMethod(", 1", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "foo", "Three"})
    public void addOptionMethodhIndexTwo() throws Exception {
        addOptionMethod(", 2", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "foo", "Three*"})
    public void addOptionMethodhIndexTwoMulti() throws Exception {
        addOptionMethod(", 2", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three", "foo"})
    public void addOptionMethodIndexThree() throws Exception {
        addOptionMethod(", 3", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three*", "foo"})
    public void addOptionMethodIndexThreeMulti() throws Exception {
        addOptionMethod(", 3", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three", "foo"})
    public void addOptionMethodIndexFour() throws Exception {
        addOptionMethod(", 4", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three*", "foo"})
    public void addOptionMethodIndexFourMulti() throws Exception {
        addOptionMethod(", 4", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "0", "foo*"})
    public void addOptionMethodOptionNullEmptySelect() throws Exception {
        addOptionMethod(", null", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "-1", "foo"})
    public void addOptionMethodOptionNullEmptySelectMulti() throws Exception {
        addOptionMethod(", null", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "NotFoundError/DOMException"})
    public void addOptionMethodNewOptionEmptySelect() throws Exception {
        addOptionMethod(", new Option('foo', '123')", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "NotFoundError/DOMException"})
    public void addOptionMethodNewOptionEmptySelectMulti() throws Exception {
        addOptionMethod(", new Option('foo', '123')", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three", "foo"})
    public void addOptionMethodOptionNull() throws Exception {
        addOptionMethod(", null", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three*", "foo"})
    public void addOptionMethodOptionNullMulti() throws Exception {
        addOptionMethod(", null", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "NotFoundError/DOMException"})
    public void addOptionMethodNewOption() throws Exception {
        addOptionMethod(", new Option('foo', '123')", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "NotFoundError/DOMException"})
    public void addOptionMethodNewOptionMulti() throws Exception {
        addOptionMethod(", new Option('foo', '123')", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "2", "foo", "One", "Two*", "Three"})
    public void addOptionMethodOptionFirst() throws Exception {
        addOptionMethod(", oSelect.options[0]", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "2", "foo", "One", "Two*", "Three*"})
    public void addOptionMethodOptionFirstMulti() throws Exception {
        addOptionMethod(", oSelect.options[0]", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "2", "One", "foo", "Two*", "Three"})
    public void addOptionMethodOptionSecond() throws Exception {
        addOptionMethod(", oSelect.options[1]", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "2", "One", "foo", "Two*", "Three*"})
    public void addOptionMethodOptionSecondMulti() throws Exception {
        addOptionMethod(", oSelect.options[1]", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "foo", "Three"})
    public void addOptionMethodOptionThird() throws Exception {
        addOptionMethod(", oSelect.options[2]", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "foo", "Three*"})
    public void addOptionMethodOptionThirdMulti() throws Exception {
        addOptionMethod(", oSelect.options[2]", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three", "foo"})
    public void addOptionMethodOptionLast() throws Exception {
        addOptionMethod(", oSelect.options[3]", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "1", "One", "Two*", "Three*", "foo"})
    public void addOptionMethodOptionLastMulti() throws Exception {
        addOptionMethod(", oSelect.options[3]", false, true);
    }

    private void addOptionMethod(final String param, final boolean empty, final boolean multi) throws Exception {
        String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var oSelect = document.forms.testForm.select1;\n"
            + "        log(oSelect.length);\n"
            + "        var opt = new Option('foo', '123');\n"
            + "        oSelect.add(opt" + param + ");\n"

            + "        log(oSelect.length);\n"
            + "        log(oSelect.selectedIndex);\n"
            + "        for (var i = 0; i < oSelect.options.length; i++) {\n"
            + "          log(oSelect.options[i].text + (oSelect.options[i].selected ? '*' : ''));\n"
            + "        }\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='testForm'>\n"
            + "    <select name='select1' " + (multi ? "multiple" : "") + ">\n";
        if (!empty) {
            html = html
                    + "      <option name='option1' value='value1'>One</option>\n"
                    + "      <option name='option2' value='value2' selected>Two</option>\n"
                    + "      <option name='option3' value='value3'" + (multi ? "selected" : "") + ">Three</option>\n";
        }
        html = html
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for bug 308.
     * See http://sourceforge.net/p/htmlunit/bugs/308/.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1"})
    public void addWithIndexEmptySelect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var oSelect = document.forms.testForm.testSelect;\n"
            + "        log(oSelect.length);\n"
            + "        var opt = new Option('foo', '123');\n"
            + "        oSelect.add(opt, -1);\n"
            + "        log(oSelect.length);\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='testForm'>\n"
            + "    <select name='testSelect'></select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodIndexMinusOneEmptySelect() throws Exception {
        removeOptionMethod("-1", true, false);
        removeOptionOptgoupMethod("-1", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodIndexMinusOneEmptySelectMulti() throws Exception {
        removeOptionMethod("-1", true, true);
        removeOptionOptgoupMethod("-1", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodIndexZeroEmptySelect() throws Exception {
        removeOptionMethod("0", true, false);
        removeOptionOptgoupMethod("0", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodIndexZeroEmptySelectMulti() throws Exception {
        removeOptionMethod("0", true, true);
        removeOptionOptgoupMethod("0", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodIndexOneEmptySelect() throws Exception {
        removeOptionMethod("1", true, false);
        removeOptionOptgoupMethod("1", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodIndexOneEmptySelectMulti() throws Exception {
        removeOptionMethod("1", true, true);
        removeOptionOptgoupMethod("1", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodIndexFourEmptySelect() throws Exception {
        removeOptionMethod("4", true, false);
        removeOptionOptgoupMethod("4", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodIndexFourEmptySelectMulti() throws Exception {
        removeOptionMethod("4", true, true);
        removeOptionOptgoupMethod("4", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "3", "1", "One", "Two*", "Three"})
    public void removeOptionMethodIndexMinusOne() throws Exception {
        removeOptionMethod("-1", false, false);
        removeOptionOptgoupMethod("-1", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "3", "1", "One", "Two*", "Three*"})
    public void removeOptionMethodIndexMinusOneMulti() throws Exception {
        removeOptionMethod("-1", false, true);
        removeOptionOptgoupMethod("-1", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three"})
    public void removeOptionMethodIndexZero() throws Exception {
        removeOptionMethod("0", false, false);
        removeOptionOptgoupMethod("0", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three*"})
    public void removeOptionMethodIndexZeroMulti() throws Exception {
        removeOptionMethod("0", false, true);
        removeOptionOptgoupMethod("0", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "One*", "Three"})
    public void removeOptionMethodIndexOne() throws Exception {
        removeOptionMethod("1", false, false);
        removeOptionOptgoupMethod("1", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "1", "One", "Three*"})
    public void removeOptionMethodIndexOneMulti() throws Exception {
        removeOptionMethod("1", false, true);
        removeOptionOptgoupMethod("1", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "1", "One", "Two*"})
    public void removeOptionMethodhIndexTwo() throws Exception {
        removeOptionMethod("2", false, false);
        removeOptionOptgoupMethod("2", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "1", "One", "Two*"})
    public void removeOptionMethodhIndexTwoMulti() throws Exception {
        removeOptionMethod("2", false, true);
        removeOptionOptgoupMethod("2", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "3", "1", "One", "Two*", "Three"})
    public void removeOptionMethodIndexThree() throws Exception {
        removeOptionMethod("3", false, false);
        removeOptionOptgoupMethod("3", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "3", "1", "One", "Two*", "Three*"})
    public void removeOptionMethodIndexThreeMulti() throws Exception {
        removeOptionMethod("3", false, true);
        removeOptionOptgoupMethod("3", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "3", "1", "One", "Two*", "Three"})
    public void removeOptionMethodIndexFour() throws Exception {
        removeOptionMethod("4", false, false);
        removeOptionOptgoupMethod("4", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "3", "1", "One", "Two*", "Three*"})
    public void removeOptionMethodIndexFourMulti() throws Exception {
        removeOptionMethod("4", false, true);
        removeOptionOptgoupMethod("4", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodOptionNullEmptySelect() throws Exception {
        removeOptionMethod("null", true, false);
        removeOptionOptgoupMethod("null", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodOptionNullEmptySelectMulti() throws Exception {
        removeOptionMethod("null", true, true);
        removeOptionOptgoupMethod("null", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodNewOptionEmptySelect() throws Exception {
        removeOptionMethod("new Option('foo', '123')", true, false);
        removeOptionOptgoupMethod("new Option('foo', '123')", true, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "-1"})
    public void removeOptionMethodNewOptionEmptySelectMulti() throws Exception {
        removeOptionMethod("new Option('foo', '123')", true, true);
        removeOptionOptgoupMethod("new Option('foo', '123')", true, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three"})
    public void removeOptionMethodOptionNull() throws Exception {
        removeOptionMethod("null", false, false);
        removeOptionOptgoupMethod("null", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three*"})
    public void removeOptionMethodOptionNullMulti() throws Exception {
        removeOptionMethod("null", false, true);
        removeOptionOptgoupMethod("null", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three"})
    public void removeOptionMethodNewOption() throws Exception {
        removeOptionMethod("new Option('foo', '123')", false, false);
        removeOptionOptgoupMethod("new Option('foo', '123')", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three*"})
    public void removeOptionMethodNewOptionMulti() throws Exception {
        removeOptionMethod("new Option('foo', '123')", false, true);
        removeOptionOptgoupMethod("new Option('foo', '123')", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three"})
    public void removeOptionMethodOptionFirst() throws Exception {
        removeOptionMethod("oSelect.options[0]", false, false);
        removeOptionOptgoupMethod("oSelect.options[0]", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three*"})
    public void removeOptionMethodOptionFirstMulti() throws Exception {
        removeOptionMethod("oSelect.options[0]", false, true);
        removeOptionOptgoupMethod("oSelect.options[0]", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three"})
    public void removeOptionMethodOptionSecond() throws Exception {
        removeOptionMethod("oSelect.options[1]", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three*"})
    public void removeOptionMethodOptionSecondMulti() throws Exception {
        removeOptionMethod("oSelect.options[1]", false, true);
        removeOptionOptgoupMethod("oSelect.options[1]", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three"})
    public void removeOptionMethodOptionThird() throws Exception {
        removeOptionMethod("oSelect.options[2]", false, false);
        removeOptionOptgoupMethod("oSelect.options[2]", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three*"})
    public void removeOptionMethodOptionThirdMulti() throws Exception {
        removeOptionMethod("oSelect.options[2]", false, true);
        removeOptionOptgoupMethod("oSelect.options[2]", false, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three"})
    public void removeOptionMethodOptionLast() throws Exception {
        removeOptionMethod("oSelect.options[3]", false, false);
        removeOptionOptgoupMethod("oSelect.options[3]", false, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "2", "0", "Two*", "Three*"})
    public void removeOptionMethodOptionLastMulti() throws Exception {
        removeOptionMethod("oSelect.options[3]", false, true);
        removeOptionOptgoupMethod("oSelect.options[3]", false, true);
    }

    private void removeOptionMethod(final String param, final boolean empty, final boolean multi) throws Exception {
        String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var oSelect = document.forms.testForm.select1;\n"
            + "        log(oSelect.length);\n"
            + "        oSelect.remove(" + param + ");\n"

            + "        log(oSelect.length);\n"
            + "        log(oSelect.selectedIndex);\n"
            + "        for (var i = 0; i < oSelect.options.length; i++) {\n"
            + "          log(oSelect.options[i].text + (oSelect.options[i].selected ? '*' : ''));\n"
            + "        }\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='testForm'>\n"
            + "    <select name='select1' " + (multi ? "multiple" : "") + ">\n";
        if (!empty) {
            html = html
                    + "      <option name='option1' value='value1'>One</option>\n"
                    + "      <option name='option2' value='value2' selected>Two</option>\n"
                    + "      <option name='option3' value='value3'" + (multi ? "selected" : "") + ">Three</option>\n";
        }
        html = html
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void removeOptionOptgoupMethod(final String param, final boolean empty, final boolean multi) throws Exception {
        String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      try {\n"
            + "        var oSelect = document.forms.testForm.select1;\n"
            + "        log(oSelect.length);\n"
            + "        oSelect.remove(" + param + ");\n"

            + "        log(oSelect.length);\n"
            + "        log(oSelect.selectedIndex);\n"
            + "        for (var i = 0; i < oSelect.options.length; i++) {\n"
            + "          log(oSelect.options[i].text + (oSelect.options[i].selected ? '*' : ''));\n"
            + "        }\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='testForm'>\n"
            + "    <select name='select1' " + (multi ? "multiple" : "") + ">\n";
        if (!empty) {
            html = html
                    + "      <optgroup>\n"
                    + "        <option name='option1' value='value1'>One</option>\n"
                    + "        <option name='option2' value='value2' selected>Two</option>\n"
                    + "      </optgroup>\n"
                    + "      <optgroup>\n"
                    + "        <option name='option3' value='value3'" + (multi ? "selected" : "") + ">Three</option>\n"
                    + "      </optgroup>\n";
        }
        html = html
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "Three", "value3"})
    public void removeOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var options = document.form1.select1.options;\n"
            + "  options[1]=null;\n"
            + "  log(options.length);\n"
            + "  log(options[1].text);\n"
            + "  log(options[1].value);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select name='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "    <option name='option2' value='value2' selected>Two</option>\n"
            + "    <option name='option3' value='value3'>Three</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "Three", "value3"})
    public void removeOptionWithRemoveMethod() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var select = document.form1.select1;\n"
            + "  select.remove(1);\n"
            + "  log(select.length);\n"
            + "  log(select[1].text);\n"
            + "  log(select[1].value);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select name='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "    <option name='option2' value='value2' selected>Two</option>\n"
            + "    <option name='option3' value='value3'>Three</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"9", "Three", "value3", "8", "8", "7", "6",
             "5", "4", "3", "2", "[object HTMLSelectElement]"})
    public void removeIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var select = document.form1.select1;\n"
            + "  select.remove(0);\n"
            + "  log(select.length);\n"
            + "  log(select[1].text);\n"
            + "  log(select[1].value);\n"

            + "  select.remove(4);\n"
            + "  log(select.length);\n"

            + "  select.remove(-1);\n"
            + "  log(select.length);\n"

            + "  select.remove(true);\n"
            + "  log(select.length);\n"

            + "  select.remove(null);\n"
            + "  log(select.length);\n"

            + "  select.remove(undefined);\n"
            + "  log(select.length);\n"

            + "  select.remove('one');\n"
            + "  log(select.length);\n"

            + "  select.remove({});\n"
            + "  log(select.length);\n"

            + "  select.remove('1');\n"
            + "  log(select.length);\n"

            + "  log(select);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select name='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "    <option name='option2' value='value2' selected>Two</option>\n"
            + "    <option name='option3' value='value3'>Three</option>\n"
            + "    <option name='option4' value='value4'>Three</option>\n"
            + "    <option name='option5' value='value5'>Three</option>\n"
            + "    <option name='option6' value='value6'>Three</option>\n"
            + "    <option name='option7' value='value7'>Three</option>\n"
            + "    <option name='option8' value='value8'>Three</option>\n"
            + "    <option name='option9' value='value9'>Three</option>\n"
            + "    <option name='option10' value='value10'>Three</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLSelectElement]", "null"})
    public void removeSelect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var select = document.getElementById('select1');\n"
            + "  select.remove();\n"
            + "  log(select);\n"

            + "  select = document.getElementById('select1');\n"
            + "  log(select);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select id='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "    <option name='option2' value='value2' selected>Two</option>\n"
            + "    <option name='option3' value='value3'>Three</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Method remove on the options collection exists only for IE.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "Three", "value3"})
    public void optionsRemoveMethod() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var options = document.form1.select1.options;\n"
            + "  try {\n"
            + "    options.remove(1);\n"
            + "    log(options.length);\n"
            + "    log(options[1].text);\n"
            + "    log(options[1].value);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select name='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "    <option name='option2' value='value2' selected>Two</option>\n"
            + "    <option name='option3' value='value3'>Three</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void clearOptions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var options = document.form1.select1.options;\n"
            + "  options.length = 0;\n"
            + "  log(options.length);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select name='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "    <option name='option2' value='value2' selected>Two</option>\n"
            + "    <option name='option3' value='value3'>Three</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that option array is filled with empty options when length is increased.
     * Test case for bug 1370484
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "", "", "foo", "fooValue"})
    public void increaseOptionsSettingLength() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var options = document.form1.select1.options;\n"
            + "  log(options.length);\n"
            + "  options.length = 2;\n"
            + "  log(options.length);\n"
            + "  log(options[1].text);\n"
            + "  log(options[1].value);\n"
            + "  options.length = 50;\n"
            + "  options[49].text = 'foo';\n"
            + "  options[49].value = 'fooValue';\n"
            + "  log(options[49].text);\n"
            + "  log(options[49].value);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select name='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"One", "value1"})
    public void optionArrayHasItemMethod() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var options = document.form1.select1.options;\n"
            + "  log(options.item(0).text);\n"
            + "  log(options.item(0).value);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select name='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "    <option name='option2' value='value2' selected>Two</option>\n"
            + "    <option name='option3' value='value3'>Three</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Two", "", "Two", "", ""})
    public void getValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  for (var i = 1; i < 6; i++)\n"
            + "  log(document.form1['select' + i].value);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <select name='select1'>\n"
            + "    <option name='option1'>One</option>\n"
            + "    <option name='option2' selected is='test'>Two</option>\n"
            + "    <option name='option3'>Three</option>\n"
            + "  </select>\n"
            + "  <select name='select2'>\n"
            + "  </select>\n"
            + "  <select name='select3' multiple>\n"
            + "    <option name='option1'>One</option>\n"
            + "    <option name='option2' selected>Two</option>\n"
            + "    <option name='option3' selected>Three</option>\n"
            + "  </select>\n"
            + "  <select name='select4' multiple>\n"
            + "    <option name='option1'>One</option>\n"
            + "    <option name='option2'>Two</option>\n"
            + "    <option name='option3'>Three</option>\n"
            + "  </select>\n"
            + "  <select name='select5' multiple>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1"})
    public void setValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.form1.select1.selectedIndex);\n"
            + "  document.form1.select1.value = 'option2';\n"
            + "  log(document.form1.select1.selectedIndex);\n"
            + "}</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1' action='http://test'>\n"
            + "  <select name='select1'>\n"
            + "    <option value='option1' name='option1'>One</option>\n"
            + "    <option value='option2' name='option2'>Two</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that options delegates to select (bug 1111597).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void optionsDelegateToSelect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  try {\n"
            + "    var s = document.getElementById('select1');\n"
            + "    doAlerts(s);\n"
            + "\n"
            + "    s.selectedIndex = 0;\n"
            + "    doAlerts(s);\n"
            + "\n"
            + "    s.options.selectedIndex = 1;\n"
            + "    doAlerts(s);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "function doAlerts(s) {\n"
            + "  log(s.childNodes.length + '-' + s.options.childNodes.length);\n"
            + "  log(s.selectedIndex + '-' + s.options.selectedIndex);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "<form name='test'>\n"
            + "  <select id='select1'><option>a</option><option selected='selected'>b</option></select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that options delegates to select (bug 1111597).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "b", "3", "c"})
    public void optionsArrayAdd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var s = document.getElementById('select1');\n"
            + "  var lengthBefore = s.options.length;\n"
            + "  log(lengthBefore);\n"
            + "  log(s.options.item(lengthBefore - 1).text);\n"
            + "  var opt = document.createElement(\"OPTION\");\n"
            + "  opt.value = 'c';\n"
            + "  opt.text = 'c';\n"
            + "  s.options.add(opt);\n"
            + "  var lengthAfterAdd = s.options.length;\n"
            + "  log(lengthAfterAdd);\n"
            + "  log(s.options.item(lengthAfterAdd - 1).text);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "<form name='test'>\n"
            + "<select id='select1'>\n"
            + "<option>a</option>\n"
            + "<option selected='selected'>b</option>\n"
            + "</select></form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1")
    public void selectedIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('mySelect');\n"
            + "    s.options.length = 0;\n"
            + "    s.selectedIndex = 0;\n"
            + "    log(s.selectedIndex);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'><option>hello</option></select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "true", "false", "false", "0"})
    public void defaultSelectedValue_SizeNegativeOne() throws Exception {
        defaultSelectedValue("-1", false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "false", "false", "false", "-1"})
    public void defaultSelectedValue_SizeNegativeOne_Multi() throws Exception {
        defaultSelectedValue("-1", true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "true", "false", "false", "0"})
    public void defaultSelectedValue_SizeZero() throws Exception {
        defaultSelectedValue("0", false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "false", "false", "false", "-1"})
    public void defaultSelectedValue_SizeZero_Multi() throws Exception {
        defaultSelectedValue("0", true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "true", "false", "false", "0"})
    public void defaultSelectedValue_SizeOne() throws Exception {
        defaultSelectedValue("1", false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "false", "false", "false", "-1"})
    public void defaultSelectedValue_SizeOne_Multi() throws Exception {
        defaultSelectedValue("1", true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "false", "false", "false", "-1"})
    public void defaultSelectedValue_SizeTwo() throws Exception {
        defaultSelectedValue("2", false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "false", "false", "false", "-1"})
    public void defaultSelectedValue_SizeTwo_Multi() throws Exception {
        defaultSelectedValue("2", true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "true", "false", "false", "0"})
    public void defaultSelectedValue_SizeInvalid() throws Exception {
        defaultSelectedValue("x", false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "false", "false", "false", "-1"})
    public void defaultSelectedValue_SizeInvalid_Mulzi() throws Exception {
        defaultSelectedValue("x", true);
    }

    /**
     * Tests default selection status for options in a select of the specified size, optionally
     * allowing multiple selections.
     * @param size the select input's size attribute
     * @param multiple whether or not the select input should allow multiple selections
     * @param expected the expected alerts
     * @throws Exception if the test fails
     */
    private void defaultSelectedValue(final String size, final boolean multiple)
        throws Exception {

        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body onload='test()'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "   function test() {\n"
            + "     log(document.getElementById('s').size);\n"
            + "     log(document.getElementById('a').selected);\n"
            + "     log(document.getElementById('b').selected);\n"
            + "     log(document.getElementById('c').selected);\n"
            + "     log(document.getElementById('s').selectedIndex);\n"
            + "   }\n"
            + "</script>\n"
            + "<form id='f'>\n"
            + "  <select id='s' size='" + size + "'" + (multiple ? " multiple" : "") + ">\n"
            + "    <option id='a' value='a'>a</option>\n"
            + "    <option id='b' value='b'>b</option>\n"
            + "    <option id='c' value='c'>c</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"5", "null"})
    public void size() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.size + 5);\n" //to test if int or string
            + "    log(select.getAttribute('size'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "one"})
    public void sizeNotNumeric() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.size);\n"
            + "    log(select.getAttribute('size'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect' size='one'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }


    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "-2"})
    public void sizeNegative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.size);\n"
            + "    log(select.getAttribute('size'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect' size='-2'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "false", "false"})
    public void multiple() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.f['s1'].multiple);\n"
            + "    log(document.f['s2'].multiple);\n"
            + "    document.f['s1'].multiple = false;\n"
            + "    log(document.f['s1'].multiple);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form name='f'>\n"
            + "    <select name='s1' multiple>\n"
            + "      <option name='option1'>One</option>\n"
            + "      <option name='option2'>Two</option>\n"
            + "      <option name='option3'>Three</option>\n"
            + "    </select>\n"
            + "    <select name='s2'>\n"
            + "      <option name='option4'>Four</option>\n"
            + "      <option name='option5'>Five</option>\n"
            + "      <option name='option6'>Six</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void deselectMultiple() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <form name='f'>\n"
            + "    <select name='s1' multiple>\n"
            + "      <option name='option1'>One</option>\n"
            + "      <option id='it' name='option2' selected='true'>Two</option>\n"
            + "      <option name='option3'>Three</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver webdriver = loadPage2(html);
        final WebElement firstOption = webdriver.findElement(By.id("it"));
        assertTrue(firstOption.isSelected());
        firstOption.click();
        assertFalse(firstOption.isSelected());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1"})
    public void selectedIndex_onfocus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('mySelect');\n"
            + "    log(s.selectedIndex);\n"
            + "    s.selectedIndex = 1;\n"
            + "    log(s.selectedIndex);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect' onfocus='log(\"select-focus\")'>\n"
            + "    <option value='o1'>hello</option>\n"
            + "    <option value='o2'>there</option>\n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"o1", "o2"})
    public void value_onfocus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('mySelect');\n"
            + "    log(s.value);\n"
            + "    s.value = 'o2';\n"
            + "    log(s.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect' onfocus='log(\"select-focus\")'>\n"
            + "    <option value='o1'>hello</option>\n"
            + "    <option value='o2'>there</option>\n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "0", "-1"})
    public void selectedIndex_appendChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('mySelect');\n"
            + "    var o = document.createElement('option');\n"
            + "    log(s.selectedIndex);\n"
            + "    s.appendChild(o);\n"
            + "    log(s.selectedIndex);\n"
            + "    s.removeChild(o);\n"
            + "    log(s.selectedIndex);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'></select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "0", "-1"})
    public void selectedIndex_insertBefore() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('mySelect');\n"
            + "    var o = document.createElement('option');\n"
            + "    log(s.selectedIndex);\n"
            + "    s.insertBefore(o, null);\n"
            + "    log(s.selectedIndex);\n"
            + "    s.removeChild(o);\n"
            + "    log(s.selectedIndex);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'></select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "0"})
    public void selectedIndex_insertBeforeExisting() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('mySelect');\n"
            + "    var o1 = document.getElementById('option1');\n"
            + "    var o = document.createElement('option');\n"
            + "    log(s.selectedIndex);\n"

            + "    s.insertBefore(o, o1);\n"
            + "    log(s.selectedIndex);\n"

            + "    s.removeChild(o1);\n"
            + "    log(s.selectedIndex);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option id='option1'>option1</option>"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "0", "-1"})
    public void selectedIndex_add() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('mySelect');\n"
            + "    var o = document.createElement('option');\n"
            + "    log(s.selectedIndex);\n"
            + "    if (document.all)\n"
            + "      s.add(o);\n"
            + "    else\n"
            + "      s.add(o, null);\n"
            + "    log(s.selectedIndex);\n"
            + "    s.removeChild(o);\n"
            + "    log(s.selectedIndex);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'></select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "null", "null"})
    public void item() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <select id='mySelect'>\n"
            + "    <option>first</option>\n"
            + "    <option>second</option>\n"
            + "  </select>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    var s = document.getElementById('mySelect');\n"
            + "    log(s.item(0).text);\n"
            + "    log(s.item(300));\n"
            + "    try { log(s.item(-5)); } catch(e) { logEx(e); }\n"
            + "  </script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"two", ""})
    public void value() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.value);\n"
            + "    select.value = 'three';\n"
            + "    log(select.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option value='one'>One</option>\n"
            + "    <option selected value='two'>Two</option>\n"
            + "  </select>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"two", "one"})
    public void valueByValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.value);\n"
            + "    select.value = 'one';\n"
            + "    log(select.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option value='one'>1</option>\n"
            + "    <option selected value='two'>2</option>\n"
            + "  </select>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"two", ""})
    public void valueByValueCase() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.value);\n"
            + "    select.value = 'One';\n"
            + "    log(select.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option value='one'>1</option>\n"
            + "    <option selected value='two'>2</option>\n"
            + "  </select>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"two", "One"})
    public void valueByText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.value);\n"
            + "    select.value = 'One';\n"
            + "    log(select.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option>One</option>\n"
            + "    <option selected value='two'>Two</option>\n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"two", "One"})
    public void valueByTextTrim() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.value);\n"
            + "    select.value = 'One';\n"
            + "    log(select.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option> One </option>\n"
            + "    <option selected value='two'>Two</option>\n"
            + "  </select>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"two", ""})
    public void valueNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.value);\n"
            + "    select.value = null;\n"
            + "    log(select.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option>One</option>\n"
            + "    <option selected value='two'>Two</option>\n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"two", "", ""})
    public void valueOther() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.value);\n"
            + "    select.value = 1234;\n"
            + "    log(select.value);\n"
            + "    select.value = select;\n"
            + "    log(select.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option>One</option>\n"
            + "    <option selected value='two'>Two</option>\n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"One", "Two", "One"})
    public void valueAfterReset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var form = document.getElementById('myForm');\n"
            + "    var select = document.getElementById('mySelect');\n"
            + "    log(select.value);\n"
            + "    select.options[1].selected = true;\n"
            + "    log(select.value);\n"
            + "    form.reset();\n"
            + "    log(select.value);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<form id='myForm' name='myForm'>\n"
            + "  <select id='mySelect'>\n"
            + "    <option value='One'>One</option>\n"
            + "    <option value='Two'>Two</option>\n"
            + "  </select>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("mouse over")
    @BuggyWebDriver(FF = "mouse overmouse overmouse over",
            FF_ESR = "mouse overmouse overmouse over")
    public void mouseOver() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + "    function doTest() {\n"
            + "      document.title += 'mouse over';\n"
            + "    }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "<body>\n"
            + "  <form id='form1'>\n"
            + "    <select name='select1' id='select1' size='4' onmouseover='doTest()'>\n"
            + "      <option value='option1' id='option1' >Option1</option>\n"
            + "      <option value='option2' id='option2'>Option2</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final Actions actions = new Actions(driver);
        actions.moveToElement(driver.findElement(By.id("select1")));
        actions.perform();

        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * The default is the first option that is not disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1-b")
    public void defaultSelectionDisabledOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no default if all options are disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1-")
    public void defaultSelectionAllOptionsDisabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The options of a disabled optgroup are disabled also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1-b")
    public void defaultSelectionDisabledOptgroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <optgroup disabled>\n"
            + "    <option value='a'>a</option>\n"
            + "  </optgroup>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A disabled select has no influence on the default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0-b")
    public void defaultSelectionDisabledSelect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select disabled>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A disabled fieldset has no influence on the default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1-b")
    public void defaultSelectionDisabledFieldset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<fieldset disabled>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "</fieldset>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A disabled option can be selected by the attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1-a")
    public void defaultSelectionDisabledSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='a' selected disabled>a</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The reset of the form selects the first option that is not disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2-c", "1-b"})
    public void defaultSelectionFormReset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<form>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "</form>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.selectedIndex = 2;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  document.forms[0].reset();\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Removing the selected option selects the first one that is not disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-b", "1-c", "-1-"})
    public void defaultSelectionRemoveSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.remove(1);\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.remove(1);\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Appending an option selects it if all the others are disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "1-n"})
    public void defaultSelectionAppend() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  var option = document.createElement('option');\n"
            + "  option.value = 'n';\n"
            + "  select.appendChild(option);\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Appending a disabled option does not select it.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1-")
    public void defaultSelectionAppendDisabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  var option = document.createElement('option');\n"
            + "  option.disabled = true;\n"
            + "  select.appendChild(option);\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Unselecting the option selects the first one that is not disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2-c", "1-b"})
    public void defaultSelectionUnselect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c' selected>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.options[2].selected = false;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Enabling an option selects it if there is no selected one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"-1-", "1-a"},
            FF = {"-1-", "-1-"},
            FF_ESR = {"-1-", "-1-"})
    public void defaultSelectionEnableOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.options[1].disabled = false;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Enabling an option does not change an existing selection.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-b", "1-b"})
    public void defaultSelectionEnableOptionOtherSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.options[0].disabled = false;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Enabling an optgroup selects the first option if there is no selected one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"-1-", "0-b"},
            FF = {"-1-", "-1-"},
            FF_ESR = {"-1-", "-1-"})
    public void defaultSelectionEnableOptgroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <optgroup disabled>\n"
            + "  <option value='b'>b</option>\n"
            + "  </optgroup>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.firstElementChild.removeAttribute('disabled');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no default if multiple options can be selected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "-1-"})
    public void defaultSelectionEnableOptionMultiple() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select multiple>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.options[0].disabled = false;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no default if more than one option is visible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "-1-"})
    public void defaultSelectionEnableOptionSize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select size='3'>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.options[0].disabled = false;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The default is selected after setting innerHTML.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "1-b"})
    public void defaultSelectionInnerHtml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.innerHTML = '<option value=\"a\" disabled>a</option><option value=\"b\">b</option>';\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The new default is selected after replacing the options.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-s", "0-n"})
    public void defaultSelectionInnerHtmlReplaced() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='s' selected>s</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.innerHTML = '<option>n</option><option>m</option>';\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The selected option is not changed by the following options.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1-m")
    public void defaultSelectionInnerHtmlSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.innerHTML = '<option>n</option><option selected>m</option><option>o</option>';\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no default if more than one option is visible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1-")
    public void defaultSelectionInnerHtmlSize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select size='3'>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.innerHTML = '<option>n</option>';\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Setting innerHTML of the optgroup.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "0-n"})
    public void defaultSelectionInnerHtmlOptgroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <optgroup></optgroup>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.firstElementChild.innerHTML = '<option>n</option>';\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The default is selected if html is inserted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "1-n"})
    public void defaultSelectionInsertAdjacentHtml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.insertAdjacentHTML('beforeend', '<option>n</option>');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The new selected option replaces the selected one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0-n 1")
    public void defaultSelectionInsertAdjacentHtmlSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='s' selected>s</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.insertAdjacentHTML('afterbegin', '<option selected>n</option>');\n"
            + "  log(select.selectedIndex + '-' + select.value + ' ' + select.selectedOptions.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The default is selected if the selected option is replaced.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0-s", "0-n"})
    public void defaultSelectionOuterHtml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='s' selected>s</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.options[0].outerHTML = '<option>n</option><option>m</option>';\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The default is selected for all the functions inserting an option.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-n", "1-n", "0-n", "1-n", "0-n", "0-n", "1-n"})
    public void defaultSelectionInsertMethods() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  [() => select.append(option('n')),\n"
            + "    () => select.appendChild(option('n')),\n"
            + "    () => select.prepend(option('n')),\n"
            + "    () => select.insertAdjacentElement('beforeend', option('n')),\n"
            + "    () => select.firstChild.before(option('n')),\n"
            + "    () => select.replaceChildren(option('n'), option('m')),\n"
            + "    () => select.firstChild.after(option('n'))].forEach(insert => {\n"
            + "      select.innerHTML = '<option disabled>a</option>';\n"
            + "      insert();\n"
            + "      log(select.selectedIndex + '-' + select.value);\n"
            + "    });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Replacing the selected option.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-s", "0-b"})
    public void defaultSelectionReplaceSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='s' selected>s</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.replaceChild(option('n'), select.options[1]);\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The inserted selected option is the only selected one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0-n 1")
    public void defaultSelectionInsertSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='s' selected>s</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  select.insertBefore(option('n', 'selected'), select.options[0]);\n"
            + "  log(select.selectedIndex + '-' + select.value + ' ' + select.selectedOptions.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The last selected option of a fragment is the selected one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2-o 1")
    public void defaultSelectionInsertFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='s' selected>s</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  var fragment = document.createDocumentFragment();\n"
            + "  fragment.append(option('n'), option('m', 'selected'), option('o', 'selected'));\n"
            + "  select.insertBefore(fragment, select.firstChild);\n"
            + "  log(select.selectedIndex + '-' + select.value + ' ' + select.selectedOptions.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The last selected option of the optgroup is the selected one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2-o 1")
    public void defaultSelectionInsertOptgroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='s' selected>s</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  var group = document.createElement('optgroup');\n"
            + "  group.append(option('n'), option('m', 'selected'), option('o', 'selected'));\n"
            + "  select.prepend(group);\n"
            + "  log(select.selectedIndex + '-' + select.value + ' ' + select.selectedOptions.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The option is added to an optgroup.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "0-n"})
    public void defaultSelectionOptgroupAppend() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <optgroup></optgroup>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.firstElementChild.appendChild(option('n'));\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The selected option is removed from an optgroup.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-s", "0-b"})
    public void defaultSelectionOptgroupRemoveOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <optgroup>\n"
            + "  <option value='s' selected>s</option>\n"
            + "  </optgroup>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.options[1].remove();\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The optgroup with the selected option is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-s", "0-b"})
    public void defaultSelectionRemoveOptgroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <optgroup>\n"
            + "  <option value='s' selected>s</option>\n"
            + "  </optgroup>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.querySelector('optgroup').remove();\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The selected option stays selected if it is moved.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2-c", "0-c 1"})
    public void defaultSelectionMoveSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='m'>m</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.selectedIndex = 2;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.insertBefore(select.options[2], select.options[0]);\n"
            + "  log(select.selectedIndex + '-' + select.value + ' ' + select.selectedOptions.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only inserting or removing an option changes the selection.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "-1-", "-1-", "-1-"})
    public void defaultSelectionNothingSelectedInsertText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.selectedIndex = -1;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.append('text');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.appendChild(document.createElement('optgroup'));\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.lastChild.remove();\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Inserting an option selects the default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "0-b"})
    public void defaultSelectionNothingSelectedInsertOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  select.selectedIndex = -1;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.appendChild(option('n'));\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Removing an option selects the default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "0-b"})
    public void defaultSelectionNothingSelectedRemoveOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.selectedIndex = -1;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.options[1].remove();\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Moving the select does not change the selection.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "-1-"})
    public void defaultSelectionNothingSelectedMoveSelect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.selectedIndex = -1;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  document.body.appendChild(select);\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The default is selected if only one option can be selected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1-", "1-b", "-1-", "1-b"})
    public void defaultSelectionMultipleFalse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select multiple>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.multiple = false;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.multiple = true;\n"
            + "  select.selectedIndex = -1;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.removeAttribute('multiple');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only the first selected option stays selected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-s 2", "1-s 1"})
    public void defaultSelectionMultipleFalseSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select multiple>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='s' selected>s</option>\n"
            + "  <option value='c' selected>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value + ' ' + select.selectedOptions.length);\n"
            + "  select.multiple = false;\n"
            + "  log(select.selectedIndex + '-' + select.value + ' ' + select.selectedOptions.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no default if more than one option is visible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1-")
    public void defaultSelectionMultipleFalseSize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select multiple size='3'>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.multiple = false;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only Chrome and Edge select the default if the size is changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"-1-", "1-b"},
            FF = {"-1-", "-1-"},
            FF_ESR = {"-1-", "-1-"})
    public void defaultSelectionSizeOne() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select size='3'>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.size = 1;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only Chrome and Edge select the default if the size is changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"-1-", "1-b"},
            FF = {"-1-", "-1-"},
            FF_ESR = {"-1-", "-1-"})
    public void defaultSelectionSizeAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select size='3'>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.setAttribute('size', '0');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only Chrome and Edge select the default if the size is changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"-1-", "1-b"},
            FF = {"-1-", "-1-"},
            FF_ESR = {"-1-", "-1-"})
    public void defaultSelectionSizeRemoved() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select size='3'>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  select.removeAttribute('size');\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no default if more than one option is visible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1-")
    public void defaultSelectionSizeTwo() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select size='3'>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.size = 2;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Changing the size does not change the selected option.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2-c")
    public void defaultSelectionSizeSelected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select size='3'>\n"
            + "  <option value='a' disabled>a</option>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c' selected>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.size = 1;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The clone has the default selection.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1-c", "0-b", "2-o 1"})
    public void defaultSelectionClone() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='c'>c</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  select.selectedIndex = 1;\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "  var clone = select.cloneNode(true);\n"
            + "  log(clone.selectedIndex + '-' + clone.value);\n"
            + "  select.append(option('o', 'selected'));\n"
            + "  select.selectedIndex = 0;\n"
            + "  clone = select.cloneNode(true);\n"
            + "  log(clone.selectedIndex + '-' + clone.value + ' ' + clone.selectedOptions.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The clone of an option has the state of the attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true false", "false true"})
    public void cloneSelectedOption() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "  <option value='s' selected>s</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  select.selectedIndex = 0;\n"
            + "  [0, 1].forEach(i => {\n"
            + "    var option = select.options[i];\n"
            + "    log(option.selected + ' ' + option.cloneNode(true).selected);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Chrome ignores a disabled option.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "-1-",
            FF = "0-b",
            FF_ESR = "0-b")
    @HtmlUnitNYI(CHROME = "0-b",
            EDGE = "0-b")
    public void defaultSelectionNothingSelectedInsertDisabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select>\n"
            + "  <option value='b'>b</option>\n"
            + "</select>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var select = document.querySelector('select');\n"
            + "  function option(value, attribute) {\n"
            + "    var elem = document.createElement('option');\n"
            + "    elem.value = value;\n"
            + "    if (attribute) {\n"
            + "      elem.setAttribute(attribute, '');\n"
            + "    }\n"
            + "    return elem;\n"
            + "  }\n"
            + "  select.selectedIndex = -1;\n"
            + "  select.appendChild(option('n', 'disabled'));\n"
            + "  log(select.selectedIndex + '-' + select.value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("mouse over")
    @BuggyWebDriver(FF = "mouse overmouse overmouse over",
            FF_ESR = "mouse overmouse overmouse over")
    public void mouseOverDisabledSelect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + "    function doTest() {\n"
            + "      document.title += 'mouse over';\n"
            + "    }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "<body>\n"
            + "  <form id='form1'>\n"
            + "    <select name='select1' id='select1' size='4' onmouseover='doTest()' disabled='disabled'>\n"
            + "      <option value='option1' id='option1'>Option1</option>\n"
            + "      <option value='option2' id='option2'>Option2</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final Actions actions = new Actions(driver);
        actions.moveToElement(driver.findElement(By.id("select1")));
        actions.perform();

        assertTitle(driver, getExpectedAlerts()[0]);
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
            + "  <select id='e1'>e 1</select><br>\n"
            + "  <label>something <label> click here <select id='e2'>e 2</select></label></label><br>\n"
            + "  <label for='e3'> and here</label>\n"
            + "  <select id='e3'>e 3</select><br>\n"
            + "  <label id='l4' for='e4'> what about</label>\n"
            + "  <label> this<select id='e4'>e 4</select></label><br>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "false", "true", "false", "false"})
    public void in() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function doTest() {\n"
            + "    var options = document.form1.select1.options;\n"
            + "    log(options.length);\n"
            + "    log(-1 in options);\n"
            + "    log(0 in options);\n"
            + "    log(1 in options);\n"
            + "    log(42 in options);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n2"
            + "<body onload='doTest()'>\n"
            + "  <form name='form1'>\n"
            + "    <select name='select1'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "[object HTMLOptionElement]", "2"})
    public void addOptionByAssigningViaIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var select = document.getElementById('select1');\n"
            + "      log(select[1]);\n"
            + "      select[1] = new Option('text','value');\n"
            + "      log(select[1]);\n"
            + "      log(select.options.length);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <select id='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "[object HTMLOptionElement]", "8"})
    public void addOptionByAssigningViaIndex2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var select = document.getElementById('select1');\n"
            + "      log(select[7]);\n"
            + "      select[7] = new Option('text','value');\n"
            + "      log(select[7]);\n"
            + "      log(select.options.length);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <select id='select1'>\n"
            + "    <option name='option1' value='value1'>One</option>\n"
            + "  </select>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLFormElement]")
    public void form() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <form>\n"
            + "    <select id='a'>\n"
            + "      <option name='option1' value='value1'>One</option>\n"
            + "    </select>\n"
            + "  </form>"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    log(document.getElementById('a').form);\n"
            + "  </script>"
            + "</body>"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void deselectFromMultiple() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select id='s' multiple>\n"
            + "  <option selected value='one'>One</option>\n"
            + "  <option value='two'>Two</option>\n"
            + "  <option selected value='three'>Three</option>\n"
            + "</select>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement multiSelect = driver.findElement(By.id("s"));
        final List<WebElement> options = multiSelect.findElements(By.tagName("option"));

        WebElement option = options.get(0);
        assertTrue(option.isSelected());
        option.click();
        assertFalse(option.isSelected());
        option.click();
        assertTrue(option.isSelected());

        option = options.get(2);
        assertTrue(option.isSelected());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void optionClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select id='s' multiple>\n"
            + "  <option selected value='one'>One</option>\n"
            + "  <option value='two'>Two</option>\n"
            + "  <option selected value='three'>Three</option>\n"
            + "</select>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement multiSelect = driver.findElement(By.id("s"));
        final List<WebElement> options = multiSelect.findElements(By.tagName("option"));

        assertTrue(options.get(0).isSelected());
        assertFalse(options.get(1).isSelected());
        assertTrue(options.get(2).isSelected());

        options.get(0).click();

        assertFalse(options.get(0).isSelected());
        assertFalse(options.get(1).isSelected());
        assertTrue(options.get(2).isSelected());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    // https://github.com/mozilla/geckodriver/issues/584
    public void optionClickActions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<select id='s' multiple>\n"
            + "  <option selected value='one'>One</option>\n"
            + "  <option value='two'>Two</option>\n"
            + "  <option selected value='three'>Three</option>\n"
            + "</select>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement multiSelect = driver.findElement(By.id("s"));
        final List<WebElement> options = multiSelect.findElements(By.tagName("option"));

        assertTrue(options.get(0).isSelected());
        assertFalse(options.get(1).isSelected());
        assertTrue(options.get(2).isSelected());

        new Actions(driver).click(options.get(0)).perform();

        assertTrue(options.get(0).isSelected());
        assertFalse(options.get(1).isSelected());
        assertFalse(options.get(2).isSelected());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object HTMLOptionElement]", "[object HTMLOptionElement]", "[object HTMLOptionElement]"})
    public void optionsForOf() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('s');\n"
            + "    for (var opt of s) {\n"
            + "      log(opt);\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<select id='s' multiple>\n"
            + "  <option selected value='one'>One</option>\n"
            + "  <option value='two'>Two</option>\n"
            + "  <option selected value='three'>Three</option>\n"
            + "</select>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "false", "true", "true", "true"})
    public void willValidate() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      log(document.getElementById('i1').willValidate);\n"
                + "      log(document.getElementById('i2').willValidate);\n"
                + "      log(document.getElementById('i3').willValidate);\n"
                + "      log(document.getElementById('i4').willValidate);\n"
                + "      log(document.getElementById('i5').willValidate);\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='i1'>button</select>"
                + "    <select id='i2' disabled></select>"
                + "    <select id='i3' hidden></select>"
                + "    <select id='i4' readonly></select>"
                + "    <select id='i5' style='display: none'></select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true"})
    public void checkValidityMirrorsWillValidateAcrossAllCases() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      log(document.getElementById('i1').checkValidity());\n"
                + "      log(document.getElementById('i2').checkValidity());\n"
                + "      log(document.getElementById('i3').checkValidity());\n"
                + "      log(document.getElementById('i4').checkValidity());\n"
                + "      log(document.getElementById('i5').checkValidity());\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='i1'></select>"
                + "    <select id='i2' disabled></select>"
                + "    <select id='i3' hidden></select>"
                + "    <select id='i4' readonly></select>"
                + "    <select id='i5' style='display: none'></select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An editable select with a custom validity message must report
     * checkValidity() false.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true", "false", "false"})
    public void setCustomValidityOnEditableSelect_isInvalid() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var s = document.getElementById('s');\n"
                + "      s.setCustomValidity('some error');\n"
                + "      log(s.willValidate);\n"
                + "      log(s.validity.customError);\n"
                + "      log(s.validity.valid);\n"
                + "      log(s.checkValidity());\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='s'><option value='a'>a</option></select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A DISABLED select with a custom validity message must still
     * report checkValidity() true -- disabled bars it from constraint
     * validation entirely, so the custom error must not surface through
     * checkValidity(), even though willValidate is already known to be false
     * for this case.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "true", "false", "true"})
    public void setCustomValidityOnDisabledSelect_notInvalid() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var s = document.getElementById('s');\n"
                + "      s.setCustomValidity('some error');\n"
                + "      log(s.willValidate);\n"
                + "      log(s.validity.customError);\n"
                + "      log(s.validity.valid);\n"
                + "      log(s.checkValidity());\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='s' disabled><option value='a'>a</option></select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A required select with no option selected (valueMissing) is
     * genuinely invalid when editable, but must report checkValidity() true if
     * ALSO disabled -- confirms the disabled-barring check takes priority over
     * an actual constraint violation, not just over a custom validity message.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "true"})
    public void requiredNoSelectionDisabledSelect_checkValidityTrue() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var editable = document.getElementById('editable');\n"
                + "      var disabled = document.getElementById('disabled');\n"
                + "      log(editable.checkValidity());\n"
                + "      log(disabled.checkValidity());\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='editable' required>"
                + "      <option value=''></option>"
                + "      <option value='a'>a</option>"
                + "    </select>"
                + "    <select id='disabled' required disabled>"
                + "      <option value=''></option>"
                + "      <option value='a'>a</option>"
                + "    </select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A required-select validity without any custom validity involved:
     * confirms .validity.valueMissing/.valid react correctly to selecting a
     * real option vs. leaving the empty placeholder selected.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "false", "false", "true"})
    public void validityValueMissingForRequiredSelectWithNoSelection() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var s = document.getElementById('s');\n"
                + "      log(s.validity.valueMissing);\n"
                + "      log(s.validity.valid);\n"
                + "      s.value = 'a';\n"
                + "      log(s.validity.valueMissing);\n"
                + "      log(s.validity.valid);\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='s' required>"
                + "      <option value=''></option>"
                + "      <option value='a'>a</option>"
                + "    </select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Clearing a previously-set custom validity message (empty string) must
     * restore validity for an editable select -- confirms setCustomValidity is
     * reversible, not just settable.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "false", "true"})
    public void clearCustomValidity_restoresValid() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var s = document.getElementById('s');\n"
                + "      s.setCustomValidity('some error');\n"
                + "      log(s.validity.valid);\n"
                + "      s.setCustomValidity('');\n"
                + "      log(s.validity.customError);\n"
                + "      log(s.validity.valid);\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='s'><option value='a'>a</option></select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The validationMessage should reflect the custom validity message for a
     * validation-participating (editable) select, and should be empty for a
     * barred-from-validation (disabled) one, regardless of a custom message
     * being set.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"editable error", ""})
    public void validationMessageReflectsCustomValidityWhereApplicable() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var editable = document.getElementById('editable');\n"
                + "      var disabled = document.getElementById('disabled');\n"
                + "      editable.setCustomValidity('editable error');\n"
                + "      disabled.setCustomValidity('disabled error');\n"
                + "      log(editable.validationMessage);\n"
                + "      log(disabled.validationMessage);\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='editable'><option value='a'>a</option></select>"
                + "    <select id='disabled' disabled><option value='a'>a</option></select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "false"})
    public void reportValidityMatchesCheckValidity() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var s = document.getElementById('s');\n"
                + "      s.setCustomValidity('some error');\n"
                + "      log(s.checkValidity());\n"
                + "      log(s.reportValidity());\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <select id='s'><option value='a'>a</option></select>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A DISABLED select inside a disabled fieldset (propagated disabling,
     * rather than the select's own 'disabled' attribute) must also report
     * checkValidity() true despite a custom validity message -- confirms the
     * barring check consults isDisabled()'s ancestor-propagated result, not
     * just the select's own attribute presence.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "true"})
    public void setCustomValidityOnSelectDisabledViaFieldset_notInvalid() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      var s = document.getElementById('s');\n"
                + "      s.setCustomValidity('some error');\n"
                + "      log(s.willValidate);\n"
                + "      log(s.checkValidity());\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <fieldset disabled>\n"
                + "      <select id='s'><option value='a'>a</option></select>\n"
                + "    </fieldset>\n"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"invalid fired", "false"})
    public void selectCheckValidityFiresInvalidEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('s');\n"
            + "    s.addEventListener('invalid', function() { log('invalid fired'); });\n"
            + "    log(s.checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <select id='s' required>"
            + "      <option value=''></option>"
            + "      <option value='a'>a</option>"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void selectCheckValidityDoesNotFireInvalidWhenActuallyValid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('s');\n"
            + "    s.addEventListener('invalid', function() { log('unexpected invalid fired'); });\n"
            + "    log(s.checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <select id='s' required>"
            + "      <option value=''></option>"
            + "      <option value='a' selected>a</option>"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void selectCheckValidityDoesNotFireInvalidOnDisabledControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('s');\n"
            + "    s.addEventListener('invalid', function() { log('unexpected invalid fired'); });\n"
            + "    log(s.checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <select id='s' required disabled>"
            + "      <option value=''></option>"
            + "      <option value='a'>a</option>"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"invalid fired", "false"})
    public void selectReportValidityFiresInvalidEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('s');\n"
            + "    s.addEventListener('invalid', function() { log('invalid fired'); });\n"
            + "    log(s.reportValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <select id='s' required>"
            + "      <option value=''></option>"
            + "      <option value='a'>a</option>"
            + "    </select>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The indexed properties are own properties (Object.keys(), Object.getOwnPropertyNames(),
     * property descriptor, hasOwnProperty(), for...in).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0,1", "0,1", "true,true,true", "true", "0,1"})
    public void ownProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<select id='s'><option>a</option><option id='o2'>b</option></select>\n"
            + "<script>\n"
            + "  try {\n"
            + "    var o = document.getElementById('s');\n"
            + "    log(Object.keys(o).join());\n"
            + "    log(Object.getOwnPropertyNames(o).join());\n"
            + "    var d = Object.getOwnPropertyDescriptor(o, '0');\n"
            + "    log(d ? d.writable + ',' + d.enumerable + ',' + d.configurable : d);\n"
            + "    log(o.hasOwnProperty('0'));\n"
            + "    var names = [];\n"
            + "    for (var n in o) { if (o.hasOwnProperty(n)) { names.push(n); } }\n"
            + "    log(names.join());\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The indexed properties reflect the current options (live list).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0,1", "1", "true", "0", "false", "undefined"})
    public void ownPropertiesLive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<select id='s'><option>a</option></select>\n"
            + "<script>\n"
            + "  try {\n"
            + "    var o = document.getElementById('s');\n"
            + "    log(Object.keys(o).join());\n"
            + "    o.add(new Option('b'));\n"
            + "    log(Object.keys(o).join());\n"
            + "    log(Object.getOwnPropertyNames(o).indexOf('1'));\n"
            + "    log(o.hasOwnProperty('1'));\n"
            + "    o.remove(1);\n"
            + "    log(Object.keys(o).join());\n"
            + "    log(o.hasOwnProperty('1'));\n"
            + "    log(Object.getOwnPropertyDescriptor(o, '1'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The prototype has no indexed properties.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "-1", "false", "false", "undefined"})
    public void ownPropertiesPrototype() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  try {\n"
            + "    var o = HTMLSelectElement.prototype;\n"
            + "    log(Object.keys(o).indexOf('0'));\n"
            + "    log(Object.getOwnPropertyNames(o).indexOf('0'));\n"
            + "    log(o.hasOwnProperty('0'));\n"
            + "    log('0' in o);\n"
            + "    log(Object.getOwnPropertyDescriptor(o, '0'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLCollection]", "1 a", "2 c,e", "true", "e", "c", "undefined"})
    public void selectedOptions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump(options) {\n"
            + "    log(options.length + ' ' + Array.from(options).map(o => o.text));\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var s = document.getElementById('s');\n"
            + "    var m = document.getElementById('m');\n"
            + "    log(s.selectedOptions);\n"
            + "    dump(s.selectedOptions);\n"
            + "    dump(m.selectedOptions);\n"
            + "    log(m.selectedOptions === m.selectedOptions);\n"
            + "    log(m.selectedOptions[1].text);\n"
            + "    log(m.selectedOptions.item(0).text);\n"
            + "    log(m.selectedOptions[2]);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='s'><option value='1' id='o1'>a</option><option value='2' name='n2'>b</option></select>\n"
            + "  <select id='m' multiple>\n"
            + "    <option selected>c</option><option>d</option><option selected>e</option>\n"
            + "  </select>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 a", "1 b", "1 a", "0 ", "2 c,e", "3 c,d,e", "2 d,e", "1 d", "0 "})
    public void selectedOptionsLive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump(options) {\n"
            + "    log(options.length + ' ' + Array.from(options).map(o => o.text));\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var single = document.getElementById('s').selectedOptions;\n"
            + "    dump(single);\n"
            + "    document.getElementById('s').selectedIndex = 1;\n"
            + "    dump(single);\n"
            + "    document.getElementById('s').value = '1';\n"
            + "    dump(single);\n"
            + "    document.getElementById('s').selectedIndex = -1;\n"
            + "    dump(single);\n"
            + "\n"
            + "    var m = document.getElementById('m');\n"
            + "    var multiple = m.selectedOptions;\n"
            + "    dump(multiple);\n"
            + "    m.options[1].selected = true;\n"
            + "    dump(multiple);\n"
            + "    m.options[0].selected = false;\n"
            + "    dump(multiple);\n"
            + "    m.options[2].remove();\n"
            + "    dump(multiple);\n"
            + "    m.selectedIndex = -1;\n"
            + "    dump(multiple);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='s'><option value='1' id='o1'>a</option><option value='2' name='n2'>b</option></select>\n"
            + "  <select id='m' multiple>\n"
            + "    <option selected>c</option><option>d</option><option selected>e</option>\n"
            + "  </select>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "b", "null", "null", "null"})
    public void namedItem() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var s = document.getElementById('s');\n"
            + "    log(s.namedItem('o1').text);\n"
            + "    log(s.namedItem('n2').text);\n"
            + "    log(s.namedItem('unknown'));\n"
            + "    log(s.namedItem(''));\n"
            + "    // only the options\n"
            + "    log(s.namedItem('m'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <select id='s'><option value='1' id='o1'>a</option><option value='2' name='n2'>b</option></select>\n"
            + "  <select id='m' multiple>\n"
            + "    <option selected>c</option><option>d</option><option selected>e</option>\n"
            + "  </select>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("5 5 5 0 0 5 5 1 0 0 2147483647 0 0")
    public void parseSize() throws Exception {
        parseAttribute("select", "size", "size");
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
    @Alerts({"autocomplete: [][][]", "on", "off", "name", "home tel", "section-x billing name", "", "",
                "email webauthn", "New", "null"})
    public void keywordProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('select');\n"
            + "    [['autocomplete', 'on', 'off', 'name', 'home tel', 'section-x billing name', 'foo name', 'name foo',\n"
            + "          'email webauthn']]\n"
            + "    .forEach(p => {\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'foo'].concat(p.slice(1)).forEach(v => {\n"
            + "        e.setAttribute(p[0], v.toUpperCase());\n"
            + "        res.push(e[p[0]]);\n"
            + "      });\n"
            + "      log(p[0] + ': ' + res.splice(0, 3).map(v => '[' + v + ']').join(''));\n"
            + "      res.forEach(v => log(v));\n"
            + "      e[p[0]] = 'New';\n"
            + "      log(e.getAttribute(p[0]));\n"
            + "      e[p[0]] = null;\n"
            + "      log(e.getAttribute(p[0]));\n"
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
    @Alerts("5 0 0 3 0 7 7 0 0 0 1")
    public void setSizeNumbers() throws Exception {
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
            + "  test('select', 'size');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only option and optgroup are supported.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void addInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    [null, undefined, 'x', 5, {}, document.createElement('div'), document.createTextNode('t')]\n"
            + "      .forEach(v => error(() => select.add(v)));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only option and optgroup are supported.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void optionsAddInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    [null, undefined, 'x', 5, {}, document.createElement('div'), document.createTextNode('t')]\n"
            + "      .forEach(v => error(() => select.options.add(v)));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The first argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError"})
    public void addWithoutArgument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    error(() => select.add());\n"
            + "    error(() => select.options.add());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An optgroup can be added also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-a--b-<optgroup></optgroup>", "<optgroup></optgroup>-a--b-<optgroup></optgroup>"})
    public void addOptgroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    select.add(document.createElement('optgroup'));\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "    select.options.add(document.createElement('optgroup'), 0);\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The second argument is converted into an index.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-n--a--b-", "-a--n--b-", "-a--b--n-", "-a--b--n-", "-a--b--n-", "-a--n--b-", "-n--a--b-",
             "-a--n--b-", "-a--n--b-", "-a--b--n-"})
    public void addBeforeIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var option = document.createElement('option');\n"
            + "    option.textContent = 'n';\n"
            + "    [0, 1, 9, -1, null, '1', 'x', true, 1.7, undefined].forEach(before => {\n"
            + "      var select = document.createElement('select');\n"
            + "      select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "      select.add(option, before);\n"
            + "      log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The second argument is converted into an index.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-n--a--b-", "-a--n--b-", "-a--b--n-", "-a--b--n-", "-a--b--n-", "-a--n--b-", "-n--a--b-",
             "-a--n--b-", "-a--n--b-", "-a--b--n-"})
    public void optionsAddBeforeIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var option = document.createElement('option');\n"
            + "    option.textContent = 'n';\n"
            + "    [0, 1, 9, -1, null, '1', 'x', true, 1.7, undefined].forEach(before => {\n"
            + "      var select = document.createElement('select');\n"
            + "      select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "      select.options.add(option, before);\n"
            + "      log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The second argument is an element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-a--n--b-", "-n--a--b-"})
    public void addBeforeElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    var option = document.createElement('option');\n"
            + "    option.textContent = 'n';\n"
            + "    select.add(option, select.options[1]);\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "    select.options.add(option, select.options[0]);\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The second argument has to be part of the select.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"NotFoundError/DOMException", "NotFoundError/DOMException"})
    public void addBeforeForeignElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    var option = document.createElement('option');\n"
            + "    option.textContent = 'n';\n"
            + "    [document.createElement('option'), document.createElement('div')]\n"
            + "      .forEach(v => error(() => select.add(option, v)));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Adding an option before itself changes nothing.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-a--b-")
    public void addBeforeItself() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    select.add(select.options[0], select.options[0]);\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An ancestor can not be added.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void addAncestor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    var group = document.createElement('optgroup');\n"
            + "    group.appendChild(select);\n"
            + "    error(() => select.add(group));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only Firefox adds the option to the optgroup.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"NotFoundError/DOMException", "<optgroup>-a-</optgroup>"},
            FF = {"no\\serror", "<optgroup>-n--a-</optgroup>"},
            FF_ESR = {"no\\serror", "<optgroup>-n--a-</optgroup>"})
    public void addBeforeOptionInsideOptgroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<optgroup><option>a</option></optgroup>';\n"
            + "    var option = document.createElement('option');\n"
            + "    option.textContent = 'n';\n"
            + "    error(() => select.add(option, select.options[0]));\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The option is added to the optgroup.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<optgroup>-n--a-</optgroup>")
    public void addBeforeIndexInsideOptgroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<optgroup><option>a</option></optgroup>';\n"
            + "    var option = document.createElement('option');\n"
            + "    option.textContent = 'n';\n"
            + "    select.add(option, 0);\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only an option or null can be assigned.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "-a--b-"})
    public void setIndexInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    error(() => { select[0] = 'x'; });\n"
            + "    error(() => { select.options[0] = 'x'; });\n"
            + "    error(() => { select.options[0] = document.createElement('div'); });\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The option is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-b-", ""})
    public void setIndexNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var select = document.createElement('select');\n"
            + "    select.innerHTML = '<option>a</option><option>b</option>';\n"
            + "    select[0] = null;\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "    select.options[0] = undefined;\n"
            + "    log(select.innerHTML.replace(/<.?option>/g, '-'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
