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

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for the functions of {@link Node}, {@link Document}, and {@link DocumentFragment} that change or check the
 * tree, especially for moved nodes and wrong arguments.
 *
 * @author Ronald Brill
 */
public class NodeTreeTest extends WebDriverTestCase {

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
     * The node is not a child.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotFoundError/DOMException")
    public void removeGrandchild() throws Exception {
        test("  try {\n"
                + "    var d = element('<p><b>x</b></p>');\n"
                + "    d.removeChild(d.firstChild.firstChild);\n"
                + "    log(d.innerHTML);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The node is not a child.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotFoundError/DOMException")
    public void removeSelf() throws Exception {
        test("  try {\n"
                + "    var d = element('');\n"
                + "    log(d.removeChild(d));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void removeChildNull() throws Exception {
        test("  try {\n"
                + "    log(element('').removeChild(null));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * There is no effect without a parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void afterNoParent() throws Exception {
        test("  var p = element('');\n"
                + "  p.after('x');\n"
                + "  log(p.parentNode);\n");
    }

    /**
     * There is no effect without a parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void beforeNoParent() throws Exception {
        test("  var p = element('');\n"
                + "  p.before('x');\n"
                + "  log(p.parentNode);\n");
    }

    /**
     * There is no effect without a parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void replaceWithNoParent() throws Exception {
        test("  var p = element('');\n"
                + "  p.replaceWith('x');\n"
                + "  log(p.parentNode);\n");
    }

    /**
     * There is no effect without a parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void replaceWithNoParentNoArgs() throws Exception {
        test("  var p = element('');\n"
                + "  p.replaceWith();\n"
                + "  log(p.parentNode);\n");
    }

    /**
     * The next sibling is inserted after the node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<a></a><b></b><i></i>")
    public void afterNext() throws Exception {
        test("  var d = element('<a></a><b></b><i></i>');\n"
                + "  d.firstChild.after(d.childNodes[1]);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * All following siblings are moved.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<a></a><b></b>x<i></i>")
    public void afterNextTwo() throws Exception {
        test("  var d = element('<a></a><b></b><i></i>');\n"
                + "  d.firstChild.after(d.childNodes[1], 'x', d.childNodes[2]);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The node is inserted after itself.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<a></a><b></b>")
    public void afterSelf() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.firstChild.after(d.firstChild);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The previous sibling is moved.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<a></a>x<b></b><i></i>")
    public void beforePrev() throws Exception {
        test("  var d = element('<a></a><b></b><i></i>');\n"
                + "  d.childNodes[1].before(d.firstChild, 'x');\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The node is inserted before itself.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<a></a>x<b></b>")
    public void beforeSelf() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.childNodes[1].before('x', d.childNodes[1]);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The node is part of the arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("x<a></a>y<b></b>")
    public void replaceWithSelf() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.firstChild.replaceWith('x', d.firstChild, 'y');\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The next sibling is the first argument.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<b></b>y<i></i>")
    public void replaceWithNext() throws Exception {
        test("  var d = element('<a></a><b></b><i></i>');\n"
                + "  d.firstChild.replaceWith(d.childNodes[1], 'y');\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The next sibling is part of the arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("y<b></b>z<i></i>")
    public void replaceWithNext2() throws Exception {
        test("  var d = element('<a></a><b></b><i></i>');\n"
                + "  d.firstChild.replaceWith('y', d.childNodes[1], 'z');\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * All arguments that are not a node are converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("xy<a></a>nullundefined5")
    public void appendMany() throws Exception {
        test("  var d = element('<a></a>');\n"
                + "  d.append('x', text('y'), d.firstChild, null, undefined, 5);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The children change the position.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<b></b><a></a>")
    public void prependOwn() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.prepend(d.lastChild, d.firstChild);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The first child is part of the arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("x<a></a><b></b>")
    public void prependFirst() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.prepend('x', d.firstChild);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * A child is part of the arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<b></b>x")
    public void replaceChildrenOwn() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.replaceChildren(d.lastChild, 'x');\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * All children are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    public void replaceChildrenNone() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.replaceChildren();\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * An ancestor can not be inserted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void appendAncestor() throws Exception {
        test("  try {\n"
                + "    var d = element('<p></p>');\n"
                + "    d.firstChild.append(d);\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * Nothing is changed if one argument is wrong.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError<p><i></i></p>")
    public void appendAncestorAtomic() throws Exception {
        test("  var d = element('<p><i></i></p>');\n"
                + "  try { d.firstChild.append('x', d) } catch(e) { log(e.name + d.innerHTML); }\n");
    }

    /**
     * An ancestor can not be inserted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void appendChildAncestor() throws Exception {
        test("  try {\n"
                + "    var d = element('<p></p>');\n"
                + "    d.firstChild.appendChild(d);\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A node can not be inserted into itself.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void appendChildSelf() throws Exception {
        test("  try {\n"
                + "    var d = element('');\n"
                + "    d.appendChild(d);\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An ancestor can not be inserted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void insertBeforeAncestor() throws Exception {
        test("  try {\n"
                + "    var d = element('<p><b></b></p>');\n"
                + "    d.firstChild.insertBefore(d, d.firstChild.firstChild);\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The reference node is not a child.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotFoundError/DOMException")
    public void insertBeforeNotChild() throws Exception {
        test("  try {\n"
                + "    element('').insertBefore(text('x'), text('y'));\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * There is no change.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<a></a><b></b>")
    public void insertBeforeSelf() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.insertBefore(d.firstChild, d.firstChild);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * An ancestor can not be inserted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void replaceChildAncestor() throws Exception {
        test("  try {\n"
                + "    var d = element('<p><b></b></p>');\n"
                + "    d.firstChild.replaceChild(d, d.firstChild.firstChild);\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * There is no change.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<a></a><b></b>")
    public void replaceChildSelf() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.replaceChild(d.firstChild, d.firstChild);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * All children of the fragment are inserted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<i></i>x<u></u><b></b>")
    public void replaceChildFrag() throws Exception {
        test("  var d = element('<a></a><b></b>');\n"
                + "  d.replaceChild(fragment('<i></i>x<u></u>'), d.firstChild);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * The next sibling is moved.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<b></b><i></i>")
    public void replaceChildNext() throws Exception {
        test("  var d = element('<a></a><b></b><i></i>');\n"
                + "  d.replaceChild(d.childNodes[1], d.firstChild);\n"
                + "  log(d.innerHTML);\n");
    }

    /**
     * A text node has no children.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void textAppendChild() throws Exception {
        test("  try {\n"
                + "    log(text('a').appendChild(text('b')));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A document can not be inserted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void appendChildDocument() throws Exception {
        test("  try {\n"
                + "    log(element('').appendChild(document));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An attribute can not be inserted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void appendChildAttr() throws Exception {
        test("  try {\n"
                + "    log(element('').appendChild(document.createAttribute('a')));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A document has no text nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void docAppendText() throws Exception {
        test("  try {\n"
                + "    log(document.implementation.createHTMLDocument('').appendChild(text('x')));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A document has only one element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void docAppendSecondElement() throws Exception {
        test("  try {\n"
                + "    log(document.implementation.createHTMLDocument('').appendChild(element('')));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A comment is appended to the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void docAppend() throws Exception {
        test("  var d = document.implementation.createHTMLDocument('');\n"
                + "  d.append(d.createComment('c'));\n"
                + "  log(d.childNodes.length);\n");
    }

    /**
     * A document has no text nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void docAppendString() throws Exception {
        test("  try {\n"
                + "    var d = document.implementation.createHTMLDocument('');\n"
                + "    d.append('c');\n"
                + "    log(d.childNodes.length);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * All children of the document are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void docReplaceChildren() throws Exception {
        test("  var d = document.implementation.createHTMLDocument('');\n"
                + "  d.replaceChildren();\n"
                + "  log(d.childNodes.length);\n");
    }

    /**
     * Strings are converted to text nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3cab")
    public void fragAppendString() throws Exception {
        test("  var f = document.createDocumentFragment();\n"
                + "  f.append('a', 'b');\n"
                + "  f.prepend('c');\n"
                + "  log(f.childNodes.length + f.textContent);\n");
    }

    /**
     * The functions for the nodes of an xml document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<r><a/>yx</r>")
    public void xmlAppendString() throws Exception {
        test("  var d = xml('<r><a/></r>');\n"
                + "  d.documentElement.append('x');\n"
                + "  d.documentElement.firstChild.after('y');\n"
                + "  log(new XMLSerializer().serializeToString(d));\n");
    }

    /**
     * The text node is created by the xml document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("xtrue")
    public void xmlFragAppendString() throws Exception {
        test("  var d = xml('<r><a/></r>');\n"
                + "  var f = d.createDocumentFragment();\n"
                + "  f.append('x');\n"
                + "  log(f.textContent + (f.firstChild.ownerDocument === d));\n");
    }

    /**
     * All descendants of a fragment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true,true,true,true,false")
    public void fragContains() throws Exception {
        test("  var f = fragment('<p><b></b></p>x');\n"
                + "  log([f.contains(f), f.contains(f.firstChild), f.contains(f.firstChild.firstChild),\n"
                + "      f.contains(f.lastChild), f.contains(document.body)].join());\n");
    }

    /**
     * The document contains also itself and the doctype.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true,true,false,false,true")
    public void docContains() throws Exception {
        test("  log([document.contains(document), document.contains(document.body),\n"
                + "      document.contains(element('')), document.contains(null),\n"
                + "      document.contains(document.doctype)].join());\n");
    }

    /**
     * Text nodes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true true")
    public void containsText() throws Exception {
        test("  var d = element('x');\n"
                + "  log(d.contains(d.firstChild) + ' ' + d.firstChild.contains(d.firstChild));\n");
    }

    /**
     * The argument is not a node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void containsWrong() throws Exception {
        test("  try {\n"
                + "    log(element('').contains({}));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is undefined.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void containsUndefined() throws Exception {
        test("  log(element('').contains(undefined));\n");
    }

    /**
     * The argument is null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void isEqualNullArg() throws Exception {
        test("  log(element('').isEqualNode(null));\n");
    }

    /**
     * The documents are compared.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true false")
    public void isEqualDoc() throws Exception {
        test("  var a = document.implementation.createHTMLDocument('x'),\n"
                + "      b = document.implementation.createHTMLDocument('x');\n"
                + "  log(a.isEqualNode(b) + ' ' + a.isEqualNode(document));\n");
    }

    /**
     * The namespace and the prefix are compared.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false false")
    public void isEqualNs() throws Exception {
        test("  log(document.createElementNS('a', 'x').isEqualNode(document.createElementNS('b',\n"
                + "      'x')) + ' ' + document.createElementNS('a',\n"
                + "      'p:x').isEqualNode(document.createElementNS('a', 'q:x')));\n");
    }

    /**
     * The prefix of an attribute is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void isEqualAttrNs() throws Exception {
        test("  var a = element(''), b = element('');\n"
                + "  a.setAttributeNS('u', 'p:x', '1');\n"
                + "  b.setAttributeNS('u', 'q:x', '1');\n"
                + "  log(a.isEqualNode(b));\n");
    }

    /**
     * The type and the data are compared.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false true false")
    public void isEqualTextComment() throws Exception {
        test("  log(text('a').isEqualNode(document.createComment('a')) + ' '\n"
                + "      + text('a').isEqualNode(text('a')) + ' ' + text('a').isEqualNode(text('b')));\n");
    }

    /**
     * The data of a cdata section is compared.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 false")
    public void isEqualCdata() throws Exception {
        test("  var d = xml('<r><![CDATA[a]]><![CDATA[b]]></r>');\n"
                + "  var c = d.documentElement.childNodes;\n"
                + "  log(c.length + ' ' + c[0].isEqualNode(c[1]));\n");
    }

    /**
     * The order of the attributes is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true false")
    public void isEqualHtmlTags() throws Exception {
        test("  log(element('<p a=1 b=2>x</p>').isEqualNode(element('<p b=2 a=1>x</p>')) + ' '\n"
                + "      + element('<p>x</p>').isEqualNode(element('<p>y</p>')));\n");
    }

    /**
     * The value undefined is converted to null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"\"")
    public void textContentUndef() throws Exception {
        test("  var d = element('a');\n"
                + "  d.textContent = undefined;\n"
                + "  log(JSON.stringify(d.innerHTML));\n");
    }

    /**
     * All children are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("\"\"0")
    public void textContentNull() throws Exception {
        test("  var d = element('a');\n"
                + "  d.textContent = null;\n"
                + "  log(JSON.stringify(d.innerHTML) + d.childNodes.length);\n");
    }

    /**
     * There is no empty text node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void textContentEmpty() throws Exception {
        test("  var d = element('a');\n"
                + "  d.textContent = '';\n"
                + "  log(d.childNodes.length);\n");
    }

    /**
     * Always null for a document and a doctype.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null null")
    public void textContentDoc() throws Exception {
        test("  log(document.textContent + ' ' + document.doctype.textContent);\n");
    }

    /**
     * The root of a tree that is not part of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true true true")
    public void getRootNode() throws Exception {
        test("  var d = element('<p></p>');\n"
                + "  log((d.firstChild.getRootNode() === d) + ' '\n"
                + "      + (document.body.getRootNode() === document) + ' '\n"
                + "      + (document.getRootNode() === document));\n");
    }

    /**
     * Empty text nodes are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void normalize() throws Exception {
        test("  var d = element('');\n"
                + "  d.append('a', 'b', '', document.createElement('i'), '');\n"
                + "  d.normalize();\n"
                + "  log(d.childNodes.length);\n");
    }

    /**
     * All descendants of the fragment are searched.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("PBnull")
    public void fragById() throws Exception {
        test("  var f = fragment('text<p id=a><b id=c></b></p>');\n"
                + "  log(f.getElementById('a').tagName + f.getElementById('c').tagName\n"
                + "      + f.getElementById('z'));\n");
    }

    /**
     * There is no element with an empty id.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void fragByIdEmpty() throws Exception {
        test("  log(fragment('<p id=a></p>').getElementById(''));\n");
    }

    /**
     * The argument is converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void fragByIdNull() throws Exception {
        test("  log(fragment('<p id=null></p>').getElementById(null).id);\n");
    }

    /**
     * The argument is converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void fragByIdUndef() throws Exception {
        test("  log(fragment('<p id=undefined></p>').getElementById(undefined).id);\n");
    }

    /**
     * The selector functions of a fragment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("B2null")
    public void fragQs() throws Exception {
        test("  var f = fragment('<p><b></b></p>');\n"
                + "  log(f.querySelector('b').tagName + f.querySelectorAll('p,b').length\n"
                + "      + f.querySelector('i'));\n");
    }

    /**
     * The selector is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void fragQsErr() throws Exception {
        test("  try {\n"
                + "    log(fragment('').querySelector('<'));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The selector is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void fragQsaErr() throws Exception {
        test("  try {\n"
                + "    log(fragment('').querySelectorAll('<'));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The selector is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void elQsErr() throws Exception {
        test("  try {\n"
                + "    log(element('').querySelector('<'));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The selector is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void docQsErr() throws Exception {
        test("  try {\n"
                + "    log(document.querySelector('<'));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An empty selector is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void elQsEmpty() throws Exception {
        test("  try {\n"
                + "    log(element('').querySelector(''));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The children are part of the new document also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true true")
    public void adopt() throws Exception {
        test("  var d = document.implementation.createHTMLDocument('');\n"
                + "  var p = element('<b></b>');\n"
                + "  d.body.appendChild(p);\n"
                + "  log((p.ownerDocument === d) + ' ' + (p.firstChild.ownerDocument === d));\n");
    }

    /**
     * The node is removed from the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true nulltrue")
    public void adoptNode() throws Exception {
        test("  var d = document.implementation.createHTMLDocument('');\n"
                + "  var p = element('<b></b>');\n"
                + "  var o = element('');\n"
                + "  o.appendChild(p);\n"
                + "  log((d.adoptNode(p) === p) + ' ' + p.parentNode + (p.ownerDocument === d));\n");
    }

    /**
     * A document can not be adopted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError/DOMException")
    public void adoptDoc() throws Exception {
        test("  try {\n"
                + "    document.adoptNode(document);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A document can not be imported.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError/DOMException")
    public void importDoc() throws Exception {
        test("  try {\n"
                + "    document.importNode(document);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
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
