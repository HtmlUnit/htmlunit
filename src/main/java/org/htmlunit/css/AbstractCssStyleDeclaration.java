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
package org.htmlunit.css;

import static org.htmlunit.css.CssStyleSheet.INHERIT;
import static org.htmlunit.css.CssStyleSheet.INITIAL;
import static org.htmlunit.css.CssStyleSheet.REVERT;
import static org.htmlunit.css.CssStyleSheet.REVERT_LAYER;
import static org.htmlunit.css.CssStyleSheet.UNSET;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.htmlunit.BrowserVersion;
import org.htmlunit.BrowserVersionFeatures;
import org.htmlunit.css.StyleAttributes.Definition;
import org.htmlunit.cssparser.dom.AbstractCSSRuleImpl;
import org.htmlunit.util.StringUtils;

/**
 * A css StyleDeclaration.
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
public abstract class AbstractCssStyleDeclaration implements Serializable {

    /** The CSS-wide keywords. */
    private static final String[] CSS_WIDE_KEYWORDS = {INHERIT, INITIAL, UNSET, REVERT, REVERT_LAYER};

    /** The properties with user defined names or strings as value (including the shorthands). */
    private static final Set<String> CASE_SENSITIVE_PROPERTIES = Set.of(
            "animation", "animation-name", "container", "container-name", "content",
            "counter-increment", "counter-reset", "counter-set", "filter", "font", "font-family",
            "font-feature-settings", "font-variation-settings",
            "grid", "grid-area", "grid-column", "grid-column-end", "grid-column-start",
            "grid-row", "grid-row-end", "grid-row-start", "grid-template", "grid-template-areas",
            "grid-template-columns", "grid-template-rows", "list-style", "list-style-type", "quotes",
            "view-transition-name");

    /**
     * Returns the priority of the named style attribute, or an empty string if it is not found.
     *
     * @param name the name of the style attribute whose value is to be retrieved
     * @return the named style attribute value, or an empty string if it is not found
     */
    public abstract String getStylePriority(String name);

    /**
     * Returns the actual text of the style.
     * @return the actual text of the style
     */
    public abstract String getCssText();

    /**
     * Get the value for the style attribute.
     * @param name the name
     * @return the value
     */
    public abstract String getStyleAttribute(String name);

    /**
     * Get the value for the style attribute.
     * This impl ignores the default getDefaultValueIfEmpty flag, but there is an overload
     * in {@link ComputedCssStyleDeclaration}.
     * @param definition the definition
     * @param getDefaultValueIfEmpty whether to get the default value if empty or not
     * @return the value
     */
    public abstract String getStyleAttribute(Definition definition, boolean getDefaultValueIfEmpty);

    /**
     * Determines the value of the first definition; shorthands are always split into the longhands
     * therefore the second definition is not required anymore.
     *
     * @param definition1 the definition of the longhand
     * @param definition2 the definition of the shorthand (ignored)
     * @return the value, empty if it is not found
     *
     * @deprecated as of version 6.0.0; use {@link #getStyleAttribute(Definition, boolean)} instead
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public String getStyleAttribute(final Definition definition1, final Definition definition2) {
        return getStyleAttribute(definition1, false);
    }

    /**
     * Indicates if the browser this is associated with has the feature.
     * @param property the property name
     * @return {@code false} if this browser doesn't have this feature
     */
    public abstract boolean hasFeature(BrowserVersionFeatures property);

    /**
     * Returns the the {@link BrowserVersion}.
     *
     * @return the {@link BrowserVersion}
     */
    public abstract BrowserVersion getBrowserVersion();

    /**
     * Sets the actual text of the style.
     * @param value the new text
     */
    public abstract void setCssText(String value);

    /**
     * Sets the specified style attribute.
     * @param name the attribute name (camel-cased)
     * @param newValue the attribute value
     * @param important important value
     */
    public abstract void setStyleAttribute(String name, String newValue, String important);

    /**
     * Removes the specified style attribute, returning the value of the removed attribute.
     * @param name the attribute name (delimiter-separated, not camel-cased)
     * @return the removed value
     */
    public abstract String removeStyleAttribute(String name);

    /**
     * Returns the {@code length} property.
     * @return the {@code length} property
     */
    public abstract int getLength();

    /**
     * Returns the name of the CSS property at the specified index.
     *
     * @param index the index
     * @return the name of the CSS property at the specified index
     */
    public abstract String item(int index);

    /**
     * Returns the CSSRule that is the parent of this style block or <code>null</code> if this CSSStyleDeclaration is
     * not attached to a CSSRule.
     * @return the CSSRule that is the parent of this style block or <code>null</code> if this CSSStyleDeclaration is
     *      not attached to a CSSRule
     */
    public abstract AbstractCSSRuleImpl getParentRule();

    /**
     * Determines the StyleElement for the given name.
     *
     * @param name the name of the requested StyleElement
     * @return the StyleElement or null if not found
     */
    public abstract StyleElement getStyleElement(String name);

    /**
     * Determines the StyleElement for the given name.
     * This ignores the case of the name.
     *
     * @param name the name of the requested StyleElement
     * @return the StyleElement or null if not found
     */
    public abstract StyleElement getStyleElementCaseInSensitive(String name);

    /**
     * Returns a sorted map containing style elements, keyed on style element name. We use a
     * {@link LinkedHashMap} map so that results are deterministic and are thus testable.
     *
     * @return a sorted map containing style elements, keyed on style element name
     */
    public abstract Map<String, StyleElement> getStyleMap();

    /**
     * Returns true if this is a computed style declaration.
     *
     * @return true if this is a computed style declaration
     */
    public boolean isComputed() {
        return false;
    }

    /**
     * Gets the {@code backgroundAttachment} style attribute.
     * @return the style attribute
     */
    public String getBackgroundAttachment() {
        return getStyleAttribute(Definition.BACKGROUND_ATTACHMENT, false);
    }

    /**
     * Gets the {@code backgroundColor} style attribute.
     * @return the style attribute
     */
    public String getBackgroundColor() {
        return getStyleAttribute(Definition.BACKGROUND_COLOR, false);
    }

    /**
     * Gets the {@code backgroundImage} style attribute.
     * @return the style attribute
     */
    public String getBackgroundImage() {
        return getStyleAttribute(Definition.BACKGROUND_IMAGE, false);
    }

    /**
     * Gets the {@code backgroundPosition} style attribute.
     * @return the style attribute
     */
    public String getBackgroundPosition() {
        return getStyleAttribute(Definition.BACKGROUND_POSITION, false);
    }

    /**
     * Gets the {@code backgroundRepeat} style attribute.
     * @return the style attribute
     */
    public String getBackgroundRepeat() {
        return getStyleAttribute(Definition.BACKGROUND_REPEAT, false);
    }

    /**
     * Gets the {@code blockSize} style attribute.
     * @return the style attribute
     */
    public String getBlockSize() {
        return getStyleAttribute(Definition.BLOCK_SIZE, true);
    }

    /**
     * Gets the {@code borderBottomColor} style attribute.
     * @return the style attribute
     */
    public String getBorderBottomColor() {
        return getStyleAttribute(Definition.BORDER_BOTTOM_COLOR, false);
    }

    /**
     * Gets the {@code borderBottomStyle} style attribute.
     * @return the style attribute
     */
    public String getBorderBottomStyle() {
        return getStyleAttribute(Definition.BORDER_BOTTOM_STYLE, false);
    }

    /**
     * Gets the {@code borderBottomWidth} style attribute.
     * @return the style attribute
     */
    public String getBorderBottomWidth() {
        return getStyleAttribute(Definition.BORDER_BOTTOM_WIDTH, false);
    }

    /**
     * Gets the {@code borderLeftColor} style attribute.
     * @return the style attribute
     */
    public String getBorderLeftColor() {
        return getStyleAttribute(Definition.BORDER_LEFT_COLOR, false);
    }

    /**
     * Gets the {@code borderLeftStyle} style attribute.
     * @return the style attribute
     */
    public String getBorderLeftStyle() {
        return getStyleAttribute(Definition.BORDER_LEFT_STYLE, false);
    }

    /**
     * Gets the {@code borderLeftWidth} style attribute.
     * @return the style attribute
     */
    public String getBorderLeftWidth() {
        return getStyleAttribute(Definition.BORDER_LEFT_WIDTH, false);
    }

    /**
     * Gets the {@code borderRightColor} style attribute.
     * @return the style attribute
     */
    public String getBorderRightColor() {
        return getStyleAttribute(Definition.BORDER_RIGHT_COLOR, false);
    }

    /**
     * Gets the {@code borderRightStyle} style attribute.
     * @return the style attribute
     */
    public String getBorderRightStyle() {
        return getStyleAttribute(Definition.BORDER_RIGHT_STYLE, false);
    }

    /**
     * Gets the {@code borderRightWidth} style attribute.
     * @return the style attribute
     */
    public String getBorderRightWidth() {
        return getStyleAttribute(Definition.BORDER_RIGHT_WIDTH, false);
    }

    /**
     * Gets the {@code borderTop} style attribute.
     * @return the style attribute
     */
    public String getBorderTop() {
        return getStyleAttribute(Definition.BORDER_TOP, true);
    }

    /**
     * Gets the {@code borderTopColor} style attribute.
     * @return the style attribute
     */
    public String getBorderTopColor() {
        return getStyleAttribute(Definition.BORDER_TOP_COLOR, false);
    }

    /**
     * Gets the {@code borderTopStyle} style attribute.
     * @return the style attribute
     */
    public String getBorderTopStyle() {
        return getStyleAttribute(Definition.BORDER_TOP_STYLE, false);
    }

    /**
     * Gets the {@code borderTopWidth} style attribute.
     * @return the style attribute
     */
    public String getBorderTopWidth() {
        return getStyleAttribute(Definition.BORDER_TOP_WIDTH, false);
    }

    /**
     * Gets the {@code bottom} style attribute.
     * @return the style attribute
     */
    public String getBottom() {
        return getStyleAttribute(Definition.BOTTOM, true);
    }

    /**
     * Gets the {@code color} style attribute.
     * @return the style attribute
     */
    public String getColor() {
        return getStyleAttribute(Definition.COLOR, true);
    }

    /**
     * Gets the {@code cssFloat} style attribute.
     * @return the style attribute
     */
    public String getCssFloat() {
        return getStyleAttribute(Definition.FLOAT, true);
    }

    /**
     * Gets the {@code display} style attribute.
     * @return the style attribute
     */
    public String getDisplay() {
        return getStyleAttribute(Definition.DISPLAY, true);
    }

    /**
     * Gets the {@code font} style attribute.
     * @return the style attribute
     */
    public String getFont() {
        return getStyleAttribute(Definition.FONT, true);
    }

    /**
     * Gets the {@code fontFamily} style attribute.
     * @return the style attribute
     */
    public String getFontFamily() {
        return getStyleAttribute(Definition.FONT_FAMILY, true);
    }

    /**
     * Gets the {@code fontSize} style attribute.
     * @return the style attribute
     */
    public String getFontSize() {
        return getStyleAttribute(Definition.FONT_SIZE, true);
    }

    /**
     * Gets the {@code height} style attribute.
     * @return the style attribute
     */
    public String getHeight() {
        return getStyleAttribute(Definition.HEIGHT, true);
    }

    /**
     * Returns the style attribute {@code left}.
     *
     * @return the style attribute {@code left}
     */
    public String getLeft() {
        return getStyleAttribute(Definition.LEFT, true);
    }

    /**
     * Returns the style attribute {@code letterSpacing}.
     *
     * @return the style attribute {@code letterSpacing}
     */
    public String getLetterSpacing() {
        return getStyleAttribute(Definition.LETTER_SPACING, true);
    }

    /**
     * Returns the style attribute {@code letterSpacing}.
     *
     * @return the style attribute {@code lineHeight}
     */
    public String getLineHeight() {
        return getStyleAttribute(Definition.LINE_HEIGHT, true);
    }

    /**
     * Gets the {@code margin} style attribute.
     *
     * @return the style attribute {@code margin}
     */
    public String getMargin() {
        return getStyleAttribute(Definition.MARGIN, true);
    }

    /**
     * Gets the {@code marginBottom} style attribute.
     *
     * @return the style attribute
     */
    public String getMarginBottom() {
        return getStyleAttribute(Definition.MARGIN_BOTTOM, false);
    }

    /**
     * Gets the {@code marginLeft} style attribute.
     *
     * @return the style attribute
     */
    public String getMarginLeft() {
        return getStyleAttribute(Definition.MARGIN_LEFT, false);
    }

    /**
     * Gets the {@code marginRight} style attribute.
     *
     * @return the style attribute
     */
    public String getMarginRight() {
        return getStyleAttribute(Definition.MARGIN_RIGHT, false);
    }

    /**
     * Gets the {@code marginTop} style attribute.
     *
     * @return the style attribute
     */
    public String getMarginTop() {
        return getStyleAttribute(Definition.MARGIN_TOP, false);
    }

    /**
     * Gets the {@code maxHeight} style attribute.
     *
     * @return the style attribute {@code maxHeight}
     */
    public String getMaxHeight() {
        return getStyleAttribute(Definition.MAX_HEIGHT, true);
    }

    /**
     * Gets the {@code maxWidth} style attribute.
     *
     * @return the style attribute {@code maxWidth}
     */
    public String getMaxWidth() {
        return getStyleAttribute(Definition.MAX_WIDTH, true);
    }

    /**
     * Gets the {@code minHeight} style attribute.
     *
     * @return the style attribute {@code minHeight}
     */
    public String getMinHeight() {
        return getStyleAttribute(Definition.MIN_HEIGHT, true);
    }

    /**
     * Gets the {@code minWidth} style attribute.
     *
     * @return the style attribute {@code minWidth}
     */
    public String getMinWidth() {
        return getStyleAttribute(Definition.MIN_WIDTH, true);
    }

    /**
     * Gets the {@code opacity} style attribute.
     *
     * @return the style attribute
     */
    public String getOpacity() {
        final String opacity = getStyleAttribute(Definition.OPACITY, false);
        if (opacity == null || opacity.isEmpty()) {
            return "";
        }

        final String keyword = getCssWideKeyword(opacity);
        if (keyword != null) {
            return keyword;
        }

        final String trimmedOpacity = opacity.trim();
        try {
            final double value = Double.parseDouble(trimmedOpacity);
            if (value % 1 == 0) {
                return Integer.toString((int) value);
            }
            return Double.toString(value);
        }
        catch (final NumberFormatException ignored) {
            // ignore wrong values
        }
        return "";
    }

    /**
     * Gets the {@code orphans} style attribute.
     *
     * @return the style attribute {@code orphans}
     */
    public String getOrphans() {
        return getStyleAttribute(Definition.ORPHANS, true);
    }

    /**
     * Gets the {@code outline} style attribute.
     *
     * @return the style attribute {@code outline}
     */
    public String getOutline() {
        return getStyleAttribute(Definition.OUTLINE, true);
    }

    /**
     * Gets the {@code outlineWidth} style attribute.
     *
     * @return the style attribute {@code outlineWidth}
     */
    public String getOutlineWidth() {
        return getStyleAttribute(Definition.OUTLINE_WIDTH, true);
    }

    /**
     * Gets the {@code padding} style attribute.
     *
     * @return the style attribute {@code padding}
     */
    public String getPadding() {
        return getStyleAttribute(Definition.PADDING, true);
    }

    /**
     * Gets the {@code paddingBottom} style attribute.
     *
     * @return the style attribute {@code paddingBottom}
     */
    public String getPaddingBottom() {
        return getStyleAttribute(Definition.PADDING_BOTTOM, false);
    }

    /**
     * Gets the {@code paddingLeft} style attribute.
     *
     * @return the style attribute {@code paddingLeft}
     */
    public String getPaddingLeft() {
        return getStyleAttribute(Definition.PADDING_LEFT, false);
    }

    /**
     * Gets the {@code paddingRight} style attribute.
     *
     * @return the style attribute {@code paddingRight}
     */
    public String getPaddingRight() {
        return getStyleAttribute(Definition.PADDING_RIGHT, false);
    }

    /**
     * Gets the {@code paddingTop} style attribute.
     *
     * @return the style attribute {@code paddingTop}
     */
    public String getPaddingTop() {
        return getStyleAttribute(Definition.PADDING_TOP, false);
    }

    /**
     * Gets the {@code position} style attribute.
     *
     * @return the style attribute {@code position}
     */
    public String getPosition() {
        return getStyleAttribute(Definition.POSITION, true);
    }

    /**
     * Gets the {@code right} style attribute.
     *
     * @return the style attribute {@code right}
     */
    public String getRight() {
        return getStyleAttribute(Definition.RIGHT, true);
    }

    /**
     * Gets the {@code rubyAlign} style attribute.
     *
     * @return the style attribute {@code rubyAlign}
     */
    public String getRubyAlign() {
        return getStyleAttribute(Definition.RUBY_ALIGN, true);
    }

    /**
     * Gets the {@code size} style attribute.
     *
     * @return the style attribute {@code size}
     */
    public String getSize() {
        return getStyleAttribute(Definition.SIZE, true);
    }

    /**
     * Gets the {@code textIndent} style attribute.
     *
     * @return the style attribute {@code textIndent}
     */
    public String getTextIndent() {
        return getStyleAttribute(Definition.TEXT_INDENT, true);
    }

    /**
     * Gets the {@code top} style attribute.
     *
     * @return the style attribute {@code top}
     */
    public String getTop() {
        return getStyleAttribute(Definition.TOP, true);
    }

    /**
     * Gets the {@code verticalAlign} style attribute.
     *
     * @return the style attribute {@code verticalAlign}
     */
    public String getVerticalAlign() {
        return getStyleAttribute(Definition.VERTICAL_ALIGN, true);
    }

    /**
     * Gets the {@code widows} style attribute.
     *
     * @return the style attribute {@code widows}
     */
    public String getWidows() {
        return getStyleAttribute(Definition.WIDOWS, true);
    }

    /**
     * Gets the {@code width} style attribute.
     *
     * @return the style attribute {@code width}
     */
    public String getWidth() {
        return getStyleAttribute(Definition.WIDTH, true);
    }

    /**
     * Gets the {@code wordSpacing} style attribute.
     *
     * @return the style attribute {@code wordSpacing}
     */
    public String getWordSpacing() {
        return getStyleAttribute(Definition.WORD_SPACING, true);
    }

    /**
     * Gets the {@code zIndex} style attribute.
     *
     * @return the style attribute
     */
    public String getZIndex() {
        final String value = getStyleAttribute(Definition.Z_INDEX_, true);
        final String keyword = getCssWideKeyword(value);
        if (keyword != null) {
            return keyword;
        }
        try {
            Integer.parseInt(value);
            return value;
        }
        catch (final NumberFormatException e) {
            return "";
        }
    }

    /**
     * Returns the CSS-wide keyword ({@code inherit}, {@code initial}, {@code unset}, {@code revert}
     * or {@code revert-layer}) in lower case if the value is one of them (case insensitive).
     * @param value the value to check
     * @return the keyword or {@code null}
     */
    public static String getCssWideKeyword(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        for (final String keyword : CSS_WIDE_KEYWORDS) {
            if (keyword.equalsIgnoreCase(trimmed)) {
                return keyword;
            }
        }
        return null;
    }

    /**
     * Converts the value to lower case; the case is unchanged if the value contains an url, a string
     * or user defined names.
     *
     * @param name the name of the property
     * @param value the value
     * @return the value
     */
    static String normalizeCase(final String name, final String value) {
        if (value.contains("url") || value.indexOf('"') != -1
                || CASE_SENSITIVE_PROPERTIES.contains(name) || name.startsWith("--")) {
            return value;
        }
        return StringUtils.toRootLowerCase(value);
    }
}
