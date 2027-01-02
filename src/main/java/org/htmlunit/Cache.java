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

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.htmlunit.cssparser.dom.CSSStyleSheetImpl;
import org.htmlunit.http.HttpUtils;
import org.htmlunit.util.UrlUtils;

/**
 * The cache of the {@link WebClient}; it is used to avoid unnecessary web requests, unnecessary
 * compilation of JavaScript files and very expensive CSS parsing. There are two independent parts:
 * <ul>
 *   <li>the responses by url, together with everything already made from the content of the response (e.g. the
 *       compiled script), see {@link #getCachedContent(WebResponse, Class, String)}</li>
 *   <li>the parsed style sheets of the {@code style} elements by the source</li>
 * </ul>
 *
 * <p>The cache is only the storage. The rules of HTTP caching (is a response allowed to be stored, how long is it
 * fresh) are implemented by {@code HttpCacheRules}, and the {@code CachingResponseLoader} decides
 * whether a stored response is used, has to be validated, or a new one is requested.</p>
 *
 * <p>If the cache is full, the least recently used entries are removed.</p>
 *
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Anton Demydenko
 * @author Ronald Brill
 * @author Ashley Frieze
 */
public class Cache implements Serializable {

    /** The maximum size of the cache (volatile, the cache is shared by all threads of the client). */
    private volatile int maxSize_ = 40;

    /**
     * The cached responses, the least recently used one first. Note that when keying on URLs, we key on the
     * string version of the URLs, rather than on the URLs themselves. This is done for performance, because a) the
     * {@link java.net.URL#hashCode()} method is synchronized, and b) the {@link java.net.URL#hashCode()}
     * method triggers DNS lookups of the URL hostnames' IPs.
     * All access is synchronized on this map (this includes the {@link #styleSheets_}).
     */
    private final Map<String, Entry> entries_ = new LinkedHashMap<>(16, 0.75f, true);

    /** The parsed inline style sheets by the source, the least recently used one first. */
    private final Map<String, CSSStyleSheetImpl> styleSheets_ = new LinkedHashMap<>(16, 0.75f, true);

    /**
     * A cache entry; the response with everything made from the content.
     *
     * <p>The content of a (large) response is maybe stored in a temporary file. As long as the response is part of
     * the cache, {@link WebResponse#cleanUp()} only says that this user of the response is done. The file is deleted
     * if the response is no longer part of the cache <b>and</b> all the users are done.</p>
     */
    static final class Entry implements Serializable {
        /** The response as received, this one has the content. */
        private final WebResponse original_;
        /** The object provided by the caller of {@link Cache#cacheIfPossible(WebRequest, WebResponse, Object)}. */
        private final Object value_;
        /** The response with the headers updated by the last validation. */
        private WebResponse response_;
        private long responseTime_;
        private Map<String, String> varyValues_ = Map.of();
        private final Map<String, Object> contents_ = new HashMap<>();
        /** The number of responses with this content still in use; the first one is the original. */
        private int userCount_ = 1;
        private boolean removed_;

        Entry(final WebResponse response, final Object value, final long responseTime) {
            original_ = response;
            response_ = response;
            value_ = value;
            responseTime_ = responseTime;
            response.setCacheEntry(this);
        }

        /**
         * Returns the stored response.
         *
         * @return the stored response with the current headers
         */
        synchronized WebResponse getResponse() {
            return response_;
        }

        private synchronized long getResponseTime() {
            return responseTime_;
        }

        /**
         * Creates a response with the stored content for the given request.
         *
         * @param request the request
         * @return the response
         */
        synchronized WebResponse createResponse(final WebRequest request) {
            userCount_++;
            final WebResponse response = new WebResponseFromCache(response_, request);
            response.setCacheEntry(this);
            return response;
        }

        /**
         * Compares the values of the request headers named by the {@code Vary} header with the stored ones.
         *
         * @param values the values of the request, {@code null} if the response never matches
         * @return {@code true} if the values are the same
         */
        synchronized boolean hasVaryValues(final Map<String, String> values) {
            return values != null && values.equals(varyValues_);
        }

        /**
         * Sets the values of the request headers named by the {@code Vary} header.
         *
         * @param values the values, {@code null} if the response never matches
         */
        synchronized void setVaryValues(final Map<String, String> values) {
            varyValues_ = values;
        }

        private synchronized void validated(final WebResponse notModified, final Map<String, String> varyValues,
                    final long now) {
            response_ = new WebResponseFromCache(original_, HttpCacheRules.updateHeaders(response_, notModified),
                                                    original_.getWebRequest());
            response_.setCacheEntry(this);
            varyValues_ = varyValues;
            responseTime_ = now;
        }

        private synchronized Object getContent(final String key) {
            return contents_.get(key);
        }

        private synchronized void putContent(final String key, final Object content) {
            contents_.put(key, content);
        }

        /**
         * One of the users of the content is done.
         */
        void release() {
            final boolean delete;
            synchronized (this) {
                userCount_--;
                delete = removed_ && userCount_ <= 0;
            }
            if (delete) {
                deleteContent();
            }
        }

