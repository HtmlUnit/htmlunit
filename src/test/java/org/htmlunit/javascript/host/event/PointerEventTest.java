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
package org.htmlunit.javascript.host.event;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link PointerEvent}.
 *
 * @author Frank Danek
 * @author Ronald Brill
 */
public class PointerEventTest extends WebDriverTestCase {

    private static final String DUMP_EVENT_FUNCTION = "  function dump(event) {\n"
        + "    if (event) {\n"
        + "      log(event);\n"
        + "      log(event.type);\n"
        + "      log(event.bubbles);\n"
        + "      log(event.cancelable);\n"
        + "      log(event.composed);\n"

        + "      log(event.pointerId);\n"
        + "      log(event.width);\n"
        + "      log(event.height);\n"
        + "      log(event.pressure);\n"
        + "      log(event.tiltX);\n"
        + "      log(event.tiltY);\n"
        + "      log(event.pointerType);\n"
        + "      log(event.isPrimary);\n"
        + "      log(event.altitudeAngle);\n"
        + "      log(event.azimuthAngle);\n"
        + "      log(event.persistentDeviceId);\n"
        + "    } else {\n"
        + "      log('no event');\n"
        + "    }\n"
        + "  }\n";

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object PointerEvent]", "click", "false", "false", "false",
             "0", "1", "1", "0", "0", "0", "", "false", "1.5707963267948966", "0", "0"})
    public void create_ctor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent('click');\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object PointerEvent]", "click", "true", "false", "false",
             "2", "1", "1", "0", "0", "0", "mouse", "false", "1.5707963267948966", "0", "0"})
    public void create_ctorWithDetails() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent('click', {\n"
            + "        'bubbles': true,\n"
            + "        'pointerId': 2,\n"
            + "        'pointerType': 'mouse'\n"
            + "      });\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void create_ctorWithoutType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent();\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object PointerEvent]", "42", "false", "false", "false",
             "0", "1", "1", "0", "0", "0", "", "false", "1.5707963267948966", "0", "0"})
    public void create_ctorNumericType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent(42);\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object PointerEvent]", "null", "false", "false", "false",
             "0", "1", "1", "0", "0", "0", "", "false", "1.5707963267948966", "0", "0"})
    public void create_ctorNullType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent(null);\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void create_ctorUnknownType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent(unknown);\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object PointerEvent]", "HtmlUnitEvent", "false", "false", "false",
             "0", "1", "1", "0", "0", "0", "", "false", "1.5707963267948966", "0", "0"})
    public void create_ctorArbitraryType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent('HtmlUnitEvent');\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object PointerEvent]", "click", "true", "false", "false",
             "2", "3", "4", "5.5", "6", "7", "touch",
             "true", "1.4105561004354874", "0.8628261898537035", "0"})
    public void create_ctorAllDetails() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent('click', {\n"
            + "        'bubbles': true,\n"
            + "        'pointerId': 2,\n"
            + "        'width': 3,\n"
            + "        'height': 4,\n"
            + "        'pressure': 5.5,\n"
            + "        'tiltX': 6,\n"
            + "        'tiltY': 7,\n"
            + "        'pointerType': 'touch',\n"
            + "        'isPrimary': true\n"
            + "      });\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object PointerEvent]", "click", "false", "false", "false",
             "0", "1", "1", "0", "0", "0", "", "false", "1.5707963267948966", "0", "0"})
    public void create_ctorAllDetailsMissingData() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new PointerEvent('click', {\n"
            + "      });\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError/DOMException")
    public void create_createEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = document.createEvent('PointerEvent');\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError/DOMException")
    public void initPointerEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = document.createEvent('PointerEvent');\n"
            + "      event.initPointerEvent('click', true, false, window, 3, 10, 11, 12, 13, true, true, true, false, "
            + "0, null, 14, 15, 4, 5, 6, 16, 17, 18, 123, 'mouse', 987, false);\n"
            + "      dump(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError/DOMException")
    public void dispatchEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = document.createEvent('PointerEvent');\n"
            + "      event.initPointerEvent('click', true, false, window, 3, 10, 11, 12, 13, true, true, true, false, "
            + "0, null, 14, 15, 4, 5, 6, 16, 17, 18, 123, 'mouse', 987, false);\n"
            + "      dispatchEvent(event);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + DUMP_EVENT_FUNCTION
            + "  try {\n"
            + "    window.addEventListener('click',dump);\n"
            + "  } catch(e) { }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void inWindow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      log('PointerEvent' in window);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3,4,1,2,true,7", "true,true,true,true"})
    public void mouseEventInit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var b = document.getElementById('b');\n"
            + "    var event = new PointerEvent('pointerdown', { clientX: 3, clientY: 4, button: 1, buttons: 2, shiftKey: true,\n"
            + "        relatedTarget: a, bubbles: true, cancelable: true, composed: true, pointerId: 7 });\n"
            + "    log([event.clientX, event.clientY, event.button, event.buttons, event.shiftKey, event.pointerId]);\n"
            + "    log([event.relatedTarget === a, event.bubbles, event.cancelable, event.composed]);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='a'>a</div><div id='b'>b</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no position if the event is created by the click() method.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0 0", "0 0", "0 0", "0 0"})
    public void clickMethodCoordinates() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.style = 'position: absolute; left: 50px; top: 40px; width: 100px; height: 20px';\n"
            + "  document.body.appendChild(div);\n"
            + "  div.onclick = function(e) {\n"
            + "    log(e.clientX + ' ' + e.clientY);\n"
            + "    log(e.x + ' ' + e.y);\n"
            + "    log(e.offsetX + ' ' + e.offsetY);\n"
            + "    log(e.screenX + ' ' + e.screenY);\n"
            + "  };\n"
            + "  div.click();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no pointing device if the event is created by the click() method.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "-1", "\"\"", "0", "false"})
    public void clickMethodNoPointer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.style = 'position: absolute; left: 50px; top: 40px; width: 100px; height: 20px';\n"
            + "  document.body.appendChild(div);\n"
            + "  div.onclick = function(e) {\n"
            + "    log(e.detail);\n"
            + "    log(e.pointerId);\n"
            + "    log('\"' + e.pointerType + '\"');\n"
            + "    log(e.button);\n"
            + "    log(e.isTrusted);\n"
            + "  };\n"
            + "  div.click();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The pointer has the default size.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 1", "0", "1.5707963267948966 0"})
    public void clickMethodSize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.style = 'position: absolute; left: 50px; top: 40px; width: 100px; height: 20px';\n"
            + "  document.body.appendChild(div);\n"
            + "  div.onclick = function(e) {\n"
            + "    log(e.width + ' ' + e.height);\n"
            + "    log(e.pressure);\n"
            + "    log(e.altitudeAngle + ' ' + e.azimuthAngle);\n"
            + "  };\n"
            + "  div.click();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A pointer event without a pointer.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "false",
            FF = "true",
            FF_ESR = "true")
    @HtmlUnitNYI(FF = "false",
            FF_ESR = "false")
    public void clickMethodIsPrimary() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.style = 'position: absolute; left: 50px; top: 40px; width: 100px; height: 20px';\n"
            + "  document.body.appendChild(div);\n"
            + "  div.onclick = function(e) { log(e.isPrimary); };\n"
            + "  div.click();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The click() method only fires the click event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("click")
    public void clickMethodNoMouseEvents() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.style = 'position: absolute; left: 50px; top: 40px; width: 100px; height: 20px';\n"
            + "  document.body.appendChild(div);\n"
            + "  ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click'].forEach(\n"
            + "      t => div.addEventListener(t, e => log(e.type)));\n"
            + "  div.click();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The label forwards the event to the checkbox.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"label 0 0 0 -1 false", "input 0 0 0 -1 false", "true"})
    public void clickMethodLabel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var label = document.createElement('label');\n"
            + "  var input = document.createElement('input');\n"
            + "  input.type = 'checkbox';\n"
            + "  input.id = 'chk';\n"
            + "  label.htmlFor = 'chk';\n"
            + "  label.textContent = 'label';\n"
            + "  document.body.appendChild(label);\n"
            + "  document.body.appendChild(input);\n"
            + "  function handler(e) {\n"
            + "    log(e.target.localName + ' ' + e.clientX + ' ' + e.clientY + ' ' + e.detail\n"
            + "        + ' ' + e.pointerId + ' ' + e.isTrusted);\n"
            + "  }\n"
            + "  label.onclick = handler;\n"
            + "  input.onclick = handler;\n"
            + "  label.click();\n"
            + "  log(input.checked);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The label forwards the position to the checkbox; Firefox does this only for the clicks of the user.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"label 11 22 false", "input 11 22 false"},
            FF = {"label 11 22 false", "input 0 0 false"},
            FF_ESR = {"label 11 22 false", "input 0 0 false"})
    public void dispatchedClickLabel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var label = document.createElement('label');\n"
            + "  var input = document.createElement('input');\n"
            + "  input.type = 'checkbox';\n"
            + "  label.appendChild(input);\n"
            + "  document.body.appendChild(label);\n"
            + "  function handler(e) {\n"
            + "    if (e.eventPhase == 2) {\n"
            + "      log(e.target.localName + ' ' + e.clientX + ' ' + e.clientY + ' ' + e.isTrusted);\n"
            + "    }\n"
            + "  }\n"
            + "  label.onclick = handler;\n"
            + "  input.onclick = handler;\n"
            + "  label.dispatchEvent(new MouseEvent('click',\n"
            + "      { bubbles: true, cancelable: true, clientX: 11, clientY: 22 }));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Firefox does not forward the click if a modifier key is pressed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"ctrlKey true true", "shiftKey true true", "altKey true true", "metaKey true true"},
            FF = {"ctrlKey false -", "shiftKey false -", "altKey false -", "metaKey false -"},
            FF_ESR = {"ctrlKey false -", "shiftKey false -", "altKey false -", "metaKey false -"})
    public void dispatchedClickLabelModifierKeys() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['ctrlKey', 'shiftKey', 'altKey', 'metaKey'].forEach(key => {\n"
            + "    var label = document.createElement('label');\n"
            + "    var input = document.createElement('input');\n"
            + "    input.type = 'checkbox';\n"
            + "    label.appendChild(input);\n"
            + "    document.body.appendChild(label);\n"
            + "    var pressed = '-';\n"
            + "    input.onclick = function(e) { pressed = e[key]; };\n"
            + "    label.dispatchEvent(new MouseEvent('click', { bubbles: true, cancelable: true, [key]: true }));\n"
            + "    log(key + ' ' + input.checked + ' ' + pressed);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The click of the user on the label; the label forwards the position to the checkbox.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"label true", "input true", "true"})
    public void userClickLabel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<label id='lbl' for='chk'>label</label>\n"
            + "<input id='chk' type='checkbox'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var position;\n"
            + "  document.getElementById('lbl').onclick = function(e) {\n"
            + "    position = e.clientX + '/' + e.clientY;\n"
            + "    log('label ' + e.isTrusted);\n"
            + "  };\n"
            + "  document.getElementById('chk').onclick = function(e) {\n"
            + "    log('input ' + e.isTrusted);\n"
            + "    log(position == e.clientX + '/' + e.clientY && position != '0/0');\n"
            + "  };\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("lbl")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }
}
