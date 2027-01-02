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
package org.htmlunit.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implementation of the common microsyntaxes and algorithms of the HTML Standard.
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/common-microsyntaxes.html">
 *     HTML Standard - Common microsyntaxes</a>
 *
 * @author Ronald Brill
 */
public final class HtmlUtils {

    /** The result of {@link #parse(String)} if the string is not a number. */
    private static final long ERROR = Long.MIN_VALUE;

    /** All the values greater than this are out of the range of all the attributes, there is no need to be precise. */
    private static final long LIMIT = Integer.MAX_VALUE + 2L;

    private static final Pattern FLOATING_POINT_PATTERN =
            Pattern.compile("-?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");
    private static final Pattern DIMENSION_PATTERN = Pattern.compile("[ \\t\\n\\f\\r]*+([0-9]++(?:\\.[0-9]++)?+)");

    /**
     * Disallow instantiation of this class.
     */
    private HtmlUtils() {
        // Empty.
    }

    /**
     * Parses the string using the 'rules for parsing integers'. Leading (ASCII) white space, one leading sign and
     * everything after the digits are ignored. This is used for all the attributes of the type long.
     *
     * @param value the string to parse; may be {@code null}
     * @param defaultValue the value to return if there is no number or the number is out of the {@code int} range
     * @return the parsed integer, or {@code defaultValue}
     *
     * @see <a href="https://html.spec.whatwg.org/multipage/common-microsyntaxes.html#rules-for-parsing-integers">
     *     HTML Standard - Rules for parsing integers</a>
     */
    public static int parseInteger(final String value, final int defaultValue) {
        final long result = parse(value);
        return result < Integer.MIN_VALUE || result > Integer.MAX_VALUE ? defaultValue : (int) result;
    }

    /**
     * Parses the string using the 'rules for parsing non-negative integers'; these are the rules from
     * {@link #parseInteger(String, int)} but a negative number is an error ("-0" is valid).
     * This is used e.g. for the width and the height of a canvas, maxlength, minlength, and the size of a select.
     *
     * @param value the string to parse; may be {@code null}
     * @param defaultValue the value to return if there is no number, the number is negative or greater
     *        than 2147483647
     * @return the parsed integer, or {@code defaultValue}
     *
     * @see <a href=
     *     "https://html.spec.whatwg.org/multipage/common-microsyntaxes.html#rules-for-parsing-non-negative-integers">
     *     HTML Standard - Rules for parsing non-negative integers</a>
     */
    public static int parseNonNegativeInteger(final String value, final int defaultValue) {
        final long result = parse(value);
        return result < 0 || result > Integer.MAX_VALUE ? defaultValue : (int) result;
    }

    /**
     * Same as {@link #parseNonNegativeInteger(String, int)} but zero is also an error. This is used for the
     * attributes 'limited to only positive numbers' (e.g. the size of an input or cols and rows of a textarea).
     *
     * @param value the string to parse; may be {@code null}
     * @param defaultValue the value to return if there is no number, the number is less than one or greater
     *        than 2147483647
     * @return the parsed integer, or {@code defaultValue}
     */
    public static int parsePositiveInteger(final String value, final int defaultValue) {
        final int result = parseNonNegativeInteger(value, defaultValue);
        return result == 0 ? defaultValue : result;
    }

    /**
     * Parses the string using the 'rules for parsing non-negative integers' for an attribute 'clamped to the range'.
     * In contrast to {@link #parseNonNegativeInteger(String, int)} a number that is too large is not an error. This is
     * used for colspan, rowspan, and span.
     *
     * @param value the string to parse; may be {@code null}
     * @param min the minimum; returned for all numbers (not negative) less than the minimum
     * @param max the maximum; returned for all numbers greater than the maximum
     * @param defaultValue the value to return if there is no number or the number is negative
     * @return the parsed integer, or {@code defaultValue}
     *
     * @see <a href="https://html.spec.whatwg.org/multipage/common-dom-interfaces.html#clamped-to-the-range">
     *     HTML Standard - Clamped to the range</a>
     */
    public static int parseNonNegativeIntegerClamped(final String value, final int min, final int max,
            final int defaultValue) {
        final long result = parse(value);
        return result < 0 ? defaultValue : (int) Math.max(min, Math.min(max, result));
    }

    /**
     * Parses a length in pixels using the 'rules for parsing dimension values' (e.g. the width of an image);
     * leading white space and everything after the number is ignored.
     *
     * @param value the string to parse; may be {@code null}
     * @param defaultValue the value to return if this is not a number or if this is a percentage
     * @return the parsed number, or {@code defaultValue}
     *
     * @see <a href="https://html.spec.whatwg.org/multipage/common-microsyntaxes.html#rules-for-parsing-dimension-values">
     *     HTML Standard - Rules for parsing dimension values</a>
     */
    public static double parseNonNegativePixelLength(final String value, final double defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        final Matcher matcher = DIMENSION_PATTERN.matcher(value);
        if (!matcher.lookingAt() || matcher.end() < value.length() && value.charAt(matcher.end()) == '%') {
            return defaultValue;
        }
        return Double.parseDouble(matcher.group(1));
    }

    /**
     * Parses a 'valid floating-point number'; in contrast to {@link Double#parseDouble(String)} white space, a leading
     * '+', a trailing '.', the suffixes 'd' and 'f', hexadecimal numbers, 'NaN', and 'Infinity' are not valid.
     * This is used for the values of number and range inputs.
     *
     * @param value the string to parse; may be {@code null}
     * @param defaultValue the value to return if this is not a valid number or the number is out of
     *        the {@code double} range
     * @return the parsed number, or {@code defaultValue}
     *
     * @see <a href="https://html.spec.whatwg.org/multipage/common-microsyntaxes.html#valid-floating-point-number">
     *     HTML Standard - Valid floating-point number</a>
     */
    public static double parseValidFloatingPointNumber(final String value, final double defaultValue) {
        if (value == null || !FLOATING_POINT_PATTERN.matcher(value).matches()) {
            return defaultValue;
        }
        final double result = Double.parseDouble(value);
        return Double.isInfinite(result) ? defaultValue : result;
    }

    /**
     * Parses the string using the 'rules for parsing integers'.
     *
     * @param value the string to parse; may be {@code null}
     * @return the number (numbers out of the int range are not precise, but always out of the range)
     *         or {@link #ERROR}
     */
    private static long parse(final String value) {
        if (value == null) {
            return ERROR;
        }

        final int length = value.length();
        int index = 0;
        while (index < length && isAsciiWhitespace(value.charAt(index))) {
            index++;
        }

        boolean negative = false;
        if (index < length && (value.charAt(index) == '-' || value.charAt(index) == '+')) {
            negative = value.charAt(index) == '-';
            index++;
        }

        if (index == length || !isAsciiDigit(value.charAt(index))) {
            return ERROR;
        }

        long result = 0;
        while (index < length && isAsciiDigit(value.charAt(index))) {
            result = Math.min(LIMIT, result * 10 + value.charAt(index) - '0');
            index++;
        }
        return negative ? -result : result;
    }

    private static boolean isAsciiWhitespace(final char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\f' || c == '\r';
    }

    private static boolean isAsciiDigit(final char c) {
        return c >= '0' && c <= '9';
    }
}
