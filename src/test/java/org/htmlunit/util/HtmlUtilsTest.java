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

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HtmlUtils}.
 *
 * @author Ronald Brill
 */
public class HtmlUtilsTest {

    /**
     * Test case.
     */
    @Test
    public void parseInteger() {
        assertEquals(0, HtmlUtils.parseInteger("0", 7));
        assertEquals(5, HtmlUtils.parseInteger("5", 7));
        assertEquals(5, HtmlUtils.parseInteger("+5", 7));
        assertEquals(-5, HtmlUtils.parseInteger("-5", 7));
        assertEquals(0, HtmlUtils.parseInteger("-0", 7));
        assertEquals(0, HtmlUtils.parseInteger("+0", 7));
        assertEquals(7, HtmlUtils.parseInteger("007", 7));
        assertEquals(12, HtmlUtils.parseInteger("0012", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseIntegerError() {
        assertEquals(7, HtmlUtils.parseInteger(null, 7));
        assertEquals(7, HtmlUtils.parseInteger("", 7));
        assertEquals(7, HtmlUtils.parseInteger(" ", 7));
        assertEquals(7, HtmlUtils.parseInteger("abc", 7));
        assertEquals(7, HtmlUtils.parseInteger("+", 7));
        assertEquals(7, HtmlUtils.parseInteger("-", 7));
        assertEquals(7, HtmlUtils.parseInteger("+-5", 7));
        assertEquals(7, HtmlUtils.parseInteger("--5", 7));
        assertEquals(7, HtmlUtils.parseInteger("- 5", 7));
        assertEquals(7, HtmlUtils.parseInteger(".5", 7));
        assertEquals(7, HtmlUtils.parseInteger("a5", 7));
    }

    /**
     * Only ASCII white space is ignored.
     */
    @Test
    public void parseIntegerWhitespace() {
        assertEquals(5, HtmlUtils.parseInteger(" 5", 7));
        assertEquals(5, HtmlUtils.parseInteger("\t\n\f\r 5", 7));
        assertEquals(5, HtmlUtils.parseInteger("5 ", 7));
        assertEquals(5, HtmlUtils.parseInteger("5 6", 7));
        assertEquals(7, HtmlUtils.parseInteger("\u00a05", 7));
        assertEquals(7, HtmlUtils.parseInteger("\u000b5", 7));
        assertEquals(7, HtmlUtils.parseInteger("\u20035", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseIntegerTrailingCharacters() {
        assertEquals(5, HtmlUtils.parseInteger("5px", 7));
        assertEquals(5, HtmlUtils.parseInteger("5.9", 7));
        assertEquals(1, HtmlUtils.parseInteger("1e3", 7));
        assertEquals(5, HtmlUtils.parseInteger("5%", 7));
        assertEquals(-5, HtmlUtils.parseInteger("-5-6", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseIntegerNonAsciiDigits() {
        assertEquals(7, HtmlUtils.parseInteger("\u0663", 7));
        assertEquals(5, HtmlUtils.parseInteger("5\u0663", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseIntegerRange() {
        assertEquals(Integer.MAX_VALUE, HtmlUtils.parseInteger("2147483647", 7));
        assertEquals(7, HtmlUtils.parseInteger("2147483648", 7));
        assertEquals(7, HtmlUtils.parseInteger("2147483649", 7));
        assertEquals(7, HtmlUtils.parseInteger("4294967297", 7));
        assertEquals(Integer.MIN_VALUE, HtmlUtils.parseInteger("-2147483648", 7));
        assertEquals(7, HtmlUtils.parseInteger("-2147483649", 7));
        assertEquals(7, HtmlUtils.parseInteger("99999999999999999999999", 7));
        assertEquals(7, HtmlUtils.parseInteger("-99999999999999999999999", 7));
        assertEquals(5, HtmlUtils.parseInteger("00000000000000000000005", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseIntegerManyDigits() {
        final String digits = "18446744073709551617".repeat(100);
        assertEquals(7, HtmlUtils.parseInteger(digits, 7));
        assertEquals(7, HtmlUtils.parseInteger("-" + digits, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger(digits, 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger(digits, 7));
        assertEquals(1000, HtmlUtils.parseNonNegativeIntegerClamped(digits, 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("-" + digits, 1, 1000, 7));
    }

    /**
     * The default value is returned as it is, there is no check.
     */
    @Test
    public void defaultValueOutOfRange() {
        assertEquals(Integer.MIN_VALUE, HtmlUtils.parseInteger("x", Integer.MIN_VALUE));
        assertEquals(-1, HtmlUtils.parseNonNegativeInteger("x", -1));
        assertEquals(-1, HtmlUtils.parseNonNegativeInteger("-5", -1));
        assertEquals(0, HtmlUtils.parsePositiveInteger("x", 0));
        assertEquals(0, HtmlUtils.parsePositiveInteger("0", 0));
        assertEquals(-1, HtmlUtils.parsePositiveInteger("0", -1));
        assertEquals(-1, HtmlUtils.parseNonNegativeIntegerClamped("x", 1, 1000, -1));
    }

    /**
     * Test case.
     */
    @Test
    public void parseNonNegativeInteger() {
        assertEquals(0, HtmlUtils.parseNonNegativeInteger("0", 7));
        assertEquals(5, HtmlUtils.parseNonNegativeInteger("5", 7));
        assertEquals(5, HtmlUtils.parseNonNegativeInteger("+5", 7));
        assertEquals(0, HtmlUtils.parseNonNegativeInteger("-0", 7));
        assertEquals(5, HtmlUtils.parseNonNegativeInteger(" 5px", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("-5", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("-1", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseNonNegativeIntegerError() {
        assertEquals(7, HtmlUtils.parseNonNegativeInteger(null, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger(" ", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("abc", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("+", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("-", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("+-5", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("--5", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("- 5", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger(".5", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("a5", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseNonNegativeIntegerRange() {
        assertEquals(Integer.MAX_VALUE, HtmlUtils.parseNonNegativeInteger("2147483647", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("2147483648", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("3000000000", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("99999999999999999999999", 7));
        assertEquals(7, HtmlUtils.parseNonNegativeInteger("-99999999999999999999999", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parsePositiveInteger() {
        assertEquals(1, HtmlUtils.parsePositiveInteger("1", 7));
        assertEquals(5, HtmlUtils.parsePositiveInteger("5", 7));
        assertEquals(5, HtmlUtils.parsePositiveInteger(" +5px", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("0", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("-0", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("-5", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parsePositiveIntegerError() {
        assertEquals(7, HtmlUtils.parsePositiveInteger(null, 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger(" ", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("abc", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("+", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("-", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("+-5", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("--5", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("- 5", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger(".5", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("a5", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parsePositiveIntegerRange() {
        assertEquals(Integer.MAX_VALUE, HtmlUtils.parsePositiveInteger("2147483647", 7));
        assertEquals(7, HtmlUtils.parsePositiveInteger("2147483648", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseNonNegativeIntegerClamped() {
        assertEquals(1, HtmlUtils.parseNonNegativeIntegerClamped("0", 1, 1000, 7));
        assertEquals(1, HtmlUtils.parseNonNegativeIntegerClamped("-0", 1, 1000, 7));
        assertEquals(1, HtmlUtils.parseNonNegativeIntegerClamped("1", 1, 1000, 7));
        assertEquals(5, HtmlUtils.parseNonNegativeIntegerClamped("5", 1, 1000, 7));
        assertEquals(5, HtmlUtils.parseNonNegativeIntegerClamped(" +5px", 1, 1000, 7));
        assertEquals(1000, HtmlUtils.parseNonNegativeIntegerClamped("1000", 1, 1000, 7));
        assertEquals(1000, HtmlUtils.parseNonNegativeIntegerClamped("1001", 1, 1000, 7));
        assertEquals(1000, HtmlUtils.parseNonNegativeIntegerClamped("2147483648", 1, 1000, 7));
        assertEquals(1000, HtmlUtils.parseNonNegativeIntegerClamped("99999999999999999999999", 1, 1000, 7));
    }

    /**
     * The range of rowspan.
     */
    @Test
    public void parseNonNegativeIntegerClampedMinZero() {
        assertEquals(0, HtmlUtils.parseNonNegativeIntegerClamped("0", 0, 65_534, 1));
        assertEquals(0, HtmlUtils.parseNonNegativeIntegerClamped("-0", 0, 65_534, 1));
        assertEquals(1, HtmlUtils.parseNonNegativeIntegerClamped("-1", 0, 65_534, 1));
        assertEquals(65_534, HtmlUtils.parseNonNegativeIntegerClamped("65534", 0, 65_534, 1));
        assertEquals(65_534, HtmlUtils.parseNonNegativeIntegerClamped("65535", 0, 65_534, 1));
    }

    /**
     * Test case.
     */
    @Test
    public void parseNonNegativeIntegerClampedNegative() {
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("-1", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("-5", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("-99999999999999999999999", 1, 1000, 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseNonNegativeIntegerClampedError() {
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped(null, 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped(" ", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("abc", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("+", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("-", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("+-5", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("--5", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("- 5", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped(".5", 1, 1000, 7));
        assertEquals(7, HtmlUtils.parseNonNegativeIntegerClamped("a5", 1, 1000, 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseValidFloatingPointNumber() {
        assertEquals(0.0, HtmlUtils.parseValidFloatingPointNumber("0", 7));
        assertEquals(-0.0, HtmlUtils.parseValidFloatingPointNumber("-0", 7));
        assertEquals(5.0, HtmlUtils.parseValidFloatingPointNumber("5", 7));
        assertEquals(-5.25, HtmlUtils.parseValidFloatingPointNumber("-5.25", 7));
        assertEquals(0.5, HtmlUtils.parseValidFloatingPointNumber(".5", 7));
        assertEquals(-0.5, HtmlUtils.parseValidFloatingPointNumber("-.5", 7));
        assertEquals(1000.0, HtmlUtils.parseValidFloatingPointNumber("1e3", 7));
        assertEquals(1000.0, HtmlUtils.parseValidFloatingPointNumber("1E+3", 7));
        assertEquals(0.15, HtmlUtils.parseValidFloatingPointNumber("1.5e-1", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("007", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseValidFloatingPointNumberError() {
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber(null, 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber(" ", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("abc", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("+5", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber(" 5", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("5 ", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("5.", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber(".", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("-", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("1e", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("5px", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("5d", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("5f", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("0x1", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("0x1p3", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("NaN", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("Infinity", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("-Infinity", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("1_000", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("\u0663", 7));
    }

    /**
     * Test case.
     */
    @Test
    public void parseValidFloatingPointNumberRange() {
        assertEquals(Double.MAX_VALUE, HtmlUtils.parseValidFloatingPointNumber("1.7976931348623157e308", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("1e309", 7));
        assertEquals(7.0, HtmlUtils.parseValidFloatingPointNumber("-1e309", 7));
        assertEquals(0.0, HtmlUtils.parseValidFloatingPointNumber("1e-999", 7));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseNonNegativePixelLength() throws Exception {
        assertEquals(100, HtmlUtils.parseNonNegativePixelLength("100", -1), 0);
        assertEquals(100, HtmlUtils.parseNonNegativePixelLength("100px", -1), 0);
        assertEquals(30, HtmlUtils.parseNonNegativePixelLength(" \t30", -1), 0);
        assertEquals(20.7, HtmlUtils.parseNonNegativePixelLength("20.7", -1), 0);
        assertEquals(20, HtmlUtils.parseNonNegativePixelLength("20.", -1), 0);
        assertEquals(0, HtmlUtils.parseNonNegativePixelLength("0", -1), 0);

        assertEquals(-1, HtmlUtils.parseNonNegativePixelLength("50%", -1), 0);
        assertEquals(-1, HtmlUtils.parseNonNegativePixelLength("33.4%", -1), 0);
        assertEquals(-1, HtmlUtils.parseNonNegativePixelLength("-7", -1), 0);
        assertEquals(-1, HtmlUtils.parseNonNegativePixelLength("+7", -1), 0);
        assertEquals(-1, HtmlUtils.parseNonNegativePixelLength(".7", -1), 0);
        assertEquals(-1, HtmlUtils.parseNonNegativePixelLength("x", -1), 0);
        assertEquals(-1, HtmlUtils.parseNonNegativePixelLength("", -1), 0);
        assertEquals(-1, HtmlUtils.parseNonNegativePixelLength(null, -1), 0);
    }
}
