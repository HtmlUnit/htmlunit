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

import org.htmlunit.SgmlPage;

/**
 * The root of a shadow tree (see {@link DomElement#attachShadow(String, boolean, String, boolean, boolean)}).
 * The shadow root is not part of the tree of its host; the children of the host are the light DOM.
 *
 * @author Ronald Brill
 * @see <a href="https://dom.spec.whatwg.org/#interface-shadowroot">DOM Standard - ShadowRoot</a>
 */
public class DomShadowRoot extends DomDocumentFragment {

    /** The mode 'open'. */
    public static final String MODE_OPEN = "open";
    /** The mode 'closed'. */
    public static final String MODE_CLOSED = "closed";

    /** The slot assignment 'named'. */
    public static final String SLOT_ASSIGNMENT_NAMED = "named";
    /** The slot assignment 'manual'. */
    public static final String SLOT_ASSIGNMENT_MANUAL = "manual";

    private final DomElement host_;
    private final String mode_;
    private final boolean delegatesFocus_;
    private final String slotAssignment_;
    private final boolean clonable_;
    private final boolean serializable_;
    private boolean declarative_;

    /**
     * Creates a new shadow root.
     *
     * @param page the page
     * @param host the shadow host
     * @param mode the mode ({@link #MODE_OPEN} or {@link #MODE_CLOSED})
     * @param delegatesFocus the delegates focus flag
     * @param slotAssignment the slot assignment ({@link #SLOT_ASSIGNMENT_NAMED} or {@link #SLOT_ASSIGNMENT_MANUAL})
     * @param clonable the clonable flag
     * @param serializable the serializable flag
     * @param declarative whether the shadow root was created by a template (declarative shadow DOM)
     */
    public DomShadowRoot(final SgmlPage page, final DomElement host, final String mode,
            final boolean delegatesFocus, final String slotAssignment, final boolean clonable,
            final boolean serializable, final boolean declarative) {
        super(page);
        host_ = host;
        mode_ = mode;
        delegatesFocus_ = delegatesFocus;
        slotAssignment_ = slotAssignment;
        clonable_ = clonable;
        serializable_ = serializable;
        declarative_ = declarative;
    }

    /**
     * Returns the shadow host.
     * @return the shadow host
     */
    public DomElement getHost() {
        return host_;
    }

    /**
     * Returns the mode.
     * @return the mode ({@link #MODE_OPEN} or {@link #MODE_CLOSED})
     */
    public String getMode() {
        return mode_;
    }

    /**
     * Returns whether the mode is 'closed'.
     * @return whether the mode is 'closed'
     */
    public boolean isClosed() {
        return MODE_CLOSED.equals(mode_);
    }

    /**
     * Returns the delegates focus flag.
     * @return the delegates focus flag
     */
    public boolean isDelegatesFocus() {
        return delegatesFocus_;
    }

    /**
     * Returns the slot assignment.
     * @return the slot assignment ({@link #SLOT_ASSIGNMENT_NAMED} or {@link #SLOT_ASSIGNMENT_MANUAL})
     */
    public String getSlotAssignment() {
        return slotAssignment_;
    }

    /**
     * Returns whether the slot assignment is 'manual'.
     * @return whether the slot assignment is 'manual'
     */
    public boolean isManualSlotAssignment() {
        return SLOT_ASSIGNMENT_MANUAL.equals(slotAssignment_);
    }

    /**
     * Returns the clonable flag.
     * @return the clonable flag
     */
    public boolean isClonable() {
        return clonable_;
    }

    /**
     * Returns the serializable flag.
     * @return the serializable flag
     */
    public boolean isSerializable() {
        return serializable_;
    }

    /**
     * Returns whether the shadow root was created by a template (declarative shadow DOM).
     * @return whether the shadow root was created by a template
     */
    public boolean isDeclarative() {
        return declarative_;
    }

    /**
     * Sets the declarative flag.
     * @param declarative the new value
     */
    public void setDeclarative(final boolean declarative) {
        declarative_ = declarative;
    }

    /**
     * A shadow tree is connected if its host is connected.
     * {@inheritDoc}
     */
    @Override
    public boolean isAttachedToPage() {
        return host_.isAttachedToPage();
    }

    /**
     * Returns the slots of this shadow tree in tree order.
     * @return the slots
     */
    public List<HtmlSlot> getSlots() {
        final List<HtmlSlot> slots = new ArrayList<>();
        for (final DomNode node : getDescendants()) {
            if (node instanceof HtmlSlot slot) {
                slots.add(slot);
            }
        }
        return slots;
    }

    /**
     * Finds the slot for the given slottable (a child of the host).
     *
     * @param slottable the element or text
     * @return the slot or {@code null}
     * @see <a href="https://dom.spec.whatwg.org/#find-a-slot">DOM Standard - find a slot</a>
     */
    public HtmlSlot findSlot(final DomNode slottable) {
        if (isManualSlotAssignment()) {
            for (final HtmlSlot slot : getSlots()) {
                if (slot.getManuallyAssignedNodes().contains(slottable)) {
                    return slot;
                }
            }
            return null;
        }

        final String name = getSlottableName(slottable);
        for (final HtmlSlot slot : getSlots()) {
            if (name.equals(slot.getSlotName())) {
                return slot;
            }
        }
        return null;
    }

    /**
     * Returns the name of a slottable; the slot attribute of an element, the empty string for a text.
     *
     * @param slottable the element or text
     * @return the name
     */
    static String getSlottableName(final DomNode slottable) {
        if (slottable instanceof DomElement element) {
            final String slot = element.getAttributeDirect("slot");
            return DomElement.isAttributeDefined(slot) ? slot : "";
        }
        return "";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCanonicalXPath() {
        return "";
    }
}
