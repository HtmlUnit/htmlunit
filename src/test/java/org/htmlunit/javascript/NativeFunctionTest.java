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
package org.htmlunit.javascript;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Function is a native JavaScript object and therefore provided by Rhino but some tests are needed here
 * to be sure that we have the expected results.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class NativeFunctionTest extends WebDriverTestCase {

    /**
     * Test for the methods with the same expectations for all browsers.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"apply: function", "arguments: object", "call: function", "constructor: function",
             "toString: function"})
    public void methods_common() throws Exception {
        final String[] methods = {"apply", "arguments", "call", "constructor", "toString"};
        final String html = NativeDateTest.createHTMLTestMethods("function() {}", methods);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("toSource: undefined")
    public void methods_toSource() throws Exception {
        final String html = NativeDateTest.createHTMLTestMethods("function() {}", "toSource");
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bind: function")
    public void methods_bind() throws Exception {
        final String html = NativeDateTest.createHTMLTestMethods("function() {}", "bind");
        loadPageVerifyTitle2(html);
    }

    /**
     * Ensure that "arguments" object doesn't see anything from Array's prototype.
     * This was a bug in Rhino from Head as of 06.01.2010 due to adaptation to ES5 (or to some early state
     * of the draft).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void arguments_prototype() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "var f1 = function() {};\n"
            + "var f2 = function() {};\n"
            + "Object.prototype.myFunction = f1;\n"
            + "Array.prototype.myFunction = f2;\n"
            + "var a = (function() { return arguments;})();\n"
            + "log(a.myFunction == f1);\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for bug 3076362.
     * @see <a href="https://bugzilla.mozilla.org/show_bug.cgi?id=600479">Rhino Bug 600479</a>
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void newFunctionWithSlashSlash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "var f1 = new Function('log(true) //');\n"
            + "f1.call();\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function\\sanonymous(\\n)\\s{\\n\\s\\s\\s\\svar\\sx\\s=\\s1;\\n}")
    public void newFunctionToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var f1 = new Function('    var x = 1;');\n"
            + "log(f1);\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function\\sanonymous(\\n)\\s{\\n\\n}")
    public void newEmptyFunctionToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var f1 = new Function();\n"
            + "log(f1);\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function\\sfoo()\\s{\\n\\s\\sreturn\\s1;\\n}")
    public void functionToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "function foo() {\n"
            + "  return 1;\n"
            + "}\n"
            + "log(foo);\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function\\sfoo(){return\\s1;}",
             "function\\sfoo(\\s)\\s\\s{\\s\\treturn\\s1\\s\\s\\n\\s;\\n\\s\\s\\s\\s;\\s}" })
    public void functionToStringMinimized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  var my = function foo(){return 1;}\n"
            + "  log(my.toString());\n"

            + "  var my = function foo( )  { \treturn 1  \n ;\n"
            + "    ; }\n"
            + "  log(my.toString());\n"
            + "</script></head><body>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Function properties "arguments" and "caller" were wrongly enumerated.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo1 done")
    public void in() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "function foo1() {\n"
            + "  for (var i in foo1) {\n"
            + "    log(i);\n"
            + "  }\n"
            + "  log('foo1 done');\n"
            + "}\n"
            + "function foo0() {\n"
            + "  foo1();\n"
            + "}\n"
            + "foo0();\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Function defined in a scope should not overwrite function in top level scope.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void definitionInScope() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "var $ = function() { return 1; };\n"
            + "var ori = $;\n"
            + "function foo() {\n"
            + "  var $ = function $() { return 2; };\n"
            + "}\n"
            + "foo();\n"
            + "log(ori == $);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "eat", "bananas"})
    public void apply() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var myObject = {'length': 2, '0': 'eat', '1': 'bananas'};\n"
            + "  function test() {\n"
            + "    test2.apply(null, myObject);\n"
            + "  }\n"
            + "\n"
            + "  function test2() {\n"
            + "    log(arguments.length);\n"
            + "    for (var i in arguments) {\n"
            + "      log(arguments[i]);\n"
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
    @Alerts({"t: [object Window]", "0", "t: ", "1", "a0: x",
             "t: ab", "2", "a0: x", "a1: y"})
    public void bind() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "  function bindTest() {\n"
            + "    log('t: ' + this);\n"
            + "    log(arguments.length);\n"
            + "    for (var i in arguments) {\n"
            + "      log('a' + i + ': ' + arguments[i]);\n"
            + "    }\n"
            + "  }\n"

            + "  function test() {\n"
            + "    if (!Function.prototype.bind) { log('bind not supported'); return }\n"

            + "    var foo = bindTest.bind(null);\n"
            + "    foo();\n"

            + "    foo = bindTest.bind('', 'x');\n"
            + "    foo();\n"

            + "    foo = bindTest.bind('ab', 'x', 'y');\n"
            + "    foo();\n"
            + "  }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"t: ab", "1", "a0: x,y"})
    public void bindArrayParam() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "  function bindTest() {\n"
            + "    log('t: ' + this);\n"
            + "    log(arguments.length);\n"
            + "    for (var i in arguments) {\n"
            + "      log('a' + i + ': ' + arguments[i]);\n"
            + "    }\n"
            + "  }\n"

            + "  function test() {\n"
            + "    if (!Function.prototype.bind) { log('bind not supported'); return }\n"

            + "    var foo = bindTest.bind('ab', ['x', 'y']);\n"
            + "    foo();\n"
            + "  }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("my y var")
    public void commaOperator() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var obj = {default: eval};\n"
            + "  (0, obj.default)('var y=\"my y var\"');\n"
            + "  log(y);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("my y var")
    public void commaOperatorFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function setFunction(o) {\n"
            + "  o.default = eval;\n"
            + "}\n"
            + "function test() {\n"
            + "  var obj = {};\n"
            + "  setFunction(obj);\n"
            + "  (0, obj.default)('var y=\"my y var\"');\n"
            + "  log(y);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"my x var", "my y var"})
    public void commaOperatorTwice() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var obj = {default: eval};\n"
            + "  (0, obj.default)('var x=\"my x var\"');\n"
            + "  log(x);\n"
            + "  (0, obj.default)('var y=\"my y var\"');\n"
            + "  log(y);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("my y var")
    public void commaOperatorFunctionTry() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function setFunction(o) {\n"
            + "  o.default = eval;\n"
            + "}\n"
            + "function test() {\n"
            + "  var obj = {};\n"
            + "  setFunction(obj);\n"
            + "  try {\n"
            + "    (0, obj.default)('var y=\"my y var\"');\n"
            + "    log(y);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("my y var")
    public void commaOperatorFunctionCall() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function setFunction(o) {\n"
            + "  o.default = eval;\n"
            + "}\n"
            + "function test() {\n"
            + "  var obj = {};\n"
            + "  setFunction(obj);\n"

            + "  function b() {\n"
            + "    (0, obj.default)('var y=\"my y var\"');\n"
            + "    log(y);\n"
            + "  }\n"

            + "  b();\n"
            + "}\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("my y var")
    public void commaOperatorFunctionAnonymous() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function setFunction(o) {\n"
            + "  o.default = eval;\n"
            + "}\n"
            + "function test() {\n"
            + "  var obj = {};\n"
            + "  setFunction(obj);\n"

            + "  (function b() {\n"
            + "    (0, obj.default)('var y=\"my y var\"');\n"
            + "    log(y);\n"
            + "  })();\n"
            + "}\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a=[object Window]")
    public void callWithNullContext() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function foo() { return this }\n"

            + "  function test() {\n"
            + "    try {\n"
            + "      var a = foo.call(null);\n"
            + "      log('a=' + a);\n"
            + "    } catch(e) { log(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a=[object Window]")
    public void callWithUndefinedContext() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function foo() { return this }\n"

            + "  function test() {\n"
            + "    try {\n"
            + "      var a = foo.call(undefined);\n"
            + "      log('a=' + a);\n"
            + "    } catch(e) { log(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"configurable: true", "enumerable: false", "writable: false"})
    public void functionLength() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var desc = Object.getOwnPropertyDescriptor(alert, 'length');\n"
            + "    if (desc === undefined) { log('no values'); return; }\n"
            + "    log('configurable: ' + desc.configurable);\n"
            + "    log('enumerable: ' + desc.enumerable);\n"
            + "    log('writable: ' + desc.writable);"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number 5", "number 5", "number 5", "number 5", "string a", "string a", "string a",
                "string a", "boolean true", "boolean true", "boolean true", "boolean true",
                "symbol Symbol(s)", "symbol Symbol(s)", "symbol Symbol(s)", "symbol Symbol(s)",
                "bigint 10", "bigint 10", "bigint 10", "bigint 10", "null", "null", "null", "null",
                "undefined undefined", "undefined undefined", "undefined undefined", "undefined undefined",
                "undefined undefined", "undefined undefined", "undefined undefined"})
    public void thisStrict() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function desc(o) {\n"
            + "    if (o === window) return 'window';\n"
            + "    if (o === null) return 'null';\n"
            + "    if (typeof o === 'object') return 'object ' + Object.prototype.toString.call(o);\n"
            + "    return typeof o + ' ' + String(o);\n"
            + "  }\n"
            + "\n"
            + "  var receivers = [5, 'a', true, Symbol('s'), 10n, null, undefined];\n"
            + "\n"
            + "\n"
            + "  function strict() {\n"
            + "    'use strict';\n"
            + "    return this;\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    for (var receiver of receivers) {\n"
            + "      log(desc(strict.call(receiver)));\n"
            + "      log(desc(strict.apply(receiver, [])));\n"
            + "      log(desc(strict.bind(receiver)()));\n"
            + "      log(desc(Reflect.apply(strict, receiver, [])));\n"
            + "    }\n"
            + "    log(desc(strict.call()));\n"
            + "    log(desc(strict.apply()));\n"
            + "    log(desc(strict()));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"object [object Number]", "object [object Number]", "object [object Number]",
                "object [object Number]", "object [object String]", "object [object String]",
                "object [object String]", "object [object String]", "object [object Boolean]",
                "object [object Boolean]", "object [object Boolean]", "object [object Boolean]",
                "object [object Symbol]", "object [object Symbol]", "object [object Symbol]",
                "object [object Symbol]", "object [object BigInt]", "object [object BigInt]",
                "object [object BigInt]", "object [object BigInt]", "window", "window", "window", "window",
                "window", "window", "window", "window", "window", "window"})
    public void thisSloppy() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function desc(o) {\n"
            + "    if (o === window) return 'window';\n"
            + "    if (o === null) return 'null';\n"
            + "    if (typeof o === 'object') return 'object ' + Object.prototype.toString.call(o);\n"
            + "    return typeof o + ' ' + String(o);\n"
            + "  }\n"
            + "\n"
            + "  var receivers = [5, 'a', true, Symbol('s'), 10n, null, undefined];\n"
            + "\n"
            + "\n"
            + "  function sloppy() {\n"
            + "    return this;\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    for (var receiver of receivers) {\n"
            + "      log(desc(sloppy.call(receiver)));\n"
            + "      log(desc(sloppy.apply(receiver, [])));\n"
            + "      log(desc(sloppy.bind(receiver)()));\n"
            + "      log(desc(Reflect.apply(sloppy, receiver, [])));\n"
            + "    }\n"
            + "    log(desc(sloppy.call()));\n"
            + "    log(desc(sloppy()));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number number object", "string string object", "boolean boolean object",
                "symbol symbol object", "bigint bigint object"})
    public void thisMethodOfPrimitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var strict = function() { 'use strict'; return typeof this; };\n"
            + "    var sloppy = function() { return typeof this; };\n"
            + "    for (var type of [Number, String, Boolean, Symbol, BigInt]) {\n"
            + "      type.prototype.strictType = strict;\n"
            + "      type.prototype.sloppyType = sloppy;\n"
            + "    }\n"
            + "\n"
            + "    for (var value of [5, 'a', true, Symbol('s'), 10n]) {\n"
            + "      log(value.strictType() + ' ' + value['strictType']() + ' ' + value.sloppyType());\n"
            + "    }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"number", "number", "null", "undefined", "object", "number", "number", "undefined"})
    public void thisArrowEvalSuper() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(typeof (function() { 'use strict'; return (() => this)(); }).call(5));\n"
            + "    log(typeof (function() { 'use strict'; return eval('this'); }).call(5));\n"
            + "    log((function() { 'use strict'; return eval('this'); }).call(null));\n"
            + "    log((function() { 'use strict'; return eval('this'); }).call(undefined));\n"
            + "    log(typeof (function() { return eval('this'); }).call(5));\n"
            + "\n"
            + "    var o = {\n"
            + "      __proto__: { m() { 'use strict'; return typeof this; } },\n"
            + "      m() { 'use strict'; return super.m(); }\n"
            + "    };\n"
            + "    log(o.m.call(5));\n"
            + "\n"
            + "    new Proxy(function() { }, { apply(target, thisArg) { log(typeof thisArg); } }).call(5);\n"
            + "    'a'.replace('a', function() { 'use strict'; log(this); });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Null", "Undefined", "TypeError", "TypeError", "TypeError", "TypeError",
                "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError",
                "TypeError"})
    public void builtInsCalledForNullAndUndefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(Object.prototype.toString.call(null).slice(8, -1));\n"
            + "    log(Object.prototype.toString.call(undefined).slice(8, -1));\n"
            + "\n"
            + "    var functions = [Object.prototype.valueOf, Object.prototype.hasOwnProperty];\n"
            + "    functions.push(Array.prototype.slice, Array.prototype.push);\n"
            + "    functions.push(String.prototype.trim, String.prototype.indexOf);\n"
            + "    for (var f of functions) {\n"
            + "      for (var receiver of [null, undefined]) {\n"
            + "        try {\n"
            + "          f.call(receiver, 'a');\n"
            + "          log('no error');\n"
            + "        } catch(e) { log(e.name); }\n"
            + "      }\n"
            + "    }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
