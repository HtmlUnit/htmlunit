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
import org.htmlunit.junit.annotation.BuggyWebDriver;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.InvalidElementStateException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for {@link HtmlTimeInput}.
 *
 * @author Ronald Brill
 * @author Anton Demydenko
 * @author Felipe Rocha
 */
public class HtmlTimeInputTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"--null", "--null", "--null"})
    public void defaultValues() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var input = document.getElementById('text1');\n"
            + "    log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"

            + "    try {\n"
            + "      input = document.createElement('input');\n"
            + "      input.type = 'time';\n"
            + "      log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"
            + "    } catch(e)  { logEx(e); }\n"

            + "    var builder = document.createElement('div');\n"
            + "    builder.innerHTML = '<input type=\"time\">';\n"
            + "    input = builder.firstChild;\n"
            + "    log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form>\n"
            + "  <input type='time' id='text1'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"--null", "--null", "--null"})
    public void defaultValuesAfterClone() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var input = document.getElementById('text1');\n"
            + "    input = input.cloneNode(false);\n"
            + "    log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"

            + "    try {\n"
            + "      input = document.createElement('input');\n"
            + "      input.type = 'time';\n"
            + "      input = input.cloneNode(false);\n"
            + "      log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"
            + "    } catch(e)  { logEx(e); }\n"

            + "    var builder = document.createElement('div');\n"
            + "    builder.innerHTML = '<input type=\"time\">';\n"
            + "    input = builder.firstChild;\n"
            + "    input = input.cloneNode(false);\n"
            + "    log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form>\n"
            + "  <input type='time' id='text1'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "20:04"})
    @BuggyWebDriver(FF = {"", ""},
            FF_ESR = {"", ""})
    @HtmlUnitNYI(CHROME = {"08:04", "20:04"},
            EDGE = {"08:04", "20:04"},
            FF = {"08:04", "20:04"},
            FF_ESR = {"08:04", "20:04"})
    public void type() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<form id='form1'>\n"
            + "  <input type='time' id='foo'>\n"
            + "</form></body></html>";

        final WebDriver driver = loadPage2(htmlContent);

        final WebElement input = driver.findElement(By.id("foo"));

        input.sendKeys("0804");
        assertNull(input.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[0], input.getDomProperty("value"));

        input.sendKeys("PM");
        assertNull(input.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[1], input.getDomProperty("value"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ex: ")
    public void typeWhileDisabled() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body><input type='time' id='p' disabled='disabled'/></body></html>";
        final WebDriver driver = loadPage2(html);
        final WebElement p = driver.findElement(By.id("p"));
        try {
            p.sendKeys("804PM");
            assertEquals(getExpectedAlerts()[0], "no ex: " + p.getDomProperty("value"));
            return;
        }
        catch (final InvalidElementStateException e) {
            // as expected
        }
        assertEquals(getExpectedAlerts()[0], "ex: " + p.getDomProperty("value"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void typeDoesNotChangeValueAttribute() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head></head>\n"
                + "<body>\n"
                + "  <input type='time' id='t'/>\n"
                + "  <button id='check' onclick='alert(document.getElementById(\"t\").getAttribute(\"value\"));'>"
                        + "DoIt</button>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement t = driver.findElement(By.id("t"));

        final WebElement check = driver.findElement(By.id("check"));
        check.click();
        verifyAlerts(driver, getExpectedAlerts()[0]);

        t.sendKeys("0804PM");
        check.click();
        verifyAlerts(driver, getExpectedAlerts()[1]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"20:04", "20:04"})
    public void typeDoesNotChangeValueAttributeWithInitialValue() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head></head>\n"
                + "<body>\n"
                + "  <input type='time' id='t' value='20:04'/>\n"
                + "  <button id='check' onclick='alert(document.getElementById(\"t\").getAttribute(\"value\"));'>"
                        + "DoIt</button>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement t = driver.findElement(By.id("t"));

        final WebElement check = driver.findElement(By.id("check"));
        check.click();
        verifyAlerts(driver, getExpectedAlerts()[0]);

        t.sendKeys("0905AM");
        check.click();
        verifyAlerts(driver, getExpectedAlerts()[1]);
    }

    /**
     * Verifies getVisibleText().
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    public void getVisibleText() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html>\n"
            + "<head></head>\n"
            + "<body>\n"
            + "<form id='form1'>\n"
            + "  <input type='time' name='tester' id='tester' value='11:55' min='09:00' max='18:00'>\n"
            + "</form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(htmlContent);
        final String text = driver.findElement(By.id("tester")).getText();
        assertEquals(getExpectedAlerts()[0], text);

        if (driver instanceof HtmlUnitDriver) {
            final HtmlPage page = (HtmlPage) getEnclosedPage();
            assertEquals(getExpectedAlerts()[0], page.getBody().getVisibleText());
        }
    }

    /**
     * Verifies clear().
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"11:55", ""})
    public void clearInput() throws Exception {
        final String htmlContent = DOCTYPE_HTML
                + "<html>\n"
                + "<head></head>\n"
                + "<body>\n"
                + "<form id='form1'>\n"
                + "  <input type='time' name='tester' id='tester' value='11:55'>\n"
                + "</form>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(htmlContent);
        final WebElement element = driver.findElement(By.id("tester"));

        assertEquals(getExpectedAlerts()[0], element.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[0], element.getDomProperty("value"));

        element.clear();
        assertEquals(getExpectedAlerts()[0], element.getDomAttribute("value"));
        assertEquals(getExpectedAlerts()[1], element.getDomProperty("value"));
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
            + "  <input type='time' id='tester'>\n"
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true-false-true-true-true-true")
    public void minValidation() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('id1').checkValidity() + '-'\n"
            + "         + document.getElementById('id2').checkValidity() + '-'\n"
            + "         + document.getElementById('id3').checkValidity() + '-'\n"
            + "         + document.getElementById('id4').checkValidity() + '-'\n"
            + "         + document.getElementById('id5').checkValidity() + '-'\n"
            + "         + document.getElementById('id6').checkValidity());\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <input type='time' id='id1' min='09:00'>\n"
            + "  <input type='time' id='id2' min='09:00' value='08:00'>\n"
            + "  <input type='time' id='id3' min='09:00' value='09:00'>\n"
            + "  <input type='time' id='id4' min='09:00' value='10:00'>\n"
            + "  <input type='time' id='id5' value='09:00'>\n"
            + "  <input type='time' id='id6' min='foo' value='09:00'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true-true-true-false-true-true")
    public void maxValidation() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('id1').checkValidity() + '-'\n"
            + "         + document.getElementById('id2').checkValidity() + '-'\n"
            + "         + document.getElementById('id3').checkValidity() + '-'\n"
            + "         + document.getElementById('id4').checkValidity() + '-'\n"
            + "         + document.getElementById('id5').checkValidity() + '-'\n"
            + "         + document.getElementById('id6').checkValidity());\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <input type='time' id='id1' max='09:00'>\n"
            + "  <input type='time' id='id2' max='09:00' value='08:00'>\n"
            + "  <input type='time' id='id3' max='09:00' value='09:00'>\n"
            + "  <input type='time' id='id4' max='09:00' value='10:00'>\n"
            + "  <input type='time' id='id5' value='09:00'>\n"
            + "  <input type='time' id='id6' max='foo' value='09:00'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"12:15", "13:00", "23:59"})
    public void valueNoonAndAfternoon() throws Exception {
        value("12:15", "13:00", "23:59");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"09:30:20", "14:30:00", "14:30:15.5", "14:30:15.123"})
    public void valueWithSeconds() throws Exception {
        value("09:30:20", "14:30:00", "14:30:15.5", "14:30:15.123");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "", "", "", ""})
    public void valueInvalid() throws Exception {
        value("24:00", "14:60", "14:30:60", "14:30:15.1234", " 14:30 ");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "true", "true", "true", "false"})
    public void rangeAfternoon() throws Exception {
        range("min='09:00' max='18:00'", "08:59", "12:30", "14:30", "18:00", "18:01");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true", "true", "false", "false"})
    public void rangeSpansMidnight() throws Exception {
        range("min='21:00' max='06:00'", "21:00", "00:15", "06:00", "06:01", "14:30");
    }

    /**
     * A value before min.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true,false,false,false")
    public void validityRangeUnderflow() throws Exception {
        validity("min='09:00'", "08:59");
    }

    /**
     * A value after max.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false,true,false,false")
    public void validityRangeOverflow() throws Exception {
        validity("max='18:00'", "18:01");
    }

    /**
     * A value in the range.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false,false,false,true")
    public void validityInRange() throws Exception {
        validity("min='09:00' max='18:00'", "14:30");
    }

    /**
     * A reversed range (spans midnight); a value outside is suffering from an underflow and an overflow.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true,true,false,false", "false,false,false,true"})
    public void validityReversedRange() throws Exception {
        validity("min='21:00' max='06:00'", "14:30", "23:00");
    }

    /**
     * The default step is 60 seconds.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false,false,true,false", "false,false,false,true"})
    public void validityStepMismatchSeconds() throws Exception {
        validity("", "14:30:15", "14:31");
    }

    /**
     * The step check is disabled by 'any'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false,false,false,true")
    public void validityStepAny() throws Exception {
        validity("step='any'", "14:30:15.5");
    }

    /**
     * A step of one second.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false,false,false,true", "false,false,true,false"})
    public void validityStepOneSecond() throws Exception {
        validity("step='1'", "14:30:15", "14:30:15.5");
    }

    /**
     * The min attribute is the step base.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false,false,false,true", "false,false,true,false"})
    public void validityStepBaseMin() throws Exception {
        validity("min='09:00:30'", "09:01:30", "09:01");
    }

    /**
     * A step of 15 minutes.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false,false,true,false", "false,false,false,true"})
    public void validityStep15Minutes() throws Exception {
        validity("step='900'", "09:10", "09:15");
    }

    /**
     * An invalid step uses the default step (60 seconds).
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false,false,true,false")
    public void validityStepInvalid() throws Exception {
        validity("step='-5'", "14:30:15");
    }

    /**
     * The attributes min and max only accept a valid time string.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false,false,false,true")
    public void validityMinTwelveHour() throws Exception {
        validity("min='0900PM'", "14:30");
    }

    /**
     * The value attribute is the step base (if there is no min attribute).
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false,false,false,true")
    public void validityStepBaseValueAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var v = document.getElementById('i').validity;\n"
            + "    log([v.rangeUnderflow, v.rangeOverflow, v.stepMismatch, v.valid].join());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='i' type='time' value='14:30:15'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void validity(final String attributes, final String... values) throws Exception {
        final StringBuilder js = new StringBuilder();
        for (final String value : values) {
            js.append("    input.value = '").append(value).append("';\n")
                .append("    var v = input.validity;\n")
                .append("    log([v.rangeUnderflow, v.rangeOverflow, v.stepMismatch, v.valid].join());\n");
        }
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var input = document.getElementById('i');\n"
            + js
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='i' type='time' " + attributes + ">\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void value(final String... values) throws Exception {
        final StringBuilder inputs = new StringBuilder();
        for (final String value : values) {
            inputs.append("  <input type='time' value='").append(value).append("'>\n");
        }
        logInputs(inputs.toString(), "value");
    }

    private void range(final String attributes, final String... values) throws Exception {
        final StringBuilder inputs = new StringBuilder();
        for (final String value : values) {
            inputs.append("  <input type='time' ").append(attributes)
                    .append(" value='").append(value).append("'>\n");
        }
        logInputs(inputs.toString(), "checkValidity()");
    }

    private void logInputs(final String inputs, final String property) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    for (const input of document.getElementsByTagName('input')) {\n"
            + "      log(input." + property + ");\n"
            + "    }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + inputs
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "false", "true", "false", "true"})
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
                + "    <input type='time' id='o1'>\n"
                + "    <input type='time' id='o2' disabled>\n"
                + "    <input type='time' id='o3' hidden>\n"
                + "    <input type='time' id='o4' readonly>\n"
                + "    <input type='time' id='o5' style='display: none'>\n"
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
             "true"})
    public void validationEmpty() throws Exception {
        validation("<input type='time' id='e1'>\n", "");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false",
             "false-true-false-false-false-false-false-false-false-false-false",
             "true"})
    public void validationCustomValidity() throws Exception {
        validation("<input type='time' id='e1'>\n", "elem.setCustomValidity('Invalid');");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false",
             "false-true-false-false-false-false-false-false-false-false-false",
             "true"})
    public void validationBlankCustomValidity() throws Exception {
        validation("<input type='time' id='e1'>\n", "elem.setCustomValidity(' ');\n");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true",
             "false-false-false-false-false-false-false-false-false-true-false",
             "true"})
    public void validationResetCustomValidity() throws Exception {
        validation("<input type='time' id='e1'>\n",
                "elem.setCustomValidity('Invalid');elem.setCustomValidity('');");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false",
             "false-false-false-false-false-false-false-false-false-false-true",
             "true"})
    public void validationRequired() throws Exception {
        validation("<input type='time' id='e1' required>\n", "");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true",
             "false-false-false-false-false-false-false-false-false-true-false",
             "true"})
    public void validationRequiredValueSet() throws Exception {
        validation("<input type='time' id='e1' required>\n", "elem.value='10:00';");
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
}
