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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.conn.DnsResolver;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.htmlunit.httpclient.HtmlUnitSSLConnectionSocketFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the timeout handling of {@link HttpWebConnection}, using a server that stops responding
 * at different points (the timeout has to work in the same way for http and https).
 *
 * @author Ronald Brill
 */
public class HttpWebConnectionTimeoutTest {

    private static final int TIMEOUT = 1_000;
    /** Has to be less than two times the timeout. */
    private static final int MAX_DURATION = 1_800;
    private static final int LONG_TIMEOUT = 60_000;
    /** The server closes the connection after this time. */
    private static final int STALL = 5_000;

    private final List<ServerSocket> serverSockets_ = new ArrayList<>();
    private final AtomicInteger connectionCount_ = new AtomicInteger();

    /**
     * Stops the servers.
     * @throws IOException in case of error
     */
    @AfterEach
    public void stopServers() throws IOException {
        for (final ServerSocket serverSocket : serverSockets_) {
            serverSocket.close();
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void httpNoResponse() throws Exception {
        reusedConnection(startServer(false), "stallHeader");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void httpIncompleteBody() throws Exception {
        reusedConnection(startServer(false), "stallBody");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void httpsNoResponse() throws Exception {
        reusedConnection(startServer(true), "stallHeader");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void httpsIncompleteBody() throws Exception {
        reusedConnection(startServer(true), "stallBody");
    }

    private void reusedConnection(final String url, final String stall) throws Exception {
        // timeout of the request
        try (WebClient webClient = createWebClient(LONG_TIMEOUT)) {
            assertEquals("abcd", load(webClient, url, -1));
            final int connections = connectionCount_.get();
            assertTimeout(webClient, url + stall, TIMEOUT);
            assertEquals(connections, connectionCount_.get());

            // still usable
            assertEquals("abcd", load(webClient, url, -1));
        }

        // changed timeout of the client
        try (WebClient webClient = createWebClient(LONG_TIMEOUT)) {
            assertEquals("abcd", load(webClient, url, -1));
            final int connections = connectionCount_.get();
            webClient.getOptions().setTimeout(TIMEOUT);
            assertTimeout(webClient, url + stall, -1);
            assertEquals(connections, connectionCount_.get());
        }
    }

    /**
     * The TLS handshake is not answered.
     * @throws Exception if the test fails
     */
    @Test
    public void httpsHandshake() throws Exception {
        final String url = "https://localhost:" + startSilentServer() + "/";

        try (WebClient webClient = createWebClient(TIMEOUT)) {
            assertTimeout(webClient, url, -1);
        }
        try (WebClient webClient = createWebClient(LONG_TIMEOUT)) {
            assertTimeout(webClient, url, TIMEOUT);
        }
    }

    /**
     * The TLS handshake is not answered and the host has more than one address (e.g. localhost is often
     * 127.0.0.1 and ::1). The server is reachable, therefore the next address must not be used.
     * @throws Exception if the test fails
     */
    @Test
    public void httpsHandshakeManyAddresses() throws Exception {
        final int port = startSilentServer();

        final WebClientOptions options = new WebClientOptions();
        options.setUseInsecureSSL(true);

        final Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
                .register("https", HtmlUnitSSLConnectionSocketFactory.buildSSLSocketFactory(options))
                .build();
        final InetAddress address = InetAddress.getByName("127.0.0.1");
        final DnsResolver dnsResolver = host -> new InetAddress[] {address, address};

        final RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(TIMEOUT)
                .setSocketTimeout(TIMEOUT)
                .build();
        try (CloseableHttpClient client = HttpClientBuilder.create()
                .setConnectionManager(new PoolingHttpClientConnectionManager(registry, dnsResolver))
                .setDefaultRequestConfig(requestConfig)
                .build()) {
            final long start = System.nanoTime();
            assertThrows(ConnectTimeoutException.class,
                    () -> client.execute(new HttpGet("https://htmlunit.test:" + port + "/")));
            final long duration = (System.nanoTime() - start) / 1_000_000;
            assertTrue(duration >= TIMEOUT - 100 && duration < MAX_DURATION, "timeout after " + duration + "ms");
        }
    }

    /**
     * The TLS handshake is not answered; the client was already used with a different timeout.
     * @throws Exception if the test fails
     */
    @Test
    public void httpsHandshakeUsedClient() throws Exception {
        final String workingUrl = startServer(true);
        final String url = "https://localhost:" + startSilentServer() + "/";

        try (WebClient webClient = createWebClient(LONG_TIMEOUT)) {
            assertEquals("abcd", load(webClient, workingUrl, -1));
            assertTimeout(webClient, url, TIMEOUT);

            webClient.getOptions().setTimeout(TIMEOUT);
            assertTimeout(webClient, url, -1);
        }
    }

    /**
     * A longer timeout has to be respected also.
     * @throws Exception if the test fails
     */
    @Test
    public void httpsHandshakeUsedClientLongerTimeout() throws Exception {
        final String workingUrl = startServer(true);
        final String url = "https://localhost:" + startSilentServer() + "/";

        try (WebClient webClient = createWebClient(TIMEOUT)) {
            assertEquals("abcd", load(webClient, workingUrl, -1));

            final long start = System.nanoTime();
            assertThrows(InterruptedIOException.class, () -> load(webClient, url, 2 * TIMEOUT));
            final long duration = (System.nanoTime() - start) / 1_000_000;
            assertTrue(duration >= 2 * TIMEOUT - 100, "timeout after " + duration + "ms");
        }
    }

    /**
     * The http proxy does not answer the CONNECT request; the client was already used with a different timeout.
     * @throws Exception if the test fails
     */
    @Test
    public void httpsProxyConnectUsedClient() throws Exception {
        final String workingUrl = startServer(true);
        final int proxyPort = startSilentServer();

        try (WebClient webClient = createWebClient(LONG_TIMEOUT)) {
            assertEquals("abcd", load(webClient, workingUrl, -1));

            final WebRequest request = new WebRequest(new URL("https://localhost:1/"));
            request.setProxyHost("localhost");
            request.setProxyPort(proxyPort);
            request.setTimeout(TIMEOUT);
            assertTimeout(webClient, request);
        }
    }

    /**
     * The http proxy confirms the CONNECT request, but the TLS handshake is not answered; the client was
     * already used with a different timeout.
     * @throws Exception if the test fails
     */
    @Test
    public void httpsProxyHandshakeUsedClient() throws Exception {
        final String workingUrl = startServer(true);
        final int proxyPort = start(new ServerSocket(0), HttpWebConnectionTimeoutTest::confirmConnect);

        try (WebClient webClient = createWebClient(LONG_TIMEOUT)) {
            assertEquals("abcd", load(webClient, workingUrl, -1));

            final WebRequest request = new WebRequest(new URL("https://localhost:1/"));
            request.setProxyHost("localhost");
            request.setProxyPort(proxyPort);
            request.setTimeout(TIMEOUT);
            assertTimeout(webClient, request);
        }
    }

    /**
     * The SOCKS proxy does not answer.
     * @throws Exception if the test fails
     */
    @Test
    public void httpSocksProxy() throws Exception {
        socksProxy("http://localhost:1/");
    }

    /**
     * The SOCKS proxy does not answer.
     * @throws Exception if the test fails
     */
    @Test
    public void httpsSocksProxy() throws Exception {
        socksProxy("https://localhost:1/");
    }

    private void socksProxy(final String url) throws Exception {
        final CountDownLatch closed = new CountDownLatch(2);
        final int proxyPort = start(new ServerSocket(0), socket -> {
            while (socket.getInputStream().read() != -1) {
                // ignore the request
            }
            closed.countDown();
        });

        try (WebClient webClient = createWebClient(LONG_TIMEOUT)) {
            final WebRequest request = new WebRequest(new URL(url));
            request.setProxyHost("localhost");
            request.setProxyPort(proxyPort);
            request.setSocksProxy(true);
            request.setTimeout(TIMEOUT);
            assertTimeout(webClient, request);

            // the same (already used) client, now with a different timeout
            webClient.getOptions().setTimeout(TIMEOUT / 2);
            request.setTimeout(-1);
            final long start = System.nanoTime();
            assertThrows(InterruptedIOException.class, () -> webClient.getWebConnection().getResponse(request));
            final long duration = (System.nanoTime() - start) / 1_000_000;
            assertTrue(duration < TIMEOUT, "timeout after " + duration + "ms");

            // no open connections left
            assertTrue(closed.await(STALL, TimeUnit.MILLISECONDS));
        }
    }

    private static WebClient createWebClient(final int timeout) {
        final WebClient webClient = new WebClient();
        webClient.getOptions().setUseInsecureSSL(true);
        webClient.getOptions().setTimeout(timeout);
        return webClient;
    }

    private static String load(final WebClient webClient, final String url, final int timeout) throws IOException {
        final WebRequest request = new WebRequest(new URL(url));
        request.setTimeout(timeout);
        return webClient.getWebConnection().getResponse(request).getContentAsString();
    }

    private static void assertTimeout(final WebClient webClient, final String url, final int timeout)
            throws IOException {
        final WebRequest request = new WebRequest(new URL(url));
        request.setTimeout(timeout);
        assertTimeout(webClient, request);
    }

    private static void assertTimeout(final WebClient webClient, final WebRequest request) {
        final long start = System.nanoTime();
        // SocketTimeoutException or ConnectTimeoutException
        assertThrows(InterruptedIOException.class, () -> webClient.getWebConnection().getResponse(request));
        final long duration = (System.nanoTime() - start) / 1_000_000;
        assertTrue(duration >= TIMEOUT - 100 && duration < MAX_DURATION, "timeout after " + duration + "ms");
    }

    /**
     * Starts a server that accepts connections but never sends something.
     * @return the port
     */
    private int startSilentServer() throws IOException {
        return start(new ServerSocket(0), socket -> Thread.sleep(STALL));
    }

    private String startServer(final boolean https) throws Exception {
        final ServerSocket serverSocket;
        if (https) {
            final char[] password = "nopassword".toCharArray();
            final KeyStore keyStore = KeyStore.getInstance("jks");
            try (InputStream is = getClass().getClassLoader().getResourceAsStream("self-signed-cert.keystore")) {
                keyStore.load(is, password);
            }
            final KeyManagerFactory factory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            factory.init(keyStore, password);
            final SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(factory.getKeyManagers(), null, null);
            serverSocket = sslContext.getServerSocketFactory().createServerSocket(0);
        }
        else {
            serverSocket = new ServerSocket(0);
        }

        final int port = start(serverSocket, HttpWebConnectionTimeoutTest::handleRequests);
        return (https ? "https" : "http") + "://localhost:" + port + "/";
    }

    private int start(final ServerSocket serverSocket, final SocketHandler handler) {
        serverSockets_.add(serverSocket);
        startDaemon(() -> {
            while (!serverSocket.isClosed()) {
                final Socket socket = serverSocket.accept();
                connectionCount_.incrementAndGet();
                startDaemon(() -> {
                    try (socket) {
                        handler.handle(socket);
                    }
                });
            }
        });
        return serverSocket.getLocalPort();
    }

    private static void startDaemon(final ServerTask task) {
        final Thread thread = new Thread(() -> {
            try {
                task.run();
            }
            catch (final Exception ignored) {
                // server stopped or connection closed by the client
            }
        }, "HttpWebConnectionTimeoutTest server");
        thread.setDaemon(true);
        thread.start();
    }

    private static void handleRequests(final Socket socket) throws Exception {
        final BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
        final OutputStream out = socket.getOutputStream();

        String requestLine = reader.readLine();
        while (requestLine != null) {
            String header = reader.readLine();
            while (header != null && !header.isEmpty()) {
                header = reader.readLine();
            }

            if (requestLine.contains("stallHeader")) {
                Thread.sleep(STALL);
                return;
            }
            out.write("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: 4\r\n\r\nab"
                        .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            if (requestLine.contains("stallBody")) {
                Thread.sleep(STALL);
                return;
            }
            out.write("cd".getBytes(StandardCharsets.US_ASCII));
            out.flush();

            requestLine = reader.readLine();
        }
    }

    private static void confirmConnect(final Socket socket) throws Exception {
        final BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
        String header = reader.readLine();
        while (header != null && !header.isEmpty()) {
            header = reader.readLine();
        }

        final OutputStream out = socket.getOutputStream();
        out.write("HTTP/1.1 200 Connection established\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
        out.flush();
        Thread.sleep(STALL);
    }

    private interface SocketHandler {
        void handle(Socket socket) throws Exception;
    }

    private interface ServerTask {
        void run() throws Exception;
    }
}
