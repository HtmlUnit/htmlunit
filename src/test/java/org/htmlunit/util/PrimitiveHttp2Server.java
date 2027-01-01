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
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;

import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http2.hpack.HPackDecoder;

/**
 * A https server for the tests, the protocol is negotiated with ALPN. The answers are under the control of the test,
 * this includes the error codes of HTTP/2 (RFC 9113) not available with a real server.
 *
 * @author Ronald Brill
 */
public final class PrimitiveHttp2Server implements AutoCloseable {

    /** ALPN name of HTTP/2. */
    public static final String H2 = "h2";
    /** ALPN name of HTTP/1.1. */
    public static final String HTTP11 = "http/1.1";

    /** Error code, something is wrong with the protocol. */
    public static final int PROTOCOL_ERROR = 1;
    /** Error code, the request was not processed. */
    public static final int REFUSED_STREAM = 7;
    /** Error code, the server requires HTTP/1.1 for the request. */
    public static final int HTTP_1_1_REQUIRED = 13;

    private static final int DATA = 0;
    private static final int HEADERS = 1;
    private static final int RST_STREAM = 3;
    private static final int SETTINGS = 4;
    private static final int GOAWAY = 7;

    private static final int END_STREAM = 1;
    private static final int ACK = 1;
    private static final int END_HEADERS = 4;

    private final SSLServerSocket serverSocket_;
    private final Function<Request, Answer> answers_;
    private final List<Request> requests_ = Collections.synchronizedList(new ArrayList<>());
    private int connections_;

    /**
     * A received request.
     *
     * @param connection the number of the connection, starting with one
     * @param protocol {@link #H2} or {@link #HTTP11}
     * @param method the method
     * @param path the path and the query
     * @param headers the headers, the names are lower case
     * @param body the body
     */
    public record Request(int connection, String protocol, String method, String path,
                            Map<String, String> headers, String body) {
        /**
         * Returns whether this is a HTTP/2 request.
         *
         * @return whether this is a HTTP/2 request
         */
        public boolean isHttp2() {
            return H2.equals(protocol);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public String toString() {
            return connection + " " + protocol + " " + method + " " + path + (body.isEmpty() ? "" : " " + body);
        }
    }

    /**
     * The answer for a request.
     *
     * @param status the status code, {@code 0} to send no response
     * @param headers the names and the values of the headers
     * @param body the body
     * @param resetCode the error code for the stream or {@code -1}
     * @param goAwayCode the error code for the connection or {@code -1}
     */
    public record Answer(int status, List<String> headers, String body, int resetCode, int goAwayCode) {
        /**
         * Creates a response.
         *
         * @param status the status code
         * @param body the body
         * @param headers the names and the values of the headers
         * @return the answer
         */
        public static Answer response(final int status, final String body, final String... headers) {
            return new Answer(status, List.of(headers), body, -1, -1);
        }

        /**
         * Resets the stream without a response.
         *
         * @param code the error code
         * @return the answer
         */
        public static Answer reset(final int code) {
            return new Answer(0, List.of(), "", code, -1);
        }

        /**
         * Sends the head of the response and resets the stream.
         *
         * @param code the error code
         * @return the answer
         */
        public static Answer resetAfterHead(final int code) {
            return new Answer(200, List.of("content-type", "text/plain"), "", code, -1);
        }

        /**
         * Sends a GOAWAY frame, no request was processed.
         *
         * @param code the error code
         * @return the answer
         */
        public static Answer goAway(final int code) {
            return new Answer(0, List.of(), "", -1, code);
        }
    }

    /**
     * Ctor.
     *
     * @param answers returns the answer for a request
     * @param protocols the supported protocols; the server does not support ALPN if this is empty
     * @throws Exception in case of error
     */
    public PrimitiveHttp2Server(final Function<Request, Answer> answers, final String... protocols) throws Exception {
        answers_ = answers;

        final char[] password = "nopassword".toCharArray();
        final KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = PrimitiveHttp2Server.class.getClassLoader().getResourceAsStream("insecureSSL.pfx")) {
            keyStore.load(in, password);
        }
        final KeyManagerFactory keyManagerFactory =
                KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(keyStore, password);
        final SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(keyManagerFactory.getKeyManagers(), null, null);

        serverSocket_ = (SSLServerSocket) sslContext.getServerSocketFactory()
                                            .createServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
        final SSLParameters parameters = serverSocket_.getSSLParameters();
        parameters.setApplicationProtocols(protocols);
        serverSocket_.setSSLParameters(parameters);

        start(() -> {
            while (!serverSocket_.isClosed()) {
                try {
                    final SSLSocket socket = (SSLSocket) serverSocket_.accept();
                    start(() -> handle(socket));
                }
                catch (final IOException e) {
                    // closed
                }
            }
        });
    }

    private static void start(final Runnable runnable) {
        final Thread thread = new Thread(runnable, "PrimitiveHttp2Server");
        thread.setDaemon(true);
        thread.start();
    }

    private void handle(final SSLSocket socket) {
        try (socket) {
            socket.startHandshake();
            final int connection;
            synchronized (this) {
                connections_++;
                connection = connections_;
            }
            final DataInputStream in = new DataInputStream(socket.getInputStream());
            if (H2.equals(socket.getApplicationProtocol())) {
                http2(connection, in, socket.getOutputStream());
            }
            else {
                http11(connection, in, socket.getOutputStream());
            }
        }
        catch (final Exception e) {
            // connection closed
        }
    }

