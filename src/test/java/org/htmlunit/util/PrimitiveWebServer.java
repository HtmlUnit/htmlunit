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

import java.io.CharArrayWriter;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.apache.commons.io.IOUtils;
import org.htmlunit.HttpHeader;
import org.htmlunit.WebServerTestCase;
import org.htmlunit.WebTestCase;

/**
 * A very simple implementation of a Web Server.
 * This covers some cases which are not possible with Jetty.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class PrimitiveWebServer implements Closeable {

    private final int port_;
    private final String firstResponse_;
    private final String secondResponse_;
    private final String otherResponse_;
    private ServerSocket server_;
    private Charset charset_ = StandardCharsets.ISO_8859_1;
    private final List<String> requests_ = Collections.synchronizedList(new ArrayList<>());

    /**
     * Constructs a new SimpleWebServer.
     *
     * @param charset the charset
     * @param firstResponse the first response, must contain the full response (to start with "HTTP/1.1 200 OK")
     * @param otherResponse the subsequent response, must contain the full response (to start with "HTTP/1.1 200 OK")
     * @throws Exception in case of error
     */
    public PrimitiveWebServer(final Charset charset, final String firstResponse, final String otherResponse)
            throws Exception {
        this(charset, firstResponse, null, otherResponse);
    }

    /**
     * Constructs a new SimpleWebServer.
     *
     * @param charset the charset
     * @param firstResponse the first response, must contain the full response (to start with "HTTP/1.1 200 OK")
     * @param secondResponse the second response, must contain the full response (to start with "HTTP/1.1 200 OK") or null if not used
     * @param otherResponse the subsequent response, must contain the full response (to start with "HTTP/1.1 200 OK")
     * @throws Exception in case of error
     */
    public PrimitiveWebServer(final Charset charset, final String firstResponse, final String secondResponse, final String otherResponse)
            throws Exception {
        this(WebTestCase.PORT_PRIMITIVE_SERVER, charset, firstResponse, secondResponse, otherResponse);
    }

    /**
     * Constructs a new SimpleWebServer.
     *
     * @param port the port
     * @param charset the charset
     * @param firstResponse the first response, must contain the full response (to start with "HTTP/1.1 200 OK")
     * @param secondResponse the second response, must contain the full response (to start with "HTTP/1.1 200 OK") or null if not used
     * @param otherResponse the subsequent response, must contain the full response (to start with "HTTP/1.1 200 OK")
     * @throws Exception in case of error
     */
    public PrimitiveWebServer(final int port, final Charset charset, final String firstResponse, final String secondResponse, final String otherResponse)
            throws Exception {
        port_ = port;
        firstResponse_ = firstResponse;
        secondResponse_ = secondResponse;
        otherResponse_ = otherResponse;
        if (charset != null) {
            charset_ = charset;
        }

        start();
    }

    /**
     * Starts the server.
     * @throws Exception if an error occurs
     */
    private void start() throws Exception {
        server_ = new ServerSocket();
        server_.setReuseAddress(true);

        final long maxWait = System.currentTimeMillis() + WebServerTestCase.BIND_TIMEOUT;

        while (true) {
            try {
                server_.bind(new InetSocketAddress(port_));
                break;
            }
            catch (final BindException e) {
                if (System.currentTimeMillis() > maxWait) {
                    throw (BindException) new BindException("Port " + port_ + " is already in use").initCause(e);
                }
                Thread.sleep(200);
            }
        }

        new Thread(() -> {
            int responseCount = 0;
            try {
                while (true) {
                    try (final Socket socket = server_.accept()) {
                        final InputStream in = socket.getInputStream();
                        final CharArrayWriter writer = new CharArrayWriter();

                        String requestString = writer.toString();
                        int i;

                        while ((i = in.read()) != -1) {
                            writer.append((char) i);
                            requestString = writer.toString();

                            if (i == '\n' && requestString.endsWith("\r\n\r\n")) {
                                break;
                            }
                        }
                        final int contentLengthPos = requestString.toLowerCase(Locale.ROOT)
                                                                .indexOf(HttpHeader.CONTENT_LENGTH_LC);
                        if (contentLengthPos > -1) {
                            final int endPos = requestString.indexOf('\n', contentLengthPos + 16);
                            final String toParse = requestString.substring(contentLengthPos + 16, endPos);
                            final int contentLength = Integer.parseInt(toParse.trim());

                            if (contentLength > 0) {
                                final byte[] charArray = new byte[contentLength];
                                IOUtils.readFully(in, charArray);
                                requestString += new String(charArray, StandardCharsets.UTF_8);
                            }
                        }

                        final String response;
                        if (requestString.isEmpty()
                                || requestString.contains("/favicon.ico")) {
                            response = "HTTP/1.1 404 Not Found\r\n"
                                    + "Content-Length: 0\r\n"
                                    + "Connection: close\r\n"
                                    + "\r\n";
                        }
                        else {
                            requests_.add(requestString);
                            if (responseCount == 0 || otherResponse_ == null) {
                                response = firstResponse_;
                            }
                            else if (responseCount == 1 && secondResponse_ != null) {
                                response = secondResponse_;
                            }
                            else {
                                response = otherResponse_;
                            }
                            responseCount++;
                        }

                        final OutputStream out = socket.getOutputStream();
                        final int headPos = response.indexOf("\r\n\r\n");
                        out.write(response.substring(0, headPos + 4).getBytes(StandardCharsets.US_ASCII));
                        out.write(response.substring(headPos + 4).getBytes(charset_));
                        out.flush();
                    }
                }
            }
            catch (final SocketException e) {
                // ignore
            }
            catch (final Exception e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    /**
     * Stops the server.
     * @throws IOException if an error occurs
     */
    @Override
    public void close() throws IOException {
        server_.close();
    }

    /**
     * Returns the saved requests.
     * @return the requests
     */
    public List<String> getRequests() {
        return requests_;
    }

    /**
     * Returns the port.
     * @return the port
     */
    public int getPort() {
        return port_;
    }

    /**
     * Clears all requests.
     */
    public void clearRequests() {
        requests_.clear();
    }
}
