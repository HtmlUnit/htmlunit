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
import org.htmlunit.junit.annotation.HtmlUnitNYI;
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

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"autoplay boolean false",
                       "controls boolean false",
                       "loop boolean false",
                       "muted boolean false",
                       "defaultMuted boolean false",
                       "preload string metadata",
                       "crossOrigin object null",
                       "volume number 1",
                       "playbackRate number 1",
                       "defaultPlaybackRate number 1",
                       "preservesPitch boolean true",
                       "currentTime number 0",
                       "duration number NaN",
                       "paused boolean true",
                       "ended boolean false",
                       "seeking boolean false",
                       "error object null",
                       "networkState number 0",
                       "readyState number 0",
                       "videoWidth number 0",
                       "videoHeight number 0",
                       "disablePictureInPicture boolean false"},
            FF = {"autoplay boolean false",
                  "controls boolean false",
                  "loop boolean false",
                  "muted boolean false",
                  "defaultMuted boolean false",
                  "preload string auto",
                  "crossOrigin object null",
                  "volume number 1",
                  "playbackRate number 1",
                  "defaultPlaybackRate number 1",
                  "preservesPitch boolean true",
                  "currentTime number 0",
                  "duration number NaN",
                  "paused boolean true",
                  "ended boolean false",
                  "seeking boolean false",
                  "error object null",
                  "networkState number 0",
                  "readyState number 0",
                  "videoWidth number 0",
                  "videoHeight number 0",
                  "disablePictureInPicture boolean false"},
            FF_ESR = {"autoplay boolean false",
                      "controls boolean false",
                      "loop boolean false",
                      "muted boolean false",
                      "defaultMuted boolean false",
                      "preload string auto",
                      "crossOrigin object null",
                      "volume number 1",
                      "playbackRate number 1",
                      "defaultPlaybackRate number 1",
                      "preservesPitch boolean true",
                      "currentTime number 0",
                      "duration number NaN",
                      "paused boolean true",
                      "ended boolean false",
                      "seeking boolean false",
                      "error object null",
                      "networkState number 0",
                      "readyState number 0",
                      "videoWidth number 0",
                      "videoHeight number 0",
                      "disablePictureInPicture boolean false"})
    @HtmlUnitNYI(FF = {"autoplay boolean false",
                       "controls boolean false",
                       "loop boolean false",
                       "muted boolean false",
                       "defaultMuted boolean false",
                       "preload string metadata",
                       "crossOrigin object null",
                       "volume number 1",
                       "playbackRate number 1",
                       "defaultPlaybackRate number 1",
                       "preservesPitch boolean true",
                       "currentTime number 0",
                       "duration number NaN",
                       "paused boolean true",
                       "ended boolean false",
                       "seeking boolean false",
                       "error object null",
                       "networkState number 0",
                       "readyState number 0",
                       "videoWidth number 0",
                       "videoHeight number 0",
                       "disablePictureInPicture boolean false"},
            FF_ESR = {"autoplay boolean false",
                      "controls boolean false",
                      "loop boolean false",
                      "muted boolean false",
                      "defaultMuted boolean false",
                      "preload string metadata",
                      "crossOrigin object null",
                      "volume number 1",
                      "playbackRate number 1",
                      "defaultPlaybackRate number 1",
                      "preservesPitch boolean true",
                      "currentTime number 0",
                      "duration number NaN",
                      "paused boolean true",
                      "ended boolean false",
                      "seeking boolean false",
                      "error object null",
                      "networkState number 0",
                      "readyState number 0",
                      "videoWidth number 0",
                      "videoHeight number 0",
                      "disablePictureInPicture boolean false"})
    public void defaultValues() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('video');\n"
            + "  ['autoplay', 'controls', 'loop', 'muted', 'defaultMuted', 'preload', 'crossOrigin',\n"
            + "   'volume', 'playbackRate', 'defaultPlaybackRate', 'preservesPitch', 'currentTime', 'duration',\n"
            + "   'paused', 'ended', 'seeking', 'error', 'networkState', 'readyState',\n"
            + "   'videoWidth', 'videoHeight', 'disablePictureInPicture'].forEach(function(prop) {\n"
            + "    log(prop + ' ' + typeof elem[prop] + ' ' + elem[prop]);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false",
             "true",
             "false",
             "true",
             "false",
             "true",
             "false",
             "true",
             "false",
             "true",
             "false",
             "true",
             "false",
             "true",
             "false",
             "true"})
    public void booleanAttributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test(prop, attribute) {\n"
            + "    var elem = document.createElement('video');\n"
            + "    log(elem[prop]);\n"
            + "    elem.setAttribute(attribute, 'false');\n"
            + "    log(elem[prop]);\n"
            + "    elem[prop] = false;\n"
            + "    log(elem.hasAttribute(attribute));\n"
            + "    elem[prop] = 1;\n"
            + "    log(elem.hasAttribute(attribute));\n"
            + "  }\n"
            + "  test('autoplay', 'autoplay');\n"
            + "  test('controls', 'controls');\n"
            + "  test('loop', 'loop');\n"
            + "  test('defaultMuted', 'muted');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "true", "true", "false", "false", "true", "false", "false"})
    public void muted() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.innerHTML = '<video muted></video>';\n"
            + "  var elem = div.firstChild;\n"
            + "  log(elem.muted);\n"
            + "  elem.muted = false;\n"
            + "  log(elem.muted);\n"
            + "  log(elem.hasAttribute('muted'));\n"
            + "  // the attribute is used if the element is created\n"
            + "  log(elem.cloneNode().muted);\n"
            + "\n"
            + "  elem = document.createElement('video');\n"
            + "  log(elem.muted);\n"
            + "  elem.setAttribute('muted', '');\n"
            + "  log(elem.muted);\n"
            + "  elem.muted = true;\n"
            + "  elem.defaultMuted = false;\n"
            + "  log(elem.muted);\n"
            + "  log(elem.hasAttribute('muted'));\n"
            + "  elem.muted = false;\n"
            + "  log(elem.muted);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"metadata", "auto", "none", "metadata", "auto", "metadata"},
            FF = {"auto", "auto", "none", "metadata", "auto", "auto"},
            FF_ESR = {"auto", "auto", "none", "metadata", "auto", "auto"})
    @HtmlUnitNYI(FF = {"metadata", "auto", "none", "metadata", "auto", "metadata"},
            FF_ESR = {"metadata", "auto", "none", "metadata", "auto", "metadata"})
    public void preloadParse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('video');\n"
            + "  log(elem.preload);\n"
            + "  ['', 'NONE', 'metadata', 'auto', 'x'].forEach(function(value) {\n"
            + "    elem.setAttribute('preload', value);\n"
            + "    log(elem.preload);\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "anonymous", "anonymous", "use-credentials", "null", "false"})
    public void crossOriginParse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('video');\n"
            + "  log(elem.crossOrigin);\n"
            + "  ['', 'x', 'use-credentials', null].forEach(function(value) {\n"
            + "    elem.crossOrigin = value;\n"
            + "    log(elem.crossOrigin);\n"
            + "  });\n"
            + "  log(elem.hasAttribute('crossorigin'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0.5",
             "0",
             "1",
             "0.25",
             "0",
             "IndexSizeError 0.7",
             "IndexSizeError 0.7",
             "TypeError 0.7",
             "TypeError 0.7"})
    public void volume() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  [0.5, 0, 1, '0.25', null, -0.1, 1.1, 'x', NaN].forEach(function(value) {\n"
            + "    var elem = document.createElement('video');\n"
            + "    elem.volume = 0.7;\n"
            + "    try {\n"
            + "      elem.volume = value;\n"
            + "      log(elem.volume);\n"
            + "    } catch(e) { log(e.name + ' ' + elem.volume); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "0", "0.5", "0", "TypeError 1", "2", "0", "0.5", "0", "TypeError 1"})
    public void playbackRate() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['playbackRate', 'defaultPlaybackRate'].forEach(function(prop) {\n"
            + "    [2, 0, 0.5, null, 'x'].forEach(function(value) {\n"
            + "      var elem = document.createElement('video');\n"
            + "      try {\n"
            + "        elem[prop] = value;\n"
            + "        log(elem[prop]);\n"
            + "      } catch(e) { log(e.name + ' ' + elem[prop]); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"NotSupportedError 1", "NotSupportedError 1", "NotSupportedError 1", "1", "1", "1"},
            FF = {"NotSupportedError 1", "100", "0.01", "NS_ERROR_NOT_IMPLEMENTED 1", "16", "0.0625"},
            FF_ESR = {"NotSupportedError 1", "100", "0.01", "NS_ERROR_NOT_IMPLEMENTED 1", "16", "0.0625"})
    @HtmlUnitNYI(FF = {"NotSupportedError 1", "NotSupportedError 1", "NotSupportedError 1", "1", "1", "1"},
            FF_ESR = {"NotSupportedError 1", "NotSupportedError 1", "NotSupportedError 1", "1", "1", "1"})
    public void playbackRateOutOfRange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['playbackRate', 'defaultPlaybackRate'].forEach(function(prop) {\n"
            + "    [-1, 100, 0.01].forEach(function(value) {\n"
            + "      var elem = document.createElement('video');\n"
            + "      try {\n"
            + "        elem[prop] = value;\n"
            + "        log(elem[prop]);\n"
            + "      } catch(e) { log(e.name + ' ' + elem[prop]); }\n"
            + "    });\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1.5", "TypeError 1.5"})
    public void currentTime() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('video');\n"
            + "  elem.currentTime = 1.5;\n"
            + "  log(elem.currentTime);\n"
            + "  try {\n"
            + "    elem.currentTime = 'x';\n"
            + "    log(elem.currentTime);\n"
            + "  } catch(e) { log(e.name + ' ' + elem.currentTime); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "NaN", "false", "null", "0"})
    public void readOnlyProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('video');\n"
            + "  elem.paused = false;\n"
            + "  elem.duration = 5;\n"
            + "  elem.ended = true;\n"
            + "  elem.error = 1;\n"
            + "  elem.readyState = 4;\n"
            + "  log(elem.paused);\n"
            + "  log(elem.duration);\n"
            + "  log(elem.ended);\n"
            + "  log(elem.error);\n"
            + "  log(elem.readyState);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "3", "0", "true"})
    public void networkState() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('video');\n"
            + "  log(elem.networkState);\n"
            + "  elem.src = 'x.mp4';\n"
            + "  log(elem.networkState);\n"
            + "  log(elem.readyState);\n"
            + "  log(elem.paused);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object TimeRanges]",
             "0",
             "IndexSizeError",
             "IndexSizeError",
             "[object TimeRanges]",
             "0",
             "IndexSizeError",
             "IndexSizeError",
             "[object TimeRanges]",
             "0",
             "IndexSizeError",
             "IndexSizeError"})
    public void timeRanges() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('video');\n"
            + "  ['buffered', 'played', 'seekable'].forEach(function(prop) {\n"
            + "    var ranges = elem[prop];\n"
            + "    log(Object.prototype.toString.call(ranges));\n"
            + "    log(ranges.length);\n"
            + "    try { log(ranges.start(0)); } catch(e) { log(e.name); }\n"
            + "    try { log(ranges.end(0)); } catch(e) { log(e.name); }\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"eager", "lazy", "eager", "false", "true"},
            FF = {"undefined", "LAZY", "x", "undefined", "false"},
            FF_ESR = {"undefined", "LAZY", "x", "undefined", "false"})
    public void loadingAndRemotePlayback() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('video');\n"
            + "  log(elem.loading);\n"
            + "  ['LAZY', 'x'].forEach(function(value) {\n"
            + "    elem.loading = value;\n"
            + "    log(elem.loading);\n"
            + "  });\n"
            + "  log(elem.disableRemotePlayback);\n"
            + "  elem.disableRemotePlayback = true;\n"
            + "  log(elem.hasAttribute('disableremoteplayback'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
