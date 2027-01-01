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

import static org.htmlunit.util.PrimitiveWebSocketServer.bytes;
import static org.htmlunit.util.PrimitiveWebSocketServer.concat;
import static org.htmlunit.util.PrimitiveWebSocketServer.frame;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.security.KeyStore;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.WebClient;
import org.htmlunit.util.PrimitiveWebSocketServer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link WebSocketConnection}.
 *
 * @author Ronald Brill
 */
public class WebSocketConnectionTest extends SimpleWebTestCase {

    private static final byte[] CLOSE = frame(0x88, bytes(0x03, 0xe8));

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
        try (InputStream in = WebSocketConnectionTest.class.getClassLoader()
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

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void plain() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(
                                                    "Sec-WebSocket-Protocol: chat\r\n", frame(0x81, "first"))) {
            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "ws://localhost:" + server.getPort());
            listener.assertEvents("open [chat] []", "text first");

            final String request = server.getRequests().get(0);
            assertTrue(request, request.startsWith("GET / HTTP/1.1\r\n"));
            assertTrue(request, request.contains("\r\nOrigin: http://htmlunit.org\r\n"));
            assertTrue(request, request.contains("\r\nSec-WebSocket-Protocol: chat, other\r\n"));

            connection.send("text");
            connection.send(new byte[] {'b'});
            connection.close(3001, "bye");
            // ignored
            connection.close(1000, "");
            listener.assertEvents("close 3001 bye");
            assertEquals("text:text binary:b close:3001:bye", server.waitForFrames(3));

