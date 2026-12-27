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

import java.util.List;

import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.PrimitiveWebServer;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for the path and the query of the request line. The browsers don't change a '%' that is not part of
 * a valid escape sequence, don't remove empty path segments, and encode only some of the special chars.
 *
 * @author Ronald Brill
 * @see <a href="https://url.spec.whatwg.org/#concept-basic-url-parser">URL Standard - basic URL parser</a>
 */
public class RequestLineTest extends WebDriverTestCase {

    private static final String LOG_PATH_FUNCTION
            = "function path(url) { return url.replace(/^.*?:\\/\\/[^\\/]*/, ''); }\n";

    /**
     * A percent sign at the end of the path.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a% HTTP/1.1")
    public void percentPath() throws Exception {
        get("/a%");
    }

    /**
     * A percent sign followed by something else.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a%zz.html HTTP/1.1")
    public void percentPathNoHex() throws Exception {
        get("/a%zz.html");
    }

    /**
     * A percent sign followed by only one digit.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a%2 HTTP/1.1")
    public void percentPathOneHexDigit() throws Exception {
        get("/a%2");
    }

    /**
     * Two percent signs.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /%% HTTP/1.1")
    public void percentPathTwice() throws Exception {
        get("/%%");
    }

    /**
     * A valid escape sequence is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a%41%7e%2F%25 HTTP/1.1")
    public void percentPathValid() throws Exception {
        get("/a%41%7e%2F%25");
    }

    /**
     * A percent sign inside of the query.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a?b%&c=%%x%%&d=%2 HTTP/1.1")
    public void percentQuery() throws Exception {
        get("/a?b%&c=%%x%%&d=%2");
    }

    /**
     * A percent sign inside of the path and the query.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a%?b% HTTP/1.1")
    public void percentPathAndQuery() throws Exception {
        get("/a%?b%");
    }

    /**
     * Empty path segments are not removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a//b///c HTTP/1.1")
    public void doubleSlash() throws Exception {
        get("/a//b///c");
    }

    /**
     * Empty path segments are not removed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET //a HTTP/1.1")
    public void doubleSlashStart() throws Exception {
        get("//a");
    }

    /**
     * The path parameters are not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a;b=1/c HTTP/1.1")
    public void semicolon() throws Exception {
        get("/a;b=1/c");
    }

    /**
     * The dot segments are resolved.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /b/d?e/../f HTTP/1.1")
    public void dotSegments() throws Exception {
        get("/a/../b/./c/../d?e/../f");
    }

    /**
     * There is no path.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /?a% HTTP/1.1")
    public void noPath() throws Exception {
        get("?a%");
    }

    /**
     * The url of a request and of the response.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"GET /x%?b% HTTP/1.1", "/x%?b%"})
    public void xmlHttpRequest() throws Exception {
        script("var xhr = new XMLHttpRequest();\n"
                + "xhr.open('GET', '/x%?b%', false);\n"
                + "xhr.send();\n"
                + "log(path(xhr.responseURL));\n");
    }

    /**
     * The body is sent also.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"POST /x%?b% HTTP/1.1", "/x%?b%"})
    public void xmlHttpRequestPost() throws Exception {
        script("var xhr = new XMLHttpRequest();\n"
                + "xhr.open('POST', '/x%?b%', false);\n"
                + "xhr.send('content');\n"
                + "log(path(xhr.responseURL));\n");
    }

    /**
     * The url of an iframe.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"GET /x%zz?b% HTTP/1.1", "/x%zz?b%"})
    public void iframe() throws Exception {
        script("var f = document.createElement('iframe');\n"
                + "f.onload = function() { log(path(f.contentWindow.location.href)); };\n"
                + "f.src = '/x%zz?b%';\n"
                + "document.body.appendChild(f);\n");
    }

    /**
     * The path of the action is not changed, the values are encoded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"GET /x%?a=1%25 HTTP/1.1", "/x%?a=1%25"})
    public void formGet() throws Exception {
        script("var f = document.createElement('iframe');\n"
                + "f.name = 'f';\n"
                + "document.body.appendChild(f);\n"
                + "f.onload = function() { log(path(f.contentWindow.location.href)); };\n"
                + "document.body.insertAdjacentHTML('beforeend',\n"
                + "    '<form action=\"/x%\" target=\"f\"><input name=\"a\" value=\"1%\"></form>');\n"
                + "document.forms[0].submit();\n");
    }

    /**
     * Brackets inside of the path and the query are not encoded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a[1]?b[]=1&c[x]=2 HTTP/1.1")
    public void brackets() throws Exception {
        get("/a[1]?b[]=1&c[x]=2");
    }

    /**
     * Special chars of the query that are not encoded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a?{b}|^`\\ HTTP/1.1")
    public void queryNotEncoded() throws Exception {
        get("/a?{b}|^`\\");
    }

    /**
     * Special chars of the query that are encoded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a?b%20c%27%3Cd%3E HTTP/1.1")
    public void queryEncoded() throws Exception {
        get("/a?b c'<d>");
    }

    /**
     * Special chars of the path that are encoded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "GET /a%20b%7Bc%7D%5E%60%7C%3Cd%3E HTTP/1.1",
            FF = "GET /a%20b%7Bc%7D%5E%60|%3Cd%3E HTTP/1.1",
            FF_ESR = "GET /a%20b%7Bc%7D%5E%60|%3Cd%3E HTTP/1.1")
    public void pathEncoded() throws Exception {
        get("/a b{c}^`|<d>");
    }

    /**
     * An apostrophe inside of the path is not encoded.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a'b HTTP/1.1")
    public void pathApostrophe() throws Exception {
        get("/a'b");
    }

    /**
     * Already encoded chars are not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("GET /a%5B1%5D?b%5b%5d=%7C HTTP/1.1")
    public void alreadyEncoded() throws Exception {
        get("/a%5B1%5D?b%5b%5d=%7C");
    }

    /**
     * The url of a request and of the response.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"GET /x[1]?a[]=1|2 HTTP/1.1", "/x[1]?a[]=1|2"})
    public void xmlHttpRequestBrackets() throws Exception {
        script("var xhr = new XMLHttpRequest();\n"
                + "xhr.open('GET', '/x[1]?a[]=1|2', false);\n"
                + "xhr.send();\n"
                + "log(path(xhr.responseURL));\n");
    }

    /**
     * The url of an iframe.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"GET /x[1]?a[]=1|2 HTTP/1.1", "/x[1]?a[]=1|2"})
    public void iframeBrackets() throws Exception {
        script("var f = document.createElement('iframe');\n"
                + "f.onload = function() { log(path(f.contentWindow.location.href)); };\n"
                + "f.src = '/x[1]?a[]=1|2';\n"
                + "document.body.appendChild(f);\n");
    }

    /**
     * The url of a redirect.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"GET /start HTTP/1.1", "GET /to%zz?a% HTTP/1.1"})
    public void redirect() throws Exception {
        final String redirect = "HTTP/1.1 302 Found\r\n"
                + "Location: /to%zz?a%\r\n"
                + "Content-Length: 0\r\n"
                + "Connection: close\r\n"
                + "\r\n";

        shutDownAll();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, redirect, response(""))) {
            final WebDriver driver = getWebDriver();
            driver.get("http://localhost:" + server.getPort() + "/start");

            final List<String> requests = server.getRequests();
            assertEquals(getExpectedAlerts()[0], requestLine(requests.get(0)));
            assertEquals(getExpectedAlerts()[1], requestLine(requests.get(1)));
            assertEquals("http://localhost:" + server.getPort() + "/to%zz?a%", driver.getCurrentUrl());
        }
    }

    /**
     * Opens the url and verifies the request line.
     *
     * @param pathAndQuery the path and the query of the url
     * @throws Exception if the test fails
     */
    private void get(final String pathAndQuery) throws Exception {
        shutDownAll();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, response(""), response(""))) {
            getWebDriver().get("http://localhost:" + server.getPort() + pathAndQuery);
            assertEquals(getExpectedAlerts()[0], requestLine(server.getRequests().get(0)));
        }
    }

    /**
     * Opens a page with the given script and verifies the line of the second request and the log.
     *
     * @param script the script to execute
     * @throws Exception if the test fails
     */
    private void script(final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + LOG_PATH_FUNCTION
            + script
            + "</script></body></html>";

        shutDownAll();
        try (PrimitiveWebServer server = new PrimitiveWebServer(null, response(html), response("ok"))) {
            final WebDriver driver = getWebDriver();
            driver.get("http://localhost:" + server.getPort() + "/start.html");
            verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[1]);

            assertEquals(getExpectedAlerts()[0], requestLine(server.getRequests().get(1)));
        }
    }

    private static String requestLine(final String request) {
        return request.substring(0, request.indexOf("\r\n"));
    }

    private static String response(final String content) {
        return "HTTP/1.1 200 OK\r\n"
                + "Content-Length: " + content.length() + "\r\n"
                + "Content-Type: text/html\r\n"
                + "Connection: close\r\n"
                + "\r\n"
                + content;
    }
}
