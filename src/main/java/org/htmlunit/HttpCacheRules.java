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

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.htmlunit.http.HttpStatus;
import org.htmlunit.util.HeaderUtils;
import org.htmlunit.util.NameValuePair;

/**
 * The rules of HTTP caching for a private cache (this is what the browsers have): is a response allowed
 * to be stored, how long is it fresh, and how is it validated. There is no state in here, the responses
 * are stored in the {@link Cache} and the {@link CachingResponseHandler} makes the requests.
 *
 * @see <a href="https://www.rfc-editor.org/rfc/rfc9111">RFC 9111 - HTTP Caching</a>
 *
 * @author Ronald Brill
 * @author Lai Quang Duong
 */
final class HttpCacheRules {

    /** The freshness lifetime of a response that never gets stale. */
    private static final long FOREVER = Long.MAX_VALUE;

    /** The heuristic freshness lifetime is this part of the time since the last modification. */
    private static final int HEURISTIC_FRACTION = 10;

    /**
     * These response headers are not copied from a 304 response to the cached
     * response headers. This list is based on Chromium http_response_headers.cc
     */
    private static final String[] DISCARDING_304_RESPONSE_HEADER_NAMES = {
        "connection",
        "proxy-connection",
        "keep-alive",
        "www-authenticate",
        "proxy-authenticate",
        "proxy-authorization",
        "te",
        "trailer",
        "transfer-encoding",
        "upgrade",
        "content-location",
        "content-md5",
        "etag",
        "content-encoding",
        "content-range",
        "content-type",
        "content-length",
        "x-frame-options",
        "x-xss-protection",
    };

    private static final String[] DISCARDING_304_HEADER_PREFIXES = {
        "x-content-",
        "x-webkit-"
    };

    private HttpCacheRules() {
        // utility class
    }

    /**
     * Determines whether it is allowed and useful to store the response. It is not useful to store
     * a response that is already stale and has nothing to validate it.
     *
     * @param response the response
     * @param now the current time
     * @return {@code true} if the response should be stored
     */
    static boolean isStorable(final WebResponse response, final long now) {
        if (HeaderUtils.containsNoStore(response)) {
            return false;
        }

        final int status = response.getStatusCode();
        // a partial content is not stored, and Chrome does not store a 204
        if (status < HttpStatus.OK_200
                || status == HttpStatus.NO_CONTENT_204
                || status == HttpStatus.PARTIAL_CONTENT_206
                || status == HttpStatus.NOT_MODIFIED_304) {
            return false;
        }

        return isFresh(response, now, now) || canBeValidated(response);
    }

    /**
     * Determines whether the response can be validated with a conditional request.
     *
     * @param response the response
     * @return {@code true} if the response has a validator
     */
    static boolean canBeValidated(final WebResponse response) {
        final int status = response.getStatusCode();
        return (status == HttpStatus.OK_200 || status == HttpStatus.NON_AUTHORITATIVE_INFORMATION_203)
                && (HeaderUtils.containsETag(response) || HeaderUtils.containsLastModified(response));
    }

    /**
     * Determines whether the response can be used without asking the server.
     *
     * @param response the response
     * @param responseTime the time the response was received
     * @param now the current time
     * @return {@code true} if the age of the response is less than the freshness lifetime
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-4.2">RFC 9111 - Freshness</a>
     */
    static boolean isFresh(final WebResponse response, final long responseTime, final long now) {
        final long lifetime = getFreshnessLifetime(response, responseTime);
        return lifetime > 0 && getAge(response, responseTime, now) < lifetime;
    }

    /**
     * Returns the time in milliseconds the response is fresh. This is the first of:
     * <ol>
     *   <li>zero for {@code no-cache}: the response has to be validated every time; like in the browsers
     *       this is also true for the {@code Pragma} header</li>
     *   <li>{@code max-age}</li>
     *   <li>{@code Expires}; an invalid date is a time in the past</li>
     *   <li>unlimited for a permanent redirect and the other statuses saying that this is permanent</li>
     *   <li>10% of the time since the last modification (heuristic freshness)</li>
     * </ol>
     * {@code s-maxage} is only for shared caches, the browsers ignore it.
     *
     * @param response the response
     * @param responseTime the time the response was received
     * @return the freshness lifetime in milliseconds
     */
    private static long getFreshnessLifetime(final WebResponse response, final long responseTime) {
        if (HeaderUtils.containsNoCache(response)
                || "no-cache".equalsIgnoreCase(response.getResponseHeaderValue(HttpHeader.PRAGMA))) {
            return 0;
        }

        if (HeaderUtils.containsMaxAge(response)) {
            return HeaderUtils.maxAge(response) * org.apache.commons.lang3.time.DateUtils.MILLIS_PER_SECOND;
        }

        final long date = getDate(response, responseTime);
        if (response.getResponseHeaderValue(HttpHeader.EXPIRES) != null) {
            final Date expires = Cache.parseDateHeader(response, HttpHeader.EXPIRES);
            return expires == null ? 0 : expires.getTime() - date;
        }

        switch (response.getStatusCode()) {
            case HttpStatus.MULTIPLE_CHOICES_300:
            case HttpStatus.MOVED_PERMANENTLY_301:
            case HttpStatus.PERMANENT_REDIRECT_308:
            case HttpStatus.GONE_410:
                return FOREVER;

            case HttpStatus.OK_200:
            case HttpStatus.NON_AUTHORITATIVE_INFORMATION_203:
                if (!HeaderUtils.containsMustRevalidate(response)) {
                    final Date lastModified = Cache.parseDateHeader(response, HttpHeader.LAST_MODIFIED);
                    if (lastModified != null) {
                        return (date - lastModified.getTime()) / HEURISTIC_FRACTION;
                    }
                }
                return 0;

            default:
                return 0;
        }
    }

