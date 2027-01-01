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
package org.htmlunit.javascript.host;

import static org.htmlunit.BrowserVersionFeatures.EVENT_SCROLL_UIEVENT;
import static org.htmlunit.BrowserVersionFeatures.JS_INNER_HTML_PROCESSING_INSTRUCTION_NO_QUESTION_MARK;
import static org.htmlunit.BrowserVersionFeatures.JS_INNER_HTML_VOID_ELEMENT_EMPTY;
import static org.htmlunit.BrowserVersionFeatures.JS_INNER_HTML_XHTML_RAW_SCRIPT_STYLE;
import static org.htmlunit.html.DomElement.isAttributeDefined;
import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF_ESR;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.corejs.javascript.BaseFunction;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.NativeObject;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.TopLevel;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.corejs.javascript.WithScope;
import org.htmlunit.css.ComputedCssStyleDeclaration;
import org.htmlunit.css.ElementCssStyleDeclaration;
import org.htmlunit.cssparser.parser.CSSException;
import org.htmlunit.html.DomAttr;
import org.htmlunit.html.DomCDataSection;
import org.htmlunit.html.DomCharacterData;
import org.htmlunit.html.DomComment;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomProcessingInstruction;
import org.htmlunit.html.DomText;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlElement.DisplayStyle;
import org.htmlunit.html.HtmlScript;
import org.htmlunit.html.HtmlStyle;
import org.htmlunit.html.HtmlTemplate;
import org.htmlunit.html.XHtmlPage;
import org.htmlunit.html.serializer.XmlMarkupSerializer;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.css.CSSStyleDeclaration;
import org.htmlunit.javascript.host.dom.Attr;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.dom.DOMRect;
import org.htmlunit.javascript.host.dom.DOMRectList;
import org.htmlunit.javascript.host.dom.DOMTokenList;
import org.htmlunit.javascript.host.dom.Node;
import org.htmlunit.javascript.host.dom.NodeList;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.EventHandler;
import org.htmlunit.javascript.host.event.PointerEvent;
import org.htmlunit.javascript.host.event.UIEvent;
import org.htmlunit.javascript.host.html.HTMLCollection;
import org.htmlunit.javascript.host.html.HTMLElement;
import org.htmlunit.javascript.host.html.HTMLElement.ProxyDomNode;
import org.htmlunit.javascript.host.html.HTMLScriptElement;
import org.htmlunit.javascript.host.html.HTMLStyleElement;
import org.htmlunit.javascript.host.html.HTMLTemplateElement;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.XmlUtils;
import org.htmlunit.xml.XmlPage;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;

/**
 * JavaScript host object for {@code Element}.
 *
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Sudhan Moghe
 * @author Ronald Brill
 * @author Frank Danek
 * @author Anton Demydenko
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element">MDN Documentation</a>
 */
@JsxClass(domClass = DomElement.class)
public class Element extends Node {

    static final String POSITION_BEFORE_BEGIN = "beforebegin";
    static final String POSITION_AFTER_BEGIN = "afterbegin";
    static final String POSITION_BEFORE_END = "beforeend";
    static final String POSITION_AFTER_END = "afterend";

    private static final Pattern CLASS_NAMES_SPLIT_PATTERN = Pattern.compile("\\s");
    private static final Pattern PRINT_NODE_PATTERN = Pattern.compile(" {2}");

    private enum TextEscape { NONE, XML, HTML }

    private NamedNodeMap attributes_;
    // the lists for the attributes, a getter has to return always the same object
    private Map<String, DOMTokenList> tokenLists_;
    private Map<String, HTMLCollection> elementsByTagName_; // for performance and for equality (==)
    private int scrollLeft_;
    private int scrollTop_;
    private CSSStyleDeclaration style_;

    /**
     * Creates an instance of this object.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Sets the DOM node that corresponds to this JavaScript object.
     *
     * @param domNode the DOM node
     */
    @Override
    public void setDomNode(final DomNode domNode) {
        super.setDomNode(domNode);

        final Window window = getWindow();
        setParentScope(new WithScope(getTopLevelScope(getParentScope()), window.getDocument()));
        // CSSStyleDeclaration uses the parent scope
        style_ = new CSSStyleDeclaration(this, new ElementCssStyleDeclaration(getDomNodeOrDie()));

        // Convert JavaScript snippets defined in the attribute map to executable event handlers.
        // Should be called only on construction.
        final DomElement htmlElt = (DomElement) domNode;
        for (final DomAttr attr : htmlElt.getAttributesMap().values()) {
            final String eventName = StringUtils.toRootLowerCase(attr.getName());
            if (eventName.startsWith("on")) {
                createEventHandler(eventName.substring(2), attr.getValue());
            }
        }
    }

    /**
     * Creates the event handler function from the attribute value.
     *
     * @param eventName the event name (e.g. {@code onclick})
     * @param attrValue the attribute value
     */
    protected void createEventHandler(final String eventName, final String attrValue) {
        final DomElement htmlElt = getDomNodeOrDie();

        // TODO: check that it is an "allowed" event for the browser, and take care to the case
        final BaseFunction eventHandler = new EventHandler(getParentScope(), htmlElt, eventName, attrValue);
        eventHandler.setPrototype(ScriptableObject.getClassPrototype(getParentScope(), "Function"));

        setEventHandler(eventName, eventHandler);
    }

    /**
     * Returns the tag name of this element.
     *
     * @return the tag name
     */
    @JsxGetter
    public String getTagName() {
        return getNodeName();
    }

    /**
     * Returns the attributes of this XML element.
     *
     * @return the attributes of this XML element
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/attributes">MDN Documentation</a>
     */
    @Override
    @JsxGetter
    public NamedNodeMap getAttributes() {
        if (attributes_ == null) {
            attributes_ = createAttributesObject();
        }
        return attributes_;
    }

    /**
     * Creates the JS object for the {@code attributes} property. This object will be cached.
     *
     * @return the JS object
     */
    protected NamedNodeMap createAttributesObject() {
        return new NamedNodeMap(getDomNodeOrDie());
    }

    /**
     * Returns the value of the specified attribute, or {@code null} if the attribute is not defined.
     *
     * @param attributeName the name of the attribute to retrieve
     * @return the value of the specified attribute, or {@code null} if not defined
     */
    @JsxFunction
    public String getAttribute(final String attributeName) {
        String value = getDomNodeOrDie().getAttribute(attributeName);

        if (!isAttributeDefined(value)) {
            value = null;
        }

        return value;
    }

    /**
     * Sets the specified attribute to the given value.
     *
     * @param name the name of the attribute to set
     * @param value the value to set the attribute to
     */
    @JsxFunction
    public void setAttribute(final String name, final String value) {
        getDomNodeOrDie().setAttribute(name, value);
    }

    /**
     * Returns all descendant elements with the specified tag name.
     *
     * @param tagName the tag name to search for
     * @return all descendant elements with the specified tag name
     */
    @JsxFunction
    public HTMLCollection getElementsByTagName(final String tagName) {
        if (elementsByTagName_ == null) {
            elementsByTagName_ = new HashMap<>();
        }

        final String searchTagName;
        final boolean caseSensitive;
        final DomNode dom = getDomNodeOrNull();
        if (dom == null) {
            searchTagName = StringUtils.toRootLowerCase(tagName);
            caseSensitive = false;
        }
        else {
            final SgmlPage page = dom.getPage();
            if (page != null && page.hasCaseSensitiveTagNames()) {
                searchTagName = tagName;
                caseSensitive = true;
            }
            else {
                searchTagName = StringUtils.toRootLowerCase(tagName);
                caseSensitive = false;
            }
        }

        HTMLCollection collection = elementsByTagName_.get(searchTagName);
        if (collection != null) {
            return collection;
        }

        final DomNode node = getDomNodeOrDie();
        collection = new HTMLCollection(node, false);
        if (StringUtils.equalsChar('*', tagName)) {
            collection.setIsMatchingPredicate((Predicate<DomNode> & Serializable) nodeToMatch -> true);
        }
        else {
            collection.setIsMatchingPredicate(
                    (Predicate<DomNode> & Serializable) nodeToMatch -> {
                        if (caseSensitive) {
                            return searchTagName.equals(nodeToMatch.getNodeName());
                        }
                        return searchTagName.equalsIgnoreCase(nodeToMatch.getNodeName());
                    });
        }

        elementsByTagName_.put(tagName, collection);

        return collection;
    }

    /**
     * Retrieves an attribute node by name.
     *
     * @param name the name of the attribute to retrieve
     * @return the {@link Attr} node with the specified name, or {@code null} if there is no such attribute
     */
    @JsxFunction
    public HtmlUnitScriptable getAttributeNode(final String name) {
        final Map<String, DomAttr> attributes = getDomNodeOrDie().getAttributesMap();
        for (final DomAttr attr : attributes.values()) {
            if (attr.getName().equals(name)) {
                return attr.getScriptableObject();
            }
        }
        return null;
    }

    /**
     * Returns a live {@link HTMLCollection} of elements with the given tag name belonging to the given namespace.
     *
     * @param namespaceURI the namespace URI of elements to look for
     * @param localName the local name of elements to look for, or {@code "*"} to match all elements
     * @return a live {@link HTMLCollection} of found elements in document order
     */
    @JsxFunction
    public HTMLCollection getElementsByTagNameNS(final Object namespaceURI, final String localName) {
        final HTMLCollection elements = new HTMLCollection(getDomNodeOrDie(), false);
        elements.setIsMatchingPredicate(
                (Predicate<DomNode> & Serializable)
                node -> ("*".equals(namespaceURI) || Objects.equals(namespaceURI, node.getNamespaceURI()))
                                && ("*".equals(localName) || Objects.equals(localName, node.getLocalName())));
        return elements;
    }

