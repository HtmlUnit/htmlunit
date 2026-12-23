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
package org.htmlunit.libraries;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.Writer;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.io.IOUtils;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

import jakarta.servlet.Servlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Runs the unit tests of version 1.7.3 of the
 * <a href="https://github.com/prototypejs/prototype">Prototype JavaScript framework</a>.
 * <p>
 * Every test runs one of the mocha test suites of Prototype and compares
 * the summary and the names of the failing tests. The error messages of the
 * failing tests are part of the assertion message.
 * The resources are generated from the Prototype sources, see
 * src/test/resources/libraries/prototype/README.
 *
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Ronald Brill
 */
public class Prototype173Test extends WebDriverTestCase {

    // returns the summary and the failing tests, followed by an empty line and the error messages
    private static final String RESULT_SCRIPT =
            "var r = window.mochaResults;\n"
            + "if (!r) { return null; }\n"
            + "var res = [r.tests + ' tests, ' + r.passes + ' passes, '"
                    + " + r.failures + ' failures, ' + r.pending + ' pending'];\n"
            + "var msgs = [];\n"
            + "for (var i = 0; i < r.reports.length; i++) {\n"
            + "  var f = r.reports[i];\n"
            + "  var name = 'FAIL ' + f.titles.concat([f.name]).join(' / ');\n"
            + "  res.push(name);\n"
            + "  msgs.push(name + ': ' + f.message);\n"
            + "}\n"
            + "return res.join('\\n') + '\\n\\n' + msgs.join('\\n');";

    /**
     * Starts the web server.
     * @throws Exception if an error occurs
     */
    @BeforeAll
    public static void startServer() throws Exception {
        final Map<String, Class<? extends Servlet>> servlets = new HashMap<>();
        servlets.put("/inspect", InspectServlet.class);
        servlets.put("/response", ResponseServlet.class);
        startWebServer("src/test/resources/libraries/prototype/1.7.3/", servlets);
    }

    /**
     * Port of the '/inspect' route of the Prototype test server (test/unit/server.rb).
     * Returns the request headers, the method and the body as JSON.
     */
    public static class InspectServlet extends HttpServlet {

        /**
         * {@inheritDoc}
         */
        @Override
        protected void service(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            final String body = IOUtils.toString(request.getInputStream(), UTF_8);

            final StringBuilder json = new StringBuilder("{\"headers\":{");
            final Enumeration<String> headerNames = request.getHeaderNames();
            boolean first = true;
            while (headerNames.hasMoreElements()) {
                final String name = headerNames.nextElement();
                if (!first) {
                    json.append(',');
                }
                first = false;
                json.append(jsonString(name.toLowerCase(Locale.ROOT)))
                    .append(':')
                    .append(jsonString(request.getHeader(name)));
            }
            json.append("},\"method\":").append(jsonString(request.getMethod()))
                .append(",\"body\":").append(jsonString(body))
                .append('}');

            response.setContentType("application/json");
            response.setCharacterEncoding(UTF_8.name());
            try (Writer writer = response.getWriter()) {
                writer.write(json.toString());
            }
        }

        private static String jsonString(final String value) {
            final StringBuilder result = new StringBuilder("\"");
            for (final char c : value.toCharArray()) {
                if (c == '"' || c == '\\') {
                    result.append('\\').append(c);
                }
                else if (c < 0x20) {
                    result.append(String.format("\\u%04x", (int) c));
                }
                else {
                    result.append(c);
                }
            }
            return result.append('"').toString();
        }
    }

    /**
     * Port of the '/response' route of the Prototype test server (test/unit/server.rb).
     * Every request parameter is returned as response header; the parameter 'responseBody'
     * is the content and the parameter 'Content-Type' the content type (default 'application/json').
     */
    public static class ResponseServlet extends HttpServlet {

