/*
 * Copyright (c) 2002-2027 Gargoyle Software Inc.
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

import static org.htmlunit.BrowserVersionFeatures.CSS_COMPUTED_SHORTHAND_FULL;
import static org.htmlunit.BrowserVersionFeatures.JS_CLIENTHEIGHT_INPUT_17;
import static org.htmlunit.BrowserVersionFeatures.JS_CLIENTHEIGHT_INPUT_18;
import static org.htmlunit.BrowserVersionFeatures.JS_CLIENTHEIGHT_RADIO_CHECKBOX_14;
import static org.htmlunit.BrowserVersionFeatures.JS_CLIENTHEIGHT_RB_17;
import static org.htmlunit.BrowserVersionFeatures.JS_CLIENTHEIGHT_RT_9;
import static org.htmlunit.BrowserVersionFeatures.JS_CLIENTHEIGHT_RUBY_17;
import static org.htmlunit.BrowserVersionFeatures.JS_CLIENTWIDTH_INPUT_TEXT_169;
import static org.htmlunit.BrowserVersionFeatures.JS_CLIENTWIDTH_RADIO_CHECKBOX_14;
import static org.htmlunit.css.CssStyleSheet.ABSOLUTE;
import static org.htmlunit.css.CssStyleSheet.AUTO;
import static org.htmlunit.css.CssStyleSheet.BLOCK;
import static org.htmlunit.css.CssStyleSheet.FIXED;
import static org.htmlunit.css.CssStyleSheet.INHERIT;
import static org.htmlunit.css.CssStyleSheet.INITIAL;
import static org.htmlunit.css.CssStyleSheet.INLINE;
import static org.htmlunit.css.CssStyleSheet.NONE;
import static org.htmlunit.css.CssStyleSheet.RELATIVE;
import static org.htmlunit.css.CssStyleSheet.REVERT;
import static org.htmlunit.css.CssStyleSheet.REVERT_LAYER;
import static org.htmlunit.css.CssStyleSheet.SCROLL;
import static org.htmlunit.css.CssStyleSheet.STATIC;
import static org.htmlunit.css.CssStyleSheet.UNSET;

import java.math.BigDecimal;
import java.math.MathContext;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.htmlunit.BrowserVersion;
import org.htmlunit.BrowserVersionFeatures;
import org.htmlunit.Page;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebWindow;
import org.htmlunit.css.StyleAttributes.Definition;
import org.htmlunit.cssparser.dom.AbstractCSSRuleImpl;
import org.htmlunit.cssparser.dom.CSSStyleDeclarationImpl;
import org.htmlunit.cssparser.parser.selector.Selector;
import org.htmlunit.cssparser.parser.selector.SelectorSpecificity;
import org.htmlunit.html.BaseFrameElement;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomText;
import org.htmlunit.html.HtmlAbbreviated;
import org.htmlunit.html.HtmlAcronym;
import org.htmlunit.html.HtmlAddress;
import org.htmlunit.html.HtmlArticle;
import org.htmlunit.html.HtmlAside;
import org.htmlunit.html.HtmlBaseFont;
import org.htmlunit.html.HtmlBidirectionalIsolation;
import org.htmlunit.html.HtmlBidirectionalOverride;
import org.htmlunit.html.HtmlBig;
import org.htmlunit.html.HtmlBody;
import org.htmlunit.html.HtmlBold;
import org.htmlunit.html.HtmlButton;
import org.htmlunit.html.HtmlButtonInput;
import org.htmlunit.html.HtmlCanvas;
import org.htmlunit.html.HtmlCenter;
import org.htmlunit.html.HtmlCheckBoxInput;
import org.htmlunit.html.HtmlCitation;
import org.htmlunit.html.HtmlCode;
import org.htmlunit.html.HtmlData;
import org.htmlunit.html.HtmlDefinition;
import org.htmlunit.html.HtmlDefinitionDescription;
import org.htmlunit.html.HtmlDefinitionTerm;
import org.htmlunit.html.HtmlDialog;
import org.htmlunit.html.HtmlDivision;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlElement.DisplayStyle;
import org.htmlunit.html.HtmlEmphasis;
import org.htmlunit.html.HtmlFigure;
import org.htmlunit.html.HtmlFigureCaption;
import org.htmlunit.html.HtmlFileInput;
import org.htmlunit.html.HtmlFooter;
import org.htmlunit.html.HtmlFrame;
import org.htmlunit.html.HtmlHeader;
import org.htmlunit.html.HtmlHeading1;
import org.htmlunit.html.HtmlHeading2;
import org.htmlunit.html.HtmlHeading3;
import org.htmlunit.html.HtmlHeading4;
import org.htmlunit.html.HtmlHeading5;
import org.htmlunit.html.HtmlHeading6;
import org.htmlunit.html.HtmlHiddenInput;
import org.htmlunit.html.HtmlImage;
import org.htmlunit.html.HtmlInlineFrame;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlItalic;
import org.htmlunit.html.HtmlKeyboard;
import org.htmlunit.html.HtmlLayer;
import org.htmlunit.html.HtmlLegend;
import org.htmlunit.html.HtmlMain;
import org.htmlunit.html.HtmlMark;
import org.htmlunit.html.HtmlNav;
import org.htmlunit.html.HtmlNoBreak;
import org.htmlunit.html.HtmlNoEmbed;
import org.htmlunit.html.HtmlNoFrames;
import org.htmlunit.html.HtmlNoLayer;
import org.htmlunit.html.HtmlNoScript;
import org.htmlunit.html.HtmlOutput;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlPasswordInput;
import org.htmlunit.html.HtmlPlainText;
import org.htmlunit.html.HtmlRadioButtonInput;
import org.htmlunit.html.HtmlRb;
import org.htmlunit.html.HtmlResetInput;
import org.htmlunit.html.HtmlRp;
import org.htmlunit.html.HtmlRt;
import org.htmlunit.html.HtmlRtc;
import org.htmlunit.html.HtmlRuby;
import org.htmlunit.html.HtmlS;
import org.htmlunit.html.HtmlSample;
import org.htmlunit.html.HtmlSearch;
import org.htmlunit.html.HtmlSection;
import org.htmlunit.html.HtmlSelect;
import org.htmlunit.html.HtmlSlot;
import org.htmlunit.html.HtmlSmall;
import org.htmlunit.html.HtmlSpan;
import org.htmlunit.html.HtmlStrike;
import org.htmlunit.html.HtmlStrong;
import org.htmlunit.html.HtmlSubmitInput;
import org.htmlunit.html.HtmlSubscript;
import org.htmlunit.html.HtmlSummary;
import org.htmlunit.html.HtmlSuperscript;
import org.htmlunit.html.HtmlTableCell;
import org.htmlunit.html.HtmlTableRow;
import org.htmlunit.html.HtmlTeletype;
import org.htmlunit.html.HtmlTextArea;
import org.htmlunit.html.HtmlTextInput;
import org.htmlunit.html.HtmlTime;
import org.htmlunit.html.HtmlUnderlined;
import org.htmlunit.html.HtmlUnknownElement;
import org.htmlunit.html.HtmlVariable;
import org.htmlunit.html.HtmlWordBreak;
import org.htmlunit.html.serializer.HtmlSerializerVisibleText;
import org.htmlunit.platform.Platform;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.UrlUtils;

/**
 * An object for a CSSStyleDeclaration, which is computed.
 *
 * @see org.htmlunit.javascript.host.Window#getComputedStyle(Object, String)
 *
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Frank Danek
 * @author Alex Gorbatovsky
 * @author cd alexndr
 */
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public class ComputedCssStyleDeclaration extends AbstractCssStyleDeclaration {

    /** The set of 'inheritable' definitions. */
    private static final Set<Definition> INHERITABLE_DEFINITIONS = EnumSet.of(
        Definition.BORDER_COLLAPSE,
        Definition.BORDER_SPACING,
        Definition.CAPTION_SIDE,
        Definition.COLOR,
        Definition.CURSOR,
        Definition.DIRECTION,
        Definition.EMPTY_CELLS,
        Definition.FONT_FAMILY,
        Definition.FONT_FEATURE_SETTINGS,
        Definition.FONT_KERNING,
        Definition.FONT_LANGUAGE_OVERRIDE,
        Definition.FONT_OPTICAL_SIZING,
        Definition.FONT_SIZE,
        Definition.FONT_SIZE_ADJUST,
        Definition.FONT_STRETCH,
        Definition.FONT_STYLE,
        Definition.FONT_SYNTHESIS_POSITION,
        Definition.FONT_SYNTHESIS_SMALL_CAPS,
        Definition.FONT_SYNTHESIS_STYLE,
        Definition.FONT_SYNTHESIS_WEIGHT,
        Definition.FONT_VARIANT_ALTERNATES,
        Definition.FONT_VARIANT_CAPS,
        Definition.FONT_VARIANT_EAST_ASIAN,
        Definition.FONT_VARIANT_EMOJI,
        Definition.FONT_VARIANT_LIGATURES,
        Definition.FONT_VARIANT_NUMERIC,
        Definition.FONT_VARIANT_POSITION,
        Definition.FONT_VARIATION_SETTING,
        Definition.FONT_WEIGHT,
        Definition.FONT_WIDTH,
        Definition.LETTER_SPACING,
        Definition.LINE_HEIGHT,
        Definition.LIST_STYLE_IMAGE,
        Definition.LIST_STYLE_POSITION,
        Definition.LIST_STYLE_TYPE,
        Definition.MARKER_END,
        Definition.MARKER_MID,
        Definition.MARKER_START,
        Definition.ORPHANS,
        Definition.QUOTES,
        Definition.SPEAK,
        Definition.TEXT_ALIGN,
        Definition.TEXT_EMPHASIS_COLOR,
        Definition.TEXT_EMPHASIS_STYLE,
        Definition.TEXT_INDENT,
        Definition.TEXT_TRANSFORM,
        Definition.TEXT_WRAP_MODE,
        Definition.TEXT_WRAP_STYLE,
        Definition.VISIBILITY,
        Definition.WHITE_SPACE_COLLAPSE,
        Definition.WIDOWS,
        Definition.WORD_SPACING);

    /** The attribute names of the 'inheritable' definitions. */
    private static final Set<String> INHERITED_PROPERTY_NAMES = new HashSet<>();

    /**
     * The initial values (computed form) of the properties where the default computed value
     * of the definition is not the initial value; an empty string means 'same as unspecified'.
     */
    private static final Map<String, String> INITIAL_VALUES = Map.ofEntries(
        Map.entry("background-color", "rgba(0, 0, 0, 0)"),
        Map.entry("border-bottom-color", "currentcolor"),
        Map.entry("border-bottom-width", "medium"),
        Map.entry("border-collapse", "separate"),
        Map.entry("border-left-color", "currentcolor"),
        Map.entry("border-left-width", "medium"),
        Map.entry("border-right-color", "currentcolor"),
        Map.entry("border-right-width", "medium"),
        Map.entry("border-spacing", "0px 0px"),
        Map.entry("border-top-color", "currentcolor"),
        Map.entry("border-top-width", "medium"),
        Map.entry("bottom", AUTO),
        Map.entry("box-sizing", "content-box"),
        Map.entry("caption-side", "top"),
        Map.entry("color", "rgb(0, 0, 0)"),
        Map.entry("cursor", AUTO),
        Map.entry("direction", "ltr"),
        Map.entry("display", INLINE),
        Map.entry("empty-cells", "show"),
        Map.entry("float", NONE),
        Map.entry("font-size", "16px"),
        Map.entry("font-style", "normal"),
        Map.entry("font-weight", "400"),
        Map.entry("height", ""),
        Map.entry("left", AUTO),
        Map.entry("letter-spacing", "normal"),
        Map.entry("line-height", "normal"),
        Map.entry("list-style-image", NONE),
        Map.entry("list-style-position", "outside"),
        Map.entry("list-style-type", "disc"),
        Map.entry("margin-bottom", "0px"),
        Map.entry("margin-left", "0px"),
        Map.entry("margin-right", "0px"),
        Map.entry("margin-top", "0px"),
        Map.entry("max-height", NONE),
        Map.entry("max-width", NONE),
        Map.entry("opacity", "1"),
        Map.entry("orphans", "2"),
        Map.entry("padding-bottom", "0px"),
        Map.entry("padding-left", "0px"),
        Map.entry("padding-right", "0px"),
        Map.entry("padding-top", "0px"),
        Map.entry("position", STATIC),
        Map.entry("quotes", AUTO),
        Map.entry("right", AUTO),
        Map.entry("text-align", "start"),
        Map.entry("text-indent", "0px"),
        Map.entry("text-transform", NONE),
        Map.entry("top", AUTO),
        Map.entry("visibility", "visible"),
        Map.entry("widows", "2"),
        Map.entry("width", ""),
        Map.entry("word-spacing", "0px"),
        Map.entry("z-index", AUTO));

    static {
        for (final Definition definition : INHERITABLE_DEFINITIONS) {
            INHERITED_PROPERTY_NAMES.add(definition.getAttributeName());
        }
    }

    /** The heading elements. */
    private static final Set<Class<? extends HtmlElement>> HEADING_CLASSES = Set.of(
        HtmlHeading1.class,
        HtmlHeading2.class,
        HtmlHeading3.class,
        HtmlHeading4.class,
        HtmlHeading5.class,
        HtmlHeading6.class);

    /** The font size of the keyword 'medium' (the initial font size). */
    private static final double MEDIUM_FONT_SIZE = 16;

    /** The font sizes (pixels) of the absolute size keywords. */
    private static final Map<String, Double> FONT_SIZE_KEYWORDS = Map.of(
        "xx-small", 9d,
        "x-small", 10d,
        "small", 13d,
        "medium", MEDIUM_FONT_SIZE,
        "large", 18d,
        "x-large", 24d,
        "xx-large", 32d,
        "xxx-large", 48d);

    /** The factor of the relative size keywords 'larger' and 'smaller'. */
    private static final double FONT_SIZE_SCALE = 1.2;

    private static final Pattern FONT_SIZE_PIXELS = Pattern.compile("(\\d+\\.?\\d*|\\.\\d+)px");
    private static final Pattern FONT_SIZE_RELATIVE =
            Pattern.compile("(\\d+\\.?\\d*|\\.\\d+)(rem|em|ex|ch|%)");

    private static final Set<Class<? extends HtmlElement>> ZERO_HEIGHT_ELEMENT_CLASSES = Set.of(
            HtmlAbbreviated.class,
            HtmlAcronym.class,
            HtmlAddress.class,
            HtmlArticle.class,
            HtmlAside.class,
            HtmlBaseFont.class,
            HtmlBidirectionalIsolation.class,
            HtmlBidirectionalOverride.class,
            HtmlBig.class,
            HtmlBold.class,
            HtmlCenter.class,
            HtmlCitation.class,
            HtmlCode.class,
            HtmlData.class,
            HtmlDefinition.class,
            HtmlDefinitionDescription.class,
            HtmlDefinitionTerm.class,
            HtmlDivision.class,
            HtmlEmphasis.class,
            HtmlFigure.class,
            HtmlFigureCaption.class,
            HtmlFooter.class,
            HtmlHeader.class,
            HtmlItalic.class,
            HtmlKeyboard.class,
            HtmlLayer.class,
            HtmlLegend.class,
            HtmlMain.class,
            HtmlMark.class,
            HtmlNav.class,
            HtmlNoBreak.class,
            HtmlNoEmbed.class,
            HtmlNoFrames.class,
            HtmlNoLayer.class,
            HtmlNoScript.class,
            HtmlOutput.class,
            HtmlPlainText.class,
            HtmlRp.class,
            HtmlRtc.class,
            HtmlS.class,
            HtmlSample.class,
            HtmlSearch.class,
            HtmlSection.class,
            HtmlSlot.class,
            HtmlSmall.class,
            HtmlStrike.class,
            HtmlStrong.class,
            HtmlSubscript.class,
            HtmlSummary.class,
            HtmlSuperscript.class,
            HtmlTeletype.class,
            HtmlTime.class,
            HtmlUnderlined.class,
            HtmlUnknownElement.class,
            HtmlVariable.class,
            HtmlWordBreak.class
        );

    /** Denotes a value which should be returned as is. */
    public static final String EMPTY_FINAL = new String("");

    /** The computed, cached width of the element to which this computed style belongs (no padding, borders, etc.). */
    private int cachedWidth_ = Integer.MIN_VALUE;

    /** The computed, cached content width (sum/max of children's widths) of the element. */
    private int cachedContentWidth_ = Integer.MIN_VALUE;

    /**
     * The computed, cached height of the element to which this computed style belongs (no padding, borders, etc.),
     * taking child elements into account.
     */
    private int cachedHeight_ = Integer.MIN_VALUE;

    /**
     * The computed, cached height of the element to which this computed style belongs (no padding, borders, etc.),
     * <b>not</b> taking child elements into account.
     */
    private int cachedEmptyHeight_ = Integer.MIN_VALUE;

    /** The computed, cached top of the element to which this computed style belongs. */
    private int cachedTop_ = Integer.MIN_VALUE;

    /** The computed, cached horizontal padding (left + right) of the element to which this computed style belongs. */
    private int cachedPaddingHorizontal_ = Integer.MIN_VALUE;

    /** The computed, cached vertical padding (top + bottom) of the element to which this computed style belongs. */
    private int cachedPaddingVertical_ = Integer.MIN_VALUE;

    /** The computed, cached horizontal border (left + right) of the element to which this computed style belongs. */
    private int cachedBorderHorizontal_ = Integer.MIN_VALUE;

    /** The computed, cached vertical border (top + bottom) of the element to which this computed style belongs. */
    private int cachedBorderVertical_ = Integer.MIN_VALUE;

    /** Local modifications (longhands only) maintained here rather than in the element. */
    private final Map<String, StyleElement> localModifications_ = new HashMap<>();

    /** The default (user agent) style elements; required to support 'revert'. */
    private final Map<String, StyleElement> uaDefaults_ = new HashMap<>();

    /** The wrapped CSSStyleDeclaration. */
    private final ElementCssStyleDeclaration elementStyleDeclaration_;

    /** The shorthands supported by the browser; cached here because this is used very often. */
    private transient CssShorthands shorthands_;

    /**
     * Ctor.
     * @param styleDeclaration the {@link ElementCssStyleDeclaration} this is based on
     */
    public ComputedCssStyleDeclaration(final ElementCssStyleDeclaration styleDeclaration) {
        super();
        elementStyleDeclaration_ = styleDeclaration;
        elementStyleDeclaration_.getDomElement().setDefaults(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStylePriority(final String name) {
        return elementStyleDeclaration_.getStylePriority(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCssText() {
        return elementStyleDeclaration_.getCssText();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStyleAttribute(final String name) {
        final CssShorthands shorthands = getShorthands();
        final String realName = shorthands.getName(name);
        if (shorthands.isShorthand(realName)) {
            return getShorthand(shorthands.getDefinition(realName), realName, shorthands, false);
        }
        return getLonghandValue(realName, shorthands);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStyleAttribute(final Definition definition, final boolean getDefaultValueIfEmpty) {
        final BrowserVersion browserVersion = getBrowserVersion();
        final CssShorthands shorthands = getShorthands();
        final String name = shorthands.getName(definition.getAttributeName());
        if (shorthands.isShorthand(name)) {
            return getShorthand(definition, name, shorthands, getDefaultValueIfEmpty);
        }

        final boolean isDefInheritable = INHERITABLE_DEFINITIONS.contains(definition);

        // to make the fuzzer happy the recursion was removed
        final ComputedCssStyleDeclaration[] queue = {this};
        String value = null;
        while (queue[0] != null) {
            value = getStyleAttributeWorker(definition, getDefaultValueIfEmpty,
                                            browserVersion, isDefInheritable, queue);
        }

        switch (definition) {
            case FONT_WEIGHT:
            case FONT_WEIGHT_:
                return toComputedFontWeight(value);
            case FONT_STRETCH:
            case FONT_STRETCH_:
            case FONT_WIDTH:
            case FONT_WIDTH_:
                return CssShorthand.Font.toComputedStretch(value);
            default:
                return value;
        }
    }

    private CssShorthands getShorthands() {
        CssShorthands shorthands = shorthands_;
        if (shorthands == null) {
            shorthands = CssShorthands.of(getBrowserVersion());
            shorthands_ = shorthands;
        }
        return shorthands;
    }

    private Definition getDefinition(final String name) {
        return getShorthands().getDefinition(name);
    }

    /**
     * Constructs the computed value of a shorthand out of the computed values of the longhands.
     *
     * @param definition the definition of the shorthand
     * @param name the name of the shorthand
     * @param shorthands the shorthands
     * @param getDefaultValueIfEmpty whether to return the default computed value if none of the longhands is assigned
     * @return the computed value
     */
    private String getShorthand(final Definition definition, final String name, final CssShorthands shorthands,
                final boolean getDefaultValueIfEmpty) {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }

        for (final String longhand : shorthands.getLonghands(name)) {
            if (!getStyleAttribute(shorthands.getDefinition(longhand), false).isEmpty()) {
                return shorthands.serialize(name, this::getComputedLonghand, true);
            }
        }
        return getDefaultValueIfEmpty ? definition.getDefaultComputedValue(getBrowserVersion()) : "";
    }

    /**
     * Returns the computed value of a longhand.
     *
     * @param name the name of the property
     * @return the value or the default value
     */
    @SuppressWarnings("PMD.NcssCount")
    private String getComputedLonghand(final String name) {
        switch (name) {
            case "background-color":
                return getBackgroundColor();
            case "background-image":
                return getBackgroundImage();
            case "border-bottom-color":
                return getBorderBottomColor();
            case "border-bottom-style":
                return getBorderBottomStyle();
            case "border-bottom-width":
                return getBorderBottomWidth();
            case "border-left-color":
                return getBorderLeftColor();
            case "border-left-style":
                return getBorderLeftStyle();
            case "border-left-width":
                return getBorderLeftWidth();
            case "border-right-color":
                return getBorderRightColor();
            case "border-right-style":
                return getBorderRightStyle();
            case "border-right-width":
                return getBorderRightWidth();
            case "border-top-color":
                return getBorderTopColor();
            case "border-top-style":
                return getBorderTopStyle();
            case "border-top-width":
                return getBorderTopWidth();
            case "bottom":
                return getBottom();
            case "font-family":
                return getFontFamily();
            case "font-size":
                return getFontSize();
            case "left":
                return getLeft();
            case "line-height":
                return getLineHeight();
            case "margin-bottom":
                return getMarginBottom();
            case "margin-left":
                return getMarginLeft();
            case "margin-right":
                return getMarginRight();
            case "margin-top":
                return getMarginTop();
            case "outline-width":
                return getOutlineWidth();
            case "padding-bottom":
                return getPaddingBottom();
            case "padding-left":
                return getPaddingLeft();
            case "padding-right":
                return getPaddingRight();
            case "padding-top":
                return getPaddingTop();
            case "right":
                return getRight();
            case "text-decoration-color":
                // only part of the shorthand if this is not the current color
                final String color = getStyleAttribute(Definition.TEXT_DECORATION_COLOR, false);
                return color.isEmpty() || CssShorthand.CURRENTCOLOR.equals(color)
                            ? CssShorthand.CURRENTCOLOR : toComputedColor(color);
            case "top":
                return getTop();
            default:
        }

        final String value = getStyleAttribute(getDefinition(name), true);
        if (name.endsWith("-color")) {
            return toComputedColor(value);
        }
        if (name.endsWith("-width") && name.startsWith("border-")
                || "column-rule-width".equals(name) || "row-rule-width".equals(name)) {
            return toComputedLineWidth(value);
        }
        if (name.contains("-position-x") || name.contains("-position-y")) {
            return toComputedPosition(value);
        }
        return value;
    }

    private String toComputedFontWeight(final String value) {
        switch (value) {
            case "normal":
                return "400";
            case "bold":
                return "700";
            case "bolder":
            case "lighter":
                break;
            default:
                return value;
        }

        // relative to the parent; the declaration might be inherited
        final Deque<Boolean> bolder = new ArrayDeque<>();
        int weight = 400;
        ComputedCssStyleDeclaration decl = this;
        while (decl != null) {
            final String specified = decl.getStyleAttribute(Definition.FONT_WEIGHT.getAttributeName());
            if ("bold".equals(specified)) {
                weight = 700;
                break;
            }
            if (!specified.isEmpty() && Character.isDigit(specified.charAt(0))) {
                weight = (int) Double.parseDouble(specified);
                break;
            }
            if ("bolder".equals(specified) || "lighter".equals(specified)) {
                bolder.push("bolder".equals(specified));
            }
            else if (!specified.isEmpty()) {
                break;
            }
            decl = decl.getParentComputedStyle();
        }
        for (final boolean isBolder : bolder) {
            if (isBolder) {
                weight = weight < 350 ? 400 : weight < 550 ? 700 : Math.max(weight, 900);
            }
            else {
                weight = weight < 100 ? weight : weight < 550 ? 100 : weight < 750 ? 400 : 700;
            }
        }
        return Integer.toString(weight);
    }

    private String toComputedColor(final String value) {
        if ("currentcolor".equalsIgnoreCase(value)) {
            return getColor();
        }
        if ("transparent".equalsIgnoreCase(value)) {
            return "rgba(0, 0, 0, 0)";
        }
        return CssColors.toRGBColor(value);
    }

    private static String toComputedLineWidth(final String value) {
        switch (value) {
            case "thin":
                return "1px";
            case "medium":
                return "3px";
            case "thick":
                return "5px";
            default:
                return value;
        }
    }

    /**
     * Converts the keywords of the horizontal or the vertical part of a background position.
     *
     * @param value the value (one part for every layer)
     * @return the value without keywords
     */
    private static String toComputedPosition(final String value) {
        final StringBuilder sb = new StringBuilder();
        for (final String layer : CssTokens.splitLayers(value)) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            final int blank = layer.indexOf(' ');
            final String keyword = blank == -1 ? layer : layer.substring(0, blank);
            final String offset = blank == -1 ? null : layer.substring(blank + 1);
            switch (keyword) {
                case "left":
                case "top":
                    sb.append(offset == null ? "0%" : offset);
                    break;
                case "center":
                    sb.append("50%");
                    break;
                case "right":
                case "bottom":
                    sb.append(offset == null ? "100%" : "calc(100% - " + offset + ")");
                    break;
                default:
                    sb.append(layer);
                    break;
            }
        }
        return sb.toString();
    }

    /**
     * Returns whether there are computed styles for the given element; this is not the case for elements not
     * attached to the page and for documents without a window (e.g. created by DOMParser).
     *
     * @param element the element
     * @return {@code true} if the element has computed styles
     */
    private static boolean isRendered(final DomElement element) {
        return element.isAttachedToPage() && element.getPage().getEnclosingWindow() != null;
    }

    /**
     * Internal worker to resolve inherited or default style attributes recursively without stack recursion.
     *
     * @param definition the CSS style attribute definition
     * @param getDefaultValueIfEmpty whether to fall back to the default computed value if unassigned
     * @param browserVersion the current target browser version
     * @param isDefInheritable true if the style definition is an inheritable property
     * @param queue single-element array used as a pointer queue for loop-based parent traversal
     * @return the resolved computed style attribute string
     */
    private static String getStyleAttributeWorker(final Definition definition,
                final boolean getDefaultValueIfEmpty, final BrowserVersion browserVersion,
                final boolean isDefInheritable, final ComputedCssStyleDeclaration[] queue) {
        final ComputedCssStyleDeclaration decl = queue[0];
        queue[0] = null;

        final DomElement domElem = decl.getDomElement();
        if (!isRendered(domElem)) {
            return EMPTY_FINAL;
        }

        final CssShorthands shorthands = decl.getShorthands();
        String value = decl.getLonghandValue(shorthands.getName(definition.getAttributeName()), shorthands);
        if (value.isEmpty()) {
            final DomNode parent = domElem.getParentNode();
            if (isDefInheritable && parent instanceof DomElement element) {
                final WebWindow window = domElem.getPage().getEnclosingWindow();

                queue[0] = window.getComputedStyle(element, null);
            }
            else if (getDefaultValueIfEmpty) {
                value = definition.getDefaultComputedValue(browserVersion);
            }
        }

        return value;
    }

    /**
     * Return the string, or {@code toReturnIfEmptyOrDefault}.
     *
     * @param toReturnIfEmptyOrDefault the value to return if empty or equals the {@code defaultValue}
     * @param defaultValue the default value of the string
     * @return the string, or {@code toReturnIfEmptyOrDefault}
     */
    private String getStyleAttribute(final Definition definition, final String toReturnIfEmptyOrDefault,
            final String defaultValue) {
        final DomElement domElement = getDomElement();

        if (!isRendered(domElement)) {
            return EMPTY_FINAL;
        }

        final boolean isDefInheritable = INHERITABLE_DEFINITIONS.contains(definition);

        // to make the fuzzer happy the recursion was removed
        final BrowserVersion browserVersion = domElement.getPage().getWebClient().getBrowserVersion();
        final ComputedCssStyleDeclaration[] queue = {this};
        String value = null;
        while (queue[0] != null) {
            value = getStyleAttributeWorker(definition, false, browserVersion, isDefInheritable, queue);
        }

        if (value == null || value.isEmpty() || value.equals(defaultValue)) {
            return toReturnIfEmptyOrDefault;
        }

        return value;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setCssText(final String value) {
        // read only
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setStyleAttribute(final String name, final String newValue, final String important) {
        // read only
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String removeStyleAttribute(final String name) {
        // read only
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getLength() {
        return elementStyleDeclaration_.getLength();
    }

    /**
     * Returns the width.
     *
     * @return the width
     */
    @Override
    public String getWidth() {
        if (NONE.equals(getDisplay())) {
            return AUTO;
        }

        final DomElement domElem = getDomElement();
        if (!isRendered(domElem)) {
            return "";
        }

        final int windowWidth = domElem.getPage().getEnclosingWindow().getInnerWidth();
        final String width = CssPixelValueConverter.pixelString(domElem,
                style -> {
                    final String value = style.getStyleAttribute(Definition.WIDTH, true);
                    if (StringUtils.isEmptyOrNull(value)) {
                        final String position = getStyleAttribute(Definition.POSITION, true);
                        if (ABSOLUTE.equals(position) || FIXED.equals(position)) {
                            final String content = getLayoutText(domElem);
                            // do this only for small content
                            // at least for empty div's this is more correct
                            if (null != content && content.length() < 13) {
                                return (content.length() * 7) + "px";
                            }
                        }

                        int windowDefaultValue = windowWidth;
                        if (domElem instanceof HtmlBody) {
                            windowDefaultValue -= 16;
                        }
                        return windowDefaultValue + "px";
                    }
                    else if (AUTO.equals(value)) {
                        int windowDefaultValue = windowWidth;
                        if (domElem instanceof HtmlBody) {
                            windowDefaultValue -= 16;
                        }
                        return windowDefaultValue + "px";
                    }

                    return value;
                },
                () -> 0,
                () -> windowWidth);
        // e.g. calc() may result in a negative value; the width is never negative
        return width.startsWith("-") ? "0px" : width;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String item(final int index) {
        return elementStyleDeclaration_.item(index);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AbstractCSSRuleImpl getParentRule() {
        return elementStyleDeclaration_.getParentRule();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public StyleElement getStyleElement(final String name) {
        final CssShorthands shorthands = getShorthands();
        final String realName = shorthands.getName(name);
        if (shorthands.isShorthand(realName)) {
            return CssDeclarations.get(elementStyleDeclaration_.getStyleMap(), realName, getBrowserVersion());
        }
        return getLonghand(realName, shorthands);
    }

    private StyleElement getLonghand(final String name, final CssShorthands shorthands) {
        final String physicalName = getPhysicalName(name);
        final StyleElement element = getCascadedStyleElement(physicalName, shorthands);
        if (element == null || getCssWideKeyword(element.getValue()) == null) {
            return element;
        }
        return resolveCssWideKeyword(physicalName, element);
    }

    private String getLonghandValue(final String name, final CssShorthands shorthands) {
        final StyleElement element = getLonghand(name, shorthands);
        if (element != null && element.getValue() != null) {
            return normalizeCase(element.getName(), element.getValue());
        }
        return "";
    }

    /**
     * Returns the name of the property storing the value; flow relative properties
     * (e.g. {@code margin-inline-start}) are replaced.
     *
     * @param name the name of the property
     * @return the name
     */
    private String getPhysicalName(final String name) {
        final CssLogicalProperties.Physical physical = CssLogicalProperties.getPhysical(name);
        if (physical == null) {
            return name;
        }
        return isRtl() ? physical.rtl() : physical.ltr();
    }

    private boolean isRtl() {
        return "rtl".equalsIgnoreCase(getStyleAttribute(Definition.DIRECTION, true));
    }

    /**
     * Returns the cascaded style element (inline style, style sheets and defaults) for the given name;
     * CSS-wide keywords are not resolved.
     * @param name the name of the (physical) longhand
     * @param shorthands the shorthands
     * @return the cascaded style element or {@code null}
     */
    private StyleElement getCascadedStyleElement(final String name, final CssShorthands shorthands) {
        final Map<String, StyleElement> inline = elementStyleDeclaration_.getStyleMap();
        StyleElement existent = inline.isEmpty() ? null : CssDeclarations.getLonghand(inline, name, shorthands);
        StyleElement localStyleMod = getLocalModification(name);

        final CssLogicalProperties.Logical logical = CssLogicalProperties.getLogical(name);
        if (logical != null) {
            // the flow relative property (e.g. margin-inline-start) is another name for the same value
            if (inline.containsKey(logical.ltr()) || inline.containsKey(logical.rtl())
                    || localModifications_.containsKey(logical.ltr())
                    || localModifications_.containsKey(logical.rtl())) {
                final String logicalName = isRtl() ? logical.rtl() : logical.ltr();
                existent = max(existent, inline.get(logicalName));
                localStyleMod = max(localStyleMod, localModifications_.get(logicalName));
            }
        }

        final StyleElement cascaded = cascade(existent, localStyleMod);
        if (cascaded instanceof PendingStyleElement pending) {
            return resolve(pending);
        }
        return cascaded;
    }

    private static StyleElement max(final StyleElement first, final StyleElement second) {
        return StyleElement.compareToByImportanceAndSpecificity(first, second) < 0 ? second : first;
    }

    /**
     * Returns the style element defined by the style sheets (or the default one) for the given name.
     * @param name the name of the style attribute
     * @return the style element or {@code null}
     */
    private StyleElement getLocalModification(final String name) {
        if (localModifications_.isEmpty()) {
            return null;
        }
        final StyleElement element = localModifications_.get(name);
        final StyleElement all = localModifications_.get(CssShorthands.ALL);
        if (all != null && CssDeclarations.isPartOfAll(name)) {
            return max(element, all);
        }
        return element;
    }

    private static StyleElement cascade(final StyleElement existent, final StyleElement localStyleMod) {
        // the style attribute is like an own layer above the style sheets;
        // 'revert-layer' there rolls back to the value from the style sheets
        if (existent != null && REVERT_LAYER.equals(getCssWideKeyword(existent.getValue()))) {
            return localStyleMod;
        }

        if (localStyleMod == null) {
            return existent;
        }

        if (existent == null) {
            // Local modifications represent either default style elements or style elements
            // defined in stylesheets; either way, they shouldn't overwrite any style
            // elements derived directly from the HTML element's "style" attribute.
            return localStyleMod;
        }

        // replace if !IMPORTANT
        if (StyleElement.PRIORITY_IMPORTANT.equals(localStyleMod.getPriority())) {
            if (existent.isImportant()) {
                if (existent.getSpecificity().compareTo(localStyleMod.getSpecificity()) < 0) {
                    return localStyleMod;
                }
            }
            else {
                return localStyleMod;
            }
        }
        return existent;
    }

    /**
     * Splits a shorthand having a value with functions like {@code var()}; done at computed value time because
     * the values of the custom properties are not available before.
     *
     * @param pending the style element
     * @return the style element with the value of the longhand
     */
    private StyleElement resolve(final PendingStyleElement pending) {
        String value = null;
        if (CssShorthand.Font.isSystemFont(pending.getShorthandValue())) {
            value = CssShorthand.Font.getSystemFontValue(pending.getName(), hasFeature(CSS_COMPUTED_SHORTHAND_FULL));
        }
        else {
            final String text = new CssVariables(this::getCustomProperty).substitute(pending.getShorthandValue());
            if (text != null) {
                value = getShorthands()
                            .expand(pending.getShorthand(), text, false).get(pending.getName());
            }
        }
        // invalid at computed-value time is the same as 'unset'
        return new StyleElement(pending.getName(), value == null ? UNSET : value,
                pending.getPriority(), pending.getSpecificity(), pending.getIndex());
    }

    /**
     * Returns the value of a custom property; these ones are inherited.
     *
     * @param name the name of the custom property ({@code --name})
     * @return the value or {@code null} if there is no value
     */
    private String getCustomProperty(final String name) {
        ComputedCssStyleDeclaration decl = this;
        while (decl != null) {
            final StyleElement element = cascade(decl.elementStyleDeclaration_.getStyleMap().get(name),
                                                    decl.localModifications_.get(name));
            if (element != null) {
                final String keyword = getCssWideKeyword(element.getValue());
                if (keyword == null) {
                    return element.getValue();
                }
                if (INITIAL.equals(keyword)) {
                    return null;
                }
            }
            decl = decl.getParentComputedStyle();
        }
        return null;
    }

    /**
     * Resolves the CSS-wide keywords ({@code inherit}, {@code initial}, {@code unset},
     * {@code revert} and {@code revert-layer}).
     * Walks up the tree in a loop (no recursion) as long as the value is inherited.
     *
     * @param name the name of the style attribute
     * @param element the cascaded style element of this declaration having a CSS-wide keyword as value
     * @return the resolved style element or {@code null} if the value is the same as an unspecified one
     */
    private StyleElement resolveCssWideKeyword(final String name, final StyleElement element) {
        if (!isRendered(getDomElement())) {
            return element;
        }

        final CssShorthands shorthands = getShorthands();
        final boolean inherited = INHERITED_PROPERTY_NAMES.contains(name);
        ComputedCssStyleDeclaration decl = this;
        StyleElement current = element;
        while (true) {
            if (current == null) {
                // an ancestor without a value for this property
                if (inherited) {
                    // inherit further from the parent
                    decl = decl.getParentComputedStyle();
                    if (decl == null) {
                        return null;
                    }
                    current = decl.getCascadedStyleElement(name, shorthands);
                    continue;
                }
                return withValue(element, decl.getUnspecifiedValue(name));
            }

            final String keyword = getCssWideKeyword(current.getValue());
            if (keyword == null) {
                return decl == this ? current : withValue(element, current.getValue());
            }

            if (INITIAL.equals(keyword) || (UNSET.equals(keyword) && !inherited)) {
                return withValue(element, getInitialValue(name));
            }

            if (REVERT.equals(keyword) || REVERT_LAYER.equals(keyword)) {
                // there are no user style sheets; revert to the user agent style
                final StyleElement uaDefault = decl.uaDefaults_.get(name);
                if (uaDefault != null) {
                    return withValue(element, uaDefault.getValue());
                }
                if (!inherited) {
                    if (Definition.DISPLAY.getAttributeName().equals(name)) {
                        // the user agent display; presentational hints (hidden attribute) are reverted also
                        return withValue(element, decl.getDefaultDisplay(false));
                    }
                    // the default value of the element itself
                    return decl == this ? null : withValue(element, decl.getUnspecifiedValue(name));
                }
            }

            // inherit (and unset/revert for inherited properties)
            final ComputedCssStyleDeclaration parent = decl.getParentComputedStyle();
            if (parent == null) {
                // the root element inherits the initial value
                return withValue(element, getInitialValue(name));
            }
            decl = parent;
            current = decl.getCascadedStyleElement(name, shorthands);
        }
    }

    /**
     * Returns the value of a non-inherited property of this element if there is no cascaded value.
     * @param name the name of the style attribute
     * @return the value or {@code null}
     */
    private String getUnspecifiedValue(final String name) {
        final StyleElement uaDefault = uaDefaults_.get(name);
        if (uaDefault != null) {
            return uaDefault.getValue();
        }
        if (Definition.DISPLAY.getAttributeName().equals(name)) {
            // the default display depends on the element
            return getDisplay();
        }
        return null;
    }

    /**
     * Returns the initial value of the given property (computed form).
     * @param name the name of the style attribute
     * @return the initial value or {@code null} if this is the same as an unspecified value
     */
    private String getInitialValue(final String name) {
        if (INITIAL_VALUES.containsKey(name)) {
            final String value = INITIAL_VALUES.get(name);
            return value.isEmpty() ? null : value;
        }

        final Definition definition = getDefinition(name);
        if (definition != null) {
            final String value = definition.getDefaultComputedValue(getBrowserVersion());
            if (!StringUtils.isEmptyOrNull(value)) {
                return value;
            }
        }
        return null;
    }

    private ComputedCssStyleDeclaration getParentComputedStyle() {
        final DomElement domElem = getDomElement();
        if (domElem.getParentNode() instanceof DomElement parent) {
            return domElem.getPage().getEnclosingWindow().getComputedStyle(parent, null);
        }
        return null;
    }

    private static StyleElement withValue(final StyleElement element, final String value) {
        if (value == null) {
            return null;
        }
        return new StyleElement(element.getName(), value, element.getPriority(), element.getSpecificity());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public StyleElement getStyleElementCaseInSensitive(final String name) {
        return elementStyleDeclaration_.getStyleElementCaseInSensitive(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, StyleElement> getStyleMap() {
        return elementStyleDeclaration_.getStyleMap();
    }

    /**
     * Returns the {@link DomElement} the backing {@link ElementCssStyleDeclaration}
     * is associated with.
     *
     * @return the {@link DomElement} the backing {@link ElementCssStyleDeclaration}
     *         is associated with
     */
    public DomElement getDomElement() {
        return elementStyleDeclaration_.getDomElement();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBackgroundAttachment() {
        return defaultIfEmpty(super.getBackgroundAttachment(), Definition.BACKGROUND_ATTACHMENT);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBackgroundColor() {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }

        final String value = super.getBackgroundColor();
        if (StringUtils.isEmptyOrNull(value)) {
            return Definition.BACKGROUND_COLOR.getDefaultComputedValue(getBrowserVersion());
        }
        return toComputedColor(value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBackgroundImage() {
        final String image = defaultIfEmpty(super.getBackgroundImage(), Definition.BACKGROUND_IMAGE);
        if (!image.startsWith("url(\"") || !image.endsWith("\")") || image.indexOf('"', 5) != image.length() - 2) {
            return image;
        }
        try {
            final HtmlPage page = getDomElement().getHtmlPageOrNull();
            // like the browsers: the url is resolved and encoded (e.g. 'img .png' -> 'img%20.png')
            final URL url = UrlUtils.encodeUrl(
                    page.getFullyQualifiedUrl(image.substring(5, image.length() - 2)), page.getCharset(),
                    page.getWebClient().getBrowserVersion());
            return "url(\"" + url + "\")";
        }
        catch (final Exception ignored) {
            return image;
        }
    }

    /**
     * Gets the {@code backgroundPosition} style attribute.
     * @return the style attribute
     */
    @Override
    public String getBackgroundPosition() {
        return getStyleAttribute(Definition.BACKGROUND_POSITION, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBackgroundRepeat() {
        return defaultIfEmpty(super.getBackgroundRepeat(), Definition.BACKGROUND_REPEAT);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBlockSize() {
        if (NONE.equals(getDisplay())) {
            return defaultIfEmpty(super.getBlockSize(), Definition.BLOCK_SIZE);
        }

        final DomElement domElem = getDomElement();
        if (!isRendered(domElem)) {
            return defaultIfEmpty(super.getBlockSize(), Definition.BLOCK_SIZE);
        }

        return CssPixelValueConverter.pixelString(domElem,
                style -> {
                    final String value = style.getStyleAttribute(Definition.HEIGHT, true);
                    if (StringUtils.isEmptyOrNull(value)) {
                        final String content = getLayoutText(domElem);
                        // do this only for small content
                        // at least for empty div's this is more correct
                        if (content == null) {
                            return "0px";
                        }
                        return calculateIntrinsicHeight(domElem) + "px";
                    }
                    return value;
                },
                () -> 0,
                () -> 0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderBottomColor() {
        return getBorderColor(super.getBorderBottomColor());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderBottomStyle() {
        return defaultIfEmpty(super.getBorderBottomStyle(), NONE, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderBottomWidth() {
        return getBorderWidth(super.getBorderBottomWidth(), getBorderBottomStyle());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderLeftColor() {
        return getBorderColor(super.getBorderLeftColor());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderLeftStyle() {
        return defaultIfEmpty(super.getBorderLeftStyle(), NONE, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderLeftWidth() {
        return getBorderWidth(super.getBorderLeftWidth(), getBorderLeftStyle());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderRightColor() {
        return getBorderColor(super.getBorderRightColor());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderRightStyle() {
        return defaultIfEmpty(super.getBorderRightStyle(), NONE, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderRightWidth() {
        return getBorderWidth(super.getBorderRightWidth(), getBorderRightStyle());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderTopColor() {
        return getBorderColor(super.getBorderTopColor());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderTopStyle() {
        return defaultIfEmpty(super.getBorderTopStyle(), NONE, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBorderTopWidth() {
        return getBorderWidth(super.getBorderTopWidth(), getBorderTopStyle());
    }

    private String getBorderColor(final String color) {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }
        return color.isEmpty() ? getColor() : toComputedColor(color);
    }

    private String getBorderWidth(final String width, final String style) {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }
        // there is no border without a style
        if (NONE.equals(style) || "hidden".equals(style)) {
            return "0px";
        }
        return pixelString(toComputedLineWidth(width.isEmpty() ? "medium" : width));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBottom() {
        return getStyleAttribute(Definition.BOTTOM, AUTO, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getColor() {
        ComputedCssStyleDeclaration decl = this;
        String value = decl.getStyleAttribute(Definition.COLOR, "rgb(0, 0, 0)", null);
        while (CssShorthand.CURRENTCOLOR.equals(value)) {
            // the current color is the color of the parent
            decl = decl.getParentComputedStyle();
            value = decl == null ? "rgb(0, 0, 0)" : decl.getStyleAttribute(Definition.COLOR, "rgb(0, 0, 0)", null);
        }
        return CssColors.toRGBColor(value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCssFloat() {
        return defaultIfEmpty(super.getCssFloat(), Definition.CSS_FLOAT);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDisplay() {
        final DomElement domElem = getDomElement();
        if (!isRendered(domElem)) {
            return "";
        }

        // don't use defaultIfEmpty for performance
        // (no need to calculate the default if not empty)
        final String value = getLonghandValue(Definition.DISPLAY.getAttributeName(), getShorthands());
        if (StringUtils.isEmptyOrNull(value)) {
            return getDefaultDisplay(true);
        }

        return value;
    }

    /**
     * Returns the default display of the element.
     * @param includeHidden whether to respect the hidden attribute; the hidden attribute
     *        is a presentational hint (author level), 'revert' ignores it
     * @return the default display
     */
    private String getDefaultDisplay(final boolean includeHidden) {
        if (!(getDomElement() instanceof HtmlElement htmlElem)) {
            return "";
        }
        // the hidden attribute is like a default style 'display: none';
        // an explicit display style wins
        if (includeHidden && htmlElem.isHidden()) {
            return DisplayStyle.NONE.value();
        }
        if (htmlElem.isClosedPopover()) {
            return DisplayStyle.NONE.value();
        }
        if (htmlElem.isPopoverOpen()) {
            // the default style is position: fixed
            return DisplayStyle.BLOCK.value();
        }
        // like the default style 'dialog:not([open]) { display: none; }'
        if (htmlElem instanceof HtmlDialog dialog) {
            return dialog.isOpen() ? DisplayStyle.BLOCK.value() : DisplayStyle.NONE.value();
        }
        return htmlElem.getDefaultStyleDisplay().value();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getFont() {
        final DomElement domElem = getDomElement();
        if (isRendered(domElem)) {
            return getStyleAttribute(Definition.FONT, true);
        }
        return "";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getFontFamily() {
        return getStyleAttribute(Definition.FONT_FAMILY, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getFontSize() {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }
        return toPixelString(getFontSizeInPixels());
    }

    /**
     * Returns the computed font size in pixels. Relative values (e.g. {@code em}, {@code %},
     * {@code smaller}) are resolved against the computed font size of the parent element
     * (walking up the tree in a loop up to the first absolute value, no recursion).
     *
     * @return the font size in pixels
     */
    public double getFontSizeInPixels() {
        // not cached, the computed style is live
        // collect the relative values up to the first element with an absolute (or already known) size
        final List<ComputedCssStyleDeclaration> relativeDecls = new ArrayList<>();
        final List<String> relativeValues = new ArrayList<>();
        double size = MEDIUM_FONT_SIZE;
        ComputedCssStyleDeclaration decl = this;
        while (decl != null) {
            final String specified = decl.getSpecifiedFontSize();
            if (specified != null) {
                final double absolute = absoluteFontSize(specified);
                if (!Double.isNaN(absolute)) {
                    size = absolute;
                    break;
                }
                relativeDecls.add(decl);
                relativeValues.add(specified);
            }
            decl = decl.getParentComputedStyle();
        }

        for (int i = relativeValues.size() - 1; i >= 0; i--) {
            size = relativeDecls.get(i).applyRelativeFontSize(relativeValues.get(i), size);
        }
        return size;
    }

    /**
     * Returns the specified font size of this element (inline style, style sheets or the default style);
     * {@code null} if the font size is inherited.
     * @return the specified font size or {@code null}
     */
    private String getSpecifiedFontSize() {
        final StyleElement element = getCascadedStyleElement(Definition.FONT_SIZE.getAttributeName(),
                                                                getShorthands());
        if (element == null || element.getValue() == null) {
            return null;
        }

        final String value = StringUtils.toRootLowerCase(element.getValue().trim());
        if (value.isEmpty()) {
            return null;
        }

        final String keyword = getCssWideKeyword(value);
        if (keyword == null) {
            return value;
        }
        if (INITIAL.equals(keyword)) {
            return "medium";
        }
        if (REVERT.equals(keyword) || REVERT_LAYER.equals(keyword)) {
            final StyleElement uaDefault = uaDefaults_.get(Definition.FONT_SIZE.getAttributeName());
            return uaDefault == null ? null : uaDefault.getValue();
        }
        // inherit and unset (font-size is inherited)
        return null;
    }

    /**
     * Returns the size in pixels for absolute font size values.
     * @param value the (lower case) font size value
     * @return the size in pixels or {@code NaN} if the value is relative to the parent font size
     */
    private static double absoluteFontSize(final String value) {
        final Double keywordSize = FONT_SIZE_KEYWORDS.get(value);
        if (keywordSize != null) {
            return keywordSize;
        }
        if ("smaller".equals(value) || "larger".equals(value)
                || FONT_SIZE_RELATIVE.matcher(value).matches()) {
            return Double.NaN;
        }
        final Matcher matcher = FONT_SIZE_PIXELS.matcher(value);
        if (matcher.matches()) {
            return Double.parseDouble(matcher.group(1));
        }
        // other units, viewport units and math functions
        return CssPixelValueConverter.pixelValue(value);
    }

    /**
     * Applies the relative font size of this element to the font size of the parent.
     * @param value the (lower case) relative font size value
     * @param parentSize the font size of the parent in pixels
     * @return the font size in pixels
     */
    private double applyRelativeFontSize(final String value, final double parentSize) {
        if ("smaller".equals(value)) {
            return parentSize / FONT_SIZE_SCALE;
        }
        if ("larger".equals(value)) {
            return parentSize * FONT_SIZE_SCALE;
        }

        final Matcher matcher = FONT_SIZE_RELATIVE.matcher(value);
        if (!matcher.matches()) {
            return parentSize;
        }
        final double number = Double.parseDouble(matcher.group(1));
        switch (matcher.group(2)) {
            case "%":
                return parentSize * number / 100;
            case "ex":
            case "ch":
                // approximation, half of the font size
                return parentSize * number / 2;
            case "rem":
                return getRootFontSize() * number;
            default:
                return parentSize * number;
        }
    }

    private double getRootFontSize() {
        final DomElement root = getDomElement().getPage().getDocumentElement();
        if (root == null || root == getDomElement()) {
            // rem at the root element refers to the initial value
            return MEDIUM_FONT_SIZE;
        }
        return getDomElement().getPage().getEnclosingWindow().getComputedStyle(root, null).getFontSizeInPixels();
    }

    /**
     * Formats the pixel value like the browsers (at most 6 significant digits).
     * @param pixels the pixel value
     * @return the formatted value
     */
    private static String toPixelString(final double pixels) {
        final BigDecimal decimal = new BigDecimal(pixels).round(new MathContext(6)).stripTrailingZeros();
        return decimal.toPlainString() + "px";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getLineHeight() {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }

        ComputedCssStyleDeclaration decl = this;
        while (decl != null) {
            final String value = decl.getStyleAttribute(Definition.LINE_HEIGHT.getAttributeName());
            if (!value.isEmpty()) {
                if (CssTokens.isPlainNumber(value)) {
                    // the number is inherited and not the result
                    return toPixelString(Double.parseDouble(value) * getFontSizeInPixels());
                }
                final Matcher matcher = FONT_SIZE_RELATIVE.matcher(value);
                if (matcher.matches()) {
                    return toPixelString(decl.applyRelativeFontSize(value, decl.getFontSizeInPixels()));
                }
                return value;
            }
            decl = decl.getParentComputedStyle();
        }
        return Definition.LINE_HEIGHT.getDefaultComputedValue(getBrowserVersion());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getHeight() {
        if (NONE.equals(getDisplay())) {
            return AUTO;
        }

        final DomElement elem = getDomElement();
        if (!isRendered(elem)) {
            return "";
        }

        final ComputedCssStyleDeclaration style = elem.getPage().getEnclosingWindow().getComputedStyle(elem, null);
        final String styleValue = style.getStyleAttribute(Definition.HEIGHT, true);

        if (styleValue == null || styleValue.isEmpty() || AUTO.equals(styleValue) || styleValue.endsWith("%")
                || CssMathFunctionEvaluator.isMathFunction(styleValue)) {
            return style.getCalculatedHeight(false, false) + "px";
        }

        if (styleValue.endsWith("px")) {
            return styleValue;
        }

        return CssPixelValueConverter.pixelValue(styleValue) + "px";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getLeft() {
        if (NONE.equals(getDisplay())) {
            return AUTO;
        }

        final DomElement elem = getDomElement();
        if (!isRendered(elem)) {
            return "";
        }

        final String superLeft = super.getLeft();
        if (!superLeft.endsWith("%")) {
            return defaultIfEmpty(superLeft, AUTO, null);
        }

        return CssPixelValueConverter.pixelString(elem,
                style -> {
                    if (style.getDomElement() == elem) {
                        return style.getStyleAttribute(Definition.LEFT, true);
                    }
                    return style.getStyleAttribute(Definition.WIDTH, true);
                },
                () -> 0,
                () -> 0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getLetterSpacing() {
        return defaultIfEmpty(super.getLetterSpacing(), "normal", null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMargin() {
        return defaultIfEmpty(super.getMargin(), Definition.MARGIN, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMarginBottom() {
        return pixelString(defaultIfEmpty(super.getMarginBottom(), "0px", null));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMarginLeft() {
        return getMarginX(super.getMarginLeft(), Definition.MARGIN_LEFT);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMarginRight() {
        return getMarginX(super.getMarginRight(), Definition.MARGIN_RIGHT);
    }

    private String getMarginX(final String superMarginX, final Definition definition) {
        if (!superMarginX.endsWith("%")) {
            return pixelString(defaultIfEmpty(superMarginX, "0px", null));
        }
        final DomElement element = getDomElement();
        if (!isRendered(element)) {
            return "";
        }

        final int windowWidth = element.getPage().getEnclosingWindow().getInnerWidth();
        return CssPixelValueConverter.pixelString(element,
                style -> {
                    if (style.getDomElement() == element) {
                        return style.getStyleAttribute(definition, true);
                    }
                    return style.getStyleAttribute(Definition.WIDTH, true);
                },
                () -> 0,
                () -> windowWidth);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMarginTop() {
        return pixelString(defaultIfEmpty(super.getMarginTop(), "0px", null));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMaxHeight() {
        return defaultIfEmpty(super.getMaxHeight(), NONE, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMaxWidth() {
        return defaultIfEmpty(super.getMaxWidth(), NONE, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMinHeight() {
        return defaultIfEmpty(super.getMinHeight(), "0px", null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getMinWidth() {
        return defaultIfEmpty(super.getMinWidth(), "0px", null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getOpacity() {
        return defaultIfEmpty(super.getOpacity(), "1", null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getOrphans() {
        return defaultIfEmpty(super.getOrphans(), Definition.ORPHANS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getOutlineWidth() {
        return defaultIfEmpty(super.getOutlineWidth(), "0px", null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPadding() {
        return defaultIfEmpty(super.getPadding(), Definition.PADDING, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPaddingBottom() {
        return pixelString(defaultIfEmpty(super.getPaddingBottom(), "0px", null));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPaddingLeft() {
        return pixelString(defaultIfEmpty(super.getPaddingLeft(), "0px", null));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPaddingRight() {
        return pixelString(defaultIfEmpty(super.getPaddingRight(), "0px", null));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPaddingTop() {
        return pixelString(defaultIfEmpty(super.getPaddingTop(), "0px", null));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRight() {
        return defaultIfEmpty(super.getRight(), AUTO, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTextIndent() {
        return defaultIfEmpty(super.getTextIndent(), "0px", null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTop() {
        if (NONE.equals(getDisplay())) {
            return AUTO;
        }

        final DomElement elem = getDomElement();
        if (!isRendered(elem)) {
            return "";
        }

        final String superTop = super.getTop();
        if (!superTop.endsWith("%")) {
            return defaultIfEmpty(superTop, Definition.TOP);
        }

        return CssPixelValueConverter.pixelString(elem,
                style -> {
                    if (style.getDomElement() == elem) {
                        return style.getStyleAttribute(Definition.TOP, true);
                    }
                    return style.getStyleAttribute(Definition.HEIGHT, true);
                },
                () -> 0,
                () -> 0);
    }

    /**
     * Returns the computed top (Y coordinate), relative to the node's parent's top edge.
     * @param includeMargin whether or not to take the margin into account in the calculation
     * @param includeBorder whether or not to take the border into account in the calculation
     * @param includePadding whether or not to take the padding into account in the calculation
     * @return the computed top (Y coordinate), relative to the node's parent's top edge
     */
    public int getTop(final boolean includeMargin, final boolean includeBorder, final boolean includePadding) {
        final Integer cachedTop = getCachedTop();

        int top = 0;
        if (cachedTop == Integer.MIN_VALUE) {
            final String position = getPosition();
            if (ABSOLUTE.equals(position) || FIXED.equals(position)) {
                top = getTopForAbsolutePosition();
            }
            else if (getDomElement() instanceof HtmlTableCell) {
                top = 0;
            }
            else {
                // Calculate the vertical displacement caused by *previous* siblings.
                DomNode prev = getDomElement().getPreviousSibling();
                boolean prevHadComputedTop = false;
                while (prev != null && !prevHadComputedTop) {
                    if (prev instanceof HtmlElement) {
                        final ComputedCssStyleDeclaration style =
                                prev.getPage().getEnclosingWindow().getComputedStyle((DomElement) prev, null);

                        // only previous block elements are counting
                        final String display = style.getDisplay();
                        if (isBlock(display)) {
                            int prevTop = 0;
                            final Integer eCachedTop = style.getCachedTop();
                            if (eCachedTop == Integer.MIN_VALUE) {
                                final String prevPosition = style.getPosition();
                                if (ABSOLUTE.equals(prevPosition) || FIXED.equals(prevPosition)) {
                                    prevTop += style.getTopForAbsolutePosition();
                                }
                                else {
                                    if (RELATIVE.equals(prevPosition)) {
                                        final String t = style.getTop();
                                        prevTop += CssPixelValueConverter.pixelValue(t);
                                    }
                                }
                            }
                            else {
                                prevHadComputedTop = true;
                                prevTop += eCachedTop.intValue();
                            }
                            prevTop += style.getCalculatedHeight(true, true);
                            final int margin = CssPixelValueConverter.pixelValue(style.getMarginTop());
                            prevTop += margin;
                            top += prevTop;
                        }
                    }
                    prev = prev.getPreviousSibling();
                }
                // If the position is relative, we also need to add the specified "top" displacement.
                if (RELATIVE.equals(position)) {
                    final String t = getTop();
                    top += CssPixelValueConverter.pixelValue(t);
                }
            }
            setCachedTop(top);
        }
        else {
            top = cachedTop;
        }

        if (includeMargin) {
            final int margin = CssPixelValueConverter.pixelValue(getMarginTop());
            top += margin;
        }

        if (includeBorder) {
            final int border = CssPixelValueConverter.pixelValue(getBorderTopWidth());
            top += border;
        }

        if (includePadding) {
            final int padding = getPaddingTopValue();
            top += padding;
        }

        return top;
    }

    private static boolean isBlock(final String display) {
        return display != null
                && !INLINE.equals(display)
                && !NONE.equals(display);
    }

    /**
     * Returns the CSS {@code top} attribute, replacing inherited values with the actual parent values.
     * @return the CSS {@code top} attribute, replacing inherited values with the actual parent values
     * @deprecated as of version 6.0.0; use {@link #getTop()} instead,
     *             the CSS-wide keywords (e.g. {@code inherit}) are resolved by the computed style
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public String getTopWithInheritance() {
        String top = getTop();
        if (INHERIT.equals(top)) {
            final HtmlElement parent = (HtmlElement) getDomElement().getParentNode();
            if (parent == null) {
                top = AUTO;
            }
            else {
                final ComputedCssStyleDeclaration style =
                        parent.getPage().getEnclosingWindow().getComputedStyle(parent, null);
                top = style.getTopWithInheritance();
            }
        }
        return top;
    }

    /**
     * Returns the CSS {@code bottom} attribute, replacing inherited values with the actual parent values.
     * @return the CSS {@code bottom} attribute, replacing inherited values with the actual parent values
     * @deprecated as of version 6.0.0; use {@link #getBottom()} instead,
     *             the CSS-wide keywords (e.g. {@code inherit}) are resolved by the computed style
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public String getBottomWithInheritance() {
        String bottom = getBottom();
        if (INHERIT.equals(bottom)) {
            final DomNode parent = getDomElement().getParentNode();
            if (parent == null) {
                bottom = AUTO;
            }
            else {
                final ComputedCssStyleDeclaration style =
                        parent.getPage().getEnclosingWindow().getComputedStyle((DomElement) parent, null);
                bottom = style.getBottomWithInheritance();
            }
        }
        return bottom;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getVerticalAlign() {
        return defaultIfEmpty(super.getVerticalAlign(), "baseline", null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getWidows() {
        return defaultIfEmpty(super.getWidows(), Definition.WIDOWS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getWordSpacing() {
        return defaultIfEmpty(super.getWordSpacing(), Definition.WORD_SPACING);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getZIndex() {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }

        final String response = super.getZIndex();
        if (response.isEmpty()) {
            return AUTO;
        }
        return response;
    }

    /**
     * Gets the left margin of the element.
     * @return the value in pixels
     */
    public int getMarginLeftValue() {
        return CssPixelValueConverter.pixelValue(getMarginLeft());
    }

    /**
     * Gets the right margin of the element.
     * @return the value in pixels
     */
    public int getMarginRightValue() {
        return CssPixelValueConverter.pixelValue(getMarginRight());
    }

    /**
     * Gets the top margin of the element.
     * @return the value in pixels
     */
    public int getMarginTopValue() {
        return CssPixelValueConverter.pixelValue(getMarginTop());
    }

    /**
     * Gets the bottom margin of the element.
     * @return the value in pixels
     */
    public int getMarginBottomValue() {
        return CssPixelValueConverter.pixelValue(getMarginBottom());
    }

    /**
     * Returns the computed left (X coordinate), relative to the node's parent's left edge.
     * @param includeMargin whether or not to take the margin into account in the calculation
     * @param includeBorder whether or not to take the border into account in the calculation
     * @param includePadding whether or not to take the padding into account in the calculation
     * @return the computed left (X coordinate), relative to the node's parent's left edge
     */
    public int getLeft(final boolean includeMargin, final boolean includeBorder, final boolean includePadding) {
        final String p = getPosition();
        final String l = getLeft();
        final String r = getRight();

        int left;
        if ((ABSOLUTE.equals(p) || FIXED.equals(p)) && !AUTO.equals(l)) {
            // No need to calculate displacement caused by sibling nodes.
            left = CssPixelValueConverter.pixelValue(l);
        }
        else if ((ABSOLUTE.equals(p) || FIXED.equals(p)) && !AUTO.equals(r)) {
            // Need to calculate the horizontal displacement caused by *all* siblings.
            final DomNode parent = getDomElement().getParentNode();
            final int parentWidth;
            if (parent == null) {
                parentWidth = getDomElement().getPage().getEnclosingWindow().getInnerWidth();
            }
            else if (parent instanceof Page page) {
                parentWidth = page.getEnclosingWindow().getInnerWidth();
            }
            else {
                final ComputedCssStyleDeclaration parentStyle =
                        parent.getPage().getEnclosingWindow().getComputedStyle((DomElement) parent, null);
                parentWidth = parentStyle.getCalculatedWidth(false, false);
            }
            left = parentWidth - CssPixelValueConverter.pixelValue(r);
        }
        else if (FIXED.equals(p) && !AUTO.equals(r)) {
            final DomElement e = getDomElement();
            final WebWindow win = e.getPage().getEnclosingWindow();
            final ComputedCssStyleDeclaration style = win.getComputedStyle(e, null);

            final DomNode parent = e.getParentNode();
            final int parentWidth;
            if (parent == null) {
                parentWidth = win.getInnerWidth();
            }
            else {
                final ComputedCssStyleDeclaration parentStyle = win.getComputedStyle((DomElement) parent, null);
                parentWidth = CssPixelValueConverter.pixelValue(parentStyle.getWidth())
                                - CssPixelValueConverter.pixelValue(style.getWidth());
            }
            left = parentWidth - CssPixelValueConverter.pixelValue(r);
        }
        else if (FIXED.equals(p) && AUTO.equals(l)) {
            // Fixed to the location at which the browser puts it via normal element flowing.
            final DomNode parent = getDomElement().getParentNode();
            if (parent == null || parent instanceof Page) {
                left = 0;
            }
            else {
                final ComputedCssStyleDeclaration style =
                        parent.getPage().getEnclosingWindow().getComputedStyle((DomElement) parent, null);
                left = CssPixelValueConverter.pixelValue(style.getLeft());
            }
        }
        else if (STATIC.equals(p)) {
            // We need to calculate the horizontal displacement caused by *previous* siblings.
            left = 0;
            DomNode prev = getDomElement().getPreviousSibling();
            while (prev != null) {
                if (prev instanceof HtmlElement) {
                    final ComputedCssStyleDeclaration style =
                            prev.getPage().getEnclosingWindow().getComputedStyle((DomElement) prev, null);
                    final String d = style.getDisplay();
                    if (isBlock(d)) {
                        break;
                    }
                    else if (!NONE.equals(d)) {
                        left += style.getCalculatedWidth(true, true);
                    }
                }
                else if (prev instanceof DomText) {
                    final String content = getLayoutText(prev);
                    if (content != null) {
                        // the text is rendered with the font of the parent
                        String fontSize = null;
                        if (prev.getParentNode() instanceof DomElement parent) {
                            fontSize = parent.getPage().getEnclosingWindow().getComputedStyle(parent, null)
                                    .getFontSize();
                        }
                        left += Math.round(getDomElement().getPage().getWebClient().getBrowserVersion()
                                .getTextWidth(content.trim(), fontSize));
                    }
                }
                prev = prev.getPreviousSibling();
            }
        }
        else {
            // Just use the CSS specified value.
            left = CssPixelValueConverter.pixelValue(l);
        }

        if (includeMargin) {
            final int margin = getMarginLeftValue();
            left += margin;
        }

        if (includeBorder) {
            final int border = CssPixelValueConverter.pixelValue(getBorderLeftWidth());
            left += border;
        }

        if (includePadding) {
            final int padding = getPaddingLeftValue();
            left += padding;
        }

        return left;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPosition() {
        return defaultIfEmpty(super.getPosition(), Definition.POSITION);
    }

    /**
     * Returns the CSS {@code position} attribute, replacing inherited values with the actual parent values.
     * @return the CSS {@code position} attribute, replacing inherited values with the actual parent values
     * @deprecated as of version 6.0.0; use {@link #getPosition()} instead,
     *             the CSS-wide keywords (e.g. {@code inherit}) are resolved by the computed style
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public String getPositionWithInheritance() {
        String p = getStyleAttribute(Definition.POSITION, true);
        if (INHERIT.equals(p)) {
            final DomNode parent = getDomElement().getParentNode();
            if (parent == null) {
                p = STATIC;
            }
            else {
                final ComputedCssStyleDeclaration style =
                        parent.getPage().getEnclosingWindow().getComputedStyle((DomElement) parent, null);
                p = style.getPositionWithInheritance();
            }
        }
        return p;
    }

    /**
     * Returns the CSS {@code left} attribute, replacing inherited values with the actual parent values.
     * @return the CSS {@code left} attribute, replacing inherited values with the actual parent values
     * @deprecated as of version 6.0.0; use {@link #getLeft()} instead,
     *             the CSS-wide keywords (e.g. {@code inherit}) are resolved by the computed style
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public String getLeftWithInheritance() {
        String left = getLeft();
        if (INHERIT.equals(left)) {
            final DomNode parent = getDomElement().getParentNode();
            if (parent == null) {
                left = AUTO;
            }
            else {
                final ComputedCssStyleDeclaration style =
                        parent.getPage().getEnclosingWindow().getComputedStyle((DomElement) parent, null);
                left = style.getLeftWithInheritance();
            }
        }
        return left;
    }

    /**
     * Returns the CSS {@code right} attribute, replacing inherited values with the actual parent values.
     * @return the CSS {@code right} attribute, replacing inherited values with the actual parent values
     * @deprecated as of version 6.0.0; use {@link #getRight()} instead,
     *             the CSS-wide keywords (e.g. {@code inherit}) are resolved by the computed style
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public String getRightWithInheritance() {
        String right = getRight();
        if (INHERIT.equals(right)) {
            final DomNode parent = getDomElement().getParentNode();
            if (parent == null) {
                right = AUTO;
            }
            else {
                final ComputedCssStyleDeclaration style =
                        parent.getPage().getEnclosingWindow().getComputedStyle((DomElement) parent, null);
                right = style.getRightWithInheritance();
            }
        }
        return right;
    }

    private int getTopForAbsolutePosition() {
        final String t = getTop();

        if (!AUTO.equals(t)) {
            // No need to calculate displacement caused by sibling nodes.
            return CssPixelValueConverter.pixelValue(t);
        }

        final String b = getBottom();
        if (!AUTO.equals(b)) {
            // Estimate the vertical displacement caused by *all* siblings.
            // This is very rough, and doesn't even take position or display types into account.
            // It also doesn't take into account the fact that the parent's height may be hardcoded in CSS.
            int top = 0;
            DomNode child = getDomElement().getParentNode().getFirstChild();
            while (child != null) {
                if (child instanceof HtmlElement && child.mayBeDisplayed()) {
                    top += 20;
                }
                child = child.getNextSibling();
            }
            top -= CssPixelValueConverter.pixelValue(b);
            return top;
        }

        return 0;
    }

    /**
     * Returns the text of the given node used for the layout (size estimations).
     * <p>This is the visible text without the WebDriver specific visibility checks
     * (opacity, content-visibility, offscreen); the browsers do the layout also for
     * elements that are transparent or positioned outside of the page
     * (e.g. the qunit-fixture used by many test suites is positioned offscreen).</p>
     *
     * @param node the node
     * @return the text used for the layout
     */
    private static String getLayoutText(final DomNode node) {
        return new HtmlSerializerVisibleText(false).asText(node);
    }

    /**
     * Returns the element's height, possibly including its padding and border.
     * @param includeBorder whether or not to include the border height in the returned value
     * @param includePadding whether or not to include the padding height in the returned value
     * @return the element's height, possibly including its padding and border
     */
    public int getCalculatedHeight(final boolean includeBorder, final boolean includePadding) {
        final DomElement element = getDomElement();

        if (!isRendered(element)) {
            return 0;
        }
        int height = getCalculatedHeight(element);
        if (!"border-box".equals(getStyleAttribute(Definition.BOX_SIZING, true))) {
            if (includeBorder) {
                height += getBorderVertical();
            }
            else if (isScrollable(element, true, true) && !(element instanceof HtmlBody)) {
                height -= 17;
            }

            if (includePadding) {
                height += getPaddingVertical();
            }
        }
        return height;
    }

    /**
     * Returns the element's calculated height, taking both relevant CSS and the element's children into account.
     * @return the element's calculated height, taking both relevant CSS and the element's children into account
     */
    private int getCalculatedHeight(final DomElement element) {
        final int cachedHeight = getCachedHeight();
        if (cachedHeight != Integer.MIN_VALUE) {
            return cachedHeight;
        }

        if (element instanceof HtmlImage image) {
            return updateCachedHeight(image.getHeightOrDefault());
        }

        final boolean isInline = INLINE.equals(getDisplay()) && !(element instanceof HtmlInlineFrame);
        final String styleHeight = super.getHeight();

        // an EXPLICIT, non-auto height wins outright -- mirrors what
        // getBlockSize() already does for the same underlying style value,
        // and what getCalculatedWidth() does for an explicit width
        if (!isInline
                && !StringUtils.isEmptyOrNull(styleHeight)
                && !AUTO.equals(styleHeight)) {
            // e.g. calc() may result in a negative value; the height is never negative
            return updateCachedHeight(Math.max(0,
                    CssPixelValueConverter.pixelValue(element,
                            style -> style.getStyleAttribute(Definition.HEIGHT, true),
                            () -> 0,
                            () -> element.getPage().getEnclosingWindow().getInnerHeight())));
        }

        // height is ignored for inline elements, and AUTO/unset falls back to
        // content-based sizing
        if (isInline || StringUtils.isEmptyOrNull(styleHeight) || AUTO.equals(styleHeight)) {
            final int contentHeight = getContentHeight();
            if (contentHeight > 0) {
                return updateCachedHeight(contentHeight);
            }
        }

        return updateCachedHeight(calculateIntrinsicHeight(element));
    }

    /**
     * Returns the element's width in pixels, possibly including its padding and border.
     *
     * @param includeBorder whether or not to include the border width in the returned value
     * @param includePadding whether or not to include the padding width in the returned value
     * @return the element's width in pixels, possibly including its padding and border
     */
    public int getCalculatedWidth(final boolean includeBorder, final boolean includePadding) {
        final DomElement element = getDomElement();

        if (!isRendered(element)) {
            return 0;
        }

        int width = getCalculatedWidth(element);
        if (!"border-box".equals(getStyleAttribute(Definition.BOX_SIZING, true))) {
            if (includeBorder) {
                width += getBorderHorizontal();
            }
            else if (isScrollable(element, false, true) && !(element instanceof HtmlBody)) {
                width -= 17;
            }

            if (includePadding) {
                width += getPaddingHorizontal();
            }
        }
        return width;
    }

    /**
     * Computes and caches the "used" (rendered) width of this element in pixels,
     * following (a simplified approximation of) the CSS width-resolution
     * algorithm: explicit style widths win outright; otherwise the width falls
     * back through several special cases (fixed-size tags, floated/positioned
     * elements, block-level fill-parent, form-control defaults) before finally
     * shrink-wrapping to content as a last resort.
     *
     * @param element the element to compute the width for
     * @return the calculated width, in pixels
     */
    private int getCalculatedWidth(final DomElement element) {
        final int cached = getCachedWidth();
        if (cached != Integer.MIN_VALUE) {
            return cached;
        }

        // an element that isn't rendered at all has no box, and therefore no width
        if (!element.mayBeDisplayed()) {
            return updateCachedWidth(0);
        }

        final String display = getDisplay();
        if (NONE.equals(display)) {
            return updateCachedWidth(0);
        }

        final String styleWidth = getStyleAttribute(Definition.WIDTH, true);
        final DomNode parent = element.getParentNode();

        // "width" has no effect on inline elements, and the two shrink-to-fit
        // keywords are handled as part of the "not explicitly set" path below
        // rather than as an explicit pixel width
        final boolean widthNotExplicitlySet = INLINE.equals(display)
                || StringUtils.isEmptyOrNull(styleWidth)
                || AUTO.equals(styleWidth)
                || isShrinkToFitKeyword(styleWidth);
        if (widthNotExplicitlySet && parent instanceof HtmlElement) {
            return updateCachedWidth(computeWidthWhenNotExplicitlySet(element, display, styleWidth, parent));
        }

        if (AUTO.equals(styleWidth)) {
            // no parent to size against (or width wasn't handled above) --
            // fall back to the window's own width
            return updateCachedWidth(element.getPage().getEnclosingWindow().getInnerWidth());
        }

        // width was explicitly set in the style attribute to a real value (e.g.
        // "200px", "50%") -- resolve it via the normal CSS pixel-value converter,
        // which knows how to handle relative units against the window as a
        // percentage base
        // e.g. calc() may result in a negative value; the width is never negative
        return updateCachedWidth(Math.max(0, CssPixelValueConverter.pixelValue(element,
                style -> style.getStyleAttribute(Definition.WIDTH, true),
                () -> 0,
                () -> element.getPage().getEnclosingWindow().getInnerWidth())));
    }

    /**
     * Returns whether {@code styleWidth} is one of the CSS sizing keywords that
     * mean "shrink-wrap to content" rather than a concrete length -- these are
     * treated the same as "no explicit width" for the purposes of this class'
     * (simplified) width algorithm.
     *
     * @param styleWidth the raw {@code width} style value to check
     * @return {@code true} if {@code styleWidth} is {@code max-content} or
     *     {@code min-content}
     */
    private static boolean isShrinkToFitKeyword(final String styleWidth) {
        return "max-content".equals(styleWidth) || "min-content".equals(styleWidth);
    }

    /**
     * Computes the width for an element whose style doesn't pin down an explicit
     * pixel width -- either nothing was specified, the element is inline (where
     * width is ignored), or a shrink-to-fit keyword was used. Tries, in order:
     * a fixed default for certain special tags (canvas, iframe, frame); shrink-
     * wrapping for floated/absolutely-or-fixed-positioned elements; filling the
     * containing block for an ordinary block element; a hardcoded default for
     * specific form-control tags; and finally shrink-wrapping to content as the
     * general fallback.
     *
     * @param element the element being sized
     * @param display the element's resolved {@code display} value
     * @param styleWidth the element's raw {@code width} style value
     * @param parent the element's parent node (known to be an {@link HtmlElement}
     *     by the caller)
     * @return the computed width, in pixels
     */
    private int computeWidthWhenNotExplicitlySet(final DomElement element, final String display,
            final String styleWidth, final DomNode parent) {

        // hack: TODO find a way to specify default values for different tags
        final Integer fixedDefault = getFixedDefaultWidth(element);
        if (fixedDefault != null) {
            return fixedDefault;
        }

        // an absolutely/fixed-positioned or floated element shrink-wraps to its
        // children regardless of display type (block, inline, etc.) -- it's
        // taken out of normal flow, so it never "fills" a containing block
        if (isFloatedOrOutOfNormalFlow()) {
            return shrinkToFitWidth(element);
        }

        // an ordinary block-level element (not using a shrink-to-fit keyword)
        // fills the full width of its containing block, per normal CSS flow
        if (BLOCK.equals(display) && !isShrinkToFitKeyword(styleWidth)) {
            return fillsParentWidth(element, parent);
        }

        final Integer formControlDefault = getDefaultWidthForFormControl(element);
        if (formControlDefault != null) {
            return formControlDefault;
        }

        // last resort: inline elements, and block elements using a shrink-to-fit
        // width keyword, take up however much space is required by their content
        return shrinkToFitWidth(element);
    }

    /**
     * Returns whether this element is floated or taken out of normal document
     * flow (absolute/fixed positioning) -- such elements always shrink-wrap to
     * their content, never fill their containing block, regardless of their
     * {@code display} value.
     *
     * @return {@code true} if this element is floated left/right, or absolutely
     *     or fixed positioned
     */
    private boolean isFloatedOrOutOfNormalFlow() {
        final String position = getStyleAttribute(Definition.POSITION, true);
        if (ABSOLUTE.equals(position) || FIXED.equals(position)) {
            return true;
        }
        final String cssFloat = getCssFloat();
        return "right".equals(cssFloat) || "left".equals(cssFloat);
    }

    /**
     * Shrink-wraps to the rendered width of the element's children, falling back
     * to a text-length approximation when there is no rendered child content --
     * for example, an element containing only a text node, which contributes no
     * child element box for {@link #getContentWidth()} to measure.
     * <p>
     * This fallback previously existed only in the floated/out-of-flow code
     * path; a block element sized via a shrink-to-fit width keyword (e.g.
     * {@code max-content}) reached an equivalent "shrink to content"
     * computation through a separate call site that lacked the fallback,
     * incorrectly resolving to {@code 0} for text-only content. Both call sites
     * now share this one implementation.
     * </p>
     *
     * @param element the element to shrink-wrap
     * @return the shrink-to-fit width, in pixels
     */
    private int shrinkToFitWidth(final DomElement element) {
        final int contentWidth = getContentWidth();
        if (contentWidth > 0) {
            return contentWidth;
        }

        // no rendered child content -- approximate from the element's own
        // visible text instead
        final BrowserVersion browserVersion = getDomElement().getPage().getWebClient().getBrowserVersion();
        return getLayoutText(element).length() * browserVersion.getPixelsPerChar();
    }

    /**
     * Computes the width of an ordinary block-level element that fills its
     * containing block: the window's inner width minus a fixed margin allowance
     * for {@code <body>}, or the parent's own calculated width (minus this
     * element's own border/padding) for anything else.
     *
     * @param element the block-level element being sized
     * @param parent the element's parent node
     * @return the fill-parent width, in pixels
     */
    private int fillsParentWidth(final DomElement element, final DomNode parent) {
        final int windowWidth = element.getPage().getEnclosingWindow().getInnerWidth();
        if (element instanceof HtmlBody) {
            // approximate default body margin
            return windowWidth - 16;
        }

        final ComputedCssStyleDeclaration parentStyle =
                parent.getPage().getEnclosingWindow().getComputedStyle((DomElement) parent, null);
        return parentStyle.getCalculatedWidth(false, false) - (getBorderHorizontal() + getPaddingHorizontal());
    }

    /**
     * Returns a fixed, hardcoded default width for element types that real
     * browsers give an intrinsic size to regardless of content -- currently
     * {@code <canvas>}, {@code <iframe>} and {@code <frame>}.
     *
     * @param element the element to check
     * @return the fixed default width in pixels, or {@code null} if
     *     {@code element} isn't one of the special-cased tag types
     */
    private static Integer getFixedDefaultWidth(final DomElement element) {
        if (element instanceof HtmlCanvas) {
            return 300;
        }

        // iframes have a default width of 300px, like canvas -- unless an
        // explicit 'width' HTML attribute (not CSS style) says otherwise
        if (element instanceof HtmlInlineFrame iframe) {
            final String widthAttribute = iframe.getAttributeDirect("width");
            if (DomElement.isAttributeDefined(widthAttribute)) {
                return CssPixelValueConverter.pixelValue(widthAttribute);
            }
            return 300;
        }

        if (element instanceof HtmlFrame) {
            // a <frame> (inside a <frameset>) takes the full width of its
            // enclosing window
            return element.getPage().getEnclosingWindow().getInnerWidth();
        }

        return null;
    }

    /**
     * Returns a hardcoded default width for specific form-control tags that
     * real browsers size intrinsically based on their native widget rendering
     * rather than pure CSS content flow -- buttons (sized from their label
     * text), text/password inputs, checkboxes/radio buttons, textareas and
     * images.
     *
     * @param element the element to check
     * @return the default width in pixels, or {@code null} if {@code element}
     *     isn't one of the special-cased form-control types
     */
    private Integer getDefaultWidthForFormControl(final DomElement element) {
        final BrowserVersion browserVersion = getDomElement().getPage().getWebClient().getBrowserVersion();

        if (element instanceof HtmlSubmitInput
                || element instanceof HtmlResetInput
                || element instanceof HtmlButtonInput
                || element instanceof HtmlButton
                || element instanceof HtmlFileInput) {
            // use asNormalizedText() here because getVisibleText() returns an
            // empty string for submit and reset buttons; default font for
            // buttons is a bit smaller than the body font size, hence the 0.9
            // scale factor
            final String text = element.asNormalizedText();
            return 10 + (int) (text.length() * browserVersion.getPixelsPerChar() * 0.9);
        }

        if (element instanceof HtmlTextInput || element instanceof HtmlPasswordInput) {
            // native text-input widget width varies by rendering engine/version
            if (browserVersion.hasFeature(JS_CLIENTWIDTH_INPUT_TEXT_169)) {
                return 169;
            }
            return 157; // FF
        }

        if (element instanceof HtmlRadioButtonInput || element instanceof HtmlCheckBoxInput) {
            return browserVersion.hasFeature(JS_CLIENTWIDTH_RADIO_CHECKBOX_14) ? 14 : 13;
        }

        if (element instanceof HtmlTextArea) {
            return 100; // wild guess
        }

        if (element instanceof HtmlImage image) {
            return image.getWidthOrDefault();
        }

        return null;
    }

    /**
     * Returns the total width of the element's children.
     * @return the total width of the element's children
     */
    public int getContentWidth() {
        final int cachedContentWidth = getCachedContentWidth();
        if (cachedContentWidth != Integer.MIN_VALUE) {
            return cachedContentWidth;
        }

        int inlineWidth = 0;
        int maxBlockWidth = 0;
        final DomElement element = getDomElement();
        Iterable<DomNode> children = element.getChildren();
        if (element instanceof BaseFrameElement frameElement) {
            final Page enclosedPage = frameElement.getEnclosedPage();
            if (enclosedPage != null && enclosedPage.isHtmlPage()) {
                children = ((DomNode) enclosedPage).getChildren();
            }
        }
        final WebWindow webWindow = element.getPage().getEnclosingWindow();
        for (final DomNode child : children) {
            if (child instanceof HtmlElement e) {
                final ComputedCssStyleDeclaration style = webWindow.getComputedStyle(e, null);
                final String childDisplay = style.getDisplay();
                final int w;
                if (BLOCK.equals(childDisplay)) {
                    // For block children, only use their full calculated width if they have
                    // an explicit width set. Otherwise recurse into their own content width
                    // so that shrink-wrap containers propagate the leaf width all the way up.
                    final String childStyleWidth = style.getStyleAttribute(Definition.WIDTH, true);
                    if (StringUtils.isEmptyOrNull(childStyleWidth) || AUTO.equals(childStyleWidth)) {
                        // No explicit width: the child's contribution is whatever its own
                        // content needs (recurse), plus its own border/padding.
                        w = style.getContentWidth()
                                + style.getBorderHorizontal()
                                + style.getPaddingHorizontal();
                    }
                    else {
                        w = style.getCalculatedWidth(true, true);
                    }
                    if (w > maxBlockWidth) {
                        maxBlockWidth = w;
                    }
                }
                else {
                    // Inline / inline-block children sit side-by-side; sum their widths.
                    w = style.getCalculatedWidth(true, true);
                    inlineWidth += w;
                }
            }
            else if (child instanceof DomText) {
                final BrowserVersion browserVersion = getDomElement().getPage().getWebClient().getBrowserVersion();
                final DomNode parent = child.getParentNode();
                if (parent instanceof HtmlElement) {
                    final ComputedCssStyleDeclaration style = webWindow.getComputedStyle((DomElement) parent, null);
                    inlineWidth += Math.round(browserVersion.getTextWidth(getLayoutText(child),
                                        style.getFontSize()));
                }
                else {
                    inlineWidth += getLayoutText(child).length() * browserVersion.getPixelsPerChar();
                }
            }
        }

        return updateCachedContentWidth(Math.max(maxBlockWidth, inlineWidth));
    }

    /**
     * Calculates the intrinsic or base text-line height of an element
     * without performing full child-element flow layout.
     *
     * @return the element's calculated height
     */
    private int calculateIntrinsicHeight(final DomElement element) {
        final int cachedEmptyHeight = getCachedEmptyHeight();
        if (cachedEmptyHeight != Integer.MIN_VALUE) {
            return cachedEmptyHeight;
        }

        if (!element.mayBeDisplayed()) {
            return updateCachedEmptyHeight(0);
        }

        final String display = getDisplay();
        if (NONE.equals(display)) {
            return updateCachedEmptyHeight(0);
        }

        final SgmlPage page = element.getPage();
        final WebWindow webWindow = page.getEnclosingWindow();
        final int windowHeight = webWindow.getInnerHeight();

        if (element instanceof HtmlBody) {
            if (page instanceof HtmlPage htmlPage && htmlPage.isQuirksMode()) {
                return updateCachedEmptyHeight(windowHeight);
            }

            return updateCachedEmptyHeight(0);
        }

        int defaultHeight;
        if (ZERO_HEIGHT_ELEMENT_CLASSES.contains(element.getClass()) && StringUtils.isBlank(element.getTextContent())) {
            defaultHeight = 0;
        }
        else if (element.getFirstChild() == null) {
            if (element instanceof HtmlRadioButtonInput || element instanceof HtmlCheckBoxInput) {
                final BrowserVersion browser = webWindow.getWebClient().getBrowserVersion();
                if (browser.hasFeature(JS_CLIENTHEIGHT_RADIO_CHECKBOX_14)) {
                    defaultHeight = 14;
                }
                else {
                    defaultHeight = 13;
                }
            }
            else if (element instanceof HtmlButton) {
                defaultHeight = 20;
            }
            else if (element instanceof HtmlInput && !(element instanceof HtmlHiddenInput)) {
                final BrowserVersion browser = webWindow.getWebClient().getBrowserVersion();
                if (browser.hasFeature(JS_CLIENTHEIGHT_INPUT_17)) {
                    defaultHeight = 17;
                }
                else if (browser.hasFeature(JS_CLIENTHEIGHT_INPUT_18)) {
                    defaultHeight = 18;
                }
                else {
                    defaultHeight = 20;
                }
            }
            else if (element instanceof HtmlSelect) {
                defaultHeight = 20;
            }
            else if (element instanceof HtmlTextArea) {
                defaultHeight = 49;
            }
            else {
                defaultHeight = 0;
            }
        }
        else if (element instanceof HtmlRb) {
            final BrowserVersion browser = webWindow.getWebClient().getBrowserVersion();
            if (browser.hasFeature(JS_CLIENTHEIGHT_RB_17)) {
                defaultHeight = 17;
            }
            else {
                defaultHeight = 0;
            }
        }
        else if (element instanceof HtmlRt) {
            final BrowserVersion browser = webWindow.getWebClient().getBrowserVersion();
            if (browser.hasFeature(JS_CLIENTHEIGHT_RT_9)) {
                defaultHeight = 9;
            }
            else {
                defaultHeight = 0;
            }
        }
        else if (element instanceof HtmlRuby) {
            final BrowserVersion browser = webWindow.getWebClient().getBrowserVersion();
            if (browser.hasFeature(JS_CLIENTHEIGHT_RUBY_17)) {
                defaultHeight = 17;
            }
            else {
                defaultHeight = 0;
            }
        }
        else {
            final boolean isHeading = HEADING_CLASSES.contains(element.getClass());
            final String fontSize = getFontSize();

            defaultHeight = webWindow.getWebClient().getBrowserVersion().getFontHeight(fontSize);

            if (isHeading
                    || element instanceof HtmlDivision
                    || element instanceof HtmlSpan) {
                String width = getStyleAttribute(Definition.WIDTH, false);

                // maybe we are enclosed something that forces a width
                DomNode parent = getDomElement().getParentNode();
                final WebWindow win = parent.getPage().getEnclosingWindow();
                while (width.isEmpty() && parent != null) {
                    if (parent instanceof DomElement domElement) {
                        final ComputedCssStyleDeclaration computedCss = win.getComputedStyle(domElement, null);
                        width = computedCss.getStyleAttribute(Definition.WIDTH, false);
                    }
                    parent = parent.getParentNode();
                    if (parent instanceof Page) {
                        break;
                    }
                }
                final int pixelWidth = CssPixelValueConverter.pixelValue(width);
                final String content = getLayoutText(element);

                if (pixelWidth > 0
                        && !width.isEmpty()
                        && StringUtils.isNotBlank(content)) {
                    final int fontSizeInt = CssPixelValueConverter.pixelValue(fontSize);
                    final int lineCount = Platform.getFontUtil().countLines(content, pixelWidth, fontSizeInt);
                    defaultHeight *= lineCount;
                }
                else {
                    if (element instanceof HtmlSpan && StringUtils.isEmptyOrNull(content)) {
                        defaultHeight = 0;
                    }
                    else {
                        defaultHeight *= org.apache.commons.lang3.StringUtils.countMatches(content, '\n') + 1;
                    }
                }

                final String styleHeight = getStyleAttribute(Definition.HEIGHT, true);
                if (styleHeight.endsWith("%")) {
                    if (page instanceof HtmlPage htmlPage && !htmlPage.isQuirksMode()) {
                        return updateCachedEmptyHeight(defaultHeight);
                    }
                }
            }
        }

        if (element instanceof HtmlInlineFrame iframe) {
            final String heightAttribute = iframe.getAttributeDirect("height");
            if (DomElement.isAttributeDefined(heightAttribute)) {
                final int height = CssPixelValueConverter.pixelValue(heightAttribute);
                return updateCachedEmptyHeight(height);
            }

            defaultHeight = 154;
        }

        final boolean isInline = INLINE.equals(display) && !(element instanceof HtmlInlineFrame);

        final int defaultHght = defaultHeight;
        final int defaultWindowHeight = element instanceof HtmlCanvas ? 150 : windowHeight;

        int height = CssPixelValueConverter.pixelValue(element,
                style -> {
                    final DomElement elem = style.getDomElement();
                    if (elem instanceof HtmlBody) {
                        return String.valueOf(elem.getPage().getEnclosingWindow().getInnerHeight());
                    }
                    // height is ignored for inline elements
                    if (isInline) {
                        return "";
                    }
                    return style.getStyleAttribute(Definition.HEIGHT, true);
                },
                () -> defaultHght,
                () -> defaultWindowHeight);
        // e.g. calc() may result in a negative value; the height is never negative
        height = Math.max(0, height);

        if (height == 0 && (isInline || super.getHeight().isEmpty())) {
            height = defaultHeight;
        }

        return updateCachedEmptyHeight(height);
    }

    /**
     * Returns the total height of the element's children taking positioning into account.
     *
     * @return the total height of the element's children in pixels
     */
    public int getContentHeight() {
        // There are two different kinds of elements that might determine the content height:
        //  - elements with position:static or position:relative (elements that flow and build on each other)
        //  - elements with position:absolute (independent elements)

        final DomNode node = getDomElement();
        if (!node.mayBeDisplayed()) {
            return 0;
        }

        // Pre-size set to reduce reallocation overhead during tree scanning
        final Set<ComputedCssStyleDeclaration> styles = new HashSet<>(8);

        if (node instanceof HtmlTableRow row) {
            for (final HtmlTableCell cell : row.getCellIterator()) {
                if (cell.mayBeDisplayed()) {
                    final ComputedCssStyleDeclaration style =
                            cell.getPage().getEnclosingWindow().getComputedStyle(cell, null);
                    styles.add(style);
                }
            }
        }
        else {
            ComputedCssStyleDeclaration lastFlowing = null;
            for (final DomNode child : node.getChildren()) {
                if (child.mayBeDisplayed() && child instanceof HtmlElement e) {
                    final ComputedCssStyleDeclaration style =
                            e.getPage().getEnclosingWindow().getComputedStyle(e, null);
                    final String position = style.getPosition();
                    if (STATIC.equals(position) || RELATIVE.equals(position)) {
                        lastFlowing = style;
                    }
                    else if (ABSOLUTE.equals(position) || FIXED.equals(position)) {
                        styles.add(style);
                    }
                }
            }

            if (lastFlowing != null) {
                styles.add(lastFlowing);
            }
        }

        int max = 0;
        for (final ComputedCssStyleDeclaration style : styles) {
            final int h = style.getTop(true, false, false) + style.getCalculatedHeight(true, true);
            if (h > max) {
                max = h;
            }
        }
        return max;
    }

    /**
     * Returns {@code true} if the element is scrollable along the specified axis.
     * @param horizontal if {@code true}, the caller is interested in scrollability along the x-axis;
     *        if {@code false}, the caller is interested in scrollability along the y-axis
     * @return {@code true} if the element is scrollable along the specified axis
     */
    public boolean isScrollable(final boolean horizontal) {
        return isScrollable(getDomElement(), horizontal, false);
    }

    /**
     * Returns true if this element shows a scrollbar.
     *
     * @param ignoreSize whether to consider the content/calculated width/height
     * @return true if this element shows a scrollbar
     */
    private boolean isScrollable(final DomElement element, final boolean horizontal, final boolean ignoreSize) {
        final boolean scrollable;
        if (horizontal) {
            final String overflow = getStyleAttribute(Definition.OVERFLOW_X, true);
            scrollable = (element instanceof HtmlBody || SCROLL.equals(overflow) || AUTO.equals(overflow))
                && (ignoreSize || getContentWidth() > getCalculatedWidth(element));
        }
        else {
            final String overflow = getStyleAttribute(Definition.OVERFLOW_Y, true);
            scrollable = (element instanceof HtmlBody || SCROLL.equals(overflow) || AUTO.equals(overflow))
                && (ignoreSize || getContentHeight() > calculateIntrinsicHeight(element));
        }
        return scrollable;
    }

    private int getBorderHorizontal() {
        final int borderHorizontal = getCachedBorderHorizontal();
        if (borderHorizontal != Integer.MIN_VALUE) {
            return borderHorizontal;
        }

        final int border = NONE.equals(getDisplay()) ? 0 : getBorderLeftValue() + getBorderRightValue();
        return updateCachedBorderHorizontal(border);
    }

    private int getBorderVertical() {
        final int borderVertical = getCachedBorderVertical();
        if (borderVertical != Integer.MIN_VALUE) {
            return borderVertical;
        }

        final int border = NONE.equals(getDisplay()) ? 0 : getBorderTopValue() + getBorderBottomValue();
        return updateCachedBorderVertical(border);
    }

    /**
     * Gets the size of the left border of the element.
     * @return the value in pixels
     */
    public int getBorderLeftValue() {
        return CssPixelValueConverter.pixelValue(getBorderLeftWidth());
    }

    /**
     * Gets the size of the right border of the element.
     * @return the value in pixels
     */
    public int getBorderRightValue() {
        return CssPixelValueConverter.pixelValue(getBorderRightWidth());
    }

    /**
     * Gets the size of the top border of the element.
     * @return the value in pixels
     */
    public int getBorderTopValue() {
        return CssPixelValueConverter.pixelValue(getBorderTopWidth());
    }

    /**
     * Gets the size of the bottom border of the element.
     * @return the value in pixels
     */
    public int getBorderBottomValue() {
        return CssPixelValueConverter.pixelValue(getBorderBottomWidth());
    }

    private int getPaddingHorizontal() {
        final int paddingHorizontal = getCachedPaddingHorizontal();
        if (paddingHorizontal != Integer.MIN_VALUE) {
            return paddingHorizontal;
        }

        final int padding = NONE.equals(getDisplay()) ? 0 : getPaddingLeftValue() + getPaddingRightValue();
        return updateCachedPaddingHorizontal(padding);
    }

    private int getPaddingVertical() {
        final int paddingVertical = getCachedPaddingVertical();
        if (paddingVertical != Integer.MIN_VALUE) {
            return paddingVertical;
        }

        final int padding = NONE.equals(getDisplay()) ? 0 : getPaddingTopValue() + getPaddingBottomValue();
        return updateCachedPaddingVertical(padding);
    }

    /**
     * Gets the left padding of the element.
     * @return the value in pixels
     */
    public int getPaddingLeftValue() {
        return CssPixelValueConverter.pixelValue(getPaddingLeft());
    }

    /**
     * Gets the right padding of the element.
     * @return the value in pixels
     */
    public int getPaddingRightValue() {
        return CssPixelValueConverter.pixelValue(getPaddingRight());
    }

    /**
     * Gets the top padding of the element.
     * @return the value in pixels
     */
    public int getPaddingTopValue() {
        return CssPixelValueConverter.pixelValue(getPaddingTop());
    }

    /**
     * Gets the bottom padding of the element.
     * @return the value in pixels
     */
    public int getPaddingBottomValue() {
        return CssPixelValueConverter.pixelValue(getPaddingBottom());
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached width
     */
    public int getCachedWidth() {
        return cachedWidth_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param width the new value
     * @return the param width
     */
    public int updateCachedWidth(final int width) {
        cachedWidth_ = width;
        return cachedWidth_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached content width
     */
    public int getCachedContentWidth() {
        return cachedContentWidth_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param contentWidth the new value
     * @return the contentWidth
     */
    public int updateCachedContentWidth(final int contentWidth) {
        cachedContentWidth_ = contentWidth;
        return cachedContentWidth_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached height
     */
    public int getCachedHeight() {
        return cachedHeight_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param height the new value
     * @return the param height
     */
    public int updateCachedHeight(final int height) {
        cachedHeight_ = height;
        return cachedHeight_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached emptyHeight
     */
    public int getCachedEmptyHeight() {
        return cachedEmptyHeight_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param emptyHeight the new value
     * @return the param emptyHeight
     */
    public int updateCachedEmptyHeight(final int emptyHeight) {
        cachedEmptyHeight_ = emptyHeight;
        return cachedEmptyHeight_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached top
     */
    public int getCachedTop() {
        return cachedTop_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param top the new value
     */
    public void setCachedTop(final int top) {
        cachedTop_ = top;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached padding horizontal
     */
    public int getCachedPaddingHorizontal() {
        return cachedPaddingHorizontal_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param paddingHorizontal the new value
     * @return the param paddingHorizontal
     */
    public int updateCachedPaddingHorizontal(final int paddingHorizontal) {
        cachedPaddingHorizontal_ = paddingHorizontal;
        return cachedPaddingHorizontal_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached padding vertical
     */
    public int getCachedPaddingVertical() {
        return cachedPaddingVertical_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param paddingVertical the new value
     * @return the param paddingVertical
     */
    public int updateCachedPaddingVertical(final int paddingVertical) {
        cachedPaddingVertical_ = paddingVertical;
        return cachedPaddingVertical_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached border horizontal
     */
    public int getCachedBorderHorizontal() {
        return cachedBorderHorizontal_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param borderHorizontal the new value
     * @return the borderHorizontal
     */
    public int updateCachedBorderHorizontal(final int borderHorizontal) {
        cachedBorderHorizontal_ = borderHorizontal;
        return cachedBorderHorizontal_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @return the cached border vertical
     */
    public int getCachedBorderVertical() {
        return cachedBorderVertical_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span>
     * @param borderVertical the new value
     * @return the param borderVertical
     */
    public int updateCachedBorderVertical(final int borderVertical) {
        cachedBorderVertical_ = borderVertical;
        return cachedBorderVertical_;
    }

    /**
     * Makes a local, "computed", modification to this CSS style.
     *
     * @param declaration the style declaration
     * @param selector the selector determining that the style applies to this element
     *
     * @deprecated as of version 6.0.0; this is no longer used by HtmlUnit
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public void applyStyleFromSelector(final CSSStyleDeclarationImpl declaration, final Selector selector) {
        final boolean quirks = getDomElement().getPage() instanceof HtmlPage page && page.isQuirksMode();
        applyStyle(new CssRuleDeclarations(declaration, getBrowserVersion(), quirks).getElements(),
                    selector.getSelectorSpecificity());
    }

    /**
     * Applies the (already split) declarations of a rule.
     *
     * @param declarations the declarations
     * @param specificity the specificity of the selector
     */
    void applyStyle(final Collection<StyleElement> declarations, final SelectorSpecificity specificity) {
        for (final StyleElement declaration : declarations) {
            final StyleElement element = declaration.copy(specificity, StyleElement.nextIndex());
            final StyleElement old = localModifications_.get(element.getName());
            // can't override a !important rule by a normal rule or a rule having a higher specificity
            if (old == null || StyleElement.compareToByImportanceAndSpecificity(old, element) <= 0) {
                localModifications_.put(element.getName(), element);
            }
        }
    }

    /**
     * Makes a local, "computed", modification to this CSS style that won't override other
     * style attributes of the same name. This method should be used to set default values
     * for style attributes.
     *
     * @param name the name of the style attribute to set
     * @param newValue the value of the style attribute to set
     */
    public void setDefaultLocalStyleAttribute(final String name, final String newValue) {
        final StyleElement element = new StyleElement(name, newValue, "", SelectorSpecificity.DEFAULT_STYLE_ATTRIBUTE);
        localModifications_.put(name, element);
        uaDefaults_.put(name, element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasFeature(final BrowserVersionFeatures property) {
        return getDomElement().hasFeature(property);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BrowserVersion getBrowserVersion() {
        return getDomElement().getPage().getWebClient().getBrowserVersion();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isComputed() {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "ComputedCssStyleDeclaration for '" + getDomElement() + "'";
    }

    private String defaultIfEmpty(final String str, final StyleAttributes.Definition definition) {
        return defaultIfEmpty(str, definition, false);
    }

    private String defaultIfEmpty(final String str, final StyleAttributes.Definition definition,
            final boolean isPixel) {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }
        if (str == null || str.isEmpty()) {
            return definition.getDefaultComputedValue(getBrowserVersion());
        }
        if (isPixel) {
            return pixelString(str);
        }
        return str;
    }

    /**
     * Returns the string, or {@code toReturnIfEmptyOrDefault}.
     *
     * @param toReturnIfEmptyOrDefault the value to return if empty or equals the {@code defaultValue}
     * @param defaultValue the default value of the string
     * @return the string, or {@code toReturnIfEmptyOrDefault}
     */
    private String defaultIfEmpty(final String str, final String toReturnIfEmptyOrDefault, final String defaultValue) {
        if (!isRendered(getDomElement())) {
            return EMPTY_FINAL;
        }
        if (str == null || str.isEmpty() || str.equals(defaultValue)) {
            return toReturnIfEmptyOrDefault;
        }
        return str;
    }

    /**
     * Returns the specified length value as a pixel length value.
     * This method does <b>NOT</b> handle percentages correctly;
     * use {@link CssPixelValueConverter#pixelValue(DomElement, CssValue)} if you need percentage support.
     * @param value the length value to convert to a pixel length value
     * @return the specified length value as a pixel length value
     * @see CssPixelValueConverter#pixelString(DomElement, CssValue)
     */
    @SuppressWarnings("PMD.UseEqualsToCompareStrings") // EMPTY_FINAL is a marker compared by identity
    private static String pixelString(final String value) {
        // EMPTY_FINAL is a marker compared by identity (an empty value is converted to '0px')
        if (EMPTY_FINAL == value || value.endsWith("px")) {
            return value;
        }
        return CssPixelValueConverter.pixelValue(value) + "px";
    }
}
