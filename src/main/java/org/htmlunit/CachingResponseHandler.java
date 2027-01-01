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
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.htmlunit.WebRequest.CacheMode;
import org.htmlunit.http.Cookie;
import org.htmlunit.http.HttpStatus;
import org.htmlunit.util.HeaderUtils;

/**
 * Loads the response for a request from the {@link Cache} or from the {@link WebConnection}.
 * This is the only place that decides about this and the only one that puts responses into the cache:
 * <ul>
 *   <li>a stored and still fresh response is used without a request</li>
 *   <li>a stale one is validated with a conditional request (if the server has sent an {@code ETag}
 *       or {@code Last-Modified} header); it is used again if the server responds with 304</li>
 *   <li>otherwise the response of the server is used, and stored if this is allowed</li>
 * </ul>
 * Redirects are not followed here; every response of a redirect chain is handled on its own.
 *
 * @see <a href="https://fetch.spec.whatwg.org/#http-network-or-cache-fetch">Fetch Standard
 *      - HTTP-network-or-cache fetch</a>
 * @see <a href="https://www.rfc-editor.org/rfc/rfc9111">RFC 9111 - HTTP Caching</a>
 * @see HttpCacheRules
 *
 * @author Ronald Brill
 */
final class CachingResponseHandler {

    private static final String NO_CACHE = "no-cache";
    private static final String MAX_AGE_0 = "max-age=0";

    /** With one of these headers the caller does the validation (or gets only a part of the content). */
    private static final String[] BYPASS_HEADERS = {
        HttpHeader.IF_NONE_MATCH,
        HttpHeader.IF_MODIFIED_SINCE,
        "If-Match",
        "If-Unmodified-Since",
        "If-Range",
        "Range"
    };

    private final WebClient webClient_;

    /**
     * Ctor.
     *
     * @param webClient the client providing the cache and the connection
     */
    CachingResponseHandler(final WebClient webClient) {
        webClient_ = webClient;
    }

    /**
     * Returns the response for the request.
     *
     * @param request the request
     * @return the response
     * @throws IOException in case of problems, or if the request has the mode
     *         {@link CacheMode#ONLY_IF_CACHED} and there is no stored response
     */
    WebResponse load(final WebRequest request) throws IOException {
        addCacheModeHeaders(request);
        final CacheMode mode = getEffectiveCacheMode(request);

        final HttpMethod method = request.getHttpMethod();
        if (method != HttpMethod.GET || mode == CacheMode.NO_STORE) {
            final WebResponse response = webClient_.getWebConnection().getResponse(request);
            if (isUnsafe(method) && response.getStatusCode() < HttpStatus.BAD_REQUEST_400) {
                // RFC 9111 4.4: the content for this url is changed
                webClient_.getCache().remove(request);
            }
            return response;
        }

        final Cache cache = webClient_.getCache();
        Cache.Entry entry = null;
        if (mode != CacheMode.RELOAD) {
            if (mode == CacheMode.DEFAULT) {
                final WebResponse custom = cache.getCachedResponse(request);
                if (custom != null && custom.getCacheEntry() == null) {
                    // a subclass of the cache with an own storage
                    return new WebResponseFromCache(custom, request);
                }
            }

            entry = cache.getEntry(request);
            if (entry != null && entry.hasVaryValues(getVaryValues(entry.getResponse(), request))) {
                final boolean staleAllowed = mode == CacheMode.FORCE_CACHE || mode == CacheMode.ONLY_IF_CACHED;
                if (staleAllowed || mode == CacheMode.DEFAULT && cache.isFresh(entry)) {
                    return entry.createResponse(request);
                }
            }
            if (mode == CacheMode.ONLY_IF_CACHED) {
                throw new IOException("No cached response for '" + request.getUrl()
                        + "' (cache mode 'only-if-cached').");
            }
        }

        if (entry != null && HttpCacheRules.canBeValidated(entry.getResponse())) {
            return validate(request, entry);
        }

        final WebResponse response = webClient_.getWebConnection().getResponse(request);
        store(request, response);
        return response;
    }

    /**
     * Asks the server whether the stored response can still be used.
     *
     * @param request the request
     * @param entry the cache entry with the response to be validated
     * @return the stored response or a new one
     * @throws IOException in case of problems
     */
    private WebResponse validate(final WebRequest request, final Cache.Entry entry) throws IOException {
        // do not change the request; it might be used again and the headers are taken over
        // by the requests for e.g. the scripts of the page
        final WebRequest conditionalRequest = new WebRequest(request);
        HttpCacheRules.addValidators(conditionalRequest, entry.getResponse());

        final WebResponse response = webClient_.getWebConnection().getResponse(conditionalRequest);
        if (response.getStatusCode() == HttpStatus.NOT_MODIFIED_304) {
            webClient_.getCache().validated(entry, response, getVaryValues(response, entry, request));
            response.cleanUp();
            return entry.createResponse(request);
        }

        store(request, response);
        final Cache.Entry newEntry = response.getCacheEntry();
        if (newEntry == null) {
            return new WebResponseFromCache(response, request);
        }
        response.cleanUp();
        return newEntry.createResponse(request);
    }

