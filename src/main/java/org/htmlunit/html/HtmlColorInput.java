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
package org.htmlunit.html;

import static org.htmlunit.BrowserVersionFeatures.JS_INPUT_COLOR_ACCEPTS_CSS_COLOR;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.htmlunit.SgmlPage;
import org.htmlunit.css.CssColors;
import org.htmlunit.html.impl.Color;
import org.htmlunit.util.StringUtils;

/**
 * Wrapper for the HTML element "input" where type is "color".
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 */
public class HtmlColorInput extends HtmlInput implements LabelableElement {

    private static final String DEFAULT_VALUE = "#000000";

    private static final Pattern SIMPLE_COLOR = Pattern.compile("#[0-9a-fA-F]{6}");
    private static final Pattern HEX_COLOR =
            Pattern.compile("#([0-9a-fA-F]{3}[0-9a-fA-F]?|[0-9a-fA-F]{6}([0-9a-fA-F]{2})?)");
    private static final Pattern RGB_COLOR =
            Pattern.compile("rgba?\\(\\s*(\\d*\\.?\\d+%?)[\\s,]+(\\d*\\.?\\d+%?)[\\s,]+(\\d*\\.?\\d+%?)"
                    + "\\s*(?:[,/]\\s*\\d*\\.?\\d+%?\\s*)?\\)");

    /**
     * Creates an instance.
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the page that contains this element
     * @param attributes the initial attributes
     */
    HtmlColorInput(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);
        setRawValue(sanitizeValue(getValueAttribute()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setDefaultChecked(final boolean defaultChecked) {
        // Empty.
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setValue(final String newValue) {
        super.setValue(sanitizeValue(newValue));
    }

    @Override
    protected void valueAttributeChanged(final String attributeValue, final boolean isValueDirty) {
        if (!isValueDirty) {
            setRawValue(sanitizeValue(attributeValue));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isRequiredSupported() {
        return false;
    }

    /**
     * {@inheritDoc}
     * <p>The value of a color input is always a color in the form '#rrggbb'; everything that is not a color
     * is replaced by black.</p>
     */
    @Override
    protected String sanitizeValue(final String value) {
        if (StringUtils.isEmptyOrNull(value)) {
            return DEFAULT_VALUE;
        }
        if (SIMPLE_COLOR.matcher(value).matches()) {
            return value.toLowerCase(Locale.ROOT);
        }
        if (!hasFeature(JS_INPUT_COLOR_ACCEPTS_CSS_COLOR)) {
            return DEFAULT_VALUE;
        }

        final Color color = parseCssColor(value);
        if (color == null) {
            return DEFAULT_VALUE;
        }
        // the alpha channel is ignored
        return String.format(Locale.ROOT, "#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static Color parseCssColor(final String value) {
        final String trimmed = value.trim();
        if (HEX_COLOR.matcher(trimmed).matches()) {
            // without the digits for the alpha channel
            return StringUtils.asColorHexadecimal(trimmed.substring(0, trimmed.length() < 6 ? 4 : 7));
        }

        final String color = CssColors.toRGBColor(value).toLowerCase(Locale.ROOT);
        final Matcher matcher = RGB_COLOR.matcher(color);
        if (matcher.matches()) {
            return new Color(toChannel(matcher.group(1)), toChannel(matcher.group(2)), toChannel(matcher.group(3)));
        }
        if (color.startsWith("hsl(") && color.endsWith(")")) {
            return StringUtils.findColorHSL(color);
        }
        return null;
    }

    private static int toChannel(final String value) {
        final double channel;
        if (value.endsWith("%")) {
            channel = Double.parseDouble(value.substring(0, value.length() - 1)) * 255 / 100;
        }
        else {
            channel = Double.parseDouble(value);
        }
        return (int) Math.min(255, Math.round(channel));
    }
}
