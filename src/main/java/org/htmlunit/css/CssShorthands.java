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

import static org.htmlunit.BrowserVersionFeatures.CSS_BACKGROUND_RGBA;
import static org.htmlunit.BrowserVersionFeatures.CSS_COMPUTED_SHORTHAND_FULL;
import static org.htmlunit.css.CssShorthand.AUTO;
import static org.htmlunit.css.CssShorthand.CURRENTCOLOR;
import static org.htmlunit.css.CssShorthand.MEDIUM;
import static org.htmlunit.css.CssShorthand.NONE;
import static org.htmlunit.css.CssShorthand.NORMAL;
import static org.htmlunit.css.CssShorthand.keywordSet;
import static org.htmlunit.css.CssShorthand.keywords;
import static org.htmlunit.css.CssShorthand.or;
import static org.htmlunit.css.CssShorthand.single;
import static org.htmlunit.css.CssTokens.keyword;
import static org.htmlunit.css.CssTokens.length;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import org.htmlunit.BrowserVersion;
import org.htmlunit.css.CssLayeredShorthand.Background;
import org.htmlunit.css.CssLayeredShorthand.Mask;
import org.htmlunit.css.CssLayeredShorthand.Positions;
import org.htmlunit.css.CssLayeredShorthand.Sequence;
import org.htmlunit.css.CssLayeredShorthand.Timeline;
import org.htmlunit.css.CssLayeredShorthand.Transition;
import org.htmlunit.css.CssShorthand.Component;
import org.htmlunit.css.CssShorthand.Components;
import org.htmlunit.css.CssShorthand.Full;
import org.htmlunit.css.CssShorthand.Match;
import org.htmlunit.css.CssShorthand.Matcher;
import org.htmlunit.css.CssShorthand.Place;
import org.htmlunit.css.CssShorthand.Repeated;
import org.htmlunit.css.CssShorthand.Same;
import org.htmlunit.css.CssShorthand.Sides;
import org.htmlunit.css.StyleAttributes.Definition;
import org.htmlunit.util.StringUtils;

/**
 * All the css shorthand properties supported by a browser and the alias names of the properties
 * (e.g. {@code -webkit-border-radius}).
 * <p>
 * Like in real browsers the shorthands are never stored; setting a shorthand sets all the longhands,
 * and the value of a shorthand is always constructed from the values of the longhands.
 * </p>
 * <p>
 * The longhands are listed in the order defined by the specification; Firefox has a different order for some
 * of them. Longhands not supported by the browser (see {@link StyleAttributes}) are ignored.
 * </p>
 *
 * @author Ronald Brill
 */
final class CssShorthands {

    /** The pseudo shorthand for (nearly) all properties. */
    static final String ALL = "all";

    private static final int CACHE_SIZE = 2000;
    private static final int CACHE_MAX_VALUE_LENGTH = 200;

    private static final String WEBKIT_PREFIX = "-webkit-";

    /** Map holding the supported shorthands by browser. */
    private static final Map<String, CssShorthands> INSTANCES = new ConcurrentHashMap<>();

    private static final Map<String, String> INVALID = Collections.emptyMap();

    /** The longhands not supported by all browsers and their initial values. */
    private static final Map<String, String> OPTIONAL_LONGHANDS = Map.ofEntries(
            Map.entry("animation-range-end", NORMAL),
            Map.entry("animation-range-start", NORMAL),
            Map.entry("animation-timeline", AUTO),
            Map.entry("column-height", AUTO),
            Map.entry("column-wrap", AUTO),
            Map.entry("font-feature-settings", NORMAL),
            Map.entry("font-kerning", AUTO),
            Map.entry("font-language-override", NORMAL),
            Map.entry("font-optical-sizing", AUTO),
            Map.entry("font-size-adjust", NONE),
            Map.entry("font-synthesis-position", NONE),
            Map.entry("font-variant-alternates", NORMAL),
            Map.entry("font-variant-emoji", NORMAL),
            Map.entry("font-variant-position", NORMAL),
            Map.entry("font-variation-settings", NORMAL),
            Map.entry("text-decoration-thickness", AUTO),
            Map.entry("transition-behavior", NORMAL));

