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

import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlMeter;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.NodeList;

/**
 * The JavaScript object {@code HTMLMeterElement}.
 *
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Ahmed Ashour
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMeterElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlMeter.class)
public class HTMLMeterElement extends HTMLElement {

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
     * Returns the {@code value} property (the actual value, limited to the range min..max).
     * @return the {@code value} property
     */
    @JsxGetter
    @Override
    public Double getValue() {
        return clamp(getAttributeAsDouble(DomElement.VALUE_ATTRIBUTE, 0));
    }

    /**
     * Sets the {@code value} property.
     * @param newValue the new value
     */
    @JsxSetter
    @Override
    public void setValue(final Object newValue) {
        setDoubleAttribute(DomElement.VALUE_ATTRIBUTE, newValue);
    }

    /**
     * Returns the {@code min} property.
     * @return the {@code min} property
     */
    @JsxGetter
    public double getMin() {
        return getAttributeAsDouble("min", 0);
    }

    /**
     * Sets the {@code min} property.
     * @param newValue the new value
     */
    @JsxSetter
    public void setMin(final Object newValue) {
        setDoubleAttribute("min", newValue);
    }

    /**
     * Returns the {@code max} property (never less than min).
     * @return the {@code max} property
     */
    @JsxGetter
    public double getMax() {
        return Math.max(getAttributeAsDouble("max", 1), getMin());
    }

    /**
     * Sets the {@code max} property.
     * @param newValue the new value
     */
    @JsxSetter
    public void setMax(final Object newValue) {
        setDoubleAttribute("max", newValue);
    }

    /**
     * Returns the {@code low} property (defaults to min, limited to the range min..max).
     * @return the {@code low} property
     */
    @JsxGetter
    public double getLow() {
        return clamp(getAttributeAsDouble("low", getMin()));
    }

    /**
     * Sets the {@code low} property.
     * @param newValue the new value
     */
    @JsxSetter
    public void setLow(final Object newValue) {
        setDoubleAttribute("low", newValue);
    }

    /**
     * Returns the {@code high} property (defaults to max, limited to the range low..max).
     * @return the {@code high} property
     */
    @JsxGetter
    public double getHigh() {
        final double high = getAttributeAsDouble("high", getMax());
        final double low = getLow();
        if (high < low) {
            return low;
        }
        return Math.min(high, getMax());
    }

    /**
     * Sets the {@code high} property.
     * @param newValue the new value
     */
    @JsxSetter
    public void setHigh(final Object newValue) {
        setDoubleAttribute("high", newValue);
    }

    /**
     * Returns the {@code optimum} property (defaults to the midpoint between min and max,
     * limited to the range min..max).
     * @return the {@code optimum} property
     */
    @JsxGetter
    public double getOptimum() {
        final double min = getMin();
        final double max = getMax();
        return clamp(getAttributeAsDouble("optimum", min + (max - min) / 2));
    }

    /**
     * Sets the {@code optimum} property.
     * @param newValue the new value
     */
    @JsxSetter
    public void setOptimum(final Object newValue) {
        setDoubleAttribute("optimum", newValue);
    }

    private double clamp(final double value) {
        final double min = getMin();
        if (value < min) {
            return min;
        }
        return Math.min(value, getMax());
    }

    private void setDoubleAttribute(final String attributeName, final Object newValue) {
        final double value = toFiniteDouble(newValue);
        getDomNodeOrDie().setAttribute(attributeName, JavaScriptEngine.toString(value));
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
