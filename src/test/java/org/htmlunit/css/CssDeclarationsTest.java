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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;

import org.htmlunit.BrowserVersion;
import org.htmlunit.cssparser.dom.CSSStyleDeclarationImpl;
import org.htmlunit.cssparser.parser.selector.SelectorSpecificity;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CssDeclarations}.
 *
 * @author Ronald Brill
 */
public class CssDeclarationsTest {

    private static String toString(final Map<String, StyleElement> block) {
        final StringBuilder sb = new StringBuilder();
        for (final StyleElement element : block.values()) {
            sb.append(element.getName()).append('=').append(element.getValue()).append(';');
        }
        return sb.toString();
    }

    private static LinkedHashMap<String, StyleElement> parse(final String style) {
        final CSSStyleDeclarationImpl declaration = new CSSStyleDeclarationImpl(null);
        declaration.setCssText(style);
        return CssDeclarations.parse(declaration.getProperties(),
                SelectorSpecificity.FROM_STYLE_ATTRIBUTE, BrowserVersion.CHROME, false);
    }

    private static LinkedHashMap<String, StyleElement> parseSimple(final String style) {
        return CssDeclarations.parseSimple(style,
                SelectorSpecificity.FROM_STYLE_ATTRIBUTE, BrowserVersion.CHROME, false);
    }

    /**
     * The result has to be the same as the one of the css parser.
     */
    @Test
    public void parseSimple() {
        final String[] styles = {
            "display: none",
            "display:none;",
            "display:none; ",
            "display:none;;width:10px",
            "margin: 0 auto; margin-top: 1.5em",
            "margin-top: 1.5em; margin: 0 auto",
            "border: 1px solid RED; color: Blue",
            "border: 1px foo",
            "opacity: 0.5; z-index: -1; width: 33.33%",
            "foo: bar"};
        for (final String style : styles) {
            assertEquals(toString(parse(style)), toString(parseSimple(style)), style);
        }
    }

    /**
     * The css parser is required for all these ones.
     */
    @Test
    public void parseSimpleNotSupported() {
        final String[] styles = {
            "display", "display:", "display: ;", "DISPLAY: none", "display : none", "--a: 1px",
            "color: #fff", "color: red !important", "color: INHERIT", "background: url(a.png)",
            "font-family: 'Arial'", "font-family: a, b", "width: 010px", "width: 1.0px", "width: .5px", "width: +1px",
            "width: 1PX", "width: 1rem", "width: -0px", "width: 12345678px", "margin: 1px  2px", "margin: 1px ;",
            "/* x */ color: red", "color\\3a: red"};
        for (final String style : styles) {
            assertNull(parseSimple(style), style);
        }
    }

    /**
     * Test.
     */
    @Test
    public void isNormalized() {
        assertTrue(CssDeclarations.isNormalized("width", "10px", BrowserVersion.CHROME));
        assertFalse(CssDeclarations.isNormalized("width", "10.0px", BrowserVersion.CHROME));
        assertTrue(CssDeclarations.isNormalized("margin", "10.0px", BrowserVersion.CHROME));
        assertFalse(CssDeclarations.isNormalized("color", "#fff", BrowserVersion.CHROME));
    }
}
