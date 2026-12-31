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

import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for {@link ProxyAutoConfigResult}.
 *
 * @author Ronald Brill
 */
public class ProxyAutoConfigResultTest {

    /**
     * @param value the result of the script
     * @param host the expected host
     * @param port the expected port
     * @param scheme the expected scheme
     * @param socks the expected SOCKS flag
     * @throws Exception if the test fails
     */
    @ParameterizedTest
    @CsvSource({
        "PROXY host:8080, host, 8080, , false",
        "PROXY host, host, 80, , false",
        "HTTP host:8080, host, 8080, , false",
        "HTTPS host:8443, host, 8443, https, false",
        "HTTPS host, host, 443, https, false",
        "SOCKS host:1081, host, 1081, , true",
        "SOCKS5 host:1081, host, 1081, , true",
        "SOCKS5 host, host, 1080, , true",
        "' proxy   host:8080 ;DIRECT', host, 8080, , false",
        "PROXY [::1]:8080, ::1, 8080, , false",
        "PROXY [::1], ::1, 80, , false",
        "SOCKS4 a:1; QUIC b:2; PROXY host:8080, host, 8080, , false",
        "PROXY a:b; PROXY :80; PROXY a:0; PROXY a:65536; PROXY; PROXY a b; ;PROXY host:1, host, 1, , false"
    })
    public void proxy(final String value, final String host, final int port, final String scheme,
            final boolean socks) throws Exception {
        Assertions.assertEquals(new ProxyAutoConfigResult(host, port, scheme, socks),
                ProxyAutoConfigResult.parse(value));
    }

    /**
     * @param value the result of the script
     * @throws Exception if the test fails
     */
    @ParameterizedTest
    @ValueSource(strings = {"DIRECT", " direct ;", "DIRECT; PROXY host:8080", "SOCKS4 host:1080; DIRECT", "", " ",
                            "null", "undefined"})
    public void direct(final String value) throws Exception {
        Assertions.assertSame(ProxyAutoConfigResult.DIRECT, ProxyAutoConfigResult.parse(value));
    }

    /**
     * @param value the result of the script
     */
    @ParameterizedTest
    @ValueSource(strings = {"SOCKS4 host:1080", "PROXY", "PROXY host:", "PROXY :8080", "DIRECT host:80",
                            "host:80", ";"})
    public void notSupported(final String value) {
        Assertions.assertThrows(IOException.class, () -> ProxyAutoConfigResult.parse(value));
    }
}
