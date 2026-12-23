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
package org.htmlunit.util;

import static org.htmlunit.html.DomElement.isAttributeDefined;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.util.Locale;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.io.input.BOMInputStream;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebResponse;
import org.htmlunit.html.DomAttr;
import org.htmlunit.html.DomCDataSection;
import org.htmlunit.html.DomComment;
import org.htmlunit.html.DomDocumentType;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomProcessingInstruction;
import org.htmlunit.html.DomText;
import org.htmlunit.html.ElementFactory;
import org.htmlunit.html.Html;
import org.htmlunit.xml.XmlPage;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.Attributes;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.AttributesImpl;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * Provides utility methods for working with XML responses.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Sudhan Moghe
 * @author Ronald Brill
 * @author Chuck Dumont
 * @author Frank Danek
 */
public final class XmlUtils {

    private static final Log LOG = LogFactory.getLog(XmlUtils.class);

    private static final ErrorHandler DISCARD_MESSAGES_HANDLER = new ErrorHandler() {
        /**
         * Does nothing as we are not interested in this.
         */
        @Override
        public void error(final SAXParseException exception) {
            // Does nothing as we're not interested in this.
        }

        /**
         * Does nothing as we are not interested in this.
         */
        @Override
        public void fatalError(final SAXParseException exception) {
            // Does nothing as we're not interested in this.
        }

        /**
         * Does nothing as we are not interested in this.
         */
        @Override
        public void warning(final SAXParseException exception) {
            // Does nothing as we're not interested in this.
        }
    };

    /**
     * Utility class, hide constructor.
     */
    private XmlUtils() {
        // Empty.
    }

    /**
     * Builds a document from the content of the web response.
     * A warning is logged if an exception is thrown while parsing the XML content
     * (for instance when the content is not valid XML and cannot be parsed).
     *
     * @param webResponse the response from the server
     * @return the parse result
     * @throws IOException if the page could not be created
     * @throws SAXException if parsing fails
     * @throws ParserConfigurationException if a {@link DocumentBuilder} cannot be created
     */
    @SuppressWarnings("PMD.CloseResource") // the BOMInputStream is the stream closed by the try-with-resources
    public static Document buildDocument(final WebResponse webResponse)
        throws IOException, SAXException, ParserConfigurationException {

        final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        if (webResponse == null) {
            return factory.newDocumentBuilder().newDocument();
        }

        factory.setNamespaceAware(true);

        Charset charset = webResponse.getContentCharset();
        try (InputStream is = webResponse.getContentAsStreamWithBomIfApplicable()) {
            if (is instanceof BOMInputStream stream) {
                final String bomCharsetName = stream.getBOMCharsetName();
                if (bomCharsetName != null) {
                    charset = Charset.forName(bomCharsetName);
                }
            }

            // we have to do the blank input check and the parsing in one step
            try (TrackBlankContentAndSkipLeadingWhitespaceReader tracker
                        = new TrackBlankContentAndSkipLeadingWhitespaceReader(new InputStreamReader(is, charset))) {
                final InputSource source = new InputSource(tracker);
                final DocumentBuilder builder = factory.newDocumentBuilder();
                builder.setErrorHandler(DISCARD_MESSAGES_HANDLER);
                builder.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
                try {
                    // this closes the input source/stream
                    return builder.parse(source);
                }
                catch (final SAXException e) {
                    if (tracker.wasBlank()) {
                        return factory.newDocumentBuilder().newDocument();
                    }
                    throw e;
                }
            }
        }
    }

    /**
     * Helper for memory and performance optimization.
     */
    private static final class TrackBlankContentAndSkipLeadingWhitespaceReader extends Reader {
        private final Reader reader_;
        private boolean wasBlank_ = true;

        TrackBlankContentAndSkipLeadingWhitespaceReader(final Reader characterStream) {
            super();
            reader_ = characterStream;
        }

        boolean wasBlank() {
            return wasBlank_;
        }

        @Override
        public void close() throws IOException {
            reader_.close();
        }

