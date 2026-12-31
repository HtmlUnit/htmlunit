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
package org.htmlunit.javascript.host.idb;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxStaticFunction;
import org.htmlunit.javascript.host.dom.DOMException;

/**
 * A JavaScript object for {@code IDBKeyRange}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/IDBKeyRange">MDN Documentation</a>
 * @see <a href="https://w3c.github.io/IndexedDB/#keyrange">Indexed Database API - IDBKeyRange</a>
 */
@JsxClass
public class IDBKeyRange extends HtmlUnitScriptable {

    // null if there is no bound
    private IDBKey lower_;
    private IDBKey upper_;
    private boolean lowerOpen_;
    private boolean upperOpen_;

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Creates a key range containing only the given key.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments (the key)
     * @param funObj the function
     * @return the new key range
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/IDBKeyRange/only_static">MDN Documentation</a>
     */
    @JsxStaticFunction
    public static IDBKeyRange only(final Context cx, final VarScope scope, final Scriptable thisObj,
            final Object[] args, final Function funObj) {
        checkArguments(args, 1, "only");
        final HtmlUnitScriptable global = (HtmlUnitScriptable) getWindowOrWorkerGlobalScope(funObj);
        final IDBKey key = toKey(args[0], global, "only");
        return create(global, key, key, false, false);
    }

    /**
     * Creates a key range with a lower bound only.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments (the lower bound and the optional open flag)
     * @param funObj the function
     * @return the new key range
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/IDBKeyRange/lowerBound_static">MDN Documentation</a>
     */
    @JsxStaticFunction
    public static IDBKeyRange lowerBound(final Context cx, final VarScope scope, final Scriptable thisObj,
            final Object[] args, final Function funObj) {
        checkArguments(args, 1, "lowerBound");
        final HtmlUnitScriptable global = (HtmlUnitScriptable) getWindowOrWorkerGlobalScope(funObj);
        final IDBKey lower = toKey(args[0], global, "lowerBound");
        return create(global, lower, null, toBoolean(args, 1), true);
    }

    /**
     * Creates a key range with an upper bound only.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments (the upper bound and the optional open flag)
     * @param funObj the function
     * @return the new key range
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/IDBKeyRange/upperBound_static">MDN Documentation</a>
     */
    @JsxStaticFunction
    public static IDBKeyRange upperBound(final Context cx, final VarScope scope, final Scriptable thisObj,
            final Object[] args, final Function funObj) {
        checkArguments(args, 1, "upperBound");
        final HtmlUnitScriptable global = (HtmlUnitScriptable) getWindowOrWorkerGlobalScope(funObj);
        final IDBKey upper = toKey(args[0], global, "upperBound");
        return create(global, null, upper, true, toBoolean(args, 1));
    }

    /**
     * Creates a key range with a lower and an upper bound.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments (the lower bound, the upper bound, and the optional open flags)
     * @param funObj the function
     * @return the new key range
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/IDBKeyRange/bound_static">MDN Documentation</a>
     */
    @JsxStaticFunction(length = 2)
    public static IDBKeyRange bound(final Context cx, final VarScope scope, final Scriptable thisObj,
            final Object[] args, final Function funObj) {
        checkArguments(args, 2, "bound");
        final HtmlUnitScriptable global = (HtmlUnitScriptable) getWindowOrWorkerGlobalScope(funObj);
        final IDBKey lower = toKey(args[0], global, "bound");
        final IDBKey upper = toKey(args[1], global, "bound");
        final boolean lowerOpen = toBoolean(args, 2);
        final boolean upperOpen = toBoolean(args, 3);

        final int result = lower.compareTo(upper);
        if (result > 0) {
            throw JavaScriptEngine.asJavaScriptException(global, "Failed to execute 'bound' on 'IDBKeyRange': "
                    + "The lower key is greater than the upper key.", DOMException.DATA_ERR);
        }
        if (result == 0 && (lowerOpen || upperOpen)) {
            throw JavaScriptEngine.asJavaScriptException(global, "Failed to execute 'bound' on 'IDBKeyRange': "
                    + "The lower key and upper key are equal and one of the bounds is open.", DOMException.DATA_ERR);
        }
        return create(global, lower, upper, lowerOpen, upperOpen);
    }

