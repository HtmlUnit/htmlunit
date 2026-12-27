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

import java.io.InputStream;
import java.net.URL;
import java.util.Collections;

import org.apache.commons.io.IOUtils;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link ComputedCSSStyleDeclaration}.
 *
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Frank Danek
 * @author Dennis Duysak
 * @author Alex Gorbatovsky
 */
public class ComputedCSSStyleDeclarationTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"[object CSSStyleDeclaration]", "[object CSSStyleDeclaration]"},
            FF = {"[object CSSStyleProperties]", "[object CSSStyleProperties]"},
            FF_ESR = {"[object CSSStyleProperties]", "[object CSSStyleProperties]"})
    public void scriptableToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  div { background-color: #FFFFFF; }\n"
            + "</style>\n"

            + "<div id='myDiv'></div>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.getElementById('myDiv');\n"
            + "  var decl = window.getComputedStyle(div, null);\n"
            + "  log(Object.prototype.toString.call(decl));\n"
            + "  log(decl);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("none")
    public void cssFloat() throws Exception {
        final String html = "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.getElementById('myDiv');\n"
            + "    var s = window.getComputedStyle(e, null);\n"
            + "    log(s.cssFloat);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Compares all {@code style} and {@code getComputedStyle}.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void stringProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><body>\n"
            + "  <div id='myDiv'>HtmlUnit</div>\n"
            + "  <textarea id='myTextarea' cols='120' rows='20'></textarea>\n"
            + "<script>\n"
            + "var e = document.getElementById('myDiv');\n"
            + "var array = [];\n"
            + "try {\n"
            + "  for (var i in e.style) {\n"
            + "    var s1 = e.style[i];\n"
            + "    var s2 = window.getComputedStyle(e, null)[i];\n"
            + "    if ('cssText' == i) {\n"
            + "      s2 = 'skipped';\n"
            + "    }\n"
            + "    if(typeof s1 == 'string')\n"
            + "      array.push(i + '=' + s1 + ':' + s2);\n"
            + "  }\n"
            + "} catch(e) { array[array.length] = e.name; }\n"
            + "array.sort();\n"
            + "document.getElementById('myTextarea').value = array.join('\\n');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        final String expected = loadExpectation("ComputedCSSStyleDeclarationTest.properties", ".txt");
        final String actual = driver.findElement(By.id("myTextarea")).getDomProperty("value");
        assertEquals(expected, actual);
    }

    /**
     * Compares all {@code style} and {@code getComputedStyle}.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void stringPropertiesDisplayNone() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><body>\n"
            + "  <div id='myDiv' style='display: none'>HtmlUnit</div>\n"
            + "  <textarea id='myTextarea' cols='120' rows='20'></textarea>\n"
            + "<script>\n"
            + "var e = document.getElementById('myDiv');\n"
            + "var array = [];\n"
            + "try {\n"
            + "  for (var i in e.style) {\n"
            + "    var s1 = e.style[i];\n"
            + "    var s2 = window.getComputedStyle(e, null)[i];\n"
            + "    if ('cssText' == i) {\n"
            + "      s2 = 'skipped';\n"
            + "    }\n"
            + "    if(typeof s1 == 'string')\n"
            + "      array.push(i + '=' + s1 + ':' + s2);\n"
            + "  }\n"
            + "} catch(e) { array[array.length] = e.name; }\n"
            + "array.sort();\n"
            + "document.getElementById('myTextarea').value = array.join('\\n');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        final String expected = loadExpectation("ComputedCSSStyleDeclarationTest.properties.displayNone", ".txt");
        final String actual = driver.findElement(By.id("myTextarea")).getDomProperty("value");
        assertEquals(expected, actual);
    }

    /**
     * Compares all {@code style} and {@code getComputedStyle}, for not-attached elements.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void stringPropertiesNotAttached() throws Exception {
        // to fix Chrome, look into ComputedCSSStyleDeclaration.defaultIfEmpty first condition
        final String html = DOCTYPE_HTML
            + "<html><head><body>\n"
            + "  <textarea id='myTextarea' cols='120' rows='20'></textarea>\n"
            + "<script>\n"
            + "var e = document.createElement('div');\n"
            + "var array = [];\n"
            + "try {\n"
            + "  for (var i in e.style) {\n"
            + "    var s1 = e.style[i];\n"
            + "    var s2 = window.getComputedStyle(e, null)[i];\n"
            + "    if ('cssText' == i) {\n"
            + "      s2 = 'skipped';\n"
            + "    }\n"
            + "    if(typeof s1 == 'string')\n"
            + "      array.push(i + '=' + s1 + ':' + s2);\n"
            + "  }\n"
            + "} catch(e) { array[array.length] = e.name; }\n"
            + "array.sort();\n"
            + "document.getElementById('myTextarea').value = array.join('\\n');\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        final String expected = loadExpectation("ComputedCSSStyleDeclarationTest.properties.notAttached", ".txt");
        final String actual = driver.findElement(By.id("myTextarea")).getDomProperty("value");
        assertEquals(expected, actual);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "", "auto", "pointer"})
    public void styleElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style type='text/css'>\n"
            + "  /* <![CDATA[ */\n"
            + "  #myDiv2 {cursor: pointer}\n"
            + "  /* ]]> */\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('myDiv1');\n"
            + "    var div2 = document.getElementById('myDiv2');\n"
            + "    log(div1.style.cursor);\n"
            + "    log(div2.style.cursor);\n"
            + "    log(window.getComputedStyle(div1, null).cursor);\n"
            + "    log(window.getComputedStyle(div2, null).cursor);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myDiv1'/>\n"
            + "  <div id='myDiv2'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Some style tests. There are two points in this case:
     * <ol>
     *  <li>http://sourceforge.net/p/cssparser/bugs/17/</li>
     *  <li>the "pointer" value gets inherited by "myDiv2", which is parsed as a child of "style_test_1"</li>
     * </ol>
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "", "pointer", "pointer"})
    public void styleElement2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style type='text/css'>\n"
            + "  /* <![CDATA[ */\n"
            + "  #style_test_1 {cursor: pointer}\n"
            + "  /* ]]> */\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('style_test_1');\n"
            + "    var div2 = document.getElementById('myDiv2');\n"
            + "    log(div1.style.cursor);\n"
            + "    log(div2.style.cursor);\n"
            + "    log(window.getComputedStyle(div1, null).cursor);\n"
            + "    log(window.getComputedStyle(div2, null).cursor);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div id='style_test_1'/>\n"
            + "  <div id='myDiv2'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"auto", "string"})
    public void zIndex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('myDiv');\n"
            + "    var style = window.getComputedStyle(d, null);\n"
            + "    log(style.zIndex);\n"
            + "    log(typeof style.zIndex);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("50px")
    public void styleAttributePreferredOverStylesheet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><style>div { width: 30px; }</style></head>\n"
            + "<body>\n"
            + "<div id='d' style='width:50px'>foo</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var style = window.getComputedStyle(d, null);\n"
            + "log(style.width);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1em 16px", "1em 16px", "1em 16px", "1em 16px", "1em 16px", "1em 16px", "1em 16px", "1em 16px",
             "1em 16px", "1em 16px", "1em 16px", "1em 16px", "1em 16px", "1em 16px"})
    public void lengthsConvertedToPixels() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d' style='width:1em; height:1em; border:1em solid black; padding:1em; margin:1em;'>d</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var cs = window.getComputedStyle(d, null);\n"

            + "log(d.style.width + ' ' + cs.width);\n"
            + "log(d.style.height + ' ' + cs.height);\n"
            + "log(d.style.borderBottomWidth + ' ' + cs.borderBottomWidth);\n"
            + "log(d.style.borderLeftWidth + ' ' + cs.borderLeftWidth);\n"
            + "log(d.style.borderTopWidth + ' ' + cs.borderTopWidth);\n"
            + "log(d.style.borderRightWidth + ' ' + cs.borderRightWidth);\n"
            + "log(d.style.paddingBottom + ' ' + cs.paddingBottom);\n"
            + "log(d.style.paddingLeft + ' ' + cs.paddingLeft);\n"
            + "log(d.style.paddingTop + ' ' + cs.paddingTop);\n"
            + "log(d.style.paddingRight + ' ' + cs.paddingRight);\n"
            + "log(d.style.marginBottom + ' ' + cs.marginBottom);\n"
            + "log(d.style.marginLeft + ' ' + cs.marginLeft);\n"
            + "log(d.style.marginTop + ' ' + cs.marginTop);\n"
            + "log(d.style.marginRight + ' ' + cs.marginRight);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "inline", "inline", "block", "none", "block", "block", "none"})
    public void defaultDisplayValues_A() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <p id='p'>\n"
            + "    <a id='a'></a>\n"
            + "    <abbr id='abbr'></abbr>\n"
            + "    <acronym id='acronym'></acronym>\n"
            + "    <address id='address'></address>\n"
            + "    <article id='article'></article>\n"
            + "    <aside id='aside'></aside>\n"
            + "    <audio id='audio'></audio>\n"
            + "  </p>\n"

            + "  <img usemap='#imgmap'>\n"
            + "    <map name='imgmap'>\n"
            + "      <area id='area'>\n"
            + "    </map>\n"
            + "  </img>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('a');\n"
            + "    x('abbr');\n"
            + "    x('acronym');\n"
            + "    x('address');\n"
            + "    x('area');\n"
            + "    x('article');\n"
            + "    x('aside');\n"
            + "    x('audio');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "inline", "inline", "inline", "block", "inline", "inline-block"})
    public void defaultDisplayValues_B() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <p id='p'>\n"
            + "    <b id='b'></b>\n"
            + "    <bdi id='bdi'></bdi>\n"
            + "    <bdo id='bdo'></bdo>\n"
            + "    <big id='big'></big>\n"
            + "    <blockquote id='blockquote'></blockquote>\n"
            + "    <br id='br'>\n"
            + "    <button id='button' type='button'></button>\n"
            + "  </p>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('b');\n"
            + "    x('bdi');\n"

            + "    x('bdo');\n"
            + "    x('big');\n"
            + "    x('blockquote');\n"
            + "    x('br');\n"
            + "    x('button');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "table-caption", "block", "inline", "inline", "table-column", "table-column-group", "inline"})
    public void defaultDisplayValues_C() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <canvas id='canvas'></canvas>\n"
            + "  <center id='center'></center>\n"
            + "  <code id='code'></code>\n"

            + "  <table>\n"
            + "    <caption id='caption'></caption>\n"
            + "    <colgroup id='colgroup'>\n"
            + "      <col id='col'>\n"
            + "    </colgroup>\n"
            + "  </table>\n"

            + "  <p id='p'>\n"
            + "    <cite id='cite'></cite>\n"
            + "  </p>\n"

            + "  <menu>\n"
            + "    <command id='command'></command>\n"
            + "  </menu>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('canvas');\n"
            + "    x('caption');\n"
            + "    x('center');\n"
            + "    x('cite');\n"
            + "    x('code');\n"
            + "    x('col');\n"
            + "    x('colgroup');\n"
            + "    x('command');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "block", "inline", "block", "inline", "none", "block", "block", "block", "block"})
    public void defaultDisplayValues_D() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <datalist id='datalist'></datalist>\n"

            + "  <dl id='dl'>\n"
            + "    <dt id='dt'></dt>\n"
            + "      <dd id='dd'><dd>\n"
            + "  </dl>\n"

            + "  <p id='p'>\n"
            + "    <del id='del'></del>\n"
            + "  </p>\n"

            + "  <details id='details'></details>\n"
            + "  <dfn id='dfn'></dfn>\n"
            + "  <dialog id='dialog'></dialog>\n"
            + "  <dir id='dir'></dir>\n"
            + "  <dir id='div'></div>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('datalist');\n"
            + "    x('dd');\n"
            + "    x('del');\n"
            + "    x('details');\n"
            + "    x('dfn');\n"
            + "    x('dialog');\n"
            + "    x('dir');\n"
            + "    x('div');\n"
            + "    x('dl');\n"
            + "    x('dt');\n"

            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "inline"})
    public void defaultDisplayValues_E() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <p id='p'>\n"
            + "    <em id='em'></em>\n"
            + "  </p>\n"

            + "  <embed id='embed'>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('em');\n"
            + "    x('embed');\n"

            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "block", "block", "inline", "block", "block"})
    public void defaultDisplayValues_F() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <form id='form'>\n"
            + "    <fieldset id='fieldset'></fieldset>\n"
            + "  </form>\n"

            + "  <figure id='figure'>\n"
            + "    <figcaption id='figcaption'></figcaption>\n"
            + "  </figure>\n"

            + "  <p id='p'>\n"
            + "    <font id='font'></font>\n"
            + "  </p>\n"

            + "  <footer id='footer'></footer>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('fieldset');\n"
            + "    x('figcaption');\n"
            + "    x('figure');\n"
            + "    x('font');\n"
            + "    x('footer');\n"
            + "    x('form');\n"

            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "block", "block", "block", "block", "block", "block", "block"})
    public void defaultDisplayValues_H() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <h1 id='h1'></h1>\n"
            + "  <h2 id='h2'></h2>\n"
            + "  <h3 id='h3'></h3>\n"
            + "  <h4 id='h4'></h4>\n"
            + "  <h5 id='h5'></h5>\n"
            + "  <h6 id='h6'></h6>\n"

            + "  <header id='header'></header>\n"
            + "  <hr id='hr'>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('h1');\n"
            + "    x('h2');\n"
            + "    x('h3');\n"
            + "    x('h4');\n"
            + "    x('h5');\n"
            + "    x('h6');\n"
            + "    x('header');\n"
            + "    x('hr');\n"

            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "inline", "inline", "inline-block", "inline-block",
             "inline-block", "inline-block", "inline-block", "inline-block", "inline"})
    public void defaultDisplayValues_I() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <p id='p'>\n"
            + "    <i id='i'></i>\n"
            + "    <ins id='ins'></ins>\n"
            + "  </p>\n"

            + "  <iframe id='iframe'></iframe>\n"
            + "  <img id='img'></img>\n"

            + "  <form id='form'>\n"
            + "    <input id='submit' type='submit'>\n"
            + "    <input id='reset' type='reset'>\n"
            + "    <input id='text' type='text'>\n"
            + "    <input id='password' type='password'>\n"
            + "    <input id='checkbox' type='checkbox'>\n"
            + "    <input id='radio' type='radio'>\n"
            + "  </form>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('i');\n"
            + "    x('iframe');\n"
            + "    x('img');\n"

            + "    x('submit');\n"
            + "    x('reset');\n"
            + "    x('text');\n"
            + "    x('password');\n"
            + "    x('checkbox');\n"
            + "    x('radio');\n"

            + "    x('ins');\n"

            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({ "inline", "inline", "inline", "block", "list-item" })
    public void defaultDisplayValues_KL() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <p id='p'>\n"
            + "    <kbd id='kbd'></kbd>\n"
            + "  </p>\n"

            + "  <ol>\n"
            + "    <li id='li'></li>\n"
            + "  </ol>\n"

            + "  <form id='form'>\n"
            + "    <keygen id='keygen'>\n"
            + "    <label id='label'>\n"
            + "    <fieldset id='fieldset'>\n"
            + "      <legend id='legend'></legend>\n"
            + "    </fieldset>\n"
            + "  </form>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('kbd');\n"
            + "    x('keygen');\n"

            + "    x('label');\n"
            + "    x('legend');\n"
            + "    x('li');\n"

            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "inline", "block", "inline-block"})
    public void defaultDisplayValues_M() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <img usemap='#imgmap'>\n"
            + "    <map id='map' name='imgmap'>\n"
            + "      <area id='area'>\n"
            + "    </map>\n"
            + "  </img>\n"

            + "  <p id='p'>\n"
            + "    <mark id='mark'></mark>\n"
            + "  </p>\n"

            + "  <menu id='menu'>\n"
            + "    <li id='li'></li>\n"
            + "  </menu>\n"

            + "  <meter id='meter'></meter>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('map');\n"
            + "    x('mark');\n"
            + "    x('menu');\n"
            + "    x('meter');\n"

            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"block", "none", "inline", "block", "block", "block", "inline"},
            CHROME = {"block", "inline", "inline", "block", "block", "block", "inline"},
            EDGE = {"block", "inline", "inline", "block", "block", "block", "inline"})
    public void defaultDisplayValues_NO() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <nav id='nav'>\n"
            + "    <a id='a'></a>\n"
            + "  </nav>\n"

            + "  <noscript id='noscript'></noscript> \n"

            + "  <object id='object'></object> "
            + "  <ol id='ol'>\n"
            + "    <li></li>\n"
            + "  </ol>\n"

            + "  <form>\n"
            + "    <select>\n"
            + "      <optgroup id='optgroup'>\n"
            + "        <option></option>\n"
            + "      </optgroup>\n"
            + "      <option id='option'></option>\n"
            + "    </select>\n"
            + "    <output id='output'></output>\n"
            + "  </form>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('nav');\n"
            + "    x('noscript');\n"

            + "    x('object');\n"
            + "    x('ol');\n"
            + "    x('optgroup');\n"
            + "    x('option');\n"
            + "    x('output');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"block", "none", "block", "inline-block", "inline"})
    public void defaultDisplayValues_PQ() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <p id='p'><q id='q'></q></p>\n"

            + "  <object>\n"
            + "    <param id='param' name='movie' value=''></param>\n"
            + "  </object> "

            + "  <pre id='pre'></pre>\n"
            + "  <progress id='progress'></progress>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('p');\n"
            + "    x('param');\n"
            + "    x('pre');\n"
            + "    x('progress');\n"

            + "    x('q');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"ruby", "ruby-text", "none"})
    public void defaultDisplayValues_R() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <ruby id='ruby'>\n"
            + "    <rt id='rt'>\n"
            + "      <rp id='rp'></rp>\n"
            + "    </rt>\n"
            + "  </ruby> \n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('ruby');\n"
            + "    x('rt');\n"
            + "    x('rp');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "inline", "none", "block", "inline-block", "inline",
             "", "inline", "inline", "inline", "inline", "block", "inline"})
    public void defaultDisplayValues_S() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <p>\n"
            + "    <s id='s'></s>\n"
            + "    <small id='small'></small>\n"
            + "    <span id='span'></span>\n"
            + "    <strike id='strike'></strike>\n"
            + "    <strong id='strong'></strong>\n"
            + "    <sub id='sub'></sub>\n"
            + "    <sup id='sup'></sup>\n"
            + "  </p> \n"

            + "  <samp id='samp'></samp>\n"
            + "  <section id='section'></section>\n"
            + "  <summary id='summary'></summary>\n"

            + "  <audio>\n"
            + "    <source id='source'>\n"
            + "  </audio>\n"

            + "  <form>\n"
            + "    <select id='select'>\n"
            + "      <option></option>\n"
            + "    </select>\n"
            + "  </form>\n"

            + "  <script id='script'>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('s');\n"
            + "    x('samp');\n"
            + "    x('script');\n"
            + "    x('section');\n"
            + "    x('select');\n"
            + "    x('small');\n"
            + "    x('source');\n"
            + "    x('span');\n"
            + "    x('strike');\n"
            + "    x('strong');\n"
            + "    x('sub');\n"
            + "    x('summary');\n"
            + "    x('sup');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"table", "table-row-group", "table-cell", "inline-block", "table-footer-group",
             "table-cell", "table-header-group", "inline", "table-row", "", "inline"})
    public void defaultDisplayValues_T() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <table id='table'>\n"
            + "    <thead id='thead'><tr id='tr'><th id='th'>header</th></tr></thead>\n"
            + "    <tfoot id='tfoot'><tr><td>footer</td></tr></tfoot>\n"
            + "    <tbody id='tbody'><tr><td id='td'>body</td></tr></tbody>\n"
            + "  </table>\n"

            + "  <form>\n"
            + "    <textarea id='textarea'></textarea>\n"
            + "  </form>\n"

            + "  <p>\n"
            + "    <time id='time'></time>\n"
            + "    <tt id='tt'></tt>\n"
            + "  </p> \n"

            + "  <video>\n"
            + "    <track id='track'>\n"
            + "  </video>\n"

            + "  <script id='script'>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('table');\n"
            + "    x('tbody');\n"
            + "    x('td');\n"
            + "    x('textarea');\n"
            + "    x('tfoot');\n"
            + "    x('th');\n"
            + "    x('thead');\n"
            + "    x('time');\n"
            + "    x('tr');\n"
            + "    x('track');\n"
            + "    x('tt');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "block", "inline", "inline", "inline"})
    public void defaultDisplayValues_UVW() throws Exception {
        final String html = "<!DOCTYPE HTML>\n<html><body>\n"
            + "  <p>\n"
            + "    <u id='u'></u>\n"
            + "    <wbr id='wbr'></wbr>\n"
            + "  </p> \n"

            + "  <ul id='ul'>\n"
            + "    <li></li>\n"
            + "  </ul>\n"

            + "  <var id='var'></var>\n"
            + "  <video id='video'></video>\n"

            + "  <script id='script'>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      var cs = window.getComputedStyle(e, null);\n"
            + "      var disp = cs ? cs.display : null;\n"
            + "      log(disp);\n"
            + "    }\n"
            + "  </script>\n"
            + "  <script>\n"
            + "    x('u');\n"
            + "    x('ul');\n"
            + "    x('var');\n"
            + "    x('video');\n"
            + "    x('wbr');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgba(0, 0, 0, 0)", "rgb(255, 0, 0)", "rgb(255, 255, 255)"})
    public void backgroundColor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0'>div 0</div>\n"
            + "<div id='d1' style='background: red'>d</div>\n"
            + "<div id='d2' style='background: white url(http://htmlunit.sf.net/foo.png) repeat-x fixed top right'>\n"
            + "second div</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function getStyle(x) {\n"
            + "  var d = document.getElementById(x);\n"
            + "  var cs = window.getComputedStyle(d, null);\n"
            + "  return cs;\n"
            + "}\n"
            + "var cs0 = getStyle('d0');\n"
            + "log(cs0.backgroundColor);\n"
            + "var cs1 = getStyle('d1');\n"
            + "log(cs1.backgroundColor);\n"
            + "var cs2 = getStyle('d2');\n"
            + "log(cs2.backgroundColor);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("10px")
    public void fontSizePX() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 10px;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function getStyle(x) {\n"
            + "  var d = document.getElementById(x);\n"
            + "  var cs = window.getComputedStyle(d, null);\n"
            + "  return cs;\n"
            + "}\n"
            + "var cs1 = getStyle('d1');\n"
            + "log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("9.6px")
    public void fontSizeEM() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6em;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "4.03333px",
            CHROME = "3.702px",
            EDGE = "3.774px")
    @HtmlUnitNYI(CHROME = "4px",
            EDGE =  "4px",
            FF = "4px",
            FF_ESR = "4px")
    public void fontSizeVH() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6vh;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(CHROME = "7.536px",
            EDGE = "7.488px",
            FF = "7.53333px",
            FF_ESR = "7.53333px")
    @HtmlUnitNYI(CHROME = "7px",
            EDGE =  "7px",
            FF = "7px",
            FF_ESR = "7px")
    public void fontSizeVW() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6vw;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "4.03333px",
            CHROME = "3.702px",
            EDGE = "3.774px")
    @HtmlUnitNYI(CHROME = "4px",
            EDGE =  "4px",
            FF = "4px",
            FF_ESR = "4px")
    public void fontSizeVMin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6vmin;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(CHROME = "7.536px",
            EDGE = "7.488px",
            FF = "7.53333px",
            FF_ESR = "7.53333px")
    @HtmlUnitNYI(CHROME = "7px",
            EDGE =  "7px",
            FF = "7px",
            FF_ESR = "7px")
    public void fontSizeVMax() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6vmax;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(CHROME = "7.536px",
            EDGE = "7.488px",
            FF = "7.53333px",
            FF_ESR = "7.53333px")
    @HtmlUnitNYI(CHROME = "7px",
            EDGE =  "7px",
            FF = "7px",
            FF_ESR = "7px")
    public void fontSizeDVW() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6dvw;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "4.03333px",
            CHROME = "3.702px",
            EDGE = "3.774px")
    @HtmlUnitNYI(CHROME = "4px",
            EDGE =  "4px",
            FF = "4px",
            FF_ESR = "4px")
    public void fontSizeDVH() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6dvh;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "4.03333px",
            CHROME = "3.702px",
            EDGE = "3.774px")
    @HtmlUnitNYI(CHROME = "4px",
            EDGE =  "4px",
            FF = "4px",
            FF_ESR = "4px")
    public void fontSizeDVMin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6dvmin;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(CHROME = "7.536px",
            EDGE = "7.488px",
            FF = "7.53333px",
            FF_ESR = "7.53333px")
    @HtmlUnitNYI(CHROME = "7px",
            EDGE =  "7px",
            FF = "7px",
            FF_ESR = "7px")
    public void fontSizeDVMax() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6dvmax;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(CHROME = "7.536px",
            EDGE = "7.488px",
            FF = "7.53333px",
            FF_ESR = "7.53333px")
    @HtmlUnitNYI(CHROME = "7px",
            EDGE =  "7px",
            FF = "7px",
            FF_ESR = "7px")
    public void fontSizeLVW() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6lvw;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "4.03333px",
            CHROME = "3.702px",
            EDGE = "3.774px")
    @HtmlUnitNYI(CHROME = "4px",
            EDGE =  "4px",
            FF = "4px",
            FF_ESR = "4px")
    public void fontSizeLVH() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6lvh;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "4.03333px",
            CHROME = "3.702px",
            EDGE = "3.774px")
    @HtmlUnitNYI(CHROME = "4px",
            EDGE =  "4px",
            FF = "4px",
            FF_ESR = "4px")
    public void fontSizeLVMin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6lvmin;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(CHROME = "7.536px",
            EDGE = "7.488px",
            FF = "7.53333px",
            FF_ESR = "7.53333px")
    @HtmlUnitNYI(CHROME = "7px",
            EDGE =  "7px",
            FF = "7px",
            FF_ESR = "7px")
    public void fontSizeLVMax() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6lvmax;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(CHROME = "7.536px",
            EDGE = "7.488px",
            FF = "7.53333px",
            FF_ESR = "7.53333px")
    @HtmlUnitNYI(CHROME = "7px",
            EDGE =  "7px",
            FF = "7px",
            FF_ESR = "7px")
    public void fontSizeSVW() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6svw;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "4.03333px",
            CHROME = "3.702px",
            EDGE = "3.774px")
    @HtmlUnitNYI(CHROME = "4px",
            EDGE =  "4px",
            FF = "4px",
            FF_ESR = "4px")
    public void fontSizeSVH() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6svh;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "4.03333px",
            CHROME = "3.702px",
            EDGE = "3.774px")
    @HtmlUnitNYI(CHROME = "4px",
            EDGE =  "4px",
            FF = "4px",
            FF_ESR = "4px")
    public void fontSizeSVMin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6svmin;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(CHROME = "7.536px",
            EDGE = "7.488px",
            FF = "7.53333px",
            FF_ESR = "7.53333px")
    @HtmlUnitNYI(CHROME = "7px",
            EDGE =  "7px",
            FF = "7px",
            FF_ESR = "7px")
    public void fontSizeSVMax() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d0' style='font-size: 0.6svmax;'>\n"
            + "<div id='d1'>inside</div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function getStyle(x) {\n"
            + "    var d = document.getElementById(x);\n"
            + "    var cs = window.getComputedStyle(d, null);\n"
            + "    return cs;\n"
            + "  }\n"
            + "  var cs1 = getStyle('d1');\n"
            + "  log(cs1.fontSize);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"111px", "auto"})
    @HtmlUnitNYI(CHROME = {"1256px", "auto"},
            EDGE = {"1256px", "auto"},
            FF = {"1256px", "auto"},
            FF_ESR = {"1256px", "auto"})
    public void computedWidthOfHiddenElements() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('myDiv1');\n"
            + "    var cs1 = window.getComputedStyle(div1, null);\n"
            + "    log(cs1.width);\n"
            + "    var div2 = document.getElementById('myDiv2');\n"
            + "    var cs2 = window.getComputedStyle(div2, null);\n"
            + "    log(cs2.width);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div style='width: 111px'>\n"
            + "    <div id='myDiv1'></div>\n"
            + "    <div id='myDiv2' style='display:none'/>\n"
            + "  </div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(content);
    }

    /**
     * Verifies that at least one CSS attribute is correctly inherited by default.
     * Required by the MochiKit tests.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({",", "separate,separate", "collapse,", "collapse,collapse"})
    public void inheritedImplicitly() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><table id='a'><tr id='b'><td>a</td></tr></table><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a = document.getElementById('a');\n"
            + "var b = document.getElementById('b');\n"
            + "var as = a.style;\n"
            + "var bs = b.style;\n"
            + "var acs = window.getComputedStyle(a, null);\n"
            + "var bcs = window.getComputedStyle(b, null);\n"
            + "log(as.borderCollapse + ',' + bs.borderCollapse);\n"
            + "log(acs.borderCollapse + ',' + bcs.borderCollapse);\n"
            + "as.borderCollapse = 'collapse';\n"
            + "log(as.borderCollapse + ',' + bs.borderCollapse);\n"
            + "log(acs.borderCollapse + ',' + bcs.borderCollapse);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that when the class of an ancestor node matters for the effective style,
     * it is recomputed if the class of the ancestor node changes.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({ "underline", "none", "underline"})
    public void changeInParentClassNodeReferencedByRule() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function readDecoration(id) {\n"
            + "  var e = document.getElementById(id);\n"
            + "  var s = window.getComputedStyle(e, null);\n"
            + "  log(s.textDecoration);\n"
            + "}\n"
            + "function test() {\n"
            + "  var fooA = document.getElementById('fooA');\n"
            + "  readDecoration('fooB');\n"
            + "  fooA.setAttribute('class', '');\n"
            + "  readDecoration('fooB');\n"
            + "  fooA.setAttribute('class', 'A');\n"
            + "  readDecoration('fooB');\n"
            + "}\n"
            + "</script>\n"
            + "<style>\n"
            + ".A .B { text-decoration: underline }\n"
            + "</style>\n"
            + "</head><body onload='test()'>\n"
            + "<div class='A' id='fooA'>A\n"
            + "<div class='B' id='fooB'>B</div></div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"200px,400px", "200,400", "200px,400px", "50%,25%", "100,100", "100px,100px"})
    public void widthAndHeightPercentagesAndPx() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div id='d1' style='width:200px;height:400px'><div id='d2' style='width:50%;height:25%'></div></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d1 = document.getElementById('d1');\n"
            + "    var s1 = window.getComputedStyle(d1, null);\n"
            + "    var d2 = document.getElementById('d2');\n"
            + "    var s2 = window.getComputedStyle(d2, null);\n"
            + "    log(d1.style.width + ',' + d1.style.height);\n"
            + "    log(d1.offsetWidth + ',' + d1.offsetHeight);\n"
            + "    log(s1.width + ',' + s1.height);\n"
            + "    log(d2.style.width + ',' + d2.style.height);\n"
            + "    log(d2.offsetWidth + ',' + d2.offsetHeight);\n"
            + "    log(s2.width + ',' + s2.height);\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"10em,20em", "160,320", "160px,320px", "50%,25%", "80,80", "80px,80px"})
    public void widthAndHeightPercentagesAndEm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div id='d1' style='width:10em;height:20em'><div id='d2' style='width:50%;height:25%'></div></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d1 = document.getElementById('d1');\n"
            + "    var s1 = window.getComputedStyle(d1, null);\n"
            + "    var d2 = document.getElementById('d2');\n"
            + "    var s2 = window.getComputedStyle(d2, null);\n"
            + "    log(d1.style.width + ',' + d1.style.height);\n"
            + "    log(d1.offsetWidth + ',' + d1.offsetHeight);\n"
            + "    log(s1.width + ',' + s1.height);\n"
            + "    log(d2.style.width + ',' + d2.style.height);\n"
            + "    log(d2.offsetWidth + ',' + d2.offsetHeight);\n"
            + "    log(s2.width + ',' + s2.height);\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * NullPointerException occurred in offsetX computation in HtmlUnit-2.7-SNAPSHOT (19.01.2010).
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true"})
    public void widthAndHeightPercentagesHTML() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html style='height: 100%'>\n"
            + "<body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var h = document.documentElement;\n"
            + "  log(h.offsetWidth > 0);\n"
            + "  log(h.offsetHeight > 0);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true", "true", "true", "true",
                "true", "true", "true", "true", "false", "false",
                "true", "true", "true", "true"})
    public void widthAndHeightInputElements() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <form id='form'>\n"
            + "    <input id='submit' type='submit'>\n"
            + "    <input id='reset' type='reset'>\n"
            + "    <input id='text' type='text'>\n"
            + "    <input id='password' type='password'>\n"
            + "    <input id='checkbox' type='checkbox'>\n"
            + "    <input id='radio' type='radio'>\n"
            + "    <input id='hidden' type='hidden'>\n"
            + "    <button id='button' type='button'></button>\n"
            + "    <textarea id='myTextarea'></textarea>\n"
            + "  </form>\n"

            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function x(id) {\n"
            + "      var e = document.getElementById(id);\n"
            + "      log(e.offsetWidth > 0);\n"
            + "      log(e.offsetHeight > 0);\n"
            + "    }\n"
            + "  </script>\n"

            + "  <script>\n"
            + "    x('submit');\n"
            + "    x('reset');\n"
            + "    x('text');\n"
            + "    x('password');\n"
            + "    x('checkbox');\n"
            + "    x('radio');\n"
            + "    x('hidden');\n"
            + "    x('button');\n"
            + "    x('myTextarea');\n"
            + "  </script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"4", "7", "16", "16"},
            FF = {"4", "7", "24", "24"},
            FF_ESR = {"4", "7", "24", "24"})
    public void widthAndHeightImageElement() throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("testfiles/4x7.jpg")) {
            final byte[] directBytes = IOUtils.toByteArray(is);
            final URL urlImage = new URL(URL_FIRST, "4x7.jpg");
            getMockWebConnection().setResponse(urlImage, directBytes, 200, "ok", "image/jpg", Collections.emptyList());
        }

        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var myImage = document.getElementById('myImage');\n"
            + "    log(myImage.offsetWidth);\n"
            + "    log(myImage.offsetHeight);\n"

            + "    var myImage = document.getElementById('myImage2');\n"
            + "    log(myImage.offsetWidth);\n"
            + "    log(myImage.offsetHeight);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <img id='myImage' src='4x7.jpg' >\n"
            + "  <img id='myImage2' src='unknown.jpg' >\n"
            + "</body></html>";
        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0"})
    public void widthAndHeightEmptySpanElement() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script id='headScript'>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var headScript = document.getElementById('headScript');\n"
            + "    log(headScript.offsetWidth);\n"
            + "    log(headScript.offsetHeight);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  Ab<span id='mySpan'></span>cD\n"
            + "</body></html>";
        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0", "0", "0", "0", "0"})
    public void widthAndHeightScriptElement() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script id='headScript'>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var headScript = document.getElementById('headScript');\n"
            + "    log(headScript.offsetWidth);\n"
            + "    log(headScript.offsetHeight);\n"

            + "    var bodyScript = document.getElementById('bodyScript');\n"
            + "    log(bodyScript.offsetWidth);\n"
            + "    log(bodyScript.offsetHeight);\n"

            + "    var aroundScript = document.getElementById('aroundScript');\n"
            + "    log(aroundScript.offsetWidth);\n"
            + "    log(aroundScript.offsetHeight);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <script id='bodyScript'>console.log('#');</script>\n"
            + "  <span id='aroundScript'><script>console.log('#');</script></span>\n"
            + "</body></html>";
        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"33", "17", "0", "17"})
    @HtmlUnitNYI(CHROME = {"33", "18", "0", "0"},
            EDGE = {"33", "18", "0", "0"},
            FF = {"33", "18", "0", "0"},
            FF_ESR = {"33", "18", "0", "0"})
    public void widthAndHeightChildDisplayNone() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var outerSpan = document.getElementById('outerSpan');\n"
            + "    log(outerSpan.offsetWidth);\n"
            + "    log(outerSpan.offsetHeight);\n"

            + "    var outerSpanContentInvisible = document.getElementById('outerSpanContentInvisible');\n"
            + "    log(outerSpanContentInvisible.offsetWidth);\n"
            + "    log(outerSpanContentInvisible.offsetHeight);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <span id='outerSpan'><span>ABC</span></span>\n"
            + "  <span id='outerSpanContentInvisible'><span style='display:none'>ABC</span></span>\n"
            + "</body></html>";
        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0"})
    public void widthAndHeightChildDisplayNoneWidth() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var outer = document.getElementById('outer');\n"
            + "    log(outer.offsetWidth);\n"
            + "    log(outer.offsetHeight);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <span id='outer'><span style='display:none; width: 40px'>ABC</span></span>\n"
            + "</body></html>";
        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0"})
    public void widthAndHeightChildDisplayNoneWidthLineBreak() throws Exception {
        //see https://github.com/HtmlUnit/htmlunit/pull/356
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var outer = document.getElementById('outer');\n"
            + "    log(outer.offsetWidth);\n"
            + "    log(outer.offsetHeight);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <span id='outer'>\n"
            + "    <span style='display:none; width: 40px'>ABC</span>\n"
            + "  </span>\n"
            + "</body></html>";
        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", ""})
    public void widthAndHeightDisconnected() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e = document.createElement('div');\n"
            + "      var style = window.getComputedStyle(e, null);\n"
            + "      log(style.width);\n"
            + "      log(style.height);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true", "true", "true", "false"})
    public void widthAutoBody() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      let el = document.body;\n"
                + "      log(el.style.width == 'auto');\n"
                + "      log(el.clientWidth > 100);\n"
                + "      log(el.offsetWidth > 100);\n"

                + "      var style = window.getComputedStyle(el, null);\n"
                + "      log(/\\d+px/.test(style.width));\n"
                + "      log(style.width == 'auto');\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body style='width: auto' onload='test();'>\n"
                + "  <div id='div'></div>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "true", "true", "true", "false"})
    public void widthAutoDiv() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      let el = document.getElementById('div');\n"
                + "      log(el.style.width == 'auto');\n"
                + "      log(el.clientWidth > 100);\n"
                + "      log(el.offsetWidth > 100);\n"

                + "      var style = window.getComputedStyle(el, null);\n"
                + "      log(/\\d+px/.test(style.width));\n"
                + "      log(style.width == 'auto');\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body style='width: auto' onload='test();'>\n"
                + "  <div id='div'></div>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "rgb(0, 0, 255)"})
    @HtmlUnitNYI(CHROME = {"red", "rgb(0, 0, 255)"},
            EDGE = {"red", "rgb(0, 0, 255)"},
            FF = {"red", "rgb(0, 0, 255)"},
            FF_ESR = {"red", "rgb(0, 0, 255)"})
    public void getPropertyValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  try {\n"
            + "    var d = document.getElementById('div1');\n"
            + "    var s = window.getComputedStyle(d, null);\n"
            + "    log(s.getPropertyValue('test'));\n"
            + "    log(s.getPropertyValue('color'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script>\n"
            + "<style>#div1 { test: red }</style>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "<div id='div1' style='color: blue'>foo</div></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"roman", "swiss", "roman"})
    public void handleImportant() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function doTest() {\n"
            + "    alertFF(document.getElementById('div1'));\n"
            + "    alertFF(document.getElementById('div2'));\n"
            + "    alertFF(document.getElementById('div3'));\n"
            + "  }\n"
            + "  function alertFF(e) {\n"
            + "    var s = window.getComputedStyle(e, null);\n"
            + "    log(s.getPropertyValue('font-family'));\n"
            + "  }\n"
            + "</script>\n"
            + "  <style>#div1 { font-family: swiss }</style>\n"
            + "  <style>#div2 { font-family: swiss !important }</style>\n"
            + "  <style>#div3 { font-family: swiss !important }</style>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <div id='div1' style='font-family: roman'>foo</div>\n"
            + "  <div id='div2' style='font-family: roman'>foo</div>\n"
            + "  <div id='div3' style='font-family: roman !important'>foo</div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void offsetHeight_empty_tag() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('div1').offsetHeight);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'/>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void offsetHeight_empty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('div1').offsetHeight);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'></div>\n"
            + "</body></html>";
        loadPage2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void offsetHeight_displayNone() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('div1').offsetHeight);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1' style='display: none'></div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("18")
    public void offsetHeight_with_content() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('div1').offsetHeight);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'>foo</div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("18")
    public void offsetHeight_with_child() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('div1').offsetHeight);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'><div>foo</div></div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("85")
    @HtmlUnitNYI(CHROME = "77",
            EDGE = "77",
            FF = "77",
            FF_ESR = "77")
    public void offsetHeight_with_childHeight() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('div1').offsetHeight);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'><iframe height='77'>foo</iframe></div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    @HtmlUnitNYI(CHROME = {"true", "false"},
            EDGE = {"true", "false"},
            FF = {"true", "false"},
            FF_ESR = {"true", "false"})
    public void offsetHeight_setting_height() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  .height100Percent { height: 100% }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('div1');\n"
            + "    log(div1.offsetHeight == 0);\n"
            + "    div1.className = 'height100Percent';\n"
            + "    log(div1.offsetHeight == 0);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'/>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false"})
    public void offsetHeight_setting_height_quirks() throws Exception {
        final String html =
            "<html><head>\n"
            + "<style>\n"
            + "  .height100Percent { height: 100% }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('div1');\n"
            + "    log(div1.offsetHeight == 0);\n"
            + "    div1.className = 'height100Percent';\n"
            + "    log(div1.offsetHeight == 0);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'/>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "false"},
            FF = {"true", "true"},
            FF_ESR = {"true", "true"})
    @HtmlUnitNYI(FF = {"true", "false"}, FF_ESR = {"true", "false"})
    public void scrollbarWidth() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var scroller = document.createElement('div');\n"
            + "    scroller.style['width'] = '50px';\n"
            + "    scroller.style['height'] = '50px';\n"
            + "    scroller.style['overflow'] = 'scroll';\n"
            + "    log(scroller.offsetWidth - scroller.clientWidth == 0);\n"
            + "    document.body.appendChild(scroller);\n"
            + "    log(scroller.offsetWidth - scroller.clientWidth == 0);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "false"},
            FF = {"true", "true"},
            FF_ESR = {"true", "true"})
    @HtmlUnitNYI(FF = {"true", "false"}, FF_ESR = {"true", "false"})
    public void scrollbarWidthOverflowY() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var scroller = document.createElement('div');\n"
            + "    scroller.style['width'] = '50px';\n"
            + "    scroller.style['height'] = '50px';\n"
            + "    scroller.style['overflowY'] = 'scroll';\n"
            + "    log(scroller.offsetWidth - scroller.clientWidth == 0);\n"
            + "    document.body.appendChild(scroller);\n"
            + "    log(scroller.offsetWidth - scroller.clientWidth == 0);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "false"},
            FF = {"true", "true"},
            FF_ESR = {"true", "true"})
    @HtmlUnitNYI(FF = {"true", "false"}, FF_ESR = {"true", "false"})
    public void scrollbarHeight() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var scroller = document.createElement('div');\n"
            + "    scroller.style['width'] = '50px';\n"
            + "    scroller.style['height'] = '50px';\n"
            + "    scroller.style['overflow'] = 'scroll';\n"
            + "    log(scroller.offsetHeight - scroller.clientHeight == 0);\n"
            + "    document.body.appendChild(scroller);\n"
            + "    log(scroller.offsetHeight - scroller.clientHeight == 0);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true", "false"},
            FF = {"true", "true"},
            FF_ESR = {"true", "true"})
    @HtmlUnitNYI(FF = {"true", "false"}, FF_ESR = {"true", "false"})
    public void scrollbarHeightOverflowX() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var scroller = document.createElement('div');\n"
            + "    scroller.style['width'] = '50px';\n"
            + "    scroller.style['height'] = '50px';\n"
            + "    scroller.style['overflowX'] = 'scroll';\n"
            + "    log(scroller.offsetHeight - scroller.clientHeight == 0);\n"
            + "    document.body.appendChild(scroller);\n"
            + "    log(scroller.offsetHeight - scroller.clientHeight == 0);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "", "", "10", "10", "rgb(0, 128, 0)"})
    public void zIndexComputed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  .abc { z-index: 10; color:green }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('myDiv');\n"
            + "    log(div.style.zIndex);\n"
            + "    log(div.style['z-index']);\n"
            + "    log(div.style.color);\n"
            + "    log(window.getComputedStyle(div, '').zIndex);\n"
            + "    log(window.getComputedStyle(div, '')['z-index']);\n"
            + "    log(window.getComputedStyle(div, '').color);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv' class='abc'></div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0", "0", "0", "", "", "", "", "", "", "", ""})
    public void measureNotAttached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.createElement('div');\n"
            + "    div.style.width = '100px';\n"
            + "    div.style.height = '100px';\n"
            + "    div.style.padding = '2px';\n"
            + "    div.style.margin = '3px';\n"

            + "    log(div.offsetWidth);\n"
            + "    log(div.offsetHeight);\n"
            + "    log(div.clientWidth);\n"
            + "    log(div.clientHeight);\n"

            + "    var style = window.getComputedStyle(div, null);\n"
            + "    log(style.top);\n"
            + "    log(style.width);\n"
            + "    log(style.height);\n"
            + "    log(style.marginRight);\n"
            + "    log(style.display);\n"
            + "    log(style.boxSizing);\n"
            + "    log(style.borderRightWidth);\n"
            + "    log(style.borderLeftWidth);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"104", "104", "104", "104", "auto", "100px", "100px",
             "3px", "block", "content-box", "0px", "0px"})
    public void measureAttached() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.createElement('div');\n"
            + "    document.body.appendChild(div);\n"
            + "    div.style.width = '100px';\n"
            + "    div.style.height = '100px';\n"
            + "    div.style.padding = '2px';\n"
            + "    div.style.margin = '3px';\n"

            + "    log(div.offsetWidth);\n"
            + "    log(div.offsetHeight);\n"
            + "    log(div.clientWidth);\n"
            + "    log(div.clientHeight);\n"

            + "    var style = window.getComputedStyle(div, null);\n"
            + "    log(style.top);\n"
            + "    log(style.width);\n"
            + "    log(style.height);\n"
            + "    log(style.marginRight);\n"
            + "    log(style.display);\n"
            + "    log(style.boxSizing);\n"
            + "    log(style.borderRightWidth);\n"
            + "    log(style.borderLeftWidth);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "", "left", "left", "right", "right"})
    public void cssFloat2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  .abc { float: right }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.createElement('div');\n"
            + "    div.style.float = 'left';\n"
            + "    var style = window.getComputedStyle(div, null);\n"
            + "    log(style.float);\n"
            + "    log(style.cssFloat);\n"
            + "    document.body.appendChild(div);\n"
            + "    log(style.float);\n"
            + "    log(style.cssFloat);\n"
            + "    div = document.getElementById('mydiv');\n"
            + "    style = window.getComputedStyle(div, null);\n"
            + "    log(style.float);\n"
            + "    log(style.cssFloat);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='mydiv' class='abc'></div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void offsetTopTableRows() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <table>\n"
            + "    <tr id='row1'><td>row1</td></tr>\n"
            + "    <tr id='row2'><td>row2</td></tr>\n"
            + "  </table>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var r1 = document.getElementById('row1');\n"
            + "  var r2 = document.getElementById('row2');\n"
            + "  log(r2.offsetTop > r1.offsetTop);\n"
            + "</script>\n"

            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void offsetTopListItems() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <ul>\n"
            + "    <li id='li1'>row1</li>\n"
            + "    <li id='li2'>row2</li>\n"
            + "  </ul>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var li1 = document.getElementById('li1');\n"
            + "  var li2 = document.getElementById('li2');\n"
            + "  log(li2.offsetTop > li1.offsetTop);\n"
            + "</script>\n"

            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void offsetLeftAfterTable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "  <table>\n"
            + "    <tr><td>abcdefghijklmnopqrstuvwxyz</td></tr>\n"
            + "  </table>\n"
            + "  <div id='mydiv'>Heho</div>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d1 = document.getElementById('mydiv');\n"
            + "  log(d1.offsetLeft < 10);\n"
            + "</script>\n"

            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void custom() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  .abc { xyz: 1 }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('mydiv');\n"
            + "    var style = window.getComputedStyle(div, null);\n"
            + "    log(style.xyz);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='mydiv' class='abc'></div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void selector() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.querySelectorAll('div *').length);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='mydiv'>\n"
            + "    <p>p</p>\n"
            + "  </div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"", "0px", "20%", "80px", "25%", "100px"},
            FF = {"", "0px", "20%", "360px", "25%", "100px"},
            FF_ESR = {"", "0px", "20%", "360px", "25%", "100px"})
    @HtmlUnitNYI(FF = {"", "0px", "20%", "80px", "25%", "100px"},
            FF_ESR = {"", "0px", "20%", "80px", "25%", "100px"})
    public void marginLeftRight() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('div1');\n"
            + "    var container = document.createElement('div');\n"
            + "    container.style.width = '400px';\n"
            + "    div1.appendChild(container);\n"
            + "    log(container.style.marginRight);\n"
            + "    log(window.getComputedStyle(container, null).marginRight);\n"
            + "\n"
            + "    var el = document.createElement('div');\n"
            + "    el.style.width = '10%';\n"
            + "    el.style.marginRight = '20%';\n"
            + "    container.appendChild(el);\n"
            + "    log(el.style.marginRight);\n"
            + "    log(window.getComputedStyle(el, null).marginRight);\n"
            + "\n"
            + "    el = document.createElement('div');\n"
            + "    el.style.width = '30%';\n"
            + "    el.style.minWidth = '300px';\n"
            + "    el.style.marginLeft = '25%';\n"
            + "    container.appendChild(el);\n"
            + "    log(el.style.marginLeft);\n"
            + "    log(window.getComputedStyle(el, null).marginLeft);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'></div>\n"
            + "</body></html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "0px", "", "0px", "50%", "100px", "50%", "100px"})
    @HtmlUnitNYI(CHROME = {"", "auto", "", "auto", "50%", "100px", "50%", "100px"},
            EDGE = {"", "auto", "", "auto", "50%", "100px", "50%", "100px"},
            FF = {"", "auto", "", "auto", "50%", "100px", "50%", "100px"},
            FF_ESR = {"", "auto", "", "auto", "50%", "100px", "50%", "100px"})
    public void topLeft() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('div1');\n"
            + "    var parent = document.createElement('div');\n"
            + "    parent.style = 'position: relative; width: 200px; height: 200px; margin: 0; padding: 0;"
            + " border-width: 0';\n"
            + "    div1.appendChild(parent);\n"
            + "\n"
            + "    var div = document.createElement('div');\n"
            + "    div.style = 'position: absolute; width: 20px; height: 20px; top: 50%; left: 50%';\n"
            + "    parent.appendChild(div);\n"
            + "\n"
            + "    log(parent.style.top);\n"
            + "    log(window.getComputedStyle(parent, null).top);\n"
            + "    log(parent.style.left);\n"
            + "    log(window.getComputedStyle(parent, null).left);\n"
            + "    log(div.style.top);\n"
            + "    log(window.getComputedStyle(div, null).top);\n"
            + "    log(div.style.left);\n"
            + "    log(window.getComputedStyle(div, null).left);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'></div>\n"
            + "</body></html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"10", "0"})
    public void borderBoxAffectsOffsetWidth() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('div1');\n"
            + "    var empty = getOffsetWidth('width: 300px; height: 300px;');\n"
            + "    var marginAndPadding = getOffsetWidth('width: 300px; height: 300px; margin: 3px; padding: 5px;');\n"
            + "    var withBorderBox = getOffsetWidth('width: 300px; height: 300px; margin: 3px; padding: 5px;"
            + " box-sizing: border-box;');\n"
            + "    log(marginAndPadding - empty);\n"
            + "    log(withBorderBox - empty);\n"
            + "  }\n"
            + "  function getOffsetWidth(style) {\n"
            + "    var d = document.createElement('div');\n"
            + "    d.appendChild(document.createTextNode('test'));\n"
            + "    d.style = style;\n"
            + "    div1.appendChild(d);\n"
            + "    var offsetWidth = d.offsetWidth;\n"
            + "    div1.removeChild(d);\n"
            + "    return offsetWidth;\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'></div>\n"
            + "</body>\n"
            + "</html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"10", "0"})
    public void borderBoxAffectsOffsetHeight() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div1 = document.getElementById('div1');\n"

            + "    var empty = getOffsetHeight('width: 300px; height: 300px;');\n"
            + "    var marginAndPadding = getOffsetHeight('width: 300px; height: 300px; margin: 3px; padding: 5px;');\n"
            + "    var withBorderBox = getOffsetHeight('width: 300px; height: 300px; margin: 3px; padding: 5px;"
                                                            + " box-sizing: border-box;');\n"
            + "    log(marginAndPadding - empty);\n"
            + "    log(withBorderBox - empty);\n"
            + "  }\n"
            + "  function getOffsetHeight(style) {\n"
            + "    var d = document.createElement('div');\n"
            + "    d.appendChild(document.createTextNode('test'));\n"
            + "    d.style = style;\n"
            + "    div1.appendChild(d);\n"
            + "    var offsetHeight = d.offsetHeight;\n"
            + "    div1.removeChild(d);\n"
            + "    return offsetHeight;\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'></div>\n"
            + "</body>\n"
            + "</html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("10")
    public void offsetWidthWithDisplayInline() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function test() {\n"
            + LOG_TITLE_FUNCTION
            + "    var div = document.createElement('div');\n"
            + "    document.body.appendChild(div);\n"
            + "    div.style.cssText = 'display: inline; margin:0; border: 0; padding: 5px; width: 7px';\n"
            + "    log(div.offsetWidth);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("100")
    public void borderBoxAffectsOffsetWidth2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var divNormal = document.createElement('div');\n"
            + "    divNormal.style = 'box-sizing: border-box; width: 100px; height: 100px; border: 10px solid white;"
            + " padding: 2px; margin: 3px';\n"
            + "    document.body.appendChild(divNormal);\n"
            + "\n"
            + "   if (window.navigator.userAgent.indexOf('Trident/') == -1) {\n"
            + "     log(divNormal.offsetWidth);\n"
            + "   } else {\n"
            + "     log(divNormal.offsetWidth == window.innerWidth - 16);\n"
            + "   }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("100")
    public void borderBoxAffectsOffsetHeight2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var divNormal = document.createElement('div');\n"
            + "    divNormal.style = 'box-sizing: border-box; width: 100px; height: 100px; border: 10px solid white;"
            + " padding: 2px; margin: 3px';\n"
            + "    document.body.appendChild(divNormal);\n"
            + "\n"
            + "   if (window.navigator.userAgent.indexOf('Trident/') == -1) {\n"
            + "     log(divNormal.offsetHeight);\n"
            + "   } else {\n"
            + "     log(divNormal.offsetHeight);\n"
            + "   }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"8px", "0", "16"})
    public void bodyOffsetWidth() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var win = window.innerWidth;\n"
            + "    var html = document.documentElement.offsetWidth;\n"
            + "    var body = document.body.offsetWidth;\n"
            + "    log(window.getComputedStyle(document.body, null).margin);\n"
            + "    log(win - html);\n"
            + "    log(win - body);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "24"})
    @HtmlUnitNYI(CHROME = {"0", "18"},
            EDGE = {"0", "18"},
            FF = {"0", "18"},
            FF_ESR = {"0", "18"})
    public void offsetHeightTable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var table = document.createElement('table');\n"
            + "    table.style.fontSize = '16px';\n"
            + "    document.getElementById('myDiv').appendChild(table);\n"
            + "    log(table.offsetHeight);\n"
            + "\n"
            + "    var tr = document.createElement('tr');\n"
            + "    table.appendChild(tr);\n"
            + "    var td = document.createElement('td');\n"
            + "    tr.appendChild(td);\n"
            + "    td.appendChild(document.createTextNode('DATA'));\n"
            + "    log(table.offsetHeight);\n"
            + "  }\n"
            + "</script>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'></div>\n"
            + "</body></html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"18px", "18px"})
    public void height() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <style>\n"
            + "    .autoheight {\n"
            + "      height: auto;\n"
            + "    }\n"
            + "  </style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('myDiv');\n"
            + "    var style = window.getComputedStyle(div, null);\n"
            + "    log(style.height);\n"
            + "    div.className = 'autoheight';\n"
            + "    log(style.height);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>A</div>\n"
            + "</body></html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"18", "18px", "36", "36px", "54", "54px"})
    public void heightManyLines() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('test1');\n"
            + "    log(div.offsetHeight);\n"
            + "    log(window.getComputedStyle(div, null).height);\n"
            + "    div = document.getElementById('test2');\n"
            + "    log(div.offsetHeight);\n"
            + "    log(window.getComputedStyle(div, null).height);\n"
            + "    div = document.getElementById('test3');\n"
            + "    log(div.offsetHeight);\n"
            + "    log(window.getComputedStyle(div, null).height);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id=\"test1\">This is a long string of text.</div>\n"
            + "  <div id=\"test2\">This is a long string of text.<br>Some more text<br></div>\n"
            + "  <div id=\"test3\">This is a long string of text.<br>Some more text<br>and some more...</div>\n"
            + "</body></html>\n";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "0 0",
            CHROME = "0 15",
            EDGE = "0 15")
    @HtmlUnitNYI(CHROME = "0 0",
            EDGE = "0 0")
    public void iFrameInnerWidth() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "  function test() {\n"
            + "    var iframe = document.createElement('iframe');\n"
            + "    document.body.appendChild(iframe);\n"
            + "    iframe.style.cssText = 'width: 500px; height: 500px;';\n"
            + "    iframe.contentWindow.location = 'test2.html';\n"
            + "    var win = iframe.contentWindow;\n"
            + "    document.title += ' ' + (win.innerWidth - win.document.documentElement.clientWidth);\n"
            + "    iframe.onload = function() {\n"
            + "      document.title += ' ' + (win.innerWidth - win.document.documentElement.clientWidth);\n"
            + "    }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>\n";
        getMockWebConnection().setDefaultResponse(DOCTYPE_HTML
                + "<html><head>\n"
                + "<style>\n"
                + "  body {\n"
                + "    width: 600px;\n"
                + "    height: 600px;\n"
                + "  }\n"
                + "</style>\n"
                + "</head>\n"
                + "<body></body>\n"
                + "</html>");

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({ "", "auto" })
    public void getHeightInvisible() throws Exception {
        final String html = DOCTYPE_HTML
              + "<html><head>\n"
              + "<script>\n"
              + LOG_TITLE_FUNCTION
              + "  function test() {\n"
              + "    var node = document.getElementById('outer');\n"
              + "    var style = node.style;\n"
              + "    log(style.height);\n"
              + "    var style = window.getComputedStyle(node, null);\n"
              + "    log(style.height);\n" + "  }\n"
              + "</script>\n"
              + "</head>\n"
              + "<body onload='test()'>\n"
              + "  <div id='outer' style='display: none'>\n"
              + "    <div>line 1</div>\n"
              + "    <div>line 2</div>\n"
              + "  </div>\n"
              + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * For ::before and ::after 'content: normal' computes to 'none';
     * only real elements report 'normal'.
     * html2canvas relies on this to skip pseudo elements without content.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"normal", "none", "none", "none", "none", "normal"})
    public void pseudoBeforeAfterWithoutContent() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var node = document.getElementById('myDiv');\n"
                + "    log(window.getComputedStyle(node).content);\n"
                + "    log(window.getComputedStyle(node, ':before').content);\n"
                + "    log(window.getComputedStyle(node, '::before').content);\n"
                + "    log(window.getComputedStyle(node, ':after').content);\n"
                + "    log(window.getComputedStyle(node, '::after').content);\n"
                + "    log(window.getComputedStyle(node, null).content);\n"
                + "  }\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "  <div id='myDiv'>Test</div>\n"
                + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"\"@\"", "\"@\"", "\"@\"", "\"#\"", "\"#\"", "\"#\""},
            FF = {"\"@\"", "normal", "\"@\"", "\"#\"", "normal", "\"#\""},
            FF_ESR = {"\"@\"", "normal", "\"@\"", "\"#\"", "normal", "\"#\""})
    public void pseudoBefore() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<style type='text/css'>\n"
                + "  /* <![CDATA[ */\n"
                + "  #myDiv:before { content: '@' }\n"
                + "  #myDiv2::before { content: '#' }\n"
                + "  /* ]]> */\n"
                + "</style>\n"
              + "<script>\n"
              + LOG_TITLE_FUNCTION
              + "  function test() {\n"
              + "    var node = document.getElementById('myDiv');\n"
              + "    var style = window.getComputedStyle(node, ':before');\n"
              + "    log(style.content);\n"
              + "    var style = window.getComputedStyle(node, 'before');\n"
              + "    log(style.content);\n"
              + "    var style = window.getComputedStyle(node, '::before');\n"
              + "    log(style.content);\n"

              + "    node = document.getElementById('myDiv2');\n"
              + "    var style = window.getComputedStyle(node, ':before');\n"
              + "    log(style.content);\n"
              + "    var style = window.getComputedStyle(node, 'before');\n"
              + "    log(style.content);\n"
              + "    var style = window.getComputedStyle(node, '::before');\n"
              + "    log(style.content);\n"
              + "  }\n"
              + "</script>\n"
              + "</head>\n"
              + "<body onload='test()'>\n"
              + "  <div id='myDiv' >Test</div>\n"
              + "  <div id='myDiv2' >Test</div>\n"
              + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void calculateContentHeightAfterSVG() throws Exception {
        final String html = DOCTYPE_HTML
                    + "<html><body>\n"
                    + "<svg/>\n"
                    + "<img />\n"
                    + "<textarea id='myTextarea' cols='120' rows='20'></textarea>\n"
                    + "<script>\n"
                    + LOG_TITLE_FUNCTION
                    + "  log(document.body.offsetHeight > 10);\n"
                    + "</script>\n"
                    + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("131")
    public void combineStyles() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<style type='text/css'>\n"
            + "  div { margin: 10px 20px 30px 40px; }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('div1');\n"
            + "    var left = div.style.marginLeft;\n" // force the resolution
            + "    log(div.offsetLeft);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1' style='margin-left: 123px'></div>\n"
            + "</body></html>\n";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("48")
    public void combineStylesImportant() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<style type='text/css'>\n"
            + "  div { margin: 10px 20px 30px 40px !important; }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('div1');\n"
            + "    var left = div.style.marginLeft;\n" // force the resolution
            + "    log(div.offsetLeft);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1' style='margin-left: 123px'></div>\n"
            + "</body></html>\n";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("23")
    public void combineStylesBrowserDefaults() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<style type='text/css'>\n"
            + "  body { margin: 3px; }\n"
            + "  div { margin: 20px; }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var div = document.getElementById('div1');\n"
            + "    var left = div.style.marginLeft;\n" // force the resolution
            + "    log(div.offsetLeft);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div1'></div>\n"
            + "</body></html>\n";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void boundingClientRectIgnoreSiblingWhitespace() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<table>\n"
            + "<tr>\n"
            + "  <td>  \n\t    <div id='a'>a</div></td>\n"
            + "</tr>\n"
            + "</table>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var e = document.getElementById('a');\n"
            + "  log(e.getBoundingClientRect().left < 12);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void boundingClientRectTopOnlyHasToTakeCareOfPreviousBlockSibling() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div style='height: 100'>100</div>\n"
            + "<span style='height: 200'>200</span>\n"
            + "<span id='tester'>tester</span>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var e = document.getElementById('tester');\n"
            + "  log(e.getBoundingClientRect().top < 120);\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * See https://github.com/HtmlUnit/htmlunit/issues/173.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void offsetLeft() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body style='padding:'>\n"
            + "  <div id='mydiv' >Heho</div>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d1 = document.getElementById('mydiv');\n"
            + "  log(d1.offsetLeft < 10);\n"
            + "</script>\n"

            + "</body>\n"
            + "</html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({",", "0,0", "auto,auto"})
    public void scriptWidthAndHeight() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<script id='e1'>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e1 = document.getElementById('e1');\n"
            + "    var s1 = window.getComputedStyle(e1, null);\n"
            + "    log(e1.style.width + ',' + e1.style.height);\n"
            + "    log(e1.offsetWidth + ',' + e1.offsetHeight);\n"
            + "    log(s1.width + ',' + s1.height);\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("40")
    public void widthBlockElements() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var myDiv = document.getElementById('myDiv');\n"
            + "    log(myDiv.offsetWidth);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<div style='display: inline-block'>\n"
            + "  <div id='myDiv'>\n"
            + "    <div style='width: 40px'>\n"
            + "    </div>\n"
            + "  </div>\n"
            + "</div>";

        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Alerts("0")
    @Test
    public void widthEmptyInlineContent() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var myDiv = document.getElementById('myDiv');\n"
            + "    log(myDiv.offsetWidth);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<div id='myDiv' style='display: inline-block'>\n"
            + "  <div style='display: none; width: 40px'>hidden elements should have zero width</div>\n"
            + "  <script>console.log('script elements should have zero width')</script>\n"
            + "</div></body></html>";

        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("55")
    public void widthExplicitInlineContent() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var myDiv = document.getElementById('myDiv');\n"
            + "    log(myDiv.offsetWidth);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<div id='myDiv' style='display: inline-block'>\n"
            + "  <div style='width: 55px'>"
            + "    <div style='width: 40px'></div>\n"
            + "  </div>"
            + "</div>";

        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("55")
    public void widthWhitespaceBetweenTags() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var myDiv = document.getElementById('myDiv');\n"
            + "    log(myDiv.offsetWidth);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<div id='myDiv' style='display: inline-block'>\n      "
            + "  <div style='width: 55px'></div>     "
            + "    </div>";

        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void widthWhitespaceSequence() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var myDiv = document.getElementById('myDiv');\n"
            + "    log(myDiv.offsetWidth < 100);\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "<div id='myDiv' style='display: inline-block; font-size: 14px'>\n"
            // browsers usually trim leading/trailing whitespace sequences,
            // and replace mid-text whitespace them with a single space
            + "    Hello World          "
            + "</div>";
        loadPageVerifyTitle2(content);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0")
    public void getOffsetHeightInvalidSelector() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<style>\n"
            + "  *:not(:invalid-pseudo) { background-color: #FFFFFF; }\n"
            + "</style>\n"

            + "<div id='myDiv'></div>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.getElementById('myDiv');\n"
            + "  var offHeight = div.offsetHeight;\n"
            + "  log(offHeight);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"function values() { [native code] }", "no for..of", "true"})
    public void iterator() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "</head>\n"
                + "<script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    var style = window.getComputedStyle(document.body, null);\n"

                + "    if (typeof Symbol != 'undefined') {\n"
                + "      log(style[Symbol.iterator]);\n"
                + "    }\n"

                + "    if (!style.forEach) {\n"
                + "      log('no for..of');\n"
                + "    }\n"

                + "    if (typeof Symbol === 'undefined') {\n"
                + "      return;\n"
                + "    }\n"

                + "    var count = 0;\n"
                + "    for (var i of style) {\n"
                + "      count++;\n"
                + "    }\n"
                + "    log(count > 0);"
                + "  }\n"
                + "</script>\n"
                + "</head><body onload='test()' style='display: inline'>\n"
                + "  <div></div>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("none")
    public void hidden() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<p id='p1' hidden>p1</p>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var p1 = document.getElementById('p1');\n"
            + "var style = document.defaultView.getComputedStyle(p1, null);\n"
            + "log(style.display);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("none")
    public void insideHidden() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<p hidden>\n"
            + "  <p id='p1' hidden>p1</p>\n"
            + "</p>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var p1 = document.getElementById('p1');\n"
            + "var style = document.defaultView.getComputedStyle(p1, null);\n"
            + "log(style.display);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0s")
    public void animationDuration() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<div id='myDiv'>HtmlUnit</div>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.getElementById('myDiv');\n"
            + "  var decl = window.getComputedStyle(div, null);\n"
            + "  log(decl.animationDuration);\n"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0px", "0px", "18px", "18px", "auto", "auto"})
    public void blockSize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('myDivEmpty');\n"
            + "    var style = window.getComputedStyle(d, null);\n"
            + "    log(style['blockSize']);\n"
            + "    log(style.blockSize);\n"

            + "    d = document.getElementById('myDivText');\n"
            + "    style = window.getComputedStyle(d, null);\n"
            + "    log(style['blockSize']);\n"
            + "    log(style.blockSize);\n"

            + "    d = document.getElementById('myDivNone');\n"
            + "    style = window.getComputedStyle(d, null);\n"
            + "    log(style['blockSize']);\n"
            + "    log(style.blockSize);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDivEmpty'></div>\n"
            + "  <div id='myDivText'>HtmlUnit</div>\n"
            + "  <div id='myDivNone' style='display: none'>A<br>B</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("7")
    public void unitPx() throws Exception {
        width("7px");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("112")
    public void unitEm() throws Exception {
        width("7em");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "87",
            EDGE = "86")
    @HtmlUnitNYI(CHROME = "88",
            EDGE = "88",
            FF = "88",
            FF_ESR = "88")
    public void unitPercent() throws Exception {
        width("7%");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("50")
    @HtmlUnitNYI(CHROME = "56",
            EDGE = "56",
            FF = "56",
            FF_ESR = "56")
    public void unitEx() throws Exception {
        width("7ex");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("56")
    public void unitCh() throws Exception {
        width("7ch");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "88",
            EDGE = "87")
    @HtmlUnitNYI(CHROME = "84",
            EDGE = "84",
            FF = "84",
            FF_ESR = "84")
    public void unitVw() throws Exception {
        width("7vw");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "43",
            EDGE = "44",
            FF = "47",
            FF_ESR = "47")
    @HtmlUnitNYI(CHROME = "42",
            EDGE = "42",
            FF = "42",
            FF_ESR = "42")
    public void unitVh() throws Exception {
        width("7vh");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "43",
            EDGE = "44",
            FF = "47",
            FF_ESR = "47")
    @HtmlUnitNYI(CHROME = "42",
            EDGE = "42",
            FF = "42",
            FF_ESR = "42")
    public void unitVmin() throws Exception {
        width("7vmin");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "88",
            EDGE = "87")
    @HtmlUnitNYI(CHROME = "84",
            EDGE = "84",
            FF = "84",
            FF_ESR = "84")
    public void unitVmax() throws Exception {
        width("7vmax");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "88",
            EDGE = "87")
    @HtmlUnitNYI(CHROME = "84",
            EDGE = "84",
            FF = "84",
            FF_ESR = "84")
    public void unitDvw() throws Exception {
        width("7dvw");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "43",
            EDGE = "44",
            FF = "47",
            FF_ESR = "47")
    @HtmlUnitNYI(CHROME = "42",
            EDGE = "42",
            FF = "42",
            FF_ESR = "42")
    public void unitDvh() throws Exception {
        width("7dvh");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "43",
            EDGE = "44",
            FF = "47",
            FF_ESR = "47")
    @HtmlUnitNYI(CHROME = "42",
            EDGE = "42",
            FF = "42",
            FF_ESR = "42")
    public void unitDvmin() throws Exception {
        width("7dvmin");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "88",
            EDGE = "87")
    @HtmlUnitNYI(CHROME = "84",
            EDGE = "84",
            FF = "84",
            FF_ESR = "84")
    public void unitDvmax() throws Exception {
        width("7dvmax");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "88",
            EDGE = "87")
    @HtmlUnitNYI(CHROME = "84",
            EDGE = "84",
            FF = "84",
            FF_ESR = "84")
    public void unitLvw() throws Exception {
        width("7lvw");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "43",
            EDGE = "44",
            FF = "47",
            FF_ESR = "47")
    @HtmlUnitNYI(CHROME = "42",
            EDGE = "42",
            FF = "42",
            FF_ESR = "42")
    public void unitLvh() throws Exception {
        width("7lvh");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "43",
            EDGE = "44",
            FF = "47",
            FF_ESR = "47")
    @HtmlUnitNYI(CHROME = "42",
            EDGE = "42",
            FF = "42",
            FF_ESR = "42")
    public void unitLvmin() throws Exception {
        width("7lvmin");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "88",
            EDGE = "87")
    @HtmlUnitNYI(CHROME = "84",
            EDGE = "84",
            FF = "84",
            FF_ESR = "84")
    public void unitLvmax() throws Exception {
        width("7lvmax");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "88",
            EDGE = "87")
    @HtmlUnitNYI(CHROME = "84",
            EDGE = "84",
            FF = "84",
            FF_ESR = "84")
    public void unitSvw() throws Exception {
        width("7svw");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "43",
            EDGE = "44",
            FF = "47",
            FF_ESR = "47")
    @HtmlUnitNYI(CHROME = "42",
            EDGE = "42",
            FF = "42",
            FF_ESR = "42")
    public void unitSvh() throws Exception {
        width("7svh");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(CHROME = "43",
            EDGE = "44",
            FF = "47",
            FF_ESR = "47")
    @HtmlUnitNYI(CHROME = "42",
            EDGE = "42",
            FF = "42",
            FF_ESR = "42")
    public void unitSvmin() throws Exception {
        width("7svmin");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "88",
            EDGE = "87")
    @HtmlUnitNYI(CHROME = "84",
            EDGE = "84",
            FF = "84",
            FF_ESR = "84")
    public void unitSvmax() throws Exception {
        width("7svmax");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("112")
    public void unitRem() throws Exception {
        width("7rem");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("26")
    @HtmlUnitNYI(CHROME = "28",
            EDGE = "28",
            FF = "28",
            FF_ESR = "28")
    public void unitMm() throws Exception {
        width("7mm");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("265")
    @HtmlUnitNYI(CHROME = "266",
            EDGE = "266",
            FF = "266",
            FF_ESR = "266")
    public void unitCm() throws Exception {
        width("7cm");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("7")
    public void unitQ() throws Exception {
        width("7Q");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("9")
    @HtmlUnitNYI(CHROME = "14",
            EDGE = "14",
            FF = "14",
            FF_ESR = "14")
    public void unitPt() throws Exception {
        width("7pt");
    }

    private void width(final String cssWidth) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('myDiv');\n"
            + "    log(d.clientWidth);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv' style='width: " + cssWidth + ";'></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The hidden attribute works like a default style 'display: none';
     * an explicit display style (inline or from a style sheet) overrides it.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"none", "block", "inline", "none", "inline", "block", "block", "block", "none"})
    public void displayHiddenAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<style>\n"
            + "  .inline { display: inline; }\n"
            + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function display(id) {\n"
            + "    log(window.getComputedStyle(document.getElementById(id), null).display);\n"
            + "  }\n"
            + "  function test() {\n"
            + "    display('d1');\n"
            + "    display('d2');\n"
            + "    display('d3');\n"
            + "    display('d4');\n"
            + "    display('d5c');\n"

            + "    document.getElementById('d1').hidden = false;\n"
            + "    display('d1');\n"

            + "    document.getElementById('d6').hidden = true;\n"
            + "    display('d6');\n"

            + "    document.getElementById('d7').removeAttribute('hidden');\n"
            + "    display('d7');\n"

            + "    document.getElementById('d8').hidden = true;\n"
            + "    display('d8');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='d1' hidden>a</div>\n"
            + "  <div id='d2' hidden style='display: block'>b</div>\n"
            + "  <span id='d3' hidden class='inline'>c</span>\n"
            + "  <div id='d4' hidden style='display: none'>d</div>\n"
            + "  <div id='d5' hidden><span id='d5c'>e</span></div>\n"
            + "  <div id='d6' style='display: block'>f</div>\n"
            + "  <div id='d7' hidden>g</div>\n"
            + "  <div id='d8'>h</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The layout (size of the content) does not depend on the visibility checks done by WebDriver;
     * elements outside of the viewport, transparent elements and elements inside of a
     * container without height still have the size of their content.
     * (see JQuery1x11x3Test.effects__CSS_Auto_to_show(), the qunit-fixture is offscreen)
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true", "true", "true"})
    public void contentSizeOfInvisibleElements() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var ids = ['offscreen', 'transparent', 'zerosize'];\n"
            + "  for (var i = 0; i < ids.length; i++) {\n"
            + "    var e = document.getElementById(ids[i] + 'Block');\n"
            + "    var h = e.offsetHeight;\n"
            + "    e.innerHTML += '<br>more text<br>and more';\n"
            + "    log(e.offsetHeight > h);\n"
            + "    log(document.getElementById(ids[i] + 'Abs').offsetWidth > 0);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<div style='position: absolute; left: -10000px; top: -10000px; width: 1000px; height: 1000px'>\n"
            + "  <div id='offscreenBlock'>abc</div><span id='offscreenAbs' style='position: absolute'>abc</span>\n"
            + "</div>\n"
            + "<div style='opacity: 0'>\n"
            + "  <div id='transparentBlock'>abc</div><span id='transparentAbs' style='position: absolute'>abc</span>\n"
            + "</div>\n"
            + "<div style='height: 0; overflow: hidden'>\n"
            + "  <div id='zerosizeBlock'>abc</div><span id='zerosizeAbs' style='position: absolute'>abc</span>\n"
            + "</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for issue #363: width calculated with calc() from a style sheet.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "300", "300", "300px"})
    public void widthCalcIssue363() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #outer { width: 500px; }\n"
            + "  #partial { width: calc(100% - 200px); }\n"
            + "</style>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<div id='outer'><div id='partial'>abc</div></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('partial');\n"
            + "    log(d.style.width);\n"
            + "    log(d.offsetWidth);\n"
            + "    log(d.clientWidth);\n"
            + "    log(window.getComputedStyle(d, null).width);\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(100% - 200px),calc(50% + 10px)", "300,210", "300px,210px"})
    public void widthCalcInlineStyle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div style='width: 500px; height: 400px'>\n"
            + "  <div id='d' style='width: calc(100% - 200px); height: calc(50% + 10px)'></div>\n"
            + "</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    var s = window.getComputedStyle(d, null);\n"
            + "    log(d.style.width + ',' + d.style.height);\n"
            + "    log(d.offsetWidth + ',' + d.offsetHeight);\n"
            + "    log(s.width + ',' + s.height);\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(100% - 200px),calc(50% + 10px)", "300,210", "300px,210px"})
    public void calcPercentAndPx() throws Exception {
        calc("calc(100% - 200px)", "calc(50% + 10px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(150px),calc(150px)", "150,150", "150px,150px"})
    @HtmlUnitNYI(CHROME = {"calc(100px + 50px),calc(200px - 50px)", "150,150", "150px,150px"},
            EDGE = {"calc(100px + 50px),calc(200px - 50px)", "150,150", "150px,150px"},
            FF = {"calc(100px + 50px),calc(200px - 50px)", "150,150", "150px,150px"},
            FF_ESR = {"calc(100px + 50px),calc(200px - 50px)", "150,150", "150px,150px"})
    public void calcPxOnly() throws Exception {
        calc("calc(100px + 50px)", "calc(200px - 50px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(100px),calc(100px)", "100,100", "100px,100px"})
    @HtmlUnitNYI(CHROME = {"calc(2 * 50px),calc(300px / 3)", "100,100", "100px,100px"},
            EDGE = {"calc(2 * 50px),calc(300px / 3)", "100,100", "100px,100px"},
            FF = {"calc(2 * 50px),calc(300px / 3)", "100,100", "100px,100px"},
            FF_ESR = {"calc(2 * 50px),calc(300px / 3)", "100,100", "100px,100px"})
    public void calcMultiplyDivide() throws Exception {
        calc("calc(2 * 50px)", "calc(300px / 3)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(75%),calc(25%)", "375,100", "375px,100px"})
    @HtmlUnitNYI(CHROME = {"calc(50% * 1.5),calc(100% / 4)", "375,100", "375px,100px"},
            EDGE = {"calc(50% * 1.5),calc(100% / 4)", "375,100", "375px,100px"},
            FF = {"calc(50% * 1.5),calc(100% / 4)", "375,100", "375px,100px"},
            FF_ESR = {"calc(50% * 1.5),calc(100% / 4)", "375,100", "375px,100px"})
    public void calcPercentMultiply() throws Exception {
        calc("calc(50% * 1.5)", "calc(100% / 4)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(100% - 40px),calc(50% - 50px)", "460,150", "460px,150px"})
    @HtmlUnitNYI(CHROME = {"calc(100% - (20px * 2)),calc((100% - 100px) / 2)", "460,150", "460px,150px"},
            EDGE = {"calc(100% - (20px * 2)),calc((100% - 100px) / 2)", "460,150", "460px,150px"},
            FF = {"calc(100% - (20px * 2)),calc((100% - 100px) / 2)", "460,150", "460px,150px"},
            FF_ESR = {"calc(100% - (20px * 2)),calc((100% - 100px) / 2)", "460,150", "460px,150px"})
    public void calcNested() throws Exception {
        calc("calc(100% - calc(20px * 2))", "calc((100% - 100px) / 2)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(10em - 10px),calc(10% + 5em)", "150,120", "150px,120px"})
    @HtmlUnitNYI(CHROME = {"calc(10em - 10px),calc(5em + 10%)", "150,120", "150px,120px"},
            EDGE = {"calc(10em - 10px),calc(5em + 10%)", "150,120", "150px,120px"},
            FF = {"calc(10em - 10px),calc(5em + 10%)", "150,120", "150px,120px"},
            FF_ESR = {"calc(10em - 10px),calc(5em + 10%)", "150,120", "150px,120px"})
    public void calcEm() throws Exception {
        calc("calc(10em - 10px)", "calc(5em + 10%)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(-100px),calc(10% - 100px)", "0,0", "0px,0px"})
    @HtmlUnitNYI(CHROME = {"calc(100px - 200px),calc(10% - 100px)", "0,0", "0px,0px"},
            EDGE = {"calc(100px - 200px),calc(10% - 100px)", "0,0", "0px,0px"},
            FF = {"calc(100px - 200px),calc(10% - 100px)", "0,0", "0px,0px"},
            FF_ESR = {"calc(100px - 200px),calc(10% - 100px)", "0,0", "0px,0px"})
    public void calcNegativeResult() throws Exception {
        calc("calc(100px - 200px)", "calc(10% - 100px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"calc(100% - 200px),calc(50% + 10px)", "300,210", "300px,210px"})
    public void calcUpperCase() throws Exception {
        calc("CALC(100% - 200px)", "Calc(50% + 10px)");
    }

    /**
     * The operators + and - have to be surrounded by whitespace.
     * HtmlUnit uses the window width as computed width of elements with width auto.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({",", "500,0", "500px,0px"})
    @HtmlUnitNYI(CHROME = {",", "500,0", "1256px,0px"},
            EDGE = {",", "500,0", "1256px,0px"},
            FF = {",", "500,0", "1256px,0px"},
            FF_ESR = {",", "500,0", "1256px,0px"})
    public void calcInvalid() throws Exception {
        calc("calc(100%-200px)", "calc(100px +)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"min(100%, 200px),max(50%, 300px)", "200,300", "200px,300px"})
    public void calcMinMax() throws Exception {
        calc("min(100%, 200px)", "max(50%, 300px)");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"clamp(100px, 50%, 200px),clamp(100px, 10%, 200px)", "200,100", "200px,100px"})
    public void calcClamp() throws Exception {
        calc("clamp(100px, 50%, 200px)", "clamp(100px, 10%, 200px)");
    }

    /**
     * Uses the width and height of the inner div of a 500px x 400px outer div
     * and logs the values from the style sheet, the offset values and the computed values.
     *
     * @param width the width declaration of the inner div
     * @param height the height declaration of the inner div
     * @throws Exception if an error occurs
     */
    private void calc(final String width, final String height) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  #outer { width: 500px; height: 400px; }\n"
            + "  #inner { width: " + width + "; height: " + height + "; }\n"
            + "</style>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<div id='outer'><div id='inner'></div></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var rule = document.styleSheets[0].cssRules[1];\n"
            + "    log(rule.style.width + ',' + rule.style.height);\n"
            + "    var d = document.getElementById('inner');\n"
            + "    log(d.offsetWidth + ',' + d.offsetHeight);\n"
            + "    var s = window.getComputedStyle(d, null);\n"
            + "    log(s.width + ',' + s.height);\n"
            + "  }\n"
            + "</script>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * A style element added (and removed) after the computed style was used.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(255, 0, 0)", "rgb(0, 0, 0)"})
    public void styleElementAddedAndRemoved() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<div id='d'>d</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  log(window.getComputedStyle(d).color);\n"
            + "  var s = document.createElement('style');\n"
            + "  s.textContent = '#d { color: red; }';\n"
            + "  document.head.appendChild(s);\n"
            + "  log(window.getComputedStyle(d).color);\n"
            + "  s.parentNode.removeChild(s);\n"
            + "  log(window.getComputedStyle(d).color);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A style element moved into the document from a detached tree.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(0, 0, 0)", "rgb(0, 128, 0)"})
    public void styleElementFromDetachedTree() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<div id='d'>d</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d = document.getElementById('d');\n"
            + "  log(window.getComputedStyle(d).color);\n"
            + "  var container = document.createElement('div');\n"
            + "  container.innerHTML = '<style>#d { color: green; }</style>';\n"
            + "  log(window.getComputedStyle(d).color);\n"
            + "  document.body.appendChild(container);\n"
            + "  log(window.getComputedStyle(d).color);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The computed styles of many elements are cached; a change of a sibling
     * has to update the styles depending on the sibling.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(255, 0, 0)", "rgb(255, 0, 0)", "rgb(0, 0, 255)", "rgb(0, 0, 0)"})
    public void bigCacheSiblingChanged() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  .x + div { color: red; }\n"
            + "  .y div { color: blue; }\n"
            + "</style>\n"
            + "</head>\n"
            + "<body>\n"
            + "<div id='container'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var container = document.getElementById('container');\n"
            + "  for (var i = 0; i < 200; i++) {\n"
            + "    var div = document.createElement('div');\n"
            + "    div.id = 'd' + i;\n"
            + "    div.appendChild(document.createElement('div'));\n"
            + "    container.appendChild(div);\n"
            + "  }\n"
            // fill the cache
            + "  var all = document.getElementsByTagName('div');\n"
            + "  for (var i = 0; i < all.length; i++) {\n"
            + "    window.getComputedStyle(all[i]).color;\n"
            + "  }\n"
            + "  var d42 = document.getElementById('d42');\n"
            + "  var d43 = document.getElementById('d43');\n"
            + "  log(window.getComputedStyle(d43).color);\n"
            + "  d42.className = 'x';\n"
            + "  log(window.getComputedStyle(d43).color);\n"
            + "  log(window.getComputedStyle(d43.firstChild).color);\n"
            + "  d43.className = 'y';\n"
            + "  log(window.getComputedStyle(d43.firstChild).color);\n"
            + "  d42.parentNode.removeChild(d42);\n"
            + "  log(window.getComputedStyle(d43).color);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Removing a node has to update the styles of the former siblings.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 0)"})
    public void siblingRemoved() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>\n"
            + "  .x + div { color: red; }\n"
            + "</style>\n"
            + "</head>\n"
            + "<body>\n"
            + "<div id='d1' class='x'></div><div id='d2'></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var d2 = document.getElementById('d2');\n"
            + "  log(window.getComputedStyle(d2).color);\n"
            + "  var d1 = document.getElementById('d1');\n"
            + "  d1.parentNode.removeChild(d1);\n"
            + "  log(window.getComputedStyle(d2).color);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The pseudo element argument of getComputedStyle() is case insensitive.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"\"x\"", "\"x\"", "none"})
    public void pseudoBeforeUpperCaseArgument() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d, '::BEFORE').content);\n"
            + "    log(getComputedStyle(d, ':Before').content);\n"
            + "    log(getComputedStyle(d, '::AFTER').content);\n";
        computedStyle("#d::before { content: 'x'; }", "<div id='d'>d</div>", js);
    }

    /**
     * For ::before 'content: normal' computes to 'none'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("none")
    public void pseudoBeforeContentNormal() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d'), '::before').content);\n";
        computedStyle("#d::before { content: normal; }", "<div id='d'>d</div>", js);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("none")
    public void pseudoBeforeContentNone() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d'), '::before').content);\n";
        computedStyle("#d::before { content: none; }", "<div id='d'>d</div>", js);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("\"\"")
    public void pseudoBeforeContentEmptyString() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d'), '::before').content);\n";
        computedStyle("#d::before { content: ''; }", "<div id='d'>d</div>", js);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("\"y\"")
    public void pseudoAfterContent() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d'), '::after').content);\n";
        computedStyle("#d::after { content: 'y'; }", "<div id='d'>d</div>", js);
    }

    /**
     * Only ::before and ::after compute 'content: normal' to 'none'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("normal")
    public void pseudoMarkerContent() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('li'), '::marker').content);\n";
        computedStyle("", "<ul><li id='li'>item</li></ul>", js);
    }

    /**
     * Only ::before and ::after compute 'content: normal' to 'none'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("normal")
    public void pseudoFirstLineContent() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d'), '::first-line').content);\n";
        computedStyle("", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after insertRule().
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(255, 0, 0)"})
    public void computedStyleAfterInsertRule() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].insertRule('#d { color: red; }', 1);\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#x { color: black; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after deleteRule().
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 0)"})
    public void computedStyleAfterDeleteRule() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].deleteRule(0);\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#d { color: red; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after addRule().
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(255, 0, 0)"})
    public void computedStyleAfterAddRule() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].addRule('#d', 'color: red');\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#x { color: black; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after removeRule().
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 0)"})
    public void computedStyleAfterRemoveRule() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].removeRule(0);\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#d { color: red; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after changing the style of a rule.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 128, 0)"})
    public void computedStyleAfterRuleStyleChange() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].cssRules[0].style.color = 'green';\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#d { color: red; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after setProperty() on the style of a rule.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 128, 0)"})
    public void computedStyleAfterRuleStyleSetProperty() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].cssRules[0].style.setProperty('color', 'green');\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#d { color: red; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after removeProperty() on the style of a rule.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 0)"})
    public void computedStyleAfterRuleStyleRemoveProperty() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].cssRules[0].style.removeProperty('color');\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#d { color: red; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after setting the cssText of the style of a rule.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 255)"})
    public void computedStyleAfterRuleStyleCssText() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].cssRules[0].style.cssText = 'color: blue';\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#d { color: red; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after changing the selectorText of a rule.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(255, 0, 0)"})
    public void computedStyleAfterSelectorText() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].cssRules[0].selectorText = '#d';\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("#x { color: red; }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after insertRule() of a @media rule.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "rgb(255, 0, 0)"})
    public void computedStyleAfterMediaRuleInsertRule() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].cssRules[0].insertRule('#d { color: red; }', 1);\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("@media screen { #x { color: black; } }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after deleteRule() of a @media rule.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "rgb(0, 0, 0)"})
    public void computedStyleAfterMediaRuleDeleteRule() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d).color);\n"
            + "    document.styleSheets[0].cssRules[0].deleteRule(0);\n"
            + "    log(getComputedStyle(d).color);\n";
        computedStyle("@media screen { #d { color: red; } }", "<div id='d'>d</div>", js);
    }

    /**
     * The computed style is updated after insertRule() also for ::before.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"none", "\"z\""})
    public void pseudoBeforeAfterInsertRule() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    log(getComputedStyle(d, '::before').content);\n"
            + "    document.styleSheets[0].insertRule('#d::before { content: \"z\"; }', 1);\n"
            + "    log(getComputedStyle(d, '::before').content);\n";
        computedStyle("#x { color: black; }", "<div id='d'>d</div>", js);
    }

    /**
     * The CSS-wide keyword 'initial' of inherited properties.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(0, 0, 0)", "16px", "400", "start", "visible"})
    public void cssWideKeywordInitialInherited() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n"
            + "    log(cs.getPropertyValue('font-size'));\n"
            + "    log(cs.getPropertyValue('font-weight'));\n"
            + "    log(cs.getPropertyValue('text-align'));\n"
            + "    log(cs.getPropertyValue('visibility'));\n";
        final String css = "";
        final String body = "<div style='color: rgb(255, 0, 0); font-size: 20px; margin-left: 10px; padding-l"
            + "eft: 5px; background-color: rgb(0, 0, 255); position: relative; display: inline-"
            + "block'><div id='c' style='color: initial; font-size: initial; font-weight: initi"
            + "al; text-align: initial; visibility: initial'>c</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * The CSS-wide keyword 'initial' of not inherited properties.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline", "0px", "rgba(0, 0, 0, 0)", "static"})
    public void cssWideKeywordInitialNotInherited() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('display'));\n"
            + "    log(cs.getPropertyValue('margin-left'));\n"
            + "    log(cs.getPropertyValue('background-color'));\n"
            + "    log(cs.getPropertyValue('position'));\n";
        final String css = "";
        final String body = "<div style='color: rgb(255, 0, 0); font-size: 20px; margin-left: 10px; padding-l"
            + "eft: 5px; background-color: rgb(0, 0, 255); position: relative; display: inline-"
            + "block'><div id='c' style='display: initial; margin-left: initial; background-col"
            + "or: initial; position: initial'>c</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * The CSS-wide keyword 'inherit' of inherited properties.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "20px"})
    public void cssWideKeywordInheritInherited() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n"
            + "    log(cs.getPropertyValue('font-size'));\n";
        final String css = "";
        final String body = "<div style='color: rgb(255, 0, 0); font-size: 20px; margin-left: 10px; padding-l"
            + "eft: 5px; background-color: rgb(0, 0, 255); position: relative; display: inline-"
            + "block'><div id='c' style='color: inherit; font-size: inherit'>c</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * The CSS-wide keyword 'inherit' of not inherited properties.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inline-block", "10px", "5px", "rgb(0, 0, 255)", "relative"})
    public void cssWideKeywordInheritNotInherited() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('display'));\n"
            + "    log(cs.getPropertyValue('margin-left'));\n"
            + "    log(cs.getPropertyValue('padding-left'));\n"
            + "    log(cs.getPropertyValue('background-color'));\n"
            + "    log(cs.getPropertyValue('position'));\n";
        final String css = "";
        final String body = "<div style='color: rgb(255, 0, 0); font-size: 20px; margin-left: 10px; padding-l"
            + "eft: 5px; background-color: rgb(0, 0, 255); position: relative; display: inline-"
            + "block'><div id='c' style='display: inherit; margin-left: inherit; padding-left: "
            + "inherit; background-color: inherit; position: inherit'>c</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * The CSS-wide keyword 'unset' inherits inherited properties, all others are 'initial'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "20px", "inline", "0px", "rgba(0, 0, 0, 0)"})
    public void cssWideKeywordUnset() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n"
            + "    log(cs.getPropertyValue('font-size'));\n"
            + "    log(cs.getPropertyValue('display'));\n"
            + "    log(cs.getPropertyValue('margin-left'));\n"
            + "    log(cs.getPropertyValue('background-color'));\n";
        final String css = "";
        final String body = "<div style='color: rgb(255, 0, 0); font-size: 20px; margin-left: 10px; padding-l"
            + "eft: 5px; background-color: rgb(0, 0, 255); position: relative; display: inline-"
            + "block'><div id='c' style='color: unset; font-size: unset; display: unset; margin"
            + "-left: unset; background-color: unset'>c</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * The CSS-wide keyword 'revert' uses the user agent style.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "block", "0px"})
    public void cssWideKeywordRevert() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n"
            + "    log(cs.getPropertyValue('display'));\n"
            + "    log(cs.getPropertyValue('margin-left'));\n";
        final String css = "#c { color: green; display: inline; margin-left: 4px; }";
        final String body = "<div style='color: rgb(255, 0, 0); font-size: 20px; margin-left: 10px; padding-l"
            + "eft: 5px; background-color: rgb(0, 0, 255); position: relative; display: inline-"
            + "block'><div id='c' style='color: revert; display: revert; margin-left: revert'>c"
            + "</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * The style attribute is like an own layer; 'revert-layer' there rolls back to the style sheet value.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(0, 128, 0)", "inline", "4px"})
    public void cssWideKeywordRevertLayer() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n"
            + "    log(cs.getPropertyValue('display'));\n"
            + "    log(cs.getPropertyValue('margin-left'));\n";
        final String css = "#c { color: green; display: inline; margin-left: 4px; }";
        final String body = "<div style='color: rgb(255, 0, 0); font-size: 20px; margin-left: 10px; padding-l"
            + "eft: 5px; background-color: rgb(0, 0, 255); position: relative; display: inline-"
            + "block'><div id='c' style='color: revert-layer; display: revert-layer; margin-lef"
            + "t: revert-layer'>c</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * Without layers 'revert-layer' in a style sheet is like 'revert'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "block", "0px"})
    public void cssWideKeywordRevertLayerStyleSheet() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n"
            + "    log(cs.getPropertyValue('display'));\n"
            + "    log(cs.getPropertyValue('margin-left'));\n";
        final String css = "#c { color: green; display: inline; margin-left: 4px; }"
            + " #c { color: revert-layer; display: revert-layer; margin-left: revert-layer; }";
        final String body = "<div style='color: rgb(255, 0, 0); margin-left: 10px; display: inline-block'>"
            + "<div id='c'>c</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * 'revert-layer' in the style attribute without a style sheet value keeps the hidden attribute.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("none")
    public void cssWideKeywordRevertLayerHidden() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    log(getComputedStyle(c).display);\n";
        computedStyle("", "<div id='c' hidden style='display: revert-layer'>c</div>", js);
    }

    /**
     * 'revert' restores the default margin of the body.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("8px")
    public void cssWideKeywordRevertBodyMargin() throws Exception {
        final String js = "    log(getComputedStyle(document.body).marginLeft);\n";
        computedStyle("body { margin-left: 20px; } body { margin-left: revert; }", "", js);
    }

    /**
     * 'initial' ignores the default margin of the body.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0px")
    public void cssWideKeywordInitialBodyMargin() throws Exception {
        final String js = "    log(getComputedStyle(document.body).marginLeft);\n";
        computedStyle("body { margin-left: initial; }", "", js);
    }

    /**
     * 'inherit' of a not inherited property over more than one level.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("10px")
    public void cssWideKeywordInheritChain() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('margin-left'));\n";
        final String css = "";
        final String body = "<div style='margin-left: 10px'><div style='margin-left: inherit'><div id='c' sty"
            + "le='margin-left: inherit'>c</div></div></div>";
        computedStyle(css, body, js);
    }

    /**
     * 'inherit' of a not inherited property not set at the parent.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("0px")
    public void cssWideKeywordInheritFromUnspecified() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('margin-left'));\n";
        final String css = "";
        final String body = "<div style='margin-left: 10px'><div><div id='c' style='margin-left: inherit'>c</"
            + "div></div></div>";
        computedStyle(css, body, js);
    }

    /**
     * 'inherit' of the display uses the default display of the parent.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("block")
    public void cssWideKeywordInheritDefaultDisplay() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('display'));\n";
        computedStyle("", "<div><span id='c' style='display: inherit'>c</span></div>", js);
    }

    /**
     * The root element inherits the initial value.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("rgb(0, 0, 0)")
    public void cssWideKeywordInheritRoot() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n";
        computedStyle("html { color: inherit; } body { color: inherit; }", "<p id='c'>c</p>", js);
    }

    /**
     * CSS-wide keywords are case insensitive.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"rgb(255, 0, 0)", "0px"})
    public void cssWideKeywordUpperCase() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n"
            + "    c.style.marginLeft = 'INITIAL';\n"
            + "    log(getComputedStyle(c).marginLeft);\n";
        final String css = "#p { color: rgb(255, 0, 0); } #c { color: INHERIT; margin-left: Initial; }";
        final String body = "<div id='p'><p id='c' style='margin-left: 3px'>c</p></div>";
        computedStyle(css, body, js);
    }

    /**
     * An important CSS-wide keyword wins over the inline style.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("rgb(0, 0, 0)")
    public void cssWideKeywordImportant() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('color'));\n";
        final String css = "#c { color: initial !important; }";
        final String body = "<div style='color: rgb(255, 0, 0)'><p id='c' style='color: rgb(0, 128, 0)'>c</p>"
            + "</div>";
        computedStyle(css, body, js);
    }

    /**
     * 'revert' of the display also reverts the hidden attribute (presentational hint).
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("block")
    public void cssWideKeywordRevertHidden() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('display'));\n";
        computedStyle("", "<div id='c' hidden style='display: revert'>c</div>", js);
    }

    /**
     * 'revert' of the display keeps the user agent style of a closed dialog.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("none")
    public void cssWideKeywordRevertClosedDialog() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('display'));\n";
        computedStyle("#c { display: block; }", "<dialog id='c' style='display: revert'>c</dialog>", js);
    }

    /**
     * 'initial' of the display overrides the default style of hidden elements.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("inline")
    public void cssWideKeywordInitialHidden() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    var cs = getComputedStyle(c);\n"
            + "    log(cs.getPropertyValue('display'));\n";
        computedStyle("", "<div id='c' hidden style='display: initial'>c</div>", js);
    }

    /**
     * The style of the element still returns the specified CSS-wide keyword.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"inherit", "rgb(255, 0, 0)"})
    public void cssWideKeywordSpecifiedValue() throws Exception {
        final String js = "    var c = document.getElementById('c');\n"
            + "    log(c.style.color);\n"
            + "    log(getComputedStyle(c).color);\n";
        computedStyle("", "<div style='color: rgb(255, 0, 0)'><p id='c' style='color: inherit'>c</p></div>", js);
    }

    /**
     * 'inherit' in a deep tree (e.g. the common 'box-sizing: inherit' pattern).
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("border-box")
    public void cssWideKeywordInheritDeepTree() throws Exception {
        final String js = "    var e = document.getElementById('root');\n"
            + "    for (var i = 0; i < 200; i++) {\n"
            + "      var d = document.createElement('div');\n"
            + "      e.appendChild(d);\n"
            + "      e = d;\n"
            + "    }\n"
            + "    log(getComputedStyle(e).boxSizing);\n";
        final String css = "html { box-sizing: border-box; } *, *::before, *::after { box-sizing: inherit; }";
        final String body = "<div id='root'></div>";
        computedStyle(css, body, js);
    }

    /**
     * The default font sizes of the headings.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"32px", "24px", "18.72px", "16px", "13.28px", "10.72px"},
            FF = {"32px", "24px", "18.7167px", "16px", "13.2833px", "10.7167px"})
    @HtmlUnitNYI(FF = {"32px", "24px", "18.72px", "16px", "13.28px", "10.72px"})
    public void fontSizeHeadings() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('h1')).fontSize);\n"
            + "    log(getComputedStyle(document.getElementById('h2')).fontSize);\n"
            + "    log(getComputedStyle(document.getElementById('h3')).fontSize);\n"
            + "    log(getComputedStyle(document.getElementById('h4')).fontSize);\n"
            + "    log(getComputedStyle(document.getElementById('h5')).fontSize);\n"
            + "    log(getComputedStyle(document.getElementById('h6')).fontSize);\n";
        final String css = "";
        final String body = "<h1 id='h1'>1</h1><h2 id='h2'>2</h2><h3 id='h3'>3</h3><h4 id='h4'>4</h4><h5 id='"
            + "h5'>5</h5><h6 id='h6'>6</h6>";
        computedStyle(css, body, js);
    }

    /**
     * The children of a heading inherit the font size of the heading.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("32px")
    public void fontSizeHeadingChild() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('s')).fontSize);\n";
        computedStyle("", "<h1>h<span id='s'>s</span></h1>", js);
    }

    /**
     * 'inherit' of the font size inside a heading.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("32px")
    public void fontSizeHeadingChildInherit() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('s')).fontSize);\n";
        computedStyle("", "<h1>h<span id='s' style='font-size: inherit'>s</span></h1>", js);
    }

    /**
     * The default font size of a heading is relative to the parent (2em).
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("40px")
    public void fontSizeHeadingRelativeToParent() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('h')).fontSize);\n";
        computedStyle("", "<div style='font-size: 20px'><h1 id='h'>h</h1></div>", js);
    }

    /**
     * A style sheet overrides the default font size of a heading.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("12px")
    public void fontSizeHeadingStyleSheet() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('h')).fontSize);\n";
        computedStyle("h1 { font-size: 12px; }", "<h1 id='h'>h</h1>", js);
    }

    /**
     * 'revert' restores the default font size of a heading.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("32px")
    public void fontSizeHeadingRevert() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('h')).fontSize);\n";
        computedStyle("h1 { font-size: 12px; }", "<h1 id='h' style='font-size: revert'>h</h1>", js);
    }

    /**
     * 'em' is relative to the font size of the parent.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("30px")
    public void fontSizeEmRelativeToParent() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d')).fontSize);\n";
        computedStyle("", "<div style='font-size: 20px'><div id='d' style='font-size: 1.5em'>d</div></div>", js);
    }

    /**
     * Nested 'em' values.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("45px")
    public void fontSizeEmChain() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d')).fontSize);\n";
        final String css = "";
        final String body = "<div style='font-size: 20px'><div style='font-size: 1.5em'><div id='d' style='fo"
            + "nt-size: 1.5em'>d</div></div></div>";
        computedStyle(css, body, js);
    }

    /**
     * Percentages are relative to the font size of the parent.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("10px")
    public void fontSizePercentRelativeToParent() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d')).fontSize);\n";
        computedStyle("", "<div style='font-size: 20px'><div id='d' style='font-size: 50%'>d</div></div>", js);
    }

    /**
     * The relative size keyword 'smaller'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("16.6667px")
    public void fontSizeSmaller() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d')).fontSize);\n";
        computedStyle("", "<div style='font-size: 20px'><div id='d' style='font-size: smaller'>d</div></div>", js);
    }

    /**
     * The relative size keyword 'larger'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("24px")
    public void fontSizeLarger() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d')).fontSize);\n";
        computedStyle("", "<div style='font-size: 20px'><div id='d' style='font-size: larger'>d</div></div>", js);
    }

    /**
     * The absolute size keywords.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"9px", "10px", "13px", "16px", "18px", "24px", "32px", "48px"})
    public void fontSizeKeywords() throws Exception {
        final String js = "    var d = document.getElementById('d');\n"
            + "    var keywords = ['xx-small', 'x-small', 'small', 'medium',\n"
            + "                    'large', 'x-large', 'xx-large', 'xxx-large'];\n"
            + "    for (var i = 0; i < keywords.length; i++) {\n"
            + "      d.style.fontSize = keywords[i];\n"
            + "      log(getComputedStyle(d).fontSize);\n"
            + "    }\n";
        computedStyle("", "<div style='font-size: 20px'><div id='d'>d</div></div>", js);
    }

    /**
     * 'rem' is relative to the font size of the root element.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("30px")
    public void fontSizeRem() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d')).fontSize);\n";
        final String css = "html { font-size: 20px; }";
        final String body = "<div style='font-size: 10px'><div id='d' style='font-size: 1.5rem'>d</div></div>";
        computedStyle(css, body, js);
    }

    /**
     * 'rem' at the root element is relative to the initial font size.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("32px")
    public void fontSizeRemRoot() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d')).fontSize);\n";
        computedStyle("html { font-size: 2rem; }", "<div id='d'>d</div>", js);
    }

    /**
     * 'initial' of the font size is 'medium'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("16px")
    public void fontSizeInitial() throws Exception {
        final String js = "    log(getComputedStyle(document.getElementById('d')).fontSize);\n";
        computedStyle("", "<div style='font-size: 20px'><div id='d' style='font-size: initial'>d</div></div>", js);
    }

    private void computedStyle(final String css, final String body, final String js) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<style>" + css + "</style>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + js
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + body + "\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
