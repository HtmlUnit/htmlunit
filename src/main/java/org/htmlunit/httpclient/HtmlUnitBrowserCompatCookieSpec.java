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
package org.htmlunit.httpclient;

import static org.htmlunit.BrowserVersionFeatures.HTTP_COOKIE_HOST_PREFIX_ALLOWS_DOMAIN_OF_HOST;
import static org.htmlunit.BrowserVersionFeatures.HTTP_COOKIE_HOST_PREFIX_PATH_ATTRIBUTE_OPTIONAL;

import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.hc.client5.http.cookie.Cookie;
import org.apache.hc.client5.http.cookie.CookieAttributeHandler;
import org.apache.hc.client5.http.cookie.CookieOrigin;
import org.apache.hc.client5.http.cookie.CookiePathComparator;
import org.apache.hc.client5.http.cookie.CookieRestrictionViolationException;
import org.apache.hc.client5.http.cookie.MalformedCookieException;
import org.apache.hc.client5.http.impl.cookie.BasicClientCookie;
import org.apache.hc.client5.http.impl.cookie.CookieSpecBase;
import org.apache.hc.core5.http.FormattedHeader;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.message.BasicHeader;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.util.CharArrayBuffer;
import org.apache.hc.core5.util.Tokenizer;
import org.htmlunit.BrowserVersion;
import org.htmlunit.HttpHeader;
import org.htmlunit.util.StringUtils;

/**
 * Customized BrowserCompatSpec for HtmlUnit.
 * <p>
 * Workaround for <a href="https://issues.apache.org/jira/browse/HTTPCLIENT-1006">HttpClient bug 1006</a>:
 * quotes are wrongly removed in cookie's values.
 * </p>
 * Implementation is based on the HttpClient code.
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
 * @author Manoj Kumar
 */
public class HtmlUnitBrowserCompatCookieSpec extends CookieSpecBase {

    /** The cookie name used for cookies with no name (HttpClient doesn't like empty names). */
    public static final String EMPTY_COOKIE_NAME = "HTMLUNIT_EMPTY_COOKIE";

    /** Workaround for domain of local files. */
    public static final String LOCAL_FILESYSTEM_DOMAIN = "LOCAL_FILESYSTEM";

    private static final String SECURE_PREFIX = "__Secure-";
    private static final String HOST_PREFIX = "__Host-";
    private static final String COOKIE_MESSAGE_PREFIX = "Cookie '";
    private static final String SET_COOKIE = "Set-Cookie";

    /**
     * Comparator for sending cookies in right order.
     * See specification:
     * - RFC2109 (#4.3.4) http://www.ietf.org/rfc/rfc2109.txt
     * - RFC2965 (#3.3.4) http://www.ietf.org/rfc/rfc2965.txt http://www.ietf.org/rfc/rfc2109.txt
     */
    private static final Comparator<Cookie> COOKIE_COMPARATOR = CookiePathComparator.INSTANCE;

    // 1970-01-01T00:00:00Z
    @SuppressWarnings("PMD.ReplaceJavaUtilDate") // SimpleDateFormat.set2DigitYearStart() needs a Date
    static final Date DATE_1_1_1970 = new Date(0L);

    private final BrowserVersion browserVersion_;

    /**
     * Constructor.
     *
     * @param browserVersion the {@link BrowserVersion} to simulate
     */
    public HtmlUnitBrowserCompatCookieSpec(final BrowserVersion browserVersion) {
        super(new HtmlUnitDomainHandler(),
                new HtmlUnitPathHandler(),
                new HtmlUnitMaxAgeHandler(),
                new HtmlUnitSecureHandler(),
                new HtmlUnitExpiresHandler(browserVersion),
                new HtmlUnitHttpOnlyHandler(),
                new HtmlUnitSameSiteHandler());
        browserVersion_ = browserVersion;
    }

