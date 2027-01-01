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
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * A WebSocket server for the tests that need the control over every single byte. The server
 * answers the handshake and sends some data together with this answer; everything received is recorded.
 * The close frames are answered.
 *
 * @author Ronald Brill
 */
public final class PrimitiveWebSocketServer implements AutoCloseable {

    private static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    private final ServerSocket serverSocket_;
    private final String status_;
    private final String headers_;
    private final byte[] data_;
    private final boolean closeConnection_;
    private final boolean waitForMessage_;

    private final List<String> requests_ = Collections.synchronizedList(new ArrayList<>());
    private final List<String> frames_ = Collections.synchronizedList(new ArrayList<>());

    /**
     * Ctor.
     *
     * @param headers additional headers of the answer, every line has to end with CRLF
     * @param data the data sent together with the answer
     * @throws IOException in case of error
     */
    public PrimitiveWebSocketServer(final String headers, final byte[] data) throws IOException {
        this(new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")),
                "101 Switching Protocols", headers, data, false);
    }

    /**
     * Ctor.
     *
     * @param serverSocket the socket to use
     * @param status the status code and the message of the answer
     * @param headers additional headers of the answer, every line has to end with CRLF
     * @param data the data sent together with the answer
     * @param closeConnection whether to close the connection after sending the data
     */
    public PrimitiveWebSocketServer(final ServerSocket serverSocket, final String status, final String headers,
            final byte[] data, final boolean closeConnection) {
        this(serverSocket, status, headers, data, closeConnection, false);
    }

    /**
     * Ctor.
     *
     * @param serverSocket the socket to use
     * @param status the status code and the message of the answer
     * @param headers additional headers of the answer, every line has to end with CRLF
     * @param data the data
     * @param closeConnection whether to close the connection after sending the data
     * @param waitForMessage whether to send the data not together with the answer, but after the
     *        first message from the client (this message is not part of {@link #getFrames()})
     */
    public PrimitiveWebSocketServer(final ServerSocket serverSocket, final String status, final String headers,
            final byte[] data, final boolean closeConnection, final boolean waitForMessage) {
        serverSocket_ = serverSocket;
        status_ = status;
        headers_ = headers;
        data_ = data;
        closeConnection_ = closeConnection;
        waitForMessage_ = waitForMessage;

        start("PrimitiveWebSocketServer", () -> {
            while (!serverSocket_.isClosed()) {
                try {
                    final Socket socket = serverSocket_.accept();
                    start("PrimitiveWebSocketServer connection", () -> handle(socket));
                }
                catch (final IOException e) {
                    // server closed
                }
            }
        });
    }

    /**
     * Starts a daemon thread.
     *
     * @param name the name of the thread
     * @param runnable the code to run
     */
    private static void start(final String name, final Runnable runnable) {
        final Thread thread = new Thread(runnable, name);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Returns the bytes.
     *
     * @param bytes the unsigned values
     * @return the bytes
     */
    public static byte[] bytes(final int... bytes) {
        final byte[] result = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            result[i] = (byte) bytes[i];
        }
        return result;
    }

    /**
     * Concatenates the arrays.
     *
     * @param arrays the arrays
     * @return the bytes
     */
    public static byte[] concat(final byte[]... arrays) {
        final ByteArrayOutputStream result = new ByteArrayOutputStream();
        for (final byte[] array : arrays) {
            result.writeBytes(array);
        }
        return result.toByteArray();
    }

    /**
     * Creates a frame.
     *
     * @param firstByte the flags and the opcode, e.g. 0x81 for a text message
     * @param payload the payload
     * @return the frame
     */
    public static byte[] frame(final int firstByte, final byte... payload) {
        final int length = payload.length;
        final byte[] head;
        if (length < 126) {
            head = bytes(firstByte, length);
        }
        else if (length <= 0xFFFF) {
            head = bytes(firstByte, 126, length >> 8, length);
        }
        else {
            head = bytes(firstByte, 127, 0, 0, 0, 0, length >> 24, length >> 16, length >> 8, length);
        }
        return concat(head, payload);
    }

