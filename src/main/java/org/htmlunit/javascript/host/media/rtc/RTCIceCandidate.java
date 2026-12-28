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
package org.htmlunit.javascript.host.media.rtc;

import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;

/**
 * A JavaScript object for {@code RTCIceCandidate}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/RTCIceCandidate">MDN Documentation</a>
 */
@JsxClass
public class RTCIceCandidate extends HtmlUnitScriptable {

    /**
     * JavaScript constructor.
     *
     * @param candidateInit the object with the properties of the candidate; {@code sdpMid} or
     *        {@code sdpMLineIndex} is required
     * @see <a href="https://w3c.github.io/webrtc-pc/#rtcicecandidate-interface">WebRTC - RTCIceCandidate</a>
     */
    @JsxConstructor
    public void jsConstructor(final Object candidateInit) {
        if (!(candidateInit instanceof Scriptable init)
                || isMissing(ScriptableObject.getProperty(init, "sdpMid"))
                    && isMissing(ScriptableObject.getProperty(init, "sdpMLineIndex"))) {
            throw JavaScriptEngine.typeError(
                    "Failed to construct 'RTCIceCandidate': sdpMid and sdpMLineIndex are both null.");
        }
    }

    /**
     * Returns whether there is no value.
     *
     * @param value the value of the property
     * @return {@code true} if the property is missing, null, or undefined
     */
    private static boolean isMissing(final Object value) {
        return value == null || value == Scriptable.NOT_FOUND || JavaScriptEngine.isUndefined(value);
    }
}
