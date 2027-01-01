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
 * Tests for {@link HTMLAreaElement}.
 *
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 * @author Lai Quang Duong
 */
public class HTMLAreaElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "A", "a", "A", "a8", "8Afoo", "8", "@"})
    public void readWriteAccessKey() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><map><area id='a1'/><area id='a2' accesskey='A'/></map><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"
            + "log(a1.accessKey);\n"
            + "log(a2.accessKey);\n"
            + "a1.accessKey = 'a';\n"
            + "a2.accessKey = 'A';\n"
            + "log(a1.accessKey);\n"
            + "log(a2.accessKey);\n"
            + "a1.accessKey = 'a8';\n"
            + "a2.accessKey = '8Afoo';\n"
            + "log(a1.accessKey);\n"
            + "log(a2.accessKey);\n"
            + "a1.accessKey = '8';\n"
            + "a2.accessKey = '@';\n"
            + "log(a1.accessKey);\n"
            + "log(a2.accessKey);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "function HTMLAreaElement() { [native code] }"})
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "  var elem = document.getElementById('a1');\n"
            + "    try {\n"
            + "      log(elem);\n"
            + "      log(HTMLAreaElement);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <map><area id='a1'/><area id='a2' accesskey='A'/></map>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"undefined", "undefined", "undefined", "undefined", "undefined", "undefined", "undefined"},
            FF = {"", "", "text/html", "TExT/hTMl", " text/html ", "application/pdf", "unknown"},
            FF_ESR = {"", "", "text/html", "TExT/hTMl", " text/html ", "application/pdf", "unknown"})
    public void getType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    alertType('idWithout');\n"
            + "    alertType('idEmpty');\n"
            + "    alertType('idText');\n"
            + "    alertType('idCase');\n"
            + "    alertType('idWhitespace');\n"
            + "    alertType('idPdf');\n"
            + "    alertType('idUnknown');\n"
            + "  }\n"
            + "  function alertType(id) {\n"
            + "    var anchor = document.getElementById(id);\n"
            + "    log(anchor.type);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <map><area id='idWithout' href='" + URL_SECOND + "'/></map>\n"
            + "  <map><area id='idEmpty' href='" + URL_SECOND + "' type=''/></map>\n"
            + "  <map><area id='idText' href='" + URL_SECOND + "' type='text/html'/></map>\n"
            + "  <map><area id='idCase' href='" + URL_SECOND + "' type='TExT/hTMl'/></map>\n"
            + "  <map><area id='idWhitespace' href='" + URL_SECOND + "' type=' text/html '/></map>\n"
            + "  <map><area id='idPdf' href='" + URL_SECOND + "' type='application/pdf'/></map>\n"
            + "  <map><area id='idUnknown' href='" + URL_SECOND + "' type='unknown'/></map>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"undefined", "", " TExT/hTMl  ", "unknown", "application/pdf"},
            FF = {"text/html", "", " TExT/hTMl  ", "unknown", "application/pdf"},
            FF_ESR = {"text/html", "", " TExT/hTMl  ", "unknown", "application/pdf"})
    public void setType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    var anchor = document.getElementById('id');\n"
            + "    log(anchor.type);\n"

            + "    anchor.type = '';\n"
            + "    log(anchor.type);\n"

            + "    anchor.type = ' TExT/hTMl  ';\n"
            + "    log(anchor.type);\n"

            + "    anchor.type = 'unknown';\n"
            + "    log(anchor.type);\n"

            + "    anchor.type = 'application/pdf';\n"
            + "    log(anchor.type);\n"

            + "  }\n"
            + "  function alertType(id) {\n"
            + "    var anchor = document.getElementById(id);\n"
            + "    log(anchor.type);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <map><area id='id' href='" + URL_SECOND + "'  type='text/html'/></map>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"[object HTMLButtonElement]", "[object HTMLButtonElement]",
                       "§§URL§§", "http://srv/htmlunit.org"},
            FF = {"[object HTMLButtonElement]", "", "§§URL§§", "http://srv/htmlunit.org"},
            FF_ESR = {"[object HTMLButtonElement]", "", "§§URL§§", "http://srv/htmlunit.org"})
    public void focus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var testNode = document.getElementById('myButton');\n"
            + "      testNode.focus();\n"
            + "      log(document.activeElement);\n"

            + "      testNode = document.getElementById('a1');\n"
            + "      testNode.focus();\n"
            + "      log(document.activeElement);\n"

            + "      testNode = document.getElementById('a2');\n"
            + "      testNode.focus();\n"
            + "      log(document.activeElement);\n"

            + "      testNode = document.getElementById('a3');\n"
            + "      testNode.focus();\n"
            + "      log(document.activeElement);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <button id='myButton'>Press</button>\n"
            + "  <img usemap='#dot'"
                    + " src='data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAUAAAAFCAYAAACNbyblAAAA"
                    + "HElEQVQI12P4//8/w38GIAXDIBKE0DHxgljNBAAO9TXL0Y4OHwAAAABJRU5ErkJggg=='>\n"
            + "  <map name='dot'>\n"
            + "    <area id='a1' shape='rect' coords='0,0,1,1'/>\n"
            + "    <area id='a2' href='' shape='rect' coords='0,0,1,1'/>\n"
            + "    <area id='a3' href='http://srv/htmlunit.org' shape='rect' coords='0,0,1,1'/>\n"
            + "  <map>\n"
            + "</body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a1 clicked", "a2 clicked"})
    public void click() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.getElementById('a1').click();\n"
            + "    document.getElementById('a2').click();\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <img usemap='#dot'"
                        + " src='data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAUAAAAFCAYAAACNbyblAAAA"
                        + "HElEQVQI12P4//8/w38GIAXDIBKE0DHxgljNBAAO9TXL0Y4OHwAAAABJRU5ErkJggg=='>\n"
            + "  <map name='dot'>\n"
            + "    <area id='a1' shape='rect' coords='0,0,1,1' onclick='log(\"a1 clicked\");'/>\n"
            + "    <area id='a2' shape='rect' coords='0 0 2 2' onclick='log(\"a2 clicked\");'/>\n"
            + "  <map>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "alternate help", "prefetch", "prefetch", "not supported", "notsupported"})
    public void readWriteRel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><map><area id='a1'/><area id='a2' rel='alternate help'/></map><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"

            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "a1.rel = 'prefetch';\n"
            + "a2.rel = 'prefetch';\n"
            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "a1.rel = 'not supported';\n"
            + "a2.rel = 'notsupported';\n"
            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https:", "example.com", "8443", "/app/index.html", "?q=test", "#section",
             "example.com:8443", "https://example.com:8443", "user", "pass"})
    public void urlProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a1');\n"
            + "    log(a.protocol);\n"
            + "    log(a.hostname);\n"
            + "    log(a.port);\n"
            + "    log(a.pathname);\n"
            + "    log(a.search);\n"
            + "    log(a.hash);\n"
            + "    log(a.host);\n"
            + "    log(a.origin);\n"
            + "    log(a.username);\n"
            + "    log(a.password);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <map><area id='a1'"
            + " href='https://user:pass@example.com:8443/app/index.html?q=test#section'"
            + " shape='rect' coords='0,0,1,1'/></map>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", ":", "", "", "", "", "", ""})
    public void noHrefAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a1');\n"
            + "    log(a.href);\n"
            + "    log(a.protocol);\n"
            + "    log(a.hostname);\n"
            + "    log(a.port);\n"
            + "    log(a.pathname);\n"
            + "    log(a.search);\n"
            + "    log(a.hash);\n"
            + "    log(a.origin);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <map><area id='a1' shape='rect' coords='0,0,1,1'/></map>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "example.com",
             "", "example.com", "https://example.com"})
    public void defaultPortStripping() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            // http:80
            + "    var a = document.getElementById('a1');\n"
            + "    log(a.port);\n"
            + "    log(a.host);\n"
            // https:443
            + "    var b = document.getElementById('a2');\n"
            + "    log(b.port);\n"
            + "    log(b.host);\n"
            + "    log(b.origin);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <map>\n"
            + "    <area id='a1' href='http://example.com:80/path' shape='rect' coords='0,0,1,1'/>\n"
            + "    <area id='a2' href='https://example.com:443/path' shape='rect' coords='0,0,1,1'/>\n"
            + "  </map>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http:", "http://user:pass@example.com:8080/path/to/page?query=value#fragment",
             "9000", "example.com:9000",
             "", "example.com",
             "other.com",
             "new.com:3000", "3000",
             "/new/path",
             "?new=search", "?no=prefix",
             "#section", "#prefixed",
             "newuser", "secret",
             "https://final.com/done"})
    public void urlSetters() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a1');\n"
            // setProtocol
            + "    a.protocol = 'http';\n"
            + "    log(a.protocol);\n"
            + "    log(a.href);\n"
            // setPort non-default
            + "    a.port = '9000';\n"
            + "    log(a.port);\n"
            + "    log(a.host);\n"
            // setPort default (http:80) - should strip
            + "    a.port = '80';\n"
            + "    log(a.port);\n"
            + "    log(a.host);\n"
            // setHostname
            + "    a.hostname = 'other.com';\n"
            + "    log(a.hostname);\n"
            // setHost with port
            + "    a.host = 'new.com:3000';\n"
            + "    log(a.host);\n"
            + "    log(a.port);\n"
            // setPathname
            + "    a.pathname = '/new/path';\n"
            + "    log(a.pathname);\n"
            // setSearch with and without ?
            + "    a.search = '?new=search';\n"
            + "    log(a.search);\n"
            + "    a.search = 'no=prefix';\n"
            + "    log(a.search);\n"
            // setHash with and without #
            + "    a.hash = 'section';\n"
            + "    log(a.hash);\n"
            + "    a.hash = '#prefixed';\n"
            + "    log(a.hash);\n"
            // setUsername
            + "    a.username = 'newuser';\n"
            + "    log(a.username);\n"
            // setPassword
            + "    a.password = 'secret';\n"
            + "    log(a.password);\n"
            // setHref
            + "    a.href = 'https://final.com/done';\n"
            + "    log(a.href);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <map><area id='a1'"
            + " href='https://user:pass@example.com:8080/path/to/page?query=value#fragment'"
            + " shape='rect' coords='0,0,1,1'/></map>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "alternate", "help"})
    public void relList() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><map><area id='a1'/><area id='a2' rel='alternate help'/></map><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('a1'), a2 = document.getElementById('a2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void setPortInvalid() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "http://example.com/p?q#h"})
    public void setPortEmpty() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"8081", "http://example.com:8081/p?q#h"},
            FF = {"8080", "http://example.com:8080/p?q#h"},
            FF_ESR = {"8080", "http://example.com:8080/p?q#h"})
    public void setPortLeadingDigits() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "8081abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8081", "http://example.com:8081/p?q#h"})
    public void setPortTrailingSpace() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "8081 ");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"example.org:8081", "http://example.org:8081/p?q#h"})
    public void setHostPortTrailingSpace() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org:8081 ");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"8080", "http://example.com:8080/p?q#h"})
    public void setPortOverflow() throws Exception {
        setProperty("port", "http://example.com:8080/p?q#h", "65536");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"example.org:8080", "http://example.org:8080/p?q#h"})
    public void setHostInvalidPort() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org:abc");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"example.org:8080", "http://example.org:8080/p?q#h"})
    public void setHostEmptyPort() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org:");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"example.org:8080", "http://example.org:8080/p?q#h"})
    public void setHostWithoutPort() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"example.org:81", "http://example.org:81/p?q#h"},
            FF = {"example.org:8080", "http://example.org:8080/p?q#h"},
            FF_ESR = {"example.org:8080", "http://example.org:8080/p?q#h"})
    public void setHostLeadingDigitsPort() throws Exception {
        setProperty("host", "http://example.com:8080/p?q#h", "example.org:81abc");
    }

    private void setProperty(final String property, final String url, final String value) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var elem = document.createElement('area');\n"
            + "    elem.href = '" + url + "';\n"
            + "    elem." + property + " = '" + value + "';\n"
            + "    log(elem." + property + ");\n"
            + "    log(elem.getAttribute('href'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void setPortAndHostWithoutHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + "    var elem = document.createElement('area');\n"
            + "    elem.port = '81';\n"
            + "    log(elem.getAttribute('href'));\n"
            + "    elem.host = 'example.org:81';\n"
            + "    log(elem.getAttribute('href'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"download: [][][aBc][ x ]", "[new][][null][undefined][7]", "ping: [][][aBc][ x ]",
                "[new][][null][undefined][7]", "shape: [][][aBc][ x ]", "[new][][null][undefined][7]",
                "target: [][][aBc][ x ]", "[new][][null][undefined][7]"})
    public void stringProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['download', 'download'], ['ping', 'ping'], ['shape', 'shape'], ['target', 'target']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('area');\n"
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
    @Alerts({"noHref: [false][true][true][true]", "[][null][][null][null][null]"})
    public void booleanProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['noHref', 'nohref']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('area');\n"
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
    @Alerts({"referrerPolicy: [][][]", "no-referrer", "no-referrer-when-downgrade", "same-origin",
                "origin", "strict-origin", "origin-when-cross-origin", "strict-origin-when-cross-origin",
                "unsafe-url", "", "New", "null"})
    public void keywordProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('area');\n"
            + "    [['referrerPolicy', 'no-referrer', 'no-referrer-when-downgrade', 'same-origin', 'origin',\n"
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
    @Alerts({"http://a%20b:p@x.y:81/p?q#h",
             "http://a%3Ab%40c:p@x.y:81/p?q#h",
             "http://:p@x.y:81/p?q#h",
             "http://EXAMPLE.org:p@x.y:81/p?q#h",
             "http://a%2Fb:p@x.y:81/p?q#h",
             "http://a%3Fb:p@x.y:81/p?q#h",
             "http://1.2.3:p@x.y:81/p?q#h",
             "http://%C3%BC:p@x.y:81/p?q#h",
             "http://%2Fa%23b%2F..%2Fc:p@x.y:81/p?q#h"})
    public void setUsernameNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a b\",\n"
            + "    \"a:b@c\",\n"
            + "    \"\",\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"1.2.3\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"/a#b/../c\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var elem = document.createElement('area');\n"
            + "    elem.href = 'http://u:p@x.y:81/p?q#h';\n"
            + "    elem.username = value;\n"
            + "    log(elem.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://u:a%20b@x.y:81/p?q#h",
             "http://u:a%3Ab%40c@x.y:81/p?q#h",
             "http://u@x.y:81/p?q#h",
             "http://u:EXAMPLE.org@x.y:81/p?q#h",
             "http://u:a%2Fb@x.y:81/p?q#h",
             "http://u:a%3Fb@x.y:81/p?q#h",
             "http://u:1.2.3@x.y:81/p?q#h",
             "http://u:%C3%BC@x.y:81/p?q#h",
             "http://u:%2Fa%23b%2F..%2Fc@x.y:81/p?q#h"})
    public void setPasswordNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a b\",\n"
            + "    \"a:b@c\",\n"
            + "    \"\",\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"1.2.3\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"/a#b/../c\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var elem = document.createElement('area');\n"
            + "    elem.href = 'http://u:p@x.y:81/p?q#h';\n"
            + "    elem.password = value;\n"
            + "    log(elem.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://u:p@x.y:81/p?q#h",
             "http://u:p@x.y:81/p?q#h",
             "http://u:p@example.org:81/p?q#h",
             "http://u:p@a:81/p?q#h",
             "http://u:p@a:81/p?q#h",
             "http://u:p@1.2.0.3:81/p?q#h",
             "http://u:p@xn--tda:81/p?q#h",
             "http://u:p@x.y:81/p?q#h"})
    public void setHostnameNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a:b@c\",\n"
            + "    \"\",\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"1.2.3\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"/a#b/../c\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var elem = document.createElement('area');\n"
            + "    elem.href = 'http://u:p@x.y:81/p?q#h';\n"
            + "    elem.hostname = value;\n"
            + "    log(elem.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://u:p@x.y:81/a%20b?q#h",
             "http://u:p@x.y:81/a:b@c?q#h",
             "http://u:p@x.y:81/?q#h",
             "http://u:p@x.y:81/EXAMPLE.org?q#h",
             "http://u:p@x.y:81/a/b?q#h",
             "http://u:p@x.y:81/a%3Fb?q#h",
             "http://u:p@x.y:81/1.2.3?q#h",
             "http://u:p@x.y:81/%C3%BC?q#h",
             "http://u:p@x.y:81/c?q#h"})
    public void setPathnameNormalized() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [\n"
            + "    \"a b\",\n"
            + "    \"a:b@c\",\n"
            + "    \"\",\n"
            + "    \"EXAMPLE.org\",\n"
            + "    \"a/b\",\n"
            + "    \"a?b\",\n"
            + "    \"1.2.3\",\n"
            + "    \"\\u00fc\",\n"
            + "    \"/a#b/../c\"\n"
            + "  ].forEach(function(value) {\n"
            + "    var elem = document.createElement('area');\n"
            + "    elem.href = 'http://u:p@x.y:81/p?q#h';\n"
            + "    elem.pathname = value;\n"
            + "    log(elem.href);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Chrome encodes a '|' inside of the path.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"/a%7Cb",
                       "http://x.y/a%7Cb?c|d",
                       "http://x.y/a|b?c|d",
                       "http://x.y/e%7Cf?c|d",
                       "http://x.y/e%7Cf?c|d"},
            FF = {"/a|b",
                       "http://x.y/a|b?c|d",
                       "http://x.y/a|b?c|d",
                       "http://x.y/e|f?c|d",
                       "http://x.y/e|f?c|d"},
            FF_ESR = {"/a|b",
                       "http://x.y/a|b?c|d",
                       "http://x.y/a|b?c|d",
                       "http://x.y/e|f?c|d",
                       "http://x.y/e|f?c|d"})
    public void pipeInPath() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('area');\n"
            + "  elem.href = 'http://x.y/a|b?c|d';\n"
            + "  log(elem.pathname);\n"
            + "  log(elem.href);\n"
            + "  log(elem.getAttribute('href'));\n"
            + "  elem.pathname = '/e|f';\n"
            + "  log(elem.href);\n"
            + "  log(elem.getAttribute('href'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Without a href attribute the properties can not be changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void setPropertiesWithoutHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var elem = document.createElement('area');\n"
            + "    ['protocol', 'username', 'password', 'host', 'hostname', 'port', 'pathname', 'search', 'hash']\n"
            + "      .forEach(p => { elem[p] = p == 'protocol' ? 'https' : '8'; });\n"
            + "    log(elem.getAttribute('href'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * With an invalid url the properties can not be changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://")
    public void setPropertiesInvalidHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    var elem = document.createElement('area');\n"
            + "    elem.href = 'http://';\n"
            + "    ['protocol', 'username', 'password', 'host', 'hostname', 'port', 'pathname', 'search', 'hash']\n"
            + "      .forEach(p => { elem[p] = p == 'protocol' ? 'https' : '8'; });\n"
            + "    log(elem.getAttribute('href'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Without a href there is no url.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[] [:, , , , , , , , , ]")
    public void propertiesWithoutHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('area');\n"
            + "  var values = ['protocol', 'host', 'hostname', 'port', 'pathname',\n"
            + "      'search', 'hash', 'origin', 'username', 'password']\n"
            + "    .map(name => elem[name]);\n"
            + "  log('[' + elem.href + '] [' + values.join(', ') + ']');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The same if the url is invalid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[http://] [:, , , , , , , , , ]")
    public void propertiesInvalidHref() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('area');\n"
            + "  elem.href = 'http://';\n"
            + "  var values = ['protocol', 'host', 'hostname', 'port', 'pathname',\n"
            + "      'search', 'hash', 'origin', 'username', 'password']\n"
            + "    .map(name => elem[name]);\n"
            + "  log('[' + elem.href + '] [' + values.join(', ') + ']');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An empty value removes the hash.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://h/p?q", "http://h/p?q#", "http://h/p?q", "mailto:x"})
    public void setHashEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('area');\n"
            + "  elem.href = 'http://h/p?q#r';\n"
            + "  elem.hash = '';\n"
            + "  log(elem.getAttribute('href'));\n"
            + "  elem.hash = '#';\n"
            + "  log(elem.getAttribute('href'));\n"
            + "  elem.hash = '';\n"
            + "  log(elem.getAttribute('href'));\n"
            + "  elem.href = 'mailto:x#y';\n"
            + "  elem.hash = '';\n"
            + "  log(elem.getAttribute('href'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The value is empty if there is nothing after the delimiter.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("http://h/?# [] []")
    public void emptySearchAndHash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('area');\n"
            + "  elem.href = 'http://h/?#';\n"
            + "  log(elem.href + ' [' + elem.search + '] [' + elem.hash + ']');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The origin of the urls without a tuple origin is null.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null", "null", "null", "null", "null", "null", "http://h", "null"})
    public void originOpaque() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('area');\n"
            + "  ['mailto:a@b.c', 'javascript:void(0)', 'tel:1', 'data:,x', 'about:blank', 'foo://h:1/x', 'urn:x',\n"
            + "      'blob:http://h/x', 'blob:x'].forEach(url => {\n"
            + "    elem.href = url;\n"
            + "    log(elem.origin);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The origin of a file url is opaque in Firefox.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "file://",
            FF = "null",
            FF_ESR = "null")
    public void originFile() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('area');\n"
            + "  elem.href = 'file:///x/y';\n"
            + "  log(elem.origin);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The origin contains only a port that is not the default one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://h", "http://h:81", "https://h", "ftp://h"})
    public void originTuple() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('area');\n"
            + "  ['http://u:p@h:80/x', 'http://h:81/', 'https://h:443/', 'ftp://h/x'].forEach(url => {\n"
            + "    elem.href = url;\n"
            + "    log(elem.origin);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
