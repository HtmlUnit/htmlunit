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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.htmlunit.BrowserVersion;
import org.htmlunit.cssparser.dom.Property;
import org.htmlunit.cssparser.parser.selector.SelectorSpecificity;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * Helper for the css declaration blocks (the {@code style} attribute or the declarations of a css rule).
 * <p>
 * A declaration block is a map with the {@link StyleElement}s of the longhand properties. Shorthands
 * (e.g. {@code border}) are never part of the map; they are split when they are added and constructed from
 * the longhands when they are requested.
 * </p>
 *
 * @see <a href="https://drafts.csswg.org/cssom/#css-declaration-blocks">CSSOM - CSS Declaration Blocks</a>
 *
 * @author Ronald Brill
 */
public final class CssDeclarations {

    private CssDeclarations() {
        // util class
    }

    /**
     * Returns the name used to store the value.
     *
     * @param name the name of the property
     * @param browserVersion the browser version
     * @return the lower case name (the case of custom properties is unchanged); alias names are replaced
     */
    static String getName(final String name, final BrowserVersion browserVersion) {
        return CssShorthands.of(browserVersion).getName(name);
    }

    private static boolean isCustomProperty(final String name) {
        return name.startsWith("--");
    }

    /**
     * Checks if a property is set by the {@code all} shorthand.
     *
     * @param name the name of the property
     * @return true if the property is set
     */
    static boolean isPartOfAll(final String name) {
        return !isCustomProperty(name)
                    && !"direction".equals(name) && !"unicode-bidi".equals(name) && !CssShorthands.ALL.equals(name);
    }

    /**
     * Converts the declarations.
     *
     * @param properties the declarations
     * @param specificity the specificity of the declarations
     * @param browserVersion the browser version
     * @param quirks true if the page is in quirks mode
     * @return the declaration block
     */
    public static LinkedHashMap<String, StyleElement> parse(final List<Property> properties,
                final SelectorSpecificity specificity, final BrowserVersion browserVersion, final boolean quirks) {
        final LinkedHashMap<String, StyleElement> block = new LinkedHashMap<>();
        for (final Property property : properties) {
            if (property.getValue() == null) {
                continue;
            }
            final List<StyleElement> elements = split(property.getName(), property.getValue().getCssText(),
                    property.isImportant() ? StyleElement.PRIORITY_IMPORTANT : "",
                    specificity, browserVersion, quirks);
            for (final StyleElement element : elements) {
                add(block, element);
            }
        }
        return block;
    }

    /**
     * Fast path for style attributes with simple values only (e.g. {@code display: none; margin: 0 auto});
     * the css parser is much more expensive.
     *
     * @param style the text of the declarations
     * @param specificity the specificity of the declarations
     * @param browserVersion the browser version
     * @param quirks true if the page is in quirks mode
     * @return the declaration block or {@code null} if the parser is required
     */
    public static LinkedHashMap<String, StyleElement> parseSimple(final String style,
                final SelectorSpecificity specificity, final BrowserVersion browserVersion, final boolean quirks) {
        final LinkedHashMap<String, StyleElement> block = new LinkedHashMap<>();
        final int length = style.length();
        int start = 0;
        while (start < length) {
            int end = style.indexOf(';', start);
            if (end == -1) {
                end = length;
            }
            final int nameStart = skipBlanks(style, start, end);
            if (nameStart < end) {
                int nameEnd = nameStart;
                while (nameEnd < end && (style.charAt(nameEnd) >= 'a' && style.charAt(nameEnd) <= 'z'
                                            || style.charAt(nameEnd) == '-' && nameEnd > nameStart)) {
                    nameEnd++;
                }
                if (nameEnd == nameStart || nameEnd == end || style.charAt(nameEnd) != ':') {
                    return null;
                }
                final String value = style.substring(skipBlanks(style, nameEnd + 1, end), end);
                if (!CssTokens.isNormalized(value)) {
                    return null;
                }
                final String name = style.substring(nameStart, nameEnd);
                for (final StyleElement element
                            : split(name, value, "", specificity, browserVersion, quirks)) {
                    add(block, element);
                }
            }
            start = end + 1;
        }
        return block;
    }

