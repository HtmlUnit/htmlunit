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
package org.htmlunit.websocket;

import static org.htmlunit.util.PrimitiveProxyServer.ESTABLISHED;
import static org.htmlunit.util.PrimitiveWebSocketServer.concat;
import static org.htmlunit.util.PrimitiveWebSocketServer.frame;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.URI;
import java.net.URL;
import java.security.KeyStore;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

import org.htmlunit.DefaultCredentialsProvider;
import org.htmlunit.MockWebConnection;
import org.htmlunit.ProxyConfig;
import org.htmlunit.ProxyServer;
import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.WebClient;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.util.PrimitiveProxyServer;
import org.htmlunit.util.PrimitiveWebSocketServer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link WebSocketConnection} using a proxy.
 *
 * @author Ronald Brill
 */
public class WebSocketConnectionProxyTest extends SimpleWebTestCase {

    private static final String AUTH = "HTTP/1.1 407 Proxy Authentication Required\r\n"
            + "Proxy-Authenticate: %s\r\n%s\r\n";
    private static final String BASIC = "Basic realm=\"proxy\"";

    /**
     * Records the events.
     */
    private static class Listener implements WebSocketConnection.Listener {
        private final BlockingQueue<String> events_ = new LinkedBlockingQueue<>();

        @Override
        public void onOpen(final String protocol, final String extensions) {
            events_.add("open [" + protocol + "] [" + extensions + "]");
        }

        @Override
        public void onText(final String message) {
            events_.add("text " + message);
        }

        @Override
        public void onBinary(final byte[] message) {
            events_.add("binary " + message.length);
        }

        @Override
        public void onClose(final int statusCode, final String reason) {
            events_.add("close " + statusCode + " " + reason);
        }

        @Override
        public void onError(final Throwable cause) {
            events_.add("error " + (cause instanceof WebSocketProtocolException ? cause.getMessage() : "connect"));
        }

        /**
         * Waits for the events.
         *
         * @param expected the expected events
         * @throws InterruptedException if interrupted
         */
        private void assertEvents(final String... expected) throws InterruptedException {
            for (final String event : expected) {
                assertEquals(event, events_.poll(10, TimeUnit.SECONDS));
            }
        }

        /**
         * Makes sure there are no more events.
         *
         * @throws InterruptedException if interrupted
         */
        private void assertNoMoreEvents() throws InterruptedException {
            Assertions.assertNull(events_.poll(200, TimeUnit.MILLISECONDS));
        }
    }

    /**
     * Creates a server socket that uses a free port.
     *
     * @return the socket
     * @throws IOException in case of error
     */
    private static ServerSocket serverSocket() throws IOException {
        return new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
    }

