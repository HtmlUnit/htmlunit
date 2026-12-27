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
 * Tests for the constraint validation of radio button groups and of controls inside of a {@code datalist}.
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/form-control-infrastructure.html#constraints">
 *     HTML Standard - Constraints</a>
 *
 * @author Ronald Brill
 */
public class ConstraintValidationTest extends WebDriverTestCase {

    /**
     * One radio button of the group is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a,b,c]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valueMissing :invalid message",
             "c willValidate valueMissing :invalid message"})
    public void radioRequiredFirst() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=radio id=b name=r>"
                + "<input type=radio id=c name=r>"
                + "</form>",
                "");
    }

    /**
     * The last radio button of the group is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a,b]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valueMissing :invalid message"})
    public void radioRequiredLast() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r>"
                + "<input type=radio id=b name=r required>"
                + "</form>",
                "");
    }

    /**
     * One radio button of the group is checked.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b willValidate valid checkValidity :valid"})
    public void radioChecked() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=radio id=b name=r checked>"
                + "</form>",
                "");
    }

    /**
     * A radio button with another name is not part of the group.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valid checkValidity :valid"})
    public void radioDifferentName() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=radio id=b name=s>"
                + "</form>",
                "");
    }

    /**
     * The name of the group is case sensitive.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valid checkValidity :valid"})
    public void radioDifferentCase() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=radio id=b name=R>"
                + "</form>",
                "");
    }

    /**
     * Radio buttons without a name are not part of a group.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b willValidate valid checkValidity :valid"})
    public void radioWithoutName() throws Exception {
        test("<form>"
                + "<input type=radio id=a required>"
                + "<input type=radio id=b>"
                + "</form>",
                "");
    }

    /**
     * Radio buttons with an empty name are not part of a group.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b willValidate valid checkValidity :valid"})
    public void radioEmptyName() throws Exception {
        test("<form>"
                + "<input type=radio id=a name='' required>"
                + "<input type=radio id=b name=''>"
                + "</form>",
                "");
    }

    /**
     * The required radio button is disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [b]",
             "a valueMissing checkValidity",
             "b willValidate valueMissing :invalid message"})
    public void radioRequiredDisabled() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required disabled>"
                + "<input type=radio id=b name=r>"
                + "</form>",
                "");
    }

    /**
     * The other radio button is disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message",
             "b valueMissing checkValidity"})
    public void radioOtherDisabled() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=radio id=b name=r disabled>"
                + "</form>",
                "");
    }

    /**
     * The checked radio button is disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b valid checkValidity"})
    public void radioDisabledChecked() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=radio id=b name=r disabled checked>"
                + "</form>",
                "");
    }

    /**
     * The required radio button is inside a disabled fieldset.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message",
             "b valueMissing checkValidity"})
    public void radioFieldsetDisabled() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r>"
                + "<fieldset disabled>"
                + "<input type=radio id=b name=r required></fieldset>"
                + "</form>",
                "");
    }

    /**
     * The radio buttons of different forms are different groups.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valid checkValidity :valid"})
    public void radioTwoFormsChecked() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "</form>"
                + "<form>"
                + "<input type=radio id=b name=r checked>"
                + "</form>",
                "");
    }

    /**
     * The radio buttons of different forms are different groups.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b willValidate valueMissing :invalid message"})
    public void radioTwoFormsRequired() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r>"
                + "</form>"
                + "<form>"
                + "<input type=radio id=b name=r required>"
                + "</form>",
                "");
    }

    /**
     * The radio buttons outside of the form are another group.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b willValidate valueMissing :invalid message",
             "c willValidate valueMissing :invalid message"})
    public void radioOutsideOfForm() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r>"
                + "</form>"
                + "<input type=radio id=b name=r required>"
                + "<input type=radio id=c name=r>",
                "");
    }

    /**
     * The radio buttons outside of the form are another group.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valid checkValidity :valid"})
    public void radioOutsideOfFormChecked() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "</form>"
                + "<input type=radio id=b name=r checked>",
                "");
    }

    /**
     * The form attribute assigns the radio button to the form.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a,b]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valueMissing :invalid message"})
    public void radioFormAttribute() throws Exception {
        test("<form id=f>"
                + "<input type=radio id=a name=r>"
                + "</form>"
                + "<input type=radio id=b name=r required form=f>",
                "");
    }

    /**
     * The form attribute assigns the radio button to the form.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b willValidate valid checkValidity :valid"})
    public void radioFormAttributeChecked() throws Exception {
        test("<form id=f>"
                + "<input type=radio id=a name=r required>"
                + "</form>"
                + "<input type=radio id=b name=r checked form=f>",
                "");
    }

    /**
     * A checkbox with the same name is not part of the group.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valid checkValidity :valid"})
    public void radioCheckboxWithSameName() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=checkbox id=b name=r>"
                + "</form>",
                "");
    }

    /**
     * A checkbox with the same name is not part of the group.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [b]",
             "a willValidate valid checkValidity :valid",
             "b willValidate valueMissing :invalid message"})
    public void radioCheckboxRequired() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r>"
                + "<input type=checkbox id=b name=r required>"
                + "</form>",
                "");
    }

    /**
     * The required radio button is readonly.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [b]",
             "a valueMissing checkValidity",
             "b willValidate valueMissing :invalid message"})
    public void radioReadonly() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required readonly>"
                + "<input type=radio id=b name=r>"
                + "</form>",
                "");
    }

    /**
     * The property required is set.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a,b]",
             "a willValidate valueMissing :invalid message",
             "b willValidate valueMissing :invalid message"})
    public void radioRequiredSetByScript() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r>"
                + "<input type=radio id=b name=r>"
                + "</form>",
                "document.getElementById('a').required=true");
    }

    /**
     * The property required is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b willValidate valid checkValidity :valid"})
    public void radioRequiredRemovedByScript() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=radio id=b name=r>"
                + "</form>",
                "document.getElementById('a').required=false");
    }

    /**
     * The radio button is checked by a script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a willValidate valid checkValidity :valid",
             "b willValidate valid checkValidity :valid"})
    public void radioCheckedByScript() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r required>"
                + "<input type=radio id=b name=r>"
                + "</form>",
                "document.getElementById('b').checked=true");
    }

    /**
     * The type of the required input is changed to radio.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"form false [a,b]",
                       "a willValidate valueMissing :invalid message",
                       "b willValidate valueMissing :invalid message"},
            FF = {"form true []", "a willValidate valid checkValidity :valid",
                  "b willValidate valid checkValidity :valid"},
            FF_ESR = {"form true []", "a willValidate valid checkValidity :valid",
                      "b willValidate valid checkValidity :valid"})
    @HtmlUnitNYI(FF = {"form false [a,b]",
                       "a willValidate valueMissing :invalid message",
                       "b willValidate valueMissing :invalid message"},
            FF_ESR = {"form false [a,b]",
                      "a willValidate valueMissing :invalid message",
                      "b willValidate valueMissing :invalid message"})
    public void radioTypeChangedByScript() throws Exception {
        test("<form>"
                + "<input id=a name=r required>"
                + "<input type=radio id=b name=r>"
                + "</form>",
                "document.getElementById('a').type='radio'");
    }

    /**
     * The required radio button is inside a datalist.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message",
             "b valueMissing checkValidity"})
    public void radioRequiredInsideDatalist() throws Exception {
        test("<form>"
                + "<input type=radio id=a name=r>"
                + "<datalist>"
                + "<input type=radio id=b name=r required>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valueMissing checkValidity"})
    public void datalistInput() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<input id=a required>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valueMissing checkValidity"})
    public void datalistTextArea() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<textarea id=a required></textarea>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valueMissing checkValidity"})
    public void datalistSelect() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<select id=a required><option value=''>x</option></select>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a checkValidity"})
    public void datalistButton() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<button id=a>x</button>"
                + "</datalist>"
                + "</form>",
                "document.getElementById('a').setCustomValidity('x')");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valueMissing checkValidity"})
    public void datalistNested() throws Exception {
        test("<form>"
                + "<datalist><div><p>"
                + "<input id=a required></p></div>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valueMissing checkValidity"})
    public void datalistRadio() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<input type=radio id=a name=r required>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valueMissing checkValidity"})
    public void datalistCheckbox() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<input type=checkbox id=a required>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a checkValidity"})
    public void datalistSubmit() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<input type=submit id=a>"
                + "</datalist>"
                + "</form>",
                "document.getElementById('a').setCustomValidity('x')");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valid checkValidity"})
    public void datalistOutput() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<output id=a></output>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valueMissing checkValidity"})
    public void datalistInputMovedInside() throws Exception {
        test("<form>"
                + "<datalist id=d>"
                + "</datalist>"
                + "<input id=a required>"
                + "</form>",
                "document.getElementById('d').appendChild(document.getElementById('a'))");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form false [a]",
             "a willValidate valueMissing :invalid message"})
    public void datalistInputMovedOutside() throws Exception {
        test("<form id=f>"
                + "<datalist id=d>"
                + "<input id=a required>"
                + "</datalist>"
                + "</form>",
                "document.getElementById('f').appendChild(document.getElementById('a'))");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a checkValidity"})
    public void datalistTypeMismatch() throws Exception {
        test("<form>"
                + "<datalist>"
                + "<input id=a type=email value=x>"
                + "</datalist>"
                + "</form>",
                "");
    }

    /**
     * Controls inside of a datalist are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form true []",
             "a valueMissing checkValidity"})
    public void datalistContainsForm() throws Exception {
        test("<datalist>"
                + "<form>"
                + "<input id=a required>"
                + "</form>"
                + "</datalist>",
                "");
    }

    /**
     * The state of the form itself depends only on the controls that are validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true false true", "true false true", "true false true", "false true false", "true false true"})
    public void formPseudoClasses() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<form><input disabled required></form>\n"
            + "<form><input readonly required></form>\n"
            + "<form><datalist><input required></datalist></form>\n"
            + "<form><input required></form>\n"
            + "<form><fieldset disabled><input required></fieldset></form>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  for (var i = 0; i < document.forms.length; i++) {\n"
            + "    var form = document.forms[i];\n"
            + "    log(form.matches(':valid') + ' ' + form.matches(':invalid') + ' ' + form.checkValidity());\n"
            + "  }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Radio buttons that are not part of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"no parent: true false", "div: true true", "form: true true", "checked: false false"})
    public void radioDetached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function radio(required, checked) {\n"
            + "    var input = document.createElement('input');\n"
            + "    input.type = 'radio';\n"
            + "    input.name = 'r';\n"
            + "    input.required = required;\n"
            + "    input.checked = checked;\n"
            + "    return input;\n"
            + "  }\n"
            + "  function check(name, parent, checked) {\n"
            + "    var a = radio(true, false);\n"
            + "    var b = radio(false, checked);\n"
            + "    if (parent) {\n"
            + "      parent.appendChild(a);\n"
            + "      parent.appendChild(b);\n"
            + "    }\n"
            + "    log(name + ': ' + a.validity.valueMissing + ' ' + b.validity.valueMissing);\n"
            + "  }\n"
            + "  check('no parent', null, false);\n"
            + "  check('div', document.createElement('div'), false);\n"
            + "  check('form', document.createElement('form'), false);\n"
            + "  check('checked', document.createElement('form'), true);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Logs the result of {@code form.checkValidity()} together with the targets of the {@code invalid} events and
     * then the state of all controls.
     *
     * @param content the html code
     * @param script the script to execute before the check
     * @throws Exception if the test fails
     */
    private void test(final String content, final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + content + "\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + script + "\n"
            + "  var events = [];\n"
            + "  document.addEventListener('invalid', function(e) { events.push(e.target.id); }, true);\n"
            + "  var valid = document.querySelector('form').checkValidity();\n"
            + "  log('form ' + valid + ' [' + events.join() + ']');\n"
            + "  var controls = document.querySelectorAll('input, select, textarea, button, output');\n"
            + "  for (var i = 0; i < controls.length; i++) {\n"
            + "    var control = controls[i];\n"
            + "    log(control.id\n"
            + "        + (control.willValidate ? ' willValidate' : '')\n"
            + "        + (control.validity.valueMissing ? ' valueMissing' : '')\n"
            + "        + (control.validity.valid ? ' valid' : '')\n"
            + "        + (control.checkValidity() ? ' checkValidity' : '')\n"
            + "        + (control.matches(':valid') ? ' :valid' : '')\n"
            + "        + (control.matches(':invalid') ? ' :invalid' : '')\n"
            + "        + (control.validationMessage ? ' message' : ''));\n"
            + "  }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
