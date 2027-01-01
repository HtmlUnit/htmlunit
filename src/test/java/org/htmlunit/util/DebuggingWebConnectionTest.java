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

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_16LE;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.htmlunit.CollectingAlertHandler;
import org.htmlunit.MockWebConnection;
import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link DebuggingWebConnection}.
 *
 * @author Marc Guillemot
 * @author Ronald Brill
 */
public class DebuggingWebConnectionTest extends SimpleWebTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void nameValueListToJsMap() throws Exception {
        assertEquals("{}", DebuggingWebConnection.nameValueListToJsMap(null));
        assertEquals("{}", DebuggingWebConnection.nameValueListToJsMap(Collections.emptyList()));

        List<NameValuePair> list = Collections.singletonList(new NameValuePair("name", "value"));
        assertEquals("{'name': 'value'}", DebuggingWebConnection.nameValueListToJsMap(list));

        list = Collections.singletonList(new NameValuePair("na me", "value"));
        assertEquals("{'na me': 'value'}", DebuggingWebConnection.nameValueListToJsMap(list));

        list = new ArrayList<>();
        list.add(new NameValuePair("na me", "value1"));
        list.add(new NameValuePair("key", "value 2"));
        list.add(new NameValuePair("key 2", "value 3"));
        list.add(new NameValuePair("key 4", "with ' quote")); // can it really happen in header?
        final String expected = "{'na me': 'value1', 'key': 'value 2', 'key 2': 'value 3', 'key 4': 'with \\' quote'}";
        assertEquals(expected, DebuggingWebConnection.nameValueListToJsMap(list));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void escapeJSString() throws Exception {
        assertEquals("", DebuggingWebConnection.escapeJSString(""));
        assertEquals("hello", DebuggingWebConnection.escapeJSString("hello"));
        assertEquals("I\\'m here", DebuggingWebConnection.escapeJSString("I'm here"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void chooseExtension() throws Exception {
        assertEquals(".html", DebuggingWebConnection.chooseExtension(MimeType.TEXT_HTML));

        assertEquals(".js", DebuggingWebConnection.chooseExtension("text/javascript"));

        assertEquals(".css", DebuggingWebConnection.chooseExtension(MimeType.TEXT_CSS));

        assertEquals(".xml", DebuggingWebConnection.chooseExtension(MimeType.TEXT_XML));

        assertEquals(".txt", DebuggingWebConnection.chooseExtension(MimeType.TEXT_PLAIN));
    }

    /**
     * The report folder is created inside the shared temp directory; the saved responses
     * (and the request parameters) have to be readable for the owner only.
     * @throws Exception if the test fails
     */
    @Test
    public void reportFolderAccess() throws Exception {
        final MockWebConnection mockConnection = new MockWebConnection();
        mockConnection.setResponse(URL_FIRST, "<html></html>");

        final String dirName = "test-" + getClass().getSimpleName() + "-access";
        try (DebuggingWebConnection dwc = new DebuggingWebConnection(mockConnection, dirName)) {
            final Path reportFolder = dwc.getReportFolder().toPath();
            if (reportFolder.getFileSystem().supportedFileAttributeViews().contains("posix")) {
                assertEquals("rwx------",
                        PosixFilePermissions.toString(Files.getPosixFilePermissions(reportFolder)));
            }

            FileUtils.deleteDirectory(dwc.getReportFolder());
        }
    }

    /**
     * Ensures that Content-Encoding headers are removed when JavaScript is uncompressed.
     * (was causing java.io.IOException: Not in GZIP format).
     * @throws Exception if the test fails
     */
    @Test
    public void gzip() throws Exception {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOutputStream = new GZIPOutputStream(baos)) {
            IOUtils.write("alert(1)", gzipOutputStream, UTF_8);
        }

        final MockWebConnection mockConnection = new MockWebConnection();
        final List<NameValuePair> responseHeaders = Arrays.asList(
            new NameValuePair("Content-Encoding", "gzip"));
        mockConnection.setResponse(URL_FIRST, baos.toByteArray(), 200, "OK", MimeType.TEXT_JAVASCRIPT,
            responseHeaders);

        final String dirName = "test-" + getClass().getSimpleName();
        try (DebuggingWebConnection dwc = new DebuggingWebConnection(mockConnection, dirName)) {

            final WebRequest request = new WebRequest(URL_FIRST);
            final WebResponse response = dwc.getResponse(request); // was throwing here
            assertNull(response.getResponseHeaderValue("Content-Encoding"));

            FileUtils.deleteDirectory(dwc.getReportFolder());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void uncompressNotAsciiUtf8() throws Exception {
        uncompressNotAscii("\u00e4\u20ac\u0416", "text/javascript; charset=UTF-8", UTF_8);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void uncompressNotAsciiLatin1() throws Exception {
        uncompressNotAscii("\u00e4\u00f6", "text/javascript; charset=ISO-8859-1", ISO_8859_1);
    }

    /**
     * Without a charset the script has the same one as the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void uncompressNotAsciiNoCharset() throws Exception {
        uncompressNotAscii("\u00e4\u20ac\u0416", "text/javascript", UTF_8);
    }

    /**
     * The byte order mark is more important than the header.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void uncompressNotAsciiByteOrderMark() throws Exception {
        uncompressNotAscii("\u00e4\u20ac\u0416", "text/javascript; charset=ISO-8859-1", UTF_16LE);
    }

    /**
     * Runs an external script using the {@link DebuggingWebConnection}.
     *
     * @param text the text to be part of the script
     * @param contentType the content type of the script
     * @param charset the charset used to encode the script; UTF_16LE adds a byte order mark also
     * @throws Exception if the test fails
     */
    private void uncompressNotAscii(final String text, final String contentType, final Charset charset)
            throws Exception {
        final String script = (charset == UTF_16LE ? "\uFEFF" : "") + "function t(){return '" + text + "'}alert(t());";

        final MockWebConnection mockConnection = new MockWebConnection();
        mockConnection.setResponse(URL_FIRST,
                "<html><head><script src='" + URL_SECOND + "'></script></head><body></body></html>",
                MimeType.TEXT_HTML + "; charset=UTF-8", UTF_8);
        mockConnection.setResponse(URL_SECOND, script.getBytes(charset), 200, "OK", contentType,
                Collections.emptyList());

        final WebClient webClient = getWebClient();
        final List<String> alerts = new ArrayList<>();
        webClient.setAlertHandler(new CollectingAlertHandler(alerts));

        final String dirName = "test-" + getClass().getSimpleName() + "-charset";
        try (DebuggingWebConnection dwc = new DebuggingWebConnection(mockConnection, dirName)) {
            webClient.setWebConnection(dwc);
            webClient.getPage(URL_FIRST);
            assertEquals(Collections.singletonList(text), alerts);

            FileUtils.deleteDirectory(dwc.getReportFolder());
        }
    }
}
