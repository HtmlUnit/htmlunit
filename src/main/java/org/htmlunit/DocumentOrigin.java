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
package org.htmlunit;

import java.net.MalformedURLException;
import java.net.URL;

import org.htmlunit.html.HtmlPage;
import org.htmlunit.util.UrlUtils;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * The origin of a document; either a tuple origin (scheme, host, port) or an opaque origin.
 * An opaque origin is same origin only with itself; it is represented by the document
 * owning it (e.g. a sandboxed document without 'allow-same-origin' or a data: url document).
 *
 * @author Ronald Brill
 * @see <a href="https://html.spec.whatwg.org/multipage/browsers.html#origin">HTML Living Standard - origin</a>
 */
public final class DocumentOrigin {

    /** The serialization of an opaque origin. */
    public static final String NULL_ORIGIN = "null";

    /** The url of a tuple origin; null for an opaque origin. */
    private final URL url_;

    /** The document owning an opaque origin; null for a tuple origin or if there is no document. */
    private final Page opaqueOwner_;

    private DocumentOrigin(final URL url, final Page opaqueOwner) {
        url_ = url;
        opaqueOwner_ = opaqueOwner;
    }

    /**
     * Returns the origin of the given document. The origin of an about:blank or about:srcdoc
     * document is the origin of its creator (see {@link HtmlPage#getOriginPage()}).
     *
     * @param page the document, may be null
     * @return the origin
     */
    public static DocumentOrigin of(final Page page) {
        if (page == null) {
            // no document, same origin with nothing
            return new DocumentOrigin(null, null);
        }

        if (page instanceof HtmlPage htmlPage) {
            if (htmlPage.isOpaqueOrigin()) {
                return new DocumentOrigin(null, htmlPage);
            }

            final HtmlPage originPage = htmlPage.getOriginPage();
            if (originPage.isOpaqueOrigin()) {
                // the creator has an opaque origin, e.g. an about:blank popup
                // of a sandboxed document with 'allow-popups-to-escape-sandbox'
                return new DocumentOrigin(null, originPage);
            }
            return fromUrl(originPage.getUrl(), originPage);
        }

        return fromUrl(page.getUrl(), page);
    }

    private static DocumentOrigin fromUrl(final URL url, final Page owner) {
        final String protocol = url.getProtocol();
        if ("http".equals(protocol) || "https".equals(protocol)) {
            return new DocumentOrigin(url, null);
        }

        // HtmlUnit treats all file: urls as one origin
        if ("file".equals(protocol)) {
            return new DocumentOrigin(url, null);
        }

        // the origin of a blob: url is the origin of the url inside
        if ("blob".equals(protocol)) {
            final URL inner = innerBlobUrl(url);
            if (inner != null) {
                return new DocumentOrigin(inner, null);
            }
        }

        // data:, about: (without creator), javascript: ...
        return new DocumentOrigin(null, owner);
    }

    /**
     * Returns the http(s) url inside of the given blob: url.
     * @param url the blob: url
     * @return the url or {@code null} if there is no http(s) url inside (opaque origin)
     */
    private static URL innerBlobUrl(final URL url) {
        try {
            final URL inner = new URL(url.getFile());
            if ("http".equals(inner.getProtocol()) || "https".equals(inner.getProtocol())) {
                return inner;
            }
            return null;
        }
        catch (final MalformedURLException e) {
            return null;
        }
    }

    /**
     * Returns whether this is an opaque origin.
     *
     * @return true if opaque
     */
    public boolean isOpaque() {
        return url_ == null;
    }

    /**
     * Returns whether this origin is same origin with the given one; opaque origins are
     * same origin only with themselves.
     *
     * @param other the other origin
     * @return true if same origin
     */
    public boolean isSameOrigin(final DocumentOrigin other) {
        if (url_ == null || other.url_ == null) {
            return url_ == null && other.url_ == null
                    && opaqueOwner_ != null && opaqueOwner_ == other.opaqueOwner_;
        }
        return UrlUtils.isSameOrigin(url_, other.url_);
    }

    /**
     * Returns whether this origin is same origin with the origin of the given url; the origin
     * of a blob: url is the origin of the url inside. An opaque origin is never same origin
     * with the origin of an url (urls like data: have a new opaque origin).
     *
     * @param url the url
     * @return true if same origin
     */
    public boolean isSameOrigin(final URL url) {
        if (url_ == null) {
            return false;
        }
        if ("blob".equals(url.getProtocol())) {
            final URL inner = innerBlobUrl(url);
            return inner != null && UrlUtils.isSameOrigin(url_, inner);
        }
        return UrlUtils.isSameOrigin(url_, url);
    }

    /**
     * Returns whether a request of a document of this origin for the given url is a same origin
     * request (the response is a basic response, no CORS check, not tainted):
     * {@code data:} urls always (the fetch of a data url is a basic response),
     * {@code blob:} urls and all other urls if they have this origin
     * (see {@link #isSameOrigin(URL)}).
     *
     * @param url the url of the request
     * @return true if the request is a same origin request
     */
    public boolean isSameOriginRequest(final URL url) {
        if ("data".equals(url.getProtocol())) {
            return true;
        }
        return isSameOrigin(url);
    }

    /**
     * Serializes this origin (e.g. for the 'Origin' header or {@code window.origin});
     * opaque origins and the origins of file: urls are {@code null}.
     *
     * @return the serialized origin
     */
    public String serialize() {
        if (url_ == null) {
            return NULL_ORIGIN;
        }

        final String protocol = url_.getProtocol();
        if (!"http".equals(protocol) && !"https".equals(protocol)) {
            return NULL_ORIGIN;
        }
        return UrlUtils.serializeOrigin(url_);
    }

    @Override
    public String toString() {
        return serialize();
    }
}
