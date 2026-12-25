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
import static java.nio.charset.StandardCharsets.UTF_16BE;
import static java.nio.charset.StandardCharsets.UTF_16LE;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

import org.htmlunit.html.HtmlPage;
import org.htmlunit.http.HttpStatus;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import jakarta.servlet.Servlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Tests for {@link WebResponse}.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Lai Quang Duong
 */
public class WebResponseTest extends WebServerTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void encodingCharsetUtf8() throws Exception {
        final String title = "\u6211\u662F\u6211\u7684FOCUS";
        final String content = DOCTYPE_HTML
            + "<html><head>\n"
            + "<title>" + title + "</title>\n"
            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        final WebClient client = getWebClient();

        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setResponse(URL_FIRST, content.getBytes(UTF_8), 200, "OK", "text/html; charset=UTF-8", null);
        client.setWebConnection(webConnection);
        final WebRequest request = new WebRequest(URL_FIRST);
        request.setCharset(UTF_8);
        final HtmlPage page = client.getPage(request);
        assertEquals(title, page.getTitleText());

        assertEquals(content, page.getWebResponse().getContentAsString());
        assertEquals(content, page.getWebResponse().getContentAsString(UTF_8));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void quotedCharset() throws Exception {
        final String xml
            = "<books id='myId'>\n"
            + "  <book>\n"
            + "    <title>Immortality</title>\n"
            + "    <author>John Smith</author>\n"
            + "  </book>\n"
            + "</books>";

        final List<String> collectedAlerts = new ArrayList<>();
        final WebClient client = getWebClient();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));
        final MockWebConnection conn = new MockWebConnection();
        conn.setResponse(URL_FIRST, xml, HttpStatus.OK_200, HttpStatus.OK_200_MSG,
                "text/xml; charset=\"ISO-8859-1\"", null);
        client.setWebConnection(conn);
        client.getPage(URL_FIRST);
    }

    /**
     * Test that extracting charset from Content-Type header is forgiving.
     * @throws Exception if the test fails
     */
    @Test
    public void illegalCharset() throws Exception {
        illegalCharset("text/html; text/html; charset=ISO-8859-1;", Charset.forName("windows-1252"));
        illegalCharset("text/html; charset=UTF-8; charset=UTF-8", UTF_8);
        illegalCharset("text/html; charset=#sda+s", ISO_8859_1);
        illegalCharset("text/html; charset=UnknownCharset", ISO_8859_1);
    }

    private void illegalCharset(final String cntTypeHeader, final Charset expectedCharset) throws Exception {
        final MockWebConnection conn = new MockWebConnection();
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(HttpHeader.CONTENT_TYPE, cntTypeHeader));
        conn.setDefaultResponse("<html/>", 200, "OK", MimeType.TEXT_HTML, headers);
        final WebClient webClient = getWebClient();
        webClient.setWebConnection(conn);

        final Page page = webClient.getPage(URL_FIRST);
        assertEquals(expectedCharset, page.getWebResponse().getContentCharset());
        assertEquals(cntTypeHeader, page.getWebResponse().getResponseHeaderValue(HttpHeader.CONTENT_TYPE));
        assertEquals("<html/>", page.getWebResponse().getContentAsString());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void responseHeaders() throws Exception {
        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/test", ResponseHeadersServlet.class);
        startWebServer("./", servlets);
        final WebClient client = getWebClient();
        final HtmlPage page = client.getPage(URL_FIRST + "test");
        assertEquals("some_value", page.getWebResponse().getResponseHeaderValue("some_header"));
    }

    /**
     * Servlet for {@link #responseHeaders()}.
     */
    public static class ResponseHeadersServlet extends HttpServlet {
        /**
         * {@inheritDoc}
         */
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response) throws IOException {
            response.setContentType(MimeType.TEXT_HTML);
            response.setHeader("some_header", "some_value");
            final Writer writer = response.getWriter();
            writer.write("<html/>");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getContentAsStringIllegalCharset() throws Exception {
        final MockWebConnection conn = new MockWebConnection();
        final List<NameValuePair> headers = new ArrayList<>();
        conn.setDefaultResponse("<html/>", 200, "OK", MimeType.TEXT_HTML, headers);
        final WebClient webClient = getWebClient();
        webClient.setWebConnection(conn);

        final Page page = webClient.getPage(URL_FIRST);
        final WebResponse webResponse = page.getWebResponse();
        assertEquals("<html/>", webResponse.getContentAsString(webResponse.getContentCharset()));
    }

    /**
     * Servlet for {@link #binaryResponseHeaders()}.
     */
    public static class BinaryResponseHeadersServlet extends HttpServlet {
        private static final String RESPONSE = DOCTYPE_HTML
                + "<html><head><title>Foo</title></head><body>This is foo!</body></html>";

        private static byte[] getEncodedResponse() throws IOException {
            final byte[] bytes = RESPONSE.getBytes(UTF_8);
            final ByteArrayOutputStream bos = new ByteArrayOutputStream();
            final GZIPOutputStream gout = new GZIPOutputStream(bos);
            gout.write(bytes);
            gout.finish();

            return bos.toByteArray();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response) throws IOException {
            final byte[] encoded = getEncodedResponse();

            response.setContentType(MimeType.TEXT_HTML);
            response.setCharacterEncoding(UTF_8.name());
            response.setStatus(200);
            response.setContentLength(encoded.length);
            response.setHeader("Content-Encoding", "gzip");

            final OutputStream rout = response.getOutputStream();
            rout.write(encoded);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void binaryResponseHeaders() throws Exception {
        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/test", BinaryResponseHeadersServlet.class);
        startWebServer("./", servlets);

        final HtmlPage page = getWebClient().getPage(URL_FIRST + "test");
        assertEquals(BinaryResponseHeadersServlet.RESPONSE,
                page.getWebResponse().getContentAsString(UTF_8));

        assertEquals("gzip", page.getWebResponse().getResponseHeaderValue("Content-Encoding"));
        // the size of the compressed content depends on the zlib version of the jdk
        assertEquals(Integer.toString(BinaryResponseHeadersServlet.getEncodedResponse().length),
                page.getWebResponse().getResponseHeaderValue(HttpHeader.CONTENT_LENGTH));
    }

    /**
     * Stop the WebServer.
     * @throws Exception if it fails
     */
    @AfterEach
    public void stopServer() throws Exception {
        stopWebServer();
    }

    /**
     * The content of an in memory response is decoded directly from the bytes; the result
     * has to be the same as the decoding of the stream (used for e.g. gzip encoded content).
     * @throws Exception if the test fails
     */
    @Test
    public void getContentAsStringInMemorySameAsStream() throws Exception {
        final byte[][] contents = {
            {},
            "plain ascii".getBytes(ISO_8859_1),
            "\u00e4\u00f6\u00fc \u20ac \ud83d\ude00".getBytes(UTF_8),
            // BOMs
            {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 'a', (byte) 0xC3, (byte) 0xA4},
            {(byte) 0xFF, (byte) 0xFE, 'a', 0, 'b', 0},
            {(byte) 0xFE, (byte) 0xFF, 0, 'a', 0, 'b'},
            // only a BOM
            {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF},
            {(byte) 0xFF, (byte) 0xFE},
            // incomplete BOMs
            {(byte) 0xEF, (byte) 0xBB},
            {(byte) 0xFF},
            // malformed UTF-8
            {'a', (byte) 0xC3, 'b', (byte) 0xE2, (byte) 0x82, 'c', (byte) 0xF0, (byte) 0x9F, (byte) 0x98},
            {(byte) 0xED, (byte) 0xA0, (byte) 0x80, (byte) 0xC0, (byte) 0xAF, (byte) 0xFF},
            // odd number of bytes for UTF-16
            {(byte) 0xFF, (byte) 0xFE, 'a', 0, 'b'},
        };
        final Charset[] charsets = {UTF_8, ISO_8859_1, Charset.forName("windows-1252"),
            UTF_16LE, UTF_16BE,
            Charset.forName("Shift_JIS")};

        for (final byte[] content : contents) {
            for (final Charset charset : charsets) {
                final String inMemory = contentAsString(content, false, charset);
                final String stream = contentAsString(content, true, charset);
                assertEquals(Arrays.toString(content) + " " + charset, stream, inMemory);
            }
        }
    }

    private static String contentAsString(final byte[] content, final boolean gzip, final Charset charset)
            throws IOException {
        final List<NameValuePair> headers = new ArrayList<>();
        byte[] body = content;
        if (gzip) {
            final ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (GZIPOutputStream gzipOut = new GZIPOutputStream(bos)) {
                gzipOut.write(content);
            }
            body = bos.toByteArray();
            headers.add(new NameValuePair("Content-Encoding", "gzip"));
        }

        final WebResponseData data = new WebResponseData(body, 200, "OK", headers);
        assertEquals(Boolean.valueOf(!gzip), Boolean.valueOf(data.getInMemoryContentOrNull() != null));
        final WebResponse response = new WebResponse(data, URL_FIRST, HttpMethod.GET, 0);
        return response.getContentAsString(charset);
    }
}
