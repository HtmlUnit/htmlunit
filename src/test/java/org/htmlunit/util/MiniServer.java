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

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.BindException;
import java.net.MalformedURLException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.URL;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.htmlunit.HttpMethod;
import org.htmlunit.MockWebConnection;
import org.htmlunit.MockWebConnection.RawResponseData;
import org.htmlunit.WebRequest;
import org.htmlunit.WebServerTestCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mini server simulating some not standard behaviors.
 *
 * @author Marc Guillemot
 * @author Frank Danek
 * @author Ronald Brill
 * @author Sven Strickroth
 */
public class MiniServer extends Thread implements Closeable {
    private static final Logger LOG = LoggerFactory.getLogger(MiniServer.class);

    private final int port_;
    private volatile boolean shutdown_ = false;
    /** Released when the listener is ready (or failed to start). */
    private final CountDownLatch started_ = new CountDownLatch(1);
    private final MockWebConnection mockWebConnection_;
    private volatile ServerSocket serverSocket_;
    private String lastRequest_;

    private static final Set<URL> DROP_REQUESTS = new HashSet<>();
    private static final Set<URL> DROP_GET_REQUESTS = new HashSet<>();

    /**
     * Resets the drop and drop-get request counters.
     */
    public static void resetDropRequests() {
        DROP_REQUESTS.clear();
        DROP_GET_REQUESTS.clear();
    }

    /**
     * Add the given url to the list of drop requests.
     * @param url to url to add
     */
    public static void configureDropRequest(final URL url) {
        DROP_REQUESTS.add(url);
    }

    /**
     * Add the given url to the list of drop-get requests.
     * @param url to url to add
     */
    public static void configureDropGetRequest(final URL url) {
        DROP_GET_REQUESTS.add(url);
    }

    /**
     * Ctor.
     * @param port the port to listen on
     * @param mockWebConnection the {@link MockWebConnection} to get the responses from
     */
    public MiniServer(final int port, final MockWebConnection mockWebConnection) {
        port_ = port;
        mockWebConnection_ = mockWebConnection;
        setDaemon(true);
    }

    @Override
    public void run() {
        try {
            final long maxWait = System.currentTimeMillis() + WebServerTestCase.BIND_TIMEOUT;
            while (true) {
                try {
                    serverSocket_ = new ServerSocket(port_);
                    break;
                }
                catch (final BindException e) {
                    if (System.currentTimeMillis() > maxWait) {
                        throw (BindException) new BindException("Port " + port_ + " is already in use").initCause(e);
                    }
                    try {
                        Thread.sleep(200);
                    }
                    catch (final InterruptedException ex) {
                        LOG.error(ex.getMessage(), ex);
                    }
                }
            }

            started_.countDown();
            LOG.info("Starting listening on port " + port_);
            while (!shutdown_) {
                try (Socket s = serverSocket_.accept()) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()))) {

                        final CharBuffer cb = CharBuffer.allocate(5000);
                        br.read(cb);
                        cb.flip();
                        final String in = cb.toString();
                        cb.rewind();

                        RawResponseData responseData = null;
                        final WebRequest request = parseRequest(in);

                        // try to get the data to count the request
                        try {
                            if (request != null) {
                                responseData = mockWebConnection_.getRawResponse(request);
                            }
                        }
                        catch (final IllegalStateException e) {
                            LOG.error(e.getMessage(), e);
                        }

                        if (request == null
                                || (DROP_REQUESTS.contains(request.getUrl())
                                        || (request.getHttpMethod() == HttpMethod.GET
                                                && DROP_GET_REQUESTS.contains(request.getUrl())))) {
                            responseData = null;
                        }

                        if (responseData == null) {
                            LOG.info("Closing impolitely in & output streams");
                            s.getOutputStream().close();
                        }
                        else if (responseData.getByteContent() != null) {
                            try (OutputStream os = s.getOutputStream()) {
                                os.write(("HTTP/1.0 " + responseData.getStatusCode() + " "
                                        + responseData.getStatusMessage())
                                        .getBytes(StandardCharsets.US_ASCII));
                                os.write("\n".getBytes(StandardCharsets.US_ASCII));
                                for (final NameValuePair header : responseData.getHeaders()) {
                                    os.write((header.getName() + ": "
                                                + header.getValue()).getBytes(StandardCharsets.US_ASCII));
                                    os.write("\n".getBytes(StandardCharsets.US_ASCII));
                                }
                                os.write("\n".getBytes(StandardCharsets.US_ASCII));
                                os.write(responseData.getByteContent(), 0, responseData.getByteContent().length);
                                // bytes and no content length - don't attach anything
                                os.flush();
                            }
                        }
                        else {
                            try (PrintWriter pw = new PrintWriter(s.getOutputStream())) {
                                pw.println("HTTP/1.0 " + responseData.getStatusCode() + " "
                                        + responseData.getStatusMessage());
                                for (final NameValuePair header : responseData.getHeaders()) {
                                    pw.println(header.getName() + ": " + header.getValue());
                                }
                                pw.println();
                                pw.println(responseData.getStringContent());
                                pw.println();
                                pw.flush();
                            }
                        }
                    }
                }
            }
        }
        catch (final SocketException e) {
            if (!shutdown_) {
                LOG.error(e.getMessage(), e);
            }
        }
        catch (final IOException e) {
            LOG.error(e.getMessage(), e);
        }
        finally {
            // don't block start() if the listener failed
            started_.countDown();
            LOG.info("Finished listening on port " + port_);
        }
    }

    private WebRequest parseRequest(final String request) {
        final int firstSpace = request.indexOf(' ');
        final int secondSpace = request.indexOf(' ', firstSpace + 1);

        HttpMethod submitMethod = HttpMethod.GET;
        final String methodText = request.substring(0, firstSpace);
        if ("OPTIONS".equalsIgnoreCase(methodText)) {
            submitMethod = HttpMethod.OPTIONS;
        }
        else if ("POST".equalsIgnoreCase(methodText)) {
            submitMethod = HttpMethod.POST;
        }

        final String requestedPath = request.substring(firstSpace + 1, secondSpace);
        if ("/favicon.ico".equals(requestedPath)) {
            LOG.debug("Skipping /favicon.ico");
            return null;
        }
        try {
            final URL url = new URL("http://localhost:" + port_ + requestedPath);
            lastRequest_ = request;
            return new WebRequest(url, submitMethod);
        }
        catch (final MalformedURLException e) {
            LOG.error(e.getMessage(), e);
            return null;
        }
    }

    /**
     * @return the last received request
     */
    public String getLastRequest() {
        return lastRequest_;
    }

    /**
     * ShutDown this server.
     * @throws InterruptedException in case of error
     * @throws IOException in case of error
     */
    @Override
    public void close() throws IOException {
        shutdown_ = true;
        if (serverSocket_ != null) {
            serverSocket_.close();
        }
        interrupt();
        try {
            join(5000);
        }
        catch (final InterruptedException e) {
            throw new IOException("MoniServer join() failed", e);
        }
    }

    @Override
    public synchronized void start() {
        super.start();

        // wait until the listener on the port has been started to be sure
        // that the main thread doesn't perform the first request before the listener is ready
        // (no fixed sleep, this is used by many tests)
        try {
            started_.await(1, TimeUnit.SECONDS);
        }
        catch (final InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
