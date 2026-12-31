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

import static org.htmlunit.BrowserVersionFeatures.JS_DOCUMENT_EVALUATE_RECREATES_RESULT;

import java.util.List;

import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.html.DomDocumentFragment;
import org.htmlunit.html.DomDocumentType;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.xpath.XPathAdapter;
import org.htmlunit.html.xpath.XPathHelper;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;

/**
 * A JavaScript object for {@code XPathExpression}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
@JsxClass
public class XPathExpression extends HtmlUnitScriptable {

    private final String expression_;
    private final ScriptPrefixResolver resolver_;
    private boolean caseSensitive_;
    private XPathAdapter xpath_;

    /**
     * Default constructor.
     */
    public XPathExpression() {
        super();
        expression_ = null;
        resolver_ = null;
    }

    /**
     * Creates an instance for the given expression.
     *
     * @param expression the XPath expression
     * @param resolver the resolver for the prefixes of the expression
     */
    private XPathExpression(final String expression, final ScriptPrefixResolver resolver) {
        super();
        expression_ = expression;
        resolver_ = resolver;
    }

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Compiles the given expression.
     *
     * @param creator the document or the evaluator creating the expression
     * @param expression the XPath expression
     * @param resolver the {@code XPathNSResolver} provided by the script
     * @param caseSensitive whether the names are case-sensitive
     * @return the compiled expression
     * @see <a href="https://dom.spec.whatwg.org/#dom-xpathevaluatorbase-createexpression">DOM Standard -
     *        createExpression()</a>
     */
    static XPathExpression create(final HtmlUnitScriptable creator, final String expression, final Object resolver,
            final boolean caseSensitive) {
        final Scriptable nsResolver;
        if (resolver == null || JavaScriptEngine.isUndefined(resolver)) {
            nsResolver = null;
        }
        else if (resolver instanceof ScriptableObject scriptable) {
            nsResolver = scriptable;
        }
        else {
            throw JavaScriptEngine.typeError("The namespace resolver has to be a node, a function, or an object.");
        }

        final XPathExpression xPathExpression = creator.initHostObject(new XPathExpression(expression,
                new ScriptPrefixResolver(nsResolver, creator.getParentScope())));
        xPathExpression.compile(caseSensitive);
        return xPathExpression;
    }

    /**
     * Compiles the expression.
     *
     * @param caseSensitive whether the names are case-sensitive
     */
    private void compile(final boolean caseSensitive) {
        try {
            xpath_ = new XPathAdapter(expression_, resolver_, caseSensitive);
            caseSensitive_ = caseSensitive;
        }
        catch (final Exception e) {
            if (resolver_.hasUnresolvedPrefix()) {
                throw JavaScriptEngine.asJavaScriptException(this,
                        "The string '" + expression_ + "' contains unresolvable namespaces.",
                        DOMException.NAMESPACE_ERR, e);
            }
            throw invalidExpression(e);
        }
    }

    /**
     * Creates the exception for an invalid expression.
     *
     * @param cause the reason
     * @return the exception
     */
    private RuntimeException invalidExpression(final Exception cause) {
        return JavaScriptEngine.asJavaScriptException(this,
                "The string '" + expression_ + "' is not a valid XPath expression (" + cause.getMessage() + ").",
                DOMException.SYNTAX_ERR, cause);
    }

    /**
     * Executes an XPath expression on the given node or document and returns an XPathResult.
     *
     * @param contextNode the node to start from
     * @param type the requested type of the result (optional), the default is
     *        {@link XPathResult#ANY_TYPE}
     * @param result an existing result (optional), only reused by some browsers
     * @return the result of the evaluation of the XPath expression
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/XPathExpression/evaluate">MDN Documentation</a>
     */
    @JsxFunction(length = 1)
    public XPathResult evaluate(final Object contextNode, final int type, final Object result) {
        final DomNode node = checkArguments(contextNode, result);
        if (node instanceof DomDocumentFragment || node instanceof DomDocumentType) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "The node provided is '" + node.getNodeName() + "', which is not a valid context node type.",
                    DOMException.NOT_SUPPORTED_ERR);
        }

        final boolean caseSensitive = node.getPage().hasCaseSensitiveTagNames();
        if (caseSensitive != caseSensitive_) {
            compile(caseSensitive);
        }

        final List<?> found;
        try {
            found = XPathHelper.getByXPath(node, xpath_, resolver_);
        }
        catch (final Exception e) {
            throw invalidExpression(e);
        }

        final XPathResult xPathResult;
        if (result instanceof XPathResult existing
                && !getBrowserVersion().hasFeature(JS_DOCUMENT_EVALUATE_RECREATES_RESULT)) {
            xPathResult = existing;
        }
        else {
            xPathResult = initHostObject(new XPathResult());
        }
        // unsigned short
        xPathResult.init(found, type & 0xFFFF);
        return xPathResult;
    }

    /**
     * Checks the types of the arguments of the {@code evaluate()} functions.
     *
     * @param contextNode the context node
     * @param result the result to be reused
     * @return the context node
     */
    static DomNode checkArguments(final Object contextNode, final Object result) {
        if (!(contextNode instanceof Node node)) {
            throw JavaScriptEngine.typeError("The context node has to be a Node.");
        }
        if (result != null && !JavaScriptEngine.isUndefined(result) && !(result instanceof ScriptableObject)) {
            throw JavaScriptEngine.typeError("The result has to be an XPathResult or null.");
        }
        return node.getDomNodeOrDie();
    }
}
