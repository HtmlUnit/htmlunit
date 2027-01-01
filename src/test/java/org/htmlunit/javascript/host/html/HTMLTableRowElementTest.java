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
 * Tests for {@link HTMLTableRowElement}.
 *
 * @author Marc Guillemot
 * @author Frank Danek
 * @author Ronald Brill
 * @author Eduardo Afonso
 */
public class HTMLTableRowElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLTableRowElement]")
    public void simpleScriptable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('myId'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "  <table>\n"
            + "    <tr id='myId'/>\n"
            + "  </table>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "td1", "3", "td2", "td4", "2", "td3",
             "IndexSizeError/DOMException", "IndexSizeError/DOMException"})
    public void deleteCell() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var tr = document.getElementById('myId');\n"
            + "    log(tr.cells.length);\n"
            + "    log(tr.cells[0].id);\n"
            + "    tr.deleteCell(0);\n"
            + "    log(tr.cells.length);\n"
            + "    log(tr.cells[0].id);\n"
            + "    log(tr.cells[tr.cells.length-1].id);\n"
            + "    tr.deleteCell(-1);\n"
            + "    log(tr.cells.length);\n"
            + "    log(tr.cells[tr.cells.length-1].id);\n"
            + "    try { tr.deleteCell(25); } catch(e) { logEx(e); }\n"
            + "    try { tr.deleteCell(-2); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "  <table>\n"
            + "    <tr id='myId'/>\n"
            + "      <td id='td1'>1</td>\n"
            + "      <td id='td2'>2</td>\n"
            + "      <td id='td3'>3</td>\n"
            + "      <td id='td4'>4</td>\n"
            + "    </tr>\n"
            + "  </table>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "TypeError", "4"})
    public void deleteCell_noArg() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var tr = document.getElementById('myId');\n"
            + "    log(tr.cells.length);\n"
            + "    try { tr.deleteCell(); } catch(e) { logEx(e); }\n"
            + "    log(tr.cells.length);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "  <table>\n"
            + "    <tr id='myId'/>\n"
            + "      <td id='td1'>1</td>\n"
            + "      <td id='td2'>2</td>\n"
            + "      <td id='td3'>3</td>\n"
            + "      <td id='td4'>4</td>\n"
            + "    </tr>\n"
            + "  </table>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"left", "right", "3", "center", "8", "foo"})
    public void align() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><table>\n"
            + "  <tr id='tr1' align='left'><td>a</td></tr>\n"
            + "  <tr id='tr2' align='right'><td>b</td></tr>\n"
            + "  <tr id='tr3' align='3'><td>c</td></tr>\n"
            + "</table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function set(e, value) {\n"
            + "    try {\n"
            + "      e.align = value;\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  var tr1 = document.getElementById('tr1');\n"
            + "  var tr2 = document.getElementById('tr2');\n"
            + "  var tr3 = document.getElementById('tr3');\n"
            + "  log(tr1.align);\n"
            + "  log(tr2.align);\n"
            + "  log(tr3.align);\n"
            + "  set(tr1, 'center');\n"
            + "  set(tr2, '8');\n"
            + "  set(tr3, 'foo');\n"
            + "  log(tr1.align);\n"
            + "  log(tr2.align);\n"
            + "  log(tr3.align);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"p", "po", "", "u", "8", "U8"})
    public void ch() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><table>\n"
            + "  <tr id='tr1' char='p'><td>a</td></tr>\n"
            + "  <tr id='tr2' char='po'><td>b</td></tr>\n"
            + "  <tr id='tr3'><td>c</td></tr>\n"
            + "</table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var tr1 = document.getElementById('tr1');\n"
            + "  var tr2 = document.getElementById('tr2');\n"
            + "  var tr3 = document.getElementById('tr3');\n"
            + "  log(tr1.ch);\n"
            + "  log(tr2.ch);\n"
            + "  log(tr3.ch);\n"
            + "  tr1.ch = 'u';\n"
            + "  tr2.ch = '8';\n"
            + "  tr3.ch = 'U8';\n"
            + "  log(tr1.ch);\n"
            + "  log(tr2.ch);\n"
            + "  log(tr3.ch);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "4", "", "5.2", "-3", "abc"})
    public void chOff() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><table>\n"
            + "  <tr id='tr1' charoff='0'><td>a</td></tr>\n"
            + "  <tr id='tr2' charoff='4'><td>b</td></tr>\n"
            + "  <tr id='tr3'><td>c</td></tr>\n"
            + "</table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var tr1 = document.getElementById('tr1');\n"
            + "  var tr2 = document.getElementById('tr2');\n"
            + "  var tr3 = document.getElementById('tr3');\n"
            + "  log(tr1.chOff);\n"
            + "  log(tr2.chOff);\n"
            + "  log(tr3.chOff);\n"
            + "  tr1.chOff = '5.2';\n"
            + "  tr2.chOff = '-3';\n"
            + "  tr3.chOff = 'abc';\n"
            + "  log(tr1.chOff);\n"
            + "  log(tr2.chOff);\n"
            + "  log(tr3.chOff);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"top", "baseline", "3", "middle", "8", "BOTtom"})
    public void vAlign() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><table>\n"
            + "  <tr id='tr1' valign='top'><td>a</td></tr>\n"
            + "  <tr id='tr2' valign='baseline'><td>b</td></tr>\n"
            + "  <tr id='tr3' valign='3'><td>c</td></tr>\n"
            + "</table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function set(e, value) {\n"
            + "    try {\n"
            + "      e.vAlign = value;\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  var tr1 = document.getElementById('tr1');\n"
            + "  var tr2 = document.getElementById('tr2');\n"
            + "  var tr3 = document.getElementById('tr3');\n"
            + "  log(tr1.vAlign);\n"
            + "  log(tr2.vAlign);\n"
            + "  log(tr3.vAlign);\n"
            + "  set(tr1, 'middle');\n"
            + "  set(tr2, 8);\n"
            + "  set(tr3, 'BOTtom');\n"
            + "  log(tr1.vAlign);\n"
            + "  log(tr2.vAlign);\n"
            + "  log(tr3.vAlign);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "#0000aa", "x"})
    public void bgColor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var tr = document.getElementById('tr');\n"
            + "        log(tr.bgColor);\n"
            + "        tr.bgColor = '#0000aa';\n"
            + "        log(tr.bgColor);\n"
            + "        tr.bgColor = 'x';\n"
            + "        log(tr.bgColor);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  <table><tr id='tr'><td>a</td></tr></table>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0", "3", "1", "-1", "true", "false"})
    public void rowIndex_sectionRowIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><table>\n"
            + "  <tr id='tr1'><td>a</td></tr>\n"
            + "  <tr id='tr2'><td>b</td></tr>\n"
            + "  <tfoot>\n"
            + "    <tr id='trf1'><td>a</td></tr>\n"
            + "    <tr id='trf2'><td>a</td></tr>\n"
            + "  </tfoot>\n"
            + "</table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var tr1 = document.getElementById('tr1');\n"
            + "  var trf2 = document.getElementById('trf2');\n"
            + "  log(tr1.rowIndex);\n"
            + "  log(tr1.sectionRowIndex);\n"
            + "  log(trf2.rowIndex);\n"
            + "  log(trf2.sectionRowIndex);\n"
            + "  var tr3 = document.createElement('tr');\n"
            + "  log(tr3.rowIndex);\n"
            + "  log(tr3.sectionRowIndex == -1);\n"
            + "  log(tr3.sectionRowIndex > 1000);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for 3180939; same left offset for both
     * rows is expected.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void offsetLeftDifferentRows() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><table>\n"
            + "  <tr>\n"
            + "    <td id='td_1_1'>1_1</td>\n"
            + "    <td id='td_1_2'>1_2</td>\n"
            + "  </tr>\n"
            + "  <tr>\n"
            + "    <td id='td_2_1'>2_1</td>\n"
            + "    <td id='td_2_2'>2_2</td>\n"
            + "  </tr>\n"
            + "</table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var o1 = document.getElementById('td_1_1').offsetLeft;\n"
            + "  var o2 = document.getElementById('td_2_1').offsetLeft;\n"
            + "  log(o1 == o2 ? 'true' : o1 + ' != ' + o2);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cell1", "[object HTMLTableCellElement]", "abc", "[object Text]", ""})
    public void innerText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table>\n"
            + "    <tr id='tab_row'><td>cell1</td></tr>\n"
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
    @Alerts({"cell1", "[object HTMLTableCellElement]", "abc", "[object Text]", ""})
    public void textContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table>\n"
            + "    <tr id='tab_row'><td>cell1</td></tr>\n"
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

    private void insertCell(final String cellIndex) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "  <table>\n"
            + "    <tr id='myRow'>\n"
            + "      <td>first</td>\n"
            + "      <td>second</td>\n"
            + "    </tr>\n"
            + "  </table>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    var row = document.getElementById('myRow');\n"
            + "    log(row.cells.length);\n"
            + "    try {\n"
            + "      var newCell = row.insertCell(" + cellIndex + ");\n"
            + "      log(row.cells.length);\n"
            + "      log(newCell.cellIndex);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  </script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "3", "2"})
    public void insertCellEmpty() throws Exception {
        insertCell("");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "IndexSizeError/DOMException"})
    public void insertCell_MinusTwo() throws Exception {
        insertCell("-2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "3", "2"})
    public void insertCell_MinusOne() throws Exception {
        insertCell("-1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "3", "0"})
    public void insertCell_Zero() throws Exception {
        insertCell("0");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "3", "1"})
    public void insertCell_One() throws Exception {
        insertCell("1");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "3", "2"})
    public void insertCell_Two() throws Exception {
        insertCell("2");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "IndexSizeError/DOMException"})
    public void insertCell_Three() throws Exception {
        insertCell("3");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "#667788", "unknown", "undefined", "undefined", "undefined"})
    public void borderColor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table><tr id='tabr1'></tr></table>\n"
            + "  <table><tr id='tabr2' borderColor='red'></tr></table>\n"
            + "  <table><tr id='tabr3' borderColor='#123456'></tr></table>\n"
            + "  <table><tr id='tabr4' borderColor='unknown'></tr></table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tabr1');\n"
            + "  log(node.borderColor);\n"

            + "  node.borderColor = '#667788';\n"
            + "  log(node.borderColor);\n"

            + "  node.borderColor = 'unknown';\n"
            + "  log(node.borderColor);\n"

            + "  var node = document.getElementById('tabr2');\n"
            + "  log(node.borderColor);\n"
            + "  var node = document.getElementById('tabr3');\n"
            + "  log(node.borderColor);\n"
            + "  var node = document.getElementById('tabr4');\n"
            + "  log(node.borderColor);\n"

            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined", "undefined", "undefined", "undefined", "undefined"})
    public void borderColorDark() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table><tr id='tabr1'></tr></table>\n"
            + "  <table><tr id='tabr2' borderColorDark='red'></tr></table>\n"
            + "  <table><tr id='tabr3' borderColorDark='#123456'></tr></table>\n"
            + "  <table><tr id='tabr4' borderColorDark='unknown'></tr></table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tabr1');\n"
            + "  log(node.borderColorDark);\n"

            + "  node.borderColor = '#667788';\n"
            + "  log(node.borderColorDark);\n"

            + "  node.borderColor = 'unknown';\n"
            + "  log(node.borderColorDark);\n"

            + "  var node = document.getElementById('tabr2');\n"
            + "  log(node.borderColorDark);\n"
            + "  var node = document.getElementById('tabr3');\n"
            + "  log(node.borderColorDark);\n"
            + "  var node = document.getElementById('tabr4');\n"
            + "  log(node.borderColorDark);\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined", "undefined", "undefined", "undefined", "undefined"})
    public void borderColorLight() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "  <table><tr id='tabr1'></tr></table>\n"
            + "  <table><tr id='tabr2' borderColorLight='red'></tr></table>\n"
            + "  <table><tr id='tabr3' borderColorLight='#123456'></tr></table>\n"
            + "  <table><tr id='tabr4' borderColorLight='unknown'></tr></table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var node = document.getElementById('tabr1');\n"
            + "  log(node.borderColorLight);\n"

            + "  node.borderColor = '#667788';\n"
            + "  log(node.borderColorLight);\n"

            + "  node.borderColor = 'unknown';\n"
            + "  log(node.borderColorLight);\n"

            + "  var node = document.getElementById('tabr2');\n"
            + "  log(node.borderColorLight);\n"
            + "  var node = document.getElementById('tabr3');\n"
            + "  log(node.borderColorLight);\n"
            + "  var node = document.getElementById('tabr4');\n"
            + "  log(node.borderColorLight);\n"

            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true"})
    public void heightIsMaxOfCells() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<table>\n"
            + "  <tr id='tr1'>\n"
            + "    <td style='height: 30px'>a</td>\n"
            + "    <td style='height: 10px'>b</td>\n"
            + "    <td style='height: 40px'>d</td>\n"
            + "  </tr>\n"
            + "</table>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var tr1 = document.getElementById('tr1');\n"
            + "  log(tr1.offsetHeight > 35);\n"
            + "  log(tr1.offsetHeight < 45);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only -1 is a valid index for a row without cells.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "IndexSizeError/DOMException"})
    public void deleteCell_noCells() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var tr = document.createElement('tr');\n"
            + "    tr.deleteCell(-1);\n"
            + "    log(tr.cells.length);\n"
            + "    try { tr.deleteCell(0); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The number of cells is not a valid index.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"IndexSizeError/DOMException", "2"})
    public void deleteCell_indexIsCellCount() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var tr = document.createElement('tr');\n"
            + "    tr.insertCell();\n"
            + "    tr.insertCell();\n"
            + "    try { tr.deleteCell(2); } catch(e) { logEx(e); }\n"
            + "    log(tr.cells.length);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void cells(final String script) throws Exception {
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
            + "  var row = el('tr', 'r', [el('td', 'a'), el('th', 'b'), el('td', 'c')]);\n"
            + script
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no return value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void deleteCell_returnValue() throws Exception {
        cells("  log(row.deleteCell(0));\n");
    }

    /**
     * The index is converted to a number.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a c")
    public void deleteCell_string() throws Exception {
        cells("  row.deleteCell('1');\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * Something that is not a number is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b c")
    public void deleteCell_notANumber() throws Exception {
        cells("  row.deleteCell('abc');\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * The digits after the decimal point are ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a c")
    public void deleteCell_float() throws Exception {
        cells("  row.deleteCell(1.9);\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * The deleted cell has no parent, and the collection is updated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "2"})
    public void deleteCell_live() throws Exception {
        cells("  var list = row.cells;\n"
                + "  var cell = list[1];\n"
                + "  row.deleteCell(1);\n"
                + "  log(cell.parentNode);\n"
                + "  log(list.length);\n");
    }

    /**
     * The section is not part of a table.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "1"})
    public void rowIndex_sectionWithoutTable() throws Exception {
        cells("  var section = document.createElement('tbody');\n"
                + "  section.appendChild(document.createElement('tr'));\n"
                + "  section.appendChild(row);\n"
                + "  log(row.rowIndex);\n"
                + "  log(row.sectionRowIndex);\n");
    }

    /**
     * The parent of the row is no section.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "-1"})
    public void rowIndex_div() throws Exception {
        cells("  var table = document.createElement('table');\n"
                + "  table.appendChild(document.createElement('div')).appendChild(row);\n"
                + "  log(row.rowIndex);\n"
                + "  log(row.sectionRowIndex);\n");
    }

    /**
     * An infinite index is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("new a b c")
    public void insertCell_infinity() throws Exception {
        cells("  row.insertCell(Infinity);\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * An infinite index is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b c")
    public void deleteCell_infinity() throws Exception {
        cells("  row.deleteCell(Infinity);\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * Only the lower 32 bits of the index are used.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a c")
    public void deleteCell_overflow() throws Exception {
        cells("  row.deleteCell(4294967297);\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * Undefined is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b c")
    public void deleteCell_undefined() throws Exception {
        cells("  row.deleteCell(undefined);\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * Null is handled as zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("b c")
    public void deleteCell_null() throws Exception {
        cells("  row.deleteCell(null);\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * The number of required arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void deleteCell_length() throws Exception {
        cells("  log(row.deleteCell.length);\n");
    }

    /**
     * Cells inside of a form are not cells of the row.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a b c")
    public void cells_form() throws Exception {
        cells("  var form = el('form', 'f', [el('td', 'x')]);\n"
                + "  row.insertBefore(form, row.childNodes[1]);\n"
                + "  log(ids(row.cells));\n");
    }

    /**
     * Cells inside of a form are not counted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a x c")
    public void deleteCell_form() throws Exception {
        cells("  var form = el('form', 'f', [el('td', 'x')]);\n"
                + "  row.insertBefore(form, row.childNodes[1]);\n"
                + "  row.deleteCell(1);\n"
                + "  log(ids(row.querySelectorAll('td, th')));\n");
    }

    /**
     * Cells inside of a form are not counted for the maximum index.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void deleteCell_formInvalidIndex() throws Exception {
        cells("  var form = el('form', 'f', [el('td', 'x')]);\n"
                + "  row.insertBefore(form, row.childNodes[1]);\n"
                + "  row.deleteCell(3);\n"
                + "  log(ids(row.querySelectorAll('td, th')));\n");
    }

    /**
     * The new cell is inserted in front of the next cell of the row.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a x new b c")
    public void insertCell_form() throws Exception {
        cells("  var form = el('form', 'f', [el('td', 'x')]);\n"
                + "  row.insertBefore(form, row.childNodes[1]);\n"
                + "  row.insertCell(1);\n"
                + "  log(ids(row.querySelectorAll('td, th')));\n");
    }

    /**
     * Cells inside of a form are not counted for the maximum index.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("IndexSizeError/DOMException")
    public void insertCell_formInvalidIndex() throws Exception {
        cells("  var form = el('form', 'f', [el('td', 'x')]);\n"
                + "  row.insertBefore(form, row.childNodes[1]);\n"
                + "  row.insertCell(4);\n"
                + "  log(ids(row.querySelectorAll('td, th')));\n");
    }

    /**
     * A cell inside of a form has no index.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1 0 1 2")
    public void cellIndex_form() throws Exception {
        cells("  var form = el('form', 'f', [el('td', 'x')]);\n"
                + "  row.insertBefore(form, row.childNodes[1]);\n"
                + "  log(form.firstChild.cellIndex + ' '\n"
                + "      + row.cells[0].cellIndex + ' ' + row.cells[1].cellIndex + ' ' + row.cells[2].cellIndex);\n");
    }

    /**
     * A cell inside of a form of the html is a child of the row.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a b c")
    public void cells_formParsed() throws Exception {
        cells("  var div = document.createElement('div');\n"
                + "  div.innerHTML = '<table><tr><td id=a></td>'\n"
                + "      + '<form><td id=b></td></form><td id=c></td></tr></table>';\n"
                + "  log(ids(div.querySelector('tr').cells));\n");
    }

    /**
     * The parent of the cell is no row.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-1")
    public void cellIndex_div() throws Exception {
        cells("  var div = el('div', 'd', [el('td', 'x')]);\n"
                + "  row.appendChild(div);\n"
                + "  log(div.firstChild.cellIndex);\n");
    }
}
