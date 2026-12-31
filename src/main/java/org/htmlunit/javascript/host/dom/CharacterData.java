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

import java.util.function.BiFunction;

import org.htmlunit.SgmlPage;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomCharacterData;
import org.htmlunit.html.DomElement;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.Element;

/**
 * A JavaScript object for {@code CharacterData}.
 *
 * @author David K. Taylor
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/CharacterData">MDN Documentation</a>
 */
@JsxClass
public class CharacterData extends Node {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the data.
     *
     * @return the data
     */
    @JsxGetter
    public String getData() {
        final String data = getDomCharacterDataOrDie().getData();
        return data == null ? "" : data;
    }

    /**
     * Sets the data.
     *
     * @param newValue the new data, {@code null} is converted to an empty string
     */
    @JsxSetter
    public void setData(final Object newValue) {
        getDomCharacterDataOrDie().setData(newValue == null ? "" : JavaScriptEngine.toString(newValue));
    }

    /**
     * Returns the number of characters.
     *
     * @return the number of characters
     */
    @JsxGetter
    public int getLength() {
        return getDomCharacterDataOrDie().getLength();
    }

    /**
     * Appends the given data.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments (the data)
     * @param function the function
     * @see <a href="https://dom.spec.whatwg.org/#dom-characterdata-appenddata">DOM Standard - appendData()</a>
     */
    @JsxFunction
    public static void appendData(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        final CharacterData node = getThis(thisObj, args, 1, "appendData");
        node.setData(node.getData() + JavaScriptEngine.toString(args[0]));
    }

    /**
     * Deletes characters.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments (the offset and the number of characters to delete)
     * @param function the function
     * @see <a href="https://dom.spec.whatwg.org/#dom-characterdata-deletedata">DOM Standard - deleteData()</a>
     */
    @JsxFunction(length = 2)
    public static void deleteData(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        final CharacterData node = getThis(thisObj, args, 2, "deleteData");
        node.replaceDataImpl(args[0], args[1], "", "deleteData");
    }

    /**
     * Inserts the given data.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments (the offset and the data)
     * @param function the function
     * @see <a href="https://dom.spec.whatwg.org/#dom-characterdata-insertdata">DOM Standard - insertData()</a>
     */
    @JsxFunction(length = 2)
    public static void insertData(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        final CharacterData node = getThis(thisObj, args, 2, "insertData");
        node.replaceDataImpl(args[0], 0, JavaScriptEngine.toString(args[1]), "insertData");
    }

    /**
     * Replaces characters.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments (the offset, the number of characters to replace, and the data)
     * @param function the function
     * @see <a href="https://dom.spec.whatwg.org/#dom-characterdata-replacedata">DOM Standard - replaceData()</a>
     */
    @JsxFunction(length = 3)
    public static void replaceData(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        final CharacterData node = getThis(thisObj, args, 3, "replaceData");
        node.replaceDataImpl(args[0], args[1], JavaScriptEngine.toString(args[2]), "replaceData");
    }

    /**
     * Returns a part of the data.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments (the offset and the number of characters)
     * @param function the function
     * @return the selected part of the data
     * @see <a href="https://dom.spec.whatwg.org/#dom-characterdata-substringdata">DOM Standard - substringData()</a>
     */
    @JsxFunction(length = 2)
    public static String substringData(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        final CharacterData node = getThis(thisObj, args, 2, "substringData");
        final String data = node.getData();
        final int offset = node.toOffset(args[0], "substringData");
        return data.substring(offset, node.toEnd(offset, args[1]));
    }

    /**
     * Replaces characters.
     *
     * @param offsetArg the offset
     * @param countArg the number of characters to replace
     * @param newData the data to insert
     * @param functionName the name of the called function
     */
    private void replaceDataImpl(final Object offsetArg, final Object countArg, final String newData,
            final String functionName) {
        final String data = getData();
        final int offset = toOffset(offsetArg, functionName);
        final int end = toEnd(offset, countArg);
        setData(data.substring(0, offset) + newData + data.substring(end));
    }

    /**
     * Returns the node the function was called for; throws a {@code TypeError} if this is not possible or if there
     * are not enough arguments.
     *
     * @param thisObj the scriptable
     * @param args the arguments
     * @param required the number of required arguments
     * @param functionName the name of the called function
     * @return the node
     */
    static CharacterData getThis(final Scriptable thisObj, final Object[] args, final int required,
            final String functionName) {
        if (!(thisObj instanceof CharacterData node)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }
        if (args.length < required) {
            throw JavaScriptEngine.typeError("Failed to execute '" + functionName + "' on '" + node.getClassName()
                    + "': " + required + (required == 1 ? " argument" : " arguments") + " required, but only "
                    + args.length + " present.");
        }
        return node;
    }

    /**
     * Converts the argument to an offset; throws an {@code IndexSizeError} if this is greater than the length.
     *
     * @param offsetArg the argument
     * @param functionName the name of the called function
     * @return the offset
     */
    int toOffset(final Object offsetArg, final String functionName) {
        // unsigned long, a negative number is a very large one
        final long offset = JavaScriptEngine.toUint32(offsetArg);
        final int length = getLength();
        if (offset > length) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "Failed to execute '" + functionName + "' on '" + getClassName() + "': The offset " + offset
                        + " is greater than the node's length (" + length + ").",
                    DOMException.INDEX_SIZE_ERR);
        }
        return (int) offset;
    }

    private int toEnd(final int offset, final Object countArg) {
        return (int) Math.min(offset + JavaScriptEngine.toUint32(countArg), getLength());
    }

    /**
     * Returns the DomCharacterData node.
     *
     * @return the node
     */
    private DomCharacterData getDomCharacterDataOrDie() {
        return (DomCharacterData) super.getDomNodeOrDie();
    }

    /**
     * Sets the node of an object created by the constructor.
     *
     * @param factory the factory for the node
     * @param data the first argument of the constructor
     */
    void initNode(final BiFunction<SgmlPage, String, DomCharacterData> factory, final Object data) {
        final String text = JavaScriptEngine.isUndefined(data) ? "" : JavaScriptEngine.toString(data);
        final SgmlPage page = (SgmlPage) getWindow().getWebWindow().getEnclosedPage();
        final DomCharacterData node = factory.apply(page, text);
        node.setScriptableObject(this);
        setDomNode(node);
    }

    /**
     * Returns the next element sibling.
     * @return the next element sibling
     */
    @JsxGetter
    public Element getNextElementSibling() {
        final DomElement child = getDomNodeOrDie().getNextElementSibling();
        if (child != null) {
            return child.getScriptableObject();
        }
        return null;
    }

    /**
     * Returns the previous element sibling.
     * @return the previous element sibling
     */
    @JsxGetter
    public Element getPreviousElementSibling() {
        final DomElement child = getDomNodeOrDie().getPreviousElementSibling();
        if (child != null) {
            return child.getScriptableObject();
        }
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxFunction
    public void remove() {
        super.remove();
    }

    /**
     * Inserts a set of Node or DOMString objects in the children list of this ChildNode's parent,
     * just before this ChildNode.
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     */
    @JsxFunction(length = 0)
    public static void before(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args,  final Function function) {
        beforeImpl(thisObj, args);
    }

    /**
     * Inserts a set of Node or DOMString objects in the children list of this ChildNode's parent,
     * just after this ChildNode.
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     */
    @JsxFunction(length = 0)
    public static void after(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        afterImpl(thisObj, args);
    }

    /**
     * Replaces the node with a set of Node or DOMString objects.
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     */
    @JsxFunction(length = 0)
    public static void replaceWith(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        replaceWithImpl(thisObj, args);
    }
}
