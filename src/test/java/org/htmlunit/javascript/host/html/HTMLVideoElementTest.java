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
 * Tests for {@link HTMLVideoElement}.
 *
 * @author Marc Guillemot
 * @author Frank Danek
 * @author Ronald Brill
 */
public class HTMLVideoElementTest extends WebDriverTestCase {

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
            + "try {\n"
            + "log(HTMLVideoElement.prototype == null);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLVideoElement]", "function HTMLVideoElement() { [native code] }"})
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var elem = document.getElementById('v1');\n"
            + "    try {\n"
            + "      log(elem);\n"
            + "      log(HTMLVideoElement);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <video id='v1'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "VIDEO"})
    public void nodeTypeName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<video id='v' src='flower.mp4'></video>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var video = document.getElementById('v');\n"
            + "  log(video.nodeType);"
            + "  log(video.nodeName);"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string", "§§URL§§flower.mp4", "§§URL§§tree.mp4",
             "<video id=\"v\" src=\"tree.mp4\"></video>"})
    public void src() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<video id='v' src='flower.mp4'></video>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var video = document.getElementById('v');\n"
            + "  var src = video.src;\n"
            + "  log(typeof src);"
            + "  log(src);"
            + "  video.src = 'tree.mp4';\n"
            + "  log(video.src);"
            + "  log(video.outerHTML);"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string", "", "§§URL§§tree.mp4",
        "<video id=\"v\" src=\"tree.mp4\"><source src=\"flower.mp4\" type=\"video/mp4\"></video>"})
    public void srcChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<video id='v'><source src='flower.mp4' type='video/mp4'></video>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var video = document.getElementById('v');\n"
            + "  var src = video.src;\n"
            + "  log(typeof src);"
            + "  log(src);"
            + "  video.src = 'tree.mp4';\n"
            + "  log(video.src);"
            + "  log(video.outerHTML);"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string", ""})
    public void srcNotDefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<video id='v'></video>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var src = document.getElementById('v').src;\n"
            + "  log(typeof src);"
            + "  log(src);"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string", ""})
    public void currentSrc() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<video id='v' src='flower.mp4'></video>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var currentSrc = document.getElementById('v').currentSrc;\n"
            + "  log(typeof currentSrc);"
            + "  log(currentSrc);"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string", ""})
    public void currentSrcChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<video id='v'><source src='flower.mp4' type='video/mp4'></video>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var currentSrc = document.getElementById('v').currentSrc;\n"
            + "  log(typeof currentSrc);"
            + "  log(currentSrc);"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string", ""})
    public void currentSrcNotDefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<video id='v'></video>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var currentSrc = document.getElementById('v').currentSrc;\n"
            + "  log(typeof currentSrc);"
            + "  log(currentSrc);"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function")
    public void canPlayType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<video id='v'></video>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.getElementById('v');\n"
            + "  log(typeof elem.canPlayType);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"7 7", "2147483647 2147483647", "0 0", "0 0", "0 0"})
    public void getDimension() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['7', '2147483647', '3000000000', '99999999999999999999999', '-1'].forEach(function(value) {\n"
            + "    var elem = document.createElement('video');\n"
            + "    elem.setAttribute('width', value);\n"
            + "    elem.setAttribute('height', value);\n"
            + "    log(elem.width + ' ' + elem.height);\n"
            + "  });\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"7 7", "2147483647 2147483647", "0 0", "0 0"})
    public void setDimension() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [7, 2147483647, 3000000000, -1].forEach(function(value) {\n"
            + "    var elem = document.createElement('video');\n"
            + "    elem.width = value;\n"
            + "    elem.height = value;\n"
            + "    log(elem.getAttribute('width') + ' ' + elem.getAttribute('height'));\n"
            + "  });\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"playsInline: [false][true][true][true]", "[][null][][null][null][null]"},
            FF = {"playsInline: [undefined][undefined][undefined][undefined]",
                "[old][old][old][old][old][old]"},
            FF_ESR = {"playsInline: [undefined][undefined][undefined][undefined]",
                "[old][old][old][old][old][old]"})
    public void booleanProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['playsInline', 'playsinline']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('video');\n"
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
    @Alerts({"poster: [][~/][~/rel.html][~/x][https://htmlunit.org/b][~/?q]", "new.html ~/new.html",
                "http://a:b:c/"})
    public void urlProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    ['poster'].forEach(p => {\n"
            + "      var e = document.createElement('video');\n"
            + "      var res = [e[p]];\n"
            + "      ['', 'rel.html', ' /x ', 'https://htmlunit.org/b', '?q'].forEach(v => {\n"
            + "        e.setAttribute(p, v);\n"
            + "        res.push(e[p]);\n"
            + "      });\n"
            + "      log(p + ': ' + res.map(v => '[' + String(v).replace(location.origin, '~') + ']').join(''));\n"
            + "      e[p] = 'new.html';\n"
            + "      log(e.getAttribute(p) + ' ' + e[p].replace(location.origin, '~'));\n"
            + "      e[p] = 'http://a:b:c/';\n"
            + "      log(e[p]);\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
