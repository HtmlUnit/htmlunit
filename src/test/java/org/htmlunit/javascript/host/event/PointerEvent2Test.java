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
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Tests for the {@link PointerEvent}s fired by the user, and for the capturing of the pointer.
 *
 * @author Ronald Brill
 */
public class PointerEvent2Test extends WebDriverTestCase {

    /**
     * The pointer events are fired before the mouse events.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "p pointerdown b", "b mousedown", "p mousedown b", "b focus",
                "b pointerup", "p pointerup b", "b mouseup", "p mouseup b", "b click", "p click b"})
    public void click() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  watch('b');\n"
            + "  watch('p');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The properties of the events fired for a click.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown,true,true,true,true,true", "0,1,0.5,0", "1,mouse,true,1,1",
                "pointerup,true,true,true,true,true", "0,0,0,0", "1,mouse,true,1,1"})
    public void clickProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  ['pointerdown', 'pointerup'].forEach(function(type) {\n"
            + "    b.addEventListener(type, function(e) {\n"
            + "      log([e.type, e instanceof PointerEvent, e.isTrusted, e.bubbles, e.cancelable, e.composed].join());\n"
            + "      log([e.button, e.buttons, e.pressure, e.detail].join());\n"
            + "      log([e.pointerId, e.pointerType, e.isPrimary, e.width, e.height].join());\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The event handler properties and attributes.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"button down", "attribute", "button up"})
    public void clickHandlers() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div onpointerdown='log(\"attribute\")'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  b.onpointerdown = function() { log('button down'); };\n"
            + "  b.onpointerup = function() { log('button up'); };\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The click event of the checkbox is not caused by the pointer.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b pointerup", "b mouseup", "b click", "c focus",
                "c click"})
    public void clickLabel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<label id='b' for='c'>label</label><input type='checkbox' id='c'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  watch('b');\n"
            + "  watch('c');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There are no mouse events, and the focus does not change.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b pointerup", "b click"})
    public void pointerdownPreventDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { e.preventDefault(); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * Same as preventDefault().
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b pointerup", "b click"})
    public void pointerdownReturnFalse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.onpointerdown = function() { return false; };\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * Only the mouse events of this click are suppressed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b pointerup", "b click", "b pointerdown", "b mousedown", "b focus",
                "b pointerup", "b mouseup", "b click"})
    public void pointerdownPreventDefaultNextClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  var first = true;\n"
            + "  b.addEventListener('pointerdown', function(e) { if (first) { e.preventDefault(); first = false; } });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * Canceling pointerup has no effect.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b focus", "b pointerup", "b mouseup", "b click"})
    public void pointerupPreventDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerup', function(e) { e.preventDefault(); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The focus does not change.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b pointerup", "b mouseup", "b click"})
    public void mousedownPreventDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('mousedown', function(e) { e.preventDefault(); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * A disabled control gets only the pointer events.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "p pointerdown b", "b pointerup", "p pointerup b"})
    public void pointerdownDisables() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { b.disabled = true; });\n"
            + "  watch('b');\n"
            + "  watch('p');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * A disabled control gets only the pointer events.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "p pointerdown b", "b mousedown", "p mousedown b", "b pointerup",
                "p pointerup b"})
    public void mousedownDisables() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('mousedown', function(e) { b.disabled = true; });\n"
            + "  watch('b');\n"
            + "  watch('p');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There is no click if the element is removed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b pointerdown")
    public void pointerdownRemoves() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { b.remove(); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There is no click if the element is removed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown"})
    public void mousedownRemoves() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('mousedown', function(e) { b.remove(); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There is no click if the element is removed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b focus", "b pointerup"})
    public void pointerupRemoves() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerup', function(e) { b.remove(); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There is no click if the element is removed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b focus", "b pointerup", "b mouseup"})
    public void mouseupRemoves() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('mouseup', function(e) { b.remove(); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "b pointerdown", "b mousedown", "b focus", "b gotpointercapture", "true",
                "b pointerup", "b mouseup", "b lostpointercapture", "false", "b click"})
    public void pointerCapture() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { b.setPointerCapture(e.pointerId); log(b.hasPointerCapture(e.pointerId)); });\n"
            + "  b.addEventListener('pointerup', function(e) { log(b.hasPointerCapture(e.pointerId)); });\n"
            + "  b.addEventListener('click', function(e) { log(b.hasPointerCapture(e.pointerId)); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * All events after pointerdown/mousedown are dispatched to the capturing element.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "p pointerdown b", "b mousedown", "p mousedown b", "b focus",
                "p gotpointercapture", "p pointerup", "p mouseup", "p lostpointercapture", "p click"})
    public void pointerCaptureParent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  var p = document.getElementById('p');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { p.setPointerCapture(e.pointerId); });\n"
            + "  watch('b');\n"
            + "  watch('p');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The checkbox is not clicked.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("p false")
    public void pointerCaptureParentCheckbox() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><input type='checkbox' id='b'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  var p = document.getElementById('p');\n"
            + "  p.addEventListener('pointerdown', function(e) { p.setPointerCapture(e.pointerId); });\n"
            + "  p.addEventListener('click', function(e) { log(e.target.id + ' ' + b.checked); });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b focus", "b gotpointercapture", "b pointerup",
                "b mouseup", "b lostpointercapture", "b click"})
    public void pointerCaptureMousedown() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('mousedown', function(e) { b.setPointerCapture(1); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * No button is pressed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b focus", "b pointerup", "b mouseup", "false", "b click"})
    public void pointerCaptureClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('click', function(e) { b.setPointerCapture(1); log(b.hasPointerCapture(1)); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "b pointerdown", "b mousedown", "b focus", "b pointerup", "b mouseup", "b click"})
    public void pointerCaptureRelease() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { b.setPointerCapture(1); b.releasePointerCapture(1); log(b.hasPointerCapture(1)); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b focus", "b gotpointercapture", "false", "b pointerup",
                "b mouseup", "b lostpointercapture", "b click"})
    public void pointerCaptureReleasePointerup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { b.setPointerCapture(1); });\n"
            + "  b.addEventListener('pointerup', function(e) { b.releasePointerCapture(1); log(b.hasPointerCapture(1)); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * Only the capturing element can release the pointer.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "b pointerdown", "b mousedown", "b focus", "b gotpointercapture", "b pointerup",
                "b mouseup", "b lostpointercapture", "b click"})
    public void pointerCaptureReleaseOther() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  var p = document.getElementById('p');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { b.setPointerCapture(1); p.releasePointerCapture(1); log(b.hasPointerCapture(1)); });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The last one wins.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false true", "b pointerdown", "p pointerdown b", "b mousedown", "p mousedown b",
                "b focus", "p gotpointercapture", "p pointerup", "p mouseup", "p lostpointercapture",
                "p click"})
    public void pointerCaptureReplace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  var p = document.getElementById('p');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { b.setPointerCapture(1); p.setPointerCapture(1);\n"
            + "    log(b.hasPointerCapture(1) + ' ' + p.hasPointerCapture(1)); });\n"
            + "  watch('b');\n"
            + "  watch('p');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The pointer is released with the button.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b pointerdown", "b mousedown", "b focus", "b gotpointercapture", "b pointerup",
                "b mouseup", "b lostpointercapture", "b click", "b pointerdown", "b mousedown",
                "b pointerup", "b mouseup", "b click"})
    public void pointerCaptureOnce() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  var first = true;\n"
            + "  b.addEventListener('pointerdown', function(e) { if (first) { b.setPointerCapture(1); first = false; } });\n"
            + "  watch('b');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The lostpointercapture event is fired for the document.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"p pointerdown b", "p mousedown b", "p gotpointercapture", "p pointerup", "lost true"})
    public void pointerCaptureRemoved() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  var p = document.getElementById('p');\n"
            + "  function watch(id) {\n"
            + "    ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'focus',\n"
            + "      'gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        log(id + ' ' + type + (e.target.id == id ? '' : ' ' + e.target.id));\n"
            + "      });\n"
            + "    });\n"
            + "  }\n"
            + "  b.addEventListener('pointerdown', function(e) { p.setPointerCapture(1); });\n"
            + "  p.addEventListener('pointerup', function(e) { p.remove(); });\n"
            + "  document.addEventListener('lostpointercapture', function(e) { log('lost ' + (e.target === document)); });\n"
            + "  watch('p');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"gotpointercapture,true,true,true,false,true", "0,0,0,0", "1,mouse,true",
                "lostpointercapture,true,true,true,false,true", "0,0,0,0", "1,mouse,true"})
    public void pointerCaptureEventProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  b.addEventListener('pointerdown', function(e) { b.setPointerCapture(1); });\n"
            + "  ['gotpointercapture', 'lostpointercapture'].forEach(function(type) {\n"
            + "    b.addEventListener(type, function(e) {\n"
            + "      log([e.type, e instanceof PointerEvent, e.isTrusted, e.bubbles, e.cancelable, e.composed].join());\n"
            + "      log([e.button, e.buttons, e.pressure, e.detail].join());\n"
            + "      log([e.pointerId, e.pointerType, e.isPrimary].join());\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "NotFoundError/DOMException", "NotFoundError/DOMException", "undefined",
                "NotFoundError/DOMException", "false", "InvalidStateError/DOMException",
                "NotFoundError/DOMException", "undefined", "false"})
    public void pointerCaptureErrors() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='p'><button id='b'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  function check(f) {\n"
            + "    try {\n"
            + "      log(f());\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  var detached = document.createElement('div');\n"
            + "  check(function() { return b.setPointerCapture(1); });\n"
            + "  check(function() { return b.setPointerCapture(99); });\n"
            + "  check(function() { return b.setPointerCapture('x'); });\n"
            + "  check(function() { return b.releasePointerCapture(1); });\n"
            + "  check(function() { return b.releasePointerCapture(99); });\n"
            + "  check(function() { return b.hasPointerCapture(99); });\n"
            + "  check(function() { return detached.setPointerCapture(1); });\n"
            + "  check(function() { return detached.setPointerCapture(99); });\n"
            + "  check(function() { return detached.releasePointerCapture(1); });\n"
            + "  check(function() { return detached.hasPointerCapture(1); });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The event handler properties of the document and the window.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"document pointerdown", "window pointerdown", "document gotpointercapture",
             "window gotpointercapture", "document pointerup", "window pointerup",
             "document lostpointercapture", "window lostpointercapture"})
    public void clickHandlersDocumentWindow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function register(target, name) {\n"
            + "    target.onpointerdown = function(e) { log(name + ' ' + e.type); };\n"
            + "    target.onpointerup = function(e) { log(name + ' ' + e.type); };\n"
            + "    target.ongotpointercapture = function(e) { log(name + ' ' + e.type); };\n"
            + "    target.onlostpointercapture = function(e) { log(name + ' ' + e.type); };\n"
            + "  }\n"
            + "  register(document, 'document');\n"
            + "  register(window, 'window');\n"
            + "  var b = document.getElementById('b');\n"
            + "  b.onpointerdown = function(e) { b.setPointerCapture(e.pointerId); };\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown 0 1 0", "mousedown 0 1 1", "pointerup 0 0 0", "mouseup 0 0 1", "click 0 0 1"})
    public void buttonsAndDetailClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button><button id='c'>other</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'dblclick'].forEach(function(type) {\n"
            + "    document.body.addEventListener(type, function(e) {\n"
            + "      if (e.target.id) { log([e.type, e.button, e.buttons, e.detail].join(' ')); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The detail is the number of clicks.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown 0 1 0", "mousedown 0 1 1", "pointerup 0 0 0", "mouseup 0 0 1", "click 0 0 1",
                "pointerdown 0 1 0", "mousedown 0 1 2", "pointerup 0 0 0", "mouseup 0 0 2", "click 0 0 2",
                "dblclick 0 0 2"})
    public void buttonsAndDetailDoubleClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button><button id='c'>other</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click', 'dblclick'].forEach(function(type) {\n"
            + "    document.body.addEventListener(type, function(e) {\n"
            + "      if (e.target.id) { log([e.type, e.button, e.buttons, e.detail].join(' ')); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).doubleClick(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown 2 2 0", "mousedown 2 2 1", "pointerup 2 0 0", "mouseup 2 0 1"})
    public void buttonsAndDetailRightClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button><button id='c'>other</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['pointerdown', 'mousedown', 'pointerup', 'mouseup'].forEach(function(type) {\n"
            + "    document.body.addEventListener(type, function(e) {\n"
            + "      if (e.target.id) { log([e.type, e.button, e.buttons, e.detail].join(' ')); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).contextClick(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousemove 0 0 0", "mousemove 0 0 0"})
    public void buttonsAndDetailMove() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button><button id='c'>other</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['mousemove'].forEach(function(type) {\n"
            + "    document.body.addEventListener(type, function(e) {\n"
            + "      if (e.target.id) { log([e.type, e.button, e.buttons, e.detail].join(' ')); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("b"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("c"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mouseover 0 0 0", "mouseout 0 0 0", "mouseover 0 0 0"})
    public void buttonsAndDetailOverOut() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button><button id='c'>other</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['mouseover', 'mouseout'].forEach(function(type) {\n"
            + "    document.body.addEventListener(type, function(e) {\n"
            + "      if (e.target.id) { log([e.type, e.button, e.buttons, e.detail].join(' ')); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("b"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("c"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The buttons pressed while the mouse is moved.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mousemove 0 0 0", "mousedown 0 1 1", "mousemove 0 1 0", "mouseup 0 0 1"})
    public void buttonsAndDetailDrag() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button><button id='c'>other</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['mousedown', 'mousemove', 'mouseup'].forEach(function(type) {\n"
            + "    document.body.addEventListener(type, function(e) {\n"
            + "      if (e.target.id) { log([e.type, e.button, e.buttons, e.detail].join(' ')); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver)
            .moveToElement(driver.findElement(By.id("b")))
            .clickAndHold()
            .moveToElement(driver.findElement(By.id("c")))
            .release()
            .perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The enter and leave events are only fired if the border of the element is crossed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a pointerover", "o pointerenter", "a pointerenter", "a pointerout", "a pointerleave",
                "b pointerover", "b pointerenter", "b pointerout", "b pointerleave", "o pointerleave",
                "x pointerover", "x pointerenter", "x pointerout", "x pointerleave", "b pointerover",
                "o pointerenter", "b pointerenter"})
    public void movePointerOver() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['o', 'a', 'b', 'x'].forEach(function(id) {\n"
            + "    ['pointerover', 'pointerenter', 'pointerout', 'pointerleave'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log(id + ' ' + type); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("b"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("x"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The enter and leave events are only fired if the border of the element is crossed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a mouseover", "o mouseenter", "a mouseenter", "a mouseout", "a mouseleave", "b mouseover",
                "b mouseenter", "b mouseout", "b mouseleave", "o mouseleave", "x mouseover",
                "x mouseenter", "x mouseout", "x mouseleave", "b mouseover", "o mouseenter",
                "b mouseenter"})
    public void moveMouseOver() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['o', 'a', 'b', 'x'].forEach(function(id) {\n"
            + "    ['mouseover', 'mouseenter', 'mouseout', 'mouseleave'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log(id + ' ' + type); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("b"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("x"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The pointer events are fired first.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a pointerover", "o pointerenter", "a pointerenter", "a mouseover", "o mouseenter",
                "a mouseenter"})
    public void moveOverAndEnter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['o', 'a', 'b', 'x'].forEach(function(id) {\n"
            + "    ['pointerover', 'pointerenter', 'mouseover', 'mouseenter'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log(id + ' ' + type); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a pointermove", "a mousemove", "b pointermove", "b mousemove"})
    public void moveMove() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['o', 'a', 'b', 'x'].forEach(function(id) {\n"
            + "    ['pointermove', 'mousemove'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log(id + ' ' + type); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerover,true,-1,0,0,true,true,true,0", "pointerenter,true,-1,0,0,false,false,false,0",
                "pointerout,true,-1,0,0,true,true,true,0", "pointerleave,true,-1,0,0,false,false,false,0"})
    public void movePointerEventProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['a'].forEach(function(id) {\n"
            + "    ['pointerover', 'pointerenter', 'pointerout', 'pointerleave'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log([type, e instanceof PointerEvent, e.button, e.buttons, e.detail,\n"
            + "          e.bubbles, e.cancelable, e.composed, e.pressure].join()); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("x"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mouseover,false,0,0,0,true,true,true,", "mouseenter,false,0,0,0,false,false,false,",
                "mouseout,false,0,0,0,true,true,true,", "mouseleave,false,0,0,0,false,false,false,"})
    public void moveMouseEventProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['a'].forEach(function(id) {\n"
            + "    ['mouseover', 'mouseenter', 'mouseout', 'mouseleave'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log([type, e instanceof PointerEvent, e.button, e.buttons, e.detail,\n"
            + "          e.bubbles, e.cancelable, e.composed, e.pressure].join()); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        new Actions(driver).moveToElement(driver.findElement(By.id("x"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointermove,true,-1,0,0,true,true,true,0", "mousemove,false,0,0,0,true,true,true,"})
    public void movePointermoveProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['a'].forEach(function(id) {\n"
            + "    ['pointermove', 'mousemove'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log([type, e instanceof PointerEvent, e.button, e.buttons, e.detail,\n"
            + "          e.bubbles, e.cancelable, e.composed, e.pressure].join()); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The button is pressed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointermove,true,-1,1,0,true,true,true,0.5", "mousemove,false,0,1,0,true,true,true,"})
    public void dragPointermoveProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['b'].forEach(function(id) {\n"
            + "    ['pointermove', 'mousemove'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log([type, e instanceof PointerEvent, e.button, e.buttons, e.detail,\n"
            + "          e.bubbles, e.cancelable, e.composed, e.pressure].join()); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver)
            .moveToElement(driver.findElement(By.id("a")))
            .clickAndHold()
            .moveToElement(driver.findElement(By.id("b")))
            .release()
            .perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There are no mousemove events until the button is released.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a pointermove", "a mousemove", "b pointermove", "b pointerup", "a pointermove",
                "a mousemove"})
    public void dragPreventDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var a = document.getElementById('a');\n"
            + "  a.addEventListener('pointerdown', function(e) { e.preventDefault(); });\n"
            + "  ['o', 'a', 'b', 'x'].forEach(function(id) {\n"
            + "    ['pointermove', 'mousemove', 'pointerup', 'mouseup'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log(id + ' ' + type); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver)
            .moveToElement(driver.findElement(By.id("a")))
            .clickAndHold()
            .moveToElement(driver.findElement(By.id("b")))
            .release()
            .moveToElement(driver.findElement(By.id("a")))
            .perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * All events are dispatched to the capturing element.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a pointermove", "a mousemove", "a pointerdown", "a mousedown", "a gotpointercapture",
                "a pointermove", "a mousemove", "a pointerup", "a mouseup", "a lostpointercapture"})
    public void dragPointerCapture() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var a = document.getElementById('a');\n"
            + "  a.addEventListener('pointerdown', function(e) { a.setPointerCapture(e.pointerId); });\n"
            + "  ['o', 'a', 'b', 'x'].forEach(function(id) {\n"
            + "    ['pointerdown', 'mousedown', 'gotpointercapture', 'lostpointercapture', 'pointermove', 'mousemove', 'pointerup', 'mouseup'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log(id + ' ' + type); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver)
            .moveToElement(driver.findElement(By.id("a")))
            .clickAndHold()
            .moveToElement(driver.findElement(By.id("b")))
            .release()
            .perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There are no over and out events as long as the pointer is captured.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a mouseover", "a mousedown", "a mouseup"})
    public void dragPointerCaptureOver() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o'>\n"
            + "  <div id='a'>a</div>\n"
            + "  <div id='b'>b</div>\n"
            + "</div>\n"
            + "<div id='x'>x</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var a = document.getElementById('a');\n"
            + "  a.addEventListener('pointerdown', function(e) { a.setPointerCapture(e.pointerId); });\n"
            + "  ['o', 'a', 'b', 'x'].forEach(function(id) {\n"
            + "    ['mouseover', 'mouseout', 'mousedown', 'mouseup'].forEach(function(type) {\n"
            + "      document.getElementById(id).addEventListener(type, function(e) {\n"
            + "        if (e.target.id == id) { log(id + ' ' + type); }\n"
            + "      });\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver)
            .moveToElement(driver.findElement(By.id("a")))
            .clickAndHold()
            .moveToElement(driver.findElement(By.id("b")))
            .moveToElement(driver.findElement(By.id("a")))
            .release()
            .perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There is an auxclick instead of the click event.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown", "mousedown", "focus", "pointerup", "mouseup", "auxclick"})
    public void rightClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  ['pointerdown', 'mousedown', 'focus', 'pointerup', 'mouseup', 'click', 'auxclick'].forEach(function(type) {\n"
            + "    b.addEventListener(type, function(e) { log(type); });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).contextClick(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * For Windows the contextmenu is the last event.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown", "mousedown", "focus", "pointerup", "mouseup", "auxclick", "contextmenu"})
    public void rightClickContextmenu() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  ['pointerdown', 'mousedown', 'focus', 'pointerup', 'mouseup', 'click', 'auxclick', 'contextmenu'].forEach(function(type) {\n"
            + "    b.addEventListener(type, function(e) { log(type); });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).contextClick(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There are no mouse events, and the focus does not change.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown", "pointerup", "auxclick"})
    public void rightClickPreventDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  ['pointerdown', 'mousedown', 'focus', 'pointerup', 'mouseup', 'click', 'auxclick'].forEach(function(type) {\n"
            + "    b.addEventListener(type, function(e) { log(type); });\n"
            + "  });\n"
            + "  b.addEventListener('pointerdown', function(e) { e.preventDefault(); });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).contextClick(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The focus does not change.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown", "mousedown", "pointerup", "mouseup", "auxclick"})
    public void rightClickPreventDefaultMousedown() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  ['pointerdown', 'mousedown', 'focus', 'pointerup', 'mouseup', 'click', 'auxclick'].forEach(function(type) {\n"
            + "    b.addEventListener(type, function(e) { log(type); });\n"
            + "  });\n"
            + "  b.addEventListener('mousedown', function(e) { e.preventDefault(); });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).contextClick(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * There are no mousedown and mouseup events.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown", "pointerup", "auxclick"})
    public void rightClickDisabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b' disabled>button</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var b = document.getElementById('b');\n"
            + "  ['pointerdown', 'mousedown', 'focus', 'pointerup', 'mouseup', 'click', 'auxclick'].forEach(function(type) {\n"
            + "    b.addEventListener(type, function(e) { log(type); });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).contextClick(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true,true,true,true,true", "2,0,1,0,1,mouse"})
    public void auxclickProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  document.getElementById('b').addEventListener('auxclick', function(e) {\n"
            + "    log([e instanceof PointerEvent, e.isTrusted, e.bubbles, e.cancelable, e.composed].join());\n"
            + "    log([e.button, e.buttons, e.detail, e.pressure, e.pointerId, e.pointerType].join());\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).contextClick(driver.findElement(By.id("b"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * Always empty, except for pointermove.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown,0,0", "pointerup,0,0", "click,0,0"})
    public void coalescedEvents() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a'>a</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['pointerdown', 'pointerup', 'click'].forEach(function(type) {\n"
            + "    document.getElementById('a').addEventListener(type, function(e) {\n"
            + "      log([type, e.getCoalescedEvents().length, e.getPredictedEvents().length].join());\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true,false,true,false,true", "pointermove,true,a,false,false,-1,0,0", "1,mouse,true,true"})
    public void coalescedEventsPointermove() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a'>a</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  document.getElementById('a').addEventListener('pointermove', function(e) {\n"
            + "    var events = e.getCoalescedEvents();\n"
            + "    log([Array.isArray(events), events === e.getCoalescedEvents(), events[0] === e.getCoalescedEvents()[0],\n"
            + "          events[0] === e, events[0] instanceof PointerEvent].join());\n"
            + "    var c = events[0];\n"
            + "    log([c.type, c.isTrusted, c.target.id, c.bubbles, c.cancelable, c.button, c.buttons, c.pressure].join());\n"
            + "    log([c.pointerId, c.pointerType, c.clientX == e.clientX, c.clientY == e.clientY].join());\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0,0", "0,0", "0,0", "0,0", "2,1", "2,0", "true,true"})
    public void coalescedEventsConstructor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a'>a</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function info(e) {\n"
            + "    log([e.getCoalescedEvents().length, e.getPredictedEvents().length].join());\n"
            + "  }\n"
            + "  var p1 = new PointerEvent('pointermove');\n"
            + "  var p2 = new PointerEvent('pointermove');\n"
            + "  info(p1);\n"
            + "  info(new PointerEvent('pointermove', {}));\n"
            + "  info(new PointerEvent('pointermove', { coalescedEvents: undefined }));\n"
            + "  info(new PointerEvent('pointermove', { coalescedEvents: [] }));\n"
            + "  info(new PointerEvent('pointerdown', { coalescedEvents: [p1, p2], predictedEvents: [p1] }));\n"
            + "  info(new PointerEvent('pointerdown', { coalescedEvents: new Set([p1, p2]) }));\n"
            + "  var e = new PointerEvent('pointermove', { coalescedEvents: [p1], predictedEvents: [p2] });\n"
            + "  log([e.getCoalescedEvents()[0] === p1, e.getPredictedEvents()[0] === p2].join());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError",
                "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void coalescedEventsConstructorInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a'>a</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [null, 1, 'x', {}, [1], [null], [new Event('x')]].forEach(function(value) {\n"
            + "    ['coalescedEvents', 'predictedEvents'].forEach(function(name) {\n"
            + "      try {\n"
            + "        var init = {};\n"
            + "        init[name] = value;\n"
            + "        new PointerEvent('pointermove', init);\n"
            + "        log('created');\n"
            + "      } catch(e) { logEx(e); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The driver clicks at the center.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown,a,215,85,215,85,215,85", "mousedown,a,215,85,215,85,215,85",
                "pointerup,a,215,85,215,85,215,85", "mouseup,a,215,85,215,85,215,85",
                "click,a,215,85,215,85,215,85"})
    public void positionClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a' style='position: absolute; left: 100px; top: 50px; width: 200px; height: 40px;\n"
            + "  border: 5px solid; padding: 10px;'></div>\n"
            + "<div id='b' style='position: absolute; left: 400px; top: 150px; width: 100px; height: 20px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function pos(e) {\n"
            + "    log([e.type, e.target.id, e.clientX, e.clientY, e.pageX, e.pageY, e.x, e.y].join());\n"
            + "  }\n"
            + "  var a = document.getElementById('a');\n"
            + "  ['pointerdown', 'mousedown', 'pointerup', 'mouseup', 'click'].forEach(function(type) {\n"
            + "    a.addEventListener(type, pos);\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("110 30")
    public void positionOffset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a' style='position: absolute; left: 100px; top: 50px; width: 200px; height: 40px;\n"
            + "  border: 5px solid; padding: 10px;'></div>\n"
            + "<div id='b' style='position: absolute; left: 400px; top: 150px; width: 100px; height: 20px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var a = document.getElementById('a');\n"
            + "  a.onclick = function(e) { log(e.offsetX + ' ' + e.offsetY); };\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The size of the element is the real one.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"230 70", "220 60", "100"})
    public void positionElementSize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a' style='position: absolute; left: 100px; top: 50px; width: 200px; height: 40px;\n"
            + "  border: 5px solid; padding: 10px;'></div>\n"
            + "<div id='b' style='position: absolute; left: 400px; top: 150px; width: 100px; height: 20px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var a = document.getElementById('a');\n"
            + "  a.onclick = function(e) {\n"
            + "    log(a.offsetWidth + ' ' + a.offsetHeight);\n"
            + "    log(a.clientWidth + ' ' + a.clientHeight);\n"
            + "    log(document.getElementById('b').offsetWidth);\n"
            + "  };\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The position is inside of the bounding rect.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void positionInsideElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div><p>some text</p><button id='a'>button</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var a = document.getElementById('a');\n"
            + "  a.onclick = function(e) {\n"
            + "    var r = a.getBoundingClientRect();\n"
            + "    log(r.left < e.clientX && e.clientX < r.right);\n"
            + "    log(r.top < e.clientY && e.clientY < r.bottom);\n"
            + "  };\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * Center of the visible part.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("50 20")
    public void positionVisiblePart() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a' style='position: absolute; left: -100px; top: -20px; width: 200px; height: 60px;'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var a = document.getElementById('a');\n"
            + "  a.onclick = function(e) { log(e.clientX + ' ' + e.clientY); };\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The position of the pointer, not the one of the target.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"mouseover,a,70,75,70,75,70,75", "mouseenter,o,70,75,70,75,70,75"})
    public void positionEnter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='o' style='position: absolute; left: 50px; top: 50px; width: 300px; height: 100px'>\n"
            + "  <div id='a' style='position: absolute; left: 10px; top: 20px; width: 20px; height: 10px'></div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function pos(e) {\n"
            + "    log([e.type, e.target.id, e.clientX, e.clientY, e.pageX, e.pageY, e.x, e.y].join());\n"
            + "  }\n"
            + "  ['mouseover', 'mouseenter'].forEach(function(type) {\n"
            + "    document.getElementById('o').addEventListener(type, pos);\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver).moveToElement(driver.findElement(By.id("a"))).perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The position of the pointer, not the one of the target.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pointerdown,a,215,85,215,85,215,85", "pointerup,a,450,160,450,160,450,160",
                "mouseup,a,450,160,450,160,450,160"})
    public void positionPointerCapture() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a' style='position: absolute; left: 100px; top: 50px; width: 200px; height: 40px;\n"
            + "  border: 5px solid; padding: 10px;'></div>\n"
            + "<div id='b' style='position: absolute; left: 400px; top: 150px; width: 100px; height: 20px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function pos(e) {\n"
            + "    log([e.type, e.target.id, e.clientX, e.clientY, e.pageX, e.pageY, e.x, e.y].join());\n"
            + "  }\n"
            + "  var a = document.getElementById('a');\n"
            + "  a.addEventListener('pointerdown', function(e) { a.setPointerCapture(e.pointerId); });\n"
            + "  ['pointerdown', 'pointerup', 'mouseup'].forEach(function(type) {\n"
            + "    a.addEventListener(type, pos);\n"
            + "  });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        new Actions(driver)
            .moveToElement(driver.findElement(By.id("a")))
            .clickAndHold()
            .moveToElement(driver.findElement(By.id("b")))
            .release()
            .perform();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The toolbars of the browser are above the page.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true true")
    public void positionScreen() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='a' style='position: absolute; left: 100px; top: 50px; width: 200px; height: 40px;\n"
            + "  border: 5px solid; padding: 10px;'></div>\n"
            + "<div id='b' style='position: absolute; left: 400px; top: 150px; width: 100px; height: 20px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var a = document.getElementById('a');\n"
            + "  a.onclick = function(e) {\n"
            + "    log((e.screenX >= e.clientX) + ' ' + (e.screenY > e.clientY));\n"
            + "  };\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("a")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }
}
