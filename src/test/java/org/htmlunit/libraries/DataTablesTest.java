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
package org.htmlunit.libraries;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for the jQuery plugin <a href="https://datatables.net/">DataTables</a>.
 *
 * @author Ronald Brill
 */
public class DataTablesTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @BeforeAll
    public static void startServer() throws Exception {
        startWebServer("src/test/resources/libraries/datatables/1.13.8", null);
    }

    /**
     * Clicks on the rows of the (sorted) table (issue #316).
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"ready;", "ready;Apples-3;", "ready;Apples-3;Pears-7;"})
    public void clickRow() throws Exception {
        final WebDriver driver = getWebDriver();
        driver.get(URL_FIRST + "index.html");
        assertTitle(driver, getExpectedAlerts()[0]);

        driver.findElement(By.id("row2")).click();
        assertTitle(driver, getExpectedAlerts()[1]);

        driver.findElement(By.id("row1")).click();
        assertTitle(driver, getExpectedAlerts()[2]);
    }
}
