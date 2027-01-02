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
package org.htmlunit.html.parser;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for the structure created from malformed html.
 *
 * @author Ronald Brill
 */
public class HTMLParser7Test extends WebDriverTestCase {

    private void testBody(final String content) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body><div id='d'>" + content + "</div><script>\n"
                + LOG_TITLE_FUNCTION
                + "log(document.getElementById('d').innerHTML);\n"
                + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Sets innerHTML for an element of the document and for the same element without a parent.
     */
    private void testFragment(final String context, final String content) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body>" + context + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "var elem = document.getElementById('c');\n"
                + "elem.innerHTML = '" + content + "';\n"
                + "log(elem.innerHTML);\n"
                + "elem.remove();\n"
                + "elem.innerHTML = '" + content + "';\n"
                + "log(elem.innerHTML);\n"
                + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("x<table><tbody><tr><td>1</td></tr></tbody></table>")
    public void tableText() throws Exception {
        testBody("<table><tr><td>1</td></tr>x</table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("xy<table><tbody><tr><td>1</td></tr></tbody><tfoot></tfoot></table>")
    public void tableSectionText() throws Exception {
        testBody("<table><tbody>x<tr><td>1</td></tr></tbody><tfoot>y</tfoot></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("xy<table><tbody><tr><td>1</td></tr></tbody></table>")
    public void tableRowText() throws Exception {
        testBody("<table><tr>x<td>1</td>y</tr></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("x<table><colgroup><col></colgroup></table>")
    public void tableColumnGroupText() throws Exception {
        testBody("<table><colgroup><col>x</colgroup></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<i>x</i><table><colgroup><col></colgroup></table>")
    public void tableColumnGroupElement() throws Exception {
        testBody("<table><colgroup><col><i>x</i></colgroup></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<b>1</b>x<i>2</i><table><tbody><tr></tr></tbody></table>")
    public void tableElementText() throws Exception {
        testBody("<table><b>1</b>x<tr><i>2</i></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<table><tbody><tr><script></script><style></style><template></template><input type=\"hidden\"></tr></tbody></table>")
    public void tableAllowed() throws Exception {
        testBody("<table><tr><script></script><style></style><template></template><input type=\"hidden\"></tr></table>");
    }

    /**
     * There is no table, the text is added to the template.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<template><tbody><tr></tr></tbody>x</template>")
    public void templateTableSection() throws Exception {
        testBody("<template><tbody>x<tr></tr></tbody></template>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<table><template><tr></tr>x</template></table>")
    public void templateInsideTable() throws Exception {
        testBody("<table><template><tr>x</tr></template></table>");
    }

    /**
     * Nothing is added to the form after the end tag.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<form><div>12</div></form>3<p>4</p>")
    public void formEndInsideElement() throws Exception {
        testBody("<form><div>1</form>2</div>3<p>4</p>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<form><div></div></form><!--c-->")
    public void formEndInsideElementComment() throws Exception {
        testBody("<form><div></form></div><!--c-->");
    }

    /**
     * The table hides the form, the end tag has no effect for the structure.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<form><table><tbody><tr><td>1</td></tr></tbody></table>2</form>")
    public void formEndInsideTable() throws Exception {
        testBody("<form><table><tr><td></form>1</td></tr></table>2");
    }

    /**
     * The content never closes the context.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<li>1</li>2",
             "<li>1</li>2"})
    public void fragmentListItem() throws Exception {
        testFragment("<ul><li id='c'></li></ul>", "<li>1</li>2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<p>1</p><div>2</div>",
             "<p>1</p><div>2</div>"})
    public void fragmentParagraph() throws Exception {
        testFragment("<p id='c'></p>", "<p>1</p><div>2</div>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<div>1</div>2",
             "<div>1</div>2"})
    public void fragmentParagraphParent() throws Exception {
        testFragment("<p><span id='c'></span></p>", "<div>1</div>2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<h2>1</h2>2",
             "<h2>1</h2>2"})
    public void fragmentHeading() throws Exception {
        testFragment("<h1 id='c'></h1>", "<h2>1</h2>2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<button>1</button>2",
             "<button>1</button>2"})
    public void fragmentButton() throws Exception {
        testFragment("<button id='c'></button>", "<button>1</button>2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<dd>1</dd>2",
             "<dd>1</dd>2"})
    public void fragmentDefinition() throws Exception {
        testFragment("<dl><dt id='c'></dt></dl>", "<dd>1</dd>2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<a>1</a>2",
             "<a>1</a>2"})
    public void fragmentAnchor() throws Exception {
        testFragment("<a id='c'></a>", "<a>1</a>2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<form>1</form>2",
             "<form>1</form>2"})
    public void fragmentCaption() throws Exception {
        testFragment("<table><caption id='c'></caption></table>", "<form>1</form><tr><td>2</td></tr>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"12",
             "12"})
    public void fragmentCell() throws Exception {
        testFragment("<table><tr><td id='c'></td></tr></table>", "1<tr><td>2</td></tr>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<td>1</td>",
             "<td>1</td>"})
    public void fragmentRow() throws Exception {
        testFragment("<table><tr id='c'></tr></table>", "<tr><td>1</td></tr>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<tbody><tr><td>1</td></tr></tbody>",
             "<tbody><tr><td>1</td></tr></tbody>"})
    public void fragmentTable() throws Exception {
        testFragment("<table id='c'></table>", "<td>1</td>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"12",
             "<form>1</form>2"})
    public void fragmentForm() throws Exception {
        testFragment("<form><div id='c'></div></form>", "<form>1</form>2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<tr><td>1</td></tr>",
             "<tr><td>1</td></tr>"})
    public void fragmentTemplate() throws Exception {
        testFragment("<template id='c'></template>", "<tr><td>1</td></tr>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"&lt;b&gt;1",
             "&lt;b&gt;1"})
    public void fragmentTextArea() throws Exception {
        testFragment("<textarea id='c'></textarea>", "<b>1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<rect></rect><path></path>",
             "<rect></rect><path></path>"})
    public void fragmentSvg() throws Exception {
        testFragment("<svg><g id='c'></g></svg>", "<rect/><path/>");
    }

    /**
     * The children are svg elements, also if the context has no parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://www.w3.org/2000/svg", "foreignObject"})
    public void fragmentSvgNamespace() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body><script>\n"
                + LOG_TITLE_FUNCTION
                + "var elem = document.createElementNS('http://www.w3.org/2000/svg', 'g');\n"
                + "elem.innerHTML = '<rect/><foreignobject/>';\n"
                + "log(elem.firstChild.namespaceURI);\n"
                + "log(elem.lastChild.nodeName);\n"
                + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * An html element ends the svg, the next svg element is one again.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLParagraphElement]", "http://www.w3.org/1999/xhtml",
             "[object SVGRectElement]", "http://www.w3.org/2000/svg"})
    public void fragmentSvgHtmlContent() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body><svg><g id='c'></g></svg><script>\n"
                + LOG_TITLE_FUNCTION
                + "var elem = document.getElementById('c');\n"
                + "elem.innerHTML = '<p>1</p><rect/>';\n"
                + "log(elem.firstChild);\n"
                + "log(elem.firstChild.namespaceURI);\n"
                + "log(elem.lastChild);\n"
                + "log(elem.lastChild.namespaceURI);\n"
                + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object SVGSVGElement]", "[object SVGSVGElement]", "[object HTMLDivElement]",
             "http://www.w3.org/1999/xhtml", "[object SVGSVGElement]"})
    public void svgNested() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body>"
                + "<svg id='s1' xmlns='http://www.w3.org/2000/svg'><svg id='s2'></svg>"
                + "<foreignObject><div id='d'><svg id='s3'></svg></div></foreignObject></svg>"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "log(document.getElementById('s1'));\n"
                + "log(document.getElementById('s2'));\n"
                + "log(document.getElementById('d'));\n"
                + "log(document.getElementById('d').namespaceURI);\n"
                + "log(document.getElementById('s3'));\n"
                + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Firefox ignores the input (like the spec), Chrome and Edge keep it.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"<input><option>1<input>2</option><option>3</option>",
                       "<input><option>1<input>2</option><option>3</option>"},
            FF = {"<option>12</option><option>3</option>",
                  "<option>12</option><option>3</option>"},
            FF_ESR = {"<option>12</option><option>3</option>",
                      "<option>12</option><option>3</option>"})
    @HtmlUnitNYI(CHROME = {"<option>12</option><option>3</option>",
                           "<option>12</option><option>3</option>"},
            EDGE = {"<option>12</option><option>3</option>",
                    "<option>12</option><option>3</option>"})
    public void fragmentSelectInput() throws Exception {
        testFragment("<select id='c'></select>", "<input><option>1<input>2<option>3");
    }

    /**
     * The select is not the context.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<input>1",
             "<input>1"})
    public void fragmentOptionInput() throws Exception {
        testFragment("<select><option id='c'></option></select>", "<input>1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"a<?target da ta?>b", "7", "target", "da ta", "[object ProcessingInstruction]"},
            FF = {"a<!--?target da ta?-->b", "8", "#comment", "?target da ta?", "[object Comment]"},
            FF_ESR = {"a<!--?target da ta?-->b", "8", "#comment", "?target da ta?", "[object Comment]"})
    public void processingInstruction() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body><div id='d'>a<?target da ta?>b</div><script>\n"
                + LOG_TITLE_FUNCTION
                + "var elem = document.getElementById('d');\n"
                + "log(elem.innerHTML);\n"
                + "var node = elem.childNodes[1];\n"
                + "log(node.nodeType);\n"
                + "log(node.nodeName);\n"
                + "log(node.data);\n"
                + "log(node);\n"
                + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Without the question mark at the end.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "<?target data?><?php echo 1?>",
            FF = "<!--?target data--><!--?php echo 1-->",
            FF_ESR = "<!--?target data--><!--?php echo 1-->")
    @HtmlUnitNYI(FF = "<!--?target data?--><!--?php echo 1?-->",
            FF_ESR = "<!--?target data?--><!--?php echo 1?-->")
    public void processingInstructionEnd() throws Exception {
        testBody("<?target data><?php echo 1>");
    }

    /**
     * This is always a comment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<!--?xml:namespace prefix = o /--><!--?xml-stylesheet href=\"a\"?--><!--?9-->")
    public void processingInstructionInvalidTarget() throws Exception {
        testBody("<?xml:namespace prefix = o /><?xml-stylesheet href=\"a\"?><?9>");
    }
}
