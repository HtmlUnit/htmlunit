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

import java.util.function.IntFunction;

import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.javascript.HtmlUnitContextFactory;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;

/**
 * Shared implementation of the function {@code forEach()} of the list like classes.
 *
 * @author Ronald Brill
 */
final class ListForEach {

    /**
     * Utility class, hide constructor.
     */
    private ListForEach() {
        // utility class
    }

    /**
     * Calls the callback for all entries; the list might be changed by the callback.
     *
     * @param list the list
     * @param size the number of entries when the function was called
     * @param entries returns the current entry at the given index or {@code null}
     * @param callback the first argument of the function
     * @param thisArg the second argument of the function, the {@code this} object of the callback
     */
    static void forEach(final HtmlUnitScriptable list, final int size, final IntFunction<Object> entries,
            final Object callback, final Object thisArg) {
        if (!(callback instanceof Function function)) {
            throw JavaScriptEngine.typeError(
                    "Failed to execute 'forEach' on '" + list.getClassName()
                    + "': parameter 1 is not of type 'Function'.");
        }

        final HtmlUnitContextFactory factory = list.getWindow().getWebWindow().getWebClient()
                                                    .getJavaScriptEngine().getContextFactory();
        factory.call(cx -> {
            for (int i = 0; i < size; i++) {
                final Object entry = entries.apply(i);
                if (entry == null || entry == Scriptable.NOT_FOUND) {
                    break;
                }
                function.call(cx, list.getParentScope(), thisArg, new Object[] {entry, i, list});
            }
            return null;
        });
    }
}
