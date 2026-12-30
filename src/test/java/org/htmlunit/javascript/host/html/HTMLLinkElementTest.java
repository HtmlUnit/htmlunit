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

import java.net.URL;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Unit tests for {@link HTMLLinkElement}.
 *
 * @author Daniel Gredler
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class HTMLLinkElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "", "", "", "§§URL§§test.css", "text/css", "stylesheet", "stylesheet1"})
    public void basicLinkAttributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <body onload='test()'>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var s = document.createElement('link');\n"
            + "        log(s.href);\n"
            + "        log(s.type);\n"
            + "        log(s.rel);\n"
            + "        log(s.rev);\n"
            + "        s.href = 'test.css';\n"
            + "        s.type = 'text/css';\n"
            + "        s.rel  = 'stylesheet';\n"
            + "        s.rev  = 'stylesheet1';\n"
            + "        log(s.href);\n"
            + "        log(s.type);\n"
            + "        log(s.rel);\n"
            + "        log(s.rev);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "alternate help", "prefetch", "prefetch", "not supported", "notsupported"})
    public void readWriteRel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><link id='l1'><link id='l2' rel='alternate help'><script>\n"
            + LOG_TITLE_FUNCTION
            + "var l1 = document.getElementById('l1'), l2 = document.getElementById('l2');\n"

            + "log(l1.rel);\n"
            + "log(l2.rel);\n"

            + "l1.rel = 'prefetch';\n"
            + "l2.rel = 'prefetch';\n"
            + "log(l1.rel);\n"
            + "log(l2.rel);\n"

            + "l1.rel = 'not supported';\n"
            + "l2.rel = 'notsupported';\n"
            + "log(l1.rel);\n"
            + "log(l2.rel);\n"

            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "alternate", "help"})
    public void relList() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><link id='l1'><link id='l2' rel='alternate help'><script>\n"
            + LOG_TITLE_FUNCTION
            + "var l1 = document.getElementById('l1'), l2 = document.getElementById('l2');\n"

            + "try {\n"
            + "  log(l1.relList.length);\n"
            + "  log(l2.relList.length);\n"

            + "  for (var i = 0; i < l2.relList.length; i++) {\n"
            + "    log(l2.relList[i]);\n"
            + "  }\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "2", "1", "alternate", "help", "abc", "alternate help", "abc"})
    public void setRelListString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><link id='l1'><link id='l2' rel='alternate help'><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('l1'), a2 = document.getElementById('l2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = 'alternate help';\n"
            + "  a2.relList = 'abc';\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "0", "0", "", "\\s\\s\\t"})
    public void setRelListStringBlank() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><link id='l1'><link id='l2' rel='alternate help'><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('l1'), a2 = document.getElementById('l2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = '';\n"
            + "  a2.relList = '  \t';\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "1", "1", "null", "null", "null", "null"})
    public void setRelListNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><link id='l1'><link id='l2' rel='alternate help'><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('l1'), a2 = document.getElementById('l2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = null;\n"
            + "  a2.relList = null;\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "1", "1", "undefined", "undefined", "undefined", "undefined"})
    public void setRelListUndefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><link id='l1'><link id='l2' rel='alternate help'><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('l1'), a2 = document.getElementById('l2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = undefined;\n"
            + "  a2.relList = undefined;\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * The stylesheet is available in the load event handler.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"load", "rgb(255, 0, 0)"})
    public void onloadGetComputedStyle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var link = document.createElement('link');\n"
            + "    link.rel = 'stylesheet';\n"
            + "    link.onload = function() {\n"
            + "      log('load');\n"
            + "      log(getComputedStyle(document.getElementById('d')).color);\n"
            + "    };\n"
            + "    link.onerror = function() { log('error'); };\n"
            + "    link.href = 'style.css';\n"
            + "    document.head.appendChild(link);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='d'>text</div>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "style.css"),
                "#d { color: rgb(255, 0, 0); }", MimeType.TEXT_CSS);
        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"charset: [][][aBc][ x ]", "[new][][null][undefined][7]", "hreflang: [][][aBc][ x ]",
                "[new][][null][undefined][7]", "imageSizes: [][][aBc][ x ]", "[new][][null][undefined][7]",
                "imageSrcset: [][][aBc][ x ]", "[new][][null][undefined][7]", "integrity: [][][aBc][ x ]",
                "[new][][null][undefined][7]", "media: [][][aBc][ x ]", "[new][][null][undefined][7]",
                "target: [][][aBc][ x ]", "[new][][null][undefined][7]"})
    public void stringProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['charset', 'charset'], ['hreflang', 'hreflang'], ['imageSizes', 'imagesizes'],\n"
            + "      ['imageSrcset', 'imagesrcset'], ['integrity', 'integrity'], ['media', 'media'],\n"
            + "      ['target', 'target']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('link');\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'aBc', ' x '].forEach(v => { e.setAttribute(p[1], v); res.push(e[p[0]]); });\n"
            + "      log(p[0] + ': ' + res.map(v => '[' + v + ']').join(''));\n"
            + "\n"
            + "      res = [];\n"
            + "      ['new', '', null, undefined, 7].forEach(v => {\n"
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
    @Alerts(DEFAULT = {"as: [][][]", "", "", "fetch", "font", "image", "script", "style", "track", "", "New",
                "null", "crossOrigin: [null][anonymous][anonymous]", "anonymous", "use-credentials", "New",
                "null", "fetchPriority: [auto][auto][auto]", "high", "low", "auto", "New", "null",
                "referrerPolicy: [][][]", "no-referrer", "no-referrer-when-downgrade", "same-origin",
                "origin", "strict-origin", "origin-when-cross-origin", "strict-origin-when-cross-origin",
                "unsafe-url", "", "New", "null"},
            FF = {"as: [][][]", "audio", "video", "fetch", "font", "image", "script", "style", "track", "",
                "New", "null", "crossOrigin: [null][anonymous][anonymous]", "anonymous", "use-credentials",
                "New", "null", "fetchPriority: [auto][auto][auto]", "high", "low", "auto", "New", "null",
                "referrerPolicy: [][][]", "no-referrer", "no-referrer-when-downgrade", "same-origin",
                "origin", "strict-origin", "origin-when-cross-origin", "strict-origin-when-cross-origin",
                "unsafe-url", "", "New", "null"},
            FF_ESR = {"as: [][][]", "audio", "video", "fetch", "font", "image", "script", "style", "track", "",
                "New", "null", "crossOrigin: [null][anonymous][anonymous]", "anonymous", "use-credentials",
                "New", "null", "fetchPriority: [auto][auto][auto]", "high", "low", "auto", "New", "null",
                "referrerPolicy: [][][]", "no-referrer", "no-referrer-when-downgrade", "same-origin",
                "origin", "strict-origin", "origin-when-cross-origin", "strict-origin-when-cross-origin",
                "unsafe-url", "", "New", "null"})
    public void keywordProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('link');\n"
            + "    [['as', 'audio', 'video', 'fetch', 'font', 'image', 'script', 'style', 'track', 'document'],\n"
            + "      ['crossOrigin', 'anonymous', 'use-credentials'],\n"
            + "      ['fetchPriority', 'high', 'low', 'auto'],\n"
            + "      ['referrerPolicy', 'no-referrer', 'no-referrer-when-downgrade', 'same-origin', 'origin',\n"
            + "          'strict-origin', 'origin-when-cross-origin', 'strict-origin-when-cross-origin',\n"
            + "          'unsafe-url', 'never']]\n"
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
    @Alerts({"", "0", "2 b true", "true", "x y z 3", "y z new"})
    public void sizesTokenList() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('link');\n"
            + "    log(e.sizes);\n"
            + "    log(e.sizes.length);\n"
            + "    e.setAttribute('sizes', 'a  b a');\n"
            + "    var list = e.sizes;\n"
            + "    log(list.length + ' ' + list[1] + ' ' + list.contains('b'));\n"
            + "    log(list === e.sizes);\n"
            + "    e.sizes = 'x y z';\n"
            + "    log(e.getAttribute('sizes') + ' ' + list.length);\n"
            + "    list.add('new');\n"
            + "    list.remove('x');\n"
            + "    log(e.getAttribute('sizes'));\n"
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
    @Alerts(DEFAULT = {"true", "true", "false"},
            FF_ESR = "undefined")
    public void blockingSupports() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('link');\n"
            + "    if (e.blocking === undefined) { log('undefined'); return; }\n"
            + "    log(e.blocking.supports('render'));\n"
            + "    log(e.blocking.supports('RENDER'));\n"
            + "    log(e.blocking.supports('foo'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The style sheet is available in the load handler.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"load 1", "true", "true"})
    public void sheetInLoadHandler() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var link = document.createElement('link');\n"
            + "  link.rel = 'stylesheet';\n"
            + "  link.href = 'style.css';\n"
            + "  link.onload = function() {\n"
            + "    log('load ' + link.sheet.cssRules.length);\n"
            + "    log(link.sheet === document.styleSheets[0]);\n"
            + "    log(link.sheet.ownerNode === link);\n"
            + "  };\n"
            + "  document.head.appendChild(link);\n"
            + "</script></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "style.css"), ".a { color: red }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * There is only a sheet if the link is part of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "true", "null"})
    public void sheetNotAttached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var link = document.createElement('link');\n"
            + "  link.rel = 'stylesheet';\n"
            + "  link.href = 'style.css';\n"
            + "  log(link.sheet);\n"
            + "  link.onload = function() {\n"
            + "    log(link.sheet != null);\n"
            + "    link.remove();\n"
            + "    log(link.sheet);\n"
            + "  };\n"
            + "  document.head.appendChild(link);\n"
            + "</script></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "style.css"), ".a { color: red }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * A disabled link has no sheet.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "null"})
    public void sheetDisabled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var link = document.createElement('link');\n"
            + "  link.rel = 'stylesheet';\n"
            + "  link.href = 'style.css';\n"
            + "  link.onload = function() {\n"
            + "    log(link.sheet != null);\n"
            + "    link.disabled = true;\n"
            + "    log(link.sheet);\n"
            + "  };\n"
            + "  document.head.appendChild(link);\n"
            + "</script></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "style.css"), ".a { color: red }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * Only a link to a style sheet has a sheet.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void sheetOtherRel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var link = document.createElement('link');\n"
            + "  log(link.sheet);\n"
            + "  link.rel = 'help';\n"
            + "  link.href = 'style.css';\n"
            + "  document.head.appendChild(link);\n"
            + "  log(link.sheet);\n"
            + "</script></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "style.css"), ".a { color: red }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * The link is part of the html code.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "a", "true"})
    public void sheetOfParsedLink() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><link id='a' rel='stylesheet' href='style.css'></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var link = document.getElementById('a');\n"
            + "  log(link.sheet.cssRules.length);\n"
            + "  log(link.sheet.ownerNode.id);\n"
            + "  log(link.sheet === link.sheet);\n"
            + "</script></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "style.css"), ".a { color: red }", MimeType.TEXT_CSS);
        loadPageVerifyTitle2(html);
    }

    /**
     * The style sheet is loaded later; there is no sheet up to this point.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "appended", "load true"})
    public void sheetNotLoaded() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.onload = function() {\n"
            + "    var link = document.createElement('link');\n"
            + "    link.rel = 'stylesheet';\n"
            + "    link.href = 'style.css';\n"
            + "    link.onload = function() { log('load ' + (link.sheet != null)); };\n"
            + "    document.head.appendChild(link);\n"
            + "    log(link.sheet);\n"
            + "    log('appended');\n"
            + "  }\n"
            + "</script></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "style.css"), ".a { color: red }", MimeType.TEXT_CSS);
        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }
}
