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
package org.htmlunit.httpclient;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CoderResult;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpMessage;
import org.apache.hc.core5.http.message.BasicHeader;
import org.htmlunit.HttpHeader;

/**
 * ISO-8859-1, but the decoder makes sure that HttpClient accepts the same responses as the browsers.
 *
 * <p>HttpCore 5 rejects a response with an invalid 'Content-Length' (e.g. '-1', 'abc', or empty), with the same
 * 'Content-Length' more than once, or with a 'Transfer-Encoding' different from 'chunked' (e.g. 'identity').
 * The browsers ignore such headers, the same was done by HttpClient 4. HttpClient 5.7 has no option
 * to change this. But the charset is configurable, and the decoder is called for every single line of the
 * response head. This is the place to hide such a header from HttpCore by using a different name;
 * {@link #restoreHeaders(HttpMessage)} has to be called to get the original name back.</p>
 *
 * <p>For HTTP/2 the decoder is called for every single name and value, therefore nothing is changed.</p>
 *
 * @author Ronald Brill
 */
public final class HtmlUnitHeaderCharset extends Charset {

    /** The one and only instance. */
    public static final Charset INSTANCE = new HtmlUnitHeaderCharset();

    private static final String IGNORED_PREFIX = "x-htmlunit-ignored-";

    private static final String CHUNKED = "chunked";
    private static final String CONTENT_LENGTH = HttpHeader.CONTENT_LENGTH.toLowerCase(Locale.ROOT) + ":";
    private static final String TRANSFER_ENCODING = "transfer-encoding:";

    private HtmlUnitHeaderCharset() {
        super("x-htmlunit-header", null);
    }

    /**
     * Restores the original names of the headers hidden from HttpCore.
     *
     * @param message the message to be changed
     */
    public static void restoreHeaders(final HttpMessage message) {
        final Header[] headers = message.getHeaders();
        boolean changed = false;
        for (int i = 0; i < headers.length; i++) {
            final String name = headers[i].getName();
            if (name.startsWith(IGNORED_PREFIX)) {
                headers[i] = new BasicHeader(name.substring(IGNORED_PREFIX.length()), headers[i].getValue());
                changed = true;
            }
        }
        if (changed) {
            message.setHeaders(headers);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains(final Charset cs) {
        return StandardCharsets.ISO_8859_1.contains(cs);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CharsetDecoder newDecoder() {
        return new HeaderDecoder(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CharsetEncoder newEncoder() {
        return StandardCharsets.ISO_8859_1.newEncoder();
    }

    /**
     * The decoder; there is one for every connection.
     */
    private static final class HeaderDecoder extends CharsetDecoder {

        /** The value of the 'Content-Length' header of the current response. */
        private String contentLength_;
        /** Whether there was already a 'Transfer-Encoding: chunked' header. */
        private boolean chunked_;

        /** The decoded line, not completely written so far. */
        private CharBuffer pending_;

        HeaderDecoder(final Charset cs) {
            super(cs, 1, 1 + IGNORED_PREFIX.length());
        }

        /**
         * {@inheritDoc}
         */
        @Override
        protected void implReset() {
            pending_ = null;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        protected CoderResult decodeLoop(final ByteBuffer in, final CharBuffer out) {
            if (pending_ == null) {
                final byte[] bytes = new byte[in.remaining()];
                in.duplicate().get(bytes);
                pending_ = CharBuffer.wrap(processLine(new String(bytes, StandardCharsets.ISO_8859_1)));
            }

            while (pending_.hasRemaining()) {
                if (!out.hasRemaining()) {
                    return CoderResult.OVERFLOW;
                }
                out.put(pending_.get());
            }

            // the callers are only calling again after an overflow if there is still some input
            in.position(in.limit());
            pending_ = null;
            return CoderResult.UNDERFLOW;
        }

        /**
         * Hides the headers HttpCore does not support.
         *
         * @param line the line
         * @return the line to be processed by HttpCore
         */
        private String processLine(final String line) {
            if (line.startsWith("HTTP/")) {
                // the next response
                contentLength_ = null;
                chunked_ = false;
                // some servers are using the wrong version for a HTTP/1.1 response
                return line.startsWith("HTTP/2.0 ") ? "HTTP/1.1 " + line.substring("HTTP/2.0 ".length()) : line;
            }
            if (line.regionMatches(true, 0, CONTENT_LENGTH, 0, CONTENT_LENGTH.length())) {
                return processContentLength(line);
            }
            if (line.regionMatches(true, 0, TRANSFER_ENCODING, 0, TRANSFER_ENCODING.length())) {
                return processTransferEncoding(line);
            }
            return line;
        }

        private String processContentLength(final String line) {
            final List<String> values = tokens(line, CONTENT_LENGTH.length());
            if (values.isEmpty()) {
                return IGNORED_PREFIX + line;
            }

            // the same value more than once is fine
            final String value = values.get(0);
            for (final String val : values) {
                if (!value.equals(val)) {
                    return line;
                }
            }
            if (!isLength(value) || value.equals(contentLength_)) {
                return IGNORED_PREFIX + line;
            }

            if (contentLength_ == null) {
                contentLength_ = value;
            }
            return values.size() == 1 ? line : line.substring(0, CONTENT_LENGTH.length()) + " " + value + "\r\n";
        }

        private String processTransferEncoding(final String line) {
            final List<String> values = tokens(line, TRANSFER_ENCODING.length());
            if (chunked_ || !values.contains(CHUNKED)) {
                return IGNORED_PREFIX + line;
            }

            chunked_ = true;
            return values.size() == 1
                        ? line : line.substring(0, TRANSFER_ENCODING.length()) + " " + CHUNKED + "\r\n";
        }

        /**
         * Returns the values of the comma separated list.
         *
         * @param line the header line
         * @param start the start of the header value
         * @return the values in lower case; empty values are ignored
         */
        private static List<String> tokens(final String line, final int start) {
            final List<String> tokens = new ArrayList<>(2);
            for (final String token : line.substring(start).split(",")) {
                final String trimmed = token.trim();
                if (!trimmed.isEmpty()) {
                    tokens.add(trimmed.toLowerCase(Locale.ROOT));
                }
            }
            return tokens;
        }

        /**
         * Returns whether the value is a valid length.
         *
         * @param value the value
         * @return {@code true} if there are only digits and the value is not too large
         */
        private static boolean isLength(final String value) {
            for (int i = 0; i < value.length(); i++) {
                final char c = value.charAt(i);
                if (c < '0' || c > '9') {
                    return false;
                }
            }
            try {
                Long.parseLong(value);
                return true;
            }
            catch (final NumberFormatException e) {
                return false;
            }
        }
    }
}
