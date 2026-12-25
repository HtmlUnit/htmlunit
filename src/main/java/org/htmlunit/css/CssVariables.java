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

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.UnaryOperator;

import org.htmlunit.util.StringUtils;

/**
 * Replaces the {@code var()} and the {@code env()} functions of a css value.
 *
 * @see <a href="https://drafts.csswg.org/css-variables/">CSS Custom Properties for Cascading Variables</a>
 *
 * @author Ronald Brill
 */
final class CssVariables {

    /** Limit the result to be safe; the same variable may be used more than once. */
    private static final int MAX_LENGTH = 100_000;
    private static final int MAX_DEPTH = 100;
    private static final int MAX_REPLACEMENTS = 10_000;

    private final UnaryOperator<String> customProperties_;
    private final Set<String> active_ = new HashSet<>();
    private int replacements_;

    /**
     * Ctor.
     *
     * @param customProperties returns the value of a custom property or {@code null} if there is no value
     */
    CssVariables(final UnaryOperator<String> customProperties) {
        customProperties_ = customProperties;
    }

    /**
     * Replaces all the functions.
     *
     * @param value the value
     * @return the value without the functions or {@code null} if the value is invalid
     */
    String substitute(final String value) {
        return substitute(value, 0);
    }

    private String substitute(final String value, final int depth) {
        replacements_++;
        if (depth > MAX_DEPTH || replacements_ > MAX_REPLACEMENTS) {
            return null;
        }

        final StringBuilder sb = new StringBuilder();
        int pos = 0;
        while (pos < value.length()) {
            final char c = value.charAt(pos);
            if (c == '"' || c == '\'') {
                final int end = skipString(value, pos);
                sb.append(value, pos, end);
                pos = end;
                continue;
            }

            final boolean isVar = isFunction(value, pos, "var(");
            if (isVar || isFunction(value, pos, "env(")) {
                final int start = pos + 4;
                final int end = findEnd(value, start, false);
                final String replacement = resolve(value.substring(start, end), isVar, depth);
                if (replacement == null) {
                    return null;
                }
                // a replacement is never part of the token before or after
                sb.append(' ').append(replacement).append(' ');
                if (sb.length() > MAX_LENGTH) {
                    return null;
                }
                pos = Math.min(end + 1, value.length());
                continue;
            }

            sb.append(c);
            pos++;
        }
        return sb.toString();
    }

    private String resolve(final String arguments, final boolean isVar, final int depth) {
        final int comma = findEnd(arguments, 0, true);
        final String name = arguments.substring(0, comma).trim();

        if (isVar) {
            if (!name.startsWith("--")) {
                return null;
            }
            // a cycle is invalid
            if (active_.add(name)) {
                try {
                    final String value = customProperties_.apply(name);
                    final String replacement = value == null ? null : substitute(value, depth + 1);
                    if (replacement != null) {
                        return replacement;
                    }
                }
                finally {
                    active_.remove(name);
                }
            }
        }
        else if (name.toLowerCase(Locale.ROOT).startsWith("safe-area-inset-")) {
            return "0px";
        }

        if (comma == arguments.length()) {
            return null;
        }
        return substitute(arguments.substring(comma + 1), depth + 1);
    }

    private static boolean isFunction(final String value, final int pos, final String function) {
        if (!StringUtils.startsWithIgnoreCase(value.substring(pos, Math.min(pos + 4, value.length())), function)) {
            return false;
        }
        final char before = pos == 0 ? ' ' : value.charAt(pos - 1);
        return before != '-' && before != '_' && !Character.isLetterOrDigit(before);
    }

    private static int skipString(final String value, final int start) {
        final char quote = value.charAt(start);
        int pos = start + 1;
        while (pos < value.length()) {
            final char c = value.charAt(pos);
            if (c == '\\') {
                pos++;
            }
            else if (c == quote) {
                return pos + 1;
            }
            pos++;
        }
        return value.length();
    }

    /**
     * Returns the position of the closing parenthesis or the first comma.
     * @param value the text
     * @param start the start position
     * @param comma true if looking for the comma
     * @return the position or the length of the text if not found
     */
    private static int findEnd(final String value, final int start, final boolean comma) {
        int depth = 0;
        int pos = start;
        while (pos < value.length()) {
            final char c = value.charAt(pos);
            if (c == '"' || c == '\'') {
                pos = skipString(value, pos);
                continue;
            }
            if (c == '(') {
                depth++;
            }
            else if (c == ')') {
                if (depth == 0) {
                    return comma ? value.length() : pos;
                }
                depth--;
            }
            else if (comma && c == ',' && depth == 0) {
                return pos;
            }
            pos++;
        }
        return value.length();
    }
}
