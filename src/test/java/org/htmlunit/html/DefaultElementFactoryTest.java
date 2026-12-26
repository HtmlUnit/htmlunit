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
package org.htmlunit.html;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.htmlunit.SimpleWebTestCase;
import org.junit.jupiter.api.Test;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Tests for {@link DefaultElementFactory}.
 *
 * @author Marcos Vinicius B. de Souza
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Alon Harel
 * @since 1.2
 */
public class DefaultElementFactoryTest extends SimpleWebTestCase {

    /**
     * Test that the attribute order is the same as the provided one.
     * @throws Exception if the test fails
     */
    @Test
    public void attributeOrder() throws Exception {
        // Construct the test page.
        final String html = DOCTYPE_HTML
                + "<html><head><title>test page</title></head>\n"
                + "<body><div>test message</div></body></html>";

        // Load the test page.
        final HtmlPage htmlPage = loadPage(html);

        // Creates the attributes of the 'anchor'.
        final AttributesImpl atts = new AttributesImpl();
        atts.addAttribute(null, "href", "href", null, "http://www.google.com");
        atts.addAttribute(null, "tabindex", "tabindex", null, "2");
        atts.addAttribute(null, "accesskey", "accesskey", null, "F");

        // Access the factory.
        final DefaultElementFactory defaultElementFactory = new DefaultElementFactory();

        // Create a anchor element
        final HtmlAnchor anchor = (HtmlAnchor) defaultElementFactory.createElement(htmlPage, "a", atts);

        verifyAttributes(anchor);
    }

    /**
     * Checks that the factory attaches attributes in order and records their namespace prefixes.
     * @throws Exception if the test fails
     */
    @Test
    public void attributeOwnersAndNamespaces() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body></body></html>");
        final AttributesImpl attributes = new AttributesImpl();
        attributes.addAttribute(null, "id", "id", "CDATA", "first");
        attributes.addAttribute("urn:example", "label", "data:label", "CDATA", "value");
        attributes.addAttribute(null, "id", "id", "CDATA", "second");