    private Answer answer(final Request request) {
        requests_.add(request);
        return answers_.apply(request);
    }

    private void http11(final int connection, final DataInputStream in, final OutputStream out) throws IOException {
        while (true) {
            final ByteArrayOutputStream head = new ByteArrayOutputStream();
            while (!head.toString(StandardCharsets.ISO_8859_1).endsWith("\r\n\r\n")) {
                head.write(in.readByte());
            }
            final String[] lines = head.toString(StandardCharsets.ISO_8859_1).split("\r\n");
            final Map<String, String> headers = new TreeMap<>();
            for (int i = 1; i < lines.length; i++) {
                final int colon = lines[i].indexOf(':');
                headers.put(lines[i].substring(0, colon).toLowerCase(Locale.ROOT),
                            lines[i].substring(colon + 1).trim());
            }
            final byte[] body = new byte[Integer.parseInt(headers.getOrDefault("content-length", "0"))];
            in.readFully(body);

            final String[] requestLine = lines[0].split(" ");
            final Answer answer = answer(new Request(connection, HTTP11, requestLine[0], requestLine[1], headers,
                                            new String(body, StandardCharsets.UTF_8)));

            final StringBuilder response = new StringBuilder("HTTP/1.1 " + answer.status() + " Test\r\n");
            for (int i = 0; i < answer.headers().size(); i += 2) {
                response.append(answer.headers().get(i)).append(": ")
                        .append(answer.headers().get(i + 1)).append("\r\n");
            }
            response.append("Content-Length: ").append(answer.body().length()).append("\r\n\r\n")
                    .append(answer.body());
            out.write(response.toString().getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
        }
    }

    private void http2(final int connection, final DataInputStream in, final OutputStream out) throws Exception {
        // the preface
        in.readFully(new byte[24]);
        writeFrame(out, SETTINGS, 0, 0, new byte[0]);

        final HPackDecoder decoder = new HPackDecoder(4096, StandardCharsets.UTF_8);
        final Map<Integer, Map<String, String>> headers = new HashMap<>();
        final Map<Integer, String> bodies = new HashMap<>();
        while (true) {
            final int length = (in.readUnsignedByte() << 16) + in.readUnsignedShort();
            final int type = in.readUnsignedByte();
            final int flags = in.readUnsignedByte();
            final int stream = in.readInt();
            final byte[] payload = new byte[length];
            in.readFully(payload);

            if (type == SETTINGS && (flags & ACK) == 0) {
                writeFrame(out, SETTINGS, ACK, 0, new byte[0]);
            }
            else if (type == HEADERS) {
                final Map<String, String> map = new TreeMap<>();
                for (final Header header : decoder.decodeHeaders(ByteBuffer.wrap(payload))) {
                    map.put(header.getName(), header.getValue());
                }
                headers.put(stream, map);
            }
            else if (type == DATA) {
                bodies.merge(stream, new String(payload, StandardCharsets.UTF_8), String::concat);
            }

            if ((type == HEADERS || type == DATA) && (flags & END_STREAM) != 0) {
                final Map<String, String> map = headers.get(stream);
                write(out, stream, answer(new Request(connection, H2, map.get(":method"), map.get(":path"), map,
                                                bodies.getOrDefault(stream, ""))));
            }
        }
    }

    private static void write(final OutputStream out, final int stream, final Answer answer) throws IOException {
        if (answer.status() > 0) {
            final ByteArrayOutputStream head = new ByteArrayOutputStream();
            writeHeader(head, ":status", Integer.toString(answer.status()));
            for (int i = 0; i < answer.headers().size(); i += 2) {
                writeHeader(head, answer.headers().get(i).toLowerCase(Locale.ROOT), answer.headers().get(i + 1));
            }
            writeFrame(out, HEADERS, END_HEADERS, stream, head.toByteArray());
        }
        if (answer.resetCode() != -1) {
            writeFrame(out, RST_STREAM, 0, stream, ByteBuffer.allocate(4).putInt(answer.resetCode()).array());
        }
        else if (answer.goAwayCode() != -1) {
            writeFrame(out, GOAWAY, 0, 0, ByteBuffer.allocate(8).putInt(0).putInt(answer.goAwayCode()).array());
        }
        else {
            writeFrame(out, DATA, END_STREAM, stream, answer.body().getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * Writes a literal header field without indexing (RFC 7541 6.2.2), up to 126 chars.
     */
    private static void writeHeader(final ByteArrayOutputStream out, final String name, final String value) {
        out.write(0);
        for (final String string : new String[] {name, value}) {
            final byte[] bytes = string.getBytes(StandardCharsets.ISO_8859_1);
            if (bytes.length > 126) {
                throw new IllegalArgumentException("too long: " + string);
            }
            out.write(bytes.length);
            out.writeBytes(bytes);
        }
    }

    private static void writeFrame(final OutputStream out, final int type, final int flags, final int stream,
            final byte[] payload) throws IOException {
        out.write(ByteBuffer.allocate(9 + payload.length)
                .put((byte) (payload.length >> 16)).putShort((short) payload.length)
                .put((byte) type).put((byte) flags).putInt(stream).put(payload).array());
        out.flush();
    }

    /**
     * Returns the url of the server.
     *
     * @param path the path
     * @return the url
     */
    public String getUrl(final String path) {
        return "https://localhost:" + getPort() + path;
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
     * Returns the received requests.
     *
     * @return the requests
     */
    public List<Request> getRequests() {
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