    /**
     * Returns {@code true} when an attribute with the given name is specified on this element or has a default value.
     *
     * @param name the name of the attribute to look for
     * @return {@code true} if the attribute exists or has a default value
     */
    @JsxFunction
    public boolean hasAttribute(final String name) {
        return getDomNodeOrDie().hasAttribute(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxFunction
    public boolean hasAttributes() {
        return super.hasAttributes();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomElement getDomNodeOrDie() {
        return (DomElement) super.getDomNodeOrDie();
    }

    /**
     * Removes the attribute with the specified name.
     *
     * @param name the name of the attribute to remove
     */
    @JsxFunction
    public void removeAttribute(final String name) {
        getDomNodeOrDie().removeAttribute(name);
    }

    /**
     * Returns the bounding rectangle of this element relative to the viewport.
     *
     * @return a {@link DOMRect} object describing the element's size and position
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/getBoundingClientRect">MDN Documentation</a>
     */
    @JsxFunction
    public DOMRect getBoundingClientRect() {
        final int pos = isWithoutWindow() ? 0 : 1;
        final DOMRect textRectangle = new DOMRect(pos, pos, 0, 0);
        textRectangle.setParentScope(getTopLevelScope(getParentScope()));
        textRectangle.setPrototype(getPrototype(textRectangle.getClass()));
        return textRectangle;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public int getChildElementCount() {
        return getDomNodeOrDie().getChildElementCount();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public Element getFirstElementChild() {
        return super.getFirstElementChild();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public Element getLastElementChild() {
        return super.getLastElementChild();
    }

    /**
     * Returns the next sibling that is an element.
     *
     * @return the next element sibling, or {@code null} if none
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
     * Returns the previous sibling that is an element.
     *
     * @return the previous element sibling, or {@code null} if none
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
     * Returns the first ancestor that is an {@link Element}. Skips non-{@link Element} nodes.
     *
     * @return the parent element
     * @see #getParent()
     */
    @Override
    public Element getParentElement() {
        Node parent = getParent();
        while (parent != null && !(parent instanceof Element)) {
            parent = parent.getParent();
        }
        return (Element) parent;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public HTMLCollection getChildren() {
        return super.getChildren();
    }

    /**
     * Returns the token list of the {@code class} attribute.
     *
     * @return the token list of the {@code class} attribute
     */
    @JsxGetter
    public DOMTokenList getClassList() {
        return getTokenList("class");
    }

    /**
     * Returns the list for the tokens of the given attribute; this is always the same object.
     *
     * @param attributeName the name of the attribute
     * @return the list
     */
    protected DOMTokenList getTokenList(final String attributeName) {
        if (tokenLists_ == null) {
            tokenLists_ = new HashMap<>();
        }
        return tokenLists_.computeIfAbsent(attributeName, name -> new DOMTokenList(this, name));
    }

    /**
     * Returns the value of the specified attribute in the given namespace,
     * or {@code null} if the attribute is not defined.
     *
     * @param namespaceURI the namespace URI
     * @param localName the local name of the attribute to retrieve
     * @return the attribute value, or {@code null} if not found
     */
    @JsxFunction
    public String getAttributeNS(final String namespaceURI, final String localName) {
        final String value = getDomNodeOrDie().getAttributeNS(namespaceURI, localName);
        if (!isAttributeDefined(value)) {
            return null;
        }
        return value;
    }

    /**
     * Returns {@code true} if the element has an attribute with the given namespace URI and local name.
     *
     * @param namespaceURI the namespace URI
     * @param localName the local name of the attribute to look for
     * @return {@code true} if the attribute exists
     */
    @JsxFunction
    public boolean hasAttributeNS(final String namespaceURI, final String localName) {
        return getDomNodeOrDie().hasAttributeNS(namespaceURI, localName);
    }

    /**
     * Sets the attribute with the given namespace URI and qualified name to the given value.
     *
     * @param namespaceURI the namespace URI
     * @param qualifiedName the qualified name of the attribute
     * @param value the new attribute value
     */
    @JsxFunction
    public void setAttributeNS(final String namespaceURI, final String qualifiedName, final String value) {
        getDomNodeOrDie().setAttributeNS(namespaceURI, qualifiedName, value);
    }

    /**
     * Removes the attribute with the given namespace URI and local name.
     *
     * @param namespaceURI the namespace URI of the attribute to remove
     * @param localName the local name of the attribute to remove
     */
    @JsxFunction
    public void removeAttributeNS(final String namespaceURI, final String localName) {
        getDomNodeOrDie().removeAttributeNS(namespaceURI, localName);
    }

    /**
     * Sets the attribute node for the specified attribute, replacing the existing node if present.
     *
     * @param newAtt the attribute node to set
     * @return the replaced attribute node, if any
     */
    @JsxFunction
    public Attr setAttributeNode(final Attr newAtt) {
        final String name = newAtt.getName();

        final NamedNodeMap nodes = getAttributes();
        final Attr replacedAtt = (Attr) nodes.getNamedItemWithoutSytheticClassAttr(name);
        if (replacedAtt != null) {
            replacedAtt.detachFromParent();
        }

        final DomAttr newDomAttr = newAtt.getDomNodeOrDie();
        getDomNodeOrDie().setAttributeNode(newDomAttr);
        return replacedAtt;
    }

    /**
     * Sets the attribute node for the specified attribute, taking the namespace into account.
     *
     * @param newAtt the attribute to set
     * @return the replaced attribute node, if any
     */
    @JsxFunction
    public HtmlUnitScriptable setAttributeNodeNS(final Attr newAtt) {
        try {
            final org.w3c.dom.Attr replaced = getDomNodeOrDie().setAttributeNodeNS(newAtt.getDomNodeOrDie());
            return replaced == null ? null : ((DomAttr) replaced).getScriptableObject();
        }
        catch (final org.w3c.dom.DOMException e) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(), e.getMessage(), e.code);
        }
    }

    /**
     * Returns a static {@link NodeList} of all descendant elements matching the given CSS selector(s).
     *
     * @param selectors the CSS selector(s)
     * @return the static node list of matching elements
     */
    @JsxFunction
    public NodeList querySelectorAll(final String selectors) {
        return querySelectorAllImpl(selectors, getDomNodeOrDie());
    }

    /**
     * Returns the first descendant element that matches the specified CSS selector,
     * or {@code null} if no matches are found.
     *
     * @param selectors the CSS selector(s)
     * @return the first matching element, or {@code null}
     */
    @JsxFunction
    public Node querySelector(final String selectors) {
        return querySelectorImpl(selectors, getDomNodeOrDie());
    }

    /**
     * Returns the value of the {@code class} attribute.
     *
     * @return the class name
     */
    @JsxGetter(propertyName = "className")
    public String getClassName_js() {
        return getDomNodeOrDie().getAttributeDirect("class");
    }

    /**
     * Sets the {@code class} attribute for this element.
     *
     * @param className the new class name
     */
    @JsxSetter(propertyName = "className")
    public void setClassName_js(final String className) {
        getDomNodeOrDie().setAttribute("class", className);
    }

    /**
     * Returns the {@code clientHeight} property.
     *
     * @return the {@code clientHeight} property
     */
    @JsxGetter
    public int getClientHeight() {
        if (isWithoutWindow()) {
            return 0;
        }

        final ComputedCssStyleDeclaration style = getWindow().getWebWindow().getComputedStyle(getDomNodeOrDie(), null);
        return style.getCalculatedHeight(false, true);
    }

    /**
     * Returns the {@code clientWidth} property.
     *
     * @return the {@code clientWidth} property
     */
    @JsxGetter
    public int getClientWidth() {
        if (isWithoutWindow()) {
            return 0;
        }

        final ComputedCssStyleDeclaration style = getWindow().getWebWindow().getComputedStyle(getDomNodeOrDie(), null);
        return style.getCalculatedWidth(false, true);
    }

    /**
     * Returns the {@code clientLeft} property.
     *
     * @return the {@code clientLeft} property
     */
    @JsxGetter
    public int getClientLeft() {
        if (isWithoutWindow()) {
            return 0;
        }

        final ComputedCssStyleDeclaration style = getWindow().getWebWindow().getComputedStyle(getDomNodeOrDie(), null);
        return style.getBorderLeftValue();
    }

    /**
     * Returns the {@code clientTop} property.
     *
     * @return the {@code clientTop} property
     */
    @JsxGetter
    public int getClientTop() {
        if (isWithoutWindow()) {
            return 0;
        }

        final ComputedCssStyleDeclaration style = getWindow().getWebWindow().getComputedStyle(getDomNodeOrDie(), null);
        return style.getBorderTopValue();
    }

    /**
     * Returns the attribute node with the given namespace URI and local name.
     *
     * @param namespaceURI the namespace URI
     * @param localName the local name of the attribute to retrieve
     * @return the specified attribute node, or {@code null} if not found
     */
    @JsxFunction
    public HtmlUnitScriptable getAttributeNodeNS(final String namespaceURI, final String localName) {
        final DomAttr attribute = getDomNodeOrDie().getAttributeNodeNS(namespaceURI, localName);
        return attribute == null ? null : attribute.getScriptableObject();
    }

    /**
     * Returns all descendant elements that have the specified class name(s).
     *
     * @param className the class name(s) to search for (space-separated)
     * @return all descendant elements with the specified class name(s)
     */
    @JsxFunction
    public HTMLCollection getElementsByClassName(final String className) {
        final DomElement elt = getDomNodeOrDie();
        final String[] classNames = CLASS_NAMES_SPLIT_PATTERN.split(className, 0);

        final HTMLCollection elements = new HTMLCollection(elt, true);

        elements.setIsMatchingPredicate(
                (Predicate<DomNode> & Serializable)
                node -> {
                    if (!(node instanceof DomElement)) {
                        return false;
                    }
                    String classAttribute = ((DomElement) node).getAttributeDirect("class");
                    if (!isAttributeDefined(classAttribute)) {
                        return false; // probably better performance as most elements won't have a class attribute
                    }

                    classAttribute = " " + classAttribute + " ";
                    for (final String aClassName : classNames) {
                        if (!classAttribute.contains(" " + aClassName + " ")) {
                            return false;
                        }
                    }
                    return true;
                });

        return elements;
    }

    /**
     * Returns a collection of {@link DOMRect} objects that describe the layout of the element's
     * content on screen. Each rectangle represents one line of the element's content.
     *
     * @return a {@link DOMRectList} describing the element's line boxes
     */
    @JsxFunction
    public DOMRectList getClientRects() {
        final TopLevel topScope = getTopLevelScope(getParentScope());
        final DOMRectList rectList = new DOMRectList();
        rectList.setParentScope(topScope);
        rectList.setPrototype(getPrototype(rectList.getClass()));

        if (!isDisplayNone() && getDomNodeOrDie().isAttachedToPage()) {
            final DOMRect rect = new DOMRect(0, 0, 1, 1);
            rect.setParentScope(topScope);
            rect.setPrototype(getPrototype(rect.getClass()));
            rectList.add(rect);
        }

        return rectList;
    }

    /**
     * Returns the attribute names of this element as an array of strings.
     * Returns an empty array if the element has no attributes.
     *
     * @return the attribute names as an array
     */
    @JsxFunction
    public Scriptable getAttributeNames() {
        final org.w3c.dom.NamedNodeMap attributes = getDomNodeOrDie().getAttributes();

        if (attributes.getLength() == 0) {
            return JavaScriptEngine.newArray(getParentScope(), 0);
        }

        final ArrayList<String> res = new ArrayList<>();
        for (int i = 0; i < attributes.getLength(); i++) {
            res.add(attributes.item(i).getNodeName());
        }

        return JavaScriptEngine.newArray(getParentScope(), res.toArray());
    }

    /**
     * Returns whether the {@code display} style of this element or any ancestor is {@code none}.
     *
     * @return {@code true} if the element or any ancestor has {@code display: none}
     */
    protected final boolean isDisplayNone() {
        // never rendered
        if (isWithoutWindow()) {
            return true;
        }

        Element element = this;
        while (element != null) {
            final CSSStyleDeclaration style = element.getWindow().getComputedStyle(element, null);
            final String display = style.getDisplay();
            if (DisplayStyle.NONE.value().equals(display)) {
                return true;
            }
            element = element.getParentElement();
        }
        return false;
    }

    /**
     * Inserts the given element at the specified position relative to this element.
     *
     * @param where specifies where to insert the element; one of {@code beforebegin},
     *        {@code afterbegin}, {@code beforeend}, or {@code afterend} (case-insensitive)
     * @param insertedElement the element to insert
     * @return the inserted element or {@code null} if the element should be placed beside this element
     *         and this element has no parent
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/insertAdjacentElement">MDN Documentation</a>
     */
    @JsxFunction
    public Node insertAdjacentElement(final String where, final Object insertedElement) {
        if (insertedElement instanceof Element element) {
            return insertAdjacent(where, element.getDomNodeOrDie()) ? element : null;
        }
        throw JavaScriptEngine.typeError(
                "Failed to execute 'insertAdjacentElement' on 'Element': parameter 2 is not of type 'Element'.");
    }

    /**
     * Inserts the given text at the specified position relative to this element.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method: the position (one of {@code beforebegin},
     *        {@code afterbegin}, {@code beforeend}, or {@code afterend}; case-insensitive) and the text to insert
     * @param function the function
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/insertAdjacentText">MDN Documentation</a>
     */
    @JsxFunction(length = 2)
    public static void insertAdjacentText(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (args.length < 2) {
            throw JavaScriptEngine.typeError("Failed to execute 'insertAdjacentText' on 'Element': "
                    + "2 arguments required, but only " + args.length + " present.");
        }

        final Element element = JavaScriptEngine.checkThis(thisObj, Element.class);
        final String where = JavaScriptEngine.toString(args[0]);
        final String text = JavaScriptEngine.toString(args[1]);
        element.insertAdjacent(where, new DomText(element.getDomNodeOrDie().getPage(), text));
    }

    /**
     * Inserts the given node at the specified position relative to this element.
     *
     * @param where specifies where to insert the node; one of {@code beforebegin},
     *        {@code afterbegin}, {@code beforeend}, or {@code afterend} (case-insensitive)
     * @param newNode the node to insert
     * @return {@code false} if the node should be placed beside this element and this element has no parent
     */
    private boolean insertAdjacent(final String where, final DomNode newNode) {
        final Object[] values = getInsertAdjacentLocation(where);
        if (values == null) {
            return false;
        }
        final DomNode node = (DomNode) values[0];
        final boolean append = ((Boolean) values[1]).booleanValue();

        if (append) {
            insertNode(node, newNode, null);
        }
        else {
            insertNode(node.getParentNode(), newNode, node);
        }
        return true;
    }

    /**
     * Returns the target node and insertion mode for the given adjacent position string.
     * Used by {@link #insertAdjacentHTMLImpl(String, String)} and {@link #insertAdjacent(String, DomNode)}.
     *
     * @param where specifies where to insert; one of {@code beforebegin},
     *        {@code afterbegin}, {@code beforeend}, or {@code afterend} (case-insensitive)
     * @return an array of [{@link DomNode} parentNode, {@link Boolean} append] or {@code null} if the
     *         position is beside this element and this element has no parent
     */
    private Object[] getInsertAdjacentLocation(final String where) {
        final DomNode currentNode = getDomNodeOrDie();
        final DomNode node;
        final boolean append;

        // compute the where and how the new nodes should be added
        if (POSITION_AFTER_BEGIN.equalsIgnoreCase(where)) {
            if (currentNode.getFirstChild() == null) {
                // new nodes should append to the children of current node
                node = currentNode;
                append = true;
            }
            else {
                // new nodes should be inserted before first child
                node = currentNode.getFirstChild();
                append = false;
            }
        }
        else if (POSITION_BEFORE_BEGIN.equalsIgnoreCase(where)) {
            if (currentNode.getParentNode() == null) {
                return null;
            }
            // new nodes should be inserted before current node
            node = currentNode;
            append = false;
        }
        else if (POSITION_BEFORE_END.equalsIgnoreCase(where)) {
            // new nodes should append to the children of current node
            node = currentNode;
            append = true;
        }
        else if (POSITION_AFTER_END.equalsIgnoreCase(where)) {
            if (currentNode.getParentNode() == null) {
                return null;
            }
            if (currentNode.getNextSibling() == null) {
                // new nodes should append to the children of parent node
                node = currentNode.getParentNode();
                append = true;
            }
            else {
                // new nodes should be inserted before current node's next sibling
                node = currentNode.getNextSibling();
                append = false;
            }
        }
        else {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "The value provided ('" + where + "') is not one of "
                        + "'beforebegin', 'afterbegin', 'beforeend', or 'afterend'.",
                    DOMException.SYNTAX_ERR);
        }

        if (append) {
            return new Object[] {node, Boolean.TRUE};
        }
        return new Object[] {node, Boolean.FALSE};
    }

    /**
     * Parses the given text as HTML or XML and inserts the resulting nodes at the specified position.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method: the position (one of {@code beforebegin},
     *        {@code afterbegin}, {@code beforeend}, or {@code afterend}; case-insensitive) and the
     *        HTML or XML text to parse and insert
     * @param function the function
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/insertAdjacentHTML">MDN Documentation</a>
     */
    @JsxFunction(length = 2)
    public static void insertAdjacentHTML(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (args.length < 2) {
            throw JavaScriptEngine.typeError("Failed to execute 'insertAdjacentHTML' on 'Element': "
                    + "2 arguments required, but only " + args.length + " present.");
        }

        final Element element = JavaScriptEngine.checkThis(thisObj, Element.class);
        final String position = JavaScriptEngine.toString(args[0]);
        final String text = JavaScriptEngine.toString(args[1]);
        element.insertAdjacentHTMLImpl(position, text);
    }

    /**
     * Parses the given text and inserts the resulting nodes at the specified position.
     *
     * @param position specifies where to insert the nodes; one of {@code beforebegin},
     *        {@code afterbegin}, {@code beforeend}, or {@code afterend} (case-insensitive)
     * @param text the HTML or XML text to parse and insert
     */
    private void insertAdjacentHTMLImpl(final String position, final String text) {
        final Object[] values = getInsertAdjacentLocation(position);
        final boolean isInside = POSITION_AFTER_BEGIN.equalsIgnoreCase(position)
                                    || POSITION_BEFORE_END.equalsIgnoreCase(position);
        final DomNode context = isInside ? getDomNodeOrDie() : getDomNodeOrDie().getParentNode();
        if (values == null || context instanceof SgmlPage) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "Failed to execute 'insertAdjacentHTML' on 'Element': The element has no parent.",
                    DOMException.NO_MODIFICATION_ALLOWED_ERR);
        }
        final DomNode domNode = (DomNode) values[0];
        final boolean append = ((Boolean) values[1]).booleanValue();

        // add the new nodes
        final DomNode proxyDomNode = new ProxyDomNode(domNode.getPage(), domNode, append);
        parseHtmlSnippet(proxyDomNode, context, text);
    }

    /**
     * Moves a given node inside this element as a direct child, before a given reference node.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method
     * @param function the function
     */
    @JsxFunction(length = 2)
    public static void moveBefore(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        moveBeforeImpl(thisObj, args, "Element");
    }

    /**
     * Parses the specified HTML source code and appends the resulting content at the specified target location.
     *
     * @param target the node indicating the position at which the parsed content should be placed
     * @param context the (future) parent of the parsed content; this defines the elements that are valid
     *        (e.g. {@code td} inside a {@code tr})
     * @param source the HTML code to parse
     */
    private static void parseHtmlSnippet(final DomNode target, final DomNode context, final String source) {
        try {
            final WebClient webClient = target.getPage().getWebClient();
            webClient.getPageCreator().getHtmlParser().parseFragment(webClient, target,
                    context instanceof DomElement ? context : target, source, false);
        }
        catch (final IOException | SAXException e) {
            LoggerFactory.getLogger(HtmlElement.class)
                    .error("Unexpected exception occurred while parsing HTML snippet", e);
            throw JavaScriptEngine.reportRuntimeError("Unexpected exception occurred while parsing HTML snippet: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Returns the contents of this node as HTML, ignoring shadow DOM parameters as shadow DOM is not supported.
     *
     * @return the contents of this node as HTML
     */
    @JsxFunction
    public String getHTML() {
        // ignore the params because we have no shadow dom support so far
        return getInnerHTML();
    }

    /**
     * Returns the {@code innerHTML} of this element.
     *
     * @return the contents of this node as HTML
     */
    @JsxGetter
    public String getInnerHTML() {
        try {
            DomNode domNode = getDomNodeOrDie();
            if (this instanceof HTMLTemplateElement) {
                domNode = ((HtmlTemplate) getDomNodeOrDie()).getContent();
            }
            return getInnerHTML(domNode);
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.typeError(e.getMessage(), e);
        }
    }

    /**
     * Replaces all child elements of this element with the supplied HTML value.
     *
     * @param value the new HTML content for this element
     */
    @JsxSetter
    public void setInnerHTML(final Object value) {
        final DomElement domNode;
        try {
            domNode = getDomNodeOrDie();
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.typeError(e.getMessage(), e);
        }

        String html = null;
        if (value != null) {
            html = JavaScriptEngine.toString(value);
            if (StringUtils.isEmptyString(html)) {
                html = null;
            }
        }

        try {
            domNode.setInnerHtml(html);
        }
        catch (final IOException | SAXException e) {
            LoggerFactory.getLogger(HtmlElement.class)
                    .error("Unexpected exception occurred while parsing HTML snippet", e);
            throw JavaScriptEngine.reportRuntimeError("Unexpected exception occurred while parsing HTML snippet: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Helper for {@code getInnerHTML}, reusable by {@code HTMLTemplateElement}.
     *
     * @param domNode the node to serializep
     * @return the contents of this node as HTML
     */
    protected String getInnerHTML(final DomNode domNode) {
        if (isXmlSerialization(domNode)) {
            if ((domNode instanceof HtmlScript || domNode instanceof HtmlStyle)
                    && getBrowserVersion().hasFeature(JS_INNER_HTML_XHTML_RAW_SCRIPT_STYLE)) {
                return domNode.getTextContent();
            }
            return XmlMarkupSerializer.serializeChildren(domNode, getBrowserVersion());
        }

        if (isEndTagForbidden() && getBrowserVersion().hasFeature(JS_INNER_HTML_VOID_ELEMENT_EMPTY)) {
            return "";
        }

        final StringBuilder buf = new StringBuilder();

        final String tagName = getTagName();
        final boolean isPlain = "SCRIPT".equals(tagName) || "STYLE".equals(tagName);

        final TextEscape mode = domNode.getPage() instanceof XHtmlPage ? TextEscape.XML : TextEscape.HTML;
        final boolean rawText = domNode instanceof DomElement e && mode == TextEscape.HTML && isRawTextElement(e);

        // we can't rely on DomNode.asXml because it adds indentation and new lines
        printChildren(buf, domNode, !isPlain, isPlain || rawText ? TextEscape.NONE : mode);
        return buf.toString();
    }

    /**
     * Checks if the XML serialization has to be used for the given node
     * (the node is part of an XHTML or XML document).
     *
     * @param domNode the node to check
     * @return true if the XML serialization has to be used
     */
    private static boolean isXmlSerialization(final DomNode domNode) {
        final SgmlPage page = domNode.getPage();
        return page instanceof XHtmlPage || page instanceof XmlPage;
    }

    /**
     * HTML serialization writes the text children of these elements as is.
     */
    private static boolean isRawTextElement(final DomElement element) {
        if (!(element instanceof HtmlElement) || element.getPage() instanceof XHtmlPage) {
            return false; // svg/math elements and XML serialization always escape
        }
        return switch (element.getLocalName()) {
            case "iframe", "xmp", "noembed", "noframes", "plaintext" -> true;
            case "noscript" -> element.getPage().getWebClient().isJavaScriptEnabled();
            default -> false;
        };
    }

    /**
     * Returns the {@code outerHTML} of this element, including the element's own tags.
     *
     * @return the contents of this node as HTML, including the opening and closing tags
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/outerHTML">MDN Documentation</a>
     */
    @JsxGetter
    public String getOuterHTML() {
        final DomNode domNode = getDomNodeOrDie();
        if (isXmlSerialization(domNode)) {
            return XmlMarkupSerializer.serialize(domNode, getBrowserVersion());
        }

        final StringBuilder buf = new StringBuilder();
        // we can't rely on DomNode.asXml because it adds indentation and new lines
        printNode(buf, getDomNodeOrDie(), true, TextEscape.HTML);
        return buf.toString();
    }

    /**
     * Replaces this element (including all child elements) with the supplied HTML value.
     *
     * @param value the new HTML to replace this element
     */
    @JsxSetter
    public void setOuterHTML(final Object value) {
        final DomNode domNode = getDomNodeOrDie();
        final DomNode parent = domNode.getParentNode();
        if (parent == null) {
            return;
        }
        if (parent instanceof SgmlPage) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "Failed to set the 'outerHTML' property on 'Element': "
                        + "This element's parent is of type '#document', which is not an element node.",
                    DOMException.NO_MODIFICATION_ALLOWED_ERR);
        }

        if (value == null) {
            domNode.remove();
            return;
        }

        final String valueStr = JavaScriptEngine.toString(value);
        if (valueStr.isEmpty()) {
            domNode.remove();
            return;
        }

        final DomNode nextSibling = domNode.getNextSibling();
        domNode.remove();

        final DomNode target;
        final boolean append;
        if (nextSibling != null) {
            target = nextSibling;
            append = false;
        }
        else {
            target = parent;
            append = true;
        }

        final DomNode proxyDomNode = new ProxyDomNode(target.getPage(), target, append);
        parseHtmlSnippet(proxyDomNode, parent, valueStr);
    }

    protected final void printChildren(final StringBuilder builder, final DomNode node,
            final boolean html, final TextEscape escape) {
        if (node instanceof HtmlTemplate template) {
            for (final DomNode child : template.getContent().getChildren()) {
                printNode(builder, child, html, escape);
            }
            return;
        }
        for (final DomNode child : node.getChildren()) {
            printNode(builder, child, html, escape);
        }
    }

    /**
     * Serializes the children of the given node to the provided builder.
     *
     * @param builder the builder to write to
     * @param node the node whose children are to be serialized
     * @param html whether to use HTML serialization
     * @param escape whether to use HTML escaping
     */
    protected void printNode(final StringBuilder builder, final DomNode node,
            final boolean html, final TextEscape escape) {
        if (node instanceof DomComment) {
            if (html) {
                // Remove whitespace sequences.
                final String s = PRINT_NODE_PATTERN.matcher(node.getNodeValue()).replaceAll(" ");
                builder.append("<!--").append(s).append("-->");
            }
        }
        else if (node instanceof DomCDataSection) {
            builder.append("<![CDATA[").append(node.getNodeValue()).append("]]>");
        }
        else if (node instanceof DomProcessingInstruction pi) {
            builder.append("<?")
                    .append(pi.getTarget())
                    .append(' ')
                    .append(pi.getData())
                    .append(getBrowserVersion().hasFeature(JS_INNER_HTML_PROCESSING_INSTRUCTION_NO_QUESTION_MARK)
                            ? ">" : "?>");
        }
        else if (node instanceof DomCharacterData) {
            String s = node.getNodeValue();
            if (html) {
                s = switch (escape) {
                    case HTML -> XmlUtils.escapeHtmlText(s);
                    case XML -> XmlUtils.escapeXmlText(s);   // & < > only, nbsp stays as is
                    case NONE -> s;
                };
            }
            builder.append(s);
        }
        else if (html) {
            final DomElement element = (DomElement) node;
            final Element scriptObject = node.getScriptableObject();
            final String tag = serializationTagName(element);

            Element htmlElement = null;
            if (scriptObject instanceof HTMLElement) {
                htmlElement = scriptObject;
            }
            final boolean xmlSerialization = node.getPage() instanceof XHtmlPage
                    || node.getPage() instanceof XmlPage;
            builder.append('<').append(tag);
            for (final DomAttr attr : element.getAttributesMap().values()) {
                if (!attr.getSpecified()) {
                    continue;
                }

                final String name = attr.getName();
                final String value = xmlSerialization
                        ? XmlUtils.escapeXmlAttributeValue(attr.getValue())
                        : XmlUtils.escapeHtmlAttributeValue(attr.getValue());
                builder.append(' ').append(name).append("=\"").append(value).append('\"');
            }
            builder.append('>');

            if (htmlElement != null && htmlElement.isEndTagForbidden()) {
                // void element: neither children nor an end tag are serialized
                return;
            }

            // Add the children.
            final TextEscape mode = node.getPage() instanceof XHtmlPage ? TextEscape.XML : TextEscape.HTML;
            final boolean rawTextHost = scriptObject instanceof HTMLScriptElement
                    || scriptObject instanceof HTMLStyleElement;

            // in XML documents script and style are ordinary elements for the serializer
            final boolean isHtml = mode == TextEscape.XML || !rawTextHost;
            final TextEscape childEscape = !isHtml || (mode == TextEscape.HTML && isRawTextElement(element))
                    ? TextEscape.NONE
                    : mode;
            printChildren(builder, node, isHtml, childEscape);
            builder.append("</").append(tag).append('>');
        }
        else {
            if (node instanceof HtmlElement element) {
                if (StringUtils.equalsChar('p', element.getTagName())) {
                    int i = builder.length() - 1;
                    while (i >= 0 && Character.isWhitespace(builder.charAt(i))) {
                        i--;
                    }
                    builder.setLength(i + 1);
                    builder.append('\n');
                }
                if (!"script".equals(element.getTagName())) {
                    printChildren(builder, node, html, escape);
                }
            }
        }
    }

    /**
     * Returns the tag name used by the HTML serialization.
     * <p>This is the name the element was created with (e.g. 'foreignObject' or 'x:y'
     * from createElement('x:y')). HtmlUnit maps some names to other elements
     * (e.g. 'image' to an img element); in this case the qualified name differs and we use
     * the original local name.</p>
     *
     * @param element the element
     * @return the tag name
     */
    private static String serializationTagName(final DomElement element) {
        final String prefix = element.getPrefix();
        final String name = prefix == null ? element.getLocalName() : prefix + ":" + element.getLocalName();
        final String qualifiedName = element.getQualifiedName();
        if (qualifiedName != null && qualifiedName.equalsIgnoreCase(name)) {
            return qualifiedName;
        }
        return name;
    }

    /**
     * Returns whether the end tag is forbidden for this element.
     *
     * @return whether the end tag is forbidden
     * @see <a href="http://www.w3.org/TR/html4/index/elements.html">HTML 4 specs</a>
     */
    protected boolean isEndTagForbidden() {
        return false;
    }

    /**
     * Returns the element ID.
     *
     * @return the ID of this element
     */
    @JsxGetter
    public String getId() {
        return getDomNodeOrDie().getId();
    }

    /**
     * Sets the ID of this element.
     *
     * @param newId the new ID value for this element
     */
    @JsxSetter
    public void setId(final String newId) {
        getDomNodeOrDie().setId(newId);
    }

    /**
     * Removes the specified attribute node from this element.
     *
     * @param attribute the attribute node to remove
     * @return the removed attribute node
     */
    @JsxFunction
    public Attr removeAttributeNode(final Attr attribute) {
        try {
            getDomNodeOrDie().removeAttributeNode(attribute.getDomNodeOrDie());
            return attribute;
        }
        catch (final org.w3c.dom.DOMException e) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(), e.getMessage(), e.code);
        }
    }

    /**
     * Returns the {@code scrollTop} value for this element.
     *
     * @return the {@code scrollTop} value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/scrollTop">MDN Documentation</a>
     */
    @JsxGetter
    public int getScrollTop() {
        // It's easier to perform these checks and adjustments in the getter, rather than in the setter,
        // because modifying the CSS style of the element is supposed to affect the attribute value.
        if (scrollTop_ < 0) {
            scrollTop_ = 0;
        }
        else if (scrollTop_ > 0) {
            final ComputedCssStyleDeclaration style =
                    getWindow().getWebWindow().getComputedStyle(getDomNodeOrDie(), null);
            if (!style.isScrollable(false)) {
                scrollTop_ = 0;
            }
        }
        return scrollTop_;
    }

    /**
     * Sets the {@code scrollTop} value for this element.
     *
     * @param scroll the new {@code scrollTop} value
     */
    @JsxSetter
    public void setScrollTop(final int scroll) {
        scrollTop_ = scroll;
    }

    /**
     * Returns the {@code scrollLeft} value for this element.
     *
     * @return the {@code scrollLeft} value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/scrollLeft">MDN Documentation</a>
     */
    @JsxGetter
    public int getScrollLeft() {
        // It's easier to perform these checks and adjustments in the getter, rather than in the setter,
        // because modifying the CSS style of the element is supposed to affect the attribute value.
        if (scrollLeft_ < 0) {
            scrollLeft_ = 0;
        }
        else if (scrollLeft_ > 0) {
            final ComputedCssStyleDeclaration style =
                    getWindow().getWebWindow().getComputedStyle(getDomNodeOrDie(), null);
            if (!style.isScrollable(true)) {
                scrollLeft_ = 0;
            }
        }
        return scrollLeft_;
    }

    /**
     * Sets the {@code scrollLeft} value for this element.
     *
     * @param scroll the new {@code scrollLeft} value
     */
    @JsxSetter
    public void setScrollLeft(final int scroll) {
        scrollLeft_ = scroll;
    }

    /**
     * Returns the {@code scrollHeight} for this element.
     * Currently returns the same value as {@link #getClientHeight()}.
     *
     * @return the scroll height
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/scrollHeight">MDN Documentation</a>
     */
    @JsxGetter
    public int getScrollHeight() {
        return getClientHeight();
    }

    /**
     * Returns the {@code scrollWidth} for this element.
     * Currently returns the same value as {@link #getClientWidth()}.
     *
     * @return the scroll width
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/scrollWidth">MDN Documentation</a>
     */
    @JsxGetter
    public int getScrollWidth() {
        return getClientWidth();
    }

    /**
     * Returns the style object for this element.
     *
     * @return the style object for this element
     */
    protected CSSStyleDeclaration getStyle() {
        return style_;
    }

    /**
     * Sets the CSS text for this element's inline style.
     *
     * @param style the new CSS style text
     */
    protected void setStyle(final String style) {
        getStyle().setCssText(style);
    }

    /**
     * Scrolls to a particular set of coordinates inside this element.
     *
     * @param x the horizontal pixel value to scroll to
     * @param y the vertical pixel value to scroll to
     */
    @JsxFunction(length = 0)
    public void scroll(final Scriptable x, final Scriptable y) {
        scrollTo(x, y);
    }

    /**
     * Scrolls the element by the given amount.
     *
     * @param x the horizontal pixel value to scroll by
     * @param y the vertical pixel value to scroll by
     */
    @JsxFunction(length = 0)
    public void scrollBy(final Scriptable x, final Scriptable y) {
        int xOff = 0;
        int yOff = 0;
        if (y != null) {
            xOff = JavaScriptEngine.toInt32(x);
            yOff = JavaScriptEngine.toInt32(y);
        }
        else {
            if (!(x instanceof NativeObject)) {
                throw JavaScriptEngine.typeError("eee");
            }
            if (x.has("left", x)) {
                xOff = JavaScriptEngine.toInt32(x.get("left", x));
            }
            if (x.has("top", x)) {
                yOff = JavaScriptEngine.toInt32(x.get("top", x));
            }
        }

        setScrollLeft(getScrollLeft() + xOff);
        setScrollTop(getScrollTop() + yOff);

        fireScrollEvent(this);
    }

    private void fireScrollEvent(final Node node) {
        final Event event;
        if (getBrowserVersion().hasFeature(EVENT_SCROLL_UIEVENT)) {
            event = new UIEvent(node, Event.TYPE_SCROLL);
        }
        else {
            event = new Event(node, Event.TYPE_SCROLL);
            event.setCancelable(false);
        }
        event.setBubbles(false);
        node.fireEvent(event);
    }

    private void fireScrollEvent(final Window window) {
        final Event event;
        if (getBrowserVersion().hasFeature(EVENT_SCROLL_UIEVENT)) {
            event = new UIEvent(window.getDocument(), Event.TYPE_SCROLL);
        }
        else {
            event = new Event(window.getDocument(), Event.TYPE_SCROLL);
            event.setCancelable(false);
        }
        window.fireEvent(event);
    }

    /**
     * Scrolls to a particular set of coordinates inside this element.
     *
     * @param x the horizontal pixel value to scroll to
     * @param y the vertical pixel value to scroll to
     */
    @JsxFunction(length = 0)
    public void scrollTo(final Scriptable x, final Scriptable y) {
        int xOff;
        int yOff;
        if (y != null) {
            xOff = JavaScriptEngine.toInt32(x);
            yOff = JavaScriptEngine.toInt32(y);
        }
        else {
            if (!(x instanceof NativeObject)) {
                throw JavaScriptEngine.typeError("eee");
            }

            xOff = getScrollLeft();
            yOff = getScrollTop();
            if (x.has("left", x)) {
                xOff = JavaScriptEngine.toInt32(x.get("left", x));
            }
            if (x.has("top", x)) {
                yOff = JavaScriptEngine.toInt32(x.get("top", x));
            }
        }

        setScrollLeft(xOff);
        setScrollTop(yOff);

        fireScrollEvent(this);
    }

    /**
     * Scrolls the element into the visible area of the browser window.
     * This implementation triggers the scroll event but does not actually scroll
     * (headless environment).
     */
    @JsxFunction
    public void scrollIntoView() {
        // do nothing at the moment, only trigger the scroll event

        // we do not really handle scrollable elements (we are headless)
        // we trigger the event for the whole parent tree (to inform all)
        Node parent = getParent();
        while (parent != null) {
            if (parent instanceof HTMLElement) {
                fireScrollEvent(parent);
            }

            parent = parent.getParent();
        }
        fireScrollEvent(getWindow());
    }

    /**
     * Captures the pointer, the following events of this pointer are dispatched to this element
     * until the button is released.
     *
     * @param pointerId the id of the pointer
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/setPointerCapture">MDN Documentation</a>
     */
    @JsxFunction
    public void setPointerCapture(final int pointerId) {
        checkPointerId("setPointerCapture", pointerId);
        final DomElement element = getDomNodeOrDie();
        if (!element.isAttachedToPage()) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "Failed to execute 'setPointerCapture' on 'Element': The element is not connected.",
                    DOMException.INVALID_STATE_ERR);
        }
        element.setPointerCapture();
    }

    /**
     * Stops the capturing of the pointer started with {@link #setPointerCapture(int)}.
     *
     * @param pointerId the id of the pointer
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/releasePointerCapture">
     *     MDN Documentation</a>
     */
    @JsxFunction
    public void releasePointerCapture(final int pointerId) {
        checkPointerId("releasePointerCapture", pointerId);
        getDomNodeOrDie().releasePointerCapture();
    }

    /**
     * Returns whether this element captures the pointer.
     *
     * @param pointerId the id of the pointer
     * @return {@code true} if this element captures the pointer
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/hasPointerCapture">MDN Documentation</a>
     */
    @JsxFunction
    public boolean hasPointerCapture(final int pointerId) {
        return pointerId == PointerEvent.POINTER_ID_MOUSE && getDomNodeOrDie().hasPointerCapture();
    }

    private void checkPointerId(final String method, final int pointerId) {
        if (pointerId != PointerEvent.POINTER_ID_MOUSE) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "Failed to execute '" + method + "' on 'Element': No active pointer with the given id is found.",
                    DOMException.NOT_FOUND_ERR);
        }
    }

