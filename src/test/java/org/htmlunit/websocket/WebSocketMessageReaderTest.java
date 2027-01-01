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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.Deflater;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link WebSocketMessageReader}.
 *
 * @author Ronald Brill
 */
public class WebSocketMessageReaderTest {

    private final List<String> events_ = new ArrayList<>();

    private final WebSocketMessageReader.Handler handler_ = new WebSocketMessageReader.Handler() {
        @Override
        public void onText(final String message) {
            events_.add(message.length() > 100 ? "text " + message.length() : "text " + message);
        }

        @Override
        public void onBinary(final byte[] message) {
            events_.add("binary " + message.length);
        }

        @Override
        public void onPing(final byte[] payload) {
            events_.add("ping " + new String(payload, StandardCharsets.UTF_8));
        }

        @Override
        public void onClose(final int statusCode, final String reason) {
            events_.add("close " + statusCode + " " + reason);
        }
    };

    /**
     * Creates a reader that records the events.
     *
     * @param maxText the maximum size of a text message
     * @param maxBinary the maximum size of a binary message
     * @param deflate whether permessage-deflate is in use
     * @return the reader
     */
    private WebSocketMessageReader reader(final int maxText, final int maxBinary, final boolean deflate) {
        return new WebSocketMessageReader(handler_, maxText, maxBinary, deflate, false, false);
    }

    /**
     * Compresses the text the same way a server does.
     *
     * @param text the text
     * @return the payload of the frame
     */
    private static byte[] deflate(final String text) {
        final Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(text.getBytes(StandardCharsets.UTF_8));
        final byte[] buffer = new byte[text.length() + 100];
        final int length = deflater.deflate(buffer, 0, buffer.length, Deflater.SYNC_FLUSH);
        deflater.end();

        final byte[] result = new byte[length - 4];
        System.arraycopy(buffer, 0, result, 0, result.length);
        return result;
    }

    /**
     * The data is received byte by byte.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void singleBytes() throws Exception {
        final byte[] data = concat(
                frame(0x81, "text"),
                frame(0x82),
                frame(0x01, "a"), frame(0x89, "p"), frame(0x00), frame(0x80, "b"),
                frame(0x81, "x".repeat(300)),
                frame(0x82, new byte[70_000]),
                frame(0xc1, deflate("compressed")),
                frame(0x88, concat(bytes(0x03, 0xe8), "bye".getBytes(StandardCharsets.US_ASCII))));

        final WebSocketMessageReader reader = reader(-1, -1, true);
        for (final byte b : data) {
            reader.read(ByteBuffer.wrap(new byte[] {b}));
        }

        final List<String> expected = List.of("text text", "binary 0", "ping p", "text ab", "text 300",
                                                "binary 70000", "text compressed", "close 1000 bye");
        assertEquals(expected, events_);

        // all at once from a buffer without an array
        events_.clear();
        reader(-1, -1, true).read(ByteBuffer.wrap(data).asReadOnlyBuffer());
        assertEquals(expected, events_);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void nothingAfterClose() throws Exception {
        final WebSocketMessageReader reader = reader(-1, -1, false);
        reader.read(ByteBuffer.wrap(concat(frame(0x88), frame(0x81, "text"), bytes(0xff, 0xff))));
        reader.read(ByteBuffer.wrap(frame(0x81, "text")));
        assertEquals(List.of("close 1005 "), events_);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void maxSize() throws Exception {
        reader(3, 5, false).read(ByteBuffer.wrap(concat(frame(0x81, "123"), frame(0x82, "12345"))));
        assertEquals(List.of("text 123", "binary 5"), events_);

        assertFailure(1009, reader(3, 5, false), frame(0x81, "1234"));
        assertFailure(1009, reader(3, 5, false), frame(0x82, "123456"));
        assertFailure(1009, reader(3, 5, false), concat(frame(0x01, "12"), frame(0x00, "34")));

        // without waiting for the content
        assertFailure(1009, reader(3, 5, false), bytes(0x81, 127, 0, 0, 1, 0, 0, 0, 0, 0));
        assertFailure(1009, reader(-1, -1, false), bytes(0x81, 127, 0, 0, 1, 0, 0, 0, 0, 0));
        assertFailure(1002, reader(-1, -1, false), bytes(0x81, 127, 0xff, 0, 1, 0, 0, 0, 0, 0));
    }

    /**
     * The size of the content is the relevant one, not the size of the compressed data.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void maxSizeCompressed() throws Exception {
        final byte[] data = frame(0xc1, deflate("x".repeat(100_000)));
        reader(100_000, -1, true).read(ByteBuffer.wrap(data));
        assertEquals(List.of("text 100000"), events_);

        assertFailure(1009, reader(99_999, -1, true), data);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidCompressedData() throws Exception {
        assertFailure(1007, reader(-1, -1, true), frame(0xc1, bytes(0xff, 0xff, 0xff)));
        // only the first frame of a message has the flag
        assertFailure(1002, reader(-1, -1, true), concat(frame(0x01, "a"), frame(0xc0, "b")));
        assertFailure(1002, reader(-1, -1, true), frame(0xc9, "a"));
        assertFailure(1002, reader(-1, -1, false), frame(0xc1, deflate("x")));
    }

    /**
     * Checks that the data is rejected.
     *
     * @param statusCode the expected status code
     * @param reader the reader
     * @param data the data
     */
    private static void assertFailure(final int statusCode, final WebSocketMessageReader reader, final byte[] data) {
        final WebSocketProtocolException exception =
                assertThrows(WebSocketProtocolException.class, () -> reader.read(ByteBuffer.wrap(data)));
        assertEquals(statusCode, exception.getStatusCode());
    }

