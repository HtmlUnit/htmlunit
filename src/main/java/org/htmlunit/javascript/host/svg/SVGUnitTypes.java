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
package org.htmlunit.javascript.host.svg;

import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;

/**
 * JavaScript host object for {@code SVGUnitTypes}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/SVGUnitTypes">MDN Documentation</a>
 */
@JsxClass
public class SVGUnitTypes extends HtmlUnitScriptable {

    /** The constant {@code SVG_UNIT_TYPE_UNKNOWN}. */
    @JsxConstant
    public static final int SVG_UNIT_TYPE_UNKNOWN = 0;
    /** The constant {@code SVG_UNIT_TYPE_USERSPACEONUSE}. */
    @JsxConstant
    public static final int SVG_UNIT_TYPE_USERSPACEONUSE = 1;
    /** The constant {@code SVG_UNIT_TYPE_OBJECTBOUNDINGBOX}. */
    @JsxConstant
    public static final int SVG_UNIT_TYPE_OBJECTBOUNDINGBOX = 2;

    /**
     * Creates an instance of this object.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }
}
