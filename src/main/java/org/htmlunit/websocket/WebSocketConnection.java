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
package org.htmlunit.websocket;

import static org.htmlunit.BrowserVersionFeatures.HTTP_HEADER_WEBSOCKET_CLIENT_MAX_WINDOW_BITS;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.Base64;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.hc.client5.http.config.TlsConfig;
import org.apache.hc.client5.http.cookie.MalformedCookieException;
import org.apache.hc.core5.concurrent.DefaultThreadFactory;
import org.apache.hc.core5.concurrent.FutureCallback;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.config.Http1Config;
import org.apache.hc.core5.http.impl.io.DefaultHttpResponseParser;
import org.apache.hc.core5.http.impl.io.SessionInputBufferImpl;
import org.apache.hc.core5.http.nio.ssl.TlsStrategy;
import org.apache.hc.core5.http2.HttpVersionPolicy;
import org.apache.hc.core5.io.CloseMode;
import org.apache.hc.core5.reactor.DefaultConnectingIOReactor;
import org.apache.hc.core5.reactor.EventMask;
import org.apache.hc.core5.reactor.IOEventHandler;
import org.apache.hc.core5.reactor.IOReactorConfig;
import org.apache.hc.core5.reactor.IOSession;
import org.apache.hc.core5.reactor.ProtocolIOSession;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.htmlunit.BrowserVersion;
import org.htmlunit.HttpHeader;
import org.htmlunit.WebClient;
import org.htmlunit.WebClientOptions;
import org.htmlunit.http.Cookie;
import org.htmlunit.httpclient.HtmlUnitTlsStrategy;
import org.htmlunit.httpclient.HttpClientConverter;
import org.htmlunit.util.UrlUtils;

/**
 * The client side of a WebSocket connection (RFC 6455), based on the non-blocking I/O and the TLS support
 * of the Apache HttpClient/HttpCore.
 *
 * <p>An instance is used for one connection only and has one thread for the I/O. The {@link Listener} is called by
 * this thread; only a failed connection attempt might be reported by a different one.</p>
 *
 * <p>For internal use only; this is the implementation used by the JavaScript object WebSocket.</p>
 *
 * <p>This does not use the module httpclient5-websocket. Version 5.7 of the module loses messages the server
 * sends together with the response to the handshake, ignores empty messages, and is not able to send a close frame
 * without a status code.</p>
 *
 * @author Ronald Brill
 */
public final class WebSocketConnection {

    private static final Log LOG = LogFactory.getLog(WebSocketConnection.class);

    /** See RFC 6455 section 1.3. */
    private static final String ACCEPT_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
    private static final String PERMESSAGE_DEFLATE = "permessage-deflate";

    private static final int CLOSE_ABNORMAL = 1006;

    /** The empty line at the end of the head: CR LF CR LF. */
    private static final int END_OF_HEAD = 0x0D0A0D0A;
    /** The maximum size of the head of the response, the same as for Chrome. */
    private static final int MAX_RESPONSE_HEAD = 256 * 1024;
    private static final int BUFFER_SIZE = 16 * 1024;

