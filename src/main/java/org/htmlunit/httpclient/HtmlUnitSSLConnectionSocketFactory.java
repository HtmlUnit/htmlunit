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
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.X509ExtendedTrustManager;

import org.apache.http.HttpHost;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.conn.ssl.DefaultHostnameVerifier;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.protocol.HttpContext;
import org.apache.http.ssl.SSLContexts;
import org.htmlunit.WebClientOptions;

/**
 * Socket factory offering facilities for insecure SSL and for SOCKS proxy support.
 * This looks rather like a hack than like clean code but at the time of the writing it seems to
 * be the easiest way to provide SOCKS proxy support for HTTPS.
 *
 * @author Daniel Gredler
 * @author Nicolas Belisle
 * @author Ahmed Ashour
 * @author Martin Huber
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Vadzim Miliantsei
 */
public final class HtmlUnitSSLConnectionSocketFactory extends SSLConnectionSocketFactory {
    private static final String SSL3ONLY = "htmlunit.SSL3Only";

    private final boolean useInsecureSSL_;

    /**
     * Enables/Disables the exclusive usage of SSL3.
     * @param httpContext the http context
     * @param ssl3Only true or false
     */
    public static void setUseSSL3Only(final HttpContext httpContext, final boolean ssl3Only) {
        httpContext.setAttribute(SSL3ONLY, ssl3Only);
    }

    static boolean isUseSSL3Only(final HttpContext context) {
        return "TRUE".equalsIgnoreCase((String) context.getAttribute(SSL3ONLY));
    }

