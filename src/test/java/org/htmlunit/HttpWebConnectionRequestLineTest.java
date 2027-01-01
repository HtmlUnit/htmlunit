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
package org.htmlunit;

import java.net.URL;

import org.htmlunit.util.PrimitiveWebServer;
import org.junit.jupiter.api.Test;

/**
 * Tests for the request line sent by {@link HttpWebConnection}: it contains the path and the query of the url
 * without any change.
 *
 * @author Ronald Brill
 */
public class HttpWebConnectionRequestLineTest extends SimpleWebTestCase {

    private static final String RESPONSE = "HTTP/1.1 200 OK\r\n"
            + "Content-Length: 2\r\n"
            + "Content-Type: text/html\r\n"
            + "Connection: close\r\n"
            + "\r\n"
            + "Hi";

    /**
     * The request line for a proxy contains the complete url.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void proxy() throws Exception {
        final WebClient webClient = getWebClient();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, RESPONSE, RESPONSE)) {
            webClient.getOptions().setProxyConfig(new ProxyConfig("localhost", server.getPort(), "http"));
            webClient.getPage("http://htmlunit.invalid/a%//b?c%");

            final String sent = server.getRequests().get(0);
            assertEquals("GET http://htmlunit.invalid/a%//b?c% HTTP/1.1", requestLine(sent));
            assertTrue(sent, sent.contains("\r\nProxy-Connection: keep-alive\r\n"));
            assertFalse(sent, sent.contains("\r\nConnection:"));
        }
    }

    /**
     * The request line for a proxy contains the encoded name of the host (punycode).
     *
     * @throws Exception if the test fails
     */
    @Test
    public void proxyInternationalizedHost() throws Exception {
        final WebClient webClient = getWebClient();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, RESPONSE, RESPONSE)) {
            webClient.getOptions().setProxyConfig(new ProxyConfig("localhost", server.getPort(), null));
            webClient.getPage("http://m\u00fcller.invalid:81/a%?b");
            webClient.getPage("http://\u0436.invalid");

            final String sent = server.getRequests().get(0);
            assertEquals("GET http://xn--mller-kva.invalid:81/a%?b HTTP/1.1", requestLine(sent));
            assertTrue(sent, sent.contains("\r\nHost: xn--mller-kva.invalid:81\r\n"));
            assertEquals("GET http://xn--f1a.invalid/ HTTP/1.1", requestLine(server.getRequests().get(1)));
        }
    }

    /**
     * The same for a request sent again because of the authentication.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void proxyInternationalizedHostAuthentication() throws Exception {
        final String unauthorized = "HTTP/1.1 407 Proxy Authentication Required\r\n"
                + "Proxy-Authenticate: Digest realm=\"test\", qop=\"auth\", nonce=\"abc\", opaque=\"def\"\r\n"
                + "Content-Length: 0\r\n"
                + "Connection: close\r\n"
                + "\r\n";

        final WebClient webClient = getWebClient();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, unauthorized, RESPONSE)) {
            webClient.getOptions().setProxyConfig(new ProxyConfig("localhost", server.getPort(), null));
            final DefaultCredentialsProvider provider = new DefaultCredentialsProvider();
            provider.addCredentials("user", "password".toCharArray());
            webClient.setCredentialsProvider(provider);
            webClient.getPage("http://m\u00fcller.invalid/a");

            assertEquals(2, server.getRequests().size());
            assertEquals("GET http://xn--mller-kva.invalid/a HTTP/1.1", requestLine(server.getRequests().get(0)));
            final String sent = server.getRequests().get(1);
            assertEquals("GET http://xn--mller-kva.invalid/a HTTP/1.1", requestLine(sent));
            assertTrue(sent, sent.contains("uri=\"http://xn--mller-kva.invalid/a\""));
        }
    }

    /**
     * The headers and the body are not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void postWithHeader() throws Exception {
        final WebClient webClient = getWebClient();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, RESPONSE, RESPONSE)) {
            final WebRequest request
                    = new WebRequest(new URL("http://localhost:" + server.getPort() + "/a%"), HttpMethod.POST);
            request.setAdditionalHeader("X-Test", "header");
            request.setRequestBody("content");
            webClient.getPage(request);

            final String sent = server.getRequests().get(0);
            assertEquals("POST /a% HTTP/1.1", requestLine(sent));
            assertTrue(sent, sent.contains("\r\nX-Test: header\r\n"));
            assertTrue(sent, sent.contains("\r\nContent-Length: 7\r\n"));
        }
    }

    /**
     * The path and query of a request is not used for the next one.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void nextRequest() throws Exception {
        final WebClient webClient = getWebClient();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, RESPONSE, RESPONSE)) {
            webClient.getPage("http://localhost:" + server.getPort() + "/a%");
            webClient.getPage("http://localhost:" + server.getPort() + "/b");

            assertEquals("GET /a% HTTP/1.1", requestLine(server.getRequests().get(0)));
            assertEquals("GET /b HTTP/1.1", requestLine(server.getRequests().get(1)));
        }
    }

    /**
     * The response of a digest authentication is calculated with the uri; the uri of the header and
     * the one of the request line have to be the same.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void digestAuthentication() throws Exception {
        final String unauthorized = "HTTP/1.1 401 Unauthorized\r\n"
                + "WWW-Authenticate: Digest realm=\"test\", qop=\"auth\", nonce=\"abc\", opaque=\"def\"\r\n"
                + "Content-Length: 0\r\n"
                + "Connection: close\r\n"
                + "\r\n";

        final WebClient webClient = getWebClient();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, unauthorized, RESPONSE)) {
            final DefaultCredentialsProvider provider = new DefaultCredentialsProvider();
            provider.addCredentials("user", "password".toCharArray());
            webClient.setCredentialsProvider(provider);
            webClient.getPage("http://localhost:" + server.getPort() + "/a%");

            assertEquals("GET /a% HTTP/1.1", requestLine(server.getRequests().get(0)));
            final String sent = server.getRequests().get(1);
            assertEquals("GET /a% HTTP/1.1", requestLine(sent));
            assertTrue(sent, sent.contains("uri=\"/a%\""));
        }
    }

    private static String requestLine(final String request) {
        return request.substring(0, request.indexOf("\r\n"));
    }
}
