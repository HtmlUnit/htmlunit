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
package org.htmlunit.javascript.host.event;

import static org.htmlunit.BrowserVersionFeatures.EVENT_WHEEL_INIT_WHEEL_DELTA;

import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * A JavaScript object for {@code WheelEvent}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
@JsxClass
public class WheelEvent extends MouseEvent {

    /** Constant for {@code DOM_DELTA_PIXEL}. */
    @JsxConstant
    public static final int DOM_DELTA_PIXEL = 0;
    /** Constant for {@code DOM_DELTA_LINE}. */
    @JsxConstant
    public static final int DOM_DELTA_LINE = 1;
    /** Constant for {@code DOM_DELTA_PAGE}. */
    @JsxConstant
    public static final int DOM_DELTA_PAGE = 2;

    private double deltaX_;
    private double deltaY_;
    private double deltaZ_;
    private int deltaMode_ = DOM_DELTA_PIXEL;
    private int wheelDeltaX_;
    private int wheelDeltaY_;

    /**
     * JavaScript constructor.
     *
     * @param type the event type
     * @param details the event details (optional)
     */
    @Override
    @JsxConstructor(requiredArguments = 1)
    public void jsConstructor(final String type, final ScriptableObject details) {
        super.jsConstructor(type, details);

        if (details == null || JavaScriptEngine.isUndefined(details)) {
            return;
        }

        deltaX_ = readDelta(details, "deltaX");
        deltaY_ = readDelta(details, "deltaY");
        deltaZ_ = readDelta(details, "deltaZ");

        final Object deltaMode = ScriptableObject.getProperty(details, "deltaMode");
        if (!isMissingOrUndefined(deltaMode)) {
            deltaMode_ = JavaScriptEngine.toInt32(deltaMode);
        }

        if (getBrowserVersion().hasFeature(EVENT_WHEEL_INIT_WHEEL_DELTA)) {
            // the deprecated wheelDelta is part of the init dictionary also;
            // blink does not change the sign if only the delta is provided
            wheelDeltaX_ = (int) deltaX_;
            wheelDeltaY_ = (int) deltaY_;

            final Object wheelDeltaX = ScriptableObject.getProperty(details, "wheelDeltaX");
            if (!isMissingOrUndefined(wheelDeltaX) && JavaScriptEngine.toInt32(wheelDeltaX) != 0) {
                wheelDeltaX_ = JavaScriptEngine.toInt32(wheelDeltaX);
                deltaX_ = -wheelDeltaX_;
            }

            final Object wheelDeltaY = ScriptableObject.getProperty(details, "wheelDeltaY");
            if (!isMissingOrUndefined(wheelDeltaY) && JavaScriptEngine.toInt32(wheelDeltaY) != 0) {
                wheelDeltaY_ = JavaScriptEngine.toInt32(wheelDeltaY);
                deltaY_ = -wheelDeltaY_;
            }
        }
        else {
            // Firefox changes the sign; the factor 3 is only used for events not created by a script
            wheelDeltaX_ = -roundHalfAwayFromZero(deltaX_);
            wheelDeltaY_ = -roundHalfAwayFromZero(deltaY_);
        }
    }

    /**
     * Rounds the value; in contrast to {@link Math#round(double)} -2.5 is rounded to -3.
     *
     * @param value the value to round
     * @return the rounded value
     */
    private static int roundHalfAwayFromZero(final double value) {
        return (int) (Math.signum(value) * Math.round(Math.abs(value)));
    }

    private static double readDelta(final ScriptableObject details, final String name) {
        final Object value = ScriptableObject.getProperty(details, name);
        if (isMissingOrUndefined(value)) {
            return 0;
        }
        final double delta = JavaScriptEngine.toNumber(value);
        if (!Double.isFinite(delta)) {
            throw JavaScriptEngine.typeError("Failed to construct 'WheelEvent': Failed to read the '" + name
                    + "' property from 'WheelEventInit': The provided double value is non-finite.");
        }
        return delta;
    }

    /**
     * Returns the horizontal scroll amount in the {@code deltaMode} unit.
     *
     * @return the value of the property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WheelEvent/deltaX">MDN Documentation</a>
     */
    @JsxGetter
    public double getDeltaX() {
        return deltaX_;
    }

    /**
     * Returns the vertical scroll amount in the {@code deltaMode} unit.
     *
     * @return the value of the property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WheelEvent/deltaY">MDN Documentation</a>
     */
    @JsxGetter
    public double getDeltaY() {
        return deltaY_;
    }

    /**
     * Returns the scroll amount for the z-axis in the {@code deltaMode} unit.
     *
     * @return the value of the property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WheelEvent/deltaZ">MDN Documentation</a>
     */
    @JsxGetter
    public double getDeltaZ() {
        return deltaZ_;
    }

    /**
     * Returns the unit of the delta values.
     *
     * @return the value of the property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WheelEvent/deltaMode">MDN Documentation</a>
     */
    @JsxGetter
    public int getDeltaMode() {
        return deltaMode_;
    }

    /**
     * Returns the scroll amount (deprecated); the vertical one if both are available.
     *
     * @return the value of the property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WheelEvent/wheelDelta">MDN Documentation</a>
     */
    @JsxGetter
    public int getWheelDelta() {
        return wheelDeltaY_ == 0 ? wheelDeltaX_ : wheelDeltaY_;
    }

    /**
     * Returns the horizontal scroll amount (deprecated).
     *
     * @return the value of the property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WheelEvent/wheelDeltaX">MDN Documentation</a>
     */
    @JsxGetter
    public int getWheelDeltaX() {
        return wheelDeltaX_;
    }

    /**
     * Returns the vertical scroll amount (deprecated).
     *
     * @return the value of the property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/WheelEvent/wheelDeltaY">MDN Documentation</a>
     */
    @JsxGetter
    public int getWheelDeltaY() {
        return wheelDeltaY_;
    }
}
