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

import java.net.URL;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for script errors in frames created (or navigated) by a script; like in the browsers
 * the error stays in the frame, the script of the page continues.
 *
 * @author Ronald Brill
 */
public class HtmlInlineFrameScriptErrorTest extends WebDriverTestCase {

    private static final String FRAME_WITH_ERROR = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  parent.log('frame start');\n"
            + "  unknownFunction();\n"
            + "  parent.log('frame not reached');\n"
            + "</script></head><body></body></html>";

    /**
     * An iframe appended by a script; the script of the frame throws.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"appended", "frame start", "loaded"})
    public void appendChild() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), FRAME_WITH_ERROR);

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    var f = document.createElement('iframe');\n"
            + "    f.onload = function() { log('loaded'); };\n"
            + "    f.src = 'frame.html';\n"
            + "    document.body.appendChild(f);\n"
            + "    log('appended');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The src of an existing iframe is changed by a script; the script of the frame throws.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"src set", "frame start", "loaded"})
    public void setSrc() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), FRAME_WITH_ERROR);

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    var f = document.getElementById('f');\n"
            + "    f.onload = function() { log('loaded'); };\n"
            + "    f.src = 'frame.html';\n"
            + "    log('src set');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><iframe id='f'></iframe></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * An iframe replaces another element (replaceChild); the script of the frame throws.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"replaced", "frame start", "loaded"})
    public void replaceChild() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), FRAME_WITH_ERROR);

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    var f = document.createElement('iframe');\n"
            + "    f.onload = function() { log('loaded'); };\n"
            + "    f.src = 'frame.html';\n"
            + "    var d = document.getElementById('d');\n"
            + "    d.parentNode.replaceChild(f, d);\n"
            + "    log('replaced');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'></div></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * An iframe appended from a timer; the script of the frame throws; the next timer
     * is still executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"appended", "frame start", "next timer"})
    public void appendChildFromTimer() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), FRAME_WITH_ERROR);

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    setTimeout(function() {\n"
            + "      var f = document.createElement('iframe');\n"
            + "      f.src = 'frame.html';\n"
            + "      document.body.appendChild(f);\n"
            + "      log('appended');\n"
            + "    }, 10);\n"
            + "    setTimeout(function() { log('next timer'); }, 500);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * A data: url iframe (opaque origin) accessing the parent (this is done by the
     * text resize monitor of YUI 2 for Gecko); the SecurityError stays in the frame.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"appended", "loaded", "not accessed"})
    public void dataUrlAccessingParent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  var accessed = 'not accessed';\n"
            + "  function test() {\n"
            + "    var f = document.createElement('iframe');\n"
            + "    f.onload = function() { log('loaded'); log(accessed); };\n"
            + "    f.src = 'data:text/html;charset=utf-8,' + encodeURIComponent("
            + "'<html><head><script>window.parent.accessed = \"accessed\";<\\/script></head><body></body></html>');\n"
            + "    document.body.appendChild(f);\n"
            + "    log('appended');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The window.onerror of the frame is called for the error of the frame script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"appended", "frame onerror", "loaded"})
    public void frameOnError() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), DOCTYPE_HTML
                + "<html><head><script>\n"
                + "  window.onerror = function() { parent.log('frame onerror'); return true; };\n"
                + "</script><script>\n"
                + "  unknownFunction();\n"
                + "</script></head><body></body></html>");

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  window.onerror = function() { log('parent onerror'); };\n"
            + "  function test() {\n"
            + "    var f = document.createElement('iframe');\n"
            + "    f.onload = function() { log('loaded'); };\n"
            + "    f.src = 'frame.html';\n"
            + "    document.body.appendChild(f);\n"
            + "    log('appended');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }
}
