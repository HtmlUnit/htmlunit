/*
 * Copyright (c) 2002-2027 Gargoyle Software Inc.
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

import java.util.ArrayList;
import java.util.List;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.NativeObject;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomNode;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * JavaScript object representing a {@code PointerEvent}.
 * @see <a href="http://www.w3.org/TR/pointerevents/">W3C Spec</a>
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/PointerEvent">MDN</a>
 *
 * @author Frank Danek
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
@JsxClass
public class PointerEvent extends MouseEvent {

    /** The id of the mouse, the only pointer supported. */
    public static final int POINTER_ID_MOUSE = 1;

    private int pointerId_;
    private int width_;
    private int height_;
    private double pressure_;
    private int tiltX_;
    private int tiltY_;
    private double altitudeAngle_;
    private double azimuthAngle_;
    private String pointerType_ = "";
    private boolean isPrimary_;

    /** The events merged into this one, {@code null} if not initialized. */
    private List<PointerEvent> coalescedEvents_;
    private List<PointerEvent> predictedEvents_ = new ArrayList<>();

    /**
     * Default constructor.
     */
    public PointerEvent() {
        super();
    }

    /**
     * JavaScript constructor.
     * @param cx the current context
     * @param scope the scope
     * @param args the arguments to the WebSocket constructor
     * @param ctorObj the function object
     * @param inNewExpr Is new or not
     * @return the java object to allow JavaScript to access
     */
    @JsxConstructor(requiredArguments = 1)
    @SuppressWarnings("PMD.UseUnderscoresInNumericLiterals") // the angles are the values of the browsers
    public static Scriptable jsConstructor(final Context cx, final VarScope scope,
            final Object[] args, final Function ctorObj, final boolean inNewExpr) {
        final PointerEvent event = new PointerEvent();
        event.setIsTrusted(false);

        event.setBubbles(false);
        event.setCancelable(false);

        event.altitudeAngle_ = Math.PI / 2d;

        if (args.length != 0) {
            event.setType(JavaScriptEngine.toString(args[0]));
            event.width_ = 1;
            event.height_ = 1;
        }

        if (args.length > 1) {
            final NativeObject object = (NativeObject) args[1];
            // reads the members of the MouseEventInit
            event.jsConstructor(event.getType(), object);

            event.pointerId_ = (int) getValue(object, "pointerId", event.pointerId_);
            event.width_ = (int) getValue(object, "width", event.width_);
            event.height_ = (int) getValue(object, "height", event.height_);
            event.pressure_ = (double) getValue(object, "pressure", event.pressure_);
            event.tiltX_ = (int) getValue(object, "tiltX", event.tiltX_);
            event.tiltY_ = (int) getValue(object, "tiltY", event.tiltY_);
            event.pointerType_ = (String) getValue(object, "pointerType", event.pointerType_);
            event.isPrimary_ = (boolean) getValue(object, "isPrimary", event.isPrimary_);

            event.coalescedEvents_ = readEvents(scope, object, "coalescedEvents");
            event.predictedEvents_ = readEvents(scope, object, "predictedEvents");

            if (object.has("tiltX", object) || object.has("tiltY", object)) {
                event.altitudeAngle_ = 1.4105561004354874;
                event.azimuthAngle_ = 0.8628261898537035;
            }
        }
        return event;
    }

    private static List<PointerEvent> readEvents(final VarScope scope, final ScriptableObject object,
            final String name) {
        final List<PointerEvent> events = new ArrayList<>();
        final Object value = ScriptableObject.getProperty(object, name);
        if (value == NOT_FOUND || JavaScriptEngine.isUndefined(value)) {
            return events;
        }

        if (!(value instanceof Scriptable scriptable)
                || !JavaScriptEngine.iterate(Context.getCurrentContext(), scope, scriptable, elem -> {
                    if (!(elem instanceof PointerEvent pointerEvent)) {
                        throw JavaScriptEngine.typeError("Failed to construct 'PointerEvent': Failed to read the '"
                                + name + "' property from 'PointerEventInit': "
                                + "Failed to convert value to 'PointerEvent'.");
                    }
                    events.add(pointerEvent);
                })) {
            throw JavaScriptEngine.typeError("Failed to construct 'PointerEvent': Failed to read the '"
                    + name + "' property from 'PointerEventInit': "
                    + "The provided value cannot be converted to a sequence.");
        }
        return events;
    }

    private static Object getValue(final ScriptableObject object, final String name, final Object defaulValue) {
        Object value = object.get(name);
        if (value == null) {
            value = defaulValue;
        }
        else {
            if (defaulValue instanceof String) {
                value = String.valueOf(value);
            }
            else if (defaulValue instanceof Double) {
                value = JavaScriptEngine.toNumber(value);
            }
            else if (defaulValue instanceof Number) {
                value = (int) JavaScriptEngine.toNumber(value);
            }
            else {
                value = JavaScriptEngine.toBoolean(value);
            }
        }
        return value;
    }

    /**
     * Creates a new event instance.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     * @param shiftKey true if SHIFT is pressed
     * @param ctrlKey true if CTRL is pressed
     * @param altKey true if ALT is pressed
     * @param detail the detail value
     * @param button the button code, must be {@link #BUTTON_LEFT}, {@link #BUTTON_MIDDLE} or {@link #BUTTON_RIGHT}
     */
    public PointerEvent(final DomNode domNode, final String type, final boolean shiftKey,
            final boolean ctrlKey, final boolean altKey, final int button, final int detail) {
        super(domNode, type, shiftKey, ctrlKey, altKey, button, detail);

        pointerId_ = POINTER_ID_MOUSE;
        width_ = 1;
        height_ = 1;
        pointerType_ = "mouse";
        isPrimary_ = true;
        altitudeAngle_ = Math.PI / 2d;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void initByClickMethod() {
        super.initByClickMethod();
        removePointer();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void initByLabel(final MouseEvent labelEvent) {
        super.initByLabel(labelEvent);

        if (labelEvent instanceof PointerEvent pointerEvent) {
            pointerId_ = pointerEvent.pointerId_;
            pointerType_ = pointerEvent.pointerType_;
            isPrimary_ = pointerEvent.isPrimary_;
        }
        else {
            removePointer();
        }
    }

    /**
     * There is no pointing device; the id -1 is reserved for this.
     */
    private void removePointer() {
        pointerId_ = -1;
        pointerType_ = "";
        isPrimary_ = false;
    }

    /**
     * Returns the pointer identifier.
     *
     * @return the pointer identifier
     */
    @JsxGetter
    public long getPointerId() {
        return pointerId_;
    }

    /**
     * Returns the pointer contact width.
     *
     * @return the pointer contact width
     */
    @JsxGetter
    public long getWidth() {
        return width_;
    }

    /**
     * Returns the pointer contact height.
     *
     * @return the pointer contact height
     */
    @JsxGetter
    public long getHeight() {
        return height_;
    }

    /**
     * Returns the normalized pointer pressure.
     *
     * @return the normalized pointer pressure
     */
    @JsxGetter
    public double getPressure() {
        return pressure_;
    }

    /**
     * Sets the normalized pointer pressure.
     *
     * @param pressure the normalized pointer pressure
     */
    public void setPressure(final double pressure) {
        pressure_ = pressure;
    }

    /**
     * Returns the pointer tilt along the X axis.
     *
     * @return the pointer tilt along the X axis
     */
    @JsxGetter
    public long getTiltX() {
        return tiltX_;
    }

    /**
     * Returns the pointer tilt along the Y axis.
     *
     * @return the pointer tilt along the Y axis
     */
    @JsxGetter
    public long getTiltY() {
        return tiltY_;
    }

    /**
     * Returns the pointer type.
     *
     * @return the pointer type
     */
    @JsxGetter
    public String getPointerType() {
        return pointerType_;
    }

    /**
     * Returns whether this is the primary pointer.
     *
     * @return whether this is the primary pointer
     */
    @JsxGetter(propertyName = "isPrimary")
    public boolean isPrimary_js() {
        return isPrimary_;
    }

    /**
     * Returns the pointer altitude angle.
     *
     * @return the pointer altitude angle
     */
    @JsxGetter
    public double getAltitudeAngle() {
        return altitudeAngle_;
    }

    /**
     * Returns the pointer azimuth angle.
     *
     * @return the pointer azimuth angle
     */
    @JsxGetter
    public double getAzimuthAngle() {
        return azimuthAngle_;
    }

    /**
     * Returns the persistent device identifier.
     *
     * @return the persistent device identifier
     */
    @JsxGetter
    public double getPersistentDeviceId() {
        // dummy but valid regarding the spec
        // https://w3c.github.io/pointerevents/#dom-pointerevent-persistentdeviceid
        return 0d;
    }

    /**
     * Returns the events merged into this one. HtmlUnit never merges events, therefore this is a
     * single event for pointermove and an empty array for all others.
     *
     * @return the events merged into this one
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/PointerEvent/getCoalescedEvents">
     *     MDN Documentation</a>
     */
    @JsxFunction
    public Scriptable getCoalescedEvents() {
        if (coalescedEvents_ == null) {
            coalescedEvents_ = new ArrayList<>();
            if (isIsTrusted() && TYPE_POINTERMOVE.equals(getType())) {
                coalescedEvents_.add(createCoalescedEvent());
            }
        }
        return JavaScriptEngine.newArray(getParentScope(), coalescedEvents_.toArray());
    }

    private PointerEvent createCoalescedEvent() {
        final EventTarget target = (EventTarget) getTarget();
        final PointerEvent event = new PointerEvent(target.getDomNodeOrDie(), getType(),
                isShiftKey(), isCtrlKey(), isAltKey(), BUTTON_LEFT, (int) getDetail());
        event.setButton(getButton());
        event.setButtons(getButtons());
        event.setPressure(pressure_);
        event.setPositionSource(this);
        event.setTarget(target);
        event.setBubbles(false);
        event.setCancelable(false);
        return event;
    }

    /**
     * Returns the events the browser expects to follow this one.
     *
     * @return the predicted events; only available for events created by a script
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/PointerEvent/getPredictedEvents">
     *     MDN Documentation</a>
     */
    @JsxFunction
    public Scriptable getPredictedEvents() {
        return JavaScriptEngine.newArray(getParentScope(), predictedEvents_.toArray());
    }
}
