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
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Range}, especially for wrong arguments and the comparison of positions.
 *
 * @author Ronald Brill
 */
public class Range2Test extends WebDriverTestCase {

    /**
     * JS helpers: create a div with the given content, a text node, a fragment, or an xml document.
     */
    private static final String HELPER_JS
        = "  function element(html) {\n"
        + "    var div = document.createElement('div');\n"
        + "    div.innerHTML = html;\n"
        + "    return div;\n"
        + "  }\n"
        + "  function text(data) { return document.createTextNode(data); }\n"
        + "  function fragment(html) {\n"
        + "    var result = document.createDocumentFragment();\n"
        + "    var div = element(html);\n"
        + "    while (div.firstChild) { result.appendChild(div.firstChild); }\n"
        + "    return result;\n"
        + "  }\n"
        + "  function xml(source) { return new DOMParser().parseFromString(source, 'text/xml'); }\n"
        + "  function type(object) { return Object.prototype.toString.call(object); }\n";

    /**
     * The properties of a range.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bcd 12falsetrue")
    public void rgSet() throws Exception {
        test("  var d = element('abc<b>d</b>');\n"
                + "  var r = document.createRange();\n"
                + "  r.setStart(d.firstChild, 1);\n"
                + "  r.setEnd(d, 2);\n"
                + "  log(r + ' ' + r.startOffset + r.endOffset + r.collapsed\n"
                + "      + (r.commonAncestorContainer === d));\n");
    }

    /**
     * The offset is greater than the length of the text.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void rgOff() throws Exception {
        test("  try {\n"
                + "    var r = document.createRange();\n"
                + "    r.setStart(text('abc'), 4);\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A negative offset.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void rgNeg() throws Exception {
        test("  try {\n"
                + "    var r = document.createRange();\n"
                + "    r.setStart(text('abc'), -1);\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The offset is greater than the number of children.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void rgOffEl() throws Exception {
        test("  try {\n"
                + "    var r = document.createRange();\n"
                + "    r.setEnd(element('a'), 2);\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The node is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void rgNull() throws Exception {
        test("  try {\n"
                + "    document.createRange().setStart(null, 0);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A doctype can not be the container.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidNodeTypeError/DOMException")
    public void rgDt() throws Exception {
        test("  try {\n"
                + "    document.createRange().setStart(document.doctype, 0);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A document has no parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidNodeTypeError/DOMException")
    public void rgBeforeRoot() throws Exception {
        test("  try {\n"
                + "    document.createRange().setStartBefore(document);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The node has no parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidNodeTypeError/DOMException")
    public void rgBeforeDetached() throws Exception {
        test("  try {\n"
                + "    document.createRange().setStartBefore(element(''));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The node is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void rgSelNull() throws Exception {
        test("  try {\n"
                + "    document.createRange().selectNode(null);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The node has no parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidNodeTypeError/DOMException")
    public void rgSelDetached() throws Exception {
        test("  try {\n"
                + "    document.createRange().selectNode(element(''));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The node is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void rgSelContNull() throws Exception {
        test("  try {\n"
                + "    document.createRange().selectNodeContents(null);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A doctype can not be the container.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidNodeTypeError/DOMException")
    public void rgSelDt() throws Exception {
        test("  try {\n"
                + "    document.createRange().selectNodeContents(document.doctype);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A copy is a range also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Range]truetruefalse")
    public void rgClone() throws Exception {
        test("  var r = document.createRange();\n"
                + "  r.selectNodeContents(document.body);\n"
                + "  var c = r.cloneRange();\n"
                + "  log(type(c) + (c instanceof Range) + (c.startContainer === r.startContainer)\n"
                + "      + (c === r));\n");
    }

    /**
     * The default is the end.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 2")
    public void rgCollapse() throws Exception {
        test("  var r = document.createRange();\n"
                + "  var t = text('abc');\n"
                + "  r.setStart(t, 1);\n"
                + "  r.setEnd(t, 2);\n"
                + "  r.collapse();\n"
                + "  log(r.startOffset + ' ' + r.endOffset);\n");
    }

    /**
     * All types of the comparison.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1,0,-1,-1")
    public void rgCompare() throws Exception {
        test("  var t = text('abc');\n"
                + "  var a = document.createRange(), b = document.createRange();\n"
                + "  a.setStart(t, 0);\n"
                + "  a.setEnd(t, 1);\n"
                + "  b.setStart(t, 1);\n"
                + "  b.setEnd(t, 2);\n"
                + "  log([0, 1, 2, 3].map(function(i) { return a.compareBoundaryPoints(i, b) }).join());\n");
    }

    /**
     * Unknown type of the comparison.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError/DOMException")
    public void rgCompareErr() throws Exception {
        test("  try {\n"
                + "    var a = document.createRange();\n"
                + "    log(a.compareBoundaryPoints(9, a));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The ranges are part of different trees.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("WrongDocumentError/DOMException")
    public void rgCompareRoot() throws Exception {
        test("  try {\n"
                + "    var a = document.createRange(), b = document.createRange();\n"
                + "    b.selectNodeContents(element('a'));\n"
                + "    log(a.compareBoundaryPoints(0, b));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The functions comparePoint() and isPointInRange().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1false,0true,0true,1false")
    public void rgPoint() throws Exception {
        test("  var t = text('abc');\n"
                + "  var r = document.createRange();\n"
                + "  r.setStart(t, 1);\n"
                + "  r.setEnd(t, 2);\n"
                + "  log([0, 1, 2, 3].map(function(i) { return r.comparePoint(t, i) + ''\n"
                + "      + r.isPointInRange(t, i) }).join());\n");
    }

    /**
     * The function intersectsNode().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false,true,falsefalse")
    public void rgInter() throws Exception {
        test("  var d = element('<a></a><b></b><i></i>');\n"
                + "  var r = document.createRange();\n"
                + "  r.selectNode(d.childNodes[1]);\n"
                + "  log([0, 1, 2].map(function(i) {\n"
                + "      return r.intersectsNode(d.childNodes[i]) }).join()\n"
                + "      + r.intersectsNode(document.body));\n");
    }

    /**
     * The range is collapsed after the contents is extracted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b<b>c</b>|a<b>d</b>ef|true")
    public void rgExtract() throws Exception {
        test("  var d = element('ab<b>cd</b>ef');\n"
                + "  var r = document.createRange();\n"
                + "  r.setStart(d.firstChild, 1);\n"
                + "  r.setEnd(d.childNodes[1].firstChild, 1);\n"
                + "  var f = r.extractContents();\n"
                + "  var h = element('');\n"
                + "  h.appendChild(f);\n"
                + "  log(h.innerHTML + '|' + d.innerHTML + '|' + r.collapsed);\n");
    }

    /**
     * The inserted node is part of the range.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ab<i></i>cd")
    public void rgInsert() throws Exception {
        test("  var d = element('abcd');\n"
                + "  var r = document.createRange();\n"
                + "  r.setStart(d.firstChild, 2);\n"
                + "  r.insertNode(document.createElement('i'));\n"
                + "  log(d.innerHTML + r);\n");
    }

    /**
     * A part of a text is surrounded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a<i>b</i>cd")
    public void rgSurround() throws Exception {
        test("  var d = element('abcd');\n"
                + "  var r = document.createRange();\n"
                + "  r.setStart(d.firstChild, 1);\n"
                + "  r.setEnd(d.firstChild, 2);\n"
                + "  r.surroundContents(document.createElement('i'));\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * An element is selected partially.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError/DOMException")
    public void rgSurroundErr() throws Exception {
        test("  try {\n"
                + "    var d = element('ab<b>cd</b>');\n"
                + "    var r = document.createRange();\n"
                + "    r.setStart(d.firstChild, 1);\n"
                + "    r.setEnd(d.childNodes[1].firstChild, 1);\n"
                + "    r.surroundContents(document.createElement('i'));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The range is collapsed after the contents is deleted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("aftrue")
    public void rgDelete() throws Exception {
        test("  var d = element('ab<b>cd</b>ef');\n"
                + "  var r = document.createRange();\n"
                + "  r.setStart(d.firstChild, 1);\n"
                + "  r.setEnd(d.lastChild, 1);\n"
                + "  r.deleteContents();\n"
                + "  log(d.innerHTML + r.collapsed);\n");
    }

    /**
     * The constructor.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void newRange() throws Exception {
        test("  var r = new Range();\n"
                + "  log(r.startContainer === document && r.startOffset === 0);\n");
    }

    /**
     * Executes the script and verifies the log.
     *
     * @param script the script to execute
     * @throws Exception if the test fails
     */
    private void test(final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + HELPER_JS
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
