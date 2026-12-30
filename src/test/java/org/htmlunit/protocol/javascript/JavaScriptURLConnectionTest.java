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
package org.htmlunit.protocol.javascript;

import org.htmlunit.SimpleWebTestCase;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link JavaScriptURLConnection}.
 *
 * @author Ronald Brill
 */
public class JavaScriptURLConnectionTest extends SimpleWebTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getScript() throws Exception {
        assertEquals("alert(1)", JavaScriptURLConnection.getScript("javascript:alert(1)"));
        assertEquals("alert(1)", JavaScriptURLConnection.getScript("JavaScript:alert(1)"));
        assertEquals("alert(1)", JavaScriptURLConnection.getScript(" \n\t\u0001javascript:alert(1)"));
        assertEquals("alert(1)", JavaScriptURLConnection.getScript("java\tscr\r\nipt\n:alert(1)"));
        assertEquals(" a:b ", JavaScriptURLConnection.getScript("javascript: a:b "));
        assertEquals("", JavaScriptURLConnection.getScript("javascript:"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getScriptOtherUrl() throws Exception {
        assertNull(JavaScriptURLConnection.getScript(""));
        assertNull(JavaScriptURLConnection.getScript(" "));
        assertNull(JavaScriptURLConnection.getScript("javascript"));
        assertNull(JavaScriptURLConnection.getScript("java script:alert(1)"));
        assertNull(JavaScriptURLConnection.getScript("xjavascript:alert(1)"));
        assertNull(JavaScriptURLConnection.getScript("https://www.htmlunit.org/?javascript:alert(1)"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void decodeScript() throws Exception {
        assertEquals("alert(1)", JavaScriptURLConnection.decodeScript("alert(1)"));
        assertEquals("a b+c", JavaScriptURLConnection.decodeScript("a%20b+c"));
        assertEquals("\u00e4 \u20ac", JavaScriptURLConnection.decodeScript("%C3%A4 %e2%82%ac"));
        assertEquals("5 % 3 %2 %zz", JavaScriptURLConnection.decodeScript("5 % 3 %2 %zz"));
    }
}
