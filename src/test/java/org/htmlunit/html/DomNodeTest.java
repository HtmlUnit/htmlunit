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

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.htmlunit.ElementNotFoundException;
import org.htmlunit.SgmlPage;
import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.WebClient;
import org.htmlunit.html.DomNode.DescendantHtmlElementsIterator;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.MimeType;
import org.htmlunit.xml.XmlPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.w3c.dom.DOMException;
import org.w3c.dom.TypeInfo;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Tests for {@link DomNode}.
 *
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class DomNodeTest extends SimpleWebTestCase {

    /**
     * Test hasAttributes() on an element with attributes.
     * @throws Exception if the test fails
     */
    @Test
    public void elementHasAttributesWith() throws Exception {
        final String content = DOCTYPE_HTML + "<html><head></head><body id='tag'>text</body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");
        assertTrue("Element should have attribute", node.hasAttributes());
    }

    /**
     * Test hasAttributes() on an element with no attributes.
     * @throws Exception if the test fails
     */
    @Test
    public void elementHasAttributesNone() throws Exception {
        final String content = DOCTYPE_HTML + "<html><head></head><body id='tag'>text</body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");
        final DomNode parent = node.getParentNode();
        assertFalse("Element should not have attribute", parent.hasAttributes());
    }

    /**
     * Test hasAttributes on a node that is not defined to have attributes.
     * @throws Exception if the test fails
     */
    @Test
    public void nonElementHasAttributes() throws Exception {
        final String content = DOCTYPE_HTML + "<html><head></head><body id='tag'>text</body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");
        final DomNode child = node.getFirstChild();
        assertFalse("Text should not have attribute", child.hasAttributes());
    }

    /**
     * Test getPrefix on a node that is not defined to have a prefix.
     * @throws Exception if the test fails
     */
    @Test
    public void nonElementGetPrefix() throws Exception {
        final String content = DOCTYPE_HTML + "<html><head></head><body id='tag'>text</body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");
        final DomNode child = node.getFirstChild();
        assertEquals("Text should not have a prefix", null, child.getPrefix());
    }

    /**
     * Test getNamespaceURI on a node that is not defined to have a namespace.
     * @throws Exception if the test fails
     */
    @Test
    public void nonElementGetNamespaceURI() throws Exception {
        final String content = DOCTYPE_HTML + "<html><head></head><body id='tag'>text</body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");
        final DomNode child = node.getFirstChild();
        assertEquals("Text should not have a prefix", null, child.getNamespaceURI());
    }

    /**
     * Test getLocalName on a node that is not defined to have a local name.
     * @throws Exception if the test fails
     */
    @Test
    public void nonElementGetLocalName() throws Exception {
        final String content = DOCTYPE_HTML + "<html><head></head><body id='tag'>text</body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");
        final DomNode child = node.getFirstChild();
        assertEquals("Text should not have a prefix", null, child.getLocalName());
    }

    /**
     * Test setPrefix on a node that is not defined to have a prefix.
     * @throws Exception if the test fails
     */
    @Test
    public void nonElementSetPrefix() throws Exception {
        final String content = DOCTYPE_HTML + "<html><head></head><body id='tag'>text</body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");
        final DomNode child = node.getFirstChild();
        child.setPrefix("bar"); // This does nothing.
        assertEquals("Text should not have a prefix", null, child.getPrefix());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void removeAllChildren() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<p id='tag'><table>\n"
            + "<tr><td>row 1</td></tr>\n"
            + "<tr><td>row 2</td></tr>\n"
            + "</table></p></body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");
        node.removeAllChildren();
        assertEquals("Did not remove all nodes", null, node.getFirstChild());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void replace() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<br><div id='tag'></div><br><div id='tag2'/></body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");

        final DomNode previousSibling = node.getPreviousSibling();
        final DomNode nextSibling = node.getNextSibling();
        final DomNode parent = node.getParentNode();

        // position among parent's children
        final int position = readPositionAmongParentChildren(node);

        final DomNode newNode = new DomText(page, "test");
        node.replace(newNode);
        assertSame("previous sibling", previousSibling, newNode.getPreviousSibling());
        assertSame("next sibling", nextSibling, newNode.getNextSibling());
        assertSame("parent", parent, newNode.getParentNode());
        assertSame(newNode, previousSibling.getNextSibling());
        assertSame(newNode, nextSibling.getPreviousSibling());
        assertEquals(position, readPositionAmongParentChildren(newNode));

        final AttributesImpl attributes = new AttributesImpl();
        attributes.addAttribute(null, "id", "id", null, "tag2"); // with the same id as the node to replace
        final DomNode node2 = page.getHtmlElementById("tag2");
        assertEquals("div", node2.getNodeName());

        final DomNode node3 = page.getWebClient().getPageCreator().getHtmlParser()
                                .getFactory(HtmlSpan.TAG_NAME)
                                .createElement(page, HtmlSpan.TAG_NAME, attributes);
        node2.replace(node3);
        assertEquals("span", page.getHtmlElementById("tag2").getTagName());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getNewNodeById() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<br><div id='tag'/></body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");

        final AttributesImpl attributes = new AttributesImpl();
        attributes.addAttribute(null, "id", "id", null, "newElt");
        final DomNode newNode = page.getWebClient().getPageCreator().getHtmlParser()
                                    .getFactory(HtmlDivision.TAG_NAME)
                                    .createElement(page, HtmlDivision.TAG_NAME, attributes);
        assertThrows(ElementNotFoundException.class,
                () -> page.getHtmlElementById("newElt"),
                "Element should not exist yet");

        node.replace(newNode);

        page.getHtmlElementById("newElt");
        assertThrows(ElementNotFoundException.class,
                () -> page.getHtmlElementById("tag"),
                "Element should not exist anymore");

        newNode.insertBefore(node);
        page.getHtmlElementById("tag");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void appendChild() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<br><div><div id='tag'></div></div><br></body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");

        final DomNode parent = node.getParentNode();

        // position among parent's children
        final int position = readPositionAmongParentChildren(node);

        final DomNode newNode = new DomText(page, "test");
        parent.appendChild(newNode);
        assertSame("new node previous sibling", node, newNode.getPreviousSibling());
        assertSame("new node next sibling", null, newNode.getNextSibling());
        assertSame("next sibling", newNode, node.getNextSibling());
        assertSame("parent", parent, newNode.getParentNode());
        assertEquals(position + 1, readPositionAmongParentChildren(newNode));

        final DomNode newNode2 = new DomText(page, "test2");
        parent.appendChild(newNode2);
        page.getHtmlElementById("tag");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void insertBefore() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<br><div id='tag'></div><br></body></html>";
        final HtmlPage page = loadPage(content);

        final DomNode node = page.getElementById("tag");

        final DomNode previousSibling = node.getPreviousSibling();
        final DomNode nextSibling = node.getNextSibling();
        final DomNode parent = node.getParentNode();

        // position among parent's children
        final int position = readPositionAmongParentChildren(node);

        final DomNode newNode = new DomText(page, "test");
        node.insertBefore(newNode);
        assertSame("new node previous sibling", previousSibling, newNode.getPreviousSibling());
        assertSame("previous sibling", newNode, node.getPreviousSibling());
        assertSame("new node next sibling", node, newNode.getNextSibling());
        assertSame("next sibling", nextSibling, node.getNextSibling());
        assertSame("parent", parent, newNode.getParentNode());
        assertSame(newNode, previousSibling.getNextSibling());
        assertSame(node, nextSibling.getPreviousSibling());
        assertEquals(position, readPositionAmongParentChildren(newNode));
    }

    /**
     * Reads the position of the node among the children of its parent
     * @param node the node to look at
     * @return the position
     */
    private static int readPositionAmongParentChildren(final DomNode node) {
        int i = 0;
        for (final DomNode child : node.getParentNode().getChildren()) {
            if (child == node) {
                return i;
            }
            i++;
        }

        return -1;
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getByXPath() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <title>my title</title>\n"
            + "  </head>"
            + "  <body>\n"
            + "    <div id='d1'>\n"
            + "      <ul>\n"
            + "        <li>foo 1</li>\n"
            + "        <li>foo 2</li>\n"
            + "      </ul>\n"
            + "    </div>\n"
            + "    <div><span>bla</span></div>\n"
            + "</body>\n"
            + "</html>";
        final HtmlPage page = loadPage(htmlContent);

        final List<?> results = page.getByXPath("//title");
        assertEquals(1, results.size());
        final HtmlTitle title = (HtmlTitle) results.get(0);
        assertEquals("my title", title.asNormalizedText());

        final HtmlHead head = (HtmlHead) title.getParentNode();
        assertEquals(results, head.getByXPath("//title"));
        assertEquals(results, head.getByXPath("./title"));
        assertTrue(head.getByXPath("/title").isEmpty());
        assertEquals(results, head.getByXPath("title"));

        final HtmlElement div = page.getFirstByXPath("//div");
        assertSame(div, page.getHtmlElementById("d1"));
        final List<?> lis = div.getByXPath("ul/li");
        assertEquals(2, lis.size());
        assertEquals(lis, page.getByXPath("//ul/li"));

        assertEquals(2, div.<Number>getFirstByXPath("count(//li)").intValue());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getByXPathSelectedNode() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <title>my title</title>\n"
            + "  </head>"
            + "  <body>\n"
            + "    <h1 id='outer_h1'>HtmlUnit</h1>\n"
            + "    <div id='d1'>\n"
            + "      <h1 id='h1'>HtmlUnit</h1>\n"
            + "    </div>\n"
            + "</body>\n"
            + "</html>";
        final HtmlPage page = loadPage(htmlContent);

        final HtmlDivision divNode = (HtmlDivision) page.getElementById("d1");

        assertEquals(page.getElementById("h1"), divNode.getByXPath(".//h1").get(0));
        assertEquals(page.getElementById("outer_h1"), divNode.getByXPath("//h1").get(0));
    }

    /**
     * Regression test for bug #1149: xmlns value has to be trimmed.
     * @throws Exception if the test fails
     */
    @Test
    public void getByXPath_trim_namespace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html xmlns=' http://www.w3.org/1999/xhtml'>\n"
            + "<body>\n"
            + "<div><span>bla</span></div>\n"
            + "</body></html>";
        final HtmlPage page = loadPage(html);

        final List<?> results = page.getByXPath("//div");
        assertEquals(1, results.size());
    }

    /**
     * Make sure display: none has no effect for xpath expressions.
     * @throws Exception if the test fails
     */
    @Test
    public void getFirstByXPathDisplayNone() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <title>my title</title>\n"
            + "  </head>"
            + "  <body>\n"
            + "    <div id='d1'><span style='display: none;'>bla</span></div>\n"
            + "</body>\n"
            + "</html>";
        final HtmlPage page = loadPage(htmlContent);

        HtmlElement span = page.getFirstByXPath("//div/span");
        assertEquals("<span style=\"display: none;\">bla</span>", span.asXml());
        assertFalse(span.isDisplayed());

        span = page.getFirstByXPath("//span[text()=\"bla\"]");
        assertEquals("<span style=\"display: none;\">bla</span>", span.asXml());
        assertFalse(span.isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getFirstByXPath() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>my title</title></head><body>\n"
            + "<div id='d1'><ul><li>foo 1</li><li>foo 2</li></ul></div>\n"
            + "<div><span>bla</span></div>\n"
            + "</body></html>";
        final HtmlPage page = loadPage(htmlContent);

        final HtmlTitle title = page.getFirstByXPath("//title");
        assertEquals("my title", title.asNormalizedText());

        final HtmlHead head = (HtmlHead) title.getParentNode();
        assertSame(title, head.getFirstByXPath("//title"));
        assertSame(title, head.getFirstByXPath("./title"));
        assertNull(head.getFirstByXPath("/title"));
        assertSame(title, head.getFirstByXPath("title"));

        final HtmlElement div = page.getFirstByXPath("//div");
        assertSame(div, page.getHtmlElementById("d1"));
        final HtmlListItem listItem = div.getFirstByXPath("ul/li");
        assertSame(listItem, page.getFirstByXPath("//ul/li"));

        assertEquals(2, ((Number) div.getFirstByXPath("count(//li)")).intValue());
    }

    /**
     * Verifies that {@link DomNode#getHtmlElementDescendants()} returns descendant elements in the correct order.
     * @throws Exception if an error occurs
     */
    @Test
    public void getHtmlElementDescendantsOrder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body id='0'>\n"
            + "<span id='I'><span id='I.1'><span id='I.1.a'/><span id='I.1.b'/><span id='I.1.c'/></span>\n"
            + "<span id='I.2'><span id='I.2.a'/></span></span>\n"
            + "<span id='II'/>\n"
            + "<span id='III'><span id='III.1'><span id='III.1.a'/></span></span>\n"
            + "</body></html>";
        final HtmlPage page = loadPage(html);
        final DescendantHtmlElementsIterator iterator = (DescendantHtmlElementsIterator)
            page.getDocumentElement().getHtmlElementDescendants().iterator();
        assertEquals("", iterator.nextNode().getId());
        assertEquals("0", iterator.nextNode().getId());
        assertEquals("I", iterator.nextNode().getId());
        assertEquals("I.1", iterator.nextNode().getId());
        assertEquals("I.1.a", iterator.nextNode().getId());
        assertEquals("I.1.b", iterator.nextNode().getId());
        assertEquals("I.1.c", iterator.nextNode().getId());
        assertEquals("I.2", iterator.nextNode().getId());
        assertEquals("I.2.a", iterator.nextNode().getId());
        assertEquals("II", iterator.nextNode().getId());
        assertEquals("III", iterator.nextNode().getId());
        assertEquals("III.1", iterator.nextNode().getId());
        assertEquals("III.1.a", iterator.nextNode().getId());
        assertFalse(iterator.hasNext());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void getDescendants_remove() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body id='body'>\n"
            + "<div id='a'>a<div id='b'>b</div>a<div id='c'>c</div>a</div><div id='d'>d</div>\n"
            + "</body></html>";
        final HtmlPage page = loadPage(html);
        assertEquals("abacad", page.asNormalizedText().replaceAll("\\s", ""));
        final DescendantHtmlElementsIterator iterator = (DescendantHtmlElementsIterator)
            page.getDocumentElement().getHtmlElementDescendants().iterator();
        assertEquals("", iterator.nextNode().getId());
        assertEquals("body", iterator.nextNode().getId());
        assertEquals("a", iterator.nextNode().getId());
        iterator.remove();
        assertEquals("d", iterator.nextNode().getId());
        assertFalse(iterator.hasNext());
        assertEquals("d", page.asNormalizedText().replaceAll("\\s", ""));
    }

    static class DomChangeListenerTestImpl implements DomChangeListener {
        private final List<String> collectedValues_ = new ArrayList<>();
        @Override
        public void nodeAdded(final DomChangeEvent event) {
            collectedValues_.add("nodeAdded: " + event.getParentNode().getNodeName() + ','
                    + event.getChangedNode().getNodeName());
        }
        @Override
        public void nodeDeleted(final DomChangeEvent event) {
            collectedValues_.add("nodeDeleted: " + event.getParentNode().getNodeName() + ','
                    + event.getChangedNode().getNodeName());
        }
        List<String> getCollectedValues() {
            return collectedValues_;
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void domChangeListenerTestImpl_insertBefore() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title>\n"
            + "<script>\n"
            + "  function clickMe() {\n"
            + "    var p1 = document.getElementById('p1');\n"
            + "    var div = document.createElement('DIV');\n"
            + "    p1.insertBefore(div, null);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<p id='p1' title='myTitle'></p>\n"
            + "<input id='myButton' type='button' onclick='clickMe()'>\n"
            + "</body></html>";

        final String[] expectedValues = {"nodeAdded: p,div", "nodeAdded: p,div"};
        final HtmlPage page = loadPage(htmlContent);

        final HtmlElement p1 = page.getHtmlElementById("p1");
        final DomChangeListenerTestImpl listenerImpl = new DomChangeListenerTestImpl();
        p1.addDomChangeListener(listenerImpl);
        page.addDomChangeListener(listenerImpl);
        final HtmlButtonInput myButton = page.getHtmlElementById("myButton");

        myButton.click();
        assertEquals(expectedValues, listenerImpl.getCollectedValues());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void domChangeListenerTestImpl_appendChild() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title>\n"
            + "<script>\n"
            + "  function clickMe() {\n"
            + "    var p1 = document.getElementById('p1');\n"
            + "    var div = document.createElement('DIV');\n"
            + "    p1.appendChild(div);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<p id='p1' title='myTitle'></p>\n"
            + "<input id='myButton' type='button' onclick='clickMe()'>\n"
            + "</body></html>";

        final String[] expectedValues = {"nodeAdded: p,div", "nodeAdded: p,div"};
        final HtmlPage page = loadPage(htmlContent);
        final HtmlElement p1 = page.getHtmlElementById("p1");
        final DomChangeListenerTestImpl listenerImpl = new DomChangeListenerTestImpl();
        p1.addDomChangeListener(listenerImpl);
        page.addDomChangeListener(listenerImpl);
        final HtmlButtonInput myButton = page.getHtmlElementById("myButton");

        myButton.click();
        assertEquals(expectedValues, listenerImpl.getCollectedValues());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"nodeDeleted: div,p", "nodeDeleted: div,p"})
    public void domChangeListenerTestImpl_removeChild() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title>\n"
            + "<script>\n"
            + "  function clickMe() {\n"
            + "    var p1 = document.getElementById('p1');\n"
            + "    var div = document.getElementById('myDiv');\n"
            + "    div.removeChild(p1);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<div id='myDiv'><p id='p1' title='myTitle'></p></div>\n"
            + "<input id='myButton' type='button' onclick='clickMe()'>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(htmlContent);
        final HtmlElement p1 = page.getHtmlElementById("p1");
        final DomChangeListenerTestImpl listenerImpl = new DomChangeListenerTestImpl();
        p1.addDomChangeListener(listenerImpl);
        page.addDomChangeListener(listenerImpl);
        final HtmlButtonInput myButton = page.getHtmlElementById("myButton");

        myButton.click();
        assertEquals(getExpectedAlerts(), listenerImpl.getCollectedValues());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void domChangeListenerRegisterNewListener() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title>\n"
            + "<script>\n"
            + "  function clickMe() {\n"
            + "    var p1 = document.getElementById('p1');\n"
            + "    var div = document.createElement('DIV');\n"
            + "    p1.appendChild(div);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<p id='p1' title='myTitle'></p>\n"
            + "<input id='myButton' type='button' onclick='clickMe()'>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(htmlContent);

        final List<String> l = new ArrayList<>();
        final DomChangeListener listener2 = new DomChangeListenerTestImpl() {
            @Override
            public void nodeAdded(final DomChangeEvent event) {
                l.add("in listener 2");
            }
        };
        final DomChangeListener listener1 = new DomChangeListenerTestImpl() {
            @Override
            public void nodeAdded(final DomChangeEvent event) {
                l.add("in listener 1");
                page.addDomChangeListener(listener2);
            }
        };

        page.addDomChangeListener(listener1);

        final HtmlButtonInput myButton = page.getHtmlElementById("myButton");
        myButton.click();

        final String[] expectedValues = {"in listener 1"};
        assertEquals(expectedValues, l);
        l.clear();

        myButton.click();
        final String[] expectedValues2 = {"in listener 1", "in listener 2"};
        assertEquals(expectedValues2, l);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getByXPath_XML() throws Exception {
        final String xml
            = "<books>\n"
            + "  <book>\n"
            + "    <title>Immortality</title>\n"
            + "    <author>John Smith</author>\n"
            + "  </book>\n"
            + "</books>";

        getMockWebConnection().setResponse(URL_FIRST, xml, MimeType.TEXT_XML);
        final WebClient client = getWebClientWithMockWebConnection();
        final XmlPage page = client.getPage(URL_FIRST);

        final List<?> results = page.getByXPath("//title");
        assertEquals(1, results.size());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getCanonicalXPath() throws Exception {
        final String content = DOCTYPE_HTML + "<html><head></head><body><div id='div1'/><div id='div2'/></body></html>";
        final HtmlPage page = loadPage(content);
        for (final HtmlElement element : page.getHtmlElementDescendants()) {
            final List<?> foundElements = page.getByXPath(element.getCanonicalXPath());
            assertEquals(1, foundElements.size());
            assertSame(element, foundElements.get(0));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getChildNodes_remove() throws Exception {
        final String content = DOCTYPE_HTML + "<html><body id='b'><div id='d1'></div><div id='d2'></div></body></html>";
        final HtmlPage page = loadPage(content);
        final DomNodeList<DomNode> children = page.getElementById("b").getChildNodes();
        assertEquals(2, children.getLength());
        page.getElementById("d1").remove();
        assertEquals(1, children.getLength());
        page.getElementById("d2").remove();
        assertEquals(0, children.getLength());
        assertNull(children.get(0));
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void serialization() throws Exception {
        final String html = DOCTYPE_HTML + "<html><head></head><body></body></html>";
        final DomChangeListenerTestImpl listener = new DomChangeListenerTestImpl();
        HtmlPage page = loadPage(html);
        page.addDomChangeListener(listener);
        page = clone(page);
        page.removeDomChangeListener(listener);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isDisplayed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "#d2 { display: none; }\n"
            + "#d3 { visibility: hidden; }\n"
            + "#d4 { display: block !important; }\n"
            + "</style>\n"
            + "<div id='d1'>hello</div>\n"
            + "<div id='d2'>world</div>\n"
            + "<div id='d3'>again</div>\n"
            + "<div id='d4' style='display: none' >important</div>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        assertTrue(page.getElementById("d1").isDisplayed());
        assertFalse(page.getElementById("d2").isDisplayed());
        assertFalse(page.getElementById("d3").isDisplayed());
        assertTrue(page.getElementById("d4").isDisplayed());

        getWebClient().getOptions().setCssEnabled(false);
        assertTrue(page.getElementById("d1").isDisplayed());
        assertTrue(page.getElementById("d2").isDisplayed());
        assertTrue(page.getElementById("d3").isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isDisplayedMouseOver() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "#d2:hover { display: none; }\n"
            + "#d3:hover { visibility: hidden; }\n"
            + "</style>\n"
            + "<div id='d1'>hello</div>\n"
            + "<div id='d2'>world</div>\n"
            + "<div id='d3'>again</div>\n"
            + "<div id='d4' style='display: none' >important</div>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        assertTrue(page.getElementById("d1").isDisplayed());

        HtmlElement elem = page.getHtmlElementById("d2");
        assertTrue(elem.isDisplayed());
        elem.mouseOver();
        assertFalse(elem.isDisplayed());
        elem.mouseOut();
        assertTrue(elem.isDisplayed());

        elem = page.getHtmlElementById("d3");
        assertTrue(elem.isDisplayed());
        elem.mouseOver();
        assertFalse(elem.isDisplayed());
        elem.mouseOut();
        assertTrue(elem.isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isDisplayedMouseOverParent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "#d1:hover { display: none; }\n"
            + "#d2:hover { visibility: hidden; }\n"
            + "</style>\n"
            + "<div id='d1'><div id='d1-1'>hello</div></div>\n"
            + "<div id='d2'><div id='d2-1'>world</div></div>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        HtmlElement elem = page.getHtmlElementById("d1");
        assertTrue(elem.isDisplayed());
        page.getHtmlElementById("d1-1").mouseOver();
        assertFalse(elem.isDisplayed());
        page.getHtmlElementById("d1-1").mouseOut();
        assertTrue(elem.isDisplayed());

        elem = page.getHtmlElementById("d2");
        assertTrue(elem.isDisplayed());
        page.getHtmlElementById("d2-1").mouseOver();
        assertFalse(elem.isDisplayed());
        page.getHtmlElementById("d2-1").mouseOut();
        assertTrue(elem.isDisplayed());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isDisplayedMousePath() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "#d1:hover #d2 { display: none; }\n"
            + "</style>\n"
            + "<div id='d1'>hello<div id='d2'>world</div></div>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        final HtmlElement elem1 = page.getHtmlElementById("d1");
        final HtmlElement elem2 = page.getHtmlElementById("d2");

        assertTrue(elem1.isDisplayed());
        assertTrue(elem2.isDisplayed());

        elem1.mouseOver();
        assertTrue(elem1.isDisplayed());
        assertFalse(elem2.isDisplayed());

        elem1.mouseOut();
        assertTrue(elem1.isDisplayed());
        assertTrue(elem2.isDisplayed());
    }

    @Test
    public void closest_onTextNode_returnsAncestorElement() throws Exception {
        final String html = "<html><body><div id='outer'><p id='target'>some text</p></div></body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlParagraph p = page.getHtmlElementById("target");
        final DomText text = (DomText) p.getFirstChild();

        final DomElement closest = text.closest("div");
        assertEquals("outer", closest.getId());
    }

    @Test
    public void closest_onTextNode_matchesImmediateParent() throws Exception {
        final String html = "<html><body><p id='target'>some text</p></body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlParagraph p = page.getHtmlElementById("target");
        final DomText text = (DomText) p.getFirstChild();

        final DomElement closest = text.closest("p");
        assertEquals("target", closest.getId());
    }

    @Test
    public void closest_onTextNode_noMatchingAncestor_returnsNull() throws Exception {
        final String html = "<html><body><div><p id='target'>some text</p></div></body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlParagraph p = page.getHtmlElementById("target");
        final DomText text = (DomText) p.getFirstChild();

        assertNull(text.closest("section"));
    }

    @Test
    public void closest_onCommentNode_returnsAncestorElement() throws Exception {
        final String html = "<html><body><div id='outer'><!-- a comment --></div></body></html>";
        final HtmlPage page = loadPage(html);
        final DomComment comment = (DomComment) page.getHtmlElementById("outer").getFirstChild();

        assertEquals("outer", comment.closest("div").getId());
    }

    @Test
    public void normalize_mergesTextNodesNestedTwoLevelsDeep() throws Exception {
        final String html = "<html><body><div id='outer'><p id='inner'></p></div></body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlParagraph p = page.getHtmlElementById("inner");

        p.appendChild(new DomText(page, "Hello "));
        p.appendChild(new DomText(page, "World"));
        p.appendChild(new DomText(page, "!"));
        assertEquals(3, p.getChildNodes().getLength());

        // normalize from two levels up, not directly on the parent of the text nodes
        final HtmlDivision outer = page.getHtmlElementById("outer");
        outer.normalize();

        assertEquals(1, p.getChildNodes().getLength());
        assertEquals("Hello World!", p.getFirstChild().getTextContent());
    }

    @Test
    public void normalize_directChildrenStillMerged_regression() throws Exception {
        final String html = "<html><body><div id='outer'></div></body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlDivision outer = page.getHtmlElementById("outer");

        outer.appendChild(new DomText(page, "a"));
        outer.appendChild(new DomText(page, "b"));

        outer.normalize();

        assertEquals(1, outer.getChildNodes().getLength());
        assertEquals("ab", outer.getFirstChild().getTextContent());
    }

    /**
     * The one argument versions of querySelector/querySelectorAll use the node itself
     * as scope (like element.querySelector() in the browsers).
     * @throws Exception if the test fails
     */
    @Test
    public void querySelectorScope() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d1'><p id='p1'>a</p><div id='d2'><p id='p2'>b</p></div></div>\n"
            + "</body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlDivision d1 = page.getHtmlElementById("d1");
        final HtmlDivision d2 = page.getHtmlElementById("d2");

        // without :scope nothing has changed
        assertEquals(2, d1.querySelectorAll("p").size());
        assertEquals("p2", d2.<HtmlParagraph>querySelector("p").getId());

        // :scope is the node itself
        final DomNodeList<DomNode> children = d1.querySelectorAll(":scope > p");
        assertEquals(1, children.size());
        assertEquals("p1", ((HtmlParagraph) children.get(0)).getId());
        assertEquals("p2", d1.<HtmlParagraph>querySelector(":scope > div > p").getId());
        assertNull(d2.querySelector(":scope > div"));

        // only the descendants are checked, not the node itself
        assertNull(d1.querySelector(":scope"));

        // for the page the document element is the scope (like document.querySelector())
        assertEquals(1, page.querySelectorAll(":scope > body").size());
        assertNull(page.querySelector(":scope > div"));
    }

    /**
     * For the page, the document element is the scope if no scope is given
     * (like document.querySelector() in the browsers, see CSSSelectorTest.scopeDocumentQuery()).
     * @throws Exception if the test fails
     */
    @Test
    public void querySelectorScopePage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>t</title></head><body>\n"
            + "<div id='d1'><p id='p1'>a</p></div>\n"
            + "</body></html>";
        final HtmlPage page = loadPage(html);
        final DomElement htmlElement = page.getDocumentElement();

        assertSame(htmlElement, page.querySelector(":scope"));
        final DomNodeList<DomNode> scopes = page.querySelectorAll(":scope");
        assertEquals(1, scopes.size());
        assertSame(htmlElement, scopes.get(0));

        assertEquals(page.querySelectorAll("*").size() - 1, page.querySelectorAll(":not(:scope)").size());
        assertEquals(0, page.querySelectorAll("html:not(:scope)").size());

        assertSame(page.getBody(), page.querySelector(":scope > body"));
        assertEquals("p1", page.<HtmlParagraph>querySelector(":scope p").getId());
        assertNull(page.querySelector(":scope > div"));

        // the same as document.querySelector() / document.querySelectorAll()
        for (final String selector : new String[] {":scope", ":scope > body", ":scope p", ":not(:scope)"}) {
            assertEquals(page.querySelectorAll(selector).size(),
                    ((Number) page.executeJavaScript("document.querySelectorAll('" + selector + "').length")
                            .getJavaScriptResult()).intValue());
            assertSame(page.<DomNode>querySelector(selector),
                    ((HtmlUnitScriptable) page.executeJavaScript("document.querySelector('" + selector + "')")
                            .getJavaScriptResult()).getDomNodeOrDie());
        }

        // an explicit scope overrides the default
        final HtmlDivision d1 = page.getHtmlElementById("d1");
        assertEquals("p1", page.<HtmlParagraph>querySelector(":scope > p", d1).getId());
        assertNull(page.querySelector(":scope > body", d1));
    }

    /**
     * For an XmlPage, the document element is the scope if no scope is given.
     * @throws Exception if the test fails
     */
    @Test
    public void querySelectorScopeXmlPage() throws Exception {
        final String xml = "<root><a id='a1'/><b><a id='a2'/></b></root>";
        getMockWebConnection().setResponse(URL_FIRST, xml, MimeType.TEXT_XML);
        final WebClient client = getWebClientWithMockWebConnection();
        final XmlPage page = client.getPage(URL_FIRST);
        final DomElement root = page.getDocumentElement();

        assertSame(root, page.querySelector(":scope"));
        assertEquals(1, page.querySelectorAll(":scope > a").size());
        assertEquals(2, page.querySelectorAll(":scope a").size());

        // and for an element of the XmlPage the element itself
        final DomElement b = (DomElement) page.querySelector("b");
        assertEquals(1, b.querySelectorAll(":scope > a").size());
        assertNull(b.querySelector(":scope > b"));
    }

    private XmlPage loadXmlPage(final String xml) throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, xml, MimeType.TEXT_XML);
        return getWebClientWithMockWebConnection().getPage(URL_SECOND);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void lookupNamespace() throws Exception {
        final XmlPage page = loadXmlPage("<root xmlns='urn:default' xmlns:a='urn:a'>"
                + "<a:child xmlns:b='urn:b' a:k='v'>text"
                + "<none xmlns=''/>"
                + "<inner xmlns:a='urn:other'/></a:child></root>");
        final DomElement root = page.getDocumentElement();
        final DomElement child = root.getFirstElementChild();
        final DomElement none = child.getFirstElementChild();
        final DomElement inner = none.getNextElementSibling();

        assertEquals("urn:default", root.lookupNamespaceURI(null));
        assertEquals("urn:default", root.lookupNamespaceURI(""));
        assertEquals("urn:a", root.lookupNamespaceURI("a"));
        assertNull(root.lookupNamespaceURI("b"));
        assertEquals("http://www.w3.org/XML/1998/namespace", root.lookupNamespaceURI("xml"));
        assertEquals("http://www.w3.org/2000/xmlns/", root.lookupNamespaceURI("xmlns"));

        assertEquals("urn:default", child.lookupNamespaceURI(null));
        assertEquals("urn:a", child.lookupNamespaceURI("a"));
        assertEquals("urn:b", child.lookupNamespaceURI("b"));
        assertNull(none.lookupNamespaceURI(null));
        assertEquals("urn:other", inner.lookupNamespaceURI("a"));

        assertNull(root.lookupPrefix("urn:default"));
        assertEquals("a", root.lookupPrefix("urn:a"));
        assertNull(root.lookupPrefix("urn:b"));
        assertNull(root.lookupPrefix(null));
        assertNull(root.lookupPrefix(""));
        assertEquals("a", child.lookupPrefix("urn:a"));
        assertEquals("b", child.lookupPrefix("urn:b"));
        assertEquals("a", inner.lookupPrefix("urn:other"));

        assertTrue(root.isDefaultNamespace("urn:default"));
        assertFalse(root.isDefaultNamespace("urn:a"));
        assertFalse(root.isDefaultNamespace(null));
        assertTrue(none.isDefaultNamespace(null));
        assertTrue(none.isDefaultNamespace(""));
        assertFalse(none.isDefaultNamespace("urn:default"));

        // other node types
        final DomNode text = child.getFirstChild();
        assertEquals("b", text.lookupPrefix("urn:b"));
        assertEquals("urn:b", text.lookupNamespaceURI("b"));
        final DomNode attribute = child.getAttributeNode("a:k");
        assertEquals("b", attribute.lookupPrefix("urn:b"));
        assertEquals("a", page.lookupPrefix("urn:a"));
        assertTrue(page.isDefaultNamespace("urn:default"));

        final DomNode detached = new DomText(page, "x");
        assertNull(detached.lookupPrefix("urn:a"));
        assertNull(detached.lookupNamespaceURI("a"));
        assertTrue(detached.isDefaultNamespace(null));
        assertNull(page.createDocumentFragment().lookupNamespaceURI("xml"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void lookupNamespaceHtml() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML
                + "<html xmlns:x='urn:x'><body><p id='tester'>text</p></body></html>");
        final DomElement p = page.getElementById("tester");

        assertEquals(Html.XHTML_NAMESPACE, p.lookupNamespaceURI(null));
        assertTrue(p.isDefaultNamespace(Html.XHTML_NAMESPACE));
        assertNull(p.lookupPrefix(Html.XHTML_NAMESPACE));

        // only a plain attribute
        assertNull(p.lookupNamespaceURI("x"));
        assertNull(p.lookupPrefix("urn:x"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isEqualNode() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body>"
                + "<p id='a'>text<b class='c' title='t'>b</b><!-- x --></p>"
                + "<p id='a'>text<b title='t' class='c'>b</b><!-- x --></p>"
                + "<p id='a'>text<b title='t' class='other'>b</b><!-- x --></p>"
                + "<p id='a'>text<b title='t' class='c'>b</b><!-- y --></p>"
                + "<p id='a'>text<b title='t' class='c'>b</b></p>"
                + "<p id='a'>text<b title='t'>b</b><!-- x --></p>"
                + "<div id='a'>text<b title='t' class='c'>b</b><!-- x --></div>"
                + "</body></html>");
        final DomNodeList<DomNode> nodes = page.getBody().getChildNodes();

        final DomNode first = nodes.get(0);
        assertTrue(first.isEqualNode(first));
        assertTrue(first.isEqualNode(nodes.get(1)));
        assertTrue(nodes.get(1).isEqualNode(first));
        assertTrue(first.isEqualNode(first.cloneNode(true)));
        for (int i = 2; i < nodes.size(); i++) {
            assertFalse(first.isEqualNode(nodes.get(i)));
            assertFalse(nodes.get(i).isEqualNode(first));
        }
        assertFalse(first.isEqualNode(first.cloneNode(false)));
        assertFalse(first.isEqualNode(null));

        assertTrue(new DomText(page, "a").isEqualNode(new DomText(page, "a")));
        assertFalse(new DomText(page, "a").isEqualNode(new DomText(page, "b")));
        assertFalse(new DomText(page, "a").isEqualNode(new DomComment(page, "a")));
        assertFalse(new DomText(page, "a").isEqualNode(new DomCDataSection(page, "a")));
        assertTrue(page.createProcessingInstruction("t", "d").isEqualNode(page.createProcessingInstruction("t", "d")));
        assertFalse(page.createProcessingInstruction("t", "d").isEqualNode(page.createProcessingInstruction("t", "e")));

        assertTrue(new DomDocumentType(page, "n", "p", "s").isEqualNode(new DomDocumentType(page, "n", "p", "s")));
        assertFalse(new DomDocumentType(page, "n", "p", "s").isEqualNode(new DomDocumentType(page, "x", "p", "s")));
        assertFalse(new DomDocumentType(page, "n", "p", "s").isEqualNode(new DomDocumentType(page, "n", "x", "s")));
        assertFalse(new DomDocumentType(page, "n", "p", "s").isEqualNode(new DomDocumentType(page, "n", "p", "x")));

        assertTrue(new DomAttr(page, null, "a", "1", true).isEqualNode(new DomAttr(page, null, "a", "1", false)));
        assertFalse(new DomAttr(page, null, "a", "1", true).isEqualNode(new DomAttr(page, null, "a", "2", true)));
        assertFalse(new DomAttr(page, null, "a", "1", true).isEqualNode(new DomAttr(page, "urn:x", "a", "1", true)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void isEqualNodeNamespaces() throws Exception {
        final XmlPage page = loadXmlPage("<r xmlns:p='urn:1' xmlns:q='urn:1' xmlns:o='urn:2'>"
                + "<p:e/><p:e/><q:e/><o:e/><e/></r>");
        final DomNodeList<DomNode> nodes = page.getDocumentElement().getChildNodes();
        assertTrue(nodes.get(0).isEqualNode(nodes.get(1)));
        for (int i = 2; i < nodes.size(); i++) {
            assertFalse(nodes.get(0).isEqualNode(nodes.get(i)));
        }

        // a different dom implementation
        assertTrue(page.getDocumentElement().isEqualNode(page.getXmlDocument().getDocumentElement()));
        assertFalse(nodes.get(0).isEqualNode(page.getXmlDocument().getDocumentElement()));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getSchemaTypeInfo() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body id='tag'>text</body></html>");

        final TypeInfo elementInfo = page.getBody().getSchemaTypeInfo();
        assertNull(elementInfo.getTypeName());
        assertNull(elementInfo.getTypeNamespace());
        assertFalse(elementInfo.isDerivedFrom("http://www.w3.org/2001/XMLSchema", "string",
                                                TypeInfo.DERIVATION_EXTENSION));

        final TypeInfo attributeInfo = page.getBody().getAttributeNode("id").getSchemaTypeInfo();
        assertNull(attributeInfo.getTypeName());
        assertNull(attributeInfo.getTypeNamespace());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void removeAttributeNode() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body><p id='a' title='t'>x</p><p id='b'>y</p></body></html>");
        final DomElement a = page.getElementById("a");
        final DomElement b = page.getElementById("b");

        final DomAttr title = a.getAttributeNode("title");
        assertSame(a, title.getOwnerElement());
        assertSame(title, a.removeAttributeNode(title));
        assertFalse(a.hasAttribute("title"));
        assertNull(title.getOwnerElement());
        assertEquals("t", title.getValue());

        assertDOMException(DOMException.NOT_FOUND_ERR, () -> a.removeAttributeNode(title));
        assertDOMException(DOMException.NOT_FOUND_ERR, () -> a.removeAttributeNode(b.getAttributeNode("id")));
        assertDOMException(DOMException.NOT_FOUND_ERR, () -> a.removeAttributeNode(null));

        a.removeAttributeNode(a.getAttributeNode("id"));
        assertNull(page.getElementById("a"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void setAttributeNodeNS() throws Exception {
        final XmlPage page = loadXmlPage("<r xmlns:p='urn:1' p:k='v'><e/></r>");
        final DomElement root = page.getDocumentElement();
        final DomAttr original = root.getAttributeNode("p:k");

        final DomAttr samePrefix = new DomAttr(page, "urn:1", "p:k", "new", true);
        assertSame(original, root.setAttributeNodeNS(samePrefix));
        assertSame(root, samePrefix.getOwnerElement());
        assertNull(original.getOwnerElement());
        assertEquals("new", root.getAttributeNS("urn:1", "k"));
        assertEquals(2, root.getAttributes().getLength());

        // already there
        assertSame(samePrefix, root.setAttributeNodeNS(samePrefix));

        final DomAttr otherPrefix = new DomAttr(page, "urn:1", "q:k", "other", true);
        assertSame(samePrefix, root.setAttributeNodeNS(otherPrefix));
        assertEquals(2, root.getAttributes().getLength());
        assertFalse(root.hasAttribute("p:k"));
        assertEquals("other", root.getAttribute("q:k"));
        assertEquals("other", root.getAttributeNS("urn:1", "k"));

        // same local name but a different namespace
        assertNull(root.setAttributeNodeNS(new DomAttr(page, "urn:2", "o:k", "2", true)));
        assertNull(root.setAttributeNodeNS(new DomAttr(page, null, "k", "3", true)));
        assertEquals(4, root.getAttributes().getLength());

        final DomElement child = root.getFirstElementChild();
        assertDOMException(DOMException.INUSE_ATTRIBUTE_ERR, () -> child.setAttributeNodeNS(otherPrefix));

        final HtmlPage html = loadPage(DOCTYPE_HTML + "<html><body id='tag'></body></html>");
        assertDOMException(DOMException.WRONG_DOCUMENT_ERR,
                () -> child.setAttributeNodeNS(new DomAttr(html, null, "k", "v", true)));
        assertDOMException(DOMException.WRONG_DOCUMENT_ERR, () -> child.setAttributeNodeNS(null));

        final DomAttr id = html.createAttribute("id");
        id.setValue("other");
        html.getBody().setAttributeNodeNS(id);
        assertSame(html.getBody(), html.getElementById("other"));
        assertNull(html.getElementById("tag"));
    }

    private static void assertDOMException(final short code, final Executable executable) {
        assertEquals(code, assertThrows(DOMException.class, executable).code);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void cloneNodeAttributes() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body><p id='a' title='t'>x</p></body></html>");
        final DomElement p = page.getElementById("a");
        final DomElement clone = (DomElement) p.cloneNode(true);

        assertEquals("t", clone.getAttribute("title"));
        assertNotSame(p.getAttributeNode("title"), clone.getAttributeNode("title"));
        assertSame(p, p.getAttributeNode("title").getOwnerElement());
        assertSame(clone, clone.getAttributeNode("title").getOwnerElement());

        clone.getAttributeNode("title").setValue("changed");
        assertEquals("t", p.getAttribute("title"));
        assertEquals("changed", clone.getAttribute("title"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getElementsByTagNameNS() throws Exception {
        final XmlPage page = loadXmlPage("<r xmlns:a='urn:a' xmlns:b='urn:b'>"
                + "<a:e id='1'><a:e id='2'/><b:e id='3'/><a:f id='4'/></a:e><e id='5'/><a:E id='6'/></r>");
        final DomElement root = page.getDocumentElement();
        final DomElement first = root.getFirstElementChild();

        assertIds("1,2", root.getElementsByTagNameNS("urn:a", "e"));
        assertIds("3", root.getElementsByTagNameNS("urn:b", "e"));
        assertIds("1,2,3,5", root.getElementsByTagNameNS("*", "e"));
        assertIds("1,2,4,6", root.getElementsByTagNameNS("urn:a", "*"));
        assertIds("1,2,3,4,5,6", root.getElementsByTagNameNS("*", "*"));
        assertIds("5", root.getElementsByTagNameNS(null, "e"));
        assertIds("5", root.getElementsByTagNameNS("", "e"));
        assertIds("", root.getElementsByTagNameNS("urn:x", "e"));
        assertIds("2", first.getElementsByTagNameNS("urn:a", "e"));

        assertIds("1,2", page.getElementsByTagNameNS("urn:a", "e"));
        assertIds("4", page.getElementsByTagNameNS("urn:a", "f"));
        assertIds("5", page.getElementsByTagNameNS(null, "e"));

        // live
        final DomNodeList<DomElement> live = first.getElementsByTagNameNS("urn:a", "e");
        final DomElement added = page.createElementNS("urn:a", "a:e");
        added.setAttribute("id", "7");
        first.appendChild(added);
        assertIds("2,7", live);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getElementsByTagNameNSHtml() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body>"
                + "<div id='1'><a id='2'></a><svg id='3'><a id='4'></a></svg></div></body></html>");
        final DomElement div = page.getElementById("1");

        assertIds("2", div.getElementsByTagNameNS(Html.XHTML_NAMESPACE, "a"));
        assertIds("4", div.getElementsByTagNameNS(Html.SVG_NAMESPACE, "a"));
        assertIds("2,4", div.getElementsByTagNameNS("*", "a"));
        assertIds("2", page.getElementsByTagNameNS(Html.XHTML_NAMESPACE, "a"));
        assertIds("1", page.getElementsByTagNameNS(Html.XHTML_NAMESPACE, "div"));
    }

    private static void assertIds(final String expected, final DomNodeList<DomElement> elements) {
        assertEquals(expected, elements.stream().map(DomElement::getId).collect(Collectors.joining(",")));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getElementByIdXml() throws Exception {
        final XmlPage page = loadXmlPage("<r xmlns:p='urn:1'><e id='1' key='k1'/><e id='2' key='k2'/>"
                + "<e id='2' key='k3'/><e id='' p:id='p'/></r>");
        final DomElement first = page.getDocumentElement().getFirstElementChild();
        final DomElement second = first.getNextElementSibling();

        assertSame(first, page.getElementById("1"));
        assertSame(second, page.getElementById("2"));
        assertNull(page.getElementById("k1"));
        assertNull(page.getElementById("p"));
        assertNull(page.getElementById(""));
        assertNull(page.getElementById(null));

        first.remove();
        assertNull(page.getElementById("1"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void setIdAttribute() throws Exception {
        final XmlPage page = loadXmlPage("<r xmlns:p='urn:1'><e id='1' key='k1' p:key='pk1'/><e id='2' key='k2'/></r>");
        setIdAttribute(page, page.getElementById("1"), page.getElementById("2"));

        final DomElement first = page.getElementById("1");
        first.setIdAttributeNS("urn:1", "key", true);
        assertTrue(first.getAttributeNode("p:key").isId());
        assertSame(first, page.getElementById("pk1"));
        assertDOMException(DOMException.NOT_FOUND_ERR, () -> first.setIdAttributeNS("urn:2", "key", true));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void setIdAttributeHtml() throws Exception {
        final HtmlPage page = loadPage(DOCTYPE_HTML + "<html><body><p id='1' key='k1'>a</p>"
                + "<p id='2' key='k2'>b</p></body></html>");
        setIdAttribute(page, page.getElementById("1"), page.getElementById("2"));
    }

    private void setIdAttribute(final SgmlPage page, final DomElement first, final DomElement second) {
        assertFalse(first.getAttributeNode("key").isId());
        assertTrue(first.getAttributeNode("id").isId());

        first.setIdAttribute("key", true);
        assertTrue(first.getAttributeNode("key").isId());
        assertSame(first, page.getElementById("k1"));
        assertSame(first, page.getElementById("1"));
        assertNull(page.getElementById("k2"));

        second.setIdAttributeNode(second.getAttributeNode("key"), true);
        assertSame(second, page.getElementById("k2"));

        // still an id with a new value
        first.setAttribute("key", "new");
        assertTrue(first.getAttributeNode("key").isId());
        assertSame(first, page.getElementById("new"));
        assertNull(page.getElementById("k1"));

        if (page instanceof HtmlPage htmlPage) {
            assertEquals(1, htmlPage.getElementsById("new").size());
            assertEquals(1, htmlPage.getElementsById("2").size());
        }

        first.setIdAttribute("key", false);
        assertNull(page.getElementById("new"));

        second.setIdAttribute("id", false);
        assertNull(page.getElementById("2"));
        second.setIdAttribute("id", true);
        assertSame(second, page.getElementById("2"));

        assertDOMException(DOMException.NOT_FOUND_ERR, () -> first.setIdAttribute("unknown", true));
        assertDOMException(DOMException.NOT_FOUND_ERR,
                () -> first.setIdAttributeNode(second.getAttributeNode("key"), true));
        assertDOMException(DOMException.NOT_FOUND_ERR, () -> first.setIdAttributeNode(null, true));
    }

    /**
     * A document created by DOMParser has no window; the text is the same as for a page shown in a window.
     * @throws Exception if the test fails
     */
    @Test
    public void getVisibleTextWithoutWindow() throws Exception {
        final String body = "<h1>Title  one</h1>\\n"
            + "<p>a <b>b</b>  c<br>d</p>\\n"
            + "<ul><li>1</li><li>2</li></ul>\\n"
            + "<pre>x\\n  y</pre>\\n"
            + "<table><tr><td>a</td><td>b</td></tr><tr><td>c</td><td>d</td></tr></table>\\n"
            + "<div>x<span>y</span><svg><text>z</text></svg></div>\\n"
            + "<form><input value='i'><select><option>o1</option><option>o2</option></select>"
            + "<textarea>t</textarea><button>btn</button></form>\\n"
            + "<p hidden>hidden</p>";
        final String html = DOCTYPE_HTML + "<html><body>" + body.replace("\\n", "\n") + "</body></html>";

        final HtmlPage page = loadPage(html);
        final Object result = page.executeJavaScript(
                "new DOMParser().parseFromString(\"<!DOCTYPE html><html><body>" + body + "</body></html>\", 'text/html')")
                .getJavaScriptResult();
        final DomNode document = ((HtmlUnitScriptable) result).getDomNodeOrDie();
        assertNull(document.getPage().getEnclosingWindow());

        final HtmlElement windowBody = page.getBody();
        final HtmlElement parsedBody = ((HtmlPage) document).getBody();
        final Iterator<HtmlElement> parsed = parsedBody.getHtmlElementDescendants().iterator();
        for (final HtmlElement expected : windowBody.getHtmlElementDescendants()) {
            final HtmlElement actual = parsed.next();
            if (!expected.hasAttribute("hidden")) {
                assertEquals(expected.getVisibleText(), actual.getVisibleText());
            }
        }
        assertEquals(windowBody.getVisibleText() + "\nhidden", parsedBody.getVisibleText());
    }

    /**
     * Code compiled with an older version has to work also, therefore the signature
     * (return type and parameters) must not change (issue #1193).
     *
     * @throws Exception if the test fails
     */
    @Test
    public void querySelectorSignature() throws Exception {
        assertEquals(DomNode.class, DomNode.class.getMethod("querySelector", String.class).getReturnType());
        assertEquals(DomNodeList.class, DomNode.class.getMethod("querySelectorAll", String.class).getReturnType());
    }
}
