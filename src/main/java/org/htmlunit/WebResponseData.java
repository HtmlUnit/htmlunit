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

import static java.nio.charset.StandardCharsets.ISO_8859_1;

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipException;

import org.apache.commons.io.ByteOrderMark;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.input.BOMInputStream;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.util.ArrayUtils;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.brotli.BrotliInputStream;

/**
 * Simple data object to simplify WebResponse creation.
 *
 * @author Brad Clarke
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Sven Strickroth
 */
public class WebResponseData implements Serializable {
    private static final Log LOG = LogFactory.getLog(WebResponseData.class);

    private static final String CONTENT_ENCODING_ERROR_HTML = """
            <!DOCTYPE html><html>
            <head><title>Problem loading page</title></head>
            <body>
            <h1>Content Encoding Error</h1>
            <p>The page you are trying to view cannot be shown because\
             it uses an invalid or unsupported form of compression.</p>
            </body>
            </html>""";

    private static final String GZIP = "gzip";
    private static final String DEFLATE = "deflate";
    private static final String BROTLI = "br";

    private final int statusCode_;
    private final String statusMessage_;
    private final List<NameValuePair> responseHeaders_;
    private final DownloadedContent downloadedContent_;
    private transient volatile Boolean contentEncodingError_;

    /**
     * Constructs with a raw byte[] (mostly for testing).
     *
     * @param body              Body of this response
     * @param statusCode        Status code from the server
     * @param statusMessage     Status message from the server
     * @param responseHeaders   Headers in this response
     */
    public WebResponseData(final byte[] body, final int statusCode, final String statusMessage,
            final List<NameValuePair> responseHeaders) {
        this(new DownloadedContent.InMemory(body), statusCode, statusMessage, responseHeaders);
    }

    /**
     * Constructs without data stream for subclasses that override getBody().
     *
     * @param statusCode        Status code from the server
     * @param statusMessage     Status message from the server
     * @param responseHeaders   Headers in this response
     */
    protected WebResponseData(final int statusCode,
            final String statusMessage, final List<NameValuePair> responseHeaders) {
        this(ArrayUtils.EMPTY_BYTE_ARRAY, statusCode, statusMessage, responseHeaders);
    }

    /**
     * Constructor.
     * @param downloadedContent the downloaded content
     * @param statusCode        Status code from the server
     * @param statusMessage     Status message from the server
     * @param responseHeaders   Headers in this response
     */
    public WebResponseData(final DownloadedContent downloadedContent, final int statusCode, final String statusMessage,
            final List<NameValuePair> responseHeaders) {
        statusCode_ = statusCode;
        statusMessage_ = statusMessage;
        responseHeaders_ = Collections.unmodifiableList(responseHeaders);
        downloadedContent_ = downloadedContent;
    }

    private InputStream getStream(final ByteOrderMark... bomHeaders) throws IOException {
        InputStream stream = downloadedContent_.getInputStream();
        if (downloadedContent_.isEmpty()) {
            return stream;
        }

        final List<String> contentCodings = getContentCodings();
        if (!contentCodings.isEmpty()) {
            if (isContentEncodingError(contentCodings)) {
                stream.close();
                stream = IOUtils.toInputStream(CONTENT_ENCODING_ERROR_HTML, ISO_8859_1);
            }
            else {
                stream = decode(stream, contentCodings);
            }
        }

        if (stream != null && bomHeaders != null && bomHeaders.length > 0) {
            stream = BOMInputStream.builder().setInputStream(stream).setByteOrderMarks(bomHeaders).get();
        }
        return stream;
    }

    /**
     * Returns whether the content can't be decoded (content-encoding header). Like the browsers, a
     * truncated content is not an error. A content that can't be decoded is replaced by an error page.
     * The browsers handle such a response like a network error.
     *
     * @return {@code true} if the content can't be decoded
     */
    public boolean isContentEncodingError() {
        if (downloadedContent_.isEmpty()) {
            return false;
        }
        final List<String> contentCodings = getContentCodings();
        return !contentCodings.isEmpty() && isContentEncodingError(contentCodings);
    }

