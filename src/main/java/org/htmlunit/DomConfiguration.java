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
package org.htmlunit;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.w3c.dom.DOMConfiguration;
import org.w3c.dom.DOMErrorHandler;
import org.w3c.dom.DOMException;
import org.w3c.dom.DOMStringList;

/**
 * The {@link DOMConfiguration} used by {@link SgmlPage#normalizeDocument()}.
 * All parameters required by the specification are available, but for many of them only the default value
 * is supported.
 *
 * @author Ronald Brill
 */
class DomConfiguration implements DOMConfiguration, Serializable {

    static final String CDATA_SECTIONS = "cdata-sections";
    static final String COMMENTS = "comments";

    private static final String ENTITIES = "entities";
    private static final String ERROR_HANDLER = "error-handler";
    private static final String INFOSET = "infoset";

    /** Parameters with only one supported value. */
    private static final Map<String, Boolean> FIXED = Map.ofEntries(
            Map.entry("canonical-form", Boolean.FALSE),
            Map.entry("check-character-normalization", Boolean.FALSE),
            Map.entry("datatype-normalization", Boolean.FALSE),
            Map.entry("element-content-whitespace", Boolean.TRUE),
            Map.entry("namespace-declarations", Boolean.TRUE),
            Map.entry("namespaces", Boolean.TRUE),
            Map.entry("normalize-characters", Boolean.FALSE),
            Map.entry("split-cdata-sections", Boolean.TRUE),
            Map.entry("validate", Boolean.FALSE),
            Map.entry("validate-if-schema", Boolean.FALSE),
            Map.entry("well-formed", Boolean.TRUE));

    private final Map<String, Boolean> values_ = new TreeMap<>();
    private transient DOMErrorHandler errorHandler_;

    DomConfiguration() {
        super();
        values_.put(CDATA_SECTIONS, Boolean.TRUE);
        values_.put(COMMENTS, Boolean.TRUE);
        // there are never entity references in the document, therefore this makes no difference
        values_.put(ENTITIES, Boolean.TRUE);
    }

    /**
     * Returns whether the parameter is set.
     * @param name the (lowercase) name of the parameter
     * @return the value
     */
    boolean is(final String name) {
        return values_.get(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setParameter(final String name, final Object value) throws DOMException {
        final String key = checkedKey(name);
        final boolean match = ERROR_HANDLER.equals(key)
                                ? value instanceof DOMErrorHandler
                                : value instanceof Boolean;
        if (value != null && !match) {
            throw new DOMException(DOMException.TYPE_MISMATCH_ERR,
                    "The type of the value is not supported by the parameter '" + name + "'.");
        }
        if (!canSetParameter(name, value)) {
            throw new DOMException(DOMException.NOT_SUPPORTED_ERR,
                    "The value '" + value + "' is not supported by the parameter '" + name + "'.");
        }

        if (ERROR_HANDLER.equals(key)) {
            errorHandler_ = (DOMErrorHandler) value;
        }
        else if (INFOSET.equals(key)) {
            if (Boolean.TRUE.equals(value)) {
                values_.put(CDATA_SECTIONS, Boolean.FALSE);
                values_.put(ENTITIES, Boolean.FALSE);
                values_.put(COMMENTS, Boolean.TRUE);
            }
        }
        else if (!FIXED.containsKey(key)) {
            values_.put(key, (Boolean) value);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object getParameter(final String name) throws DOMException {
        final String key = checkedKey(name);
        if (ERROR_HANDLER.equals(key)) {
            return errorHandler_;
        }
        if (INFOSET.equals(key)) {
            return !is(CDATA_SECTIONS) && !is(ENTITIES) && is(COMMENTS);
        }

        final Boolean fixed = FIXED.get(key);
        return fixed == null ? values_.get(key) : fixed;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean canSetParameter(final String name, final Object value) {
        final String key = toKey(name);
        if (!isKnown(key)) {
            return false;
        }
        if (ERROR_HANDLER.equals(key)) {
            return value == null || value instanceof DOMErrorHandler;
        }
        if (!(value instanceof Boolean)) {
            return false;
        }

        final Boolean fixed = FIXED.get(key);
        return fixed == null || fixed.equals(value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DOMStringList getParameterNames() {
        final List<String> names = new ArrayList<>(FIXED.keySet());
        names.addAll(values_.keySet());
        names.add(ERROR_HANDLER);
        names.add(INFOSET);
        names.sort(null);
        return new StringList(names);
    }

    private boolean isKnown(final String key) {
        return ERROR_HANDLER.equals(key) || INFOSET.equals(key) || FIXED.containsKey(key) || values_.containsKey(key);
    }

    private String checkedKey(final String name) throws DOMException {
        final String key = toKey(name);
        if (!isKnown(key)) {
            throw new DOMException(DOMException.NOT_FOUND_ERR, "The parameter '" + name + "' is unknown.");
        }
        return key;
    }

    /** The names are case-insensitive. */
    private static String toKey(final String name) {
        return name == null ? "" : name.toLowerCase(Locale.ROOT);
    }

    private static final class StringList implements DOMStringList {
        private final List<String> names_;

        StringList(final List<String> names) {
            super();
            names_ = names;
        }

        @Override
        public String item(final int index) {
            return index < 0 || index >= names_.size() ? null : names_.get(index);
        }

        @Override
        public int getLength() {
            return names_.size();
        }

        @Override
        public boolean contains(final String str) {
            return names_.contains(str);
        }
    }
}
