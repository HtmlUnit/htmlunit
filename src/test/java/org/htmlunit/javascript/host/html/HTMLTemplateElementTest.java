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
package org.htmlunit.javascript.host.html;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HTMLTemplateElement}.
 *
 * @author Ronald Brill
 */
public class HTMLTemplateElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void prototype() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    log(HTMLTemplateElement.prototype == null);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void contentCheck() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        try {\n"
            + "          var template = document.createElement('template');\n"
            + "          log('content' in template);\n"
            + "        } catch(e) { logEx(e); }\n"
            + "      }\n"
            + "    </script>\n"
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
    @Alerts({"[object DocumentFragment]", "0-0",
             "[object DocumentFragment]", "0-0",
             "[object DocumentFragment]", "0-1",
             "[object DocumentFragment]", "0-2"})
    public void content() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var template = document.createElement('template');\n"
            + "        if (!('content' in template)) { log('not available'); return }\n"
            + "        log(template.content);\n"
            + "        log(template.childNodes.length + '-' + template.content.childNodes.length);\n"

            + "        template = document.getElementById('tEmpty');\n"
            + "        log(template.content);\n"
            + "        log(template.childNodes.length + '-' + template.content.childNodes.length);\n"

            + "        template = document.getElementById('tText');\n"
            + "        log(template.content);\n"
            + "        log(template.childNodes.length + '-' + template.content.childNodes.length);\n"

