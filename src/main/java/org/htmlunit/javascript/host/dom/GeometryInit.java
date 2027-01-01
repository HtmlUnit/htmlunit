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
package org.htmlunit.javascript.host.dom;

import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.javascript.JavaScriptEngine;

/**
 * Reads the members of the dictionaries {@code DOMRectInit} and {@code DOMPointInit}.
 *
 * @see <a href="https://drafts.fxtf.org/geometry/">Geometry Interfaces Module</a>
 *
 * @author Ronald Brill
 */
final class GeometryInit {

    private final Scriptable dictionary_;

    /**
     * Creates an instance for the first argument of the function.
     *
     * @param args the arguments of the function
     * @param function the name of the function (for the error message)
     * @param type the name of the dictionary (for the error message)
     */
    GeometryInit(final Object[] args, final String function, final String type) {
        if (args.length == 0 || args[0] == null || JavaScriptEngine.isUndefined(args[0])) {
            dictionary_ = null;
        }
        else if (args[0] instanceof Scriptable scriptable) {
            dictionary_ = scriptable;
        }
        else {
            throw JavaScriptEngine.typeError("Failed to execute '" + function
                    + "': The provided value is not of type '" + type + "'.");
        }
    }

    /**
     * Returns the value of the member.
     *
     * @param name the name of the member
     * @param defaultValue the value to be used if the member is missing or undefined
     * @return the value
     */
    double get(final String name, final double defaultValue) {
        if (dictionary_ == null) {
            return defaultValue;
        }

        final Object value = ScriptableObject.getProperty(dictionary_, name);
        if (value == Scriptable.NOT_FOUND || JavaScriptEngine.isUndefined(value)) {
            return defaultValue;
        }
        return JavaScriptEngine.toNumber(value);
    }
}
