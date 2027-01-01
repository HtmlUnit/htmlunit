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

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.TreeMap;

import org.htmlunit.WebRequest.CacheMode;
import org.htmlunit.http.Cookie;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CachingResponseHandler}. The content of the responses is the number of the request.
 *
 * @author Ronald Brill
 */
public class CachingResponseHandlerTest extends SimpleWebTestCase {

    private long now_ = 1_800_000_000_000L;
    private Cache cache_;
    private WebClient client_;

    /** The next responses; without one there is a 200 without headers. */
    private final Deque<WebResponseData> responses_ = new ArrayDeque<>();
    private final List<String> requests_ = new ArrayList<>();
    private int count_;

    /**
     * Creates the client with a connection recording the requests.
     */
    @BeforeEach
    public void createClient() {
        cache_ = new Cache() {
            @Override
            protected long getCurrentTimestamp() {
                return now_;
            }
        };

        client_ = new WebClient(getBrowserVersion());
        client_.setCache(cache_);
        client_.setWebConnection(new WebConnection() {
            @Override
            public WebResponse getResponse(final WebRequest request) {
                requests_.add(describe(request));
                WebResponseData data = responses_.poll();
                if (data == null) {
                    data = new WebResponseData(content(count_ + 1), 200, "", new ArrayList<>());
                }
                count_++;
                return new WebResponse(data, request, 0);
            }

            @Override
            public void close() {
                // nothing to do
            }
        });
    }

    /**
     * Closes the client.
     */
    @AfterEach
    public void closeClient() {
        client_.close();
    }

    private static byte[] content(final int number) {
        return Integer.toString(number).getBytes(StandardCharsets.UTF_8);
    }

    private static String describe(final WebRequest request) {
        final StringBuilder sb = new StringBuilder(request.getHttpMethod().name());
        new TreeMap<>(request.getAdditionalHeaders()).forEach((name, value) -> {
            switch (name) {
                case HttpHeader.IF_MODIFIED_SINCE -> sb.append(' ').append(name);
                case HttpHeader.IF_NONE_MATCH, HttpHeader.CACHE_CONTROL, HttpHeader.PRAGMA
                        -> sb.append(' ').append(name).append('=').append(value);
                default -> { }
            }
        });
        return sb.toString();
    }

    private void respond(final String... namesAndValues) {
        respond(200, namesAndValues);
    }

