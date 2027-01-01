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
package org.htmlunit.protocol.javascript;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.IOUtils;
import org.htmlunit.util.UrlUtils;

/**
 * A URLConnection for supporting JavaScript URLs.
 *
 * @author Mike Bowler
 * @author Ronald Brill
 */
public class JavaScriptURLConnection extends URLConnection {

    /** The JavaScript "URL" prefix. */
    public static final String JAVASCRIPT_PREFIX = "javascript:";

    /** The JavaScript code. */
    private final String content_;

    /**
     * Creates an instance.
     * @param newUrl the JavaScript URL
     */
    public JavaScriptURLConnection(final URL newUrl) {
        super(newUrl);
        content_ = newUrl.toExternalForm().substring(JAVASCRIPT_PREFIX.length());
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the script of a {@code javascript:} url. Like in the browsers the case of the protocol, leading
     * whitespace (and control characters) as well as tabs and line breaks inside of the protocol are ignored.
     *
     * @param url the url
     * @return the script or {@code null} if this is no {@code javascript:} url
     */
    public static String getScript(final String url) {
        int i = 0;
        while (i < url.length() && url.charAt(i) <= ' ') {
            i++;
        }

        int matched = 0;
        while (i < url.length() && matched < JAVASCRIPT_PREFIX.length()) {
            final char ch = url.charAt(i++);
            if (ch != '\t' && ch != '\n' && ch != '\r') {
                if (Character.toLowerCase(ch) != JAVASCRIPT_PREFIX.charAt(matched)) {
                    return null;
                }
                matched++;
            }
        }
        return matched == JAVASCRIPT_PREFIX.length() ? url.substring(i) : null;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Decodes the percent-encoded bytes (as UTF-8) of the script of a {@code javascript:} url.
     *
     * @param script the script
     * @return the decoded script
     */
    public static String decodeScript(final String script) {
        if (script.indexOf('%') < 0) {
            return script;
        }
        return new String(UrlUtils.decodeDataUrl(script.getBytes(UTF_8), false), UTF_8);
    }

    /**
     * This method does nothing in this implementation but is required to be implemented.
     */
    @Override
    public void connect() {
        // Empty.
    }

    /**
     * Returns the input stream - in this case the content of the URL.
     * @return the input stream
     */
    @Override
    public InputStream getInputStream() {
        return IOUtils.toInputStream(content_, StandardCharsets.ISO_8859_1);
    }

}
