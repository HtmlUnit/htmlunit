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

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.StringUtils;

/**
 * Http related utils.
 *
 * @author Ronald Brill
 */
public final class HttpUtils {

    /**
     * Safe characters for x-www-form-urlencoded data;
     * i.e. alphanumeric plus {@code "-", "_", ".", "*"}
     */
    private static final BitSet URLENCODER   = new BitSet(256);

    static {
        for (int i = 'a'; i <= 'z'; i++) {
            URLENCODER.set(i);
        }
        for (int i = 'A'; i <= 'Z'; i++) {
            URLENCODER.set(i);
        }

        for (int i = '0'; i <= '9'; i++) {
            URLENCODER.set(i);
        }
        URLENCODER.set('_');
        URLENCODER.set('-');
        URLENCODER.set('.');
        URLENCODER.set('*');
    }

    /**
     * Date format pattern used to parse HTTP date headers in RFC 1123 format.
     */
    private static final String PATTERN_RFC1123 = "EEE, dd MMM yyyy HH:mm:ss zzz";

    /** RFC 1123 date formatter. */
    private static final DateTimeFormatter FORMATTER_RFC1123 = new DateTimeFormatterBuilder()
            .parseLenient()
            .parseCaseInsensitive()
            .appendPattern(PATTERN_RFC1123)
            .toFormatter(Locale.ENGLISH);

    /**
     * Date format pattern used to parse HTTP date headers in RFC 1036 format.
     */
    public static final String PATTERN_RFC1036 = "EEE, dd-MMM-yy HH:mm:ss zzz";

    /** RFC 1036 date formatter. */
    private static final DateTimeFormatter FORMATTER_RFC1036 = new DateTimeFormatterBuilder()
            .parseLenient()
            .parseCaseInsensitive()
            .appendPattern(PATTERN_RFC1036)
            .toFormatter(Locale.ENGLISH);

    /**
     * Date format pattern used to parse HTTP date headers in ANSI C
     * {@code asctime()} format.
     */
    private static final String PATTERN_ASCTIME = "EEE MMM d HH:mm:ss yyyy";

    private static final ZoneId GMT_ID = ZoneId.of("GMT");
    private static final TimeZone GMT = TimeZone.getTimeZone("GMT");

    /** ASCII time date formatter; this format has no time zone (always GMT). */
    private static final DateTimeFormatter FORMATTER_ASCTIME = new DateTimeFormatterBuilder()
            .parseLenient()
            .parseCaseInsensitive()
            .appendPattern(PATTERN_ASCTIME)
            .toFormatter(Locale.ENGLISH)
            .withZone(GMT_ID);

    /**
     * Standard date formatters: {@link #FORMATTER_RFC1123}, {@link #FORMATTER_RFC1036}, {@link #FORMATTER_ASCTIME}.
     */
    private static final DateTimeFormatter[] STANDARD_PATTERNS = {
        FORMATTER_RFC1123,
        FORMATTER_RFC1036,
        FORMATTER_ASCTIME
    };

    /**
     * Parses a date value.  The formats used for parsing the date value are retrieved from
     * the default http params.
     *
     * @param dateValue the date value to parse
     *
     * @return the parsed date or null if input could not be parsed
     */
    public static Date parseDate(final String dateValue) {
        if (dateValue == null) {
            return null;
        }

        String v = dateValue;
        // trim single quotes around date if present
        if (v.length() > 1 && v.startsWith("'") && v.endsWith("'")) {
            v = v.substring(1, v.length() - 1);
        }
        // the asctime() format pads the day with a space (e.g. 'Wed Nov  3 00:00:00 2004')
        v = v.replace("  ", " ");

        for (final DateTimeFormatter dateFormatter : STANDARD_PATTERNS) {
            try {
                return new Date(Instant.from(dateFormatter.parse(v)).toEpochMilli());
            }
            catch (final DateTimeException ignored) {
                // ignore, includes DateTimeParseException
            }
        }
        return null;
    }

    /**
     * Formats the given date according to the RFC 1123 pattern (e.g. {@code Sun, 06 Nov 1994 08:49:37 GMT}).
     * <p>
     * This is a replacement for {@code org.apache.http.client.utils.DateUtils.formatDate(Date)} of
     * HttpClient 4 and produces the same result; like HttpClient (and {@link java.text.SimpleDateFormat})
     * the Julian calendar is used for dates before the Gregorian cutover (October 15, 1582).
     * </p>
     *
     * @param date The date to format.
     * @return An RFC 1123 formatted date string.
     * @throws IllegalArgumentException if the date is {@code null}
     *
     * @see #PATTERN_RFC1123
     */
    public static String formatDate(final Date date) {
        if (date == null) {
            throw new IllegalArgumentException("Date may not be null");
        }

        // SimpleDateFormat is not thread safe
        final SimpleDateFormat format = new SimpleDateFormat(PATTERN_RFC1123, Locale.US);
        format.setTimeZone(GMT);
        return format.format(date);
    }

