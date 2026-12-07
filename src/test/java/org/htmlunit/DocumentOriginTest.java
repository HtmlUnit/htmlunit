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
package org.htmlunit;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for the use of the origin of the document ({@link DocumentOrigin}) for the requests
 * of a document: the Origin header, the CORS checks and the origin-clean flag. A sandboxed
 * document without 'allow-same-origin' has an opaque origin; all its requests are cross-origin
 * and the Origin header is 'null'. An about:blank, about:srcdoc or javascript: url document
 * has the origin of its creator.
 *
 * @author Ronald Brill
 */
public class DocumentOriginTest extends WebDriverTestCase {

    private static final String SANDBOX_SCRIPTS = "allow-scripts";
    private static final String SANDBOX_SAME_ORIGIN = "allow-scripts allow-same-origin";

    private static final String XHR_JS =
            "var xhr = new XMLHttpRequest();\n"
            + "xhr.open('GET', 'data.txt');\n"
            + "xhr.onload = function() { report('load ' + xhr.responseText); };\n"
            + "xhr.onerror = function() { report('error'); };\n"
            + "xhr.send();\n";

    private static final String FETCH_JS =
            "fetch('data.txt')\n"
            + "  .then(function(r) { return r.text(); })\n"
            + "  .then(function(t) { report('ok ' + t); })\n"
            + "  .catch(function(e) { report(e.name); });\n";

    private static final String IMAGE_JS =
            "var img = new Image();\n"
            + "img.onload = function() {\n"
            + "  var canvas = document.createElement('canvas');\n"
            + "  canvas.width = 1;\n"
            + "  canvas.height = 1;\n"
            + "  canvas.getContext('2d').drawImage(img, 0, 0);\n"
            + "  try {\n"
            + "    canvas.toDataURL();\n"
            + "    report('toDataURL ok');\n"
            + "  } catch(e) { report('toDataURL ' + e.name); }\n"
            + "};\n"
            + "img.onerror = function() { report('error'); };\n"
            + "img.src = 'img.png';\n";

    private static final String FORM_JS =
            "document.getElementById('f').submit();\n";