    /**
     * Factory method that builds a new SSLConnectionSocketFactory.
     * @param options the current WebClientOptions
     * @return the SSLConnectionSocketFactory
     */
    public static SSLConnectionSocketFactory buildSSLSocketFactory(final WebClientOptions options) {
        try {
            final String[] sslClientProtocols = options.getSSLClientProtocols();
            final String[] sslClientCipherSuites = options.getSSLClientCipherSuites();

            SSLContext sslContext = options.getSSLContext();
            final boolean useInsecureSSL = options.isUseInsecureSSL();

            if (useInsecureSSL) {
                // we need insecure SSL + SOCKS awareness
                String protocol = options.getSSLInsecureProtocol();
                if (protocol == null) {
                    protocol = "SSL";
                }
                if (sslContext == null) {
                    sslContext = SSLContext.getInstance(protocol);
                    sslContext.init(getKeyManagers(options),
                            new X509ExtendedTrustManager[] {new InsecureTrustManager()}, null);
                }

                return new HtmlUnitSSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE,
                                true, sslClientProtocols, sslClientCipherSuites);
            }

            final KeyStore keyStore = options.getSSLClientCertificateStore();
            final char[] keyStorePassword = keyStore == null ? null : options.getSSLClientCertificatePassword();
            final KeyStore trustStore = options.getSSLTrustStore();

            if (sslContext == null) {
                sslContext = SSLContexts.custom()
                        .loadKeyMaterial(keyStore, keyStorePassword).loadTrustMaterial(trustStore, null).build();
            }
            return new HtmlUnitSSLConnectionSocketFactory(sslContext, new DefaultHostnameVerifier(),
                            false, sslClientProtocols, sslClientCipherSuites);
        }
        catch (final GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    private HtmlUnitSSLConnectionSocketFactory(final SSLContext sslContext,
            final HostnameVerifier hostnameVerifier, final boolean useInsecureSSL,
            final String[] supportedProtocols, final String[] supportedCipherSuites) {
        super(sslContext, supportedProtocols, supportedCipherSuites, hostnameVerifier);
        useInsecureSSL_ = useInsecureSSL;
    }

    private static void configureSocket(final SSLSocket sslSocket, final HttpContext context) {
        if (isUseSSL3Only(context)) {
            sslSocket.setEnabledProtocols(new String[]{"SSLv3"});
        }
    }

    /**
     * Connect via socket.
     * @param connectTimeout the timeout
     * @param socket the socket
     * @param host the host
     * @param remoteAddress the remote address
     * @param localAddress the local address
     * @param context the context
     * @return the created/connected socket
     * @throws IOException in case of problems
     */
    @Override
    public Socket connectSocket(
            final int connectTimeout,
            final Socket socket,
            final HttpHost host,
            final InetSocketAddress remoteAddress,
            final InetSocketAddress localAddress,
            final HttpContext context) throws IOException {
        final HttpHost socksProxy = SocksConnectionSocketFactory.getSocksProxy(context);
        if (socksProxy != null) {
            final Socket underlying = SocksConnectionSocketFactory.createSocketWithSocksProxy(socksProxy);
            boolean connected = false;
            try {
                underlying.setReuseAddress(true);

                try {
                    SocksConnectionSocketFactory.applySocketTimeout(underlying, context);
                    underlying.connect(remoteAddress, connectTimeout);
                }
                catch (final SocketTimeoutException ex) {
                    final ConnectTimeoutException cex =
                            new ConnectTimeoutException("Connect to " + socksProxy.toURI() + " timed out");
                    cex.initCause(ex);
                    throw cex;
                }

                // closing the sslSocket closes the underlying socket also (autoClose)
                final Socket sslSocket = getSSLSocketFactory().createSocket(underlying,
                        remoteAddress.getHostName(), remoteAddress.getPort(), true);
                configureSocket((SSLSocket) sslSocket, context);
                connected = true;
                return sslSocket;
            }
            finally {
                if (!connected) {
                    // do not leak the connection to the socks proxy
                    closeQuietly(underlying);
                }
            }
        }

        final Socket sock = socket == null ? createSocket(context) : socket;
        // the TLS handshake is part of the connect
        SocksConnectionSocketFactory.applySocketTimeout(sock, context);
        try {
            return connect(connectTimeout, sock, host, remoteAddress, localAddress, context);
        }
        catch (final IOException e) {
            if (useInsecureSSL_ && "handshake alert:  unrecognized_name".equals(e.getMessage())) {
                setEmptyHostname(host);

                final Socket retrySock = createSocket(context);
                SocksConnectionSocketFactory.applySocketTimeout(retrySock, context);
                return connect(connectTimeout, retrySock, host, remoteAddress, localAddress, context);
            }
            throw e;
        }
    }

    /**
     * HttpClient tries the next address of the host (e.g. localhost is often 127.0.0.1 and ::1) after every
     * {@link SocketTimeoutException}. This is fine if there is no connection. But if the server
     * accepted the connection and only the TLS handshake timed out, this would multiply the timeout.
     */
    private Socket connect(final int connectTimeout, final Socket socket, final HttpHost host,
            final InetSocketAddress remoteAddress, final InetSocketAddress localAddress,
            final HttpContext context) throws IOException {
        try {
            return super.connectSocket(connectTimeout, socket, host, remoteAddress, localAddress, context);
        }
        catch (final SocketTimeoutException e) {
            // still true for a socket closed after the connect
            if (socket.isConnected()) {
                throw new ConnectTimeoutException(e, host, remoteAddress.getAddress());
            }
            throw e;
        }
    }

    private static void closeQuietly(final Socket socket) {
        try {
            socket.close();
        }
        catch (final IOException ignored) {
            // the exception that caused the close is more important
        }
    }

    private static void setEmptyHostname(final HttpHost host) {
        try {
            final Field field = HttpHost.class.getDeclaredField("hostname");
            field.setAccessible(true);
            field.set(host, "");
        }
        catch (final Exception e) {
            throw new RuntimeException(e);
        }
    }

    private javax.net.ssl.SSLSocketFactory getSSLSocketFactory() {
        try {
            final Field field = SSLConnectionSocketFactory.class.getDeclaredField("socketfactory");
            field.setAccessible(true);
            return (javax.net.ssl.SSLSocketFactory) field.get(this);
        }
        catch (final Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static KeyManager[] getKeyManagers(final WebClientOptions options) {
        if (options.getSSLClientCertificateStore() == null) {
            return null;
        }

        try {
            final KeyStore keyStore = options.getSSLClientCertificateStore();
            final KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(
                    KeyManagerFactory.getDefaultAlgorithm());
            keyManagerFactory.init(keyStore, options.getSSLClientCertificatePassword());
            return keyManagerFactory.getKeyManagers();
        }
        catch (final Exception e) {
            throw new RuntimeException(e);
        }
    }
}
