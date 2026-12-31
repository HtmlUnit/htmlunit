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
package org.htmlunit.javascript.host.dom;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.corejs.javascript.Callable;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.RhinoException;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.xpath.xml.utils.PrefixResolver;

/**
 * The {@link PrefixResolver} for the {@code XPathNSResolver} provided by a script. This is a {@link Node},
 * a function, or an object with the function {@code lookupNamespaceURI}.
 *
 * @author Ronald Brill
 * @see <a href="https://dom.spec.whatwg.org/#mixin-xpathevaluatorbase">DOM Standard - XPathEvaluatorBase</a>
 */
class ScriptPrefixResolver implements PrefixResolver {

    private static final Log LOG = LogFactory.getLog(ScriptPrefixResolver.class);

    private final Scriptable resolver_;
    private final VarScope scope_;
    private boolean unresolved_;

    /**
     * Creates an instance backed by the given resolver.
     *
     * @param resolver the node, function, or object; {@code null} if there is no resolver
     * @param scope the scope used to call the function
     */
    ScriptPrefixResolver(final Scriptable resolver, final VarScope scope) {
        resolver_ = resolver;
        scope_ = scope;
    }

    /**
     * Returns whether there was a prefix without a namespace.
     *
     * @return {@code true} if at least one prefix was not resolved
     */
    boolean hasUnresolvedPrefix() {
        return unresolved_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getNamespaceForPrefix(final String prefix) {
        final String namespace = lookupNamespaceURI(prefix);
        if (namespace == null) {
            unresolved_ = true;
        }
        return namespace;
    }

    /**
     * Asks the resolver for the namespace; like in the browsers, the exceptions of the script are ignored.
     *
     * @param prefix the prefix
     * @return the namespace or {@code null} if the prefix is not known
     */
    private String lookupNamespaceURI(final String prefix) {
        if (resolver_ == null) {
            return null;
        }
        if (resolver_ instanceof Node node) {
            return node.lookupNamespaceURI(prefix);
        }

        try {
            final Object[] args = {prefix};
            final Object result;
            if (resolver_ instanceof Callable function) {
                result = function.call(Context.getCurrentContext(), scope_, JavaScriptEngine.UNDEFINED, args);
            }
            else if (ScriptableObject.getProperty(resolver_, "lookupNamespaceURI") instanceof Callable function) {
                result = function.call(Context.getCurrentContext(), scope_, resolver_, args);
            }
            else {
                return null;
            }
            return result == null || JavaScriptEngine.isUndefined(result) ? null : JavaScriptEngine.toString(result);
        }
        catch (final RhinoException e) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("XPathNSResolver failed for prefix '" + prefix + "'", e);
            }
            return null;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getNamespaceForPrefix(final String prefix, final org.w3c.dom.Node node) {
        throw new UnsupportedOperationException();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean handlesNullPrefixes() {
        return false;
    }
}
