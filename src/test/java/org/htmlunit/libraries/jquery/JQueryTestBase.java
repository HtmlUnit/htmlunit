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
package org.htmlunit.libraries.jquery;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.htmlunit.WebClient;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.htmlunit.WebResponseData;
import org.htmlunit.http.HttpStatus;
import org.htmlunit.junit.SetExpectedAlertsBeforeTestExecutionCallback;
import org.htmlunit.util.WebConnectionWrapper;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Base class for jQuery Tests.
 *
 * @author Ronald Brill
 */
public abstract class JQueryTestBase extends WebDriverTestCase {

    protected static final class OnlyLocalConnectionWrapper extends WebConnectionWrapper {
        private static final WebResponseData RESPONSE_DATA =
                new WebResponseData("not found".getBytes(StandardCharsets.US_ASCII),
                        HttpStatus.NOT_FOUND_404, HttpStatus.NOT_FOUND_404_MSG,
                        new ArrayList<>());


        protected OnlyLocalConnectionWrapper(final WebClient webClient) {
            super(webClient);
        }

        @Override
        public WebResponse getResponse(final WebRequest request) throws IOException {
            final String url = request.getUrl().toExternalForm();

            if (url.contains("localhost")) {
                return super.getResponse(request);
            }


            return new WebResponse(RESPONSE_DATA, request, 0);
        }
    }

    /**
     * The CSP test ('support: Check CSP') of the jQuery test suite reads data/support/csp.log;
     * csp-log.php writes 'error' into it if the browser sends a violation report and csp-clean.php
     * empties it after reading. Without the file the request fails, the test never ends and runs into
     * the timeout; a file left over from an aborted run contains 'error'. The file is not part of the
     * repository, it is (re)created empty before the tests.
     *
     * @param resourceBase the resource base of the web server
     * @throws IOException in case of error
     */
    protected static void resetCspLog(final String resourceBase) throws IOException {
        final Path cspLog = Path.of(resourceBase, "jquery", "test", "data", "support", "csp.log");
        if (Files.isDirectory(cspLog.getParent())) {
            Files.writeString(cspLog, "", StandardCharsets.UTF_8);
        }
    }

    /**
     * Returns the jQuery version being tested.
     * @return the jQuery version being tested
     */
    abstract String getVersion();

    /**
     * Runs the specified test.
     * @param testName the test name
     * @throws Exception if an error occurs
     */
    protected void runTest(final String testName) throws Exception {
        final String testNumber = readTestNumber(testName);
        if (testNumber == null) {
            assertEquals("Test number not found for: " + testName,
                    SetExpectedAlertsBeforeTestExecutionCallback.NO_ALERTS_DEFINED, getExpectedAlerts());
            return;
        }
        final long runTime = 60 * DEFAULT_WAIT_TIME.toMillis();
        final long endTime = System.currentTimeMillis() + runTime;

        try {
            final WebDriver webDriver = getWebDriver();

            if (webDriver instanceof HtmlUnitDriver) {
                final WebClient webClient = ((HtmlUnitDriver) webDriver).getWebClient();
                new OnlyLocalConnectionWrapper(webClient);
            }

            final String url = buildUrl(testNumber);
            webDriver.get(url);

            while (!getResultElementText(webDriver).startsWith("Tests completed")) {
                Thread.sleep(42);

                if (System.currentTimeMillis() > endTime) {
                    final String result = "Test #" + testNumber
                                            + " runs too long (longer than " + runTime / 1000 + "s)";
                    assertEquals(getExpectedAlerts()[0], result);
                    return;
                }
            }

            final String result = getResultDetailElementText(webDriver, testNumber);
            final String expected = testName + " (" + getExpectedAlerts()[0] + ")";
            if (!expected.contains(result)) {
                System.out.println("--------------------------------------------");
                System.out.println("URL:      " + url);
                System.out.println("Test:     " + webDriver.findElement(By.id("qunit-tests")).getText());
                System.out.println("Result:   " + result);
                System.out.println("Failures: ");
                final List<WebElement> failures = webDriver.findElements(By.cssSelector(".qunit-assert-list li.fail"));
                for (final WebElement webElement : failures) {
                    System.out.println("  " + webElement.getText());
                }
                System.out.println("--------------------------------------------");

                Assertions.fail("'" + expected + "' does not contain the current result '" + result + "'");
            }
        }
        catch (final Exception e) {
            e.printStackTrace();
            Throwable t = e;
            while ((t = t.getCause()) != null) {
                t.printStackTrace();
            }
            throw e;
        }
    }

    private static String getResultElementText(final WebDriver webdriver) {
        // if the elem is not available or stale we return an empty string
        // this will force a second try
        try {
            final WebElement elem = webdriver.findElement(By.id("qunit-testresult"));
            try {
                return elem.getText();
            }
            catch (final StaleElementReferenceException e) {
                return "";
            }
        }
        catch (final NoSuchElementException e) {
            return "";
        }
    }

    /**
     * Determine test number for test name.
     * @param testName the name
     * @return the test number
     * @throws Exception in case of problems
     */
    protected String readTestNumber(final String testName) throws Exception {
        final String testResults = loadExpectation("/libraries/jQuery/"
                                        + getVersion() + "/expectations/results", ".txt");
        final String[] lines = testResults.split("\n");
        for (int i = 0; i < lines.length; i++) {
            final String line = lines[i];
            final int pos = line.indexOf(testName);
            if (pos != -1
                    && line.indexOf('(', pos + testName.length() + 3) == -1) {
                return Integer.toString(i + 1);
            }
        }

        return null;
    }

    /**
     * @param testNumber the number of the test to run
     * @return the test url
     */
    protected String buildUrl(final String testNumber) {
        return URL_FIRST + "jquery/test/index.html?dev&testNumber=" + testNumber;
    }

    /**
     * @param webdriver the web driver
     * @param testNumber the number of the test to run
     * @return the test result details
     */
    protected String getResultDetailElementText(final WebDriver webdriver, final String testNumber) {
        final WebElement output = webdriver.findElement(By.id("qunit-test-output0"));
        String result = output.getText();
        result = result.substring(0, result.indexOf("Rerun")).trim();
        return result;
    }
}
