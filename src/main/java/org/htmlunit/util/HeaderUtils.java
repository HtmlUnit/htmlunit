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
package org.htmlunit.util;

import java.util.ArrayList;
import java.util.List;

import org.htmlunit.HttpHeader;
import org.htmlunit.WebResponse;

/**
 * Utility class for HTTP header analysis.
 *
 * @author Anton Demydenko
 * @author Lai Quang Duong
 * @author Ronald Brill
 * @author Enez Meriç Karakaya
 */
public final class HeaderUtils {

    private static final String CACHE_CONTROL_PRIVATE = "private";
    private static final String CACHE_CONTROL_PUBLIC = "public";
    private static final String CACHE_CONTROL_NO_STORE = "no-store";
    private static final String CACHE_CONTROL_NO_CACHE = "no-cache";
    private static final String CACHE_CONTROL_MAX_AGE = "max-age";
    private static final String CACHE_CONTROL_S_MAXAGE = "s-maxage";
    private static final String CACHE_CONTROL_MUST_REVALIDATE = "must-revalidate";
    // RFC 9111 1.2.2: the value to use for delta-seconds that are too large
    private static final long MAX_DELTA_SECONDS = 2_147_483_648L;

    private HeaderUtils() {
        // utility class
    }

    /**
     * Returns whether the {@code Cache-Control} header is present and contains the {@code private} directive.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Cache-Control} header contains {@code private}
     */
    public static boolean containsPrivate(final WebResponse response) {
        return containsCacheControlValue(response, CACHE_CONTROL_PRIVATE);
    }

    /**
     * Returns whether the {@code Cache-Control} header is present and contains the {@code public} directive.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Cache-Control} header contains {@code public}
     */
    public static boolean containsPublic(final WebResponse response) {
        return containsCacheControlValue(response, CACHE_CONTROL_PUBLIC);
    }

    /**
     * Returns whether the {@code Cache-Control} header is present and contains the {@code no-store} directive.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Cache-Control} header contains {@code no-store}
     */
    public static boolean containsNoStore(final WebResponse response) {
        return containsCacheControlValue(response, CACHE_CONTROL_NO_STORE);
    }

    /**
     * Returns whether the {@code Cache-Control} header is present and contains the {@code no-cache} directive.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Cache-Control} header contains {@code no-cache}
     */
    public static boolean containsNoCache(final WebResponse response) {
        return containsCacheControlValue(response, CACHE_CONTROL_NO_CACHE);
    }

    /**
     * Returns whether the {@code ETag} header is present.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code ETag} header is present
     */
    public static boolean containsETag(final WebResponse response) {
        return response.getResponseHeaderValue(HttpHeader.ETAG) != null;
    }

    /**
     * Returns whether the {@code Last-Modified} header is present.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Last-Modified} header is present
     */
    public static boolean containsLastModified(final WebResponse response) {
        return response.getResponseHeaderValue(HttpHeader.LAST_MODIFIED) != null;
    }

    /**
     * Returns whether the {@code Cache-Control} header is present and contains the {@code s-maxage} directive.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Cache-Control} header contains {@code s-maxage}
     */
    public static boolean containsSMaxage(final WebResponse response) {
        return containsCacheControlValue(response, CACHE_CONTROL_S_MAXAGE);
    }

    /**
     * Returns whether the {@code Cache-Control} header is present and contains the {@code max-age} directive.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Cache-Control} header contains {@code max-age}
     */
    public static boolean containsMaxAge(final WebResponse response) {
        return containsCacheControlValue(response, CACHE_CONTROL_MAX_AGE);
    }

    /**
     * Returns whether the {@code Cache-Control} header is present and contains
     * either the {@code max-age} or the {@code s-maxage} directive.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Cache-Control} header contains {@code max-age} or {@code s-maxage}
     */
    public static boolean containsMaxAgeOrSMaxage(final WebResponse response) {
        return containsMaxAge(response) || containsSMaxage(response);
    }

    /**
     * Returns the value of the {@code s-maxage} directive, or {@code 0} if it is absent.
     * Values greater than 2147483648 (2^31) are limited to 2147483648.
     *
     * @param response the {@link WebResponse} to check
     * @return the value of the {@code s-maxage} directive in seconds (at most 2147483648), or {@code 0}
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-1.2.2">RFC 9111 - Delta Seconds</a>
     */
    public static long sMaxage(final WebResponse response) {
        return parseDeltaSeconds(getCacheControlValue(response, CACHE_CONTROL_S_MAXAGE));
    }

