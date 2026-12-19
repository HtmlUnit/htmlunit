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
package org.htmlunit.javascript.host;

import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;

/**
 * JavaScript host object for {@code Netscape}.
 *
 * @author Marc Guillemot
 * @author Ronald Brill
 */
public class Netscape extends HtmlUnitScriptable {

    Netscape(final VarScope scope) {
        super();
        setParentScope(scope);
        setPrototype(ScriptableObject.getObjectPrototype(scope));

        // simply put "new Object()" for property "security"
        put("security", this, JavaScriptEngine.newObject(scope));
    }

    @Override
    public String getClassName() {
        return "Object";
    }
}
