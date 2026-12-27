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
package org.htmlunit.javascript.host.dom;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link DOMException}, especially for the relation to {@code Error}.
 *
 * @author Ronald Brill
 */
public class DOMException2Test extends WebDriverTestCase {

    /**
     * JS helpers: create a div with the given content, a text node, a fragment, or an xml document.
     */
    private static final String HELPER_JS
        = "  function element(html) {\n"
        + "    var div = document.createElement('div');\n"
        + "    div.innerHTML = html;\n"
        + "    return div;\n"
        + "  }\n"
        + "  function text(data) { return document.createTextNode(data); }\n"
        + "  function fragment(html) {\n"
        + "    var result = document.createDocumentFragment();\n"
        + "    var div = element(html);\n"
        + "    while (div.firstChild) { result.appendChild(div.firstChild); }\n"
        + "    return result;\n"
        + "  }\n"
        + "  function xml(source) { return new DOMParser().parseFromString(source, 'text/xml'); }\n"
        + "  function type(object) { return Object.prototype.toString.call(object); }\n";

    /**
     * The function toString() of an error.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"NotFoundError: m", "m2", "Error"})
    public void excToString() throws Exception {
        test("  log(new DOMException('m', 'NotFoundError').toString());\n"
                + "  log(new DOMException('m2', '').toString());\n"
                + "  log(new DOMException().toString());\n");
    }

    /**
     * The exception thrown by a function.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true,true,InvalidCharacterError,5,InvalidCharacterError,string,[object DOMException]")
    public void excInst() throws Exception {
        test("  try { document.createElement('<') } catch(e) { log([e instanceof DOMException,\n"
                + "      e instanceof Error, e.name, e.code, String(e).split(':')[0], typeof e.stack,\n"
                + "      type(e)].join()); }\n");
    }

    /**
     * The message and the name.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("m|NotFoundError|8|true|NotFoundError: m")
    public void excNew() throws Exception {
        test("  var e = new DOMException('m', 'NotFoundError');\n"
                + "  log([e.message, e.name, e.code, e instanceof Error, e + ''].join('|'));\n");
    }

    /**
     * All arguments are optional.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("|Error|0|Error")
    public void excNew2() throws Exception {
        test("  var e = new DOMException();\n"
                + "  log([e.message, e.name, e.code, e + ''].join('|'));\n");
    }

    /**
     * A name without a code.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Foo|0")
    public void excNew3() throws Exception {
        test("  var e = new DOMException('m', 'Foo');\n"
                + "  log([e.name, e.code].join('|'));\n");
    }

    /**
     * The constructor can not be called as a function.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void excNew5() throws Exception {
        test("  try {\n"
                + "    log(DOMException('m'));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constants of the constructor and the prototype.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("8 8 25")
    public void excConst() throws Exception {
        test("  log(DOMException.NOT_FOUND_ERR + ' ' + new DOMException().NOT_FOUND_ERR + ' '\n"
                + "      + DOMException.prototype.DATA_CLONE_ERR);\n");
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
            + HELPER_JS
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
