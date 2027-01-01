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
package org.htmlunit.javascript.host.dom;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code DOMPointReadOnly.fromPoint()}.
 *
 * @author Ronald Brill
 */
public class DOMPointReadOnlyFromPointTest extends WebDriverTestCase {

    /**
     * All members of the dictionary.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 1 2 3 4")
    public void fromPointMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint({ x: 1, y: 2, z: 3, w: 4 }));\n");
    }

    /**
     * Missing members have a default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 0 2 0 1")
    public void fromPointMissingMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint({ y: 2 }));\n");
    }

    /**
     * Members with the value undefined have a default.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 0 0 0 1")
    public void fromPointUndefinedMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint({ x: undefined, w: undefined }));\n");
    }

    /**
     * The value null is converted to a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 0 0 0 0")
    public void fromPointNullMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint({ x: null, w: null }));\n");
    }

    /**
     * All values are converted to a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 7 NaN 4 Infinity")
    public void fromPointConvertedMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint({ x: '7', y: 'abc', z: { valueOf: function() { return 4; } }, w: Infinity }));\n");
    }

    /**
     * The members of the prototype are used also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 8 0 0 1")
    public void fromPointInheritedMembers() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint(Object.create({ x: 8 })));\n");
    }

    /**
     * The argument is optional.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 0 0 0 1")
    public void fromPointWithoutArgument() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint());\n");
    }

    /**
     * The argument is undefined.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 0 0 0 1")
    public void fromPointUndefined() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint(undefined));\n");
    }

    /**
     * The argument is null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 0 0 0 1")
    public void fromPointNull() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint(null));\n");
    }

    /**
     * A function is an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 0 0 0 1")
    public void fromPointFunction() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint(function() {}));\n");
    }

    /**
     * An array is an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 0 0 0 1")
    public void fromPointArray() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  dump(DOMPointReadOnly.fromPoint([1, 2]));\n");
    }

    /**
     * A number is not an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void fromPointNumber() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  try {\n"
                + "    dump(DOMPointReadOnly.fromPoint(5));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A string is not an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void fromPointString() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  try {\n"
                + "    dump(DOMPointReadOnly.fromPoint('a'));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A symbol is not an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void fromPointSymbol() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  try {\n"
                + "    dump(DOMPointReadOnly.fromPoint(Symbol('a')));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A symbol can't be converted to a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void fromPointSymbolMember() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  try {\n"
                + "    dump(DOMPointReadOnly.fromPoint({ x: Symbol('a') }));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The result is always a new object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object DOMPointReadOnly] 1 2 3 4", "false", "true"})
    public void fromPointCopy() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  var orig = new DOMPointReadOnly(1, 2, 3, 4);\n"
                + "  var copy = DOMPointReadOnly.fromPoint(orig);\n"
                + "  dump(copy);\n"
                + "  log(copy === orig);\n"
                + "  log(copy instanceof DOMPointReadOnly);\n");
    }

    /**
     * The members are read in lexicographical order.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("w,x,y,z")
    public void fromPointReadOrder() throws Exception {
        test("  var names = [];\n"
                + "  var init = {};\n"
                + "  ['x', 'y', 'z', 'w', 'width', 'height'].forEach(function(name) {\n"
                + "    Object.defineProperty(init, name, { get: function() { names.push(name); return 1; } });\n"
                + "  });\n"
                + "  DOMPointReadOnly.fromPoint(init);\n"
                + "  log(names.join());\n");
    }

    /**
     * The function does not need a this object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMPointReadOnly] 1 0 0 1")
    public void fromPointDetached() throws Exception {
        test("  function dump(o) { log(o + ' ' + o.x + ' ' + o.y + ' ' + o.z + ' ' + o.w); }\n"
                + "  var f = DOMPointReadOnly.fromPoint;\n"
                + "  dump(f({ x: 1 }));\n");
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
