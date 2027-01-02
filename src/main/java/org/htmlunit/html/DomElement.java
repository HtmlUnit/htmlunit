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
package org.htmlunit.html;

import static org.htmlunit.BrowserVersionFeatures.EVENT_CONTEXT_MENU_HAS_DETAIL_1;
import static org.htmlunit.BrowserVersionFeatures.HTMLLABEL_MODIFIER_KEY_IGNORES_CLICK;
import static org.htmlunit.BrowserVersionFeatures.JS_AREA_WITHOUT_HREF_FOCUSABLE;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

import org.htmlunit.BrowserVersion;
import org.htmlunit.Page;
import org.htmlunit.ScriptResult;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.css.ComputedCssStyleDeclaration;
import org.htmlunit.css.CssDeclarations;
import org.htmlunit.css.CssStyleSheet;
import org.htmlunit.css.StyleElement;
import org.htmlunit.cssparser.dom.CSSStyleDeclarationImpl;
import org.htmlunit.cssparser.parser.CSSException;
import org.htmlunit.cssparser.parser.selector.Selector;
import org.htmlunit.cssparser.parser.selector.SelectorList;
import org.htmlunit.cssparser.parser.selector.SelectorSpecificity;
import org.htmlunit.cyberneko.util.FastHashMap;
import org.htmlunit.html.csp.ContentSecurityPolicy;
import org.htmlunit.javascript.AbstractJavaScriptEngine;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.EventTarget;
import org.htmlunit.javascript.host.event.MouseEvent;
import org.htmlunit.javascript.host.event.PointerEvent;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.XmlUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.TypeInfo;
import org.xml.sax.SAXException;

/**
 * A DOM element in an HTML or XML document.
 *
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Tom Anderson
 * @author Ronald Brill
 * @author Frank Danek
 * @author Sven Strickroth
 * @author Ronny Shapiro
 * @author Alon Harel
 */
public class DomElement extends DomNamespaceNode implements Element {

    private static final Logger LOG = LoggerFactory.getLogger(DomElement.class);

    /** Whether the click currently processed was done by the user (see {@link #isUserActivation()}). */
    private static final ThreadLocal<Boolean> USER_ACTIVATION = new ThreadLocal<>();

    /** id. */
    public static final String ID_ATTRIBUTE = "id";

    /** name. */
    public static final String NAME_ATTRIBUTE = "name";

    /** src. */
    public static final String SRC_ATTRIBUTE = "src";

    /** The "nonce" attribute. */
    public static final String NONCE_ATTRIBUTE = "nonce";

    /** value. */
    public static final String VALUE_ATTRIBUTE = "value";

    /** type. */
    public static final String TYPE_ATTRIBUTE = "type";

    /** Constant meaning that the specified attribute was not defined; see {@link #isAttributeDefined(String)}. */
    public static final String ATTRIBUTE_NOT_DEFINED = new String("");

    /**
     * Constant meaning that the specified attribute was found but its value was empty.
     *
     * @deprecated as of version 5.8.0; an empty attribute value is an empty string that is not
     *             {@link #ATTRIBUTE_NOT_DEFINED}, check this with {@code value.isEmpty()} after
     *             the check for {@link #ATTRIBUTE_NOT_DEFINED}
     */
    @Deprecated(since = "5.8.0", forRemoval = true)
    public static final String ATTRIBUTE_VALUE_EMPTY = new String();

    /** The map holding the attributes, keyed by name. */
    private NamedAttrNodeMapImpl attributes_;

    /** The map holding the namespaces, keyed by URI. */
    private FastHashMap<String, String> namespaces_;

    /** Cache for the styles. */
    private String styleString_;
    // the value of the style attribute blocked by the Content-Security-Policy (style-src-attr)
    private String blockedStyleAttribute_;
    // true while the CSSOM writes the style attribute (not checked by the Content-Security-Policy)
    private boolean writingCssomStyle_;
    private LinkedHashMap<String, StyleElement> styleMap_;

    /**
     * Whether the Mouse is currently over this element or not.
     */
    private boolean mouseOver_;

    /** The internal nonce slot; null if the slot follows the nonce attribute. */
    private String nonce_;

    /**
     * Returns whether the given attribute value stands for a defined attribute, i.e. whether
     * it is not the marker {@link #ATTRIBUTE_NOT_DEFINED} returned by e.g.
     * {@link #getAttribute(String)} for a missing attribute. The marker is compared by identity;
     * an empty attribute value is a defined attribute.
     *
     * @param value the attribute value to check
     * @return {@code true} if the value is not {@link #ATTRIBUTE_NOT_DEFINED}
     */
    @SuppressWarnings("PMD.UseEqualsToCompareStrings") // the marker is compared by identity
    public static boolean isAttributeDefined(final String value) {
        return value != ATTRIBUTE_NOT_DEFINED;
    }

    /**
     * Creates an instance of a DOM element that can have a namespace.
     *
     * @param namespaceURI the URI that identifies an XML namespace
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the page that contains this element
     * @param attributes a map ready initialized with the attributes for this element, or
     *        {@code null}. The map will be stored as is, not copied.
     */
    public DomElement(final String namespaceURI, final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(namespaceURI, qualifiedName, page);

        if (attributes == null) {
            attributes_ = new NamedAttrNodeMapImpl(this, isAttributeCaseSensitive());
        }
        else {
            attributes_ = new NamedAttrNodeMapImpl(this, isAttributeCaseSensitive(), attributes);

            // attributes_ holds the attributes that are really part of this element: the factory map
            // itself or, if that had to be reworked, its copy. Looping over it avoids the temporary
            // list of values() (done by OrderedFastHashMapWithLowercaseKeys) and attaches no attribute
            // that was dropped on the way.
            for (int i = 0; i < attributes_.getLength(); i++) {
                final DomAttr attribute = (DomAttr) attributes_.item(i);
                attribute.setParentNode(this);
                final String namespace = attribute.getNamespaceURI();
                final String prefix = attribute.getPrefix();
                if (namespace != null && prefix != null) {
                    if (namespaces_ == null) {
                        namespaces_ = new FastHashMap<>(1, 0.5f);
                    }
                    namespaces_.put(namespace, prefix);
                }
            }

            final DomAttr styleAttr = attributes.get("style");
            if (styleAttr != null) {
                checkStyleAttribute(styleAttr.getValue());
            }
        }
    }

