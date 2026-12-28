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

import static org.htmlunit.BrowserVersionFeatures.JS_HTMLOPTIONSCOLLECTION_NAMED_PROPERTIES_ENUMERABLE;
import static org.htmlunit.BrowserVersionFeatures.JS_NAMED_PROPERTIES_OWN_PROPERTY_NAMES_INCLUDE_HIDDEN;
import static org.htmlunit.html.DomElement.isAttributeDefined;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.htmlunit.SgmlPage;
import org.htmlunit.WebAssert;
import org.htmlunit.corejs.javascript.CompoundOperationMap;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.ElementFactory;
import org.htmlunit.html.HtmlOption;
import org.htmlunit.html.HtmlSelect;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.configuration.JsxSymbol;
import org.htmlunit.javascript.host.dom.DOMException;

/**
 * This is the array returned by the "options" property of Select.
 *
 * @author David K. Taylor
 * @author Christian Sell
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Bruce Faulkner
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLOptionsCollection">MDN Documentation</a>
 */
@JsxClass
public class HTMLOptionsCollection extends HtmlUnitScriptable {

    private HtmlSelect htmlSelect_;

    /**
     * Creates an instance.
     */
    public HTMLOptionsCollection() {
        super();
    }

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Creates an instance.
     * @param parentScope parent scope
     */
    public HTMLOptionsCollection(final VarScope parentScope) {
        super();
        setParentScope(parentScope);
        setPrototype(getPrototype(getClass()));
    }

