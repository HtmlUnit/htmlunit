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

import org.htmlunit.SimpleWebTestCase;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link DomProcessingInstruction}.
 *
 * @author Ronald Brill
 */
public class DomProcessingInstructionTest extends SimpleWebTestCase {

    /**
     * The functions inherited from {@link DomCharacterData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void characterData() throws Exception {
        final HtmlPage page = loadPage("<html><body></body></html>");
        final DomProcessingInstruction node = page.createProcessingInstruction("target", "abc");
        assertEquals("target", node.getTarget());
        assertEquals("target", node.getNodeName());
        assertEquals("abc", node.getData());
        assertEquals("abc", node.getNodeValue());

        node.appendData("d");
        node.deleteData(0, 1);
        node.insertData(0, "x");
        node.replaceData(1, 1, "yz");
        assertEquals("xyzcd", node.getData());
        assertEquals("yz", node.substringData(1, 2));
        assertEquals(5, node.getLength());
    }

    /**
     * The canonical XPath expression finds the node.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void canonicalXPath() throws Exception {
        final HtmlPage page = loadPage("<html><body></body></html>");
        final DomProcessingInstruction first = page.createProcessingInstruction("a", "1");
        final DomProcessingInstruction second = page.createProcessingInstruction("b", "2");
        page.getBody().appendChild(first);
        assertEquals("/html/body/processing-instruction()", first.getCanonicalXPath());
        assertSame(first, page.getFirstByXPath(first.getCanonicalXPath()));

        page.getBody().appendChild(second);
        assertEquals("/html/body/processing-instruction()[2]", second.getCanonicalXPath());
        assertSame(second, page.getFirstByXPath(second.getCanonicalXPath()));
    }
}
