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
 * Tests for {@link NodeIterator} and {@link TreeWalker}.
 *
 * @author Ronald Brill
 */
public class NodeTraversalTest extends WebDriverTestCase {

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
     * The iterator changes the direction at the end.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DIV,A,B,B,A,DIV1nulltrue")
    public void ni() throws Exception {
        test("  var d = element('<a>t</a><b></b>');\n"
                + "  var i = document.createNodeIterator(d, NodeFilter.SHOW_ELEMENT);\n"
                + "  var r = [];\n"
                + "  var n;\n"
                + "  while (n = i.nextNode()) r.push(n.nodeName);\n"
                + "  while (n = i.previousNode()) r.push(n.nodeName);\n"
                + "  log(r.join() + i.whatToShow + i.filter + (i.root === d));\n");
    }

    /**
     * The current position.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true,true,true,false,A,false,A,true")
    public void niRef() throws Exception {
        test("  var d = element('<a>t</a><b></b>');\n"
                + "  var i = document.createNodeIterator(d);\n"
                + "  var r = [i.referenceNode === d, i.pointerBeforeReferenceNode];\n"
                + "  i.nextNode();\n"
                + "  r.push(i.referenceNode === d, i.pointerBeforeReferenceNode);\n"
                + "  i.nextNode();\n"
                + "  r.push(i.referenceNode.nodeName, i.pointerBeforeReferenceNode);\n"
                + "  i.previousNode();\n"
                + "  r.push(i.referenceNode.nodeName, i.pointerBeforeReferenceNode);\n"
                + "  log(r.join());\n");
    }

    /**
     * The filter is a function, rejected nodes are skipped only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DIV,I,Btrue")
    public void niFilter() throws Exception {
        test("  var f = function(n) { return n.nodeName == 'A' ? NodeFilter.FILTER_REJECT: NodeFilter.FILTER_ACCEPT };\n"
                + "  var i = document.createNodeIterator(element('<a><i></i></a><b></b>'), 1, f);\n"
                + "  var r = [], n;\n"
                + "  while (n = i.nextNode()) r.push(n.nodeName);\n"
                + "  log(r.join() + (i.filter === f));\n");
    }

    /**
     * The filter is an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Btrue")
    public void niFilterObj() throws Exception {
        test("  var f = { acceptNode: function(n) { return n.nodeName == 'B' ? 1: 3 } };\n"
                + "  var i = document.createNodeIterator(element('<a><i></i></a><b></b>'), 1, f);\n"
                + "  log(i.nextNode().nodeName + (i.filter === f));\n");
    }

    /**
     * The function detach() has no effect.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DIV")
    public void niDetach() throws Exception {
        test("  var i = document.createNodeIterator(element('<a></a>'));\n"
                + "  i.detach();\n"
                + "  log(i.nextNode().nodeName);\n");
    }

    /**
     * The root is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void niNull() throws Exception {
        test("  try {\n"
                + "    log(document.createNodeIterator(null));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An exception thrown by the filter.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("RangeError")
    public void niThrow() throws Exception {
        test("  try {\n"
                + "    var i = document.createNodeIterator(element('<a></a>'), 1, function() {\n"
                + "        throw new RangeError('x') });\n"
                + "    log(i.nextNode());\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * All functions of the walker.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("A,I,B,DIV,A,I,,A,B,A1")
    public void tw() throws Exception {
        test("  var d = element('<a>t<i></i></a><b></b>');\n"
                + "  var w = document.createTreeWalker(d, 1);\n"
                + "  var r = [], n;\n"
                + "  while (n = w.nextNode()) r.push(n.nodeName);\n"
                + "  r.push(w.parentNode().nodeName, w.firstChild().nodeName, w.lastChild().nodeName,\n"
                + "      w.nextSibling(), w.parentNode().nodeName, w.nextSibling().nodeName,\n"
                + "      w.previousSibling().nodeName);\n"
                + "  log(r.join() + w.whatToShow);\n");
    }

    /**
     * The filter is a function, the children of rejected nodes are ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Btruenull")
    public void twFilter() throws Exception {
        test("  var f = function(n) { return n.nodeName == 'A' ? NodeFilter.FILTER_REJECT: NodeFilter.FILTER_ACCEPT };\n"
                + "  var w = document.createTreeWalker(element('<a><i></i></a><b></b>'), 1, f);\n"
                + "  var r = [], n;\n"
                + "  while (n = w.nextNode()) r.push(n.nodeName);\n"
                + "  log(r.join() + (w.filter === f) + (document.createTreeWalker(element('')).filter));\n");
    }

    /**
     * The current node can not be null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void twSetNull() throws Exception {
        test("  try {\n"
                + "    var w = document.createTreeWalker(element(''));\n"
                + "    w.currentNode = null;\n"
                + "    log(1);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The current node can be outside of the root.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("BODY")
    public void twSetOther() throws Exception {
        test("  var w = document.createTreeWalker(element(''));\n"
                + "  w.currentNode = document.body;\n"
                + "  log(w.currentNode.tagName);\n");
    }

    /**
     * The root is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void twNull() throws Exception {
        test("  try {\n"
                + "    log(document.createTreeWalker(null));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The root is the topmost node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void twParentRoot() throws Exception {
        test("  var w = document.createTreeWalker(element('<a></a>'));\n"
                + "  log(w.parentNode());\n");
    }

    /**
     * The default is SHOW_ALL.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("4294967295")
    public void twWhat() throws Exception {
        test("  log(document.createTreeWalker(element('')).whatToShow);\n");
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
