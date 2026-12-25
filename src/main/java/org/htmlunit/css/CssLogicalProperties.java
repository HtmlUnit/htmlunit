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
package org.htmlunit.css;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The mapping between the flow relative properties (e.g. {@code margin-inline-start}) and the
 * physical ones (e.g. {@code margin-left}).
 * Only the horizontal writing mode is supported.
 *
 * @author Ronald Brill
 */
final class CssLogicalProperties {

    /** The names of the physical properties by the name of the flow relative one. */
    private static final Map<String, Physical> PHYSICAL = new HashMap<>();

    /** The names of the flow relative properties (ltr and rtl) by the name of the physical one. */
    private static final Map<String, Logical> LOGICAL = new HashMap<>();

    private static final Map<String, String> GROUPS = new HashMap<>();

    /**
     * The names of the physical properties.
     * @param ltr the name if the direction is 'ltr'
     * @param rtl the name if the direction is 'rtl'
     */
    record Physical(String ltr, String rtl) {
    }

    /**
     * The names of the flow relative properties.
     * @param ltr the name if the direction is 'ltr'
     * @param rtl the name if the direction is 'rtl'
     */
    record Logical(String ltr, String rtl) {
    }

    static {
        for (final String name : List.of("margin", "padding", "scroll-margin", "scroll-padding")) {
            addSides(name, name + '-', name + '-', "");
        }
        addSides("inset", "", "inset-", "");
        for (final String aspect : List.of("-width", "-style", "-color")) {
            addSides("border" + aspect, "border-", "border-", aspect);
        }

        for (final String prefix : List.of("", "min-", "max-")) {
            add(prefix + "size", prefix + "inline-size", prefix + "width", prefix + "width");
            add(prefix + "size", prefix + "block-size", prefix + "height", prefix + "height");
        }
        for (final String name : List.of("overflow", "overscroll-behavior")) {
            add(name, name + "-inline", name + "-x", name + "-x");
            add(name, name + "-block", name + "-y", name + "-y");
        }

        add("border-radius", "border-start-start-radius", "border-top-left-radius", "border-top-right-radius");
        add("border-radius", "border-start-end-radius", "border-top-right-radius", "border-top-left-radius");
        add("border-radius", "border-end-start-radius", "border-bottom-left-radius", "border-bottom-right-radius");
        add("border-radius", "border-end-end-radius", "border-bottom-right-radius", "border-bottom-left-radius");
    }

    private CssLogicalProperties() {
        // util class
    }

    private static void addSides(final String group, final String prefix, final String logicalPrefix,
                final String suffix) {
        final String left = prefix + "left" + suffix;
        final String right = prefix + "right" + suffix;
        final String top = prefix + "top" + suffix;
        final String bottom = prefix + "bottom" + suffix;
        add(group, logicalPrefix + "inline-start" + suffix, left, right);
        add(group, logicalPrefix + "inline-end" + suffix, right, left);
        add(group, logicalPrefix + "block-start" + suffix, top, top);
        add(group, logicalPrefix + "block-end" + suffix, bottom, bottom);
    }

    private static void add(final String group, final String logical, final String ltr, final String rtl) {
        PHYSICAL.put(logical, new Physical(ltr, rtl));
        LOGICAL.merge(ltr, new Logical(logical, logical), (old, added) -> new Logical(added.ltr(), old.rtl()));
        if (!ltr.equals(rtl)) {
            LOGICAL.merge(rtl, new Logical(logical, logical), (old, added) -> new Logical(old.ltr(), added.rtl()));
        }
        GROUPS.put(logical, group);
        GROUPS.put(ltr, group);
        GROUPS.put(rtl, group);
    }

    /**
     * Returns the physical properties for a flow relative one.
     *
     * @param name the name of the property
     * @return the names or {@code null} if this is not a flow relative property
     */
    static Physical getPhysical(final String name) {
        return PHYSICAL.get(name);
    }

    /**
     * Returns the flow relative properties for a physical one.
     *
     * @param name the name of the property
     * @return the names or {@code null} if there is no flow relative property
     */
    static Logical getLogical(final String name) {
        return LOGICAL.get(name);
    }

    /**
     * Checks if one of the properties is a physical one, and the other one a flow relative property
     * for the same purpose. The order of these ones is important.
     *
     * @param first the name of the first property
     * @param second the name of the second property
     * @return true if one of them may overwrite the other one
     */
    static boolean isConflict(final String first, final String second) {
        final String group = GROUPS.get(first);
        return group != null
                && group.equals(GROUPS.get(second))
                && PHYSICAL.containsKey(first) != PHYSICAL.containsKey(second);
    }
}
