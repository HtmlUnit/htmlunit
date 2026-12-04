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
package org.htmlunit.html;

import java.util.LinkedList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.BuggyWebDriver;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Tests for {@link HtmlInput}.
 *
 * @author Ronald Brill
 * @author Frank Danek
 */
public final class HtmlInput2Test extends WebDriverTestCase {
    private static final String TEST_ID = "clickId";

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "TypeError", "handler", "null", "TypeError"})
    public void onchangeDirectCall() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function handler() { log('handler');}\n"
            + "  function test() {\n"
            + "    var elem = document.getElementById('myInput');\n"
            + "    try {\n"
            + "      log(elem.onchange);\n"
            + "      elem.onchange();\n"
            + "      log('onchange called');\n"
            + "    } catch(e) { logEx(e) }\n"

            + "    elem.onchange = handler;\n"
            + "    elem.onchange();\n"

            + "    elem.onchange = null;\n"
            + "    try {\n"
            + "      log(elem.onchange);\n"
            + "      elem.onchange();\n"
            + "      log('onchange called');\n"
            + "    } catch(e) { logEx(e) }\n"

            + "  }\n"
            + "</script>\n"
            + "<body onload=test()>\n"
            + "  <input id='myInput'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function handler() {}", "null"})
    public void onchangeNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function handler() {}\n"
            + "  function test() {\n"
            + "    var elem = document.getElementById('myInput');\n"
            + "    elem.onchange = handler;\n"
            + "    log(elem.onchange);\n"
            + "    elem.onchange = null;\n"
            + "    log(elem.onchange);\n"
            + "  }\n"
            + "</script>\n"
            + "<body onload=test()>\n"
            + "  <input id='myInput'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for the right event sequence when clicking.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousedown; onfocus; mouseup; onclick;", ""})
    public void clickButtonEventSequence() throws Exception {
        testClickEventSequence("<input type='button' id='" + TEST_ID + "'>Check", false);
    }

    /**
     * Test for the right event sequence when clicking.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousedown; onfocus; mouseup; onclick;", ""})
    public void clickImageEventSequence() throws Exception {
        testClickEventSequence("<input type='image' id='" + TEST_ID + "'>Check", true);
    }

    /**
     * Test for the right event sequence when clicking.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousedown; onfocus; mouseup; onclick; onchange;", ""})
    public void clickCheckboxEventSequence() throws Exception {
        testClickEventSequence("<input type='checkbox' id='" + TEST_ID + "'>Check", false);
    }

    /**
     * Test for the right event sequence when clicking.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousedown; onfocus; mouseup; onclick;", ""})
    public void clickPasswordEventSequence() throws Exception {
        testClickEventSequence("<input type='password' id='" + TEST_ID + "'>Check", false);
    }

    /**
     * Test for the right event sequence when clicking.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousedown; onfocus; mouseup; onclick; onchange;", ""})
    public void clickRadioEventSequence() throws Exception {
        testClickEventSequence("<input type='radio' name='test' id='" + TEST_ID + "'>Check", false);
    }

    /**
     * Test for the right event sequence when clicking.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousedown; onfocus; mouseup; onclick;", ""})
    public void clickResetEventSequence() throws Exception {
        testClickEventSequence("<input type='reset' id='" + TEST_ID + "'>Check", true);
    }

    /**
     * Test for the right event sequence when clicking.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousedown; onfocus; mouseup; onclick;", ""})
    public void clickTextEventSequence() throws Exception {
        testClickEventSequence("<input type='text' id='" + TEST_ID + "'>Check", false);
    }

    /**
     * Test for the right event sequence when clicking.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousedown; onfocus; mouseup; onchange; onclick;", ""})
    @BuggyWebDriver(CHROME = {"onfocus; onchange; mouseup; onclick;", ""},
                    EDGE = {"onfocus; onchange; mouseup; onclick;", ""},
                    FF = {"mousedown; onfocus; onchange; mouseup; onclick;", ""},
                    FF_ESR = {"mousedown; onfocus; onchange; mouseup; onclick;", ""})
    public void clickOptionEventSequence() throws Exception {
        testClickEventSequence("<select size='2'><option id='" + TEST_ID + "'>1</option></select>", false);
    }

    private void testClickEventSequence(final String input, final boolean onClickRetFalse) throws Exception {
        final String events = " onmousedown=\"log('mousedown')\" onmouseup=\"log('mouseup')\" "
                + "onfocus=\"log('onfocus')\" onchange=\"log('onchange')\" "
                + "onclick=\"log('onclick')\"";
        String tag = StringUtils.replaceOnce(input, ">", events + ">");
        if (onClickRetFalse) {
            tag = StringUtils.replaceOnce(tag, "onclick')", "onclick');return false;");
        }

        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + "  function log(x) {\n"
                + "    document.getElementById('log_').value += x + '; ';\n"
                + "  }\n"
                + "</script>\n"

                + "</head>\n<body>\n"
                + "<form>\n"
                + "  <textarea id='log_' rows='4' cols='50'></textarea>\n"
                + tag + "\n"
                + "  <input type='text' id='next'>\n"
                + "</form>\n"

                + "</body></html>";

        final List<String> alerts = new LinkedList<>();

        final WebDriver driver = loadPage2(html);
        final WebElement log = driver.findElement(By.id("log_"));

        driver.findElement(By.id(TEST_ID)).click();
        alerts.add(log.getDomProperty("value").trim());

        log.clear();
        driver.findElement(By.id("next")).click();

        alerts.add(log.getDomProperty("value").trim());
        assertEquals(getExpectedAlerts(), alerts);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("something")
    public void placeholder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var elem = document.getElementById('myInput');\n"
            + "    log(elem.placeholder);\n"
            + "  }\n"
            + "</script>\n"
            + "<body onload=test()>\n"
            + "  <input id='myInput' placeholder='something'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("text")
    public void badInputType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body onload='log(document.form1.text1.type)'>\n"
            + "<form name='form1'>\n"
            + "<input type='foo' name='text1'>\n"
            + "</form></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Tests that clicking a radio button will select it.
     * @throws Exception If the test fails
     */
    @Test
    @Alerts({"undefined", "undefined", "undefined", "undefined", "undefined"})
    public void select() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var form = document.getElementById('form1');\n"
            + "    for (var i = 0; i < form.elements.length; i++) {\n"
            + "      log(form.elements[i].select());\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<form id='form1'>\n"
            + "<input type='radio' name='foo' value='1'/>\n"
            + "<input type='password' name='pwd'/>\n"
            + "<input type='checkbox' name='cb'/>\n"
            + "<input type='submit' name='button' value='foo'/>\n"
            + "<textarea name='t'></textarea>\n"
            + "</form></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "",
             "true", "true", "",
             "true", "true", "",
             "true", "true", ""})
    public void setReadOnly() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var form = document.getElementById('form1');\n"
            + "    for (var i = 0; i < form.elements.length; i++) {\n"
            + "      form.elements[i].readOnly = true;\n"
            + "      log(form.elements[i].readOnly);\n"
            + "      log(form.elements[i].hasAttribute('readonly'));\n"
            + "      log(form.elements[i].getAttribute('readonly'));\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form id='form1'>\n"
            + "<input type='radio' name='foo' value='1'/>\n"
            + "<input type='password' name='pwd'/>\n"
            + "<input type='checkbox' name='cb'/>\n"
            + "<input type='submit' name='button' value='foo'/>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "false", "null",
             "true", "false", "false", "null",
             "true", "false", "false", "null",
             "true", "false", "false", "null"})
    public void removeReadOnly() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var form = document.getElementById('form1');\n"
            + "    for (var i = 0; i < form.elements.length; i++) {\n"
            + "      log(form.elements[i].readOnly);\n"

            + "      form.elements[i].readOnly = false;\n"
            + "      log(form.elements[i].readOnly);\n"
            + "      log(form.elements[i].hasAttribute('readonly'));\n"
            + "      log(form.elements[i].getAttribute('readonly'));\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form id='form1'>\n"
            + "<input type='radio' name='foo' value='1' readonly/>\n"
            + "<input type='password' name='pwd' readonly/>\n"
            + "<input type='checkbox' name='cb' readonly/>\n"
            + "<input type='submit' name='button' value='foo' readonly/>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void onChangeHandlerNotFiredOnLoad() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "<form id='form1'>\n"
            + "<input type='file' name='text1' onchange='alert(\"changed\")')>\n"
            + "</form></body></html>";

        final WebDriver driver = loadPage2(htmlContent);
        assertTrue(getCollectedAlerts(driver, 1).isEmpty());
    }
}
