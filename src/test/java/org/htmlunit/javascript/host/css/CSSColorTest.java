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
package org.htmlunit.javascript.host.css;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for the parsing of the color functions (rgb(), hsl(), hwb()), hex colors and color keywords.
 * Each test logs the specified value (from the style sheet) and the computed value.
 *
 * @author Ronald Brill
 */
public class CSSColorTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120, 75%, 25%)", "hsl(120, 75%, 25%)"},
            EDGE = {"hsl(120, 75%, 25%)", "hsl(120, 75%, 25%)"},
            FF = {"hsl(120, 75%, 25%)", "hsl(120, 75%, 25%)"},
            FF_ESR = {"hsl(120, 75%, 25%)", "hsl(120, 75%, 25%)"})
    public void hslLegacy() throws Exception {
        color("hsl(120, 75%, 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsl(120, 75%, 25%, 0.5)", "hsl(120, 75%, 25%, 0.5)"},
            EDGE = {"hsl(120, 75%, 25%, 0.5)", "hsl(120, 75%, 25%, 0.5)"},
            FF = {"hsl(120, 75%, 25%, 0.5)", "hsl(120, 75%, 25%, 0.5)"},
            FF_ESR = {"hsl(120, 75%, 25%, 0.5)", "hsl(120, 75%, 25%, 0.5)"})
    public void hslLegacyAlpha() throws Exception {
        color("hsl(120, 75%, 25%, 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsl(120, 75%, 25%, 50%)", "hsl(120, 75%, 25%, 50%)"},
            EDGE = {"hsl(120, 75%, 25%, 50%)", "hsl(120, 75%, 25%, 50%)"},
            FF = {"hsl(120, 75%, 25%, 50%)", "hsl(120, 75%, 25%, 50%)"},
            FF_ESR = {"hsl(120, 75%, 25%, 50%)", "hsl(120, 75%, 25%, 50%)"})
    public void hslLegacyAlphaPercent() throws Exception {
        color("hsl(120, 75%, 25%, 50%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120deg, 75%, 25%)", "hsl(120deg, 75%, 25%)"},
            EDGE = {"hsl(120deg, 75%, 25%)", "hsl(120deg, 75%, 25%)"},
            FF = {"hsl(120deg, 75%, 25%)", "hsl(120deg, 75%, 25%)"},
            FF_ESR = {"hsl(120deg, 75%, 25%)", "hsl(120deg, 75%, 25%)"})
    public void hslLegacyHueDeg() throws Exception {
        color("hsl(120deg, 75%, 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120, 75, 25)", "hsl(120, 75, 25)"},
            EDGE = {"hsl(120, 75, 25)", "hsl(120, 75, 25)"},
            FF = {"hsl(120, 75, 25)", "hsl(120, 75, 25)"},
            FF_ESR = {"hsl(120, 75, 25)", "hsl(120, 75, 25)"})
    public void hslLegacyNumbers() throws Exception {
        color("hsl(120, 75, 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(none, 75%, 25%)", "hsl(none, 75%, 25%)"},
            EDGE = {"hsl(none, 75%, 25%)", "hsl(none, 75%, 25%)"},
            FF = {"hsl(none, 75%, 25%)", "hsl(none, 75%, 25%)"},
            FF_ESR = {"hsl(none, 75%, 25%)", "hsl(none, 75%, 25%)"})
    public void hslLegacyNone() throws Exception {
        color("hsl(none, 75%, 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75%, 25%)", "hsl(120 75%, 25%)"},
            EDGE = {"hsl(120 75%, 25%)", "hsl(120 75%, 25%)"},
            FF = {"hsl(120 75%, 25%)", "hsl(120 75%, 25%)"},
            FF_ESR = {"hsl(120 75%, 25%)", "hsl(120 75%, 25%)"})
    public void hslLegacyMixedSeparators() throws Exception {
        color("hsl(120 75%, 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120, 75% 25%)", "hsl(120, 75% 25%)"},
            EDGE = {"hsl(120, 75% 25%)", "hsl(120, 75% 25%)"},
            FF = {"hsl(120, 75% 25%)", "hsl(120, 75% 25%)"},
            FF_ESR = {"hsl(120, 75% 25%)", "hsl(120, 75% 25%)"})
    public void hslLegacyMissingComma() throws Exception {
        color("hsl(120, 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120, 75%, 25% / 0.5)", "hsl(120, 75%, 25% / 0.5)"},
            EDGE = {"hsl(120, 75%, 25% / 0.5)", "hsl(120, 75%, 25% / 0.5)"},
            FF = {"hsl(120, 75%, 25% / 0.5)", "hsl(120, 75%, 25% / 0.5)"},
            FF_ESR = {"hsl(120, 75%, 25% / 0.5)", "hsl(120, 75%, 25% / 0.5)"})
    public void hslLegacyAlphaSlash() throws Exception {
        color("hsl(120, 75%, 25% / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsla(120, 75%, 25%)", "hsla(120, 75%, 25%)"},
            EDGE = {"hsla(120, 75%, 25%)", "hsla(120, 75%, 25%)"},
            FF = {"hsla(120, 75%, 25%)", "hsla(120, 75%, 25%)"},
            FF_ESR = {"hsla(120, 75%, 25%)", "hsla(120, 75%, 25%)"})
    public void hslaLegacy() throws Exception {
        color("hsla(120, 75%, 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsla(120, 75%, 25%, 0.5)", "hsla(120, 75%, 25%, 0.5)"},
            EDGE = {"hsla(120, 75%, 25%, 0.5)", "hsla(120, 75%, 25%, 0.5)"},
            FF = {"hsla(120, 75%, 25%, 0.5)", "hsla(120, 75%, 25%, 0.5)"},
            FF_ESR = {"hsla(120, 75%, 25%, 0.5)", "hsla(120, 75%, 25%, 0.5)"})
    public void hslaLegacyAlpha() throws Exception {
        color("hsla(120, 75%, 25%, 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25%)", "hsl(120 75% 25%)"},
            EDGE = {"hsl(120 75% 25%)", "hsl(120 75% 25%)"},
            FF = {"hsl(120 75% 25%)", "hsl(120 75% 25%)"},
            FF_ESR = {"hsl(120 75% 25%)", "hsl(120 75% 25%)"})
    public void hslModern() throws Exception {
        color("hsl(120 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25)", "hsl(120 75 25)"},
            EDGE = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF_ESR = {"hsl(120 75 25)", "hsl(120 75 25)"})
    public void hslModernNumbers() throws Exception {
        color("hsl(120 75 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25%)", "hsl(120 75 25%)"},
            EDGE = {"hsl(120 75 25%)", "hsl(120 75 25%)"},
            FF = {"hsl(120 75 25%)", "hsl(120 75 25%)"},
            FF_ESR = {"hsl(120 75 25%)", "hsl(120 75 25%)"})
    public void hslModernNumberSaturation() throws Exception {
        color("hsl(120 75 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25)", "hsl(120 75% 25)"},
            EDGE = {"hsl(120 75% 25)", "hsl(120 75% 25)"},
            FF = {"hsl(120 75% 25)", "hsl(120 75% 25)"},
            FF_ESR = {"hsl(120 75% 25)", "hsl(120 75% 25)"})
    public void hslModernNumberLightness() throws Exception {
        color("hsl(120 75% 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25)", "hsl(120 75 25)"},
            EDGE = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF_ESR = {"hsl(120 75 25)", "hsl(120 75 25)"})
    public void hslModernDecimalNumbers() throws Exception {
        color("hsl(120.0 75.0 25.0)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25% / 0.5)", "hsl(120 75% 25% / 0.5)"},
            EDGE = {"hsl(120 75% 25% / 0.5)", "hsl(120 75% 25% / 0.5)"},
            FF = {"hsl(120 75% 25% / 0.5)", "hsl(120 75% 25% / 0.5)"},
            FF_ESR = {"hsl(120 75% 25% / 0.5)", "hsl(120 75% 25% / 0.5)"})
    public void hslModernAlpha() throws Exception {
        color("hsl(120 75% 25% / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25% / 50%)", "hsl(120 75% 25% / 50%)"},
            EDGE = {"hsl(120 75% 25% / 50%)", "hsl(120 75% 25% / 50%)"},
            FF = {"hsl(120 75% 25% / 50%)", "hsl(120 75% 25% / 50%)"},
            FF_ESR = {"hsl(120 75% 25% / 50%)", "hsl(120 75% 25% / 50%)"})
    public void hslModernAlphaPercent() throws Exception {
        color("hsl(120 75% 25% / 50%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25 / 0.5)", "hsl(120 75 25 / 0.5)"},
            EDGE = {"hsl(120 75 25 / 0.5)", "hsl(120 75 25 / 0.5)"},
            FF = {"hsl(120 75 25 / 0.5)", "hsl(120 75 25 / 0.5)"},
            FF_ESR = {"hsl(120 75 25 / 0.5)", "hsl(120 75 25 / 0.5)"})
    public void hslModernNumbersAlpha() throws Exception {
        color("hsl(120 75 25 / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25 / 50%)", "hsl(120 75 25 / 50%)"},
            EDGE = {"hsl(120 75 25 / 50%)", "hsl(120 75 25 / 50%)"},
            FF = {"hsl(120 75 25 / 50%)", "hsl(120 75 25 / 50%)"},
            FF_ESR = {"hsl(120 75 25 / 50%)", "hsl(120 75 25 / 50%)"})
    public void hslModernNumbersAlphaPercent() throws Exception {
        color("hsl(120 75 25 / 50%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0)", "rgba(16, 112, 16, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25% / 0)", "hsl(120 75% 25% / 0)"},
            EDGE = {"hsl(120 75% 25% / 0)", "hsl(120 75% 25% / 0)"},
            FF = {"hsl(120 75% 25% / 0)", "hsl(120 75% 25% / 0)"},
            FF_ESR = {"hsl(120 75% 25% / 0)", "hsl(120 75% 25% / 0)"})
    public void hslModernAlphaZero() throws Exception {
        color("hsl(120 75% 25% / 0)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25% / 1)", "hsl(120 75% 25% / 1)"},
            EDGE = {"hsl(120 75% 25% / 1)", "hsl(120 75% 25% / 1)"},
            FF = {"hsl(120 75% 25% / 1)", "hsl(120 75% 25% / 1)"},
            FF_ESR = {"hsl(120 75% 25% / 1)", "hsl(120 75% 25% / 1)"})
    public void hslModernAlphaOne() throws Exception {
        color("hsl(120 75% 25% / 1)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25% / 2)", "hsl(120 75% 25% / 2)"},
            EDGE = {"hsl(120 75% 25% / 2)", "hsl(120 75% 25% / 2)"},
            FF = {"hsl(120 75% 25% / 2)", "hsl(120 75% 25% / 2)"},
            FF_ESR = {"hsl(120 75% 25% / 2)", "hsl(120 75% 25% / 2)"})
    public void hslModernAlphaGreaterOne() throws Exception {
        color("hsl(120 75% 25% / 2)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0)", "rgba(16, 112, 16, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25% / -1)", "hsl(120 75% 25% / -1)"},
            EDGE = {"hsl(120 75% 25% / -1)", "hsl(120 75% 25% / -1)"},
            FF = {"hsl(120 75% 25% / -1)", "hsl(120 75% 25% / -1)"},
            FF_ESR = {"hsl(120 75% 25% / -1)", "hsl(120 75% 25% / -1)"})
    public void hslModernAlphaNegative() throws Exception {
        color("hsl(120 75% 25% / -1)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"hsl(120 75% 25% / none)", "hsl(120 75% 25% / none)"},
            FF_ESR = {"rgba(16, 112, 16, 0)", "rgba(16, 112, 16, 0)"})
    @HtmlUnitNYI(FF_ESR = {"hsl(120 75% 25% / none)", "hsl(120 75% 25% / none)"})
    public void hslModernAlphaNone() throws Exception {
        color("hsl(120 75% 25% / none)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hslModernAlphaMissing() throws Exception {
        color("hsl(120 75% 25% /)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsla(120 75% 25%)", "hsla(120 75% 25%)"},
            EDGE = {"hsla(120 75% 25%)", "hsla(120 75% 25%)"},
            FF = {"hsla(120 75% 25%)", "hsla(120 75% 25%)"},
            FF_ESR = {"hsla(120 75% 25%)", "hsla(120 75% 25%)"})
    public void hslaModern() throws Exception {
        color("hsla(120 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsla(120 75 25)", "hsla(120 75 25)"},
            EDGE = {"hsla(120 75 25)", "hsla(120 75 25)"},
            FF = {"hsla(120 75 25)", "hsla(120 75 25)"},
            FF_ESR = {"hsla(120 75 25)", "hsla(120 75 25)"})
    public void hslaModernNumbers() throws Exception {
        color("hsla(120 75 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsla(120 75 25 / 0.5)", "hsla(120 75 25 / 0.5)"},
            EDGE = {"hsla(120 75 25 / 0.5)", "hsla(120 75 25 / 0.5)"},
            FF = {"hsla(120 75 25 / 0.5)", "hsla(120 75 25 / 0.5)"},
            FF_ESR = {"hsla(120 75 25 / 0.5)", "hsla(120 75 25 / 0.5)"})
    public void hslaModernNumbersAlpha() throws Exception {
        color("hsla(120 75 25 / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120deg 75% 25%)", "hsl(120deg 75% 25%)"},
            EDGE = {"hsl(120deg 75% 25%)", "hsl(120deg 75% 25%)"},
            FF = {"hsl(120deg 75% 25%)", "hsl(120deg 75% 25%)"},
            FF_ESR = {"hsl(120deg 75% 25%)", "hsl(120deg 75% 25%)"})
    public void hslHueDeg() throws Exception {
        color("hsl(120deg 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 112)", "rgb(16, 112, 112)"})
    @HtmlUnitNYI(CHROME = {"hsl(0.5turn 75% 25%)", "hsl(0.5turn 75% 25%)"},
            EDGE = {"hsl(0.5turn 75% 25%)", "hsl(0.5turn 75% 25%)"},
            FF = {"hsl(0.5turn 75% 25%)", "hsl(0.5turn 75% 25%)"},
            FF_ESR = {"hsl(0.5turn 75% 25%)", "hsl(0.5turn 75% 25%)"})
    public void hslHueTurn() throws Exception {
        color("hsl(0.5turn 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 112)", "rgb(16, 112, 112)"})
    @HtmlUnitNYI(CHROME = {"hsl(200grad 75% 25%)",
                           "hsl(200grad 75% 25%)"},
            EDGE = {"hsl(200grad 75% 25%)",
                    "hsl(200grad 75% 25%)"},
            FF = {"hsl(200grad 75% 25%)",
                  "hsl(200grad 75% 25%)"},
            FF_ESR = {"hsl(200grad 75% 25%)",
                      "hsl(200grad 75% 25%)"})
    public void hslHueGrad() throws Exception {
        color("hsl(200grad 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 112)", "rgb(16, 112, 112)"})
    @HtmlUnitNYI(CHROME = {"hsl(3.14159265rad 75% 25%)", "hsl(3.14159265rad 75% 25%)"},
            EDGE = {"hsl(3.14159265rad 75% 25%)", "hsl(3.14159265rad 75% 25%)"},
            FF = {"hsl(3.14159265rad 75% 25%)", "hsl(3.14159265rad 75% 25%)"},
            FF_ESR = {"hsl(3.14159265rad 75% 25%)", "hsl(3.14159265rad 75% 25%)"})
    public void hslHueRad() throws Exception {
        color("hsl(3.14159265rad 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(-240 75% 25%)", "hsl(-240 75% 25%)"},
            EDGE = {"hsl(-240 75% 25%)", "hsl(-240 75% 25%)"},
            FF = {"hsl(-240 75% 25%)","hsl(-240 75% 25%)"},
            FF_ESR = {"hsl(-240 75% 25%)", "hsl(-240 75% 25%)"})
    public void hslHueNegative() throws Exception {
        color("hsl(-240 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(480 75% 25%)", "hsl(480 75% 25%)"},
            EDGE = {"hsl(480 75% 25%)", "hsl(480 75% 25%)"},
            FF = {"hsl(480 75% 25%)", "hsl(480 75% 25%)"},
            FF_ESR = {"hsl(480 75% 25%)", "hsl(480 75% 25%)"})
    public void hslHueGreater360() throws Exception {
        color("hsl(480 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"hsl(none 75% 25%)", "hsl(none 75% 25%)"},
            FF_ESR = {"rgb(112, 16, 16)", "rgb(112, 16, 16)"})
    @HtmlUnitNYI(FF_ESR = {"hsl(none 75% 25%)", "hsl(none 75% 25%)"})
    public void hslHueNone() throws Exception {
        color("hsl(none 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hslHuePercent() throws Exception {
        color("hsl(50% 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hslHueUnknownUnit() throws Exception {
        color("hsl(120px 75% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"hsl(120 none 25%)", "hsl(120 none 25%)"},
            FF_ESR = {"rgb(64, 64, 64)", "rgb(64, 64, 64)"})
    @HtmlUnitNYI(FF_ESR = {"hsl(120 none 25%)", "hsl(120 none 25%)"})
    public void hslSaturationNone() throws Exception {
        color("hsl(120 none 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(64, 64, 64)", "rgb(64, 64, 64)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 0 25)", "hsl(120 0 25)"},
            EDGE = {"hsl(120 0 25)", "hsl(120 0 25)"},
            FF = {"hsl(120 0 25)", "hsl(120 0 25)"},
            FF_ESR = {"hsl(120 0 25)", "hsl(120 0 25)"})
    public void hslSaturationZero() throws Exception {
        color("hsl(120 0 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"rgb(0, 128, 0)", "rgb(0, 128, 0)"},
            FF = {"rgb(0, 102, 0)", "rgb(0, 102, 0)"},
            FF_ESR = {"rgb(0, 102, 0)", "rgb(0, 102, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 150% 20%)", "hsl(120 150% 20%)"},
            EDGE = {"hsl(120 150% 20%)", "hsl(120 150% 20%)"},
            FF = {"hsl(120 150% 20%)", "hsl(120 150% 20%)"},
            FF_ESR = {"hsl(120 150% 20%)", "hsl(120 150% 20%)"})
    public void hslSaturationGreater100() throws Exception {
        color("hsl(120 150% 20%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"rgb(0, 128, 0)", "rgb(0, 128, 0)"},
            FF = {"rgb(0, 102, 0)", "rgb(0, 102, 0)"},
            FF_ESR = {"rgb(0, 102, 0)", "rgb(0, 102, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 150 20)", "hsl(120 150 20)"},
            EDGE = {"hsl(120 150 20)", "hsl(120 150 20)"},
            FF = {"hsl(120 150 20)", "hsl(120 150 20)"},
            FF_ESR = {"hsl(120 150 20)", "hsl(120 150 20)"})
    public void hslSaturationGreater100Number() throws Exception {
        color("hsl(120 150 20)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(64, 64, 64)", "rgb(64, 64, 64)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 -10% 25%)", "hsl(120 -10% 25%)"},
            EDGE = {"hsl(120 -10% 25%)", "hsl(120 -10% 25%)"},
            FF = {"hsl(120 -10% 25%)", "hsl(120 -10% 25%)"},
            FF_ESR = {"hsl(120 -10% 25%)", "hsl(120 -10% 25%)"})
    public void hslSaturationNegative() throws Exception {
        color("hsl(120 -10% 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"hsl(120 75% none)", "hsl(120 75% none)"},
            FF_ESR = {"rgb(0, 0, 0)", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(FF_ESR = {"hsl(120 75% none)", "hsl(120 75% none)"})
    public void hslLightnessNone() throws Exception {
        color("hsl(120 75% none)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 255, 255)", "rgb(255, 255, 255)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 150%)", "hsl(120 75% 150%)"},
            EDGE = {"hsl(120 75% 150%)", "hsl(120 75% 150%)"},
            FF = {"hsl(120 75% 150%)", "hsl(120 75% 150%)"},
            FF_ESR = {"hsl(120 75% 150%)", "hsl(120 75% 150%)"})
    public void hslLightnessGreater100() throws Exception {
        color("hsl(120 75% 150%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 255, 255)", "rgb(255, 255, 255)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 150)", "hsl(120 75 150)"},
            EDGE = {"hsl(120 75 150)", "hsl(120 75 150)"},
            FF = {"hsl(120 75 150)", "hsl(120 75 150)"},
            FF_ESR = {"hsl(120 75 150)", "hsl(120 75 150)"})
    public void hslLightnessGreater100Number() throws Exception {
        color("hsl(120 75 150)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% -10%)", "hsl(120 75% -10%)"},
            EDGE = {"hsl(120 75% -10%)", "hsl(120 75% -10%)"},
            FF = {"hsl(120 75% -10%)", "hsl(120 75% -10%)"},
            FF_ESR = {"hsl(120 75% -10%)", "hsl(120 75% -10%)"})
    public void hslLightnessNegative() throws Exception {
        color("hsl(120 75% -10%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hslSaturationUnit() throws Exception {
        color("hsl(120 75px 25%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25)", "hsl(120 75 25)"},
            EDGE = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF_ESR = {"hsl(120 75 25)", "hsl(120 75 25)"})
    public void hslUpperCase() throws Exception {
        color("HSL(120 75 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsla(120, 75%, 25%, 0.5)", "hsla(120, 75%, 25%, 0.5)"},
            EDGE = {"hsla(120, 75%, 25%, 0.5)", "hsla(120, 75%, 25%, 0.5)"},
            FF = {"hsla(120, 75%, 25%, 0.5)", "hsla(120, 75%, 25%, 0.5)"},
            FF_ESR = {"hsla(120, 75%, 25%, 0.5)", "hsla(120, 75%, 25%, 0.5)"})
    public void hslaUpperCase() throws Exception {
        color("HSLA(120, 75%, 25%, 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25)", "hsl(120 75 25)"},
            EDGE = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF_ESR = {"hsl(120 75 25)", "hsl(120 75 25)"})
    public void hslWhitespace() throws Exception {
        color("hsl(  120   75   25  )");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(calc(60 * 2) calc(70 + 5) 25)",
                           "hsl(calc(60 * 2) calc(70 + 5) 25)"},
            EDGE = {"hsl(calc(60 * 2) calc(70 + 5) 25)",
                    "hsl(calc(60 * 2) calc(70 + 5) 25)"},
            FF = {"hsl(calc(60 * 2) calc(70 + 5) 25)",
                  "hsl(calc(60 * 2) calc(70 + 5) 25)"},
            FF_ESR = {"hsl(calc(60 * 2) calc(70 + 5) 25)",
                      "hsl(calc(60 * 2) calc(70 + 5) 25)"})
    public void hslCalc() throws Exception {
        color("hsl(calc(60 * 2) calc(70 + 5) 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hslTooFewArguments() throws Exception {
        color("hsl(120 75%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75% 25% 0.5)", "hsl(120 75% 25% 0.5)"},
            EDGE = {"hsl(120 75% 25% 0.5)", "hsl(120 75% 25% 0.5)"},
            FF = {"hsl(120 75% 25% 0.5)", "hsl(120 75% 25% 0.5)"},
            FF_ESR = {"hsl(120 75% 25% 0.5)", "hsl(120 75% 25% 0.5)"})
    public void hslTooManyArguments() throws Exception {
        color("hsl(120 75% 25% 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hslEmpty() throws Exception {
        color("hsl()");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hslNotClosed() throws Exception {
        color("hsl(120 75% 25%");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20% 40%)", "hwb(120 20% 40%)"},
            EDGE = {"hwb(120 20% 40%)", "hwb(120 20% 40%)"},
            FF = {"hwb(120 20% 40%)", "hwb(120 20% 40%)"},
            FF_ESR = {"hwb(120 20% 40%)", "hwb(120 20% 40%)"})
    public void hwb() throws Exception {
        color("hwb(120 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20 40)", "hwb(120 20 40)"},
            EDGE = {"hwb(120 20 40)", "hwb(120 20 40)"},
            FF = {"hwb(120 20 40)", "hwb(120 20 40)"},
            FF_ESR = {"hwb(120 20 40)", "hwb(120 20 40)"})
    public void hwbNumbers() throws Exception {
        color("hwb(120 20 40)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20 40%)", "hwb(120 20 40%)"},
            EDGE = {"hwb(120 20 40%)", "hwb(120 20 40%)"},
            FF = {"hwb(120 20 40%)", "hwb(120 20 40%)"},
            FF_ESR = {"hwb(120 20 40%)", "hwb(120 20 40%)"})
    public void hwbNumberWhiteness() throws Exception {
        color("hwb(120 20 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20% 40)", "hwb(120 20% 40)"},
            EDGE = {"hwb(120 20% 40)", "hwb(120 20% 40)"},
            FF = {"hwb(120 20% 40)", "hwb(120 20% 40)"},
            FF_ESR = {"hwb(120 20% 40)", "hwb(120 20% 40)"})
    public void hwbNumberBlackness() throws Exception {
        color("hwb(120 20% 40)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20 40)", "hwb(120 20 40)"},
            EDGE = {"hwb(120 20 40)", "hwb(120 20 40)"},
            FF = {"hwb(120 20 40)", "hwb(120 20 40)"},
            FF_ESR = {"hwb(120 20 40)", "hwb(120 20 40)"})
    public void hwbDecimalNumbers() throws Exception {
        color("hwb(120.0 20.0 40.0)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(51, 153, 51, 0.5)", "rgba(51, 153, 51, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20% 40% / 0.5)", "hwb(120 20% 40% / 0.5)"},
            EDGE = {"hwb(120 20% 40% / 0.5)", "hwb(120 20% 40% / 0.5)"},
            FF = {"hwb(120 20% 40% / 0.5)", "hwb(120 20% 40% / 0.5)"},
            FF_ESR = {"hwb(120 20% 40% / 0.5)", "hwb(120 20% 40% / 0.5)"})
    public void hwbAlpha() throws Exception {
        color("hwb(120 20% 40% / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(51, 153, 51, 0.5)", "rgba(51, 153, 51, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20% 40% / 50%)", "hwb(120 20% 40% / 50%)"},
            EDGE = {"hwb(120 20% 40% / 50%)", "hwb(120 20% 40% / 50%)"},
            FF = {"hwb(120 20% 40% / 50%)", "hwb(120 20% 40% / 50%)"},
            FF_ESR = {"hwb(120 20% 40% / 50%)", "hwb(120 20% 40% / 50%)"})
    public void hwbAlphaPercent() throws Exception {
        color("hwb(120 20% 40% / 50%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(51, 153, 51, 0.5)", "rgba(51, 153, 51, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20 40 / 0.5)", "hwb(120 20 40 / 0.5)"},
            EDGE = {"hwb(120 20 40 / 0.5)", "hwb(120 20 40 / 0.5)"},
            FF = {"hwb(120 20 40 / 0.5)", "hwb(120 20 40 / 0.5)"},
            FF_ESR = {"hwb(120 20 40 / 0.5)", "hwb(120 20 40 / 0.5)"})
    public void hwbNumbersAlpha() throws Exception {
        color("hwb(120 20 40 / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(51, 153, 51, 0.5)", "rgba(51, 153, 51, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20 40 / 50%)", "hwb(120 20 40 / 50%)"},
            EDGE = {"hwb(120 20 40 / 50%)", "hwb(120 20 40 / 50%)"},
            FF = {"hwb(120 20 40 / 50%)", "hwb(120 20 40 / 50%)"},
            FF_ESR = {"hwb(120 20 40 / 50%)", "hwb(120 20 40 / 50%)"})
    public void hwbNumbersAlphaPercent() throws Exception {
        color("hwb(120 20 40 / 50%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(51, 153, 51, 0)", "rgba(51, 153, 51, 0)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20% 40% / 0)", "hwb(120 20% 40% / 0)"},
            EDGE = {"hwb(120 20% 40% / 0)", "hwb(120 20% 40% / 0)"},
            FF = {"hwb(120 20% 40% / 0)", "hwb(120 20% 40% / 0)"},
            FF_ESR = {"hwb(120 20% 40% / 0)", "hwb(120 20% 40% / 0)"})
    public void hwbAlphaZero() throws Exception {
        color("hwb(120 20% 40% / 0)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20% 40% / 2)", "hwb(120 20% 40% / 2)"},
            EDGE = {"hwb(120 20% 40% / 2)", "hwb(120 20% 40% / 2)"},
            FF = {"hwb(120 20% 40% / 2)", "hwb(120 20% 40% / 2)"},
            FF_ESR = {"hwb(120 20% 40% / 2)", "hwb(120 20% 40% / 2)"})
    public void hwbAlphaGreaterOne() throws Exception {
        color("hwb(120 20% 40% / 2)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"hwb(120 20% 40% / none)", "hwb(120 20% 40% / none)"},
            FF_ESR = {"rgba(51, 153, 51, 0)", "rgba(51, 153, 51, 0)"})
    @HtmlUnitNYI(FF_ESR = {"hwb(120 20% 40% / none)", "hwb(120 20% 40% / none)"})
    public void hwbAlphaNone() throws Exception {
        color("hwb(120 20% 40% / none)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120deg 20% 40%)", "hwb(120deg 20% 40%)"},
            EDGE = {"hwb(120deg 20% 40%)", "hwb(120deg 20% 40%)"},
            FF = {"hwb(120deg 20% 40%)", "hwb(120deg 20% 40%)"},
            FF_ESR = {"hwb(120deg 20% 40%)", "hwb(120deg 20% 40%)"})
    public void hwbHueDeg() throws Exception {
        color("hwb(120deg 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 153)", "rgb(51, 153, 153)"})
    @HtmlUnitNYI(CHROME = {"hwb(0.5turn 20% 40%)", "hwb(0.5turn 20% 40%)"},
            EDGE = {"hwb(0.5turn 20% 40%)", "hwb(0.5turn 20% 40%)"},
            FF = {"hwb(0.5turn 20% 40%)", "hwb(0.5turn 20% 40%)"},
            FF_ESR = {"hwb(0.5turn 20% 40%)", "hwb(0.5turn 20% 40%)"})
    public void hwbHueTurn() throws Exception {
        color("hwb(0.5turn 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 153)", "rgb(51, 153, 153)"})
    @HtmlUnitNYI(CHROME = {"hwb(200grad 20% 40%)", "hwb(200grad 20% 40%)"},
            EDGE = {"hwb(200grad 20% 40%)", "hwb(200grad 20% 40%)"},
            FF = {"hwb(200grad 20% 40%)","hwb(200grad 20% 40%)"},
            FF_ESR = {"hwb(200grad 20% 40%)", "hwb(200grad 20% 40%)"})
    public void hwbHueGrad() throws Exception {
        color("hwb(200grad 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 153)", "rgb(51, 153, 153)"})
    @HtmlUnitNYI(CHROME = {"hwb(3.14159265rad 20% 40%)", "hwb(3.14159265rad 20% 40%)"},
            EDGE = {"hwb(3.14159265rad 20% 40%)", "hwb(3.14159265rad 20% 40%)"},
            FF = {"hwb(3.14159265rad 20% 40%)", "hwb(3.14159265rad 20% 40%)"},
            FF_ESR = {"hwb(3.14159265rad 20% 40%)", "hwb(3.14159265rad 20% 40%)"})
    public void hwbHueRad() throws Exception {
        color("hwb(3.14159265rad 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(-240 20% 40%)", "hwb(-240 20% 40%)"},
            EDGE = {"hwb(-240 20% 40%)", "hwb(-240 20% 40%)"},
            FF = {"hwb(-240 20% 40%)", "hwb(-240 20% 40%)"},
            FF_ESR = {"hwb(-240 20% 40%)", "hwb(-240 20% 40%)"})
    public void hwbHueNegative() throws Exception {
        color("hwb(-240 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(480 20% 40%)", "hwb(480 20% 40%)"},
            EDGE = {"hwb(480 20% 40%)", "hwb(480 20% 40%)"},
            FF = {"hwb(480 20% 40%)", "hwb(480 20% 40%)"},
            FF_ESR = {"hwb(480 20% 40%)", "hwb(480 20% 40%)"})
    public void hwbHueGreater360() throws Exception {
        color("hwb(480 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"hwb(none 20% 40%)", "hwb(none 20% 40%)"},
            FF_ESR = {"rgb(153, 51, 51)", "rgb(153, 51, 51)"})
    @HtmlUnitNYI(FF_ESR = {"hwb(none 20% 40%)", "hwb(none 20% 40%)"})
    public void hwbHueNone() throws Exception {
        color("hwb(none 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"hwb(120 none 40%)", "hwb(120 none 40%)"},
            FF_ESR = {"rgb(0, 153, 0)", "rgb(0, 153, 0)"})
    @HtmlUnitNYI(FF_ESR = {"hwb(120 none 40%)", "hwb(120 none 40%)"})
    public void hwbWhitenessNone() throws Exception {
        color("hwb(120 none 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"hwb(120 20% none)", "hwb(120 20% none)"},
            FF_ESR = {"rgb(51, 255, 51)", "rgb(51, 255, 51)"})
    @HtmlUnitNYI(FF_ESR = {"hwb(120 20% none)", "hwb(120 20% none)"})
    public void hwbBlacknessNone() throws Exception {
        color("hwb(120 20% none)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(153, 153, 153)", "rgb(153, 153, 153)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 75% 50%)", "hwb(120 75% 50%)"},
            EDGE = {"hwb(120 75% 50%)", "hwb(120 75% 50%)"},
            FF = {"hwb(120 75% 50%)", "hwb(120 75% 50%)"},
            FF_ESR = {"hwb(120 75% 50%)", "hwb(120 75% 50%)"})
    public void hwbSumGreater100() throws Exception {
        color("hwb(120 75% 50%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(153, 153, 153)", "rgb(153, 153, 153)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 75 50)", "hwb(120 75 50)"},
            EDGE = {"hwb(120 75 50)", "hwb(120 75 50)"},
            FF = {"hwb(120 75 50)", "hwb(120 75 50)"},
            FF_ESR = {"hwb(120 75 50)", "hwb(120 75 50)"})
    public void hwbSumGreater100Numbers() throws Exception {
        color("hwb(120 75 50)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 255, 255)", "rgb(255, 255, 255)"})
    @HtmlUnitNYI(CHROME = {"hwb(0 100% 0%)", "hwb(0 100% 0%)"},
            EDGE = {"hwb(0 100% 0%)", "hwb(0 100% 0%)"},
            FF = {"hwb(0 100% 0%)", "hwb(0 100% 0%)"},
            FF_ESR = {"hwb(0 100% 0%)", "hwb(0 100% 0%)"})
    public void hwbWhite() throws Exception {
        color("hwb(0 100% 0%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hwb(0 0 100)", "hwb(0 0 100)"},
            EDGE = {"hwb(0 0 100)", "hwb(0 0 100)"},
            FF = {"hwb(0 0 100)", "hwb(0 0 100)"},
            FF_ESR = {"hwb(0 0 100)", "hwb(0 0 100)"})
    public void hwbBlack() throws Exception {
        color("hwb(0 0 100)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20 40)", "hwb(120 20 40)"},
            EDGE = {"hwb(120 20 40)", "hwb(120 20 40)"},
            FF = {"hwb(120 20 40)", "hwb(120 20 40)"},
            FF_ESR = {"hwb(120 20 40)", "hwb(120 20 40)"})
    public void hwbUpperCase() throws Exception {
        color("HWB(120 20 40)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(calc(60 * 2) calc(10 + 10) 40)",
                           "hwb(calc(60 * 2) calc(10 + 10) 40)"},
            EDGE = {"hwb(calc(60 * 2) calc(10 + 10) 40)",
                    "hwb(calc(60 * 2) calc(10 + 10) 40)"},
            FF = {"hwb(calc(60 * 2) calc(10 + 10) 40)",
                  "hwb(calc(60 * 2) calc(10 + 10) 40)"},
            FF_ESR = {"hwb(calc(60 * 2) calc(10 + 10) 40)",
                      "hwb(calc(60 * 2) calc(10 + 10) 40)"})
    public void hwbCalc() throws Exception {
        color("hwb(calc(60 * 2) calc(10 + 10) 40)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hwbCommas() throws Exception {
        color("hwb(120, 20%, 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hwbCommasAlpha() throws Exception {
        color("hwb(120, 20%, 40%, 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hwbUnit() throws Exception {
        color("hwb(120 20px 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hwbTooFewArguments() throws Exception {
        color("hwb(120 20%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20% 40% 0.5)", "hwb(120 20% 40% 0.5)"},
            EDGE = {"hwb(120 20% 40% 0.5)", "hwb(120 20% 40% 0.5)"},
            FF = {"hwb(120 20% 40% 0.5)", "hwb(120 20% 40% 0.5)"},
            FF_ESR = {"hwb(120 20% 40% 0.5)", "hwb(120 20% 40% 0.5)"})
    public void hwbTooManyArguments() throws Exception {
        color("hwb(120 20% 40% 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hwbEmpty() throws Exception {
        color("hwb()");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"hwba(120 20% 40%)", "hwba(120 20% 40%)"},
            EDGE = {"hwba(120 20% 40%)", "hwba(120 20% 40%)"},
            FF = {"hwba(120 20% 40%)", "hwba(120 20% 40%)"},
            FF_ESR = {"hwba(120 20% 40%)", "hwba(120 20% 40%)"})
    public void hwba() throws Exception {
        color("hwba(120 20% 40%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    public void rgbLegacy() throws Exception {
        color("rgb(16, 112, 16)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"rgb(16, 112, 16, 0.5)", "rgb(16, 112, 16, 0.5)"},
            EDGE = {"rgb(16, 112, 16, 0.5)", "rgb(16, 112, 16, 0.5)"},
            FF = {"rgb(16, 112, 16, 0.5)", "rgb(16, 112, 16, 0.5)"},
            FF_ESR = {"rgb(16, 112, 16, 0.5)", "rgb(16, 112, 16, 0.5)"})
    public void rgbLegacyAlpha() throws Exception {
        color("rgb(16, 112, 16, 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 102, 153)", "rgb(51, 102, 153)"})
    @HtmlUnitNYI(CHROME = {"rgb(20%, 40%, 60%)", "rgb(20%, 40%, 60%)"},
            EDGE = {"rgb(20%, 40%, 60%)", "rgb(20%, 40%, 60%)"},
            FF = {"rgb(20%, 40%, 60%)", "rgb(20%, 40%, 60%)"},
            FF_ESR = {"rgb(20%, 40%, 60%)", "rgb(20%, 40%, 60%)"})
    public void rgbLegacyPercent() throws Exception {
        color("rgb(20%, 40%, 60%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"rgb(51, 40%, 153)", "rgb(51, 40%, 153)"},
            EDGE = {"rgb(51, 40%, 153)", "rgb(51, 40%, 153)"},
            FF = {"rgb(51, 40%, 153)", "rgb(51, 40%, 153)"},
            FF_ESR = {"rgb(51, 40%, 153)", "rgb(51, 40%, 153)"})
    public void rgbLegacyMixed() throws Exception {
        color("rgb(51, 40%, 153)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"rgba(16, 112, 16)", "rgba(16, 112, 16)"},
            EDGE = {"rgba(16, 112, 16)", "rgba(16, 112, 16)"},
            FF = {"rgba(16, 112, 16)", "rgba(16, 112, 16)"},
            FF_ESR = {"rgba(16, 112, 16)", "rgba(16, 112, 16)"})
    public void rgbaLegacy() throws Exception {
        color("rgba(16, 112, 16)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    public void rgbaLegacyAlpha() throws Exception {
        color("rgba(16, 112, 16, 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"rgb(16 112 16)", "rgb(16 112 16)"},
            EDGE = {"rgb(16 112 16)", "rgb(16 112 16)"},
            FF = {"rgb(16 112 16)", "rgb(16 112 16)"},
            FF_ESR = {"rgb(16 112 16)", "rgb(16 112 16)"})
    public void rgbModern() throws Exception {
        color("rgb(16 112 16)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 102, 153)", "rgb(51, 102, 153)"})
    @HtmlUnitNYI(CHROME = {"rgb(20% 40% 60%)", "rgb(20% 40% 60%)"},
            EDGE = {"rgb(20% 40% 60%)", "rgb(20% 40% 60%)"},
            FF = {"rgb(20% 40% 60%)", "rgb(20% 40% 60%)"},
            FF_ESR = {"rgb(20% 40% 60%)", "rgb(20% 40% 60%)"})
    public void rgbModernPercent() throws Exception {
        color("rgb(20% 40% 60%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 102, 153)", "rgb(51, 102, 153)"})
    @HtmlUnitNYI(CHROME = {"rgb(51 40% 153)", "rgb(51 40% 153)"},
            EDGE = {"rgb(51 40% 153)", "rgb(51 40% 153)"},
            FF = {"rgb(51 40% 153)", "rgb(51 40% 153)"},
            FF_ESR = {"rgb(51 40% 153)", "rgb(51 40% 153)"})
    public void rgbModernMixed() throws Exception {
        color("rgb(51 40% 153)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"rgb(16 112 16 / 0.5)", "rgb(16 112 16 / 0.5)"},
            EDGE = {"rgb(16 112 16 / 0.5)", "rgb(16 112 16 / 0.5)"},
            FF = {"rgb(16 112 16 / 0.5)", "rgb(16 112 16 / 0.5)"},
            FF_ESR = {"rgb(16 112 16 / 0.5)", "rgb(16 112 16 / 0.5)"})
    public void rgbModernAlpha() throws Exception {
        color("rgb(16 112 16 / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"rgb(16 112 16 / 50%)", "rgb(16 112 16 / 50%)"},
            EDGE = {"rgb(16 112 16 / 50%)", "rgb(16 112 16 / 50%)"},
            FF = {"rgb(16 112 16 / 50%)", "rgb(16 112 16 / 50%)"},
            FF_ESR = {"rgb(16 112 16 / 50%)", "rgb(16 112 16 / 50%)"})
    public void rgbModernAlphaPercent() throws Exception {
        color("rgb(16 112 16 / 50%)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"color(srgb none 0.439216 0.0627451)", "color(srgb none 0.439216 0.0627451)"},
            FF = {"rgb(0, 112, 16)", "rgb(0, 112, 16)"},
            FF_ESR = {"rgb(0, 112, 16)", "rgb(0, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"rgb(none 112 16)", "rgb(none 112 16)"},
            EDGE = {"rgb(none 112 16)", "rgb(none 112 16)"},
            FF = {"rgb(none 112 16)", "rgb(none 112 16)"},
            FF_ESR = {"rgb(none 112 16)", "rgb(none 112 16)"})
    public void rgbModernNone() throws Exception {
        color("rgb(none 112 16)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 16)", "rgb(255, 0, 16)"})
    @HtmlUnitNYI(CHROME = {"rgb(300 -10 16)", "rgb(300 -10 16)"},
            EDGE = {"rgb(300 -10 16)", "rgb(300 -10 16)"},
            FF = {"rgb(300 -10 16)", "rgb(300 -10 16)"},
            FF_ESR = {"rgb(300 -10 16)", "rgb(300 -10 16)"})
    public void rgbClamp() throws Exception {
        color("rgb(300 -10 16)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 113, 16)", "rgb(16, 113, 16)"})
    @HtmlUnitNYI(CHROME = {"rgb(16.4 112.6 16)", "rgb(16.4 112.6 16)"},
            EDGE = {"rgb(16.4 112.6 16)", "rgb(16.4 112.6 16)"},
            FF = {"rgb(16.4 112.6 16)", "rgb(16.4 112.6 16)"},
            FF_ESR = {"rgb(16.4 112.6 16)", "rgb(16.4 112.6 16)"})
    public void rgbDecimals() throws Exception {
        color("rgb(16.4 112.6 16)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"rgba(16 112 16 / 0.5)", "rgba(16 112 16 / 0.5)"},
            EDGE = {"rgba(16 112 16 / 0.5)", "rgba(16 112 16 / 0.5)"},
            FF = {"rgba(16 112 16 / 0.5)", "rgba(16 112 16 / 0.5)"},
            FF_ESR = {"rgba(16 112 16 / 0.5)", "rgba(16 112 16 / 0.5)"})
    public void rgbaModernAlpha() throws Exception {
        color("rgba(16 112 16 / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"rgb(16 112 16)", "rgb(16 112 16)"},
            EDGE = {"rgb(16 112 16)", "rgb(16 112 16)"},
            FF = {"rgb(16 112 16)", "rgb(16 112 16)"},
            FF_ESR = {"rgb(16 112 16)", "rgb(16 112 16)"})
    public void rgbUpperCase() throws Exception {
        color("RGB(16 112 16)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void rgbTooFewArguments() throws Exception {
        color("rgb(16 112)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    public void hex6() throws Exception {
        color("#107010");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(170, 187, 204)", "rgb(170, 187, 204)"})
    public void hex3() throws Exception {
        color("#ABC");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"rgba(16, 112, 16, 0.502)", "rgba(16, 112, 16, 0.502)"},
            EDGE = {"rgba(16, 112, 16, 0.502)", "rgba(16, 112, 16, 0.502)"},
            FF = {"rgba(16, 112, 16, 0.502)", "rgba(16, 112, 16, 0.502)"},
            FF_ESR = {"rgba(16, 112, 16, 0.502)", "rgba(16, 112, 16, 0.502)"})
    public void hex8() throws Exception {
        color("#10701080");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(170, 187, 204, 0.533)", "rgba(170, 187, 204, 0.533)"})
    public void hex4() throws Exception {
        color("#abc8");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 0)"})
    public void hexInvalid() throws Exception {
        color("#12345");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"green", "rgb(0, 128, 0)"})
    public void named() throws Exception {
        color("green");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"green", "rgb(0, 128, 0)"})
    @HtmlUnitNYI(CHROME = {"GREEN", "rgb(0, 128, 0)"},
            EDGE = {"GREEN", "rgb(0, 128, 0)"},
            FF = {"GREEN", "rgb(0, 128, 0)"},
            FF_ESR = {"GREEN", "rgb(0, 128, 0)"})
    public void namedUpperCase() throws Exception {
        color("GREEN");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"transparent", "rgba(0, 0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"transparent",
                           "transparent"},
            EDGE = {"transparent", "transparent"},
            FF = {"transparent", "transparent"},
            FF_ESR = {"transparent", "transparent"})
    public void transparent() throws Exception {
        color("transparent");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"currentcolor", "rgb(0, 0, 0)"})
    @HtmlUnitNYI(CHROME = {"currentColor", "currentcolor"},
            EDGE = {"currentColor", "currentcolor"},
            FF = {"currentColor", "currentcolor"},
            FF_ESR = {"currentColor", "currentcolor"})
    public void currentColor() throws Exception {
        color("currentColor");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(16, 112, 16)", "rgb(16, 112, 16)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25)", "hsl(120 75 25)"},
            EDGE = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF = {"hsl(120 75 25)", "hsl(120 75 25)"},
            FF_ESR = {"hsl(120 75 25)", "hsl(120 75 25)"})
    public void hslNumbersStyleAttribute() throws Exception {
        colorStyleAttribute("hsl(120 75 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(16, 112, 16, 0.5)", "rgba(16, 112, 16, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hsl(120 75 25 / 0.5)", "hsl(120 75 25 / 0.5)"},
            EDGE = {"hsl(120 75 25 / 0.5)", "hsl(120 75 25 / 0.5)"},
            FF = {"hsl(120 75 25 / 0.5)", "hsl(120 75 25 / 0.5)"},
            FF_ESR = {"hsl(120 75 25 / 0.5)", "hsl(120 75 25 / 0.5)"})
    public void hslNumbersAlphaStyleAttribute() throws Exception {
        colorStyleAttribute("hsl(120 75 25 / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(51, 153, 51)", "rgb(51, 153, 51)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20 40)", "hwb(120 20 40)"},
            EDGE = {"hwb(120 20 40)", "hwb(120 20 40)"},
            FF = {"hwb(120 20 40)", "hwb(120 20 40)"},
            FF_ESR = {"hwb(120 20 40)", "hwb(120 20 40)"})
    public void hwbNumbersStyleAttribute() throws Exception {
        colorStyleAttribute("hwb(120 20 40)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgba(51, 153, 51, 0.5)", "rgba(51, 153, 51, 0.5)"})
    @HtmlUnitNYI(CHROME = {"hwb(120 20 40 / 0.5)", "hwb(120 20 40 / 0.5)"},
            EDGE = {"hwb(120 20 40 / 0.5)", "hwb(120 20 40 / 0.5)"},
            FF = {"hwb(120 20 40 / 0.5)", "hwb(120 20 40 / 0.5)"},
            FF_ESR = {"hwb(120 20 40 / 0.5)", "hwb(120 20 40 / 0.5)"})
    public void hwbNumbersAlphaStyleAttribute() throws Exception {
        colorStyleAttribute("hwb(120 20 40 / 0.5)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("rgb(16, 112, 16)")
    @HtmlUnitNYI(CHROME = "hsl(120 75 25)",
            EDGE = "hsl(120 75 25)",
            FF = "hsl(120 75 25)",
            FF_ESR = "hsl(120 75 25)")
    public void hslNumbersSetStyle() throws Exception {
        colorSetStyle("hsl(120 75 25)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("rgb(51, 153, 51)")
    @HtmlUnitNYI(CHROME = "hwb(120 20 40)",
            EDGE = "hwb(120 20 40)",
            FF = "hwb(120 20 40)",
            FF_ESR = "hwb(120 20 40)")
    public void hwbNumbersSetStyle() throws Exception {
        colorSetStyle("hwb(120 20 40)");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    @HtmlUnitNYI(CHROME = "hsl(120, 75, 25)",
            EDGE = "hsl(120, 75, 25)",
            FF = "hsl(120, 75, 25)",
            FF_ESR = "hsl(120, 75, 25)")
    public void hslLegacyNumbersSetStyle() throws Exception {
        colorSetStyle("hsl(120, 75, 25)");
    }

    private void color(final String color) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { color: " + color + "; }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    log(document.styleSheets[0].cssRules[0].style.color);\n"
            + "    log(window.getComputedStyle(document.getElementById('d')).color);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<div id='d'>HtmlUnit</div>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    private void colorStyleAttribute(final String color) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('d');\n"
            + "    log(div.style.color);\n"
            + "    log(window.getComputedStyle(div).color);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<div id='d' style='color: " + color + "'>HtmlUnit</div>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    private void colorSetStyle(final String color) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('d');\n"
            + "    div.style.color = '" + color + "';\n"
            + "    log(div.style.color);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<div id='d'>HtmlUnit</div>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }
}
