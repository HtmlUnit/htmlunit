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
package org.htmlunit.javascript.host.css;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for attribute selectors with escaped values (quotes, backslashes, hex escapes).
 * <p>The selectors are written as JavaScript String.raw templates; the Java string
 * is the css text with Java escaping only.</p>
 *
 * @author Ronald Brill
 */
public class CSSSelectorAttributeEscapeTest extends WebDriverTestCase {

    // the names: a"b, a'b, a'b"c, a\b, a\"b, a]b
    private static final String ELEMENTS =
            "<input id='dq' name='a\"b'>\n"
            + "<input id='sq' name=\"a'b\">\n"
            + "<input id='both' name='a&#39;b\"c'>\n"
            + "<input id='bs' name='a\\b'>\n"
            + "<input id='bsdq' name='a\\\"b'>\n"
            + "<input id='br' name='a]b'>\n";

    /**
     * A double quote inside of a single quoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void doubleQuoteInSingleQuotes() throws Exception {
        test("[name='a\"b']");
    }

    /**
     * A single quote inside of a double quoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("sq")
    public void singleQuoteInDoubleQuotes() throws Exception {
        test("[name=\"a'b\"]");
    }

    /**
     * An escaped double quote inside of a single quoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void escapedDoubleQuoteInSingleQuotes() throws Exception {
        test("[name='a\\\"b']");
    }

    /**
     * An escaped double quote inside of a double quoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void escapedDoubleQuoteInDoubleQuotes() throws Exception {
        test("[name=\"a\\\"b\"]");
    }

    /**
     * An escaped single quote inside of a single quoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("sq")
    public void escapedSingleQuoteInSingleQuotes() throws Exception {
        test("[name='a\\'b']");
    }

    /**
     * Both quotes, the single one escaped (the selector used by By.name()).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("both")
    public void bothQuotesInSingleQuotes() throws Exception {
        test("[name='a\\'b\"c']");
    }

    /**
     * Both quotes, the double one escaped.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("both")
    public void bothQuotesInDoubleQuotes() throws Exception {
        test("[name=\"a'b\\\"c\"]");
    }

    /**
     * Both quotes, both escaped.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("both")
    public void bothQuotesEscaped() throws Exception {
        test("[name='a\\'b\\\"c']");
    }

    /**
     * An escaped backslash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bs")
    public void escapedBackslash() throws Exception {
        test("[name='a\\\\b']");
    }

    /**
     * An escaped backslash followed by an escaped double quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bsdq")
    public void escapedBackslashAndDoubleQuote() throws Exception {
        test("[name='a\\\\\\\"b']");
    }

    /**
     * An escaped backslash and a double quote in a double quoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bsdq")
    public void escapedBackslashAndDoubleQuoteInDoubleQuotes() throws Exception {
        test("[name=\"a\\\\\\\"b\"]");
    }

    /**
     * A hex escape for the double quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void hexEscapedDoubleQuote() throws Exception {
        test("[name='a\\22 b']");
    }

    /**
     * A hex escape for the single quote, six digits (no space needed).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("sq")
    public void hexEscapedSingleQuoteSixDigits() throws Exception {
        test("[name='a\\000027b']");
    }

    /**
     * A hex escape for the backslash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bs")
    public void hexEscapedBackslash() throws Exception {
        test("[name='a\\5c b']");
    }

    /**
     * An escaped double quote in an unquoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void escapedDoubleQuoteUnquoted() throws Exception {
        test("[name=a\\\"b]");
    }

    /**
     * An escaped single quote in an unquoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("sq")
    public void escapedSingleQuoteUnquoted() throws Exception {
        test("[name=a\\'b]");
    }

    /**
     * An escaped closing bracket in an unquoted value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("br")
    public void escapedBracketUnquoted() throws Exception {
        test("[name=a\\]b]");
    }

    /**
     * The backslash of a value without escapes has to be doubled; a single one
     * escapes the next char ('a\b' is 'a' followed by U+000B).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    public void singleBackslash() throws Exception {
        test("[name='a\\b']");
    }

    /**
     * Prefix match with an escaped double quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void prefixEscapedDoubleQuote() throws Exception {
        test("[name^='a\\\"']");
    }

    /**
     * Suffix match with an escaped double quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq,bsdq")
    public void suffixEscapedDoubleQuote() throws Exception {
        test("[name$='\\\"b']");
    }

    /**
     * Substring match with an escaped double quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq,both,bsdq")
    public void substringEscapedDoubleQuote() throws Exception {
        test("[name*='\\\"']");
    }

    /**
     * Substring match with an escaped backslash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bs,bsdq")
    public void substringEscapedBackslash() throws Exception {
        test("[name*='\\\\']");
    }

    /**
     * Substring match with an escaped single quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("sq,both")
    public void substringEscapedSingleQuote() throws Exception {
        test("[name*='\\'']");
    }

    /**
     * Whitespace separated list match with an escaped double quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void oneOfEscapedDoubleQuote() throws Exception {
        test("[name~='a\\\"b']");
    }

    /**
     * Hyphen match with an escaped double quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void beginHyphenEscapedDoubleQuote() throws Exception {
        test("[name|='a\\\"b']");
    }

    /**
     * Case insensitive match with an escaped double quote.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void caseInsensitiveEscapedDoubleQuote() throws Exception {
        test("[name='A\\\"B' i]");
    }

    /**
     * The escaped value inside of :not().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("sq,both,bs,bsdq,br")
    public void notEscapedDoubleQuote() throws Exception {
        test("input:not([name='a\\\"b'])");
    }

    /**
     * The escaped values in a selector list.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq,both,bs")
    public void selectorListEscaped() throws Exception {
        test("[name='a\\'b\\\"c'], [name=\"a\\\"b\"], [name='a\\\\b']");
    }

    /**
     * Element.matches() with an escaped value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "true"})
    public void matches() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + ELEMENTS
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    log(document.getElementById('both').matches(String.raw`[name='a\\'b\"c']`));\n"
            + "    log(document.getElementById('sq').matches(String.raw`[name='a\\'b\"c']`));\n"
            + "    log(document.getElementById('bsdq').matches(String.raw`[name='a\\\\\\\"b']`));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A style rule with an escaped value is applied.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 255)", "rgb(0, 128, 0)", "rgb(0, 0, 0)"})
    public void styleRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><style>\n"
            + "  [name='a\\\"b'] { color: red; }\n"
            + "  [name='a\\'b\"c'] { color: blue; }\n"
            + "  [name='a\\\\b'] { color: green; }\n"
            + "</style></head><body>\n"
            + ELEMENTS
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(getComputedStyle(document.getElementById('dq')).color);\n"
            + "  log(getComputedStyle(document.getElementById('both')).color);\n"
            + "  log(getComputedStyle(document.getElementById('bs')).color);\n"
            + "  log(getComputedStyle(document.getElementById('sq')).color);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The selectorText of a rule with escaped values; backslashes and double quotes are
     * escaped, the value is always double quoted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[name=\"a\\\"b\"]", "input[name=\"a'b\\\"c\"]", "[name=\"a\\\\b\"]", "[name=\"a\\\"b\" i]",
             "[name^=\"a\\\\\\\"\"]"})
    public void selectorText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><style>\n"
            + "  [name='a\\\"b'] { color: red; }\n"
            + "  input[name='a\\'b\"c'] { color: blue; }\n"
            + "  [name=a\\5c b] { color: green; }\n"
            + "  [name='a\"b' i] { color: green; }\n"
            + "  [name^='a\\\\\\\"'] { color: green; }\n"
            + "</style></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var rules = document.styleSheets[0].cssRules;\n"
            + "  for (var i = 0; i < rules.length; i++) {\n"
            + "    log(rules[i].selectorText);\n"
            + "  }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The selectorText keeps the case and the content of the values; a value is not
     * changed even if it looks like a part of a selector.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"[title=\"AbC\"]", "div[title=\"X.Y #Z *.a *[b] *:c\"]", "p:not([title=\"Q\\\"R\"])"},
            FF = {"[title=\"AbC\"]", "DIV[title=\"X.Y #Z *.a *[b] *:c\"]", "p:not([title=\"Q\\\"R\"])"},
            FF_ESR = {"[title=\"AbC\"]", "DIV[title=\"X.Y #Z *.a *[b] *:c\"]", "p:not([title=\"Q\\\"R\"])"})
    public void selectorTextValueCase() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><style>\n"
            + "  [title='AbC'] { color: red; }\n"
            + "  DIV[title='X.Y #Z *.a *[b] *:c'] { color: red; }\n"
            + "  p:not([title='Q\\\"R']) { color: red; }\n"
            + "</style></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var rules = document.styleSheets[0].cssRules;\n"
            + "  for (var i = 0; i < rules.length; i++) {\n"
            + "    log(rules[i].selectorText);\n"
            + "  }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The selectorText set by script; the serialized selector can be used again.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[name=\"a'b\\\"c\"]", "both", "both"})
    public void selectorTextRoundTrip() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><style>\n"
            + "  p { color: red; }\n"
            + "</style></head><body>\n"
            + ELEMENTS
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var rule = document.styleSheets[0].cssRules[0];\n"
            + "  rule.selectorText = String.raw`[name='a\\'b\"c']`;\n"
            + "  log(rule.selectorText);\n"
            + "  log(document.querySelector(rule.selectorText).id);\n"
            + "  rule.selectorText = rule.selectorText;\n"
            + "  log(document.querySelector(rule.selectorText).id);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * By.cssSelector() with escaped values.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void byCssSelector() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + ELEMENTS
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertEquals("dq", driver.findElement(By.cssSelector("[name='a\\\"b']")).getAttribute("id"));
        assertEquals("both", driver.findElement(By.cssSelector("[name='a\\'b\"c']")).getAttribute("id"));
        assertEquals("bsdq", driver.findElement(By.cssSelector("[name=\"a\\\\\\\"b\"]")).getAttribute("id"));
    }

    private void test(final String selector) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + ELEMENTS
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var ids = [];\n"
            + "    var found = document.querySelectorAll(String.raw`" + selector + "`);\n"
            + "    for (var i = 0; i < found.length; i++) {\n"
            + "      ids.push(found[i].id);\n"
            + "    }\n"
            + "    log(ids.join(','));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
