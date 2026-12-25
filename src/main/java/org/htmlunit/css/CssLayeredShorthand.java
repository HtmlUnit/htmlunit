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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A shorthand property having a comma separated list of values (e.g. {@code background} or {@code transition});
 * every longhand also has a list with the same number of values.
 *
 * @author Ronald Brill
 */
abstract class CssLayeredShorthand extends CssShorthand {
    private final String[] initials_;

    /**
     * Ctor.
     *
     * @param name the name of the shorthand
     * @param initials the initial values of the longhands
     * @param longhands the names of the longhands
     */
    CssLayeredShorthand(final String name, final String[] initials, final String... longhands) {
        super(name, longhands);
        initials_ = initials;
    }

    /**
     * Splits one layer.
     *
     * @param tokens the tokens of the layer
     * @param values the array for the results; missing values are replaced by the initial ones
     * @param last true if this is the last layer
     * @return false if the layer is invalid
     */
    abstract boolean expandLayer(List<String> tokens, String[] values, boolean last);

    /**
     * Constructs the text of one layer.
     *
     * @param values the values of the layer
     * @param last true if this is the last layer
     * @return the text or an empty string if there is no value for this combination
     */
    abstract String serializeLayer(String[] values, boolean last);

    /**
     * Constructs the text of one layer for the computed value.
     *
     * @param values the values of the layer
     * @param last true if this is the last layer
     * @param chromium true if the output has to be like chromium
     * @return the text or an empty string if there is no value for this combination
     */
    String serializeComputedLayer(final String[] values, final boolean last, final boolean chromium) {
        return serializeLayer(values, last);
    }

    /**
     * Returns whether the longhand has one value for each layer.
     *
     * @param index the index of the longhand
     * @return false if there is only one value for all layers
     */
    boolean isLayered(final int index) {
        return true;
    }

    /**
     * Returns the initial value.
     *
     * @param index the index of the longhand
     * @return the initial value
     */
    String initial(final int index) {
        return initials_[index];
    }

    @Override
    String[] expand(final List<String> tokens, final boolean quirks) {
        final int size = initials_.length;
        final List<List<String>> layers = CssTokens.split(tokens, COMMA);
        final StringBuilder[] builders = new StringBuilder[size];
        for (int i = 0; i < size; i++) {
            builders[i] = new StringBuilder();
        }

        for (int layer = 0; layer < layers.size(); layer++) {
            final boolean last = layer == layers.size() - 1;
            final String[] values = new String[size];
            if (layers.get(layer).isEmpty() || !expandLayer(layers.get(layer), values, last)) {
                return null;
            }
            for (int i = 0; i < size; i++) {
                if (isLayered(i)) {
                    if (layer > 0) {
                        builders[i].append(", ");
                    }
                    builders[i].append(values[i] == null ? initials_[i] : values[i]);
                }
                else if (last) {
                    builders[i].append(values[i] == null ? initials_[i] : values[i]);
                }
            }
        }
        return Arrays.stream(builders).map(StringBuilder::toString).toArray(String[]::new);
    }

    @Override
    String serialize(final String[] values) {
        return serialize(values, false, false);
    }

    @Override
    String serializeComputed(final String[] values, final boolean chromium) {
        return serialize(values, true, chromium);
    }