        /**
         * {@inheritDoc}
         */
        @Override
        protected void service(final HttpServletRequest request, final HttpServletResponse response)
                throws IOException {
            request.setCharacterEncoding(UTF_8.name());

            final Enumeration<String> paramNames = request.getParameterNames();
            while (paramNames.hasMoreElements()) {
                final String name = paramNames.nextElement();
                final String value = request.getParameter(name).replaceAll("[\r\n]", "");
                // like Rack we send the utf-8 bytes
                response.setHeader(name, new String(value.getBytes(UTF_8), ISO_8859_1));
            }

            final String contentType = request.getParameter("Content-Type");
            if (contentType == null) {
                response.setContentType("application/json");
            }
            else {
                response.setContentType(contentType.trim());
            }

            final String body = request.getParameter("responseBody");
            final byte[] bytes = body == null ? new byte[0] : body.getBytes(UTF_8);
            response.setContentLength(bytes.length);
            response.getOutputStream().write(bytes);
        }
    }

    private void test(final String suite) throws Exception {
        final WebDriver driver = getWebDriver();
        if (!(driver instanceof HtmlUnitDriver)) {
            resizeIfNeeded(driver);
        }
        driver.get(URL_FIRST + "test/" + suite + ".html");

        final long runTime = 60 * DEFAULT_WAIT_TIME.toMillis();
        final long endTime = System.currentTimeMillis() + runTime;

        String result = null;
        while (result == null) {
            result = (String) ((JavascriptExecutor) driver).executeScript(RESULT_SCRIPT);
            if (result == null) {
                if (System.currentTimeMillis() > endTime) {
                    result = "Test suite '" + suite + "' runs too long (longer than " + runTime / 1000 + "s)";
                    break;
                }
                Thread.sleep(100);
            }
        }

        // the error messages are too browser specific for the comparison,
        // they are only part of the assertion message
        String messages = "";
        final int pos = result.indexOf("\n\n");
        if (pos > -1) {
            messages = result.substring(pos + 2);
            result = result.substring(0, pos);
        }

        assertEquals(messages, String.join("\n", getExpectedAlerts()), result);
    }

