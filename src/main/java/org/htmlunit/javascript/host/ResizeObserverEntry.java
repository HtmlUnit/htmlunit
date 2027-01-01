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

import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.host.dom.DOMRectReadOnly;

/**
 * A JavaScript object for {@code ResizeObserverEntry}.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ResizeObserverEntry">MDN Documentation</a>
 */
@JsxClass
public class ResizeObserverEntry extends HtmlUnitScriptable {

    private Element target_;
    private DOMRectReadOnly contentRect_;
    private Scriptable borderBoxSize_;
    private Scriptable contentBoxSize_;
    private Scriptable devicePixelContentBoxSize_;

    /**
     * Default constructor used to build the prototype.
     */
    public ResizeObserverEntry() {
        super();
    }

    /**
     * Creates an instance.
     *
     * @param target the observed element
     * @param contentRect the content rectangle
     * @param borderBoxSize the (frozen) array with the size of the border box
     * @param contentBoxSize the (frozen) array with the size of the content box
     * @param devicePixelContentBoxSize the (frozen) array with the size of the content box in device pixels
     */
    ResizeObserverEntry(final Element target, final DOMRectReadOnly contentRect, final Scriptable borderBoxSize,
            final Scriptable contentBoxSize, final Scriptable devicePixelContentBoxSize) {
        super();
        target_ = target;
        contentRect_ = contentRect;
        borderBoxSize_ = borderBoxSize;
        contentBoxSize_ = contentBoxSize;
        devicePixelContentBoxSize_ = devicePixelContentBoxSize;
    }

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Returns the {@code target} property.
     *
     * @return the observed element
     */
    @JsxGetter
    public Element getTarget() {
        return target_;
    }

    /**
     * Returns the {@code contentRect} property.
     *
     * @return the content rectangle; the position is relative to the padding box
     */
    @JsxGetter
    public DOMRectReadOnly getContentRect() {
        return contentRect_;
    }

    /**
     * Returns the {@code borderBoxSize} property.
     *
     * @return the array with the size of the border box
     */
    @JsxGetter
    public Scriptable getBorderBoxSize() {
        return borderBoxSize_;
    }

    /**
     * Returns the {@code contentBoxSize} property.
     *
     * @return the array with the size of the content box
     */
    @JsxGetter
    public Scriptable getContentBoxSize() {
        return contentBoxSize_;
    }

    /**
     * Returns the {@code devicePixelContentBoxSize} property.
     *
     * @return the array with the size of the content box in device pixels
     */
    @JsxGetter
    public Scriptable getDevicePixelContentBoxSize() {
        return devicePixelContentBoxSize_;
    }
}
