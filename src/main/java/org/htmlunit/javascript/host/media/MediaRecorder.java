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

import static org.htmlunit.BrowserVersionFeatures.JS_MEDIA_RECORDER_WEBM_AND_OGG_ONLY;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxStaticFunction;
import org.htmlunit.javascript.host.event.EventTarget;

/**
 * A JavaScript object for {@code MediaRecorder}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MediaRecorder">MDN Documentation</a>
 */
@JsxClass
public class MediaRecorder extends EventTarget {

    private static final String AUDIO_CODECS = "opus|pcm";
    private static final String VIDEO_CODECS = AUDIO_CODECS
            + "|vp8|vp8\\.0|vp9|vp9\\.0|av1|h264|(av01|avc1|avc3)(\\..+)?";

    // the supported codecs for every container
    private static final Map<String, Pattern> CHROME_TYPES = Map.of(
            "audio/webm", Pattern.compile(AUDIO_CODECS, Pattern.CASE_INSENSITIVE),
            "audio/x-matroska", Pattern.compile(AUDIO_CODECS, Pattern.CASE_INSENSITIVE),
            "video/webm", Pattern.compile(VIDEO_CODECS, Pattern.CASE_INSENSITIVE),
            "video/x-matroska", Pattern.compile(VIDEO_CODECS, Pattern.CASE_INSENSITIVE),
            "audio/mp4", Pattern.compile("opus"),
            "video/mp4", Pattern.compile("opus|vp9|(av01|avc1|avc3)(\\..+)?"));

    private static final Map<String, Pattern> FF_TYPES = Map.of(
            "audio/ogg", Pattern.compile("opus"),
            "audio/webm", Pattern.compile("opus"),
            "video/webm", Pattern.compile("opus|vp8|vp8\\.0"));

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor(requiredArguments = 1)
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns whether the browser is able to record the given type.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments (the mime type)
     * @param funObj the function
     * @return {@code true} if the type is supported
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MediaRecorder/isTypeSupported_static">
     *     MDN Documentation</a>
     */
    @JsxStaticFunction
    public static boolean isTypeSupported(final Context cx, final VarScope scope, final Scriptable thisObj,
            final Object[] args, final Function funObj) {
        if (args.length < 1) {
            throw JavaScriptEngine.typeError("Failed to execute 'isTypeSupported' on 'MediaRecorder': "
                    + "1 argument required, but only 0 present.");
        }

        final String type = JavaScriptEngine.toString(args[0]).trim();
        if (type.isEmpty()) {
            // the browser is free to choose
            return true;
        }

        final boolean webmAndOggOnly =
                getWindow(funObj).getBrowserVersion().hasFeature(JS_MEDIA_RECORDER_WEBM_AND_OGG_ONLY);
        final Map<String, Pattern> supportedTypes = webmAndOggOnly ? FF_TYPES : CHROME_TYPES;

        final String[] parts = type.split(";", 2);
        final Pattern supportedCodecs = supportedTypes.get(parts[0].trim().toLowerCase(Locale.ROOT));
        if (supportedCodecs == null) {
            return false;
        }

        final String codecs = parts.length == 1 ? "" : getCodecs(parts[1]);
        if (codecs.isEmpty()) {
            return true;
        }
        for (final String codec : codecs.split(",", -1)) {
            if (!supportedCodecs.matcher(codec.trim()).matches()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the value of the first {@code codecs} parameter.
     *
     * @param parameters the parameters of the mime type
     * @return the codecs separated by a comma, an empty string if there is no such parameter
     */
    private static String getCodecs(final String parameters) {
        for (final String parameter : parameters.split(";")) {
            final int pos = parameter.indexOf('=');
            if (pos > -1 && "codecs".equalsIgnoreCase(parameter.substring(0, pos).trim())) {
                return parameter.substring(pos + 1).replace('"', ' ').trim();
            }
        }
        return "";
    }
}
