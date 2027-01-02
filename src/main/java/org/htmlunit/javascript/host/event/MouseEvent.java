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

import static org.htmlunit.BrowserVersionFeatures.EVENT_MOUSE_CREATED_BY_SCRIPT_LAYER_ZERO;
import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF_ESR;

import java.util.ArrayList;

import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.css.StyleAttributes;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.FrameWindow;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.html.HTMLElement;

/**
 * JavaScript object representing a Mouse Event.
 * For general information on which properties and functions should be supported, see
 * <a href="http://www.w3.org/TR/DOM-Level-2-Events/events.html#Events-MouseEvent">DOM Level 2 Events</a>.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
@JsxClass
public class MouseEvent extends UIEvent {

    /** Constant for {@code MOZ_SOURCE_UNKNOWN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int MOZ_SOURCE_UNKNOWN = 0;
    /** Constant for {@code MOZ_SOURCE_MOUSE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int MOZ_SOURCE_MOUSE = 1;
    /** Constant for {@code MOZ_SOURCE_PEN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int MOZ_SOURCE_PEN = 2;
    /** Constant for {@code MOZ_SOURCE_ERASER}. */
    @JsxConstant({FF, FF_ESR})
    public static final int MOZ_SOURCE_ERASER = 3;
    /** Constant for {@code MOZ_SOURCE_CURSOR}. */
    @JsxConstant({FF, FF_ESR})
    public static final int MOZ_SOURCE_CURSOR = 4;
    /** Constant for {@code MOZ_SOURCE_TOUCH}. */
    @JsxConstant({FF, FF_ESR})
    public static final int MOZ_SOURCE_TOUCH = 5;
    /** Constant for {@code MOZ_SOURCE_KEYBOARD}. */
    @JsxConstant({FF, FF_ESR})
    public static final int MOZ_SOURCE_KEYBOARD = 6;

    /** The click event type, triggered by {@code onclick} event handlers. */
    public static final String TYPE_CLICK = "click";

    /** The dblclick event type, triggered by {@code ondblclick} event handlers. */
    public static final String TYPE_DBL_CLICK = "dblclick";

    /** The mouse over event type, triggered by {@code onmouseover} event handlers. */
    public static final String TYPE_MOUSE_OVER = "mouseover";

    /** The mouse move event type, triggered by {@code onmousemove} event handlers. */
    public static final String TYPE_MOUSE_MOVE = "mousemove";

    /** The mouse out event type, triggered by {@code onmouseout} event handlers. */
    public static final String TYPE_MOUSE_OUT = "mouseout";

    /** The mouse down event type, triggered by {@code onmousedown} event handlers. */
    public static final String TYPE_MOUSE_DOWN = "mousedown";

    /** The mouse up event type, triggered by {@code onmouseup} event handlers. */
    public static final String TYPE_MOUSE_UP = "mouseup";

    /** The context menu event type, triggered by {@code oncontextmenu} event handlers. */
    public static final String TYPE_CONTEXT_MENU = "contextmenu";

    /** The code for left mouse button. */
    public static final int BUTTON_LEFT = 0;

    /** The code for middle mouse button. */
    public static final int BUTTON_MIDDLE = 1;

    /** The code for right mouse button. */
    public static final int BUTTON_RIGHT = 2;

    /** The event's screen coordinates; initially {@code null} and lazily initialized for performance reasons. */
    private Integer screenX_;
    private Integer screenY_;

    /** The event's client coordinates; initially {@code null} and lazily initialized for performance reasons. */
    private Integer clientX_;
    private Integer clientY_;

    /** True if there is no position because the event is created by element.click(). */
    private boolean positionless_;

    /** The element used for the position, {@code null} if this is the target. */
    private HTMLElement positionElement_;

    /** The event forwarded by a label; the position is the same. */
    private MouseEvent positionSource_;

    /** The button code according to W3C (0: left button, 1: middle button, 2: right button). */
    private int button_;

    /** The buttons being depressed (if any) when the mouse event was fired. */
    private int buttons_;

    private int movementX_;
    private int movementY_;

    /** The element the pointer comes from or goes to (depends on the event type). */
    private EventTarget relatedTarget_;

    /** Switch to disable label handling if we already processing the event triggered from label processing. */
    private boolean processLabelAfterBubbling_ = true;

    /** Whether or not the "meta" key was pressed during the firing of the event. */
    private boolean metaKey_;

    /**
     * Used to build the prototype.
     */
    public MouseEvent() {
        super();
        screenX_ = Integer.valueOf(0);
        screenY_ = Integer.valueOf(0);
        clientX_ = Integer.valueOf(0);
        clientY_ = Integer.valueOf(0);
        setDetail(1);
    }

    /**
     * JavaScript constructor.
     *
     * @param type the event type
     * @param details the event details (optional)
     */
    @Override
    @JsxConstructor(requiredArguments = 1)
    public void jsConstructor(final String type, final ScriptableObject details) {
        super.jsConstructor(JavaScriptEngine.toString(type), details);
        if (details != null && !JavaScriptEngine.isUndefined(details)) {
            final Object screenX = details.get("screenX", details);
            if (NOT_FOUND != screenX) {
                screenX_ = JavaScriptEngine.toInt32(screenX);
            }

            final Object screenY = details.get("screenY", details);
            if (NOT_FOUND != screenY) {
                screenY_ = JavaScriptEngine.toInt32(screenY);
            }

            final Object clientX = details.get("clientX", details);
            if (NOT_FOUND != clientX) {
                clientX_ = JavaScriptEngine.toInt32(clientX);
            }

            final Object clientY = details.get("clientY", details);
            if (NOT_FOUND != clientY) {
                clientY_ = JavaScriptEngine.toInt32(clientY);
            }

            final Object movementX = details.get("movementX", details);
            if (!isMissingOrUndefined(movementX)) {
                movementX_ = JavaScriptEngine.toInt32(movementX);
            }

            final Object movementY = details.get("movementY", details);
            if (!isMissingOrUndefined(movementY)) {
                movementY_ = JavaScriptEngine.toInt32(movementY);
            }

            relatedTarget_ = readRelatedTarget(details, "MouseEvent");

            final Object button = details.get("button", details);
            if (NOT_FOUND != button) {
                button_ = JavaScriptEngine.toInt32(button);
            }

            final Object buttons = details.get("buttons", details);
            if (NOT_FOUND != buttons) {
                buttons_ = JavaScriptEngine.toInt32(buttons);
            }

            setAltKey(JavaScriptEngine.toBoolean(details.get("altKey")));
            setCtrlKey(JavaScriptEngine.toBoolean(details.get("ctrlKey")));
            setMetaKey(JavaScriptEngine.toBoolean(details.get("metaKey")));
            setShiftKey(JavaScriptEngine.toBoolean(details.get("shiftKey")));
        }
    }

    /**
     * Creates a new event instance.
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     * @param shiftKey true if SHIFT is pressed
     * @param ctrlKey true if CTRL is pressed
     * @param altKey true if ALT is pressed
     * @param button the button code, must be {@link #BUTTON_LEFT}, {@link #BUTTON_MIDDLE} or {@link #BUTTON_RIGHT}
     * @param detail the detail value
     */
    public MouseEvent(final DomNode domNode, final String type, final boolean shiftKey,
        final boolean ctrlKey, final boolean altKey, final int button, final int detail) {

        super(domNode, type);
        setShiftKey(shiftKey);
        setCtrlKey(ctrlKey);
        setAltKey(altKey);

        if (button != BUTTON_LEFT && button != BUTTON_MIDDLE && button != BUTTON_RIGHT) {
            throw new IllegalArgumentException("Invalid button code: " + button);
        }
        button_ = button;

        setDetail(detail);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Marks this event as created by the {@code click()} method of an element. There is no pointing
     * device involved, therefore the event has no position and no click count.
     */
    public void initByClickMethod() {
        positionless_ = true;
        clientX_ = 0;
        clientY_ = 0;
        screenX_ = 0;
        screenY_ = 0;
        setDetail(0);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Marks this event as created by a label; the label forwards the click to the labeled element.
     *
     * @param labelEvent the click event of the label
     */
    public void initByLabel(final MouseEvent labelEvent) {
        if (!labelEvent.isIsTrusted()
                && getBrowserVersion().hasFeature(EVENT_MOUSE_CREATED_BY_SCRIPT_LAYER_ZERO)) {
            // the position provided by a script is not forwarded
            clientX_ = 0;
            clientY_ = 0;
            screenX_ = 0;
            screenY_ = 0;
        }
        else {
            positionSource_ = labelEvent;
        }
        setMetaKey(labelEvent.isMetaKey());
        setDetail(labelEvent instanceof PointerEvent ? (int) labelEvent.getDetail() : 0);
    }

    /**
     * Uses the position of another event.
     *
     * @param event the event with the position
     */
    void setPositionSource(final MouseEvent event) {
        positionSource_ = event;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the element the pointer is over, if this is not the target of the event
     * (e.g. because another element has captured the pointer).
     *
     * @param element the element used to calculate the position
     */
    public void setPositionElement(final HTMLElement element) {
        positionElement_ = element;
    }

    private HTMLElement getPositionElement() {
        if (positionElement_ != null) {
            return positionElement_;
        }
        // e.g. svg elements don't have a position
        return getTarget() instanceof HTMLElement target ? target : null;
    }

    private int calculateClientX() {
        final HTMLElement element = getPositionElement();
        return element == null ? 0
                : calculateCenter(element.getPosX(), element.getOffsetWidth(), element.getWindow().getInnerWidth());
    }

    private int calculateClientY() {
        final HTMLElement element = getPositionElement();
        return element == null ? 0
                : calculateCenter(element.getPosY(), element.getOffsetHeight(), element.getWindow().getInnerHeight());
    }

    /**
     * Returns the center of the visible part of the element, this is the position used by WebDriver also.
     */
    private static int calculateCenter(final int position, final int size, final int windowSize) {
        final int start = Math.max(position, 0);
        final int end = Math.min(position + size, windowSize);
        if (start < end) {
            return start + (end - start) / 2;
        }
        return position + size / 2;
    }

    private int getWindowOffsetX() {
        final HTMLElement element = getPositionElement();
        if (element == null) {
            return 0;
        }

        int offset = 0;
        WebWindow webWindow = element.getWindow().getWebWindow();
        while (webWindow instanceof FrameWindow frameWindow) {
            final HTMLElement frame = frameWindow.getFrameElement().getScriptableObject();
            offset += frame.getPosX() + frame.getClientLeft();
            webWindow = frameWindow.getParentWindow();
        }
        return offset + getWindowBorder(webWindow);
    }

    private int getWindowOffsetY() {
        final HTMLElement element = getPositionElement();
        if (element == null) {
            return 0;
        }

        int offset = 0;
        WebWindow webWindow = element.getWindow().getWebWindow();
        while (webWindow instanceof FrameWindow frameWindow) {
            final HTMLElement frame = frameWindow.getFrameElement().getScriptableObject();
            offset += frame.getPosY() + frame.getClientTop();
            webWindow = frameWindow.getParentWindow();
        }
        // the toolbars are at the top
        return offset + Math.max(0, webWindow.getOuterHeight() - webWindow.getInnerHeight()
                                        - getWindowBorder(webWindow));
    }

    private static int getWindowBorder(final WebWindow webWindow) {
        return Math.max(0, (webWindow.getOuterWidth() - webWindow.getInnerWidth()) / 2);
    }

    /**
     * The horizontal coordinate at which the event occurred relative to the DOM implementation's client area.
     * @return the horizontal coordinate
     */
    @JsxGetter
    public int getClientX() {
        if (clientX_ == null) {
            clientX_ = positionSource_ == null ? calculateClientX() : positionSource_.getClientX();
        }
        return clientX_.intValue();
    }

    /**
     * Sets the clientX value.
     * @param value the clientX value
     */
    public void setClientX(final int value) {
        clientX_ = value;
    }

    /**
     * The horizontal coordinate at which the event occurred relative to the origin of the screen
     * coordinate system. The value of this attribute is initialized lazily, in order to optimize
     * performance (it requires CSS parsing).
     *
     * @return the horizontal coordinate
     */
    @JsxGetter
    public int getScreenX() {
        if (screenX_ == null && positionSource_ != null) {
            screenX_ = positionSource_.getScreenX();
        }
        if (screenX_ == null) {
            screenX_ = getClientX() + getWindowOffsetX();
        }
        return screenX_.intValue();
    }

    /**
     * Returns the horizontal coordinate of the event relative to whole document.
     * @return the horizontal coordinate
     * @see <a href="https://developer.mozilla.org/en-US/docs/DOM/event.pageX">Mozilla doc</a>
     */
    @JsxGetter
    public int getPageX() {
        if (isPageZero()) {
            return 0;
        }
        final Window view = getView();
        return view == null ? getClientX() : getClientX() + view.getPageXOffset();
    }

    /**
     * The vertical coordinate at which the event occurred relative to the DOM implementation's client area.
     * @return the horizontal coordinate
     */
    @JsxGetter
    public int getClientY() {
        if (clientY_ == null) {
            clientY_ = positionSource_ == null ? calculateClientY() : positionSource_.getClientY();
        }
        return clientY_.intValue();
    }

    /**
     * Sets the clientY value.
     * @param value the clientY value
     */
    public void setClientY(final int value) {
        clientY_ = value;
    }

    /**
     * The vertical coordinate at which the event occurred relative to the origin of the screen
     * coordinate system. The value of this attribute is initialized lazily, in order to optimize
     * performance (it requires CSS parsing).
     *
     * @return the vertical coordinate
     */
    @JsxGetter
    public int getScreenY() {
        if (screenY_ == null && positionSource_ != null) {
            screenY_ = positionSource_.getScreenY();
        }
        if (screenY_ == null) {
            screenY_ = getClientY() + getWindowOffsetY();
        }
        return screenY_.intValue();
    }

    /**
     * Returns the vertical coordinate of the event relative to the whole document.
     * @return the vertical coordinate
     * @see <a href="https://developer.mozilla.org/en-US/docs/DOM/event.pageY">Mozilla doc</a>
     */
    @JsxGetter
    public int getPageY() {
        if (isPageZero()) {
            return 0;
        }
        final Window view = getView();
        return view == null ? getClientY() : getClientY() + view.getPageYOffset();
    }

    /**
     * Alias for {@code clientX}.
     *
     * @return the horizontal coordinate
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/x">MDN Documentation</a>
     */
    @JsxGetter
    public int getX() {
        return getClientX();
    }

    /**
     * Alias for {@code clientY}.
     *
     * @return the vertical coordinate
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/y">MDN Documentation</a>
     */
    @JsxGetter
    public int getY() {
        return getClientY();
    }

    /**
     * Returns the difference in {@code screenX} between this and the previous {@code mousemove} event.
     *
     * @return the movement; 0 if not provided by a script
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/movementX">MDN Documentation</a>
     */
    @JsxGetter
    public int getMovementX() {
        return movementX_;
    }

    /**
     * Returns the difference in {@code screenY} between this and the previous {@code mousemove} event.
     *
     * @return the movement; 0 if not provided by a script
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/movementY">MDN Documentation</a>
     */
    @JsxGetter
    public int getMovementY() {
        return movementY_;
    }

    /**
     * Returns the horizontal coordinate of the event relative to the padding edge of the target.
     *
     * @return the horizontal coordinate
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/offsetX">MDN Documentation</a>
     */
    @JsxGetter
    public int getOffsetX() {
        if (positionless_) {
            return 0;
        }
        if (getTarget() instanceof HTMLElement element) {
            return getPageX() - element.getPosX() - element.getClientLeft();
        }
        return getPageX();
    }

    /**
     * Returns the vertical coordinate of the event relative to the padding edge of the target.
     *
     * @return the vertical coordinate
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/offsetY">MDN Documentation</a>
     */
    @JsxGetter
    public int getOffsetY() {
        if (positionless_) {
            return 0;
        }
        if (getTarget() instanceof HTMLElement element) {
            return getPageY() - element.getPosY() - element.getClientTop();
        }
        return getPageY();
    }

    /**
     * Returns the horizontal coordinate of the event relative to the closest positioned element.
     *
     * @return the horizontal coordinate; in Firefox 0 if the event is created by a script
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/layerX">MDN Documentation</a>
     */
    @Override
    @JsxGetter({CHROME, EDGE})
    public int getLayerX() {
        if (isLayerZero()) {
            return 0;
        }
        final HTMLElement layer = getLayer();
        return layer == null ? getPageX() : getPageX() - layer.getPosX();
    }

    /**
     * Returns the vertical coordinate of the event relative to the closest positioned element.
     *
     * @return the vertical coordinate; in Firefox 0 if the event is created by a script
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/layerY">MDN Documentation</a>
     */
    @Override
    @JsxGetter({CHROME, EDGE})
    public int getLayerY() {
        if (isLayerZero()) {
            return 0;
        }
        final HTMLElement layer = getLayer();
        return layer == null ? getPageY() : getPageY() - layer.getPosY();
    }

    /**
     * Returns whether the coordinates relative to the document are zero, also if the page is scrolled.
     *
     * @return {@code true} if there is no position and the browser ignores the scroll offset then
     */
    private boolean isPageZero() {
        return positionless_ && getBrowserVersion().hasFeature(EVENT_MOUSE_CREATED_BY_SCRIPT_LAYER_ZERO);
    }

    /**
     * Returns whether the coordinates relative to the layer are always zero.
     *
     * @return {@code true} if the browser does not support this for events created by a script
     */
    private boolean isLayerZero() {
        return !isIsTrusted() && getBrowserVersion().hasFeature(EVENT_MOUSE_CREATED_BY_SCRIPT_LAYER_ZERO);
    }

    /**
     * Returns the closest positioned element of the target.
     *
     * @return the target or the closest ancestor that is positioned, {@code null} if there is none
     */
    private HTMLElement getLayer() {
        if (getTarget() instanceof HTMLElement element) {
            for (DomNode node = element.getDomNodeOrDie(); node instanceof HtmlElement; node = node.getParentNode()) {
                final HTMLElement layer = node.getScriptableObject();
                final String position = layer.getWindow().getWebWindow()
                        .getComputedStyle((HtmlElement) node, null)
                        .getStyleAttribute(StyleAttributes.Definition.POSITION, true);
                if (!position.isEmpty() && !"static".equals(position)) {
                    return layer;
                }
            }
        }
        return null;
    }

    /**
     * Returns the secondary target of the event.
     *
     * @return the related target or {@code null}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/relatedTarget">MDN Documentation</a>
     */
    @JsxGetter
    public EventTarget getRelatedTarget() {
        return relatedTarget_;
    }

    /**
     * Returns the element the pointer comes from.
     *
     * @return the element or {@code null}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/fromElement">MDN Documentation</a>
     */
    @JsxGetter({CHROME, EDGE})
    @JsxAnyReturnType
    public Object getFromElement() {
        if (isLeaving()) {
            return getTarget();
        }
        return relatedTarget_;
    }

    /**
     * Returns the element the pointer goes to.
     *
     * @return the element or {@code null}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/toElement">MDN Documentation</a>
     */
    @JsxGetter({CHROME, EDGE})
    @JsxAnyReturnType
    public Object getToElement() {
        if (isLeaving()) {
            return relatedTarget_;
        }
        return getTarget();
    }

    private boolean isLeaving() {
        return TYPE_MOUSE_OUT.equals(getType()) || "mouseleave".equals(getType());
    }

    /**
     * Gets the button code.
     * @return the button code
     */
    @JsxGetter
    public int getButton() {
        return button_;
    }

    /**
     * Sets the button code.
     * @param value the button code
     */
    public void setButton(final int value) {
        button_ = value;
    }

    /**
     * Gets the button code.
     * @return the button code
     */
    @JsxGetter
    public int getButtons() {
        return buttons_;
    }

    /**
     * Sets the button code.
     * @param value the button code
     */
    public void setButtons(final int value) {
        buttons_ = value;
    }

    /**
     * Special for FF (old stuff from Netscape time).
     * @see <a href="http://unixpapa.com/js/mouse.html">Javascript Madness: Mouse Events</a>
     * @return the button code
     */
    @Override
    public int getWhich() {
        return button_ + 1;
    }

    /**
     * Implementation of the DOM Level 2 Event method for initializing the mouse event.
     *
     * @param type the event type
     * @param bubbles can the event bubble
     * @param cancelable can the event be canceled
     * @param view the view to use for this event
     * @param detail the detail to set for the event
     * @param screenX the initial value of screenX
     * @param screenY the initial value of screenY
     * @param clientX the initial value of clientX
     * @param clientY the initial value of clientY
     * @param ctrlKey is the control key pressed
     * @param altKey is the alt key pressed
     * @param shiftKey is the shift key pressed
     * @param metaKey is the meta key pressed
     * @param button what mouse button is pressed
     * @param relatedTarget is there a related target for the event
     */
    @JsxFunction(length = 1)
    public void initMouseEvent(
            final String type,
            final boolean bubbles,
            final boolean cancelable,
            final Object view,
            final int detail,
            final int screenX,
            final int screenY,
            final int clientX,
            final int clientY,
            final boolean ctrlKey,
            final boolean altKey,
            final boolean shiftKey,
            final boolean metaKey,
            final int button,
            final Object relatedTarget) {
        if (isDispatched()) {
            return;
        }

        initUIEvent(type, bubbles, cancelable, view, detail);
        screenX_ = Integer.valueOf(screenX);
        screenY_ = Integer.valueOf(screenY);
        clientX_ = Integer.valueOf(clientX);
        clientY_ = Integer.valueOf(clientY);
        setCtrlKey(ctrlKey);
        setAltKey(altKey);
        setShiftKey(shiftKey);
        setMetaKey(metaKey);
        button_ = button;
        relatedTarget_ = toEventTarget(relatedTarget, "Failed to execute 'initMouseEvent' on 'MouseEvent': "
                + "parameter 15 is not of type 'EventTarget'.");
    }

    /**
     * Returns the mouse event currently firing, or {@code null} if no mouse event is being processed.
     * @return the mouse event currently firing
     *
     * @deprecated as of version 6.0.0; this is no longer used by HtmlUnit
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    @SuppressWarnings("unchecked")
    public static MouseEvent getCurrentMouseEvent() {
        final Context context = Context.getCurrentContext();
        if (context != null) {
            final ArrayList<Event> events = (ArrayList<Event>) context.getThreadLocal(KEY_CURRENT_EVENT);
            if (events != null && !events.isEmpty()) {
                final int lastIdx = events.size() - 1;
                final Event lastEvent = events.get(lastIdx);
                if (lastEvent instanceof MouseEvent event) {
                    return event;
                }
            }
        }
        return null;
    }

    /**
     * Returns {@code true} if the specified event type should be managed as a mouse event.
     * @param type the type of event to check
     * @return {@code true} if the specified event type should be managed as a mouse event
     *
     * @deprecated as of version 6.0.0; this is no longer used by HtmlUnit
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public static boolean isMouseEvent(final String type) {
        return TYPE_CLICK.equals(type)
            || TYPE_MOUSE_OVER.equals(type)
            || TYPE_MOUSE_MOVE.equals(type)
            || TYPE_MOUSE_OUT.equals(type)
            || TYPE_MOUSE_DOWN.equals(type)
            || TYPE_MOUSE_UP.equals(type)
            || TYPE_CONTEXT_MENU.equals(type);
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxGetter
    public boolean isAltKey() {
        return super.isAltKey();
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxGetter
    public boolean isCtrlKey() {
        return super.isCtrlKey();
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxGetter
    public boolean isShiftKey() {
        return super.isShiftKey();
    }

    /**
     * {@inheritDoc} Overridden take care of click events.
     */
    @Override
    public boolean processLabelAfterBubbling() {
        // an event created by a script (new MouseEvent('click')) has a type string of its own
        return MouseEvent.TYPE_CLICK.equals(getType()) && processLabelAfterBubbling_;
    }

    /**
     * Disable the lable processing if we are already processing one.
     */
    public void disableProcessLabelAfterBubbling() {
        processLabelAfterBubbling_ = false;
    }

    /**
     * Returns whether or not the "meta" key was pressed during the event firing.
     * @return whether or not the "meta" key was pressed during the event firing
     */
    @JsxGetter
    public boolean isMetaKey() {
        return metaKey_;
    }

    /**
     * Sets whether the Meta key was pressed during this event.
     *
     * @param metaKey whether the Meta key was pressed during this event
     */
    protected void setMetaKey(final boolean metaKey) {
        metaKey_ = metaKey;
    }

    /**
     * Returns the current state of the specified modifier key.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method; the key value of the modifier
     *        (e.g. {@code Shift} or {@code Control})
     * @param function the function
     * @return {@code true} if the modifier is active
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MouseEvent/getModifierState">MDN</a>
     */
    @JsxFunction
    public static boolean getModifierState(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof MouseEvent event)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }
        return getModifierState("MouseEvent", args,
                event.isShiftKey(), event.isCtrlKey(), event.isAltKey(), event.isMetaKey());
    }
}
