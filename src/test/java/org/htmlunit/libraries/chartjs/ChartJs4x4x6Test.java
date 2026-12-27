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
package org.htmlunit.libraries.chartjs;

import java.net.URL;

import org.htmlunit.WebDriverTestCase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * Tests for compatibility with <a href="https://www.chartjs.org/">Chart.js</a>.
 *
 * <p>Like the canvas tests, every test compares the data url of the canvas with the expected image
 * (src/test/resources/org/htmlunit/libraries/chartjs/4.4.6/&lt;test name&gt;).
 *
 * @author Ronald Brill
 */
public class ChartJs4x4x6Test extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @BeforeAll
    public static void startServer() throws Exception {
        startWebServer("src/test/resources/libraries/chartjs/4.4.6/", null);
    }

    /**
     * @return the resource base URL
     */
    protected URL getBaseUrl() {
        return URL_FIRST;
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Disabled("Fails because of the missing class support")
    public void simpleBarChart() throws Exception {
        doTest("simple_bar_chart");
    }

    /**
     * Opens the page and compares the image of the chart with the expectation.
     */
    private void doTest(final String filename) throws Exception {
        readExpectedAlertFromPng("4.4.6/" + filename);

        final WebDriver driver = getWebDriver();
        driver.get(getBaseUrl() + filename + ".html");

        // final WebElement chart = driver.findElement(By.id("myChart"));
        ((JavascriptExecutor) driver).executeScript("return document.getElementById('myLog').value = "
                        + "document.getElementById('myChart').toDataURL('image/png') + '§'");
        verifyTextArea2(driver, getExpectedAlerts());
    }
}
