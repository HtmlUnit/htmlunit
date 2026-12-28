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

import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.html.DomNode;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * JavaScript host object for {@code FocusEvent}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/FocusEvent">MDN Documentation</a>
 */
@JsxClass
public class FocusEvent extends UIEvent {

    private EventTarget relatedTarget_;

    /**
     * Default ctor.
     */
    public FocusEvent() {
        super();
    }

    /**
     * Creates a new event instance.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     * @param relatedTarget the element losing the focus (for {@code focus}, {@code focusin}) or
     *        receiving the focus (for {@code blur}, {@code focusout}); may be {@code null}
     */
    public FocusEvent(final DomNode domNode, final String type, final DomNode relatedTarget) {
        super(domNode, type);
        if (relatedTarget != null) {
            relatedTarget_ = relatedTarget.getScriptableObject();
        }
    }

    /**
     * Creates an instance of this event.
     *
     * @param type the event type
     * @param details the event details (optional)
     */
    @Override
    @JsxConstructor(requiredArguments = 1)
    public void jsConstructor(final String type, final ScriptableObject details) {
        super.jsConstructor(type, details);
        relatedTarget_ = readRelatedTarget(details, "FocusEvent");
    }

    /**
     * Returns the secondary target of the event; the element that loses (or receives) the focus.
     *
     * @return the related target or {@code null}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/FocusEvent/relatedTarget">MDN Documentation</a>
     */
    @JsxGetter
    public EventTarget getRelatedTarget() {
        return relatedTarget_;
    }
}
