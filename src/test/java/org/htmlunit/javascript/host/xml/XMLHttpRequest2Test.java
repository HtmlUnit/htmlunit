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
package org.htmlunit.javascript.host.xml;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.htmlunit.HttpHeader;
import org.htmlunit.HttpMethod;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.WebRequest;
import org.htmlunit.javascript.host.xml.XMLHttpRequestTest.BasicAuthenticationServlet;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import jakarta.servlet.Servlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Additional tests for {@link XMLHttpRequest} using already WebDriverTestCase.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Sebastian Cato
 * @author Frank Danek
 * @author Thorsten Wendelmuth
 * @author Anton Demydenko
 */
public class XMLHttpRequest2Test extends WebDriverTestCase {

    /**
     * Tests that the different HTTP methods are supported.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("§§URL§§foo.xml")
    public void methods() throws Exception {
        testMethod(HttpMethod.GET);
        testMethod(HttpMethod.HEAD);
        testMethod(HttpMethod.DELETE);
        testMethod(HttpMethod.POST);
        testMethod(HttpMethod.PUT);
        testMethod(HttpMethod.OPTIONS);
        testMethod(HttpMethod.PATCH);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"SecurityError/DOMException", "§§URL§§"})
    public void methodTrace() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  try {"
                + "    req = new XMLHttpRequest();\n"
                + "    req.open('trace', 'foo.xml', false);\n"
                + "    req.send('');\n"
                + "  } catch(e) { logEx(e); }\n"
                + "}\n"
                + "</script></head>\n"
                + "<body onload='test()'></body></html>";

        final URL urlPage2 = new URL(URL_FIRST, "foo.xml");
        getMockWebConnection().setResponse(urlPage2, "<foo/>\n", MimeType.TEXT_XML);

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html, getExpectedAlerts()[0]);

        sleepRealBrowser(DEFAULT_WAIT_TIME.toMillis());

        final WebRequest request = getMockWebConnection().getLastWebRequest();
        assertEquals(getExpectedAlerts()[1], request.getUrl());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void methodEmpty() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  try {"
                + "    req = new XMLHttpRequest();\n"
                + "    req.open('', 'foo.xml', false);\n"
                + "  } catch(e) { logEx(e); }\n"
                + "}\n"
                + "</script></head>\n"
                + "<body onload='test()'></body></html>";

        final URL urlPage2 = new URL(URL_FIRST, "foo.xml");
        getMockWebConnection().setResponse(urlPage2, "<foo/>\n", MimeType.TEXT_XML);

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("SyntaxError/DOMException")
    public void methodContainsWhitespace() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  try {"
                + "    req = new XMLHttpRequest();\n"
                + "    req.open('GET post', 'foo.xml', false);\n"
                + "  } catch(e) { logEx(e); }\n"
                + "}\n"
                + "</script></head>\n"
                + "<body onload='test()'></body></html>";

        final URL urlPage2 = new URL(URL_FIRST, "foo.xml");
        getMockWebConnection().setResponse(urlPage2, "<foo/>\n", MimeType.TEXT_XML);

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("accepted")
    public void methodCustomMethod() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  try {"
                + "    req = new XMLHttpRequest();\n"
                + "    req.open('Custom', 'foo.xml', false);\n"
                + "    log('accepted');"
                + "  } catch(e) { logEx(e); }\n"
                + "}\n"
                + "</script></head>\n"
                + "<body onload='test()'></body></html>";

        final URL urlPage2 = new URL(URL_FIRST, "foo.xml");
        getMockWebConnection().setResponse(urlPage2, "<foo/>\n", MimeType.TEXT_XML);

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    private void testMethod(final HttpMethod method) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  try {"
            + "    var req = new XMLHttpRequest();\n"
            + "    req.open('" + method.name().toLowerCase(Locale.ROOT) + "', 'foo.xml', false);\n"
            + "    req.send('');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final URL urlPage2 = new URL(URL_FIRST, "foo.xml");
        getMockWebConnection().setResponse(urlPage2, "<foo/>\n", MimeType.TEXT_XML);

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html, new String[0]);

        sleepRealBrowser(DEFAULT_WAIT_TIME.toMillis());

        final WebRequest request = getMockWebConnection().getLastWebRequest();
        assertEquals(getExpectedAlerts()[0], request.getUrl());
        assertEquals(method, request.getHttpMethod());
    }

    /**
     * This produced a deadlock situation with HtmlUnit-2.6 and HttmlUnit-2.7-SNAPSHOT on 17.09.09.
     * The reason is that HtmlUnit has currently one "JS execution thread" per window, synchronizing on the
     * owning page BUT the XHR callback execution are synchronized on their "owning" page.
     * This test isn't really executed now to avoid the deadlock.
     * Strangely, this test seem to fail even without the implementation of the "/setStateXX" handling
     * on the "server side".
     * Strange thing.
     *
     * Update 28.01.2013:
     * no deadlock occur anymore (we use a single JS execution thread for a while). Activating the test as it may help.
     * Update 28.02.2013:
     * deadlock does occur (at least on the build server). Disabling the test again.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Disabled
    public void deadlock() throws Exception {
        final String jsCallSynchXHR = "function callSynchXHR(url) {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('GET', url, false);\n"
            + "  xhr.send('');\n"
            + "}\n";
        final String jsCallASynchXHR = "function callASynchXHR(url) {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  var handler = function() {\n"
            + "    if (xhr.readyState == 4)\n"
            + "      log(xhr.responseText);\n"
            + "  }\n"
            + "  xhr.onreadystatechange = handler;\n"
            + "  xhr.open('GET', url, true);\n"
            + "  xhr.send('');\n"
            + "}\n";

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + jsCallSynchXHR
            + jsCallASynchXHR
            + "function testMain() {\n"
            + "  // set state 1 and wait for state 2\n"
            + "  callSynchXHR('/setState1/setState3');\n"
            + "  // call function with XHR and handler in frame\n"
            + "  myFrame.contentWindow.callASynchXHR('/fooCalledFromFrameCalledFromMain');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='testMain()'>\n"
            + "<iframe id='myFrame' src='frame.html'></iframe>\n"
            + "</body></html>";

        final String frame = DOCTYPE_HTML
            + "<html><head><script>\n"
            + jsCallSynchXHR
            + jsCallASynchXHR
            + "function testFrame() {\n"
            + "  // set state 2\n"
            + "  callSynchXHR('/setState2');\n"
            + "  // call function with XHR and handler in parent\n"
            + "  parent.callASynchXHR('/fooCalledFromMainCalledFromFrame');\n"
            + "}\n"
            + "setTimeout(testFrame, 10);\n"
            + "</script></head>\n"
            + "<body></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), frame);
        getMockWebConnection().setDefaultResponse(""); // for all XHR

        loadPage2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void setRequestHeader() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.open('GET', 'second.html', false);\n"
            + "    xhr.setRequestHeader('Accept', 'text/javascript, application/javascript, */*');\n"
            + "    xhr.setRequestHeader('Accept-Language', 'ar-eg');\n"
            + "    xhr.send('');\n"
            + "  }\n"
            + "</script></head><body onload='test()'></body></html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        final WebRequest lastRequest = getMockWebConnection().getLastWebRequest();
        final Map<String, String> headers = lastRequest.getAdditionalHeaders();
        assertEquals("text/javascript, application/javascript, */*", headers.get(HttpHeader.ACCEPT));
        assertEquals("ar-eg", headers.get(HttpHeader.ACCEPT_LANGUAGE));
    }

    /**
     * Content-Length header is simply ignored by browsers as it
     * is the browser's responsibility to set it.
     * @throws Exception if an error occurs
     */
    @Test
    public void requestHeader_contentLength() throws Exception {
        requestHeader_contentLength("1234");
        requestHeader_contentLength("11");
        requestHeader_contentLength(null);
    }

    private void requestHeader_contentLength(final String headerValue) throws Exception {
        final String body = "hello world";
        final String setHeader = headerValue == null ? ""
                : "xhr.setRequestHeader('Content-length', 1234);\n";
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "var xhr = new XMLHttpRequest();\n"
            + "xhr.open('POST', 'second.html', false);\n"
            + "var body = '" + body + "';\n"
            + "xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');\n"
            + setHeader
            + "xhr.send(body);\n"
            + "</script></body></html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        final WebRequest lastRequest = getMockWebConnection().getLastWebRequest();
        final Map<String, String> headers = lastRequest.getAdditionalHeaders();
        assertEquals("" + body.length(), headers.get(HttpHeader.CONTENT_LENGTH));
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void requestHeaderSendBlob() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + "var xhr = new XMLHttpRequest();\n"
            + "xhr.open('POST', 'second.html', false);\n"
            + "xhr.setRequestHeader('Content-Type', 'text/plain');\n"
            + "xhr.setRequestHeader('Content-length', 1234);\n"

            + "var body = ['hello world'];\n"
            + "var blob = new Blob(body);\n"
            + "xhr.send(blob);\n"
            + "</script></body></html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        final WebRequest lastRequest = getMockWebConnection().getLastWebRequest();
        final Map<String, String> headers = lastRequest.getAdditionalHeaders();
        assertEquals("11", headers.get(HttpHeader.CONTENT_LENGTH));
        assertEquals("text/plain", headers.get(HttpHeader.CONTENT_TYPE));
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void requestHeaderSendFile() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"

            + "<input id='fileupload' type='file'/>"
            + "<button id='testBtn' onclick='test()'>Tester</button>\n"

            + "<script>\n"
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('POST', 'second.html', false);\n"
            + "  xhr.setRequestHeader('Content-Type', 'text/csv');\n"

            + "  var fileInput = document.getElementById('fileupload');"

            + "  xhr.send(fileInput.files[0]);\n"
            + "}\n"
            + "</script></body></html>";

        getMockWebConnection().setDefaultResponse("<html></html>");
        final WebDriver driver = loadPage2(html);

        final File tstFile = File.createTempFile("HtmlUnitUploadTest", ".txt");
        try {
            FileUtils.writeStringToFile(tstFile, "Hello HtmlUnit", ISO_8859_1);

            final String path = tstFile.getCanonicalPath();
            driver.findElement(By.id("fileupload")).sendKeys(path);

            driver.findElement(By.id("testBtn")).click();

            final WebRequest lastRequest = getMockWebConnection().getLastWebRequest();
            final Map<String, String> headers = lastRequest.getAdditionalHeaders();
            assertEquals("text/csv", headers.get(HttpHeader.CONTENT_TYPE));
        }
        finally {
            FileUtils.deleteQuietly(tstFile);
        }
    }

    /**
     * XHR.open throws an exception if URL parameter is null or empty string.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"5", "pass", "pass", "pass", "pass"})
    public void openThrowOnEmptyUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var xhr = new XMLHttpRequest();\n"
            + "var values = [null, '', ' ', '  \\t  '];\n"
            + "for (var i = 0; i < values.length; i++) {\n"
            + "  try {\n"
            + "    xhr.open('GET', values[i], false);\n"
            + "    xhr.send('');\n"
            + "    log('pass');\n"
            + "  } catch(e) { logEx(e) }\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body></body>\n</html>";
        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        final int expectedRequests = Integer.parseInt(getExpectedAlerts()[0]);
        setExpectedAlerts(Arrays.copyOfRange(getExpectedAlerts(), 1, getExpectedAlerts().length));

        loadPageVerifyTitle2(html);

        assertEquals(expectedRequests, getMockWebConnection().getRequestCount());
    }

    /**
     * Test access to the XML DOM.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "bla", "someAttr", "someValue", "true", "foo", "2", "fi1"})
    public void responseXML() throws Exception {
        testResponseXML(MimeType.TEXT_XML);
        testResponseXML(null);
    }

    /**
     * Test access to responseXML when the content type indicates that it is not XML.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void responseXML_badContentType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('GET', 'foo.xml', false);\n"
            + "  xhr.send('');\n"
            + "  log(xhr.responseXML);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        final URL urlFoo = new URL(URL_FIRST, "foo.xml");
        getMockWebConnection().setResponse(urlFoo, "<bla someAttr='someValue'><foo><fi id='fi1'/><fi/></foo></bla>\n",
                MimeType.TEXT_PLAIN);
        loadPageVerifyTitle2(html);
    }

    private void testResponseXML(final String contentType) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('GET', 'foo.xml', false);\n"
            + "  xhr.send('');\n"
            + "  var childNodes = xhr.responseXML.childNodes;\n"
            + "  log(childNodes.length);\n"
            + "  var rootNode = childNodes[0];\n"
            + "  log(rootNode.nodeName);\n"
            + "  log(rootNode.attributes[0].nodeName);\n"
            + "  log(rootNode.attributes[0].nodeValue);\n"
            + "  log(rootNode.attributes['someAttr'] == rootNode.attributes[0]);\n"
            + "  log(rootNode.firstChild.nodeName);\n"
            + "  log(rootNode.firstChild.childNodes.length);\n"
            + "  log(xhr.responseXML.getElementsByTagName('fi').item(0).attributes[0].nodeValue);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        final URL urlFoo = new URL(URL_FIRST, "foo.xml");
        getMockWebConnection().setResponse(urlFoo, "<bla someAttr='someValue'><foo><fi id='fi1'/><fi/></foo></bla>\n",
            contentType);
        loadPageVerifyTitle2(html);
    }

    /**
     * Test access to responseXML when the content type indicates that it is not XML.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void responseXML_sendNotCalled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('GET', 'foo.xml', false);\n"
            + "  log(xhr.responseXML);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        final URL urlFoo = new URL(URL_FIRST, "foo.xml");
        getMockWebConnection().setResponse(urlFoo, "<bla someAttr='someValue'><foo><fi id='fi1'/><fi/></foo></bla>\n",
                MimeType.TEXT_PLAIN);
        loadPageVerifyTitle2(html);
    }

    /**
     * Test for Bug 2891430: HtmlUnit should not violate the same-origin policy with FF3.
     * Note: FF3.5 doesn't enforce this same-origin policy.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ok")
    public void sameOriginPolicy() throws Exception {
        sameOriginPolicy(URL_THIRD.toString());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ok")
    public void sameOriginPolicy_aboutBlank() throws Exception {
        sameOriginPolicy("about:blank");
    }

    private void sameOriginPolicy(final String url) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  try {\n"
            + "    xhr.open('GET', '" + url + "', false);\n"
            + "    log('ok');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        getMockWebConnection().setResponse(URL_THIRD, "<bla/>", MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void put() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.open('PUT', 'second.html', false);\n"
            + "    xhr.send('Something');\n"
            + "  }\n"
            + "</script></head><body onload='test()'></body></html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        final String requestBody = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals("Something", requestBody);
    }

    /**
     * Regression test for bug 2952333.
     * This test was causing a java.lang.ClassCastException:
     * org.htmlunit.xml.XmlPage cannot be cast to org.htmlunit.html.HtmlPage
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("[object XMLDocument]")
    public void iframeInResponse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var xhr = new XMLHttpRequest();\n"
            + "xhr.open('GET', 'foo.xml', false);\n"
            + "xhr.send('');\n"
            + "log(xhr.responseXML);\n"
            + "</script></head><body></body></html>";

        final String xml = DOCTYPE_HTML
            + "<html xmlns='http://www.w3.org/1999/xhtml'>\n"
            + "<body><iframe></iframe></body></html>";
        getMockWebConnection().setDefaultResponse(xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * Ensures that XHR download is performed without altering other JS jobs.
     * Currently HtmlUnit doesn't behave correctly here because download and callback execution
     * are executed within the same synchronize block on the HtmlPage.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"in timeout", "hello"})
    @HtmlUnitNYI(CHROME = {"hello", "in timeout"},
            EDGE = {"hello", "in timeout"},
            FF = {"hello", "in timeout"},
            FF_ESR = {"hello", "in timeout"})
    public void xhrDownloadInBackground() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var xhr = new XMLHttpRequest();\n"
            + "var handler = function() {\n"
            + "  if (xhr.readyState == 4)\n"
            + "    log(xhr.responseText);\n"
            + "}\n"
            + "xhr.onreadystatechange = handler;\n"
            + "xhr.open('GET', '/delay200/foo.txt', true);\n"
            + "xhr.send('');\n"
            + "setTimeout(function() { log('in timeout');}, 5);\n"
            + "</script></head><body></body></html>";

        getMockWebConnection().setDefaultResponse("hello", MimeType.TEXT_PLAIN);
        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * Ensures that XHR callback is executed before a timeout, even if it is time
     * to execute this one.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("hello in timeout")
    public void xhrCallbackBeforeTimeout() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function wait() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('GET', '/delay200/foo.txt', false);\n"
            + "  xhr.send('');\n"
            + "}\n"
            + "function doTest() {\n"
            + "  setTimeout(function() { document.title += ' in timeout'; }, 5);\n"
            + "  wait();\n"
            + "  var xhr2 = new XMLHttpRequest();\n"
            + "  var handler = function() {\n"
            + "    if (xhr2.readyState == 4)\n"
            + "      document.title += xhr2.responseText;\n"
            + "  }\n"
            + "  xhr2.onreadystatechange = handler;\n"
            + "  xhr2.open('GET', '/foo.txt', true);\n"
            + "  xhr2.send('');\n"
            + "  wait();\n"
            + "}\n"
            + "setTimeout(doTest, 10);\n"
            + "</script></head><body></body></html>";

        getMockWebConnection().setDefaultResponse("hello", MimeType.TEXT_PLAIN);
        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("a=b,0; cookie: null")
    public void post() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('POST', '/test2?a=b', false);\n"
            + "  xhr.send('');\n"
            + "  log(xhr.responseText);\n"
            + "}\n"
            + "</script></head><body onload='test()'></body></html>";

        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/test2", PostServlet2.class);

        loadPage2(html, servlets);
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("a=b,0; cookie: cookie=sweet")
    public void post_cookies() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('POST', '/test2?a=b', false);\n"
            + "  xhr.send('');\n"
            + "  log(xhr.responseText);\n"
            + "}\n"
            + "</script></head><body onload='test()'></body></html>";

        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/test2", PostServlet2.class);

        List<NameValuePair> responseHeader = null;
        responseHeader = new ArrayList<>();
        responseHeader.add(new NameValuePair("Set-Cookie", "cookie=sweet"));

        getMockWebConnection().setResponse(URL_FIRST, "<html></html>",
                200, "OK", "text/html;charset=ISO-8859-1", ISO_8859_1, responseHeader);
        loadPage2(URL_FIRST, null);

        loadPage2(html, servlets);
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * The method override header with a forbidden method.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void setRequestHeaderMethodOverrideTrace() throws Exception {
        setRequestHeader("X-HTTP-Method-Override", "TRACE");
    }

    /**
     * The method override header with a forbidden method (lower case).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void setRequestHeaderMethodOverrideTrack() throws Exception {
        setRequestHeader("X-Method-Override", "track");
    }

    /**
     * The method override header with a forbidden method.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void setRequestHeaderHttpMethodConnect() throws Exception {
        setRequestHeader("X-HTTP-Method", "CONNECT");
    }

    /**
     * The method override header with a list containing a forbidden method.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("false")
    public void setRequestHeaderMethodOverrideList() throws Exception {
        setRequestHeader("X-HTTP-Method-Override", "GET, TRACE");
    }

    /**
     * The method override header with an allowed method.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void setRequestHeaderMethodOverridePut() throws Exception {
        setRequestHeader("X-HTTP-Method-Override", "PUT");
    }

    /**
     * The User-Agent header (removed from the forbidden headers of the Fetch standard).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "false",
            FF = "true",
            FF_ESR = "true")
    public void setRequestHeaderUserAgent() throws Exception {
        setRequestHeader("User-Agent", "HtmlUnitTest");
    }

    /**
     * The Content-Transfer-Encoding header.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void setRequestHeaderContentTransferEncoding() throws Exception {
        setRequestHeader("Content-Transfer-Encoding", "HtmlUnitTest");
    }

    /**
     * Sends a request with the given header; logs whether the server got the header value.
     */
    private void setRequestHeader(final String name, final String value) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('GET', '/headerEcho?name=" + name + "', false);\n"
            + "  xhr.setRequestHeader('" + name + "', '" + value + "');\n"
            + "  xhr.send();\n"
            + "  log(xhr.responseText.indexOf('" + value + "') > -1);\n"
            + "}\n"
            + "</script></head><body onload='test()'></body></html>";

        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/headerEcho", HeaderEchoServlet.class);

        loadPage2(html, servlets);
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * The timeout is a timer; a response that is slower than the timeout is a timeout
     * even if every single read of the response is fast enough.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"timeout 4 0", "loadend 4 0"})
    public void timeoutSlowResponse() throws Exception {
        timeoutSlow("/slow");
    }

    /**
     * A request that fails (here the connection is closed in the middle of the response)
     * after the timeout has elapsed is a timeout, not an error.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"timeout 4 0", "loadend 4 0"})
    public void timeoutSlowResponseFailingAfterTimeout() throws Exception {
        timeoutSlow("/slow?truncate=true");
    }

    private void timeoutSlow(final String url) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('GET', '" + url + "', true);\n"
            + "  xhr.timeout = 150;\n"
            + "  xhr.onload = function() { log('load ' + xhr.readyState + ' ' + xhr.status); };\n"
            + "  xhr.onerror = function() { log('error ' + xhr.readyState + ' ' + xhr.status); };\n"
            + "  xhr.ontimeout = function() { log('timeout ' + xhr.readyState + ' ' + xhr.status); };\n"
            + "  xhr.onloadend = function() { log('loadend ' + xhr.readyState + ' ' + xhr.status); };\n"
            + "  xhr.send();\n"
            + "}\n"
            + "</script></head><body onload='test()'></body></html>";

        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/slow", SlowResponseServlet.class);

        loadPage2(html, servlets);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * Writes the response in small chunks with pauses (and optionally
     * closes the connection before the announced content length was sent).
     */
    public static class SlowResponseServlet extends HttpServlet {

        @Override
        protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws IOException {
            resp.setContentType(MimeType.TEXT_PLAIN);
            final boolean truncate = req.getParameter("truncate") != null;
            resp.setContentLength(truncate ? 100 : 10);
            final OutputStream out = resp.getOutputStream();
            try {
                for (int i = 0; i < 10; i++) {
                    out.write('x');
                    out.flush();
                    Thread.sleep(40);
                }
            }
            catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (truncate) {
                // the client gets less than the announced content
                resp.getOutputStream().close();
            }
        }
    }

    /**
     * Answers with the value of the request header given by the parameter 'name'.
     */
    public static class HeaderEchoServlet extends HttpServlet {

        @Override
        protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws IOException {
            resp.setContentType(MimeType.TEXT_PLAIN);
            final String name = req.getParameter("name");
            resp.getWriter().write(name + "=" + req.getHeader(name));
        }
    }

    /**
     * Servlet for {@link #post()}.
     */
    public static class PostServlet2 extends HttpServlet {

        @Override
        protected void doPost(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
            final Writer writer = resp.getWriter();

            writer.write(req.getQueryString() + ',' + req.getContentLength());

            final String cookie = req.getHeader(HttpHeader.COOKIE);
            writer.write("; cookie: " + cookie);
        }
    }

    /**
     * Firefox up to 3.6 does not call "onreadystatechange" handler if sync.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("4")
    public void onreadystatechange_sync() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      var xhr;\n"
            + "      function test() {\n"
            + "        xhr = new XMLHttpRequest();\n"
            + "        xhr.open('GET', '" + URL_SECOND + "', false);\n"
            + "        xhr.onreadystatechange = onStateChange;\n"
            + "        xhr.send('');\n"
            + "      }\n"
            + "      function onStateChange() {\n"
            + "        log(xhr.readyState);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        final String xml =
              "<xml>\n"
            + "<content>blah</content>\n"
            + "<content>blah2</content>\n"
            + "</xml>";

        getMockWebConnection().setResponse(URL_SECOND, xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * Firefox up to 3.6 does not call "onreadystatechange" handler if sync.
     * Firefox provides an event parameter.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Event]#[object XMLHttpRequest]")
    public void onreadystatechangeSyncWithParam() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      var xhr;\n"
            + "      function test() {\n"
            + "        xhr = new XMLHttpRequest();\n"
            + "        xhr.open('GET', '" + URL_SECOND + "', false);\n"
            + "        xhr.onreadystatechange = onStateChange;\n"
            + "        xhr.send('');\n"
            + "      }\n"
            + "      function onStateChange(e) {\n"
            + "        if (xhr.readyState == 4) {\n"
            + "          if(e) log(e + '#' + e.target);\n"
            + "          else log('no param');\n"
            + "        }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        final String xml =
              "<xml>\n"
            + "<content>blah</content>\n"
            + "</xml>";

        getMockWebConnection().setResponse(URL_SECOND, xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * Firefox up to 3.6 does not call "onreadystatechange" handler if sync.
     * Firefox provides an event parameter.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Event]#[object XMLHttpRequest]")
    public void onreadystatechangeAsyncWithParam() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      var xhr;\n"
            + "      function test() {\n"
            + "        xhr = new XMLHttpRequest();\n"
            + "        xhr.open('GET', '" + URL_SECOND + "', true);\n"
            + "        xhr.onreadystatechange = onStateChange;\n"
            + "        xhr.send('');\n"
            + "      }\n"
            + "      function onStateChange(e) {\n"
            + "        if (xhr.readyState == 4) {\n"
            + "          if(e) log(e + '#' + e.target);\n"
            + "          else log('no param');\n"
            + "        }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        final String xml =
              "<xml>\n"
            + "<content>blah</content>\n"
            + "</xml>";

        getMockWebConnection().setResponse(URL_SECOND, xml, MimeType.TEXT_XML);
        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * Test the simplest CORS case. A cross-origin simple request,
     * server replies "allow *".
     * @throws Exception if the test fails.
     */
    @Test
    @Alerts({"ok", "4"})
    public void sameOriginCorsSimple() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  try {\n"
            + "    xhr.open('GET', '" + URL_CROSS_ORIGIN + "', false);\n"
            + "    log('ok');\n"
            + "    xhr.send();\n"
            + "    log(xhr.readyState);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        final List<NameValuePair> responseHeaders = new ArrayList<>();
        responseHeaders.add(new NameValuePair("access-control-allow-origin", "*"));
        getMockWebConnection().setResponse(URL_CROSS_ORIGIN,
                                           "<empty/>",
                                           200,
                                           "OK",
                                           MimeType.TEXT_XML,
                                           UTF_8, responseHeaders);
        loadPageVerifyTitle2(html);
    }

    /**
     * Test the correct origin header.
     * @throws Exception if the test fails.
     */
    @Test
    @Alerts({"ok", "4", "<null>"})
    public void baseUrlAbsoluteRequest() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<base href='" + URL_CROSS_ORIGIN_BASE + "'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  try {\n"
            + "    xhr.open('GET', '" + URL_SECOND + "', false);\n"
            + "    log('ok');\n"
            + "    xhr.send();\n"
            + "    log(xhr.readyState);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        final List<NameValuePair> responseHeaders = new ArrayList<>();
        responseHeaders.add(new NameValuePair("access-control-allow-origin", "*"));
        getMockWebConnection().setResponse(URL_SECOND,
                                           "<empty/>",
                                           200,
                                           "OK",
                                           MimeType.TEXT_XML,
                                           UTF_8, responseHeaders);

        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, Arrays.copyOfRange(getExpectedAlerts(), 0, 2));

        final Map<String, String> lastAdditionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        String origin = lastAdditionalHeaders.get(HttpHeader.ORIGIN);
        if (origin == null) {
            origin = "<null>";
        }
        assertEquals(getExpectedAlerts()[2], origin);
    }

    /**
     * Test the correct origin header.
     * @throws Exception if the test fails.
     */
    @Test
    @Alerts({"ok", "4", "§§URL§§"})
    public void baseUrlAbsoluteRequestOtherUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<base href='" + URL_CROSS_ORIGIN_BASE + "'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  try {\n"
            + "    xhr.open('GET', '" + URL_CROSS_ORIGIN2 + "', false);\n"
            + "    log('ok');\n"
            + "    xhr.send();\n"
            + "    log(xhr.readyState);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        final List<NameValuePair> responseHeaders = new ArrayList<>();
        responseHeaders.add(new NameValuePair("access-control-allow-origin", "*"));
        getMockWebConnection().setResponse(URL_CROSS_ORIGIN2,
                                           "<empty/>",
                                           200,
                                           "OK",
                                           MimeType.TEXT_XML,
                                           UTF_8, responseHeaders);

        expandExpectedAlertsVariables("http://localhost:" + PORT);
        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, Arrays.copyOfRange(getExpectedAlerts(), 0, 2));

        final Map<String, String> lastAdditionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        String origin = lastAdditionalHeaders.get(HttpHeader.ORIGIN);
        if (origin == null) {
            origin = "<null>";
        }
        assertEquals(getExpectedAlerts()[2], origin);
    }

    /**
     * Test the correct origin header.
     * @throws Exception if the test fails.
     */
    @Test
    @Alerts({"ok", "4", "§§URL§§"})
    public void baseUrlRelativeRequest() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<base href='" + URL_CROSS_ORIGIN_BASE + "'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  try {\n"
            + "    xhr.open('GET', 'corsAllowAll', false);\n"
            + "    log('ok');\n"
            + "    xhr.send();\n"
            + "    log(xhr.readyState);\n"
            + "  } catch(e) { log('exception ' + e); }\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        final List<NameValuePair> responseHeaders = new ArrayList<>();
        responseHeaders.add(new NameValuePair("access-control-allow-origin", "*"));
        getMockWebConnection().setResponse(new URL(URL_CROSS_ORIGIN_BASE, "/corsAllowAll"),
                                           "<empty/>",
                                           200,
                                           "OK",
                                           MimeType.TEXT_XML,
                                           UTF_8, responseHeaders);

        expandExpectedAlertsVariables("http://localhost:" + PORT);
        final WebDriver driver = loadPage2(html);
        verifyTitle2(driver, Arrays.copyOfRange(getExpectedAlerts(), 0, 2));

        final Map<String, String> lastAdditionalHeaders = getMockWebConnection().getLastAdditionalHeaders();
        String origin = lastAdditionalHeaders.get(HttpHeader.ORIGIN);
        if (origin == null) {
            origin = "<null>";
        }
        assertEquals(getExpectedAlerts()[2], origin);
    }

    @Override
    protected boolean needThreeConnections() {
        return true;
    }

    /**
     * Test XMLHttpRequest with basic authentication.
     * @throws Exception on failure
     */
    @Test
    @Alerts("Basic:Zm9vOmJhcg==")
    public void basicAuthenticationRequest() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "  <head>\n"
                        + "    <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "      var request;\n"
                        + "      function testBasicAuth() {\n"
                        + "        var request = new XMLHttpRequest();\n"
                        + "        request.open('GET', '/protected/token', false, 'foo', 'bar');\n"
                        + "        request.send();\n"
                        + "        log(request.responseText);\n"
                        + "      }\n"
                        + "    </script>\n"
                        + "  </head>\n"
                        + "  <body onload='testBasicAuth()'>\n"
                        + "  </body>\n"
                        + "</html>";

        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/protected/token", BasicAuthenticationServlet.class);

        loadPage2(html, servlets);
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * Test XMLHttpRequest with basic authentication.
     * @throws Exception on failure
     */
    @Test
    @Alerts("<xml></xml>")
    public void openNullUserIdNullPassword() throws Exception {
        final String html =
                "<html>\n"
                        + "  <head>\n"
                        + "    <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "      var request;\n"
                        + "      function testBasicAuth() {\n"
                        + "        var request = new XMLHttpRequest();\n"
                        + "        request.open('GET', '" + URL_SECOND + "', false, null, null);\n"
                        + "        request.send();\n"
                        + "        log(request.responseText);\n"
                        + "      }\n"
                        + "    </script>\n"
                        + "  </head>\n"
                        + "  <body onload='testBasicAuth()'>\n"
                        + "  </body>\n"
                        + "</html>";

        getMockWebConnection().setResponse(URL_SECOND, "<xml></xml>", MimeType.TEXT_XML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("PATCH|some body data")
    public void patch() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "  xhr.open('PATCH', '/test2', false);\n"
            + "  xhr.send('some body data');\n"
            + "  log(xhr.responseText);\n"
            + "}\n"
            + "</script></head><body onload='test()'></body></html>";

        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/test2", PatchServlet2.class);

        loadPage2(html, servlets);
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * Servlet for {@link #patch()}.
     */
    public static class PatchServlet2 extends HttpServlet {

        @Override
        protected void service(final HttpServletRequest req, final HttpServletResponse resp)
            throws ServletException, IOException {
            final Writer writer = resp.getWriter();
            writer.write(req.getMethod());
            writer.write('|');
            writer.write(IOUtils.toString(req.getReader()));
        }
    }

    /**
     * Servlet for {@link #encodedXml()}.
     */
    public static class EncodedXmlServlet extends HttpServlet {
        private static final String RESPONSE = "<xml><content>blah</content></xml>";

        /**
         * {@inheritDoc}
         */
        @Override
        protected void doGet(final HttpServletRequest request, final HttpServletResponse response) throws IOException {
            final byte[] bytes = RESPONSE.getBytes(UTF_8);
            final ByteArrayOutputStream bos = new ByteArrayOutputStream();
            final GZIPOutputStream gout = new GZIPOutputStream(bos);
            gout.write(bytes);
            gout.finish();

            final byte[] encoded = bos.toByteArray();

            response.setContentType(MimeType.TEXT_XML);
            response.setCharacterEncoding(UTF_8.name());
            response.setStatus(200);
            response.setContentLength(encoded.length);
            response.setHeader("Content-Encoding", "gzip");

            final OutputStream rout = response.getOutputStream();
            rout.write(encoded);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<xml><content>blah</content></xml>", "text/xml;charset=utf-8", "gzip", "45"})
    public void encodedXml() throws Exception {
        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/test", EncodedXmlServlet.class);

        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "  <head>\n"
                        + "    <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "      var request;\n"
                        + "      function testBasicAuth() {\n"
                        + "        var request = new XMLHttpRequest();\n"
                        + "        request.open('GET', '/test', false, null, null);\n"
                        + "        request.send();\n"
                        + "        log(request.responseText);\n"
                        + "        log(request.getResponseHeader('content-type'));\n"
                        + "        log(request.getResponseHeader('content-encoding'));\n"
                        + "        log(request.getResponseHeader('content-length'));\n"
                        + "      }\n"
                        + "    </script>\n"
                        + "  </head>\n"
                        + "  <body onload='testBasicAuth()'>\n"
                        + "  </body>\n"
                        + "</html>";

        loadPage2(html, servlets);
        verifyTitle2(getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "", "content-type:\\stext/xml;charset=iso-8859-1\\r\\n"
                        + "date\\sXYZ\\sGMT\\r\\n"
                        + "server:\\sJetty(XXX)\\r\\n"
                        + "transfer-encoding:\\schunked\\r\\n"})
    @HtmlUnitNYI(CHROME = {"", "", "Server:\\sJetty(XXX)\\r\\nDate\\sXYZ\\sGMT\\r\\n"
                                    + "Content-Type:\\stext/xml;charset=iso-8859-1\\r\\n"
                                    + "Transfer-Encoding:\\schunked\\r\\n"},
            EDGE = {"", "", "Server:\\sJetty(XXX)\\r\\nDate\\sXYZ\\sGMT\\r\\n"
                                    + "Content-Type:\\stext/xml;charset=iso-8859-1\\r\\n"
                                    + "Transfer-Encoding:\\schunked\\r\\n"},
            FF = {"", "", "Server:\\sJetty(XXX)\\r\\nDate\\sXYZ\\sGMT\\r\\n"
                                    + "Content-Type:\\stext/xml;charset=iso-8859-1\\r\\n"
                                    + "Transfer-Encoding:\\schunked\\r\\n"},
            FF_ESR = {"", "", "Server:\\sJetty(XXX)\\r\\nDate\\sXYZ\\sGMT\\r\\n"
                                    + "Content-Type:\\stext/xml;charset=iso-8859-1\\r\\n"
                                    + "Transfer-Encoding:\\schunked\\r\\n"})
    public void getAllResponseHeaders() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "  <head>\n"
                        + "    <script>\n"
                        + LOG_TITLE_FUNCTION_NORMALIZE
                        + "      var request;\n"
                        + "      function testBasicAuth() {\n"
                        + "        var request = new XMLHttpRequest();\n"
                        + "        try {\n"
                        + "          log(request.getAllResponseHeaders());\n"
                        + "        } catch(e) { log('exception-created'); }\n"

                        + "        request.open('GET', '" + URL_SECOND + "', false, null, null);\n"
                        + "        try {\n"
                        + "          log(request.getAllResponseHeaders());\n"
                        + "        } catch(e) { log('exception-opened'); }\n"

                        + "        request.send();\n"
                        + "        try {\n"
                        + "          log(request.getAllResponseHeaders().replace(/Jetty\\(.*\\)/, 'Jetty(XXX)')"
                        + "             .replace(/Date.*GMT/, 'Date XYZ GMT').replace(/date.*GMT/, 'date XYZ GMT'));\n"
                        + "        } catch(e) { log('exception-sent'); }\n"
                        + "      }\n"
                        + "    </script>\n"
                        + "  </head>\n"
                        + "  <body onload='testBasicAuth()'>\n"
                        + "  </body>\n"
                        + "</html>";

        getMockWebConnection().setResponse(URL_SECOND, "<xml></xml>", MimeType.TEXT_XML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null", "null", "null",
             "text/xml;charset=iso-8859-1", "text/xml;charset=iso-8859-1",
             "text/xml;charset=iso-8859-1", "null"})
    public void getResponseHeader() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "  <head>\n"
                        + "    <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "      var request;\n"
                        + "      function testBasicAuth() {\n"
                        + "        var request = new XMLHttpRequest();\n"
                        + "        try {\n"
                        + "          log(request.getResponseHeader('Content-Type'));\n"
                        + "          log(request.getResponseHeader('unknown'));\n"
                        + "        } catch(e) { log('exception-created'); }\n"

                        + "        request.open('GET', '" + URL_SECOND + "', false, null, null);\n"
                        + "        try {\n"
                        + "          log(request.getResponseHeader('Content-Type'));\n"
                        + "          log(request.getResponseHeader('unknown'));\n"
                        + "        } catch(e) { log('exception-opened'); }\n"

                        + "        request.send();\n"
                        + "        try {\n"
                        + "          log(request.getResponseHeader('Content-Type'));\n"
                        + "          log(request.getResponseHeader('content-type'));\n"
                        + "          log(request.getResponseHeader('coNTENt-type'));\n"
                        + "          log(request.getResponseHeader('unknown'));\n"
                        + "        } catch(e) { log('exception-sent'); }\n"
                        + "      }\n"
                        + "    </script>\n"
                        + "  </head>\n"
                        + "  <body onload='testBasicAuth()'>\n"
                        + "  </body>\n"
                        + "</html>";

        getMockWebConnection().setResponse(URL_SECOND, "<xml></xml>", MimeType.TEXT_XML);

        loadPageVerifyTitle2(html);
    }

    /**
     * Set-Cookie and Set-Cookie2 are forbidden response header names; scripts must not see them
     * (otherwise the value of HttpOnly cookies is readable).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null", "null", "false", "false", "abc"})
    public void getResponseHeaderSetCookie() throws Exception {
        final String html = DOCTYPE_HTML
                        + "<html>\n"
                        + "  <head>\n"
                        + "    <script>\n"
                        + LOG_TITLE_FUNCTION
                        + "      function test() {\n"
                        + "        var request = new XMLHttpRequest();\n"
                        + "        request.open('GET', '" + URL_SECOND + "', false);\n"
                        + "        request.send();\n"
                        + "        log(request.getResponseHeader('Set-Cookie'));\n"
                        + "        log(request.getResponseHeader('set-cookie'));\n"
                        + "        log(request.getResponseHeader('Set-Cookie2'));\n"
                        + "        var headers = request.getAllResponseHeaders().toLowerCase();\n"
                        + "        log(headers.indexOf('set-cookie') != -1);\n"
                        + "        log(headers.indexOf('secret') != -1);\n"
                        + "        log(request.getResponseHeader('X-Custom'));\n"
                        + "      }\n"
                        + "    </script>\n"
                        + "  </head>\n"
                        + "  <body onload='test()'>\n"
                        + "  </body>\n"
                        + "</html>";

        final List<NameValuePair> responseHeaders = new ArrayList<>();
        responseHeaders.add(new NameValuePair("Set-Cookie", "session=secret; HttpOnly"));
        responseHeaders.add(new NameValuePair("Set-Cookie2", "legacy=secret"));
        responseHeaders.add(new NameValuePair("X-Custom", "abc"));
        getMockWebConnection().setResponse(URL_SECOND, "<xml></xml>", 200, "OK", MimeType.TEXT_XML,
                responseHeaders);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("exception catched")
    public void createFromPrototypeAndDefineProperty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var f = function() {};\n"
            + "f.prototype = Object.create(window.XMLHttpRequest.prototype);\n"
            + "try {\n"
            + "  f.prototype['onerror'] = function() {};\n"
            + "  log('no exception');\n"
            + "} catch(e) { log('exception catched'); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("exception for onerror")
    @HtmlUnitNYI(CHROME = "read onerror",
            EDGE = "read onerror",
            FF = "read onerror",
            FF_ESR = "read onerror")
    public void readPropertyFromPrototypeShouldThrow() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var p = 'onerror';\n"
            + "try {\n"
            + "  var x = window.XMLHttpRequest.prototype[p];\n"
            + "  log('read ' + p);\n"
            + "} catch(e) { log('exception for ' + p); }\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("4")
    public void onreadystatechange_eventListener() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      var xhr;\n"
            + "      function test() {\n"
            + "        xhr = new XMLHttpRequest();\n"
            + "        xhr.open('GET', '" + URL_SECOND + "', false);\n"
            + "        xhr.addEventListener('readystatechange', onStateChange);\n"
            + "        xhr.send('');\n"
            + "      }\n"
            + "      function onStateChange() {\n"
            + "        log(xhr.readyState);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  </body>\n"
            + "</html>";

        final String xml =
              "<xml>\n"
            + "<content>blah</content>\n"
            + "<content>blah2</content>\n"
            + "</xml>";

        getMockWebConnection().setResponse(URL_SECOND, xml, MimeType.TEXT_XML);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void sendPostWithRedirect307() throws Exception {
        postRedirect(307, HttpMethod.POST, new URL(URL_FIRST, "/page2.html").toExternalForm(), "param=content");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void sendPostWithRedirect308() throws Exception {
        postRedirect(308, HttpMethod.POST, new URL(URL_FIRST, "/page2.html").toExternalForm(), "param=content");
    }

    private void postRedirect(final int code, final HttpMethod httpMethod,
            final String redirectUrl, final String content) throws Exception {
        redirect("POST", code, httpMethod, redirectUrl, content);
    }

    /**
     * Sends a synchronous request that is answered by a redirect and verifies the request that follows.
     *
     * @param requestMethod the method of the request
     * @param code the status code of the redirect
     * @param expectedMethod the expected method of the request that follows the redirect
     * @param redirectUrl the target of the redirect
     * @param content the content to send
     * @throws Exception if the test fails
     */
    private void redirect(final String requestMethod, final int code, final HttpMethod expectedMethod,
            final String redirectUrl, final String content) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    try {\n"
            + "      xhr.open('" + requestMethod + "', 'redirect.html', false);\n"
            + "      xhr.send('" + content + "');\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final int reqCount = getMockWebConnection().getRequestCount();

        final URL url = new URL(URL_FIRST, "page2.html");
        getMockWebConnection().setResponse(url, html);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", redirectUrl));
        getMockWebConnection().setDefaultResponse("", code, "* Redirect", null, headers);

        expandExpectedAlertsVariables(URL_FIRST);
        loadPage2(html);

        assertEquals(reqCount + Integer.parseInt(getExpectedAlerts()[0]), getMockWebConnection().getRequestCount());

        final WebRequest lastRequest = getMockWebConnection().getLastWebRequest();
        assertEquals(expectedMethod, lastRequest.getHttpMethod());
        if (HttpMethod.GET == expectedMethod) {
            // the body is gone, and the headers that describe it
            assertTrue(lastRequest.getRequestBody() == null || lastRequest.getRequestBody().isEmpty());
            for (final String name : lastRequest.getAdditionalHeaders().keySet()) {
                assertFalse(name, HttpHeader.CONTENT_TYPE.equalsIgnoreCase(name) || "Content-Length".equalsIgnoreCase(name));
            }
        }
        else {
            assertNotNull(lastRequest.getRequestBody());
            assertFalse(lastRequest.getRequestBody().isEmpty());
            assertEquals(content, lastRequest.getRequestBody());
        }
    }

    /**
     * 301, 302 and 303 turn a POST into a GET without the body.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void sendPostWithRedirect301() throws Exception {
        redirect("POST", 301, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm(), "param=content");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void sendPostWithRedirect302() throws Exception {
        redirect("POST", 302, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm(), "param=content");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void sendPostWithRedirect303() throws Exception {
        redirect("POST", 303, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm(), "param=content");
    }

    /**
     * 301 and 302 only change the method POST.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void sendPutWithRedirect302() throws Exception {
        redirect("PUT", 302, HttpMethod.PUT, new URL(URL_FIRST, "/page2.html").toExternalForm(), "param=content");
    }

    /**
     * 303 changes all methods but GET and HEAD.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void sendPutWithRedirect303() throws Exception {
        redirect("PUT", 303, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm(), "param=content");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("3")
    public void sendDeleteWithRedirect303() throws Exception {
        redirect("DELETE", 303, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm(), "param=content");
    }

    /**
     * A redirect loop ends with a network error.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NetworkError/DOMException")
    public void redirectLoop() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    try {\n"
            + "      xhr.open('GET', 'loop.html', false);\n"
            + "      xhr.send();\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", new URL(URL_FIRST, "/loop.html").toExternalForm()));
        getMockWebConnection().setDefaultResponse("", 302, "Found", null, headers);

        loadPageVerifyTitle2(html);
    }

    /**
     * The state changes to 3 (loading) if there is some data.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "3", "4"})
    public void readyStateWithBody() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "x", MimeType.TEXT_PLAIN);
        readyStates("GET", URL_SECOND.toExternalForm(), null);
    }

    /**
     * The state 3 (loading) is skipped if there is no data.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "4"})
    public void readyStateEmptyBody() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "", MimeType.TEXT_PLAIN);
        readyStates("GET", URL_SECOND.toExternalForm(), null);
    }

    /**
     * The state 3 (loading) is skipped if there is no data.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "4"})
    public void readyStateEmptyBody404() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "", 404, "Not Found",
                MimeType.TEXT_PLAIN, new ArrayList<>());
        readyStates("GET", URL_SECOND.toExternalForm(), null);
    }

    /**
     * The state 3 (loading) is skipped if there is no data.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "4"})
    public void readyStateNoContent() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "", 204, "No Content",
                MimeType.TEXT_PLAIN, new ArrayList<>());
        readyStates("GET", URL_SECOND.toExternalForm(), null);
    }

    /**
     * The state 3 (loading) is skipped if there is no data.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "4"})
    public void readyStateHead() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "x", MimeType.TEXT_PLAIN);
        readyStates("HEAD", URL_SECOND.toExternalForm(), null);
    }

    /**
     * The encoded content is not empty but there is no data after decoding.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "4"})
    public void readyStateEmptyGzip() throws Exception {
        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/emptyGzip", EmptyGzipServlet.class);
        readyStates("GET", "/emptyGzip", servlets);
    }

    /**
     * Sends an asynchronous request and logs all values of {@code readyState}.
     *
     * @param method the method of the request
     * @param url the url to request
     * @param servlets the servlets or {@code null} to use the mock connection
     * @throws Exception if the test fails
     */
    private void readyStates(final String method, final String url,
            final Map<String, Class<? extends Servlet>> servlets) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.onreadystatechange = function() { log(xhr.readyState); };\n"
            + "    xhr.open('" + method + "', '" + url + "', true);\n"
            + "    xhr.send();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        final WebDriver driver = servlets == null ? loadPage2(html) : loadPage2(html, servlets);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Answers with an empty content, encoded with gzip.
     */
    public static class EmptyGzipServlet extends HttpServlet {

        @Override
        protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws IOException {
            final ByteArrayOutputStream bos = new ByteArrayOutputStream();
            new GZIPOutputStream(bos).close();

            resp.setContentType(MimeType.TEXT_PLAIN);
            resp.setHeader("Content-Encoding", "gzip");
            resp.setContentLength(bos.size());
            resp.getOutputStream().write(bos.toByteArray());
        }
    }

    /**
     * Only Firefox fires a progress event if there is no data (like described in the XHR standard).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"loadstart", "load", "loadend"},
            FF = {"loadstart", "progress", "load", "loadend"},
            FF_ESR = {"loadstart", "progress", "load", "loadend"})
    public void progressEmptyBody() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    ['loadstart', 'progress', 'load', 'loadend'].forEach(function(type) {\n"
            + "      xhr.addEventListener(type, function() { log(type); });\n"
            + "    });\n"
            + "    xhr.open('GET', '" + URL_SECOND + "', true);\n"
            + "    xhr.send();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        getMockWebConnection().setResponse(URL_SECOND, "", MimeType.TEXT_PLAIN);
        verifyTitle2(DEFAULT_WAIT_TIME, loadPage2(html), getExpectedAlerts());
    }

    /**
     * If there is some data, the progress event is fired in state 3 (loading).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"readystatechange 1", "loadstart 1", "readystatechange 2", "readystatechange 3", "progress 3",
             "readystatechange 4", "load 4", "loadend 4"})
    public void eventsWithReadyStateBody() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "x", MimeType.TEXT_PLAIN);
        eventsWithReadyState("GET");
    }

    /**
     * If there is no data, the progress event (Firefox) is fired before the state changes to 4 (done).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"readystatechange 1", "loadstart 1", "readystatechange 2",
                       "readystatechange 4", "load 4", "loadend 4"},
            FF = {"readystatechange 1", "loadstart 1", "readystatechange 2", "progress 2",
                  "readystatechange 4", "load 4", "loadend 4"},
            FF_ESR = {"readystatechange 1", "loadstart 1", "readystatechange 2", "progress 2",
                      "readystatechange 4", "load 4", "loadend 4"})
    public void eventsWithReadyStateEmptyBody() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "", MimeType.TEXT_PLAIN);
        eventsWithReadyState("GET");
    }

    /**
     * If there is no data, the progress event (Firefox) is fired before the state changes to 4 (done).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"readystatechange 1", "loadstart 1", "readystatechange 2",
                       "readystatechange 4", "load 4", "loadend 4"},
            FF = {"readystatechange 1", "loadstart 1", "readystatechange 2", "progress 2",
                  "readystatechange 4", "load 4", "loadend 4"},
            FF_ESR = {"readystatechange 1", "loadstart 1", "readystatechange 2", "progress 2",
                      "readystatechange 4", "load 4", "loadend 4"})
    public void eventsWithReadyStateNoContent() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "", 204, "No Content",
                MimeType.TEXT_PLAIN, new ArrayList<>());
        eventsWithReadyState("GET");
    }

    /**
     * If there is no data, the progress event (Firefox) is fired before the state changes to 4 (done).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"readystatechange 1", "loadstart 1", "readystatechange 2",
                       "readystatechange 4", "load 4", "loadend 4"},
            FF = {"readystatechange 1", "loadstart 1", "readystatechange 2", "progress 2",
                  "readystatechange 4", "load 4", "loadend 4"},
            FF_ESR = {"readystatechange 1", "loadstart 1", "readystatechange 2", "progress 2",
                      "readystatechange 4", "load 4", "loadend 4"})
    public void eventsWithReadyStateHead() throws Exception {
        getMockWebConnection().setResponse(URL_SECOND, "x", MimeType.TEXT_PLAIN);
        eventsWithReadyState("HEAD");
    }

    /**
     * Sends an asynchronous request to {@code URL_SECOND} and logs all events together with the {@code readyState}.
     *
     * @param method the method of the request
     * @throws Exception if the test fails
     */
    private void eventsWithReadyState(final String method) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    ['readystatechange', 'loadstart', 'progress', 'load', 'error', 'loadend'].forEach(function(type) {\n"
            + "      xhr.addEventListener(type, function() { log(type + ' ' + xhr.readyState); });\n"
            + "    });\n"
            + "    xhr.open('" + method + "', '" + URL_SECOND + "', true);\n"
            + "    xhr.send();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        verifyTitle2(DEFAULT_WAIT_TIME, loadPage2(html), getExpectedAlerts());
    }

    /**
     * Testing event invocation order.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"onreadystatechange_1: readyState=1",
                      "onreadystatechange_2: readyState=1",
                      "onreadystatechange_p: readyState=1",
                      "onreadystatechange_3: readyState=1",
                      "onreadystatechange_4: readyState=1",
                      "onreadystatechange_1: readyState=2",
                      "onreadystatechange_2: readyState=2",
                      "onreadystatechange_p: readyState=2",
                      "onreadystatechange_3: readyState=2",
                      "onreadystatechange_4: readyState=2",
                      "onreadystatechange_1: readyState=4",
                      "onreadystatechange_2: readyState=4",
                      "onreadystatechange_p: readyState=4",
                      "onreadystatechange_3: readyState=4",
                      "onreadystatechange_4: readyState=4"},
            FF = {"onreadystatechange_2: readyState=1",
                  "onreadystatechange_4: readyState=1",
                  "onreadystatechange_2: readyState=2",
                  "onreadystatechange_4: readyState=2",
                  "onreadystatechange_2: readyState=4",
                  "onreadystatechange_4: readyState=4"},
            FF_ESR = {"onreadystatechange_2: readyState=1",
                      "onreadystatechange_4: readyState=1",
                      "onreadystatechange_2: readyState=2",
                      "onreadystatechange_4: readyState=2",
                      "onreadystatechange_2: readyState=4",
                      "onreadystatechange_4: readyState=4"})
    @HtmlUnitNYI(FF = {"onreadystatechange_1: readyState=1",
                   "onreadystatechange_2: readyState=1",
                   "onreadystatechange_p: readyState=1",
                   "onreadystatechange_3: readyState=1",
                   "onreadystatechange_4: readyState=1",
                   "onreadystatechange_1: readyState=2",
                   "onreadystatechange_2: readyState=2",
                   "onreadystatechange_p: readyState=2",
                   "onreadystatechange_3: readyState=2",
                   "onreadystatechange_4: readyState=2",
                   "onreadystatechange_1: readyState=4",
                   "onreadystatechange_2: readyState=4",
                   "onreadystatechange_p: readyState=4",
                   "onreadystatechange_3: readyState=4",
                   "onreadystatechange_4: readyState=4"},
            FF_ESR = {"onreadystatechange_1: readyState=1",
                       "onreadystatechange_2: readyState=1",
                       "onreadystatechange_p: readyState=1",
                       "onreadystatechange_3: readyState=1",
                       "onreadystatechange_4: readyState=1",
                       "onreadystatechange_1: readyState=2",
                       "onreadystatechange_2: readyState=2",
                       "onreadystatechange_p: readyState=2",
                       "onreadystatechange_3: readyState=2",
                       "onreadystatechange_4: readyState=2",
                       "onreadystatechange_1: readyState=4",
                       "onreadystatechange_2: readyState=4",
                       "onreadystatechange_p: readyState=4",
                       "onreadystatechange_3: readyState=4",
                       "onreadystatechange_4: readyState=4"})
    public void eventInvocationOrder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var xhr = new XMLHttpRequest();\n"
            + "\n"
            + "  var onreadystatechange_1 = function (e) {\n"
            + "    log('onreadystatechange_1: readyState=' + xhr.readyState);\n"
            + "  }\n"
            + "  var onreadystatechange_2 = function (e) {\n"
            + "    log('onreadystatechange_2: readyState=' + xhr.readyState);\n"
            + "    e.stopPropagation();\n"
            + "  }\n"
            + "  var onreadystatechange_3 = function (e) {\n"
            + "    log('onreadystatechange_3: readyState=' + xhr.readyState);\n"
            + "    e.stopPropagation();\n"
            + "  }\n"
            + "  var onreadystatechange_4 = function (e) {\n"
            + "    log('onreadystatechange_4: readyState=' + xhr.readyState);\n"
            + "  }\n"
            + "\n"
            + "  var onreadystatechange_p = function (e) {\n"
            + "    log('onreadystatechange_p: readyState=' + xhr.readyState);\n"
            + "  }\n"
            + "\n"
            + "  xhr.addEventListener('readystatechange', onreadystatechange_1, false);\n"
            + "  xhr.addEventListener('readystatechange', onreadystatechange_2, true);\n"
            + "  xhr.onreadystatechange = onreadystatechange_p;\n"
            + "  xhr.addEventListener('readystatechange', onreadystatechange_3, false);\n"
            + "  xhr.addEventListener('readystatechange', onreadystatechange_4, true);\n"
            + "  xhr.open('GET', 'foo.xml');\n"
            + "  xhr.send();\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>\n";

        getMockWebConnection().setDefaultResponse("");
        final WebDriver driver = loadPage2(html, URL_FIRST);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }
}