    /** Names starting with '-webkit-' where the name without the prefix has the same meaning. */
    private static final String[] WEBKIT_ALIASES = {
        "align-content", "align-items", "align-self", "animation", "animation-delay", "animation-direction",
        "animation-duration", "animation-fill-mode", "animation-iteration-count", "animation-name",
        "animation-play-state", "animation-timing-function", "app-region", "appearance", "backface-visibility",
        "background-clip", "background-origin", "background-size", "border-bottom-left-radius",
        "border-bottom-right-radius", "border-radius", "border-top-left-radius", "border-top-right-radius",
        "box-shadow", "box-sizing", "clip-path", "column-count", "column-gap", "column-rule", "column-rule-color",
        "column-rule-style", "column-rule-width", "column-span", "column-width", "columns", "filter", "flex",
        "flex-basis", "flex-direction", "flex-flow", "flex-grow", "flex-shrink", "flex-wrap",
        "font-feature-settings", "hyphenate-character", "justify-content", "mask", "mask-clip", "mask-composite",
        "mask-image", "mask-origin", "mask-position", "mask-position-x", "mask-position-y", "mask-repeat",
        "mask-size", "opacity", "order", "perspective", "perspective-origin", "print-color-adjust",
        "shape-image-threshold", "shape-margin", "shape-outside", "text-emphasis", "text-emphasis-color",
        "text-emphasis-position", "text-emphasis-style", "text-size-adjust", "transform", "transform-origin",
        "transform-style", "transition", "transition-delay", "transition-duration", "transition-property",
        "transition-timing-function", "user-select"};

    private static final String[][] OTHER_ALIASES = {
        {"-webkit-border-after", "border-block-end"},
        {"-webkit-border-before", "border-block-start"},
        {"-webkit-border-end", "border-inline-end"},
        {"-webkit-border-start", "border-inline-start"},
        {"-webkit-column-break-after", "break-after"},
        {"-webkit-column-break-before", "break-before"},
        {"-webkit-column-break-inside", "break-inside"},
        {"-webkit-logical-height", "block-size"},
        {"-webkit-logical-width", "inline-size"},
        {"-webkit-margin-after", "margin-block-end"},
        {"-webkit-margin-before", "margin-block-start"},
        {"-webkit-margin-end", "margin-inline-end"},
        {"-webkit-margin-start", "margin-inline-start"},
        {"-webkit-max-logical-height", "max-block-size"},
        {"-webkit-max-logical-width", "max-inline-size"},
        {"-webkit-min-logical-height", "min-block-size"},
        {"-webkit-min-logical-width", "min-inline-size"},
        {"-webkit-padding-after", "padding-block-end"},
        {"-webkit-padding-before", "padding-block-start"},
        {"-webkit-padding-end", "padding-inline-end"},
        {"-webkit-padding-start", "padding-inline-start"},
        {"color-adjust", "print-color-adjust"},
        {"font-stretch", "font-width"},
        {"grid-column-gap", "column-gap"},
        {"grid-gap", "gap"},
        {"grid-row-gap", "row-gap"},
        {"word-wrap", "overflow-wrap"}};

    private static final String[] LINE_STYLES =
        {NONE, "hidden", "dotted", "dashed", "solid", "double", "groove", "ridge", "inset", "outset"};

    private static final String[] TIMINGS =
        {"ease", "linear", "ease-in", "ease-out", "ease-in-out", "step-start", "step-end"};

    private static final String[] SIDE_NAMES = {"top", "right", "bottom", "left"};
    private static final String[] ASPECTS = {"width", "style", "color"};

    private static final UnaryOperator<String> LINE_WIDTH = token -> {
        final String keyword = keyword(token, "thin", MEDIUM, "thick");
        return keyword == null ? length(token, false, false) : keyword;
    };
    private static final UnaryOperator<String> LINE_STYLE = token -> keyword(token, LINE_STYLES);
    private static final UnaryOperator<String> COLOR = CssTokens::color;

    private final BrowserVersion browserVersion_;
    private final Map<String, Entry> shorthands_ = new HashMap<>();
    private final Map<String, String> aliases_ = new HashMap<>();

    /** The names of all the known properties; the key is the name of the attribute. */
    private final Map<String, String> names_ = new HashMap<>();

    /** The definitions of the longhands. */
    private final Map<String, Definition> definitions_ = new HashMap<>();

    /** The shorthands for every longhand; the one with the most longhands is the first one. */
    private final Map<String, List<String>> containing_ = new HashMap<>();

    /** Cache for the split values; the same rules are applied again and again. */
    private final Map<String, Map<String, String>> cache_ = new ConcurrentHashMap<>();

    /** A shorthand together with the names of the longhands; the name is null if a longhand is not supported. */
    private record Entry(CssShorthand shorthand, String[] names, List<String> supported) {
    }

