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

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * A minimal CBOR (RFC 8949) encoder supporting the types used by WebAuthn
 * (integers, byte strings, text strings, arrays, maps and booleans).
 * Maps are written in the CTAP2 canonical order (shorter encoded keys first, then bytewise).
 *
 * @author Ronald Brill
 */
final class CborEncoder {

    private static final int MAJOR_UNSIGNED = 0;
    private static final int MAJOR_NEGATIVE = 1;
    private static final int MAJOR_BYTES = 2;
    private static final int MAJOR_TEXT = 3;
    private static final int MAJOR_ARRAY = 4;
    private static final int MAJOR_MAP = 5;

    private static final int FALSE = 0xF4;
    private static final int TRUE = 0xF5;

    private CborEncoder() {
        // util class
    }

    /**
     * Encodes the given value.
     * @param value a {@link Long}, {@link Integer}, {@code byte[]}, {@link String}, {@link Boolean},
     *        {@link List} or {@link Map} (of these types)
     * @return the CBOR encoding
     */
    static byte[] encode(final Object value) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        write(out, value);
        return out.toByteArray();
    }

    private static void write(final ByteArrayOutputStream out, final Object value) {
        if (value instanceof Integer i) {
            writeInteger(out, i.longValue());
        }
        else if (value instanceof Long l) {
            writeInteger(out, l);
        }
        else if (value instanceof byte[] bytes) {
            writeHead(out, MAJOR_BYTES, bytes.length);
            out.writeBytes(bytes);
        }
        else if (value instanceof String text) {
            final byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            writeHead(out, MAJOR_TEXT, bytes.length);
            out.writeBytes(bytes);
        }
        else if (value instanceof Boolean b) {
            out.write(b ? TRUE : FALSE);
        }
        else if (value instanceof List<?> list) {
            writeHead(out, MAJOR_ARRAY, list.size());
            for (final Object item : list) {
                write(out, item);
            }
        }
        else if (value instanceof Map<?, ?> map) {
            writeMap(out, map);
        }
        else {
            throw new IllegalArgumentException("Unsupported type for CBOR encoding: "
                    + (value == null ? "null" : value.getClass().getName()));
        }
    }

    private static void writeMap(final ByteArrayOutputStream out, final Map<?, ?> map) {
        final List<byte[][]> entries = new ArrayList<>(map.size());
        for (final Map.Entry<?, ?> entry : map.entrySet()) {
            entries.add(new byte[][] {encode(entry.getKey()), encode(entry.getValue())});
        }
        entries.sort((e1, e2) -> {
            final byte[] key1 = e1[0];
            final byte[] key2 = e2[0];
            if (key1.length != key2.length) {
                return Integer.compare(key1.length, key2.length);
            }
            return Arrays.compareUnsigned(key1, key2);
        });

        writeHead(out, MAJOR_MAP, map.size());
        for (final byte[][] entry : entries) {
            out.writeBytes(entry[0]);
            out.writeBytes(entry[1]);
        }
    }

    private static void writeInteger(final ByteArrayOutputStream out, final long value) {
        if (value >= 0) {
            writeHead(out, MAJOR_UNSIGNED, value);
        }
        else {
            // -1 is encoded as 0, -2 as 1 ...
            writeHead(out, MAJOR_NEGATIVE, -1 - value);
        }
    }

    private static void writeHead(final ByteArrayOutputStream out, final int majorType, final long value) {
        final int major = majorType << 5;
        if (value < 24) {
            out.write(major | (int) value);
        }
        else if (value < 0x100) {
            out.write(major | 24);
            out.write((int) value);
        }
        else if (value < 0x10000) {
            out.write(major | 25);
            writeBigEndian(out, value, 2);
        }
        else if (value < 0x100000000L) {
            out.write(major | 26);
            writeBigEndian(out, value, 4);
        }
        else {
            out.write(major | 27);
            writeBigEndian(out, value, 8);
        }
    }

    private static void writeBigEndian(final ByteArrayOutputStream out, final long value, final int length) {
        for (int i = length - 1; i >= 0; i--) {
            out.write((int) (value >>> (i * 8)) & 0xFF);
        }
    }
}
