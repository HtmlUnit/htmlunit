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

import java.io.Serializable;

import org.htmlunit.corejs.javascript.Callable;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.html.DomNode;
import org.htmlunit.javascript.JavaScriptEngine;

/**
 * The filter of a {@link TreeWalker} or a {@link NodeIterator}; calls the function provided by the script or
 * the function {@code acceptNode()} of the object provided by the script.
 *
 * @author Ronald Brill
 */
final class ScriptableNodeFilter implements org.w3c.dom.traversal.NodeFilter, Serializable {

    private final Scriptable filter_;

    private ScriptableNodeFilter(final Scriptable filter) {
        filter_ = filter;
    }

    /**
     * Creates a filter.
     *
     * @param filter the object provided by the script
     * @return the filter or {@code null} if the script does not provide one
     */
    static ScriptableNodeFilter of(final Scriptable filter) {
        return filter == null ? null : new ScriptableNodeFilter(filter);
    }

    /**
     * Returns the object provided by the script.
     *
     * @param filter the filter
     * @return the object or {@code null}
     */
    static Object toScriptable(final org.w3c.dom.traversal.NodeFilter filter) {
        return filter instanceof ScriptableNodeFilter scriptableFilter ? scriptableFilter.filter_ : null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public short acceptNode(final org.w3c.dom.Node node) {
        final Object[] args = {((DomNode) node).getScriptableObject()};
        final Object response;
        if (filter_ instanceof Callable callable) {
            response = callable.call(Context.getCurrentContext(), filter_.getParentScope(),
                                        JavaScriptEngine.UNDEFINED, args);
        }
        else {
            response = ScriptableObject.callMethod(filter_, "acceptNode", args);
        }
        return (short) JavaScriptEngine.toNumber(response);
    }
}