    private CssShorthands(final BrowserVersion browserVersion) {
        browserVersion_ = browserVersion;

        registerAliases();
        registerBoxes();
        registerBorders();
        registerBackground();
        registerLayouts();
        registerText();
        registerAnimations();

        for (final Entry entry : shorthands_.values()) {
            for (final String longhand : entry.supported()) {
                containing_.computeIfAbsent(longhand, name -> new ArrayList<>()).add(entry.shorthand().getName());
            }
        }
        for (final String longhand : containing_.keySet()) {
            definitions_.put(longhand, findDefinition(longhand));
        }
        for (final Definition definition : Definition.values()) {
            final String name = definition.getAttributeName();
            names_.put(name, resolveName(name));
        }
        for (final List<String> names : containing_.values()) {
            names.sort((first, second) -> {
                final int comp = Integer.compare(getLonghands(second).size(), getLonghands(first).size());
                return comp == 0 ? first.compareTo(second) : comp;
            });
        }
    }

    /**
     * Returns the shorthands supported by the given browser.
     *
     * @param browserVersion the browser
     * @return the shorthands
     */
    static CssShorthands of(final BrowserVersion browserVersion) {
        return INSTANCES.computeIfAbsent(browserVersion.getNickname(), name -> new CssShorthands(browserVersion));
    }

    private boolean isSupported(final String name) {
        return findDefinition(name) != null;
    }

    private Definition findDefinition(final String name) {
        final String property = StringUtils.cssCamelize(name.startsWith("-") ? name.substring(1) : name);
        return StyleAttributes.getDefinition(property, browserVersion_);
    }

    /**
     * Returns the definition of a property.
     *
     * @param name the name of the property
     * @return the definition or {@code null} if the property is not supported by the browser
     */
    Definition getDefinition(final String name) {
        final Definition definition = definitions_.get(name);
        return definition == null ? findDefinition(name) : definition;
    }

    private void registerAliases() {
        for (final String name : WEBKIT_ALIASES) {
            registerAlias(WEBKIT_PREFIX + name, name);
        }
        for (final String[] alias : OTHER_ALIASES) {
            registerAlias(alias[0], alias[1]);
            if (alias[0].startsWith("-webkit-border-")) {
                for (final String aspect : ASPECTS) {
                    registerAlias(alias[0] + '-' + aspect, alias[1] + '-' + aspect);
                }
            }
        }
    }

    private void registerAlias(final String alias, final String name) {
        if (isSupported(alias) && isSupported(name)) {
            aliases_.put(alias, name);
        }
    }

    private void register(final CssShorthand shorthand) {
        if (!isSupported(shorthand.getName())) {
            return;
        }

        final List<String> supported = new ArrayList<>();
        final String[] names = new String[shorthand.getLonghands().size()];
        for (int i = 0; i < names.length; i++) {
            final String longhand = getName(shorthand.getLonghands().get(i));
            if (isSupported(longhand)) {
                names[i] = longhand;
                supported.add(longhand);
            }
            else if (!OPTIONAL_LONGHANDS.containsKey(longhand)) {
                return;
            }
        }
        shorthands_.put(shorthand.getName(), new Entry(shorthand, names, List.copyOf(supported)));
    }

    private void registerBoxes() {
        final Function<Boolean, UnaryOperator<String>> margin = quirks -> token ->
                AUTO.equalsIgnoreCase(token) ? AUTO : quirksLength(token, true, true, quirks);
        final Function<Boolean, UnaryOperator<String>> padding = quirks -> token ->
                quirksLength(token, true, false, quirks);
        final UnaryOperator<String> scrollMargin = token -> length(token, false, true);
        final UnaryOperator<String> scrollPadding = token ->
                AUTO.equalsIgnoreCase(token) ? AUTO : length(token, true, false);

        register(new Sides("margin", margin, sides("margin-", "")));
        register(new Sides("padding", padding, sides("padding-", "")));
        register(new Sides("inset", quirks -> margin.apply(false), SIDE_NAMES));
        register(new Sides("scroll-margin", quirks -> scrollMargin, sides("scroll-margin-", "")));
        register(new Sides("scroll-padding", quirks -> scrollPadding, sides("scroll-padding-", "")));

        for (final String axis : new String[] {"-block", "-inline"}) {
            registerStartEnd("margin" + axis, "", single(margin.apply(false)));
            registerStartEnd("padding" + axis, "", single(padding.apply(false)));
            registerStartEnd("inset" + axis, "", single(margin.apply(false)));
            registerStartEnd("scroll-margin" + axis, "", single(scrollMargin));
            registerStartEnd("scroll-padding" + axis, "", single(scrollPadding));
        }

        final Matcher overflow = keywords("visible", "hidden", "clip", "scroll", AUTO, "overlay");
        register(new Repeated("overflow", overflow, "overflow-x", "overflow-y"));
        register(new Repeated("overscroll-behavior", keywords(AUTO, "contain", NONE, "chain"),
                "overscroll-behavior-x", "overscroll-behavior-y"));
        register(new Repeated("contain-intrinsic-size", (tokens, pos) -> {
            final boolean auto = AUTO.equalsIgnoreCase(tokens.get(pos)) && pos + 1 < tokens.size();
            final String token = tokens.get(auto ? pos + 1 : pos);
            final String size = NONE.equalsIgnoreCase(token) ? NONE : length(token, false, false);
            if (size == null) {
                return null;
            }
            return auto ? new Match("auto " + size, 2) : new Match(size, 1);
        }, "contain-intrinsic-width", "contain-intrinsic-height"));
    }

