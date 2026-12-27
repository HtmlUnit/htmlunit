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
package org.htmlunit.javascript.host.worker;

import java.net.URL;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for the message events of a {@link Worker}; there are always two messages. The names of the tests end with
 * {@code InWorker} if the listeners are registered in the worker, and with {@code InPage} if they are registered at
 * the {@link Worker} object of the page.
 *
 * @author Ronald Brill
 */
public class WorkerMessageEventTest extends WebDriverTestCase {

    /**
     * A message posted to the worker. A listener registered with capture is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "capture"})
    public void captureListenerInWorker() throws Exception {
        testInWorker("self.addEventListener('message', function(e) { log('capture'); }, true);\n");
    }

    /**
     * A message posted to the worker. A listener registered with the option capture is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "capture"})
    public void captureOptionInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('capture'); }, { capture: true });\n");
    }

    /**
     * A message posted to the worker. The event handler is called in the order of the registration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "handler", "listener", "handler"})
    public void handlerAfterListenerInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('listener'); });\n"
                + "self.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted to the worker. The event handler is called in the order of the registration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"handler", "listener", "handler", "listener"})
    public void handlerBeforeListenerInWorker() throws Exception {
        testInWorker(
                "self.onmessage = function(e) { log('handler'); };\n"
                + "self.addEventListener('message', function(e) { log('listener'); });\n");
    }

    /**
     * A message posted to the worker. The event handler is called in the order of the registration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "handler", "second", "first", "handler", "second"})
    public void handlerBetweenListenersInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('first'); });\n"
                + "self.onmessage = function(e) { log('handler'); };\n"
                + "self.addEventListener('message', function(e) { log('second'); });\n");
    }

    /**
     * A message posted to the worker. A replaced event handler keeps its position.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"replaced", "listener", "replaced", "listener"})
    public void handlerReplacedInWorker() throws Exception {
        testInWorker(
                "self.onmessage = function(e) { log('handler'); };\n"
                + "self.addEventListener('message', function(e) { log('listener'); });\n"
                + "self.onmessage = function(e) { log('replaced'); };\n");
    }

    /**
     * A message posted to the worker. A removed event handler loses its position.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "again", "listener", "again"})
    public void handlerRemovedAndSetAgainInWorker() throws Exception {
        testInWorker(
                "self.onmessage = function(e) { log('handler'); };\n"
                + "self.addEventListener('message', function(e) { log('listener'); });\n"
                + "self.onmessage = null;\n"
                + "self.onmessage = function(e) { log('again'); };\n");
    }

    /**
     * A message posted to the worker. A removed event handler is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener"})
    public void handlerRemovedInWorker() throws Exception {
        testInWorker(
                "self.onmessage = function(e) { log('handler'); };\n"
                + "self.addEventListener('message', function(e) { log('listener'); });\n"
                + "self.onmessage = null;\n");
    }

    /**
     * A message posted to the worker. A listener registered with capture and an event handler.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "handler", "capture", "handler"})
    public void captureListenerAndHandlerInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('capture'); }, true);\n"
                + "self.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted to the worker. The listeners registered with capture are called first in Firefox only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener", "handler", "capture", "listener", "handler", "capture"},
            FF = {"capture", "listener", "handler", "capture", "listener", "handler"},
            FF_ESR = {"capture", "listener", "handler", "capture", "listener", "handler"})
    @HtmlUnitNYI(FF = {"listener", "handler", "capture", "listener", "handler", "capture"},
            FF_ESR = {"listener", "handler", "capture", "listener", "handler", "capture"})
    public void captureListenerLastInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('listener'); });\n"
                + "self.onmessage = function(e) { log('handler'); };\n"
                + "self.addEventListener('message', function(e) { log('capture'); }, true);\n");
    }

    /**
     * A message posted to the worker. The capture flag is part of the identity of a listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "called", "called", "called"})
    public void sameListenerWithAndWithoutCaptureInWorker() throws Exception {
        testInWorker(
                "var f = function(e) { log('called'); };\n"
                + "self.addEventListener('message', f);\n"
                + "self.addEventListener('message', f, true);\n"
                + "self.addEventListener('message', f);\n");
    }

    /**
     * A message posted to the worker. A listener can be an object with a method handleEvent().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"object", "object", "object", "object"})
    public void listenerObjectInWorker() throws Exception {
        testInWorker(
                "var o = { name: 'object', handleEvent: function(e) { log(this.name); } };\n"
                + "self.addEventListener('message', o);\n"
                + "self.addEventListener('message', o, true);\n");
    }

    /**
     * A message posted to the worker. A listener with the option once is called for the first message only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"once", "capture once", "listener", "listener"},
            FF = {"capture once", "once", "listener", "listener"},
            FF_ESR = {"capture once", "once", "listener", "listener"})
    public void onceOptionInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('once'); }, { once: true });\n"
                + "self.addEventListener('message', function(e) { log('capture once'); }, { "
                + "capture: true, once: true });\n"
                + "self.addEventListener('message', function(e) { log('listener'); });\n");
    }

    /**
     * A message posted to the worker. Only the listener with the same capture flag is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called 1", "called 2"})
    public void removeCaptureListenerInWorker() throws Exception {
        testInWorker(
                "var f = function(e) { log('called ' + e.data); };\n"
                + "self.addEventListener('message', f);\n"
                + "self.addEventListener('message', f, true);\n"
                + "self.removeEventListener('message', f, true);\n");
    }

    /**
     * A message posted to the worker. A listener removed by another listener is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener"})
    public void listenerRemovedByListenerInWorker() throws Exception {
        testInWorker(
                "var f = function(e) { log('removed'); };\n"
                + "self.addEventListener('message', function(e) { log('listener'); "
                + "self.removeEventListener('message', f); });\n"
                + "self.addEventListener('message', f);\n");
    }

    /**
     * A message posted to the worker. A listener added by another listener is called for the next message.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener", "added 2"})
    public void listenerAddedByListenerInWorker() throws Exception {
        testInWorker(
                "var f = function(e) { log('added ' + e.data); };\n"
                + "self.addEventListener('message', function(e) { log('listener'); "
                + "self.addEventListener('message', f); });\n");
    }

    /**
     * A message posted to the worker. The event handler is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener"})
    public void stopImmediatePropagationInListenerInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('listener'); "
                + "e.stopImmediatePropagation(); });\n"
                + "self.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted to the worker. The event handler stops the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"handler", "handler"})
    public void stopImmediatePropagationInHandlerInWorker() throws Exception {
        testInWorker(
                "self.onmessage = function(e) { log('handler'); e.stopImmediatePropagation(); };\n"
                + "self.addEventListener('message', function(e) { log('listener'); });\n");
    }

    /**
     * A message posted to the worker. A listener registered with capture stops the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "capture"})
    public void stopImmediatePropagationInCaptureListenerInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('capture'); "
                + "e.stopImmediatePropagation(); }, true);\n"
                + "self.addEventListener('message', function(e) { log('listener'); });\n"
                + "self.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted to the worker. Has no effect on the listeners of the same target.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second", "handler", "first", "second", "handler"})
    public void stopPropagationInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('first'); e.stopPropagation(); });\n"
                + "self.addEventListener('message', function(e) { log('second'); });\n"
                + "self.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted to the worker. An exception does not stop the other listeners.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second", "handler", "first", "second", "handler"})
    public void exceptionInListenerInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('first'); throw new Error('test'); });\n"
                + "self.addEventListener('message', function(e) { log('second'); });\n"
                + "self.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted to the worker. The {@code this} object of the listeners and the event handler.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true", "true"})
    public void thisObjectInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log(this === self); });\n"
                + "self.addEventListener('message', function(e) { log(this === self); }, true);\n"
                + "self.onmessage = function(e) { log(this === self); };\n");
    }

    /**
     * A message posted to the worker. The target of the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true", "true"})
    public void eventTargetInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log(e.target === self); "
                + "log(e.currentTarget === self); log(e.srcElement === self); });\n");
    }

    /**
     * A message posted to the worker. The phase of the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1", "true", "2", "1", "true", "0", "null", "0"})
    @HtmlUnitNYI(CHROME = {"2", "1", "true", "2", "1", "true", "2", "[object DedicatedWorkerGlobalScope]", "0"},
            EDGE = {"2", "1", "true", "2", "1", "true", "2", "[object DedicatedWorkerGlobalScope]", "0"},
            FF = {"2", "1", "true", "2", "1", "true", "2", "[object DedicatedWorkerGlobalScope]", "0"},
            FF_ESR = {"2", "1", "true", "2", "1", "true", "2", "[object DedicatedWorkerGlobalScope]", "0"})
    public void eventPhaseInWorker() throws Exception {
        testInWorker(
                "var ev;\n"
                + "self.addEventListener('message', function(e) {\n"
                + "  ev = e;\n"
                + "  log(e.eventPhase);\n"
                + "  log(e.composedPath().length);\n"
                + "  log(e.composedPath()[0] === self);\n"
                + "  if (e.data == 2) { return; }\n"
                + "  setTimeout(function() {\n"
                + "    log(ev.eventPhase);\n"
                + "    log(ev.currentTarget);\n"
                + "    log(ev.composedPath().length);\n"
                + "  }, 0);\n"
                + "});\n");
    }

    /**
     * A message posted to the worker. The properties of the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"message", "1", "false", "false", "true", "true", "true", "null", "0", "true", "[object MessageEvent]",
            "message", "2", "false", "false", "true", "true", "true", "null", "0", "true", "[object MessageEvent]"})
    public void eventPropertiesInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log(e.type); log(e.data); "
                + "log(e.bubbles); log(e.cancelable); log(e.isTrusted); log(e.origin === ''); "
                + "log(e.lastEventId === ''); log(e.source); log(e.ports.length); "
                + "log(e instanceof MessageEvent); log(e); });\n");
    }

    /**
     * A message posted to the worker. An event dispatched by a script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener", "handler", "capture", "listener", "handler", "capture", "listener", "handler",
            "capture"},
            FF = {"capture", "listener", "handler", "capture", "listener", "handler", "capture", "listener",
            "handler"},
            FF_ESR = {"capture", "listener", "handler", "capture", "listener", "handler", "capture", "listener",
            "handler"})
    @HtmlUnitNYI(FF = {"listener", "handler", "capture", "listener", "handler", "capture", "listener", "handler",
            "capture"},
            FF_ESR = {"listener", "handler", "capture", "listener", "handler", "capture", "listener", "handler",
            "capture"})
    public void dispatchEventInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', function(e) { log('listener'); });\n"
                + "self.onmessage = function(e) { log('handler'); };\n"
                + "self.addEventListener('message', function(e) { log('capture'); }, true);\n"
                + "self.dispatchEvent(new MessageEvent('message', { data: 'dispatched' }));\n");
    }

    /**
     * A message posted to the worker. The listener is removed if the signal is aborted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener"})
    public void handleSignalInWorker() throws Exception {
        testInWorker(
                "var c = new AbortController();\n"
                + "self.addEventListener('message', function(e) { log('aborted'); }, { "
                + "capture: true, signal: c.signal });\n"
                + "self.addEventListener('message', function(e) { log('listener'); });\n"
                + "c.abort();\n");
    }

    /**
     * A message posted to the worker. The value {@code null} is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"handler", "handler"})
    public void listenerNullInWorker() throws Exception {
        testInWorker(
                "self.addEventListener('message', null, true);\n"
                + "self.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted by the worker. A listener registered with capture is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "capture"})
    public void captureListenerInPage() throws Exception {
        testInPage("myWorker.addEventListener('message', function(e) { log('capture'); }, true);\n");
    }

    /**
     * A message posted by the worker. A listener registered with the option capture is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "capture"})
    public void captureOptionInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('capture'); }, { capture: true });\n");
    }

    /**
     * A message posted by the worker. The event handler is called in the order of the registration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "handler", "listener", "handler"})
    public void handlerAfterListenerInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('listener'); });\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted by the worker. The event handler is called in the order of the registration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"handler", "listener", "handler", "listener"})
    public void handlerBeforeListenerInPage() throws Exception {
        testInPage(
                "myWorker.onmessage = function(e) { log('handler'); };\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); });\n");
    }

    /**
     * A message posted by the worker. The event handler is called in the order of the registration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "handler", "second", "first", "handler", "second"})
    public void handlerBetweenListenersInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('first'); });\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n"
                + "myWorker.addEventListener('message', function(e) { log('second'); });\n");
    }

    /**
     * A message posted by the worker. A replaced event handler keeps its position.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"replaced", "listener", "replaced", "listener"})
    public void handlerReplacedInPage() throws Exception {
        testInPage(
                "myWorker.onmessage = function(e) { log('handler'); };\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); });\n"
                + "myWorker.onmessage = function(e) { log('replaced'); };\n");
    }

    /**
     * A message posted by the worker. A removed event handler loses its position.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "again", "listener", "again"})
    public void handlerRemovedAndSetAgainInPage() throws Exception {
        testInPage(
                "myWorker.onmessage = function(e) { log('handler'); };\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); });\n"
                + "myWorker.onmessage = null;\n"
                + "myWorker.onmessage = function(e) { log('again'); };\n");
    }

    /**
     * A message posted by the worker. A removed event handler is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener"})
    public void handlerRemovedInPage() throws Exception {
        testInPage(
                "myWorker.onmessage = function(e) { log('handler'); };\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); });\n"
                + "myWorker.onmessage = null;\n");
    }

    /**
     * A message posted by the worker. A listener registered with capture and an event handler.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "handler", "capture", "handler"})
    public void captureListenerAndHandlerInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('capture'); }, true);\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted by the worker. The listeners registered with capture are called first in Firefox only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener", "handler", "capture", "listener", "handler", "capture"},
            FF = {"capture", "listener", "handler", "capture", "listener", "handler"},
            FF_ESR = {"capture", "listener", "handler", "capture", "listener", "handler"})
    @HtmlUnitNYI(FF = {"listener", "handler", "capture", "listener", "handler", "capture"},
            FF_ESR = {"listener", "handler", "capture", "listener", "handler", "capture"})
    public void captureListenerLastInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('listener'); });\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n"
                + "myWorker.addEventListener('message', function(e) { log('capture'); }, true);\n");
    }

    /**
     * A message posted by the worker. The capture flag is part of the identity of a listener.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called", "called", "called", "called"})
    public void sameListenerWithAndWithoutCaptureInPage() throws Exception {
        testInPage(
                "var f = function(e) { log('called'); };\n"
                + "myWorker.addEventListener('message', f);\n"
                + "myWorker.addEventListener('message', f, true);\n"
                + "myWorker.addEventListener('message', f);\n");
    }

    /**
     * A message posted by the worker. A listener can be an object with a method handleEvent().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"object", "object", "object", "object"})
    public void listenerObjectInPage() throws Exception {
        testInPage(
                "var o = { name: 'object', handleEvent: function(e) { log(this.name); } };\n"
                + "myWorker.addEventListener('message', o);\n"
                + "myWorker.addEventListener('message', o, true);\n");
    }

    /**
     * A message posted by the worker. A listener with the option once is called for the first message only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"once", "capture once", "listener", "listener"},
            FF = {"capture once", "once", "listener", "listener"},
            FF_ESR = {"capture once", "once", "listener", "listener"})
    public void onceOptionInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('once'); }, { once: true });\n"
                + "myWorker.addEventListener('message', function(e) { log('capture once'); }, { "
                + "capture: true, once: true });\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); });\n");
    }

    /**
     * A message posted by the worker. Only the listener with the same capture flag is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"called 1", "called 2"})
    public void removeCaptureListenerInPage() throws Exception {
        testInPage(
                "var f = function(e) { log('called ' + e.data); };\n"
                + "myWorker.addEventListener('message', f);\n"
                + "myWorker.addEventListener('message', f, true);\n"
                + "myWorker.removeEventListener('message', f, true);\n");
    }

    /**
     * A message posted by the worker. A listener removed by another listener is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener"})
    public void listenerRemovedByListenerInPage() throws Exception {
        testInPage(
                "var f = function(e) { log('removed'); };\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); "
                + "myWorker.removeEventListener('message', f); });\n"
                + "myWorker.addEventListener('message', f);\n");
    }

    /**
     * A message posted by the worker. A listener added by another listener is called for the next message.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener", "added 2"})
    public void listenerAddedByListenerInPage() throws Exception {
        testInPage(
                "var f = function(e) { log('added ' + e.data); };\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); "
                + "myWorker.addEventListener('message', f); });\n");
    }

    /**
     * A message posted by the worker. The event handler is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener"})
    public void stopImmediatePropagationInListenerInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('listener'); "
                + "e.stopImmediatePropagation(); });\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted by the worker. The event handler stops the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"handler", "handler"})
    public void stopImmediatePropagationInHandlerInPage() throws Exception {
        testInPage(
                "myWorker.onmessage = function(e) { log('handler'); e.stopImmediatePropagation(); };\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); });\n");
    }

    /**
     * A message posted by the worker. A listener registered with capture stops the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"capture", "capture"})
    public void stopImmediatePropagationInCaptureListenerInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('capture'); "
                + "e.stopImmediatePropagation(); }, true);\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); });\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted by the worker. Has no effect on the listeners of the same target.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second", "handler", "first", "second", "handler"})
    public void stopPropagationInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('first'); e.stopPropagation(); });\n"
                + "myWorker.addEventListener('message', function(e) { log('second'); });\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted by the worker. An exception does not stop the other listeners.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second", "handler", "first", "second", "handler"})
    public void exceptionInListenerInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('first'); "
                + "throw new Error('test'); });\n"
                + "myWorker.addEventListener('message', function(e) { log('second'); });\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * A message posted by the worker. The {@code this} object of the listeners and the event handler.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true", "true"})
    public void thisObjectInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log(this === myWorker); });\n"
                + "myWorker.addEventListener('message', function(e) { log(this === myWorker); }, true);\n"
                + "myWorker.onmessage = function(e) { log(this === myWorker); };\n");
    }

    /**
     * A message posted by the worker. The target of the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true", "true"})
    public void eventTargetInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log(e.target === myWorker); "
                + "log(e.currentTarget === myWorker); log(e.srcElement === myWorker); });\n");
    }

    /**
     * A message posted by the worker. The phase of the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1", "true", "2", "1", "true", "0", "null", "0"})
    @HtmlUnitNYI(CHROME = {"2", "1", "true", "2", "1", "true", "2", "[object Worker]", "0"},
            EDGE = {"2", "1", "true", "2", "1", "true", "2", "[object Worker]", "0"},
            FF = {"2", "1", "true", "2", "1", "true", "2", "[object Worker]", "0"},
            FF_ESR = {"2", "1", "true", "2", "1", "true", "2", "[object Worker]", "0"})
    public void eventPhaseInPage() throws Exception {
        testInPage(
                "var ev;\n"
                + "myWorker.addEventListener('message', function(e) {\n"
                + "  ev = e;\n"
                + "  log(e.eventPhase);\n"
                + "  log(e.composedPath().length);\n"
                + "  log(e.composedPath()[0] === myWorker);\n"
                + "  if (e.data == 2) { return; }\n"
                + "  setTimeout(function() {\n"
                + "    log(ev.eventPhase);\n"
                + "    log(ev.currentTarget);\n"
                + "    log(ev.composedPath().length);\n"
                + "  }, 0);\n"
                + "});\n");
    }

    /**
     * A message posted by the worker. The properties of the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"message", "1", "false", "false", "true", "true", "true", "null", "0", "true", "[object MessageEvent]",
            "message", "2", "false", "false", "true", "true", "true", "null", "0", "true", "[object MessageEvent]"})
    public void eventPropertiesInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log(e.type); log(e.data); "
                + "log(e.bubbles); log(e.cancelable); log(e.isTrusted); log(e.origin === ''); "
                + "log(e.lastEventId === ''); log(e.source); log(e.ports.length); "
                + "log(e instanceof MessageEvent); log(e); });\n");
    }

    /**
     * A message posted by the worker. An event dispatched by a script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"listener", "handler", "capture", "listener", "handler", "capture", "listener", "handler",
            "capture"},
            FF = {"capture", "listener", "handler", "capture", "listener", "handler", "capture", "listener",
            "handler"},
            FF_ESR = {"capture", "listener", "handler", "capture", "listener", "handler", "capture", "listener",
            "handler"})
    @HtmlUnitNYI(FF = {"listener", "handler", "capture", "listener", "handler", "capture", "listener", "handler",
            "capture"},
            FF_ESR = {"listener", "handler", "capture", "listener", "handler", "capture", "listener", "handler",
            "capture"})
    public void dispatchEventInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', function(e) { log('listener'); });\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n"
                + "myWorker.addEventListener('message', function(e) { log('capture'); }, true);\n"
                + "myWorker.dispatchEvent(new MessageEvent('message', { data: 'dispatched' }));\n");
    }

    /**
     * A message posted by the worker. The listener is removed if the signal is aborted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "listener"})
    public void handleSignalInPage() throws Exception {
        testInPage(
                "var c = new AbortController();\n"
                + "myWorker.addEventListener('message', function(e) { log('aborted'); }, { "
                + "capture: true, signal: c.signal });\n"
                + "myWorker.addEventListener('message', function(e) { log('listener'); });\n"
                + "c.abort();\n");
    }

    /**
     * A message posted by the worker. The value {@code null} is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"handler", "handler"})
    public void listenerNullInPage() throws Exception {
        testInPage(
                "myWorker.addEventListener('message', null, true);\n"
                + "myWorker.onmessage = function(e) { log('handler'); };\n");
    }

    /**
     * Posts two messages to the worker, the listeners are registered in the worker.
     *
     * @param script the script registering the listeners
     * @throws Exception if the test fails
     */
    private void testInWorker(final String script) throws Exception {
        test("myWorker.onmessage = function(e) { log(e.data); };\n"
                + "myWorker.postMessage(1);\n"
                + "myWorker.postMessage(2);\n",
                "function log(msg) { postMessage('' + msg); }\n" + script);
    }

    /**
     * The worker posts two messages, the listeners are registered in the page.
     *
     * @param script the script registering the listeners
     * @throws Exception if the test fails
     */
    private void testInPage(final String script) throws Exception {
        test(script, "postMessage(1);\npostMessage(2);\n");
    }

    /**
     * Starts the worker and verifies the log.
     *
     * @param pageScript the script executed in the page after the start of the worker
     * @param workerScript the script of the worker
     * @throws Exception if the test fails
     */
    private void test(final String pageScript, final String workerScript) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var myWorker = new Worker('worker.js');\n"
            + pageScript
            + "</script></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerScript, MimeType.TEXT_JAVASCRIPT);

        final WebDriver driver = getWebDriver();
        if (driver instanceof HtmlUnitDriver) {
            // like in the browsers, an exception does not stop the other listeners
            getWebClient().getOptions().setThrowExceptionOnScriptError(false);
        }

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }
}
