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

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import org.htmlunit.SgmlPage;
import org.htmlunit.html.DefaultElementFactory.OrderedFastHashMapWithLowercaseKeys;
import org.htmlunit.util.OrderedFastHashMap;
import org.htmlunit.util.StringUtils;
import org.w3c.dom.DOMException;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/**
 * The {@link NamedNodeMap} to store the node attributes.
 *
 * @author Marc Guillemot
 * @author Ronald Brill
 */
class NamedAttrNodeMapImpl implements Map<String, DomAttr>, NamedNodeMap, Serializable {
    private static final long serialVersionUID = 428264837957339908L;
    private static final String[] EMPTY = new String[0];

    private OrderedFastHashMap<String, DomAttr> map_;
    private DomElement domNode_;
    private transient SgmlPage page_;
    private transient volatile String[] pairs_;
    private final boolean caseSensitive_;

    NamedAttrNodeMapImpl(final SgmlPage page, final String[] pairs) {
        page_ = page;
        pairs_ = pairs;
        caseSensitive_ = false;
    }

    NamedAttrNodeMapImpl(final DomElement domNode, final boolean caseSensitive) {
        super();
        if (domNode == null) {
            throw new IllegalArgumentException("Provided domNode can't be null.");
        }
        domNode_ = domNode;
        caseSensitive_ = caseSensitive;
        pairs_ = EMPTY;
    }

    NamedAttrNodeMapImpl(final DomElement domNode, final boolean caseSensitive,
            final Map<String, DomAttr> attributes) {
        super();
        if (domNode == null) {
            throw new IllegalArgumentException("Provided domNode can't be null.");
        }
        domNode_ = domNode;
        caseSensitive_ = caseSensitive;

        if (attributes instanceof OrderedFastHashMapWithLowercaseKeys) {
            // no need to rework the map at all, we are case sensitive, so
            // we keep all attributes, and we got the right map from outside too
            map_ = (OrderedFastHashMap) attributes;
        }
        else if (caseSensitive && attributes instanceof OrderedFastHashMap map) {
            // no need to rework the map at all, we are case sensitive, so
            // we keep all attributes, and we got the right map from outside too
            map_ = map;
        }
        else {
            // this is more expensive but atypical, so we don't have to care that much
            map_ = new OrderedFastHashMap<>(attributes.size());
            // this will create a new map with all case lowercased and
            putAll(attributes);
        }
    }

    boolean bind(final DomElement element) {
        if (domNode_ != null || pairs_ == null || element.isAttributeCaseSensitive()) {
            return false;
        }
        domNode_ = element;
        return true;
    }

    private static int indexOf(final String[] pairs, final String key) {
        for (int i = 0; i < pairs.length; i += 2) {
            if (pairs[i].equals(key)) {
                return i;
            }
        }
        return -1;
    }

    String getValue(final String key) {
        return key == null ? DomElement.ATTRIBUTE_NOT_DEFINED : getValueDirect(fixName(key));
    }

    String getValueDirect(final String key) {
        final String[] pairs = pairs_;
        if (pairs != null) {
            final int index = indexOf(pairs, key);
            return index < 0 ? DomElement.ATTRIBUTE_NOT_DEFINED : DomAttr.normalizeValue(pairs[index + 1]);
        }
        final DomAttr attr = map_.get(key);
        return attr == null ? DomElement.ATTRIBUTE_NOT_DEFINED : attr.getNodeValue();
    }

    private void writeObject(final ObjectOutputStream out) throws IOException {
        // Older readers expect an ordered map containing the attached attribute nodes.
        nodes();
        out.defaultWriteObject();
    }

    private OrderedFastHashMap<String, DomAttr> nodes() {
        return pairs_ == null ? map_ : materialize();
    }

    private synchronized OrderedFastHashMap<String, DomAttr> materialize() {
        if (map_ == null) {
            // Node identity and edits through either DOM or Map must share one backing store.
            final OrderedFastHashMap<String, DomAttr> nodes = new OrderedFastHashMap<>(size());
            for (int i = 0; i < pairs_.length; i += 2) {
                final DomAttr attr = new DomAttr(page_, null, pairs_[i], pairs_[i + 1], true);
                attr.setParentNode(domNode_);
                nodes.put(pairs_[i], attr);
            }
            map_ = nodes;
            page_ = null;
            pairs_ = null;
        }
        return map_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getLength() {
        return size();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr getNamedItem(final String name) {
        return get(name);
    }

    private String fixName(final String name) {
        if (caseSensitive_) {
            return name;
        }
        return StringUtils.toRootLowerCase(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node getNamedItemNS(final String namespaceURI, final String localName) {
        if (domNode_ == null) {
            return null;
        }
        return get(domNode_.getQualifiedName(namespaceURI, fixName(localName)));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node item(final int index) {
        if (index < 0 || index >= size()) {
            return null;
        }
        return nodes().getValue(index);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node removeNamedItem(final String name) throws DOMException {
        return remove(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node removeNamedItemNS(final String namespaceURI, final String localName) {
        if (domNode_ == null) {
            return null;
        }
        return remove(domNode_.getQualifiedName(namespaceURI, fixName(localName)));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr setNamedItem(final Node node) {
        return put(node.getLocalName(), (DomAttr) node);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node setNamedItemNS(final Node node) throws DOMException {
        return put(node.getNodeName(), (DomAttr) node);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr put(final String key, final DomAttr value) {
        final String name = fixName(key);
        return nodes().put(name, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr remove(final Object key) {
        if (key instanceof String string) {
            return nodes().remove(fixName(string));
        }
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        nodes().clear();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void putAll(final Map<? extends String, ? extends DomAttr> t) {
        // add one after the other to save the positions
        for (final Map.Entry<? extends String, ? extends DomAttr> entry : t.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsKey(final Object key) {
        if (key instanceof String string) {
            final String name = fixName(string);
            final String[] pairs = pairs_;
            return pairs == null ? map_.containsKey(name) : indexOf(pairs, name) >= 0;
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr get(final Object key) {
        if (key instanceof String string) {
            final String name = fixName(string);
            final String[] pairs = pairs_;
            if (pairs != null && indexOf(pairs, name) < 0) {
                return null;
            }
            return nodes().get(name);
        }
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsValue(final Object value) {
        return nodes().containsValue(value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Map.Entry<String, DomAttr>> entrySet() {
        return nodes().entrySet();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> keySet() {
        return nodes().keySet();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        final String[] pairs = pairs_;
        return pairs == null ? map_.size() : pairs.length / 2;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Collection<DomAttr> values() {
        return nodes().values();
    }
}
