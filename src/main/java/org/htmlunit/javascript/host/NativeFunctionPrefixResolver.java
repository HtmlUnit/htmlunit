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
package org.htmlunit.javascript.host;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.NativeFunction;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.xpath.xml.utils.PrefixResolver;

/**
 * A special {@link PrefixResolver} for {@link NativeFunction}s.
 *
 * @author Chuck Dumont
 * @author Ronald Brill
 *
 * @deprecated as of version 6.0.0; the function is called by the XPath functions of the document directly
 */
@Deprecated(since = "6.0.0", forRemoval = true)
public class NativeFunctionPrefixResolver implements PrefixResolver {

    private final NativeFunction resolverFn_;
    private final VarScope scope_;

    /**
     * Creates an instance backed by the given resolver function.
     *
     * @param resolverFn the {@link NativeFunction} this resolver delegates to
     * @param scope the scope
     */
    public NativeFunctionPrefixResolver(final NativeFunction resolverFn, final VarScope scope) {
        resolverFn_ = resolverFn;
        scope_ = scope;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getNamespaceForPrefix(final String prefix) {
        final Object result = Context.call(null, resolverFn_, scope_, null, new Object[] {prefix});
        return result == null ? null : result.toString();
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
