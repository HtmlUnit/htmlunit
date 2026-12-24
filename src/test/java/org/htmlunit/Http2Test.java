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

import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPOutputStream;

import org.apache.commons.io.IOUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.htmlunit.util.KeyDataPair;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.servlet.Servlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Tests for the HTTP/2 support. The test server supports HTTP/2 and HTTP/1.1 for https (negotiated
 * by ALPN, port {@link #PORT2}) and HTTP/1.1 for http (port {@link #PORT}). Like the browsers, HtmlUnit
 * uses HTTP/2 for https if the server supports it; plain http is always HTTP/1.1 (no h2c).
 *
 * @author Ronald Brill
 */
public class Http2Test extends WebServerTestCase {

    private static final String HTTPS_URL = "https://localhost:" + PORT2 + "/";

    /**
     * Starts the server.
     * @throws Exception if the server does not start
     */
    @BeforeEach
    public void startServer() throws Exception {
        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/headers", HeadersServlet.class);
        servlets.put("/post", PostServlet.class);
        servlets.put("/cookie", CookieServlet.class);
        servlets.put("/redirect", RedirectServlet.class);
        servlets.put("/big", BigServlet.class);
        servlets.put("/gzip", GzipServlet.class);
        servlets.put("/auth", AuthServlet.class);
        servlets.put("/port", PortServlet.class);
        servlets.put("/slow", SlowServlet.class);
        servlets.put("/chunks", ChunksServlet.class);
        startWebServer("./", servlets);

        getWebClient().getOptions().setUseInsecureSSL(true);
    }

    @Override
    public SSLVariant getSSLVariant() {
        return SSLVariant.INSECURE_HTTP2;
    }

    /**
     * Https uses HTTP/2 if the server supports it.
     * @throws Exception if the test fails
     */
    @Test
    public void protocolHttps() throws Exception {
        assertEquals("HTTP/2.0", getLines(HTTPS_URL + "headers").get(0));
    }

    /**
     * Plain http uses HTTP/1.1; there is no upgrade to HTTP/2 (h2c).
     * @throws Exception if the test fails
     */
    @Test
    public void protocolHttp() throws Exception {
        assertEquals("HTTP/1.1", getLines(URL_FIRST + "headers").get(0));
    }

    /**
     * The request headers of HTTP/2 have the same order as the headers of HTTP/1.1; only the
     * connection specific headers are missing (the 'Host' header is the ':authority' pseudo header).
     * @throws Exception if the test fails
     */
    @Test
    public void headerOrder() throws Exception {
        final List<String> http11 = getHeaderNames(URL_FIRST + "headers");
        final List<String> http2 = getHeaderNames(HTTPS_URL + "headers");

        assertTrue(http11.toString(), http11.contains("connection"));
        assertFalse(http2.toString(), http2.contains("connection"));

        http11.remove("connection");
        http11.remove("host");
        http2.remove("host");
        assertEquals(http11, http2);
    }

    /**
     * The request headers of HTTP/2 have the values of the HTTP/1.1 headers.
     * @throws Exception if the test fails
     */
    @Test
    public void headerValues() throws Exception {
        final List<String> http11 = getLines(URL_FIRST + "headers");
        final List<String> http2 = getLines(HTTPS_URL + "headers");

        final List<String> http11Headers = new ArrayList<>();
        for (final String line : http11.subList(1, http11.size())) {
            final String lower = line.toLowerCase(Locale.ROOT);
            if (!lower.startsWith("connection:") && !lower.startsWith("host:")) {
                http11Headers.add(lower);
            }
        }
        final List<String> http2Headers = new ArrayList<>();
        for (final String line : http2.subList(1, http2.size())) {
            final String lower = line.toLowerCase(Locale.ROOT);
            if (!lower.startsWith("host:")) {
                http2Headers.add(lower);
            }
        }
        assertEquals(http11Headers, http2Headers);
    }

    /**
     * The request headers of a HTTP/2 request contain no connection specific headers.
     * @throws Exception if the test fails
     */
    @Test
    public void noConnectionSpecificHeaders() throws Exception {
        final List<String> names = getHeaderNames(HTTPS_URL + "headers");
        assertFalse(names.toString(), names.contains("connection"));
        assertFalse(names.toString(), names.contains("keep-alive"));
        assertFalse(names.toString(), names.contains("proxy-connection"));
        assertFalse(names.toString(), names.contains("transfer-encoding"));
        assertFalse(names.toString(), names.contains("upgrade"));
    }

    /**
     * Connection specific headers set as additional headers are not sent using HTTP/2.
     * @throws Exception if the test fails
     */
    @Test
    public void connectionSpecificAdditionalHeaders() throws Exception {
        final WebRequest request = new WebRequest(new URL(HTTPS_URL + "headers"));
        request.setAdditionalHeader("Connection", "close");
        request.setAdditionalHeader("Keep-Alive", "timeout=5");
        request.setAdditionalHeader("X-Custom", "custom");

        final List<String> lines = getLines(request);
        assertEquals("HTTP/2.0", lines.get(0));
        final List<String> names = getHeaderNames(lines);
        assertFalse(names.toString(), names.contains("connection"));
        assertFalse(names.toString(), names.contains("keep-alive"));
        assertTrue(names.toString(), names.contains("x-custom"));
    }

    /**
     * Connection specific headers set as additional headers are sent using HTTP/1.1.
     * @throws Exception if the test fails
     */
    @Test
    public void connectionSpecificAdditionalHeadersHttp11() throws Exception {
        final WebRequest request = new WebRequest(new URL(URL_FIRST + "headers"));
        request.setAdditionalHeader("Connection", "close");
        request.setAdditionalHeader("X-Custom", "custom");

        final List<String> lines = getLines(request);
        assertEquals("HTTP/1.1", lines.get(0));
        assertTrue(lines.toString(), lines.contains("Connection: close"));
        assertTrue(lines.toString(), lines.contains("X-Custom: custom"));
    }

    /**
     * HTTP/2 has no reason phrase.
     * @throws Exception if the test fails
     */
    @Test
    public void statusMessage() throws Exception {
        final WebResponse http2 = getWebClient().getPage(HTTPS_URL + "headers").getWebResponse();
        assertEquals(200, http2.getStatusCode());
        assertEquals("", http2.getStatusMessage());

        final WebResponse http11 = getWebClient().getPage(URL_FIRST + "headers").getWebResponse();
        assertEquals(200, http11.getStatusCode());
        assertEquals("OK", http11.getStatusMessage());
    }

    /**
     * The names of the HTTP/2 response headers are in lower case; the access is case-insensitive.
     * @throws Exception if the test fails
     */
    @Test
    public void responseHeaders() throws Exception {
        final WebResponse response = getWebClient().getPage(HTTPS_URL + "headers").getWebResponse();
        assertEquals("text/plain;charset=utf-8",
                response.getResponseHeaderValue(HttpHeader.CONTENT_TYPE).toLowerCase(Locale.ROOT));
        assertEquals("text/plain;charset=utf-8",
                response.getResponseHeaderValue("content-type").toLowerCase(Locale.ROOT));
    }

    /**
     * A form post (url encoded) using HTTP/2.
     * @throws Exception if the test fails
     */
    @Test
    public void postUrlEncoded() throws Exception {
        final WebRequest request = new WebRequest(new URL(HTTPS_URL + "post"), HttpMethod.POST);
        request.setRequestParameters(List.of(new NameValuePair("name", "välue"),
                new NameValuePair("other", "a&b")));
        request.setCharset(UTF_8);

        final List<String> lines = getLines(request);
        assertEquals("HTTP/2.0", lines.get(0));
        assertEquals(FormEncodingType.URL_ENCODED.getName(), lines.get(1));
        assertEquals("name=v%C3%A4lue&other=a%26b", lines.get(3));
        assertEquals(Integer.toString(lines.get(3).length()), lines.get(2));
    }

    /**
     * A post with a body using HTTP/2; the request has a content-length header like
     * the HTTP/1.1 request.
     * @throws Exception if the test fails
     */
    @Test
    public void postBody() throws Exception {
        final String body = "{\"name\": \"value\"}";

        final WebRequest request = new WebRequest(new URL(HTTPS_URL + "post"), HttpMethod.POST);
        request.setAdditionalHeader(HttpHeader.CONTENT_TYPE, MimeType.APPLICATION_JSON);
        request.setRequestBody(body);

        final List<String> lines = getLines(request);
        assertEquals("HTTP/2.0", lines.get(0));
        assertEquals(MimeType.APPLICATION_JSON, lines.get(1));
        assertEquals(Integer.toString(body.length()), lines.get(2));
        assertEquals(body, lines.get(3));
    }

    /**
     * A multipart post (file upload) using HTTP/2.
     * @throws Exception if the test fails
     */
    @Test
    public void postMultipart() throws Exception {
        final WebRequest request = new WebRequest(new URL(HTTPS_URL + "post"), HttpMethod.POST);
        request.setEncodingType(FormEncodingType.MULTIPART);
        final KeyDataPair file = new KeyDataPair("file", null, "test.txt", MimeType.TEXT_PLAIN, UTF_8);
        file.setData("file content".getBytes(UTF_8));
        request.setRequestParameters(List.of(new NameValuePair("name", "value"), file));

        final List<String> lines = getLines(request);
        assertEquals("HTTP/2.0", lines.get(0));
        assertTrue(lines.get(1), lines.get(1).startsWith("multipart/form-data; boundary="));
        final String content = String.join("\n", lines.subList(3, lines.size()));
        assertTrue(content, content.contains("Content-Disposition: form-data; name=\"name\""));
        assertTrue(content, content.contains("Content-Disposition: form-data; name=\"file\"; filename=\"test.txt\""));
        assertTrue(content, content.contains("file content"));
        assertEquals(Integer.toString(content.length() + 1), lines.get(2));
    }

    /**
     * The cookies are processed for HTTP/2 responses and sent with HTTP/2 requests.
     * @throws Exception if the test fails
     */
    @Test
    public void cookies() throws Exception {
        getWebClient().getPage(HTTPS_URL + "cookie");
        assertEquals("http2", getWebClient().getCookieManager().getCookie("h2cookie").getValue());

        final List<String> lines = getLines(HTTPS_URL + "headers");
        assertTrue(lines.toString(), lines.contains("cookie: h2cookie=http2"));
    }

    /**
     * Redirects with HTTP/2.
     * @throws Exception if the test fails
     */
    @Test
    public void redirect() throws Exception {
        final Page page = getWebClient().getPage(HTTPS_URL + "redirect");
        assertEquals(HTTPS_URL + "headers", page.getUrl().toExternalForm());
        assertEquals("HTTP/2.0", ((TextPage) page).getContent().split("\n")[0]);
    }

    /**
     * A big response using HTTP/2 (more than the flow control window).
     * @throws Exception if the test fails
     */
    @Test
    public void bigContent() throws Exception {
        final WebResponse response = getWebClient().getPage(HTTPS_URL + "big").getWebResponse();
        assertEquals(BigServlet.SIZE, response.getContentAsStream().readAllBytes().length);
    }

    /**
     * A gzip encoded response using HTTP/2.
     * @throws Exception if the test fails
     */
    @Test
    public void gzipContent() throws Exception {
        final TextPage page = getWebClient().getPage(HTTPS_URL + "gzip");
        assertEquals(GzipServlet.CONTENT, page.getContent());
    }

    /**
     * Basic authentication using HTTP/2.
     * @throws Exception if the test fails
     */
    @Test
    public void basicAuthentication() throws Exception {
        ((DefaultCredentialsProvider) getWebClient().getCredentialsProvider())
                .addCredentials("jetty", "jetty".toCharArray());

        final TextPage page = getWebClient().getPage(HTTPS_URL + "auth");
        assertEquals("HTTP/2.0 Basic amV0dHk6amV0dHk=", page.getContent());
    }

    /**
     * Some parallel requests using HTTP/2.
     * @throws Exception if the test fails
     */
    @Test
    public void parallelRequests() throws Exception {
        final List<Thread> threads = new ArrayList<>();
        final List<String> results = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < 10; i++) {
            final Thread thread = new Thread(() -> {
                try {
                    results.add(getLines(HTTPS_URL + "headers").get(0));
                }
                catch (final Exception e) {
                    results.add(e.toString());
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (final Thread thread : threads) {
            thread.join();
        }
        assertEquals(Collections.nCopies(10, "HTTP/2.0"), results);
    }

    /**
     * Sequential HTTP/2 requests reuse the connection.
     * @throws Exception if the test fails
     */
    @Test
    public void connectionReuse() throws Exception {
        final String port = getLines(HTTPS_URL + "port").get(0);
        assertEquals(port, getLines(HTTPS_URL + "port").get(0));
        assertEquals(port, getLines(HTTPS_URL + "port").get(0));
    }

    /**
     * An aborted download must not affect the other running requests. This uses a POST
     * request because a GET request is sent again if the connection is closed.
     * @throws Exception if the test fails
     */
    @Test
    public void abortedDownload() throws Exception {
        final WebClient webClient = getWebClient();
        webClient.setWebConnection(new HttpWebConnection(webClient) {
            @Override
            protected DownloadedContent downloadResponseBody(final ClassicHttpResponse httpResponse)
                    throws IOException {
                if (httpResponse.getFirstHeader(HttpHeader.CONTENT_TYPE).getValue()
                        .startsWith(MimeType.APPLICATION_OCTET_STREAM)) {
                    assertEquals(0, httpResponse.getEntity().getContent().read());
                    throw new IOException("download aborted");
                }
                return super.downloadResponseBody(httpResponse);
            }
        });

        // establish the connection
        getLines(HTTPS_URL + "port");

        final AtomicReference<String> result = new AtomicReference<>();
        final Thread thread = startSlowPost(result);
        Thread.sleep(200);

        final IOException e = Assertions.assertThrows(IOException.class, () -> getLines(HTTPS_URL + "big"));
        assertEquals("download aborted", e.getMessage());

        thread.join();
        assertEquals("slow", result.get());
    }

    /**
     * The server does not answer in time; the request opens a new connection.
     * @throws Exception if the test fails
     */
    @Test
    public void timeoutNewConnection() throws Exception {
        assertTimeout(new WebRequest(new URL(HTTPS_URL + "slow"), HttpMethod.POST));
    }

    /**
     * The server does not answer in time; the request reuses a connection.
     * @throws Exception if the test fails
     */
    @Test
    public void timeoutReusedConnection() throws Exception {
        getLines(HTTPS_URL + "port");
        assertTimeout(new WebRequest(new URL(HTTPS_URL + "slow"), HttpMethod.POST));

        // the next request works
        assertEquals("HTTP/2.0", getLines(HTTPS_URL + "headers").get(0));
    }

    /**
     * The server stops sending the content.
     * @throws Exception if the test fails
     */
    @Test
    public void timeoutContent() throws Exception {
        assertTimeout(new WebRequest(new URL(HTTPS_URL + "chunks?wait=1000")));
    }

    /**
     * The timeout is the time without any activity and not the time for the whole request.
     * @throws Exception if the test fails
     */
    @Test
    public void timeoutSlowContent() throws Exception {
        final WebRequest request = new WebRequest(new URL(HTTPS_URL + "chunks?wait=200"));
        request.setTimeout(600);

        final long start = System.currentTimeMillis();
        assertEquals("01234", getLines(request).get(0));
        final long duration = System.currentTimeMillis() - start;
        assertTrue("duration: " + duration, duration > 600);
    }

    /**
     * The timeout of a request must not affect the other running requests.
     * @throws Exception if the test fails
     */
    @Test
    public void timeoutParallelRequest() throws Exception {
        // establish the connection
        getLines(HTTPS_URL + "port");

        final AtomicReference<String> result = new AtomicReference<>();
        final Thread thread = startSlowPost(result);
        Thread.sleep(100);

        assertTimeout(new WebRequest(new URL(HTTPS_URL + "slow"), HttpMethod.POST));

        thread.join();
        assertEquals("slow", result.get());
    }

    private void assertTimeout(final WebRequest request) {
        request.setTimeout(300);

        final long start = System.currentTimeMillis();
        Assertions.assertThrows(SocketTimeoutException.class, () -> getLines(request));
        final long duration = System.currentTimeMillis() - start;
        assertTrue("duration: " + duration, duration >= 300);
    }

    private Thread startSlowPost(final AtomicReference<String> result) {
        final Thread thread = new Thread(() -> {
            try {
                result.set(getLines(new WebRequest(new URL(HTTPS_URL + "slow"), HttpMethod.POST)).get(0));
            }
            catch (final Exception e) {
                result.set(e.toString());
            }
        });
        thread.start();
        return thread;
    }

    private List<String> getLines(final String url) throws Exception {
        return getLines(new WebRequest(new URL(url)));
    }

    private List<String> getLines(final WebRequest request) throws Exception {
        final WebResponse response = getWebClient().loadWebResponse(request);
        assertEquals(200, response.getStatusCode());
        return new ArrayList<>(List.of(response.getContentAsString().split("\n")));
    }

    private List<String> getHeaderNames(final String url) throws Exception {
        return getHeaderNames(getLines(url));
    }

    private static List<String> getHeaderNames(final List<String> lines) {
        final List<String> names = new ArrayList<>();
        for (final String line : lines.subList(1, lines.size())) {
            names.add(line.substring(0, line.indexOf(':')).toLowerCase(Locale.ROOT));
        }
        return names;
    }

    /**
     * Writes the protocol and the request headers (in the received order).
     */
    public static class HeadersServlet extends HttpServlet {
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            response.setContentType(MimeType.TEXT_PLAIN);
            response.setCharacterEncoding(UTF_8.name());
            final Writer writer = response.getWriter();
            writer.write(request.getProtocol());
            for (final String name : Collections.list(request.getHeaderNames())) {
                for (final String value : Collections.list(request.getHeaders(name))) {
                    writer.write("\n" + name + ": " + value);
                }
            }
        }
    }

    /**
     * Writes the protocol, the content type, the content length and the body.
     */
    public static class PostServlet extends HttpServlet {
        @Override
        protected void doPost(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            final String contentLength = request.getHeader(HttpHeader.CONTENT_LENGTH);
            final String body = new String(IOUtils.toByteArray(request.getInputStream()), UTF_8);

            response.setContentType(MimeType.TEXT_PLAIN);
            response.setCharacterEncoding(UTF_8.name());
            final Writer writer = response.getWriter();
            writer.write(request.getProtocol() + "\n" + request.getContentType() + "\n"
                    + contentLength + "\n" + body);
        }
    }

    /**
     * Sets a cookie.
     */
    public static class CookieServlet extends HttpServlet {
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            response.addHeader("Set-Cookie", "h2cookie=http2; Path=/");
            response.setContentType(MimeType.TEXT_PLAIN);
            response.getWriter().write("cookie");
        }
    }

    /**
     * Redirects to /headers.
     */
    public static class RedirectServlet extends HttpServlet {
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            response.sendRedirect("/headers");
        }
    }

    /**
     * Writes a big content.
     */
    public static class BigServlet extends HttpServlet {
        static final int SIZE = 3 * 1024 * 1024 + 17;

        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            response.setContentType(MimeType.APPLICATION_OCTET_STREAM);
            response.setContentLength(SIZE);
            final byte[] content = new byte[SIZE];
            for (int i = 0; i < SIZE; i++) {
                content[i] = (byte) i;
            }
            try (OutputStream out = response.getOutputStream()) {
                out.write(content);
            }
        }
    }

    /**
     * Writes a gzip encoded content.
     */
    public static class GzipServlet extends HttpServlet {
        static final String CONTENT = "gzip encoded content äöü";

        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            response.setContentType(MimeType.TEXT_PLAIN + ";charset=utf-8");
            response.setHeader("Content-Encoding", "gzip");
            try (OutputStream out = new GZIPOutputStream(response.getOutputStream())) {
                out.write(CONTENT.getBytes(UTF_8));
            }
        }
    }

    /**
     * Requires basic authentication.
     */
    public static class AuthServlet extends HttpServlet {
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            final String authorization = request.getHeader("Authorization");
            if (authorization == null) {
                response.setHeader("WWW-Authenticate", "Basic realm=\"h2\"");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            response.setContentType(MimeType.TEXT_PLAIN);
            response.getWriter().write(request.getProtocol() + " " + authorization);
        }
    }

    /**
     * Writes the port of the client (identifies the connection).
     */
    public static class PortServlet extends HttpServlet {
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            response.setContentType(MimeType.TEXT_PLAIN);
            response.getWriter().write(Integer.toString(request.getRemotePort()));
        }
    }

    /**
     * Answers after one second.
     */
    public static class SlowServlet extends HttpServlet {
        @Override
        protected void doPost(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            try {
                Thread.sleep(1000);
            }
            catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            response.setContentType(MimeType.TEXT_PLAIN);
            response.getWriter().write("slow");
        }
    }

    /**
     * Writes five chunks and waits before every chunk.
     */
    public static class ChunksServlet extends HttpServlet {
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            response.setContentType(MimeType.TEXT_PLAIN);
            response.flushBuffer();
            for (int i = 0; i < 5; i++) {
                try {
                    Thread.sleep(Integer.parseInt(request.getParameter("wait")));
                }
                catch (final InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                response.getWriter().write(Integer.toString(i));
                response.flushBuffer();
            }
        }
    }
}
