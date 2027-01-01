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

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;

import org.htmlunit.util.PrimitiveProxyServer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Tests for {@link HttpWebConnection} using a https proxy; for https pages there is TLS inside of TLS.
 *
 * @author Ronald Brill
 */
public class HttpWebConnectionHttpsProxyTest extends WebServerTestCase {

    private static final String HTTPS_URL = "https://www.example.invalid/";
    private static final String CONNECT = "CONNECT www.example.invalid:443 HTTP/1.1\r\n";

    private static final Function<String, String> BASIC =
            request -> request.contains("\r\nProxy-Authorization: Basic dXNlcjpzZWNyZXQ=\r\n")
                    ? PrimitiveProxyServer.ESTABLISHED
                    : "HTTP/1.1 407 Proxy Authentication Required\r\nProxy-Authenticate: Basic realm=\"proxy\"\r\n"
                            + "Content-Length: 0\r\n\r\n";

    /**
     * Starts the server, this one supports HTTP/2 also.
     *
     * @throws Exception if the server does not start
     */
    @BeforeEach
    public void startServer() throws Exception {
        startWebServer("./", Map.of("/info", InfoServlet.class, "/big", BigServlet.class,
                                        "/upload", UploadServlet.class, "/slow", SlowServlet.class));
    }

    @Override
    public SSLVariant getSSLVariant() {
        return SSLVariant.INSECURE_HTTP2;
    }

    private static PrimitiveProxyServer startProxy(final String keyStoreName, final String keyStoreType,
            final int targetPort, final Function<String, String> answers) throws Exception {
        final char[] password = "nopassword".toCharArray();
        final KeyStore keyStore = KeyStore.getInstance(keyStoreType);
        try (InputStream in = HttpWebConnectionHttpsProxyTest.class.getClassLoader()
                                    .getResourceAsStream(keyStoreName)) {
            keyStore.load(in, password);
        }
        final KeyManagerFactory keyManagerFactory =
                KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(keyStore, password);
        final SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(keyManagerFactory.getKeyManagers(), null, null);
        final ServerSocket serverSocket = sslContext.getServerSocketFactory()
                                            .createServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
        return new PrimitiveProxyServer(serverSocket, targetPort, answers, null);
    }

    private PrimitiveProxyServer startProxy(final int targetPort, final Function<String, String> answers)
                throws Exception {
        final PrimitiveProxyServer proxy = startProxy("insecureSSL.pfx", "PKCS12", targetPort, answers);
        useProxy(proxy);
        getWebClient().getOptions().setUseInsecureSSL(true);
        return proxy;
    }

    private PrimitiveProxyServer startProxy() throws Exception {
        return startProxy(PORT2, request -> PrimitiveProxyServer.ESTABLISHED);
    }

