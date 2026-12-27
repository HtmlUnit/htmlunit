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

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.US_ASCII;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;

import org.htmlunit.BrowserVersion;
import org.htmlunit.protocol.AnyHandler;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link UrlUtils}.
 *
 * @author Daniel Gredler
 * @author Martin Tamme
 * @author Sudhan Moghe
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Hartmut Arlt
 * @author Vidya m
 */
public class UrlUtilsTest {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toUrlSafe() throws Exception {
        URL url = UrlUtils.toUrlSafe("http://my.home.com/index.html?query#ref");
        assertEquals("http://my.home.com/index.html?query#ref", url.toExternalForm());

        url = UrlUtils.toUrlSafe("about:blank");
        assertEquals(UrlUtils.URL_ABOUT_BLANK, url);

        url = UrlUtils.toUrlSafe("about:Blank");
        assertEquals(UrlUtils.URL_ABOUT_BLANK, url);

        url = UrlUtils.toUrlSafe("about:config");
        assertEquals("about:config", url.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewProtocol() throws Exception {
        final URL a = new URL("http://my.home.com/index.html?query#ref");
        final URL b = UrlUtils.getUrlWithNewProtocol(a, "ftp");
        assertEquals("ftp://my.home.com/index.html?query#ref", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewHost() throws Exception {
        URL a = new URL("http://my.home.com/index.html?query#ref");
        URL b = UrlUtils.getUrlWithNewHost(a, "your.home.com");
        assertEquals("http://your.home.com/index.html?query#ref", b.toExternalForm());

        // preserve user info
        a = new URL("http://john.smith:secret@my.home.com/index.html?query#ref");
        b = UrlUtils.getUrlWithNewHost(a, "your.home.com");
        assertEquals("http://john.smith:secret@your.home.com/index.html?query#ref", b.toExternalForm());

        a = new URL("http://john.smith:@my.home.com/index.html?query#ref");
        b = UrlUtils.getUrlWithNewHost(a, "your.home.com");
        assertEquals("http://john.smith:@your.home.com/index.html?query#ref", b.toExternalForm());

        a = new URL("http://john.smith@my.home.com/index.html?query#ref");
        b = UrlUtils.getUrlWithNewHost(a, "your.home.com");
        assertEquals("http://john.smith@your.home.com/index.html?query#ref", b.toExternalForm());

        a = new URL("http://@my.home.com/index.html?query#ref");
        b = UrlUtils.getUrlWithNewHost(a, "your.home.com");
        assertEquals("http://@your.home.com/index.html?query#ref", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewHostAndPort() throws Exception {
        URL a = new URL("http://my.home.com/index.html?query#ref");
        URL b = UrlUtils.getUrlWithNewHostAndPort(a, "your.home.com", 4711);
        assertEquals("http://your.home.com:4711/index.html?query#ref", b.toExternalForm());

        b = UrlUtils.getUrlWithNewHostAndPort(a, "your.home.com", -1);
        assertEquals("http://your.home.com/index.html?query#ref", b.toExternalForm());

        a = new URL("http://john.smith:secret@my.home.com/index.html?query#ref");
        b = UrlUtils.getUrlWithNewHostAndPort(a, "your.home.com", -1);
        assertEquals("http://john.smith:secret@your.home.com/index.html?query#ref", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewPort() throws Exception {
        URL a = new URL("http://my.home.com/index.html?query#ref");
        URL b = UrlUtils.getUrlWithNewPort(a, 8080);
        assertEquals("http://my.home.com:8080/index.html?query#ref", b.toExternalForm());

        b = UrlUtils.getUrlWithNewPort(a, -1);
        assertEquals("http://my.home.com/index.html?query#ref", b.toExternalForm());

        a = new URL("http://john.smith:secret@my.home.com/index.html?query#ref");
        b = UrlUtils.getUrlWithNewPort(a, 8080);
        assertEquals("http://john.smith:secret@my.home.com:8080/index.html?query#ref", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewPath() throws Exception {
        final URL a = new URL("http://my.home.com/index.html?query#ref");
        final URL b = UrlUtils.getUrlWithNewPath(a, "/es/indice.html");
        assertEquals("http://my.home.com/es/indice.html?query#ref", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewRef() throws Exception {
        URL a = new URL("http://my.home.com/index.html?query#ref");
        URL b = UrlUtils.getUrlWithNewRef(a, "abc");
        assertEquals("http://my.home.com/index.html?query#abc", b.toExternalForm());

        a = new URL("http://my.home.com/#ref");
        b = UrlUtils.getUrlWithNewRef(a, "xyz");
        assertEquals("http://my.home.com/#xyz", b.toExternalForm());

        a = new URL("http://my.home.com#ref");
        b = UrlUtils.getUrlWithNewRef(a, "xyz");
        assertEquals("http://my.home.com#xyz", b.toExternalForm());

        a = new URL("http://my.home.com");
        b = UrlUtils.getUrlWithNewRef(a, "xyz");
        assertEquals("http://my.home.com#xyz", b.toExternalForm());

        a = new URL("http://my.home.com");
        b = UrlUtils.getUrlWithNewRef(a, null);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("http://my.home.com");
        b = UrlUtils.getUrlWithNewRef(a, "");
        assertEquals("http://my.home.com#", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewQuery() throws Exception {
        URL a = new URL("http://my.home.com/index.html?query#ref");
        URL b = UrlUtils.getUrlWithNewQuery(a, "xyz");
        assertEquals("http://my.home.com/index.html?xyz#ref", b.toExternalForm());

        // DOS
        a = new URL("file://c:/index.html?query");
        b = UrlUtils.getUrlWithNewQuery(a, "xyz");
        assertEquals("file://c:/index.html?xyz", b.toExternalForm());
        // UNIX
        a = new URL("file:///index.html?query");
        b = UrlUtils.getUrlWithNewQuery(a, "xyz");
        assertEquals("file:/index.html?xyz", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithProtocolAndAuthority() throws Exception {
        URL a = new URL("http://my.home.com/index.html?query#ref");
        URL b = UrlUtils.getUrlWithProtocolAndAuthority(a);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("http://my.home.com/folder/index.html?query#ref");
        b = UrlUtils.getUrlWithProtocolAndAuthority(a);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("http://my.home.com/folder/subfolder/index.html");
        b = UrlUtils.getUrlWithProtocolAndAuthority(a);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("http://my.home.com");
        b = UrlUtils.getUrlWithProtocolAndAuthority(a);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("http://my.home.com?query");
        b = UrlUtils.getUrlWithProtocolAndAuthority(a);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("http://my.home.com/");
        b = UrlUtils.getUrlWithProtocolAndAuthority(a);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("http://my.home.com/#href");
        b = UrlUtils.getUrlWithProtocolAndAuthority(a);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("http://user:secret@my.home.com:8080/index.html");
        b = UrlUtils.getUrlWithProtocolAndAuthority(a);
        assertEquals("http://my.home.com:8080", b.toExternalForm());
    }

    /**
     * No user info; all other parts (including the ref) unchanged.
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithoutUserInfo() throws Exception {
        // nothing to strip
        assertWithoutUserInfo("http://my.home.com/folder/index.html?q=1#ref",
                "http://my.home.com/folder/index.html?q=1#ref");
        assertWithoutUserInfo("http://my.home.com", "http://my.home.com");

        // user info
        assertWithoutUserInfo("http://my.home.com/index.html", "http://user:secret@my.home.com/index.html");
        assertWithoutUserInfo("http://my.home.com/index.html", "http://user@my.home.com/index.html");
        assertWithoutUserInfo("http://my.home.com/index.html", "http://:secret@my.home.com/index.html");
        assertWithoutUserInfo("http://my.home.com/index.html", "http://@my.home.com/index.html");
        assertWithoutUserInfo("http://my.home.com/", "http://user:se%40cret@my.home.com/");
        assertWithoutUserInfo("https://my.home.com:8443/", "https://user:secret@my.home.com:8443/");
        assertWithoutUserInfo("http://[::1]:8080/index.html", "http://user:secret@[::1]:8080/index.html");

        // the ref is kept (also an empty one)
        assertWithoutUserInfo("http://my.home.com/index.html?q=1#ref",
                "http://user:secret@my.home.com/index.html?q=1#ref");
        assertWithoutUserInfo("http://my.home.com/index.html#", "http://user:secret@my.home.com/index.html#");

        // the encoding of path, query and ref is not changed
        assertWithoutUserInfo("http://my.home.com/a%20b/c%2Fd?x=%26y&z=%C3%A4#r%20f",
                "http://user:secret@my.home.com/a%20b/c%2Fd?x=%26y&z=%C3%A4#r%20f");
    }

    private static void assertWithoutUserInfo(final String expected, final String url) throws Exception {
        assertEquals(expected, UrlUtils.getUrlWithoutUserInfo(new URL(url)).toExternalForm());
    }

    /**
     * The url used as referrer: no user info and no ref; all other parts unchanged.
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithoutUserInfoAndRef() throws Exception {
        // nothing to strip
        assertReferrer("http://my.home.com/folder/index.html?q=1", "http://my.home.com/folder/index.html?q=1");
        assertReferrer("http://my.home.com", "http://my.home.com");

        // user info
        assertReferrer("http://my.home.com/index.html", "http://user:secret@my.home.com/index.html");
        assertReferrer("http://my.home.com/index.html", "http://user@my.home.com/index.html");
        assertReferrer("http://my.home.com/index.html", "http://:secret@my.home.com/index.html");
        assertReferrer("http://my.home.com/index.html", "http://@my.home.com/index.html");
        assertReferrer("http://my.home.com/", "http://user:se%40cret@my.home.com/");
        assertReferrer("https://my.home.com:8443/", "https://user:secret@my.home.com:8443/");
        assertReferrer("http://[::1]:8080/index.html", "http://user:secret@[::1]:8080/index.html");

        // ref
        assertReferrer("http://my.home.com/index.html?q=1", "http://my.home.com/index.html?q=1#ref");
        assertReferrer("http://my.home.com/index.html", "http://my.home.com/index.html#");
        assertReferrer("http://my.home.com/index.html", "http://user:secret@my.home.com/index.html#ref");

        // the encoding of path and query is not changed
        assertReferrer("http://my.home.com/a%20b/c%2Fd?x=%26y&z=%C3%A4",
                "http://user:secret@my.home.com/a%20b/c%2Fd?x=%26y&z=%C3%A4#ref");
    }

    private static void assertReferrer(final String expected, final String url) throws Exception {
        assertEquals(expected, UrlUtils.getUrlWithoutUserInfoAndRef(new URL(url)).toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithoutPathRefQuery() throws Exception {
        URL a = new URL("http://my.home.com/folder/index.html?query#ref");
        URL b = UrlUtils.getUrlWithoutPathRefQuery(a);
        assertEquals("http://my.home.com", b.toExternalForm());

        a = new URL("https://user:secret@my.home.com:8443/index.html");
        b = UrlUtils.getUrlWithoutPathRefQuery(a);
        assertEquals("https://my.home.com:8443", b.toExternalForm());

        a = new URL("http://user@my.home.com/");
        b = UrlUtils.getUrlWithoutPathRefQuery(a);
        assertEquals("http://my.home.com", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewUserName() throws Exception {
        URL a = new URL("http://my.home.com/index.html?query");
        URL b = UrlUtils.getUrlWithNewUserName(a, "abc");
        assertEquals("http://abc@my.home.com/index.html?query", b.toExternalForm());

        a = new URL("http://my.home.com");
        b = UrlUtils.getUrlWithNewUserName(a, "xyz");
        assertEquals("http://xyz@my.home.com", b.toExternalForm());

        a = new URL("http://user:pw@my.home.com");
        b = UrlUtils.getUrlWithNewUserName(a, "xyz");
        assertEquals("http://xyz:pw@my.home.com", b.toExternalForm());

        a = new URL("http://user:@my.home.com");
        b = UrlUtils.getUrlWithNewUserName(a, "xyz");
        assertEquals("http://xyz:@my.home.com", b.toExternalForm());

        a = new URL("http://user@my.home.com");
        b = UrlUtils.getUrlWithNewUserName(a, "xyz");
        assertEquals("http://xyz@my.home.com", b.toExternalForm());

        a = new URL("http://:pw@my.home.com");
        b = UrlUtils.getUrlWithNewUserName(a, "xyz");
        assertEquals("http://xyz:pw@my.home.com", b.toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getUrlWithNewUserPassword() throws Exception {
        URL a = new URL("http://my.home.com/index.html?query");
        URL b = UrlUtils.getUrlWithNewUserPassword(a, "abc");
        assertEquals("http://:abc@my.home.com/index.html?query", b.toExternalForm());

        a = new URL("http://my.home.com");
        b = UrlUtils.getUrlWithNewUserPassword(a, "xyz");
        assertEquals("http://:xyz@my.home.com", b.toExternalForm());

        a = new URL("http://user:pw@my.home.com");
        b = UrlUtils.getUrlWithNewUserPassword(a, "xyz");
        assertEquals("http://user:xyz@my.home.com", b.toExternalForm());

        a = new URL("http://user:@my.home.com");
        b = UrlUtils.getUrlWithNewUserPassword(a, "xyz");
        assertEquals("http://user:xyz@my.home.com", b.toExternalForm());

        a = new URL("http://user@my.home.com");
        b = UrlUtils.getUrlWithNewUserPassword(a, "xyz");
        assertEquals("http://user:xyz@my.home.com", b.toExternalForm());

        a = new URL("http://:pw@my.home.com");
        b = UrlUtils.getUrlWithNewUserPassword(a, "xyz");
        assertEquals("http://:xyz@my.home.com", b.toExternalForm());
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)}: for the special schemes a backslash
     * is a slash in the authority and the path (URL Standard).
     * @throws Exception if the test fails
     */
    @Test
    public void resolveUrlBackslash() throws Exception {
        final String baseUrl = "http://a/b/c/d;p?q#f";
        assertEquals("http://a/b/c/g/h",     UrlUtils.resolveUrl(baseUrl, "g\\h"));
        assertEquals("http://a/g",           UrlUtils.resolveUrl(baseUrl, "\\g"));
        assertEquals("http://g/h",           UrlUtils.resolveUrl(baseUrl, "\\\\g\\h"));
        assertEquals("http://g/h",           UrlUtils.resolveUrl(baseUrl, "/\\g\\h"));
        assertEquals("http://g/h",           UrlUtils.resolveUrl(baseUrl, "\\/g\\h"));
        assertEquals("http://a/b/g",         UrlUtils.resolveUrl(baseUrl, "..\\g"));
        assertEquals("http://a/b/c/g",       UrlUtils.resolveUrl(baseUrl, ".\\g"));
        assertEquals("http://a/b/c/g/",      UrlUtils.resolveUrl(baseUrl, "g\\"));
        assertEquals("http://a/b/c/a/b%5Cc", UrlUtils.resolveUrl(baseUrl, "a\\b%5Cc"));
        assertEquals("http://x/y",           UrlUtils.resolveUrl(baseUrl, "http:\\\\x\\y"));
        assertEquals("https://x/y",          UrlUtils.resolveUrl(baseUrl, "https:\\\\x\\y"));
        assertEquals("ws://x/y",             UrlUtils.resolveUrl(baseUrl, "ws:\\\\x\\y"));
        assertEquals("http://a/b/c/g/h",     UrlUtils.resolveUrl(baseUrl, " g\\h\t"));
        assertEquals("http://a/b/c/g/h",     UrlUtils.resolveUrl(baseUrl, "g\\\nh"));
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)}: the backslashes of the query and the
     * fragment are not changed.
     * @throws Exception if the test fails
     */
    @Test
    public void resolveUrlBackslashQueryFragment() throws Exception {
        final String baseUrl = "http://a/b/c/d;p?q#f";
        assertEquals("http://a/b/c/g/h?x\\y",    UrlUtils.resolveUrl(baseUrl, "g\\h?x\\y"));
        assertEquals("http://a/b/c/g/h#x\\y",    UrlUtils.resolveUrl(baseUrl, "g\\h#x\\y"));
        assertEquals("http://a/b/c/g?x\\y#z\\w", UrlUtils.resolveUrl(baseUrl, "g?x\\y#z\\w"));
        assertEquals("http://a/b/c/g#z\\w?x\\y", UrlUtils.resolveUrl(baseUrl, "g#z\\w?x\\y"));
        assertEquals("http://a/b/c/d;p?x\\y",    UrlUtils.resolveUrl(baseUrl, "?x\\y"));
        assertEquals("http://a/b/c/d;p?q#x\\y",  UrlUtils.resolveUrl(baseUrl, "#x\\y"));
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)}: urls with a scheme that is not special
     * keep the backslashes.
     * @throws Exception if the test fails
     */
    @Test
    public void resolveUrlBackslashNotSpecial() throws Exception {
        assertEquals("javascript:a\\b",       UrlUtils.resolveUrl("http://a/b", "javascript:a\\b"));
        assertEquals("data:text/plain,a\\b",  UrlUtils.resolveUrl("http://a/b", "data:text/plain,a\\b"));
        assertEquals("mailto:a\\b@c",         UrlUtils.resolveUrl("http://a/b", "mailto:a\\b@c"));
        assertEquals("foo://a/x\\y",          UrlUtils.resolveUrl("foo://a/b", "x\\y"));
        assertEquals("about:blank\\x",        UrlUtils.resolveUrl("http://a/b", "about:blank\\x"));
    }

    /**
     * Test {@link UrlUtils#toUrlUnsafe(String)}: for the special schemes a backslash is a slash
     * in the authority and the path.
     * @throws Exception if the test fails
     */
    @Test
    public void toUrlUnsafeBackslash() throws Exception {
        URL url = UrlUtils.toUrlUnsafe("http://host\\a\\b?c\\d#e\\f");
        assertEquals("host", url.getHost());
        assertEquals("/a/b", url.getPath());
        assertEquals("c\\d", url.getQuery());
        assertEquals("e\\f", url.getRef());

        url = UrlUtils.toUrlUnsafe("https:\\\\host\\a");
        assertEquals("host", url.getHost());
        assertEquals("/a", url.getPath());

        url = UrlUtils.toUrlUnsafe("javascript:'a\\\\b'");
        assertEquals("javascript:'a\\\\b'", url.toExternalForm());
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)} with the normal examples taken from
     * <a href="http://www.faqs.org/rfcs/rfc1808.html">RFC1808</a> Section 5.1.
     * @throws Exception if the test fails
     */
    @Test
    public void resolveUrlWithNormalExamples() throws Exception {
        final String baseUrl = "http://a/b/c/d;p?q#f";

        assertEquals("g:h",                  UrlUtils.resolveUrl(baseUrl, "g:h"));
        assertEquals("http://a/b/c/g",       UrlUtils.resolveUrl(baseUrl, "g"));
        assertEquals("http://a/b/c/g",       UrlUtils.resolveUrl(baseUrl, "./g"));
        assertEquals("http://a/b/c/g/",      UrlUtils.resolveUrl(baseUrl, "g/"));
        assertEquals("http://a/g",           UrlUtils.resolveUrl(baseUrl, "/g"));
        assertEquals("http://g",             UrlUtils.resolveUrl(baseUrl, "//g"));
        assertEquals("http://a/b/c/d;p?y",   UrlUtils.resolveUrl(baseUrl, "?y"));
        assertEquals("http://a/b/c/g?y",     UrlUtils.resolveUrl(baseUrl, "g?y"));
        assertEquals("http://a/b/c/g?y/./x", UrlUtils.resolveUrl(baseUrl, "g?y/./x"));
        assertEquals("http://a/b/c/d;p?q#s", UrlUtils.resolveUrl(baseUrl, "#s"));
        assertEquals("http://a/b/c/g#s",     UrlUtils.resolveUrl(baseUrl, "g#s"));
        assertEquals("http://a/b/c/g#s/./x", UrlUtils.resolveUrl(baseUrl, "g#s/./x"));
        assertEquals("http://a/b/c/g?y#s",   UrlUtils.resolveUrl(baseUrl, "g?y#s"));
        assertEquals("http://a/b/c/d;x",     UrlUtils.resolveUrl(baseUrl, ";x"));
        assertEquals("http://a/b/c/g;x",     UrlUtils.resolveUrl(baseUrl, "g;x"));
        assertEquals("http://a/b/c/g;x?y#s", UrlUtils.resolveUrl(baseUrl, "g;x?y#s"));
        assertEquals("http://a/b/c/",        UrlUtils.resolveUrl(baseUrl, "."));
        assertEquals("http://a/b/c/",        UrlUtils.resolveUrl(baseUrl, "./"));
        assertEquals("http://a/b/",          UrlUtils.resolveUrl(baseUrl, ".."));
        assertEquals("http://a/b/",          UrlUtils.resolveUrl(baseUrl, "../"));
        assertEquals("http://a/b/g",         UrlUtils.resolveUrl(baseUrl, "../g"));
        assertEquals("http://a/",            UrlUtils.resolveUrl(baseUrl, "../.."));
        assertEquals("http://a/",            UrlUtils.resolveUrl(baseUrl, "../../"));
        assertEquals("http://a/g",           UrlUtils.resolveUrl(baseUrl, "../../g"));

        //Following two cases were failing when original implementation was modified to handle
        //the cases given in RFC 1808. Lots of other test cases failed because of that.
        final URL url = new URL("http://localhost:12345/");
        assertEquals(url + "foo.xml", UrlUtils.resolveUrl(url, "/foo.xml"));
        assertEquals(url + "foo.xml", UrlUtils.resolveUrl(url, "foo.xml"));
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)} with the abnormal examples taken from
     * <a href="http://www.faqs.org/rfcs/rfc1808.html">RFC1808</a> Section 5.2.
     */
    @Test
    public void resolveUrlWithAbnormalExamples() {
        final String baseUrl = "http://a/b/c/d;p?q#f";

        assertEquals("http://a/b/c/d;p?q#f", UrlUtils.resolveUrl(baseUrl, ""));

// These examples are fine... but it's not what browsers do (see below)
//        assertEquals("http://a/../g",        UrlUtils.resolveUrl(baseUrl, "../../../g"));
//        assertEquals("http://a/../../g",     UrlUtils.resolveUrl(baseUrl, "../../../../g"));
//        assertEquals("http://a/./g",         UrlUtils.resolveUrl(baseUrl, "/./g"));
//        assertEquals("http://a/../g",        UrlUtils.resolveUrl(baseUrl, "/../g"));
        assertEquals("http://a/g",        UrlUtils.resolveUrl(baseUrl, "../../../g"));
        assertEquals("http://a/g",     UrlUtils.resolveUrl(baseUrl, "../../../../g"));
        assertEquals("http://a/g",         UrlUtils.resolveUrl(baseUrl, "/./g"));
        assertEquals("http://a/g",        UrlUtils.resolveUrl(baseUrl, "/../g"));

        assertEquals("http://a/g",           UrlUtils.resolveUrl(baseUrl, "/../../g"));
        assertEquals("http://a/.g",          UrlUtils.resolveUrl(baseUrl, "/.g"));
        assertEquals("http://a/..g",         UrlUtils.resolveUrl(baseUrl, "/..g"));
        assertEquals("http://a/...g",        UrlUtils.resolveUrl(baseUrl, "/...g"));

        assertEquals("http://a/b/c/g.",      UrlUtils.resolveUrl(baseUrl, "g."));
        assertEquals("http://a/b/c/.g",      UrlUtils.resolveUrl(baseUrl, ".g"));
        assertEquals("http://a/b/c/g..",     UrlUtils.resolveUrl(baseUrl, "g.."));
        assertEquals("http://a/b/c/..g",     UrlUtils.resolveUrl(baseUrl, "..g"));
        assertEquals("http://a/b/g",         UrlUtils.resolveUrl(baseUrl, "./../g"));
        assertEquals("http://a/b/c/g/",      UrlUtils.resolveUrl(baseUrl, "./g/."));
        assertEquals("http://a/b/c/g/h",     UrlUtils.resolveUrl(baseUrl, "g/./h"));
        assertEquals("http://a/b/c/h",       UrlUtils.resolveUrl(baseUrl, "g/../h"));
        assertEquals("http:g",               UrlUtils.resolveUrl(baseUrl, "http:g"));
        assertEquals("http:",                UrlUtils.resolveUrl(baseUrl, "http:"));
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)} with extra examples.
     */
    @Test
    public void resolveUrlWithExtraExamples() {
        final String baseUrl = "http://a/b/c/d;p?q#f";

        assertEquals("http://a/b/c/d;",      UrlUtils.resolveUrl(baseUrl, ";"));
        assertEquals("http://a/b/c/d;p?",    UrlUtils.resolveUrl(baseUrl, "?"));
        assertEquals("http://a/b/c/d;p?q#",  UrlUtils.resolveUrl(baseUrl, "#"));
        assertEquals("http://a/b/c/d;p?q#s", UrlUtils.resolveUrl(baseUrl, "#s"));

        assertEquals("http://a/f.html", UrlUtils.resolveUrl("http://a/otherFile.html", "../f.html"));
        assertEquals("http://a/f.html", UrlUtils.resolveUrl("http://a/otherFile.html", "../../f.html"));

        assertEquals("http://a/a/b", UrlUtils.resolveUrl(baseUrl, "/a/./b"));
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)} with extra examples.
     */
    @Test
    public void resolveUrlWithWhitespace() {
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlunit.org\t", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlunit.or\tg", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlu\tnit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://\twww.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http:\t//www.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",     UrlUtils.resolveUrl("http\t://www.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",     UrlUtils.resolveUrl("\thttp://www.htmlunit.org", "/x"));

        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlunit.org\n", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlunit.or\ng", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlu\nnit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://\nwww.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http:\n//www.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",     UrlUtils.resolveUrl("http\n://www.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",     UrlUtils.resolveUrl("\nhttp://www.htmlunit.org", "/x"));

        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlunit.org\r", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlunit.or\rg", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlu\rnit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://\rwww.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http:\r//www.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",     UrlUtils.resolveUrl("http\r://www.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",     UrlUtils.resolveUrl("\rhttp://www.htmlunit.org", "/x"));
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)} with extra examples.
     */
    @Test
    public void resolveUrlWithLeadingControl() {
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("\u0005http://www.htmlunit.org", "/x"));
        assertEquals("http://www.htmlunit.org/x",
                UrlUtils.resolveUrl("\u0005\u0004\u0003\u0002\u0000http://www.htmlunit.org", "/x"));

        assertEquals("http://www.htmlunit.o\u0005rg/x",    UrlUtils.resolveUrl("http://www.htmlunit.o\u0005rg", "/x"));
        assertEquals("http://www.htmlunit.o\u0005rg/x",
                UrlUtils.resolveUrl("\u0011http://www.htmlunit.o\u0005rg", "/x"));
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)} with extra examples.
     */
    @Test
    public void resolveUrlWithTrailingControl() {
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlunit.org\u0005", "/x"));
        assertEquals("http://www.htmlunit.org/x",
                UrlUtils.resolveUrl("http://www.htmlunit.org\u0005\u0004\u0003\u0002\u0000", "/x"));

        assertEquals("http://www.htmlunit.o\u0005rg/x",    UrlUtils.resolveUrl("http://www.htmlunit.o\u0005rg", "/x"));
        assertEquals("http://www.htmlunit.o\u0005rg/x",
                UrlUtils.resolveUrl("http://www.htmlunit.o\u0005rg\u0011", "/x"));
    }

    /**
     * Test {@link UrlUtils#resolveUrl(String, String)} with extra examples.
     */
    @Test
    public void resolveUrlWithTrailingSpace() {
        assertEquals("http://www.htmlunit.org/x",    UrlUtils.resolveUrl("http://www.htmlunit.org ", "/x"));
        assertEquals("http://www.htmlunit.org/x",
                UrlUtils.resolveUrl("http://www.htmlunit.org    ", "/x"));

        assertEquals("http://www.htmlunit.o rg/x",    UrlUtils.resolveUrl("http://www.htmlunit.o rg", "/x"));
        assertEquals("http://www.htmlunit.o rg/x",
                UrlUtils.resolveUrl("http://www.htmlunit.o rg ", "/x"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void percent() throws Exception {
        URL url = new URL("http://localhost/bug%21.html");
        assertEquals("http://localhost/bug%21.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug%0F.html");
        assertEquals("http://localhost/bug%0F.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug%ff.html");
        assertEquals("http://localhost/bug%ff.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug%AB.html");
        assertEquals("http://localhost/bug%AB.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://john.smith:secret@localhost/bug%AB.html");
        assertEquals("http://john.smith:secret@localhost/bug%AB.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());
    }

    /**
     * A '%' is never changed, also if it is not part of a valid escape sequence.
     * Tests for #1587.
     * @throws Exception if the test fails
     */
    @Test
    public void percentEncoding() throws Exception {
        URL url = new URL("http://localhost/bug%.html");
        assertEquals("http://localhost/bug%.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug%a.html");
        assertEquals("http://localhost/bug%a.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug%ak.html");
        assertEquals("http://localhost/bug%ak.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug.html?namelist=Woman%2g%20Daily");
        assertEquals("http://localhost/bug.html?namelist=Woman%2g%20Daily",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug.html?namelist=Woman%u2122%20Daily");
        assertEquals("http://localhost/bug.html?namelist=Woman%u2122%20Daily",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug.html?%");
        assertEquals("http://localhost/bug.html?%",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug.html?%2");
        assertEquals("http://localhost/bug.html?%2",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/bug.html?%2x");
        assertEquals("http://localhost/bug.html?%2x",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());
    }

    /**
     * A '%' is never changed, also if it is not part of a valid escape sequence.
     * Tests for #1951.
     * @throws Exception if the test fails
     */
    @Test
    public void percentEncoding2() throws Exception {
        URL url = new URL("http://localhost/foo%%20bar.html");
        assertEquals("http://localhost/foo%%20bar.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/foo%20bar.html");
        assertEquals("http://localhost/foo%20bar.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/foo%ar.html");
        assertEquals("http://localhost/foo%ar.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/foo%%xyz.html");
        assertEquals("http://localhost/foo%%xyz.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/foo%20%xyz.html");
        assertEquals("http://localhost/foo%20%xyz.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());

        url = new URL("http://localhost/foo%2x%bar.html");
        assertEquals("http://localhost/foo%2x%bar.html",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void relativeBase() throws Exception {
        final String baseUrl = "a/a1/a2";
        assertEquals("b",      UrlUtils.resolveUrl(baseUrl, "../../b"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameFile() throws Exception {
        assertTrue(UrlUtils.sameFile(null, null));
        assertFalse(UrlUtils.sameFile(new URL("http://localhost/bug.htm"), null));
        assertFalse(UrlUtils.sameFile(null, new URL("http://localhost/bug.html")));

        assertTrue(UrlUtils.sameFile(new URL("http://localhost/bug.html"), new URL("http://localhost/bug.html")));
        assertFalse(UrlUtils.sameFile(new URL("http://localhost/bug.htm"), new URL("http://localhost/bug.html")));

        // assertTrue(new URL("http://localhost/bug.html").sameFile(new URL("http://localhost/test/../bug.html")));
        assertTrue(UrlUtils.sameFile(new URL("http://localhost/bug.html"),
                    new URL("http://localhost/test/../bug.html")));

        assertTrue(UrlUtils.sameFile(new URL("http://localhost"), new URL("http://localhost")));
        assertTrue(UrlUtils.sameFile(new URL("http://localhost/"), new URL("http://localhost/")));
        assertTrue(UrlUtils.sameFile(new URL("http://localhost/"), new URL("http://localhost")));

        assertTrue(UrlUtils.sameFile(new URL("http://localhost/bug.html?test"),
                        new URL("http://localhost/bug.html?test")));
        assertFalse(UrlUtils.sameFile(new URL("http://localhost/bug.html?test"),
                        new URL("http://localhost/bug.html?rest")));

        assertTrue(UrlUtils.sameFile(new URL("http://localhost/bug.html#test"),
                new URL("http://localhost/bug.html#rest")));

        assertTrue(UrlUtils.sameFile(new URL("https://localhost/bug.html"), new URL("https://localhost/bug.html")));
        assertFalse(UrlUtils.sameFile(new URL("http://localhost/bug.htm"), new URL("https://localhost/bug.html")));

        assertTrue(UrlUtils.sameFile(new URL("http://localhost:81/bug.html"), new URL("http://localhost:81/bug.html")));
        assertFalse(UrlUtils.sameFile(new URL("http://localhost:81/bug.htm"), new URL("http://localhost:80/bug.html")));
        assertTrue(UrlUtils.sameFile(new URL("http://localhost/bug.html"), new URL("http://localhost:80/bug.html")));
        assertTrue(UrlUtils.sameFile(new URL("https://localhost:443/bug.html"), new URL("https://localhost/bug.html")));

        // issue #1787
        // final URL u1 = new URL("http://sourceforge.net/");
        // final URL u2 = new URL("http://ch3.sourceforge.net/");
        final URL u1 = new URL("http://htmlunit-dev.org/");
        final URL u2 = new URL("http://host1.htmlunit-dev.org/");
        assertEquals(InetAddress.getByName(u1.getHost()), InetAddress.getByName(u2.getHost()));
        assertFalse(UrlUtils.sameFile(u1, u2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void normalize() throws Exception {
        assertEquals("http://localhost:80/bug.html", UrlUtils.normalize(new URL("http://localhost/bug.html")));
        assertEquals("https://localhost:443/bug.html", UrlUtils.normalize(new URL("https://localhost/bug.html")));

        assertEquals("http://localhost:80/test/bug.html",
                    UrlUtils.normalize(new URL("http://localhost/test/./bug.html")));
        assertEquals("http://localhost:80/../bug.html", UrlUtils.normalize(new URL("http://localhost/../bug.html")));
        assertEquals("http://localhost:80/bug.html", UrlUtils.normalize(new URL("http://localhost/test/../bug.html")));

        assertEquals("http://localhost:80/", UrlUtils.normalize(new URL("http://localhost")));
        assertEquals("http://localhost:80/", UrlUtils.normalize(new URL("http://localhost/")));

        assertEquals("http://localhost:80/bug.html?test",
                    UrlUtils.normalize(new URL("http://localhost/bug.html?test")));
        assertEquals("http://localhost:80/bug.html", UrlUtils.normalize(new URL("http://localhost/bug.html#anchor")));
        assertEquals("http://localhost:80/bug.html?test",
                    UrlUtils.normalize(new URL("http://localhost/bug.html?test#anchor")));

        assertEquals("http://localhost:80/bug.html", UrlUtils.normalize(new URL("http://localhost:80/bug.html")));
        assertEquals("http://localhost:81/bug.html", UrlUtils.normalize(new URL("http://localhost:81/bug.html")));

        assertEquals("https://localhost:443/bug.html",
                    UrlUtils.normalize(new URL("https://localhost:443/bug.html")));
        assertEquals("https://localhost:8443/bug.html",
                    UrlUtils.normalize(new URL("https://localhost:8443/bug.html")));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginSameProtocolHostPort() throws Exception {
        final URL url1 = new URL("http://example.com:8080/path1");
        final URL url2 = new URL("http://example.com:8080/path2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getEffectivePort() throws Exception {
        assertEquals(80, UrlUtils.getEffectivePort(new URL("http://example.com/path")));
        assertEquals(80, UrlUtils.getEffectivePort(new URL("http://example.com:80/path")));
        assertEquals(8080, UrlUtils.getEffectivePort(new URL("http://example.com:8080/path")));
        assertEquals(443, UrlUtils.getEffectivePort(new URL("https://example.com/path")));
        assertEquals(80, UrlUtils.getEffectivePort(new URL("https://example.com:80/path")));
        assertEquals(-1, UrlUtils.getEffectivePort(new URL("file:///tmp/test.html")));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void serializeOrigin() throws Exception {
        assertEquals("http://example.com", UrlUtils.serializeOrigin(new URL("http://example.com/path?q=1#ref")));
        assertEquals("http://example.com", UrlUtils.serializeOrigin(new URL("http://example.com:80/path")));
        assertEquals("http://example.com:8080", UrlUtils.serializeOrigin(new URL("http://example.com:8080/")));
        assertEquals("https://example.com", UrlUtils.serializeOrigin(new URL("https://example.com:443/")));
        assertEquals("https://example.com:80", UrlUtils.serializeOrigin(new URL("https://example.com:80/")));
        assertEquals("http://example.com",
                UrlUtils.serializeOrigin(new URL("http://user:pw@example.com/")));
        assertEquals("file://", UrlUtils.serializeOrigin(new URL("file:///tmp/test.html")));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginDefaultHttpPort() throws Exception {
        final URL url1 = new URL("http://example.com/path1");
        final URL url2 = new URL("http://example.com:80/path2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginDefaultHttpsPort() throws Exception {
        final URL url1 = new URL("https://example.com/path1");
        final URL url2 = new URL("https://example.com:443/path2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void differentOriginProtocol() throws Exception {
        final URL url1 = new URL("http://example.com/path1");
        final URL url2 = new URL("https://example.com/path2");
        assertFalse(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void differentOriginHost() throws Exception {
        final URL url1 = new URL("http://example.com/path1");
        final URL url2 = new URL("http://other.com/path2");
        assertFalse(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void differentOriginPort() throws Exception {
        final URL url1 = new URL("http://example.com:8080/path1");
        final URL url2 = new URL("http://example.com:9090/path2");
        assertFalse(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void differentOriginHttpsToHttp() throws Exception {
        final URL url1 = new URL("https://example.com:443/path1");
        final URL url2 = new URL("http://example.com:80/path2");
        assertFalse(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginWithQuery() throws Exception {
        final URL url1 = new URL("http://example.com/path?query1=value1");
        final URL url2 = new URL("http://example.com/other?query2=value2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginWithFragment() throws Exception {
        final URL url1 = new URL("http://example.com/path#fragment1");
        final URL url2 = new URL("http://example.com/path#fragment2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginCaseSensitiveHost() throws Exception {
        final URL url1 = new URL("http://Example.Com/path1");
        final URL url2 = new URL("http://example.com/path2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginCaseSensitiveProtocol() throws Exception {
        final URL url1 = new URL("HTTP://example.com/path1");
        final URL url2 = new URL("http://example.com/path2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void differentOriginSubdomain() throws Exception {
        final URL url1 = new URL("http://example.com/path1");
        final URL url2 = new URL("http://sub.example.com/path2");
        assertFalse(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginFileProtocol() throws Exception {
        final URL url1 = new URL("file:///path/to/file1.html");
        final URL url2 = new URL("file:///path/to/file2.html");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginCustomPort() throws Exception {
        final URL url1 = new URL("http://example.com:3000/api/v1");
        final URL url2 = new URL("http://example.com:3000/api/v2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void differentOriginHttpsDefaultVsCustom() throws Exception {
        final URL url1 = new URL("https://example.com/path1");
        final URL url2 = new URL("https://example.com:8443/path2");
        assertFalse(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void sameOriginWithUserInfo() throws Exception {
        final URL url1 = new URL("http://user1:pass1@example.com/path1");
        final URL url2 = new URL("http://user2:pass2@example.com/path2");
        assertTrue(UrlUtils.isSameOrigin(url1, url2));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isLocalResourceAccessAllowed() throws Exception {
        final URL httpUrl = new URL("http://example.com/index.html");
        final URL fileUrl = new URL("file:///tmp/secret.html");

        assertTrue(UrlUtils.isLocalResourceAccessAllowed(httpUrl, new URL("https://example.com/")));
        assertTrue(UrlUtils.isLocalResourceAccessAllowed(fileUrl, new URL("file:///tmp/other.html")));
        assertTrue(UrlUtils.isLocalResourceAccessAllowed(fileUrl, httpUrl));

        assertFalse(UrlUtils.isLocalResourceAccessAllowed(httpUrl, fileUrl));
        assertFalse(UrlUtils.isLocalResourceAccessAllowed(UrlUtils.URL_ABOUT_BLANK, fileUrl));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isPotentiallyTrustworthySchemes() throws Exception {
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("https://example.com/")));
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("file:///tmp/test.html")));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL("http://example.com/")));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(UrlUtils.URL_ABOUT_BLANK));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isPotentiallyTrustworthyLocalhost() throws Exception {
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("http://localhost:8080/")));
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("http://LocalHost/")));
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("http://localhost./")));
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("http://app.localhost/")));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL("http://localhost.example.com/")));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL("http://notlocalhost/")));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isPotentiallyTrustworthyLoopback() throws Exception {
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("http://127.0.0.1:8080/")));
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("http://127.1.2.3/")));
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("http://[::1]:8080/")));
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL("http://[0:0:0:0:0:0:0:1]/")));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL("http://128.0.0.1/")));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL("http://[::2]/")));
    }

    /**
     * A host name starting with '127.' is not a loopback address.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void isPotentiallyTrustworthyHostLikeLoopback() throws Exception {
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL("http://127.example.com/")));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL("http://127.0.0.1.example.com/")));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL("http://127.0.0.256/")));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isPotentiallyTrustworthyWebSocket() throws Exception {
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL(null, "wss://example.com/", new AnyHandler())));
        assertTrue(UrlUtils.isPotentiallyTrustworthy(new URL(null, "ws://localhost/", new AnyHandler())));
        assertFalse(UrlUtils.isPotentiallyTrustworthy(new URL(null, "ws://example.com/", new AnyHandler())));
    }

    /**
     * Test for {@link UrlUtils#isLocalhostOrLoopback(String)}.
     */
    @Test
    public void isLocalhostOrLoopback() {
        assertTrue(UrlUtils.isLocalhostOrLoopback("localhost"));
        assertTrue(UrlUtils.isLocalhostOrLoopback("127.0.0.1"));
        assertTrue(UrlUtils.isLocalhostOrLoopback("::1"));
        assertTrue(UrlUtils.isLocalhostOrLoopback("[::1]"));
        assertFalse(UrlUtils.isLocalhostOrLoopback(null));
        assertFalse(UrlUtils.isLocalhostOrLoopback(""));
        assertFalse(UrlUtils.isLocalhostOrLoopback("example.com"));
        assertFalse(UrlUtils.isLocalhostOrLoopback("127.0.0"));
    }

    /**
     * The protocol and the host are compared case-insensitive (and not by identity).
     *
     * @throws Exception if the test fails
     */
    @Test
    public void sameFileIgnoreCase() throws Exception {
        assertTrue(UrlUtils.sameFile(new URL("http://localhost/bug.html"), new URL("HTTP://LocalHost/bug.html")));
        assertTrue(UrlUtils.sameFile(new URL("http://localhost/bug.html"),
                new URL(new String("http"), new String("localhost"), "/bug.html")));
        assertFalse(UrlUtils.sameFile(new URL("http://localhost/bug.html"), new URL("https://localhost/bug.html")));
        assertFalse(UrlUtils.sameFile(new URL("http://localhost/bug.html"), new URL("http://127.0.0.1/bug.html")));
    }

    /**
     * Test for {@link UrlUtils#decode(String)}.
     */
    @Test
    public void decode() {
        assertEquals("", UrlUtils.decode(""));
        assertEquals("abc", UrlUtils.decode("abc"));
        assertEquals("a b c", UrlUtils.decode("a+b%20c"));
        assertEquals("1+2", UrlUtils.decode("1%2B2"));
        assertEquals("A", UrlUtils.decode("%41"));
        assertEquals("//", UrlUtils.decode("%2f%2F"));
        assertEquals("\u00E4\u20AC\uD83D\uDE00", UrlUtils.decode("%C3%A4%E2%82%AC%F0%9F%98%80"));

        // decoded only once
        assertEquals("%41", UrlUtils.decode("%2541"));
    }

    /**
     * A '%' that is not followed by two hex digits is kept.
     */
    @Test
    public void decodePercentWithoutHexDigits() {
        assertEquals("%", UrlUtils.decode("%"));
        assertEquals("%%", UrlUtils.decode("%%"));
        assertEquals("100%", UrlUtils.decode("100%"));
        assertEquals("%4", UrlUtils.decode("%4"));
        assertEquals("%zz", UrlUtils.decode("%zz"));
        assertEquals("%4z", UrlUtils.decode("%4z"));
        assertEquals("%z4", UrlUtils.decode("%z4"));
        assertEquals("50%off", UrlUtils.decode("50%off"));

        // the chars after the '%' are still processed
        assertEquals("%A", UrlUtils.decode("%%41"));
        assertEquals("%4A", UrlUtils.decode("%4%41"));
        assertEquals("% 1", UrlUtils.decode("%+1"));
        assertEquals("%\u00E4", UrlUtils.decode("%\u00E4"));

        // only ASCII digits are hex digits
        assertEquals("%\uFF14\uFF11", UrlUtils.decode("%\uFF14\uFF11"));
    }

    /**
     * Not encoded chars outside of ASCII are kept.
     */
    @Test
    public void decodeNonAscii() {
        assertEquals("\u00E4\u20AC", UrlUtils.decode("\u00E4\u20AC"));
        assertEquals("\uD83D\uDE00", UrlUtils.decode("\uD83D\uDE00"));
        assertEquals("\u00E4 \u00E4", UrlUtils.decode("\u00E4+%C3%A4"));
    }

    /**
     * Bytes that are not valid UTF-8 are replaced by U+FFFD.
     */
    @Test
    public void decodeInvalidUtf8() {
        assertEquals("\uFFFD", UrlUtils.decode("%FF"));
        assertEquals("\uFFFDx", UrlUtils.decode("%C3x"));
    }

    /**
     * Unpaired surrogates are replaced by U+FFFD (and not by '?').
     */
    @Test
    public void decodeUnpairedSurrogates() {
        assertEquals("\uFFFD", UrlUtils.decode("\uD800"));
        assertEquals("\uFFFD", UrlUtils.decode("\uDC00"));
        assertEquals("x\uFFFDy", UrlUtils.decode("x\uD800y"));
        assertEquals("\uFFFDA", UrlUtils.decode("\uD800%41"));

        // wrong order
        assertEquals("\uFFFD\uFFFD", UrlUtils.decode("\uDE00\uD83D"));
    }

    /**
     * Test for {@link UrlUtils#encodeQueryPart(String)}.
     */
    @Test
    public void encodeQueryPart() {
        assertEquals("", UrlUtils.encodeQueryPart(null));
        assertEquals("", UrlUtils.encodeQueryPart(""));
        assertEquals("a+b%2B%25", UrlUtils.encodeQueryPart("a b+%"));
        assertEquals("%C3%A4%F0%9F%98%80", UrlUtils.encodeQueryPart("\u00E4\uD83D\uDE00"));
        assertEquals("x%EF%BF%BDy", UrlUtils.encodeQueryPart("x\uD800y"));
        assertEquals("%EF%BF%BD%EF%BF%BD", UrlUtils.encodeQueryPart("\uDE00\uD83D"));
    }

    /**
     * Test for {@link UrlUtils#decodeUrl(byte[])}.
     */
    @Test
    public void decodeUrl() {
        assertNull(UrlUtils.decodeUrl(null));
        assertArrayEquals(new byte[0], UrlUtils.decodeUrl(new byte[0]));
        assertArrayEquals(new byte[] {0, 127, (byte) 128, (byte) 255},
                UrlUtils.decodeUrl("%00%7F%80%fF".getBytes(US_ASCII)));
        assertArrayEquals("a b%".getBytes(US_ASCII), UrlUtils.decodeUrl("a+b%".getBytes(US_ASCII)));
        assertArrayEquals("%zz%4".getBytes(US_ASCII), UrlUtils.decodeUrl("%zz%4".getBytes(US_ASCII)));
        assertArrayEquals("\u00E4".getBytes(UTF_8), UrlUtils.decodeUrl("\u00E4".getBytes(UTF_8)));
    }

    /**
     * Test for {@link UrlUtils#decodeDataUrl(byte[], boolean)}.
     */
    @Test
    public void decodeDataUrl() {
        assertNull(UrlUtils.decodeDataUrl(null, false));
        assertDecodeDataUrl("", "", false);

        // in contrast to decodeUrl() the '+' is kept
        assertDecodeDataUrl("a+b c", "a+b%20c", false);

        assertDecodeDataUrl("a \t\r\n\fb", "a %09%0D%0A%0Cb", false);
        assertDecodeDataUrl("ab", "a %09%0D%0A%0C%20b", true);

        assertDecodeDataUrl("%", "%", false);
        assertDecodeDataUrl("100%", "100%", false);
        assertDecodeDataUrl("%zz%4%A", "%zz%4%%41", false);
        assertDecodeDataUrl("%4", "% 4", true);
    }

    private static void assertDecodeDataUrl(final String expected, final String input, final boolean removeWhitespace) {
        assertEquals(expected,
                new String(UrlUtils.decodeDataUrl(input.getBytes(US_ASCII), removeWhitespace), US_ASCII));
    }

    /**
     * Test for {@link UrlUtils#encodeHash(String)}.
     */
    @Test
    public void encodeHash() {
        assertEquals(null, UrlUtils.encodeHash(null));
        assertEquals("", UrlUtils.encodeHash(""));
        assertEquals("a%20b", UrlUtils.encodeHash("a b"));
        assertEquals("!%22#$%&'()*+,-./:;%3C=%3E?@[\\]^_%60{|}~",
                UrlUtils.encodeHash("!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~"));
        assertEquals("%00%1F%7F", UrlUtils.encodeHash("\u0000\u001F\u007F"));
        assertEquals("abc", UrlUtils.encodeHash("a\tb\r\nc"));
        assertEquals("%C2%80%C3%A4%E2%82%AC%F0%9F%98%80", UrlUtils.encodeHash("\u0080\u00E4\u20AC\uD83D\uDE00"));

        // '%' is never changed
        assertEquals("100%", UrlUtils.encodeHash("100%"));
        assertEquals("%41%zz%20", UrlUtils.encodeHash("%41%zz%20"));

        // unpaired surrogates
        assertEquals("x%EF%BF%BDy", UrlUtils.encodeHash("x\uD800y"));
        assertEquals("%EF%BF%BD%EF%BF%BD", UrlUtils.encodeHash("\uDE00\uD83D"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void encodeUrlAnchor() throws Exception {
        assertEquals("http://localhost/a%?b%#c%",
                UrlUtils.encodeUrl(new URL("http://localhost/a%?b%#c%"), ISO_8859_1).toExternalForm());
        assertEquals("http://localhost/##a#%20[b]",
                UrlUtils.encodeUrl(new URL("http://localhost/##a# [b]"), ISO_8859_1).toExternalForm());
        assertEquals("http://localhost/#",
                UrlUtils.encodeUrl(new URL("http://localhost/#"), ISO_8859_1).toExternalForm());
    }

    /**
     * Test for {@link UrlUtils#parseAbsoluteUrl(String)}.
     * @throws Exception if the test fails
     */
    @Test
    public void parseAbsoluteUrl() throws Exception {
        assertEquals("http://a.org/", UrlUtils.parseAbsoluteUrl("HTTP://A.org").toExternalForm());
        assertEquals("http://u:p@a.org/b?c#d",
                UrlUtils.parseAbsoluteUrl(" http:\\\\u:p@a.org:80\\b?c#d ").toExternalForm());
        assertEquals("https://127.0.0.1:80/", UrlUtils.parseAbsoluteUrl("https://0x7f.1:80/").toExternalForm());
        assertEquals("http://a.org/c%20d", UrlUtils.parseAbsoluteUrl("http://a.org/b/../c d").toExternalForm());
        assertEquals("http://[::1]:81/", UrlUtils.parseAbsoluteUrl("http://[::1]:81").toExternalForm());
        assertEquals("mailto:A b", UrlUtils.parseAbsoluteUrl("mailto:A b").toExternalForm());
    }

    /**
     * Test for {@link UrlUtils#parseAbsoluteUrl(String)} with invalid urls.
     * @throws Exception if the test fails
     */
    @Test
    public void parseAbsoluteUrlInvalid() throws Exception {
        for (final String url : new String[] {"", "a", "/a", "//a.org/", "http:", "http://", "http://u@/",
                "http://a b/", "http://a.org:x/", "http://a.org:65536/", "http://256.256/", "http://[::1",
                "http://[x]/", "file://a^b/"}) {
            assertThrows(MalformedURLException.class, () -> UrlUtils.parseAbsoluteUrl(url), url);
        }
    }

    /**
     * Test for {@link UrlUtils#parseUrl(String, String)}.
     * @throws Exception if the test fails
     */
    @Test
    public void parseUrl() throws Exception {
        assertEquals("http://a.org/c", UrlUtils.parseUrl("c", "http://A.org/b").toExternalForm());
        assertEquals("http://a.org/b?c", UrlUtils.parseUrl("", "http://a.org/b?c#d").toExternalForm());
        assertEquals("http://a.org/x/c", UrlUtils.parseUrl("http:c", "http://a.org/x/b").toExternalForm());
        assertThrows(MalformedURLException.class, () -> UrlUtils.parseUrl("b", "mailto:a"));
        assertThrows(MalformedURLException.class, () -> UrlUtils.parseUrl("http://a.org", "b"));
    }

    /**
     * Test for {@link UrlUtils#toURI(URL, String)}; an URI does not support invalid escape sequences.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void toURIPercent() throws Exception {
        assertEquals("http://localhost/a%25",
                UrlUtils.toURI(new URL("http://localhost/a%"), null).toString());
        assertEquals("http://localhost/a%25zz%252",
                UrlUtils.toURI(new URL("http://localhost/a%zz%2"), null).toString());
        assertEquals("http://localhost/%25%25%2541",
                UrlUtils.toURI(new URL("http://localhost/%%%2541"), null).toString());
        assertEquals("http://localhost/a%41?b%25",
                UrlUtils.toURI(new URL("http://localhost/a%41?ignored"), "b%").toString());
        assertEquals("http://localhost/?%25%25x%25%25",
                UrlUtils.toURI(new URL("http://localhost"), "%%x%%").toString());
    }

    /**
     * Test for {@link UrlUtils#encodeUrl(URL, java.nio.charset.Charset)}; the chars of the path.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void encodeUrlPath() throws Exception {
        assertEquals("http://localhost/!%22$&'()*+,-.:;%3C=%3E@[%5C]%5E_%60%7B%7C%7D~",
                UrlUtils.encodeUrl(new URL("http://localhost/!\"$&'()*+,-.:;<=>@[\\]^_`{|}~"), ISO_8859_1)
                    .toExternalForm());
        assertEquals("http://localhost/%C3%A4%20x",
                UrlUtils.encodeUrl(new URL("http://localhost/\u00E4 x"), ISO_8859_1).toExternalForm());
    }

    /**
     * Test for {@link UrlUtils#encodeUrl(URL, java.nio.charset.Charset)}; the chars of the query.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void encodeUrlQuery() throws Exception {
        assertEquals("http://localhost/?!%22$&%27()*+,-./:;%3C=%3E?@[\\]^_`{|}~",
                UrlUtils.encodeUrl(new URL("http://localhost/?!\"$&'()*+,-./:;<=>?@[\\]^_`{|}~"), ISO_8859_1)
                    .toExternalForm());
        assertEquals("http://localhost/?%E4%20x",
                UrlUtils.encodeUrl(new URL("http://localhost/?\u00E4 x"), ISO_8859_1).toExternalForm());
    }

    /**
     * Test for {@link UrlUtils#toURI(URL, String)}; an URI does not support some special chars.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void toURISpecialChars() throws Exception {
        assertEquals("http://localhost/a%5B1%5D%7C%5B",
                UrlUtils.toURI(new URL("http://localhost/a[1]|%5B"), null).toString());
        assertEquals("http://localhost/?a%5B1%5D=%7B%7D%7C%5E%60%5C%5B",
                UrlUtils.toURI(new URL("http://localhost"), "a[1]={}|^`\\%5B").toString());
    }

    /**
     * Test for {@link UrlUtils#encodeUrl(URL, java.nio.charset.Charset, BrowserVersion)}.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void encodeUrlBrowserVersion() throws Exception {
        final URL url = new URL("http://localhost/a|b c?d|e#f|g");
        assertEquals("http://localhost/a%7Cb%20c?d|e#f|g",
                UrlUtils.encodeUrl(url, ISO_8859_1).toExternalForm());
        assertEquals("http://localhost/a%7Cb%20c?d|e#f|g",
                UrlUtils.encodeUrl(url, ISO_8859_1, BrowserVersion.CHROME).toExternalForm());
        assertEquals("http://localhost/a|b%20c?d|e#f|g",
                UrlUtils.encodeUrl(url, ISO_8859_1, BrowserVersion.FIREFOX).toExternalForm());
    }

    /**
     * Test for {@link UrlUtils#encodePipeInPath(URL, BrowserVersion)}.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void encodePipeInPath() throws Exception {
        final URL url = new URL("http://localhost/a|b?d|e#f|g");
        assertEquals("http://localhost/a%7Cb?d|e#f|g",
                UrlUtils.encodePipeInPath(url, BrowserVersion.CHROME).toExternalForm());
        assertSame(url, UrlUtils.encodePipeInPath(url, BrowserVersion.FIREFOX));

        final URL noPath = new URL("http://localhost?d|e");
        assertSame(noPath, UrlUtils.encodePipeInPath(noPath, BrowserVersion.CHROME));
        final URL opaque = UrlUtils.toUrlUnsafe("mailto:a|b");
        assertSame(opaque, UrlUtils.encodePipeInPath(opaque, BrowserVersion.CHROME));
    }
}
