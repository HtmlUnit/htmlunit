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

import static java.nio.charset.StandardCharsets.UTF_16BE;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;

import org.htmlunit.html.DomAttr;
import org.htmlunit.html.DomDocumentFragment;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.Html;
import org.htmlunit.html.HtmlDivision;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSpan;
import org.htmlunit.util.MimeType;
import org.htmlunit.xml.XmlPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.w3c.dom.DOMConfiguration;
import org.w3c.dom.DOMErrorHandler;
import org.w3c.dom.DOMException;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.DOMStringList;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Node;

/**
 * Tests for the {@link org.w3c.dom.Document} part of {@link SgmlPage}.
 *
 * @author Ronald Brill
 */
public class SgmlPage2Test extends SimpleWebTestCase {

    private XmlPage loadXmlPage(final String xml) throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, xml, MimeType.TEXT_XML);
        return getWebClientWithMockWebConnection().getPage(URL_SECOND);
    }

    private static void assertDOMException(final short code, final Executable executable) {
        assertEquals(code, assertThrows(DOMException.class, executable).code);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void createAttributeNSXml() throws Exception {
        final XmlPage page = loadXmlPage("<r/>");

        final DomAttr attribute = page.createAttributeNS("urn:1", "p:Key");
        assertEquals("p:Key", attribute.getName());
        assertEquals("Key", attribute.getLocalName());
        assertEquals("p", attribute.getPrefix());
        assertEquals("urn:1", attribute.getNamespaceURI());
        assertEquals("", attribute.getValue());
        assertNull(attribute.getOwnerElement());
        assertSame(page, attribute.getOwnerDocument());

        assertNull(page.createAttributeNS(null, "k").getNamespaceURI());
        assertNull(page.createAttributeNS("", "k").getNamespaceURI());
        assertEquals("http://www.w3.org/2000/xmlns/",
                page.createAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p").getNamespaceURI());

        assertDOMException(DOMException.NAMESPACE_ERR, () -> page.createAttributeNS(null, "p:k"));
        assertDOMException(DOMException.NAMESPACE_ERR, () -> page.createAttributeNS("urn:1", "xml:k"));
        assertDOMException(DOMException.NAMESPACE_ERR, () -> page.createAttributeNS("urn:1", "xmlns"));
        assertDOMException(DOMException.NAMESPACE_ERR,
                () -> page.createAttributeNS("http://www.w3.org/2000/xmlns/", "k"));

        attribute.setValue("v");
        final DomElement root = page.getDocumentElement();
        root.setAttributeNodeNS(attribute);
        assertEquals("v", root.getAttributeNS("urn:1", "Key"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void createEntityReferenceXml() throws Exception {
        final XmlPage page = loadXmlPage("<r/>");
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> page.createEntityReference("amp"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void importNode() throws Exception {
        final XmlPage source = loadXmlPage(
                "<r xmlns:p='urn:1'><p:e id='1' p:k='v'>t<!--c--><f/><![CDATA[d]]><?t d?></p:e></r>");
        final HtmlPage target = loadPage(DOCTYPE_HTML + "<html><body id='tag'></body></html>");
        final DomElement original = source.getElementById("1");

        final DomElement copy = (DomElement) target.importNode(original, true);
        assertNotSame(original, copy);
        assertNull(copy.getParentNode());
        assertSame(source.getDocumentElement(), original.getParentNode());
        assertTrue(original.isEqualNode(copy));

        // the original is not changed
        assertSame(source, original.getPage());
        assertSame(source, original.getAttributeNode("id").getPage());
        assertSame(original, original.getAttributeNode("id").getOwnerElement());
        assertSame(target, copy.getPage());
        for (final DomNode node : copy.getDescendants()) {
            assertSame(target, node.getPage());
        }
        assertSame(target, copy.getAttributeNode("id").getPage());
        assertSame(copy, copy.getAttributeNode("id").getOwnerElement());
        assertEquals("v", copy.getAttributeNS("urn:1", "k"));

        target.getBody().appendChild(copy);
        assertSame(copy, target.getElementById("1"));

        final DomElement shallow = (DomElement) target.importNode(original, false);
        assertFalse(shallow.hasChildNodes());
        assertEquals("1", shallow.getId());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void importNodeHtml() throws Exception {
        final HtmlPage source = loadPage(DOCTYPE_HTML + "<html><body><div id='1'><p>x</p></div></body></html>");
        final XmlPage target = loadXmlPage("<r/>");

        final DomNode copy = (DomNode) target.importNode(source.getElementById("1"), true);
        assertTrue(copy instanceof HtmlDivision);
        assertEquals(Html.XHTML_NAMESPACE, copy.getNamespaceURI());
        target.getDocumentElement().appendChild(copy);
        assertSame(copy, target.getElementById("1"));

        // same page
        final HtmlDivision div = (HtmlDivision) source.importNode(source.getElementById("1"), true);
        assertEquals(Html.XHTML_NAMESPACE, div.getNamespaceURI());
        source.getBody().appendChild(div);
        assertEquals(2, source.getByXPath("//div/p").size());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void importNodeOtherTypes() throws Exception {
        final XmlPage source = loadXmlPage("<!DOCTYPE r><r k='v'/>");
        final XmlPage target = loadXmlPage("<x/>");

        final DomAttr attribute = source.getDocumentElement().getAttributeNode("k");
        final DomAttr copy = (DomAttr) target.importNode(attribute, false);
        assertNotSame(attribute, copy);
        assertEquals("v", copy.getValue());
        assertNull(copy.getOwnerElement());
        assertSame(target, copy.getPage());
        target.getDocumentElement().setAttributeNodeNS(copy);

        final DomDocumentFragment fragment = source.createDocumentFragment();
        fragment.appendChild(source.createTextNode("t"));
        assertEquals("t", target.importNode(fragment, true).getTextContent());
        assertFalse(target.importNode(fragment, false).hasChildNodes());

        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> target.importNode(source, true));
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> target.importNode(source.getDoctype(), true));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void importNodeForeign() throws Exception {
        final Document foreign = loadXmlPage(
                "<r xmlns='urn:d' xmlns:p='urn:1' p:k='v' id='1'>t<!--c--><p:f/><![CDATA[d]]><?t d?></r>")
                .getXmlDocument();
        assertFalse(foreign.getDocumentElement() instanceof DomNode);

        final XmlPage target = loadXmlPage("<x/>");
        final DomElement copy = (DomElement) target.importNode(foreign.getDocumentElement(), true);
        assertTrue(copy.isEqualNode(foreign.getDocumentElement()));
        assertSame(target, copy.getLastChild().getPage());
        target.getDocumentElement().appendChild(copy);
        assertSame(copy, target.getElementById("1"));
        assertEquals("v", copy.getAttributeNS("urn:1", "k"));

        assertFalse(target.importNode(foreign.getDocumentElement(), false).hasChildNodes());

        final DomAttr attribute = (DomAttr) target.importNode(
                foreign.getDocumentElement().getAttributeNode("p:k"), false);
        assertEquals("urn:1", attribute.getNamespaceURI());
        assertEquals("v", attribute.getValue());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void adoptNode() throws Exception {
        final XmlPage source = loadXmlPage("<r xmlns:p='urn:1'><e id='1' p:k='v'>t<f/></e></r>");
        final HtmlPage target = loadPage(DOCTYPE_HTML + "<html><body id='tag'></body></html>");
        final DomElement element = source.getElementById("1");

        assertSame(element, target.adoptNode(element));
        assertNull(element.getParentNode());
        assertNull(source.getElementById("1"));
        assertFalse(source.getDocumentElement().hasChildNodes());
        assertSame(target, element.getOwnerDocument());
        assertSame(target, element.getAttributeNode("id").getOwnerDocument());
        assertSame(target, element.getLastChild().getOwnerDocument());

        target.getBody().appendChild(element);
        assertSame(element, target.getElementById("1"));
        assertEquals("v", element.getAttributeNS("urn:1", "k"));

        // same document
        assertSame(element, target.adoptNode(element));
        assertNull(element.getParentNode());
        assertNull(target.getElementById("1"));
        assertSame(element, target.adoptNode(element));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void adoptNodeAttribute() throws Exception {
        final XmlPage source = loadXmlPage("<!DOCTYPE r><r k='v'/>");
        final XmlPage target = loadXmlPage("<x/>");

        final DomAttr attribute = source.getDocumentElement().getAttributeNode("k");
        assertSame(attribute, target.adoptNode(attribute));
        assertNull(attribute.getOwnerElement());
        assertFalse(source.getDocumentElement().hasAttribute("k"));
        assertSame(target, attribute.getOwnerDocument());
        assertEquals("v", attribute.getValue());
        assertTrue(attribute.getSpecified());
        target.getDocumentElement().setAttributeNodeNS(attribute);
        assertEquals("v", target.getDocumentElement().getAttribute("k"));

        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> target.adoptNode(source));
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> target.adoptNode(source.getDoctype()));

        // different implementation
        assertNull(target.adoptNode(source.getXmlDocument().getDocumentElement()));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void adoptNodeUserDeterminedId() throws Exception {
        final XmlPage source = loadXmlPage("<r><e key='k1'/></r>");
        final XmlPage target = loadXmlPage("<x/>");

        final DomElement element = source.getDocumentElement().getFirstElementChild();
        element.setIdAttribute("key", true);
        target.getDocumentElement().appendChild((DomNode) target.adoptNode(element));
        assertSame(element, target.getElementById("k1"));
        assertNull(source.getElementById("k1"));
    }

    /**
     * The attribute nodes are moved also.
     * @throws Exception if the test fails
     */
    @Test
    public void appendChildFromOtherPage() throws Exception {
        final XmlPage source = loadXmlPage("<r><e id='1' key='k1'><f k='v'/></e></r>");
        final XmlPage target = loadXmlPage("<x/>");
        final DomElement element = source.getElementById("1");
        element.setIdAttribute("key", true);

        target.getDocumentElement().appendChild(element);
        assertSame(target, element.getOwnerDocument());
        assertSame(target, element.getAttributeNode("id").getOwnerDocument());
        assertSame(target, element.getFirstElementChild().getAttributeNode("k").getOwnerDocument());
        assertSame(element, target.getElementById("k1"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void renameNode() throws Exception {
        final XmlPage page = loadXmlPage("<r xmlns:p='urn:1'><a/><e id='1' p:k='v'>t<f/></e><b/></r>");
        final DomElement root = page.getDocumentElement();
        final DomElement element = page.getElementById("1");
        element.setUserData("key", "data", null);

        final DomElement renamed = (DomElement) page.renameNode(element, "urn:1", "p:x");
        assertEquals("p:x", renamed.getNodeName());
        assertEquals("x", renamed.getLocalName());
        assertEquals("p", renamed.getPrefix());
        assertEquals("urn:1", renamed.getNamespaceURI());

        assertSame(renamed, page.getElementById("1"));
        assertEquals("v", renamed.getAttributeNS("urn:1", "k"));
        assertEquals("data", renamed.getUserData("key"));
        assertEquals("t", renamed.getFirstChild().getNodeValue());
        assertEquals("f", renamed.getLastChild().getNodeName());
        assertEquals("a", renamed.getPreviousSibling().getNodeName());
        assertEquals("b", renamed.getNextSibling().getNodeName());
        assertEquals(3, root.getChildNodes().getLength());
        assertNull(element.getParentNode());

        // nothing to do
        assertSame(renamed, page.renameNode(renamed, "urn:1", "p:x"));

        final DomElement renamedRoot = (DomElement) page.renameNode(root, null, "root");
        assertSame(renamedRoot, page.getDocumentElement());
        assertEquals(3, renamedRoot.getChildNodes().getLength());

        // without parent
        final DomNode detached = (DomNode) page.renameNode(page.createElement("d"), "", "e");
        assertEquals("e", detached.getNodeName());
        assertNull(detached.getNamespaceURI());
        assertNull(detached.getParentNode());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void renameNodeHtml() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML
                + "<html><body><div id='1' class='c'>x<b>y</b></div><p>z</p></body></html>");

        final DomNode renamed = (DomNode) page.renameNode(page.getElementById("1"), Html.XHTML_NAMESPACE, "span");
        assertTrue(renamed instanceof HtmlSpan);
        assertSame(renamed, page.getElementById("1"));
        assertSame(renamed, page.getBody().getFirstChild());
        assertEquals("c", ((HtmlSpan) renamed).getAttribute("class"));
        assertEquals("xy", renamed.getTextContent());
        assertEquals("xy\nz", page.asNormalizedText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void renameNodeAttribute() throws Exception {
        final XmlPage page = loadXmlPage("<r k='v'/>");
        final DomElement root = page.getDocumentElement();

        final DomAttr renamed = (DomAttr) page.renameNode(root.getAttributeNode("k"), "urn:1", "p:x");
        assertEquals("p:x", renamed.getName());
        assertEquals("v", renamed.getValue());
        assertSame(root, renamed.getOwnerElement());
        assertFalse(root.hasAttribute("k"));
        assertEquals("v", root.getAttributeNS("urn:1", "x"));

        final DomAttr detached = (DomAttr) page.renameNode(page.createAttribute("a"), null, "b");
        assertEquals("b", detached.getName());
        assertNull(detached.getOwnerElement());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void renameNodeErrors() throws Exception {
        final XmlPage page = loadXmlPage("<r>t</r>");
        final XmlPage other = loadXmlPage("<x/>");

        final DomElement root = page.getDocumentElement();
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> page.renameNode(root.getFirstChild(), null, "a"));
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> page.renameNode(page, null, "a"));
        assertDOMException(DOMException.WRONG_DOCUMENT_ERR,
                () -> page.renameNode(other.getDocumentElement(), null, "a"));
        assertDOMException(DOMException.WRONG_DOCUMENT_ERR,
                () -> page.renameNode(page.getXmlDocument().getDocumentElement(), null, "a"));
        assertDOMException(DOMException.NAMESPACE_ERR, () -> page.renameNode(root, null, "p:a"));
        assertDOMException(DOMException.NAMESPACE_ERR, () -> page.renameNode(root, "urn:1", "xml:a"));
        assertSame(root, page.getDocumentElement());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void features() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body id='tag'>text</body></html>");
        final DOMImplementation implementation = page.getImplementation();
        assertSame(implementation, page.getImplementation());

        final String[][] supported = {{"Core", null}, {"core", ""}, {"CORE", "2.0"}, {"+Core", "3.0"},
            {"XML", "1.0"}, {"xml", "2.0"}, {"XML", "3.0"}, {"XML", null}};
        for (final String[] feature : supported) {
            assertTrue(implementation.hasFeature(feature[0], feature[1]));
            assertSame(implementation, implementation.getFeature(feature[0], feature[1]));
            assertTrue(page.getBody().isSupported(feature[0], feature[1]));
            assertSame(page.getBody(), page.getBody().getFeature(feature[0], feature[1]));
        }

        final String[][] unsupported = {{"Core", "4.0"}, {"XML", "x"}, {"Events", null}, {"LS", "3.0"}, {"", null},
            {null, null}};
        for (final String[] feature : unsupported) {
            assertFalse(implementation.hasFeature(feature[0], feature[1]));
            assertNull(implementation.getFeature(feature[0], feature[1]));
            assertFalse(page.getBody().isSupported(feature[0], feature[1]));
            assertNull(page.getBody().getFeature(feature[0], feature[1]));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void createDocument() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body></body></html>");
        createDocument(page);
        createDocument(loadXmlPage("<r/>"));
    }

    private void createDocument(final SgmlPage page) {
        final DOMImplementation implementation = page.getImplementation();

        final DocumentType doctype = implementation.createDocumentType("p:root", "pub", "sys");
        assertEquals("p:root", doctype.getName());
        assertEquals("pub", doctype.getPublicId());
        assertEquals("sys", doctype.getSystemId());

        final XmlPage document = (XmlPage) implementation.createDocument("urn:1", "p:root", doctype);
        assertNotSame(page, document);
        assertSame(doctype, document.getDoctype());
        assertSame(document, doctype.getOwnerDocument());
        assertSame(doctype, document.getFirstChild());
        final DomElement root = document.getDocumentElement();
        assertEquals("p:root", root.getNodeName());
        assertEquals("urn:1", root.getNamespaceURI());
        assertSame(document, root.getOwnerDocument());
        root.appendChild(document.createElement("child"));
        assertNotNull(document.getFirstByXPath("//child"));

        final Document empty = implementation.createDocument(null, null, null);
        assertNull(empty.getDocumentElement());
        assertNull(empty.getDoctype());

        // already used
        assertDOMException(DOMException.WRONG_DOCUMENT_ERR, () -> implementation.createDocument(null, "a", doctype));
        assertDOMException(DOMException.NAMESPACE_ERR, () -> implementation.createDocument(null, "p:a", null));
        assertDOMException(DOMException.NAMESPACE_ERR, () -> implementation.createDocument("urn:1", null, null));
        assertDOMException(DOMException.INVALID_CHARACTER_ERR,
                () -> implementation.createDocumentType("a b", null, null));
        assertDOMException(DOMException.INVALID_CHARACTER_ERR,
                () -> implementation.createDocumentType("", null, null));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void documentURI() throws Exception {
        final HtmlPage html = loadPage(DOCTYPE_HTML + "<html><body></body></html>");
        assertEquals(URL_FIRST.toExternalForm(), html.getDocumentURI());
        documentURI(html);

        final XmlPage xml = loadXmlPage("<r/>");
        assertEquals(URL_SECOND.toExternalForm(), xml.getDocumentURI());
        documentURI(xml);
    }

    private static void documentURI(final SgmlPage page) {
        final String url = page.getUrl().toExternalForm();
        page.setDocumentURI("http://www.example.org/");
        assertEquals("http://www.example.org/", page.getDocumentURI());
        assertEquals(url, page.getUrl().toExternalForm());
        page.setDocumentURI(null);
        assertEquals(url, page.getDocumentURI());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void strictErrorChecking() throws Exception {
        final SgmlPage[] pages = {loadPage(DOCTYPE_HTML + "<html><body></body></html>"), loadXmlPage("<r/>")};
        for (final SgmlPage page : pages) {
            assertTrue(page.getStrictErrorChecking());
            page.setStrictErrorChecking(false);
            assertFalse(page.getStrictErrorChecking());
            page.setStrictErrorChecking(true);
            assertTrue(page.getStrictErrorChecking());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void inputEncoding() throws Exception {
        getMockWebConnection().setResponse(URL_FIRST, DOCTYPE_HTML + "<html><body></body></html>",
                "text/html;charset=UTF-8", UTF_8);
        final HtmlPage html = getWebClientWithMockWebConnection().getPage(URL_FIRST);
        assertEquals("UTF-8", html.getInputEncoding());

        assertEquals("UTF-8", loadXmlPage("<r/>").getInputEncoding());
        assertEquals("UTF-16BE", loadXmlPageBytes("\uFEFF<r/>".getBytes(UTF_16BE)).getInputEncoding());
        assertNull(html.getImplementation().createDocument(null, "r", null).getInputEncoding());
    }

    private XmlPage loadXmlPageBytes(final byte[] xml) throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, xml, 200, "OK", MimeType.TEXT_XML, new ArrayList<>());
        return getWebClientWithMockWebConnection().getPage(URL_SECOND);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void xmlVersionAndStandalone() throws Exception {
        final XmlPage page = loadXmlPage("<r/>");
        assertEquals("1.0", page.getXmlVersion());
        assertFalse(page.getXmlStandalone());

        page.setXmlVersion("1.1");
        assertEquals("1.1", page.getXmlVersion());
        page.setXmlStandalone(true);
        assertTrue(page.getXmlStandalone());

        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> page.setXmlVersion("2.0"));
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> page.setXmlVersion(null));
        assertEquals("1.1", page.getXmlVersion());

        final XmlPage declared = loadXmlPage("<?xml version='1.1' standalone='yes'?><r/>");
        assertEquals("1.1", declared.getXmlVersion());
        assertTrue(declared.getXmlStandalone());

        final HtmlPage html = loadPage(DOCTYPE_HTML + "<html><body></body></html>");
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> html.setXmlVersion("1.0"));
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> html.setXmlStandalone(true));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void domConfig() throws Exception {
        final SgmlPage[] pages = {loadPage(DOCTYPE_HTML + "<html><body></body></html>"), loadXmlPage("<r/>")};
        for (final SgmlPage page : pages) {
            domConfig(page.getDomConfig());
            assertSame(page.getDomConfig(), page.getDomConfig());
        }
    }

    private void domConfig(final DOMConfiguration config) {
        final String[] trueByDefault = {"cdata-sections", "comments", "element-content-whitespace", "entities",
            "namespace-declarations", "namespaces", "split-cdata-sections", "well-formed"};
        final String[] falseByDefault = {"canonical-form", "check-character-normalization", "datatype-normalization",
            "infoset", "normalize-characters", "validate", "validate-if-schema"};
        for (final String name : trueByDefault) {
            assertEquals(name, Boolean.TRUE, config.getParameter(name));
            assertTrue(config.canSetParameter(name, Boolean.TRUE));
            assertTrue(config.getParameterNames().contains(name));
        }
        for (final String name : falseByDefault) {
            assertEquals(name, Boolean.FALSE, config.getParameter(name));
            assertTrue(config.canSetParameter(name, Boolean.FALSE));
            assertTrue(config.getParameterNames().contains(name));
        }

        final DOMStringList names = config.getParameterNames();
        assertEquals(trueByDefault.length + falseByDefault.length + 1, names.getLength());
        assertEquals("canonical-form", names.item(0));
        assertNull(names.item(-1));
        assertNull(names.item(names.getLength()));

        // case-insensitive
        config.setParameter("Comments", Boolean.FALSE);
        assertEquals(Boolean.FALSE, config.getParameter("comments"));
        config.setParameter("comments", Boolean.TRUE);

        assertNull(config.getParameter("error-handler"));
        final DOMErrorHandler handler = error -> true;
        config.setParameter("error-handler", handler);
        assertSame(handler, config.getParameter("error-handler"));
        config.setParameter("error-handler", null);

        assertFalse(config.canSetParameter("validate", Boolean.TRUE));
        assertFalse(config.canSetParameter("comments", "true"));
        assertFalse(config.canSetParameter("comments", null));
        assertFalse(config.canSetParameter("unknown", Boolean.TRUE));
        assertDOMException(DOMException.NOT_SUPPORTED_ERR, () -> config.setParameter("validate", Boolean.TRUE));
        assertDOMException(DOMException.TYPE_MISMATCH_ERR, () -> config.setParameter("comments", "true"));
        assertDOMException(DOMException.TYPE_MISMATCH_ERR, () -> config.setParameter("error-handler", Boolean.TRUE));
        assertDOMException(DOMException.NOT_FOUND_ERR, () -> config.setParameter("unknown", Boolean.TRUE));
        assertDOMException(DOMException.NOT_FOUND_ERR, () -> config.getParameter("unknown"));

        config.setParameter("infoset", Boolean.FALSE);
        assertEquals(Boolean.TRUE, config.getParameter("cdata-sections"));
        config.setParameter("infoset", Boolean.TRUE);
        assertEquals(Boolean.TRUE, config.getParameter("infoset"));
        assertEquals(Boolean.FALSE, config.getParameter("cdata-sections"));
        assertEquals(Boolean.FALSE, config.getParameter("entities"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void normalizeDocument() throws Exception {
        final XmlPage page = loadXmlPage("<!--a--><r>one<!--b--><![CDATA[<two>]]><c><!--d-->x</c></r>");
        final DomElement root = page.getDocumentElement();

        page.normalizeDocument();
        assertEquals(4, root.getChildNodes().getLength());

        page.getDomConfig().setParameter("cdata-sections", Boolean.FALSE);
        page.normalizeDocument();
        assertEquals(4, root.getChildNodes().getLength());
        assertEquals(Node.TEXT_NODE, root.getChildNodes().item(2).getNodeType());

        page.getDomConfig().setParameter("comments", Boolean.FALSE);
        page.normalizeDocument();
        assertSame(root, page.getFirstChild());
        assertEquals(2, root.getChildNodes().getLength());
        assertEquals("one<two>", root.getFirstChild().getNodeValue());
        assertEquals("one<two>x", root.getTextContent());

        // no root element
        page.getImplementation().createDocument(null, null, null).normalizeDocument();
    }
}
