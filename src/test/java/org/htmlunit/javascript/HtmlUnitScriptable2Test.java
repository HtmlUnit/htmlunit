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

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HtmlUnitScriptable}.
 *
 * @author Mike Bowler
 * @author Barnaby Court
 * @author David K. Taylor
 * @author Ben Curren
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Sudhan Moghe
 * @author Mike Dirolf
 * @author Frank Danek
 * @author Ronald Brill
 */
public class HtmlUnitScriptable2Test extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/html", "text/html"})
    public void setNonWritablePropertyContentType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      log(document.contentType);\n"
            + "      document.contentType = '123456';\n"
            + "      log(document.contentType);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"CSS1Compat", "CSS1Compat"})
    public void setNonWritablePropertyCompatMode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      log(document.compatMode);\n"
            + "      document.compatMode = '123456';\n"
            + "      log(document.compatMode);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Arguments]")
    public void arguments_toString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(arguments);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void stringWithExclamationMark() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var x = '<!>';\n"
            + "    log(x.length);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Blocked by Rhino bug 419090 (https://bugzilla.mozilla.org/show_bug.cgi?id=419090).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"x1", "x2", "x3", "x4", "x5"})
    public void arrayedMap() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var map = {};\n"
            + "    map['x1'] = 'y1';\n"
            + "    map['x2'] = 'y2';\n"
            + "    map['x3'] = 'y3';\n"
            + "    map['x4'] = 'y4';\n"
            + "    map['x5'] = 'y5';\n"
            + "    for (var i in map) {\n"
            + "      log(i);\n"
            + "    }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * This is related to HtmlUnitContextFactory.hasFeature(Context.FEATURE_PARENT_PROTO_PROPERTIES).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void parentProtoFeature() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.createElement('div').__proto__ != undefined);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for http://sourceforge.net/p/htmlunit/bugs/587/.
     * See also http://groups.google.com/group/mozilla.dev.tech.js-engine.rhino/browse_thread/thread/1f1c24f58f662c58.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void passFunctionAsParameter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function run(fun) {\n"
            + "    fun('log(1)');\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    run(eval);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "function", "function"})
    public void callee() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var fun = arguments.callee.toString();\n"
            + "  log(fun.indexOf('test()') != -1);\n"
            + "  log(typeof arguments.callee);\n"
            + "  log(typeof arguments.callee.caller);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLDivElement]")
    public void getDefaultValue() throws Exception {
        getDefaultValue(false);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLDivElement]")
    public void getDefaultValue_xhtml() throws Exception {
        getDefaultValue(true);
    }

    private void getDefaultValue(final boolean xhtml) throws Exception {
        final String header = xhtml ? "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" "
                + "\"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\n" : "";
        final String html = header
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(document.createElement('div'));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Setting is actually ignored in FF.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void set_ReadOnly_window_closed() throws Exception {
        set_ReadOnly("window.closed");
    }

    /**
     * Setting the property works in FF.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("window.length was set")
    public void set_ReadOnly_window_length() throws Exception {
        set_ReadOnly("window.length");
    }

    /**
     * Setting the property works in FF.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void set_ReadOnly_style_length() throws Exception {
        set_ReadOnly("document.body.style.length");
    }

    /**
     * All functions seem to be able to be set.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("document.getElementById was set")
    public void set_ReadOnly_getElementById() throws Exception {
        set_ReadOnly("document.getElementById");
    }

    private void set_ReadOnly(final String expression) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    " + expression + " = '" + expression + " was set" + "';\n"
            + "    log(" + expression + ");\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Tests for the result of __lookupGetter__.
     * Until 20.06.2014 the result was wrongly a MemberBox. Converting it to a boolean was producing warning messages
     * on the error output.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"function", "true", "function length() { [native code] }", "0", "0"},
            CHROME = {"function", "true", "function get length() { [native code] }", "0", "0"},
            EDGE = {"function", "true", "function get length() { [native code] }", "0", "0"})
    @HtmlUnitNYI(CHROME = {"function", "true", "function length() { [native code] }", "0", "0"},
            EDGE = {"function", "true", "function length() { [native code] }", "0", "0"})
    public void lookupGetter() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {\n"
            + "    var lengthGetter = window.__lookupGetter__('length');\n"
            + "    log(typeof lengthGetter);\n"
            + "    log(!!lengthGetter);\n"
            + "    log(lengthGetter);\n"
            + "    log(lengthGetter.call(window));\n"
            + "    log(lengthGetter.call());\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"querySelectorAll false true TypeError true", "childNodes false true TypeError true",
                "getElementsByTagName false true TypeError true", "forms false true TypeError true",
                "all false true TypeError true", "styleSheets false true TypeError true",
                "cssRules false true TypeError true", "form false true TypeError true",
                "elements false true TypeError true", "radio false true TypeError true",
                "select false true TypeError true", "options false true TypeError true",
                "labels false true TypeError true", "attributes false true TypeError true",
                "classList false true TypeError true", "style false true TypeError true",
                "plugins false true TypeError true", "mimeTypes false true TypeError true",
                "window false true TypeError true"})
    public void deleteIndexedProperty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    var f = document.getElementById('f');\n"
            + "    var sel = document.getElementById('sel');\n"
            + "    [ ['querySelectorAll', document.querySelectorAll('p')], ['childNodes', d.childNodes],\n"
            + "      ['getElementsByTagName', document.getElementsByTagName('p')], ['forms', document.forms],\n"
            + "      ['all', document.all], ['styleSheets', document.styleSheets], ['cssRules', document.styleSheets[0].cssRules],\n"
            + "      ['form', f], ['elements', f.elements], ['radio', f.elements.r], ['select', sel], ['options', sel.options],\n"
            + "      ['labels', document.getElementById('i').labels], ['attributes', d.attributes], ['classList', d.classList],\n"
            + "      ['style', d.style], ['plugins', navigator.plugins], ['mimeTypes', navigator.mimeTypes], ['window', window]\n"
            + "    ].forEach(o => {\n"
            + "      var strict;\n"
            + "      try { strict = (function() { 'use strict'; return delete o[1][0]; })(); } catch(e) { strict = e.name; }\n"
            + "      log(o[0] + ' ' + delete o[1][0] + ' ' + (o[1][0] !== undefined) + ' ' + strict + ' ' + delete o[1][99]);\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<style>p { color: red }</style>\n"
            + "<p id='p1'>p</p>\n"
            + "<div id='d' class='a b' style='color: red'>x</div>\n"
            + "<form id='f' name='f1'><label>l<input id='i' name='in'></label><input type='radio' name='r'><input type='radio' name='r'>\n"
            + "<select id='sel'><option id='opt' selected>1</option></select></form>\n"
            + "<iframe name='frm' src='about:blank'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"p1 false true", "f1 false true", "p1 false true", "in false true", "opt false true",
                       "id false true", "PDF Viewer false true", "application/pdf false true", "p1 true true",
                       "in true true", "frm true true", "p1 true true", "TypeError"},
            FF = {"p1 false true", "f1 false true", "p1 false true", "in false true", "opt false true",
                    "id false true", "PDF Viewer false true", "application/pdf false true", "p1 true true",
                    "in false true", "frm true true", "p1 true true", "TypeError"},
            FF_ESR = {"p1 false true", "f1 false true", "p1 false true", "in false true", "opt false true",
                      "id false true", "PDF Viewer false true", "application/pdf false true", "p1 true true",
                      "in false true", "frm true true", "p1 true true", "TypeError"})
    public void deleteNamedProperty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var f = document.getElementById('f');\n"
            + "    [ [document.getElementsByTagName('p'), 'p1'], [document.forms, 'f1'], [document.all, 'p1'],\n"
            + "      [f.elements, 'in'], [document.getElementById('sel').options, 'opt'], [document.getElementById('d').attributes, 'id'],\n"
            + "      [navigator.plugins, 'PDF Viewer'], [navigator.mimeTypes, 'application/pdf'],\n"
            + "      [document.querySelectorAll('p'), 'p1'], [f, 'in'], [window, 'frm'], [window, 'p1']\n"
            + "    ].forEach(o => log(o[1] + ' ' + delete o[0][o[1]] + ' ' + delete o[0].unknown));\n"
            + "    try { (function() { 'use strict'; delete document.forms.f1; })(); log('ok'); } catch(e) { logEx(e) }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<style>p { color: red }</style>\n"
            + "<p id='p1'>p</p>\n"
            + "<div id='d' class='a b' style='color: red'>x</div>\n"
            + "<form id='f' name='f1'><label>l<input id='i' name='in'></label><input type='radio' name='r'><input type='radio' name='r'>\n"
            + "<select id='sel'><option id='opt' selected>1</option></select></form>\n"
            + "<iframe name='frm' src='about:blank'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true undefined true", "true undefined true", "true undefined true", "true undefined true",
                "true undefined true", "true undefined true", "true undefined true", "true undefined true"})
    public void deleteExpando() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [document.querySelectorAll('p'), document.forms, document.getElementById('f'), window, document, location,\n"
            + "     document.getElementById('d').classList, new Event('x')].forEach(o => {\n"
            + "      o.expando = 1;\n"
            + "      log(delete o.expando + ' ' + typeof o.expando + ' ' + delete o.expando);\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<style>p { color: red }</style>\n"
            + "<p id='p1'>p</p>\n"
            + "<div id='d' class='a b' style='color: red'>x</div>\n"
            + "<form id='f' name='f1'><label>l<input id='i' name='in'></label><input type='radio' name='r'><input type='radio' name='r'>\n"
            + "<select id='sel'><option id='opt' selected>1</option></select></form>\n"
            + "<iframe name='frm' src='about:blank'></iframe>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true undefined", "true undefined"})
    public void deleteIndexedExpando() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.createElement('div');\n"
            + "    d[5] = 'x';\n"
            + "    log(delete d[5] + ' ' + d[5]);\n"
            + "    window[5] = 'x';\n"
            + "    log(delete window[5] + ' ' + window[5]);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"document false", "location false", "top false", "window false", "self true",
                "parent true", "declared false", "implicit true", "test false", "unknown true",
                "NaN false", "location.href false", "location.hash false", "location.assign false",
                "location.reload false", "location.toString false", "location.valueOf false",
                "location.unknown true", "document.location false", "document.title true",
                "event.isTrusted false", "event.type true", "TypeError"})
    public void deleteUnforgeable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var declared = 1;\n"
            + "  implicit = 1;\n"
            + "  function test() {\n"
            + "    ['document', 'location', 'top', 'window', 'self', 'parent', 'declared', 'implicit', 'test', 'unknown', 'NaN']\n"
            + "      .forEach(n => log(n + ' ' + delete window[n]));\n"
            + "    ['href', 'hash', 'assign', 'reload', 'toString', 'valueOf', 'unknown']\n"
            + "      .forEach(n => log('location.' + n + ' ' + delete location[n]));\n"
            + "    log('document.location ' + delete document.location);\n"
            + "    log('document.title ' + delete document.title);\n"
            + "    log('event.isTrusted ' + delete new Event('x').isTrusted);\n"
            + "    log('event.type ' + delete new Event('x').type);\n"
            + "    try { (function() { 'use strict'; delete window.location; })(); log('ok'); } catch(e) { logEx(e) }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only Firefox does not allow this.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true object", "true object", "true undefined", "true", "1 true undefined"},
            FF = {"false object", "false object", "true undefined", "TypeError", "1 true undefined"},
            FF_ESR = {"false object", "false object", "true undefined", "TypeError", "1 true undefined"})
    public void deleteNamedPropertyForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.innerHTML = '<form><input name=\"in\">'\n"
            + "    + '<input type=\"radio\" name=\"r\"><input type=\"radio\" name=\"r\"></form>';\n"
            + "  var form = div.firstChild;\n"
            + "  ['in', 'r', 'unknown'].forEach(name => log(delete form[name] + ' ' + typeof form[name]));\n"
            + "  log((function() { 'use strict'; try { return delete form.in; } catch(e) { return e.name; } })());\n"
            + "  form.expando = 1;\n"
            + "  log(form.expando + ' ' + delete form.expando + ' ' + form.expando);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Only Firefox does not allow this; in Chrome the property is really removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"true undefined", "true undefined", "true"},
            FF = {"false object", "true undefined", "TypeError"},
            FF_ESR = {"false object", "true undefined", "TypeError"})
    @HtmlUnitNYI(CHROME = {"true object", "true undefined", "true"},
            EDGE = {"true object", "true undefined", "true"})
    public void deleteNamedPropertyDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var div = document.createElement('div');\n"
            + "  div.innerHTML = '<form name=\"myForm\"></form>';\n"
            + "  document.body.append(div);\n"
            + "  ['myForm', 'unknown'].forEach(name => log(delete document[name] + ' ' + typeof document[name]));\n"
            + "  log((function() { 'use strict';\n"
            + "    try { return delete document.myForm; } catch(e) { return e.name; } })());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"nodeName: TypeError TypeError TypeError TypeError TypeError TypeError",
                "id: TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError",
                "value: TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError",
                "title: TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError",
                "type: TypeError TypeError TypeError TypeError TypeError TypeError",
                "length: TypeError TypeError TypeError TypeError TypeError TypeError",
                "href: TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError TypeError"})
    public void getterSetterWrongThis() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var props = [[Node, 'nodeName'], [Element, 'id'], [HTMLInputElement, 'value'], [Document, 'title'],\n"
            + "                   [Event, 'type'], [NodeList, 'length'], [URL, 'href']];\n"
            + "    for (var prop of props) {\n"
            + "      var desc = Object.getOwnPropertyDescriptor(prop[0].prototype, prop[1]);\n"
            + "      var res = prop[1] + ':';\n"
            + "      for (var receiver of [5, 'a', {}, null, undefined, window]) {\n"
            + "        try {\n"
            + "          desc.get.call(receiver);\n"
            + "          res += ' no error';\n"
            + "        } catch(e) { res += ' ' + e.name; }\n"
            + "\n"
            + "        if (desc.set) {\n"
            + "          try {\n"
            + "            desc.set.call(receiver, 'x');\n"
            + "            res += ' no error';\n"
            + "          } catch(e) { res += ' ' + e.name; }\n"
            + "        }\n"
            + "      }\n"
            + "      log(res);\n"
            + "    }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true", "TypeError", "abc", "--"})
    public void getterSetterWindow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var getDocument = Object.getOwnPropertyDescriptor(window, 'document').get;\n"
            + "    log(getDocument.call(window) === document);\n"
            + "    log(getDocument.call(null) === document);\n"
            + "    log(getDocument.call(undefined) === document);\n"
            + "    log(getDocument() === document);\n"
            + "    try {\n"
            + "      getDocument.call({});\n"
            + "      log('no error');\n"
            + "    } catch(e) { log(e.name); }\n"
            + "\n"
            + "    var name = Object.getOwnPropertyDescriptor(window, 'name');\n"
            + "    name.set.call(undefined, 'abc');\n"
            + "    log(name.get.call(null));\n"
            + "    var setName = name.set;\n"
            + "    setName('');\n"
            + "    log('-' + window.name + '-');\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError"})
    public void getterInherited() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var o = Object.create(document.body);\n"
            + "    try {\n"
            + "      log(o.id);\n"
            + "    } catch(e) { log(e.name); }\n"
            + "\n"
            + "    try {\n"
            + "      o.id = 'x';\n"
            + "      log(document.body.id);\n"
            + "    } catch(e) { log(e.name); }\n"
            + "\n"
            + "    try {\n"
            + "      log(o.childNodes);\n"
            + "    } catch(e) { log(e.name); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
