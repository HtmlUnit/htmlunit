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

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.htmlunit.http.Cookie;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.NameValuePair;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link WebClient} using WebDriverTestCase.
 *
 * @author Marc Guillemot
 * @author Frank Danek
 * @author Ronald Brill
 * @author Vidya m
 */
public class WebClient6Test extends WebDriverTestCase {

    private static final int[] REDIRECT_STATUS_CODES = {301, 302, 303, 307, 308};
    private static final String AUTHORIZATION = "Bearer secret";

    private int uniqueId_;

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirect301() throws Exception {
        redirectGet(301, HttpMethod.GET, "/page2.html");
        redirectPost(301, HttpMethod.GET, "/page2.html", false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirectAbsolute301() throws Exception {
        redirectGet(301, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm());
        redirectPost(301, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm(), false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo"})
    public void redirect301WithQuery() throws Exception {
        redirectGet(301, HttpMethod.GET, "/page2.html?test=foo");
        redirectPost(301, HttpMethod.GET, "/page2.html?test=foo", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html#hash"})
    public void redirect301WithHash() throws Exception {
        redirectGet(301, HttpMethod.GET, "/page2.html#hash");
        redirectPost(301, HttpMethod.GET, "/page2.html#hash", false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo#hash"})
    public void redirect301WithQueryAndHash() throws Exception {
        redirectGet(301, HttpMethod.GET, "/page2.html?test=foo#hash");
        redirectPost(301, HttpMethod.GET, "/page2.html?test=foo#hash", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?ignorefrom=pwr&", "3",
        "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;ignoresearch_submit=Get%20Resumes&#x26;mne=4"})
    @HtmlUnitNYI(CHROME = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                           "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                                   + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            EDGE = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                    "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                            + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            FF = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                  "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                          + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            FF_ESR = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                      "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                              + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"})
    public void redirect301WithQueryAndHashSpecialChars() throws Exception {
        redirectGet(301, HttpMethod.GET,
                "/page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;ignoresearch_submit=Get%20Resumes&#x26;mne=4");
        redirectPost(301, HttpMethod.GET,
                "/page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;ignoresearch_submit=Get%20Resumes&#x26;mne=4",
                true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo#hash"})
    public void redirectAbsolute301WithQueryAndHash() throws Exception {
        redirectGet(301, HttpMethod.GET, new URL(URL_FIRST,
                "/page2.html?test=foo#hash").toExternalForm());
        redirectPost(301, HttpMethod.GET, new URL(URL_FIRST,
                "/page2.html?test=foo#hash").toExternalForm(), true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?ignorefrom=pwr&", "3",
             "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;"
                     + "ignoresearch_submit=Get%20Resumes&#x26;mne=4"})
    @HtmlUnitNYI(CHROME = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                           "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                           + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            EDGE = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                    "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                    + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            FF = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                  "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                          + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            FF_ESR = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                      "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                      + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"})
    public void redirectAbsolute301WithQueryAndHashSpecialChars() throws Exception {
        redirectGet(301, HttpMethod.GET, new URL(URL_FIRST,
            "/page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;ignoresearch_submit=Get%20Resumes&#x26;mne=4")
                .toExternalForm());
        redirectPost(301, HttpMethod.GET, new URL(URL_FIRST,
            "/page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;ignoresearch_submit=Get%20Resumes&#x26;mne=4")
                    .toExternalForm(), true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirect302() throws Exception {
        redirectGet(302, HttpMethod.GET, "/page2.html");
        redirectPost(302, HttpMethod.GET, "/page2.html", false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirectAbsolute302() throws Exception {
        redirectGet(302, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm());
        redirectPost(302, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm(), false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo"})
    public void redirect302WithQuery() throws Exception {
        redirectGet(302, HttpMethod.GET, "/page2.html?test=foo");
        redirectPost(302, HttpMethod.GET, "/page2.html?test=foo", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html#hash"})
    public void redirect302WithHash() throws Exception {
        redirectGet(302, HttpMethod.GET, "/page2.html#hash");
        redirectPost(302, HttpMethod.GET, "/page2.html#hash", false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo#hash"})
    public void redirect302WithQueryAndHash() throws Exception {
        redirectGet(302, HttpMethod.GET, "/page2.html?test=foo#hash");
        redirectPost(302, HttpMethod.GET, "/page2.html?test=foo#hash", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirect303() throws Exception {
        redirectGet(303, HttpMethod.GET, "/page2.html");
        redirectPost(303, HttpMethod.GET, "/page2.html", false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirectAbsolute303() throws Exception {
        redirectGet(303, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm());
        redirectPost(303, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm(), false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo"})
    public void redirect303WithQuery() throws Exception {
        redirectGet(303, HttpMethod.GET, "/page2.html?test=foo");
        redirectPost(303, HttpMethod.GET, "/page2.html?test=foo", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html#hash"})
    public void redirect303WithHash() throws Exception {
        redirectGet(303, HttpMethod.GET, "/page2.html#hash");
        redirectPost(303, HttpMethod.GET, "/page2.html#hash", false);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo#hash"})
    public void redirect303WithQueryAndHash() throws Exception {
        redirectGet(303, HttpMethod.GET, "/page2.html?test=foo#hash");
        redirectPost(303, HttpMethod.GET, "/page2.html?test=foo#hash", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirect307() throws Exception {
        redirectGet(307, HttpMethod.GET, "/page2.html");
        redirectPost(307, HttpMethod.POST, "/page2.html", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo"})
    public void redirect307WithQuery() throws Exception {
        redirectGet(307, HttpMethod.GET, "/page2.html?test=foo");
        redirectPost(307, HttpMethod.POST, "/page2.html?test=foo", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirectAbsolute307() throws Exception {
        redirectGet(307, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm());
        redirectPost(307, HttpMethod.POST, new URL(URL_FIRST, "/page2.html").toExternalForm(), true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html#hash"})
    public void redirect307WithHash() throws Exception {
        redirectGet(307, HttpMethod.GET, "/page2.html#hash");
        redirectPost(307, HttpMethod.POST, "/page2.html#hash", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo#hash"})
    public void redirect307WithQueryAndHash() throws Exception {
        redirectGet(307, HttpMethod.GET, "/page2.html?test=foo#hash");
        redirectPost(307, HttpMethod.POST, "/page2.html?test=foo#hash", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirect308() throws Exception {
        redirectGet(308, HttpMethod.GET, "/page2.html");
        redirectPost(308, HttpMethod.POST, "/page2.html", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo"})
    public void redirect308WithQuery() throws Exception {
        redirectGet(308, HttpMethod.GET, "/page2.html?test=foo");
        redirectPost(308, HttpMethod.POST, "/page2.html?test=foo", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html"})
    public void redirectAbsolute308() throws Exception {
        redirectGet(308, HttpMethod.GET, new URL(URL_FIRST, "/page2.html").toExternalForm());
        redirectPost(308, HttpMethod.POST, new URL(URL_FIRST, "/page2.html").toExternalForm(), true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html", "3", "§§URL§§page2.html#hash"})
    public void redirect308WithHash() throws Exception {
        redirectGet(308, HttpMethod.GET, "/page2.html#hash");
        redirectPost(308, HttpMethod.POST, "/page2.html#hash", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?test=foo", "3", "§§URL§§page2.html?test=foo#hash"})
    public void redirect308WithQueryAndHash() throws Exception {
        redirectGet(308, HttpMethod.GET, "/page2.html?test=foo#hash");
        redirectPost(308, HttpMethod.POST, "/page2.html?test=foo#hash", true);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"§§URL§§page2.html?ignorefrom=pwr&", "3",
        "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;ignoresearch_submit=Get%20Resumes&#x26;mne=4"})
    @HtmlUnitNYI(CHROME = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                           "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                                   + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            EDGE = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                    "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                            + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            FF = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                  "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                          + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"},
            FF_ESR = {"§§URL§§page2.html?ignorefrom=pwr&", "3",
                      "§§URL§§page2.html?ignorefrom=pwr&#x26;ignorenai=1&"
                              + "%23x26;ignoresearch_submit=Get%20Resumes&%23x26;mne=4"})
    public void redirect302WithQueryAndHashSpecialChars() throws Exception {
        redirectGet(302, HttpMethod.GET,
                "/page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;ignoresearch_submit=Get%20Resumes&#x26;mne=4");
        redirectPost(302, HttpMethod.GET,
                "/page2.html?ignorefrom=pwr&#x26;ignorenai=1&#x26;ignoresearch_submit=Get%20Resumes&#x26;mne=4",
                true);
    }

    private void redirectGet(final int code, final HttpMethod httpMethod, final String redirectUrl) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><a href='redirect.html'>redirect</a></body></html>";
        final MockWebConnection webConn = getMockWebConnection();
        final int reqCount = webConn.getRequestCount();

        final URL url = new URL(URL_FIRST, "page2.html");
        webConn.setResponse(url, html);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", redirectUrl));
        webConn.setDefaultResponse("", code, "Found", null, headers);

        expandExpectedAlertsVariables(URL_FIRST);
        final WebDriver driver = loadPage2(html);
        driver.findElement(By.tagName("a")).click();
        sleepRealBrowser(400);

        assertEquals(getExpectedAlerts()[0], webConn.getLastWebRequest().getUrl().toString());
        assertEquals(reqCount + Integer.parseInt(getExpectedAlerts()[1]), webConn.getRequestCount());
        assertEquals(httpMethod, webConn.getLastWebRequest().getHttpMethod());
        assertEquals(getExpectedAlerts()[2], driver.getCurrentUrl());
    }

    private void redirectPost(final int code, final HttpMethod httpMethod,
            final String redirectUrl, final boolean resendParams) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><body><form action='redirect.html' method='POST'>\n"
                + "  <input type='hidden' name='param1' value='paramValue'>\n"
                + "  <input type='submit' id='postBtn' value='Submit'>\n"
                + "</form></body></html>";
        final MockWebConnection webConn = getMockWebConnection();
        final int reqCount = webConn.getRequestCount();

        final URL url = new URL(URL_FIRST, "page2.html");
        webConn.setResponse(url, html);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", redirectUrl));
        webConn.setDefaultResponse("", code, "Found", null, headers);

        expandExpectedAlertsVariables(URL_FIRST);
        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("postBtn")).click();
        sleepRealBrowser(400);

        assertEquals(reqCount + Integer.parseInt(getExpectedAlerts()[1]), webConn.getRequestCount());
        assertEquals(httpMethod, webConn.getLastWebRequest().getHttpMethod());

        if (resendParams) {
            assertTrue(!webConn.getLastWebRequest().getRequestParameters().isEmpty());

            final NameValuePair param = webConn.getLastWebRequest().getRequestParameters().get(0);
            if ("param1".equals(param.getName())) {
                assertEquals("paramValue", param.getValue());
            }
            else if ("test".equals(param.getName())) {
                assertEquals("foo", param.getValue());
            }
            else if (!param.getName().startsWith("ignore")) {
                Assertions.fail("unexpected param '" + param.getName() + "'");
            }
        }
        else {
            assertEquals(0, webConn.getLastWebRequest().getRequestParameters().size());
        }

        assertEquals(getExpectedAlerts()[0], webConn.getLastWebRequest().getUrl().toString());
        assertEquals(getExpectedAlerts()[2], driver.getCurrentUrl());
    }

    /**
     * Regression test for bug 2822048: a 302 redirect without Location header.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirect302WithoutLocation() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body><a href='page2'>to redirect</a></body></html>";
        getMockWebConnection().setDefaultResponse("", 302, "Found", null);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.tagName("a")).click();
        assertEquals(URL_FIRST + "page2", driver.getCurrentUrl());
    }

    /**
     * Regression test for bug 3017719: a 302 redirect should change the page url.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirect302ChangePageUrl() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body><a href='redirect.html'>redirect</a></body></html>";

        final URL url = new URL(URL_FIRST, "page2.html");
        getMockWebConnection().setResponse(url, html);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", "/page2.html"));
        getMockWebConnection().setDefaultResponse("", 302, "Found", null, headers);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.tagName("a")).click();
        assertEquals(url.toString(), driver.getCurrentUrl());
    }

    /**
     * Regression test for bug 3035155.
     * Bug was fixes in HttpClient 4.1.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirect302UrlsInQuery() throws Exception {
        final String html = DOCTYPE_HTML + "<html><body><a href='redirect.html'>redirect</a></body></html>";

        final URL url = new URL(URL_FIRST, "page2.html");
        getMockWebConnection().setResponse(url, html);

        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", "/page2.html?param=http%3A//somwhere.org"));
        getMockWebConnection().setDefaultResponse("", 302, "Found", null, headers);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.tagName("a")).click();
        assertEquals(url + "?param=http%3A//somwhere.org", driver.getCurrentUrl());
    }

    /**
     * Verifies that the "Authorization" header of the original {@link WebRequest} is only
     * sent to the redirect location if the redirect does not leave the origin.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectAuthorizationHeaderDroppedForCrossOrigin() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            redirectAuthorizationHeader(conn, statusCode, "Authorization", URL_SECOND, AUTHORIZATION);
            redirectAuthorizationHeader(conn, statusCode, "Authorization", URL_THIRD, null);
        }
    }

    /**
     * Header names are case-insensitive; the "Authorization" header has to be dropped
     * for cross-origin redirects regardless of the spelling used by the caller.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectAuthorizationHeaderLowercaseDroppedForCrossOrigin() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            redirectAuthorizationHeader(conn, statusCode, "authorization", URL_SECOND, AUTHORIZATION);
            redirectAuthorizationHeader(conn, statusCode, "authorization", URL_THIRD, null);
        }
    }

    private void redirectAuthorizationHeader(final MockWebConnection conn, final int statusCode,
            final String headerName, final URL targetBase, final String expectedAuthorization) throws Exception {
        final String id = nextId();
        final URL start = new URL(URL_FIRST, "redirect_" + statusCode + "_" + id);
        final URL target = new URL(targetBase, "target_" + statusCode + "_" + id + ".html");

        conn.setResponse(start, "", statusCode, "Redirect", MimeType.TEXT_HTML, location(target));
        conn.setResponse(target, DOCTYPE_HTML + "<html><body>abc</body></html>");

        getWebClient().getPage(authorizedRequest(start, headerName));

        final WebRequest last = conn.getLastWebRequest();
        assertEquals(target, last.getUrl());
        assertEquals(expectedAuthorization, last.getAdditionalHeader("Authorization"));
        assertEquals("bar", last.getAdditionalHeader("foo"));
    }

    /**
     * Once the "Authorization" header was dropped because a redirect left the origin,
     * it must not come back if a later redirect returns to the original origin.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectAuthorizationHeaderNotRestoredAfterCrossOrigin() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final String id = nextId();
            final URL start = new URL(URL_FIRST, "chain_" + statusCode + "_" + id + "_1");
            final URL crossOrigin = new URL(URL_THIRD, "chain_" + statusCode + "_" + id + "_2");
            final URL back = new URL(URL_FIRST, "chain_" + statusCode + "_" + id + "_3.html");

            conn.setResponse(start, "", statusCode, "Redirect", MimeType.TEXT_HTML, location(crossOrigin));
            conn.setResponse(crossOrigin, "", statusCode, "Redirect", MimeType.TEXT_HTML, location(back));
            conn.setResponse(back, DOCTYPE_HTML + "<html><body>abc</body></html>");

            final int requestCount = conn.getRequestCount();
            getWebClient().getPage(authorizedRequest(start, "Authorization"));

            assertEquals(requestCount + 3, conn.getRequestCount());
            final WebRequest last = conn.getLastWebRequest();
            assertEquals(back, last.getUrl());
            assertNull(last.getAdditionalHeader("Authorization"));
            assertEquals("bar", last.getAdditionalHeader("foo"));
        }
    }

    /**
     * 307 and 308 redirects keep the method and the body of a POST request;
     * the "Authorization" header is still only sent to the same origin.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectPostAuthorizationHeaderDroppedForCrossOrigin() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        for (final int statusCode : new int[] {307, 308}) {
            redirectPostAuthorizationHeader(conn, statusCode, URL_SECOND, AUTHORIZATION);
            redirectPostAuthorizationHeader(conn, statusCode, URL_THIRD, null);
        }
    }

    private void redirectPostAuthorizationHeader(final MockWebConnection conn, final int statusCode,
            final URL targetBase, final String expectedAuthorization) throws Exception {
        final String id = nextId();
        final URL start = new URL(URL_FIRST, "post_" + statusCode + "_" + id);
        final URL target = new URL(targetBase, "post_" + statusCode + "_" + id + ".html");

        conn.setResponse(start, "", statusCode, "Redirect", MimeType.TEXT_HTML, location(target));
        conn.setResponse(target, DOCTYPE_HTML + "<html><body>abc</body></html>");

        final WebRequest request = authorizedRequest(start, "Authorization");
        request.setHttpMethod(HttpMethod.POST);
        final List<NameValuePair> parameters = new ArrayList<>();
        parameters.add(new NameValuePair("param1", "paramValue"));
        request.setRequestParameters(parameters);
        getWebClient().getPage(request);

        final WebRequest last = conn.getLastWebRequest();
        assertEquals(target, last.getUrl());
        assertEquals(HttpMethod.POST, last.getHttpMethod());
        assertEquals(1, last.getRequestParameters().size());
        assertEquals("param1", last.getRequestParameters().get(0).getName());
        assertEquals("paramValue", last.getRequestParameters().get(0).getValue());
        assertEquals(expectedAuthorization, last.getAdditionalHeader("Authorization"));
        assertEquals("bar", last.getAdditionalHeader("foo"));
    }

    /**
     * An external script of the same origin gets the "Authorization" header of the page request;
     * if the script request is redirected to another origin, the header has to be dropped.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectScriptAuthorizationHeaderDroppedForCrossOrigin() throws Exception {
        final MockWebConnection conn = startHtmlUnitOnly();

        redirectScriptAuthorizationHeader(conn, URL_SECOND, AUTHORIZATION);
        redirectScriptAuthorizationHeader(conn, URL_THIRD, null);
    }

    private void redirectScriptAuthorizationHeader(final MockWebConnection conn,
            final URL targetBase, final String expectedAuthorization) throws Exception {
        final String id = nextId();
        final URL page = new URL(URL_FIRST, "page_" + id + ".html");
        final URL scriptStart = new URL(URL_FIRST, "script_" + id + ".js");
        final URL scriptTarget = new URL(targetBase, "script_" + id + ".js");

        final String html = DOCTYPE_HTML
                + "<html><head>\n"
                + "<script src='" + scriptStart + "'></script>\n"
                + "</head><body></body></html>";
        conn.setResponse(page, html);
        conn.setResponse(scriptStart, "", 302, "Found", MimeType.TEXT_JAVASCRIPT, location(scriptTarget));
        conn.setResponse(scriptTarget, "var i = 7;", MimeType.TEXT_JAVASCRIPT);

        getWebClient().getPage(authorizedRequest(page, "Authorization"));

        final WebRequest last = conn.getLastWebRequest();
        assertEquals(scriptTarget, last.getUrl());
        assertEquals(expectedAuthorization, last.getAdditionalHeader("Authorization"));
        assertEquals("bar", last.getAdditionalHeader("foo"));
    }

    /**
     * A redirect does not change the initiator of a request: the SameSite=Lax cookies of the
     * redirect target are not sent because the request was started by a document of another site,
     * and Sec-Fetch-Site still describes that document.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheInitiatorOfTheRequest() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        getWebClient().getCookieManager().addCookie(
                new Cookie(URL_FIRST.getHost(), "sid", "secret", "/", null, false, false, "Lax"));

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            // a request started by a document of URL_THIRD (another site than URL_FIRST)
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.POST, request -> {
                request.setFetchDestination(WebRequest.FetchDestination.EMPTY);
                request.setFetchModeOverride(null);
                request.setRequestingUrl(URL_THIRD);
                request.setSiteForCookies(URL_THIRD);
            });

            assertNull(last.getAdditionalHeader(HttpHeader.COOKIE));
            assertEquals("cross-site", last.getAdditionalHeader(HttpHeader.SEC_FETCH_SITE));
            assertEquals("empty", last.getAdditionalHeader(HttpHeader.SEC_FETCH_DEST));
            assertEquals("cors", last.getAdditionalHeader(HttpHeader.SEC_FETCH_MODE));
        }
    }

    /**
     * A redirect keeps the 'site for cookies': for a top-level GET navigation started by a document
     * of another site, the SameSite=Lax cookies are sent but the SameSite=Strict cookies are not.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheSiteForCookies() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        getWebClient().getCookieManager().addCookie(
                new Cookie(URL_FIRST.getHost(), "lax", "1", "/", null, false, false, "Lax"));
        getWebClient().getCookieManager().addCookie(
                new Cookie(URL_FIRST.getHost(), "strict", "2", "/", null, false, false, "Strict"));

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.GET, request -> {
                request.markAsNavigation(URL_THIRD, true);
                request.setSiteForCookies(URL_THIRD);
            });

            assertEquals("lax=1", last.getAdditionalHeader(HttpHeader.COOKIE));
        }
    }

    /**
     * A redirect keeps the requesting url: Sec-Fetch-Site of the redirected request still describes
     * the document that started the request.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheRequestingUrl() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.GET,
                request -> request.markAsNavigation(URL_THIRD, true));

            assertEquals("cross-site", last.getAdditionalHeader(HttpHeader.SEC_FETCH_SITE));
            assertEquals("navigate", last.getAdditionalHeader(HttpHeader.SEC_FETCH_MODE));
            assertEquals("document", last.getAdditionalHeader(HttpHeader.SEC_FETCH_DEST));
        }
    }

    /**
     * A redirect keeps the fetch destination of the request (Sec-Fetch-Dest and the mode implied by it).
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheFetchDestination() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.GET, request -> {
                request.setFetchDestination(WebRequest.FetchDestination.IMAGE);
                request.setFetchModeOverride(null);
                request.setRequestingUrl(URL_FIRST);
            });

            assertEquals("image", last.getAdditionalHeader(HttpHeader.SEC_FETCH_DEST));
            assertEquals("no-cors", last.getAdditionalHeader(HttpHeader.SEC_FETCH_MODE));
            assertEquals("same-origin", last.getAdditionalHeader(HttpHeader.SEC_FETCH_SITE));
        }
    }

    /**
     * A redirect keeps the fetch mode override of the request (e.g. fetch() with mode 'no-cors').
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheFetchModeOverride() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.GET, request -> {
                request.setFetchDestination(WebRequest.FetchDestination.EMPTY);
                request.setFetchModeOverride(WebRequest.FetchMode.NO_CORS);
                request.setRequestingUrl(URL_FIRST);
            });

            assertEquals("empty", last.getAdditionalHeader(HttpHeader.SEC_FETCH_DEST));
            assertEquals("no-cors", last.getAdditionalHeader(HttpHeader.SEC_FETCH_MODE));
        }
    }

    // Real browsers offer no way to set the initiator of a request,
    // therefore these tests are using the HtmlUnit api of the driver's WebClient;
    // the responses are still delivered by the test server.
    private MockWebConnection startInitiatorTest() throws Exception {
        Assumptions.assumeFalse(useRealBrowser(),
                "a real browser offers no way to set the initiator of a request");

        getWebDriver();
        startWebServer(getMockWebConnection(), null);
        return getMockWebConnection();
    }

    /**
     * Loads an url of URL_FIRST that redirects to another url of URL_FIRST.
     * @param conn the connection
     * @param statusCode the status code of the redirect
     * @param method the method of the request
     * @param configurer sets up the request
     * @return the request sent to the redirect target
     * @throws Exception if an error occurs
     */
    private WebRequest redirectInitiator(final MockWebConnection conn, final int statusCode,
            final HttpMethod method, final Consumer<WebRequest> configurer) throws Exception {
        final String id = nextId();
        final URL target = new URL(URL_FIRST, "initiator_" + statusCode + "_" + id + ".html");
        conn.setResponse(target, DOCTYPE_HTML + "<html><body>abc</body></html>");

        loadRedirected(conn, statusCode, method, target, configurer);

        final WebRequest last = conn.getLastWebRequest();
        assertEquals(target, last.getUrl());
        return last;
    }

    /**
     * Loads an url of URL_FIRST that redirects to the given target (the response of the target
     * has to be set up by the caller).
     * @param conn the connection
     * @param statusCode the status code of the redirect
     * @param method the method of the request
     * @param target the target of the redirect
     * @param configurer sets up the request
     * @return the response
     * @throws Exception if an error occurs
     */
    private WebResponse loadRedirected(final MockWebConnection conn, final int statusCode,
            final HttpMethod method, final URL target, final Consumer<WebRequest> configurer) throws Exception {
        final URL start = new URL(URL_FIRST, "redirect_" + statusCode + "_" + nextId());
        conn.setResponse(start, "", statusCode, "Redirect", MimeType.TEXT_HTML, location(target));

        final WebRequest request = new WebRequest(start, method);
        configurer.accept(request);
        // not getPage(), a navigation of a window always uses the mode 'navigate'
        return getWebClient().loadWebResponse(request);
    }

    /**
     * A redirect keeps the user activation of a navigation: a navigation started by a script
     * (without user activation) has no Sec-Fetch-User header, also after the redirect.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheUserActivation() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.GET,
                request -> request.markAsNavigation(URL_FIRST, false));

            assertEquals("navigate", last.getAdditionalHeader(HttpHeader.SEC_FETCH_MODE));
            assertNull(last.getAdditionalHeader(HttpHeader.SEC_FETCH_USER));
        }
    }

    /**
     * A redirect keeps the user activation of a navigation: a navigation started by the user
     * has the Sec-Fetch-User header, also after the redirect.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheUserActivationOfTheUser() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.GET,
                request -> request.markAsNavigation(URL_FIRST, true));

            assertEquals("?1", last.getAdditionalHeader(HttpHeader.SEC_FETCH_USER));
        }
    }

    /**
     * A redirect keeps the default charset of the response (e.g. the charset attribute of a script);
     * the response of the redirect target without a charset is decoded with it.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheDefaultResponseContentCharset() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final URL target = new URL(URL_FIRST, "charset_" + statusCode + "_" + nextId() + ".txt");
            conn.setResponse(target, "\u00e4\u00f6\u00fc".getBytes(StandardCharsets.UTF_8), 200, "OK",
                    MimeType.TEXT_PLAIN, new ArrayList<>());

            final WebResponse response = loadRedirected(conn, statusCode, HttpMethod.GET, target,
                request -> request.setDefaultResponseContentCharset(StandardCharsets.UTF_8));

            assertEquals(target, response.getWebRequest().getUrl());
            assertEquals("\u00e4\u00f6\u00fc", response.getContentAsString());
        }
    }

    /**
     * A redirect keeps the timeout of the request.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheTimeout() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final URL target = new URL(URL_FIRST, "timeout_" + statusCode + "_" + nextId() + ".html");
            conn.setResponse(target, DOCTYPE_HTML + "<html><body>abc</body></html>");

            final WebResponse response = loadRedirected(conn, statusCode, HttpMethod.GET, target,
                request -> request.setTimeout(4711));

            assertEquals(target, response.getWebRequest().getUrl());
            assertEquals(4711, response.getWebRequest().getTimeout());
        }
    }

    /**
     * A redirect keeps the cache mode of the request; with 'no-store' the response of the
     * redirect target is not stored in the cache.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheCacheMode() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        final List<NameValuePair> cacheHeaders = new ArrayList<>();
        cacheHeaders.add(new NameValuePair(HttpHeader.CACHE_CONTROL, "max-age=3600"));

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final URL target = new URL(URL_FIRST, "cache_" + statusCode + "_" + nextId() + ".js");
            conn.setResponse(target, "var i = 7;", 200, "OK", MimeType.TEXT_JAVASCRIPT, cacheHeaders);

            getWebClient().getCache().clear();
            final WebResponse response = loadRedirected(conn, statusCode, HttpMethod.GET, target,
                request -> request.setCacheMode(WebRequest.CacheMode.NO_STORE));

            assertEquals(target, response.getWebRequest().getUrl());
            assertEquals(0, getWebClient().getCache().getSize());
        }
    }

    /**
     * A redirect keeps the hint to block the cookies.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheBlockCookiesHint() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        getWebClient().getCookieManager().addCookie(
                new Cookie(URL_FIRST.getHost(), "sid", "secret", "/", null, false, false, "Lax"));

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.GET,
                request -> request.addHint(WebRequest.HttpHint.BlockCookies));

            assertNull(last.getAdditionalHeader(HttpHeader.COOKIE));
        }
    }

    /**
     * A 307/308 redirect keeps the hint to include the charset in the Content-Type header of the body.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheIncludeCharsetHint() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : new int[] {307, 308}) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.POST, request -> {
                request.setCharset(StandardCharsets.UTF_8);
                request.setRequestParameters(parameters("param1", "paramValue"));
                request.addHint(WebRequest.HttpHint.IncludeCharsetInContentTypeHeader);
            });

            assertEquals(HttpMethod.POST, last.getHttpMethod());
            assertEquals("application/x-www-form-urlencoded; charset=utf-8",
                    last.getAdditionalHeader(HttpHeader.CONTENT_TYPE));
        }
    }

    /**
     * A redirect to the same origin keeps the credentials of the request.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectKeepsTheCredentials() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            assertEquals("Basic am9objpzZWNyZXQ=", redirectCredentials(conn, statusCode, URL_SECOND));
        }
    }

    /**
     * A redirect to another origin drops the credentials of the request.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectDropsTheCredentialsForCrossOrigin() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            assertNull(redirectCredentials(conn, statusCode, URL_THIRD));
        }
    }

    private String redirectCredentials(final MockWebConnection conn, final int statusCode,
            final URL targetBase) throws Exception {
        final URL target = new URL(targetBase, "credentials_" + statusCode + "_" + nextId() + ".html");
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("WWW-Authenticate", "Basic realm=\"test\""));
        conn.setResponse(target, "", 401, "Unauthorized", MimeType.TEXT_HTML, headers);

        final boolean throwExceptionOnFailingStatusCode = getWebClient().getOptions()
                .isThrowExceptionOnFailingStatusCode();
        getWebClient().getOptions().setThrowExceptionOnFailingStatusCode(false);
        try {
            loadRedirected(conn, statusCode, HttpMethod.GET, target,
                request -> request.setCredentials("john", "secret".toCharArray()));
        }
        finally {
            getWebClient().getOptions().setThrowExceptionOnFailingStatusCode(throwExceptionOnFailingStatusCode);
        }

        final WebRequest last = conn.getLastWebRequest();
        assertEquals(target, last.getUrl());
        return last.getAdditionalHeader("Authorization");
    }

    /**
     * The request parameters of a GET request are the query of its url; the redirect target is
     * requested with its own query.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectGetUsesTheQueryOfTheTarget() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : REDIRECT_STATUS_CODES) {
            final URL target = new URL(URL_FIRST, "query_" + statusCode + "_" + nextId() + ".html?q=2");
            conn.setResponse(target, DOCTYPE_HTML + "<html><body>abc</body></html>");

            loadRedirected(conn, statusCode, HttpMethod.GET, target,
                request -> request.setRequestParameters(parameters("p", "1")));

            assertEquals(target, conn.getLastWebRequest().getUrl());
        }
    }

    /**
     * Only a POST request is changed to GET by a 301/302 redirect; a PUT request keeps the method and
     * the body (like 307/308).
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectPutKeepsTheMethodAndTheBody() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : new int[] {301, 302, 307, 308}) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.PUT, request -> {
                request.setAdditionalHeader(HttpHeader.CONTENT_TYPE, MimeType.TEXT_PLAIN);
                request.setRequestBody("the body");
            });

            assertEquals(HttpMethod.PUT, last.getHttpMethod());
            assertEquals("the body", last.getRequestBody());
            assertEquals(MimeType.TEXT_PLAIN, last.getAdditionalHeader(HttpHeader.CONTENT_TYPE));
        }
    }

    /**
     * A 307/308 redirect keeps the body of a DELETE request.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectDeleteKeepsTheBody() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : new int[] {307, 308}) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.DELETE, request -> {
                request.setAdditionalHeader(HttpHeader.CONTENT_TYPE, MimeType.TEXT_PLAIN);
                request.setRequestBody("the body");
            });

            assertEquals(HttpMethod.DELETE, last.getHttpMethod());
            assertEquals("the body", last.getRequestBody());
        }
    }

    /**
     * A 303 redirect changes a PUT request to a GET request without the body and without the
     * headers describing the body.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirect303PutIsGet() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        final WebRequest last = redirectInitiator(conn, 303, HttpMethod.PUT, request -> {
            request.setAdditionalHeader(HttpHeader.CONTENT_TYPE, MimeType.TEXT_PLAIN);
            request.setAdditionalHeader("Content-Language", "de");
            request.setRequestBody("the body");
        });

        assertEquals(HttpMethod.GET, last.getHttpMethod());
        assertNull(last.getRequestBody());
        assertNull(last.getAdditionalHeader(HttpHeader.CONTENT_TYPE));
        assertNull(last.getAdditionalHeader("Content-Language"));
    }

    /**
     * A 301/302/303 redirect changes a POST request to a GET request without the body and without
     * the headers describing the body.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectPostIsGetWithoutBodyHeaders() throws Exception {
        final MockWebConnection conn = startInitiatorTest();

        for (final int statusCode : new int[] {301, 302, 303}) {
            final WebRequest last = redirectInitiator(conn, statusCode, HttpMethod.POST, request -> {
                request.setAdditionalHeader(HttpHeader.CONTENT_TYPE, MimeType.TEXT_PLAIN);
                request.setRequestBody("the body");
            });

            assertEquals(HttpMethod.GET, last.getHttpMethod());
            assertNull(last.getRequestBody());
            assertNull(last.getAdditionalHeader(HttpHeader.CONTENT_TYPE));
        }
    }

    /**
     * A 307/308 redirect of a form submission to the same origin keeps the Origin header.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectPostOriginSameOrigin() throws Exception {
        for (final int statusCode : new int[] {307, 308}) {
            assertEquals(origin(URL_FIRST), redirectPostOrigin(statusCode, URL_FIRST, URL_FIRST));
        }
    }

    /**
     * A 307/308 redirect of a form submission from the origin of the document to another origin
     * keeps the Origin header.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "null",
            FF = "§§URL§§",
            FF_ESR = "§§URL§§")
    @HtmlUnitNYI(CHROME = "§§URL§§",
            EDGE = "§§URL§§")
    public void redirectPostOriginToCrossOrigin() throws Exception {
        for (final int statusCode : new int[] {307, 308}) {
            expandExpectedAlertsVariables(origin(URL_FIRST));
            assertEquals(getExpectedAlerts()[0], redirectPostOrigin(statusCode, URL_FIRST, URL_THIRD));
        }
    }

    /**
     * A 307/308 redirect of a form submission to another origin from an url that is not of the
     * origin of the document taints the origin; the Origin header is 'null'.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectPostOriginFromCrossOrigin() throws Exception {
        for (final int statusCode : new int[] {307, 308}) {
            assertEquals("null", redirectPostOrigin(statusCode, URL_THIRD, URL_FIRST));
        }
    }

    /**
     * A chain of 307/308 redirects of a form submission leaving the origin of the document and
     * coming back to it taints the origin; the Origin header is 'null'.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectPostOriginBackToOrigin() throws Exception {
        for (final int statusCode : new int[] {307, 308}) {
            assertEquals("null", redirectPostOrigin(statusCode, URL_FIRST, URL_THIRD, URL_FIRST));
        }
    }

    /**
     * A 307/308 redirect of a form submission to another origin and on to a third origin
     * taints the origin; the Origin header is 'null'.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectPostOriginTaintedStaysNull() throws Exception {
        for (final int statusCode : new int[] {307, 308}) {
            assertEquals("null", redirectPostOrigin(statusCode, URL_THIRD, URL_FIRST, URL_THIRD));
        }
    }

    /**
     * A 301/302/303 redirect changes a form submission to a GET navigation without Origin header.
     * @throws Exception if an error occurs
     */
    @Test
    public void redirectPostOriginRemovedForGet() throws Exception {
        for (final int statusCode : new int[] {301, 302, 303}) {
            assertNull(redirectPostOrigin(statusCode, URL_FIRST, URL_FIRST));
        }
    }

    /**
     * Submits a form of a page of URL_FIRST; the form action is the first url, every url
     * redirects to the next one.
     * @param statusCode the status code of the redirects
     * @param bases the bases of the urls (form action, redirect targets)
     * @return the Origin header of the request of the last redirect target
     * @throws Exception if an error occurs
     */
    private String redirectPostOrigin(final int statusCode, final URL... bases) throws Exception {
        final MockWebConnection conn = getMockWebConnection();
        final String id = nextId();

        final List<URL> urls = new ArrayList<>();
        for (int i = 0; i < bases.length; i++) {
            urls.add(new URL(bases[i], "origin_" + statusCode + "_" + id + "_" + i + ".html"));
        }
        for (int i = 0; i < urls.size() - 1; i++) {
            conn.setResponse(urls.get(i), "", statusCode, "Redirect", MimeType.TEXT_HTML, location(urls.get(i + 1)));
        }
        final URL target = urls.get(urls.size() - 1);
        conn.setResponse(target, DOCTYPE_HTML + "<html><head><title>target</title></head><body></body></html>");

        final String html = DOCTYPE_HTML
                + "<html><body><form action='" + urls.get(0) + "' method='POST'>\n"
                + "  <input type='hidden' name='param1' value='paramValue'>\n"
                + "  <input type='submit' id='postBtn' value='Submit'>\n"
                + "</form></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("postBtn")).click();
        sleepRealBrowser(400);

        final WebRequest last = conn.getLastWebRequest();
        assertEquals(target, last.getUrl());
        return last.getAdditionalHeader(HttpHeader.ORIGIN);
    }

    private static String origin(final URL url) {
        return url.getProtocol() + "://" + url.getHost() + ":" + url.getPort();
    }

    private static List<NameValuePair> parameters(final String name, final String value) {
        final List<NameValuePair> parameters = new ArrayList<>();
        parameters.add(new NameValuePair(name, value));
        return parameters;
    }

    // Real browsers offer no way to add an "Authorization" header to a navigation,
    // therefore these tests are using the HtmlUnit api of the driver's WebClient;
    // the responses are still delivered by the test server.
    private MockWebConnection startHtmlUnitOnly() throws Exception {
        Assumptions.assumeFalse(useRealBrowser(),
                "a real browser can not add an Authorization header to a navigation request");

        getWebDriver();
        startWebServer(getMockWebConnection(), null);
        return getMockWebConnection();
    }

    private static WebRequest authorizedRequest(final URL url, final String headerName) {
        final WebRequest request = new WebRequest(url);
        request.setAdditionalHeader(headerName, AUTHORIZATION);
        request.setAdditionalHeader("foo", "bar");
        return request;
    }

    private static List<NameValuePair> location(final URL url) {
        final List<NameValuePair> headers = new ArrayList<>();
        headers.add(new NameValuePair("Location", url.toString()));
        return headers;
    }

    private String nextId() {
        uniqueId_++;
        return Integer.toString(uniqueId_);
    }
}
