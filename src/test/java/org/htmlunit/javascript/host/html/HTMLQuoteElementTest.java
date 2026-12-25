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
package org.htmlunit.javascript.host.html;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HTMLQuoteElement}.
 *
 * @author Carsten Steul
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class HTMLQuoteElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void prototypeComparison() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.createElement('blockquote').__proto__ == document.createElement('q').__proto__);\n"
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
    @Alerts({"",
             "http://a.b/x%20y",
             "http://a:b:c",
             "mailto:x",
             "http://a.b/",
             "§§URL§§x",
             "",
             "http://a.b/x%20y",
             "http://a:b:c",
             "mailto:x",
             "http://a.b/",
             "§§URL§§x",
             "",
             "http://a.b/x%20y",
             "http://a:b:c",
             "mailto:x",
             "http://a.b/",
             "§§URL§§x",
             "",
             "http://a.b/x%20y",
             "http://a:b:c",
             "mailto:x",
             "http://a.b/",
             "§§URL§§x"})
    public void citeAbsolute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['blockquote', 'q', 'del', 'ins'].forEach(function(name) {\n"
            + "    var elem = document.createElement(name);\n"
            + "    log(elem.cite);\n"
            + "    elem.setAttribute('cite', 'http://A.b/x y'); log(elem.cite);\n"
            + "    elem.setAttribute('cite', 'http://a:b:c'); log(elem.cite);\n"
            + "    elem.setAttribute('cite', 'mailto:x'); log(elem.cite);\n"
            + "    elem.setAttribute('cite', ' http://a.b/ '); log(elem.cite);\n"
            + "    elem.setAttribute('cite', 'x'); log(elem.cite);\n"
            + "  });\n"
            + "</script></body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }
}