        /**
         * The entry is no longer part of the cache; the content is still available
         * for the current users.
         */
        private void removed() {
            final boolean delete;
            synchronized (this) {
                removed_ = true;
                delete = userCount_ <= 0;
            }
            if (delete) {
                deleteContent();
            }
        }

        private void deleteContent() {
            // a connection is able to return the same response object again
            if (original_.getCacheEntry() == this) {
                original_.setCacheEntry(null);
                original_.cleanUp();
            }
        }
    }

    /**
     * Stores the response, if this is possible for the request and the response. This is done automatically for all
     * responses loaded by the {@link WebClient}; use this method only to put a response into the cache by hand.
     *
     * @param request the request; the url of this request is the key
     * @param response the response
     * @param toCache an object returned by {@link #getCachedObject(WebRequest)}, maybe {@code null}
     * @return whether the response was cached or not
     */
    public boolean cacheIfPossible(final WebRequest request, final WebResponse response, final Object toCache) {
        if (maxSize_ == 0 || request.getUrl() == null || !isCacheable(request, response)) {
            return false;
        }

        final Entry previous;
        synchronized (entries_) {
            final Entry entry = new Entry(response, toCache, getCurrentTimestamp());
            previous = entries_.put(getKey(request), entry);
        }
        if (previous != null) {
            previous.removed();
        }
        deleteOverflow();
        return true;
    }

    /**
     * Caches the parsed version of the specified CSS snippet. The key is the CSS snippet, because this is
     * for the content of the {@code style} elements; there is no url and there are no headers.
     *
     * @param css the CSS snippet from which <code>styleSheet</code> is derived
     * @param styleSheet the parsed version of <code>css</code>
     */
    public void cache(final String css, final CSSStyleSheetImpl styleSheet) {
        synchronized (entries_) {
            styleSheets_.put(css, styleSheet);
        }
        deleteOverflow();
    }

    /**
     * Truncates the cache to the maximal number of entries.
     */
    protected void deleteOverflow() {
        synchronized (entries_) {
            final Iterator<Entry> entries = entries_.values().iterator();
            while (entries_.size() > maxSize_) {
                final Entry leastRecentlyUsed = entries.next();
                entries.remove();
                leastRecentlyUsed.removed();
            }

            final Iterator<CSSStyleSheetImpl> styleSheets = styleSheets_.values().iterator();
            while (styleSheets_.size() > maxSize_) {
                styleSheets.next();
                styleSheets.remove();
            }
        }
    }

    /**
     * Determines if the specified response can be cached.
     *
     * @param request the performed request
     * @param response the received response
     * @return {@code true} if the response can be cached
     */
    protected boolean isCacheable(final WebRequest request, final WebResponse response) {
        return HttpMethod.GET == request.getHttpMethod()
            && HttpMethod.GET == response.getWebRequest().getHttpMethod()
            && !UrlUtils.ABOUT.equals(request.getUrl().getProtocol())
            && isCacheableContent(response);
    }

    /**
     * Determines whether the headers and the status of the response allow to store the response. The response must
     * be fresh for some time, or the server is able to validate it later because there
     * is an {@code ETag} or a {@code Last-Modified} header.
     *
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111">RFC 9111</a>
     * @param response the response to examine
     * @return {@code true} if the response should be considered as cacheable
     */
    protected boolean isCacheableContent(final WebResponse response) {
        return HttpCacheRules.isStorable(response, getCurrentTimestamp());
    }

    /**
     * Gets the current time stamp. As method to allow overriding it, when simulating another time.
     * @return the current time stamp
     */
    protected long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * Parses and returns the specified date header of the specified response. This method
     * returns {@code null} if the specified header cannot be found or cannot be parsed as a date (e.g. 0 or -1).
     *
     * @param response the response
     * @param headerName the header name
     * @return the specified date header of the specified response
     */
    protected static Date parseDateHeader(final WebResponse response, final String headerName) {
        final String value = response.getResponseHeaderValue(headerName);
        if (value == null) {
            return null;
        }
        return HttpUtils.parseDate(value);
    }

    /**
     * Returns the cached response for the url of the specified request, if this response
     * can be used without asking the server (it is still fresh).
     *
     * @see <a href="https://www.rfc-editor.org/rfc/rfc9111#section-4.2">RFC 9111</a>
     *
     * @param request the request whose corresponding response is sought
     * @return the cached response corresponding to the specified request or {@code null}
     */
    public WebResponse getCachedResponse(final WebRequest request) {
        final Entry entry = getEntry(request);
        if (entry == null || !isFresh(entry)) {
            return null;
        }
        return entry.getResponse();
    }

