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
 * Tests for {@link Text}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 */
public class TextTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Text]")
    public void simpleScriptable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      log(document.body.firstChild);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'> </body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abcd")
    public void wholeText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myId');\n"
            + "  log(div.firstChild.wholeText);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myId'>abcd</div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void text() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myId');\n"
            + "  log(div.firstChild.text);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myId'>abcd</div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "4", "456"})
    public void splitText2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + "  function test() {\n"
            + "    var div = document.getElementById('myDiv');\n"
            + "    div.appendChild(document.createElement('a'));\n"
            + "    var text = document.createTextNode('123456');\n"
            + "    div.appendChild(text);\n"
            + "    div.appendChild(document.createElement('hr'));\n"
            + "    alert(div.childNodes.length);\n"
            + "    text.splitText(3);\n"
            + "    alert(div.childNodes.length);\n"
            + "    alert(div.childNodes.item(2).nodeValue);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myDiv'></div>\n"
            + "</body></html>";

        loadPageWithAlerts2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"abcdef", "abcdef", "abcdef", "abcdefx", "ghi", "abcdefx"})
    public void wholeTextAdjacentNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var p = document.getElementById('tester');\n"
            + "    var first = p.firstChild;\n"
            + "    log(first.wholeText);\n"
            + "    var second = first.splitText(3);\n"
            + "    log(first.wholeText);\n"
            + "    log(second.wholeText);\n"
            + "    p.insertBefore(document.createTextNode('x'), second.nextSibling);\n"
            + "    log(first.wholeText);\n"
            + "    log(p.lastChild.wholeText);\n"
            + "    p.insertBefore(document.createComment('c'), p.lastChild);\n"
            + "    log(second.wholeText);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><p id='tester'>abcdef<b>b</b>ghi</p></body></html>";

        loadPageVerifyTitle2(html);
    }
}
