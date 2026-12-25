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
 * Tests for {@link HTMLTrackElement}.
 *
 * @author Ronald Brill
 */
public class HTMLTrackElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"label: [][][aBc][ x ]", "[new][][null][undefined][7]", "srclang: [][][aBc][ x ]",
                "[new][][null][undefined][7]"})
    public void stringProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['label', 'label'], ['srclang', 'srclang']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('track');\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'aBc', ' x '].forEach(v => { e.setAttribute(p[1], v); res.push(e[p[0]]); });\n"
            + "      log(p[0] + ': ' + res.map(v => '[' + v + ']').join(''));\n"
            + "\n"
            + "      res = [];\n"
            + "      ['new', '', null, undefined, 7].forEach(v => {\n"
            + "        e.setAttribute(p[1], 'old');\n"
            + "        e[p[0]] = v;\n"
            + "        res.push(e.getAttribute(p[1]));\n"
            + "      });\n"
            + "      log(res.map(v => '[' + v + ']').join(''));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"default: [false][true][true][true]", "[][null][][null][null][null]"})
    public void booleanProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['default', 'default']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('track');\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'true', 'false'].forEach(v => {\n"
            + "        e.setAttribute(p[1], v);\n"
            + "        res.push(e[p[0]]);\n"
            + "      });\n"
            + "      log(p[0] + ': ' + res.map(v => '[' + v + ']').join(''));\n"
            + "\n"
            + "      res = [];\n"
            + "      [true, false, 'x', '', null, 0].forEach(v => {\n"
            + "        e.setAttribute(p[1], 'old');\n"
            + "        e[p[0]] = v;\n"
            + "        res.push(e.getAttribute(p[1]));\n"
            + "      });\n"
            + "      log(res.map(v => '[' + v + ']').join(''));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"kind: [subtitles][metadata][metadata]", "subtitles", "captions", "descriptions",
                "chapters", "metadata", "New", "null"})
    public void keywordProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('track');\n"
            + "    [['kind', 'subtitles', 'captions', 'descriptions', 'chapters', 'metadata']]\n"
            + "    .forEach(p => {\n"
            + "      var res = [e[p[0]]];\n"
            + "      ['', 'foo'].concat(p.slice(1)).forEach(v => {\n"
            + "        e.setAttribute(p[0], v.toUpperCase());\n"
            + "        res.push(e[p[0]]);\n"
            + "      });\n"
            + "      log(p[0] + ': ' + res.splice(0, 3).map(v => '[' + v + ']').join(''));\n"
            + "      res.forEach(v => log(v));\n"
            + "      e[p[0]] = 'New';\n"
            + "      log(e.getAttribute(p[0]));\n"
            + "      e[p[0]] = null;\n"
            + "      log(e.getAttribute(p[0]));\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"src: [][~/][~/rel.html][~/x][https://htmlunit.org/b][~/?q]", "new.html ~/new.html",
                "http://a:b:c/"})
    public void urlProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    ['src'].forEach(p => {\n"
            + "      var e = document.createElement('track');\n"
            + "      var res = [e[p]];\n"
            + "      ['', 'rel.html', ' /x ', 'https://htmlunit.org/b', '?q'].forEach(v => {\n"
            + "        e.setAttribute(p, v);\n"
            + "        res.push(e[p]);\n"
            + "      });\n"
            + "      log(p + ': ' + res.map(v => '[' + String(v).replace(location.origin, '~') + ']').join(''));\n"
            + "      e[p] = 'new.html';\n"
            + "      log(e.getAttribute(p) + ' ' + e[p].replace(location.origin, '~'));\n"
            + "      e[p] = 'http://a:b:c/';\n"
            + "      log(e[p]);\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
