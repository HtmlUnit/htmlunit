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
package org.htmlunit.javascript.host.dom;

import java.net.URL;
import java.util.Arrays;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.BuggyWebDriver;
import org.htmlunit.util.ArrayUtils;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Tests for {@link MutationObserver}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Atsushi Nakagawa
 */
public class MutationObserverTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void observeNullNode() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var observer = new MutationObserver(function(mutations) {});\n"
            + "\n"
            + "  try {\n"
            + "    observer.observe(div, {});\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void observeNullInit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var observer = new MutationObserver(function(mutations) {});\n"
            + "\n"
            + "  try {\n"
            + "    observer.observe(div);\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void observeEmptyInit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var observer = new MutationObserver(function(mutations) {});\n"
            + "\n"
            + "  try {\n"
            + "    observer.observe(div, {});\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "childList", "attributes", "characterData"})
    public void observeRequiredMissingInit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var observer = new MutationObserver(function(mutations) {});\n"
            + "\n"
            + "  try {\n"
            + "    observer.observe(div, {subtree: true});\n"
            + "  } catch(e) { logEx(e); }\n"
            + "  try {\n"
            + "    observer.observe(div, {childList: true});\n"
            + "    log('childList');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "  try {\n"
            + "    observer.observe(div, {attributes: true});\n"
            + "    log('attributes');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "  try {\n"
            + "    observer.observe(div, {characterData: true});\n"
            + "    log('characterData');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"old", "new"})
    public void characterData() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var observer = new MutationObserver(function(mutations) {\n"
            + "    mutations.forEach(function(mutation) {\n"
            + "      log(mutation.oldValue);\n"
            + "      log(mutation.target.textContent);\n"
            + "    });\n"
            + "  });\n"
            + "\n"
            + "  observer.observe(div, {\n"
            + "    characterData: true,\n"
            + "    characterDataOldValue: true,\n"
            + "    subtree: true\n"
            + "  });\n"
            + "\n"
            + "  div.firstChild.textContent = 'new';\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Changes of a clone of the observed node are not reported.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"old", "new"})
    public void characterDataClone() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var observer = new MutationObserver(function(mutations) {\n"
            + "    mutations.forEach(function(mutation) {\n"
            + "      log(mutation.oldValue);\n"
            + "      log(mutation.target.textContent);\n"
            + "    });\n"
            + "  });\n"
            + "\n"
            + "  observer.observe(div, {\n"
            + "    characterData: true,\n"
            + "    characterDataOldValue: true,\n"
            + "    subtree: true\n"
            + "  });\n"
            + "\n"
            + "  var clone = div.cloneNode(true);\n"
            + "  clone.firstChild.textContent = 'clone';\n"
            + "  div.firstChild.textContent = 'new';\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "new"})
    public void characterDataNoOldValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var observer = new MutationObserver(function(mutations) {\n"
            + "    mutations.forEach(function(mutation) {\n"
            + "      log(mutation.oldValue);\n"
            + "      log(mutation.target.textContent);\n"
            + "    });\n"
            + "  });\n"
            + "\n"
            + "  observer.observe(div, {\n"
            + "    characterData: true,\n"
            + "    subtree: true\n"
            + "  });\n"
            + "\n"
            + "  div.firstChild.textContent = 'new';\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void characterDataNoSubtree() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var observer = new MutationObserver(function(mutations) {\n"
            + "    mutations.forEach(function(mutation) {\n"
            + "      log(mutation.oldValue);\n"
            + "      log(mutation.target.textContent);\n"
            + "    });\n"
            + "  });\n"
            + "\n"
            + "  observer.observe(div, {\n"
            + "    characterData: true,\n"
            + "    characterDataOldValue: true\n"
            + "  });\n"
            + "\n"
            + "  div.firstChild.textContent = 'new';\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv'>old</div>\n"
            + "</body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"attributes", "ltr"})
    public void attributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var observer = new MutationObserver(function(mutations) {\n"
            + "    mutations.forEach(function(mutation) {\n"
            + "      log(mutation.type);\n"
            + "      log(mutation.oldValue);\n"
            + "    });\n"
            + "  });\n"
            + "\n"
            + "  observer.observe(div, {\n"
            + "    attributes: true,\n"
            + "    attributeFilter: ['dir'],\n"
            + "    attributeOldValue: true\n"
            + "  });\n"
            + "\n"
            + "  div.dir = 'rtl';\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv' dir='ltr'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test case for issue #1811.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"heho", "attributes", "value", "null", "x", "abc",
             "heho", "attributes", "value", "null", "y", "abc"})
    public void attributeValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var config = { attributes: true, childList: true, characterData: true, subtree: true };\n"
            + "    var observer = new MutationObserver(function(mutations) {\n"
            + "      mutations.forEach(function(mutation) {\n"
            + "        log(mutation.type);\n"
            + "        log(mutation.attributeName);\n"
            + "        log(mutation.oldValue);\n"
            + "        log(mutation.target.getAttribute(\"value\"));\n"
            + "        log(mutation.target.value);\n"
            + "      });\n"
            + "    });\n"
            + "    observer.observe(document.getElementById('tester'), config);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='tester' value=''>\n"
            + "  <button id='doAlert' onclick='log(\"heho\");'>DoAlert</button>\n"
            + "  <button id='doIt' "
                        + "onclick='document.getElementById(\"tester\").setAttribute(\"value\", \"x\")'>"
                        + "DoIt</button>\n"
            + "  <button id='doItAgain' "
                        + " onclick='document.getElementById(\"tester\").setAttribute(\"value\", \"y\")'>"
                        + "DoItAgain</button>\n"
            + "</body></html>";
        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("tester")).sendKeys("abc");
        verifyTitle2(driver, ArrayUtils.EMPTY_STRING_ARRAY);

        driver.findElement(By.id("doAlert")).click();
        verifyTitle2(driver, "heho");

        final String[] expected = getExpectedAlerts();
        driver.findElement(By.id("doIt")).click();
        verifyTitle2(driver, Arrays.copyOfRange(expected, 0, 6));

        driver.findElement(By.id("doAlert")).click();
        verifyTitle2(driver, Arrays.copyOfRange(expected, 0, 7));

        driver.findElement(By.id("doItAgain")).click();
        verifyTitle2(driver, expected);
    }

    /**
     * Test case for issue #1811.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"heho", "attributes", "value", "null", "x", "abc", "0", "0",
             "heho", "attributes", "value", "null", "null", "abc", "0", "0"})
    public void attributeValueAddRemove() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var config = { attributes: true, childList: true, characterData: true, subtree: true };\n"
            + "    var observer = new MutationObserver(function(mutations) {\n"
            + "      mutations.forEach(function(mutation) {\n"
            + "        log(mutation.type);\n"
            + "        log(mutation.attributeName);\n"
            + "        log(mutation.oldValue);\n"
            + "        log(mutation.target.getAttribute(\"value\"));\n"
            + "        log(mutation.target.value);\n"
            + "        log(mutation.addedNodes.length);\n"
            + "        log(mutation.removedNodes.length);\n"
            + "      });\n"
            + "    });\n"
            + "    observer.observe(document.getElementById('tester'), config);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='tester'>\n"
            + "  <button id='doAlert' onclick='log(\"heho\");'>DoAlert</button>\n"
            + "  <button id='doIt' "
                        + "onclick='document.getElementById(\"tester\").setAttribute(\"value\", \"x\")'>"
                        + "DoIt</button>\n"
            + "  <button id='doItAgain' "
                        + " onclick='document.getElementById(\"tester\").removeAttribute(\"value\")'>"
                        + "DoItAgain</button>\n"
            + "</body></html>";
        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("tester")).sendKeys("abc");
        verifyTitle2(driver, ArrayUtils.EMPTY_STRING_ARRAY);

        driver.findElement(By.id("doAlert")).click();
        verifyTitle2(driver, "heho");

        final String[] expected = getExpectedAlerts();
        driver.findElement(By.id("doIt")).click();
        verifyTitle2(driver, Arrays.copyOfRange(expected, 0, 8));

        driver.findElement(By.id("doAlert")).click();
        verifyTitle2(driver, Arrays.copyOfRange(expected, 0, 9));

        driver.findElement(By.id("doItAgain")).click();
        verifyTitle2(driver, expected);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("[object HTMLHeadingElement]-attributes")
    @BuggyWebDriver(
            FF = {"[object HTMLInputElement]-attributesn",
                  "[object HTMLInputElement]-attributes",
                  "[object HTMLInputElement]-attributes",
                  "[object HTMLInputElement]-attributes",
                  "[object HTMLHeadingElement]-attributes"},
            FF_ESR = {"[object HTMLInputElement]-attributesn",
                      "[object HTMLInputElement]-attributes",
                      "[object HTMLInputElement]-attributes",
                      "[object HTMLInputElement]-attributes",
                      "[object HTMLHeadingElement]-attributes"})
    public void attributeValue2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "  function makeRed() {\n"
            + "    document.getElementById('headline').setAttribute('style', 'color: red');\n"
            + "  }\n"

            + "  function print(mutation) {\n"
            + "    log(mutation.target + '-' + mutation.type);\n"
            + "  }\n"

            + "  function test() {\n"
            + "    var mobs = new MutationObserver(function(mutations) {\n"
            + "      mutations.forEach(print)\n"
            + "    });\n"

            + "    mobs.observe(document.getElementById('container'), {\n"
            + "      attributes: true,\n"
            + "      childList: true,\n"
            + "      characterData: true,\n"
            + "      subtree: true\n"
            + "    });\n"

            + "    document.addEventListener('beforeunload', function() {\n"
            + "      mobs.disconnect();\n"
            + "    });\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "  <div id='container'>\n"
            + "    <h1 id='headline' style='font-style: italic'>Some headline</h1>\n"
            + "    <input id='id1' type='button' onclick='makeRed()' value='Make Red'>\n"
            + "  </div>\n"
            + LOG_TEXTAREA
            + "</body></html>\n";
        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("id1")).click();

        verifyTextArea2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"before", "after div", "after text", "div observed", "text observed"})
    public void callbackOrder() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var div = document.getElementById('myDiv');\n"
            + "  var divObserver = new MutationObserver(function() {\n"
            + "      log('div observed');\n"
            + "    });\n"
            + "\n"
            + "  divObserver.observe(div, { attributes: true });\n"
            + "\n"
            + "  var text = document.createTextNode('')\n"
            + "  var txtObserver = new MutationObserver(function() {\n"
            + "        log('text observed');\n"
            + "    });\n"
            + "  txtObserver.observe(text, { characterData: true });"
            + "\n"
            + "  log('before');\n"
            + "  div.style = 'background-color: red';\n"
            + "  log('after div');\n"
            + "  text.data = 42;\n"
            + "  log('after text');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv' style='color: green'>old</div>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("Content")
    public void callbackRequiresStackSetup() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>Content</title></head><body><p>content</p></body></html>";

        getMockWebConnection().setResponse(new URL(URL_FIRST, "content.html"), content);

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function test() {\n"
            + "\n"
            + "  var text = document.createTextNode('')\n"
            + "  var txtObserver = new MutationObserver(function() {\n"
            + "        window.location.href = 'content.html'"
            + "    });\n"
            + "  txtObserver.observe(text, { characterData: true });"
            + "\n"
            + "  text.data = 42\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='myDiv' dir='ltr'>old</div>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"[object MutationObserver]", "", "false"},
            CHROME = {"[object MutationObserver]", "[object MutationObserver]", "true"},
            EDGE = {"[object MutationObserver]", "[object MutationObserver]", "true"})
    public void webKitMutationObserver() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var observer = new MutationObserver(function() {});\n"
            + "  var wkObserver = '';\n"
            + "  if (typeof(WebKitMutationObserver) == 'function') {\n"
            + "    wkObserver = new WebKitMutationObserver(function() {});\n"
            + "  }\n"
            + "  log(observer);\n"
            + "  log(wkObserver);\n"
            + "  log(Object.getPrototypeOf(observer) == Object.getPrototypeOf(wkObserver));\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "true 2 title title", "null a true", "0"})
    public void takeRecords() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "var observer = new MutationObserver(function(records) { log('callback ' + names(records)); });\n"
            + "log(observer.takeRecords().length);\n"
            + "observer.observe(d, { attributes: true, attributeOldValue: true });\n"
            + "d.title = 'a';\n"
            + "d.title = 'b';\n"
            + "var records = observer.takeRecords();\n"
            + "log(Array.isArray(records) + ' ' + names(records));\n"
            + "log(records[0].oldValue + ' ' + records[1].oldValue + ' ' + (records[0].target === d));\n"
            + "log(observer.takeRecords().length);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 characterData x", "callback 1 characterData"})
    public void takeRecordsCharacterData() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "var observer = new MutationObserver(function(records) { log('callback ' + names(records)); });\n"
            + "observer.observe(d.firstChild, { characterData: true, characterDataOldValue: true });\n"
            + "d.firstChild.data = 'new';\n"
            + "var records = observer.takeRecords();\n"
            + "log(names(records) + ' ' + records[0].oldValue);\n"
            + "d.firstChild.data = 'newer';\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"end", "3 title lang title", "true true 2"})
    public void recordsDeliveredTogether() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "var observer = new MutationObserver(function(records, o) {\n"
            + "  log(names(records));\n"
            + "  log((this === observer) + ' ' + (o === observer) + ' ' + arguments.length);\n"
            + "});\n"
            + "observer.observe(d, { attributes: true });\n"
            + "d.title = 'a';\n"
            + "d.lang = 'de';\n"
            + "d.title = 'b';\n"
            + "log('end');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "callback 1 lang"})
    public void disconnectRemovesRecords() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "var observer = new MutationObserver(function(records) { log('callback ' + names(records)); });\n"
            + "observer.observe(d, { attributes: true });\n"
            + "d.title = 'a';\n"
            + "observer.disconnect();\n"
            + "log(observer.takeRecords().length);\n"
            + "observer.observe(d, { attributes: true });\n"
            + "d.lang = 'de';\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"end", "promise 1", "o1 1 title", "o2 1 title", "promise 2", "microtask"})
    public void callbackIsMicrotask() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "var observer1 = new MutationObserver(function(records) { log('o1 ' + names(records)); });\n"
            + "var observer2 = new MutationObserver(function(records) { log('o2 ' + names(records)); });\n"
            + "observer1.observe(d, { attributes: true });\n"
            + "observer2.observe(e, { attributes: true });\n"
            + "Promise.resolve().then(function() { log('promise 1'); });\n"
            + "e.title = 'a';\n"
            + "Promise.resolve().then(function() { log('promise 2'); });\n"
            + "d.title = 'a';\n"
            + "queueMicrotask(function() { log('microtask'); });\n"
            + "log('end');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1 title", "2 title lang", "promise", "2 title lang", "promise", "2 title lang", "promise"})
    public void callbackChangesAgain() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "var observer = new MutationObserver(function(records) {\n"
            + "  log(names(records));\n"
            + "  if (d.title.length < 4) {\n"
            + "    d.title += 'x';\n"
            + "    d.lang = 'de';\n"
            + "    Promise.resolve().then(function() { log('promise'); });\n"
            + "  }\n"
            + "});\n"
            + "observer.observe(d, { attributes: true });\n"
            + "d.title = 'a';\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"o1", "onerror", "o2", "promise"})
    public void callbackThrows() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "window.onerror = function() { log('onerror'); return true; };\n"
            + "var observer1 = new MutationObserver(function() { log('o1'); throw new Error('o1'); });\n"
            + "var observer2 = new MutationObserver(function() { log('o2'); });\n"
            + "observer1.observe(d, { attributes: true });\n"
            + "observer2.observe(d, { attributes: true });\n"
            + "d.title = 'a';\n"
            + "Promise.resolve().then(function() { log('promise'); });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener 1", "listener 2", "end", "callback 2 title lang"})
    public void callbackForEventListener() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "var observer = new MutationObserver(function(records) { log('callback ' + names(records)); });\n"
            + "observer.observe(d, { attributes: true });\n"
            + "d.addEventListener('click', function() { d.title = 'a'; log('listener 1'); });\n"
            + "d.addEventListener('click', function() { d.lang = 'de'; log('listener 2'); });\n"
            + "d.click();\n"
            + "log('end');\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"listener 1", "callback 1 title", "listener 2", "callback 1 lang"})
    public void callbackForEventListenerUser() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div id='d'>x</div>\n"
            + "<div id='e'>y</div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var d = document.getElementById('d');\n"
            + "var e = document.getElementById('e');\n"
            + "function names(records) {\n"
            + "  return records.length + ' ' + records.map(function(r) { return r.attributeName || r.type; }).join(' ');\n"
            + "}\n"
            + "var observer = new MutationObserver(function(records) { log('callback ' + names(records)); });\n"
            + "observer.observe(d, { attributes: true });\n"
            + "d.addEventListener('click', function() { d.title = 'a'; log('listener 1'); });\n"
            + "d.addEventListener('click', function() { d.lang = 'de'; log('listener 2'); });\n"
            + "</script></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("d")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }
}
