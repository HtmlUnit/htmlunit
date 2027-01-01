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
package org.htmlunit.httpclient;

import java.io.IOException;
import java.nio.ByteBuffer;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSession;

import org.apache.hc.client5.http.config.TlsConfig;
import org.apache.hc.core5.concurrent.CallbackContribution;
import org.apache.hc.core5.concurrent.FutureCallback;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.nio.ssl.TlsStrategy;
import org.apache.hc.core5.http2.HttpVersionPolicy;
import org.apache.hc.core5.net.NamedEndpoint;
import org.apache.hc.core5.reactor.IOEventHandler;
import org.apache.hc.core5.reactor.IOSession;
import org.apache.hc.core5.reactor.ssl.SSLBufferMode;
import org.apache.hc.core5.reactor.ssl.SSLIOSession;
import org.apache.hc.core5.reactor.ssl.SSLMode;
import org.apache.hc.core5.reactor.ssl.SSLSessionInitializer;
import org.apache.hc.core5.reactor.ssl.SSLSessionVerifier;
import org.apache.hc.core5.reactor.ssl.TlsDetails;
import org.apache.hc.core5.reactor.ssl.TransportSecurityLayer;
import org.apache.hc.core5.util.Timeout;

/**
 * Client side TLS on top of an {@link IOSession}.
 *
 * <p>There are two differences to the TLS support of the sessions of HttpCore (5.5.1): the timeout can
 * be changed after the handshake, and the session is also usable if there is already TLS, this is required to
 * reach a server with TLS using a https proxy.</p>
 *
 * @author Ronald Brill
 */
public final class HtmlUnitTlsLayer implements TransportSecurityLayer {

    private final IOSession session_;
    private final IOEventHandler handler_;
    private TlsSession tlsSession_;

    /**
     * Ctor.
     *
     * @param session the session
     * @param handler the handler for the decrypted data
     */
    HtmlUnitTlsLayer(final IOSession session, final IOEventHandler handler) {
        session_ = session;
        handler_ = handler;
    }

