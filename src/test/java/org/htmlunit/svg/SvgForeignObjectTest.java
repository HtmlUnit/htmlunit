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
package org.htmlunit.svg;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for {@link SvgForeignObject}.
 *
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class SvgForeignObjectTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object SVGForeignObjectElement]")
    public void simpleScriptable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('myId'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "  <svg xmlns='http://www.w3.org/2000/svg' version='1.1'>\n"
            + "    <foreignObject id='myId'/>\n"
            + "  </svg>\n"
            + "</body></html>";

        final WebDriver driver = loadPageVerifyTitle2(html);
        if (driver instanceof HtmlUnitDriver) {
            final HtmlPage page = (HtmlPage) getEnclosedPage();
            if ("[object SVGForeignObjectElement]".equals(getExpectedAlerts()[0])) {
                assertTrue(page.getElementById("myId") instanceof SvgForeignObject);
            }
            else {
                assertTrue(page.getElementById("myId") instanceof SvgElement);
            }
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement]", "foreignObject", "[object HTMLSpanElement]", "d1",
             "[object SVGCircleElement]", "mySvg", "[object HTMLParagraphElement]", "BODY"})
    public void htmlContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('d1'));\n"
            + "    log(document.getElementById('d1').parentNode.nodeName);\n"
            + "    log(document.getElementById('s1'));\n"
            + "    log(document.getElementById('s1').parentNode.id);\n"
            + "    log(document.getElementById('c1'));\n"
            + "    log(document.getElementById('c1').parentNode.id);\n"
            + "    log(document.getElementById('p1'));\n"
            + "    log(document.getElementById('p1').parentNode.nodeName);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>"
            + "<svg id='mySvg'><foreignObject><div id='d1'><span id='s1'>text</span></div></foreignObject>"
            + "<circle id='c1'/></svg>"
            + "<p id='p1'>after</p>"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement]", "[object SVGSVGElement]", "[object SVGCircleElement]",
             "[object HTMLSpanElement]", "[object SVGRectElement]"})
    public void nestedSvg() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('d1'));\n"
            + "    log(document.getElementById('v1'));\n"
            + "    log(document.getElementById('c1'));\n"
            + "    log(document.getElementById('s1'));\n"
            + "    log(document.getElementById('r1'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<svg><foreignObject><div id='d1'><svg id='v1'><circle id='c1'/></svg><span id='s1'></span></div></foreignObject>"
            + "<rect id='r1'/></svg>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
