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

import java.io.IOException;
import java.net.ConnectException;
import java.net.ServerSocket;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.PrimitiveWebServer;
import org.htmlunit.util.UrlUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for the proxy auto-config support of the {@link WebClient}.
 *
 * @author Ronald Brill
 */
public class WebClientProxyAutoConfigTest extends SimpleWebTestCase {

    private static final String SCRIPT_URL = "http://wpad.example.com/proxy.pac";
    private static final String PAGE_URL = "http://www.example.com/";

    /**
     * Creates the script.
     *
     * @param result the result of the function
     * @return the script
     */
    private static String script(final String result) {
        return "function FindProxyForURL(url, host) { return " + result + "; }";
    }

    /**
     * Configures the client.
     *
     * @param result the result of the script
     * @return the connection
     * @throws Exception in case of error
     */
    private MockWebConnection setup(final String result) throws Exception {
        final MockWebConnection connection = new MockWebConnection();
        connection.setResponse(new URL(SCRIPT_URL), script(result), "application/x-ns-proxy-autoconfig");
        connection.setDefaultResponse(DOCTYPE_HTML + "<html></html>");

        final WebClient webClient = getWebClient();
        webClient.setWebConnection(connection);
        webClient.getOptions().getProxyConfig().setProxyAutoConfigUrl(SCRIPT_URL);
        return connection;
    }

