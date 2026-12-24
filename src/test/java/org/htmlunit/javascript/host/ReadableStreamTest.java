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
package org.htmlunit.javascript.host;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ReadableStream} and {@link ReadableStreamDefaultReader}.
 *
 * @author Ronald Brill
 */
public class ReadableStreamTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object ReadableStreamDefaultReader]", "true", "TypeError", "false", "false-Uint8Array[97]"})
    public void getReader() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function str(r) {\n"
            + "    return r.done + '-' + (r.value ? r.value.constructor.name + '[' + r.value + ']' : r.value);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var stream = new Blob(['a']).stream();\n"
            + "    var reader = stream.getReader();\n"
            + "    log(reader);\n"
            + "    log(stream.locked);\n"
            + "    try { stream.getReader(); log('no error'); } catch(e) { log(e.name); }\n"
            + "    reader.releaseLock();\n"
            + "    reader.releaseLock();\n"
            + "    log(stream.locked);\n"
            + "    stream.getReader({}).read().then(function(r) { log(str(r)); });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "false"})
    public void getReaderInvalidMode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function str(r) {\n"
            + "    return r.done + '-' + (r.value ? r.value.constructor.name + '[' + r.value + ']' : r.value);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var stream = new Blob(['a']).stream();\n"
            + "    try { stream.getReader({mode: 'unknown'}); log('no error'); } catch(e) { log(e.name); }\n"
            + "    log(stream.locked);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "true", "false-Uint8Array[97]"})
    public void readerConstructor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function str(r) {\n"
            + "    return r.done + '-' + (r.value ? r.value.constructor.name + '[' + r.value + ']' : r.value);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var stream = new Blob(['a']).stream();\n"
            + "    try { new ReadableStreamDefaultReader(); log('no error'); } catch(e) { log(e.name); }\n"
            + "    try { new ReadableStreamDefaultReader({}); log('no error'); } catch(e) { log(e.name); }\n"
            + "    var reader = new ReadableStreamDefaultReader(stream);\n"
            + "    try { new ReadableStreamDefaultReader(stream); log('no error'); } catch(e) { log(e.name); }\n"
            + "    log(stream.locked);\n"
            + "    reader.read().then(function(r) { log(str(r)); });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"read TypeError", "cancel TypeError", "closed TypeError"})
    public void released() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function str(r) {\n"
            + "    return r.done + '-' + (r.value ? r.value.constructor.name + '[' + r.value + ']' : r.value);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var reader = new Blob(['a']).stream().getReader();\n"
            + "    reader.releaseLock();\n"
            + "    reader.read().then(null, function(e) {\n"
            + "      log('read ' + e.name);\n"
            + "      return reader.cancel();\n"
            + "    }).then(null, function(e) {\n"
            + "      log('cancel ' + e.name);\n"
            + "      return reader.closed;\n"
            + "    }).then(null, function(e) {\n"
            + "      log('closed ' + e.name);\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"locked TypeError", "undefined", "true-undefined", "true", "undefined", "true-undefined"})
    public void cancel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function str(r) {\n"
            + "    return r.done + '-' + (r.value ? r.value.constructor.name + '[' + r.value + ']' : r.value);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var stream = new Blob(['a']).stream();\n"
            + "    var reader = stream.getReader();\n"
            + "    stream.cancel().then(null, function(e) {\n"
            + "      log('locked ' + e.name);\n"
            + "      return reader.cancel('reason');\n"
            + "    }).then(function(r) {\n"
            + "      log(r);\n"
            + "      return reader.read();\n"
            + "    }).then(function(r) {\n"
            + "      log(str(r));\n"
            + "      log(stream.locked);\n"
            + "      stream = new Blob(['a']).stream();\n"
            + "      return stream.cancel();\n"
            + "    }).then(function(r) {\n"
            + "      log(r);\n"
            + "      return stream.getReader().read();\n"
            + "    }).then(function(r) {\n"
            + "      log(str(r));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "read", "closed undefined"})
    public void closed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function str(r) {\n"
            + "    return r.done + '-' + (r.value ? r.value.constructor.name + '[' + r.value + ']' : r.value);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var reader = new Blob(['a']).stream().getReader();\n"
            + "    log(reader.closed === reader.closed);\n"
            + "    reader.closed.then(function(r) { log('closed ' + r); });\n"
            + "    reader.read().then(function(r) { log('read'); return reader.read(); });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rejected TypeError"})
    public void closedRejectedByRelease() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function str(r) {\n"
            + "    return r.done + '-' + (r.value ? r.value.constructor.name + '[' + r.value + ']' : r.value);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var reader = new ReadableStream().getReader();\n"
            + "    reader.closed.then(function() { log('resolved'); }, function(e) { log('rejected ' + e.name); });\n"
            + "    reader.releaseLock();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "timeout"})
    public void withoutSource() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function str(r) {\n"
            + "    return r.done + '-' + (r.value ? r.value.constructor.name + '[' + r.value + ']' : r.value);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    var stream = new ReadableStream();\n"
            + "    log(stream.locked);\n"
            + "    var reader = stream.getReader();\n"
            + "    log(stream.locked);\n"
            + "    reader.read().then(function(r) { log('read'); });\n"
            + "    reader.closed.then(function(r) { log('closed'); });\n"
            + "    window.setTimeout(function() { log('timeout'); }, 50);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }
}
