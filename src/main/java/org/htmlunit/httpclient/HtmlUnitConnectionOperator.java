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
package org.htmlunit.httpclient;

import java.net.BindException;
import java.net.ConnectException;
import java.net.SocketAddress;
import java.net.SocketException;
import java.nio.file.Path;
import java.util.concurrent.Future;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.DnsResolver;
import org.apache.hc.client5.http.SchemePortResolver;
import org.apache.hc.client5.http.config.TlsConfig;
import org.apache.hc.client5.http.impl.nio.DefaultAsyncClientConnectionOperator;
import org.apache.hc.client5.http.nio.ManagedAsyncClientConnection;
import org.apache.hc.core5.concurrent.FutureCallback;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.URIScheme;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.http.nio.ssl.TlsStrategy;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.apache.hc.core5.http2.HttpVersionPolicy;
import org.apache.hc.core5.net.NamedEndpoint;
import org.apache.hc.core5.reactor.Command;
import org.apache.hc.core5.reactor.ConnectionInitiator;
import org.apache.hc.core5.reactor.IOSession;
import org.apache.hc.core5.reactor.ProtocolIOSession;
import org.apache.hc.core5.reactor.ssl.SSLBufferMode;
import org.apache.hc.core5.reactor.ssl.SSLSessionInitializer;
import org.apache.hc.core5.reactor.ssl.SSLSessionVerifier;
import org.apache.hc.core5.reactor.ssl.TlsDetails;
import org.apache.hc.core5.reactor.ssl.TransportSecurityLayer;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;

/**
 * Supports https pages using a https proxy. HttpClient (5.7) opens the tunnel, but fails
 * with "TLS already activated" when the TLS handshake with the server has to be started.
 *
 * <p>HTTP/2 is not supported for such a connection, neither for the tunnel nor inside of the tunnel.</p>
 *
 * @author Ronald Brill
 */
public class HtmlUnitConnectionOperator extends DefaultAsyncClientConnectionOperator {

