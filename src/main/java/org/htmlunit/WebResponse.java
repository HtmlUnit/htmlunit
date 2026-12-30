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

import static java.nio.charset.StandardCharsets.UTF_16BE;
import static java.nio.charset.StandardCharsets.UTF_16LE;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.List;

import org.apache.commons.io.ByteOrderMark;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.input.BOMInputStream;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.http.ContentDisposition;
import org.htmlunit.http.ContentDispositionParser;
import org.htmlunit.http.HttpStatus;
import org.htmlunit.util.EncodingSniffer;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.StringUtils;

/**
 * A response from a web server.
 *
 * @author Mike Bowler
 * @author Brad Clarke
 * @author Noboru Sinohara
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Lai Quang Duong
 */
public class WebResponse implements Serializable {

    private static final Log LOG = LogFactory.getLog(WebResponse.class);
    private static final ByteOrderMark[] BOM_HEADERS = {
        ByteOrderMark.UTF_8,
        ByteOrderMark.UTF_16LE,
        ByteOrderMark.UTF_16BE};

    private final long loadTime_;
    private final WebResponseData responseData_;
    private final WebRequest request_;
    private boolean wasContentCharsetTentative_;
    private boolean wasBlocked_;
    private String blockReason_;
    private transient ContentDisposition contentDisposition_;
    private transient boolean contentDispositionParsed_;
    /** The cache entry if the content of this response is part of the cache. */
    private Cache.Entry cacheEntry_;
    private boolean released_;

    /**
     * Constructs a web response.
     *
     * @param responseData      the response data
     * @param url               Where this response came from
     * @param requestMethod     the method used to get this response
     * @param loadTime          How long the response took to be sent
     */
    public WebResponse(final WebResponseData responseData, final URL url,
            final HttpMethod requestMethod, final long loadTime) {
        this(responseData, new WebRequest(url, requestMethod), loadTime);
    }

    /**
     * Constructs a web response.
     *
     * @param responseData      the response data
     * @param request           the request used to get this response
     * @param loadTime          How long the response took to be sent
     */
    public WebResponse(final WebResponseData responseData,
            final WebRequest request, final long loadTime) {
        responseData_ = responseData;
        request_ = request;
        loadTime_ = loadTime;
    }

    /**
     * Returns the request used to load this response.
     *
     * @return the associated {@link WebRequest}
     */
    public WebRequest getWebRequest() {
        return request_;
    }

    /**
     * Returns the response headers.
     * @return the response headers as a list of {@link NameValuePair}s
     */
    public List<NameValuePair> getResponseHeaders() {
        return responseData_.getResponseHeaders();
    }

    /**
     * Returns the value of the specified response header.
     * @param headerName the name of the header whose value is to be returned
     * @return the header value, {@code null} if no response header exists with this name
     */
    public String getResponseHeaderValue(final String headerName) {
        for (final NameValuePair pair : responseData_.getResponseHeaders()) {
            if (pair.getName().equalsIgnoreCase(headerName)) {
                return pair.getValue();
            }
        }
        return null;
    }

    /**
     * Returns the HTTP status code.
     * @return the status code that was returned by the server
     */
    public int getStatusCode() {
        return responseData_.getStatusCode();
    }

    /**
     * Returns the HTTP status message.
     * @return the status message that was returned from the server
     */
    public String getStatusMessage() {
        return responseData_.getStatusMessage();
    }

    /**
     * Returns the response content type.
     * @return the content type, or an empty string if the {@code Content-Type}
     *         header is absent
     */
    public String getContentType() {
        final String contentTypeHeader = getResponseHeaderValue(HttpHeader.CONTENT_TYPE_LC);
        if (contentTypeHeader == null) {
            // Not technically legal but some servers don't return a content-type
            return "";
        }
        final int index = contentTypeHeader.indexOf(';');
        if (index == -1) {
            return contentTypeHeader;
        }
        return contentTypeHeader.substring(0, index);
    }