    /**
     * Masked frames, received as a whole and byte by byte.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void lenientMaskedFrames() throws Exception {
        final byte[] data = concat(
                masked(0x81, "text".getBytes(StandardCharsets.US_ASCII)),
                masked(0x01, "first ".getBytes(StandardCharsets.US_ASCII)),
                masked(0x89, "ping".getBytes(StandardCharsets.US_ASCII)),
                frame(0x80, "second"),
                masked(0x82, new byte[300]),
                masked(0x82, new byte[70_000]),
                masked(0x81, new byte[0]),
                masked(0x88, concat(bytes(0x03, 0xe8), "bye".getBytes(StandardCharsets.US_ASCII))));
        final List<String> expected = Arrays.asList("text text", "ping ping", "text first second", "binary 300",
                "binary 70000", "text ", "close 1000 bye");

        new WebSocketMessageReader(handler_, -1, -1, false, false, true).read(ByteBuffer.wrap(data));
        assertEquals(expected, events_);

        events_.clear();
        final WebSocketMessageReader reader = new WebSocketMessageReader(handler_, -1, -1, false, false, true);
        for (final byte b : data) {
            reader.read(ByteBuffer.wrap(new byte[] {b}));
        }
        assertEquals(expected, events_);
    }

    private static byte[] masked(final int firstByte, final byte[] payload) {
        final byte[] mask = bytes(0x12, 0xf4, 0x56, 0x9a);
        final byte[] frame = frame(firstByte, payload);
        final int headerLength = frame.length - payload.length;
        frame[1] |= (byte) 0x80;
        for (int i = 0; i < payload.length; i++) {
            frame[headerLength + i] ^= mask[i % 4];
        }
        return concat(Arrays.copyOf(frame, headerLength), mask,
                        Arrays.copyOfRange(frame, headerLength, frame.length));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void lenientClose() throws Exception {
        for (final byte[] payload : List.of(bytes(3), bytes(0x03, 0xed))) {
            events_.clear();
            new WebSocketMessageReader(handler_, -1, -1, false, false, true)
                    .read(ByteBuffer.wrap(frame(0x88, payload)));
            assertEquals(List.of("close 1005 "), events_);
        }
    }
}
