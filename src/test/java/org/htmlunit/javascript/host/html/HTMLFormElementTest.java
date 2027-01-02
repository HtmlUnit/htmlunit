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
package org.htmlunit.javascript.host.html;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_16;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.net.URL;
import java.time.Duration;

import org.apache.commons.lang3.StringUtils;
import org.htmlunit.FormEncodingType;
import org.htmlunit.HttpHeader;
import org.htmlunit.MockWebConnection;
import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;

/**
 * Tests for {@link HTMLFormElement}.
 *
 * @author Mike Bowler
 * @author David K. Taylor
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 * @author Lai Quang Duong
 */
public class HTMLFormElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"16", "button1", "button2", "checkbox1", "fileupload1", "hidden1",
             "radio1", "radio1",
             "select1", "select2", "password1", "reset1",
             "reset2", "submit1", "submit2", "textInput1", "textarea1"})
    public void elementsAccessor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.form1.length);\n"
            + "  for (var i = 0; i < document.form1.length; i++) {\n"
            + "    var element = document.form1.elements[i];\n"
            + "    if (element.type != 'radio' && element != document.form1[element.name]) {\n"
            + "      log('name index not working for ' + element.name);\n"
            + "    }\n"
            + "    log(element.name);\n"
            + "  }\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='button' name='button1' />\n"
            + "  <button type='button' name='button2'>button2</button>\n"
            + "  <input type='checkbox' name='checkbox1' />\n"
            + "  <input type='file' name='fileupload1' />\n"
            + "  <input type='hidden' name='hidden1' />\n"
            + "  <input type='radio' name='radio1' value='1' />\n"
            + "  <input type='radio' name='radio1' value='2' />\n"
            + "  <select name='select1'>\n"
            + "    <option>foo</option>\n"
            + "  </select>\n"
            + "  <select multiple='multiple' name='select2'>\n"
            + "    <option>foo</option>\n"
            + "  </select>\n"
            + "  <input type='password' name='password1' />\n"
            + "  <input type='reset' name='reset1' />\n"
            + "  <button type='reset' name='reset2'>reset2</button>\n"
            + "  <input type='submit' name='submit1' />\n"
            + "  <button type='submit' name='submit2'>submit2</button>\n"
            + "  <input type='text' name='textInput1' />\n"
            + "  <textarea name='textarea1'>foo</textarea>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined"})
    public void elementsAccessorOutOfBound() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.form1[-1]);\n"
            + "  log(document.form1[2]);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<form name='form1'>\n"
            + "  <input type='button' name='button1'/>\n"
            + "  <input type='submit' name='submit1'/>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "textInput1", "button1", "textInput3"})
    public void elementsAccessorFormAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.form1.length);\n"
            + "  for (var i = 0; i < document.form1.length; i++) {\n"
            + "    var element = document.form1.elements[i];\n"
            + "    log(element.name);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"

            + "<input type='text' name='textInput1' form='myForm'/>\n"
            + "<input type='text' name='textInput2' form='form1'/>\n"

            + "<form id='myForm' name='form1'>\n"
            + "  <input type='button' name='button1' />\n"
            + "</form>\n"

            + "<input type='text' name='textInput3' form='myForm'/>\n"
            + "<input type='text' name='textInput4' form='form1'/>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-false",
             "undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-false"})
    public void formAccessorOwnPropertyDescriptor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  let desc = Object.getOwnPropertyDescriptor(document.form1, 'buttonId');\n"
            + "  log(desc.get + '/' + desc.set);\n"
            + "  log(typeof desc.value + '/' + desc.value);\n"
            + "  log('W-' + desc.writable);\n"
            + "  log('C-' + desc.configurable);\n"
            + "  log('E-' + desc.enumerable);\n"

            + "  desc = Object.getOwnPropertyDescriptor(document.form1, 'buttonName');\n"
            + "  log(desc.get + '/' + desc.set);\n"
            + "  log(typeof desc.value + '/' + desc.value);\n"
            + "  log('W-' + desc.writable);\n"
            + "  log('C-' + desc.configurable);\n"
            + "  log('E-' + desc.enumerable);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"

            + "<form id='myForm' name='form1'>\n"
            + "  <input type='button' name='buttonName' id='buttonId' />\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-true",
                       "undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-true"},
            FF = {"undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-false",
                  "undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-false"},
            FF_ESR = {"undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-false",
                      "undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-false"})
    @HtmlUnitNYI(
            FF = {"undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-true",
                  "undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-true"},
            FF_ESR = {"undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-true",
                      "undefined/undefined", "object/[object HTMLInputElement]", "W-false", "C-true", "E-true"})
    public void elementsAccessorOwnPropertyDescriptor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  let desc = Object.getOwnPropertyDescriptor(document.form1.elements, 'buttonId');\n"
            + "  log(desc.get + '/' + desc.set);\n"
            + "  log(typeof desc.value + '/' + desc.value);\n"
            + "  log('W-' + desc.writable);\n"
            + "  log('C-' + desc.configurable);\n"
            + "  log('E-' + desc.enumerable);\n"

            + "  desc = Object.getOwnPropertyDescriptor(document.form1.elements, 'buttonName');\n"
            + "  log(desc.get + '/' + desc.set);\n"
            + "  log(typeof desc.value + '/' + desc.value);\n"
            + "  log('W-' + desc.writable);\n"
            + "  log('C-' + desc.configurable);\n"
            + "  log('E-' + desc.enumerable);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"

            + "<form id='myForm' name='form1'>\n"
            + "  <input type='button' name='buttonName' id='buttonId' />\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"3", "1", "2", "3"})
    public void radioButtonArray() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var radioArray = document.form1['radio1'];\n"
            + "  log(radioArray.length);\n"
            + "  for (var i = 0; i < radioArray.length; i++) {\n"
            + "    var element = radioArray[i];\n"
            + "    log(element.value);\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='radio' name='radio1' value='1'/>\n"
            + "  <input type='radio' name='radio1' value='2'/>\n"
            + "  <input type='radio' name='radio1' value='3'/>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * If there is only one radio button with a specified name then that radio
     * button will be returned for the name, not an array of radio buttons. Test
     * this.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void radioButton_OnlyOne() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.form1['radio1'].value);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='radio' name='radio1' value='1'/>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"http://foo.com/", "mailto:me@bar.com", "mailto:me@bar.com"})
    public void actionProperty() throws Exception {
        doTestProperty("action", "action", "http://foo.com/", "mailto:me@bar.com");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"myForm", "testForm", "testForm"})
    public void nameProperty() throws Exception {
        doTestProperty("name", "name", "myForm", "testForm");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void defaultEnctype() throws Exception {
        enctype(null);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void emptyEnctype() throws Exception {
        enctype("");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void blankEnctype() throws Exception {
        enctype(" ");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void unknownEnctype() throws Exception {
        enctype("unknown");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void urlencodedEnctype() throws Exception {
        enctype("application/x-www-form-urlencoded");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("multipart/form-data")
    public void multipartEnctype() throws Exception {
        enctype("multipart/form-data");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("text/plain")
    public void plainEnctype() throws Exception {
        enctype("text/plain");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void xmlEnctype() throws Exception {
        enctype("text/xml");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void jsonEnctype() throws Exception {
        enctype("application/json");
    }

    private void enctype(final String encoding) throws Exception {
        String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.forms[0].encoding);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<form name='testForm'";
        if (null != encoding) {
            html = html + " enctype='" + encoding + "'";
        }
        html = html + ">\n"
            + "    <input type='submit' name='submit1'/>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded"})
    public void jsDefaultEnctype() throws Exception {
        jsEnctype(null);
        jsEncoding(null);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded"})
    public void jsEmptyEnctype() throws Exception {
        jsEnctype("");
        jsEncoding("");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded"})
    public void jsBlankEnctype() throws Exception {
        jsEnctype(" ");
        jsEncoding(" ");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded"})
    public void jsUnknownEnctype() throws Exception {
        jsEnctype("unknown");
        jsEncoding("unknown");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded"})
    public void jsUrlencodedEnctype() throws Exception {
        jsEnctype("application/x-www-form-urlencoded");
        jsEncoding("application/x-www-form-urlencoded");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"multipart/form-data", "multipart/form-data", "multipart/form-data"})
    public void jsMultipartEnctype() throws Exception {
        jsEnctype("multipart/form-data");
        jsEncoding("multipart/form-data");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "text/plain", "text/plain"})
    public void jsPlainEnctype() throws Exception {
        jsEnctype("text/plain");
        jsEncoding("text/plain");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded"})
    public void jsXmlEnctype() throws Exception {
        jsEnctype("text/xml");
        jsEncoding("text/xml");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded",
             "application/x-www-form-urlencoded"})
    public void jsJsonEnctype() throws Exception {
        jsEnctype("application/json");
        jsEncoding("application/json");
    }

    private void jsEnctype(final String enctype) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "  function doTest() {\n"
            + "    try {\n"
            + "      document.forms[0].enctype = '" + enctype + "';\n"
            + "      log(document.forms[0].enctype);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(document.forms[0].encoding);\n"
            + "  }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form id='testForm' name='testForm' method='post' action = 'page2.html'>\n"
            + "    <input type='submit' name='submit1' />\n"
            + "  </form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("<html><title>Response</title></html>");

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[0], getExpectedAlerts()[1]);

        driver.findElement(By.name("submit1")).click();
        sleepRealBrowser(400);

        assertTitle(driver, "Response");
        String headerValue = getMockWebConnection().getLastWebRequest().getAdditionalHeaders()
            .get(HttpHeader.CONTENT_TYPE);

        if (headerValue.startsWith(FormEncodingType.MULTIPART.getName())) {
            // Can't test equality for multipart/form-data as it will have the form:
            // multipart/form-data; boundary=---------------------------42937861433140731107235900
            headerValue = StringUtils.substringBefore(headerValue, ";");
            assertEquals(getExpectedAlerts()[2], headerValue);
        }
        else {
            assertEquals(getExpectedAlerts()[2], headerValue);
        }
    }

    private void jsEncoding(final String encoding) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "  function doTest() {\n"
            + "    try {\n"
            + "      document.forms[0].encoding = '" + encoding + "';\n"
            + "      log(document.forms[0].encoding);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "    log(document.forms[0].enctype);\n"
            + "  }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form id='testForm' name='testForm' method='post' action = 'page2.html'>\n"
            + "    <input type='submit' name='submit1' />\n"
            + "  </form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("<html><title>Response</title></html>");

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[0], getExpectedAlerts()[1]);

        driver.findElement(By.name("submit1")).click();
        sleepRealBrowser(400);

        assertTitle(driver, "Response");
        String headerValue = getMockWebConnection().getLastWebRequest().getAdditionalHeaders()
            .get(HttpHeader.CONTENT_TYPE);
        if (headerValue.startsWith(FormEncodingType.MULTIPART.getName())) {
            // Can't test equality for multipart/form-data as it will have the form:
            // multipart/form-data; boundary=---------------------------42937861433140731107235900
            headerValue = StringUtils.substringBefore(headerValue, ";");
            assertEquals(getExpectedAlerts()[2], headerValue);
        }
        else {
            assertEquals(getExpectedAlerts()[2], headerValue);
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"multipart/form-data", "application/x-www-form-urlencoded", "application/x-www-form-urlencoded"})
    public void encodingProperty() throws Exception {
        doTestProperty("encoding", "enctype", "multipart/form-data", "application/x-www-form-urlencoded");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "application/x-www-form-urlencoded", "newEncoding"})
    public void encodingProperty_textPlain() throws Exception {
        doTestProperty("encoding", "enctype", MimeType.TEXT_PLAIN, "newEncoding");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded", "application/x-www-form-urlencoded", "newEncoding"})
    public void encodingProperty_dummyValues() throws Exception {
        doTestProperty("encoding", "enctype", "myEncoding", "newEncoding");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"get", "post", "post"})
    public void methodProperty() throws Exception {
        doTestProperty("method", "method", "get", "post");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"_top", "_parent", "_parent"})
    public void targetProperty() throws Exception {
        doTestProperty("target", "target", "_top", "_parent");
    }

    private void doTestProperty(final String jsProperty, final String htmlProperty,
            final String oldValue, final String newValue) throws Exception {

        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.forms[0]." + jsProperty + ");\n"
            + "  try {\n"
            + "    document.forms[0]." + jsProperty + "='" + newValue + "';\n"
            + "    log(document.forms[0]." + jsProperty + ");\n"
            + "    log(document.forms[0].getAttribute('" + htmlProperty + "'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form " + htmlProperty + "='" + oldValue + "'>\n"
            + "  <input type='button' name='button1' />\n"
            + "</form>\n"
            + "</body></html>";

        final WebDriver wd = loadPageVerifyTitle2(html);

        final WebElement form = wd.findElement(By.xpath("//form"));
        if (wd instanceof HtmlUnitDriver && getExpectedAlerts().length >= 3) {
            // form.getAttribute("enctype") returns form.getAttribute("encoding") with the FF driver. Bug or feature?
            assertEquals(getExpectedAlerts()[2], form.getAttribute(htmlProperty));
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"id2", "foo"})
    public void inputNamedId() throws Exception {
        doTestInputWithName("id");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"action2", "foo"})
    public void inputNamedAction() throws Exception {
        doTestInputWithName("action");
    }

    private void doTestInputWithName(final String name) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function go() {\n"
            + "  log(document.simple_form." + name + ".value);\n"
            + "  document.simple_form." + name + ".value = 'foo';\n"
            + "  log(document.simple_form." + name + ".value);\n"
            + "}</script></head>\n"
            + "<body onload='go()'>\n"
            + "<p>hello world</p>\n"
            + "<form action='login.jsp' name='simple_form'>\n"
            + "  <input name='" + name + "' type='hidden' value='" + name + "2'>\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test that used to blow up on page load.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("value = 2")
    public void accessingRadioButtonArrayByName_Regression() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head>\n"
            + "<body><form name='whatsnew'>\n"
            + "<input type='radio' name='second' value='1'>\n"
            + "<input type='radio' name='second' value='2' checked>\n"
            + "</form><script>\n"
            + LOG_TITLE_FUNCTION
            + "clickAction();\n"
            + "function clickAction() {\n"
            + "  var value = -1;\n"
            + "  radios = document.forms['whatsnew'].elements['second'];\n"
            + "  for (var i = 0; i < radios.length; i++){\n"
            + "    if (radios[i].checked == true) {\n"
            + "      value = radios[i].value;\n"
            + "      break;\n"
            + "    }\n"
            + "  }\n"
            + "  log('value = ' + value);\n"
            + "}\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test for a bug that appeared when visiting mail.yahoo.com. Setting the value of one input
     * seems to blow away the other input. Also tests that the form input collection does not get
     * cached before the document is finished loading.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo")
    public void findInputWithoutTypeDefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>" + LOG_TITLE_FUNCTION + "</script>\n"
            + "</head>\n"
            + "<body onload='log(document.simple_form.login.value);'>\n"
            + "<p>hello world</p><table><tr><td>\n"
            + "<form action='login.jsp' name='simple_form'>\n"
            + "  <input name='msg' type='hidden' value='0'>\n"
            + "  <script>document.simple_form.msg.value = 1</script>\n"
            + "  <input name='login' size='17' value='foo'>\n"
            + "</form></td></tr></table>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test form.length - This method does not count the type=image
     * input tags.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void length() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.form1.length);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<form name='form1'>\n"
            + "  <input type='radio' name='radio1' value='1'/>\n"
            + "  <input type='image' src='foo' value='1'/>\n"
            + "  <input type='submit' name='submit1' value='1'/>\n"
            + "</form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("button1")
    public void get() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.form1[0].name);\n"
            + "}\n"
            + "</script></head><body onload='doTest()'>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1'>\n"
            + "  <input type='button' name='button1' />\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Test that the elements collection is live.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "1", "true"})
    public void elementsLive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<form name='myForm'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var oElements = document.myForm.elements;\n"
            + "log(oElements.length);\n"
            + "</script>\n"
            + "<input type='text' name='foo'/>\n"
            + "<script>\n"
            + "log(oElements.length);\n"
            + "log(document.myForm.elements.length);\n"
            + "log(oElements == document.myForm.elements);\n"
            + "</script>\n"
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "[object HTMLInputElement]/txt"})
    public void elementsInputImage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<form name='myForm'>\n"
            + "  <input type='text' name='foo' id='txt'/>\n"
            + "  <input type='image' name='fooo' id='img'/>\n"
            + "</form>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var oElements = document.myForm.elements;\n"
            + "log(oElements.length);\n"
            + "log(oElements[0] + '/' + oElements[0].id);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("0")
    public void elementsImage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<form name='myForm'>\n"
            + "  <img name='foo' id='txt'>\n"
            + "</form>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var oElements = document.myForm.elements;\n"
            + "log(oElements.length);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "[object HTMLOutputElement]"})
    public void elementsOutput() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<form name='myForm'>\n"
            + "  <output name='result'>60</output>\n"
            + "</form>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var oElements = document.myForm.elements;\n"
            + "log(oElements.length);\n"
            + "log(oElements[0]);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "[object HTMLFieldSetElement]", "[object HTMLInputElement]"})
    public void elementsFieldSet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<form name='myForm'>\n"
            + "  <fieldset id='fs'>\n"
            + "    <legend>Legend</legend>\n"
            + "    <input type='text' name='foo'/>\n"
            + "  </fieldset>\n"
            + "</form>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var oElements = document.myForm.elements;\n"
            + "log(oElements.length);\n"
            + "log(oElements[0]);\n"
            + "log(oElements[1]);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "[object HTMLFieldSetElement]", "[object HTMLInputElement]"})
    public void elementsFieldSetEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<form name='myForm'>\n"
            + "  <fieldset id='fs'>\n"
            + "  </fieldset>\n"
            + "  <input type='text' name='foo'/>\n"
            + "</form>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var oElements = document.myForm.elements;\n"
            + "log(oElements.length);\n"
            + "log(oElements[0]);\n"
            + "log(oElements[1]);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"4", "[object HTMLFieldSetElement]/fs_outer",
             "[object HTMLInputElement]/foo",
             "[object HTMLFieldSetElement]/fs_inner",
             "[object HTMLInputElement]/fooo"})
    public void elementsFieldSetInsideFieldSet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body>\n"
            + "<form name='myForm'>\n"
            + "  <fieldset id='fs_outer'>\n"
            + "    <legend>Legend</legend>\n"
            + "    <input type='text' name='foo' id='foo'/>\n"

            + "    <fieldset id='fs_inner'>\n"
            + "      <input type='text' name='fooo' id='fooo'/>\n"
            + "    </fieldset>\n"
            + "  </fieldset>\n"
            + "</form>\n"

            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var oElements = document.myForm.elements;\n"
            + "log(oElements.length);\n"
            + "log(oElements[0] + '/' + oElements[0].id);\n"
            + "log(oElements[1] + '/' + oElements[1].id);\n"
            + "log(oElements[2] + '/' + oElements[2].id);\n"
            + "log(oElements[3] + '/' + oElements[3].id);\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§foo.html")
    public void getFormFromFormsById() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>" + LOG_TITLE_FUNCTION + "</script>\n"
            + "</head>\n"
            + "<body onload=\"log(document.forms['myForm'].action)\">\n"
            + "<form id='myForm' action='foo.html'>\n"
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void action() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>" + LOG_TITLE_FUNCTION + "</script>\n"
            + "</head>\n"
            + "<body onload=\"log(document.forms['myForm'].action)\">\n"
            + "<form id='myForm'>\n"
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void actionEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>" + LOG_TITLE_FUNCTION + "</script>\n"
            + "</head>\n"
            + "<body onload=\"log(document.forms['myForm'].action)\">\n"
            + "<form id='myForm' action=''>\n"
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("§§URL§§")
    public void actionBlank() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>" + LOG_TITLE_FUNCTION + "</script>\n"
            + "</head>\n"
            + "<body onload=\"log(document.forms['myForm'].action)\">\n"
            + "<form id='myForm' action='  '>\n"
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        expandExpectedAlertsVariables(URL_FIRST);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("text")
    public void getFieldNamedLikeForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>" + LOG_TITLE_FUNCTION + "</script>\n"
            + "</head>\n"
            + "<body onload='log(document.login.login.type)'>\n"
            + "<form name='login' action='foo.html'>\n"
            + "<input name='login' type='text'>\n"
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Verifies that document.myForm.submit returns a field name submit or the submit function
     * depending on the sort of the field named submit.
     * @throws Exception if the test fails
     */
    @Test
    public void fieldNamedSubmit() throws Exception {
        fieldNamedSubmit("<input type='text' name='submit'>\n", "INPUT");
        fieldNamedSubmit("<input type='password' name='submit'>\n", "INPUT");
        fieldNamedSubmit("<input type='submit' name='submit'>\n", "INPUT");
        fieldNamedSubmit("<input type='radio' name='submit'>\n", "INPUT");
        fieldNamedSubmit("<input type='checkbox' name='submit'>\n", "INPUT");
        fieldNamedSubmit("<input type='button' name='submit'>\n", "INPUT");
        fieldNamedSubmit("<button type='submit' name='submit'>\n", "BUTTON");
        fieldNamedSubmit("<textarea name='submit'></textarea>\n", "TEXTAREA");
        fieldNamedSubmit("<select name='submit'></select>\n", "SELECT");

        fieldNamedSubmit("<input type='image' name='submit'>\n", "function");
        fieldNamedSubmit("<input type='IMAGE' name='submit'>\n", "function");
        fieldNamedSubmit("<input type='IMAGE' name='submit'>\n", "function");

        fieldNamedSubmit("<fieldset name='submit'><legend>Legend</legend></fieldset>\n", "FIELDSET");

        fieldNamedSubmit("<object name='submit'></object>\n", "OBJECT");

        fieldNamedSubmit("<output name='submit'></output>\n", "OUTPUT");

        fieldNamedSubmit("<img name='submit'>\n", "IMG");
    }

    /**
     * @param htmlSnippet the HTML to embed in the test
     * @param expected the expected alert
     * @throws Exception if the test fails
     */
    private void fieldNamedSubmit(final String htmlSnippet, final String expected) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  if (document.login.submit.tagName)\n"
            + "    log(document.login.submit.tagName);\n"
            + "  else"
            + "    log('function');\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "<form name='login' action='foo.html'>\n"
            + htmlSnippet
            + "</form>\n"
            + "</body>\n"
            + "</html>";

        setExpectedAlerts(expected);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"before", "2", "undefined"})
    public void fieldFoundWithId() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(IRForm.IRText.value);\n"
            + "  log(IRForm.myField.length);\n"
            + "  log(IRForm.myDiv);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form name='IRForm' action='#'>\n"
            + "    <input type='text' id='IRText' value='before'/>\n"
            + "    <input type='image' name='myField' src='foo.gif'/>\n"
            + "    <input type='image' id='myField' src='foo.gif'/>\n"
            + "    <input type='text' name='myField'/>\n"
            + "    <input type='text' id='myField'/>\n"
            + "    <div id='myDiv'>oooo</div>\n"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLInputElement]", "[object HTMLInputElement]"})
    public void fieldFoundWithIdByReference() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(IRForm.IRText);\n"
            + "  log(IRForm.myField);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form name='IRForm' id='testForm' action='#'>\n"
            + "  </form>\n"
            + "  <input type='text' id='IRText' value='abc' form='testForm' />\n"
            + "  <input type='text' id='myField' value='xy' form='testForm'/>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"INPUT", "idImg1", "img2", "true"})
    public void nonFieldChildFound() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var oForm = document.testForm;\n"
            + "  log(oForm.img.tagName);\n"
            + "  log(oForm.img1.id);\n"
            + "  log(oForm.img2.id);\n"
            + "  log(oForm.testSpan == undefined);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form name='testForm' action='foo'>\n"
            + "    <input type='text' id='img' value='before'/>\n"
            + "    <img name='img' id='idImg' src='foo.png'/>\n"
            + "    <img name='img1' id='idImg1' src='foo.png'/>\n"
            + "    <img id='img2' src='foo.png'/>\n"
            + "    <span id='testSpan'>foo</span>\n"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse("Error: not found", 404, "Not Found", MimeType.TEXT_HTML);

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLImageElement]", "[object HTMLImageElement]"})
    public void findImageWhenNotDirectChild() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  log(document.fmLogin.myImgName);\n"
            + "  log(document.fmLogin.myImgId);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='fmLogin' action='doLogin' method='POST'>\n"
            + "    <div>\n"
            + "      <img name='myImgName' src='somewhere'>\n"
            + "      <img id='myImgId' src='somewhere'>\n"
            + "    <div/>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * This test shows a problem in current implementation of host object with visible constructors
     * used to retrieve JS object associated to a particular DOM node. The general problem needs
     * later.
     * @throws Exception if the test fails
     */
    @Test
    public void formIsNotAConstructor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "var Form = {};\n"
            + "function test() {\n"
            + "  document.getElementById('formId');\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='formId' name='formName'>\n"
            + "    <input type='text' name='field1' value='barney'>\n"
            + "    <input type='submit'>\n"
            + "</body>\n"
            + "</html>";
        loadPageWithAlerts2(html);
    }

    /**
     * Test that the form from the right page is returned after browsing.
     * Regression test for
     * http://sourceforge.net/p/htmlunit/bugs/417/
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"page 1: formPage1", "page 2: formPage2"})
    public void formAccessAfterBrowsing() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + "function test() {\n"
            + "  window.name = 'page 1: ' + document.forms[0].name;\n"
            + "  document.location = 'page2.html';\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form name='formPage1' action='foo'>\n"
            + "</form>\n"
            + "</body></html>";
        final String secondContent = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  log(window.name);\n"
            + "  log('page 2: ' + document.forms[0].name);\n"
            + "}\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "<form name='formPage2' action='foo'>\n"
            + "</form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(secondContent);
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function handler() {}", "null", "null"})
    public void onsubmitNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function handler() {}\n"
            + "  function test() {\n"
            + "    var form = document.getElementById('myForm');\n"
            + "    form.onsubmit = handler;\n"
            + "    log(String(form.onsubmit).replace(/\\n/g, ''));\n"
            + "    form.onsubmit = null;\n"
            + "    log(form.onsubmit);\n"
            + "    try {\n"
            + "      form.onsubmit = undefined;\n"
            + "      log(form.onsubmit);\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script>\n"
            + "<body onload=test()>\n"
            + "  <form id='myForm'></form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"page1.html", "page2.html", "page1.html", "page1.html"})
    public void changeFormActionAfterSubmit() throws Exception {
        final String[] expectedFiles = getExpectedAlerts();
        setExpectedAlerts();

        changeFormActionAfterSubmit("input type='button' value='Test'", expectedFiles[0]);
        changeFormActionAfterSubmit("input type='submit' value='Test'", expectedFiles[1]);
        changeFormActionAfterSubmit("input type='text' value='Test'", expectedFiles[2]);
        changeFormActionAfterSubmit("div", expectedFiles[3]);
    }

    private void changeFormActionAfterSubmit(final String clickable, final String expectedFile) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script type='text/javascript'>\n"
            + "    function submitForm() {\n"
            + "      document.myForm.submit();\n"
            + "      document.myForm.action = 'page2.html';\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body>\n"
            + "  <form action='page1.html' name='myForm'>\n"
            + "    <" + clickable + " id='x' onclick='submitForm();'>foo\n"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        getMockWebConnection().setDefaultResponse("");
        final WebDriver driver = loadPageWithAlerts2(html);
        driver.findElement(By.id("x")).click();
        sleepRealBrowser(400);

        assertEquals(URL_FIRST + expectedFile, driver.getCurrentUrl().replaceAll("\\?", ""));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void item() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      try {\n"
            + "        log(document.forms['myForm'].item('myRadio').type);\n"
            + "      } catch(e) { logEx(e) }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form action='page1.html' name='myForm'>\n"
            + "    <input type='radio' name='myRadio'>\n"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void item_many() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      try {\n"
            + "        log(document.forms['myForm'].item('myRadio').length);\n"
            + "      } catch(e) { logEx(e) }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form action='page1.html' name='myForm'>\n"
            + "    <input type='radio' name='myRadio'>\n"
            + "    <input type='radio' name='myRadio'>\n"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void item_many_subindex() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      try {\n"
            + "        log(document.forms['myForm'].item('myRadio', 1).id);\n"
            + "      } catch(e) { logEx(e) }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form action='page1.html' name='myForm'>\n"
            + "    <input type='radio' name='myRadio' id='radio1'>\n"
            + "    <input type='radio' name='myRadio' id='radio2'>\n"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void item_integer() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      try {\n"
            + "        log(document.forms['myForm'].item(1).id);\n"
            + "      } catch(e) { logEx(e) }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form action='page1.html' name='myForm'>\n"
            + "    <input type='radio' name='myRadio' id='radio1'>\n"
            + "    <input type='radio' name='myRadio' id='radio2'>\n"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Call to form.submit() should capture the request to be done but the request itself should
     * be first done after the script execution... and only if it is still valid.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"page4.html?f1=v1&f2=v2", "page4.html?f1=v1&f2=v2", "page3.html?f1=v1", "page3.html?f1=v1"})
    public void changesAfterCallToSubmit() throws Exception {
        final String[] expectedUrlSuffixes = getExpectedAlerts();
        setExpectedAlerts();

        changesAfterCallToSubmit("inputSubmitReturnTrue", expectedUrlSuffixes[0]);
        changesAfterCallToSubmit("inputSubmitVoid", expectedUrlSuffixes[1]);

        changesAfterCallToSubmit("inputSubmitReturnFalse", expectedUrlSuffixes[2]);
        changesAfterCallToSubmit("link", expectedUrlSuffixes[3]);
    }

    private void changesAfterCallToSubmit(final String id, final String expectedUrlSuffix) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function submitForm() {\n"
            + "  var f = document.forms[0];\n"
            + "  f.action = 'page3.html';\n"
            + "\n"
            + "  var h = document.createElement('input');\n"
            + "  h.name = 'f1';\n"
            + "  h.value = 'v1';\n"
            + "  f.appendChild(h);\n"
            + "\n"
            + "  f.submit();\n"
            + "\n"
            + "  f.action = 'page4.html';\n"
            + "  var h = document.createElement('input');\n"
            + "  h.name = 'f2';\n"
            + "  h.value = 'v2';\n"
            + "  f.appendChild(h);\n"
            + "  return false;\n"
            + "}\n"
            + "</script></head><body>\n"
            + "<form action='page1.html' name='myForm'>\n"
            + "  <input type='submit' id='inputSubmitReturnTrue' value='With on click on the button, return true' "
            + "onclick='submitForm(); return true'>\n"
            + "  <input type='submit' id='inputSubmitReturnFalse' value='With on click on the button, return false' "
            + "onclick='submitForm(); return false'>\n"
            + "  <input type='submit' id='inputSubmitVoid' value='With on click on the button, no return' "
            + "onclick='submitForm();'>\n"
            + "  <a id='link' href='#'  onclick='return submitForm()'><input type='submit' "
            + "value='With on click on the link'></a>\n"
            + "</form></body></html>";

        getMockWebConnection().setDefaultResponse("");
        final WebDriver wd = loadPageWithAlerts2(html);
        wd.findElement(By.id(id)).click();
        sleepRealBrowser(400);

        assertEquals(URL_FIRST + expectedUrlSuffix, wd.getCurrentUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("2")
    public void submit_twice() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + "  function test() {\n"
            + "    var f = document.forms[0];\n"
            + "    f.submit();\n"
            + "    f.submit();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form action='page1.html' name='myForm'>\n"
            + "    <input name='myField' value='some value'>\n"
            + "  </form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        assertEquals(Integer.parseInt(getExpectedAlerts()[0]), () -> getMockWebConnection().getRequestCount(), Duration.ofMillis(100));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void targetChangedAfterSubmitCall() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function test() {\n"
            + "  var f = document.forms[0];\n"
            + "  f.submit();\n"
            + "  f.target = 'foo2';\n"
            + "}\n"
            + "</script></head><body>\n"
            + "<form action='page1.html' name='myForm' target='foo1'>\n"
            + "  <input name='myField' value='some value'>\n"
            + "</form>\n"
            + "<div id='clickMe' onclick='test()'>click me</div></body></html>";

        getMockWebConnection().setDefaultResponse("<html><head>"
                + "<script>document.title = 'Name: ' + window.name</script></head></html>");
        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("clickMe")).click();

        assertThrows(NoSuchWindowException.class, () -> driver.switchTo().window("foo2"), "Window foo2 found");
        driver.switchTo().window("foo1");
        assertTitle(driver, "Name: foo1");
    }

    /**
     * Verify Content-Type header sent with form submission.
     * @throws Exception if the test fails
     */
    @Test
    public void enctypeGet() throws Exception {
        // for GET, no Content-Type header should be sent
        enctypeTest(false, null, "get", null);
        enctypeTest(false, "", "get", null);
        enctypeTest(false, "application/x-www-form-urlencoded", "get", null);
        enctypeTest(false, "multipart/form-data", "get", null);
        enctypeTest(false, MimeType.TEXT_PLAIN, "get", null);

        enctypeTest(true, null, "get", null);
        enctypeTest(true, "", "get", null);
        enctypeTest(true, "application/x-www-form-urlencoded", "get", null);
        enctypeTest(true, "multipart/form-data", "get", null);
        enctypeTest(true, MimeType.TEXT_PLAIN, "get", null);
    }

    /**
     * Verify Content-Type header sent with form submission.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded",
                "application/x-www-form-urlencoded",
                "application/x-www-form-urlencoded",
                "multipart/form-data",
                "text/plain"})
    public void enctypePost() throws Exception {
        enctypeTest(false, null, "post", getExpectedAlerts()[0]);
        enctypeTest(false, "", "post", getExpectedAlerts()[1]);
        enctypeTest(false, "application/x-www-form-urlencoded", "post", getExpectedAlerts()[2]);
        enctypeTest(false, "multipart/form-data", "post", getExpectedAlerts()[3]);
        enctypeTest(false, MimeType.TEXT_PLAIN, "post", getExpectedAlerts()[4]);

        enctypeTest(true, null, "post", getExpectedAlerts()[0]);
        enctypeTest(true, "", "post", getExpectedAlerts()[1]);
        enctypeTest(true, "application/x-www-form-urlencoded", "post", getExpectedAlerts()[2]);
        enctypeTest(true, "multipart/form-data", "post", getExpectedAlerts()[3]);
        enctypeTest(true, MimeType.TEXT_PLAIN, "post", getExpectedAlerts()[4]);
    }

    /**
     * Regression test for bug
     * <a href="http://sf.net/suppor/tracker.php?aid=2860721">2860721</a>: incorrect enctype form attribute
     * should be ignored.
     * @throws Exception if the test fails
     */
    @Test
    public void enctype_incorrect() throws Exception {
        enctypeTest(false, MimeType.TEXT_HTML, "post", "application/x-www-form-urlencoded");
        enctypeTest(false, MimeType.TEXT_HTML, "get", null);

        enctypeTest(true, MimeType.TEXT_HTML, "post", "application/x-www-form-urlencoded");
        enctypeTest(true, MimeType.TEXT_HTML, "get", null);

        enctypeTest(false, MimeType.TEXT_XML, "post", "application/x-www-form-urlencoded");
        enctypeTest(false, MimeType.TEXT_XML, "get", null);

        enctypeTest(true, MimeType.TEXT_XML, "post", "application/x-www-form-urlencoded");
        enctypeTest(true, MimeType.TEXT_XML, "get", null);

        enctypeTest(false, MimeType.APPLICATION_JSON, "post", "application/x-www-form-urlencoded");
        enctypeTest(false, MimeType.APPLICATION_JSON, "get", null);

        enctypeTest(true, MimeType.APPLICATION_JSON, "post", "application/x-www-form-urlencoded");
        enctypeTest(true, MimeType.APPLICATION_JSON, "get", null);
    }

    private void enctypeTest(final boolean html5, final String enctype,
                    final String method, final String expectedCntType) throws Exception {
        String html = "";
        if (html5) {
            html += DOCTYPE_HTML;
        }
        html += "<html><head><script>\n"
            + "function test() {\n"
            + "  var f = document.forms[0];\n"
            + "  f.submit();\n"
            + "}\n"
            + "</script></head><body onload='test()'>\n"
            + "<form action='foo.html' ";
        if (enctype != null) {
            html += "enctype='" + enctype + "' ";
        }
        html += "method='" + method + "'>\n"
            + "  <input name='myField' value='some value'>\n"
            + "</form></body></html>";

        getMockWebConnection().setDefaultResponse("<html><title>Response</title></html>");
        final WebDriver driver = loadPage2(html);
        assertTitle(driver, "Response");
        String headerValue = getMockWebConnection().getLastWebRequest().getAdditionalHeaders()
            .get(HttpHeader.CONTENT_TYPE);
        if (headerValue != null && headerValue.startsWith(FormEncodingType.MULTIPART.getName())) {
            // Can't test equality for multipart/form-data as it will have the form:
            // multipart/form-data; boundary=---------------------------42937861433140731107235900
            headerValue = StringUtils.substringBefore(headerValue, ";");
            assertEquals(expectedCntType, headerValue);
        }
        else {
            assertEquals(expectedCntType, headerValue);
        }
    }

    /**
     * Verify the default value of enctype for a newly created form element.
     * A similar test is used by jQuery-1.9.1 in its "feature support" detection.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void enctype_defaultValue_html5() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "log(document.createElement('form').enctype);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception in case of error
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void enctype_defaultValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "log(document.createElement('form').enctype);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Ensure that Multipart form text fields are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    public void submitMultipartTextFieldWithRightEncoding() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body onload='document.forms[0].submit()'>\n"
            + "<form action='foo.html' enctype='multipart/form-data' method='post'>\n"
            + "  <input name='myField' value='éèê\u00e4\u00f6\u00fc'>\n"
            + "</form></body></html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);
        Thread.sleep(100);

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        final String expected = "Content-Disposition: form-data; name=\"myField\"\r\n"
            + "\r\n"
            + "éèê\u00e4\u00f6\u00fc";

        assertTrue("Body: " + body, body.contains(expected));
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("application/x-www-form-urlencoded")
    public void submitUrlEncodedEmptyForm() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='application/x-www-form-urlencoded' method='post'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        assertEquals(0, getMockWebConnection().getLastWebRequest().getRequestParameters().size());
        assertNull(getMockWebConnection().getLastWebRequest().getRequestBody());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded", "myField=abcDEF"})
    public void submitUrlEncodedAsciiText() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='application/x-www-form-urlencoded' method='post'>\n"
                + "    <input name='myField' value='abcDEF'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        assertEquals(getExpectedAlerts()[1], getMockWebConnection().getLastWebRequest().getRequestParameters().get(0).toString());
        assertNull(getMockWebConnection().getLastWebRequest().getRequestBody());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded", "my\tFie ld = a b\tc \t"})
    public void submitUrlEncodedSpecialChars() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='application/x-www-form-urlencoded' method='post'>\n"
                + "    <input name='my\tFie ld ' value=' a b\tc \t'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        assertEquals(getExpectedAlerts()[1], getMockWebConnection().getLastWebRequest().getRequestParameters().get(0).toString());
        assertNull(getMockWebConnection().getLastWebRequest().getRequestBody());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded", "myField=éèê\u00e4\u00f6\u00fc"})
    public void submitUrlEncodedUnicode() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='application/x-www-form-urlencoded' method='post'>\n"
                + "    <input name='myField' value='éèê\u00e4\u00f6\u00fc'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html, URL_FIRST, "text/html;charset=UTF-8", UTF_8, null);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        assertEquals(getExpectedAlerts()[1], getMockWebConnection().getLastWebRequest().getRequestParameters().get(0).toString());
        assertNull(getMockWebConnection().getLastWebRequest().getRequestBody());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded", "myField=HtmlUnit \u043B\u0189"})
    public void submitUrlEncodedUnicodeUTF8() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='application/x-www-form-urlencoded' method='post'>\n"
                + "    <input name='myField' value='HtmlUnit \u043B\u0189'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html, URL_FIRST, "text/html;charset=UTF-8", UTF_8, null);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        assertEquals(getExpectedAlerts()[1], getMockWebConnection().getLastWebRequest().getRequestParameters().get(0).toString());
        assertNull(getMockWebConnection().getLastWebRequest().getRequestBody());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded", "myField=HtmlUnit \u043B\u0189"})
    public void submitUrlEncodedUnicodeUTF16() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='application/x-www-form-urlencoded' method='post'>\n"
                + "    <input name='myField' value='HtmlUnit \u043B\u0189'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html, URL_FIRST, "text/html;charset=UTF-16", UTF_16, null);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        assertEquals(getExpectedAlerts()[1], getMockWebConnection().getLastWebRequest().getRequestParameters().get(0).toString());
        assertNull(getMockWebConnection().getLastWebRequest().getRequestBody());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"application/x-www-form-urlencoded", "myFile=htmlunit-test", ".txt"})
    public void submitUrlEncodedFile() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "  <form action='foo.html' enctype='application/x-www-form-urlencoded' method='post'>\n"
                + "    <input type='file' id='f' name='myFile'>\n"
                + "    <input id='clickMe' type='submit' value='Click Me'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");

        final WebDriver driver = loadPage2(html);

        final File tmpFile = File.createTempFile("htmlunit-test", ".txt");
        try {
            final String path = tmpFile.getAbsolutePath();
            driver.findElement(By.id("f")).sendKeys(path);
            driver.findElement(By.id("clickMe")).click();
            sleepRealBrowser(400);
        }
        finally {
            assertTrue(tmpFile.delete());
        }

        final String headerContentType = getMockWebConnection().getLastWebRequest().getAdditionalHeaders()
                .get(HttpHeader.CONTENT_TYPE);
        assertEquals(getExpectedAlerts()[0], headerContentType);

        final String body = getMockWebConnection().getLastWebRequest()
                .getRequestParameters().get(0).toString();
        assertTrue(body, body.startsWith(getExpectedAlerts()[1]));
        assertTrue(body, body.endsWith(getExpectedAlerts()[2]));
        assertNull(getMockWebConnection().getLastWebRequest().getRequestBody());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("text/plain")
    public void submitPlainTextEmptyForm() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' method='post'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertNull(body);
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "myField=abcDEF\r\n"})
    public void submitPlainTextAsciiText() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' method='post'>\n"
                + "    <input name='myField' value='abcDEF'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals(getExpectedAlerts()[1], body);
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "my\tField = abcDEF \t\r\n"})
    public void submitPlainTextSpecialChars() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' method='post'>\n"
                + "    <input name='my\tField ' value=' ab\rcD\nEF \t'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals(getExpectedAlerts()[1], body);
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "myField=éèê\u00e4\u00f6\u00fc\u00a9\r\n"})
    public void submitPlainTextUnicode() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' method='post'>\n"
                + "    <input name='myField' value='éèê\u00e4\u00f6\u00fc\u00a9'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals(getExpectedAlerts()[1], body);
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "myField=éèê\u00e4\u00f6\u00fc\u00a9?\r\n"})
    public void submitPlainTextISO_8859_1() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' method='post'>\n"
                + "    <input name='myField' value='éèê\u00e4\u00f6\u00fc\u00a9\u05d4'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html, URL_FIRST, "text/html;charset=ISO-8859-1", ISO_8859_1, null);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals(getExpectedAlerts()[1], body);
        assertNull(getMockWebConnection().getLastWebRequest().getCharset());
    }


    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "myField=Ã©Ã¨ÃªÃ¤Ã¶Ã¼Â©?\r\n"})
    public void submitPlainTextISO_8859_1_AcceptCharsetUtf8() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' accept-charset='utf8' method='post'>\n"
                + "    <input name='myField' value='éèê\u00e4\u00f6\u00fc\u00a9\u05d4'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html, URL_FIRST, "text/html;charset=ISO-8859-1", ISO_8859_1, null);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals(getExpectedAlerts()[1], body);
        assertNull(getMockWebConnection().getLastWebRequest().getCharset());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "myField=HtmlUnit \u00D0\u00BB\u00C6\u0089\r\n"})
    public void submitPlainTextUnicodeUTF8() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' method='post'>\n"
                + "    <input name='myField' value='HtmlUnit \u043B\u0189'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html, URL_FIRST, "text/html;charset=UTF-8", UTF_8, null);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals(getExpectedAlerts()[1], body);
        assertNull(getMockWebConnection().getLastWebRequest().getCharset());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "myField=HtmlUnit \u00D0\u00BB\u00C6\u0089\r\n"})
    public void submitPlainTextUnicodeUTF16() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' method='post'>\n"
                + "    <input name='myField' value='HtmlUnit \u043B\u0189'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html, URL_FIRST, "text/html;charset=UTF-16", UTF_16, null);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals(getExpectedAlerts()[1], body);
        assertNull(getMockWebConnection().getLastWebRequest().getCharset());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "myField=HtmlUnit \u00D0\u00BB\u00C6\u0089\r\n"})
    public void submitPlainTextUnicodeUTF16AcceptCharsetUtf8() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body onload='document.forms[0].submit()'>\n"
                + "  <form action='foo.html' enctype='text/plain' accept-charset='utf8' method='post'>\n"
                + "    <input name='myField' value='HtmlUnit \u043B\u0189'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");
        loadPage2(html, URL_FIRST, "text/html;charset=UTF-16", UTF_16, null);

        assertEquals(getExpectedAlerts()[0],
                () -> getMockWebConnection().getLastWebRequest().getAdditionalHeaders().get(HttpHeader.CONTENT_TYPE),
                Duration.ofMillis(100));

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertEquals(getExpectedAlerts()[1], body);
        assertNull(getMockWebConnection().getLastWebRequest().getCharset());
    }

    /**
     * Ensure that text/plain form parameters are correctly encoded.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"text/plain", "myFile=htmlunit-test", ".txt\r\n"})
    public void submitPlainTextFile() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<body>\n"
                + "  <form action='foo.html' enctype='text/plain' method='post'>\n"
                + "    <input type='file' id='f' name='myFile'>\n"
                + "    <input id='clickMe' type='submit' value='Click Me'>\n"
                + "  </form>\n"
                + "</body>\n"
                + "</html>";

        getMockWebConnection().setDefaultResponse("");

        final WebDriver driver = loadPage2(html);

        final File tmpFile = File.createTempFile("htmlunit-test", ".txt");
        try {
            final String path = tmpFile.getAbsolutePath();
            driver.findElement(By.id("f")).sendKeys(path);
            driver.findElement(By.id("clickMe")).click();
            sleepRealBrowser(400);
        }
        finally {
            assertTrue(tmpFile.delete());
        }

        final String headerContentType = getMockWebConnection().getLastWebRequest().getAdditionalHeaders()
                .get(HttpHeader.CONTENT_TYPE);
        assertEquals(getExpectedAlerts()[0], headerContentType);

        final String body = getMockWebConnection().getLastWebRequest().getRequestBody();
        assertTrue(body, body.startsWith(getExpectedAlerts()[1]));
        assertTrue(body, body.endsWith(getExpectedAlerts()[2]));
    }

    /**
     * Failed as of HtmlUnit-2.7-SNAPSHOT 01.12.2009 as the '#' from the
     * link together with the fact that submission occurs to the same url
     * let HtmlUnit think that it as just navigation to an anchor.
     * @throws Exception if the test fails
     */
    @Test
    public void submitToSameUrlFromLinkOnclick_post() throws Exception {
        submitToSameUrlFromLinkOnclick("post");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void submitToSameUrlFromLinkOnclick_get() throws Exception {
        submitToSameUrlFromLinkOnclick("get");
    }

    private void submitToSameUrlFromLinkOnclick(final String method) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>foo</title></head><body>\n"
            + "<form id='form1' method='" + method + "'>\n"
            + "<input name='foo'>\n"
            + "<a href='#' onclick='document.forms[0].submit()' id='clickMe'>submit it</a>\n"
            + "</form></body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("clickMe")).click();
        driver.findElement(By.id("clickMe")).click(); // a second time to be sure to have same resulting Url
        sleepRealBrowser(400);

        assertEquals(3, getMockWebConnection().getRequestCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "foo4?foo=", "script4.js"})
    @HtmlUnitNYI(CHROME = {"", "foo0?foo=", "foo1?foo=", "foo2?foo=", "foo3?foo=", "foo4?foo=", "script4.js"},
            EDGE = {"", "foo0?foo=", "foo1?foo=", "foo2?foo=", "foo3?foo=", "foo4?foo=", "script4.js"},
            FF = {"", "foo0?foo=", "foo1?foo=", "foo2?foo=", "foo3?foo=", "foo4?foo=", "script4.js"},
            FF_ESR = {"", "foo0?foo=", "foo1?foo=", "foo2?foo=", "foo3?foo=", "foo4?foo=", "script4.js"})
    public void submitTriggersRequestNotParsed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + "function test() {\n"
            + "  var f = document.forms[0];\n"
            + "  for (var i = 0; i < 5; i++) {\n"
            + "    f.action = 'foo' + i;\n"
            + "    f.submit();\n"
            + "  }\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form>\n"
            + "    <input name='foo'>\n"
            + "  </form>\n"
            + "</body></html>";

        final MockWebConnection connection = getMockWebConnection();
        for (int i = 0; i < 5; i++) {
            final String htmlX = DOCTYPE_HTML
                + "<html><head>\n"
                + "<title>Page " + i + "</title>\n"
                + "<script src='script" + i + ".js'></script>\n"
                + "<script>alert('page" + i + "');</script>\n"
                + "</head></html>";
            connection.setResponse(new URL(URL_FIRST, "foo" + i), htmlX);
            connection.setResponse(new URL(URL_FIRST, "script" + i + ".js"), "", MimeType.TEXT_JAVASCRIPT);
        }
        final String[] expectedRequests = getExpectedAlerts();

        setExpectedAlerts("page4");
        final WebDriver driver = loadPageWithAlerts2(html); // forces to wait, what is needed for FFdriver

        // NB: comparing the sequence order here is not 100% safe with a real browser
        assertEquals(expectedRequests, getMockWebConnection().getRequestedUrls(URL_FIRST));

        assertTitle(driver, "Page 4");
    }

    /**
     * When the name of a form field changes... it is still reachable through the original name!
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLInputElement]", "undefined",
             "[object HTMLInputElement]", "[object HTMLInputElement]",
             "[object HTMLInputElement]", "[object HTMLInputElement]", "[object HTMLInputElement]"})
    public void accessByNameAfterNameChangeInput() throws Exception {
        accessByNameAfterNameChange("<input name='originalName'>");
    }

    /**
     * When the name of a form field changes... it is still reachable through the original name!
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined"})
    public void accessByNameAfterNameChangeInputImage() throws Exception {
        accessByNameAfterNameChange("<input type='image' name='originalName'>");
    }

    /**
     * When the name of a form field changes... it is still reachable through the original name!
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLButtonElement]", "undefined",
             "[object HTMLButtonElement]", "[object HTMLButtonElement]",
             "[object HTMLButtonElement]", "[object HTMLButtonElement]", "[object HTMLButtonElement]"})
    public void accessByNameAfterNameChangeButton() throws Exception {
        accessByNameAfterNameChange("<button name='originalName'>btn</button>");
    }

    /**
     * When the name of a form field changes... it is still reachable through the original name!
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLOutputElement]", "undefined",
             "[object HTMLOutputElement]", "[object HTMLOutputElement]",
             "[object HTMLOutputElement]", "[object HTMLOutputElement]", "[object HTMLOutputElement]"})
    public void accessByNameAfterNameChangeOutput() throws Exception {
        accessByNameAfterNameChange("<output name='originalName'>4711</output>");
    }

    /**
     * When the name of a form field changes... it is still reachable through the original name!
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLTextAreaElement]", "undefined",
             "[object HTMLTextAreaElement]", "[object HTMLTextAreaElement]",
             "[object HTMLTextAreaElement]", "[object HTMLTextAreaElement]", "[object HTMLTextAreaElement]"})
    public void accessByNameAfterNameChangeTextarea() throws Exception {
        accessByNameAfterNameChange("<textarea name='originalName'>foo</textarea>");
    }

    /**
     * When the name of a form field changes... it is still reachable through the original name!
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLSelectElement]", "undefined",
             "[object HTMLSelectElement]", "[object HTMLSelectElement]",
             "[object HTMLSelectElement]", "[object HTMLSelectElement]", "[object HTMLSelectElement]"})
    public void accessByNameAfterNameChangeSelect() throws Exception {
        accessByNameAfterNameChange("<select name='originalName'><option>foo</option></select>");
    }

    /**
     * When the name of a form field changes... it is still reachable through the original name!
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLFieldSetElement]", "undefined",
             "[object HTMLFieldSetElement]", "[object HTMLFieldSetElement]",
             "[object HTMLFieldSetElement]", "[object HTMLFieldSetElement]", "[object HTMLFieldSetElement]"})
    public void accessByNameAfterNameChangeFieldSet() throws Exception {
        accessByNameAfterNameChange("<fieldset name='originalName'><legend>Legend</legend></fieldset>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "false", "foobar", "true",
             "undefined", "undefined", "foobar"})
    public void formNamedPropertyInput() throws Exception {
        formNamedProperty("<input name='foo'>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "false", "foobar", "true",
             "undefined", "undefined", "foobar"})
    public void formNamedPropertyButton() throws Exception {
        formNamedProperty("<button name='foo'>btn</button>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "false", "foobar", "true",
             "undefined", "undefined", "foobar"})
    public void formNamedPropertyTextarea() throws Exception {
        formNamedProperty("<textarea name='foo'></textarea>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "false", "foobar", "true",
             "undefined", "undefined", "foobar"})
    public void formNamedPropertyOutput() throws Exception {
        formNamedProperty("<output name='foo'></output>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "false", "foobar", "true",
             "undefined", "undefined", "foobar"})
    public void formNamedPropertyFieldset() throws Exception {
        formNamedProperty("<fieldset name='foo'></fieldset>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "false", "foobar", "true",
             "undefined", "undefined", "foobar"})
    public void formNamedPropertySelect() throws Exception {
        formNamedProperty("<select name='foo'></select>");
    }

    private void formNamedProperty(final String htmlElement) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.getElementById('f');\n"
            + "  var f2 = document.getElementById('f2');\n"

            // changing name via form.elements.xyz does NOT register in past names map
            + "  f.elements.foo.name = 'bar';\n"
            + "  log(f.foo && f.foo.name);\n" // undefined
            + "  log(f.bar === f.foo);\n" // false

            // changing name via form.xyz DOES register in past names map
            + "  f.bar.name = 'foobar';\n"
            + "  log(f.bar.name);\n" // foobar
            + "  log(f.bar === f.foobar);\n" // true

            // move element to f2 — past names map on f should be invalidated
            + "  f2.appendChild(f.foobar);\n"
            + "  log(f.foobar);\n" // undefined
            + "  log(f.bar);\n" // undefined
            + "  log(f2.foobar.name);\n" // foobar
            + "}\n"
            + "</script></head>\n"
            + "<body onload='doTest()'>\n"
            + "<form id='f'>\n"
            + htmlElement + "\n"
            + "</form>\n"
            + "<form id='f2'></form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    private void accessByNameAfterNameChange(final String htmlElement) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function go() {\n"
            + "  log(document.simple_form.originalName);\n"
            + "  log(document.simple_form.newName);\n"

            + "  var field = document.simple_form.originalName;\n"
            + "  if (field === undefined) return;\n"

            + "  field.name = 'newName';\n"
            + "  log(document.simple_form.originalName);\n"
            + "  log(document.simple_form.newName);\n"

            + "  field.name = 'brandNewName';\n"
            + "  log(document.simple_form.originalName);\n"
            + "  log(document.simple_form.newName);\n"
            + "  log(document.simple_form.brandNewName);\n"
            + "}\n"
            + "</script></head>\n"
            + "<body onload='go()'>\n"
            + "<form name='simple_form'>\n"
            + htmlElement + "\n"
            + "</form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Regression test for Bug #1083: lost children should be accessible per name from HTMLFormElement.elements.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object HTMLInputElement]", "[object HTMLInputElement]"})
    public void lostChildrenFromElements() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<div><form name='form1' >\n"
            + "</div>\n"
            + "<input name='b'/>\n"
            + "</form><script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(document.form1['b']);\n"
            + "  log(document.form1.elements['b']);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("function")
    public void onchangeHandler() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "function test() {\n"
            + "  var form = document.getElementsByTagName('form')[0];\n"
            + "  log(typeof form.onchange);\n"
            + "}\n"
            + "</script></head><body onload='test()'>\n"
            + "<form onchange='cat=true'></form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "in listener",
            FF = {"in listener", "page2 loaded"},
            FF_ESR = {"in listener", "page2 loaded"})
    public void dispatchEventSubmitTriggersHandlers() throws Exception {
        dispatchEventSubmit(false);
    }

    /**
     * A canceled submit event does not submit the form.
     *
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"in listener", "false"})
    public void dispatchEventSubmitCanceled() throws Exception {
        dispatchEventSubmit(true);
    }

    private void dispatchEventSubmit(final boolean cancel) throws Exception {
        // log to the window name, this survives the navigation to the second page
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_WINDOW_NAME_FUNCTION
            + "</script>\n"
            + "</head>\n"
            + "<body>\n"
            + "<form action='" + URL_SECOND + "' id='theForm'><span id='foo'/></form>\n"
            + "<script>\n"
            + "function listener(e) {\n"
            + "  log('in listener');\n"
            + (cancel ? "  e.preventDefault();\n" : "")
            + "}\n"
            + "try {\n"
            + "  document.forms[0].addEventListener('submit', listener, true);\n"
            + "  var e = document.createEvent('HTMLEvents');\n"
            + "  e.initEvent('submit', true, " + cancel + ");\n"
            + "  var result = document.getElementById('theForm').dispatchEvent(e);\n"
            + (cancel ? "  log(result);\n" : "")
            + "} catch(e) { logEx(e); }\n"
            + "</script></body></html>";

        final String page2 = DOCTYPE_HTML
            + "<html><body><script>window.top.name += 'page2 loaded\\u00a7';</script></body></html>";
        getMockWebConnection().setResponse(URL_SECOND, page2);

        final WebDriver driver = loadPage2(html);
        verifyWindowName2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * Verifies that the event object is correctly made available.
     * Regression test for http://sourceforge.net/p/htmlunit/bugs/425/
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"type: submit", "submitter: [object HTMLInputElement]",
             "srcElement null: false", "srcElement==form: true",
             "target null: false", "target==form: true"})
    public void onSubmitEvent() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function test(_event) {\n"
            + "  var oEvent = _event ? _event : window.event;\n"
            + "  log('type: ' + oEvent.type);\n"
            + "  log('submitter: ' + oEvent.submitter);\n"
            + "  log('srcElement null: ' + (oEvent.srcElement == null));\n"
            + "  log('srcElement==form: ' + (oEvent.srcElement == document.forms[0]));\n"
            + "  log('target null: ' + (oEvent.target == null));\n"
            + "  log('target==form: ' + (oEvent.target == document.forms[0]));\n"

            + "  if (_event.preventDefault) { _event.preventDefault(); }\n"
            + "  return false;\n"
            + "}\n"
            + "</script>\n"
            + "</head><body>\n"
            + "<form name='formPage1' action='about:blank' onsubmit='return test(event);'>\n"
            + "<input type='submit' id='theButton'>\n"
            + "</form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("theButton")).click();
        verifyTitle2(driver, getExpectedAlerts());
    }

    /**
     * This test is used to check that when a form having a target is submitted
     * and if the target is an iframe and the iframe has an onload event, then
     * the onload event is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"prepare frame", "submit form", "submitted ok"})
    public void submitWithTargetOnIFrameAndOnload_script() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<p>hello world</p>\n"
            + "<form id='form1' name='form1' method='get' action='" + URL_SECOND + "'>\n"
            + "  <input type='button' name='button1' />\n"
            + "</form>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  // Prepare the iframe for the target\n"
            + "  log('prepare frame');\n"
            + "  var div = document.createElement('div');\n"
            + "  div.style.display = 'none';\n"
            + "  div.innerHTML = \"<iframe name='frame' id='frame'></iframe>\";\n"
            + "  document.body.appendChild(div);\n"
            + "  // Get the form and set the target\n"
            + "  var form = document.getElementById('form1');\n"
            + "  form.target = 'frame';\n"
            + "  // Finally submit the form with a delay to make sure that the onload of the iframe\n"
            + "  // is called for the submit and not for the page creation\n"
            + "  var t = setTimeout(function() {\n"
            + "    clearTimeout(t);\n"
            + "    var iframe = document.getElementById('frame');\n"
            + "    iframe.onload = function() {\n"
            + "      log('submitted ' + iframe.contentWindow.document.body.getAttribute('id'));\n"
            + "    };\n"
            + "    log('submit form');\n"
            + "    form.submit();\n"
            + "  }, 1000);\n"
            + "</script></body></html>";
        final String html2
            = "<?xml version='1.0'?>\n"
            + "<html xmlns='http://www.w3.org/1999/xhtml'><body id='ok'><span id='result'>OK</span></body></html>";
        getMockWebConnection().setDefaultResponse(html2);

        loadPage2(html, URL_FIRST);
        verifyTitle2(DEFAULT_WAIT_TIME.multipliedBy(5), getWebDriver(), getExpectedAlerts());
    }

    /**
     * This test is used to check that when a form having a target is submitted
     * and if the target is an iframe and the iframe has an onload event, then
     * the onload event is called.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit form", "listener: submitted ok"})
    public void submitWithTargetOnIFrameAndOnload_bubbling() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>/head><body>\n"
            + "<p>hello world</p>\n"
            + "<form id='form1' name='form1' method='get' action='" + URL_SECOND + "' target='frame'>\n"
            + "  <input type='button' name='button1' />\n"
            + "</form>\n"
            + "<div style='display:none;'><iframe name='frame' id='frame'></iframe></div>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  // Get the form and set the target\n"
            + "  var form = document.getElementById('form1');\n"
            + "  var iframe = document.getElementById('frame');\n"
            + "  // Finally submit the form with a delay to make sure that the onload of the iframe\n"
            + "  // is called for the submit and not for the page creation\n"
            + "  var t = setTimeout(function() {\n"
            + "    clearTimeout(t);\n"
            + "    iframe.addEventListener('load', function() {\n"
            + "      log('listener: submitted ' + iframe.contentWindow.document.body.getAttribute('id'));\n"
            + "    }, true);\n"
            + "    log('submit form');\n"
            + "    form.submit();\n"
            + "  }, 1000);\n"
            + "</script>\n"
            + "</body></html>";
        final String html2
            = "<?xml version='1.0'?>\n"
            + "<html xmlns='http://www.w3.org/1999/xhtml'><body id='ok'><span id='result'>OK</span></body></html>";
        getMockWebConnection().setDefaultResponse(html2);

        loadPage2(html, URL_FIRST);
        verifyTitle2(DEFAULT_WAIT_TIME.multipliedBy(5), getWebDriver(), getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Response", "param1=value1"})
    public void requestSubmit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title>\n"
            + "<script>\n"
            + "function doTest() {\n"
            + "  var myForm = document.getElementById('form1');\n"
            + "  if (myForm.requestSubmit) {\n"
            + "    myForm.requestSubmit();\n"
            + "    return;\n"
            + "  }\n"
            + "  alert('requestSubmit() not available');\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"

            + "<body onload='doTest()'>\n"
            + "  <form id='form1' name='form1' method='get' action='" + URL_SECOND + "' encoding='text/plain'>\n"
            + "    <input name='param1' type='hidden' value='value1'>\n"
            + "  </form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("<html><title>Response</title></html>");

        final WebDriver driver = loadPage2(html);
        if (getExpectedAlerts().length == 1) {
            verifyAlerts(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[0]);
            return;
        }

        assertTitle(driver, getExpectedAlerts()[0]);
        final String params = getMockWebConnection().getLastWebRequest().getUrl().getQuery();
        assertEquals(getExpectedAlerts()[1], params);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Response", "param1=value1"})
    public void requestSubmitWithSubmit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title>\n"
            + "<script>\n"
            + "function doTest() {\n"
            + "  var myForm = document.getElementById('form1');\n"
            + "  if (myForm.requestSubmit) {\n"
            + "    var sub = document.getElementById('submit1');\n"
            + "    myForm.requestSubmit(sub);\n"
            + "    return;\n"
            + "  }\n"
            + "  alert('requestSubmit() not available');\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"

            + "<body onload='doTest()'>\n"
            + "  <form id='form1' name='form1' method='get' action='" + URL_SECOND + "' encoding='text/plain'>\n"
            + "    <input name='param1' type='hidden' value='value1'>\n"
            + "    <input id='submit1' type='submit' />\n"
            + "  </form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("<html><title>Response</title></html>");

        final WebDriver driver = loadPage2(html);
        if (getExpectedAlerts().length == 1) {
            verifyAlerts(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[0]);
            return;
        }

        assertTitle(driver, getExpectedAlerts()[0]);
        final String params = getMockWebConnection().getLastWebRequest().getUrl().getQuery();
        assertEquals(getExpectedAlerts()[1], params);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"Response", "param1=value1&submit1="})
    public void requestSubmitWithButton() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title>\n"
            + "<script>\n"
            + "function doTest() {\n"
            + "  var myForm = document.getElementById('form1');\n"
            + "  if (myForm.requestSubmit) {\n"
            + "    var sub = document.getElementById('submit1');\n"
            + "    try {\n"
            + "      myForm.requestSubmit(sub);\n"
            + "    } catch(e) { alert('requestSubmit failed' + e); }\n"
            + "    return;\n"
            + "  }\n"
            + "  alert('requestSubmit() not available');\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"

            + "<body onload='doTest()'>\n"
            + "  <form id='form1' name='form1' method='get' action='" + URL_SECOND + "' encoding='text/plain'>\n"
            + "    <input name='param1' type='hidden' value='value1'>\n"
            + "    <button type='submit' id='submit1' name='submit1'>submit1</button>\n"
            + "  </form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("<html><title>Response</title></html>");

        final WebDriver driver = loadPage2(html);
        if (getExpectedAlerts().length == 1) {
            verifyAlerts(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[0]);
            return;
        }

        assertTitle(driver, getExpectedAlerts()[0]);
        final String params = getMockWebConnection().getLastWebRequest().getUrl().getQuery();
        assertEquals(getExpectedAlerts()[1], params);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "requestSubmit failed"})
    public void requestSubmitNotMember() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title>\n"
            + "<script>\n"
            + "function doTest() {\n"
            + "  var myForm = document.getElementById('form1');\n"
            + "  if (myForm.requestSubmit) {\n"
            + "    var sub = document.getElementById('submit2');\n"
            + "    try {\n"
            + "      myForm.requestSubmit(sub);\n"
            + "    } catch(e) { alert('requestSubmit failed'); }\n"
            + "    return;\n"
            + "  }\n"
            + "  alert('requestSubmit() not available');\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"

            + "<body onload='doTest()'>\n"
            + "  <form id='form1' name='form1' method='get' action='" + URL_SECOND + "' encoding='text/plain'>\n"
            + "    <input name='param1' type='hidden' value='value1'>\n"
            + "  </form>\n"

            + "  <form id='form2' name='form2' method='get' action='" + URL_SECOND + "' encoding='text/plain'>\n"
            + "    <input type='submit' id='submit2' />\n"
            + "  </form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("<html><title>Response</title></html>");

        final WebDriver driver = loadPage2(html);
        if (getExpectedAlerts().length == 1) {
            verifyAlerts(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[0]);
            return;
        }

        verifyAlerts(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[1]);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "requestSubmit failed"})
    public void requestSubmitNotSubmit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title>\n"
            + "<script>\n"
            + "function doTest() {\n"
            + "  var myForm = document.getElementById('form1');\n"
            + "  if (myForm.requestSubmit) {\n"
            + "    var sub = document.getElementById('param1');\n"
            + "    try {\n"
            + "      myForm.requestSubmit(sub);\n"
            + "    } catch(e) { alert('requestSubmit failed'); }\n"
            + "    return;\n"
            + "  }\n"
            + "  alert('requestSubmit() not available');\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"

            + "<body onload='doTest()'>\n"
            + "  <form id='form1' name='form1' method='get' action='" + URL_SECOND + "' encoding='text/plain'>\n"
            + "    <input id='param1' name='param1' type='hidden' value='value1'>\n"
            + "  </form>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("<html><title>Response</title></html>");

        final WebDriver driver = loadPage2(html);
        if (getExpectedAlerts().length == 1) {
            verifyAlerts(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[0]);
            return;
        }

        verifyAlerts(DEFAULT_WAIT_TIME, driver, getExpectedAlerts()[1]);
        assertTitle(driver, getExpectedAlerts()[0]);
    }

    /**
     * The submit event is fired; there is no submitter.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "loaded ?a=1"})
    public void requestSubmitEvent() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.requestSubmit();");
    }

    /**
     * An undefined submitter is the same as no submitter.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "loaded ?a=1"})
    public void requestSubmitUndefined() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.requestSubmit(undefined);");
    }

    /**
     * A submitter null is the same as no submitter.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "loaded ?a=1"})
    public void requestSubmitNull() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.requestSubmit(null);");
    }

    /**
     * The submit button of the form is not used as submitter.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "loaded ?a=1"})
    public void requestSubmitNoSubmitterFormHasButton() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'><button id='b' name='b' value='2'>",
                "form.requestSubmit();");
    }

    /**
     * The method preventDefault() stops the submission.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit null")
    public void requestSubmitPreventDefault() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.addEventListener('submit', function(e) { e.preventDefault(); }); form.requestSubmit();");
    }

    /**
     * An onsubmit handler returning false stops the submission.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit null")
    public void requestSubmitOnsubmitReturnsFalse() throws Exception {
        requestSubmit("onsubmit='return false'",
                "<input name='a' value='1'>",
                "form.requestSubmit();");
    }

    /**
     * No event and no submission if the form is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void requestSubmitInvalid() throws Exception {
        requestSubmit("",
                "<input id='i' name='a' required>",
                "form.requestSubmit(); log('done');");
    }

    /**
     * The form is not validated if it has the novalidate attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "loaded ?a="})
    public void requestSubmitInvalidNoValidate() throws Exception {
        requestSubmit("novalidate",
                "<input id='i' name='a' required>",
                "form.requestSubmit();");
    }

    /**
     * The method submit() does not validate the form and does not fire the event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("loaded ?a=")
    public void submitInvalid() throws Exception {
        requestSubmit("",
                "<input id='i' name='a' required>",
                "form.submit();");
    }

    /**
     * The form is not validated if the submitter has the formnovalidate attribute.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit b", "loaded ?a="})
    public void requestSubmitFormNoValidate() throws Exception {
        requestSubmit("",
                "<input id='i' name='a' required><button id='b' formnovalidate>",
                "form.requestSubmit(document.getElementById('b'));");
    }

    /**
     * The submitter is an input of type submit.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit b", "loaded ?a=1&b=2"})
    public void requestSubmitInputSubmit() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'><input type='submit' id='b' name='b' value='2'>",
                "form.requestSubmit(document.getElementById('b'));");
    }

    /**
     * The submitter is an input of type image.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit b", "loaded ?a=1&b.x=0&b.y=0"})
    public void requestSubmitInputImage() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'><input type='image' id='b' name='b' value='2'>",
                "form.requestSubmit(document.getElementById('b'));");
    }

    /**
     * The submitter is outside of the form but owned by the form.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit own", "loaded ?a=1&o=3"})
    public void requestSubmitOwnedByFormAttribute() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.requestSubmit(document.getElementById('own'));");
    }

    /**
     * The submitter is not owned by the form.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotFoundError/DOMException")
    public void requestSubmitNotOwned() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.requestSubmit(document.getElementById('out'));");
    }

    /**
     * A button of type button is not a submit button.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void requestSubmitButtonTypeButton() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'><button type='button' id='b'>",
                "form.requestSubmit(document.getElementById('b'));");
    }

    /**
     * A text input is not a submit button.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void requestSubmitInputText() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'><input id='b'>",
                "form.requestSubmit(document.getElementById('b'));");
    }

    /**
     * A string is not a submit button.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void requestSubmitString() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.requestSubmit('b');");
    }

    /**
     * A form that is not part of the document is not submitted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("done")
    public void requestSubmitNotConnected() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.remove(); form.requestSubmit(); log('done');");
    }

    /**
     * The form is not submitted if the submit handler removes it from the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit null")
    public void requestSubmitFormRemovedByHandler() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.addEventListener('submit', function() { form.remove(); }); form.requestSubmit();");
    }

    /**
     * A nested call of requestSubmit() is ignored while the submit event is fired.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "nested", "loaded ?a=1"})
    public void requestSubmitNested() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.addEventListener('submit', function() { form.requestSubmit(); log('nested'); });"
                + " form.requestSubmit();");
    }

    /**
     * A click on the submit button is ignored while the submit event is fired.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "nested", "loaded ?a=1"})
    public void requestSubmitClickInHandler() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'><button id='b'>",
                "form.addEventListener('submit',"
                + " function() { document.getElementById('b').click(); log('nested'); }); form.requestSubmit();");
    }

    /**
     * The method submit() works inside of a submit handler, also if the default is prevented.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "loaded ?a=1"})
    public void requestSubmitHandlerCallsSubmit() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.addEventListener('submit', function(e) { e.preventDefault(); form.submit(); });"
                + " form.requestSubmit();");
    }

    /**
     * The values are collected after the submit event.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "loaded ?a=9"})
    public void requestSubmitHandlerChangesValue() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.addEventListener('submit', function() { form.elements[0].value = '9'; }); form.requestSubmit();");
    }

    /**
     * A form can be submitted again after the submission was prevented.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "submit null"})
    public void requestSubmitTwice() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.addEventListener('submit', function(e) { e.preventDefault(); });"
                + " form.requestSubmit(); form.requestSubmit();");
    }

    /**
     * A form cloned by the submit handler can be submitted.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"submit null", "clone"})
    public void requestSubmitClonedByHandler() throws Exception {
        requestSubmit("",
                "<input name='a' value='1'>",
                "form.addEventListener('submit', function(e) { e.preventDefault();"
                + " var clone = document.body.appendChild(form.cloneNode(true));"
                + " clone.onsubmit = function() { log('clone'); return false; };"
                + " window.setTimeout(function() { clone.requestSubmit(); }, 10); }); form.requestSubmit();");
    }

    /**
     * Executes the script in a page with a form (submitted into a frame) and logs the submit events of
     * this form and the query of the page loaded into the frame.
     *
     * @param formAttributes additional attributes of the form
     * @param formContent the content of the form
     * @param script the script to execute; the variable {@code form} is the form
     * @throws Exception if the test fails
     */
    private void requestSubmit(final String formAttributes, final String formContent, final String script)
            throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var frame = document.getElementById('frame');\n"
            + "    frame.addEventListener('load', function() {\n"
            + "      log('loaded ' + frame.contentWindow.location.search);\n"
            + "    });\n"
            + "    var form = document.getElementById('form');\n"
            + "    form.addEventListener('submit', function(e) {\n"
            + "      log('submit ' + (e.submitter ? e.submitter.id : e.submitter));\n"
            + "    });\n"
            + "    try {\n"
            + "      " + script + "\n"
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<iframe id='frame' name='frame'></iframe>\n"
            + "<form id='form' action='" + URL_SECOND + "' target='frame' " + formAttributes + ">"
            + formContent + "</form>\n"
            + "<button id='out'>out</button>\n"
            + "<button id='own' form='form' name='o' value='3'>own</button>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse("");
        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());

        // the page and the content of the frame
        final String[] alerts = getExpectedAlerts();
        final boolean isSubmitted = alerts[alerts.length - 1].startsWith("loaded ");
        assertEquals(isSubmitted ? 2 : 1, getMockWebConnection().getRequestCount());
    }

    /**
     * A required input without a value is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationInput() throws Exception {
        submitValidation("",
                "<input id='i' required>",
                "");
    }

    /**
     * A required textarea without a value is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationTextArea() throws Exception {
        submitValidation("",
                "<textarea id='i' required></textarea>",
                "");
    }

    /**
     * A required textarea with a value is valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationTextAreaWithValue() throws Exception {
        submitValidation("",
                "<textarea id='i' required>x</textarea>",
                "");
    }

    /**
     * The value of the textarea is set by a script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationTextAreaValueSet() throws Exception {
        submitValidation("",
                "<textarea id='i' required></textarea>",
                "var i = document.getElementById('i'); i.value = 'x';");
    }

    /**
     * The value of the textarea is removed by a script.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationTextAreaValueRemoved() throws Exception {
        submitValidation("",
                "<textarea id='i' required>x</textarea>",
                "var i = document.getElementById('i'); i.value = '';");
    }

    /**
     * A required select is not valid if the placeholder (the first option without a value) is selected.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationSelect() throws Exception {
        submitValidation("",
                "<select id='i' required><option value=''>-</option><option value='1'>1</option></select>",
                "");
    }

    /**
     * A required select with a selected value is valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationSelectWithValue() throws Exception {
        submitValidation("",
                "<select id='i' required><option value=''>-</option><option value='1'>1</option></select>",
                "var i = document.getElementById('i'); i.value = '1';");
    }

    /**
     * A required select without options is not valid.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationSelectNoOptions() throws Exception {
        submitValidation("",
                "<select id='i' required></select>",
                "");
    }

    /**
     * The placeholder is disabled.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationSelectDisabledPlaceholder() throws Exception {
        submitValidation("",
                "<select id='i' required><option value='' disabled selected>-</option><option>1</option>"
                + "</select>",
                "");
    }

    /**
     * Only the first option is a placeholder.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationSelectSecondOptionEmpty() throws Exception {
        submitValidation("",
                "<select id='i' required><option value='1'>1</option><option value='' selected>-</option>"
                + "</select>",
                "");
    }

    /**
     * An option inside of an optgroup is not a placeholder.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationSelectOptgroupEmpty() throws Exception {
        submitValidation("",
                "<select id='i' required><optgroup label='x'><option value=''>-</option></optgroup>"
                + "</select>",
                "");
    }

    /**
     * A required select with multiple needs a selected option.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationSelectMultipleNothingSelected() throws Exception {
        submitValidation("",
                "<select id='i' required multiple><option value=''>-</option><option value='1'>1</option>"
                + "</select>",
                "");
    }

    /**
     * A select with multiple has no placeholder.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationSelectMultipleEmptySelected() throws Exception {
        submitValidation("",
                "<select id='i' required multiple><option value=''>-</option><option value='1'>1</option>"
                + "</select>",
                "var i = document.getElementById('i'); i.options[0].selected = true;");
    }

    /**
     * Disabled controls are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationDisabledControls() throws Exception {
        submitValidation("",
                "<input required disabled><textarea required disabled></textarea><select required disabled>"
                + "</select>",
                "");
    }

    /**
     * The controls of a disabled fieldset are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationDisabledFieldset() throws Exception {
        submitValidation("",
                "<fieldset disabled><input required><textarea required></textarea><select required>"
                + "</select></fieldset>",
                "");
    }

    /**
     * Readonly controls are not validated.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationReadOnlyControls() throws Exception {
        submitValidation("",
                "<input required readonly><textarea required readonly></textarea>",
                "");
    }

    /**
     * The attribute novalidate disables the validation.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationNoValidate() throws Exception {
        submitValidation("novalidate",
                "<select id='i' required><option value=''>-</option><option value='1'>1</option></select>"
                + "<textarea required></textarea>",
                "");
    }

    /**
     * The attribute formnovalidate of the button disables the validation.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("submit")
    public void submitValidationFormNoValidate() throws Exception {
        submitValidation("",
                "<select id='i' required><option value=''>-</option><option value='1'>1</option></select>"
                + "<textarea required></textarea>",
                "document.getElementById('b').formNoValidate = true;");
    }

    /**
     * A custom error of a textarea.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationCustomValidityTextArea() throws Exception {
        submitValidation("",
                "<textarea id='i'></textarea>",
                "var i = document.getElementById('i'); i.setCustomValidity('error');");
    }

    /**
     * A custom error of a select.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationCustomValiditySelect() throws Exception {
        submitValidation("",
                "<select id='i'></select>",
                "var i = document.getElementById('i'); i.setCustomValidity('error');");
    }

    /**
     * A custom error of another submit button.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationCustomValidityButton() throws Exception {
        submitValidation("",
                "<button id='i'></button>",
                "var i = document.getElementById('i'); i.setCustomValidity('error');");
    }

    /**
     * The textarea is not a child of the form but owned by the form.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid o", "not submitted"})
    public void submitValidationOutsideOfForm() throws Exception {
        submitValidation("",
                "",
                "var o = document.createElement('textarea'); o.id = 'o'; o.required = true;"
                + " o.setAttribute('form', 'form'); o.addEventListener('invalid', function() { log('invalid o'); });"
                + " document.body.appendChild(o);");
    }

    /**
     * The invalid event is fired for all invalid controls in the order of the document.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i1", "invalid i2", "invalid i3", "not submitted"})
    public void submitValidationAllInvalidControls() throws Exception {
        submitValidation("",
                "<input id='i1' required><textarea id='i2' required></textarea><input value='x' required>"
                + "<select id='i3' required></select>",
                "");
    }

    /**
     * The form is not submitted, also if the handler of the invalid event sets a value.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "not submitted"})
    public void submitValidationFixedByInvalidHandler() throws Exception {
        submitValidation("",
                "<input id='i' required>",
                "var i = document.getElementById('i'); i.oninvalid = function() { i.value = 'x'; };");
    }

    /**
     * The invalid event is cancelable but does not bubble.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "false true", "not submitted"})
    public void submitValidationInvalidEvent() throws Exception {
        submitValidation("",
                "<textarea id='i' required></textarea>",
                "var i = document.getElementById('i');"
                + " i.oninvalid = function(e) { log(e.bubbles + ' ' + e.cancelable); };"
                + " form.oninvalid = function() { log('form'); };");
    }

    /**
     * The first invalid control gets the focus.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "invalid i2", "not submitted", "focus i"})
    public void submitValidationFocusFirstInvalid() throws Exception {
        submitValidation("",
                "<textarea id='i' required></textarea><input id='i2' required>",
                "window.logFocus = true;");
    }

    /**
     * The first invalid control with an invalid event that is not canceled gets the focus.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invalid i", "invalid i2", "not submitted", "focus i2"})
    public void submitValidationFocusInvalidEventCanceled() throws Exception {
        submitValidation("",
                "<textarea id='i' required></textarea><input id='i2' required>",
                "var i = document.getElementById('i'); i.oninvalid = function() { return false; };"
                + " window.logFocus = true;");
    }

    /**
     * Clicks the submit button of a form and logs the invalid events and the submit event.
     *
     * @param formAttributes additional attributes of the form
     * @param formContent the content of the form
     * @param script the script to execute before the click; the variable {@code form} is the form
     * @throws Exception if the test fails
     */
    private void submitValidation(final String formAttributes, final String formContent, final String script)
            throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var submitted = false;\n"
            + "    var form = document.getElementById('form');\n"
            + "    form.addEventListener('invalid', function(e) { log('invalid ' + e.target.id); }, true);\n"
            + "    form.addEventListener('submit', function(e) {\n"
            + "      submitted = true;\n"
            + "      log('submit');\n"
            + "      e.preventDefault();\n"
            + "    });\n"
            + "    " + script + "\n"
            + "    document.getElementById('b').click();\n"
            + "    if (!submitted) { log('not submitted'); }\n"
            + "    if (window.logFocus) { log('focus ' + document.activeElement.id); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "<form id='form' " + formAttributes + ">" + formContent + "<button id='b'>submit</button></form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "false", "true", "false", "false"})
    public void in() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "function doTest() {\n"
            + "  var f = document.testForm;\n"
            + "  log(f.length);\n"
            + "  log(-1 in f);\n"
            + "  log(0 in f);\n"
            + "  log(1 in f);\n"
            + "  log(42 in f);\n"
            + "}\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='doTest()'>\n"
            + "  <form name='testForm' action='about:blank'>\n"
            + "    <input type='submit' id='theButton'>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void notRequired() throws Exception {
        required("");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void required() throws Exception {
        required("required");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void requiredEmpty() throws Exception {
        required("required=''");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void requiredBlank() throws Exception {
        required("required=' '");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void requiredTrue() throws Exception {
        required("required=true");
        required("required='true'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void requiredFalse() throws Exception {
        required("required=false");
        required("required='false'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void requiredArbitrary() throws Exception {
        required("required='Arbitrary'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void requiredRequired() throws Exception {
        required("required='required'");
    }

    /**
     * @throws Exception if the test fails
     */
    private void required(final String req) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title></head>\n"
            + "<body>\n"
            + "  <form name='testForm' action='\" + URL_SECOND + \"'>\n"
            + "    <input type='submit' id='submit'>\n"
            + "    <input name='test' value='' " + req + " >"
            + "  </form>\n"
            + "</body></html>";

        final String html2 = "<?xml version='1.0'?>\n"
            + "<html>\n"
            + "<head><title>second</title></head>\n"
            + "<body>OK</body></html>";
        getMockWebConnection().setDefaultResponse(html2);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("submit")).click();
        sleepRealBrowser(400);

        assertEquals(getExpectedAlerts()[0], driver.getTitle());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"second", "second"})
    public void notRequiredFileInput() throws Exception {
        requiredFileInput("");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second"})
    public void requiredFileInput() throws Exception {
        requiredFileInput("required");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second"})
    public void requiredFileInputEmpty() throws Exception {
        requiredFileInput("required=''");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second"})
    public void requiredFileInputBlank() throws Exception {
        requiredFileInput("required=' '");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second"})
    public void requiredFileInputTrue() throws Exception {
        requiredFileInput("required=true");
        requiredFileInput("required='true'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second"})
    public void requiredFileInputFalse() throws Exception {
        requiredFileInput("required=false");
        requiredFileInput("required='false'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second"})
    public void requiredFileInputArbitrary() throws Exception {
        requiredFileInput("required='Arbitrary'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"first", "second"})
    public void requiredFileInputRequired() throws Exception {
        requiredFileInput("required='required'");
    }

    /**
     * @throws Exception if the test fails
     */
    private void requiredFileInput(final String req) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title></head>\n"
            + "<body>\n"
            + "  <form name='testForm' action='\" + URL_SECOND + \"'>\n"
            + "    <input type='submit' id='submit'>\n"
            + "    <input type='file' name='test' value='' " + req + " >"
            + "  </form>\n"
            + "</body></html>";

        final String html2 = "<?xml version='1.0'?>\n"
            + "<html>\n"
            + "<head><title>second</title></head>\n"
            + "<body>OK</body></html>";
        getMockWebConnection().setDefaultResponse(html2);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("submit")).click();
        sleepRealBrowser(400);

        assertEquals(getExpectedAlerts()[0], driver.getTitle());

        loadPage2(html);
        final WebElement e = driver.findElement(By.name("test"));
        final String absolutePath = new File("pom.xml").getAbsolutePath();
        e.sendKeys(absolutePath);
        driver.findElement(By.id("submit")).click();
        sleepRealBrowser(400);

        assertEquals(getExpectedAlerts()[1], driver.getTitle());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void notNovalidate() throws Exception {
        novalidate("");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void novalidate() throws Exception {
        novalidate("novalidate");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void novalidateEmpty() throws Exception {
        novalidate("novalidate=''");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void novalidateBlank() throws Exception {
        novalidate("novalidate=' '");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void novalidateTrue() throws Exception {
        novalidate("novalidate=true");
        novalidate("novalidate='true'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void novalidateFalse() throws Exception {
        required("novalidate=false");
        required("novalidate='false'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void novalidateArbitrary() throws Exception {
        required("novalidate='Arbitrary'");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void novalidateNovalidate() throws Exception {
        required("novalidate='novalidate'");
    }

    /**
     * @throws Exception if the test fails
     */
    private void novalidate(final String novalidate) throws Exception {
        final String html = "<html>\n"
            + "<head><title>first</title></head>\n"
            + "<body>\n"
            + "  <form name='testForm' action='\" + URL_SECOND + \"' " + novalidate + " >\n"
            + "    <input type='submit' id='submit'>\n"
            + "    <input name='test' value='' required >"
            + "  </form>\n"
            + "</body></html>";

        final String html2 = "<?xml version='1.0'?>\n"
            + "<html>\n"
            + "<head><title>second</title></head>\n"
            + "<body>OK</body></html>";
        getMockWebConnection().setDefaultResponse(html2);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("submit")).click();
        sleepRealBrowser(400);

        assertEquals(getExpectedAlerts()[0], driver.getTitle());
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "alternate help", "prefetch", "prefetch", "not supported", "notsupported"})
    public void readWriteRel() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><form id='f1'>a1</form><form id='f2' rel='alternate help'>a2</form><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('f1'), a2 = document.getElementById('f2');\n"

            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "a1.rel = 'prefetch';\n"
            + "a2.rel = 'prefetch';\n"
            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "a1.rel = 'not supported';\n"
            + "a2.rel = 'notsupported';\n"
            + "log(a1.rel);\n"
            + "log(a2.rel);\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "alternate", "help"})
    public void relList() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><form id='f1'>a1</form><form id='f2' rel='alternate help'>a2</form><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('f1'), a2 = document.getElementById('f2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "2", "1", "alternate", "help", "abc", "alternate help", "abc"})
    public void setRelListString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><form id='f1'>a1</form><form id='f2' rel='alternate help'>a2</form><script>\n"
            + LOG_TITLE_FUNCTION
            + "var a1 = document.getElementById('f1'), a2 = document.getElementById('f2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = 'alternate help';\n"
            + "  a2.relList = 'abc';\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "0", "0", "", "\\s\\s\\t"})
    public void setRelListStringBlank() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><form id='f1'>a1</form><form id='f2' rel='alternate help'>a2</form><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('f1'), a2 = document.getElementById('f2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = '';\n"
            + "  a2.relList = '  \t';\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "1", "1", "null", "null", "null", "null"})
    public void setRelListNull() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><form id='f1'>a1</form><form id='f2' rel='alternate help'>a2</form><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('f1'), a2 = document.getElementById('f2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = null;\n"
            + "  a2.relList = null;\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "2", "1", "1", "undefined", "undefined", "undefined", "undefined"})
    public void setRelListUndefined() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><form id='f1'>a1</form><form id='f2' rel='alternate help'>a2</form><script>\n"
            + LOG_TITLE_FUNCTION_NORMALIZE
            + "var a1 = document.getElementById('f1'), a2 = document.getElementById('f2');\n"

            + "try {\n"
            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  a1.relList = undefined;\n"
            + "  a2.relList = undefined;\n"

            + "  log(a1.relList.length);\n"
            + "  log(a2.relList.length);\n"

            + "  for (var i = 0; i < a1.relList.length; i++) {\n"
            + "    log(a1.relList[i]);\n"
            + "  }\n"

            + "  for (var i = 0; i < a2.relList.length; i++) {\n"
            + "    log(a2.relList[i]);\n"
            + "  }\n"

            + "  log(a1.rel);\n"
            + "  log(a2.rel);\n"
            + "} catch(e) { logEx(e); }\n"

            + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object HTMLInputElement]", "[object HTMLInputElement]"})
    public void elementsForOf() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var f = document.getElementById('testForm');\n"
            + "    for (var attr of f) {\n"
            + "      log(attr);\n"
            + "    }\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "  <form name='testForm' id='testForm'>\n"
            + "    <input type='submit' id='submit'>\n"
            + "    <input type='text' name='test' value=''>"
            + "  </form>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A control with a CUSTOM validity message (not a built-in constraint like
     * required) must also block submission.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("first")
    public void submitBlockedByCustomValidityOnAnyControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title>\n"
            + "<script>\n"
            + "  function markInvalid() {\n"
            + "    document.getElementsByName('test')[0].setCustomValidity('custom error');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='markInvalid()'>\n"
            + "  <form name='testForm' action='" + URL_SECOND + "'>\n"
            + "    <input type='submit' id='submit'>\n"
            + "    <input name='test' value='anything'>"
            + "  </form>\n"
            + "</body></html>";

        final String html2 = "<?xml version='1.0'?>\n"
            + "<html>\n"
            + "<head><title>second</title></head>\n"
            + "<body>OK</body></html>";
        getMockWebConnection().setDefaultResponse(html2);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("submit")).click();
        sleepRealBrowser(400);

        assertEquals(getExpectedAlerts()[0], driver.getTitle());
    }

    /**
     * A DISABLED, required, empty field must NOT block submission.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("second")
    public void submitNotBlockedByDisabledRequiredEmptyField() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head><title>first</title></head>\n"
            + "<body>\n"
            + "  <form name='testForm' action='" + URL_SECOND + "'>\n"
            + "    <input type='submit' id='submit'>\n"
            + "    <input name='test' value='' required='required' disabled>"
            + "  </form>\n"
            + "</body></html>";

        final String html2 = "<?xml version='1.0'?>\n"
            + "<html>\n"
            + "<head><title>second</title></head>\n"
            + "<body>OK</body></html>";
        getMockWebConnection().setDefaultResponse(html2);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("submit")).click();
        sleepRealBrowser(400);

        assertEquals(getExpectedAlerts()[0], driver.getTitle());
    }

    /**
     * The form.checkValidity() must return false when a required field is empty.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("false")
    public void formCheckValidityFalseWhenRequiredFieldEmpty() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('f').checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input name='test' value='' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The form.checkValidity() must return true when all fields are individually
     * valid.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void formCheckValidityTrueWhenAllFieldsValid() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('f').checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input name='test' value='filled' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A disabled, required, empty field must be SKIPPED by
     * form.checkValidity() (since willValidate is false for it), not counted
     * as either passing or failing -- so the form is valid overall as long as
     * every OTHER, non-barred field is valid.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void formCheckValidityIgnoresDisabledFields() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    log(document.getElementById('f').checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input name='disabledField' value='' required disabled>\n"
            + "    <input name='okField' value='filled'>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A &lt;button type='button'&gt; with a custom validity message
     * set must NOT cause form.checkValidity() to fail.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("true")
    public void formCheckValidityIgnoresBarredButtonType() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.getElementById('btn').setCustomValidity('button error');\n"
            + "    log(document.getElementById('f').checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input name='okField' value='filled'>\n"
            + "    <button id='btn' type='button'>not a submitter</button>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The form.reportValidity() must return the same boolean as
     * form.checkValidity() for the same invalid form.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "false"})
    public void formReportValidityMatchesCheckValidity() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var f = document.getElementById('f');\n"
            + "    log(f.checkValidity());\n"
            + "    log(f.reportValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input name='test' value='' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The form.reportValidity() -- interactive validation -- must focus
     * the FIRST invalid control it finds when the form is invalid.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("invalid1")
    public void formReportValidityFocusesFirstInvalidControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.getElementById('f').reportValidity();\n"
            + "    log(document.activeElement.id);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input id='valid1' value='ok'>\n"
            + "    <input id='invalid1' value='' required>\n"
            + "    <input id='invalid2' value='' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The form.reportValidity() fires 'invalid' at every invalid control and focuses
     * the first one whose 'invalid' event was not canceled.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"invalid invalid1", "invalid invalid2", "false", "invalid2"})
    public void formReportValidityCanceledInvalidEventSkipsFocus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.getElementById('invalid1').addEventListener('invalid', function(e) {\n"
            + "      log('invalid ' + e.target.id);\n"
            + "      e.preventDefault();\n"
            + "    });\n"
            + "    document.getElementById('invalid2').addEventListener('invalid', function(e) {\n"
            + "      log('invalid ' + e.target.id);\n"
            + "    });\n"
            + "    log(document.getElementById('f').reportValidity());\n"
            + "    log(document.activeElement.id);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input id='valid1' value='ok'>\n"
            + "    <input id='invalid1' value='' required>\n"
            + "    <input id='invalid2' value='' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The form.reportValidity() does not move the focus if all 'invalid' events are canceled.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"false", "BODY"})
    public void formReportValidityAllInvalidEventsCanceled() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var f = document.getElementById('f');\n"
            + "    f.addEventListener('invalid', function(e) { e.preventDefault(); }, true);\n"
            + "    log(f.reportValidity());\n"
            + "    log(document.activeElement.tagName);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input id='invalid1' value='' required>\n"
            + "    <textarea id='invalid2' required></textarea>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The form.reportValidity() on a valid form neither fires 'invalid' nor moves the focus.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "BODY"})
    public void formReportValidityValidForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var f = document.getElementById('f');\n"
            + "    f.addEventListener('invalid', function(e) { log('invalid'); }, true);\n"
            + "    log(f.reportValidity());\n"
            + "    log(document.activeElement.tagName);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input id='i1' value='ok' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Contrast to the above: form.checkValidity() -- static validation -- must
     * NOT move focus at all, even though the form is invalid.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true"})
    public void formCheckValidityDoesNotMoveFocus() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var before = document.activeElement === document.body;\n"
            + "    document.getElementById('f').checkValidity();\n"
            + "    var after = document.activeElement === document.body;\n"
            + "    log(before);\n"
            + "    log(after);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input id='invalid1' value='' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The form.checkValidity() must fire an 'invalid' event on the failing control.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("invalid fired")
    public void formCheckValidityFiresInvalidEventOnFailingControl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.getElementById('i1').addEventListener('invalid', function() {\n"
            + "      log('invalid fired');\n"
            + "    });\n"
            + "    document.getElementById('f').checkValidity();\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input id='i1' value='' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * With MULTIPLE invalid controls, form.checkValidity() must fire
     * 'invalid' on EACH of them.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"i1 invalid", "i2 invalid", "false"})
    public void formCheckValidityFiresInvalidEventOnAllFailingControls() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    document.getElementById('i1').addEventListener('invalid', function() {\n"
            + "      log('i1 invalid');\n"
            + "    });\n"
            + "    document.getElementById('i2').addEventListener('invalid', function() {\n"
            + "      log('i2 invalid');\n"
            + "    });\n"
            + "    log(document.getElementById('f').checkValidity());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "  <form id='f'>\n"
            + "    <input id='i1' value='' required>\n"
            + "    <input id='i2' value='' required>\n"
            + "  </form>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The indexed properties are own properties (Object.keys(), Object.getOwnPropertyNames(),
     * property descriptor, hasOwnProperty(), for...in).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0,1", "0,1", "false,true,true", "true", "0,1"})
    public void ownProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<form id='f'><input name='i1'><input id='i2'></form>\n"
            + "<script>\n"
            + "  try {\n"
            + "    var o = document.getElementById('f');\n"
            + "    log(Object.keys(o).join());\n"
            + "    log(Object.getOwnPropertyNames(o).join());\n"
            + "    var d = Object.getOwnPropertyDescriptor(o, '0');\n"
            + "    log(d ? d.writable + ',' + d.enumerable + ',' + d.configurable : d);\n"
            + "    log(o.hasOwnProperty('0'));\n"
            + "    var names = [];\n"
            + "    for (var n in o) { if (o.hasOwnProperty(n)) { names.push(n); } }\n"
            + "    log(names.join());\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The indexed properties reflect the current controls (live list).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "0,1", "1", "true", "0", "false", "undefined"})
    public void ownPropertiesLive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<form id='f'><input name='i1'></form>\n"
            + "<script>\n"
            + "  try {\n"
            + "    var o = document.getElementById('f');\n"
            + "    var inp = document.createElement('input');\n"
            + "    log(Object.keys(o).join());\n"
            + "    o.appendChild(inp);\n"
            + "    log(Object.keys(o).join());\n"
            + "    log(Object.getOwnPropertyNames(o).indexOf('1'));\n"
            + "    log(o.hasOwnProperty('1'));\n"
            + "    o.removeChild(inp);\n"
            + "    log(Object.keys(o).join());\n"
            + "    log(o.hasOwnProperty('1'));\n"
            + "    log(Object.getOwnPropertyDescriptor(o, '1'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The prototype has no indexed properties.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"-1", "-1", "false", "false", "undefined"})
    public void ownPropertiesPrototype() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head>\n"
            + "<body>\n"
            + "<script>\n"
            + "  try {\n"
            + "    var o = HTMLFormElement.prototype;\n"
            + "    log(Object.keys(o).indexOf('0'));\n"
            + "    log(Object.getOwnPropertyNames(o).indexOf('0'));\n"
            + "    log(o.hasOwnProperty('0'));\n"
            + "    log('0' in o);\n"
            + "    log(Object.getOwnPropertyDescriptor(o, '0'));\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formSubmitDoesntCallOnSubmit() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>first</title></head><body>\n"
            + "<form name='form1' method='get' action='" + URL_SECOND + "' onsubmit=\"this.action = 'foo.html'\">\n"
            + "  <input type='submit' />\n"
            + "</form>\n"
            + "<a href='javascript:document.form1.submit()' id='link1'>Click me</a>\n"
            + "</body></html>";
        final String secondContent = DOCTYPE_HTML
            + "<html><head><title>second</title></head><body>\n"
            + "<p>hello world</p>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(secondContent);

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("link1")).click();

        assertTitle(driver, "second");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void formSubmit_MultipleButtons() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><title>first</title></head><body>\n"
            + "<p>hello world</p>\n"
            + "<form name='form1' method='get' action='" + URL_SECOND + "'>\n"
            + "  <button type='submit' name='button1' id='button1'/>\n"
            + "  <button type='submit' name='button2' />\n"
            + "</form>\n"
            + "</body></html>";
        final String secondContent = DOCTYPE_HTML
            + "<html><head><title>second</title></head><body>\n"
            + "<p>hello world</p>\n"
            + "</body></html>";

        getMockWebConnection().setDefaultResponse(secondContent);

        final WebDriver driver = loadPage2(html);
        assertTitle(driver, "first");

        driver.findElement(By.id("button1")).click();
        assertTitle(driver, "second");
        assertEquals(URL_SECOND + "?button1=", driver.getCurrentUrl());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("hi!")
    public void lostFunction() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + " function onSubmit() { alert('hi!'); return false; }\n"
            + "</script></head><body>\n"
            + "<form onsubmit='return onSubmit();'>\n"
            + "  <input type='submit' id='clickMe' />\n"
            + "</form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(content);
        driver.findElement(By.id("clickMe")).click();

        verifyAlerts(driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("hi!")
    public void assignedOnsubmit() throws Exception {
        final String content = DOCTYPE_HTML
            + "<html><head><title>foo</title><script>\n"
            + "  function onSubmit() { alert('hi!'); return false; }\n"
            + "  function init() { document.myForm.onsubmit = onSubmit; }\n"
            + "  window.onload = init;\n"
            + "</script></head><body>\n"
            + "<form name='myForm'>\n"
            + "  <input type='submit' id='clickMe' />\n"
            + "</form>\n"
            + "</body></html>";

        final WebDriver driver = loadPage2(content);
        driver.findElement(By.id("clickMe")).click();

        verifyAlerts(driver, getExpectedAlerts());
    }

    /**
     * The named property lookup of the form uses the id/name index of the page;
     * make sure the index follows the changes.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "true", "true", "undefined", "true", "true"})
    public void namedPropertyIdChanged() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<form id='f'><input id='i1'><input id='i2'></form>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var f = document.getElementById('f');\n"
            + "  var i1 = document.getElementById('i1');\n"
            + "  log(f.foo);\n"
            + "  i1.id = 'foo';\n"
            + "  log(f.foo === i1);\n"
            // past names map
            + "  i1.removeAttribute('id');\n"
            + "  log(f.foo === i1);\n"
            + "  log(f.bar);\n"
            + "  document.getElementById('i2').name = 'bar';\n"
            + "  log(f.bar === document.getElementById('i2'));\n"
            + "  log('bar' in f);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Named property lookup for an element outside of the form (form attribute).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "undefined", "false"})
    public void namedPropertyFormAttribute() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<form id='f'></form>\n"
            + "<input id='o' name='outside' form='f'>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var f = document.getElementById('f');\n"
            + "  var o = document.getElementById('o');\n"
            + "  log(f.outside === o);\n"
            + "  log(f.o === o);\n"
            + "  log('outside' in f);\n"
            + "  o.setAttribute('form', 'unknown');\n"
            + "  log(f.outside);\n"
            + "  log('outside' in f);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Named property lookup for an element added to the form later.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "true", "undefined"})
    public void namedPropertyElementAdded() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<form id='f'></form>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var f = document.getElementById('f');\n"
            + "  log(f.added);\n"
            + "  var i = document.createElement('input');\n"
            + "  i.name = 'added';\n"
            + "  f.appendChild(i);\n"
            + "  log(f.added === i);\n"
            + "  log(f.notThere);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Named property lookup for a detached form.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "undefined"})
    public void namedPropertyDetachedForm() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var f = document.createElement('form');\n"
            + "  var i = document.createElement('input');\n"
            + "  i.name = 'detached';\n"
            + "  f.appendChild(i);\n"
            + "  log(f.detached === i);\n"
            + "  log(f.notThere);\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"acceptCharset: [][][aBc][ x ]", "[new][][null][undefined][7]"})
    public void stringProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    [['acceptCharset', 'accept-charset']]\n"
            + "    .forEach(p => {\n"
            + "      var e = document.createElement('form');\n"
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
    @Alerts({"autocomplete: [on][on][on]", "on", "off", "on", "New", "null"})
    public void keywordProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var e = document.createElement('form');\n"
            + "    [['autocomplete', 'on', 'off', 'name']]\n"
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
    @Alerts("[get][get][get][post][dialog][get][get]")
    public void methodParse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function parse(tag, attribute, property, values) {\n"
            + "    log(values.map(function(value) {\n"
            + "      var elem = document.createElement(tag);\n"
            + "      if (value !== null) {\n"
            + "        elem.setAttribute(attribute, value);\n"
            + "      }\n"
            + "      return '[' + elem[property] + ']';\n"
            + "    }).join(''));\n"
            + "  }\n"
            + "  parse('form', 'method', 'method', [null, '', 'get', 'POST', 'Dialog', 'x', ' post']);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"post", "POST", "get", "abc", "get", ""})
    public void methodSet() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var form = document.createElement('form');\n"
            + "  ['POST', 'abc', ''].forEach(function(value) {\n"
            + "    form.method = value;\n"
            + "    log(form.method);\n"
            + "    log(form.getAttribute('method'));\n"
            + "  });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[application/x-www-form-urlencoded][application/x-www-form-urlencoded][text/plain][multipart/form-data][application/x-www-form-urlencoded]",
             "[application/x-www-form-urlencoded][text/plain]"})
    public void enctypeParse() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function parse(tag, attribute, property, values) {\n"
            + "    log(values.map(function(value) {\n"
            + "      var elem = document.createElement(tag);\n"
            + "      if (value !== null) {\n"
            + "        elem.setAttribute(attribute, value);\n"
            + "      }\n"
            + "      return '[' + elem[property] + ']';\n"
            + "    }).join(''));\n"
            + "  }\n"
            + "  parse('form', 'enctype', 'enctype', [null, '', 'TEXT/PLAIN', 'multipart/form-data', 'x']);\n"
            + "  parse('form', 'enctype', 'encoding', [null, 'Text/plain']);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * The action is normalized; Chrome encodes a '|' inside of the path.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"http://x.y/b%20c",
                       "http://x.y/a%7Cb?c|d%22"},
            FF = {"http://x.y/b%20c",
                       "http://x.y/a|b?c|d%22"},
            FF_ESR = {"http://x.y/b%20c",
                       "http://x.y/a|b?c|d%22"})
    public void actionEncoded() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var form = document.createElement('form');\n"
            + "  form.action = 'HTTP://X.y:80/a/../b c';\n"
            + "  log(form.action);\n"
            + "  form.action = 'http://x.y/a|b?c|d\"';\n"
            + "  log(form.action);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A control with the name 'submit' hides the method submit() (issue #502).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"object", "TypeError"})
    public void fieldNamedSubmitHidesMethod() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<form name='login' action='foo.html'><input type='submit' name='submit' value='GO'></form>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  log(typeof document.login.submit);\n"
            + "  try {\n"
            + "    document.login.submit();\n"
            + "    log('submitted');\n"
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
        assertEquals(1, getMockWebConnection().getRequestCount());
    }

    /**
     * The user is able to submit the form with the button, and a script has to use the method of the prototype
     * (issue #502).
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"foo.html?submit=GO", "foo.html?"})
    public void fieldNamedSubmitClickAndPrototype() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<form name='login' action='foo.html'><input type='submit' name='submit' value='GO' id='go'></form>\n"
            + "<button id='js' onclick='HTMLFormElement.prototype.submit.call(document.login)'>js</button>\n"
            + "</body></html>";
        getMockWebConnection().setDefaultResponse(DOCTYPE_HTML + "<html><head><title>done</title></head></html>");

        final WebDriver driver = loadPage2(html);
        driver.findElement(By.id("go")).click();
        assertTitle(driver, "done");
        assertEquals(URL_FIRST + getExpectedAlerts()[0], driver.getCurrentUrl());

        loadPage2(html);
        driver.findElement(By.id("js")).click();
        assertTitle(driver, "done");
        assertEquals(URL_FIRST + getExpectedAlerts()[1], driver.getCurrentUrl());
    }

    /**
     * The query of the request is empty, but there is a question mark.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo.html?")
    public void submitUrlGetNoData() throws Exception {
        submitUrl("", "<form method='get' action='foo.html'><input type='submit' id='go'></form>");
    }

    /**
     * A control without a name is no data.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo.html?")
    public void submitUrlGetControlWithoutName() throws Exception {
        submitUrl("", "<form method='get' action='foo.html'>"
                + "<input type='text' value='x'><input type='submit' id='go'></form>");
    }

    /**
     * The query of the action is always replaced.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo.html?")
    public void submitUrlGetNoDataActionWithQuery() throws Exception {
        submitUrl("", "<form method='get' action='foo.html?a=b'><input type='submit' id='go'></form>");
    }

    /**
     * The hash of the action is still there.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo.html?#x")
    public void submitUrlGetNoDataActionWithQueryAndHash() throws Exception {
        submitUrl("", "<form method='get' action='foo.html?a=b#x'><input type='submit' id='go'></form>");
    }

    /**
     * The query of the page is not part of the request.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("page.html?")
    public void submitUrlGetNoDataEmptyActionPageWithQuery() throws Exception {
        submitUrl("page.html?a=1", "<form method='get' action=''><input type='submit' id='go'></form>");
    }

    /**
     * The query of the page is not part of the request.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("page.html?")
    public void submitUrlGetNoDataNoActionPageWithQuery() throws Exception {
        submitUrl("page.html?a=1", "<form method='get' ><input type='submit' id='go'></form>");
    }

    /**
     * The query of the action is replaced by the data.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo.html?t=x")
    public void submitUrlGetDataActionWithQuery() throws Exception {
        submitUrl("", "<form method='get' action='foo.html?a=b'>"
                + "<input type='text' name='t' value='x'><input type='submit' id='go'></form>");
    }

    /**
     * For a post the url of the action is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo.html")
    public void submitUrlPostNoData() throws Exception {
        submitUrl("", "<form method='post' action='foo.html'><input type='submit' id='go'></form>");
    }

    /**
     * For a post the query of the action is not changed.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("foo.html?a=b")
    public void submitUrlPostNoDataActionWithQuery() throws Exception {
        submitUrl("", "<form method='post' action='foo.html?a=b'><input type='submit' id='go'></form>");
    }

    private void submitUrl(final String pageUrl, final String form) throws Exception {
        getMockWebConnection().setDefaultResponse(
                DOCTYPE_HTML + "<html><head><title>done</title></head><body></body></html>");

        final WebDriver driver = loadPage2(
                DOCTYPE_HTML + "<html><head><title></title></head><body>" + form + "</body></html>",
                new URL(URL_FIRST, pageUrl));
        driver.findElement(By.id("go")).click();
        assertTitle(driver, "done");

        assertEquals(URL_FIRST + getExpectedAlerts()[0], driver.getCurrentUrl());
    }
}
