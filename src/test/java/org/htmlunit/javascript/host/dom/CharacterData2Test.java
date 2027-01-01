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
 * Tests for the functions of {@link CharacterData}, {@link Text}, {@link Comment}, and
 * {@link ProcessingInstruction}, especially for wrong arguments.
 *
 * @author Ronald Brill
 */
public class CharacterData2Test extends WebDriverTestCase {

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
     * A part of the data.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b")
    public void substr1() throws Exception {
        test("  log(text('abc').substringData(1, 1));\n");
    }

    /**
     * The count is limited to the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bc")
    public void substrBig() throws Exception {
        test("  log(text('abc').substringData(1, 100));\n");
    }

    /**
     * The offset is greater than the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void substrOff() throws Exception {
        test("  try {\n"
                + "    log(text('abc').substringData(4, 1));\n"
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
    public void substrNeg() throws Exception {
        test("  try {\n"
                + "    log(text('abc').substringData(-1, 1));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A negative count is a very large number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bc")
    public void substrNegCount() throws Exception {
        test("  log(text('abc').substringData(1, -1));\n");
    }

    /**
     * The arguments are required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void substrNoArgs() throws Exception {
        test("  try {\n"
                + "    log(text('abc').substringData());\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The offset is the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[]")
    public void substrEnd() throws Exception {
        test("  log('[' + text('abc').substringData(3, 1) + ']');\n");
    }

    /**
     * The offset is greater than the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void insertOff() throws Exception {
        test("  try {\n"
                + "    var t = text('abc');\n"
                + "    t.insertData(4, 'x');\n"
                + "    log(t.data);\n"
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
    public void insertNeg() throws Exception {
        test("  try {\n"
                + "    var t = text('abc');\n"
                + "    t.insertData(-1, 'x');\n"
                + "    log(t.data);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The offset is the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abcx")
    public void insertEnd() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.insertData(3, 'x');\n"
                + "  log(t.data);\n");
    }

    /**
     * The arguments are required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void insertNoArgs() throws Exception {
        test("  try {\n"
                + "    text('abc').insertData();\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The offset is greater than the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void deleteOff() throws Exception {
        test("  try {\n"
                + "    var t = text('abc');\n"
                + "    t.deleteData(4, 1);\n"
                + "    log(t.data);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A negative count is a very large number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a")
    public void deleteNegCount() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.deleteData(1, -1);\n"
                + "  log(t.data);\n");
    }

    /**
     * The count is limited to the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a")
    public void deleteBig() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.deleteData(1, 100);\n"
                + "  log(t.data);\n");
    }

    /**
     * A negative offset.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void deleteNeg() throws Exception {
        test("  try {\n"
                + "    var t = text('abc');\n"
                + "    t.deleteData(-1, 1);\n"
                + "    log(t.data);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The offset is greater than the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void replaceOff() throws Exception {
        test("  try {\n"
                + "    var t = text('abc');\n"
                + "    t.replaceData(4, 1, 'x');\n"
                + "    log(t.data);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The count is limited to the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ax")
    public void replaceBig() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.replaceData(1, 100, 'x');\n"
                + "  log(t.data);\n");
    }

    /**
     * A negative count is a very large number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ax")
    public void replaceNegCount() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.replaceData(1, -1, 'x');\n"
                + "  log(t.data);\n");
    }

    /**
     * Nothing is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("axbc")
    public void replaceZero() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.replaceData(1, 0, 'x');\n"
                + "  log(t.data);\n");
    }

    /**
     * A negative offset.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void replaceNeg() throws Exception {
        test("  try {\n"
                + "    var t = text('abc');\n"
                + "    t.replaceData(-1, 1, 'x');\n"
                + "    log(t.data);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void appendNoArgs() throws Exception {
        test("  try {\n"
                + "    text('a').appendData();\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("anull")
    public void appendNull() throws Exception {
        test("  var t = text('a');\n"
                + "  t.appendData(null);\n"
                + "  log(t.data);\n");
    }

    /**
     * The value null is an empty string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"\"")
    public void dataNull() throws Exception {
        test("  var t = text('a');\n"
                + "  t.data = null;\n"
                + "  log(JSON.stringify(t.data));\n");
    }

    /**
     * The value undefined is converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"undefined\"")
    public void dataUndef() throws Exception {
        test("  var t = text('a');\n"
                + "  t.data = undefined;\n"
                + "  log(JSON.stringify(t.data));\n");
    }

    /**
     * The value null is an empty string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"\"")
    public void nodeValueNull() throws Exception {
        test("  var t = text('a');\n"
                + "  t.nodeValue = null;\n"
                + "  log(JSON.stringify(t.data));\n");
    }

    /**
     * The value undefined is an empty string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"\"")
    public void nodeValueUndef() throws Exception {
        test("  var t = text('a');\n"
                + "  t.nodeValue = undefined;\n"
                + "  log(JSON.stringify(t.data));\n");
    }

    /**
     * There is no effect for elements.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("anull")
    public void nodeValueEl() throws Exception {
        test("  var t = element('a');\n"
                + "  t.nodeValue = 'x';\n"
                + "  log(t.innerHTML + t.nodeValue);\n");
    }

    /**
     * The value of an attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("x\"\"")
    public void nodeValueAttr() throws Exception {
        test("  var t = document.createAttribute('x');\n"
                + "  t.nodeValue = 'x';\n"
                + "  var a = t.value;\n"
                + "  t.nodeValue = null;\n"
                + "  log(a + JSON.stringify(t.value));\n");
    }

    /**
     * The functions of a comment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("xxc")
    public void commentDel() throws Exception {
        test("  var c = document.createComment('abc');\n"
                + "  c.replaceData(1, 1, 'xx');\n"
                + "  c.deleteData(0, 1);\n"
                + "  log(c.data);\n");
    }

    /**
     * The functions of a processing instruction.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("qxxcz5xxt")
    public void piData() throws Exception {
        test("  var p = xml('<r/>').createProcessingInstruction('t', 'abc');\n"
                + "  p.replaceData(1, 1, 'xx');\n"
                + "  p.deleteData(0, 1);\n"
                + "  p.insertData(0, 'q');\n"
                + "  p.appendData('z');\n"
                + "  log(p.data + p.length + p.substringData(1, 2) + p.target);\n");
    }

    /**
     * The offset is greater than the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void piErr() throws Exception {
        test("  try {\n"
                + "    log(xml('<r/>').createProcessingInstruction('t', 'abc').substringData(9, 1));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The properties of a processing instruction.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true,7,t,abc,abc")
    public void piInst() throws Exception {
        test("  var p = xml('<r/>').createProcessingInstruction('t', 'abc');\n"
                + "  log([p instanceof CharacterData, p.nodeType, p.nodeName, p.nodeValue,\n"
                + "      p.textContent].join());\n");
    }

    /**
     * The new node is the next sibling.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2bcd")
    public void splitText() throws Exception {
        test("  var d = element('abcd');\n"
                + "  var n = d.firstChild.splitText(1);\n"
                + "  log(d.childNodes.length + n.data);\n");
    }

    /**
     * The offset is greater than the length.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void splitOff() throws Exception {
        test("  try {\n"
                + "    log(text('abc').splitText(4));\n"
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
    public void splitNeg() throws Exception {
        test("  try {\n"
                + "    log(text('abc').splitText(-1));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The new node has no parent also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abcnull")
    public void splitNoParent() throws Exception {
        test("  var t = text('abc');\n"
                + "  var n = t.splitText(1);\n"
                + "  log(t.data + n.data + n.parentNode);\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void splitNone() throws Exception {
        test("  try {\n"
                + "    log(text('a').splitText());\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The text of all adjacent text nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abc")
    public void wholeText() throws Exception {
        test("  var d = element('');\n"
                + "  d.append('a', 'b', document.createElement('i'), 'c');\n"
                + "  log(d.childNodes[1].wholeText + d.lastChild.wholeText);\n");
    }

    /**
     * The constructor of Text.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"\"\"x\"\"\"true")
    public void newText() throws Exception {
        test("  log(JSON.stringify(new Text().data) + JSON.stringify(new Text('x').data)\n"
                + "      + JSON.stringify(new Text(undefined).data)\n"
                + "      + (new Text('a').ownerDocument === document));\n");
    }

    /**
     * The constructor of Comment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"\"\"x\"true")
    public void newComment() throws Exception {
        test("  log(JSON.stringify(new Comment().data) + JSON.stringify(new Comment('x').data)\n"
                + "      + (new Comment('a').ownerDocument === document));\n");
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

    /**
     * The count is limited, there is no overflow.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bc")
    public void substringDataHugeCount() throws Exception {
        test("  log(text('abc').substringData(1, 2147483647));\n");
    }

    /**
     * Nothing is selected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[]")
    public void substringDataZeroCount() throws Exception {
        test("  log('[' + text('abc').substringData(1, 0) + ']');\n");
    }

    /**
     * The start is a valid offset.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("xabc")
    public void insertDataAtStart() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.insertData(0, 'x');\n"
                + "  log(t.data);\n");
    }

    /**
     * The count is limited, there is no overflow.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a")
    public void deleteDataHugeCount() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.deleteData(1, 2147483647);\n"
                + "  log(t.data);\n");
    }

    /**
     * The count is limited, there is no overflow.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ax")
    public void replaceDataHugeCount() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.replaceData(1, 2147483647, 'x');\n"
                + "  log(t.data);\n");
    }

    /**
     * The end is a valid offset, the data is appended.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abcx")
    public void replaceDataAtEnd() throws Exception {
        test("  var t = text('abc');\n"
                + "  t.replaceData(3, 1, 'x');\n"
                + "  log(t.data);\n");
    }

    /**
     * The start is a valid offset, the old node is empty.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[][abc]")
    public void splitTextAtStart() throws Exception {
        test("  var t = text('abc');\n"
                + "  var n = t.splitText(0);\n"
                + "  log('[' + t.data + '][' + n.data + ']');\n");
    }

    /**
     * The end is a valid offset, the new node is empty.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[abc][]")
    public void splitTextAtEnd() throws Exception {
        test("  var t = text('abc');\n"
                + "  var n = t.splitText(3);\n"
                + "  log('[' + t.data + '][' + n.data + ']');\n");
    }
}