    /**
     * Returns the age of the response in milliseconds.
     *
     * @param response the response
     * @param responseTime the time the response was received
     * @param now the current time
     * @return the time since the response was generated by the origin server
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-4.2.3">RFC 9111 - Calculating Age</a>
     */
    private static long getAge(final WebResponse response, final long responseTime, final long now) {
        final long apparentAge = Math.max(0, responseTime - getDate(response, responseTime));
        final long ageAtResponse =
                Math.max(apparentAge,
                        HeaderUtils.age(response) * org.apache.commons.lang3.time.DateUtils.MILLIS_PER_SECOND);
        return ageAtResponse + now - responseTime;
    }

    /**
     * Returns the time the response was generated.
     *
     * @param response the response
     * @param responseTime the time the response was received
     * @return the value of the {@code Date} header or the response time, if there is no (valid) header
     */
    private static long getDate(final WebResponse response, final long responseTime) {
        final Date date = Cache.parseDateHeader(response, HttpHeader.DATE);
        return date == null ? responseTime : date.getTime();
    }

    /**
     * Makes the request conditional, to validate the cached response.
     *
     * @param request the request to change
     * @param cached the cached response
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-4.3.1">RFC 9111
     *      - Sending a Validation Request</a>
     */
    static void addValidators(final WebRequest request, final WebResponse cached) {
        final String etag = cached.getResponseHeaderValue(HttpHeader.ETAG);
        if (etag != null) {
            request.setAdditionalHeader(HttpHeader.IF_NONE_MATCH, etag);
        }
        final String lastModified = cached.getResponseHeaderValue(HttpHeader.LAST_MODIFIED);
        if (lastModified != null) {
            request.setAdditionalHeader(HttpHeader.IF_MODIFIED_SINCE, lastModified);
        }
    }

    /**
     * Returns the headers of the cached response updated by the headers of the 304 response.
     *
     * @param cached the cached response
     * @param notModified the 304 response
     * @return the updated headers
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-3.2">RFC 9111
     *      - Updating Stored Header Fields</a>
     */
    static List<NameValuePair> updateHeaders(final WebResponse cached, final WebResponse notModified) {
        // replace all the headers with this name, but keep headers sent more than once (e.g. Set-Cookie)
        final Map<String, List<NameValuePair>> updates = new LinkedHashMap<>();
        for (final NameValuePair header : notModified.getResponseHeaders()) {
            final String name = header.getName().toLowerCase(Locale.ROOT);
            if (isUpdatedBy304(name)) {
                updates.computeIfAbsent(name, k -> new ArrayList<>()).add(header);
            }
        }

        final List<NameValuePair> headers = new ArrayList<>();
        for (final NameValuePair header : cached.getResponseHeaders()) {
            if (!updates.containsKey(header.getName().toLowerCase(Locale.ROOT))) {
                headers.add(header);
            }
        }
        for (final List<NameValuePair> values : updates.values()) {
            headers.addAll(values);
        }
        return headers;
    }

    /**
     * Returns whether the value of the header in a 304 response replaces the stored value.
     *
     * @param lowerCaseName the lower case name of the header
     * @return {@code true} if the value replaces the stored one
     */
    private static boolean isUpdatedBy304(final String lowerCaseName) {
        for (final String header : DISCARDING_304_RESPONSE_HEADER_NAMES) {
            if (lowerCaseName.equals(header)) {
                return false;
            }
        }
        for (final String prefix : DISCARDING_304_HEADER_PREFIXES) {
            if (lowerCaseName.startsWith(prefix)) {
                return false;
            }
        }
        return true;
    }
}
