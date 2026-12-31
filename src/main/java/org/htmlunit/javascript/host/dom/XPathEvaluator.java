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

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomNode;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;

/**
 * A JavaScript object for {@code XPathEvaluator}.
 *
 * @author Marc Guillemot
 * @author Chuck Dumont
 * @author Ronald Brill
 */
@JsxClass
public class XPathEvaluator extends HtmlUnitScriptable {

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        // nothing to do
    }

    /**
     * Returns the given node; a node can be used directly as namespace resolver.
     *
     * @param nodeResolver the node to be used as a context for namespace resolution
     * @return the given node
     * @see <a href="https://dom.spec.whatwg.org/#dom-xpathevaluatorbase-creatensresolver">DOM Standard -
     *        createNSResolver()</a>
     */
    @JsxFunction
    public Node createNSResolver(final Object nodeResolver) {
        if (nodeResolver instanceof Node node) {
            return node;
        }
        throw JavaScriptEngine.typeError("createNSResolver: The argument has to be a Node.");
    }

    /**
     * Evaluates an XPath expression string and returns a result of the specified type if possible.
     *
     * @param expression the XPath expression string to be parsed and evaluated
     * @param contextNode the context node for the evaluation of this XPath expression
     * @param resolver the resolver permits translation of all prefixes, including the XML namespace prefix,
     *        within the XPath expression into appropriate namespace URIs; this is a node, a function, or an
     *        object with the function {@code lookupNamespaceURI}
     * @param type If a specific type is specified, then the result will be returned as the corresponding type
     * @param result the result object which may be reused and returned by this method
     * @return the result of the evaluation of the XPath expression
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/XPathEvaluator/evaluate">MDN Documentation</a>
     */
    @JsxFunction(length = 2)
    public XPathResult evaluate(final String expression, final Object contextNode,
            final Object resolver, final int type, final Object result) {
        final DomNode node = XPathExpression.checkArguments(contextNode, result);
        return XPathExpression.create(this, expression, resolver, node.getPage().hasCaseSensitiveTagNames())
                .evaluate(contextNode, type, result);
    }

    /**
     * Compiles an XPathExpression which can then be used for (repeated) evaluations of the XPath expression.
     *
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments; the expression and the optional namespace resolver
     * @param function the function
     * @return a XPathExpression representing the compiled form of the XPath expression
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/XPathEvaluator/createExpression">MDN Documentation</a>
     */
    @JsxFunction
    public static XPathExpression createExpression(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (args.length < 1) {
            throw JavaScriptEngine.typeError("createExpression: At least 1 argument required, but only 0 passed.");
        }

        final XPathEvaluator evaluator = JavaScriptEngine.checkThis(thisObj, XPathEvaluator.class);
        final DomNode document = evaluator.getWindow().getDocument().getDomNodeOrDie();
        return XPathExpression.create(evaluator, JavaScriptEngine.toString(args[0]),
                args.length > 1 ? args[1] : null, document.getPage().hasCaseSensitiveTagNames());
    }
}
