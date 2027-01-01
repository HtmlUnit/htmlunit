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
package org.htmlunit.javascript.host.media;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link MediaRecorder}.
 *
 * @author Ronald Brill
 */
public class MediaRecorderTest extends WebDriverTestCase {

    /**
     * The browser is free to choose if there is no type.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void empty() throws Exception {
        test("  var types = [];\n"
                + "  types.push('');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * The container webm.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void webm() throws Exception {
        test("  var types = [];\n"
                + "  types.push('audio/webm');\n"
                + "  types.push('video/webm');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * The container mp4.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true"},
            FF = {"false", "false"},
            FF_ESR = {"false", "false"})
    public void mp4() throws Exception {
        test("  var types = [];\n"
                + "  types.push('audio/mp4');\n"
                + "  types.push('video/mp4');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * The container matroska.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true"},
            FF = {"false", "false"},
            FF_ESR = {"false", "false"})
    public void matroska() throws Exception {
        test("  var types = [];\n"
                + "  types.push('audio/x-matroska');\n"
                + "  types.push('video/x-matroska');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * The container ogg.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"false", "false"},
            FF = {"true", "false"},
            FF_ESR = {"true", "false"})
    public void ogg() throws Exception {
        test("  var types = [];\n"
                + "  types.push('audio/ogg');\n"
                + "  types.push('video/ogg');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Not supported containers.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "false", "false"})
    public void unsupportedContainer() throws Exception {
        test("  var types = [];\n"
                + "  types.push('audio/mpeg');\n"
                + "  types.push('audio/wav');\n"
                + "  types.push('video/quicktime');\n"
                + "  types.push('video/3gpp');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Not a type for audio or video.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "false", "false"})
    public void invalidType() throws Exception {
        test("  var types = [];\n"
                + "  types.push('text/plain');\n"
                + "  types.push('image/png');\n"
                + "  types.push('webm');\n"
                + "  types.push('undefined');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Codecs for audio/webm.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true", "false", "false", "false"},
            FF = {"true", "false", "false", "false", "false"},
            FF_ESR = {"true", "false", "false", "false", "false"})
    public void audioWebmCodecs() throws Exception {
        test("  var types = [];\n"
                + "  types.push('audio/webm;codecs=opus');\n"
                + "  types.push('audio/webm;codecs=pcm');\n"
                + "  types.push('audio/webm;codecs=vorbis');\n"
                + "  types.push('audio/webm;codecs=vp8');\n"
                + "  types.push('audio/webm;codecs=abc');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Codecs for video/webm.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true", "true", "true"},
            FF = {"true", "true", "false", "false"},
            FF_ESR = {"true", "true", "false", "false"})
    public void videoWebmCodecsVp() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/webm;codecs=vp8');\n"
                + "  types.push('video/webm;codecs=vp8.0');\n"
                + "  types.push('video/webm;codecs=vp9');\n"
                + "  types.push('video/webm;codecs=vp9.0');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Codecs for video/webm.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true", "true"},
            FF = {"false", "false", "false"},
            FF_ESR = {"false", "false", "false"})
    public void videoWebmCodecsAv1() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/webm;codecs=av1');\n"
                + "  types.push('video/webm;codecs=av01');\n"
                + "  types.push('video/webm;codecs=av01.0.04M.08');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Codecs for video/webm.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true", "true", "true"},
            FF = {"false", "false", "false", "false"},
            FF_ESR = {"false", "false", "false", "false"})
    public void videoWebmCodecsH264() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/webm;codecs=h264');\n"
                + "  types.push('video/webm;codecs=avc1');\n"
                + "  types.push('video/webm;codecs=avc1.42E01E');\n"
                + "  types.push('video/webm;codecs=avc3');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Codecs for video/webm.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false", "false", "false"})
    public void videoWebmCodecsUnsupported() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/webm;codecs=vorbis');\n"
                + "  types.push('video/webm;codecs=hevc');\n"
                + "  types.push('video/webm;codecs=mp3');\n"
                + "  types.push('video/webm;codecs=abc');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * All codecs have to be supported.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true", "true", "false"},
            FF = {"true", "false", "true", "false"},
            FF_ESR = {"true", "false", "true", "false"})
    public void videoWebmMultipleCodecs() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/webm;codecs=vp8,opus');\n"
                + "  types.push('video/webm;codecs=vp9,opus');\n"
                + "  types.push('video/webm;codecs=opus,vp8');\n"
                + "  types.push('video/webm;codecs=vp8,vorbis');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Codecs for video/mp4.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true", "true", "true", "false", "false"},
            FF = {"false", "false", "false", "false", "false", "false"},
            FF_ESR = {"false", "false", "false", "false", "false", "false"})
    public void mp4Codecs() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/mp4;codecs=opus');\n"
                + "  types.push('video/mp4;codecs=vp9');\n"
                + "  types.push('video/mp4;codecs=av01');\n"
                + "  types.push('video/mp4;codecs=avc1.42E01E,opus');\n"
                + "  types.push('video/mp4;codecs=vp8');\n"
                + "  types.push('video/mp4;codecs=h264');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * The support of AAC depends on the platform.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "true"},
            FF = {"false", "false"},
            FF_ESR = {"false", "false"})
    @HtmlUnitNYI(CHROME = {"false", "false"},
            EDGE = {"false", "false"})
    public void mp4CodecAac() throws Exception {
        test("  var types = [];\n"
                + "  types.push('audio/mp4;codecs=mp4a.40.2');\n"
                + "  types.push('video/mp4;codecs=avc1.42E01E,mp4a.40.2');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * The container is not case sensitive.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void containerIgnoresCase() throws Exception {
        test("  var types = [];\n"
                + "  types.push('AUDIO/WEBM');\n"
                + "  types.push('Video/WebM');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * The list of the codecs might be quoted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void quotedCodecs() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/webm;codecs=\"vp8,opus\"');\n"
                + "  types.push('video/webm; codecs=\"vp8, opus\"');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * An empty entry is not a valid codec.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void emptyCodec() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/webm;codecs=vp8,');\n"
                + "  types.push('video/webm;codecs=,vp8');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
    }

    /**
     * Other parameters are ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true"})
    public void otherParameter() throws Exception {
        test("  var types = [];\n"
                + "  types.push('video/webm;foo=bar');\n"
                + "  types.push('video/webm;foo=bar;codecs=vp8');\n"
                + "  types.push('video/webm;CODECS=vp8');\n"
                + "  types.forEach(function(type) { log(MediaRecorder.isTypeSupported(type)); });\n");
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
                + "    log(MediaRecorder.isTypeSupported());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The argument is converted to a string.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "false"})
    public void undefinedAndNull() throws Exception {
        test("  log(MediaRecorder.isTypeSupported(undefined));\n"
                + "  log(MediaRecorder.isTypeSupported(null));\n");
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