            + "        template = document.getElementById('tDiv');\n"
            + "        log(template.content);\n"
            + "        log(template.childNodes.length + '-' + template.content.childNodes.length);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <template id='tEmpty'></template>\n"
            + "    <template id='tText'>HtmlUnit</template>\n"
            + "    <template id='tDiv'><div>HtmlUnit</div><div>is great</div></template>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true"})
    public void contentSame() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var template = document.createElement('template');\n"
            + "        log(template.content === template.content);\n"

            + "        template = document.getElementById('tEmpty');\n"
            + "        log(template.content === template.content);\n"

            + "        template = document.getElementById('tText');\n"
            + "        log(template.content === template.content);\n"

            + "        template = document.getElementById('tDiv');\n"
            + "        log(template.content === template.content);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <template id='tEmpty'></template>\n"
            + "    <template id='tText'>HtmlUnit</template>\n"
            + "    <template id='tDiv'><div>HtmlUnit</div><div>is great</div></template>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object DocumentFragment]", "0-0", "1-0"})
    public void appendChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var template = document.createElement('template');\n"
            + "        if (!('content' in template)) { log('not available'); return }\n"

            + "        template = document.getElementById('tester');\n"
            + "        log(template.content);\n"
            + "        log(template.childNodes.length + '-' + template.content.childNodes.length);\n"

            + "        var div = document.createElement('div');\n"
            + "        template.appendChild(div);\n"
            + "        log(template.childNodes.length + '-' + template.content.childNodes.length);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <template id='tester'></template>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "", "<p></p>", "", "HtmlUnit", "<div>HtmlUnit</div><div>is great</div>"})
    public void innerHTML() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var template = document.createElement('template');\n"
            + "        log(template.innerHTML);\n"

            + "        var div = document.createElement('div');\n"
            + "        template.appendChild(div);\n"
            + "        log(template.innerHTML);\n"

            + "        var p = document.createElement('p');\n"
            + "        if ('content' in template) {\n"
            + "          template.content.appendChild(p);\n"
            + "          log(template.innerHTML);\n"
            + "        }\n"

            + "        template = document.getElementById('tEmpty');\n"
            + "        log(template.innerHTML);\n"

            + "        template = document.getElementById('tText');\n"
            + "        log(template.innerHTML);\n"

            + "        template = document.getElementById('tDiv');\n"
            + "        log(template.innerHTML);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <template id='tEmpty'></template>\n"
            + "    <template id='tText'>HtmlUnit</template>\n"
            + "    <template id='tDiv'><div>HtmlUnit</div><div>is great</div></template>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }


    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<template></template>", "<template>HtmlUnit</template>",
             "<template><div>HtmlUnit</div><div>is great</div></template>"})
    public void innerHTMLIncludingTemplate() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        template = document.getElementById('tEmpty');\n"
            + "        log(template.innerHTML);\n"

            + "        template = document.getElementById('tText');\n"
            + "        log(template.innerHTML);\n"

            + "        template = document.getElementById('tDiv');\n"
            + "        log(template.innerHTML);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <div id='tEmpty'><template></template></div>\n"
            + "    <div id='tText'><template>HtmlUnit</template></div>\n"
            + "    <div id='tDiv'><template><div>HtmlUnit</div><div>is great</div></template></div>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<template></template>", "<template></template>",
             "<template><p></p></template>", "<template id=\"tEmpty\"></template>",
             "<template id=\"tText\">HtmlUnit</template>",
             "<template id=\"tDiv\"><div>HtmlUnit</div><div>is great</div></template>"})
    public void outerHTML() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var template = document.createElement('template');\n"
            + "        log(template.outerHTML);\n"

            + "        var div = document.createElement('div');\n"
            + "        template.appendChild(div);\n"
            + "        log(template.outerHTML);\n"

            + "        var p = document.createElement('p');\n"
            + "        if ('content' in template) {\n"
            + "          template.content.appendChild(p);\n"
            + "          log(template.outerHTML);\n"
            + "        }\n"

            + "        template = document.getElementById('tEmpty');\n"
            + "        log(template.outerHTML);\n"

            + "        template = document.getElementById('tText');\n"
            + "        log(template.outerHTML);\n"

            + "        template = document.getElementById('tDiv');\n"
            + "        log(template.outerHTML);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <template id='tEmpty'></template>\n"
            + "    <template id='tText'>HtmlUnit</template>\n"
            + "    <template id='tDiv'><div>HtmlUnit</div><div>is great</div></template>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"myTemplate", "null"})
    public void getElementById() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var template = document.getElementById('myTemplate');\n"
            + "        log(template.id);\n"

            + "        outer = document.getElementById('outerDiv');\n"
            + "        log(outer);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <template id='myTemplate'>\n"
            + "      <div id='outerDiv'>HtmlUnit <div id='innerDiv'>is great</div></div>\n"
            + "    </template>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"myTemplate", "0"})
    public void getElementsByTagName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var template = document.getElementById('myTemplate');\n"
            + "        log(template.id);\n"

            + "        var children = template.getElementsByTagName('div');"
            + "        log(children.length);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <template id='myTemplate'>\n"
            + "      <div id='outerDiv'>HtmlUnit <div id='innerDiv'>is great</div></div>\n"
            + "    </template>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"myTemplate", "0"})
    public void childNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var template = document.getElementById('myTemplate');\n"
            + "        log(template.id);\n"

            + "        log(template.childNodes.length);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "    <template id='myTemplate'>\n"
            + "      <div id='outerDiv'>HtmlUnit <div id='innerDiv'>is great</div></div>\n"
            + "    </template>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"shadowRootClonable: [false][true][true][true]", "[][null][][null][null][null]",
                "shadowRootDelegatesFocus: [false][true][true][true]", "[][null][][null][null][null]",
                "shadowRootSerializable: [false][true][true][true]", "[][null][][null][null][null]"})
    public void booleanProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['shadowRootClonable', 'shadowrootclonable'],\n"
            + "      ['shadowRootDelegatesFocus', 'shadowrootdelegatesfocus'],\n"
            + "      ['shadowRootSerializable', 'shadowrootserializable']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('template');\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'true', 'false'].forEach(v => {\n"
            + "        e.setAttribute(p[1], v);\n"
            + "        res.push(e[p[0]]);\n"
            + "      });\n"
            + "      log(p[0] + ': ' + res.map(v => '[' + v + ']').join(''));\n"
            + "\n"
            + "      res = [];\n"
            + "      [true, false, 'x', '', null, 0].forEach(v => {\n"
            + "        e.setAttribute(p[1], 'old');\n"
            + "        e[p[0]] = v;\n"
            + "        res.push(e.getAttribute(p[1]));\n"
            + "      });\n"
            + "      log(res.map(v => '[' + v + ']').join(''));\n"
            + "    });\n"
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
    @Alerts({"shadowRootMode: [][][]", "open", "closed", "New", "null"})
    public void keywordProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('template');\n"
            + "    [['shadowRootMode', 'open', 'closed']]\n"
            + "    .forEach(p => {\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'foo'].concat(p.slice(1)).forEach(v => {\n"
            + "        e.setAttribute(p[0], v.toUpperCase());\n"
            + "        res.push(e[p[0]]);\n"
            + "      });\n"
            + "      log(p[0] + ': ' + res.splice(0, 3).map(v => '[' + v + ']').join(''));\n"
            + "      res.forEach(v => log(v));\n"
            + "      e[p[0]] = 'New';\n"
            + "      log(e.getAttribute(p[0]));\n"
            + "      e[p[0]] = null;\n"
            + "      log(e.getAttribute(p[0]));\n"
            + "    });\n"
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
    @Alerts({"<b>2</b>", "<i>3</i>", "1"})
    public void innerHTMLReplace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<template id='t'><p>1</p></template>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var template = document.getElementById('t');\n"
            + "  template.innerHTML = '<b>2</b>';\n"
            + "  log(template.innerHTML);\n"
            + "  template.innerHTML = '<i>3</i>';\n"
            + "  log(template.innerHTML);\n"
            + "  log(template.content.childNodes.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "0"})
    public void innerHTMLEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<template id='t'><p>1</p></template>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var template = document.getElementById('t');\n"
            + "  template.innerHTML = '';\n"
            + "  log(template.innerHTML);\n"
            + "  log(template.content.childNodes.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<b>2</b>", "1", "DIV"})
    public void innerHTMLChildNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<template id='t'><p>1</p></template>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var template = document.getElementById('t');\n"
            + "  template.appendChild(document.createElement('div'));\n"
            + "  template.innerHTML = '<b>2</b>';\n"
            + "  log(template.innerHTML);\n"
            + "  log(template.childNodes.length);\n"
            + "  log(template.firstChild.nodeName);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
