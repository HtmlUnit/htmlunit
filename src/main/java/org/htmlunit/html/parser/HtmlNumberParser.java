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
package org.htmlunit.html.parser;

import java.math.BigDecimal;

/**
 * Utility methods for parsing HTML floating-point numbers.
 * <p>
 * This parser implements the syntax defined by the HTML Standard for
 * <em>valid floating-point numbers</em>, which is used by elements such as
 * {@code <input type="number">}. The accepted syntax differs from both
 * Java number literals and JavaScript numeric literals.
 * </p>
 * <p>
 * In particular:
 * </p>
 * <ul>
 *   <li>only ASCII digits ({@code 0-9}) are accepted,</li>
 *   <li>hexadecimal, binary, and octal notation are not supported,</li>
 *   <li>{@code NaN} and {@code Infinity} are rejected, and</li>
 *   <li>leading or trailing whitespace is not permitted.</li>
 * </ul>
 *
 * @author Ronald Brill
 */
public final class HtmlNumberParser {

    /**
     * Utility class; no instances.
     */
    private HtmlNumberParser() {
    }

    /**
     * Returns whether the supplied string is a valid HTML floating-point number.
     * <p>
     * This method validates the complete input according to the HTML floating-point
     * number grammar. A value is considered valid only if it can be parsed
     * completely; partial matches are rejected.
     * </p>
     *
     * @param value the string to validate
     * @param acceptLeadingPlus set this to true to accept strings like "+7"
     * @param acceptDotAtEnd set this to true to accept strings like "1."
     * @return {@code true} if the supplied string is a valid HTML floating-point
     *         number; {@code false} otherwise
     * @see #parse(String, boolean, boolean)
     */
    public static boolean isValid(final String value, final boolean acceptLeadingPlus, final boolean acceptDotAtEnd) {
        return parse(value, acceptLeadingPlus, acceptDotAtEnd) != null;
    }

    /**
     * Parses the supplied string as an HTML floating-point number.
     * <p>
     * If the input is syntactically valid, its numeric value is returned as a
     * {@link BigDecimal}. Otherwise {@code null} is returned.
     * </p>
     * <p>
     * This method performs syntax validation only. It does not apply any
     * additional constraints that may be imposed by individual HTML algorithms
     * or form controls.
     * </p>
     *
     * @param value the string to parse
     * @param acceptLeadingPlus set this to true to accept strings like "+7"
     * @param acceptDotAtEnd set this to true to accept strings like "1."
     * @return the parsed value, or {@code null} if the supplied string is not a
     *         valid HTML floating-point number
     */
    public static BigDecimal parse(final String value, final boolean acceptLeadingPlus, final boolean acceptDotAtEnd) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        int pos = 0;
        final int len = value.length();

        final StringBuilder normalized = new StringBuilder(len + 5);

        // sign
        final char sign = value.charAt(pos);
        if (sign == '-') {
            normalized.append(sign);
            pos++;
            if (pos == len) {
                return null;
            }
        }
        else if (acceptLeadingPlus && sign == '+') {
            normalized.append(sign);
            pos++;
            if (pos == len) {
                return null;
            }
        }

        boolean digits = false;

        while (pos < len) {
            final char ch = value.charAt(pos);
            if (ch >= '0' && ch <= '9') {
                digits = true;
                normalized.append(ch);
                pos++;
            }
            else {
                break;
            }
        }

        if (pos < len && value.charAt(pos) == '.') {
            normalized.append('.');
            pos++;

            while (pos < len) {
                final char ch = value.charAt(pos);
                if (ch >= '0' && ch <= '9') {
                    digits = true;
                    normalized.append(ch);
                    pos++;
                }
                else {
                    break;
                }
            }
        }

        if (!digits) {
            return null;
        }

        if (pos < len && (value.charAt(pos) == 'e' || value.charAt(pos) == 'E')) {
            normalized.append('E');
            pos++;

            if (pos == len) {
                return null;
            }

            if (value.charAt(pos) == '+' || value.charAt(pos) == '-') {
                normalized.append(value.charAt(pos++));
                if (pos == len) {
                    return null;
                }
            }

            boolean exponentDigits = false;

            while (pos < len) {
                final char ch = value.charAt(pos);
                if (ch >= '0' && ch <= '9') {
                    exponentDigits = true;
                    normalized.append(ch);
                    pos++;
                }
                else {
                    break;
                }
            }

            if (!exponentDigits) {
                return null;
            }
        }

