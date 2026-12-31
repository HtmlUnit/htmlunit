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
package org.htmlunit.javascript;

import java.lang.reflect.Method;

import org.htmlunit.corejs.javascript.FunctionObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxStaticFunction;

/**
 * A function of a host object. In contrast to the {@link FunctionObject} the value of the property {@code length}
 * can be different from the number of parameters of the Java method.
 *
 * @author Ronald Brill
 * @see JsxFunction#length()
 * @see JsxStaticFunction#length()
 * @see <a href="https://webidl.spec.whatwg.org/#dfn-create-operation-function">
 *     Web IDL - Creating an operation function</a>
 */
public class HostFunction extends FunctionObject {

    private final int length_;

    /**
     * Creates an instance.
     *
     * @param name the name of the function
     * @param method the Java method to call
     * @param scope the scope
     * @param length the value of the property {@code length}, or a negative value to use the number of
     *        parameters of the Java method
     */
    public HostFunction(final String name, final Method method, final VarScope scope, final int length) {
        super(name, method, scope);
        length_ = length;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getLength() {
        return length_ < 0 ? super.getLength() : length_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getArity() {
        return length_ < 0 ? super.getArity() : length_;
    }
}
