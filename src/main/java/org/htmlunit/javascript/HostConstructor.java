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

import java.lang.reflect.Member;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.FunctionObject;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.configuration.JsxConstructor;

/**
 * The constructor function of a host object. In contrast to the {@link FunctionObject} this checks the number
 * of arguments like WebIDL requires, and the function can only be used together with {@code new}.
 *
 * @author Ronald Brill
 * @see JsxConstructor#requiredArguments()
 * @see <a href="https://webidl.spec.whatwg.org/#interface-object">Web IDL - Interface object</a>
 */
public class HostConstructor extends FunctionObject {

    private final int requiredArguments_;

    /**
     * Creates an instance.
     *
     * @param name the name of the function
     * @param constructor the Java method called for {@code new}
     * @param scope the scope
     * @param requiredArguments the number of required arguments
     */
    public HostConstructor(final String name, final Member constructor, final VarScope scope,
            final int requiredArguments) {
        super(name, constructor, scope);
        requiredArguments_ = requiredArguments;
    }

    /**
     * {@inheritDoc}
     * The value of the property {@code length} is the number of required arguments.
     */
    @Override
    public int getLength() {
        return requiredArguments_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getArity() {
        return requiredArguments_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object call(final Context cx, final Object nt, final VarScope scope, final Object thisObj,
            final Object[] args) {
        if (nt == null || JavaScriptEngine.isUndefined(nt)) {
            throw JavaScriptEngine.typeError("Failed to construct '" + getFunctionName()
                    + "': Please use the 'new' operator, this DOM object constructor cannot be called as a function.");
        }
        return super.call(cx, nt, scope, thisObj, args);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Scriptable construct(final Context cx, final Object nt, final VarScope scope, final Object[] args) {
        if (args.length < requiredArguments_) {
            throw JavaScriptEngine.typeError("Failed to construct '" + getFunctionName() + "': "
                    + requiredArguments_ + (requiredArguments_ == 1 ? " argument" : " arguments")
                    + " required, but only " + args.length + " present.");
        }
        return super.construct(cx, nt, scope, args);
    }
}
