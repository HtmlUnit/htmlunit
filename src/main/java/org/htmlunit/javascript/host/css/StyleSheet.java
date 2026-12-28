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
package org.htmlunit.javascript.host.css;

import java.net.MalformedURLException;
import java.net.URL;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.Page;
import org.htmlunit.SgmlPage;
import org.htmlunit.css.CssMediaList;
import org.htmlunit.css.CssStyleSheet;
import org.htmlunit.cssparser.dom.MediaListImpl;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlLink;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlStyle;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.html.HTMLElement;
import org.htmlunit.util.StringUtils;

/**
 * A JavaScript object for {@code StyleSheet}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/StyleSheet">MDN Documentation</a>
 */
@JsxClass
public class StyleSheet extends HtmlUnitScriptable {

    private static final Log LOG = LogFactory.getLog(StyleSheet.class);

    /** The HTML element which owns this stylesheet. */
    private final HTMLElement ownerNode_;

    /** The media list; recreated if the media attribute of the owner node changes. */
    private MediaList media_;
    private String mediaSource_;

    /**
     * Default constructor.
     */
    public StyleSheet() {
        super();
        ownerNode_ = null;
    }

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Ctor.
     * @param ownerNode the owner node
     */
    public StyleSheet(final HTMLElement ownerNode) {
        super();
        ownerNode_ = ownerNode;
    }

    /**
     * Returns the owner node.
     * @return the owner node
     */
    @JsxGetter
    public HTMLElement getOwnerNode() {
        return ownerNode_;
    }

    /**
     * Returns the media list of this stylesheet, based on the media attribute of
     * the owning style or link element.
     * @return the media list
     */
    @JsxGetter
    public MediaList getMedia() {
        DomNode node = null;
        String media = null;
        if (ownerNode_ != null) {
            node = ownerNode_.getDomNodeOrDie();
            if (node instanceof HtmlStyle style) {
                media = style.getMediaAttribute();
            }
            else if (node instanceof HtmlLink link) {
                media = link.getMediaAttribute();
            }
        }
        if (media == null) {
            media = "";
        }

        if (media_ == null || !media.equals(mediaSource_)) {
            final MediaListImpl mediaList;
            if (node == null || StringUtils.isBlank(media)) {
                mediaList = new MediaListImpl(null);
            }
            else {
                mediaList = CssStyleSheet.parseMedia(media, node.getPage().getWebClient());
            }
            mediaSource_ = media;
            media_ = new MediaList(this, new CssMediaList(mediaList));
        }
        return media_;
    }

    /**
     * Returns the type of this stylesheet; always {@code text/css}.
     * @return the type
     */
    @JsxGetter
    public String getType() {
        return "text/css";
    }

    /**
     * Returns the title of this stylesheet; the value of the title attribute of the owning
     * style or link element.
     * @return the title or {@code null} if there is no (or an empty) title
     */
    @JsxGetter
    public String getTitle() {
        if (ownerNode_ != null) {
            final String title = ownerNode_.getDomNodeOrDie().getAttribute("title");
            if (!StringUtils.isEmptyOrNull(title)) {
                return title;
            }
        }
        return null;
    }

    /**
     * Returns the stylesheet that imports this one.
     * @return the parent stylesheet or {@code null}
     */
    @JsxGetter
    public CSSStyleSheet getParentStyleSheet() {
        return null;
    }

    /**
     * Returns the wrapped stylesheet.
     * @return the wrapped stylesheet or {@code null}
     */
    public CssStyleSheet getCssStyleSheet() {
        return null;
    }

    /**
     * Returns the {@code disabled} property.
     * @return true if this stylesheet is not applied
     */
    @JsxGetter
    public boolean isDisabled() {
        final CssStyleSheet sheet = getCssStyleSheet();
        return sheet != null && !sheet.isEnabled();
    }

    /**
     * Sets the {@code disabled} property; a disabled stylesheet is not applied.
     * @param disabled the new value
     */
    @JsxSetter
    public void setDisabled(final boolean disabled) {
        final CssStyleSheet sheet = getCssStyleSheet();
        if (sheet == null || disabled != sheet.isEnabled()) {
            return;
        }

        sheet.setEnabled(!disabled);
        clearComputedStyles();
    }

    /**
     * Clears the computed styles of the page this stylesheet belongs to; has to be called
     * after every change of the stylesheet (e.g. a new rule or a changed declaration),
     * otherwise the cached computed styles are outdated.
     */
    void clearComputedStyles() {
        final Page page;
        if (ownerNode_ != null) {
            page = ownerNode_.getDomNodeOrDie().getPage();
        }
        else {
            // e.g. imported stylesheets
            page = getWindow().getWebWindow().getEnclosedPage();
        }

        if (page instanceof SgmlPage sgmlPage) {
            sgmlPage.clearComputedStyles();
        }
    }

    /**
     * Returns the URL of the stylesheet.
     * @return the URL of the stylesheet
     */
    @JsxGetter
    public String getHref() {
        if (ownerNode_ != null) {
            final DomNode node = ownerNode_.getDomNodeOrDie();
            if (node instanceof HtmlStyle) {
                return null;
            }
            if (node instanceof HtmlLink link) {
                final String href = link.getHrefAttribute();
                // Expand relative URLs.
                try {
                    final HtmlPage page = (HtmlPage) link.getPage();
                    final URL url = page.getFullyQualifiedUrl(href);
                    return url.toExternalForm();
                }
                catch (final MalformedURLException e) {
                    // Log the error and fall through to the return values below.
                    if (LOG.isWarnEnabled()) {
                        LOG.warn(e.getMessage(), e);
                    }
                }
            }
        }

        return getUri();
    }

    /**
     * Returns this stylesheet's URI (used to resolved contained @import rules).
     * For inline styles this is the page uri.
     * @return this stylesheet's URI (used to resolved contained @import rules)
     */
    public String getUri() {
        return null;
    }
}
