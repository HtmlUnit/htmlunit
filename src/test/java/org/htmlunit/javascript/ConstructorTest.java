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
package org.htmlunit.javascript;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for the constructors of the host objects ({@link HostConstructor}).
 *
 * @author Ronald Brill
 */
public class ConstructorTest extends WebDriverTestCase {

    /**
     * A missing required argument throws a TypeError.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError",
             "TypeError"})
    public void missingArgument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    [() => new Event(), () => new MouseEvent(), () => new CustomEvent(), () => new FontFace('a'),\n"
            + "     () => new File([]), () => new URL(), () => new IntersectionObserver(), () => new VTTCue(1, 2)]\n"
            + "      .forEach(f => error(f));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The message names the class and the number of arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Failed\\sto\\sconstruct\\s'Event':\\s1\\sargument\\srequired,\\sbut\\sonly\\s0\\spresent.",
             "Failed\\sto\\sconstruct\\s'FontFace':\\s2\\sarguments\\srequired,\\sbut\\sonly\\s1\\spresent."})
    public void missingArgumentMessage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    try { new Event(); } catch(e) { log(e.message); }\n"
            + "    try { new FontFace('a'); } catch(e) { log(e.message); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An undefined argument is not a missing one.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "null"})
    public void undefinedArgument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    log(new Event(undefined).type);\n"
            + "    log(new Event(null).type);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The length is the number of the required arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "3", "0", "0", "0", "0", "0"})
    public void length() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    log(Event.length);\n"
            + "    log(File.length);\n"
            + "    log(VTTCue.length);\n"
            + "    log(Blob.length);\n"
            + "    log(Element.length);\n"
            + "    log(Image.length);\n"
            + "    log(Option.length);\n"
            + "    log(Audio.length);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A constructor can not be called as a function.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void withoutNew() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    [() => Event('x'), () => DOMRect(), () => Element(), () => Image(), () => Option(), () => Audio(),\n"
            + "     () => Event.call({}, 'x')].forEach(f => error(f));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * These classes have no public constructor, also not with arguments.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError",
             "TypeError", "TypeError"})
    public void illegalConstructor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    [() => new Element('a'), () => new HTMLDivElement(), () => new SVGRect(), () => new Storage(),\n"
            + "     () => new CharacterData('a'), () => new StyleSheet(), () => new IDBDatabase(), () => new Location(),\n"
            + "     () => new HTMLOptionElement('a')].forEach(f => error(f));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The audio nodes without a public constructor.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void illegalAudioNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var context = new AudioContext();\n"
            + "    [AudioNode, AudioScheduledSourceNode, AudioDestinationNode, ScriptProcessorNode, AudioParam]\n"
            + "      .forEach(c => error(() => new c(context)));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The subclasses can have a public constructor.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object\\sText]", "[object\\sComment]", "[object\\sCSSStyleSheet]",
             "[object\\sXMLHttpRequest]", "[object\\sVTTCue]", "[object\\sPerformanceMark]",
             "[object\\sGainNode]", "[object\\sOscillatorNode]", "1"})
    public void illegalConstructorSubclass() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    log(Object.prototype.toString.call(new Text('a')));\n"
            + "    log(new Comment('a'));\n"
            + "    log(new CSSStyleSheet());\n"
            + "    log(new XMLHttpRequest());\n"
            + "    log(new VTTCue(1, 2, 'a'));\n"
            + "    log(new PerformanceMark('a'));\n"
            + "    log(new GainNode(new AudioContext()));\n"
            + "    log(new OscillatorNode(new AudioContext()));\n"
            + "    log(new AudioContext().createGain().gain.value);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Audio, Image, and Option are additional constructors of the element classes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "[object\\sHTMLAudioElement]", "true", "true", "true",
             "[object\\sHTMLImageElement]", "true", "true", "true", "[object\\sHTMLOptionElement]"})
    public void additionalConstructors() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    [[Audio, HTMLAudioElement], [Image, HTMLImageElement], [Option, HTMLOptionElement]].forEach(a => {\n"
            + "      var elem = new a[0]();\n"
            + "      log(a[0].prototype === a[1].prototype);\n"
            + "      log(elem.constructor === a[1]);\n"
            + "      log(elem instanceof a[0]);\n"
            + "      log(Object.prototype.toString.call(elem));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The arguments of Image() are the size.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<img>", "<img\\swidth=\"10\">", "<img\\swidth=\"10\"\\sheight=\"20\">",
             "<img\\swidth=\"30\"\\sheight=\"0\">"})
    public void imageSize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function test() {\n"
            + "    log(new Image().outerHTML);\n"
            + "    log(new Image(10).outerHTML);\n"
            + "    log(new Image(10, 20).outerHTML);\n"
            + "    log(new Image('30', 'x').outerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * One of the properties sdpMid and sdpMLineIndex is required.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "[object\\sRTCIceCandidate]",
             "[object\\sRTCIceCandidate]"})
    public void rtcIceCandidate() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "  function error(f) {\n"
            + "    try { f(); log('no error'); } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "  function test() {\n"
            + "    [undefined, null, {}, { sdpMid: null, sdpMLineIndex: null }]\n"
            + "      .forEach(init => error(() => new RTCIceCandidate(init)));\n"
            + "    log(new RTCIceCandidate({ sdpMid: '0' }));\n"
            + "    log(new RTCIceCandidate({ sdpMLineIndex: 0 }));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
