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

import static org.htmlunit.BrowserVersionFeatures.JS_NODE_LOOKUP_NAMESPACE_ONLY_DECLARATIONS;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.htmlunit.SgmlPage;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.RhinoException;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.cssparser.parser.CSSException;
import org.htmlunit.html.DomAttr;
import org.htmlunit.html.DomCharacterData;
import org.htmlunit.html.DomDocumentFragment;
import org.htmlunit.html.DomDocumentType;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomProcessingInstruction;
import org.htmlunit.html.DomText;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlInlineFrame;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.Element;
import org.htmlunit.javascript.host.NamedNodeMap;
import org.htmlunit.javascript.host.event.EventTarget;
import org.htmlunit.javascript.host.html.HTMLCollection;
import org.htmlunit.util.StringUtils;
import org.htmlunit.xml.XmlPage;

/**
 * The JavaScript object {@code Node} which is the base class for all DOM
 * objects. This will typically wrap an instance of {@link DomNode}.
 *
 * @author Mike Bowler
 * @author David K. Taylor
 * @author Barnaby Court
 * @author Christian Sell
 * @author George Murnock
 * @author Chris Erskine
 * @author Bruce Faulkner
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 */
@JsxClass
public class Node extends EventTarget {

    /**
     * The node is an element.
     *
     * @see org.w3c.dom.Node#ELEMENT_NODE
     */
    @JsxConstant
    public static final int ELEMENT_NODE = org.w3c.dom.Node.ELEMENT_NODE;

    /**
     * The node is an attribute.
     *
     * @see org.w3c.dom.Node#ATTRIBUTE_NODE
     */
    @JsxConstant
    public static final int ATTRIBUTE_NODE = org.w3c.dom.Node.ATTRIBUTE_NODE;

    /**
     * The node is a text node.
     *
     * @see org.w3c.dom.Node#TEXT_NODE
     */
    @JsxConstant
    public static final int TEXT_NODE = org.w3c.dom.Node.TEXT_NODE;

    /**
     * The node is a CDATA section.
     *
     * @see org.w3c.dom.Node#CDATA_SECTION_NODE
     */
    @JsxConstant
    public static final int CDATA_SECTION_NODE = org.w3c.dom.Node.CDATA_SECTION_NODE;

    /**
     * The node is an entity reference.
     *
     * @see org.w3c.dom.Node#ENTITY_REFERENCE_NODE
     */
    @JsxConstant
    public static final int ENTITY_REFERENCE_NODE = org.w3c.dom.Node.ENTITY_REFERENCE_NODE;

    /**
     * The node is an entity.
     *
     * @see org.w3c.dom.Node#ENTITY_NODE
     */
    @JsxConstant
    public static final int ENTITY_NODE = org.w3c.dom.Node.ENTITY_NODE;

    /**
     * The node is a processing instruction.
     *
     * @see org.w3c.dom.Node#PROCESSING_INSTRUCTION_NODE
     */
    @JsxConstant
    public static final int PROCESSING_INSTRUCTION_NODE = org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE;

    /**
     * The node is a comment.
     *
     * @see org.w3c.dom.Node#COMMENT_NODE
     */
    @JsxConstant
    public static final int COMMENT_NODE = org.w3c.dom.Node.COMMENT_NODE;

    /**
     * The node is a document.
     *
     * @see org.w3c.dom.Node#DOCUMENT_NODE
     */
    @JsxConstant
    public static final int DOCUMENT_NODE = org.w3c.dom.Node.DOCUMENT_NODE;

    /**
     * The node is a document type.
     *
     * @see org.w3c.dom.Node#DOCUMENT_TYPE_NODE
     */
    @JsxConstant
    public static final int DOCUMENT_TYPE_NODE = org.w3c.dom.Node.DOCUMENT_TYPE_NODE;

    /**
     * The node is a document fragment.
     *
     * @see org.w3c.dom.Node#DOCUMENT_FRAGMENT_NODE
     */
    @JsxConstant
    public static final int DOCUMENT_FRAGMENT_NODE = org.w3c.dom.Node.DOCUMENT_FRAGMENT_NODE;

    /**
     * The node is a notation.
     *
     * @see org.w3c.dom.Node#NOTATION_NODE
     */
    @JsxConstant
    public static final int NOTATION_NODE = org.w3c.dom.Node.NOTATION_NODE;

    /**
     * The nodes are disconnected.
     *
     * @see org.w3c.dom.Node#DOCUMENT_POSITION_DISCONNECTED
     */
    @JsxConstant
    public static final int DOCUMENT_POSITION_DISCONNECTED = org.w3c.dom.Node.DOCUMENT_POSITION_DISCONNECTED;

    /**
     * The reference node precedes the other node.
     *
     * @see org.w3c.dom.Node#DOCUMENT_POSITION_PRECEDING
     */
    @JsxConstant
    public static final int DOCUMENT_POSITION_PRECEDING = org.w3c.dom.Node.DOCUMENT_POSITION_PRECEDING;

    /**
     * The reference node follows the other node.
     *
     * @see org.w3c.dom.Node#DOCUMENT_POSITION_FOLLOWING
     */
    @JsxConstant
    public static final int DOCUMENT_POSITION_FOLLOWING = org.w3c.dom.Node.DOCUMENT_POSITION_FOLLOWING;

