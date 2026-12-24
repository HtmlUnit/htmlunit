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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.htmlunit.util.UrlUtils;
import org.junit.jupiter.api.Test;

import jakarta.servlet.Servlet;

/**
 * Tests for https using a server without HTTP/2 support; HtmlUnit has to use HTTP/1.1.
 *
 * @author Ronald Brill
 */
public class Http2FallbackTest extends WebServerTestCase {

    @Override
    public SSLVariant getSSLVariant() {
        return SSLVariant.INSECURE;
    }

    /**
     * Https uses HTTP/1.1 if the server does not support HTTP/2.
     * @throws Exception if the test fails
     */
    @Test
    public void protocolHttps() throws Exception {
        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/headers", Http2Test.HeadersServlet.class);
        startWebServer("./", servlets);

        getWebClient().getOptions().setUseInsecureSSL(true);
        final WebResponse response = getWebClient().loadWebResponse(
                new WebRequest(UrlUtils.toUrlUnsafe("https://localhost:" + PORT2 + "/headers")));
        assertEquals(200, response.getStatusCode());
        assertEquals("OK", response.getStatusMessage());

        final List<String> lines = List.of(response.getContentAsString().split("\n"));
        assertEquals("HTTP/1.1", lines.get(0));
        assertTrue(lines.toString(), lines.contains("Connection: keep-alive"));
        assertTrue(lines.toString(), lines.contains("Host: localhost:" + PORT2));
    }
}