        @Override
        public int read(final char[] cbuf, final int off, final int len) throws IOException {
            int readLength = reader_.read(cbuf, off, len);

            if (wasBlank_ && readLength > -1) {
                for (int i = 0; i < readLength; i++) {
                    final char ch = cbuf[off + i];
                    if (!Character.isWhitespace(ch)) {
                        wasBlank_ = false;
                        if (i > 0) {
                            // skipt the leading whitespace
                            readLength -= i;
                            System.arraycopy(cbuf, off + i, cbuf, off, readLength);
                        }
                        break;
                    }
                }
            }
            return readLength;
        }
    }

    /**
     * Recursively appends a {@link Node} child to a {@link DomNode} parent.
     *
     * @param page the owner page of {@link DomElement}s to be created
     * @param parent the parent {@link DomNode}
     * @param child the child {@link Node} to append
     * @param handleXHTMLAsHTML if {@code true}, elements from the XHTML namespace are handled as HTML elements
     *     instead of DOM elements
     */
    public static void appendChild(final SgmlPage page, final DomNode parent, final Node child,
        final boolean handleXHTMLAsHTML) {
        final DocumentType documentType = child.getOwnerDocument().getDoctype();
        if (documentType != null && page instanceof XmlPage xmlPage) {
            final DomDocumentType domDoctype = new DomDocumentType(
                    page, documentType.getName(), documentType.getPublicId(), documentType.getSystemId());
            xmlPage.setDocumentType(domDoctype);
        }
        final DomNode childXml = createFrom(page, child, handleXHTMLAsHTML);
        parent.appendChild(childXml);
        copy(page, child, childXml, handleXHTMLAsHTML);
    }

    private static DomNode createFrom(final SgmlPage page, final Node source, final boolean handleXHTMLAsHTML) {
        if (source.getNodeType() == Node.TEXT_NODE) {
            return new DomText(page, source.getNodeValue());
        }
        if (source.getNodeType() == Node.PROCESSING_INSTRUCTION_NODE) {
            return new DomProcessingInstruction(page, source.getNodeName(), source.getNodeValue());
        }
        if (source.getNodeType() == Node.COMMENT_NODE) {
            return new DomComment(page, source.getNodeValue());
        }
        if (source.getNodeType() == Node.DOCUMENT_TYPE_NODE) {
            final DocumentType documentType = (DocumentType) source;
            return new DomDocumentType(page, documentType.getName(), documentType.getPublicId(),
                    documentType.getSystemId());
        }
        final String ns = source.getNamespaceURI();
        String localName = source.getLocalName();
        if (handleXHTMLAsHTML && Html.XHTML_NAMESPACE.equals(ns)) {
            final ElementFactory factory = page.getWebClient().getPageCreator().getHtmlParser().getFactory(localName);
            return factory.createElementNS(page, ns, localName,
                    namedNodeMapToSaxAttributes(source.getAttributes()));
        }
        final NamedNodeMap nodeAttributes = source.getAttributes();
        if (page != null && page.isHtmlPage()) {
            localName = localName.toUpperCase(Locale.ROOT);
        }
        final String qualifiedName;
        if (source.getPrefix() == null) {
            qualifiedName = localName;
        }
        else {
            qualifiedName = source.getPrefix() + ':' + localName;
        }

        final String namespaceURI = source.getNamespaceURI();
        if (Html.SVG_NAMESPACE.equals(namespaceURI)) {
            return page.getWebClient().getPageCreator().getHtmlParser().getSvgFactory()
                    .createElementNS(page, namespaceURI, qualifiedName,
                            namedNodeMapToSaxAttributes(nodeAttributes));
        }

        final OrderedFastHashMap<String, DomAttr> attributes = new OrderedFastHashMap<>();
        for (int i = 0; i < nodeAttributes.getLength(); i++) {
            final Attr attribute = (Attr) nodeAttributes.item(i);
            final String attributeNamespaceURI = attribute.getNamespaceURI();
            final String attributeQualifiedName;
            if (attribute.getPrefix() == null) {
                attributeQualifiedName = attribute.getLocalName();
            }
            else {
                attributeQualifiedName = attribute.getPrefix() + ':' + attribute.getLocalName();
            }
            final String value = attribute.getNodeValue();
            final boolean specified = attribute.getSpecified();
            final DomAttr xmlAttribute =
                    new DomAttr(page, attributeNamespaceURI, attributeQualifiedName, value, specified);
            attributes.put(attribute.getNodeName(), xmlAttribute);
        }
        return new DomElement(namespaceURI, qualifiedName, page, attributes);
    }

