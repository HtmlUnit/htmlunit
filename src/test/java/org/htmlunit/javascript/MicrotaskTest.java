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
package org.htmlunit.javascript;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for the time the microtasks (e.g. the callbacks of the promises) are processed.
 *
 * @author Ronald Brill
 */
public class MicrotaskTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"sync", "microtask", "timer"})
    public void beforeTimer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    setTimeout(function() { log('timer'); }, 0);\n"
            + "    slowMicro('microtask');\n"
            + "    log('sync');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"sync", "microtask", "message"})
    public void beforeMessage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    window.onmessage = function() { log('message'); };\n"
            + "    window.postMessage('msg', '*');\n"
            + "    slowMicro('microtask');\n"
            + "    log('sync');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"timer 1", "microtask", "timer 2"})
    public void ofTimerBeforeNextTimer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    setTimeout(function() { log('timer 1'); slowMicro('microtask'); }, 0);\n"
            + "    setTimeout(function() { log('timer 2'); }, 1);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cleared", "microtask"})
    public void clearsTimer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    var id = setTimeout(function() { log('timer'); }, 0);\n"
            + "    slowMicro('microtask');\n"
            + "    queueMicrotask(function() { clearTimeout(id); log('cleared'); });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener 1", "listener 2", "after", "before", "microtask 1", "microtask 2"})
    public void dispatchEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    var p = document.createElement('p');\n"
            + "    p.addEventListener('test', function() { log('listener 1'); micro('microtask 1'); });\n"
            + "    p.addEventListener('test', function() { log('listener 2'); micro('microtask 2'); });\n"
            + "\n"
            + "    micro('before');\n"
            + "    p.dispatchEvent(new Event('test'));\n"
            + "    log('after');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"click", "after", "before", "microtask"})
    public void clickFromScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    var button = document.createElement('button');\n"
            + "    button.onclick = function() { log('click'); micro('microtask'); };\n"
            + "    document.body.appendChild(button);\n"
            + "\n"
            + "    micro('before');\n"
            + "    button.click();\n"
            + "    log('after');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"script", "after", "before", "microtask"})
    public void appendedScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    micro('before');\n"
            + "    var script = document.createElement('script');\n"
            + "    script.text = \"log('script'); micro('microtask');\";\n"
            + "    document.body.appendChild(script);\n"
            + "    log('after');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"load", "after", "before", "microtask"})
    public void syncXhr() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    micro('before');\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.onload = function() { log('load'); micro('microtask'); };\n"
            + "    xhr.open('GET', 'data:text/plain,abc', false);\n"
            + "    xhr.send();\n"
            + "    log('after');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "after", "microtask 1", "microtask 2"})
    public void dispatchEventFromMicrotask() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    var p = document.createElement('p');\n"
            + "    p.addEventListener('test', function() { log('listener'); micro('microtask 2'); });\n"
            + "\n"
            + "    Promise.resolve().then(function() {\n"
            + "      micro('microtask 1');\n"
            + "      p.dispatchEvent(new Event('test'));\n"
            + "      log('after');\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener 1", "microtask 1", "listener 2", "microtask 2"})
    public void eventListenersWithoutScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  window.addEventListener('load', function() { log('listener 1'); micro('microtask 1'); });\n"
            + "  window.addEventListener('load', function() { log('listener 2'); micro('microtask 2'); });\n"
            + "\n"
            + "  function test() { }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"sync", "onerror", "microtask"})
    public void scriptThrows() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    window.onerror = function() { log('onerror'); return true; };\n"
            + "    micro('microtask');\n"
            + "    log('sync');\n"
            + "    throw new Error('test');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"timer", "onerror", "microtask"})
    public void timerThrows() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    window.onerror = function() { log('onerror'); return true; };\n"
            + "    setTimeout(function() {\n"
            + "      micro('microtask');\n"
            + "      log('timer');\n"
            + "      throw new Error('test');\n"
            + "    }, 0);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"onerror", "after", "microtask 1", "microtask 2"})
    public void listenerThrows() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function micro(msg) {\n"
            + "    Promise.resolve().then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function slowMicro(msg) {\n"
            + "    Promise.resolve()\n"
            + "      .then(function() {\n"
            + "        var end = Date.now() + 100;\n"
            + "        while (Date.now() < end) { }\n"
            + "      })\n"
            + "      .then(function() { log(msg); });\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    window.onerror = function() { log('onerror'); micro('microtask 2'); return true; };\n"
            + "    var p = document.createElement('p');\n"
            + "    p.addEventListener('test', function() { micro('microtask 1'); throw new Error('test'); });\n"
            + "    p.dispatchEvent(new Event('test'));\n"
            + "    log('after');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        if (getWebDriver() instanceof HtmlUnitDriver) {
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }
        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * In real Firefox a click done by hand gives the same result as in Chrome. Here the click is
     * triggered by the driver from privileged JavaScript code, therefore the microtasks have to wait
     * (see https://bugzilla.mozilla.org/show_bug.cgi?id=1965183). HtmlUnit behaves like for the real click.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener 1", "microtask 1", "listener 2", "microtask 2", "body"},
            FF = {"listener 1", "listener 2", "body", "microtask 1", "microtask 2"},
            FF_ESR = {"listener 1", "listener 2", "body", "microtask 1", "microtask 2"})
    @HtmlUnitNYI(FF = {"listener 1", "microtask 1", "listener 2", "microtask 2", "body"},
            FF_ESR = {"listener 1", "microtask 1", "listener 2", "microtask 2", "body"})
    public void userClick() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<button id='b'>button</button>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function listener(no) {\n"
            + "    log('listener ' + no);\n"
            + "    Promise.resolve().then(function() { log('microtask ' + no); });\n"
            + "  }\n"
            + "  var button = document.getElementById('b');\n"
            + "  button.addEventListener('click', function() { listener(1); });\n"
            + "  button.addEventListener('click', function() { listener(2); });\n"
            + "  document.body.addEventListener('click', function() { log('body'); });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("b")).click();
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }
}
