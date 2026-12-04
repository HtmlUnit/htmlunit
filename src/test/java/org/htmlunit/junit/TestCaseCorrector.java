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
package org.htmlunit.junit;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.apache.commons.io.FileUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.htmlunit.BrowserVersion;
import org.htmlunit.CodeStyleTest;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.general.HostExtractor;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.opentest4j.AssertionFailedError;

/**
 * This is meant to automatically correct the test case to put either the real browser expectations,
 * or the {@link HtmlUnitNYI} annotation for HtmlUnit.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public final class TestCaseCorrector implements TestExecutionExceptionHandler {

    /** The browsers in the order of the annotation entries. */
    private static final List<String> BROWSERS = List.of("CHROME", "EDGE", "FF", "FF_ESR");

    /** The start of the {@link HtmlUnitNYI} annotation. */
    private static final String NYI_PREFIX = "    @HtmlUnitNYI(";

    /** The maximum length of a source line. */
    private static final int MAX_LINE_LENGTH = 120;

    /** The column of the second and following browser expectations of an annotation. */
    private static final int ALERTS_ENTRY_COLUMN = 12;

    /** Matches an expectation that starts with the name of the browser (or DEFAULT). */
    private static final Pattern BROWSER_EXPECTATION = Pattern.compile("^(DEFAULT|CHROME|EDGE|FF|FF_ESR) = ");

    /**
     * {@inheritDoc}
     */
    @Override
    public void handleTestExecutionException(final ExtensionContext context,
                    final Throwable throwable) throws Throwable {

        final Object testInstance = context.getRequiredTestInstance();

        if (Boolean.parseBoolean(System.getProperty(WebDriverTestCase.AUTOFIX_))
                && testInstance instanceof WebDriverTestCase webDriverTestCase) {
            final Method testMethod = context.getRequiredTestMethod();
            final boolean realBrowser = webDriverTestCase.useRealBrowser();
            final BrowserVersion browserVersion = webDriverTestCase.getBrowserVersion();

            correct(testMethod, realBrowser, browserVersion, throwable);
        }

        throw throwable;
    }

    /**
     * Corrects the expectations of the given test method.
     * <p>For a real browser the {@code @Alerts} entry of the browser is replaced by the actual value.
     * For HtmlUnit an {@link HtmlUnitNYI} entry with the actual value is added for the browser
     * (or removed if the actual value matches the expectation of the real browser).</p>
     *
     * @param method the test method
     * @param realBrowser whether the test was running with a real browser
     * @param browserVersion the browser
     * @param t the failure
     * @throws IOException in case of error
     */
    static void correct(final Method method, final boolean realBrowser, final BrowserVersion browserVersion,
                    final Throwable t) throws IOException {
        if (!(t instanceof AssertionFailedError failure) || failure.getActual() == null) {
            // only a difference between expected and actual value can be corrected
            return;
        }

        final String testRoot = "src/test/java/";
        String browserString = browserVersion.getNickname().toUpperCase(Locale.ROOT);
        browserString = browserString.replace('-', '_'); // FF-ESR-> FF_ESR

        final File file = new File(testRoot + method.getDeclaringClass().getName().replace('.', '/') + ".java");
        final List<String> lines = FileUtils.readLines(file, UTF_8);
        final String methodLine = "    public void " + method.getName() + "()";
        if (realBrowser) {
            String defaultExpectation = null;
            for (int i = 0; i < lines.size(); i++) {
                if ("    @Default".equals(lines.get(i))) {
                    defaultExpectation = getDefaultExpectation(lines, i);
                }
                if (lines.get(i).startsWith(methodLine)) {
                    i = addExpectation(lines, i, browserString, failure);
                    break;
                }
                if (i == lines.size() - 2) {
                    addMethodWithExpectation(lines, i, browserString, method.getName(), failure,
                            defaultExpectation);
                    break;
                }
            }
        }
        else {
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).startsWith(methodLine)) {
                    addHtmlUnitNYI(lines, i, browserString, getActualString(browserString, failure));
                    break;
                }
            }
        }
        FileUtils.writeLines(file, UTF_8.name(), lines);
    }

    private static String getDefaultExpectation(final List<String> lines, final int defaultIndex) {
        int index = defaultIndex;
        while (index >= 0 && !lines.get(index).contains("Alerts")) {
            index--;
        }
        if (index >= 0) {
            final String line = lines.get(index);
            return line.substring(line.indexOf('"') + 1, line.lastIndexOf('"'));
        }
        return null;
    }

    private static int addExpectation(final List<String> lines, int i,
            final String browserString, final AssertionFailedError comparisonFailure) {
        while (!lines.get(i).startsWith("    @Alerts")) {
            i--;
        }
        final List<String> alerts = CodeStyleTest.alertsToList(lines, i);
        // an expectation without a browser (e.g. @Alerts({"a", "b"})) is the default one;
        // name it before sorting, otherwise it ends up behind the browser specific ones
        // (the following lines of the value are moved to the right by the length of the prefix)
        alerts.replaceAll(alert -> BROWSER_EXPECTATION.matcher(alert).lookingAt()
                ? alert
                : "DEFAULT = " + alert.replace("\n", "\n" + " ".repeat("DEFAULT = ".length())));
        alerts.removeIf(s -> s.startsWith(browserString + " = "));
        alerts.add(browserString + " = " + getActualString(browserString, comparisonFailure));
        lines.remove(i);
        while (lines.get(i).startsWith("        ")) {
            lines.remove(i);
        }

        Collections.sort(alerts);
        String defaultAlert = null;
        for (final String alert : alerts) {
            if (alert.startsWith("DEFAULT = ")) {
                defaultAlert = alert;
                break;
            }
        }

        if (defaultAlert != null) {
            alerts.remove(defaultAlert);
            alerts.add(0, defaultAlert);
        }

        for (int x = 0; x < alerts.size(); x++) {
            String line = alerts.get(x);
            if (x == 0) {
                line = "    @Alerts(" + line;
            }
            else {
                line = "            " + line;
            }
            if (x < alerts.size() - 1) {
                line += ",";
            }
            else {
                line += ")";
            }
            lines.add(i++, line);
        }
        return i;
    }

    /**
     * Returns the actual value of the given failure formatted as expectation for the given browser.
     *
     * <p>The verify methods of {@link WebDriverTestCase} (e.g. {@code loadPageVerifyTitle2()}) compare
     * all alerts joined by the section sign (every alert is followed by one). In this case the value is split
     * into the single alerts again; more than one alert results in an array. The array is written
     * in one line if it fits (also as first entry of {@code @HtmlUnitNYI}), otherwise with one alert per line:</p>
     * <pre>
     * CHROME = {"first", "second"}
     *
     * CHROME = {"a long first alert ...",
     *           "a long second alert ..."}
     * </pre>
     * <p>No alerts at all result in an empty array ({@code CHROME = {}}).</p>
     *
     * @param browserString the browser (e.g. {@code CHROME}) the expectation is for
     * @param failure the failure
     * @return the expectation
     */
    private static String getActualString(final String browserString, final AssertionFailedError failure) {
        String actual = failure.getActual().getStringRepresentation();

        // WebTestCase.assertEquals(String[], List<String>) compares List#toString(), e.g. "[a, b]"
        // -> drop only the surrounding brackets, never an arbitrary last char
        if (actual.length() >= 2 && actual.startsWith("[") && actual.endsWith("]")) {
            actual = actual.substring(1, actual.length() - 1);
        }

        // no alerts at all
        if (actual.isEmpty()) {
            return "{}";
        }

        if (actual.charAt(actual.length() - 1) == '\u00A7') {
            final String[] alerts = actual.substring(0, actual.length() - 1).split("\u00A7", -1);
            if (alerts.length > 1) {
                final String oneLine = toOneLineArray(alerts);
                // the first entry of @HtmlUnitNYI starts in the largest column; the line ends with ',' or ')'
                if (NYI_PREFIX.length() + browserString.length() + " = ".length() + oneLine.length() + 1
                        <= MAX_LINE_LENGTH) {
                    return oneLine;
                }

                // align the following lines with the first alert after the '{'
                final String indent = " ".repeat(("            " + browserString + " = {").length());

                final StringBuilder builder = new StringBuilder("{");
                for (int i = 0; i < alerts.length; i++) {
                    if (i > 0) {
                        builder.append(',').append(System.lineSeparator()).append(indent);
                    }
                    builder.append(toJavaString(alerts[i], indent));
                }
                return builder.append('}').toString();
            }
            actual = alerts[0];
        }

        return toJavaString(actual, "            ");
    }

    /**
     * Returns the alerts as array in one line.
     *
     * @param alerts the alerts
     * @return the array
     */
    static String toOneLineArray(final String[] alerts) {
        final StringBuilder builder = new StringBuilder("{");
        for (int i = 0; i < alerts.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append('"').append(StringEscapeUtils.escapeJava(alerts[i])).append('"');
        }
        return builder.append('}').toString();
    }

    /**
     * Converts the given value into a (quoted and escaped) Java string; long values
     * are split into several lines.
     *
     * @param value the value
     * @param indent the indentation of the current line
     * @return the Java string
     */
    private static String toJavaString(final String value, final String indent) {
        final int lineLength = 96;

        String actual = StringEscapeUtils.escapeJava(value);
        if (actual.length() > lineLength) {
            final StringBuilder builder = new StringBuilder();
            while (!actual.isEmpty()) {
                int length = actual.length();
                if (length > lineLength) {
                    length = actual.lastIndexOf(',', lineLength) + 1;
                    if (length == 0) {
                        length = lineLength;
                    }
                }
                if (!builder.isEmpty()) {
                    builder.append(System.lineSeparator()).append(indent).append("    + ");
                }
                builder.append('"').append(actual, 0, length).append('"');
                actual = actual.substring(length);
            }
            return builder.toString();
        }
        return "\"" + actual + "\"";
    }

    /**
     * Adds (or updates) the {@link HtmlUnitNYI} entry of the given browser for the test method.
     * There is no {@code DEFAULT} for {@link HtmlUnitNYI}; every browser has its own entry.
     * If the actual value matches the expectation of the real browser (the {@code @Alerts}),
     * the entry is removed; the annotation is removed if it has no entries.
     *
     * @param lines the lines of the source file
     * @param methodIndex the index of the line of the test method
     * @param browserString the browser (e.g. {@code CHROME})
     * @param actual the actual value as Java expression (see {@link #getActualString})
     */
    static void addHtmlUnitNYI(final List<String> lines, final int methodIndex,
            final String browserString, final String actual) {
        int alertsIndex = methodIndex - 1;
        while (alertsIndex >= 0 && !lines.get(alertsIndex).startsWith("    @Alerts")) {
            if (lines.get(alertsIndex).trim().isEmpty() || lines.get(alertsIndex).startsWith("    }")) {
                // no @Alerts for this method
                return;
            }
            alertsIndex--;
        }
        if (alertsIndex < 0) {
            return;
        }

        // the existing entries
        final List<NyiEntry> entries = new ArrayList<>();
        int insertIndex = annotationEnd(lines, alertsIndex) + 1;
        for (int i = insertIndex; i < methodIndex; i++) {
            if (lines.get(i).startsWith(NYI_PREFIX)) {
                final int end = annotationEnd(lines, i);
                entries.addAll(parseNyiEntries(lines, i, end));
                for (int j = i; j <= end; j++) {
                    lines.remove(i);
                }
                insertIndex = i;
                break;
            }
        }

        entries.removeIf(entry -> entry.browser().equals(browserString));
        final String expected = getExpectation(CodeStyleTest.alertsToList(lines, alertsIndex), browserString);
        if (expected == null || !compact(expected).equals(compact(actual))) {
            // the actual value was formatted for an entry starting in the column of the browser expectations
            entries.add(new NyiEntry(browserString, actual, ALERTS_ENTRY_COLUMN));
        }
        if (entries.isEmpty()) {
            return;
        }

        entries.sort(Comparator.comparingInt(entry -> BROWSERS.indexOf(entry.browser())));
        final List<String> nyiLines = new ArrayList<>();
        for (int e = 0; e < entries.size(); e++) {
            final NyiEntry entry = entries.get(e);
            final String prefix = e == 0 ? NYI_PREFIX : " ".repeat(ALERTS_ENTRY_COLUMN);
            final String[] valueLines = entry.value().split("\\R", -1);
            final int shift = prefix.length() - entry.column();
            for (int v = 0; v < valueLines.length; v++) {
                String line = valueLines[v];
                if (v == 0) {
                    line = prefix + entry.browser() + " = " + line;
                }
                else {
                    line = shift(line, shift);
                }
                if (v == valueLines.length - 1) {
                    line += e == entries.size() - 1 ? ")" : ",";
                }
                nyiLines.add(line);
            }
        }
        lines.addAll(insertIndex, nyiLines);
    }

    /**
     * An entry of {@link HtmlUnitNYI}.
     *
     * @param browser the browser (e.g. {@code CHROME})
     * @param value the value as Java expression; following lines are indented for an entry
     *        starting in the given column
     * @param column the column the entry (the browser name) starts in
     */
    private record NyiEntry(String browser, String value, int column) {
    }

    private static List<NyiEntry> parseNyiEntries(final List<String> lines, final int start, final int end) {
        final StringBuilder text = new StringBuilder();
        for (int i = start; i <= end; i++) {
            if (i > start) {
                text.append('\n');
            }
            text.append(lines.get(i));
        }
        // remove '@HtmlUnitNYI(' and the closing ')'
        final String content = text.substring(NYI_PREFIX.length(), text.lastIndexOf(")"));

        final List<NyiEntry> entries = new ArrayList<>();
        boolean first = true;
        for (final String part : splitTopLevel(content)) {
            int column = NYI_PREFIX.length();
            if (!first) {
                // the column of the browser name in its line
                final int newLine = part.lastIndexOf('\n', indexOfNonWhitespace(part));
                final int keyStart = indexOfNonWhitespace(part);
                column = newLine < 0 ? ALERTS_ENTRY_COLUMN : keyStart - newLine - 1;
            }
            first = false;

            final String entry = part.substring(indexOfNonWhitespace(part));
            final int equals = entry.indexOf(" = ");
            entries.add(new NyiEntry(entry.substring(0, equals).trim(), entry.substring(equals + 3), column));
        }
        return entries;
    }

    private static int indexOfNonWhitespace(final String text) {
        int i = 0;
        while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
            i++;
        }
        return i;
    }

    private static String shift(final String line, final int shift) {
        if (shift > 0) {
            return " ".repeat(shift) + line;
        }
        int remove = 0;
        while (remove < -shift && remove < line.length() && line.charAt(remove) == ' ') {
            remove++;
        }
        return line.substring(remove);
    }

    /**
     * Returns the index of the line where the annotation starting in the given line ends
     * (the closing parenthesis outside of strings).
     *
     * @param lines the lines
     * @param start the index of the line with the annotation
     * @return the index of the last line of the annotation
     */
    private static int annotationEnd(final List<String> lines, final int start) {
        int depth = 0;
        boolean insideString = false;
        boolean opened = false;
        for (int i = start; i < lines.size(); i++) {
            final String line = lines.get(i);
            for (int c = 0; c < line.length(); c++) {
                final char ch = line.charAt(c);
                if (insideString) {
                    if (ch == '\\') {
                        c++;
                    }
                    else if (ch == '"') {
                        insideString = false;
                    }
                }
                else if (ch == '"') {
                    insideString = true;
                }
                else if (ch == '(') {
                    depth++;
                    opened = true;
                }
                else if (ch == ')') {
                    depth--;
                    if (opened && depth == 0) {
                        return i;
                    }
                }
            }
            if (!opened) {
                // annotation without parameters
                return i;
            }
        }
        return lines.size() - 1;
    }

    /**
     * Splits at the commas outside of strings, braces and parentheses.
     *
     * @param text the text
     * @return the parts (including the whitespace)
     */
    private static List<String> splitTopLevel(final String text) {
        final List<String> parts = new ArrayList<>();
        final StringBuilder current = new StringBuilder();
        boolean insideString = false;
        int depth = 0;
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (insideString) {
                current.append(c);
                if (c == '\\' && i + 1 < text.length()) {
                    i++;
                    current.append(text.charAt(i));
                }
                else if (c == '"') {
                    insideString = false;
                }
                continue;
            }
            if (c == ',' && depth == 0) {
                parts.add(current.toString());
                current.setLength(0);
                continue;
            }
            if (c == '"') {
                insideString = true;
            }
            else if (c == '{' || c == '(') {
                depth++;
            }
            else if (c == '}' || c == ')') {
                depth--;
            }
            current.append(c);
        }
        if (!current.toString().isBlank()) {
            parts.add(current.toString());
        }
        return parts;
    }

    /**
     * Returns the expectation of the real browser.
     *
     * @param alerts the entries of the {@code @Alerts} annotation (see {@link CodeStyleTest#alertsToList})
     * @param browserString the browser
     * @return the expectation as Java expression or {@code null}
     */
    private static String getExpectation(final List<String> alerts, final String browserString) {
        String defaultExpectation = null;
        for (final String alert : alerts) {
            final String trimmed = alert.trim();
            if (trimmed.startsWith(browserString + " = ")) {
                return trimmed.substring(browserString.length() + 3);
            }
            if (trimmed.startsWith("DEFAULT = ")) {
                defaultExpectation = trimmed.substring("DEFAULT = ".length());
            }
            else if (alerts.size() == 1 && !BROWSER_EXPECTATION.matcher(trimmed).lookingAt()) {
                defaultExpectation = trimmed;
            }
        }
        return defaultExpectation;
    }

    /**
     * Returns a compact form of a Java expression of strings or string arrays for comparisons:
     * no whitespace outside of strings, concatenated strings are merged and an array with one
     * element is replaced by the element.
     *
     * @param expression the expression
     * @return the compact form
     */
    static String compact(final String expression) {
        final StringBuilder result = new StringBuilder();
        boolean insideString = false;
        boolean concatenate = false;
        for (int i = 0; i < expression.length(); i++) {
            final char c = expression.charAt(i);
            if (insideString) {
                result.append(c);
                if (c == '\\' && i + 1 < expression.length()) {
                    i++;
                    result.append(expression.charAt(i));
                }
                else if (c == '"') {
                    insideString = false;
                }
                continue;
            }
            if (Character.isWhitespace(c)) {
                continue;
            }
            if (c == '+') {
                concatenate = true;
                continue;
            }
            if (c == '"') {
                insideString = true;
                if (concatenate && !result.isEmpty() && result.charAt(result.length() - 1) == '"') {
                    // "a" + "b" -> "ab"
                    result.deleteCharAt(result.length() - 1);
                    concatenate = false;
                    continue;
                }
            }
            concatenate = false;
            result.append(c);
        }

        final String compact = result.toString();
        if (compact.startsWith("{") && compact.endsWith("}")
                && splitTopLevel(compact.substring(1, compact.length() - 1)).size() == 1) {
            return compact.substring(1, compact.length() - 1);
        }
        return compact;
    }

    private static void addMethodWithExpectation(final List<String> lines,
            int i, final String browserString, final String methodName, final AssertionFailedError comparisonFailure,
            final String defaultExpectations) {
        String parent = methodName;
        final String child = parent.substring(parent.lastIndexOf('_') + 1);
        final int index = parent.indexOf('_', 1);
        if (index != -1) {
            parent = parent.substring(1, index);
        }
        else {
            parent = parent.substring(1);
        }

        if (!lines.get(i).isEmpty()) {
            i++;
        }
        lines.add(i++, "");
        lines.add(i++, "    /**");
        lines.add(i++, "     * @throws Exception if the test fails");
        lines.add(i++, "     */");
        lines.add(i++, "    @Test");
        lines.add(i++, "    @Alerts(DEFAULT = \"" + defaultExpectations + "\",");
        lines.add(i++, "            " + browserString + " = "
                + getActualString(browserString, comparisonFailure) + ")");
        if (index != -1) {
            lines.add(i++, "    public void _" + parent + "_" + child + "() throws Exception {");
            lines.add(i++, "        test(\"" + parent + "\", \"" + child + "\");");
        }
        else {
            String method = parent;
            for (final String prefix : HostExtractor.PREFIXES_) {
                if (method.startsWith(prefix)) {
                    method = prefix.toLowerCase(Locale.ROOT) + method.substring(prefix.length());
                    break;
                }
            }
            if (Character.isUpperCase(method.charAt(0))) {
                method = Character.toLowerCase(method.charAt(0)) + method.substring(1);
            }
            lines.add(i++, "    public void " + method + "() throws Exception {");
            lines.add(i++, "        test(\"" + parent + "\");");
        }
        lines.add(i++, "    }");
        lines.add(i++, "}");
        while (lines.size() > i) {
            lines.remove(i);
        }
    }
}
