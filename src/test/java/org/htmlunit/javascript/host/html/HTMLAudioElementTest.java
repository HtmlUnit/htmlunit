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
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HTMLAudioElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class HTMLAudioElementTest extends WebDriverTestCase {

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
            + "log(HTMLAudioElement.prototype == null);\n"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }


    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLAudioElement]", "function HTMLAudioElement() { [native code] }"})
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var elem = document.getElementById('a1');\n"
            + "    try {\n"
            + "      log(elem);\n"
            + "      log(HTMLAudioElement);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <audio id='a1'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "AUDIO"})
    public void nodeTypeName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<audio id='a' src='horse.mp3'></audio>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var audio = document.getElementById('a');\n"
            + "  log(audio.nodeType);"
            + "  log(audio.nodeName);"
            + "} catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLAudioElement]", "[object Promise]", "done"})
    public void audio() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = new Audio('1.mp3');\n"
            + "    log(a);\n"
            + "    log(a.play());\n"
            + "    log('done');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * Checks whether the specific {@code parent} is an actual parent of the given {@code child}.
     *
     * @param parent the parent host name
     * @param child the child host name
     * @throws Exception if an error occurs
     */
    protected void parentOf(final String parent, final String child) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<title>New Tab</title>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      log(isParentOf(" + parent + ", " + child + "));\n"
            + "    } catch(e) { log('false'); }\n"
            + "  }\n"

            + "  /*\n"
            + "   * Returns true if o1 prototype is parent/grandparent of o2 prototype\n"
            + "   */\n"
            + "  function isParentOf(o1, o2) {\n"
            + "    o1.prototype.myCustomFunction = function() {};\n"
            + "    return o2.prototype.myCustomFunction != undefined;\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    @HtmlUnitNYI(CHROME = "false",
            EDGE = "false",
            FF = "false",
            FF_ESR = "false")
    public void Audio_HTMLAudioElement() throws Exception {
        parentOf("Audio", "HTMLAudioElement");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void HTMLAudioElement_Audio() throws Exception {
        parentOf("HTMLAudioElement", "Audio");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void doNotRetrieveStream() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <audio controls>\n"
            + "    <source src='horse.ogg' type='audio/ogg'>\n"
            + "    <source src='horse.mp3' type='audio/mpeg'>\n"
            + "    Your browser does not support the audio element.\n"
            + "  </audio>\n"
            + "</body></html>";

        loadPage2(html);
        assertEquals(1, getMockWebConnection().getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLAudioElement]", "maybe", "done"})
    public void nullConstructor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = new Audio(null);\n"
            + "    log(a);\n"
            + "    log(a.canPlayType('audio/ogg'));\n"
            + "    log('done');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function")
    public void canPlayType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var elem = document.getElementById('a1');\n"
            + "    log(typeof elem.canPlayType);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <audio id='a1'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLAudioElement]", "1"})
    public void newAudioNodeType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = new Audio();\n"
            + "    log(a);\n"
            + "    log(a.nodeType);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLAudioElement]", "AUDIO"})
    public void newAudioNodeName() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = new Audio();\n"
            + "    log(a);\n"
            + "    log(a.nodeName);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"string", "§§URL§§horse.mp3", "§§URL§§cow.mp3",
             "<audio id=\"a\" src=\"cow.mp3\"></audio>"})
    public void src() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<audio id='a' src='horse.mp3'></audio>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var audio = document.getElementById('a');\n"
            + "  var src = audio.src;\n"
            + "  log(typeof src);"
            + "  log(src);"
            + "  audio.src = 'cow.mp3';\n"
            + "  log(audio.src);"
            + "  log(audio.outerHTML);"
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
    @Alerts({"string", "", "§§URL§§cow.mp3",
             "<audio id=\"a\" src=\"cow.mp3\"><source src=\"horse.mp3\" type=\"audio/mpeg\"></audio>"})
    public void srcChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<audio id='a'><source src='horse.mp3' type='audio/mpeg'></audio>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var audio = document.getElementById('a');\n"
            + "  var src = audio.src;\n"
            + "  log(typeof src);"
            + "  log(src);"
            + "  audio.src = 'cow.mp3';\n"
            + "  log(audio.src);"
            + "  log(audio.outerHTML);"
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
            + "<audio id='a'></audio>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var src = document.getElementById('a').src;\n"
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
            + "<audio id='a' src='horse.mp3'></audio>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var currentSrc = document.getElementById('a').currentSrc;\n"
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
            + "<audio id='a'><source src='horse.mp3' type='audio/mpeg'></audio>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var currentSrc = document.getElementById('a').currentSrc;\n"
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
            + "<audio id='a'></audio>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  var currentSrc = document.getElementById('a').currentSrc;\n"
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
    @Alerts({"autoplay boolean false",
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
             "readyState number 0"})
    public void defaultValues() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('audio');\n"
            + "  ['autoplay', 'controls', 'loop', 'muted', 'defaultMuted', 'preload', 'crossOrigin',\n"
            + "   'volume', 'playbackRate', 'defaultPlaybackRate', 'preservesPitch', 'currentTime', 'duration',\n"
            + "   'paused', 'ended', 'seeking', 'error', 'networkState', 'readyState'].forEach(function(prop) {\n"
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
            + "    var elem = document.createElement('audio');\n"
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
            + "  div.innerHTML = '<audio muted></audio>';\n"
            + "  var elem = div.firstChild;\n"
            + "  log(elem.muted);\n"
            + "  elem.muted = false;\n"
            + "  log(elem.muted);\n"
            + "  log(elem.hasAttribute('muted'));\n"
            + "  // the attribute is used if the element is created\n"
            + "  log(elem.cloneNode().muted);\n"
            + "\n"
            + "  elem = document.createElement('audio');\n"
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
    @Alerts({"metadata", "auto", "none", "metadata", "auto", "metadata"})
    public void preloadParse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var elem = document.createElement('audio');\n"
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
            + "  var elem = document.createElement('audio');\n"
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
            + "    var elem = document.createElement('audio');\n"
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
            + "      var elem = document.createElement('audio');\n"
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
    @Alerts({"NotSupportedError 1", "NotSupportedError 1", "NotSupportedError 1", "1", "1", "1"})
    public void playbackRateOutOfRange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['playbackRate', 'defaultPlaybackRate'].forEach(function(prop) {\n"
            + "    [-1, 100, 0.01].forEach(function(value) {\n"
            + "      var elem = document.createElement('audio');\n"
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
            + "  var elem = document.createElement('audio');\n"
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
            + "  var elem = document.createElement('audio');\n"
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
            + "  var elem = document.createElement('audio');\n"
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
            + "  var elem = document.createElement('audio');\n"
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
            + "  var elem = document.createElement('audio');\n"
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
