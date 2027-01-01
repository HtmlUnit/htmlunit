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
 * Tests for documents without a window (browsing context), e.g. created by DOMParser or createHTMLDocument().
 *
 * @author Ronald Brill
 */
public class DocumentWithoutWindowTest extends WebDriverTestCase {

    /**
     * The element is not rendered, this is the same as textContent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a bc")
    public void innerText() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.innerText);\n");
    }

    /**
     * The element is not rendered, this is the same as textContent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abc")
    public void innerTextHidden() throws Exception {
        test("var t = parse('<p id=p style=display:none>abc</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.innerText);\n");
    }

    /**
     * The element is not rendered, this is the same as textContent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a bc")
    public void outerText() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.outerText);\n");
    }

    /**
     * The content is replaced.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<p id=\"p\">x</p>")
    public void setInnerText() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.innerText = 'x';\n"
                + "log(p.outerHTML);\n");
    }

    /**
     * A document from createHTMLDocument().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ab")
    public void innerTextCreateHtmlDocument() throws Exception {
        test("var t = document.implementation.createHTMLDocument('');\n"
                + "t.body.innerHTML = 'a<br>b';\n"
                + "log(t.body.innerText);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0")
    public void offsetSize() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.offsetWidth + ' ' + p.offsetHeight);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0")
    public void offsetSizeWithStyle() throws Exception {
        test("var t = parse('<p id=p style=width:10px;height:20px>abc</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.offsetWidth + ' ' + p.offsetHeight);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 null")
    public void offsetPosition() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.offsetLeft + ' ' + p.offsetTop + ' ' + p.offsetParent);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 0 0")
    public void clientSize() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.clientWidth + ' ' + p.clientHeight + ' ' + p.clientLeft + ' ' + p.clientTop);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0")
    public void clientSizeBody() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.body.clientWidth + ' ' + t.body.clientHeight);\n");
    }

    /**
     * There is no layout and no viewport.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0")
    public void clientSizeDocumentElement() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.documentElement.clientWidth + ' ' + t.documentElement.clientHeight);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0")
    public void scrollSize() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.scrollWidth + ' ' + p.scrollHeight);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0")
    public void offsetSizeTableCell() throws Exception {
        test("var t = parse('<table><tr><td id=p>abc</td></tr></table>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.offsetWidth + ' ' + p.offsetHeight);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 0 0")
    public void getBoundingClientRect() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "var r = p.getBoundingClientRect();\n"
                + "log(r.x + ' ' + r.y + ' ' + r.width + ' ' + r.height);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void getClientRects() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.getClientRects().length);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 0 0")
    public void rangeGetBoundingClientRect() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "var range = t.createRange();\n"
                + "range.selectNodeContents(p);\n"
                + "var r = range.getBoundingClientRect();\n"
                + "log(r.x + ' ' + r.y + ' ' + r.width + ' ' + r.height);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void rangeGetClientRects() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "var range = t.createRange();\n"
                + "range.selectNodeContents(p);\n"
                + "log(range.getClientRects().length);\n");
    }

    /**
     * There are no computed styles.
     * Firefox returns the default values.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "[] []",
            FF = "[rgb(0, 0, 0)] [block]",
            FF_ESR = "[rgb(0, 0, 0)] [block]")
    @HtmlUnitNYI(FF = "[] []",
            FF_ESR = "[] []")
    public void getComputedStyle() throws Exception {
        test("var t = parse('<p id=p style=color:red>abc</p>');\n"
                + "var p = t.getElementById('p');\n"
                + "log('[' + getComputedStyle(p).color + '] [' + getComputedStyle(p).display + ']');\n");
    }

    /**
     * The element is not focusable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("BODY")
    public void focus() throws Exception {
        test("var t = parse('<input id=p value=abc>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.onfocus = function() { log('focus'); };\n"
                + "p.focus();\n"
                + "log(t.activeElement.tagName);\n");
    }

    /**
     * There is no focused element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("BODY")
    public void blur() throws Exception {
        test("var t = parse('<input id=p value=abc>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.blur();\n"
                + "log(t.activeElement.tagName);\n");
    }

    /**
     * The text is selected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 3")
    public void selectInput() throws Exception {
        test("var t = parse('<input id=p value=abc>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.select();\n"
                + "log(p.selectionStart + ' ' + p.selectionEnd);\n");
    }

    /**
     * The text is selected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 3")
    public void selectTextArea() throws Exception {
        test("var t = parse('<textarea id=p>abc</textarea>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.select();\n"
                + "log(p.selectionStart + ' ' + p.selectionEnd);\n");
    }

    /**
     * The labeled element is clicked.
     * Firefox does not click the labeled element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "true",
            FF = "false",
            FF_ESR = "false")
    @HtmlUnitNYI(FF = "true",
            FF_ESR = "true")
    public void clickLabel() throws Exception {
        test("var t = parse('<input type=checkbox id=c><label id=p for=c>x</label>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.click();\n"
                + "log(t.getElementById('c').checked);\n");
    }

    /**
     * Nothing happens.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void submit() throws Exception {
        test("var t = parse('<form id=p><input id=i required><button id=b>b</button></form>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.onsubmit = function() { log('submit'); };\n"
                + "t.getElementById('i').oninvalid = function() { log('invalid'); };\n"
                + "p.submit();\n"
                + "log('done');\n");
    }

    /**
     * There is no validation and no submit event.
     * Firefox validates the form.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "done",
            FF = {"invalid", "done"},
            FF_ESR = {"invalid", "done"})
    @HtmlUnitNYI(FF = "done",
            FF_ESR = "done")
    public void requestSubmit() throws Exception {
        test("var t = parse('<form id=p><input id=i required><button id=b>b</button></form>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.onsubmit = function() { log('submit'); };\n"
                + "t.getElementById('i').oninvalid = function() { log('invalid'); };\n"
                + "p.requestSubmit();\n"
                + "log('done');\n");
    }

    /**
     * There is no validation and no submit event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"click", "done"})
    public void clickSubmitButton() throws Exception {
        test("var t = parse('<form id=p><input id=i required><button id=b>b</button></form>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.onsubmit = function() { log('submit'); };\n"
                + "t.getElementById('i').oninvalid = function() { log('invalid'); };\n"
                + "var b = t.getElementById('b');\n"
                + "b.onclick = function() { log('click'); };\n"
                + "b.click();\n"
                + "log('done');\n");
    }

    /**
     * The selected option can be changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "0 1"})
    public void selectedIndex() throws Exception {
        test("var t = parse('<select id=p><option>1<option selected>2</select>');\n"
                + "var p = t.getElementById('p');\n"
                + "log(p.selectedIndex);\n"
                + "p.selectedIndex = 0;\n"
                + "log(p.selectedIndex + ' ' + p.value);\n");
    }

    /**
     * The selected option can be changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 1")
    public void selectValue() throws Exception {
        test("var t = parse('<select id=p><option>1<option selected>2</select>');\n"
                + "var p = t.getElementById('p');\n"
                + "p.value = '1';\n"
                + "log(p.selectedIndex + ' ' + p.value);\n");
    }

    /**
     * The content is replaced.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<p>new</p>")
    public void openWriteClose() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "t.open();\n"
                + "t.write('<p>new</p>');\n"
                + "t.close();\n"
                + "log(t.body.innerHTML);\n");
    }

    /**
     * The content is replaced.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<p>new</p>")
    public void openWriteCloseCreateHtmlDocument() throws Exception {
        test("var t = document.implementation.createHTMLDocument('');\n"
                + "t.open();\n"
                + "t.write('<p>new</p>');\n"
                + "t.close();\n"
                + "log(t.body.innerHTML);\n");
    }

    /**
     * Scripts are not executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("not executed 1")
    public void openWriteCloseScript() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "window.x = 'not executed';\n"
                + "t.open();\n"
                + "t.write('<script>window.x = 1;<' + '/script><p>new</p>');\n"
                + "t.close();\n"
                + "log(window.x + ' ' + t.scripts.length);\n");
    }

    /**
     * There is no window to use for window.open().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidAccessError/DOMException")
    public void openThreeArguments() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "try {\n"
                + "  t.open('about:blank', '', '');\n"
                + "  log('no exception');\n"
                + "} catch(e) { logEx(e); }\n");
    }

    /**
     * A script is not executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("not executed")
    public void scriptText() throws Exception {
        test("var t = parse('<script id=p><\\/script>');\n"
                + "window.x = 'not executed';\n"
                + "var p = t.getElementById('p');\n"
                + "p.text = 'window.x = 1';\n"
                + "log(window.x);\n");
    }

    /**
     * There is no window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void defaultView() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.defaultView);\n");
    }

    /**
     * There is no window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void defaultViewCreateHtmlDocument() throws Exception {
        test("var t = document.implementation.createHTMLDocument('');\n"
                + "log(t.defaultView);\n");
    }

    /**
     * There is no window.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void defaultViewXml() throws Exception {
        test("var t = new DOMParser().parseFromString('<r/>', 'text/xml');\n"
                + "log(t.defaultView);\n");
    }

    /**
     * There is no location, setting it is an error.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "TypeError"})
    public void location() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.location);\n"
                + "try {\n"
                + "  t.location = 'about:blank';\n"
                + "  log('no exception');\n"
                + "} catch(e) { logEx(e); }\n");
    }

    /**
     * The document is complete.
     * Firefox returns a value that is not part of the HTML Standard.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "complete",
            FF = "uninitialized",
            FF_ESR = "uninitialized")
    @HtmlUnitNYI(FF = "complete",
            FF_ESR = "complete")
    public void readyState() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.readyState);\n");
    }

    /**
     * The document is complete.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("complete")
    public void readyStateCreateHtmlDocument() throws Exception {
        test("var t = document.implementation.createHTMLDocument('');\n"
                + "log(t.readyState);\n");
    }

    /**
     * The document is complete.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("complete")
    public void readyStateXml() throws Exception {
        test("var t = new DOMParser().parseFromString('<r/>', 'text/xml');\n"
                + "log(t.readyState);\n");
    }

    /**
     * The state is changed by open() and close().
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"loading", "complete"})
    public void readyStateOpen() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "t.open();\n"
                + "log(t.readyState);\n"
                + "t.close();\n"
                + "log(t.readyState);\n");
    }

    /**
     * The document is not visible.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void hidden() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.hidden);\n");
    }

    /**
     * There is no layout.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void elementFromPoint() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.elementFromPoint(1, 1));\n");
    }

    /**
     * There is no selection.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void getSelection() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.getSelection());\n");
    }

    /**
     * There are no commands.
     * Firefox supports the command, but it is not enabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"false", "false false"},
            FF = {"false", "false true"},
            FF_ESR = {"false", "false true"})
    @HtmlUnitNYI(FF = {"false", "false false"},
            FF_ESR = {"false", "false false"})
    public void execCommand() throws Exception {
        test("var t = parse('<p id=p>a <b>b</b><br>c</p>');\n"
                + "log(t.execCommand('copy'));\n"
                + "log(t.queryCommandEnabled('copy') + ' ' + t.queryCommandSupported('copy'));\n");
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
            + "function parse(html) {\n"
            + "  return new DOMParser().parseFromString(\n"
            + "      '<!DOCTYPE html><html><body>' + html + '</body></html>', 'text/html');\n"
            + "}\n"
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
