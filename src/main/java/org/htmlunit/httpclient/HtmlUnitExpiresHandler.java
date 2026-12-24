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
package org.htmlunit.httpclient;

import static org.htmlunit.BrowserVersionFeatures.HTTP_COOKIE_EXTENDED_DATE_PATTERNS_1;
import static org.htmlunit.BrowserVersionFeatures.HTTP_COOKIE_EXTENDED_DATE_PATTERNS_2;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Pattern;

import org.apache.hc.client5.http.cookie.CommonCookieAttributeHandler;
import org.apache.hc.client5.http.cookie.Cookie;
import org.apache.hc.client5.http.cookie.MalformedCookieException;
import org.apache.hc.client5.http.cookie.SetCookie;
import org.apache.hc.client5.http.impl.cookie.AbstractCookieAttributeHandler;
import org.htmlunit.BrowserVersion;

/**
 * Handler for the 'expires' attribute of cookies; supports the date formats of the browsers.
 *
 * @author Mike Bowler
 * @author Noboru Sinohara
 * @author David D. Kilzer
 * @author Marc Guillemot
 * @author Brad Clarke
 * @author Ahmed Ashour
 * @author Nicolas Belisle
 * @author Ronald Brill
 * @author John J Murdoch
 */
final class HtmlUnitExpiresHandler extends AbstractCookieAttributeHandler
        implements CommonCookieAttributeHandler {

    // simplified patterns from BrowserCompatSpec, with yy patterns before similar yyyy patterns
    private static final Pattern DATE_SEPARATORS = Pattern.compile("[ ,:-]+");

    private static final String[] DEFAULT_DATE_PATTERNS = {
        "EEE MMM dd yyyy HH mm ss 'GMT'Z",
        "EEE dd MMM yy HH mm ss zzz",
        "EEE dd MMM yyyy HH mm ss zzz",
        "EEE MMM d HH mm ss yyyy",
        "EEE dd MMM yy HH mm ss z ",
        "EEE dd MMM yyyy HH mm ss z ",
        "EEE dd MM yy HH mm ss z ",
        "EEE dd MM yyyy HH mm ss z ",
    };

    private static final String[] EXTENDED_DATE_PATTERNS_1 = {
        "EEE MMM dd yyyy HH mm ss 'GMT'Z",
        "EEE dd MMM yy HH mm ss zzz",
        "EEE dd MMM yyyy HH mm ss zzz",
        "EEE MMM d HH mm ss yyyy",
        "EEE dd MMM yy HH mm ss z ",
        "EEE dd MMM yyyy HH mm ss z ",
        "EEE dd MM yy HH mm ss z ",
        "EEE dd MM yyyy HH mm ss z ",
        "d/M/yyyy"
    };

    private static final String[] EXTENDED_DATE_PATTERNS_2 = {
        "EEE MMM dd yyyy HH mm ss 'GMT'Z",
        "EEE dd MMM yy HH mm ss zzz",
        "EEE dd MMM yyyy HH mm ss zzz",
        "EEE MMM d HH mm ss yyyy",
        "EEE dd MMM yy HH mm ss z ",
        "EEE dd MMM yyyy HH mm ss z ",
        "EEE dd MM yy HH mm ss z ",
        "EEE dd MM yyyy HH mm ss z ",
        "EEE dd MMM yy HH MM ss z",
        "MMM dd yy HH mm ss"
    };

    private final BrowserVersion browserVersion_;

    // 2000-01-01T00:00:00Z, the start of the two digit years if no browser version is given
    private static final long DEFAULT_TWO_DIGIT_YEAR_START = 946_684_800_000L;

    private static final TimeZone GMT = TimeZone.getTimeZone("GMT");

    HtmlUnitExpiresHandler(final BrowserVersion browserVersion) {
        super();
        browserVersion_ = browserVersion;
    }

    @Override
    public void parse(final SetCookie cookie, final String value) throws MalformedCookieException {
        final String unquoted = value.startsWith("\"") && value.endsWith("\"")
                                    ? value.substring(1, value.length() - 1)
                                    : value;
        final String date = DATE_SEPARATORS.matcher(unquoted).replaceAll(" ");

        Date startDate = null;
        String[] datePatterns = DEFAULT_DATE_PATTERNS;

        if (null != browserVersion_) {
            startDate = HtmlUnitBrowserCompatCookieSpec.DATE_1_1_1970;

            if (browserVersion_.hasFeature(HTTP_COOKIE_EXTENDED_DATE_PATTERNS_1)) {
                datePatterns = EXTENDED_DATE_PATTERNS_1;
            }

            if (browserVersion_.hasFeature(HTTP_COOKIE_EXTENDED_DATE_PATTERNS_2)) {
                datePatterns = EXTENDED_DATE_PATTERNS_2;
            }
        }

        final Date expiry = parseDate(date, datePatterns, startDate);
        cookie.setExpiryDate(expiry == null ? null : expiry.toInstant());
    }

    /**
     * Parses the date value using the given date patterns (US locale, GMT); the first pattern
     * parsing a prefix of the value wins.
     *
     * @param dateValue the value to parse
     * @param datePatterns the patterns of {@link SimpleDateFormat}
     * @param startDate the start of the 100 year period of two digit years, may be null
     * @return the date or null if the value could not be parsed
     */
    @SuppressWarnings("PMD.ReplaceJavaUtilDate") // SimpleDateFormat supports the browser patterns
    static Date parseDate(final String dateValue, final String[] datePatterns, final Date startDate) {
        String value = dateValue;
        // trim single quotes around the date
        if (value.length() > 1 && value.startsWith("'") && value.endsWith("'")) {
            value = value.substring(1, value.length() - 1);
        }

        final Date twoDigitYearStart = startDate == null ? new Date(DEFAULT_TWO_DIGIT_YEAR_START) : startDate;
        for (final String datePattern : datePatterns) {
            final SimpleDateFormat dateParser = new SimpleDateFormat(datePattern, Locale.US);
            dateParser.setTimeZone(GMT);
            dateParser.set2DigitYearStart(twoDigitYearStart);
            final ParsePosition pos = new ParsePosition(0);
            final Date result = dateParser.parse(value, pos);
            if (pos.getIndex() != 0) {
                return result;
            }
        }
        return null;
    }

    @Override
    public String getAttributeName() {
        return Cookie.EXPIRES_ATTR;
    }
}
