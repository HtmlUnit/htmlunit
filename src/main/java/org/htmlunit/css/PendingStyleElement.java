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

import org.htmlunit.cssparser.parser.selector.SelectorSpecificity;

/**
 * The style element of a longhand set by a shorthand that can't be split right now, because the value
 * contains functions like {@code var()}. The value of this element is always empty; the real value is
 * available at computed value time only.
 *
 * @author Ronald Brill
 */
class PendingStyleElement extends StyleElement {
    private final String shorthand_;
    private final String shorthandValue_;

    /**
     * Ctor.
     *
     * @param name the name of the longhand
     * @param shorthand the name of the shorthand
     * @param shorthandValue the value of the shorthand
     * @param priority the priority
     * @param specificity the specificity
     * @param index the index
     */
    PendingStyleElement(final String name, final String shorthand, final String shorthandValue,
            final String priority, final SelectorSpecificity specificity, final long index) {
        super(name, "", priority, specificity, index);
        shorthand_ = shorthand;
        shorthandValue_ = shorthandValue;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    StyleElement copy(final SelectorSpecificity specificity, final long index) {
        return new PendingStyleElement(getName(), shorthand_, shorthandValue_, getPriority(), specificity, index);
    }

    /**
     * Returns the name of the shorthand.
     * @return the name of the shorthand
     */
    String getShorthand() {
        return shorthand_;
    }

    /**
     * Returns the value of the shorthand.
     * @return the value of the shorthand
     */
    String getShorthandValue() {
        return shorthandValue_;
    }

    /**
     * Checks if the other one was set by the same shorthand.
     *
     * @param other the element to compare with
     * @return true if both are set by the same declaration
     */
    boolean isSameDeclaration(final StyleElement other) {
        return other instanceof PendingStyleElement pending
                && getIndex() == pending.getIndex()
                && shorthand_.equals(pending.shorthand_)
                && shorthandValue_.equals(pending.shorthandValue_);
    }
}
