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

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Range}.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author James Phillpotts
 * @author Frank Danek
 * @author Ronald Brill
 * @author Claniel (github.com/Claniel)
 */
public class RangeTest extends WebDriverTestCase {

    private static final String CONTENT_START = DOCTYPE_HTML
        + "<html><head><title></title>\n"
        + "<script>\n"
        + LOG_TITLE_FUNCTION
        + "function safeTagName(o) {\n"
        + "  return o ? (o.tagName ? o.tagName : o) : undefined;\n"
        + "}\n"
        + "function alertRange(r) {\n"
        + "  log(r.collapsed);\n"
        + "  log(safeTagName(r.commonAncestorContainer));\n"
        + "  log(safeTagName(r.startContainer));\n"
        + "  log(r.startOffset);\n"
        + "  log(safeTagName(r.endContainer));\n"
        + "  log(r.endOffset);\n"
        + "}\n"
        + "function test() {\n"
        + "  var r = document.createRange();\n";

    private static final String CONTENT_END = "\n}\n</script></head>\n"
        + "<body onload='test()'>\n"
        + "<div id='theDiv'>Hello, <span id='theSpan'>this is a test for"
        + "<a id='theA' href='http://htmlunit.sf.net'>HtmlUnit</a> support"
        + "</div>\n"
        + "<p id='theP'>for Range</p>\n"
        + "</body></html>";

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "[object HTMLDocument]", "[object HTMLDocument]", "0", "[object HTMLDocument]", "0"})
    public void emptyRange() throws Exception {
        loadPageVerifyTitle2(CONTENT_START + "alertRange(r);" + CONTENT_END);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "BODY", "BODY", "1", "BODY", "2"})
    public void selectNode() throws Exception {
        final String script = "r.selectNode(document.getElementById('theDiv'));"
            + "alertRange(r);";

        loadPageVerifyTitle2(CONTENT_START + script + CONTENT_END);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "DIV", "DIV", "0", "DIV", "2"})
    public void selectNodeContents() throws Exception {
        final String script = "r.selectNodeContents(document.getElementById('theDiv'));"
            + "alertRange(r);";

        loadPageVerifyTitle2(CONTENT_START + script + CONTENT_END);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<div id=\"myDiv2\"></div><div>harhar</div><div id=\"myDiv3\"></div>")
    public void createContextualFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var element = document.getElementById('myDiv2');\n"
            + "    var range = element.ownerDocument.createRange();\n"
            + "    range.setStartAfter(element);\n"
            + "    var fragment = range.createContextualFragment('<div>harhar</div>');\n"
            + "    element.parentNode.insertBefore(fragment, element.nextSibling);\n"
            + "    log(element.parentNode.innerHTML);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myDiv'><div id='myDiv2'></div><div id='myDiv3'></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Same fragment should be parsed differently depending on the context.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Text]", "[object HTMLTableRowElement]"})
    public void createContextualFragment2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id ='d'></div>\n"
            + "<table><tr id='t'><td>old</td></tr></table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test(id) {\n"
            + "  var element = document.getElementById(id);\n"
            + "  var range = element.ownerDocument.createRange();\n"
            + "  range.selectNode(element);\n"
            + "  var str = '<tr>  <td>new</td></tr>';\n" // space between <tr> and <td> is important!
            + "  var fragment = range.createContextualFragment(str);\n"
            + "  log(fragment.firstChild);\n"
            + "}\n"
            + "try {\n"
            + "  test('d');\n"
            + "  test('t');\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<div id=\"myDiv2\"></div>hello:<div id=\"myDiv3\"></div>")
    public void createContextualStrangeCode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var element = document.getElementById('myDiv2');\n"
            + "    var range = element.ownerDocument.createRange();\n"
            + "    range.setStartAfter(element);\n"
            + "    var fragment = range.createContextualFragment('hello:<world');\n"
            + "    element.parentNode.insertBefore(fragment, element.nextSibling);\n"
            + "    log(element.parentNode.innerHTML);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myDiv'><div id='myDiv2'></div><div id='myDiv3'></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"qwerty", "tyxy", "[object DocumentFragment]", "[object HTMLSpanElement] [object Text]", "qwer",
             "[object HTMLSpanElement]"})
    public void extractContents() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>abc<span id='s'>qwerty</span>xyz</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var s = document.getElementById('s');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(s.firstChild, 4);\n"
            + "  r.setEnd(d.childNodes[2], 2);\n"
            + "  log(s.innerHTML);\n"
            + "  log(r);\n"
            + "  var fragment = r.extractContents();\n"
            + "  log(fragment);\n"
            + "  log(fragment.childNodes[0] + ' ' + fragment.childNodes[1]);\n"
            + "  log(s.innerHTML);\n"
            + "  log(document.getElementById('s'));\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 <p><b id=\"b\">text1<span id=\"s\">inner</span>text2</b></p>",
             "2 text1",
             "3 [object DocumentFragment]",
             "4 1: [object HTMLParagraphElement]: <b id=\"b\">text1</b>",
             "5 <p><b id=\"b\"><span id=\"s\">inner</span>text2</b></p>",
             "6 1: [object HTMLParagraphElement]: <b id=\"b\"><span id=\"s\"></span>text2</b>",
             "7 <p><b id=\"b\"><span id=\"s\">inner</span></b></p>"})
    public void extractContents2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'><p><b id='b'>text1<span id='s'>inner</span>text2</b></p></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var b = document.getElementById('b');\n"
            + "  var s = document.getElementById('s');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d, 0);\n"
            + "  r.setEnd(b, 1);\n"
            + "  log('1 ' + d.innerHTML);\n"
            + "  log('2 ' + r);\n"
            + "  var f = r.extractContents();\n"
            + "  log('3 ' + f);\n"
            + "  log('4 ' + f.childNodes.length + ': ' + f.childNodes[0] + ': ' + f.childNodes[0].innerHTML);\n"
            + "  log('5 ' + d.innerHTML);\n"
            + "  var r2 = document.createRange();\n"
            + "  r2.setStart(s, 1);\n"
            + "  r2.setEnd(d, 1);\n"
            + "  var f2 = r2.extractContents();\n"
            + "  log('6 ' + f2.childNodes.length + ': ' + f2.childNodes[0] + ': ' + f2.childNodes[0].innerHTML);\n"
            + "  log('7 ' + d.innerHTML);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "2", "3"})
    public void constants() throws Exception {
        final String html = DOCTYPE_HTML
              + "<html><body>\n"
              + "<script>\n"
              + LOG_TITLE_FUNCTION
            + "  log(Range.START_TO_START);\n"
            + "  log(Range.START_TO_END);\n"
            + "  log(Range.END_TO_END);\n"
            + "  log(Range.END_TO_START);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "1", "1", "-1", "0"})
    public void compareBoundaryPoints() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d1'><div id='d2'></div></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var range = document.createRange();\n"
            + "  range.selectNode(document.getElementById('d1'));\n"
            + "  var sourceRange = document.createRange();\n"
            + "  sourceRange.selectNode(document.getElementById('d2'));\n"
            + "  log(range.compareBoundaryPoints(Range.START_TO_START, sourceRange));\n"
            + "  log(range.compareBoundaryPoints(Range.START_TO_END, sourceRange));\n"
            + "  log(range.compareBoundaryPoints(Range.END_TO_END, sourceRange));\n"
            + "  log(range.compareBoundaryPoints(Range.END_TO_START, sourceRange));\n"
            + "  log(range.compareBoundaryPoints(Range.START_TO_START, range));\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"abcd", "bc", "null", "null", "ad", "bc"})
    public void extractContents3() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'><span id='a'>a</span><span id='b'>b</span>"
            + "<span id='c'>c</span><span id='d'>d</span></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var s = document.getElementById('s');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d, 1);\n"
            + "  r.setEnd(d, 3);\n"
            + "  log(d.textContent);\n"
            + "  log(r.toString());\n"
            + "  var x = r.extractContents();\n"
            + "  log(document.getElementById('b'));\n"
            + "  log(document.getElementById('c'));\n"
            + "  log(d.textContent);\n"
            + "  log(x.textContent);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * The end container is an element; the clone of it contains only the children before the end offset.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<b id=\"b\">1</b>", "<b id=\"b\">1<i>2</i>3<u>4</u></b>5"})
    public void cloneContentsEndInElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'><b id='b'>1<i>2</i>3<u>4</u></b>5</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var b = document.getElementById('b');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d, 0);\n"
            + "  r.setEnd(b, 1);\n"
            + "  var f = r.cloneContents();\n"
            + "  var div = document.createElement('div');\n"
            + "  div.appendChild(f);\n"
            + "  log(div.innerHTML);\n"
            + "  log(d.innerHTML);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * The end container is an element and the end offset is zero; the clone of it has no children.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<b id=\"b\"></b>", "<b id=\"b\">1<i>2</i>3<u>4</u></b>5"})
    public void cloneContentsEndInElementOffsetZero() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'><b id='b'>1<i>2</i>3<u>4</u></b>5</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var b = document.getElementById('b');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d, 0);\n"
            + "  r.setEnd(b, 0);\n"
            + "  var f = r.cloneContents();\n"
            + "  var div = document.createElement('div');\n"
            + "  div.appendChild(f);\n"
            + "  log(div.innerHTML);\n"
            + "  log(d.innerHTML);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * The end container is an element; the children after the end offset stay in the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<b id=\"b\">1</b>", "<b id=\"b\"><i>2</i>3<u>4</u></b>5"})
    public void extractContentsEndInElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'><b id='b'>1<i>2</i>3<u>4</u></b>5</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var b = document.getElementById('b');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d, 0);\n"
            + "  r.setEnd(b, 1);\n"
            + "  var f = r.extractContents();\n"
            + "  var div = document.createElement('div');\n"
            + "  div.appendChild(f);\n"
            + "  log(div.innerHTML);\n"
            + "  log(d.innerHTML);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"qwerty", "tyxy", "[object DocumentFragment]", "[object HTMLSpanElement] [object Text]",
             "qwerty", "[object HTMLSpanElement]"})
    public void cloneContents() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>abc<span id='s'>qwerty</span>xyz</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var s = document.getElementById('s');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(s.firstChild, 4);\n"
            + "  r.setEnd(d.childNodes[2], 2);\n"
            + "  log(s.innerHTML);\n"
            + "  log(r);\n"
            + "  var fragment = r.cloneContents();\n"
            + "  log(fragment);\n"
            + "  log(fragment.childNodes[0] + ' ' + fragment.childNodes[1]);\n"
            + "  log(s.innerHTML);\n"
            + "  log(document.getElementById('s'));\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"qwerty", "bcqwertyxy", "null", "az"})
    public void deleteContents() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>abc<span id='s'>qwerty</span>xyz</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var s = document.getElementById('s');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d.firstChild, 1);\n"
            + "  r.setEnd(d.childNodes[2], 2);\n"
            + "  log(s.innerHTML);\n"
            + "  log(r.toString());\n"
            + "  r.deleteContents();\n"
            + "  log(document.getElementById('s'));\n"
            + "  log(d.textContent);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"abcd", "bc", "null", "null", "ad"})
    public void deleteContents2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'><span id='a'>a</span><span id='b'>b</span><span id='c'>c</span>"
            + "<span id='d'>d</span></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var s = document.getElementById('s');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d, 1);\n"
            + "  r.setEnd(d, 3);\n"
            + "  log(d.textContent);\n"
            + "  log(r.toString());\n"
            + "  r.deleteContents();\n"
            + "  log(document.getElementById('b'));\n"
            + "  log(document.getElementById('c'));\n"
            + "  log(d.textContent);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void getClientRectsEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <div id='d'>a</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var r = document.createRange();\n"
            + "  log(r.getClientRects().length);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(
            DEFAULT = {"4",
                       "x=15.109375 y=8 w=8 h=17",
                       "x=15.109375 y=8 w=8 h=17",
                       "x=23.109375 y=8 w=7.109375 h=17",
                       "x=23.109375 y=8 w=7.109375 h=17"},
            FF = {"4",
                  "x=15.100006103515625 y=8.5 w=8 h=17",
                  "x=15.100006103515625 y=8.5 w=8 h=17",
                  "x=23.100006103515625 y=8.5 w=7.0999908447265625 h=17",
                  "x=23.100006103515625 y=8.5 w=7.0999908447265625 h=17"},
            FF_ESR = {"4",
                      "x=15.100006103515625 y=8.5 w=8 h=17",
                      "x=15.100006103515625 y=8.5 w=8 h=17",
                      "x=23.100006103515625 y=8.5 w=7.0999908447265625 h=17",
                      "x=23.100006103515625 y=8.5 w=7.0999908447265625 h=17"})
    @HtmlUnitNYI(
            CHROME = {"4", "x=15 y=8 w=8 h=18", "x=15 y=8 w=8 h=18", "x=23 y=8 w=7 h=18", "x=23 y=8 w=7.104 h=18"},
            EDGE = {"4", "x=15 y=8 w=8 h=18", "x=15 y=8 w=8 h=18", "x=23 y=8 w=7 h=18", "x=23 y=8 w=7.104 h=18"},
            FF = {"4", "x=15 y=8 w=8 h=18", "x=15 y=8 w=8 h=18", "x=23 y=8 w=7 h=18", "x=23 y=8 w=7.104 h=18"},
            FF_ESR = {"4", "x=15 y=8 w=8 h=18", "x=15 y=8 w=8 h=18", "x=23 y=8 w=7 h=18", "x=23 y=8 w=7.104 h=18"})
    public void getClientRectsMany() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'><span id='a'>a</span><span id='b'>b</span><span id='c'>c</span>"
            + "<span id='d'>d</span></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var s = document.getElementById('s');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d, 1);\n"
            + "  r.setEnd(d, 3);\n"

            + "  log(r.getClientRects().length);\n"
            + "  let rect = r.getClientRects()[0];\n"
            + "  log('x=' + rect.x + ' y=' + rect.y + ' w=' + rect.width + ' h=' + rect.height);\n"
            + "  rect = r.getClientRects()[1];\n"
            + "  log('x=' + rect.x + ' y=' + rect.y + ' w=' + rect.width + ' h=' + rect.height);\n"
            + "  rect = r.getClientRects()[2];\n"
            + "  log('x=' + rect.x + ' y=' + rect.y + ' w=' + rect.width + ' h=' + rect.height);\n"
            + "  rect = r.getClientRects()[3];\n"
            + "  log('x=' + rect.x + ' y=' + rect.y + ' w=' + rect.width + ' h=' + rect.height);\n"
            + ""

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Tests getClientRects() for a range over a text node (setStart/setEnd with char offsets).
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(
            DEFAULT = {"1", "x=8 y=8 w=35.546875 h=17"},
            FF = {"1", "x=8 y=8.5 w=35.55000305175781 h=17"},
            FF_ESR = {"1", "x=8 y=8.5 w=35.55000305175781 h=17"})
    @HtmlUnitNYI(CHROME = {"1", "x=8 y=8 w=35.552 h=18"},
            EDGE = {"1", "x=8 y=8 w=35.552 h=18"},
            FF = {"1", "x=8 y=8 w=35.552 h=18"},
            FF_ESR = {"1", "x=8 y=8 w=35.552 h=18"})
    public void getClientRectsOnTextNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var textNode = document.getElementById('d').firstChild;\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(textNode, 0);\n"
            + "  r.setEnd(textNode, 5);\n"
            + "  log(r.getClientRects().length);\n"
            + "  let rect = r.getClientRects()[0];\n"
            + "  log('x=' + rect.x + ' y=' + rect.y + ' w=' + rect.width + ' h=' + rect.height);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test for a regression, getBoundingClientRect has detached
     * all elements of the range from the document.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLBodyElement]")
    public void getBoundingClientRectDoesNotChangeTheParent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var range = document.createRange();\n"

            + "  var elem = document.createElement('boundtest');\n"
            + "  document.body.appendChild(elem);\n"

            + "  range.selectNode(elem);\n"
            + "  range.getBoundingClientRect();\n"

            + "  log(elem.parentNode);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for a regression, getClientRects has detached
     * all elements of the range from the document.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLBodyElement]")
    public void getClientRectsDoesNotChangeTheParent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var range = document.createRange();\n"

            + "  var elem = document.createElement('boundtest');\n"
            + "  document.body.appendChild(elem);\n"

            + "  range.selectNode(elem);\n"
            + "  range.getClientRects();\n"

            + "  log(elem.parentNode);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"tyxy", "tyxy", "tyxy"})
    public void testToString() throws Exception {
        final String html = DOCTYPE_HTML
              + "<html><body><div id='d'>abc<span id='s'>qwerty</span>xyz</div>\n"
              + "<script>\n"
              + LOG_TITLE_FUNCTION
              + "  var d = document.getElementById('d');\n"
              + "  var s = document.getElementById('s');\n"
              + "  var r = document.createRange();\n"
              + "  r.setStart(s.firstChild, 4);\n"
              + "  r.setEnd(d.childNodes[2], 2);\n"
              + "  log(r);\n"
              + "  log('' + r);\n"
              + "  log(r.toString());\n"
              + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Hello\\s", "\\sbig\\s\\s", "\\s\\sw", "12"})
    public void toStringWhitespace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello<b> big  </b>world</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  var d = document.getElementById('d');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d.firstChild, 0);\n"
            + "  r.setEnd(d.childNodes[1].firstChild, 1);\n"
            + "  log(r);\n"
            + "  r.selectNode(d.childNodes[1]);\n"
            + "  log(r);\n"
            + "  r.setStart(d.childNodes[1].firstChild, 4);\n"
            + "  r.setEnd(d.lastChild, 1);\n"
            + "  log(r);\n"
            + "  r.setStart(d, 0);\n"
            + "  r.setEnd(d.lastChild, 1);\n"
            + "  log(r.toString().length);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"abcde", "fghi", "k\\nl"})
    public void toStringNoLineBreaks() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>a<br>b<p>c</p><p>d</p>e</div>"
            + "<div id='t'><ul><li>f</li><li>g</li></ul><table><tr><td>h</td><td>i</td></tr></table></div>"
            + "<div id='n'>k\nl</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  var r = document.createRange();\n"
            + "  r.selectNodeContents(document.getElementById('d'));\n"
            + "  log(r);\n"
            + "  r.selectNodeContents(document.getElementById('t'));\n"
            + "  log(r);\n"
            + "  r.selectNodeContents(document.getElementById('n'));\n"
            + "  log(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abcxde")
    public void toStringOnlyTextNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>a<!-- comment --><span style='display: none'>b</span>"
            + "<style>c</style><script type='x'>x</script>"
            + "<input value='value'><textarea>d</textarea>e</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  var r = document.createRange();\n"
            + "  document.querySelector('textarea').value = 'changed';\n"
            + "  r.selectNodeContents(document.getElementById('d'));\n"
            + "  log(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"ab", "a\\nb"},
            FF = {"ab", "a\\r\\nb"},
            FF_ESR = {"ab", "a\\r\\nb"})
    public void toStringSelection() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>a<br>b</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  var r = document.createRange();\n"
            + "  r.selectNodeContents(document.getElementById('d'));\n"
            + "  log(r);\n"
            + "  var s = window.getSelection();\n"
            + "  s.removeAllRanges();\n"
            + "  s.addRange(r);\n"
            + "  log(s);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"\\u00a0a\\u00a0\\sb", "\\s\\sa\\n\\tb\\s", "one\\n\\s\\stwo\\n"})
    public void toStringPreAndNbsp() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d1'>&nbsp;a&nbsp; b</div>"
            + "<pre id='d2'>  a\n\tb </pre>"
            + "<div id='d3'><p>one</p>\n  <p>two</p>\n</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  for (var i = 1; i <= 3; i++) {\n"
            + "    var r = document.createRange();\n"
            + "    r.selectNodeContents(document.getElementById('d' + i));\n"
            + "    log(r);\n"
            + "  }\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"button", "o1o2", "legendlabel", "summarydetails"})
    public void toStringFormElements() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>"
            + "<div id='d1'><button>button</button><input type='checkbox' checked><img alt='alt'></div>"
            + "<div id='d2'><select><option>o1</option><option selected>o2</option></select></div>"
            + "<div id='d3'><fieldset><legend>legend</legend><label>label</label></fieldset></div>"
            + "<div id='d4'><details><summary>summary</summary>details</details></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  for (var i = 1; i <= 4; i++) {\n"
            + "    var r = document.createRange();\n"
            + "    r.selectNodeContents(document.getElementById('d' + i));\n"
            + "    log(r);\n"
            + "  }\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "", "\\sa\\sb", "\\sab\\s", "\\sb"})
    public void toStringCollapsedAndDetached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>text</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  var r = document.createRange();\n"
            + "  log(r);\n"
            + "  r.selectNodeContents(document.getElementById('d'));\n"
            + "  r.collapse(true);\n"
            + "  log(r);\n"

            + "  var div = document.createElement('div');\n"
            + "  div.innerHTML = ' a<b> b</b>';\n"
            + "  r.selectNodeContents(div);\n"
            + "  log(r);\n"

            + "  var fragment = document.createDocumentFragment();\n"
            + "  fragment.appendChild(document.createTextNode(' a'));\n"
            + "  fragment.appendChild(document.createTextNode('b '));\n"
            + "  r.selectNodeContents(fragment);\n"
            + "  log(r);\n"

            + "  r.selectNodeContents(div);\n"
            + "  div.removeChild(div.firstChild);\n"
            + "  log(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * A new range starts at the beginning of the document, the doctype is inside the range.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abcHel")
    public void toStringDoctype() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><p>abc</p><div id='d'>Hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var r = document.createRange();\n"
            + "  r.setEnd(document.getElementById('d').firstChild, 3);\n"
            + "  log(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void toStringDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var r = document.createRange();\n"
            + "  r.selectNodeContents(document);\n"
            + "  log(r.toString() === document.documentElement.textContent);\n"
            + "  r.selectNode(document.documentElement);\n"
            + "  log(r.toString() === document.documentElement.textContent);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"area", "xarea", "y"})
    public void toStringTextAreaContainer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>x<textarea>area</textarea>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var r = document.createRange();\n"
            + "  r.selectNodeContents(d.childNodes[1]);\n"
            + "  log(r);\n"
            + "  r.setStart(d, 0);\n"
            + "  log(r);\n"
            + "  r.setStart(d.childNodes[1], 1);\n"
            + "  r.setEnd(d, 3);\n"
            + "  log(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "wor", "llo big "})
    public void toStringCommentContainer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello <b>big</b> <!--comment-->world</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var comment = d.childNodes[3];\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(comment, 0);\n"
            + "  r.setEnd(comment, 3);\n"
            + "  log(r);\n"
            + "  r.setEnd(d.lastChild, 3);\n"
            + "  log(r);\n"
            + "  r.setStart(d.firstChild, 2);\n"
            + "  r.setEnd(comment, 3);\n"
            + "  log(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Sets the start and the end to every position in the text of some snippets.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"55-0", "78-0", "21-0", "21-0", "21-0", "55-0", "28-0", "21-0", "15-0", "78-0"})
    public void toStringEveryTextPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var snippets = [\n"
            + "    'Hello wor',\n"
            + "    '  a   b  <i> </i>',\n"
            + "    'a<br>b<br><br>c',\n"
            + "    '<ul><li>x </li><li> y</li></ul>',\n"
            + "    '<b>a </b><i> b</i>',\n"
            + "    '<p>one</p>\\n<p>two</p>',\n"
            + "    '<pre>a\\n b</pre>c',\n"
            + "    'a<!-- comment -->b<span hidden>c</span>',\n"
            + "    '<table><tr><td>a</td><td> b</td></tr></table>',\n"
            + "    '<h1>a<u>b<s> c</s></u></h1> <hr> d'\n"
            + "  ];\n"
            + "  var d = document.getElementById('d');\n"
            + "  for (var s = 0; s < snippets.length; s++) {\n"
            + "    d.innerHTML = snippets[s];\n"
            + "    var text = d.textContent;\n"
            + "    var points = [];\n"
            + "    var offset = 0;\n"
            + "    function collect(node) {\n"
            + "      if (node.nodeType === Node.TEXT_NODE) {\n"
            + "        for (var i = 0; i <= node.data.length; i++) {\n"
            + "          points.push([node, i, offset + i]);\n"
            + "        }\n"
            + "        offset += node.data.length;\n"
            + "      }\n"
            + "      for (var child = node.firstChild; child; child = child.nextSibling) {\n"
            + "        collect(child);\n"
            + "      }\n"
            + "    }\n"
            + "    collect(d);\n"
            + "    var count = 0;\n"
            + "    var wrong = 0;\n"
            + "    for (var i = 0; i < points.length; i++) {\n"
            + "      for (var j = i; j < points.length; j++) {\n"
            + "        var r = document.createRange();\n"
            + "        r.setStart(points[i][0], points[i][1]);\n"
            + "        r.setEnd(points[j][0], points[j][1]);\n"
            + "        count++;\n"
            + "        if (r.toString() !== text.substring(points[i][2], points[j][2])) {\n"
            + "          wrong++;\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "    log(count + '-' + wrong);\n"
            + "  }\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * The common way to get the position of the caret inside of an element.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "6", "7", "11", "14"})
    public void toStringCaretPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d' contenteditable='true'>Hello <b> big</b><br> <i>one</i></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  function caret(node, offset) {\n"
            + "    var s = window.getSelection();\n"
            + "    s.removeAllRanges();\n"
            + "    var r = document.createRange();\n"
            + "    r.setStart(node, offset);\n"
            + "    r.collapse(true);\n"
            + "    s.addRange(r);\n"

            + "    var current = s.getRangeAt(0);\n"
            + "    var before = document.createRange();\n"
            + "    before.selectNodeContents(d);\n"
            + "    before.setEnd(current.endContainer, current.endOffset);\n"
            + "    log(before.toString().length);\n"
            + "  }\n"
            + "  caret(d.firstChild, 0);\n"
            + "  caret(d.firstChild, 6);\n"
            + "  caret(d.childNodes[1].firstChild, 1);\n"
            + "  caret(d.childNodes[3], 1);\n"
            + "  caret(d.lastChild.firstChild, 3);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test that getClientRects does not mutate the text content of the DOM.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"Hello World", "Hello World"})
    public void getClientRectsDoesNotMutateTextContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var textNode = d.firstChild;\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(textNode, 0);\n"
            + "  r.setEnd(textNode, 5);\n"
            + "  log(d.textContent);\n"
            + "  r.getClientRects();\n"
            + "  log(d.textContent);\n"  // must be unchanged
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test getBoundingClientRect for a range over a text node.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "x=8 y=8 w=78.859375 h=17",
            FF = "x=8 y=8.5 w=79.14999389648438 h=17",
            FF_ESR = "x=8 y=8.5 w=79.14999389648438 h=17")
    @HtmlUnitNYI(CHROME = "x=8 y=8 w=80.432 h=18",
            EDGE = "x=8 y=8 w=80.432 h=18",
            FF = "x=8 y=8 w=80.432 h=18",
            FF_ESR = "x=8 y=8 w=80.432 h=18")
    public void getBoundingClientRect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(d, 0);\n"
            + "  r.setEnd(d, 1);\n"
            + "  var rect = r.getBoundingClientRect();\n"
            + "  log('x=' + rect.x + ' y=' + rect.y + ' w=' + rect.width + ' h=' + rect.height);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test getBoundingClientRect for a range over a text node.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void getBoundingClientRectOnTextNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var textNode = d.firstChild;\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(textNode, 0);\n"
            + "  r.setEnd(textNode, 5);\n"
            + "  var rect = r.getBoundingClientRect();\n"
            + "  log(rect.width > 0 && rect.height > 0);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test that getBoundingClientRect does not mutate text content of the DOM.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"Hello World", "Hello World"})
    public void getBoundingClientRectDoesNotMutateTextContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var textNode = d.firstChild;\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(textNode, 0);\n"
            + "  r.setEnd(textNode, 5);\n"
            + "  log(d.textContent);\n"
            + "  r.getBoundingClientRect();\n"
            + "  log(d.textContent);\n"  // must be unchanged
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test getClientRects for a mid-string text range (non-zero start offset).
     * Verifies containedNodes() handles same-node text ranges at any offset.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("1")
    public void getClientRectsOnTextNodeMidString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var textNode = d.firstChild;\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(textNode, 3);\n"
            + "  r.setEnd(textNode, 8);\n"
            + "  log(r.getClientRects().length);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Tests all six boundary-point setters: setStart, setStartBefore, setStartAfter,
     * setEnd, setEndBefore, setEndAfter.
     * Verifies that each method sets the correct boundary (start vs end) and the
     * correct container/offset. In particular, setEndBefore was bugged: it called
     * internSetStartContainer/internSetStartOffset instead of the End variants.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({
        // setStart(b, 1) -> startContainer=DIV, startOffset=1
        "setStart: DIV 1 DIV 4",
        // setStartBefore(b) -> startContainer=DIV, startOffset=1 (b is at index 1)
        "setStartBefore: DIV 1 DIV 4",
        // setStartAfter(b) -> startContainer=DIV, startOffset=2 (after b = index 2)
        "setStartAfter: DIV 2 DIV 4",
        // setEnd(c, 2) -> endContainer=DIV, endOffset=2
        "setEnd: DIV 0 DIV 2",
        // setEndBefore(c) -> endContainer=DIV, endOffset=2 (c is at index 2)
        "setEndBefore: DIV 0 DIV 2",
        // setEndAfter(c) -> endContainer=DIV, endOffset=3 (after c = index 3)
        "setEndAfter: DIV 0 DIV 3"
    })
    public void setBoundaryPoints() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='d'>"
            +      "<span id='a'>a</span>"
            +      "<span id='b'>b</span>"
            +      "<span id='c'>c</span>"
            +      "<span id='e'>e</span>"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function rangeInfo(label, r) {\n"
            + "  var sc = r.startContainer.nodeName;\n"
            + "  var ec = r.endContainer.nodeName;\n"
            + "  log(label + ': ' + sc + ' ' + r.startOffset + ' ' + ec + ' ' + r.endOffset);\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "var a = document.getElementById('a');\n"
            + "var b = document.getElementById('b');\n"
            + "var c = document.getElementById('c');\n"

            // setStart: sets startContainer=d, startOffset=1; end untouched (stays at d,3 after selectNodeContents)
            + "var r = document.createRange();\n"
            + "r.selectNodeContents(d);\n"          // start=d/0, end=d/4
            + "r.setStart(d, 1);\n"
            + "rangeInfo('setStart', r);\n"

            // setStartBefore(b): b is child index 1 of d -> startContainer=d, startOffset=1
            + "r = document.createRange();\n"
            + "r.selectNodeContents(d);\n"
            + "r.setStartBefore(b);\n"
            + "rangeInfo('setStartBefore', r);\n"

            // setStartAfter(b): b is child index 1, so after = offset 2 -> startContainer=d, startOffset=2
            + "r = document.createRange();\n"
            + "r.selectNodeContents(d);\n"
            + "r.setStartAfter(b);\n"
            + "rangeInfo('setStartAfter', r);\n"

            // setEnd: sets endContainer=d, endOffset=2; start untouched (stays at d,0)
            + "r = document.createRange();\n"
            + "r.selectNodeContents(d);\n"
            + "r.setEnd(d, 2);\n"
            + "rangeInfo('setEnd', r);\n"

            // setEndBefore(c): c is child index 2 -> endContainer=d, endOffset=2; start must stay at d,0
            // BUG: setEndBefore was calling internSetStartContainer instead of internSetEndContainer
            + "r = document.createRange();\n"
            + "r.selectNodeContents(d);\n"
            + "r.setEndBefore(c);\n"
            + "rangeInfo('setEndBefore', r);\n"

            // setEndAfter(c): c is child index 2, so after = offset 3 -> endContainer=d, endOffset=3; start stays at d,0
            + "r = document.createRange();\n"
            + "r.selectNodeContents(d);\n"
            + "r.setEndAfter(c);\n"
            + "rangeInfo('setEndAfter', r);\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#text 0 #text 5 false", "Hello"})
    public void selectNodeContentsText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello<b>big</b><!--comment--><i>world</i></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function info(r) {\n"
            + "  log(r.startContainer.nodeName + ' ' + r.startOffset + ' '\n"
            + "      + r.endContainer.nodeName + ' ' + r.endOffset + ' ' + r.collapsed);\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "var r = document.createRange();\n"
            + "r.selectNodeContents(d.firstChild);\n"
            + "info(r);\n"
            + "log(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("#comment 0 #comment 7 false")
    public void selectNodeContentsComment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello<b>big</b><!--comment--><i>world</i></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function info(r) {\n"
            + "  log(r.startContainer.nodeName + ' ' + r.startOffset + ' '\n"
            + "      + r.endContainer.nodeName + ' ' + r.endOffset + ' ' + r.collapsed);\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "var r = document.createRange();\n"
            + "r.selectNodeContents(d.childNodes[2]);\n"
            + "info(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * The range collapses to the new start.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#text 3 #text 3 true", "I 0 I 0 true", "DIV 4 DIV 4 true", "DIV 3 DIV 3 true"})
    public void setStartBehindEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello<b>big</b><!--comment--><i>world</i></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function info(r) {\n"
            + "  log(r.startContainer.nodeName + ' ' + r.startOffset + ' '\n"
            + "      + r.endContainer.nodeName + ' ' + r.endOffset + ' ' + r.collapsed);\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "var r = document.createRange();\n"
            + "r.setEnd(d.firstChild, 1);\n"
            + "r.setStart(d.firstChild, 3);\n"
            + "info(r);\n"
            + "r.setStart(d.lastChild, 0);\n"
            + "info(r);\n"
            + "r.setEnd(d.lastChild.firstChild, 2);\n"
            + "r.setStart(d, 4);\n"
            + "info(r);\n"
            + "r.setStart(d, 0);\n"
            + "r.setEnd(d.childNodes[1], 1);\n"
            + "r.setStartBefore(d.lastChild);\n"
            + "info(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * The range collapses to the new end.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#text 1 #text 1 true", "DIV 0 DIV 0 true", "DIV 3 DIV 3 true", "DIV 1 DIV 1 true"})
    public void setEndBeforeStart() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello<b>big</b><!--comment--><i>world</i></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function info(r) {\n"
            + "  log(r.startContainer.nodeName + ' ' + r.startOffset + ' '\n"
            + "      + r.endContainer.nodeName + ' ' + r.endOffset + ' ' + r.collapsed);\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "var r = document.createRange();\n"
            + "r.selectNodeContents(d);\n"
            + "r.setStart(d.firstChild, 3);\n"
            + "r.setEnd(d.firstChild, 1);\n"
            + "info(r);\n"
            + "r.setEnd(d, 0);\n"
            + "info(r);\n"
            + "r.setEnd(d, 4);\n"
            + "r.setStart(d.lastChild.firstChild, 2);\n"
            + "r.setEnd(d, 3);\n"
            + "info(r);\n"
            + "r.setEnd(d, 4);\n"
            + "r.setStart(d.lastChild, 0);\n"
            + "r.setEndAfter(d.firstChild);\n"
            + "info(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * One container is the ancestor of the other one, but the range is still valid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"DIV 1 #text 2 false", "B 0 DIV 2 false"})
    public void setStartInsideParentOfEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello<b>big</b><!--comment--><i>world</i></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function info(r) {\n"
            + "  log(r.startContainer.nodeName + ' ' + r.startOffset + ' '\n"
            + "      + r.endContainer.nodeName + ' ' + r.endOffset + ' ' + r.collapsed);\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "var r = document.createRange();\n"
            + "r.setEnd(d.childNodes[1].firstChild, 2);\n"
            + "r.setStart(d, 1);\n"
            + "info(r);\n"
            + "r.setEnd(d, 2);\n"
            + "r.setStart(d.childNodes[1], 0);\n"
            + "info(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#text 1 #text 1 true", "DIV 2 DIV 2 true"})
    public void setStartDifferentTree() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello<b>big</b><!--comment--><i>world</i></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function info(r) {\n"
            + "  log(r.startContainer.nodeName + ' ' + r.startOffset + ' '\n"
            + "      + r.endContainer.nodeName + ' ' + r.endOffset + ' ' + r.collapsed);\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "var r = document.createRange();\n"
            + "r.selectNodeContents(d);\n"
            + "r.setStart(document.createTextNode('abc'), 1);\n"
            + "info(r);\n"
            + "r.setEnd(d, 2);\n"
            + "info(r);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 1 1 1", "-1 -1 -1 -1", "1 1 -1 -1"})
    public void compareBoundaryPointsAncestor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello<b>big</b><!--comment--><i>world</i></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function info(r) {\n"
            + "  log(r.startContainer.nodeName + ' ' + r.startOffset + ' '\n"
            + "      + r.endContainer.nodeName + ' ' + r.endOffset + ' ' + r.collapsed);\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "var r = document.createRange();\n"
            + "var r2 = document.createRange();\n"
            + "function compare(a, b) {\n"
            + "  log(a.compareBoundaryPoints(Range.START_TO_START, b) + ' ' + a.compareBoundaryPoints(Range.START_TO_END, b)\n"
            + "      + ' ' + a.compareBoundaryPoints(Range.END_TO_END, b) + ' ' + a.compareBoundaryPoints(Range.END_TO_START, b));\n"
            + "}\n"
            + "r.setStart(d, 2);\n"
            + "r.setEnd(d, 3);\n"
            + "r2.selectNodeContents(d.childNodes[1].firstChild);\n"
            + "compare(r, r2);\n"
            + "compare(r2, r);\n"
            + "r.setStart(d.childNodes[1], 0);\n"
            + "r.setEnd(d.childNodes[1].firstChild, 3);\n"
            + "r2.selectNodeContents(d);\n"
            + "compare(r, r2);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"ello", "Hello World"})
    public void cloneContentsSameTextNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var textNode = d.firstChild;\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(textNode, 1);\n"   // 'e' in Hello
            + "  r.setEnd(textNode, 5);\n"     // up to space -> "ello"
            + "  var fragment = r.cloneContents();\n"
            + "  log(fragment.textContent);\n"       // must be "ello"
            + "  log(d.textContent);\n"              // must be unchanged
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"text: x=8 y=8 w=35.546875 h=17",
                       "element: x=43.546875 y=8 w=39.59375 h=17"},
            FF = {"text: x=8 y=8.5 w=35.55000305175781 h=17",
                  "element: x=43.55000305175781 y=8.5 w=39.59999084472656 h=17"},
            FF_ESR = {"text: x=8 y=8.5 w=35.55000305175781 h=17",
                      "element: x=43.55000305175781 y=8.5 w=39.59999084472656 h=17"})
    @HtmlUnitNYI(CHROME = {"text: x=8 y=8 w=35.552 h=18", "element: x=44 y=8 w=41 h=18"},
            EDGE = {"text: x=8 y=8 w=35.552 h=18", "element: x=44 y=8 w=41 h=18"},
            FF = {"text: x=8 y=8 w=35.552 h=18", "element: x=44 y=8 w=41 h=18"},
            FF_ESR = {"text: x=8 y=8 w=35.552 h=18", "element: x=44 y=8 w=41 h=18"})
    public void getClientRectsCoordinates() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='d'>Hello<span id='s'>World</span></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var s = document.getElementById('s');\n"

            // text node range
            + "  var r1 = document.createRange();\n"
            + "  r1.setStart(d.firstChild, 0);\n"
            + "  r1.setEnd(d.firstChild, 5);\n"
            + "  var rect1 = r1.getClientRects()[0];\n"
            + "  log('text: x=' + rect1.x + ' y=' + rect1.y + ' w=' + rect1.width + ' h=' + rect1.height);\n"

            // element range
            + "  var r2 = document.createRange();\n"
            + "  r2.setStart(d, 1);\n"
            + "  r2.setEnd(d, 2);\n"
            + "  var rect2 = r2.getClientRects()[0];\n"
            + "  log('element: x=' + rect2.x + ' y=' + rect2.y + ' w=' + rect2.width + ' h=' + rect2.height);\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Tests the coordinates returned by getBoundingClientRect() for a range over a text node.
     * The rect should match the getClientRects() result since it's the union of a single rect.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"x=8 y=8 w=35.546875 h=17"},
            FF = {"x=8 y=8.5 w=35.55000305175781 h=17"},
            FF_ESR = {"x=8 y=8.5 w=35.55000305175781 h=17"})
    @HtmlUnitNYI(CHROME = "x=8 y=8 w=35.552 h=18",
            EDGE = "x=8 y=8 w=35.552 h=18",
            FF = "x=8 y=8 w=35.552 h=18",
            FF_ESR = "x=8 y=8 w=35.552 h=18")
    public void getBoundingClientRectOnTextNodeCoordinates() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='d'>Hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var textNode = document.getElementById('d').firstChild;\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(textNode, 0);\n"
            + "  r.setEnd(textNode, 5);\n"
            + "  var rect = r.getBoundingClientRect();\n"
            + "  log('x=' + rect.x + ' y=' + rect.y + ' w=' + rect.width + ' h=' + rect.height);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Tests that getClientRects() x coordinate shifts right for a mid-string start offset.
     * A range starting at char 5 must have a greater x than one starting at char 0.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void getClientRectsTextNodeXOffsetIncreases() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var textNode = document.getElementById('d').firstChild;\n"
            + "  var r1 = document.createRange();\n"
            + "  r1.setStart(textNode, 0);\n"
            + "  r1.setEnd(textNode, 5);\n"
            + "  var r2 = document.createRange();\n"
            + "  r2.setStart(textNode, 5);\n"
            + "  r2.setEnd(textNode, 11);\n"
            + "  log(r2.getClientRects()[0].x > r1.getClientRects()[0].x);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Tests that getClientRects() x coordinate of a text node accounts for preceding inline siblings.
     * The text node after a <span> must have a greater x than the same text as the first child.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void getClientRectsTextNodeXOffsetAfterSibling() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='withSibling'><span>AAA</span>Hello</div>\n"
            + "  <div id='noSibling'>Hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function textRect(divId) {\n"
            + "    var d = document.getElementById(divId);\n"
            + "    var textNode = d.lastChild;\n"  // the 'Hello' text node in both cases
            + "    var r = document.createRange();\n"
            + "    r.setStart(textNode, 0);\n"
            + "    r.setEnd(textNode, 5);\n"
            + "    return r.getClientRects()[0];\n"
            + "  }\n"
            + "  log(textRect('withSibling').x > textRect('noSibling').x);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Tests that getClientRects() width for a partial text range is positive
     * and less than the full parent element width.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void getClientRectsTextNodeWidthSane() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='d'>Hello World</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  var textNode = d.firstChild;\n"
            + "  var r = document.createRange();\n"
            + "  r.setStart(textNode, 0);\n"
            + "  r.setEnd(textNode, 5);\n"
            + "  var w = r.getClientRects()[0].width;\n"
            + "  var parentW = d.getBoundingClientRect().width;\n"
            + "  log(w > 0 && w < parentW);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Tests that getClientRects() x coordinate of a text node preceded by
     * a whitespace-only text node is not shifted by the whitespace width.
     * Whitespace-only text nodes collapse visually in HTML and must not
     * contribute to the sibling offset calculation.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void getClientRectsTextNodeWhitespaceOnlySiblingIgnored() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='with'>\n"      // has whitespace-only text node before 'Hello'
            + "Hello</div>\n"
            + "  <div id='without'>Hello</div>\n"    // no preceding whitespace text node
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function textX(divId) {\n"
            + "    var textNode = document.getElementById(divId).lastChild;\n"
            + "    var r = document.createRange();\n"
            + "    r.setStart(textNode, 0);\n"
            + "    r.setEnd(textNode, 5);\n"
            + "    return r.getClientRects()[0].x;\n"
            + "  }\n"
            // both divs are at the same x — whitespace node must not shift the result
            + "  log(textX('with') === textX('without'));\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Tests that getClientRects() x coordinate of a text node preceded by
     * an inline element sibling correctly accounts for that sibling's width.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void getClientRectsTextNodeAfterInlineSiblingShifted() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <div id='with'><span id='s'>AAA</span>Hello</div>\n"
            + "  <div id='without'>Hello</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function textX(divId) {\n"
            + "    var textNode = document.getElementById(divId).lastChild;\n"
            + "    var r = document.createRange();\n"
            + "    r.setStart(textNode, 0);\n"
            + "    r.setEnd(textNode, 5);\n"
            + "    return r.getClientRects()[0].x;\n"
            + "  }\n"
            // text after a span must be further right than text with no preceding sibling
            + "  log(textX('with') > textX('without'));\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }
}