    /**
     * Initializes this object.
     * @param select the HtmlSelect that this object will retrieve elements from
     */
    public void initialize(final HtmlSelect select) {
        WebAssert.notNull("select", select);
        htmlSelect_ = select;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected int getIndexedPropertyCount() {
        if (htmlSelect_ == null) {
            return 0;
        }
        return getLength();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isIndexedPropertyWritable() {
        return true;
    }

    /**
     * Overridden to support the named properties (the ids and names of the options).
     * {@inheritDoc}
     */
    @Override
    public Object get(final String name, final Scriptable start) {
        final Object response = super.get(name, start);
        if (response != NOT_FOUND) {
            return response;
        }

        final HtmlOption option = getNamedOption(name);
        if (option != null) {
            return getScriptableFor(option);
        }
        return NOT_FOUND;
    }

    /**
     * Overridden to support the named properties (the ids and names of the options).
     * {@inheritDoc}
     */
    @Override
    public boolean has(final String name, final Scriptable start) {
        return super.has(name, start) || getNamedOption(name) != null;
    }

    /**
     * Overridden to list the named properties (the ids and names of the options)
     * after the indexed properties.
     * {@inheritDoc}
     */
    @Override
    protected Object[] getIds(final CompoundOperationMap<Scriptable> map,
            final boolean getNonEnumerable, final boolean getSymbols) {
        final Object[] ids = super.getIds(map, getNonEnumerable, getSymbols);
        if (htmlSelect_ == null
                || !(getNonEnumerable
                        || getBrowserVersion().hasFeature(JS_HTMLOPTIONSCOLLECTION_NAMED_PROPERTIES_ENUMERABLE))) {
            return ids;
        }

        // Object.getOwnPropertyNames() (but not Object.keys()) may list the hidden names also
        final boolean includeHidden = getNonEnumerable
                && getBrowserVersion().hasFeature(JS_NAMED_PROPERTIES_OWN_PROPERTY_NAMES_INCLUDE_HIDDEN);
        final List<Object> result = new ArrayList<>(Arrays.asList(ids));
        for (final String name : getSupportedPropertyNames()) {
            if (!result.contains(name) && (includeHidden || getNamedOption(name) != null)) {
                result.add(name);
            }
        }
        return result.toArray();
    }

    /**
     * Overridden to provide property descriptors for the named properties.
     * {@inheritDoc}
     */
    @Override
    protected DescriptorInfo getOwnPropertyDescriptor(final Context cx, final Object id) {
        final DescriptorInfo descInfo = super.getOwnPropertyDescriptor(cx, id);
        if (descInfo != null) {
            return descInfo;
        }

        if (id instanceof CharSequence) {
            final HtmlOption option = getNamedOption(id.toString());
            if (option != null) {
                int attributes = ScriptableObject.READONLY;
                if (!getBrowserVersion().hasFeature(JS_HTMLOPTIONSCOLLECTION_NAMED_PROPERTIES_ENUMERABLE)) {
                    attributes |= ScriptableObject.DONTENUM;
                }
                return ScriptableObject.buildDataDescriptor(getScriptableFor(option), attributes);
            }
        }
        return null;
    }

    /**
     * Returns the supported property names (the ids and names of the options in tree order).
     *
     * @return the names
     * @see <a href="https://dom.spec.whatwg.org/#ref-for-dfn-supported-property-names">
     *     DOM Standard - HTMLCollection supported property names</a>
     */
    private List<String> getSupportedPropertyNames() {
        final List<String> names = new ArrayList<>();
        for (final HtmlOption option : htmlSelect_.getOptions()) {
            final String id = option.getId();
            if (!id.isEmpty() && !names.contains(id)) {
                names.add(id);
            }
            final String name = option.getAttributeDirect(DomElement.NAME_ATTRIBUTE);
            if (isAttributeDefined(name) && !name.isEmpty() && !names.contains(name)) {
                names.add(name);
            }
        }
        return names;
    }

    /**
     * Returns the option for the given named property; the named property is not visible
     * if the prototype chain has a property with this name.
     *
     * @param name the property name
     * @return the option or {@code null}
     */
    private HtmlOption getNamedOption(final String name) {
        if (htmlSelect_ == null || name == null || name.isEmpty()) {
            return null;
        }
        final Scriptable prototype = getPrototype();
        if (prototype != null && ScriptableObject.hasProperty(prototype, name)) {
            return null;
        }

        for (final HtmlOption option : htmlSelect_.getOptions()) {
            if (name.equals(option.getId())
                    || name.equals(option.getAttributeDirect(DomElement.NAME_ATTRIBUTE))) {
                return option;
            }
        }
        return null;
    }

    /**
     * Returns the object at the specified index.
     *
     * @param index the index
     * @param start the object that get is being called on
     * @return the object or NOT_FOUND
     */
    @Override
    public Object get(final int index, final Scriptable start) {
        if (htmlSelect_ == null || index < 0) {
            return JavaScriptEngine.UNDEFINED;
        }

        if (index >= htmlSelect_.getOptionSize()) {
            return JavaScriptEngine.UNDEFINED;
        }

        return getScriptableFor(htmlSelect_.getOption(index));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void put(final String name, final Scriptable start, final Object value) {
        if (htmlSelect_ == null) {
            // This object hasn't been initialized; it's probably being used as a prototype.
            // Just pretend we didn't even see this invocation and let Rhino handle it.
            super.put(name, start, value);
            return;
        }

        final HTMLSelectElement parent = htmlSelect_.getScriptableObject();

        if (!super.has(name, start) && ScriptableObject.hasProperty(parent, name)) {
            ScriptableObject.putProperty(parent, name, value);
        }
        else {
            super.put(name, start, value);
        }
    }

    /**
     * Returns the object at the specified index.
     *
     * @param index the index
     * @return the object or NOT_FOUND
     */
    @JsxFunction
    @JsxAnyReturnType
    public Object item(final int index) {
        final Object item = get(index, this);
        if (JavaScriptEngine.UNDEFINED == item) {
            return null;
        }
        return item;
    }

    /**
     * Sets the index property.
     * @param index the index
     * @param start the scriptable object that was originally invoked for this property
     * @param newValue the new value
     */
    @Override
    public void put(final int index, final Scriptable start, final Object newValue) {
        if (newValue == null) {
            // Remove the indexed option.
            htmlSelect_.removeOption(index);
        }
        else {
            final HTMLOptionElement option = (HTMLOptionElement) newValue;
            final HtmlOption htmlOption = (HtmlOption) option.getDomNodeOrNull();
            if (index >= getLength()) {
                setLength(index);
                // Add a new option at the end.
                htmlSelect_.appendOption(htmlOption);
            }
            else {
                // Replace the indexed option.
                htmlSelect_.replaceOption(index, htmlOption);
            }
        }
    }

    /**
     * Returns the number of elements in this array.
     *
     * @return the number of elements in the array
     */
    @JsxGetter
    public int getLength() {
        return htmlSelect_.getOptionSize();
    }

    /**
     * Changes the number of options: removes options if the new length
     * is less than the current one else add new empty options to reach the
     * new length.
     * @param newLength the new length property value
     */
    @JsxSetter
    public void setLength(final int newLength) {
        if (newLength < 0) {
            return;
        }

        final int currentLength = htmlSelect_.getOptionSize();
        if (currentLength > newLength) {
            htmlSelect_.setOptionSize(newLength);
        }
        else {
            final SgmlPage page = htmlSelect_.getPage();
            final ElementFactory factory = page.getWebClient().getPageCreator()
                                            .getHtmlParser().getFactory(HtmlOption.TAG_NAME);
            for (int i = currentLength; i < newLength; i++) {
                final HtmlOption option = (HtmlOption) factory.createElement(page, HtmlOption.TAG_NAME, null);
                htmlSelect_.appendOption(option);
            }
        }
    }

    /**
     * Adds a new item to the option collection.
     *
     * <p><b><i>Implementation Note:</i></b> The specification for the JavaScript add() method
     * actually calls for the optional newIndex parameter to be an integer. However, the
     * newIndex parameter is specified as an Object here rather than an int because of the
     * way Rhino and HtmlUnit process optional parameters for the JavaScript method calls.
     * If the newIndex parameter were specified as an int, then the Undefined value for an
     * integer is specified as NaN (Not A Number, which is a Double value), but Rhino
     * translates this value into 0 (perhaps correctly?) when converting NaN into an int.
     * As a result, when the newIndex parameter is not specified, it is impossible to make
     * a distinction between a caller of the form add(someObject) and add (someObject, 0).
     * Since the behavior of these two call forms is different, the newIndex parameter is
     * specified as an Object. If the newIndex parameter is not specified by the actual
     * JavaScript code being run, then newIndex is of type org.htmlunit.corejs.javascript.Undefined.
     * If the newIndex parameter is specified, then it should be of type java.lang.Number and
     * can be converted into an integer value.</p>
     *
     * <p>This method will call the {@link #put(int, Scriptable, Object)} method for actually
     * adding the element to the collection.</p>
     *
     * <p>Per the <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLOptionsCollection/add">MDN
     * documentation</a> for the JavaScript add() method of the options collection,
     * the index parameter is specified as follows:
     * </p>
     * <p>
     * <i>Optional. Integer that specifies the index position in the collection where the element is
     * placed. If no value is given, the method places the element at the end of the collection.</i>
     * </p>
     *
     * @param newOptionObject the DomNode to insert in the collection
     * @param beforeOptionObject An optional parameter which specifies the index position in the
     *        collection where the element is placed. If no value is given, the method places
     *        the element at the end of the collection.
     *
     * @see #put(int, Scriptable, Object)
     */
    @JsxFunction
    public void add(final Object newOptionObject, final Object beforeOptionObject) {
        final HtmlOption htmlOption = (HtmlOption) ((HTMLOptionElement) newOptionObject).getDomNodeOrNull();

        HtmlOption beforeOption = null;
        // If newIndex was specified, then use it
        if (beforeOptionObject instanceof Number) {
            final int index = ((Integer) Context.jsToJava(beforeOptionObject, Integer.class)).intValue();
            if (index < 0 || index >= getLength()) {
                // Add a new option at the end.
                htmlSelect_.appendOption(htmlOption);
                return;
            }

            beforeOption = (HtmlOption) ((HTMLOptionElement) item(index)).getDomNodeOrDie();
        }
        else if (beforeOptionObject instanceof HTMLOptionElement element) {
            beforeOption = (HtmlOption) element.getDomNodeOrDie();
            if (beforeOption.getParentNode() != htmlSelect_) {
                throw JavaScriptEngine.asJavaScriptException(
                        getWindow(),
                        "Unknown option.",
                        DOMException.NOT_FOUND_ERR);

            }
        }

        if (beforeOption == null) {
            htmlSelect_.appendOption(htmlOption);
            return;
        }

        beforeOption.insertBefore(htmlOption);
    }

    /**
     * Removes the option at the specified index.
     * @param index the option index
     */
    @JsxFunction
    public void remove(final int index) {
        if (index < 0 || index >= getLength()) {
            return;
        }

        htmlSelect_.removeOption(index);
    }

    /**
     * Returns the value of the {@code selectedIndex} property.
     * @return the {@code selectedIndex} property
     */
    @JsxGetter
    public int getSelectedIndex() {
        return htmlSelect_.getSelectedIndex();
    }

    /**
     * Sets the value of the {@code selectedIndex} property.
     * @param index the new value
     */
    @JsxSetter
    public void setSelectedIndex(final int index) {
        htmlSelect_.setSelectedIndex(index);
    }

    /**
     * Returns the {@code Symbol.iterator} function that allows iterating over this collection.
     * @return the Iterator symbol
     */
    @JsxSymbol
    public Scriptable iterator() {
        return JavaScriptEngine.newArrayIteratorTypeValues(getParentScope(), this);
    }

    /**
     * Overridden because the named properties can't be deleted.
     * {@inheritDoc}
     */
    @Override
    protected boolean isPermanent(final String name) {
        return getNamedOption(name) != null;
    }
}
