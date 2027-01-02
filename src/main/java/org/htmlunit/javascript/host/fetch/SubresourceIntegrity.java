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
package org.htmlunit.javascript.host.fetch;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

import org.apache.commons.io.IOUtils;
import org.htmlunit.WebResponse;
import org.htmlunit.html.DomElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * The check of the integrity metadata (subresource integrity).
 *
 * @see <a href="https://w3c.github.io/webappsec-subresource-integrity/">Subresource Integrity</a>
 * @author Ronald Brill
 * @author koumei7s (github.com/koumei7s)
 */
public final class SubresourceIntegrity {

    private static final Logger LOG = LoggerFactory.getLogger(SubresourceIntegrity.class);

    // ordered by strength
    private static final String[] ALGORITHMS = {"sha256", "sha384", "sha512"};
    private static final String[] JAVA_ALGORITHMS = {"SHA-256", "SHA-384", "SHA-512"};

    private SubresourceIntegrity() {
        // util class
    }

    /**
     * Checks the response of a script or link element against the {@code integrity} attribute of the element.
     * The content of a response that is not CORS-same-origin can't be checked, therefore such a response is
     * not allowed if the attribute has a supported hash. A response that is not allowed is logged.
     *
     * @param element the element that loads the response
     * @param response the (successful) response
     * @param corsSameOrigin whether the response is CORS-same-origin
     *        (see {@link CorsLoader#isCorsSameOrigin})
     * @return {@code true} if the element may use the response
     * @throws IOException if the content can't be read
     */
    public static boolean isAllowed(final DomElement element, final WebResponse response,
            final boolean corsSameOrigin) throws IOException {
        final Metadata metadata = parse(element.getAttributeDirect("integrity"));
        if (metadata == null) {
            return true;
        }

        final String reason;
        if (!corsSameOrigin) {
            reason = "the content of another origin can't be checked without CORS";
        }
        else {
            // the hash is the one of the decoded response body, including the byte order mark
            try (InputStream in = response.getContentAsStream()) {
                if (metadata.matches(in == null ? new byte[0] : IOUtils.toByteArray(in))) {
                    return true;
                }
            }
            reason = "the content does not match";
        }

        if (LOG.isWarnEnabled()) {
            LOG.warn("The integrity check of the " + element.getTagName() + " element for '"
                    + response.getWebRequest().getUrl() + "' failed: " + reason + ".");
        }
        return false;
    }

    /**
     * Checks the content against the integrity metadata.
     *
     * @param metadata the integrity metadata (e.g. 'sha384-abc... sha512-def...')
     * @param content the content
     * @return {@code true} if the content matches the metadata (or the metadata has no supported hash)
     * @see <a href="https://w3c.github.io/webappsec-subresource-integrity/#does-response-match-metadatalist">
     *     Subresource Integrity - Do bytes match metadataList?</a>
     */
    static boolean matches(final String metadata, final byte[] content) {
        final Metadata parsed = parse(metadata);
        return parsed == null || parsed.matches(content == null ? new byte[0] : content);
    }

    /**
     * Parses the integrity metadata.
     *
     * @param metadata the integrity metadata
     * @return the hashes of the strongest algorithm or {@code null} if there is no supported hash
     */
    private static Metadata parse(final String metadata) {
        // the hashes of the strongest algorithm
        int strongest = -1;
        final List<String> expected = new ArrayList<>();

        for (final String token : metadata.trim().split("[ \\t\\n\\f\\r]+")) {
            String expression = token;
            final int question = expression.indexOf('?');
            if (question > -1) {
                expression = expression.substring(0, question);
            }
            final int dash = expression.indexOf('-');
            if (dash < 1) {
                continue;
            }

            final String algorithm = expression.substring(0, dash).toLowerCase(Locale.ROOT);
            int index = -1;
            for (int i = 0; i < ALGORITHMS.length; i++) {
                if (ALGORITHMS[i].equals(algorithm)) {
                    index = i;
                    break;
                }
            }
            if (index < 0) {
                continue;
            }

            if (index > strongest) {
                strongest = index;
                expected.clear();
            }
            if (index == strongest) {
                expected.add(normalizeBase64(expression.substring(dash + 1)));
            }
        }

        return strongest < 0 ? null : new Metadata(JAVA_ALGORITHMS[strongest], expected);
    }

    /**
     * The supported part of the integrity metadata.
     *
     * @param algorithm the java name of the strongest algorithm
     * @param hashes the normalized hashes for this algorithm
     */
    private record Metadata(String algorithm, List<String> hashes) {
        boolean matches(final byte[] content) {
            try {
                final MessageDigest digest = MessageDigest.getInstance(algorithm);
                return hashes.contains(normalizeBase64(Base64.getEncoder().encodeToString(digest.digest(content))));
            }
            catch (final NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /**
     * Normalizes the hash value; the value may be base64 or base64url encoded and the padding is optional.
     *
     * @param value the value
     * @return the normalized value
     */
    private static String normalizeBase64(final String value) {
        String result = value.replace('-', '+').replace('_', '/');
        while (result.endsWith("=")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
