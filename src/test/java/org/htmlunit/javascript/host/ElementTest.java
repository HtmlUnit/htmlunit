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
package org.htmlunit.javascript.host;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.javascript.host.xml.XMLDocumentTest;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link Element}.
 *
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Ronald Brill
 * @author Frank Danek
 * @author Anton Demydenko
 */
public class ElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "attrName attrValue", "attrValue", "null", "anotherValue",
             "1", "4", "<span id='label'>changed</span>"})
    public void attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'foo.xml'") + ";\n"
            + "    var attributes = doc.documentElement.attributes;\n"
            + "    log(attributes.length);\n"
            + "    log(attributes[0].name + ' ' + attributes[0].value);\n"
            + "    var root = doc.documentElement;\n"
            + "    log(root.getAttribute('attrName'));\n"
            + "    log(root.getAttribute('notExisting'));\n"
            + "    root.setAttribute('attrName', 'anotherValue');\n"
            + "    log(root.getAttribute('attrName'));\n"
            + "    log(root.getElementsByTagName('book').length);\n"
            + "    var description = root.getElementsByTagName('description')[0];\n"
            + "    log(description.firstChild.nodeType);\n"
            + "    log(description.firstChild.nodeValue);\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final String xml
            = "<books attrName=\"attrValue\">\n"
            + "  <book>\n"
            + "    <title>Immortality</title>\n"
            + "    <author>John Smith</author>\n"
            + "    <description><![CDATA[<span id='label'>changed</span>]]></description>\n"
            + "  </book>\n"
            + "</books>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void selectNodes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'" + URL_SECOND + "'") + ";\n"
            + "    try {\n"
            + "      var nodes = doc.documentElement.selectNodes('//title');\n"
            + "      log(nodes.length);\n"
            + "      log(nodes[0].tagName);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final String xml
            = "<books>\n"
            + "  <book>\n"
            + "    <title>Immortality</title>\n"
            + "    <author>John Smith</author>\n"
            + "  </book>\n"
            + "</books>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1"})
    public void removeChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'" + URL_SECOND + "'") + ";\n"
            + "    var parent = doc.documentElement.firstChild;\n"
            + "    log(parent.childNodes.length);\n"
            + "    parent.removeChild(parent.firstChild);\n"
            + "    log(parent.childNodes.length);\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final String xml = "<books><book><title>Immortality</title><author>John Smith</author></book></books>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"lbl_SettingName", "outerHTML", "undefined"})
    public void getAttributeNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'" + URL_SECOND + "'") + ";\n"
            + "    parseXML(doc);\n"
            + "  }\n"
            + "  function parseXML(xml) {\n"
            + "    if (xml.documentElement.hasChildNodes()) {\n"
            + "      for (var i = 0; i < xml.documentElement.childNodes.length; i++) {\n"
            + "        var elem = xml.documentElement.childNodes.item(i);\n"
            + "        if (elem.nodeName == 'control') {\n"
            + "          var target = elem.getAttributeNode('id').value;\n"
            + "          if(document.all(target) != null) {\n"
            + "            for (var j = 0; j < elem.childNodes.length; j++) {\n"
            + "              var node = elem.childNodes.item(j);\n"
            + "              if (node.nodeName == 'tag') {\n"
            + "                var type = node.getAttributeNode('type').value;\n"
            + "                log(target);\n"
            + "                log(type);\n"
            + "                log(node.text);\n"
            + "                eval('document.all(\"' + target + '\").' + type + '=\"' + node.text + '\"');\n"
            + "              }\n"
            + "            }\n"
            + "          }\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "  <div id='lbl_SettingName'/>\n"
            + "</body></html>";

        final String xml
            = "<responsexml>\n"
            + "  <control id='lbl_SettingName'>\n"
            + "    <tag type='outerHTML'><span id='lbl_SettingName' class='lbl-white-001'>Item</span></tag>\n"
            + "  </control>\n"
            + "</responsexml>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"book", "TypeError"})
    public void selectNode_root() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'" + URL_SECOND + "'") + ";\n"
            + "    var child = doc.documentElement.firstChild;\n"
            + "    log(child.tagName);\n"
            + "    try {\n"
            + "      log(child.selectNodes('/title').length);\n"
            + "      log(child.selectNodes('title').length);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final String xml = "<books><book><title>Immortality</title><author>John Smith</author></book></books>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1"})
    public void getElementsByTagNameNS() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var text='<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>\\n';\n"
            + "    text += '<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://myNS\">\\n';\n"
            + "    text += '  <xsl:template match=\"/\">\\n';\n"
            + "    text += '  <html>\\n';\n"
            + "    text += '    <body>\\n';\n"
            + "    text += '    </body>\\n';\n"
            + "    text += '  </html>\\n';\n"
            + "    text += '  </xsl:template>\\n';\n"
            + "    text += '</xsl:stylesheet>';\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromString("text") + ";\n"
            + "    try {\n"
            + "      log(doc.documentElement.getElementsByTagNameNS('http://myNS', 'template').length);\n"
            + "      log(doc.documentElement.getElementsByTagNameNS(null, 'html').length);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "3"})
    public void getElementsByTagNameNSAsterisk() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var text='<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>\\n';\n"
            + "    text += '<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://myNS\">\\n';\n"
            + "    text += '  <xsl:template match=\"/\">\\n';\n"
            + "    text += '  <html>\\n';\n"
            + "    text += '    <body>\\n';\n"
            + "    text += '    </body>\\n';\n"
            + "    text += '  </html>\\n';\n"
            + "    text += '  </xsl:template>\\n';\n"
            + "    text += '</xsl:stylesheet>';\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromString("text") + ";\n"
            + "    try {\n"
            + "      log(doc.documentElement.getElementsByTagNameNS('http://myNS', '*').length);\n"
            + "      log(doc.documentElement.getElementsByTagNameNS(null, '*').length);\n"
            + "      log(doc.documentElement.getElementsByTagNameNS('*', '*').length);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2", "<nested>Three</nested>", "Four", "1", "Two", "0", "0"})
    public void getElementsByTagNameXml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var xmlString = [\n"
            + "                 '<ResultSet>',\n"
            + "                 '<Result>One</Result>',\n"
            + "                 '<RESULT>Two</RESULT>',\n"
            + "                 '<result><nested>Three</nested></result>',\n"
            + "                 '<result>Four</result>',\n"
            + "                 '</ResultSet>'\n"
            + "                ].join('');\n"
            + "  var parser = new DOMParser();\n"
            + "  xml = parser.parseFromString(xmlString, 'text/xml');\n"
            + "  var xmlDoc = parser.parseFromString(xmlString, 'text/xml');\n"
            + "  var de = xmlDoc.documentElement;\n"
            + "  try {\n"

            + "    var res = de.getElementsByTagName('result');\n"
            + "    log(res.length);\n"
            + "    log(res[0].innerHTML);\n"
            + "    log(res[1].innerHTML);\n"

            + "    res = de.getElementsByTagName('RESULT');\n"
            + "    log(res.length);\n"
            + "    log(res[0].innerHTML);\n"

            + "    res = de.getElementsByTagName('resulT');\n"
            + "    log(res.length);\n"

            + "    res = de.getElementsByTagName('rEsulT');\n"
            + "    log(res.length);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void hasAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'foo.xml'") + ";\n"
            + "    if (!doc.documentElement.hasAttribute) { log('hasAttribute not available'); return }\n"
            + "    log(doc.documentElement.hasAttribute('something'));\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final String xml
            = "<books>\n"
            + "  <book>\n"
            + "    <title>Immortality</title>\n"
            + "    <author>John Smith</author>\n"
            + "  </book>\n"
            + "</books>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void attributes2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'foo.xml'") + ";\n"
            + "    log(doc.documentElement.attributes.getNamedItem('library') != undefined);\n"
            + "  }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        final String xml
            = "<books library=\"Hope\">\n"
            + "  <book>\n"
            + "    <title>Immortality</title>\n"
            + "    <author>John Smith</author>\n"
            + "  </book>\n"
            + "</books>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined"})
    public void xml() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var text = '<a><b c=\"d\">e</b></a>';\n"
            + "  var doc = " + XMLDocumentTest.callLoadXMLDocumentFromString("text") + ";\n"
            + "  log(doc.xml);\n"
            + "  log(doc.documentElement.xml);\n"
            + "}\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],DIV",
                "[object HTMLUnknownElement],APP:DIV",
                "[object Element],app:dIv",
                "[object HTMLDivElement],DIV",
                "[object HTMLUnknownElement],APP:DIV"})
    public void html_nodeName() throws Exception {
        html("nodeName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],DIV",
                "[object HTMLUnknownElement],APP:DIV",
                "[object Element],app:dIv",
                "[object HTMLDivElement],DIV",
                "[object HTMLUnknownElement],APP:DIV"})
    public void html_tagName() throws Exception {
        html("tagName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],null",
                "[object HTMLUnknownElement],null",
                "[object Element],app",
                "[object HTMLDivElement],null",
                "[object HTMLUnknownElement],null"})
    public void html_prefix() throws Exception {
        html("prefix");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],div",
                "[object HTMLUnknownElement],app:div",
                "[object Element],dIv",
                "[object HTMLDivElement],div",
                "[object HTMLUnknownElement],app:div"})
    public void html_localName() throws Exception {
        html("localName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],undefined",
                "[object HTMLUnknownElement],undefined",
                "[object Element],undefined",
                "[object HTMLDivElement],undefined",
                "[object HTMLUnknownElement],undefined"})
    public void html_baseName() throws Exception {
        html("baseName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],http://www.w3.org/1999/xhtml",
                "[object HTMLUnknownElement],http://www.w3.org/1999/xhtml",
                "[object Element],http://www.appcelerator.org",
                "[object HTMLDivElement],http://www.w3.org/1999/xhtml",
                "[object HTMLUnknownElement],http://www.w3.org/1999/xhtml"})
    public void html_namespaceURI() throws Exception {
        html("namespaceURI");
    }

    private void html(final String methodName) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    debug(document.createElement('dIv'));\n"
            + "    debug(document.createElement('app:dIv'));\n"
            + "    debug(document.createElementNS('http://www.appcelerator.org', 'app:dIv'));\n"
            + "    debug(document.getElementById('dIv1'));\n"
            + "    debug(document.getElementById('dIv2'));\n"
            + "  }\n"
            + "  function debug(e) {\n"
            + "    log(e + ',' + e." + methodName + ");\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<dIv id='dIv1'></dIv>\n"
            + "<app:dIv id='dIv2'>log(2)</app:dIv>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],DIV",
                "[object HTMLUnknownElement],APP:DIV",
                "[object HTMLUnknownElement],ANOTHER:DIV",
                "[object Element],app:dIv",
                "[object HTMLDivElement],DIV",
                "[object HTMLUnknownElement],APP:DIV",
                "[object HTMLUnknownElement],ANOTHER:DIV"})
    public void namespace_nodeName() throws Exception {
        namespace("nodeName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],DIV",
                "[object HTMLUnknownElement],APP:DIV",
                "[object HTMLUnknownElement],ANOTHER:DIV",
                "[object Element],app:dIv",
                "[object HTMLDivElement],DIV",
                "[object HTMLUnknownElement],APP:DIV",
                "[object HTMLUnknownElement],ANOTHER:DIV"})
    public void namespace_tagName() throws Exception {
        namespace("tagName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],null",
                "[object HTMLUnknownElement],null",
                "[object HTMLUnknownElement],null",
                "[object Element],app",
                "[object HTMLDivElement],null",
                "[object HTMLUnknownElement],null",
                "[object HTMLUnknownElement],null"})
    public void namespace_prefix() throws Exception {
        namespace("prefix");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],div",
                "[object HTMLUnknownElement],app:div",
                "[object HTMLUnknownElement],another:div",
                "[object Element],dIv",
                "[object HTMLDivElement],div",
                "[object HTMLUnknownElement],app:div",
                "[object HTMLUnknownElement],another:div"})
    public void namespace_localName() throws Exception {
        namespace("localName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLDivElement],http://www.w3.org/1999/xhtml",
                "[object HTMLUnknownElement],http://www.w3.org/1999/xhtml",
                "[object HTMLUnknownElement],http://www.w3.org/1999/xhtml",
                "[object Element],http://www.appcelerator.org",
                "[object HTMLDivElement],http://www.w3.org/1999/xhtml",
                "[object HTMLUnknownElement],http://www.w3.org/1999/xhtml",
                "[object HTMLUnknownElement],http://www.w3.org/1999/xhtml"})
    public void namespace_namespaceURI() throws Exception {
        namespace("namespaceURI");
    }

    private void namespace(final String methodName) throws Exception {
        final String html
            = "<html xmlns='http://www.w3.org/1999/xhtml' xmlns:app='http://www.appcelerator.org'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    debug(document.createElement('dIv'));\n"
            + "    debug(document.createElement('app:dIv'));\n"
            + "    debug(document.createElement('another:dIv'));\n"
            + "    debug(document.createElementNS('http://www.appcelerator.org', 'app:dIv'));\n"
            + "    debug(document.getElementById('dIv1'));\n"
            + "    debug(document.getElementById('dIv2'));\n"
            + "    debug(document.getElementById('dIv3'));\n"
            + "  }\n"
            + "  function debug(e) {\n"
            + "    log(e + ',' + e." + methodName + ");\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<dIv id='dIv1'></dIv>\n"
            + "<app:dIv id='dIv2'></app:dIv>\n"
            + "<another:dIv id='dIv3'></another:dIv>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Element]", "dIv",
                "[object HTMLHtmlElement]", "html",
                "[object HTMLDivElement]", "div",
                "[object HTMLUnknownElement]", "dIv"})
    public void xml_nodeName() throws Exception {
        xml("nodeName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Element]", "dIv",
                "[object HTMLHtmlElement]", "html",
                "[object HTMLDivElement]", "div",
                "[object HTMLUnknownElement]", "dIv"})
    public void xml_tagName() throws Exception {
        xml("tagName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Element]", "null",
                "[object HTMLHtmlElement]", "null",
                "[object HTMLDivElement]", "null",
                "[object HTMLUnknownElement]", "null"})
    public void xml_prefix() throws Exception {
        xml("prefix");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Element]", "dIv",
                "[object HTMLHtmlElement]", "html",
                "[object HTMLDivElement]", "div",
                "[object HTMLUnknownElement]", "dIv"})
    public void xml_localName() throws Exception {
        xml("localName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Element]", "undefined",
                "[object HTMLHtmlElement]", "undefined",
                "[object HTMLDivElement]", "undefined",
                "[object HTMLUnknownElement]", "undefined"})
    public void xml_baseName() throws Exception {
        xml("baseName");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object Element]", "null",
                "[object HTMLHtmlElement]", "http://www.w3.org/1999/xhtml",
                "[object HTMLDivElement]", "http://www.w3.org/1999/xhtml",
                "[object HTMLUnknownElement]", "http://www.w3.org/1999/xhtml"})
    public void xml_namespaceURI() throws Exception {
        xml("namespaceURI");
    }

    private void xml(final String methodName) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'foo.xml'") + ";\n"
            + "        debug(doc.documentElement.childNodes[0]);\n"
            + "        debug(doc.documentElement.childNodes[1]);\n"
            + "        debug(doc.documentElement.childNodes[1].childNodes[0]);\n"
            + "        debug(doc.documentElement.childNodes[1].childNodes[1]);\n"
            + "      }\n"
            + "      function debug(e) {\n"
            + "        try {\n"
            + "          log(e);\n"
            + "        } catch(ex) {log(ex)}\n"
            + "        log(e." + methodName + ");\n"
            + "      }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        final String xml =
              "<xml>"
            + "<dIv></dIv>"
            + "<html xmlns='http://www.w3.org/1999/xhtml'>"
            + "<div></div>"
            + "<dIv></dIv>"
            + "</html>"
            + "</xml>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"prototype found", "ELEMENT_NODE, ATTRIBUTE_NODE, TEXT_NODE, CDATA_SECTION_NODE, ENTITY_REFERENCE_NODE, "
                    + "ENTITY_NODE, PROCESSING_INSTRUCTION_NODE, COMMENT_NODE, DOCUMENT_NODE, DOCUMENT_TYPE_NODE, "
                    + "DOCUMENT_FRAGMENT_NODE, NOTATION_NODE, DOCUMENT_POSITION_DISCONNECTED, "
                    + "DOCUMENT_POSITION_PRECEDING, "
                    + "DOCUMENT_POSITION_FOLLOWING, DOCUMENT_POSITION_CONTAINS, DOCUMENT_POSITION_CONTAINED_BY, "
                    + "DOCUMENT_POSITION_IMPLEMENTATION_SPECIFIC, "})
    public void enumeratedProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var str = '';\n"
            + "    try {\n"
            + "      log(Element.prototype ? 'prototype found' : 'prototype not found');\n"
            + "      var str = '';\n"
            + "      for (var i in Element)\n"
            + "        str += i + ', ';\n"
            + "      log(str);\n"
            + "    } catch(e) { log('exception occured')}\n"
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
    @Alerts("finished")
    public void removeAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'foo.xml'") + ";\n"
            + "        var e = doc.getElementsByTagName('title');\n"
            + "        e[0].removeAttribute('hello');\n"
            + "        log('finished');\n"
            + "      }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        final String xml
            = "<books>\n"
            + "  <book>\n"
            + "    <title>Immortality</title>\n"
            + "    <author>John Smith</author>\n"
            + "  </book>\n"
            + "</books>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function")
    public void getBoundingClientRect() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "try {\n"
            + "  log(typeof Element.prototype.getBoundingClientRect);\n"
            + "} catch(e) { logEx(e);}\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void commentIsElement() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='myId'><!-- --></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(myId.getElementsByTagName('*').length);\n"
            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * Node should not have 'innerText', however HTMLElement should have.
     * The below case checks if Element (which is Node) doesn't define it.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void nodeHasUndefinedInnerText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var data = \"<?xml version='1.0' encoding='UTF-8'?>\\\n"
            + "        <dashboard> \\\n"
            + "          <locations class='foo'> \\\n"
            + "            <location for='bar' checked='different'> \\\n"
            + "              <infowindowtab normal='ab' mixedCase='yes'> \\\n"
            + "                <tab title='Location'><![CDATA[blabla]]></tab> \\\n"
            + "                <tab title='Users'><![CDATA[blublu]]></tab> \\\n"
            + "              </infowindowtab> \\\n"
            + "            </location> \\\n"
            + "          </locations> \\\n"
            + "        </dashboard>\";\n"
            + "    var xml, tmp;\n"
            + "    try {\n"
            + "      tmp = new DOMParser();\n"
            + "      xml = tmp.parseFromString(data, 'text/xml');\n"
            + "    } catch(e) {\n"
            + "      xml = undefined;\n"
            + "    }\n"
            + "\n"
            + "    log(xml.getElementsByTagName('tab')[0].innerText);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'/></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "first", "third", "second", "second"})
    public void firstElementChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.getElementById('myDiv');\n"
            + "    if (e.firstElementChild) {\n"
            + "      log(e.childElementCount);\n"
            + "      log(e.firstElementChild.id);\n"
            + "      log(e.lastElementChild.id);\n"
            + "      log(e.firstElementChild.nextElementSibling.id);\n"
            + "      log(e.lastElementChild.previousElementSibling.id);\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>\n"
            + "    <input id='first' type='button' value='someValue'>\n"
            + "    <br id='second'/>\n"
            + "    <input id='third' type=button' value='something'>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "null", "null"})
    public void firstElementChildTextNode() throws Exception {
        final String html
            = "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.getElementById('myDiv');\n"
            + "    if (e.childElementCount !== undefined) {\n"
            + "      log(e.childElementCount);\n"
            + "      log(e.firstElementChild);\n"
            + "      log(e.lastElementChild);\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>HtmlUnit</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§", "§§URL§§"})
    public void baseURI() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var text = '<hello><child></child></hello>';\n"
            + "  var doc = " + XMLDocumentTest.callLoadXMLDocumentFromString("text") + ";\n"
            + "  var e = doc.documentElement.firstChild;\n"
            + "  log(e.baseURI);\n"
            + "\n"
            + "  e = document.getElementById('myId');\n"
            + "  log(e.baseURI);\n"
            + "}\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myId'>abcd</div>\n"
            + "</body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLCollection] 1", "[object HTMLCollection] 2", "[object HTMLCollection] 0"})
    public void children() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var text = '<hello><child></child></hello>';\n"
            + "  var doc = " + XMLDocumentTest.callLoadXMLDocumentFromString("text") + ";\n"

            + "  try {\n"
            + "    var children = doc.documentElement.children;\n"
            + "    log(children + ' ' + children.length);\n"
            + "  } catch(e) { logEx(e); }\n"

            + "  try {\n"
            + "    children = document.documentElement.children;\n"
            + "    log(children + ' ' + children.length);\n"
            + "  } catch(e) { logEx(e); }\n"

            + "  try {\n"
            + "    children = document.getElementById('myId').children;\n"
            + "    log(children + ' ' + children.length);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()'>\n"
            + "  <div id='myId'>abcd</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "a b c"})
    public void classList() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var text = '<hello><child></child></hello>';\n"
            + "  var doc = " + XMLDocumentTest.callLoadXMLDocumentFromString("text") + ";\n"
            + "  log(doc.documentElement.classList);\n"
            + "  log(document.body.classList);\n"
            + "}\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_STRING_FUNCTION
            + "</script></head><body onload='test()' class='a b c'>\n"
            + "  <div id='myId'>abcd</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Tests the usage of getAttributeNS, setAttributeNS, removeAttributeNS
     * and hasAttributeNS methods.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"test value", "true", "false", "finished"})
    public void attributeNS() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var doc = document.implementation.createDocument(\"\", \"\", null);\n"
            + "        var element = doc.createElementNS(\'uri:test\', \'test:element\');\n"
            + "        element.setAttributeNS(\'uri:test\', \'test:attribute\', 'test value');\n"
            + "        log(element.getAttributeNS(\'uri:test\', \'attribute\'));\n"
            + "        log(element.hasAttributeNS(\'uri:test\', \'attribute\'));\n"
            + "        element.removeAttributeNS(\'uri:test\', \'attribute\');\n"
            + "        log(element.hasAttributeNS(\'uri:test\', \'attribute\'));\n"
            + "        log('finished');\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"ab", "ab"})
    public void removeAttribute_case_sensitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var doc = " + XMLDocumentTest.callLoadXMLDocumentFromFile("'foo.xml'") + ";\n"
            + "        var e = doc.getElementsByTagName('title')[0];\n"
            + "        log(e.getAttribute('normal'));\n"
            + "        e.removeAttribute('Normal');\n"
            + "        log(e.getAttribute('normal'));\n"
            + "      }\n"
            + XMLDocumentTest.LOAD_XML_DOCUMENT_FROM_FILE_FUNCTION
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        final String xml
            = "<books>\n"
            + "  <book>\n"
            + "    <title normal=\"ab\">Immortality</title>\n"
            + "    <author>John Smith</author>\n"
            + "  </book>\n"
            + "</books>";

        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("test")
    public void setAttributeNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var doc = document.implementation.createDocument('', '', null);\n"
            + "        var element = doc.createElement('something');\n"
            + "        var attr = doc.createAttribute('name');\n"
            + "        attr.value = 'test';\n"
            + "        element.setAttributeNode(attr);\n"
            + "        log(element.getAttributeNode('name').value);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"undefined", "undefined"})
    public void currentStyle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var e = document.getElementById('tester');\n"
            + "      log(e.currentStyle ? 'available' : e.currentStyle);\n"
            + "      e = document.createElement('div');\n"
            + "      log(e.currentStyle ? 'available' : e.currentStyle);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='tester'></div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"undefined", "undefined"})
    public void allowKeyboardInput() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      log(Element.ALLOW_KEYBOARD_INPUT);\n"
            + "      log(typeof Element.ALLOW_KEYBOARD_INPUT);\n"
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
    @Alerts("")
    public void enumeratedPropertiesForNativeFunction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var str = '';\n"
            + "    for (var i in test)\n"
            + "      str += i + ', ';\n"
            + "    log(str);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"function Element() { [native code] }", "[object Element]",
             "function Element() { [native code] }"})
    public void prototypConstructor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      process(Element);\n"
            + "      process(Element.prototype);\n"
            + "      process(Element.prototype.constructor);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "  }\n"
            + "  function process(obj) {\n"
            + "    try {\n"
            + "      log(obj);\n"
            + "    } catch(e) { logEx(e) }\n"
            + "   }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"function Element() { [native code] }", "[object Element]",
             "function Element() { [native code] }"})
    public void prototypConstructorStandards() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    process(Element);\n"
            + "    process(Element.prototype);\n"
            + "    process(Element.prototype.constructor);\n"
            + "  }\n"
            + "  function process(obj) {\n"
            + "    log(obj);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0-0", "0-1", "2-5"})
    public void childElementCount() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    info(document.getElementById('emptyDiv'));\n"
            + "    info(document.getElementById('whitespaceDiv'));\n"
            + "    info(document.getElementById('testDiv'));\n"
            + "  }\n"
            + "  function info(e) {\n"
            + "    log(e.childElementCount + '-' + e.childNodes.length);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='emptyDiv'></div>\n"
            + "  <div id='whitespaceDiv'>\n"
            + "  </div>\n"
            + "  <div id='testDiv'>\n"
            + "    <div>first</div>\n"
            + "    <div>\n"
            + "      <span>second</span>\n"
            + "    </div>\n"
            + "  </div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"1-2", "3-7"})
    public void childElementCountTable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    info(document.getElementById('myTable'));\n"
            + "    info(document.getElementById('myTr'));\n"
            + "  }\n"
            + "  function info(e) {\n"
            + "    log(e.childElementCount + '-' + e.childNodes.length);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <table id='myTable'>\n"
            + "    <tr id='myTr'>\n"
            + "      <td>first</td>\n"
            + "      <td><div>second</div></td>\n"
            + "      <td>\n"
            + "        third\n"
            + "      </td>\n"
            + "    </tr>\n"
            + "  </table>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "false"})
    public void hasAttributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.body.hasAttributes());\n"
            + "    log(document.body.childNodes.item(1).hasAttributes());\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div></div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("Philippine eagle")
    public void matches() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var birds = document.getElementsByTagName('li');\n"
            + "    var found = false;"
            + "    for (var i = 0; i < birds.length; i++) {\n"
            + "      if (birds[i].matches && birds[i].matches('.endangered')) {\n"
            + "        log(birds[i].textContent);\n"
            + "        found = true;"
            + "      }\n"
            + "    }\n"
            + "    if (!found) {\n"
            + "      log('not found');\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <ul id='birds'>\n"
            + "    <li>Orange-winged parrot</li>\n"
            + "    <li class='endangered'>Philippine eagle</li>\n"
            + "    <li>Great white pelican</li>\n"
            + "  </ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "done"})
    public void matchesInvalidSelector() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var birds = document.getElementsByTagName('li');\n"
            + "    try {\n"
            + "      for (var i = 0; i < birds.length; i++) {\n"
            + "        if (birds[i].matches && birds[i].matches('invalidSelector!=:::x')) {\n"
            + "          log(birds[i].textContent);\n"
            + "        }\n"
            + "      }\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log('done');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <ul id='birds'>\n"
            + "    <li>Great white pelican</li>\n"
            + "  </ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"TypeError", "done"})
    public void matchesWindow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var docElem = document.documentElement;\n"
            + "    var matches = docElem.matchesSelector\n"
            + "         || docElem.mozMatchesSelector\n"
            + "         || docElem.webkitMatchesSelector\n"
            + "         || docElem.msMatchesSelector;\n"
            + "    try {\n"
            + "      matches.call(window, ':visible')\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log('done');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <ul id='birds'>\n"
            + "    <li>Great white pelican</li>\n"
            + "  </ul>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }


    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"div-02", "div-03", "div-01", "article-01", "null"})
    public void closest() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var el = document.getElementById('div-03');\n"
            + "    if (!el.closest) { log('no closest'); return }\n"

            + "    log(el.closest('#div-02').id);\n"
            + "    log(el.closest('div div').id);\n"
            + "    log(el.closest('article > div').id);\n"
            + "    log(el.closest(':not(div)').id);\n"

            + "    log(el.closest('span'));\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <article id='article-01'>\n"
            + "    <div id='div-01'>Here is div-01\n"
            + "      <div id='div-02'>Here is div-02\n"
            + "        <div id='div-03'>Here is div-03</div>\n"
            + "      </div>\n"
            + "    </div>\n"
            + "  </article>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * String.raw template as selector of matches().
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void matchesStringRaw() throws Exception {
        selectorArgument("log(e.matches(String.raw`.x`));");
    }

    /**
     * A String object as selector of matches().
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void matchesStringObject() throws Exception {
        selectorArgument("log(e.matches(new String('.x')));");
    }

    /**
     * The selector of matches() is converted to a string.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void matchesObjectToString() throws Exception {
        selectorArgument("log(e.matches({ toString: function() { return '.x'; } }));");
    }

    /**
     * The selector null of matches() is the type selector 'null'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false")
    public void matchesNull() throws Exception {
        selectorArgument("log(e.matches(null));");
    }

    /**
     * The selector undefined of matches() is the type selector 'undefined'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false")
    public void matchesUndefined() throws Exception {
        selectorArgument("log(e.matches(undefined));");
    }

    /**
     * A number as selector of matches() is invalid.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void matchesNumber() throws Exception {
        selectorArgument("log(e.matches(1));");
    }

    /**
     * The selector of matches() is required.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("TypeError")
    public void matchesNoArgument() throws Exception {
        selectorArgument("log(e.matches());");
    }

    /**
     * String.raw template as selector of closest().
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("outer")
    public void closestStringRaw() throws Exception {
        selectorArgument("log(e.closest(String.raw`#outer`).id);");
    }

    /**
     * The selector of closest() is converted to a string.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("outer")
    public void closestObjectToString() throws Exception {
        selectorArgument("log(e.closest({ toString: function() { return '#outer'; } }).id);");
    }

    /**
     * The selector null of closest() is the type selector 'null'.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("null")
    public void closestNull() throws Exception {
        selectorArgument("log(e.closest(null));");
    }

    /**
     * The selector of closest() is required.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("TypeError")
    public void closestNoArgument() throws Exception {
        selectorArgument("log(e.closest());");
    }

    private void selectorArgument(final String js) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "  <div id='outer'><p id='p' class='x'></p></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var e = document.getElementById('p');\n"
            + "  try {\n"
            + "    " + js + "\n"
            + "  } catch(ex) { logEx(ex); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "true", "true", "false", "false"})
    public void toggleAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d0 = document.getElementById('div0');\n"

            + "    if (!d0.toggleAttribute) { log('toggleAttribute missing'); return; }\n"
            + "    d0.toggleAttribute('hidden');"
            + "    log(d0.hidden);\n"

            + "    var d1 = document.getElementById('div1');"
            + "    d1.toggleAttribute('hidden');"
            + "    log(d1.hidden);\n"
            + "    var d2 = document.getElementById('div2');"
            + "    d2.toggleAttribute('hidden', true);"
            + "    log(d2.hidden);\n"
            + "    var d3 = document.getElementById('div3');"
            + "    d3.toggleAttribute('hidden', true);"
            + "    log(d3.hidden);\n"
            + "    var d4 = document.getElementById('div4');"
            + "    d4.toggleAttribute('hidden', false);"
            + "    log(d4.hidden);\n"
            + "    var d5 = document.getElementById('div5');"
            + "    d5.toggleAttribute('hidden', false);"
            + "    log(d5.hidden);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='div0' hidden />\n"
            + "  <div id='div1' />\n"
            + "  <div id='div2' hidden/>\n"
            + "  <div id='div3' />\n"
            + "  <div id='div4' hidden />\n"
            + "  <div id='div5' />\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "<div id=\"div1\"></div>"})
    public void after_noArgs_empty() throws Exception {
        modifySiblings("after", "after();", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#HtmlUnit"})
    public void after_noArgs_notEmpty() throws Exception {
        modifySiblings("after", "after();", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "<div id=\"div1\"></div>", "#HeHo",
             "childList", "1", "0", "[object HTMLDivElement]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "2", "<div id=\"div1\"></div>", "#HeHo"},
            EDGE = {"1", "2", "<div id=\"div1\"></div>", "#HeHo"},
            FF = {"1", "2", "<div id=\"div1\"></div>", "#HeHo"},
            FF_ESR = {"1", "2", "<div id=\"div1\"></div>", "#HeHo"})
    public void after_text_empty() throws Exception {
        modifySiblings("after", "after('HeHo');", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#HtmlUnit", "#HeHo",
             "childList", "1", "0", "[object HTMLDivElement]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#HtmlUnit", "#HeHo"},
            EDGE = {"1", "2", "#HtmlUnit", "#HeHo"},
            FF = {"1", "2", "#HtmlUnit", "#HeHo"},
            FF_ESR = {"1", "2", "#HtmlUnit", "#HeHo"})
    public void after_text_notEmpty() throws Exception {
        modifySiblings("after", "after('HeHo');", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "<div id=\"div1\"></div>", "<p></p>",
             "childList", "1", "0", "[object HTMLDivElement]", "null"})
    @HtmlUnitNYI(CHROME =  {"1", "2", "<div id=\"div1\"></div>", "<p></p>"},
            EDGE = {"1", "2", "<div id=\"div1\"></div>", "<p></p>"},
            FF = {"1", "2", "<div id=\"div1\"></div>", "<p></p>"},
            FF_ESR = {"1", "2", "<div id=\"div1\"></div>", "<p></p>"})
    public void after_p_empty() throws Exception {
        modifySiblings("after", "after(p0);", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#HtmlUnit", "<p></p>",
             "childList", "1", "0", "[object HTMLDivElement]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#HtmlUnit", "<p></p>"},
            EDGE = {"1", "2", "#HtmlUnit", "<p></p>"},
            FF = {"1", "2", "#HtmlUnit", "<p></p>"},
            FF_ESR = {"1", "2", "#HtmlUnit", "<p></p>"})
    public void after_p_notEmpty() throws Exception {
        modifySiblings("after", "after(p0);", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "<div id=\"div1\"></div>", "#[object Object]",
             "childList", "1", "0", "[object HTMLDivElement]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "2", "<div id=\"div1\"></div>", "#[object Object]"},
            EDGE = {"1", "2", "<div id=\"div1\"></div>", "#[object Object]"},
            FF = {"1", "2", "<div id=\"div1\"></div>", "#[object Object]"},
            FF_ESR = {"1", "2", "<div id=\"div1\"></div>", "#[object Object]"})
    public void after_o_empty() throws Exception {
        modifySiblings("after", "after({o: 1});", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#HtmlUnit", "#[object Object]",
             "childList", "1", "0", "[object HTMLDivElement]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#HtmlUnit", "#[object Object]"},
            EDGE = {"1", "2", "#HtmlUnit", "#[object Object]"},
            FF = {"1", "2", "#HtmlUnit", "#[object Object]"},
            FF_ESR = {"1", "2", "#HtmlUnit", "#[object Object]"})
    public void after_o_notEmpty() throws Exception {
        modifySiblings("after", "after({o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]",
             "childList", "3", "0", "[object HTMLDivElement]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]"},
            EDGE = {"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]"},
            FF = {"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]"},
            FF_ESR = {"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]"})
    public void after_many_notEmpty() throws Exception {
        modifySiblings("after", "after(p0, 'abcd', p0, {o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "<div id=\"div1\"></div>"})
    public void before_noArgs_empty() throws Exception {
        modifySiblings("before", "before();", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#HtmlUnit"})
    public void before_noArgs_notEmpty() throws Exception {
        modifySiblings("before", "before();", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2",  "#HeHo", "<div id=\"div1\"></div>",
             "childList", "1", "0", "null", "[object HTMLDivElement]"})
    @HtmlUnitNYI(CHROME = {"1", "2",  "#HeHo", "<div id=\"div1\"></div>"},
            EDGE = {"1", "2",  "#HeHo", "<div id=\"div1\"></div>"},
            FF = {"1", "2",  "#HeHo", "<div id=\"div1\"></div>"},
            FF_ESR = {"1", "2",  "#HeHo", "<div id=\"div1\"></div>"})
    public void before_text_empty() throws Exception {
        modifySiblings("before", "before('HeHo');", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#HeHo", "#HtmlUnit",
             "childList", "1", "0", "null", "[object HTMLDivElement]"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#HeHo", "#HtmlUnit"},
            EDGE = {"1", "2", "#HeHo", "#HtmlUnit"},
            FF = {"1", "2", "#HeHo", "#HtmlUnit"},
            FF_ESR = {"1", "2", "#HeHo", "#HtmlUnit"})
    public void before_text_notEmpty() throws Exception {
        modifySiblings("before", "before('HeHo');", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2",  "<p></p>", "<div id=\"div1\"></div>",
             "childList", "1", "0", "null", "[object HTMLDivElement]"})
    @HtmlUnitNYI(CHROME = {"1", "2",  "<p></p>", "<div id=\"div1\"></div>"},
            EDGE = {"1", "2",  "<p></p>", "<div id=\"div1\"></div>"},
            FF = {"1", "2",  "<p></p>", "<div id=\"div1\"></div>"},
            FF_ESR = {"1", "2",  "<p></p>", "<div id=\"div1\"></div>"})
    public void before_p_empty() throws Exception {
        modifySiblings("before", "before(p0);", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "<p></p>", "#HtmlUnit",
             "childList", "1", "0", "null", "[object HTMLDivElement]"})
    @HtmlUnitNYI(CHROME = {"1", "2", "<p></p>", "#HtmlUnit"},
            EDGE = {"1", "2", "<p></p>", "#HtmlUnit"},
            FF = {"1", "2", "<p></p>", "#HtmlUnit"},
            FF_ESR = {"1", "2", "<p></p>", "#HtmlUnit"})
    public void before_p_notEmpty() throws Exception {
        modifySiblings("before", "before(p0);", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#[object Object]", "<div id=\"div1\"></div>",
             "childList", "1", "0", "null", "[object HTMLDivElement]"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#[object Object]", "<div id=\"div1\"></div>"},
            EDGE = {"1", "2", "#[object Object]", "<div id=\"div1\"></div>"},
            FF = {"1", "2", "#[object Object]", "<div id=\"div1\"></div>"},
            FF_ESR = {"1", "2", "#[object Object]", "<div id=\"div1\"></div>"})
    public void before_o_empty() throws Exception {
        modifySiblings("before", "before({o: 1});", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#[object Object]", "#HtmlUnit",
             "childList", "1", "0", "null", "[object HTMLDivElement]"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#[object Object]", "#HtmlUnit"},
            EDGE = {"1", "2", "#[object Object]", "#HtmlUnit"},
            FF = {"1", "2", "#[object Object]", "#HtmlUnit"},
            FF_ESR = {"1", "2", "#[object Object]", "#HtmlUnit"})
    public void before_o_notEmpty() throws Exception {
        modifySiblings("before", "before({o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit",
             "childList", "3", "0", "null", "[object HTMLDivElement]"})
    @HtmlUnitNYI(CHROME = {"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit"},
            EDGE = {"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit"},
            FF = {"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit"},
            FF_ESR = {"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit"})
    public void before_many_notEmpty() throws Exception {
        modifySiblings("before", "before(p0, 'abcd', p0, {o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "0",
             "childList", "0", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "0"},
            EDGE = {"1", "0"},
            FF = {"1", "0"},
            FF_ESR = {"1", "0"})
    public void replaceWith_noArgs_empty() throws Exception {
        modifySiblings("replaceWith", "replaceWith();", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#HeHo",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "#HeHo"},
            EDGE = {"1", "1", "#HeHo"},
            FF = {"1", "1", "#HeHo"},
            FF_ESR = {"1", "1", "#HeHo"})
    public void replaceWith_text_notEmpty() throws Exception {
        modifySiblings("replaceWith", "replaceWith('HeHo');", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#HeHo",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "#HeHo"},
            EDGE = {"1", "1", "#HeHo"},
            FF = {"1", "1", "#HeHo"},
            FF_ESR = {"1", "1", "#HeHo"})
    public void replaceWith_text_empty() throws Exception {
        modifySiblings("replaceWith", "replaceWith('HeHo');", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "<p></p>",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "<p></p>"},
            EDGE = {"1", "1", "<p></p>"},
            FF = {"1", "1", "<p></p>"},
            FF_ESR = {"1", "1", "<p></p>"})
    public void replaceWith_p_notEmpty() throws Exception {
        modifySiblings("replaceWith", "replaceWith(p0);", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "<p></p>",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "<p></p>"},
            EDGE = {"1", "1", "<p></p>"},
            FF = {"1", "1", "<p></p>"},
            FF_ESR = {"1", "1", "<p></p>"})
    public void replaceWith_p_empty() throws Exception {
        modifySiblings("replaceWith", "replaceWith(p0);", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#[object Object]",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "#[object Object]"},
            EDGE = {"1", "1", "#[object Object]"},
            FF = {"1", "1", "#[object Object]"},
            FF_ESR = {"1", "1", "#[object Object]"})
    public void replaceWith_o_notEmpty() throws Exception {
        modifySiblings("replaceWith", "replaceWith({o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#[object Object]",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "#[object Object]"},
            EDGE = {"1", "1", "#[object Object]"},
            FF = {"1", "1", "#[object Object]"},
            FF_ESR = {"1", "1", "#[object Object]"})
    public void replaceWith_o_empty() throws Exception {
        modifySiblings("replaceWith", "replaceWith({o: 1});", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]",
             "childList", "4", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]"},
            EDGE = {"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]"},
            FF = {"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]"},
            FF_ESR = {"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]"})
    public void replaceWith_many_notEmpty() throws Exception {
        modifySiblings("replaceWith", "replaceWith(p0, 'abcd', div1, {o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "3", "<p></p>", "#abcd", "<div></div>",
             "childList", "3", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "3", "<p></p>", "#abcd", "<div></div>"},
            EDGE = {"1", "3", "<p></p>", "#abcd", "<div></div>"},
            FF = {"1", "3", "<p></p>", "#abcd", "<div></div>"},
            FF_ESR = {"1", "3", "<p></p>", "#abcd", "<div></div>"})
    public void replaceWith_many_many() throws Exception {
        modifySiblings("replaceWith", "replaceWith(p0, 'abcd', div1);", "<p>a</p><p>b</p>");
    }

    private void modifySiblings(final String check, final String call, final String content) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "  <div id='div0'><div id='div1'>" + content + "</div></div>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION

            + "  function test() {\n"

            + "    var config = { attributes: true, childList: true, characterData: true, subtree: true };\n"
            + "    var observer = new MutationObserver(function(mutations) {\n"
            + "      mutations.forEach(function(mutation) {\n"
            + "        log(mutation.type);\n"
            + "        log(mutation.addedNodes ? mutation.addedNodes.length : mutation.addedNodes);\n"
            + "        log(mutation.removedNodes ? mutation.removedNodes.length : mutation.removedNodes);\n"
            + "        log(mutation.previousSibling);\n"
            + "        log(mutation.nextSibling);\n"
            + "      });\n"
            + "    });\n"
            + "    observer.observe(document.getElementById('div0'), config);\n"

            + "    var d0 = document.getElementById('div0');\n"
            + "    var d1 = document.getElementById('div1');\n"

            + "    if (!d1." + check + ") { log('" + check + " missing'); return; }\n"

            + "    var p0 = document.createElement('p');\n"
            + "    var div1 = document.createElement('div');\n"

            + "    var children = d0.childNodes;\n"
            + "    log(children.length);\n"
            + "    d1." + call + "\n"
            + "    log(children.length);\n"
            + "    for(var i = 0; i < children.length; i++) {\n"
            + "      var child = children[i];\n"
            + "      if (child.textContent) {\n"
            + "        log('#' + child.textContent);\n"
            + "      } else {"
            + "        log(child.outerHTML);\n"
            + "      }\n"
            + "    }\n"

            + "  }\n"

            + "  test();"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0"})
    public void append_noArgs_empty() throws Exception {
        modifyChildren("append", "append();", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#HtmlUnit"})
    public void append_noArgs_notEmpty() throws Exception {
        modifyChildren("append", "append();", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "#HeHo",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "#HeHo"},
            EDGE = {"0", "1", "#HeHo"},
            FF = {"0", "1", "#HeHo"},
            FF_ESR = {"0", "1", "#HeHo"})
    public void append_text_empty() throws Exception {
        modifyChildren("append", "append('HeHo');", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#HtmlUnit", "#HeHo",
             "childList", "1", "0", "[object Text]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#HtmlUnit", "#HeHo"},
            EDGE = {"1", "2", "#HtmlUnit", "#HeHo"},
            FF = {"1", "2", "#HtmlUnit", "#HeHo"},
            FF_ESR = {"1", "2", "#HtmlUnit", "#HeHo"})
    public void append_text_notEmpty() throws Exception {
        modifyChildren("append", "append('HeHo');", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "<p></p>",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "<p></p>"},
            EDGE = {"0", "1", "<p></p>"},
            FF = {"0", "1", "<p></p>"},
            FF_ESR = {"0", "1", "<p></p>"})
    public void append_p_empty() throws Exception {
        modifyChildren("append", "append(p0);", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#HtmlUnit", "<p></p>",
             "childList", "1", "0", "[object Text]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#HtmlUnit", "<p></p>"},
            EDGE = {"1", "2", "#HtmlUnit", "<p></p>"},
            FF = {"1", "2", "#HtmlUnit", "<p></p>"},
            FF_ESR = {"1", "2", "#HtmlUnit", "<p></p>"})
    public void append_p_notEmpty() throws Exception {
        modifyChildren("append", "append(p0);", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "#[object Object]",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "#[object Object]"},
            EDGE = {"0", "1", "#[object Object]"},
            FF = {"0", "1", "#[object Object]"},
            FF_ESR = {"0", "1", "#[object Object]"})
    public void append_o_empty() throws Exception {
        modifyChildren("append", "append({o: 1});", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#HtmlUnit", "#[object Object]",
             "childList", "1", "0", "[object Text]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#HtmlUnit", "#[object Object]"},
            EDGE = {"1", "2", "#HtmlUnit", "#[object Object]"},
            FF = {"1", "2", "#HtmlUnit", "#[object Object]"},
            FF_ESR = {"1", "2", "#HtmlUnit", "#[object Object]"})
    public void append_o_notEmpty() throws Exception {
        modifyChildren("append", "append({o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]",
             "childList", "3", "0", "[object Text]", "null"})
    @HtmlUnitNYI(CHROME = {"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]"},
            EDGE = {"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]"},
            FF = {"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]"},
            FF_ESR = {"1", "4", "#HtmlUnit", "#abcd", "<p></p>", "#[object Object]"})
    public void append_many_notEmpty() throws Exception {
        modifyChildren("append", "append(p0, 'abcd', p0, {o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0"})
    public void prepend_noArgs_empty() throws Exception {
        modifyChildren("prepend", "prepend();", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#HtmlUnit"})
    public void prepend_noArgs_notEmpty() throws Exception {
        modifyChildren("prepend", "prepend();", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "#HeHo",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "#HeHo"},
            EDGE = {"0", "1", "#HeHo"},
            FF = {"0", "1", "#HeHo"},
            FF_ESR = {"0", "1", "#HeHo"})
    public void prepend_text_empty() throws Exception {
        modifyChildren("prepend", "prepend('HeHo');", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#HeHo", "#HtmlUnit",
             "childList", "1", "0", "null", "[object Text]"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#HeHo", "#HtmlUnit"},
            EDGE = {"1", "2", "#HeHo", "#HtmlUnit"},
            FF = {"1", "2", "#HeHo", "#HtmlUnit"},
            FF_ESR = {"1", "2", "#HeHo", "#HtmlUnit"})
    public void prepend_text_notEmpty() throws Exception {
        modifyChildren("prepend", "prepend('HeHo');", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "<p></p>",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "<p></p>"},
            EDGE = {"0", "1", "<p></p>"},
            FF = {"0", "1", "<p></p>"},
            FF_ESR = {"0", "1", "<p></p>"})
    public void prepend_p_empty() throws Exception {
        modifyChildren("prepend", "prepend(p0);", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "<p></p>", "#HtmlUnit",
             "childList", "1", "0", "null", "[object Text]"})
    @HtmlUnitNYI(CHROME = {"1", "2", "<p></p>", "#HtmlUnit"},
            EDGE = {"1", "2", "<p></p>", "#HtmlUnit"},
            FF = {"1", "2", "<p></p>", "#HtmlUnit"},
            FF_ESR = {"1", "2", "<p></p>", "#HtmlUnit"})
    public void prepend_p_notEmpty() throws Exception {
        modifyChildren("prepend", "prepend(p0);", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "#[object Object]",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "#[object Object]"},
            EDGE = {"0", "1", "#[object Object]"},
            FF = {"0", "1", "#[object Object]"},
            FF_ESR = {"0", "1", "#[object Object]"})
    public void prepend_o_empty() throws Exception {
        modifyChildren("prepend", "prepend({o: 1});", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "#[object Object]", "#HtmlUnit",
             "childList", "1", "0", "null", "[object Text]"})
    @HtmlUnitNYI(CHROME = {"1", "2", "#[object Object]", "#HtmlUnit"},
            EDGE = {"1", "2", "#[object Object]", "#HtmlUnit"},
            FF = {"1", "2", "#[object Object]", "#HtmlUnit"},
            FF_ESR = {"1", "2", "#[object Object]", "#HtmlUnit"})
    public void prepend_o_notEmpty() throws Exception {
        modifyChildren("prepend", "prepend({o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit",
             "childList", "3", "0", "null", "[object Text]"})
    @HtmlUnitNYI(CHROME = {"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit"},
            EDGE = {"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit"},
            FF = {"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit"},
            FF_ESR = {"1", "4", "#abcd", "<p></p>", "#[object Object]", "#HtmlUnit"})
    public void prepend_many_notEmpty() throws Exception {
        modifyChildren("prepend", "prepend(p0, 'abcd', p0, {o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0"})
    public void replaceChildren_noArgs_empty() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren();", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#HeHo",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "#HeHo"},
            EDGE = {"1", "1", "#HeHo"},
            FF = {"1", "1", "#HeHo"},
            FF_ESR = {"1", "1", "#HeHo"})
    public void replaceChildren_text_notEmpty() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren('HeHo');", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "#HeHo",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "#HeHo"},
            EDGE = {"0", "1", "#HeHo"},
            FF = {"0", "1", "#HeHo"},
            FF_ESR = {"0", "1", "#HeHo"})
    public void replaceChildren_text_empty() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren('HeHo');", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "<p></p>",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "<p></p>"},
            EDGE = {"1", "1", "<p></p>"},
            FF = {"1", "1", "<p></p>"},
            FF_ESR = {"1", "1", "<p></p>"})
    public void replaceChildren_p_notEmpty() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren(p0);", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "<p></p>",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "<p></p>"},
            EDGE = {"0", "1", "<p></p>"},
            FF = {"0", "1", "<p></p>"},
            FF_ESR = {"0", "1", "<p></p>"})
    public void replaceChildren_p_empty() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren(p0);", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "#[object Object]",
             "childList", "1", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "1", "#[object Object]"},
            EDGE = {"1", "1", "#[object Object]"},
            FF = {"1", "1", "#[object Object]"},
            FF_ESR = {"1", "1", "#[object Object]"})
    public void replaceChildren_o_notEmpty() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren({o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "#[object Object]",
             "childList", "1", "0", "null", "null"})
    @HtmlUnitNYI(CHROME = {"0", "1", "#[object Object]"},
            EDGE = {"0", "1", "#[object Object]"},
            FF = {"0", "1", "#[object Object]"},
            FF_ESR = {"0", "1", "#[object Object]"})
    public void replaceChildren_o_empty() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren({o: 1});", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]",
             "childList", "4", "1", "null", "null"})
    @HtmlUnitNYI(CHROME = {"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]"},
            EDGE = {"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]"},
            FF = {"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]"},
            FF_ESR = {"1", "4", "<p></p>", "#abcd", "<div></div>", "#[object Object]"})
    public void replaceChildren_many_notEmpty() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren(p0, 'abcd', div1, {o: 1});", "HtmlUnit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "3", "<p></p>", "#abcd", "<div></div>",
             "childList", "3", "2", "null", "null"})
    @HtmlUnitNYI(CHROME = {"2", "3", "<p></p>", "#abcd", "<div></div>"},
            EDGE = {"2", "3", "<p></p>", "#abcd", "<div></div>"},
            FF = {"2", "3", "<p></p>", "#abcd", "<div></div>"},
            FF_ESR = {"2", "3", "<p></p>", "#abcd", "<div></div>"})
    public void replaceChildren_many_many() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren(p0, 'abcd', div1);", "<p>a</p><p>b</p>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "3", "<p></p>", "#abcd", "<div></div>",
             "childList", "3", "4", "null", "null"})
    @HtmlUnitNYI(CHROME = {"4", "3", "<p></p>", "#abcd", "<div></div>"},
            EDGE = {"4", "3", "<p></p>", "#abcd", "<div></div>"},
            FF = {"4", "3", "<p></p>", "#abcd", "<div></div>"},
            FF_ESR = {"4", "3", "<p></p>", "#abcd", "<div></div>"})
    public void replaceChildren_many_many2() throws Exception {
        modifyChildren("replaceChildren", "replaceChildren(p0, 'abcd', div1);", "<p>a</p><p>b</p><p>c</p><p>d</p>");
    }

    private void modifyChildren(final String check, final String call, final String content) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "  <div id='div0'>" + content + "</div>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION

            + "  function test() {\n"

            + "    var config = { attributes: true, childList: true, characterData: true, subtree: true };\n"
            + "    var observer = new MutationObserver(function(mutations) {\n"
            + "      mutations.forEach(function(mutation) {\n"
            + "        log(mutation.type);\n"
            + "        log(mutation.addedNodes ? mutation.addedNodes.length : mutation.addedNodes);\n"
            + "        log(mutation.removedNodes ? mutation.removedNodes.length : mutation.removedNodes);\n"
            + "        log(mutation.previousSibling);\n"
            + "        log(mutation.nextSibling);\n"
            + "      });\n"
            + "    });\n"
            + "    observer.observe(document.getElementById('div0'), config);\n"

            + "    var d0 = document.getElementById('div0');\n"

            + "    if (!d0." + check + ") { log('" + check + " missing'); return; }\n"

            + "    var p0 = document.createElement('p');\n"
            + "    var div1 = document.createElement('div');\n"

            + "    var children = d0.childNodes;\n"
            + "    log(children.length);\n"
            + "    d0." + call + "\n"
            + "    log(children.length);\n"
            + "    for(var i = 0; i < children.length; i++) {\n"
            + "      var child = children[i];\n"
            + "      if (child.textContent) {\n"
            + "        log('#' + child.textContent);\n"
            + "      } else {"
            + "        log(child.outerHTML);\n"
            + "      }\n"
            + "    }\n"

            + "  }\n"

            + "  test();"
            + "</script>\n"

            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"0,0", "10,30", "22,64", "5,0", "5,0", "onscroll 5,0"},
            FF = {"0,0", "10,30", "22,64", "5,0", "type error", "5,0", "onscroll 5,0"},
            FF_ESR = {"0,0", "10,30", "22,64", "5,0", "type error", "5,0", "onscroll 5,0"})
    @HtmlUnitNYI(CHROME = {"0,0", "onscroll 10,30", "10,30", "onscroll 22,64", "22,64",
                           "onscroll 5,0", "5,0", "type error", "5,0"},
            EDGE = {"0,0", "onscroll 10,30", "10,30", "onscroll 22,64", "22,64",
                    "onscroll 5,0", "5,0", "type error", "5,0"},
            FF = {"0,0", "onscroll 10,30", "10,30", "onscroll 22,64", "22,64",
                  "onscroll 5,0", "5,0", "type error", "5,0"},
            FF_ESR = {"0,0", "onscroll 10,30", "10,30", "onscroll 22,64", "22,64",
                      "onscroll 5,0", "5,0", "type error", "5,0"})
    public void scrollBy() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div id='d' style='width: 100px;height: 99px;overflow: scroll;'>\n"
            + "<div style='width:10000px;height:10000px;background-color:blue;'></div>\n"
            + "</div>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.onscroll = (event) => { log('onscroll ' + d.scrollLeft + ',' + d.scrollTop); };"

            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollBy(10, 30);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollBy(12, 34);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollBy(-17, -100);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  try { d.scrollBy(44); } catch(e) { log('type error'); }\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"
            + "}\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0,0", "10,30", "22,64", "5,0", "49,0", "49,0", "onscroll 49,0"})
    @HtmlUnitNYI(CHROME = {"0,0", "onscroll 10,30", "10,30", "onscroll 22,64", "22,64",
                           "onscroll 5,0", "5,0", "onscroll 49,0", "49,0", "onscroll 49,0", "49,0"},
            EDGE = {"0,0", "onscroll 10,30", "10,30", "onscroll 22,64", "22,64",
                    "onscroll 5,0", "5,0", "onscroll 49,0", "49,0", "onscroll 49,0", "49,0"},
            FF = {"0,0", "onscroll 10,30", "10,30", "onscroll 22,64", "22,64",
                  "onscroll 5,0", "5,0", "onscroll 49,0", "49,0", "onscroll 49,0", "49,0"},
            FF_ESR = {"0,0", "onscroll 10,30", "10,30", "onscroll 22,64", "22,64",
                      "onscroll 5,0", "5,0", "onscroll 49,0", "49,0", "onscroll 49,0", "49,0"})
    public void scrollByOptions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div id='d' style='width: 100px;height: 99px;overflow: scroll;'>\n"
            + "<div style='width:10000px;height:10000px;background-color:blue;'></div>\n"
            + "</div>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.onscroll = (event) => { log('onscroll ' + d.scrollLeft + ',' + d.scrollTop); };"

            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollBy({left: 10, top: 30});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollBy({left: 12, top: 34});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollBy({left: -17, top: -100});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollBy({left: 44});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollBy({abcd: 7});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"
            + "}\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"0,0", "10,30", "12,34", "0,0", "0,0", "onscroll 0,0"},
            FF = {"0,0", "10,30", "12,34", "0,0", "type error", "0,0", "onscroll 0,0"},
            FF_ESR = {"0,0", "10,30", "12,34", "0,0", "type error", "0,0", "onscroll 0,0"})
    @HtmlUnitNYI(CHROME = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                           "onscroll 0,0", "0,0", "type error", "0,0"},
            EDGE = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                    "onscroll 0,0", "0,0", "type error", "0,0"},
            FF = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                  "onscroll 0,0", "0,0", "type error", "0,0"},
            FF_ESR = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                      "onscroll 0,0", "0,0", "type error", "0,0"})
    public void scrollTo() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div id='d' style='width: 100px;height: 99px;overflow: scroll;'>\n"
            + "<div style='width:10000px;height:10000px;background-color:blue;'></div>\n"
            + "</div>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.onscroll = (event) => { log('onscroll ' + d.scrollLeft + ',' + d.scrollTop); };"

            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollTo(10, 30);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollTo(12, 34);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollTo(-17, -100);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  try { d.scrollTo(44); } catch(e) { log('type error'); }\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"
            + "}\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0,0", "10,30", "12,34", "0,0", "44,0", "44,0", "onscroll 44,0"})
    @HtmlUnitNYI(CHROME = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                           "onscroll 0,0", "0,0", "onscroll 44,0", "44,0", "onscroll 44,0", "44,0"},
            EDGE = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                    "onscroll 0,0", "0,0", "onscroll 44,0", "44,0", "onscroll 44,0", "44,0"},
            FF = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                  "onscroll 0,0", "0,0", "onscroll 44,0", "44,0", "onscroll 44,0", "44,0"},
            FF_ESR = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                      "onscroll 0,0", "0,0", "onscroll 44,0", "44,0", "onscroll 44,0", "44,0"})
    public void scrollToOptions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div id='d' style='width: 100px;height: 99px;overflow: scroll;'>\n"
            + "<div style='width:10000px;height:10000px;background-color:blue;'></div>\n"
            + "</div>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.onscroll = (event) => { log('onscroll ' + d.scrollLeft + ',' + d.scrollTop); };"

            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollTo({left: 10, top: 30});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollTo({left: 12, top: 34});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollTo({left: -17, top: -100});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollTo({left: 44});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scrollTo({abcd: 7});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"
            + "}\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"0,0", "10,30", "12,34", "0,0", "0,0", "onscroll 0,0"},
            FF = {"0,0", "10,30", "12,34", "0,0", "type error", "0,0"},
            FF_ESR = {"0,0", "10,30", "12,34", "0,0", "type error", "0,0"})
    @HtmlUnitNYI(CHROME = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                           "onscroll 0,0", "0,0", "type error", "0,0"},
            EDGE = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                    "onscroll 0,0", "0,0", "type error", "0,0"},
            FF = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                  "onscroll 0,0", "0,0", "type error", "0,0"},
            FF_ESR = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                      "onscroll 0,0", "0,0", "type error", "0,0"})
    public void scroll() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div id='d' style='width: 100px;height: 99px;overflow: scroll;'>\n"
            + "<div style='width:10000px;height:10000px;background-color:blue;'></div>\n"
            + "</div>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.onscroll = (event) => { log('onscroll ' + d.scrollLeft + ',' + d.scrollTop); };"

            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scroll(10, 30);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scroll(12, 34);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scroll(-17, -100);\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  try { d.scroll(44); } catch(e) { log('type error'); }\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"
            + "}\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0,0", "10,30", "12,34", "0,0", "44,0", "44,0", "onscroll 44,0"})
    @HtmlUnitNYI(CHROME = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                           "onscroll 0,0", "0,0", "onscroll 44,0", "44,0", "onscroll 44,0", "44,0"},
            EDGE = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                    "onscroll 0,0", "0,0", "onscroll 44,0", "44,0", "onscroll 44,0", "44,0"},
            FF = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                  "onscroll 0,0", "0,0", "onscroll 44,0", "44,0", "onscroll 44,0", "44,0"},
            FF_ESR = {"0,0", "onscroll 10,30", "10,30", "onscroll 12,34", "12,34",
                      "onscroll 0,0", "0,0", "onscroll 44,0", "44,0", "onscroll 44,0", "44,0"})
    public void scrollOptions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='test()'>\n"
            + "<div id='d' style='width: 100px;height: 99px;overflow: scroll;'>\n"
            + "<div style='width:10000px;height:10000px;background-color:blue;'></div>\n"
            + "</div>"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var d = document.getElementById('d');\n"
            + "  d.onscroll = (event) => { log('onscroll ' + d.scrollLeft + ',' + d.scrollTop); };"

            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scroll({left: 10, top: 30});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scroll({left: 12, top: 34});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scroll({left: -17, top: -100});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scroll({left: 44});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"

            + "  d.scroll({abcd: 7});\n"
            + "  log(d.scrollLeft + ',' + d.scrollTop);\n"
            + "}\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "null", "t", "NotFoundError", "NotFoundError", "x", "null"})
    public void removeAttributeNodeResult() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var b = document.getElementById('b');\n"
            + "    var title = a.getAttributeNode('title');\n"
            + "    log(a.removeAttributeNode(title) === title);\n"
            + "    log(a.hasAttribute('title'));\n"
            + "    log(title.ownerElement);\n"
            + "    log(title.value);\n"
            + "    try { a.removeAttributeNode(title); log('no error'); } catch(e) { log(e.name); }\n"
            + "    try { a.removeAttributeNode(b.getAttributeNode('id')); log('no error'); } catch(e) { log(e.name); }\n"
            + "    b.setAttributeNS('http://www.w3.org/1999/xlink', 'xlink:href', 'x');\n"
            + "    var href = b.getAttributeNode('xlink:href');\n"
            + "    log(b.removeAttributeNode(href).value);\n"
            + "    log(b.getAttributeNode('xlink:href'));\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><p id='a' title='t'>x</p><p id='b'>y</p></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "1", "true", "true", "2", "null", "InUseAttributeError", "true", "2"})
    public void setAttributeNodeNS() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    a.setAttributeNS('urn:1', 'p:k', '0');\n"
            + "    a.removeAttribute('p:k');\n"
            + "    a.setAttributeNS('urn:2', 'o:k', '1');\n"
            + "    var first = a.getAttributeNode('o:k');\n"
            + "    a.removeAttributeNode(first);\n"
            + "    log(a.setAttributeNodeNS(first));\n"
            + "    log(a.getAttributeNS('urn:2', 'k'));\n"
            + "    log(first.ownerElement === a);\n"
            + "    var b = document.getElementById('b');\n"
            + "    b.setAttributeNS('urn:2', 'q:k', '2');\n"
            + "    var second = b.getAttributeNode('q:k');\n"
            + "    b.removeAttributeNode(second);\n"
            + "    log(a.setAttributeNodeNS(second) === first);\n"
            + "    log(a.getAttributeNS('urn:2', 'k'));\n"
            + "    log(first.ownerElement);\n"
            + "    try { b.setAttributeNodeNS(second); log('no error'); } catch(e) { log(e.name); }\n"
            + "    log(a.setAttributeNodeNS(second) === second);\n"
            + "    log(a.attributes.length);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><p id='a'>x</p><p id='b'>y</p></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "false", "t", "changed"})
    public void cloneNodeAttributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var a = document.getElementById('a');\n"
            + "    var clone = a.cloneNode(true);\n"
            + "    log(a.getAttributeNode('title').ownerElement === a);\n"
            + "    log(clone.getAttributeNode('title').ownerElement === clone);\n"
            + "    log(a.getAttributeNode('title') === clone.getAttributeNode('title'));\n"
            + "    clone.getAttributeNode('title').value = 'changed';\n"
            + "    log(a.title);\n"
            + "    log(clone.title);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><p id='a' title='t'>x</p></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"ariaAtomic ,aB,new,false", "ariaAutoComplete ,aB,new,false",
                "ariaBrailleLabel ,aB,new,false", "ariaBrailleRoleDescription ,aB,new,false",
                "ariaBusy ,aB,new,false", "ariaChecked ,aB,new,false", "ariaColCount ,aB,new,false",
                "ariaColIndex ,aB,new,false", "ariaColIndexText ,aB,new,false",
                "ariaColSpan ,aB,new,false", "ariaCurrent ,aB,new,false", "ariaDescription ,aB,new,false",
                "ariaDisabled ,aB,new,false", "ariaExpanded ,aB,new,false", "ariaHasPopup ,aB,new,false"})
    public void ariaReflection1() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['ariaAtomic', 'aria-atomic'], ['ariaAutoComplete', 'aria-autocomplete'],\n"
            + "      ['ariaBrailleLabel', 'aria-braillelabel'],\n"
            + "      ['ariaBrailleRoleDescription', 'aria-brailleroledescription'],\n"
            + "      ['ariaBusy', 'aria-busy'], ['ariaChecked', 'aria-checked'],\n"
            + "      ['ariaColCount', 'aria-colcount'], ['ariaColIndex', 'aria-colindex'],\n"
            + "      ['ariaColIndexText', 'aria-colindextext'], ['ariaColSpan', 'aria-colspan'],\n"
            + "      ['ariaCurrent', 'aria-current'], ['ariaDescription', 'aria-description'],\n"
            + "      ['ariaDisabled', 'aria-disabled'], ['ariaExpanded', 'aria-expanded'],\n"
            + "      ['ariaHasPopup', 'aria-haspopup']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('div');\n"
            + "      var res = [e[p[0]]];\n"
            + "      e.setAttribute(p[1], 'aB');\n"
            + "      res.push(e[p[0]]);\n"
            + "      e[p[0]] = 'new';\n"
            + "      res.push(e.getAttribute(p[1]));\n"
            + "      e[p[0]] = null;\n"
            + "      res.push(e.hasAttribute(p[1]));\n"
            + "      log(p[0] + ' ' + res);\n"
            + "    });\n"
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
    @Alerts({"ariaHidden ,aB,new,false", "ariaInvalid ,aB,new,false", "ariaKeyShortcuts ,aB,new,false",
                "ariaLabel ,aB,new,false", "ariaLevel ,aB,new,false", "ariaLive ,aB,new,false",
                "ariaModal ,aB,new,false", "ariaMultiLine ,aB,new,false",
                "ariaMultiSelectable ,aB,new,false", "ariaOrientation ,aB,new,false",
                "ariaPlaceholder ,aB,new,false", "ariaPosInSet ,aB,new,false", "ariaPressed ,aB,new,false",
                "ariaReadOnly ,aB,new,false", "ariaRelevant ,aB,new,false"})
    public void ariaReflection2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['ariaHidden', 'aria-hidden'], ['ariaInvalid', 'aria-invalid'],\n"
            + "      ['ariaKeyShortcuts', 'aria-keyshortcuts'], ['ariaLabel', 'aria-label'],\n"
            + "      ['ariaLevel', 'aria-level'], ['ariaLive', 'aria-live'], ['ariaModal', 'aria-modal'],\n"
            + "      ['ariaMultiLine', 'aria-multiline'], ['ariaMultiSelectable', 'aria-multiselectable'],\n"
            + "      ['ariaOrientation', 'aria-orientation'], ['ariaPlaceholder', 'aria-placeholder'],\n"
            + "      ['ariaPosInSet', 'aria-posinset'], ['ariaPressed', 'aria-pressed'],\n"
            + "      ['ariaReadOnly', 'aria-readonly'], ['ariaRelevant', 'aria-relevant']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('div');\n"
            + "      var res = [e[p[0]]];\n"
            + "      e.setAttribute(p[1], 'aB');\n"
            + "      res.push(e[p[0]]);\n"
            + "      e[p[0]] = 'new';\n"
            + "      res.push(e.getAttribute(p[1]));\n"
            + "      e[p[0]] = null;\n"
            + "      res.push(e.hasAttribute(p[1]));\n"
            + "      log(p[0] + ' ' + res);\n"
            + "    });\n"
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
    @Alerts({"ariaRequired ,aB,new,false", "ariaRoleDescription ,aB,new,false",
                "ariaRowCount ,aB,new,false", "ariaRowIndex ,aB,new,false",
                "ariaRowIndexText ,aB,new,false", "ariaRowSpan ,aB,new,false",
                "ariaSelected ,aB,new,false", "ariaSetSize ,aB,new,false", "ariaSort ,aB,new,false",
                "ariaValueMax ,aB,new,false", "ariaValueMin ,aB,new,false", "ariaValueNow ,aB,new,false",
                "ariaValueText ,aB,new,false", "role ,aB,new,false"})
    public void ariaReflection3() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['ariaRequired', 'aria-required'], ['ariaRoleDescription', 'aria-roledescription'],\n"
            + "      ['ariaRowCount', 'aria-rowcount'], ['ariaRowIndex', 'aria-rowindex'],\n"
            + "      ['ariaRowIndexText', 'aria-rowindextext'], ['ariaRowSpan', 'aria-rowspan'],\n"
            + "      ['ariaSelected', 'aria-selected'], ['ariaSetSize', 'aria-setsize'],\n"
            + "      ['ariaSort', 'aria-sort'], ['ariaValueMax', 'aria-valuemax'],\n"
            + "      ['ariaValueMin', 'aria-valuemin'], ['ariaValueNow', 'aria-valuenow'],\n"
            + "      ['ariaValueText', 'aria-valuetext'], ['role', 'role']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('div');\n"
            + "      var res = [e[p[0]]];\n"
            + "      e.setAttribute(p[1], 'aB');\n"
            + "      res.push(e[p[0]]);\n"
            + "      e[p[0]] = 'new';\n"
            + "      res.push(e.getAttribute(p[1]));\n"
            + "      e[p[0]] = null;\n"
            + "      res.push(e.hasAttribute(p[1]));\n"
            + "      log(p[0] + ' ' + res);\n"
            + "    });\n"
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
    @Alerts({"ariaHidden [] string true", "ariaHidden [x y] string true",
                "ariaHidden [true] string true", "ariaHidden [0] string true",
                "ariaHidden [null] object false", "ariaHidden [x] string true",
                "ariaHidden [null] object false", "role [] string true", "role [x y] string true",
                "role [true] string true", "role [0] string true", "role [null] object false",
                "role [x] string true", "role [null] object false"})
    public void ariaReflectionValues() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    ['ariaHidden', 'role'].forEach(p => {\n"
            + "      var attr = p === 'role' ? p : 'aria-hidden';\n"
            + "      var e = document.createElement('div');\n"
            + "      ['', 'x y', true, 0, undefined, 'x', null].forEach(v => {\n"
            + "        e[p] = v;\n"
            + "        log(p + ' [' + e[p] + '] ' + typeof e[p] + ' ' + e.hasAttribute(attr));\n"
            + "      });\n"
            + "    });\n"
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
    @Alerts({"null null", "label img"})
    public void ariaReflectionSvg() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var g = document.createElementNS('http://www.w3.org/2000/svg', 'g');\n"
            + "    log(g.ariaLabel + ' ' + g.role);\n"
            + "    g.ariaLabel = 'label';\n"
            + "    g.role = 'img';\n"
            + "    log(g.getAttribute('aria-label') + ' ' + g.getAttribute('role'));\n"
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
    @Alerts({"slot: [][][aBc][ x ]", "[new][][null][undefined][7]"})
    public void stringProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['slot', 'slot']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('b');\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'aBc', ' x '].forEach(v => { e.setAttribute(p[1], v); res.push(e[p[0]]); });\n"
            + "      log(p[0] + ': ' + res.map(v => '[' + v + ']').join(''));\n"
            + "\n"
            + "      res = [];\n"
            + "      ['new', '', null, undefined, 7].forEach(v => {\n"
            + "        e.setAttribute(p[1], 'old');\n"
            + "        e[p[0]] = v;\n"
            + "        res.push(e.getAttribute(p[1]));\n"
            + "      });\n"
            + "      log(res.map(v => '[' + v + ']').join(''));\n"
            + "    });\n"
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
    @Alerts({"", "0", "2 b true", "true", "x y z 3", "y z new"})
    public void partTokenList() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('b');\n"
            + "    log(e.part);\n"
            + "    log(e.part.length);\n"
            + "    e.setAttribute('part', 'a  b a');\n"
            + "    var list = e.part;\n"
            + "    log(list.length + ' ' + list[1] + ' ' + list.contains('b'));\n"
            + "    log(list === e.part);\n"
            + "    e.part = 'x y z';\n"
            + "    log(e.getAttribute('part') + ' ' + list.length);\n"
            + "    list.add('new');\n"
            + "    list.remove('x');\n"
            + "    log(e.getAttribute('part'));\n"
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
    @Alerts({"NoModificationAllowedError", "<p></p>"})
    public void insertAdjacentHTMLWithoutParentBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('p');\n"
            + "    try {\n"
            + "      e.insertAdjacentHTML('beforebegin', '<b>1</b>');\n"
            + "      log('inserted');\n"
            + "    } catch(ex) { log(ex.name); }\n"
            + "    log(e.outerHTML);\n"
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
    @Alerts({"null", "<p></p>"})
    public void insertAdjacentElementWithoutParentBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('p');\n"
            + "    log(e.insertAdjacentElement('beforebegin', document.createElement('i')));\n"
            + "    log(e.outerHTML);\n"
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
    @Alerts({"undefined", "<p></p>"})
    public void insertAdjacentTextWithoutParentBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('p');\n"
            + "    log(e.insertAdjacentText('beforebegin', 'text'));\n"
            + "    log(e.outerHTML);\n"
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
    @Alerts("NoModificationAllowedError")
    public void insertAdjacentHTMLDocumentElementBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.documentElement.insertAdjacentHTML('beforebegin', '<b>1</b>');\n"
            + "      log('inserted');\n"
            + "    } catch(ex) { log(ex.name); }\n"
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
    @Alerts({"2", "B"})
    public void insertAdjacentHTMLInFragmentBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var fragment = document.createDocumentFragment();\n"
            + "    fragment.appendChild(document.createElement('p'));\n"
            + "    fragment.firstChild.insertAdjacentHTML('beforebegin', '<b>1</b>');\n"
            + "    log(fragment.childNodes.length);\n"
            + "    log(fragment.firstChild.nodeName);\n"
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
    @Alerts({"NoModificationAllowedError", "<p></p>"})
    public void insertAdjacentHTMLWithoutParentAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('p');\n"
            + "    try {\n"
            + "      e.insertAdjacentHTML('afterend', '<b>1</b>');\n"
            + "      log('inserted');\n"
            + "    } catch(ex) { log(ex.name); }\n"
            + "    log(e.outerHTML);\n"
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
    @Alerts({"null", "<p></p>"})
    public void insertAdjacentElementWithoutParentAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('p');\n"
            + "    log(e.insertAdjacentElement('afterend', document.createElement('i')));\n"
            + "    log(e.outerHTML);\n"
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
    @Alerts({"undefined", "<p></p>"})
    public void insertAdjacentTextWithoutParentAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('p');\n"
            + "    log(e.insertAdjacentText('afterend', 'text'));\n"
            + "    log(e.outerHTML);\n"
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
    @Alerts("NoModificationAllowedError")
    public void insertAdjacentHTMLDocumentElementAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.documentElement.insertAdjacentHTML('afterend', '<b>1</b>');\n"
            + "      log('inserted');\n"
            + "    } catch(ex) { log(ex.name); }\n"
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
    @Alerts({"2", "P"})
    public void insertAdjacentHTMLInFragmentAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var fragment = document.createDocumentFragment();\n"
            + "    fragment.appendChild(document.createElement('p'));\n"
            + "    fragment.firstChild.insertAdjacentHTML('afterend', '<b>1</b>');\n"
            + "    log(fragment.childNodes.length);\n"
            + "    log(fragment.firstChild.nodeName);\n"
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
    @Alerts({"HierarchyRequestError/DOMException", "<p id=\"p\"><b id=\"b\"></b></p>"})
    public void insertAdjacentElementParentBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.getElementById('b').insertAdjacentElement('beforebegin', document.getElementById('p'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(document.getElementById('d').innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"HierarchyRequestError/DOMException", "<p id=\"p\"><b id=\"b\"></b></p>"})
    public void insertAdjacentElementParentAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.getElementById('b').insertAdjacentElement('afterend', document.getElementById('p'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(document.getElementById('d').innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"HierarchyRequestError/DOMException", "<p id=\"p\"><b id=\"b\"></b></p>"})
    public void insertAdjacentElementParentAfterBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.getElementById('b').insertAdjacentElement('afterbegin', document.getElementById('p'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(document.getElementById('d').innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"HierarchyRequestError/DOMException", "<p id=\"p\"><b id=\"b\"></b></p>"})
    public void insertAdjacentElementParentBeforeEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.getElementById('b').insertAdjacentElement('beforeend', document.getElementById('p'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(document.getElementById('d').innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"HierarchyRequestError/DOMException", "<p id=\"p\"><b id=\"b\"></b></p>"})
    public void insertAdjacentElementItselfAfterBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.getElementById('p').insertAdjacentElement('afterbegin', document.getElementById('p'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(document.getElementById('d').innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"HierarchyRequestError/DOMException", "<p id=\"p\"><b id=\"b\"></b></p>"})
    public void insertAdjacentElementItselfBeforeEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.getElementById('p').insertAdjacentElement('beforeend', document.getElementById('p'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(document.getElementById('d').innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"p", "<p id=\"p\"><b id=\"b\"></b></p>"})
    public void insertAdjacentElementItselfBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var p = document.getElementById('p');\n"
            + "    log(p.insertAdjacentElement('beforebegin', p).id);\n"
            + "    log(document.getElementById('d').innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void insertAdjacentElementDocumentElementBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.documentElement.insertAdjacentElement('beforebegin', document.createElement('i'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void insertAdjacentTextDocumentElementBeforeBegin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.documentElement.insertAdjacentText('beforebegin', 'text');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"p", "<p id=\"p\"><b id=\"b\"></b></p>"})
    public void insertAdjacentElementItselfAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var p = document.getElementById('p');\n"
            + "    log(p.insertAdjacentElement('afterend', p).id);\n"
            + "    log(document.getElementById('d').innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void insertAdjacentElementDocumentElementAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.documentElement.insertAdjacentElement('afterend', document.createElement('i'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HierarchyRequestError/DOMException")
    public void insertAdjacentTextDocumentElementAfterEnd() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try {\n"
            + "      document.documentElement.insertAdjacentText('afterend', 'text');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p id='p'><b id='b'></b></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "<p></p>"})
    public void insertAdjacentHTMLIllegalPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentHTML('unknown', '<b>1</b>');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "<p></p>"})
    public void insertAdjacentElementIllegalPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement('unknown', document.createElement('i'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "<p></p>"})
    public void insertAdjacentTextIllegalPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentText('unknown', 'text');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "<p></p>"})
    public void insertAdjacentHTMLEmptyPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentHTML('', '<b>1</b>');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "<p></p>"})
    public void insertAdjacentElementNullPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement(null, document.createElement('i'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"SyntaxError/DOMException", "<p></p>"})
    public void insertAdjacentTextUndefinedPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentText(undefined, 'text');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentElementTextNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement('beforebegin', document.createTextNode('text'));\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentElementFragment() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement('beforebegin', document.createDocumentFragment());\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentElementNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement('beforebegin', null);\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentElementString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement('beforebegin', 'text');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentElementStringIllegalPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement('unknown', 'text');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentHTMLNoArguments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentHTML();\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentHTMLOnlyPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentHTML('beforeend');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentHTMLOnlyIllegalPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentHTML('unknown');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentElementNoArguments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement();\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentElementOnlyPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement('beforeend');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentElementOnlyIllegalPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentElement('unknown');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentTextNoArguments() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentText();\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentTextOnlyPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentText('beforeend');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "<p></p>"})
    public void insertAdjacentTextOnlyIllegalPosition() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentText('unknown');\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inserted", "<p>null</p>"})
    public void insertAdjacentHTMLNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentHTML('beforeend', null);\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inserted", "<p>undefined</p>"})
    public void insertAdjacentHTMLUndefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentHTML('beforeend', undefined);\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inserted", "<p>null</p>"})
    public void insertAdjacentTextNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentText('beforeend', null);\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inserted", "<p>undefined</p>"})
    public void insertAdjacentTextUndefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.getElementById('d');\n"
            + "    try {\n"
            + "      d.firstChild.insertAdjacentText('beforeend', undefined);\n"
            + "      log('inserted');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(d.innerHTML);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'><div id='d'><p></p></div></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a/xhtml: 1", "a/svg: 1", "a/*: 2", "a/foo: 0", "a/empty: 0", "a/null: 0",
                "a/undefined: 0", "rect/xhtml: 0", "rect/svg: 1", "rect/*: 1", "rect/foo: 0",
                "rect/empty: 0", "rect/null: 0", "rect/undefined: 0", "*/xhtml: 1", "*/svg: 3", "*/*: 6",
                "*/foo: 1", "*/empty: 1", "*/null: 1", "*/undefined: 1", "A/xhtml: 0", "A/svg: 0",
                "A/*: 0", "A/foo: 0", "A/empty: 0", "A/null: 0", "A/undefined: 0", "foo/xhtml: 0",
                "foo/svg: 0", "foo/*: 2", "foo/foo: 1", "foo/empty: 1", "foo/null: 1", "foo/undefined: 1"})
    public void getElementsByTagNameNS_namespaces() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<a id='a1'>a</a><div id='d'><a>b</a><svg><a></a><rect></rect></svg></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var e = document.createElementNS(null, 'foo');\n"
            + "document.getElementById('d').appendChild(e);\n"
            + "var p = document.createElementNS('foo', 'x:foo');\n"
            + "document.getElementById('d').appendChild(p);\n"
            + "var XHTML = 'http://www.w3.org/1999/xhtml';\n"
            + "var SVG = 'http://www.w3.org/2000/svg';\n"
            + "function count(ns, name) {\n"
            + "  log(name + '/' + (ns === SVG ? 'svg' : ns === XHTML ? 'xhtml' : ns === '' ? 'empty' : ns) + ': ' + document.getElementById('d').getElementsByTagNameNS(ns, name).length);\n"
            + "}\n"
            + "['a', 'rect', '*', 'A', 'foo'].forEach(function(name) {\n"
            + "  [XHTML, SVG, '*', 'foo', '', null, undefined].forEach(function(ns) {\n"
            + "    count(ns, name);\n"
            + "  });\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
