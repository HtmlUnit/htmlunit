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
package org.htmlunit.javascript;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

import org.htmlunit.BrowserVersion;
import org.htmlunit.CollectingAlertHandler;
import org.htmlunit.FailingHttpStatusCodeException;
import org.htmlunit.HttpHeader;
import org.htmlunit.HttpMethod;
import org.htmlunit.MockWebConnection;
import org.htmlunit.ScriptException;
import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.ContextFactory;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Script;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlButtonInput;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlFrame;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlScript;
import org.htmlunit.html.HtmlTextInput;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.UrlUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link JavaScriptEngine}.
 *
 * @author Mike Bowler
 * @author Noboru Sinohara
 * @author Darrell DeBoer
 * @author Ben Curren
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author David K. Taylor
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Carsten Steul
 */
public class JavaScriptEngineTest extends SimpleWebTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void setJavascriptEnabled_false() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + "  document.form1.textfield1 = 'blue'"
            + "</script></head><body>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='text' name='textfield1' id='textfield1' value='foo' />\n"
            + "  <input type='text' name='textfield2' id='textfield2'/>\n"
            + "</form>\n"
            + "</body></html>";

        getWebClientWithMockWebConnection().getOptions().setJavaScriptEnabled(false);

        final HtmlPage page = loadPageWithAlerts(html);

        final HtmlTextInput textInput = page.getHtmlElementById("textfield1");
        assertEquals("foo", textInput.getValueAttribute());
        assertEquals("foo", textInput.getValue());
    }

    /**
     * Tries to set the value of a text input field.
     * @throws Exception if the test fails
     */
    @Test
    public void setInputValue() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + "function doTest() {\n"
            + "  document.form1.textfield1.value = 'blue'"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='text' name='textfield1' id='textfield1' value='foo' />\n"
            + "  <input type='text' name='textfield2' id='textfield2'/>\n"
            + "</form>\n"
            + "</body></html>";
        final List<String> collectedAlerts = null;
        final HtmlPage page = loadPage(content, collectedAlerts);

        final HtmlTextInput textInput = page.getHtmlElementById("textfield1");
        assertEquals("foo", textInput.getValueAttribute());
        assertEquals("blue", textInput.getValue());
    }

    /**
     * Checks that a dynamically compiled function works in the scope of its birth and not the other window.
     * @throws Exception if the test fails
     */
    @Test
    public void scopeOfNewFunctionCalledFormOtherWindow() throws Exception {
        final String firstContent = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "var foo = 'foo';\n"
            + "var test = new Function('alert(foo);');\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <iframe src='page2.html'/>\n"
            + "</body>\n"
            + "</html>";

        final String secondContent = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "var foo = 'foo2';\n"
            + "parent.test();\n"
            + "var f = parent.test;\n"
            + "f();\n"
            + "</script></head></html>";

        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setDefaultResponse(secondContent);
        webConnection.setResponse(URL_FIRST, firstContent);
        client.setWebConnection(webConnection);

        final String[] expectedAlerts = {"foo", "foo", "foo"};

        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));
        client.getPage(URL_FIRST);

        assertEquals(expectedAlerts, collectedAlerts);
    }

    /**
     * If a reference has been hold on a page and the page is not
     * anymore the one contained in "its" window, JavaScript should not be executed.
     * @throws Exception if the test fails
     */
    @Test
    public void scopeInInactivePage() throws Exception {
        final String firstContent = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "var foo = 'foo';\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <a href='page2.html'>to page 2</a>\n"
            + "  <div id='testdiv' onclick='alert(foo)'>foo</div>\n"
            + "</body>\n"
            + "</html>";

        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setDefaultResponse("<html></html>");
        webConnection.setResponse(URL_FIRST, firstContent);
        client.setWebConnection(webConnection);

        final String[] expectedAlerts = {"foo"};

        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));
        final HtmlPage page = client.getPage(URL_FIRST);
        final HtmlElement div = page.getHtmlElementById("testdiv");

        div.click();
        assertEquals(expectedAlerts, collectedAlerts);
        collectedAlerts.clear();

        page.getAnchors().get(0).click();

        // ignore response, and click in the page again that is not "active" anymore
        div.click();
        assertEquals(Collections.emptyList(), collectedAlerts);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("got here")
    public void externalScript() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title><script src='/foo.js' id='script1'/>\n"
            + "</head><body>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='text' name='textfield1' id='textfield1' value='foo' />\n"
            + "  <input type='text' name='textfield2' id='textfield2'/>\n"
            + "</form>\n"
            + "</body></html>";

        final String jsContent = "alert('got here');\n";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "foo.js"), jsContent,
                "text/javascript");

        final HtmlPage page = loadPageWithAlerts(html);
        final HtmlScript htmlScript = page.getHtmlElementById("script1");
        assertNotNull(htmlScript);
    }

    /**
     * An odd case, if two external scripts are referenced and the &lt;script&gt; element
     * of the first contain a comment which contain an apostrophe, then the second script
     * is ignored. Bug #632.
     * @throws Exception if the test fails
     */
    @Test
    public void externalScriptWithApostrophesInComment() throws Exception {
        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();

        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title>\n"
            + "<script src='/foo.js' id='script1'><!-- this shouldn't be a problem --></script>\n"
            + "<script src='/foo2.js' id='script2'><!-- this shouldn't be a problem --></script>\n"
            + "</head><body>\n"
            + "<p>hello world</p>\n"
            + "</body></html>";

        webConnection.setResponse(URL_FIRST, htmlContent);
        webConnection.setResponse(new URL(URL_FIRST, "foo.js"), "alert('got here');", "text/javascript");
        webConnection.setResponse(new URL(URL_FIRST, "foo2.js"), "alert('got here 2');", "text/javascript");
        client.setWebConnection(webConnection);

        final String[] expectedAlerts = {"got here", "got here 2"};
        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        final HtmlPage page = client.getPage(URL_FIRST);
        assertEquals(expectedAlerts, collectedAlerts);

        assertNotNull(page.getHtmlElementById("script1"));
        assertNotNull(page.getHtmlElementById("script2"));
    }

    /**
     * Test that the URL of the page containing the script is contained in the exception's message.
     * @throws Exception if the test fails
     */
    @Test
    public void scriptErrorContainsPageUrl() throws Exception {
        // embedded script
        final String content1 = DOCTYPE_HTML
            + "<html><head><script>a.foo</script>\n"
            + "</head><body>\n"
            + "</body></html>";

        final ScriptException e1 = Assertions.assertThrows(ScriptException.class,
            () -> loadPageWithAlerts(content1));
        assertTrue(e1.getMessage().contains(URL_FIRST.toString()));

        // external script
        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();

        final String content2 = DOCTYPE_HTML
            + "<html><head><title>foo</title><script src='/foo.js'/>\n"
            + "</head><body>\n"
            + "</body></html>";

        final String jsContent = "a.foo = 213;\n";

        webConnection.setResponse(URL_FIRST, content2);
        final URL urlScript = new URL(URL_FIRST, "foo.js");
        webConnection.setResponse(urlScript, jsContent, "text/javascript");
        client.setWebConnection(webConnection);

        final ScriptException e2 = Assertions.assertThrows(ScriptException.class,
            () -> client.getPage(URL_FIRST));
        assertTrue(e2.getMessage(), e2.getMessage().contains(urlScript.toString()));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("gZip")
    public void externalScriptGZipEncoded() throws Exception {
        final MockWebConnection webConnection = getMockWebConnection();

        final String jsContent = "function doTest() { alert('gZip'); }";
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipper = new GZIPOutputStream(bytes)) {
            gzipper.write(jsContent.getBytes(StandardCharsets.US_ASCII));
        }

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Content-Encoding", "gzip"));
        webConnection.setResponse(new URL(URL_FIRST, "foo.js"),
                bytes.toByteArray(), 200, "OK", "text/javascript", headers);

        final String htmlContent = DOCTYPE_HTML
            + "<html><head>\n"
            + "<title>foo</title>\n"
            + "<script src='/foo.js'></script>\n"
            + "</head><body onload='doTest()'>\n"
            + "</body></html>";

        loadPageWithAlerts(htmlContent);
    }

    /**
     * Test for a javascript which points to an empty gzip encoded file (bug 3566999).
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("done")
    public void externalScriptEmptyGZipEncoded() throws Exception {
        final MockWebConnection webConnection = getMockWebConnection();

        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            bytes.write("".getBytes(StandardCharsets.US_ASCII));

            final List<NameValuePair> headers = new ArrayList<>();
            headers.add(new NameValuePair(HttpHeader.CONTENT_LENGTH, "0"));
            headers.add(new NameValuePair("Content-Encoding", "gzip"));
            webConnection.setResponse(new URL(URL_FIRST, "foo.js"),
                    bytes.toByteArray(), 200, "OK", "text/javascript", headers);
        }

        final String htmlContent = DOCTYPE_HTML
            + "<html><head>\n"
            + "<title>foo</title>\n"
            + "<script src='/foo.js'></script>\n"
            + "</head><body onload='alert(\"done\");'>\n"
            + "</body></html>";

        loadPageWithAlerts(htmlContent);
    }

    /**
     * Test for a javascript which points to a broken gzip encoded file (bug 3563712).
     * @throws Exception if an error occurs
     */
    @Test
    public void externalScriptBrokenGZipEncoded() throws Exception {
        final MockWebConnection webConnection = getMockWebConnection();

        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            final String jsContent = "function doTest() { alert('gZip'); }";
            bytes.write(jsContent.getBytes(StandardCharsets.US_ASCII));

            final List<NameValuePair> headers = new ArrayList<>();
            headers.add(new NameValuePair("Content-Encoding", "gzip"));
            webConnection.setResponse(new URL(URL_FIRST, "foo.js"),
                    bytes.toByteArray(), 200, "OK", "text/javascript", headers);
        }

        final String htmlContent = DOCTYPE_HTML
            + "<html><head>\n"
            + "<title>foo</title>\n"
            + "<script src='/foo.js'></script>\n"
            + "</head><body onload='doTest();alert(\"done\");'>\n"
            + "</body></html>";

        // the script can't be decoded and is not executed (like a network error);
        // therefore doTest() is not defined
        final ScriptException e = assertThrows(ScriptException.class, () -> loadPageWithAlerts(htmlContent));
        assertTrue(e.getMessage(), e.getMessage().contains("doTest"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void referencingVariablesFromOneScriptToAnother_Regression() throws Exception {
        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();

        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title><script src='./test.js'></script>\n"
            + "<script>var testLocalVariable = new Array();</script>\n"
            + "</head><body onload='testNestedMethod();' >\n"
            + "<form name='form1' method='POST' action='../foo' >\n"
            + "  <input type='submit' value='Login' name='loginButton'>\n"
            + "</form></body></html>";

        final String jsContent
            = "function testNestedMethod() {\n"
            + "  if (testLocalVariable == null)\n"
            + "    testLocalVariable = 'foo';\n"
            + "} ";

        webConnection.setResponse(URL_FIRST, htmlContent);
        webConnection.setResponse(new URL(URL_FIRST, "test.js"), jsContent, "text/javascript");
        client.setWebConnection(webConnection);

        final HtmlPage page = client.getPage(URL_FIRST);
        assertEquals("foo", page.getTitleText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void javaScriptUrl() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><script language='javascript'>\n"
            + "var f1 = '<html><head><title>frame1</title></head><body><h1>frame1</h1></body></html>';\n"
            + "var f2 = '<html><head><title>frame2</title></head><body><h1>frame2</h1></body></html>';\n"
            + "</script></head>\n"
            + "<frameset border='0' frameborder='0' framespacing='0' rows='100,*'>\n"
            + "  <frame id='frame1' src='javascript:parent.f1'/>\n"
            + "  <frame id='frame2' src='javascript:parent.f2'/>\n"
            + "</frameset></html>";

        final HtmlPage page = loadPage(htmlContent, null);

        final HtmlPage page1 = (HtmlPage) ((HtmlFrame) page.getHtmlElementById("frame1")).getEnclosedPage();
        final HtmlPage page2 = (HtmlPage) ((HtmlFrame) page.getHtmlElementById("frame2")).getEnclosedPage();

        assertNotNull("page1", page1);
        assertNotNull("page2", page2);

        assertEquals("frame1", page1.getTitleText());
        assertEquals("frame2", page2.getTitleText());
    }

    /**
     * When using the syntax this.something in an onclick handler, "this" must represent
     * the object being clicked, not the window. Regression test.
     * @throws Exception if the test fails
     */
    @Test
    public void thisDotInOnClick() throws Exception {
        final String htmlContent = DOCTYPE_HTML
             + "<html><head><title>First</title><script>function foo(message){alert(message);}</script><body>\n"
             + "<form name='form1'><input type='submit' name='button1' onClick='foo(this.name)'></form>\n"
             + "</body></html>";

        final List<String> collectedAlerts = new ArrayList<>();
        final HtmlPage page = loadPage(htmlContent, collectedAlerts);
        assertEquals("First", page.getTitleText());

        page.getFormByName("form1").getInputByName("button1").click();

        final String[] expectedAlerts = {"button1"};
        assertEquals(expectedAlerts, collectedAlerts);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void functionDefinedInExternalFile_CalledFromInlineScript() throws Exception {
        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();

        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title><script src='./test.js'></script>\n"
            + "</head><body>\n"
            + "  <script>externalMethod()</script>\n"
            + "</body></html>";

        final String jsContent
            = "function externalMethod() {\n"
            + "    alert('Got to external method');\n"
            + "} ";

        webConnection.setResponse(
            new URL("http://first/index.html"),
            htmlContent);
        webConnection.setResponse(
            new URL("http://first/test.js"),
            jsContent, "text/javascript");
        client.setWebConnection(webConnection);

        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        final HtmlPage page = client.getPage("http://first/index.html");
        assertEquals("foo", page.getTitleText());
        assertEquals(new String[] {"Got to external method"}, collectedAlerts);
    }

    /**
     * Regression test for
     * <a href="https://sourceforge.net/tracker/?func=detail&atid=448266&aid=1552746&group_id=47038">
     * https://sourceforge.net/tracker/?func=detail&amp;atid=448266&amp;aid=1552746&amp;group_id=47038</a>.
     * @throws Exception if the test fails
     */
    @Test
    public void externalScriptWithNewLineBeforeClosingScriptTag() throws Exception {
        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();

        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>foo</title>\n"
            + "</head><body>\n"
            + "<script src='test.js'>\n</script>\n" // \n between opening and closing tag is important
            + "</body></html>";

        final String jsContent
            = "function externalMethod() {\n"
            + "    alert('Got to external method');\n"
            + "}\n"
            + "externalMethod();\n";

        webConnection.setResponse(URL_FIRST, htmlContent);
        webConnection.setDefaultResponse(jsContent, 200, "OK", "text/javascript");
        client.setWebConnection(webConnection);

        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        client.getPage(URL_FIRST);
        assertEquals(new String[] {"Got to external method"}, collectedAlerts);
    }

    /**
     * Test case for bug 707134. Currently I am unable to reproduce the problem.
     * @throws Exception if the test fails
     */
    @Test
    public void functionDefinedInSameFile() throws Exception {
        final String htmlContent = DOCTYPE_HTML
            + "<html><head><title>First</title><script>\n"
            + "function showFoo(foo) {\n"
            + "  alert('Foo is: |' + foo + '|');\n"
            + "}\n"
            + "</script>\n"
            + "</head><body><form name='form1'>\n"
            + "<input name='text1' type='text'>\n"
            + "<input name='button1' type='button' onclick='showFoo(document.form1.text1.value);'>\n"
            + "</form></body></html>";

        final List<String> collectedAlerts = new ArrayList<>();

        final HtmlPage page = loadPage(htmlContent, collectedAlerts);
        assertEquals("First", page.getTitleText());

        final HtmlForm form = page.getFormByName("form1");
        final HtmlTextInput textInput = form.getInputByName("text1");
        textInput.setValue("flintstone");

        final HtmlButtonInput button = form.getInputByName("button1");
        assertEquals(Collections.EMPTY_LIST, collectedAlerts);

        button.click();

        assertEquals(new String[] {"Foo is: |flintstone|"}, collectedAlerts);
    }

    /**
     * Test that the JavaScript engine gets called correctly for variable access.
     * @throws Exception if the test fails
     */
    @Test
    public void javaScriptEngineCallsForVariableAccess() throws Exception {
        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();

        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + "myDate = 'foo';\n"
            + "function doUnqualifiedVariableAccess() {\n"
            + "  alert('unqualified: ' + myDate);\n"
            + "}\n"
            + "function doQualifiedVariableAccess() {\n"
            + "  alert('qualified: ' + window.myDate);\n"
            + "}\n"
            + "</script></head><body>\n"
            + "<p>hello world</p>\n"
            + "<a id='unqualified' onclick='doUnqualifiedVariableAccess();'>unqualified</a>\n"
            + "<a id='qualified' onclick='doQualifiedVariableAccess();'>qualified</a>\n"
            + "</body></html>";

        webConnection.setDefaultResponse(content);
        client.setWebConnection(webConnection);
        final CountingJavaScriptEngine countingJavaScriptEngine = new CountingJavaScriptEngine(client);
        client.setJavaScriptEngine(countingJavaScriptEngine);

        final HtmlPage page = client.getPage(URL_FIRST);

        assertEquals(1, countingJavaScriptEngine.getExecutionCount());
        assertEquals(0, countingJavaScriptEngine.getCallCount());

        page.getHtmlElementById("unqualified").click();
        assertEquals(1, countingJavaScriptEngine.getExecutionCount());
        assertEquals(1, countingJavaScriptEngine.getCallCount());

        page.getHtmlElementById("qualified").click();
        assertEquals(1, countingJavaScriptEngine.getExecutionCount());
        assertEquals(2, countingJavaScriptEngine.getCallCount());

        final String[] expectedAlerts = {"unqualified: foo", "qualified: foo"};
        assertEquals(expectedAlerts, collectedAlerts);
    }

    /**
     * Tests ActiveX related exceptions that do not require a map.
     * @throws Exception if the test fails
     */
    @Test
    public void activeXObjectNoMap() throws Exception {
        assertThrows(ScriptException.class,
                () -> loadPage(getJavaScriptContent("new ActiveXObject()")),
                "An exception should be thrown for zero argument constructor.");

        assertThrows(ScriptException.class,
                () -> loadPage(getJavaScriptContent("new ActiveXObject(1, '2', '3')")),
                "An exception should be thrown for a three argument constructor.");

        assertThrows(ScriptException.class,
                () -> loadPage(getJavaScriptContent("new ActiveXObject(a)")),
                "An exception should be thrown for an undefined parameter in the constructor.");

        assertThrows(ScriptException.class,
                () -> loadPage(getJavaScriptContent("new ActiveXObject(10)")),
                "An exception should be thrown for an integer parameter in the constructor.");

        assertThrows(ScriptException.class,
                () -> loadPage(getJavaScriptContent("new ActiveXObject('UnknownObject')")),
                "An exception should be thrown for a null map.");
    }

    private static String getJavaScriptContent(final String javascript) {
        return DOCTYPE_HTML
             + "<html><head><title>foo</title><script>\n"
             + javascript
             + "</script></head><body>\n"
             + "<p>hello world</p>\n"
             + "<form name='form1'>\n"
             + "  <input type='text' name='textfield1' id='textfield1' value='foo' />\n"
             + "  <input type='text' name='textfield2' id='textfield2'/>\n"
             + "</form>\n"
             + "</body></html>";
    }

    /**
     * Check that wrong JavaScript just causes its context to fail but not the whole page.
     * @throws Exception if something goes wrong
     */
    @Test
    public void scriptErrorIsolated() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>alert(1);</script>\n"
            + "<script>alert(2</script>\n"
            + "<script>alert(3);</script>\n"
            + "</head>\n"
            + "<body onload='alert(4);notExisting()'>\n"
            + "<button onclick='alert(5)'>click me</button>\n"
            + "</body>\n"
            + "</html>";

        final String[] expectedAlerts = {"1", "3", "4"};

        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setDefaultResponse(content);
        client.setWebConnection(webConnection);
        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        // first test with script exceptions thrown
        assertThrows(Exception.class, () -> client.getPage(URL_FIRST));
        assertEquals(new String[] {"1"}, collectedAlerts);
        collectedAlerts.clear();

        // and with script exception not thrown
        client.getOptions().setThrowExceptionOnScriptError(false);
        client.getPage(URL_FIRST);

        assertEquals(expectedAlerts, collectedAlerts);
    }

    /**
     * Test that prototype changes are made in the right scope.
     * Problem reported by Bruce Faulnker in the dev mailing list.
     * This is due to a Rhino bug:
     * https://bugzilla.mozilla.org/show_bug.cgi?id=374918
     * @throws Exception if something goes wrong
     */
    @Test
    public void prototypeScope() throws Exception {
        prototypeScope("String", "'some string'");
        prototypeScope("Number", "9");
        prototypeScope("Date", "new Date()");
        prototypeScope("Function", "function() {}");
        prototypeScope("Array", "[]");
    }

    private void prototypeScope(final String name, final String value) throws Exception {
        final String content1 = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "window.open('second.html', 'secondWindow');\n"
            + "</script>\n"
            + "</head><body></body></html>";

        final String content2 = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "alert('in page 2');\n"
            + name + ".prototype.foo = function() {\n"
            + "   alert('in foo');\n"
            + "};\n"
            + "var x = " + value + ";\n"
            + "x.foo();\n"
            + "</script>\n"
            + "</head><body></body></html>";

        final String[] expectedAlerts = {"in page 2", "in foo"};

        final WebClient client = getWebClient();
        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setDefaultResponse(content2);
        webConnection.setResponse(URL_FIRST, content1);
        client.setWebConnection(webConnection);

        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

        client.getPage(URL_FIRST);
        assertEquals(expectedAlerts, collectedAlerts);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void timeout() throws Exception {
        final WebClient client = getWebClient();
        final long timeout = 2000;
        final long oldTimeout = client.getJavaScriptTimeout();
        client.setJavaScriptTimeout(timeout);

        try {
            final String content = DOCTYPE_HTML + "<html><body><script>while(1) {}</script></body></html>";
            final MockWebConnection webConnection = new MockWebConnection();
            webConnection.setDefaultResponse(content);
            client.setWebConnection(webConnection);

            final Exception[] exceptions = {null};
            final Thread runner = new Thread(() -> {
                try {
                    client.getPage(URL_FIRST);
                }
                catch (final Exception e) {
                    exceptions[0] = e;
                }
            });

            runner.start();

            runner.join(timeout * 2);
            if (runner.isAlive()) {
                runner.interrupt();
                fail("Script was still running after timeout");
            }

            Assertions.assertInstanceOf(RuntimeException.class, exceptions[0], exceptions[0].getMessage());
            final Throwable cause = exceptions[0].getCause();
            String msg = cause.getMessage();
            Assertions.assertTrue(cause.getMessage().startsWith(
                    "Javascript execution takes too long (allowed: 2000ms, already elapsed: "), cause.getMessage());

            msg = msg.substring(msg.indexOf("already elapsed: ") + 17);
            msg = msg.substring(0, msg.indexOf("ms"));
            final long execTime = Long.parseLong(msg);

            // the timeout is checked every INSTRUCTION_COUNT_THRESHOLD instructions and the clock
            // is the system clock; on a busy machine (or after a gc pause) the script is stopped
            // some milliseconds after the timeout - allow some tolerance but make sure
            // the script was stopped soon after the timeout
            Assertions.assertTrue(execTime > timeout, "execTime: " + execTime);
            Assertions.assertTrue(execTime < timeout + 500, "execTime: " + execTime);
        }
        finally {
            client.setJavaScriptTimeout(oldTimeout);
        }
    }

    private static final class CountingJavaScriptEngine extends JavaScriptEngine {
        private int scriptExecutionCount_ = 0;
        private int scriptCallCount_ = 0;
        private int scriptCompileCount_ = 0;
        private int scriptExecuteScriptCount_ = 0;

        /**
         * Creates an instance.
         * @param client the WebClient
         */
        protected CountingJavaScriptEngine(final WebClient client) {
            super(client);
        }

        /** {@inheritDoc} */
        @Override
        public Object execute(
                final HtmlPage page, final VarScope scope,
                final String sourceCode, final String sourceName, final int startLine) {
            scriptExecutionCount_++;
            return super.execute(page, scope, sourceCode, sourceName, startLine);
        }

        /** {@inheritDoc} */
        @Override
        public Object execute(final HtmlPage page, final VarScope scope, final Script script) {
            scriptExecuteScriptCount_++;
            return super.execute(page, scope, script);
        }

        /** {@inheritDoc} */
        @Override
        public Script compile(final HtmlPage page, final VarScope scope,
                final String sourceCode, final String sourceName, final int startLine) {
            scriptCompileCount_++;
            return super.compile(page, scope, sourceCode, sourceName, startLine);
        }

        /** {@inheritDoc} */
        @Override
        public Object callFunction(
                final HtmlPage page, final Function javaScriptFunction,
                final Scriptable thisObject, final Object[] args,
                final DomNode htmlElementScope) {
            scriptCallCount_++;
            return super.callFunction(page, javaScriptFunction, thisObject, args, htmlElementScope);
        }

        /**
         * @return the number of times that this engine has called functions
         */
        public int getCallCount() {
            return scriptCallCount_;
        }

        /**
         * @return the number of times that this engine has executed code
         */
        public int getExecutionCount() {
            return scriptExecutionCount_;
        }

        /**
         * @return the number of times that this engine has compiled code
         */
        public int getCompileCount() {
            return scriptCompileCount_;
        }

        /**
         * @return the number of times that this engine has executed a compiled script
         */
        public int getExecuteScriptCount() {
            return scriptExecuteScriptCount_;
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "ex thrown"})
    public void commentNoDoubleSlash() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script><!-- alert(1);\n"
            + " alert(2);\n"
            + "alert(3) --></script>\n"
            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        final String expectedExThrown = getExpectedAlerts()[1];
        String exceptionThrown = "no ex";
        try {
            setExpectedAlerts(getExpectedAlerts()[0]);
            loadPageWithAlerts(html);
        }
        catch (final ScriptException e) {
            exceptionThrown = "ex thrown";
            assertEquals(5, e.getFailingLineNumber());
        }

        assertEquals(expectedExThrown, exceptionThrown);
    }

    /**
     * Test that compiled script are cached.
     * @throws Exception if the test fails
     */
    @Test
    public void compiledScriptCached() throws Exception {
        final String content1 = DOCTYPE_HTML
            + "<html><head><title>foo</title>\n"
            + "<script src='script.js'></script>\n"
            + "</head><body>\n"
            + "<a href='page2.html'>to page 2</a>\n"
            + "</body></html>";
        final String content2 = DOCTYPE_HTML
            + "<html><head><title>page 2</title>\n"
            + "<script src='script.js'></script>\n"
            + "</head><body>\n"
            + "</body></html>";
        final String script = "alert(document.title)";

        final WebClient client = getWebClient();
        final MockWebConnection connection = new MockWebConnection();
        client.setWebConnection(connection);
        connection.setResponse(URL_FIRST, content1);
        connection.setResponse(new URL(URL_FIRST, "page2.html"), content2);

        final List<NameValuePair> headersAllowingCache = new ArrayList<>();
        headersAllowingCache.add(new NameValuePair("Last-Modified", "Sun, 15 Jul 2007 20:46:27 GMT"));
        connection.setResponse(new URL(URL_FIRST, "script.js"), script,
                200, "ok", "text/javascript", headersAllowingCache);

        final CountingJavaScriptEngine countingJavaScriptEngine = new CountingJavaScriptEngine(client);
        client.setJavaScriptEngine(countingJavaScriptEngine);

        final List<String> collectedAlerts = new ArrayList<>();
        client.setAlertHandler(new CollectingAlertHandler(collectedAlerts));
        final HtmlPage page1 = client.getPage(URL_FIRST);
        assertEquals(new String[] {"foo"}, collectedAlerts);
        assertEquals(1, countingJavaScriptEngine.getExecuteScriptCount());
        assertEquals(1, countingJavaScriptEngine.getCompileCount());

        collectedAlerts.clear();
        page1.getAnchors().get(0).click();
        assertEquals(new String[] {"page 2"}, collectedAlerts);
        assertEquals(2, countingJavaScriptEngine.getExecuteScriptCount());
        assertEquals(1, countingJavaScriptEngine.getCompileCount());
    }

    /**
     * Test that code in script tags is executed on page load. Try different combinations
     * of the script tag except for the case where a remote JavaScript page is loaded. That
     * one will be tested separately.
     * @throws Exception if something goes wrong
     */
    @Test
    public void scriptTags_AllLocalContent() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>foo</title>\n"
            + "<script>One</script>\n" // no language specified - assume JavaScript
            + "<script language='javascript'>Two</script>\n"
            + "<script type='text/javascript'>Three</script>\n"
            + "<script type='text/perl'>Four</script>\n" // type is unsupported language
            + "</head>\n"
            + "<body>\n"
            + "<p>hello world</p>\n"
            + "</body></html>";
        final List<String> collectedScripts = new ArrayList<>();
        loadPageAndCollectScripts(content, collectedScripts);

        // NO MORE: The last expected is the dummy stub that is needed to initialize the JavaScript engine
        final String[] expectedScripts = {"One", "Two", "Three"};

        assertEquals(expectedScripts, collectedScripts);
    }

    private HtmlPage loadPageAndCollectScripts(final String html, final List<String> collectedScripts)
        throws Exception {

        final WebClient client = getWebClient();
        client.setJavaScriptEngine(new JavaScriptEngine(client) {
            @Override
            public Object execute(final HtmlPage htmlPage, final VarScope scope,
                    final String sourceCode, final String sourceName, final int startLine) {
                collectedScripts.add(sourceCode);
                return null;
            }
            @Override
            public Object callFunction(
                    final HtmlPage htmlPage, final Function javaScriptFunction,
                    final Scriptable thisObject, final Object[] args,
                    final DomNode htmlElement) {
                return null;
            }
            @Override
            public boolean isScriptRunning() {
                return false;
            }
        });

        final MockWebConnection webConnection = new MockWebConnection();

        webConnection.setDefaultResponse(html);
        client.setWebConnection(webConnection);

        final HtmlPage page = client.getPage(new WebRequest(URL_FIRST, HttpMethod.POST));
        return page;
    }

    /**
     * Verifies that we're not using a global context factory, so that we can cleanly run multiple
     * WebClient instances concurrently within a single JVM. See bug #689.
     */
    @Test
    public void noGlobalContextFactoryUsed() {
        final WebClient client1 = getWebClient();
        final WebClient client2 = createNewWebClient();

        final HtmlUnitContextFactory cf1 = client1.getJavaScriptEngine().getContextFactory();
        final HtmlUnitContextFactory cf2 = client2.getJavaScriptEngine().getContextFactory();

        assertFalse(cf1 == cf2);
        assertFalse(cf1 == ContextFactory.getGlobal());
        assertFalse(cf2 == ContextFactory.getGlobal());
    }

    /**
     * Configure subclass of {@link JavaScriptEngine} that collects background JS expressions.
     * @throws Exception if the test fails
     */
    @Test
    public void catchBackgroundJSErrors() throws Exception {
        final WebClient webClient = getWebClient();
        final List<ScriptException> jsExceptions = new ArrayList<>();
        final JavaScriptEngine myEngine = new JavaScriptEngine(webClient) {
            @Override
            protected void handleJavaScriptException(final ScriptException scriptException,
                    final boolean triggerOnError) {
                jsExceptions.add(scriptException);
                super.handleJavaScriptException(scriptException, triggerOnError);
            }
        };
        webClient.setJavaScriptEngine(myEngine);

        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>Test page</title><\n"
            + "<script>\n"
            + "function myFunction() {\n"
            + "  document.title = 'New title';\n"
            + "  notExisting(); // will throw\n"
            + "}\n"
            + "window.setTimeout(myFunction, 5);\n"
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "</body></html>";

        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setDefaultResponse(html);
        webClient.setWebConnection(webConnection);

        final HtmlPage page = webClient.getPage(URL_FIRST);
        webClient.waitForBackgroundJavaScript(10_000);
        assertEquals("New title", page.getTitleText());

        assertEquals(1, jsExceptions.size());
        final ScriptException exception = jsExceptions.get(0);
        assertTrue("Message: " + exception.getMessage(),
            exception.getMessage().contains("\"notExisting\" is not defined"));
    }

    /**
     * Ensures that the JS executor thread is a daemon thread.
     * @throws Exception if the test fails
     */
    @Test
    public void daemonExecutorThread() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "function f() { alert('foo'); }\n"
            + "setTimeout(f, 5);\n"
            + "</script>\n"
            + "</body></html>";

        final List<String> collectedAlerts = new ArrayList<>();
        final HtmlPage page = loadPage(html, collectedAlerts);

        Thread.sleep(20);
        final List<Thread> jsThreads = getJavaScriptThreads();
        assertEquals(1, jsThreads.size());
        final Thread jsThread = jsThreads.get(0);
        assertEquals("JS executor for " + page.getWebClient(), jsThread.getName());
        assertTrue(jsThread.isDaemon());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void shutdown() throws Exception {
        final String html = "<html></html>";
        final HtmlPage page = loadPage(html);

        @SuppressWarnings("resource")
        final WebClient webClient = getWebClient();
        final AbstractJavaScriptEngine<?> engine = webClient.getJavaScriptEngine();

        engine.addPostponedAction(new PostponedAction(page, "shutdown test") {
            @Override
            public void execute() throws Exception {
                // empty
            }
        });
        assertEquals(1, getPostponedActions(engine).get().size());
        webClient.close();

        assertNull(getPostponedActions(engine).get());
    }

    @SuppressWarnings("unchecked")
    private static ThreadLocal<List<PostponedAction>> getPostponedActions(final AbstractJavaScriptEngine<?> engine) {
        try {
            final Field field = engine.getClass().getDeclaredField("postponedActions_");
            field.setAccessible(true);
            return (ThreadLocal<List<PostponedAction>>) field.get(engine);
        }
        catch (final Exception e) {
            throw Context.throwAsScriptRuntimeEx(e);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("starting")
    public void shutdownShouldKill() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head><title>Test page</title>\n"
                + "<script>\n"
                + "  function test() {\n"
                + "    alert('starting');\n"
                + "    while(true) { Math.sin(3.14) * Math.sin(3.14);}\n"
                + "  }\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='setTimeout(test, 50);'>\n"
                + "</body></html>";

        try (WebClient webClient = getWebClient()) {
            // there is no way to kill a thread in later JDK's
            // to make the test running we need a final timeout for js stuff
            webClient.setJavaScriptTimeout(DEFAULT_WAIT_TIME.toMillis() * 10);

            final List<String> collectedAlerts = new ArrayList<>();
            webClient.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

            loadPage(html);
            Thread.sleep(100);
            assertEquals(getExpectedAlerts(), collectedAlerts);

        }
        Thread.sleep(400);
        try {
            assertTrue(getJavaScriptThreads().isEmpty());
        }
        catch (final AssertionError e) {
            Thread.sleep(DEFAULT_WAIT_TIME.toMillis() * 10);
            assertTrue(getJavaScriptThreads().isEmpty());
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("starting")
    public void shutdownShouldKillJavaScriptTimeout() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head><title>Test page</title>\n"
                + "<script>\n"
                + "  function test() {\n"
                + "    alert('starting');\n"
                + "    while(true) { Math.sin(3.14) * Math.sin(3.14);}\n"
                + "  }\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='setTimeout(test, 50);'>\n"
                + "</body></html>";

        try (WebClient webClient = getWebClient()) {
            webClient.setJavaScriptTimeout(DEFAULT_WAIT_TIME.toMillis());

            final List<String> collectedAlerts = new ArrayList<>();
            webClient.setAlertHandler(new CollectingAlertHandler(collectedAlerts));

            loadPage(html);
            assertEquals(getExpectedAlerts(), () -> collectedAlerts, Duration.ofMillis(100));

        }
        assertEquals(0, () -> getJavaScriptThreads().size(), Duration.ofMillis(400));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("unload")
    public void shutdownOnUnload() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head><title>Test page</title>\n"
                + "<script>\n"
                + "  window.onbeforeunload = function(e) {\n"
                + "    window.open('about:blank');\n"
                + "  }\n"
                + "</script>\n"
                + "</head>\n"
                + "<body'>\n"
                + "</body></html>";

        loadPage(html);

        getWebClient().close();
        assertTrue(getJavaScriptThreads().isEmpty());
    }

    /**
     * Test for issue #1658.
     * @throws Exception if the test fails
     */
    @Test
    public void nonStandardBrowserVersion() throws Exception {
        final BrowserVersion browser = new BrowserVersion.BrowserVersionBuilder(BrowserVersion.CHROME)
                .setApplicationName("Explorer")
                .setApplicationVersion("5.0")
                .build();

        try (WebClient client = new WebClient(browser)) {
            client.openWindow(UrlUtils.URL_ABOUT_BLANK, "TestWindow");
        }
    }

    /**
     * Test case for issue #1668.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void initRaceCondition() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head><title>Test page</title><\n"
                + "<script>\n"
                + "  var d = document.visibilityState;\n"
                + "</script>\n"
                + "</head>\n"
                + "<body>\n"
                + "</body></html>";

        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setDefaultResponse(html);
        try (WebClient webClient = getWebClient()) {
            webClient.setWebConnection(webConnection);

            final WebWindow window1 = webClient.getCurrentWindow();
            final WebWindow window2 = webClient.openWindow(null, "window2", window1);

            final int runs = 100;

            final Thread t1 = new Thread(() -> {
                try {
                    for (int i = 0; i < runs; i++) {
                        webClient.getPage(window1, new WebRequest(URL_FIRST));
                    }
                }
                catch (final FailingHttpStatusCodeException | IOException e) {
                    throw new RuntimeException(e);
                }
            });

            final Thread t2 = new Thread(() -> {
                try {
                    for (int i = 0; i < runs; i++) {
                        webClient.getPage(window2, new WebRequest(URL_FIRST));
                    }
                }
                catch (final FailingHttpStatusCodeException | IOException e) {
                    throw new RuntimeException(e);
                }
            });

            t1.start();
            t2.start();

            t1.join();
            t2.join();
        }
    }

    /**
     * Test case where {@link JavaScriptEngine#registerWindowAndMaybeStartEventLoop(WebWindow)}
     * is being called after {@link JavaScriptEngine#shutdown()}.
     */
    @Test
    public void useAfterShutdownShouldNotCreateThreads() {
        @SuppressWarnings("resource")
        final WebClient webClient = getWebClient();
        final WebWindow window = webClient.getCurrentWindow();
        final AbstractJavaScriptEngine<?> engine = webClient.getJavaScriptEngine();
        webClient.close();
        engine.registerWindowAndMaybeStartEventLoop(window);
        assertTrue(getJavaScriptThreads().isEmpty());
    }

    /**
     * Holding back the postponed actions (e.g. by click()) affects only the current thread;
     * a script running on another thread (e.g. a timer) still processes its postponed actions.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void holdPostponedActionsIsPerThread() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<form action='" + URL_SECOND + "' method='get'></form>\n"
            + "</body></html>";
        getMockWebConnection().setResponse(URL_SECOND, DOCTYPE_HTML
                + "<html><head><title>second</title></head><body></body></html>");

        final HtmlPage page = loadPage(html);
        final WebClient webClient = getWebClient();

        final Thread holder = new Thread(() -> webClient.getJavaScriptEngine().holdPosponedActions());
        holder.start();
        holder.join();

        page.executeJavaScript("document.forms[0].submit();");
        assertEquals("second", ((HtmlPage) webClient.getCurrentWindow().getEnclosedPage()).getTitleText());
    }

    /**
     * A script of the page inserts scripts into the iframe while a timer of the iframe
     * inserts scripts into the page; both threads lock the pages in a different order.
     * See https://github.com/HtmlUnit/htmlunit/issues/915.
     *
     * @throws Exception if the test fails
     */
    @Test
    public void noDeadlockScriptsInFrameAndParent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<iframe src='" + URL_SECOND + "'></iframe>\n"
            + "</body></html>";
        final String frame = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + "  setInterval(function() {\n"
            + "    var s = parent.document.createElement('script');\n"
            + "    s.text = 'window.y = (window.y || 0) + 1;';\n"
            + "    parent.document.body.appendChild(s);\n"
            + "  }, 0);\n"
            + "</script>\n"
            + "</body></html>";

        getMockWebConnection().setResponse(URL_SECOND, frame);
        final HtmlPage page = loadPageWithAlerts(html);

        final int rounds = 2_000;
        final Thread thread = new Thread(() -> {
            for (int i = 0; i < rounds; i++) {
                page.executeJavaScript("var d = frames[0].document;\n"
                        + "var s = d.createElement('script');\n"
                        + "s.text = 'window.x = (window.x || 0) + 1;';\n"
                        + "d.body.appendChild(s);");
            }
        }, "noDeadlockScriptsInFrameAndParent");
        thread.setDaemon(true);
        thread.start();

        // without deadlock this takes about a second
        thread.join(30_000);
        if (thread.isAlive()) {
            final StringBuilder msg = new StringBuilder("Not finished, blocked threads:");
            for (final Map.Entry<Thread, StackTraceElement[]> entry : Thread.getAllStackTraces().entrySet()) {
                if (entry.getKey().getState() == Thread.State.BLOCKED) {
                    msg.append('\n').append(entry.getKey().getName());
                    for (final StackTraceElement element : entry.getValue()) {
                        msg.append("\n    ").append(element);
                    }
                }
            }
            fail(msg.toString());
        }
        assertEquals(rounds, ((Number) page.executeJavaScript("frames[0].x").getJavaScriptResult()).intValue());
    }

    /**
     * The microtasks are processed if the script fails; the error is reported only once.
     * @throws Exception if the test fails
     */
    @Test
    public void scriptErrorAndMicrotask() throws Exception {
        final WebClient webClient = getWebClient();
        final List<String> errors = new ArrayList<>();
        webClient.setJavaScriptErrorListener(new SilentJavaScriptErrorListener() {
            @Override
            public void scriptException(final HtmlPage page, final ScriptException scriptException) {
                errors.add(scriptException.getMessage());
            }
        });

        final MockWebConnection webConnection = new MockWebConnection();
        webConnection.setDefaultResponse(DOCTYPE_HTML + "<html><head><title>-</title></head><body></body></html>");
        webClient.setWebConnection(webConnection);
        final HtmlPage page = webClient.getPage(URL_FIRST);

        final String js = "Promise.resolve().then(function() { document.title += 'microtask'; });"
                + "throw new Error('test');";
        assertTrue(webClient.getOptions().isThrowExceptionOnScriptError());
        final ScriptException e = assertThrows(ScriptException.class, () -> page.executeJavaScript(js));
        assertTrue(e.getMessage(), e.getMessage().startsWith("Error: test"));
        assertEquals("-microtask", page.getTitleText());
        assertEquals(1, errors.size());

        webClient.getOptions().setThrowExceptionOnScriptError(false);
        page.executeJavaScript(js);
        assertEquals("-microtaskmicrotask", page.getTitleText());
        assertEquals(2, errors.size());
    }
}
