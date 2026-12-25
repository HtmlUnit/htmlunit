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
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ToggleEvent}.
 *
 * @author Ronald Brill
 */
public class ToggleEventTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object ToggleEvent]", "toggle,false,false,false", "[][]", "[object ToggleEvent]",
                "foo,false,false,false", "[][]", "[object ToggleEvent]", "foo,false,false,false", "[][]"})
    public void create_ctor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump(e) {\n"
            + "    log(e);\n"
            + "    log([e.type, e.bubbles, e.cancelable, e.composed]);\n"
            + "    log('[' + e.oldState + '][' + e.newState + ']');\n"
            + "  }\n"
            + "  function test() {\n"
            + "    dump(new ToggleEvent('toggle'));\n"
            + "    dump(new ToggleEvent('foo', undefined));\n"
            + "    dump(new ToggleEvent('foo', { oldState: undefined }));\n"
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
    @Alerts({"[object ToggleEvent]", "toggle,true,true,true", "[x][y]", "[object ToggleEvent]",
                "toggle,false,false,false", "[null][7]"})
    public void create_ctorAllDetails() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function dump(e) {\n"
            + "    log(e);\n"
            + "    log([e.type, e.bubbles, e.cancelable, e.composed]);\n"
            + "    log('[' + e.oldState + '][' + e.newState + ']');\n"
            + "  }\n"
            + "  function test() {\n"
            + "    dump(new ToggleEvent('toggle', { bubbles: true, cancelable: true, composed: true, oldState: 'x', newState: 'y' }));\n"
            + "    dump(new ToggleEvent('toggle', { oldState: null, newState: 7 }));\n"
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
    @Alerts(DEFAULT = {"null", "null", "[object HTMLBodyElement]", "TypeError", "TypeError"},
            FF_ESR = {"undefined", "undefined", "undefined", "no error", "no error"})
    public void source() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(new ToggleEvent('toggle').source);\n"
            + "    log(new ToggleEvent('toggle', { source: null }).source);\n"
            + "    log(new ToggleEvent('toggle', { source: document.body }).source);\n"
            + "    try { new ToggleEvent('toggle', { source: 'x' }); log('no error'); } catch(e) { logEx(e) }\n"
            + "    try { new ToggleEvent('toggle', { source: document }); log('no error'); } catch(e) { logEx(e) }\n"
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
    @Alerts("NotSupportedError/DOMException")
    public void createEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try { document.createEvent('ToggleEvent'); log('ok'); } catch(e) { logEx(e) }\n"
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
    @Alerts({"true", "true"})
    public void inWindow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log('ToggleEvent' in window);\n"
            + "    log(Object.getPrototypeOf(ToggleEvent) === Event);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
