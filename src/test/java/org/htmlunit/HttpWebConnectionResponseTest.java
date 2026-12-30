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

import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.PrimitiveWebServer;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for responses that are not (completely) valid but accepted by the browsers.
 *
 * @author Ronald Brill
 */
public class HttpWebConnectionResponseTest extends WebDriverTestCase {

    private static final String HTML = "<html><head><title>done</title></head><body>content</body></html>";

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void contentLengthTwice() throws Exception {
        response("Content-Length: " + HTML.length() + "\r\n"
                + "Content-Length: " + HTML.length() + "\r\n", HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void contentLengthNegative() throws Exception {
        response("Content-Length: -1\r\n", HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void contentLengthNotANumber() throws Exception {
        response("Content-Length: abc\r\n", HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void contentLengthEmpty() throws Exception {
        response("Content-Length: \r\n", HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void transferEncodingIdentity() throws Exception {
        response("Transfer-Encoding: identity\r\n", HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void transferEncodingIdentityContentLength() throws Exception {
        response("Transfer-Encoding: identity\r\n"
                + "Content-Length: " + HTML.length() + "\r\n", HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void transferEncodingChunked() throws Exception {
        response("Transfer-Encoding: chunked\r\n", chunk(HTML) + "0\r\n\r\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void transferEncodingChunkedTwice() throws Exception {
        response("Transfer-Encoding: chunked\r\n"
                + "transfer-encoding: chunked\r\n", chunk(HTML) + "0\r\n\r\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void transferEncodingChunkedContentLength() throws Exception {
        response("Content-Length: 3\r\n"
                + "Transfer-Encoding: chunked\r\n", chunk(HTML) + "0\r\n\r\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void longHeader() throws Exception {
        response("Content-Security-Policy: img-src " + "https://htmlunit.org ".repeat(1_000) + "\r\n", HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void manyHeaders() throws Exception {
        response("X-Test: HtmlUnit\r\n".repeat(300), HTML);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void wrongProtocolVersion() throws Exception {
        response("HTTP/2.0 200 OK", "", HTML);
    }

    private static String chunk(final String content) {
        return Integer.toHexString(content.length()) + "\r\n" + content + "\r\n";
    }

    private void response(final String headers, final String body) throws Exception {
        response("HTTP/1.1 200 OK", headers, body);
    }

    private void response(final String statusLine, final String headers, final String body) throws Exception {
        final String response = statusLine + "\r\n"
                + "Content-Type: text/html\r\n"
                + headers
                + "\r\n"
                + body;

        shutDownAll();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, response, response)) {
            final WebDriver driver = getWebDriver();
            driver.get("http://localhost:" + server.getPort() + "/");
            assertTitle(driver, getExpectedAlerts()[0]);
        }
    }
}
