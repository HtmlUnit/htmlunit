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
package org.htmlunit;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.htmlunit.http.HttpUtils;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HttpCacheRules}.
 *
 * @author Ronald Brill
 */
public class HttpCacheRulesTest extends SimpleWebTestCase {

    /** Without milliseconds because the dates of the headers do not have them. */
    private static final long NOW = 1_800_000_000_000L;

    /**
     * Nothing is known about the lifetime.
     */
    @Test
    public void noHeaders() {
        final WebResponse response = response(200);
        assertFalse(isFresh(response, 0));
        assertFalse(isStorable(response));
    }

    /**
     * The response is fresh for the given number of seconds.
     */
    @Test
    public void maxAge() {
        final WebResponse response = response(200, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isFresh(response, 0));
        assertTrue(isFresh(response, 599));
        assertFalse(isFresh(response, 600));
        assertTrue(isStorable(response));
    }

    /**
     * Always stale, and there is nothing to validate it.
     */
    @Test
    public void maxAgeZero() {
        final WebResponse response = response(200, HttpHeader.CACHE_CONTROL, "max-age=0");
        assertFalse(isFresh(response, 0));
        assertFalse(isStorable(response));
    }

    /**
     * Always stale, but the server is able to validate it.
     */
    @Test
    public void maxAgeZeroWithETag() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "max-age=0",
                HttpHeader.ETAG, "\"a\"");
        assertFalse(isFresh(response, 0));
        assertTrue(isStorable(response));
    }

    /**
     * An invalid value is stale (RFC 9111 4.2.1).
     */
    @Test
    public void maxAgeInvalid() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "max-age=abc",
                HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isFresh(response, 0));
    }

    /**
     * The value is limited.
     */
    @Test
    public void maxAgeTooLarge() {
        final WebResponse response = response(200, HttpHeader.CACHE_CONTROL, "max-age=99999999999999999999");
        assertTrue(isFresh(response, 600));
    }

    /**
     * {@code max-age} is more important than {@code Expires}.
     */
    @Test
    public void maxAgeOverrulesExpires() {
        final WebResponse response = response(200,
                HttpHeader.EXPIRES, date(3600),
                HttpHeader.CACHE_CONTROL, "max-age=20");
        assertTrue(isFresh(response, 10));
        assertFalse(isFresh(response, 20));
    }

    /**
     * {@code max-age} is more important than {@code Expires}.
     */
    @Test
    public void maxAgeOverrulesExpiresInThePast() {
        final WebResponse response = response(200,
                HttpHeader.EXPIRES, date(-3600),
                HttpHeader.CACHE_CONTROL, "max-age=20");
        assertTrue(isFresh(response, 10));
    }

    /**
     * {@code s-maxage} is only for shared caches.
     */
    @Test
    public void sMaxageIsIgnored() {
        final WebResponse response = response(200, HttpHeader.CACHE_CONTROL, "s-maxage=600");
        assertFalse(isFresh(response, 0));
        assertFalse(isStorable(response));
    }

    /**
     * {@code s-maxage} is only for shared caches.
     */
    @Test
    public void sMaxageDoesNotOverruleMaxAge() {
        final WebResponse response = response(200, HttpHeader.CACHE_CONTROL, "max-age=600, s-maxage=1");
        assertTrue(isFresh(response, 10));
    }

    /**
     * This is a private cache.
     */
    @Test
    public void privateMaxAge() {
        final WebResponse response = response(200, HttpHeader.CACHE_CONTROL, "private, max-age=600");
        assertTrue(isFresh(response, 10));
        assertTrue(isStorable(response));
    }

    /**
     * Not stored, also if there is a lifetime.
     */
    @Test
    public void noStore() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "no-store, max-age=600",
                HttpHeader.ETAG, "\"a\"");
        assertFalse(isStorable(response));
    }

    /**
     * The response has to be validated every time.
     */
    @Test
    public void noCache() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "no-cache, max-age=600",
                HttpHeader.ETAG, "\"a\"");
        assertFalse(isFresh(response, 0));
        assertTrue(isStorable(response));
    }

    /**
     * All headers are used.
     */
    @Test
    public void noCacheInSecondHeader() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "max-age=600",
                HttpHeader.CACHE_CONTROL, "no-cache");
        assertFalse(isFresh(response, 0));
    }

    /**
     * All headers are used.
     */
    @Test
    public void maxAgeInSecondHeader() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "public",
                HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isFresh(response, 0));
    }

    /**
     * The browsers respect this header also in responses.
     */
    @Test
    public void pragmaNoCache() {
        final WebResponse response = response(200,
                HttpHeader.PRAGMA, "no-cache",
                HttpHeader.CACHE_CONTROL, "max-age=600");
        assertFalse(isFresh(response, 0));
    }

    /**
     * The names of the directives have to match.
     */
    @Test
    public void unknownDirectives() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "x-no-store, x-no-cache, max-age=600");
        assertTrue(isFresh(response, 0));
        assertTrue(isStorable(response));
    }

    /**
     * The names of the directives have to match.
     */
    @Test
    public void unknownMaxAgeDirective() {
        final WebResponse response = response(200, HttpHeader.CACHE_CONTROL, "x-max-age=600");
        assertFalse(isFresh(response, 0));
    }

    /**
     * The response is fresh until the given date.
     */
    @Test
    public void expires() {
        final WebResponse response = response(200, HttpHeader.EXPIRES, date(300));
        assertTrue(isFresh(response, 299));
        assertFalse(isFresh(response, 300));
    }

    /**
     * The clock of the server is maybe different.
     */
    @Test
    public void expiresIsRelativeToDate() {
        final WebResponse response = response(200, HttpHeader.DATE, date(-100), HttpHeader.EXPIRES, date(300));
        assertTrue(isFresh(response, 299));
        assertFalse(isFresh(response, 300));
    }

    /**
     * Stale, the last modification date is not used.
     */
    @Test
    public void expiresInThePast() {
        final WebResponse response = response(200,
                HttpHeader.EXPIRES, date(-10),
                HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isFresh(response, 0));
        assertTrue(isStorable(response));
    }

    /**
     * An invalid date is a date in the past.
     */
    @Test
    public void expiresZero() {
        final WebResponse response = response(200,
                HttpHeader.EXPIRES, "0",
                HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isFresh(response, 0));
    }

    /**
     * An invalid date is a date in the past.
     */
    @Test
    public void expiresMinusOne() {
        final WebResponse response = response(200,
                HttpHeader.EXPIRES, "-1",
                HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isFresh(response, 0));
    }

    /**
     * An invalid date is a date in the past.
     */
    @Test
    public void expiresInvalid() {
        final WebResponse response = response(200,
                HttpHeader.EXPIRES, "foo",
                HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isFresh(response, 0));
    }

    /**
     * Fresh for 10% of the time since the last modification.
     */
    @Test
    public void lastModified() {
        final WebResponse response = response(200, HttpHeader.LAST_MODIFIED, date(-864000));
        assertTrue(isFresh(response, 86399));
        assertFalse(isFresh(response, 86400));
        assertTrue(isStorable(response));
    }

    /**
     * Stale, but the server is able to validate it.
     */
    @Test
    public void lastModifiedInTheFuture() {
        final WebResponse response = response(200, HttpHeader.LAST_MODIFIED, date(600));
        assertFalse(isFresh(response, 0));
        assertTrue(isStorable(response));
    }

    /**
     * There is no heuristic lifetime with {@code must-revalidate}.
     */
    @Test
    public void lastModifiedMustRevalidate() {
        final WebResponse response = response(200,
                HttpHeader.LAST_MODIFIED, date(-864000),
                HttpHeader.CACHE_CONTROL, "must-revalidate");
        assertFalse(isFresh(response, 0));
        assertTrue(isStorable(response));
    }

    /**
     * Stale, but the server is able to validate it.
     */
    @Test
    public void eTag() {
        final WebResponse response = response(200, HttpHeader.ETAG, "\"a\"");
        assertFalse(isFresh(response, 0));
        assertTrue(isStorable(response));
    }

    /**
     * The response was already stored by another cache.
     */
    @Test
    public void age() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "max-age=600",
                HttpHeader.AGE, "100");
        assertTrue(isFresh(response, 499));
        assertFalse(isFresh(response, 500));
    }

    /**
     * The response was already stored by another cache.
     */
    @Test
    public void ageGreaterThanMaxAge() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "max-age=600",
                HttpHeader.AGE, "700");
        assertFalse(isFresh(response, 0));
        assertFalse(isStorable(response));
    }

    /**
     * The age is calculated from the date also.
     */
    @Test
    public void oldDate() {
        final WebResponse response = response(200,
                HttpHeader.CACHE_CONTROL, "max-age=600",
                HttpHeader.DATE, date(-100));
        assertTrue(isFresh(response, 499));
        assertFalse(isFresh(response, 500));
    }

    /**
     * The status is stored if there is an explicit lifetime.
     */
    @Test
    public void status203MaxAge() {
        final WebResponse response = response(203, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isStorable(response));
    }

    /**
     * The status has a heuristic lifetime.
     */
    @Test
    public void status203LastModified() {
        final WebResponse response = response(203, HttpHeader.LAST_MODIFIED, date(-864000));
        assertTrue(isStorable(response));
    }

    /**
     * The status is not stored if there is an explicit lifetime.
     */
    @Test
    public void status204MaxAge() {
        final WebResponse response = response(204, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertFalse(isStorable(response));
    }

    /**
     * The status does not have a heuristic lifetime.
     */
    @Test
    public void status204LastModified() {
        final WebResponse response = response(204, HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isStorable(response));
    }

    /**
     * The status is not stored if there is an explicit lifetime.
     */
    @Test
    public void status206MaxAge() {
        final WebResponse response = response(206, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertFalse(isStorable(response));
    }

    /**
     * The status does not have a heuristic lifetime.
     */
    @Test
    public void status206LastModified() {
        final WebResponse response = response(206, HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isStorable(response));
    }

    /**
     * The status is not stored if there is an explicit lifetime.
     */
    @Test
    public void status304MaxAge() {
        final WebResponse response = response(304, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertFalse(isStorable(response));
    }

    /**
     * The status does not have a heuristic lifetime.
     */
    @Test
    public void status304LastModified() {
        final WebResponse response = response(304, HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isStorable(response));
    }

    /**
     * The status is stored if there is an explicit lifetime.
     */
    @Test
    public void status404MaxAge() {
        final WebResponse response = response(404, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isStorable(response));
    }

    /**
     * The status does not have a heuristic lifetime.
     */
    @Test
    public void status404LastModified() {
        final WebResponse response = response(404, HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isStorable(response));
    }

    /**
     * The status is stored if there is an explicit lifetime.
     */
    @Test
    public void status500MaxAge() {
        final WebResponse response = response(500, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isStorable(response));
    }

    /**
     * The status does not have a heuristic lifetime.
     */
    @Test
    public void status500LastModified() {
        final WebResponse response = response(500, HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isStorable(response));
    }

    /**
     * The status is stored if there is an explicit lifetime.
     */
    @Test
    public void status503MaxAge() {
        final WebResponse response = response(503, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isStorable(response));
    }

    /**
     * The status does not have a heuristic lifetime.
     */
    @Test
    public void status503LastModified() {
        final WebResponse response = response(503, HttpHeader.LAST_MODIFIED, date(-864000));
        assertFalse(isStorable(response));
    }

    /**
     * This status is permanent.
     */
    @Test
    public void status300() {
        final WebResponse response = response(300);
        assertTrue(isFresh(response, 864000));
        assertTrue(isStorable(response));
    }

    /**
     * This status is permanent.
     */
    @Test
    public void status301() {
        final WebResponse response = response(301);
        assertTrue(isFresh(response, 864000));
        assertTrue(isStorable(response));
    }

    /**
     * This status is permanent.
     */
    @Test
    public void status308() {
        final WebResponse response = response(308);
        assertTrue(isFresh(response, 864000));
        assertTrue(isStorable(response));
    }

    /**
     * This status is permanent.
     */
    @Test
    public void status410() {
        final WebResponse response = response(410);
        assertTrue(isFresh(response, 864000));
        assertTrue(isStorable(response));
    }

    /**
     * This status is temporary.
     */
    @Test
    public void status302() {
        final WebResponse response = response(302);
        assertFalse(isStorable(response));
    }

    /**
     * A temporary redirect with an explicit lifetime.
     */
    @Test
    public void status302MaxAge() {
        final WebResponse response = response(302, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isStorable(response));
    }

    /**
     * This status is temporary.
     */
    @Test
    public void status303() {
        final WebResponse response = response(303);
        assertFalse(isStorable(response));
    }

    /**
     * A temporary redirect with an explicit lifetime.
     */
    @Test
    public void status303MaxAge() {
        final WebResponse response = response(303, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isStorable(response));
    }

    /**
     * This status is temporary.
     */
    @Test
    public void status307() {
        final WebResponse response = response(307);
        assertFalse(isStorable(response));
    }

    /**
     * A temporary redirect with an explicit lifetime.
     */
    @Test
    public void status307MaxAge() {
        final WebResponse response = response(307, HttpHeader.CACHE_CONTROL, "max-age=600");
        assertTrue(isStorable(response));
    }

    /**
     * The header is more important than the status.
     */
    @Test
    public void status301NoCache() {
        final WebResponse response = response(301, HttpHeader.CACHE_CONTROL, "no-cache");
        assertFalse(isStorable(response));
    }

    /**
     * Only a 200 and a 203 are validated.
     */
    @Test
    public void canBeValidated() {
        assertTrue(HttpCacheRules.canBeValidated(response(200, HttpHeader.ETAG, "a")));
        assertTrue(HttpCacheRules.canBeValidated(response(200, HttpHeader.LAST_MODIFIED, date(-10))));
        assertTrue(HttpCacheRules.canBeValidated(response(203, HttpHeader.ETAG, "a")));
        assertFalse(HttpCacheRules.canBeValidated(response(200)));
        assertFalse(HttpCacheRules.canBeValidated(response(404, HttpHeader.ETAG, "a")));
    }

    /**
     * Both headers are sent.
     */
    @Test
    public void addValidators() {
        final WebRequest request = new WebRequest(URL_FIRST);
        HttpCacheRules.addValidators(request,
                response(200, HttpHeader.ETAG, "a", HttpHeader.LAST_MODIFIED, date(-10)));

        assertEquals("a", request.getAdditionalHeader(HttpHeader.IF_NONE_MATCH));
        assertEquals(date(-10), request.getAdditionalHeader(HttpHeader.IF_MODIFIED_SINCE));
    }

    /**
     * Only the available validator is sent.
     */
    @Test
    public void addValidatorsOnlyLastModified() {
        final WebRequest request = new WebRequest(URL_FIRST);
        HttpCacheRules.addValidators(request, response(200, HttpHeader.LAST_MODIFIED, date(-10)));

        assertNull(request.getAdditionalHeader(HttpHeader.IF_NONE_MATCH));
        assertEquals(date(-10), request.getAdditionalHeader(HttpHeader.IF_MODIFIED_SINCE));
    }

    /**
     * The headers of the 304 response replace the stored ones.
     */
    @Test
    public void updateHeaders() {
        final WebResponse cached = response(200, "X-One", "1", "x-two", "2", "Content-Type", "text/css");
        final WebResponse notModified = response(304, "X-Two", "22", "X-Three", "3");

        assertEquals("X-One=1, Content-Type=text/css, X-Two=22, X-Three=3", updateHeaders(cached, notModified));
    }

    /**
     * The headers describing the content or the connection are not replaced.
     */
    @Test
    public void updateHeadersIgnored() {
        final WebResponse cached = response(200, "Content-Type", "text/css", "Content-Length", "17");
        final WebResponse notModified = response(304, "content-type", "text/html", "Content-Length", "0",
                "Connection", "close", "X-Content-Type-Options", "nosniff");

        assertEquals("Content-Type=text/css, Content-Length=17", updateHeaders(cached, notModified));
    }

    /**
     * A header is able to occur more than once.
     */
    @Test
    public void updateHeadersSameName() {
        final WebResponse cached = response(200, "X-One", "1", "X-One", "2", "X-Two", "a", "X-Two", "b");
        final WebResponse notModified = response(304, "X-One", "3", "X-One", "4");

        assertEquals("X-Two=a, X-Two=b, X-One=3, X-One=4", updateHeaders(cached, notModified));
    }

    private static String updateHeaders(final WebResponse cached, final WebResponse notModified) {
        return HttpCacheRules.updateHeaders(cached, notModified).stream()
                    .map(header -> header.getName() + '=' + header.getValue())
                    .collect(Collectors.joining(", "));
    }

    private static boolean isStorable(final WebResponse response) {
        return HttpCacheRules.isStorable(response, NOW);
    }

    private static boolean isFresh(final WebResponse response, final int secondsLater) {
        return HttpCacheRules.isFresh(response, NOW, NOW + secondsLater * 1000L);
    }

    private static String date(final int secondsFromNow) {
        return HttpUtils.formatDate(new Date(NOW + secondsFromNow * 1000L));
    }

    private static WebResponse response(final int status, final String... namesAndValues) {
        final List<NameValuePair> headers = new ArrayList<>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            headers.add(new NameValuePair(namesAndValues[i], namesAndValues[i + 1]));
        }
        final WebResponseData data = new WebResponseData("content".getBytes(StandardCharsets.UTF_8),
                status, "", headers);
        return new WebResponse(data, new WebRequest(URL_FIRST), 0);
    }
}
