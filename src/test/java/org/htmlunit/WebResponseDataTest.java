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
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.http.HttpStatus;
import org.htmlunit.util.ArrayUtils;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;

import jakarta.servlet.Servlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Tests for {@link WebResponseData}.
 *
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Sharang Gupta
 */
public class WebResponseDataTest extends WebServerTestCase {

    private static final String GZIPPED_FILE = "testfiles/test.html.gz";
    private static final String BROTLI_FILE = "testfiles/test.html.brotli";

    /**
     * Tests that gzipped content is handled correctly.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContent() throws Exception {
        final InputStream stream = getClass().getClassLoader().getResourceAsStream(GZIPPED_FILE);
        final byte[] zippedContent = IOUtils.toByteArray(stream);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "gzip"));

        final WebResponseData data = new WebResponseData(zippedContent,
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        final String body = new String(data.getBody(), UTF_8);
        assertTrue(StringUtils.contains(body, "Test"));

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertEquals(body, response.getContentAsString(UTF_8));
    }

    /**
     * Tests that empty gzipped content is handled correctly (bug 3566999).
     * @throws Exception if the test fails
     */
    @Test
    public void emptyGZippedContent() throws Exception {
        testEmptyGZippedContent(HttpStatus.OK_200, 0, null);
    }

    /**
     * Tests that empty gzipped content is handled correctly (bug #1510).
     * @throws Exception if the test fails
     */
    @Test
    public void contentLengthIsZero() throws Exception {
        testEmptyGZippedContent(HttpStatus.OK_200, 0, MimeType.TEXT_HTML);
    }

    /**
     * Tests that empty gzipped content is handled correctly (bug #1510).
     * @throws Exception if the test fails
     */
    @Test
    public void contentLengthIsMissing() throws Exception {
        testEmptyGZippedContent(HttpStatus.NO_CONTENT_204, -1, null);
    }

