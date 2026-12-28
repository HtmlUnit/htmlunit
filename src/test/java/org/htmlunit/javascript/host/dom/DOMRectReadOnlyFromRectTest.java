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
 * Tests for {@code DOMRectReadOnly.fromRect()}.
 *
 * @author Ronald Brill
 */
public class DOMRectReadOnlyFromRectTest extends WebDriverTestCase {

    /**
     * All members of the dictionary.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 1 2 3 4")
    public void fromRectMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect({ x: 1, y: 2, width: 3, height: 4 }));\n");
    }

    /**
     * Missing members have a default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 0 2 0 0")
    public void fromRectMissingMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect({ y: 2 }));\n");
    }

    /**
     * Members with the value undefined have a default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 0 0 0 0")
    public void fromRectUndefinedMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect({ x: undefined, height: undefined }));\n");
    }

    /**
     * The value null is converted to a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 0 0 0 0")
    public void fromRectNullMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect({ x: null, height: null }));\n");
    }

    /**
     * All values are converted to a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 7 NaN 4 Infinity")
    public void fromRectConvertedMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect({ x: '7', y: 'abc', width: { valueOf: function() { return 4; } }, height: Infinity }));\n");
    }

    /**
     * The members of the prototype are used also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 8 0 0 0")
    public void fromRectInheritedMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect(Object.create({ x: 8 })));\n");
    }

    /**
     * The argument is optional.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 0 0 0 0")
    public void fromRectWithoutArgument() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect());\n");
    }

    /**
     * The argument is undefined.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 0 0 0 0")
    public void fromRectUndefined() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect(undefined));\n");
    }

    /**
     * The argument is null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 0 0 0 0")
    public void fromRectNull() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect(null));\n");
    }

    /**
     * A function is an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 0 0 0 0")
    public void fromRectFunction() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect(function() {}));\n");
    }

    /**
     * An array is an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 0 0 0 0")
    public void fromRectArray() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  dump(DOMRectReadOnly.fromRect([1, 2]));\n");
    }

    /**
     * A number is not an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void fromRectNumber() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  try {\n"
                + "    dump(DOMRectReadOnly.fromRect(5));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A string is not an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void fromRectString() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  try {\n"
                + "    dump(DOMRectReadOnly.fromRect('a'));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A symbol is not an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void fromRectSymbol() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  try {\n"
                + "    dump(DOMRectReadOnly.fromRect(Symbol('a')));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A symbol can't be converted to a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void fromRectSymbolMember() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  try {\n"
                + "    dump(DOMRectReadOnly.fromRect({ x: Symbol('a') }));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The result is always a new object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object DOMRectReadOnly] 1 2 3 4", "false", "true"})
    public void fromRectCopy() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  var orig = new DOMRectReadOnly(1, 2, 3, 4);\n"
                + "  var copy = DOMRectReadOnly.fromRect(orig);\n"
                + "  dump(copy);\n"
                + "  log(copy === orig);\n"
                + "  log(copy instanceof DOMRectReadOnly);\n");
    }

    /**
     * The members are read in lexicographical order.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("height,width,x,y")
    public void fromRectReadOrder() throws Exception {
        test("  var names = [];\n"
                + "  var init = {};\n"
                + "  ['x', 'y', 'z', 'w', 'width', 'height'].forEach(function(name) {\n"
                + "    Object.defineProperty(init, name, { get: function() { names.push(name); return 1; } });\n"
                + "  });\n"
                + "  DOMRectReadOnly.fromRect(init);\n"
                + "  log(names.join());\n");
    }

    /**
     * The function does not need a this object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMRectReadOnly] 1 0 0 0")
    public void fromRectDetached() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  var f = DOMRectReadOnly.fromRect;\n"
                + "  dump(f({ x: 1 }));\n");
    }

    /**
     * A negative width and height.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object DOMRectReadOnly] -1 0 -2 -3", "-3 -1 0 -3"})
    public void fromRectNegative() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.width + ' ' + o.height); }\n"
                + "  var rect = DOMRectReadOnly.fromRect({ x: -1, width: -2, height: -3 });\n"
                + "  dump(rect);\n"
                + "  log(rect.left + ' ' + rect.right + ' ' + rect.bottom + ' ' + rect.top);\n");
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