    private static int skipBlanks(final String text, final int start, final int end) {
        int pos = start;
        while (pos < end && text.charAt(pos) == ' ') {
            pos++;
        }
        return pos;
    }

    private static void add(final Map<String, StyleElement> block, final StyleElement element) {
        final String name = element.getName();
        if (!element.isImportant()) {
            final StyleElement old = block.get(name);
            if (old != null && old.isImportant()) {
                return;
            }
            if (isPartOfAll(name)) {
                final StyleElement all = block.get(CssShorthands.ALL);
                if (all != null && all.isImportant()) {
                    return;
                }
            }
        }

        if (CssShorthands.ALL.equals(name)) {
            block.values().removeIf(old -> isPartOfAll(old.getName())
                                                && (element.isImportant() || !old.isImportant()));
        }
        // the last one is also the last one in the block
        block.remove(name);
        block.put(name, element);
    }

    /**
     * Splits a declaration into the longhands.
     *
     * @param propertyName the name
     * @param value the value
     * @param priority the priority
     * @param specificity the specificity
     * @param browserVersion the browser version
     * @param quirks true if the page is in quirks mode
     * @return the elements for the longhands (or a single element if this is not a shorthand);
     *         an empty list if the value of a shorthand is not valid
     */
    static List<StyleElement> split(final String propertyName, final String value, final String priority,
                final SelectorSpecificity specificity, final BrowserVersion browserVersion, final boolean quirks) {
        final CssShorthands shorthands = CssShorthands.of(browserVersion);
        final String name = getName(propertyName, browserVersion);
        if (!shorthands.isShorthand(name)) {
            if (CssShorthands.ALL.equals(name) && AbstractCssStyleDeclaration.getCssWideKeyword(value) == null) {
                return List.of();
            }
            return List.of(new StyleElement(name, value, priority, specificity));
        }

        final List<StyleElement> elements = new ArrayList<>();
        final long index = StyleElement.nextIndex();
        if (isPending(name, value)) {
            for (final String longhand : shorthands.getLonghands(name)) {
                elements.add(new PendingStyleElement(longhand, name, value.trim(), priority, specificity, index));
            }
            return elements;
        }
        for (final Map.Entry<String, String> entry : shorthands.expand(name, value, quirks).entrySet()) {
            elements.add(new StyleElement(entry.getKey(), entry.getValue(), priority, specificity, index));
        }
        return elements;
    }

    private static boolean isPending(final String name, final String value) {
        return CssTokens.hasSubstitution(value)
                || "font".equals(name) && CssShorthand.Font.isSystemFont(value);
    }

    /**
     * Sets a value like the CSSOM api. In contrast to the parsing an already available declaration
     * is updated at the current position and the priority of the old one is ignored.
     *
     * @param block the declaration block
     * @param name the name
     * @param value the value
     * @param priority the priority
     * @param browserVersion the browser version
     * @param quirks true if the page is in quirks mode
     * @return false if the value is not valid
     */
    public static boolean set(final Map<String, StyleElement> block, final String name, final String value,
                final String priority, final BrowserVersion browserVersion, final boolean quirks) {
        final List<StyleElement> elements = split(name, value, priority,
                SelectorSpecificity.FROM_STYLE_ATTRIBUTE, browserVersion, quirks);
        if (elements.isEmpty()) {
            return false;
        }

        for (final StyleElement element : elements) {
            final String longhand = element.getName();
            if (CssShorthands.ALL.equals(longhand)) {
                block.keySet().removeIf(CssDeclarations::isPartOfAll);
            }
            else if (block.containsKey(longhand) && isOverwritten(block, longhand)) {
                block.remove(longhand);
            }
            block.put(longhand, element);
        }
        return true;
    }

    /**
     * Checks if a declaration block changed by {@link #set(Map, String, String, String, BrowserVersion, boolean)}
     * is the same as the result of parsing the text of this block.
     *
     * @param name the name used for the change
     * @param value the value used for the change
     * @param browserVersion the browser version
     * @return false if the parser is required to normalize the value
     */
    public static boolean isNormalized(final String name, final String value, final BrowserVersion browserVersion) {
        // the values of the longhands are already normalized if they are set by a shorthand
        return CssTokens.isNormalized(value)
                || CssShorthands.of(browserVersion).isShorthand(getName(name, browserVersion));
    }

