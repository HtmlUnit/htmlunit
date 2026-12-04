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

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Tests for {@link HtmlResetInput}.
 *
 * @author Ronald Brill
 * @author Frank Danek
 */
public class HtmlResetInput2Test extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-", "-", "-"})
    public void defaultValues() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var input = document.getElementById('reset1');\n"
            + "    log(input.value + '-' + input.defaultValue);\n"

            + "    input = document.createElement('input');\n"
            + "    input.type = 'reset';\n"
            + "    log(input.value + '-' + input.defaultValue);\n"

            + "    var builder = document.createElement('div');\n"
            + "    builder.innerHTML = '<input type=\"reset\">';\n"
            + "    input = builder.firstChild;\n"
            + "    log(input.value + '-' + input.defaultValue);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form>\n"
            + "  <input type='reset' id='reset1'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-", "-", "-"})
    public void defaultValuesAfterClone() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var input = document.getElementById('reset1');\n"
            + "    input = input.cloneNode(false);\n"
            + "    log(input.value + '-' + input.defaultValue);\n"

            + "    input = document.createElement('input');\n"
            + "    input.type = 'reset';\n"
            + "    input = input.cloneNode(false);\n"
            + "    log(input.value + '-' + input.defaultValue);\n"

            + "    var builder = document.createElement('div');\n"
            + "    builder.innerHTML = '<input type=\"reset\">';\n"
            + "    input = builder.firstChild;\n"
            + "    input = input.cloneNode(false);\n"
            + "    log(input.value + '-' + input.defaultValue);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form>\n"
            + "  <input type='reset' id='reset1'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"initial-initial", "initial-initial", "newValue-newValue", "newValue-newValue",
                "newDefault-newDefault", "newDefault-newDefault"})
    public void resetByClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var reset = document.getElementById('testId');\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    document.getElementById('testReset').click;\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    reset.value = 'newValue';\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    document.getElementById('testReset').click;\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    reset.defaultValue = 'newDefault';\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    document.forms[0].reset;\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form>\n"
            + "  <input type='reset' id='testId' value='initial'>\n"
            + "  <input type='reset' id='testReset'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"initial-initial", "initial-initial", "newValue-newValue", "newValue-newValue",
                "newDefault-newDefault", "newDefault-newDefault"})
    public void resetByJS() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var reset = document.getElementById('testId');\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    document.forms[0].reset;\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    reset.value = 'newValue';\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    document.forms[0].reset;\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    reset.defaultValue = 'newDefault';\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    document.forms[0].reset;\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form>\n"
            + "  <input type='reset' id='testId' value='initial'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"initial-initial", "default-default", "newValue-newValue", "newdefault-newdefault"})
    public void defaultValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var reset = document.getElementById('testId');\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    reset.defaultValue = 'default';\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"

            + "    reset.value = 'newValue';\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"
            + "    reset.defaultValue = 'newdefault';\n"
            + "    log(reset.value + '-' + reset.defaultValue);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form>\n"
            + "  <input type='reset' id='testId' value='initial'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("--")
    public void minMaxStep() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var input = document.getElementById('tester');\n"
            + "    log(input.min + '-' + input.max + '-' + input.step);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<form>\n"
            + "  <input type='reset' id='tester'>\n"
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"foo", "foonewValue", "foo"})
    public void reset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script type='text/javascript'>\n"
            + "    function submitForm() {\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <form action='test' name='deliveryChannelForm'>\n"
            + "    <input type='text' id='textfield' value='foo'/>\n"
            + "    <input name='resetBtn' type='reset' value='Save' title='Save' onclick='submitForm();'>\n"
            + "  </form>"
            + "</script>\n"
            + "</body></html>";

        final WebDriver webDriver = loadPage2(html);

        final WebElement textfield = webDriver.findElement(By.id("textfield"));

        assertEquals(getExpectedAlerts()[0], textfield.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[0], textfield.getDomProperty("value"));

        textfield.sendKeys("newValue");
        assertEquals(getExpectedAlerts()[0], textfield.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[1], textfield.getDomProperty("value"));

        final WebElement reset = webDriver.findElement(By.name("resetBtn"));
        reset.click();

        assertEquals(getExpectedAlerts()[0], textfield.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[2], textfield.getDomProperty("value"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"foo", "foonewValue", "foonewValue"})
    public void onclickDisables() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script type='text/javascript'>\n"
            + "    function submitForm() {\n"
            + "      document.deliveryChannelForm.resetBtn.disabled = true;\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <form action='test' name='deliveryChannelForm'>\n"
            + "    <input type='text' id='textfield' value='foo'/>\n"
            + "    <input name='resetBtn' type='reset' value='Save' title='Save' onclick='submitForm();'>\n"
            + "  </form>"
            + "</script>\n"
            + "</body></html>";

        final WebDriver webDriver = loadPage2(html);

        final WebElement textfield = webDriver.findElement(By.id("textfield"));
        assertEquals(getExpectedAlerts()[0], textfield.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[0], textfield.getDomProperty("value"));

        textfield.sendKeys("newValue");
        assertEquals(getExpectedAlerts()[0], textfield.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[1], textfield.getDomProperty("value"));

        final WebElement reset = webDriver.findElement(By.name("resetBtn"));
        reset.click();
        assertEquals(getExpectedAlerts()[0], textfield.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[2], textfield.getDomProperty("value"));
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "false", "false", "false", "false"})
    public void willValidate() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      log(document.getElementById('o1').willValidate);\n"
                + "      log(document.getElementById('o2').willValidate);\n"
                + "      log(document.getElementById('o3').willValidate);\n"
                + "      log(document.getElementById('o4').willValidate);\n"
                + "      log(document.getElementById('o5').willValidate);\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + "    <input type='reset' id='o1'>\n"
                + "    <input type='reset' id='o2' disabled>\n"
                + "    <input type='reset' id='o3' hidden>\n"
                + "    <input type='reset' id='o4' readonly>\n"
                + "    <input type='reset' id='o5' style='display: none'>\n"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true",
             "false-false-false-false-false-false-false-false-false-true-false",
             "false"})
    public void validationEmpty() throws Exception {
        validation("<input type='reset' id='e1'>\n", "");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true",
             "false-true-false-false-false-false-false-false-false-false-false",
             "false"})
    public void validationCustomValidity() throws Exception {
        validation("<input type='reset' id='e1'>\n", "elem.setCustomValidity('Invalid');");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true",
             "false-true-false-false-false-false-false-false-false-false-false",
             "false"})
    public void validationBlankCustomValidity() throws Exception {
        validation("<input type='reset' id='e1'>\n", "elem.setCustomValidity(' ');\n");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true",
             "false-false-false-false-false-false-false-false-false-true-false",
             "false"})
    public void validationResetCustomValidity() throws Exception {
        validation("<input type='reset' id='e1'>\n",
                "elem.setCustomValidity('Invalid');elem.setCustomValidity('');");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true",
             "false-false-false-false-false-false-false-false-false-true-false",
             "false"})
    public void validationRequired() throws Exception {
        validation("<input type='reset' id='e1' required>\n", "");
    }

    private void validation(final String htmlPart, final String jsPart) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function logValidityState(s) {\n"
                + "      log(s.badInput"
                        + "+ '-' + s.customError"
                        + "+ '-' + s.patternMismatch"
                        + "+ '-' + s.rangeOverflow"
                        + "+ '-' + s.rangeUnderflow"
                        + "+ '-' + s.stepMismatch"
                        + "+ '-' + s.tooLong"
                        + "+ '-' + s.tooShort"
                        + " + '-' + s.typeMismatch"
                        + " + '-' + s.valid"
                        + " + '-' + s.valueMissing);\n"
                + "    }\n"
                + "    function test() {\n"
                + "      var elem = document.getElementById('e1');\n"
                + jsPart
                + "      log(elem.checkValidity());\n"
                + "      logValidityState(elem.validity);\n"
                + "      log(elem.willValidate);\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <form>\n"
                + htmlPart
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void outsideForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<input id='myInput' type='reset' onclick='alert(1)'>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("myInput")).click();

        verifyAlerts(driver, getExpectedAlerts());
    }
}
