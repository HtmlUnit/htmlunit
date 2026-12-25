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

import java.util.Map;

import org.htmlunit.SgmlPage;
import org.htmlunit.util.StringUtils;

/**
 * Wrapper for the HTML element "output".
 *
 * @author Ronald Brill
 * @author Frank Danek
 * @author Lai Quang Duong
 */
public class HtmlOutput extends HtmlElement implements LabelableElement, ValidatableHtmlElement {

    /** The HTML tag represented by this element. */
    public static final String TAG_NAME = "output";

    private String customValidity_;

    /** The default value if it differs from the content; {@code null} if the content is the default value. */
    private String defaultValueOverride_;

    /**
     * Creates a new instance.
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the page that contains this element
     * @param attributes the initial attributes
     */
    HtmlOutput(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DisplayStyle getDefaultStyleDisplay() {
        return DisplayStyle.INLINE;
    }

    /**
     * Returns the value, this is the text content.
     *
     * @return the value
     */
    public String getValue() {
        return getTextContent();
    }

    /**
     * Sets the value; the default value is not changed.
     *
     * @param value the new value
     */
    public void setValue(final String value) {
        defaultValueOverride_ = getDefaultValue();
        setTextContent(value);
    }

    /**
     * Returns the default value.
     *
     * @return the default value
     */
    public String getDefaultValue() {
        return defaultValueOverride_ == null ? getTextContent() : defaultValueOverride_;
    }

    /**
     * Sets the default value; this changes the content also as long as there was no value set.
     *
     * @param defaultValue the new default value
     */
    public void setDefaultValue(final String defaultValue) {
        if (defaultValueOverride_ == null) {
            setTextContent(defaultValue);
            return;
        }
        defaultValueOverride_ = defaultValue;
    }

    /**
     * Resets the value to the default value.
     */
    public void reset() {
        setTextContent(getDefaultValue());
        defaultValueOverride_ = null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean willValidate() {
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCustomValidity() {
        return customValidity_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setCustomValidity(final String message) {
        customValidity_ = message;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isValid() {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isCustomErrorValidityState() {
        return !StringUtils.isEmptyOrNull(customValidity_);
    }

    @Override
    public boolean isValidValidityState() {
        return !isCustomErrorValidityState();
    }

}
