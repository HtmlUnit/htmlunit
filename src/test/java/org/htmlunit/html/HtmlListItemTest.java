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
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for {@link HtmlListItem}.
 *
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class HtmlListItemTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLLIElement]")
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
            + "  <ul>\n"
            + "    <li id='myId'>Item1></li>\n"
            + "  </ul>\n"
            + "</body></html>";

        final WebDriver driver = loadPageVerifyTitle2(html);
        if (driver instanceof HtmlUnitDriver) {
            final HtmlPage page = (HtmlPage) getEnclosedPage();
            assertTrue(page.getHtmlElementById("myId") instanceof HtmlListItem);
        }
    }

    /**
     * The text of a menu item made by angular (issue #335).
     *
     * @throws Exception if the test fails
     */
    @Test
    public void asNormalizedTextMenuItem() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<ul role='menu'>\n"
            + "<li id='item' role='none' class='p-menuitem'>\n"
            + "  <a aria-haspopup='false' class='p-menuitem-link' tabindex='0'>\n"
            + "    <!---->    <span class='p-menuitem-text'>\n"
            + "      Investigate Data\n"
            + "    </span>\n"
            + "    <!---->    <!---->    <!---->  </a>\n"
            + "  <!---->  <!---->  <!----></li>\n"
            + "</ul>\n"
            + "</body></html>";

        loadPage2(html);
        if (getWebDriver() instanceof HtmlUnitDriver) {
            final HtmlPage page = (HtmlPage) getEnclosedPage();
            assertEquals("Investigate Data", page.getHtmlElementById("item").asNormalizedText());
        }
        assertEquals("Investigate Data", getWebDriver().findElement(By.id("item")).getText());
    }
}
