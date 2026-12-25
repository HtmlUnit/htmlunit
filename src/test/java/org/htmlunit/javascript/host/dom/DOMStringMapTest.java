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
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link DOMStringMap}.
 *
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class DOMStringMapTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "there", "heho"})
    public void get() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.body.dataset.hi);\n"
            + "  log(document.body.dataset.hello);\n"
            + "  log(document.body.dataset.helloWorld);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()' data-hello='there' data-hello-world='heho'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"heho", "ReferenceError", "world is not defined",
             "ReferenceError", "World is not defined"})
    @HtmlUnitNYI(
            CHROME = {"heho", "ReferenceError", "\"world\" is not defined.",
                      "ReferenceError", "\"World\" is not defined."},
            EDGE = {"heho", "ReferenceError", "\"world\" is not defined.",
                    "ReferenceError", "\"World\" is not defined."},
            FF = {"heho", "ReferenceError", "\"world\" is not defined.",
                  "ReferenceError", "\"World\" is not defined."},
            FF_ESR = {"heho", "ReferenceError", "\"world\" is not defined.",
                      "ReferenceError", "\"World\" is not defined."})
    public void getInvalidName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.body.dataset.helloWorld);\n"

            + "  try {\n"
            + "    log(document.body.dataset.hello-world);\n"
            + "  } catch(e) { logEx(e); log(e.message);}\n"

            + "  try {\n"
            + "    log(document.body.dataset.hello-World);\n"
            + "  } catch(e) { logEx(e); log(e.message);}\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()' data-hello='hi' data-world='huhu' data-hello-world='heho'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"old", "old", "null", "null"})
    public void put() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  document.body.dataset.dateOfBirth = 'old';\n"
            + "  log(document.body.dataset.dateOfBirth);\n"
            + "  log(document.body.getAttribute('data-date-of-birth'));\n"

            + "  document.body.dataset.dateOfBirth = null;\n"
            + "  log(document.body.dataset.dateOfBirth);\n"
            + "  log(document.body.getAttribute('data-date-of-birth'));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined", "there", "undefined", "heho", "undefined"})
    public void delete() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.body.dataset.hi);\n"
            + "  delete document.body.dataset.hi;\n"
            + "  log(document.body.dataset.hi);\n"

            + "  log(document.body.dataset.hello);\n"
            + "  delete document.body.dataset.hello;\n"
            + "  log(document.body.dataset.hello);\n"

            + "  log(document.body.dataset.helloWorld);\n"
            + "  delete document.body.dataset.helloWorld;\n"
            + "  log(document.body.dataset.helloWorld);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()' data-hello='there' data-hello-world='heho'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The data attributes are own properties (Object.keys(), Object.getOwnPropertyNames(),
     * property descriptor, 'in', hasOwnProperty(), for...in, delete).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"foo,barBaz,a-1,x-Y", "foo,barBaz,a-1,x-Y", "2,true,true,true", "true", "false", "true", "foo,barBaz,a-1,x-Y", "true", "barBaz,a-1,x-Y", "false"})
    public void ownProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body id='bd' data-foo='1' data-bar-baz='2' data-a-1='3' data-x--y='4'>\n"
            + "<script>\n"
            + "  try {\n"
            + "    var o = document.body.dataset;\n"
            + "    log(Object.keys(o).join());\n"
            + "    log(Object.getOwnPropertyNames(o).join());\n"
            + "    var d = Object.getOwnPropertyDescriptor(o, 'barBaz');\n"
            + "    log(d ? d.value + ',' + d.writable + ',' + d.enumerable + ',' + d.configurable : d);\n"
            + "    log('foo' in o);\n"
            + "    log('unknown' in o);\n"
            + "    log(o.hasOwnProperty('barBaz'));\n"
            + "    var names = [];\n"
            + "    for (var n in o) { if (o.hasOwnProperty(n)) { names.push(n); } }\n"
            + "    log(names.join());\n"
            + "    log(delete o.foo);\n"
            + "    log(Object.keys(o).join());\n"
            + "    log(document.body.hasAttribute('data-foo'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The prototype has no indexed properties.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "-1", "false", "false", "undefined"})
    public void ownPropertiesPrototype() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  try {\n"
            + "    var o = DOMStringMap.prototype;\n"
            + "    log(Object.keys(o).indexOf('0'));\n"
            + "    log(Object.getOwnPropertyNames(o).indexOf('0'));\n"
            + "    log(o.hasOwnProperty('0'));\n"
            + "    log('0' in o);\n"
            + "    log(Object.getOwnPropertyDescriptor(o, '0'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false undefined", "true", "true", "true", "function"})
    public void deleteOperator() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    log(delete d.dataset.fooBar);\n"
            + "    log(d.hasAttribute('data-foo-bar') + ' ' + d.dataset.fooBar);\n"
            + "    log(delete d.dataset.fooBar);\n"
            + "    log(delete d.dataset.unknown);\n"
            + "    log(delete d.dataset.toString);\n"
            + "    log(typeof d.dataset.toString);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='d' data-foo-bar='1' data-0='zero' data-x-y='2'>d</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"zero", "true", "one", "true", "false undefined"})
    public void numericNames() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    log(d.dataset[0]);\n"
            + "    log(0 in d.dataset);\n"
            + "    d.dataset[1] = 'one';\n"
            + "    log(d.getAttribute('data-1'));\n"
            + "    log(delete d.dataset[0]);\n"
            + "    log(d.hasAttribute('data-0') + ' ' + d.dataset[0]);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='d' data-foo-bar='1' data-0='zero' data-x-y='2'>d</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "false", "true", "true", "SyntaxError/DOMException", "2", "one one"})
    public void nameWithDash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    log(d.dataset['x-y']);\n"
            + "    log('x-y' in d.dataset);\n"
            + "    log(delete d.dataset['x-y']);\n"
            + "    log(d.hasAttribute('data-x-y'));\n"
            + "    try { d.dataset['x-y'] = 'z'; log('ok'); } catch(e) { logEx(e) }\n"
            + "    log(d.dataset.xY);\n"
            + "    d.dataset['a-1'] = 'one';\n"
            + "    log(d.getAttribute('data-a-1') + ' ' + d.dataset['a-1']);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div id='d' data-foo-bar='1' data-0='zero' data-x-y='2'>d</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