    /**
     * {@inheritDoc}
     * Additionally checks the cookie name prefixes '__Secure-' and '__Host-' (case-insensitive).
     * The value of a cookie without a name must not start with one of these prefixes.
     *
     * @see <a href="https://datatracker.ietf.org/doc/html/draft-ietf-httpbis-rfc6265bis#name-cookie-name-prefixes">
     *     RFC 6265bis - Cookie Name Prefixes</a>
     */
    @Override
    public void validate(final Cookie cookie, final CookieOrigin origin) throws MalformedCookieException {
        super.validate(cookie, origin);

        final String name = cookie.getName();
        if (EMPTY_COOKIE_NAME.equals(name)) {
            final String value = cookie.getValue();
            if (StringUtils.startsWithIgnoreCase(value, SECURE_PREFIX)
                    || StringUtils.startsWithIgnoreCase(value, HOST_PREFIX)) {
                throw new CookieRestrictionViolationException(
                        "The value of a cookie without a name must not start with a cookie name prefix");
            }
        }
        else if (StringUtils.startsWithIgnoreCase(name, SECURE_PREFIX)) {
            if (!cookie.isSecure()) {
                throw new CookieRestrictionViolationException(
                        COOKIE_MESSAGE_PREFIX + name + "' requires the 'secure' attribute");
            }
        }
        else if (StringUtils.startsWithIgnoreCase(name, HOST_PREFIX)) {
            validateHostPrefix(cookie, origin);
        }
    }

    /**
     * A '__Host-' cookie has to be secure and host-only (no domain attribute) and has to use the path '/'.
     *
     * @param cookie the cookie to check
     * @param origin the origin of the cookie
     * @throws CookieRestrictionViolationException if the cookie violates the rules
     */
    private void validateHostPrefix(final Cookie cookie, final CookieOrigin origin)
            throws CookieRestrictionViolationException {
        final String name = cookie.getName();
        if (!cookie.isSecure()) {
            throw new CookieRestrictionViolationException(
                    COOKIE_MESSAGE_PREFIX + name + "' requires the 'secure' attribute");
        }

        if (cookie.containsAttribute(Cookie.DOMAIN_ATTR)) {
            String domain = cookie.getDomain();
            if (domain != null && domain.startsWith(".")) {
                domain = domain.substring(1);
            }
            final boolean domainOfHost = domain != null && domain.equalsIgnoreCase(origin.getHost());
            if (!domainOfHost || !browserVersion_.hasFeature(HTTP_COOKIE_HOST_PREFIX_ALLOWS_DOMAIN_OF_HOST)) {
                throw new CookieRestrictionViolationException(
                        COOKIE_MESSAGE_PREFIX + name + "' does not allow the 'domain' attribute");
            }
        }

        if (!"/".equals(cookie.getPath())
                || (!browserVersion_.hasFeature(HTTP_COOKIE_HOST_PREFIX_PATH_ATTRIBUTE_OPTIONAL)
                        && !cookie.containsAttribute(Cookie.PATH_ATTR))) {
            throw new CookieRestrictionViolationException(
                    COOKIE_MESSAGE_PREFIX + name + "' requires the 'path' attribute '/'");
        }
    }

    /**
     * A hack to support cookies without a name; such cookies get the name {@link #EMPTY_COOKIE_NAME}.
     *
     * @param header the cookie header
     * @return the given header or a new header with the cookie name added
     */
    private static Header supportEmptyCookieName(final Header header) {
        final String text = header.getValue();
        int endPos = text.indexOf(';');
        if (endPos < 0) {
            endPos = text.indexOf('=');
        }
        else {
            final int pos = text.indexOf('=');
            if (pos > endPos) {
                endPos = -1;
            }
            else {
                endPos = pos;
            }
        }
        if (endPos < 0) {
            return new BasicHeader(header.getName(), EMPTY_COOKIE_NAME + "=" + header.getValue());
        }
        if (endPos == 0 || StringUtils.isBlank(text.substring(0, endPos))) {
            return new BasicHeader(header.getName(), EMPTY_COOKIE_NAME + header.getValue());
        }
        return header;
    }

