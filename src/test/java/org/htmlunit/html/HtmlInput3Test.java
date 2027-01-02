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
package org.htmlunit.html;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for changing the type attribute for {@link HtmlInput}.
 *
 * @author Ronald Brill
 */
public final class HtmlInput3Test extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-1234-1234"})
    public void none_button() throws Exception {
        changeType("value='abcd'", "1234", "button");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void noneNoValueAttr_button() throws Exception {
        changeType("", "1234", "button");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-1234-1234"})
    public void none_checkbox() throws Exception {
        changeType("value='abcd'", "1234", "checkbox");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void noneNoValueAttr_checkbox() throws Exception {
        changeType("", "1234", "checkbox");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#aaaaaa-#ffffff-#ffffff", "#aaaaaa-#ffffff-#ffffff"})
    public void none_color() throws Exception {
        changeType("value='#ffffff'", "#aaaaaa", "color");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#aaaaaa--null", "#aaaaaa--null"})
    public void noneNoValueAttr_color() throws Exception {
        changeType("", "#aaaaaa", "color");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2019-07-11-2018-06-12-2018-06-12", "2019-07-11-2018-06-12-2018-06-12"})
    public void none_date() throws Exception {
        changeType("value='2018-06-12'", "2019-07-11", "date");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2019-07-11--null", "2019-07-11--null"})
    public void noneNoValueAttr_date() throws Exception {
        changeType("", "2019-07-11", "date");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2019-07-11T4:16-2018-06-12T19:30-2018-06-12T19:30",
             "-2018-06-12T19:30-2018-06-12T19:30"})
    public void none_datetimelocal() throws Exception {
        changeType("value='2018-06-12T19:30'", "2019-07-11T4:16", "datetime-local");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2019-07-11T4:16--null", "--null"})
    public void noneNoValueAttr_datetimelocal() throws Exception {
        changeType("", "2019-07-11T4:16", "datetime-local");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-htmlunit.txt-htmlunit.txt", "-htmlunit.txt-htmlunit.txt"})
    public void none_file() throws Exception {
        changeType("value='htmlunit.txt'", "1234", "file");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "--null"})
    public void noneNoValueAttr_file() throws Exception {
        changeType("", "1234", "file");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-1234-1234"})
    public void none_hidden() throws Exception {
        changeType("value='abcd'", "1234", "hidden");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void noneNoValueAttr_hidden() throws Exception {
        changeType("", "1234", "hidden");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-1234-1234"})
    public void none_image() throws Exception {
        changeType("src='test.png' value='abcd'", "1234", "image");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void noneNoValueAttr_image() throws Exception {
        changeType("src='test.png'", "1234", "image");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"12-7-7", "12-7-7"},
            CHROME = {"12-7-7", "-7-7"},
            EDGE = {"12-7-7", "-7-7"})
    public void none_month() throws Exception {
        changeType("value='7'", "12", "month");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"12--null", "12--null"},
            CHROME = {"12--null", "--null"},
            EDGE = {"12--null", "--null"})
    public void noneNoValueAttr_month() throws Exception {
        changeType("", "12", "month");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-3.14-3.14", "1234-3.14-3.14"})
    public void none_number() throws Exception {
        changeType("value='3.14'", "1234", "number");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void noneNoValueAttr_number() throws Exception {
        changeType("", "1234", "number");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-abcd-abcd"})
    public void none_password() throws Exception {
        changeType("value='abcd'", "1234", "password");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void noneNoValueAttr_password() throws Exception {
        changeType("", "1234", "password");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-1234-1234"})
    public void none_radio() throws Exception {
        changeType("value='abcd'", "1234", "radio");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void noneNoValueAttr_radio() throws Exception {
        changeType("", "1234", "radio");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"7-4-4", "7-4-4"})
    public void none_range() throws Exception {
        changeType("min='0' max='11' value='4'", "7", "range");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"7--null", "7--null"})
    public void noneNoValueAttr_range() throws Exception {
        changeType("min='0' max='11'", "7", "range");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-1234-1234"})
    public void none_reset() throws Exception {
        changeType("value='abcd'", "1234", "reset");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void noneNoValueAttr_reset() throws Exception {
        changeType("", "1234", "reset");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-abcd-abcd"})
    public void none_search() throws Exception {
        changeType("value='abcd'", "1234", "search");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void noneNoValueAttr_search() throws Exception {
        changeType("", "1234", "search");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-1234-1234"})
    public void none_submit() throws Exception {
        changeType("value='abcd'", "1234", "submit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void noneNoValueAttr_submit() throws Exception {
        changeType("", "1234", "submit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-0177 6012345-0177 6012345", "1234-0177 6012345-0177 6012345"})
    public void none_tel() throws Exception {
        changeType("value='0177 6012345'", "1234", "tel");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void noneNoValueAttr_tel() throws Exception {
        changeType("", "1234", "tel");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234-abcd-abcd", "1234-abcd-abcd"})
    public void none_text() throws Exception {
        changeType("value='abcd'", "1234", "text");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void noneNoValueAttr_text() throws Exception {
        changeType("", "1234", "text");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4:16-19:30-19:30", "-19:30-19:30"})
    public void none_time() throws Exception {
        changeType("value='19:30'", "4:16", "time");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4:16--null", "--null"})
    public void noneNoValueAttr_time() throws Exception {
        changeType("", "4:16", "time");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https://www.wetator.org-https://www.htmlunit.org-https://www.htmlunit.org",
             "https://www.wetator.org-https://www.htmlunit.org-https://www.htmlunit.org"})
    public void none_url() throws Exception {
        changeType("value='https://www.htmlunit.org'", "https://www.wetator.org", "url");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https://www.wetator.org--null",
             "https://www.wetator.org--null"})
    public void noneNoValueAttr_url() throws Exception {
        changeType("", "https://www.wetator.org", "url");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"24-42-42", "24-42-42"},
            CHROME = {"24-42-42", "-42-42"},
            EDGE = {"24-42-42", "-42-42"})
    public void none_week() throws Exception {
        changeType("value='42'", "24", "week");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"24--null", "24--null"},
            CHROME = {"24--null", "--null"},
            EDGE = {"24--null", "--null"})
    public void noneNoValueAttr_week() throws Exception {
        changeType("", "24", "week");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2020-04-7T1:13-2018-06-12T19:30-2018-06-12T19:30",
             "2020-04-7T1:13-2018-06-12T19:30-2018-06-12T19:30"})
    public void none_datetime() throws Exception {
        changeType("value='2018-06-12T19:30'", "2020-04-7T1:13", "datetime");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2020-04-7T1:13--null", "2020-04-7T1:13--null"})
    public void noneNoValueAttr_datetime() throws Exception {
        changeType("", "2020-04-7T1:13", "datetime");
    }

    private void changeType(final String inputAttribs, final String value, final String targetType) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var input = document.getElementById('tester');\n"
                + "    input.value = '" + value + "';\n"
                + "    log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"

                + "    try {\n"
                + "      input.type = '" + targetType + "';\n"
                + "      log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"
                + "    } catch(e) { logEx(e); }\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "<form>\n"
                + "  <input id='tester' " + inputAttribs + ">\n"
                + "</form>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void detached_button() throws Exception {
        changeTypeDetached("1234", "button");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void detached_checkbox() throws Exception {
        changeTypeDetached("1234", "checkbox");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"#aaaaaa--null", "#aaaaaa--null"})
    public void detached_color() throws Exception {
        changeTypeDetached("#aaaaaa", "color");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2019-07-11--null", "2019-07-11--null"})
    public void detached_date() throws Exception {
        changeTypeDetached("2019-07-11", "date");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2019-07-11T4:16--null", "--null"})
    public void detached_datetimelocal() throws Exception {
        changeTypeDetached("2019-07-11T4:16", "datetime-local");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "--null"})
    public void detached_file() throws Exception {
        changeTypeDetached("1234", "file");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void detached_hidden() throws Exception {
        changeTypeDetached("1234", "hidden");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void detached_image() throws Exception {
        changeTypeDetached("1234", "image");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"12--null", "12--null"},
            CHROME = {"12--null", "--null"},
            EDGE = {"12--null", "--null"})
    public void detached_month() throws Exception {
        changeTypeDetached("12", "month");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void detached_number() throws Exception {
        changeTypeDetached("1234", "number");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void detached_password() throws Exception {
        changeTypeDetached("1234", "password");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void detached_radio() throws Exception {
        changeTypeDetached("1234", "radio");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"7--null", "7--null"})
    public void detached_range() throws Exception {
        changeTypeDetached("7", "range");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void detached_reset() throws Exception {
        changeTypeDetached("1234", "reset");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void detached_search() throws Exception {
        changeTypeDetached("1234", "search");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234-1234-1234"})
    public void detached_submit() throws Exception {
        changeTypeDetached("1234", "submit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void detached_tel() throws Exception {
        changeTypeDetached("1234", "tel");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1234--null", "1234--null"})
    public void detached_text() throws Exception {
        changeTypeDetached("1234", "text");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4:16--null", "--null"})
    public void detached_time() throws Exception {
        changeTypeDetached("4:16", "time");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"https://www.wetator.org--null",
             "https://www.wetator.org--null"})
    public void detached_url() throws Exception {
        changeTypeDetached("https://www.wetator.org", "url");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"24--null", "24--null"},
            CHROME = {"24--null", "--null"},
            EDGE = {"24--null", "--null"})
    public void detached_week() throws Exception {
        changeTypeDetached("24", "week");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2020-04-7T1:13--null", "2020-04-7T1:13--null"})
    public void detached_datetime() throws Exception {
        changeTypeDetached("2020-04-7T1:13", "datetime");
    }

    private void changeTypeDetached(final String value, final String targetType) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var input = document.createElement('input');\n"
                + "    input.value = '" + value + "';\n"
                + "    log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"

                + "    try {\n"
                + "      input.type = '" + targetType + "';\n"
                + "      log(input.value + '-' + input.defaultValue + '-' + input.getAttribute('value'));\n"
                + "    } catch(e) { logEx(e); }\n"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()'>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"id=i type=hidden class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=password class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=email class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=checkbox class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=radio class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=submit class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=image class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=button class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=foo class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z ",
                "id=i type=text class=c data-x=1 maxlength=5 title=T disabled= value=v foo:bar=z "})
    public void typeChangeAttributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='text' class='c' data-x='1' maxlength='5' Title='T' disabled value='v' foo:bar='z'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function attribs(e) {\n"
            + "  var s = '';\n"
            + "  for (var n = 0; n < e.attributes.length; n++) {\n"
            + "    s += e.attributes[n].name + '=' + e.attributes[n].value + ' ';\n"
            + "  }\n"
            + "  return s;\n"
            + "}\n"
            + "var i = document.getElementById('i');\n"
            + "['hidden', 'password', 'email', 'checkbox', 'radio', 'submit', 'image', 'button', 'foo', 'text'].forEach(function(type) {\n"
            + "  i.type = type;\n"
            + "  log(attribs(i));\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"hidden id=i type=hidden class=c value=v ", "password id=i type=password class=c value=v ",
                "text id=i type=FOO class=c value=v ", "checkbox id=i type=checkbox class=c value=v ",
                "text id=i type=TEXT class=c value=v ", "text id=i type=text class=c value=v "})
    public void typeChangeAttributesSetAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='text' class='c' value='v'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function attribs(e) {\n"
            + "  var s = '';\n"
            + "  for (var n = 0; n < e.attributes.length; n++) {\n"
            + "    s += e.attributes[n].name + '=' + e.attributes[n].value + ' ';\n"
            + "  }\n"
            + "  return s;\n"
            + "}\n"
            + "var i = document.getElementById('i');\n"
            + "['hidden', 'password', 'FOO', 'checkbox', 'TEXT', 'text'].forEach(function(type) {\n"
            + "  i.setAttribute('type', type);\n"
            + "  log(i.type + ' ' + attribs(i));\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text type=hidden ", "text type=text ", "text type=checkbox on", "text type=submit ",
                "email type=hidden ", "email type=text ", "email type=checkbox on", "email type=submit ",
                "url type=hidden ", "url type=text ", "url type=checkbox on", "url type=submit ",
                "number type=hidden ", "number type=text ", "number type=checkbox on",
                "number type=submit ", "time type=hidden ", "time type=text ", "time type=checkbox on",
                "time type=submit ", "checkbox type=hidden ", "checkbox type=text ",
                "checkbox type=checkbox on", "checkbox type=submit ", "radio type=hidden ",
                "radio type=text ", "radio type=checkbox on", "radio type=submit "})
    public void typeChangeNoValueAttributeAdded() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function attribs(e) {\n"
            + "  var s = '';\n"
            + "  for (var n = 0; n < e.attributes.length; n++) {\n"
            + "    s += e.attributes[n].name + '=' + e.attributes[n].value + ' ';\n"
            + "  }\n"
            + "  return s;\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "['text', 'email', 'url', 'number', 'time', 'checkbox', 'radio'].forEach(function(type) {\n"
            + "  ['hidden', 'text', 'checkbox', 'submit'].forEach(function(newType) {\n"
            + "    d.innerHTML = '<input type=\"' + type + '\">';\n"
            + "    var i = d.firstChild;\n"
            + "    i.type = newType;\n"
            + "    log(type + ' ' + attribs(i) + i.value);\n"
            + "  });\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"id=r type=range 50", "id=r type=hidden ", "id=c type=color #000000", "id=c type=hidden "},
            FF = {"id=r type=range 50", "id=r type=hidden value=50 50",
                  "id=c type=color #000000", "id=c type=hidden value=#000000 #000000"},
            FF_ESR = {"id=r type=range 50", "id=r type=hidden value=50 50",
                      "id=c type=color #000000", "id=c type=hidden value=#000000 #000000"})
    public void typeChangeDefaultValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='r' type='range'>\n"
            + "<input id='c' type='color'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function attribs(e) {\n"
            + "  var s = '';\n"
            + "  for (var n = 0; n < e.attributes.length; n++) {\n"
            + "    s += e.attributes[n].name + '=' + e.attributes[n].value + ' ';\n"
            + "  }\n"
            + "  return s;\n"
            + "}\n"
            + "['r', 'c'].forEach(function(id) {\n"
            + "  var i = document.getElementById(id);\n"
            + "  log(attribs(i) + i.value);\n"
            + "  i.type = 'hidden';\n"
            + "  log(attribs(i) + i.value);\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "true", "true", "hidden", "true", "k", "true", "5", "hidden"})
    public void typeChangeAttributeNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='text' name='q'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "i.setAttributeNS('urn:x', 'x:y', '1');\n"
            + "var nameNode = i.getAttributeNode('name');\n"
            + "var typeNode = i.getAttributeNode('type');\n"
            + "var attributes = i.attributes;\n"
            + "i.type = 'hidden';\n"
            + "log(i.getAttributeNS('urn:x', 'y'));\n"
            + "log(nameNode === i.getAttributeNode('name'));\n"
            + "log(typeNode === i.getAttributeNode('type'));\n"
            + "log(typeNode.value);\n"
            + "log(nameNode.ownerElement === i);\n"
            + "nameNode.value = 'k';\n"
            + "log(i.name);\n"
            + "log(attributes === i.attributes);\n"
            + "i.setAttribute('z', '1');\n"
            + "log(attributes.length);\n"
            + "log(attributes.getNamedItem('type').value);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"radio true true radio false false radio true false",
                "text true true text false false text true false",
                "checkbox true true checkbox false false checkbox true false"})
    public void typeChangeChecked() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='checkbox'>\n"
            + "<input id='j' type='checkbox' checked>\n"
            + "<input id='k' type='text'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function state(i) {\n"
            + "  return i.type + ' ' + i.checked + ' ' + i.indeterminate;\n"
            + "}\n"
            + "var i = document.getElementById('i');\n"
            + "i.checked = true;\n"
            + "i.indeterminate = true;\n"
            + "var j = document.getElementById('j');\n"
            + "j.checked = false;\n"
            + "var k = document.getElementById('k');\n"
            + "k.checked = true;\n"
            + "['radio', 'text', 'checkbox'].forEach(function(type) {\n"
            + "  i.type = type;\n"
            + "  j.type = type;\n"
            + "  k.type = type;\n"
            + "  log(state(i) + ' ' + state(j) + ' ' + state(k));\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true true", "false true"})
    public void typeChangeRadioGroup() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='radio' name='r'>\n"
            + "<input id='j' type='checkbox' name='r'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "var j = document.getElementById('j');\n"
            + "i.checked = true;\n"
            + "j.checked = true;\n"
            + "log(i.checked + ' ' + j.checked);\n"
            + "j.type = 'radio';\n"
            + "log(i.checked + ' ' + j.checked);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true wrong false")
    public void typeChangeCustomValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='text'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "i.setCustomValidity('wrong');\n"
            + "i.type = 'password';\n"
            + "log(i.validity.customError + ' ' + i.validationMessage + ' ' + i.checkValidity());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void typeChangePopoverTarget() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='button'>\n"
            + "<div id='p' popover>p</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "i.popoverTargetElement = document.getElementById('p');\n"
            + "i.type = 'submit';\n"
            + "log(i.popoverTargetElement === document.getElementById('p'));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"focus", "password true", "hidden true", "checkbox true", "text true"})
    public void typeChangeFocus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='text'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "['focus', 'blur', 'change'].forEach(function(type) {\n"
            + "  i.addEventListener(type, function(e) { log(e.type); });\n"
            + "});\n"
            + "i.focus();\n"
            + "['password', 'hidden', 'checkbox', 'text'].forEach(function(type) {\n"
            + "  i.type = type;\n"
            + "  log(type + ' ' + (document.activeElement === i));\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"password 1 3", "search 1 3", "tel 1 3", "url 1 3", "text 1 3"})
    public void typeChangeSelection() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='text' value='abcdef'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "i.setSelectionRange(1, 3);\n"
            + "['password', 'search', 'tel', 'url', 'text'].forEach(function(type) {\n"
            + "  i.type = type;\n"
            + "  log(type + ' ' + i.selectionStart + ' ' + i.selectionEnd);\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"password false 5 5 type=text value=5 9", "password true 7 7 type=text value=5 7",
                "hidden false 5 5 type=text value=5 9", "hidden true 7 7 type=text value=7 9",
                "checkbox false 5 5 type=text value=5 9", "checkbox true 7 7 type=text value=7 9",
                "number false 5 5 type=text value=5 9", "number true 7 7 type=text value=5 7"})
    public void typeChangeDirtyValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function attribs(e) {\n"
            + "  var s = '';\n"
            + "  for (var n = 0; n < e.attributes.length; n++) {\n"
            + "    s += e.attributes[n].name + '=' + e.attributes[n].value + ' ';\n"
            + "  }\n"
            + "  return s;\n"
            + "}\n"
            + "var d = document.getElementById('d');\n"
            + "['password', 'hidden', 'checkbox', 'number'].forEach(function(type) {\n"
            + "  [false, true].forEach(function(dirty) {\n"
            + "    d.innerHTML = '<input type=\"text\" value=\"5\">';\n"
            + "    var i = d.firstChild;\n"
            + "    if (dirty) { i.value = '7'; }\n"
            + "    i.type = type;\n"
            + "    var s = type + ' ' + dirty + ' ' + i.value;\n"
            + "    i.type = 'text';\n"
            + "    s += ' ' + i.value + ' ' + attribs(i);\n"
            + "    i.setAttribute('value', '9');\n"
            + "    log(s + i.value);\n"
            + "  });\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"date 2027-01-02", "date ", "time 04:16", "time ", "datetime-local 2027-01-02T04:16",
                "datetime-local ", "number 12", "number ", "range 12", "range 50", "color #123456",
                "color #000000"})
    public void typeChangeKeepsValidValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "[['date', '2027-01-02'], ['date', 'x'], ['time', '04:16'], ['time', 'x'],\n"
            + " ['datetime-local', '2027-01-02T04:16'], ['datetime-local', 'x'],\n"
            + " ['number', '12'], ['number', 'x'], ['range', '12'], ['range', 'x'],\n"
            + " ['color', '#123456'], ['color', 'x']].forEach(function(t) {\n"
            + "  d.innerHTML = '<input type=\"text\">';\n"
            + "  var i = d.firstChild;\n"
            + "  i.value = t[1];\n"
            + "  i.type = t[0];\n"
            + "  log(t[0] + ' ' + i.value);\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener", "handler", "bar", "true", "1 true true", "1 true true"})
    public void typeChangeListeners() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<form id='f'><input id='i' type='text' name='q'></form>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "var f = document.getElementById('f');\n"
            + "i.foo = 'bar';\n"
            + "i.addEventListener('click', function() { log('listener'); });\n"
            + "i.onclick = function() { log('handler'); };\n"
            + "i.type = 'button';\n"
            + "i.click();\n"
            + "log(i.foo);\n"
            + "log(i.form === f);\n"
            + "log(f.elements.length + ' ' + (f.q === i) + ' ' + (document.getElementById('i') === i));\n"
            + "log(f.childNodes.length + ' ' + (f.firstChild === i) + ' ' + (f.lastChild === i));\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "1"})
    public void typeChangeFormOwner() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<table><form id='f'><tr><td><input id='i' type='text' name='q'></td></tr></form></table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "log(i.form !== null);\n"
            + "i.type = 'hidden';\n"
            + "log(i.form !== null);\n"
            + "log(document.getElementById('f').elements.length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text v true id=i value=v checked= ", "w v"})
    public void removeTypeAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='checkbox' value='v' checked>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function attribs(e) {\n"
            + "  var s = '';\n"
            + "  for (var n = 0; n < e.attributes.length; n++) {\n"
            + "    s += e.attributes[n].name + '=' + e.attributes[n].value + ' ';\n"
            + "  }\n"
            + "  return s;\n"
            + "}\n"
            + "var i = document.getElementById('i');\n"
            + "i.removeAttribute('type');\n"
            + "log(i.type + ' ' + i.value + ' ' + i.checked + ' ' + attribs(i));\n"
            + "i.value = 'w';\n"
            + "log(i.value + ' ' + i.defaultValue);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"attributes type text true", "attributes type password true",
                "attributes type hidden true"})
    public void typeChangeMutationObserver() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'><input id='i' type='text' value='a'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "var observer = new MutationObserver(function(records) {\n"
            + "  records.forEach(function(r) { log(r.type + ' ' + r.attributeName + ' ' + r.oldValue + ' ' + (r.target === i)); });\n"
            + "});\n"
            + "observer.observe(document.getElementById('d'),\n"
            + "    { attributes: true, attributeOldValue: true, childList: true, subtree: true });\n"
            + "i.type = 'password';\n"
            + "i.setAttribute('type', 'hidden');\n"
            + "i.type = 'text';\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"type password", "title password"})
    public void typeChangeMutationObserverOwn() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<input id='i' type='text' value='a'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var i = document.getElementById('i');\n"
            + "var observer = new MutationObserver(function(records) {\n"
            + "  records.forEach(function(r) { log(r.attributeName + ' ' + r.target.type); });\n"
            + "});\n"
            + "observer.observe(i, { attributes: true });\n"
            + "i.type = 'password';\n"
            + "i.title = 't';\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text / 5 ", "number / 5 ", "range 50/ 5 50", "color #000000/ #111111 #000000",
                "search / 5 ", "password / 5 ", "checkbox on/ 5 on", "radio on/ 5 on", "hidden / 5 ",
                "submit / 5 ", "button / 5 "})
    public void valueAttributeRemoved() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function input(type, attribs) {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.innerHTML = '<input type=\"' + type + '\" ' + attribs + '>';\n"
            + "  return d.firstChild;\n"
            + "}\n"
            + "function val(type) {\n"
            + "  return type === 'color' ? '#111111' : '5';\n"
            + "}\n"
            + "['text', 'number', 'range', 'color', 'search', 'password', 'checkbox', 'radio', 'hidden', 'submit', 'button'].forEach(function(type) {\n"
            + "  var i = input(type, 'value=\"' + val(type) + '\"');\n"
            + "  i.removeAttribute('value');\n"
            + "  var s = type + ' ' + i.value + '/' + i.defaultValue;\n"
            + "  i.setAttribute('value', val(type));\n"
            + "  s += ' ' + i.value;\n"
            + "  i.removeAttributeNode(i.getAttributeNode('value'));\n"
            + "  log(s + ' ' + i.value);\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text 5", "number 5", "range 5", "color #111111", "search 5", "password 5", "checkbox on",
                "radio on", "hidden ", "submit ", "button "})
    public void valueAttributeRemovedAfterSetValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function input(type, attribs) {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.innerHTML = '<input type=\"' + type + '\" ' + attribs + '>';\n"
            + "  return d.firstChild;\n"
            + "}\n"
            + "function val(type) {\n"
            + "  return type === 'color' ? '#111111' : '5';\n"
            + "}\n"
            + "['text', 'number', 'range', 'color', 'search', 'password', 'checkbox', 'radio', 'hidden', 'submit', 'button'].forEach(function(type) {\n"
            + "  var i = input(type, '');\n"
            + "  i.value = val(type);\n"
            + "  i.setAttribute('value', val(type));\n"
            + "  i.removeAttribute('value');\n"
            + "  log(type + ' ' + i.value);\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text 5", "number 5", "range 5", "color #111111", "search 5", "password 5", "checkbox 5",
                "radio 5", "hidden 5", "submit 5", "button 5"})
    public void valueAttributeNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function input(type, attribs) {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.innerHTML = '<input type=\"' + type + '\" ' + attribs + '>';\n"
            + "  return d.firstChild;\n"
            + "}\n"
            + "function val(type) {\n"
            + "  return type === 'color' ? '#111111' : '5';\n"
            + "}\n"
            + "['text', 'number', 'range', 'color', 'search', 'password', 'checkbox', 'radio', 'hidden', 'submit', 'button'].forEach(function(type) {\n"
            + "  var i = input(type, '');\n"
            + "  var a = document.createAttribute('value');\n"
            + "  a.value = val(type);\n"
            + "  i.setAttributeNode(a);\n"
            + "  log(type + ' ' + i.value);\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
