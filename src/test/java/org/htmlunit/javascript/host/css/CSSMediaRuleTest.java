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
 * Tests for {@link CSSMediaRule}.
 *
 * @author Ronald Brill
 * @author Frank Danek
 */
public class CSSMediaRuleTest extends WebDriverTestCase {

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
            + "  var rule = new CSSMediaRule();\n"
            + "  log(rule);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object CSSMediaRule]", "[object CSSMediaRule]"})
    public void scriptableToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  log(Object.prototype.toString.call(rule));\n"
            + "  log(rule);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("@media screen {\n  p { background-color: rgb(255, 255, 255); }\n}")
    public void cssText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + LOG_TEXTAREA

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  log(rule.cssText);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("@media screen {\n}")
    public void cssTextEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + LOG_TEXTAREA

            + "<style>\n"
            + "  @media screen {};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  log(rule.cssText);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("@media screen {\n  p { }\n  div { }\n}")
    public void cssTextMultipleRules() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + LOG_TEXTAREA

            + "<style>\n"
            + "  @media screen { p {} div {}};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  log(rule.cssText);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("@media print {\n  #navigation { display: none; }"
            + "\n  @media (max-width: 12cm) {\n  .note { float: none; }\n}\n}")
    @HtmlUnitNYI(CHROME = "@media print {\n  *#navigation { display: none; }"
                    + "\n  @media (max-width: 12cm) {\n  *.note { float: none; }\n}\n}",
            EDGE = "@media print {\n  *#navigation { display: none; }"
                    + "\n  @media (max-width: 12cm) {\n  *.note { float: none; }\n}\n}",
            FF = "@media print {\n  *#navigation { display: none; }"
                    + "\n  @media (max-width: 12cm) {\n  *.note { float: none; }\n}\n}",
            FF_ESR = "@media print {\n  *#navigation { display: none; }"
                    + "\n  @media (max-width: 12cm) {\n  *.note { float: none; }\n}\n}")
    public void cssTextNested() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + LOG_TEXTAREA

            + "<style>\n"
            + "  @media print { #navigation { display: none }"
                    + "@media (max-width: 12cm) { .note { float: none } } }"
            + "</style>\n"

            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  log(rule.cssText);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("@media screen {\n  p { background-color: rgb(255, 255, 255); }\n}")
    public void cssTextSet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + LOG_TEXTAREA

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  try {"
            + "    rule.cssText = '@media screen { span { color: rgb(0, 0, 0); }}';\n"
            + "    log(rule.cssText);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("null")
    public void parentRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  log(rule.parentRule);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object CSSMediaRule]", "[object CSSMediaRule]"})
    public void parentRuleNested() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media print { #navigation { display: none; } "
                    + "@media (max-width: 12cm) { .note { float: none; } } }"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var ruleOuter = styleSheet.cssRules[0];\n"
            + "  var ruleInner = ruleOuter.cssRules[1];\n"
            + "  log(ruleInner);\n"
            + "  log(ruleInner.parentRule);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("null")
    public void parentRuleSet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  try {"
            + "    rule.parentRule = rule;\n"
            + "    log(rule.parentRule);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("[object CSSStyleSheet]")
    public void parentStyleSheet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  log(rule.parentStyleSheet);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("[object CSSStyleSheet]")
    public void parentStyleSheetSet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  try {"
            + "    rule.parentStyleSheet = null;\n"
            + "    log(rule.parentStyleSheet);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object MediaList]", "all", "1", "all", "all", "all"})
    public void mediaAll() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media all { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var mediaList = rule.media;\n"
            + "  log(Object.prototype.toString.call(mediaList));\n"
            + "  log(mediaList);\n"
            + "  log(mediaList.length);\n"
            + "  for (var i = 0; i < mediaList.length; i++) {\n"
            + "    log(mediaList.item(i));\n"
            + "  }\n"
            + "  log(mediaList.mediaText);\n"
            + "  log(rule.conditionText);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object MediaList]", "screen", "1", "screen", "screen", "screen"})
    public void media() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var mediaList = rule.media;\n"
            + "  log(Object.prototype.toString.call(mediaList));\n"
            + "  log(mediaList);\n"
            + "  log(mediaList.length);\n"
            + "  for (var i = 0; i < mediaList.length; i++) {\n"
            + "    log(mediaList.item(i));\n"
            + "  }\n"
            + "  log(mediaList.mediaText);\n"
            + "  log(rule.conditionText);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "only screen and (color)", "print and (max-width: 12cm) and (min-width: 30em)",
             "only screen and (color), print and (max-width: 12cm) and (min-width: 30em)",
             "only screen and (color), print and (max-width: 12cm) and (min-width: 30em)"})
    public void mediaQuery() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media only screen and  (color ),print and ( max-width:12cm) and (min-width: 30em) { "
                    + "p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var mediaList = rule.media;\n"
            + "  log(mediaList.length);\n"
            + "  for (var i = 0; i < mediaList.length; i++) {\n"
            + "    log(mediaList.item(i));\n"
            + "  }\n"
            + "  log(mediaList.mediaText);\n"
            + "  log(rule.conditionText);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object CSSRuleList]", "[object CSSRuleList]", "1", "[object CSSStyleRule]",
             "p { background-color: rgb(255, 255, 255); }", "[object CSSMediaRule]"})
    public void cssRules() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(Object.prototype.toString.call(rules));\n"
            + "  log(rules);\n"
            + "  log(rules.length);\n"
            + "  for (var i = 0; i < rules.length; i++) {\n"
            + "    log(rules.item(i));\n"
            + "    log(rules.item(i).cssText);\n"
            + "    log(rules.item(i).parentRule);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object CSSRuleList]", "[object CSSRuleList]", "1", "[object CSSStyleRule]",
             "p { background-color: rgb(255, 255, 255); }", "[object CSSMediaRule]"})
    public void cssRulesMediaNotMatching() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media print { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(Object.prototype.toString.call(rules));\n"
            + "  log(rules);\n"
            + "  log(rules.length);\n"
            + "  for (var i = 0; i < rules.length; i++) {\n"
            + "    log(rules.item(i));\n"
            + "    log(rules.item(i).cssText);\n"
            + "    log(rules.item(i).parentRule);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "0", "2", "span { color: rgb(0, 0, 0); }", "[object CSSMediaRule]",
             "p { background-color: rgb(255, 255, 255); }", "[object CSSMediaRule]"})
    public void insertRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    log(rule.insertRule('span { color:#000000; }'));\n"
            + "    log(rules.length);\n"
            + "    for (var i = 0; i < rules.length; i++) {\n"
            + "      log(rules.item(i).cssText);\n"
            + "      log(rules.item(i).parentRule);\n"
            + "    }\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void insertRuleNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  try {\n"
            + "    rule.insertRule(null);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void insertRuleEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  try {\n"
            + "    rule.insertRule('');\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void insertRuleInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  try {\n"
            + "    rule.insertRule('%ab');\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "1", "2", "p { background-color: rgb(255, 255, 255); }", "[object CSSMediaRule]",
             "span { color: rgb(0, 0, 0); }", "[object CSSMediaRule]"})
    public void insertRuleWithIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    log(rule.insertRule('span { color:#000000; }', 1));\n"
            + "    log(rules.length);\n"
            + "    for (var i = 0; i < rules.length; i++) {\n"
            + "      log(rules.item(i).cssText);\n"
            + "      log(rules.item(i).parentRule);\n"
            + "    }\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void insertRuleNullWithIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  try {\n"
            + "    rule.insertRule(null, 1);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "SyntaxError/DOMException"})
    public void insertRuleEmptyWithIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    log(rule.insertRule('', 1));\n"
            + "    log(rules.length);\n"
            + "    for (var i = 0; i < rules.length; i++) {\n"
            + "      log(rules.item(i).cssText);\n"
            + "      log(rules.item(i).parentRule);\n"
            + "    }\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void insertRuleInvalidWithIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  try {\n"
            + "    rule.insertRule('%ab', 1);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "0", "2", "span { color: rgb(0, 0, 0); }", "[object CSSMediaRule]",
             "p { background-color: rgb(255, 255, 255); }", "[object CSSMediaRule]"})
    public void insertRuleWithIndexNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    log(rule.insertRule('span { color:#000000; }', null));\n"
            + "    log(rules.length);\n"
            + "    for (var i = 0; i < rules.length; i++) {\n"
            + "      log(rules.item(i).cssText);\n"
            + "      log(rules.item(i).parentRule);\n"
            + "    }\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "0", "2", "span { color: rgb(0, 0, 0); }", "[object CSSMediaRule]",
             "p { background-color: rgb(255, 255, 255); }", "[object CSSMediaRule]"})
    public void insertRuleWithIndexNaN() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    log(rule.insertRule('span { color:#000000; }', 'abc'));\n"
            + "    log(rules.length);\n"
            + "    for (var i = 0; i < rules.length; i++) {\n"
            + "      log(rules.item(i).cssText);\n"
            + "      log(rules.item(i).parentRule);\n"
            + "    }\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "IndexSizeError/DOMException"})
    public void insertRuleWithIndexNegative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    rule.insertRule('span { color:#000000; }', 2);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1", "IndexSizeError/DOMException"})
    public void insertRuleWithIndexGreaterThanLength() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    rule.insertRule('span { color:#000000; }', 2);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "1", "p { background-color: rgb(255, 255, 255); }"})
    public void deleteRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; } span { color: rgb(0, 0, 0); }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    rule.deleteRule(1);\n"
            + "    log(rules.length);\n"
            + "    for (var i = 0; i < rules.length; i++) {\n"
            + "      log(rules.item(i).cssText);\n"
            + "    }\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "1", "span { color: rgb(0, 0, 0); }"})
    public void deleteRuleNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; } span { color: rgb(0, 0, 0); }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    rule.deleteRule(null);\n"
            + "    log(rules.length);\n"
            + "    for (var i = 0; i < rules.length; i++) {\n"
            + "      log(rules.item(i).cssText);\n"
            + "    }\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "1", "span { color: rgb(0, 0, 0); }"})
    public void deleteRuleNaN() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; } span { color: rgb(0, 0, 0); }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    rule.deleteRule('abc');\n"
            + "    log(rules.length);\n"
            + "    for (var i = 0; i < rules.length; i++) {\n"
            + "      log(rules.item(i).cssText);\n"
            + "    }\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "IndexSizeError/DOMException"})
    public void deleteRuleNegative() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; } span { color: rgb(0, 0, 0); }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    rule.deleteRule(-1);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "IndexSizeError/DOMException"})
    public void deleteRuleGreaterThanLength() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  @media screen { p { background-color:#FFFFFF; } span { color: rgb(0, 0, 0); }};\n"
            + "</style>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var styleSheet = document.styleSheets[0];\n"
            + "  var rule = styleSheet.cssRules[0];\n"
            + "  var rules = rule.cssRules;\n"
            + "  log(rules.length);\n"
            + "  try {\n"
            + "    rule.deleteRule(2);\n"
            + "  } catch(e) {\n"
            + "    logEx(e);\n"
            + "  }\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @font-face inside @media; so far the whole media rule was dropped.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "[object CSSMediaRule]", "2", "[object CSSFontFaceRule]", "HtmlUnit", "p", "div"})
    @HtmlUnitNYI(CHROME = {"2", "[object CSSMediaRule]", "2", "[object CSSFontFaceRule]", "TypeError"},
            EDGE = {"2", "[object CSSMediaRule]", "2", "[object CSSFontFaceRule]", "TypeError"},
            FF = {"2", "[object CSSMediaRule]", "2", "[object CSSFontFaceRule]", "TypeError"},
            FF_ESR = {"2", "[object CSSMediaRule]", "2", "[object CSSFontFaceRule]", "TypeError"})
    public void fontFaceInMedia() throws Exception {
        final String css = "@media screen { @font-face { font-family: HtmlUnit; src: url(test.woff); } p {"
            + " color: red; } }\n div { color: blue; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0]);\n"
            + "    log(rules[0].cssRules.length);\n"
            + "    log(rules[0].cssRules[0]);\n"
            + "    log(rules[0].cssRules[0].style.fontFamily);\n"
            + "    log(rules[0].cssRules[1].selectorText);\n"
            + "    log(rules[1].selectorText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("@media screen {\n  @font-face { font-family: HtmlUnit; src: url(\"test.woff\"); }\n  p { color: red; }\n}")
    public void fontFaceInMediaCssText() throws Exception {
        final String css = "@media screen { @font-face { font-family: HtmlUnit; src: url(test.woff); } p {"
            + " color: red; } }";
        final String js = "    log(document.styleSheets[0].cssRules[0].cssText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    @HtmlUnitNYI(CHROME = {"false",
                           "true"},
            EDGE = {"false",
                    "true"},
            FF = {"false",
                  "true"},
            FF_ESR = {"false",
                      "true"})
    public void fontFaceInMediaParent() throws Exception {
        final String css = "@media screen { @font-face { font-family: HtmlUnit; src: url(test.woff); } }";
        final String js = "    var media = document.styleSheets[0].cssRules[0];\n"
            + "    log(media.cssRules[0].parentRule === media);\n"
            + "    log(media.cssRules[0].parentStyleSheet === document.styleSheets[0]);\n";
        test(css, js);
    }

    /**
     * The rules following the @font-face are applied and do not leak out of the @media rule.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 255)"})
    public void fontFaceInMediaApplied() throws Exception {
        final String css = "@media screen { @font-face { font-family: HtmlUnit; src: url(test.woff); } #p {"
            + " color: red; } }\n #d { color: blue; }";
        final String js = "    log(window.getComputedStyle(document.getElementById('p')).color);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "2", "rgb(0, 0, 0)", "rgb(0, 0, 255)"})
    public void fontFaceInMediaNotMatching() throws Exception {
        final String css = "@media print { @font-face { font-family: HtmlUnit; src: url(test.woff); } #p {"
            + " color: red; } }\n #d { color: blue; }";
        final String js = "    var rules = document.styleSheets[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0].cssRules.length);\n"
            + "    log(window.getComputedStyle(document.getElementById('p')).color);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "[object CSSFontFaceRule]", "[object CSSFontFaceRule]"})
    public void fontFaceInMediaFirstRule() throws Exception {
        final String css = "@media screen { @font-face { font-family: HtmlUnit; src: url(test.woff); }"
            + " @font-face { font-family: HtmlUnit2; } }";
        final String js = "    var rules = document.styleSheets[0].cssRules[0].cssRules;\n"
            + "    log(rules.length);\n"
            + "    log(rules[0]);\n"
            + "    log(rules[1]);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "[object CSSFontFaceRule]"})
    public void fontFaceInNestedMedia() throws Exception {
        final String css = "@media screen { @media (min-width: 1px) { @font-face { font-family: HtmlUnit;"
            + " src: url(test.woff); } } }";
        final String js = "    var outer = document.styleSheets[0].cssRules[0];\n"
            + "    log(outer.cssRules.length);\n"
            + "    log(outer.cssRules[0].cssRules.length);\n"
            + "    log(outer.cssRules[0].cssRules[0]);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "[object CSSFontFaceRule]"})
    public void fontFaceInMediaInsertRule() throws Exception {
        final String css = "";
        final String js = "    var sheet = document.styleSheets[0];\n"
            + "    sheet.insertRule('@media screen { @font-face { font-family: HtmlUnit; } }', 0);\n"
            + "    log(sheet.cssRules.length);\n"
            + "    log(sheet.cssRules[0].cssRules.length);\n"
            + "    log(sheet.cssRules[0].cssRules[0]);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "[object CSSFontFaceRule]", "p"})
    public void fontFaceInsertRuleIntoMedia() throws Exception {
        final String css = "@media screen { p { color: red; } }";
        final String js = "    var media = document.styleSheets[0].cssRules[0];\n"
            + "    media.insertRule('@font-face { font-family: HtmlUnit; }', 0);\n"
            + "    log(media.cssRules.length);\n"
            + "    log(media.cssRules[0]);\n"
            + "    log(media.cssRules[1].selectorText);\n";
        test(css, js);
    }

    /**
     * 'not' without media type; the implicit 'all' is not serialized.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not (color)", "not (color)", "rgb(0, 0, 0)"})
    public void mediaNotCondition() throws Exception {
        final String css = "@media not (color) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not (monochrome)", "not (monochrome)", "rgb(255, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"1",
                           "not (monochrome)",
                           "not (monochrome)",
                           "rgb(0, 0, 0)"},
            EDGE = {"1",
                    "not (monochrome)",
                    "not (monochrome)",
                    "rgb(0, 0, 0)"},
            FF = {"1",
                  "not (monochrome)",
                  "not (monochrome)",
                  "rgb(0, 0, 0)"},
            FF_ESR = {"1",
                      "not (monochrome)",
                      "not (monochrome)",
                      "rgb(0, 0, 0)"})
    public void mediaNotConditionMatching() throws Exception {
        final String css = "@media not (monochrome) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not (min-width: 1px)", "not (min-width: 1px)", "rgb(0, 0, 0)"})
    public void mediaNotConditionMinWidth() throws Exception {
        final String css = "@media not (min-width: 1px) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not (max-width: 1px)", "not (max-width: 1px)", "rgb(255, 0, 0)"})
    public void mediaNotConditionMaxWidth() throws Exception {
        final String css = "@media not (max-width: 1px) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not (color)", "not (color)", "rgb(0, 0, 0)"})
    public void mediaNotConditionUpperCase() throws Exception {
        final String css = "@media NOT (color) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not ((color) and (min-width: 1px))", "not ((color) and (min-width: 1px))",
             "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = "TypeError",
            EDGE = "TypeError",
            FF = "TypeError",
            FF_ESR = "TypeError")
    public void mediaNotConditionAnd() throws Exception {
        final String css = "@media not ((color) and (min-width: 1px)) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not print", "not print", "rgb(255, 0, 0)"})
    public void mediaNotType() throws Exception {
        final String css = "@media not print { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not screen and (color)", "not screen and (color)", "rgb(0, 0, 0)"})
    public void mediaNotTypeAndCondition() throws Exception {
        final String css = "@media not screen and (color) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not all and (color)", "not all and (color)", "rgb(0, 0, 0)"})
    public void mediaNotAllAndCondition() throws Exception {
        final String css = "@media not all and (color) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "screen and not (color)", "screen and not (color)", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = "TypeError",
            EDGE = "TypeError",
            FF = "TypeError",
            FF_ESR = "TypeError")
    public void mediaTypeAndNotCondition() throws Exception {
        final String css = "@media screen and not (color) { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "not (color), print", "not (color), print", "rgb(0, 0, 0)"})
    public void mediaNotConditionList() throws Exception {
        final String css = "@media not (color), print { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "not (color), screen", "not (color), screen", "rgb(255, 0, 0)"})
    public void mediaNotConditionListMatching() throws Exception {
        final String css = "@media not (color), screen { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * 'color' is parsed as (unknown) media type.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "not color", "not color", "rgb(255, 0, 0)"})
    public void mediaNotConditionMissingParentheses() throws Exception {
        final String css = "@media not color { #d { color: red; } }";
        final String js = "    var rule = document.styleSheets[0].cssRules[0];\n"
            + "    log(rule.media.length);\n"
            + "    log(rule.media.mediaText);\n"
            + "    log(rule.conditionText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("not (color)")
    public void mediaNotConditionItem() throws Exception {
        final String css = "@media not (color) { p { color: red; } }";
        final String js = "    log(document.styleSheets[0].cssRules[0].media.item(0));\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not (color)", "1"})
    @HtmlUnitNYI(CHROME = {"screen",
                           "1"},
            EDGE = {"screen",
                    "1"},
            FF = {"screen",
                  "1"},
            FF_ESR = {"screen",
                      "1"})
    public void mediaNotConditionSetMediaText() throws Exception {
        final String css = "@media screen { p { color: red; } }";
        final String js = "    var media = document.styleSheets[0].cssRules[0].media;\n"
            + "    media.mediaText = 'not (color)';\n"
            + "    log(media.mediaText);\n"
            + "    log(media.length);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"screen, not (monochrome)", "2"})
    @HtmlUnitNYI(CHROME = "TypeError",
            EDGE = "TypeError",
            FF = "TypeError",
            FF_ESR = "TypeError")
    public void mediaNotConditionAppendMedium() throws Exception {
        final String css = "@media screen { p { color: red; } }";
        final String js = "    var media = document.styleSheets[0].cssRules[0].media;\n"
            + "    media.appendMedium('not (monochrome)');\n"
            + "    log(media.mediaText);\n"
            + "    log(media.length);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("@media not (color) {\n  p { color: red; }\n}")
    public void mediaNotConditionCssText() throws Exception {
        final String css = "@media not (color) { p { color: red; } }";
        final String js = "    log(document.styleSheets[0].cssRules[0].cssText);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("not (color)")
    public void mediaNotConditionInsertRule() throws Exception {
        final String css = "";
        final String js = "    var sheet = document.styleSheets[0];\n"
            + "    sheet.insertRule('@media not (color) { p { color: red; } }', 0);\n"
            + "    log(sheet.cssRules[0].media.mediaText);\n";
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