        if (pos != len) {
            return null;
        }

        if (!acceptDotAtEnd
                && pos > 0 && value.charAt(pos - 1) == '.') {
            return null;
        }

        try {
            return new BigDecimal(normalized.toString());
        }
        catch (final NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parses the supplied string using the HTML Standard
     * rules for parsing floating-point number values (see
     * https://html.spec.whatwg.org/multipage/common-microsyntaxes.html#rules-for-parsing-floating-point-number-values).
     * <p>
     * In contrast to {@link #parse(String, boolean, boolean)} these rules are lenient:
     * leading ASCII whitespace and a leading '+' are skipped, the parsing stops at the
     * first character that does not fit and the rest of the string is ignored
     * (e.g. "5px" is parsed as 5). These are the rules used for reflecting
     * attributes like the value of a progress or meter element.
     * </p>
     *
     * @param value the string to parse
     * @return the parsed value; {@code null} if the string is not parsable (error)
     *         or the result does not fit into a finite double
     */
    public static Double parseFloatingPointNumberValue(final String value) {
        if (value == null) {
            return null;
        }

        final int len = value.length();
        int pos = 0;

        // skip ASCII whitespace
        while (pos < len && isAsciiWhitespace(value.charAt(pos))) {
            pos++;
        }
        if (pos == len) {
            return null;
        }

        final StringBuilder mantissa = new StringBuilder();
        char ch = value.charAt(pos);
        if (ch == '-') {
            mantissa.append('-');
            pos++;
            if (pos == len) {
                return null;
            }
        }
        else if (ch == '+') {
            pos++;
            if (pos == len) {
                return null;
            }
        }

        ch = value.charAt(pos);
        if (ch == '.') {
            if (pos + 1 == len || !isAsciiDigit(value.charAt(pos + 1))) {
                return null;
            }
            mantissa.append('0');
        }
        else {
            if (!isAsciiDigit(ch)) {
                return null;
            }
            while (pos < len && isAsciiDigit(value.charAt(pos))) {
                mantissa.append(value.charAt(pos));
                pos++;
            }
        }

        long exponent = 0;
        if (pos < len && value.charAt(pos) == '.') {
            pos++;
            if (pos < len && isAsciiDigit(value.charAt(pos))) {
                mantissa.append('.');
                while (pos < len && isAsciiDigit(value.charAt(pos))) {
                    mantissa.append(value.charAt(pos));
                    pos++;
                }
                exponent = parseExponent(value, pos);
            }
            // a dot without digits stops the parsing (the exponent is ignored)
        }
        else {
            exponent = parseExponent(value, pos);
        }

        final BigDecimal number = new BigDecimal(mantissa.toString());
        if (number.signum() == 0) {
            return 0d;
        }
        if (exponent > 9999) {
            return null;
        }
        if (exponent < -9999) {
            return 0d;
        }

        final double result = number.scaleByPowerOfTen((int) exponent).doubleValue();
        if (Double.isInfinite(result)) {
            return null;
        }
        if (result == 0) {
            // no negative zero
            return 0d;
        }
        return result;
    }

    private static long parseExponent(final String value, final int start) {
        final int len = value.length();
        int pos = start;
        if (pos >= len || (value.charAt(pos) != 'e' && value.charAt(pos) != 'E')) {
            return 0;
        }
        pos++;

        int sign = 1;
        if (pos < len && value.charAt(pos) == '-') {
            sign = -1;
            pos++;
        }
        else if (pos < len && value.charAt(pos) == '+') {
            pos++;
        }

        long exponent = 0;
        while (pos < len && isAsciiDigit(value.charAt(pos))) {
            // more than enough to overflow any double
            if (exponent < 100_000) {
                exponent = exponent * 10 + (value.charAt(pos) - '0');
            }
            pos++;
        }
        return sign * exponent;
    }

    private static boolean isAsciiDigit(final char ch) {
        return ch >= '0' && ch <= '9';
    }

    private static boolean isAsciiWhitespace(final char ch) {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\f' || ch == '\r';
    }
}