    /** The time to wait for the server during the closing handshake. */
    private static final Timeout CLOSE_TIMEOUT = Timeout.ofSeconds(10);
    /** The time to wait for the data not sent so far when the client is closed. */
    private static final long FLUSH_TIMEOUT_MS = 1000;

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Informed about everything that happens to the connection. The last call is
     * {@link #onClose(int, String)} or {@link #onError(Throwable)}.
     */
    public interface Listener {
        /**
         * The connection is established.
         *
         * @param protocol the sub-protocol selected by the server or an empty string
         * @param extensions the extensions selected by the server or an empty string
         */
        void onOpen(String protocol, String extensions);

        /**
         * There is a text message from the server.
         *
         * @param message the message
         */
        void onText(String message);

        /**
         * There is a binary message from the server.
         *
         * @param message the message
         */
        void onBinary(byte[] message);

        /**
         * The connection is closed.
         *
         * @param statusCode the status code sent by the server, 1005 if there was none,
         *        or 1006 if the connection was lost
         * @param reason the reason sent by the server or an empty string
         */
        void onClose(int statusCode, String reason);

        /**
         * The connection attempt failed or the server violated the protocol.
         *
         * @param cause the cause
         */
        void onError(Throwable cause);
    }

    /** The states of the connection. */
    private enum State {
        /** The handshake is not finished. */
        CONNECTING,
        /** The messages can be sent and received. */
        OPEN,
        /** We have sent a close frame. */
        CLOSING,
        /** The listener is already informed (or the client is closed). */
        ENDED
    }

    private final WebClient webClient_;
    private final Listener listener_;

    private final Timeout connectTimeout_;
    private final InetAddress localAddress_;
    private final int maxTextMessageSize_;
    private final int maxBinaryMessageSize_;
    private final TlsStrategy tlsStrategy_;

    private final DefaultConnectingIOReactor ioReactor_;

    /** Guards everything below. */
    private final Object lock_ = new Object();
    private State state_ = State.CONNECTING;
    private IOSession session_;
    private final Deque<ByteBuffer> outgoing_ = new ArrayDeque<>();
    /** The last thing to do after all the outgoing data is written. */
    private Runnable afterFlush_;

    /**
     * Ctor.
     *
     * @param webClient the {@link WebClient}
     * @param listener the {@link Listener}
     */
    public WebSocketConnection(final WebClient webClient, final Listener listener) {
        webClient_ = webClient;
        listener_ = listener;

        final WebClientOptions options = webClient.getOptions();
        connectTimeout_ = options.getTimeout() > 0 ? Timeout.ofMilliseconds(options.getTimeout()) : Timeout.DISABLED;
        localAddress_ = options.getLocalAddress();
        maxTextMessageSize_ = options.getWebSocketMaxTextMessageSize();
        maxBinaryMessageSize_ = options.getWebSocketMaxBinaryMessageSize();
        tlsStrategy_ = HtmlUnitTlsStrategy.build(options);

        final IOReactorConfig config = IOReactorConfig.custom()
                .setIoThreadCount(1)
                .setSoTimeout(connectTimeout_)
                .build();
        ioReactor_ = new DefaultConnectingIOReactor(
                (session, attachment) -> createHandler(session, (Handshake) attachment),
                config, new DefaultThreadFactory("htmlunit-websocket", true), null,
                e -> LOG.error("WebSocket I/O error", e), null, null);
    }

    /**
     * Starts to connect to the server; this does not wait for the connection.
     *
     * @param url the url (ws or wss)
     * @param protocols the sub-protocols to offer, may be empty
     * @param origin the serialized origin of the page
     */
    public void connect(final URI url, final List<String> protocols, final String origin) {
        final Handshake handshake = new Handshake(url, protocols, origin);
        ioReactor_.start();

        // the name lookup blocks the calling thread;
        // HttpHost decodes the punycode names, the lookup requires the encoded one
        webClient_.getExecutor().execute(() -> {
            try {
                connect(handshake, InetAddress.getAllByName(handshake.url_.getHost()), 0);
            }
            catch (final Exception e) {
                connectFailed(e);
            }
        });
    }

    /**
     * Connects to one of the addresses, the next one is tried if this fails.
     *
     * @param handshake the handshake
     * @param addresses the addresses of the host
     * @param index the index of the address to use
     */
    private void connect(final Handshake handshake, final InetAddress[] addresses, final int index) {
        ioReactor_.connect(handshake.target_,
                new InetSocketAddress(addresses[index], handshake.target_.getPort()),
                localAddress_ == null ? null : new InetSocketAddress(localAddress_, 0),
                connectTimeout_, handshake,
                new FutureCallback<IOSession>() {
                    @Override
                    public void completed(final IOSession session) {
                        // the handler is informed also
                    }

                    @Override
                    public void failed(final Exception e) {
                        if (index + 1 < addresses.length && !isEnded()) {
                            try {
                                connect(handshake, addresses, index + 1);
                                return;
                            }
                            catch (final RuntimeException ex) {
                                // already shut down
                                e.addSuppressed(ex);
                            }
                        }
                        connectFailed(e);
                    }

                    @Override
                    public void cancelled() {
                        connectFailed(new IOException("Connection attempt cancelled."));
                    }
                });
    }

    /**
     * Creates the handler for the connection and starts TLS if required.
     *
     * @param session the new session
     * @param handshake the handshake
     * @return the handler
     */
    private IOHandler createHandler(final ProtocolIOSession session, final Handshake handshake) {
        if (handshake.secure_) {
            tlsStrategy_.upgrade(session, handshake.target_,
                    // the browsers never use HTTP/2 for this
                    TlsConfig.custom().setVersionPolicy(HttpVersionPolicy.FORCE_HTTP_1).build(),
                    connectTimeout_, null);
        }
        return new IOHandler(handshake);
    }

    /**
     * Sends a text message; this does not wait until the data has left.
     *
     * @param message the message
     * @return {@code false} if the connection is not (or no longer) open
     */
    public boolean send(final String message) {
        return send(WebSocketMessageReader.TEXT, message.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Sends a binary message; this does not wait until the data has left.
     *
     * @param message the message
     * @return {@code false} if the connection is not (or no longer) open
     */
    public boolean send(final byte[] message) {
        return send(WebSocketMessageReader.BINARY, message);
    }

    /**
     * Sends a frame if the connection is open.
     *
     * @param opcode the opcode
     * @param payload the payload
     * @return {@code false} if the connection is not open
     */
    private boolean send(final int opcode, final byte[] payload) {
        final ByteBuffer frame = createFrame(opcode, payload);
        synchronized (lock_) {
            if (state_ != State.OPEN) {
                return false;
            }
            write(frame);
            return true;
        }
    }

    /**
     * Adds the data to the outgoing data; has to be called with the lock held.
     *
     * @param data the data
     */
    private void write(final ByteBuffer data) {
        outgoing_.add(data);
        session_.setEvent(EventMask.WRITE);
    }

    /**
     * Creates a frame. Messages are never fragmented and never compressed, both is optional.
     *
     * @param opcode the opcode
     * @param payload the payload
     * @return the frame, ready to be written
     */
    static ByteBuffer createFrame(final int opcode, final byte... payload) {
        final int length = payload.length;
        final ByteBuffer frame = ByteBuffer.allocate(14 + length);
        frame.put((byte) (0x80 | opcode));

        // the frames sent by a client are always masked
        if (length < 126) {
            frame.put((byte) (0x80 | length));
        }
        else if (length <= 0xFFFF) {
            frame.put((byte) (0x80 | 126));
            frame.putShort((short) length);
        }
        else {
            frame.put((byte) (0x80 | 127));
            frame.putLong(length);
        }

        final byte[] mask = new byte[4];
        RANDOM.nextBytes(mask);
        frame.put(mask);

        for (int i = 0; i < length; i++) {
            frame.put((byte) (payload[i] ^ mask[i & 3]));
        }
        return frame.flip();
    }

    /**
     * Starts the closing handshake; does nothing if the connection is not open.
     *
     * @param statusCode the status code, 1005 for a close frame without a status code
     * @param reason the reason, may be empty
     */
    public void close(final int statusCode, final String reason) {
        synchronized (lock_) {
            if (state_ == State.OPEN) {
                state_ = State.CLOSING;
                session_.setSocketTimeout(CLOSE_TIMEOUT);
                write(createCloseFrame(statusCode, reason));
            }
        }
    }

    /**
     * Creates a close frame.
     *
     * @param statusCode the status code or {@link WebSocketMessageReader#NO_STATUS_CODE}
     * @param reason the reason, may be empty
     * @return the frame, ready to be written
     */
    private static ByteBuffer createCloseFrame(final int statusCode, final String reason) {
        final ByteArrayOutputStream payload = new ByteArrayOutputStream();
        if (statusCode != WebSocketMessageReader.NO_STATUS_CODE) {
            payload.write(statusCode >> 8);
            payload.write(statusCode);
            payload.writeBytes(reason.getBytes(StandardCharsets.UTF_8));
        }
        return createFrame(WebSocketMessageReader.CLOSE, payload.toByteArray());
    }

    /**
     * Ends the connection (or the connection attempt) and releases all the resources. The listener is no longer
     * called. If the closing handshake is started, this waits a moment until the close frame is sent; must not
     * be called by the listener.
     */
    public void shutdown() {
        try {
            synchronized (lock_) {
                final long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(FLUSH_TIMEOUT_MS);
                while (state_ == State.CLOSING && !outgoing_.isEmpty()) {
                    final long remaining = TimeUnit.NANOSECONDS.toMillis(end - System.nanoTime());
                    if (remaining <= 0) {
                        break;
                    }
                    lock_.wait(remaining);
                }
                state_ = State.ENDED;
            }

            ioReactor_.initiateShutdown();
            ioReactor_.awaitShutdown(TimeValue.ofMilliseconds(FLUSH_TIMEOUT_MS));
        }
        catch (final InterruptedException e) {
            // no time to wait
            end();
            Thread.currentThread().interrupt();
        }
        finally {
            ioReactor_.close(CloseMode.IMMEDIATE);
        }
    }

    /**
     * Returns whether the connection is ended.
     *
     * @return {@code true} if there are no more callbacks
     */
    private boolean isEnded() {
        synchronized (lock_) {
            return state_ == State.ENDED;
        }
    }

    /**
     * Marks the connection as ended.
     *
     * @return {@code true} if the listener has to be informed
     */
    private boolean end() {
        synchronized (lock_) {
            if (state_ == State.ENDED) {
                return false;
            }
            state_ = State.ENDED;
            outgoing_.clear();
            lock_.notifyAll();
            return true;
        }
    }

    /**
     * Informs the listener about the failed connection attempt.
     *
     * @param cause the cause
     */
    private void connectFailed(final Exception cause) {
        if (end()) {
            listener_.onError(cause);
        }
    }

    /**
     * Informs the listener about the closed connection.
     *
     * @param statusCode the status code
     * @param reason the reason
     */
    private void closed(final int statusCode, final String reason) {
        if (end()) {
            listener_.onClose(statusCode, reason);
        }
    }

    /**
     * The request sent to open the connection, and the check of the response.
     */
    private final class Handshake {
        private final URI url_;
        private final List<String> protocols_;
        private final String origin_;

        private final boolean secure_;
        private final HttpHost target_;
        private final String key_;

        // selected by the server
        private String protocol_ = "";
        private String extensions_ = "";

        Handshake(final URI url, final List<String> protocols, final String origin) {
            url_ = url;
            protocols_ = protocols;
            origin_ = origin;

            secure_ = "wss".equalsIgnoreCase(url.getScheme());
            int port = url.getPort();
            if (port == -1) {
                port = secure_ ? 443 : 80;
            }
            target_ = new HttpHost(secure_ ? "https" : "http", url.getHost(), port);

            final byte[] nonce = new byte[16];
            RANDOM.nextBytes(nonce);
            key_ = Base64.getEncoder().encodeToString(nonce);
        }

        /**
         * Returns the url used to select the cookies.
         *
         * @return the http(s) url
         * @throws IOException in case of error
         */
        private URL getCookieUrl() throws IOException {
            return UrlUtils.getUrlWithNewProtocol(UrlUtils.toUrlUnsafe(url_.toString()), secure_ ? "https" : "http");
        }

        /**
         * Creates the request; the headers have the same order as in Chrome.
         *
         * @return the request
         * @throws IOException in case of error
         */
        private ByteBuffer createRequest() throws IOException {
            final BrowserVersion browserVersion = webClient_.getBrowserVersion();

            final StringBuilder request = new StringBuilder(512).append("GET ");
            final String path = url_.getRawPath();
            request.append(path == null || path.isEmpty() ? "/" : path);
            if (url_.getRawQuery() != null) {
                request.append('?').append(url_.getRawQuery());
            }
            request.append(" HTTP/1.1\r\n");

            append(request, HttpHeader.HOST,
                    url_.getPort() == -1 ? url_.getHost() : url_.getHost() + ":" + url_.getPort());
            append(request, HttpHeader.CONNECTION, "Upgrade");
            append(request, HttpHeader.PRAGMA, "no-cache");
            append(request, HttpHeader.CACHE_CONTROL, "no-cache");
            append(request, HttpHeader.USER_AGENT, browserVersion.getUserAgent());
            append(request, "Upgrade", "websocket");
            append(request, HttpHeader.ORIGIN, origin_);
            append(request, "Sec-WebSocket-Version", "13");
            append(request, HttpHeader.ACCEPT_ENCODING, browserVersion.getAcceptEncodingHeader());
            append(request, HttpHeader.ACCEPT_LANGUAGE, browserVersion.getAcceptLanguageHeader());

            final StringJoiner cookies = new StringJoiner("; ").setEmptyValue("");
            for (final Cookie cookie : webClient_.getCookies(getCookieUrl())) {
                cookies.add(cookie.getName() + "=" + cookie.getValue());
            }
            append(request, HttpHeader.COOKIE, cookies.toString());

            append(request, "Sec-WebSocket-Key", key_);
            append(request, "Sec-WebSocket-Extensions",
                    browserVersion.hasFeature(HTTP_HEADER_WEBSOCKET_CLIENT_MAX_WINDOW_BITS)
                            ? PERMESSAGE_DEFLATE + "; client_max_window_bits" : PERMESSAGE_DEFLATE);
            append(request, "Sec-WebSocket-Protocol", String.join(", ", protocols_));

            return ByteBuffer.wrap(request.append("\r\n").toString().getBytes(StandardCharsets.UTF_8));
        }

        /**
         * Appends the header if there is a value.
         *
         * @param request the request
         * @param name the name of the header
         * @param value the value of the header
         */
        private void append(final StringBuilder request, final String name, final String value) {
            if (value != null && !value.isEmpty()) {
                request.append(name).append(": ").append(value).append("\r\n");
            }
        }

        /**
         * Checks the response and creates the reader for the messages.
         *
         * @param response the response
         * @param handler the handler for the messages
         * @return the reader
         * @throws IOException if the server does not accept the connection
         */
        private WebSocketMessageReader accept(final HttpResponse response,
                final WebSocketMessageReader.Handler handler) throws IOException {
            if (response.getCode() != HttpStatus.SC_SWITCHING_PROTOCOLS) {
                throw new IOException("Unexpected response status: " + response.getCode());
            }
            if (!containsToken(response, "Upgrade", "websocket")
                    || !containsToken(response, HttpHeader.CONNECTION, "upgrade")) {
                throw new IOException("The server does not switch to the WebSocket protocol.");
            }
            final Header accept = response.getFirstHeader("Sec-WebSocket-Accept");
            if (accept == null || !getExpectedAccept().equals(accept.getValue())) {
                throw new IOException("Missing or invalid 'Sec-WebSocket-Accept' header.");
            }

            storeCookies(response);

            final Header protocol = response.getFirstHeader("Sec-WebSocket-Protocol");
            if (protocol != null) {
                protocol_ = protocol.getValue();
                if (!protocols_.contains(protocol_)) {
                    throw new IOException("The sub-protocol '" + protocol_ + "' was not offered.");
                }
            }

            final StringJoiner extensions = new StringJoiner(", ").setEmptyValue("");
            for (final Header header : response.getHeaders("Sec-WebSocket-Extensions")) {
                extensions.add(header.getValue());
            }
            extensions_ = extensions.toString();
            return createReader(handler);
        }

        /**
         * Checks the extension selected by the server.
         *
         * @param handler the handler for the messages
         * @return the reader
         * @throws IOException if the extension is not supported
         */
        private WebSocketMessageReader createReader(final WebSocketMessageReader.Handler handler) throws IOException {
            if (extensions_.isEmpty()) {
                return new WebSocketMessageReader(handler, maxTextMessageSize_, maxBinaryMessageSize_, false, false);
            }

            final String[] parts = extensions_.split(";");
            boolean valid = PERMESSAGE_DEFLATE.equals(parts[0].trim());
            boolean noContextTakeover = false;
            for (int i = 1; i < parts.length && valid; i++) {
                final String name = parts[i].split("=")[0].trim();
                switch (name) {
                    case "server_no_context_takeover":
                        noContextTakeover = true;
                        break;
                    case "client_no_context_takeover":
                    case "client_max_window_bits":
                    case "server_max_window_bits":
                        // only relevant if we compress something, or more strict than required to decompress
                        break;
                    default:
                        valid = false;
                }
            }
            if (!valid) {
                throw new IOException("Extension not supported: '" + extensions_ + "'.");
            }
            return new WebSocketMessageReader(handler,
                            maxTextMessageSize_, maxBinaryMessageSize_, true, noContextTakeover);
        }

        /**
         * Calculates the answer of the server to our key.
         *
         * @return the expected value of the Sec-WebSocket-Accept header
         * @throws IOException in case of error
         */
        private String getExpectedAccept() throws IOException {
            try {
                final MessageDigest digest = MessageDigest.getInstance("SHA-1");
                return Base64.getEncoder().encodeToString(
                            digest.digest((key_ + ACCEPT_GUID).getBytes(StandardCharsets.US_ASCII)));
            }
            catch (final GeneralSecurityException e) {
                throw new IOException(e);
            }
        }

        /**
         * Stores the cookies of the response.
         *
         * @param response the response
         * @throws IOException in case of error
         */
        private void storeCookies(final HttpResponse response) throws IOException {
            for (final Header header : response.getHeaders("Set-Cookie")) {
                try {
                    for (final Cookie cookie : HttpClientConverter.parseCookie(
                                header.getValue(), getCookieUrl(), webClient_.getBrowserVersion())) {
                        webClient_.getCookieManager().addCookie(cookie);
                    }
                }
                catch (final MalformedCookieException e) {
                    LOG.warn("Cookie rejected [" + header.getValue() + "]: " + e.getMessage());
                }
            }
        }

        /**
         * Checks the values of a header that has a comma separated list of values.
         *
         * @param response the response
         * @param name the name of the header
         * @param token the (lower case) token to search for
         * @return {@code true} if the header contains the token
         */
        private boolean containsToken(final HttpResponse response, final String name, final String token) {
            for (final Header header : response.getHeaders(name)) {
                for (final String value : header.getValue().toLowerCase(Locale.ROOT).split(",")) {
                    if (token.equals(value.trim())) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    /**
     * Handles the events of the I/O thread for our connection.
     */
    private final class IOHandler implements IOEventHandler, WebSocketMessageReader.Handler {
        private final Handshake handshake_;

        /** The data received before the handshake is finished. */
        private ByteArrayOutputStream head_ = new ByteArrayOutputStream();
        /** The last four bytes of the head. */
        private int headEnd_;
        /** {@code null} as long as the handshake is not finished. */
        private WebSocketMessageReader reader_;
        private Exception cause_;

        IOHandler(final Handshake handshake) {
            handshake_ = handshake;
        }

        @Override
        public void connected(final IOSession session) throws IOException {
            synchronized (lock_) {
                if (state_ == State.ENDED) {
                    session.close(CloseMode.IMMEDIATE);
                    return;
                }
                session_ = session;
                session.setEvent(EventMask.READ);
                write(handshake_.createRequest());
            }
        }

        @Override
        public void inputReady(final IOSession session, final ByteBuffer src) throws IOException {
            if (src != null) {
                received(session, src);
            }

            final ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
            while (true) {
                final int count = session.read(buffer);
                if (count == -1) {
                    session.close(CloseMode.GRACEFUL);
                    return;
                }
                if (count == 0) {
                    return;
                }
                received(session, buffer.flip());
                buffer.clear();
            }
        }

        /**
         * Processes the data sent by the server.
         *
         * @param session the session
         * @param data the data
         * @throws IOException if the handshake fails
         */
        private void received(final IOSession session, final ByteBuffer data) throws IOException {
            if (isEnded()) {
                return;
            }

            if (reader_ != null) {
                readMessages(session, data);
                return;
            }

            // the server might have sent the first messages together with the response
            while (data.hasRemaining()) {
                final byte b = data.get();
                head_.write(b);
                headEnd_ = headEnd_ << 8 | b & 0xFF;
                if (headEnd_ == END_OF_HEAD) {
                    final HttpResponse response = parse(head_.toByteArray());
                    head_.reset();
                    if (response.getCode() < HttpStatus.SC_OK
                            && response.getCode() != HttpStatus.SC_SWITCHING_PROTOCOLS) {
                        // informational, the real one follows
                        continue;
                    }

                    reader_ = handshake_.accept(response, this);
                    head_ = null;
                    synchronized (lock_) {
                        if (state_ == State.ENDED) {
                            return;
                        }
                        state_ = State.OPEN;
                        session.setSocketTimeout(Timeout.DISABLED);
                    }
                    listener_.onOpen(handshake_.protocol_, handshake_.extensions_);
                    readMessages(session, data);
                    return;
                }
                if (head_.size() > MAX_RESPONSE_HEAD) {
                    throw new IOException("The head of the response is too big.");
                }
            }
        }

        /**
         * Parses the head of the response.
         *
         * @param head the bytes of the head including the empty line
         * @return the response
         * @throws IOException if the head is not valid
         */
        private HttpResponse parse(final byte[] head) throws IOException {
            try {
                return new DefaultHttpResponseParser(Http1Config.custom()
                                    .setMaxHeaderCount(-1).setMaxLineLength(-1).build())
                        .parse(new SessionInputBufferImpl(head.length), new ByteArrayInputStream(head));
            }
            catch (final HttpException e) {
                throw new IOException(e);
            }
        }

        /**
         * Reads the messages, the connection fails if the data is not valid.
         *
         * @param session the session
         * @param data the data
         */
        private void readMessages(final IOSession session, final ByteBuffer data) {
            try {
                reader_.read(data);
            }
            catch (final WebSocketProtocolException e) {
                // fail the connection
                finish(session, createCloseFrame(e.getStatusCode(), ""), () -> {
                    if (end()) {
                        listener_.onError(e);
                    }
                });
            }
        }

        /**
         * Sends the close frame (if this is not already done), closes the connection, and informs the listener.
         *
         * @param session the session
         * @param closeFrame the close frame
         * @param notification informs the listener
         */
        private void finish(final IOSession session, final ByteBuffer closeFrame, final Runnable notification) {
            synchronized (lock_) {
                if (state_ == State.OPEN) {
                    state_ = State.CLOSING;
                    session.setSocketTimeout(CLOSE_TIMEOUT);
                    write(closeFrame);
                }
                else {
                    session.setEvent(EventMask.WRITE);
                }
                afterFlush_ = notification;
            }
        }

        @Override
        public void outputReady(final IOSession session) throws IOException {
            final Runnable afterFlush;
            synchronized (lock_) {
                ByteBuffer data = outgoing_.peek();
                while (data != null) {
                    session.write(data);
                    if (data.hasRemaining()) {
                        // there is another event
                        return;
                    }
                    outgoing_.remove();
                    data = outgoing_.peek();
                }
                session.clearEvent(EventMask.WRITE);
                lock_.notifyAll();
                afterFlush = afterFlush_;
                afterFlush_ = null;
            }

            if (afterFlush != null) {
                session.close(CloseMode.GRACEFUL);
                afterFlush.run();
            }
        }

        @Override
        public void timeout(final IOSession session, final Timeout timeout) {
            cause_ = new IOException("No answer from the server for " + timeout + ".");
            session.close(CloseMode.IMMEDIATE);
        }

        @Override
        public void exception(final IOSession session, final Exception cause) {
            cause_ = cause;
            session.close(CloseMode.IMMEDIATE);
        }

        @Override
        public void disconnected(final IOSession session) {
            if (reader_ == null) {
                connectFailed(cause_ == null ? new IOException("Connection closed by the server.") : cause_);
                return;
            }

            final Runnable afterFlush;
            synchronized (lock_) {
                afterFlush = afterFlush_;
                afterFlush_ = null;
            }
            if (afterFlush != null) {
                afterFlush.run();
            }
            // there was no closing handshake
            closed(CLOSE_ABNORMAL, "");
            reader_.close();
        }

        @Override
        public void onText(final String message) {
            if (!isEnded()) {
                listener_.onText(message);
            }
        }

        @Override
        public void onBinary(final byte[] message) {
            if (!isEnded()) {
                listener_.onBinary(message);
            }
        }

        @Override
        public void onPing(final byte[] payload) {
            send(WebSocketMessageReader.PONG, payload);
        }

        @Override
        public void onClose(final int statusCode, final String reason) {
            // the answer has the same status code
            finish(session_, createCloseFrame(statusCode, ""), () -> closed(statusCode, reason));
        }
    }
}
