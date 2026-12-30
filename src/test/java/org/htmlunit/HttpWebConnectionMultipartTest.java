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

import java.util.List;

import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.PrimitiveWebServer;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for the multipart/form-data requests.
 *
 * @author Ronald Brill
 */
public class HttpWebConnectionMultipartTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"----WebKitFormBoundary", "38"},
            FF = {"----geckoformboundary", "true"},
            FF_ESR = {"----geckoformboundary", "true"})
    public void boundary() throws Exception {
        final String request = submit("UTF-8", "<input name='text' value='value'>");
        final String boundary = request.substring(request.indexOf("; boundary=") + "; boundary=".length())
                                    .split("\r\n")[0];

        final String prefix = getExpectedAlerts()[0];
        assertTrue(boundary, boundary.startsWith(prefix));
        if ("true".equals(getExpectedAlerts()[1])) {
            // two random numbers
            assertTrue(boundary, boundary.substring(prefix.length()).matches("[0-9a-f]{2,32}"));
        }
        else {
            assertEquals(Integer.parseInt(getExpectedAlerts()[1]), boundary.length());
        }

        assertTrue(request, request.endsWith("\r\n\r\n--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"text\"\r\n"
                + "\r\n"
                + "value\r\n"
                + "--" + boundary + "--\r\n"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("name=\"\u00e4\u20ac\"\r\n\r\n\u00e4\u20ac\r\n")
    public void nameNotAsciiUtf8() throws Exception {
        final String request = submit("UTF-8", "<input name='&auml;&euro;' value='&auml;&euro;'>");
        assertTrue(request, request.contains(getExpectedAlerts()[0]));
    }

    private String submit(final String charset, final String field) throws Exception {
        final String html = "<html><body>"
                + "<form id='form' method='post' enctype='multipart/form-data' action='/submit'>"
                + field
                + "</form>"
                + "<script>document.getElementById('form').submit();</script>"
                + "</body></html>";
        final String head = "HTTP/1.1 200 OK\r\n"
                + "Content-Type: text/html; charset=" + charset + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";

        shutDownAll();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, head + html, head + "<title>done</title>")) {
            final WebDriver driver = getWebDriver();
            driver.get("http://localhost:" + server.getPort() + "/");
            assertTitle(driver, "done");

            final List<String> requests = server.getRequests();
            assertEquals(2, requests.size());
            return requests.get(1);
        }
    }
}
