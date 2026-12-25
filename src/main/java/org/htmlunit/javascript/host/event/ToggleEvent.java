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

import static org.htmlunit.BrowserVersionFeatures.EVENT_TOGGLE_SOURCE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;

import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.host.Element;

/**
 * A JavaScript object for {@code ToggleEvent}.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ToggleEvent">MDN Documentation</a>
 */
@JsxClass
public class ToggleEvent extends Event {

    private String oldState_ = "";
    private String newState_ = "";
    private Element source_;

    /**
     * Default constructor.
     */
    public ToggleEvent() {
        super();
    }

    /**
     * Creates a new event fired by the browser.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     * @param cancelable whether the event is cancelable
     * @param oldState the old state ({@code open} or {@code closed})
     * @param newState the new state ({@code open} or {@code closed})
     * @param source the control that triggered the change; may be {@code null}
     */
    public ToggleEvent(final DomNode domNode, final String type, final boolean cancelable,
            final String oldState, final String newState, final DomElement source) {
        super(domNode, type);
        setBubbles(false);
        setCancelable(cancelable);
        oldState_ = oldState;
        newState_ = newState;
        if (source != null) {
            source_ = source.getScriptableObject();
        }
    }

    /**
     * JavaScript constructor.
     *
     * @param type the event type
     * @param details the event details (optional)
     */
    @Override
    @JsxConstructor
    public void jsConstructor(final String type, final ScriptableObject details) {
        super.jsConstructor(type, details);

        if (details != null && !JavaScriptEngine.isUndefined(details)) {
            final Object oldState = ScriptableObject.getProperty(details, "oldState");
            if (!isMissingOrUndefined(oldState)) {
                oldState_ = JavaScriptEngine.toString(oldState);
            }

            final Object newState = ScriptableObject.getProperty(details, "newState");
            if (!isMissingOrUndefined(newState)) {
                newState_ = JavaScriptEngine.toString(newState);
            }

            if (!getBrowserVersion().hasFeature(EVENT_TOGGLE_SOURCE)) {
                return;
            }
            final Object source = ScriptableObject.getProperty(details, "source");
            if (source instanceof Element element) {
                source_ = element;
            }
            else if (!isNullMissingOrUndefined(source)) {
                throw JavaScriptEngine.typeError("Failed to construct 'ToggleEvent': Failed to read the 'source' "
                        + "property from 'ToggleEventInit': Failed to convert value to 'Element'.");
            }
        }
    }

    /**
     * Returns the state before the change.
     *
     * @return the old state
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ToggleEvent/oldState">MDN Documentation</a>
     */
    @JsxGetter
    public String getOldState() {
        return oldState_;
    }

    /**
     * Returns the state after the change.
     *
     * @return the new state
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ToggleEvent/newState">MDN Documentation</a>
     */
    @JsxGetter
    public String getNewState() {
        return newState_;
    }

    /**
     * Returns the control that triggered the change.
     *
     * @return the control or {@code null}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ToggleEvent/source">MDN Documentation</a>
     */
    @JsxGetter({CHROME, EDGE, FF})
    public Element getSource() {
        return source_;
    }
}