    /**
     * The reference node contains the other node.
     *
     * @see org.w3c.dom.Node#DOCUMENT_POSITION_CONTAINS
     */
    @JsxConstant
    public static final int DOCUMENT_POSITION_CONTAINS = org.w3c.dom.Node.DOCUMENT_POSITION_CONTAINS;

    /**
     * The reference node is contained by the other node.
     *
     * @see org.w3c.dom.Node#DOCUMENT_POSITION_CONTAINED_BY
     */
    @JsxConstant
    public static final int DOCUMENT_POSITION_CONTAINED_BY = org.w3c.dom.Node.DOCUMENT_POSITION_CONTAINED_BY;

    /**
     * The document position is implementation-specific.
     *
     * @see org.w3c.dom.Node#DOCUMENT_POSITION_IMPLEMENTATION_SPECIFIC
     */
    @JsxConstant
    public static final int DOCUMENT_POSITION_IMPLEMENTATION_SPECIFIC
        = org.w3c.dom.Node.DOCUMENT_POSITION_IMPLEMENTATION_SPECIFIC;

    /** "Live" child nodes collection; has to be a member to have equality (==) working. */
    private NodeList childNodes_;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Gets the JavaScript property {@code nodeType} for the current node.
     * @return the node type
     */
    @JsxGetter
    public int getNodeType() {
        return getDomNodeOrDie().getNodeType();
    }

    /**
     * Gets the JavaScript property {@code nodeName} for the current node.
     * @return the node name
     */
    @JsxGetter
    public String getNodeName() {
        return getDomNodeOrDie().getNodeName();
    }

    /**
     * Gets the JavaScript property {@code nodeValue} for the current node.
     * @return the node value
     */
    @JsxGetter
    public String getNodeValue() {
        return getDomNodeOrDie().getNodeValue();
    }

    /**
     * Sets the JavaScript property {@code nodeValue} for the current node.
     * @param newValue the new node value
     */
    @JsxSetter
    public void setNodeValue(final Object newValue) {
        // null and undefined are converted to an empty string
        final String value = toNullableString(newValue);
        getDomNodeOrDie().setNodeValue(value == null ? "" : value);
    }

    /**
     * Adds a DOM node to the node.
     * @param childObject the node to add to this node
     * @return the newly added child node
     */
    @JsxFunction
    public Node appendChild(final Object childObject) {
        final Node childNode = toNode(childObject, "appendChild", 1);
        final DomNode childDomNode = childNode.getDomNodeOrDie();
        insertNode(childDomNode, null);

        initInlineFrameIfNeeded(childDomNode);
        for (final HtmlElement htmlElement : childDomNode.getHtmlElementDescendants()) {
            initInlineFrameIfNeeded(htmlElement);
        }
        return childNode;
    }

    /**
     * Checks that the given argument of a DOM function is a node; like in the browsers,
     * a {@code TypeError} is thrown otherwise.
     *
     * @param arg the argument
     * @param functionName the name of the function (for the error message)
     * @param index the (1-based) index of the argument (for the error message)
     * @return the node
     */
    private static Node toNode(final Object arg, final String functionName, final int index) {
        if (arg instanceof Node node) {
            return node;
        }
        throw JavaScriptEngine.typeError("Failed to execute '" + functionName + "' on 'Node': parameter "
                + index + " is not of type 'Node'.");
    }

    /**
     * If we have added a new iframe that
     * had no source attribute, we have to take care the
     * 'onload' handler is triggered.
     */
    private static void initInlineFrameIfNeeded(final DomNode childDomNode) {
        if (childDomNode instanceof HtmlInlineFrame frame) {
            if (!DomElement.isAttributeDefined(frame.getSrcAttribute())) {
                frame.loadInnerPage();
            }
        }
    }

    /**
     * Add a DOM node as a child to this node before the referenced node.
     * If the referenced node is null, append to the end.
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method
     * @param function the function
     * @return the newly added child node
     */
    @JsxFunction(length = 2)
    public static Node insertBefore(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        return JavaScriptEngine.checkThis(thisObj, Node.class).insertBeforeImpl(args);
    }

    /**
     * Add a DOM node as a child to this node before the referenced node.
     * If the referenced node is null, append to the end.
     * @param args the arguments
     * @return the newly added child node
     */
    protected Node insertBeforeImpl(final Object[] args) {
        if (args.length < 1) {
            throw JavaScriptEngine.typeError(
                    "Failed to execute 'insertBefore' on 'Node': 2 arguments required, but only 0 present.");
        }

        final Object newChildObject = args[0];
        final Object refChildObject;
        if (args.length > 1) {
            refChildObject = args[1];
        }
        else {
            refChildObject = JavaScriptEngine.UNDEFINED;
        }

        final Node newChild = toNode(newChildObject, "insertBefore", 1);

        // extract refChild
        final DomNode refChildNode;
        if (JavaScriptEngine.isUndefined(refChildObject)) {
            if (args.length == 2) {
                refChildNode = null;
            }
            else {
                throw JavaScriptEngine.typeError(
                        "Failed to execute 'insertBefore' on 'Node': 2 arguments required, but only 1 present.");
            }
        }
        else if (refChildObject == null) {
            refChildNode = null;
        }
        else {
            refChildNode = toNode(refChildObject, "insertBefore", 2).getDomNodeOrDie();
        }

        insertNode(newChild.getDomNodeOrDie(), refChildNode);
        return newChild;
    }

