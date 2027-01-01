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
package org.htmlunit.javascript.host.media;

import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;

/**
 * A JavaScript object for {@code OfflineAudioContext}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/OfflineAudioContext">MDN Documentation</a>
 */
@JsxClass
public class OfflineAudioContext extends BaseAudioContext {

    /**
     * Creates an instance.
     * @param optionsOrNumberOfChannels the input
     */
    @JsxConstructor(requiredArguments = 1)
    public void jsConstructor(final ScriptableObject optionsOrNumberOfChannels) {
        if (optionsOrNumberOfChannels == null) {
            throw JavaScriptEngine.typeErrorIllegalConstructor();
        }
    }

    /**
     * Starts rendering the audio graph, taking into account the current connections and the current values of
     * the various nodes' parameters.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/OfflineAudioContext/startRendering">
     *     MDN Documentation</a>
     */
    @JsxFunction
    public void startRendering() {
        // only a dummy
    }
}
