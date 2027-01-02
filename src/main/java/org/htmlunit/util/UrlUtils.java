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

import static java.nio.charset.StandardCharsets.US_ASCII;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.htmlunit.BrowserVersionFeatures.URL_FILE_ORIGIN_OPAQUE;
import static org.htmlunit.BrowserVersionFeatures.URL_PATH_ENCODES_PIPE;

import java.io.ByteArrayOutputStream;
import java.net.IDN;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLEncoder;
import java.net.URLStreamHandler;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.htmlunit.BrowserVersion;
import org.htmlunit.WebAssert;
import org.htmlunit.protocol.AnyHandler;
import org.htmlunit.protocol.javascript.JavaScriptURLConnection;

/**
 * URL utilities class that makes it easy to create new URLs based off of old URLs
 * without having to assemble or parse them yourself.
 *
 * @author Daniel Gredler
 * @author Martin Tamme
 * @author Sudhan Moghe
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Joerg Werner
 * @author Hartmut Arlt
 * @author Vidya m
 * @author Felipe Rocha
 */
public final class UrlUtils {

    /** "about". */
    private static final String FILE = "file";

    private static final String HTTPS = "https";

    /** The serialization of an opaque origin. */
    private static final String OPAQUE_ORIGIN = "null";

    public static final String ABOUT = "about";
    /** "about:". */
    public static final String ABOUT_SCHEME = ABOUT + ":";
    /** "about:blank". */
    public static final String ABOUT_BLANK = ABOUT_SCHEME + "blank";
    /** URL for "about:blank". */
    public static final URL URL_ABOUT_BLANK;
    /** "about:srcdoc"; the url of the document of an iframe with srcdoc attribute. */
    public static final String ABOUT_SRCDOC = ABOUT_SCHEME + "srcdoc";
    /** URL for "about:srcdoc". */
    public static final URL URL_ABOUT_SRCDOC;

    private static final URLStreamHandler JS_HANDLER;
    private static final URLStreamHandler ABOUT_HANDLER;
    private static final URLStreamHandler DATA_HANDLER;

    private static final BitSet PATH_ALLOWED_CHARS = new BitSet(256);
    private static final BitSet QUERY_ALLOWED_CHARS = new BitSet(256);
    private static final BitSet ANCHOR_ALLOWED_CHARS = new BitSet(256);

    // the percent-encode sets of the URL Standard; control chars and everything outside of ASCII
    // are always percent-encoded and therefore not listed here
    private static final String FRAGMENT_ENCODE_SET = " \"<>`";
    private static final String QUERY_ENCODE_SET = " \"#<>'";
    private static final String PATH_ENCODE_SET = " \"#<>?^`{}";
    // a backslash is already replaced by a slash if the url comes from a page
    private static final String REQUEST_PATH_ENCODE_SET = PATH_ENCODE_SET + "\\";
    private static final String USERINFO_ENCODE_SET = PATH_ENCODE_SET + "/:;=@[\\]|";

    private static final String FORBIDDEN_HOST_CHARS = " #/:<>?@[\\]^|%";

    /*
      URI allowed char initialization; based on HttpClient 3.1's URI bit sets.
     */
    static {
        // make sure the handlers are available first (before calling toUrlSafe())
        JS_HANDLER = new org.htmlunit.protocol.javascript.Handler();
        ABOUT_HANDLER = new org.htmlunit.protocol.about.Handler();
        DATA_HANDLER = new org.htmlunit.protocol.data.Handler();

        try {
            URL_ABOUT_BLANK = new URL(null, ABOUT_BLANK, ABOUT_HANDLER);
            URL_ABOUT_SRCDOC = new URL(null, ABOUT_SRCDOC, ABOUT_HANDLER);
        }
        catch (final MalformedURLException e) {
            // should never happen
            throw new RuntimeException(e);
        }

        final BitSet reserved = new BitSet(256);
        reserved.set(';');
        reserved.set('/');
        reserved.set('?');
        reserved.set(':');
        reserved.set('@');
        reserved.set('&');
        reserved.set('=');
        reserved.set('+');
        reserved.set('$');
        reserved.set(',');

        final BitSet mark = new BitSet(256);
        mark.set('-');
        mark.set('_');
        mark.set('.');
        mark.set('!');
        mark.set('~');
        mark.set('*');
        mark.set('\'');
        mark.set('(');
        mark.set(')');

        final BitSet alpha = new BitSet(256);
        for (int i = 'a'; i <= 'z'; i++) {
            alpha.set(i);
        }
        for (int i = 'A'; i <= 'Z'; i++) {
            alpha.set(i);
        }

        final BitSet digit = new BitSet(256);
        for (int i = '0'; i <= '9'; i++) {
            digit.set(i);
        }

        final BitSet alphanumeric = new BitSet(256);
        alphanumeric.or(alpha);
        alphanumeric.or(digit);

        final BitSet unreserved = new BitSet(256);
        unreserved.or(alphanumeric);
        unreserved.or(mark);

        final BitSet hex = new BitSet(256);
        hex.or(digit);
        for (int i = 'a'; i <= 'f'; i++) {
            hex.set(i);
        }
        for (int i = 'A'; i <= 'F'; i++) {
            hex.set(i);
        }

        final BitSet escaped = new BitSet(256);
        escaped.set('%');
        escaped.or(hex);

        final BitSet uric = new BitSet(256);
        uric.or(reserved);
        uric.or(unreserved);
        uric.or(escaped);

        final BitSet pchar = new BitSet(256);
        pchar.or(unreserved);
        pchar.or(escaped);
        pchar.set(':');
        pchar.set('@');
        pchar.set('&');
        pchar.set('=');
        pchar.set('+');
        pchar.set('$');
        pchar.set(',');

        final BitSet segment = new BitSet(256);
        segment.set(';');
        segment.or(pchar);

        final BitSet pathSegments = new BitSet(256);
        pathSegments.set('/');
        pathSegments.or(segment);

        final BitSet allowedAbsPath = new BitSet(256);
        allowedAbsPath.or(pathSegments);

        final BitSet allowedFragment = new BitSet(256);
        allowedFragment.or(uric);

        final BitSet allowedQuery = new BitSet(256);
        allowedQuery.or(uric);

        PATH_ALLOWED_CHARS.or(allowedAbsPath);
        QUERY_ALLOWED_CHARS.or(allowedQuery);
        ANCHOR_ALLOWED_CHARS.or(allowedFragment);
    }

    /**
     * Disallow instantiation of this class.
     */
    private UrlUtils() {
        // Empty.
    }

    /**
     * <p>Constructs a URL instance based on the specified URL string, taking into account the fact that the
     * specified URL string may represent an <code>"about:..."</code> URL, a <code>"javascript:..."</code> URL, or
     * a <code>data:...</code> URL.</p>
     *
     * <p>The caller should be sure that URL strings passed to this method will parse correctly as URLs, as
     * this method never expects to have to handle {@link MalformedURLException}s.</p>
     *
     * @param url the URL string to convert into a URL instance
     * @return the constructed URL instance
     */
    public static URL toUrlSafe(final String url) {
        try {
            return toUrlUnsafe(url);
        }
        catch (final MalformedURLException e) {
            // Should never happen.
            throw new RuntimeException(e);
        }
    }

    /**
     * <p>Constructs a URL instance based on the specified URL string, taking into account the fact that the
     * specified URL string may represent an <code>"about:..."</code> URL, a <code>"javascript:..."</code> URL, or
     * a <code>data:...</code> URL.</p>
     *
     * <p>Unlike {@link #toUrlSafe(String)}, the caller need not be sure that URL strings passed to this
     * method will parse correctly as URLs.</p>
     *
     * @param url the URL string to convert into a URL instance
     * @return the constructed URL instance
     * @throws MalformedURLException if the URL string cannot be converted to a URL instance
     */
    public static URL toUrlUnsafe(final String url) throws MalformedURLException {
        WebAssert.notNull("url", url);

        final String protocol = StringUtils.substringBefore(url, ":").toLowerCase(Locale.ROOT);

        if (protocol.isEmpty() || UrlUtils.isNormalUrlProtocol(protocol)) {
            String spec = url;
            if (!protocol.isEmpty() && isSpecialScheme(protocol)) {
                spec = backslashesToSlashes(spec);
            }
            final URL response = new URL(spec);
            if (response.getProtocol().startsWith("http")
                    && StringUtils.isEmptyOrNull(response.getHost())) {
                throw new MalformedURLException("Missing host name in url: " + url);
            }
            return response;
        }

        if (JavaScriptURLConnection.JAVASCRIPT_PREFIX.equals(protocol + ":")) {
            return new URL(null, url, JS_HANDLER);
        }

        if (ABOUT.equals(protocol)) {
            if (ABOUT_BLANK.equalsIgnoreCase(url)) {
                return URL_ABOUT_BLANK;
            }
            return new URL(null, url, ABOUT_HANDLER);
        }

        if ("data".equals(protocol)) {
            return new URL(null, url, DATA_HANDLER);
        }

        return new URL(null, url, AnyHandler.INSTANCE);
    }

    /**
     * <p>Encodes illegal characters in the specified URL's path, query string and anchor according to the URL
     * encoding rules observed in real browsers. Some chars not allowed in a {@link URI} are not encoded
     * (e.g. <code>"http://first/?a[1]=b"</code> is not changed); see {@link #toURI(URL, String)}.</p>
     *
     * <p>For example, this method changes
     * <code>"http://first/?a=b c"</code> to <code>"http://first/?a=b%20c"</code>.</p>
     *
     * <p>A '|' inside of the path is encoded (like Chrome and Edge do it).</p>
     *
     * @param url the URL to encode
     * @param charset the charset
     * @return the encoded URL
     * @see #encodeUrl(URL, Charset, BrowserVersion)
     */
    public static URL encodeUrl(final URL url, final Charset charset) {
        return encodeUrl(url, charset, true);
    }

    /**
     * Encodes illegal characters in the specified URL like {@link #encodeUrl(URL, Charset)}; a '|' inside of
     * the path is only encoded if the browser does this.
     *
     * @param url the URL to encode
     * @param charset the charset
     * @param browserVersion the browser version
     * @return the encoded URL
     */
    public static URL encodeUrl(final URL url, final Charset charset, final BrowserVersion browserVersion) {
        return encodeUrl(url, charset, browserVersion.hasFeature(URL_PATH_ENCODES_PIPE));
    }

