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
package org.htmlunit.libraries.mocha;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.InputStream;
import java.net.URL;
import java.time.Duration;

import org.apache.commons.io.IOUtils;
import org.htmlunit.MockWebConnection;
import org.htmlunit.WebClient;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.util.MimeType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Base class for the tests of the <a href="https://mochajs.org/">Mocha</a> test framework.
 * <p>
 * Every test builds a page with the browser build of mocha (mocha.js and mocha.css),
 * runs some specs and logs the runner events (pass, fail, pending and the
 * final stats) to the document title.
 *
 * @author Ronald Brill
 */
public abstract class MochaTestBase extends WebDriverTestCase {

    /**
     * Logs the runner events; failures are logged with the error code
     * (if mocha provides one) or the error message.
     */
    private static final String RUNNER_LOG =
            "  function msg(err) {\n"
            + "    if (err.code) { return err.code; }\n"
            + "    return '' + err.message;\n"
            + "  }\n"
            + "  function logRunner(runner) {\n"
            + "    runner.on('pass', function(t) { log('pass ' + t.fullTitle()); });\n"
            + "    runner.on('fail', function(t, err) { log('fail ' + t.fullTitle() + ': ' + msg(err)); });\n"
            + "    runner.on('pending', function(t) { log('pending ' + t.fullTitle()); });\n"
            + "    runner.on('end', function() {\n"
            + "      var s = runner.stats;\n"
            + "      log('end ' + s.tests + ' tests, ' + s.passes + ' passes, '"
                        + " + s.failures + ' failures, ' + s.pending + ' pending');\n"
            + "    });\n"
            + "  }\n";

    /**
     * @return the mocha version (the name of the resource directory)
     */
    protected abstract String getVersion();

    /**
     * Runs the given specs.
     * @param setup the argument for mocha.setup() (e.g. "'bdd'")
     * @param specs the specs
     * @throws Exception in case of error
     */
    protected void runSpecs(final String setup, final String specs) throws Exception {
        runSpecs(setup, specs, "  logRunner(mocha.run());\n");
    }

    /**
     * Runs the given specs.
     * @param setup the argument for mocha.setup() (e.g. "'bdd'")
     * @param specs the specs
     * @param run the code to start mocha, has to call logRunner(runner)
     * @throws Exception in case of error
     */
    protected void runSpecs(final String setup, final String specs, final String run) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <meta charset='utf-8'>\n"
                + "  <link rel='stylesheet' href='mocha.css'>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + RUNNER_LOG
                + "  </script>\n"
                + "  <script src='mocha.js'></script>\n"
                + "</head>\n"
                + "<body>\n"
                + "<div id='mocha'></div>\n"
                + "<script>\n"
                + "  mocha.setup(" + setup + ");\n"
                + specs
                + run
                + "</script>\n"
                + "</body>\n"
                + "</html>";

        final MockWebConnection conn = getMockWebConnection();
        conn.setResponse(new URL(URL_FIRST, "mocha.js"), resource("mocha.js"), MimeType.TEXT_JAVASCRIPT);
        conn.setResponse(new URL(URL_FIRST, "mocha.css"), resource("mocha.css"), MimeType.TEXT_CSS);

        final WebDriver webDriver = getWebDriver();
        if (webDriver instanceof HtmlUnitDriver driver) {
            setupWebClient(driver.getWebClient());
        }

        final WebDriver driver = loadPage2(html);
        verifyTitle2(Duration.ofSeconds(10), driver, getExpectedAlerts());
    }

    /**
     * Hook to configure the {@link WebClient} (e.g. to set a {@link org.htmlunit.ScriptPreProcessor}).
     * Only called when running with HtmlUnit.
     * @param webClient the web client
     */
    protected void setupWebClient(final WebClient webClient) {
        // nothing by default
    }

    private String resource(final String name) throws Exception {
        final String path = "libraries/mocha/" + getVersion() + "/" + name;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(path)) {
            return IOUtils.toString(in, UTF_8);
        }
    }
}
