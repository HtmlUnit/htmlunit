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

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Authenticator;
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
 * Tests for requests using a SOCKS (version 5) proxy; the proxy of this test answers the http requests also.
 *
 * @author Ronald Brill
 */
public class HttpWebConnectionSocksTest extends SimpleWebTestCase {

    private ServerSocket proxy_;
    /** The user:password required by the proxy or {@code null}. */
    private volatile String credentials_;
    /** The reply to the connect command, 0 for success. */
    private volatile int reply_;
    /** Everything the proxy has received, prefixed with the number of the connection. */
    private final List<String> log_ = Collections.synchronizedList(new ArrayList<>());

    /**
     * Starts the proxy.
     * @throws Exception if an error occurs
     */
    @BeforeEach
    public void startProxy() throws Exception {
        proxy_ = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());

        final Thread thread = new Thread(() -> {
            int connection = 0;
            while (!proxy_.isClosed()) {
                try (Socket socket = proxy_.accept()) {
                    connection++;
                    handle(connection, new DataInputStream(socket.getInputStream()), socket.getOutputStream());
                }
                catch (final IOException e) {
                    // proxy or connection closed
                }
            }
        }, "HttpWebConnectionSocksTest proxy");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Stops the proxy.
     * @throws Exception if an error occurs
     */
    @AfterEach
    public void stopProxy() throws Exception {
        proxy_.close();
    }

    private void handle(final int connection, final DataInputStream in, final OutputStream out) throws IOException {
        // greeting
        Assertions.assertEquals(5, in.read());
        final byte[] methods = new byte[in.read()];
        in.readFully(methods);

        final String credentials = credentials_;
        if (credentials == null) {
            out.write(new byte[] {5, 0});
        }
        else if (new String(methods, ISO_8859_1).indexOf(2) == -1) {
            log_.add(connection + " no credentials");
            out.write(new byte[] {5, (byte) 0xFF});
            return;
        }
        else {
            out.write(new byte[] {5, 2});
            Assertions.assertEquals(1, in.read());
            final byte[] user = new byte[in.read()];
            in.readFully(user);
            final byte[] password = new byte[in.read()];
            in.readFully(password);
            final String received = new String(user, US_ASCII) + ":" + new String(password, US_ASCII);
            log_.add(connection + " " + received);
            final boolean valid = credentials.equals(received);
            out.write(new byte[] {1, (byte) (valid ? 0 : 1)});
            if (!valid) {
                return;
            }
        }

        // connect to an IPv4 address
        final byte[] connect = new byte[4];
        in.readFully(connect);
        Assertions.assertArrayEquals(new byte[] {5, 1, 0, 1}, connect);
        final byte[] address = new byte[4];
        in.readFully(address);
        log_.add(connection + " connect " + InetAddress.getByAddress(address).getHostAddress()
                    + ":" + in.readUnsignedShort());
        out.write(new byte[] {5, (byte) reply_, 0, 1, 0, 0, 0, 0, 0, 0});
        if (reply_ != 0) {
            return;
        }

        // the http requests
        while (true) {
            final ByteArrayOutputStream head = new ByteArrayOutputStream();
            while (!head.toString(US_ASCII).endsWith("\r\n\r\n")) {
                head.write(in.readByte());
            }
            log_.add(connection + " " + head.toString(US_ASCII).split("\r\n")[0]);
            out.write("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: 2\r\n\r\nok".getBytes(US_ASCII));
        }
    }

    private WebRequest request(final String path) throws Exception {
        final WebRequest request = new WebRequest(new URL("http://127.0.0.1:81" + path));
        request.setProxyHost("localhost");
        request.setProxyPort(proxy_.getLocalPort());
        request.setSocksProxy(true);
        return request;
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void connectionIsReused() throws Exception {
        final WebClient webClient = getWebClient();
        assertEquals("ok", webClient.loadWebResponse(request("/first")).getContentAsString());
        assertEquals("ok", webClient.loadWebResponse(request("/second")).getContentAsString());

        assertEquals(List.of("1 connect 127.0.0.1:81", "1 GET /first HTTP/1.1", "1 GET /second HTTP/1.1"), log_);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void proxyConfig() throws Exception {
        final WebClient webClient = getWebClient();
        webClient.getOptions().setProxyConfig(new ProxyConfig("localhost", proxy_.getLocalPort(), null, true));
        final TextPage page = webClient.getPage("http://127.0.0.1:81/");
        assertEquals("ok", page.getContent());

        assertEquals(List.of("1 connect 127.0.0.1:81", "1 GET / HTTP/1.1"), log_);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void connectionRefused() throws Exception {
        reply_ = 5;
        final WebClient webClient = getWebClient();
        Assertions.assertThrows(IOException.class, () -> webClient.loadWebResponse(request("/")));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void credentials() throws Exception {
        credentials_ = "user:password";

        final WebClient webClient = getWebClient();
        addCredentials(webClient, "password");
        assertEquals("ok", webClient.loadWebResponse(request("/")).getContentAsString());

        assertEquals(List.of("1 user:password", "1 connect 127.0.0.1:81", "1 GET / HTTP/1.1"), log_);
    }

    /**
     * No changes for the other code using this JVM.
     */
    @Test
    public void credentialsNoAuthenticator() {
        final Authenticator old = Authenticator.getDefault();
        try {
            Authenticator.setDefault(null);
            addCredentials(getWebClient(), "password");
            assertNull(Authenticator.getDefault());
        }
        finally {
            Authenticator.setDefault(old);
        }
    }

    /**
     * The credentials are missing or wrong at first.
     * @throws Exception if the test fails
     */
    @Test
    public void credentialsChanged() throws Exception {
        credentials_ = "user:password";

        final WebClient webClient = getWebClient();
        Assertions.assertThrows(IOException.class, () -> webClient.loadWebResponse(request("/")));

        addCredentials(webClient, "wrong");
        Assertions.assertThrows(IOException.class, () -> webClient.loadWebResponse(request("/")));

        addCredentials(webClient, "password");
        assertEquals("ok", webClient.loadWebResponse(request("/")).getContentAsString());
        assertEquals("GET / HTTP/1.1", log_.get(log_.size() - 1).substring(2));
    }

    private void addCredentials(final WebClient webClient, final String password) {
        ((DefaultCredentialsProvider) webClient.getCredentialsProvider())
                .addSocksCredentials("user", password.toCharArray(), "localhost", proxy_.getLocalPort());
    }
}