            Assertions.assertFalse(connection.send("text"));
            Assertions.assertFalse(connection.send(new byte[1]));
            connection.shutdown();
            listener.assertNoMoreEvents();
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void tls() throws Exception {
        final byte[] message = frame(0x82, new byte[100_000]);
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(sslServerSocket(),
                "101 Switching Protocols", "", concat(frame(0x81, "first"), message), false)) {
            final WebClient webClient = getWebClient();
            webClient.getOptions().setUseInsecureSSL(true);

            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(webClient, listener, "wss://localhost:" + server.getPort() + "/path");
            listener.assertEvents("open [] []", "text first", "binary 100000");

            connection.send("x".repeat(1_000_000));
            connection.close(1005, "");
            listener.assertEvents("close 1005 ");
            assertEquals("text:size 1000000 close:", server.waitForFrames(2));
            connection.shutdown();
            listener.assertNoMoreEvents();
        }
    }

    /**
     * The timeout of the client is only for the connection attempt.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void idle() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(serverSocket(),
                "101 Switching Protocols", "", frame(0x81, "first"), false)) {
            final WebClient webClient = getWebClient();
            webClient.getOptions().setUseInsecureSSL(true);
            webClient.getOptions().setTimeout(500);

            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(webClient, listener, "ws://localhost:" + server.getPort() + "/path");
            listener.assertEvents("open [] []", "text first");

            Thread.sleep(2000);
            assertTrue(connection.send("still open"));
            assertEquals("text:still open", server.waitForFrames(1));
            connection.shutdown();
            listener.assertNoMoreEvents();
        }
    }

    /**
     * The timeout of the client is only for the connection attempt.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void tlsIdle() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(sslServerSocket(),
                "101 Switching Protocols", "", frame(0x81, "first"), false)) {
            final WebClient webClient = getWebClient();
            webClient.getOptions().setUseInsecureSSL(true);
            webClient.getOptions().setTimeout(500);

            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(webClient, listener, "wss://localhost:" + server.getPort() + "/path");
            listener.assertEvents("open [] []", "text first");

            Thread.sleep(2000);
            assertTrue(connection.send("still open"));
            assertEquals("text:still open", server.waitForFrames(1));
            connection.shutdown();
            listener.assertNoMoreEvents();
        }
    }

    /**
     * The certificate of the server is not trusted.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void tlsNotTrusted() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(sslServerSocket(),
                "101 Switching Protocols", "", CLOSE, false)) {
            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "wss://localhost:" + server.getPort() + "/");
            listener.assertEvents("error connect");
            connection.shutdown();
            listener.assertNoMoreEvents();
            assertEquals(0, server.getRequests().size());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void noServer() throws Exception {
        final int port;
        try (ServerSocket serverSocket = serverSocket()) {
            port = serverSocket.getLocalPort();
        }

        final Listener listener = new Listener();
        final WebSocketConnection connection = connect(getWebClient(), listener, "ws://localhost:" + port + "/");
        listener.assertEvents("error connect");
        connection.shutdown();
        listener.assertNoMoreEvents();
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void unknownHost() throws Exception {
        final Listener listener = new Listener();
        final WebSocketConnection connection = connect(getWebClient(), listener, "ws://htmlunit.invalid/");
        listener.assertEvents("error connect");
        connection.shutdown();
        listener.assertNoMoreEvents();
    }

    /**
     * The punycode name has to be used for the lookup, not the decoded one.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void unknownInternationalizedHost() throws Exception {
        final BlockingQueue<Throwable> causes = new LinkedBlockingQueue<>();
        final Listener listener = new Listener() {
            @Override
            public void onError(final Throwable cause) {
                causes.add(cause);
            }
        };
        final WebSocketConnection connection = connect(getWebClient(), listener, "ws://xn--mller-kva.invalid/");
        final Throwable cause = causes.poll(10, TimeUnit.SECONDS);
        connection.shutdown();
        Assertions.assertInstanceOf(UnknownHostException.class, cause);
        assertTrue(cause.getMessage(), cause.getMessage().contains("xn--mller-kva.invalid"));
    }

    /**
     * The server accepts the connection but never answers the handshake.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void handshakeTimeout() throws Exception {
        try (ServerSocket serverSocket = serverSocket()) {
            final WebClient webClient = getWebClient();
            webClient.getOptions().setTimeout(500);

            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(webClient, listener, "ws://localhost:" + serverSocket.getLocalPort() + "/");
            listener.assertEvents("error connect");
            connection.shutdown();
            listener.assertNoMoreEvents();
        }
    }

    /**
     * The timeout is not used for an open connection.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void noTimeoutIfOpen() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer("", new byte[0])) {
            final WebClient webClient = getWebClient();
            webClient.getOptions().setTimeout(300);

            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(webClient, listener, "ws://localhost:" + server.getPort() + "/");
            listener.assertEvents("open [] []");
            Thread.sleep(1200);
            listener.assertNoMoreEvents();

            connection.close(1000, "");
            listener.assertEvents("close 1000 ");
            connection.shutdown();
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void maxMessageSize() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer("",
                concat(frame(0x82, new byte[20]), frame(0x81, "0123456789"), frame(0x81, "0123456789+")))) {
            final WebClient webClient = getWebClient();
            webClient.getOptions().setWebSocketMaxTextMessageSize(10);
            webClient.getOptions().setWebSocketMaxBinaryMessageSize(20);

            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(webClient, listener, "ws://localhost:" + server.getPort() + "/");
            listener.assertEvents("open [] []", "binary 20", "text 0123456789",
                    "error The message is too big (11 bytes, the maximum is 10).");
            assertEquals("close:1009:", server.waitForFrames(1));
            connection.shutdown();
            listener.assertNoMoreEvents();
        }
    }

    /**
     * Informational responses are ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void earlyHints() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(serverSocket(),
                "103 Early Hints\r\nLink: <a.css>\r\n\r\nHTTP/1.1 101 Switching Protocols", "", CLOSE, false)) {
            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "ws://localhost:" + server.getPort() + "/");
            listener.assertEvents("open [] []", "close 1000 ");
            connection.shutdown();
        }
    }

    /**
     * The frames in the queue are sent before the connection is shut down, but there are no more events.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void shutdownSendsCloseFrame() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer("", new byte[0])) {
            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "ws://localhost:" + server.getPort() + "/");
            listener.assertEvents("open [] []");
            connection.send("x".repeat(1_000_000));
            connection.close(1001, "");
            connection.shutdown();
            assertEquals("text:size 1000000 close:1001:", server.waitForFrames(2));
        }
    }

    /**
     * The thread calling shutdown() is interrupted; nothing is leaked and the thread is still interrupted.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void shutdownInterrupted() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer("", new byte[0])) {
            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "ws://localhost:" + server.getPort() + "/");
            listener.assertEvents("open [] []");

            Thread.currentThread().interrupt();
            connection.shutdown();
            assertTrue(Thread.interrupted());

            assertNoIOThreads();
            listener.assertNoMoreEvents();
            Assertions.assertFalse(connection.send("text"));
        }
    }

    /**
     * There is no answer to the handshake so far; no event is fired.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void shutdownWhileConnecting() throws Exception {
        try (ServerSocket serverSocket = serverSocket()) {
            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "ws://localhost:" + serverSocket.getLocalPort() + "/");
            Assertions.assertFalse(connection.send("text"));
            // ignored
            connection.close(1000, "");
            connection.shutdown();
            // a second time
            connection.shutdown();

            assertNoIOThreads();
            listener.assertNoMoreEvents();
        }
    }

    /**
     * The server selects a sub-protocol we have not offered.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void protocolNotOffered() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(
                                                    "Sec-WebSocket-Protocol: Chat\r\n", frame(0x81, "first"))) {
            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "ws://localhost:" + server.getPort() + "/");
            listener.assertEvents("error connect");
            connection.shutdown();
            listener.assertNoMoreEvents();
            assertEquals("", String.join(" ", server.getFrames()));
        }
    }

    /**
     * The server does not read anything; send() does not block, and shutdown() only for a moment.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void slowServer() throws Exception {
        try (ServerSocket serverSocket = serverSocket()) {
            final Thread server = new Thread(() -> {
                try (Socket socket = serverSocket.accept()) {
                    final InputStream in = socket.getInputStream();
                    final StringBuilder request = new StringBuilder();
                    while (request.indexOf("\r\n\r\n") == -1) {
                        request.append((char) in.read());
                    }
                    socket.getOutputStream().write(PrimitiveWebSocketServer.response(request.toString()));
                    Thread.sleep(5000);
                }
                catch (final Exception e) {
                    // test finished
                }
            });
            server.setDaemon(true);
            server.start();

            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "ws://localhost:" + serverSocket.getLocalPort() + "/");
            listener.assertEvents("open [] []");

            final long start = System.nanoTime();
            final byte[] data = new byte[1_000_000];
            for (int i = 0; i < 20; i++) {
                connection.send(data);
            }
            assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) < 1000);

            connection.close(1000, "");
            connection.shutdown();
            assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) < 4000);
            server.interrupt();
        }
    }

    /**
     * The I/O thread ends if the connection is shut down.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void threads() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer("", new byte[0])) {
            final Listener listener = new Listener();
            final WebSocketConnection connection =
                    connect(getWebClient(), listener, "ws://localhost:" + server.getPort() + "/");
            listener.assertEvents("open [] []");
            assertEquals(1L, ioThreads());

            connection.shutdown();
            assertNoIOThreads();
        }
    }

    /**
     * Checks that all the I/O threads end.
     *
     * @throws InterruptedException if interrupted
     */
    private static void assertNoIOThreads() throws InterruptedException {
        for (int i = 0; i < 100 && ioThreads() > 0; i++) {
            Thread.sleep(20);
        }
        assertEquals(0L, ioThreads());
    }

    /**
     * Returns the number of I/O threads.
     *
     * @return the number of threads that are alive
     */
    private static long ioThreads() {
        return Thread.getAllStackTraces().keySet().stream()
                    .filter(thread -> thread.getName().startsWith("htmlunit-websocket")).count();
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void createFrame() throws Exception {
        assertFrame(6, 0);
        assertFrame(6, 125);
        assertFrame(8, 126);
        assertFrame(8, 0xFFFF);
        assertFrame(14, 0x10000);
    }

    /**
     * Checks the frame created for a payload.
     *
     * @param headLength the expected length of the head including the mask
     * @param length the length of the payload
     */
    private static void assertFrame(final int headLength, final int length) {
        final byte[] payload = new byte[length];
        for (int i = 0; i < length; i++) {
            payload[i] = (byte) i;
        }
        final ByteBuffer frame = WebSocketConnection.createFrame(2, payload);
        assertEquals(headLength + length, frame.remaining());
        final byte[] mask = Arrays.copyOfRange(frame.array(), headLength - 4, headLength);
        final byte[] unmasked = new byte[length];
        for (int i = 0; i < length; i++) {
            unmasked[i] = (byte) (frame.get(headLength + i) ^ mask[i % 4]);
        }
        Assertions.assertArrayEquals(payload, unmasked);
        assertEquals((byte) 0x82, frame.get(0));
        Assertions.assertTrue(frame.get(1) < 0);
    }
}
