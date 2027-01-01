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

import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * A JavaScript object for {@code ResizeObserverSize}.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ResizeObserverSize">MDN Documentation</a>
 */
@JsxClass
public class ResizeObserverSize extends HtmlUnitScriptable {

    private double inlineSize_;
    private double blockSize_;

    /**
     * Default constructor used to build the prototype.
     */
    public ResizeObserverSize() {
        super();
    }

    /**
     * Creates an instance with the given size.
     *
     * @param inlineSize the width (for a horizontal writing mode)
     * @param blockSize the height (for a horizontal writing mode)
     */
    ResizeObserverSize(final double inlineSize, final double blockSize) {
        super();
        inlineSize_ = inlineSize;
        blockSize_ = blockSize;
    }

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Returns the {@code inlineSize} property.
     *
     * @return the {@code inlineSize} property
     */
    @JsxGetter
    public double getInlineSize() {
        return inlineSize_;
    }

    /**
     * Returns the {@code blockSize} property.
     *
     * @return the {@code blockSize} property
     */
    @JsxGetter
    public double getBlockSize() {
        return blockSize_;
    }
}
