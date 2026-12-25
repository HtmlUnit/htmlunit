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

import static org.htmlunit.css.CssTokens.COMMA;
import static org.htmlunit.css.CssTokens.SLASH;
import static org.htmlunit.css.CssTokens.keyword;
import static org.htmlunit.css.CssTokens.length;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * A css shorthand property; knows how to split the value into the values of the longhand
 * properties and how to construct the (shortest) value out of the values of the longhands.
 * <p>
 * The array with the values of the longhands always has the same order as {@link #getLonghands()}.
 * </p>
 *
 * @author Ronald Brill
 */
abstract class CssShorthand {

    static final String NONE = "none";
    static final String NORMAL = "normal";
    static final String AUTO = "auto";
    static final String CURRENTCOLOR = "currentcolor";
    static final String MEDIUM = "medium";

    private final String name_;
    private final List<String> longhands_;

    /**
     * Ctor.
     *
     * @param name the name of the shorthand
     * @param longhands the names of the longhands
     */
    CssShorthand(final String name, final String... longhands) {
        name_ = name;
        longhands_ = List.of(longhands);
    }

    /**
     * Returns the name.
     * @return the name of the shorthand property
     */
    String getName() {
        return name_;
    }

    /**
     * Returns the names of the longhands.
     * @return the names of the longhands
     */
    List<String> getLonghands() {
        return longhands_;
    }

    /**
     * Splits the value.
     *
     * @param tokens the tokens of the value
     * @param quirks true if the page is in quirks mode (numbers without a unit are valid for some properties)
     * @return the values of the longhands or {@code null} if the value is invalid
     */
    abstract String[] expand(List<String> tokens, boolean quirks);

    /**
     * Constructs the value of the shorthand.
     *
     * @param values the values of the longhands
     * @return the value or an empty string if there is no value for this combination
     */
    abstract String serialize(String[] values);

    /**
     * Constructs the computed value of the shorthand.
     *
     * @param values the computed values of the longhands
     * @param chromium true if the output has to be like chromium
     * @return the value or an empty string if there is no value for this combination
     */
    String serializeComputed(final String[] values, final boolean chromium) {
        return serialize(values);
    }

    /** The result of a successful match. */
    record Match(String value, int count) {
    }

    /** Matches a part of the value. */
    @FunctionalInterface
    interface Matcher {
        /**
         * Tries to match one or more tokens.
         *
         * @param tokens the tokens
         * @param pos the position of the first token
         * @return the match or {@code null}
         */
        Match match(List<String> tokens, int pos);
    }

    /**
     * Creates a matcher for a single token.
     *
     * @param check returns the value or {@code null} if the token does not match
     * @return the matcher
     */
    static Matcher single(final UnaryOperator<String> check) {
        return (tokens, pos) -> {
            final String value = check.apply(tokens.get(pos));
            return value == null ? null : new Match(value, 1);
        };
    }

    /**
     * Creates a matcher for keywords.
     *
     * @param keywords the keywords
     * @return the matcher
     */
    static Matcher keywords(final String... keywords) {
        return single(token -> keyword(token, keywords));
    }

    /**
     * Creates a matcher for a list of different keywords; the keywords are returned in the order
     * of the definition.
     *
     * @param keywords the keywords
     * @return the matcher
     */
    static Matcher keywordSet(final String... keywords) {
        return (tokens, pos) -> {
            final boolean[] found = new boolean[keywords.length];
            int count = 0;
            for (int i = pos; i < tokens.size(); i++) {
                final int index = Arrays.asList(keywords).indexOf(keyword(tokens.get(i), keywords));
                if (index == -1 || found[index]) {
                    break;
                }
                found[index] = true;
                count++;
            }
            if (count == 0) {
                return null;
            }
            final StringBuilder sb = new StringBuilder();
            for (int i = 0; i < keywords.length; i++) {
                if (found[i]) {
                    append(sb, keywords[i]);
                }
            }
            return new Match(sb.toString(), count);
        };
    }

    /**
     * Combines two matchers.
     *
     * @param first the first
     * @param second used if the first one does not match
     * @return the matcher
     */
    static Matcher or(final Matcher first, final Matcher second) {
        return (tokens, pos) -> {
            final Match match = first.match(tokens, pos);
            return match == null ? second.match(tokens, pos) : match;
        };
    }

    /**
     * Appends the value; separated by a blank.
     *
     * @param sb the builder
     * @param value the value
     */
    static void append(final StringBuilder sb, final String value) {
        if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(value);
    }

    private static boolean allEqual(final String[] values) {
        for (int i = 1; i < values.length; i++) {
            if (!values[0].equals(values[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * Expands one to four values to the four sides (or corners).
     *
     * @param values the values
     * @return the four values
     */
    static String[] toSides(final List<String> values) {
        final String top = values.get(0);
        final String right = values.size() > 1 ? values.get(1) : top;
        final String bottom = values.size() > 2 ? values.get(2) : top;
        final String left = values.size() > 3 ? values.get(3) : right;
        return new String[] {top, right, bottom, left};
    }

    /**
     * Constructs the shortest notation of the values for the four sides (or corners).
     *
     * @param sides the four values
     * @return one to four values
     */
    static String fromSides(final String... sides) {
        if (!sides[1].equals(sides[3])) {
            return String.join(" ", sides);
        }
        if (!sides[0].equals(sides[2])) {
            return sides[0] + ' ' + sides[1] + ' ' + sides[2];
        }
        if (!sides[0].equals(sides[1])) {
            return sides[0] + ' ' + sides[1];
        }
        return sides[0];
    }

    /** Four values, the missing ones are the same as on the opposite side (e.g. margin). */
    static class Sides extends CssShorthand {
        private final Function<Boolean, UnaryOperator<String>> check_;

        /**
         * Ctor.
         *
         * @param name the name of the shorthand
         * @param check returns the check for a value depending on the quirks mode
         * @param longhands the names of the longhands
         */
        Sides(final String name, final Function<Boolean, UnaryOperator<String>> check, final String... longhands) {
            super(name, longhands);
            check_ = check;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            if (tokens.size() > 4) {
                return null;
            }
            final UnaryOperator<String> check = check_.apply(quirks);
            final List<String> values = new ArrayList<>(4);
            for (final String token : tokens) {
                final String value = check.apply(token);
                if (value == null) {
                    return null;
                }
                values.add(value);
            }
            return toSides(values);
        }

        @Override
        String serialize(final String[] values) {
            return fromSides(values);
        }
    }

    /** One value for each longhand; if there is only one, it is used for all of them (e.g. gap). */
    static class Repeated extends CssShorthand {
        private final Matcher matcher_;

        Repeated(final String name, final Matcher matcher, final String... longhands) {
            super(name, longhands);
            matcher_ = matcher;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] values = new String[getLonghands().size()];
            int count = 0;
            int pos = 0;
            while (pos < tokens.size()) {
                final Match match = count < values.length ? matcher_.match(tokens, pos) : null;
                if (match == null) {
                    return null;
                }
                values[count] = match.value();
                count++;
                pos += match.count();
            }
            if (count == 1) {
                Arrays.fill(values, values[0]);
                return values;
            }
            return count == values.length ? values : null;
        }

        @Override
        String serialize(final String[] values) {
            return allEqual(values) ? values[0] : String.join(" ", values);
        }
    }

    /** All longhands have the same value (e.g. marker). */
    static class Same extends CssShorthand {
        private final UnaryOperator<String> check_;

        Same(final String name, final UnaryOperator<String> check, final String... longhands) {
            super(name, longhands);
            check_ = check;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String value = tokens.size() == 1 ? check_.apply(tokens.get(0)) : null;
            if (value == null) {
                return null;
            }
            final String[] values = new String[getLonghands().size()];
            Arrays.fill(values, value);
            return values;
        }

        @Override
        String serialize(final String[] values) {
            return allEqual(values) ? values[0] : "";
        }
    }

    /** One of the components of a {@link Components} shorthand. */
    record Component(String longhand, String initial, Matcher matcher) {
    }

    /** Defines when the computed value contains also the initial values. */
    enum Full {
        /** Never. */
        NEVER,
        /** Always. */
        ALWAYS,
        /** Only for chromium. */
        CHROMIUM,
        /** Only for firefox. */
        FIREFOX;

        boolean matches(final boolean chromium) {
            return this == ALWAYS || this == CHROMIUM && chromium || this == FIREFOX && !chromium;
        }
    }

    /**
     * The values of the longhands in any order, all of them are optional (e.g. outline).
     * The order of the components is also the order of the serialization.
     */
    static class Components extends CssShorthand {
        private final Component[] components_;
        private final int fallback_;
        private final Full full_;

        /**
         * Ctor.
         *
         * @param name the name of the shorthand
         * @param fallback the component used for the serialization if all values are the initial ones
         * @param full defines when the computed value contains also the initial values
         * @param components the components
         */
        Components(final String name, final int fallback, final Full full, final Component... components) {
            super(name, Arrays.stream(components).map(Component::longhand).toArray(String[]::new));
            components_ = components;
            fallback_ = fallback;
            full_ = full;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] values = new String[components_.length];
            int pos = 0;
            while (pos < tokens.size()) {
                final int count = matchNext(tokens, pos, values);
                if (count == 0) {
                    return null;
                }
                pos += count;
            }
            return complete(values);
        }

        int matchNext(final List<String> tokens, final int pos, final String[] values) {
            for (int i = 0; i < components_.length; i++) {
                if (values[i] == null && components_[i].matcher() != null) {
                    final Match match = components_[i].matcher().match(tokens, pos);
                    if (match != null) {
                        values[i] = match.value();
                        return match.count();
                    }
                }
            }
            return 0;
        }

        String[] complete(final String[] values) {
            for (int i = 0; i < values.length; i++) {
                if (values[i] == null) {
                    values[i] = components_[i].initial();
                }
            }
            return values;
        }

        @Override
        String serialize(final String[] values) {
            final StringBuilder sb = new StringBuilder();
            for (int i = 0; i < values.length; i++) {
                if (!components_[i].initial().equals(values[i])) {
                    append(sb, values[i]);
                }
            }
            return sb.length() == 0 ? values[fallback_] : sb.toString();
        }

        @Override
        String serializeComputed(final String[] values, final boolean chromium) {
            return full_.matches(chromium) ? String.join(" ", values) : serialize(values);
        }
    }

    /** The {@code list-style} shorthand; 'none' is valid for the type and also for the image. */
    static final class ListStyle extends Components {

        ListStyle(final Component... components) {
            super("list-style", 0, Full.CHROMIUM, components);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] values = new String[3];
            int nones = 0;
            int pos = 0;
            while (pos < tokens.size()) {
                if (NONE.equalsIgnoreCase(tokens.get(pos))) {
                    nones++;
                    pos++;
                    continue;
                }
                final int count = matchNext(tokens, pos, values);
                if (count == 0) {
                    return null;
                }
                pos += count;
            }
            if (nones > 0) {
                // the type goes first; the default of the image is 'none' also
                if (values[2] == null) {
                    values[2] = NONE;
                    nones--;
                }
                if (nones > 0 && values[1] == null) {
                    nones--;
                }
                if (nones > 0) {
                    return null;
                }
            }
            return complete(values);
        }
    }

    /**
     * A shorthand setting the same value for groups of longhands (e.g. border-block or border).
     * The first groups are defined by the components of the wrapped shorthand, all the other
     * longhands are reset to the initial value.
     */
    static final class Border extends CssShorthand {
        private final CssShorthand side_;
        private final int sides_;
        private final String[] resets_;

        /**
         * Ctor.
         *
         * @param name the name
         * @param side the shorthand for one side (width style color)
         * @param sides the number of sides
         * @param resets the initial values of the last longhands
         * @param longhands the names of the longhands
         */
        Border(final String name, final CssShorthand side, final int sides, final String[] resets,
                    final String... longhands) {
            super(name, longhands);
            side_ = side;
            sides_ = sides;
            resets_ = resets;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] side = side_.expand(tokens, quirks);
            if (side == null) {
                return null;
            }
            final String[] values = new String[getLonghands().size()];
            for (int i = 0; i < side.length; i++) {
                Arrays.fill(values, i * sides_, (i + 1) * sides_, side[i]);
            }
            System.arraycopy(resets_, 0, values, side.length * sides_, resets_.length);
            return values;
        }

        private String[] side(final String[] values) {
            final int groups = side_.getLonghands().size();
            final String[] side = new String[groups];
            for (int i = 0; i < groups; i++) {
                if (!allEqual(Arrays.copyOfRange(values, i * sides_, (i + 1) * sides_))) {
                    return null;
                }
                side[i] = values[i * sides_];
            }
            for (int i = 0; i < resets_.length; i++) {
                if (!resets_[i].equals(values[groups * sides_ + i])) {
                    return null;
                }
            }
            return side;
        }

        @Override
        String serialize(final String[] values) {
            final String[] side = side(values);
            return side == null ? "" : side_.serialize(side);
        }

        @Override
        String serializeComputed(final String[] values, final boolean chromium) {
            final String[] side = side(values);
            return side == null ? "" : side_.serializeComputed(side, chromium);
        }
    }

    /** The {@code border-radius} shorthand. */
    static final class BorderRadius extends CssShorthand {

        BorderRadius(final String name, final String... longhands) {
            super(name, longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final List<List<String>> parts = CssTokens.split(tokens, SLASH);
            final String[] horizontal = radii(parts.get(0));
            if (horizontal == null || parts.size() > 2) {
                return null;
            }
            if (parts.size() == 1) {
                return horizontal;
            }
            final String[] vertical = radii(parts.get(1));
            if (vertical == null) {
                return null;
            }
            for (int i = 0; i < 4; i++) {
                if (!horizontal[i].equals(vertical[i])) {
                    horizontal[i] += ' ' + vertical[i];
                }
            }
            return horizontal;
        }

        private static String[] radii(final List<String> tokens) {
            if (tokens.isEmpty() || tokens.size() > 4) {
                return null;
            }
            final List<String> radii = new ArrayList<>(4);
            for (final String token : tokens) {
                final String radius = length(token, true, false);
                if (radius == null) {
                    return null;
                }
                radii.add(radius);
            }
            return toSides(radii);
        }

        @Override
        String serialize(final String[] values) {
            final String[] horizontal = new String[4];
            final String[] vertical = new String[4];
            for (int i = 0; i < 4; i++) {
                final List<String> radii = CssTokens.tokenize(values[i]);
                if (radii == null || radii.isEmpty()) {
                    return "";
                }
                horizontal[i] = radii.get(0);
                vertical[i] = radii.get(radii.size() - 1);
            }
            final String first = fromSides(horizontal);
            final String second = fromSides(vertical);
            return first.equals(second) ? first : first + " / " + second;
        }
    }

    /** The {@code border-image} shorthand; source, slice, width, outset, repeat. */
    static final class BorderImage extends CssShorthand {
        /** The initial values. */
        static final String[] INITIAL = {NONE, "100%", "1", "0", "stretch"};

        BorderImage(final String... longhands) {
            super("border-image", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] values = new String[5];
            int pos = 0;
            while (pos < tokens.size()) {
                final String token = tokens.get(pos);
                if (values[0] == null && (NONE.equalsIgnoreCase(token) || CssTokens.isImage(token))) {
                    values[0] = CssTokens.isImage(token) ? token : NONE;
                    pos++;
                    continue;
                }

                final String repeat = repeat(token);
                if (repeat != null) {
                    if (values[4] != null) {
                        return null;
                    }
                    values[4] = repeat;
                    pos++;
                    final String second = pos < tokens.size() ? repeat(tokens.get(pos)) : null;
                    if (second != null) {
                        pos++;
                        if (!second.equals(repeat)) {
                            values[4] = repeat + ' ' + second;
                        }
                    }
                    continue;
                }

                if (values[1] != null) {
                    return null;
                }
                pos = slice(tokens, pos, values);
                if (pos == -1) {
                    return null;
                }
            }
            for (int i = 0; i < values.length; i++) {
                if (values[i] == null) {
                    values[i] = INITIAL[i];
                }
            }
            return values;
        }

        private static String repeat(final String token) {
            return keyword(token, "stretch", "repeat", "round", "space");
        }

        private static int slice(final List<String> tokens, final int start, final String[] values) {
            int pos = start;
            boolean fill = false;
            final List<String> numbers = new ArrayList<>();
            while (pos < tokens.size()) {
                final String token = tokens.get(pos);
                if ("fill".equalsIgnoreCase(token) && !fill) {
                    fill = true;
                }
                else if (CssTokens.isNumber(token, false)
                            || CssTokens.isPercentage(token) && token.charAt(0) != '-') {
                    numbers.add(token);
                }
                else {
                    break;
                }
                pos++;
            }
            if (numbers.isEmpty() || numbers.size() > 4) {
                return -1;
            }
            values[1] = fromSides(toSides(numbers)) + (fill ? " fill" : "");

            if (pos < tokens.size() && SLASH.equals(tokens.get(pos))) {
                pos++;
                final int widthStart = pos;
                pos = sides(tokens, pos, values, 2);
                if (pos < tokens.size() && SLASH.equals(tokens.get(pos))) {
                    final int outsetStart = pos + 1;
                    pos = sides(tokens, outsetStart, values, 3);
                    if (pos == outsetStart) {
                        return -1;
                    }
                }
                else if (pos == widthStart) {
                    return -1;
                }
            }
            return pos;
        }

        private static int sides(final List<String> tokens, final int start, final String[] values, final int index) {
            int pos = start;
            final List<String> sides = new ArrayList<>(4);
            while (pos < tokens.size() && sides.size() < 4) {
                final String token = tokens.get(pos);
                String value = null;
                if (CssTokens.isNumber(token, false)) {
                    value = token;
                }
                else if (index == 2) {
                    value = AUTO.equalsIgnoreCase(token) ? AUTO : length(token, true, false);
                }
                else {
                    value = length(token, false, false);
                }
                if (value == null) {
                    break;
                }
                sides.add(value);
                pos++;
            }
            if (!sides.isEmpty()) {
                values[index] = fromSides(toSides(sides));
            }
            return pos;
        }

        @Override
        String serialize(final String[] values) {
            final StringBuilder sb = new StringBuilder();
            if (!INITIAL[0].equals(values[0])) {
                sb.append(values[0]);
            }
            final boolean width = !INITIAL[2].equals(values[2]);
            final boolean outset = !INITIAL[3].equals(values[3]);
            if (width || outset || !INITIAL[1].equals(values[1])) {
                append(sb, values[1]);
                if (width) {
                    sb.append(" / ").append(values[2]);
                }
                if (outset) {
                    sb.append(width ? " / " : " / / ").append(values[3]);
                }
            }
            if (!INITIAL[4].equals(values[4])) {
                append(sb, values[4]);
            }
            return sb.length() == 0 ? NONE : sb.toString();
        }
    }

    /** The {@code flex} shorthand; grow, shrink, basis. */
    static final class Flex extends CssShorthand {

        Flex(final String... longhands) {
            super("flex", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            if (tokens.size() == 1 && NONE.equalsIgnoreCase(tokens.get(0))) {
                return new String[] {"0", "0", AUTO};
            }

            final String[] values = new String[3];
            boolean lastWasGrow = false;
            for (final String token : tokens) {
                if (CssTokens.isNumber(token, false)
                        && (values[0] == null || lastWasGrow && values[1] == null
                                || !"0".equals(token) && CssTokens.isPlainNumber(token))) {
                    if (values[0] == null) {
                        values[0] = token;
                        lastWasGrow = true;
                        continue;
                    }
                    if (!lastWasGrow || values[1] != null) {
                        return null;
                    }
                    values[1] = token;
                    lastWasGrow = false;
                    continue;
                }

                lastWasGrow = false;
                if (values[2] != null) {
                    return null;
                }
                values[2] = keyword(token, AUTO, "content", "min-content", "max-content", "fit-content");
                if (values[2] == null) {
                    values[2] = length(token, true, false);
                }
                if (values[2] == null) {
                    return null;
                }
            }
            return new String[] {values[0] == null ? "1" : values[0],
                                 values[1] == null ? "1" : values[1],
                                 values[2] == null ? "0%" : values[2]};
        }

        @Override
        String serialize(final String[] values) {
            return String.join(" ", values);
        }
    }

    /** The {@code columns} shorthand; width, count, height, wrap. */
    static final class Columns extends CssShorthand {

        Columns(final String... longhands) {
            super("columns", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final List<List<String>> parts = CssTokens.split(tokens, SLASH);
            final List<String> first = parts.get(0);
            if (first.isEmpty() || first.size() > 2 || parts.size() > 2) {
                return null;
            }

            final String[] values = new String[4];
            int autos = 0;
            for (final String token : first) {
                if (AUTO.equalsIgnoreCase(token)) {
                    autos++;
                }
                else if (values[1] == null && CssTokens.isInteger(token)
                            && token.charAt(0) != '-' && !"0".equals(token)) {
                    values[1] = token;
                }
                else {
                    final String width = values[0] == null ? length(token, false, false) : null;
                    if (width == null) {
                        return null;
                    }
                    values[0] = width;
                }
            }
            if (autos + (values[0] == null ? 0 : 1) + (values[1] == null ? 0 : 1) != first.size()) {
                return null;
            }

            if (parts.size() == 2) {
                if (parts.get(1).size() != 1) {
                    return null;
                }
                final String token = parts.get(1).get(0);
                values[2] = AUTO.equalsIgnoreCase(token) ? AUTO : length(token, false, false);
                if (values[2] == null) {
                    return null;
                }
            }
            for (int i = 0; i < values.length; i++) {
                if (values[i] == null) {
                    values[i] = AUTO;
                }
            }
            return values;
        }

        @Override
        String serialize(final String[] values) {
            if (!AUTO.equals(values[3])) {
                return "";
            }
            final StringBuilder sb = new StringBuilder();
            if (!AUTO.equals(values[0])) {
                sb.append(values[0]);
            }
            if (!AUTO.equals(values[1])) {
                append(sb, values[1]);
            }
            if (sb.length() == 0) {
                sb.append(AUTO);
            }
            if (!AUTO.equals(values[2])) {
                sb.append(" / ").append(values[2]);
            }
            return sb.toString();
        }
    }

    /** The {@code place-*} shorthands. */
    static final class Place extends CssShorthand {
        private static final String[] POSITIONS =
            {"center", "start", "end", "flex-start", "flex-end", "self-start", "self-end", "left", "right"};

        private final String[] align_;
        private final String[] justify_;
        private final boolean content_;

        /**
         * Ctor.
         *
         * @param name the name
         * @param align the additional keywords of the first value
         * @param justify the additional keywords of the second value
         * @param longhands the names of the longhands
         */
        Place(final String name, final String[] align, final String[] justify, final String... longhands) {
            super(name, longhands);
            align_ = align;
            justify_ = justify;
            content_ = "place-content".equals(name);
        }

        private static Match match(final List<String> tokens, final int pos, final String[] keywords,
                    final boolean justify, final boolean baseline) {
            final String token = tokens.get(pos);
            final String value = keyword(token, keywords);
            if (value != null) {
                return new Match(value, 1);
            }
            final String next = pos + 1 < tokens.size() ? tokens.get(pos + 1) : null;
            if (baseline) {
                if ("baseline".equalsIgnoreCase(token)) {
                    return new Match("baseline", 1);
                }
                final String modifier = keyword(token, "first", "last");
                if (modifier != null && "baseline".equalsIgnoreCase(next)) {
                    return new Match("last".equals(modifier) ? "last baseline" : "baseline", 2);
                }
            }
            final String overflow = keyword(token, "safe", "unsafe");
            final String position = keyword(overflow == null ? token : next, POSITIONS);
            if (position == null || !justify && ("left".equals(position) || "right".equals(position))) {
                return null;
            }
            return overflow == null ? new Match(position, 1) : new Match(overflow + ' ' + position, 2);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final Match align = match(tokens, 0, align_, false, true);
            if (align == null) {
                return null;
            }
            if (align.count() == tokens.size()) {
                final boolean baseline = content_ && align.value().endsWith("baseline");
                return new String[] {align.value(), baseline ? "start" : align.value()};
            }
            final Match justify = match(tokens, align.count(), justify_, true, !content_);
            if (justify == null || align.count() + justify.count() != tokens.size()) {
                return null;
            }
            return new String[] {align.value(), justify.value()};
        }

        @Override
        String serialize(final String[] values) {
            return values[0].equals(values[1]) ? values[0] : values[0] + ' ' + values[1];
        }
    }

    /** The {@code white-space} shorthand; collapse, text-wrap-mode. */
    static final class WhiteSpace extends CssShorthand {
        private static final String[][] VALUES = {
            {NORMAL, "collapse", "wrap"},
            {"nowrap", "collapse", "nowrap"},
            {"pre", "preserve", "nowrap"},
            {"pre-wrap", "preserve", "wrap"},
            {"pre-line", "preserve-breaks", "wrap"}};

        WhiteSpace(final String... longhands) {
            super("white-space", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            if (tokens.size() == 1) {
                for (final String[] value : VALUES) {
                    if (value[0].equalsIgnoreCase(tokens.get(0))) {
                        return new String[] {value[1], value[2]};
                    }
                }
            }

            String collapse = null;
            String mode = null;
            for (final String token : tokens) {
                final String collapseValue = keyword(token, "collapse", "preserve", "preserve-breaks",
                                                            "preserve-spaces", "break-spaces");
                final String modeValue = keyword(token, "wrap", "nowrap");
                if (collapse == null && collapseValue != null) {
                    collapse = collapseValue;
                }
                else if (mode == null && modeValue != null) {
                    mode = modeValue;
                }
                else {
                    return null;
                }
            }
            return new String[] {collapse == null ? "collapse" : collapse, mode == null ? "wrap" : mode};
        }

        @Override
        String serialize(final String[] values) {
            for (final String[] value : VALUES) {
                if (value[1].equals(values[0]) && value[2].equals(values[1])) {
                    return value[0];
                }
            }
            return "wrap".equals(values[1]) ? values[0] : values[0] + ' ' + values[1];
        }
    }

    /** The {@code font-synthesis} shorthand; weight, style, small-caps, position. */
    static final class FontSynthesis extends CssShorthand {
        private static final String[] KEYWORDS = {"weight", "style", "small-caps", "position"};

        FontSynthesis(final String... longhands) {
            super("font-synthesis", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] values = {NONE, NONE, NONE, NONE};
            if (tokens.size() == 1 && NONE.equalsIgnoreCase(tokens.get(0))) {
                return values;
            }
            for (final String token : tokens) {
                final int index = Arrays.asList(KEYWORDS).indexOf(keyword(token, KEYWORDS));
                if (index == -1 || AUTO.equals(values[index])) {
                    return null;
                }
                values[index] = AUTO;
            }
            return values;
        }

        @Override
        String serialize(final String[] values) {
            final StringBuilder sb = new StringBuilder();
            for (int i = 0; i < values.length; i++) {
                if (AUTO.equals(values[i])) {
                    append(sb, KEYWORDS[i]);
                }
            }
            return sb.length() == 0 ? NONE : sb.toString();
        }
    }

    /** The {@code font-variant} shorthand. */
    static final class FontVariant extends Components {

        FontVariant(final Component... components) {
            super("font-variant", 0, Full.NEVER, components);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            if (tokens.size() == 1) {
                final String value = keyword(tokens.get(0), NORMAL, NONE);
                if (value != null) {
                    final String[] values = complete(new String[getLonghands().size()]);
                    values[0] = value;
                    return values;
                }
            }
            return super.expand(tokens, quirks);
        }

        @Override
        String serialize(final String[] values) {
            final String value = super.serialize(values);
            // 'none' can't be combined with something else
            return value.startsWith(NONE + ' ') ? "" : value;
        }
    }

    /** The {@code font} shorthand. */
    static final class Font extends CssShorthand {
        private static final String[] STRETCH = {
            "ultra-condensed", "extra-condensed", "condensed", "semi-condensed",
            "semi-expanded", "expanded", "extra-expanded", "ultra-expanded"};
        private static final String[] STRETCH_PERCENTAGES =
            {"50%", "62.5%", "75%", "87.5%", "112.5%", "125%", "150%", "200%"};
        private static final String[] GENERIC_FAMILIES =
            {"serif", "sans-serif", "cursive", "fantasy", "monospace", "system-ui", "math",
             "ui-serif", "ui-sans-serif", "ui-monospace", "ui-rounded"};
        private static final int STYLE = 0;
        private static final int CAPS = 1;
        private static final int WEIGHT = 2;
        private static final int STRETCH_INDEX = 3;
        private static final int SIZE = 4;
        private static final int LINE_HEIGHT = 5;
        private static final int FAMILY = 6;

        /** The names of the longhands set by the shorthand. */
        static final String[] LONGHANDS = {"font-style", "font-variant-caps", "font-weight", "font-stretch",
                                           "font-size", "line-height", "font-family"};

        /** The names (and initial values) of the longhands reset by the shorthand only. */
        static final String[][] RESETS = {
            {"font-variant-ligatures", NORMAL},
            {"font-variant-numeric", NORMAL},
            {"font-variant-east-asian", NORMAL},
            {"font-variant-alternates", NORMAL},
            {"font-variant-position", NORMAL},
            {"font-variant-emoji", NORMAL},
            {"font-size-adjust", NONE},
            {"font-language-override", NORMAL},
            {"font-kerning", AUTO},
            {"font-optical-sizing", AUTO},
            {"font-feature-settings", NORMAL},
            {"font-variation-settings", NORMAL}};

        Font(final String... longhands) {
            super("font", longhands);
        }

        /**
         * Checks for a system font; these ones can't be split.
         *
         * @param value the value
         * @return true if this is one of the keywords
         */
        static boolean isSystemFont(final String value) {
            return keyword(value.trim(), "caption", "icon", "menu", "message-box", "small-caption",
                                            "status-bar") != null;
        }

        /**
         * Returns the computed value of a longhand for a system font.
         *
         * @param longhand the name of the longhand
         * @param chromium true if the output has to be like chromium
         * @return the value
         */
        static String getSystemFontValue(final String longhand, final boolean chromium) {
            for (final String[] reset : RESETS) {
                if (reset[0].equals(longhand)) {
                    return reset[1];
                }
            }
            if (LONGHANDS[SIZE].equals(longhand)) {
                return "16px";
            }
            if (LONGHANDS[FAMILY].equals(longhand)) {
                return chromium ? "Arial" : "sans-serif";
            }
            return NORMAL;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] values = new String[LONGHANDS.length + RESETS.length];
            int normals = 0;
            int pos = 0;
            while (pos < tokens.size()) {
                final String token = tokens.get(pos);
                if (NORMAL.equalsIgnoreCase(token)) {
                    normals++;
                }
                else if (values[STYLE] == null && keyword(token, "italic", "oblique") != null) {
                    values[STYLE] = keyword(token, "italic", "oblique");
                    if ("oblique".equals(values[STYLE])
                            && pos + 1 < tokens.size() && CssTokens.isAngle(tokens.get(pos + 1))) {
                        pos++;
                        values[STYLE] += ' ' + tokens.get(pos);
                    }
                }
                else if (values[CAPS] == null && "small-caps".equalsIgnoreCase(token)) {
                    values[CAPS] = "small-caps";
                }
                else if (values[WEIGHT] == null && isWeight(token)) {
                    values[WEIGHT] = CssTokens.isPlainNumber(token)
                                        ? token : keyword(token, "bold", "bolder", "lighter");
                }
                else if (values[STRETCH_INDEX] == null && keyword(token, STRETCH) != null) {
                    values[STRETCH_INDEX] = keyword(token, STRETCH);
                }
                else {
                    break;
                }
                pos++;
            }

            if (pos >= tokens.size() || normals + countNotNull(values) > 4) {
                return null;
            }
            values[SIZE] = size(tokens.get(pos));
            if (values[SIZE] == null) {
                return null;
            }
            pos++;

            if (pos < tokens.size() && SLASH.equals(tokens.get(pos))) {
                pos++;
                if (pos >= tokens.size()) {
                    return null;
                }
                final String token = tokens.get(pos);
                if (NORMAL.equalsIgnoreCase(token)) {
                    values[LINE_HEIGHT] = NORMAL;
                }
                else {
                    values[LINE_HEIGHT] = CssTokens.isNumber(token, false) ? token : length(token, true, false);
                    if (values[LINE_HEIGHT] == null) {
                        return null;
                    }
                }
                pos++;
            }

            values[FAMILY] = family(tokens.subList(pos, tokens.size()));
            if (values[FAMILY] == null) {
                return null;
            }

            for (int i = 0; i < SIZE; i++) {
                if (values[i] == null) {
                    values[i] = NORMAL;
                }
            }
            if (values[LINE_HEIGHT] == null) {
                values[LINE_HEIGHT] = NORMAL;
            }
            for (int i = 0; i < RESETS.length; i++) {
                values[LONGHANDS.length + i] = RESETS[i][1];
            }
            return values;
        }

        private static int countNotNull(final String[] values) {
            int count = 0;
            for (final String value : values) {
                if (value != null) {
                    count++;
                }
            }
            return count;
        }

        private static boolean isWeight(final String token) {
            if (keyword(token, "bold", "bolder", "lighter") != null) {
                return true;
            }
            if (!CssTokens.isPlainNumber(token)) {
                return false;
            }
            final double weight = Double.parseDouble(token);
            return weight >= 1 && weight <= 1000;
        }

        private static String size(final String token) {
            final String size = keyword(token, "xx-small", "x-small", "small", MEDIUM, "large", "x-large",
                                                "xx-large", "xxx-large", "smaller", "larger", "math");
            return size == null ? length(token, true, false) : size;
        }

        private static String family(final List<String> tokens) {
            final StringBuilder sb = new StringBuilder();
            for (final List<String> family : CssTokens.split(tokens, COMMA)) {
                if (family.isEmpty()) {
                    return null;
                }
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                if (family.size() == 1) {
                    final String token = family.get(0);
                    if (!CssTokens.isString(token) && !CssTokens.isFunction(token, "generic")
                            && !isCustomIdent(token)) {
                        return null;
                    }
                    final String generic = keyword(token, GENERIC_FAMILIES);
                    sb.append(generic == null ? token : generic);
                    continue;
                }
                for (final String token : family) {
                    if (!CssTokens.isIdent(token)) {
                        return null;
                    }
                }
                sb.append(String.join(" ", family));
            }
            return sb.toString();
        }

        /**
         * Converts the keywords to the percentage.
         *
         * @param value the value of the font-stretch property
         * @return the computed value
         */
        static String toComputedStretch(final String value) {
            if (NORMAL.equalsIgnoreCase(value)) {
                return "100%";
            }
            final int index = Arrays.asList(STRETCH).indexOf(value);
            return index == -1 ? value : STRETCH_PERCENTAGES[index];
        }

        @Override
        String serialize(final String[] values) {
            return serialize(values, false);
        }

        @Override
        String serializeComputed(final String[] values, final boolean chromium) {
            return serialize(values, true);
        }

        private static String serialize(final String[] values, final boolean computed) {
            for (int i = 0; i < RESETS.length; i++) {
                if (!RESETS[i][1].equals(values[LONGHANDS.length + i])) {
                    return "";
                }
            }

            final StringBuilder sb = new StringBuilder();
            if (!NORMAL.equals(values[STYLE])) {
                append(sb, values[STYLE]);
            }
            if (!NORMAL.equals(values[CAPS])) {
                if (!"small-caps".equals(values[CAPS])) {
                    return "";
                }
                append(sb, values[CAPS]);
            }
            if (!NORMAL.equals(values[WEIGHT]) && !"400".equals(values[WEIGHT])) {
                append(sb, values[WEIGHT]);
            }
            if (!NORMAL.equals(values[STRETCH_INDEX]) && !"100%".equals(values[STRETCH_INDEX])) {
                String stretch = keyword(values[STRETCH_INDEX], STRETCH);
                if (computed) {
                    final int index = Arrays.asList(STRETCH_PERCENTAGES).indexOf(values[STRETCH_INDEX]);
                    stretch = index == -1 ? null : STRETCH[index];
                }
                if (stretch == null) {
                    return "";
                }
                append(sb, stretch);
            }
            append(sb, values[SIZE]);
            if (!NORMAL.equals(values[LINE_HEIGHT])) {
                sb.append(" / ").append(values[LINE_HEIGHT]);
            }
            append(sb, values[FAMILY]);
            return sb.toString();
        }
    }

    /**
     * Checks for a user defined identifier.
     *
     * @param token the token
     * @return true if this is an identifier, but no css wide keyword
     */
    static boolean isCustomIdent(final String token) {
        return CssTokens.isIdent(token)
                && AbstractCssStyleDeclaration.getCssWideKeyword(token) == null
                && !"default".equalsIgnoreCase(token);
    }

    /** The {@code grid-row}, {@code grid-column} and {@code grid-area} shorthands. */
    static final class GridLines extends CssShorthand {

        GridLines(final String name, final String... longhands) {
            super(name, longhands);
        }

        private static String line(final List<String> tokens) {
            String span = null;
            String number = null;
            String ident = null;
            for (final String token : tokens) {
                if (span == null && "span".equalsIgnoreCase(token)) {
                    span = "span";
                }
                else if (number == null && CssTokens.isInteger(token) && !"0".equals(token)) {
                    number = token;
                }
                else if (ident == null && isCustomIdent(token)) {
                    ident = AUTO.equalsIgnoreCase(token) ? AUTO : token;
                }
                else {
                    return null;
                }
            }
            if (AUTO.equals(ident) && (span != null || number != null)
                    || number == null && ident == null
                    || span != null && number != null && number.charAt(0) == '-') {
                return null;
            }
            final StringBuilder sb = new StringBuilder();
            for (final String part : new String[] {span, number, ident}) {
                if (part != null) {
                    append(sb, part);
                }
            }
            return sb.toString();
        }

        private static String missing(final String line) {
            return isCustomIdent(line) && line.indexOf(' ') == -1 ? line : AUTO;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final List<List<String>> parts = CssTokens.split(tokens, SLASH);
            final String[] values = new String[getLonghands().size()];
            if (parts.size() > values.length) {
                return null;
            }
            for (int i = 0; i < values.length; i++) {
                if (i < parts.size()) {
                    values[i] = line(parts.get(i));
                    if (values[i] == null) {
                        return null;
                    }
                }
                else {
                    values[i] = missing(values[Math.max(0, i - 2)]);
                }
            }
            return values;
        }

        @Override
        String serialize(final String[] values) {
            int count = values.length;
            while (count > 1 && values[count - 1].equals(missing(values[Math.max(0, count - 3)]))) {
                count--;
            }
            return String.join(" / ", Arrays.copyOf(values, count));
        }
    }

    /** The {@code grid-template} shorthand; rows, columns, areas. */
    static class GridTemplate extends CssShorthand {

        GridTemplate(final String name, final String... longhands) {
            super(name, longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            if (tokens.size() == 1 && NONE.equalsIgnoreCase(tokens.get(0))) {
                return new String[] {NONE, NONE, NONE};
            }
            final List<List<String>> parts = CssTokens.split(tokens, SLASH);
            if (parts.size() > 2 || parts.get(0).isEmpty()) {
                return null;
            }

            String columns = null;
            if (parts.size() == 2) {
                columns = tracks(parts.get(1));
                if (columns == null) {
                    return null;
                }
            }
            for (final String token : parts.get(0)) {
                if (CssTokens.isString(token)) {
                    return areas(parts.get(0), columns);
                }
            }
            final String rows = tracks(parts.get(0));
            return rows == null || columns == null ? null : new String[] {rows, columns, NONE};
        }

        /**
         * Checks the sizes of the tracks.
         *
         * @param tokens the tokens
         * @return the value or {@code null}
         */
        static String tracks(final List<String> tokens) {
            if (tokens.isEmpty()) {
                return null;
            }
            if (tokens.size() == 1 && NONE.equalsIgnoreCase(tokens.get(0))) {
                return NONE;
            }
            final boolean subgrid = "subgrid".equalsIgnoreCase(tokens.get(0));
            final StringBuilder sb = new StringBuilder();
            for (int i = 0; i < tokens.size(); i++) {
                final String token = tokens.get(i);
                if (CssTokens.isLineNames(token)
                        || CssTokens.isFunction(token, "repeat")
                        || "masonry".equalsIgnoreCase(token)) {
                    append(sb, token);
                }
                else if (subgrid) {
                    if (i > 0) {
                        return null;
                    }
                    append(sb, "subgrid");
                }
                else {
                    final String track = track(token);
                    if (track == null) {
                        return null;
                    }
                    append(sb, track);
                }
            }
            return sb.toString();
        }

        private static String track(final String token) {
            final String track = keyword(token, AUTO, "min-content", "max-content");
            if (track != null) {
                return track;
            }
            if (CssTokens.isFunction(token, "minmax", "fit-content")
                    || token.endsWith("fr") && token.charAt(0) != '-'
                            && CssTokens.isPlainNumber(token.substring(0, token.length() - 2))) {
                return token;
            }
            return length(token, true, false);
        }

        private static String[] areas(final List<String> tokens, final String columns) {
            final StringBuilder areas = new StringBuilder();
            final StringBuilder rows = new StringBuilder();
            String names = null;
            int pos = 0;
            while (pos < tokens.size()) {
                if (CssTokens.isLineNames(tokens.get(pos))) {
                    names = merge(names, tokens.get(pos));
                    pos++;
                    if (pos == tokens.size()) {
                        return null;
                    }
                }
                if (!CssTokens.isString(tokens.get(pos))) {
                    return null;
                }
                append(areas, tokens.get(pos).replaceAll("\\s+", " ").replace("\" ", "\"").replace(" \"", "\""));
                pos++;

                String size = AUTO;
                if (pos < tokens.size() && !CssTokens.isString(tokens.get(pos))
                        && !CssTokens.isLineNames(tokens.get(pos))) {
                    size = track(tokens.get(pos));
                    if (size == null) {
                        return null;
                    }
                    pos++;
                }
                if (names != null) {
                    append(rows, names);
                    names = null;
                }
                append(rows, size);
                if (pos < tokens.size() && CssTokens.isLineNames(tokens.get(pos))) {
                    names = tokens.get(pos);
                    pos++;
                }
            }
            if (names != null) {
                append(rows, names);
            }
            return new String[] {rows.toString(), columns == null ? NONE : columns, areas.toString()};
        }

        private static String merge(final String first, final String second) {
            if (first == null) {
                return second;
            }
            return first.substring(0, first.length() - 1) + ' ' + second.substring(1);
        }

        @Override
        String serialize(final String[] values) {
            final String rows = values[0];
            final String columns = values[1];
            if (NONE.equals(values[2])) {
                return NONE.equals(rows) && NONE.equals(columns) ? NONE : rows + " / " + columns;
            }

            final List<String> tracks = CssTokens.tokenize(rows);
            final List<String> areas = CssTokens.tokenize(values[2]);
            if (tracks == null || areas == null) {
                return "";
            }
            final StringBuilder sb = new StringBuilder();
            int area = 0;
            for (final String track : tracks) {
                if (CssTokens.isLineNames(track)) {
                    append(sb, track);
                    continue;
                }
                if (area >= areas.size() || CssTokens.isFunction(track, "repeat")) {
                    return "";
                }
                append(sb, areas.get(area));
                area++;
                if (!AUTO.equals(track)) {
                    append(sb, track);
                }
            }
            if (area != areas.size() || columns.contains("repeat(")) {
                return "";
            }
            if (!NONE.equals(columns)) {
                sb.append(" / ").append(columns);
            }
            return sb.toString();
        }
    }

    /** The {@code grid} shorthand; template rows, columns, areas; auto flow, columns, rows. */
    static final class Grid extends GridTemplate {
        private static final String AUTO_FLOW = "auto-flow";
        private static final String DENSE = "dense";

        Grid(final String... longhands) {
            super("grid", longhands);
        }

        /**
         * Splits the 'auto-flow' part.
         * @param tokens the tokens
         * @return {dense, tracks} or {@code null}
         */
        private static String[] autoFlow(final List<String> tokens) {
            int pos = 0;
            boolean flow = false;
            boolean dense = false;
            while (pos < tokens.size() && pos < 2) {
                if (!flow && AUTO_FLOW.equalsIgnoreCase(tokens.get(pos))) {
                    flow = true;
                }
                else if (!dense && DENSE.equalsIgnoreCase(tokens.get(pos))) {
                    dense = true;
                }
                else {
                    break;
                }
                pos++;
            }
            if (!flow) {
                return null;
            }
            final String tracks = pos == tokens.size() ? AUTO : tracks(tokens.subList(pos, tokens.size()));
            return tracks == null || NONE.equals(tracks) ? null : new String[] {dense ? DENSE : "", tracks};
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] template = super.expand(tokens, quirks);
            if (template != null) {
                return new String[] {template[0], template[1], template[2], "row", AUTO, AUTO};
            }

            final List<List<String>> parts = CssTokens.split(tokens, SLASH);
            if (parts.size() != 2) {
                return null;
            }
            final String[] rowFlow = autoFlow(parts.get(0));
            if (rowFlow != null) {
                final String columns = tracks(parts.get(1));
                return columns == null ? null
                        : new String[] {NONE, columns, NONE, rowFlow[0].isEmpty() ? "row" : DENSE, AUTO, rowFlow[1]};
            }
            final String rows = tracks(parts.get(0));
            final String[] columnFlow = autoFlow(parts.get(1));
            return rows == null || columnFlow == null ? null
                    : new String[] {rows, NONE, NONE, columnFlow[0].isEmpty() ? "column" : "column dense",
                                        columnFlow[1], AUTO};
        }

        @Override
        String serialize(final String[] values) {
            final String flow = values[3];
            final String autoColumns = values[4];
            final String autoRows = values[5];
            if ("row".equals(flow) && AUTO.equals(autoColumns) && AUTO.equals(autoRows)) {
                return super.serialize(values);
            }
            if (!NONE.equals(values[2])) {
                return "";
            }
            final StringBuilder sb = new StringBuilder(AUTO_FLOW);
            if (flow.endsWith(DENSE)) {
                append(sb, DENSE);
            }
            if (flow.startsWith("column")) {
                if (!NONE.equals(values[1]) || !AUTO.equals(autoRows)) {
                    return "";
                }
                if (!AUTO.equals(autoColumns)) {
                    append(sb, autoColumns);
                }
                return values[0] + " / " + sb;
            }
            if (!NONE.equals(values[0]) || !AUTO.equals(autoColumns)) {
                return "";
            }
            if (!AUTO.equals(autoRows)) {
                append(sb, autoRows);
            }
            return sb + " / " + values[1];
        }
    }

    /** The {@code container} shorthand; name, type. */
    static final class Container extends CssShorthand {

        Container(final String... longhands) {
            super("container", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final List<List<String>> parts = CssTokens.split(tokens, SLASH);
            if (parts.size() > 2 || parts.get(0).isEmpty()) {
                return null;
            }
            for (final String token : parts.get(0)) {
                if (!isCustomIdent(token)) {
                    return null;
                }
            }
            String type = NORMAL;
            if (parts.size() == 2) {
                final Match match = parts.get(1).isEmpty() ? null
                                : keywordSet(NORMAL, "size", "inline-size", "scroll-state").match(parts.get(1), 0);
                if (match == null || match.count() != parts.get(1).size()) {
                    return null;
                }
                type = match.value();
            }
            return new String[] {String.join(" ", parts.get(0)), type};
        }

        @Override
        String serialize(final String[] values) {
            return NORMAL.equals(values[1]) ? values[0] : values[0] + " / " + values[1];
        }
    }

    /** The {@code animation-range} shorthand; start, end. */
    static final class AnimationRange extends CssShorthand {
        private static final String[] NAMES =
            {"cover", "contain", "entry", "exit", "entry-crossing", "exit-crossing", "scroll"};

        AnimationRange(final String... longhands) {
            super("animation-range", longhands);
        }

        private static Match match(final List<String> tokens, final int pos, final String initial) {
            final String token = tokens.get(pos);
            if (NORMAL.equalsIgnoreCase(token)) {
                return new Match(NORMAL, 1);
            }
            final String name = keyword(token, NAMES);
            if (name == null) {
                final String offset = length(token, true, true);
                return offset == null ? null : new Match(offset, 1);
            }
            final String offset = pos + 1 < tokens.size() ? length(tokens.get(pos + 1), true, true) : null;
            if (offset == null) {
                return new Match(name, 1);
            }
            return new Match(offset.equals(initial) ? name : name + ' ' + offset, 2);
        }

        private static String missing(final String start) {
            final int end = start.indexOf(' ');
            final String name = keyword(end == -1 ? start : start.substring(0, end), NAMES);
            return name == null ? NORMAL : name;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final Match start = match(tokens, 0, "0%");
            if (start == null) {
                return null;
            }
            if (start.count() == tokens.size()) {
                return new String[] {start.value(), missing(start.value())};
            }
            final Match end = match(tokens, start.count(), "100%");
            if (end == null || start.count() + end.count() != tokens.size()) {
                return null;
            }
            return new String[] {start.value(), end.value()};
        }

        @Override
        String serialize(final String[] values) {
            return missing(values[0]).equals(values[1]) ? values[0] : values[0] + ' ' + values[1];
        }
    }

    /** The {@code offset} shorthand; position, path, distance, rotate, anchor. */
    static final class Offset extends CssShorthand {

        Offset(final String... longhands) {
            super("offset", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String[] values = {NORMAL, NONE, "0px", AUTO, AUTO};
            final List<List<String>> parts = CssTokens.split(tokens, SLASH);
            final List<String> first = parts.get(0);
            if (parts.size() > 2 || first.isEmpty()) {
                return null;
            }

            int pos = 0;
            if (keyword(first.get(0), NORMAL, AUTO) != null) {
                values[0] = keyword(first.get(0), NORMAL, AUTO);
                pos++;
            }
            else {
                while (pos < first.size() && Position.isPart(first.get(pos))) {
                    pos++;
                }
                if (pos > 0) {
                    final String[] position = Position.parse(first.subList(0, pos), false);
                    if (position == null) {
                        return null;
                    }
                    values[0] = position[0] + ' ' + position[1];
                }
            }

            if (pos < first.size()) {
                final String path = first.get(pos);
                if (!NONE.equalsIgnoreCase(path)) {
                    if (path.indexOf('(') == -1) {
                        return null;
                    }
                    values[1] = path;
                }
                pos++;
                boolean distance = false;
                boolean rotate = false;
                while (pos < first.size()) {
                    final String token = first.get(pos);
                    final String length = length(token, true, true);
                    if (length != null && !distance) {
                        values[2] = length;
                        distance = true;
                        pos++;
                        continue;
                    }
                    final StringBuilder sb = new StringBuilder();
                    while (pos < first.size()
                            && (keyword(first.get(pos), AUTO, "reverse") != null
                                    || CssTokens.isAngle(first.get(pos)))) {
                        append(sb, first.get(pos));
                        pos++;
                    }
                    if (rotate || sb.length() == 0) {
                        return null;
                    }
                    values[3] = sb.toString();
                    rotate = true;
                }
            }

            if (parts.size() == 2) {
                final List<String> anchor = parts.get(1);
                if (anchor.size() != 1 || !AUTO.equalsIgnoreCase(anchor.get(0))) {
                    final String[] position = Position.parse(anchor, false);
                    if (position == null) {
                        return null;
                    }
                    values[4] = position[0] + ' ' + position[1];
                }
            }
            return values;
        }

        @Override
        String serialize(final String[] values) {
            final StringBuilder sb = new StringBuilder();
            if (!NORMAL.equals(values[0])) {
                sb.append(values[0]);
            }
            if (!NONE.equals(values[1])) {
                append(sb, values[1]);
                if (!"0px".equals(values[2])) {
                    append(sb, values[2]);
                }
                if (!AUTO.equals(values[3])) {
                    append(sb, values[3]);
                }
            }
            else if (!"0px".equals(values[2]) || !AUTO.equals(values[3])) {
                return "";
            }
            if (sb.length() == 0) {
                sb.append(NORMAL);
            }
            if (!AUTO.equals(values[4])) {
                sb.append(" / ").append(values[4]);
            }
            return sb.toString();
        }
    }

    /** The {@code text-box} shorthand; trim, edge. */
    static final class TextBox extends CssShorthand {

        TextBox(final String... longhands) {
            super("text-box", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            if (tokens.size() == 1 && NORMAL.equalsIgnoreCase(tokens.get(0))) {
                return new String[] {NONE, AUTO};
            }
            String trim = null;
            final StringBuilder edge = new StringBuilder();
            for (int i = 0; i < tokens.size(); i++) {
                final String token = tokens.get(i);
                final String trimValue = keyword(token, NONE, "trim-start", "trim-end", "trim-both");
                final String edgeValue = keyword(token, AUTO, "text", "cap", "ex", "alphabetic",
                                                            "ideographic", "ideographic-ink");
                if (trimValue != null && trim == null && (i == 0 || i == tokens.size() - 1)) {
                    trim = trimValue;
                }
                else if (edgeValue != null && edge.indexOf(" ") == -1) {
                    append(edge, edgeValue);
                }
                else {
                    return null;
                }
            }
            return new String[] {trim == null ? "trim-both" : trim, edge.length() == 0 ? AUTO : edge.toString()};
        }

        @Override
        String serialize(final String[] values) {
            if (AUTO.equals(values[1])) {
                return NONE.equals(values[0]) ? NORMAL : values[0];
            }
            return "trim-both".equals(values[0]) ? values[1] : values[0] + ' ' + values[1];
        }
    }

    /** The {@code position-try} shorthand; order, fallbacks. */
    static final class PositionTry extends CssShorthand {

        PositionTry(final String... longhands) {
            super("position-try", longhands);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            int pos = 0;
            String order = keyword(tokens.get(0), NORMAL, "most-width", "most-height",
                                                    "most-block-size", "most-inline-size");
            if (order == null) {
                order = NORMAL;
            }
            else {
                pos++;
            }

            final StringBuilder fallbacks = new StringBuilder();
            for (final List<String> fallback : CssTokens.split(tokens.subList(pos, tokens.size()), COMMA)) {
                if (fallback.isEmpty()) {
                    return null;
                }
                for (final String token : fallback) {
                    if (!isCustomIdent(token)) {
                        return null;
                    }
                }
                if (fallbacks.length() > 0) {
                    fallbacks.append(", ");
                }
                fallbacks.append(String.join(" ", fallback));
            }
            return new String[] {order, fallbacks.toString()};
        }

        @Override
        String serialize(final String[] values) {
            return NORMAL.equals(values[0]) ? values[1] : values[0] + ' ' + values[1];
        }
    }

    /** The {@code page-break-*} shorthands. */
    static final class PageBreak extends CssShorthand {
        private final String[] keywords_;

        PageBreak(final String name, final String longhand, final String... keywords) {
            super(name, longhand);
            keywords_ = keywords;
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            final String value = tokens.size() == 1 ? keyword(tokens.get(0), keywords_) : null;
            return value == null ? null : new String[] {"always".equals(value) ? "page" : value};
        }

        @Override
        String serialize(final String[] values) {
            final String value = "page".equals(values[0]) ? "always" : values[0];
            return keyword(value, keywords_) == null ? "" : value;
        }
    }

    /** Helper for the {@code <position>} values. */
    static final class Position {

        private Position() {
            // util class
        }

        /**
         * Checks for a token that may be part of a position.
         *
         * @param token the token
         * @return true if this may be a part of a position
         */
        static boolean isPart(final String token) {
            return isKeyword(token) || length(token, true, true) != null;
        }

        private static boolean isKeyword(final String token) {
            return keyword(token, "left", "right", "center", "top", "bottom") != null;
        }

        private static boolean isHorizontal(final String token) {
            return "left".equals(token) || "right".equals(token);
        }

        private static boolean isVertical(final String token) {
            return "top".equals(token) || "bottom".equals(token);
        }

        /**
         * Splits a position.
         *
         * @param tokens the tokens
         * @param threeValues true if the notation with three values is allowed
         * @return the horizontal and the vertical position or {@code null}
         */
        static String[] parse(final List<String> tokens, final boolean threeValues) {
            final int size = tokens.size();
            if (size == 0 || size > 4 || size == 3 && !threeValues) {
                return null;
            }
            final String[] parts = new String[size];
            for (int i = 0; i < size; i++) {
                final String token = tokens.get(i);
                parts[i] = keyword(token, "left", "right", "center", "top", "bottom");
                if (parts[i] == null) {
                    parts[i] = length(token, true, true);
                }
                if (parts[i] == null) {
                    return null;
                }
            }

            if (size == 1) {
                return isVertical(parts[0]) ? new String[] {"center", parts[0]} : new String[] {parts[0], "center"};
            }
            if (size == 2) {
                if (isVertical(parts[0]) || isHorizontal(parts[1])) {
                    if (!isKeyword(parts[0]) || !isKeyword(parts[1])
                            || isVertical(parts[1]) || isHorizontal(parts[0])) {
                        return null;
                    }
                    return new String[] {parts[1], parts[0]};
                }
                return parts;
            }
            return parseEdges(parts);
        }

        /**
         * Splits a position with offsets (e.g. {@code right 10px bottom 20px}).
         *
         * @param parts the parts
         * @return the horizontal and the vertical position or {@code null}
         */
        private static String[] parseEdges(final String... parts) {
            final List<String> edges = new ArrayList<>(2);
            for (int i = 0; i < parts.length; i++) {
                if (!isKeyword(parts[i])) {
                    return null;
                }
                if (i + 1 < parts.length && !isKeyword(parts[i + 1])) {
                    if ("center".equals(parts[i])) {
                        return null;
                    }
                    edges.add(parts[i] + ' ' + parts[i + 1]);
                    i++;
                }
                else {
                    edges.add(parts[i]);
                }
            }
            if (edges.size() != 2) {
                return null;
            }
            final String first = edges.get(0).split(" ")[0];
            final String second = edges.get(1).split(" ")[0];
            if (isVertical(first) || isHorizontal(second)) {
                return isHorizontal(first) || isVertical(second) ? null : new String[] {edges.get(1), edges.get(0)};
            }
            return new String[] {edges.get(0), edges.get(1)};
        }

        /**
         * Matches a size following the position.
         *
         * @param tokens the tokens
         * @param pos the position of the first token
         * @return the match or {@code null}
         */
        static Match size(final List<String> tokens, final int pos) {
            if (pos >= tokens.size()) {
                return null;
            }
            final String keyword = keyword(tokens.get(pos), "cover", "contain");
            if (keyword != null) {
                return new Match(keyword, 1);
            }
            final String width = sizeValue(tokens.get(pos));
            if (width == null) {
                return null;
            }
            final String height = pos + 1 < tokens.size() ? sizeValue(tokens.get(pos + 1)) : null;
            if (height == null) {
                return new Match(AUTO.equals(width) ? AUTO : width + " auto", 1);
            }
            return new Match(AUTO.equals(width) && AUTO.equals(height) ? AUTO : width + ' ' + height, 2);
        }

        private static String sizeValue(final String token) {
            return AUTO.equalsIgnoreCase(token) ? AUTO : length(token, true, false);
        }
    }
}