    /**
     * Returns the object provided to {@link #cacheIfPossible(WebRequest, WebResponse, Object)} for
     * the url of the specified request, if the response is still fresh.
     *
     * @param request the request whose corresponding cached object is sought
     * @return the cached object corresponding to the specified request or {@code null}
     *
     * @deprecated as of version 6.0.0; use {@link #getCachedContent(WebResponse, Class, String)} instead
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public Object getCachedObject(final WebRequest request) {
        final Entry entry = getEntry(request);
        if (entry == null || !isFresh(entry)) {
            return null;
        }
        return entry.value_;
    }

    /**
     * Returns the entry for the url of the request, also if this one is stale.
     *
     * @param request the request
     * @return the entry or {@code null}
     */
    Entry getEntry(final WebRequest request) {
        if (HttpMethod.GET != request.getHttpMethod() || request.getUrl() == null) {
            return null;
        }

        synchronized (entries_) {
            return entries_.get(getKey(request));
        }
    }

    /**
     * Determines whether the response of the entry can be used without asking the server.
     *
     * @param entry the entry
     * @return {@code true} if the response is still fresh
     */
    boolean isFresh(final Entry entry) {
        return HttpCacheRules.isFresh(entry.getResponse(), entry.getResponseTime(), getCurrentTimestamp());
    }

    /**
     * The server has confirmed that the stored response is still valid.
     *
     * @param entry the entry with the stored response
     * @param notModified the 304 response with the updated headers
     * @param varyValues the values of the request headers named by the {@code Vary} header
     */
    void validated(final Entry entry, final WebResponse notModified, final Map<String, String> varyValues) {
        entry.validated(notModified, varyValues, getCurrentTimestamp());
    }

    /**
     * Removes the response for the url of the request (for all methods).
     *
     * @param request the request
     */
    void remove(final WebRequest request) {
        final Entry entry;
        synchronized (entries_) {
            entry = entries_.remove(getKey(request));
        }
        if (entry != null) {
            entry.removed();
        }
    }

    private static String getKey(final WebRequest request) {
        return UrlUtils.normalize(request.getUrl());
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the object made from the content of the response (e.g. the compiled script), if there is one.
     *
     * @param response the response returned by the {@link WebClient}
     * @param type the type of the object
     * @param variant everything else the object depends on, e.g. the charset
     * @param <T> the type of the object
     * @return the object stored by {@link #cacheContent(WebResponse, Class, String, Object)} or {@code null}
     */
    public <T> T getCachedContent(final WebResponse response, final Class<T> type, final String variant) {
        final Entry entry = response.getCacheEntry();
        if (entry == null) {
            return null;
        }
        return type.cast(entry.getContent(type.getName() + ' ' + variant));
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Stores an object made from the content of the response together with the response. Nothing happens
     * if the response is not cached.
     *
     * @param response the response returned by the {@link WebClient}
     * @param type the type of the object
     * @param variant everything else the object depends on, e.g. the charset
     * @param content the object
     * @param <T> the type of the object
     */
    public <T> void cacheContent(final WebResponse response, final Class<T> type,
                final String variant, final T content) {
        final Entry entry = response.getCacheEntry();
        if (entry != null) {
            entry.putContent(type.getName() + ' ' + variant, content);
        }
    }

    /**
     * Returns the cached parsed version of the specified CSS snippet. If there is no
     * corresponding cached stylesheet, this method returns {@code null}.
     *
     * @param css the CSS snippet whose cached stylesheet is sought
     * @return the cached stylesheet corresponding to the specified CSS snippet
     */
    public CSSStyleSheetImpl getCachedStyleSheet(final String css) {
        synchronized (entries_) {
            return styleSheets_.get(css);
        }
    }

    /**
     * Returns the cache's maximum size. This is the maximum number of responses, and also the
     * maximum number of inline style sheets that will be cached. The default is <code>40</code>.
     *
     * @return the cache's maximum size
     */
    public int getMaxSize() {
        return maxSize_;
    }

    /**
     * Sets the cache's maximum size. This is the maximum number of responses, and also the
     * maximum number of inline style sheets that will be cached. The default is <code>40</code>.
     *
     * @param maxSize the cache's maximum size (must be &gt;= 0; 0 disables the cache)
     */
    public void setMaxSize(final int maxSize) {
        if (maxSize < 0) {
            throw new IllegalArgumentException("Illegal value for maxSize: " + maxSize);
        }
        maxSize_ = maxSize;
        deleteOverflow();
    }

    /**
     * Returns the number of entries in the cache (responses and inline style sheets).
     *
     * @return the number of entries in the cache
     */
    public int getSize() {
        synchronized (entries_) {
            return entries_.size() + styleSheets_.size();
        }
    }

    /**
     * Clears the cache. This also deletes the temporary files with the content of large responses.
     */
    public void clear() {
        synchronized (entries_) {
            for (final Entry entry : entries_.values()) {
                entry.deleteContent();
            }
            entries_.clear();
            styleSheets_.clear();
        }
    }

    /**
     * Removes the responses that are not fresh, and all inline style sheets from the cache.
     */
    public void clearOutdated() {
        synchronized (entries_) {
            entries_.values().removeIf(entry -> {
                final boolean outdated = !isFresh(entry);
                if (outdated) {
                    entry.removed();
                }
                return outdated;
            });
            styleSheets_.clear();
        }
    }
}