    /**
     * Checks if there is a later declaration of the counterpart (e.g. margin-left and margin-inline-start).
     * @param block the declaration block
     * @param name the name of the longhand
     * @return true if the position of the declaration is important
     */
    private static boolean isOverwritten(final Map<String, StyleElement> block, final String name) {
        boolean found = false;
        for (final String other : block.keySet()) {
            if (found) {
                if (CssLogicalProperties.isConflict(name, other)) {
                    return true;
                }
            }
            else {
                found = other.equals(name);
            }
        }
        return false;
    }

    /**
     * Removes a property; for a shorthand all the longhands are removed.
     *
     * @param block the declaration block
     * @param propertyName the name
     * @param browserVersion the browser version
     * @return the old value; {@code null} if nothing was removed
     */
    public static String remove(final Map<String, StyleElement> block, final String propertyName,
                final BrowserVersion browserVersion) {
        final CssShorthands shorthands = CssShorthands.of(browserVersion);
        final String name = getName(propertyName, browserVersion);
        if (!shorthands.isShorthand(name)) {
            final StyleElement old = block.remove(name);
            return old == null ? null : old.getValue();
        }

        final StyleElement old = get(block, name, browserVersion);
        boolean removed = false;
        for (final String longhand : shorthands.getLonghands(name)) {
            removed = block.remove(longhand) != null || removed;
        }
        if (!removed) {
            return null;
        }
        return old == null ? "" : old.getValue();
    }

    /**
     * Returns the declaration of a property.
     *
     * @param block the declaration block
     * @param propertyName the name of a longhand or a shorthand
     * @param browserVersion the browser version
     * @return the element or {@code null} if there is no declaration; for a shorthand the
     *         result is also {@code null} if there is no value for the combination of the longhands
     */
    public static StyleElement get(final Map<String, StyleElement> block, final String propertyName,
                final BrowserVersion browserVersion) {
        if (block.isEmpty()) {
            return null;
        }
        final CssShorthands shorthands = CssShorthands.of(browserVersion);
        final String name = shorthands.getName(propertyName);
        if (!shorthands.isShorthand(name)) {
            return getLonghand(block, name, shorthands);
        }

        final StyleElement first = getLonghand(block, shorthands.getLonghands(name).get(0), shorthands);
        if (first == null) {
            return null;
        }
        boolean equal = true;
        for (final String longhand : shorthands.getLonghands(name)) {
            final StyleElement other = getLonghand(block, longhand, shorthands);
            if (other == null || other.isImportant() != first.isImportant()) {
                return null;
            }
            equal = equal && first instanceof PendingStyleElement pending && pending.isSameDeclaration(other);
        }
        final String value;
        if (first instanceof PendingStyleElement pending) {
            value = equal && name.equals(pending.getShorthand()) ? pending.getShorthandValue() : "";
        }
        else {
            value = shorthands.serialize(name,
                    longhand -> getLonghand(block, longhand, shorthands).getValue(), false);
        }
        if (value.isEmpty()) {
            return null;
        }
        return new StyleElement(name, value, first.getPriority(), first.getSpecificity(), first.getIndex());
    }

    /**
     * Returns the declaration of a longhand.
     *
     * @param block the declaration block
     * @param name the name used to store the value
     * @param shorthands the shorthands
     * @return the element or {@code null} if there is no declaration
     */
    static StyleElement getLonghand(final Map<String, StyleElement> block, final String name,
                final CssShorthands shorthands) {
        final StyleElement element = block.get(name);
        if (element != null) {
            return element;
        }
        final StyleElement all = block.get(CssShorthands.ALL);
        return all != null && isPartOfAll(name) && shorthands.getDefinition(name) != null ? all : null;
    }

