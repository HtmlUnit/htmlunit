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

import static org.htmlunit.BrowserVersionFeatures.HTMLIMAGE_HTMLELEMENT;
import static org.htmlunit.BrowserVersionFeatures.HTMLIMAGE_HTMLUNKNOWNELEMENT;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.apache.commons.lang3.function.FailableSupplier;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.BrowserVersion;
import org.htmlunit.WebAssert;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.CompoundOperationMap;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.JSFunction;
import org.htmlunit.corejs.javascript.NativePromise;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.TopLevel;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.corejs.javascript.WithScope;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlImage;
import org.htmlunit.html.parser.HtmlNumberParser;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.WindowOrWorkerGlobalScope;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.html.HTMLElement;
import org.htmlunit.javascript.host.html.HTMLUnknownElement;

/**
 * Base class for Rhino host objects in HtmlUnit (not bound to a DOM node).
 *
 * @author Mike Bowler
 * @author David K. Taylor
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Sven Strickroth
 */
public class HtmlUnitScriptable extends ScriptableObject implements Cloneable {

    private static final Log LOG = LogFactory.getLog(HtmlUnitScriptable.class);

    private DomNode domNode_;
    private String className_;

    /**
     * Returns the JavaScript class name.
     * @return the JavaScript class name
     */
    @Override
    public String getClassName() {
        if (className_ != null) {
            return className_;
        }
        if (getPrototype() != null) {
            return getPrototype().getClassName();
        }
        String className = getClass().getSimpleName();
        if (className.isEmpty()) {
            // for anonymous class
            className = getClass().getSuperclass().getSimpleName();
        }
        return className;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the class name.
     * @param className the class name.
     */
    public void setClassName(final String className) {
        className_ = className;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void put(final String name, final Scriptable start, final Object value) {
        try {
            super.put(name, start, value);
        }
        catch (final IllegalArgumentException e) {
            // is it the right place or should Rhino throw a RuntimeError instead of an IllegalArgumentException?
            throw JavaScriptEngine.typeError("'set "
                + name + "' called on an object that does not implement interface " + getClassName(), e);
        }
    }

    /**
     * Gets a named property from the object.
     * Normally HtmlUnit objects don't need to overwrite this method as properties are defined
     * on the prototypes. In some cases where "content" of object
     * has priority compared to the properties consider using utility {@link #getWithPreemption(String)}.
     * {@inheritDoc}
     */
    @Override
    public Object get(final String name, final Scriptable start) {
        // Try to get property configured on object itself.
        final Object response = super.get(name, start);
        if (response == NOT_FOUND && this == start) {
            return getWithPreemption(name);
        }
        return response;
    }

    /**
     * <p>Called by {@link #get(String, Scriptable)} to allow retrieval of the property before the prototype
     * chain is searched.</p>
     *
     * <p>IMPORTANT: This method is invoked *very* often by Rhino. If you override this method, the implementation
     * needs to be as fast as possible!</p>
     *
     * @param name the property name
     * @return {@link Scriptable#NOT_FOUND} if not found
     */
    protected Object getWithPreemption(final String name) {
        return NOT_FOUND;
    }

    /**
     * Returns the number of indexed properties ({@code 0} to {@code count - 1}) this object
     * exposes as own properties. Host objects supporting indexed properties (e.g. DOMTokenList)
     * override this; the indexed properties are then listed by Object.keys(),
     * Object.getOwnPropertyNames(), for...in and have a property descriptor.
     * The default implementation returns {@code 0}.
     *
     * @return the number of indexed own properties
     */
    protected int getIndexedPropertyCount() {
        return 0;
    }

    /**
     * Returns whether the indexed own properties are writable (the object has an indexed setter).
     * The default implementation returns {@code false}.
     *
     * @return true if the indexed properties are writable
     */
    protected boolean isIndexedPropertyWritable() {
        return false;
    }

    /**
     * Overridden to list the indexed properties (see {@link #getIndexedPropertyCount()}) in front
     * of the other own properties.
     * {@inheritDoc}
     */
    @Override
    protected Object[] getIds(final CompoundOperationMap<Scriptable> map,
            final boolean getNonEnumerable, final boolean getSymbols) {
        final Object[] ids = super.getIds(map, getNonEnumerable, getSymbols);
        final int count = getIndexedPropertyCount();
        if (count <= 0) {
            return ids;
        }

        final List<Object> result = new ArrayList<>(count + ids.length);
        for (int i = 0; i < count; i++) {
            result.add(Integer.valueOf(i));
        }
        for (final Object id : ids) {
            if (!(id instanceof Integer index && index >= 0 && index < count)) {
                result.add(id);
            }
        }
        return result.toArray();
    }

    /**
     * Overridden to provide property descriptors for the indexed properties
     * (see {@link #getIndexedPropertyCount()}).
     * {@inheritDoc}
     */
    @Override
    protected DescriptorInfo getOwnPropertyDescriptor(final Context cx, final Object id) {
        final DescriptorInfo descInfo = super.getOwnPropertyDescriptor(cx, id);
        if (descInfo != null) {
            return descInfo;
        }

        final int index = toArrayIndex(id);
        if (index >= 0 && index < getIndexedPropertyCount()) {
            final Object value = get(index, this);
            if (value != NOT_FOUND && !JavaScriptEngine.isUndefined(value)) {
                return buildDataDescriptor(value, isIndexedPropertyWritable() ? EMPTY : READONLY);
            }
        }
        return null;
    }

    /**
     * Converts the given property id into an array index.
     *
     * @param id the property id
     * @return the index or {@code -1} if the id is not an array index
     */
    private static int toArrayIndex(final Object id) {
        if (id instanceof Integer index) {
            return index;
        }
        if (id instanceof CharSequence seq) {
            final String str = seq.toString();
            final int length = str.length();
            if (length == 0 || length > 9) {
                return -1;
            }
            if (length > 1 && str.charAt(0) == '0') {
                return -1;
            }
            int index = 0;
            for (int i = 0; i < length; i++) {
                final char c = str.charAt(i);
                if (c < '0' || c > '9') {
                    return -1;
                }
                index = index * 10 + (c - '0');
            }
            return index;
        }
        return -1;
    }

    /**
     * Overridden because the indexed properties provided by the object itself (e.g. the nodes of a node list)
     * can't be deleted.
     * {@inheritDoc}
     */
    @Override
    public boolean delete(final int index) {
        if (super.get(index, this) == NOT_FOUND) {
            // not set by a script
            final Object found = get(index, this);
            if (found != null && found != NOT_FOUND && !JavaScriptEngine.isUndefined(found)) {
                return false;
            }
        }
        return super.delete(index);
    }

    /**
     * Overridden to support {@link #isPermanent(String)}.
     * {@inheritDoc}
     */
    @Override
    public boolean delete(final String name) {
        if (isPermanent(name) && super.get(name, this) == NOT_FOUND) {
            return false;
        }
        return super.delete(name);
    }

    /**
     * Returns whether the property is an own property of this object that can't be deleted by a script, but
     * not stored like the other properties. This is the case for
     * <ul>
     *   <li>the named properties of the collections (e.g. {@code document.forms.myForm})</li>
     *   <li>the 'LegacyUnforgeable' attributes (e.g. {@code document.location}); this implementation
     *   defines them for the prototype</li>
     * </ul>
     * The default implementation returns {@code false}.
     *
     * @param name the name of the property
     * @return true if the property can't be deleted
     */
    protected boolean isPermanent(final String name) {
        return false;
    }

    @Override
    public boolean has(final int index, final Scriptable start) {
        final Object found = get(index, start);
        if (Scriptable.NOT_FOUND != found && !JavaScriptEngine.isUndefined(found)) {
            return true;
        }
        return super.has(index, start);
    }

    /**
     * Returns the DOM node that corresponds to this JavaScript object or throw
     * an exception if one cannot be found.
     * @return the DOM node
     */
    public DomNode getDomNodeOrDie() {
        if (domNode_ == null) {
            throw new IllegalStateException("DomNode has not been set for this HtmlUnitScriptable: "
                        + getClass().getName());
        }
        return domNode_;
    }

    /**
     * Returns the DOM node that corresponds to this JavaScript object
     * or null if a node hasn't been set.
     * @return the DOM node or null
     */
    public DomNode getDomNodeOrNull() {
        return domNode_;
    }

    /**
     * Sets the DOM node that corresponds to this JavaScript object.
     * @param domNode the DOM node
     */
    public void setDomNode(final DomNode domNode) {
        setDomNode(domNode, true);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the DOM node that corresponds to this JavaScript object.
     * @param domNode the DOM node
     * @param assignScriptObject If true, call <code>setScriptObject</code> on domNode
     */
    public void setDomNode(final DomNode domNode, final boolean assignScriptObject) {
        WebAssert.notNull("domNode", domNode);
        domNode_ = domNode;
        if (assignScriptObject) {
            domNode_.setScriptableObject(this);
        }
    }

    /**
     * Returns the JavaScript object that corresponds to the specified object.
     * New JavaScript objects will be created as needed. If a JavaScript object
     * cannot be created for a domNode then NOT_FOUND will be returned.
     *
     * @param object a {@link DomNode} or a {@link WebWindow}
     * @return the JavaScript object or NOT_FOUND
     */
    protected HtmlUnitScriptable getScriptableFor(final Object object) {
        if (object instanceof WebWindow window) {
            return window.getScriptableObject();
        }

        final DomNode domNode = (DomNode) object;

        final HtmlUnitScriptable scriptObject = domNode.getScriptableObject();
        if (scriptObject != null) {
            return scriptObject;
        }
        return makeScriptableFor(domNode);
    }

    /**
     * Builds a new the JavaScript object that corresponds to the specified object.
     * @param domNode the DOM node for which a JS object should be created
     * @return the JavaScript object
     */
    public HtmlUnitScriptable makeScriptableFor(final DomNode domNode) {
        // Get the JS class name for the specified DOM node.
        // Walk up the inheritance chain if necessary.
        Class<? extends HtmlUnitScriptable> javaScriptClass = null;
        if (domNode instanceof HtmlImage image && "image".equals(image.getOriginalQualifiedName())
                && image.wasCreatedByJavascript()) {
            if (domNode.hasFeature(HTMLIMAGE_HTMLELEMENT)) {
                javaScriptClass = HTMLElement.class;
            }
            else if (domNode.hasFeature(HTMLIMAGE_HTMLUNKNOWNELEMENT)) {
                javaScriptClass = HTMLUnknownElement.class;
            }
        }
        if (javaScriptClass == null) {
            final JavaScriptEngine javaScriptEngine =
                    (JavaScriptEngine) getWindow().getWebWindow().getWebClient().getJavaScriptEngine();
            for (Class<?> c = domNode.getClass(); javaScriptClass == null && c != null; c = c.getSuperclass()) {
                javaScriptClass = javaScriptEngine.getJavaScriptClass(c);
            }
        }

        final HtmlUnitScriptable scriptable;
        if (javaScriptClass == null) {
            // We don't have a specific subclass for this element so create something generic.
            scriptable = new HTMLElement();
            if (LOG.isDebugEnabled()) {
                LOG.debug("No JavaScript class found for element <" + domNode.getNodeName() + ">. Using HTMLElement");
            }
        }
        else {
            try {
                scriptable = javaScriptClass.getDeclaredConstructor().newInstance();
            }
            catch (final Exception e) {
                throw JavaScriptEngine.throwAsScriptRuntimeEx(e);
            }
        }

        scriptable.setParentScope(getParentScope());
        scriptable.setPrototype(getPrototype(javaScriptClass));
        scriptable.setDomNode(domNode);

        return scriptable;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Initializes a host object created by HtmlUnit: the object gets the parent scope of this object
     * and the prototype of its class. Without this, JavaScript can't use the object
     * (no methods, no properties).
     *
     * @param <T> the type of the host object
     * @param hostObject the new host object
     * @return the given host object
     */
    public <T extends HtmlUnitScriptable> T initHostObject(final T hostObject) {
        hostObject.setParentScope(getParentScope());
        hostObject.setPrototype(getPrototype(hostObject.getClass()));
        return hostObject;
    }

    /**
     * Gets the prototype object for the given host class.
     * @param javaScriptClass the host class
     * @return the prototype
     */
    @SuppressWarnings("unchecked")
    public Scriptable getPrototype(final Class<? extends HtmlUnitScriptable> javaScriptClass) {
        // the window or the worker global scope; both override this method
        HtmlUnitScriptable global = (HtmlUnitScriptable) getWindowOrWorkerGlobalScope(this);
        if (global == this) {
            // e.g. the prototype of the WorkerGlobalScope
            global = getWindow();
        }
        final Scriptable prototype = global.getPrototype(javaScriptClass);
        if (prototype == null && javaScriptClass != HtmlUnitScriptable.class) {
            return getPrototype((Class<? extends HtmlUnitScriptable>) javaScriptClass.getSuperclass());
        }
        return prototype;
    }

    /**
     * Returns the JavaScript default value of this object. This is the JavaScript equivalent of a toString() in Java.
     *
     * @param hint a hint as to the format of the default value (ignored in this case)
     * @return the default value
     */
    @Override
    public Object getDefaultValue(final Class<?> hint) {
        if (String.class.equals(hint) || hint == null) {
            return "[object " + getClassName() + "]";
        }
        return super.getDefaultValue(hint);
    }

    /**
     * Gets the window that is the top scope for this object.
     * @return the window associated with this object
     * @throws RuntimeException if the window cannot be found, which should never occur
     */
    public Window getWindow() throws RuntimeException {
        return getWindow(this);
    }

    /**
     * Gets the window that is the top scope for the specified object.
     * @param s the JavaScript object whose associated window is to be returned
     * @return the window associated with the specified JavaScript object
     * @throws RuntimeException if the window cannot be found, which should never occur
     */
    protected static Window getWindow(final Scriptable s) throws RuntimeException {
        if (s instanceof Window window) {
            return window;
        }

        if (getGlobalThis(s.getParentScope()) instanceof Window window) {
            return window;
        }
        throw new RuntimeException("Unable to find window associated with " + s);
    }

    /**
     * Returns the global object ({@code globalThis}) of the top level scope of the given scope,
     * e.g. the {@link Window} or the global scope of a worker.
     *
     * @param scope the scope
     * @return the global object
     */
    public static ScriptableObject getGlobalThis(final VarScope scope) {
        return ScriptableObject.getTopLevelScope(scope).getGlobalThis();
    }

    /**
     * Returns the object the given scope stands for: the global object of a top level scope
     * or the object of a with scope (e.g. the document for an event handler of an element).
     *
     * @param scope the scope
     * @return the object or {@code null} for other scopes
     */
    public static Scriptable getScopeObject(final VarScope scope) {
        if (scope instanceof TopLevel topLevel) {
            return topLevel.getGlobalThis();
        }
        if (scope instanceof WithScope withScope) {
            return withScope.getObject();
        }
        return null;
    }

    protected static WindowOrWorkerGlobalScope getWindowOrWorkerGlobalScope(
                        final Scriptable s) throws RuntimeException {
        if (s instanceof WindowOrWorkerGlobalScope wow) {
            return wow;
        }

        if (getGlobalThis(s.getParentScope()) instanceof WindowOrWorkerGlobalScope wow) {
            return wow;
        }
        throw new RuntimeException("Unable to find WindowOrWorkerGlobalScope associated with " + s);
    }

    /**
     * Gets the browser version currently used.
     * @return the browser version
     */
    public BrowserVersion getBrowserVersion() {
        final DomNode node = getDomNodeOrNull();
        if (node != null) {
            return node.getPage().getWebClient().getBrowserVersion();
        }

        final WindowOrWorkerGlobalScope global = getWindowOrWorkerGlobalScope(this);
        if (global instanceof Window window) {
            final WebWindow webWindow = window.getWebWindow();
            if (webWindow != null) {
                return webWindow.getWebClient().getBrowserVersion();
            }
            return null;
        }

        // e.g. the worker global scope
        if (global != this && global instanceof HtmlUnitScriptable scriptable) {
            return scriptable.getBrowserVersion();
        }
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasInstance(final Scriptable instance) {
        if (getPrototype() == null) {
            // to handle cases like "x instanceof HTMLElement",
            // but HTMLElement is not in the prototype chain of any element
            final Object prototype = get("prototype", this);
            if (!(prototype instanceof ScriptableObject)) {
                throw JavaScriptEngine.throwAsScriptRuntimeEx(new Exception("Null prototype"));
            }
            return ((ScriptableObject) prototype).hasInstance(instance);
        }

        return super.hasInstance(instance);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected Object equivalentValues(final Object value) {
        if (value instanceof HtmlUnitScriptableProxy<?> proxy) {
            return super.equivalentValues(proxy.getDelegee());
        }
        return super.equivalentValues(value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public HtmlUnitScriptable clone() {
        try {
            return (HtmlUnitScriptable) super.clone();
        }
        catch (final Exception e) {
            throw new IllegalStateException("Clone not supported", e);
        }
    }

    protected NativePromise setupPromise(final FailableSupplier<Object, IOException> resolver) {
        final VarScope scope = ScriptableObject.getTopLevelScope(getParentScope());
        final JSFunction ctor = (JSFunction) getProperty(scope, "Promise");

        try {
            final JSFunction resolve = (JSFunction) getProperty(ctor, "resolve");
            return (NativePromise) resolve.call(Context.getCurrentContext(), scope,
                                                ctor, new Object[] {resolver.get()});
        }
        catch (final IOException e) {
            final JSFunction reject = (JSFunction) getProperty(ctor, "reject");
            return (NativePromise) reject.call(Context.getCurrentContext(), scope, ctor, new Object[] {e.getMessage()});
        }
    }

    /**
     * Returns the value of the given attribute of the dom element parsed using the HTML Standard
     * rules for parsing floating-point number values (see
     * {@link HtmlNumberParser#parseFloatingPointNumberValue(String)}).
     * This is the getter part of reflecting a content attribute as {@code double}.
     *
     * @param attributeName the name of the attribute
     * @param defaultValue the value to return if the attribute is not defined or not parsable
     * @return the attribute value as double
     */
    protected double getAttributeAsDouble(final String attributeName, final double defaultValue) {
        if (getDomNodeOrDie() instanceof DomElement element) {
            final Double value = HtmlNumberParser.parseFloatingPointNumberValue(
                                        element.getAttributeDirect(attributeName));
            if (value != null) {
                return value.doubleValue();
            }
        }
        return defaultValue;
    }

    /**
     * Converts the given value to a number like the WebIDL conversion
     * to {@code double} (restricted double) does: NaN and Infinity are not allowed.
     *
     * @param value the value to convert
     * @return the double value
     * @throws org.htmlunit.corejs.javascript.EcmaError (TypeError) if the value is not finite
     */
    protected static double toFiniteDouble(final Object value) {
        final double d = JavaScriptEngine.toNumber(value);
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            throw JavaScriptEngine.typeError("The provided double value is non-finite.");
        }
        return d;
    }

    /**
     * Creates a {@link DOMException} with proper parent scope and prototype initialized.
     * This ensures JavaScript getters (such as {@code name}) are correctly resolved in Rhino.
     *
     * @param message the exception message
     * @param errorCode the error code (e.g., {@link DOMException#SYNTAX_ERR})
     * @return the initialized {@link DOMException} host object
     */
    protected DOMException createDOMException(final String message, final int errorCode) {
        final DOMException domException = new DOMException(message, errorCode);
        domException.setParentScope(getParentScope());
        domException.setPrototype(ScriptableObject.getClassPrototype(getParentScope(), domException.getClassName()));
        return domException;
    }

    protected NativePromise setupRejectedPromise(final Supplier<Object> resolver) {
        final VarScope scope = ScriptableObject.getTopLevelScope(getParentScope());
        final JSFunction ctor = (JSFunction) getProperty(scope, "Promise");
        final JSFunction reject = (JSFunction) getProperty(ctor, "reject");
        return (NativePromise) reject.call(Context.getCurrentContext(), scope, ctor, new Object[] {resolver.get()});
    }
}
