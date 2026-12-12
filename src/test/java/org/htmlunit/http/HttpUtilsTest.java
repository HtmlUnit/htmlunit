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
package org.htmlunit.http;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.US_ASCII;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.htmlunit.WebTestCase;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HttpUtils}.
 *
 * @author Ronald Brill
 */
public class HttpUtilsTest extends WebTestCase {

    private static Date createDate(final int year, final Month month, final int day) {
        return createDate(year, month, day, 0, 0, 0);
    }

    private static Date createDate(final int year, final Month month, final int day,
            final int hour, final int minute, final int second) {
        return Date.from(LocalDateTime.of(year, month, day, hour, minute, second).toInstant(ZoneOffset.UTC));
    }

    // parseDate

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateNull() throws Exception {
        assertNull(HttpUtils.parseDate(null));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateEmpty() throws Exception {
        assertNull(HttpUtils.parseDate(""));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateBlank() throws Exception {
        assertNull(HttpUtils.parseDate("   "));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Sat, 13 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123Time() throws Exception {
        assertEquals(createDate(2024, Month.FEBRUARY, 22, 17, 20, 18),
                HttpUtils.parseDate("Thu, 22 Feb 2024 17:20:18 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123EndOfDay() throws Exception {
        assertEquals(createDate(1999, Month.DECEMBER, 31, 23, 59, 59),
                HttpUtils.parseDate("Fri, 31 Dec 1999 23:59:59 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123LeapDay() throws Exception {
        assertEquals(createDate(2024, Month.FEBRUARY, 29),
                HttpUtils.parseDate("Thu, 29 Feb 2024 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123Epoch() throws Exception {
        assertEquals(new Date(0), HttpUtils.parseDate("Thu, 01 Jan 1970 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123BeforeEpoch() throws Exception {
        assertEquals(createDate(1900, Month.JANUARY, 1),
                HttpUtils.parseDate("Mon, 01 Jan 1900 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123FullDayName() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Saturday, 13 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123SingleDigitDay() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 3),
                HttpUtils.parseDate("Wed, 3 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123LowerCase() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("sat, 13 nov 2004 00:00:00 gmt"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123UpperCase() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("SAT, 13 NOV 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123Utc() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Sat, 13 Nov 2004 00:00:00 UTC"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123OtherTimeZone() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13, 1, 0, 0),
                HttpUtils.parseDate("Sat, 13 Nov 2004 02:00:00 CET"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123WrongDayOfWeek() throws Exception {
        assertNull(HttpUtils.parseDate("Fri, 13 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123InvalidDayOfWeek() throws Exception {
        assertNull(HttpUtils.parseDate("Die, 13 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123InvalidTimeZone() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nov 2004 00:00:00 GMD"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123MissingTimeZone() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nov 2004 00:00:00"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123MissingDayOfWeek() throws Exception {
        assertNull(HttpUtils.parseDate("13 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123MissingTime() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nov 2004 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123InvalidMonth() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nox 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123InvalidDay() throws Exception {
        assertNull(HttpUtils.parseDate("Mon, 32 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123InvalidHour() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nov 2004 25:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123InvalidMinute() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nov 2004 00:60:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123InvalidTimeSeparator() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nov 2004 00:00;00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123TrailingText() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nov 2004 00:00:00 GMT xyz"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1123LeadingWhitespace() throws Exception {
        assertNull(HttpUtils.parseDate(" Sat, 13 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Saturday, 13-Nov-04 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036Time() throws Exception {
        assertEquals(createDate(2024, Month.FEBRUARY, 22, 17, 20, 18),
                HttpUtils.parseDate("Thursday, 22-Feb-24 17:20:18 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036ShortDayName() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Sat, 13-Nov-04 00:00:00 GMT"));
    }

    /**
     * Two digit years are in the range 2000 - 2099.
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036TwoDigitYear2074() throws Exception {
        assertEquals(createDate(2074, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Tuesday, 13-Nov-74 00:00:00 GMT"));
    }

    /**
     * Two digit years are in the range 2000 - 2099.
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036TwoDigitYear2099() throws Exception {
        assertEquals(createDate(2099, Month.DECEMBER, 31),
                HttpUtils.parseDate("Thursday, 31-Dec-99 00:00:00 GMT"));
    }

    /**
     * Two digit years are in the range 2000 - 2099; 1999 is not possible.
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036TwoDigitYear99WrongDayOfWeek() throws Exception {
        // 31-Dec-1999 was a friday
        assertNull(HttpUtils.parseDate("Friday, 31-Dec-99 00:00:00 GMT"));
    }

    /**
     * Two digit years are in the range 2000 - 2099.
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036TwoDigitYear00() throws Exception {
        assertEquals(createDate(2000, Month.JANUARY, 1),
                HttpUtils.parseDate("Saturday, 01-Jan-00 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036FourDigitYear() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Saturday, 13-Nov-2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036FourDigitYearShortDayName() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Sat, 13-Nov-2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036LowerCase() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("saturday, 13-nov-04 00:00:00 gmt"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036WrongDayOfWeek() throws Exception {
        assertNull(HttpUtils.parseDate("Friday, 13-Nov-04 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateRfc1036InvalidMonth() throws Exception {
        assertNull(HttpUtils.parseDate("Saturday, 13-Nox-04 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctime() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("Sat Nov 13 00:00:00 2004"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeTime() throws Exception {
        assertEquals(createDate(2024, Month.FEBRUARY, 22, 17, 20, 18),
                HttpUtils.parseDate("Thu Feb 22 17:20:18 2024"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeSingleDigitDay() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 3),
                HttpUtils.parseDate("Wed Nov 3 00:00:00 2004"));
    }

    /**
     * The asctime() format pads the day with a space.
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeSpacePaddedDay() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 3),
                HttpUtils.parseDate("Wed Nov  3 00:00:00 2004"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeZeroPaddedDay() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 3),
                HttpUtils.parseDate("Wed Nov 03 00:00:00 2004"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeLowerCase() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("sat nov 13 00:00:00 2004"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeInvalidDayOfWeek() throws Exception {
        assertNull(HttpUtils.parseDate("Die Feb 22 17:20:18 2024"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeWrongDayOfWeek() throws Exception {
        assertNull(HttpUtils.parseDate("Fri Feb 22 17:20:18 2024"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeInvalidTimeSeparator() throws Exception {
        assertNull(HttpUtils.parseDate("Thu Feb 22 17:20;18 2024"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateAsctimeWithTimeZone() throws Exception {
        assertNull(HttpUtils.parseDate("Thu Feb 22 17:20:18 GMT 2024"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateQuoted() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("'Sat, 13 Nov 2004 00:00:00 GMT'"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateQuotedRfc1036() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("'Saturday, 13-Nov-04 00:00:00 GMT'"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateQuotedAsctime() throws Exception {
        assertEquals(createDate(2004, Month.NOVEMBER, 13),
                HttpUtils.parseDate("'Sat Nov 13 00:00:00 2004'"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateQuotedLeadingOnly() throws Exception {
        assertNull(HttpUtils.parseDate("'Sat, 13 Nov 2004 00:00:00 GMT"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateQuotedTrailingOnly() throws Exception {
        assertNull(HttpUtils.parseDate("Sat, 13 Nov 2004 00:00:00 GMT'"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateDoubleQuoted() throws Exception {
        assertNull(HttpUtils.parseDate("\"Sat, 13 Nov 2004 00:00:00 GMT\""));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateQuotesOnly() throws Exception {
        assertNull(HttpUtils.parseDate("''"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateSingleQuote() throws Exception {
        assertNull(HttpUtils.parseDate("'"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateIso() throws Exception {
        assertNull(HttpUtils.parseDate("2004-11-13T00:00:00Z"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateNumber() throws Exception {
        assertNull(HttpUtils.parseDate("0"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseDateText() throws Exception {
        assertNull(HttpUtils.parseDate("tomorrow"));
    }

    // formatDate

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formatDate() throws Exception {
        assertEquals("Sat, 13 Nov 2004 00:00:00 GMT",
                HttpUtils.formatDate(createDate(2004, Month.NOVEMBER, 13)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateTime() throws Exception {
        assertEquals("Thu, 22 Feb 2024 17:20:18 GMT",
                HttpUtils.formatDate(createDate(2024, Month.FEBRUARY, 22, 17, 20, 18)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateSingleDigitDay() throws Exception {
        assertEquals("Wed, 03 Nov 2004 00:00:00 GMT",
                HttpUtils.formatDate(createDate(2004, Month.NOVEMBER, 3)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateEpoch() throws Exception {
        assertEquals("Thu, 01 Jan 1970 00:00:00 GMT", HttpUtils.formatDate(new Date(0)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateBeforeEpoch() throws Exception {
        assertEquals("Mon, 01 Jan 1900 00:00:00 GMT",
                HttpUtils.formatDate(createDate(1900, Month.JANUARY, 1)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateMillisecondsIgnored() throws Exception {
        assertEquals("Thu, 01 Jan 1970 00:00:00 GMT", HttpUtils.formatDate(new Date(999)));
    }

    /**
     * The result does not depend on the default time zone.
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateDefaultTimeZone() throws Exception {
        final TimeZone timeZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));
            assertEquals("Sat, 13 Nov 2004 00:00:00 GMT",
                    HttpUtils.formatDate(createDate(2004, Month.NOVEMBER, 13)));
        }
        finally {
            TimeZone.setDefault(timeZone);
        }
    }

    /**
     * Like HttpClient 4 (DateUtils.formatDate()).
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateNull() throws Exception {
        final IllegalArgumentException e =
                Assertions.assertThrows(IllegalArgumentException.class, () -> HttpUtils.formatDate(null));
        assertEquals("Date may not be null", e.getMessage());
    }

    /**
     * The result does not depend on the default locale.
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateDefaultLocale() throws Exception {
        final Locale locale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            assertEquals("Sat, 13 Nov 2004 00:00:00 GMT",
                    HttpUtils.formatDate(createDate(2004, Month.NOVEMBER, 13)));
        }
        finally {
            Locale.setDefault(locale);
        }
    }

    /**
     * The first day of the Gregorian calendar.
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateGregorianCutover() throws Exception {
        assertEquals("Fri, 15 Oct 1582 00:00:00 GMT", HttpUtils.formatDate(new Date(-12219292800000L)));
    }

    /**
     * Like HttpClient 4 (SimpleDateFormat), the Julian calendar is used before the Gregorian cutover.
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateJulianCalendar() throws Exception {
        assertEquals("Thu, 04 Oct 1582 23:59:59 GMT", HttpUtils.formatDate(new Date(-12219292800001L)));
    }

    /**
     * Like HttpClient 4 (SimpleDateFormat), the Julian calendar is used before the Gregorian cutover.
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateYear1() throws Exception {
        // 0001-01-01T00:00:00Z (proleptic Gregorian)
        assertEquals("Mon, 03 Jan 0001 00:00:00 GMT", HttpUtils.formatDate(new Date(-62135596800000L)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateYear9999() throws Exception {
        assertEquals("Fri, 31 Dec 9999 23:59:59 GMT", HttpUtils.formatDate(new Date(253402300799999L)));
    }

    /**
     * Like HttpClient 4 (SimpleDateFormat), no sign for years with more than four digits.
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateYear10000() throws Exception {
        assertEquals("Sat, 01 Jan 10000 00:00:00 GMT", HttpUtils.formatDate(new Date(253402300800000L)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formatDateParseDate() throws Exception {
        final Date date = createDate(2024, Month.FEBRUARY, 22, 17, 20, 18);
        assertEquals(date, HttpUtils.parseDate(HttpUtils.formatDate(date)));
    }

    // parseUrlQuery

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNull() throws Exception {
        assertTrue(HttpUtils.parseUrlQuery(null, UTF_8).isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNullIsModifiable() throws Exception {
        final List<NameValuePair> result = HttpUtils.parseUrlQuery(null, UTF_8);
        result.add(new NameValuePair("name", "value"));
        assertEquals(1, result.size());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEmpty() throws Exception {
        assertTrue(HttpUtils.parseUrlQuery("", UTF_8).isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryBlank() throws Exception {
        assertTrue(HttpUtils.parseUrlQuery("   ", UTF_8).isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNameOnly() throws Exception {
        assertParsed("Name0", UTF_8, "Name0", null);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNameValue() throws Exception {
        assertParsed("Name1=Value1", UTF_8, "Name1", "Value1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEmptyValue() throws Exception {
        assertParsed("Name2=", UTF_8, "Name2", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEmptyName() throws Exception {
        assertTrue(HttpUtils.parseUrlQuery("=value", UTF_8).isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEqualsOnly() throws Exception {
        assertTrue(HttpUtils.parseUrlQuery("=", UTF_8).isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEmptyNameBetween() throws Exception {
        assertParsed("a=1&=2&b=3", UTF_8, "a", "1", "b", "3");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEqualsInValue() throws Exception {
        assertParsed("a=b=c", UTF_8, "a", "b=c");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryDoubleEquals() throws Exception {
        assertParsed("a==b", UTF_8, "a", "=b");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEncodedSpace() throws Exception {
        assertParsed("Name4=Value%204%21", UTF_8, "Name4", "Value 4!");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEncodedPlus() throws Exception {
        assertParsed("Name4=Value%2B4%21", UTF_8, "Name4", "Value+4!");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEncodedMultiple() throws Exception {
        assertParsed("Name4=Value%204%21%20%214", UTF_8, "Name4", "Value 4! !4");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPlus() throws Exception {
        assertParsed("a=b+c", UTF_8, "a", "b c");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPlusInName() throws Exception {
        assertParsed("a+b=c", UTF_8, "a b", "c");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEncodedName() throws Exception {
        assertParsed("a%26b%3Dc=d", UTF_8, "a&b=c", "d");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEncodedAmpersand() throws Exception {
        assertParsed("a=b%26c", UTF_8, "a", "b&c");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEncodedSemicolon() throws Exception {
        assertParsed("a=b%3Bc", UTF_8, "a", "b;c");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryLowerCaseHex() throws Exception {
        assertParsed("price=10%20%e2%82%ac", UTF_8, "price", "10 €");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryTwoPairs() throws Exception {
        assertParsed("Name5=aaa&Name6=bbb", UTF_8, "Name5", "aaa", "Name6", "bbb");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQuerySameName() throws Exception {
        assertParsed("Name7=aaa&Name7=b%2Cb&Name7=ccc", UTF_8, "Name7", "aaa", "Name7", "b,b", "Name7", "ccc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQuerySemicolon() throws Exception {
        assertParsed("a=1;b=2", UTF_8, "a", "1", "b", "2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryMixedSeparators() throws Exception {
        assertParsed("a=1;b=2&c=3", UTF_8, "a", "1", "b", "2", "c", "3");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNameOnlyFollowedByPair() throws Exception {
        assertParsed("a&b=2", UTF_8, "a", null, "b", "2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEmptyValueFollowedByPair() throws Exception {
        assertParsed("a=&b=2", UTF_8, "a", "", "b", "2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQuerySeparatorOnly() throws Exception {
        assertTrue(HttpUtils.parseUrlQuery("&", UTF_8).isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryLeadingSeparators() throws Exception {
        assertParsed("&&a=1", UTF_8, "a", "1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryTrailingSeparator() throws Exception {
        assertParsed("a=1&", UTF_8, "a", "1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryDoubleSeparator() throws Exception {
        assertParsed("a=1&&b=2", UTF_8, "a", "1", "b", "2");
    }

    /**
     * Insignificant whitespace is removed.
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryWhitespaceAroundEquals() throws Exception {
        assertParsed(" a = b ", UTF_8, "a", "b");
    }

    /**
     * Whitespace inside a name or value is collapsed into one space.
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryWhitespaceInside() throws Exception {
        assertParsed("a  b=x \t y", UTF_8, "a b", "x y");
    }

    /**
     * Encoded whitespace is not collapsed.
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryEncodedWhitespace() throws Exception {
        assertParsed("Name8=xx%2C%20%20yy%20%20%2Czz", UTF_8, "Name8", "xx,  yy  ,zz");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryQuote() throws Exception {
        assertParsed("a=b\"c&d=e", UTF_8, "a", "b\"c", "d", "e");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryUtf8() throws Exception {
        assertParsed("price=10%20%E2%82%AC", UTF_8, "price", "10 €");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryUtf8Supplementary() throws Exception {
        assertParsed("a=%F0%9F%98%80", UTF_8, "a", "😀");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryIso88591() throws Exception {
        assertParsed("a=%E4%F6%FC", ISO_8859_1, "a", "äöü");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryUtf8AsIso88591() throws Exception {
        assertParsed("a=%C3%A4", ISO_8859_1, "a", "Ã¤");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryInvalidUtf8() throws Exception {
        assertParsed("a=%E4", UTF_8, "a", "�");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryCharsetNull() throws Exception {
        assertParsed("a=%C3%A4", null, "a", "ä");
    }

    /**
     * Not encoded non ASCII chars (e.g. in a request body).
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNotEncodedUtf8() throws Exception {
        assertParsed("ä=ö€", UTF_8, "ä", "ö€");
    }

    /**
     * Not encoded non ASCII chars (e.g. in a request body).
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNotEncodedIso88591() throws Exception {
        assertParsed("a=ä%20ö", ISO_8859_1, "a", "ä ö");
    }

    /**
     * Not encoded non ASCII chars (e.g. in a request body).
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNotEncodedSupplementary() throws Exception {
        assertParsed("a=😀", UTF_8, "a", "😀");
    }

    /**
     * Not encoded non ASCII chars (e.g. in a request body) mixed with encoded ones.
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryNotEncodedMixed() throws Exception {
        assertParsed("a=ä%C3%B6ü", UTF_8, "a", "äöü");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPercentOnly() throws Exception {
        assertParsed("name=%", UTF_8, "name", "%");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPercentOneHexDigit() throws Exception {
        assertParsed("name=%a", UTF_8, "name", "%a");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPercentInvalidHex() throws Exception {
        assertParsed("name=%wa%20", UTF_8, "name", "%wa ");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPercentSecondInvalidHex() throws Exception {
        assertParsed("name=%aw%20", UTF_8, "name", "%aw ");
    }

    /**
     * Like the browsers (URLSearchParams), only the percent char is kept, the following
     * chars are decoded.
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPercentFollowedByEscape() throws Exception {
        assertParsed("name=%%41", UTF_8, "name", "%A");
    }

    /**
     * Like the browsers (URLSearchParams), only the percent char is kept, the following
     * chars are decoded.
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPercentFollowedByPlus() throws Exception {
        assertParsed("name=%+a", UTF_8, "name", "% a");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrlQueryPercentAtEndOfName() throws Exception {
        assertParsed("a%=b", UTF_8, "a%", "b");
    }

    private static void assertParsed(final String query, final Charset charset,
            final String... expectedNamesAndValues) {
        final List<NameValuePair> result = HttpUtils.parseUrlQuery(query, charset);
        assertEquals(expectedNamesAndValues.length / 2, result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(expectedNamesAndValues[2 * i], result.get(i).getName());
            assertEquals(expectedNamesAndValues[2 * i + 1], result.get(i).getValue());
        }
    }

    // toQueryFormFields

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsEmpty() throws Exception {
        assertEquals("", HttpUtils.toQueryFormFields(new ArrayList<>(), US_ASCII));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsNameOnly() throws Exception {
        assertEquals("Name0", toQuery(US_ASCII, "Name0", null));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsNameValue() throws Exception {
        assertEquals("Name1=Value1", toQuery(US_ASCII, "Name1", "Value1"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsEmptyValue() throws Exception {
        assertEquals("Name2=", toQuery(US_ASCII, "Name2", ""));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsEmptyName() throws Exception {
        assertEquals("=value", toQuery(US_ASCII, "", "value"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsEmptyNameAndValue() throws Exception {
        assertEquals("=", toQuery(US_ASCII, "", ""));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsSpaceAndAmpersand() throws Exception {
        assertEquals("Name4=Value+4%26", toQuery(US_ASCII, "Name4", "Value 4&"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsPlus() throws Exception {
        assertEquals("Name4=Value%2B4%26", toQuery(US_ASCII, "Name4", "Value+4&"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsEquals() throws Exception {
        assertEquals("Name4=Value+4%26+%3D4", toQuery(US_ASCII, "Name4", "Value 4& =4"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsSemicolon() throws Exception {
        assertEquals("a=b%3Bc", toQuery(US_ASCII, "a", "b;c"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsPercent() throws Exception {
        assertEquals("a=100%25", toQuery(US_ASCII, "a", "100%"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsEncodedName() throws Exception {
        assertEquals("a+b%26c%3Dd=e", toQuery(US_ASCII, "a b&c=d", "e"));
    }

    /**
     * Alphanumeric chars and {@code -_.*} are not encoded.
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsSafeChars() throws Exception {
        assertEquals("a=azAZ09-_.*", toQuery(US_ASCII, "a", "azAZ09-_.*"));
    }

    /**
     * Like the browsers, all other chars are encoded (e.g. {@code ~!'()}).
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsUnsafeChars() throws Exception {
        assertEquals("a=%7E%21%27%28%29%2F%3F%23%5B%5D%40%24%2C%3A%22%3C%3E%5C%5E%60%7B%7C%7D",
                toQuery(US_ASCII, "a", "~!'()/?#[]@$,:\"<>\\^`{|}"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsControlChars() throws Exception {
        assertEquals("a=%0D%0A%09%00", toQuery(US_ASCII, "a", "\r\n\t\u0000"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsTwoPairs() throws Exception {
        assertEquals("Name5=aaa&Name6=bbb", toQuery(US_ASCII, "Name5", "aaa", "Name6", "bbb"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsSameName() throws Exception {
        assertEquals("Name7=aaa&Name7=b%2Cb&Name7=ccc",
                toQuery(US_ASCII, "Name7", "aaa", "Name7", "b,b", "Name7", "ccc"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsNameOnlyBetween() throws Exception {
        assertEquals("a=1&b&c=3", toQuery(US_ASCII, "a", "1", "b", null, "c", "3"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsMultipleSpaces() throws Exception {
        assertEquals("Name8=xx%2C++yy++%2Czz", toQuery(US_ASCII, "Name8", "xx,  yy  ,zz"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsUtf8() throws Exception {
        assertEquals("price=10+%E2%82%AC", toQuery(UTF_8, "price", "10 €"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsUtf8Name() throws Exception {
        assertEquals("%C3%A4=%C3%B6", toQuery(UTF_8, "ä", "ö"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsUtf8Supplementary() throws Exception {
        assertEquals("a=%F0%9F%98%80", toQuery(UTF_8, "a", "😀"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsIso88591() throws Exception {
        assertEquals("a=%E4%F6%FC", toQuery(ISO_8859_1, "a", "äöü"));
    }

    /**
     * Chars not supported by the charset are replaced by '?'.
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsUnmappable() throws Exception {
        assertEquals("a=%3F", toQuery(US_ASCII, "a", "ä"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsCharsetNull() throws Exception {
        assertEquals("a=%C3%A4", toQuery(null, "a", "ä"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toQueryFormFieldsParseUrlQuery() throws Exception {
        final List<NameValuePair> params = new ArrayList<>();
        params.add(new NameValuePair("a b&c", "1 + 2 = 3; 100% €"));
        params.add(new NameValuePair("name", null));
        params.add(new NameValuePair("empty", ""));

        final String query = HttpUtils.toQueryFormFields(params, UTF_8);
        final List<NameValuePair> result = HttpUtils.parseUrlQuery(query, UTF_8);
        assertEquals(params, result);
    }

    private static String toQuery(final Charset charset, final String... namesAndValues) {
        final List<NameValuePair> params = new ArrayList<>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            params.add(new NameValuePair(namesAndValues[i], namesAndValues[i + 1]));
        }
        return HttpUtils.toQueryFormFields(params, charset);
    }

    // parseRefreshUrl

    private static String refreshUrl(final String refresh) {
        // the time is always a single digit in these tests
        return HttpUtils.parseRefreshUrl(refresh, 1);
    }

    /**
     * The url is not changed (case sensitive).
     */
    @Test
    public void parseRefreshUrlCaseSensitive() {
        assertEquals("http://Host/Path?Query=Value#Frag", refreshUrl("5;url=http://Host/Path?Query=Value#Frag"));
        assertEquals("Path/File.html?Query=Value", refreshUrl("5;URL=Path/File.html?Query=Value"));
        assertEquals("Path/File.html", refreshUrl("5;Path/File.html"));
    }

    /**
     * The label 'url' is case-insensitive.
     */
    @Test
    public void parseRefreshUrlLabelCaseInsensitive() {
        assertEquals("Foo", refreshUrl("5;url=Foo"));
        assertEquals("Foo", refreshUrl("5;URL=Foo"));
        assertEquals("Foo", refreshUrl("5;uRl=Foo"));
    }

    /**
     * The separators between time and url.
     */
    @Test
    public void parseRefreshUrlSeparator() {
        assertEquals("Foo", refreshUrl("5;Foo"));
        assertEquals("Foo", refreshUrl("5,Foo"));
        assertEquals("Foo", refreshUrl("5 Foo"));
        assertEquals("Foo", refreshUrl("5\tFoo"));
        assertEquals("Foo", refreshUrl("5\nFoo"));
        assertEquals("Foo", refreshUrl("5\fFoo"));
        assertEquals("Foo", refreshUrl("5\rFoo"));
        assertEquals("Foo", refreshUrl("5 ; URL=Foo"));
        assertEquals("Foo", refreshUrl("5 , URL=Foo"));
    }

    /**
     * Only one ';' or ',' is a separator.
     */
    @Test
    public void parseRefreshUrlDoubleSeparator() {
        assertEquals(";Foo", refreshUrl("5;;Foo"));
        assertEquals(",URL=Foo", refreshUrl("5;,URL=Foo"));
    }

    /**
     * A missing separator is an error.
     */
    @Test
    public void parseRefreshUrlMissingSeparator() {
        assertNull(refreshUrl("5Foo"));
        assertNull(refreshUrl("5URL=Foo"));
        assertNull(refreshUrl("5=Foo"));
    }

    /**
     * No url at all.
     */
    @Test
    public void parseRefreshUrlNoUrl() {
        assertEquals("", refreshUrl("5"));
        assertEquals("", refreshUrl("5;"));
        assertEquals("", refreshUrl("5 ; "));
        assertEquals("", refreshUrl("5;URL="));
        assertEquals("", refreshUrl("5;URL= "));
    }

    /**
     * Whitespace around the '='.
     */
    @Test
    public void parseRefreshUrlWhitespaceAroundEquals() {
        assertEquals("Foo", refreshUrl("5;URL = Foo"));
        assertEquals("Foo", refreshUrl("5;URL\t=\tFoo"));
    }

    /**
     * An incomplete label is part of the url.
     */
    @Test
    public void parseRefreshUrlIncompleteLabel() {
        assertEquals("url", refreshUrl("5;url"));
        assertEquals("urlFoo", refreshUrl("5;urlFoo"));
        assertEquals("url Foo", refreshUrl("5;url Foo"));
        assertEquals("uFoo", refreshUrl("5;uFoo"));
        assertEquals("urFoo", refreshUrl("5;urFoo"));
    }

    /**
     * Quoted urls.
     */
    @Test
    public void parseRefreshUrlQuoted() {
        assertEquals("Foo", refreshUrl("5;URL='Foo'"));
        assertEquals("Foo", refreshUrl("5;URL=\"Foo\""));
        assertEquals("Foo", refreshUrl("5;'Foo'"));
        assertEquals("Foo Bar", refreshUrl("5;URL='Foo Bar'"));
    }

    /**
     * The url ends at the closing quote.
     */
    @Test
    public void parseRefreshUrlQuotedTrailingText() {
        assertEquals("Foo", refreshUrl("5;URL='Foo'Bar"));
        assertEquals("Foo", refreshUrl("5;URL=\"Foo\" Bar"));
        assertEquals("Foo\"Bar", refreshUrl("5;URL='Foo\"Bar'"));
    }

    /**
     * A missing closing quote is ignored, a quote without an opening quote is part of the url.
     */
    @Test
    public void parseRefreshUrlUnbalancedQuotes() {
        assertEquals("Foo", refreshUrl("5;URL='Foo"));
        assertEquals("Foo'", refreshUrl("5;URL=Foo'"));
        assertEquals("Foo\"", refreshUrl("5;URL=Foo\""));
    }
}