    private static String quirksLength(final String token, final boolean percentage, final boolean negative,
                final boolean quirks) {
        if (quirks && !"0".equals(token) && CssTokens.isPlainNumber(token)
                && (negative || token.charAt(0) != '-')) {
            return token + "px";
        }
        return length(token, percentage, negative);
    }

    private static String[] sides(final String prefix, final String suffix) {
        return Arrays.stream(SIDE_NAMES).map(side -> prefix + side + suffix).toArray(String[]::new);
    }

    private void registerStartEnd(final String prefix, final String suffix, final Matcher matcher) {
        register(new Repeated(prefix + suffix, matcher, prefix + "-start" + suffix, prefix + "-end" + suffix));
    }

    private static Components line(final String name, final String prefix, final Full full) {
        return new Components(name, 0, full,
                new Component(prefix + "-width", MEDIUM, single(LINE_WIDTH)),
                new Component(prefix + "-style", NONE, single(LINE_STYLE)),
                new Component(prefix + "-color", CURRENTCOLOR, single(COLOR)));
    }

    private void registerBorders() {
        register(new Sides("border-width", quirks -> token -> {
            final String width = LINE_WIDTH.apply(token);
            return width == null ? quirksLength(token, false, false, quirks) : width;
        }, sides("border-", "-width")));
        register(new Sides("border-style", quirks -> LINE_STYLE, sides("border-", "-style")));
        register(new Sides("border-color", quirks -> COLOR, sides("border-", "-color")));

        final List<String> longhands = new ArrayList<>();
        for (final String aspect : ASPECTS) {
            longhands.addAll(List.of(sides("border-", "-" + aspect)));
        }
        final String[] image = {"border-image-source", "border-image-slice", "border-image-width",
                                "border-image-outset", "border-image-repeat"};
        longhands.addAll(List.of(image));
        register(new CssShorthand.BorderImage(image));
        register(new CssShorthand.Border("border", line("border", "border", Full.CHROMIUM), 4,
                CssShorthand.BorderImage.INITIAL, longhands.toArray(String[]::new)));
        for (final String side : SIDE_NAMES) {
            register(line("border-" + side, "border-" + side, Full.CHROMIUM));
        }

        for (final String axis : new String[] {"border-block", "border-inline"}) {
            registerStartEnd(axis, "-width", single(LINE_WIDTH));
            registerStartEnd(axis, "-style", single(LINE_STYLE));
            registerStartEnd(axis, "-color", single(COLOR));
            register(line(axis + "-start", axis + "-start", Full.CHROMIUM));
            register(line(axis + "-end", axis + "-end", Full.CHROMIUM));
            register(new CssShorthand.Border(axis, line(axis, axis, Full.CHROMIUM), 2, new String[0],
                    axis + "-start-width", axis + "-end-width",
                    axis + "-start-style", axis + "-end-style",
                    axis + "-start-color", axis + "-end-color"));
        }

        register(new CssShorthand.BorderRadius("border-radius",
                "border-top-left-radius", "border-top-right-radius",
                "border-bottom-right-radius", "border-bottom-left-radius"));

        final UnaryOperator<String> shape = token -> CssTokens.isFunction(token, "superellipse") ? token
                : keyword(token, "round", "scoop", "bevel", "notch", "square", "squircle");
        register(new Sides("corner-shape", quirks -> shape,
                "corner-top-left-shape", "corner-top-right-shape",
                "corner-bottom-right-shape", "corner-bottom-left-shape"));
        final String[][] corners = {
            {"top", "top-left", "top-right"}, {"right", "top-right", "bottom-right"},
            {"bottom", "bottom-left", "bottom-right"}, {"left", "top-left", "bottom-left"},
            {"block-start", "start-start", "start-end"}, {"block-end", "end-start", "end-end"},
            {"inline-start", "start-start", "end-start"}, {"inline-end", "start-end", "end-end"}};
        for (final String[] corner : corners) {
            register(new Repeated("corner-" + corner[0] + "-shape", single(shape),
                    "corner-" + corner[1] + "-shape", "corner-" + corner[2] + "-shape"));
        }

        register(new Components("outline", 1, Full.CHROMIUM,
                new Component("outline-color", CURRENTCOLOR, single(COLOR)),
                new Component("outline-style", NONE,
                        single(token -> "hidden".equalsIgnoreCase(token) ? null
                                : AUTO.equalsIgnoreCase(token) ? AUTO : LINE_STYLE.apply(token))),
                new Component("outline-width", MEDIUM, single(LINE_WIDTH))));

        for (final String rule : new String[] {"column-rule", "row-rule"}) {
            register(line(rule, rule, Full.FIREFOX));
        }
        register(new CssShorthand.Border("rule", line("rule", "rule", Full.FIREFOX), 2, new String[0],
                "column-rule-width", "row-rule-width", "column-rule-style", "row-rule-style",
                "column-rule-color", "row-rule-color"));
        register(new Same("rule-width", LINE_WIDTH, "column-rule-width", "row-rule-width"));
        register(new Same("rule-style", LINE_STYLE, "column-rule-style", "row-rule-style"));
        register(new Same("rule-color", COLOR, "column-rule-color", "row-rule-color"));
    }

