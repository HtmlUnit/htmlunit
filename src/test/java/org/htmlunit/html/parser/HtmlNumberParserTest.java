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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/**
 * @author Ronald Brill
 */
public class HtmlNumberParserTest {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void validIntegers() {
        valid(
            "0",
            "1",
            "-1",
            "01",
            "999999999999999999999999");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void validFractions() {
        valid(
            ".5",
            "0.5",
            "1.0",
            "123.456",
            "-.5");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void validExponent() {
        valid(
            "0e0",
            "-0e0",
            "01e2",
            "123E0",
            "1e0",
            "1e1",
            "1e+1",
            "1e-1",
            ".5e2",
            "1.e2",
            "-1.5E-123",
            "1e999999",
            "1e-999999");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidEmpty() {
        invalid(
            "",
            "+",
            "-",
            ".");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidIntegers() {
        invalid(
            "+1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidFractions() {
        invalid(
            "+.5",
            "1.",
            "-123.",
            "..",
            "...",
            ".1.",
            "..1",
            "-.",
            "-.e1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidExponent() {
        invalid(
            "e",
            "e1",
            "1e",
            "1e+",
            "1e-",
            ".e1",
            "+1E999",
            "1.e+",
            "1e++1",
            "1e--1",
            "1e+-1",
            "1e-+1",
            "1E",
            "1E+",
            "1E-");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidSyntax() {
        invalid(
            "NaN",
            "Infinity",
            "-Infinity",
            "0x10",
            "0b10",
            "1f",
            "1d",
            "1_000",
            "1..0",
            "1.2.3",
            "--1",
            "++1",
            "+-1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidWhitespace() {
        invalid(
            " 1",
            "1 ",
            "\t1",
            "1\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void invalidUnicodeDigits() {
        invalid(
            "١",
            "１２３");
    }

    private static void valid(final String... values) {
        for (final String value : values) {
            assertTrue(HtmlNumberParser.isValid(value, false, false), value);
            assertNotNull(HtmlNumberParser.parse(value, false, false), value);
        }
    }

    private static void invalid(final String... values) {
        for (final String value : values) {
            assertFalse(HtmlNumberParser.isValid(value, false, false), value);
            assertNull(HtmlNumberParser.parse(value, false, false), value);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parse() {
        assertEquals(new BigDecimal("123"), HtmlNumberParser.parse("123", false, false));
        assertEquals(new BigDecimal("1.5"), HtmlNumberParser.parse("1.5", false, false));
        assertEquals(new BigDecimal("1E2"), HtmlNumberParser.parse("1e2", false, false));
        assertEquals(new BigDecimal("1E5"), HtmlNumberParser.parse("1e+5", false, false));
        assertEquals(new BigDecimal("0.01"), HtmlNumberParser.parse("1e-2", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void validPlainIntegers() {
        assertTrue(HtmlNumberParser.isValid("0", false, false));
        assertTrue(HtmlNumberParser.isValid("1234", false, false));
        assertTrue(HtmlNumberParser.isValid("-1234", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void leadingPlusIsInvalid() {
        assertFalse(HtmlNumberParser.isValid("+12.34", false, false));
        assertFalse(HtmlNumberParser.isValid("+1234", false, false));
        assertFalse(HtmlNumberParser.isValid("+", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void exponentSignBothAccepted() {
        assertTrue(HtmlNumberParser.isValid("1e+5", false, false));
        assertTrue(HtmlNumberParser.isValid("1e-5", false, false));
        assertTrue(HtmlNumberParser.isValid("1E5", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void signOnlyIsInvalid() {
        assertFalse(HtmlNumberParser.isValid("-", false, false));
        assertFalse(HtmlNumberParser.isValid("+", false, false));
        assertFalse(HtmlNumberParser.isValid(".", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void trailingWhitespaceIsInvalid() {
        assertFalse(HtmlNumberParser.isValid("7 ", false, false));
        assertFalse(HtmlNumberParser.isValid(" 7", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void negativeZeroPreservedByCallerNotByParser() {
        // parse() succeeding is all that matters here -- the CALLER must
        // keep the original raw string ("-0"), not regenerate it from the
        // returned BigDecimal, which normalizes to "0"
        assertTrue(HtmlNumberParser.isValid("-0", false, false));
        final BigDecimal parsed = HtmlNumberParser.parse("-0", false, false);
        // documents the trap: this is "0", NOT "-0" -- callers must not
        // use parsed.toString() as the sanitized value
        assertEquals("0", parsed.toString());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void lonePeriodIsInvalid() {
        assertFalse(HtmlNumberParser.isValid(".", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void leadingDecimalPointNoIntegerPart() {
        assertTrue(HtmlNumberParser.isValid(".5", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void trailingDecimalPointNoFractionalPart() {
        assertFalse(HtmlNumberParser.isValid("1.", false, false));

        assertTrue(HtmlNumberParser.isValid("1.", false, true));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void emptyAndNullAreInvalid() {
        assertFalse(HtmlNumberParser.isValid("", false, false));
        assertFalse(HtmlNumberParser.isValid(null, false, false));

        assertNull(HtmlNumberParser.parse("", false, false));
        assertNull(HtmlNumberParser.parse(null, false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void leadingZerosAccepted() {
        assertTrue(HtmlNumberParser.isValid("007", false, false));
        assertEquals(new BigDecimal("7"), HtmlNumberParser.parse("007", false, false));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void plusSignInExponentStillAccepted() {
        assertTrue(HtmlNumberParser.isValid("1e+2", false, false));
        assertEquals(new BigDecimal("1E2"), HtmlNumberParser.parse("1e+2", false, false));
    }


    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointIntegers() {
        floatingPoint(0d, "0");
        floatingPoint(1d, "1");
        floatingPoint(-1d, "-1");
        floatingPoint(7d, "007");
        floatingPoint(123456789d, "123456789");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointFractions() {
        floatingPoint(0.5d, ".5");
        floatingPoint(0.25d, "0.25");
        floatingPoint(-0.5d, "-.5");
        floatingPoint(-0.75d, "-0.75");
        floatingPoint(5d, "5.");
        floatingPoint(1.5d, "1.50");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointExponent() {
        floatingPoint(100d, "1e2");
        floatingPoint(100d, "1E2");
        floatingPoint(100d, "1e+2");
        floatingPoint(0.01d, "1e-2");
        floatingPoint(25d, "2.5e1");
        floatingPoint(5d, ".5e1");
        floatingPoint(1d, "1e");
        floatingPoint(1d, "1e+");
        floatingPoint(1d, "1e-");
        floatingPoint(1d, "1ex");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointDotStopsExponent() {
        floatingPoint(5d, "5.e3");
        floatingPoint(-5d, "-5.e3");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointLeadingWhitespace() {
        floatingPoint(5d, " 5");
        floatingPoint(7d, "\t\n\f\r7");
        floatingPoint(-3d, "  -3");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointLeadingPlus() {
        floatingPoint(5d, "+5");
        floatingPoint(0.5d, "+.5");
        floatingPoint(5d, "+0.5e1");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointTrailingGarbage() {
        floatingPoint(5d, "5px");
        floatingPoint(1.5d, "1.5 ");
        floatingPoint(3d, "3,5");
        floatingPoint(1d, "1d");
        floatingPoint(1d, "1f");
        floatingPoint(0d, "0x10");
        floatingPoint(12d, "12abc34");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointZero() {
        floatingPoint(0d, "0");
        floatingPoint(0d, "-0");
        floatingPoint(0d, "0.000");
        floatingPoint(0d, "-0e5");
        floatingPoint(0d, "0e99999");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointRange() {
        floatingPoint(1e308, "1e308");
        floatingPoint(0d, "1e-400");
        floatingPoint(0d, "-1e-400");
        floatingPoint(0d, "1e-99999");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointErrors() {
        floatingPoint(null, "");
        floatingPoint(null, " ");
        floatingPoint(null, "+");
        floatingPoint(null, "-");
        floatingPoint(null, ".");
        floatingPoint(null, "-.");
        floatingPoint(null, ".e1");
        floatingPoint(null, "+-1");
        floatingPoint(null, "--1");
        floatingPoint(null, "abc");
        floatingPoint(null, "NaN");
        floatingPoint(null, "Infinity");
        floatingPoint(null, "-Infinity");
        floatingPoint(null, "\u00a05");
        floatingPoint(null, "e1");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointOverflow() {
        floatingPoint(null, "1e309");
        floatingPoint(null, "-1e309");
        floatingPoint(null, "1e99999");
        floatingPoint(null, "1e9999999999999999999");
    }

    /**
     * Rules for parsing floating-point number values.
     */
    @Test
    public void floatingPointNull() {
        assertNull(HtmlNumberParser.parseFloatingPointNumberValue(null));
    }

    private static void floatingPoint(final Double expected, final String value) {
        assertEquals(expected, HtmlNumberParser.parseFloatingPointNumberValue(value), "'" + value + "'");
    }
}