    /**
     * Scrolls the element into the visible area if needed.
     * This is a no-op implementation.
     */
    @JsxFunction({CHROME, EDGE})
    public void scrollIntoViewIfNeeded() {
        /* do nothing at the moment */
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public String getPrefix() {
        return super.getPrefix();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public String getLocalName() {
        return super.getLocalName();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public String getNamespaceURI() {
        return super.getNamespaceURI();
    }

    /**
     * Returns the {@code onbeforecopy} event handler for this element.
     *
     * @return the {@code onbeforecopy} event handler for this element
     */
    @JsxGetter({CHROME, EDGE})
    public Function getOnbeforecopy() {
        return getEventHandler(Event.TYPE_BEFORECOPY);
    }

    /**
     * Sets the {@code onbeforecopy} event handler for this element.
     *
     * @param onbeforecopy the {@code onbeforecopy} event handler for this element
     */
    @JsxSetter({CHROME, EDGE})
    public void setOnbeforecopy(final Object onbeforecopy) {
        setEventHandler(Event.TYPE_BEFORECOPY, onbeforecopy);
    }

    /**
     * Returns the {@code onbeforecut} event handler for this element.
     *
     * @return the {@code onbeforecut} event handler for this element
     */
    @JsxGetter({CHROME, EDGE})
    public Function getOnbeforecut() {
        return getEventHandler(Event.TYPE_BEFORECUT);
    }

    /**
     * Sets the {@code onbeforecut} event handler for this element.
     *
     * @param onbeforecut the {@code onbeforecut} event handler for this element
     */
    @JsxSetter({CHROME, EDGE})
    public void setOnbeforecut(final Object onbeforecut) {
        setEventHandler(Event.TYPE_BEFORECUT, onbeforecut);
    }

    /**
     * Returns the {@code onbeforepaste} event handler for this element.
     *
     * @return the {@code onbeforepaste} event handler for this element
     */
    @JsxGetter({CHROME, EDGE})
    public Function getOnbeforepaste() {
        return getEventHandler(Event.TYPE_BEFOREPASTE);
    }

    /**
     * Sets the {@code onbeforepaste} event handler for this element.
     *
     * @param onbeforepaste the {@code onbeforepaste} event handler for this element
     */
    @JsxSetter({CHROME, EDGE})
    public void setOnbeforepaste(final Object onbeforepaste) {
        setEventHandler(Event.TYPE_BEFOREPASTE, onbeforepaste);
    }

    /**
     * Returns the {@code onsearch} event handler for this element.
     *
     * @return the {@code onsearch} event handler for this element
     */
    @JsxGetter({CHROME, EDGE})
    public Function getOnsearch() {
        return getEventHandler(Event.TYPE_SEARCH);
    }

    /**
     * Sets the {@code onsearch} event handler for this element.
     *
     * @param onsearch the {@code onsearch} event handler for this element
     */
    @JsxSetter({CHROME, EDGE})
    public void setOnsearch(final Object onsearch) {
        setEventHandler(Event.TYPE_SEARCH, onsearch);
    }

    /**
     * Returns the {@code onwebkitfullscreenchange} event handler for this element.
     *
     * @return the {@code onwebkitfullscreenchange} event handler for this element
     */
    @JsxGetter({CHROME, EDGE})
    public Function getOnwebkitfullscreenchange() {
        return getEventHandler(Event.TYPE_WEBKITFULLSCREENCHANGE);
    }

    /**
     * Sets the {@code onwebkitfullscreenchange} event handler for this element.
     *
     * @param onwebkitfullscreenchange the {@code onwebkitfullscreenchange} event handler for this element
     */
    @JsxSetter({CHROME, EDGE})
    public void setOnwebkitfullscreenchange(final Object onwebkitfullscreenchange) {
        setEventHandler(Event.TYPE_WEBKITFULLSCREENCHANGE, onwebkitfullscreenchange);
    }

    /**
     * Returns the {@code onwebkitfullscreenerror} event handler for this element.
     *
     * @return the {@code onwebkitfullscreenerror} event handler for this element
     */
    @JsxGetter({CHROME, EDGE})
    public Function getOnwebkitfullscreenerror() {
        return getEventHandler(Event.TYPE_WEBKITFULLSCREENERROR);
    }

    /**
     * Sets the {@code onwebkitfullscreenerror} event handler for this element.
     *
     * @param onwebkitfullscreenerror the {@code onwebkitfullscreenerror} event handler for this element
     */
    @JsxSetter({CHROME, EDGE})
    public void setOnwebkitfullscreenerror(final Object onwebkitfullscreenerror) {
        setEventHandler(Event.TYPE_WEBKITFULLSCREENERROR, onwebkitfullscreenerror);
    }

    /**
     * Returns the {@code onwheel} event handler for this element.
     *
     * @return the {@code onwheel} event handler for this element
     */
    public Function getOnwheel() {
        return getEventHandler(Event.TYPE_WHEEL);
    }

    /**
     * Sets the {@code onwheel} event handler for this element.
     *
     * @param onwheel the {@code onwheel} event handler for this element
     */
    public void setOnwheel(final Object onwheel) {
        setEventHandler(Event.TYPE_WHEEL, onwheel);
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
     * Sets mouse capture to the object that belongs to the current document.
     * This is a mock implementation.
     *
     * @param retargetToElement if {@code true}, all events are targeted directly to this element;
     *        if {@code false}, events can also fire at descendants of this element
     */
    @JsxFunction({FF, FF_ESR})
    public void setCapture(final boolean retargetToElement) {
        // empty
    }

    /**
     * Releases mouse capture from the object in the current document.
     * This is a mock implementation.
     */
    @JsxFunction({FF, FF_ESR})
    public void releaseCapture() {
        // nothing to do
    }

    /**
     * Inserts a set of {@link Node} or {@code DOMString} objects in the children list of this node's parent,
     * just before this node.
     *
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     */
    @JsxFunction(length = 0)
    public static void before(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        beforeImpl(thisObj, args);
    }

    /**
     * Inserts a set of {@link Node} or {@code DOMString} objects in the children list of this node's parent,
     * just after this node.
     *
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
     * Replaces this node with a set of {@link Node} or {@code DOMString} objects.
     *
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

    /**
     * Returns {@code true} if the element would be selected by the specified CSS selector string.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method
     * @param function the function
     * @return {@code true} if the element matches the selector
     */
    @JsxFunction
    public static boolean matches(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof Element thisElement)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }

        if (args.length < 1) {
            throw JavaScriptEngine.typeError("1 argument required, but only 0 present.");
        }
        final String selectorString = JavaScriptEngine.toString(args[0]);
        try {
            final DomNode domNode = thisElement.getDomNodeOrNull();
            return domNode != null && ((DomElement) domNode).matches(selectorString, domNode);
        }
        catch (final CSSException e) {
            throw JavaScriptEngine.asJavaScriptException(
                    (HtmlUnitScriptable) getGlobalThis(scope),
                    "An invalid or illegal selector was specified (selector: '"
                            + selectorString + "' error: " + e.getMessage() + ").",
                    DOMException.SYNTAX_ERR, e);
        }
    }

    /**
     * Returns {@code true} if the element would be selected by the specified CSS selector string.
     * Firefox-specific alias for {@link #matches}.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method
     * @param function the function
     * @return {@code true} if the element matches the selector
     */
    @JsxFunction({FF, FF_ESR})
    public static boolean mozMatchesSelector(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        return matches(context, scope, thisObj, args, function);
    }

    /**
     * Returns {@code true} if the element would be selected by the specified CSS selector string.
     * WebKit-specific alias for {@link #matches}.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method
     * @param function the function
     * @return {@code true} if the element matches the selector
     */
    @JsxFunction
    public static boolean webkitMatchesSelector(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        return matches(context, scope, thisObj, args, function);
    }

    /**
     * Traverses this element and its ancestors until it finds a node that matches the specified CSS selector.
     *
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     * @return the closest matching ancestor element, or {@code null} if none found
     */
    @JsxFunction
    public static Element closest(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof Element thisElement)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }

        if (args.length < 1) {
            throw JavaScriptEngine.typeError("1 argument required, but only 0 present.");
        }
        final String selectorString = JavaScriptEngine.toString(args[0]);
        try {
            final DomNode domNode = thisElement.getDomNodeOrNull();
            if (domNode == null) {
                return null;
            }
            final DomElement elem = domNode.closest(selectorString);
            if (elem == null) {
                return null;
            }
            return elem.getScriptableObject();
        }
        catch (final CSSException e) {
            throw JavaScriptEngine.syntaxError(
                    "An invalid or illegal selector was specified (selector: '"
                    + selectorString + "' error: " + e.getMessage() + ").", e);
        }
    }

