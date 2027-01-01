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

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * Reads the frames (RFC 6455) sent by the server and assembles the messages; supports
 * messages compressed with the permessage-deflate extension (RFC 7692).
 *
 * <p>The data may be passed in pieces of any size. This class is not thread safe.</p>
 *
 * @author Ronald Brill
 */
final class WebSocketMessageReader implements AutoCloseable {

    /** The opcode of a frame that continues a message. */
    static final int CONTINUATION = 0;
    /** The opcode of a text message. */
    static final int TEXT = 1;
    /** The opcode of a binary message. */
    static final int BINARY = 2;
    /** The opcode of a close frame. */
    static final int CLOSE = 8;
    /** The opcode of a ping frame. */
    static final int PING = 9;
    /** The opcode of a pong frame. */
    static final int PONG = 10;

    /** The status code reported for a close frame without a status code. */
    static final int NO_STATUS_CODE = 1005;

    private static final int MAX_CONTROL_PAYLOAD = 125;

    /** Removed by the sender from the end of every compressed message. */
    private static final byte[] DEFLATE_TAIL = {0, 0, (byte) 0xFF, (byte) 0xFF};

    /**
     * Receives the messages.
     */
    interface Handler {
        /**
         * Called for a text message.
         *
         * @param message the message
         */
        void onText(String message);

        /**
         * Called for a binary message.
         *
         * @param message the message
         */
        void onBinary(byte[] message);

        /**
         * Called for a ping.
         *
         * @param payload the payload, has to be part of the answer
         */
        void onPing(byte[] payload);

        /**
         * Called for a close frame; everything following is ignored.
         *
         * @param statusCode the status code or {@link WebSocketMessageReader#NO_STATUS_CODE}
         * @param reason the reason
         */
        void onClose(int statusCode, String reason);
    }

    private final Handler handler_;
    private final int maxTextSize_;
    private final int maxBinarySize_;

    /** Not {@code null} if the extension permessage-deflate is in use. */
    private final Inflater inflater_;
    private final boolean resetInflater_;
    private final boolean lenient_;

    // the header of the current frame
    private final byte[] header_ = new byte[14];
    private int headerLength_;

    // the current frame
    private boolean inPayload_;
    private boolean fin_;
    private int opcode_;
    private long remaining_;
    private byte[] mask_;
    private int maskIndex_;
    private ByteArrayOutputStream payload_;

    // the current message; the control frames may be placed between the frames of a message
    private int messageOpcode_ = CONTINUATION;
    private boolean compressed_;
    private ByteArrayOutputStream message_;

    private boolean closed_;

    /**
     * Ctor.
     *
     * @param handler receives the messages
     * @param maxTextSize the maximum size of a text message in bytes, not limited if not positive
     * @param maxBinarySize the maximum size of a binary message in bytes, not limited if not positive
     * @param deflate whether the extension permessage-deflate is in use
     * @param noContextTakeover whether every message is compressed independent of the previous ones
     * @param lenient whether to accept masked frames, and to handle a close frame with an invalid length or
     *        a reserved status code like one without a status code
     */
    WebSocketMessageReader(final Handler handler, final int maxTextSize, final int maxBinarySize,
            final boolean deflate, final boolean noContextTakeover, final boolean lenient) {
        handler_ = handler;
        maxTextSize_ = maxTextSize;
        maxBinarySize_ = maxBinarySize;
        inflater_ = deflate ? new Inflater(true) : null;
        resetInflater_ = noContextTakeover;
        lenient_ = lenient;
    }

    /**
     * Processes the data and calls the handler for every complete message.
     *
     * @param data the data received
     * @throws WebSocketProtocolException if the data is not valid
     */
    void read(final ByteBuffer data) throws WebSocketProtocolException {
        while (!closed_) {
            if (!inPayload_) {
                if (!readHeader(data)) {
                    return;
                }
                startFrame();
            }

            final int count = (int) Math.min(remaining_, data.remaining());
            if (count > 0) {
                if (data.hasArray() && mask_ == null) {
                    payload_.write(data.array(), data.arrayOffset() + data.position(), count);
                    data.position(data.position() + count);
                }
                else {
                    final byte[] bytes = new byte[count];
                    data.get(bytes);
                    unmask(bytes);
                    payload_.write(bytes, 0, count);
                }
                remaining_ -= count;
            }
            if (remaining_ > 0) {
                return;
            }

            inPayload_ = false;
            headerLength_ = 0;
            endFrame();
        }
    }