    /**
     * Creates a new key range.
     *
     * @param global the global object
     * @param lower the lower bound or {@code null}
     * @param upper the upper bound or {@code null}
     * @param lowerOpen whether the lower bound is not part of the range
     * @param upperOpen whether the upper bound is not part of the range
     * @return the new key range
     */
    private static IDBKeyRange create(final HtmlUnitScriptable global, final IDBKey lower, final IDBKey upper,
            final boolean lowerOpen, final boolean upperOpen) {
        final IDBKeyRange range = new IDBKeyRange();
        range.setParentScope(global.getParentScope());
        range.setPrototype(global.getPrototype(IDBKeyRange.class));
        range.lower_ = lower;
        range.upper_ = upper;
        range.lowerOpen_ = lowerOpen;
        range.upperOpen_ = upperOpen;
        return range;
    }

    /**
     * Throws a {@code TypeError} if there are not enough arguments.
     *
     * @param args the arguments
     * @param required the number of required arguments
     * @param function the name of the called function
     */
    private static void checkArguments(final Object[] args, final int required, final String function) {
        if (args.length < required) {
            throw JavaScriptEngine.typeError("Failed to execute '" + function + "' on 'IDBKeyRange': "
                    + required + (required == 1 ? " argument" : " arguments") + " required, but only "
                    + args.length + " present.");
        }
    }

    /**
     * Converts the value to a key or throws a {@code DataError}.
     *
     * @param value the value
     * @param scriptable the object used to create the exception
     * @param function the name of the called function
     * @return the key
     */
    private static IDBKey toKey(final Object value, final HtmlUnitScriptable scriptable, final String function) {
        final IDBKey key = IDBKey.fromValue(value);
        if (key == null) {
            throw JavaScriptEngine.asJavaScriptException(scriptable, "Failed to execute '" + function
                    + "' on 'IDBKeyRange': The parameter is not a valid key.", DOMException.DATA_ERR);
        }
        return key;
    }

    /**
     * Returns the boolean value of an optional argument.
     *
     * @param args the arguments
     * @param index the index of the argument
     * @return the value, {@code false} if there is no such argument
     */
    private static boolean toBoolean(final Object[] args, final int index) {
        return args.length > index && JavaScriptEngine.toBoolean(args[index]);
    }

    /**
     * Returns the lower bound.
     *
     * @return the lower bound or {@code undefined}
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getLower() {
        return lower_ == null ? JavaScriptEngine.UNDEFINED : lower_.toValue(getParentScope());
    }

    /**
     * Returns the upper bound.
     *
     * @return the upper bound or {@code undefined}
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getUpper() {
        return upper_ == null ? JavaScriptEngine.UNDEFINED : upper_.toValue(getParentScope());
    }

    /**
     * Returns whether the lower bound is not part of the range.
     *
     * @return {@code true} if the lower bound is not part of the range or there is none
     */
    @JsxGetter
    public boolean isLowerOpen() {
        return lowerOpen_;
    }

    /**
     * Returns whether the upper bound is not part of the range.
     *
     * @return {@code true} if the upper bound is not part of the range or there is none
     */
    @JsxGetter
    public boolean isUpperOpen() {
        return upperOpen_;
    }

    /**
     * Returns whether the key is inside of this range.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments (the key)
     * @param funObj the function
     * @return {@code true} if the key is inside of this range
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/IDBKeyRange/includes">MDN Documentation</a>
     */
    @JsxFunction
    public static boolean includes(final Context cx, final VarScope scope, final Scriptable thisObj,
            final Object[] args, final Function funObj) {
        if (!(thisObj instanceof IDBKeyRange range)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }

        checkArguments(args, 1, "includes");
        final IDBKey key = toKey(args[0], range, "includes");
        if (range.lower_ != null) {
            final int result = range.lower_.compareTo(key);
            if (result > 0 || result == 0 && range.lowerOpen_) {
                return false;
            }
        }
        if (range.upper_ != null) {
            final int result = range.upper_.compareTo(key);
            if (result < 0 || result == 0 && range.upperOpen_) {
                return false;
            }
        }
        return true;
    }
}
