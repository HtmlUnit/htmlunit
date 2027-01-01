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

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the authentication and the connections used for this.
 *
 * @author Ronald Brill
 */
public class HttpWebConnectionAuthenticationTest extends SimpleWebTestCase {

    private ServerSocket serverSocket_;
    private URL url_;

    /** The authentication the server asks for. */
    private volatile String scheme_;
    /** Whether the server closes the connection after a response with status 401 (without announcing this). */
    private volatile boolean close_;

    /** The number of the connection and the authorization scheme (including the type for NTLM). */
    private final List<String> requests_ = Collections.synchronizedList(new ArrayList<>());

    /**
     * Starts the server.
     * @throws Exception if an error occurs
     */
    @BeforeEach
    public void startServer() throws Exception {
        serverSocket_ = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        url_ = new URL("http://localhost:" + serverSocket_.getLocalPort() + "/");

        final Thread acceptor = new Thread(() -> {
            int count = 0;
            while (!serverSocket_.isClosed()) {
                try {
                    final Socket socket = serverSocket_.accept();
                    count++;
                    final int connection = count;
                    final Thread thread = new Thread(() -> handle(socket, connection));
                    thread.setDaemon(true);
                    thread.start();
                }
                catch (final IOException e) {
                    // server closed
                }
            }
        }, "HttpWebConnectionAuthenticationTest server");
        acceptor.setDaemon(true);
        acceptor.start();
    }

    /**
     * Stops the server.
     * @throws Exception if an error occurs
     */
    @AfterEach
    public void stopServer() throws Exception {
        serverSocket_.close();
    }

    private void handle(final Socket socket, final int connection) {
        boolean authenticated = false;
        try (socket; BufferedReader reader =
                new BufferedReader(new InputStreamReader(socket.getInputStream(), US_ASCII))) {
            while (reader.readLine() != null) {
                String authorization = "";
                String header = reader.readLine();
                while (!header.isEmpty()) {
                    if (header.startsWith("Authorization: ")) {
                        authorization = header.substring("Authorization: ".length());
                    }
                    header = reader.readLine();
                }

                String challenge = scheme_;
                String type = "";
                if (authorization.startsWith("NTLM ")) {
                    type = " " + Base64.getDecoder().decode(authorization.substring(5))[8];
                    if (" 1".equals(type)) {
                        challenge += " " + Base64.getEncoder().encodeToString(ntlmChallenge());
                    }
                    else {
                        // valid for all the following requests using this connection
                        authenticated = true;
                    }
                }
                requests_.add(connection + " " + authorization.split(" ")[0] + type);

                final boolean ok = authenticated || authorization.startsWith("Basic ");
                socket.getOutputStream().write(((ok
                        ? "HTTP/1.1 200 OK\r\n" : "HTTP/1.1 401 Unauthorized\r\nWWW-Authenticate: " + challenge + "\r\n")
                        + "Content-Type: text/plain\r\n"
                        + "Content-Length: 2\r\n"
                        + "\r\n"
                        + (ok ? "ok" : "no")).getBytes(US_ASCII));
                if (close_ && !ok) {
                    return;
                }
            }
        }
        catch (final IOException e) {
            // connection closed
        }
    }

    private static byte[] ntlmChallenge() {
        final byte[] message = new byte[56];
        final byte[] signature = "NTLMSSP".getBytes(US_ASCII);
        System.arraycopy(signature, 0, message, 0, signature.length);
        message[8] = 2;
        message[16] = 56;
        message[20] = 0x05;
        message[21] = (byte) 0x82;
        message[22] = (byte) 0x89;
        message[23] = (byte) 0xa2;
        message[44] = 56;
        return message;
    }

    private String load(final WebClient webClient) throws IOException {
        return webClient.loadWebResponse(new WebRequest(url_)).getContentAsString();
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void basic() throws Exception {
        scheme_ = "Basic realm=\"test\"";

        final WebClient webClient = getWebClient();
        ((DefaultCredentialsProvider) webClient.getCredentialsProvider())
                .addCredentials("user", "password".toCharArray());
        assertEquals("ok", load(webClient));
        assertEquals("ok", load(webClient));

        assertEquals(List.of("1 ", "1 Basic", "1 Basic"), requests_);
    }

    /**
     * The request with the credentials needs a new connection.
     * @throws Exception if the test fails
     */
    @Test
    public void basicConnectionClosed() throws Exception {
        scheme_ = "Basic realm=\"test\"";
        close_ = true;

        final WebClient webClient = getWebClient();
        ((DefaultCredentialsProvider) webClient.getCredentialsProvider())
                .addCredentials("user", "password".toCharArray());
        assertEquals("ok", load(webClient));

        assertEquals(List.of("1 ", "2 Basic"), requests_);
    }

    /**
     * NTLM authenticates the connection, the following requests have to use the same one.
     * @throws Exception if the test fails
     */
    @Test
    public void ntlm() throws Exception {
        scheme_ = "NTLM";

        final WebClient webClient = getWebClient();
        ((DefaultCredentialsProvider) webClient.getCredentialsProvider())
                .addNTLMCredentials("user", "password".toCharArray(), null, -1, "workstation", "domain");
        assertEquals("ok", load(webClient));
        assertEquals("ok", load(webClient));
        assertEquals("ok", load(webClient));

        assertEquals(List.of("1 ", "1 NTLM 1", "1 NTLM 3", "1 ", "1 "), requests_);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void noCredentials() throws Exception {
        scheme_ = "Basic realm=\"test\"";

        final WebClient webClient = getWebClient();
        assertEquals("no", load(webClient));
        assertEquals("no", load(webClient));

        assertEquals(List.of("1 ", "1 "), requests_);
    }
}
