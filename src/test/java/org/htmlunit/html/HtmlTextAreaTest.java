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
package org.htmlunit.html;

import org.htmlunit.HttpMethod;
import org.htmlunit.MockWebConnection;
import org.htmlunit.Page;
import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.javascript.host.event.KeyboardEvent;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HtmlTextArea}.
 *
 * @author Mike Bowler
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Sudhan Moghe
 * @author Amit Khanna
 * @author Ronald Brill
 */
public class HtmlTextAreaTest extends SimpleWebTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formSubmission() throws Exception {
        formSubmission("foo", "foo");
        formSubmission("\r\nfoo\r\n", "foo%0D%0A");
        formSubmission("\nfoo\n", "foo%0D%0A");
        formSubmission("\r\n\r\nfoo\r\n", "%0D%0Afoo%0D%0A");
    }

    private void formSubmission(final String textAreaText, final String expectedValue) throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "<form id='form1'>\n"
            + "<textarea name='textArea1'>" + textAreaText + "</textarea>\n"
            + "<input type='submit' id='mysubmit'/>\n"
            + "</form></body></html>";
        final HtmlPage page = loadPage(content);
        final MockWebConnection webConnection = getMockConnection(page);
        final HtmlForm form = page.getHtmlElementById("form1");

        final HtmlTextArea textArea = form.getTextAreaByName("textArea1");
        assertNotNull(textArea);

        final Page secondPage = page.getHtmlElementById("mysubmit").click();

        assertEquals("url", URL_FIRST + "?textArea1=" + expectedValue, secondPage.getUrl());
        assertSame("method", HttpMethod.GET, webConnection.getLastMethod());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formSubmission_NewValue() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "<form id='form1'>\n"
            + "<textarea name='textArea1'>foo</textarea>\n"
            + "<input type='submit' id='mysubmit'/>\n"
            + "</form></body></html>";
        final HtmlPage page = loadPage(content);
        final MockWebConnection webConnection = getMockConnection(page);
        final HtmlForm form = page.getHtmlElementById("form1");

        final HtmlTextArea textArea = form.getTextAreaByName("textArea1");
        textArea.setText("Flintstone");
        final Page secondPage = page.getHtmlElementById("mysubmit").click();

        assertEquals("url", URL_FIRST + "?textArea1=Flintstone", secondPage.getUrl());
        assertSame("method", HttpMethod.GET, webConnection.getLastMethod());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void getText() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "<form id='form1'>\n"
            + "<textarea name='textArea1'> foo \n bar </textarea>\n"
            + "</form></body></html>";
        final HtmlPage page = loadPage(content);
        final HtmlForm form = page.getHtmlElementById("form1");

        final HtmlTextArea textArea = form.getTextAreaByName("textArea1");
        assertNotNull(textArea);
        assertEquals("White space must be preserved!", " foo \n bar ", textArea.getText());
        assertEquals(" foo \n bar ", textArea.getDefaultValue());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(" foo \n bar\n test\n a <p>html snippet</p>\n")
    public void asNormalizedText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head>\n"
            + "<body>\n"
            + "<textarea id='tester'> foo \n bar\r\n test\r a "
            + "<p>html snippet</p>\n"
            + "</textarea>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        final HtmlTextArea textArea = page.getHtmlElementById("tester");

        assertEquals(getExpectedAlerts()[0], textArea.getText());

        assertEquals(getExpectedAlerts()[0], textArea.asNormalizedText());
        assertEquals(getExpectedAlerts()[0], page.asNormalizedText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("HtmlUnit")
    public void asNormalizedTextTypedText() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "</head>\n"
            + "<body>\n"
            + "<textarea id='tester'> foo \n bar\r\n test\r a "
            + "<p>html snippet</p>\n"
            + "</textarea>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        final HtmlTextArea textArea = page.getHtmlElementById("tester");
        textArea.select();
        textArea.type("HtmlUnit");

        assertEquals(getExpectedAlerts()[0], textArea.getText());

        assertEquals(getExpectedAlerts()[0], textArea.asNormalizedText());
        assertEquals(getExpectedAlerts()[0], page.asNormalizedText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void asXml() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "<form id='form1'>\n"
            + "<textarea name='textArea1'> foo \n bar </textarea>\n"
            + "<textarea name='textArea2'></textarea>\n"
            + "<textarea name='textArea3'>1 &lt; 2 &amp; 3 &gt; 2</textarea>\n"
            + "</form></body></html>";
        final HtmlPage page = loadPage(content);
        final HtmlForm form = page.getHtmlElementById("form1");

        final HtmlTextArea textArea1 = form.getTextAreaByName("textArea1");
        final String expected1 = "<textarea name=\"textArea1\"> foo \n bar </textarea>";
        assertEquals(expected1, textArea1.asXml());
        assertTrue(form.asXml(), form.asXml().contains(expected1));

        final HtmlTextArea textArea2 = form.getTextAreaByName("textArea2");
        assertEquals("<textarea name=\"textArea2\"></textarea>", textArea2.asXml());

        final HtmlTextArea textArea3 = form.getTextAreaByName("textArea3");
        assertEquals("<textarea name=\"textArea3\">1 &lt; 2 &amp; 3 &gt; 2</textarea>", textArea3.asXml());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void preventDefault() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function handler(e) {\n"
            + "    if (e && e.target.value.length > 2)\n"
            + "      e.preventDefault();\n"
            + "    else if (!e && window.event.srcElement.value.length > 2)\n"
            + "      return false;\n"
            + "  }\n"
            + "  function init() {\n"
            + "    document.getElementById('text1').onkeydown = handler;\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='init()'>\n"
            + "<textarea id='text1'></textarea>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        final HtmlTextArea text1 = page.getHtmlElementById("text1");
        text1.type("abcd");
        assertEquals("abc", text1.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void type() throws Exception {
        final String html = DOCTYPE_HTML + "<html><head></head><body><textarea id='t'></textarea></body></html>";
        final HtmlPage page = loadPage(html, null);
        final HtmlTextArea t = page.getHtmlElementById("t");
        t.type("abc");
        assertEquals("abc", t.getText());
        t.type('\b');
        assertEquals("ab", t.getText());
        t.type('\b');
        assertEquals("a", t.getText());
        t.type('\b');
        assertEquals("", t.getText());
        t.type('\b');
        assertEquals("", t.getText());
        t.type("ab\ncd");
        assertEquals("ab\ncd", t.getText());
        t.type("\r\nef");
        assertEquals("ab\ncd\nef", t.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void typeWithSelection() throws Exception {
        final String html = DOCTYPE_HTML + "<html><head></head><body><textarea id='t'></textarea></body></html>";
        final HtmlPage page = loadPage(html, null);
        final HtmlTextArea t = page.getHtmlElementById("t");
        t.type("abc");
        assertEquals("abc", t.getText());

        t.setSelectionStart(1);
        t.setSelectionEnd(3);
        t.type('x');
        assertEquals("ax", t.getText());

        t.setSelectionStart(0);
        t.setSelectionEnd(0);
        t.type('y');
        assertEquals("yax", t.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void typeWhileDisabled() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body><textarea id='t' disabled='disabled'></textarea></body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlTextArea t = page.getHtmlElementById("t");
        t.type("abc");
        assertEquals("", t.getText());
    }

    /**
     * Style=visibility:hidden should not affect getText().
     * @throws Exception if the test fails
     */
    @Test
    public void getTextAndVisibility() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "<form id='form1'>\n"
            + "<textarea name='textArea1' style='visibility:hidden'> foo \n bar "
            + "</textarea>\n"
            + "</form></body></html>";
        final HtmlPage page = loadPage(content);
        final HtmlForm form = page.getHtmlElementById("form1");
        final HtmlTextArea textArea = form.getTextAreaByName("textArea1");
        assertNotNull(textArea);
        assertEquals(" foo \n bar ", textArea.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void typeLeftArrow() throws Exception {
        final String html = DOCTYPE_HTML + "<html><head></head><body><textarea id='t'></textarea></body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlTextArea t = page.getHtmlElementById("t");
        t.type('t');
        t.type('e');
        t.type('t');
        assertEquals("tet", t.getText());
        t.type(KeyboardEvent.DOM_VK_LEFT);
        assertEquals("tet", t.getText());
        t.type('s');
        assertEquals("test", t.getText());
        t.type(KeyboardEvent.DOM_VK_SPACE);
        assertEquals("tes t", t.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void typeDelKey() throws Exception {
        final String html = DOCTYPE_HTML + "<html><head></head><body><textarea id='t'></textarea></body></html>";
        final HtmlPage page = loadPage(html);
        final HtmlTextArea t = page.getHtmlElementById("t");
        t.type('t');
        t.type('e');
        t.type('t');
        assertEquals("tet", t.getText());
        t.type(KeyboardEvent.DOM_VK_LEFT);
        t.type(KeyboardEvent.DOM_VK_LEFT);
        assertEquals("tet", t.getText());
        t.type(KeyboardEvent.DOM_VK_DELETE);
        assertEquals("tt", t.getText());
    }

    /**
     * Make sure removeFocus does not throw.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void removeFocus() throws Exception {
        final String html = DOCTYPE_HTML + "<html><head></head><body><textarea id='t'></textarea></body></html>";
        final HtmlPage page = loadPage(html, null);
        final HtmlTextArea t = page.getHtmlElementById("t");
        t.removeFocus();
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void typingAndClone() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html>\n"
            + "<head></head>\n"
            + "<body>\n"
            + "<form id='form1'>\n"
            + "  <textarea id='foo'></textarea>\n"
            + "</form>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(htmlContent);

        HtmlTextArea input = (HtmlTextArea) page.getElementById("foo");
        input = (HtmlTextArea) input.cloneNode(true);
        input.type("4711");
        assertEquals("4711", input.getText());
        assertEquals("", input.getTextContent());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void typingAndReset() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html>\n"
            + "<head></head>\n"
            + "<body>\n"
            + "<form id='form1'>\n"
            + "  <textarea id='foo'></textarea>\n"
            + "</form>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(htmlContent);

        final HtmlTextArea input = (HtmlTextArea) page.getElementById("foo");

        input.type("4711");
        input.reset();
        input.type("0815");

        assertEquals("0815", input.getText());
        assertEquals("", input.getTextContent());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void typingAndSetTextContent() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html>\n"
            + "<head></head>\n"
            + "<body>\n"
            + "<form id='form1'>\n"
            + "  <textarea id='foo'></textarea>\n"
            + "</form>\n"
            + "</body></html>";

        final HtmlPage page = loadPage(htmlContent);

        final HtmlTextArea input = (HtmlTextArea) page.getElementById("foo");

        input.type("4711");
        input.setTextContent("");
        input.type("0815");

        assertEquals("47110815", input.getText());
        assertEquals("", input.getTextContent());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void asXmlSupplementaryCodePoint() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<textarea id='t'>a</textarea>"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        final HtmlTextArea textArea = page.getHtmlElementById("t");
        textArea.setText("x\uD83D\uDE00&y");
        assertEquals("<textarea id=\"t\">x\uD83D\uDE00&amp;y</textarea>", textArea.asXml().trim());
    }


    /**
     * Quotes are not escaped in the text of a textarea (like in all other text).
     *
     * @throws Exception if the test fails
     */
    @Test
    public void asXmlQuotes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "<textarea id='t'>a</textarea>"
            + "</body></html>";

        final HtmlPage page = loadPage(html);
        final HtmlTextArea textArea = page.getHtmlElementById("t");
        textArea.setText("a\"b'c<d");
        assertEquals("<textarea id=\"t\">a\"b'c&lt;d</textarea>", textArea.asXml().trim());
    }

}
