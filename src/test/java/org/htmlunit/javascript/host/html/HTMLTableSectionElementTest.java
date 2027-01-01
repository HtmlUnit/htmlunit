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
package org.htmlunit.javascript.host.html;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HTMLTableSectionElement}.
 *
 * @author Daniel Gredler
 * @author Frank Danek
 * @author Ronald Brill
 * @author Eduardo Afonso
 */
public class HTMLTableSectionElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "hello", "left", "hi", "right"})
    public void align_thead() throws Exception {
        align("th");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "hello", "left", "hi", "right"})
    public void align_tbody() throws Exception {
        align("tb");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "hello", "left", "hi", "right"})
    public void align_tfoot() throws Exception {
        align("tf");
    }

    private void align(final String id) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var t = document.getElementById('" + id + "');\n"
            + "        log(t.align);\n"
            + "        set(t, 'hello');\n"
            + "        log(t.align);\n"
            + "        set(t, 'left');\n"
            + "        log(t.align);\n"
            + "        set(t, 'hi');\n"
            + "        log(t.align);\n"
            + "        set(t, 'right');\n"
            + "        log(t.align);\n"
            + "      }\n"
            + "      function set(e, value) {\n"
            + "        try {\n"
            + "          e.align = value;\n"
            + "        } catch(e) { logEx(e); }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <table id='t'>\n"
            + "      <thead id='th'/>\n"
            + "      <tbody id='tb'/>\n"
            + "      <tfoot id='tf'/>\n"
            + "    </table>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"top", "baseline", "3", "middle", "8", "BOTtom"})
    public void vAlign_thead() throws Exception {
        vAlign("th");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"top", "baseline", "3", "middle", "8", "BOTtom"})
    public void vAlign_tbody() throws Exception {
        vAlign("tb");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"top", "baseline", "3", "middle", "8", "BOTtom"})
    public void vAlign_tfoot() throws Exception {
        vAlign("tf");
    }

    private void vAlign(final String id) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var t1 = document.getElementById('" + id + "1');\n"
            + "        var t2 = document.getElementById('" + id + "2');\n"
            + "        var t3 = document.getElementById('" + id + "3');\n"
            + "        log(t1.vAlign);\n"
            + "        log(t2.vAlign);\n"
            + "        log(t3.vAlign);\n"
            + "        set(t1, 'middle');\n"
            + "        set(t2, 8);\n"
            + "        set(t3, 'BOTtom');\n"
            + "        log(t1.vAlign);\n"
            + "        log(t2.vAlign);\n"
            + "        log(t3.vAlign);\n"
            + "      }\n"
            + "      function set(e, value) {\n"
            + "        try {\n"
            + "          e.vAlign = value;\n"
            + "        } catch(e) { logEx(e); }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <table id='t1'>\n"
            + "      <thead id='th1' valign='top'/>\n"
            + "      <tbody id='tb1' valign='top'/>\n"
            + "      <tfoot id='tf1' valign='top'/>\n"
            + "    </table>\n"
            + "    <table id='t2'>\n"
            + "      <thead id='th2' valign='baseline'/>\n"
            + "      <tbody id='tb2' valign='baseline'/>\n"
            + "      <tfoot id='tf2' valign='baseline'/>\n"
            + "    </table>\n"
            + "    <table id='t3'>\n"
            + "      <thead id='th3' valign='3'/>\n"
            + "      <tbody id='tb3' valign='3'/>\n"
            + "      <tfoot id='tf3' valign='3'/>\n"
            + "    </table>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"p", "po", "", "u", "8", "U8"})
    public void ch_thead() throws Exception {
        ch("th");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"p", "po", "", "u", "8", "U8"})
    public void ch_tbody() throws Exception {
        ch("tb");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"p", "po", "", "u", "8", "U8"})
    public void ch_tfoot() throws Exception {
        ch("tf");
    }

    private void ch(final String id) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var t1 = document.getElementById('" + id + "1');\n"
            + "        var t2 = document.getElementById('" + id + "2');\n"
            + "        var t3 = document.getElementById('" + id + "3');\n"
            + "        log(t1.ch);\n"
            + "        log(t2.ch);\n"
            + "        log(t3.ch);\n"
            + "        set(t1, 'u');\n"
            + "        set(t2, 8);\n"
            + "        set(t3, 'U8');\n"
            + "        log(t1.ch);\n"
            + "        log(t2.ch);\n"
            + "        log(t3.ch);\n"
            + "      }\n"
            + "      function set(e, value) {\n"
            + "        try {\n"
            + "          e.ch = value;\n"
            + "        } catch(e) { logEx(e); }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <table id='t1'>\n"
            + "      <thead id='th1' char='p'/>\n"
            + "      <tbody id='tb1' char='p'/>\n"
            + "      <tfoot id='tf1' char='p'/>\n"
            + "    </table>\n"
            + "    <table id='t2'>\n"
            + "      <thead id='th2' char='po'/>\n"
            + "      <tbody id='tb2' char='po'/>\n"
            + "      <tfoot id='tf2' char='po'/>\n"
            + "    </table>\n"
            + "    <table id='t3'>\n"
            + "      <thead id='th3'/>\n"
            + "      <tbody id='tb3'/>\n"
            + "      <tfoot id='tf3'/>\n"
            + "    </table>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "4", "", "5.2", "-3", "abc"})
    public void chOff_thead() throws Exception {
        chOff("th");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "4", "", "5.2", "-3", "abc"})
    public void chOff_tbody() throws Exception {
        chOff("tb");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "4", "", "5.2", "-3", "abc"})
    public void chOff_tfoot() throws Exception {
        chOff("tf");
    }

    private void chOff(final String id) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var t1 = document.getElementById('" + id + "1');\n"
            + "        var t2 = document.getElementById('" + id + "2');\n"
            + "        var t3 = document.getElementById('" + id + "3');\n"
            + "        log(t1.chOff);\n"
            + "        log(t2.chOff);\n"
            + "        log(t3.chOff);\n"
            + "        set(t1, '5.2');\n"
            + "        set(t2, -3);\n"
            + "        set(t3, 'abc');\n"
            + "        log(t1.chOff);\n"
            + "        log(t2.chOff);\n"
            + "        log(t3.chOff);\n"
            + "      }\n"
            + "      function set(e, value) {\n"
            + "        try {\n"
            + "          e.chOff = value;\n"
            + "        } catch(e) { logEx(e); }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <table id='t1'>\n"
            + "      <thead id='th1' charoff='0'/>\n"
            + "      <tbody id='tb1' charoff='0'/>\n"
            + "      <tfoot id='tf1' charoff='0'/>\n"
            + "    </table>\n"
            + "    <table id='t2'>\n"
            + "      <thead id='th2' charoff='4'/>\n"
            + "      <tbody id='tb2' charoff='4'/>\n"
            + "      <tfoot id='tf2' charoff='4'/>\n"
            + "    </table>\n"
            + "    <table id='t3'>\n"
            + "      <thead id='th3'/>\n"
            + "      <tbody id='tb3'/>\n"
            + "      <tfoot id='tf3'/>\n"
            + "    </table>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<tr><td>world</td></tr>")
    public void TBODY_innerHTML() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var t = document.getElementById('myId');\n"
            + "    try {\n"
            + "      t.innerHTML = '<tr><td>world</td></tr>';\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(t.innerHTML.toLowerCase());\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "  <table>\n"
            + "    <tbody id='myId'><tr><td>hello</td></tr></tbody>\n"
            + "  </table>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cell1", "[object HTMLTableRowElement]", "abc", "[object Text]", ""})
    public void innerText_body() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table>\n"
            + "    <tbody id='tab_row'><tr><td>cell1</td></tr></tbody>\n"
            + "  </table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tab_row');\n"
            + "  log(node.innerText);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.innerText = 'abc'; } catch(e) { logEx(e); }\n"
            + "  log(node.innerText);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.innerText = ''; } catch(e) { logEx(e); }\n"
            + "  log(node.innerText);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cell1", "[object HTMLTableRowElement]", "abc", "[object Text]", ""})
    public void innerText_header() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table>\n"
            + "    <thead id='tab_row'><tr><td>cell1</td></tr></thead>\n"
            + "  </table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tab_row');\n"
            + "  log(node.innerText);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.innerText = 'abc'; } catch(e) { log(e); }\n"
            + "  log(node.innerText);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.innerText = ''; } catch(e) { logEx(e); }\n"
            + "  log(node.innerText);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cell1", "[object HTMLTableRowElement]", "abc", "[object Text]", ""})
    public void innerText_footer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table>\n"
            + "    <tfoot id='tab_row'><tr><td>cell1</td></tr></tfoot>\n"
            + "  </table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tab_row');\n"
            + "  log(node.innerText);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.innerText = 'abc'; } catch(e) { logEx(e); }\n"
            + "  log(node.innerText);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.innerText = ''; } catch(e) { logEx(e); }\n"
            + "  log(node.innerText);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cell1", "[object HTMLTableRowElement]", "abc", "[object Text]", ""})
    public void textContent_body() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table>\n"
            + "    <tbody id='tab_row'><tr><td>cell1</td></tr></tbody>\n"
            + "  </table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tab_row');\n"
            + "  log(node.textContent);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.textContent = 'abc'; } catch(e) { logEx(e); }\n"
            + "  log(node.textContent);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.textContent = ''; } catch(e) { logEx(e); }\n"
            + "  log(node.textContent);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cell1", "[object HTMLTableRowElement]", "abc", "[object Text]", ""})
    public void textContent_header() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table>\n"
            + "    <thead id='tab_row'><tr><td>cell1</td></tr></thead>\n"
            + "  </table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tab_row');\n"
            + "  log(node.textContent);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.textContent = 'abc'; } catch(e) { logEx(e); }\n"
            + "  log(node.textContent);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.textContent = ''; } catch(e) { logEx(e); }\n"
            + "  log(node.textContent);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cell1", "[object HTMLTableRowElement]", "abc", "[object Text]", ""})
    public void textContent_footer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table>\n"
            + "    <tfoot id='tab_row'><tr><td>cell1</td></tr></tfoot>\n"
            + "  </table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tab_row');\n"
            + "  log(node.textContent);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.textContent = 'abc'; } catch(e) { logEx(e); }\n"
            + "  log(node.textContent);\n"
            + "  log(node.firstChild);\n"

            + "  try { node.textContent = ''; } catch(e) { logEx(e); }\n"
            + "  log(node.textContent);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"undefined", "#0000aa", "x"})
    public void bgColorFooter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tfoot = document.getElementById('tfoot');\n"
            + "        log(tfoot.bgColor);\n"
            + "        tfoot.bgColor = '#0000aa';\n"
            + "        log(tfoot.bgColor);\n"
            + "        tfoot.bgColor = 'x';\n"
            + "        log(tfoot.bgColor);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  <table><tfoot id='tfoot'><tr><td>cell1</td></tr></tfoot></table>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"undefined", "#0000aa", "x"})
    public void bgColorHeader() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var thead = document.getElementById('thead');\n"
            + "        log(thead.bgColor);\n"
            + "        thead.bgColor = '#0000aa';\n"
            + "        log(thead.bgColor);\n"
            + "        thead.bgColor = 'x';\n"
            + "        log(thead.bgColor);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  <table><thead id='thead'><tr><td>cell1</td></tr></thead></table>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"<thead id=\"thead\"><tr><td>cell1</td></tr></thead>", "new"})
    public void outerHTML() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        log(document.getElementById('thead').outerHTML);\n"
            + "        document.getElementById('thead').outerHTML = '<div id=\"new\">text<div>';\n"
            + "        log(document.getElementById('new').id);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  <table><thead id='thead'><tr><td>cell1</td></tr></thead></table>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An invalid index ends in an error, but -1 is valid for a section without rows.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "IndexSizeError/DOMException", "IndexSizeError/DOMException",
             "IndexSizeError/DOMException", "2"})
    public void deleteRow_invalidIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var rows = document.createElement('tbody');\n"
            + "    rows.deleteRow(-1);\n"
            + "    log(rows.rows.length);\n"
            + "    try { rows.deleteRow(0); } catch(e) { logEx(e); }\n"
            + "    rows.insertRow();\n"
            + "    rows.insertRow();\n"
            + "    try { rows.deleteRow(2); } catch(e) { logEx(e); }\n"
            + "    try { rows.deleteRow(-2); } catch(e) { logEx(e); }\n"
            + "    log(rows.rows.length);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void rows(final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "function el(name, id, children) {\n"
            + "  var e = document.createElement(name);\n"
            + "  e.id = id;\n"
            + "  (children || []).forEach(function(c) { e.appendChild(c); });\n"
            + "  return e;\n"
            + "}\n"
            + "function ids(list) {\n"
            + "  return Array.prototype.map.call(list, function(e) { return e.id || 'new'; }).join(' ');\n"
            + "}\n"
            + "try {\n"
            + "  var section = el('tbody', 's', [el('tr', 'a'), el('tr', 'b'), el('tr', 'c')]);\n"
            + script
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The first row is deleted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b c")
    public void deleteRow_first() throws Exception {
        rows("  section.deleteRow(0);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * The index -1 is the last row.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a b")
    public void deleteRow_last() throws Exception {
        rows("  section.deleteRow(-1);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * There is no return value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void deleteRow_returnValue() throws Exception {
        rows("  log(section.deleteRow(0));\n");
    }

    /**
     * The index is converted to a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a c")
    public void deleteRow_string() throws Exception {
        rows("  section.deleteRow('1');\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * Something that is not a number is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b c")
    public void deleteRow_notANumber() throws Exception {
        rows("  section.deleteRow('abc');\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * The digits after the decimal point are ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a c")
    public void deleteRow_float() throws Exception {
        rows("  section.deleteRow(1.9);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * Comments and text nodes are not counted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a c")
    public void deleteRow_comment() throws Exception {
        rows("  section.insertBefore(document.createComment('x'), section.firstChild);\n"
                + "  section.deleteRow(1);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * The deleted row has no parent, and the collection is updated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "2"})
    public void deleteRow_live() throws Exception {
        rows("  var list = section.rows;\n"
                + "  var row = list[1];\n"
                + "  section.deleteRow(1);\n"
                + "  log(row.parentNode);\n"
                + "  log(list.length);\n");
    }

    /**
     * The new row is inserted in front of the row with the given index.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a new b c")
    public void insertRow_middle() throws Exception {
        rows("  section.insertRow(1);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * Without an index the row is appended.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a b c new")
    public void insertRow_noArg() throws Exception {
        rows("  section.insertRow();\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * An index greater than the number of rows ends in an error.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void insertRow_invalidIndex() throws Exception {
        rows("  section.insertRow(4);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * An infinite index is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("new a b c")
    public void insertRow_infinity() throws Exception {
        rows("  section.insertRow(Infinity);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * The index is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void deleteRow_noArg() throws Exception {
        rows("  section.deleteRow();\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * Undefined is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b c")
    public void deleteRow_undefined() throws Exception {
        rows("  section.deleteRow(undefined);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * Null is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b c")
    public void deleteRow_null() throws Exception {
        rows("  section.deleteRow(null);\n"
                + "  log(ids(section.rows));\n");
    }

    /**
     * The number of required arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void deleteRow_length() throws Exception {
        rows("  log(section.deleteRow.length);\n");
    }
}