    /**
     * Constructs the text of the declaration block; shorthands are used if possible.
     *
     * @see <a href="https://drafts.csswg.org/cssom/#serialize-a-css-declaration-block">
     *      CSSOM - serialize a CSS declaration block</a>
     *
     * @param block the declaration block
     * @param browserVersion the browser version
     * @return the text
     */
    public static String toCssText(final Map<String, StyleElement> block, final BrowserVersion browserVersion) {
        final StringBuilder sb = new StringBuilder(block.size() * 32);
        for (final StyleElement element : collapse(block, browserVersion)) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(element.getName())
                .append(": ")
                .append(AbstractCssStyleDeclaration.normalizeCase(element.getName(), element.getValue()));
            if (element.isImportant()) {
                sb.append(" !").append(StyleElement.PRIORITY_IMPORTANT);
            }
            sb.append(';');
        }
        return sb.toString();
    }

    /**
     * Replaces the longhands by shorthands if possible.
     *
     * @param block the declaration block
     * @param browserVersion the browser version
     * @return the declarations
     */
    static List<StyleElement> collapse(final Map<String, StyleElement> block, final BrowserVersion browserVersion) {
        final CssShorthands shorthands = CssShorthands.of(browserVersion);
        final List<StyleElement> result = new ArrayList<>(block.size());
        final Set<String> done = new HashSet<>();

        // If a part of a shorthand with var() is overwritten, the browsers have no text for the rest
        // ('margin-left: ;'). The style attribute is the only place to store the values, therefore the
        // shorthand is used; it has to be in front of the other ones
        for (final StyleElement element : block.values()) {
            if (element instanceof PendingStyleElement pending
                    && !done.contains(element.getName())
                    && !isComplete(block, pending, shorthands)) {
                result.add(new StyleElement(pending.getShorthand(), pending.getShorthandValue(),
                        pending.getPriority(), pending.getSpecificity(), pending.getIndex()));
                for (final StyleElement other : block.values()) {
                    if (pending.isSameDeclaration(other)) {
                        done.add(other.getName());
                    }
                }
            }
        }

        Map<String, Integer> positions = null;
        for (final StyleElement element : block.values()) {
            final String name = element.getName();
            if (done.contains(name)) {
                continue;
            }

            StyleElement collapsed = null;
            for (final String shorthand : shorthands.getShorthands(name)) {
                final List<String> longhands = shorthands.getLonghands(shorthand);
                if (!isAvailable(block, longhands, done)) {
                    continue;
                }
                if (positions == null) {
                    positions = positions(block);
                }
                if (isInterleaved(positions, longhands)) {
                    continue;
                }
                collapsed = get(block, shorthand, browserVersion);
                if (collapsed != null) {
                    done.addAll(longhands);
                    break;
                }
            }
            if (collapsed == null) {
                done.add(name);
                collapsed = element;
            }
            result.add(collapsed);
        }
        return result;
    }

    private static boolean isComplete(final Map<String, StyleElement> block, final PendingStyleElement pending,
                final CssShorthands shorthands) {
        for (final String longhand : shorthands.getLonghands(pending.getShorthand())) {
            if (!pending.isSameDeclaration(block.get(longhand))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isAvailable(final Map<String, StyleElement> block, final List<String> longhands,
                final Set<String> done) {
        for (final String longhand : longhands) {
            if (!block.containsKey(longhand) || done.contains(longhand)) {
                return false;
            }
        }
        return true;
    }

    private static Map<String, Integer> positions(final Map<String, StyleElement> block) {
        final Map<String, Integer> positions = new HashMap<>();
        for (final String name : block.keySet()) {
            positions.put(name, positions.size());
        }
        return positions;
    }

    /**
     * Checks for a declaration of the counterpart (e.g. margin-left and margin-inline-start)
     * in between the longhands.
     *
     * @param positions the positions of all declarations
     * @param longhands the longhands
     * @return true if the order of the declarations is important
     */
    private static boolean isInterleaved(final Map<String, Integer> positions, final List<String> longhands) {
        int first = Integer.MAX_VALUE;
        int last = -1;
        for (final String longhand : longhands) {
            final int position = positions.get(longhand);
            first = Math.min(first, position);
            last = Math.max(last, position);
        }
        if (last - first < longhands.size()) {
            return false;
        }
        for (final Map.Entry<String, Integer> entry : positions.entrySet()) {
            if (entry.getValue() > first && entry.getValue() < last) {
                for (final String longhand : longhands) {
                    if (CssLogicalProperties.isConflict(longhand, entry.getKey())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
