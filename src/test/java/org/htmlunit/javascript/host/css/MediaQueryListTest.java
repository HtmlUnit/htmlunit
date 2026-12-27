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
 * Tests for {@link MediaQueryList}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class MediaQueryListTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void matches() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    if (window.matchMedia) {\n"
            + "      log(window.matchMedia('(min-width: 400px)').matches);\n"
            + "    }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"added", "removed"})
    public void listener() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function listener(mql) {\n"
            + "    log(mql);\n"
            + "  }\n"

            + "  function test() {\n"
            + "    if (window.matchMedia) {\n"
            + "      var mql = window.matchMedia('(min-width: 400px)');\n"
            + "      mql.addListener(listener);\n"
            + "      log('added');\n"
            + "      mql.removeListener(listener);\n"
            + "      log('removed');\n"
            + "    }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not (color)", "false"})
    public void matchMediaNotCondition() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('not (color)');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not (monochrome)", "true"})
    @HtmlUnitNYI(CHROME = {"not (monochrome)", "false"},
            EDGE = {"not (monochrome)", "false"},
            FF = {"not (monochrome)", "false"},
            FF_ESR = {"not (monochrome)", "false"})
    public void matchMediaNotConditionMatching() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('not (monochrome)');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not (min-width: 1px)", "false"})
    public void matchMediaNotConditionMinWidth() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('not (min-width: 1px)');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not all and (color)", "false"})
    public void matchMediaNotAllAndCondition() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('not all and (color)');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"screen and not (color)", "false"})
    @HtmlUnitNYI(CHROME = {"screen and not (color)", "true"},
            EDGE = {"screen and not (color)", "true"},
            FF = {"screen and not (color)", "true"},
            FF_ESR = {"screen and not (color)", "true"})
    public void matchMediaTypeAndNotCondition() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('screen and not (color)');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not (color)", "false"})
    @HtmlUnitNYI(CHROME = {"NOT (COLOR)", "false"},
            EDGE = {"NOT (COLOR)", "false"},
            FF = {"NOT (COLOR)", "false"},
            FF_ESR = {"NOT (COLOR)", "false"})
    public void matchMediaNotConditionUpperCase() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('NOT (COLOR)');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not (color), screen", "true"})
    public void matchMediaNotConditionList() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('not (color), screen');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not color", "true"})
    public void matchMediaNotConditionMissingParentheses() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('not color');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
        test(css, js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"not (color)", "rgb(0, 0, 0)"})
    public void styleMediaAttributeNotCondition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style media='not (color)'>\n"
            + "  #d { color: red; }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    log(document.styleSheets[0].media.mediaText);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<div id='d'>HtmlUnit</div>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * The media query from github.com, see https://github.com/HtmlUnit/htmlunit/issues/446.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"(max-width: calc(9999.98px))", "true"})
    @HtmlUnitNYI(CHROME = {"(max-width: calc(10000px - 0.02px))", "true"},
            EDGE = {"(max-width: calc(10000px - 0.02px))", "true"},
            FF = {"(max-width: calc(10000px - 0.02px))", "true"},
            FF_ESR = {"(max-width: calc(10000px - 0.02px))", "true"})
    public void matchMediaCalc() throws Exception {
        final String css = "";
        final String js = "    var mql = window.matchMedia('(max-width: calc(10000px - 0.02px))');\n"
            + "    log(mql.media);\n"
            + "    log(mql.matches);\n";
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
