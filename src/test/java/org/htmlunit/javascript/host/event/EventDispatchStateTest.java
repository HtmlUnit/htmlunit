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
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for the state of an event while it is dispatched and after this, and for the state required to dispatch it.
 *
 * @author Ronald Brill
 */
public class EventDispatchStateTest extends WebDriverTestCase {

    /**
     * The properties while the event is dispatched to an element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 true true 1 true")
    public void stateInListenerElement() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log(state(e, t) + ' ' + (e.currentTarget === t));\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The properties after the dispatch to an element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "0 true true 0 null"})
    public void stateAfterDispatchElement() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function() { log('called'); });\n"
                + "t.dispatchEvent(e);\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The event is dispatched again to an element from inside of the listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"InvalidStateError/DOMException", "1"})
    public void nestedElement() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "var count = 0;\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  if (count++ > 1) { return; }\n"
                + "  try {\n"
                + "    t.dispatchEvent(e);\n"
                + "  } catch(ex) { logEx(ex); }\n"
                + "});\n"
                + "t.dispatchEvent(e);\n"
                + "log(count);\n");
    }

    /**
     * The properties while the event is dispatched to the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 true true 2 true")
    public void stateInListenerDocument() throws Exception {
        test("var t = document;\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log(state(e, t) + ' ' + (e.currentTarget === t));\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The properties after the dispatch to the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "0 true true 0 null"})
    public void stateAfterDispatchDocument() throws Exception {
        test("var t = document;\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function() { log('called'); });\n"
                + "t.dispatchEvent(e);\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The event is dispatched again to the document from inside of the listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"InvalidStateError/DOMException", "1"})
    public void nestedDocument() throws Exception {
        test("var t = document;\n"
                + "var e = new Event('test');\n"
                + "var count = 0;\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  if (count++ > 1) { return; }\n"
                + "  try {\n"
                + "    t.dispatchEvent(e);\n"
                + "  } catch(ex) { logEx(ex); }\n"
                + "});\n"
                + "t.dispatchEvent(e);\n"
                + "log(count);\n");
    }

    /**
     * The properties while the event is dispatched to the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 true true 1 true")
    public void stateInListenerWindow() throws Exception {
        test("var t = window;\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log(state(e, t) + ' ' + (e.currentTarget === t));\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The properties after the dispatch to the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "0 true true 0 null"})
    public void stateAfterDispatchWindow() throws Exception {
        test("var t = window;\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function() { log('called'); });\n"
                + "t.dispatchEvent(e);\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The event is dispatched again to the window from inside of the listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"InvalidStateError/DOMException", "1"})
    public void nestedWindow() throws Exception {
        test("var t = window;\n"
                + "var e = new Event('test');\n"
                + "var count = 0;\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  if (count++ > 1) { return; }\n"
                + "  try {\n"
                + "    t.dispatchEvent(e);\n"
                + "  } catch(ex) { logEx(ex); }\n"
                + "});\n"
                + "t.dispatchEvent(e);\n"
                + "log(count);\n");
    }

    /**
     * The properties while the event is dispatched to an EventTarget.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 true true 1 true")
    public void stateInListenerEventTarget() throws Exception {
        test("var t = new EventTarget();\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log(state(e, t) + ' ' + (e.currentTarget === t));\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The properties after the dispatch to an EventTarget.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "0 true true 0 null"})
    public void stateAfterDispatchEventTarget() throws Exception {
        test("var t = new EventTarget();\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function() { log('called'); });\n"
                + "t.dispatchEvent(e);\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The event is dispatched again to an EventTarget from inside of the listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"InvalidStateError/DOMException", "1"})
    public void nestedEventTarget() throws Exception {
        test("var t = new EventTarget();\n"
                + "var e = new Event('test');\n"
                + "var count = 0;\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  if (count++ > 1) { return; }\n"
                + "  try {\n"
                + "    t.dispatchEvent(e);\n"
                + "  } catch(ex) { logEx(ex); }\n"
                + "});\n"
                + "t.dispatchEvent(e);\n"
                + "log(count);\n");
    }

    /**
     * The properties while the event is dispatched to a XMLHttpRequest.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 true true 1 true")
    public void stateInListenerXmlHttpRequest() throws Exception {
        test("var t = new XMLHttpRequest();\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log(state(e, t) + ' ' + (e.currentTarget === t));\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The properties after the dispatch to a XMLHttpRequest.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "0 true true 0 null"})
    public void stateAfterDispatchXmlHttpRequest() throws Exception {
        test("var t = new XMLHttpRequest();\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function() { log('called'); });\n"
                + "t.dispatchEvent(e);\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The event is dispatched again to a XMLHttpRequest from inside of the listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"InvalidStateError/DOMException", "1"})
    public void nestedXmlHttpRequest() throws Exception {
        test("var t = new XMLHttpRequest();\n"
                + "var e = new Event('test');\n"
                + "var count = 0;\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  if (count++ > 1) { return; }\n"
                + "  try {\n"
                + "    t.dispatchEvent(e);\n"
                + "  } catch(ex) { logEx(ex); }\n"
                + "});\n"
                + "t.dispatchEvent(e);\n"
                + "log(count);\n");
    }

    /**
     * The properties of a new event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 null null null")
    public void stateNew() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "log(e.eventPhase + ' ' + e.target + ' ' + e.srcElement + ' ' + e.currentTarget);\n");
    }

    /**
     * The properties are changed also if there is no listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 true true 0 null")
    public void stateAfterDispatchNoListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "t.dispatchEvent(e);\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The properties after the dispatch if the propagation is stopped.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 true true 0 null")
    public void stateAfterDispatchStopped() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  e.stopPropagation();\n"
                + "});\n"
                + "t.dispatchEvent(e);\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The current target is null also if the event was bubbling.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3 true true 2 true", "0 true true 0 null"})
    public void stateAfterDispatchBubbling() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test', { bubbles: true });\n"
                + "var p = document.createElement('div');\n"
                + "p.appendChild(t);\n"
                + "p.addEventListener('test', function() { log(state(e, t) + ' ' + (e.currentTarget === p)); });\n"
                + "t.dispatchEvent(e);\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The target is the one of the last dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("P P")
    public void stateAfterDispatchOtherTarget() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "var o = document.createElement('p');\n"
                + "t.dispatchEvent(e);\n"
                + "o.dispatchEvent(e);\n"
                + "log(e.target.tagName + ' ' + e.srcElement.tagName);\n");
    }

    /**
     * The properties of the event of click().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 true true 0 null")
    public void stateAfterClick() throws Exception {
        test("var t = document.createElement('button');\n"
                + "var e;\n"
                + "t.onclick = function(event) { e = event; };\n"
                + "t.click();\n"
                + "log(state(e, t) + ' ' + e.currentTarget);\n");
    }

    /**
     * The event is dispatched to a different target from inside of the listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"InvalidStateError/DOMException", "true"})
    public void nestedOtherTarget() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "var o = document.createElement('p');\n"
                + "o.addEventListener('test', function() { log('wrong'); });\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  try {\n"
                + "    o.dispatchEvent(e);\n"
                + "  } catch(ex) { logEx(ex); }\n"
                + "  log(e.target === t);\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The dispatch continues after the error.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"InvalidStateError/DOMException", "second", "parent"})
    public void nestedContinues() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test', { bubbles: true });\n"
                + "var p = document.createElement('div');\n"
                + "p.appendChild(t);\n"
                + "p.addEventListener('test', function() { log('parent'); });\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  try {\n"
                + "    t.dispatchEvent(e);\n"
                + "  } catch(ex) { logEx(ex); }\n"
                + "});\n"
                + "t.addEventListener('test', function() { log('second'); });\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * A click event is dispatched again from inside of the handler.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"InvalidStateError/DOMException", "1"})
    public void nestedClick() throws Exception {
        test("var t = document.createElement('button');\n"
                + "var count = 0;\n"
                + "t.onclick = function(e) {\n"
                + "  if (count++ > 1) { return; }\n"
                + "  try {\n"
                + "    t.dispatchEvent(e);\n"
                + "  } catch(ex) { logEx(ex); }\n"
                + "};\n"
                + "t.click();\n"
                + "log(count);\n");
    }

    /**
     * A new event of the same type is no problem.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void nestedNewEvent() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "var count = 0;\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  if (count++ < 2) { t.dispatchEvent(new Event('test')); }\n"
                + "});\n"
                + "t.dispatchEvent(e);\n"
                + "log(count);\n");
    }

    /**
     * The event can be dispatched again after the dispatch.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "called"})
    public void dispatchTwice() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function() { log('called'); });\n"
                + "t.dispatchEvent(e);\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The event can be dispatched again after an exception in a listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 0 null")
    public void dispatchAgainAfterException() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "var count = 0;\n"
                + "window.onerror = function() { return true; };\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  count++;\n"
                + "  throw 'test';\n"
                + "});\n"
                + "t.dispatchEvent(e);\n"
                + "t.dispatchEvent(e);\n"
                + "log(count + ' ' + e.eventPhase + ' ' + e.currentTarget);\n");
    }

    /**
     * It is not possible to dispatch an event from createEvent() without calling init.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError/DOMException")
    public void notInitialized() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = document.createEvent('Event');\n"
                + "try {\n"
                + "  t.dispatchEvent(e);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * It is not possible to dispatch a mouse event from createEvent() without calling init.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError/DOMException")
    public void notInitializedMouseEvent() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = document.createEvent('MouseEvent');\n"
                + "try {\n"
                + "  t.dispatchEvent(e);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * It is not possible to dispatch a custom event from createEvent() without calling init.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError/DOMException")
    public void notInitializedCustomEvent() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = document.createEvent('CustomEvent');\n"
                + "try {\n"
                + "  t.dispatchEvent(e);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * It is not possible to dispatch an event from createEvent() without calling init.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError/DOMException")
    public void notInitializedWindow() throws Exception {
        test("var t = window;\n"
                + "var e = document.createEvent('Event');\n"
                + "try {\n"
                + "  t.dispatchEvent(e);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * The event is initialized.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "no exception"})
    public void initialized() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = document.createEvent('Event');\n"
                + "e.initEvent('test', false, false);\n"
                + "t.addEventListener('test', function() { log('called'); });\n"
                + "try {\n"
                + "  t.dispatchEvent(e);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * The event is initialized by one of the other init functions.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "no exception"})
    public void initializedMouseEvent() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = document.createEvent('MouseEvent');\n"
                + "e.initUIEvent('test', false, false, window, 0);\n"
                + "t.addEventListener('test', function() { log('called'); });\n"
                + "try {\n"
                + "  t.dispatchEvent(e);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * The empty string is a valid type.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("no exception")
    public void initializedEmptyType() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = document.createEvent('Event');\n"
                + "e.initEvent('', false, false);\n"
                + "try {\n"
                + "  t.dispatchEvent(e);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * The event is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void dispatchNull() throws Exception {
        test("var t = document.createElement('div');\n"
                + "try {\n"
                + "  t.dispatchEvent(null);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * The event is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void dispatchNullWindow() throws Exception {
        test("var t = window;\n"
                + "try {\n"
                + "  t.dispatchEvent(null);\n"
                + "  log('no exception');\n"
                + "} catch(ex) { logEx(ex); }\n");
    }

    /**
     * The init function has no effect while the event is dispatched.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test false false")
    public void initEventInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new Event('test');\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  e.initEvent('other', true, true);\n"
                + "  log(e.type + ' ' + e.bubbles + ' ' + e.cancelable);\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The init function has no effect while the event is dispatched.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test 1")
    public void initCustomEventInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new CustomEvent('test', { detail: 1 });\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  e.initCustomEvent('other', true, true, 2);\n"
                + "  log(e.type + ' ' + e.detail);\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The init function has no effect while the event is dispatched.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test 1")
    public void initUIEventInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new UIEvent('test', { detail: 1 });\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  e.initUIEvent('other', true, true, window, 2);\n"
                + "  log(e.type + ' ' + e.detail);\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The init function has no effect while the event is dispatched.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test 1 false")
    public void initMouseEventInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new MouseEvent('test', { clientX: 1 });\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  e.initMouseEvent('other', true, true, window, 0, 7, 7, 7, 7, true, true, true, true, 1, null);\n"
                + "  log(e.type + ' ' + e.clientX + ' ' + e.ctrlKey);\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The init function has no effect while the event is dispatched.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test a false")
    public void initKeyboardEventInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new KeyboardEvent('test', { key: 'a' });\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  e.initKeyboardEvent('other', true, true, window, 'b', 1, true, true, true, true);\n"
                + "  log(e.type + ' ' + e.key + ' ' + e.ctrlKey);\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The init function has no effect while the event is dispatched.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test a")
    public void initMessageEventInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new MessageEvent('test', { data: 'a' });\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  e.initMessageEvent('other', true, true, 'b', '', '', null, []);\n"
                + "  log(e.type + ' ' + e.data);\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The init function has no effect while the event is dispatched.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test a")
    public void initStorageEventInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "var e = new StorageEvent('test', { key: 'a' });\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  e.initStorageEvent('other', true, true, 'b');\n"
                + "  log(e.type + ' ' + e.key);\n"
                + "});\n"
                + "t.dispatchEvent(e);\n");
    }

    /**
     * The coordinates of an event dispatched by a script have no effect on the size of the target.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("100")
    public void offsetWidthInListener() throws Exception {
        test("var t = document.createElement('div');\n"
                + "t.style.width = '100px';\n"
                + "document.body.appendChild(t);\n"
                + "t.addEventListener('test', function(e) {\n"
                + "  log(t.offsetWidth);\n"
                + "});\n"
                + "t.dispatchEvent(new MouseEvent('test', { clientX: 10 }));\n");
    }

    /**
     * The properties of the load event of the window. Chrome and Edge do not reset them for this event; this is
     * different from the DOM Standard.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "0 null",
            CHROME = "2 [object Window]",
            EDGE = "2 [object Window]")
    @HtmlUnitNYI(CHROME = "0 null",
            EDGE = "0 null")
    public void stateAfterDispatchLoad() throws Exception {
        test("window.addEventListener('load', function(e) {\n"
                + "  setTimeout(function() { log(e.eventPhase + ' ' + e.currentTarget); }, 10);\n"
                + "});\n");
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
            + "function state(e, t) {\n"
            + "  return e.eventPhase + ' ' + (e.target === t) + ' ' + (e.srcElement === t)\n"
            + "      + ' ' + e.composedPath().length;\n"
            + "}\n"
            + script
            + "</script></body></html>";

        final WebDriver driver = getWebDriver();
        if (driver instanceof HtmlUnitDriver) {
            // like in the browsers, an exception does not stop the script
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }
}
