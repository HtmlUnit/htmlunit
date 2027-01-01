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
package org.htmlunit.html;

import java.io.InputStream;
import java.net.URL;
import java.util.Collections;

import org.apache.commons.io.IOUtils;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.BuggyWebDriver;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Unit tests for {@link HtmlElement}.
 *
 * @author Mike Bowler
 * @author Denis N. Antonioli
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Sudhan Moghe
 * @author Frank Danek
 * @author Ronald Brill
 * @author Lai Quang Duong
 */
public class HtmlElement2Test extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void onpropertychange() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.getElementById('input1').value = 'New Value';\n"
            + "  }\n"
            + "  function handler() {\n"
            + "    log(event.propertyName);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='input1' onpropertychange='handler()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true"})
    public void duplicateId() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var value = document.getElementById('duplicateID').innerHTML;\n"
            + "    log(value.length > 10);\n"
            + "    document.getElementById('duplicateID').style.display = 'block';\n"
            + "    log(value === document.getElementById('duplicateID').innerHTML);\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <fieldset id='duplicateID'><span id='duplicateID'></span></fieldset>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    public void onpropertychange2() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.getElementById('input1').value = 'New Value';\n"
            + "  }\n"
            + "  function handler() {\n"
            + "    log(1);\n"
            + "    document.getElementById('input1').dir='rtl';\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <input id='input1' onpropertychange='handler()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that cloned node attributes have the same initial values, but changes can be made
     * to the clone without affecting the original node, and that the id attribute is treated the
     * same as all the other attributes. See bug #468.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "true", "a", "a", "b", "b", "b", "c"})
    public void clonedNodeAttributes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body id='a' title='b'><script>\n"
            + LOG_TITLE_FUNCTION
            + "var x = document.body.cloneNode(true);\n"
            + "log(document.body == x);\n"
            + "log(document.getElementById('a') == document.body);\n"
            + "log(document.body.id);\n"
            + "log(x.id);\n"
            + "log(document.body.title);\n"
            + "log(x.title);\n"
            + "x.title = 'c';\n"
            + "log(document.body.title);\n"
            + "log(x.title);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test attribute.text and attribute.xml added for XmlElement attributes
     * are undefined for HtmlElement.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "undefined", "undefined"})
    public void textAndXmlUndefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body>\n"
            + "  <input type='text' id='textfield1' onfocus='log(1)'>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    var node = document.getElementById('textfield1');\n"
            + "    log(node.attributes[0].nodeName.length > 0);\n"
            + "    log(node.attributes[0].text);\n"
            + "    log(node.attributes[0].xml);\n"
            + "  </script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    @HtmlUnitNYI(CHROME = "initial\nsomething",
            EDGE = "initial\nsomething",
            FF = "initial\nsomething",
            FF_ESR = "initial\nsomething")
    //TODO: fails because of HTMLElement.getContentEditable doesn't detect DomElement.ATTRIBUTE_VALUE_EMPTY
    // this could be a general attribute issue
    public void contentEditableBody() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body contentEditable><p>initial</p></body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        final WebElement body = driver.findElement(By.xpath("//body"));
        body.clear();
        body.sendKeys("something");
        assertEquals(getExpectedAlerts()[0], body.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    @HtmlUnitNYI(CHROME = "something",
            EDGE = "something",
            FF = "something",
            FF_ESR = "something")
    public void contentEditableTrueBody() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body contentEditable='true'><p>initial</p></body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        final WebElement body = driver.findElement(By.xpath("//body"));
        body.clear();
        body.sendKeys("something");
        assertEquals(getExpectedAlerts()[0], body.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("")
    @HtmlUnitNYI(CHROME = "something",
            EDGE = "something",
            FF = "something",
            FF_ESR = "something")
    public void contentEditablePlaintextBody() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body contentEditable='plaintext-only'><p>initial</p></body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        final WebElement body = driver.findElement(By.xpath("//body"));
        body.clear();
        body.sendKeys("something");
        assertEquals(getExpectedAlerts()[0], body.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("something")
    @HtmlUnitNYI(CHROME = "initialsomething",
            EDGE = "initialsomething",
            FF = "initialsomething",
            FF_ESR = "initialsomething")
    //TODO: fails because of HTMLElement.getContentEditable doesn't detect DomElement.ATTRIBUTE_VALUE_EMPTY
    // this could be a general attribute issue
    public void contentEditableDiv() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body><div id='t' contentEditable><p>initial</p></div></body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        final WebElement body = driver.findElement(By.id("t"));
        body.clear();
        body.sendKeys("something");
        assertEquals(getExpectedAlerts()[0], body.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("something")
    public void contentEditableTrueDiv() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body><div id='t' contentEditable='true'><p>initial</p></div></body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        final WebElement div = driver.findElement(By.id("t"));
        div.clear();
        div.sendKeys("something");
        assertEquals(getExpectedAlerts()[0], div.getText());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("something")
    public void contentEditablePlaintextDiv() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body><div id='t' contentEditable='plaintext-only'><p>initial</p></div></body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        final WebElement div = driver.findElement(By.id("t"));
        div.clear();
        div.sendKeys("something");
        assertEquals(getExpectedAlerts()[0], div.getText());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    // to test this manually you have to use an english keyboard layout
    @Alerts("down: 16,0 down: 49,0 press: 33,33 up: 49,0 up: 16,0"
            + " down: 16,0 down: 220,0 press: 124,124 up: 220,0 up: 16,0")
    //https://github.com/SeleniumHQ/selenium/issues/639
    @BuggyWebDriver(FF_ESR = "down: 49,0 press: 33,33 up: 49,0 down: 220,0 press: 124,124 up: 220,0",
                FF = "down: 49,0 press: 33,33 up: 49,0 down: 220,0 press: 124,124 up: 220,0")
    public void shiftKeys() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function appendMessage(message) {\n"
            + "    document.getElementById('result').innerHTML += message + ' ';\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body >\n"
            + "  <input id='input1' onkeyup=\"appendMessage('up: ' + event.keyCode + ',' + event.charCode)\" "
            + "onkeypress=\"appendMessage('press: ' + event.keyCode + ',' + event.charCode)\" "
            + "onkeydown=\"appendMessage('down: ' + event.keyCode + ',' + event.charCode)\"><br>\n"
            + "<p id='result'></p>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement input = driver.findElement(By.id("input1"));
        final WebElement result = driver.findElement(By.id("result"));
        input.sendKeys("!|");
        assertEquals(getExpectedAlerts()[0], result.getText());
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts(DEFAULT = "[object HTMLInputElement] [object HTMLBodyElement]",
            CHROME = "[object HTMLInputElement] onblur onfocusout [object HTMLBodyElement]",
            EDGE = "[object HTMLInputElement] onblur onfocusout [object HTMLBodyElement]")
    public void removeActiveElement() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "<script>\n"
                + "function test() {\n"
                + "  var elem = document.getElementById('text1');\n"
                + "  elem.focus();\n"
                + "  document.title += ' ' + document.activeElement;\n"
                + "  elem.parentNode.removeChild(elem);\n"
                + "  document.title += ' ' + document.activeElement;\n"
                + "}\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "<form name='form1'>\n"
                + "  <input id='text1' onblur='document.title += \" onblur\"' "
                        + "onfocusout='document.title += \" onfocusout\"'>\n"
                + "</form>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts(DEFAULT = "[object HTMLInputElement] [object HTMLBodyElement]",
            CHROME = "[object HTMLInputElement] onblur1 onfocusout1 [object HTMLBodyElement]",
            EDGE = "[object HTMLInputElement] onblur1 onfocusout1 [object HTMLBodyElement]")
    public void removeParentOfActiveElement() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "<form name='form1'>\n"
                + "  <div id='parent'>\n"
                + "    <input id='text1' onblur='document.title += \" onblur1\"' "
                                + "onfocusout='document.title += \" onfocusout1\"'>\n"
                + "    <input id='text2' onblur='document.title += \" onblur2\"' "
                                + "onfocusout='document.title += \" onfocusout2\"'>\n"
                + "  </div>\n"
                + "</form>\n"
                + "<script>\n"
                + "  var elem = document.getElementById('text1');\n"
                + "  elem.focus();\n"
                + "  document.title += ' ' + document.activeElement;\n"

                + "  var elem = document.getElementById('parent');\n"
                + "  elem.parentNode.removeChild(elem);\n"
                + "  document.title += ' ' + document.activeElement;\n"
                + "</script>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * The focused element is a grandchild of the removed element.
     *
     * @throws Exception on test failure
     */
    @Test
    @Alerts(DEFAULT = "[object HTMLInputElement] [object HTMLBodyElement]",
            CHROME = "[object HTMLInputElement] onblur onfocusout [object HTMLBodyElement]",
            EDGE = "[object HTMLInputElement] onblur onfocusout [object HTMLBodyElement]")
    public void removeGrandparentOfActiveElement() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "<div id='grandparent'><form name='form1'><div>\n"
                + "  <input id='text1' onblur='document.title += \" onblur\"' "
                                + "onfocusout='document.title += \" onfocusout\"'>\n"
                + "</div></form></div>\n"
                + "<script>\n"
                + "  document.getElementById('text1').focus();\n"
                + "  document.title += ' ' + document.activeElement;\n"
                + "  var elem = document.getElementById('grandparent');\n"
                + "  elem.parentNode.removeChild(elem);\n"
                + "  document.title += ' ' + document.activeElement;\n"
                + "</script>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * Setting innerHTML removes the focused element; the blur/focusout handlers (Chrome/Edge)
     * are called before the children are removed (the form of the button is still there).
     *
     * @throws Exception on test failure
     */
    @Test
    @Alerts(DEFAULT = "BUTTON BODY",
            CHROME = "BUTTON blur:true:f focusout:true:f BODY",
            EDGE = "BUTTON blur:true:f focusout:true:f BODY")
    public void innerHtmlRemovesActiveElement() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "<div id='wa'><form id='f'></form><button id='b' form='f' type='button'>b</button></div>\n"
                + "<script>\n"
                + "  var b = document.getElementById('b');\n"
                + "  ['blur', 'focusout'].forEach(function(t) {\n"
                + "    b.addEventListener(t, function(e) {\n"
                + "      document.title += ' ' + t + ':' + document.contains(e.target) + ':' + (e.target.form ? e.target.form.id : null);\n"
                + "    });\n"
                + "  });\n"
                + "  b.focus();\n"
                + "  document.title = document.activeElement.nodeName;\n"
                + "  document.getElementById('wa').innerHTML = '';\n"
                + "  document.title += ' ' + document.activeElement.nodeName;\n"
                + "</script>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * Setting textContent removes the focused element.
     *
     * @throws Exception on test failure
     */
    @Test
    @Alerts(DEFAULT = "INPUT BODY",
            CHROME = "INPUT blur:true BODY",
            EDGE = "INPUT blur:true BODY")
    public void textContentRemovesActiveElement() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "<div id='wa'><span>x</span><div><input id='i'></div></div>\n"
                + "<script>\n"
                + "  var i = document.getElementById('i');\n"
                + "  i.addEventListener('blur', function(e) {\n"
                + "    document.title += ' blur:' + document.contains(e.target);\n"
                + "  });\n"
                + "  i.focus();\n"
                + "  document.title = document.activeElement.nodeName;\n"
                + "  document.getElementById('wa').textContent = '';\n"
                + "  document.title += ' ' + document.activeElement.nodeName;\n"
                + "</script>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * Another nasty trick from one of these trackers.
     *
     * @throws Exception on test failure
     */
    @Test
    @Alerts({"before appendChild;after appendChild;image onload;after removeChild;", "2"})
    public void addRemove() throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("testfiles/tiny-jpg.img")) {
            final byte[] directBytes = IOUtils.toByteArray(is);
            final URL urlImage = new URL(URL_FIRST, "img.jpg");
            getMockWebConnection().setResponse(urlImage, directBytes, 200, "ok", "image/jpg", Collections.emptyList());
        }

        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "<script>\n"
                + "function test() {\n"
                + "  var elem = document.createElement('img');\n"
                + "  elem.setAttribute('alt', '');\n"
                + "  elem.setAttribute('src', 'img.jpg');\n"
                + "  elem.style.display = 'none';\n"
                + "  elem.onload = function() {\n"
                + "      document.title += 'image onload;';"
                + "      document.body.removeChild(elem);\n"
                + "      document.title += 'after removeChild;';"
                + "    }\n"
                + "  document.title += 'before appendChild;';"
                + "  document.body.appendChild(elem);\n"
                + "  document.title += 'after appendChild;';"
                + "}\n"
                + "</script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "</body></html>";

        final int count = getMockWebConnection().getRequestCount();
        final WebDriver driver = getWebDriver();
        if (driver instanceof HtmlUnitDriver) {
            ((HtmlUnitDriver) driver).setDownloadImages(true);
        }
        loadPage2(html);

        assertTitle(driver, getExpectedAlerts()[0]);
        assertEquals(Integer.parseInt(getExpectedAlerts()[1]), getMockWebConnection().getRequestCount() - count);
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    public void keyPressEventWhenPreventsDefault() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "  <input id='suppress' onkeydown='event.preventDefault()' onkeypress='alert(\"press\")'>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("suppress")).sendKeys("s");
        verifyAlerts(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception on test failure
     */
    @Test
    @Alerts("press")
    public void keyUpEventWhenPreventsDefault() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "  <input id='suppress' onkeydown='event.preventDefault()' onkeyup='alert(\"press\")'>\n"
                + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("suppress")).sendKeys("s");
        verifyAlerts(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object HTMLHtmlElement]", "null"})
    public void detach() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var xhr = new XMLHttpRequest();\n"
            + "    xhr.onload = function () {\n"
            + "        var xml = xhr.responseXML;\n"
            + "        log(xml.documentElement);\n"
            + "        xml.removeChild(xml.firstChild);\n"
            + "        log(xml.documentElement);\n"
            + "    }\n"
            + "    xhr.open('GET', '" + URL_SECOND + "');\n"
            + "    xhr.send();\n"
            + "  }\n"
            + "</script></head><body onload='test()'>\n"
            + "</body></html>\n";

        final String xml = "<html xmlns=\"http://www.w3.org/1999/xhtml\"></html>";
        getMockWebConnection().setResponse(URL_SECOND, xml, MimeType.APPLICATION_XML);
        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("Hello-world")
    public void typeAtEndOfEditableDiv() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function test() {\n"
            + "    alert(document.getElementById('myInput').value);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body>\n"
            + "  <input id='myButton' type='button' onclick='test()'>\n"
            + "  <div id='myInput' contenteditable='true'>Hello</div>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement div = driver.findElement(By.id("myInput"));
        div.sendKeys("-world");

        assertEquals(getExpectedAlerts()[0], div.getText());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("Hello-world")
    @BuggyWebDriver(FF = "Hello\n-world",
            FF_ESR = "Hello\n-world")
    public void typeAtEndOfEditableDivWithParagraphInside() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "  function test() {\n"
            + "    alert(document.getElementById('myInput').value);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body>\n"
            + "  <input id='myButton' type='button' onclick='test()'>\n"
            + "  <div id='myInput' contenteditable='true'><p>Hello</p></div>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement div = driver.findElement(By.id("myInput"));
        div.sendKeys("-world");

        assertEquals(getExpectedAlerts()[0], div.getText());
    }


    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"bottom", "bottom", "bottom", "", "bottom", "bottom"})
    public void setGetStyle() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var d = document.createElement('div');\n"
            + "    d.style.verticalAlign = 'bottom';\n"
            + "    log(d.style.getPropertyValue('vertical-align'));\n"

            + "    d = document.getElementById('style-already-set');\n"
            + "    log(d.style.getPropertyValue('vertical-align'));\n"
            + "    document.body.removeChild(d);\n"
            + "    log(d.style.getPropertyValue('vertical-align'));\n"

            + "    d = document.getElementById('style-unset');\n"
            + "    log(d.style.getPropertyValue('vertical-align'));\n"
            + "    d.style.verticalAlign = 'bottom';\n"
            + "    log(d.style.getPropertyValue('vertical-align'));\n"
            + "    document.body.removeChild(d);\n"
            + "    log(d.style.getPropertyValue('vertical-align'));\n"

            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <div id='style-already-set' style='vertical-align: bottom'></div>\n"
            + "  <div id='style-unset'></div>"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("input[object HTMLInputElement]")
    public void typeFiresInputEvent() throws Exception {
        typeFiresInputEvent("text", "a");
        typeFiresInputEvent("tel", "a");
        typeFiresInputEvent("number", "1");
        typeFiresInputEvent("search", "1");
        typeFiresInputEvent("password", "7");
        typeFiresInputEvent("email", "x");
        typeFiresInputEvent("url", "h");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("input[object HTMLInputElement]")
    @HtmlUnitNYI(
            CHROME = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                      "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            EDGE = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                  "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF_ESR = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                      "input[object HTMLInputElement]", "input[object HTMLInputElement]"})
    public void typeFiresInputEventDate() throws Exception {
        // date and time are a bit tricky they only trigger if the input is correct
        typeFiresInputEvent("date", "01026");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("input[object HTMLInputElement]")
    @HtmlUnitNYI(
            CHROME = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                      "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            EDGE = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF_ESR = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"})
    public void typeFiresInputEventTime() throws Exception {
        typeFiresInputEvent("time", "1122PM");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"input[object HTMLInputElement]", "input[object HTMLInputElement]"})
    public void typeFiresInputEventEachKey() throws Exception {
        typeFiresInputEvent("text", "ab");
        typeFiresInputEvent("tel", "a1");
        typeFiresInputEvent("number", "12");
        typeFiresInputEvent("search", "1a");
        typeFiresInputEvent("password", "7x");
        typeFiresInputEvent("email", "xy");
        typeFiresInputEvent("url", "ht");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = {"input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF = "input[object HTMLInputElement]",
            FF_ESR = "input[object HTMLInputElement]")
    @HtmlUnitNYI(
            CHROME = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                      "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            EDGE = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF_ESR = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"})
    public void typeFiresInputEventEachKeyDate() throws Exception {
        typeFiresInputEvent("date", "010268");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("input[object HTMLInputElement]")
    @HtmlUnitNYI(
            CHROME = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                      "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            EDGE = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"},
            FF_ESR = {"input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]",
                    "input[object HTMLInputElement]", "input[object HTMLInputElement]", "input[object HTMLInputElement]"})
    public void typeFiresInputEventEachKeyTime() throws Exception {
        typeFiresInputEvent("time", "1122PM");
    }

    /**
     * @throws Exception if an error occurs
     */
    private void typeFiresInputEvent(String type, final String value) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<input type='" + type + "' id='t'>\n"
            + "<script>\n"
            + "  document.getElementById('t').addEventListener('input', function(e) {\n"
            + "    log('input' + e.target);\n"
            + "  });\n"
            + "</script>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        final WebElement div = driver.findElement(By.id("t"));
        div.sendKeys(value);
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void typeOnFocus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "<form>\n"
            + "  <input type='text' id='textfield1' onfocus='alert(1)'>\n"
            + "</form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("textfield1")).sendKeys("a");

        verifyAlerts(driver, getExpectedAlerts());
    }
}
