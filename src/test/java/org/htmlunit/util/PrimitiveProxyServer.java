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
package org.htmlunit.util;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * A proxy for the tests, supports {@code CONNECT} and SOCKS5. All the connections are forwarded to the same local
 * port, regardless of the requested host. Everything received by the proxy itself is recorded.
 *
 * @author Ronald Brill
 */
public final class PrimitiveProxyServer implements AutoCloseable {

    /** The answer if the tunnel is open. */
    public static final String ESTABLISHED = "HTTP/1.1 200 Connection established\r\n\r\n";

    private final ServerSocket serverSocket_;
    private final int targetPort_;
    private final Function<String, String> answers_;
    private final String socksCredentials_;

    private final List<String> requests_ = Collections.synchronizedList(new ArrayList<>());
    private int connections_;

    /**
     * Ctor for a proxy opening every tunnel.
     *
     * @param targetPort the local port of the server
     * @throws IOException in case of error
     */
    public PrimitiveProxyServer(final int targetPort) throws IOException {
        this(new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")), targetPort, r -> ESTABLISHED, null);
    }

    /**
     * Ctor.
     *
     * @param serverSocket the socket to use
     * @param targetPort the local port of the server
     * @param answers returns the answer for the head of the {@code CONNECT} request; the tunnel is open if this
     *        contains {@code HTTP/1.1 200}, and the connection is closed if this contains {@code : close}
     * @param socksCredentials the {@code user:password} required for SOCKS or {@code null}
     */
    public PrimitiveProxyServer(final ServerSocket serverSocket, final int targetPort,
            final Function<String, String> answers, final String socksCredentials) {
        serverSocket_ = serverSocket;
        targetPort_ = targetPort;
        answers_ = answers;
        socksCredentials_ = socksCredentials;

        start(() -> {
            while (!serverSocket_.isClosed()) {
                try {
                    final Socket socket = serverSocket_.accept();
                    connections_++;
                    final int connection = connections_;
                    start(() -> handle(connection, socket));
                }
                catch (final IOException e) {
                    // closed
                }
            }
        });
    }

    private static void start(final Runnable runnable) {
        final Thread thread = new Thread(runnable, "PrimitiveProxyServer");
        thread.setDaemon(true);
        thread.start();
    }

    private void handle(final int connection, final Socket socket) {
        try (socket) {
            final DataInputStream in = new DataInputStream(socket.getInputStream());
            final OutputStream out = socket.getOutputStream();

            final int first = in.read();
            if (first == -1) {
                return;
            }
            if (first == 5 ? socks(connection, in, out) : http(connection, first, in, out)) {
                forward(in, out);
            }
        }
        catch (final IOException e) {
            // connection closed
        }
    }

    private boolean http(final int connection, final int first, final DataInputStream in, final OutputStream out)
                throws IOException {
        int b = first;
        while (true) {
            final ByteArrayOutputStream head = new ByteArrayOutputStream();
            head.write(b);
            while (!head.toString(StandardCharsets.ISO_8859_1).endsWith("\r\n\r\n")) {
                head.write(in.readByte());
            }
            final String request = head.toString(StandardCharsets.ISO_8859_1);
            requests_.add(connection + " " + request);

            final String answer = answers_.apply(request);
            out.write(answer.getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
            if (answer.contains("HTTP/1.1 200")) {
                return true;
            }
            if (answer.contains(": close")) {
                return false;
            }
            b = in.readUnsignedByte();
        }
    }

    private boolean socks(final int connection, final DataInputStream in, final OutputStream out) throws IOException {
        in.readFully(new byte[in.read()]);
        if (socksCredentials_ == null) {
            out.write(new byte[] {5, 0});
        }
        else {
            out.write(new byte[] {5, 2});
            in.read();
            final byte[] user = new byte[in.read()];
            in.readFully(user);
            final byte[] password = new byte[in.read()];
            in.readFully(password);
            final String credentials = new String(user, StandardCharsets.US_ASCII) + ":"
                                        + new String(password, StandardCharsets.US_ASCII);
            requests_.add(connection + " " + credentials);
            final boolean valid = socksCredentials_.equals(credentials);
            out.write(new byte[] {1, (byte) (valid ? 0 : 1)});
            if (!valid) {
                return false;
            }
        }

        final byte[] connect = new byte[4];
        in.readFully(connect);
        final byte[] address = new byte[connect[3] == 1 ? 4 : 16];
        in.readFully(address);
        requests_.add(connection + " SOCKS " + InetAddress.getByAddress(address).isLoopbackAddress()
                            + " " + in.readUnsignedShort());
        out.write(new byte[] {5, 0, 0, 1, 0, 0, 0, 0, 0, 0});
        return true;
    }

    private void forward(final InputStream in, final OutputStream out) throws IOException {
        try (Socket target = new Socket(InetAddress.getByName("127.0.0.1"), targetPort_)) {
            start(() -> {
                try {
                    copy(target.getInputStream(), out);
                    out.close();
                }
                catch (final IOException e) {
                    // connection closed
                }
            });
            copy(in, target.getOutputStream());
        }
    }

    private static void copy(final InputStream in, final OutputStream out) throws IOException {
        final byte[] buffer = new byte[8192];
        int count = in.read(buffer);
        while (count != -1) {
            out.write(buffer, 0, count);
            out.flush();
            count = in.read(buffer);
        }
    }

    /**
     * Returns the port.
     *
     * @return the port
     */
    public int getPort() {
        return serverSocket_.getLocalPort();
    }

    /**
     * Returns the requests, prefixed with the number of the connection.
     *
     * @return the requests
     */
    public List<String> getRequests() {
        return requests_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void close() throws IOException {
        serverSocket_.close();
    }
}
