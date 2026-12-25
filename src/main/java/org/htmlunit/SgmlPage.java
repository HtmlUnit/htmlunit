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
package org.htmlunit;

import java.net.URL;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.xml.XMLConstants;

import org.htmlunit.html.AbstractDomNodeList;
import org.htmlunit.html.DomAttr;
import org.htmlunit.html.DomCDataSection;
import org.htmlunit.html.DomComment;
import org.htmlunit.html.DomDocumentFragment;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomNodeIterator;
import org.htmlunit.html.DomNodeList;
import org.htmlunit.html.DomText;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.UrlUtils;
import org.htmlunit.xml.DomImplementation;
import org.w3c.dom.CDATASection;
import org.w3c.dom.Comment;
import org.w3c.dom.DOMConfiguration;
import org.w3c.dom.DOMException;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.Text;
import org.w3c.dom.traversal.NodeFilter;

/**
 * A basic class of Standard Generalized Markup Language (SGML), e.g. HTML and XML.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public abstract class SgmlPage extends DomNode implements Page, Document {

    private DocumentType documentType_;
    private boolean userDeterminedIds_;
    private DomImplementation implementation_;
    private String documentURI_;
    private DomConfiguration domConfig_;
    private boolean strictErrorChecking_ = true;
    private final WebResponse webResponse_;
    private WebWindow enclosingWindow_;
    private final WebClient webClient_;
    private boolean printing_;
    private boolean domChangeListenerInUse_;
    private boolean characterDataChangeListenerInUse_;

    /**
     * Creates an instance of SgmlPage.
     *
     * @param webResponse the web response that was used to create this page
     * @param webWindow the window that this page is being loaded into
     */
    public SgmlPage(final WebResponse webResponse, final WebWindow webWindow) {
        super(null);
        webResponse_ = webResponse;
        enclosingWindow_ = webWindow;
        webClient_ = webWindow.getWebClient();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void cleanUp() {
        if (getWebClient().getCache().getCachedResponse(webResponse_.getWebRequest()) == null) {
            webResponse_.cleanUp();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public WebResponse getWebResponse() {
        return webResponse_;
    }

    /**
     * Gets the name for the current node.
     * @return the node name
     */
    @Override
    public String getNodeName() {
        return "#document";
    }

    /**
     * Gets the type of the current node.
     * @return the node type
     */
    @Override
    public short getNodeType() {
        return DOCUMENT_NODE;
    }

    /**
     * Returns the window that this page is sitting inside.
     *
     * @return the enclosing frame or null if this page isn't inside a frame
     */
    @Override
    public WebWindow getEnclosingWindow() {
        return enclosingWindow_;
    }

    /**
     * Sets the window that contains this page.
     *
     * @param window the new frame or null if this page is being removed from a frame
     */
    public void setEnclosingWindow(final WebWindow window) {
        enclosingWindow_ = window;
    }

    /**
     * Returns the WebClient that originally loaded this page.
     *
     * @return the WebClient that originally loaded this page
     */
    public WebClient getWebClient() {
        return webClient_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the lock held while the scripts of this page are running (including the event handlers
     * and the timers). Everything a script can observe and that is changed outside of a script
     * (e.g. from the thread of the event loop) has to be done while holding this lock.
     * All pages of a {@link WebClient} share one lock (see {@link WebClient#getScriptLock()}).
     *
     * @return the lock
     */
    public Object getScriptLock() {
        final WebClient webClient = getWebClient();
        if (webClient == null) {
            return this;
        }
        return webClient.getScriptLock();
    }

    /**
     * Creates an empty {@link DomDocumentFragment} object.
     * @return a newly created {@link DomDocumentFragment}
     */
    @Override
    public DomDocumentFragment createDocumentFragment() {
        return new DomDocumentFragment(this);
    }

    /**
     * Returns the document type.
     * @return the document type
     */
    @Override
    public final DocumentType getDoctype() {
        return documentType_;
    }

    /**
     * Sets the document type.
     * @param type the document type
     */
    protected void setDocumentType(final DocumentType type) {
        documentType_ = type;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SgmlPage getPage() {
        return this;
    }

    /**
     * Returns the encoding.
     * @return the encoding
     */
    public abstract Charset getCharset();

    /**
     * Returns the document element.
     * @return the document element
     */
    @Override
    public DomElement getDocumentElement() {
        DomNode childNode = getFirstChild();
        while (childNode != null && !(childNode instanceof DomElement)) {
            childNode = childNode.getNextSibling();
        }
        return (DomElement) childNode;
    }

    /**
     * Creates a clone of this instance.
     * @return a clone of this instance
     */
    @Override
    protected SgmlPage clone() {
        try {
            return (SgmlPage) super.clone();
        }
        catch (final CloneNotSupportedException e) {
            throw new IllegalStateException("Clone not supported", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String asXml() {
        final DomElement documentElement = getDocumentElement();
        if (documentElement == null) {
            return "";
        }
        return documentElement.asXml();
    }

    /**
     * Returns {@code true} if this page has case-sensitive tag names, {@code false} otherwise. In general,
     * XML has case-sensitive tag names, and HTML doesn't. This is especially important during XPath matching.
     * @return {@code true} if this page has case-sensitive tag names, {@code false} otherwise
     */
    public abstract boolean hasCaseSensitiveTagNames();

    /**
     * {@inheritDoc}
     * Adjacent text nodes are merged; from the {@link #getDomConfig() configuration} the parameters
     * 'comments' and 'cdata-sections' are respected.
     */
    @Override
    public void normalizeDocument() {
        if (domConfig_ != null) {
            final boolean comments = domConfig_.is(DomConfiguration.COMMENTS);
            final boolean cdataSections = domConfig_.is(DomConfiguration.CDATA_SECTIONS);
            if (!comments || !cdataSections) {
                final List<DomNode> nodes = new ArrayList<>();
                for (final DomNode node : getDescendants()) {
                    nodes.add(node);
                }
                for (final DomNode node : nodes) {
                    if (!comments && node instanceof DomComment) {
                        node.remove();
                    }
                    else if (!cdataSections && node instanceof DomCDataSection section) {
                        node.replace(new DomText(this, section.getData()));
                    }
                }
            }
        }

        final DomElement documentElement = getDocumentElement();
        if (documentElement != null) {
            documentElement.normalize();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DOMConfiguration getDomConfig() {
        if (domConfig_ == null) {
            domConfig_ = new DomConfiguration();
        }
        return domConfig_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCanonicalXPath() {
        return "/";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr createAttribute(final String name) {
        return new DomAttr(getPage(), null, name, "", false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomAttr createAttributeNS(final String namespaceURI, final String qualifiedName) {
        checkNamespace("createAttributeNS", namespaceURI, qualifiedName);

        // an empty namespace is the same as no namespace
        return new DomAttr(this, StringUtils.isEmptyOrNull(namespaceURI) ? null : namespaceURI,
                                qualifiedName, "", false);
    }

    /**
     * Checks the combination of namespace and qualified name.
     *
     * @param methodName the name of the method for the error message
     * @param namespaceURI the namespace or {@code null}
     * @param qualifiedName the qualified name
     * @throws DOMException NAMESPACE_ERR if this is not a valid combination
     */
    protected static void checkNamespace(final String methodName, final String namespaceURI,
            final String qualifiedName) throws DOMException {
        final String namespace = StringUtils.isEmptyOrNull(namespaceURI) ? null : namespaceURI;

        final int colonPosition = qualifiedName.indexOf(':');
        final String prefix = colonPosition == -1 ? null : qualifiedName.substring(0, colonPosition);
        final boolean xmlns = XMLConstants.XMLNS_ATTRIBUTE.equals(prefix)
                || XMLConstants.XMLNS_ATTRIBUTE.equals(qualifiedName);

        if ((prefix != null && namespace == null)
                || (XMLConstants.XML_NS_PREFIX.equals(prefix) && !XMLConstants.XML_NS_URI.equals(namespace))
                || (xmlns && !XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals(namespace))
                || (!xmlns && XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals(namespace))) {
            throw new DOMException(DOMException.NAMESPACE_ERR,
                    methodName + ": invalid namespace '" + namespaceURI + "' for '" + qualifiedName + "'");
        }
    }

    /**
     * Returns the URL of this page.
     * @return the URL of this page
     */
    @Override
    public URL getUrl() {
        final WebResponse wr = getWebResponse();
        if (wr == null) {
            return UrlUtils.URL_ABOUT_BLANK;
        }
        return getWebResponse().getWebRequest().getUrl();
    }

    @Override
    public boolean isHtmlPage() {
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomNodeList<DomElement> getElementsByTagName(final String tagName) {
        return new AbstractDomNodeList<>(this) {
            @Override
            protected List<DomElement> provideElements() {
                final List<DomElement> res = new ArrayList<>();
                final boolean caseSensitive = hasCaseSensitiveTagNames();
                for (final DomElement elem : getDomElementDescendants()) {
                    final String localName = elem.getLocalName();
                    if (StringUtils.equalsChar('*', tagName) || localName.equals(tagName)
                            || (!caseSensitive && localName.equalsIgnoreCase(tagName))) {
                        res.add(elem);
                    }
                }
                return res;
            }
        };
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomNodeList<DomElement> getElementsByTagNameNS(final String namespaceURI, final String localName) {
        return new AbstractDomNodeList<>(this) {
            @Override
            protected List<DomElement> provideElements() {
                return findElementsByTagNameNS(namespaceURI, localName);
            }
        };
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Called if one attribute was declared to be (or not to be) an ID attribute.
     * @see DomElement#setIdAttribute(String, boolean)
     */
    public void setUserDeterminedIds() {
        userDeterminedIds_ = true;
    }

    /**
     * Returns whether there are attributes declared by the user to be (or not to be) an ID attribute.
     * @return {@code true} if there are such attributes
     */
    protected boolean hasUserDeterminedIds() {
        return userDeterminedIds_;
    }

    /**
     * Searches the whole document for the elements having an ID attribute with the given value.
     * @param elementId the id
     * @return the elements in document order
     */
    protected List<DomElement> findElementsById(final String elementId) {
        final List<DomElement> result = new ArrayList<>();
        if (!StringUtils.isEmptyOrNull(elementId)) {
            for (final DomElement element : getDomElementDescendants()) {
                for (final DomAttr attribute : element.getAttributesMap().values()) {
                    if (attribute.isId() && elementId.equals(attribute.getValue())) {
                        result.add(element);
                        break;
                    }
                }
            }
        }
        return result;
    }

    /**
     * {@inheritDoc}
     * The nodes from other pages and from other DOM implementations are supported.
     */
    @Override
    public Node importNode(final Node importedNode, final boolean deep) throws DOMException {
        final short type = importedNode.getNodeType();
        if (type == DOCUMENT_NODE || type == DOCUMENT_TYPE_NODE) {
            throw new DOMException(DOMException.NOT_SUPPORTED_ERR,
                    "importNode: it is not possible to import a document or a document type.");
        }

        if (importedNode instanceof DomNode domNode) {
            final DomNode copy = domNode.cloneNode(deep);
            copy.processImportTree(this);
            return copy;
        }
        return importForeignNode(importedNode, deep);
    }

    private Node importForeignNode(final Node node, final boolean deep) throws DOMException {
        final Node copy;
        switch (node.getNodeType()) {
            case TEXT_NODE:
                return createTextNode(node.getNodeValue());

            case CDATA_SECTION_NODE:
                return createCDATASection(node.getNodeValue());

            case COMMENT_NODE:
                return createComment(node.getNodeValue());

            case PROCESSING_INSTRUCTION_NODE:
                return createProcessingInstruction(node.getNodeName(), node.getNodeValue());

            case ATTRIBUTE_NODE:
                return new DomAttr(this, node.getNamespaceURI(), node.getNodeName(), node.getNodeValue(), true);

            case DOCUMENT_FRAGMENT_NODE:
                copy = createDocumentFragment();
                break;

            case ELEMENT_NODE:
                final Element element = createElementNS(node.getNamespaceURI(), node.getNodeName());
                final NamedNodeMap attributes = node.getAttributes();
                for (int i = 0; i < attributes.getLength(); i++) {
                    final Node attribute = attributes.item(i);
                    element.setAttributeNS(attribute.getNamespaceURI(), attribute.getNodeName(),
                                                attribute.getNodeValue());
                }
                copy = element;
                break;

            default:
                throw new DOMException(DOMException.NOT_SUPPORTED_ERR,
                        "importNode: nodes of type " + node.getNodeType() + " are not supported.");
        }

        if (deep) {
            for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
                copy.appendChild(importForeignNode(child, true));
            }
        }
        return copy;
    }

    /**
     * {@inheritDoc}
     * @return the adopted node or {@code null} if the node is from a different DOM implementation
     */
    @Override
    public Node adoptNode(final Node source) throws DOMException {
        final short type = source.getNodeType();
        if (type == DOCUMENT_NODE || type == DOCUMENT_TYPE_NODE) {
            throw new DOMException(DOMException.NOT_SUPPORTED_ERR,
                    "adoptNode: it is not possible to adopt a document or a document type.");
        }

        if (!(source instanceof DomNode)) {
            return null;
        }

        final DomNode node = (DomNode) source;
        if (node instanceof DomAttr attribute) {
            final DomElement owner = attribute.getOwnerElement();
            if (owner != null) {
                owner.removeAttributeNode(attribute);
            }
            // marks the attribute as specified
            attribute.setValue(attribute.getValue());
        }
        else if (node.getParentNode() != null) {
            node.remove();
        }

        if (node.getPage() != this) {
            node.processImportTree(this);
        }
        return node;
    }

    /**
     * {@inheritDoc}
     * The java class of an element depends on the name, therefore this always creates a new node (as
     * permitted by the specification) if the name or the namespace is different.
     */
    @Override
    public Node renameNode(final Node node, final String namespaceURI, final String qualifiedName)
            throws DOMException {
        final short type = node.getNodeType();
        if (type != ELEMENT_NODE && type != ATTRIBUTE_NODE) {
            throw new DOMException(DOMException.NOT_SUPPORTED_ERR,
                    "renameNode: only elements and attributes can be renamed.");
        }
        if (!(node instanceof DomNode domNode) || domNode.getPage() != this) {
            throw new DOMException(DOMException.WRONG_DOCUMENT_ERR,
                    "renameNode: the node was created from a different document.");
        }
        checkNamespace("renameNode", namespaceURI, qualifiedName);

        final String namespace = StringUtils.isEmptyOrNull(namespaceURI) ? null : namespaceURI;
        if (qualifiedName.equals(node.getNodeName()) && Objects.equals(namespace, node.getNamespaceURI())) {
            return node;
        }

        if (domNode instanceof DomAttr attribute) {
            final DomAttr renamed = new DomAttr(this, namespace, qualifiedName, attribute.getValue(), true);
            final DomElement owner = attribute.getOwnerElement();
            if (owner != null) {
                owner.removeAttributeNode(attribute);
                owner.setAttributeNodeNS(renamed);
            }
            return renamed;
        }
        return renameElement((DomElement) domNode,
                                (DomElement) createElementNS(namespace, qualifiedName));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DOMImplementation getImplementation() {
        if (implementation_ == null) {
            implementation_ = new DomImplementation(this);
        }
        return implementation_;
    }

    /**
     * {@inheritDoc}
     * @return the URI set by {@link #setDocumentURI(String)} or the URL of this page
     */
    @Override
    public String getDocumentURI() {
        if (documentURI_ != null) {
            return documentURI_;
        }
        return getUrl().toExternalForm();
    }

    /**
     * {@inheritDoc}
     * This does not change the URL of this page.
     */
    @Override
    public void setDocumentURI(final String documentURI) {
        documentURI_ = documentURI;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean getStrictErrorChecking() {
        return strictErrorChecking_;
    }

    /**
     * {@inheritDoc}
     * The errors are always checked, even if this is set to {@code false} (as permitted by the specification).
     */
    @Override
    public void setStrictErrorChecking(final boolean strictErrorChecking) {
        strictErrorChecking_ = strictErrorChecking;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CDATASection createCDATASection(final String data) {
        return new DomCDataSection(this, data);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Text createTextNode(final String data) {
        return new DomText(this, data);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Comment createComment(final String data) {
        return new DomComment(this, data);
    }

    /**
     * Create a new <code>NodeIterator</code> over the subtree rooted at the
     * specified node.
     * @param root The node which will be iterated together with its
     *        children. The <code>NodeIterator</code> is initially positioned
     *        just before this node. The <code>whatToShow</code> flags and the
     *        filter, if any, are not considered when setting this position. The
     *        root must not be <code>null</code>.
     * @param whatToShow This flag specifies which node types may appear in
     *        the logical view of the tree presented by the
     *        <code>NodeIterator</code>. See the description of
     *        <code>NodeFilter</code> for the set of possible <code>SHOW_</code>
     *        values.These flags can be combined using <code>OR</code>.
     * @param filter The <code>NodeFilter</code> to be used with this
     *        <code>NodeIterator</code>, or <code>null</code> to indicate no
     *        filter.
     * @param entityReferenceExpansion The value of this flag determines
     *        whether entity reference nodes are expanded.
     * @return The newly created <code>NodeIterator</code>.
     * @throws DOMException
     *            NOT_SUPPORTED_ERR: Raised if the specified <code>root</code> is <code>null</code>.
     */
    public DomNodeIterator createNodeIterator(final Node root, final int whatToShow, final NodeFilter filter,
            final boolean entityReferenceExpansion) throws DOMException {
        return new DomNodeIterator((DomNode) root, whatToShow, filter, entityReferenceExpansion);
    }

    /**
     * Returns the content type of this page.
     * @return the content type of this page
     */
    public abstract String getContentType();

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Clears the computed styles.
     */
    public void clearComputedStyles() {
        // nothing to do here, overwritten in HtmlPage
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Clears the computed styles for a specific {@link Element}.
     * @param element the element to clear its cache
     */
    public void clearComputedStyles(final DomElement element) {
        // nothing to do here, overwritten in HtmlPage
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Clears the computed styles for a specific {@link Element}
     * and all parent elements.
     * @param element the element to clear its cache
     */
    public void clearComputedStylesUpToRoot(final DomElement element) {
        // nothing to do here, overwritten in HtmlPage
    }

    /**
     * Returns whether this page is currently being printed.
     *
     * @return {@code true} if this page is currently being printed
     */
    public boolean isPrinting() {
        return printing_;
    }

    /**
     * Sets whether this page is currently being printed.
     *
     * @param printing {@code true} if this page is currently being printed
     */
    public void setPrinting(final boolean printing) {
        printing_ = printing;
        clearComputedStyles();
    }

    /**
     * Informs about the use of a domChangeListener.
     */
    public void domChangeListenerAdded() {
        domChangeListenerInUse_ = true;
    }

    /**
     * Returns whether any DOM change listeners have been registered.
     *
     * @return {@code true} if at least one DOM change listener has been registered
     */
    public boolean isDomChangeListenerInUse() {
        return domChangeListenerInUse_;
    }

    /**
     * Marks that a character data change listener has been registered.
     */
    public void characterDataChangeListenerAdded() {
        characterDataChangeListenerInUse_ = true;
    }

    /**
     * Returns whether any character data change listeners have been registered.
     *
     * @return {@code true} if at least one character data change listener has
     *         been registered
     */
    public boolean isCharacterDataChangeListenerInUse() {
        return characterDataChangeListenerInUse_;
    }

    /**
     * Returns the first element within the document that matches the specified group of selectors.
     * Like {@code document.querySelector()} in the browsers, the document element is the scope
     * ({@code :scope}).
     * @param selectors one or more CSS selectors separated by commas
     * @param <N> the node type
     * @return null if no matches are found; otherwise, it returns the first matching element
     */
    @Override
    public <N extends DomNode> N querySelector(final String selectors) {
        return querySelector(selectors, null);
    }

    /**
     * Retrieves all element nodes from descendants of the starting element node that match any selector
     * within the supplied selector strings.
     * Like {@code document.querySelectorAll()} in the browsers, the document element is the scope
     * ({@code :scope}).
     * @param selectors one or more CSS selectors separated by commas
     * @return list of all found nodes
     */
    @Override
    public DomNodeList<DomNode> querySelectorAll(final String selectors) {
        return querySelectorAll(selectors, null);
    }
}