    private static Attributes namedNodeMapToSaxAttributes(final NamedNodeMap attributesMap) {
        final AttributesImpl attributes = new AttributesImpl();
        final int length = attributesMap.getLength();
        for (int i = 0; i < length; i++) {
            final Node attr = attributesMap.item(i);
            attributes.addAttribute(attr.getNamespaceURI(), attr.getLocalName(),
                attr.getNodeName(), null, attr.getNodeValue());
        }

        return attributes;
    }

    /**
     * Copies all children from {@code source} to {@code dest} within the context of the specified page.
     *
     * @param page the page to which the nodes belong
     * @param source the node to copy from
     * @param dest the node to copy to
     * @param handleXHTMLAsHTML if {@code true}, elements from the XHTML namespace are handled as HTML elements
     */
    private static void copy(final SgmlPage page, final Node source, final DomNode dest,
        final boolean handleXHTMLAsHTML) {
        final NodeList nodeChildren = source.getChildNodes();
        for (int i = 0; i < nodeChildren.getLength(); i++) {
            final Node child = nodeChildren.item(i);
            switch (child.getNodeType()) {
                case Node.ELEMENT_NODE:
                    final DomNode childXml = createFrom(page, child, handleXHTMLAsHTML);
                    dest.appendChild(childXml);
                    copy(page, child, childXml, handleXHTMLAsHTML);
                    break;

                case Node.TEXT_NODE:
                    dest.appendChild(new DomText(page, child.getNodeValue()));
                    break;

                case Node.CDATA_SECTION_NODE:
                    dest.appendChild(new DomCDataSection(page, child.getNodeValue()));
                    break;

                case Node.COMMENT_NODE:
                    dest.appendChild(new DomComment(page, child.getNodeValue()));
                    break;

                case Node.PROCESSING_INSTRUCTION_NODE:
                    dest.appendChild(new DomProcessingInstruction(page, child.getNodeName(), child.getNodeValue()));
                    break;

                default:
                    if (LOG.isWarnEnabled()) {
                        LOG.warn("NodeType " + child.getNodeType()
                            + " (" + child.getNodeName() + ") is not yet supported.");
                    }
            }
        }
    }

    /**
     * Searches for the namespace URI bound to the given prefix, starting from the specified element.
     * The default namespace can be searched for by passing an empty string as the prefix.
     *
     * @param element the element to start searching from
     * @param prefix the namespace prefix to look up; use {@code ""} for the default namespace
     * @return the namespace URI bound to the prefix, or {@code null} if none is found
     */
    public static String lookupNamespaceURI(final DomElement element, final String prefix) {
        final String uri = prefix.isEmpty()
                ? element.getAttributeDirect("xmlns")
                : element.getAttribute("xmlns:" + prefix);

        if (isAttributeDefined(uri)) {
            return uri;
        }

        final DomNode parentNode = element.getParentNode();
        if (parentNode instanceof DomElement domElement) {
            return lookupNamespaceURI(domElement, prefix);
        }

        return null;
    }

    /**
     * Escapes an attribute value for the HTML serialization (e.g. innerHTML/outerHTML of an HTML document).
     * Replaces {@code &amp;}, {@code "}, the no-break space (U+00A0), {@code <} and {@code >}
     * with the corresponding character references; all other characters are kept.
     *
     * @param value the attribute value to escape
     * @return the escaped value or {@code null} if the value is {@code null}
     * @see <a href="https://html.spec.whatwg.org/multipage/parsing.html#escapingString">
     *      HTML Standard - Escaping a string</a>
     */
    public static String escapeHtmlAttributeValue(final String value) {
        return escapeAttributeValue(value, false);
    }

