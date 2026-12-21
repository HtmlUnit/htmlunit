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
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CSSStyleRule}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 */
public class CSSStyleRuleTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("TypeError")
    public void ctor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + LOG_TEXTAREA
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "try {\n"
            + "  var rule = new CSSStyleRule();\n"
            + "  log(rule);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts(DEFAULT = {"[object CSSStyleRule]", "1", "[object CSSStyleSheet]", "null", "h1", "", "10px", "", "red"},
            FF = {"[object CSSStyleRule]", "1", "[object CSSStyleSheet]", "null", "H1", "", "10px", "", "red"},
            FF_ESR = {"[object CSSStyleRule]", "1", "[object CSSStyleSheet]", "null", "H1", "", "10px", "", "red"})
    public void test() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  BODY { background-color: white; color: black; }\n"
                + "  H1 { font: 8pt Arial bold; }\n"
                + "  P  { font: 10pt Arial; text-indent: 0.5in; }\n"
                + "  A  { text-decoration: none; color: blue; }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var rules;\n"
                + "    if (document.styleSheets[0].cssRules)\n"
                + "      rules = document.styleSheets[0].cssRules;\n"
                + "    else\n"
                + "      rules = document.styleSheets[0].rules;\n"
                + "    var r = rules[1];\n"
                + "    log(r);\n"
                + "    if (r.type) {\n"
                + "      log(r.type);\n"
                + "      log(r.parentStyleSheet);\n"
                + "      log(r.parentRule);\n"
                + "      log(r.selectorText);\n"
                + "    } else {\n"
                + "      log(r.selectorText);\n"
                + "    }\n"
                + "    log(r.style.marginTop);\n"
                + "    r.style.marginTop = '10px';\n"
                + "    log(r.style.marginTop);\n"
                + "    log(r.style.backgroundColor);\n"
                + "    r.style.backgroundColor = 'red';\n"
                + "    log(r.style.backgroundColor);\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"4px", "4px", "4px", "4px"})
    public void styleSheet() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  BODY { margin: 4px; }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var rules;\n"
                + "    if (document.styleSheets[0].cssRules)\n"
                + "      rules = document.styleSheets[0].cssRules;\n"
                + "    else\n"
                + "      rules = document.styleSheets[0].rules;\n"
                + "    var r = rules[0];\n"
                + "    log(r.style.marginTop);\n"
                + "    log(r.style.marginRight);\n"
                + "    log(r.style.marginBottom);\n"
                + "    log(r.style.marginLeft);\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("undefined")
    public void readOnly() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  BODY { background-color: white; color: black; }\n"
                + "  H1 { font: 8pt Arial bold; }\n"
                + "  P  { font: 10pt Arial; text-indent: 0.5in; }\n"
                + "  A  { text-decoration: none; color: blue; }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var rules;\n"
                + "    if (document.styleSheets[0].cssRules)\n"
                + "      rules = document.styleSheets[0].cssRules;\n"
                + "    else\n"
                + "      rules = document.styleSheets[0].rules;\n"
                + "    var r = rules[1];\n"
                + "    log(r.readOnly);\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("1")
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  BODY { background-color: white; color: black; }\n"
                + "  H1 { font: 8pt Arial bold; }\n"
                + "  P  { font: 10pt Arial; text-indent: 0.5in; }\n"
                + "  A  { text-decoration: none; color: blue; }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var rules;\n"
                + "    if (document.styleSheets[0].cssRules)\n"
                + "      rules = document.styleSheets[0].cssRules;\n"
                + "    else\n"
                + "      rules = document.styleSheets[0].rules;\n"
                + "    var r = rules[1];\n"
                + "    log(r.type);\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts(DEFAULT = {"body", "h1", "a.foo", ".foo", ".foo .foo2", ".myFoo", "#byId"},
            FF = {"BoDY", "H1", "A.foo", ".foo", ".foo .foo2", ".myFoo", "#byId"},
            FF_ESR = {"BoDY", "H1", "A.foo", ".foo", ".foo .foo2", ".myFoo", "#byId"})
    public void selectorText() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  BoDY { background-color: white; color: black; }\n"
                + "  H1 { font: 8pt Arial bold; }\n"
                + "  A.foo  { color: blue; }\n"
                + "  .foo  { color: blue; }\n"
                + "  .foo .foo2 { font: 8pt; }\n"
                + "  .myFoo { font: 10pt; }\n"
                + "  #byId { font: 8pt; }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var sheet = document.styleSheets[0];\n"
                + "    var rules = sheet.cssRules || sheet.rules;\n"
                + "    for (var i = 0; i < rules.length; i++)\n"
                + "      log(rules[i].selectorText);\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"1", ""})
    @HtmlUnitNYI(CHROME = {"1",
                           "progid:DXImageTransform.Microsoft.AlphaImageLoader"
                                   + "(src=rightCorner.gif, sizingMethod=crop)"},
            EDGE = {"1",
                    "progid:DXImageTransform.Microsoft.AlphaImageLoader(src=rightCorner.gif, sizingMethod=crop)"},
            FF = {"1",
                  "progid:DXImageTransform.Microsoft.AlphaImageLoader(src=rightCorner.gif, sizingMethod=crop)"},
            FF_ESR = {"1",
                      "progid:DXImageTransform.Microsoft.AlphaImageLoader(src=rightCorner.gif, sizingMethod=crop)"})
    public void oldIEStyleFilter() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  BODY { filter: progid:DXImageTransform.Microsoft.AlphaImageLoader"
                + "(src='rightCorner.gif', sizingMethod='crop'); }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  try {\n"
                + "    var sheet = document.styleSheets[0];\n"
                + "    var rules = sheet.cssRules || sheet.rules;\n"
                + "    log(rules.length);\n"
                + "    log(rules[0].style.filter);\n"
                + "  } catch(e) { logEx(e); }\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"1", "none"})
    public void filter() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  BODY { filter: none; }\n"
                + "</style>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  try {\n"
                + "    var sheet = document.styleSheets[0];\n"
                + "    var rules = sheet.cssRules || sheet.rules;\n"
                + "    log(rules.length);\n"
                + "    log(rules[0].style.filter);\n"
                + "  } catch(e) { logEx(e); }\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::before"})
    @HtmlUnitNYI(FF = {"1", "p::BEFORE"},
            FF_ESR = {"1", "p::BEFORE"})
    public void pseudoElementBeforeUpperCase() throws Exception {
        final String css = "p::BEFORE { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::before"})
    @HtmlUnitNYI(FF = {"1", "p::Before"},
            FF_ESR = {"1", "p::Before"})
    public void pseudoElementBeforeMixedCase() throws Exception {
        final String css = "p::Before { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::before"})
    @HtmlUnitNYI(CHROME = {"1", "p:before"},
            EDGE = {"1", "p:before"},
            FF = {"1", "p:BEFORE"},
            FF_ESR = {"1", "p:BEFORE"})
    public void pseudoElementBeforeSingleColonUpperCase() throws Exception {
        final String css = "p:BEFORE { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::after"})
    @HtmlUnitNYI(FF = {"1", "p::AFTER"},
            FF_ESR = {"1", "p::AFTER"})
    public void pseudoElementAfterUpperCase() throws Exception {
        final String css = "p::AFTER { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::after"})
    @HtmlUnitNYI(FF = {"1", "p::After"},
            FF_ESR = {"1", "p::After"})
    public void pseudoElementAfterMixedCase() throws Exception {
        final String css = "p::After { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::after"})
    @HtmlUnitNYI(CHROME = {"1", "p:after"},
            EDGE = {"1", "p:after"},
            FF = {"1", "p:AFTER"},
            FF_ESR = {"1", "p:AFTER"})
    public void pseudoElementAfterSingleColonUpperCase() throws Exception {
        final String css = "p:AFTER { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::first-line"})
    @HtmlUnitNYI(FF = {"1", "p::FIRST-LINE"},
            FF_ESR = {"1", "p::FIRST-LINE"})
    public void pseudoElementFirstLineUpperCase() throws Exception {
        final String css = "p::FIRST-LINE { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::first-line"})
    @HtmlUnitNYI(FF = {"1", "p::First-Line"},
            FF_ESR = {"1", "p::First-Line"})
    public void pseudoElementFirstLineMixedCase() throws Exception {
        final String css = "p::First-Line { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::first-line"})
    @HtmlUnitNYI(CHROME = {"1", "p:first-line"},
            EDGE = {"1", "p:first-line"},
            FF = {"1", "p:FIRST-LINE"},
            FF_ESR = {"1", "p:FIRST-LINE"})
    public void pseudoElementFirstLineSingleColonUpperCase() throws Exception {
        final String css = "p:FIRST-LINE { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::first-letter"})
    @HtmlUnitNYI(FF = {"1", "p::FIRST-LETTER"},
            FF_ESR = {"1", "p::FIRST-LETTER"})
    public void pseudoElementFirstLetterUpperCase() throws Exception {
        final String css = "p::FIRST-LETTER { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::first-letter"})
    @HtmlUnitNYI(FF = {"1", "p::First-Letter"},
            FF_ESR = {"1", "p::First-Letter"})
    public void pseudoElementFirstLetterMixedCase() throws Exception {
        final String css = "p::First-Letter { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::first-letter"})
    @HtmlUnitNYI(CHROME = {"1", "p:first-letter"},
            EDGE = {"1", "p:first-letter"},
            FF = {"1", "p:FIRST-LETTER"},
            FF_ESR = {"1", "p:FIRST-LETTER"})
    public void pseudoElementFirstLetterSingleColonUpperCase() throws Exception {
        final String css = "p:FIRST-LETTER { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"x\"")
    public void pseudoElementBeforeUpperCaseContent() throws Exception {
        final String css = "#p::BEFORE { content: 'x'; }";
        final String js = "    var p = document.getElementById('p');\n"
            + "    log(window.getComputedStyle(p, '::before').content);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"x\"")
    public void pseudoElementBeforeSingleColonUpperCaseContent() throws Exception {
        final String css = "#p:BEFORE { content: 'x'; }";
        final String js = "    var p = document.getElementById('p');\n"
            + "    log(window.getComputedStyle(p, '::before').content);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"x\"")
    public void pseudoElementAfterUpperCaseContent() throws Exception {
        final String css = "#p::AFTER { content: 'x'; }";
        final String js = "    var p = document.getElementById('p');\n"
            + "    log(window.getComputedStyle(p, '::after').content);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"x\"")
    public void pseudoElementAfterSingleColonUpperCaseContent() throws Exception {
        final String css = "#p:AFTER { content: 'x'; }";
        final String js = "    var p = document.getElementById('p');\n"
            + "    log(window.getComputedStyle(p, '::after').content);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("rgb(255, 0, 0)")
    public void pseudoElementFirstLineUpperCaseColor() throws Exception {
        final String css = "#p::FIRST-LINE { color: red; }";
        final String js = "    var p = document.getElementById('p');\n"
            + "    log(window.getComputedStyle(p, '::first-line').color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("rgb(255, 0, 0)")
    public void pseudoElementFirstLetterUpperCaseColor() throws Exception {
        final String css = "#p::FIRST-LETTER { color: red; }";
        final String js = "    var p = document.getElementById('p');\n"
            + "    log(window.getComputedStyle(p, '::first-letter').color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::before, div::after"})
    @HtmlUnitNYI(FF = {"1", "p::BEFORE, div::AFTER"},
            FF_ESR = {"1", "p::BEFORE, div::AFTER"})
    public void pseudoElementUpperCaseList() throws Exception {
        final String css = "p::BEFORE, div::AFTER { color: red; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("p::before { content: \"x\"; }")
    @HtmlUnitNYI(CHROME = "p::BEFORE { content: \"x\"; }",
            EDGE = "p::BEFORE { content: \"x\"; }",
            FF = "p::BEFORE { content: \"x\"; }",
            FF_ESR = "p::BEFORE { content: \"x\"; }")
    public void pseudoElementUpperCaseCssText() throws Exception {
        final String css = "p::BEFORE { content: 'x'; }";
        final String js = "    log(document.styleSheets[0].cssRules[0].cssText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::after"})
    @HtmlUnitNYI(FF = {"1", "p::AFTER"},
            FF_ESR = {"1", "p::AFTER"})
    public void pseudoElementUpperCaseInsertRule() throws Exception {
        final String css = "";
        final String js = "    var sheet = document.styleSheets[0];\n"
            + "    sheet.insertRule('p::AFTER { color: red; }', 0);\n"
            + "    log(sheet.cssRules.length);\n"
            + "    log(sheet.cssRules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "p::first-letter"})
    @HtmlUnitNYI(FF = {"1", "p::FIRST-LETTER"},
            FF_ESR = {"1", "p::FIRST-LETTER"})
    public void pseudoElementUpperCaseInMedia() throws Exception {
        final String css = "@media screen { p::FIRST-LETTER { color: red; } }";
        final String js = "    var rules = document.styleSheets[0].cssRules[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "0"})
    public void pseudoElementUpperCaseQuerySelector() throws Exception {
        final String css = "";
        final String js = "    log(document.querySelector('p::BEFORE'));\n"
            + "    log(document.querySelectorAll('p::AFTER').length);\n";
        test(css, js);
    }

    /**
     * Unknown pseudo-elements are still invalid; the rule is dropped.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "div"})
    @HtmlUnitNYI(CHROME = {"2", "p::foo"},
            EDGE = {"2", "p::foo"},
            FF = {"2", "p::FOO"},
            FF_ESR = {"2", "p::FOO"})
    public void pseudoElementUnknownUpperCase() throws Exception {
        final String css = "p::FOO { color: red; } div { color: blue; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].selectorText);\n";
        test(css, js);
    }

    /**
     * A var() inside rgba() may stand for several arguments (e.g. Bootstrap 5).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "rgba(var(--c), var(--o, 1))"})
    public void varInsideRgba() throws Exception {
        final String css = ":root { --c: 13, 110, 253; } p { color: rgba(var(--c), var(--o, 1)); }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[1].style.color);\n";
        test(css, js);
    }

    /**
     * A var() for the color arguments of rgba() and an explicit alpha.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "rgba(var(--c), .65)"})
    @HtmlUnitNYI(CHROME = {"2", "rgba(var(--c), 0.65)"},
            EDGE = {"2", "rgba(var(--c), 0.65)"},
            FF = {"2", "rgba(var(--c), 0.65)"},
            FF_ESR = {"2", "rgba(var(--c), 0.65)"})
    public void varInsideRgbaAlpha() throws Exception {
        final String css = ":root { --c: 13, 110, 253; } p { color: rgba(var(--c), .65); }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[1].style.color);\n";
        test(css, js);
    }

    /**
     * A var() for all arguments of hsl().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "hsl(var(--h))"})
    public void varInsideHsl() throws Exception {
        final String css = ":root { --h: 120, 100%, 25%; } p { color: hsl(var(--h)); }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[1].style.color);\n";
        test(css, js);
    }

    /**
     * A dashed ident in the fallback of a var() (e.g. Angular Material).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "var(--x, 0px 1px 2px 0px --mat-sys-shadow)"})
    public void varFallbackDashedIdent() throws Exception {
        final String css = ":root { --mat-sys-shadow: black; }"
            + " p { box-shadow: var(--x, 0px 1px 2px 0px --mat-sys-shadow); }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[1].style.boxShadow);\n";
        test(css, js);
    }

    /**
     * A dashed ident as value of a custom property.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "--foo"})
    public void customPropertyDashedIdent() throws Exception {
        final String css = "p { --x: --foo; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].style.getPropertyValue('--x'));\n";
        test(css, js);
    }

    private void test(final String css, final String js) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n" + css + "\n</style>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + js
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<p id='p'>HtmlUnit</p>\n"
            + "<div id='d'>HtmlUnit</div>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }
}