    /**
     * Toggles a Boolean attribute on this element. If {@code force} is {@code true}, adds
     * the attribute. If {@code force} is {@code false}, removes the attribute.
     * If {@code force} is not specified, the attribute is toggled.
     *
     * @param name the name of the attribute to toggle; automatically converted to lower-case for HTML elements
     * @param force if {@code true}, adds the attribute; if {@code false}, removes it
     * @return {@code true} if the attribute is present after the call, {@code false} otherwise
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/toggleAttribute">MDN Documentation</a>
     */
    @JsxFunction(length = 1)
    public boolean toggleAttribute(final String name, final Object force) {
        if (JavaScriptEngine.isUndefined(force)) {
            if (hasAttribute(name)) {
                removeAttribute(name);
                return false;
            }
            setAttribute(name, "");
            return true;
        }
        if (JavaScriptEngine.toBoolean(force)) {
            setAttribute(name, "");
            return true;
        }
        removeAttribute(name);
        return false;
    }

    /**
     * Inserts a set of {@link Node} objects or string objects after the last child of this element.
     * String objects are inserted as equivalent {@code Text} nodes.
     *
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     */
    @JsxFunction(length = 0)
    public static void append(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof Element)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }

        appendImpl(thisObj, args);
    }

    /**
     * Inserts a set of {@link Node} objects or string objects before the first child of this element.
     * String objects are inserted as equivalent {@code Text} nodes.
     *
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     */
    @JsxFunction(length = 0)
    public static void prepend(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof Element)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }

        prependImpl(thisObj, args);
    }

    /**
     * Replaces the existing children of this element with a specified new set of children.
     * These can be string or {@link Node} objects.
     *
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     */
    @JsxFunction(length = 0)
    public static void replaceChildren(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof Element)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }

        replaceChildrenImpl(thisObj, args);
    }

    /**
     * Returns the value of an attribute for the properties reflecting a missing attribute as {@code null}.
     *
     * @param name the name of the attribute
     * @return the value or {@code null}
     */
    protected String getNullableAttribute(final String name) {
        final DomElement element = getDomNodeOrDie();
        return element.hasAttribute(name) ? element.getAttributeDirect(name) : null;
    }

    /**
     * Sets the value of an attribute; {@code null} and {@code undefined} are removing the attribute.
     *
     * @param name the name of the attribute
     * @param value the new value
     */
    protected void setNullableAttribute(final String name, final Object value) {
        if (value == null || JavaScriptEngine.isUndefined(value)) {
            getDomNodeOrDie().removeAttribute(name);
            return;
        }
        getDomNodeOrDie().setAttribute(name, JavaScriptEngine.toString(value));
    }

    /**
     * Returns the {@code ariaAtomic} property.
     *
     * @return the value of the {@code aria-atomic} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaAtomic">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaAtomic() {
        return getNullableAttribute("aria-atomic");
    }

    /**
     * Sets the {@code ariaAtomic} property.
     *
     * @param ariaAtomic the new value
     */
    @JsxSetter
    public void setAriaAtomic(final Object ariaAtomic) {
        setNullableAttribute("aria-atomic", ariaAtomic);
    }

    /**
     * Returns the {@code ariaAutoComplete} property.
     *
     * @return the value of the {@code aria-autocomplete} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaAutoComplete">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaAutoComplete() {
        return getNullableAttribute("aria-autocomplete");
    }

    /**
     * Sets the {@code ariaAutoComplete} property.
     *
     * @param ariaAutoComplete the new value
     */
    @JsxSetter
    public void setAriaAutoComplete(final Object ariaAutoComplete) {
        setNullableAttribute("aria-autocomplete", ariaAutoComplete);
    }

    /**
     * Returns the {@code ariaBrailleLabel} property.
     *
     * @return the value of the {@code aria-braillelabel} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaBrailleLabel">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaBrailleLabel() {
        return getNullableAttribute("aria-braillelabel");
    }

    /**
     * Sets the {@code ariaBrailleLabel} property.
     *
     * @param ariaBrailleLabel the new value
     */
    @JsxSetter
    public void setAriaBrailleLabel(final Object ariaBrailleLabel) {
        setNullableAttribute("aria-braillelabel", ariaBrailleLabel);
    }

    /**
     * Returns the {@code ariaBrailleRoleDescription} property.
     *
     * @return the value of the {@code aria-brailleroledescription} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaBrailleRoleDescription">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaBrailleRoleDescription() {
        return getNullableAttribute("aria-brailleroledescription");
    }

    /**
     * Sets the {@code ariaBrailleRoleDescription} property.
     *
     * @param ariaBrailleRoleDescription the new value
     */
    @JsxSetter
    public void setAriaBrailleRoleDescription(final Object ariaBrailleRoleDescription) {
        setNullableAttribute("aria-brailleroledescription", ariaBrailleRoleDescription);
    }

    /**
     * Returns the {@code ariaBusy} property.
     *
     * @return the value of the {@code aria-busy} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaBusy">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaBusy() {
        return getNullableAttribute("aria-busy");
    }

    /**
     * Sets the {@code ariaBusy} property.
     *
     * @param ariaBusy the new value
     */
    @JsxSetter
    public void setAriaBusy(final Object ariaBusy) {
        setNullableAttribute("aria-busy", ariaBusy);
    }

    /**
     * Returns the {@code ariaChecked} property.
     *
     * @return the value of the {@code aria-checked} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaChecked">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaChecked() {
        return getNullableAttribute("aria-checked");
    }

    /**
     * Sets the {@code ariaChecked} property.
     *
     * @param ariaChecked the new value
     */
    @JsxSetter
    public void setAriaChecked(final Object ariaChecked) {
        setNullableAttribute("aria-checked", ariaChecked);
    }

    /**
     * Returns the {@code ariaColCount} property.
     *
     * @return the value of the {@code aria-colcount} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaColCount">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaColCount() {
        return getNullableAttribute("aria-colcount");
    }

    /**
     * Sets the {@code ariaColCount} property.
     *
     * @param ariaColCount the new value
     */
    @JsxSetter
    public void setAriaColCount(final Object ariaColCount) {
        setNullableAttribute("aria-colcount", ariaColCount);
    }

    /**
     * Returns the {@code ariaColIndex} property.
     *
     * @return the value of the {@code aria-colindex} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaColIndex">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaColIndex() {
        return getNullableAttribute("aria-colindex");
    }

    /**
     * Sets the {@code ariaColIndex} property.
     *
     * @param ariaColIndex the new value
     */
    @JsxSetter
    public void setAriaColIndex(final Object ariaColIndex) {
        setNullableAttribute("aria-colindex", ariaColIndex);
    }

    /**
     * Returns the {@code ariaColIndexText} property.
     *
     * @return the value of the {@code aria-colindextext} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaColIndexText">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaColIndexText() {
        return getNullableAttribute("aria-colindextext");
    }

    /**
     * Sets the {@code ariaColIndexText} property.
     *
     * @param ariaColIndexText the new value
     */
    @JsxSetter
    public void setAriaColIndexText(final Object ariaColIndexText) {
        setNullableAttribute("aria-colindextext", ariaColIndexText);
    }

    /**
     * Returns the {@code ariaColSpan} property.
     *
     * @return the value of the {@code aria-colspan} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaColSpan">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaColSpan() {
        return getNullableAttribute("aria-colspan");
    }

    /**
     * Sets the {@code ariaColSpan} property.
     *
     * @param ariaColSpan the new value
     */
    @JsxSetter
    public void setAriaColSpan(final Object ariaColSpan) {
        setNullableAttribute("aria-colspan", ariaColSpan);
    }

    /**
     * Returns the {@code ariaCurrent} property.
     *
     * @return the value of the {@code aria-current} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaCurrent">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaCurrent() {
        return getNullableAttribute("aria-current");
    }

    /**
     * Sets the {@code ariaCurrent} property.
     *
     * @param ariaCurrent the new value
     */
    @JsxSetter
    public void setAriaCurrent(final Object ariaCurrent) {
        setNullableAttribute("aria-current", ariaCurrent);
    }

    /**
     * Returns the {@code ariaDescription} property.
     *
     * @return the value of the {@code aria-description} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaDescription">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaDescription() {
        return getNullableAttribute("aria-description");
    }

    /**
     * Sets the {@code ariaDescription} property.
     *
     * @param ariaDescription the new value
     */
    @JsxSetter
    public void setAriaDescription(final Object ariaDescription) {
        setNullableAttribute("aria-description", ariaDescription);
    }

    /**
     * Returns the {@code ariaDisabled} property.
     *
     * @return the value of the {@code aria-disabled} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaDisabled">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaDisabled() {
        return getNullableAttribute("aria-disabled");
    }

    /**
     * Sets the {@code ariaDisabled} property.
     *
     * @param ariaDisabled the new value
     */
    @JsxSetter
    public void setAriaDisabled(final Object ariaDisabled) {
        setNullableAttribute("aria-disabled", ariaDisabled);
    }

    /**
     * Returns the {@code ariaExpanded} property.
     *
     * @return the value of the {@code aria-expanded} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaExpanded">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaExpanded() {
        return getNullableAttribute("aria-expanded");
    }

    /**
     * Sets the {@code ariaExpanded} property.
     *
     * @param ariaExpanded the new value
     */
    @JsxSetter
    public void setAriaExpanded(final Object ariaExpanded) {
        setNullableAttribute("aria-expanded", ariaExpanded);
    }

    /**
     * Returns the {@code ariaHasPopup} property.
     *
     * @return the value of the {@code aria-haspopup} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaHasPopup">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaHasPopup() {
        return getNullableAttribute("aria-haspopup");
    }

    /**
     * Sets the {@code ariaHasPopup} property.
     *
     * @param ariaHasPopup the new value
     */
    @JsxSetter
    public void setAriaHasPopup(final Object ariaHasPopup) {
        setNullableAttribute("aria-haspopup", ariaHasPopup);
    }

    /**
     * Returns the {@code ariaHidden} property.
     *
     * @return the value of the {@code aria-hidden} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaHidden">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaHidden() {
        return getNullableAttribute("aria-hidden");
    }

    /**
     * Sets the {@code ariaHidden} property.
     *
     * @param ariaHidden the new value
     */
    @JsxSetter
    public void setAriaHidden(final Object ariaHidden) {
        setNullableAttribute("aria-hidden", ariaHidden);
    }

    /**
     * Returns the {@code ariaInvalid} property.
     *
     * @return the value of the {@code aria-invalid} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaInvalid">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaInvalid() {
        return getNullableAttribute("aria-invalid");
    }

    /**
     * Sets the {@code ariaInvalid} property.
     *
     * @param ariaInvalid the new value
     */
    @JsxSetter
    public void setAriaInvalid(final Object ariaInvalid) {
        setNullableAttribute("aria-invalid", ariaInvalid);
    }

    /**
     * Returns the {@code ariaKeyShortcuts} property.
     *
     * @return the value of the {@code aria-keyshortcuts} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaKeyShortcuts">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaKeyShortcuts() {
        return getNullableAttribute("aria-keyshortcuts");
    }

    /**
     * Sets the {@code ariaKeyShortcuts} property.
     *
     * @param ariaKeyShortcuts the new value
     */
    @JsxSetter
    public void setAriaKeyShortcuts(final Object ariaKeyShortcuts) {
        setNullableAttribute("aria-keyshortcuts", ariaKeyShortcuts);
    }

    /**
     * Returns the {@code ariaLabel} property.
     *
     * @return the value of the {@code aria-label} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaLabel">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaLabel() {
        return getNullableAttribute("aria-label");
    }

    /**
     * Sets the {@code ariaLabel} property.
     *
     * @param ariaLabel the new value
     */
    @JsxSetter
    public void setAriaLabel(final Object ariaLabel) {
        setNullableAttribute("aria-label", ariaLabel);
    }

    /**
     * Returns the {@code ariaLevel} property.
     *
     * @return the value of the {@code aria-level} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaLevel">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaLevel() {
        return getNullableAttribute("aria-level");
    }

    /**
     * Sets the {@code ariaLevel} property.
     *
     * @param ariaLevel the new value
     */
    @JsxSetter
    public void setAriaLevel(final Object ariaLevel) {
        setNullableAttribute("aria-level", ariaLevel);
    }

    /**
     * Returns the {@code ariaLive} property.
     *
     * @return the value of the {@code aria-live} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaLive">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaLive() {
        return getNullableAttribute("aria-live");
    }

    /**
     * Sets the {@code ariaLive} property.
     *
     * @param ariaLive the new value
     */
    @JsxSetter
    public void setAriaLive(final Object ariaLive) {
        setNullableAttribute("aria-live", ariaLive);
    }

    /**
     * Returns the {@code ariaModal} property.
     *
     * @return the value of the {@code aria-modal} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaModal">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaModal() {
        return getNullableAttribute("aria-modal");
    }

    /**
     * Sets the {@code ariaModal} property.
     *
     * @param ariaModal the new value
     */
    @JsxSetter
    public void setAriaModal(final Object ariaModal) {
        setNullableAttribute("aria-modal", ariaModal);
    }

    /**
     * Returns the {@code ariaMultiLine} property.
     *
     * @return the value of the {@code aria-multiline} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaMultiLine">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaMultiLine() {
        return getNullableAttribute("aria-multiline");
    }

    /**
     * Sets the {@code ariaMultiLine} property.
     *
     * @param ariaMultiLine the new value
     */
    @JsxSetter
    public void setAriaMultiLine(final Object ariaMultiLine) {
        setNullableAttribute("aria-multiline", ariaMultiLine);
    }

    /**
     * Returns the {@code ariaMultiSelectable} property.
     *
     * @return the value of the {@code aria-multiselectable} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaMultiSelectable">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaMultiSelectable() {
        return getNullableAttribute("aria-multiselectable");
    }

    /**
     * Sets the {@code ariaMultiSelectable} property.
     *
     * @param ariaMultiSelectable the new value
     */
    @JsxSetter
    public void setAriaMultiSelectable(final Object ariaMultiSelectable) {
        setNullableAttribute("aria-multiselectable", ariaMultiSelectable);
    }

    /**
     * Returns the {@code ariaOrientation} property.
     *
     * @return the value of the {@code aria-orientation} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaOrientation">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaOrientation() {
        return getNullableAttribute("aria-orientation");
    }

    /**
     * Sets the {@code ariaOrientation} property.
     *
     * @param ariaOrientation the new value
     */
    @JsxSetter
    public void setAriaOrientation(final Object ariaOrientation) {
        setNullableAttribute("aria-orientation", ariaOrientation);
    }

    /**
     * Returns the {@code ariaPlaceholder} property.
     *
     * @return the value of the {@code aria-placeholder} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaPlaceholder">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaPlaceholder() {
        return getNullableAttribute("aria-placeholder");
    }

    /**
     * Sets the {@code ariaPlaceholder} property.
     *
     * @param ariaPlaceholder the new value
     */
    @JsxSetter
    public void setAriaPlaceholder(final Object ariaPlaceholder) {
        setNullableAttribute("aria-placeholder", ariaPlaceholder);
    }

    /**
     * Returns the {@code ariaPosInSet} property.
     *
     * @return the value of the {@code aria-posinset} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaPosInSet">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaPosInSet() {
        return getNullableAttribute("aria-posinset");
    }

    /**
     * Sets the {@code ariaPosInSet} property.
     *
     * @param ariaPosInSet the new value
     */
    @JsxSetter
    public void setAriaPosInSet(final Object ariaPosInSet) {
        setNullableAttribute("aria-posinset", ariaPosInSet);
    }

    /**
     * Returns the {@code ariaPressed} property.
     *
     * @return the value of the {@code aria-pressed} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaPressed">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaPressed() {
        return getNullableAttribute("aria-pressed");
    }

    /**
     * Sets the {@code ariaPressed} property.
     *
     * @param ariaPressed the new value
     */
    @JsxSetter
    public void setAriaPressed(final Object ariaPressed) {
        setNullableAttribute("aria-pressed", ariaPressed);
    }

    /**
     * Returns the {@code ariaReadOnly} property.
     *
     * @return the value of the {@code aria-readonly} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaReadOnly">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaReadOnly() {
        return getNullableAttribute("aria-readonly");
    }

    /**
     * Sets the {@code ariaReadOnly} property.
     *
     * @param ariaReadOnly the new value
     */
    @JsxSetter
    public void setAriaReadOnly(final Object ariaReadOnly) {
        setNullableAttribute("aria-readonly", ariaReadOnly);
    }

    /**
     * Returns the {@code ariaRelevant} property.
     *
     * @return the value of the {@code aria-relevant} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaRelevant">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaRelevant() {
        return getNullableAttribute("aria-relevant");
    }

    /**
     * Sets the {@code ariaRelevant} property.
     *
     * @param ariaRelevant the new value
     */
    @JsxSetter
    public void setAriaRelevant(final Object ariaRelevant) {
        setNullableAttribute("aria-relevant", ariaRelevant);
    }

    /**
     * Returns the {@code ariaRequired} property.
     *
     * @return the value of the {@code aria-required} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaRequired">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaRequired() {
        return getNullableAttribute("aria-required");
    }

    /**
     * Sets the {@code ariaRequired} property.
     *
     * @param ariaRequired the new value
     */
    @JsxSetter
    public void setAriaRequired(final Object ariaRequired) {
        setNullableAttribute("aria-required", ariaRequired);
    }

    /**
     * Returns the {@code ariaRoleDescription} property.
     *
     * @return the value of the {@code aria-roledescription} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaRoleDescription">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaRoleDescription() {
        return getNullableAttribute("aria-roledescription");
    }

    /**
     * Sets the {@code ariaRoleDescription} property.
     *
     * @param ariaRoleDescription the new value
     */
    @JsxSetter
    public void setAriaRoleDescription(final Object ariaRoleDescription) {
        setNullableAttribute("aria-roledescription", ariaRoleDescription);
    }

    /**
     * Returns the {@code ariaRowCount} property.
     *
     * @return the value of the {@code aria-rowcount} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaRowCount">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaRowCount() {
        return getNullableAttribute("aria-rowcount");
    }

    /**
     * Sets the {@code ariaRowCount} property.
     *
     * @param ariaRowCount the new value
     */
    @JsxSetter
    public void setAriaRowCount(final Object ariaRowCount) {
        setNullableAttribute("aria-rowcount", ariaRowCount);
    }

    /**
     * Returns the {@code ariaRowIndex} property.
     *
     * @return the value of the {@code aria-rowindex} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaRowIndex">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaRowIndex() {
        return getNullableAttribute("aria-rowindex");
    }

    /**
     * Sets the {@code ariaRowIndex} property.
     *
     * @param ariaRowIndex the new value
     */
    @JsxSetter
    public void setAriaRowIndex(final Object ariaRowIndex) {
        setNullableAttribute("aria-rowindex", ariaRowIndex);
    }

    /**
     * Returns the {@code ariaRowIndexText} property.
     *
     * @return the value of the {@code aria-rowindextext} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaRowIndexText">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaRowIndexText() {
        return getNullableAttribute("aria-rowindextext");
    }

    /**
     * Sets the {@code ariaRowIndexText} property.
     *
     * @param ariaRowIndexText the new value
     */
    @JsxSetter
    public void setAriaRowIndexText(final Object ariaRowIndexText) {
        setNullableAttribute("aria-rowindextext", ariaRowIndexText);
    }

    /**
     * Returns the {@code ariaRowSpan} property.
     *
     * @return the value of the {@code aria-rowspan} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaRowSpan">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaRowSpan() {
        return getNullableAttribute("aria-rowspan");
    }

    /**
     * Sets the {@code ariaRowSpan} property.
     *
     * @param ariaRowSpan the new value
     */
    @JsxSetter
    public void setAriaRowSpan(final Object ariaRowSpan) {
        setNullableAttribute("aria-rowspan", ariaRowSpan);
    }

    /**
     * Returns the {@code ariaSelected} property.
     *
     * @return the value of the {@code aria-selected} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaSelected">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaSelected() {
        return getNullableAttribute("aria-selected");
    }

    /**
     * Sets the {@code ariaSelected} property.
     *
     * @param ariaSelected the new value
     */
    @JsxSetter
    public void setAriaSelected(final Object ariaSelected) {
        setNullableAttribute("aria-selected", ariaSelected);
    }

    /**
     * Returns the {@code ariaSetSize} property.
     *
     * @return the value of the {@code aria-setsize} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaSetSize">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaSetSize() {
        return getNullableAttribute("aria-setsize");
    }

    /**
     * Sets the {@code ariaSetSize} property.
     *
     * @param ariaSetSize the new value
     */
    @JsxSetter
    public void setAriaSetSize(final Object ariaSetSize) {
        setNullableAttribute("aria-setsize", ariaSetSize);
    }

    /**
     * Returns the {@code ariaSort} property.
     *
     * @return the value of the {@code aria-sort} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaSort">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaSort() {
        return getNullableAttribute("aria-sort");
    }

    /**
     * Sets the {@code ariaSort} property.
     *
     * @param ariaSort the new value
     */
    @JsxSetter
    public void setAriaSort(final Object ariaSort) {
        setNullableAttribute("aria-sort", ariaSort);
    }

    /**
     * Returns the {@code ariaValueMax} property.
     *
     * @return the value of the {@code aria-valuemax} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaValueMax">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaValueMax() {
        return getNullableAttribute("aria-valuemax");
    }

    /**
     * Sets the {@code ariaValueMax} property.
     *
     * @param ariaValueMax the new value
     */
    @JsxSetter
    public void setAriaValueMax(final Object ariaValueMax) {
        setNullableAttribute("aria-valuemax", ariaValueMax);
    }

    /**
     * Returns the {@code ariaValueMin} property.
     *
     * @return the value of the {@code aria-valuemin} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaValueMin">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaValueMin() {
        return getNullableAttribute("aria-valuemin");
    }

    /**
     * Sets the {@code ariaValueMin} property.
     *
     * @param ariaValueMin the new value
     */
    @JsxSetter
    public void setAriaValueMin(final Object ariaValueMin) {
        setNullableAttribute("aria-valuemin", ariaValueMin);
    }

    /**
     * Returns the {@code ariaValueNow} property.
     *
     * @return the value of the {@code aria-valuenow} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaValueNow">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaValueNow() {
        return getNullableAttribute("aria-valuenow");
    }

    /**
     * Sets the {@code ariaValueNow} property.
     *
     * @param ariaValueNow the new value
     */
    @JsxSetter
    public void setAriaValueNow(final Object ariaValueNow) {
        setNullableAttribute("aria-valuenow", ariaValueNow);
    }

    /**
     * Returns the {@code ariaValueText} property.
     *
     * @return the value of the {@code aria-valuetext} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/ariaValueText">MDN Documentation</a>
     */
    @JsxGetter
    public String getAriaValueText() {
        return getNullableAttribute("aria-valuetext");
    }

    /**
     * Sets the {@code ariaValueText} property.
     *
     * @param ariaValueText the new value
     */
    @JsxSetter
    public void setAriaValueText(final Object ariaValueText) {
        setNullableAttribute("aria-valuetext", ariaValueText);
    }

    /**
     * Returns the {@code role} property.
     *
     * @return the value of the {@code role} attribute or {@code null} if not available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/role">MDN Documentation</a>
     */
    @JsxGetter
    public String getRole() {
        return getNullableAttribute("role");
    }

    /**
     * Sets the {@code role} property.
     *
     * @param role the new value
     */
    @JsxSetter
    public void setRole(final Object role) {
        setNullableAttribute("role", role);
    }

    /**
     * Returns the {@code slot} property.
     *
     * @return the value of the {@code slot} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/slot">MDN Documentation</a>
     */
    @JsxGetter
    public String getSlot() {
        return getDomNodeOrDie().getAttributeDirect("slot");
    }

    /**
     * Sets the {@code slot} property.
     *
     * @param slot the new value
     */
    @JsxSetter
    public void setSlot(final String slot) {
        getDomNodeOrDie().setAttribute("slot", slot);
    }

    /**
     * Returns the {@code part} property.
     *
     * @return the live list with the tokens of the {@code part} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Element/part">MDN Documentation</a>
     */
    @JsxGetter
    public DOMTokenList getPart() {
        return getTokenList("part");
    }

    /**
     * Sets the {@code part} property; like in the browsers this sets the attribute.
     *
     * @param part the new value
     */
    @JsxSetter
    public void setPart(final Object part) {
        getDomNodeOrDie().setAttribute("part", JavaScriptEngine.toString(part));
    }
}
