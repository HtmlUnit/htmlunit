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
package org.htmlunit.html;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for {@link HtmlSearch}.
 *
 * @author Ronald Brill
 */
public class HtmlSearchTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLElement]", "SEARCH", "search", "http://www.w3.org/1999/xhtml", "block", "[object HTMLElement]"})
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var elem = document.getElementById('myId');\n"
            + "    log(elem);\n"
            + "    log(elem.tagName);\n"
            + "    log(elem.localName);\n"
            + "    log(elem.namespaceURI);\n"
            + "    log(getComputedStyle(elem).display);\n"
            + "    log(document.createElement('search'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "  <search id='myId'><input type='search'></search>\n"
            + "</body></html>";

        final WebDriver driver = loadPageVerifyTitle2(html);
        if (driver instanceof HtmlUnitDriver) {
            final HtmlPage page = (HtmlPage) getEnclosedPage();
            assertTrue(HtmlSearch.class.isInstance(page.getHtmlElementById("myId")));
        }
    }

    /**
     * Loads the body and logs the resulting structure.
     *
     * @param body the content of the element with the id 'tester'
     * @throws Exception if the test fails
     */
    private void structure(final String body) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('tester').innerHTML);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>"
            + "<div id='tester'>" + body + "</div>"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<p>a</p><search>b</search>c<p></p>")
    public void closesParagraph() throws Exception {
        structure("<p>a<search>b</search>c</p>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<search><p>a</p></search>b")
    public void endTagClosesParagraph() throws Exception {
        structure("<search><p>a</search>b");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<search>a<search>b</search>c</search>d")
    public void nested() throws Exception {
        structure("<search>a<search>b</search>c</search>d");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a<b>b</b>")
    public void endTagOnly() throws Exception {
        structure("a</search><b>b</b>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<search><form><input name=\"q\"></form></search>")
    public void form() throws Exception {
        structure("<search><form><input name='q'></form></search>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a\\nb\\nc")
    public void innerText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    log(document.getElementById('tester').innerText);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>"
            + "<div id='tester'>a<search>b</search>c</div>"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