    /**
     * Starts TLS (only HTTP/1.1). This replaces the handler of the session. {@code connected()} of the given handler
     * is called after the handshake; the session for the communication with the server is the one provided
     * by this and all the following calls.
     *
     * @param session the session
     * @param handler the handler for the decrypted data
     * @param tlsStrategy the TLS strategy
     * @param target the server
     * @param handshakeTimeout the timeout for the handshake
     */
    public static void start(final IOSession session, final IOEventHandler handler, final TlsStrategy tlsStrategy,
            final HttpHost target, final Timeout handshakeTimeout) {
        tlsStrategy.upgrade(new HtmlUnitTlsLayer(session, handler), target,
                TlsConfig.custom().setVersionPolicy(HttpVersionPolicy.FORCE_HTTP_1).build(), handshakeTimeout, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void startTls(final SSLContext sslContext, final NamedEndpoint endpoint, final SSLBufferMode sslBufferMode,
            final SSLSessionInitializer initializer, final SSLSessionVerifier verifier,
            final Timeout handshakeTimeout) {
        startTls(sslContext, endpoint, sslBufferMode, initializer, verifier, handshakeTimeout, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void startTls(final SSLContext sslContext, final NamedEndpoint endpoint, final SSLBufferMode sslBufferMode,
            final SSLSessionInitializer initializer, final SSLSessionVerifier verifier,
            final Timeout handshakeTimeout, final FutureCallback<TransportSecurityLayer> callback) {
        final EncryptedSession encrypted = new EncryptedSession(session_, handler_);
        tlsSession_ = new TlsSession(endpoint, encrypted, sslContext, sslBufferMode,
                                        initializer, verifier, handshakeTimeout,
                                        new CallbackContribution<SSLSession>(callback) {
                                            @Override
                                            public void completed(final SSLSession sslSession) {
                                                if (callback != null) {
                                                    callback.completed(HtmlUnitTlsLayer.this);
                                                }
                                            }
                                        });
        session_.upgrade(new EventHandler(encrypted, tlsSession_));
        try {
            tlsSession_.beginHandshake(tlsSession_);
        }
        catch (final IOException e) {
            tlsSession_.getHandler().exception(tlsSession_, e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TlsDetails getTlsDetails() {
        return tlsSession_ == null ? null : tlsSession_.getTlsDetails();
    }

    /**
     * Returns the session with the decrypted data.
     *
     * @return the session or {@code null} if TLS is not started
     */
    IOSession getTlsSession() {
        return tlsSession_;
    }

    /**
     * The session with the decrypted data.
     */
    private static final class TlsSession extends SSLIOSession {
        private final IOSession encrypted_;

        TlsSession(final NamedEndpoint endpoint, final IOSession encrypted, final SSLContext sslContext,
                final SSLBufferMode sslBufferMode, final SSLSessionInitializer initializer,
                final SSLSessionVerifier verifier, final Timeout handshakeTimeout,
                final FutureCallback<SSLSession> callback) {
            super(endpoint, encrypted, SSLMode.CLIENT, sslContext, sslBufferMode, initializer, verifier,
                    handshakeTimeout, null, null, callback);
            encrypted_ = encrypted;
        }

        /**
         * {@inheritDoc}
         * HttpCore stores the new value only, the reactor uses the one of the encrypted session.
         */
        @Override
        public void setSocketTimeout(final Timeout timeout) {
            super.setSocketTimeout(timeout);
            encrypted_.setSocketTimeout(timeout);
        }
    }

    /**
     * The session with the encrypted data. This one knows the handler for the decrypted data (the
     * {@link SSLIOSession} asks for it), and the data already read by an outer TLS session.
     */
    private static final class EncryptedSession extends AbstractIOSessionDecorator {
        private IOEventHandler handler_;
        private ByteBuffer received_;

        EncryptedSession(final IOSession session, final IOEventHandler handler) {
            super(session);
            handler_ = handler;
        }

        @Override
        public IOEventHandler getHandler() {
            return handler_;
        }

        @Override
        public void upgrade(final IOEventHandler handler) {
            handler_ = handler;
        }

        @Override
        public int read(final ByteBuffer dst) throws IOException {
            if (received_ == null || !received_.hasRemaining()) {
                return super.read(dst);
            }

            final int count = Math.min(dst.remaining(), received_.remaining());
            dst.put(dst.position(), received_, received_.position(), count);
            dst.position(dst.position() + count);
            received_.position(received_.position() + count);
            return count;
        }
    }

    /**
     * Forwards the events of the session to the TLS session.
     */
    private static final class EventHandler implements IOEventHandler {
        private final EncryptedSession encrypted_;
        private final TlsSession tlsSession_;

        EventHandler(final EncryptedSession encrypted, final TlsSession tlsSession) {
            encrypted_ = encrypted;
            tlsSession_ = tlsSession;
        }

        @Override
        public void connected(final IOSession session) {
            // already connected
        }

        @Override
        public void inputReady(final IOSession session, final ByteBuffer src) throws IOException {
            if (src == null) {
                tlsSession_.getHandler().inputReady(tlsSession_, null);
                return;
            }

            encrypted_.received_ = src;
            try {
                while (src.hasRemaining()) {
                    final int remaining = src.remaining();
                    tlsSession_.getHandler().inputReady(tlsSession_, null);
                    if (src.remaining() == remaining) {
                        throw new SSLException("Unable to process the encrypted data.");
                    }
                }
            }
            finally {
                encrypted_.received_ = null;
            }
        }

        @Override
        public void outputReady(final IOSession session) throws IOException {
            tlsSession_.getHandler().outputReady(tlsSession_);
        }

        @Override
        public void timeout(final IOSession session, final Timeout timeout) throws IOException {
            tlsSession_.getHandler().timeout(tlsSession_, timeout);
        }

        @Override
        public void exception(final IOSession session, final Exception cause) {
            tlsSession_.getHandler().exception(tlsSession_, cause);
        }

        @Override
        public void disconnected(final IOSession session) {
            tlsSession_.getHandler().disconnected(tlsSession_);
        }
    }
}
