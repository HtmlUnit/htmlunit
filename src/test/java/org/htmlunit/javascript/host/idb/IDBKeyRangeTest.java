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
package org.htmlunit.javascript.host.idb;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link IDBKeyRange}.
 *
 * @author Ronald Brill
 */
public class IDBKeyRangeTest extends WebDriverTestCase {

    /**
     * A number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [1] false", "number [1] false"})
    public void onlyNumber() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(1));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * Infinity is a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [Infinity] false", "number [Infinity] false"})
    public void onlyInfinity() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(Infinity));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string [a] false", "string [a] false"})
    public void onlyString() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only('a'));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The empty string is a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string [] false", "string [] false"})
    public void onlyEmptyString() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(''));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An array of valid keys.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"object [1,a] false", "object [1,a] false"})
    public void onlyArray() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only([1, 'a']));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An empty array.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"object [] false", "object [] false"})
    public void onlyEmptyArray() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only([]));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An array of arrays.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"object [1,2,3] false", "object [1,2,3] false"})
    public void onlyNestedArray() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only([[1], [2, 3]]));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A date.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Date]", "5", "false"})
    public void onlyDate() throws Exception {
        test("  try {\n"
                + "    var date = new Date(5);\n"
                + "    var range = IDBKeyRange.only(date);\n"
                + "    log(Object.prototype.toString.call(range.lower));\n"
                + "    log(range.upper.getTime());\n"
                + "    log(range.lower === date);\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An ArrayBuffer.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object ArrayBuffer]", "1,2"})
    public void onlyArrayBuffer() throws Exception {
        test("  try {\n"
                + "    var range = IDBKeyRange.only(new Uint8Array([1, 2]).buffer);\n"
                + "    log(range.lower);\n"
                + "    log(new Uint8Array(range.lower).join());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * Only the visible part of the buffer is used.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object ArrayBuffer]", "2,3"})
    public void onlyTypedArray() throws Exception {
        test("  try {\n"
                + "    var range = IDBKeyRange.only(new Uint8Array([1, 2, 3, 4]).subarray(1, 3));\n"
                + "    log(range.lower);\n"
                + "    log(new Uint8Array(range.lower).join());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * NaN is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyNaN() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(NaN));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An invalid date is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyInvalidDate() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(new Date(NaN)));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The value undefined is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyUndefined() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(undefined));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The value null is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyNull() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(null));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A boolean is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyBoolean() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(true));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An object is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyObject() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only({}));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A Number object is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyNumberObject() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(new Number(1)));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A String object is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyStringObject() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(new String('a')));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A symbol is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlySymbol() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(Symbol('a')));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A BigInt is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyBigInt() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(BigInt(1)));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A key range is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyKeyRange() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only(IDBKeyRange.only(1)));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * All members of the array have to be valid keys.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyArrayWithInvalidMember() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only([1, undefined]));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A hole inside the array is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyArrayWithHole() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.only([1, , 2]));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An array containing itself is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void onlyCyclicArray() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    var a = [1];\n"
                + "    a.push(a);\n"
                + "    dump(IDBKeyRange.only(a));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The same array can be used twice.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[[1],[1]]")
    public void onlySameArrayTwice() throws Exception {
        test("  try {\n"
                + "    var a = [1];\n"
                + "    log(JSON.stringify(IDBKeyRange.only([a, a]).lower));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An exception thrown by a getter is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("RangeError")
    public void onlyArrayGetterThrows() throws Exception {
        test("  try {\n"
                + "    var a = [1];\n"
                + "    Object.defineProperty(a, 0, { get: function() { throw new RangeError('test'); } });\n"
                + "    IDBKeyRange.only(a);\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The key is a copy of the array, the getters create a new one each time.
     * Firefox creates the copy only once and always returns the same one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"[1]", "false", "false"},
            FF = {"[1]", "true", "false"},
            FF_ESR = {"[1]", "true", "false"})
    @HtmlUnitNYI(FF = {"[1]", "false", "false"},
            FF_ESR = {"[1]", "false", "false"})
    public void onlyArrayIsCopied() throws Exception {
        test("  try {\n"
                + "    var a = [1];\n"
                + "    var range = IDBKeyRange.only(a);\n"
                + "    a.push(2);\n"
                + "    log(JSON.stringify(range.lower));\n"
                + "    log(range.lower === range.lower);\n"
                + "    log(range.lower === range.upper);\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void onlyWithoutArgument() throws Exception {
        test("  try {\n"
                + "    IDBKeyRange.only();\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void lowerBoundWithoutArgument() throws Exception {
        test("  try {\n"
                + "    IDBKeyRange.lowerBound();\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void upperBoundWithoutArgument() throws Exception {
        test("  try {\n"
                + "    IDBKeyRange.upperBound();\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void boundWithoutArgument() throws Exception {
        test("  try {\n"
                + "    IDBKeyRange.bound();\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * Both bounds are required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void boundOneArgument() throws Exception {
        test("  try {\n"
                + "    IDBKeyRange.bound(1);\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A lower bound only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [1] false", "undefined [undefined] true"})
    public void lowerBound() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.lowerBound(1));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A lower bound only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [1] true", "undefined [undefined] true"})
    public void lowerBoundOpen() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.lowerBound(1, true));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The flag is converted to a boolean.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [1] true", "undefined [undefined] true"})
    public void lowerBoundOpenConverted() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.lowerBound(1, 'x'));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An upper bound only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined [undefined] true", "number [1] false"})
    public void upperBound() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.upperBound(1));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An upper bound only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined [undefined] true", "number [1] true"})
    public void upperBoundOpen() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.upperBound(1, true));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The bound is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void upperBoundInvalid() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.upperBound(undefined));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * Both bounds.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [1] false", "number [2] false"})
    public void bound() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.bound(1, 2));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The lower bound is open.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [1] true", "number [2] false"})
    public void boundLowerOpen() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.bound(1, 2, true));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The upper bound is open.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [1] false", "number [2] true"})
    public void boundUpperOpen() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.bound(1, 2, false, true));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * Both bounds are the same key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number [1] false", "number [1] false"})
    public void boundSameKey() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.bound(1, 1));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The range would be empty.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void boundSameKeyLowerOpen() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.bound(1, 1, true));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The range would be empty.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void boundSameKeyUpperOpen() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.bound(1, 1, false, true));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The lower bound is greater than the upper bound.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void boundWrongOrder() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.bound(2, 1));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The upper bound is not a valid key.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void boundInvalidKey() throws Exception {
        test("  function dump(r) {\n"
                + "    log(typeof r.lower + ' [' + r.lower + '] ' + r.lowerOpen);\n"
                + "    log(typeof r.upper + ' [' + r.upper + '] ' + r.upperOpen);\n"
                + "  }\n"
                + "  try {\n"
                + "    dump(IDBKeyRange.bound(1, NaN));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The order of the types is number, date, string, binary, and array.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"valid DataError ", "valid DataError ", "valid DataError ", "valid DataError "})
    public void orderOfTypes() throws Exception {
        test("  function check(a, b) {\n"
                + "    var result = '';\n"
                + "    [[a, b], [b, a]].forEach(function(keys) {\n"
                + "      try {\n"
                + "        IDBKeyRange.bound(keys[0], keys[1]);\n"
                + "        result += 'valid ';\n"
                + "      } catch(e) { result += e.name + ' '; }\n"
                + "    });\n"
                + "    log(result);\n"
                + "  }\n"
                + "  check(1, new Date(0));\n"
                + "  check(new Date(0), '');\n"
                + "  check('z', new ArrayBuffer(0));\n"
                + "  check(new Uint8Array([9]), []);\n");
    }

    /**
     * The arrays are compared member by member, then by the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"valid DataError ", "valid DataError ", "valid valid "})
    public void orderOfArrays() throws Exception {
        test("  function check(a, b) {\n"
                + "    var result = '';\n"
                + "    [[a, b], [b, a]].forEach(function(keys) {\n"
                + "      try {\n"
                + "        IDBKeyRange.bound(keys[0], keys[1]);\n"
                + "        result += 'valid ';\n"
                + "      } catch(e) { result += e.name + ' '; }\n"
                + "    });\n"
                + "    log(result);\n"
                + "  }\n"
                + "  check([1], [1, 0]);\n"
                + "  check([1, 5], [2]);\n"
                + "  check([1, 2], [1, 2]);\n");
    }

    /**
     * The bytes are unsigned.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"valid DataError ", "valid DataError "})
    public void orderOfBinary() throws Exception {
        test("  function check(a, b) {\n"
                + "    var result = '';\n"
                + "    [[a, b], [b, a]].forEach(function(keys) {\n"
                + "      try {\n"
                + "        IDBKeyRange.bound(keys[0], keys[1]);\n"
                + "        result += 'valid ';\n"
                + "      } catch(e) { result += e.name + ' '; }\n"
                + "    });\n"
                + "    log(result);\n"
                + "  }\n"
                + "  check(new Uint8Array([1]), new Uint8Array([200]));\n"
                + "  check(new Uint8Array([1]), new Uint8Array([1, 0]));\n");
    }

    /**
     * The strings are compared by code units.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"valid DataError ", "valid DataError "})
    public void orderOfStrings() throws Exception {
        test("  function check(a, b) {\n"
                + "    var result = '';\n"
                + "    [[a, b], [b, a]].forEach(function(keys) {\n"
                + "      try {\n"
                + "        IDBKeyRange.bound(keys[0], keys[1]);\n"
                + "        result += 'valid ';\n"
                + "      } catch(e) { result += e.name + ' '; }\n"
                + "    });\n"
                + "    log(result);\n"
                + "  }\n"
                + "  check('B', 'a');\n"
                + "  check('\\ud800\\udc00', '\\uffff');\n");
    }

    /**
     * The keys 0 and -0 are equal.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("valid valid ")
    public void orderOfZero() throws Exception {
        test("  function check(a, b) {\n"
                + "    var result = '';\n"
                + "    [[a, b], [b, a]].forEach(function(keys) {\n"
                + "      try {\n"
                + "        IDBKeyRange.bound(keys[0], keys[1]);\n"
                + "        result += 'valid ';\n"
                + "      } catch(e) { result += e.name + ' '; }\n"
                + "    });\n"
                + "    log(result);\n"
                + "  }\n"
                + "  check(0, -0);\n");
    }

    /**
     * The range has an open lower bound and a closed upper bound.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "true", "true", "false", "false"})
    public void includes() throws Exception {
        test("  try {\n"
                + "    var range = IDBKeyRange.bound(1, 5, true, false);\n"
                + "    [0, 1, 2, 5, 6, 'a'].forEach(function(key) { log(range.includes(key)); });\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A range without upper bound contains also all keys of the following types.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "true", "false"})
    public void includesOneBound() throws Exception {
        test("  try {\n"
                + "    log(IDBKeyRange.lowerBound(1).includes('a'));\n"
                + "    log(IDBKeyRange.lowerBound(1).includes(0));\n"
                + "    log(IDBKeyRange.upperBound(5).includes(5));\n"
                + "    log(IDBKeyRange.upperBound(5, true).includes(5));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The key is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DataError/DOMException")
    public void includesInvalidKey() throws Exception {
        test("  try {\n"
                + "    log(IDBKeyRange.only(1).includes(NaN));\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void includesWithoutArgument() throws Exception {
        test("  try {\n"
                + "    log(IDBKeyRange.only(1).includes());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * There is no public constructor.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void constructor() throws Exception {
        test("  try {\n"
                + "    log(new IDBKeyRange());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The created object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object IDBKeyRange]", "true"})
    public void type() throws Exception {
        test("  try {\n"
                + "    var range = IDBKeyRange.only(1);\n"
                + "    log(range);\n"
                + "    log(range instanceof IDBKeyRange);\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The properties are readonly.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "false"})
    public void readonly() throws Exception {
        test("  try {\n"
                + "    var range = IDBKeyRange.only(1);\n"
                + "    range.lower = 2;\n"
                + "    range.lowerOpen = true;\n"
                + "    log(range.lower);\n"
                + "    log(range.lowerOpen);\n"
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
