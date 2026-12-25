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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.htmlunit.html.impl.Color;
import org.htmlunit.util.StringUtils;

/**
 * Splits the text of a css value into tokens and checks the type of these tokens.
 * This is only the part of the css syntax needed to split the shorthand properties
 * (see {@link CssShorthands}).
 * <p>
 * The tokens are already serialized like the browsers do this; numbers are normalized
 * ({@code .5EM} is {@code 0.5em}), strings and urls are using double quotes and the
 * simple colors are using the {@code rgb(r, g, b)} notation. Functions (including the arguments)
 * and the grid line names ({@code [a b]}) are one token. The case of the identifiers
 * is unchanged, because this might be a name.
 * </p>
 *
 * @author Ronald Brill
 */
final class CssTokens {

    /** The token separating the layers. */
    static final String COMMA = ",";

    /** The slash token. */
    static final String SLASH = "/";

    private static final int MAX_NUMBER_LENGTH = 40;

    private static final Set<String> LENGTH_UNITS = Set.of(
            "px", "cm", "mm", "q", "in", "pt", "pc",
            "em", "rem", "ex", "rex", "ch", "rch", "cap", "rcap", "ic", "ric", "lh", "rlh",
            "vw", "svw", "lvw", "dvw", "vh", "svh", "lvh", "dvh", "vi", "svi", "lvi", "dvi", "vb", "svb", "lvb", "dvb",
            "vmin", "svmin", "lvmin", "dvmin", "vmax", "svmax", "lvmax", "dvmax",
            "cqw", "cqh", "cqi", "cqb", "cqmin", "cqmax");

    private static final Set<String> TIME_UNITS = Set.of("s", "ms");
    private static final Set<String> ANGLE_UNITS = Set.of("deg", "grad", "rad", "turn");

    private static final Set<String> MATH_FUNCTIONS = Set.of(
            "calc", "-webkit-calc", "-moz-calc", "min", "max", "clamp", "round", "mod", "rem",
            "sin", "cos", "tan", "asin", "acos", "atan", "atan2", "pow", "sqrt", "hypot", "log", "exp",
            "abs", "sign", "progress", "calc-size", "anchor", "anchor-size", "fit-content", "random",
            "sibling-index", "sibling-count");

    private static final Set<String> COLOR_FUNCTIONS = Set.of(
            "rgb", "rgba", "hsl", "hsla", "hwb", "lab", "lch", "oklab", "oklch", "color", "color-mix",
            "light-dark", "contrast-color", "device-cmyk", "alpha");

    private static final Set<String> COLOR_KEYWORDS = Set.of(
            "transparent", "currentcolor",
            "accentcolor", "accentcolortext", "activetext", "buttonborder", "buttonface", "buttontext",
            "canvas", "canvastext", "field", "fieldtext", "graytext", "highlight", "highlighttext",
            "linktext", "mark", "marktext", "selecteditem", "selecteditemtext", "visitedtext",
            // deprecated
            "activeborder", "activecaption", "appworkspace", "background", "buttonhighlight", "buttonshadow",
            "captiontext", "inactiveborder", "inactivecaption", "inactivecaptiontext", "infobackground",
            "infotext", "menu", "menutext", "scrollbar", "threeddarkshadow", "threedface", "threedhighlight",
            "threedlightshadow", "threedshadow", "window", "windowframe", "windowtext",
            "-webkit-activelink", "-webkit-focus-ring-color", "-webkit-link", "-webkit-text");

    private static final Set<String> IMAGE_FUNCTIONS = Set.of(
            "url", "src", "image", "image-set", "-webkit-image-set", "cross-fade", "-webkit-cross-fade",
            "element", "-moz-element", "paint", "-webkit-canvas", "-webkit-gradient");

    private static final Set<String> TIMING_FUNCTIONS = Set.of("cubic-bezier", "steps", "linear");

    /** Functions replaced at computed value time; the value is not known before. */
    private static final Pattern SUBSTITUTION = Pattern.compile("(?<![\\w-])(?:var|env)\\(",
                                                                        Pattern.CASE_INSENSITIVE);

