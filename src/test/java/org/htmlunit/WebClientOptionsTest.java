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

import java.io.File;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.InetAddress;
import java.nio.file.Files;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import javax.net.ssl.SSLContext;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link WebClientOptions}.
 * <p>{@link #changedOptions()} has to change every option; {@link #allOptionsChanged()} and
 * {@link #transientFields()} fail for a new option until it is added there and to
 * {@link #defaults()}.</p>
 *
 * @author Ronald Brill
 * @author Sannidhya TheGuyDangerous (github.com/TheGuyDangerous)
 */
public class WebClientOptionsTest extends SimpleWebTestCase {

    /** The fields that are not serialized. */
    private static final Set<String> TRANSIENT_FIELDS =
            Set.of("sslClientCertificateStore_", "sslTrustStore_", "sslContext_");

    private File tempDir_;

    /**
     * Removes the temp directory.
     *
     * @throws Exception if an error occurs
     */
    @AfterEach
    public void removeTempDir() throws Exception {
        if (tempDir_ != null) {
            FileUtils.deleteDirectory(tempDir_);
        }
    }

    /**
     * The default values of all options.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void defaults() throws Exception {
        final WebClientOptions options = new WebClientOptions();

        assertTrue(options.isJavaScriptEnabled());
        assertTrue(options.isCssEnabled());
        assertTrue(options.isPrintContentOnFailingStatusCode());
        assertTrue(options.isThrowExceptionOnFailingStatusCode());
        assertTrue(options.isThrowExceptionOnScriptError());
        assertFalse(options.isPopupBlockerEnabled());
        assertTrue(options.isRedirectEnabled());
        assertEquals(72, options.getPageRefreshLimit());
        assertNull(options.getTempFileDirectory());

        assertNull(options.getSSLClientCertificateStore());
        assertNull(options.getSSLClientCertificatePassword());
        assertNull(options.getSSLTrustStore());
        assertNull(options.getSSLClientProtocols());
        assertNull(options.getSSLClientCipherSuites());
        assertNull(options.getSSLContext());
        assertFalse(options.isUseInsecureSSL());
        assertNull(options.getSSLInsecureProtocol());

        assertFalse(options.isDoNotTrackEnabled());
        assertEquals("https://www.htmlunit.org/", options.getHomePage());
        assertNull(options.getProxyConfig());
        assertFalse(options.isUseSystemProxyProperties());
        assertEquals(90_000, options.getTimeout());
        assertEquals(-1L, options.getConnectionTimeToLive());

        assertFalse(options.isFileProtocolForXMLHttpRequestsAllowed());

        assertEquals(500 * 1024, options.getMaxInMemory());
        assertEquals(50, options.getHistorySizeLimit());
        assertEquals(Integer.MAX_VALUE, options.getHistoryPageCacheLimit());
        assertNull(options.getLocalAddress());
        assertFalse(options.isDownloadImages());
        assertEquals(1920, options.getScreenWidth());
        assertEquals(1080, options.getScreenHeight());

        assertFalse(options.isGeolocationEnabled());
        assertNull(options.getGeolocation());

        assertEquals(-1, options.getNekoReaderBufferSize());

        assertTrue(options.isWebSocketEnabled());
        assertEquals(-1, options.getWebSocketMaxTextMessageSize());
        assertEquals(-1, options.getWebSocketMaxBinaryMessageSize());

        assertFalse(options.isFetchPolyfillEnabled());
        assertFalse(options.isHtmlFragmentSelfClosingTagsAllowed());

        assertTrue(options.isContentSecurityPolicyEnabled());
        assertTrue(options.isContentSecurityPolicyReportsEnabled());
        assertFalse(options.isLocalFileAccessFromRemotePagesAllowed());
    }

    /**
     * Every option set by a setter is returned by the getter.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void settersAndGetters() throws Exception {
        final WebClientOptions options = changedOptions();
        assertChanged(options);

        // the transient ones
        assertNotNull(options.getSSLClientCertificateStore());
        assertNotNull(options.getSSLTrustStore());
        assertSame(SSLContext.getDefault(), options.getSSLContext());
    }

    /**
     * The default options survive the serialization.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization() throws Exception {
        final WebClientOptions original = new WebClientOptions();
        final WebClientOptions deserialized = roundTrip(original);

        assertSameFields(original, deserialized);
    }

    /**
     * The changed options survive the serialization.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void serializationChanged() throws Exception {
        final WebClientOptions deserialized = roundTrip(changedOptions());

        assertChanged(deserialized);
    }

    /**
     * All (not transient) fields are serialized; the transient fields are {@code null}
     * after the deserialization.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void serializationAllFields() throws Exception {
        final WebClientOptions original = changedOptions();
        final WebClientOptions deserialized = roundTrip(original);

        for (final Field field : optionFields()) {
            if (Modifier.isTransient(field.getModifiers())) {
                assertNull(field.getName(), field.get(deserialized));
            }
            else {
                assertTrue("Field '" + field.getName() + "' not serialized",
                        deepEquals(field.get(original), field.get(deserialized)));
            }
        }
    }

    /**
     * {@link #changedOptions()} changes every option; a new option has to be added there
     * (and to the other tests of this class).
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void allOptionsChanged() throws Exception {
        final WebClientOptions defaults = new WebClientOptions();
        final WebClientOptions changed = changedOptions();

        final List<String> unchanged = new ArrayList<>();
        for (final Field field : optionFields()) {
            if (deepEquals(field.get(defaults), field.get(changed))) {
                unchanged.add(field.getName());
            }
        }
        assertTrue("Options not covered by changedOptions(): " + unchanged, unchanged.isEmpty());
    }

    /**
     * The transient fields are known; a new transient field has to be added to
     * {@link #TRANSIENT_FIELDS} (and handled by the application after the deserialization).
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void transientFields() throws Exception {
        final List<String> transientFields = new ArrayList<>();
        for (final Field field : optionFields()) {
            if (Modifier.isTransient(field.getModifiers())) {
                transientFields.add(field.getName());
            }
        }
        assertEquals(TRANSIENT_FIELDS.size(), transientFields.size());
        assertTrue(transientFields.toString(), TRANSIENT_FIELDS.containsAll(transientFields));
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void serializationSSLContextProvider() throws Exception {
        final WebClientOptions original = new WebClientOptions();
        original.setSSLContext(SSLContext.getDefault());

        final WebClientOptions deserialized = roundTrip(original);

        assertNull(deserialized.getSSLContext());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void serializationSSLTrustStore() throws Exception {
        final WebClientOptions original = new WebClientOptions();

        final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        original.setSSLTrustStore(keyStore);

        final WebClientOptions deserialized = roundTrip(original);

        assertNull(deserialized.getSSLTrustStore());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void sslClientCertificateStore() throws Exception {
        final WebClientOptions original = new WebClientOptions();

        final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        original.setSSLClientCertificateKeyStore(keyStore, "secret".toCharArray());

        final WebClientOptions deserialized = roundTrip(original);

        assertNull(deserialized.getSSLClientCertificateStore());
        Assertions.assertArrayEquals("secret".toCharArray(), deserialized.getSSLClientCertificatePassword());
    }

    /**
     * Returns options with every option changed (using the public setters).
     */
    private WebClientOptions changedOptions() throws Exception {
        final WebClientOptions options = new WebClientOptions();
        options.setJavaScriptEnabled(false);
        options.setCssEnabled(false);
        options.setPrintContentOnFailingStatusCode(false);
        options.setThrowExceptionOnFailingStatusCode(false);
        options.setThrowExceptionOnScriptError(false);
        options.setPopupBlockerEnabled(true);
        options.setRedirectEnabled(false);
        options.setPageRefreshLimit(7);

        tempDir_ = Files.createTempDirectory("htmlunit-options").toFile();
        options.setTempFileDirectory(tempDir_);

        final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        keyStore.load(null, null);
        options.setSSLClientCertificateKeyStore(keyStore, "secret".toCharArray());
        options.setSSLTrustStore(keyStore);
        options.setSSLClientProtocols("TLSv1.3");
        options.setSSLClientCipherSuites("TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384");
        options.setSSLContext(SSLContext.getDefault());
        options.setUseInsecureSSL(true);
        options.setSSLInsecureProtocol("TLSv1.2");

        options.setDoNotTrackEnabled(true);
        options.setHomePage("https://www.example.com/");
        final ProxyConfig proxyConfig = new ProxyConfig("proxy.example.com", 8080, "https", true);
        proxyConfig.addHostsToProxyBypass("localhost.*");
        proxyConfig.setProxyAutoConfigUrl("https://www.example.com/proxy.pac");
        proxyConfig.setProxyAutoConfigContent("function FindProxyForURL(url, host) { return 'DIRECT'; }");
        options.setProxyConfig(proxyConfig);
        options.setUseSystemProxyProperties(true);
        options.setTimeout(1234);
        options.setConnectionTimeToLive(4321L);

        options.setFileProtocolForXMLHttpRequestsAllowed(true);

        options.setMaxInMemory(1000);
        options.setHistorySizeLimit(5);
        options.setHistoryPageCacheLimit(3);
        options.setLocalAddress(InetAddress.getLoopbackAddress());
        options.setDownloadImages(true);
        options.setScreenWidth(800);
        options.setScreenHeight(600);

        options.setGeolocationEnabled(true);
        options.setGeolocation(new WebClientOptions.Geolocation(1d, 2d, 3d, 4d, 5d, 6d, 7d));

        options.setNekoReaderBufferSize(1234567);

        options.setWebSocketEnabled(false);
        options.setWebSocketMaxTextMessageSize(77);
        options.setWebSocketMaxBinaryMessageSize(44);

        options.setFetchPolyfillEnabled(true);
        options.setHtmlFragmentSelfClosingTagsAllowed(true);

        options.setContentSecurityPolicyEnabled(false);
        options.setContentSecurityPolicyReportsEnabled(false);
        options.setLocalFileAccessFromRemotePagesAllowed(true);
        return options;
    }

    /**
     * Checks the values set by {@link #changedOptions()} (without the transient ones).
     */
    private void assertChanged(final WebClientOptions options) throws Exception {
        assertFalse(options.isJavaScriptEnabled());
        assertFalse(options.isCssEnabled());
        assertFalse(options.isPrintContentOnFailingStatusCode());
        assertFalse(options.isThrowExceptionOnFailingStatusCode());
        assertFalse(options.isThrowExceptionOnScriptError());
        assertTrue(options.isPopupBlockerEnabled());
        assertFalse(options.isRedirectEnabled());
        assertEquals(7, options.getPageRefreshLimit());
        assertEquals(tempDir_, options.getTempFileDirectory());

        Assertions.assertArrayEquals("secret".toCharArray(), options.getSSLClientCertificatePassword());
        Assertions.assertArrayEquals(new String[] {"TLSv1.3"}, options.getSSLClientProtocols());
        Assertions.assertArrayEquals(new String[] {"TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384"},
                options.getSSLClientCipherSuites());
        assertTrue(options.isUseInsecureSSL());
        assertEquals("TLSv1.2", options.getSSLInsecureProtocol());

        assertTrue(options.isDoNotTrackEnabled());
        assertEquals("https://www.example.com/", options.getHomePage());
        final ProxyConfig proxyConfig = options.getProxyConfig();
        assertEquals("proxy.example.com", proxyConfig.getProxyHost());
        assertEquals(8080, proxyConfig.getProxyPort());
        assertEquals("https", proxyConfig.getProxyScheme());
        assertTrue(proxyConfig.isSocksProxy());
        assertTrue(proxyConfig.shouldBypassProxy("localhost"));
        assertFalse(proxyConfig.shouldBypassProxy("www.example.com"));
        assertEquals("https://www.example.com/proxy.pac", proxyConfig.getProxyAutoConfigUrl());
        assertEquals("function FindProxyForURL(url, host) { return 'DIRECT'; }",
                proxyConfig.getProxyAutoConfigContent());
        assertTrue(options.isUseSystemProxyProperties());
        assertEquals(1234, options.getTimeout());
        assertEquals(4321L, options.getConnectionTimeToLive());

        assertTrue(options.isFileProtocolForXMLHttpRequestsAllowed());

        assertEquals(1000, options.getMaxInMemory());
        assertEquals(5, options.getHistorySizeLimit());
        assertEquals(3, options.getHistoryPageCacheLimit());
        assertEquals(InetAddress.getLoopbackAddress(), options.getLocalAddress());
        assertTrue(options.isDownloadImages());
        assertEquals(800, options.getScreenWidth());
        assertEquals(600, options.getScreenHeight());

        assertTrue(options.isGeolocationEnabled());
        final WebClientOptions.Geolocation geolocation = options.getGeolocation();
        assertEquals(1d, geolocation.getLatitude());
        assertEquals(2d, geolocation.getLongitude());
        assertEquals(3d, geolocation.getAccuracy());
        assertEquals(4d, geolocation.getAltitude());
        assertEquals(5d, geolocation.getAltitudeAccuracy());
        assertEquals(6d, geolocation.getHeading());
        assertEquals(7d, geolocation.getSpeed());

        assertEquals(1234567, options.getNekoReaderBufferSize());

        assertFalse(options.isWebSocketEnabled());
        assertEquals(77, options.getWebSocketMaxTextMessageSize());
        assertEquals(44, options.getWebSocketMaxBinaryMessageSize());

        assertTrue(options.isFetchPolyfillEnabled());
        assertTrue(options.isHtmlFragmentSelfClosingTagsAllowed());

        assertFalse(options.isContentSecurityPolicyEnabled());
        assertFalse(options.isContentSecurityPolicyReportsEnabled());
        assertTrue(options.isLocalFileAccessFromRemotePagesAllowed());
    }

    private static WebClientOptions roundTrip(final WebClientOptions options) {
        final byte[] bytes = SerializationUtils.serialize(options);
        return SerializationUtils.deserialize(bytes);
    }

    /**
     * Returns the instance fields of {@link WebClientOptions} (accessible).
     */
    private static List<Field> optionFields() {
        final List<Field> fields = new ArrayList<>();
        for (final Field field : WebClientOptions.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
                field.setAccessible(true);
                fields.add(field);
            }
        }
        return fields;
    }

    private void assertSameFields(final WebClientOptions expected, final WebClientOptions actual)
            throws Exception {
        for (final Field field : optionFields()) {
            assertTrue("Field '" + field.getName() + "' differs",
                    deepEquals(field.get(expected), field.get(actual)));
        }
    }

    /**
     * Compares two values; arrays, collections and maps by their content, patterns by
     * their regular expression and objects of classes without equals() (e.g. ProxyConfig)
     * by their fields.
     */
    private static boolean deepEquals(final Object expected, final Object actual) throws Exception {
        if (expected == actual) {
            return true;
        }
        if (expected == null || actual == null || expected.getClass() != actual.getClass()) {
            return false;
        }

        if (expected.getClass().isArray()) {
            final int length = Array.getLength(expected);
            if (length != Array.getLength(actual)) {
                return false;
            }
            for (int i = 0; i < length; i++) {
                if (!deepEquals(Array.get(expected, i), Array.get(actual, i))) {
                    return false;
                }
            }
            return true;
        }
        if (expected instanceof Pattern pattern) {
            return pattern.pattern().equals(((Pattern) actual).pattern());
        }
        if (expected instanceof Map<?, ?> map) {
            final Map<?, ?> other = (Map<?, ?>) actual;
            if (map.size() != other.size()) {
                return false;
            }
            for (final Map.Entry<?, ?> entry : map.entrySet()) {
                if (!other.containsKey(entry.getKey())
                        || !deepEquals(entry.getValue(), other.get(entry.getKey()))) {
                    return false;
                }
            }
            return true;
        }
        if (expected instanceof Collection<?> collection) {
            final Collection<?> other = (Collection<?>) actual;
            if (collection.size() != other.size()) {
                return false;
            }
            final Iterator<?> it = other.iterator();
            for (final Object o : collection) {
                if (!deepEquals(o, it.next())) {
                    return false;
                }
            }
            return true;
        }

        final Class<?> clazz = expected.getClass();
        if (clazz.getName().startsWith("org.htmlunit.")) {
            for (final Field field : clazz.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    if (!deepEquals(field.get(expected), field.get(actual))) {
                        return false;
                    }
                }
            }
            return true;
        }
        return expected.equals(actual);
    }
}