    private void registerBackground() {
        final String transparent = browserVersion_.hasFeature(CSS_BACKGROUND_RGBA)
                                        ? "rgba(0, 0, 0, 0)" : "transparent";
        register(new Background("background",
                new String[] {NONE, "0%", "0%", AUTO, "repeat", "padding-box", "border-box", "scroll", transparent},
                "background-image", "background-position-x", "background-position-y", "background-size",
                "background-repeat", "background-origin", "background-clip", "background-attachment",
                "background-color"));
        register(new Positions("background-position", "background-position-x", "background-position-y"));

        final String prefix = isSupported("mask-position-x") ? "" : WEBKIT_PREFIX;
        register(new Mask(
                new String[] {NONE, "0%", "0%", AUTO, "repeat", "border-box", "border-box", "add", "match-source"},
                "mask-image", prefix + "mask-position-x", prefix + "mask-position-y", "mask-size",
                "mask-repeat", "mask-origin", "mask-clip", "mask-composite", "mask-mode"));
        register(new Positions("mask-position", prefix + "mask-position-x", prefix + "mask-position-y"));

        register(new CssShorthand.ListStyle(
                new Component("list-style-position", "outside", keywords("inside", "outside")),
                new Component("list-style-image", NONE, single(token -> CssTokens.isImage(token) ? token : null)),
                new Component("list-style-type", "disc", single(token -> CssTokens.isString(token)
                        || CssTokens.isFunction(token, "symbols")
                        || CssShorthand.isCustomIdent(token) ? token : null))));
    }

    private void registerLayouts() {
        register(new CssShorthand.Flex("flex-grow", "flex-shrink", "flex-basis"));
        register(new Components("flex-flow", 0, Full.CHROMIUM,
                new Component("flex-direction", "row", keywords("row", "row-reverse", "column", "column-reverse")),
                new Component("flex-wrap", "nowrap", keywords("nowrap", "wrap", "wrap-reverse"))));
        register(new Repeated("gap",
                single(token -> NORMAL.equalsIgnoreCase(token) ? NORMAL : length(token, true, false)),
                "row-gap", "column-gap"));
        register(new CssShorthand.Columns("column-width", "column-count", "column-height", "column-wrap"));
        register(new CssShorthand.Container("container-name", "container-type"));

        final String[] content = {NORMAL, "space-between", "space-around", "space-evenly", "stretch"};
        register(new Place("place-content", content, content, "align-content", "justify-content"));
        register(new Place("place-items", new String[] {NORMAL, "stretch", "anchor-center"},
                new String[] {NORMAL, "stretch", "anchor-center", "legacy"}, "align-items", "justify-items"));
        final String[] self = {AUTO, NORMAL, "stretch", "anchor-center"};
        register(new Place("place-self", self, self, "align-self", "justify-self"));

        register(new CssShorthand.GridLines("grid-row", "grid-row-start", "grid-row-end"));
        register(new CssShorthand.GridLines("grid-column", "grid-column-start", "grid-column-end"));
        register(new CssShorthand.GridLines("grid-area",
                "grid-row-start", "grid-column-start", "grid-row-end", "grid-column-end"));
        register(new CssShorthand.GridTemplate("grid-template",
                "grid-template-rows", "grid-template-columns", "grid-template-areas"));
        register(new CssShorthand.Grid("grid-template-rows", "grid-template-columns", "grid-template-areas",
                "grid-auto-flow", "grid-auto-columns", "grid-auto-rows"));

        register(new CssShorthand.Offset(
                "offset-position", "offset-path", "offset-distance", "offset-rotate", "offset-anchor"));
        register(new CssShorthand.PositionTry("position-try-order", "position-try-fallbacks"));

        register(new CssShorthand.PageBreak("page-break-after", "break-after",
                AUTO, "always", "avoid", "left", "right"));
        register(new CssShorthand.PageBreak("page-break-before", "break-before",
                AUTO, "always", "avoid", "left", "right"));
        register(new CssShorthand.PageBreak("page-break-inside", "break-inside", AUTO, "avoid"));

        register(new Same("marker",
                token -> NONE.equalsIgnoreCase(token) ? NONE : CssTokens.isUrl(token) ? token : null,
                "marker-start", "marker-mid", "marker-end"));
    }

