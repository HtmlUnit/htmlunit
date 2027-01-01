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
package org.htmlunit.javascript.host.worker;

import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Unit tests for {@code Worker}.
 *
 * @author Marc Guillemot
 * @author Ronald Brill
 */
public class WorkerTest extends WebDriverTestCase {
    private static final String PROBE_JS
                = "  var s = '3\u00C3\u00AE\u00C2\u00A6';\n"
                        + "  postMessage(String(s.length));\n";
    private static final String BOM = "\uFEFF";


    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:worker loaded")
    public void postMessageFromWorker() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received:' + e.data);\n"
            + "  };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('worker loaded');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * A page must not be able to start a worker from another origin; the worker script would
     * run with the origin of the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "SecurityError/DOMException",
            FF = "error",
            FF_ESR = "error")
    public void workerFromOtherOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('" + URL_THIRD + "worker.js');\n"
            + "  myWorker.onmessage = function(e) { log('Received:' + e.data); };\n"
            + "  myWorker.onerror = function(e) { log('error'); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "fetch('" + URL_FIRST + "secret.txt')\n"
            + "  .then(r => r.text())\n"
            + "  .then(t => postMessage(t))\n"
            + "  .catch(e => postMessage('failed'));\n";

        getMockWebConnection().setResponse(new URL(URL_THIRD, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "secret.txt"), "the-secret", MimeType.TEXT_PLAIN);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * A page must not be able to start a worker from another port (another origin).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "SecurityError/DOMException",
            FF = "error",
            FF_ESR = "error")
    public void workerFromOtherPort() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('http://localhost:" + (PORT + 1) + "/worker.js');\n"
            + "  myWorker.onmessage = function(e) { log('Received:' + e.data); };\n"
            + "  myWorker.onerror = function(e) { log('error'); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The worker script is fetched in mode same-origin; a redirect to another origin is a network error.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void workerRedirectToOtherOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('redirect.js');\n"
            + "  myWorker.onmessage = function(e) { log('Received:' + e.data); };\n"
            + "  myWorker.onerror = function(e) { log('error'); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "redirect.js"), "", 302, "Found", null,
                List.of(new NameValuePair("Location", URL_THIRD + "worker.js")));
        getMockWebConnection().setResponse(new URL(URL_THIRD, "worker.js"),
                "postMessage('from other origin');", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * A redirect to the same origin is fine; the location of the worker is the url after the redirect.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:/second/worker.js")
    public void workerRedirectSameOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('redirect.js');\n"
            + "  myWorker.onmessage = function(e) { log('Received:' + e.data); };\n"
            + "  myWorker.onerror = function(e) { log('error'); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "redirect.js"), "", 302, "Found", null,
                List.of(new NameValuePair("Location", URL_SECOND + "worker.js")));
        getMockWebConnection().setResponse(new URL(URL_SECOND, "worker.js"),
                "postMessage(location.pathname);", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The origin of a worker is the origin of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void workerOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log(e.data[0] === window.origin);\n"
            + "    log(e.data[1] === window.origin);\n"
            + "  };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"),
                "postMessage([self.origin, location.origin]);", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * A worker created from a data: url has a new opaque origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:null null")
    public void workerFromDataUrlOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('data:text/javascript,"
            + "postMessage(self.origin + \\' \\' + location.origin)');\n"
            + "  myWorker.onmessage = function(e) { log('Received:' + e.data); };\n"
            + "  myWorker.onerror = function(e) { log('error'); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The origin of a worker created from a blob: url is the origin of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void workerFromBlobUrlOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var blob = new Blob(['postMessage(self.origin)'], { type: 'text/javascript' });\n"
            + "  var myWorker = new Worker(URL.createObjectURL(blob));\n"
            + "  myWorker.onmessage = function(e) { log(e.data === window.origin); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * A sandboxed iframe (without allow-same-origin) has an opaque origin and can not start a worker
     * from the origin of the url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "SecurityError",
            FF = {"created", "error"},
            FF_ESR = {"created", "error"})
    public void workerFromSandboxedIframe() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "window.onmessage = function(e) { log(e.data); };\n"
            + "</script>\n"
            + "<iframe sandbox='allow-scripts' src='frame.html'></iframe>\n"
            + "</body></html>\n";

        final String frame = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "try {\n"
            + "  var myWorker = new Worker('" + URL_FIRST + "worker.js');\n"
            + "  myWorker.onerror = function(e) { parent.postMessage('error', '*'); };\n"
            + "  parent.postMessage('created', '*');\n"
            + "} catch(e) { parent.postMessage(e.name, '*'); }\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), frame);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"),
                "postMessage('started');", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The location of the worker is not changed by importScripts().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:true")
    public void workerLocationAfterImportScripts() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) { log('Received:' + e.data); };\n"
            + "  myWorker.onerror = function(e) { log('error'); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"),
                "var before = location.href;\n"
                + "importScripts('lib.js');\n"
                + "postMessage(before === location.href);\n", MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "lib.js"),
                "var lib = 1;", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The scripts loaded by importScripts() are not restricted to the origin of the worker.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:lib loaded")
    public void importScriptsFromOtherOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) { log('Received:' + e.data); };\n"
            + "  myWorker.onerror = function(e) { log('error'); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"),
                "importScripts('" + URL_THIRD + "lib.js');\n"
                + "postMessage(libValue);\n", MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_THIRD, "lib.js"),
                "var libValue = 'lib loaded';", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The worker is created inside a function; HtmlUnit was using the scope of the function call
     * as parent scope of the worker and the messages were never delivered.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:worker loaded")
    public void postMessageFromWorkerCreatedInFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "function startWorker() {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received:' + e.data);\n"
            + "  };\n"
            + "}\n"
            + "try {\n"
            + "  startWorker();\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('worker loaded');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:worker loaded")
    public void postMessageFromWorker2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.addEventListener('message', (e) => {\n"
            + "    log('Received:' + e.data);\n"
            + "  });\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('worker loaded');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received: Result = 15")
    public void postMessageToWorker() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received: ' + e.data);\n"
            + "  };\n"
            + "  setTimeout(function() { myWorker.postMessage([5, 3]);}, 10);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "onmessage = function(e) {\n"
                + "  var workerResult = 'Result = ' + (e.data[0] * e.data[1]);\n"
                + "  postMessage(workerResult);\n"
                + "}\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The origin of a message from a worker to its owner is the empty string.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("origin: []")
    public void postMessageFromWorkerOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('origin: [' + e.origin + ']');\n"
            + "  };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('worker loaded');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The origin of a message from the owner to a worker is the empty string.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received: origin: []")
    public void postMessageToWorkerOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received: ' + e.data);\n"
            + "  };\n"
            + "  setTimeout(function() { myWorker.postMessage('hello');}, 10);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "onmessage = function(e) {\n"
                + "  postMessage('origin: [' + e.origin + ']');\n"
                + "}\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("start worker in imported script1 in imported script2 end worker")
    public void importScripts() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    document.title += e.data;\n"
            + "  };\n"
            + "} catch(e) { document.title += ' exception'; }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('start worker');\n"
                + "importScripts('scriptToImport1.js', 'scriptToImport2.js');\n"
                + "postMessage(' end worker');\n";

        final String scriptToImportJs1 = "postMessage(' in imported script1');\n";
        final String scriptToImportJs2 = "postMessage(' in imported script2');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "scriptToImport1.js"), scriptToImportJs1,
                                                    MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "scriptToImport2.js"), scriptToImportJs2,
                                                    MimeType.TEXT_JAVASCRIPT);

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("start worker import exception end worker")
    public void importScriptsWrongContentType() throws Exception {
        importScripts(MimeType.TEXT_HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("start worker in imported script1 end worker")
    public void importScriptsContentType() throws Exception {
        importScripts("application/ecmascript");
        importScripts("application/javascript");
        importScripts("application/x-ecmascript");
        importScripts("application/x-javascript");
        importScripts(MimeType.TEXT_JAVASCRIPT);
        importScripts("text/javascript");
        importScripts("text/javascript1.0");
        importScripts("text/javascript1.1");
        importScripts("text/javascript1.2");
        importScripts("text/javascript1.3");
        importScripts("text/javascript1.4");
        importScripts("text/javascript1.5");
        importScripts("text/jscript");
        importScripts("text/livescript");
        importScripts("text/x-ecmascript");
        importScripts("text/x-javascript");
    }

    private void importScripts(final String contentType) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    document.title += e.data;\n"
            + "  };\n"
            + "} catch(e) { document.title += ' exception'; }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('start worker');\n"
                + "try {\n"
                + "  importScripts('scriptToImport1.js');\n"
                + "} catch(e) { postMessage(' import exception'); }\n"
                + "postMessage(' end worker');\n";

        final String scriptToImportJs1 = "postMessage(' in imported script1');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);
        getMockWebConnection().setResponse(new URL(URL_FIRST, "scriptToImport1.js"), scriptToImportJs1,
                contentType);

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DedicatedWorkerGlobalScope] [object DedicatedWorkerGlobalScope] true")
    public void thisAndSelf() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    document.title += e.data;\n"
            + "  };\n"
            + "} catch(e) { document.tilte += ' exception'; }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage(' ' + this);\n"
                + "postMessage(' ' + self);\n"
                + "postMessage(' ' + (this == self));\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createFromPrototypeAndDefineProperty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "var f = function() {};\n"
            + "f.prototype = Object.create(window.Worker.prototype);\n"
            + "try {\n"
            + "  f.prototype['onmessage'] = function() {};\n"
            + "  log('no exception');\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function")
    public void onmessageFunction() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><script>\n"
                + LOG_TITLE_FUNCTION
                + "  var myWorker = new Worker('worker.js');\n"
                + "  myWorker.onmessage = function(e) {};\n"
                + "  log(typeof myWorker.onmessage);\n"
                + "</script></body></html>\n";
        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void onmessageNumber() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><script>\n"
                + LOG_TITLE_FUNCTION
                + "  var myWorker = new Worker('worker.js');\n"
                + "  try {\n"
                + "    myWorker.onmessage = 17;\n"
                + "    log(myWorker.onmessage);\n"
                + "  } catch(e) { log('exception ' + e.name); }\n"
                + "</script></body></html>\n";
        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void onmessageString() throws Exception {
        final String html = "<html><body><script>\n"
                + LOG_TITLE_FUNCTION
                + "  var myWorker = new Worker('worker.js');\n"
                + "  try {\n"
                + "    myWorker.onmessage = 'HtmlUnit';\n"
                + "    log(myWorker.onmessage);\n"
                + "  } catch(e) { log('exception ' + e.name); }\n"
                + "</script></body></html>\n";
        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SGVsbG8gV29ybGQh", "Hello\\sWorld!"})
    public void atob() throws Exception {
        final String workerJs
            = "  var data = btoa('Hello World!');\n"
            + "  postMessage(data);\n"
            + "  postMessage(atob(data));\n";
        testJs(workerJs);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"exception", "exception"})
    public void atobUnicode() throws Exception {
        final String workerJs
            = "  try {\n"
            + "    btoa('I \\u2661 Unicode!');\n"
            + "  } catch(e) {postMessage('exception')}\n"
            + "  try {\n"
            + "    atob('I \\u2661 Unicode!');\n"
            + "  } catch(e) {postMessage('exception')}\n";
        testJs(workerJs);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"M8OuwqY=", "3\u00C3\u00AE\u00C2\u00A6"})
    public void atobUnicodeOutput() throws Exception {
        final String workerJs
            = "  var data = btoa('3\\u00C3\\u00AE\\u00C2\\u00A6');\n"
            + "  postMessage(data);\n"
            + "  postMessage(atob(data));\n";
        testJs(workerJs);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"CSAe", "\\t\\s\\u001e"})
    public void atobControlChar() throws Exception {
        final String workerJs
            = "  var data = btoa('\\t \\u001e');\n"
            + "  postMessage(data);\n"
            + "  postMessage(atob(data));\n";
        testJs(workerJs);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"bnVsbA==", "null"})
    public void atobNull() throws Exception {
        final String workerJs
            = "  var data = btoa(null);\n"
            + "  postMessage(data);\n"
            + "  postMessage(atob(data));\n";
        testJs(workerJs);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"dW5kZWZpbmVk", "undefined"})
    public void atobUndefined() throws Exception {
        final String workerJs
            = "  var data = btoa(undefined);\n"
            + "  postMessage(data);\n"
            + "  postMessage(atob(data));\n";
        testJs(workerJs);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"object", "true"})
    public void globalThis() throws Exception {
        final String workerJs
            = "  try {\n"
            + "    postMessage(typeof globalThis);\n"
            + "    postMessage(self === globalThis);\n"
            + "  } catch(e) { postMessage('globalThis is undefined'); }";
        testJs(workerJs);
    }

    private void testJs(final String workerJs) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log(e.data);\n"
            + "  };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "Received:worker loaded",
            FF = "error",
            FF_ESR = "error")
    public void workerCodeWithWrongMimeType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received:' + e.data);\n"
            + "  };\n"
            + "  myWorker.onerror = function(e) { log(e.type); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('worker loaded');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, MimeType.TEXT_HTML);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "Received:worker loaded",
            FF = "error",
            FF_ESR = "error")
    public void workerCodeWithoutMimeType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received:' + e.data);\n"
            + "  };\n"
            + "  myWorker.onerror = function(e) { log(e.type); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('worker loaded');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs, null);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:worker loaded")
    public void workerCodeMimeTypeWithCharset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received:' + e.data);\n"
            + "  };\n"
            + "  myWorker.onerror = function(e) { log(e.type); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        final String workerJs = "postMessage('worker loaded');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), workerJs,
                "Text/JavaScript; charset=UTF-8");

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The mime type of a blob is not checked.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Received:worker loaded")
    public void workerCodeFromBlobWithWrongMimeType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var myWorker = new Worker(URL.createObjectURL(\n"
            + "      new Blob([\"postMessage('worker loaded');\"], { type: 'text/html' })));\n"
            + "  myWorker.onmessage = function(e) {\n"
            + "    log('Received:' + e.data);\n"
            + "  };\n"
            + "  myWorker.onerror = function(e) { log(e.type); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The error event is not fired while the script creating the worker is running.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"registered", "error"})
    public void errorEventHandlerRegisteredLate() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<meta http-equiv='Content-Security-Policy' content=\"worker-src 'none'\">\n"
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var myWorker = new Worker('worker.js');\n"
            + "var end = Date.now() + 200;\n"
            + "while (Date.now() < end) { }\n"
            + "myWorker.onerror = function(e) { log(e.type); };\n"
            + "log('registered');\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), "", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * The error event is not fired while the script creating the worker is running.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"registered", "error"})
    public void errorEventListenerRegisteredLate() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<meta http-equiv='Content-Security-Policy' content=\"worker-src 'none'\">\n"
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var myWorker = new Worker('worker.js');\n"
            + "var end = Date.now() + 200;\n"
            + "while (Date.now() < end) { }\n"
            + "myWorker.addEventListener('error', function(e) { log(e.type); });\n"
            + "log('registered');\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), "", MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    private void testJsBytes(final Charset bytesCharset, final String contentType) throws Exception {
        testJsBytes(PROBE_JS, bytesCharset, contentType);
    }

    private void testJsBytes(final String workerJs, final Charset bytesCharset,
        final String contentType) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script async>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "try {\n"
            + "  var myWorker = new Worker('worker.js');\n"
            + "  myWorker.onmessage = function(e) { log(e.data); };\n"
            // a script that can not be parsed fires an error event; this makes the result
            // visible (an empty title can not be waited for)
            + "  myWorker.onerror = function(e) { log('error'); };\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"),
                workerJs.getBytes(bytesCharset), 200, "OK", contentType,
                Collections.<NameValuePair>emptyList());

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /** Latin-1 bytes, no charset in header. */
    @Test
    @Alerts("3")
    public void latin1BytesNoCharset() throws Exception {
        testJsBytes(StandardCharsets.ISO_8859_1, "text/javascript");
    }

    /** Latin-1 bytes, header says Latin-1. Does Firefox still force UTF-8? */
    @Test
    @Alerts(DEFAULT = "5",
            FF = "3",
            FF_ESR = "3")
    public void latin1BytesLatin1Header() throws Exception {
        testJsBytes(StandardCharsets.ISO_8859_1, "text/javascript;charset=ISO-8859-1");
    }

    /** UTF-8 bytes, header says UTF-8: the well-defined case, all browsers agree. */
    @Test
    @Alerts("5")
    public void utf8BytesUtf8Header() throws Exception {
        testJsBytes(StandardCharsets.UTF_8, "text/javascript;charset=UTF-8");
    }

    /**
     * UTF-8 bytes, header says Latin-1: mirror of {@link #latin1BytesLatin1Header()}.
     * The probe is 9 bytes in UTF-8. Honoring the header gives 9 chars, forcing UTF-8 gives 5.
     */
    @Test
    @Alerts(DEFAULT = "9",
            FF = "5",
            FF_ESR = "5")
    public void utf8BytesLatin1Header() throws Exception {
        testJsBytes(StandardCharsets.UTF_8, "text/javascript;charset=ISO-8859-1");
    }

    /**
     * The windows-1252 byte 0x80 (euro sign), header says ISO-8859-1.
     * Per the Encoding Standard the label iso-8859-1 means windows-1252, so a browser that
     * honors the header decodes 0x80 as U+20AC (8364). A browser that forces UTF-8 sees an
     * invalid byte and produces U+FFFD (65533).
     */
    @Test
    @Alerts(DEFAULT = "8364",
            FF = "65533",
            FF_ESR = "65533")
    public void windows1252EuroWithLatin1Header() throws Exception {
        final String workerJs
            = "  var s = '\u20AC';\n"
            + "  postMessage(String(s.charCodeAt(0)));\n";
        testJsBytes(workerJs, Charset.forName("windows-1252"), "text/javascript;charset=ISO-8859-1");
    }

    /**
     * UTF-8 BOM, no charset in the header.
     * Everything decodes as UTF-8 here anyway, so this mainly guards against a BOM
     * breaking the default path.
     */
    @Test
    @Alerts("5")
    public void utf8BomNoCharset() throws Exception {
        testJsBytes(BOM + PROBE_JS, StandardCharsets.UTF_8, "text/javascript");
    }

    /**
     * UTF-8 BOM, header says ISO-8859-1. Does the BOM beat the header?
     * If the header won, the BOM bytes EF BB BF would become three Latin-1 chars,
     * which is a syntax error, so nothing would be posted.
     */
    @Test
    @Alerts("5")
    public void utf8BomLatin1Header() throws Exception {
        testJsBytes(BOM + PROBE_JS, StandardCharsets.UTF_8, "text/javascript;charset=ISO-8859-1");
    }

    /**
     * UTF-16LE BOM, no charset in the header.
     * The HTML spec decodes classic worker scripts as UTF-8 only, with no UTF-16 sniffing,
     * so a spec-following browser should fail to parse the script (error event).
     * Unverified, so run it in the real browsers and adjust.
     */
    @Test
    @Alerts(DEFAULT = "5",
            FF = "error",
            FF_ESR = "error")
    @HtmlUnitNYI(FF = "5",
            FF_ESR = "5")
    public void utf16BomNoCharset() throws Exception {
        testJsBytes(BOM + PROBE_JS, StandardCharsets.UTF_16LE, "text/javascript");
    }
}
