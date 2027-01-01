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

import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF_ESR;

import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.html.DomNode;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.host.Window;

/**
 * JavaScript object representing a UI event. For general information on which properties and functions should be
 * supported, see <a href="http://www.w3.org/TR/DOM-Level-3-Events/events.html#Events-UIEvent">DOM Level 3 Events</a>.
 *
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
@JsxClass
public class UIEvent extends Event {

    /** Constant. */
    @JsxConstant({FF, FF_ESR})
    public static final int SCROLL_PAGE_DOWN = 0x8000;

    /** Constant. */
    @JsxConstant({FF, FF_ESR})
    public static final int SCROLL_PAGE_UP = 0xFFFF8000;

    /** Specifies some detail information about the event. */
    private long detail_;

    /** Specifies some view information about the event. */
    private Object view_;
    private static final Object NO_VIEW = new Object();

    /**
     * Creates a new UI event instance.
     */
    public UIEvent() {
        super();
    }

    /**
     * JavaScript constructor.
     *
     * @param type the event type
     * @param details the event details (optional)
     */
    @JsxConstructor(requiredArguments = 1)
    @Override
    public void jsConstructor(final String type, final ScriptableObject details) {
        super.jsConstructor(type, details);

        view_ = NO_VIEW;
        detail_ = 0;
        if (details != null && !JavaScriptEngine.isUndefined(details)) {
            final Object detail = details.get("detail", details);
            if (!isMissingOrUndefined(detail)) {
                detail_ = JavaScriptEngine.toInt32(detail);
            }

            final Object view = details.get("view", details);
            if (view instanceof Window) {
                view_ = view;
            }
            else if (NOT_FOUND != view) {
                throw JavaScriptEngine.typeError("View must be a window.");
            }
        }
    }

    /**
     * Creates a new UI event instance.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     */
    public UIEvent(final DomNode domNode, final String type) {
        super(domNode, type);
        // UI events fired by the browser are composed; scroll isn't
        setComposed(!TYPE_SCROLL.equals(type));
    }

    /**
     * Creates a new event instance.
     * @param target the event target
     * @param type the event type
     */
    public UIEvent(final EventTarget target, final String type) {
        super(target, type);
        setComposed(!TYPE_SCROLL.equals(type));
    }

    /**
     * Returns some detail information about the event, depending on the event type. For mouse events,
     * the detail property indicates how many times the mouse has been clicked in the same location for
     * this event.
     *
     * @return some detail information about the event, depending on the event type
     */
    @JsxGetter
    public long getDetail() {
        return detail_;
    }

    /**
     * Sets the detail information for this event.
     *
     * @param detail the detail information for this event
     */
    protected void setDetail(final long detail) {
        detail_ = detail;
    }

    /**
     * Returns the view from which the event was generated. In browsers, this is the originating window.
     *
     * @return the view from which the event was generated
     */
    @JsxGetter
    public Window getView() {
        if (view_ == NO_VIEW) {
            return null;
        }
        if (view_ != null) {
            return (Window) view_;
        }
        return getWindow();
    }

    /**
     * Implementation of the DOM Level 3 Event method for initializing the UI event.
     *
     * @param type the event type
     * @param bubbles can the event bubble
     * @param cancelable can the event be canceled
     * @param view the view to use for this event
     * @param detail the detail to set for the event
     */
    @JsxFunction(length = 1)
    public void initUIEvent(
            final String type,
            final boolean bubbles,
            final boolean cancelable,
            final Object view,
            final int detail) {
        if (isDispatched()) {
            return;
        }

        initEvent(type, bubbles, cancelable);
        // Ignore the view parameter; we always use the window.
        setDetail(detail);
    }

    /**
     * Returns the button or key associated with this event.
     *
     * @return the mouse button that was pressed, or the numeric {@code keyCode}
     *         or character {@code charCode} of the key that was pressed
     */
    @JsxGetter
    public int getWhich() {
        return 0;
    }

    /**
     * Returns the horizontal coordinate of the event relative to the current layer.
     *
     * @return the horizontal coordinate, 0 if this is not a mouse event
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/UIEvent/layerX">MDN Documentation</a>
     */
    @JsxGetter({FF, FF_ESR})
    public int getLayerX() {
        return 0;
    }

    /**
     * Returns the vertical coordinate of the event relative to the current layer.
     *
     * @return the vertical coordinate, 0 if this is not a mouse event
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/UIEvent/layerY">MDN Documentation</a>
     */
    @JsxGetter({FF, FF_ESR})
    public int getLayerY() {
        return 0;
    }

    /**
     * Implements {@code getModifierState()} of {@link KeyboardEvent} and {@link MouseEvent}.
     *
     * @param event the event the function is called for
     * @param args the arguments of the call
     * @param shiftKey whether the shift key is pressed
     * @param ctrlKey whether the control key is pressed
     * @param altKey whether the alt key is pressed
     * @param metaKey whether the meta key is pressed
     * @return {@code true} if the requested modifier is active
     */
    static boolean getModifierState(final String event, final Object[] args,
            final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final boolean metaKey) {
        if (args.length < 1) {
            throw JavaScriptEngine.typeError("Failed to execute 'getModifierState' on '" + event
                    + "': 1 argument required, but only 0 present.");
        }
        return switch (JavaScriptEngine.toString(args[0])) {
            case "Shift" -> shiftKey;
            case "Control" -> ctrlKey;
            case "Alt" -> altKey;
            case "Meta" -> metaKey;
            default -> false;
        };
    }
}
