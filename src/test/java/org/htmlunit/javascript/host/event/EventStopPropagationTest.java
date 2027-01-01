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

/**
 * Tests for the flags of the {@link Event} set by {@code stopPropagation()}, {@code stopImmediatePropagation()},
 * and {@code cancelBubble}, especially if an event is dispatched more than once.
 *
 * @author Ronald Brill
 */
public class EventStopPropagationTest extends WebDriverTestCase {

    /**
     * The effect of {@code stopPropagation()} ends with the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "b", "false", "a", "b", "false"})
    public void elementStopPropagationDispatchedTwice() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); e.stopPropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * No listener is called if {@code stopPropagation()} is used before the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "a"})
    public void elementStopPropagationBeforeDispatch() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopPropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * The effect of {@code stopImmediatePropagation()} ends with the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "false", "a", "false"})
    public void elementStopImmediatePropagationDispatchedTwice() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); e.stopImmediatePropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * No listener is called if {@code stopImmediatePropagation()} is used before the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "a"})
    public void elementStopImmediatePropagationBeforeDispatch() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopImmediatePropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * The effect of {@code cancelBubble = true} ends with the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "b", "false", "a", "b", "false"})
    public void elementCancelBubbleDispatchedTwice() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); e.cancelBubble = true; });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * No listener is called if {@code cancelBubble = true} is used before the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "a"})
    public void elementCancelBubbleBeforeDispatch() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.cancelBubble = true;\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "b", "true", "a", "b", "true"},
            FF = {"a", "b", "false", "a", "b", "false"},
            FF_ESR = {"a", "b", "false", "a", "b", "false"})
    public void windowStopPropagationDispatchedTwice() throws Exception {
        test("window",
                "target.addEventListener('test', function(e) { log('a'); e.stopPropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "true", "a"},
            FF = {"false", "a"},
            FF_ESR = {"false", "a"})
    public void windowStopPropagationBeforeDispatch() throws Exception {
        test("window",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopPropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "true", "true"},
            FF = {"a", "false", "a", "false"},
            FF_ESR = {"a", "false", "a", "false"})
    public void windowStopImmediatePropagationDispatchedTwice() throws Exception {
        test("window",
                "target.addEventListener('test', function(e) { log('a'); e.stopImmediatePropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "true",
            FF = {"false", "a"},
            FF_ESR = {"false", "a"})
    public void windowStopImmediatePropagationBeforeDispatch() throws Exception {
        test("window",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopImmediatePropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "b", "true", "a", "b", "true"},
            FF = {"a", "b", "false", "a", "b", "false"},
            FF_ESR = {"a", "b", "false", "a", "b", "false"})
    public void eventTargetStopPropagationDispatchedTwice() throws Exception {
        test("new EventTarget()",
                "target.addEventListener('test', function(e) { log('a'); e.stopPropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "true", "a"},
            FF = {"false", "a"},
            FF_ESR = {"false", "a"})
    public void eventTargetStopPropagationBeforeDispatch() throws Exception {
        test("new EventTarget()",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopPropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "true", "true"},
            FF = {"a", "false", "a", "false"},
            FF_ESR = {"a", "false", "a", "false"})
    public void eventTargetStopImmediatePropagationDispatchedTwice() throws Exception {
        test("new EventTarget()",
                "target.addEventListener('test', function(e) { log('a'); e.stopImmediatePropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "true",
            FF = {"false", "a"},
            FF_ESR = {"false", "a"})
    public void eventTargetStopImmediatePropagationBeforeDispatch() throws Exception {
        test("new EventTarget()",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopImmediatePropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "b", "true", "a", "b", "true"},
            FF = {"a", "b", "false", "a", "b", "false"},
            FF_ESR = {"a", "b", "false", "a", "b", "false"})
    public void xhrStopPropagationDispatchedTwice() throws Exception {
        test("new XMLHttpRequest()",
                "target.addEventListener('test', function(e) { log('a'); e.stopPropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "true", "a"},
            FF = {"false", "a"},
            FF_ESR = {"false", "a"})
    public void xhrStopPropagationBeforeDispatch() throws Exception {
        test("new XMLHttpRequest()",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopPropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a", "true", "true"},
            FF = {"a", "false", "a", "false"},
            FF_ESR = {"a", "false", "a", "false"})
    public void xhrStopImmediatePropagationDispatchedTwice() throws Exception {
        test("new XMLHttpRequest()",
                "target.addEventListener('test', function(e) { log('a'); e.stopImmediatePropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * In Chrome the flag is not reset if the target is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "true",
            FF = {"false", "a"},
            FF_ESR = {"false", "a"})
    public void xhrStopImmediatePropagationBeforeDispatch() throws Exception {
        test("new XMLHttpRequest()",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopImmediatePropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * The document is a node also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "b", "false", "a", "b", "false"})
    public void documentStopPropagationDispatchedTwice() throws Exception {
        test("document",
                "target.addEventListener('test', function(e) { log('a'); e.stopPropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * The flag is reset also if there is no listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void noListener() throws Exception {
        test("document.createElement('div')",
                "var e = new Event('test');\n"
                + "e.stopPropagation();\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * This has an effect on the next dispatch only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "true", "false", "a"})
    public void stopPropagationAfterDispatch() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "target.dispatchEvent(e);\n"
                + "e.stopPropagation();\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * Setting {@code cancelBubble} to {@code false} has no effect.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void cancelBubbleFalse() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test');\n"
                + "e.stopPropagation();\n"
                + "e.cancelBubble = false;\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * The method initEvent() resets all flags.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "a"})
    public void initEventResetsFlags() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { log('a'); });\n"
                + "var e = new Event('test', { cancelable: true });\n"
                + "e.stopImmediatePropagation();\n"
                + "e.preventDefault();\n"
                + "e.initEvent('test', true, true);\n"
                + "log(e.cancelBubble);\n"
                + "log(e.defaultPrevented);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * The method initEvent() is ignored during the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "test true"})
    public void initEventDuringDispatch() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) {\n"
                + "  log('a');\n"
                + "  e.stopImmediatePropagation();\n"
                + "  e.initEvent('other', true, true);\n"
                + "  log(e.type + ' ' + e.cancelBubble);\n"
                + "});\n"
                + "target.addEventListener('test', function(e) { log('b'); });\n"
                + "target.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The result of {@code preventDefault()} is still available after the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "false"})
    public void defaultPreventedIsNotReset() throws Exception {
        test("document.createElement('div')",
                "target.addEventListener('test', function(e) { if (!e.defaultPrevented) { e.preventDefault(); } });\n"
                + "var e = new Event('test', { cancelable: true });\n"
                + "log(target.dispatchEvent(e));\n"
                + "log(e.defaultPrevented);\n"
                + "log(target.dispatchEvent(e));\n");
    }

    /**
     * The second dispatch reaches the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"child", "child", "parent"})
    public void stoppedAtChildFirstTimeOnly() throws Exception {
        test("document.getElementById('child')",
                "var stop = true;\n"
                + "target.addEventListener('test', function(e) {\n"
                + "  log('child');\n"
                + "  if (stop) { e.stopPropagation(); }\n"
                + "  stop = false;\n"
                + "});\n"
                + "target.parentNode.addEventListener('test', function(e) { log('parent'); });\n"
                + "var e = new Event('test', { bubbles: true });\n"
                + "target.dispatchEvent(e);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * The flag is reset also if the target was not reached.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"parent", "false", "parent", "false"})
    public void stoppedByCapturingParent() throws Exception {
        test("document.getElementById('child')",
                "target.addEventListener('test', function(e) { log('child'); });\n"
                + "target.parentNode.addEventListener('test', function(e) { log('parent'); e.stopPropagation(); }, true);\n"
                + "var e = new Event('test', { bubbles: true });\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * The propagation is stopped by a listener of the window, but the target is an element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"child", "window", "false", "child", "window"})
    public void stoppedByWindow() throws Exception {
        test("document.getElementById('child')",
                "target.addEventListener('test', function(e) { log('child'); });\n"
                + "window.addEventListener('test', function(e) { log('window'); e.stopPropagation(); });\n"
                + "var e = new Event('test', { bubbles: true });\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n");
    }

    /**
     * An event stopped by the window is dispatched to an element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"window", "true", "false"},
            FF = {"window", "false", "element", "false"},
            FF_ESR = {"window", "false", "element", "false"})
    public void windowThenElement() throws Exception {
        test("document.createElement('div')",
                "window.addEventListener('test', function(e) { log('window'); e.stopPropagation(); });\n"
                + "target.addEventListener('test', function(e) { log('element'); });\n"
                + "var e = new Event('test');\n"
                + "window.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * A click event is dispatched twice.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"child", "false", "child", "false"})
    public void clickEvent() throws Exception {
        test("document.getElementById('child')",
                "target.addEventListener('click', function(e) { log('child'); e.stopPropagation(); });\n"
                + "target.parentNode.addEventListener('click', function(e) { log('parent'); });\n"
                + "var e = new MouseEvent('click', { bubbles: true });\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n"
                + "target.dispatchEvent(e);\n"
                + "log(e.cancelBubble);\n");
    }

    /**
     * The event fired by the method click().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"child", "false"})
    public void eventOfClickMethod() throws Exception {
        test("document.getElementById('child')",
                "var event;\n"
                + "target.addEventListener('click', function(e) { event = e; log('child'); e.stopPropagation(); });\n"
                + "target.click();\n"
                + "log(event.cancelBubble);\n");
    }

    /**
     * Executes the script and verifies the log.
     *
     * @param target the expression for the variable {@code target}
     * @param script the script to execute
     * @throws Exception if the test fails
     */
    private void test(final String target, final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<div id='parent'><button id='child' type='button'>child</button></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var target = " + target + ";\n"
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