    /**
     * Checks the value of the style attribute against the Content-Security-Policy (style-src-attr);
     * a blocked value is not applied.
     *
     * @param value the value of the style attribute
     */
    private void checkStyleAttribute(final String value) {
        blockedStyleAttribute_ = null;
        if (writingCssomStyle_ || value == null || value.isEmpty()
                || !(getPage() instanceof HtmlPage htmlPage)) {
            return;
        }
        if (!ContentSecurityPolicy.allowsStyleAttribute(htmlPage, this, value)) {
            blockedStyleAttribute_ = value;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getNodeName() {
        return getQualifiedName();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final short getNodeType() {
        return ELEMENT_NODE;
    }

    /**
     * Returns the tag name of this element.
     * @return the tag name of this element
     */
    @Override
    public final String getTagName() {
        return getNodeName();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final boolean hasAttributes() {
        return !attributes_.isEmpty();
    }

    /**
     * Returns whether the attribute specified by name has a value.
     *
     * @param attributeName the name of the attribute
     * @return true if an attribute with the given name is specified on this element or has a
     *        default value, false otherwise.
     */
    @Override
    public boolean hasAttribute(final String attributeName) {
        return attributes_.containsKey(attributeName);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Replaces the value of the named style attribute. If there is no style attribute with the
     * specified name, a new one is added. If the specified value is an empty (or all whitespace)
     * string, this method actually removes the named style attribute.
     * @param name the attribute name (delimiter-separated, not camel-cased)
     * @param value the attribute value
     * @param priority the new priority of the property; <code>"important"</code>or the empty string if none.
     */
    public void replaceStyleAttribute(final String name, final String value, final String priority) {
        if (StringUtils.isBlank(value)) {
            removeStyleAttribute(name);
            return;
        }

        final LinkedHashMap<String, StyleElement> styleMap = getStyleMap();
        final BrowserVersion browserVersion = getBrowserVersion();
        if (CssDeclarations.set(styleMap, name, value, priority, browserVersion, isQuirksMode())) {
            writeStyleToElement(styleMap);
            if (CssDeclarations.isNormalized(name, value, browserVersion)) {
                keepStyleMap(styleMap);
            }
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Removes the specified style attribute, returning the value of the removed attribute.
     * @param name the attribute name (delimiter-separated, not camel-cased)
     * @return the removed value
     */
    public String removeStyleAttribute(final String name) {
        final LinkedHashMap<String, StyleElement> styleMap = getStyleMap();
        final String value = CssDeclarations.remove(styleMap, name, getBrowserVersion());
        if (value == null) {
            return "";
        }
        writeStyleToElement(styleMap);
        keepStyleMap(styleMap);
        return value;
    }

    /**
     * Parsing is expensive; there is no need to parse the attribute again if it was written by us.
     * @param styleMap the style elements written to the style attribute
     */
    private void keepStyleMap(final LinkedHashMap<String, StyleElement> styleMap) {
        styleMap_ = styleMap;
        styleString_ = getAttributeDirect("style");
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Determines the StyleElement for the given name.
     *
     * @param name the name of the requested StyleElement
     * @return the StyleElement or null if not found
     */
    public StyleElement getStyleElement(final String name) {
        return CssDeclarations.get(getStyleMap(), name, getBrowserVersion());
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Determines the StyleElement for the given name.
     * This ignores the case of the name.
     *
     * @param name the name of the requested StyleElement
     * @return the StyleElement or null if not found
     */
    public StyleElement getStyleElementCaseInSensitive(final String name) {
        // the names of the properties are always case-insensitive
        return getStyleElement(name);
    }

    private BrowserVersion getBrowserVersion() {
        return getPage().getWebClient().getBrowserVersion();
    }

    private boolean isQuirksMode() {
        return getPage() instanceof HtmlPage page && page.isQuirksMode();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns a sorted map containing style elements, keyed on style element name. We use a
     * {@link LinkedHashMap} map so that results are deterministic and are thus testable.
     * <p>
     * The map contains only longhand properties; shorthands (e.g. {@code border}) are split like in
     * real browsers. Use {@link #getStyleElement(String)} to get the value of a shorthand.
     * </p>
     *
     * @return a sorted map containing style elements, keyed on style element name
     */
    @SuppressWarnings("PMD.UseEqualsToCompareStrings") // the cache is checked by the identity of the attribute value
    public LinkedHashMap<String, StyleElement> getStyleMap() {
        final String styleAttribute = getAttributeDirect("style");
        // cache check by identity: the map is valid as long as the attribute value object is unchanged
        if (styleString_ == styleAttribute) {
            return styleMap_;
        }

        if (!isAttributeDefined(styleAttribute) || styleAttribute.isEmpty()
                || styleAttribute.equals(blockedStyleAttribute_)) {
            styleMap_ = new LinkedHashMap<>();
            styleString_ = styleAttribute;
            return styleMap_;
        }

        styleMap_ = parseStyle(styleAttribute);
        styleString_ = styleAttribute;
        return styleMap_;
    }

    private LinkedHashMap<String, StyleElement> parseStyle(final String style) {
        final LinkedHashMap<String, StyleElement> simple = CssDeclarations.parseSimple(style,
                SelectorSpecificity.FROM_STYLE_ATTRIBUTE, getBrowserVersion(), isQuirksMode());
        if (simple != null) {
            return simple;
        }

        final CSSStyleDeclarationImpl cssStyle = new CSSStyleDeclarationImpl(null);
        try {
            // use the configured cssErrorHandler here to do the same error handling during
            // parsing of inline styles like for external css
            // the parser returns nothing if the text starts with white space
            cssStyle.setCssText(style.trim(), getPage().getWebClient().getCssErrorHandler());
        }
        catch (final Exception e) {
            if (LOG.isErrorEnabled()) {
                LOG.error("Error while parsing style value '" + style + "'", e);
            }
        }

        return CssDeclarations.parse(cssStyle.getProperties(),
                SelectorSpecificity.FROM_STYLE_ATTRIBUTE, getBrowserVersion(), isQuirksMode());
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Replaces the style attribute (element.style.cssText = '...'). Like in the browsers, the attribute
     * contains the normalized text.
     *
     * @param cssText the new declarations
     */
    public void setStyleCssText(final String cssText) {
        final LinkedHashMap<String, StyleElement> styleMap = parseStyle(cssText);
        writeStyleToElement(styleMap);
        keepStyleMap(styleMap);
    }

    /**
     * Prints the content between "&lt;" and "&gt;" (or "/&gt;") in the output of the tag name
     * and its attributes in XML format.
     * @param printWriter the writer to print in
     */
    protected void printOpeningTagContentAsXml(final PrintWriter printWriter) {
        printWriter.print(getTagName());
        for (final Map.Entry<String, DomAttr> entry : attributes_.entrySet()) {
            printWriter.print(" ");
            printWriter.print(entry.getKey());
            printWriter.print("=\"");
            printWriter.print(XmlUtils.escapeAttributeValueForAsXml(entry.getValue().getNodeValue()));
            printWriter.print("\"");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean printXml(final String indent, final boolean indentBefore, final PrintWriter printWriter) {
        final boolean hasChildren = getFirstChild() != null;

        if (indentBefore) {
            printWriter.print("\r\n");
            printWriter.print(indent);
        }

        printWriter.print('<');
        printOpeningTagContentAsXml(printWriter);

        if (hasChildren) {
            printWriter.print(">");
            final boolean indBefore = printChildrenAsXml(indent, false, printWriter);
            if (indBefore) {
                printWriter.print("\r\n");
                printWriter.print(indent);
            }
            printWriter.print("</");
            printWriter.print(getTagName());
            printWriter.print(">");
        }
        else if (isEmptyXmlTagExpanded()) {
            printWriter.print("></");
            printWriter.print(getTagName());
            printWriter.print(">");
        }
        else {
            printWriter.print("/>");
        }

        return false;
    }

    /**
     * Indicates if a node without children should be written in expanded form as XML
     * (i.e. with closing tag rather than with "/&gt;")
     * @return {@code false} by default
     */
    protected boolean isEmptyXmlTagExpanded() {
        return false;
    }

    /**
     * Returns the qualified name (prefix:local) for the specified namespace and local name,
     * or {@code null} if the specified namespace URI does not exist.
     *
     * @param namespaceURI the URI that identifies an XML namespace
     * @param localName the name within the namespace
     * @return the qualified name for the specified namespace and local name
     */
    String getQualifiedName(final String namespaceURI, final String localName) {
        final String qualifiedName;
        if (namespaceURI == null) {
            qualifiedName = localName;
        }
        else {
            final String prefix = namespaces_ == null ? null : namespaces_.get(namespaceURI);
            if (prefix == null) {
                qualifiedName = null;
            }
            else {
                qualifiedName = prefix + ':' + localName;
            }
        }
        return qualifiedName;
    }

    /**
     * Returns the value of the attribute specified by name or an empty string. If the
     * attribute wasn't specified, the result is {@link #ATTRIBUTE_NOT_DEFINED} (check with {@code ==});
     * any other empty string means the attribute was specified, but it was empty.
     *
     * @param attributeName the name of the attribute
     * @return the value of the attribute or {@link #ATTRIBUTE_NOT_DEFINED}
     */
    @Override
    public String getAttribute(final String attributeName) {
        final DomAttr attr = attributes_.get(attributeName);
        if (attr != null) {
            return attr.getNodeValue();
        }
        return ATTRIBUTE_NOT_DEFINED;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * @param attributeName the name of the attribute
     * @return the value of the attribute or {@link #ATTRIBUTE_NOT_DEFINED}
     */
    public String getAttributeDirect(final String attributeName) {
        final DomAttr attr = attributes_.getDirect(attributeName);
        if (attr != null) {
            return attr.getNodeValue();
        }
        return ATTRIBUTE_NOT_DEFINED;
    }

    /**
     * Removes an attribute specified by name from this element.
     * @param attributeName the attribute attributeName
     */
    @Override
    public void removeAttribute(final String attributeName) {
        final DomAttr removed = attributes_.remove(attributeName);
        if (removed != null) {
            removed.setParentNode(null);
        }
        if (NONCE_ATTRIBUTE.equals(attributeName)) {
            nonce_ = null;
        }
    }

    /**
     * Removes an attribute specified by namespace and local name from this element.
     * @param namespaceURI the URI that identifies an XML namespace
     * @param localName the name within the namespace
     */
    @Override
    public final void removeAttributeNS(final String namespaceURI, final String localName) {
        final String qualifiedName = getQualifiedName(namespaceURI, localName);
        if (qualifiedName != null) {
            removeAttribute(qualifiedName);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final Attr removeAttributeNode(final Attr attribute) throws DOMException {
        checkOwnAttribute(attribute);
        removeAttribute(attribute.getName());
        return attribute;
    }

    private void checkOwnAttribute(final Attr attribute) throws DOMException {
        if (attribute == null || attributes_.get(attribute.getName()) != attribute) {
            throw new DOMException(DOMException.NOT_FOUND_ERR, "The attribute is not an attribute of this element.");
        }
    }

    private DomAttr findAttribute(final String namespaceURI, final String localName) {
        final String namespace = StringUtils.isEmptyOrNull(namespaceURI) ? null : namespaceURI;
        for (final DomAttr attribute : attributes_.values()) {
            if (Objects.equals(namespace, attribute.getNamespaceURI())
                    && attribute.getLocalName().equals(localName)) {
                return attribute;
            }
        }
        return null;
    }

    /**
     * Returns whether the attribute specified by namespace and local name has a value.
     *
     * @param namespaceURI the URI that identifies an XML namespace
     * @param localName the name within the namespace
     * @return true if an attribute with the given name is specified on this element or has a
     *         default value, false otherwise.
     */
    @Override
    public final boolean hasAttributeNS(final String namespaceURI, final String localName) {
        final String qualifiedName = getQualifiedName(namespaceURI, localName);
        if (qualifiedName != null) {
            return attributes_.get(qualifiedName) != null;
        }
        return false;
    }

    /**
     * Returns the map holding the attributes, keyed by name.
     * @return the attributes map
     */
    public final Map<String, DomAttr> getAttributesMap() {
        return attributes_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public NamedNodeMap getAttributes() {
        return attributes_;
    }

    /**
     * Sets the value of the attribute specified by name.
     *
     * @param attributeName the name of the attribute
     * @param attributeValue the value of the attribute
     */
    @Override
    public void setAttribute(final String attributeName, final String attributeValue) {
        setAttributeNS(null, attributeName, attributeValue);
    }

    /**
     * Sets the value of the attribute specified by namespace and qualified name.
     *
     * @param namespaceURI the URI that identifies an XML namespace
     * @param qualifiedName the qualified name (prefix:local) of the attribute
     * @param attributeValue the value of the attribute
     */
    @Override
    public void setAttributeNS(final String namespaceURI, final String qualifiedName,
            final String attributeValue) {
        setAttributeNS(namespaceURI, qualifiedName, attributeValue, true, true);
    }

    /**
     * Sets the value of the attribute specified by namespace and qualified name.
     *
     * @param namespaceURI the URI that identifies an XML namespace
     * @param qualifiedName the qualified name (prefix:local) of the attribute
     * @param attributeValue the value of the attribute
     * @param notifyAttributeChangeListeners to notify the associated {@link HtmlAttributeChangeListener}s
     * @param notifyMutationObservers to notify {@code MutationObserver}s or not
     */
    protected void setAttributeNS(final String namespaceURI, final String qualifiedName,
            final String attributeValue, final boolean notifyAttributeChangeListeners,
            final boolean notifyMutationObservers) {
        final DomAttr newAttr = new DomAttr(getPage(), namespaceURI, qualifiedName, attributeValue, true);
        newAttr.setParentNode(this);
        final DomAttr oldAttr = attributes_.put(qualifiedName, newAttr);
        if (oldAttr != null && oldAttr.getId() != null) {
            // this is a new value for the same attribute
            newAttr.setId(oldAttr.getId());
        }

        if (namespaceURI == null && NONCE_ATTRIBUTE.equals(qualifiedName)) {
            // the nonce slot follows the attribute again
            nonce_ = null;
        }

        if (namespaceURI == null && "style".equals(qualifiedName)) {
            checkStyleAttribute(attributeValue);
        }

        registerNamespace(newAttr);
    }

    private void registerNamespace(final DomAttr attribute) {
        if (attribute.getNamespaceURI() != null) {
            if (namespaces_ == null) {
                namespaces_ = new FastHashMap<>(1, 0.5f);
            }

            namespaces_.put(attribute.getNamespaceURI(), attribute.getPrefix());
        }
    }

    /**
     * {@inheritDoc}
     * Hides the nonce attribute if required by the Content-Security-Policy.
     */
    @Override
    protected void onAddedToPage() {
        ContentSecurityPolicy.hideNonceIfNeeded(this);
        super.onAddedToPage();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the value of the internal nonce slot (the {@code nonce} IDL attribute); this is
     * the value of the nonce attribute or the value set by script. The nonce slot keeps the
     * value also if the nonce attribute is hidden (Content-Security-Policy).
     *
     * @return the nonce or an empty string
     */
    public String getNonce() {
        if (nonce_ != null) {
            return nonce_;
        }
        final String nonce = getAttributeDirect(NONCE_ATTRIBUTE);
        if (!isAttributeDefined(nonce)) {
            return "";
        }
        return nonce;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the value of the internal nonce slot (the {@code nonce} IDL attribute); the
     * nonce attribute is not changed.
     *
     * @param nonce the new nonce
     */
    public void setNonce(final String nonce) {
        nonce_ = nonce;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Nonce hiding: the value of the nonce attribute is replaced by an empty string,
     * the nonce slot keeps the value.
     */
    public void hideNonce() {
        final String nonce = getNonce();
        setAttribute(NONCE_ATTRIBUTE, "");
        nonce_ = nonce;
    }

    /**
     * Indicates if the attribute names are case sensitive.
     * @return {@code true}
     */
    protected boolean isAttributeCaseSensitive() {
        return true;
    }

    /**
     * Returns the value of the attribute specified by namespace and local name or an empty
     * string. If the attribute wasn't specified, the result is {@link #ATTRIBUTE_NOT_DEFINED}
     * (check with {@code ==}); any other empty string means the attribute was specified, but it was empty.
     *
     * @param namespaceURI the URI that identifies an XML namespace
     * @param localName the name within the namespace
     * @return the value of the attribute or {@link #ATTRIBUTE_NOT_DEFINED}
     */
    @Override
    public final String getAttributeNS(final String namespaceURI, final String localName) {
        final String qualifiedName = getQualifiedName(namespaceURI, localName);
        if (qualifiedName != null) {
            return getAttribute(qualifiedName);
        }
        return ATTRIBUTE_NOT_DEFINED;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr getAttributeNode(final String name) {
        return attributes_.get(name);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr getAttributeNodeNS(final String namespaceURI, final String localName) {
        final String qualifiedName = getQualifiedName(namespaceURI, localName);
        if (qualifiedName != null) {
            return attributes_.get(qualifiedName);
        }
        return null;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * @param styleMap the styles
     */
    public void writeStyleToElement(final Map<String, StyleElement> styleMap) {
        setCssomStyleAttribute(CssDeclarations.toCssText(styleMap, getBrowserVersion()));
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the style attribute as result of a CSSOM change (e.g. element.style.color = 'red'
     * or element.style.cssText = '...'). Like the browsers, these changes are not checked
     * against the Content-Security-Policy (style-src-attr).
     *
     * @param value the new value of the style attribute
     */
    public void setCssomStyleAttribute(final String value) {
        writingCssomStyle_ = true;
        try {
            setAttribute("style", value);
        }
        finally {
            writingCssomStyle_ = false;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomNodeList<HtmlElement> getElementsByTagName(final String tagName) {
        return getElementsByTagNameImpl(tagName);
    }

    /**
     * This should be {@link #getElementsByTagName(String)}, but is separate because of the type erasure in Java.
     * @param tagName The name of the tag to match on
     * @return A list of matching elements.
     */
    <E extends HtmlElement> DomNodeList<E> getElementsByTagNameImpl(final String tagName) {
        return new AbstractDomNodeList<>(this) {
            @Override
            @SuppressWarnings("unchecked")
            protected List<E> provideElements() {
                final List<E> res = new ArrayList<>();
                for (final HtmlElement elem : getDomNode().getHtmlElementDescendants()) {
                    if (elem.getLocalName().equalsIgnoreCase(tagName)) {
                        res.add((E) elem);
                    }
                }
                return res;
            }
        };
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * @param <E> the specific HtmlElement type
     * @param tagName The name of the tag to match on
     * @return A list of matching elements; this is not a live list
     */
    public <E extends HtmlElement> List<E> getStaticElementsByTagName(final String tagName) {
        final List<E> res = new ArrayList<>();
        for (final Iterator<HtmlElement> iterator = this.new DescendantHtmlElementsIterator(); iterator.hasNext();) {
            final HtmlElement elem = iterator.next();
            if (elem.getLocalName().equalsIgnoreCase(tagName)) {
                final String prefix = elem.getPrefix();
                if (prefix == null || prefix.isEmpty()) {
                    res.add((E) elem);
                }
            }
        }
        return res;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomNodeList<DomElement> getElementsByTagNameNS(final String namespace, final String localName) {
        return new AbstractDomNodeList<>(this) {
            @Override
            protected List<DomElement> provideElements() {
                return findElementsByTagNameNS(namespace, localName);
            }
        };
    }

    /**
     * {@inheritDoc}
     * The document is never validated, therefore the type info has no name and no namespace.
     */
    @Override
    public TypeInfo getSchemaTypeInfo() {
        return DomTypeInfo.INSTANCE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setIdAttribute(final String name, final boolean isId) throws DOMException {
        setIdAttributeNode(attributes_.get(name), isId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setIdAttributeNS(final String namespaceURI, final String localName, final boolean isId)
            throws DOMException {
        setIdAttributeNode(findAttribute(namespaceURI, localName), isId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Attr setAttributeNode(final Attr attribute) {
        final DomAttr newAttr = (DomAttr) attribute;
        final DomAttr old = attributes_.setNamedItem(newAttr);
        if (old != null && old != newAttr) {
            old.setParentNode(null);
        }
        newAttr.setParentNode(this);
        registerNamespace(newAttr);
        return old;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Attr setAttributeNodeNS(final Attr attribute) throws DOMException {
        if (!(attribute instanceof DomAttr) || ((DomAttr) attribute).getPage() != getPage()) {
            throw new DOMException(DOMException.WRONG_DOCUMENT_ERR,
                    "The attribute was created from a different document.");
        }

        final DomElement owner = ((DomAttr) attribute).getOwnerElement();
        if (owner == this && attributes_.get(attribute.getName()) == attribute) {
            return attribute;
        }
        if (owner != null) {
            throw new DOMException(DOMException.INUSE_ATTRIBUTE_ERR,
                    "The attribute is already an attribute of another element.");
        }

        final DomAttr old = findAttribute(attribute.getNamespaceURI(), attribute.getLocalName());
        if (old != null && !old.getName().equals(attribute.getName())) {
            // same attribute but a different prefix
            removeAttribute(old.getName());
            setAttributeNode(attribute);
            return old;
        }
        return setAttributeNode(attribute);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final void setIdAttributeNode(final Attr idAttr, final boolean isId) throws DOMException {
        checkOwnAttribute(idAttr);
        ((DomAttr) idAttr).setId(isId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomNode cloneNode(final boolean deep) {
        final DomElement clone = (DomElement) super.cloneNode(deep);
        clone.attributes_ = new NamedAttrNodeMapImpl(clone, isAttributeCaseSensitive());
        for (final Map.Entry<String, DomAttr> entry : attributes_.entrySet()) {
            // the clone needs its own attribute nodes
            final DomAttr attribute = (DomAttr) entry.getValue().cloneNode(false);
            attribute.setParentNode(clone);
            clone.attributes_.put(entry.getKey(), attribute);
        }
        // the parsed style is changed by the style object, never share it with the original
        clone.styleString_ = null;
        clone.styleMap_ = null;
        return clone;
    }

    /**
     * Returns the attributes to be used by a different element; this element gets a copy.
     *
     * @return the attributes
     */
    Map<String, DomAttr> releaseAttributes() {
        final Map<String, DomAttr> released =
                new DefaultElementFactory.OrderedFastHashMapWithLowercaseKeys<>(attributes_.size());
        final NamedAttrNodeMapImpl copy = new NamedAttrNodeMapImpl(this, isAttributeCaseSensitive());
        for (final Map.Entry<String, DomAttr> entry : attributes_.entrySet()) {
            final DomAttr attribute = entry.getValue();
            released.put(entry.getKey(), attribute);

            final DomAttr clone = (DomAttr) attribute.cloneNode(false);
            clone.setParentNode(this);
            copy.put(entry.getKey(), clone);
        }
        attributes_ = copy;
        return released;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    void takePlaceOf(final DomNode node) {
        super.takePlaceOf(node);
        if (node instanceof DomElement element) {
            nonce_ = element.nonce_;
            mouseOver_ = element.mouseOver_;
        }
    }

    /**
     * Returns the identifier of this element.
     *
     * @return the identifier of this element
     */
    public final String getId() {
        return getAttributeDirect(ID_ATTRIBUTE);
    }

    /**
     * Sets the identifier this element.
     *
     * @param newId the new identifier of this element
     */
    public final void setId(final String newId) {
        setAttribute(ID_ATTRIBUTE, newId);
    }

    /**
     * Returns the first child element node of this element. null if this element has no child elements.
     * @return the first child element node of this element. null if this element has no child elements
     */
    public DomElement getFirstElementChild() {
        final Iterator<DomElement> i = getChildElements().iterator();
        if (i.hasNext()) {
            return i.next();
        }
        return null;
    }

    /**
     * Returns the last child element node of this element. null if this element has no child elements.
     * @return the last child element node of this element. null if this element has no child elements
     */
    public DomElement getLastElementChild() {
        for (DomNode child = getLastChild(); child != null; child = child.getPreviousSibling()) {
            if (child instanceof DomElement elem) {
                return elem;
            }
        }
        return null;
    }

    /**
     * Returns the current number of element nodes that are children of this element.
     * @return the current number of element nodes that are children of this element.
     */
    public int getChildElementCount() {
        int counter = 0;
        for (DomNode child = getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof DomElement) {
                counter++;
            }
        }
        return counter;
    }

    /**
     * Returns an {@link Iterable} over the {@link DomElement} children of this object, i.e. excluding the non-element nodes.
     *
     * @return an {@link Iterable} over the {@link DomElement} children of this object, i.e. excluding the non-element nodes
     */
    public final Iterable<DomElement> getChildElements() {
        return new ChildElementsIterable(this);
    }

    /**
     * An Iterable over the DomElement children.
     */
    private static class ChildElementsIterable implements Iterable<DomElement> {
        private final Iterator<DomElement> iterator_;

        /**
         * Constructor.
         * @param domNode the parent
         */
        protected ChildElementsIterable(final DomNode domNode) {
            iterator_ = new ChildElementsIterator(domNode);
        }

        @Override
        public Iterator<DomElement> iterator() {
            return iterator_;
        }
    }

    /**
     * An iterator over the DomElement children.
     */
    protected static class ChildElementsIterator implements Iterator<DomElement> {

        private DomElement currentElement_;
        private DomElement nextElement_;

        /**
         * Constructor.
         * @param domNode the parent
         */
        protected ChildElementsIterator(final DomNode domNode) {
            final DomNode child = domNode.getFirstChild();
            if (child != null) {
                if (child instanceof DomElement element) {
                    nextElement_ = element;
                }
                else {
                    setNextElement(child);
                }
            }
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean hasNext() {
            return nextElement_ != null;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public DomElement next() {
            if (nextElement_ != null) {
                currentElement_ = nextElement_;
                setNextElement(nextElement_);
                return currentElement_;
            }
            throw new NoSuchElementException();
        }

        /** Removes the current one. */
        @Override
        public void remove() {
            if (currentElement_ == null) {
                throw new IllegalStateException();
            }
            currentElement_.remove();
            currentElement_ = null;
        }

        private void setNextElement(final DomNode node) {
            DomNode next = node.getNextSibling();
            while (next != null && !(next instanceof DomElement)) {
                next = next.getNextSibling();
            }
            nextElement_ = (DomElement) next;
        }
    }

    /**
     * Returns a string representation of this element.
     * @return a string representation of this element
     */
    @Override
    public String toString() {
        final StringWriter writer = new StringWriter();
        final PrintWriter printWriter = new PrintWriter(writer);

        printWriter.print(getClass().getSimpleName());
        printWriter.print("[<");
        printOpeningTagContentAsXml(printWriter);
        printWriter.print(">]");
        printWriter.flush();
        return writer.toString();
    }

    /**
     * Simulates clicking on this element, returning the page in the window that has the focus
     * after the element has been clicked. Note that the returned page may or may not be the same
     * as the original page, depending on the type of element being clicked, the presence of JavaScript
     * action listeners, etc.<br>
     * This only clicks the element if it is visible and enabled (isDisplayed() &amp; !isDisabled()).
     * In case the element is not visible and/or disabled, only a log output is generated.
     * <br>
     * If you circumvent the visible/disabled check use click(shiftKey, ctrlKey, altKey, true, true, false)
     *
     * @param <P> the page type
     * @return the page contained in the current window as returned by {@link WebClient#getCurrentWindow()}
     * @throws IOException if an IO error occurs
     */
    public <P extends Page> P click() throws IOException {
        return click(false, false, false);
    }

    /**
     * Simulates clicking on this element, returning the page in the window that has the focus
     * after the element has been clicked. Note that the returned page may or may not be the same
     * as the original page, depending on the type of element being clicked, the presence of JavaScript
     * action listeners, etc.<br>
     * This only clicks the element if it is visible and enabled (isDisplayed() &amp; !isDisabled()).
     * In case the element is not visible and/or disabled, only a log output is generated.
     * <br>
     * If you circumvent the visible/disabled check use click(shiftKey, ctrlKey, altKey, true, true, false)
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the click
     * @param ctrlKey {@code true} if CTRL is pressed during the click
     * @param altKey {@code true} if ALT is pressed during the click
     * @param <P> the page type
     * @return the page contained in the current window as returned by {@link WebClient#getCurrentWindow()}
     * @throws IOException if an IO error occurs
     */
    public <P extends Page> P click(final boolean shiftKey, final boolean ctrlKey, final boolean altKey)
        throws IOException {

        return click(shiftKey, ctrlKey, altKey, true);
    }

    /**
     * Simulates clicking on this element, returning the page in the window that has the focus
     * after the element has been clicked. Note that the returned page may or may not be the same
     * as the original page, depending on the type of element being clicked, the presence of JavaScript
     * action listeners, etc.<br>
     * This only clicks the element if it is visible and enabled (isDisplayed() &amp; !isDisabled()).
     * In case the element is not visible and/or disabled, only a log output is generated.
     * <br>
     * If you circumvent the visible/disabled check use click(shiftKey, ctrlKey, altKey, true, true, false)
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the click
     * @param ctrlKey {@code true} if CTRL is pressed during the click
     * @param altKey {@code true} if ALT is pressed during the click
     * @param triggerMouseEvents if true trigger the mouse events also
     * @param <P> the page type
     * @return the page contained in the current window as returned by {@link WebClient#getCurrentWindow()}
     * @throws IOException if an IO error occurs
     */
    public <P extends Page> P click(final boolean shiftKey, final boolean ctrlKey, final boolean altKey,
            final boolean triggerMouseEvents) throws IOException {
        return click(shiftKey, ctrlKey, altKey, triggerMouseEvents, true, false, false, true);
    }

    /**
     * Returns true if this is an {@link DisabledElement} and disabled.
     *
     * @return true if this is an {@link DisabledElement} and disabled
     */
    protected boolean isDisabledElementAndDisabled() {
        return this instanceof DisabledElement de && de.isDisabled();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Simulates clicking on this element, returning the page in the window that has the focus
     * after the element has been clicked. Note that the returned page may or may not be the same
     * as the original page, depending on the type of element being clicked, the presence of JavaScript
     * action listeners, etc.
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the click
     * @param ctrlKey {@code true} if CTRL is pressed during the click
     * @param altKey {@code true} if ALT is pressed during the click
     * @param triggerMouseEvents if true trigger the mouse events also
     * @param handleFocus if true set the focus (and trigger the event)
     * @param ignoreVisibility whether to ignore visibility or not
     * @param disableProcessLabelAfterBubbling ignore label processing
     * @param isTrusted whether the click event is trusted; {@code false} for the click() method
     *        called by a script (a synthetic click)
     * @param <P> the page type
     * @return the page contained in the current window as returned by {@link WebClient#getCurrentWindow()}
     * @throws IOException if an IO error occurs
     */
    public <P extends Page> P click(final boolean shiftKey, final boolean ctrlKey, final boolean altKey,
            final boolean triggerMouseEvents, final boolean handleFocus, final boolean ignoreVisibility,
            final boolean disableProcessLabelAfterBubbling, final boolean isTrusted) throws IOException {
        return click(shiftKey, ctrlKey, altKey, triggerMouseEvents, handleFocus, ignoreVisibility,
                        disableProcessLabelAfterBubbling, isTrusted, null);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Simulates the click of a label on this (labeled) element; like in the browsers the position, the modifier keys
     * and whether the event is trusted are taken from the click event of the label. Firefox ignores the click
     * if one of the modifier keys is pressed.
     *
     * @param labelEvent the click event of the label
     * @param <P> the page type
     * @return the page contained in the current window as returned by {@link WebClient#getCurrentWindow()}
     * @throws IOException if an IO error occurs
     */
    @SuppressWarnings("unchecked")
    public <P extends Page> P clickByLabel(final Event labelEvent) throws IOException {
        if ((labelEvent.isShiftKey() || labelEvent.isCtrlKey() || labelEvent.isAltKey()
                    || labelEvent instanceof MouseEvent mouseEvent && mouseEvent.isMetaKey())
                && hasFeature(HTMLLABEL_MODIFIER_KEY_IGNORES_CLICK)) {
            return (P) getPage().getWebClient().getCurrentWindow().getEnclosedPage();
        }

        return click(labelEvent.isShiftKey(), labelEvent.isCtrlKey(), labelEvent.isAltKey(),
                        false, true, true, true, labelEvent.isIsTrusted(), labelEvent);
    }

    @SuppressWarnings("unchecked")
    private <P extends Page> P click(final boolean shiftKey, final boolean ctrlKey, final boolean altKey,
            final boolean triggerMouseEvents, final boolean handleFocus, final boolean ignoreVisibility,
            final boolean disableProcessLabelAfterBubbling, final boolean isTrusted,
            final Event labelEvent) throws IOException {

        // make enclosing window the current one
        final SgmlPage page = getPage();
        final WebClient webClient = page.getWebClient();
        if (page.getEnclosingWindow() != null) {
            // there is no window if the document was created e.g. by DOMParser
            webClient.setCurrentWindow(page.getEnclosingWindow());
        }

        if (!ignoreVisibility) {
            if (!(page instanceof HtmlPage)) {
                return (P) page;
            }

            if (!isDisplayed()) {
                if (LOG.isWarnEnabled()) {
                    LOG.warn("Calling click() ignored because the target element '" + this
                                    + "' is not displayed.");
                }
                return (P) page;
            }

            if (isDisabledElementAndDisabled()) {
                if (LOG.isWarnEnabled()) {
                    LOG.warn("Calling click() ignored because the target element '" + this + "' is disabled.");
                }
                return (P) page;
            }

            if (isInert()) {
                if (LOG.isWarnEnabled()) {
                    LOG.warn("Calling click() ignored because the target element '" + this + "' is inert.");
                }
                return (P) page;
            }
        }

        final boolean attached = isAttachedToPage();
        synchronized (page.getScriptLock()) {
            if (triggerMouseEvents) {
                mouseDown(shiftKey, ctrlKey, altKey, MouseEvent.BUTTON_LEFT);
                if (attached && !isPointerTargetAttached()) {
                    // removed by a listener, there is nothing to click anymore
                    return (P) webClient.getCurrentWindow().getEnclosedPage();
                }
                if (page instanceof HtmlPage htmlPage) {
                    htmlPage.getPopoverManager().hideByClick(this);
                }
            }

            final AbstractJavaScriptEngine<?> jsEngine = webClient.getJavaScriptEngine();
            if (webClient.isJavaScriptEnabled()) {
                jsEngine.holdPosponedActions();
            }
            try {
                final PointerManager pointerManager = triggerMouseEvents && getPageWithPointer() != null
                                                        ? getPageWithPointer().getPointerManager() : null;
                if (handleFocus && (pointerManager == null || !pointerManager.isFocusSuppressed())) {
                    focusByMouse();
                }

                if (triggerMouseEvents) {
                    mouseUp(shiftKey, ctrlKey, altKey, MouseEvent.BUTTON_LEFT);
                    if (attached && !isPointerTargetAttached()) {
                        return (P) webClient.getCurrentWindow().getEnclosedPage();
                    }
                }

                // the click is redirected also if the pointer is captured
                final DomElement clickTarget = pointerManager == null ? this : pointerManager.getClickTarget(this);

                MouseEvent event = null;
                if (webClient.isJavaScriptEnabled()) {
                    event = new PointerEvent(clickTarget.getEventTargetElement(), MouseEvent.TYPE_CLICK, shiftKey,
                            ctrlKey, altKey, MouseEvent.BUTTON_LEFT,
                            pointerManager == null ? 1 : pointerManager.getClickCount());

                    if (clickTarget != this) {
                        pointerManager.initPosition(event, clickTarget);
                    }
                    if (disableProcessLabelAfterBubbling) {
                        event.disableProcessLabelAfterBubbling();
                    }
                    if (labelEvent instanceof MouseEvent mouseEvent) {
                        event.initByLabel(mouseEvent);
                    }
                    else if (!isTrusted) {
                        event.initByClickMethod();
                    }
                    if (!isTrusted) {
                        event.setIsTrusted(false);
                    }
                }
                clickTarget.click(event, shiftKey, ctrlKey, altKey, ignoreVisibility);
            }
            finally {
                if (webClient.isJavaScriptEnabled()) {
                    jsEngine.processPostponedActions();
                }
            }

            return (P) webClient.getCurrentWindow().getEnclosedPage();
        }
    }

    private void focusByMouse() {
        // give focus to current element (if possible) or only remove it from previous one
        DomElement elementToFocus = null;
        if (this instanceof SubmittableElement
            || this instanceof HtmlAnchor anchor
                && isAttributeDefined(anchor.getHrefAttribute())
            || this instanceof HtmlArea area
                && (isAttributeDefined(area.getHrefAttribute())
                    || getPage().getWebClient().getBrowserVersion().hasFeature(JS_AREA_WITHOUT_HREF_FOCUSABLE))
            || this instanceof HtmlElement && ((HtmlElement) this).getTabIndex() != null) {
            elementToFocus = this;
        }
        else if (this instanceof HtmlOption option) {
            elementToFocus = option.getEnclosingSelect();
        }

        if (elementToFocus == null) {
            ((HtmlPage) getPage()).setFocusedElement(null);
        }
        else {
            elementToFocus.focus();
        }
    }

    /**
     * Returns whether the element is inert; this means the element itself or one of the ancestors has
     * an {@code inert} attribute. Inert elements can't be focused or clicked by the user.
     *
     * @return {@code true} if the element is inert
     */
    public boolean isInert() {
        for (DomNode node = this; node != null; node = node.getParentNode()) {
            if (node instanceof HtmlElement element && element.hasAttribute("inert")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the page if it supports the pointer events.
     *
     * @return the page or {@code null}
     */
    private HtmlPage getPageWithPointer() {
        final HtmlPage htmlPage = getHtmlPageOrNull();
        if (htmlPage == null || htmlPage.getEnclosingWindow() == null
                || !htmlPage.getWebClient().isJavaScriptEnabled()) {
            return null;
        }
        return htmlPage;
    }

    private boolean isPointerTargetAttached() {
        final HtmlPage htmlPage = getPageWithPointer();
        return htmlPage == null ? isAttachedToPage()
                                : htmlPage.getPointerManager().isClickTargetAttached(this);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Captures the pointer (the mouse): the following pointer and mouse events are dispatched to this element
     * until the button is released. Has no effect if no button is pressed.
     */
    public void setPointerCapture() {
        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage != null) {
            htmlPage.getPointerManager().setCapture(this);
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Stops the capturing started with {@link #setPointerCapture()}.
     */
    public void releasePointerCapture() {
        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage != null) {
            htmlPage.getPointerManager().releaseCapture(this);
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns whether this element captures the pointer.
     *
     * @return {@code true} if {@link #setPointerCapture()} was called and the capturing is not finished
     */
    public boolean hasPointerCapture() {
        final HtmlPage htmlPage = getPageWithPointer();
        return htmlPage != null && htmlPage.getPointerManager().hasCapture(this);
    }

    /**
     * Returns the event target element. This could be overridden by subclasses to have other targets.
     * The default implementation returns 'this'.
     * @return the event target element.
     */
    protected DomNode getEventTargetElement() {
        return this;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Simulates clicking on this element, returning the page in the window that has the focus
     * after the element has been clicked. Note that the returned page may or may not be the same
     * as the original page, depending on the type of element being clicked, the presence of JavaScript
     * action listeners, etc.
     *
     * @param event the click event used
     * @param shiftKey {@code true} if SHIFT is pressed during the click
     * @param ctrlKey {@code true} if CTRL is pressed during the click
     * @param altKey {@code true} if ALT is pressed during the click
     * @param ignoreVisibility whether to ignore visibility or not
     * @param <P> the page type
     * @return the page contained in the current window as returned by {@link WebClient#getCurrentWindow()}
     * @throws IOException if an IO error occurs
     */
    @SuppressWarnings("unchecked")
    public <P extends Page> P click(final Event event,
                        final boolean shiftKey, final boolean ctrlKey, final boolean altKey,
                        final boolean ignoreVisibility) throws IOException {
        final SgmlPage page = getPage();

        if ((!ignoreVisibility && !isDisplayed()) || isDisabledElementAndDisabled()) {
            return (P) page;
        }

        final WebClient webClient = page.getWebClient();
        if (!webClient.isJavaScriptEnabled()) {
            final Boolean previous = USER_ACTIVATION.get();
            USER_ACTIVATION.set(Boolean.TRUE);
            try {
                doClickStateUpdate(shiftKey, ctrlKey);
            }
            finally {
                USER_ACTIVATION.set(previous);
            }

            webClient.loadDownloadedResponses();
            return (P) getPage().getWebClient().getCurrentWindow().getEnclosedPage();
        }

        if (page.getEnclosingWindow() == null) {
            // the document has no window (e.g. created by DOMParser); the listeners are called and the
            // state of a checkbox changes, but there is no navigation and no form submission
            final boolean stateChanged = isStateUpdateFirst() && doClickStateUpdate(event, shiftKey, ctrlKey);
            doClickFireClickEvent(event);
            if (stateChanged) {
                doClickFireChangeEvent();
            }
            return (P) page;
        }

        // may be different from page when working with "orphaned pages"
        // (ex: clicking a link in a page that is not active anymore)
        final Page contentPage = page.getEnclosingWindow().getEnclosedPage();

        boolean stateUpdated = false;
        boolean changed = false;
        if (isStateUpdateFirst()) {
            changed = doClickStateUpdate(event, shiftKey, ctrlKey);
            stateUpdated = true;
        }

        final ScriptResult scriptResult = doClickFireClickEvent(event);
        final boolean eventIsAborted = event.isAborted(scriptResult);

        final boolean pageAlreadyChanged = contentPage != page.getEnclosingWindow().getEnclosedPage();
        if (!pageAlreadyChanged && !stateUpdated && !eventIsAborted) {
            changed = doClickStateUpdate(event, shiftKey, ctrlKey);
        }

        if (changed) {
            doClickFireChangeEvent();
        }

        webClient.loadDownloadedResponses();
        return (P) getPage().getWebClient().getCurrentWindow().getEnclosedPage();
    }

    /**
     * Calls {@link #doClickStateUpdate(boolean, boolean)}; while the state is updated
     * {@link #isUserActivation()} returns {@code true} if the click is trusted (a click of the user,
     * not the click() method called by a script).
     */
    private boolean doClickStateUpdate(final Event event, final boolean shiftKey, final boolean ctrlKey)
            throws IOException {
        final Boolean previous = USER_ACTIVATION.get();
        USER_ACTIVATION.set(isUserActivation() || event.isIsTrusted());
        try {
            return doClickStateUpdate(shiftKey, ctrlKey);
        }
        finally {
            USER_ACTIVATION.set(previous);
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns whether the click currently processed (e.g. the navigation started by a link) was done
     * by the user (a trusted click event, not the click() method called by a script); the
     * 'transient activation' of the spec. Clicks done without JavaScript support are always done
     * by the user.
     *
     * @return {@code true} if the current click was done by the user
     */
    public static boolean isUserActivation() {
        return Boolean.TRUE.equals(USER_ACTIVATION.get());
    }

    /**
     * This method implements the control state update part of the click action.
     *
     * <p>The default implementation only calls doClickStateUpdate on parent's DomElement (if any).
     * Subclasses requiring different behavior (like {@link HtmlSubmitInput}) will override this method.</p>
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     *
     * @return true if doClickFireEvent method has to be called later on (to signal,
     *         that the value was changed)
     * @throws IOException if an IO error occurs
     */
    protected boolean doClickStateUpdate(final boolean shiftKey, final boolean ctrlKey) throws IOException {
        if (propagateClickStateUpdateToParent()) {
            // needed for instance to perform link doClickAction when a nested element is clicked
            // it should probably be changed to do this at the event level but currently
            // this wouldn't work with JS disabled as events are propagated in the host object tree.
            final DomNode parent = getParentNode();
            if (parent instanceof DomElement element) {
                return element.doClickStateUpdate(false, false);
            }
        }

        return false;
    }

    /**
     * Usually the click is propagated to the parent. Overwrite if you like to disable this.
     * @return true or false
     * @see #doClickStateUpdate(boolean, boolean)
     */
    protected boolean propagateClickStateUpdateToParent() {
        return true;
    }

    /**
     * This method implements the control onchange handler call during the click action.
     */
    protected void doClickFireChangeEvent() {
        // nothing to do, in the default case
    }

    /**
     * This method implements the control onclick handler call during the click action.
     * @param event the click event used
     * @return the script result
     */
    protected ScriptResult doClickFireClickEvent(final Event event) {
        return fireEvent(event);
    }

    /**
     * Simulates double-clicking on this element, returning the page in the window that has the focus
     * after the element has been clicked. Note that the returned page may or may not be the same
     * as the original page, depending on the type of element being clicked, the presence of JavaScript
     * action listeners, etc. Note also that {@link #click()} is automatically called first.
     *
     * @param <P> the page type
     * @return the page that occupies this element's window after the element has been double-clicked
     * @throws IOException if an IO error occurs
     */
    public <P extends Page> P dblClick() throws IOException {
        return dblClick(false, false, false);
    }

    /**
     * Simulates double-clicking on this element, returning the page in the window that has the focus
     * after the element has been clicked. Note that the returned page may or may not be the same
     * as the original page, depending on the type of element being clicked, the presence of JavaScript
     * action listeners, etc. Note also that {@link #click(boolean, boolean, boolean)} is automatically
     * called first.
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the double click
     * @param ctrlKey {@code true} if CTRL is pressed during the double click
     * @param altKey {@code true} if ALT is pressed during the double click
     * @param <P> the page type
     * @return the page that occupies this element's window after the element has been double-clicked
     * @throws IOException if an IO error occurs
     */
    @SuppressWarnings("unchecked")
    public <P extends Page> P dblClick(final boolean shiftKey, final boolean ctrlKey, final boolean altKey)
        throws IOException {
        if (isDisabledElementAndDisabled()) {
            return (P) getPage();
        }

        // call click event first
        P clickPage = click(shiftKey, ctrlKey, altKey);
        if (clickPage != getPage()) {
            LOG.debug("dblClick() is ignored, as click() loaded a different page.");
            return clickPage;
        }

        // call click event a second time
        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage == null) {
            clickPage = click(shiftKey, ctrlKey, altKey);
        }
        else {
            htmlPage.getPointerManager().setClickCount(2);
            try {
                clickPage = click(shiftKey, ctrlKey, altKey);
            }
            finally {
                htmlPage.getPointerManager().setClickCount(1);
            }
        }
        if (clickPage != getPage()) {
            LOG.debug("dblClick() is ignored, as click() loaded a different page.");
            return clickPage;
        }

        final Event event;
        event = new MouseEvent(this, MouseEvent.TYPE_DBL_CLICK, shiftKey, ctrlKey, altKey,
                MouseEvent.BUTTON_LEFT, 2);

        final ScriptResult scriptResult = fireEvent(event);
        if (scriptResult == null) {
            return clickPage;
        }
        return (P) getPage().getWebClient().getCurrentWindow().getEnclosedPage();
    }

    /**
     * Simulates moving the mouse over this element, returning the page which this element's window contains
     * after the mouse move. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @return the page which this element's window contains after the mouse move
     */
    public Page mouseOver() {
        return mouseOver(false, false, false, MouseEvent.BUTTON_LEFT);
    }

    /**
     * Simulates moving the mouse over this element, returning the page which this element's window contains
     * after the mouse move. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the mouse move
     * @param ctrlKey {@code true} if CTRL is pressed during the mouse move
     * @param altKey {@code true} if ALT is pressed during the mouse move
     * @param button the button code, must be {@link MouseEvent#BUTTON_LEFT}, {@link MouseEvent#BUTTON_MIDDLE}
     *        or {@link MouseEvent#BUTTON_RIGHT}
     * @return the page which this element's window contains after the mouse move
     */
    public Page mouseOver(final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final int button) {
        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage == null) {
            return doMouseEvent(MouseEvent.TYPE_MOUSE_OVER, shiftKey, ctrlKey, altKey, button);
        }
        return htmlPage.getPointerManager().mouseOver(this, shiftKey, ctrlKey, altKey, button);
    }

    /**
     * Simulates moving the mouse over this element, returning the page which this element's window contains
     * after the mouse move. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @return the page which this element's window contains after the mouse move
     */
    public Page mouseMove() {
        return mouseMove(false, false, false, MouseEvent.BUTTON_LEFT);
    }

    /**
     * Simulates moving the mouse over this element, returning the page which this element's window contains
     * after the mouse move. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the mouse move
     * @param ctrlKey {@code true} if CTRL is pressed during the mouse move
     * @param altKey {@code true} if ALT is pressed during the mouse move
     * @param button the button code, must be {@link MouseEvent#BUTTON_LEFT}, {@link MouseEvent#BUTTON_MIDDLE}
     *        or {@link MouseEvent#BUTTON_RIGHT}
     * @return the page which this element's window contains after the mouse move
     */
    public Page mouseMove(final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final int button) {
        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage == null) {
            return doMouseEvent(MouseEvent.TYPE_MOUSE_MOVE, shiftKey, ctrlKey, altKey, button);
        }
        return htmlPage.getPointerManager().mouseMove(this, shiftKey, ctrlKey, altKey, button);
    }

    /**
     * Simulates moving the mouse out of this element, returning the page which this element's window contains
     * after the mouse move. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @return the page which this element's window contains after the mouse move
     */
    public Page mouseOut() {
        return mouseOut(false, false, false, MouseEvent.BUTTON_LEFT);
    }

    /**
     * Simulates moving the mouse out of this element, returning the page which this element's window contains
     * after the mouse move. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the mouse move
     * @param ctrlKey {@code true} if CTRL is pressed during the mouse move
     * @param altKey {@code true} if ALT is pressed during the mouse move
     * @param button the button code, must be {@link MouseEvent#BUTTON_LEFT}, {@link MouseEvent#BUTTON_MIDDLE}
     *        or {@link MouseEvent#BUTTON_RIGHT}
     * @return the page which this element's window contains after the mouse move
     */
    public Page mouseOut(final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final int button) {
        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage == null) {
            return doMouseEvent(MouseEvent.TYPE_MOUSE_OUT, shiftKey, ctrlKey, altKey, button);
        }
        return htmlPage.getPointerManager().mouseOut(this, shiftKey, ctrlKey, altKey, button);
    }

    /**
     * Simulates clicking the mouse on this element, returning the page which this element's window contains
     * after the mouse click. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @return the page which this element's window contains after the mouse click
     */
    public Page mouseDown() {
        return mouseDown(false, false, false, MouseEvent.BUTTON_LEFT);
    }

    /**
     * Simulates clicking the mouse on this element, returning the page which this element's window contains
     * after the mouse click. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the mouse click
     * @param ctrlKey {@code true} if CTRL is pressed during the mouse click
     * @param altKey {@code true} if ALT is pressed during the mouse click
     * @param button the button code, must be {@link MouseEvent#BUTTON_LEFT}, {@link MouseEvent#BUTTON_MIDDLE}
     *        or {@link MouseEvent#BUTTON_RIGHT}
     * @return the page which this element's window contains after the mouse click
     */
    public Page mouseDown(final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final int button) {
        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage == null) {
            return doMouseEvent(MouseEvent.TYPE_MOUSE_DOWN, shiftKey, ctrlKey, altKey, button);
        }
        return htmlPage.getPointerManager().mouseDown(this, shiftKey, ctrlKey, altKey, button);
    }

    /**
     * Simulates releasing the mouse click on this element, returning the page which this element's window contains
     * after the mouse click release. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @return the page which this element's window contains after the mouse click release
     */
    public Page mouseUp() {
        return mouseUp(false, false, false, MouseEvent.BUTTON_LEFT);
    }

    /**
     * Simulates releasing the mouse click on this element, returning the page which this element's window contains
     * after the mouse click release. The returned page may or may not be the same as the original page, depending
     * on JavaScript event handlers, etc.
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the mouse click release
     * @param ctrlKey {@code true} if CTRL is pressed during the mouse click release
     * @param altKey {@code true} if ALT is pressed during the mouse click release
     * @param button the button code, must be {@link MouseEvent#BUTTON_LEFT}, {@link MouseEvent#BUTTON_MIDDLE}
     *        or {@link MouseEvent#BUTTON_RIGHT}
     * @return the page which this element's window contains after the mouse click release
     */
    public Page mouseUp(final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final int button) {
        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage == null) {
            return doMouseEvent(MouseEvent.TYPE_MOUSE_UP, shiftKey, ctrlKey, altKey, button);
        }
        return htmlPage.getPointerManager().mouseUp(this, shiftKey, ctrlKey, altKey, button);
    }

    /**
     * Simulates right clicking the mouse on this element, returning the page which this element's window
     * contains after the mouse click. The returned page may or may not be the same as the original page,
     * depending on JavaScript event handlers, etc.
     *
     * @return the page which this element's window contains after the mouse click
     */
    public Page rightClick() {
        return rightClick(false, false, false);
    }

    /**
     * Simulates right clicking the mouse on this element, returning the page which this element's window
     * contains after the mouse click. The returned page may or may not be the same as the original page,
     * depending on JavaScript event handlers, etc.
     *
     * @param shiftKey {@code true} if SHIFT is pressed during the mouse click
     * @param ctrlKey {@code true} if CTRL is pressed during the mouse click
     * @param altKey {@code true} if ALT is pressed during the mouse click
     * @return the page which this element's window contains after the mouse click
     */
    public Page rightClick(final boolean shiftKey, final boolean ctrlKey, final boolean altKey) {
        final Page mouseDownPage = mouseDown(shiftKey, ctrlKey, altKey, MouseEvent.BUTTON_RIGHT);
        if (mouseDownPage != getPage()) {
            LOG.debug("rightClick() is incomplete, as mouseDown() loaded a different page.");
            return mouseDownPage;
        }

        final HtmlPage htmlPage = getPageWithPointer();
        if (htmlPage != null && !htmlPage.getPointerManager().isFocusSuppressed()
                && isAttachedToPage() && !isDisabledElementAndDisabled()) {
            focusByMouse();
        }

        final Page mouseUpPage = mouseUp(shiftKey, ctrlKey, altKey, MouseEvent.BUTTON_RIGHT);
        if (mouseUpPage != getPage()) {
            LOG.debug("rightClick() is incomplete, as mouseUp() loaded a different page.");
            return mouseUpPage;
        }

        if (htmlPage != null) {
            final Page auxClickPage = htmlPage.getPointerManager().auxClick(this, shiftKey, ctrlKey, altKey,
                                            MouseEvent.BUTTON_RIGHT);
            if (auxClickPage != getPage()) {
                LOG.debug("rightClick() is incomplete, as the auxclick event loaded a different page.");
                return auxClickPage;
            }
        }

        return doMouseEvent(MouseEvent.TYPE_CONTEXT_MENU, shiftKey, ctrlKey, altKey, MouseEvent.BUTTON_RIGHT);
    }

    /**
     * Simulates the specified mouse event, returning the page which this element's window contains after the event.
     * The returned page may or may not be the same as the original page, depending on JavaScript event handlers, etc.
     *
     * @param eventType the mouse event type to simulate
     * @param shiftKey {@code true} if SHIFT is pressed during the mouse event
     * @param ctrlKey {@code true} if CTRL is pressed during the mouse event
     * @param altKey {@code true} if ALT is pressed during the mouse event
     * @param button the button code, must be {@link MouseEvent#BUTTON_LEFT}, {@link MouseEvent#BUTTON_MIDDLE}
     *        or {@link MouseEvent#BUTTON_RIGHT}
     * @return the page which this element's window contains after the event
     */
    Page doMouseEvent(final String eventType, final boolean shiftKey, final boolean ctrlKey,
        final boolean altKey, final int button) {
        final SgmlPage page = getPage();
        final WebClient webClient = getPage().getWebClient();
        if (!webClient.isJavaScriptEnabled()) {
            return page;
        }

        final boolean isPress = MouseEvent.TYPE_MOUSE_DOWN.equals(eventType);
        if ((isPress || MouseEvent.TYPE_MOUSE_UP.equals(eventType)) && isDisabledElementAndDisabled()) {
            // there are only pointer events
            return page;
        }

        final PointerManager pointerManager = page instanceof HtmlPage htmlPage ? htmlPage.getPointerManager() : null;

        final ScriptResult scriptResult;
        final MouseEvent event;
        if (MouseEvent.TYPE_CONTEXT_MENU.equals(eventType)) {
            final BrowserVersion browserVersion = webClient.getBrowserVersion();
            if (browserVersion.hasFeature(EVENT_CONTEXT_MENU_HAS_DETAIL_1)) {
                event = new PointerEvent(this, eventType, shiftKey, ctrlKey, altKey, button, 1);
            }
            else {
                event = new PointerEvent(this, eventType, shiftKey, ctrlKey, altKey, button, 0);
            }
        }
        else if (MouseEvent.TYPE_DBL_CLICK.equals(eventType)) {
            event = new MouseEvent(this, eventType, shiftKey, ctrlKey, altKey, button, 2);
        }
        else if (isPress || MouseEvent.TYPE_MOUSE_UP.equals(eventType)) {
            event = new MouseEvent(this, eventType, shiftKey, ctrlKey, altKey, button,
                            pointerManager == null ? 1 : pointerManager.getClickCount());
        }
        else {
            event = new MouseEvent(this, eventType, shiftKey, ctrlKey, altKey, button, 0);
        }
        if (pointerManager != null) {
            event.setButtons(pointerManager.getButtons());
            if (!MouseEvent.TYPE_DBL_CLICK.equals(eventType) && !MouseEvent.TYPE_CONTEXT_MENU.equals(eventType)) {
                pointerManager.initPosition(event, this);
            }
        }
        scriptResult = fireEvent(event);
        if (isPress && pointerManager != null && event.isAborted(scriptResult)) {
            pointerManager.mouseDownCanceled();
        }

        final Page currentPage;
        if (scriptResult == null) {
            currentPage = page;
        }
        else {
            currentPage = webClient.getCurrentWindow().getEnclosedPage();
        }

        final boolean mouseOver = !MouseEvent.TYPE_MOUSE_OUT.equals(eventType);
        if (mouseOver_ != mouseOver) {
            mouseOver_ = mouseOver;

            page.clearComputedStyles();
        }

        return currentPage;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Shortcut for {@link #fireEvent(Event)}.
     * @param eventType the event type (like "load", "click")
     * @return the execution result, or {@code null} if nothing is executed
     */
    public ScriptResult fireEvent(final String eventType) {
        if (getPage().getWebClient().isJavaScriptEnabled()) {
            return fireEvent(new Event(this, eventType));
        }
        return null;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Fires the event on the element. Nothing is done if JavaScript is disabled.
     * @param event the event to fire
     * @return the execution result, or {@code null} if nothing is executed
     */
    public ScriptResult fireEvent(final Event event) {
        final WebClient client = getPage().getWebClient();
        if (!client.isJavaScriptEnabled()) {
            return null;
        }

        if (!handles(event)) {
            return null;
        }

        if (LOG.isDebugEnabled()) {
            LOG.debug("Firing " + event);
        }

        final EventTarget jsElt = getScriptableObject();
        final ScriptResult result = ((JavaScriptEngine) client.getJavaScriptEngine())
                                        .callSecured(cx -> jsElt.fireEvent(event), getHtmlPageOrNull());
        if (event.isAborted(result)) {
            preventDefault();
        }
        return result;
    }

    /**
     * This method is called if the current fired event is canceled by <code>preventDefault()</code>.
     *
     * <p>The default implementation does nothing.</p>
     */
    protected void preventDefault() {
        // Empty by default; override as needed.
    }

    /**
     * Sets the focus on this element.
     */
    public void focus() {
        if (!(this instanceof SubmittableElement
            || this instanceof HtmlAnchor anchor && isAttributeDefined(anchor.getHrefAttribute())
            || this instanceof HtmlArea area
                && (isAttributeDefined(area.getHrefAttribute())
                    || getPage().getWebClient().getBrowserVersion().hasFeature(JS_AREA_WITHOUT_HREF_FOCUSABLE))
            || this instanceof HtmlElement && ((HtmlElement) this).getTabIndex() != null)) {
            return;
        }

        final HtmlPage page = (HtmlPage) getPage();
        if (page.getEnclosingWindow() == null) {
            // e.g. created by DOMParser, not rendered and therefore not focusable
            return;
        }

        if (!isDisplayed() || isDisabledElementAndDisabled() || isInert()) {
            return;
        }

        page.setFocusedElement(this);
    }

    /**
     * Removes focus from this element.
     */
    public void blur() {
        final HtmlPage page = (HtmlPage) getPage();
        if (page.getFocusedElement() != this) {
            return;
        }

        page.setFocusedElement(null);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Gets notified that it has lost the focus.
     */
    public void removeFocus() {
        // nothing
    }

    /**
     * Returns {@code true} if state updates should be done before onclick event handling. This method
     * returns {@code false} by default, and is expected to be overridden to return {@code true} by
     * derived classes like {@link HtmlCheckBoxInput}.
     * @return {@code true} if state updates should be done before onclick event handling
     */
    protected boolean isStateUpdateFirst() {
        return false;
    }

    /**
     * Returns whether the Mouse is currently over this element or not.
     * @return whether the Mouse is currently over this element or not
     */
    public boolean isMouseOver() {
        if (mouseOver_) {
            return true;
        }
        for (final DomElement child : getChildElements()) {
            if (child.isMouseOver()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the element would be selected by the specified selector string; otherwise, returns false.
     * @param selectorString the selector to test
     * @param scope the context scope node used for evaluating relative selectors like :scope
     * @return true if the element would be selected by the specified selector string; otherwise, returns false.
     */
    public boolean matches(final String selectorString, final DomNode scope) {
        try {
            final WebClient webClient = getPage().getWebClient();
            final SelectorList selectorList = getSelectorList(selectorString, webClient);

            if (selectorList != null) {
                for (final Selector selector : selectorList) {
                    if (CssStyleSheet.selects(webClient.getBrowserVersion(), this, selector, null, scope, true, true)) {
                        return true;
                    }
                }
            }
            return false;
        }
        catch (final IOException e) {
            throw new CSSException("Error parsing CSS selectors from '" + selectorString + "': " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setNodeValue(final String value) {
        // Default behavior is to do nothing, overridden in some subclasses
    }

    /**
     * Callback method which allows different HTML element types to perform custom
     * initialization of computed styles. For example, body elements in most browsers
     * have default values for their margins.
     *
     * @param style the style to initialize
     */
    public void setDefaults(final ComputedCssStyleDeclaration style) {
        // Empty by default; override as necessary.
    }

    /**
     * Replaces all child elements of this element with the supplied value parsed as html.
     * @param source the new value for the contents of this element
     * @throws SAXException in case of error
     * @throws IOException in case of error
     */
    public void setInnerHtml(final String source) throws SAXException, IOException {
        removeAllChildren();
        getPage().clearComputedStylesUpToRoot(this);

        if (source != null) {
            parseHtmlSnippet(source);
        }
    }

    /**
     * Returns whether the xmlns attributes of this element are namespace declarations. For the html elements of
     * a (non XHTML) html document they are only plain attributes.
     * @return {@code true} if the xmlns attributes are namespace declarations
     */
    boolean hasNamespaceDeclarations() {
        final HtmlPage page = getHtmlPageOrNull();
        return page == null || page instanceof XHtmlPage || !Html.XHTML_NAMESPACE.equals(getNamespaceURI());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void processImportNode(final SgmlPage page) {
        super.processImportNode(page);

        // the attributes are not part of the descendants
        for (final DomAttr attribute : attributes_.values()) {
            attribute.processImportNode(page);
        }
    }
}