    private void respond(final int status, final String... namesAndValues) {
        final List<NameValuePair> headers = new ArrayList<>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            headers.add(new NameValuePair(namesAndValues[i], namesAndValues[i + 1]));
        }
        final byte[] content = content(count_ + responses_.size() + 1);
        responses_.add(new WebResponseData(content, status, "", headers));
    }

    private static WebRequest get() {
        return new WebRequest(URL_FIRST);
    }

    private static WebRequest get(final String headerName, final String headerValue) {
        final WebRequest request = get();
        request.setAdditionalHeader(headerName, headerValue);
        return request;
    }

    private static WebRequest get(final CacheMode mode) {
        final WebRequest request = get();
        request.setCacheMode(mode);
        return request;
    }

    private String load(final WebRequest request) throws IOException {
        return client_.loadWebResponse(request).getContentAsString();
    }

    private void assertRequests(final String... expected) {
        assertEquals(String.join("\n", expected), String.join("\n", requests_));
    }

    /**
     * A fresh response is used without a request.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void fresh() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("1", load(get()));
        assertRequests("GET");
    }

    /**
     * Nothing is stored without headers.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void notCacheable() throws Exception {
        assertEquals("1", load(get()));
        assertEquals("2", load(get()));
        assertRequests("GET", "GET");
        assertEquals(0, cache_.getSize());
    }

    /**
     * The fragment is not part of the key.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void fragment() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(new WebRequest(new URL(URL_FIRST, "a#one"))));
        final WebResponse response = client_.loadWebResponse(new WebRequest(new URL(URL_FIRST, "a#two")));
        assertEquals("1", response.getContentAsString());
        assertEquals(new URL(URL_FIRST, "a#two"), response.getWebRequest().getUrl());
        assertRequests("GET");
    }

    /**
     * A stale response is used if the server says it is not modified.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void staleIsValidated() throws Exception {
        respond("Cache-Control", "max-age=600", "ETag", "a", "Last-Modified", "Sun, 15 Jul 2007 20:46:27 GMT");
        respond(304);

        assertEquals("1", load(get()));
        now_ += 601_000;
        assertEquals("1", load(get()));
        assertRequests("GET", "GET If-Modified-Since If-None-Match=a");
    }

    /**
     * The lifetime starts again.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void validatedIsFreshAgain() throws Exception {
        respond("Cache-Control", "max-age=600", "ETag", "a");
        respond(304);

        assertEquals("1", load(get()));
        now_ += 601_000;
        assertEquals("1", load(get()));
        now_ += 599_000;
        assertEquals("1", load(get()));
        assertRequests("GET", "GET If-None-Match=a");
    }

    /**
     * The headers of the 304 are used from now on.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void validatedUpdatesHeaders() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a", "X-Test", "one");
        respond(304, "Cache-Control", "max-age=600", "X-Test", "two");

        client_.loadWebResponse(get());
        WebResponse response = client_.loadWebResponse(get());
        assertEquals(200, response.getStatusCode());
        assertEquals("two", response.getResponseHeaderValue("X-Test"));

        response = client_.loadWebResponse(get());
        assertEquals("two", response.getResponseHeaderValue("X-Test"));
        assertEquals("a", response.getResponseHeaderValue("ETag"));
        assertEquals("1", response.getContentAsString());
        assertRequests("GET", "GET If-None-Match=a");
    }

    /**
     * The content is still there.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void validatedManyTimes() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a");
        respond(304);
        respond(304);
        respond(304);

        for (int i = 0; i < 4; i++) {
            assertEquals("1", load(get()));
        }
        assertRequests("GET", "GET If-None-Match=a", "GET If-None-Match=a", "GET If-None-Match=a");
    }

    /**
     * A response already in use is not changed by the validation.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void validatedOldResponseUnchanged() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a", "X-Test", "one");
        respond(304, "X-Test", "two");

        final WebResponse first = client_.loadWebResponse(get());
        client_.loadWebResponse(get());
        assertEquals("one", first.getResponseHeaderValue("X-Test"));
    }

    /**
     * The new content replaces the stored one.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void changedContent() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a");
        respond("Cache-Control", "no-cache", "ETag", "b");
        respond(304);

        assertEquals("1", load(get()));
        assertEquals("2", load(get()));
        assertEquals("2", load(get()));
        assertRequests("GET", "GET If-None-Match=a", "GET If-None-Match=b");
    }

    /**
     * The stored content is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void changedContentNotCacheable() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a");
        respond("Cache-Control", "no-store");

        assertEquals("1", load(get()));
        assertEquals("2", load(get()));
        assertEquals("3", load(get()));
        assertRequests("GET", "GET If-None-Match=a", "GET");
    }

    /**
     * An error of the server is not hidden.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void validationServerError() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a");
        respond(500);

        assertEquals("1", load(get()));
        final WebResponse response = client_.loadWebResponse(get());
        assertEquals(500, response.getStatusCode());
        assertEquals("2", response.getContentAsString());
    }

    /**
     * The request can be used again.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void validationDoesNotChangeTheRequest() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a");
        respond(304);
        respond("Cache-Control", "no-cache", "ETag", "b");
        respond(304);

        final WebRequest request = get();
        assertEquals("1", load(request));
        assertEquals("1", load(request));
        final WebResponse response = client_.loadWebResponse(request);
        assertEquals("3", response.getContentAsString());
        assertSame(request, response.getWebRequest());
        assertNull(request.getAdditionalHeader(HttpHeader.IF_NONE_MATCH));
        assertEquals("3", load(request));
    }

    /**
     * There is nothing to validate the response.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void staleWithoutValidator() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        now_ += 601_000;
        assertEquals("2", load(get()));
        assertRequests("GET", "GET");
    }

    /**
     * The content is maybe changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void invalidatedByPost() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(new WebRequest(URL_FIRST, HttpMethod.POST)));
        assertEquals("3", load(get()));
        assertRequests("GET", "POST", "GET");
    }

    /**
     * The content is maybe changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void invalidatedByPut() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(new WebRequest(URL_FIRST, HttpMethod.PUT)));
        assertEquals("3", load(get()));
        assertRequests("GET", "PUT", "GET");
    }

    /**
     * The content is maybe changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void invalidatedByDelete() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(new WebRequest(URL_FIRST, HttpMethod.DELETE)));
        assertEquals("3", load(get()));
        assertRequests("GET", "DELETE", "GET");
    }

    /**
     * The content is maybe changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void invalidatedByPatch() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(new WebRequest(URL_FIRST, HttpMethod.PATCH)));
        assertEquals("3", load(get()));
        assertRequests("GET", "PATCH", "GET");
    }

    /**
     * The content is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void notInvalidatedByHead() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        load(new WebRequest(URL_FIRST, HttpMethod.HEAD));
        assertEquals("1", load(get()));
        assertRequests("GET", "HEAD");
    }

    /**
     * The content is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void notInvalidatedByOptions() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        load(new WebRequest(URL_FIRST, HttpMethod.OPTIONS));
        assertEquals("1", load(get()));
        assertRequests("GET", "OPTIONS");
    }

    /**
     * The content is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void notInvalidatedByFailedPost() throws Exception {
        respond("Cache-Control", "max-age=600");
        respond(400);

        assertEquals("1", load(get()));
        assertEquals("2", load(new WebRequest(URL_FIRST, HttpMethod.POST)));
        assertEquals("1", load(get()));
        assertRequests("GET", "POST");
    }

    /**
     * Only the response of a GET request is stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void postIsNotCached() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(new WebRequest(URL_FIRST, HttpMethod.POST)));
        assertEquals("2", load(get()));
    }

    /**
     * The value of the header is the same.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void varySameValue() throws Exception {
        respond("Cache-Control", "max-age=600", "Vary", "X-Test");

        assertEquals("1", load(get("X-Test", "one")));
        assertEquals("1", load(get("x-test", "one")));
        assertRequests("GET");
    }

    /**
     * The value of the header is different.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void varyOtherValue() throws Exception {
        respond("Cache-Control", "max-age=600", "Vary", "Accept, X-Test");

        assertEquals("1", load(get("X-Test", "one")));
        assertEquals("2", load(get("X-Test", "two")));
        assertRequests("GET", "GET");
    }

    /**
     * The second request does not have the header.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void varyMissingValue() throws Exception {
        respond("Cache-Control", "max-age=600", "Vary", "X-Test");

        assertEquals("1", load(get("X-Test", "one")));
        assertEquals("2", load(get()));
    }

    /**
     * The server decides that the content is the same.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void varyOtherValueValidated() throws Exception {
        respond("Cache-Control", "max-age=600", "Vary", "X-Test", "ETag", "a");
        respond(304);

        assertEquals("1", load(get("X-Test", "one")));
        assertEquals("1", load(get("X-Test", "two")));
        assertEquals("1", load(get("X-Test", "two")));
        assertRequests("GET", "GET If-None-Match=a");
    }

    /**
     * This never matches.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void varyStar() throws Exception {
        respond("Cache-Control", "max-age=600", "Vary", "*");

        assertEquals("1", load(get()));
        assertEquals("2", load(get()));
    }

    /**
     * The cookie is added by the connection.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void varyCookie() throws Exception {
        respond("Cache-Control", "max-age=600", "Vary", "Cookie");

        client_.getCookieManager().addCookie(new Cookie(URL_FIRST.getHost(), "user", "a"));
        assertEquals("1", load(get()));
        assertEquals("1", load(get()));
        client_.getCookieManager().addCookie(new Cookie(URL_FIRST.getHost(), "user", "b"));
        assertEquals("2", load(get()));
    }

    /**
     * The header of the request is respected; the response is stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requestNoCache() throws Exception {
        respond("Cache-Control", "max-age=600");
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(get("Cache-Control", "no-cache")));
        assertEquals("2", load(get()));
        assertRequests("GET", "GET Cache-Control=no-cache");
    }

    /**
     * The header of the request is respected.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requestPragmaNoCache() throws Exception {
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(get("Pragma", "no-cache")));
    }

    /**
     * The header of the request is respected; the response is validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requestMaxAgeZero() throws Exception {
        respond("Cache-Control", "max-age=600", "ETag", "a");
        respond(304);

        assertEquals("1", load(get()));
        assertEquals("1", load(get("Cache-Control", "max-age=0")));
        assertRequests("GET", "GET Cache-Control=max-age=0 If-None-Match=a");
    }

    /**
     * The caller does the validation and gets the 304.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requestIfNoneMatch() throws Exception {
        respond("Cache-Control", "max-age=600", "ETag", "a");
        respond(304);

        assertEquals("1", load(get()));
        assertEquals(304, client_.loadWebResponse(get("If-None-Match", "a")).getStatusCode());
        assertEquals("1", load(get()));
        assertRequests("GET", "GET If-None-Match=a");
    }

    /**
     * A part of the content is not the content.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requestRange() throws Exception {
        respond(206, "Cache-Control", "max-age=600");

        assertEquals("1", load(get("Range", "bytes=0-1")));
        assertEquals("2", load(get()));
    }

    /**
     * The caller gets the requested part.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void requestRangeCached() throws Exception {
        respond("Cache-Control", "max-age=600");
        respond(206, "Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(get("Range", "bytes=0-1")));
        assertEquals("1", load(get()));
    }

    /**
     * No lookup, and the response is not stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void modeNoStore() throws Exception {
        respond("Cache-Control", "max-age=600");
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(get(CacheMode.NO_STORE)));
        assertEquals("1", load(get()));
        assertRequests("GET", "GET Cache-Control=no-cache Pragma=no-cache");
    }

    /**
     * No lookup, but the response is stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void modeReload() throws Exception {
        respond("Cache-Control", "max-age=600", "ETag", "a");
        respond("Cache-Control", "max-age=600");

        assertEquals("1", load(get()));
        assertEquals("2", load(get(CacheMode.RELOAD)));
        assertEquals("2", load(get()));
        assertRequests("GET", "GET Cache-Control=no-cache Pragma=no-cache");
    }

    /**
     * Always validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void modeNoCache() throws Exception {
        respond("Cache-Control", "max-age=600", "ETag", "a");
        respond(304);

        assertEquals("1", load(get()));
        assertEquals("1", load(get(CacheMode.NO_CACHE)));
        assertRequests("GET", "GET Cache-Control=max-age=0 If-None-Match=a");
    }

    /**
     * A stale response is used.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void modeForceCache() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a");

        assertEquals("1", load(get()));
        assertEquals("1", load(get(CacheMode.FORCE_CACHE)));
        assertRequests("GET");
    }

    /**
     * The response is requested.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void modeForceCacheNothingStored() throws Exception {
        assertEquals("1", load(get(CacheMode.FORCE_CACHE)));
        assertRequests("GET");
    }

    /**
     * A stale response is used.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void modeOnlyIfCached() throws Exception {
        respond("Cache-Control", "no-cache", "ETag", "a");

        assertEquals("1", load(get()));
        assertEquals("1", load(get(CacheMode.ONLY_IF_CACHED)));
        assertRequests("GET");
    }

    /**
     * This is an error.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void modeOnlyIfCachedNothingStored() throws Exception {
        Assertions.assertThrows(IOException.class, () -> load(get(CacheMode.ONLY_IF_CACHED)));
        assertRequests();
    }

    /**
     * The redirect itself is stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void permanentRedirect() throws Exception {
        respond(301, "Location", URL_SECOND.toExternalForm());

        assertEquals("2", load(get()));
        assertEquals("3", load(get()));
        assertRequests("GET", "GET", "GET");
    }

    /**
     * The redirect is requested every time, only the target is stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void temporaryRedirect() throws Exception {
        respond(302, "Location", URL_SECOND.toExternalForm());
        respond("Cache-Control", "max-age=600");
        respond(302, "Location", URL_THIRD.toExternalForm());

        assertEquals("2", load(get()));
        assertEquals("4", load(get()));
        assertRequests("GET", "GET", "GET", "GET");
    }

    /**
     * The redirect itself is stored.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void temporaryRedirectWithLifetime() throws Exception {
        respond(302, "Location", URL_SECOND.toExternalForm(), "Cache-Control", "max-age=600");
        respond("Cache-Control", "max-age=600");

        assertEquals("2", load(get()));
        final WebResponse response = client_.loadWebResponse(get());
        assertEquals("2", response.getContentAsString());
        assertEquals(URL_SECOND, response.getWebRequest().getUrl());
        assertRequests("GET", "GET");
    }

    /**
     * A subclass of the cache with an own storage.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void customCache() throws Exception {
        final WebResponse stored = new StringWebResponse("stored", URL_FIRST);
        client_.setCache(new Cache() {
            @Override
            public WebResponse getCachedResponse(final WebRequest request) {
                return stored;
            }
        });

        assertEquals("stored", load(get()));
        assertRequests();
    }
}
