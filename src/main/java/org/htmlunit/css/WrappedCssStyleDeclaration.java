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
package org.htmlunit.css;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.htmlunit.BrowserVersion;
import org.htmlunit.BrowserVersionFeatures;
import org.htmlunit.css.StyleAttributes.Definition;
import org.htmlunit.cssparser.dom.AbstractCSSRuleImpl;
import org.htmlunit.cssparser.dom.CSSStyleDeclarationImpl;
import org.htmlunit.cssparser.dom.Property;
import org.htmlunit.util.StringUtils;

/**
 * A css StyleDeclaration backed by a {@link CSSStyleDeclarationImpl}.
 *
 * @author Mike Bowler
 * @author Christian Sell
 * @author Daniel Gredler
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Rodney Gitzel
 * @author Sudhan Moghe
 * @author Ronald Brill
 * @author Frank Danek
 * @author Dennis Duysak
 * @author cd alexndr
 */
public class WrappedCssStyleDeclaration extends AbstractCssStyleDeclaration {

    // private static final Log LOG = LogFactory.getLog(WrappedCssStyleDeclaration.class);

    /** The wrapped CSSStyleDeclaration. */
    private final CSSStyleDeclarationImpl cssStyleDeclarationImpl_;
    private final BrowserVersion browserVersion_;

    /** Cache for the split declarations. */
    private transient CssRuleDeclarations declarations_;

    /**
     * Creates an instance which wraps the specified style declaration implementation.
     * @param cssStyleDeclarationImpl the style declaration to wrap
     * @param browserVersion the {@link BrowserVersion}
     */
    public WrappedCssStyleDeclaration(final CSSStyleDeclarationImpl cssStyleDeclarationImpl,
                final BrowserVersion browserVersion) {
        super();
        cssStyleDeclarationImpl_ = cssStyleDeclarationImpl;
        browserVersion_ = browserVersion;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStylePriority(final String name) {
        final StyleElement element = getStyleElement(name);
        return element == null ? "" : element.getPriority();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCssText() {
        return CssDeclarations.toCssText(getStyleMap(), browserVersion_);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStyleAttribute(final String name) {
        final StyleElement element = getStyleElement(name);
        return element == null ? "" : normalizeCase(element.getName(), element.getValue());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStyleAttribute(final Definition definition, final boolean getDefaultValueIfEmpty) {
        return getStyleAttribute(definition.getAttributeName());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setCssText(final String value) {
        // the parser returns nothing if the text starts with white space
        cssStyleDeclarationImpl_.setCssText(value.trim());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setStyleAttribute(final String name, final String newValue, final String important) {
        if (StringUtils.isBlank(newValue)) {
            removeStyleAttribute(name);
            return;
        }

        // the parser validates (and normalizes) the value
        final CSSStyleDeclarationImpl parsed = new CSSStyleDeclarationImpl(null);
        parsed.setProperty(name, newValue, important);
        final String value = parsed.getPropertyValue(name);
        if (value.isEmpty()) {
            return;
        }

        final Map<String, StyleElement> styleMap = new LinkedHashMap<>(getStyleMap());
        if (CssDeclarations.set(styleMap, name, value, important, browserVersion_, false)) {
            update(styleMap);
        }
    }

    /**
     * Replaces all the declarations of the rule.
     * @param styleMap the new declarations
     */
    private void update(final Map<String, StyleElement> styleMap) {
        final CSSStyleDeclarationImpl updated = new CSSStyleDeclarationImpl(null);
        for (final StyleElement element : CssDeclarations.collapse(styleMap, browserVersion_)) {
            updated.setProperty(element.getName(), element.getValue(), element.getPriority());
        }
        final List<Property> properties = cssStyleDeclarationImpl_.getProperties();
        properties.clear();
        properties.addAll(updated.getProperties());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String removeStyleAttribute(final String name) {
        final Map<String, StyleElement> styleMap = new LinkedHashMap<>(getStyleMap());
        final String value = CssDeclarations.remove(styleMap, name, browserVersion_);
        if (value == null) {
            return "";
        }
        update(styleMap);
        return value;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getLength() {
        return getStyleMap().size();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String item(final int index) {
        if (index < 0) {
            return "";
        }
        return getStyleMap().keySet().stream().skip(index).findFirst().orElse("");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AbstractCSSRuleImpl getParentRule() {
        return cssStyleDeclarationImpl_.getParentRule();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public StyleElement getStyleElement(final String name) {
        return CssDeclarations.get(getStyleMap(), name, browserVersion_);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public StyleElement getStyleElementCaseInSensitive(final String name) {
        return getStyleElement(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, StyleElement> getStyleMap() {
        // the wrapped declaration contains the unchanged shorthands and might be changed by others
        if (declarations_ == null || !declarations_.isUpToDate(cssStyleDeclarationImpl_)) {
            declarations_ = new CssRuleDeclarations(cssStyleDeclarationImpl_, browserVersion_, false);
        }
        return declarations_.getBlock();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasFeature(final BrowserVersionFeatures property) {
        return browserVersion_.hasFeature(property);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BrowserVersion getBrowserVersion() {
        return browserVersion_;
    }
}
