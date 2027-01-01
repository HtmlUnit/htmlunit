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
package org.htmlunit.javascript.host.canvas;

import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.platform.canvas.rendering.RenderingBackend;

/**
 * A JavaScript object for {@code CanvasPattern}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/CanvasPattern">MDN Documentation</a>
 */
@JsxClass
public class CanvasPattern extends HtmlUnitScriptable {

    private final transient RenderingBackend.Pattern pattern_;
    private final boolean originClean_;

    /**
     * Default constructor.
     */
    public CanvasPattern() {
        super();
        pattern_ = null;
        originClean_ = true;
    }

    /**
     * Creates a new instance.
     * @param pattern the pattern of the rendering backend
     * @param originClean false if the pattern was created from cross-origin data
     */
    public CanvasPattern(final RenderingBackend.Pattern pattern, final boolean originClean) {
        super();
        pattern_ = pattern;
        originClean_ = originClean;
    }

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Returns the pattern of the rendering backend.
     * @return the pattern
     */
    public RenderingBackend.Pattern getPattern() {
        return pattern_;
    }

    /**
     * Returns the origin-clean flag; false if the pattern was created from cross-origin data
     * (using the pattern taints the canvas).
     * @return the origin-clean flag
     */
    public boolean isOriginClean() {
        return originClean_;
    }
}
