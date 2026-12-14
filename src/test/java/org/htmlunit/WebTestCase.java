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
package org.htmlunit;

import static java.nio.charset.StandardCharsets.ISO_8859_1;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

import javax.imageio.ImageIO;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.htmlunit.junit.BrowserVersionClassTemplateInvocationContextProvider;
import org.htmlunit.junit.ErrorOutputChecker;
import org.htmlunit.junit.SetExpectedAlertsBeforeTestExecutionCallback;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.ClassTemplate;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;

import com.github.romankh3.image.comparison.ImageComparison;
import com.github.romankh3.image.comparison.ImageComparisonUtil;
import com.github.romankh3.image.comparison.model.ImageComparisonResult;
import com.github.romankh3.image.comparison.model.ImageComparisonState;

/**
 * Common superclass for HtmlUnit tests.
 *
 * @author Mike Bowler
 * @author David D. Kilzer
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Michael Ottati
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
@ClassTemplate
@ExtendWith({BrowserVersionClassTemplateInvocationContextProvider.class,
             SetExpectedAlertsBeforeTestExecutionCallback.class,
             ErrorOutputChecker.class})
@TestMethodOrder(MethodOrderer.DisplayName.class)
public abstract class WebTestCase {

    /** The html5 doctype. */
    public static final String DOCTYPE_HTML = "<!DOCTYPE html>\n";

    /**
     * Make the test method name available to the tests.
     */
    public TestInfo testInfo_;

    // /** Logging support. */
    // private static final Log LOG = LogFactory.getLog(WebTestCase.class);

    /** save the environment */
    private static final Locale SAVE_LOCALE = Locale.getDefault();

    // 12346 seems to be in use on our CI server

    /** The listener port for the web server. */
    public static final int PORT = Integer.parseInt(System.getProperty("htmlunit.test.port", "22222"));

    /** The second listener port for the web server, used for cross-origin tests. */
    public static final int PORT2 = Integer.parseInt(System.getProperty("htmlunit.test.port2", "" + (PORT + 1)));

    /** The third listener port for the web server, used for cross-origin tests. */
    public static final int PORT3 = Integer.parseInt(System.getProperty("htmlunit.test.port3", "" + (PORT + 2)));

    /** The listener port used for our primitive server tests. */
    public static final int PORT_PRIMITIVE_SERVER = Integer.parseInt(
                                                        System.getProperty("htmlunit.test.port_primitive", "" + (PORT + 3)));

    /** The listener port used for our proxy tests. */
    public static final int PORT_PROXY_SERVER = Integer.parseInt(
                                                        System.getProperty("htmlunit.test.port_proxy", "" + (PORT + 4)));

    /** The SOCKS proxy port to use for SOCKS proxy tests. */
    public static final int SOCKS_PROXY_PORT = Integer.parseInt(
            System.getProperty("htmlunit.test.socksproxy.port", "" + (PORT + 5)));

    /** The SOCKS proxy host to use for SOCKS proxy tests. */
    public static final String SOCKS_PROXY_HOST = System.getProperty("htmlunit.test.socksproxy.host", "localhost");

    /**
     * The domain for tests requiring more host names than localhost (e.g. cookie domains,
     * same site checks or hosts that are not a loopback host).
     * <p>
     * These host names have to be resolved to 127.0.0.1; this requires a special setup of the
     * name resolution (e.g. in {@code etc/hosts}), see the
     * <a href="https://www.htmlunit.org/development.html#hosts_setup">development guide</a>:
     * </p>
     * <pre>
     * 127.0.0.1       host1.htmlunit-dev.org
     * 127.0.0.1       host2.htmlunit-dev.org
     * 127.0.0.1       htmlunit-dev.org
     * 127.0.0.1       htmlunit-dev
     * </pre>
     *
     * @see #assertHostsConfigured()
     */
    public static final String HOSTS_DOMAIN = "htmlunit-dev.org";

    /** "host1.htmlunit-dev.org" (see {@link #HOSTS_DOMAIN}). */
    public static final String HOST1 = "host1." + HOSTS_DOMAIN;

    /** "host2.htmlunit-dev.org" (see {@link #HOSTS_DOMAIN}). */
    public static final String HOST2 = "host2." + HOSTS_DOMAIN;

    /** "htmlunit-dev", a host name without domain (see {@link #HOSTS_DOMAIN}). */
    public static final String HOST_WITHOUT_DOMAIN = "htmlunit-dev";

    /** "http://host1.htmlunit-dev.org:" + PORT + '/'. */
    public static final String URL_HOST1 = "http://" + HOST1 + ":" + PORT + '/';

    /** "http://host2.htmlunit-dev.org:" + PORT + '/'. */
    public static final String URL_HOST2 = "http://" + HOST2 + ":" + PORT + '/';

    /** "http://htmlunit-dev.org:" + PORT + '/'. */
    public static final String URL_HOST3 = "http://" + HOSTS_DOMAIN + ":" + PORT + '/';

    /** "http://htmlunit-dev:" + PORT + '/'. */
    public static final String URL_HOST4 = "http://" + HOST_WITHOUT_DOMAIN + ":" + PORT + '/';

    /** The default time used to wait for the expected alerts. */
    protected static final Duration DEFAULT_WAIT_TIME = Duration.ofSeconds(1);

    /** Constant for the URL which is used in the tests. */
    public static final URL URL_FIRST;

    /** Constant for the URL which is used in the tests. */
    public static final URL URL_SECOND;

    /**
     * Constant for the URL which is used in the tests.
     * This URL doesn't use the same host name as {@link #URL_FIRST} and {@link #URL_SECOND}.
     */
    public static final URL URL_THIRD;

    /**
     * Constant for a URL used in tests that responds with Access-Control-Allow-Origin.
     */
    public static final URL URL_CROSS_ORIGIN;

    /**
     * To get an origin header with two things in it, there needs to be a chain of two
     * cross-origin referers. So we need a second extra origin.
     */
    public static final URL URL_CROSS_ORIGIN2;

    /**
     * Constant for the base URL for cross-origin tests.
     */
    public static final URL URL_CROSS_ORIGIN_BASE;

    private BrowserVersion browserVersion_;
    private String[] expectedAlerts_;
    private MockWebConnection mockWebConnection_;

    static {
        try {
            URL_FIRST = new URL("http://localhost:" + PORT + "/");
            URL_SECOND = new URL("http://localhost:" + PORT + "/second/");
            URL_THIRD = new URL("http://127.0.0.1:" + PORT + "/third/");
            URL_CROSS_ORIGIN = new URL("http://127.0.0.1:" + PORT2 + "/corsAllowAll");
            URL_CROSS_ORIGIN2 = new URL("http://localhost:" + PORT3 + "/");
            URL_CROSS_ORIGIN_BASE = new URL("http://localhost:" + PORT2 + "/");
        }
        catch (final MalformedURLException e) {
            // This is theoretically impossible.
            throw new IllegalStateException("Unable to create URL constants");
        }
    }

    /**
     * Fails if the host names of {@link #HOSTS_DOMAIN} can't be resolved (the special
     * setup of the name resolution is missing).
     */
    protected static void assertHostsConfigured() {
        for (final String host : new String[] {HOST1, HOST2, HOSTS_DOMAIN, HOST_WITHOUT_DOMAIN}) {
            try {
                InetAddress.getByName(host);
            }
            catch (final UnknownHostException e) {
                Assertions.fail("Host '" + host + "' can't be resolved; the host names have to be configured, see "
                        + "https://www.htmlunit.org/development.html#hosts_setup");
            }
        }
    }

    /**
     * Constructor.
     */
    protected WebTestCase() {
    }

    @BeforeEach
    void init(final TestInfo testInfo) {
        testInfo_ = testInfo;
    }

    /**
     * Assert that the specified object is null.
     * @param object the object to check
     */
    public static void assertNull(final Object object) {
        Assertions.assertNull(object, "Expected null but found [" + object + "]");
    }

    /**
     * Assert that the specified object is null.
     * @param message the message
     * @param object the object to check
     */
    public static void assertNull(final String message, final Object object) {
        Assertions.assertNull(object, message);
    }

    /**
     * Assert that the specified object is not null.
     * @param object the object to check
     */
    public static void assertNotNull(final Object object) {
        Assertions.assertNotNull(object);
    }

    /**
     * Assert that the specified object is not null.
     * @param message the message
     * @param object the object to check
     */
    public static void assertNotNull(final String message, final Object object) {
        Assertions.assertNotNull(object, message);
    }

    /**
     * Asserts that two objects refer to the same object.
     * @param expected the expected object
     * @param actual the actual object
     */
    public static void assertSame(final Object expected, final Object actual) {
        Assertions.assertSame(expected, actual);
    }

    /**
     * Asserts that two objects refer to the same object.
     * @param message the message
     * @param expected the expected object
     * @param actual the actual object
     */
    public static void assertSame(final String message, final Object expected, final Object actual) {
        Assertions.assertSame(expected, actual, message);
    }

    /**
     * Asserts that two objects do not refer to the same object.
     * @param expected the expected object
     * @param actual the actual object
     */
    public static void assertNotSame(final Object expected, final Object actual) {
        Assertions.assertNotSame(expected, actual);
    }

    /**
     * Asserts that two objects do not refer to the same object.
     * @param message the message
     * @param expected the expected object
     * @param actual the actual object
     */
    public static void assertNotSame(final String message, final Object expected, final Object actual) {
        Assertions.assertNotSame(expected, actual, message);
    }

    /**
     * Facility to test external form of urls. Comparing external form of URLs is
     * really faster than URL.equals() as the host doesn't need to be resolved.
     * @param expectedUrl the expected URL
     * @param actualUrl the URL to test
     */
    protected static void assertEquals(final URL expectedUrl, final URL actualUrl) {
        Assertions.assertEquals(expectedUrl.toExternalForm(), actualUrl.toExternalForm());
    }

    /**
     * Asserts the two objects are equal.
     * @param expected the expected object
     * @param actual the object to test
     */
    protected static void assertEquals(final Object expected, final Object actual) {
        Assertions.assertEquals(expected, actual);
    }

    /**
     * Asserts the two objects are equal.
     * @param message the message
     * @param expected the expected object
     * @param actual the object to test
     */
    protected static void assertEquals(final String message, final Object expected, final Object actual) {
        Assertions.assertEquals(expected, actual, message);
    }

    /**
     * Asserts the two ints are equal.
     * @param expected the expected int
     * @param actual the int to test
     */
    protected static void assertEquals(final int expected, final int actual) {
        Assertions.assertEquals(expected, actual);
    }

    /**
     * Asserts the two boolean are equal.
     * @param expected the expected boolean
     * @param actual the boolean to test
     */
    protected void assertEquals(final boolean expected, final boolean actual) {
        Assertions.assertEquals(Boolean.valueOf(expected), Boolean.valueOf(actual));
    }

    /**
     * Facility to test external form of urls. Comparing external form of URLs is
     * really faster than URL.equals() as the host doesn't need to be resolved.
     * @param message the message to display if assertion fails
     * @param expectedUrl the string representation of the expected URL
     * @param actualUrl the URL to test
     */
    protected void assertEquals(final String message, final URL expectedUrl, final URL actualUrl) {
        Assertions.assertEquals(expectedUrl.toExternalForm(), actualUrl.toExternalForm(), message);
    }

    /**
     * Facility to test external form of a URL.
     * @param expectedUrl the string representation of the expected URL
     * @param actualUrl the URL to test
     */
    protected void assertEquals(final String expectedUrl, final URL actualUrl) {
        Assertions.assertEquals(expectedUrl, actualUrl.toExternalForm());
    }

    /**
     * Facility method to avoid having to create explicitly a list from
     * a String[] (for example when testing received alerts).
     * Transforms the String[] to a List before calling
     * {@link org.junit.Assert#assertEquals(java.lang.Object, java.lang.Object)}.
     * @param expected the expected strings
     * @param actual the collection of strings to test
     */
    protected void assertEquals(final String[] expected, final List<String> actual) {
        assertEquals(null, expected, actual);
    }

    /**
     * Facility method to avoid having to create explicitly a list from
     * a String[] (for example when testing received alerts).
     * Transforms the String[] to a List before calling
     * {@link org.junit.Assert#assertEquals(java.lang.String, java.lang.Object, java.lang.Object)}.
     * @param message the message to display if assertion fails
     * @param expected the expected strings
     * @param actual the collection of strings to test
     */
    protected void assertEquals(final String message, final String[] expected, final List<String> actual) {
        Assertions.assertEquals(Arrays.asList(expected).toString(), actual.toString(), message);
    }

    /**
     * Facility to test external form of a URL.
     * @param message the message to display if assertion fails
     * @param expectedUrl the string representation of the expected URL
     * @param actualUrl the URL to test
     */
    protected void assertEquals(final String message, final String expectedUrl, final URL actualUrl) {
        Assertions.assertEquals(expectedUrl, actualUrl.toExternalForm(), message);
    }

    /**
     * Assert the specified condition is true.
     * @param condition condition to test
     */
    protected void assertTrue(final boolean condition) {
        Assertions.assertTrue(condition);
    }

    /**
     * Assert the specified condition is true.
     * @param message message to show
     * @param condition condition to test
     */
    protected void assertTrue(final String message, final boolean condition) {
        Assertions.assertTrue(condition, message);
    }

    /**
     * Assert the specified condition is false.
     * @param condition condition to test
     */
    protected void assertFalse(final boolean condition) {
        Assertions.assertFalse(condition);
    }

    /**
     * Assert the specified condition is false.
     * @param message message to show
     * @param condition condition to test
     */
    protected void assertFalse(final String message, final boolean condition) {
        Assertions.assertFalse(condition, message);
    }

    /**
     * Sets the browser version.
     * @param browserVersion the browser version
     */
    public void setBrowserVersion(final BrowserVersion browserVersion) {
        browserVersion_ = browserVersion;
    }

    /**
     * Returns the current {@link BrowserVersion}.
     * @return current {@link BrowserVersion}
     */
    public final BrowserVersion getBrowserVersion() {
        if (browserVersion_ == null) {
            throw new IllegalStateException("You must annotate the test class with '@RunWith(BrowserRunner.class)'");
        }
        return browserVersion_;
    }

    /**
     * Sets the expected alerts.
     * @param expectedAlerts the expected alerts
     */
    public void setExpectedAlerts(final String... expectedAlerts) {
        expectedAlerts_ = expectedAlerts;
    }

    /**
     * Returns the expected alerts.
     * @return the expected alerts
     */
    protected String[] getExpectedAlerts() {
        return expectedAlerts_;
    }

    /**
     * Expand "§§URL§§" to the provided URL in the expected alerts.
     * @param url the URL to expand
     */
    protected void expandExpectedAlertsVariables(final URL url) {
        expandExpectedAlertsVariables(url.toExternalForm());
    }

    /**
     * Expand "§§URL§§" to the provided URL in the expected alerts.
     * @param url the URL to expand
     */
    protected void expandExpectedAlertsVariables(final String url) {
        expandExpectedAlertsVariables(url, PORT);
    }

    /**
     * Expand "§§URL§§" and §§PORT§§ to the provided in the expected alerts.
     * @param url the URL to expand
     * @param port the port to expand
     */
    protected void expandExpectedAlertsVariables(final String url, int port) {
        if (expectedAlerts_ == null) {
            throw new IllegalStateException("You must annotate the test class with '@RunWith(BrowserRunner.class)'");
        }
        for (int i = 0; i < expectedAlerts_.length; i++) {
            expectedAlerts_[i] = expectedAlerts_[i].replaceAll("§§URL§§", url);
            expectedAlerts_[i] = expectedAlerts_[i].replaceAll("§§PORT§§", "" + port);
        }
    }

    /**
     * A generics-friendly version of {@link SerializationUtils#clone(Serializable)}.
     * @param <T> the type of the object being cloned
     * @param object the object being cloned
     * @return a clone of the specified object
     */
    protected <T extends Serializable> T clone(final T object) {
        return SerializationUtils.clone(object);
    }

    /**
     * Prepare the environment.
     * Rhino has localized error message... for instance for French
     */
    @BeforeAll
    public static void beforeClass() {
        Locale.setDefault(Locale.US);
    }

    /**
     * Restore the environment.
     */
    @AfterAll
    public static void afterClass() {
        Locale.setDefault(SAVE_LOCALE);
    }

    /**
     * Asserts that the value returned by the given supplier is equal to the expected value.
     *
     * @param expected the expected value
     * @param func the supplier of the actual value (e.g. the window name or the page title)
     * @param maxWaitTime the maximum time to wait for the expected value
     * @throws Exception if the waiting is interrupted
     * @see #assertEquals(String, Supplier, Duration)
     */
    protected void verify(final String expected, final Supplier<String> func,
            final Duration maxWaitTime) throws Exception {
        assertEquals(expected, func, maxWaitTime);
    }

    /**
     * Asserts that the value returned by the given supplier is equal to the expected value.
     * The supplier is called repeatedly (every 50ms) until it returns the expected value
     * or the given time has passed. Use this instead of fixed waits in tests
     * that depend on background processing (e.g. timeouts or asynchronous requests).
     *
     * @param expected the expected value
     * @param func the supplier of the actual value (e.g. the window name or the page title)
     * @param maxWaitTime the maximum time to wait for the expected value
     * @throws InterruptedException if the waiting is interrupted
     */
    protected static void assertEquals(final String expected, final Supplier<String> func,
            final Duration maxWaitTime) throws InterruptedException {
        Assertions.assertEquals(expected, waitFor(expected, func, maxWaitTime));
    }

    /**
     * Asserts that the value returned by the given supplier is equal to the expected value.
     * The supplier is called repeatedly (every 50ms) until it returns the expected value
     * or the given time has passed. Use this instead of fixed waits in tests
     * that depend on background processing (e.g. timeouts or asynchronous requests).
     *
     * @param message the message to display if the assertion fails
     * @param expected the expected value
     * @param func the supplier of the actual value (e.g. the window name or the page title)
     * @param maxWaitTime the maximum time to wait for the expected value
     * @throws InterruptedException if the waiting is interrupted
     */
    protected static void assertEquals(final String message, final String expected,
            final Supplier<String> func, final Duration maxWaitTime) throws InterruptedException {
        Assertions.assertEquals(expected, waitFor(expected, func, maxWaitTime), message);
    }

    /**
     * Asserts that the value returned by the given supplier is equal to the expected value.
     * The supplier is called repeatedly (every 50ms) until it returns the expected value
     * or the given time has passed. Use this instead of fixed waits in tests
     * that depend on background processing (e.g. timeouts or asynchronous requests).
     *
     * @param expected the expected value
     * @param func the supplier of the actual value (e.g. the number of elements)
     * @param maxWaitTime the maximum time to wait for the expected value
     * @throws InterruptedException if the waiting is interrupted
     */
    protected static void assertEquals(final int expected, final Supplier<Integer> func,
            final Duration maxWaitTime) throws InterruptedException {
        Assertions.assertEquals(Integer.valueOf(expected), waitFor(expected, func, maxWaitTime));
    }

    /**
     * Asserts that the value returned by the given supplier is equal to the expected value.
     * The supplier is called repeatedly (every 50ms) until it returns the expected value
     * or the given time has passed. Use this instead of fixed waits in tests
     * that depend on background processing (e.g. timeouts or asynchronous requests).
     *
     * @param message the message to display if the assertion fails
     * @param expected the expected value
     * @param func the supplier of the actual value (e.g. the number of elements)
     * @param maxWaitTime the maximum time to wait for the expected value
     * @throws InterruptedException if the waiting is interrupted
     */
    protected static void assertEquals(final String message, final int expected,
            final Supplier<Integer> func, final Duration maxWaitTime) throws InterruptedException {
        Assertions.assertEquals(Integer.valueOf(expected), waitFor(expected, func, maxWaitTime), message);
    }

    /**
     * Asserts that the list returned by the given supplier contains the expected strings.
     * The supplier is called repeatedly (every 50ms) until the list contains the expected
     * strings or the given time has passed. Use this instead of fixed waits in tests
     * that depend on background processing (e.g. alerts collected from timeouts).
     *
     * @param expected the expected strings
     * @param func the supplier of the actual list (e.g. the collected alerts)
     * @param maxWaitTime the maximum time to wait for the expected strings
     * @throws InterruptedException if the waiting is interrupted
     */
    protected static void assertEquals(final String[] expected, final Supplier<List<String>> func,
            final Duration maxWaitTime) throws InterruptedException {
        assertEquals(null, expected, func, maxWaitTime);
    }

    /**
     * Asserts that the list returned by the given supplier contains the expected strings.
     * The supplier is called repeatedly (every 50ms) until the list contains the expected
     * strings or the given time has passed. Use this instead of fixed waits in tests
     * that depend on background processing (e.g. alerts collected from timeouts).
     *
     * @param message the message to display if the assertion fails
     * @param expected the expected strings
     * @param func the supplier of the actual list (e.g. the collected alerts)
     * @param maxWaitTime the maximum time to wait for the expected strings
     * @throws InterruptedException if the waiting is interrupted
     */
    protected static void assertEquals(final String message, final String[] expected,
            final Supplier<List<String>> func, final Duration maxWaitTime) throws InterruptedException {
        final String expectedString = Arrays.asList(expected).toString();
        final String actual = waitFor(expectedString, () -> String.valueOf(func.get()), maxWaitTime);
        Assertions.assertEquals(expectedString, actual, message);
    }

    /**
     * Calls the supplier (every 50ms) until it returns the expected value
     * or the given time has passed. The supplier is called at least once
     * and once more after the last wait.
     *
     * @param <T> the type of the value
     * @param expected the expected value
     * @param func the supplier of the actual value
     * @param maxWaitTime the maximum time to wait for the expected value
     * @return the last value returned by the supplier
     * @throws InterruptedException if the waiting is interrupted
     */
    private static <T> T waitFor(final T expected, final Supplier<T> func,
            final Duration maxWaitTime) throws InterruptedException {
        final long maxWait = System.currentTimeMillis() + maxWaitTime.toMillis();

        T actual = func.get();
        while (!Objects.equals(expected, actual) && System.currentTimeMillis() < maxWait) {
            Thread.sleep(42);
            actual = func.get();
        }
        return actual;
    }

    /**
     * Returns the mock WebConnection instance for the current test.
     * @return the mock WebConnection instance for the current test
     */
    protected MockWebConnection getMockWebConnection() {
        if (mockWebConnection_ == null) {
            mockWebConnection_ = new MockWebConnection();
        }
        return mockWebConnection_;
    }

    /**
     * Cleanup after a test.
     */
    @AfterEach
    public void releaseResources() {
        if (mockWebConnection_ != null) {
            mockWebConnection_.clear();
        }
    }

    /**
     * Gets the active JavaScript threads.
     * @return the threads
     */
    protected List<Thread> getJavaScriptThreads() {
        final Thread[] threads = new Thread[Thread.activeCount() + 10];
        Thread.enumerate(threads);
        final List<Thread> jsThreads = new ArrayList<>();
        for (final Thread t : threads) {
            if (t != null && t.getName().startsWith("JS executor for")) {
                jsThreads.add(t);
            }
        }

        return jsThreads;
    }

    /**
     * Read the content of the given file using our classloader.
     * @param fileName the file name
     * @return the content as string
     * @throws IOException in case of error
     */
    protected String getFileContent(final String fileName) throws IOException {
        final InputStream stream = getClass().getClassLoader().getResourceAsStream(fileName);
        assertNotNull(fileName, stream);
        return IOUtils.toString(stream, ISO_8859_1);
    }

    protected void compareImages(final String expected, final String current) throws IOException {
        if (current == null || !current.startsWith("data:image/") || current.indexOf(',') < 0) {
            assertEquals("Expected an image data url", expected, current);
            return;
        }
        final String currentBase64Image = current.split(",")[1];
        final byte[] currentImageBytes = Base64.getDecoder().decode(currentBase64Image);

        try (ByteArrayInputStream currentBis = new ByteArrayInputStream(currentImageBytes)) {
            final BufferedImage currentImage = ImageIO.read(currentBis);

            compareImages(expected, current, currentImage);
        }
    }

    protected void compareImages(final String expected,
            final String current, final BufferedImage currentImage) throws IOException {
        final String expectedBase64Image = expected.split(",")[1];
        final byte[] expectedImageBytes = Base64.getDecoder().decode(expectedBase64Image);

        try (ByteArrayInputStream expectedBis = new ByteArrayInputStream(expectedImageBytes)) {
            final BufferedImage expectedImage = ImageIO.read(expectedBis);

            if (expectedImage == null) {
                assertEquals("Could not decode expected image from base64 data", expected, current);
                return;
            }

            final BufferedImage normalizedExpected = blurAndFlatten(toRgb(expectedImage), 1);
            final BufferedImage normalizedCurrent = blurAndFlatten(toRgb(currentImage), 1);

            final ImageComparison imageComparison = new ImageComparison(normalizedExpected, normalizedCurrent);
            // imageComparison.setMinimalRectangleSize(10);
            imageComparison.setPixelToleranceLevel(0.15);
            imageComparison.setAllowingPercentOfDifferentPixels(5);

            final ImageComparisonResult imageComparisonResult = imageComparison.compareImages();
            final ImageComparisonState imageComparisonState = imageComparisonResult.getImageComparisonState();

            // debugOutput(expectedImage, currentImage, imageComparisonResult.getResult());

            if (ImageComparisonState.SIZE_MISMATCH == imageComparisonState) {
                final List<String> result = debugOutput(expectedImage, currentImage, null);

                String fail = "The images are different in size - "
                        + "expected: " + expectedImage.getWidth() + "x" + expectedImage.getHeight()
                        + " current: " + currentImage.getWidth() + "x" + currentImage.getHeight()
                        + " (expected: " + result.get(0)
                            + " current: " + result.get(1) + ")";
                if (current != null) {
                    fail += "; current data: '" + current + "'";
                }

                // fail(fail);
                assertEquals(fail, expected, current);
            }
            else if (ImageComparisonState.MISMATCH == imageComparisonState) {
                final List<String> result = debugOutput(expectedImage, currentImage, imageComparisonResult.getResult());

                String fail = "The images are different (expected: " + result.get(0)
                            + " current: " + result.get(1)
                            + " difference: " + result.get(2) + ")";
                if (current != null) {
                    fail += "; current data: '" + current + "'";
                }

                // fail(fail);
                assertEquals(fail, expected, current);
            }
        }
    }

    // flatten onto white background first to handle transparency
    private static BufferedImage toRgb(final BufferedImage src) {
        final int w = src.getWidth();
        final int h = src.getHeight();
        final BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        final Graphics2D g = dst.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.drawImage(src, 0, 0, null);
        g.dispose();

        return dst;
    }

    // box blur to absorb antialiasing and small pixel shifts
    private static BufferedImage blurAndFlatten(final BufferedImage img, final int radius) {
        final int w = img.getWidth();
        final int h = img.getHeight();
        final int[] pixels = img.getRGB(0, 0, w, h, null, 0, w);
        final int[] result = new int[pixels.length];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int r = 0, g = 0, b = 0, count = 0;
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        final int nx = x + dx;
                        final int ny = y + dy;
                        if (nx >= 0 && nx < w && ny >= 0 && ny < h) {
                            final int pixel = pixels[ny * w + nx];
                            r += (pixel >> 16) & 0xFF;
                            g += (pixel >> 8)  & 0xFF;
                            b +=  pixel        & 0xFF;
                            count++;
                        }
                    }
                }
                result[y * w + x] = 0xFF000000
                                   | ((r / count) << 16)
                                   | ((g / count) << 8)
                                   |  (b / count);
            }
        }

        final BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        dst.setRGB(0, 0, w, h, result, 0, w);
        return dst;
    }

    private List<String> debugOutput(final BufferedImage expectedImage,
            final BufferedImage currentImage,
            final BufferedImage differenceImage) throws IOException {
        final List<String> result = new ArrayList<>();

        final String dir = "target/imageComparison/" + testInfo_.getDisplayName();
        Files.createDirectories(Paths.get(dir));

        final String browser = getBrowserVersion().getNickname();

        final File expectedOut = new File(dir, browser + "_expected.png");
        ImageComparisonUtil.saveImage(expectedOut, expectedImage);
        result.add(expectedOut.getAbsolutePath());

        final File currentOut = new File(dir, browser + "_current.png");
        ImageComparisonUtil.saveImage(currentOut, currentImage);
        result.add(currentOut.getAbsolutePath());

        if (differenceImage != null) {
            final File differenceOut = new File(dir, browser + "_difference.png");
            ImageComparisonUtil.saveImage(differenceOut, differenceImage);
            result.add(differenceOut.getAbsolutePath());
        }
        return result;
    }

    protected void readExpectedAlertFromPng(final String testName) throws IOException {
        String resourceName = testName + "/nyi_" + getBrowserVersion().getNickname() + ".png";
        try (InputStream is = getClass().getResourceAsStream(resourceName)) {
            if (is != null) {
                final byte[] bytes = IOUtils.toByteArray(is);
                final String alert = "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
                setExpectedAlerts(alert);

                return;
            }
        }

        resourceName = testName + "/expected_" + getBrowserVersion().getNickname() + ".png";
        try (InputStream is = getClass().getResourceAsStream(resourceName)) {
            if (is == null) {
                throw new IllegalArgumentException("Resource named '" + resourceName + "' not found");
            }

            final byte[] bytes = IOUtils.toByteArray(is);
            final String alert = "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
            setExpectedAlerts(alert);
        }
    }
}