        final HtmlElement element = new DefaultElementFactory().createElement(page, "div", attributes);
        assertEquals(2, element.getAttributes().getLength());
        assertEquals("first", element.getAttribute("id"));
        assertEquals("value", element.getAttributeNS("urn:example", "label"));
        assertSame(element, element.getAttributeNode("id").getOwnerElement());
        assertSame(element, element.getAttributeNode("data:label").getOwnerElement());
        assertSame(element.getAttributeNode("data:label"), element.getAttributes().item(1));
    }

    /**
     * Checks that an element built from a plain map (not the one of the factory) attaches its attributes
     * and records their namespace prefixes.
     * @throws Exception if the test fails
     */
    @Test
    public void attributeOwnersAndNamespacesFromPlainMap() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body></body></html>");
        final Map<String, DomAttr> attributes = new LinkedHashMap<>();
        attributes.put("id", new DomAttr(page, null, "id", "first", true));
        attributes.put("data:label", new DomAttr(page, "urn:example", "data:label", "value", true));

        final DomElement element = new DomElement("urn:test", "test", page, attributes);
        assertEquals(2, element.getAttributes().getLength());
        assertSame(element, element.getAttributeNode("id").getOwnerElement());
        assertSame(element, element.getAttributeNode("data:label").getOwnerElement());
        assertSame(element.getAttributeNode("data:label"), element.getAttributes().item(1));
        assertEquals("value", element.getAttributeNS("urn:example", "label"));
    }

    /**
     * Checks that an attribute dropped while the names are lowercased is not attached to the element.
     * @throws Exception if the test fails
     */
    @Test
    public void attributeDroppedByLowercasingHasNoOwner() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body></body></html>");
        final DomAttr dropped = new DomAttr(page, null, "ID", "first", true);
        final DomAttr kept = new DomAttr(page, null, "id", "second", true);
        final Map<String, DomAttr> attributes = new LinkedHashMap<>();
        attributes.put("ID", dropped);
        attributes.put("id", kept);

        final HtmlDivision element = new HtmlDivision(HtmlDivision.TAG_NAME, page, attributes);
        assertEquals(1, element.getAttributes().getLength());
        assertEquals("second", element.getAttribute("id"));
        assertSame(element, kept.getOwnerElement());
        assertNull(dropped.getOwnerElement());
    }

    /**
     * @param anchor the anchor which attributes should be checked
     */
    private static void verifyAttributes(final HtmlAnchor anchor) {
        // Get the attributes iterator
        final Iterator<DomAttr> attributeEntriesIterator = anchor.getAttributesMap().values().iterator();

        // Verify if the attributes are in ascending order of name.
        DomAttr htmlAttr = attributeEntriesIterator.next();
        assertEquals("href", htmlAttr.getNodeName());
        assertEquals("http://www.google.com", htmlAttr.getValue());

        htmlAttr = attributeEntriesIterator.next();
        assertEquals("tabindex", htmlAttr.getNodeName());
        assertEquals("2", htmlAttr.getValue());

        htmlAttr = attributeEntriesIterator.next();
        assertEquals("accesskey", htmlAttr.getNodeName());
        assertEquals("F", htmlAttr.getValue());
    }

    /**
     * Test the order of attributes.
     * @throws Exception if the test fails
     */
    @Test
    public void attributeOrderLive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<a href='http://www.google.com' tabindex='2' accesskey='F'>foo</a>\n"
            + "</body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlAnchor anchor = page.getAnchorByText("foo");

        verifyAttributes(anchor);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void parsedAttributeNodeIdentity() throws Exception {
        getWebClient().getOptions().setJavaScriptEnabled(false);
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<div id='one' title='' data-label='before'></div>"
                + "<div id='two' title='other'></div>");
        final HtmlElement element = page.getHtmlElementById("one");
        assertTrue(element.hasAttribute("TITLE"));
        assertTrue(DomElement.isAttributeDefined(element.getAttribute("title")));
        assertSame(DomElement.ATTRIBUTE_NOT_DEFINED, element.getAttribute("missing"));
        assertEquals("before", element.getAttribute("DATA-label"));
        assertEquals(3, element.getAttributes().getLength());

        final DomAttr label = element.getAttributeNode("data-label");
        assertSame(element, label.getOwnerElement());
        assertSame(label, element.getAttributes().item(2));
        assertSame(label, element.getAttributesMap().get("DATA-LABEL"));
        label.setValue("after");
        assertEquals("after", element.getAttributeDirect("data-label"));
        assertEquals("other", page.getHtmlElementById("two").getAttribute("title"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void editParsedAttributesBeforeNodeAccess() throws Exception {
        getWebClient().getOptions().setJavaScriptEnabled(false);
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<div id='test' title='first' title='ignored' class='old'></div>");
        final HtmlElement element = page.getHtmlElementById("test");
        assertEquals("first", element.getAttribute("title"));
        element.removeAttribute("title");
        element.setAttribute("class", "new");
        element.setAttribute("data-extra", "last");
        assertFalse(element.hasAttribute("title"));
        assertEquals("new", element.getAttributeNode("class").getValue());
        assertEquals("data-extra", element.getAttributes().item(2).getNodeName());
        assertEquals(3, element.getAttributesMap().size());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void initiallyEmptyAttributesStayIndependent() throws Exception {
        getWebClient().getOptions().setJavaScriptEnabled(false);
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<div></div><p></p>");
        final DomElement div = page.querySelector("div");
        final DomElement paragraph = page.querySelector("p");
        assertFalse(div.hasAttributes());
        div.setAttribute("title", "value");
        assertSame(div, div.getAttributeNode("title").getOwnerElement());
        assertFalse(paragraph.hasAttributes());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void serializeBeforeAttributeNodeAccess() throws Exception {
        getWebClient().getOptions().setJavaScriptEnabled(false);
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<div id='one' title='' data-label='before'></div>");

        final HtmlPage copy = clone(page);
        final HtmlElement element = copy.getHtmlElementById("one");
        assertTrue(element.hasAttribute("title"));
        assertEquals("", element.getAttribute("title"));
        final DomAttr label = element.getAttributeNode("data-label");
        assertSame(element, label.getOwnerElement());
        assertEquals("before", label.getValue());
        label.setValue("after");
        assertEquals("after", element.getAttribute("data-label"));
        assertEquals("before", page.getHtmlElementById("one").getAttribute("data-label"));
    }
}