    private String serialize(final String[] values, final boolean computed, final boolean chromium) {
        final List<List<String>> layers = new ArrayList<>();
        int count = -1;
        for (int i = 0; i < values.length; i++) {
            final List<String> longhand = CssTokens.splitLayers(values[i]);
            layers.add(longhand);
            if (isLayered(i)) {
                if (count == -1) {
                    count = longhand.size();
                }
                else if (count != longhand.size()) {
                    return "";
                }
            }
        }

        final StringBuilder sb = new StringBuilder();
        for (int layer = 0; layer < count; layer++) {
            final String[] layerValues = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                layerValues[i] = isLayered(i) ? layers.get(i).get(layer) : values[i];
            }
            final boolean last = layer == count - 1;
            final String text = computed
                    ? serializeComputedLayer(layerValues, last, chromium) : serializeLayer(layerValues, last);
            if (text.isEmpty()) {
                return "";
            }
            if (layer > 0) {
                sb.append(", ");
            }
            sb.append(text);
        }
        return sb.toString();
    }

    /**
     * The {@code background} and the {@code mask} shorthand. Both start with
     * image, position-x, position-y, size, repeat, attachment, origin, clip.
     */
    static class Background extends CssLayeredShorthand {
        private static final int IMAGE = 0;
        private static final int X = 1;
        private static final int Y = 2;
        private static final int SIZE = 3;
        private static final int REPEAT = 4;
        private static final int ORIGIN = 5;
        private static final int CLIP = 6;
        private static final int ATTACHMENT = 7;
        private static final int COLOR = 8;

        private static final String[] BOXES = {"border-box", "padding-box", "content-box",
                                               "margin-box", "fill-box", "stroke-box", "view-box"};

        /**
         * Ctor.
         *
         * @param name the name of the shorthand
         * @param initials the initial values of the longhands
         * @param longhands the names of the longhands
         */
        Background(final String name, final String[] initials, final String... longhands) {
            super(name, initials, longhands);
        }

        @Override
        boolean isLayered(final int index) {
            return index != COLOR;
        }

        @Override
        boolean expandLayer(final List<String> tokens, final String[] values, final boolean last) {
            int pos = 0;
            while (pos < tokens.size()) {
                final int count = expandCommon(tokens, pos, values);
                if (count == -1) {
                    return false;
                }
                if (count > 0) {
                    pos += count;
                    continue;
                }
                if (!expandSpecific(tokens.get(pos), values, last)) {
                    return false;
                }
                pos++;
            }
            return true;
        }

        /**
         * Handles the parts only available for this shorthand.
         *
         * @param token the token
         * @param values the array for the results
         * @param last true if this is the last layer
         * @return false if the token is invalid
         */
        boolean expandSpecific(final String token, final String[] values, final boolean last) {
            final String attachment = keyword(token, "scroll", "fixed", "local");
            if (attachment != null && values[ATTACHMENT] == null) {
                values[ATTACHMENT] = attachment;
                return true;
            }
            final String clip = keyword(token, "text", "border-area");
            if (clip != null && (values[CLIP] == null || values[CLIP].equals(values[ORIGIN]))) {
                values[CLIP] = clip;
                return true;
            }
            values[COLOR] = values[COLOR] == null && last ? CssTokens.color(token) : null;
            return values[COLOR] != null;
        }

        /**
         * Handles the image, the position, the size, the repeat style and the boxes.
         *
         * @param tokens the tokens
         * @param start the current position
         * @param values the array for the results
         * @return the number of tokens or -1 if the value is invalid
         */
        private static int expandCommon(final List<String> tokens, final int start, final String[] values) {
            final String token = tokens.get(start);
            if (values[IMAGE] == null && (NONE.equalsIgnoreCase(token) || CssTokens.isImage(token))) {
                values[IMAGE] = CssTokens.isImage(token) ? token : NONE;
                return 1;
            }

            final Match repeat = repeat(tokens, start);
            if (repeat != null) {
                if (values[REPEAT] != null) {
                    return -1;
                }
                values[REPEAT] = repeat.value();
                return repeat.count();
            }

            final String box = keyword(token, BOXES);
            if (box != null) {
                if (values[ORIGIN] == null) {
                    values[ORIGIN] = box;
                    if (values[CLIP] == null) {
                        values[CLIP] = box;
                    }
                    return 1;
                }
                if (values[CLIP] != null && !values[CLIP].equals(values[ORIGIN])) {
                    return -1;
                }
                values[CLIP] = box;
                return 1;
            }

            if (!Position.isPart(token)) {
                return 0;
            }
            if (values[X] != null) {
                return -1;
            }
            int pos = start;
            while (pos < tokens.size() && Position.isPart(tokens.get(pos))) {
                pos++;
            }
            final String[] position = Position.parse(tokens.subList(start, pos), true);
            if (position == null) {
                return -1;
            }
            values[X] = position[0];
            values[Y] = position[1];
            if (pos < tokens.size() && SLASH.equals(tokens.get(pos))) {
                final Match size = Position.size(tokens, pos + 1);
                if (size == null) {
                    return -1;
                }
                values[SIZE] = size.value();
                pos += 1 + size.count();
            }
            return pos - start;
        }

        private static Match repeat(final List<String> tokens, final int pos) {
            final String single = keyword(tokens.get(pos), "repeat-x", "repeat-y");
            if (single != null) {
                return new Match(single, 1);
            }
            final String[] styles = {"repeat", "space", "round", "no-repeat"};
            final String horizontal = keyword(tokens.get(pos), styles);
            if (horizontal == null) {
                return null;
            }
            final String vertical = pos + 1 < tokens.size() ? keyword(tokens.get(pos + 1), styles) : null;
            if (vertical == null || horizontal.equals(vertical)) {
                return new Match(horizontal, vertical == null ? 1 : 2);
            }
            if ("repeat".equals(horizontal) && "no-repeat".equals(vertical)) {
                return new Match("repeat-x", 2);
            }
            if ("no-repeat".equals(horizontal) && "repeat".equals(vertical)) {
                return new Match("repeat-y", 2);
            }
            return new Match(horizontal + ' ' + vertical, 2);
        }

        @Override
        String serializeLayer(final String[] values, final boolean last) {
            final StringBuilder sb = new StringBuilder();
            if (!NONE.equals(values[IMAGE])) {
                sb.append(values[IMAGE]);
            }
            final boolean size = !AUTO.equals(values[SIZE]);
            if (size || !initial(X).equals(values[X]) || !initial(Y).equals(values[Y])) {
                append(sb, values[X] + ' ' + values[Y]);
                if (size) {
                    sb.append(" / ").append(values[SIZE]);
                }
            }
            if (!initial(REPEAT).equals(values[REPEAT])) {
                append(sb, values[REPEAT]);
            }
            serializeSpecific(sb, values, last);
            return sb.length() == 0 ? NONE : sb.toString();
        }

        /**
         * Appends the parts only available for this shorthand.
         *
         * @param sb the builder
         * @param values the values
         * @param last true if this is the last layer
         */
        void serializeSpecific(final StringBuilder sb, final String[] values, final boolean last) {
            if (!initial(ATTACHMENT).equals(values[ATTACHMENT])) {
                append(sb, values[ATTACHMENT]);
            }
            serializeBoxes(sb, values);
            if (last && !initial(COLOR).equals(values[COLOR])) {
                append(sb, values[COLOR]);
            }
        }

        final void serializeBoxes(final StringBuilder sb, final String[] values) {
            final boolean origin = !initial(ORIGIN).equals(values[ORIGIN]);
            if (!origin && initial(CLIP).equals(values[CLIP])) {
                return;
            }
            final boolean box = keyword(values[CLIP], BOXES) != null;
            if (origin || box) {
                append(sb, values[ORIGIN]);
            }
            if (!box || !values[ORIGIN].equals(values[CLIP])) {
                append(sb, values[CLIP]);
            }
        }

        @Override
        String serializeComputedLayer(final String[] values, final boolean last, final boolean chromium) {
            if (!chromium || values.length <= COLOR || !"background".equals(getName())) {
                return serializeLayer(values, last);
            }
            final StringBuilder sb = new StringBuilder();
            if (last) {
                sb.append(values[COLOR]);
            }
            append(sb, values[IMAGE]);
            append(sb, values[REPEAT]);
            append(sb, values[ATTACHMENT]);
            append(sb, values[X]);
            append(sb, values[Y]);
            append(sb, SLASH);
            append(sb, values[SIZE]);
            append(sb, values[ORIGIN]);
            append(sb, values[CLIP]);
            return sb.toString();
        }
    }

    /**
     * The {@code mask} shorthand; image, position-x, position-y, size, repeat, origin, clip, composite, mode.
     */
    static final class Mask extends Background {
        private static final int CLIP = 6;
        private static final int COMPOSITE = 7;
        private static final int MODE = 8;

        /**
         * Ctor.
         *
         * @param initials the initial values of the longhands
         * @param longhands the names of the longhands
         */
        Mask(final String[] initials, final String... longhands) {
            super("mask", initials, longhands);
        }

        @Override
        boolean isLayered(final int index) {
            return true;
        }

        @Override
        boolean expandSpecific(final String token, final String[] values, final boolean last) {
            if ("no-clip".equalsIgnoreCase(token)) {
                values[CLIP] = "no-clip";
                return true;
            }
            final String composite = keyword(token, "add", "subtract", "intersect", "exclude");
            if (composite != null && values[COMPOSITE] == null) {
                values[COMPOSITE] = composite;
                return true;
            }
            final String mode = keyword(token, "alpha", "luminance", "match-source");
            if (mode != null && values[MODE] == null) {
                values[MODE] = mode;
                return true;
            }
            return false;
        }

        @Override
        void serializeSpecific(final StringBuilder sb, final String[] values, final boolean last) {
            serializeBoxes(sb, values);
            if (!initial(COMPOSITE).equals(values[COMPOSITE])) {
                append(sb, values[COMPOSITE]);
            }
            if (!initial(MODE).equals(values[MODE])) {
                append(sb, values[MODE]);
            }
        }
    }

    /** The {@code background-position} and the {@code mask-position} shorthand; x, y. */
    static final class Positions extends CssLayeredShorthand {

        Positions(final String name, final String... longhands) {
            super(name, new String[] {"0%", "0%"}, longhands);
        }

        @Override
        boolean expandLayer(final List<String> tokens, final String[] values, final boolean last) {
            final String[] position = Position.parse(tokens, true);
            if (position == null) {
                return false;
            }
            values[0] = position[0];
            values[1] = position[1];
            return true;
        }

        @Override
        String serializeLayer(final String[] values, final boolean last) {
            return values[0] + ' ' + values[1];
        }
    }

    /**
     * A shorthand with the values of the longhands in any order; all of them are optional
     * ({@code animation}, {@code transition}, {@code scroll-timeline}, and {@code view-timeline}).
     */
    static class Sequence extends CssLayeredShorthand {
        private final Matcher[] matchers_;
        private final int[] order_;
        private final int name_;

        /**
         * Ctor.
         *
         * @param name the name of the shorthand
         * @param order the indexes of the longhands in serialization order
         * @param nameIndex the index of the component used if all others have the initial value
         * @param components the components
         */
        Sequence(final String name, final int[] order, final int nameIndex, final Component... components) {
            super(name, Arrays.stream(components).map(Component::initial).toArray(String[]::new),
                    Arrays.stream(components).map(Component::longhand).toArray(String[]::new));
            matchers_ = Arrays.stream(components).map(Component::matcher).toArray(Matcher[]::new);
            order_ = order;
            name_ = nameIndex;
        }

        @Override
        boolean isLayered(final int index) {
            return matchers_[index] != null;
        }

        @Override
        boolean expandLayer(final List<String> tokens, final String[] values, final boolean last) {
            int pos = 0;
            while (pos < tokens.size()) {
                Match match = null;
                for (int i = 0; match == null && i < matchers_.length; i++) {
                    if (values[i] == null && matchers_[i] != null) {
                        match = matchers_[i].match(tokens, pos);
                        if (match != null) {
                            values[i] = match.value();
                        }
                    }
                }
                if (match == null) {
                    return false;
                }
                pos += match.count();
            }
            return true;
        }

        @Override
        String serializeLayer(final String[] values, final boolean last) {
            for (int i = 0; i < values.length; i++) {
                if (matchers_[i] == null && !initial(i).equals(values[i])) {
                    return "";
                }
            }

            final StringBuilder sb = new StringBuilder();
            for (final int i : order_) {
                if (i == name_ ? isNameRequired(sb, values[i]) : isRequired(i, values)) {
                    append(sb, values[i]);
                }
            }
            return sb.length() == 0 ? values[name_] : sb.toString();
        }

        /**
         * Checks if the name is part of the serialized value.
         *
         * @param sb the already serialized part
         * @param value the name
         * @return true if the name is part of the serialized value
         */
        boolean isNameRequired(final StringBuilder sb, final String value) {
            return !initial(name_).equals(value);
        }

        /**
         * Checks if the value is part of the serialized value.
         *
         * @param index the index
         * @param values the values
         * @return true if the value is part of the serialized value
         */
        boolean isRequired(final int index, final String[] values) {
            if (!initial(index).equals(values[index])) {
                return true;
            }

            // the first time is always the duration
            final int duration = getLonghands().indexOf(getName() + "-duration");
            final int delay = getLonghands().indexOf(getName() + "-delay");
            if (duration != -1 && index == duration) {
                return !initial(delay).equals(values[delay]);
            }

            // the name is a keyword also valid for one of the other parts
            return index != name_ && matchers_[index].match(List.of(values[name_]), 0) != null
                    && !initial(name_).equals(values[name_]);
        }
    }

    /** The {@code scroll-timeline} and {@code view-timeline} shorthand; the name is always the first one. */
    static final class Timeline extends Sequence {

        /**
         * Ctor.
         *
         * @param name the name of the shorthand
         * @param components the components
         */
        Timeline(final String name, final Component... components) {
            super(name, IntStream.range(0, components.length).toArray(), 0, components);
        }

        @Override
        boolean expandLayer(final List<String> tokens, final String[] values, final boolean last) {
            return (NONE.equalsIgnoreCase(tokens.get(0)) || tokens.get(0).startsWith("--"))
                        && super.expandLayer(tokens, values, last);
        }
    }

    /** The {@code transition} shorthand; the property 'none' is only valid without other layers. */
    static final class Transition extends Sequence {

        /**
         * Ctor.
         *
         * @param order the indexes of the longhands in serialization order
         * @param nameIndex the index of the property
         * @param components the components
         */
        Transition(final int[] order, final int nameIndex, final Component... components) {
            super("transition", order, nameIndex, components);
        }

        @Override
        String[] expand(final List<String> tokens, final boolean quirks) {
            if (tokens.contains(COMMA)) {
                for (final String token : tokens) {
                    if (NONE.equalsIgnoreCase(token)) {
                        return null;
                    }
                }
            }
            return super.expand(tokens, quirks);
        }
    }
}