    /**
     * Returns the parsed {@code Content-Disposition} header of this response
     * (see {@link ContentDispositionParser}). The header is parsed only once.
     *
     * @return the parsed header or {@code null} if the response has no {@code Content-Disposition} header
     */
    public ContentDisposition getContentDisposition() {
        if (!contentDispositionParsed_) {
            contentDisposition_ = ContentDispositionParser.parse(
                    getResponseHeaderValue(HttpHeader.CONTENT_DISPOSITION));
            contentDispositionParsed_ = true;
        }
        return contentDisposition_;
    }

    /**
     * Returns the content charset specified explicitly in the {@code Content-Type} header
     * or {@code null} if none was specified.
     * @return the content charset specified in the header or {@code null} if none was specified
     */
    public Charset getHeaderContentCharset() {
        final String contentType = getResponseHeaderValue(HttpHeader.CONTENT_TYPE_LC);
        if (contentType == null) {
            return null;
        }

        final int index = contentType.indexOf(';');
        if (index == -1 || index == 0) {
            return null;
        }
        if (StringUtils.isBlank(contentType.substring(0, index))) {
            return null;
        }

        return EncodingSniffer.extractEncodingFromContentType(contentType);
    }

    /**
     * Returns the content charset for this response, even if no charset was specified explicitly.
     * <p>
     * This method always returns a valid charset. This method first checks the {@code Content-Type}
     * header or the content BOM for a viable charset. If not found, it attempts to determine the
     * charset based on the type of the content. As a last resort, this method returns the
     * value of {@link org.htmlunit.WebRequest#getDefaultResponseContentCharset()} which is
     * {@link java.nio.charset.StandardCharsets#UTF_8} by default.
     * </p>
     * @return the content charset for this response
     */
    public Charset getContentCharset() {
        return determineContentCharset();
    }

    /**
     * Determines the content charset for this response, see {@link #getContentCharset()}.
     *
     * @return the content charset for this response
     */
    @SuppressWarnings("PMD.CloseResource") // the BOMInputStream is the stream closed by the try-with-resources
    Charset determineContentCharset() {
        wasContentCharsetTentative_ = false;

        try (InputStream is = getContentAsStreamWithBomIfApplicable()) {
            if (is == null) {
                return getWebRequest().getDefaultResponseContentCharset();
            }

            if (is instanceof BOMInputStream stream) {
                final String bomCharsetName = stream.getBOMCharsetName();
                if (bomCharsetName != null) {
                    return Charset.forName(bomCharsetName);
                }
            }

            Charset charset = getHeaderContentCharset();
            if (charset != null) {
                return charset;
            }

            final String contentType = getContentType();
            switch (DefaultPageCreator.determinePageType(contentType)) {
                case HTML -> {
                    charset = EncodingSniffer.sniffEncodingFromMetaTag(is);
                    wasContentCharsetTentative_ = true;
                }
                case XML -> {
                    charset = EncodingSniffer.sniffEncodingFromXmlDeclaration(is);
                    if (charset == null) {
                        charset = UTF_8;
                    }
                }
                default -> {
                    if (MimeType.TEXT_CSS.equals(contentType)) {
                        charset = EncodingSniffer.sniffEncodingFromCssDeclaration(is);
                    }
                }
            }

            if (charset != null) {
                return charset;
            }
        }
        catch (final IOException e) {
            LOG.warn("Error trying to sniff encoding.", e);
            wasContentCharsetTentative_ = true;
        }
        return getWebRequest().getDefaultResponseContentCharset();
    }

    /**
     * Returns whether the charset of the previous call to {@link #getContentCharset()} was "tentative".
     * <p>
     * A charset is classed as "tentative" if its detection is prone to false positive/negatives.
     * </p>
     * <p>
     * For example, HTML meta-tag sniffing can be fooled by text that looks-like-a-meta-tag inside
     * JavaScript code (false positive) or if the meta-tag is after the first 1024 bytes (false negative).
     * </p>
     * @return {@code true} if tentative; {@code false} if the charset was determined with confidence
     *
     * @see <a href="https://html.spec.whatwg.org/multipage/parsing.html#concept-encoding-confidence">
     *     https://html.spec.whatwg.org/multipage/parsing.html#concept-encoding-confidence</a>
     */
    public boolean wasContentCharsetTentative() {
        return isContentCharsetTentative();
    }