    private void registerText() {
        final List<String> font = new ArrayList<>(List.of(CssShorthand.Font.LONGHANDS));
        for (final String[] reset : CssShorthand.Font.RESETS) {
            font.add(reset[0]);
        }
        register(new CssShorthand.Font(font.toArray(String[]::new)));

        register(new CssShorthand.FontVariant(
                new Component("font-variant-ligatures", NORMAL,
                        keywordSet("common-ligatures", "no-common-ligatures", "discretionary-ligatures",
                                "no-discretionary-ligatures", "historical-ligatures", "no-historical-ligatures",
                                "contextual", "no-contextual")),
                new Component("font-variant-caps", NORMAL,
                        keywords("small-caps", "all-small-caps", "petite-caps", "all-petite-caps",
                                "unicase", "titling-caps")),
                new Component("font-variant-numeric", NORMAL,
                        keywordSet("lining-nums", "oldstyle-nums", "proportional-nums", "tabular-nums",
                                "diagonal-fractions", "stacked-fractions", "ordinal", "slashed-zero")),
                new Component("font-variant-east-asian", NORMAL,
                        keywordSet("jis78", "jis83", "jis90", "jis04", "simplified", "traditional",
                                "full-width", "proportional-width", "ruby")),
                new Component("font-variant-alternates", NORMAL,
                        single(token -> CssTokens.isFunction(token, "stylistic", "styleset", "character-variant",
                                "swash", "ornaments", "annotation") ? token : keyword(token, "historical-forms"))),
                new Component("font-variant-position", NORMAL, keywords("sub", "super")),
                new Component("font-variant-emoji", NORMAL, keywords("text", "emoji", "unicode"))));
        register(new CssShorthand.FontSynthesis("font-synthesis-weight", "font-synthesis-style",
                "font-synthesis-small-caps", "font-synthesis-position"));

        register(new Components("text-decoration", 0, Full.NEVER,
                new Component("text-decoration-line", NONE, or(keywords(NONE, "spelling-error", "grammar-error"),
                        keywordSet("underline", "overline", "line-through", "blink"))),
                new Component("text-decoration-thickness", AUTO, single(token -> {
                    final String keyword = keyword(token, AUTO, "from-font");
                    return keyword == null ? length(token, true, true) : keyword;
                })),
                new Component("text-decoration-style", "solid",
                        keywords("solid", "double", "dotted", "dashed", "wavy")),
                new Component("text-decoration-color", CURRENTCOLOR, single(COLOR))));
        register(new Components("text-emphasis", 0, Full.ALWAYS,
                new Component("text-emphasis-style", NONE,
                        or(single(token -> NONE.equalsIgnoreCase(token) ? NONE
                                                : CssTokens.isString(token) ? token : null),
                            keywordSet("filled", "open", "dot", "circle", "double-circle", "triangle", "sesame"))),
                new Component("text-emphasis-color", CURRENTCOLOR, single(COLOR))));
        register(new Components("text-wrap", 0, Full.NEVER,
                new Component("text-wrap-mode", "wrap", keywords("wrap", "nowrap")),
                new Component("text-wrap-style", AUTO, keywords(AUTO, "balance", "stable", "pretty"))));
        register(new CssShorthand.WhiteSpace("white-space-collapse", "text-wrap-mode"));
        register(new CssShorthand.TextBox("text-box-trim", "text-box-edge"));
        register(new Components("-webkit-text-stroke", 0, Full.ALWAYS,
                new Component("-webkit-text-stroke-width", "0px", single(LINE_WIDTH)),
                new Component("-webkit-text-stroke-color", CURRENTCOLOR, single(COLOR))));
    }

