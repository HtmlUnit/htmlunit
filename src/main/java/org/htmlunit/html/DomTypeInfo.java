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
package org.htmlunit.html;

import java.io.Serializable;

import org.w3c.dom.TypeInfo;

/**
 * The {@link TypeInfo} of all elements and attributes. HtmlUnit does not validate documents,
 * therefore there is never a schema type.
 *
 * @author Ronald Brill
 */
final class DomTypeInfo implements TypeInfo, Serializable {

    /** There is only one instance. */
    static final DomTypeInfo INSTANCE = new DomTypeInfo();

    private DomTypeInfo() {
        super();
    }

    /**
     * {@inheritDoc}
     * @return always {@code null}
     */
    @Override
    public String getTypeName() {
        return null;
    }

    /**
     * {@inheritDoc}
     * @return always {@code null}
     */
    @Override
    public String getTypeNamespace() {
        return null;
    }

    /**
     * {@inheritDoc}
     * @return always {@code false}
     */
    @Override
    public boolean isDerivedFrom(final String typeNamespaceArg, final String typeNameArg, final int derivationMethod) {
        return false;
    }

    private Object readResolve() {
        return INSTANCE;
    }
}
