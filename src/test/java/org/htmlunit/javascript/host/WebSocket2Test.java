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

import static org.htmlunit.util.PrimitiveWebSocketServer.bytes;
import static org.htmlunit.util.PrimitiveWebSocketServer.concat;
import static org.htmlunit.util.PrimitiveWebSocketServer.frame;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.Arrays;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.PrimitiveWebSocketServer;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link WebSocket}, the handshake and the messages on protocol level.
 *
 * @author Ronald Brill
 */
public class WebSocket2Test extends WebDriverTestCase {

    /** "Hello" compressed, see RFC 7692 section 7.2.3. */
    private static final byte[] HELLO = bytes(0xc1, 0x07, 0xf2, 0x48, 0xcd, 0xc9, 0xc9, 0x07, 0x00);

    /** Closes with status 1000. */
    private static final byte[] CLOSE = frame(0x88, bytes(0x03, 0xe8));

    /**
     * Loads a page using the server, the alerts are the events.
     */
    private WebDriver test(final PrimitiveWebSocketServer server, final String onopen) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "  function text(data) {\n"
                + "    return data.length > 100 ? data.length : data;\n"
                + "  }\n"
                + "  function test() {\n"
                + "    var ws = new WebSocket('ws://localhost:" + server.getPort() + "/path?a=b');\n"
                + "    ws.binaryType = 'arraybuffer';\n"
                + "    ws.onopen = function() { log('open'); " + onopen + " };\n"
                + "    ws.onmessage = function(e) {\n"
                + "      log(typeof e.data == 'string' ? 'text:' + text(e.data)\n"
                + "                                    : 'binary:' + new Uint8Array(e.data));\n"
                + "    };\n"
                + "    ws.onerror = function() { log('error'); };\n"
                + "    ws.onclose = function(e) { log('close:' + e.code + ':' + e.reason + ':' + e.wasClean); };\n"
                + "  }\n"
                + "</script></head><body onload='test()'></body></html>";
        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
        return driver;
    }

    /**
     * Connects to a server that sends the data together with the response.
     *
     * @param data the data
     * @throws Exception if the test fails
     */
    private void test(final byte[]... data) throws Exception {
        test("", data);
    }

    /**
     * Connects to a server that sends the headers and the data together with the response.
     *
     * @param headers the additional headers, every line has to end with CRLF
     * @param data the data
     * @throws Exception if the test fails
     */
    private void test(final String headers, final byte[]... data) throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(headers, concat(data))) {
            test(server, "");
        }
    }

    /**
     * Connects to a server that sends the data as soon as the connection is open. If the data is invalid and part
     * of the response, it depends on the timing whether Firefox fires the open event.
     * The last one of the alerts is the start of the frames received by the server.
     *
     * @param data the data sent by the server
     * @throws Exception if the test fails
     */
    private void testFrames(final byte[]... data) throws Exception {
        final String[] expected = getExpectedAlerts();
        final String expectedFrames = expected[expected.length - 1];
        setExpectedAlerts(Arrays.copyOf(expected, expected.length - 1));

        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(
                new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")),
                "101 Switching Protocols", "", concat(data), false, true)) {
            test(server, "ws.send('start');");

            final String frames = server.waitForFrames(1);
            if (expectedFrames.isEmpty()) {
                assertEquals("", frames);
            }
            else {
                // the reason is different
                assertTrue("'" + frames + "' does not start with '" + expectedFrames + "'",
                        frames.startsWith(expectedFrames));
            }
        }
    }

    /**
     * Connects to a server that sends a response and closes the connection.
     *
     * @param status the status code and the message
     * @param headers the additional headers, every line has to end with CRLF
     * @throws Exception if the test fails
     */
    private void testStatus(final String status, final String headers) throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(
                new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")), status, headers, new byte[0], true)) {
            test(server, "");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"GET /path?a=b HTTP/1.1", "Host", "Connection: Upgrade", "Pragma: no-cache",
                       "Cache-Control: no-cache", "User-Agent", "Upgrade: websocket", "Origin",
                       "Sec-WebSocket-Version: 13", "Accept-Encoding: gzip, deflate, br, zstd",
                       "Accept-Language: en-US,en;q=0.9", "Sec-WebSocket-Key",
                       "Sec-WebSocket-Extensions: permessage-deflate; client_max_window_bits"},
            FF = {"GET /path?a=b HTTP/1.1", "Host", "User-Agent", "Accept: */*", "Accept-Language: en-US,en;q=0.9",
                  "Accept-Encoding: gzip, deflate, br, zstd", "Sec-WebSocket-Version: 13", "Origin",
                  "Sec-WebSocket-Extensions: permessage-deflate", "Sec-WebSocket-Key", "Connection: Upgrade",
                  "Sec-Fetch-Dest: empty", "Sec-Fetch-Mode: websocket", "Sec-Fetch-Site: same-site",
                  "Pragma: no-cache", "Cache-Control: no-cache", "Upgrade: websocket"},
            FF_ESR = {"GET /path?a=b HTTP/1.1", "Host", "User-Agent", "Accept: */*", "Accept-Language: en-US,en;q=0.9",
                      "Accept-Encoding: gzip, deflate, br, zstd", "Sec-WebSocket-Version: 13", "Origin",
                      "Sec-WebSocket-Extensions: permessage-deflate", "Sec-WebSocket-Key", "Connection: Upgrade",
                      "Sec-Fetch-Dest: empty", "Sec-Fetch-Mode: websocket", "Sec-Fetch-Site: same-site",
                      "Pragma: no-cache", "Cache-Control: no-cache", "Upgrade: websocket"})
    @HtmlUnitNYI(
            CHROME = {"GET /path?a=b HTTP/1.1", "Host", "Connection: Upgrade", "Pragma: no-cache",
                      "Cache-Control: no-cache", "User-Agent", "Upgrade: websocket", "Origin",
                      "Sec-WebSocket-Version: 13", "Accept-Encoding: gzip, deflate, br",
                      "Accept-Language: en-US,en;q=0.9", "Sec-WebSocket-Key",
                      "Sec-WebSocket-Extensions: permessage-deflate; client_max_window_bits"},
            EDGE = {"GET /path?a=b HTTP/1.1", "Host", "Connection: Upgrade", "Pragma: no-cache",
                    "Cache-Control: no-cache", "User-Agent", "Upgrade: websocket", "Origin",
                    "Sec-WebSocket-Version: 13", "Accept-Encoding: gzip, deflate, br",
                    "Accept-Language: en-US,en;q=0.9", "Sec-WebSocket-Key",
                    "Sec-WebSocket-Extensions: permessage-deflate; client_max_window_bits"},
            FF = {"GET /path?a=b HTTP/1.1", "Host", "Connection: Upgrade", "Pragma: no-cache",
                  "Cache-Control: no-cache", "User-Agent", "Upgrade: websocket", "Origin",
                  "Sec-WebSocket-Version: 13", "Accept-Encoding: gzip, deflate, br",
                  "Accept-Language: en-US,en;q=0.9", "Sec-WebSocket-Key",
                  "Sec-WebSocket-Extensions: permessage-deflate"},
            FF_ESR = {"GET /path?a=b HTTP/1.1", "Host", "Connection: Upgrade", "Pragma: no-cache",
                      "Cache-Control: no-cache", "User-Agent", "Upgrade: websocket", "Origin",
                      "Sec-WebSocket-Version: 13", "Accept-Encoding: gzip, deflate, br",
                      "Accept-Language: en-US,en;q=0.9", "Sec-WebSocket-Key",
                      "Sec-WebSocket-Extensions: permessage-deflate"})
    public void handshakeRequest() throws Exception {
        final String[] expected = getExpectedAlerts();

        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer("", CLOSE)) {
            setExpectedAlerts("open", "close:1000::true");
            final WebDriver driver = test(server, "");

            final String request = server.getRequests().get(0);
            assertTrue(request, request.contains("\r\nHost: localhost:" + server.getPort() + "\r\n"));
            assertTrue(request, request.contains("\r\nOrigin: http://localhost:" + PORT + "\r\n"));
            assertTrue(request, request.contains("\r\nUser-Agent: "
                    + executeJs(driver, "return navigator.userAgent") + "\r\n"));

            final StringBuilder actual = new StringBuilder();
            for (final String line : request.trim().split("\r\n")) {
                actual.append(line.replaceFirst("^(Host|User-Agent|Origin|Sec-WebSocket-Key): .*", "$1")).append('\n');
            }
            assertEquals(String.join("\n", expected) + "\n", actual.toString());
        }
    }

    /**
     * Executes the script.
     *
     * @param driver the driver
     * @param script the script
     * @return the result
     */
    private static Object executeJs(final WebDriver driver, final String script) {
        return ((JavascriptExecutor) driver).executeScript(script);
    }

    /**
     * The server sends the messages together with the response to the handshake.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "text:first", "binary:1,2,255", "text:", "binary:", "close:1000::true"})
    public void messagesSentWithHandshakeResponse() throws Exception {
        test(frame(0x81, "first"), frame(0x82, bytes(1, 2, 255)), frame(0x81), frame(0x82), CLOSE);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "text:200", "text:70000", "close:1000::true"})
    public void frameLengths() throws Exception {
        test(frame(0x81, "x".repeat(200)), frame(0x81, "x".repeat(70_000)), CLOSE);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "text:Hell\u00f6 World", "close:1000::true"})
    public void fragments() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer("", concat(
                // the special char is part of two fragments
                frame(0x01, bytes('H', 'e', 'l', 'l', 0xc3)),
                frame(0x89, "data"),
                frame(0x00, bytes(0xb6)),
                frame(0x8a, "ignored"),
                frame(0x80, " World"),
                CLOSE))) {
            test(server, "");
            assertEquals("pong:data close:1000:", server.waitForFrames(2));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "close:1000::true"})
    public void emptyMessagesSent() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer("", new byte[0])) {
            test(server, "ws.send(''); ws.send(new ArrayBuffer(0)); ws.send('x'); ws.close(1000);");
            assertEquals("text: binary: text:x close:1000:", server.waitForFrames(4));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "[permessage-deflate]", "text:Hello", "text:Hello", "text:plain", "close:1000::true"})
    public void compressed() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(
                "Sec-WebSocket-Extensions: permessage-deflate\r\n",
                // the second one refers to the first one
                concat(HELLO, bytes(0xc1, 0x05, 0xf2, 0x00, 0x11, 0x00, 0x00), frame(0x81, "plain"), CLOSE))) {
            test(server, "log('[' + ws.extensions + ']');");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "[permessage-deflate; server_no_context_takeover;client_max_window_bits=10]",
                       "text:Hello", "text:Hello", "text:Hello", "close:1000::true"},
            FF = {"open", "[permessage-deflate]", "text:Hello", "text:Hello", "text:Hello", "close:1000::true"},
            FF_ESR = {"open", "[permessage-deflate]", "text:Hello", "text:Hello", "text:Hello", "close:1000::true"})
    public void compressedParameters() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(
                "Sec-WebSocket-Extensions: permessage-deflate; "
                    + "server_no_context_takeover;client_max_window_bits=10\r\n",
                concat(HELLO, HELLO,
                        // fragments
                        bytes(0x41, 0x03, 0xf2, 0x48, 0xcd), bytes(0x80, 0x04, 0xc9, 0xc9, 0x07, 0x00), CLOSE))) {
            test(server, "log('[' + ws.extensions + ']');");
        }
    }

    /**
     * The last block of the message is marked as final.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "text:Hello", "text:Hello", "close:1000::true"})
    public void compressedFinalBlock() throws Exception {
        test("Sec-WebSocket-Extensions: permessage-deflate\r\n",
                bytes(0xc1, 0x08, 0xf3, 0x48, 0xcd, 0xc9, 0xc9, 0x07, 0x00, 0x00), HELLO, CLOSE);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"error", "close:1006::false"})
    public void unknownExtension() throws Exception {
        test("Sec-WebSocket-Extensions: foo\r\n", CLOSE);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"error", "close:1006::false"})
    public void unknownExtensionParameter() throws Exception {
        test("Sec-WebSocket-Extensions: permessage-deflate; foo\r\n", CLOSE);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "ws=1", "close:1000::true"})
    public void cookies() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(
                "Set-Cookie: ws=1\r\nSet-Cookie: ho=2; HttpOnly\r\n", CLOSE)) {
            final WebDriver driver = test(server, "log(document.cookie);");

            driver.navigate().refresh();
            verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
            assertEquals(2, server.getRequests().size());
            assertFalse(server.getRequests().get(0), server.getRequests().get(0).contains("Cookie: "));
            assertTrue(server.getRequests().get(1), server.getRequests().get(1).contains("\r\nCookie: ws=1; ho=2\r\n"));
        }
    }

    /**
     * The name of the host is converted to punycode.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"ws://xn--mller-kva.invalid/path", "ws://xn--mller-kva.invalid/path"})
    public void internationalizedHost() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "  function test() {\n"
                + "    log(new WebSocket('ws://m\\u00fcller.invalid/path').url);\n"
                + "    log(new WebSocket('ws://xn--mller-kva.invalid/path').url);\n"
                + "  }\n"
                + "</script></head><body onload='test()'></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"error", "close:1006::false"})
    public void statusOk() throws Exception {
        testStatus("200 OK", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"error", "close:1006::false"})
    public void statusForbidden() throws Exception {
        testStatus("403 Forbidden", "");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"error", "close:1006::false"})
    public void statusRedirect() throws Exception {
        testStatus("302 Found", "Location: /\r\n");
    }

    /**
     * The connection is closed without the closing handshake.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "text:first", "close:1006::false"})
    public void connectionLost() throws Exception {
        try (PrimitiveWebSocketServer server = new PrimitiveWebSocketServer(
                new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")),
                "101 Switching Protocols", "", concat(frame(0x81, "first"), bytes(0x81, 5, 'a')), true, true)) {
            test(server, "ws.send('start');");
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "text:a", "close:1000::true", "close:1000:"},
            FF_ESR = {"open", "text:a", "close:1000::true", "close:1000:"})
    public void maskedFrame() throws Exception {
        testFrames(bytes(0x81, 0x81, 1, 2, 3, 4, 'a' ^ 1), CLOSE);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "error", "close:1006::false", ""},
            FF_ESR = {"open", "error", "close:1006::false", ""})
    @HtmlUnitNYI(FF = {"open", "error", "close:1006::false", "close:1002:"},
            FF_ESR = {"open", "error", "close:1006::false", "close:1002:"})
    public void reservedBit() throws Exception {
        testFrames(frame(0xc1, "a"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "error", "close:1006::false", ""},
            FF_ESR = {"open", "error", "close:1006::false", ""})
    @HtmlUnitNYI(FF = {"open", "error", "close:1006::false", "close:1002:"},
            FF_ESR = {"open", "error", "close:1006::false", "close:1002:"})
    public void unknownOpcode() throws Exception {
        testFrames(frame(0x83, "a"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "error", "close:1006::false", ""},
            FF_ESR = {"open", "error", "close:1006::false", ""})
    @HtmlUnitNYI(FF = {"open", "error", "close:1006::false", "close:1002:"},
            FF_ESR = {"open", "error", "close:1006::false", "close:1002:"})
    public void unexpectedContinuation() throws Exception {
        testFrames(frame(0x80, "a"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "error", "close:1006::false", ""},
            FF_ESR = {"open", "error", "close:1006::false", ""})
    @HtmlUnitNYI(FF = {"open", "error", "close:1006::false", "close:1002:"},
            FF_ESR = {"open", "error", "close:1006::false", "close:1002:"})
    public void messageNotComplete() throws Exception {
        testFrames(frame(0x01, "a"), frame(0x81, "b"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "error", "close:1006::false", ""},
            FF_ESR = {"open", "error", "close:1006::false", ""})
    @HtmlUnitNYI(FF = {"open", "error", "close:1006::false", "close:1002:"},
            FF_ESR = {"open", "error", "close:1006::false", "close:1002:"})
    public void fragmentedPing() throws Exception {
        testFrames(frame(0x09, "a"));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "error", "close:1006::false", ""},
            FF_ESR = {"open", "error", "close:1006::false", ""})
    @HtmlUnitNYI(CHROME = {"open", "error", "close:1006::false", "close:1007:"},
            EDGE = {"open", "error", "close:1006::false", "close:1007:"},
            FF = {"open", "error", "close:1006::false", "close:1007:"},
            FF_ESR = {"open", "error", "close:1006::false", "close:1007:"})
    public void invalidUtf8() throws Exception {
        testFrames(frame(0x81, bytes('a', 0xff)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "close:1005::true", "close:"})
    public void closeWithoutStatusCode() throws Exception {
        testFrames(frame(0x88));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "close:1013:try again:true", "close:1013:"})
    public void closeTryAgainLater() throws Exception {
        testFrames(frame(0x88, concat(bytes(0x03, 0xf5), "try again".getBytes())));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "close:1005::true", "close:"},
            FF_ESR = {"open", "close:1005::true", "close:"})
    public void closeInvalidLength() throws Exception {
        testFrames(frame(0x88, bytes(3)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "close:1005::true", "close:"},
            FF_ESR = {"open", "close:1005::true", "close:"})
    public void closeReservedStatusCode() throws Exception {
        testFrames(frame(0x88, bytes(0x03, 0xed)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "close:1006::true", "close:"},
            FF_ESR = {"open", "close:1006::true", "close:"})
    @HtmlUnitNYI(FF = {"open", "close:1006::false", "close:"},
            FF_ESR = {"open", "close:1006::false", "close:"})
    public void closeStatusCode1006() throws Exception {
        testFrames(frame(0x88, bytes(0x03, 0xee)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"open", "error", "close:1006::false", "close:1002:"},
            FF = {"open", "close:1015::true", "close:"},
            FF_ESR = {"open", "close:1015::true", "close:"})
    @HtmlUnitNYI(FF = {"open", "close:1015::false", "close:"},
            FF_ESR = {"open", "close:1015::false", "close:"})
    public void closeStatusCode1015() throws Exception {
        testFrames(frame(0x88, bytes(0x03, 0xf7)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "close:999::true", "close:999:"})
    public void closeStatusCode999() throws Exception {
        testFrames(frame(0x88, bytes(0x03, 0xe7)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "close:1004::true", "close:1004:"})
    public void closeStatusCode1004() throws Exception {
        testFrames(frame(0x88, bytes(0x03, 0xec)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "close:2999::true", "close:2999:"})
    public void closeStatusCode2999() throws Exception {
        testFrames(frame(0x88, bytes(0x0b, 0xb7)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "close:5000::true", "close:5000:"})
    public void closeStatusCode5000() throws Exception {
        testFrames(frame(0x88, bytes(0x13, 0x88)));
    }
}
