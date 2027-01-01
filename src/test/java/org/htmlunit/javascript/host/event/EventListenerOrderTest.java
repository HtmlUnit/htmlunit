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
 * Tests for the order of the listeners registered at the target of an event. The capture listeners are called first,
 * then all others; Chrome and Edge do this only for nodes.
 *
 * @author Ronald Brill
 */
public class EventListenerOrderTest extends WebDriverTestCase {

    /**
     * The order of the listeners of an element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "capture 2", "listener 1", "listener 2"})
    public void element() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The order of the listeners of a text node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "capture 2", "listener 1", "listener 2"})
    public void textNode() throws Exception {
        test("var t = document.createTextNode('x');\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The order of the listeners of a document fragment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "capture 2", "listener 1", "listener 2"})
    public void fragment() throws Exception {
        test("var t = document.createDocumentFragment();\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The order of the listeners of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "capture 2", "listener 1", "listener 2"})
    public void document() throws Exception {
        test("var t = document;\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The order of the listeners of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener 1", "capture 1", "listener 2", "capture 2"},
            FF = {"capture 1", "capture 2", "listener 1", "listener 2"},
            FF_ESR = {"capture 1", "capture 2", "listener 1", "listener 2"})
    public void window() throws Exception {
        test("var t = window;\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The order of the listeners of an EventTarget.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener 1", "capture 1", "listener 2", "capture 2"},
            FF = {"capture 1", "capture 2", "listener 1", "listener 2"},
            FF_ESR = {"capture 1", "capture 2", "listener 1", "listener 2"})
    public void eventTarget() throws Exception {
        test("var t = new EventTarget();\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The order of the listeners of a XMLHttpRequest.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener 1", "capture 1", "listener 2", "capture 2"},
            FF = {"capture 1", "capture 2", "listener 1", "listener 2"},
            FF_ESR = {"capture 1", "capture 2", "listener 1", "listener 2"})
    public void xmlHttpRequest() throws Exception {
        test("var t = new XMLHttpRequest();\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The order of the listeners of an AbortSignal.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener 1", "capture 1", "listener 2", "capture 2"},
            FF = {"capture 1", "capture 2", "listener 1", "listener 2"},
            FF_ESR = {"capture 1", "capture 2", "listener 1", "listener 2"})
    public void abortSignal() throws Exception {
        test("var t = new AbortController().signal;\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The other listeners are not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "capture 2"})
    public void stopPropagationInCapture() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  e.stopPropagation();\n"
                + "}, true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The other listeners are not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "capture 2"})
    public void cancelBubbleInCapture() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  e.cancelBubble = true;\n"
                + "}, true);\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * No more listeners are called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("capture 1")
    public void stopImmediatePropagationInCapture() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  e.stopImmediatePropagation();\n"
                + "}, true);\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * All the listeners of the element are called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "listener 1", "listener 2"})
    public void stopPropagationInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('listener 1');\n"
                + "  e.stopPropagation();\n"
                + "});\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The capture listener is already called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "listener 1"})
    public void stopImmediatePropagationInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('listener 1');\n"
                + "  e.stopImmediatePropagation();\n"
                + "});\n"
                + "t.addEventListener('test', logger('capture 1'), true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The listeners of the window if the propagation is stopped.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener 1", "capture 1", "listener 2", "capture 2"},
            FF = {"capture 1", "capture 2"},
            FF_ESR = {"capture 1", "capture 2"})
    public void stopPropagationInCaptureWindow() throws Exception {
        test("var t = window;\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  e.stopPropagation();\n"
                + "}, true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.addEventListener('test', logger('capture 2'), true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The phase is always AT_TARGET.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 2", "listener 2"})
    public void eventPhase() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', function(e) { log('listener ' + e.eventPhase); });\n"
                + "t.addEventListener('test', function(e) { log('capture ' + e.eventPhase); }, true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The capture listener is called first.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void preventDefaultInCapture() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', function(e) { log(e.defaultPrevented); });\n"
                + "t.addEventListener('test', function(e) { e.preventDefault(); }, true);\n"
                + "log(t.dispatchEvent(new Event('test', { cancelable: true })));\n");
    }

    /**
     * A listener added by a capture listener is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "added"})
    public void captureAddsListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  t.addEventListener('test', logger('added'));\n"
                + "}, true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * A capture listener added by a capture listener is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "listener 1"})
    public void captureAddsCapture() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  t.addEventListener('test', logger('added'), true);\n"
                + "}, true);\n"
                + "t.addEventListener('test', logger('listener 1'));\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * A listener added by a capture listener of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "capture 1",
            FF = {"capture 1", "added"},
            FF_ESR = {"capture 1", "added"})
    public void captureAddsListenerWindow() throws Exception {
        test("var t = window;\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  t.addEventListener('test', logger('added'));\n"
                + "}, true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * A listener removed by a capture listener is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "listener 2"})
    public void captureRemovesListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var f = logger('listener 1');\n"
                + "t.addEventListener('test', f);\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  t.removeEventListener('test', f);\n"
                + "}, true);\n"
                + "t.addEventListener('test', logger('listener 2'));\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The capture listener is already called when it is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "listener 1", "listener 1"})
    public void listenerRemovesCapture() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var f = logger('capture 1');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('listener 1');\n"
                + "  t.removeEventListener('test', f, true);\n"
                + "});\n"
                + "t.addEventListener('test', f, true);\n"
                + "t.dispatchEvent(new Event('test'));\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The same function is registered as listener and as capture listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "called"})
    public void sameFunction() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var f = logger('called');\n"
                + "t.addEventListener('test', f);\n"
                + "t.addEventListener('test', f, true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The option once.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture once", "once", "-"})
    public void once() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', logger('once'), { once: true });\n"
                + "t.addEventListener('test', logger('capture once'), { once: true, capture: true });\n"
                + "t.dispatchEvent(new Event('test'));\n"
                + "log('-');\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * A listener with the option once is not removed if it is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture 1", "capture 1", "once", "capture 1"})
    public void onceNotCalled() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var stop = true;\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('capture 1');\n"
                + "  if (stop) { e.stopPropagation(); }\n"
                + "}, true);\n"
                + "t.addEventListener('test', logger('once'), { once: true });\n"
                + "t.dispatchEvent(new Event('test'));\n"
                + "stop = false;\n"
                + "t.dispatchEvent(new Event('test'));\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * Objects with a handleEvent function.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "listener"})
    public void handleEvent() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.addEventListener('test', { handleEvent: logger('listener') });\n"
                + "t.addEventListener('test', { handleEvent: logger('capture') }, true);\n"
                + "t.dispatchEvent(new Event('test'));\n");
    }

    /**
     * The event handler has the position of the registration, but after the capture listeners.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "listener 1", "handler", "listener 2"})
    public void handler() throws Exception {
        test("var t = document.createElement('button');\n"
                + "t.addEventListener('click', logger('listener 1'));\n"
                + "t.onclick = logger('handler');\n"
                + "t.addEventListener('click', logger('capture'), true);\n"
                + "t.addEventListener('click', logger('listener 2'));\n"
                + "t.click();\n");
    }

    /**
     * The event handler is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("capture")
    public void handlerStopPropagationInCapture() throws Exception {
        test("var t = document.createElement('button');\n"
                + "t.onclick = logger('handler');\n"
                + "t.addEventListener('click', function(e) {\n"
                + "  log('capture');\n"
                + "  e.stopPropagation();\n"
                + "}, true);\n"
                + "t.click();\n");
    }

    /**
     * An event handler set by a capture listener is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "handler"})
    public void handlerSetInCapture() throws Exception {
        test("var t = document.createElement('button');\n"
                + "t.addEventListener('click', function(e) {\n"
                + "  log('capture');\n"
                + "  t.onclick = logger('handler');\n"
                + "}, true);\n"
                + "t.click();\n");
    }

    /**
     * Only the new event handler is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "new"})
    public void handlerReplacedInCapture() throws Exception {
        test("var t = document.createElement('button');\n"
                + "t.onclick = logger('old');\n"
                + "t.addEventListener('click', function(e) {\n"
                + "  log('capture');\n"
                + "  t.onclick = logger('new');\n"
                + "}, true);\n"
                + "t.click();\n");
    }

    /**
     * The event handler removed by a capture listener is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("capture")
    public void handlerRemovedInCapture() throws Exception {
        test("var t = document.createElement('button');\n"
                + "t.onclick = logger('handler');\n"
                + "t.addEventListener('click', function(e) {\n"
                + "  log('capture');\n"
                + "  t.onclick = null;\n"
                + "}, true);\n"
                + "t.click();\n");
    }

    /**
     * The checkbox is checked also if the propagation is stopped.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "true"})
    public void defaultActionStopPropagationInCapture() throws Exception {
        test("var t = document.createElement('input');\n"
                + "t.type = 'checkbox';\n"
                + "t.addEventListener('click', logger('listener'));\n"
                + "t.addEventListener('click', function(e) {\n"
                + "  log('capture');\n"
                + "  e.stopPropagation();\n"
                + "}, true);\n"
                + "t.click();\n"
                + "log(t.checked);\n");
    }

    /**
     * The listeners of the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"parent capture", "target capture", "target", "parent"})
    public void parent() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var p = document.createElement('div');\n"
                + "p.appendChild(t);\n"
                + "p.addEventListener('test', logger('parent'));\n"
                + "p.addEventListener('test', logger('parent capture'), true);\n"
                + "t.addEventListener('test', logger('target'));\n"
                + "t.addEventListener('test', logger('target capture'), true);\n"
                + "t.dispatchEvent(new Event('test', { bubbles: true }));\n");
    }

    /**
     * The bubbling listeners are not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"parent capture", "target capture"})
    public void parentStopPropagationInTargetCapture() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var p = document.createElement('div');\n"
                + "p.appendChild(t);\n"
                + "p.addEventListener('test', logger('parent'));\n"
                + "p.addEventListener('test', logger('parent capture'), true);\n"
                + "t.addEventListener('test', logger('target'));\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log('target capture');\n"
                + "  e.stopPropagation();\n"
                + "}, true);\n"
                + "t.dispatchEvent(new Event('test', { bubbles: true }));\n");
    }

    /**
     * The listeners of the target are not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("parent capture")
    public void parentStopPropagationInParentCapture() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var p = document.createElement('div');\n"
                + "p.appendChild(t);\n"
                + "p.addEventListener('test', logger('parent'));\n"
                + "p.addEventListener('test', function(e) {\n"
                + "  log('parent capture');\n"
                + "  e.stopPropagation();\n"
                + "}, true);\n"
                + "t.addEventListener('test', logger('target'));\n"
                + "t.addEventListener('test', logger('target capture'), true);\n"
                + "t.dispatchEvent(new Event('test', { bubbles: true }));\n");
    }

    /**
     * Executes the script and verifies the log.
     *
     * @param script the script to execute
     * @throws Exception if the test fails
     */
    private void test(final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function logger(msg) {\n"
            + "  return function() { log(msg); };\n"
            + "}\n"
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