    /**
     * Returns a list of {@link NameValuePair}s URI query parameters.
     * By convention, {@code '&'} and {@code ';'} are accepted as parameter separators.
     *
     * @param s URI query component.
     * @param charset charset to use when decoding the parameters.
     * @return list of query parameters.
     */
    public static List<NameValuePair> parseUrlQuery(final String s, final Charset charset) {
        if (s == null) {
            return new ArrayList<>(0);
        }

        final BitSet delimSet = new BitSet();
        delimSet.set('&');
        delimSet.set(';');

        final ParseRange cursor = new ParseRange(0, s.length());
        final List<NameValuePair> list = new ArrayList<>();
        while (!cursor.atEnd()) {
            delimSet.set('=');
            final String name = parseToken(s, cursor, delimSet);
            String value = null;
            if (!cursor.atEnd()) {
                final int delim = s.charAt(cursor.getPos());
                cursor.updatePos(cursor.getPos() + 1);
                if (delim == '=') {
                    delimSet.clear('=');
                    value = parseToken(s, cursor, delimSet);
                    if (!cursor.atEnd()) {
                        cursor.updatePos(cursor.getPos() + 1);
                    }
                }
            }
            if (!name.isEmpty()) {
                list.add(new NameValuePair(
                        decodeFormFields(name, charset),
                        decodeFormFields(value, charset)));
            }
        }
        return list;
    }

    private static String decodeFormFields(final String content, final Charset charset) {
        if (content == null) {
            return null;
        }

        final Charset cs = charset == null ? StandardCharsets.UTF_8 : charset;
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(content.length());
        final int length = content.length();
        int i = 0;
        while (i < length) {
            final char c = content.charAt(i);
            if (c == '%' && i + 2 < length) {
                final int u = hexValue(content.charAt(i + 1));
                final int l = hexValue(content.charAt(i + 2));
                if (u == -1 || l == -1) {
                    // like the browsers, only the percent char is kept
                    bytes.write('%');
                    i++;
                }
                else {
                    bytes.write((u << 4) + l);
                    i += 3;
                }
            }
            else if (c == '+') {
                bytes.write(' ');
                i++;
            }
            else if (c < 0x80) {
                bytes.write(c);
                i++;
            }
            else {
                // not encoded non ASCII chars (e.g. from a request body) are encoded using the charset
                int end = i + 1;
                while (end < length && content.charAt(end) >= 0x80) {
                    end++;
                }
                final byte[] encoded = content.substring(i, end).getBytes(cs);
                bytes.write(encoded, 0, encoded.length);
                i = end;
            }
        }
        return new String(bytes.toByteArray(), cs);
    }