    /**
     * Creates a TLS server socket with a self-signed certificate.
     *
     * @return the socket
     * @throws Exception in case of error
     */
    private static ServerSocket sslServerSocket() throws Exception {
        final char[] password = "nopassword".toCharArray();
        final KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = WebSocketConnectionProxyTest.class.getClassLoader()
                                    .getResourceAsStream("insecureSSL.pfx")) {
            keyStore.load(in, password);
        }
        final KeyManagerFactory keyManagerFactory =
                KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(keyStore, password);
        final SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(keyManagerFactory.getKeyManagers(), null, null);
        return sslContext.getServerSocketFactory().createServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
    }

    /**
     * Creates a connection and starts to connect.
     *
     * @param webClient the client
     * @param listener the listener
     * @param url the url
     * @return the connection
     * @throws Exception in case of error
     */
    private static WebSocketConnection connect(final WebClient webClient, final Listener listener,
            final String url) throws Exception {
        final WebSocketConnection connection = new WebSocketConnection(webClient, listener);
        connection.connect(new URI(url), List.of("chat", "other"), "http://htmlunit.org");
        return connection;
    }

    private static PrimitiveWebSocketServer server(final boolean tls) throws Exception {
        return new PrimitiveWebSocketServer(tls ? sslServerSocket() : serverSocket(),
                "101 Switching Protocols", "", frame(0x81, "first"), false);
    }

    private static PrimitiveProxyServer proxy(final PrimitiveWebSocketServer server,
            final Function<String, String> answers) throws Exception {
        return new PrimitiveProxyServer(serverSocket(), server.getPort(), answers, null);
    }

    private void setProxy(final PrimitiveProxyServer proxy, final String scheme, final boolean socks) {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("localhost", proxy.getPort(), scheme, socks));
        getWebClient().getOptions().setUseInsecureSSL(true);
    }

    private void addCredentials(final PrimitiveProxyServer proxy, final String password) {
        ((DefaultCredentialsProvider) getWebClient().getCredentialsProvider())
                .addCredentials("user", password.toCharArray(), "localhost", proxy.getPort(), null);
    }

    /**
     * Opens the connection, sends a message, and closes the connection.
     *
     * @param server the server
     * @param url the url
     * @throws Exception in case of error
     */
    private void exchange(final PrimitiveWebSocketServer server, final String url) throws Exception {
        final Listener listener = new Listener();
        final WebSocketConnection connection = connect(getWebClient(), listener, url);
        try {
            listener.assertEvents("open [] []", "text first");
            connection.send("x".repeat(100_000));
            connection.close(3001, "bye");
            listener.assertEvents("close 3001 bye");
            assertEquals("text:size 100000 close:3001:bye", server.waitForFrames(2));
        }
        finally {
            // a thread left behind breaks the tests counting the threads
            connection.shutdown();
        }
        listener.assertNoMoreEvents();
    }

    private void fail(final String url) throws Exception {
        final Listener listener = new Listener();
        final WebSocketConnection connection = connect(getWebClient(), listener, url);
        try {
            listener.assertEvents("error connect");
        }
        finally {
            connection.shutdown();
        }
        listener.assertNoMoreEvents();
    }

    private String connectRequest(final String authority) {
        return "CONNECT " + authority + " HTTP/1.1\r\n"
                + "Host: " + authority + "\r\n"
                + "Proxy-Connection: keep-alive\r\n"
                + "User-Agent: " + getWebClient().getBrowserVersion().getUserAgent() + "\r\n\r\n";
    }

    /**
     * Also a tunnel without encryption, and the name is resolved by the proxy.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void ws() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = new PrimitiveProxyServer(serverSocket(), server.getPort(),
                                                                        r -> ESTABLISHED, null)) {
            setProxy(proxy, null, false);
            exchange(server, "ws://ws.example.invalid/chat?a=b");

            assertEquals(List.of("1 " + connectRequest("ws.example.invalid:80")), proxy.getRequests());
            final String request = server.getRequests().get(0);
            assertTrue(request, request.startsWith("GET /chat?a=b HTTP/1.1\r\nHost: ws.example.invalid\r\n"));
        }
    }

    /**
     * The TLS connection is inside of the tunnel.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void wss() throws Exception {
        try (PrimitiveWebSocketServer server = server(true);
                PrimitiveProxyServer proxy = new PrimitiveProxyServer(serverSocket(), server.getPort(),
                                                                        r -> ESTABLISHED, null)) {
            setProxy(proxy, null, false);
            exchange(server, "wss://ws.example.invalid:8443/chat?a=b");

            assertEquals(List.of("1 " + connectRequest("ws.example.invalid:8443")), proxy.getRequests());
            final String request = server.getRequests().get(0);
            assertTrue(request, request.startsWith("GET /chat?a=b HTTP/1.1\r\nHost: ws.example.invalid:8443\r\n"));
        }
    }

    /**
     * Only the connection to the proxy is encrypted.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void wsHttpsProxy() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = new PrimitiveProxyServer(sslServerSocket(), server.getPort(),
                                                                        r -> ESTABLISHED, null)) {
            setProxy(proxy, "https", false);
            exchange(server, "ws://ws.example.invalid:8080/chat?a=b");

            assertEquals(List.of("1 " + connectRequest("ws.example.invalid:8080")), proxy.getRequests());
            final String request = server.getRequests().get(0);
            assertTrue(request, request.startsWith("GET /chat?a=b HTTP/1.1\r\nHost: ws.example.invalid:8080\r\n"));
        }
    }

    /**
     * TLS inside of TLS.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void wssHttpsProxy() throws Exception {
        try (PrimitiveWebSocketServer server = server(true);
                PrimitiveProxyServer proxy = new PrimitiveProxyServer(sslServerSocket(), server.getPort(),
                                                                        r -> ESTABLISHED, null)) {
            setProxy(proxy, "https", false);
            exchange(server, "wss://ws.example.invalid/chat?a=b");

            assertEquals(List.of("1 " + connectRequest("ws.example.invalid:443")), proxy.getRequests());
            final String request = server.getRequests().get(0);
            assertTrue(request, request.startsWith("GET /chat?a=b HTTP/1.1\r\nHost: ws.example.invalid\r\n"));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void internationalizedHost() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            setProxy(proxy, null, false);
            exchange(server, "ws://xn--mller-kva.invalid/");
            assertEquals(List.of("1 " + connectRequest("xn--mller-kva.invalid:80")), proxy.getRequests());
        }
    }

    /**
     * The proxy answers with an informational response first.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void responseWithHeaders() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = new PrimitiveProxyServer(serverSocket(), server.getPort(),
                        r -> "HTTP/1.1 200 OK\r\nX-Proxy: test\r\n\r\n", null)) {
            setProxy(proxy, null, false);
            exchange(server, "ws://ws.example.invalid/");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void refused() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server,
                        r -> "HTTP/1.1 403 Forbidden\r\nContent-Length: 0\r\n\r\n")) {
            setProxy(proxy, null, false);
            fail("ws://ws.example.invalid/");
            assertEquals(1, proxy.getRequests().size());
            assertEquals(0, server.getRequests().size());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirect() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server,
                        r -> "HTTP/1.1 302 Found\r\nLocation: /\r\nContent-Length: 0\r\n\r\n")) {
            setProxy(proxy, null, false);
            fail("ws://ws.example.invalid/");
            assertEquals(1, proxy.getRequests().size());
            assertEquals(0, server.getRequests().size());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidResponse() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> "test\r\n\r\n")) {
            setProxy(proxy, null, false);
            fail("ws://ws.example.invalid/");
            assertEquals(1, proxy.getRequests().size());
            assertEquals(0, server.getRequests().size());
        }
    }

    /**
     * The proxy sends an informational response first.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void informationalResponse() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> "HTTP/1.1 102 Processing\r\n\r\n" + ESTABLISHED)) {
            setProxy(proxy, null, false);
            exchange(server, "ws://ws.example.invalid/");
        }
    }

    /**
     * There is no data from the server before the TLS handshake is started by the client.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void dataBeforeTls() throws Exception {
        try (PrimitiveWebSocketServer server = server(true);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED + "data")) {
            setProxy(proxy, null, false);
            fail("wss://ws.example.invalid/");
        }
    }

    /**
     * The proxy closes the connection without a response.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void connectionClosed() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> ": close")) {
            setProxy(proxy, null, false);
            fail("ws://ws.example.invalid/");
        }
    }

    /**
     * The connection to the proxy is closed, the listener is not called.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void shutdownWithoutResponse() throws Exception {
        try (ServerSocket serverSocket = serverSocket()) {
            getWebClient().getOptions().setProxyConfig(
                    new ProxyConfig("localhost", serverSocket.getLocalPort(), null));
            final Listener listener = new Listener();
            final WebSocketConnection connection = connect(getWebClient(), listener, "ws://ws.example.invalid/");
            try (Socket socket = serverSocket.accept()) {
                socket.setSoTimeout(10_000);
                final InputStream in = socket.getInputStream();
                final StringBuilder request = new StringBuilder();
                while (request.indexOf("\r\n\r\n") == -1) {
                    request.append((char) in.read());
                }
                assertEquals(connectRequest("ws.example.invalid:80"), request.toString());

                connection.shutdown();
                try {
                    assertEquals(-1, in.read());
                }
                catch (final SocketException e) {
                    // this is fine also
                }
            }
            listener.assertNoMoreEvents();
        }
    }

    /**
     * There is no fallback to a direct connection.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void notAvailable() throws Exception {
        final int port;
        try (ServerSocket serverSocket = serverSocket()) {
            port = serverSocket.getLocalPort();
        }
        try (PrimitiveWebSocketServer server = server(false)) {
            getWebClient().getOptions().setProxyConfig(new ProxyConfig("localhost", port, null));
            fail("ws://localhost:" + server.getPort() + "/");
            assertEquals(0, server.getRequests().size());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void unknownProxy() throws Exception {
        try (PrimitiveWebSocketServer server = server(false)) {
            getWebClient().getOptions().setProxyConfig(new ProxyConfig("proxy.invalid", 8080, null));
            fail("ws://localhost:" + server.getPort() + "/");
            assertEquals(0, server.getRequests().size());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void bypass() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            setProxy(proxy, null, false);
            getWebClient().getOptions().getProxyConfig().addHostsToProxyBypass("^localhost$");
            exchange(server, "ws://localhost:" + server.getPort() + "/");
            assertEquals(0, proxy.getRequests().size());
        }
    }

    /**
     * The proxy does not answer.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void timeout() throws Exception {
        try (ServerSocket serverSocket = serverSocket()) {
            getWebClient().getOptions().setProxyConfig(
                    new ProxyConfig("localhost", serverSocket.getLocalPort(), null));
            getWebClient().getOptions().setTimeout(500);
            fail("ws://ws.example.invalid/");
        }
    }

    /**
     * The connection to the proxy is used again.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void basic() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server,
                        r -> r.contains("\r\nProxy-Authorization: Basic dXNlcjpzZWNyZXQ=\r\n")
                                ? ESTABLISHED : AUTH.formatted(BASIC, "Content-Length: 0\r\n"))) {
            setProxy(proxy, null, false);
            addCredentials(proxy, "secret");
            exchange(server, "ws://ws.example.invalid/");

            assertEquals(2, proxy.getRequests().size());
            assertEquals("1 " + connectRequest("ws.example.invalid:80"), proxy.getRequests().get(0));
            assertTrue(proxy.getRequests().get(1), proxy.getRequests().get(1).startsWith("1 CONNECT "));
            // not for the server
            assertFalse(server.getRequests().get(0).contains("Proxy-Authorization"));
        }
    }

    /**
     * The content of the response is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void basicWithContent() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server,
                        r -> r.contains("\r\nProxy-Authorization: Basic dXNlcjpzZWNyZXQ=\r\n")
                                ? ESTABLISHED : AUTH.formatted(BASIC, "Content-Length: 5\r\n") + "error")) {
            setProxy(proxy, null, false);
            addCredentials(proxy, "secret");
            exchange(server, "ws://ws.example.invalid/");

            assertEquals(2, proxy.getRequests().size());
            assertEquals("1 " + connectRequest("ws.example.invalid:80"), proxy.getRequests().get(0));
            assertTrue(proxy.getRequests().get(1), proxy.getRequests().get(1).startsWith("1 CONNECT "));
            // not for the server
            assertFalse(server.getRequests().get(0).contains("Proxy-Authorization"));
        }
    }

    /**
     * The proxy closes the connection.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void basicConnectionClosed() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server,
                        r -> r.contains("\r\nProxy-Authorization: Basic dXNlcjpzZWNyZXQ=\r\n")
                                ? ESTABLISHED : AUTH.formatted(BASIC, "Connection: close\r\n"))) {
            setProxy(proxy, null, false);
            addCredentials(proxy, "secret");
            exchange(server, "ws://ws.example.invalid/");

            assertEquals(2, proxy.getRequests().size());
            assertEquals("1 " + connectRequest("ws.example.invalid:80"), proxy.getRequests().get(0));
            assertTrue(proxy.getRequests().get(1), proxy.getRequests().get(1).startsWith("2 CONNECT "));
            // not for the server
            assertFalse(server.getRequests().get(0).contains("Proxy-Authorization"));
        }
    }

    /**
     * The same for https, the credentials are only sent encrypted.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void basicHttpsProxy() throws Exception {
        try (PrimitiveWebSocketServer server = server(true);
                PrimitiveProxyServer proxy = new PrimitiveProxyServer(sslServerSocket(), server.getPort(),
                        r -> r.contains("\r\nProxy-Authorization: Basic dXNlcjpzZWNyZXQ=\r\n")
                                ? ESTABLISHED : AUTH.formatted(BASIC, "Content-Length: 0\r\n"), null)) {
            setProxy(proxy, "https", false);
            addCredentials(proxy, "secret");
            exchange(server, "wss://ws.example.invalid/");
            assertEquals(2, proxy.getRequests().size());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void digest() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server,
                        r -> r.contains("\r\nProxy-Authorization: Digest ") ? ESTABLISHED
                                : AUTH.formatted("Digest realm=\"proxy\", nonce=\"1\", qop=\"auth\"",
                                                    "Content-Length: 0\r\n"))) {
            setProxy(proxy, null, false);
            addCredentials(proxy, "secret");
            exchange(server, "ws://ws.example.invalid/");
            final String request = proxy.getRequests().get(1);
            assertTrue(request, request.contains("username=\"user\""));
            assertTrue(request, request.contains("uri=\"ws.example.invalid:80\""));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void missingCredentials() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> AUTH.formatted(BASIC, "Content-Length: 0\r\n"))) {
            setProxy(proxy, null, false);
            fail("ws://ws.example.invalid/");
            assertEquals(1, proxy.getRequests().size());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void wrongCredentials() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> AUTH.formatted(BASIC, "Content-Length: 0\r\n"))) {
            setProxy(proxy, null, false);
            addCredentials(proxy, "wrong");
            fail("ws://ws.example.invalid/");
            assertEquals(2, proxy.getRequests().size());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void socks() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> "")) {
            setProxy(proxy, null, true);
            exchange(server, "ws://localhost:12345/");
            assertEquals(List.of("1 SOCKS true 12345"), proxy.getRequests());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void socksTls() throws Exception {
        try (PrimitiveWebSocketServer server = server(true);
                PrimitiveProxyServer proxy = proxy(server, r -> "")) {
            setProxy(proxy, null, true);
            exchange(server, "wss://localhost:12345/");
            assertEquals(List.of("1 SOCKS true 12345"), proxy.getRequests());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void socksCredentials() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = new PrimitiveProxyServer(serverSocket(), server.getPort(),
                        r -> "", "user:secret")) {
            setProxy(proxy, null, true);
            ((DefaultCredentialsProvider) getWebClient().getCredentialsProvider())
                    .addSocksCredentials("user", "secret".toCharArray(), "localhost", proxy.getPort());
            exchange(server, "ws://localhost:12345/");
            assertEquals(List.of("1 user:secret", "1 SOCKS true 12345"), proxy.getRequests());
        }
    }

    private void setScript(final String result) throws Exception {
        final MockWebConnection connection = new MockWebConnection();
        connection.setDefaultResponse("function FindProxyForURL(url, host) { return " + result + "; }");
        getWebClient().setWebConnection(connection);
        getWebClient().getOptions().getProxyConfig().setProxyAutoConfigUrl("http://wpad.example.com/proxy.pac");
        getWebClient().getOptions().setUseInsecureSSL(true);
    }

    /**
     * The script gets the url of the WebSocket.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfig() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            setScript("url == 'ws://ws.example.invalid/chat?a=b' && host == 'ws.example.invalid' "
                    + "? 'PROXY localhost:" + proxy.getPort() + "' : 'PROXY proxy.invalid:1'");
            exchange(server, "ws://ws.example.invalid/chat?a=b");
        }
    }

    /**
     * The path is not visible for the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfigWss() throws Exception {
        try (PrimitiveWebSocketServer server = server(true);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            setScript("url == 'wss://ws.example.invalid:8443/' "
                    + "? 'PROXY localhost:" + proxy.getPort() + "' : 'PROXY proxy.invalid:1'");
            exchange(server, "wss://ws.example.invalid:8443/chat?a=b");
        }
    }

    /**
     * The next entry is used, also if this one is a different type.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfigNextProxy() throws Exception {
        final int port;
        try (ServerSocket serverSocket = serverSocket()) {
            port = serverSocket.getLocalPort();
        }
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            setScript("'PROXY proxy.invalid:1; PROXY localhost:" + port + "; SOCKS localhost:" + port
                    + "; HTTPS localhost:" + port + "; PROXY localhost:" + proxy.getPort() + "; DIRECT'");
            exchange(server, "ws://localhost:12345/");
            assertEquals(List.of("1 " + connectRequest("localhost:12345")), proxy.getRequests());
        }
    }

    /**
     * There is no route to the proxies, it is never possible to connect to the broadcast address.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfigNetworkUnreachable() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            setScript("'SOCKS 255.255.255.255:1080; PROXY 255.255.255.255:8080; PROXY localhost:"
                    + proxy.getPort() + "'");
            exchange(server, "ws://localhost:12345/");
            assertEquals(List.of("1 " + connectRequest("localhost:12345")), proxy.getRequests());
        }
    }

    /**
     * The last entry is a direct connection.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfigDirect() throws Exception {
        try (PrimitiveWebSocketServer server = server(false)) {
            setScript("'SOCKS proxy.invalid:1; DIRECT'");
            exchange(server, "ws://localhost:" + server.getPort() + "/");
        }
    }

    /**
     * The other proxies are only used if there is no connection to the first one.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfigRefused() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer refusing = proxy(server,
                        r -> "HTTP/1.1 403 Forbidden\r\nContent-Length: 0\r\n\r\n");
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            setScript("'PROXY localhost:" + refusing.getPort() + "; PROXY localhost:" + proxy.getPort() + "'");
            fail("ws://ws.example.invalid/");
            assertEquals(1, refusing.getRequests().size());
            assertEquals(0, proxy.getRequests().size());
        }
    }

    /**
     * A proxy not available is the last one for the next connection.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfigUnavailable() throws Exception {
        final int port;
        try (ServerSocket serverSocket = serverSocket()) {
            port = serverSocket.getLocalPort();
        }
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            final ProxyServer first = new ProxyServer("localhost", port, null, false);
            final ProxyServer second = new ProxyServer("localhost", proxy.getPort(), null, false);
            setScript("'PROXY localhost:" + port + "; PROXY localhost:" + proxy.getPort() + "'");

            final URL url = new URL("http://www.example.invalid/");
            assertEquals(List.of(first, second), getWebClient().selectProxies(url));
            exchange(server, "ws://ws.example.invalid/");
            assertEquals(List.of(second, first), getWebClient().selectProxies(url));
        }
    }

    /**
     * There is no direct connection without the script.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfigScriptNotAvailable() throws Exception {
        try (PrimitiveWebSocketServer server = server(false)) {
            final MockWebConnection connection = new MockWebConnection();
            connection.setDefaultResponse("", 404, "Not Found", "text/plain");
            getWebClient().setWebConnection(connection);
            getWebClient().getOptions().getProxyConfig().setProxyAutoConfigUrl("http://wpad.example.com/proxy.pac");
            fail("ws://localhost:" + server.getPort() + "/");
            assertEquals(0, server.getRequests().size());
        }
    }

    /**
     * Every type of proxy requires a new reactor, there are no threads left.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void autoConfigThreads() throws Exception {
        final int port;
        try (ServerSocket serverSocket = serverSocket()) {
            port = serverSocket.getLocalPort();
        }
        setScript("'SOCKS localhost:" + port + "; PROXY localhost:" + port + "; SOCKS 127.0.0.1:" + port + "'");
        fail("ws://ws.example.invalid/");

        final long end = System.currentTimeMillis() + 10_000;
        while (countThreads() > 0 && System.currentTimeMillis() < end) {
            Thread.sleep(20);
        }
        assertEquals(0, countThreads());
    }

    private static int countThreads() {
        return (int) Thread.getAllStackTraces().keySet().stream()
                .filter(thread -> thread.getName().startsWith("htmlunit-websocket")).count();
    }

    private void script(final PrimitiveProxyServer proxy, final String expected) throws Exception {
        setProxy(proxy, null, false);
        getWebClient().getOptions().getProxyConfig().addHostsToProxyBypass("www.example.com");
        getMockWebConnection().setResponse(new URL("http://www.example.com/"), DOCTYPE_HTML
                + "<html><head><script>\n"
                + "  var ws = new WebSocket('ws://ws.example.invalid/');\n"
                + "  ws.onopen = function() { document.title += 'open;'; };\n"
                + "  ws.onmessage = function(e) { document.title += e.data + ';'; ws.close(); };\n"
                + "  ws.onerror = function() { document.title += 'error;'; };\n"
                + "  ws.onclose = function(e) { document.title += 'close ' + e.code + ';'; };\n"
                + "</script></head><body></body></html>");
        getWebClient().setWebConnection(getMockWebConnection());

        final HtmlPage page = getWebClient().getPage("http://www.example.com/");
        final long end = System.currentTimeMillis() + 10_000;
        while (!page.getTitleText().contains("close") && System.currentTimeMillis() < end) {
            Thread.sleep(20);
        }
        assertEquals(expected, page.getTitleText());
        assertEquals(1, proxy.getRequests().size());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void script() throws Exception {
        // the server closes the connection without a status code
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(serverSocket(),
                    "101 Switching Protocols", "", concat(frame(0x81, "first"), frame(0x88, "")), false);
                PrimitiveProxyServer proxy = proxy(server, r -> ESTABLISHED)) {
            script(proxy, "open;first;close 1005;");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void scriptRefused() throws Exception {
        try (PrimitiveWebSocketServer server = server(false);
                PrimitiveProxyServer proxy = proxy(server,
                        r -> "HTTP/1.1 403 Forbidden\r\nContent-Length: 0\r\n\r\n")) {
            script(proxy, "error;close 1006;");
        }
    }
}
