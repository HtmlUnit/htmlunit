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
package org.htmlunit.httpclient;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.StandardCharsets;

import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.message.BasicHttpResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HtmlUnitHeaderCharset}.
 *
 * @author Ronald Brill
 */
public class HtmlUnitHeaderCharsetTest {

    private static final String IGNORED = "x-htmlunit-ignored-";

    private final CharsetDecoder decoder_ = HtmlUnitHeaderCharset.INSTANCE.newDecoder();

    private void decode(final String expected, final String line) throws Exception {
        final ByteBuffer in = ByteBuffer.wrap((line + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
        Assertions.assertEquals(expected + "\r\n", decoder_.decode(in).toString());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void otherHeaders() throws Exception {
        decode("HTTP/1.1 200 OK", "HTTP/1.1 200 OK");
        decode("Content-Type: text/html", "Content-Type: text/html");
        decode("X-Content-Length: abc", "X-Content-Length: abc");
        decode("X-Test: \u00e4\u00f6\u00ff", "X-Test: \u00e4\u00f6\u00ff");
        decode("", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void statusLine() throws Exception {
        decode("HTTP/1.1 404 Not Found", "HTTP/2.0 404 Not Found");
        decode("HTTP/1.0 200 OK", "HTTP/1.0 200 OK");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void contentLength() throws Exception {
        for (final String invalid : new String[] {"", " ", " -1", " +1", " abc", " 1 2", " 0x10",
            " 99999999999999999999"}) {
            decode("HTTP/1.1 200 OK", "HTTP/1.1 200 OK");
            decode(IGNORED + "Content-Length:" + invalid, "Content-Length:" + invalid);
            decode("Content-Length: 4711", "Content-Length: 4711");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void contentLengthTwice() throws Exception {
        decode("HTTP/1.1 200 OK", "HTTP/1.1 200 OK");
        decode("Content-Length: 4711", "Content-Length: 4711");
        decode(IGNORED + "content-length:4711 ", "content-length:4711 ");
        // different lengths are an error
        decode("Content-Length: 12", "Content-Length: 12");

        // next response
        decode("HTTP/1.1 200 OK", "HTTP/1.1 200 OK");
        decode("content-length:4711", "content-length:4711");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void contentLengthList() throws Exception {
        decode("Content-Length: 4711", "Content-Length: 4711, 4711");
        decode("Content-Length: 4711, 12", "Content-Length: 4711, 12");
        decode(IGNORED + "Content-Length: a, a", "Content-Length: a, a");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void transferEncoding() throws Exception {
        decode(IGNORED + "Transfer-Encoding: identity", "Transfer-Encoding: identity");
        decode(IGNORED + "Transfer-Encoding:", "Transfer-Encoding:");
        decode("Transfer-Encoding: Chunked", "Transfer-Encoding: Chunked");
        decode(IGNORED + "transfer-encoding: chunked", "transfer-encoding: chunked");

        // next response
        decode("HTTP/1.1 200 OK", "HTTP/1.1 200 OK");
        decode("Transfer-Encoding: chunked", "Transfer-Encoding: gzip, chunked");
    }

    /**
     * The decoded line is longer than the buffer.
     */
    @Test
    public void smallBuffer() {
        final ByteBuffer in = ByteBuffer.wrap("Content-Length: abc\r\n".getBytes(StandardCharsets.ISO_8859_1));
        final CharBuffer out = CharBuffer.allocate(7);
        final StringBuilder result = new StringBuilder();

        decoder_.reset();
        CoderResult coderResult;
        do {
            coderResult = decoder_.decode(in, out, true);
            out.flip();
            result.append(out);
            out.clear();
        }
        while (coderResult.isOverflow() && in.hasRemaining());
        Assertions.assertTrue(coderResult.isUnderflow());
        Assertions.assertEquals(IGNORED + "Content-Length: abc\r\n", result.toString());
    }

    /**
     * The values of the request headers.
     */
    @Test
    public void encoder() {
        Assertions.assertTrue(HtmlUnitHeaderCharset.INSTANCE.newEncoder().canEncode('\u00e4'));
        Assertions.assertFalse(HtmlUnitHeaderCharset.INSTANCE.newEncoder().canEncode('\u20ac'));
    }

    /**
     * The order of the headers is not changed.
     */
    @Test
    public void restoreHeaders() {
        final BasicHttpResponse response = new BasicHttpResponse(200);
        response.addHeader("Content-Type", "text/html");
        response.addHeader(IGNORED + "Content-Length", "abc");
        response.addHeader("X-Test", "test");

        HtmlUnitHeaderCharset.restoreHeaders(response);

        final StringBuilder headers = new StringBuilder();
        for (final Header header : response.getHeaders()) {
            headers.append(header.getName()).append('=').append(header.getValue()).append(' ');
        }
        Assertions.assertEquals("Content-Type=text/html Content-Length=abc X-Test=test ", headers.toString());
    }
}
