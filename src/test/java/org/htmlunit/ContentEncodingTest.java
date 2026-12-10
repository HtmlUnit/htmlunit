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

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPOutputStream;

import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for the handling of the content encoding (gzip, deflate, br) of responses,
 * especially of broken content.
 *
 * @author Ronald Brill
 */
public class ContentEncodingTest extends WebDriverTestCase {

    private static final String CONTENT_ENCODING = "Content-Encoding";
    private static final String CONTENT = "encoded content";

    /** The brotli encoded string 'brotli content'. */
    static final byte[] BROTLI_CONTENT = HexFormat.of().parseHex("8b068062726f746c6920636f6e74656e7403");

    private static final String XHR_HTML = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.onload = function() { log(xhr.status + ' ' + xhr.responseText); };\n"
            + "    xhr.onerror = function() { log('onerror ' + xhr.status); };\n"
            + "    xhr.open('GET', 'data', true);\n"
            + "    xhr.send();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

    static byte[] gzip(final String content) throws IOException {
        return gzip(content.getBytes(UTF_8));
    }

    static byte[] gzip(final byte[] content) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
            out.write(content);
        }
        return bytes.toByteArray();
    }

    static byte[] zlib(final String content) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DeflaterOutputStream out = new DeflaterOutputStream(bytes)) {
            out.write(content.getBytes(UTF_8));
        }
        return bytes.toByteArray();
    }

    static byte[] rawDeflate(final String content) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        final Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        try (DeflaterOutputStream out = new DeflaterOutputStream(bytes, deflater)) {
            out.write(content.getBytes(UTF_8));
        }
        return bytes.toByteArray();
    }

    private void xhr(final byte[] content, final String contentEncoding) throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CONTENT_ENCODING, contentEncoding));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "data"), content, 200, "OK",
                MimeType.TEXT_PLAIN, headers);

        final WebDriver driver = loadPage2(XHR_HTML);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void gzip() throws Exception {
        xhr(gzip(CONTENT), "gzip");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void gzipUpperCase() throws Exception {
        xhr(gzip(CONTENT), "GZIP");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void xGzip() throws Exception {
        xhr(gzip(CONTENT), "x-gzip");
    }

    /**
     * Two gzip members (e.g. a concatenated file); like the browsers only the first one is used.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void gzipTwoMembers() throws Exception {
        final byte[] gzip = gzip(CONTENT);
        final byte[] content = Arrays.copyOf(gzip, 2 * gzip.length);
        System.arraycopy(gzip, 0, content, gzip.length, gzip.length);
        xhr(content, "gzip");
    }

    /**
     * Gzip applied twice.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void gzipGzip() throws Exception {
        final byte[] gzip = gzip(gzip(CONTENT));
        xhr(gzip, "gzip, gzip");
    }

    /**
     * Gzip applied after deflate.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void deflateGzip() throws Exception {
        final byte[] gzip = gzip(zlib(CONTENT));
        xhr(gzip, "deflate, gzip");
    }

    /**
     * Not compressed content (header without gzip magic).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("onerror 0")
    public void gzipNotCompressed() throws Exception {
        xhr(CONTENT.getBytes(UTF_8), "gzip");
    }

    /**
     * The content ends after the header.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 ")
    public void gzipHeaderOnly() throws Exception {
        xhr(Arrays.copyOf(gzip(CONTENT), 10), "gzip");
    }

    /**
     * The content ends in the middle of the header; this is not an error.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 ")
    public void gzipTruncatedHeader() throws Exception {
        xhr(Arrays.copyOf(gzip(CONTENT), 5), "gzip");
    }

    /**
     * The content ends in the middle of the compressed data; the decoded part is used.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded")
    public void gzipTruncatedData() throws Exception {
        final StringBuilder content = new StringBuilder("encoded");
        for (int i = 0; i < 2_000; i++) {
            content.append(' ').append(i * 7919);
        }
        final byte[] gzip = gzip(content.toString());
        final byte[] truncated = Arrays.copyOf(gzip, gzip.length / 2);
        // only the beginning is checked by the test
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CONTENT_ENCODING, "gzip"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "data"), truncated, 200, "OK",
                MimeType.TEXT_PLAIN, headers);

        final String html = XHR_HTML.replace("xhr.responseText", "xhr.responseText.substring(0, 7)");
        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * The trailer (crc and size) is missing.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void gzipMissingTrailer() throws Exception {
        final byte[] gzip = gzip(CONTENT);
        xhr(Arrays.copyOf(gzip, gzip.length - 8), "gzip");
    }

    /**
     * The checksum in the trailer is wrong.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void gzipWrongChecksum() throws Exception {
        final byte[] gzip = gzip(CONTENT);
        gzip[gzip.length - 8] ^= 0x55;
        xhr(gzip, "gzip");
    }

    /**
     * Some garbage after the gzip member.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void gzipTrailingGarbage() throws Exception {
        final byte[] gzip = gzip(CONTENT);
        final byte[] content = Arrays.copyOf(gzip, gzip.length + 4);
        xhr(content, "gzip");
    }

    /**
     * The compressed data is broken.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("onerror 0")
    public void gzipBrokenData() throws Exception {
        final byte[] gzip = gzip(CONTENT);
        // invalid block type
        gzip[10] = (byte) 0xff;
        xhr(gzip, "gzip");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void deflateZlib() throws Exception {
        xhr(zlib(CONTENT), "deflate");
    }

    /**
     * Raw deflate data instead of the zlib format.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void deflateRaw() throws Exception {
        xhr(rawDeflate(CONTENT), "deflate");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("onerror 0")
    public void deflateNotCompressed() throws Exception {
        xhr(CONTENT.getBytes(UTF_8), "deflate");
    }

    /**
     * The zlib checksum is missing.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void deflateMissingChecksum() throws Exception {
        final byte[] zlib = zlib(CONTENT);
        xhr(Arrays.copyOf(zlib, zlib.length - 4), "deflate");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 brotli content")
    public void brotli() throws Exception {
        xhr(BROTLI_CONTENT, "br");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 brotli content")
    public void brotliUpperCase() throws Exception {
        xhr(BROTLI_CONTENT, "BR");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("onerror 0")
    public void brotliNotCompressed() throws Exception {
        xhr(CONTENT.getBytes(UTF_8), "br");
    }

    /**
     * The browsers use the content decoded so far.
     * The brotli decoder used by HtmlUnit (a copy of the original code) does not support
     * truncated content; therefore HtmlUnit handles this as an error.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 brotli content")
    @HtmlUnitNYI(CHROME = "onerror 0",
            EDGE = "onerror 0",
            FF = "onerror 0",
            FF_ESR = "onerror 0")
    public void brotliTruncated() throws Exception {
        xhr(Arrays.copyOf(BROTLI_CONTENT, BROTLI_CONTENT.length - 1), "br");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void identity() throws Exception {
        xhr(CONTENT.getBytes(UTF_8), "identity");
    }

    /**
     * Unknown content encodings are ignored; the content is used as it is.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 encoded content")
    public void unknown() throws Exception {
        xhr(CONTENT.getBytes(UTF_8), "unknown");
    }

    /**
     * If one of the content encodings is unknown, the content is used as it is (Chrome);
     * Firefox handles this as an error.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "200 encoded content",
            FF = "onerror 0",
            FF_ESR = "onerror 0")
    @HtmlUnitNYI(FF = "200 encoded content",
            FF_ESR = "200 encoded content")
    public void gzipAndUnknown() throws Exception {
        xhr(CONTENT.getBytes(UTF_8), "gzip, unknown");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("200 ")
    public void gzipEmpty() throws Exception {
        xhr(new byte[0], "gzip");
    }

    /**
     * A script with broken gzip content is not executed; the error event is fired.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("onerror")
    public void scriptBrokenGzip() throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CONTENT_ENCODING, "gzip"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script.js"), "log('executed');".getBytes(UTF_8),
                200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script src='script.js' onload='log(\"onload\")' onerror='log(\"onerror\")'></script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A script with gzip content.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"executed", "onload"})
    public void scriptGzip() throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CONTENT_ENCODING, "gzip"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "script.js"), gzip("log('executed');"),
                200, "OK", MimeType.TEXT_JAVASCRIPT, headers);

        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<script src='script.js' onload='log(\"onload\")' onerror='log(\"onerror\")'></script>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A stylesheet with broken gzip content.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"onerror", "0"})
    public void stylesheetBrokenGzip() throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CONTENT_ENCODING, "gzip"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "style.css"), "div { color: red }".getBytes(UTF_8),
                200, "OK", MimeType.TEXT_CSS, headers);

        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "</script>\n"
                + "<link rel='stylesheet' href='style.css' "
                        + "onload='log(\"onload\")' "
                        + "onerror='log(\"onerror\");log(document.styleSheets[0].cssRules.length)'>\n"
                + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Fetch with broken gzip content; the response is available, reading the body fails.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"200", "TypeError"})
    public void fetchBrokenGzip() throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CONTENT_ENCODING, "gzip"));
        getMockWebConnection().setResponse(new URL(URL_FIRST, "data"), CONTENT.getBytes(UTF_8),
                200, "OK", MimeType.TEXT_PLAIN, headers);

        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    fetch('data')\n"
                + "      .then(function(response) { log(response.status); return response.text(); })\n"
                + "      .then(function(text) { log(text); })\n"
                + "      .catch(function(e) { log(e.name); });\n"
                + "  }\n"
                + "</script></head>\n"
                + "<body onload='test()'></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * An image with broken gzip content.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("onerror")
    public void imageBrokenGzip() throws Exception {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair(CONTENT_ENCODING, "gzip"));
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("testfiles/tiny-png.img")) {
            getMockWebConnection().setResponse(new URL(URL_FIRST, "img.png"), is.readAllBytes(),
                    200, "OK", MimeType.IMAGE_PNG, headers);
        }

        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "</script></head>\n"
                + "<body>\n"
                + "<img src='img.png' onload='log(\"onload\")' onerror='log(\"onerror\")'>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }
}
