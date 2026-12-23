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
package org.htmlunit.protocol.data;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link DataUrlDecoder}.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 */
public class DataURLDecoderTest extends WebDriverTestCase {

    /**
     * @throws Exception if something goes wrong
     */
    @Test
    @Alerts({"one", "two", "three", "four", "five's"})
    public void dataProtocol() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "var d1, d2, d3, d4, d5;\n"
            + "</script>\n"
            + "<script src=\"data:text/javascript,d1%20%3D%20'one'%3B\"></script>\n"
            + "<script src=\"data:text/javascript;base64,ZDIgPSAndHdvJzs%3D\"></script>\n"
            + "<script src=\""
            + "data:text/javascript;base64,%5a%44%4d%67%50%53%41%6e%64%47%68%79%5a%57%55%6e%4f%77%3D%3D\"></script>\n"
            + "<script src=\"data:text/javascript;base64,%20ZD%20Qg%0D%0APS%20An%20Zm91cic%0D%0A%207%20\"></script>\n"
            + "<script src=\"data:text/javascript,d5%20%3D%20'five%5Cu0027s'%3B\"></script>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(d1);\n"
            + "  log(d2);\n"
            + "  log(d3);\n"
            + "  log(d4);\n"
            + "  log(d5);\n"
            + "}\n"
            + "</script></head><body onload='test()'></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if something goes wrong
     */
    @Test
    @Alerts(CHROME = "data:image/png;base64,"
                + "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAAjUlEQVR4AaSQAQ7EIAgEnf7/z3e3mjXSwLW2JgQEdkCPz8tz"
                + "tIcH6MptANCA9ls8AmAU4L+XymLFYQMVKlOzDXDYAmBmTwEMgeCnUg4A+jvX5kys+uUGgPpKSwGeBkPse0ZJAVljlSsBnmq/"
                + "DZDgSqyesAHQfx9qL9FqE3Bn2ip0PAFO7PoA0BZ3zYO+AAAA//+f6uVAAAAABklEQVQDACTlk+G7ekp7AAAAAElFTkSuQmCC",
            EDGE = "data:image/png;base64,"
                + "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAAjUlEQVR4AaSQAQ7EIAgEnf7/z3e3mjXSwLW2JgQEdkCPz8tz"
                + "tIcH6MptANCA9ls8AmAU4L+XymLFYQMVKlOzDXDYAmBmTwEMgeCnUg4A+jvX5kys+uUGgPpKSwGeBkPse0ZJAVljlSsBnmq/"
                + "DZDgSqyesAHQfx9qL9FqE3Bn2ip0PAFO7PoA0BZ3zYO+AAAA//+f6uVAAAAABklEQVQDACTlk+G7ekp7AAAAAElFTkSuQmCC",
            FF = "data:image/png;base64,"
                + "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAAcElEQVQ4T62SSQ4AIAgD7f8frZKIQUTEhSsw0KbItdJD4RYA"
                + "INHtYwAtUvHjHcCNiBqpegB4dugD5gcrgHzbldCpWmczjOQdA6YFz8TBnDYoHQ9/IAevAQzRxoY88LLwJUhmErXuXSKnIH0B"
                + "7K5a/QKe8pnRes1vRwAAAABJRU5ErkJggg==",
            FF_ESR = "data:image/png;base64,"
                + "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAAcElEQVQ4T62SSQ4AIAgD7f8frZKIQUTEhSsw0KbItdJD4RYA"
                + "INHtYwAtUvHjHcCNiBqpegB4dugD5gcrgHzbldCpWmczjOQdA6YFz8TBnDYoHQ9/IAevAQzRxoY88LLwJUhmErXuXSKnIH0B"
                + "7K5a/QKe8pnRes1vRwAAAABJRU5ErkJggg==")
    public void base64WithPlus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "function test() {\n"
            + "  var canvas = document.getElementById('canvas');\n"
            + "  var img = document.getElementById('image');\n"
            + "  canvas.width = img.width;\n"
            + "  canvas.height = img.height;\n"
            + "  var ctx = canvas.getContext('2d');\n"
            + "  ctx.drawImage(img, 0, 0);\n"
            + "  log(canvas.toDataURL());\n"
            + "}\n"
            + "</script></head><body onload='test()'>\n"
            + "  <img id='image' src='data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABAAAAAQAQMAAAAlPW0iAAAABlBMVEU"
            + "AAAD///+l2Z/dAAAAM0lEQVR4nGP4/5/h/1+G/58ZDrAz3D/McH8yw83NDDeNGe4Ug9C9zwz3gVLMDA/A6P9/AFGGFyjOXZtQAAAA"
            + "AElFTkSuQmCC'>\n"
            + "  <canvas id='canvas'></canvas>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if something goes wrong
     */
    @Test
    @Alerts("HtmlUnit")
    public void withPlus() throws Exception {
        final String dataUrl = "data:text/html;charset=utf-8,"
            + "<html><head></head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  var result = 'Html';\n"
            + "  result += 'Unit§';\n"
            + "  window.document.title = result;\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = getWebDriver();
        driver.get(dataUrl);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * The content type and the charset of documents loaded from data urls.
     * @throws Exception if something goes wrong
     */
    @Test
    @Alerts("0: text/html windows-1252 2 | 1: text/html UTF-8 1 | 2: text/html UTF-8 1 | "
            + "3: text/html windows-1252 2 | 4: text/html windows-1252 2")
    @HtmlUnitNYI(CHROME = "0: text/html ISO-8859-1 2 | 1: text/html UTF-8 1 | 2: text/html UTF-8 1 | "
                + "3: text/html windows-1252 2 | 4: text/html ISO-8859-1 2",
            EDGE = "0: text/html ISO-8859-1 2 | 1: text/html UTF-8 1 | 2: text/html UTF-8 1 | "
                + "3: text/html windows-1252 2 | 4: text/html ISO-8859-1 2",
            FF = "0: text/html ISO-8859-1 2 | 1: text/html UTF-8 1 | 2: text/html UTF-8 1 | "
                + "3: text/html windows-1252 2 | 4: text/html ISO-8859-1 2",
            FF_ESR = "0: text/html ISO-8859-1 2 | 1: text/html UTF-8 1 | 2: text/html UTF-8 1 | "
                + "3: text/html windows-1252 2 | 4: text/html ISO-8859-1 2")
    public void iframeContentTypeAndCharset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><meta charset='utf-8'><script>\n"
            + LOG_TITLE_FUNCTION
            + "  const types = ['text/html', 'text/html;charset=utf-8', 'Text/HTML;Charset=UTF-8',\n"
            + "                 'text/html;charset=iso-8859-1', 'text/html;charset=foo'];\n"
            + "  const results = [];\n"
            + "  window.addEventListener('message', e => {\n"
            + "    results[e.data.idx] = e.data.idx + ': ' + e.data.res;\n"
            + "    if (results.filter(r => r).length == types.length) {\n"
            + "      log(results.join(' | '));\n"
            + "    }\n"
            + "  });\n"
            + "  function test() {\n"
            + "    types.forEach((type, idx) => {\n"
            + "      const content = '<html><body>%C3%A4<script>'\n"
            + "          + 'parent.postMessage({idx: ' + idx + ', res: document.contentType + \" \" + '\n"
            + "          + 'document.characterSet + \" \" + document.body.firstChild.data.length}, \"*\");'\n"
            + "          + '</scr' + 'ipt></body></html>';\n"
            + "      const frame = document.createElement('iframe');\n"
            + "      frame.src = 'data:' + type + ',' + content.replace(/ /g, '%20').replace(/#/g, '%23');\n"
            + "      document.body.appendChild(frame);\n"
            + "    });\n"
            + "  }\n"
            + "</script></head><body onload='test()'></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * A script from a data url without charset uses the charset of the document.
     * @throws Exception if something goes wrong
     */
    @Test
    @Alerts({"2", "1", "2", "2"})
    public void scriptCharset() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><meta charset='utf-8'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "<script src=\"data:text/javascript,log('%C3%A4'.length)\"></script>\n"
            + "<script src=\"data:text/javascript;charset=utf-8,log('%C3%A4'.length)\"></script>\n"
            + "<script src=\"data:text/javascript;charset=iso-8859-1,log('%C3%A4'.length)\"></script>\n"
            + "<script src=\"data:,log('%C3%A4'.length)\"></script>\n"
            + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A '%' that is not followed by two hex digits is kept.
     * @throws Exception if something goes wrong
     */
    @Test
    @Alerts({"100%", "%zz%4%A"})
    public void percentWithoutHexDigits() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "<script src=\"data:text/javascript,log('100%')\"></script>\n"
            + "<script src=\"data:text/javascript,log('%zz%4%%41')\"></script>\n"
            + "</head><body></body></html>";

        loadPageVerifyTitle2(html);
    }
}