    /**
     * Escapes an attribute value for the XML serialization (e.g. innerHTML/outerHTML of an XHTML or XML document).
     * Replaces {@code &amp;}, {@code "}, {@code <}, {@code >}, tab, line feed and carriage return
     * with the corresponding character references; all other characters (including the
     * no-break space) are kept.
     *
     * @param value the attribute value to escape
     * @return the escaped value or {@code null} if the value is {@code null}
     * @see <a href="https://w3c.github.io/DOM-Parsing/#dfn-serializing-an-attribute-value">
     *      DOM Parsing and Serialization - Serializing an attribute value</a>
     */
    public static String escapeXmlAttributeValue(final String value) {
        return escapeAttributeValue(value, true);
    }

    /**
     * Escapes the text content of a node for the HTML serialization (e.g. innerHTML/outerHTML of an HTML
     * document): {@code &}, {@code <}, {@code >} and the no-break space (U+00A0) are replaced by
     * the corresponding character references. Quotes are not escaped in text, and no characters are removed.
     *
     * @param text the text to escape
     * @return the escaped value or {@code null} if the text is {@code null}
     * @see <a href="https://html.spec.whatwg.org/multipage/parsing.html#escapingString">
     *      HTML Standard - Escaping a string</a>
     */
    public static String escapeHtmlText(final String text) {
        return escapeText(text, false);
    }

    /**
     * Escapes the text content of a node for the XML serialization (e.g. innerHTML/outerHTML of an XHTML
     * or XML document, XMLSerializer): {@code &}, {@code <} and {@code >} are replaced by the
     * corresponding character references; all other characters (including quotes and the no-break space)
     * are kept, no characters are removed.
     *
     * @param text the text to escape
     * @return the escaped value or {@code null} if the text is {@code null}
     * @see <a href="https://w3c.github.io/DOM-Parsing/#xml-serializing-a-text-node">
     *      DOM Parsing and Serialization - XML serializing a Text node</a>
     */
    public static String escapeXmlText(final String text) {
        return escapeText(text, true);
    }

    /**
     * Escapes the text content of a node for {@link DomNode#asXml()}: {@code &}, {@code <} and {@code >}
     * are replaced by the corresponding entities; quotes are not escaped. Characters not allowed in
     * XML 1.0 (control characters, unpaired surrogates, U+FFFE and U+FFFF) are removed, so the result
     * is always well-formed.
     *
     * @param text the text to escape
     * @return the escaped value or {@code null} if the text is {@code null}
     */
    public static String escapeTextForAsXml(final String text) {
        return escapeForAsXml(text, false);
    }

    /**
     * Escapes an attribute value for {@link DomNode#asXml()}: {@code <}, {@code &} and {@code "}
     * are replaced by the corresponding entities, as required by the
     * <a href="https://www.w3.org/TR/REC-xml/#d0e888">XML specification</a>; tab, line feed and
     * carriage return are replaced by character references, otherwise the
     * <a href="https://www.w3.org/TR/REC-xml/#AVNormalize">attribute value normalization</a>
     * of an XML parser replaces them by spaces. Characters not allowed in
     * XML 1.0 (control characters, unpaired surrogates, U+FFFE and U+FFFF) are removed, so the result
     * is always well-formed.
     *
     * @param value the attribute value to escape
     * @return the escaped value or {@code null} if the value is {@code null}
     */
    public static String escapeAttributeValueForAsXml(final String value) {
        return escapeForAsXml(value, true);
    }

    /**
     * Escapes the text content of a node using the HTML or the XML serialization rules.
     *
     * @param text the text to escape
     * @param xml whether to use the XML rules
     * @return the escaped value or {@code null} if the text is {@code null}
     */
    private static String escapeText(final String text, final boolean xml) {
        if (text == null) {
            return null;
        }

        final int length = text.length();
        StringBuilder builder = null;
        int readOffset = 0;
        for (int i = 0; i < length; i++) {
            final String replacement = switch (text.charAt(i)) {
                case '&' -> "&amp;";
                case '<' -> "&lt;";
                case '>' -> "&gt;";
                case '\u00A0' -> xml ? null : "&nbsp;";
                default -> null;
            };

            if (replacement != null) {
                if (builder == null) {
                    builder = new StringBuilder(length + 16);
                }
                builder.append(text, readOffset, i).append(replacement);
                readOffset = i + 1;
            }
        }

        if (builder == null) {
            return text;
        }
        return builder.append(text, readOffset, length).toString();
    }

