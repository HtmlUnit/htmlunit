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

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.htmlunit.BrowserVersion;
import org.htmlunit.cssparser.dom.CSSStyleDeclarationImpl;
import org.htmlunit.cssparser.dom.CSSValueImpl;
import org.htmlunit.cssparser.dom.Property;
import org.htmlunit.cssparser.parser.selector.SelectorSpecificity;

/**
 * The already split declarations of a css rule. The same rule is usually used for many elements, therefore
 * it is a good idea to do this only once.
 *
 * @author Ronald Brill
 */
final class CssRuleDeclarations {
    private final Property[] properties_;
    private final CSSValueImpl[] values_;
    private final boolean[] important_;
    private final Map<String, StyleElement> block_;

    /**
     * Ctor.
     *
     * @param declaration the declaration
     * @param browserVersion the browser version
     * @param quirks true if the page is in quirks mode
     */
    CssRuleDeclarations(final CSSStyleDeclarationImpl declaration, final BrowserVersion browserVersion,
                final boolean quirks) {
        final List<Property> properties = declaration.getProperties();
        properties_ = properties.toArray(new Property[0]);
        values_ = new CSSValueImpl[properties_.length];
        important_ = new boolean[properties_.length];
        for (int i = 0; i < properties_.length; i++) {
            values_[i] = properties_[i].getValue();
            important_[i] = properties_[i].isImportant();
        }
        block_ = Collections.unmodifiableMap(CssDeclarations.parse(properties,
                                    SelectorSpecificity.FROM_STYLE_ATTRIBUTE, browserVersion, quirks));
    }

    /**
     * Checks for changes.
     *
     * @param declaration the declaration
     * @return true if the declaration is unchanged
     */
    @SuppressWarnings("PMD.CompareObjectsWithEquals") // changed values are new objects
    boolean isUpToDate(final CSSStyleDeclarationImpl declaration) {
        final List<Property> properties = declaration.getProperties();
        if (properties.size() != properties_.length) {
            return false;
        }
        for (int i = 0; i < properties_.length; i++) {
            final Property property = properties.get(i);
            if (property != properties_[i]
                    || property.getValue() != values_[i]
                    || property.isImportant() != important_[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the declaration block.
     * @return the declaration block (unmodifiable)
     */
    Map<String, StyleElement> getBlock() {
        return block_;
    }

    /**
     * Returns the style elements.
     * @return the elements for the longhands; the specificity is not the one of the selector
     */
    Collection<StyleElement> getElements() {
        return block_.values();
    }
}
