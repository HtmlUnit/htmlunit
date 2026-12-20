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
package org.htmlunit.libraries.html2canvas;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.htmlunit.WebDriverTestCase;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Tests for html2canvas.
 *
 * <p>Like the canvas tests, every test renders some content (the element with the id 'printId')
 * with html2canvas, logs the data url of the canvas and compares the image with the expectation
 * (src/test/resources/org/htmlunit/libraries/html2canvas/&lt;test name&gt;).
 *
 * @author Ronald Brill
 */
public class Html2CanvasTest extends WebDriverTestCase {

    private static final String HTML2CANVAS_JS = "src/test/resources/libraries/html2canvas/html2canvas.js";

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void helloWorld() throws Exception {
        readExpectedAlertFromPng("helloworld");

        render("<div id='printId'>\n"
                + "  HelloWorld\n"
                + "</div>\n");
    }

    /**
     * Content with div, ul, ol and a small table.
     * @throws Exception if the test fails
     */
    @Test
    public void content() throws Exception {
        readExpectedAlertFromPng("content");

        render("<div id='printId' style='width: 400px'>\n"
                + "  <div>A div with some text.</div>\n"
                + "  <div style='border: 1px solid black; padding: 4px'>A div with a border.</div>\n"
                + "  <ul>\n"
                + "    <li>first item</li>\n"
                + "    <li>second item</li>\n"
                + "    <li>third item</li>\n"
                + "  </ul>\n"
                + "  <ol>\n"
                + "    <li>first item</li>\n"
                + "    <li>second item</li>\n"
                + "    <li>third item</li>\n"
                + "  </ol>\n"
                + "  <table border='1'>\n"
                + "    <tr><th>Name</th><th>Count</th></tr>\n"
                + "    <tr><td>Apples</td><td>3</td></tr>\n"
                + "    <tr><td>Pears</td><td>7</td></tr>\n"
                + "  </table>\n"
                + "</div>\n");
    }

    /**
     * A form with text, password, radio, checkbox, select and submit inputs.
     * @throws Exception if the test fails
     */
    @Test
    public void form() throws Exception {
        readExpectedAlertFromPng("form");

        render("<div id='printId' style='width: 400px'>\n"
                + "  <form>\n"
                + "    <div>\n"
                + "      <label for='name'>Name</label>\n"
                + "      <input type='text' id='name' value='HtmlUnit'>\n"
                + "    </div>\n"
                + "    <div>\n"
                + "      <label for='secret'>Password</label>\n"
                + "      <input type='password' id='secret' value='secret'>\n"
                + "    </div>\n"
                + "    <div>\n"
                + "      <input type='radio' id='radio1' name='choice' value='1' checked>\n"
                + "      <label for='radio1'>first</label>\n"
                + "      <input type='radio' id='radio2' name='choice' value='2'>\n"
                + "      <label for='radio2'>second</label>\n"
                + "    </div>\n"
                + "    <div>\n"
                + "      <input type='checkbox' id='check1' checked>\n"
                + "      <label for='check1'>checked</label>\n"
                + "      <input type='checkbox' id='check2'>\n"
                + "      <label for='check2'>unchecked</label>\n"
                + "    </div>\n"
                + "    <div>\n"
                + "      <select id='select'>\n"
                + "        <option value='1'>one</option>\n"
                + "        <option value='2' selected>two</option>\n"
                + "        <option value='3'>three</option>\n"
                + "      </select>\n"
                + "    </div>\n"
                + "    <div>\n"
                + "      <input type='submit' value='Send'>\n"
                + "    </div>\n"
                + "  </form>\n"
                + "</div>\n");
    }

    /**
     * Renders the element with the id 'printId' of the given content with html2canvas
     * and compares the image with the expectation.
     */
    private void render(final String content) throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "html2canvas.js"),
                Files.readString(Path.of(HTML2CANVAS_JS), UTF_8), "text/javascript", UTF_8);

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script src='html2canvas.js'></script>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    html2canvas(document.getElementById('printId'), {}).then(function(canvas) {\n"
            + "      log(canvas.toDataURL());\n"
            + "    }).catch(logEx);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + content
            + LOG_TEXTAREA
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        // html2canvas works asynchronous
        waitForImage(DEFAULT_WAIT_TIME.multipliedBy(8), driver.findElement(By.id("myLog")));
        verifyTextArea2(driver, getExpectedAlerts());
    }

    private static void waitForImage(final Duration maxWaitTime, final WebElement textArea) throws Exception {
        final long maxWait = System.currentTimeMillis() + maxWaitTime.toMillis();

        while (System.currentTimeMillis() < maxWait) {
            final String value = textArea.getDomProperty("value");
            if (value != null && !value.isEmpty()) {
                return;
            }

            Thread.sleep(100);
        }
    }
}