    /**
     * Checks for the control characters %x00-08 / %x0A-1F / %x7F; the tab is allowed.
     *
     * @param text the text to check
     * @return {@code true} if the text contains at least one of these characters
     */
    private static boolean containsControlCharacter(final String text) {
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (c < ' ' && c != '\t' || c == 0x7F) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@inheritDoc}
     * Like the browsers, the 'Set-Cookie' header is parsed in the Netscape style; the cookie
     * attributes 'version' and 'comment' are ignored. A header with a control character (except
     * the tab) is rejected.
     *
     * @see <a href="https://datatracker.ietf.org/doc/html/draft-ietf-httpbis-rfc6265bis#name-the-set-cookie-header-field">
     *     RFC 6265bis - The Set-Cookie Header Field</a>
     */
    @Override
    public List<Cookie> parse(final Header rawHeader, final CookieOrigin origin) throws MalformedCookieException {
        final Header header = supportEmptyCookieName(rawHeader);

        final String headername = header.getName();
        if (!SET_COOKIE.equalsIgnoreCase(headername)) {
            throw new MalformedCookieException("Unrecognized cookie header '" + header + "'");
        }
        if (containsControlCharacter(header.getValue())) {
            throw new MalformedCookieException("Cookie contains a control character");
        }

        // Netscape style cookies do not correctly support multiple header elements
        // (comma cannot be treated as an element separator)
        final CharArrayBuffer buffer;
        final Tokenizer.Cursor cursor;
        if (header instanceof FormattedHeader formattedHeader) {
            buffer = formattedHeader.getBuffer();
            cursor = new Tokenizer.Cursor(formattedHeader.getValuePos(), buffer.length());
        }
        else {
            final String s = header.getValue();
            if (s == null) {
                throw new MalformedCookieException("Header value is null");
            }
            buffer = new CharArrayBuffer(s.length());
            buffer.append(s);
            cursor = new Tokenizer.Cursor(0, buffer.length());
        }

        final NameValuePair nameValue = NetscapeDraftHeaderParser.parseNameValuePair(buffer, cursor);
        final String name = nameValue.getName();
        if (name == null || name.isEmpty()) {
            throw new MalformedCookieException("Cookie name may not be empty");
        }
        final List<NameValuePair> attribs = new ArrayList<>();
        while (!cursor.atEnd()) {
            attribs.add(NetscapeDraftHeaderParser.parseNameValuePair(buffer, cursor));
        }

        final BasicClientCookie cookie = new BasicClientCookie(name, nameValue.getValue());
        // used for the SameSite handling (Lax-allowing-unsafe)
        cookie.setCreationDate(Instant.now());
        cookie.setPath(getDefaultPath(origin));
        cookie.setDomain(getDefaultDomain(origin));

        // cycle through the parameters
        for (int j = attribs.size() - 1; j >= 0; j--) {
            final NameValuePair attrib = attribs.get(j);
            final String s = attrib.getName().toLowerCase(Locale.ROOT);
            cookie.setAttribute(s, attrib.getValue());
            final CookieAttributeHandler handler = findAttribHandler(s);
            if (handler != null) {
                handler.parse(cookie, attrib.getValue());
            }
        }

        // re-add quotes around value if parsing as incorrectly trimmed them
        if (header.getValue().contains(cookie.getName() + "=\"" + cookie.getValue())) {
            cookie.setValue('"' + cookie.getValue() + '"');
        }
        return Collections.singletonList(cookie);
    }

    @Override
    public List<Header> formatCookies(final List<Cookie> cookies) {
        final List<Cookie> sorted = new ArrayList<>(cookies);
        sorted.sort(COOKIE_COMPARATOR);

        final StringBuilder buffer = new StringBuilder(20 * sorted.size());
        final int size = sorted.size();
        for (int i = 0; i < size; i++) {
            final Cookie cookie = sorted.get(i);
            if (i > 0) {
                buffer.append("; ");
            }
            // Netscape style cookies do not support quoted values
            buffer.append(cookie.getName()).append('=');
            final String cookieValue = cookie.getValue();
            if (cookieValue != null) {
                buffer.append(cookieValue);
            }
        }
        final List<Header> headers = new ArrayList<>(1);
        headers.add(new BasicHeader(HttpHeader.COOKIE, buffer.toString()));
        return headers;
    }

    @Override
    public String toString() {
        return "compatibility";
    }

    private static final class NetscapeDraftHeaderParser {

        private static final char PARAM_DELIMITER = ';';

        // IMPORTANT!
        // These private static variables must be treated as immutable and never exposed outside this class
        private static final BitSet TOKEN_DELIMS = Tokenizer.INIT_BITSET('=', PARAM_DELIMITER);
        private static final BitSet VALUE_DELIMS = Tokenizer.INIT_BITSET(PARAM_DELIMITER);

        private static final Tokenizer TOKENIZER = Tokenizer.INSTANCE;

        static NameValuePair parseNameValuePair(final CharArrayBuffer buffer, final Tokenizer.Cursor cursor) {
            final String name = TOKENIZER.parseToken(buffer, cursor, TOKEN_DELIMS);
            if (cursor.atEnd()) {
                return new BasicNameValuePair(name, null);
            }

            final int delim = buffer.charAt(cursor.getPos());
            cursor.updatePos(cursor.getPos() + 1);
            if (delim != '=') {
                return new BasicNameValuePair(name, null);
            }

            final String value = TOKENIZER.parseToken(buffer, cursor, VALUE_DELIMS);
            if (!cursor.atEnd()) {
                cursor.updatePos(cursor.getPos() + 1);
            }

            return new BasicNameValuePair(name, value);
        }
    }
}
