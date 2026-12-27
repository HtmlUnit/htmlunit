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
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * Tests for {@link HTMLButtonElement}.
 *
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 */
public class HTMLButtonElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "A", "a", "A", "a8", "8Afoo", "8", "@"})
    public void readWriteAccessKey() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='a1'>a1</button><button id='a2' accesskey='A'>a2</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"
            + "log(a1.accessKey);\n"
            + "log(a2.accessKey);\n"
            + "a1.accessKey = 'a';\n"
            + "a2.accessKey = 'A';\n"
            + "log(a1.accessKey);\n"
            + "log(a2.accessKey);\n"
            + "a1.accessKey = 'a8';\n"
            + "a2.accessKey = '8Afoo';\n"
            + "log(a1.accessKey);\n"
            + "log(a2.accessKey);\n"
            + "a1.accessKey = '8';\n"
            + "a2.accessKey = '@';\n"
            + "log(a1.accessKey);\n"
            + "log(a2.accessKey);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Tests setting the <tt>type</tt> property.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit", "button", "submit"})
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.createElement('button');\n"
            + "    log(b.type);\n"
            + "    try {\n"
            + "      b.type = 'button';\n"
            + "    } catch(e) { logEx(e) }\n"
            + "    log(b.type);\n"
            + "    b.removeAttribute('type');\n"
            + "    log(b.type);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit", "submit", "submit", "submit", "reset", "button", "submit"})
    public void getType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('myNone').type);\n"
            + "    log(document.getElementById('myEmpty').type);\n"
            + "    log(document.getElementById('mySubmit').type);\n"
            + "    log(document.getElementById('mySubmitTrim').type);\n"
            + "    log(document.getElementById('myReset').type);\n"
            + "    log(document.getElementById('myButton').type);\n"
            + "    log(document.getElementById('myUnknown').type);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <p>hello world</p>\n"
            + "  <form id='myForm' action='" + URL_SECOND + "'>\n"
            + "    <button id='myNone'></button>\n"
            + "    <button type='' id='myEmpty'></button>\n"
            + "    <button type='submit' id='mySubmit'></button>\n"
            + "    <button type=' Submit\t' id='mySubmitTrim'></button>\n"
            + "    <button type='reSet' id='myReset'></button>\n"
            + "    <button type='button' id='myButton'></button>\n"
            + "    <button type='unknown' id='myUnknown'></button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"myFormId", "null", "null", "null", "null", "myFormId", "null", "myForm2Id", "myForm2Id"})
    public void getForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function show(id) {\n"
            + "    elem = document.getElementById(id);\n"
            + "    if (elem.form) {\n"
            + "      log(elem.form.id);\n"
            + "    } else {\n"
            + "      log(elem.form);\n"
            + "    }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    show('myNone');\n"
            + "    show('myEmptyInside');\n"
            + "    show('myEmptyOutside');\n"
            + "    show('myFormTrim');\n"
            + "    show('myFormCase');\n"
            + "    show('myOutside');\n"
            + "    show('myUnknown');\n"
            + "    show('myFormOther');\n"
            + "    show('myFormOtherOutside');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <p>hello world</p>\n"
            + "  <form id='myFormId' action='" + URL_SECOND + "'>\n"
            + "    <button id='myNone'></button>\n"
            + "    <button form='' id='myEmptyInside'></button>\n"
            + "    <button form='myFormId' id='myForm'></button>\n"
            + "    <button form=' myFormId\t' id='myFormTrim'></button>\n"
            + "    <button form='myformid' id='myFormCase'></button>\n"
            + "    <button form='unknown' id='myUnknown'></button>\n"
            + "    <button form='myForm2Id' id='myFormOther'></button>\n"
            + "  </form>\n"
            + "  <form id='myForm2Id' action='" + URL_SECOND + "'>\n"
            + "  </form>\n"
            + "  <button form='myFormId' id='myOutside'></button>\n"
            + "  <button form='' id='myEmptyOutside'></button>\n"
            + "  <button form='myForm2Id' id='myFormOtherOutside'></button>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"test", "4", "42", "2", "[object HTMLButtonElement]", "26"})
    public void getAttributeAndSetValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var t = document.getElementById('t');\n"
            + "        t.value = 'test';\n"
            + "        log(t.value);\n"
            + "        if (t.value != null)\n"
            + "          log(t.value.length);\n"

            + "        t.value = 42;\n"
            + "        log(t.value);\n"
            + "        if (t.value != null)\n"
            + "          log(t.value.length);\n"

            + "        t.value = document.getElementById('t');\n"
            + "        log(t.value);\n"
            + "        if (t.value != null)\n"
            + "          log(t.value.length);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <button id='t'>abc</button>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"null", "4", "null", "4"})
    public void getAttributeAndSetValueNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var t = document.getElementById('t');\n"
            + "        t.value = 'null';\n"
            + "        log(t.value);\n"
            + "        if (t.value != null)\n"
            + "          log(t.value.length);\n"

            + "        t.value = null;\n"
            + "        log(t.value);\n"
            + "        if (t.value != null)\n"
            + "          log(t.value.length);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <button id='t'>abc</button>\n"
            + "  </body>\n"
            + "</html>";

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
            + "  <button id='e1'>e 1</button><br>\n"
            + "  <label>something <label> click here <button id='e2'>e 2</button></label></label><br>\n"
            + "  <label for='e3'> and here</label>\n"
            + "  <button id='e3'>e 3</button><br>\n"
            + "  <label id='l4' for='e4'> what about</label>\n"
            + "  <label> this<button id='e4'>e 4</button></label><br>\n"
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
            + "    <button id='a'>button</button><br>\n"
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
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("mouse over [btn]")
    public void mouseOver() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function dumpEvent(event) {\n"
            + "      // target\n"
            + "      var eTarget;\n"
            + "      if (event.target) {\n"
            + "        eTarget = event.target;\n"
            + "      } else if (event.srcElement) {\n"
            + "        eTarget = event.srcElement;\n"
            + "      }\n"
            + "      // defeat Safari bug\n"
            + "      if (eTarget.nodeType == 3) {\n"
            + "        eTarget = eTarget.parentNode;\n"
            + "      }\n"
            + "      var msg = 'mouse over';\n"
            + "      if (eTarget.name) {\n"
            + "        msg = msg + ' [' + eTarget.name + ']';\n"
            + "      } else {\n"
            + "        msg = msg + ' [' + eTarget.id + ']';\n"
            + "      }\n"
            + "      log(msg);\n"
            + "    }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "<body>\n"
            + "  <form id='form1'>\n"
            + "    <button id='btn' onmouseover='dumpEvent(event);'>button</button><br>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);

        final Actions actions = new Actions(driver);
        actions.moveToElement(driver.findElement(By.id("btn")));
        actions.perform();

        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("Test:mouse over [disabledBtn]")
    public void mouseOverDiabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <title>Test:</title>\n"
            + "    <script>\n"
            + "    function dumpEvent(event) {\n"
            + "      // target\n"
            + "      var eTarget;\n"
            + "      if (event.target) {\n"
            + "        eTarget = event.target;\n"
            + "      } else if (event.srcElement) {\n"
            + "        eTarget = event.srcElement;\n"
            + "      }\n"
            + "      // defeat Safari bug\n"
            + "      if (eTarget.nodeType == 3) {\n"
            + "        eTarget = eTarget.parentNode;\n"
            + "      }\n"
            + "      var msg = 'mouse over';\n"
            + "      if (eTarget.name) {\n"
            + "        msg = msg + ' [' + eTarget.name + ']';\n"
            + "      } else {\n"
            + "        msg = msg + ' [' + eTarget.id + ']';\n"
            + "      }\n"
            + "      document.title += msg;\n"
            + "    }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "<body>\n"
            + "  <form id='form1'>\n"
            + "    <button id='disabledBtn' onmouseover='dumpEvent(event);' disabled>disabled button</button><br>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);

        final Actions actions = new Actions(driver);
        actions.moveToElement(driver.findElement(By.id("disabledBtn")));
        actions.perform();

        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "true", "false"})
    public void formNoValidate() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.createElement('button');\n"
            + "    log(b.formNoValidate);\n"

            + "    b.formNoValidate = '';\n"
            + "    log(b.formNoValidate);\n"

            + "    b.formNoValidate = 'yes';\n"
            + "    log(b.formNoValidate);\n"

            + "    b.removeAttribute('formNoValidate');\n"
            + "    log(b.formNoValidate);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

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
                + "    <button id='i1'>button</button>"
                + "    <button id='i2' disabled></button>"
                + "    <button id='i3' hidden></button>"
                + "    <button id='i4' readonly></button>"
                + "    <button id='i5' style='display: none'></button>"
                + "  </form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A button with type='button' is barred from constraint validation
     * (per willValidate() already returning false for it) -- so setting a custom
     * validity message on it must NOT make checkValidity()/validity.valid report
     * it as invalid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "false", "true"})
    public void setCustomValidityWithTypeButton_notInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.willValidate);\n"
            + "    log(b.validity.customError);\n"
            + "    log(b.validity.valid);\n"
            + "    log(b.checkValidity());\n"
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
     * Same as above, but for type='reset'.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "false", "true"})
    public void setCustomValidityWithTypeReset_notInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.willValidate);\n"
            + "    log(b.validity.customError);\n"
            + "    log(b.validity.valid);\n"
            + "    log(b.checkValidity());\n"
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
     * Baseline/contrast case: a default (type='submit') button DOES participate
     * in constraint validation, so a custom validity message must correctly make
     * it invalid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "false", "false"})
    public void setCustomValidityWithTypeSubmit_isInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.willValidate);\n"
            + "    log(b.validity.customError);\n"
            + "    log(b.validity.valid);\n"
            + "    log(b.checkValidity());\n"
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
     * Clearing a previously-set custom validity message (empty string) must
     * restore validity for a type='submit' button.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "true"})
    public void clearCustomValidity_restoresValid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.validity.valid);\n"
            + "    b.setCustomValidity('');\n"
            + "    log(b.validity.customError);\n"
            + "    log(b.validity.valid);\n"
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
     * Baseline checkValidity()/validity.valid without any custom validity set at
     * all.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true"})
    public void checkValidityWithoutCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('submitBtn').checkValidity());\n"
            + "    log(document.getElementById('resetBtn').checkValidity());\n"
            + "    log(document.getElementById('buttonBtn').checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='submitBtn' type='submit'>s</button>\n"
            + "    <button id='resetBtn' type='reset'>r</button>\n"
            + "    <button id='buttonBtn' type='button'>b</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "false", "false", "true", "true",
             "true", "true", "true", "true", "true", "true",
             "true", "true", "true", "true", "true", "true"})
    public void checkValidityDisabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    testButton(document.getElementById('submitBtn'));\n"
            + "    testButton(document.getElementById('resetBtn'));\n"
            + "    testButton(document.getElementById('buttonBtn'));\n"
            + "  }\n"

            + "  function testButton(b) {\n"
            + "    log(b.checkValidity());\n"
            + "    log(b.reportValidity());\n"

            + "    b.setCustomValidity('some error');\n"
            + "    log(b.checkValidity());\n"
            + "    log(b.reportValidity());\n"

            + "    b.disabled = true;\n"
            + "    log(b.checkValidity());\n"
            + "    log(b.reportValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <button id='submitBtn' type='submit'>s</button>\n"
            + "    <button id='resetBtn' type='reset'>r</button>\n"
            + "    <button id='buttonBtn' type='button'>b</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The reportValidity() returns the same boolean as checkValidity() for
     * a button with a custom validity message set.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void reportValidityMatchesCheckValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.checkValidity());\n"
            + "    log(b.reportValidity());\n"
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
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§?")
    @HtmlUnitNYI(CHROME = "§§URL§§",
            EDGE = "§§URL§§",
            FF = "§§URL§§",
            FF_ESR = "§§URL§§")
    public void clickSubmitButtonSubmitsForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <form id='form1' action='" + URL_SECOND + "'>\n"
            + "    <button id='btn' type='submit'>submit</button>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("btn")).click();

        sleepRealBrowser(DEFAULT_WAIT_TIME.toMillis() / 100);

        expandExpectedAlertsVariables(URL_SECOND);
        assertEquals(getExpectedAlerts()[0], driver.getCurrentUrl());
    }

    /**
     * A type='reset' button click should reset the form's fields without
     * navigating away.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("original")
    public void clickResetButtonResetsForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <form id='form1'>\n"
            + "    <input id='text1' value='original'>\n"
            + "    <button id='btn' type='reset'>reset</button>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement text1 = driver.findElement(By.id("text1"));
        text1.click();
        text1.sendKeys("-changed");

        driver.findElement(By.id("btn")).click();

        assertEquals(getExpectedAlerts()[0], text1.getDomProperty("value"));
    }

    /**
     * A type='button' click must neither submit nor reset the form.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§", "original-changed"})
    public void clickPlainButtonDoesNotSubmitOrReset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <form id='form1' action='" + URL_SECOND + "'>\n"
            + "    <input id='text1' value='original'>\n"
            + "    <button id='btn' type='button'>plain</button>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement text1 = driver.findElement(By.id("text1"));
        text1.click();
        text1.sendKeys("-changed");

        driver.findElement(By.id("btn")).click();

        expandExpectedAlertsVariables(URL_FIRST);
        assertEquals(getExpectedAlerts()[0], driver.getCurrentUrl());
        assertEquals(getExpectedAlerts()[1], text1.getDomProperty("value"));
    }

    /**
     * Clicking a disabled submit button must not submit the form.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void clickDisabledSubmitButtonDoesNotSubmit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <form id='form1' action='" + URL_SECOND + "'>\n"
            + "    <button id='btn' type='submit' disabled>submit</button>\n"
            + "  </form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("btn")).click();

        expandExpectedAlertsVariables(URL_FIRST);
        assertEquals(getExpectedAlerts()[0], driver.getCurrentUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void disabledFieldsetPropagatesToButton() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('b').disabled);\n"
            + "    log(document.getElementById('b').willValidate);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <fieldset disabled>\n"
            + "      <button id='b' type='submit'>btn</button>\n"
            + "    </fieldset>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The form.reset() with a button present must be a silent no-op for the button
     * itself (HtmlButton.reset() is documented as intentionally doing nothing).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void formResetDoesNotAffectButton() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    var valueBefore = b.value;\n"
            + "    document.getElementById('form1').reset();\n"
            + "    log(valueBefore === b.value);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='form1'>\n"
            + "    <button id='b' value='original'>btn</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Button has no 'required' concept, so this uses setCustomValidity() to
     * force an invalid state instead.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"invalid fired", "false"})
    public void buttonCheckValidityFiresInvalidEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.addEventListener('invalid', function() { log('invalid fired'); });\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.checkValidity());\n"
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
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void buttonCheckValidityDoesNotFireInvalidWhenActuallyValid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.addEventListener('invalid', function() { log('unexpected invalid fired'); });\n"
            + "    log(b.checkValidity());\n"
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
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void buttonCheckValidityDoesNotFireInvalidOnDisabledControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.addEventListener('invalid', function() { log('unexpected invalid fired'); });\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.checkValidity());\n"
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
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"invalid fired", "false"})
    public void buttonReportValidityFiresInvalidEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.addEventListener('invalid', function() { log('invalid fired'); });\n"
            + "    b.setCustomValidity('some error');\n"
            + "    log(b.reportValidity());\n"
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
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"formTarget: [][][aBc][ x ]", "[new][][null][undefined][7]"})
    public void stringProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['formTarget', 'formtarget']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('button');\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'aBc', ' x '].forEach(v => { e.setAttribute(p[1], v); res.push(e[p[0]]); });\n"
            + "      log(p[0] + ': ' + res.map(v => '[' + v + ']').join(''));\n"
            + "\n"
            + "      res = [];\n"
            + "      ['new', '', null, undefined, 7].forEach(v => {\n"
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
    @Alerts(DEFAULT = {"formEnctype: [][application/x-www-form-urlencoded][application/x-www-form-urlencoded]",
                          "application/x-www-form-urlencoded", "multipart/form-data", "text/plain", "New", "null",
                          "formMethod: [][get][get]", "get", "post", "dialog", "New", "null",
                          "popoverTargetAction: [toggle][toggle][toggle]", "toggle", "show", "hide", "New", "null",
                          "command: [][][]", "toggle-popover", "show-popover", "hide-popover", "close",
                          "request-close", "show-modal", "--CUSTOM", "", "New", "null"},
            FF = {"formEnctype: [][application/x-www-form-urlencoded][application/x-www-form-urlencoded]",
                  "application/x-www-form-urlencoded", "multipart/form-data", "text/plain", "New",
                  "null", "formMethod: [][get][get]", "get", "post", "dialog", "New", "null",
                  "popoverTargetAction: [][toggle][toggle]", "toggle", "show", "hide", "New", "null",
                  "command: [][][]", "toggle-popover", "show-popover", "hide-popover", "close", "request-close",
                  "show-modal", "--CUSTOM", "", "New", "null"},
            FF_ESR = {"formEnctype: [][application/x-www-form-urlencoded][application/x-www-form-urlencoded]",
                      "application/x-www-form-urlencoded", "multipart/form-data", "text/plain", "New",
                      "null", "formMethod: [][get][get]", "get", "post", "dialog", "New", "null",
                      "popoverTargetAction: [][toggle][toggle]", "toggle", "show", "hide", "New", "null",
                      "command: [][][]", "toggle-popover", "show-popover", "hide-popover", "close", "request-close",
                      "show-modal", "--CUSTOM", "", "New", "null"})
    public void keywordProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('button');\n"
            + "    [['formEnctype', 'application/x-www-form-urlencoded', 'multipart/form-data', 'text/plain'],\n"
            + "      ['formMethod', 'get', 'post', 'dialog'],\n"
            + "      ['popoverTargetAction', 'toggle', 'show', 'hide'],\n"
            + "      ['command', 'toggle-popover', 'show-popover', 'hide-popover', 'close', 'request-close',\n"
            + "          'show-modal', '--custom', '-x']]\n"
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
    @Alerts({"formAction: [~/][~/][~/rel.html][~/x][https://htmlunit.org/b][~/?q]",
                "new.html ~/new.html", "http://a:b:c/"})
    public void urlProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    ['formAction'].forEach(p => {\n"
            + "      var e = document.createElement('button');\n"
            + "      var res = [e[p]];\n"
            + "      ['', 'rel.html', ' /x ', 'https://htmlunit.org/b', '?q'].forEach(v => {\n"
            + "        e.setAttribute(p, v);\n"
            + "        res.push(e[p]);\n"
            + "      });\n"
            + "      log(p + ': ' + res.map(v => '[' + String(v).replace(location.origin, '~') + ']').join(''));\n"
            + "      e[p] = 'new.html';\n"
            + "      log(e.getAttribute(p) + ' ' + e[p].replace(location.origin, '~'));\n"
            + "      e[p] = 'http://a:b:c/';\n"
            + "      log(e[p]);\n"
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
    @Alerts({"true", "true", "http://htmlunit.org/base/x"})
    public void formActionBase() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.head.innerHTML += '<base href=\"http://htmlunit.org/base/\">';\n"
            + "    var b = document.createElement('button');\n"
            + "    log(b.formAction === location.href);\n"
            + "    b.formAction = '';\n"
            + "    log(b.formAction === location.href);\n"
            + "    b.formAction = 'x';\n"
            + "    log(b.formAction);\n"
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
    @Alerts({"x", "a beforetoggle closed>open", "x", "a beforetoggle open>closed", "s",
                "a beforetoggle closed>open", "s", "d", "a beforetoggle open>closed", "d", "q",
                "a beforetoggle closed>open", "t", "a toggle closed>open"})
    public void popoverTarget() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function init() {\n"
            + "    document.querySelectorAll('[popover]').forEach(e => {\n"
            + "      ['beforetoggle', 'toggle'].forEach(t => e.addEventListener(t,\n"
            + "          ev => log(e.id + ' ' + t + ' ' + ev.oldState + '>' + ev.newState)));\n"
            + "    });\n"
            + "  }\n"
            + "  function state(...ids) {\n"
            + "    log(ids.map(i => i + ' ' + document.getElementById(i).matches(':popover-open')\n"
            + "          + ' ' + getComputedStyle(document.getElementById(i)).display).join(', '));\n"
            + "  }\n"
            + "  function test() {\n"
            + "    init();\n"
            + "    ['x', 'x', 's', 's', 'd', 'd', 'q', 't'].forEach(i => {\n"
            + "      log(i);\n"
            + "      document.getElementById(i).click();\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <button id='x' popovertarget='a'>x</button>\n"
            + "  <button id='s' popovertarget='a' popovertargetaction='show'>s</button>\n"
            + "  <button id='d' popovertarget='a' popovertargetaction='hide'>d</button>\n"
            + "  <input id='q' type='button' popovertarget='a'>\n"
            + "  <input id='t' popovertarget='a'>\n"
            + "  <div id='a' popover>a</div>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a beforetoggle closed>open", "source x", "a toggle closed>open", "source x"},
            FF_ESR = {"a beforetoggle closed>open", "source undefined", "a toggle closed>open",
                "source undefined"})
    public void popoverTargetSource() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function init() {\n"
            + "    document.querySelectorAll('[popover]').forEach(e => {\n"
            + "      ['beforetoggle', 'toggle'].forEach(t => e.addEventListener(t,\n"
            + "          ev => log(e.id + ' ' + t + ' ' + ev.oldState + '>' + ev.newState)));\n"
            + "    });\n"
            + "  }\n"
            + "  function state(...ids) {\n"
            + "    log(ids.map(i => i + ' ' + document.getElementById(i).matches(':popover-open')\n"
            + "          + ' ' + getComputedStyle(document.getElementById(i)).display).join(', '));\n"
            + "  }\n"
            + "  function test() {\n"
            + "    init();\n"
            + "    document.getElementById('a').addEventListener('toggle', e => log('source ' + e.source?.id));\n"
            + "    document.getElementById('a').addEventListener('beforetoggle', e => log('source ' + e.source?.id));\n"
            + "    document.getElementById('x').click();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <button id='x' popovertarget='a'>x</button>\n"
            + "  <button id='s' popovertarget='a' popovertargetaction='show'>s</button>\n"
            + "  <button id='d' popovertarget='a' popovertargetaction='hide'>d</button>\n"
            + "  <input id='q' type='button' popovertarget='a'>\n"
            + "  <input id='t' popovertarget='a'>\n"
            + "  <div id='a' popover>a</div>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a false none")
    public void popoverTargetPrevented() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function init() {\n"
            + "    document.querySelectorAll('[popover]').forEach(e => {\n"
            + "      ['beforetoggle', 'toggle'].forEach(t => e.addEventListener(t,\n"
            + "          ev => log(e.id + ' ' + t + ' ' + ev.oldState + '>' + ev.newState)));\n"
            + "    });\n"
            + "  }\n"
            + "  function state(...ids) {\n"
            + "    log(ids.map(i => i + ' ' + document.getElementById(i).matches(':popover-open')\n"
            + "          + ' ' + getComputedStyle(document.getElementById(i)).display).join(', '));\n"
            + "  }\n"
            + "  function test() {\n"
            + "    init();\n"
            + "    document.getElementById('x').addEventListener('click', e => e.preventDefault());\n"
            + "    document.getElementById('x').click();\n"
            + "    document.getElementById('s').disabled = true;\n"
            + "    document.getElementById('s').click();\n"
            + "    state('a');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <button id='x' popovertarget='a'>x</button>\n"
            + "  <button id='s' popovertarget='a' popovertargetaction='show'>s</button>\n"
            + "  <button id='d' popovertarget='a' popovertargetaction='hide'>d</button>\n"
            + "  <input id='q' type='button' popovertarget='a'>\n"
            + "  <input id='t' popovertarget='a'>\n"
            + "  <div id='a' popover>a</div>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit", "a false none", "a beforetoggle closed>open", "a true block",
                "a toggle closed>open"})
    public void popoverTargetInForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function init() {\n"
            + "    document.querySelectorAll('[popover]').forEach(e => {\n"
            + "      ['beforetoggle', 'toggle'].forEach(t => e.addEventListener(t,\n"
            + "          ev => log(e.id + ' ' + t + ' ' + ev.oldState + '>' + ev.newState)));\n"
            + "    });\n"
            + "  }\n"
            + "  function state(...ids) {\n"
            + "    log(ids.map(i => i + ' ' + document.getElementById(i).matches(':popover-open')\n"
            + "          + ' ' + getComputedStyle(document.getElementById(i)).display).join(', '));\n"
            + "  }\n"
            + "  function test() {\n"
            + "    init();\n"
            + "    document.getElementById('x').click();\n"
            + "    state('a');\n"
            + "    document.getElementById('y').click();\n"
            + "    state('a');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form onsubmit='log(\"submit\"); return false'>\n"
            + "    <button id='x' popovertarget='a'>x</button>\n"
            + "    <button id='y' popovertarget='a' type='button'>y</button>\n"
            + "  </form>\n"
            + "  <div id='a' popover>a</div>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a beforetoggle closed>open", "b beforetoggle closed>open", "a true block, b true block",
                "a toggle closed>open", "b toggle closed>open"})
    public void popoverTargetNested() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function init() {\n"
            + "    document.querySelectorAll('[popover]').forEach(e => {\n"
            + "      ['beforetoggle', 'toggle'].forEach(t => e.addEventListener(t,\n"
            + "          ev => log(e.id + ' ' + t + ' ' + ev.oldState + '>' + ev.newState)));\n"
            + "    });\n"
            + "  }\n"
            + "  function state(...ids) {\n"
            + "    log(ids.map(i => i + ' ' + document.getElementById(i).matches(':popover-open')\n"
            + "          + ' ' + getComputedStyle(document.getElementById(i)).display).join(', '));\n"
            + "  }\n"
            + "  function test() {\n"
            + "    init();\n"
            + "    document.getElementById('x').click();\n"
            + "    document.getElementById('y').click();\n"
            + "    state('a', 'b');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <button id='x' popovertarget='a'>x</button>\n"
            + "  <div id='a' popover>a<button id='y' popovertarget='b'>y</button></div>\n"
            + "  <div id='b' popover>b</div>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "a", "a", "null false", "a []", "true", "TypeError", "null"})
    public void popoverTargetElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var x = document.getElementById('x');\n"
            + "    log(x.popoverTargetElement.id);\n"
            + "    log(document.getElementById('q').popoverTargetElement.id);\n"
            + "    log(document.getElementById('t').popoverTargetElement.id);\n"
            + "    x.popoverTargetElement = null;\n"
            + "    log(x.popoverTargetElement + ' ' + x.hasAttribute('popovertarget'));\n"
            + "    x.popoverTargetElement = document.getElementById('a');\n"
            + "    log(x.popoverTargetElement.id + ' [' + x.getAttribute('popovertarget') + ']');\n"
            + "    x.click();\n"
            + "    log(document.getElementById('a').matches(':popover-open'));\n"
            + "    try { x.popoverTargetElement = 'a'; log('ok'); } catch(e) { logEx(e) }\n"
            + "    x.setAttribute('popovertarget', 'unknown');\n"
            + "    log(x.popoverTargetElement);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <button id='x' popovertarget='a'>x</button>\n"
            + "  <button id='s' popovertarget='a' popovertargetaction='show'>s</button>\n"
            + "  <button id='d' popovertarget='a' popovertargetaction='hide'>d</button>\n"
            + "  <input id='q' type='button' popovertarget='a'>\n"
            + "  <input id='t' popovertarget='a'>\n"
            + "  <div id='a' popover>a</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
