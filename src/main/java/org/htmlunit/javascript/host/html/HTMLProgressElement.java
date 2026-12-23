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
package org.htmlunit.javascript.host.html;

import static org.htmlunit.html.DomElement.ATTRIBUTE_NOT_DEFINED;

import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlProgress;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.NodeList;

/**
 * The JavaScript object {@code HTMLProgressElement}.
 *
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLProgressElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlProgress.class)
public class HTMLProgressElement extends HTMLElement {

    /** "Live" labels collection; has to be a member to have equality (==) working. */
    private NodeList labels_;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the {@code value} property (the current value, between zero and max).
     * @return the {@code value} property
     */
    @JsxGetter
    @Override
    public Double getValue() {
        final double value = getAttributeAsDouble(DomElement.VALUE_ATTRIBUTE, 0);
        if (value < 0) {
            return 0d;
        }
        final double max = getMax();
        if (value > max) {
            return max;
        }
        return value;
    }

    /**
     * Sets the {@code value} property.
     * @param newValue the new value
     */
    @JsxSetter
    @Override
    public void setValue(final Object newValue) {
        final double value = toFiniteDouble(newValue);
        getDomNodeOrDie().setAttribute(DomElement.VALUE_ATTRIBUTE, JavaScriptEngine.toString(value));
    }

    /**
     * Returns the {@code max} property.
     * @return the {@code max} property
     */
    @JsxGetter
    public double getMax() {
        final double max = getAttributeAsDouble("max", 1);
        if (max > 0) {
            return max;
        }
        return 1;
    }

    /**
     * Sets the {@code max} property; values less or equal to zero are ignored.
     * @param newValue the new value
     */
    @JsxSetter
    public void setMax(final Object newValue) {
        final double max = toFiniteDouble(newValue);
        if (max > 0) {
            getDomNodeOrDie().setAttribute("max", JavaScriptEngine.toString(max));
        }
    }

    /**
     * Returns the {@code position} property; this is the value divided by max
     * or -1 if the progress bar is indeterminate (no value attribute).
     * @return the {@code position} property
     */
    @JsxGetter
    public double getPosition() {
        if (ATTRIBUTE_NOT_DEFINED == getDomNodeOrDie().getAttributeDirect(DomElement.VALUE_ATTRIBUTE)) {
            return -1;
        }
        return getValue() / getMax();
    }

    private double getAttributeAsDouble(final String attributeName, final double defaultValue) {
        try {
            final double value = Double.parseDouble(getDomNodeOrDie().getAttribute(attributeName));
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return defaultValue;
            }
            return value;
        }
        catch (final NumberFormatException e) {
            return defaultValue;
        }
    }

    private static double toFiniteDouble(final Object value) {
        final double d = JavaScriptEngine.toNumber(value);
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            throw JavaScriptEngine.typeError("The provided double value is non-finite.");
        }
        return d;
    }

    /**
     * Returns the labels associated with the element.
     * @return the labels associated with the element
     */
    @JsxGetter
    public NodeList getLabels() {
        if (labels_ == null) {
            labels_ = new LabelsNodeList(getDomNodeOrDie());
        }
        return labels_;
    }

}
