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

/**
 * Tests for {@link WheelEvent}.
 *
 * @author Ronald Brill
 */
public class WheelEventTest extends WebDriverTestCase {

    private static final String DUMP_EVENT_FUNCTION = "  function dump(event) {\n"
            + "    log(event);\n"
            + "    log(event.type);\n"
            + "    log(event.bubbles);\n"
            + "    log(event.cancelable);\n"
            + "    log(event.composed);\n"
            + "  }\n";

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object WheelEvent]", "wheel", "false", "false", "false"})
    public void create_ctor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new WheelEvent('wheel');\n"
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
    @HtmlUnitNYI(CHROME = {"[object WheelEvent]", "undefined", "false", "false", "false"},
                EDGE = {"[object WheelEvent]", "undefined", "false", "false", "false"},
                FF = {"[object WheelEvent]", "undefined", "false", "false", "false"},
                FF_ESR = {"[object WheelEvent]", "undefined", "false", "false", "false"})
    public void create_ctorWithoutType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new WheelEvent();\n"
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
    @Alerts({"[object WheelEvent]", "42", "false", "false", "false"})
    public void create_ctorNumericType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new WheelEvent(42);\n"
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
    @Alerts({"[object WheelEvent]", "null", "false", "false", "false"})
    public void create_ctorNullType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new WheelEvent(null);\n"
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
            + "      var event = new WheelEvent(unknown);\n"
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
    @Alerts({"[object WheelEvent]", "HtmlUnitEvent", "false", "false", "false"})
    public void create_ctorArbitraryType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new WheelEvent('HtmlUnitEvent');\n"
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
    @Alerts({"[object WheelEvent]", "wheel", "false", "false", "false"})
    public void create_ctorAllDetails() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var debug = {hello: 'world'};\n"
            + "      var event = new WheelEvent('wheel', {\n"
            + "        'deltaX': 2.3,\n"
            + "        'deltaY': 2.4,\n"
            + "        'deltaZ': 2.5,\n"
            + "        'deltaMode': 1\n"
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
    @Alerts({"[object WheelEvent]", "wheel", "false", "false", "false"})
    public void create_ctorAllDetailsMissingData() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new WheelEvent('wheel', {\n"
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
    public void create_ctorAllDetailsWrongData() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var event = new WheelEvent('wheel', {\n"
            + "        'deltaX': 'ten'\n"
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
            + "      var event = document.createEvent('WheelEvent');\n"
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
    @Alerts("true")
    public void inWindow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      log('WheelEvent' in window);\n"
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
    @Alerts({"0,0,0,0", "1.5,-2,3,1", "12.5,0,0,0,7"})
    public void delta() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump(e) {\n"
            + "    log([e.deltaX, e.deltaY, e.deltaZ, e.deltaMode]);\n"
            + "    log([e.wheelDelta, e.wheelDeltaX, e.wheelDeltaY]);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var e = new WheelEvent('wheel');\n"
            + "    log([e.deltaX, e.deltaY, e.deltaZ, e.deltaMode]);\n"
            + "    e = new WheelEvent('wheel', { deltaX: 1.5, deltaY: -2, deltaZ: 3, deltaMode: WheelEvent.DOM_DELTA_LINE });\n"
            + "    log([e.deltaX, e.deltaY, e.deltaZ, e.deltaMode]);\n"
            + "    e = new WheelEvent('wheel', { deltaX: '12.5', deltaY: null, deltaZ: undefined, clientX: 7 });\n"
            + "    log([e.deltaX, e.deltaY, e.deltaZ, e.deltaMode, e.clientX]);\n"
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
    @Alerts({"TypeError", "TypeError", "TypeError"})
    public void deltaNotFinite() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [NaN, Infinity, 'abc'].forEach(v => {\n"
            + "      try { log(new WheelEvent('wheel', { deltaY: v })); } catch(e) { logEx(e) }\n"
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
    @Alerts(DEFAULT = {"0,0,0,0", "0,0,0", "0,100,0,0", "100,0,100", "100,0,0,0", "100,100,0"},
            FF = {"0,0,0,0", "0,0,0", "0,100,0,0", "-100,0,-100", "100,0,0,0", "-100,-100,0"},
            FF_ESR = {"0,0,0,0", "0,0,0", "0,100,0,0", "-100,0,-100", "100,0,0,0", "-100,-100,0"})
    public void wheelDelta() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump(e) {\n"
            + "    log([e.deltaX, e.deltaY, e.deltaZ, e.deltaMode]);\n"
            + "    log([e.wheelDelta, e.wheelDeltaX, e.wheelDeltaY]);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    dump(new WheelEvent('wheel'));\n"
            + "    dump(new WheelEvent('wheel', { deltaY: 100 }));\n"
            + "    dump(new WheelEvent('wheel', { deltaX: 100 }));\n"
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
    @Alerts(DEFAULT = {"-120,240,0,0", "-240,120,-240"},
            FF = {"0,0,0,0", "0,0,0"},
            FF_ESR = {"0,0,0,0", "0,0,0"})
    public void wheelDeltaInit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump(e) {\n"
            + "    log([e.deltaX, e.deltaY, e.deltaZ, e.deltaMode]);\n"
            + "    log([e.wheelDelta, e.wheelDeltaX, e.wheelDeltaY]);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    dump(new WheelEvent('wheel', { wheelDeltaX: 120, wheelDeltaY: -240 }));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The delta values are rounded by Firefox, Chrome cuts the fraction.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"2,1,2", "-2,-1,-2", "0,0,0"},
            FF = {"-3,-1,-3", "3,1,3", "0,0,0"},
            FF_ESR = {"-3,-1,-3", "3,1,3", "0,0,0"})
    public void wheelDeltaFraction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump(e) {\n"
            + "    log([e.wheelDelta, e.wheelDeltaX, e.wheelDeltaY]);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    dump(new WheelEvent('wheel', { deltaX: 1.4, deltaY: 2.5 }));\n"
            + "    dump(new WheelEvent('wheel', { deltaX: -1.4, deltaY: -2.5 }));\n"
            + "    dump(new WheelEvent('wheel', { deltaX: 0.4, deltaY: -0.4 }));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
