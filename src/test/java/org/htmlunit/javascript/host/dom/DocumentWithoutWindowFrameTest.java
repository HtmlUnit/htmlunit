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
 * Tests for the frames of a document that has no window (e.g. created by {@link DOMParser}).
 *
 * @author Ronald Brill
 */
public class DocumentWithoutWindowFrameTest extends WebDriverTestCase {

    /**
     * The iframe is part of the document but has no window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a<iframe src=\"x\"></iframe>b")
    public void parseFromStringIframe() throws Exception {
        test("  var doc = new DOMParser().parseFromString('a<iframe src=\"x\"></iframe>b', 'text/html');\n"
                + "  log(doc.body.innerHTML);\n");
    }

    /**
     * There is neither a window nor a document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void parseFromStringIframeWindow() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<iframe src=x></iframe>', 'text/html');\n"
                + "  var frame = doc.querySelector('iframe');\n"
                + "  log(frame.contentWindow);\n"
                + "  log(frame.contentDocument);\n");
    }

    /**
     * There is neither a window nor a document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLFrameElement]", "null", "null"})
    public void parseFromStringFrameset() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<frameset><frame src=x></frameset>', 'text/html');\n"
                + "  var frame = doc.querySelector('frame');\n"
                + "  log(frame);\n"
                + "  log(frame.contentWindow);\n"
                + "  log(frame.contentDocument);\n");
    }

    /**
     * The iframe is part of the document but has no window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "null"})
    public void parseHTMLUnsafeIframe() throws Exception {
        test("  var doc = Document.parseHTMLUnsafe('<iframe src=x></iframe>');\n"
                + "  log(doc.querySelectorAll('iframe').length);\n"
                + "  log(doc.querySelector('iframe').contentWindow);\n");
    }

    /**
     * The iframe is added with innerHTML.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "null", "0"})
    public void createHTMLDocumentInnerHTML() throws Exception {
        test("  var doc = document.implementation.createHTMLDocument('');\n"
                + "  doc.body.innerHTML = '<iframe srcdoc=a></iframe>';\n"
                + "  log(doc.body.childNodes.length);\n"
                + "  log(doc.body.firstChild.contentWindow);\n"
                + "  doc.body.innerHTML = '';\n"
                + "  log(doc.body.childNodes.length);\n");
    }

    /**
     * The iframe is created by the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void createHTMLDocumentCreateElement() throws Exception {
        test("  var doc = document.implementation.createHTMLDocument('');\n"
                + "  var frame = doc.createElement('iframe');\n"
                + "  doc.body.appendChild(frame);\n"
                + "  log(frame.contentWindow);\n");
    }

    /**
     * Nothing is loaded if the attributes are changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"x", "a", "false", "null"})
    public void changeAttributes() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<iframe></iframe>', 'text/html');\n"
                + "  var frame = doc.querySelector('iframe');\n"
                + "  frame.src = 'x';\n"
                + "  frame.srcdoc = 'a';\n"
                + "  log(frame.getAttribute('src'));\n"
                + "  log(frame.srcdoc);\n"
                + "  frame.removeAttribute('src');\n"
                + "  log(frame.hasAttribute('src'));\n"
                + "  log(frame.contentWindow);\n");
    }

    /**
     * The iframe is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void removeFrame() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<iframe src=x></iframe>', 'text/html');\n"
                + "  var frame = doc.querySelector('iframe');\n"
                + "  frame.remove();\n"
                + "  log(doc.querySelectorAll('iframe').length);\n");
    }

    /**
     * A copy has no window also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void cloneFrame() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<iframe src=x></iframe>', 'text/html');\n"
                + "  log(doc.body.cloneNode(true).firstChild.contentWindow);\n"
                + "  log(doc.importNode(doc.body.firstChild).contentWindow);\n");
    }

    /**
     * There is a window as soon as the iframe is part of the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null 0", "[object Window] 1"})
    public void moveToPage() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<iframe></iframe>', 'text/html');\n"
                + "  var frame = doc.querySelector('iframe');\n"
                + "  log(frame.contentWindow + ' ' + window.length);\n"
                + "  document.body.appendChild(frame);\n"
                + "  log(frame.contentWindow + ' ' + window.length);\n");
    }

    /**
     * There is a window as soon as the iframe is part of the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDocument]", "1"})
    public void importIntoPage() throws Exception {
        test("  var doc = new DOMParser().parseFromString('<iframe></iframe>', 'text/html');\n"
                + "  var frame = document.importNode(doc.body.firstChild, true);\n"
                + "  document.body.appendChild(frame);\n"
                + "  log(frame.contentDocument);\n"
                + "  log(window.length);\n");
    }

    /**
     * The content is loaded as soon as the iframe is part of the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"loaded", "content"})
    public void moveToPageLoadsContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var doc = new DOMParser().parseFromString('<p><iframe srcdoc=content></iframe></p>', 'text/html');\n"
            + "  var frame = doc.querySelector('iframe');\n"
            + "  frame.onload = function() {\n"
            + "    log('loaded');\n"
            + "    log(frame.contentDocument.body.textContent);\n"
            + "  };\n"
            + "  document.body.appendChild(doc.body.firstChild);\n"
            + "</script></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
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
