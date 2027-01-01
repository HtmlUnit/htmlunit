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
package org.htmlunit.javascript.host.html;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code HTMLScriptElement.supports()}.
 *
 * @author Ronald Brill
 */
public class HTMLScriptElementSupportsTest extends WebDriverTestCase {

    /**
     * The type classic.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void classic() throws Exception {
        test("  log(HTMLScriptElement.supports('classic'));\n");
    }

    /**
     * The type module.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void module() throws Exception {
        test("  log(HTMLScriptElement.supports('module'));\n");
    }

    /**
     * The type importmap.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void importmap() throws Exception {
        test("  log(HTMLScriptElement.supports('importmap'));\n");
    }

    /**
     * The type speculationrules.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "true",
            FF = "false",
            FF_ESR = "false")
    public void speculationrules() throws Exception {
        test("  log(HTMLScriptElement.supports('speculationrules'));\n");
    }

    /**
     * The type webbundle.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "true",
            FF = "false",
            FF_ESR = "false")
    public void webbundle() throws Exception {
        test("  log(HTMLScriptElement.supports('webbundle'));\n");
    }

    /**
     * The type is case sensitive.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void caseSensitive() throws Exception {
        test("  log(HTMLScriptElement.supports('Classic'));\n"
                + "  log(HTMLScriptElement.supports('MODULE'));\n");
    }

    /**
     * The type is not trimmed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void whitespace() throws Exception {
        test("  log(HTMLScriptElement.supports(' classic'));\n"
                + "  log(HTMLScriptElement.supports('module '));\n");
    }

    /**
     * A mime type is not a type of script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void mimeType() throws Exception {
        test("  log(HTMLScriptElement.supports('text/javascript'));\n"
                + "  log(HTMLScriptElement.supports('application/javascript'));\n");
    }

    /**
     * Unknown types.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "false", "false"})
    public void unknown() throws Exception {
        test("  ['', 'json', 'css', 'script'].forEach(function(type) { log(HTMLScriptElement.supports(type)); });\n");
    }

    /**
     * The argument is converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "true"})
    public void undefinedAndNull() throws Exception {
        test("  log(HTMLScriptElement.supports(undefined));\n"
                + "  log(HTMLScriptElement.supports(null));\n"
                + "  log(HTMLScriptElement.supports({ toString: function() { return 'module'; } }));\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void withoutArgument() throws Exception {
        test("  try {\n"
                + "    log(HTMLScriptElement.supports());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A symbol can't be converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void symbol() throws Exception {
        test("  try {\n"
                + "    log(HTMLScriptElement.supports(Symbol('module')));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * Executes the script and verifies the log.
     *
     * @param script the script to execute
     * @throws Exception if the test fails
     */
    private void test(final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
