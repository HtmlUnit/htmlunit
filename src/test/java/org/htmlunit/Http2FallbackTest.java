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

import static org.htmlunit.util.PrimitiveHttp2Server.H2;
import static org.htmlunit.util.PrimitiveHttp2Server.HTTP11;
import static org.htmlunit.util.PrimitiveHttp2Server.HTTP_1_1_REQUIRED;
import static org.htmlunit.util.PrimitiveHttp2Server.PROTOCOL_ERROR;
import static org.htmlunit.util.PrimitiveHttp2Server.REFUSED_STREAM;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

import org.htmlunit.html.HtmlPage;
import org.htmlunit.util.PrimitiveHttp2Server;
import org.htmlunit.util.PrimitiveHttp2Server.Answer;
import org.htmlunit.util.PrimitiveHttp2Server.Request;
import org.htmlunit.util.PrimitiveProxyServer;
import org.htmlunit.util.PrimitiveWebServer;
import org.htmlunit.util.UrlUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.servlet.Servlet;

/**
 * Tests for https using a server without HTTP/2 support; HtmlUnit has to use HTTP/1.1.
 *
 * @author Ronald Brill
 */
public class Http2FallbackTest extends WebServerTestCase {

    private static final Function<Request, Answer> OK = request -> Answer.response(200, "ok");

    private static final Function<Request, Answer> HTTP11_REQUIRED =
            request -> request.isHttp2() ? Answer.reset(HTTP_1_1_REQUIRED) : Answer.response(200, "ok");

    private static final String HTTP_RESPONSE =
            "HTTP/1.1 200 OK\r\nContent-Length: 2\r\nContent-Type: text/plain\r\n\r\nok";

    private static final String XHR_PAGE = "<html><body><script>"
            + "var xhr = new XMLHttpRequest();"
            + "xhr.open('POST', '/xhr', false);"
            + "xhr.send('data');"
            + "document.title = xhr.responseText;"
            + "</script></body></html>";

    private static final String WEB_SOCKET_PAGE = "<html><body><script>"
            + "new WebSocket('wss://' + location.host + '/socket');"
            + "</script></body></html>";

    /**
     * The certificates of the servers are not trusted.
     */
    @BeforeEach
    public void useInsecureSSL() {
        getWebClient().getOptions().setUseInsecureSSL(true);
    }

    @Override
    public SSLVariant getSSLVariant() {
        return SSLVariant.INSECURE;
    }

    private static WebRequest request(final String url) throws IOException {
        return new WebRequest(new URL(url));
    }

    private String load(final String url) throws IOException {
        return getWebClient().loadWebResponse(request(url)).getContentAsString();
    }

    private String post(final String url) throws IOException {
        final WebRequest request = new WebRequest(new URL(url), HttpMethod.POST);
        request.setRequestBody("data");
        return getWebClient().loadWebResponse(request).getContentAsString();
    }

    private void addNTLMCredentials(final PrimitiveHttp2Server server) {
        ((DefaultCredentialsProvider) getWebClient().getCredentialsProvider())
                .addNTLMCredentials("user", "password".toCharArray(), "localhost", server.getPort(), "", "");
    }

    /**
     * Like a real server, the connection is authenticated and not the request; the credentials are not checked.
     */
    private static Function<Request, Answer> ntlmServer() {
        final Set<Integer> authenticated = ConcurrentHashMap.newKeySet();
        return request -> {
            if (!request.isHttp2() && request.headers().containsKey("authorization")) {
                authenticated.add(request.connection());
            }
            return authenticated.contains(request.connection())
                    ? Answer.response(200, "ok") : Answer.response(401, "", "WWW-Authenticate", "NTLM");
        };
    }

    private static Function<Request, Answer> redirect(final int status, final String location) {
        return request -> Answer.response(status, "", "Location", location);
    }