    /**
     * Escapes a text or an attribute value for {@link DomNode#asXml()}; characters not allowed in XML 1.0
     * are removed, surrogate pairs are kept.
     *
     * @param text the text or attribute value to escape
     * @param attribute whether the text is an attribute value
     * @return the escaped value or {@code null} if the text is {@code null}
     */
    private static String escapeForAsXml(final String text, final boolean attribute) {
        if (text == null) {
            return null;
        }

        final int length = text.length();
        StringBuilder builder = null;
        int readOffset = 0;
        for (int i = 0; i < length; i++) {
            final int codepoint = Character.codePointAt(text, i);
            final boolean valid = supportedByXML10(codepoint);

            final String replacement;
            if (!valid) {
                replacement = "";
            }
            else {
                replacement = switch (codepoint) {
                    case '&' -> "&amp;";
                    case '<' -> "&lt;";
                    case '>' -> attribute ? null : "&gt;";
                    case '"' -> attribute ? "&quot;" : null;
                    // the attribute value normalization of an XML parser replaces
                    // these characters by spaces; character references are kept
                    case '\t' -> attribute ? "&#9;" : null;
                    case '\n' -> attribute ? "&#10;" : null;
                    case '\r' -> attribute ? "&#13;" : null;
                    default -> null;
                };
            }

            if (replacement != null) {
                if (builder == null) {
                    builder = new StringBuilder(length + 16);
                }
                builder.append(text, readOffset, i).append(replacement);
                readOffset = i + 1;
            }
            else if (Character.charCount(codepoint) > 1) {
                // skip the low surrogate, it belongs to this code point
                i++;
            }
        }

        if (builder == null) {
            return text;
        }
        return builder.append(text, readOffset, length).toString();
    }

    /**
     * XML 1.0 does not allow control characters or unpaired Unicode surrogate code points.
     * Allowed are: #x9 | #xA | #xD | [#x20-#xD7FF] | [#xE000-#xFFFD] | [#x10000-#x10FFFF]
     *
     * @param codepoint the code point to check
     * @return whether the code point is allowed in XML 1.0
     */
    static boolean supportedByXML10(final int codepoint) {
        if (codepoint < 0x20) {
            return codepoint == 0x9 || codepoint == 0xA || codepoint == 0xD;
        }
        if (codepoint <= 0xD7FF) {
            return true;
        }

        if (codepoint < 0xE000) {
            return false;
        }
        if (codepoint <= 0xFFFD) {
            return true;
        }

        return codepoint >= 0x10000;
    }

    /**
     * Escapes an attribute value using the HTML or the XML rules.
     *
     * @param value the attribute value to escape
     * @param xml whether to use the XML rules
     * @return the escaped value or {@code null} if the value is {@code null}
     */
    private static String escapeAttributeValue(final String value, final boolean xml) {
        if (value == null) {
            return null;
        }

        final int length = value.length();
        StringBuilder builder = null;
        for (int i = 0; i < length; i++) {
            final char c = value.charAt(i);
            final String replacement = switch (c) {
                case '&' -> "&amp;";
                case '"' -> "&quot;";
                case '<' -> "&lt;";
                case '>' -> "&gt;";
                case '\u00A0' -> xml ? null : "&nbsp;";
                case '\t' -> xml ? "&#9;" : null;
                case '\n' -> xml ? "&#10;" : null;
                case '\r' -> xml ? "&#13;" : null;
                default -> null;
            };

            if (replacement == null) {
                if (builder != null) {
                    builder.append(c);
                }
            }
            else {
                if (builder == null) {
                    builder = new StringBuilder(length + 16);
                    builder.append(value, 0, i);
                }
                builder.append(replacement);
            }
        }
        return builder == null ? value : builder.toString();
    }
}