    private void unmask(final byte[] bytes) {
        if (mask_ != null) {
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] ^= mask_[maskIndex_];
                maskIndex_ = (maskIndex_ + 1) % mask_.length;
            }
        }
    }

    /**
     * Reads the header of the frame.
     *
     * @param data the data received
     * @return {@code true} if the header is complete
     */
    private boolean readHeader(final ByteBuffer data) {
        while (data.hasRemaining()) {
            header_[headerLength_] = data.get();
            headerLength_++;

            if (headerLength_ >= 2) {
                if (headerLength_ == getLengthEnd() + (isMasked() ? 4 : 0)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isMasked() {
        return (header_[1] & 0x80) != 0;
    }

    /**
     * Returns the size of the header without the mask.
     *
     * @return the index of the first byte after the length of the payload
     */
    private int getLengthEnd() {
        final int length = header_[1] & 0x7F;
        return length < 126 ? 2 : length == 126 ? 4 : 10;
    }

    /**
     * Evaluates the header of the frame.
     *
     * @throws WebSocketProtocolException if the header is not valid
     */
    private void startFrame() throws WebSocketProtocolException {
        fin_ = (header_[0] & 0x80) != 0;
        final boolean rsv1 = (header_[0] & 0x40) != 0;
        opcode_ = header_[0] & 0x0F;

        if ((header_[0] & 0x30) != 0) {
            throw protocolError("Reserved bits are set.");
        }
        mask_ = null;
        if (isMasked()) {
            if (!lenient_) {
                throw protocolError("The server must not mask any frames.");
            }
            mask_ = Arrays.copyOfRange(header_, getLengthEnd(), headerLength_);
            maskIndex_ = 0;
        }

        remaining_ = header_[1] & 0x7F;
        if (remaining_ >= 126) {
            remaining_ = 0;
            for (int i = 2; i < getLengthEnd(); i++) {
                remaining_ = remaining_ << 8 | header_[i] & 0xFF;
            }
            if (remaining_ < 0) {
                throw protocolError("Invalid frame length.");
            }
        }

        switch (opcode_) {
            case TEXT:
            case BINARY:
                if (messageOpcode_ != CONTINUATION) {
                    throw protocolError("The previous message is not complete.");
                }
                if (rsv1 && inflater_ == null) {
                    throw protocolError("Reserved bits are set.");
                }
                messageOpcode_ = opcode_;
                compressed_ = rsv1;
                message_ = new ByteArrayOutputStream();
                payload_ = message_;
                break;

            case CONTINUATION:
                if (messageOpcode_ == CONTINUATION) {
                    throw protocolError("There is no message to be continued.");
                }
                if (rsv1) {
                    throw protocolError("Reserved bits are set.");
                }
                payload_ = message_;
                break;

            case CLOSE:
            case PING:
            case PONG:
                if (rsv1 || !fin_ || remaining_ > MAX_CONTROL_PAYLOAD) {
                    throw protocolError("Invalid control frame.");
                }
                payload_ = new ByteArrayOutputStream();
                break;

            default:
                throw protocolError("Unknown opcode " + opcode_ + ".");
        }

        if (opcode_ < CLOSE) {
            checkSize(message_.size() + remaining_);
        }
        inPayload_ = true;
    }

    /**
     * Processes the complete frame.
     *
     * @throws WebSocketProtocolException if the content is not valid
     */
    private void endFrame() throws WebSocketProtocolException {
        if (opcode_ >= CLOSE) {
            final byte[] bytes = payload_.toByteArray();
            if (opcode_ == PING) {
                handler_.onPing(bytes);
            }
            else if (opcode_ == CLOSE) {
                endClose(bytes);
            }
            return;
        }

        if (!fin_) {
            return;
        }

        final byte[] bytes = compressed_ ? inflate(message_.toByteArray()) : message_.toByteArray();
        final boolean text = messageOpcode_ == TEXT;
        messageOpcode_ = CONTINUATION;
        message_ = null;
        payload_ = null;
        if (text) {
            handler_.onText(decode(bytes, 0));
        }
        else {
            handler_.onBinary(bytes);
        }
    }

    /**
     * Returns whether the status code is never part of a close frame.
     *
     * @param statusCode the status code
     * @return {@code true} if this is one of the reserved codes
     */
    static boolean isReserved(final int statusCode) {
        return statusCode == NO_STATUS_CODE || statusCode == 1006 || statusCode == 1015;
    }

    /**
     * Processes the payload of a close frame.
     *
     * @param bytes the payload
     * @throws WebSocketProtocolException if the payload is not valid
     */
    private void endClose(final byte[] bytes) throws WebSocketProtocolException {
        int statusCode = NO_STATUS_CODE;
        String reason = "";
        if (bytes.length == 1 && !lenient_) {
            throw protocolError("Invalid close frame.");
        }
        if (bytes.length > 1) {
            statusCode = (bytes[0] & 0xFF) << 8 | bytes[1] & 0xFF;
            // the browsers accept everything else
            if (!lenient_ && isReserved(statusCode)) {
                throw protocolError("Invalid status code " + statusCode + " of the close frame.");
            }
            reason = decode(bytes, 2);
        }

        closed_ = true;
        handler_.onClose(statusCode, reason);
    }

    /**
     * Decompresses a message.
     *
     * @param bytes the compressed message
     * @return the message
     * @throws WebSocketProtocolException if the data is not valid or the message is too big
     */
    private byte[] inflate(final byte[] bytes) throws WebSocketProtocolException {
        final ByteArrayOutputStream result = new ByteArrayOutputStream(Math.max(32, 2 * bytes.length));
        final byte[] buffer = new byte[8192];
        try {
            inflate(bytes, buffer, result);
            inflate(DEFLATE_TAIL, buffer, result);
        }
        catch (final DataFormatException e) {
            throw new WebSocketProtocolException(WebSocketProtocolException.INVALID_DATA, "Invalid compressed data.");
        }
        if (resetInflater_) {
            inflater_.reset();
        }
        return result.toByteArray();
    }

    /**
     * Decompresses the next part of a message.
     *
     * @param input the compressed data
     * @param buffer the buffer to use
     * @param result receives the decompressed data
     * @throws DataFormatException if the data is not valid
     * @throws WebSocketProtocolException if the message is too big
     */
    private void inflate(final byte[] input, final byte[] buffer, final ByteArrayOutputStream result)
                throws DataFormatException, WebSocketProtocolException {
        inflater_.setInput(input);
        while (true) {
            final int count = inflater_.inflate(buffer);
            if (count == 0) {
                if (inflater_.finished()) {
                    // the sender may use a final block; there is nothing the next message can refer to
                    final byte[] rest = new byte[inflater_.getRemaining()];
                    System.arraycopy(input, input.length - rest.length, rest, 0, rest.length);
                    inflater_.reset();
                    if (rest.length > 0 && rest.length < input.length) {
                        inflater_.setInput(rest);
                        continue;
                    }
                }
                return;
            }
            result.write(buffer, 0, count);
            checkSize(result.size());
        }
    }

    /**
     * Checks the size of the current message.
     *
     * @param size the size in bytes
     * @throws WebSocketProtocolException if the message is too big
     */
    private void checkSize(final long size) throws WebSocketProtocolException {
        int max = messageOpcode_ == TEXT ? maxTextSize_ : maxBinarySize_;
        if (max <= 0) {
            // the maximum size of an array
            max = Integer.MAX_VALUE - 8;
        }
        if (size > max) {
            throw new WebSocketProtocolException(WebSocketProtocolException.MESSAGE_TOO_BIG,
                        "The message is too big (" + size + " bytes, the maximum is " + max + ").");
        }
    }

    /**
     * Decodes the UTF-8 encoded text.
     *
     * @param bytes the bytes
     * @param offset the position of the first byte of the text
     * @return the text
     * @throws WebSocketProtocolException if the text is not valid
     */
    private static String decode(final byte[] bytes, final int offset) throws WebSocketProtocolException {
        try {
            // the decoder reports invalid sequences
            return StandardCharsets.UTF_8.newDecoder()
                        .decode(ByteBuffer.wrap(bytes, offset, bytes.length - offset)).toString();
        }
        catch (final CharacterCodingException e) {
            throw new WebSocketProtocolException(WebSocketProtocolException.INVALID_DATA, "Invalid UTF-8 text.");
        }
    }

    /**
     * Creates the exception for a violation of the protocol.
     *
     * @param message the message
     * @return the exception
     */
    private static WebSocketProtocolException protocolError(final String message) {
        return new WebSocketProtocolException(WebSocketProtocolException.PROTOCOL_ERROR, message);
    }

    /**
     * Releases the memory used for the decompression.
     */
    @Override
    public void close() {
        if (inflater_ != null) {
            inflater_.end();
        }
    }
}
