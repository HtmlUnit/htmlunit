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
package org.htmlunit.css;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CssVariables}.
 *
 * @author Ronald Brill
 */
public class CssVariablesTest {

    private static String substitute(final String value, final String... properties) {
        final Map<String, String> map = new HashMap<>();
        for (int i = 0; i < properties.length; i += 2) {
            map.put(properties[i], properties[i + 1]);
        }
        final String result = new CssVariables(map::get).substitute(value);
        return result == null ? null : result.trim().replaceAll("\\s+", " ");
    }

    /**
     * Test.
     */
    @Test
    public void simple() {
        assertEquals("1px solid red", substitute("1px solid var(--c)", "--c", "red"));
        assertEquals("1px solid", substitute("var( --w )solid", "--w", "1px"));
        assertEquals("1px", substitute("VAR(--W)", "--W", "1px", "--w", "2px"));
        assertEquals("\"var(--c)\"", substitute("\"var(--c)\"", "--c", "red"));
        assertEquals("1px", substitute("var(--w", "--w", "1px"));
    }

    /**
     * Test.
     */
    @Test
    public void nested() {
        assertEquals("calc( 1px + 2px)", substitute("calc(var(--a) + 2px)", "--a", "var(--b)", "--b", "1px"));
    }

    /**
     * Test.
     */
    @Test
    public void fallback() {
        assertEquals("1px", substitute("var(--a, 1px)"));
        assertEquals("1px, 2px", substitute("var(--a, 1px, 2px)"));
        assertEquals("2px", substitute("var(--a, var(--b, 2px))"));
        assertEquals("", substitute("var(--a,)"));
        assertNull(substitute("1px var(--a)"));
        assertNull(substitute("1px var(a, 1px)"));
    }

    /**
     * Test.
     */
    @Test
    public void cycle() {
        assertNull(substitute("var(--a)", "--a", "var(--b)", "--b", "var(--a)"));
        assertEquals("3px", substitute("var(--a, 3px)", "--a", "var(--a)"));
    }

    /**
     * The result of the replacement grows exponentially.
     */
    @Test
    public void manyReplacements() {
        final String[] properties = new String[60];
        for (int i = 0; i < 30; i++) {
            properties[2 * i] = "--v" + i;
            properties[2 * i + 1] = i == 0 ? "1px" : "var(--v" + (i - 1) + ") var(--v" + (i - 1) + ")";
        }
        assertNull(substitute("var(--v29)", properties));

        for (int i = 1; i < 30; i++) {
            properties[2 * i + 1] = "var(--v" + (i - 1) + ", x) var(--v" + (i - 1) + ", x)";
        }
        assertNull(substitute("var(--v29)", properties));
    }

    /**
     * Test.
     */
    @Test
    public void env() {
        assertEquals("0px", substitute("env(safe-area-inset-top)"));
        assertEquals("0px", substitute("env(safe-area-inset-top, 7px)"));
        assertEquals("7px", substitute("env(unknown, 7px)"));
        assertNull(substitute("env(unknown)"));
    }
}