    private void registerAnimations() {
        final Matcher time = single(token -> CssTokens.isTime(token) ? token : null);
        final Matcher duration = (tokens, pos) -> tokens.get(pos).charAt(0) == '-' ? null : time.match(tokens, pos);
        final Matcher timing = or(keywords(TIMINGS),
                                    single(token -> CssTokens.isTimingFunction(token)
                                                        ? token.replace(", end)", ")") : null));

        // property, duration, timing-function, delay, behavior
        register(new Transition(new int[] {4, 0, 1, 2, 3}, 4,
                new Component("transition-duration", "0s", duration),
                new Component("transition-timing-function", "ease", timing),
                new Component("transition-delay", "0s", time),
                new Component("transition-behavior", NORMAL, keywords(NORMAL, "allow-discrete")),
                new Component("transition-property", CssShorthands.ALL,
                        single(token -> CssShorthand.isCustomIdent(token)
                                            ? token.startsWith("--") ? token : token.toLowerCase(Locale.ROOT)
                                            : null))));

        final boolean timeline = isSupported("animation-timeline");
        register(new Sequence("animation", new int[] {0, 1, 2, 3, 4, 5, 6, 7}, 7,
                new Component("animation-duration", timeline ? AUTO : "0s",
                        timeline ? or(keywords(AUTO), duration) : duration),
                new Component("animation-timing-function", "ease", timing),
                new Component("animation-delay", "0s", time),
                new Component("animation-iteration-count", "1",
                        single(token -> CssTokens.isPlainNumber(token) && token.charAt(0) != '-'
                                            ? token : keyword(token, "infinite"))),
                new Component("animation-direction", NORMAL,
                        keywords(NORMAL, "reverse", "alternate", "alternate-reverse")),
                new Component("animation-fill-mode", NONE, keywords(NONE, "forwards", "backwards", "both")),
                new Component("animation-play-state", "running", keywords("running", "paused")),
                new Component("animation-name", NONE, single(CssShorthands::animationName)),
                new Component("animation-timeline", AUTO, null),
                new Component("animation-range-start", NORMAL, null),
                new Component("animation-range-end", NORMAL, null)));
        register(new CssShorthand.AnimationRange("animation-range-start", "animation-range-end"));

        final Matcher timelineName = single(token -> NONE.equalsIgnoreCase(token) ? NONE
                                                        : token.startsWith("--") ? token : null);
        final Matcher axis = keywords("block", "inline", "x", "y");
        register(new Timeline("scroll-timeline",
                new Component("scroll-timeline-name", NONE, timelineName),
                new Component("scroll-timeline-axis", "block", axis)));
        register(new Timeline("view-timeline",
                new Component("view-timeline-name", NONE, timelineName),
                new Component("view-timeline-axis", "block", axis),
                new Component("view-timeline-inset", AUTO, (tokens, pos) -> {
                    final Match first = inset(tokens, pos);
                    final Match second = first == null ? null : inset(tokens, pos + 1);
                    if (second == null) {
                        return first;
                    }
                    return new Match(first.value().equals(second.value())
                                        ? first.value() : first.value() + ' ' + second.value(), 2);
                })));

        register(new Repeated("interest-delay",
                single(token -> CssTokens.isTime(token) ? token : keyword(token, NORMAL)),
                "interest-delay-start", "interest-delay-end"));
    }

    private static Match inset(final List<String> tokens, final int pos) {
        if (pos >= tokens.size()) {
            return null;
        }
        final String inset = AUTO.equalsIgnoreCase(tokens.get(pos)) ? AUTO : length(tokens.get(pos), true, true);
        return inset == null ? null : new Match(inset, 1);
    }

    private static String animationName(final String token) {
        if (!CssTokens.isString(token)) {
            return CssShorthand.isCustomIdent(token) ? token : null;
        }
        final String name = token.substring(1, token.length() - 1);
        final List<String> tokens = CssTokens.tokenize(name);
        final boolean ident = tokens != null && tokens.size() == 1 && tokens.get(0).equals(name)
                                    && CssShorthand.isCustomIdent(name) && !NONE.equalsIgnoreCase(name);
        return ident ? name : token;
    }

