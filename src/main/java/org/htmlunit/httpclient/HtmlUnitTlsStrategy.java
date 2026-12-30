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

import java.security.GeneralSecurityException;
import java.security.KeyStore;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.X509ExtendedTrustManager;

import org.apache.hc.client5.http.ssl.ClientTlsStrategyBuilder;
import org.apache.hc.client5.http.ssl.HostnameVerificationPolicy;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.core5.http.nio.ssl.TlsStrategy;
import org.apache.hc.core5.ssl.SSLContexts;
import org.htmlunit.WebClientOptions;

/**
 * Builds the {@link TlsStrategy} (the SSL/TLS setup of the connections) based on the
 * {@link WebClientOptions}.
 *
 * @author Ronald Brill
 */
public final class HtmlUnitTlsStrategy {

    private HtmlUnitTlsStrategy() {
        // util class
    }

    /**
     * Factory method that builds a new {@link TlsStrategy}.
     *
     * @param options the current WebClientOptions
     * @return the TlsStrategy
     */
    public static TlsStrategy build(final WebClientOptions options) {
        try {
            final String[] sslClientProtocols = options.getSSLClientProtocols();
            final String[] sslClientCipherSuites = options.getSSLClientCipherSuites();

            SSLContext sslContext = options.getSSLContext();
            final ClientTlsStrategyBuilder builder = ClientTlsStrategyBuilder.create();

            if (options.isUseInsecureSSL()) {
                String protocol = options.getSSLInsecureProtocol();
                if (protocol == null) {
                    protocol = "SSL";
                }
                if (sslContext == null) {
                    sslContext = SSLContext.getInstance(protocol);
                    sslContext.init(getKeyManagers(options),
                            new X509ExtendedTrustManager[] {new InsecureTrustManager()}, null);
                }

                builder.setHostVerificationPolicy(HostnameVerificationPolicy.CLIENT)
                        .setHostnameVerifier(NoopHostnameVerifier.INSTANCE);
            }
            else if (sslContext == null) {
                final KeyStore keyStore = options.getSSLClientCertificateStore();
                final char[] keyStorePassword = keyStore == null ? null : options.getSSLClientCertificatePassword();
                final KeyStore trustStore = options.getSSLTrustStore();

                sslContext = SSLContexts.custom()
                        .loadKeyMaterial(keyStore, keyStorePassword)
                        .loadTrustMaterial(trustStore, null)
                        .build();
            }

            builder.setSslContext(sslContext);
            if (sslClientProtocols != null) {
                builder.setTlsVersions(sslClientProtocols);
            }
            if (sslClientCipherSuites != null) {
                builder.setCiphers(sslClientCipherSuites);
            }
            return builder.buildAsync();
        }
        catch (final GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("PMD.ReturnEmptyCollectionRatherThanNull") // null means the default key managers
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
        catch (final GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
