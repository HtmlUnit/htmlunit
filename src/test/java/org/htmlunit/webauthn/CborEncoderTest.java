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
package org.htmlunit.webauthn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CborEncoder}; the expected values are from RFC 8949 Appendix A.
 *
 * @author Ronald Brill
 */
public class CborEncoderTest {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void unsignedIntegers() throws Exception {
        assertEquals("00", hex(0));
        assertEquals("17", hex(23));
        assertEquals("1818", hex(24));
        assertEquals("18ff", hex(255));
        assertEquals("190100", hex(256));
        assertEquals("19ffff", hex(65535));
        assertEquals("1a00010000", hex(65536));
        assertEquals("1a000f4240", hex(1000000));
        assertEquals("1b000000e8d4a51000", hex(1000000000000L));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void negativeIntegers() throws Exception {
        assertEquals("20", hex(-1));
        assertEquals("26", hex(-7));
        assertEquals("37", hex(-24));
        assertEquals("3818", hex(-25));
        assertEquals("3863", hex(-100));
        assertEquals("390100", hex(-257));
        assertEquals("3903e7", hex(-1000));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void strings() throws Exception {
        assertEquals("40", hex(new byte[0]));
        assertEquals("4401020304", hex(new byte[] {1, 2, 3, 4}));
        assertEquals("60", hex(""));
        assertEquals("6161", hex("a"));
        assertEquals("6449455446", hex("IETF"));
        assertEquals("62c3bc", hex("ü"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void simpleValues() throws Exception {
        assertEquals("f4", hex(false));
        assertEquals("f5", hex(true));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void arrays() throws Exception {
        assertEquals("80", hex(List.of()));
        assertEquals("83010203", hex(List.of(1, 2, 3)));
        assertEquals("8301820203820405", hex(List.of(1, List.of(2, 3), List.of(4, 5))));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void maps() throws Exception {
        assertEquals("a0", hex(Map.of()));

        final Map<Object, Object> map = new LinkedHashMap<>();
        map.put("b", List.of(2, 3));
        map.put("a", 1);
        assertEquals("a26161016162820203", hex(map));
    }

    /**
     * The CTAP2 canonical order: shorter keys first, then bytewise; integers before text.
     * @throws Exception if the test fails
     */
    @Test
    public void mapsCanonicalOrder() throws Exception {
        final Map<Object, Object> map = new LinkedHashMap<>();
        map.put("authData", 1);
        map.put(-1, 2);
        map.put("fmt", 3);
        map.put(3, 4);
        map.put("attStmt", 5);
        map.put(1, 6);
        assertEquals("a6"
                + "01" + "06"
                + "03" + "04"
                + "20" + "02"
                + "63666d74" + "03"
                + "6761747453746d74" + "05"
                + "686175746844617461" + "01", hex(map));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void unsupportedType() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> CborEncoder.encode(1.5));
        assertThrows(IllegalArgumentException.class, () -> CborEncoder.encode(null));
    }

    private static String hex(final Object value) {
        final StringBuilder hex = new StringBuilder();
        for (final byte b : CborEncoder.encode(value)) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