    private static int hexValue(final char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'a' && c <= 'f') {
            return c - 'a' + 10;
        }
        if (c >= 'A' && c <= 'F') {
            return c - 'A' + 10;
        }
        return -1;
    }

    /**
     * Converts the specified form parameters to a URL-encoded query string.
     *
     * @param parameters the form parameters
     * @param charset the character set to use for encoding
     * @return the URL-encoded query string
     */
    public static String toQueryFormFields(final Iterable<? extends NameValuePair> parameters, final Charset charset) {
        final StringBuilder result = new StringBuilder();
        for (final NameValuePair parameter : parameters) {
            final String encodedName = encodeFormFields(parameter.getName(), charset);
            final String encodedValue = encodeFormFields(parameter.getValue(), charset);
            if (result.length() > 0) {
                result.append('&');
            }
            result.append(encodedName);
            if (encodedValue != null) {
                result.append('=').append(encodedValue);
            }
        }
        return result.toString();
    }

    private static String encodeFormFields(final String content, final Charset charset) {
        if (content == null) {
            return null;
        }

        final StringBuilder buf = new StringBuilder();
        final ByteBuffer bb = (charset == null ? StandardCharsets.UTF_8 : charset).encode(content);
        while (bb.hasRemaining()) {
            final int b = bb.get() & 0xff;
            if (URLENCODER.get(b)) {
                buf.append((char) b);
            }
            else if (b == ' ') {
                buf.append('+');
            }
            else {
                buf.append('%');
                final char hex1 = Character.toUpperCase(Character.forDigit((b >> 4) & 0xF, 16));
                final char hex2 = Character.toUpperCase(Character.forDigit(b & 0xF, 16));
                buf.append(hex1).append(hex2);
            }
        }
        return buf.toString();
    }

    private HttpUtils() {
        // util class
    }

    /**
     * Extracts from the sequence of chars a token terminated with any of the given delimiters
     * discarding semantically insignificant whitespace characters.
     *
     * @param buf buffer with the sequence of chars to be parsed
     * @param range defines the bounds and current position of the buffer
     * @param delimiters set of delimiting characters. Can be {@code null} if the token
     *        is not delimited by any character.
     */
    private static String parseToken(final String buf, final ParseRange range, final BitSet delimiters) {
        final StringBuilder dst = new StringBuilder();
        boolean whitespace = false;
        while (!range.atEnd()) {
            final char current = buf.charAt(range.getPos());
            if (delimiters.get(current)) {
                break;
            }
            else if (isWhitespace(current)) {
                skipWhiteSpace(buf, range);
                whitespace = true;
            }
            else {
                if (whitespace && dst.length() > 0) {
                    dst.append(' ');
                }
                copyContent(buf, range, delimiters, dst);
                whitespace = false;
            }
        }
        return dst.toString();
    }

    /**
     * Skips semantically insignificant whitespace characters and moves the cursor to the closest
     * non-whitespace character.
     *
     * @param buf buffer with the sequence of chars to be parsed
     * @param range defines the bounds and current position of the buffer
     */
    private static void skipWhiteSpace(final String buf, final ParseRange range) {
        int pos = range.getPos();
        final int indexTo = range.getUpperBound();

        for (int i = pos; i < indexTo; i++) {
            if (!isWhitespace(buf.charAt(i))) {
                break;
            }
            pos++;
        }
        range.updatePos(pos);
    }

    /**
     * Transfers content into the destination buffer until a whitespace character or any of
     * the given delimiters is encountered.
     *
     * @param buf buffer with the sequence of chars to be parsed
     * @param range defines the bounds and current position of the buffer
     * @param delimiters set of delimiting characters. Can be {@code null} if the value
     *        is delimited by a whitespace only.
     * @param dst destination buffer
     */
    private static void copyContent(final String buf, final ParseRange range,
            final BitSet delimiters, final StringBuilder dst) {
        int pos = range.getPos();
        final int indexTo = range.getUpperBound();

        for (int i = pos; i < indexTo; i++) {
            final char current = buf.charAt(i);
            if (delimiters.get(current) || isWhitespace(current)) {
                break;
            }
            pos++;
            dst.append(current);
        }

        range.updatePos(pos);
    }

    private static boolean isWhitespace(final char ch) {
        return ch == ' ' || ch == '\t' || ch == '\r' || ch == '\n';
    }

    private static final class ParseRange {
        private final int upperBound_;
        private int pos_;

        ParseRange(final int pos, final int upperBound) {
            upperBound_ = upperBound;
            pos_ = pos;
        }

        int getPos() {
            return pos_;
        }

        int getUpperBound() {
            return upperBound_;
        }

        void updatePos(final int pos) {
            pos_ = pos;
        }

        boolean atEnd() {
            return pos_ >= upperBound_;
        }
    }

    /**
     * Extracts the url from a refresh value (meta tag or Refresh response header), starting at the
     * position directly after the time. Only the label 'url' is case-insensitive, the url
     * itself is returned unchanged.
     *
     * @param refresh the refresh value
     * @param start the position directly after the time
     * @return the url string (empty if there is no url) or {@code null} if the separator
     *         after the time is missing
     * @see <a href="https://html.spec.whatwg.org/multipage/semantics.html#shared-declarative-refresh-steps">
     *      HTML Standard - shared declarative refresh steps</a>
     */
    public static String parseRefreshUrl(final String refresh, final int start) {
        final int length = refresh.length();
        int position = start;

        if (position < length) {
            final char separator = refresh.charAt(position);
            if (separator != ';' && separator != ',' && !StringUtils.isAsciiWhitespace(separator)) {
                return null;
            }
            position = skipAsciiWhitespace(refresh, position);
            if (position < length && (refresh.charAt(position) == ';' || refresh.charAt(position) == ',')) {
                position++;
            }
            position = skipAsciiWhitespace(refresh, position);
        }

        if (position >= length) {
            return "";
        }

        // 'url =' is optional; if the label is incomplete, the whole remainder is the url
        final int urlStart = position;
        if (isCharAt(refresh, position, 'u', 'U')) {
            position++;
            if (!isCharAt(refresh, position, 'r', 'R')) {
                return refresh.substring(urlStart);
            }
            position++;
            if (!isCharAt(refresh, position, 'l', 'L')) {
                return refresh.substring(urlStart);
            }
            position++;
            position = skipAsciiWhitespace(refresh, position);
            if (!isCharAt(refresh, position, '=', '=')) {
                return refresh.substring(urlStart);
            }
            position++;
            position = skipAsciiWhitespace(refresh, position);
        }

        // skip quotes
        char quote = 0;
        if (isCharAt(refresh, position, '"', '\'')) {
            quote = refresh.charAt(position);
            position++;
        }

        String urlString = refresh.substring(position);
        if (quote != 0) {
            final int end = urlString.indexOf(quote);
            if (end > -1) {
                urlString = urlString.substring(0, end);
            }
        }
        return urlString;
    }

    private static boolean isCharAt(final String string, final int position, final char c1, final char c2) {
        if (position >= string.length()) {
            return false;
        }
        final char c = string.charAt(position);
        return c == c1 || c == c2;
    }

    private static int skipAsciiWhitespace(final String string, final int start) {
        int position = start;
        while (position < string.length() && StringUtils.isAsciiWhitespace(string.charAt(position))) {
            position++;
        }
        return position;
    }
}
