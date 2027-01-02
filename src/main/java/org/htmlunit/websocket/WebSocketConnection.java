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
package org.htmlunit.websocket;

import static org.htmlunit.BrowserVersionFeatures.HTTP_HEADER_WEBSOCKET_CLIENT_MAX_WINDOW_BITS;
import static org.htmlunit.BrowserVersionFeatures.JS_WEBSOCKET_EXTENSIONS_WITHOUT_PARAMETERS;
import static org.htmlunit.BrowserVersionFeatures.JS_WEBSOCKET_TOLERATES_INVALID_FRAMES;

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
import java.util.Objects;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.Credentials;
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
import org.apache.hc.core5.io.CloseMode;
import org.apache.hc.core5.reactor.DefaultConnectingIOReactor;
import org.apache.hc.core5.reactor.EventMask;
import org.apache.hc.core5.reactor.IOEventHandler;
import org.apache.hc.core5.reactor.IOReactorConfig;
import org.apache.hc.core5.reactor.IOSession;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.htmlunit.BrowserVersion;
import org.htmlunit.HttpHeader;
import org.htmlunit.ProxyServer;
import org.htmlunit.WebClient;
import org.htmlunit.WebClientOptions;
import org.htmlunit.http.Cookie;
import org.htmlunit.httpclient.HtmlUnitConnectionOperator;
import org.htmlunit.httpclient.HtmlUnitProxyTunnel;
import org.htmlunit.httpclient.HtmlUnitTlsLayer;
import org.htmlunit.httpclient.HtmlUnitTlsStrategy;
import org.htmlunit.httpclient.HttpClientConverter;
import org.htmlunit.util.UrlUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

    private static final Logger LOG = LoggerFactory.getLogger(WebSocketConnection.class);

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

    /** Guards everything below. */
    private final Object lock_ = new Object();
    /** Started for the first connection attempt. */
    private DefaultConnectingIOReactor ioReactor_;
    /** The SOCKS proxy used by the reactor or {@code null}. */
    private ProxyServer socksProxy_;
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

        // the selection of the proxy and the name lookup are blocking the calling thread
        webClient_.getExecutor().execute(() -> {
            try {
                connect(handshake, webClient_.selectProxies(UrlUtils.toUrlUnsafe(url.toString())), 0);
            }
            catch (final Exception e) {
                connectFailed(e);
            }
        });
    }

    /**
     * Connects using one of the proxies, the next one is tried if this one is not available.
     *
     * @param handshake the handshake
     * @param proxies the proxies (maybe {@link ProxyServer#DIRECT})
     * @param index the index of the proxy to use
     */
    private void connect(final Handshake handshake, final List<ProxyServer> proxies, final int index) {
        final ProxyServer proxy = proxies.get(index);
        connect(new Attempt(handshake, proxy), cause -> {
            if (!isEnded() && (isHttpProxy(proxy) || proxy.isUnavailable(cause))) {
                webClient_.proxyUnavailable(proxy, cause);
                if (index + 1 < proxies.size()) {
                    webClient_.getExecutor().execute(() -> connect(handshake, proxies, index + 1));
                    return;
                }
            }
            connectFailed(cause);
        });
    }

    private static boolean isHttpProxy(final ProxyServer proxy) {
        return !proxy.isDirect() && !proxy.socks();
    }

    /**
     * Resolves the name of the server (or the http proxy) and connects to it.
     *
     * @param attempt the attempt
     * @param failed called if there is no connection
     */
    private void connect(final Attempt attempt, final Consumer<IOException> failed) {
        try {
            // HttpHost decodes the punycode names, the lookup requires the encoded one
            final String host = attempt.tunnel_ == null ? attempt.handshake_.url_.getHost() : attempt.proxy_.host();
            connect(startReactor(attempt.proxy_), attempt, InetAddress.getAllByName(host), 0, failed);
        }
        catch (final IOException e) {
            failed.accept(e);
        }
        catch (final RuntimeException e) {
            // already shut down
            connectFailed(e);
        }
    }

    /**
     * Connects to one of the addresses, the next one is tried if this fails.
     *
     * @param ioReactor the reactor
     * @param attempt the attempt
     * @param addresses the addresses of the host
     * @param index the index of the address to use
     * @param failed called if there is no connection
     */
    private void connect(final DefaultConnectingIOReactor ioReactor, final Attempt attempt,
            final InetAddress[] addresses, final int index, final Consumer<IOException> failed) {
        final HttpHost host = attempt.tunnel_ == null ? attempt.handshake_.target_ : attempt.tunnel_.getProxy();
        final InetSocketAddress localAddress = localAddress_ == null ? null : new InetSocketAddress(localAddress_, 0);
        ioReactor.connect(host,
                new InetSocketAddress(addresses[index], host.getPort()),
                localAddress,
                connectTimeout_, attempt,
                new FutureCallback<IOSession>() {
                    @Override
                    public void completed(final IOSession session) {
                        // the handler is informed also
                    }

                    @Override
                    public void failed(final Exception e) {
                        if (index + 1 < addresses.length && !isEnded()) {
                            try {
                                connect(ioReactor, attempt, addresses, index + 1, failed);
                                return;
                            }
                            catch (final RuntimeException ex) {
                                // already shut down
                                e.addSuppressed(ex);
                            }
                        }
                        final Exception cause = HtmlUnitConnectionOperator.toConnectException(e, localAddress);
                        failed.accept(cause instanceof IOException io ? io : new IOException(cause));
                    }

                    @Override
                    public void cancelled() {
                        connectFailed(new IOException("Connection attempt cancelled."));
                    }
                });
    }

    /**
     * Returns the running reactor; a new one is started if required, because the SOCKS proxy is
     * part of the configuration.
     *
     * @param proxy the proxy
     * @return the reactor
     * @throws IOException if the name of the SOCKS proxy is not known or this is already shut down
     */
    private DefaultConnectingIOReactor startReactor(final ProxyServer proxy) throws IOException {
        final ProxyServer socksProxy = proxy.socks() ? proxy : null;
        final IOReactorConfig.Builder config = IOReactorConfig.custom()
                .setIoThreadCount(1)
                .setSoTimeout(connectTimeout_);
        if (socksProxy != null) {
            config.setSocksProxyAddress(
                    new InetSocketAddress(InetAddress.getByName(socksProxy.host()), socksProxy.port()));
            final Credentials credentials = webClient_.getCredentialsProvider().getCredentials(
                    new AuthScope(socksProxy.host(), socksProxy.port()), null);
            if (credentials != null) {
                config.setSocksProxyUsername(credentials.getUserPrincipal().getName());
                config.setSocksProxyPassword(String.valueOf(HttpClientConverter.getPassword(credentials)));
            }
        }

        synchronized (lock_) {
            if (state_ == State.ENDED) {
                throw new IOException("Already shut down.");
            }
            if (ioReactor_ != null) {
                if (Objects.equals(socksProxy_, socksProxy)) {
                    return ioReactor_;
                }
                ioReactor_.initiateShutdown();
            }

            ioReactor_ = new DefaultConnectingIOReactor(
                    (session, attachment) -> new IOHandler((Attempt) attachment),
                    config.build(), new DefaultThreadFactory("htmlunit-websocket", true), null,
                    e -> LOG.error("WebSocket I/O error", e), null, null);
            socksProxy_ = socksProxy;
            ioReactor_.start();
            return ioReactor_;
        }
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
        DefaultConnectingIOReactor ioReactor = null;
        try {
            synchronized (lock_) {
                ioReactor = ioReactor_;
                final long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(FLUSH_TIMEOUT_MS);
                while (state_ == State.CLOSING && !outgoing_.isEmpty()) {
                    final long remaining = TimeUnit.NANOSECONDS.toMillis(end - System.nanoTime());
                    if (remaining <= 0) {
                        break;
                    }
                    lock_.wait(remaining);
                }
                // from now on there is no new reactor
                state_ = State.ENDED;
                ioReactor = ioReactor_;
            }

            if (ioReactor != null) {
                ioReactor.initiateShutdown();
                ioReactor.awaitShutdown(TimeValue.ofMilliseconds(FLUSH_TIMEOUT_MS));
            }
        }
        catch (final InterruptedException e) {
            // no time to wait
            end();
            Thread.currentThread().interrupt();
        }
        finally {
            if (ioReactor != null) {
                ioReactor.close(CloseMode.IMMEDIATE);
            }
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
     * An attempt to connect to the server.
     */
    private final class Attempt {
        private final Handshake handshake_;
        private final ProxyServer proxy_;
        /** The tunnel through the http(s) proxy or {@code null}. */
        private final HtmlUnitProxyTunnel tunnel_;

        Attempt(final Handshake handshake, final ProxyServer proxy) {
            handshake_ = handshake;
            proxy_ = proxy;
            tunnel_ = !isHttpProxy(proxy) ? null : new HtmlUnitProxyTunnel(
                    new HttpHost(proxy.scheme(), proxy.host(), proxy.port()),
                    handshake.target_, handshake.url_.getHost() + ":" + handshake.target_.getPort(),
                    webClient_.getBrowserVersion().getUserAgent(), webClient_.getCredentialsProvider());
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
            final WebSocketMessageReader reader = createReader(handler);
            if (!extensions_.isEmpty()
                    && webClient_.getBrowserVersion().hasFeature(JS_WEBSOCKET_EXTENSIONS_WITHOUT_PARAMETERS)) {
                extensions_ = PERMESSAGE_DEFLATE;
            }
            return reader;
        }

        /**
         * Checks the extension selected by the server.
         *
         * @param handler the handler for the messages
         * @return the reader
         * @throws IOException if the extension is not supported
         */
        private WebSocketMessageReader createReader(final WebSocketMessageReader.Handler handler) throws IOException {
            final boolean lenient =
                    webClient_.getBrowserVersion().hasFeature(JS_WEBSOCKET_TOLERATES_INVALID_FRAMES);
            if (extensions_.isEmpty()) {
                return new WebSocketMessageReader(handler, maxTextMessageSize_, maxBinaryMessageSize_,
                                false, false, lenient);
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
                            maxTextMessageSize_, maxBinaryMessageSize_, true, noContextTakeover, lenient);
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
        private final Attempt attempt_;
        private final Handshake handshake_;

        /** Whether the TLS connection to the proxy is started (or not required). */
        private boolean proxyTlsStarted_;
        /** Whether the server is reached. */
        private boolean tunnelEstablished_;
        /** Whether the TLS connection to the server is started (or not required). */
        private boolean serverTlsStarted_;
        /** The size of the content of the response of the proxy not read so far. */
        private long contentToSkip_;
        /** Whether another connection is used. */
        private boolean abandoned_;

        /** The data received before the handshake is finished. */
        private ByteArrayOutputStream head_ = new ByteArrayOutputStream();
        /** The last four bytes of the head. */
        private int headEnd_;
        /** {@code null} as long as the handshake is not finished. */
        private WebSocketMessageReader reader_;
        private Exception cause_;

        IOHandler(final Attempt attempt) {
            attempt_ = attempt;
            handshake_ = attempt.handshake_;
            tunnelEstablished_ = attempt.tunnel_ == null;
            proxyTlsStarted_ = tunnelEstablished_ || !"https".equals(attempt.tunnel_.getProxy().getSchemeName());
            serverTlsStarted_ = !handshake_.secure_;
        }

        /**
         * {@inheritDoc}
         * This is called again after every TLS handshake.
         */
        @Override
        public void connected(final IOSession session) throws IOException {
            if (!proxyTlsStarted_) {
                proxyTlsStarted_ = true;
                HtmlUnitTlsLayer.start(session, this, tlsStrategy_, attempt_.tunnel_.getProxy(), connectTimeout_);
            }
            else if (!tunnelEstablished_) {
                sendRequest(session, ByteBuffer.wrap(
                                attempt_.tunnel_.createRequest().getBytes(StandardCharsets.ISO_8859_1)));
            }
            else if (!serverTlsStarted_) {
                serverTlsStarted_ = true;
                HtmlUnitTlsLayer.start(session, this, tlsStrategy_, handshake_.target_, connectTimeout_);
            }
            else {
                sendRequest(session, handshake_.createRequest());
            }
        }

        private void sendRequest(final IOSession session, final ByteBuffer request) {
            synchronized (lock_) {
                if (state_ == State.ENDED) {
                    session.close(CloseMode.IMMEDIATE);
                    return;
                }
                session_ = session;
                session.setEvent(EventMask.READ);
                write(request);
            }
        }

        @Override
        public void inputReady(final IOSession session, final ByteBuffer src) throws IOException {
            // the encrypted data is handled by the TLS session
            final boolean serverTlsStarted = serverTlsStarted_;
            if (src != null) {
                received(session, src);
            }

            final ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
            while (serverTlsStarted == serverTlsStarted_ && !abandoned_) {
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
                if (contentToSkip_ > 0) {
                    final int count = (int) Math.min(contentToSkip_, data.remaining());
                    data.position(data.position() + count);
                    contentToSkip_ -= count;
                    if (contentToSkip_ == 0) {
                        connected(session);
                    }
                    continue;
                }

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

                    if (!tunnelEstablished_) {
                        processProxyResponse(session, response, data);
                        if (abandoned_ || handshake_.secure_ && tunnelEstablished_) {
                            return;
                        }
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
         * Processes the response of the proxy for the {@code CONNECT} request.
         *
         * @param session the session
         * @param response the response
         * @param data the data received together with the response
         * @throws IOException if there is no tunnel
         */
        private void processProxyResponse(final IOSession session, final HttpResponse response,
                final ByteBuffer data) throws IOException {
            switch (attempt_.tunnel_.processResponse(response)) {
                case ESTABLISHED -> {
                    if (handshake_.secure_ && data.hasRemaining()) {
                        // never use unencrypted data
                        throw new IOException("Unexpected data after the response of the proxy.");
                    }
                    tunnelEstablished_ = true;
                    connected(session);
                }
                case SEND_AGAIN -> {
                    contentToSkip_ = HtmlUnitProxyTunnel.getContentLength(response);
                    if (contentToSkip_ == 0) {
                        connected(session);
                    }
                }
                case RECONNECT -> {
                    abandoned_ = true;
                    session.close(CloseMode.IMMEDIATE);
                    webClient_.getExecutor().execute(
                            () -> connect(attempt_, WebSocketConnection.this::connectFailed));
                }
                default -> throw new IllegalStateException();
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
            if (abandoned_) {
                return;
            }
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
            // the answer has the same status code, but the reserved ones are never sent
            final boolean reserved = WebSocketMessageReader.isReserved(statusCode);
            finish(session_, createCloseFrame(reserved ? WebSocketMessageReader.NO_STATUS_CODE : statusCode, ""),
                    () -> closed(statusCode, reason));
        }
    }
}