    /**
     * Replaces an alias by the real name.
     *
     * @param name the name of a property
     * @return the name used to store the value; this is the lower case name
     *         (the case of custom properties is unchanged)
     */
    String getName(final String name) {
        final String knownName = names_.get(name);
        if (knownName != null) {
            return knownName;
        }
        return name.startsWith("--") ? name : resolveName(name.toLowerCase(Locale.ROOT));
    }

    private String resolveName(final String name) {
        // the definitions of the webkit properties do not have the leading '-'
        final String prefixedName = name.startsWith("webkit-") ? "-" + name : name;
        return aliases_.getOrDefault(prefixedName, prefixedName);
    }

    /**
     * Checks for a shorthand.
     *
     * @param name the real name of the property
     * @return true if this is a shorthand
     */
    boolean isShorthand(final String name) {
        return shorthands_.containsKey(name);
    }

    /**
     * Returns the names of the longhands.
     *
     * @param shorthand the name of the shorthand
     * @return the names of the longhands supported by the browser
     */
    List<String> getLonghands(final String shorthand) {
        return shorthands_.get(shorthand).supported();
    }

    /**
     * Returns all the shorthands setting the given longhand.
     *
     * @param longhand the name of the longhand
     * @return the names of the shorthands; the one with the most longhands is the first one
     */
    List<String> getShorthands(final String longhand) {
        return containing_.getOrDefault(longhand, Collections.emptyList());
    }

    /**
     * Splits the value of a shorthand.
     *
     * @param name the name of the shorthand
     * @param value the value
     * @param quirks true if the page is in quirks mode (numbers without a unit are valid for some properties)
     * @return the values of the longhands, an empty map if the value is invalid
     */
    Map<String, String> expand(final String name, final String value, final boolean quirks) {
        if (value.length() > CACHE_MAX_VALUE_LENGTH) {
            return split(name, value, quirks);
        }

        final String key = name + (quirks ? "|" : ":") + value;
        Map<String, String> result = cache_.get(key);
        if (result == null) {
            result = split(name, value, quirks);
            if (cache_.size() >= CACHE_SIZE) {
                cache_.clear();
            }
            cache_.put(key, result);
        }
        return result;
    }

    private Map<String, String> split(final String name, final String value, final boolean quirks) {
        final Entry entry = shorthands_.get(name);
        final String cssWideKeyword = AbstractCssStyleDeclaration.getCssWideKeyword(value);
        final String[] values;
        if (cssWideKeyword == null) {
            final List<String> tokens = CssTokens.tokenize(value);
            if (tokens == null || tokens.isEmpty()) {
                return INVALID;
            }
            values = entry.shorthand().expand(tokens, quirks);
            if (values == null) {
                return INVALID;
            }
        }
        else {
            values = new String[entry.names().length];
            Arrays.fill(values, cssWideKeyword);
        }

        final Map<String, String> result = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i++) {
            if (entry.names()[i] != null) {
                result.put(entry.names()[i], values[i]);
            }
            else if (cssWideKeyword == null
                    && !values[i].equals(OPTIONAL_LONGHANDS.get(entry.shorthand().getLonghands().get(i)))) {
                // the value requires a longhand not supported by the browser
                return INVALID;
            }
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Constructs the value of a shorthand.
     *
     * @param name the name of the shorthand
     * @param longhands returns the value of a longhand
     * @param computed true if the values are the computed ones
     * @return the value or an empty string if there is no value for this combination
     */
    String serialize(final String name, final UnaryOperator<String> longhands, final boolean computed) {
        final Entry entry = shorthands_.get(name);
        final String[] values = new String[entry.names().length];
        String cssWideKeyword = null;
        int cssWideKeywords = 0;
        int count = 0;
        for (int i = 0; i < values.length; i++) {
            if (entry.names()[i] == null) {
                values[i] = OPTIONAL_LONGHANDS.get(entry.shorthand().getLonghands().get(i));
                continue;
            }
            values[i] = longhands.apply(entry.names()[i]);
            if (values[i] == null || values[i].isEmpty()) {
                return "";
            }
            count++;
            final String keyword = AbstractCssStyleDeclaration.getCssWideKeyword(values[i]);
            if (keyword != null && (cssWideKeyword == null || cssWideKeyword.equals(keyword))) {
                cssWideKeyword = keyword;
                cssWideKeywords++;
            }
        }
        if (cssWideKeyword != null) {
            return cssWideKeywords == count ? cssWideKeyword : "";
        }

        if (computed) {
            return entry.shorthand().serializeComputed(values, browserVersion_.hasFeature(CSS_COMPUTED_SHORTHAND_FULL));
        }
        return entry.shorthand().serialize(values);
    }
}
