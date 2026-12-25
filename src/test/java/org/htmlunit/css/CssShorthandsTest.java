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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.htmlunit.BrowserVersion;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CssShorthands}.
 * The expected values are the ones from Firefox.
 *
 * @author Ronald Brill
 */
public class CssShorthandsTest {

    private static final CssShorthands SHORTHANDS = CssShorthands.of(BrowserVersion.FIREFOX);

    /**
     * Splits the value and constructs the value of the shorthand again.
     * @param name the name of the shorthand
     * @param value the value
     * @param expected the expected value of the shorthand
     * @param longhands the expected values of the (first) longhands
     */
    private static void assertShorthand(final String name, final String value, final String expected,
                                            final String... longhands) {
        final Map<String, String> result = SHORTHANDS.expand(name, value, false);
        final List<String> values = new ArrayList<>(result.values());
        assertEquals(List.of(longhands), values.subList(0, Math.min(values.size(), longhands.length)), value);
        assertEquals(expected, SHORTHANDS.serialize(name, result::get, false), value);
    }

    private static void assertInvalid(final String name, final String value) {
        assertTrue(SHORTHANDS.expand(name, value, false).isEmpty(), value);
    }

    /**
     * Test.
     */
    @Test
    public void webkitTextStroke() {
        assertShorthand("-webkit-text-stroke", "1px red", "1px red", "1px", "red");
    }

    /**
     * Test.
     */
    @Test
    public void animationRange() {
        assertShorthand("animation-range", "10%", "10%", "10%", "normal");
        assertShorthand("animation-range", "10% 20%", "10% 20%", "10%", "20%");
        assertShorthand("animation-range", "contain", "contain", "contain", "contain");
        assertShorthand("animation-range", "cover 0% cover 100%", "cover", "cover", "cover");
        assertShorthand("animation-range", "entry", "entry", "entry", "entry");
        assertShorthand("animation-range", "entry 10%", "entry 10%", "entry 10%", "entry");
        assertShorthand("animation-range", "entry 10% exit 20%", "entry 10% exit 20%", "entry 10%", "exit 20%");
        assertShorthand("animation-range", "entry exit", "entry exit", "entry", "exit");
        assertShorthand("animation-range", "normal", "normal", "normal", "normal");
        assertShorthand("animation-range", "normal 10%", "normal 10%", "normal", "10%");
    }

    /**
     * Test.
     */
    @Test
    public void animation() {
        assertShorthand("animation", "\"foo\" 1s", "1s foo", "1s", "ease", "0s", "1", "normal", "none", "running",
                "foo");
        assertShorthand("animation", "1s ease-in", "1s ease-in", "1s", "ease-in", "0s", "1", "normal", "none",
                "running", "none");
        assertShorthand("animation", "1s foo", "1s foo", "1s", "ease", "0s", "1", "normal", "none", "running", "foo");
        assertShorthand("animation", "2s linear 1s infinite alternate foo", "2s linear 1s infinite alternate foo",
                "2s", "linear", "1s", "infinite", "alternate", "none", "running", "foo");
        assertShorthand("animation", "ease ease 1s", "1s ease ease", "1s", "ease", "0s", "1", "normal", "none",
                "running", "ease");
        assertShorthand("animation", "foo", "foo", "auto", "ease", "0s", "1", "normal", "none", "running", "foo");
        assertShorthand("animation", "foo 1s", "1s foo", "1s", "ease", "0s", "1", "normal", "none", "running", "foo");
        assertShorthand("animation", "foo 1s 2s 3", "1s 2s 3 foo", "1s", "ease", "2s", "3", "normal", "none",
                "running", "foo");
        assertShorthand("animation", "foo 1s ease 2s infinite alternate both running",
                "1s 2s infinite alternate both foo", "1s", "ease", "2s", "infinite", "alternate", "both", "running",
                "foo");
        assertShorthand("animation", "foo 1s infinite", "1s infinite foo", "1s", "ease", "0s", "infinite", "normal",
                "none", "running", "foo");
        assertShorthand("animation", "foo 1s, bar 2s", "1s foo, 2s bar", "1s, 2s", "ease, ease", "0s, 0s", "1, 1",
                "normal, normal", "none, none", "running, running", "foo, bar");
        assertShorthand("animation", "foo auto", "foo", "auto", "ease", "0s", "1", "normal", "none", "running",
                "foo");
        assertInvalid("animation", "foo bar");
        assertShorthand("animation", "foo paused", "paused foo", "auto", "ease", "0s", "1", "normal", "none",
                "paused", "foo");
        assertShorthand("animation", "infinite infinite", "infinite infinite", "auto", "ease", "0s", "infinite",
                "normal", "none", "running", "infinite");
        assertShorthand("animation", "none", "none", "auto", "ease", "0s", "1", "normal", "none", "running", "none");
        assertShorthand("animation", "none 1s", "1s", "1s", "ease", "0s", "1", "normal", "none", "running", "none");
        assertShorthand("animation", "reverse 1s", "1s reverse", "1s", "ease", "0s", "1", "reverse", "none",
                "running", "none");
    }

    /**
     * Test.
     */
    @Test
    public void backgroundPosition() {
        assertShorthand("background-position", "0 0", "0px 0px", "0px", "0px");
        assertShorthand("background-position", "10px", "10px center", "10px", "center");
        assertShorthand("background-position", "10px 20px", "10px 20px", "10px", "20px");
        assertInvalid("background-position", "10px 20px 30px");
        assertShorthand("background-position", "10px 20px, left", "10px 20px, left center", "10px, left",
                "20px, center");
        assertShorthand("background-position", "10px center", "10px center", "10px", "center");
        assertShorthand("background-position", "25% 75%", "25% 75%", "25%", "75%");
        assertShorthand("background-position", "bottom", "center bottom", "center", "bottom");
        assertShorthand("background-position", "bottom right", "right bottom", "right", "bottom");
        assertShorthand("background-position", "center", "center center", "center", "center");
        assertShorthand("background-position", "center center", "center center", "center", "center");
        assertShorthand("background-position", "center top 10px", "center top 10px", "center", "top 10px");
        assertInvalid("background-position", "foo");
        assertShorthand("background-position", "left", "left center", "left", "center");
        assertShorthand("background-position", "left 10px top", "left 10px top", "left 10px", "top");
        assertInvalid("background-position", "left left");
        assertShorthand("background-position", "right 10px bottom 20px", "right 10px bottom 20px", "right 10px",
                "bottom 20px");
        assertShorthand("background-position", "right bottom", "right bottom", "right", "bottom");
        assertShorthand("background-position", "top", "center top", "center", "top");
        assertInvalid("background-position", "top 10px");
    }