    /**
     * Encodes illegal characters in the specified URL.
     *
     * @param url the URL to encode
     * @param charset the charset
     * @param encodePipe if {@code true} a '|' inside of the path is encoded
     * @return the encoded URL
     */
    private static URL encodeUrl(final URL url, final Charset charset, final boolean encodePipe) {
        if (!isNormalUrlProtocol(url.getProtocol())) {
            return url; // javascript:, about:, data: and anything not supported like foo:
        }

        try {
            String path = url.getPath();
            if (path != null) {
                path = percentEncode(path, REQUEST_PATH_ENCODE_SET, UTF_8);
                if (encodePipe) {
                    path = path.replace("|", "%7C");
                }
            }
            String query = url.getQuery();
            if (query != null) {
                query = percentEncode(query, QUERY_ENCODE_SET, charset);
            }
            String anchor = url.getRef();
            if (anchor != null) {
                // createNewUrl() adds the '#' only if the anchor does not start with one ('##a')
                anchor = "#" + encodeHash(anchor);
            }
            return createNewUrl(url.getProtocol(), url.getUserInfo(), url.getHost(),
                                url.getPort(), path, anchor, query);
        }
        catch (final MalformedURLException e) {
            // Impossible... I think.
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the URL with every '|' inside of the path percent-encoded if the browser does this. The URL Standard
     * does not encode this char. Opaque paths (e.g. of {@code data:} urls) are not changed.
     *
     * @param url the URL
     * @param browserVersion the browser version
     * @return the new URL or the given URL if there is nothing to encode
     * @see <a href="https://url.spec.whatwg.org/#path-percent-encode-set">URL Standard - path
     *        percent-encode set</a>
     */
    public static URL encodePipeInPath(final URL url, final BrowserVersion browserVersion) {
        final String path = url.getPath();
        if (path.indexOf('|') == -1 || path.charAt(0) != '/' || !browserVersion.hasFeature(URL_PATH_ENCODES_PIPE)) {
            return url;
        }
        try {
            return getUrlWithNewPath(url, path.replace("|", "%7C"));
        }
        catch (final MalformedURLException e) {
            return url;
        }
    }

    /**
     * Encodes and escapes the specified URI anchor string.
     *
     * @param anchor the anchor string to encode and escape
     * @return the encoded and escaped anchor string
     *
     * @deprecated as of version 6.0.0; use {@link #encodeHash(String)} instead
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public static String encodeAnchor(final String anchor) {
        if (anchor == null) {
            return null;
        }
        return encode(anchor, ANCHOR_ALLOWED_CHARS);
    }

    /**
     * Encodes the specified hash string (without the leading '#') like the fragment state of the URL parser:
     * only control chars, space, '"', '&lt;', '&gt;', '`' and everything outside of ASCII is percent encoded.
     * Tabs and newlines are removed; a '%' is never changed, therefore already encoded strings are not
     * encoded again.
     *
     * @param hash the hash string to encode
     * @return the encoded hash string
     * @see <a href="https://url.spec.whatwg.org/#fragment-percent-encode-set">URL Standard - fragment
     *        percent-encode set</a>
     */
    public static String encodeHash(final String hash) {
        if (hash == null) {
            return null;
        }

        return percentEncode(removeTabAndNewline(hash), FRAGMENT_ENCODE_SET);
    }

    /**
     * Percent-encodes control chars, everything outside of ASCII, and the given chars. A '%' is never changed;
     * therefore already encoded strings are not encoded again.
     *
     * @param value the string to encode
     * @param encodeSet the (ASCII) chars to encode
     * @return the encoded string
     * @see <a href="https://url.spec.whatwg.org/#string-utf-8-percent-encode">URL Standard - UTF-8 percent-encode</a>
     */
    private static String percentEncode(final String value, final String encodeSet) {
        return percentEncode(value, encodeSet, UTF_8);
    }

    /**
     * Percent-encodes control chars, everything outside of ASCII, and the given chars.
     *
     * @param value the string to encode
     * @param encodeSet the (ASCII) chars to encode
     * @param charset the charset used to encode the non ASCII chars
     * @return the encoded string
     * @see #percentEncode(String, String)
     */
    private static String percentEncode(final String value, final String encodeSet, final Charset charset) {
        final StringBuilder result = new StringBuilder(value.length());
        for (final byte b : StringUtils.toUsvString(value).getBytes(charset)) {
            // the bytes of non ASCII chars are negative
            if (b >= ' ' && b != 0x7F && encodeSet.indexOf(b) == -1) {
                result.append((char) b);
            }
            else {
                result.append('%')
                    .append(Character.toUpperCase(Character.forDigit((b >> 4) & 0xF, 16)))
                    .append(Character.toUpperCase(Character.forDigit(b & 0xF, 16)));
            }
        }
        return result.toString();
    }

    /**
     * Encodes the specified query string (without the leading '?') like the query state of the URL parser:
     * only control chars, space, '"', '#', '&lt;', '&gt;', the apostrophe, and everything outside of ASCII is
     * percent-encoded. Tabs and newlines are removed; a '%' is never changed, therefore already encoded strings
     * are not encoded again.
     *
     * @param query the query string to encode
     * @return the encoded query string
     * @see <a href="https://url.spec.whatwg.org/#special-query-percent-encode-set">URL Standard - special-query
     *        percent-encode set</a>
     */
    public static String encodeQuery(final String query) {
        if (query == null) {
            return null;
        }
        return percentEncode(removeTabAndNewline(query), QUERY_ENCODE_SET, UTF_8);
    }

    /**
     * Unescapes and decodes the specified string like the application/x-www-form-urlencoded parser
     * of the URL Standard.
     *
     * @param escaped the string to be unescaped and decoded
     * @return the unescaped and decoded string
     * @see <a href="https://url.spec.whatwg.org/#urlencoded-parsing">URL Standard - urlencoded parsing</a>
     */
    public static String decode(final String escaped) {
        return new String(decodeUrl(StringUtils.toUsvString(escaped).getBytes(UTF_8)), UTF_8);
    }

    /**
     * Escapes and encodes the specified string. Based on HttpClient 3.1's <code>URIUtil.encode()</code> method.
     *
     * @param unescaped the string to encode
     * @param allowed allowed characters that shouldn't be escaped
     * @return the escaped string
     */
    private static String encode(final String unescaped, final BitSet allowed) {
        final byte[] bytes = unescaped.getBytes(UTF_8);
        return new String(encodeUrl(allowed, bytes), US_ASCII);
    }

    /**
     * Encodes every occurrence of the escape character '%' in the given input
     * string that is not followed by two hexadecimal characters. The browsers don't do this, but
     * {@link URI} does not support an invalid escape sequence.
     * @param input the input
     * @return the given input string where every occurrence of <code>%</code> in
     *         invalid escape sequences has been replace by <code>%25</code>
     */
    private static String encodePercentSign(final String input) {
        final StringBuilder result = new StringBuilder(input);
        int state = 0;
        int offset = 0;
        for (int i = 0; i < input.length(); i++) {
            final char b = input.charAt(i);
            if (state == 0 && b == '%') {
                state = 1;
            }
            else if (state == 1 || state == 2) {
                if (('0' <= b && b <= '9')
                        || ('A' <= b && b <= 'F')
                        || ('a' <= b && b <= 'f')) {
                    state++;
                    if (state == 3) {
                        state = 0;
                    }
                }
                else {
                    final int st = i - state + offset;
                    result.replace(st, st + 1, "%25");
                    offset = offset + 2;
                    state = b == '%' ? 1 : 0;
                }
            }
        }
        if (state == 1 || state == 2) {
            final int st = input.length() - state + offset;
            result.replace(st, st + 1, "%25");
        }
        return result.toString();
    }

    /**
     * Creates and returns a new URL using only the protocol and authority (without the user info)
     * from the given one.
     * @param u the URL on which to base the returned URL
     * @return a new URL using only the protocol and authority from the given one
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithoutPathRefQuery(final URL u) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), getAuthorityWithoutUserInfo(u), null, null, null);
    }

    /**
     * Creates and returns a new URL using only the protocol, authority and path
     * from the given one.
     * @param u the URL on which to base the returned URL
     * @return a new URL using only the protocol and authority from the given one
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithoutRef(final URL u) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), u.getAuthority(), u.getPath(), null, u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL, ignoring the user info.
     * @param u the URL on which to base the returned URL
     * @return a new URL identical to the specified URL, ignoring the user info
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithoutUserInfo(final URL u) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), getAuthorityWithoutUserInfo(u), u.getPath(), u.getRef(), u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL, ignoring the ref and the user info;
     * this is the url used as referrer (the Fetch standard 'strip url for use as a referrer'
     * for http(s) urls).
     * @param u the URL on which to base the returned URL
     * @return a new URL identical to the specified URL, ignoring the ref and the user info
     * @throws MalformedURLException if there is a problem creating the new URL
     * @see <a href="https://fetch.spec.whatwg.org/#strip-url">Fetch Standard - strip url for use
     *     as a referrer</a>
     */
    public static URL getUrlWithoutUserInfoAndRef(final URL u) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), getAuthorityWithoutUserInfo(u), u.getPath(), null, u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL, except using the specified protocol.
     * @param u the URL on which to base the returned URL
     * @param newProtocol the new protocol to use in the returned URL
     * @return a new URL identical to the specified URL, except using the specified protocol
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewProtocol(final URL u, final String newProtocol) throws MalformedURLException {
        return createNewUrl(newProtocol, u.getAuthority(), u.getPath(), u.getRef(), u.getQuery());
    }

    /**
     * Returns the URL with the scheme changed like the {@code protocol} setter of the URL Standard does it
     * (e.g. for {@code URL.protocol}, {@code HTMLAnchorElement.protocol} and {@code location.protocol}).
     * The scheme is not changed
     * <ul>
     * <li>from a special scheme to a not special one (and the other way round),</li>
     * <li>to 'file' if the URL has credentials or a port,</li>
     * <li>from 'file' if the URL has an empty host.</li>
     * </ul>
     * A port that is the default port of the new scheme is removed.
     *
     * @param url the URL
     * @param protocol the new protocol (everything from the first ':' is ignored)
     * @return the new URL, the given URL if the scheme is not changed or {@code null} if the
     *         protocol is not a valid scheme
     * @see <a href="https://url.spec.whatwg.org/#dom-url-protocol">URL Standard - protocol setter</a>
     */
    public static URL getUrlWithNewProtocolLikeSetter(final URL url, final String protocol) {
        return getUrlWithNewProtocolLikeSetter(url, protocol, false);
    }

    /**
     * Returns the URL with the scheme changed like the {@code protocol} setter of the URL Standard does it
     * (see {@link #getUrlWithNewProtocolLikeSetter(URL, String)}).
     *
     * @param url the URL
     * @param protocol the new protocol (everything from the first ':' is ignored)
     * @param fileWithoutHost whether the host is removed if the scheme is changed to 'file' (like Firefox)
     * @return the new URL, the given URL if the scheme is not changed or {@code null} if the
     *         protocol is not a valid scheme
     */
    public static URL getUrlWithNewProtocolLikeSetter(final URL url, final String protocol,
            final boolean fileWithoutHost) {
        final String scheme = StringUtils.substringBefore(protocol, ":").trim();
        if (!isValidScheme(scheme)) {
            return null;
        }

        final String newScheme = scheme.toLowerCase(Locale.ROOT);
        final String oldScheme = url.getProtocol();
        if (newScheme.equals(oldScheme)
                || !isSpecialScheme(newScheme) || !isSpecialScheme(oldScheme)) {
            return url;
        }
        if (FILE.equals(newScheme) && (url.getUserInfo() != null || url.getPort() != -1)) {
            return url;
        }
        if (FILE.equals(oldScheme) && StringUtils.isEmptyOrNull(url.getHost())) {
            return url;
        }

        try {
            if (fileWithoutHost && FILE.equals(newScheme)) {
                return createNewUrl(newScheme, "", url.getPath(), url.getRef(), url.getQuery());
            }
            return removeRedundantPort(getUrlWithNewProtocol(url, newScheme));
        }
        catch (final MalformedURLException e) {
            return url;
        }
    }

    /**
     * Returns the URL with the port changed like the {@code port} setter of the URL Standard does it
     * (e.g. for {@code URL.port}, {@code HTMLAnchorElement.port} and {@code location.port}).
     * <ul>
     * <li>An empty string removes the port.</li>
     * <li>Only the leading digits are used; without leading digits or if the port is greater
     * than 65535 the port is not changed.</li>
     * <li>The default port of the scheme is removed.</li>
     * <li>URLs without a host and file URLs have no port.</li>
     * </ul>
     *
     * @param url the URL
     * @param port the new port
     * @param hexLetterInvalid if {@code true} the port is not changed if the leading digits are followed by
     *        one of the letters 'a' to 'f' (the browsers are different)
     * @return the new URL or the given URL if the port is not changed
     * @see <a href="https://url.spec.whatwg.org/#dom-url-port">URL Standard - port setter</a>
     */
    public static URL getUrlWithNewPortLikeSetter(final URL url, final String port,
            final boolean hexLetterInvalid) {
        if (StringUtils.isEmptyOrNull(url.getHost()) || FILE.equals(url.getProtocol())) {
            return url;
        }

        try {
            if (port.isEmpty()) {
                return getUrlWithNewPort(url, -1);
            }
            return removeRedundantPort(
                    getUrlWithNewPort(url, parsePort(removeTabAndNewline(port), url.getPort(), hexLetterInvalid)));
        }
        catch (final MalformedURLException e) {
            return url;
        }
    }

    /**
     * Returns the URL with the host and the (optional) port changed like the {@code host} setter of
     * the URL Standard does it (e.g. for {@code URL.host}, {@code HTMLAnchorElement.host} and
     * {@code location.host}).
     * <ul>
     * <li>The port is not changed if the value has no port or the port is not valid
     * (see {@link #getUrlWithNewPortLikeSetter(URL, String, boolean)}).</li>
     * <li>The URL is not changed if the value has no (valid) host or the URL has no host.</li>
     * </ul>
     *
     * @param url the URL
     * @param host the new host with an optional port (e.g. {@code "example.com:8080"})
     * @param hexLetterInvalid if {@code true} the port is not changed if the leading digits are followed by
     *        one of the letters 'a' to 'f' (the browsers are different)
     * @return the new URL or the given URL if the host is not changed
     * @see <a href="https://url.spec.whatwg.org/#dom-url-host">URL Standard - host setter</a>
     */
    public static URL getUrlWithNewHostLikeSetter(final URL url, final String host,
            final boolean hexLetterInvalid) {
        return getUrlWithNewHost(url, host, true, hexLetterInvalid);
    }

    /**
     * Returns the URL with the host changed like the {@code hostname} setter of the URL Standard does it.
     * This is like {@link #getUrlWithNewHostLikeSetter(URL, String, boolean)} but a value with a port is ignored.
     *
     * @param url the URL
     * @param hostname the new host
     * @return the new URL or the given URL if the host is not changed
     * @see <a href="https://url.spec.whatwg.org/#dom-url-hostname">URL Standard - hostname setter</a>
     */
    public static URL getUrlWithNewHostnameLikeSetter(final URL url, final String hostname) {
        return getUrlWithNewHost(url, hostname, false, false);
    }

    /**
     * Returns the URL with the host and the (optional) port changed.
     *
     * @param url the URL
     * @param host the new host with an optional port
     * @param portAllowed if {@code false} the URL is not changed if the host has a port
     * @param hexLetterInvalid if {@code true} a port is ignored if the leading digits are followed by one of
     *        the letters 'a' to 'f'
     * @return the new URL or the given URL if the host is not changed
     */
    private static URL getUrlWithNewHost(final URL url, final String host, final boolean portAllowed,
            final boolean hexLetterInvalid) {
        final boolean isFile = FILE.equals(url.getProtocol());
        if (StringUtils.isEmptyOrNull(url.getHost()) && !isFile) {
            return url;
        }

        final String value = removeTabAndNewline(host);
        int end = 0;
        boolean insideBrackets = false;
        while (end < value.length()) {
            final char c = value.charAt(end);
            if (c == '/' || c == '\\' || c == '?' || c == '#' || c == ':' && !insideBrackets) {
                break;
            }
            if (c == '[') {
                insideBrackets = true;
            }
            else if (c == ']') {
                insideBrackets = false;
            }
            end++;
        }
        if (end == 0) {
            return url;
        }

        int port = url.getPort();
        if (end < value.length() && value.charAt(end) == ':') {
            if (!portAllowed) {
                return url;
            }
            if (!isFile) {
                port = parsePort(value.substring(end + 1), port, hexLetterInvalid);
            }
        }

        try {
            String newHost = value.substring(0, end);
            newHost = isSpecialScheme(url.getProtocol()) ? parseHost(newHost) : parseOpaqueHost(newHost);
            return removeRedundantPort(getUrlWithNewHostAndPort(url, newHost, port));
        }
        catch (final MalformedURLException e) {
            return url;
        }
    }

    /**
     * Returns the URL with the user name changed like the {@code username} setter of the URL Standard does it.
     * The user name is percent-encoded; URLs without a host and file URLs have no user name.
     *
     * @param url the URL
     * @param username the new user name; an empty string removes it
     * @return the new URL or the given URL if this can't have a user name
     * @see <a href="https://url.spec.whatwg.org/#dom-url-username">URL Standard - username setter</a>
     */
    public static URL getUrlWithNewUserNameLikeSetter(final URL url, final String username) {
        final String password = url.getUserInfo() == null ? "" : StringUtils.substringAfter(url.getUserInfo(), ":");
        return getUrlWithNewUserInfo(url, percentEncode(username, USERINFO_ENCODE_SET), password);
    }

    /**
     * Returns the URL with the password changed like the {@code password} setter of the URL Standard does it.
     * The password is percent-encoded; URLs without a host and file URLs have no password.
     *
     * @param url the URL
     * @param password the new password; an empty string removes it
     * @return the new URL or the given URL if this can't have a password
     * @see <a href="https://url.spec.whatwg.org/#dom-url-password">URL Standard - password setter</a>
     */
    public static URL getUrlWithNewUserPasswordLikeSetter(final URL url, final String password) {
        final String username = url.getUserInfo() == null ? "" : StringUtils.substringBefore(url.getUserInfo(), ":");
        return getUrlWithNewUserInfo(url, username, percentEncode(password, USERINFO_ENCODE_SET));
    }

    /**
     * Returns the URL with the given (already encoded) user name and password.
     *
     * @param url the URL
     * @param username the user name or an empty string
     * @param password the password or an empty string
     * @return the new URL or the given URL if this can't have a user name and password
     */
    private static URL getUrlWithNewUserInfo(final URL url, final String username, final String password) {
        if (StringUtils.isEmptyOrNull(url.getHost()) || FILE.equals(url.getProtocol())) {
            return url;
        }

        final String userInfo = password.isEmpty() ? username : username + ":" + password;
        try {
            return createNewUrl(url.getProtocol(), userInfo.isEmpty() ? null : userInfo,
                    url.getHost(), url.getPort(), url.getPath(), url.getRef(), url.getQuery());
        }
        catch (final MalformedURLException e) {
            return url;
        }
    }

    /**
     * Returns the URL with the path changed like the {@code pathname} setter of the URL Standard does it.
     * The path is percent-encoded (including '?' and '#') and the dot segments are resolved; the path of URLs
     * like {@code mailto:abc} is not changed.
     *
     * @param url the URL
     * @param pathname the new path
     * @return the new URL or the given URL if the path can't be changed
     * @see <a href="https://url.spec.whatwg.org/#dom-url-pathname">URL Standard - pathname setter</a>
     */
    public static URL getUrlWithNewPathLikeSetter(final URL url, final String pathname) {
        final boolean isSpecial = isSpecialScheme(url.getProtocol());
        if (!isSpecial && StringUtils.isEmptyOrNull(url.getHost()) && !url.getPath().startsWith("/")) {
            return url;
        }

        try {
            return getUrlWithNewPath(url, parsePath(pathname, isSpecial));
        }
        catch (final MalformedURLException e) {
            return url;
        }
    }

    /**
     * Creates a URL from the given absolute URL string like the URL parser of the URL Standard.
     * For the special schemes the result is normalized:
     * <ul>
     * <li>The scheme and the host are lower case, the host is converted to ASCII, and IPv4 addresses have
     * four parts.</li>
     * <li>User name, password, path, query, and fragment are percent-encoded.</li>
     * <li>The default port and an empty user info are removed.</li>
     * <li>The dot segments of the path are resolved.</li>
     * </ul>
     *
     * @param url the absolute URL string
     * @return the URL
     * @throws MalformedURLException if this is not a valid absolute URL
     * @see <a href="https://url.spec.whatwg.org/#concept-basic-url-parser">URL Standard - basic URL parser</a>
     */
    public static URL parseAbsoluteUrl(final String url) throws MalformedURLException {
        return parseAbsoluteUrl(url, UTF_8);
    }

    /**
     * Creates a URL from the given absolute URL string like the URL parser of the URL Standard.
     *
     * @param url the absolute URL string
     * @param queryCharset the charset used to percent-encode the query (for urls from a document
     *        this is the encoding of the document)
     * @return the URL
     * @throws MalformedURLException if this is not a valid absolute URL
     * @see #parseAbsoluteUrl(String)
     */
    public static URL parseAbsoluteUrl(final String url, final Charset queryCharset) throws MalformedURLException {
        String spec = removeIgnoredCharacters(url);
        final String givenScheme = getScheme(spec);
        if (givenScheme == null) {
            throw new MalformedURLException("no scheme: " + url);
        }
        if (!isSpecialScheme(givenScheme)) {
            return toUrlUnsafe(spec);
        }

        final String scheme = givenScheme.toLowerCase(Locale.ROOT);
        spec = backslashesToSlashes(spec).substring(scheme.length() + 1);

        String fragment = "";
        int pos = spec.indexOf('#');
        if (pos > -1) {
            fragment = "#" + encodeHash(spec.substring(pos + 1));
            spec = spec.substring(0, pos);
        }
        String query = "";
        pos = spec.indexOf('?');
        if (pos > -1) {
            query = "?" + percentEncode(spec.substring(pos + 1), QUERY_ENCODE_SET, queryCharset);
            spec = spec.substring(0, pos);
        }

        String authority = "";
        if (!FILE.equals(scheme)) {
            int start = 0;
            while (start < spec.length() && spec.charAt(start) == '/') {
                start++;
            }
            final int end = indexOfSlash(spec, start);
            authority = parseAuthority(scheme, spec.substring(start, end));
            spec = spec.substring(end);
        }
        else if (spec.startsWith("//")) {
            final int end = indexOfSlash(spec, 2);
            if (end > 2) {
                authority = parseHost(spec.substring(2, end));
            }
            spec = spec.substring(end);
        }

        return toUrlUnsafe(scheme + "://" + authority + parsePath(spec, true) + query + fragment);
    }

    /**
     * Creates a URL from the given URL string and the base URL like the URL parser of the URL Standard.
     *
     * @param url the absolute or relative URL string
     * @param baseUrl the absolute URL string used to resolve a relative URL
     * @return the URL
     * @throws MalformedURLException if the URL or the base URL is not valid
     * @see #parseAbsoluteUrl(String)
     */
    public static URL parseUrl(final String url, final String baseUrl) throws MalformedURLException {
        final URL base = parseAbsoluteUrl(baseUrl);
        final String spec = removeIgnoredCharacters(url);
        if (spec.isEmpty() && base.getPath().startsWith("/")) {
            return getUrlWithoutRef(base);
        }

        final String scheme = getScheme(spec);
        if (scheme != null) {
            // 'http:abc' is relative if the base url has the same scheme
            if (!isSpecialScheme(scheme) || !scheme.equalsIgnoreCase(base.getProtocol())
                    || spec.startsWith("/", scheme.length() + 1) || spec.startsWith("\\", scheme.length() + 1)) {
                return parseAbsoluteUrl(spec);
            }
            return parseUrl(spec.substring(scheme.length() + 1), baseUrl);
        }

        // base urls like 'mailto:abc' support only fragments
        if (StringUtils.isEmptyOrNull(base.getHost()) && !base.getPath().startsWith("/") && !spec.startsWith("#")) {
            throw new MalformedURLException("Can't resolve '" + url + "' with the base url '" + baseUrl + "'");
        }
        return parseAbsoluteUrl(resolveUrl(serialize(base), spec));
    }

    /**
     * Returns the index of the next slash or the length of the string if there is none.
     *
     * @param value the string to search
     * @param start the index to start from
     * @return the index
     */
    private static int indexOfSlash(final String value, final int start) {
        final int pos = value.indexOf('/', start);
        return pos == -1 ? value.length() : pos;
    }

    /**
     * Parses and normalizes the user info, the host, and the port.
     *
     * @param scheme the special scheme (lower case)
     * @param authority the part between the slashes
     * @return the normalized authority
     * @throws MalformedURLException if the host or the port is not valid
     */
    private static String parseAuthority(final String scheme, final String authority) throws MalformedURLException {
        final StringBuilder result = new StringBuilder();

        final int atPos = authority.lastIndexOf('@');
        if (atPos > -1) {
            final String userInfo = authority.substring(0, atPos);
            final int colonPos = userInfo.indexOf(':');
            final String username = colonPos == -1 ? userInfo : userInfo.substring(0, colonPos);
            final String password = colonPos == -1 ? "" : userInfo.substring(colonPos + 1);
            result.append(percentEncode(username, USERINFO_ENCODE_SET));
            if (!password.isEmpty()) {
                result.append(':').append(percentEncode(password, USERINFO_ENCODE_SET));
            }
            if (!result.isEmpty()) {
                result.append('@');
            }
        }

        String host = authority.substring(atPos + 1);
        String port = "";
        final int portPos = host.lastIndexOf(':');
        if (portPos > host.lastIndexOf(']')) {
            port = host.substring(portPos + 1);
            host = host.substring(0, portPos);
        }

        result.append(parseHost(host));
        if (!port.isEmpty()) {
            final int portNumber = parsePort(port, -1, false);
            if (portNumber == -1 || !port.chars().allMatch(c -> c >= '0' && c <= '9')) {
                throw new MalformedURLException("Invalid port: " + port);
            }
            if (portNumber != getDefaultPort(scheme)) {
                result.append(':').append(portNumber);
            }
        }
        return result.toString();
    }

    /**
     * Returns the default port of a special scheme or -1 if there is none.
     *
     * @param scheme the scheme (lower case)
     * @return the default port
     */
    private static int getDefaultPort(final String scheme) {
        return switch (scheme) {
            case "http", "ws" -> 80;
            case HTTPS, "wss" -> 443;
            case "ftp" -> 21;
            default -> -1;
        };
    }

    /**
     * Parses the path; the result is percent-encoded and has no dot segments.
     *
     * @param value the path
     * @param isSpecial if {@code true} backslashes are handled like slashes and the path is never empty
     * @return the path; starts with a slash if not empty
     * @see <a href="https://url.spec.whatwg.org/#path-state">URL Standard - path state</a>
     */
    private static String parsePath(final String value, final boolean isSpecial) {
        String path = percentEncode(removeTabAndNewline(value), PATH_ENCODE_SET);
        if (isSpecial) {
            path = path.replace('\\', '/');
        }
        if (path.isEmpty()) {
            return isSpecial ? "/" : "";
        }

        final String[] segments = (path.charAt(0) == '/' ? path.substring(1) : path).split("/", -1);
        final List<String> result = new ArrayList<>(segments.length);
        for (int i = 0; i < segments.length; i++) {
            // the dots may be percent-encoded
            final String dots = segments[i].length() > 6 ? "" : segments[i].replace("%2e", ".").replace("%2E", ".");
            final boolean isParent = "..".equals(dots);
            if (isParent && !result.isEmpty()) {
                result.remove(result.size() - 1);
            }
            if (!isParent && !".".equals(dots)) {
                result.add(segments[i]);
            }
            else if (i == segments.length - 1) {
                result.add("");
            }
        }
        return "/" + String.join("/", result);
    }

    /**
     * Returns the number from the leading digits.
     *
     * @param value the value
     * @param defaultValue the result if there is no valid number
     * @param hexLetterInvalid if {@code true} the letters 'a' to 'f' are not allowed after the digits
     * @return the number
     */
    private static int parsePort(final String value, final int defaultValue, final boolean hexLetterInvalid) {
        int port = 0;
        int i = 0;
        while (i < value.length() && value.charAt(i) >= '0' && value.charAt(i) <= '9') {
            port = port * 10 + value.charAt(i) - '0';
            if (port > 65_535) {
                return defaultValue;
            }
            i++;
        }
        if (i == 0 || hexLetterInvalid && i < value.length() && "abcdefABCDEF".indexOf(value.charAt(i)) > -1) {
            return defaultValue;
        }
        return port;
    }

    /**
     * Parses the host of a special URL. The result is lower case and ASCII only; numbers are converted into
     * an IPv4 address (e.g. 17 to 0.0.0.17).
     *
     * @param value the host
     * @return the normalized host
     * @throws MalformedURLException if this is not a valid host
     * @see <a href="https://url.spec.whatwg.org/#host-parsing">URL Standard - host parsing</a>
     */
    private static String parseHost(final String value) throws MalformedURLException {
        if (value.startsWith("[")) {
            // IPv6; the address itself is validated by java.net.URL
            if (!value.endsWith("]")) {
                throw new MalformedURLException("Invalid host: " + value);
            }
            return value.toLowerCase(Locale.ROOT);
        }

        // decode() replaces '+' by a space
        String host = value.indexOf('%') == -1 ? value : decode(value.replace("+", "%2B"));
        if (!host.chars().allMatch(c -> c < 0x80)) {
            try {
                host = IDN.toASCII(host, IDN.ALLOW_UNASSIGNED);
            }
            catch (final IllegalArgumentException e) {
                throw new MalformedURLException("Invalid host: " + value);
            }
        }
        if (host.isEmpty()
                || !host.chars().allMatch(c -> c >= ' ' && c != 0x7F && FORBIDDEN_HOST_CHARS.indexOf(c) == -1)) {
            throw new MalformedURLException("Invalid host: " + value);
        }
        return parseIPv4(host.toLowerCase(Locale.ROOT));
    }

    /**
     * Parses the host of a URL that is not special; the case is not changed.
     *
     * @param value the host
     * @return the percent-encoded host
     * @throws MalformedURLException if the host contains a forbidden char
     * @see <a href="https://url.spec.whatwg.org/#concept-opaque-host-parser">URL Standard - opaque-host parser</a>
     */
    private static String parseOpaqueHost(final String value) throws MalformedURLException {
        if (!value.startsWith("[") && !value.chars().allMatch(c -> c == '%' || FORBIDDEN_HOST_CHARS.indexOf(c) == -1)) {
            throw new MalformedURLException("Invalid host: " + value);
        }
        return percentEncode(value, "");
    }

    /**
     * Converts the host into an IPv4 address with four decimal parts if the last part is a number.
     *
     * @param host the host (lower case)
     * @return the address or the unchanged host if the last part is not a number
     * @throws MalformedURLException if the last part is a number but this is not a valid address
     * @see <a href="https://url.spec.whatwg.org/#concept-ipv4-parser">URL Standard - IPv4 parser</a>
     */
    private static String parseIPv4(final String host) throws MalformedURLException {
        String[] parts = host.split("\\.", -1);
        if (parts.length > 1 && parts[parts.length - 1].isEmpty()) {
            parts = Arrays.copyOf(parts, parts.length - 1);
        }

        if (!parts[parts.length - 1].matches("[0-9]+|0x[0-9a-f]*")) {
            return host;
        }
        if (parts.length > 4) {
            throw new MalformedURLException("Invalid IPv4 address: " + host);
        }

        long ip = 0;
        for (int i = 0; i < parts.length; i++) {
            final long number = parseIPv4Number(parts[i]);
            // the last part fills all remaining bytes
            final long limit = i == parts.length - 1 ? 1L << 8 * (5 - parts.length) : 256;
            if (number < 0 || number >= limit) {
                throw new MalformedURLException("Invalid IPv4 address: " + host);
            }
            ip = ip * limit + number;
        }
        return (ip >> 24) + "." + (ip >> 16 & 0xFF) + "." + (ip >> 8 & 0xFF) + "." + (ip & 0xFF);
    }

    /**
     * Parses a decimal, octal (leading 0), or hexadecimal (leading 0x) number.
     *
     * @param value the string to parse (lower case)
     * @return the number or -1 if this is not a valid number or too large for an address
     */
    private static long parseIPv4Number(final String value) {
        if (value.isEmpty()) {
            return -1;
        }

        String digits = value;
        int radix = 10;
        if (value.startsWith("0x")) {
            digits = value.substring(2);
            radix = 16;
        }
        else if (value.length() > 1 && value.charAt(0) == '0') {
            digits = value.substring(1);
            radix = 8;
        }

        long result = 0;
        for (int i = 0; i < digits.length(); i++) {
            final int digit = Character.digit(digits.charAt(i), radix);
            if (digit == -1) {
                return -1;
            }
            result = result * radix + digit;
            if (result > 0xFFFF_FFFFL) {
                return -1;
            }
        }
        return result;
    }

    private static String removeTabAndNewline(final String value) {
        return value.replace("\t", "").replace("\n", "").replace("\r", "");
    }

    /**
     * Serializes the URL like the URL Standard does it; different from {@link URL#toExternalForm()}
     * a file URL without host has an empty host ('file:///C:/a' and not 'file:/C:/a').
     *
     * @param url the URL
     * @return the serialized URL
     * @see <a href="https://url.spec.whatwg.org/#concept-url-serializer">URL Standard - URL serializer</a>
     */
    public static String serialize(final URL url) {
        final String externalForm = url.toExternalForm();
        if (FILE.equals(url.getProtocol()) && !externalForm.startsWith("file://")) {
            return "file://" + externalForm.substring("file:".length());
        }
        return externalForm;
    }

    /**
     * Returns the file URL without the host if the host is 'localhost' (like the URL Standard parses
     * file URLs); other URLs are returned unchanged.
     *
     * @param url the URL
     * @return the URL without the host 'localhost'
     */
    public static URL removeLocalhostFromFileUrl(final URL url) {
        if (!FILE.equals(url.getProtocol()) || !"localhost".equalsIgnoreCase(url.getHost())) {
            return url;
        }
        try {
            return createNewUrl(FILE, "", url.getPath(), url.getRef(), url.getQuery());
        }
        catch (final MalformedURLException e) {
            return url;
        }
    }

    /**
     * Creates and returns a new URL identical to the specified URL, except using the specified host.
     * @param u the URL on which to base the returned URL
     * @param newHost the new host to use in the returned URL
     * @return a new URL identical to the specified URL, except using the specified host
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewHost(final URL u, final String newHost)
        throws MalformedURLException {
        return createNewUrl(u.getProtocol(), u.getUserInfo(), newHost,
                            u.getPort(), u.getPath(), u.getRef(), u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL, except using the specified host.
     * @param u the URL on which to base the returned URL
     * @param newHost the new host to use in the returned URL
     * @param newPort the new port to use in the returned URL
     * @return a new URL identical to the specified URL, except using the specified host
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewHostAndPort(final URL u, final String newHost, final int newPort)
        throws MalformedURLException {
        return createNewUrl(u.getProtocol(), u.getUserInfo(), newHost, newPort, u.getPath(), u.getRef(), u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL, except using the specified port.
     * @param u the URL on which to base the returned URL
     * @param newPort the new port to use in the returned URL or -1 to remove it
     * @return a new URL identical to the specified URL, except using the specified port
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewPort(final URL u, final int newPort) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), u.getUserInfo(), u.getHost(),
                            newPort, u.getPath(), u.getRef(), u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL, except using the specified path.
     * @param u the URL on which to base the returned URL
     * @param newPath the new path to use in the returned URL
     * @return a new URL identical to the specified URL, except using the specified path
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewPath(final URL u, final String newPath) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), u.getAuthority(), newPath, u.getRef(), u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL, except using the specified reference.
     * @param u the URL on which to base the returned URL
     * @param newRef the new reference to use in the returned URL or null to remove it
     * @return a new URL identical to the specified URL, except using the specified reference
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewRef(final URL u, final String newRef) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), u.getAuthority(), u.getPath(), newRef, u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL, except using the specified query string.
     * @param u the URL on which to base the returned URL
     * @param newQuery the new query string to use in the returned URL
     * @return a new URL identical to the specified URL, except using the specified query string
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewQuery(final URL u, final String newQuery) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), u.getAuthority(), u.getPath(), u.getRef(), newQuery);
    }

    /**
     * Creates and returns a new URL identical to the specified URL, ignoring path, ref, query
     * and user info.
     * @param u the URL on which to base the returned URL
     * @return a new URL identical to the specified URL, ignoring path, ref, query and user info
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithProtocolAndAuthority(final URL u) throws MalformedURLException {
        return createNewUrl(u.getProtocol(), getAuthorityWithoutUserInfo(u), null, null, null);
    }

    /**
     * Returns the authority of the given URL without the user info; an origin never
     * contains the credentials.
     * @param u the URL
     * @return the authority without the user info
     */
    private static String getAuthorityWithoutUserInfo(final URL u) {
        final String authority = u.getAuthority();
        if (authority == null) {
            return null;
        }
        final int atPos = authority.lastIndexOf('@');
        if (atPos == -1) {
            return authority;
        }
        return authority.substring(atPos + 1);
    }

    /**
     * Creates and returns a new URL identical to the specified URL but with a changed user name.
     * @param u the URL on which to base the returned URL
     * @param newUserName the new user name or null to remove it
     * @return a new URL identical to the specified URL; only user name updated
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewUserName(final URL u, final String newUserName) throws MalformedURLException {
        String newUserInfo = newUserName == null ? "" : newUserName;
        final String userInfo = u.getUserInfo();
        if (StringUtils.isNotBlank(userInfo)) {
            final int colonIdx = userInfo.indexOf(':');
            if (colonIdx > -1) {
                newUserInfo = newUserInfo + userInfo.substring(colonIdx);
            }
        }
        return createNewUrl(u.getProtocol(), newUserInfo.isEmpty() ? null : newUserInfo,
                u.getHost(), u.getPort(), u.getPath(), u.getRef(), u.getQuery());
    }

    /**
     * Creates and returns a new URL identical to the specified URL but with a changed user password.
     * @param u the URL on which to base the returned URL
     * @param newUserPassword the new user password or null to remove it
     * @return a new URL identical to the specified URL; only user name updated
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    public static URL getUrlWithNewUserPassword(final URL u, final String newUserPassword)
            throws MalformedURLException {
        final StringBuilder newUserInfo = new StringBuilder();

        final String userInfo = u.getUserInfo();
        if (StringUtils.isNotBlank(userInfo)) {
            final int colonIdx = userInfo.indexOf(':');
            if (colonIdx > -1) {
                newUserInfo.append(userInfo, 0, colonIdx);
            }
            else {
                newUserInfo.append(userInfo);
            }
        }

        if (newUserPassword != null) {
            newUserInfo.append(':').append(newUserPassword);
        }

        return createNewUrl(u.getProtocol(), newUserInfo.isEmpty() ? null : newUserInfo.toString(),
                u.getHost(), u.getPort(), u.getPath(), u.getRef(), u.getQuery());
    }

    /**
     * Creates a new URL based on the specified fragments.
     * @param protocol the protocol to use (may not be {@code null})
     * @param userInfo the user info to use (may be {@code null})
     * @param host the host to use (may not be {@code null})
     * @param port the port to use (may be <code>-1</code> if no port is specified)
     * @param path the path to use (may be {@code null} and may omit the initial <code>'/'</code>)
     * @param ref the reference to use (may be {@code null} and must not include the <code>'#'</code>)
     * @param query the query to use (may be {@code null} and must not include the <code>'?'</code>)
     * @return a new URL based on the specified fragments
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    private static URL createNewUrl(final String protocol, final String userInfo, final String host, final int port,
            final String path, final String ref, final String query) throws MalformedURLException {
        final StringBuilder s = new StringBuilder();
        s.append(protocol).append("://");
        if (userInfo != null) {
            s.append(userInfo).append('@');
        }
        s.append(host);
        if (port != -1) {
            s.append(':').append(port);
        }
        if (path != null && !path.isEmpty()) {
            if ('/' != path.charAt(0)) {
                s.append('/');
            }
            s.append(path);
        }
        if (query != null) {
            s.append('?').append(query);
        }
        if (ref != null) {
            if (ref.isEmpty() || ref.charAt(0) != '#') {
                s.append('#');
            }
            s.append(ref);
        }

        return toUrlUnsafe(s.toString());
    }

    /**
     * Creates a new URL based on the specified fragments.
     * @param protocol the protocol to use (may not be {@code null})
     * @param authority the authority to use (may not be {@code null})
     * @param path the path to use (may be {@code null} and may omit the initial <code>'/'</code>)
     * @param ref the reference to use (may be {@code null} and must not include the <code>'#'</code>)
     * @param query the query to use (may be {@code null} and must not include the <code>'?'</code>)
     * @return a new URL based on the specified fragments
     * @throws MalformedURLException if there is a problem creating the new URL
     */
    private static URL createNewUrl(final String protocol, final String authority,
            final String path, final String ref, final String query) throws MalformedURLException {

        // pre-compute length of StringBuilder
        int len = protocol.length() + 1;
        if (authority != null && !authority.isEmpty()) {
            len += 2 + authority.length();
        }
        if (path != null) {
            len += path.length();
        }
        if (query != null) {
            len += 1 + query.length();
        }
        if (ref != null) {
            len += 1 + ref.length();
        }

        final StringBuilder s = new StringBuilder(len);
        s.append(protocol).append(':');
        if (authority != null && !authority.isEmpty()) {
            s.append("//").append(authority);
        }
        if (path != null) {
            s.append(path);
        }
        if (query != null) {
            s.append('?').append(query);
        }
        if (ref != null) {
            if (ref.isEmpty() || ref.charAt(0) != '#') {
                s.append('#');
            }
            s.append(ref);
        }

        return toUrlSafe(s.toString());
    }

    /**
     * Resolves a given relative URL against a base URL. See
     * <a href="http://www.faqs.org/rfcs/rfc1808.html">RFC1808</a>
     * Section 4 for more details.
     *
     * @param baseUrl     The base URL in which to resolve the specification.
     * @param relativeUrl The relative URL to resolve against the base URL.
     * @return the resolved specification.
     */
    public static String resolveUrl(final String baseUrl, final String relativeUrl) {
        if (baseUrl == null) {
            throw new IllegalArgumentException("Base URL must not be null");
        }
        if (relativeUrl == null) {
            throw new IllegalArgumentException("Relative URL must not be null");
        }
        final Url base = parseUrl(baseUrl);

        String relative = relativeUrl;
        if (relative.indexOf('\\') >= 0) {
            relative = removeIgnoredCharacters(relative);
            String scheme = getScheme(relative);
            if (scheme == null) {
                scheme = base.scheme_;
            }
            if (scheme != null && isSpecialScheme(scheme)) {
                relative = backslashesToSlashes(relative);
            }
        }

        final Url url = resolveUrl(base, relative);
        return url.toString();
    }

    /**
     * Returns the scheme of the given url string (the part before the first colon if this is
     * a valid scheme and there is no '/', backslash, '?' or '#' before the colon).
     *
     * @param spec the url string
     * @return the scheme or {@code null}
     */
    private static String getScheme(final String spec) {
        for (int i = 0; i < spec.length(); i++) {
            final char c = spec.charAt(i);
            if (c == ':') {
                if (i == 0) {
                    return null;
                }
                final String scheme = spec.substring(0, i);
                return isValidScheme(scheme) ? scheme : null;
            }
            if (c == '/' || c == '\\' || c == '?' || c == '#') {
                return null;
            }
        }
        return null;
    }

    /**
     * For urls with a special scheme (http, https, ws, wss, ftp, file) the URL Standard treats
     * a backslash like a slash in the scheme relative part, the authority and the path
     * (e.g. 'http:&#92;&#92;host&#92;path' is 'http://host/path'); the query and the fragment are not changed.
     *
     * @param spec the url string
     * @return the url string with the backslashes before the query/fragment replaced by slashes
     * @see <a href="https://url.spec.whatwg.org/#concept-basic-url-parser">URL Standard - basic URL parser</a>
     */
    private static String backslashesToSlashes(final String spec) {
        int end = spec.length();
        final int queryIndex = spec.indexOf('?');
        if (queryIndex >= 0) {
            end = queryIndex;
        }
        final int fragmentIndex = spec.indexOf('#');
        if (fragmentIndex >= 0 && fragmentIndex < end) {
            end = fragmentIndex;
        }

        final int backslashIndex = spec.indexOf('\\');
        if (backslashIndex < 0 || backslashIndex >= end) {
            return spec;
        }

        final char[] chars = spec.toCharArray();
        for (int i = backslashIndex; i < end; i++) {
            if (chars[i] == '\\') {
                chars[i] = '/';
            }
        }
        return new String(chars);
    }

    /**
     * Resolves a given relative URL against a base URL. See
     * <a href="http://www.faqs.org/rfcs/rfc1808.html">RFC1808</a>
     * Section 4 for more details.
     *
     * @param baseUrl     The base URL in which to resolve the specification.
     * @param relativeUrl The relative URL to resolve against the base URL.
     * @return the resolved specification.
     */
    public static String resolveUrl(final URL baseUrl, final String relativeUrl) {
        if (baseUrl == null) {
            throw new IllegalArgumentException("Base URL must not be null");
        }
        return resolveUrl(baseUrl.toExternalForm(), relativeUrl);
    }

    /**
     * Removes the characters the URL parser ignores
     * (see https://url.spec.whatwg.org/#concept-basic-url-parser).
     * <ul>
     *   <li>If input contains any leading or trailing C0 control or space, validation error.
     *     Remove any leading and trailing C0 control or space from input.</li>
     *   <li>If input contains any ASCII tab or newline, validation error.
     *     Remove all ASCII tab or newline from input.</li>
     * </ul>
     *
     * @param input the URL string
     * @return the cleaned URL string; the input itself if there is nothing to remove
     */
    private static String removeIgnoredCharacters(final String input) {
        final int length = input.length();
        StringBuilder sb = null;
        boolean before = true;
        int trailing = 0;

        for (int i = 0; i < length; i++) {
            final char c = input.charAt(i);
            boolean remove = false;

            if (c == '\t' || c == '\r' || c == '\n') {
                remove = true;
            }
            else if ('\u0000' <= c && c <= '\u0020') {
                if (before) {
                    remove = true;
                }
                else {
                    trailing++;
                }
            }
            else {
                before = false;
                trailing = 0;
            }

            if (remove) {
                if (sb == null) {
                    sb = new StringBuilder(input.substring(0, i));
                }
            }
            else if (sb != null) {
                sb.append(c);
            }
        }

        if (sb == null) {
            return trailing > 0 ? input.substring(0, length - trailing) : input;
        }
        return trailing > 0 ? sb.substring(0, sb.length() - trailing) : sb.toString();
    }

    /**
     * Parses a given specification using the algorithm depicted in
     * <a href="http://www.faqs.org/rfcs/rfc1808.html">RFC1808</a>.
     * <p>
     * Section 2.4: Parsing a URL
     * </p>
     * <p>
     *   An accepted method for parsing URLs is useful to clarify the
     *   generic-RL syntax of Section 2.2 and to describe the algorithm for
     *   resolving relative URLs presented in Section 4. This section
     *   describes the parsing rules for breaking down a URL (relative or
     *   absolute) into the component parts described in Section 2.1.  The
     *   rules assume that the URL has already been separated from any
     *   surrounding text and copied to a "parse string". The rules are
     *   listed in the order in which they would be applied by the parser.
     * </p>
     * @param input The specification to parse.
     * @return the parsed specification.
     */
    private static Url parseUrl(final String input) {
        final String spec = removeIgnoredCharacters(input);
        final Url url = new Url();
        int startIndex = 0;
        int endIndex = spec.length();

        // Section 2.4.1: Parsing the Fragment Identifier
        //
        //   If the parse string contains a crosshatch "#" character, then the
        //   substring after the first (left-most) crosshatch "#" and up to the
        //   end of the parse string is the <fragment> identifier. If the
        //   crosshatch is the last character, or no crosshatch is present, then
        //   the fragment identifier is empty. The matched substring, including
        //   the crosshatch character, is removed from the parse string before
        //   continuing.
        //
        //   Note that the fragment identifier is not considered part of the URL.
        //   However, since it is often attached to the URL, parsers must be able
        //   to recognize and set aside fragment identifiers as part of the
        //   process.
        final int crosshatchIndex = StringUtils.indexOf(spec, '#', startIndex, endIndex);

        if (crosshatchIndex >= 0) {
            url.fragment_ = spec.substring(crosshatchIndex + 1, endIndex);
            endIndex = crosshatchIndex;
        }
        // Section 2.4.2: Parsing the Scheme
        //
        //   If the parse string contains a colon ":" after the first character
        //   and before any characters not allowed as part of a scheme name (i.e.,
        //   any not an alphanumeric, plus "+", period ".", or hyphen "-"), the
        //   <scheme> of the URL is the substring of characters up to but not
        //   including the first colon. These characters and the colon are then
        //   removed from the parse string before continuing.
        final int colonIndex = StringUtils.indexOf(spec, ':', startIndex, endIndex);

        if (colonIndex > 0) {
            final String scheme = spec.substring(startIndex, colonIndex);
            if (isValidScheme(scheme)) {
                url.scheme_ = scheme;
                startIndex = colonIndex + 1;
            }
        }
        // Section 2.4.3: Parsing the Network Location/Login
        //
        //   If the parse string begins with a double-slash "//", then the
        //   substring of characters after the double-slash and up to, but not
        //   including, the next slash "/" character is the network location/login
        //   (<net_loc>) of the URL. If no trailing slash "/" is present, the
        //   entire remaining parse string is assigned to <net_loc>. The double-
        //   slash and <net_loc> are removed from the parse string before
        //   continuing.
        //
        // Note: We also accept a question mark "?" or a semicolon ";" character as
        //       delimiters for the network location/login (<net_loc>) of the URL.
        final int locationStartIndex;
        int locationEndIndex;

        if (spec.startsWith("//", startIndex)) {
            locationStartIndex = startIndex + 2;
            locationEndIndex = StringUtils.indexOf(spec, '/', locationStartIndex, endIndex);
            if (locationEndIndex >= 0) {
                startIndex = locationEndIndex;
            }
        }
        else {
            locationStartIndex = -1;
            locationEndIndex = -1;
        }
        // Section 2.4.4: Parsing the Query Information
        //
        //   If the parse string contains a question mark "?" character, then the
        //   substring after the first (left-most) question mark "?" and up to the
        //   end of the parse string is the <query> information. If the question
        //   mark is the last character, or no question mark is present, then the
        //   query information is empty. The matched substring, including the
        //   question mark character, is removed from the parse string before
        //   continuing.
        final int questionMarkIndex = StringUtils.indexOf(spec, '?', startIndex, endIndex);

        if (questionMarkIndex >= 0) {
            if ((locationStartIndex >= 0) && (locationEndIndex < 0)) {
                // The substring of characters after the double-slash and up to, but not
                // including, the question mark "?" character is the network location/login
                // (<net_loc>) of the URL.
                locationEndIndex = questionMarkIndex;
                startIndex = questionMarkIndex;
            }
            url.query_ = spec.substring(questionMarkIndex + 1, endIndex);
            endIndex = questionMarkIndex;
        }
        // Section 2.4.5: Parsing the Parameters
        //
        //   If the parse string contains a semicolon ";" character, then the
        //   substring after the first (left-most) semicolon ";" and up to the end
        //   of the parse string is the parameters (<params>). If the semicolon
        //   is the last character, or no semicolon is present, then <params> is
        //   empty. The matched substring, including the semicolon character, is
        //   removed from the parse string before continuing.
        final int semicolonIndex = StringUtils.indexOf(spec, ';', startIndex, endIndex);

        if (semicolonIndex >= 0) {
            if ((locationStartIndex >= 0) && (locationEndIndex < 0)) {
                // The substring of characters after the double-slash and up to, but not
                // including, the semicolon ";" character is the network location/login
                // (<net_loc>) of the URL.
                locationEndIndex = semicolonIndex;
                startIndex = semicolonIndex;
            }
            url.parameters_ = spec.substring(semicolonIndex + 1, endIndex);
            endIndex = semicolonIndex;
        }
        // Section 2.4.6: Parsing the Path
        //
        //   After the above steps, all that is left of the parse string is the
        //   URL <path> and the slash "/" that may precede it. Even though the
        //   initial slash is not part of the URL path, the parser must remember
        //   whether or not it was present so that later processes can
        //   differentiate between relative and absolute paths. Often this is
        //   done by simply storing the preceding slash along with the path.
        if ((locationStartIndex >= 0) && (locationEndIndex < 0)) {
            // The entire remaining parse string is assigned to the network
            // location/login (<net_loc>) of the URL.
            locationEndIndex = endIndex;
        }
        else if (startIndex < endIndex) {
            url.path_ = spec.substring(startIndex, endIndex);
        }
        // Set the network location/login (<net_loc>) of the URL.
        if ((locationStartIndex >= 0) && (locationEndIndex >= 0)) {
            url.location_ = spec.substring(locationStartIndex, locationEndIndex);
        }
        return url;
    }

    /**
     * Returns true if specified string is a valid scheme name.
     * <p>
     * https://tools.ietf.org/html/rfc1738
     * </p>
     * <p>
     * Scheme names consist of a sequence of characters. The lower case
     * letters "a"--"z", digits, and the characters plus ("+"), period
     * ("."), and hyphen ("-") are allowed. For resiliency, programs
     * interpreting URLs should treat upper case letters as equivalent to
     * lower case in scheme names (e.g., allow "HTTP" as well as "http").
     * </p>
     *
     * @param scheme the scheme string to check
     * @return true if valid
     */
    public static boolean isValidScheme(final String scheme) {
        final int length = scheme.length();
        if (length < 1) {
            return false;
        }

        char c = scheme.charAt(0);
        boolean isValid = ('a' <= c && c <= 'z') || ('A' <= c && c <= 'Z');
        if (!isValid) {
            return false;
        }

        for (int i = 1; i < length; i++) {
            c = scheme.charAt(i);
            isValid =
                    ('a' <= c && c <= 'z') || ('A' <= c && c <= 'Z')
                    || ('0' <= c && c <= '9')
                    || c == '+'
                    || c == '.'
                    || c == '-';
            if (!isValid) {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns true if specified string is a special scheme.
     * see <a href='https://url.spec.whatwg.org/#special-scheme'>
     * https://url.spec.whatwg.org/#special-scheme</a>
     *
     * @param scheme the scheme string to check
     * @return true if special
     */
    public static boolean isSpecialScheme(final String scheme) {
        final int length = scheme.length();
        if (length < 2 || length > 5) {
            return false;
        }

        final String schemeLC = scheme.toLowerCase(Locale.ROOT);
        return "ftp".equals(schemeLC)
                || FILE.equals(schemeLC)
                || "http".equals(schemeLC)
                || HTTPS.equals(schemeLC)
                || "ws".equals(schemeLC)
                || "wss".equals(schemeLC);
    }

    /**
     * Resolves a given relative URL against a base URL using the algorithm
     * depicted in <a href="http://www.faqs.org/rfcs/rfc1808.html">RFC1808</a>.
     * <p>
     * Section 4: Resolving Relative URLs
     * </p>
     * <p>
     *   This section describes an example algorithm for resolving URLs within
     *   a context in which the URLs may be relative, such that the result is
     *   always a URL in absolute form. Although this algorithm cannot
     *   guarantee that the resulting URL will equal that intended by the
     *   original author, it does guarantee that any valid URL (relative or
     *   absolute) can be consistently transformed to an absolute form given a
     *   valid base URL.
     * </p>
     *
     * @param baseUrl     The base URL in which to resolve the specification.
     * @param relativeUrl The relative URL to resolve against the base URL.
     * @return the resolved specification.
     */
    private static Url resolveUrl(final Url baseUrl, final String relativeUrl) {
        final Url url = parseUrl(relativeUrl);

        // Step 1: The base URL is established according to the rules of
        //         Section 3.  If the base URL is the empty string (unknown),
        //         the embedded URL is interpreted as an absolute URL and
        //         we are done.
        if (baseUrl == null) {
            return url;
        }

        // Step 2: Both the base and embedded URLs are parsed into their
        //         component parts as described in Section 2.4.
        //      a) If the embedded URL is entirely empty, it inherits the
        //         entire base URL (i.e., is set equal to the base URL)
        //         and we are done.
        if (relativeUrl.isEmpty()) {
            return new Url(baseUrl);
        }
        //      b) If the embedded URL starts with a scheme name, it is
        //         interpreted as an absolute URL and we are done.
        if (url.scheme_ != null) {
            return url;
        }
        //      c) Otherwise, the embedded URL inherits the scheme of
        //         the base URL.
        url.scheme_ = baseUrl.scheme_;

        // Step 3: If the embedded URL's <net_loc> is non-empty, we skip to
        //         Step 7.  Otherwise, the embedded URL inherits the <net_loc>
        //         (if any) of the base URL.
        if (url.location_ != null) {
            return url;
        }
        url.location_ = baseUrl.location_;

        // Step 4: If the embedded URL path is preceded by a slash "/", the
        //         path is not relative and we skip to Step 7.
        if (url.path_ != null && !url.path_.isEmpty() && url.path_.charAt(0) == '/') {
            url.path_ = normalizeDotSegments(url.path_);
            return url;
        }

        // Step 5: If the embedded URL path is empty (and not preceded by a
        //         slash), then the embedded URL inherits the base URL path,
        //         and
        if (url.path_ == null) {
            url.path_ = baseUrl.path_;
            //  a) if the embedded URL's <params> is non-empty, we skip to
            //     step 7; otherwise, it inherits the <params> of the base
            //     URL (if any) and
            if (url.parameters_ != null) {
                return url;
            }
            url.parameters_ = baseUrl.parameters_;
            //  b) if the embedded URL's <query> is non-empty, we skip to
            //     step 7; otherwise, it inherits the <query> of the base
            //     URL (if any) and we skip to step 7.
            if (url.query_ != null) {
                return url;
            }
            url.query_ = baseUrl.query_;
            return url;
        }

        // Step 6: The last segment of the base URL's path (anything
        //         following the rightmost slash "/", or the entire path if no
        //         slash is present) is removed and the embedded URL's path is
        //         appended in its place.  The following operations are
        //         then applied, in order, to the new path:
        final String basePath = baseUrl.path_;
        String path = "";

        if (basePath == null) {
            path = "/";
        }
        else {
            final int lastSlashIndex = basePath.lastIndexOf('/');

            if (lastSlashIndex >= 0) {
                path = basePath.substring(0, lastSlashIndex + 1);
            }
        }

        path = path.concat(url.path_);
        url.path_ = normalizeDotSegments(path);

        // Step 7: The resulting URL components, including any inherited from
        //         the base URL, are recombined to give the absolute form of
        //         the embedded URL.
        return url;
    }

    /**
     * Applies the RFC1808 Section 4, Step 6 dot-segment removal rules (a)-(d)
     * to {@code path}, followed by the browser-specific leading-"../" collapse.
     * Used both for the merged base+relative path in Step 6 itself, and for an
     * embedded URL whose own path is already absolute (Step 4) -- an absolute
     * path reference needs the same normalization a merged path gets, it just
     * isn't merged with anything first.
     *
     * @param mergedPath the path to normalize; must already be the final path to
     *     clean up (already merged with the base path, if applicable)
     * @return the normalized path
     */
    private static String normalizeDotSegments(final String mergedPath) {
        String path = mergedPath;

        // a) All occurrences of "./", where "." is a complete path
        //    segment, are removed.
        int pathSegmentIndex;
        while ((pathSegmentIndex = path.indexOf("/./")) >= 0) {
            path = path.substring(0, pathSegmentIndex + 1).concat(path.substring(pathSegmentIndex + 3));
        }
        // b) If the path ends with "." as a complete path segment,
        //    that "." is removed.
        if (path.endsWith("/.")) {
            path = path.substring(0, path.length() - 1);
        }
        // c) All occurrences of "<segment>/../", where <segment> is a
        //    complete path segment not equal to "..", are removed.
        //    Removal of these path segments is performed iteratively,
        //    removing the leftmost matching pattern on each iteration,
        //    until no matching pattern remains.
        while ((pathSegmentIndex = path.indexOf("/../")) > 0) {
            final String pathSegment = path.substring(0, pathSegmentIndex);
            final int slashIndex = pathSegment.lastIndexOf('/');

            if (slashIndex >= 0) {
                if (!"..".equals(pathSegment.substring(slashIndex))) {
                    path = path.substring(0, slashIndex + 1).concat(path.substring(pathSegmentIndex + 4));
                }
            }
            else {
                path = path.substring(pathSegmentIndex + 4);
            }
        }
        // d) If the path ends with "<segment>/..", where <segment> is a
        //    complete path segment not equal to "..", that
        //    "<segment>/.." is removed.
        if (path.endsWith("/..")) {
            final String pathSegment = path.substring(0, path.length() - 3);
            final int slashIndex = pathSegment.lastIndexOf('/');

            if (slashIndex >= 0) {
                path = path.substring(0, slashIndex + 1);
            }
        }

        return removeLeadingSlashPoints(path);
    }

    /**
     * "../" after the leading "/" should be removed as browsers do (not in RFC).
     */
    private static String removeLeadingSlashPoints(final String path) {
        int i = 1;
        while (path.startsWith("../", i)) {
            i = i + 3;
        }

        if (i > 1) {
            return "/" + path.substring(i);
        }

        return path;
    }

    /**
     * Class <code>Url</code> represents a Uniform Resource Locator.
     */
    private static class Url {

        private String scheme_;
        private String location_;
        private String path_;
        private String parameters_;
        private String query_;
        private String fragment_;

        /**
         * Creates a <code>Url</code> object.
         */
        Url() {
            super();
        }

        /**
         * Creates a <code>Url</code> object from the specified
         * <code>Url</code> object.
         *
         * @param url a <code>Url</code> object.
         */
        Url(final Url url) {
            scheme_ = url.scheme_;
            location_ = url.location_;
            path_ = url.path_;
            parameters_ = url.parameters_;
            query_ = url.query_;
            fragment_ = url.fragment_;
        }

        /**
         * Returns a string representation of the <code>Url</code> object.
         *
         * @return a string representation of the <code>Url</code> object.
         */
        @Override
        public String toString() {
            final StringBuilder sb = new StringBuilder();

            if (scheme_ != null) {
                sb.append(scheme_).append(':');
            }
            if (location_ != null) {
                sb.append("//").append(location_);
            }
            if (path_ != null) {
                sb.append(path_);
            }
            if (parameters_ != null) {
                sb.append(';').append(parameters_);
            }
            if (query_ != null) {
                sb.append('?').append(query_);
            }
            if (fragment_ != null) {
                sb.append('#').append(fragment_);
            }
            return sb.toString();
        }
    }

    static boolean isNormalUrlProtocol(final String protocol) {
        return "http".equals(protocol) || HTTPS.equals(protocol) || FILE.equals(protocol);
    }

    /**
     * More or less the same as sameFile(URL, URL) but without
     * resolving the host to an IP address for comparing.
     * Additionally we do some path normalization.
     *
     * @param u1 a URL object
     * @param u2 a URL object
     * @return true if u1 and u2 refer to the same file
     */
    public static boolean sameFile(final URL u1, final URL u2) {
        if (u1 == u2) {
            return true;
        }
        if (u1 == null || u2 == null) {
            return false;
        }

        // Compare the protocols.
        final String p1 = u1.getProtocol();
        final String p2 = u2.getProtocol();
        if (p1 == null ? p2 != null : !p1.equalsIgnoreCase(p2)) {
            return false;
        }

        // Compare the ports.
        if (getEffectivePort(u1) != getEffectivePort(u2)) {
            return false;
        }

        // Compare the hosts.
        final String h1 = u1.getHost();
        final String h2 = u2.getHost();
        if (h1 == null ? h2 != null : !h1.equalsIgnoreCase(h2)) {
            return false;
        }

        // Compare the files.
        String f1 = u1.getFile();
        if (f1.isEmpty()) {
            f1 = "/";
        }
        String f2 = u2.getFile();
        if (f2.isEmpty()) {
            f2 = "/";
        }
        if (f1.indexOf('.') > 0 || f2.indexOf('.') > 0) {
            try {
                f1 = u1.toURI().normalize().toURL().getFile();
                f2 = u2.toURI().normalize().toURL().getFile();
            }
            catch (final RuntimeException e) {
                throw e;
            }
            catch (final Exception ignored) {
                // ignore
            }
        }

        return Objects.equals(f1, f2);
    }

    /**
     * Helper that constructs a normalized url string
     * usable as cache key.
     *
     * @param url a URL object
     * @return the normalized string
     */
    public static String normalize(final URL url) {
        final StringBuilder result = new StringBuilder();
        result.append(url.getProtocol())
                .append("://")
                .append(url.getHost())
                .append(':')
                .append(getEffectivePort(url));

        // Compare the files.
        String f = url.getFile();
        if (f.isEmpty()) {
            result.append('/');
        }
        else {
            if (f.indexOf('.') > 0) {
                try {
                    f = url.toURI().normalize().toURL().getFile();
                }
                catch (final Exception ignored) {
                    // ignore
                }
            }
            result.append(f);
        }

        return result.toString();
    }

    /**
     * Constructs a {@link URI} using the specified URL. All chars not supported by {@link URI} are encoded, e.g.
     * a '%' that is not part of a valid escape sequence or a '['.
     *
     * @param url the URL
     * @param query the query
     *
     * @throws URISyntaxException
     *         If both a scheme and a path are given but the path is
     *         relative, if the URI string constructed from the given
     *         components violates RFC&nbsp;2396, or if the authority
     *         component of the string is present but cannot be parsed
     *         as a server-based authority
     * @return the URI
     */
    public static URI toURI(final URL url, final String query) throws URISyntaxException {
        final String scheme = url.getProtocol();
        final String host = url.getHost();
        final int port = url.getPort();
        final String path = url.getPath();
        final StringBuilder buffer = new StringBuilder();
        if (host != null) {
            if (scheme != null) {
                buffer.append(scheme).append("://");
            }
            buffer.append(host);
            if (port > 0) {
                buffer.append(':').append(port);
            }
        }
        if (path == null || path.isEmpty() || path.charAt(0) != '/') {
            buffer.append('/');
        }
        if (path != null) {
            buffer.append(encodePercentSign(encode(path, PATH_ALLOWED_CHARS)));
        }
        if (query != null) {
            buffer.append('?').append(encodePercentSign(encode(query, QUERY_ALLOWED_CHARS)));
        }
        return new URI(buffer.toString());
    }

    /**
     * Returns the encoded string.
     *
     * @param part the part to encode
     * @return the encoded string
     */
    public static String encodeQueryPart(final String part) {
        if (part == null || part.isEmpty()) {
            return "";
        }

        return URLEncoder.encode(StringUtils.toUsvString(part), UTF_8);
    }

    /**
     * Removes the well known ports if it can be deduced from protocol.
     * @param url the url to clean up
     * @return a new URL without the port or the given one
     * @throws MalformedURLException if the URL string cannot be converted to a URL instance
     */
    public static URL removeRedundantPort(final URL url) throws MalformedURLException {
        if ((HTTPS.equals(url.getProtocol()) && url.getPort() == 443)
                || ("http".equals(url.getProtocol()) && url.getPort() == 80)) {
            return getUrlWithNewPort(url, -1);
        }
        return url;
    }

    /**
     * Decodes an array of URL encoded bytes into an array of original bytes.
     * Escaped characters are converted back to their original representation;
     * a '%' that is not followed by two hexadecimal digits is kept as it is.
     * @param bytes array of URL encoded bytes
     * @param removeWhitespace if true don't add whitespace chars to the output
     * @return array of original bytes
     */
    public static byte[] decodeDataUrl(final byte[] bytes, final boolean removeWhitespace) {
        // adapted from apache commons codec
        if (bytes == null) {
            return null;
        }
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        for (int i = 0; i < bytes.length; i++) {
            int b = bytes[i];
            if (isPercentEncodedByte(bytes, i)) {
                b = decodePercentEncodedByte(bytes, i);
                i += 2;
            }
            if (removeWhitespace
                    && (b == 9 || b == 10 || b == 12 || b == 13 || b == 32)) {
                continue;
            }

            buffer.write(b);
        }
        return buffer.toByteArray();
    }

    /**
     * Decodes an array of URL encoded bytes into an array of original bytes.
     * Escaped characters are converted back to their original representation;
     * a '%' that is not followed by two hexadecimal digits is kept as it is.
     * @param bytes array of URL encoded bytes
     * @return array of original bytes
     */
    public static byte[] decodeUrl(final byte[] bytes) {
        // adapted from apache commons codec
        if (bytes == null) {
            return null;
        }
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        for (int i = 0; i < bytes.length; i++) {
            final int b = bytes[i];
            if (b == '+') {
                buffer.write(' ');
            }
            else if (isPercentEncodedByte(bytes, i)) {
                buffer.write(decodePercentEncodedByte(bytes, i));
                i += 2;
            }
            else {
                buffer.write(b);
            }
        }
        return buffer.toByteArray();
    }

    /**
     * Checks for a '%' followed by two hexadecimal digits at the given position.
     */
    private static boolean isPercentEncodedByte(final byte[] bytes, final int pos) {
        return bytes[pos] == '%'
                && pos + 2 < bytes.length
                && hexDigit(bytes[pos + 1]) != -1
                && hexDigit(bytes[pos + 2]) != -1;
    }

    private static int decodePercentEncodedByte(final byte[] bytes, final int pos) {
        return (hexDigit(bytes[pos + 1]) << 4) + hexDigit(bytes[pos + 2]);
    }

    /**
     * Returns the value of the hexadecimal digit or -1.
     */
    private static int hexDigit(final byte b) {
        return Character.digit((char) b, 16);
    }

    /**
     * Encodes an array of bytes into an array of URL safe 7-bit characters. Unsafe characters are escaped.
     * @param urlsafe bitset of characters deemed URL safe
     * @param bytes  array of bytes to convert to URL safe characters
     * @return array of bytes containing URL safe characters
     */
    public static byte[] encodeUrl(final BitSet urlsafe, final byte[] bytes) {
        // adapted from apache commons codec
        if (bytes == null) {
            return null;
        }

        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        for (final byte c : bytes) {
            int b = c;
            if (b < 0) {
                b = 256 + b;
            }
            if (urlsafe.get(b)) {
                if (b == ' ') {
                    b = '+';
                }
                buffer.write(b);
            }
            else {
                buffer.write('%');
                final char hex1 = hexDigit(b >> 4);
                final char hex2 = hexDigit(b);
                buffer.write(hex1);
                buffer.write(hex2);
            }
        }
        return buffer.toByteArray();
    }

    private static char hexDigit(final int b) {
        return Character.toUpperCase(Character.forDigit(b & 0xF, 16));
    }

    /**
     * Determines whether two URLs share the same origin according to the Same-Origin Policy.
     * Two URLs are considered to have the same origin if they have the same protocol (scheme),
     * host, and port.
     *
     * <p>The method handles default ports correctly by using the URL's default port when
     * the explicit port is -1 (indicating no port was specified).
     * </p>
     *
     * @param originUrl the first URL to compare (must not be null)
     * @param newUrl the second URL to compare (must not be null)
     * @return {@code true} if both URLs have the same host and effective port; {@code false} otherwise
     */
    public static boolean isSameOrigin(final URL originUrl, final URL newUrl) {
        return originUrl.getProtocol().equals(newUrl.getProtocol())
                && originUrl.getHost().equalsIgnoreCase(newUrl.getHost())
                && getEffectivePort(originUrl) == getEffectivePort(newUrl);
    }

    /**
     * Returns the port of the url; the default port of the protocol if the url has no explicit port.
     *
     * @param url the url
     * @return the port, -1 if the url has no port and the protocol has no default port
     */
    public static int getEffectivePort(final URL url) {
        final int port = url.getPort();
        return port == -1 ? url.getDefaultPort() : port;
    }

    /**
     * Serializes the origin (scheme, host and port) of the url, like the browsers:
     * {@code scheme://host} and {@code :port} only if the url has a port other than
     * the default port of the protocol.
     * <p>This is the serialization of the tuple; the caller has to decide about opaque origins
     * (e.g. {@code data:} urls or sandboxed documents have the origin {@code null}),
     * see {@link org.htmlunit.DocumentOrigin#serialize()}.</p>
     *
     * @param url the url
     * @return the serialized origin
     */
    public static String serializeOrigin(final URL url) {
        final StringBuilder origin = new StringBuilder()
                .append(url.getProtocol())
                .append("://")
                .append(url.getHost());
        final int port = url.getPort();
        if (port != -1 && port != url.getDefaultPort()) {
            origin.append(':').append(port);
        }
        return origin.toString();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the value of the {@code origin} property of the objects that represent an url (URL, a, and area).
     * An opaque origin (e.g. of a {@code mailto:} url) is {@code null}, the origin of a {@code blob:} url is
     * the origin of the url following the scheme.
     *
     * @param url the url
     * @param browserVersion the browser version
     * @return the origin
     * @see <a href="https://url.spec.whatwg.org/#origin">URL Standard - origin</a>
     */
    public static String getOriginOfUrl(final URL url, final BrowserVersion browserVersion) {
        final String protocol = url.getProtocol();
        if ("blob".equals(protocol)) {
            try {
                final URL blobUrl = parseAbsoluteUrl(url.toExternalForm().substring("blob:".length()));
                return blobUrl.getProtocol().startsWith("http") ? serializeOrigin(blobUrl) : OPAQUE_ORIGIN;
            }
            catch (final MalformedURLException e) {
                return OPAQUE_ORIGIN;
            }
        }

        if (!isSpecialScheme(protocol)
                || FILE.equals(protocol) && browserVersion.hasFeature(URL_FILE_ORIGIN_OPAQUE)) {
            return OPAQUE_ORIGIN;
        }
        return serializeOrigin(url);
    }

    /**
     * Determines whether a page loaded from the given URL is allowed to load the specified URL
     * (e.g. into a frame or a window). Like in the browsers, only pages loaded from a file
     * are allowed to access local resources (file URLs).
     *
     * @param pageUrl the URL of the page that wants to load the URL (must not be null)
     * @param url the URL to load (must not be null)
     * @return {@code false} if the URL is a file URL and the page was not loaded from a file
     */
    public static boolean isLocalResourceAccessAllowed(final URL pageUrl, final URL url) {
        final String protocol = url.getProtocol();
        return !FILE.equals(protocol) || protocol.equals(pageUrl.getProtocol());
    }

    /**
     * Returns whether the origin of the given URL is potentially trustworthy (a secure context)
     * like defined by the Secure Contexts specification: https, wss and file URLs and http/ws URLs
     * of localhost (also *.localhost) and of the loopback addresses (127.0.0.0/8, [::1]).
     * Other schemes (e.g. about:, data:, blob:) are not trustworthy; callers have to handle
     * them before (e.g. by using the origin of the creator).
     *
     * @param url the URL to check (must not be null)
     * @return whether the origin of the URL is potentially trustworthy
     * @see <a href="https://w3c.github.io/webappsec-secure-contexts/#is-origin-trustworthy">
     *     Is origin potentially trustworthy?</a>
     */
    public static boolean isPotentiallyTrustworthy(final URL url) {
        final String protocol = url.getProtocol();
        if (HTTPS.equals(protocol) || "wss".equals(protocol) || FILE.equals(protocol)) {
            return true;
        }
        if (!"http".equals(protocol) && !"ws".equals(protocol)) {
            return false;
        }
        return isLocalhostOrLoopback(url.getHost());
    }

    /**
     * Returns whether the given host is localhost (also *.localhost, case-insensitive, with an
     * optional trailing dot) or a loopback address (127.0.0.0/8 or [::1]); the origins of these
     * hosts are potentially trustworthy also for http.
     *
     * @param host the host to check (as returned by {@link URL#getHost()}; may be null)
     * @return whether the host is localhost or a loopback address
     */
    @SuppressWarnings("PMD.AvoidUsingHardCodedIP") // the loopback addresses are the point of this check
    public static boolean isLocalhostOrLoopback(final String host) {
        if (host == null || host.isEmpty()) {
            return false;
        }

        String lower = host.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".")) {
            lower = lower.substring(0, lower.length() - 1);
        }
        if ("localhost".equals(lower) || lower.endsWith(".localhost")) {
            return true;
        }

        if (lower.startsWith("[") && lower.endsWith("]")) {
            lower = lower.substring(1, lower.length() - 1);
        }
        if ("::1".equals(lower) || "0:0:0:0:0:0:0:1".equals(lower)) {
            return true;
        }

        return isIPv4Loopback(lower);
    }

    private static boolean isIPv4Loopback(final String host) {
        final String[] parts = host.split("\\.", -1);
        if (parts.length != 4) {
            return false;
        }
        for (final String part : parts) {
            if (part.isEmpty() || part.length() > 3) {
                return false;
            }
            for (int i = 0; i < part.length(); i++) {
                if (part.charAt(i) < '0' || part.charAt(i) > '9') {
                    return false;
                }
            }
            if (Integer.parseInt(part) > 255) {
                return false;
            }
        }
        return "127".equals(parts[0]);
    }
}
