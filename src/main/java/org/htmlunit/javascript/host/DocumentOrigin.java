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
package org.htmlunit.javascript.host;

import java.net.MalformedURLException;
import java.net.URL;

import org.htmlunit.Page;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.util.UrlUtils;

/**
 * The origin of a document; either a tuple origin (scheme, host, port) or an opaque origin.
 * An opaque origin is same origin only with itself; it is represented by the document
 * owning it (e.g. a sandboxed document without 'allow-same-origin' or a data: url document).
 *
 * @author Ronald Brill
 * @see <a href="https://html.spec.whatwg.org/multipage/browsers.html#origin">HTML Living Standard - origin</a>
 */
final class DocumentOrigin {

    private static final String NULL_ORIGIN = "null";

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
    static DocumentOrigin of(final Page page) {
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
     * Returns whether this origin is same origin with the given one; opaque origins are
     * same origin only with themselves.
     *
     * @param other the other origin
     * @return true if same origin
     */
    boolean isSameOrigin(final DocumentOrigin other) {
        if (url_ == null || other.url_ == null) {
            return url_ == null && other.url_ == null
                    && opaqueOwner_ != null && opaqueOwner_ == other.opaqueOwner_;
        }
        return UrlUtils.isSameOrigin(url_, other.url_);
    }

    /**
     * Returns whether this origin is same origin with the origin of the given url.
     *
     * @param url the url
     * @return true if same origin
     */
    boolean isSameOrigin(final URL url) {
        return url_ != null && UrlUtils.isSameOrigin(url_, url);
    }

    /**
     * Serializes this origin; opaque origins and the origins of file: urls are 'null'.
     *
     * @return the serialized origin
     */
    String serialize() {
        if (url_ == null) {
            return NULL_ORIGIN;
        }

        final String protocol = url_.getProtocol();
        if (!"http".equals(protocol) && !"https".equals(protocol)) {
            return NULL_ORIGIN;
        }

        final StringBuilder origin = new StringBuilder().append(protocol).append("://").append(url_.getHost());
        final int port = url_.getPort();
        if (port != -1 && port != url_.getDefaultPort()) {
            origin.append(':').append(port);
        }
        return origin.toString();
    }
}