    /**
     * Ctor.
     *
     * @param tlsStrategy the TLS strategy
     * @param schemePortResolver the port resolver
     * @param dnsResolver the DNS resolver
     * @param happyEyeballsEnabled whether to connect to several addresses at the same time
     * @param connectionAttemptDelay the delay between these attempts
     */
    public HtmlUnitConnectionOperator(final TlsStrategy tlsStrategy, final SchemePortResolver schemePortResolver,
            final DnsResolver dnsResolver, final boolean happyEyeballsEnabled,
            final TimeValue connectionAttemptDelay) {
        super(RegistryBuilder.<TlsStrategy>create().register(URIScheme.HTTPS.getId(), tlsStrategy).build(),
                schemePortResolver, dnsResolver, happyEyeballsEnabled, connectionAttemptDelay);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Future<ManagedAsyncClientConnection> connect(final ConnectionInitiator connectionInitiator,
            final HttpHost endpointHost, final Path unixDomainSocket, final NamedEndpoint endpointName,
            final SocketAddress localAddress, final Timeout connectTimeout, final Object attachment,
            final HttpContext context, final FutureCallback<ManagedAsyncClientConnection> callback) {
        // there is no attachment if this is a proxy and a tunnel is required
        final boolean httpsProxyTunnel = attachment == null && URIScheme.HTTPS.same(endpointHost.getSchemeName());

        final ConnectionInitiator initiator =
                (remoteEndpoint, remoteAddress, local, timeout, sessionAttachment, sessionCallback) ->
                    connectionInitiator.connect(remoteEndpoint, remoteAddress, local, timeout, sessionAttachment,
                            new FutureCallback<IOSession>() {
                                @Override
                                public void completed(final IOSession session) {
                                    sessionCallback.completed(
                                            httpsProxyTunnel && session instanceof ProtocolIOSession protocolSession
                                                    ? new TunnelSession(protocolSession) : session);
                                }

                                @Override
                                public void failed(final Exception cause) {
                                    sessionCallback.failed(toConnectException(cause, local));
                                }

                                @Override
                                public void cancelled() {
                                    sessionCallback.cancelled();
                                }
                            });
        return super.connect(initiator, endpointHost, unixDomainSocket, endpointName, localAddress,
                connectTimeout, httpsProxyTunnel ? http1(null) : attachment, context, callback);
    }

    /**
     * Returns the reason of a failed attempt to connect as {@link ConnectException}. Java NIO throws only
     * a {@link SocketException} for some of the problems (e.g. "Network is unreachable"); therefore it is
     * not possible to distinguish this from a problem with an open connection later on.
     *
     * <p>Depending on the operating system and the network there is a {@link BindException} ("Cannot assign
     * requested address") if the remote address can't be reached. This is a problem with our own address only
     * if there is a local address to bind to.</p>
     *
     * @param cause the reason
     * @param localAddress the local address the socket is bound to or {@code null}
     * @return the {@link ConnectException} or the unchanged reason if this is already a more specific one
     */
    public static Exception toConnectException(final Exception cause, final SocketAddress localAddress) {
        if (cause.getClass() == SocketException.class
                || localAddress == null && cause instanceof BindException) {
            final ConnectException exception = new ConnectException(cause.getMessage());
            exception.initCause(cause);
            return exception;
        }
        return cause;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void upgrade(final ManagedAsyncClientConnection connection, final HttpHost endpointHost,
            final NamedEndpoint endpointName, final Object attachment, final HttpContext context,
            final FutureCallback<ManagedAsyncClientConnection> callback) {
        super.upgrade(connection, endpointHost, endpointName,
                connection.getTlsDetails() == null ? attachment : http1(attachment), context, callback);
    }

    private static TlsConfig http1(final Object attachment) {
        return TlsConfig.copy(attachment instanceof TlsConfig config ? config : TlsConfig.DEFAULT)
                        .setVersionPolicy(HttpVersionPolicy.FORCE_HTTP_1).build();
    }

    /**
     * The session of a connection to a https proxy, TLS is started for the proxy first and then for the server.
     */
    private static final class TunnelSession extends AbstractIOSessionDecorator implements ProtocolIOSession {
        private final ProtocolIOSession protocolSession_;
        private boolean proxyTlsStarted_;
        private volatile HtmlUnitTlsLayer serverTls_;

        TunnelSession(final ProtocolIOSession session) {
            super(session);
            protocolSession_ = session;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public NamedEndpoint getInitialEndpoint() {
            return protocolSession_.getInitialEndpoint();
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void startTls(final SSLContext sslContext, final NamedEndpoint endpoint,
                final SSLBufferMode sslBufferMode, final SSLSessionInitializer initializer,
                final SSLSessionVerifier verifier, final Timeout handshakeTimeout) {
            startTls(sslContext, endpoint, sslBufferMode, initializer, verifier, handshakeTimeout, null);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void startTls(final SSLContext sslContext, final NamedEndpoint endpoint,
                final SSLBufferMode sslBufferMode, final SSLSessionInitializer initializer,
                final SSLSessionVerifier verifier, final Timeout handshakeTimeout,
                final FutureCallback<TransportSecurityLayer> callback) {
            if (!proxyTlsStarted_) {
                proxyTlsStarted_ = true;
                protocolSession_.startTls(sslContext, endpoint, sslBufferMode, initializer, verifier,
                        handshakeTimeout, callback);
                return;
            }

            protocolSession_.enqueue(new HtmlUnitLayeredSession.StartTls(protocolSession_.getHandler(),
                    layer -> {
                        serverTls_ = layer;
                        layer.startTls(sslContext, endpoint, sslBufferMode, initializer, verifier,
                                handshakeTimeout, callback);
                    }), Command.Priority.IMMEDIATE);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public TlsDetails getTlsDetails() {
            final HtmlUnitTlsLayer serverTls = serverTls_;
            return serverTls == null ? protocolSession_.getTlsDetails() : serverTls.getTlsDetails();
        }
    }
}