    /**
     * Returns whether the charset determined by {@link #determineContentCharset()} was "tentative".
     *
     * @return {@code true} if tentative
     */
    boolean isContentCharsetTentative() {
        return wasContentCharsetTentative_;
    }

    /**
     * Returns the response content as a string, using the charset/encoding specified in the server response.
     * @return the response content as a string, using the charset/encoding specified in the server response
     *         or {@code null} if content retrieval failed
     */
    public String getContentAsString() {
        return getContentAsString(getContentCharset());
    }

    /**
     * Returns the response content as a string, using the specified charset,
     * rather than the charset/encoding specified in the server response.
     * If there is a BOM header, the charset parameter will be overwritten by the BOM.
     * @param encoding the charset/encoding to use to convert the response content into a string
     * @return the response content as a string or {@code null} if content retrieval failed
     */
    public String getContentAsString(final Charset encoding) {
        if (responseData_ != null) {
            // fast path: decode the bytes directly (no streams, no growing buffers)
            final byte[] bytes = responseData_.getInMemoryContentOrNull();
            if (bytes != null) {
                return decode(bytes, encoding);
            }

            try (InputStream in = responseData_.getInputStreamWithBomIfApplicable(BOM_HEADERS)) {
                if (in instanceof BOMInputStream bomIn) {
                    // there seems to be a bug in BOMInputStream
                    // we have to call this before hasBOM(ByteOrderMark)
                    if (bomIn.hasBOM()) {
                        if (bomIn.hasBOM(ByteOrderMark.UTF_8)) {
                            return IOUtils.toString(bomIn, UTF_8);
                        }
                        if (bomIn.hasBOM(ByteOrderMark.UTF_16BE)) {
                            return IOUtils.toString(bomIn, UTF_16BE);
                        }
                        if (bomIn.hasBOM(ByteOrderMark.UTF_16LE)) {
                            return IOUtils.toString(bomIn, UTF_16LE);
                        }
                    }
                    return IOUtils.toString(bomIn, encoding);
                }

                return IOUtils.toString(in, encoding);
            }
            catch (final IOException e) {
                if (LOG.isWarnEnabled()) {
                    LOG.warn(e.getMessage(), e);
                }
            }
        }
        return null;
    }

    /**
     * Decodes the bytes like {@link #getContentAsString(Charset)} does for the stream;
     * a byte order mark (UTF-8, UTF-16LE, UTF-16BE) overwrites the given charset.
     */
    private static String decode(final byte[] bytes, final Charset encoding) {
        final int length = bytes.length;
        if (length >= 3 && (bytes[0] & 0xff) == 0xEF && (bytes[1] & 0xff) == 0xBB && (bytes[2] & 0xff) == 0xBF) {
            return new String(bytes, 3, length - 3, UTF_8);
        }
        if (length >= 2) {
            final int b0 = bytes[0] & 0xff;
            final int b1 = bytes[1] & 0xff;
            if (b0 == 0xFF && b1 == 0xFE) {
                return new String(bytes, 2, length - 2, UTF_16LE);
            }
            if (b0 == 0xFE && b1 == 0xFF) {
                return new String(bytes, 2, length - 2, UTF_16BE);
            }
        }
        return new String(bytes, encoding);
    }

    /**
     * Returns whether the content can't be decoded (e.g. broken gzip content); the content
     * is replaced by an error page in this case. The browsers handle such a response like
     * a network error.
     *
     * @return {@code true} if the content can't be decoded
     */
    public boolean isContentEncodingError() {
        return responseData_ != null && responseData_.isContentEncodingError();
    }