    /**
     * Creates a frame.
     *
     * @param firstByte the flags and the opcode, e.g. 0x81 for a text message
     * @param payload the payload
     * @return the frame
     */
    public static byte[] frame(final int firstByte, final String payload) {
        return frame(firstByte, payload.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Creates the response that accepts the connection.
     *
     * @param request the head of the request
     * @return the response
     * @throws GeneralSecurityException in case of error
     */
    public static byte[] response(final String request) throws GeneralSecurityException {
        return response(request, "101 Switching Protocols", "");
    }

    /**
     * Creates the response.
     *
     * @param request the head of the request
     * @param status the status code and the message
     * @param headers additional headers, every line has to end with CRLF
     * @return the response
     * @throws GeneralSecurityException in case of error
     */
    private static byte[] response(final String request, final String status, final String headers)
            throws GeneralSecurityException {
        String key = "";
        for (final String line : request.split("\r\n")) {
            if (line.toLowerCase(Locale.ROOT).startsWith("sec-websocket-key:")) {
                key = line.substring("sec-websocket-key:".length()).trim();
            }
        }
        final String accept = Base64.getEncoder().encodeToString(
                MessageDigest.getInstance("SHA-1").digest((key + GUID).getBytes(StandardCharsets.US_ASCII)));

        return ("HTTP/1.1 " + status + "\r\n"
                + "Upgrade: websocket\r\n"
                + "Connection: Upgrade\r\n"
                + "Sec-WebSocket-Accept: " + accept + "\r\n"
                + headers
                + "\r\n").getBytes(StandardCharsets.ISO_8859_1);
    }

    /**
     * Answers the request, sends the data, and reads the frames until the connection is closed.
     *
     * @param socket the socket
     */
    private void handle(final Socket socket) {
        try (socket) {
            final DataInputStream in = new DataInputStream(socket.getInputStream());
            final StringBuilder request = new StringBuilder();
            while (request.indexOf("\r\n\r\n") == -1) {
                request.append((char) in.readUnsignedByte());
            }
            requests_.add(request.toString());

            final OutputStream out = socket.getOutputStream();
            final byte[] response = response(request.toString(), status_, headers_);
            if (waitForMessage_) {
                out.write(response);
                out.flush();
                readFrame(in, out);
                frames_.clear();
                out.write(data_);
            }
            else {
                // one packet
                out.write(concat(response, data_));
            }
            out.flush();
            if (closeConnection_) {
                return;
            }

            boolean closed = false;
            while (!closed) {
                closed = readFrame(in, out);
            }
        }
        catch (final Exception e) {
            // connection closed
        }
    }

    /**
     * Returns whether our data has a close frame; the one from the client is the answer in this case.
    *
     * @return {@code true} if there is a close frame
     */
    private boolean containsClose() {
        int pos = 0;
        while (pos + 1 < data_.length) {
            if ((data_[pos] & 0x0F) == 8) {
                return true;
            }
            int length = data_[pos + 1] & 0x7F;
            pos += 2;
            if (length > 125) {
                final int count = length == 126 ? 2 : 8;
                length = 0;
                for (int i = 0; i < count; i++) {
                    length = length << 8 | data_[pos] & 0xFF;
                    pos++;
                }
            }
            pos += length;
        }
        return false;
    }

    /**
     * Reads and records a frame; a close frame is answered.
     *
     * @param in the input
     * @param out the output
     * @return {@code true} if this was a close frame
     * @throws IOException in case of error
     */
    private boolean readFrame(final DataInputStream in, final OutputStream out) throws IOException {
        final int first = in.readUnsignedByte();
        long length = in.readUnsignedByte() & 0x7F;
        if (length == 126) {
            length = in.readUnsignedShort();
        }
        else if (length == 127) {
            length = in.readLong();
        }
        final byte[] mask = in.readNBytes(4);
        final byte[] payload = in.readNBytes((int) length);
        for (int i = 0; i < payload.length; i++) {
            payload[i] ^= mask[i & 3];
        }

        final int opcode = first & 0x0F;
        final String text = payload.length < 200 ? new String(payload, StandardCharsets.UTF_8)
                : "size " + payload.length;
        switch (opcode) {
            case 1 -> frames_.add("text:" + text);
            case 2 -> frames_.add("binary:" + text);
            case 8 -> {
                String close = "close:";
                if (payload.length > 1) {
                    close += (payload[0] & 0xFF) << 8 | payload[1] & 0xFF;
                    close += ":" + new String(payload, 2, payload.length - 2, StandardCharsets.UTF_8);
                }
                frames_.add(close);
                if (!containsClose()) {
                    out.write(frame(0x88, payload));
                    out.flush();
                }
                return true;
            }
            case 10 -> frames_.add("pong:" + text);
            default -> frames_.add(opcode + ":" + text);
        }
        return false;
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
     * Returns the heads of all the requests.
     *
     * @return the requests
     */
    public List<String> getRequests() {
        return requests_;
    }

    /**
     * Returns all the frames received so far.
     *
     * @return type and content of the frames
     */
    public List<String> getFrames() {
        return frames_;
    }

    /**
     * Waits until the given number of frames is received (two seconds at most).
     *
     * @param count the number of frames
     * @return all the frames received so far
     * @throws InterruptedException if interrupted
     */
    public String waitForFrames(final int count) throws InterruptedException {
        for (int i = 0; i < 100 && frames_.size() < count; i++) {
            Thread.sleep(20);
        }
        return String.join(" ", frames_);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void close() throws IOException {
        serverSocket_.close();
    }
}