    private static final Pattern RGB = Pattern.compile("(?<r>\\d{1,3})(?:\\s*,\\s*|\\s+)(?<g>\\d{1,3})"
                + "(?:\\s*,\\s*|\\s+)(?<b>\\d{1,3})(?:\\s*[,/]\\s*(?<a>\\d*\\.?\\d+)(?<p>%?))?");

    private final String text_;
    private int pos_;

    private CssTokens(final String text) {
        text_ = text;
    }

    /**
     * Splits the value into tokens.
     *
     * @param value the text of the value
     * @return the tokens or {@code null} if this is not a valid value
     */
    static List<String> tokenize(final String value) {
        return new CssTokens(value).tokenize();
    }

    private List<String> tokenize() {
        final List<String> tokens = new ArrayList<>();
        final int length = text_.length();
        while (pos_ < length) {
            final char c = text_.charAt(pos_);
            final String token;
            if (isWhitespace(c)) {
                pos_++;
                continue;
            }
            else if (c == ',' || c == '/') {
                if (c == '/' && charAt(pos_ + 1) == '*') {
                    final int end = text_.indexOf("*/", pos_ + 2);
                    pos_ = end == -1 ? length : end + 2;
                    continue;
                }
                pos_++;
                token = c == ',' ? COMMA : SLASH;
            }
            else if (c == '"' || c == '\'') {
                token = readString();
            }
            else if (c == '#') {
                final int start = pos_;
                pos_++;
                readName();
                token = hexColor(text_.substring(start, pos_));
            }
            else if (c == '[') {
                token = readLineNames();
            }
            else if (startsNumber(pos_)) {
                token = readNumber();
            }
            else if (isNameChar(c) || c == '\\') {
                token = readNameOrFunction();
            }
            else {
                return null;
            }

            if (token == null) {
                return null;
            }
            tokens.add(token);
        }
        return tokens;
    }

    private char charAt(final int index) {
        return index < text_.length() ? text_.charAt(index) : '\0';
    }

