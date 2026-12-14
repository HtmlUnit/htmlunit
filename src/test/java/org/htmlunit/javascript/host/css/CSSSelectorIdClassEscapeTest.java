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

/**
 * Tests for id and class selectors with escaped characters (quotes, backslashes, hex escapes).
 * <p>The selectors are written as JavaScript String.raw templates; the Java string
 * is the css text with Java escaping only.</p>
 *
 * @author Ronald Brill
 */
public class CSSSelectorIdClassEscapeTest extends WebDriverTestCase {

    // the ids/classes: d1", a'b, a\b, a:b
    private static final String ELEMENTS =
            "<div title='dq' id='d1\"' class='c1\"'></div>\n"
            + "<div title='sq' id=\"a'b\" class=\"a'b\"></div>\n"
            + "<div title='bs' id='a\\b' class='a\\b'></div>\n"
            + "<div title='colon' id='a:b' class='a:b'></div>\n";

    /**
     * An escaped double quote in an id selector.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void idEscapedDoubleQuote() throws Exception {
        test("#d1\\\"");
    }

    /**
     * An escaped double quote in an id selector with a type selector (like htmx does).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void idEscapedDoubleQuoteWithType() throws Exception {
        test("DIV#d1\\\"");
    }

    /**
     * A hex escaped double quote in an id selector.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void idHexEscapedDoubleQuote() throws Exception {
        test("#d1\\22 ");
    }

    /**
     * An escaped single quote in an id selector.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("sq")
    public void idEscapedSingleQuote() throws Exception {
        test("#a\\'b");
    }

    /**
     * An escaped backslash in an id selector.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bs")
    public void idEscapedBackslash() throws Exception {
        test("#a\\\\b");
    }

    /**
     * An escaped colon in an id selector.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("colon")
    public void idEscapedColon() throws Exception {
        test("#a\\:b");
    }

    /**
     * An escaped double quote in a class selector.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("dq")
    public void classEscapedDoubleQuote() throws Exception {
        test(".c1\\\"");
    }

    /**
     * An escaped backslash in a class selector.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bs")
    public void classEscapedBackslash() throws Exception {
        test(".a\\\\b");
    }

    /**
     * Selectors built with CSS.escape().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"dq", "sq", "bs", "colon", "dq", "sq", "bs", "colon"})
    public void cssEscape() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + ELEMENTS
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var values = ['d1\"', \"a'b\", String.raw`a\\b`, 'a:b'];\n"
            + "  for (var i = 0; i < values.length; i++) {\n"
            + "    try {\n"
            + "      log(document.querySelector('#' + CSS.escape(values[i])).title);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  values[0] = 'c1\"';\n"
            + "  for (var i = 0; i < values.length; i++) {\n"
            + "    try {\n"
            + "      log(document.querySelector('.' + CSS.escape(values[i])).title);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The selectorText of a rule with escaped id and class selectors.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#d1\\\"", ".c1\\\"", "#a\\\\b"})
    public void selectorText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "#d1\\\" { color: red; }\n"
            + ".c1\\\" { color: red; }\n"
            + "#a\\\\b { color: red; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var rules = document.styleSheets[0].cssRules;\n"
            + "  for (var i = 0; i < rules.length; i++) {\n"
            + "    log(rules[i].selectorText);\n"
            + "  }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    private void test(final String selector) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + ELEMENTS
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var titles = [];\n"
            + "    var found = document.querySelectorAll(String.raw`" + selector + "`);\n"
            + "    for (var i = 0; i < found.length; i++) {\n"
            + "      titles.push(found[i].title);\n"
            + "    }\n"
            + "    log(titles.join(','));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