    /**
     * Runs all suites on one page (like the Prototype test runner does by default).
     * The failures are caused by the missing layout engine of HtmlUnit
     * (element sizes, positions and scrolling).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"400 tests, 394 passes, 6 failures, 0 pending",
                       "FAIL DOM / #getStyle",
                       "FAIL Layout / layout on absolutely-positioned elements",
                       "FAIL Layout / layout on elements with display: none and exact width",
                       "FAIL Layout / layout on elements with display: none and width: auto",
                       "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                       "FAIL Layout / document.viewport / #getDimensions (should not affect document properties)"},
            FF = {"400 tests, 395 passes, 5 failures, 0 pending",
                  "FAIL DOM / #getStyle",
                  "FAIL Layout / layout on absolutely-positioned elements",
                  "FAIL Layout / layout on elements with display: none and exact width",
                  "FAIL Layout / layout on elements with display: none and width: auto",
                  "FAIL Layout / dimensions on absolutely-positioned, hidden elements"},
            FF_ESR = {"400 tests, 395 passes, 5 failures, 0 pending",
                      "FAIL DOM / #getStyle",
                      "FAIL Layout / layout on absolutely-positioned elements",
                      "FAIL Layout / layout on elements with display: none and exact width",
                      "FAIL Layout / layout on elements with display: none and width: auto",
                      "FAIL Layout / dimensions on absolutely-positioned, hidden elements"})
    @HtmlUnitNYI(
            CHROME = {"400 tests, 390 passes, 10 failures, 0 pending",
                    "FAIL DOM / #getStyle",
                    "FAIL DOM / #scrollTo",
                    "FAIL Layout / positioning on absolutely-positioned elements",
                    "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                    "FAIL Layout / Element / #getHeight",
                    "FAIL Layout / Element / #getWidth",
                    "FAIL Layout / Element / #getDimensions",
                    "FAIL Layout / Element / #positionedOffset",
                    "FAIL Layout / Element / #viewportOffset",
                    "FAIL Position / .within"},
            EDGE = {"400 tests, 390 passes, 10 failures, 0 pending",
                    "FAIL DOM / #getStyle",
                    "FAIL DOM / #scrollTo",
                    "FAIL Layout / positioning on absolutely-positioned elements",
                    "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                    "FAIL Layout / Element / #getHeight",
                    "FAIL Layout / Element / #getWidth",
                    "FAIL Layout / Element / #getDimensions",
                    "FAIL Layout / Element / #positionedOffset",
                    "FAIL Layout / Element / #viewportOffset",
                    "FAIL Position / .within"},
            FF = {"400 tests, 390 passes, 10 failures, 0 pending",
                    "FAIL DOM / #getStyle",
                    "FAIL DOM / #scrollTo",
                    "FAIL Layout / positioning on absolutely-positioned elements",
                    "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                    "FAIL Layout / Element / #getHeight",
                    "FAIL Layout / Element / #getWidth",
                    "FAIL Layout / Element / #getDimensions",
                    "FAIL Layout / Element / #positionedOffset",
                    "FAIL Layout / Element / #viewportOffset",
                    "FAIL Position / .within"},
            FF_ESR = {"400 tests, 390 passes, 10 failures, 0 pending",
                    "FAIL DOM / #getStyle",
                    "FAIL DOM / #scrollTo",
                    "FAIL Layout / positioning on absolutely-positioned elements",
                    "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                    "FAIL Layout / Element / #getHeight",
                    "FAIL Layout / Element / #getWidth",
                    "FAIL Layout / Element / #getDimensions",
                    "FAIL Layout / Element / #positionedOffset",
                    "FAIL Layout / Element / #viewportOffset",
                    "FAIL Position / .within"})
    public void all() throws Exception {
        test("all");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("19 tests, 19 passes, 0 failures, 0 pending")
    public void ajax() throws Exception {
        test("ajax");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("30 tests, 30 passes, 0 failures, 0 pending")
    public void array() throws Exception {
        test("array");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1 tests, 1 passes, 0 failures, 0 pending")
    public void base() throws Exception {
        test("base");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("9 tests, 9 passes, 0 failures, 0 pending")
    public void clazz() throws Exception {
        test("class");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 tests, 2 passes, 0 failures, 0 pending")
    public void date() throws Exception {
        test("date");
    }

    /**
     * The failures are caused by the missing layout engine of HtmlUnit
     * (element sizes, positions and scrolling).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"83 tests, 82 passes, 1 failures, 0 pending",
             "FAIL DOM / #getStyle"})
    @HtmlUnitNYI(
            CHROME = {"83 tests, 81 passes, 2 failures, 0 pending",
                    "FAIL DOM / #getStyle",
                    "FAIL DOM / #scrollTo"},
            EDGE = {"83 tests, 81 passes, 2 failures, 0 pending",
                    "FAIL DOM / #getStyle",
                    "FAIL DOM / #scrollTo"},
            FF = {"83 tests, 81 passes, 2 failures, 0 pending",
                    "FAIL DOM / #getStyle",
                    "FAIL DOM / #scrollTo"},
            FF_ESR = {"83 tests, 81 passes, 2 failures, 0 pending",
                    "FAIL DOM / #getStyle",
                    "FAIL DOM / #scrollTo"})
    public void dom() throws Exception {
        test("dom");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("4 tests, 4 passes, 0 failures, 0 pending")
    public void elementMixins() throws Exception {
        test("element_mixins");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("38 tests, 38 passes, 0 failures, 0 pending")
    public void enumerable() throws Exception {
        test("enumerable");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("19 tests, 19 passes, 0 failures, 0 pending")
    public void event() throws Exception {
        test("event");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("8 tests, 8 passes, 0 failures, 0 pending")
    public void eventHandler() throws Exception {
        test("event_handler");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("13 tests, 13 passes, 0 failures, 0 pending")
    public void form() throws Exception {
        test("form");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("8 tests, 8 passes, 0 failures, 0 pending")
    public void function() throws Exception {
        test("function");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("18 tests, 18 passes, 0 failures, 0 pending")
    public void hash() throws Exception {
        test("hash");
    }

    /**
     * The failures are caused by the missing layout engine of HtmlUnit
     * (element sizes, positions and scrolling).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"28 tests, 23 passes, 5 failures, 0 pending",
                       "FAIL Layout / layout on absolutely-positioned elements",
                       "FAIL Layout / layout on elements with display: none and exact width",
                       "FAIL Layout / layout on elements with display: none and width: auto",
                       "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                       "FAIL Layout / document.viewport / #getDimensions (should not affect document properties)"},
            FF = {"28 tests, 24 passes, 4 failures, 0 pending",
                  "FAIL Layout / layout on absolutely-positioned elements",
                  "FAIL Layout / layout on elements with display: none and exact width",
                  "FAIL Layout / layout on elements with display: none and width: auto",
                  "FAIL Layout / dimensions on absolutely-positioned, hidden elements"},
            FF_ESR = {"28 tests, 24 passes, 4 failures, 0 pending",
                      "FAIL Layout / layout on absolutely-positioned elements",
                      "FAIL Layout / layout on elements with display: none and exact width",
                      "FAIL Layout / layout on elements with display: none and width: auto",
                      "FAIL Layout / dimensions on absolutely-positioned, hidden elements"})
    @HtmlUnitNYI(
            CHROME = {"28 tests, 21 passes, 7 failures, 0 pending",
                    "FAIL Layout / positioning on absolutely-positioned elements",
                    "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                    "FAIL Layout / Element / #getHeight",
                    "FAIL Layout / Element / #getWidth",
                    "FAIL Layout / Element / #getDimensions",
                    "FAIL Layout / Element / #positionedOffset",
                    "FAIL Layout / Element / #viewportOffset"},
            EDGE = {"28 tests, 21 passes, 7 failures, 0 pending",
                    "FAIL Layout / positioning on absolutely-positioned elements",
                    "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                    "FAIL Layout / Element / #getHeight",
                    "FAIL Layout / Element / #getWidth",
                    "FAIL Layout / Element / #getDimensions",
                    "FAIL Layout / Element / #positionedOffset",
                    "FAIL Layout / Element / #viewportOffset"},
            FF = {"28 tests, 21 passes, 7 failures, 0 pending",
                    "FAIL Layout / positioning on absolutely-positioned elements",
                    "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                    "FAIL Layout / Element / #getHeight",
                    "FAIL Layout / Element / #getWidth",
                    "FAIL Layout / Element / #getDimensions",
                    "FAIL Layout / Element / #positionedOffset",
                    "FAIL Layout / Element / #viewportOffset"},
            FF_ESR = {"28 tests, 21 passes, 7 failures, 0 pending",
                    "FAIL Layout / positioning on absolutely-positioned elements",
                    "FAIL Layout / dimensions on absolutely-positioned, hidden elements",
                    "FAIL Layout / Element / #getHeight",
                    "FAIL Layout / Element / #getWidth",
                    "FAIL Layout / Element / #getDimensions",
                    "FAIL Layout / Element / #positionedOffset",
                    "FAIL Layout / Element / #viewportOffset"})
    public void layout() throws Exception {
        test("layout");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("4 tests, 4 passes, 0 failures, 0 pending")
    public void number() throws Exception {
        test("number");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("16 tests, 16 passes, 0 failures, 0 pending")
    public void object() throws Exception {
        test("object");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 tests, 2 passes, 0 failures, 0 pending")
    public void periodicalExecuter() throws Exception {
        test("periodical_executer");
    }

    /**
     * The failures are caused by the missing layout engine of HtmlUnit
     * (element sizes, positions and scrolling).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2 tests, 2 passes, 0 failures, 0 pending")
    @HtmlUnitNYI(
            CHROME = {"2 tests, 1 passes, 1 failures, 0 pending",
                    "FAIL Position / .within"},
            EDGE = {"2 tests, 1 passes, 1 failures, 0 pending",
                    "FAIL Position / .within"},
            FF = {"2 tests, 1 passes, 1 failures, 0 pending",
                    "FAIL Position / .within"},
            FF_ESR = {"2 tests, 1 passes, 1 failures, 0 pending",
                    "FAIL Position / .within"})
    public void position() throws Exception {
        test("position");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1 tests, 1 passes, 0 failures, 0 pending")
    public void prototype() throws Exception {
        test("prototype");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("6 tests, 6 passes, 0 failures, 0 pending")
    public void range() throws Exception {
        test("range");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1 tests, 1 passes, 0 failures, 0 pending")
    public void regexp() throws Exception {
        test("regexp");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("41 tests, 41 passes, 0 failures, 0 pending")
    public void selector() throws Exception {
        test("selector");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("6 tests, 6 passes, 0 failures, 0 pending")
    public void selectorEngine() throws Exception {
        test("selector_engine");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("41 tests, 41 passes, 0 failures, 0 pending")
    public void string() throws Exception {
        test("string");
    }
}
