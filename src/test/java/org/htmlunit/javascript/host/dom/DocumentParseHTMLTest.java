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
 * Tests for {@code Document.parseHTML()}.
 *
 * @author Ronald Brill
 */
public class DocumentParseHTMLTest extends WebDriverTestCase {

    /**
     * Only some attributes are kept.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><p title=\"t\" lang=\"en\" dir=\"ltr\">a</p></body></html>")
    public void attributes() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<p id=a class=b style=\"color:red\" title=t lang=en dir=ltr'\n"
                + "      + ' data-x=1 onclick=\"hit.push(1)\" foo=bar hidden role=main aria-label=x tabindex=1>a</p>');\n");
    }

    /**
     * Scripts are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><p>a</p><p>b</p></body></html>")
    public void script() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<p>a</p><script>hit.push(3)<\\/script><p>b</p>');\n");
    }

    /**
     * The elements for embedded content are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body>abcde</body></html>")
    public void embeddedContent() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('a<iframe src=\"x\">f</iframe>b<object>o</object>c<embed src=x>d<frame>e');\n");
    }

    /**
     * Images, audio, and video are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body>abc</body></html>")
    public void media() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('a<img src=x onerror=\"hit.push(4)\" alt=q>b<video src=v controls><source src=s>'\n"
                + "      + '</video><audio src=a></audio><picture></picture>c');\n");
    }

    /**
     * Links with a javascript url are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><a hreflang=\"y\" type=\"z\">j</a><a href=\"http://x/\">k</a>"
            + "</body></html>")
    public void links() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<a href=\"javascript:hit.push(5)\" target=_blank rel=x hreflang=y type=z>j</a>'\n"
                + "      + '<a href=\"http://x/\">k</a>');\n");
    }

    /**
     * Whitespace inside of a javascript url is ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><a>j</a><a href=\"data:text/html,x\">d</a></body></html>")
    public void linksJavaScriptWithWhitespace() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<a href=\" java\\nscript:1\">j</a><a href=\"data:text/html,x\">d</a>');\n");
    }

    /**
     * Forms are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body>z</body></html>")
    public void form() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<form action=\"x\"><input name=n value=v><button formaction=x>b</button><select>'\n"
                + "      + '<option selected>o</option></select><textarea>t</textarea>'\n"
                + "      + '<label for=x>l</label><fieldset><legend>g</legend></fieldset></form>z');\n");
    }

    /**
     * Comments are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body>ab</body></html>")
    public void comment() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('a<!-- c -->b');\n");
    }

    /**
     * A svg image without the unsafe elements.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><svg viewBox=\"0 0 1 1\"><circle r=\"1\" fill=\"red\"></circle>"
            + "<a>q</a></svg></body></html>")
    @HtmlUnitNYI(CHROME = "<html><head></head><body><svg viewbox=\"0 0 1 1\"><circle r=\"1\" fill=\"red\"></circle>"
                + "<a>q</a></svg></body></html>",
            EDGE = "<html><head></head><body><svg viewbox=\"0 0 1 1\"><circle r=\"1\" fill=\"red\"></circle>"
                + "<a>q</a></svg></body></html>",
            FF = "<html><head></head><body><svg viewbox=\"0 0 1 1\"><circle r=\"1\" fill=\"red\"></circle>"
                + "<a>q</a></svg></body></html>",
            FF_ESR = "<html><head></head><body><svg viewbox=\"0 0 1 1\"><circle r=\"1\" fill=\"red\"></circle>"
                + "<a>q</a></svg></body></html>")
    public void svg() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<svg viewBox=\"0 0 1 1\" xmlns:xlink=\"http://www.w3.org/1999/xlink\">'\n"
                + "      + '<circle r=1 fill=red /><a href=\"javascript:1\">q</a><use href=\"#x\"/>'\n"
                + "      + '<script>hit.push(6)<\\/script><style>x</style></svg>');\n");
    }

    /**
     * A formula.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><math><mi>x</mi><mrow><mn>1</mn></mrow></math></body></html>")
    public void math() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<math><mi>x</mi><mrow><mn>1</mn></mrow></math>');\n");
    }

    /**
     * Unknown elements and custom elements are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body>f</body></html>")
    public void unknownElements() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<my-el a=b>c<b>d</b></my-el><foo>e</foo>f');\n");
    }

    /**
     * The content of a removed element is removed also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body></body></html>")
    public void unknownElementWithContent() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<foo><p>gone</p></foo><object><b>x</b></object>');\n");
    }

    /**
     * The elements and attributes of a table.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><table><caption>c</caption><colgroup span=\"2\">"
            + "<col span=\"1\"></colgroup><thead><tr><th scope=\"row\" colspan=\"2\" abbr=\"a\">h</th>"
            + "</tr></thead><tbody><tr><td rowspan=\"2\" headers=\"x\">d</td></tr></tbody></table>"
            + "</body></html>")
    public void table() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<table border=1><caption>c</caption><colgroup span=2><col span=1></colgroup>'\n"
                + "      + '<thead><tr><th scope=row colspan=2 abbr=a>h</th></tr></thead><tbody><tr>'\n"
                + "      + '<td rowspan=2 headers=x align=left>d</td></tr></tbody></table>');\n");
    }

    /**
     * The elements and attributes of a list.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><ol start=\"2\" reversed=\"\" type=\"a\"><li value=\"3\">x</li>"
            + "</ol><dl><dt>a</dt><dd>b</dd></dl><ul><li>y</li></ul></body></html>")
    public void list() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<ol start=2 reversed type=a><li value=3>x</li></ol><dl><dt>a</dt><dd>b</dd>'\n"
                + "      + '</dl><ul type=x><li>y</li></ul>');\n");
    }

    /**
     * Templates are removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><div>y</div></body></html>")
    public void template() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<div><template shadowrootmode=open>x</template>y</div>');\n");
    }

    /**
     * The formatting elements.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body><b>b</b><i>i</i><u>u</u><s>s</s><small>x</small>"
            + "<del cite=\"c\" datetime=\"d\">e</del><ins cite=\"c\" datetime=\"d\">e</ins><q>q</q>"
            + "<blockquote cite=\"c\">q</blockquote><time datetime=\"d\">t</time>"
            + "<data value=\"v\">d</data><bdo dir=\"rtl\">x</bdo><menu><li>m</li></menu>"
            + "<search>s</search><hgroup><h1>h</h1></hgroup></body></html>")
    public void formattingElements() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('<b>b</b><i>i</i><u>u</u><s>s</s><small>x</small><font color=red>f</font>'\n"
                + "      + '<center>c</center><del cite=c datetime=d>e</del><ins cite=c datetime=d>e</ins>'\n"
                + "      + '<q cite=c>q</q><blockquote cite=c>q</blockquote><time datetime=d>t</time>'\n"
                + "      + '<data value=v>d</data><bdo dir=rtl>x</bdo><details open><summary>s</summary>'\n"
                + "      + '</details><dialog open>D</dialog><template><b>t</b><script>1<\\/script>'\n"
                + "      + '</template><noscript>ns</noscript><slot name=x>sl</slot><canvas>cv</canvas>'\n"
                + "      + '<progress value=1>p</progress><meter value=1>m</meter><marquee>mq</marquee>'\n"
                + "      + '<menu><li>m</li></menu><search>s</search><hgroup><h1>h</h1></hgroup>');\n");
    }

    /**
     * The elements of the head.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"html", "T", "<html lang=\"en\"><head><title>T</title></head><body><p>x</p></body></html>"})
    public void completeDocument() throws Exception {
        test("  var doc = Document.parseHTML('<!DOCTYPE html><html lang=en><head><title>T</title>'\n"
                + "      + '<meta charset=utf-8>'\n"
                + "      + '<link rel=stylesheet href=x.css><base href=x><style>p{}</style></head>'\n"
                + "      + '<body class=c><p>x</p></body></html>');\n"
                + "  log(doc.doctype.name);\n"
                + "  log(doc.title);\n"
                + "  log(doc.documentElement.outerHTML);\n");
    }

    /**
     * No script and no event handler is executed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "done"})
    public void nothingIsExecuted() throws Exception {
        test("  window.onload = null;\n"
                + "  Document.parseHTML('<body onload=\"log(1)\">'\n"
                + "      + '<script>log(2)<\\/script><img src=x onerror=\"log(3)\">');\n"
                + "  log(window.onload);\n"
                + "  log('done');\n");
    }

    /**
     * An empty document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<html><head></head><body></body></html>")
    public void emptyString() throws Exception {
        test("  function dump(html) {\n"
                + "    var doc = Document.parseHTML(html);\n"
                + "    log(doc.documentElement.outerHTML);\n"
                + "  }\n"
                + "  dump('');\n");
    }

    /**
     * The argument is converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "null", "12"})
    public void undefinedAndNull() throws Exception {
        test("  log(Document.parseHTML(undefined).body.textContent);\n"
                + "  log(Document.parseHTML(null).body.textContent);\n"
                + "  log(Document.parseHTML(12).body.textContent);\n");
    }

    /**
     * The result is a new document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDocument]", "false"})
    public void returnType() throws Exception {
        test("  var doc = Document.parseHTML('<p>a</p>');\n"
                + "  log(doc);\n"
                + "  log(doc === document);\n");
    }

    /**
     * The argument is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void withoutArgument() throws Exception {
        test("  try {\n"
                + "    Document.parseHTML();\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The functions are defined by Document only.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "false", "false", "x"})
    public void inheritedByHTMLDocument() throws Exception {
        test("  log(HTMLDocument.parseHTML === Document.parseHTML);\n"
                + "  log(HTMLDocument.parseHTMLUnsafe === Document.parseHTMLUnsafe);\n"
                + "  log(HTMLDocument.hasOwnProperty('parseHTML'));\n"
                + "  log(HTMLDocument.hasOwnProperty('parseHTMLUnsafe'));\n"
                + "  log(HTMLDocument.parseHTML('x').body.textContent);\n");
    }

    /**
     * The default configuration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<p>x</p>", "<p>x</p>", "<p>x</p>", "<p>x</p>"})
    public void optionsDefault() throws Exception {
        test("  log(Document.parseHTML('<p id=a>x</p>', { sanitizer: 'default' }).body.innerHTML);\n"
                + "  log(Document.parseHTML('<p id=a>x</p>', {}).body.innerHTML);\n"
                + "  log(Document.parseHTML('<p id=a>x</p>', undefined).body.innerHTML);\n"
                + "  log(Document.parseHTML('<p id=a>x</p>', null).body.innerHTML);\n");
    }

    /**
     * Unknown name of a configuration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void optionsInvalidPreset() throws Exception {
        test("  try {\n"
                + "    log(Document.parseHTML('<p id=a>x</p>', { sanitizer: 'x' }).body.innerHTML);\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The options are not an object.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void optionsNoObject() throws Exception {
        test("  try {\n"
                + "    log(Document.parseHTML('<p id=a>x</p>', 5).body.innerHTML);\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * A configuration provided by the options.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<p id=\"a\">x</p>")
    @HtmlUnitNYI(CHROME = "<p>x</p>",
            EDGE = "<p>x</p>",
            FF = "<p>x</p>",
            FF_ESR = "<p>x</p>")
    public void optionsConfiguration() throws Exception {
        test("  log(Document.parseHTML('<p id=a>x</p>', { sanitizer: { removeElements: ['b'] } }).body.innerHTML);\n");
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
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