    /**
     * Test.
     */
    @Test
    public void background() {
        assertShorthand("background", "#FFF", "rgb(255, 255, 255)", "none", "0%", "0%", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgb(255, 255, 255)");
        assertShorthand("background", "0 0", "0px 0px", "none", "0px", "0px", "auto", "repeat", "padding-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "10px", "10px center", "none", "10px", "center", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "10px 20px", "10px 20px", "none", "10px", "20px", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertInvalid("background", "10px 20px 30px");
        assertShorthand("background", "10px top", "10px top", "none", "10px", "top", "auto", "repeat", "padding-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "50% center", "50% center", "none", "50%", "center", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "border-box", "border-box", "none", "0%", "0%", "auto", "repeat", "border-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "bottom left", "left bottom", "none", "left", "bottom", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "center center", "center center", "none", "center", "center", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "center/50%", "center center / 50% auto", "none", "center", "center",
                "50% auto", "repeat", "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "content-box padding-box", "content-box padding-box", "none", "0%", "0%",
                "auto", "repeat", "content-box", "padding-box", "scroll", "rgba(0, 0, 0, 0)");
        assertInvalid("background", "cover");
        assertShorthand("background", "currentcolor", "currentcolor", "none", "0%", "0%", "auto", "repeat",
                "padding-box", "border-box", "scroll", "currentcolor");
        assertShorthand("background", "fixed", "fixed", "none", "0%", "0%", "auto", "repeat", "padding-box",
                "border-box", "fixed", "rgba(0, 0, 0, 0)");
        assertInvalid("background", "foo");
        assertShorthand("background", "left", "left center", "none", "left", "center", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "left 10px", "left 10px", "none", "left", "10px", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "left top", "left top", "none", "left", "top", "auto", "repeat", "padding-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "linear-gradient(red, blue)", "linear-gradient(red, blue)",
                "linear-gradient(red, blue)", "0%", "0%", "auto", "repeat", "padding-box", "border-box", "scroll",
                "rgba(0, 0, 0, 0)");
        assertShorthand("background", "local", "local", "none", "0%", "0%", "auto", "repeat", "padding-box",
                "border-box", "local", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "none", "none", "none", "0%", "0%", "auto", "repeat", "padding-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "none no-repeat 0 0", "0px 0px no-repeat", "none", "0px", "0px", "auto",
                "no-repeat", "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "padding-box", "padding-box", "none", "0%", "0%", "auto", "repeat",
                "padding-box", "padding-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "red", "red", "none", "0%", "0%", "auto", "repeat", "padding-box", "border-box",
                "scroll", "red");
        assertInvalid("background", "red blue");
        assertShorthand("background", "red url(a.png) repeat-x 10px 20px", "url(\"a.png\") 10px 20px repeat-x red",
                "url(\"a.png\")", "10px", "20px", "auto", "repeat-x", "padding-box", "border-box", "scroll", "red");
        assertInvalid("background", "red, url(a.png)");
        assertShorthand("background", "repeat no-repeat", "repeat-x", "none", "0%", "0%", "auto", "repeat-x",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "repeat repeat", "none", "none", "0%", "0%", "auto", "repeat", "padding-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "repeat-x", "repeat-x", "none", "0%", "0%", "auto", "repeat-x", "padding-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "repeat-y scroll", "repeat-y", "none", "0%", "0%", "auto", "repeat-y",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "rgb(1,2,3)", "rgb(1, 2, 3)", "none", "0%", "0%", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgb(1, 2, 3)");
        assertShorthand("background", "right 10px bottom 20px", "right 10px bottom 20px", "none", "right 10px",
                "bottom 20px", "auto", "repeat", "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "right 10px top", "right 10px top", "none", "right 10px", "top", "auto",
                "repeat", "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "top", "center top", "none", "center", "top", "auto", "repeat", "padding-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertInvalid("background", "top 10px");
        assertShorthand("background", "top left 10px", "left 10px top", "none", "left 10px", "top", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "transparent", "transparent", "none", "0%", "0%", "auto", "repeat",
                "padding-box", "border-box", "scroll", "transparent");
        assertShorthand("background", "url(\"\")", "url(\"\")", "url(\"\")", "0%", "0%", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url(\"a b.png\") round space", "url(\"a b.png\") round space",
                "url(\"a b.png\")", "0%", "0%", "auto", "round space", "padding-box", "border-box", "scroll",
                "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url()", "url(\"\")", "url(\"\")", "0%", "0%", "auto", "repeat", "padding-box",
                "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url(a.png)", "url(\"a.png\")", "url(\"a.png\")", "0%", "0%", "auto", "repeat",
                "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url(a.png) 0 0/auto", "url(\"a.png\") 0px 0px", "url(\"a.png\")", "0px", "0px",
                "auto", "repeat", "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url(a.png) 10px 20px / 30px 40px no-repeat fixed content-box red",
                "url(\"a.png\") 10px 20px / 30px 40px no-repeat fixed content-box red", "url(\"a.png\")", "10px",
                "20px", "30px 40px", "no-repeat", "content-box", "content-box", "fixed", "red");
        assertShorthand("background", "url(a.png) center", "url(\"a.png\") center center", "url(\"a.png\")", "center",
                "center", "auto", "repeat", "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url(a.png) center / cover", "url(\"a.png\") center center / cover",
                "url(\"a.png\")", "center", "center", "cover", "repeat", "padding-box", "border-box", "scroll",
                "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url(a.png) no-repeat", "url(\"a.png\") no-repeat", "url(\"a.png\")", "0%",
                "0%", "auto", "no-repeat", "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url(a.png) no-repeat no-repeat", "url(\"a.png\") no-repeat", "url(\"a.png\")",
                "0%", "0%", "auto", "no-repeat", "padding-box", "border-box", "scroll", "rgba(0, 0, 0, 0)");
        assertShorthand("background", "url(a.png), red", "url(\"a.png\"), red", "url(\"a.png\"), none", "0%, 0%",
                "0%, 0%", "auto, auto", "repeat, repeat", "padding-box, padding-box", "border-box, border-box",
                "scroll, scroll", "red");
        assertShorthand("background", "url(a.png), url(b.png)", "url(\"a.png\"), url(\"b.png\")",
                "url(\"a.png\"), url(\"b.png\")", "0%, 0%", "0%, 0%", "auto, auto", "repeat, repeat",
                "padding-box, padding-box", "border-box, border-box", "scroll, scroll", "rgba(0, 0, 0, 0)");
    }

    /**
     * Test.
     */
    @Test
    public void borderBlockColor() {
        assertShorthand("border-block-color", "red", "red", "red", "red");
        assertShorthand("border-block-color", "red blue", "red blue", "red", "blue");
    }

    /**
     * Test.
     */
    @Test
    public void borderBlockStart() {
        assertShorthand("border-block-start", "1px solid red", "1px solid red", "1px", "solid", "red");
    }

    /**
     * Test.
     */
    @Test
    public void borderBlock() {
        assertShorthand("border-block", "1px solid red", "1px solid red", "1px", "1px", "solid", "solid", "red",
                "red");
        assertShorthand("border-block", "solid", "solid", "medium", "medium", "solid", "solid", "currentcolor",
                "currentcolor");
    }

    /**
     * Test.
     */
    @Test
    public void borderColor() {
        assertShorthand("border-color", "RED #fff rgb(1,2,3) transparent",
                "red rgb(255, 255, 255) rgb(1, 2, 3) transparent", "red", "rgb(255, 255, 255)", "rgb(1, 2, 3)",
                "transparent");
        assertShorthand("border-color", "color-mix(in srgb, red, blue)", "color-mix(in srgb, red, blue)",
                "color-mix(in srgb, red, blue)", "color-mix(in srgb, red, blue)", "color-mix(in srgb, red, blue)",
                "color-mix(in srgb, red, blue)");
        assertShorthand("border-color", "currentcolor", "currentcolor", "currentcolor", "currentcolor",
                "currentcolor", "currentcolor");
        assertInvalid("border-color", "foo");
        assertShorthand("border-color", "light-dark(red, blue)", "light-dark(red, blue)", "light-dark(red, blue)",
                "light-dark(red, blue)", "light-dark(red, blue)", "light-dark(red, blue)");
        assertShorthand("border-color", "red", "red", "red", "red", "red", "red");
        assertShorthand("border-color", "red blue", "red blue", "red", "blue", "red", "blue");
        assertShorthand("border-color", "rgba(1, 2, 3, 0.5) hsl(120, 100%, 50%)", "rgba(1, 2, 3, 0.5) rgb(0, 255, 0)",
                "rgba(1, 2, 3, 0.5)", "rgb(0, 255, 0)", "rgba(1, 2, 3, 0.5)", "rgb(0, 255, 0)");
    }

    /**
     * Test.
     */
    @Test
    public void borderImage() {
        assertShorthand("border-image", "30", "30", "none", "30", "1", "0", "stretch");
        assertShorthand("border-image", "fill 30 round space url(a.png)", "url(\"a.png\") 30 fill round space",
                "url(\"a.png\")", "30 fill", "1", "0", "round space");
        assertInvalid("border-image", "foo");
        assertShorthand("border-image", "linear-gradient(red, blue) 1", "linear-gradient(red, blue) 1",
                "linear-gradient(red, blue)", "1", "1", "0", "stretch");
        assertShorthand("border-image", "none", "none", "none", "100%", "1", "0", "stretch");
        assertShorthand("border-image", "stretch", "none", "none", "100%", "1", "0", "stretch");
        assertShorthand("border-image", "url(\"a.png\") 30 fill / 1 / 0", "url(\"a.png\") 30 fill", "url(\"a.png\")",
                "30 fill", "1", "0", "stretch");
        assertShorthand("border-image", "url(a.png)", "url(\"a.png\")", "url(\"a.png\")", "100%", "1", "0",
                "stretch");
        assertShorthand("border-image", "url(a.png) 30", "url(\"a.png\") 30", "url(\"a.png\")", "30", "1", "0",
                "stretch");
        assertShorthand("border-image", "url(a.png) 30 / / 5px", "url(\"a.png\") 30 / / 5px", "url(\"a.png\")", "30",
                "1", "5px", "stretch");
        assertShorthand("border-image", "url(a.png) 30 / 10px", "url(\"a.png\") 30 / 10px", "url(\"a.png\")", "30",
                "10px", "0", "stretch");
        assertShorthand("border-image", "url(a.png) 30 / 10px / 5px stretch", "url(\"a.png\") 30 / 10px / 5px",
                "url(\"a.png\")", "30", "10px", "5px", "stretch");
        assertShorthand("border-image", "url(a.png) 30 round", "url(\"a.png\") 30 round", "url(\"a.png\")", "30", "1",
                "0", "round");
    }

    /**
     * Test.
     */
    @Test
    public void borderInlineEnd() {
        assertShorthand("border-inline-end", "1px solid red", "1px solid red", "1px", "solid", "red");
    }

    /**
     * Test.
     */
    @Test
    public void borderInlineStyle() {
        assertShorthand("border-inline-style", "solid dashed", "solid dashed", "solid", "dashed");
    }

    /**
     * Test.
     */
    @Test
    public void borderInlineWidth() {
        assertShorthand("border-inline-width", "1px", "1px", "1px", "1px");
        assertShorthand("border-inline-width", "1px 2px", "1px 2px", "1px", "2px");
    }

    /**
     * Test.
     */
    @Test
    public void borderInline() {
        assertShorthand("border-inline", "1px solid red", "1px solid red", "1px", "1px", "solid", "solid", "red",
                "red");
    }

    /**
     * Test.
     */
    @Test
    public void borderLeft() {
        assertShorthand("border-left", "2px dotted", "2px dotted", "2px", "dotted", "currentcolor");
    }

    /**
     * Test.
     */
    @Test
    public void borderRadius() {
        assertInvalid("border-radius", "-1px");
        assertShorthand("border-radius", "0", "0px", "0px", "0px", "0px", "0px");
        assertShorthand("border-radius", "10%", "10%", "10%", "10%", "10%", "10%");
        assertShorthand("border-radius", "1px", "1px", "1px", "1px", "1px", "1px");
        assertInvalid("border-radius", "1px /");
        assertShorthand("border-radius", "1px / 2px", "1px / 2px", "1px 2px", "1px 2px", "1px 2px", "1px 2px");
        assertShorthand("border-radius", "1px 2px", "1px 2px", "1px", "2px", "1px", "2px");
        assertShorthand("border-radius", "1px 2px / 3px 4px", "1px 2px / 3px 4px", "1px 3px", "2px 4px", "1px 3px",
                "2px 4px");
        assertShorthand("border-radius", "1px 2px 3px", "1px 2px 3px", "1px", "2px", "3px", "2px");
        assertShorthand("border-radius", "1px 2px 3px 4px", "1px 2px 3px 4px", "1px", "2px", "3px", "4px");
        assertShorthand("border-radius", "1px 2px 3px 4px / 1px 2px 3px 4px", "1px 2px 3px 4px", "1px", "2px", "3px",
                "4px");
        assertInvalid("border-radius", "foo");
    }

    /**
     * Test.
     */
    @Test
    public void borderStyle() {
        assertShorthand("border-style", "SOLID none hidden dotted", "solid none hidden dotted", "solid", "none",
                "hidden", "dotted");
        assertInvalid("border-style", "foo");
        assertShorthand("border-style", "solid", "solid", "solid", "solid", "solid", "solid");
        assertShorthand("border-style", "solid dashed", "solid dashed", "solid", "dashed", "solid", "dashed");
        assertShorthand("border-style", "solid solid solid solid", "solid", "solid", "solid", "solid", "solid");
    }

    /**
     * Test.
     */
    @Test
    public void borderTop() {
        assertShorthand("border-top", "0", "0px", "0px", "none", "currentcolor");
        assertShorthand("border-top", "1px", "1px", "1px", "none", "currentcolor");
        assertShorthand("border-top", "1px solid red", "1px solid red", "1px", "solid", "red");
        assertInvalid("border-top", "foo");
        assertShorthand("border-top", "none", "medium", "medium", "none", "currentcolor");
        assertShorthand("border-top", "red", "red", "medium", "none", "red");
        assertShorthand("border-top", "solid", "solid", "medium", "solid", "currentcolor");
    }

    /**
     * Test.
     */
    @Test
    public void borderWidth() {
        assertInvalid("border-width", "-1px");
        assertShorthand("border-width", "0", "0px", "0px", "0px", "0px", "0px");
        assertInvalid("border-width", "10%");
        assertShorthand("border-width", "1px 1px", "1px", "1px", "1px", "1px", "1px");
        assertShorthand("border-width", "1px 2px 3px 4px", "1px 2px 3px 4px", "1px", "2px", "3px", "4px");
        assertInvalid("border-width", "auto");
        assertShorthand("border-width", "tHin medium thick", "thin medium thick", "thin", "medium", "thick",
                "medium");
        assertShorthand("border-width", "thin", "thin", "thin", "thin", "thin", "thin");
    }

    /**
     * Test.
     */
    @Test
    public void border() {
        assertShorthand("border", "0", "0px", "0px", "0px", "0px", "0px", "none", "none", "none", "none",
                "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertShorthand("border", "0 solid", "0px solid", "0px", "0px", "0px", "0px", "solid", "solid", "solid",
                "solid", "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertShorthand("border", "1px", "1px", "1px", "1px", "1px", "1px", "none", "none", "none", "none",
                "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertInvalid("border", "1px 2px");
        assertShorthand("border", "1px red", "1px red", "1px", "1px", "1px", "1px", "none", "none", "none", "none",
                "red", "red", "red", "red");
        assertShorthand("border", "1px solid", "1px solid", "1px", "1px", "1px", "1px", "solid", "solid", "solid",
                "solid", "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertShorthand("border", "1px solid currentcolor", "1px solid", "1px", "1px", "1px", "1px", "solid", "solid",
                "solid", "solid", "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertShorthand("border", "1px solid red", "1px solid red", "1px", "1px", "1px", "1px", "solid", "solid",
                "solid", "solid", "red", "red", "red", "red");
        assertInvalid("border", "1px solid red foo");
        assertInvalid("border", "5 solid red");
        assertShorthand("border", "THIN DASHED RED", "thin dashed red", "thin", "thin", "thin", "thin", "dashed",
                "dashed", "dashed", "dashed", "red", "red", "red", "red");
        assertShorthand("border", "medium", "medium", "medium", "medium", "medium", "medium", "none", "none", "none",
                "none", "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertShorthand("border", "medium none", "medium", "medium", "medium", "medium", "medium", "none", "none",
                "none", "none", "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertShorthand("border", "medium none currentcolor", "medium", "medium", "medium", "medium", "medium",
                "none", "none", "none", "none", "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertShorthand("border", "none", "medium", "medium", "medium", "medium", "medium", "none", "none", "none",
                "none", "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertShorthand("border", "red", "red", "medium", "medium", "medium", "medium", "none", "none", "none",
                "none", "red", "red", "red", "red");
        assertInvalid("border", "red blue");
        assertShorthand("border", "red solid 1px", "1px solid red", "1px", "1px", "1px", "1px", "solid", "solid",
                "solid", "solid", "red", "red", "red", "red");
        assertShorthand("border", "solid", "solid", "medium", "medium", "medium", "medium", "solid", "solid", "solid",
                "solid", "currentcolor", "currentcolor", "currentcolor", "currentcolor");
        assertInvalid("border", "solid dashed");
        assertShorthand("border", "solid red", "solid red", "medium", "medium", "medium", "medium", "solid", "solid",
                "solid", "solid", "red", "red", "red", "red");
        assertShorthand("border", "thin", "thin", "thin", "thin", "thin", "thin", "none", "none", "none", "none",
                "currentcolor", "currentcolor", "currentcolor", "currentcolor");
    }

    /**
     * Test.
     */
    @Test
    public void columnRule() {
        assertShorthand("column-rule", "1px solid red", "1px solid red", "1px", "solid", "red");
    }

    /**
     * Test.
     */
    @Test
    public void columns() {
        assertShorthand("columns", "0", "0px", "0px", "auto");
        assertShorthand("columns", "100px", "100px", "100px", "auto");
        assertInvalid("columns", "100px / 50px");
        assertShorthand("columns", "100px 2", "100px 2", "100px", "2");
        assertShorthand("columns", "100px auto", "100px", "100px", "auto");
        assertShorthand("columns", "2", "2", "auto", "2");
        assertShorthand("columns", "2 100px", "100px 2", "100px", "2");
        assertInvalid("columns", "2 100px / 50px");
        assertInvalid("columns", "2 3");
        assertShorthand("columns", "2 auto", "2", "auto", "2");
        assertShorthand("columns", "auto", "auto", "auto", "auto");
        assertShorthand("columns", "auto 100px", "100px", "100px", "auto");
        assertShorthand("columns", "auto 2", "2", "auto", "2");
        assertShorthand("columns", "auto auto", "auto", "auto", "auto");
        assertInvalid("columns", "foo");
    }

    /**
     * Test.
     */
    @Test
    public void containIntrinsicSize() {
        assertShorthand("contain-intrinsic-size", "1px", "1px", "1px", "1px");
        assertShorthand("contain-intrinsic-size", "1px 1px", "1px", "1px", "1px");
        assertShorthand("contain-intrinsic-size", "1px 2px", "1px 2px", "1px", "2px");
        assertInvalid("contain-intrinsic-size", "auto");
        assertShorthand("contain-intrinsic-size", "auto 1px", "auto 1px", "auto 1px", "auto 1px");
        assertShorthand("contain-intrinsic-size", "auto 1px 2px", "auto 1px 2px", "auto 1px", "2px");
        assertShorthand("contain-intrinsic-size", "auto 1px auto 2px", "auto 1px auto 2px", "auto 1px", "auto 2px");
        assertShorthand("contain-intrinsic-size", "auto none", "auto none", "auto none", "auto none");
        assertShorthand("contain-intrinsic-size", "none", "none", "none", "none");
    }

    /**
     * Test.
     */
    @Test
    public void container() {
        assertShorthand("container", "a", "a", "a", "normal");
        assertInvalid("container", "a / b");
        assertShorthand("container", "a / normal", "a", "a", "normal");
        assertShorthand("container", "a / size", "a / size", "a", "size");
        assertShorthand("container", "a b / inline-size", "a b / inline-size", "a b", "inline-size");
        assertShorthand("container", "none", "none", "none", "normal");
        assertShorthand("container", "none / size", "none / size", "none", "size");
        assertShorthand("container", "normal", "normal", "normal", "normal");
        assertShorthand("container", "size", "size", "size", "normal");
    }

    /**
     * Test.
     */
    @Test
    public void flexFlow() {
        assertShorthand("flex-flow", "column wrap", "column wrap", "column", "wrap");
        assertShorthand("flex-flow", "column-reverse wrap-reverse", "column-reverse wrap-reverse", "column-reverse",
                "wrap-reverse");
        assertShorthand("flex-flow", "nowrap", "row", "row", "nowrap");
        assertShorthand("flex-flow", "row", "row", "row", "nowrap");
        assertShorthand("flex-flow", "row nowrap", "row", "row", "nowrap");
        assertInvalid("flex-flow", "row row");
        assertShorthand("flex-flow", "wrap", "wrap", "row", "wrap");
        assertShorthand("flex-flow", "wrap column", "column wrap", "column", "wrap");
    }

    /**
     * Test.
     */
    @Test
    public void flex() {
        assertInvalid("flex", "-1");
        assertShorthand("flex", "0", "0 1 0%", "0", "1", "0%");
        assertShorthand("flex", "0 0 auto", "0 0 auto", "0", "0", "auto");
        assertShorthand("flex", "0 1 auto", "0 1 auto", "0", "1", "auto");
        assertShorthand("flex", "1", "1 1 0%", "1", "1", "0%");
        assertShorthand("flex", "1 1", "1 1 0%", "1", "1", "0%");
        assertShorthand("flex", "1 1 0", "1 1 0px", "1", "1", "0px");
        assertShorthand("flex", "1 1 0%", "1 1 0%", "1", "1", "0%");
        assertShorthand("flex", "1 1 auto", "1 1 auto", "1", "1", "auto");
        assertShorthand("flex", "1 1 content", "1 1 content", "1", "1", "content");
        assertInvalid("flex", "1 2 3");
        assertShorthand("flex", "1 2 3px", "1 2 3px", "1", "2", "3px");
        assertShorthand("flex", "1 30px", "1 1 30px", "1", "1", "30px");
        assertShorthand("flex", "1 auto", "1 1 auto", "1", "1", "auto");
        assertShorthand("flex", "2 2", "2 2 0%", "2", "2", "0%");
        assertShorthand("flex", "2 2 auto", "2 2 auto", "2", "2", "auto");
        assertShorthand("flex", "30px", "1 1 30px", "1", "1", "30px");
        assertShorthand("flex", "30px 1", "1 1 30px", "1", "1", "30px");
        assertShorthand("flex", "auto", "1 1 auto", "1", "1", "auto");
        assertShorthand("flex", "auto 1 2", "1 2 auto", "1", "2", "auto");
        assertShorthand("flex", "content", "1 1 content", "1", "1", "content");
        assertInvalid("flex", "foo");
        assertShorthand("flex", "none", "0 0 auto", "0", "0", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void fontSynthesis() {
        assertInvalid("font-synthesis", "foo");
        assertShorthand("font-synthesis", "none", "none", "none", "none", "none", "none");
        assertShorthand("font-synthesis", "position", "position", "none", "none", "none", "auto");
        assertShorthand("font-synthesis", "small-caps", "small-caps", "none", "none", "auto", "none");
        assertShorthand("font-synthesis", "style", "style", "none", "auto", "none", "none");
        assertShorthand("font-synthesis", "weight", "weight", "auto", "none", "none", "none");
        assertShorthand("font-synthesis", "weight style", "weight style", "auto", "auto", "none", "none");
        assertShorthand("font-synthesis", "weight style small-caps", "weight style small-caps", "auto", "auto",
                "auto", "none");
        assertShorthand("font-synthesis", "weight style small-caps position", "weight style small-caps position",
                "auto", "auto", "auto", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void fontVariant() {
        assertShorthand("font-variant", "common-ligatures small-caps slashed-zero jis78",
                "common-ligatures small-caps slashed-zero jis78", "common-ligatures", "small-caps", "slashed-zero",
                "jis78", "normal", "normal", "normal");
        assertShorthand("font-variant", "emoji", "emoji", "normal", "normal", "normal", "normal", "normal", "normal",
                "emoji");
        assertInvalid("font-variant", "foo");
        assertShorthand("font-variant", "historical-forms", "historical-forms", "normal", "normal", "normal",
                "normal", "historical-forms", "normal", "normal");
        assertShorthand("font-variant", "lining-nums tabular-nums", "lining-nums tabular-nums", "normal", "normal",
                "lining-nums tabular-nums", "normal", "normal", "normal", "normal");
        assertShorthand("font-variant", "no-common-ligatures", "no-common-ligatures", "no-common-ligatures", "normal",
                "normal", "normal", "normal", "normal", "normal");
        assertShorthand("font-variant", "none", "none", "none", "normal", "normal", "normal", "normal", "normal",
                "normal");
        assertShorthand("font-variant", "normal", "normal", "normal", "normal", "normal", "normal", "normal",
                "normal", "normal");
        assertShorthand("font-variant", "ordinal", "ordinal", "normal", "normal", "ordinal", "normal", "normal",
                "normal", "normal");
        assertShorthand("font-variant", "small-caps", "small-caps", "normal", "small-caps", "normal", "normal",
                "normal", "normal", "normal");
        assertShorthand("font-variant", "small-caps ordinal", "small-caps ordinal", "normal", "small-caps", "ordinal",
                "normal", "normal", "normal", "normal");
        assertInvalid("font-variant", "small-caps small-caps");
        assertShorthand("font-variant", "sub", "sub", "normal", "normal", "normal", "normal", "normal", "sub",
                "normal");
        assertShorthand("font-variant", "super titling-caps", "titling-caps super", "normal", "titling-caps",
                "normal", "normal", "normal", "super", "normal");
    }

    /**
     * Test.
     */
    @Test
    public void font() {
        assertInvalid("font", "-1px a");
        assertShorthand("font", "0 a", "0px a", "normal", "normal", "normal", "normal", "0px", "normal", "a");
        assertShorthand("font", "100 12px a", "100 12px a", "normal", "normal", "100", "normal", "12px", "normal",
                "a");
        assertShorthand("font", "1000 12px a", "1000 12px a", "normal", "normal", "1000", "normal", "12px", "normal",
                "a");
        assertInvalid("font", "1001 12px a");
        assertInvalid("font", "12 a");
        assertInvalid("font", "12px");
        assertShorthand("font", "12px / 2 a", "12px / 2 a", "normal", "normal", "normal", "normal", "12px", "2", "a");
        assertShorthand("font", "12px /2 a", "12px / 2 a", "normal", "normal", "normal", "normal", "12px", "2", "a");
        assertShorthand("font", "12px a b", "12px a b", "normal", "normal", "normal", "normal", "12px", "normal",
                "a b");
        assertInvalid("font", "12px a, ");
        assertInvalid("font", "12px inherit");
        assertShorthand("font", "12px serif", "12px serif", "normal", "normal", "normal", "normal", "12px", "normal",
                "serif");
        assertInvalid("font", "12px/-1 a");
        assertShorthand("font", "12px/30% a", "12px / 30% a", "normal", "normal", "normal", "normal", "12px", "30%",
                "a");
        assertShorthand("font", "12px/normal a", "12px a", "normal", "normal", "normal", "normal", "12px", "normal",
                "a");
        assertShorthand("font", "300 small-caps 12px a", "small-caps 300 12px a", "normal", "small-caps", "300",
                "normal", "12px", "normal", "a");
        assertInvalid("font", "50% 12px a");
        assertShorthand("font", "NORMAL 12PX Arial", "12px Arial", "normal", "normal", "normal", "normal", "12px",
                "normal", "Arial");
        assertInvalid("font", "all-small-caps 12px a");
        assertShorthand("font", "bold 12px serif", "bold 12px serif", "normal", "normal", "bold", "normal", "12px",
                "normal", "serif");
        assertInvalid("font", "bold bold 12px a");
        assertShorthand("font", "bolder 80% a", "bolder 80% a", "normal", "normal", "bolder", "normal", "80%",
                "normal", "a");
        assertShorthand("font", "condensed 12px a", "condensed 12px a", "normal", "normal", "normal", "condensed",
                "12px", "normal", "a");
        assertShorthand("font", "italic bold 12px/30px Georgia, serif", "italic bold 12px / 30px Georgia, serif",
                "italic", "normal", "bold", "normal", "12px", "30px", "Georgia, serif");
        assertInvalid("font", "italic oblique 12px a");
        assertShorthand("font", "larger a", "larger a", "normal", "normal", "normal", "normal", "larger", "normal",
                "a");
        assertShorthand("font", "medium a", "medium a", "normal", "normal", "normal", "normal", "medium", "normal",
                "a");
        assertShorthand("font", "normal 12px a", "12px a", "normal", "normal", "normal", "normal", "12px", "normal",
                "a");
        assertShorthand("font", "normal normal normal normal 12px a", "12px a", "normal", "normal", "normal",
                "normal", "12px", "normal", "a");
        assertInvalid("font", "normal normal normal normal normal 12px a");
        assertShorthand("font", "oblique 10deg 12px a", "oblique 10deg 12px a", "oblique 10deg", "normal", "normal",
                "normal", "12px", "normal", "a");
        assertInvalid("font", "serif");
        assertShorthand("font", "small-caps 12px a", "small-caps 12px a", "normal", "small-caps", "normal", "normal",
                "12px", "normal", "a");
        assertShorthand("font", "ultra-condensed small-caps bold oblique 1em a",
                "oblique small-caps bold ultra-condensed 1em a", "oblique", "small-caps", "bold", "ultra-condensed",
                "1em", "normal", "a");
        assertShorthand("font", "xxx-large a", "xxx-large a", "normal", "normal", "normal", "normal", "xxx-large",
                "normal", "a");
    }

    /**
     * Test.
     */
    @Test
    public void gap() {
        assertShorthand("gap", "0", "0px", "0px", "0px");
        assertShorthand("gap", "10%", "10%", "10%", "10%");
        assertShorthand("gap", "1px", "1px", "1px", "1px");
        assertShorthand("gap", "1px 1px", "1px", "1px", "1px");
        assertShorthand("gap", "1px 2px", "1px 2px", "1px", "2px");
        assertInvalid("gap", "auto");
        assertShorthand("gap", "normal", "normal", "normal", "normal");
        assertShorthand("gap", "normal 1px", "normal 1px", "normal", "1px");
    }

    /**
     * Test.
     */
    @Test
    public void gridArea() {
        assertShorthand("grid-area", "1", "1", "1", "auto", "auto", "auto");
        assertShorthand("grid-area", "1 / 2", "1 / 2", "1", "2", "auto", "auto");
        assertShorthand("grid-area", "1 / 2 / 3", "1 / 2 / 3", "1", "2", "3", "auto");
        assertShorthand("grid-area", "1 / 2 / 3 / 4", "1 / 2 / 3 / 4", "1", "2", "3", "4");
        assertShorthand("grid-area", "1 / 2 / auto / auto", "1 / 2", "1", "2", "auto", "auto");
        assertShorthand("grid-area", "a", "a", "a", "a", "a", "a");
        assertShorthand("grid-area", "a / a / a / a", "a", "a", "a", "a", "a");
        assertShorthand("grid-area", "a / b", "a / b", "a", "b", "a", "b");
        assertShorthand("grid-area", "a / b / a / b", "a / b", "a", "b", "a", "b");
        assertShorthand("grid-area", "a / b / c", "a / b / c", "a", "b", "c", "b");
        assertShorthand("grid-area", "auto", "auto", "auto", "auto", "auto", "auto");
        assertShorthand("grid-area", "auto / 1", "auto / 1", "auto", "1", "auto", "auto");
        assertShorthand("grid-area", "header", "header", "header", "header", "header", "header");
        assertShorthand("grid-area", "span 1 / span 2", "span 1 / span 2", "span 1", "span 2", "auto", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void gridColumn() {
        assertShorthand("grid-column", "1 / 3", "1 / 3", "1", "3");
        assertShorthand("grid-column", "span 2 / span 3", "span 2 / span 3", "span 2", "span 3");
    }

    /**
     * Test.
     */
    @Test
    public void gridRow() {
        assertShorthand("grid-row", "-1", "-1", "-1", "auto");
        assertInvalid("grid-row", "0");
        assertShorthand("grid-row", "1", "1", "1", "auto");
        assertShorthand("grid-row", "1 / 2", "1 / 2", "1", "2");
        assertShorthand("grid-row", "1 / a", "1 / a", "1", "a");
        assertShorthand("grid-row", "1 / span 2", "1 / span 2", "1", "span 2");
        assertShorthand("grid-row", "1/auto", "1", "1", "auto");
        assertShorthand("grid-row", "a", "a", "a", "a");
        assertShorthand("grid-row", "a / a", "a", "a", "a");
        assertShorthand("grid-row", "a / b", "a / b", "a", "b");
        assertShorthand("grid-row", "auto", "auto", "auto", "auto");
        assertShorthand("grid-row", "auto / auto", "auto", "auto", "auto");
        assertShorthand("grid-row", "span 2", "span 2", "span 2", "auto");
        assertShorthand("grid-row", "span 2 / auto", "span 2", "span 2", "auto");
        assertShorthand("grid-row", "span a 2 / 3 b", "span 2 a / 3 b", "span 2 a", "3 b");
    }

    /**
     * Test.
     */
    @Test
    public void gridTemplate() {
        assertShorthand("grid-template", "\"a a\" \"b b\"", "\"a a\" \"b b\"", "auto auto", "none",
                "\"a a\" \"b b\"");
        assertShorthand("grid-template", "\"a a\" 40px \"b b\" 40px / 1fr 1fr", "\"a a\" 40px \"b b\" 40px / 1fr 1fr",
                "40px 40px", "1fr 1fr", "\"a a\" \"b b\"");
        assertShorthand("grid-template", "\"a\" / 10px", "\"a\" / 10px", "auto", "10px", "\"a\"");
        assertInvalid("grid-template", "100px");
        assertShorthand("grid-template", "100px 1fr / 50px 1fr", "100px 1fr / 50px 1fr", "100px 1fr", "50px 1fr",
                "none");
        assertShorthand("grid-template", "1fr / none", "1fr / none", "1fr", "none", "none");
        assertShorthand("grid-template", "[x] \"a\" 10px [y]", "[x] \"a\" 10px [y]", "[x] 10px [y]", "none", "\"a\"");
        assertShorthand("grid-template", "auto / auto", "auto / auto", "auto", "auto", "none");
        assertShorthand("grid-template", "none", "none", "none", "none", "none");
        assertShorthand("grid-template", "none / none", "none", "none", "none", "none");
        assertShorthand("grid-template", "repeat(2, 1fr) / auto", "repeat(2, 1fr) / auto", "repeat(2, 1fr)", "auto",
                "none");
        assertShorthand("grid-template", "subgrid / subgrid", "subgrid / subgrid", "subgrid", "subgrid", "none");
    }

    /**
     * Test.
     */
    @Test
    public void grid() {
        assertShorthand("grid", "\"a\" 10px / 1fr", "\"a\" 10px / 1fr", "10px", "1fr", "\"a\"", "row", "auto",
                "auto");
        assertShorthand("grid", "100px / 200px", "100px / 200px", "100px", "200px", "none", "row", "auto", "auto");
        assertShorthand("grid", "100px / auto-flow 50px", "100px / auto-flow 50px", "100px", "none", "none", "column",
                "50px", "auto");
        assertShorthand("grid", "100px / dense auto-flow", "100px / auto-flow dense", "100px", "none", "none",
                "column dense", "auto", "auto");
        assertInvalid("grid", "auto-flow");
        assertShorthand("grid", "auto-flow / 1fr", "none / 1fr", "none", "1fr", "none", "row", "auto", "auto");
        assertShorthand("grid", "auto-flow / auto", "none / auto", "none", "auto", "none", "row", "auto", "auto");
        assertShorthand("grid", "auto-flow 1fr / 100px", "auto-flow 1fr / 100px", "none", "100px", "none", "row",
                "auto", "1fr");
        assertShorthand("grid", "auto-flow dense 10px / 1fr", "auto-flow dense 10px / 1fr", "none", "1fr", "none",
                "dense", "auto", "10px");
        assertShorthand("grid", "none", "none", "none", "none", "none", "row", "auto", "auto");
        assertShorthand("grid", "none / auto-flow", "none / auto-flow", "none", "none", "none", "column", "auto",
                "auto");
    }

    /**
     * Test.
     */
    @Test
    public void insetBlock() {
        assertShorthand("inset-block", "1px", "1px", "1px", "1px");
        assertShorthand("inset-block", "1px 2px", "1px 2px", "1px", "2px");
        assertShorthand("inset-block", "auto", "auto", "auto", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void insetInline() {
        assertShorthand("inset-inline", "0 auto", "0px auto", "0px", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void inset() {
        assertShorthand("inset", "0", "0px", "0px", "0px", "0px", "0px");
        assertShorthand("inset", "10% auto 5px", "10% auto 5px", "10%", "auto", "5px", "auto");
        assertShorthand("inset", "1px 2px", "1px 2px", "1px", "2px", "1px", "2px");
        assertShorthand("inset", "auto", "auto", "auto", "auto", "auto", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void listStyle() {
        assertShorthand("list-style", "\"x\"", "\"x\"", "outside", "none", "\"x\"");
        assertShorthand("list-style", "decimal", "decimal", "outside", "none", "decimal");
        assertShorthand("list-style", "disc", "outside", "outside", "none", "disc");
        assertShorthand("list-style", "disc outside", "outside", "outside", "none", "disc");
        assertShorthand("list-style", "foo", "foo", "outside", "none", "foo");
        assertShorthand("list-style", "inside", "inside", "inside", "none", "disc");
        assertShorthand("list-style", "inside inside", "inside inside", "inside", "none", "inside");
        assertShorthand("list-style", "none", "none", "outside", "none", "none");
        assertShorthand("list-style", "none disc", "outside", "outside", "none", "disc");
        assertShorthand("list-style", "none inside", "inside none", "inside", "none", "none");
        assertShorthand("list-style", "none none", "none", "outside", "none", "none");
        assertInvalid("list-style", "none none none");
        assertShorthand("list-style", "outside", "outside", "outside", "none", "disc");
        assertShorthand("list-style", "square", "square", "outside", "none", "square");
        assertShorthand("list-style", "square inside url(a.png)", "inside url(\"a.png\") square", "inside",
                "url(\"a.png\")", "square");
        assertShorthand("list-style", "symbols(cyclic \"*\")", "symbols(cyclic \"*\")", "outside", "none",
                "symbols(cyclic \"*\")");
        assertShorthand("list-style", "url(a.png)", "url(\"a.png\")", "outside", "url(\"a.png\")", "disc");
        assertShorthand("list-style", "url(a.png) none", "url(\"a.png\") none", "outside", "url(\"a.png\")", "none");
    }

    /**
     * Test.
     */
    @Test
    public void marginBlock() {
        assertShorthand("margin-block", "1px", "1px", "1px", "1px");
        assertShorthand("margin-block", "1px 2px", "1px 2px", "1px", "2px");
        assertInvalid("margin-block", "1px 2px 3px");
    }

    /**
     * Test.
     */
    @Test
    public void marginInline() {
        assertShorthand("margin-inline", "0 auto", "0px auto", "0px", "auto");
        assertShorthand("margin-inline", "1px 1px", "1px", "1px", "1px");
        assertShorthand("margin-inline", "auto", "auto", "auto", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void margin() {
        assertShorthand("margin", "+3px", "3px", "3px", "3px", "3px", "3px");
        assertShorthand("margin", "-1px", "-1px", "-1px", "-1px", "-1px", "-1px");
        assertShorthand("margin", ".5em", "0.5em", "0.5em", "0.5em", "0.5em", "0.5em");
        assertShorthand("margin", "0", "0px", "0px", "0px", "0px", "0px");
        assertShorthand("margin", "0 auto", "0px auto", "0px", "auto", "0px", "auto");
        assertShorthand("margin", "10%", "10%", "10%", "10%", "10%", "10%");
        assertShorthand("margin", "1PX", "1px", "1px", "1px", "1px", "1px");
        assertShorthand("margin", "1e1px", "10px", "10px", "10px", "10px", "10px");
        assertShorthand("margin", "1px", "1px", "1px", "1px", "1px", "1px");
        assertShorthand("margin", "1px 1px 1px 1px", "1px", "1px", "1px", "1px", "1px");
        assertShorthand("margin", "1px 2px", "1px 2px", "1px", "2px", "1px", "2px");
        assertShorthand("margin", "1px 2px 1px 2px", "1px 2px", "1px", "2px", "1px", "2px");
        assertShorthand("margin", "1px 2px 3px", "1px 2px 3px", "1px", "2px", "3px", "2px");
        assertShorthand("margin", "1px 2px 3px 2px", "1px 2px 3px", "1px", "2px", "3px", "2px");
        assertShorthand("margin", "1px 2px 3px 4px", "1px 2px 3px 4px", "1px", "2px", "3px", "4px");
        assertInvalid("margin", "1px 2px 3px 4px 5px");
        assertInvalid("margin", "1px foo");
        assertInvalid("margin", "5");
        assertShorthand("margin", "AUTO 1Em", "auto 1em", "auto", "1em", "auto", "1em");
        assertShorthand("margin", "anchor-size(width)", "anchor-size(width)", "anchor-size(width)",
                "anchor-size(width)", "anchor-size(width)", "anchor-size(width)");
        assertShorthand("margin", "auto", "auto", "auto", "auto", "auto", "auto");
        assertInvalid("margin", "foo");
        assertInvalid("margin", "inherit 1px");
    }

    /**
     * Test.
     */
    @Test
    public void marker() {
        assertInvalid("marker", "foo");
        assertShorthand("marker", "none", "none", "none", "none", "none");
        assertShorthand("marker", "url(\"#a\")", "url(\"#a\")", "url(\"#a\")", "url(\"#a\")", "url(\"#a\")");
        assertShorthand("marker", "url(#a)", "url(\"#a\")", "url(\"#a\")", "url(\"#a\")", "url(\"#a\")");
    }

    /**
     * Test.
     */
    @Test
    public void maskPosition() {
        assertShorthand("mask-position", "10px 20px", "10px 20px", "10px", "20px");
        assertShorthand("mask-position", "center", "center center", "center", "center");
        assertShorthand("mask-position", "left", "left center", "left", "center");
    }

    /**
     * Test.
     */
    @Test
    public void mask() {
        assertShorthand("mask", "content-box", "content-box", "none", "0%", "0%", "auto", "repeat", "content-box",
                "content-box", "add", "match-source");
        assertInvalid("mask", "foo");
        assertShorthand("mask", "linear-gradient(red, blue)", "linear-gradient(red, blue)",
                "linear-gradient(red, blue)", "0%", "0%", "auto", "repeat", "border-box", "border-box", "add",
                "match-source");
        assertShorthand("mask", "none", "none", "none", "0%", "0%", "auto", "repeat", "border-box", "border-box",
                "add", "match-source");
        assertShorthand("mask", "repeat", "none", "none", "0%", "0%", "auto", "repeat", "border-box", "border-box",
                "add", "match-source");
        assertShorthand("mask", "url(#m)", "url(\"#m\")", "url(\"#m\")", "0%", "0%", "auto", "repeat", "border-box",
                "border-box", "add", "match-source");
        assertShorthand("mask", "url(a.png)", "url(\"a.png\")", "url(\"a.png\")", "0%", "0%", "auto", "repeat",
                "border-box", "border-box", "add", "match-source");
        assertShorthand("mask", "url(a.png) 10px 20px", "url(\"a.png\") 10px 20px", "url(\"a.png\")", "10px", "20px",
                "auto", "repeat", "border-box", "border-box", "add", "match-source");
        assertShorthand("mask", "url(a.png) add content-box", "url(\"a.png\") content-box", "url(\"a.png\")", "0%",
                "0%", "auto", "repeat", "content-box", "content-box", "add", "match-source");
        assertShorthand("mask", "url(a.png) center / contain no-repeat",
                "url(\"a.png\") center center / contain no-repeat", "url(\"a.png\")", "center", "center", "contain",
                "no-repeat", "border-box", "border-box", "add", "match-source");
        assertShorthand("mask", "url(a.png) no-clip", "url(\"a.png\") no-clip", "url(\"a.png\")", "0%", "0%", "auto",
                "repeat", "border-box", "no-clip", "add", "match-source");
        assertShorthand("mask", "url(a.png) no-repeat", "url(\"a.png\") no-repeat", "url(\"a.png\")", "0%", "0%",
                "auto", "no-repeat", "border-box", "border-box", "add", "match-source");
        assertShorthand("mask", "url(a.png), url(b.png) luminance", "url(\"a.png\"), url(\"b.png\") luminance",
                "url(\"a.png\"), url(\"b.png\")", "0%, 0%", "0%, 0%", "auto, auto", "repeat, repeat",
                "border-box, border-box", "border-box, border-box", "add, add", "match-source, luminance");
    }

    /**
     * Test.
     */
    @Test
    public void offset() {
        assertShorthand("offset", "10px 20px", "10px 20px", "10px 20px", "none", "0px", "auto", "auto");
        assertShorthand("offset", "auto", "auto", "auto", "none", "0px", "auto", "auto");
        assertShorthand("offset", "center path(\"M 0 0 L 1 1\") 10px / left top",
                "center center path(\"M 0 0 L 1 1\") 10px / left top", "center center", "path(\"M 0 0 L 1 1\")",
                "10px", "auto", "left top");
        assertShorthand("offset", "none", "normal", "normal", "none", "0px", "auto", "auto");
        assertShorthand("offset", "path(\"M 0 0 L 1 1\")", "path(\"M 0 0 L 1 1\")", "normal", "path(\"M 0 0 L 1 1\")",
                "0px", "auto", "auto");
        assertShorthand("offset", "path(\"M 0 0 L 1 1\") / center", "path(\"M 0 0 L 1 1\") / center center", "normal",
                "path(\"M 0 0 L 1 1\")", "0px", "auto", "center center");
        assertShorthand("offset", "path(\"M 0 0 L 1 1\") 10px", "path(\"M 0 0 L 1 1\") 10px", "normal",
                "path(\"M 0 0 L 1 1\")", "10px", "auto", "auto");
        assertShorthand("offset", "path(\"M 0 0 L 1 1\") 10px 45deg", "path(\"M 0 0 L 1 1\") 10px 45deg", "normal",
                "path(\"M 0 0 L 1 1\")", "10px", "45deg", "auto");
        assertShorthand("offset", "path(\"M 0 0 L 1 1\") auto 10%", "path(\"M 0 0 L 1 1\") 10%", "normal",
                "path(\"M 0 0 L 1 1\")", "10%", "auto", "auto");
        assertShorthand("offset", "path(\"M 0 0 L 1 1\") reverse", "path(\"M 0 0 L 1 1\") reverse", "normal",
                "path(\"M 0 0 L 1 1\")", "0px", "reverse", "auto");
        assertShorthand("offset", "ray(45deg)", "ray(45deg)", "normal", "ray(45deg)", "0px", "auto", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void outline() {
        assertShorthand("outline", "0", "0px", "currentcolor", "none", "0px");
        assertShorthand("outline", "1px solid", "solid 1px", "currentcolor", "solid", "1px");
        assertShorthand("outline", "1px solid red", "red solid 1px", "red", "solid", "1px");
        assertShorthand("outline", "auto", "auto", "currentcolor", "auto", "medium");
        assertShorthand("outline", "auto 1px", "auto 1px", "currentcolor", "auto", "1px");
        assertShorthand("outline", "currentcolor", "none", "currentcolor", "none", "medium");
        assertInvalid("outline", "invert");
        assertShorthand("outline", "medium none", "none", "currentcolor", "none", "medium");
        assertShorthand("outline", "none", "none", "currentcolor", "none", "medium");
        assertShorthand("outline", "red", "red", "red", "none", "medium");
        assertShorthand("outline", "thick double", "double thick", "currentcolor", "double", "thick");
    }

    /**
     * Test.
     */
    @Test
    public void overflow() {
        assertShorthand("overflow", "AUTO", "auto", "auto", "auto");
        assertShorthand("overflow", "clip visible", "clip visible", "clip", "visible");
        assertInvalid("overflow", "foo");
        assertShorthand("overflow", "hidden", "hidden", "hidden", "hidden");
        assertShorthand("overflow", "hidden auto", "hidden auto", "hidden", "auto");
        assertInvalid("overflow", "hidden scroll auto");
        assertShorthand("overflow", "scroll scroll", "scroll", "scroll", "scroll");
        assertShorthand("overflow", "visible", "visible", "visible", "visible");
        assertShorthand("overflow", "visible hidden", "visible hidden", "visible", "hidden");
    }

    /**
     * Test.
     */
    @Test
    public void overscrollBehavior() {
        assertShorthand("overscroll-behavior", "auto", "auto", "auto", "auto");
        assertShorthand("overscroll-behavior", "contain auto", "contain auto", "contain", "auto");
        assertShorthand("overscroll-behavior", "none", "none", "none", "none");
    }

    /**
     * Test.
     */
    @Test
    public void paddingBlock() {
        assertShorthand("padding-block", "1px 2px", "1px 2px", "1px", "2px");
        assertInvalid("padding-block", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void paddingInline() {
        assertShorthand("padding-inline", "1px", "1px", "1px", "1px");
    }

    /**
     * Test.
     */
    @Test
    public void padding() {
        assertInvalid("padding", "-1px");
        assertShorthand("padding", "0", "0px", "0px", "0px", "0px", "0px");
        assertShorthand("padding", "10% 5px", "10% 5px", "10%", "5px", "10%", "5px");
        assertShorthand("padding", "1px 2px", "1px 2px", "1px", "2px", "1px", "2px");
        assertInvalid("padding", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void pageBreakAfter() {
        assertShorthand("page-break-after", "always", "always", "page");
        assertShorthand("page-break-after", "avoid", "avoid", "avoid");
        assertShorthand("page-break-after", "left", "left", "left");
        assertInvalid("page-break-after", "page");
    }

    /**
     * Test.
     */
    @Test
    public void pageBreakBefore() {
        assertShorthand("page-break-before", "always", "always", "page");
    }

    /**
     * Test.
     */
    @Test
    public void pageBreakInside() {
        assertInvalid("page-break-inside", "always");
        assertShorthand("page-break-inside", "avoid", "avoid", "avoid");
    }

    /**
     * Test.
     */
    @Test
    public void placeContent() {
        assertShorthand("place-content", "baseline", "baseline start", "baseline", "start");
        assertShorthand("place-content", "center", "center", "center", "center");
        assertShorthand("place-content", "center center", "center", "center", "center");
        assertShorthand("place-content", "first baseline", "baseline start", "baseline", "start");
        assertShorthand("place-content", "last baseline", "last baseline start", "last baseline", "start");
        assertInvalid("place-content", "left");
        assertShorthand("place-content", "normal", "normal", "normal", "normal");
        assertShorthand("place-content", "safe center", "safe center", "safe center", "safe center");
        assertShorthand("place-content", "space-between center", "space-between center", "space-between", "center");
        assertShorthand("place-content", "start end", "start end", "start", "end");
        assertShorthand("place-content", "stretch", "stretch", "stretch", "stretch");
        assertShorthand("place-content", "unsafe start end", "unsafe start end", "unsafe start", "end");
    }

    /**
     * Test.
     */
    @Test
    public void placeItems() {
        assertInvalid("place-items", "auto");
        assertShorthand("place-items", "baseline", "baseline", "baseline", "baseline");
        assertShorthand("place-items", "center", "center", "center", "center");
        assertShorthand("place-items", "center left", "center left", "center", "left");
        assertInvalid("place-items", "legacy");
        assertShorthand("place-items", "normal", "normal", "normal", "normal");
        assertShorthand("place-items", "start end", "start end", "start", "end");
        assertShorthand("place-items", "stretch", "stretch", "stretch", "stretch");
        assertShorthand("place-items", "stretch legacy", "stretch legacy", "stretch", "legacy");
    }

    /**
     * Test.
     */
    @Test
    public void placeSelf() {
        assertShorthand("place-self", "auto", "auto", "auto", "auto");
        assertShorthand("place-self", "auto stretch", "auto stretch", "auto", "stretch");
        assertShorthand("place-self", "baseline", "baseline", "baseline", "baseline");
        assertShorthand("place-self", "center", "center", "center", "center");
        assertShorthand("place-self", "start end", "start end", "start", "end");
    }

    /**
     * Test.
     */
    @Test
    public void positionTry() {
        assertShorthand("position-try", "--a", "--a", "normal", "--a");
        assertShorthand("position-try", "flip-block", "flip-block", "normal", "flip-block");
        assertShorthand("position-try", "most-height flip-block", "most-height flip-block", "most-height",
                "flip-block");
        assertInvalid("position-try", "most-width");
        assertShorthand("position-try", "none", "none", "normal", "none");
        assertShorthand("position-try", "normal --a, flip-inline", "--a, flip-inline", "normal", "--a, flip-inline");
    }

    /**
     * Test.
     */
    @Test
    public void scrollMarginBlock() {
        assertShorthand("scroll-margin-block", "1px", "1px", "1px", "1px");
    }

    /**
     * Test.
     */
    @Test
    public void scrollMargin() {
        assertShorthand("scroll-margin", "1px 2px", "1px 2px", "1px", "2px", "1px", "2px");
    }

    /**
     * Test.
     */
    @Test
    public void scrollPaddingInline() {
        assertShorthand("scroll-padding-inline", "1px auto", "1px auto", "1px", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void scrollPadding() {
        assertShorthand("scroll-padding", "1px 2px 3px", "1px 2px 3px", "1px", "2px", "3px", "2px");
        assertShorthand("scroll-padding", "auto", "auto", "auto", "auto", "auto", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void scrollTimeline() {
        assertShorthand("scroll-timeline", "--a", "--a", "--a", "block");
        assertShorthand("scroll-timeline", "--a block", "--a", "--a", "block");
        assertShorthand("scroll-timeline", "--a x", "--a x", "--a", "x");
        assertShorthand("scroll-timeline", "--a, --b y", "--a, --b y", "--a, --b", "block, y");
        assertInvalid("scroll-timeline", "foo");
        assertShorthand("scroll-timeline", "none", "none", "none", "block");
        assertInvalid("scroll-timeline", "x --a");
    }

    /**
     * Test.
     */
    @Test
    public void textBox() {
        assertShorthand("text-box", "auto", "trim-both", "trim-both", "auto");
        assertShorthand("text-box", "cap alphabetic", "cap alphabetic", "trim-both", "cap alphabetic");
        assertShorthand("text-box", "none", "normal", "none", "auto");
        assertShorthand("text-box", "none auto", "normal", "none", "auto");
        assertShorthand("text-box", "normal", "normal", "none", "auto");
        assertShorthand("text-box", "text", "text", "trim-both", "text");
        assertShorthand("text-box", "trim-both", "trim-both", "trim-both", "auto");
        assertShorthand("text-box", "trim-both cap alphabetic", "cap alphabetic", "trim-both", "cap alphabetic");
        assertShorthand("text-box", "trim-start", "trim-start", "trim-start", "auto");
        assertShorthand("text-box", "trim-start auto", "trim-start", "trim-start", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void textDecoration() {
        assertShorthand("text-decoration", "blink", "blink", "blink", "auto", "solid", "currentcolor");
        assertShorthand("text-decoration", "dotted", "dotted", "none", "auto", "dotted", "currentcolor");
        assertInvalid("text-decoration", "foo");
        assertShorthand("text-decoration", "from-font underline", "underline from-font", "underline", "from-font",
                "solid", "currentcolor");
        assertShorthand("text-decoration", "line-through overline", "overline line-through", "overline line-through",
                "auto", "solid", "currentcolor");
        assertShorthand("text-decoration", "none", "none", "none", "auto", "solid", "currentcolor");
        assertShorthand("text-decoration", "red", "red", "none", "auto", "solid", "red");
        assertShorthand("text-decoration", "solid", "none", "none", "auto", "solid", "currentcolor");
        assertShorthand("text-decoration", "underline", "underline", "underline", "auto", "solid", "currentcolor");
        assertShorthand("text-decoration", "underline 2px", "underline 2px", "underline", "2px", "solid",
                "currentcolor");
        assertShorthand("text-decoration", "underline dotted red", "underline dotted red", "underline", "auto",
                "dotted", "red");
        assertShorthand("text-decoration", "underline red", "underline red", "underline", "auto", "solid", "red");
        assertShorthand("text-decoration", "underline solid", "underline", "underline", "auto", "solid",
                "currentcolor");
        assertShorthand("text-decoration", "underline solid currentcolor auto", "underline", "underline", "auto",
                "solid", "currentcolor");
        assertShorthand("text-decoration", "wavy underline overline 10% blue", "underline overline 10% wavy blue",
                "underline overline", "10%", "wavy", "blue");
    }

    /**
     * Test.
     */
    @Test
    public void textEmphasis() {
        assertShorthand("text-emphasis", "filled red", "filled red", "filled", "red");
        assertShorthand("text-emphasis", "open circle red", "open circle red", "open circle", "red");
    }

    /**
     * Test.
     */
    @Test
    public void textWrap() {
        assertShorthand("text-wrap", "auto", "wrap", "wrap", "auto");
        assertShorthand("text-wrap", "balance", "balance", "wrap", "balance");
        assertInvalid("text-wrap", "foo");
        assertShorthand("text-wrap", "nowrap", "nowrap", "nowrap", "auto");
        assertShorthand("text-wrap", "nowrap balance", "nowrap balance", "nowrap", "balance");
        assertShorthand("text-wrap", "stable", "stable", "wrap", "stable");
        assertShorthand("text-wrap", "wrap", "wrap", "wrap", "auto");
        assertShorthand("text-wrap", "wrap auto", "wrap", "wrap", "auto");
        assertShorthand("text-wrap", "wrap balance", "balance", "wrap", "balance");
    }

    /**
     * Test.
     */
    @Test
    public void transition() {
        assertShorthand("transition", "-1s", "0s -1s", "0s", "ease", "-1s", "normal", "all");
        assertShorthand("transition", "1s", "1s", "1s", "ease", "0s", "normal", "all");
        assertShorthand("transition", "1s 2s", "1s 2s", "1s", "ease", "2s", "normal", "all");
        assertShorthand("transition", "all", "all", "0s", "ease", "0s", "normal", "all");
        assertShorthand("transition", "all 0.3s", "0.3s", "0.3s", "ease", "0s", "normal", "all");
        assertShorthand("transition", "all 0s ease 0s", "all", "0s", "ease", "0s", "normal", "all");
        assertShorthand("transition", "all 1s", "1s", "1s", "ease", "0s", "normal", "all");
        assertShorthand("transition", "all 300ms", "300ms", "300ms", "ease", "0s", "normal", "all");
        assertShorthand("transition", "display 0s allow-discrete", "display allow-discrete", "0s", "ease", "0s",
                "allow-discrete", "display");
        assertShorthand("transition", "ease", "all", "0s", "ease", "0s", "normal", "all");
        assertShorthand("transition", "foo 1s", "foo 1s", "1s", "ease", "0s", "normal", "foo");
        assertShorthand("transition", "margin 1s", "margin 1s", "1s", "ease", "0s", "normal", "margin");
        assertShorthand("transition", "none", "none", "0s", "ease", "0s", "normal", "none");
        assertInvalid("transition", "none, opacity 1s");
        assertShorthand("transition", "opacity 1s", "opacity 1s", "1s", "ease", "0s", "normal", "opacity");
        assertInvalid("transition", "opacity 1s 1s 1s");
        assertShorthand("transition", "opacity 1s allow-discrete", "opacity 1s allow-discrete", "1s", "ease", "0s",
                "allow-discrete", "opacity");
        assertShorthand("transition", "opacity 1s cubic-bezier(0.1, 0.2, 0.3, 0.4)",
                "opacity 1s cubic-bezier(0.1, 0.2, 0.3, 0.4)", "1s", "cubic-bezier(0.1, 0.2, 0.3, 0.4)", "0s",
                "normal", "opacity");
        assertShorthand("transition", "opacity 1s ease-in 2s", "opacity 1s ease-in 2s", "1s", "ease-in", "2s",
                "normal", "opacity");
        assertShorthand("transition", "opacity 1s, width 2s linear", "opacity 1s, width 2s linear", "1s, 2s",
                "ease, linear", "0s, 0s", "normal, normal", "opacity, width");
        assertInvalid("transition", "opacity foo 1s");
        assertShorthand("transition", "steps(2, end) 1s", "1s steps(2)", "1s", "steps(2)", "0s", "normal", "all");
    }

    /**
     * Test.
     */
    @Test
    public void viewTimeline() {
        assertShorthand("view-timeline", "--a", "--a", "--a", "block", "auto");
        assertShorthand("view-timeline", "--a 10px 20px", "--a 10px 20px", "--a", "block", "10px 20px");
        assertShorthand("view-timeline", "--a auto", "--a", "--a", "block", "auto");
        assertShorthand("view-timeline", "--a block auto", "--a", "--a", "block", "auto");
        assertShorthand("view-timeline", "--a x", "--a x", "--a", "x", "auto");
        assertShorthand("view-timeline", "--a x 10px", "--a x 10px", "--a", "x", "10px");
        assertShorthand("view-timeline", "--a, --b", "--a, --b", "--a, --b", "block, block", "auto, auto");
        assertShorthand("view-timeline", "none", "none", "none", "block", "auto");
    }

    /**
     * Test.
     */
    @Test
    public void whiteSpace() {
        assertShorthand("white-space", "break-spaces", "break-spaces", "break-spaces", "wrap");
        assertShorthand("white-space", "collapse", "normal", "collapse", "wrap");
        assertShorthand("white-space", "collapse wrap", "normal", "collapse", "wrap");
        assertInvalid("white-space", "foo");
        assertShorthand("white-space", "normal", "normal", "collapse", "wrap");
        assertShorthand("white-space", "nowrap", "nowrap", "collapse", "nowrap");
        assertShorthand("white-space", "pre", "pre", "preserve", "nowrap");
        assertShorthand("white-space", "pre-line", "pre-line", "preserve-breaks", "wrap");
        assertShorthand("white-space", "pre-wrap", "pre-wrap", "preserve", "wrap");
        assertShorthand("white-space", "preserve nowrap", "pre", "preserve", "nowrap");
        assertShorthand("white-space", "preserve-breaks", "pre-line", "preserve-breaks", "wrap");
        assertShorthand("white-space", "preserve-spaces", "preserve-spaces", "preserve-spaces", "wrap");
        assertShorthand("white-space", "wrap", "normal", "collapse", "wrap");
    }

    /**
     * The CSS-wide keywords are valid for all shorthands.
     */
    @Test
    public void cssWideKeyword() {
        assertShorthand("margin", "INHERIT", "inherit", "inherit", "inherit", "inherit", "inherit");
        assertShorthand("flex", "initial", "initial", "initial", "initial", "initial");
        assertInvalid("margin", "inherit 1px");
    }

    /**
     * Numbers are valid for some of the shorthands in quirks mode.
     */
    @Test
    public void quirksMode() {
        assertEquals("{margin-top=5px, margin-right=0px, margin-bottom=5px, margin-left=0px}",
                SHORTHANDS.expand("margin", "5 0", true).toString());
        assertTrue(SHORTHANDS.expand("border", "5 solid", true).isEmpty());
        assertTrue(SHORTHANDS.expand("padding", "-5", true).isEmpty());
        assertTrue(SHORTHANDS.expand("inset", "5", true).isEmpty());
    }

    /**
     * Longhands not supported by the browser.
     */
    @Test
    public void unsupportedLonghand() {
        assertTrue(SHORTHANDS.expand("columns", "2 / 50px", false).isEmpty());
        assertEquals("{column-width=auto, column-count=2, column-height=50px, column-wrap=auto}",
                CssShorthands.of(BrowserVersion.CHROME).expand("columns", "2 / 50px", false).toString());
    }

    /**
     * The box of the origin together with a special value for the clip.
     */
    @Test
    public void backgroundClipText() {
        assertShorthand("background", "content-box text", "content-box text",
                "none", "0%", "0%", "auto", "repeat", "content-box", "text", "scroll", "rgba(0, 0, 0, 0)");
        assertInvalid("background", "text text");
    }

    /**
     * There is no number in front of the unit.
     */
    @Test
    public void gridTemplateUnitOnly() {
        assertInvalid("grid-template", "fr / fr");
    }

    /**
     * Alias names.
     */
    @Test
    public void getName() {
        assertEquals("border-radius", SHORTHANDS.getName("-webkit-border-radius"));
        assertEquals("border-radius", SHORTHANDS.getName("webkit-border-radius"));
        assertEquals("gap", SHORTHANDS.getName("grid-gap"));
        assertEquals("font-width", SHORTHANDS.getName("font-stretch"));
        assertEquals("font-stretch", CssShorthands.of(BrowserVersion.CHROME).getName("font-stretch"));
        assertEquals("unknown", SHORTHANDS.getName("unknown"));
    }

    /**
     * The shorthand with the most longhands is the first one.
     */
    @Test
    public void getShorthands() {
        assertEquals("[border, border-width, border-top]", SHORTHANDS.getShorthands("border-top-width").toString());
        assertEquals("[]", SHORTHANDS.getShorthands("color").toString());
    }
}
