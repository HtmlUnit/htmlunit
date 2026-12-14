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
 * Tests for the options of {@code addEventListener()} and {@code removeEventListener()}
 * (capture, once, passive, signal).
 *
 * @author Ronald Brill
 * @see <a href="https://dom.spec.whatwg.org/#dictdef-addeventlisteneroptions">DOM Standard - AddEventListenerOptions</a>
 */
public class EventTargetOptionsTest extends WebDriverTestCase {

    /**
     * {capture: false} is a bubbling listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "target", "bubble"})
    public void captureOptionFalse() throws Exception {
        test(""
            + "    outer.addEventListener('x', function() { log('bubble'); }, { capture: false });\n"
            + "    outer.addEventListener('x', function() { log('capture'); }, { capture: true });\n"
            + "    inner.addEventListener('x', function() { log('target'); });\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: true }));\n");
    }

    /**
     * A truthy capture value is a capture listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "target"})
    public void captureOptionTruthy() throws Exception {
        test(""
            + "    outer.addEventListener('x', function() { log('capture'); }, { capture: 1 });\n"
            + "    inner.addEventListener('x', function() { log('target'); });\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: false }));\n");
    }

    /**
     * An empty options object is a bubbling listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"target", "bubble"})
    public void emptyOptions() throws Exception {
        test(""
            + "    outer.addEventListener('x', function() { log('bubble'); }, {});\n"
            + "    inner.addEventListener('x', function() { log('target'); });\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: true }));\n");
    }

    /**
     * Null as options is a bubbling listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"target", "bubble"})
    public void nullOptions() throws Exception {
        test(""
            + "    outer.addEventListener('x', function() { log('bubble'); }, null);\n"
            + "    inner.addEventListener('x', function() { log('target'); });\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: true }));\n");
    }

    /**
     * A once listener is called only once.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void once() throws Exception {
        test(""
            + "    inner.addEventListener('x', function() { log('called'); }, { once: true });\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * A once listener dispatching the same event again is not called recursively.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void onceRecursive() throws Exception {
        test(""
            + "    inner.addEventListener('x', function() { log('called'); inner.dispatchEvent(new Event('x')); }, { once: true });\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * The same function as once capture listener and as bubbling listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "bubble", "bubble"})
    public void onceCaptureAndBubble() throws Exception {
        test(""
            + "    var f = function(e) { log(e.eventPhase == 1 ? 'capture' : 'bubble'); };\n"
            + "    outer.addEventListener('x', f, { capture: true, once: true });\n"
            + "    outer.addEventListener('x', f);\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: true }));\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: true }));\n");
    }

    /**
     * A second registration of the same listener (with other options) is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void onceDuplicateIgnored() throws Exception {
        test(""
            + "    var f = function() { log('called'); };\n"
            + "    inner.addEventListener('x', f, { once: true });\n"
            + "    inner.addEventListener('x', f);\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * A once listener object with handleEvent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void onceHandleEventObject() throws Exception {
        test(""
            + "    inner.addEventListener('x', { handleEvent: function() { log('called'); } }, { once: true });\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * RemoveEventListener() with {capture: true}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void removeWithCaptureOption() throws Exception {
        test(""
            + "    var f = function() { log('called'); };\n"
            + "    outer.addEventListener('x', f, { capture: true });\n"
            + "    outer.removeEventListener('x', f, { capture: true });\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: true }));\n"
            + "    log('done');\n");
    }

    /**
     * RemoveEventListener() with another capture value does not remove.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void removeWithOtherCapture() throws Exception {
        test(""
            + "    var f = function() { log('called'); };\n"
            + "    outer.addEventListener('x', f, { capture: true });\n"
            + "    outer.removeEventListener('x', f, { capture: false });\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: true }));\n"
            + "    log('done');\n");
    }

    /**
     * Added with {capture: true}, removed with true.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void removeWithBooleanAfterOptions() throws Exception {
        test(""
            + "    var f = function() { log('called'); };\n"
            + "    outer.addEventListener('x', f, { capture: true });\n"
            + "    outer.removeEventListener('x', f, true);\n"
            + "    inner.dispatchEvent(new Event('x', { bubbles: true }));\n"
            + "    log('done');\n");
    }

    /**
     * Added with false, removed with {} (capture false).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void removeWithOptionsAfterBoolean() throws Exception {
        test(""
            + "    var f = function() { log('called'); };\n"
            + "    inner.addEventListener('x', f, false);\n"
            + "    inner.removeEventListener('x', f, {});\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * A listener removed by an earlier listener of the same dispatch is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "done"})
    public void removedDuringDispatch() throws Exception {
        test(""
            + "    var second = function() { log('second'); };\n"
            + "    inner.addEventListener('x', function() { log('first'); inner.removeEventListener('x', second); });\n"
            + "    inner.addEventListener('x', second);\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * PreventDefault() has no effect in a passive listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void passive() throws Exception {
        test(""
            + "    inner.addEventListener('x', function(e) { e.preventDefault(); log(e.defaultPrevented); }, { passive: true });\n"
            + "    log(inner.dispatchEvent(new Event('x', { cancelable: true })));\n");
    }

    /**
     * PreventDefault() in a listener with passive false.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void passiveFalse() throws Exception {
        test(""
            + "    inner.addEventListener('x', function(e) { e.preventDefault(); log(e.defaultPrevented); }, { passive: false });\n"
            + "    log(inner.dispatchEvent(new Event('x', { cancelable: true })));\n");
    }

    /**
     * Setting returnValue has no effect in a passive listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void passiveReturnValue() throws Exception {
        test(""
            + "    inner.addEventListener('x', function(e) { e.returnValue = false; log(e.defaultPrevented); }, { passive: true });\n"
            + "    inner.dispatchEvent(new Event('x', { cancelable: true }));\n");
    }

    /**
     * A passive listener does not affect the next listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void passiveOnlyThisListener() throws Exception {
        test(""
            + "    inner.addEventListener('x', function(e) { e.preventDefault(); log(e.defaultPrevented); }, { passive: true });\n"
            + "    inner.addEventListener('x', function(e) { e.preventDefault(); log(e.defaultPrevented); });\n"
            + "    inner.dispatchEvent(new Event('x', { cancelable: true }));\n");
    }

    /**
     * Wheel listeners of the window are passive by default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void passiveDefaultWheelWindow() throws Exception {
        test(""
            + "    window.addEventListener('wheel', function(e) { e.preventDefault(); log(e.defaultPrevented); });\n"
            + "    window.dispatchEvent(new Event('wheel', { cancelable: true }));\n");
    }

    /**
     * Touchstart listeners of the document are passive by default (Chrome/Edge).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "false",
            FF = "true",
            FF_ESR = "true")
    public void passiveDefaultTouchstartDocument() throws Exception {
        test(""
            + "    document.addEventListener('touchstart', function(e) { e.preventDefault(); log(e.defaultPrevented); });\n"
            + "    document.dispatchEvent(new Event('touchstart', { cancelable: true }));\n");
    }

    /**
     * Touchmove listeners of the body are passive by default (Chrome/Edge).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "false",
            FF = "true",
            FF_ESR = "true")
    public void passiveDefaultTouchmoveBody() throws Exception {
        test(""
            + "    document.body.addEventListener('touchmove', function(e) { e.preventDefault(); log(e.defaultPrevented); });\n"
            + "    document.body.dispatchEvent(new Event('touchmove', { cancelable: true }));\n");
    }

    /**
     * Wheel listeners of the document element are passive by default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void passiveDefaultWheelDocumentElement() throws Exception {
        test(""
            + "    document.documentElement.addEventListener('wheel', function(e) { e.preventDefault(); log(e.defaultPrevented); });\n"
            + "    document.documentElement.dispatchEvent(new Event('wheel', { cancelable: true }));\n");
    }

    /**
     * Wheel listeners of other elements are not passive by default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void passiveDefaultWheelElement() throws Exception {
        test(""
            + "    inner.addEventListener('wheel', function(e) { e.preventDefault(); log(e.defaultPrevented); });\n"
            + "    inner.dispatchEvent(new Event('wheel', { cancelable: true }));\n");
    }

    /**
     * The passive default can be overridden.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void passiveDefaultOverridden() throws Exception {
        test(""
            + "    window.addEventListener('wheel', function(e) { e.preventDefault(); log(e.defaultPrevented); }, { passive: false });\n"
            + "    window.dispatchEvent(new Event('wheel', { cancelable: true }));\n");
    }

    /**
     * Listeners for other types of the window are not passive by default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void passiveDefaultOtherType() throws Exception {
        test(""
            + "    window.addEventListener('x', function(e) { e.preventDefault(); log(e.defaultPrevented); });\n"
            + "    window.dispatchEvent(new Event('x', { cancelable: true }));\n");
    }

    /**
     * The listener is removed when the signal is aborted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void signal() throws Exception {
        test(""
            + "    var controller = new AbortController();\n"
            + "    inner.addEventListener('x', function() { log('called'); }, { signal: controller.signal });\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    controller.abort();\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * A listener with an aborted signal is not added.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void signalAlreadyAborted() throws Exception {
        test(""
            + "    inner.addEventListener('x', function() { log('called'); }, { signal: AbortSignal.abort() });\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * The signal is aborted by the listener itself.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void signalAbortedInListener() throws Exception {
        test(""
            + "    var controller = new AbortController();\n"
            + "    inner.addEventListener('x', function() { log('called'); controller.abort(); }, { signal: controller.signal });\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * Aborting removes only the registration done with the signal (Firefox); Chrome/Edge remove
     * the listener with the same callback.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "done",
            FF = {"called", "done"},
            FF_ESR = {"called", "done"})
    public void signalAbortRemovesOnlyThisRegistration() throws Exception {
        test(""
            + "    var controller = new AbortController();\n"
            + "    var f = function() { log('called'); };\n"
            + "    inner.addEventListener('x', f, { signal: controller.signal });\n"
            + "    inner.removeEventListener('x', f);\n"
            + "    inner.addEventListener('x', f);\n"
            + "    controller.abort();\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * One signal for many listeners.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"one", "two", "done"})
    public void signalForManyListeners() throws Exception {
        test(""
            + "    var controller = new AbortController();\n"
            + "    inner.addEventListener('x', function() { log('one'); }, { signal: controller.signal });\n"
            + "    inner.addEventListener('x', function() { log('two'); }, { signal: controller.signal });\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    controller.abort();\n"
            + "    inner.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * A signal that is not an AbortSignal.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void signalInvalid() throws Exception {
        test(""
            + "    try {\n"
            + "      inner.addEventListener('x', function() { log('called'); }, { signal: 'abc' });\n"
            + "    } catch(e) { log(e.name); }\n");
    }

    /**
     * A signal that is null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void signalNull() throws Exception {
        test(""
            + "    try {\n"
            + "      inner.addEventListener('x', function() { log('called'); }, { signal: null });\n"
            + "    } catch(e) { log(e.name); }\n");
    }

    /**
     * A signal that is undefined is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("called")
    public void signalUndefined() throws Exception {
        test(""
            + "    inner.addEventListener('x', function() { log('called'); }, { signal: undefined });\n"
            + "    inner.dispatchEvent(new Event('x'));\n");
    }

    /**
     * The members of the options are read in lexicographic order.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "once", "passive", "signal"})
    public void optionsReadOrder() throws Exception {
        test(""
            + "    var opts = {};\n"
            + "    ['signal', 'passive', 'once', 'capture'].forEach(function(n) {\n"
            + "      Object.defineProperty(opts, n, { get: function() { log(n); return undefined; } });\n"
            + "    });\n"
            + "    inner.addEventListener('x', function() {}, opts);\n");
    }

    /**
     * RemoveEventListener() reads only the capture member.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("capture")
    public void removeOptionsReadOrder() throws Exception {
        test(""
            + "    var opts = {};\n"
            + "    ['signal', 'passive', 'once', 'capture'].forEach(function(n) {\n"
            + "      Object.defineProperty(opts, n, { get: function() { log(n); return undefined; } });\n"
            + "    });\n"
            + "    inner.removeEventListener('x', function() {}, opts);\n");
    }

    /**
     * Removing an event handler does not affect the handlers of other elements.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"outer handler", "done"})
    public void eventHandlerRemovedOtherStillCalled() throws Exception {
        test(""
            + "    inner.onclick = function() { log('inner handler'); };\n"
            + "    inner.onclick = null;\n"
            + "    outer.onclick = function() { log('outer handler'); };\n"
            + "    inner.click();\n"
            + "    log('done');\n");
    }

    /**
     * Event handlers of other elements are called after removing one in a dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inner handler", "outer handler", "outer handler", "done"})
    public void eventHandlerRemovedDuringDispatch() throws Exception {
        test(""
            + "    inner.onclick = function() { log('inner handler'); inner.onclick = null; };\n"
            + "    outer.onclick = function() { log('outer handler'); };\n"
            + "    inner.click();\n"
            + "    inner.click();\n"
            + "    log('done');\n");
    }

    /**
     * A once listener of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void windowOnce() throws Exception {
        test(""
            + "    window.addEventListener('x', function() { log('called'); }, { once: true });\n"
            + "    window.dispatchEvent(new Event('x'));\n"
            + "    window.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    /**
     * A once listener of a non node event target.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "done"})
    public void xhrOnce() throws Exception {
        test(""
            + "    var target = new EventTarget();\n"
            + "    target.addEventListener('x', function() { log('called'); }, { once: true });\n"
            + "    target.dispatchEvent(new Event('x'));\n"
            + "    target.dispatchEvent(new Event('x'));\n"
            + "    log('done');\n");
    }

    private void test(final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<div id='outer'><div id='inner'></div></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var outer = document.getElementById('outer');\n"
            + "  var inner = document.getElementById('inner');\n"
            + "  try {\n"
            + script
            + "  } catch(e) { log('exception ' + e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
