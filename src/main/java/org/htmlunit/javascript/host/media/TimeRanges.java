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
package org.htmlunit.javascript.host.media;

import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.host.dom.DOMException;

/**
 * A JavaScript object for {@code TimeRanges}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
@JsxClass
public class TimeRanges extends HtmlUnitScriptable {

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Returns the number of time ranges.
     *
     * @return always 0 because HtmlUnit does not load media data
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/TimeRanges/length">MDN Documentation</a>
     */
    @JsxGetter
    public int getLength() {
        return 0;
    }

    /**
     * Returns the start time of the given range.
     *
     * @param index the index of the range
     * @return never returns because there are no ranges
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/TimeRanges/start">MDN Documentation</a>
     */
    @JsxFunction
    public double start(final int index) {
        throw JavaScriptEngine.asJavaScriptException(this,
                "The index provided (" + index + ") is greater than or equal to the maximum bound (0).",
                DOMException.INDEX_SIZE_ERR);
    }

    /**
     * Returns the end time of the given range.
     *
     * @param index the index of the range
     * @return never returns because there are no ranges
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/TimeRanges/end">MDN Documentation</a>
     */
    @JsxFunction
    public double end(final int index) {
        throw JavaScriptEngine.asJavaScriptException(this,
                "The index provided (" + index + ") is greater than or equal to the maximum bound (0).",
                DOMException.INDEX_SIZE_ERR);
    }
}