    /**
     * Inserts the node before the given child; if the node already has a parent it is moved.
     *
     * @param newNode the node to insert
     * @param refNode the child the node is inserted before, {@code null} to append the node
     */
    private void insertNode(final DomNode newNode, final DomNode refNode) {
        checkInsertion(newNode, refNode, null);
        final DomNode ref = refNode == newNode ? newNode.getNextSibling() : refNode;
        getDomNodeOrDie().insertBefore(newNode, ref);
    }

    /**
     * Inserts the node into the given parent after checking that this is possible; if the node already has a
     * parent it is moved.
     *
     * @param parent the future parent of the node
     * @param newNode the node to insert
     * @param refNode the child of the parent the node is inserted before, {@code null} to append the node
     */
    protected static void insertNode(final DomNode parent, final DomNode newNode, final DomNode refNode) {
        final Node parentNode = parent.getScriptableObject();
        parentNode.insertNode(newNode, refNode);
    }

    /**
     * Throws an exception if it is not possible to insert the node.
     *
     * @param newNode the node to insert
     * @param refNode the child the node is inserted before or {@code null}
     * @param replacedNode the child that will be replaced or {@code null}
     *
     * @see <a href="https://dom.spec.whatwg.org/#concept-node-ensure-pre-insertion-validity">
     *     DOM Standard - ensure pre-insertion validity</a>
     */
    private void checkInsertion(final DomNode newNode, final DomNode refNode, final DomNode replacedNode) {
        final DomNode parent = getDomNodeOrDie();
        if (!(parent instanceof SgmlPage || parent instanceof DomDocumentFragment || parent instanceof DomElement)) {
            throw hierarchyRequestError("This node type does not support children.");
        }
        if (newNode.isAncestorOf(parent)) {
            throw hierarchyRequestError("Node cannot be inserted at the specified point in the hierarchy");
        }
        if (refNode != null && refNode.getParentNode() != parent) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "The node before which the new node is to be inserted is not a child of this node.",
                    DOMException.NOT_FOUND_ERR);
        }

        final boolean isDocument = parent instanceof SgmlPage;
        final boolean allowed = newNode instanceof DomDocumentFragment
                || newNode instanceof DomElement
                || newNode instanceof DomCharacterData && !(isDocument && newNode instanceof DomText)
                || newNode instanceof DomDocumentType && isDocument;
        if (!allowed) {
            throw hierarchyRequestError("Nodes of type '" + newNode.getNodeName()
                    + "' may not be inserted inside nodes of type '" + parent.getNodeName() + "'.");
        }

        if (isDocument) {
            checkInsertionIntoDocument(newNode, refNode, replacedNode);
        }
    }

    /**
     * Throws an exception if the node can't be a child of a document. A document has only one element, and only one
     * doctype before the element.
     *
     * @param newNode the node to insert
     * @param refNode the child the node is inserted before or {@code null}
     * @param replacedNode the child that will be replaced or {@code null}
     */
    private void checkInsertionIntoDocument(final DomNode newNode, final DomNode refNode,
            final DomNode replacedNode) {
        int elements = 0;
        if (newNode instanceof DomDocumentFragment) {
            for (final DomNode child : newNode.getChildren()) {
                if (child instanceof DomText) {
                    throw hierarchyRequestError("A text node can't be the child of a document.");
                }
                if (child instanceof DomElement) {
                    elements++;
                }
            }
        }
        else if (newNode instanceof DomElement) {
            elements = 1;
        }

        boolean refFound = false;
        for (final DomNode child : getDomNodeOrDie().getChildren()) {
            refFound = refFound || child == refNode;
            if (child == replacedNode) {
                continue;
            }

            if (child instanceof DomElement) {
                if (elements > 0) {
                    elements++;
                }
                if (newNode instanceof DomDocumentType && !refFound) {
                    throw hierarchyRequestError("The doctype has to be inserted before the element.");
                }
            }
            else if (child instanceof DomDocumentType
                        && (newNode instanceof DomDocumentType || elements > 0 && refFound)) {
                throw hierarchyRequestError("Only one doctype before the element is allowed.");
            }
        }
        if (elements > 1) {
            throw hierarchyRequestError("Only one element on document allowed.");
        }
    }

    private RhinoException hierarchyRequestError(final String message) {
        return JavaScriptEngine.asJavaScriptException(getWindow(), message, DOMException.HIERARCHY_REQUEST_ERR);
    }

    /**
     * Removes the DOM node from its parent.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ChildNode/remove">MDN documentation</a>
     */
    protected void remove() {
        getDomNodeOrDie().remove();
    }

    /**
     * Removes a DOM node from this node.
     * @param childObject the node to remove from this node
     * @return the removed child node
     */
    @JsxFunction
    public Node removeChild(final Object childObject) {
        final Node childObjectNode = toNode(childObject, "removeChild", 1);

        // Get XML node for the DOM node passed in
        final DomNode childDomNode = childObjectNode.getDomNodeOrDie();

        if (childDomNode.getParentNode() != getDomNodeOrDie()) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    "Failed to execute 'removeChild' on '"
                            + this + "': The node to be removed is not a child of this node.",
                    DOMException.NOT_FOUND_ERR);
        }
        // Remove the child from the parent node
        childDomNode.remove();
        return childObjectNode;
    }

    /**
     * Replaces a child DOM node with another DOM node.
     * @param newChildObject the node to add as a child of this node
     * @param oldChildObject the node to remove as a child of this node
     * @return the removed child node
     */
    @JsxFunction
    public Node replaceChild(final Object newChildObject, final Object oldChildObject) {
        final Node newChild = toNode(newChildObject, "replaceChild", 1);
        final Node oldChild = toNode(oldChildObject, "replaceChild", 2);

        final DomNode newDomNode = newChild.getDomNodeOrDie();
        final DomNode oldDomNode = oldChild.getDomNodeOrDie();
        checkInsertion(newDomNode, oldDomNode, oldDomNode);

        if (newDomNode != oldDomNode) {
            DomNode refNode = oldDomNode.getNextSibling();
            if (refNode == newDomNode) {
                refNode = newDomNode.getNextSibling();
            }
            oldDomNode.remove();
            getDomNodeOrDie().insertBefore(newDomNode, refNode);
        }
        return oldChild;
    }

    /**
     * Implementation of moveBefore() of the ParentNode mixin
     * (available for Element, Document and DocumentFragment, but not for Node).
     * Moves a given node inside the invoking node as a direct child, before a given reference node.
     *
     * @param thisObj the parent node
     * @param args the arguments passed into the JavaScript function
     * @param interfaceName the name of the interface used for the error messages (e.g. 'Element')
     */
    protected static void moveBeforeImpl(final Scriptable thisObj, final Object[] args,
            final String interfaceName) {
        if (args.length < 2) {
            throw JavaScriptEngine.typeError(
                    "Failed to execute 'moveBefore' on '" + interfaceName + "': 2 arguments required, but only "
                    + args.length + " present.");
        }

        if (!(args[0] instanceof Node movedNode)) {
            throw JavaScriptEngine.typeError(
                    "Failed to execute 'moveBefore' on '" + interfaceName + "': parameter 1 is not of type 'Node'.");
        }

        // the reference node is nullable; undefined is converted to null
        final Object referenceNodeObject = JavaScriptEngine.isUndefined(args[1]) ? null : args[1];
        if (referenceNodeObject != null && !(referenceNodeObject instanceof Node)) {
            throw JavaScriptEngine.typeError(
                    "Failed to execute 'moveBefore' on '" + interfaceName + "': parameter 2 is not of type 'Node'.");
        }

        final Node node = JavaScriptEngine.checkThis(thisObj, Node.class);
        try {
            node.getDomNodeOrDie().moveBefore(movedNode.getDomNodeOrDie(),
                    referenceNodeObject instanceof Node referenceNode ? referenceNode.getDomNodeOrDie() : null);
        }
        catch (final org.w3c.dom.DOMException e) {
            throw JavaScriptEngine.asJavaScriptException(
                    node.getWindow(),
                    "Failed to execute 'moveBefore' on '" + interfaceName + "': " + e.getMessage(),
                    e.code, e);
        }
    }

    /**
     * Clones this node.
     * @param deep if {@code true}, recursively clones all descendants
     * @return the newly cloned node
     */
    @JsxFunction(length = 0)
    public Node cloneNode(final boolean deep) {
        final DomNode domNode = getDomNodeOrDie();
        final DomNode clonedNode = domNode.cloneNode(deep);

        return getJavaScriptNode(clonedNode);
    }

    /**
     * Determines whether this node is structurally equal to the specified node.
     *
     * @param other the node to compare with
     * @return {@code true} if the two nodes are structurally equal
     * @see <a href="https://dom.spec.whatwg.org/#concept-node-equals">WHATWG DOM: concept-node-equals</a>
     */
    @JsxFunction
    public boolean isEqualNode(final Node other) {
        return other != null && isEqual(getDomNodeOrDie(), other.getDomNodeOrDie());
    }

    /**
     * Compares two nodes and all descendants.
     *
     * @param node the first node
     * @param other the second node
     * @return {@code true} if the nodes are equal
     *
     * @see <a href="https://dom.spec.whatwg.org/#concept-node-equals">DOM Standard - equals</a>
     */
    private static boolean isEqual(final DomNode node, final DomNode other) {
        if (node == other) {
            return true;
        }
        if (node.getNodeType() != other.getNodeType()) {
            return false;
        }

        final boolean equal;
        if (node instanceof DomDocumentType docType) {
            final DomDocumentType otherDocType = (DomDocumentType) other;
            equal = Objects.equals(docType.getName(), otherDocType.getName())
                    && Objects.equals(docType.getPublicId(), otherDocType.getPublicId())
                    && Objects.equals(docType.getSystemId(), otherDocType.getSystemId());
        }
        else if (node instanceof DomElement element) {
            equal = isEqualElement(element, (DomElement) other);
        }
        else if (node instanceof DomAttr attr) {
            equal = isEqualAttribute(attr, (DomAttr) other);
        }
        else if (node instanceof DomProcessingInstruction) {
            equal = Objects.equals(node.getNodeName(), other.getNodeName())
                    && Objects.equals(node.getNodeValue(), other.getNodeValue());
        }
        else {
            // null for documents and fragments
            equal = Objects.equals(node.getNodeValue(), other.getNodeValue());
        }
        if (!equal) {
            return false;
        }

        DomNode child = node.getFirstChild();
        DomNode otherChild = other.getFirstChild();
        while (child != null && otherChild != null) {
            if (!isEqual(child, otherChild)) {
                return false;
            }
            child = child.getNextSibling();
            otherChild = otherChild.getNextSibling();
        }
        return child == null && otherChild == null;
    }

    private static boolean isEqualElement(final DomElement element, final DomElement other) {
        final Collection<DomAttr> attributes = element.getAttributesMap().values();
        final Collection<DomAttr> otherAttributes = other.getAttributesMap().values();
        return Objects.equals(element.getNamespaceURI(), other.getNamespaceURI())
                && Objects.equals(element.getPrefix(), other.getPrefix())
                && Objects.equals(element.getLocalName(), other.getLocalName())
                && attributes.size() == otherAttributes.size()
                && attributes.stream().allMatch(
                        attr -> otherAttributes.stream().anyMatch(otherAttr -> isEqualAttribute(attr, otherAttr)));
    }

    private static boolean isEqualAttribute(final DomAttr attr, final DomAttr other) {
        return Objects.equals(attr.getNamespaceURI(), other.getNamespaceURI())
                && Objects.equals(attr.getLocalName(), other.getLocalName())
                && Objects.equals(attr.getValue(), other.getValue());
    }

    /**
     * Determines whether this node and the specified node are the same object.
     *
     * @param other the node to test against
     * @return {@code true} if this node is the same node as the given one
     */
    @JsxFunction
    public boolean isSameNode(final Object other) {
        return this == other;
    }

    /**
     * Returns whether this node has any child nodes.
     *
     * @return {@code true} if this node has any child nodes
     */
    @JsxFunction
    public boolean hasChildNodes() {
        return getDomNodeOrDie().getChildren().iterator().hasNext();
    }

    /**
     * Returns the namespace prefix for the specified namespace URI.
     *
     * @param namespace the namespace URI
     * @return the corresponding namespace prefix, or {@code null} if none exists;
     *         if multiple prefixes are possible, the first one is returned
     */
    @JsxFunction
    public String lookupPrefix(final Object namespace) {
        return getDomNodeOrDie().lookupPrefix(toNullableString(namespace));
    }

    /**
     * Returns the namespace URI for the specified prefix.
     *
     * @param prefix the prefix; {@code null} or an empty string for the default namespace
     * @return the corresponding namespace URI, or {@code null} if none exists
     */
    @JsxFunction
    public String lookupNamespaceURI(final Object prefix) {
        return getDomNodeOrDie().lookupNamespaceURI(toNullableString(prefix),
                    getBrowserVersion().hasFeature(JS_NODE_LOOKUP_NAMESPACE_ONLY_DECLARATIONS));
    }

    /**
     * Returns whether the specified namespace URI is the default namespace of this node.
     *
     * @param namespace the namespace URI; {@code null} or an empty string for no namespace
     * @return {@code true} if this is the default namespace
     */
    @JsxFunction
    public boolean isDefaultNamespace(final Object namespace) {
        final String defaultNamespace = lookupNamespaceURI(null);
        final String namespaceURI = toNullableString(namespace);
        if (StringUtils.isEmptyOrNull(namespaceURI)) {
            return StringUtils.isEmptyOrNull(defaultNamespace);
        }
        return namespaceURI.equals(defaultNamespace);
    }

    private static String toNullableString(final Object value) {
        if (value == null || JavaScriptEngine.isUndefined(value)) {
            return null;
        }
        return JavaScriptEngine.toString(value);
    }

    /**
     * Returns the child nodes of the current element.
     * @return the child nodes of the current element
     */
    @JsxGetter
    public NodeList getChildNodes() {
        if (childNodes_ == null) {
            final DomNode node = getDomNodeOrDie();
            childNodes_ = new NodeList(node, false);
            childNodes_.setElementsSupplier(
                    (Supplier<List<DomNode>> & Serializable)
                    () -> {
                        final List<DomNode> response = new ArrayList<>();
                        for (final DomNode child : node.getChildren()) {
                            response.add(child);
                        }

                        return response;
                    });
        }
        return childNodes_;
    }

    /**
     * Returns this node's parent node.
     * @return this node's parent node
     */
    public final Node getParent() {
        return getJavaScriptNode(getDomNodeOrDie().getParentNode());
    }

    /**
     * Gets the JavaScript property {@code parentNode} for the node that
     * contains the current node.
     * @return the parent node
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getParentNode() {
        return getJavaScriptNode(getDomNodeOrDie().getParentNode());
    }

    /**
     * Gets the JavaScript property {@code nextSibling} for the node that
     * contains the current node.
     * @return the next sibling node or null if the current node has
     *         no next sibling.
     */
    @JsxGetter
    public Node getNextSibling() {
        return getJavaScriptNode(getDomNodeOrDie().getNextSibling());
    }

    /**
     * Gets the JavaScript property {@code previousSibling} for the node that
     * contains the current node.
     * @return the previous sibling node or null if the current node has
     *         no previous sibling.
     */
    @JsxGetter
    public Node getPreviousSibling() {
        return getJavaScriptNode(getDomNodeOrDie().getPreviousSibling());
    }

    /**
     * Gets the JavaScript property {@code firstChild} for the node that
     * contains the current node.
     * @return the first child node or null if the current node has
     *         no children.
     */
    @JsxGetter
    public Node getFirstChild() {
        return getJavaScriptNode(getDomNodeOrDie().getFirstChild());
    }

    /**
     * Gets the JavaScript property {@code lastChild} for the node that
     * contains the current node.
     * @return the last child node or null if the current node has
     *         no children.
     */
    @JsxGetter
    public Node getLastChild() {
        return getJavaScriptNode(getDomNodeOrDie().getLastChild());
    }

    /**
     * Gets the JavaScript node for a given DomNode.
     * @param domNode the DomNode
     * @return the JavaScript node or null if the DomNode was null
     */
    protected Node getJavaScriptNode(final DomNode domNode) {
        if (domNode == null) {
            return null;
        }
        return (Node) getScriptableFor(domNode);
    }

    /**
     * Returns the owner document.
     * @return the document
     */
    @JsxGetter
    public HtmlUnitScriptable getOwnerDocument() {
        final Object document = getDomNodeOrDie().getOwnerDocument();
        if (document != null) {
            return ((SgmlPage) document).getScriptableObject();
        }
        return null;
    }

    /**
     * Returns the root node of this node's tree.
     *
     * @return the root node
     */
    @JsxFunction
    public Node getRootNode() {
        Node root = this;
        for (Node parent = root.getParent(); parent != null; parent = root.getParent()) {
            root = parent;
        }
        return root;
    }

    /**
     * Returns whether this node is part of a document.
     *
     * @return {@code true} if the root of the tree is a document
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Node/isConnected">MDN Documentation</a>
     */
    @JsxGetter(propertyName = "isConnected")
    public boolean isConnected_js() {
        final DomNode node = getDomNodeOrDie();
        if (node instanceof DomAttr) {
            // an attribute is never part of the tree
            return false;
        }

        DomNode root = node;
        while (root.getParentNode() != null) {
            root = root.getParentNode();
        }
        return root instanceof SgmlPage;
    }

    /**
     * Compares the positions of this node and the provided node within the document.
     * @param nodeObject node object that specifies the node to check
     * @return how the node is positioned relatively to the reference node.
     * @see <a href="http://www.w3.org/TR/DOM-Level-3-Core/core.html#Node3-compareDocumentPosition">DOM level 3</a>
     * @see org.w3c.dom.Node#compareDocumentPosition(org.w3c.dom.Node)
     */
    @JsxFunction
    public int compareDocumentPosition(final Object nodeObject) {
        if (!(nodeObject instanceof Node node)) {
            throw JavaScriptEngine.typeError("Could not convert JavaScript argument arg 0");
        }
        return getDomNodeOrDie().compareDocumentPosition(node.getDomNodeOrDie());
    }

    /**
     * Merges adjacent TextNode objects to produce a normalized document object model.
     */
    @JsxFunction
    public void normalize() {
        getDomNodeOrDie().normalize();
    }

    /**
     * Gets the textContent attribute.
     * @return the contents of this node as text
     */
    @JsxGetter
    public String getTextContent() {
        return getDomNodeOrDie().getTextContent();
    }

    /**
     * Replace all children elements of this element with the supplied value.
     * @param value - the new value for the contents of this node
     */
    @JsxSetter
    public void setTextContent(final Object value) {
        getDomNodeOrDie().setTextContent(toNullableString(value));
    }

    /**
     * Gets the JavaScript property {@code parentElement}.
     * @return the parent element
     * @see #getParentNode()
     */
    @JsxGetter
    public Element getParentElement() {
        final Node parent = getParent();
        if (!(parent instanceof Element)) {
            return null;
        }
        return (Element) parent;
    }

    /**
     * Returns the attributes of this XML element.
     * @see <a href="https://developer.mozilla.org/en-US/docs/DOM/Node.attributes">Gecko DOM Reference</a>
     * @return the attributes of this XML element
     */
    public NamedNodeMap getAttributes() {
        return null;
    }

    /**
     * Returns whether the specified node is contained within this node.
     *
     * @param element the node to check
     * @return {@code true} if the specified node is contained within this node
     */
    @JsxFunction
    public boolean contains(final Object element) {
        if (element == null || JavaScriptEngine.isUndefined(element)) {
            return false;
        }
        if (!(element instanceof Node node)) {
            throw JavaScriptEngine.typeError(
                    "Failed to execute 'contains' on 'Node': parameter 1 is not of type 'Node'.");
        }
        return getDomNodeOrDie().isAncestorOf(node.getDomNodeOrDie());
    }

    /**
     * Returns the Base URI as a string.
     * @return the Base URI as a string
     */
    @JsxGetter
    public String getBaseURI() {
        return getDomNodeOrDie().getBaseURI();
    }

    /**
     * Returns whether this node has any attributes.
     *
     * @return {@code true} if this node has one or more attributes
     */
    public boolean hasAttributes() {
        return getDomNodeOrDie().hasAttributes();
    }

    /**
     * Returns the namespace prefix.
     * @return the namespace prefix
     */
    public String getPrefix() {
        return getDomNodeOrDie().getPrefix();
    }

    /**
     * Returns the local name of this attribute.
     * @return the local name of this attribute
     */
    public String getLocalName() {
        return getDomNodeOrDie().getLocalName();
    }

    /**
     * Returns the URI that identifies an XML namespace.
     * @return the URI that identifies an XML namespace
     */
    public String getNamespaceURI() {
        return getDomNodeOrDie().getNamespaceURI();
    }

    /**
     * Returns the current number of child elements.
     * @return the child element count
     */
    protected int getChildElementCount() {
        final DomNode domNode = getDomNodeOrDie();
        if (domNode instanceof DomElement element) {
            return element.getChildElementCount();
        }

        int counter = 0;
        for (final DomNode child : getDomNodeOrDie().getChildren()) {
            if (child != null) {
                final HtmlUnitScriptable scriptable = child.getScriptableObject();
                if (scriptable instanceof Element) {
                    counter++;
                }
            }
        }
        return counter;
    }

    /**
     * Returns the first element child.
     * @return the first element child
     */
    protected Element getFirstElementChild() {
        final DomNode domNode = getDomNodeOrDie();
        if (domNode instanceof DomElement element) {
            final DomElement child = element.getFirstElementChild();
            if (child != null) {
                return child.getScriptableObject();
            }
            return null;
        }

        for (final DomNode child : domNode.getChildren()) {
            if (child != null) {
                final HtmlUnitScriptable scriptable = child.getScriptableObject();
                if (scriptable instanceof Element element) {
                    return element;
                }
            }
        }
        return null;
    }

    /**
     * Returns the last element child.
     * @return the last element child
     */
    protected Element getLastElementChild() {
        final DomNode domNode = getDomNodeOrDie();
        if (domNode instanceof DomElement) {
            final DomElement child = ((DomElement) getDomNodeOrDie()).getLastElementChild();
            if (child != null) {
                return child.getScriptableObject();
            }
            return null;
        }

        Element result = null;
        for (final DomNode child : domNode.getChildren()) {
            final HtmlUnitScriptable scriptable = child.getScriptableObject();
            if (scriptable instanceof Element element) {
                result = element;
            }
        }
        return result;
    }

    /**
     * Returns the child elements of this node.
     *
     * @return a live collection of this node's child elements
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ParentNode/children">MDN documentation</a>
     */
    protected HTMLCollection getChildren() {
        final DomNode node = getDomNodeOrDie();
        final HTMLCollection childrenColl = new HTMLCollection(node, false);
        childrenColl.setElementsSupplier(
                (Supplier<List<DomNode>> & Serializable)
                () -> {
                    final List<DomNode> children = new ArrayList<>();
                    for (final DomNode domNode : node.getChildNodes()) {
                        if (domNode instanceof DomElement) {
                            children.add(domNode);
                        }
                    }
                    return children;
                });
        return childrenColl;
    }

    /**
     * Converts the arguments of the functions of the mixins ParentNode and ChildNode to nodes. Everything
     * that is not a node is converted to a text node.
     *
     * @param args the arguments
     * @return the nodes
     */
    private List<DomNode> toNodes(final Object[] args) {
        final List<DomNode> nodes = new ArrayList<>(args.length);
        for (final Object arg : args) {
            if (arg instanceof Node node) {
                nodes.add(node.getDomNodeOrDie());
            }
            else {
                nodes.add(new DomText(getDomNodeOrDie().getPage(), JavaScriptEngine.toString(arg)));
            }
        }
        return nodes;
    }

    /**
     * Returns the given node or the first following sibling that is not part of the nodes; the nodes will
     * be moved, therefore they can't be used as position.
     *
     * @param start the node to start with
     * @param nodes the nodes to ignore
     * @return the node or {@code null}
     */
    private static DomNode skip(final DomNode start, final List<DomNode> nodes) {
        DomNode node = start;
        while (node != null && nodes.contains(node)) {
            node = node.getNextSibling();
        }
        return node;
    }

    /**
     * Inserts all nodes; nothing is changed if one of them can't be inserted.
     *
     * @param nodes the nodes
     * @param refNode the child the nodes are inserted before, {@code null} to append the nodes
     */
    private void insertNodes(final List<DomNode> nodes, final DomNode refNode) {
        for (final DomNode node : nodes) {
            checkInsertion(node, refNode, null);
        }
        for (final DomNode node : nodes) {
            insertNode(node, refNode);
        }
    }

    private static Node toThisNode(final Scriptable thisObj) {
        if (thisObj instanceof Node node) {
            return node;
        }
        throw JavaScriptEngine.typeError("Illegal invocation");
    }

    /**
     * Implementation of {@code append()} from the mixin ParentNode.
     *
     * @param thisObj the scriptable
     * @param args the nodes or strings
     *
     * @see <a href="https://dom.spec.whatwg.org/#interface-parentnode">DOM Standard - ParentNode</a>
     */
    protected static void appendImpl(final Scriptable thisObj, final Object[] args) {
        final Node thisNode = toThisNode(thisObj);
        thisNode.insertNodes(thisNode.toNodes(args), null);
    }

    /**
     * Implementation of {@code prepend()} from the mixin ParentNode.
     *
     * @param thisObj the scriptable
     * @param args the nodes or strings
     *
     * @see <a href="https://dom.spec.whatwg.org/#interface-parentnode">DOM Standard - ParentNode</a>
     */
    protected static void prependImpl(final Scriptable thisObj, final Object[] args) {
        final Node thisNode = toThisNode(thisObj);
        final List<DomNode> nodes = thisNode.toNodes(args);
        thisNode.insertNodes(nodes, skip(thisNode.getDomNodeOrDie().getFirstChild(), nodes));
    }

    /**
     * Implementation of {@code replaceChildren()} from the mixin ParentNode.
     *
     * @param thisObj the scriptable
     * @param args the nodes or strings
     *
     * @see <a href="https://dom.spec.whatwg.org/#interface-parentnode">DOM Standard - ParentNode</a>
     */
    protected static void replaceChildrenImpl(final Scriptable thisObj, final Object[] args) {
        final Node thisNode = toThisNode(thisObj);
        final List<DomNode> nodes = thisNode.toNodes(args);
        for (final DomNode node : nodes) {
            thisNode.checkInsertion(node, null, null);
        }

        thisNode.getDomNodeOrDie().removeAllChildren();
        thisNode.insertNodes(nodes, null);
    }

    /**
     * Implementation of {@code before()} from the mixin ChildNode; does nothing if there is no parent.
     *
     * @param thisObj the scriptable
     * @param args the nodes or strings
     *
     * @see <a href="https://dom.spec.whatwg.org/#interface-childnode">DOM Standard - ChildNode</a>
     */
    protected static void beforeImpl(final Scriptable thisObj, final Object[] args) {
        final Node thisNode = toThisNode(thisObj);
        final Node parent = thisNode.getParent();
        if (parent != null) {
            final List<DomNode> nodes = thisNode.toNodes(args);
            parent.insertNodes(nodes, skip(thisNode.getDomNodeOrDie(), nodes));
        }
    }

    /**
     * Implementation of {@code after()} from the mixin ChildNode; does nothing if there is no parent.
     *
     * @param thisObj the scriptable
     * @param args the nodes or strings
     *
     * @see <a href="https://dom.spec.whatwg.org/#interface-childnode">DOM Standard - ChildNode</a>
     */
    protected static void afterImpl(final Scriptable thisObj, final Object[] args) {
        final Node thisNode = toThisNode(thisObj);
        final Node parent = thisNode.getParent();
        if (parent != null) {
            final List<DomNode> nodes = thisNode.toNodes(args);
            parent.insertNodes(nodes, skip(thisNode.getDomNodeOrDie().getNextSibling(), nodes));
        }
    }

    /**
     * Implementation of {@code replaceWith()} from the mixin ChildNode; does nothing if there is no parent.
     *
     * @param thisObj the scriptable
     * @param args the nodes or strings
     *
     * @see <a href="https://dom.spec.whatwg.org/#interface-childnode">DOM Standard - ChildNode</a>
     */
    protected static void replaceWithImpl(final Scriptable thisObj, final Object[] args) {
        final Node thisNode = toThisNode(thisObj);
        final Node parent = thisNode.getParent();
        if (parent == null) {
            return;
        }

        final DomNode thisDomNode = thisNode.getDomNodeOrDie();
        final List<DomNode> nodes = thisNode.toNodes(args);
        final DomNode refNode = skip(thisDomNode.getNextSibling(), nodes);
        if (!nodes.contains(thisDomNode)) {
            for (final DomNode node : nodes) {
                parent.checkInsertion(node, thisDomNode, thisDomNode);
            }
            thisDomNode.remove();
        }
        parent.insertNodes(nodes, refNode);
    }

    /**
     * Returns the first element that matches the selectors.
     *
     * @param selectors the selectors
     * @param scope the node used for {@code :scope}
     * @return the element or {@code null}
     */
    protected Node querySelectorImpl(final String selectors, final DomNode scope) {
        try {
            return getJavaScriptNode(getDomNodeOrDie().querySelector(selectors, scope));
        }
        catch (final CSSException e) {
            throw invalidSelector(selectors, e);
        }
    }

    /**
     * Returns all elements that match the selectors.
     *
     * @param selectors the selectors
     * @param scope the node used for {@code :scope}
     * @return the static list
     */
    protected NodeList querySelectorAllImpl(final String selectors, final DomNode scope) {
        try {
            return NodeList.staticNodeList(getParentScope(), getDomNodeOrDie().querySelectorAll(selectors, scope));
        }
        catch (final CSSException e) {
            throw invalidSelector(selectors, e);
        }
    }

    private RhinoException invalidSelector(final String selectors, final CSSException e) {
        return JavaScriptEngine.asJavaScriptException(getWindow(),
                "An invalid or illegal selector was specified (selector: '"
                        + selectors + "' error: " + e.getMessage() + ").",
                DOMException.SYNTAX_ERR, e);
    }

    /**
     * Returns whether the document of this node has no window (browsing context), e.g. because it was created
     * by {@code DOMParser} or {@code createHTMLDocument()}. Such a document is never rendered.
     *
     * @return {@code true} if there is no window
     */
    protected boolean isWithoutWindow() {
        final SgmlPage page = getDomNodeOrDie().getPage();
        if (page == null) {
            return false;
        }

        final WebWindow window = page.getEnclosingWindow();
        // the xml documents created by a script know the window of the script, but they are not shown there
        return window == null || page instanceof XmlPage && window.getEnclosedPage() != page;
    }

    /**
     * Implementation of getElementsByTagNameNS() for documents and elements.
     *
     * @param namespaceURI the namespace or '*' for all namespaces; null and the empty string
     *        select the elements without a namespace
     * @param localName the local name or '*' for all names
     * @return the live collection of the matching descendants
     */
    protected HTMLCollection getElementsByTagNameNSImpl(final Object namespaceURI, final String localName) {
        final String namespace = namespaceURI == null || JavaScriptEngine.isUndefined(namespaceURI)
                                    ? "" : JavaScriptEngine.toString(namespaceURI);
        final boolean anyNamespace = "*".equals(namespace);
        final boolean anyName = "*".equals(localName);

        final HTMLCollection elements = new HTMLCollection(getDomNodeOrDie(), false);
        elements.setIsMatchingPredicate(
                (Predicate<DomNode> & Serializable)
                node -> (anyNamespace || namespace.equals(Objects.toString(node.getNamespaceURI(), "")))
                            && (anyName || localName.equals(node.getLocalName())));
        return elements;
    }
}
