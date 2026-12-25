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
 * Tests for {@link HTMLBaseElement}.
 *
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class HTMLBaseElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"http://www.foo.com/images/", "§§URL§§", "", "_blank"})
    public void hrefAndTarget() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <base id='b1' href='http://www.foo.com/images/' />\n"
            + "    <base id='b2' target='_blank' />\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        log(document.getElementById('b1').href);\n"
            + "        log(document.getElementById('b2').href);\n"
            + "        log(document.getElementById('b1').target);\n"
            + "        log(document.getElementById('b2').target);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>foo</body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLBaseElement]", "function HTMLBaseElement() { [native code] }"})
    public void type() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "  var elem = document.getElementById('b1');\n"
            + "    try {\n"
            + "      log(elem);\n"
            + "      log(HTMLBaseElement);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <base id='b1' href='http://somehost/images/' />\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"§§URL§§",
             "http://a.b/x%20y",
             "http://a:b:c",
             "mailto:x",
             "http://a.b/",
             "§§URL§§x",
             "§§URL§§",
             "§§URL§§x"})
    public void hrefAbsolute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  ['base'].forEach(function(name) {\n"
            + "    var elem = document.createElement(name);\n"
            + "    log(elem.href);\n"
            + "    elem.setAttribute('href', 'http://A.b/x y'); log(elem.href);\n"
            + "    elem.setAttribute('href', 'http://a:b:c'); log(elem.href);\n"
            + "    elem.setAttribute('href', 'mailto:x'); log(elem.href);\n"
            + "    elem.setAttribute('href', ' http://a.b/ '); log(elem.href);\n"
            + "    elem.setAttribute('href', 'x'); log(elem.href);\n"
            + "    elem.setAttribute('href', ''); log(elem.href);\n"
            + "  });\n"
            + "  var base = document.createElement('base');\n"
            + "  base.href = 'x';\n"
            + "  document.head.appendChild(base);\n"
            + "  log(base.href);\n"
            + "</script></body></html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }
}
