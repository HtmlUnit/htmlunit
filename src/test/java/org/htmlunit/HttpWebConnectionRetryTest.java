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

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the retry of requests if the server closes the connection without sending a response
 * (e.g. a kept alive connection that is closed by the server).
 *
 * @author Ronald Brill
 */
public class HttpWebConnectionRetryTest extends SimpleWebTestCase {

    private ServerSocket serverSocket_;
    private URL url_;

    /** The request lines received by the server; prefixed with the number of the connection. */
    private final List<String> requests_ = Collections.synchronizedList(new ArrayList<>());

    /** The requests (starting with 1) that are not answered; the connection is closed instead. */
    private volatile List<Integer> unanswered_ = List.of();

    /**
     * Starts the server.
     * @throws Exception if an error occurs
     */
    @BeforeEach
    public void startServer() throws Exception {
        serverSocket_ = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        url_ = new URL("http://localhost:" + serverSocket_.getLocalPort() + "/");

        final Thread thread = new Thread(() -> {
            int connection = 0;
            while (!serverSocket_.isClosed()) {
                try (Socket socket = serverSocket_.accept()) {
                    connection++;
                    handle(socket, connection);
                }
                catch (final IOException e) {
                    // server or connection closed
                }
            }
        }, "HttpWebConnectionRetryTest server");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Stops the server.
     * @throws Exception if an error occurs
     */
    @AfterEach
    public void stopServer() throws Exception {
        serverSocket_.close();
    }

    private void handle(final Socket socket, final int connection) throws IOException {
        final BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), US_ASCII));
        String requestLine = reader.readLine();
        while (requestLine != null) {
            int contentLength = 0;
            String header = reader.readLine();
            while (header != null && !header.isEmpty()) {
                if (header.regionMatches(true, 0, "Content-Length:", 0, 15)) {
                    contentLength = Integer.parseInt(header.substring(15).trim());
                }
                header = reader.readLine();
            }
            for (int i = 0; i < contentLength; i++) {
                reader.read();
            }

            requests_.add(connection + " " + requestLine);
            if (unanswered_.contains(requests_.size())) {
                return;
            }

            socket.getOutputStream().write(("HTTP/1.1 200 OK\r\n"
                    + "Content-Type: text/plain\r\n"
                    + "Content-Length: 2\r\n"
                    + "Connection: keep-alive\r\n"
                    + "\r\n"
                    + "ok").getBytes(US_ASCII));
            socket.getOutputStream().flush();
            requestLine = reader.readLine();
        }
    }

    private String load(final HttpMethod method) throws IOException {
        final WebRequest request = new WebRequest(url_, method);
        if (method == HttpMethod.POST) {
            request.setRequestBody("a=b");
        }
        return getWebClient().loadWebResponse(request).getContentAsString();
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void connectionIsReused() throws Exception {
        assertEquals("ok", load(HttpMethod.GET));
        assertEquals("ok", load(HttpMethod.GET));

        assertEquals(List.of("1 GET / HTTP/1.1", "1 GET / HTTP/1.1"), requests_);
    }

    /**
     * A GET request is sent again using a new connection.
     * @throws Exception if the test fails
     */
    @Test
    public void reusedConnectionClosedGet() throws Exception {
        unanswered_ = List.of(2);

        assertEquals("ok", load(HttpMethod.GET));
        assertEquals("ok", load(HttpMethod.GET));

        assertEquals(List.of("1 GET / HTTP/1.1", "1 GET / HTTP/1.1", "2 GET / HTTP/1.1"), requests_);
    }

    /**
     * A POST request is not idempotent, no retry.
     * @throws Exception if the test fails
     */
    @Test
    public void reusedConnectionClosedPost() throws Exception {
        unanswered_ = List.of(2);

        assertEquals("ok", load(HttpMethod.GET));
        Assertions.assertThrows(IOException.class, () -> load(HttpMethod.POST));

        assertEquals(List.of("1 GET / HTTP/1.1", "1 POST / HTTP/1.1"), requests_);
    }

    /**
     * The request is sent again three times at most.
     * @throws Exception if the test fails
     */
    @Test
    public void maxRetries() throws Exception {
        unanswered_ = List.of(1, 2, 3, 4, 5, 6);

        final long start = System.currentTimeMillis();
        Assertions.assertThrows(IOException.class, () -> load(HttpMethod.GET));

        assertEquals(List.of("1 GET / HTTP/1.1", "2 GET / HTTP/1.1", "3 GET / HTTP/1.1", "4 GET / HTTP/1.1"),
                requests_);
        // no delay between the retries
        final long duration = System.currentTimeMillis() - start;
        assertTrue("duration: " + duration, duration < 2000);
    }
}
