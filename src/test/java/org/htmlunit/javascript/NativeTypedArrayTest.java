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
package org.htmlunit.javascript;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for the various TypedArray's.
 *
 * @author Ronald Brill
 */
public class NativeTypedArrayTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"BigInt64Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringBigInt64Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new BigInt64Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"BigUint64Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringBigUint64Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new BigUint64Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Float16Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringFloat16Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Float16Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Float32Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringFloat32Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Float32Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Float64Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringFloat64Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Float64Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Int8Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringInt8Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Int8Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Int16Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringInt16Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Int16Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Int32Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringInt32Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Int32Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Uint8Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringUint8Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Uint8Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Uint16Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringUint16Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Uint16Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Uint32Array", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringUint32Array() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Uint32Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Uint8ClampedArray", "false", "true",
             "undefined", "false", "true",
             "undefined", "true", "true",
             "Symbol(Symbol.iterator),Symbol(Symbol.toStringTag)"})
    public void toStringUint8ClampedArray() throws Exception {
        loadPageVerifyTitle2(toStringTagTest("new Uint8ClampedArray(1)"));
    }

    private static String toStringTagTest(final String init) {
        return
            DOCTYPE_HTML
            + "<html></head>\n"
            + "<body>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function sortFunction(s1, s2) {\n"
            + "    var s1lc = s1.toLowerCase();\n"
            + "    var s2lc =  s2.toLowerCase();\n"
            + "    if (s1lc > s2lc) { return 1; }\n"
            + "    if (s1lc < s2lc) { return -1; }\n"
            + "    return s1 > s2 ? 1 : -1;\n"
            + "  }\n"

            + "  var typedArray = " + init + ";\n"
            + "  log((typedArray)[Symbol.toStringTag]);\n"
            + "  log(typedArray.hasOwnProperty(Symbol.toStringTag));\n"
            + "  log(Symbol.toStringTag in typedArray);\n"

            + "  var typedArrayProto = typedArray.__proto__;"
            + "  log((typedArrayProto)[Symbol.toStringTag]);\n"
            + "  log(typedArrayProto.hasOwnProperty(Symbol.toStringTag));\n"
            + "  log(Symbol.toStringTag in typedArrayProto);\n"

            + "  var typedArrayProtoProto = typedArray.__proto__.__proto__;"
            + "  log((typedArrayProtoProto)[Symbol.toStringTag]);\n"
            + "  log(typedArrayProtoProto.hasOwnProperty(Symbol.toStringTag));\n"
            + "  log(Symbol.toStringTag in typedArrayProtoProto);\n"

            + "  var syms = Object.getOwnPropertySymbols(typedArrayProtoProto);\n"
            + "  var symStrs = [];"
            + "  for (i = 0; i < syms.length; i++) {\n"
            + "    symStrs.push(syms[i].toString());\n"
            + "  }\n"
            + "  symStrs.sort(sortFunction);\n"
            + "  log(symStrs);"
            + "</script>\n"
            + "</body></html>";
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyBigInt64Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new BigInt64Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyBigUint64Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new BigUint64Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyFloat16Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Float16Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyFloat32Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Float32Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyFloat64Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Float64Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyInt8Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Int8Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyInt16Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Int16Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyInt32Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Int32Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyUint8Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Uint8Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyUint16Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Uint16Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyUint32Array() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Uint32Array(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void definePropertyUint8ClampedArray() throws Exception {
        loadPageVerifyTitle2(definePropertyTest("new Uint8ClampedArray(1)"));
    }

    private static String definePropertyTest(final String init) {
        return
            DOCTYPE_HTML
            + "<html></head>\n"
            + "<body>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION

            + "  let typedArray = " + init + ";\n"
            + "  try {\n"
            + "    Object.defineProperty(typedArray, '100', { value: 42 });\n"
            + "    log('TypeError expected');\n"
            + "  } catch(e) {\n"
            + "    log(e instanceof TypeError);\n"
            + "  }\n"

            + "  try {\n"
            + "    log(Reflect.defineProperty(ta, '100', { value: 42 }));\n"
            + "  } catch(e) {\n"
            + "    log(e instanceof TypeError);\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";
    }

    /**
     * Comparator results -0 and NaN mean "equal".
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3,1,2,5,4")
    public void sortFloat64ComparatorNegativeZero() throws Exception {
        sortComparatorResult("Array.from(new Float64Array([3, 1, 2, 5, 4]).sort(function() { return -0; }))");
    }

    /**
     * Comparator results -0 and NaN mean "equal".
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3,1,2,5,4")
    public void sortInt32ComparatorNaN() throws Exception {
        sortComparatorResult("Array.from(new Int32Array([3, 1, 2, 5, 4]).sort(function() { return NaN; }))");
    }

    /**
     * Comparator results -0 and NaN mean "equal".
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3,1,2,5,4")
    public void toSortedFloat64ComparatorNegativeZero() throws Exception {
        sortComparatorResult("Array.from(new Float64Array([3, 1, 2, 5, 4]).toSorted(function() { return -0; }))");
    }

    /**
     * Comparator results -0 and NaN mean "equal".
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3,1,2,5,4")
    public void toSortedInt32ComparatorNaN() throws Exception {
        sortComparatorResult("Array.from(new Int32Array([3, 1, 2, 5, 4]).toSorted(function() { return NaN; }))");
    }

    /**
     * The comparator result -0 means "equal"; +0 and -0 elements keep their order.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0,-0,0,-0")
    public void sortFloat64ComparatorNegativeZeroKeepsZeros() throws Exception {
        sortComparatorResult("Array.from(new Float64Array([0, -0, 0, -0]).sort(function() { return -0; "
                + "})).map(function(x) { return Object.is(x, -0) ? '-0' : '0'; })");
    }

    /**
     * Sorting descending by negation returns -0 for equal values.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3,3,2,1,1")
    public void sortFloat64ComparatorNegativeZeroTies() throws Exception {
        sortComparatorResult("Array.from(new Float64Array([1, 3, 2, 3, 1]).sort(function(x, y) { return -(x - y); }))");
    }

    /**
     * All browsers sort typed arrays with a merge sort (only a result greater than 0 moves an element);
     * therefore a comparator returning bool works.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0,1,2,3,4,5,6,7,8,9")
    public void sortInt32BoolComparator() throws Exception {
        sortComparatorResult("Array.from(new Int32Array([5, 1, 4, 2, 3, 9, 7, 8, 6, 0])"
                + ".sort(function(x, y) { return x > y; }))");
    }

    /**
     * The sequence of comparator calls of the merge sort for typed arrays.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "1<>5 5<>2 1<>2 5<>1 2<>1 1<>1 5<>9",
            CHROME = "1<>5 1<>9 2<>1 2<>9 1<>1 5<>1 5<>2 5<>9",
            EDGE = "1<>5 1<>9 2<>1 2<>9 1<>1 5<>1 5<>2 5<>9")
    public void sortStepsInt32() throws Exception {
        sortComparatorResult("(function() {\n"
                + "  var steps = [];\n"
                + "  new Int32Array([1, 5, 2, 1, 9]).sort(function(x, y) {\n"
                + "    steps.push(x + '<>' + y);\n"
                + "    return x - y;\n"
                + "  });\n"
                + "  return steps.join(' ');\n"
                + "})()");
    }

    private void sortComparatorResult(final String js) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  try {\n"
            + "    log(String(" + js + "));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
