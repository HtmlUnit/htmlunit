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

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.htmlunit.html.DomAttr;
import org.htmlunit.html.DomElement;
import org.htmlunit.util.MimeType;
import org.htmlunit.xml.XmlPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.w3c.dom.DOMException;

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
}
