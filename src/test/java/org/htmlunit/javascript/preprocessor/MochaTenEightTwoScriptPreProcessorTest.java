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
package org.htmlunit.javascript.preprocessor;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link MochaTenEightTwoScriptPreProcessor}.
 *
 * @author Ronald Brill
 */
public class MochaTenEightTwoScriptPreProcessorTest {

    private static final String URL = "http://localhost/mocha.js";

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void patchAll() throws Exception {
        final String source = mochaSource();
        final String patched = new MochaTenEightTwoScriptPreProcessor().preProcess(null, source, URL, 1, null);
        assertPatched(patched);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void patchAllCrLf() throws Exception {
        final String source = mochaSource().replace("\n", "\r\n");
        final String patched = new MochaTenEightTwoScriptPreProcessor().preProcess(null, source, URL, 1, null);
        assertPatched(patched);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void otherScriptsUnchanged() throws Exception {
        final String source = mochaSource();
        final MochaTenEightTwoScriptPreProcessor processor = new MochaTenEightTwoScriptPreProcessor();

        assertEquals(source, processor.preProcess(null, source, "http://localhost/other.js", 1, null));
        assertEquals(source, processor.preProcess(null, source, URL + "#12", 1, null));

        final String otherVersion = source.replace("// mocha@10.8.2 ", "// mocha@10.8.3 ");
        assertEquals(otherVersion, processor.preProcess(null, otherVersion, URL, 1, null));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void chained() throws Exception {
        final String source = mochaSource();
        final MochaTenEightTwoScriptPreProcessor processor = new MochaTenEightTwoScriptPreProcessor(
                (htmlPage, sourceCode, sourceName, lineNumber, htmlElement) -> sourceCode + "// next");
        final String patched = processor.preProcess(null, source, URL, 1, null);
        assertPatched(patched);
        assertTrue(patched.endsWith("// next"));
    }

    private static void assertPatched(final String patched) {
        assertFalse(patched.contains("class Runner extends EventEmitter"));
        assertFalse(patched.contains("= async function"));
        assertFalse(patched.contains("async runner =>"));
        assertFalse(patched.contains("for await"));
        assertFalse(patched.contains("createInvalidLegacyPluginError(...args)"));
        assertTrue(patched.contains("Object.setPrototypeOf(Runner.prototype, EventEmitter.prototype);"));
    }

    private static String mochaSource() throws Exception {
        try (InputStream in = MochaTenEightTwoScriptPreProcessorTest.class.getClassLoader()
                .getResourceAsStream("libraries/mocha/10.8.2/mocha.js")) {
            // the file might be checked out with windows line endings
            return IOUtils.toString(in, UTF_8).replace("\r\n", "\n");
        }
    }
}
