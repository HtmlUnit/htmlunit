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
package org.htmlunit.javascript.host.dom;

import static org.htmlunit.javascript.host.xml.XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION;
import static org.htmlunit.javascript.host.xml.XMLDocumentTest.SERIALIZE_XML_DOCUMENT_TO_STRING_FUNCTION;
import static org.htmlunit.javascript.host.xml.XMLDocumentTest.callLoadXMLDocumentFromString;
import static org.htmlunit.javascript.host.xml.XMLDocumentTest.callSerializeXMLDocumentToString;

import java.time.Duration;

import org.apache.commons.lang3.ArrayUtils;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Tests for {@link Node}.
 *
 * @author Brad Clarke
 * @author George Murnock
 * @author Bruce Faulkner
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class NodeTest extends WebDriverTestCase {

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"[object HTMLSpanElement]", "[object Text]", "null"})
    public void lastChild() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function doTest() {\n"
                + "  log(document.getElementById('myNode').lastChild);\n"
                + "  log(document.getElementById('onlyTextNode').lastChild);\n"
                + "  log(document.getElementById('emptyNode').lastChild);\n"
                + "}\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='doTest()'>\n"
                + "  <div id='myNode'>hello world<span>Child Node</span></div>\n"
                + "  <div id='onlyTextNode'>hello</div>\n"
                + "  <div id='emptyNode'></div>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("true")
    public void hasChildNodes_true() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function doTest() {\n"
                + "  log(document.getElementById('myNode').hasChildNodes());\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='doTest()'>\n"
                + "<p id='myNode'>hello world<span>Child Node</span></p>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("false")
    public void hasChildNodes_false() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function doTest() {\n"
                + "  log(document.getElementById('myNode').hasChildNodes());\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='doTest()'>\n"
                + "<p id='myNode'></p>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "function", "3"})
    public void remove() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='div1'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var div1 = document.getElementById('div1');\n"
            + "try {\n"
            + "  log(document.body.childNodes.length);\n"
            + "  log(typeof div1.remove);\n"
            + "  div1.remove();\n"
            + "  log(document.body.childNodes.length);\n"
            + "}\n"
            + "catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for removeChild.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void removeChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var form = document.forms['form1'];\n"
            + "  var div = form.firstChild;\n"
            + "  var removedDiv = form.removeChild(div);\n"
            + "  log(div==removedDiv);\n"
            + "  log(form.firstChild == null);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<form name='form1'><div id='formChild'/></form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotFoundError/DOMException")
    public void removeChildSibling() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var div1 = document.getElementById('div1');\n"
            + "  var div2 = document.getElementById('div2');\n"
            + "  try {\n"
            + "    div1.removeChild(div2);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"
            + "  <div id='div1'></div>\n"
            + "  <div id='div2'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for replaceChild.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true"})
    public void replaceChild_Normal() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var form = document.forms['form1'];\n"
            + "  var div1 = form.firstChild;\n"
            + "  var div2 = document.getElementById('newChild');\n"
            + "  var removedDiv = form.replaceChild(div2,div1);\n"
            + "  log(div1 == removedDiv);\n"
            + "  log(form.firstChild == div2);\n"
            + "  var newDiv = document.createElement('div');\n"
            + "  form.replaceChild(newDiv, div2);\n"
            + "  log(form.firstChild == newDiv);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<form name='form1'><div id='formChild'/></form>\n"
            + "</body><div id='newChild'/></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The common browsers always return node names in uppercase. Test this.
     * @throws Exception on test failure
     */
    @Test
    @Alerts("DIV")
    public void nodeNameIsUppercase() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function doTest() {\n"
                + "  log(document.getElementById('myNode').nodeName);\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='doTest()'>\n"
                + "<div id='myNode'>hello world<span>Child Node</span></div>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"2", "SPAN", "2", "#text", "H1", "H2"})
    public void getChildNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var aNode = document.getElementById('myNode');\n"
            + "  log(aNode.childNodes.length);\n"
            + "  log(aNode.childNodes[0].nodeName);\n"
            + "  log(aNode.childNodes[0].childNodes.length);\n"
            + "  log(aNode.childNodes[0].childNodes[0].nodeName);\n"
            + "  log(aNode.childNodes[0].childNodes[1].nodeName);\n"
            + "  log(aNode.childNodes[1].nodeName);\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "<div id='myNode'><span>Child Node 1-A"
            + "<h1>Child Node 1-B</h1></span>"
            + "<h2>Child Node 2-A</h2></div>"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"nb nodes: 2", "8", "1"})
    public void childNodes_Comments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head>\n"
            + "<body><!-- comment --><script>\n"
            + LOG_TITLE_FUNCTION
            + "var nodes = document.body.childNodes;\n"
            + "log('nb nodes: ' + nodes.length);\n"
            + "for (var i = 0; i < nodes.length; i++)\n"
            + "  log(nodes[i].nodeType);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"length: 5",
        "tempNode.name: undefined", "tempNode.name: input1", "tempNode.name: undefined",
        "tempNode.name: input2", "tempNode.name: undefined"})
    public void getChildNodesProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var testForm = document.getElementById('testForm');\n"
            + "  var childNodes = testForm.childNodes;\n"
            + "  var length = childNodes.length;\n"
            + "  log('length: ' + length);\n"
            + "  for (var i = 0; i < length; i++) {\n"
            + "    var tempNode = childNodes.item(i);\n"
            + "    log('tempNode.name: ' + tempNode.name);\n"
            + "  }\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='doTest()'>\n"
            + "<form name='testForm' id='testForm'>foo\n" // some text, because IE doesn't see "\n" as a text node here
            + "<input type='hidden' name='input1' value='1'>\n"
            + "<input type='hidden' name='input2' value='2'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The common browsers always return node names in uppercase. Test this.
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"document: 9", "document.body: 1", "body child 1: 3", "body child 2: 8"})
    public void nodeType() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function doTest() {\n"
                + "  log('document: ' + document.nodeType);\n"
                + "  log('document.body: ' + document.body.nodeType);\n"
                + "  log('body child 1: ' + document.body.childNodes[0].nodeType);\n"
                + "  log('body child 2: ' + document.body.childNodes[1].nodeType);\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='doTest()'>\n"
                + "some text<!-- some comment -->\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for bug 1716129.
     * @throws Exception on test failure
     */
    @Test
    @Alerts("TypeError")
    public void attachEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var oField = document.getElementById('div1');\n"
            + "  try {\n"
            + "    oField.attachEvent('onclick', foo1);\n"
            + "    oField.attachEvent('onclick', foo2);\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "function foo1() {log('in foo1');}\n"
            + "function foo2() {log('in foo2');}\n"
            + "</script></head><body onload='test()'>\n"
            + "<div id='div1'>bla</div>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, getExpectedAlerts());

        driver.findElement(By.id("div1")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }


    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void isEqualNodeSame() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var list1 = document.getElementById('list1');\n"
                + "    log(list1.isEqualNode(list1));\n"
                + "\n"
                + "  }\n"
                + "</script></head>\n"
                + "<body onload='test()'>\n"
                + "  <ul id='list1'>\n"
                + "    <li>foo</li>\n"
                + "    <li>bar</li>\n"
                + "  </ul>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void isEqualNodeNull() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var list1 = document.getElementById('list1');\n"
                + "    log(list1.isEqualNode(null));\n"
                + "    log(list1.isEqualNode(undefined));\n"
                + "  }\n"
                + "</script></head>\n"
                + "<body onload='test()'>\n"
                + "  <ul id='list1'>\n"
                + "    <li>foo</li>\n"
                + "    <li>bar</li>\n"
                + "  </ul>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "false", "true", "true", "false", "false", "false", "true"})
    public void isEqualNodeEmpty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var list1 = document.getElementById('list1');\n"
                + "    var list1 = document.getElementById('list2');\n"

                + "    log(list1.isEqualNode(list1));\n"
                + "    log(list1.isEqualNode(list2));\n"
                + "    log(list1.isEqualNode(list3));\n"

                + "    log(list2.isEqualNode(list1));\n"
                + "    log(list2.isEqualNode(list2));\n"
                + "    log(list2.isEqualNode(list3));\n"

                + "    log(list3.isEqualNode(list1));\n"
                + "    log(list3.isEqualNode(list2));\n"
                + "    log(list3.isEqualNode(list3));\n"
                + "  }\n"
                + "</script></head>\n"
                + "<body onload='test()'>\n"
                + "  <ul id='list1'>\n"
                + "  </ul>\n"
                + "  <ul id='list2'>\n"
                + "  </ul>\n"
                + "  <ul id='list3'>\n"
                + "    <li>foo</li>\n"
                + "    <li>bar</li>\n"
                + "  </ul>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"6", "false", "true", "false", "false", "false",
             "true", "false", "false", "false", "false",
             "false", "true", "false", "false", "false",
             "false", "false", "true", "false", "false",
             "false", "false", "false", "true", "false",
             "false", "false", "false", "false", "true"})
    public void isEqualNodeAttr() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var nodes = document.getElementsByClassName('test');\n"
                + "    log(nodes.length);\n"

                + "    log(nodes[0].isEqualNode(nodes[1]));\n"
                + "    log(nodes[0].isEqualNode(nodes[2]));\n"
                + "    log(nodes[0].isEqualNode(nodes[3]));\n"
                + "    log(nodes[0].isEqualNode(nodes[4]));\n"
                + "    log(nodes[0].isEqualNode(nodes[5]));\n"

                + "    log(nodes[1].isEqualNode(nodes[1]));\n"
                + "    log(nodes[1].isEqualNode(nodes[2]));\n"
                + "    log(nodes[1].isEqualNode(nodes[3]));\n"
                + "    log(nodes[1].isEqualNode(nodes[4]));\n"
                + "    log(nodes[1].isEqualNode(nodes[5]));\n"

                + "    log(nodes[2].isEqualNode(nodes[1]));\n"
                + "    log(nodes[2].isEqualNode(nodes[2]));\n"
                + "    log(nodes[2].isEqualNode(nodes[3]));\n"
                + "    log(nodes[2].isEqualNode(nodes[4]));\n"
                + "    log(nodes[2].isEqualNode(nodes[5]));\n"

                + "    log(nodes[3].isEqualNode(nodes[1]));\n"
                + "    log(nodes[3].isEqualNode(nodes[2]));\n"
                + "    log(nodes[3].isEqualNode(nodes[3]));\n"
                + "    log(nodes[3].isEqualNode(nodes[4]));\n"
                + "    log(nodes[3].isEqualNode(nodes[5]));\n"

                + "    log(nodes[4].isEqualNode(nodes[1]));\n"
                + "    log(nodes[4].isEqualNode(nodes[2]));\n"
                + "    log(nodes[4].isEqualNode(nodes[3]));\n"
                + "    log(nodes[4].isEqualNode(nodes[4]));\n"
                + "    log(nodes[4].isEqualNode(nodes[5]));\n"

                + "    log(nodes[5].isEqualNode(nodes[1]));\n"
                + "    log(nodes[5].isEqualNode(nodes[2]));\n"
                + "    log(nodes[5].isEqualNode(nodes[3]));\n"
                + "    log(nodes[5].isEqualNode(nodes[4]));\n"
                + "    log(nodes[5].isEqualNode(nodes[5]));\n"
                + "  }\n"
                + "</script></head>\n"
                + "<body onload='test()'>\n"
                + "  <ul class='test'>\n"
                + "    <li>foo</li>\n"
                + "    <li>bar</li>\n"
                + "  </ul>\n"
                + "  <ul class='test'>\n"
                + "    <li>foo</li>     \n"
                + "    <li>bar</li>\n"
                + "  </ul>\n"
                + "  <ul class='test'>\n"
                + "    <li>foo</li>\n"
                + "    <li>bar</li>\n"
                + "  </ul>\n"
                + "  <ul class='test'>\n"
                + "    <li>foo</li>\n"
                + "\n"
                + "    <li>bar</li>\n"
                + "  </ul>\n"
                + "  <ul class='test'>\n"
                + "    <li>foo</li>\n"
                + "    <li>bar</li>\n"
                + "    <li></li>\n"
                + "  </ul>\n"
                + "  <ul class='test'>\n"
                + "    <li>foobar</li>\n"
                + "    <li></li>\n"
                + "  </ul>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void isSameNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d1 = document.getElementById('div1');\n"
            + "    var d2 = document.getElementById('div2');\n"
            + "    try {\n"
            + "      log(d1.isSameNode(d1));\n"
            + "      log(d1.isSameNode(d2));\n"
            + "    } catch(e) {\n"
            + "      log('isSameNode not supported');\n"
            + "    }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<div id='div1'/>\n"
            + "<div id='div2'/>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Test element.appendChild: If the parent has a null parentNode,
     * IE creates a DocumentFragment be the parent's parentNode.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void appendChild_parentNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.createElement('div');\n"
            + "    var div2 = document.createElement('div');\n"
            + "    log(div1.parentNode);\n"
            + "    div1.appendChild(div2);\n"
            + "    if(div1.parentNode)\n"
            + "      log(div1.parentNode.nodeName);\n"
            + "    else\n"
            + "      log(div1.parentNode);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The HTML node can't be inserted anywhere else!
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "HierarchyRequestError/DOMException", "1",
             "HierarchyRequestError/DOMException", "1", "HierarchyRequestError/DOMException", "1"})
    public void append_insert_html_node() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var htmlNode = document.documentElement;\n"
            + "  var body = document.body;\n"
            + "  log(body.childNodes.length);\n"
            + "  try { body.appendChild(htmlNode); } catch(e) { logEx(e); }\n"
            + "  log(body.childNodes.length);\n"
            + "  try { body.insertBefore(htmlNode, body.firstChild); } catch(e) { logEx(e); }\n"
            + "  log(body.childNodes.length);\n"
            + "  try { body.replaceChild(htmlNode, body.firstChild); } catch(e) { logEx(e); }\n"
            + "  log(body.childNodes.length);\n"
            + "}\n"
            + "</script></head><body onload='test()'><span>hi</span></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void appendChild_of_DocumentFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var fragment = document.createDocumentFragment();\n"
            + "    var div1 = document.createElement('div');\n"
            + "    div1.id = 'div1';\n"
            + "    var div2 = document.createElement('div');\n"
            + "    div2.id = 'div2';\n"
            + "    fragment.appendChild(div1);\n"
            + "    fragment.appendChild(div2);\n"
            + "    var div = document.getElementById('myDiv');\n"
            + "    div.appendChild(fragment);\n"
            + "    log(div.childNodes.length);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<div id='myDiv'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "3", "3", "3", "3", "3", "3", "3"})
    public void nodePrototype() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      log(document.body.TEXT_NODE);\n"
            + "      log(Node.TEXT_NODE);\n"
            + "      document.body.TEXT_NODE = 123;\n"
            + "      log(document.body.TEXT_NODE);\n"
            + "      log(Node.TEXT_NODE);\n"
            + "      Node.TEXT_NODE = 456;\n"
            + "      log(document.body.TEXT_NODE);\n"
            + "      log(Node.TEXT_NODE);\n"
            + "      delete Node.TEXT_NODE;\n"
            + "      delete document.body.TEXT_NODE;\n"
            + "      log(document.body.TEXT_NODE);\n"
            + "      log(Node.TEXT_NODE);\n"
            + "    } catch(e) {\n"
            + "      log('not supported');\n"
            + "    }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<div id=\"myDiv2\"></div><div id=\"myDiv3\"></div>", "myDiv2",
             "<div>one</div><div>two</div><div id=\"myDiv3\"></div>"})
    public void replaceChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      var element = document.getElementById('myDiv2');\n"
            + "      var range = element.ownerDocument.createRange();\n"
            + "      range.setStartAfter(element);\n"
            + "      var fragment = range.createContextualFragment('<div>one</div><div>two</div>');\n"
            + "      var parent = element.parentNode;\n"
            + "      log(parent.innerHTML);\n"
            + "      log(parent.replaceChild(fragment, parent.firstChild).id);\n"
            + "      log(parent.innerHTML);\n"
            + "    } catch(e) { logEx(e); }\n"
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
    @Alerts({"<div id=\"myDiv2\"></div><div id=\"myDiv3\"></div>", "myDiv2",
             "<div id=\"myDiv3\"></div>"})
    public void replaceChild_EmptyDocumentFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var element = document.getElementById('myDiv2');\n"
            + "    try {\n"
            + "      var range = element.ownerDocument.createRange();\n"
            + "      range.setStartAfter(element);\n"
            + "      var fragment = range.createContextualFragment('');\n"
            + "      var parent = element.parentNode;\n"
            + "      log(parent.innerHTML);\n"
            + "      log(parent.replaceChild(fragment, parent.firstChild).id);\n"
            + "      log(parent.innerHTML);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myDiv'><div id='myDiv2'></div><div id='myDiv3'></div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that listeners are copied only for IE.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("in click")
    public void cloneNode_copiesListenerOnlyForIE() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function go() {\n"
            + "      var node = document.createElement('button');\n"
            + "      var f = function() { log('in click') };\n"
            + "      if (node.attachEvent)\n"
            + "        node.attachEvent('onclick', f);\n"
            + "      else\n"
            + "        node.addEventListener('click', f, true);\n"
            + "      document.body.appendChild(node);\n"
            + "      node.click();\n"
            + "      var clone = node.cloneNode(true);\n"
            + "      document.body.appendChild(clone);\n"
            + "      clone.click();\n"
            + "      var div = document.createElement('div');\n"
            + "      div.appendChild(node);\n"
            + "      var cloneDiv = div.cloneNode(true);\n"
            + "      document.body.appendChild(cloneDiv);\n"
            + "      cloneDiv.firstChild.click();\n"
            + "    }\n"
            + "  </script>\n"
            + "  </head>\n"
            + "  <body onload='go()'>\n"
            + "    <div id='foo'></div>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "2", "4", "8", "16", "32"})
    public void documentPositionConstants() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      log(document.body.DOCUMENT_POSITION_DISCONNECTED);\n"
            + "      log(Node.DOCUMENT_POSITION_DISCONNECTED);\n"
            + "      log(Node.DOCUMENT_POSITION_PRECEDING);\n"
            + "      log(Node.DOCUMENT_POSITION_FOLLOWING);\n"
            + "      log(Node.DOCUMENT_POSITION_CONTAINS);\n"
            + "      log(Node.DOCUMENT_POSITION_CONTAINED_BY);\n"
            + "      log(Node.DOCUMENT_POSITION_IMPLEMENTATION_SPECIFIC);\n"
            + "    } catch(e) {\n"
            + "      log('not supported');\n"
            + "    }\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "20", "20", "4", "10", "10", "2", "20", "TypeError"})
    public void compareDocumentPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div1 = document.getElementById('div1');\n"
            + "  var div2 = document.getElementById('div2');\n"
            + "  var div3 = document.getElementById('div3');\n"
            + "  if (!div1.compareDocumentPosition) { log('compareDocumentPosition not available'); return }\n"

            + "  log(div1.compareDocumentPosition(div1));\n"
            + "  log(div1.compareDocumentPosition(div2));\n"
            + "  log(div1.compareDocumentPosition(div3));\n"
            + "  log(div1.compareDocumentPosition(div4));\n"
            + "  log(div2.compareDocumentPosition(div1));\n"
            + "  log(div3.compareDocumentPosition(div1));\n"
            + "  log(div4.compareDocumentPosition(div1));\n"
            + "  log(div2.compareDocumentPosition(div3));\n"
            + "  try {\n"
            + "    log(div2.compareDocumentPosition({}));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script></head><body onload='test()'>\n"
            + "<div id='div1'>\n"
            + "  <div id='div2'>\n"
            + "    <div id='div3'>\n"
            + "    </div>\n"
            + "  </div>\n"
            + "</div>\n"
            + "<div id='div4'>\n"
            + "</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "16"})
    public void compareDocumentPosition2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.createElement('div');\n"
            + "    var childDiv = document.createElement('div');\n"
            + "    try {\n"
            + "      log(div.compareDocumentPosition(childDiv) & Node.DOCUMENT_POSITION_CONTAINED_BY);\n"
            + "      div.appendChild(childDiv);\n"
            + "      log(div.compareDocumentPosition(childDiv) & Node.DOCUMENT_POSITION_CONTAINED_BY);\n"
            + "    } catch(e) {logEx(e);}\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "37", "35"})
    public void compareDocumentPositionFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    let range = document.createRange();\n"
            + "    let documentFragment1 = range.createContextualFragment(\"<div id='d1'></div>\");\n"
            + "    let div1 = documentFragment1.getElementById('d1');\n"
            + "    let documentFragment2 = range.createContextualFragment(\"<div id='d2'></div>\");\n"
            + "    let div2 = documentFragment2.getElementById('d2');\n"

            + "    log(documentFragment1 === documentFragment2);\n"
            + "    let cmp1 = div1.compareDocumentPosition(div2);\n"
            + "    let cmp2 = div2.compareDocumentPosition(div1);\n"
            // spec only likes to have a consistent order
            + "    if (cmp1 > cmp2) { log(cmp1); log(cmp2); } else { log(cmp2); log(cmp1); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bk")
    public void prefix() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var text = \"<bk:book xmlns:bk='urn:loc.gov:books'></bk:book>\";\n"
            + "  var doc = " + callLoadXMLDocumentFromString("text") + ";\n"
            + "  log(doc.documentElement.prefix);\n"
            + "}\n"
            + LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<root><![CDATA[abc]]><![CDATA[def]]></root>")
    public void xml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = document.implementation.createDocument('', '', null);\n"
            + "    var root = doc.appendChild(doc.createElement('root'));\n"
            + "    var cdata = root.appendChild(doc.createCDATASection('abcdef'));\n"
            + "    cdata.splitText(3);\n"
            + "    log(" + callSerializeXMLDocumentToString("doc") + ");\n"
            + "  }\n"
            + SERIALIZE_XML_DOCUMENT_TO_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test to verify that insertBefore correctly appends
     * the new child object when the reference child object is null.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "SPAN"})
    public void insertBefore_nullRef() throws Exception {
        insertBefore("aNode.insertBefore(newNode, null);");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotFoundError/DOMException")
    public void insertBefore_myself() throws Exception {
        insertBefore("aNode.insertBefore(newNode, newNode);");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotFoundError/DOMException")
    public void insertBefore_sibling() throws Exception {
        insertBefore("aNode.insertBefore(newNode, siblingNode);");
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("done")
    public void insertBefore_undefinedRef() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function doTest() {\n"
                + "  try {\n"
                + "    var e = document.createElement('div');\n"
                + "    e.innerHTML = 'new element';\n"
                + "    document.body.insertBefore(e, undefined);\n"
                + "    log('done');"
                + "  } catch(e) {logEx(e);}\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='doTest()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test to verify that insertBefore correctly appends
     * the new child object when the reference child object is null.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void insertBefore_noArgs() throws Exception {
        insertBefore("aNode.insertBefore();");
    }

    /**
     * Regression test to verify that insertBefore correctly appends
     * the new child object when the reference child object is null.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void insertBefore_noSecondArg() throws Exception {
        insertBefore("aNode.insertBefore(newNode);");
    }

    /**
     * @throws Exception if the test fails
     */
    private void insertBefore(final String insertJSLine) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var newNode = document.createElement('span');\n"
            + "      var siblingNode = document.getElementById('sibingNode');\n"
            + "      var aNode = document.getElementById('myNode');\n"
            + "      try {\n"
            + insertJSLine
            + "        log(aNode.childNodes.length);\n"
            + "        log(aNode.childNodes[2].nodeName);\n"
            + "      }\n"
            + "      catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "<div id='myNode'><span>Child Node 1-A</span><h1>Child Node 2-A</h1></div>\n"
            + "<h2 id='sibingNode'>Sibling</h2>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test to verify that insertBefore correctly appends
     * the new child object when the reference child object is null.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "SPAN"})
    public void insertBeforeFragment_nullRef() throws Exception {
        insertBeforeFragment("aNode.insertBefore(fragment, null);");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotFoundError/DOMException")
    public void insertBeforeFragment_myself() throws Exception {
        insertBeforeFragment("aNode.insertBefore(fragment, fragment);");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void insertBeforeFragment_sibling() throws Exception {
        insertBeforeFragment("aNode.insertBefore(fragment, siblingNode);");
    }

    /**
     * Regression test to verify that insertBefore correctly appends
     * the new child object when the reference child object is null.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void insertBeforeFragment_noSecondArg() throws Exception {
        insertBeforeFragment("aNode.insertBefore(fragment);");
    }

    /**
     * @throws Exception if the test fails
     */
    private void insertBeforeFragment(final String insertJSLine) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function doTest() {\n"
            + "      var fragment = document.createDocumentFragment('span');\n"
            + "      fragment.appendChild(document.createElement('span'));\n"
            + "      var aNode = document.getElementById('myNode');\n"
            + "      try {\n"
            + insertJSLine
            + "        log(aNode.childNodes.length);\n"
            + "        log(aNode.childNodes[2].nodeName);\n"
            + "      }\n"
            + "      catch(e) { logEx(e); }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "<div id='myNode'><h6>Child Node 1-A</h6><h1>Child Node 2-A</h1></div>\n"
            + "<h2 id='sibingNode'>Sibling</h2>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test element.appendChild: If the parent has a null parentNode,
     * IE creates a DocumentFragment be the parent's parentNode.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void insertBefore_parentNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.createElement('div');\n"
            + "    var div2 = document.createElement('div');\n"
            + "    log(div1.parentNode);\n"
            + "    div1.insertBefore(div2, null);\n"
            + "    if(div1.parentNode)\n"
            + "      log(div1.parentNode.nodeName);\n"
            + "    else\n"
            + "      log(div1.parentNode);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLTableColElement]")
    public void insertBefore_inTable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var table = document.getElementById('myTable');\n"
            + "  var colGroup = table.insertBefore(document.createElement('colgroup'), null);\n"
            + "  log(colGroup);\n"
            + "}\n"
            + "</script></head><body onload='test()'>\n"
            + "  <table id='myTable'></table>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("TypeError")
    public void insertBefore_newElement() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "function doTest() {\n"
                + "  try {\n"
                + "    var e = document.createElement('div');\n"
                + "    e.innerHTML = 'new element';\n"
                + "    document.body.insertBefore(e);\n"
                + "  } catch(e) {logEx(e);}\n"
                + "}\n"
                + "</script>\n"
                + "</head><body onload='doTest()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "3", "abc", "def", "123456", "true", "0", "2", "123", "456", "1", "true"})
    public void normalize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = document.implementation.createDocument('', '', null);\n"
            + "    var root = doc.appendChild(doc.createElement('root'));\n"
            + "    var cdata = root.appendChild(doc.createCDATASection('abcdef'));\n"
            + "    cdata.splitText(3);\n"
            + "    var text = root.appendChild(doc.createTextNode('123456'));\n"
            + "    text.splitText(3);\n"
            + "    log(root.childNodes.length);\n"
            + "    root.normalize();\n"
            + "    log(root.childNodes.length);\n"
            + "    log(root.childNodes.item(0).data);\n"
            + "    log(root.childNodes.item(1).data);\n"
            + "    log(root.childNodes.item(2).data);\n"
            + "    log(root.childNodes.item(2) == text);\n"
            + "\n"
            + "    var body = document.body;\n"
            + "    log(body.childNodes.length);\n"
            + "    text = body.appendChild(document.createTextNode('123456'));\n"
            + "    text.splitText(3);\n"
            + "    log(body.childNodes.length);\n"
            + "    log(body.childNodes.item(0).nodeValue);\n"
            + "    log(body.childNodes.item(1).nodeValue);\n"
            + "    body.normalize();\n"
            + "    log(body.childNodes.length);\n"
            + "    log(body.childNodes.item(0) == text);\n"
            + "  }\n"
            + "</script></head><body onload='test()'></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Element]", "[object HTMLHtmlElement]"})
    public void parentElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var text = '<hello>hi</hello>';\n"
            + "  var doc = " + callLoadXMLDocumentFromString("text") + ";\n"
            + "  log(doc.documentElement.firstChild.parentElement);\n"
            + "  log(document.body.parentElement);\n"
            + "}\n"
            + LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that {@code normalize()} called on a parent recurses into a child
     * element to merge adjacent text nodes one level down.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "1", "1", "Hello World!", "true"})
    public void normalizeNestedInChildElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var outer = document.getElementById('outer');\n"
            + "    var inner = document.createElement('p');\n"
            + "    inner.id = 'inner';\n"
            + "    outer.appendChild(inner);\n"
            + "    var t1 = inner.appendChild(document.createTextNode('Hello '));\n"
            + "    inner.appendChild(document.createTextNode('World'));\n"
            + "    inner.appendChild(document.createTextNode('!'));\n"
            + "    log(inner.childNodes.length);\n"
            + "    outer.normalize();\n"
            + "    log(outer.childNodes.length);\n"
            + "    log(inner.childNodes.length);\n"
            + "    log(inner.childNodes.item(0).data);\n"
            + "    log(inner.childNodes.item(0) == t1);\n"
            + "  }\n"
            + "</script></head><body onload='test()'><div id='outer'></div></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that {@code normalize()} recurses independently into multiple
     * sibling subtrees, and that element boundaries between them are preserved
     * (no merging across element nodes, and the element count itself doesn't change).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1", "foobar", "1", "baz", "2"})
    public void normalizeAcrossSiblingSubtrees() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var outer = document.getElementById('outer');\n"
            + "    var p1 = document.getElementById('p1');\n"
            + "    var p2 = document.getElementById('p2');\n"
            + "    p1.appendChild(document.createTextNode('foo'));\n"
            + "    p1.appendChild(document.createTextNode('bar'));\n"
            + "    p2.appendChild(document.createTextNode('baz'));\n"
            + "    log(outer.childNodes.length);\n"
            + "    outer.normalize();\n"
            + "    log(p1.childNodes.length);\n"
            + "    log(p1.childNodes.item(0).data);\n"
            + "    log(p2.childNodes.length);\n"
            + "    log(p2.childNodes.item(0).data);\n"
            + "    log(outer.childNodes.length);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>"
            + "<div id='outer'><p id='p1'></p><p id='p2'></p></div>"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that {@code normalize()} called on {@code document.body} recurses
     * down through an intermediate element to merge text nodes two levels deep.
     * This is the direct regression case for the non-recursive normalize() bug.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1", "123456", "true"})
    public void normalizeFromBodyTwoLevelsDeep() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var inner = document.getElementById('inner');\n"
            + "    var t1 = inner.appendChild(document.createTextNode('123'));\n"
            + "    inner.appendChild(document.createTextNode('456'));\n"
            + "    log(inner.childNodes.length);\n"
            + "    document.body.normalize();\n"
            + "    log(inner.childNodes.length);\n"
            + "    log(inner.childNodes.item(0).data);\n"
            + "    log(inner.childNodes.item(0) == t1);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>"
            + "<div id='outer'><p id='inner'></p></div>"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"hi", "undefined", "abcd", "undefined"})
    public void attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var text = '<hello>hi</hello>';\n"
            + "  var doc = " + callLoadXMLDocumentFromString("text") + ";\n"
            + "  var node = doc.documentElement.firstChild;\n"
            + "  log(node.nodeValue);\n"
            + "  log(node.attributes);\n"
            + "\n"
            + "  node = document.getElementById('myId').firstChild;\n"
            + "  log(node.nodeValue);\n"
            + "  log(node.attributes);\n"
            + "}\n"
            + LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myId'>abcd</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true"})
    public void addEventListener() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var node = document.createElement('button');\n"
            + "      log(node.addEventListener !== undefined);\n"
            + "      log(node.removeEventListener !== undefined);\n"
            + "    }\n"
            + "  </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void event() throws Exception {
        final String firstHtml = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>First Page</title>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function test() {\n"
            + "    var iframe = document.createElement('iframe');\n"
            + "    document.body.appendChild(iframe);\n"
            + "    iframe.contentWindow.location.replace('" + URL_SECOND + "');\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <input type='button' id='myInput' value='Test me'>\n"
            + "  <div id='myDiv'></div>\n"
            + "</body>\n"
            + "</html>";
        final String secondHtml = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "      var handler = function() {\n"
            + "        log(parent.event);\n"
            + "        parent.document.getElementById('myDiv').style.display = 'none';\n"
            + "        log(parent.event);\n"
            + "      }\n"
            + "      function test() {\n"
            + "        try {\n"
            + "          parent.document.body.attachEvent('onclick', handler);\n"
            + "        } catch(e) { logEx(e) }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        getMockWebConnection().setResponse(URL_SECOND, secondHtml);

        final WebDriver driver = loadPage2(firstHtml);
        verifyWindowName2(Duration.ofMillis(200), driver, getExpectedAlerts());

        driver.findElement(By.id("myInput")).click();
    }

    /**
     * Verifies that attributes belonging to cloned nodes are available via JavaScript.
     * http://sourceforge.net/p/htmlunit/bugs/659/
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("id=bar")
    public void cloneAttributesAvailable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function go() {\n"
            + "      var node = document.getElementById('foo');\n"
            + "      var clone = node.cloneNode(true);\n"
            + "      clone.id = 'bar';\n"
            + "      node.appendChild(clone);\n"
            + "      log(clone.attributes['id'].nodeName + '=' + clone.attributes['id'].nodeValue);\n"
            + "    }\n"
            + "  </script>\n"
            + "  </head>\n"
            + "  <body onload='go()'>\n"
            + "    <div id='foo'></div>\n"
            + "  </body>\n"
            + "</html>";

        final WebDriver driver = loadPageVerifyTitle2(html);

        final WebElement element = driver.findElement(By.id("bar"));
        final String value = element.getAttribute("id");
        assertEquals("bar", value);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("Hello")
    public void setTextContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var foo = document.getElementById('foo');\n"
            + "      foo.textContent = 'Hello';\n"
            + "      if (foo.firstChild) {\n"
            + "        log(foo.firstChild.wholeText);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <span id='foo'></span>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("null")
    public void cloneParent() throws Exception {
        final String html =
              "<!DOCTYPE><html>\n"
            + "  <head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var foo = document.getElementById('foo');\n"
            + "      var clone = foo.cloneNode(true);\n"
            + "      log(clone.parentNode);\n"
            + "      if (clone.parentNode) {\n"
            + "        log(clone.parentNode.URL);\n"
            + "        log(clone.parentNode.nodeType);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <span id='foo'></span>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("<div><span></span>nullundefinedhello<p></p></div>")
    public void before() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var parent = document.createElement('div');\n"
            + "      var child = document.createElement('p');\n"
            + "      parent.appendChild(child);\n"
            + "      var span = document.createElement('span');\n"
            + "      if (child.before) {"
            + "        child.before(span, null, undefined, 'hello');\n"
            + "      }\n"
            + "      log(parent.outerHTML);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("<div><p></p><span></span>nullundefinedhello</div>")
    public void after() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var parent = document.createElement('div');\n"
            + "      var child = document.createElement('p');\n"
            + "      parent.appendChild(child);\n"
            + "      var span = document.createElement('span');\n"
            + "      if (child.after) {"
            + "        child.after(span, null, undefined, 'hello');\n"
            + "      }\n"
            + "      log(parent.outerHTML);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("<div><span></span>nullundefinedhello</div>")
    public void replaceWith() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var parent = document.createElement('div');\n"
            + "      var child = document.createElement('p');\n"
            + "      parent.appendChild(child);\n"
            + "      var span = document.createElement('span');\n"
            + "      if (child.replaceWith) {"
            + "        child.replaceWith(span, null, undefined, 'hello');\n"
            + "      }\n"
            + "      log(parent.outerHTML);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "§§URL§§second"})
    public void eventListener() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function clicking1() {\n"
            + "    log(1);\n"
            + "  }\n"
            + "  function clicking2() {\n"
            + "    log(2);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var e = document.getElementById('myAnchor');\n"
            + "    e.addEventListener('click', clicking1, false);\n"
            + "    e.addEventListener('click', clicking2, false);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <a href='second' id='myAnchor'>Click me</a>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(DOCTYPE_HTML + "<html><body>Test</body></html>");
        expandExpectedAlertsVariables(URL_FIRST);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("myAnchor")).click();
        verifyWindowName2(driver, ArrayUtils.subarray(getExpectedAlerts(), 0, 2));

        assertEquals(getExpectedAlerts()[2], () -> driver.getCurrentUrl(), Duration.ofMillis(200));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "§§URL§§second"})
    public void eventListener_return_false() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function clicking1() {\n"
            + "    log(1);\n"
            + "  }\n"
            + "  function clicking2() {\n"
            + "    log(2);\n"
            + "    return false;\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var e = document.getElementById('myAnchor');\n"
            + "    e.addEventListener('click', clicking1, false);\n"
            + "    e.addEventListener('click', clicking2, false);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <a href='second' id='myAnchor'>Click me</a>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(DOCTYPE_HTML + "<html><body>Test</body></html>");
        expandExpectedAlertsVariables(URL_FIRST);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("myAnchor")).click();
        verifyWindowName2(driver, ArrayUtils.subarray(getExpectedAlerts(), 0, 2));

        assertEquals(getExpectedAlerts()[2], () -> driver.getCurrentUrl(), Duration.ofMillis(200));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "§§URL§§"})
    public void eventListener_returnValue_false() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "  function clicking1() {\n"
            + "    log(1);\n"
            + "  }\n"
            + "  function clicking2() {\n"
            + "    log(2);\n"
            + "    if (window.event)\n"
            + "      window.event.returnValue = false;\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var e = document.getElementById('myAnchor');\n"
            + "    e.addEventListener('click', clicking1, false);\n"
            + "    e.addEventListener('click', clicking2, false);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <a href='second' id='myAnchor'>Click me</a>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(DOCTYPE_HTML + "<html><body>Test</body></html>");
        expandExpectedAlertsVariables(URL_FIRST);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("myAnchor")).click();
        verifyWindowName2(driver, ArrayUtils.subarray(getExpectedAlerts(), 0, 2));

        assertEquals(getExpectedAlerts()[2], () -> driver.getCurrentUrl(), Duration.ofMillis(200));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null", "null", "null", "null", "null", "null"})
    public void lookupPrefix() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "  <div id='tester'>abcd</div>\n"
            + "<script>\n"
            + "  var e = document.getElementById('tester');\n"

            + "  log(e.lookupPrefix('http://www.w3.org/1999/xhtml'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/2000/svg'));\n"
            + "  log(e.lookupPrefix('https://www.w3.org/1999/xlink'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/XML/1998/namespace'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/TR/html4/'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/1998/Math/MathML'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/2000/xmlns/'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null", "null", "null", "null", "null", "null"})
    public void lookupPrefixXhtml() throws Exception {
        final String html
            = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            + "<!DOCTYPE html PUBLIC \n"
            + "  \"-//W3C//DTD XHTML 1.0 Strict//EN\" \n"
            + "  \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">\n"
            + "<html xmlns='http://www.w3.org/1999/xhtml' xmlns:xhtml='http://www.w3.org/1999/xhtml'>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "  <div id='tester'>abcd</div>\n"
            + "<script>\n"
            + "  var e = document.getElementById('tester');\n"

            + "  log(e.lookupPrefix('http://www.w3.org/1999/xhtml'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/2000/svg'));\n"
            + "  log(e.lookupPrefix('https://www.w3.org/1999/xlink'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/XML/1998/namespace'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/TR/html4/'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/1998/Math/MathML'));\n"
            + "  log(e.lookupPrefix('http://www.w3.org/2000/xmlns/'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"c", "null", "x", "null", "null", "null", "null", "null", "null", "null"})
    public void lookupPrefixXml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  function tester(xml) {\n"
            + "    var xmlDoc = xml.responseXML;\n"
            + "    var x = xmlDoc.getElementsByTagName('book')[0];\n"
            + "    var y = xmlDoc.getElementsByTagName('book')[1];\n"

            + "    log(x.lookupPrefix('https://www.w3schools.com/children/'));\n"
            + "    log(y.lookupPrefix('https://www.w3schools.com/children/'));\n"
            + "    log(y.lookupPrefix('https://www.w3schools.com/xml/'));\n"

            + "    log(x.lookupPrefix('http://www.w3.org/1999/xhtml'));\n"
            + "    log(x.lookupPrefix('http://www.w3.org/2000/svg'));\n"
            + "    log(x.lookupPrefix('https://www.w3.org/1999/xlink'));\n"
            + "    log(x.lookupPrefix('http://www.w3.org/XML/1998/namespace'));\n"
            + "    log(x.lookupPrefix('http://www.w3.org/TR/html4/'));\n"
            + "    log(x.lookupPrefix('http://www.w3.org/1998/Math/MathML'));\n"
            + "    log(x.lookupPrefix('http://www.w3.org/2000/xmlns/'));\n"

            + "  }"

            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.onreadystatechange = function() {\n"
            + "    if (this.readyState == 4 && this.status == 200) {\n"
            + "      tester(this);\n"
            + "    }\n"
            + "  };\n"
            + "  xhr.open('GET', '" + URL_SECOND + "', true);\n"
            + "  xhr.send();\n"
            + "</script>\n"
            + "</body></html>\n";

        final String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<bookstore>\n"
                + "<book xmlns:c=\"https://www.w3schools.com/children/\" category=\"children\">\n"
                + "<c:title c:lang=\"en\">Harry Potter</c:title>\n"
                + "<c:author>J K. Rowling</c:author>\n"
                + "<c:year>2005</c:year>\n"
                + "<c:price>29.99</c:price>\n"
                + "</book>\n"
                + "<book xmlns:x=\"https://www.w3schools.com/xml/\" category=\"web\">\n"
                + "<x:title x:lang=\"en\">Learning XML</x:title>\n"
                + "<x:author>Erik T. Ray</x:author>\n"
                + "<x:year>2003</x:year>\n"
                + "<x:price>39.95</x:price>\n"
                + "</book>\n"
                + "</bookstore>";
        getMockWebConnection().setResponse(URL_SECOND, xml, MimeType.APPLICATION_XML);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * Calls appendChild() with arguments that are not nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string:TypeError,true", "object:TypeError,true",
             "null:TypeError,true", "undefined:TypeError,true",
             "number:TypeError,true", "array:TypeError,true",
             "window:TypeError,true", "document:HierarchyRequestError,false",
             "noArg:TypeError,true§1"})
    public void appendChild_invalidArguments() throws Exception {
        invalidArguments(
                "check('string', function() { return d.appendChild('abc'); });\n"
                + "check('object', function() { return d.appendChild({}); });\n"
                + "check('null', function() { return d.appendChild(null); });\n"
                + "check('undefined', function() { return d.appendChild(undefined); });\n"
                + "check('number', function() { return d.appendChild(42); });\n"
                + "check('array', function() { return d.appendChild([document.createElement('p')]); });\n"
                + "check('window', function() { return d.appendChild(window); });\n"
                + "check('document', function() { return d.appendChild(document); });\n"
                + "check('noArg', function() { return d.appendChild(); });\n");
    }

    /**
     * Calls insertBefore() with arguments that are not nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string:TypeError,true", "object:TypeError,true",
             "null:TypeError,true", "undefined:TypeError,true",
             "number:TypeError,true", "refString:TypeError,true",
             "refObject:TypeError,true", "refNotChild:NotFoundError,false", "1"})
    public void insertBefore_invalidArguments() throws Exception {
        invalidArguments(
                "check('string', function() { return d.insertBefore('abc', null); });\n"
                + "check('object', function() { return d.insertBefore({}, null); });\n"
                + "check('null', function() { return d.insertBefore(null, null); });\n"
                + "check('undefined', function() { return d.insertBefore(undefined, c); });\n"
                + "check('number', function() { return d.insertBefore(42, c); });\n"
                + "check('refString', function() { return d.insertBefore(document.createElement('p'), 'abc'); });\n"
                + "check('refObject', function() { return d.insertBefore(document.createElement('p'), {}); });\n"
                + "check('refNotChild', function() { "
                        + "return d.insertBefore(document.createElement('p'), document.body); });\n");
    }

    /**
     * Calls replaceChild() with arguments that are not nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string:TypeError,true", "object:TypeError,true", "null:TypeError,true",
             "oldString:TypeError,true", "oldNull:TypeError,true", "oldNotChild:NotFoundError,false",
             "oneArg:TypeError,true", "noArg:TypeError,true", "1"})
    public void replaceChild_invalidArguments() throws Exception {
        invalidArguments(
                "check('string', function() { return d.replaceChild('abc', c); });\n"
                + "check('object', function() { return d.replaceChild({}, c); });\n"
                + "check('null', function() { return d.replaceChild(null, c); });\n"
                + "check('oldString', function() { return d.replaceChild(document.createElement('p'), 'abc'); });\n"
                + "check('oldNull', function() { return d.replaceChild(document.createElement('p'), null); });\n"
                + "check('oldNotChild', function() { "
                        + "return d.replaceChild(document.createElement('p'), document.body); });\n"
                + "check('oneArg', function() { return d.replaceChild(document.createElement('p')); });\n"
                + "check('noArg', function() { return d.replaceChild(); });\n");
    }

    /**
     * Calls removeChild() with arguments that are not nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string:TypeError,true", "object:TypeError,true", "null:TypeError,true",
             "undefined:TypeError,true", "notChild:NotFoundError,false", "noArg:TypeError,true", "1"})
    public void removeChild_invalidArguments() throws Exception {
        invalidArguments(
                "check('string', function() { return d.removeChild('abc'); });\n"
                + "check('object', function() { return d.removeChild({}); });\n"
                + "check('null', function() { return d.removeChild(null); });\n"
                + "check('undefined', function() { return d.removeChild(undefined); });\n"
                + "check('notChild', function() { return d.removeChild(document.body); });\n"
                + "check('noArg', function() { return d.removeChild(); });\n");
    }

    /**
     * Runs the given checks for a div (id 'd') with one child (id 'c'); every check
     * logs the result or the name of the exception (and whether it is a TypeError),
     * at the end the number of children of the div is logged.
     */
    private void invalidArguments(final String checks) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<div id='d'><span id='c'></span></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var c = document.getElementById('c');\n"
            + "function check(label, f) {\n"
            + "  try {\n"
            + "    log(label + ':' + f());\n"
            + "  } catch(e) {\n"
            + "    log(label + ':' + e.name + ',' + (e instanceof TypeError));\n"
            + "  }\n"
            + "}\n"
            + checks
            + "log(d.childNodes.length);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"urn:default", "urn:default", "urn:a", "null",
                       "http://www.w3.org/XML/1998/namespace", "http://www.w3.org/2000/xmlns/",
                       "null", "a", "null", "a", "b", "urn:b", "true", "false",
                       "false", "null", "true", "a", "urn:a", "true"},
            FF = {"urn:default", "urn:default", "urn:a", "null",
                  "http://www.w3.org/XML/1998/namespace", "http://www.w3.org/2000/xmlns/",
                  "null", "a", "null", "a", "b", "urn:b", "true", "false",
                  "false", "", "true", "a", "urn:a", "true"},
            FF_ESR = {"urn:default", "urn:default", "urn:a", "null",
                      "http://www.w3.org/XML/1998/namespace", "http://www.w3.org/2000/xmlns/",
                      "null", "a", "null", "a", "b", "urn:b", "true", "false",
                      "false", "", "true", "a", "urn:a", "true"})
    public void lookupNamespaceXml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var xml = '<root xmlns=\"urn:default\" xmlns:a=\"urn:a\"><a:child xmlns:b=\"urn:b\">text'\n"
            + "        + '<none xmlns=\"\"/></a:child></root>';\n"
            + "    var doc = new DOMParser().parseFromString(xml, 'text/xml');\n"
            + "    var root = doc.documentElement;\n"
            + "    var child = root.firstChild;\n"
            + "    log(root.lookupNamespaceURI(null));\n"
            + "    log(root.lookupNamespaceURI(''));\n"
            + "    log(root.lookupNamespaceURI('a'));\n"
            + "    log(root.lookupNamespaceURI('b'));\n"
            + "    log(root.lookupNamespaceURI('xml'));\n"
            + "    log(root.lookupNamespaceURI('xmlns'));\n"
            + "    log(root.lookupPrefix('urn:default'));\n"
            + "    log(root.lookupPrefix('urn:a'));\n"
            + "    log(root.lookupPrefix(null));\n"
            + "    log(child.lookupPrefix('urn:a'));\n"
            + "    log(child.firstChild.lookupPrefix('urn:b'));\n"
            + "    log(child.firstChild.lookupNamespaceURI('b'));\n"
            + "    log(root.isDefaultNamespace('urn:default'));\n"
            + "    log(root.isDefaultNamespace('urn:a'));\n"
            + "    log(root.isDefaultNamespace(null));\n"
            + "    log(child.lastChild.lookupNamespaceURI(undefined));\n"
            + "    log(child.lastChild.isDefaultNamespace(''));\n"
            + "    log(doc.lookupPrefix('urn:a'));\n"
            + "    log(doc.lookupNamespaceURI('a'));\n"
            + "    log(doc.isDefaultNamespace('urn:default'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http://www.w3.org/1999/xhtml", "true", "null", "null",
                       "http://www.w3.org/2000/svg", "false", "null", "null", "true"},
            FF = {"null", "false", "null", "null", "null", "false", "null", "null", "true"},
            FF_ESR = {"null", "false", "null", "null", "null", "false", "null", "null", "true"})
    public void lookupNamespaceHtml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html xmlns:x='urn:x'><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('tester');\n"
            + "    log(div.lookupNamespaceURI(null));\n"
            + "    log(div.isDefaultNamespace('http://www.w3.org/1999/xhtml'));\n"
            + "    log(div.lookupNamespaceURI('x'));\n"
            + "    log(div.lookupPrefix('urn:x'));\n"
            + "    var svg = document.getElementById('svg');\n"
            + "    log(svg.lookupNamespaceURI(null));\n"
            + "    log(svg.isDefaultNamespace('http://www.w3.org/1999/xhtml'));\n"
            + "    var text = document.createTextNode('x');\n"
            + "    log(text.lookupNamespaceURI(null));\n"
            + "    log(document.createDocumentFragment().lookupNamespaceURI('xml'));\n"
            + "    log(text.isDefaultNamespace(null));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='tester'>abcd</div><svg id='svg'></svg></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true,true,true,true", "false,false", "true,true", "false,false", "true,0"})
    public void isConnected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    log([document.isConnected, document.doctype.isConnected, d.isConnected, d.firstChild.isConnected]);\n"
            + "\n"
            + "    var p = document.createElement('p');\n"
            + "    var text = p.appendChild(document.createTextNode('p'));\n"
            + "    log([p.isConnected, text.isConnected]);\n"
            + "    d.appendChild(p);\n"
            + "    log([p.isConnected, text.isConnected]);\n"
            + "    p.remove();\n"
            + "    log([p.isConnected, text.isConnected]);\n"
            + "    d.innerHTML = '';\n"
            + "    log([d.isConnected, d.childNodes.length]);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='d'>text</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false,false", "false,true", "false", "false"})
    public void isConnectedFragmentAndAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var fragment = document.createDocumentFragment();\n"
            + "    var p = fragment.appendChild(document.createElement('p'));\n"
            + "    log([fragment.isConnected, p.isConnected]);\n"
            + "    document.body.appendChild(fragment);\n"
            + "    log([fragment.isConnected, p.isConnected]);\n"
            + "\n"
            + "    log(document.getElementById('d').getAttributeNode('id').isConnected);\n"
            + "    log(document.createAttribute('foo').isConnected);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='d'>text</div>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true,true", "true,true", "false"})
    public void isConnectedOtherDocuments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = document.implementation.createHTMLDocument('title');\n"
            + "    log([doc.isConnected, doc.body.isConnected]);\n"
            + "    var xml = new DOMParser().parseFromString('<a><b/></a>', 'text/xml');\n"
            + "    log([xml.isConnected, xml.documentElement.firstChild.isConnected]);\n"
            + "    log(xml.createElement('c').isConnected);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void isConnectedReadOnly() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.createElement('div');\n"
            + "    div.isConnected = true;\n"
            + "    log(div.isConnected);\n"
            + "    log('isConnected' in Node.prototype);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true", "true", "true"})
    public void illegalInvocation() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function check(f) {\n"
            + "    try {\n"
            + "      log(f());\n"
            + "    } catch(e) { log(e instanceof TypeError); }\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    var p = document.createElement('p');\n"
            + "    check(() => Node.prototype.insertBefore.call({}, p, null));\n"
            + "    check(() => Node.prototype.insertBefore.call(5, p, null));\n"
            + "    check(() => Document.prototype.createExpression.call({}, '//p'));\n"
            + "    check(() => Document.prototype.createProcessingInstruction.call({}, 'a', 'b'));\n"
            + "    check(() => DOMImplementation.prototype.createDocumentType.call({}, 'html', '', ''));\n"
            + "    check(() => XPathEvaluator.prototype.createExpression.call({}, '//p'));\n"
            + "    check(() => DataTransferItemList.prototype.add.call({}, 'a', 'text/plain'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