    /**
     * XMLHttpRequest of a sandboxed document to the url of its own server is cross-origin;
     * without CORS headers the request fails.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error")
    public void sandboxedXhrSameServer() throws Exception {
        setData();
        loadFrameVerify(SANDBOX_SCRIPTS, "", XHR_JS);
        assertOriginHeader(new URL(URL_FIRST, "data.txt"), "null");
    }

    /**
     * XMLHttpRequest of a sandboxed document to the url of its own server; the server allows
     * all origins.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("load data")
    public void sandboxedXhrSameServerCorsAllowed() throws Exception {
        setData(new NameValuePair("Access-Control-Allow-Origin", "*"));
        loadFrameVerify(SANDBOX_SCRIPTS, "", XHR_JS);
        assertOriginHeader(new URL(URL_FIRST, "data.txt"), "null");
    }

    /**
     * XMLHttpRequest of a sandboxed document with 'allow-same-origin' is same origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("load data")
    public void sandboxedAllowSameOriginXhrSameServer() throws Exception {
        setData();
        loadFrameVerify(SANDBOX_SAME_ORIGIN, "", XHR_JS);
        assertOriginHeader(new URL(URL_FIRST, "data.txt"), null);
    }

    /**
     * Fetch of a sandboxed document to the url of its own server is cross-origin;
     * without CORS headers the request fails.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void sandboxedFetchSameServer() throws Exception {
        setData();
        loadFrameVerify(SANDBOX_SCRIPTS, "", FETCH_JS);
        assertOriginHeader(new URL(URL_FIRST, "data.txt"), "null");
    }

    /**
     * Fetch of a sandboxed document to the url of its own server; the server allows
     * all origins.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ok data")
    public void sandboxedFetchSameServerCorsAllowed() throws Exception {
        setData(new NameValuePair("Access-Control-Allow-Origin", "*"));
        loadFrameVerify(SANDBOX_SCRIPTS, "", FETCH_JS);
        assertOriginHeader(new URL(URL_FIRST, "data.txt"), "null");
    }

    /**
     * Fetch of a sandboxed document with 'allow-same-origin' is same origin.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ok data")
    public void sandboxedAllowSameOriginFetchSameServer() throws Exception {
        setData();
        loadFrameVerify(SANDBOX_SAME_ORIGIN, "", FETCH_JS);
        assertOriginHeader(new URL(URL_FIRST, "data.txt"), null);
    }

    /**
     * An image of the own server is cross-origin for a sandboxed document; it taints the canvas.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("toDataURL SecurityError")
    public void sandboxedImageTaintsCanvas() throws Exception {
        setImage();
        loadFrameVerify(SANDBOX_SCRIPTS, "", IMAGE_JS);
    }

    /**
     * An image of the own server is same origin for a sandboxed document with 'allow-same-origin'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("toDataURL ok")
    public void sandboxedAllowSameOriginImage() throws Exception {
        setImage();
        loadFrameVerify(SANDBOX_SAME_ORIGIN, "", IMAGE_JS);
    }

    /**
     * The Origin header of a form submission (POST) of a sandboxed document is 'null'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submitted")
    public void sandboxedFormPost() throws Exception {
        setActionPage();
        loadFrameVerify("allow-scripts allow-forms",
                "<form id='f' method='post' action='action.html'><input name='p' value='v'></form>\n",
                FORM_JS);
        assertOriginHeader(new URL(URL_FIRST, "action.html"), "null");
    }

    /**
     * The Origin header of a form submission (POST) of a sandboxed document with 'allow-same-origin'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submitted")
    public void sandboxedAllowSameOriginFormPost() throws Exception {
        setActionPage();
        loadFrameVerify("allow-scripts allow-forms allow-same-origin",
                "<form id='f' method='post' action='action.html'><input name='p' value='v'></form>\n",
                FORM_JS);
        assertOriginHeader(new URL(URL_FIRST, "action.html"), "http://localhost:" + PORT);
    }

    /**
     * The Origin header of a form submission (POST) of an about:blank document is the origin of the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submitted")
    public void aboutBlankFormPost() throws Exception {
        setActionPage();
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "  function test() {\n"
            + "    var doc = document.getElementById('i').contentDocument;\n"
            + "    doc.body.innerHTML = \"<form id='f' method='post' action='" + URL_FIRST + "action.html'>"
                            + "<input name='p' value='v'></form>\";\n"
            + "    doc.getElementById('f').submit();\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<iframe id='i'></iframe>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
        assertOriginHeader(new URL(URL_FIRST, "action.html"), "http://localhost:" + PORT);
    }

    /**
     * The Origin header of a form submission (POST) of an about:srcdoc document is the origin of the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submitted")
    public void srcdocFormPost() throws Exception {
        setActionPage();
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe srcdoc=\"<form id='f' method='post' action='" + URL_FIRST + "action.html'>"
                    + "<input name='p' value='v'></form>"
                    + "<script>document.getElementById('f').submit();</script>\"></iframe>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
        assertOriginHeader(new URL(URL_FIRST, "action.html"), "http://localhost:" + PORT);
    }

    /**
     * The Origin header of a beacon of a sandboxed document is 'null'.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void sandboxedSendBeacon() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "beacon"), "");
        loadFrameVerify(SANDBOX_SCRIPTS, "", "report(navigator.sendBeacon('beacon', 'data'));\n");
        assertOriginHeader(new URL(URL_FIRST, "beacon"), "null");
    }

    /**
     * The document of a data: url iframe has an opaque origin; the parent has no access.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("null")
    public void dataUrlFrameContentDocument() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe id='i' src='data:text/html,<p>data</p>' "
                    + "onload='log(this.contentDocument)'></iframe>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The document of a javascript: url iframe has the origin of the parent.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "<p>js</p>"})
    public void javascriptUrlFrameOrigin() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var f = document.getElementById('i');\n"
            + "    log(f.contentWindow.origin === window.origin);\n"
            + "    log(f.contentDocument.body.innerHTML);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<iframe id='i' src=\"javascript:'<p>js</p>'\"></iframe>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void loadFrameVerify(final String sandbox, final String frameBody, final String frameJs)
            throws Exception {
        final String frame = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "  function report(msg) { parent.postMessage(msg, '*'); }\n"
            + "</script>\n"
            + "</head><body>\n"
            + frameBody
            + "<script>\n"
            + frameJs
            + "</script>\n"
            + "</body></html>";
        getMockWebConnection().setResponse(new URL(URL_FIRST, "frame.html"), frame);

        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  window.addEventListener('message', function(e) { log(e.data); });\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<iframe sandbox='" + sandbox + "' src='frame.html'></iframe>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    private void setData(final NameValuePair... headers) throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "data.txt"), "data", 200, "OK",
                MimeType.TEXT_PLAIN, List.of(headers));
    }

    private void setImage() throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("testfiles/tiny-png.img")) {
            final byte[] bytes = IOUtils.toByteArray(is);
            getMockWebConnection().setResponse(new URL(URL_FIRST, "img.png"), bytes, 200, "OK", MimeType.IMAGE_PNG,
                    new ArrayList<>());
        }
    }

    private void setActionPage() throws Exception {
        getMockWebConnection().setResponse(new URL(URL_FIRST, "action.html"), DOCTYPE_HTML
                + "<html><body><script>parent.postMessage('submitted', '*');</script></body></html>");
    }

    /**
     * Waits for the request of the given url (the last request) and checks the Origin header.
     */
    private void assertOriginHeader(final URL url, final String expected) throws Exception {
        final long end = System.currentTimeMillis() + DEFAULT_WAIT_TIME.toMillis();
        while (System.currentTimeMillis() < end
                && !url.toExternalForm().equals(getMockWebConnection().getLastWebRequest().getUrl().toExternalForm())) {
            Thread.sleep(50);
        }
        assertEquals(url.toExternalForm(), getMockWebConnection().getLastWebRequest().getUrl().toExternalForm());
        assertEquals(expected, getMockWebConnection().getLastAdditionalHeaders().get(HttpHeader.ORIGIN));
    }
}
