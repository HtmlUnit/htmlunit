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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.htmlunit.SgmlPage;

/**
 * Wrapper for the HTML element "slot".
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class HtmlSlot extends HtmlElement {

    /** The HTML tag represented by this element. */
    public static final String TAG_NAME = "slot";

    private List<DomNode> manuallyAssignedNodes_;

    /**
     * Creates a new instance.
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the page that contains this element
     * @param attributes the initial attributes
     */
    HtmlSlot(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DisplayStyle getDefaultStyleDisplay() {
        return DisplayStyle.CONTENTS;
    }

    /**
     * Returns the value of the name attribute (the empty string if not set).
     * @return the slot name
     */
    public String getSlotName() {
        final String name = getAttributeDirect(NAME_ATTRIBUTE);
        return isAttributeDefined(name) ? name : "";
    }

    /**
     * Returns the shadow root this slot is part of or {@code null} if this
     * slot is not part of a shadow tree.
     * @return the shadow root or {@code null}
     */
    public DomShadowRoot getContainingShadowRoot() {
        DomNode node = this;
        while (node.getParentNode() != null) {
            node = node.getParentNode();
        }
        if (node instanceof DomShadowRoot root) {
            return root;
        }
        return null;
    }

    /**
     * Returns the nodes manually assigned using {@link #assign(List)}.
     * @return the manually assigned nodes
     */
    public List<DomNode> getManuallyAssignedNodes() {
        if (manuallyAssignedNodes_ == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(manuallyAssignedNodes_);
    }

    /**
     * Sets the manually assigned nodes (slot.assign()).
     * A node can only be assigned to one slot; assigning removes it from the
     * manually assigned nodes of all other slots.
     *
     * @param nodes the nodes to assign
     */
    public void assign(final List<DomNode> nodes) {
        final List<DomNode> assigned = new ArrayList<>();
        for (final DomNode node : nodes) {
            if (!assigned.contains(node)) {
                assigned.add(node);
            }
        }

        final DomShadowRoot root = getContainingShadowRoot();
        if (root != null) {
            for (final HtmlSlot slot : root.getSlots()) {
                if (slot != this && slot.manuallyAssignedNodes_ != null) {
                    slot.manuallyAssignedNodes_.removeAll(assigned);
                }
            }
        }
        manuallyAssignedNodes_ = assigned;
    }

    /**
     * Returns the assigned nodes of this slot (find slottables).
     *
     * @return the assigned nodes
     * @see <a href="https://dom.spec.whatwg.org/#find-slottables">DOM Standard - find slottables</a>
     */
    public List<DomNode> getAssignedNodes() {
        final List<DomNode> result = new ArrayList<>();
        final DomShadowRoot root = getContainingShadowRoot();
        if (root == null) {
            return result;
        }

        final DomElement host = root.getHost();
        if (root.isManualSlotAssignment()) {
            if (manuallyAssignedNodes_ != null) {
                for (final DomNode node : manuallyAssignedNodes_) {
                    if (node.getParentNode() == host) {
                        result.add(node);
                    }
                }
            }
            return result;
        }

        for (final DomNode child : host.getChildren()) {
            if ((child instanceof DomElement || child instanceof DomText)
                    && root.findSlot(child) == this) {
                result.add(child);
            }
        }
        return result;
    }

    /**
     * Returns the flattened assigned nodes of this slot (find flattened slottables).
     * If no nodes are assigned, the children of the slot are used (fallback content).
     *
     * @return the flattened assigned nodes
     * @see <a href="https://dom.spec.whatwg.org/#find-flattened-slottables">
     *      DOM Standard - find flattened slottables</a>
     */
    public List<DomNode> getFlattenedAssignedNodes() {
        final List<DomNode> result = new ArrayList<>();
        if (getContainingShadowRoot() == null) {
            return result;
        }

        List<DomNode> slottables = getAssignedNodes();
        if (slottables.isEmpty()) {
            slottables = new ArrayList<>();
            for (final DomNode child : getChildren()) {
                if (child instanceof DomElement || child instanceof DomText) {
                    slottables.add(child);
                }
            }
        }

        for (final DomNode node : slottables) {
            if (node instanceof HtmlSlot slot && slot.getContainingShadowRoot() != null) {
                result.addAll(slot.getFlattenedAssignedNodes());
            }
            else {
                result.add(node);
            }
        }
        return result;
    }

    /**
     * Returns the nodes to render for this slot: the assigned nodes or the
     * children (fallback content) if nothing is assigned.
     *
     * @return the nodes to render
     */
    public Iterable<DomNode> getRenderedNodes() {
        if (getContainingShadowRoot() == null) {
            return getChildren();
        }
        final List<DomNode> assigned = getAssignedNodes();
        if (assigned.isEmpty()) {
            return getChildren();
        }
        return assigned;
    }
}
