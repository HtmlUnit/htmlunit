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
package org.htmlunit.javascript;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.htmlunit.corejs.javascript.EcmaError;
import org.htmlunit.corejs.javascript.Undefined;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the static helpers of {@link HtmlUnitScriptable}.
 *
 * @author Ronald Brill
 */
public class HtmlUnitScriptable3Test {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toFiniteDouble() throws Exception {
        assertEquals(0d, HtmlUnitScriptable.toFiniteDouble(0));
        assertEquals(1.5d, HtmlUnitScriptable.toFiniteDouble(1.5d));
        assertEquals(-7d, HtmlUnitScriptable.toFiniteDouble(-7));
        assertEquals(Double.MAX_VALUE, HtmlUnitScriptable.toFiniteDouble(Double.MAX_VALUE));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toFiniteDoubleConversion() throws Exception {
        assertEquals(0.25d, HtmlUnitScriptable.toFiniteDouble("0.25"));
        assertEquals(0d, HtmlUnitScriptable.toFiniteDouble(""));
        assertEquals(1d, HtmlUnitScriptable.toFiniteDouble(Boolean.TRUE));
        assertEquals(0d, HtmlUnitScriptable.toFiniteDouble(null));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toFiniteDoubleNaN() throws Exception {
        assertNonFinite(Double.NaN);
        assertNonFinite("abc");
        assertNonFinite(Undefined.instance);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void toFiniteDoubleInfinity() throws Exception {
        assertNonFinite(Double.POSITIVE_INFINITY);
        assertNonFinite(Double.NEGATIVE_INFINITY);
        assertNonFinite("Infinity");
    }

    private static void assertNonFinite(final Object value) {
        final EcmaError e = assertThrows(EcmaError.class, () -> HtmlUnitScriptable.toFiniteDouble(value));
        assertEquals("TypeError", e.getName());
        assertTrue(e.getMessage().contains("non-finite"), e.getMessage());
    }
}
