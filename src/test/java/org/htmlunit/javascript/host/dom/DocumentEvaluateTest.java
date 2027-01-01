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
 * Tests for the XPath functions {@code evaluate()}, {@code createExpression()}, and {@code createNSResolver()}
 * of {@link Document} and {@link XPathEvaluator}.
 *
 * @author Ronald Brill
 */
public class DocumentEvaluateTest extends WebDriverTestCase {

    /**
     * The string value of an element is the text of all children, not normalized.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[\\s\\sa\\s\\shid\\n\\sc]")
    public void stringValueElement() throws Exception {
        test("<div>  a  <b style='display: none'>hid</b>\n c<!-- d --></div>",
            "log('[' + document.evaluate('//div', document, null, 2).stringValue + ']');");
    }

    /**
     * The string value of other nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[\\sx\\s\\sy\\s]", "[\\s\\sa\\s]", "[\\sb\\s\\sc\\s]", "[]"})
    public void stringValueNodes() throws Exception {
        test("<div title=' x  y '>  a <!-- b  c --></div>",
            "['//div/@title', '//div/text()', '//div/comment()', '//nope'].forEach(x =>",
            "    log('[' + document.evaluate(x, document, null, 2).stringValue + ']'));");
    }

    /**
     * The string value of a document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[\\sab\\s\\sc]")
    public void stringValueDocument() throws Exception {
        test("",
            "var doc = new DOMParser().parseFromString('<r> a<!-- x --><b>b  </b><![CDATA[c]]></r>', 'text/xml');",
            "log('[' + doc.evaluate('/', doc, null, 2).stringValue + ']');");
    }

    /**
     * Numbers and booleans are converted into a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1.5", "-3", "0", "NaN", "Infinity", "-Infinity", "true", "false"})
    public void stringValueConversion() throws Exception {
        test("",
            "['1.0', '1.50', '-3', '-0', '0 div 0', '1 div 0', '-1 div 0', 'true()', '1 = 2'].forEach(x =>",
            "    log(document.evaluate(x, document, null, 2).stringValue));");
    }

    /**
     * Strings and booleans are converted into a number like the function number() does it.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"7", "-0.5", "5", "NaN", "NaN", "NaN", "NaN", "NaN", "NaN", "1", "0"})
    public void numberValueConversion() throws Exception {
        test("",
            "['\" 7 \"', '\"-.5\"', '\"5.\"', '\"\"', '\"+5\"', '\"1e3\"',",
            "    '\"1d\"', '\"Infinity\"', '\"7 8\"', 'true()', 'false()'].forEach(x =>",
            "    log(document.evaluate(x, document, null, 1).numberValue));");
    }

    /**
     * The number of a node set is the number of the first node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"12.5", "NaN", "NaN"})
    public void numberValueNodes() throws Exception {
        test("<p> 12.50 </p><p>1e3</p>",
            "['//p', '//p[2]', '//nope'].forEach(x =>",
            "    log(document.evaluate(x, document, null, 1).numberValue));");
    }

    /**
     * Everything is converted into a boolean like the function boolean() does it.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "true", "true", "false", "true", "true", "true", "false"})
    public void booleanValueConversion() throws Exception {
        test("<p></p>",
            "['0', '0 div 0', '-1', '1 div 0', '\"\"', '\" \"', '\"false\"', '//p', '//nope'].forEach(x =>",
            "    log(document.evaluate(x, document, null, 3).booleanValue));");
    }

    /**
     * The value is converted by evaluate().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "a"})
    public void valueNotLive() throws Exception {
        test("<p>a</p>",
            "var result = document.evaluate('//p', document, null, 2);",
            "log(result.stringValue);",
            "document.querySelector('p').textContent = 'b';",
            "log(result.stringValue);");
    }

    /**
     * The result type depends on the expression.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "4", "1", "2", "3"})
    public void anyType() throws Exception {
        test("<p></p>",
            "['//p', '//nope', '1', '\"1\"', '1 = 1'].forEach(x => log(document.evaluate(x, document).resultType));");
    }

    /**
     * A value can not be converted into a node set.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void wrongTypeForValue() throws Exception {
        test("",
            "[4, 5, 6, 7, 8, 9].forEach(t => error(() => document.evaluate('1', document, null, t)));");
    }

    /**
     * The properties not supported by the type throw a TypeError.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void wrongPropertyIterator() throws Exception {
        test("<p></p>",
            "var result = document.evaluate('//p', document, null, 4);",
            "error(() => result.numberValue);",
            "error(() => result.stringValue);",
            "error(() => result.booleanValue);",
            "error(() => result.singleNodeValue);",
            "error(() => result.snapshotLength);",
            "error(() => result.snapshotItem(0));");
    }

    /**
     * The properties not supported by the type throw a TypeError.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void wrongPropertyNumber() throws Exception {
        test("",
            "var result = document.evaluate('1', document);",
            "error(() => result.stringValue);",
            "error(() => result.booleanValue);",
            "error(() => result.singleNodeValue);",
            "error(() => result.snapshotLength);",
            "error(() => result.iterateNext());");
    }

    /**
     * An invalid expression throws a SyntaxError.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException",
             "SyntaxError/DOMException", "SyntaxError/DOMException", "SyntaxError/DOMException"})
    public void invalidExpression() throws Exception {
        test("",
            "['', '@@', '//p[', 'foo()', '1 +', '\"abc'].forEach(x => error(() => document.evaluate(x, document)));");
    }

    /**
     * A prefix without namespace throws a NamespaceError.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"NamespaceError/DOMException", "NamespaceError/DOMException",
             "NamespaceError/DOMException"})
    public void unknownPrefix() throws Exception {
        test("",
            "['foo:bar', '//foo:bar', '//@foo:bar'].forEach(x => error(() => document.evaluate(x, document)));");
    }

    /**
     * The context has to be a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void invalidContextNode() throws Exception {
        test("",
            "error(() => document.evaluate());",
            "error(() => document.evaluate('//p'));",
            "error(() => document.evaluate('//p', null));",
            "error(() => document.evaluate('//p', 'x'));",
            "error(() => document.evaluate('//p', {}));",
            "error(() => document.evaluate('//p', [document]));");
    }

    /**
     * Some nodes are not supported as context.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"NotSupportedError/DOMException", "NotSupportedError/DOMException"})
    public void unsupportedContextNode() throws Exception {
        test("",
            "error(() => document.evaluate('//p', document.createDocumentFragment()));",
            "error(() => document.evaluate('//p', document.doctype));");
    }

    /**
     * Attributes, text nodes, and comments are supported as context.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"DIV", "P", "[\\sx\\s\\sy\\s]"})
    public void contextNodes() throws Exception {
        test("<div title='a'></div><p>b</p>",
            "var attribute = document.querySelector('div').getAttributeNode('title');",
            "[attribute, document.querySelector('p').firstChild].forEach(n =>",
            "    log(document.evaluate('..', n, null, 9).singleNodeValue.nodeName));",
            "log('[' + document.evaluate('string(.)', document.createComment(' x  y '), null, 2).stringValue + ']');");
    }

    /**
     * The last argument has to be an object or null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "4", "4"})
    public void invalidResult() throws Exception {
        test("",
            "error(() => document.evaluate('//p', document, null, 0, 5));",
            "error(() => document.evaluate('//p', document, null, 0, 'x'));",
            "log(document.evaluate('//p', document, null, 0, {}).resultType);",
            "log(document.evaluate('//p', document, null, 0, undefined).resultType);");
    }

    /**
     * Only Firefox uses the result object again.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"false", "7", "1", "false", "false"},
            FF = {"true", "1", "1", "true", "true"},
            FF_ESR = {"true", "1", "1", "true", "true"})
    public void reuseResult() throws Exception {
        test("",
            "var result = document.evaluate('//p', document, null, 7);",
            "var other = document.evaluate('1', document, null, 1, result);",
            "log(other === result);",
            "log(result.resultType);",
            "log(other.resultType);",
            "log(new XPathEvaluator().evaluate('1', document, null, 1, result) === result);",
            "log(document.createExpression('1').evaluate(document, 1, result) === result);");
    }

    /**
     * The resolver is a function.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b", "1"})
    public void resolverFunction() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "log(xml.evaluate('//b:x', xml, p => { log(p); return 'urn:a'; }, 2).stringValue);");
    }

    /**
     * The resolver is a bound function.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void resolverBoundFunction() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "var map = new Map([['b', 'urn:a']]);",
            "log(xml.evaluate('//b:x', xml, map.get.bind(map), 2).stringValue);");
    }

    /**
     * The resolver is an object with the function lookupNamespaceURI().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b,true", "1"})
    public void resolverObject() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "var resolver = { lookupNamespaceURI(p) { log(p + ',' + (this === resolver)); return 'urn:a'; } };",
            "log(xml.evaluate('//b:x', xml, resolver, 2).stringValue);");
    }

    /**
     * A function is called directly, the property lookupNamespaceURI is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void resolverFunctionWithProperty() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "var resolver = p => 'urn:a';",
            "resolver.lookupNamespaceURI = p => 'urn:b';",
            "log(xml.evaluate('//b:x', xml, resolver, 2).stringValue);");
    }

    /**
     * The resolver is a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "1"})
    public void resolverNode() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "log(xml.evaluate('//a:x', xml, xml.documentElement, 2).stringValue);",
            "log(xml.evaluate('//a:x', xml, xml, 2).stringValue);",
            "log(xml.evaluate('//a:x', xml, xml.createNSResolver(xml.documentElement), 2).stringValue);");
    }

    /**
     * The object has no function lookupNamespaceURI().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"NamespaceError/DOMException", "NamespaceError/DOMException", "4"})
    public void resolverObjectWithoutFunction() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "error(() => xml.evaluate('//b:x', xml, {}, 2).stringValue);",
            "error(() => xml.evaluate('//b:x', xml, { lookupNamespaceURI: 'urn:a' }, 2).stringValue);",
            "log(xml.evaluate('//x', xml, {}).resultType);");
    }

    /**
     * The resolver is not an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError"})
    public void resolverNoObject() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "error(() => xml.evaluate('//b:x', xml, 'urn:a', 2).stringValue);",
            "error(() => xml.evaluate('//b:x', xml, 5, 2).stringValue);",
            "error(() => xml.evaluate('//b:x', xml, true, 2).stringValue);");
    }

    /**
     * The resolver does not know the prefix.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"NamespaceError/DOMException", "NamespaceError/DOMException",
             "NamespaceError/DOMException"})
    public void resolverUnknown() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "error(() => xml.evaluate('//b:x', xml, null, 2).stringValue);",
            "error(() => xml.evaluate('//b:x', xml, p => null, 2).stringValue);",
            "error(() => xml.evaluate('//b:x', xml, p => undefined, 2).stringValue);");
    }

    /**
     * An exception of the resolver is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"NamespaceError/DOMException", "NamespaceError/DOMException"})
    public void resolverThrows() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "error(() => xml.evaluate('//b:x', xml, p => { throw new RangeError('x'); }, 2).stringValue);",
            "error(() => xml.evaluate('//b:x', xml, { lookupNamespaceURI() { throw 'x'; } }, 2).stringValue);");
    }

    /**
     * An expression can be used many times.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object\\sXPathExpression]", "2", "1"})
    public void createExpression() throws Exception {
        test("<p></p><div><p></p></div>",
            "var expression = document.createExpression('.//p');",
            "log(expression);",
            "log(expression.evaluate(document, 7).snapshotLength);",
            "log(expression.evaluate(document.querySelector('div'), 7).snapshotLength);");
    }

    /**
     * The resolver is only used by createExpression().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"b", "created", "1", "1"})
    public void createExpressionResolver() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<a:r xmlns:a=\"urn:a\"><a:x>1</a:x></a:r>', 'text/xml');",
            "var expression = xml.createExpression('//b:x', p => { log(p); return 'urn:a'; });",
            "log('created');",
            "log(expression.evaluate(xml, 2).stringValue);",
            "log(expression.evaluate(xml, 2).stringValue);");
    }

    /**
     * An expression can be used for another document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "0"})
    public void createExpressionOtherDocument() throws Exception {
        test("",
            "var xml = new DOMParser().parseFromString('<r><Abc/></r>', 'text/xml');",
            "var evaluator = new XPathEvaluator();",
            "log(evaluator.createExpression('//Abc').evaluate(xml, 7).snapshotLength);",
            "log(evaluator.createExpression('//ABC').evaluate(xml, 7).snapshotLength);");
    }

    /**
     * An invalid expression throws an exception.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "NamespaceError/DOMException", "TypeError",
             "SyntaxError/DOMException", "NamespaceError/DOMException", "TypeError"})
    public void createExpressionInvalid() throws Exception {
        test("",
            "error(() => document.createExpression('@@'));",
            "error(() => document.createExpression('//foo:bar'));",
            "error(() => document.createExpression());",
            "error(() => new XPathEvaluator().createExpression('@@'));",
            "error(() => new XPathEvaluator().createExpression('//foo:bar'));",
            "error(() => new XPathEvaluator().createExpression());");
    }

    /**
     * Invalid arguments of XPathExpression.evaluate().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError"})
    public void expressionEvaluateInvalid() throws Exception {
        test("",
            "var expression = document.createExpression('1');",
            "error(() => expression.evaluate());",
            "error(() => expression.evaluate(null));",
            "error(() => expression.evaluate(document, 7));");
    }

    /**
     * Invalid arguments of XPathEvaluator.evaluate().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "NamespaceError/DOMException", "TypeError", "TypeError"})
    public void evaluatorInvalid() throws Exception {
        test("",
            "var evaluator = new XPathEvaluator();",
            "error(() => evaluator.evaluate('@@', document));",
            "error(() => evaluator.evaluate('//foo:bar', document));",
            "error(() => evaluator.evaluate('//p', null));",
            "error(() => evaluator.evaluate('1', document, null, 7));");
    }

    /**
     * The node itself is returned.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "TypeError", "TypeError"})
    public void createNSResolver() throws Exception {
        test("",
            "log(document.createNSResolver(document.body) === document.body);",
            "log(new XPathEvaluator().createNSResolver(document) === document);",
            "error(() => document.createNSResolver(null));",
            "error(() => document.createNSResolver({}));");
    }

    private void test(final String body, final String... lines) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + String.join("\n", lines) + "\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>" + body + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