    private void useProxy(final PrimitiveProxyServer proxy) {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("localhost", proxy.getPort(), "https"));
    }

    private void addCredentials(final PrimitiveProxyServer proxy, final String password) {
        ((DefaultCredentialsProvider) getWebClient().getCredentialsProvider())
                .addCredentials("user", password.toCharArray(), "localhost", proxy.getPort(), null);
    }

    private String load(final String url) throws IOException {
        return getWebClient().loadWebResponse(new WebRequest(new URL(url))).getContentAsString();
    }

    private static void assertRequests(final int expected, final PrimitiveProxyServer proxy) {
        assertEquals(proxy.getRequests().toString(), expected, proxy.getRequests().size());
    }

    /**
     * HTTP/2 is not supported inside of the tunnel.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void https() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy()) {
            final String info = load(HTTPS_URL + "info");
            assertTrue(info, info.startsWith("HTTP/1.1 https www.example.invalid "));

            assertRequests(1, proxy);
            final String request = proxy.getRequests().get(0);
            assertTrue(request, request.startsWith("1 " + CONNECT));
        }
    }

    /**
     * There is no tunnel for http.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void http() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy(PORT2,
                request -> "HTTP/1.1 200 OK\r\nContent-Length: 5\r\nConnection: close\r\n\r\nproxy")) {
            assertEquals("proxy", load("http://www.example.invalid/info"));

            assertRequests(1, proxy);
            final String request = proxy.getRequests().get(0);
            assertTrue(request, request.startsWith("1 GET http://www.example.invalid/info HTTP/1.1\r\n"));
        }
    }

    /**
     * The same port means the same connection.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void connectionReuse() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy()) {
            final String info = load(HTTPS_URL + "info");
            assertEquals(info, load(HTTPS_URL + "info"));
            assertEquals(info, load(HTTPS_URL + "info?a=b"));
            assertRequests(1, proxy);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void download() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy()) {
            final String content = load(HTTPS_URL + "big");
            assertEquals(BigServlet.SIZE, content.length());
            assertEquals(createContent(BigServlet.SIZE), content);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void upload() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy()) {
            final WebRequest request = new WebRequest(new URL(HTTPS_URL + "upload"), HttpMethod.POST);
            request.setRequestBody(createContent(3_000_000));
            final WebResponse response = getWebClient().loadWebResponse(request);
            assertEquals("3000000 " + createContent(3_000_000).hashCode(), response.getContentAsString());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parallel() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy()) {
            final ExecutorService executor = Executors.newFixedThreadPool(5);
            try {
                final List<Callable<Integer>> tasks = new ArrayList<>();
                for (int i = 0; i < 20; i++) {
                    tasks.add(() -> load(HTTPS_URL + "big").length());
                }
                for (final Future<Integer> result : executor.invokeAll(tasks)) {
                    assertEquals(BigServlet.SIZE, result.get().intValue());
                }
            }
            finally {
                executor.shutdownNow();
            }
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void credentials() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy(PORT2, BASIC)) {
            addCredentials(proxy, "secret");
            final String info = load(HTTPS_URL + "info");
            assertTrue(info, info.startsWith("HTTP/1.1 https www.example.invalid "));
            assertRequests(2, proxy);
            assertTrue(proxy.getRequests().get(1), proxy.getRequests().get(1).startsWith("1 " + CONNECT));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void missingCredentials() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy(PORT2, BASIC)) {
            assertEquals(407, getWebClient().loadWebResponse(new WebRequest(new URL(HTTPS_URL))).getStatusCode());
            assertRequests(1, proxy);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void refused() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy(PORT2,
                request -> "HTTP/1.1 403 Forbidden\r\nContent-Length: 0\r\n\r\n")) {
            assertEquals(403, getWebClient().loadWebResponse(new WebRequest(new URL(HTTPS_URL))).getStatusCode());
            assertRequests(1, proxy);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void timeout() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy()) {
            getWebClient().getOptions().setTimeout(1000);
            Assertions.assertThrows(SocketTimeoutException.class, () -> load(HTTPS_URL + "slow"));
        }
    }

    /**
     * The server does not answer to the TLS handshake.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void timeoutHandshake() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
                PrimitiveProxyServer proxy = startProxy(serverSocket.getLocalPort(),
                        request -> PrimitiveProxyServer.ESTABLISHED)) {
            getWebClient().getOptions().setTimeout(1000);
            Assertions.assertThrows(SocketTimeoutException.class, () -> load(HTTPS_URL));
        }
    }

    /**
     * The server does not support TLS.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void noTls() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy(PORT, request -> PrimitiveProxyServer.ESTABLISHED)) {
            Assertions.assertThrows(IOException.class, () -> load(HTTPS_URL));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void proxyWithoutTls() throws Exception {
        try (PrimitiveProxyServer proxy = new PrimitiveProxyServer(PORT2)) {
            useProxy(proxy);
            getWebClient().getOptions().setUseInsecureSSL(true);
            getWebClient().getOptions().setTimeout(1000);
            Assertions.assertThrows(IOException.class, () -> load(HTTPS_URL));
        }
    }

    /**
     * The certificate of the proxy is not trusted.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void proxyCertificate() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy()) {
            getWebClient().getOptions().setUseInsecureSSL(false);
            Assertions.assertThrows(SSLHandshakeException.class, () -> load(HTTPS_URL + "info"));
            assertRequests(0, proxy);
        }
    }

    /**
     * Only the certificate of the proxy is trusted.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void serverCertificate() throws Exception {
        try (PrimitiveProxyServer proxy = startProxy("self-signed-cert.keystore", "jks", PORT2,
                request -> PrimitiveProxyServer.ESTABLISHED)) {
            useProxy(proxy);
            getWebClient().getOptions().setSSLTrustStore(
                    getClass().getClassLoader().getResource("self-signed-cert.keystore"), "nopassword", "jks");
            Assertions.assertThrows(SSLHandshakeException.class, () -> load(HTTPS_URL + "info"));
            assertRequests(1, proxy);
        }
    }

    /**
     * The name of the server is checked, not the one of the proxy.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void serverName() throws Exception {
        // the certificate is fine, but not for this server
        try (PrimitiveProxyServer server = startProxy("self-signed-cert.keystore", "jks", PORT,
                    request -> "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\n\r\n");
                PrimitiveProxyServer proxy = startProxy("self-signed-cert.keystore", "jks", server.getPort(),
                    request -> PrimitiveProxyServer.ESTABLISHED)) {
            useProxy(proxy);
            getWebClient().getOptions().setSSLTrustStore(
                    getClass().getClassLoader().getResource("self-signed-cert.keystore"), "nopassword", "jks");
            final WebRequest request = new WebRequest(new URL("https://localhost/"));
            assertEquals(404, getWebClient().loadWebResponse(request).getStatusCode());
            assertRequests(1, server);

            Assertions.assertThrows(SSLException.class, () -> load(HTTPS_URL));
            assertRequests(1, server);
        }
    }

    private static String createContent(final int size) {
        final StringBuilder content = new StringBuilder(size + 10);
        int i = 0;
        while (content.length() < size) {
            content.append(i).append(' ');
            i++;
        }
        content.setLength(size);
        return content.toString();
    }

    /**
     * Returns the protocol, the scheme, the host, and the port of the client.
     */
    public static class InfoServlet extends HttpServlet {
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                    throws IOException {
            response.setContentType("text/plain");
            response.getWriter().write(request.getProtocol() + " " + request.getScheme() + " "
                                        + request.getServerName() + " " + request.getRemotePort());
        }
    }

    /**
     * Returns a lot of data.
     */
    public static class BigServlet extends HttpServlet {
        static final int SIZE = 5_000_000;

        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                    throws IOException {
            response.setContentType("text/plain");
            response.getOutputStream().write(createContent(SIZE).getBytes(StandardCharsets.US_ASCII));
        }
    }

    /**
     * Returns the size and the hash code of the received data.
     */
    public static class UploadServlet extends HttpServlet {
        @Override
        protected void doPost(final HttpServletRequest request, final HttpServletResponse response)
                    throws IOException {
            final String content = new String(request.getInputStream().readAllBytes(), StandardCharsets.US_ASCII);
            response.setContentType("text/plain");
            response.getWriter().write(content.length() + " " + content.hashCode());
        }
    }

    /**
     * The response needs some time.
     */
    public static class SlowServlet extends HttpServlet {
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                    throws IOException {
            try {
                Thread.sleep(3000);
            }
            catch (final InterruptedException e) {
                // server stopped
            }
            response.getWriter().write("slow");
        }
    }
}
