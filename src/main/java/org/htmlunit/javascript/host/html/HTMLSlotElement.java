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
package org.htmlunit.javascript.host.html;

import java.util.ArrayList;
import java.util.List;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomText;
import org.htmlunit.html.HtmlSlot;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.Node;

/**
 * A JavaScript object for {@code HTMLSlotElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLSlotElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlSlot.class)
public class HTMLSlotElement extends HTMLElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public HtmlSlot getDomNodeOrDie() {
        return (HtmlSlot) super.getDomNodeOrDie();
    }

    /**
     * Returns the value of the {@code name} attribute.
     * @return the value of the {@code name} attribute
     */
    @JsxGetter
    @Override
    public String getName() {
        return getDomNodeOrDie().getSlotName();
    }

    /**
     * Sets the value of the {@code name} attribute.
     * @param name the new value
     */
    @JsxSetter
    @Override
    public void setName(final String name) {
        getDomNodeOrDie().setAttribute("name", name);
    }

    /**
     * Returns the assigned nodes.
     *
     * @param options the options (flatten)
     * @return the assigned nodes
     */
    @JsxFunction
    public Scriptable assignedNodes(final Object options) {
        return toArray(getAssignedNodes(options, false));
    }

    /**
     * Returns the assigned elements.
     *
     * @param options the options (flatten)
     * @return the assigned elements
     */
    @JsxFunction
    public Scriptable assignedElements(final Object options) {
        return toArray(getAssignedNodes(options, true));
    }

    private List<DomNode> getAssignedNodes(final Object options, final boolean elementsOnly) {
        boolean flatten = false;
        if (options instanceof Scriptable scriptable) {
            final Object value = ScriptableObject.getProperty(scriptable, "flatten");
            flatten = value != Scriptable.NOT_FOUND && JavaScriptEngine.toBoolean(value);
        }

        final HtmlSlot slot = getDomNodeOrDie();
        final List<DomNode> nodes = flatten ? slot.getFlattenedAssignedNodes() : slot.getAssignedNodes();
        if (!elementsOnly) {
            return nodes;
        }

        final List<DomNode> elements = new ArrayList<>();
        for (final DomNode node : nodes) {
            if (node instanceof DomElement) {
                elements.add(node);
            }
        }
        return elements;
    }

    private Scriptable toArray(final List<DomNode> nodes) {
        final List<Object> result = new ArrayList<>();
        for (final DomNode node : nodes) {
            result.add(node.getScriptableObject());
        }
        return JavaScriptEngine.newArray(getParentScope(), result.toArray());
    }

    /**
     * Sets the manually assigned nodes.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the nodes (elements or texts)
     * @param function the function
     */
    @JsxFunction
    public static void assign(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof HTMLSlotElement slotElement)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }

        final List<DomNode> nodes = new ArrayList<>();
        for (final Object arg : args) {
            if (arg instanceof Node node) {
                final DomNode domNode = node.getDomNodeOrDie();
                if (domNode instanceof DomElement || domNode instanceof DomText) {
                    nodes.add(domNode);
                    continue;
                }
            }
            throw JavaScriptEngine.typeError("Failed to execute 'assign' on 'HTMLSlotElement': "
                    + "The provided value is not of type '(Element or Text)'.");
        }
        slotElement.getDomNodeOrDie().assign(nodes);
    }
}
