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
package org.htmlunit.javascript.host.dom;

import java.util.ArrayList;
import java.util.List;

import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * JavaScript host object for {@code DOMRectList}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/DOMRectList">MDN Documentation</a>
 */
@JsxClass
public class DOMRectList extends HtmlUnitScriptable {

    private final List<DOMRect> domRects_;

    /**
     * Creates an instance.
     */
    public DOMRectList() {
        super();
        domRects_ = new ArrayList<>();
    }

    /**
     * Creates an instance of this object.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Returns the number of {@link DOMRect} objects in the list.
     *
     * @return the length
     */
    @JsxGetter
    public int getLength() {
        return domRects_.size();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected int getIndexedPropertyCount() {
        if (domRects_ == null) {
            return 0;
        }
        return getLength();
    }

    /**
     * Returns the element at the specified index, or {@link #NOT_FOUND} if the index is invalid.
     * {@inheritDoc}
     */
    @Override
    public final Object get(final int index, final Scriptable start) {
        if (index >= 0 && index < domRects_.size()) {
            return domRects_.get(index);
        }
        return NOT_FOUND;
    }

    /**
     * Returns the {@link DOMRect} at the specified index.
     *
     * @param index the index
     * @return the {@link DOMRect} at the given index, or {@code null} if the index is out of range
     */
    @JsxFunction
    public DOMRect item(final int index) {
        if (index >= 0 && index < domRects_.size()) {
            return domRects_.get(index);
        }
        return null;
    }

    /**
     * Adds a {@link DOMRect} to this list.
     *
     * @param clientRect the rect to add
     */
    public void add(final DOMRect clientRect) {
        domRects_.add(clientRect);
    }
}
