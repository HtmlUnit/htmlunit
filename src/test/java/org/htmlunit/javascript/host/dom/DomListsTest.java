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
 * Tests for {@link DOMTokenList} and {@link NodeList}.
 *
 * @author Ronald Brill
 */
public class DomListsTest extends WebDriverTestCase {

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
     * The properties of the list.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2, a b a , a b a ,a,,b,,true,false,false")
    public void tl() throws Exception {
        test("  var d = element('');\n"
                + "  d.className = ' a b a ';\n"
                + "  var l = d.classList;\n"
                + "  log([l.length, l.value, l + '', l.item(0), l.item(5), l[1], l[5], l.contains('a'),\n"
                + "      l.contains(''), l.contains('a b')].join());\n");
    }

    /**
     * The value is normalized.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a b c")
    public void tlAdd() throws Exception {
        test("  var d = element('');\n"
                + "  d.className = ' a b a ';\n"
                + "  d.classList.add('c');\n"
                + "  log(d.className);\n");
    }

    /**
     * The attribute is empty if the last token is removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void tlRemoveAll() throws Exception {
        test("  var d = element('');\n"
                + "  d.className = 'a';\n"
                + "  d.classList.remove('a');\n"
                + "  log(d.hasAttribute('class') + d.className);\n");
    }

    /**
     * The attribute is not created.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void tlRemoveNoAttr() throws Exception {
        test("  var d = element('');\n"
                + "  d.classList.remove('a');\n"
                + "  log(d.hasAttribute('class'));\n");
    }

    /**
     * An empty token is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void tlRemoveErr() throws Exception {
        test("  try {\n"
                + "    element('').classList.remove('');\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A token with whitespace is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidCharacterError/DOMException")
    public void tlRemoveErr2() throws Exception {
        test("  try {\n"
                + "    element('').classList.remove('a b');\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The optional second argument.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true,false,false,true,true,false,")
    public void tlToggle() throws Exception {
        test("  var l = element('').classList;\n"
                + "  log([l.toggle('a'), l.toggle('a'), l.toggle('a', false), l.toggle('a', true),\n"
                + "      l.toggle('a', true), l.toggle('a', undefined), l.value].join());\n");
    }

    /**
     * An empty token is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void tlToggleErr() throws Exception {
        test("  try {\n"
                + "    element('').classList.toggle('');\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The new token is already part of the list.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("truec bfalse")
    public void tlReplace() throws Exception {
        test("  var d = element('');\n"
                + "  d.className = 'a b c';\n"
                + "  log(d.classList.replace('a', 'c') + d.className + d.classList.replace('x', 'y'));\n");
    }

    /**
     * An empty token is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void tlReplaceErr() throws Exception {
        test("  try {\n"
                + "    element('').classList.replace('', 'b');\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * An empty token is checked first.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void tlReplaceErr2() throws Exception {
        test("  try {\n"
                + "    element('').classList.replace('a b', '');\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * There are no supported tokens for the attribute class.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void tlSupports() throws Exception {
        test("  try {\n"
                + "    log(element('').classList.supports('a'));\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The arguments and the this object of the callback.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a,0,true,1,b,1,true,10,a,1,b")
    public void tlForEach() throws Exception {
        test("  var d = element('');\n"
                + "  d.className = 'a b';\n"
                + "  var r = [];\n"
                + "  d.classList.forEach(function(v, k, l) { r.push(v, k, l === d.classList, this.q) },\n"
                + "      { q: 1 });\n"
                + "  log(r.join() + [...d.classList.entries()].join());\n");
    }

    /**
     * The value can be changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("q r")
    public void tlSet() throws Exception {
        test("  var d = element('');\n"
                + "  d.classList = 'x y';\n"
                + "  d.classList.value = 'q r';\n"
                + "  log(d.className);\n");
    }

    /**
     * The keys are the indexes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0,1")
    public void tlKeys() throws Exception {
        test("  var d = element('');\n"
                + "  d.className = 'a b';\n"
                + "  log(Object.keys(d.classList).join());\n");
    }

    /**
     * The arguments and the this object of the callback of a NodeList.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("A,0,2,7,#text,1,2,7")
    public void nlForEach() throws Exception {
        test("  var r = [];\n"
                + "  element('<a></a>b').childNodes.forEach(function(n, i, l) { r.push(n.nodeName, i,\n"
                + "      l.length, this.q) }, { q: 7 });\n"
                + "  log(r.join());\n");
    }

    /**
     * The callback is not a function.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void nlForEachErr() throws Exception {
        test("  try {\n"
                + "    element('<a></a>').childNodes.forEach(5);\n"
                + "    log('no exception');\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The property returns always the same list.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void nlSame() throws Exception {
        test("  var d = element('');\n"
                + "  log(d.childNodes === d.childNodes);\n");
    }

    /**
     * All iterators of a NodeList.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("30,1true")
    public void nlIter() throws Exception {
        test("  var l = element('<a></a>b').childNodes;\n"
                + "  log([...l].length + [...l.entries()][1][0] + [...l.keys()].join()\n"
                + "      + (l.values === l[Symbol.iterator]));\n");
    }

    /**
     * The result of querySelectorAll() is not live.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1A")
    public void stat() throws Exception {
        test("  var d = element('<a></a>');\n"
                + "  var l = d.querySelectorAll('a');\n"
                + "  d.innerHTML = '';\n"
                + "  log(l.length + l[0].nodeName);\n");
    }

    /**
     * The default for the this object of the callback.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true"})
    public void forEachDefaultThis() throws Exception {
        test("  var div = element('<p></p>');\n"
                + "  div.className = 'a';\n"
                + "  div.childNodes.forEach(function() { log(this === window); });\n"
                + "  div.classList.forEach(function() { log(this === window); });\n"
                + "  div.childNodes.forEach(function() { 'use strict'; log(this === undefined); });\n");
    }

    /**
     * The properties return always the same list.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true"})
    public void sameTokenList() throws Exception {
        test("  var div = document.createElement('div');\n"
                + "  log(div.classList === div.classList);\n"
                + "  ['a', 'area', 'link', 'form'].forEach(function(name) {\n"
                + "    var elem = document.createElement(name);\n"
                + "    log(elem.relList === elem.relList);\n"
                + "  });\n");
    }

    /**
     * The property sandbox returns always the same list.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "allow-forms"})
    public void sameSandboxList() throws Exception {
        test("  var frame = document.createElement('iframe');\n"
                + "  log(frame.sandbox === frame.sandbox);\n"
                + "  frame.sandbox.add('allow-forms');\n"
                + "  log(frame.getAttribute('sandbox'));\n");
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
