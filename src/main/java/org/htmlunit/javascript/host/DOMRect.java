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

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.configuration.JsxStaticFunction;
import org.htmlunit.javascript.host.dom.DOMRectReadOnly;

/**
 * JavaScript host object for {@code DOMRect}, representing a rectangle with position and dimensions.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/DOMRect">MDN Documentation</a>
 */
@JsxClass
public class DOMRect extends DOMRectReadOnly {

    /**
     * Creates an instance of this object.
     *
     * @param cx the current context
     * @param scope the scope
     * @param args the constructor arguments
     * @param ctorObj the function object
     * @param inNewExpr whether invoked via {@code new}
     * @return the new {@code DOMRect} instance
     */
    @JsxConstructor
    public static DOMRect jsConstructor(final Context cx, final VarScope scope,
            final Object[] args, final Function ctorObj, final boolean inNewExpr) {

        final DOMRect rect = new DOMRect();
        rect.init(args, scope, ctorObj);
        return rect;
    }

    /**
     * Creates an instance.
     */
    public DOMRect() {
        super();
    }

    /**
     * Creates an instance with the given coordinates.
     *
     * @param x the x coordinate of the rectangle
     * @param y the y coordinate of the rectangle
     * @param width the width of the rectangle
     * @param height the height of the rectangle
     */
    public DOMRect(final double x, final double y, final double width, final double height) {
        super(x, y, width, height);
    }

    /**
     * Creates a new {@code DOMRect} from the given dictionary.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments (the optional {@code DOMRectInit})
     * @param funObj the function
     * @return the new {@code DOMRect}
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/DOMRect/fromRect_static">MDN Documentation</a>
     */
    @JsxStaticFunction
    public static DOMRect fromRect(final Context cx, final VarScope scope, final Scriptable thisObj,
            final Object[] args, final Function funObj) {
        final DOMRect rect = new DOMRect();
        rect.init(args, funObj);
        return rect;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public double getX() {
        return super.getX();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxSetter
    public void setX(final double x) {
        super.setX(x);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public double getY() {
        return super.getY();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxSetter
    public void setY(final double y) {
        super.setY(y);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public double getWidth() {
        return super.getWidth();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxSetter
    public void setWidth(final double width) {
        super.setWidth(width);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public double getHeight() {
        return super.getHeight();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxSetter
    public void setHeight(final double height) {
        super.setHeight(height);
    }
}
