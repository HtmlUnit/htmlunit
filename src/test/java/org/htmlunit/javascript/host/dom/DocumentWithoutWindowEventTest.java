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
package org.htmlunit.javascript.host.dom;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for the event handlers of a document that has no window (e.g. created by {@link DOMParser}).
 *
 * @author Ronald Brill
 */
public class DocumentWithoutWindowEventTest extends WebDriverTestCase {

    /**
     * The handlers of the body do not replace the handlers of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "null", "null"})
    public void bodyHandlerAttributes() throws Exception {
        test("  var orig = function() {};\n"
                + "  window.onload = orig;\n"
                + "  var doc = new DOMParser().parseFromString('<body onload=\"log(1)\" onblur=\"log(2)\">', 'text/html');\n"
                + "  log(window.onload === orig);\n"
                + "  log(window.onblur);\n"
                + "  log(doc.body.onload);\n"
                + "  window.onload = null;\n");
    }

    /**
     * The handlers of the frameset do not replace the handlers of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void framesetHandlerAttributes() throws Exception {
        test("  var orig = function() {};\n"
                + "  window.onload = orig;\n"
                + "  var doc = new DOMParser().parseFromString('<frameset onload=\"log(1)\"></frameset>', 'text/html');\n"
                + "  log(window.onload === orig);\n"
                + "  window.onload = null;\n");
    }

    /**
     * The handlers of the body do not replace the handlers of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void bodyHandlerParseHTMLUnsafe() throws Exception {
        test("  Document.parseHTMLUnsafe('<body onload=\"log(1)\">');\n"
                + "  log(window.onload);\n");
    }

    /**
     * The property is ignored also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void bodyHandlerProperty() throws Exception {
        test("  var doc = document.implementation.createHTMLDocument('');\n"
                + "  doc.body.onfocus = function() {};\n"
                + "  log(window.onfocus);\n"
                + "  log(doc.body.onfocus);\n");
    }

    /**
     * Setting the attribute does not change the handler of the window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void bodyHandlerSetAttribute() throws Exception {
        test("  var doc = document.implementation.createHTMLDocument('');\n"
                + "  doc.body.setAttribute('onload', 'log(1)');\n"
                + "  log(window.onload);\n"
                + "  log(doc.body.onload);\n");
    }

    /**
     * The handler of an element is not executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void handlerAttributeIsNotExecuted() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<p id=p onclick=\"log(1)\">x</p>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  p.dispatchEvent(new Event('click'));\n"
                + "  log('done');\n");
    }

    /**
     * A function assigned to the property is executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("click")
    public void handlerProperty() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<p id=p onclick=\"log(1)\">x</p>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  p.onclick = function(e) { log(e.type); };\n"
                + "  p.dispatchEvent(new Event('click'));\n");
    }

    /**
     * A listener is executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("click")
    public void listener() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<p id=p onclick=\"log(1)\">x</p>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  p.addEventListener('click', function(e) { log(e.type); });\n"
                + "  p.dispatchEvent(new Event('click'));\n");
    }

    /**
     * The handler is executed if the element is part of the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void handlerAttributeAfterMove() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<p id=p onclick=\"log(1)\">x</p>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  document.body.appendChild(p);\n"
                + "  p.dispatchEvent(new Event('click'));\n");
    }

    /**
     * The handler of the copy is executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void handlerAttributeAfterImport() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<p id=p onclick=\"log(1)\">x</p>', 'text/html');\n"
                + "  var p = document.importNode(doc.getElementById('p'), true);\n"
                + "  p.dispatchEvent(new Event('click'));\n");
    }

    /**
     * The listeners are called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"click", "done"})
    public void clickMethod() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<p id=p onclick=\"log(1)\">x</p>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  p.addEventListener('click', function(e) { log(e.type); });\n"
                + "  p.click();\n"
                + "  log('done');\n");
    }

    /**
     * There is no navigation.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"click", "done"})
    public void clickAnchor() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<a id=p href=other.html>x</a>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  p.addEventListener('click', function(e) { log(e.type); });\n"
                + "  p.click();\n"
                + "  log('done');\n");
    }

    /**
     * The form is not submitted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"click", "done"})
    public void clickSubmitButton() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<form action=other.html><button id=p>x</button></form>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  doc.forms[0].onsubmit = function() { log('submit'); };\n"
                + "  p.addEventListener('click', function(e) { log(e.type); });\n"
                + "  p.click();\n"
                + "  log('done');\n");
    }

    /**
     * The state is changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"click true", "true"})
    public void clickCheckbox() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<input id=p type=checkbox>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  p.addEventListener('click', function(e) { log(e.type + ' ' + p.checked); });\n"
                + "  p.click();\n"
                + "  log(p.checked);\n");
    }

    /**
     * The state is restored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"click true", "false"})
    public void clickCheckboxPrevented() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<input id=p type=checkbox>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  p.addEventListener('click', function(e) { log(e.type + ' ' + p.checked); e.preventDefault(); });\n"
                + "  p.click();\n"
                + "  log(p.checked);\n");
    }

    /**
     * The listeners of the document and the form.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"form", "document"})
    public void documentListener() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<form><button id=p>x</button></form>', 'text/html');\n"
                + "  var p = doc.getElementById('p');\n"
                + "  doc.forms[0].addEventListener('test', function(e) { log('form'); });\n"
                + "  doc.addEventListener('test', function(e) { log('document'); });\n"
                + "  p.dispatchEvent(new Event('test', { bubbles: true }));\n");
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
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