    /**
     * Returns the content codings (from the content-encoding header) to be decoded, in the order they
     * were applied. Like the browsers, the content is not decoded at all if one of the codings is unknown.
     *
     * @return the content codings ({@code gzip}, {@code deflate} or {@code br}) or an empty list
     */
    private List<String> getContentCodings() {
        final List<NameValuePair> headers = getResponseHeaders();
        final String encoding = getHeader(headers, "content-encoding");
        if (encoding == null) {
            return Collections.emptyList();
        }

        // legacy (mod_gzip) values
        final String trimmed = encoding.trim();
        if ("no-gzip".equalsIgnoreCase(trimmed)) {
            return Collections.emptyList();
        }
        if ("gzip-only-text/html".equalsIgnoreCase(trimmed)) {
            final String contentType = getHeader(headers, "content-type");
            if (contentType != null
                    && MimeType.TEXT_HTML.equalsIgnoreCase(StringUtils.substringBefore(contentType, ";").trim())) {
                return Collections.singletonList(GZIP);
            }
            return Collections.emptyList();
        }

        final List<String> codings = new ArrayList<>();
        for (final String token : StringUtils.splitAtComma(encoding)) {
            final String coding = token.trim().toLowerCase(Locale.ROOT);
            switch (coding) {
                case "", "identity" -> {
                    // nothing to decode
                }
                case GZIP, "x-gzip" -> codings.add(GZIP);
                case DEFLATE -> codings.add(DEFLATE);
                case BROTLI -> codings.add(BROTLI);
                default -> {
                    // unknown coding; the content is used as is
                    if (LOG.isWarnEnabled()) {
                        LOG.warn("Unsupported content encoding '" + encoding + "'; the content is not decoded.");
                    }
                    return Collections.emptyList();
                }
            }
        }
        return codings;
    }

    /**
     * Checks (once) if the content can be decoded. A content that can't be decoded is replaced
     * by an error page as a whole; this happens before any decoded content is returned, because
     * the decoding of a stream may fail after some content was already decoded.
     */
    @SuppressWarnings("PMD.AvoidCatchingGenericException") // the decoders may throw runtime exceptions
    private boolean isContentEncodingError(final List<String> contentCodings) {
        Boolean contentEncodingError = contentEncodingError_;
        if (contentEncodingError == null) {
            contentEncodingError = Boolean.FALSE;
            try (InputStream decoded = decode(downloadedContent_.getInputStream(), contentCodings)) {
                IOUtils.consume(decoded);
            }
            catch (final IOException | RuntimeException e) {
                LOG.error("Decoding the content (content encoding '" + String.join(", ", contentCodings)
                        + "') failed.", e);
                contentEncodingError = Boolean.TRUE;
            }
            contentEncodingError_ = contentEncodingError;
        }
        return contentEncodingError.booleanValue();
    }

    /**
     * Decodes the stream; the codings are removed in the reverse order of their application.
     */
    @SuppressWarnings("PMD.UseTryWithResources") // the stream is returned, closed only in case of an error
    private static InputStream decode(final InputStream stream, final List<String> contentCodings)
            throws IOException {
        InputStream decoded = stream;
        boolean success = false;
        try {
            for (int i = contentCodings.size() - 1; i >= 0; i--) {
                final String coding = contentCodings.get(i);
                if (GZIP.equals(coding)) {
                    decoded = new TruncationTolerantInputStream(openGzip(decoded));
                }
                else if (DEFLATE.equals(coding)) {
                    // some servers send raw deflate data instead of the zlib format
                    if (!decoded.markSupported()) {
                        decoded = new BufferedInputStream(decoded);
                    }
                    decoded.mark(2);
                    final byte[] buffer = new byte[2];
                    final int byteCount = IOUtils.read(decoded, buffer, 0, 2);
                    decoded.reset();

                    boolean zlibHeader = false;
                    if (byteCount == 2) {
                        final int header = ((buffer[0] & 0xff) << 8) | (buffer[1] & 0xff);
                        zlibHeader = (header & 0x0f00) == 0x0800 && header % 31 == 0;
                    }
                    decoded = new TruncationTolerantInputStream(zlibHeader
                                    ? new InflaterInputStream(decoded)
                                    : new InflaterInputStream(decoded, new Inflater(true)));
                }
                else {
                    // the brotli decoder (a copy of the original code) does not support truncated
                    // content; the browsers use the content decoded so far
                    decoded = new BrotliInputStream(decoded);
                }
            }
            success = true;
            return decoded;
        }
        finally {
            if (!success) {
                decoded.close();
            }
        }
    }

    private static String getHeader(final List<NameValuePair> headers, final String name) {
        for (final NameValuePair header : headers) {
            final String headerName = header.getName().trim();
            if (name.equalsIgnoreCase(headerName)) {
                return header.getValue();
            }
        }

        return null;
    }

    /**
     * Returns the response body.
     * This may cause memory problem for very large responses.
     * @return response body
     */
    public byte[] getBody() {
        try (InputStream is = getInputStream()) {
            return IOUtils.toByteArray(is);
        }
        catch (final IOException e) {
            throw new RuntimeException(e); // shouldn't we allow the method to throw IOException?
        }
    }