    /**
     * Stores the response if possible, otherwise a response stored before is removed.
     *
     * @param request the request
     * @param response the response
     */
    private void store(final WebRequest request, final WebResponse response) {
        final Cache cache = webClient_.getCache();
        if (cache.cacheIfPossible(request, response, null)) {
            final Cache.Entry entry = response.getCacheEntry();
            if (entry != null) {
                entry.setVaryValues(getVaryValues(response, request));
            }
        }
        else {
            cache.remove(request);
        }
    }

    /**
     * Adds the headers the fetch standard requires for the cache mode
     * (only if the request does not already have them).
     *
     * @param request the request
     */
    private static void addCacheModeHeaders(final WebRequest request) {
        final CacheMode mode = request.getCacheMode();
        if (mode == CacheMode.NO_STORE || mode == CacheMode.RELOAD) {
            if (request.getAdditionalHeader(HttpHeader.PRAGMA) == null) {
                request.setAdditionalHeader(HttpHeader.PRAGMA, NO_CACHE);
            }
            if (request.getAdditionalHeader(HttpHeader.CACHE_CONTROL) == null) {
                request.setAdditionalHeader(HttpHeader.CACHE_CONTROL, NO_CACHE);
            }
        }
        else if (mode == CacheMode.NO_CACHE && request.getAdditionalHeader(HttpHeader.CACHE_CONTROL) == null) {
            request.setAdditionalHeader(HttpHeader.CACHE_CONTROL, MAX_AGE_0);
        }
    }

    /**
     * Returns the cache mode of the request; like in the browsers the headers set by the caller
     * are respected also.
     *
     * @param request the request
     * @return the mode
     */
    private static CacheMode getEffectiveCacheMode(final WebRequest request) {
        for (final String header : BYPASS_HEADERS) {
            if (request.getAdditionalHeader(header) != null) {
                return CacheMode.NO_STORE;
            }
        }

        if (request.getCacheMode() == CacheMode.DEFAULT) {
            final String cacheControl = request.getAdditionalHeader(HttpHeader.CACHE_CONTROL);
            if (NO_CACHE.equalsIgnoreCase(cacheControl)
                    || NO_CACHE.equalsIgnoreCase(request.getAdditionalHeader(HttpHeader.PRAGMA))) {
                return CacheMode.RELOAD;
            }
            if (MAX_AGE_0.equalsIgnoreCase(cacheControl)) {
                return CacheMode.NO_CACHE;
            }
        }
        return request.getCacheMode();
    }

    private static boolean isUnsafe(final HttpMethod method) {
        return method == HttpMethod.POST
                || method == HttpMethod.PUT
                || method == HttpMethod.DELETE
                || method == HttpMethod.PATCH;
    }

    /**
     * Returns the values of the request headers named by the {@code Vary} header of the 304 response,
     * or of the stored response if the 304 response does not have this header.
     */
    private Map<String, String> getVaryValues(final WebResponse notModified,
            final Cache.Entry entry, final WebRequest request) {
        if (notModified.getResponseHeaderValue(HttpHeader.VARY) == null) {
            return getVaryValues(entry.getResponse(), request);
        }
        return getVaryValues(notModified, request);
    }

    /**
     * Returns the values of the request headers named by the {@code Vary} header(s) of the response.
     *
     * @param response the response
     * @param request the request
     * @return the values by the (lower case) name of the header; {@code null} for '*', because this never matches
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-4.1">RFC 9111
     *      - Calculating Cache Keys with the Vary Header Field</a>
     */
    private Map<String, String> getVaryValues(final WebResponse response, final WebRequest request) {
        final Map<String, String> values = new TreeMap<>();
        for (final String name : HeaderUtils.getHeaderTokens(response, HttpHeader.VARY)) {
            if ("*".equals(name)) {
                return null;
            }

            final String lowerCaseName = name.toLowerCase(Locale.ROOT);
            values.put(lowerCaseName, getRequestHeaderValue(request, lowerCaseName));
        }
        return values;
    }

    private String getRequestHeaderValue(final WebRequest request, final String lowerCaseName) {
        final String value = request.getAdditionalHeader(lowerCaseName);
        if (value != null) {
            return value;
        }

        // the headers added later by the web connection
        return switch (lowerCaseName) {
            case "cookie" -> getCookies(request.getUrl());
            case "user-agent" -> webClient_.getBrowserVersion().getUserAgent();
            default -> "";
        };
    }

    private String getCookies(final URL url) {
        final StringBuilder cookies = new StringBuilder();
        for (final Cookie cookie : webClient_.getCookies(url)) {
            cookies.append(cookie.getName()).append('=').append(cookie.getValue()).append(';');
        }
        return cookies.toString();
    }
}