    /**
     * Returns the length of the content data.
     * @return the length
     */
    public long getContentLength() {
        if (responseData_ == null) {
            return 0;
        }
        return responseData_.getContentLength();
    }

    /**
     * Returns the response content as an input stream.
     * @return the response content as an input stream
     * @throws IOException in case of I/O problems
     */
    public InputStream getContentAsStream() throws IOException {
        return responseData_.getInputStream();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the response content as an {@link InputStream}, wrapped in a
     * {@link BOMInputStream} so that any leading byte-order mark is detected
     * and skipped automatically.
     *
     * @return the input stream, or {@code null} if no response data is available
     * @throws IOException in case of I/O problems
     */
    public InputStream getContentAsStreamWithBomIfApplicable() throws IOException {
        if (responseData_ != null) {
            return responseData_.getInputStreamWithBomIfApplicable(BOM_HEADERS);
        }
        return null;
    }

    /**
     * Returns the time it took to load this web response, in milliseconds.
     * @return the time it took to load this web response, in milliseconds
     */
    public long getLoadTime() {
        return loadTime_;
    }

    /**
     * Returns the cache entry the content of this response belongs to.
     *
     * @return the cache entry or {@code null} if this response is not cached
     */
    Cache.Entry getCacheEntry() {
        return cacheEntry_;
    }

    /**
     * Sets the cache entry the content of this response belongs to.
     *
     * @param cacheEntry the cache entry or {@code null} if this response is no longer cached
     */
    void setCacheEntry(final Cache.Entry cacheEntry) {
        cacheEntry_ = cacheEntry;
        released_ = false;
    }

    /**
     * Informs the cache that the content is no longer needed by this response.
     *
     * @return {@code false} if the content is not part of the cache
     */
    boolean releaseCacheEntry() {
        final Cache.Entry entry = cacheEntry_;
        if (entry == null) {
            return false;
        }

        if (!released_) {
            released_ = true;
            entry.release();
        }
        return true;
    }

    /**
     * Clean up the response data. If this response is cached, then the data is still available for the cache.
     */
    public void cleanUp() {
        if (releaseCacheEntry()) {
            return;
        }

        if (responseData_ != null) {
            responseData_.cleanUp();
        }
    }

    /**
     * Returns whether the response has a successful HTTP status code.
     *
     * @return {@code true} if the status code is in the 2xx range
     */
    public boolean isSuccess() {
        final int statusCode = getStatusCode();
        return statusCode >= HttpStatus.OK_200 && statusCode < HttpStatus.MULTIPLE_CHOICES_300;
    }

    /**
     * Returns whether the response has a successful HTTP status code or a use-proxy redirection.
     *
     * @return {@code true} if the status code is in the 2xx range or 305
     */
    public boolean isSuccessOrUseProxy() {
        final int statusCode = getStatusCode();
        return (statusCode >= HttpStatus.OK_200 && statusCode < HttpStatus.MULTIPLE_CHOICES_300)
                || statusCode == HttpStatus.USE_PROXY_305;
    }

    /**
     * Returns whether the response has a successful HTTP status code, a proxy redirection, or a not-modified status.
     *
     * @return {@code true} if the status code is in the 2xx range, 304 (Not Modified), or 305 (Use Proxy)
     */
    public boolean isSuccessOrUseProxyOrNotModified() {
        return isSuccessOrUseProxy() || getStatusCode() == HttpStatus.NOT_MODIFIED_304;
    }

    /**
     * Returns whether the request was blocked.
     *
     * @return {@code true} if the request was blocked
     */
    public boolean wasBlocked() {
        return wasBlocked_;
    }

    /**
     * Returns the reason for blocking or null.
     *
     * @return the reason for blocking, or {@code null} if the request was not blocked
     */
    public String getBlockReason() {
        return blockReason_;
    }

    /**
     * Sets the wasBlocked state to true.
     *
     * @param blockReason the reason
     */
    public void markAsBlocked(final String blockReason) {
        wasBlocked_ = true;
        blockReason_ = blockReason;
    }
}
