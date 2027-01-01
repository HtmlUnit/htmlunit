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

import java.time.Duration;
import java.util.Set;

import org.htmlunit.HttpHeader;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for the access to {@code window.opener} from a window opened by a link or a form.
 *
 * @author Ronald Brill
 */
public class NoOpenerTest extends WebDriverTestCase {

    private void test(final String content) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><title>first</title></head><body>\n"
                + content
                + "</body></html>";
        final String secondHtml = DOCTYPE_HTML
                + "<html><head></head><body><script>\n"
                + LOG_TITLE_FUNCTION
                + "log(window.opener === null ? 'null' : window.opener.document.title);\n"
                + "</script></body></html>";
        getMockWebConnection().setDefaultResponse(secondHtml);

        final WebDriver driver = loadPage2(html);
        final String firstWindow = driver.getWindowHandle();
        driver.findElement(By.id("click")).click();

        assertEquals(2, () -> driver.getWindowHandles().size(), Duration.ofSeconds(5));
        final Set<String> handles = driver.getWindowHandles();
        handles.remove(firstWindow);
        driver.switchTo().window(handles.iterator().next());
        try {
            verifyTitle2(driver, getExpectedAlerts());
        }
        finally {
            driver.close();
            driver.switchTo().window(firstWindow);
        }
    }

    private void testAnchor(final String attributes) throws Exception {
        test("<a id='click' href='" + URL_SECOND + "' " + attributes + ">link</a>\n");
    }

    private void testForm(final String attributes) throws Exception {
        test("<form action='" + URL_SECOND + "' " + attributes + "><input type='submit' id='click'></form>\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void anchorBlank() throws Exception {
        testAnchor("target='_blank'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void anchorBlankUpperCase() throws Exception {
        testAnchor("target='_BLANK'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void anchorBlankOpener() throws Exception {
        testAnchor("target='_blank' rel='opener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void anchorBlankNoOpener() throws Exception {
        testAnchor("target='_blank' rel='noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void anchorBlankOpenerNoOpener() throws Exception {
        testAnchor("target='_blank' rel='opener noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void anchorBlankNoReferrer() throws Exception {
        testAnchor("target='_blank' rel='noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void anchorNamed() throws Exception {
        testAnchor("target='named'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void anchorNamedNoOpener() throws Exception {
        testAnchor("target='named' rel='noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void anchorNamedNoReferrer() throws Exception {
        testAnchor("target='named' rel='noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formBlank() throws Exception {
        testForm("target='_blank'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formBlankUpperCase() throws Exception {
        testForm("target='_BLANK'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void formBlankOpener() throws Exception {
        testForm("target='_blank' rel='opener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formBlankNoOpener() throws Exception {
        testForm("target='_blank' rel='noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formBlankOpenerNoOpener() throws Exception {
        testForm("target='_blank' rel='opener noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formBlankNoReferrer() throws Exception {
        testForm("target='_blank' rel='noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void formNamed() throws Exception {
        testForm("target='named'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formNamedNoOpener() throws Exception {
        testForm("target='named' rel='noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formNamedNoReferrer() throws Exception {
        testForm("target='named' rel='noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void anchorRelUpperCase() throws Exception {
        testAnchor("target='_blank' rel='OPENER'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formTargetBlank() throws Exception {
        test("<form action='" + URL_SECOND + "'>"
                + "<input type='submit' id='click' formtarget='_blank'></form>\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formPostBlank() throws Exception {
        testForm("method='post' target='_blank'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void baseTargetBlank() throws Exception {
        test("<base target='_blank'><a id='click' href='" + URL_SECOND + "'>link</a>\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void area() throws Exception {
        test("<map name='m'><area id='a' shape='rect' coords='0,0,50,50' href='" + URL_SECOND
                + "' target='_blank'></map>\n"
                + "<button id='click' onclick='document.getElementById(\"a\").click()'>open</button>\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void windowOpen() throws Exception {
        test("<button id='click' onclick='window.open(\"" + URL_SECOND + "\", \"_blank\")'>open</button>\n");
    }

    private void testReferrer(final String content) throws Exception {
        final String html = DOCTYPE_HTML + "<html><head></head><body>\n" + content + "</body></html>";
        getMockWebConnection().setDefaultResponse(DOCTYPE_HTML + "<html><head></head><body></body></html>");
        expandExpectedAlertsVariables(URL_FIRST);

        final WebDriver driver = loadPage2(html);
        final int count = getMockWebConnection().getRequestCount();
        driver.findElement(By.id("click")).click();

        assertEquals(count + 1, () -> getMockWebConnection().getRequestCount(), Duration.ofSeconds(5));
        assertEquals(URL_SECOND, getMockWebConnection().getLastWebRequest().getUrl());
        assertEquals(getExpectedAlerts()[0],
                "" + getMockWebConnection().getLastAdditionalHeaders().get(HttpHeader.REFERER));
    }

    private void testFormReferrer(final String attributes) throws Exception {
        testReferrer("<form method='post' action='" + URL_SECOND + "' " + attributes + ">"
                + "<input type='submit' id='click'></form>\n");
    }

    private void testOpenReferrer(final String features) throws Exception {
        testReferrer("<button id='click' onclick='window.open(\"" + URL_SECOND + "\", \"_blank\", \""
                + features + "\")'>open</button>\n");
    }

    private void testOpen(final String name, final String features) throws Exception {
        test("<button id='click' onclick='window.open(\"" + URL_SECOND + "\", \"" + name + "\", \""
                + features + "\")'>open</button>\n");
    }

    /**
     * Logs the type of the returned value.
     */
    private void testOpenResult(final String script, final String arguments) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + script
                + "  var res = window.open(" + arguments + ");\n"
                + "  log(res === null ? 'null' : typeof res);\n"
                + "}\n"
                + "</script></head><body>\n"
                + "<iframe name='frame'></iframe>\n"
                + "<button id='click' onclick='test()'>open</button>\n"
                + "</body></html>";
        getMockWebConnection().setDefaultResponse(DOCTYPE_HTML + "<html><head></head><body></body></html>");

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("click")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "§§URL§§",
            FF = "null",
            FF_ESR = "null")
    public void formReferrerSameWindow() throws Exception {
        testFormReferrer("rel='noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "§§URL§§",
            FF = "null",
            FF_ESR = "null")
    public void formReferrerSelf() throws Exception {
        testFormReferrer("target='_self' rel='noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formReferrerBlank() throws Exception {
        testFormReferrer("target='_blank' rel='noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void formReferrerBlankNoOpener() throws Exception {
        testFormReferrer("target='_blank' rel='noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "§§URL§§",
            FF = "null",
            FF_ESR = "null")
    public void formReferrerBlankCaseSensitive() throws Exception {
        testFormReferrer("target='_blank' rel='NoReferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formReferrerNamed() throws Exception {
        testFormReferrer("target='named' rel='noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void formReferrerGet() throws Exception {
        testReferrer("<form action='" + URL_SECOND + "' target='_blank' rel='noreferrer'>"
                + "<button id='click'>submit</button></form>\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "§§URL§§",
            FF = "null",
            FF_ESR = "null")
    public void formReferrerExistingWindow() throws Exception {
        testReferrer("<iframe name='frame'></iframe>"
                + "<form method='post' action='" + URL_SECOND + "' target='frame' rel='noreferrer'>"
                + "<input type='submit' id='click'></form>\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "first",
            FF = "null",
            FF_ESR = "null")
    public void formNamedCaseSensitive() throws Exception {
        testForm("target='named' rel='NoOpener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openNoOpener() throws Exception {
        testOpen("_blank", "noopener");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openNoReferrer() throws Exception {
        testOpen("_blank", "noreferrer");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openUpperCase() throws Exception {
        testOpen("_blank", "NOOPENER");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void openZero() throws Exception {
        testOpen("_blank", "noopener=0");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openOne() throws Exception {
        testOpen("_blank", "noopener=1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openYes() throws Exception {
        testOpen("_blank", "noopener=yes");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void openNo() throws Exception {
        testOpen("_blank", "noopener=no");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openTrue() throws Exception {
        testOpen("_blank", "noopener=true");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void openFalse() throws Exception {
        testOpen("_blank", "noopener=false");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openEmptyValue() throws Exception {
        testOpen("_blank", "noopener=");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openValueWithBlanks() throws Exception {
        testOpen("_blank", "noopener = yes");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openSeveral() throws Exception {
        testOpen("_blank", "width=100,noopener");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openSeparatedByBlank() throws Exception {
        testOpen("_blank", "width=100 noopener");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void openSeparatedBySemicolon() throws Exception {
        testOpen("_blank", "width=100;noopener");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void openLastWins() throws Exception {
        testOpen("_blank", "noopener=1,noopener=0");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openZeroAndNoReferrer() throws Exception {
        testOpen("_blank", "noopener=0,noreferrer");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void openOtherName() throws Exception {
        testOpen("_blank", "xnoopener");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openNamedNoOpener() throws Exception {
        testOpen("named", "noopener");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void openReferrerNoOpener() throws Exception {
        testOpenReferrer("noopener");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openReferrerNoReferrer() throws Exception {
        testOpenReferrer("noreferrer");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void openReferrerNoReferrerZero() throws Exception {
        testOpenReferrer("noreferrer=0");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("object")
    public void openResult() throws Exception {
        testOpenResult("", "'" + URL_SECOND + "'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("object")
    public void openResultWithoutArguments() throws Exception {
        testOpenResult("", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openResultNoOpener() throws Exception {
        testOpenResult("", "'" + URL_SECOND + "', '_blank', 'noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openResultNoReferrer() throws Exception {
        testOpenResult("", "'" + URL_SECOND + "', '_blank', 'noreferrer'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openResultNoOpenerEmptyUrl() throws Exception {
        testOpenResult("", "'', '_blank', 'noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openResultNoOpenerFrame() throws Exception {
        testOpenResult("", "'" + URL_SECOND + "', 'frame', 'noopener'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void openResultNoOpenerExistingWindow() throws Exception {
        testOpenResult("  window.open('about:blank', 'named');\n", "'" + URL_SECOND + "', 'named', 'noopener'");
    }
}