    private static void assertRequests(final PrimitiveHttp2Server server, final String... expected) {
        final List<String> requests = new ArrayList<>();
        server.getRequests().forEach(request -> requests.add(request.toString()));
        assertEquals(List.of(expected), requests);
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

        final WebResponse response = getWebClient().loadWebResponse(
                new WebRequest(UrlUtils.toUrlUnsafe("https://localhost:" + PORT2 + "/headers")));
        assertEquals(200, response.getStatusCode());
        assertEquals("OK", response.getStatusMessage());

        final List<String> lines = List.of(response.getContentAsString().split("\n"));
        assertEquals("HTTP/1.1", lines.get(0));
        assertTrue(lines.toString(), lines.contains("Connection: keep-alive"));
        assertTrue(lines.toString(), lines.contains("Host: localhost:" + PORT2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void negotiateHttp2() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(OK, H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 GET /a");
        }
    }

    /**
     * The server supports ALPN but not HTTP/2.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void negotiateHttp11Only() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(OK, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertEquals("ok", load(server.getUrl("/b")));
            assertRequests(server,
                    "1 http/1.1 GET /a",
                    "1 http/1.1 GET /b");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void negotiateWithoutAlpn() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(OK)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server,
                    "1 http/1.1 GET /a");
        }
    }

    /**
     * The browsers send the request again using HTTP/1.1, and use this for all the following requests.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredGet() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertEquals("ok", load(server.getUrl("/b")));
            assertRequests(server,
                    "1 h2 GET /a",
                    "2 http/1.1 GET /a",
                    "2 http/1.1 GET /b");
        }
    }

    /**
     * This is safe for every method.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredPost() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 POST /a data",
                    "2 http/1.1 POST /a data");
        }
    }

    /**
     * The same for the whole connection.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredGoAway() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> request.isHttp2()
                            ? Answer.goAway(HTTP_1_1_REQUIRED) : Answer.response(200, "ok"), H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 POST /a data",
                    "2 http/1.1 POST /a data");
        }
    }

    /**
     * Only a part of the server requires HTTP/1.1.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredSecondRequest() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> request.isHttp2() && "/b".equals(request.path())
                            ? Answer.reset(HTTP_1_1_REQUIRED) : Answer.response(200, "ok"), H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertEquals("ok", load(server.getUrl("/b")));
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 GET /a",
                    "1 h2 GET /b",
                    "2 http/1.1 GET /b",
                    "2 http/1.1 GET /a");
        }
    }

    /**
     * The headers are the ones of a HTTP/1.1 request.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredHeaders() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));

            final Map<String, String> http2 = server.getRequests().get(0).headers();
            final Map<String, String> http11 = server.getRequests().get(1).headers();
            assertEquals("localhost:" + server.getPort(), http2.get(":authority"));
            assertEquals("localhost:" + server.getPort(), http11.get("host"));
            assertEquals("keep-alive", http11.get("connection"));
            assertNull(http2.get("connection"));
            assertEquals(http2.get("user-agent"), http11.get("user-agent"));
            assertEquals(http2.get("accept"), http11.get("accept"));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void requiredStatusMessage() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11)) {
            final WebResponse response = getWebClient().loadWebResponse(request(server.getUrl("/a")));
            assertEquals("Test", response.getStatusMessage());
        }
    }

    /**
     * It is not possible to send the request again, but the next one uses HTTP/1.1.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredResponseStarted() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> request.isHttp2()
                            ? Answer.resetAfterHead(HTTP_1_1_REQUIRED) : Answer.response(200, "ok"), H2, HTTP11)) {
            Assertions.assertThrows(IOException.class, () -> load(server.getUrl("/a")));
            assertEquals("ok", load(server.getUrl("/b")));
            assertRequests(server,
                    "1 h2 GET /a",
                    "2 http/1.1 GET /b");
        }
    }

    /**
     * There is no endless loop if HTTP/1.1 is not supported.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredNotSupported() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(request -> Answer.reset(HTTP_1_1_REQUIRED), H2)) {
            Assertions.assertThrows(IOException.class, () -> load(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 GET /a");
        }
    }

    /**
     * The other servers are not affected.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredOtherServer() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11);
                PrimitiveHttp2Server other = new PrimitiveHttp2Server(OK, H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertEquals("ok", load(other.getUrl("/a")));
            assertRequests(other, "1 h2 GET /a");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void requiredParallel() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11)) {
            final ExecutorService executor = Executors.newFixedThreadPool(5);
            try {
                final List<Callable<String>> tasks = new ArrayList<>();
                for (int i = 0; i < 20; i++) {
                    tasks.add(() -> post(server.getUrl("/a")));
                }
                for (final Future<String> result : executor.invokeAll(tasks)) {
                    assertEquals("ok", result.get());
                }
            }
            finally {
                executor.shutdownNow();
            }
            assertEquals(20, (int) server.getRequests().stream().filter(request -> !request.isHttp2()).count());
        }
    }

    /**
     * Inside of the tunnel of a proxy.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requiredProxy() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11)) {
            try (PrimitiveProxyServer proxy = new PrimitiveProxyServer(server.getPort())) {
                getWebClient().getOptions().setProxyConfig(new ProxyConfig("localhost", proxy.getPort(), null));
                assertEquals("ok", load("https://www.example.invalid/a"));
                assertEquals(2, proxy.getRequests().size());
            }
            assertRequests(server,
                    "1 h2 GET /a",
                    "2 http/1.1 GET /a");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void requiredSocksProxy() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11)) {
            try (PrimitiveProxyServer proxy = new PrimitiveProxyServer(server.getPort())) {
                getWebClient().getOptions().setProxyConfig(new ProxyConfig("localhost", proxy.getPort(), null, true));
                assertEquals("ok", load(server.getUrl("/a")));
                assertEquals(2, proxy.getRequests().size());
            }
            assertRequests(server,
                    "1 h2 GET /a",
                    "2 http/1.1 GET /a");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void requiredXhr() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> "/page".equals(request.path())
                            ? Answer.response(200, XHR_PAGE, "Content-Type", "text/html")
                            : HTTP11_REQUIRED.apply(request), H2, HTTP11)) {
            final HtmlPage page = getWebClient().getPage(server.getUrl("/page"));
            assertEquals("ok", page.getTitleText());
            assertRequests(server,
                    "1 h2 GET /page",
                    "1 h2 POST /xhr data",
                    "2 http/1.1 POST /xhr data");
        }
    }

    /**
     * The server has not processed the request.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void refusedGet() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> request.connection() == 1
                            ? Answer.reset(REFUSED_STREAM) : Answer.response(200, "ok"), H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 GET /a",
                    "2 h2 GET /a");
        }
    }

    /**
     * The server has not processed the request, this is safe for every method.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void refusedPost() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> request.connection() == 1
                            ? Answer.reset(REFUSED_STREAM) : Answer.response(200, "ok"), H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 POST /a data",
                    "2 h2 POST /a data");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void refusedAlways() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> Answer.reset(REFUSED_STREAM), H2, HTTP11)) {
            Assertions.assertThrows(IOException.class, () -> post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 POST /a data",
                    "2 h2 POST /a data",
                    "3 h2 POST /a data",
                    "4 h2 POST /a data");
        }
    }

    /**
     * The server closes the connection, and the request was not processed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void goAwayPost() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> request.connection() == 1
                            ? Answer.goAway(0) : Answer.response(200, "ok"), H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 POST /a data",
                    "2 h2 POST /a data");
        }
    }

    /**
     * There is neither a retry nor a fallback for the other errors.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void protocolError() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> Answer.reset(PROTOCOL_ERROR), H2, HTTP11)) {
            Assertions.assertThrows(IOException.class, () -> load(server.getUrl("/a")));
            Assertions.assertThrows(IOException.class, () -> post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 GET /a",
                    "2 h2 POST /a data");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirectHttp2ToHttp11() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(302, target.getUrl("/b")), H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server, "1 h2 GET /a");
            assertRequests(target, "1 http/1.1 GET /b");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirectHttp11ToHttp2() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, H2, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(302, target.getUrl("/b")), HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server, "1 http/1.1 GET /a");
            assertRequests(target, "1 h2 GET /b");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirectHttp2ToHttp2() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, H2, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(302, target.getUrl("/b")), H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server, "1 h2 GET /a");
            assertRequests(target, "1 h2 GET /b");
        }
    }

    /**
     * The POST is replaced by a GET.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void redirectPostHttp2ToHttp11() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(302, target.getUrl("/b")), H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server, "1 h2 POST /a data");
            assertRequests(target, "1 http/1.1 GET /b");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirectPostHttp2ToHttp11KeepMethod() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(307, target.getUrl("/b")), H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server, "1 h2 POST /a data");
            assertRequests(target, "1 http/1.1 POST /b data");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirectPostHttp11ToHttp2KeepMethod() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, H2, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(308, target.getUrl("/b")), HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server, "1 http/1.1 POST /a data");
            assertRequests(target, "1 h2 POST /b data");
        }
    }

    /**
     * From https to http.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void redirectHttp2ToHttp() throws Exception {
        try (PrimitiveWebServer target = new PrimitiveWebServer(null, HTTP_RESPONSE, null);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(307, "http://localhost:" + target.getPort() + "/b"), H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server, "1 h2 POST /a data");
            final String request = target.getRequests().get(0);
            assertTrue(request, request.startsWith("POST /b HTTP/1.1\r\nHost: localhost:" + target.getPort() + "\r\n"));
            assertTrue(request, request.contains("\r\nConnection: keep-alive\r\n"));
            assertTrue(request, request.endsWith("\r\n\r\ndata"));
        }
    }

    /**
     * From http to https.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void redirectHttpToHttp2() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, H2, HTTP11);
                PrimitiveWebServer server = new PrimitiveWebServer(null, "HTTP/1.1 307 Redirect\r\nLocation: "
                        + target.getUrl("/b") + "\r\nContent-Length: 0\r\n\r\n", null)) {
            assertEquals("ok", post("http://localhost:" + server.getPort() + "/a"));
            assertRequests(target, "1 h2 POST /b data");
            final Map<String, String> headers = target.getRequests().get(0).headers();
            assertNull(headers.get("connection"));
            assertNull(headers.get("host"));
            assertEquals("localhost:" + target.getPort(), headers.get(":authority"));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirectHttp2ToHttp11AndBack() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, H2, HTTP11);
                PrimitiveHttp2Server second = new PrimitiveHttp2Server(
                        redirect(307, target.getUrl("/c")), HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(307, second.getUrl("/b")), H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server, "1 h2 POST /a data");
            assertRequests(second, "1 http/1.1 POST /b data");
            assertRequests(target, "1 h2 POST /c data");
        }
    }

    /**
     * The target of the redirect (the same server) requires HTTP/1.1.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void redirectToRequired() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> "/a".equals(request.path())
                            ? Answer.response(307, "", "Location", "/b") : HTTP11_REQUIRED.apply(request),
                        H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 POST /a data",
                    "1 h2 POST /b data",
                    "2 http/1.1 POST /b data");
        }
    }

    /**
     * The redirect is the answer of the HTTP/1.1 request, the same server is used.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void redirectFromRequired() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> !request.isHttp2() && "/a".equals(request.path())
                            ? Answer.response(307, "", "Location", "/b") : HTTP11_REQUIRED.apply(request),
                        H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 POST /a data",
                    "2 http/1.1 POST /a data",
                    "2 http/1.1 POST /b data");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirectToRequiredOtherServer() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(HTTP11_REQUIRED, H2, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(307, target.getUrl("/b")), H2, HTTP11)) {
            assertEquals("ok", post(server.getUrl("/a")));
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server, "1 h2 POST /a data", "1 h2 POST /a data");
            assertRequests(target, "1 h2 POST /b data", "2 http/1.1 POST /b data", "2 http/1.1 POST /b data");
        }
    }

    /**
     * The cookies are available for both protocols.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void redirectCookies() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(OK, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        request -> Answer.response(302, "", "Location", target.getUrl("/b"),
                                                        "Set-Cookie", "name=value; path=/"), H2, HTTP11)) {
            assertEquals("ok", load(server.getUrl("/a")));
            assertEquals("name=value", target.getRequests().get(0).headers().get("cookie"));
        }
    }

    /**
     * NTLM is not possible with HTTP/2, like Chrome the request is sent again using HTTP/1.1.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void ntlmGet() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(ntlmServer(), H2, HTTP11)) {
            addNTLMCredentials(server);
            assertEquals("ok", load(server.getUrl("/a")));
            assertEquals("ok", load(server.getUrl("/b")));
            assertRequests(server,
                    "1 h2 GET /a",
                    "2 http/1.1 GET /a",
                    "2 http/1.1 GET /a",
                    "2 http/1.1 GET /b");
            final String authorization = server.getRequests().get(2).headers().get("authorization");
            assertTrue(authorization, authorization.startsWith("NTLM "));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void ntlmPost() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(ntlmServer(), H2, HTTP11)) {
            addNTLMCredentials(server);
            assertEquals("ok", post(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 POST /a data",
                    "2 http/1.1 POST /a data",
                    "2 http/1.1 POST /a data");
        }
    }

    /**
     * There is no reason to send the request again.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void ntlmWithoutCredentials() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(ntlmServer(), H2, HTTP11)) {
            assertEquals(401, getWebClient().loadWebResponse(request(server.getUrl("/a"))).getStatusCode());
            assertRequests(server,
                    "1 h2 GET /a");
        }
    }

    /**
     * Basic is used because there are only credentials for this.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void ntlmOtherCredentials() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> request.headers().containsKey("authorization") ? Answer.response(200, "ok")
                            : Answer.response(401, "", "WWW-Authenticate", "NTLM",
                                                    "WWW-Authenticate", "Basic realm=\"test\""), H2, HTTP11)) {
            ((DefaultCredentialsProvider) getWebClient().getCredentialsProvider())
                    .addCredentials("user", "password".toCharArray(), "localhost", server.getPort(), null);
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server,
                    "1 h2 GET /a",
                    "1 h2 GET /a");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirectToNtlm() throws Exception {
        try (PrimitiveHttp2Server target = new PrimitiveHttp2Server(ntlmServer(), H2, HTTP11);
                PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                        redirect(302, target.getUrl("/b")), H2, HTTP11)) {
            addNTLMCredentials(target);
            assertEquals("ok", load(server.getUrl("/a")));
            assertRequests(server, "1 h2 GET /a");
            assertRequests(target, "1 h2 GET /b", "2 http/1.1 GET /b", "2 http/1.1 GET /b");
        }
    }

    /**
     * WebSockets are always using HTTP/1.1.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void webSocket() throws Exception {
        try (PrimitiveHttp2Server server = new PrimitiveHttp2Server(
                request -> request.isHttp2()
                            ? Answer.response(200, WEB_SOCKET_PAGE, "Content-Type", "text/html")
                            : Answer.response(403, ""), H2, HTTP11)) {
            getWebClient().getPage(server.getUrl("/page"));
            for (int i = 0; i < 500 && server.getRequests().size() < 2; i++) {
                Thread.sleep(10);
            }
            assertRequests(server,
                    "1 h2 GET /page",
                    "2 http/1.1 GET /socket");
        }
    }
}