    /**
     * Tests that gzipped content is handled correctly.
     * @throws Exception if the test fails
     */
    @Test
    public void htmlEncodingGzipOnlyTextHtml() throws Exception {
        final InputStream stream = getClass().getClassLoader().getResourceAsStream(GZIPPED_FILE);
        final byte[] zippedContent = IOUtils.toByteArray(stream);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "gzip-only-text/html"));
        headers.add(new NameValuePair("content-type", MimeType.TEXT_HTML));

        final WebResponseData data = new WebResponseData(zippedContent,
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        final String body = new String(data.getBody(), UTF_8);
        assertTrue(StringUtils.contains(body, "Test"));

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertEquals(body, response.getContentAsString(UTF_8));
    }

    /**
     * Tests that gzipped content is handled correctly.
     * @throws Exception if the test fails
     */
    @Test
    public void binaryEncodingGzipOnlyTextHtml() throws Exception {
        final InputStream stream = getClass().getClassLoader().getResourceAsStream("testfiles/tiny-png.img");
        final byte[] zippedContent = IOUtils.toByteArray(stream);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "gzip-only-text/html"));
        headers.add(new NameValuePair("content-type", MimeType.IMAGE_PNG));

        final WebResponseData data = new WebResponseData(zippedContent,
               HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        final byte[] bytes = IOUtils.toByteArray(data.getInputStream());
        assertEquals(128, bytes.length);
        assertEquals(137 - 256, bytes[0]);
        assertEquals(80, bytes[1]);
        assertEquals(78, bytes[2]);

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertEquals(new String(bytes, UTF_8), response.getContentAsString(UTF_8));
    }

    /**
     * Tests that gzipped content is handled correctly.
     * @throws Exception if the test fails
     */
    @Test
    public void binaryEncodingNoGzip() throws Exception {
        final InputStream stream = getClass().getClassLoader().getResourceAsStream("testfiles/xhtml.html");
        final byte[] zippedContent = IOUtils.toByteArray(stream);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "no-gzip"));
        headers.add(new NameValuePair("content-type", MimeType.TEXT_HTML));

        final WebResponseData data = new WebResponseData(zippedContent,
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        final String body = new String(data.getBody(), UTF_8);
        assertTrue(StringUtils.contains(body, "Test"));

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertEquals(body, response.getContentAsString(UTF_8));
    }

    private static void testEmptyGZippedContent(final int statusCode, final int contentLength,
                final String contentType) throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "gzip"));

        if (contentLength != -1) {
            headers.add(new NameValuePair(HttpHeader.CONTENT_LENGTH, String.valueOf(contentLength)));
        }

        if (contentType != null) {
            headers.add(new NameValuePair(HttpHeader.CONTENT_TYPE, contentType));
        }

        final WebResponseData data = new WebResponseData("".getBytes(),
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        final String body = new String(data.getBody(), UTF_8);

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertEquals(body, response.getContentAsString(UTF_8));
    }

    /**
     * Tests that broken gzipped content is replaced by an error page.
     * @throws Exception if the test fails
     */
    @Test
    public void brokenGZippedContent() throws Exception {
        assertContentEncodingError("Plain Content".getBytes(UTF_8), "gzip");
    }

    /**
     * Tests that brotli encoded content is handled correctly.
     * @throws Exception if the test fails
     */
    @Test
    public void brotliContent() throws Exception {
        final InputStream stream = getClass().getClassLoader().getResourceAsStream(BROTLI_FILE);
        final byte[] zippedContent = IOUtils.toByteArray(stream);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "br"));

        final WebResponseData data = new WebResponseData(zippedContent,
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        final String body = new String(data.getBody(), UTF_8);
        assertTrue(StringUtils.contains(body, "Test"));

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertEquals(body, response.getContentAsString(UTF_8));
    }

    /**
     * Tests that broken brotli content is replaced by an error page.
     * @throws Exception if the test fails
     */
    @Test
    public void brokenBrotliContent() throws Exception {
        assertContentEncodingError("Plain Content".getBytes(UTF_8), "br");
    }

    /**
     * Truncated brotli content is replaced by an error page; the brotli decoder (a copy of the
     * original code) does not support truncated content. The browsers use the content decoded so far.
     * @throws Exception if the test fails
     */
    @Test
    public void truncatedBrotliContent() throws Exception {
        final byte[] brotli = ContentEncodingTest.BROTLI_CONTENT;
        assertContentEncodingError(Arrays.copyOf(brotli, brotli.length - 1), "br");
    }

    /**
     * Tests that broken deflate content is replaced by an error page.
     * @throws Exception if the test fails
     */
    @Test
    public void brokenDeflateContent() throws Exception {
        assertContentEncodingError("Plain Content".getBytes(UTF_8), "deflate");
    }

    /**
     * Tests that gzipped content with broken compressed data is replaced by an error page;
     * this is detected before any content is returned.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentBrokenData() throws Exception {
        final byte[] gzip = ContentEncodingTest.gzip("Some content");
        // invalid block type
        gzip[10] = (byte) 0xff;
        assertContentEncodingError(gzip, "gzip");
    }

    /**
     * Like the browsers, a truncated gzip header is not an error; the content is empty.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentTruncatedHeader() throws Exception {
        assertEquals("", assertDecoded(Arrays.copyOf(ContentEncodingTest.gzip("Some content"), 5), "gzip"));
    }

    /**
     * Like the browsers, a truncated gzip header is not an error; the content is empty.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentMagicOnly() throws Exception {
        assertEquals("", assertDecoded(new byte[] {0x1f, (byte) 0x8b}, "gzip"));
    }

    /**
     * A truncated gzip header with a wrong magic is an error.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentTruncatedHeaderWrongMagic() throws Exception {
        assertContentEncodingError(new byte[] {0x1f, (byte) 0x8c}, "gzip");
    }

    /**
     * A gzip header with an unsupported compression method is an error.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentWrongMethod() throws Exception {
        final byte[] gzip = ContentEncodingTest.gzip("Some content");
        gzip[2] = 7;
        assertContentEncodingError(gzip, "gzip");
    }

    /**
     * Like the browsers, only the first member of gzipped content is used.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentTwoMembers() throws Exception {
        final byte[] gzip = ContentEncodingTest.gzip("Some content");
        final byte[] content = Arrays.copyOf(gzip, 2 * gzip.length);
        System.arraycopy(gzip, 0, content, gzip.length, gzip.length);
        assertEquals("Some content", assertDecoded(content, "gzip"));
    }

    /**
     * Gzipped content with optional header fields (extra field, file name, comment, header crc).
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentOptionalHeaderFields() throws Exception {
        final byte[] gzip = ContentEncodingTest.gzip("Some content");
        final byte[] fields = {3, 0, 'a', 'b', 'c', 'n', 'a', 'm', 'e', 0, 'c', 'o', 'm', 0, 0x12, 0x34};
        final byte[] content = new byte[gzip.length + fields.length];
        System.arraycopy(gzip, 0, content, 0, 10);
        // FHCRC, FEXTRA, FNAME, FCOMMENT
        content[3] = (byte) (2 | 4 | 8 | 16);
        System.arraycopy(fields, 0, content, 10, fields.length);
        System.arraycopy(gzip, 10, content, 10 + fields.length, gzip.length - 10);
        assertEquals("Some content", assertDecoded(content, "gzip"));
    }

    /**
     * Like the browsers, garbage after the gzip member is ignored.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentTrailingGarbage() throws Exception {
        final byte[] gzip = ContentEncodingTest.gzip("Some content");
        assertEquals("Some content", assertDecoded(Arrays.copyOf(gzip, gzip.length + 7), "gzip"));
    }

    /**
     * Tests that broken content encoded twice is replaced by an error page.
     * @throws Exception if the test fails
     */
    @Test
    public void brokenContentEncodedTwice() throws Exception {
        // the inner encoding is broken
        assertContentEncodingError(ContentEncodingTest.gzip("Plain Content"), "deflate, gzip");
    }

    /**
     * Like the browsers, the decoded part of truncated gzipped content is used.
     * @throws Exception if the test fails
     */
    @Test
    public void truncatedGZippedContent() throws Exception {
        final StringBuilder content = new StringBuilder("Some content");
        for (int i = 0; i < 2_000; i++) {
            content.append(' ').append(i * 7919);
        }
        final byte[] gzip = ContentEncodingTest.gzip(content.toString());
        final String body = assertDecoded(Arrays.copyOf(gzip, gzip.length / 2), "gzip");
        assertTrue(body.length() > 100);
        assertTrue(content.toString().startsWith(body));
    }

    /**
     * Like the browsers, the trailer (checksum and size) of gzipped content is optional.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentMissingTrailer() throws Exception {
        final byte[] gzip = ContentEncodingTest.gzip("Some content");
        assertEquals("Some content", assertDecoded(Arrays.copyOf(gzip, gzip.length - 8), "gzip"));
    }

    /**
     * Like the browsers, the checksum of gzipped content is not checked.
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentWrongChecksum() throws Exception {
        final byte[] gzip = ContentEncodingTest.gzip("Some content");
        gzip[gzip.length - 8] ^= 0x55;
        assertEquals("Some content", assertDecoded(gzip, "gzip"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedContentUpperCase() throws Exception {
        assertEquals("Some content", assertDecoded(ContentEncodingTest.gzip("Some content"), "GZIP"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void xGZippedContent() throws Exception {
        assertEquals("Some content", assertDecoded(ContentEncodingTest.gzip("Some content"), "x-gzip"));
    }

    /**
     * Before this was handled as gzip only.
     * @throws Exception if the test fails
     */
    @Test
    public void deflateAndGZippedContent() throws Exception {
        final byte[] content = ContentEncodingTest.gzip(ContentEncodingTest.zlib("Some content"));
        assertEquals("Some content", assertDecoded(content, "deflate, gzip"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void gZippedTwiceContent() throws Exception {
        final byte[] content = ContentEncodingTest.gzip(ContentEncodingTest.gzip("Some content"));
        assertEquals("Some content", assertDecoded(content, "gzip,gzip"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void brotliContentUpperCase() throws Exception {
        final byte[] brotli = IOUtils.toByteArray(getClass().getClassLoader().getResourceAsStream(BROTLI_FILE));
        assertTrue(assertDecoded(brotli, "BR").contains("Test"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void identityContent() throws Exception {
        assertEquals("Some content", assertDecoded("Some content".getBytes(UTF_8), "identity"));
    }

    /**
     * Like the browsers, content with an unknown content encoding is used as it is.
     * @throws Exception if the test fails
     */
    @Test
    public void unknownContentEncoding() throws Exception {
        assertEquals("Some content", assertDecoded("Some content".getBytes(UTF_8), "unknown"));
    }

    /**
     * Like the browsers, content with an unknown content encoding is used as it is.
     * @throws Exception if the test fails
     */
    @Test
    public void gzipAndUnknownContentEncoding() throws Exception {
        assertEquals("Some content", assertDecoded("Some content".getBytes(UTF_8), "gzip, unknown"));
    }

    /**
     * Raw deflate content stored in a file; the stream of the file does not support mark/reset.
     * @throws Exception if the test fails
     */
    @Test
    public void deflateRawContentOnFile() throws Exception {
        final File file = File.createTempFile("htmlunit", ".deflate");
        try {
            FileUtils.writeByteArrayToFile(file, ContentEncodingTest.rawDeflate("Some content"));

            final List<NameValuePair> headers = new ArrayList<>();
            headers.add(new NameValuePair("Content-Encoding", "deflate"));
            final WebResponseData data = new WebResponseData(new DownloadedContent.OnFile(file, false),
                    HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
            assertFalse(data.isContentEncodingError());
            assertEquals("Some content", new String(data.getBody(), UTF_8));
        }
        finally {
            FileUtils.deleteQuietly(file);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void deflateZlibContent() throws Exception {
        assertEquals("Some content", assertDecoded(ContentEncodingTest.zlib("Some content"), "deflate"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void deflateRawContent() throws Exception {
        assertEquals("Some content", assertDecoded(ContentEncodingTest.rawDeflate("Some content"), "deflate"));
    }

    /**
     * Like the browsers, the zlib checksum is optional.
     * @throws Exception if the test fails
     */
    @Test
    public void deflateZlibContentMissingChecksum() throws Exception {
        final byte[] zlib = ContentEncodingTest.zlib("Some content");
        assertEquals("Some content", assertDecoded(Arrays.copyOf(zlib, zlib.length - 4), "deflate"));
    }

    /**
     * The content type may have parameters.
     * @throws Exception if the test fails
     */
    @Test
    public void gzipOnlyTextHtmlWithCharset() throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "gzip-only-text/html"));
        headers.add(new NameValuePair("content-type", "text/html; charset=utf-8"));

        final WebResponseData data = new WebResponseData(ContentEncodingTest.gzip("Some content"),
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        assertEquals("Some content", new String(data.getBody(), UTF_8));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void noContentEncodingError() throws Exception {
        final WebResponseData data = new WebResponseData("Some content".getBytes(UTF_8),
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, new ArrayList<>());
        assertFalse(data.isContentEncodingError());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void noContentEncodingErrorEmptyContent() throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "gzip"));
        final WebResponseData data = new WebResponseData(new byte[0],
                HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        assertFalse(data.isContentEncodingError());
    }

    private String assertDecoded(final byte[] content, final String contentEncoding) throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", contentEncoding));

        final WebResponseData data = new WebResponseData(content, HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        assertFalse(data.isContentEncodingError());
        final String body = new String(data.getBody(), UTF_8);

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertFalse(response.isContentEncodingError());
        assertEquals(body, response.getContentAsString(UTF_8));
        return body;
    }

    private void assertContentEncodingError(final byte[] content, final String contentEncoding)
            throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", contentEncoding));

        final WebResponseData data = new WebResponseData(content, HttpStatus.OK_200, HttpStatus.OK_200_MSG, headers);
        assertTrue(data.isContentEncodingError());
        final String body = new String(data.getBody(), ISO_8859_1);
        assertTrue(body, body.contains("<h1>Content Encoding Error</h1>"));

        try (InputStream in = data.getInputStream()) {
            assertEquals(body, IOUtils.toString(in, ISO_8859_1));
        }

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertTrue(response.isContentEncodingError());
        assertEquals(body, response.getContentAsString(ISO_8859_1));
    }

    /**
     * Verifies that a null body input stream is handled correctly. A null body may be sent, for
     * example, when a 304 (Not Modified) response is sent to the client. See bug 1706505.
     * @throws Exception if the test fails
     */
    @Test
    public void nullBody() throws Exception {
        final DownloadedContent downloadedContent = new DownloadedContent.InMemory(ArrayUtils.EMPTY_BYTE_ARRAY);
        final List<NameValuePair> headers = new ArrayList<>();
        final WebResponseData data = new WebResponseData(downloadedContent, 304, "NOT_MODIFIED", headers);
        assertEquals(0, data.getBody().length);

        final WebResponse response = new WebResponse(data, new URL("http://test.com"), HttpMethod.GET, 1000);
        assertEquals(0, response.getContentAsString(UTF_8).length());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void deflateCompression() throws Exception {
        startWebServer("src/test/resources/pjl-comp-filter", null);
        final WebRequest request = new WebRequest(new URL("http://localhost:"
            + PORT + "/index.html"));
        request.setAdditionalHeader(HttpHeader.ACCEPT_ENCODING, "deflate");
        final WebClient webClient = getWebClient();
        final HtmlPage page = webClient.getPage(request);
        assertEquals("Hello Compressed World!", page.asNormalizedText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void redirection() throws Exception {
        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/folder1/page1", RedirectionServlet.class);
        servlets.put("/folder2/page2", RedirectionServlet.class);
        startWebServer("./", servlets);

        final WebClient client = getWebClient();

        final HtmlPage page = client.getPage(URL_FIRST + "folder1/page1");
        assertEquals("Hello Redirected!", page.asNormalizedText());
    }

    /**
     * Servlet for {@link #redirection()}.
     */
    public static class RedirectionServlet extends HttpServlet {
        /**
         * {@inheritDoc}
         */
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response) throws IOException {
            if ("/folder1/page1".equals(request.getRequestURI())) {
                response.setStatus(HttpServletResponse.SC_MOVED_TEMPORARILY);
                final String location = request.getRequestURL().toString().replace("page1", "../folder2/page2");
                response.setHeader("Location", location);
                return;
            }
            response.setContentType(MimeType.TEXT_HTML);
            final Writer writer = response.getWriter();
            writer.write("Hello Redirected!");
        }
    }

}
