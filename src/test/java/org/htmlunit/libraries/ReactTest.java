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
 * Tests for <a href="https://react.dev/">React</a>.
 *
 * @author Ronald Brill
 */
public class ReactTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @BeforeAll
    public static void startServer() throws Exception {
        startWebServer("src/test/resources/libraries/react/18.3.1", null);
    }

    /**
     * Rendering, an effect changing the state, and an event handler (issue #485).
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"loaded 0", "loaded 1", "loaded 2"})
    public void stateAndEffect() throws Exception {
        final WebDriver driver = getWebDriver();
        driver.get(URL_FIRST + "index.html");

        assertText(driver, getExpectedAlerts()[0]);

        driver.findElement(By.id("tester")).click();
        assertText(driver, getExpectedAlerts()[1]);

        driver.findElement(By.id("tester")).click();
        assertText(driver, getExpectedAlerts()[2]);
    }

    private static void assertText(final WebDriver driver, final String expected) throws Exception {
        final long end = System.currentTimeMillis() + DEFAULT_WAIT_TIME.toMillis();
        String text = null;
        while (System.currentTimeMillis() < end) {
            // the button is rendered asynchronously
            text = driver.findElement(By.id("root")).getText();
            if (expected.equals(text)) {
                return;
            }
            Thread.sleep(20);
        }
        assertEquals(expected, text);
    }
}
