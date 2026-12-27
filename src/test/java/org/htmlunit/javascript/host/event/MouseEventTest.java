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
package org.htmlunit.javascript.host.event;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * Tests for mouse events support.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class MouseEventTest extends WebDriverTestCase {

    private static final String DUMP_EVENT_FUNCTION = "  function dump(event) {\n"
            + "    log(event);\n"
            + "    log(event.type);\n"
            + "    log(event.bubbles);\n"
            + "    log(event.cancelable);\n"
            + "    log(event.composed);\n"

            + "    log(event.view == window);\n"
            + "    log(event.screenX);\n"
            + "    log(event.screenY);\n"
            + "    log(event.clientX);\n"
            + "    log(event.clientY);\n"
            + "    log(event.ctrlKey);\n"
            + "    log(event.altKey);\n"
            + "    log(event.shiftKey);\n"
            + "    log(event.metaKey);\n"
            + "    log(event.button);\n"
            + "    log(event.buttons);\n"
            + "    log(event.which);\n"
            + "  }\n";

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object MouseEvent]", "click", "false", "false", "false", "false",
             "0", "0", "0", "0", "false", "false", "false", "false", "0", "0", "1"})
    public void create_ctor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new MouseEvent('click');\n"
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
    @HtmlUnitNYI(CHROME = {"[object MouseEvent]", "undefined", "false", "false", "false", "false",
                           "0", "0", "0", "0", "false", "false", "false", "false", "0", "0", "1"},
                EDGE = {"[object MouseEvent]", "undefined", "false", "false", "false", "false",
                        "0", "0", "0", "0", "false", "false", "false", "false", "0", "0", "1"},
                FF = {"[object MouseEvent]", "undefined", "false", "false", "false", "false",
                      "0", "0", "0", "0", "false", "false", "false", "false", "0", "0", "1"},
                FF_ESR = {"[object MouseEvent]", "undefined", "false", "false", "false", "false",
                          "0", "0", "0", "0", "false", "false", "false", "false", "0", "0", "1"})
    public void create_ctorWithoutType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new MouseEvent();\n"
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
    @Alerts({"[object MouseEvent]", "42", "false", "false", "false", "false",
             "0", "0", "0", "0", "false", "false", "false", "false", "0", "0", "1"})
    public void create_ctorNumericType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new MouseEvent(42);\n"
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
    @Alerts({"[object MouseEvent]", "null", "false", "false", "false", "false",
             "0", "0", "0", "0", "false", "false", "false", "false", "0", "0", "1"})
    public void create_ctorNullType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new MouseEvent(null);\n"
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
            + "      var event = new MouseEvent(unknown);\n"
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
    @Alerts({"[object MouseEvent]", "HtmlUnitEvent", "false", "false", "false", "false",
             "0", "0", "0", "0", "false", "false", "false", "false", "0", "0", "1"})
    public void create_ctorArbitraryType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new MouseEvent('HtmlUnitEvent');\n"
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
    @Alerts({"[object MouseEvent]", "click", "false", "false", "false", "false",
             "7", "0", "13", "-15", "true", "true", "true", "true", "2", "4", "3"})
    public void create_ctorAllDetails() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new MouseEvent('click', {\n"
            + "        'screenX': 7,\n"
            + "        'screenY': 0.4,\n"
            + "        'clientX': 13.007,\n"
            + "        'clientY': -15,\n"

            + "        'ctrlKey': true,\n"
            + "        'shiftKey': 'true',\n"
            + "        'altKey': 1,\n"
            + "        'metaKey': {},\n"

            + "        'button': 2,\n"
            + "        'buttons': 4\n"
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
    @Alerts({"DOM2: [object MouseEvent]", "DOM3: [object MouseEvent]"})
    public void createEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      log('DOM2: ' + document.createEvent('MouseEvents'));\n"
            + "    } catch(e) {log('DOM2: exception')}\n"
            + "    try {\n"
            + "      log('DOM3: ' + document.createEvent('MouseEvent'));\n"
            + "    } catch(e) {log('DOM3: exception')}\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"click", "true", "true", "true", "1", "2", "3", "4", "true", "true", "true", "true"})
    public void initMouseEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var e = document.createEvent('MouseEvents');\n"
            + "  e.initMouseEvent('click', true, true, window, 0, 1, 2, 3, 4, true, true, true, true, 0, null);\n"
            + "  log(e.type);\n"
            + "  log(e.bubbles);\n"
            + "  log(e.cancelable);\n"
            + "  log(e.view == window);\n"
            + "  log(e.screenX);\n"
            + "  log(e.screenY);\n"
            + "  log(e.clientX);\n"
            + "  log(e.clientY);\n"
            + "  log(e.ctrlKey);\n"
            + "  log(e.altKey);\n"
            + "  log(e.shiftKey);\n"
            + "  log(e.metaKey);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1"})
    public void dispatchEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var clickCount = 0;\n"
            + "  var dblClickCount = 0;\n"
            + "  function test() {\n"
            + "    var div = document.getElementById('myDiv');\n"
            + "    div.onclick = clickHandler;\n"
            + "    div.ondblclick = dblClickHandler;\n"
            + "    if (div.fireEvent) {\n"
            + "      var clickEvent = (evt = document.createEventObject(), evt.type = 'click', evt);\n"
            + "      div.fireEvent('onclick', clickEvent);\n"
            + "      var dblclickEvent = (evt_0 = document.createEventObject(), evt_0.type = 'dblclick', evt_0);\n"
            + "      div.fireEvent('ondblclick', dblclickEvent);\n"
            + "    }\n"
            + "    else {\n"
            + "      var clickEvent = $createMouseEvent(document, 'click', true, true, 0, 0, 0, 0, 0,"
            + " false, false, false, false, 1, null);\n"
            + "      div.dispatchEvent(clickEvent);\n"
            + "      var dblclickEvent = $createMouseEvent(document, 'dblclick', true, true, 0, 0, 0, 0, 0,"
            + " false, false, false, false, 1, null);\n"
            + "      div.dispatchEvent(dblclickEvent);\n"
            + "    }\n"
            + "    log(clickCount);\n"
            + "    log(dblClickCount);\n"
            + "  }\n"
            + "  function clickHandler() {\n"
            + "    clickCount++;\n"
            + "  }\n"
            + "  function dblClickHandler() {\n"
            + "    dblClickCount++;\n"
            + "  }\n"
            + "  function $createMouseEvent(doc, type, canBubble, cancelable, detail, screenX, screenY, clientX,"
            + " clientY, ctrlKey, altKey, shiftKey, metaKey, button, relatedTarget) {\n"
            + "    button == 1?(button = 0):button == 4?(button = 1):(button = 2);\n"
            + "    var evt = doc.createEvent('MouseEvents');\n"
            + "    evt.initMouseEvent(type, canBubble, cancelable, null, detail, screenX, screenY, clientX,"
            + " clientY, ctrlKey, altKey, shiftKey, metaKey, button, relatedTarget);\n"
            + "    return evt;\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myDiv'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void button_onclick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<p id='clicker'>Click me!</p>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function handler(event) {\n"
            + "    log(event.button);\n"
            + "  }\n"
            + "  var p = document.getElementById('clicker');\n"
            + "  if (p.addEventListener ) {\n"
            + "    p.addEventListener('click', handler, false);\n"
            + "  } else if (p.attachEvent) {\n"
            + "    p.attachEvent('onclick', handler);\n"
            + "  }\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("clicker")).click();

        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void button_onmousedown() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<p id='clicker'>Click me!</p>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function handler(event) {\n"
            + "    log(event.button);\n"
            + "  }\n"
            + "  var p = document.getElementById('clicker');\n"
            + "  if (p.addEventListener ) {\n"
            + "    p.addEventListener('mousedown', handler, false);\n"
            + "  } else if (p.attachEvent) {\n"
            + "    p.attachEvent('onmousedown', handler);\n"
            + "  }\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("clicker")).click();

        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Click on DIV(id=div1): true, true, false, false")
    public void eventCoordinates_div() throws Exception {
        eventCoordinates("div1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Click on SPAN(id=span1): true, true, true, false")
    public void eventCoordinates_spanInsideDiv() throws Exception {
        eventCoordinates("span1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Click on SPAN(id=span2): true, false, false, true")
    public void eventCoordinates_span() throws Exception {
        eventCoordinates("span2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Click on TEXTAREA(id=myTextarea): true, false, false, false")
    public void eventCoordinates_textarea() throws Exception {
        eventCoordinates("myTextarea");
    }

    private void eventCoordinates(final String id) throws Exception {
        final String html = getFileContent("event_coordinates.html");

        final String[] expected = getExpectedAlerts();

        setExpectedAlerts();
        final WebDriver driver = loadPageVerifyTitle2(html);

        final WebElement textarea = driver.findElement(By.id("myTextarea"));
        assertEquals("", textarea.getText());

        driver.findElement(By.id(id)).click();
        assertEquals(expected[0], textarea.getDomProperty("value").trim());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0"})
    public void pageX() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var e = document.createEvent('MouseEvents');\n"
            + "  log(e.pageX);\n"
            + "  log(e.pageY);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Logs the modifier state of constructed mouse events.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"function", "false,false,false,false,false,false", "true,false,true,false,false,false",
             "false,true,false,true,false,false", "TypeError"})
    public void getModifierState() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function states(e) {\n"
            + "    return ['Shift', 'Control', 'Alt', 'Meta', 'CapsLock', 'unknown']"
                                + ".map(function(m) { return e.getModifierState(m); }).join(',');\n"
            + "  }\n"
            + "  log(typeof MouseEvent.prototype.getModifierState);\n"
            + "  log(states(new MouseEvent('click')));\n"
            + "  log(states(new MouseEvent('click', { shiftKey: true, altKey: true })));\n"
            + "  log(states(new MouseEvent('click', { ctrlKey: true, metaKey: true })));\n"
            + "  try {\n"
            + "    new MouseEvent('click').getModifierState();\n"
            + "    log('no exception');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Logs the modifier state of a click with the shift key pressed.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"click:false,false,false,false,false", "click:true,true,false,false,false"})
    public void getModifierStateClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d' onclick='handler(event)'>click me</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function handler(e) {\n"
            + "    log(e.type + ':' + e.shiftKey + ',' + ['Shift', 'Control', 'Alt', 'Meta']"
                                + ".map(function(m) { return e.getModifierState(m); }).join(','));\n"
            + "  }\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement div = driver.findElement(By.id("d"));
        div.click();
        new Actions(driver).keyDown(Keys.SHIFT).click(div).keyUp(Keys.SHIFT).perform();

        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "true", "TypeError", "null", "true", "null", "TypeError"})
    public void relatedTarget() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var b = document.getElementById('b');\n"
            + "    log(new MouseEvent('mouseover').relatedTarget);\n"
            + "    log(new MouseEvent('mouseover', { relatedTarget: a }).relatedTarget === a);\n"
            + "    try { log(new MouseEvent('mouseover', { relatedTarget: 7 })); } catch(e) { logEx(e) }\n"
            + "\n"
            + "    var event = document.createEvent('MouseEvent');\n"
            + "    log(event.relatedTarget);\n"
            + "    event.initMouseEvent('mouseover', true, true, window, 1, 2, 3, 4, 5, false, false, false, false, 0, b);\n"
            + "    log(event.relatedTarget === b);\n"
            + "    event.initMouseEvent('mouseover', true, true, window, 1, 2, 3, 4, 5, false, false, false, false, 0, null);\n"
            + "    log(event.relatedTarget);\n"
            + "    try {\n"
            + "      event.initMouseEvent('mouseover', true, true, window, 1, 2, 3, 4, 5, false, false, false, false, 0, 'b');\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='a'>a</div><div id='b'>b</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true true", "mouseover b a", "mouseout a b", "mouseenter b a", "mouseleave a b",
                "mousemove b a", "click b a"},
            FF = {"false false", "mouseover undefined undefined", "mouseout undefined undefined",
                "mouseenter undefined undefined", "mouseleave undefined undefined",
                "mousemove undefined undefined", "click undefined undefined"},
            FF_ESR = {"false false", "mouseover undefined undefined", "mouseout undefined undefined",
                "mouseenter undefined undefined", "mouseleave undefined undefined",
                "mousemove undefined undefined", "click undefined undefined"})
    public void fromElementToElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var b = document.getElementById('b');\n"
            + "    log(('fromElement' in MouseEvent.prototype) + ' ' + ('toElement' in MouseEvent.prototype));\n"
            + "    ['mouseover', 'mouseout', 'mouseenter', 'mouseleave', 'mousemove', 'click'].forEach(t => {\n"
            + "      a.addEventListener(t, e => log(t + ' ' + e.fromElement?.id + ' ' + e.toElement?.id));\n"
            + "      a.dispatchEvent(new MouseEvent(t, { relatedTarget: b }));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='a'>a</div><div id='b'>b</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0,0,0,0,0,0", "10,20,5,-6,10,20", "0,20,30,0", "4,5,0,0,4,5"})
    public void xyAndMovement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var event = new MouseEvent('mousemove');\n"
            + "    log([event.x, event.y, event.movementX, event.movementY, event.pageX, event.pageY]);\n"
            + "    event = new MouseEvent('mousemove', { clientX: 10, clientY: 20, screenX: 30, screenY: 40,\n"
            + "                                          movementX: 5, movementY: -6 });\n"
            + "    log([event.x, event.y, event.movementX, event.movementY, event.pageX, event.pageY]);\n"
            + "    event = new MouseEvent('mousemove', { screenX: 30, clientY: 20 });\n"
            + "    log([event.x, event.y, event.screenX, event.screenY]);\n"
            + "    event = document.createEvent('MouseEvent');\n"
            + "    event.initMouseEvent('mousemove', true, true, window, 1, 2, 3, 4, 5, false, false, false, false, 0, null);\n"
            + "    log([event.x, event.y, event.movementX, event.movementY, event.pageX, event.pageY]);\n"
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
    @Alerts(DEFAULT = {"35,45", "35,45", "5,5", "5,5"},
            FF = {"35,45", "0,0", "5,5", "0,0"},
            FF_ESR = {"35,45", "0,0", "5,5", "0,0"})
    public void offsetAndLayer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    ['outer', 'inner'].forEach(id => {\n"
            + "      var div = document.getElementById(id);\n"
            + "      div.addEventListener('mousemove', e => {\n"
            + "        log([e.offsetX, e.offsetY]);\n"
            + "        log([e.layerX, e.layerY]);\n"
            + "        e.stopPropagation();\n"
            + "      });\n"
            + "      div.dispatchEvent(new MouseEvent('mousemove', { clientX: 45, clientY: 65 }));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()' style='margin: 0'>\n"
            + "  <div id='outer' style='position: absolute; left: 10px; top: 20px; width: 200px; height: 100px'>\n"
            + "    <div id='inner' style='position: absolute; left: 30px; top: 40px; "
            + "width: 50px; height: 20px;'></div>\n"
            + "  </div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Firefox does not calculate the layer position of events created by a script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "false,5,5",
            FF = "false,0,0",
            FF_ESR = "false,0,0")
    public void layerInitMouseEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('inner');\n"
            + "    div.addEventListener('mousemove', e => {\n"
            + "      log([e.isTrusted, e.layerX, e.layerY]);\n"
            + "    });\n"
            + "    var event = document.createEvent('MouseEvents');\n"
            + "    event.initMouseEvent('mousemove', true, true, window, 0, 1, 2, 45, 65,"
            + " false, false, false, false, 0, null);\n"
            + "    div.dispatchEvent(event);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()' style='margin: 0'>\n"
            + "  <div id='outer' style='position: absolute; left: 10px; top: 20px; width: 200px; height: 100px'>\n"
            + "    <div id='inner' style='position: absolute; left: 30px; top: 40px; "
            + "width: 50px; height: 20px;'></div>\n"
            + "  </div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The layer position of a real click is supported by all browsers.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true"})
    public void layerRealClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('inner');\n"
            + "    div.addEventListener('click', e => {\n"
            + "      log(e.isTrusted + '§' + (e.layerX > 0 && e.layerX == e.offsetX) + '§'"
            + " + (e.layerY > 0 && e.layerY == e.offsetY));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()' style='margin: 0'>\n"
            + "  <div id='outer' style='position: absolute; left: 10px; top: 20px; width: 200px; height: 100px'>\n"
            + "    <div id='inner' style='position: absolute; left: 30px; top: 40px; "
            + "width: 50px; height: 20px;'></div>\n"
            + "  </div>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("inner")).click();

        verifyTitle2(driver, getExpectedAlerts());
    }
}
