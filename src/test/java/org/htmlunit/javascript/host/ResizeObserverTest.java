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

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ResizeObserver}, {@link ResizeObserverEntry}, and {@link ResizeObserverSize}.
 *
 * @author Ronald Brill
 */
public class ResizeObserverTest extends WebDriverTestCase {

    private static final String DIV = "<div id='d' "
            + "style='width: 100px; height: 50px; padding: 3px 4px; border: 2px solid'></div>";

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void constructorNoArgument() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserver();\n"
            + "    log('created');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void constructorNoFunction() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserver('test');\n"
            + "    log('created');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void constructorWithoutNew() throws Exception {
        test("",
            "  try {\n"
            + "    ResizeObserver(function() {});\n"
            + "    log('created');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1", "1", "0"})
    public void length() throws Exception {
        test("",
            "  var ro = new ResizeObserver(function() {});\n"
            + "  log(ResizeObserver.length);\n"
            + "  log(ro.observe.length);\n"
            + "  log(ro.unobserve.length);\n"
            + "  log(ro.disconnect.length);\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void observeNoArgument() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserver(function() {}).observe();\n"
            + "    log('observed');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void observeNull() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserver(function() {}).observe(null);\n"
            + "    log('observed');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void observeTextNode() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserver(function() {}).observe(document.createTextNode('text'));\n"
            + "    log('observed');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void observeString() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserver(function() {}).observe('d');\n"
            + "    log('observed');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void unobserveNoArgument() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserver(function() {}).unobserve();\n"
            + "    log('done');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void unobserveNotObserved() throws Exception {
        test("",
            "  log(new ResizeObserver(function() {}).unobserve(document.body));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void observeInvalidBox() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserver(function() {}).observe(document.body, {box: 'unknown'});\n"
            + "    log('observed');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("undefined")
    public void observeUndefinedOptions() throws Exception {
        test("",
            "  log(new ResizeObserver(function() {}).observe(document.body, undefined));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "sync", "true", "true", "true", "2", "1", "d"})
    public void callback() throws Exception {
        test(DIV,
            "  var ro = new ResizeObserver(function(entries, observer) {\n"
            + "    log(this === ro);\n"
            + "    log(observer === ro);\n"
            + "    log(Array.isArray(entries));\n"
            + "    log(arguments.length);\n"
            + "    log(entries.length);\n"
            + "    log(entries[0].target.id);\n"
            + "  });\n"
            + "  log(ro.observe(document.getElementById('d')));\n"
            + "  log('sync');\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"[object ResizeObserverEntry]", "[object DOMRectReadOnly]", "[object ResizeObserverSize]"},
            FF = {"[object ResizeObserverEntry]", "[object DOMRect]", "[object ResizeObserverSize]"},
            FF_ESR = {"[object ResizeObserverEntry]", "[object DOMRect]", "[object ResizeObserverSize]"})
    @HtmlUnitNYI(FF = {"[object ResizeObserverEntry]", "[object DOMRectReadOnly]", "[object ResizeObserverSize]"},
            FF_ESR = {"[object ResizeObserverEntry]", "[object DOMRectReadOnly]", "[object ResizeObserverSize]"})
    public void entryTypes() throws Exception {
        test(DIV,
            "  new ResizeObserver(function(entries) {\n"
            + "    log(entries[0]);\n"
            + "    log(entries[0].contentRect);\n"
            + "    log(entries[0].contentBoxSize[0]);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4 3 100 50", "4 3 104 53"})
    public void contentRect() throws Exception {
        test(DIV,
            "  new ResizeObserver(function(entries) {\n"
            + "    var r = entries[0].contentRect;\n"
            + "    log(r.x + ' ' + r.y + ' ' + r.width + ' ' + r.height);\n"
            + "    log(r.left + ' ' + r.top + ' ' + r.right + ' ' + r.bottom);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "1", "true", "100 50"})
    public void contentBoxSize() throws Exception {
        test(DIV,
            "  new ResizeObserver(function(entries) {\n"
            + "    var s = entries[0].contentBoxSize;\n"
            + "    log(Array.isArray(s));\n"
            + "    log(s.length);\n"
            + "    log(Object.isFrozen(s));\n"
            + "    log(s[0].inlineSize + ' ' + s[0].blockSize);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "1", "true", "112 60"})
    public void borderBoxSize() throws Exception {
        test(DIV,
            "  new ResizeObserver(function(entries) {\n"
            + "    var s = entries[0].borderBoxSize;\n"
            + "    log(Array.isArray(s));\n"
            + "    log(s.length);\n"
            + "    log(Object.isFrozen(s));\n"
            + "    log(s[0].inlineSize + ' ' + s[0].blockSize);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "1", "true", "100 50"})
    public void devicePixelContentBoxSize() throws Exception {
        test(DIV,
            "  new ResizeObserver(function(entries) {\n"
            + "    var s = entries[0].devicePixelContentBoxSize;\n"
            + "    log(Array.isArray(s));\n"
            + "    log(s.length);\n"
            + "    log(Object.isFrozen(s));\n"
            + "    log(s[0].inlineSize + ' ' + s[0].blockSize);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 0 0")
    public void displayNone() throws Exception {
        test("<div id='d' style='display: none; width: 100px; height: 50px; padding: 3px'></div>",
            "  new ResizeObserver(function(entries) {\n"
            + "    var r = entries[0].contentRect;\n"
            + "    log(r.x + ' ' + r.y + ' ' + r.width + ' ' + r.height);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 0 0")
    public void parentDisplayNone() throws Exception {
        test("<div style='display: none'><div id='d' style='width: 100px; height: 50px; padding: 3px'></div></div>",
            "  new ResizeObserver(function(entries) {\n"
            + "    var r = entries[0].contentRect;\n"
            + "    log(r.x + ' ' + r.y + ' ' + r.width + ' ' + r.height);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 0 0")
    public void inline() throws Exception {
        test("<span id='d'>HtmlUnit</span>",
            "  new ResizeObserver(function(entries) {\n"
            + "    var r = entries[0].contentRect;\n"
            + "    log(r.x + ' ' + r.y + ' ' + r.width + ' ' + r.height);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 0 0")
    public void emptySize() throws Exception {
        test("<div id='d' style='width: 0; height: 0'></div>",
            "  new ResizeObserver(function(entries) {\n"
            + "    var r = entries[0].contentRect;\n"
            + "    log(r.x + ' ' + r.y + ' ' + r.width + ' ' + r.height);\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0 0 0 0")
    public void detached() throws Exception {
        test("",
            "  new ResizeObserver(function(entries) {\n"
            + "    var r = entries[0].contentRect;\n"
            + "    log(r.x + ' ' + r.y + ' ' + r.width + ' ' + r.height);\n"
            + "  }).observe(document.createElement('div'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "a b c"})
    public void manyTargets() throws Exception {
        test("<p id='b'>b</p><p id='c'>c</p><p id='a'>a</p>",
            "  var ro = new ResizeObserver(function(entries) {\n"
            + "    log(entries.length);\n"
            + "    log(entries.map(function(e) { return e.target.id; }).join(' '));\n"
            + "  });\n"
            + "  ['a', 'b', 'c', 'a'].forEach(function(i) { ro.observe(document.getElementById(i)); });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a b d")
    public void otherBoxIsLast() throws Exception {
        test("<p id='a'>a</p><p id='b'>b</p><p id='d'>d</p>",
            "  var ro = new ResizeObserver(function(entries) {\n"
            + "    log(entries.map(function(e) { return e.target.id; }).join(' '));\n"
            + "  });\n"
            + "  ['d', 'a', 'b'].forEach(function(i) { ro.observe(document.getElementById(i)); });\n"
            + "  ro.observe(document.getElementById('d'), {box: 'border-box'});\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("a")
    public void unobserve() throws Exception {
        test("<p id='a'>a</p><p id='d'>d</p>",
            "  var ro = new ResizeObserver(function(entries) {\n"
            + "    log(entries.map(function(e) { return e.target.id; }).join(' '));\n"
            + "  });\n"
            + "  ro.observe(document.getElementById('d'));\n"
            + "  ro.observe(document.getElementById('a'));\n"
            + "  ro.unobserve(document.getElementById('d'));\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void disconnect() throws Exception {
        test(DIV,
            "  var ro = new ResizeObserver(function(entries) { log('called'); });\n"
            + "  ro.observe(document.getElementById('d'));\n"
            + "  ro.disconnect();\n"
            + "  log('done');\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"done", "called"})
    public void observeAfterDisconnect() throws Exception {
        test(DIV,
            "  var ro = new ResizeObserver(function(entries) { log('called'); });\n"
            + "  ro.observe(document.getElementById('d'));\n"
            + "  ro.disconnect();\n"
            + "  ro.observe(document.getElementById('d'));\n"
            + "  log('done');\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void resizeObserverEntryConstructor() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserverEntry();\n"
            + "    log('created');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void resizeObserverSizeConstructor() throws Exception {
        test("",
            "  try {\n"
            + "    new ResizeObserverSize();\n"
            + "    log('created');\n"
            + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"100 50", "120 50"})
    @HtmlUnitNYI(CHROME = "100 50",
            EDGE = "100 50",
            FF = "100 50",
            FF_ESR = "100 50")
    public void sizeChanged() throws Exception {
        test(DIV,
            "  new ResizeObserver(function(entries) {\n"
            + "    var r = entries[0].contentRect;\n"
            + "    log(r.width + ' ' + r.height);\n"
            + "    entries[0].target.style.width = '120px';\n"
            + "  }).observe(document.getElementById('d'));\n");
    }

    /**
     * All targets are checked if a new one is observed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"d", "d a"})
    public void sizeChangedObserveOther() throws Exception {
        test(DIV + "<p id='a'>a</p>",
            "  var d = document.getElementById('d');\n"
            + "  var called = false;\n"
            + "  var ro = new ResizeObserver(function(entries) {\n"
            + "    log(entries.map(function(e) { return e.target.id; }).join(' '));\n"
            + "    if (!called) {\n"
            + "      called = true;\n"
            + "      setTimeout(function() {\n"
            + "        d.style.width = '120px';\n"
            + "        ro.observe(document.getElementById('a'));\n"
            + "      }, 50);\n"
            + "    }\n"
            + "  });\n"
            + "  ro.observe(d);\n");
    }

    private void test(final String body, final String js) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + body + "\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + js
            + "</script>\n"
            + "</body></html>";

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }
}