    /**
     * Returns the value of the {@code max-age} directive, or {@code 0} if it is absent.
     * Values greater than 2147483648 (2^31) are limited to 2147483648.
     *
     * @param response the {@link WebResponse} to check
     * @return the value of the {@code max-age} directive in seconds (at most 2147483648), or {@code 0}
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-1.2.2">RFC 9111 - Delta Seconds</a>
     */
    public static long maxAge(final WebResponse response) {
        return parseDeltaSeconds(getCacheControlValue(response, CACHE_CONTROL_MAX_AGE));
    }

    /**
     * Returns whether the {@code Cache-Control} header is present and contains the
     * {@code must-revalidate} directive.
     *
     * @param response the {@link WebResponse} to check
     * @return {@code true} if the {@code Cache-Control} header contains {@code must-revalidate}
     */
    public static boolean containsMustRevalidate(final WebResponse response) {
        return containsCacheControlValue(response, CACHE_CONTROL_MUST_REVALIDATE);
    }

    /**
     * Returns the value of the {@code Age} header.
     * Values greater than 2147483648 (2^31) are limited to 2147483648.
     *
     * @param response the {@link WebResponse} to check
     * @return the value of the {@code Age} header in seconds (at most 2147483648), or {@code 0}
     *         if there is no (valid) value
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-5.1">RFC 9111 - Age</a>
     */
    public static long age(final WebResponse response) {
        return parseDeltaSeconds(response.getResponseHeaderValue(HttpHeader.AGE));
    }

    /**
     * Returns the members of a list based header (e.g. {@code Vary} or {@code Cache-Control}). If the header
     * is sent more than once, then the members of all of them are returned.
     *
     * @param response the {@link WebResponse} to check
     * @param headerName the name of the header
     * @return the members, without surrounding whitespace
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9110#section-5.6.1">RFC 9110 - Lists</a>
     */
    public static List<String> getHeaderTokens(final WebResponse response, final String headerName) {
        final List<String> tokens = new ArrayList<>();
        for (final NameValuePair header : response.getResponseHeaders()) {
            if (headerName.equalsIgnoreCase(header.getName())) {
                addTokens(header.getValue(), tokens);
            }
        }
        return tokens;
    }

    private static void addTokens(final String value, final List<String> tokens) {
        if (value == null) {
            return;
        }

        // a comma inside of a quoted string is not a separator
        boolean quoted = false;
        int start = 0;
        for (int i = 0; i <= value.length(); i++) {
            final char c = i == value.length() ? ',' : value.charAt(i);
            if (c == '"') {
                quoted = !quoted;
            }
            else if (c == ',' && (!quoted || i == value.length())) {
                final String token = value.substring(start, i).trim();
                if (!token.isEmpty()) {
                    tokens.add(token);
                }
                start = i + 1;
            }
        }
    }

    /**
     * Returns the value of the {@code Cache-Control} directive. The names of the directives
     * are case insensitive and the value may be quoted (RFC 9111 5.2).
     *
     * @param response the {@link WebResponse} to check
     * @param name the (lower case) name of the directive
     * @return the value of the (first) directive with this name, an empty string if there is no value,
     *         or {@code null} if there is no such directive
     */
    private static String getCacheControlValue(final WebResponse response, final String name) {
        for (final String directive : getHeaderTokens(response, HttpHeader.CACHE_CONTROL)) {
            final int index = directive.indexOf('=');
            final String directiveName = index < 0 ? directive : directive.substring(0, index).trim();
            if (name.equalsIgnoreCase(directiveName)) {
                return index < 0 ? "" : directive.substring(index + 1).trim();
            }
        }
        return null;
    }

    private static boolean containsCacheControlValue(final WebResponse response, final String name) {
        return getCacheControlValue(response, name) != null;
    }

    /**
     * Parses the value as non-negative number of seconds.
     *
     * @param value the value
     * @return the number of seconds (at most {@link #MAX_DELTA_SECONDS}),
     *         or {@code 0} if there is no (valid) value
     */
    private static long parseDeltaSeconds(final String value) {
        if (value == null) {
            return 0;
        }

        String digits = value.trim();
        if (digits.length() > 1 && digits.startsWith("\"") && digits.endsWith("\"")) {
            digits = digits.substring(1, digits.length() - 1);
        }
        if (digits.isEmpty() || !digits.chars().allMatch(c -> c >= '0' && c <= '9')) {
            return 0;
        }

        try {
            return Math.min(Long.parseLong(digits), MAX_DELTA_SECONDS);
        }
        catch (final NumberFormatException e) {
            // only digits, therefore the value does not fit into a long
            return MAX_DELTA_SECONDS;
        }
    }
}