    private String readString() {
        final char quote = text_.charAt(pos_);
        final StringBuilder sb = new StringBuilder("\"");
        pos_++;
        while (pos_ < text_.length()) {
            final char c = text_.charAt(pos_);
            pos_++;
            if (c == quote) {
                break;
            }
            if (isNewline(c)) {
                return null;
            }
            if (c == '\\' && pos_ < text_.length()) {
                sb.append(c).append(text_.charAt(pos_));
                pos_++;
            }
            else if (c == '"') {
                sb.append("\\\"");
            }
            else if (c != '\\') {
                sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    private String readLineNames() {
        pos_++;
        final StringBuilder sb = new StringBuilder("[");
        while (pos_ < text_.length()) {
            final char c = text_.charAt(pos_);
            if (c == ']') {
                pos_++;
                break;
            }
            if (isWhitespace(c)) {
                pos_++;
                continue;
            }
            if (!isNameChar(c) && c != '\\') {
                return null;
            }
            if (sb.length() > 1) {
                sb.append(' ');
            }
            final int start = pos_;
            readName();
            sb.append(text_, start, pos_);
        }
        return sb.append(']').toString();
    }

    private void readName() {
        while (pos_ < text_.length()) {
            final char c = text_.charAt(pos_);
            if (c == '\\') {
                pos_++;
            }
            else if (!isNameChar(c)) {
                return;
            }
            pos_++;
        }
        pos_ = text_.length();
    }

    private boolean startsNumber(final int start) {
        int pos = start;
        char c = charAt(pos);
        if (c == '+' || c == '-') {
            pos++;
            c = charAt(pos);
        }
        return isDigit(c) || c == '.' && isDigit(charAt(pos + 1));
    }

    private String readNumber() {
        final int start = pos_;
        pos_++;
        while (isDigit(charAt(pos_)) || charAt(pos_) == '.' && isDigit(charAt(pos_ + 1))) {
            pos_++;
        }
        final char next = charAt(pos_);
        if ((next == 'e' || next == 'E')
                && (isDigit(charAt(pos_ + 1))
                        || (charAt(pos_ + 1) == '-' || charAt(pos_ + 1) == '+') && isDigit(charAt(pos_ + 2)))) {
            pos_ += 2;
            while (isDigit(charAt(pos_))) {
                pos_++;
            }
        }
        final String number = normalizeNumber(text_.substring(start, pos_));

        if (charAt(pos_) == '%') {
            pos_++;
            return number + '%';
        }
        final int unitStart = pos_;
        readName();
        return number + text_.substring(unitStart, pos_).toLowerCase(Locale.ROOT);
    }

    private static String normalizeNumber(final String number) {
        if (number.length() > MAX_NUMBER_LENGTH) {
            return number;
        }
        boolean digitsOnly = number.charAt(0) != '0' || number.length() == 1;
        for (int i = 0; digitsOnly && i < number.length(); i++) {
            digitsOnly = isDigit(number.charAt(i));
        }
        if (digitsOnly) {
            return number;
        }

        try {
            final BigDecimal value = new BigDecimal(number);
            if (value.signum() == 0) {
                return "0";
            }
            if (Math.abs((long) value.scale()) > MAX_NUMBER_LENGTH) {
                return number;
            }
            return value.stripTrailingZeros().toPlainString();
        }
        catch (final NumberFormatException e) {
            // e.g. more than one decimal point
            return number;
        }
    }

    private String readNameOrFunction() {
        final int start = pos_;
        readName();
        final String name = text_.substring(start, pos_);
        if (charAt(pos_) != '(') {
            return name;
        }

        pos_++;
        final String functionName = name.toLowerCase(Locale.ROOT);
        if ("url".equals(functionName)) {
            return readUrl();
        }

        final String arguments = readArguments();
        if (arguments == null) {
            return null;
        }
        if (functionName.startsWith("rgb")) {
            final String color = rgbColor(arguments);
            if (color != null) {
                return color;
            }
        }
        else if (functionName.startsWith("hsl")) {
            final Color color = StringUtils.findColorHSL("hsl(" + arguments + ")");
            if (color != null) {
                return StringUtils.formatColor(color);
            }
        }
        return functionName + '(' + arguments + ')';
    }

    private String readUrl() {
        while (isWhitespace(charAt(pos_))) {
            pos_++;
        }
        if (charAt(pos_) == '"' || charAt(pos_) == '\'') {
            final String url = readString();
            if (url == null) {
                return null;
            }
            while (isWhitespace(charAt(pos_))) {
                pos_++;
            }
            if (pos_ < text_.length()) {
                if (text_.charAt(pos_) != ')') {
                    return null;
                }
                pos_++;
            }
            return "url(" + url + ')';
        }

        int end = text_.indexOf(')', pos_);
        if (end == -1) {
            // the url ends at the end of the text
            end = text_.length();
        }
        final int start = pos_;
        pos_ = Math.min(end + 1, text_.length());
        while (end > start && isWhitespace(text_.charAt(end - 1))) {
            end--;
        }
        for (int i = start; i < end; i++) {
            final char c = text_.charAt(i);
            if (c <= ' ' || c == '"' || c == '\'' || c == '(' || c == 127) {
                return null;
            }
        }
        return "url(\"" + text_.substring(start, end) + "\")";
    }

    /**
     * Reads the arguments of a function up to the closing parenthesis.
     * @return the arguments with normalized white space
     */
    private String readArguments() {
        final StringBuilder sb = new StringBuilder();
        int depth = 0;
        while (pos_ < text_.length()) {
            final char c = text_.charAt(pos_);
            if (c == '"' || c == '\'') {
                final String string = readString();
                if (string == null) {
                    return null;
                }
                sb.append(string);
                continue;
            }

            pos_++;
            if (c == ')') {
                if (depth == 0) {
                    break;
                }
                depth--;
                trimEnd(sb);
                sb.append(c);
            }
            else if (c == '(') {
                depth++;
                sb.append(c);
            }
            else if (c == ',') {
                trimEnd(sb);
                sb.append(", ");
            }
            else if (isWhitespace(c)) {
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ' && sb.charAt(sb.length() - 1) != '(') {
                    sb.append(' ');
                }
            }
            else if (c == ';' || c == '!' || c == '{' || c == '}') {
                return null;
            }
            else {
                sb.append(c);
            }
        }
        trimEnd(sb);
        sb.append(")".repeat(depth));
        return sb.toString();
    }

    private static void trimEnd(final StringBuilder sb) {
        while (sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') {
            sb.setLength(sb.length() - 1);
        }
    }

    private static String hexColor(final String token) {
        final Color color = StringUtils.asColorHexadecimal(token);
        if (color != null) {
            return StringUtils.formatColor(color);
        }

        final int length = token.length() - 1;
        if (length != 4 && length != 8) {
            return token;
        }
        final int[] channels = new int[4];
        for (int i = 0; i < 4; i++) {
            final int high = Character.digit(token.charAt(length == 4 ? i + 1 : 2 * i + 1), 16);
            final int low = Character.digit(token.charAt(length == 4 ? i + 1 : 2 * i + 2), 16);
            if (high == -1 || low == -1) {
                return token;
            }
            channels[i] = 16 * high + low;
        }
        final double alpha = Math.round(channels[3] / 255d * 100) / 100d;
        return rgbColor(channels[0], channels[1], channels[2], alpha);
    }

    private static String rgbColor(final String arguments) {
        final Matcher matcher = RGB.matcher(arguments);
        if (!matcher.matches()) {
            return null;
        }
        double alpha = 1;
        if (matcher.group("a") != null) {
            alpha = Double.parseDouble(matcher.group("a"));
            if (!matcher.group("p").isEmpty()) {
                alpha = alpha / 100;
            }
        }
        return rgbColor(Integer.parseInt(matcher.group("r")), Integer.parseInt(matcher.group("g")),
                Integer.parseInt(matcher.group("b")), alpha);
    }

    private static String rgbColor(final int red, final int green, final int blue, final double alpha) {
        final String channels = Math.min(red, 255) + ", " + Math.min(green, 255) + ", " + Math.min(blue, 255);
        if (alpha >= 1) {
            return "rgb(" + channels + ")";
        }
        return "rgba(" + channels + ", " + normalizeNumber(Double.toString(alpha)) + ")";
    }

    private static boolean isDigit(final char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isNameChar(final char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || isDigit(c) || c == '-' || c == '_' || c >= 128;
    }

    private static boolean isWhitespace(final char c) {
        return c == ' ' || c == '\t' || isNewline(c);
    }

    private static boolean isNewline(final char c) {
        return c == '\n' || c == '\r' || c == '\f';
    }

    /**
     * Checks for functions ({@code var()} and {@code env()}) replaced at computed value time.
     *
     * @param value the text of the value
     * @return true if the value contains a function that has to be replaced before the value can be split
     */
    static boolean hasSubstitution(final String value) {
        return value.indexOf('(') != -1 && SUBSTITUTION.matcher(value).find();
    }

    /**
     * Checks if the parser returns exactly the same text for this value. This is a fast check; only
     * identifiers and simple numbers (with or without a unit), separated by one blank, are supported.
     *
     * @param value the text of the value
     * @return true if the value is already normalized
     */
    static boolean isNormalized(final String value) {
        final int length = value.length();
        int start = 0;
        while (start < length) {
            int end = value.indexOf(' ', start);
            if (end == -1) {
                end = length;
            }
            if (!isNormalized(value, start, end)) {
                return false;
            }
            start = end + 1;
        }
        return length > 0 && value.charAt(length - 1) != ' ';
    }

    private static boolean isNormalized(final String value, final int start, final int end) {
        if (start == end) {
            return false;
        }
        int pos = start;
        if (isLetter(value.charAt(pos))) {
            while (pos < end && (isLetter(value.charAt(pos)) || value.charAt(pos) == '-')) {
                pos++;
            }
            // the only keyword converted to lower case by the parser
            return pos == end
                    && (end - start != 7
                            || !value.regionMatches(true, start, "inherit", 0, 7)
                            || value.startsWith("inherit", start));
        }

        final boolean negative = value.charAt(pos) == '-';
        if (negative) {
            pos++;
        }
        final int numberStart = pos;
        while (pos < end && isDigit(value.charAt(pos))) {
            pos++;
        }
        int digits = pos - numberStart;
        // no leading zeros
        if (digits == 0 || digits > 1 && value.charAt(numberStart) == '0') {
            return false;
        }
        boolean zero = digits == 1 && value.charAt(numberStart) == '0';
        if (pos < end && value.charAt(pos) == '.') {
            pos++;
            final int fractionStart = pos;
            while (pos < end && isDigit(value.charAt(pos))) {
                pos++;
            }
            // no trailing zeros
            if (pos == fractionStart || value.charAt(pos - 1) == '0') {
                return false;
            }
            digits += pos - fractionStart;
            zero = false;
        }
        if (negative && zero || digits > 6) {
            return false;
        }
        return pos == end
                || value.charAt(pos) == '%' && pos + 1 == end
                || value.startsWith("px", pos) && pos + 2 == end
                || value.startsWith("em", pos) && pos + 2 == end;
    }

    private static boolean isLetter(final char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
    }

    /**
     * Splits the tokens at the given separator.
     *
     * @param tokens the tokens
     * @param separator the separator ({@link #COMMA} or {@link #SLASH})
     * @return the parts; a part is empty if there are no tokens
     */
    static List<List<String>> split(final List<String> tokens, final String separator) {
        final List<List<String>> parts = new ArrayList<>();
        int start = 0;
        for (int i = 0; i < tokens.size(); i++) {
            if (separator.equals(tokens.get(i))) {
                parts.add(tokens.subList(start, i));
                start = i + 1;
            }
        }
        parts.add(tokens.subList(start, tokens.size()));
        return parts;
    }

    /**
     * Splits an already normalized value into the comma separated layers.
     *
     * @param value the normalized value
     * @return the layers
     */
    static List<String> splitLayers(final String value) {
        final List<String> layers = new ArrayList<>();
        int depth = 0;
        boolean quoted = false;
        int start = 0;
        for (int i = 0; i < value.length(); i++) {
            final char c = value.charAt(i);
            if (quoted) {
                if (c == '\\') {
                    i++;
                }
                else if (c == '"') {
                    quoted = false;
                }
            }
            else if (c == '"') {
                quoted = true;
            }
            else if (c == '(') {
                depth++;
            }
            else if (c == ')') {
                depth--;
            }
            else if (c == ',' && depth == 0) {
                layers.add(value.substring(start, i).trim());
                start = i + 1;
            }
        }
        layers.add(value.substring(start).trim());
        return layers;
    }

    /**
     * Checks for a function token.
     *
     * @param token the token
     * @return the (lower case) name of the function or {@code null}
     */
    private static String functionName(final String token) {
        final int end = token.indexOf('(');
        if (end < 1 || token.charAt(0) == '"') {
            return null;
        }
        return token.substring(0, end);
    }

    /**
     * Checks for an identifier.
     *
     * @param token the token
     * @return true if this is an identifier
     */
    static boolean isIdent(final String token) {
        final char c = token.charAt(0);
        return (isNameChar(c) || c == '\\')
                && !isDigit(c)
                && token.indexOf('(') == -1
                && unit(token) == null;
    }

    /**
     * Checks for a string.
     *
     * @param token the token
     * @return true if this is a string
     */
    static boolean isString(final String token) {
        return token.charAt(0) == '"';
    }

    /**
     * Checks for the line names of a grid ({@code [name1 name2]}).
     *
     * @param token the token
     * @return true if these are line names
     */
    static boolean isLineNames(final String token) {
        return token.charAt(0) == '[';
    }

    private static boolean isMath(final String token) {
        final String name = functionName(token);
        return name != null && MATH_FUNCTIONS.contains(name);
    }

    /**
     * Returns the unit of a number, a percentage or a dimension.
     * @param token the token
     * @return the unit (empty for a number) or {@code null} if this is not a numeric token
     */
    private static String unit(final String token) {
        if (token.isEmpty()) {
            return null;
        }
        int pos = 0;
        if (token.charAt(0) == '-' || token.charAt(0) == '+') {
            pos++;
        }
        final int start = pos;
        int points = 0;
        while (pos < token.length() && (isDigit(token.charAt(pos)) || token.charAt(pos) == '.')) {
            if (token.charAt(pos) == '.') {
                points++;
            }
            pos++;
        }
        if (pos == start || points > 1) {
            return null;
        }
        return token.substring(pos);
    }

    /**
     * Checks for a length.
     *
     * @param token the token
     * @param percentage true if percentages are allowed also
     * @param negative true if negative values are allowed
     * @return the token (a zero without a unit is returned as '0px') or {@code null} if this is not a length
     */
    static String length(final String token, final boolean percentage, final boolean negative) {
        if ("0".equals(token)) {
            return "0px";
        }
        final String unit = unit(token);
        if (unit == null) {
            return isMath(token) ? token : null;
        }
        if (!negative && token.charAt(0) == '-') {
            return null;
        }
        return LENGTH_UNITS.contains(unit) || percentage && "%".equals(unit) ? token : null;
    }

    /**
     * Checks for a number.
     *
     * @param token the token
     * @param negative true if negative values are allowed
     * @return true if this is a number
     */
    static boolean isNumber(final String token, final boolean negative) {
        final String unit = unit(token);
        if (unit == null) {
            return isMath(token);
        }
        return unit.isEmpty() && (negative || token.charAt(0) != '-');
    }

    /**
     * Checks for a plain number (no function).
     *
     * @param token the token
     * @return true if this is a plain number
     */
    static boolean isPlainNumber(final String token) {
        return "".equals(unit(token));
    }

    /**
     * Checks for an integer.
     *
     * @param token the token
     * @return true if this is an integer
     */
    static boolean isInteger(final String token) {
        return isPlainNumber(token) && token.indexOf('.') == -1;
    }

    /**
     * Checks for a percentage.
     *
     * @param token the token
     * @return true if this is a percentage
     */
    static boolean isPercentage(final String token) {
        return "%".equals(unit(token));
    }

    /**
     * Checks for a time.
     *
     * @param token the token
     * @return true if this is a time
     */
    static boolean isTime(final String token) {
        final String unit = unit(token);
        return unit == null ? isMath(token) : TIME_UNITS.contains(unit);
    }

    /**
     * Checks for an angle.
     *
     * @param token the token
     * @return true if this is an angle
     */
    static boolean isAngle(final String token) {
        final String unit = unit(token);
        return unit != null && ANGLE_UNITS.contains(unit);
    }

    /**
     * Checks for a color.
     *
     * @param token the token
     * @return the token (keywords are lower case) or {@code null} if this is not a color
     */
    static String color(final String token) {
        final String name = functionName(token);
        if (name != null) {
            return COLOR_FUNCTIONS.contains(name) ? token : null;
        }
        final String keyword = token.toLowerCase(Locale.ROOT);
        return COLOR_KEYWORDS.contains(keyword) || CssColors.isColorKeyword(keyword) ? keyword : null;
    }

    /**
     * Checks for an image.
     *
     * @param token the token
     * @return true if this is an image
     */
    static boolean isImage(final String token) {
        final String name = functionName(token);
        return name != null && (IMAGE_FUNCTIONS.contains(name) || name.endsWith("-gradient"));
    }

    /**
     * Checks for a url.
     *
     * @param token the token
     * @return true if this is a url
     */
    static boolean isUrl(final String token) {
        return "url".equals(functionName(token));
    }

    /**
     * Checks for a function.
     *
     * @param token the token
     * @param names the names of the functions
     * @return true if this is one of the functions
     */
    static boolean isFunction(final String token, final String... names) {
        final String functionName = functionName(token);
        if (functionName != null) {
            for (final String name : names) {
                if (name.equals(functionName)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks for one of the functions defining a timing.
     *
     * @param token the token
     * @return true if this is a timing function
     */
    static boolean isTimingFunction(final String token) {
        final String name = functionName(token);
        return name != null && TIMING_FUNCTIONS.contains(name);
    }

    /**
     * Checks for a keyword.
     *
     * @param token the token
     * @param keywords the (lower case) keywords
     * @return the lower case keyword or {@code null} if the token is not one of the keywords
     */
    static String keyword(final String token, final String... keywords) {
        for (final String keyword : keywords) {
            if (keyword.equalsIgnoreCase(token)) {
                return keyword;
            }
        }
        return null;
    }
}
