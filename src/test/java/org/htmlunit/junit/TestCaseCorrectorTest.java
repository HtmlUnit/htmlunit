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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.htmlunit.CodeStyleTest;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link TestCaseCorrector}.
 *
 * @author Ronald Brill
 */
public class TestCaseCorrectorTest {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYI() throws Exception {
        final List<String> lines = lines(
                "    @Test",
                "    @Alerts(\"a\")",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 2, "CHROME", "\"b\"");

        assertEquals(lines(
                "    @Test",
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(CHROME = \"b\")",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYISecondBrowser() throws Exception {
        final List<String> lines = lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(FF = \"c\")",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 2, "CHROME", "\"b\"");

        assertEquals(lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(CHROME = \"b\",",
                "            FF = \"c\")",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * There is no default; each browser has its own entry (ordered CHROME, EDGE, FF, FF_ESR).
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIAllBrowsers() throws Exception {
        final List<String> lines = lines(
                "    @Alerts(\"a\")",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 1, "FF_ESR", "\"b\"");
        TestCaseCorrector.addHtmlUnitNYI(lines, 2, "EDGE", "\"b\"");
        TestCaseCorrector.addHtmlUnitNYI(lines, 3, "FF", "\"b\"");
        TestCaseCorrector.addHtmlUnitNYI(lines, 4, "CHROME", "\"b\"");

        assertEquals(lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(CHROME = \"b\",",
                "            EDGE = \"b\",",
                "            FF = \"b\",",
                "            FF_ESR = \"b\")",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIReplace() throws Exception {
        final List<String> lines = lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(CHROME = \"old\",",
                "            FF = \"c\")",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 3, "CHROME", "\"new\"");

        assertEquals(lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(CHROME = \"new\",",
                "            FF = \"c\")",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * An array with one element per line; the following lines are aligned after the brace.
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIArray() throws Exception {
        final List<String> lines = lines(
                "    @Alerts({\"a\", \"b\"})",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 1, "CHROME",
                "{\"a\"," + System.lineSeparator() + "                      \"c\"}");
        TestCaseCorrector.addHtmlUnitNYI(lines, 3, "EDGE",
                "{\"a\"," + System.lineSeparator() + "                    \"c\"}");

        assertEquals(lines(
                "    @Alerts({\"a\", \"b\"})",
                "    @HtmlUnitNYI(CHROME = {\"a\",",
                "                           \"c\"},",
                "            EDGE = {\"a\",",
                "                    \"c\"})",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * A multi line entry moves from the first line to a following one; the lines are aligned again.
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIReindent() throws Exception {
        final List<String> lines = lines(
                "    @Alerts({\"a\", \"b\"})",
                "    @HtmlUnitNYI(EDGE = {\"a\",",
                "                         \"c\"})",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 3, "CHROME", "\"x\"");

        assertEquals(lines(
                "    @Alerts({\"a\", \"b\"})",
                "    @HtmlUnitNYI(CHROME = \"x\",",
                "            EDGE = {\"a\",",
                "                    \"c\"})",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * The actual value matches the expectation; the entry is removed.
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIFixed() throws Exception {
        final List<String> lines = lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(CHROME = \"b\",",
                "            FF = \"c\")",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 3, "FF", "\"a\"");

        assertEquals(lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(CHROME = \"b\")",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * The last entry is removed; the annotation is removed.
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIFixedLast() throws Exception {
        final List<String> lines = lines(
                "    @Alerts({\"a\", \"b\"})",
                "    @HtmlUnitNYI(CHROME = \"b\")",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 2, "CHROME", "{\"a\"," + System.lineSeparator() + "  \"b\"}");

        assertEquals(lines(
                "    @Alerts({\"a\", \"b\"})",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * The expectation of the browser is used (or DEFAULT).
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIBrowserExpectation() throws Exception {
        final List<String> lines = lines(
                "    @Alerts(DEFAULT = \"a\",",
                "            FF = \"x\")",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 2, "CHROME", "\"a\"");
        TestCaseCorrector.addHtmlUnitNYI(lines, 2, "FF", "\"x\"");
        TestCaseCorrector.addHtmlUnitNYI(lines, 2, "FF_ESR", "\"x\"");

        assertEquals(lines(
                "    @Alerts(DEFAULT = \"a\",",
                "            FF = \"x\")",
                "    @HtmlUnitNYI(FF_ESR = \"x\")",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * Other annotations stay where they are.
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIOtherAnnotations() throws Exception {
        final List<String> lines = lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(FF = \"c\")",
                "    @Retry",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 3, "EDGE", "\"b\"");

        assertEquals(lines(
                "    @Alerts(\"a\")",
                "    @HtmlUnitNYI(EDGE = \"b\",",
                "            FF = \"c\")",
                "    @Retry",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * Strings with parentheses and commas do not confuse the parser.
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYIParentheses() throws Exception {
        final List<String> lines = lines(
                "    @Alerts(\"rgb(0, 0, 0)\")",
                "    @HtmlUnitNYI(CHROME = \"rgb(1, 2, 3)\",",
                "            FF = \"a)\\\"\")",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 3, "EDGE", "\"(,)\"");

        assertEquals(lines(
                "    @Alerts(\"rgb(0, 0, 0)\")",
                "    @HtmlUnitNYI(CHROME = \"rgb(1, 2, 3)\",",
                "            EDGE = \"(,)\",",
                "            FF = \"a)\\\"\")",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * Without @Alerts nothing is done.
     * @throws Exception if the test fails
     */
    @Test
    public void addHtmlUnitNYINoAlerts() throws Exception {
        final List<String> lines = lines(
                "    }",
                "",
                "    @Test",
                "    public void test() throws Exception {");
        TestCaseCorrector.addHtmlUnitNYI(lines, 3, "CHROME", "\"b\"");

        assertEquals(lines(
                "    }",
                "",
                "    @Test",
                "    public void test() throws Exception {"), lines);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toOneLineArray() throws Exception {
        assertEquals("{\"currentColor\", \"currentcolor\"}",
                TestCaseCorrector.toOneLineArray(new String[] {"currentColor", "currentcolor"}));
        assertEquals("{\"a\\\"b\", \"\", \"c\\nd\"}",
                TestCaseCorrector.toOneLineArray(new String[] {"a\"b", "", "c\nd"}));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void compact() throws Exception {
        assertEquals("\"a\"", TestCaseCorrector.compact("\"a\""));
        assertEquals("\"a\"", TestCaseCorrector.compact("{\"a\"}"));
        assertEquals("\"ab\"", TestCaseCorrector.compact("\"a\"\n        + \"b\""));
        assertEquals("{\"a\",\"b\"}", TestCaseCorrector.compact("{\"a\",\n     \"b\"}"));
        assertEquals("{\"a\",\"b\"}", TestCaseCorrector.compact("{\"a\", \"b\"}"));
        assertEquals("\"a b\"", TestCaseCorrector.compact("\"a b\""));
        assertEquals("\"a\\\" + \\\"b\"", TestCaseCorrector.compact("\"a\\\" + \\\"b\""));
        assertEquals("{\"\",\"\"}", TestCaseCorrector.compact("{\"\", \"\"}"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void alertsToList() throws Exception {
        assertEquals(List.of("\"a\""), CodeStyleTest.alertsToList(lines(
                "    @Alerts(\"a\")",
                "    public void test() throws Exception {"), 0));

        assertEquals(List.of("DEFAULT = \"rgb(0, 0, 0)\"", "FF = {\"a)\", \"(b\"}"),
                CodeStyleTest.alertsToList(lines(
                "    @Alerts(DEFAULT = \"rgb(0, 0, 0)\",",
                "            FF = {\"a)\", \"(b\"})",
                "    public void test() throws Exception {"), 0));
    }

    /**
     * The end of the annotation is the matching parenthesis, not the end of a line.
     * @throws Exception if the test fails
     */
    @Test
    public void alertsToListTrailingComment() throws Exception {
        assertEquals(List.of("\"a\""), CodeStyleTest.alertsToList(lines(
                "    @Alerts(\"a\") // comment",
                "    @HtmlUnitNYI(CHROME = \"b\")",
                "    public void test() throws Exception {"), 0));
    }

    /**
     * A line ending with a parenthesis is not the end of the annotation.
     * @throws Exception if the test fails
     */
    @Test
    public void alertsToListParenthesesInExpression() throws Exception {
        assertEquals(List.of("DEFAULT = (\"a\"\n                + \"b\")", "FF = \"c\""),
                CodeStyleTest.alertsToList(lines(
                "    @Alerts(DEFAULT = (\"a\"",
                "                + \"b\"),",
                "            FF = \"c\")",
                "    public void test() throws Exception {"), 0));
    }

    /**
     * Escaped quotes inside of strings.
     * @throws Exception if the test fails
     */
    @Test
    public void alertsToListEscapedQuotes() throws Exception {
        // source:  @Alerts({"a\")",
        //                    "b"})
        assertEquals(List.of("{\"a\\\")\",\n             \"b\"}"), CodeStyleTest.alertsToList(lines(
                "    @Alerts({\"a\\\")\",",
                "             \"b\"})",
                "    public void test() throws Exception {"), 0));
    }

    private static List<String> lines(final String... lines) {
        return new ArrayList<>(List.of(lines));
    }
}
