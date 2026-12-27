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
 * Tests for the CSS shorthand properties.
 *
 * @author Ronald Brill
 */
public class CSSShorthandTest extends WebDriverTestCase {

    /**
     * A shorthand sets all the longhands.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px solid red", "none", "17", "border: 1px solid red;"})
    public void longhandsFromBorder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.border = '1px solid red';\n"
            + "  log(s.borderTopWidth + ' ' + s.borderLeftStyle + ' ' + s.borderBottomColor);\n"
            + "  log(s.borderImageSource);\n"
            + "  log(s.length);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The items of the declaration are the longhands.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"margin-top: 1px", "margin-right: 2px", "margin-bottom: 1px", "margin-left: 2px"})
    public void longhandsFromMargin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: 1px 2px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  for (var i = 0; i < s.length; i++) {\n"
            + "    log(s[i] + ': ' + s.getPropertyValue(s.item(i)));\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The value of the shorthand is constructed from the longhands.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "1px 2px", "1px 2px", "margin: 1px 2px;"})
    public void shorthandFromLonghands() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.marginTop = '1px';\n"
            + "  s.marginRight = '2px';\n"
            + "  s.marginBottom = '1px';\n"
            + "  log(s.margin);\n"
            + "  s.marginLeft = '2px';\n"
            + "  log(s.margin);\n"
            + "  log(s.getPropertyValue('margin'));\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no value for the shorthand if the sides are different.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "2px solid red", "2px 1px 1px", "solid", "red"})
    public void shorthandNotRepresentable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border: 1px solid red'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.borderTopWidth = '2px';\n"
            + "  log(s.border);\n"
            + "  log(s.borderTop);\n"
            + "  log(s.borderWidth);\n"
            + "  log(s.borderStyle);\n"
            + "  log(s.borderColor);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Four equal sides are not the same as border, because of the border-image.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "border-width: 1px; border-style: solid; border-color: red;"})
    public void borderSides() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.borderTop = '1px solid red';\n"
            + "  s.borderRight = '1px solid red';\n"
            + "  s.borderBottom = '1px solid red';\n"
            + "  s.borderLeft = '1px solid red';\n"
            + "  log(s.border);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The border shorthand resets also the border-image.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"none", "border: 1px solid red;"})
    public void borderResetsImage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border-image: url(a.png) 30; border: 1px solid red'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.borderImageSource);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Omitted values are reset to the initial value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"medium", "dashed", "currentcolor", "dashed"})
    public void omittedValuesAreReset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border-top: 1px solid red; border-top: dashed'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.borderTopWidth);\n"
            + "  log(s.borderTopStyle);\n"
            + "  log(s.borderTopColor);\n"
            + "  log(s.borderTop);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The later longhand overwrites a part of the shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2px 1px 1px", "2px", "margin: 2px 1px 1px; color: red;"})
    public void longhandAfterShorthand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: 1px; color: red; margin-top: 2px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.margin);\n"
            + "  log(s.marginTop);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The later shorthand overwrites the longhand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px", "1px", "color: red; margin: 1px;"})
    public void shorthandAfterLonghand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin-top: 2px; color: red; margin: 1px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.margin);\n"
            + "  log(s.marginTop);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Setting a longhand does not change the position.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"margin: 2px 1px 1px; color: red;", "margin: 2px 1px 1px; color: red;"})
    public void setLonghandKeepsPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: 1px; color: red'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.marginTop = '2px';\n"
            + "  log(s.cssText);\n"
            + "  log(document.getElementById('d').getAttribute('style'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Setting a shorthand does not change the position.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("margin: 2px; color: red;")
    public void setShorthandKeepsPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: 1px; color: red'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.margin = '2px';\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The priority is valid for all the longhands.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2px", "important", "important", "margin: 2px !important;"})
    public void importantShorthand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: 2px !important'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.margin);\n"
            + "  log(s.getPropertyPriority('margin'));\n"
            + "  log(s.getPropertyPriority('margin-left'));\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A shorthand does not overwrite an important longhand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "2px", "1px", "", "important"})
    public void importantLonghand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin-top: 2px !important; margin: 1px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.margin);\n"
            + "  log(s.marginTop);\n"
            + "  log(s.marginLeft);\n"
            + "  log(s.getPropertyPriority('margin'));\n"
            + "  log(s.getPropertyPriority('margin-top'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The CSSOM ignores the old priority.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("margin: 1px;")
    public void importantLonghandSetShorthand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin-top: 2px !important'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.margin = '1px';\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Setting a shorthand with a priority.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"padding: 1px 2px !important;", "important"})
    public void setPropertyImportant() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.setProperty('padding', '1px 2px', 'important');\n"
            + "  log(s.cssText);\n"
            + "  log(s.getPropertyPriority('padding-left'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Removing the shorthand removes all the longhands.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"color: blue;", "1"})
    public void removeShorthand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border: 1px solid red; color: blue'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.removeProperty('border');\n"
            + "  log(s.cssText);\n"
            + "  log(s.length);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Removing a longhand keeps the others.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px", "", "margin-right: 1px; margin-bottom: 1px; margin-left: 1px; color: blue;"})
    public void removeLonghand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: 1px; color: blue'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.removeProperty('margin-top'));\n"
            + "  log(s.margin);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * An empty value removes all the longhands.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"color: blue;", ""})
    public void setShorthandEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border: 1px solid red; color: blue'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.border = '';\n"
            + "  log(s.cssText);\n"
            + "  log(s.borderTopWidth);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Invalid values are ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px solid red", "", "", "border: 1px solid red"})
    public void setShorthandInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border: 1px solid red'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.border = '1px foo red';\n"
            + "  log(s.border);\n"
            + "  s.margin = '1px 2px 3px 4px 5px';\n"
            + "  log(s.margin);\n"
            + "  s.margin = '1';\n"
            + "  log(s.margin);\n"
            + "  log(document.getElementById('d').getAttribute('style'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Invalid declarations are ignored.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px solid red", "", "border: 1px solid red;"})
    public void parseShorthandInvalid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border: 1px solid red; border: 1px foo; margin: 1px bar'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.border);\n"
            + "  log(s.margin);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The CSS-wide keywords are valid for all the longhands.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inherit", "inherit", "inherit", "border: inherit;", ""})
    public void cssWideKeyword() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border: inherit'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.border);\n"
            + "  log(s.borderTop);\n"
            + "  log(s.borderTopWidth);\n"
            + "  log(s.cssText);\n"
            + "  s.borderTopWidth = '1px';\n"
            + "  log(s.border);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The CSS-wide keywords can not be combined.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    public void cssWideKeywordCombined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.margin = 'inherit 1px';\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The longhands of a shorthand using a variable are unknown.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px solid var(--c)", "", "", "17", "border: 1px solid var(--c);"})
    public void cssVariable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='border: 1px solid var(--c)'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.border);\n"
            + "  log(s.borderTop);\n"
            + "  log(s.borderTopWidth);\n"
            + "  log(s.length);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A longhand overwrites a part of a shorthand using a variable.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "1px", ""})
    public void cssVariableOverwritten() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: var(--m)'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.marginTop = '1px';\n"
            + "  log(s.margin);\n"
            + "  log(s.marginTop);\n"
            + "  log(s.marginLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The shorthand all.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"initial", "initial", "1px"})
    public void all() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='color: red; all: initial; width: 1px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.color);\n"
            + "  log(s.height);\n"
            + "  log(s.width);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The order of the flow relative and the physical properties is important.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"margin-inline-start: 1px; margin: 2px;", "margin: 2px; margin-inline-start: 5px;"})
    public void logicalOverwritesPhysical() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin-inline-start: 1px; margin: 2px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.cssText);\n"
            + "  s.marginInlineStart = '5px';\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The css text is normalized, the attribute not.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"margin: 0px; padding: 1px 2px;", "MARGIN:0;padding:1PX 2px 1px",
             "margin: 0px; padding: 1px 2px; color: red;"})
    public void cssTextFromAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='MARGIN:0;padding:1PX 2px 1px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.cssText);\n"
            + "  log(document.getElementById('d').getAttribute('style'));\n"
            + "  s.color = 'red';\n"
            + "  log(document.getElementById('d').getAttribute('style'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The attribute contains the normalized text.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"margin: 1px; color: red;", "", ""})
    public void setCssText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.cssText = 'MARGIN:1px;color:Red';\n"
            + "  log(document.getElementById('d').getAttribute('style'));\n"
            + "  s.cssText = 'abc';\n"
            + "  log(document.getElementById('d').getAttribute('style'));\n"
            + "  s.cssText = '';\n"
            + "  log(document.getElementById('d').getAttribute('style'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * White space in front of the first declaration.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"color: rgb(255, 255, 255); margin: 1px;", "display: none;", "color: rgb(1, 2, 3);", "color: blue;"})
    public void leadingWhitespace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  p { color: red }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d' style=' color: #fff; margin: 1px'></div><div id='e' style='   display: none'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  log(s.cssText);\n"
            + "  log(document.getElementById('e').style.cssText);\n"
            + "  s.cssText = '  color: rgb(1, 2, 3)';\n"
            + "  log(s.cssText);\n"
            + "  var r = document.styleSheets[0].cssRules[0].style;\n"
            + "  r.cssText = '  color: blue';\n"
            + "  log(r.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Reading the values after many changes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"margin-right: 1px; margin-bottom: 1px; margin-left: 2px; "
                + "color: rgb(255, 255, 255); width: 10px; padding: 3px;",
             "7px ", "width: 7px; height: 1px;"})
    public void setAndRead() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: 1px; color: #fff'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.width = '10px';\n"
            + "  s.marginLeft = '2px';\n"
            + "  s.padding = '3px';\n"
            + "  s.display = 'none';\n"
            + "  s.display = '';\n"
            + "  s.removeProperty('margin-top');\n"
            + "  log(s.cssText);\n"
            + "  document.getElementById('d').setAttribute('style', 'width: 7px');\n"
            + "  log(s.width + ' ' + s.margin);\n"
            + "  s.height = '1px';\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Aliases are other names for the same property.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3px", "3px", "1px", "2px", "break-word",
             "border-radius: 3px; gap: 1px 2px; overflow-wrap: break-word;"})
    public void aliases() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.webkitBorderRadius = '3px';\n"
            + "  log(s.borderRadius);\n"
            + "  log(s.borderTopLeftRadius);\n"
            + "  s.gridGap = '1px 2px';\n"
            + "  log(s.rowGap);\n"
            + "  log(s.columnGap);\n"
            + "  s.wordWrap = 'break-word';\n"
            + "  log(s.overflowWrap);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The style of a rule.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"5", "margin-right", "2px 1px 1px", "2px", "margin: 2px 1px 1px; color: red;"})
    public void ruleLonghands() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  p { margin: 1px; margin-top: 2px; color: red; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.styleSheets[0].cssRules[0].style;\n"
            + "  log(s.length);\n"
            + "  log(s.item(0));\n"
            + "  log(s.margin);\n"
            + "  log(s.marginTop);\n"
            + "  log(s.cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Changes the longhand of a rule.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px 1px", "margin: 4px 1px 1px;", "4px 1px"})
    public void ruleSetLonghand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  p { margin: 1px; }\n"
            + "  p { color: red; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<p id='d'>1</p>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.styleSheets[0].cssRules[0].style;\n"
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.marginTop + ' ' + c.marginLeft);\n"
            + "  s.marginTop = '4px';\n"
            + "  log(s.cssText);\n"
            + "  c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.marginTop + ' ' + c.marginLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Removes the longhand of a rule.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"padding-right: 1px !important; padding-bottom: 1px !important; padding-left: 1px !important;",
             "0px 1px"})
    public void ruleRemoveLonghand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  p { padding: 1px !important; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<p id='d'>1</p>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.styleSheets[0].cssRules[0].style;\n"
            + "  s.removeProperty('padding-top');\n"
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(s.cssText);\n"
            + "  log(c.paddingTop + ' ' + c.paddingLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Changes the shorthand of a rule.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "2px dashed blue", "2px"})
    public void ruleSetShorthand() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  p { border: 1px solid red; border-top-width: 7px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<p id='d'>1</p>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.styleSheets[0].cssRules[0].style;\n"
            + "  log(s.border);\n"
            + "  s.border = '2px dashed blue';\n"
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(s.border);\n"
            + "  log(c.borderTopWidth);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The css text of the rule is normalized.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"p { margin: 0px 1px; color: red; font: 12px / 2 serif; }", "p { }"})
    public void ruleCssText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  p { margin: 0 1px 0 1px; COLOR: Red;font:12px/2 serif }\n"
            + "  p { }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var rules = document.styleSheets[0].cssRules;\n"
            + "  log(rules[0].cssText);\n"
            + "  log(rules[1].cssText);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The last declaration wins.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2px 3px", "rgb(0, 0, 255)", "solid"})
    public void computedOrder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { border: 1px solid red; border-width: 2px 3px; border-color: blue; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.borderTopWidth + ' ' + c.borderLeftWidth);\n"
            + "  log(c.borderTopColor);\n"
            + "  log(c.borderTopStyle);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The last declaration wins.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px 1px", "rgb(255, 0, 0)"})
    public void computedOrder2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { border-top-width: 9px; border-color: blue; border: 1px solid red; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.borderTopWidth + ' ' + c.borderLeftWidth);\n"
            + "  log(c.borderTopColor);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The specificity is more important than the order.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("9px 1px")
    public void computedSpecificity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { margin-top: 9px; }\n"
            + "  div { margin: 1px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.marginTop + ' ' + c.marginLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The priority is more important than the specificity.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1px 2px")
    public void computedImportant() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  div { padding: 1px 2px !important; }\n"
            + "  #d { padding-top: 9px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d' style='padding-left: 7px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.paddingTop + ' ' + c.paddingLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The specificity is also used for important declarations.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1px 1px")
    public void computedImportantSpecificity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { padding: 1px !important; }\n"
            + "  div { padding-top: 9px !important; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.paddingTop + ' ' + c.paddingLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The style attribute overwrites the shorthand of the rule.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1px 7px")
    public void computedInline() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { margin: 1px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin-left: 7px'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.marginTop + ' ' + c.marginLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The width of a border without a style is zero.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0px", "7px", "0px"})
    public void computedBorderWithoutStyle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { border-width: 7px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.borderTopWidth);\n"
            + "  document.getElementById('d').style.borderTopStyle = 'solid';\n"
            + "  log(c.borderTopWidth);\n"
            + "  log(c.borderLeftWidth);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The keywords are converted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px", "3px", "5px"})
    public void computedBorderWidthKeywords() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { border: solid; border-top-width: thin; border-left-width: thick; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.borderTopWidth);\n"
            + "  log(c.borderRightWidth);\n"
            + "  log(c.borderLeftWidth);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The default color of a border is the current color.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 255)", "1px solid rgb(0, 0, 255)"})
    public void computedBorderCurrentColor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { color: blue; border: 1px solid; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.borderTopColor);\n"
            + "  log(c.borderTop);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The computed value of a shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px solid rgb(255, 0, 0)", "1px solid rgb(255, 0, 0)", "1px", "rgb(255, 0, 0)"})
    public void computedBorder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { border: 1px solid red; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.border);\n"
            + "  log(c.borderLeft);\n"
            + "  log(c.borderWidth);\n"
            + "  log(c.borderColor);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The computed value of the margin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px 32px", "1px 32px"})
    public void computedMargin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { margin: 1px 2em; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.margin);\n"
            + "  log(c.getPropertyValue('margin'));\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The font shorthand sets all the longhands.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"italic", "700", "40px", "60px", "serif", "italic 700 40px / 60px serif"})
    public void computedFont() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  body { font: italic bold 20px/1.5 serif; }\n"
            + "  #d { font-size: 2em; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.fontStyle);\n"
            + "  log(c.fontWeight);\n"
            + "  log(c.fontSize);\n"
            + "  log(c.lineHeight);\n"
            + "  log(c.fontFamily);\n"
            + "  log(c.font);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The longhands of list-style are inherited.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"square", "inside", "none"})
    public void computedListStyle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  body { list-style: square inside; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.listStyleType);\n"
            + "  log(c.listStylePosition);\n"
            + "  log(c.listStyleImage);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The overflow shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"hidden", "auto", "hidden auto"})
    public void computedOverflow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { overflow: hidden auto; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.overflowX);\n"
            + "  log(c.overflowY);\n"
            + "  log(c.overflow);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The flex shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1", "0%", "2 1 0%"})
    public void computedFlex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { flex: 2; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.flexGrow);\n"
            + "  log(c.flexShrink);\n"
            + "  log(c.flexBasis);\n"
            + "  log(c.flex);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The white-space property is a shorthand also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pre", "preserve", "nowrap"})
    public void computedWhiteSpace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  body { white-space: pre; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.whiteSpace);\n"
            + "  log(c.whiteSpaceCollapse);\n"
            + "  log(c.textWrapMode);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The CSS-wide keywords for a shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2px dotted rgb(0, 0, 255)", "0px none"})
    public void computedInherit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  body { border: 2px dotted blue; }\n"
            + "  #d { border: inherit; border-left: unset; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.borderTopWidth + ' ' + c.borderTopStyle + ' ' + c.borderTopColor);\n"
            + "  log(c.borderLeftWidth + ' ' + c.borderLeftStyle);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The initial value of the border width is medium.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3px solid rgb(0, 0, 0)")
    public void computedInitial() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { border: 1px solid red; }\n"
            + "  #d { border: initial; border-style: solid; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.border);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The all shorthand resets everything.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "none", "inline", "7px"})
    public void computedAll() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { color: red; border: 1px solid blue; }\n"
            + "  #d { all: unset; }\n"
            + "  #d { width: 7px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.color);\n"
            + "  log(c.borderTopStyle);\n"
            + "  log(c.display);\n"
            + "  log(c.width);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The variables are replaced before splitting the shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3px", "solid", "rgb(0, 0, 255)", "3px 5px", "0px"})
    public void computedCssVariable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  body { --w: 3px; --side: var(--w) solid; }\n"
            + "  #d { border: var(--side) var(--unknown, blue); margin: var(--w) 5px; padding: var(--unknown); }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.borderTopWidth);\n"
            + "  log(c.borderTopStyle);\n"
            + "  log(c.borderTopColor);\n"
            + "  log(c.marginTop + ' ' + c.marginLeft);\n"
            + "  log(c.paddingTop);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Cycles are invalid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0px", "2px"})
    public void computedCssVariableCycle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { --a: var(--b); --b: var(--a); margin: 1px; margin: var(--a); padding: var(--a, 2px); }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.marginTop);\n"
            + "  log(c.paddingTop);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The flow relative properties.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px 3px 1px 2px", "2px", "4px 4px 0px"})
    public void computedLogical() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { margin: 1px; margin-inline: 2px 3px; padding-block: 4px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.marginTop + ' ' + c.marginRight + ' ' + c.marginBottom + ' ' + c.marginLeft);\n"
            + "  log(c.marginInlineStart);\n"
            + "  log(c.paddingTop + ' ' + c.paddingBottom + ' ' + c.paddingLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The flow relative properties for right to left.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2px 3px", "2px"})
    public void computedLogicalRtl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { direction: rtl; margin-inline: 2px 3px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.marginRight + ' ' + c.marginLeft);\n"
            + "  log(c.marginInlineStart);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The order of the flow relative and the physical properties.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3px", "2px"})
    public void computedLogicalOrder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { margin-inline-start: 2px; margin-left: 3px; padding-left: 3px; padding-inline-start: 2px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(c.marginLeft);\n"
            + "  log(c.paddingLeft);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The border and the padding are part of the offset size.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"118", "112"})
    public void offsetWidth() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { width: 100px; border: 1px solid red; border-left-width: 5px; }\n"
            + "  #d { padding: 1px 2px; padding-right: 10px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(document.getElementById('d').offsetWidth);\n"
            + "  log(document.getElementById('d').clientWidth);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A border without a style has no size.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("100")
    public void offsetWidthNoBorderStyle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #d { width: 100px; border-width: 5px; }\n"
            + "</style>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(document.getElementById('d').offsetWidth);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A number is a valid length in quirks mode.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"BackCompat", "5px", "", "5px", "7px"})
    public void quirksMode() throws Exception {
        final String html = "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d' style='margin: 5; border: 1 solid red'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  var c = getComputedStyle(document.getElementById('d'));\n"
            + "  log(document.compatMode);\n"
            + "  log(s.margin);\n"
            + "  log(s.border);\n"
            + "  log(c.marginTop);\n"
            + "  s.padding = '7';\n"
            + "  log(s.padding);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code border} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px solid red", "solid", "0px", "", "1px solid"})
    public void valueBorder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.border = 'red solid 1px';\n"
            + "  log(s.border);\n"
            + "  s.border = '';\n"
            + "  s.border = 'solid';\n"
            + "  log(s.border);\n"
            + "  s.border = '';\n"
            + "  s.border = '0';\n"
            + "  log(s.border);\n"
            + "  s.border = '';\n"
            + "  s.border = '1px 2px';\n"
            + "  log(s.border);\n"
            + "  s.border = '';\n"
            + "  s.border = '1px solid currentcolor';\n"
            + "  log(s.border);\n"
            + "  s.border = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code border-radius} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px 2px", "1px / 2px", "1px 2px / 3px 4px"})
    public void valueBorderRadius() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.borderRadius = '1px 2px 1px 2px';\n"
            + "  log(s.borderRadius);\n"
            + "  s.borderRadius = '';\n"
            + "  s.borderRadius = '1px / 2px';\n"
            + "  log(s.borderRadius);\n"
            + "  s.borderRadius = '';\n"
            + "  s.borderRadius = '1px 2px / 3px 4px';\n"
            + "  log(s.borderRadius);\n"
            + "  s.borderRadius = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code border-image} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"none", "url(\"a.png\")", "none", ""})
    public void valueBorderImage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.borderImage = 'none';\n"
            + "  log(s.borderImage);\n"
            + "  s.borderImage = '';\n"
            + "  s.borderImage = 'url(a.png)';\n"
            + "  log(s.borderImage);\n"
            + "  s.borderImage = '';\n"
            + "  s.borderImage = 'stretch';\n"
            + "  log(s.borderImage);\n"
            + "  s.borderImage = '';\n"
            + "  s.borderImage = 'foo';\n"
            + "  log(s.borderImage);\n"
            + "  s.borderImage = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code inset} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0px auto", "1px 2px 3px"})
    public void valueInset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.inset = '0 auto';\n"
            + "  log(s.inset);\n"
            + "  s.inset = '';\n"
            + "  s.inset = '1px 2px 3px 2px';\n"
            + "  log(s.inset);\n"
            + "  s.inset = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code margin-inline} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0px auto", "auto", ""})
    public void valueMarginInline() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.marginInline = '0 auto';\n"
            + "  log(s.marginInline);\n"
            + "  s.marginInline = '';\n"
            + "  s.marginInline = 'auto';\n"
            + "  log(s.marginInline);\n"
            + "  s.marginInline = '';\n"
            + "  s.marginInline = '1px 2px 3px';\n"
            + "  log(s.marginInline);\n"
            + "  s.marginInline = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code outline} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"1px solid red", "thick double", "auto", ""},
            FF = {"red solid 1px", "double thick", "auto", ""},
            FF_ESR = {"red solid 1px", "double thick", "auto", ""})
    @HtmlUnitNYI(CHROME = {"red solid 1px", "double thick", "auto", ""},
            EDGE = {"red solid 1px", "double thick", "auto", ""})
    public void valueOutline() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.outline = '1px solid red';\n"
            + "  log(s.outline);\n"
            + "  s.outline = '';\n"
            + "  s.outline = 'thick double';\n"
            + "  log(s.outline);\n"
            + "  s.outline = '';\n"
            + "  s.outline = 'auto';\n"
            + "  log(s.outline);\n"
            + "  s.outline = '';\n"
            + "  s.outline = 'invert';\n"
            + "  log(s.outline);\n"
            + "  s.outline = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code list-style} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"square", "inside url(\"a.png\") square", "inside none", ""})
    public void valueListStyle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.listStyle = 'square';\n"
            + "  log(s.listStyle);\n"
            + "  s.listStyle = '';\n"
            + "  s.listStyle = 'inside url(a.png) square';\n"
            + "  log(s.listStyle);\n"
            + "  s.listStyle = '';\n"
            + "  s.listStyle = 'none inside';\n"
            + "  log(s.listStyle);\n"
            + "  s.listStyle = '';\n"
            + "  s.listStyle = 'none none none';\n"
            + "  log(s.listStyle);\n"
            + "  s.listStyle = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code flex} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 1 0%", "0 0 auto", "1 1 auto", "2 2 0%", "1 1 30px", "1 0 10%", ""})
    public void valueFlex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.flex = '1';\n"
            + "  log(s.flex);\n"
            + "  s.flex = '';\n"
            + "  s.flex = 'none';\n"
            + "  log(s.flex);\n"
            + "  s.flex = '';\n"
            + "  s.flex = 'auto';\n"
            + "  log(s.flex);\n"
            + "  s.flex = '';\n"
            + "  s.flex = '2 2';\n"
            + "  log(s.flex);\n"
            + "  s.flex = '';\n"
            + "  s.flex = '30px';\n"
            + "  log(s.flex);\n"
            + "  s.flex = '';\n"
            + "  s.flex = '1 0 10%';\n"
            + "  log(s.flex);\n"
            + "  s.flex = '';\n"
            + "  s.flex = '1 2 3';\n"
            + "  log(s.flex);\n"
            + "  s.flex = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code flex-flow} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"column wrap", "row", ""})
    public void valueFlexFlow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.flexFlow = 'wrap column';\n"
            + "  log(s.flexFlow);\n"
            + "  s.flexFlow = '';\n"
            + "  s.flexFlow = 'row nowrap';\n"
            + "  log(s.flexFlow);\n"
            + "  s.flexFlow = '';\n"
            + "  s.flexFlow = 'row row';\n"
            + "  log(s.flexFlow);\n"
            + "  s.flexFlow = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code gap} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1px 2px", "normal", "2em"})
    public void valueGap() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.gap = '1px 2px';\n"
            + "  log(s.gap);\n"
            + "  s.gap = '';\n"
            + "  s.gap = 'normal';\n"
            + "  log(s.gap);\n"
            + "  s.gap = '';\n"
            + "  s.gap = '2em 2em';\n"
            + "  log(s.gap);\n"
            + "  s.gap = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code overflow} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"hidden", "hidden auto", "scroll"})
    public void valueOverflow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.overflow = 'hidden';\n"
            + "  log(s.overflow);\n"
            + "  s.overflow = '';\n"
            + "  s.overflow = 'hidden auto';\n"
            + "  log(s.overflow);\n"
            + "  s.overflow = '';\n"
            + "  s.overflow = 'scroll scroll';\n"
            + "  log(s.overflow);\n"
            + "  s.overflow = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code columns} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"100px 2", "2", "auto", ""})
    public void valueColumns() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.columns = '2 100px';\n"
            + "  log(s.columns);\n"
            + "  s.columns = '';\n"
            + "  s.columns = 'auto 2';\n"
            + "  log(s.columns);\n"
            + "  s.columns = '';\n"
            + "  s.columns = 'auto';\n"
            + "  log(s.columns);\n"
            + "  s.columns = '';\n"
            + "  s.columns = '2 3';\n"
            + "  log(s.columns);\n"
            + "  s.columns = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code place-content} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"center", "start end", "baseline start", ""})
    public void valuePlaceContent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.placeContent = 'center';\n"
            + "  log(s.placeContent);\n"
            + "  s.placeContent = '';\n"
            + "  s.placeContent = 'start end';\n"
            + "  log(s.placeContent);\n"
            + "  s.placeContent = '';\n"
            + "  s.placeContent = 'baseline';\n"
            + "  log(s.placeContent);\n"
            + "  s.placeContent = '';\n"
            + "  s.placeContent = 'left';\n"
            + "  log(s.placeContent);\n"
            + "  s.placeContent = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code place-items} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"stretch legacy", "center left", ""})
    public void valuePlaceItems() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.placeItems = 'stretch legacy';\n"
            + "  log(s.placeItems);\n"
            + "  s.placeItems = '';\n"
            + "  s.placeItems = 'center left';\n"
            + "  log(s.placeItems);\n"
            + "  s.placeItems = '';\n"
            + "  s.placeItems = 'auto';\n"
            + "  log(s.placeItems);\n"
            + "  s.placeItems = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code text-decoration} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"underline", "underline dotted red", "overline line-through 2px", ""})
    public void valueTextDecoration() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.textDecoration = 'underline';\n"
            + "  log(s.textDecoration);\n"
            + "  s.textDecoration = '';\n"
            + "  s.textDecoration = 'red dotted underline';\n"
            + "  log(s.textDecoration);\n"
            + "  s.textDecoration = '';\n"
            + "  s.textDecoration = 'overline line-through 2px';\n"
            + "  log(s.textDecoration);\n"
            + "  s.textDecoration = '';\n"
            + "  s.textDecoration = 'foo';\n"
            + "  log(s.textDecoration);\n"
            + "  s.textDecoration = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code text-wrap} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"nowrap balance", "wrap"})
    public void valueTextWrap() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.textWrap = 'nowrap balance';\n"
            + "  log(s.textWrap);\n"
            + "  s.textWrap = '';\n"
            + "  s.textWrap = 'wrap auto';\n"
            + "  log(s.textWrap);\n"
            + "  s.textWrap = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code white-space} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pre", "normal", "break-spaces"})
    public void valueWhiteSpace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.whiteSpace = 'preserve nowrap';\n"
            + "  log(s.whiteSpace);\n"
            + "  s.whiteSpace = '';\n"
            + "  s.whiteSpace = 'collapse wrap';\n"
            + "  log(s.whiteSpace);\n"
            + "  s.whiteSpace = '';\n"
            + "  s.whiteSpace = 'break-spaces';\n"
            + "  log(s.whiteSpace);\n"
            + "  s.whiteSpace = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code transition} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"all", "opacity 1s ease-in 2s", "opacity 1s, width 2s linear", ""})
    public void valueTransition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.transition = 'all 0s ease 0s';\n"
            + "  log(s.transition);\n"
            + "  s.transition = '';\n"
            + "  s.transition = 'ease-in 1s opacity 2s';\n"
            + "  log(s.transition);\n"
            + "  s.transition = '';\n"
            + "  s.transition = 'opacity 1s, width 2s linear';\n"
            + "  log(s.transition);\n"
            + "  s.transition = '';\n"
            + "  s.transition = 'none, width 1s';\n"
            + "  log(s.transition);\n"
            + "  s.transition = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code animation-range} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"entry", "10% 20%", "normal"},
            FF_ESR = {"entry 0% entry 100%", "10% 20%", "normal"})
    public void valueAnimationRange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.animationRange = 'entry 0% entry 100%';\n"
            + "  log(s.animationRange);\n"
            + "  s.animationRange = '';\n"
            + "  s.animationRange = '10% 20%';\n"
            + "  log(s.animationRange);\n"
            + "  s.animationRange = '';\n"
            + "  s.animationRange = 'normal';\n"
            + "  log(s.animationRange);\n"
            + "  s.animationRange = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code background} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"red", "url(\"a.png\") no-repeat", "url(\"a.png\") 10px 20px rgb(255, 255, 255)",
             "url(\"a.png\") center center / cover", "url(\"a.png\"), url(\"b.png\") red", ""})
    public void valueBackground() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.background = 'red';\n"
            + "  log(s.background);\n"
            + "  s.background = '';\n"
            + "  s.background = 'url(a.png) no-repeat';\n"
            + "  log(s.background);\n"
            + "  s.background = '';\n"
            + "  s.background = '#FFF url( \"a.png\" ) 10px 20px';\n"
            + "  log(s.background);\n"
            + "  s.background = '';\n"
            + "  s.background = 'url(a.png) center / cover';\n"
            + "  log(s.background);\n"
            + "  s.background = '';\n"
            + "  s.background = 'url(a.png), url(b.png) red';\n"
            + "  log(s.background);\n"
            + "  s.background = '';\n"
            + "  s.background = 'red, blue';\n"
            + "  log(s.background);\n"
            + "  s.background = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code background-position} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"left center", "right bottom", "right 10px bottom 20px", "10px 20px, center top", ""})
    public void valueBackgroundPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.backgroundPosition = 'left';\n"
            + "  log(s.backgroundPosition);\n"
            + "  s.backgroundPosition = '';\n"
            + "  s.backgroundPosition = 'bottom right';\n"
            + "  log(s.backgroundPosition);\n"
            + "  s.backgroundPosition = '';\n"
            + "  s.backgroundPosition = 'right 10px bottom 20px';\n"
            + "  log(s.backgroundPosition);\n"
            + "  s.backgroundPosition = '';\n"
            + "  s.backgroundPosition = '10px 20px, top';\n"
            + "  log(s.backgroundPosition);\n"
            + "  s.backgroundPosition = '';\n"
            + "  s.backgroundPosition = 'top 10px';\n"
            + "  log(s.backgroundPosition);\n"
            + "  s.backgroundPosition = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code font} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"12px serif", "italic bold 12px / 2 Georgia, serif", "small-caps 1em a", "", "", "caption"})
    public void valueFont() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.font = '12px serif';\n"
            + "  log(s.font);\n"
            + "  s.font = '';\n"
            + "  s.font = 'bold italic 12px/2 Georgia, serif';\n"
            + "  log(s.font);\n"
            + "  s.font = '';\n"
            + "  s.font = 'normal small-caps 1em a';\n"
            + "  log(s.font);\n"
            + "  s.font = '';\n"
            + "  s.font = '12px';\n"
            + "  log(s.font);\n"
            + "  s.font = '';\n"
            + "  s.font = 'bold serif';\n"
            + "  log(s.font);\n"
            + "  s.font = '';\n"
            + "  s.font = 'caption';\n"
            + "  log(s.font);\n"
            + "  s.font = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code font-variant} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"normal", "none", "small-caps slashed-zero", ""})
    public void valueFontVariant() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.fontVariant = 'normal';\n"
            + "  log(s.fontVariant);\n"
            + "  s.fontVariant = '';\n"
            + "  s.fontVariant = 'none';\n"
            + "  log(s.fontVariant);\n"
            + "  s.fontVariant = '';\n"
            + "  s.fontVariant = 'slashed-zero small-caps';\n"
            + "  log(s.fontVariant);\n"
            + "  s.fontVariant = '';\n"
            + "  s.fontVariant = 'small-caps small-caps';\n"
            + "  log(s.fontVariant);\n"
            + "  s.fontVariant = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code grid-row} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "a", "span 2 / 3", ""})
    public void valueGridRow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.gridRow = '1 / auto';\n"
            + "  log(s.gridRow);\n"
            + "  s.gridRow = '';\n"
            + "  s.gridRow = 'a / a';\n"
            + "  log(s.gridRow);\n"
            + "  s.gridRow = '';\n"
            + "  s.gridRow = 'span 2 / 3';\n"
            + "  log(s.gridRow);\n"
            + "  s.gridRow = '';\n"
            + "  s.gridRow = '0';\n"
            + "  log(s.gridRow);\n"
            + "  s.gridRow = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code grid-area} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a", "1 / 2", "a / b"})
    public void valueGridArea() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.gridArea = 'a';\n"
            + "  log(s.gridArea);\n"
            + "  s.gridArea = '';\n"
            + "  s.gridArea = '1 / 2 / auto / auto';\n"
            + "  log(s.gridArea);\n"
            + "  s.gridArea = '';\n"
            + "  s.gridArea = 'a / b / a / b';\n"
            + "  log(s.gridArea);\n"
            + "  s.gridArea = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code grid-template} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"none", "100px 1fr / auto", "\"a a\" 40px \"b b\" / 1fr 1fr"})
    public void valueGridTemplate() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.gridTemplate = 'none';\n"
            + "  log(s.gridTemplate);\n"
            + "  s.gridTemplate = '';\n"
            + "  s.gridTemplate = '100px 1fr / auto';\n"
            + "  log(s.gridTemplate);\n"
            + "  s.gridTemplate = '';\n"
            + "  s.gridTemplate = '\"a  a\" 40px \"b b\" / 1fr 1fr';\n"
            + "  log(s.gridTemplate);\n"
            + "  s.gridTemplate = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code grid} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"none / 1fr", "100px / auto-flow dense 50px", ""})
    public void valueGrid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.grid = 'auto-flow / 1fr';\n"
            + "  log(s.grid);\n"
            + "  s.grid = '';\n"
            + "  s.grid = '100px / auto-flow dense 50px';\n"
            + "  log(s.grid);\n"
            + "  s.grid = '';\n"
            + "  s.grid = 'auto-flow';\n"
            + "  log(s.grid);\n"
            + "  s.grid = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code container} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a / inline-size", "a"})
    public void valueContainer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.container = 'a / inline-size';\n"
            + "  log(s.container);\n"
            + "  s.container = '';\n"
            + "  s.container = 'a / normal';\n"
            + "  log(s.container);\n"
            + "  s.container = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code mask} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"none", "url(\"#m\") no-repeat", "url(\"#m\") center center / contain"})
    public void valueMask() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.mask = 'none';\n"
            + "  log(s.mask);\n"
            + "  s.mask = '';\n"
            + "  s.mask = 'url(#m) no-repeat';\n"
            + "  log(s.mask);\n"
            + "  s.mask = '';\n"
            + "  s.mask = 'url(#m) center / contain';\n"
            + "  log(s.mask);\n"
            + "  s.mask = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code offset} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"normal", "path(\"M 0 0 L 1 1\") 10px"})
    public void valueOffset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.offset = 'none';\n"
            + "  log(s.offset);\n"
            + "  s.offset = '';\n"
            + "  s.offset = 'path(\"M 0 0 L 1 1\") 10px';\n"
            + "  log(s.offset);\n"
            + "  s.offset = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code text-box} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"normal", "cap alphabetic"},
            FF_ESR = {"normal", "cap alphabetic trim-both"})
    public void valueTextBox() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.textBox = 'normal';\n"
            + "  log(s.textBox);\n"
            + "  s.textBox = '';\n"
            + "  s.textBox = 'cap alphabetic trim-both';\n"
            + "  log(s.textBox);\n"
            + "  s.textBox = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code page-break-after} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"always", ""})
    public void valuePageBreakAfter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.pageBreakAfter = 'always';\n"
            + "  log(s.pageBreakAfter);\n"
            + "  s.pageBreakAfter = '';\n"
            + "  s.pageBreakAfter = 'page';\n"
            + "  log(s.pageBreakAfter);\n"
            + "  s.pageBreakAfter = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Serialization of the {@code animation} shorthand.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"1s ease 0s 1 normal none running foo", "1s ease 2s infinite normal none running foo", ""},
            FF = {"1s foo", "1s 2s infinite foo", ""},
            FF_ESR = {"1s foo", "1s 2s infinite foo", ""})
    @HtmlUnitNYI(CHROME = {"1s foo", "1s 2s infinite foo", ""},
            EDGE = {"1s foo", "1s 2s infinite foo", ""})
    public void valueAnimation() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var s = document.getElementById('d').style;\n"
            + "  s.animation = '1s foo';\n"
            + "  log(s.animation);\n"
            + "  s.animation = '';\n"
            + "  s.animation = 'foo 1s infinite 2s';\n"
            + "  log(s.animation);\n"
            + "  s.animation = '';\n"
            + "  s.animation = 'foo bar';\n"
            + "  log(s.animation);\n"
            + "  s.animation = '';\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
