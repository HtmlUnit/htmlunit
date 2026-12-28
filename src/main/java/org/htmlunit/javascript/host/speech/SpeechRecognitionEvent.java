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
package org.htmlunit.javascript.host.speech;

import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;

import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxConstructorAlias;
import org.htmlunit.javascript.host.event.Event;

/**
 * JavaScript host object for {@code SpeechRecognitionEvent}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/SpeechRecognitionEvent">MDN Documentation</a>
 */
@JsxClass({CHROME, EDGE, FF})
public class SpeechRecognitionEvent extends Event {

    /**
     * Creates an instance of this object.
     *
     * @param type the event type
     * @param details the event details
     */
    @Override
    @JsxConstructor(requiredArguments = 1)
    @JsxConstructorAlias(value = {CHROME, EDGE}, alias = "webkitSpeechRecognitionEvent")
    public void jsConstructor(final String type, final ScriptableObject details) {
        super.jsConstructor(type, details);
    }
}
