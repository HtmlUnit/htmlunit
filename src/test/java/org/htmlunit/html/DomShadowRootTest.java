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

import java.util.ArrayList;
import java.util.List;

import org.htmlunit.SimpleWebTestCase;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link DomShadowRoot} (the Java API of the shadow DOM support).
 *
 * @author Ronald Brill
 */
public class DomShadowRootTest extends SimpleWebTestCase {

    private static final String HTML = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<div id='host'><span id='light'>light</span><i id='notSlotted' slot='none'>hidden</i></div>\n"
            + "<script>\n"
            + "  var s = document.getElementById('host').attachShadow({mode: 'closed'});\n"
            + "  s.innerHTML = 'before<slot id=\"slot\"></slot>after';\n"
            + "</script>\n"
            + "</body></html>";

    /**
     * The shadow root is available from the Java API also for closed shadow roots.
     * @throws Exception if the test fails
     */
    @Test
    public void shadowRoot() throws Exception {
        final HtmlPage page = loadPage(HTML);

        final DomElement host = page.getElementById("host");
        final DomShadowRoot shadowRoot = host.getShadowRoot();
        assertNotNull(shadowRoot);
        assertTrue(shadowRoot.isClosed());
        assertSame(host, shadowRoot.getHost());
        assertTrue(shadowRoot.isAttachedToPage());
        assertNull(page.getElementById("slot"));
    }

    /**
     * Slot assignment.
     * @throws Exception if the test fails
     */
    @Test
    public void slot() throws Exception {
        final HtmlPage page = loadPage(HTML);

        final DomShadowRoot shadowRoot = page.getElementById("host").getShadowRoot();
        final HtmlSlot slot = shadowRoot.getSlots().get(0);

        final DomNode light = page.getElementById("light");
        final List<DomNode> assigned = slot.getAssignedNodes();
        assertEquals(1, assigned.size());
        assertSame(light, assigned.get(0));
        assertSame(slot, light.getAssignedSlot(false));
        assertNull(light.getAssignedSlot(true));
        assertNull(page.getElementById("notSlotted").getAssignedSlot(false));
    }

    /**
     * The text of the host is the text of the flat tree.
     * @throws Exception if the test fails
     */
    @Test
    public void asNormalizedText() throws Exception {
        final HtmlPage page = loadPage(HTML);

        assertEquals("beforelightafter", page.getElementById("host").asNormalizedText());
    }

    /**
     * A child of the host that is not assigned to a slot is not displayed.
     * @throws Exception if the test fails
     */
    @Test
    public void isDisplayed() throws Exception {
        final HtmlPage page = loadPage(HTML);

        assertTrue(page.getElementById("light").isDisplayed());
        assertFalse(page.getElementById("notSlotted").isDisplayed());
    }

    /**
     * The shadow root is connected as long as the host is connected.
     * @throws Exception if the test fails
     */
    @Test
    public void connected() throws Exception {
        final HtmlPage page = loadPage(HTML);

        final DomElement host = page.getElementById("host");
        final DomShadowRoot shadowRoot = host.getShadowRoot();
        final DomNode text = shadowRoot.getFirstChild();
        assertTrue(text.isConnected());
        assertTrue(text.isAttachedToPage());
        assertSame(page, text.getRootNode(true));
        assertSame(shadowRoot, text.getRootNode(false));

        host.remove();
        assertFalse(text.isConnected());
        assertFalse(text.isAttachedToPage());

        page.getBody().appendChild(host);
        assertTrue(text.isConnected());
        assertTrue(text.isAttachedToPage());
    }

    /**
     * The flat tree children of the host are the children of the shadow root.
     * @throws Exception if the test fails
     */
    @Test
    public void flatTreeChildren() throws Exception {
        final HtmlPage page = loadPage(HTML);

        final List<String> names = new ArrayList<>();
        for (final DomNode child : page.getElementById("host").getFlatTreeChildren()) {
            names.add(child.getNodeName());
        }
        assertEquals("[#text, slot, #text]", names.toString());
    }
}