    /**
     * Checks the proxy of the last request.
     *
     * @param connection the connection
     * @param host the expected host
     * @param port the expected port
     * @param scheme the expected scheme
     * @param socks the expected SOCKS flag
     */
    private void assertProxy(final MockWebConnection connection, final String host, final int port,
            final String scheme, final boolean socks) {
        final WebRequest request = connection.getLastWebRequest();
        assertEquals(PAGE_URL, request.getUrl());
        assertEquals(host, request.getProxyHost());
        assertEquals(port, request.getProxyPort());
        assertEquals(scheme, request.getProxyScheme());
        assertEquals(socks, request.isSocksProxy());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void proxy() throws Exception {
        final MockWebConnection connection = setup("'PROXY proxy:8080; DIRECT'");
        getWebClient().getPage(PAGE_URL);
        assertProxy(connection, "proxy", 8080, null, false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void https() throws Exception {
        final MockWebConnection connection = setup("'HTTPS proxy:8443'");
        getWebClient().getPage(PAGE_URL);
        assertProxy(connection, "proxy", 8443, "https", false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void socks5() throws Exception {
        final MockWebConnection connection = setup("'SOCKS5 proxy:1080'");
        getWebClient().getPage(PAGE_URL);
        assertProxy(connection, "proxy", 1080, null, true);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void nullResult() throws Exception {
        final MockWebConnection connection = setup("null");
        getWebClient().getPage(PAGE_URL);
        assertProxy(connection, null, 0, null, false);
    }

    /**
     * There is no direct connection if the proxy is not supported.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void notSupported() throws Exception {
        final MockWebConnection connection = setup("'SOCKS4 proxy:1080'");
        Assertions.assertThrows(IOException.class, () -> getWebClient().getPage(PAGE_URL));
        assertEquals(1, connection.getRequestCount());
    }

    /**
     * The script is loaded only once, without a proxy, and not into the current window.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void scriptIsNotPartOfTheHistory() throws Exception {
        final MockWebConnection connection = setup("'PROXY proxy:8080'");
        final WebClient webClient = getWebClient();
        webClient.getPage(PAGE_URL);
        assertEquals(2, connection.getRequestCount());
        assertEquals(1, webClient.getCurrentWindow().getHistory().getLength());

        webClient.getPage(PAGE_URL + "?second");
        assertEquals(3, connection.getRequestCount());
        assertEquals(2, webClient.getCurrentWindow().getHistory().getLength());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void scriptRedirected() throws Exception {
        final MockWebConnection connection = setup("''");
        final String location = "http://wpad.example.com/other.pac";
        final List<NameValuePair> headers = Collections.singletonList(new NameValuePair("Location", location));
        connection.setResponse(new URL(SCRIPT_URL), "", 302, "Found", MimeType.TEXT_HTML, headers);
        connection.setResponse(new URL(location), script("'PROXY proxy:8080'"), MimeType.TEXT_PLAIN);

        getWebClient().getPage(PAGE_URL);
        assertProxy(connection, "proxy", 8080, null, false);
        assertEquals(3, connection.getRequestCount());
    }

    /**
     * The error page is not used as script, regardless of the options.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void scriptNotFound() throws Exception {
        final MockWebConnection connection = setup("''");
        connection.setResponse(new URL(SCRIPT_URL), "", 404, "Not Found", MimeType.TEXT_HTML, Collections.emptyList());

        final WebClient webClient = getWebClient();
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        Assertions.assertThrows(FailingHttpStatusCodeException.class, () -> webClient.getPage(PAGE_URL));
        assertEquals(1, connection.getRequestCount());

        // available again
        connection.setResponse(new URL(SCRIPT_URL), script("'PROXY proxy:8080'"), MimeType.TEXT_PLAIN);
        webClient.getPage(PAGE_URL);
        assertProxy(connection, "proxy", 8080, null, false);
    }

    /**
     * @param dir the folder for the script
     * @throws Exception if the test fails
     */
    @Test
    public void scriptFromFile(@TempDir final Path dir) throws Exception {
        final MockWebConnection connection = setup("''");
        final Path file = Files.writeString(dir.resolve("proxy.pac"), script("'PROXY proxy:8080'"));
        getWebClient().getOptions().getProxyConfig().setProxyAutoConfigUrl(file.toUri().toURL().toExternalForm());

        getWebClient().getPage(PAGE_URL);
        assertProxy(connection, "proxy", 8080, null, false);
    }

    /**
     * Records the proxies; the ones with a name starting with 'down' are not available.
     */
    private static final class ProxyConnection extends MockWebConnection {
        private final List<String> proxies_ = new ArrayList<>();

        @Override
        public WebResponse getResponse(final WebRequest request) throws IOException {
            if (!SCRIPT_URL.equals(request.getUrl().toExternalForm())) {
                final String host = String.valueOf(request.getProxyHost());
                proxies_.add(host);
                if (host.startsWith("down")) {
                    throw new ConnectException(host);
                }
                if (host.startsWith("broken")) {
                    throw new IOException(host);
                }
            }
            return super.getResponse(request);
        }
    }

    /**
     * Configures the client.
     *
     * @param result the result of the script
     * @return the connection
     * @throws Exception in case of error
     */
    private ProxyConnection setupProxies(final String result) throws Exception {
        final ProxyConnection connection = new ProxyConnection();
        connection.setResponse(new URL(SCRIPT_URL), script(result), MimeType.TEXT_PLAIN);
        connection.setDefaultResponse(DOCTYPE_HTML + "<html></html>");
        getWebClient().setWebConnection(connection);
        getWebClient().getOptions().getProxyConfig().setProxyAutoConfigUrl(SCRIPT_URL);
        return connection;
    }

    /**
     * The next entry is used, and the proxies not available are not used for the next requests.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void nextProxy() throws Exception {
        final ProxyConnection connection = setupProxies("'PROXY down1:1; HTTPS down2:2; PROXY up:3; DIRECT'");
        final WebClient webClient = getWebClient();

        webClient.getPage(PAGE_URL);
        assertEquals(List.of("down1", "down2", "up"), connection.proxies_);
        assertProxy(connection, "up", 3, null, false);

        connection.proxies_.clear();
        webClient.getPage(PAGE_URL);
        assertEquals(List.of("up"), connection.proxies_);

        // load the script again
        connection.proxies_.clear();
        webClient.getOptions().getProxyConfig().setProxyAutoConfigUrl(SCRIPT_URL);
        webClient.getPage(PAGE_URL);
        assertEquals(List.of("down1", "down2", "up"), connection.proxies_);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void nextProxyDirect() throws Exception {
        final ProxyConnection connection = setupProxies("'SOCKS5 down:1; DIRECT'");
        getWebClient().getPage(PAGE_URL);
        assertEquals(List.of("down", "null"), connection.proxies_);
        assertProxy(connection, null, 0, null, false);
    }

    /**
     * The proxies not available are the last resort, and the same request can be sent again.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void allProxiesNotAvailable() throws Exception {
        final ProxyConnection connection = setupProxies("'PROXY down1:1; PROXY down2:2'");
        final WebRequest request = new WebRequest(new URL(PAGE_URL));

        final IOException e =
                Assertions.assertThrows(ConnectException.class, () -> getWebClient().loadWebResponse(request));
        assertEquals("down2", e.getMessage());
        assertEquals("down1", e.getSuppressed()[0].getMessage());
        assertNull(request.getProxyHost());

        Assertions.assertThrows(ConnectException.class, () -> getWebClient().loadWebResponse(request));
        assertEquals(List.of("down1", "down2", "down1", "down2"), connection.proxies_);
    }

    /**
     * The request might be sent already, do not send it a second time.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void noNextProxyForOtherFailures() throws Exception {
        final ProxyConnection connection = setupProxies("'PROXY broken:1; DIRECT'");
        Assertions.assertThrows(IOException.class, () -> getWebClient().getPage(PAGE_URL));
        assertEquals(List.of("broken"), connection.proxies_);
    }

    /**
     * Real connections; the body of the request is sent to the second proxy.
     *
     * @param dir the folder for the script
     * @throws Exception if the test fails
     */
    @Test
    public void nextProxyPost(@TempDir final Path dir) throws Exception {
        final int closedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            closedPort = socket.getLocalPort();
        }

        final String response = "HTTP/1.1 200 OK\r\nContent-Length: 2\r\nContent-Type: text/plain\r\n\r\nok";
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, response, null)) {
            final Path file = Files.writeString(dir.resolve("proxy.pac"), script("'PROXY localhost:" + closedPort
                    + "; SOCKS localhost:" + closedPort + "; PROXY localhost:" + server.getPort() + "'"));
            final WebClient webClient = getWebClient();
            webClient.getOptions().getProxyConfig().setProxyAutoConfigUrl(file.toUri().toURL().toExternalForm());

            final WebRequest request = new WebRequest(new URL("http://127.0.0.1:1/post"), HttpMethod.POST);
            request.setRequestBody("content");
            assertEquals("ok", webClient.loadWebResponse(request).getContentAsString());

            assertEquals(1, server.getRequests().size());
            final String sent = server.getRequests().get(0);
            assertTrue(sent, sent.startsWith("POST http://127.0.0.1:1/post HTTP/1.1\r\n"));
            assertTrue(sent, sent.endsWith("\r\n\r\ncontent"));
        }
    }

    /**
     * There is no route to the proxies (e.g. the name has an IPv6 address also, but the machine has no IPv6 network).
     *
     * @param dir the folder for the script
     * @throws Exception if the test fails
     */
    @Test
    public void nextProxyNetworkUnreachable(@TempDir final Path dir) throws Exception {
        final String response = "HTTP/1.1 200 OK\r\nContent-Length: 2\r\nContent-Type: text/plain\r\n\r\nok";
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, response, null)) {
            // it is never possible to connect to the broadcast address
            final Path file = Files.writeString(dir.resolve("proxy.pac"), script("'PROXY 255.255.255.255:8080"
                    + "; SOCKS 255.255.255.255:1080; HTTPS 255.255.255.255:8443"
                    + "; PROXY localhost:" + server.getPort() + "'"));
            final WebClient webClient = getWebClient();
            webClient.getOptions().getProxyConfig().setProxyAutoConfigUrl(file.toUri().toURL().toExternalForm());

            final WebRequest request = new WebRequest(new URL("http://127.0.0.1:1/post"), HttpMethod.POST);
            request.setRequestBody("content");
            assertEquals("ok", webClient.loadWebResponse(request).getContentAsString());
            assertEquals(1, server.getRequests().size());
        }
    }

    /**
     * Checks the url the script gets, verified with Chrome.
     *
     * @param expected the expected argument
     * @param url the url of the request
     */
    private void assertScriptArgument(final String expected, final String url) throws Exception {
        setup("url == '" + expected + "' && host == 'www.example.com' ? 'PROXY proxy:8080' : 'PROXY wrong:1'");
        assertEquals("proxy", getWebClient().selectProxies(UrlUtils.toUrlUnsafe(url)).get(0).host());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void urlHttp() throws Exception {
        assertScriptArgument("http://www.example.com/path/?a=b",
                "http://www.example.com/path/?a=b");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void urlHttpUserInfoAndHash() throws Exception {
        assertScriptArgument("http://www.example.com:8081/path/?a=b",
                "http://user:password@www.example.com:8081/path/?a=b#hash");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void urlHttps() throws Exception {
        assertScriptArgument("https://www.example.com/",
                "https://www.example.com/path/?a=b");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void urlHttpsWithoutPath() throws Exception {
        assertScriptArgument("https://www.example.com/",
                "https://www.example.com");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void urlHttpsUserInfoAndHash() throws Exception {
        assertScriptArgument("https://www.example.com:8443/",
                "https://user:password@www.example.com:8443/path/?a=b#hash");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void urlWs() throws Exception {
        assertScriptArgument("ws://www.example.com/chat?a=b",
                "ws://www.example.com/chat?a=b");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void urlWss() throws Exception {
        assertScriptArgument("wss://www.example.com:8443/",
                "wss://www.example.com:8443/chat?a=b");
    }

    /**
     * Only the url for the script is different.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void urlOfRequest() throws Exception {
        final MockWebConnection connection = setup("'PROXY proxy:8080'");
        getWebClient().getPage("https://www.example.com/path/?a=b");
        assertEquals("https://www.example.com/path/?a=b", connection.getLastWebRequest().getUrl());
        assertEquals("proxy", connection.getLastWebRequest().getProxyHost());
    }
}