    /**
     * Returns a new {@link InputStream} allowing to read the downloaded content.
     * @return the associated InputStream
     * @throws IOException in case of IO problems
     */
    public InputStream getInputStream() throws IOException {
        return getStream((ByteOrderMark[]) null);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * @param bomHeaders the supported bomHeaders
     * @return the associated InputStream wrapped with a bom input stream if applicable
     * @throws IOException in case of IO problems
     */
    public InputStream getInputStreamWithBomIfApplicable(final ByteOrderMark... bomHeaders) throws IOException {
        return getStream(bomHeaders);
    }

    /**
     * Returns the response headers.
     *
     * @return the response headers
     */
    public List<NameValuePair> getResponseHeaders() {
        return responseHeaders_;
    }

    /**
     * Returns the HTTP status code.
     *
     * @return the HTTP status code
     */
    public int getStatusCode() {
        return statusCode_;
    }

    /**
     * Returns the HTTP status message.
     *
     * @return the HTTP status message
     */
    public String getStatusMessage() {
        return statusMessage_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the content bytes without copying if the content is kept in memory and
     * not content encoded (gzip, deflate, brotli); the returned array must not be changed.
     *
     * @return the content bytes or {@code null} if not in memory or content encoded
     */
    public byte[] getInMemoryContentOrNull() {
        if (downloadedContent_ instanceof DownloadedContent.InMemory inMemory
                && getContentCodings().isEmpty()) {
            return inMemory.getBytes();
        }
        return null;
    }

    /**
     * Returns length of the content data.
     * @return the length
     */
    public long getContentLength() {
        return downloadedContent_.length();
    }

    /**
     * Clean up the downloaded content.
     */
    public void cleanUp() {
        downloadedContent_.cleanUp();
    }

    /**
     * Reads the gzip header (RFC 1952) and returns a stream of the decoded data of the first member.
     * Like the browsers (and unlike {@link java.util.zip.GZIPInputStream})
     * <ul>
     *   <li>only the first member is decoded; everything after it is ignored,</li>
     *   <li>the trailer (checksum and size) is not checked,</li>
     *   <li>a truncated header is not an error (the content is empty).</li>
     * </ul>
     */
    private static InputStream openGzip(final InputStream in) throws IOException {
        final int id1 = in.read();
        final int id2 = in.read();
        final int method = in.read();
        final int flags = in.read();
        if (id1 == -1 || id2 == -1 || method == -1 || flags == -1) {
            return truncatedGzipHeader(id1, id2, method);
        }
        if (id1 != 0x1f || id2 != 0x8b) {
            throw new ZipException("Not in GZIP format");
        }
        if (method != 8) {
            throw new ZipException("Unsupported compression method " + method);
        }

        // mtime (4), xfl, os
        if (IOUtils.skip(in, 6) < 6) {
            return InputStream.nullInputStream();
        }
        // FEXTRA
        if ((flags & 4) != 0) {
            final int len0 = in.read();
            final int len1 = in.read();
            if (len1 == -1) {
                return InputStream.nullInputStream();
            }
            final int extraLength = len0 | (len1 << 8);
            if (IOUtils.skip(in, extraLength) < extraLength) {
                return InputStream.nullInputStream();
            }
        }
        // FNAME, FCOMMENT (zero terminated)
        for (final int flag : new int[] {8, 16}) {
            if ((flags & flag) != 0) {
                int b = in.read();
                while (b > 0) {
                    b = in.read();
                }
                if (b == -1) {
                    return InputStream.nullInputStream();
                }
            }
        }
        // FHCRC (not checked)
        if ((flags & 2) != 0 && IOUtils.skip(in, 2) < 2) {
            return InputStream.nullInputStream();
        }

        // raw deflate data; the inflater stops at the end of the deflate data
        return new InflaterInputStream(in, new Inflater(true));
    }

    private static InputStream truncatedGzipHeader(final int id1, final int id2, final int method)
            throws ZipException {
        // the available part of the header has to be valid
        if ((id1 != -1 && id1 != 0x1f) || (id2 != -1 && id2 != 0x8b)) {
            throw new ZipException("Not in GZIP format");
        }
        if (method != -1 && method != 8) {
            throw new ZipException("Unsupported compression method " + method);
        }
        return InputStream.nullInputStream();
    }

    /**
     * Like the browsers, a truncated content (e.g. an incomplete download) is not an error;
     * the content decoded so far is used.
     */
    private static final class TruncationTolerantInputStream extends FilterInputStream {
        private boolean eof_;

        TruncationTolerantInputStream(final InputStream in) {
            super(in);
        }

        @Override
        public int read() throws IOException {
            final byte[] buffer = new byte[1];
            final int count = read(buffer, 0, 1);
            return count == -1 ? -1 : buffer[0] & 0xff;
        }

        @Override
        public int read(final byte[] b, final int off, final int len) throws IOException {
            if (eof_) {
                return -1;
            }
            try {
                return super.read(b, off, len);
            }
            catch (final EOFException e) {
                return truncated(e);
            }
        }

        private int truncated(final IOException e) {
            if (LOG.isWarnEnabled()) {
                LOG.warn("The encoded content is incomplete (" + e + "); the content decoded so far is used.");
            }
            eof_ = true;
            return -1;
        }

        @Override
        public long skip(final long n) throws IOException {
            final byte[] buffer = new byte[(int) Math.min(n, 8192)];
            final int count = read(buffer, 0, buffer.length);
            return count == -1 ? 0 : count;
        }

        @Override
        public boolean markSupported() {
            return false;
        }
    }
}
