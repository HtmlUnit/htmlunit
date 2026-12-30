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
package org.htmlunit.html;

import java.io.IOException;
import java.io.StringReader;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.Cache;
import org.htmlunit.SgmlPage;
import org.htmlunit.css.CssStyleSheet;
import org.htmlunit.cssparser.dom.CSSStyleSheetImpl;
import org.htmlunit.cssparser.parser.InputSource;
import org.htmlunit.html.csp.ContentSecurityPolicy;
import org.htmlunit.util.MimeType;

/**
 * Wrapper for the HTML element "style".
 *
 * @author Mike Bowler
 * @author Christian Sell
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class HtmlStyle extends HtmlElement {

    private static final Log LOG = LogFactory.getLog(HtmlStyle.class);

    /** The HTML tag represented by this element. */
    public static final String TAG_NAME = "style";

    private CssStyleSheet sheet_;
    // the content checked against the Content-Security-Policy (style-src-elem) and the result
    private String cspCheckedContent_;
    private boolean cspAllowed_ = true;

    /**
     * Creates an instance of HtmlStyle.
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the HtmlPage that contains this element
     * @param attributes the initial attributes
     */
    HtmlStyle(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);
    }

    /**
     * Returns the value of the attribute {@code type}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code type} or an empty string if that attribute isn't defined
     */
    public final String getTypeAttribute() {
        return getAttributeDirect(TYPE_ATTRIBUTE);
    }

    /**
     * Sets the value of the attribute {@code type}.
     *
     * @param type the new type
     */
    public final void setTypeAttribute(final String type) {
        setAttribute(TYPE_ATTRIBUTE, type);
    }

    /**
     * Returns the value of the attribute {@code media}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code media} or an empty string if that attribute isn't defined
     */
    public final String getMediaAttribute() {
        return getAttributeDirect("media");
    }

    /**
     * Returns the value of the attribute {@code title}. Refer to the
     * <a href="http://www.w3.org/TR/html401/">HTML 4.01</a>
     * documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code title} or an empty string if that attribute isn't defined
     */
    public final String getTitleAttribute() {
        return getAttributeDirect("title");
    }

    /**
     * {@inheritDoc}
     * Like the browsers, the content is checked against the Content-Security-Policy when the
     * style element is added to the page.
     */
    @Override
    public void onAllChildrenAddedToPage(final boolean postponed) {
        super.onAllChildrenAddedToPage(postponed);
        isAllowedByContentSecurityPolicy();
    }

    /**
     * Checks the content against the Content-Security-Policy (style-src-elem); the content
     * is only checked once.
     *
     * @return {@code true} if the content of this style element is allowed
     */
    private boolean isAllowedByContentSecurityPolicy() {
        final String content = getTextContent();
        if (content.equals(cspCheckedContent_)) {
            return cspAllowed_;
        }

        cspCheckedContent_ = content;
        cspAllowed_ = !(getPage() instanceof HtmlPage htmlPage)
                || ContentSecurityPolicy.allowsInlineStyle(htmlPage, this, content);
        return cspAllowed_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void setAttributeNS(final String namespaceURI, final String qualifiedName,
            final String attributeValue, final boolean notifyAttributeChangeListeners,
            final boolean notifyMutationObservers) {
        super.setAttributeNS(namespaceURI, qualifiedName, attributeValue,
                                notifyAttributeChangeListeners, notifyMutationObservers);

        if (TYPE_ATTRIBUTE.equalsIgnoreCase(qualifiedName)) {
            contentChanged();
        }
    }

    /**
     * The content (or the type) was changed; like in the browsers there is a new style sheet from now on.
     */
    void contentChanged() {
        if (sheet_ != null) {
            sheet_ = null;
            if (getPage() instanceof HtmlPage htmlPage) {
                htmlPage.clearComputedStyles();
            }
        }
    }

    /**
     * Returns whether the content of this element is css; the browsers ignore a style element with another type.
     *
     * @return {@code true} if there is no type or if the type is {@code text/css}
     */
    public boolean isStyleSheet() {
        final String type = getTypeAttribute();
        return type.isEmpty() || MimeType.TEXT_CSS.equalsIgnoreCase(type);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DisplayStyle getDefaultStyleDisplay() {
        return DisplayStyle.NONE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean mayBeDisplayed() {
        return false;
    }

    /**
     * Return the referenced style sheet.
     *
     * @return the referenced style sheet
     */
    public CssStyleSheet getSheet() {
        if (sheet_ != null) {
            return sheet_;
        }

        final String uri = getPage().getWebResponse().getWebRequest().getUrl().toExternalForm();
        if (!isAllowedByContentSecurityPolicy()) {
            sheet_ = new CssStyleSheet(this, "", uri);
            return sheet_;
        }

        final Cache cache = getPage().getWebClient().getCache();
        final CSSStyleSheetImpl cached = cache.getCachedStyleSheet(getTextContent());

        if (cached != null) {
            sheet_ = new CssStyleSheet(this, cached, uri);
            sheet_.share();
        }
        else {
            final String css = getTextContent();
            try (InputSource source = new InputSource(new StringReader(css))) {
                sheet_ = new CssStyleSheet(this, source, uri);
                if (sheet_.share()) {
                    cache.cache(css, sheet_.getWrappedSheet());
                }
            }
            catch (final IOException e) {
                LOG.error(e.getMessage(), e);
            }
        }

        return sheet_;
    }
}
