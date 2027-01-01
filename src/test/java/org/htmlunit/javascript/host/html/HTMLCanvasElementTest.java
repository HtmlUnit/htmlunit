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

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

/**
 * Unit tests for {@link HTMLCanvasElement}.
 *
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 */
public class HTMLCanvasElementTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "number", "150", "number", "[object CanvasRenderingContext2D]"})
    public void test() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var canvas = document.getElementById('myCanvas');\n"
            + "        log(canvas.width);\n"
            + "        log(typeof canvas.width);\n"
            + "        log(canvas.height);\n"
            + "        log(typeof canvas.height);\n"
            + "        if (canvas.getContext){\n"
            + "          var ctx = canvas.getContext('2d');\n"
            + "          log(ctx);\n"
            + "        }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'><canvas id='myCanvas'></canvas></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "data:image/png;base64,"
                    + "iVBORw0KGgoAAAANSUhEUgAAASwAAACWCAYAAABkW7XSAAAF2UlEQVR4AezU227bOhAFUOP8/0efvDhokNiWRJGcyyoKtL"
                    + "ElcmbtYP/38IcAAQJJBBRWkqCMSYDA46Gw/BYQIJBGQGGliWp8UCcQyC6gsLInaH4CjQQUVqOwrUogu4DCyp6g+Qn8JVD0"
                    + "M4VVNFhrEagooLAqpmonAkUFFFbRYK1FoKKAwvorVZ8RIBBSQGGFjMVQBAj8JaCw/lLxGQECIQUUVshYDLVOwE2ZBBRWpr"
                    + "TMSqC5gMJq/gtgfQKZBBRWprTMSqC5wGBhNdezPgECSwUU1lJulxEgMCKgsEb0vEuAwFIBhbWUO/VlhiewXUBhbY/AAAQI"
                    + "HBVQWEelPEeAwHYBhbU9AgMQiCcQdSKFFTUZcxEg8EtAYf0i8QEBAlEFFFbUZMxFgMAvAYX1i2T8AycQIDBHQGHNcXUqAQ"
                    + "ITBBTWBFRHEiAwR0BhzXF1ahcBey4VUFhLuV1GgMCIgMIa0fMuAQJLBRTWUm6XESAwIrC3sEYm9y4BAu0EFFa7yC1MIK+A"
                    + "wsqbnckJtBNQWO0i37WwewmMCyiscUMnECCwSEBhLYJ2DQEC4wIKa9zQCQQI/BSY9pPCmkbrYAIE7hZQWHeLOo8AgWkCCm"
                    + "sarYMJELhbQGHdLTp+nhMIEHghoLBewPiYAIF4AgorXiYmIkDghYDCegHjYwIrBNxxTkBhnfPyNAECGwUU1kZ8VxMgcE5A"
                    + "YZ3z8jQBAhsFUhfWRjdXEyCwQUBhbUB3JQEC1wQU1jU3bxEgsEFAYW1Ad+UFAa8Q+BJQWF8I/hIgkENAYeXIyZQECHwJKK"
                    + "wvBH8JEIgk8HoWhfXaxjcECAQTUFjBAjEOAQKvBRTWaxvfECAQTEBhBQtkfBwnEKgroLDqZmszAuUEFFa5SC1EoK6Awqqb"
                    + "rc3qC7TbUGG1i9zCBPIKKKy82ZmcQDsBhdUucgsTyCvQubDypmZyAk0FFFbT4K1NIKOAwsqYmpkJNBVQWE2D77a2fWsIKK"
                    + "waOdqCQAsBhdUiZksSqCGgsGrkaAsCLQQOFVYLCUsSIBBeQGGFj8iABAg8BRTWU8K/BAiEF1BY4SNaPKDrCAQWUFiBwzEa"
                    + "AQI/BRTWTw8/ESAQWEBhBQ7HaATmCuQ7XWHly8zEBNoKKKy20VucQD4BhZUvMxMTaCugsC5H70UCBFYLKKzV4u4jQOCygM"
                    + "K6TOdFAgRWCyis1eLuyyhg5iACCitIEMYgQOCzgML6bOQJAgSCCCisIEEYgwCBzwIrCuvzFJ4gQIDAAQGFdQDJIwQIxBBQ"
                    + "WDFyMAUBAgcEFNYBJI8cF/AkgZkCCmumrrMJELhVQGHdyukwAgRmCiismbrOJlBZYMNuCmsDuisJELgmoLCuuXmLAIENAg"
                    + "prA7orCRC4JqCwrrmNv+UEAgROCyis02ReIEBgl4DC2iXvXgIETgsorNNkXiBwVsDzdwkorLsknUOAwHQBhTWd2AUECNwl"
                    + "oLDuknQOAQLTBRIU1nQDFxAgkERAYSUJypgECDweCstvAQECaQQUVpqoWgxqSQJvBRTWWx5fEiAQSUBhRUrDLAQIvBVQWG"
                    + "95fEmAwCyBK+cqrCtq3iFAYIuAwtrC7lICBK4IKKwrat4hQGCLgMLawj5+qRMIdBRQWB1TtzOBpAIKK2lwxibQUUBhdUzd"
                    + "zrkETPstoLC+KfyHAIHoAgorekLmI0DgW0BhfVP4DwEC0QXqF1b0BMxHgMBhAYV1mMqDBAjsFlBYuxNwPwEChwUU1mEqD8"
                    + "YXMGF1AYVVPWH7ESgkoLAKhWkVAtUFFFb1hO1HoJDAP4VVaCurECBQUkBhlYzVUgRqCiismrnaikBJAYVVMtaPS3mAQEoB"
                    + "hZUyNkMT6CmgsHrmbmsCKQUUVsrYDE3guEClJxVWpTTtQqC4gMIqHrD1CFQSUFiV0rQLgeICCutDwL4mQCCOgMKKk4VJCB"
                    + "D4IKCwPgD5mgCBOAIKK04WJtkt4P7wAgorfEQGJEDgKaCwnhL+JUAgvIDCCh+RAQkQeAr8DwAA//+Cw3OPAAAABklEQVQD"
                    + "AOx/AS0pote3AAAAAElFTkSuQmCC",
            FF = "data:image/png;base64,"
                    + "iVBORw0KGgoAAAANSUhEUgAAASwAAACWCAYAAABkW7XSAAAEYklEQVR4Xu3UAQkAAAwCwdm/9HI83BLIOdw5AgQIRAQWyS"
                    + "kmAQIEzmB5AgIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAj"
                    + "YLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QI"
                    + "BARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBY"
                    + "foAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEi"
                    + "BgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmq"
                    + "BCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYL"
                    + "AyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBA"
                    + "RsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfo"
                    + "AAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBg"
                    + "sPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBC"
                    + "VAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAy"
                    + "VQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARs"
                    + "BgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAA"
                    + "gYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsP"
                    + "wAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVA"
                    + "wGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlACBB1YxAJfjJb2jAAAAAElFTkSuQmCC",
            FF_ESR = "data:image/png;base64,"
                    + "iVBORw0KGgoAAAANSUhEUgAAASwAAACWCAYAAABkW7XSAAAEYklEQVR4Xu3UAQkAAAwCwdm/9HI83BLIOdw5AgQIRAQWyS"
                    + "kmAQIEzmB5AgIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAj"
                    + "YLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QI"
                    + "BARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBY"
                    + "foAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEi"
                    + "BgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmq"
                    + "BCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYL"
                    + "AyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBA"
                    + "RsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfo"
                    + "AAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBg"
                    + "sPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBC"
                    + "VAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAy"
                    + "VQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARs"
                    + "BgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAA"
                    + "gYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsP"
                    + "wAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVA"
                    + "wGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlACBB1YxAJfjJb2jAAAAAElFTkSuQmCC")
    public void toDataUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body><canvas id='myCanvas'></canvas>\n"
            + LOG_TEXTAREA
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "try {\n"
            + "  var canvas = document.getElementById('myCanvas');\n"
            + "  log(canvas.toDataURL());\n"
            + "}\n"
            + "catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTextArea2(html);
    }


    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts(DEFAULT = "data:image/png;base64,"
                    + "iVBORw0KGgoAAAANSUhEUgAAASwAAACWCAYAAABkW7XSAAAF2UlEQVR4AezU227bOhAFUOP8/0efvDhokNiWRJGcyyoKtL"
                    + "ElcmbtYP/38IcAAQJJBBRWkqCMSYDA46Gw/BYQIJBGQGGliWp8UCcQyC6gsLInaH4CjQQUVqOwrUogu4DCyp6g+Qn8JVD0"
                    + "M4VVNFhrEagooLAqpmonAkUFFFbRYK1FoKKAwvorVZ8RIBBSQGGFjMVQBAj8JaCw/lLxGQECIQUUVshYDLVOwE2ZBBRWpr"
                    + "TMSqC5gMJq/gtgfQKZBBRWprTMSqC5wGBhNdezPgECSwUU1lJulxEgMCKgsEb0vEuAwFIBhbWUO/VlhiewXUBhbY/AAAQI"
                    + "HBVQWEelPEeAwHYBhbU9AgMQiCcQdSKFFTUZcxEg8EtAYf0i8QEBAlEFFFbUZMxFgMAvAYX1i2T8AycQIDBHQGHNcXUqAQ"
                    + "ITBBTWBFRHEiAwR0BhzXF1ahcBey4VUFhLuV1GgMCIgMIa0fMuAQJLBRTWUm6XESAwIrC3sEYm9y4BAu0EFFa7yC1MIK+A"
                    + "wsqbnckJtBNQWO0i37WwewmMCyiscUMnECCwSEBhLYJ2DQEC4wIKa9zQCQQI/BSY9pPCmkbrYAIE7hZQWHeLOo8AgWkCCm"
                    + "sarYMJELhbQGHdLTp+nhMIEHghoLBewPiYAIF4AgorXiYmIkDghYDCegHjYwIrBNxxTkBhnfPyNAECGwUU1kZ8VxMgcE5A"
                    + "YZ3z8jQBAhsFUhfWRjdXEyCwQUBhbUB3JQEC1wQU1jU3bxEgsEFAYW1Ad+UFAa8Q+BJQWF8I/hIgkENAYeXIyZQECHwJKK"
                    + "wvBH8JEIgk8HoWhfXaxjcECAQTUFjBAjEOAQKvBRTWaxvfECAQTEBhBQtkfBwnEKgroLDqZmszAuUEFFa5SC1EoK6Awqqb"
                    + "rc3qC7TbUGG1i9zCBPIKKKy82ZmcQDsBhdUucgsTyCvQubDypmZyAk0FFFbT4K1NIKOAwsqYmpkJNBVQWE2D77a2fWsIKK"
                    + "waOdqCQAsBhdUiZksSqCGgsGrkaAsCLQQOFVYLCUsSIBBeQGGFj8iABAg8BRTWU8K/BAiEF1BY4SNaPKDrCAQWUFiBwzEa"
                    + "AQI/BRTWTw8/ESAQWEBhBQ7HaATmCuQ7XWHly8zEBNoKKKy20VucQD4BhZUvMxMTaCugsC5H70UCBFYLKKzV4u4jQOCygM"
                    + "K6TOdFAgRWCyis1eLuyyhg5iACCitIEMYgQOCzgML6bOQJAgSCCCisIEEYgwCBzwIrCuvzFJ4gQIDAAQGFdQDJIwQIxBBQ"
                    + "WDFyMAUBAgcEFNYBJI8cF/AkgZkCCmumrrMJELhVQGHdyukwAgRmCiismbrOJlBZYMNuCmsDuisJELgmoLCuuXmLAIENAg"
                    + "prA7orCRC4JqCwrrmNv+UEAgROCyis02ReIEBgl4DC2iXvXgIETgsorNNkXiBwVsDzdwkorLsknUOAwHQBhTWd2AUECNwl"
                    + "oLDuknQOAQLTBRIU1nQDFxAgkERAYSUJypgECDweCstvAQECaQQUVpqoWgxqSQJvBRTWWx5fEiAQSUBhRUrDLAQIvBVQWG"
                    + "95fEmAwCyBK+cqrCtq3iFAYIuAwtrC7lICBK4IKKwrat4hQGCLgMLawj5+qRMIdBRQWB1TtzOBpAIKK2lwxibQUUBhdUzd"
                    + "zrkETPstoLC+KfyHAIHoAgorekLmI0DgW0BhfVP4DwEC0QXqF1b0BMxHgMBhAYV1mMqDBAjsFlBYuxNwPwEChwUU1mEqD8"
                    + "YXMGF1AYVVPWH7ESgkoLAKhWkVAtUFFFb1hO1HoJDAP4VVaCurECBQUkBhlYzVUgRqCiismrnaikBJAYVVMtaPS3mAQEoB"
                    + "hZUyNkMT6CmgsHrmbmsCKQUUVsrYDE3guEClJxVWpTTtQqC4gMIqHrD1CFQSUFiV0rQLgeICCutDwL4mQCCOgMKKk4VJCB"
                    + "D4IKCwPgD5mgCBOAIKK04WJtkt4P7wAgorfEQGJEDgKaCwnhL+JUAgvIDCCh+RAQkQeAr8DwAA//+Cw3OPAAAABklEQVQD"
                    + "AOx/AS0pote3AAAAAElFTkSuQmCC",
            FF = "data:image/png;base64,"
                    + "iVBORw0KGgoAAAANSUhEUgAAASwAAACWCAYAAABkW7XSAAAEYklEQVR4Xu3UAQkAAAwCwdm/9HI83BLIOdw5AgQIRAQWyS"
                    + "kmAQIEzmB5AgIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAj"
                    + "YLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QI"
                    + "BARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBY"
                    + "foAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEi"
                    + "BgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmq"
                    + "BCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYL"
                    + "AyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBA"
                    + "RsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfo"
                    + "AAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBg"
                    + "sPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBC"
                    + "VAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAy"
                    + "VQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARs"
                    + "BgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAA"
                    + "gYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsP"
                    + "wAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVA"
                    + "wGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlACBB1YxAJfjJb2jAAAAAElFTkSuQmCC",
            FF_ESR = "data:image/png;base64,"
                    + "iVBORw0KGgoAAAANSUhEUgAAASwAAACWCAYAAABkW7XSAAAEYklEQVR4Xu3UAQkAAAwCwdm/9HI83BLIOdw5AgQIRAQWyS"
                    + "kmAQIEzmB5AgIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAj"
                    + "YLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QI"
                    + "BARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBY"
                    + "foAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEi"
                    + "BgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmq"
                    + "BCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYL"
                    + "AyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBA"
                    + "RsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfo"
                    + "AAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBg"
                    + "sPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBC"
                    + "VAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAy"
                    + "VQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARs"
                    + "BgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAA"
                    + "gYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsP"
                    + "wAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVA"
                    + "wGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlACBB1YxAJfjJb2jAAAAAElFTkSuQmCC")
    public void toDataUrlPng() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<body><canvas id='myCanvas'></canvas>\n"
            + LOG_TEXTAREA
            + "<script>\n"
            + LOG_TEXTAREA_FUNCTION
            + "try {\n"
            + "  var canvas = document.getElementById('myCanvas');\n"
            + "  log(canvas.toDataURL('image/png'));\n"
            + "}\n"
            + "catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body>\n"
            + "</html>";
        loadPageVerifyTextArea2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"[object CanvasRenderingContext2D]", "[object WebGLRenderingContext]",
             "[object WebGLRenderingContext]", "[object WebGL2RenderingContext]", "null", "null"})
    @HtmlUnitNYI(CHROME = {"[object CanvasRenderingContext2D]", "null", "null", "null", "null", "null"},
            EDGE = {"[object CanvasRenderingContext2D]", "null", "null", "null", "null", "null"},
            FF = {"[object CanvasRenderingContext2D]", "null", "null", "null", "null", "null"},
            FF_ESR = {"[object CanvasRenderingContext2D]", "null", "null", "null", "null", "null"})
    public void getContext() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var canvas = document.createElement('canvas');\n"
            + "        if (canvas.getContext){\n"
            + "          log(document.createElement('canvas').getContext('2d'));\n"
            + "          log(document.createElement('canvas').getContext('webgl'));\n"
            + "          log(document.createElement('canvas').getContext('experimental-webgl'));\n"
            + "          log(document.createElement('canvas').getContext('webgl2'));\n"
            + "          log(document.createElement('canvas').getContext('experimental-webgl2'));\n"
            + "          log(document.createElement('canvas').getContext('abcdefg'));\n"
            + "        }\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'></body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Was throwing exception as of HU 2.18.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("[object CanvasRenderingContext2D]")
    public void getContextShouldNotThrowForSize0() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<canvas id='it' width=0 height=0></canvas>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var canvas = document.getElementById('it');\n"
            + "if (canvas.getContext){\n"
            + "  log(canvas.getContext('2d'));\n"
            + "}\n"
            + "</script>\n"
            + "</body></html>\n";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"3", "3"})
    public void getWidthDot() throws Exception {
        getWidth("3.1");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"3", "3"})
    public void getWidthDigitAlpha() throws Exception {
        getWidth("3a1");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "150"})
    public void getWidthAlphaDigit() throws Exception {
        getWidth("a7");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "150"})
    public void getWidthAlpha() throws Exception {
        getWidth("abb");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2147483647", "2147483647"})
    public void getWidthMax() throws Exception {
        getWidth("2147483647");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "150"})
    public void getWidthOverflowInt() throws Exception {
        getWidth("2147483648");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "150"})
    public void getWidthOverflowIntDigits() throws Exception {
        getWidth("3000000000");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "150"})
    public void getWidthOverflowLong() throws Exception {
        getWidth("99999999999999999999999");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"5", "5"})
    public void getWidthPlus() throws Exception {
        getWidth("+5");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "150"})
    public void getWidthNegative() throws Exception {
        getWidth("-5");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0", "0"})
    public void getWidthNegativeZero() throws Exception {
        getWidth("-0");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"7", "7"})
    public void getWidthWhitespace() throws Exception {
        getWidth(" &#9;&#10;7 ");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "150"})
    public void getWidthNonAsciiDigit() throws Exception {
        getWidth("&#1635;");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"300", "150"})
    public void getWidthEmpty() throws Exception {
        getWidth("");
    }

    private void getWidth(final String value) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "  <head>\n"
            + "    <script>\n"
            + LOG_TITLE_FUNCTION
            + "      function test() {\n"
            + "        var canvas = document.getElementById('myId');\n"
            + "        log(canvas.width);\n"
            + "        log(canvas.height);\n"
            + "      }\n"
            + "    </script>\n"
            + "  </head>\n"
            + "  <body onload='test()'>\n"
            + "  <canvas id='myId' width='" + value + "' height='" + value + "'></canvas>\n"
            + "  </body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2147483647-2147483647", "300-300", "300-300", "0-0", "300-300", "1-1"})
    public void setWidth() throws Exception {
        setDimension("width");
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"2147483647-2147483647", "150-150", "150-150", "0-0", "150-150", "1-1"})
    public void setHeight() throws Exception {
        setDimension("height");
    }

    private void setDimension(final String property) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<canvas id='myId'></canvas>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  var canvas = document.getElementById('myId');\n"
            + "  [2147483647, 2147483648, 3000000000, 4294967296, -1, 1.9].forEach(function(value) {\n"
            + "    canvas." + property + " = value;\n"
            + "    log(canvas." + property + " + '-' + canvas.getAttribute('" + property + "'));\n"
            + "  });\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"data:image/png;base64,iVBO", "data:image/jpeg;base64,/9j", "data:image/jpeg;base64,/9j",
                "data:image/png;base64,iVBO", "data:image/png;base64,iVBO", "data:image/png;base64,iVBO",
                "data:image/png;base64,iVBO", "data:image/png;base64,iVBO", "data:image/png;base64,iVBO",
                "data:image/png;base64,iVBO"})
    public void toDataUrlTypes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = 5;\n"
            + "    canvas.height = 5;\n"
            + "    canvas.getContext('2d').fillRect(0, 0, 5, 5);\n"
            + "\n"
            + "    log(canvas.toDataURL('image/png').substring(0, 26));\n"
            + "    log(canvas.toDataURL('image/jpeg').substring(0, 26));\n"
            + "    log(canvas.toDataURL('IMAGE/JPEG').substring(0, 26));\n"
            + "    for (var type of ['image/jpg', 'image/gif', 'image/bmp', 'x/y', '', null, undefined]) {\n"
            + "      log(canvas.toDataURL(type).substring(0, 26));\n"
            + "    }\n"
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
    @Alerts("data:image/webp;base64,")
    @HtmlUnitNYI(CHROME = "data:image/png;base64,",
            EDGE = "data:image/png;base64,",
            FF = "data:image/png;base64,",
            FF_ESR = "data:image/png;base64,")
    public void toDataUrlWebp() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    log(canvas.toDataURL('image/webp').split(',')[0] + ',');\n"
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
    @Alerts({"data:,", "data:,", "data:,", "data:,", "data:,", "data:,", "data:,", "data:,", "data:,"})
    public void toDataUrlSize0() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    for (var size of [[0, 0], [0, 5], [5, 0]]) {\n"
            + "      var canvas = document.createElement('canvas');\n"
            + "      canvas.width = size[0];\n"
            + "      canvas.height = size[1];\n"
            + "      log(canvas.toDataURL());\n"
            + "      log(canvas.toDataURL('image/jpeg'));\n"
            + "      canvas.getContext('2d');\n"
            + "      log(canvas.toDataURL());\n"
            + "    }\n"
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
    @Alerts({"7x3", "data:image/jpeg;base64,/9j", "true"})
    public void toDataUrlWithoutContext() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = 7;\n"
            + "    canvas.height = 3;\n"
            + "\n"
            + "    // the size is part of the png header\n"
            + "    var png = atob(canvas.toDataURL().split(',')[1]);\n"
            + "    log(png.charCodeAt(19) + 'x' + png.charCodeAt(23));\n"
            + "    log(canvas.toDataURL('image/jpeg').substring(0, 26));\n"
            + "    log(canvas.getContext('2d') !== null);\n"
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
    @Alerts({"true", "true", "true", "true", "true", "true", "true", "true", "true", "true"})
    public void toDataUrlQuality() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = 50;\n"
            + "    canvas.height = 50;\n"
            + "    var ctx = canvas.getContext('2d');\n"
            + "    for (var i = 0; i < 50; i++) {\n"
            + "      ctx.fillStyle = 'rgb(' + i * 5 + ',' + (255 - i * 5) + ',99)';\n"
            + "      ctx.fillRect(i, i % 7, 3, 50);\n"
            + "    }\n"
            + "\n"
            + "    var size = quality => canvas.toDataURL('image/jpeg', quality).length;\n"
            + "    log(size(0.1) < size());\n"
            + "    log(size(1) > size());\n"
            + "    log(size(0.92) === size());\n"
            + "    for (var quality of [-1, 2, NaN, '0.1', null, {}]) {\n"
            + "      log(size(quality) === size());\n"
            + "    }\n"
            + "    log(canvas.toDataURL('image/png', 0.1) === canvas.toDataURL());\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * There is no transparency; the background of a jpeg is black.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"0,0,0,255", "true"})
    public void toDataUrlJpegBackground() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = 32;\n"
            + "    canvas.height = 16;\n"
            + "    var ctx = canvas.getContext('2d');\n"
            + "    ctx.fillStyle = 'white';\n"
            + "    ctx.fillRect(16, 0, 16, 16);\n"
            + "\n"
            + "    var img = new Image();\n"
            + "    img.onload = function() {\n"
            + "      var ctx2 = document.createElement('canvas').getContext('2d');\n"
            + "      ctx2.drawImage(img, 0, 0);\n"
            + "      log(Array.from(ctx2.getImageData(4, 4, 1, 1).data).join());\n"
            + "      log(ctx2.getImageData(28, 8, 1, 1).data[0] > 250);\n"
            + "    };\n"
            + "    img.src = canvas.toDataURL('image/jpeg');\n"
            + "  }\n"
            + "</script>\n"
            + "</head>\n"
            + "<body onload='test()'></body></html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined: [object Blob] image/png true", "image/png: [object Blob] image/png true",
                "image/jpeg: [object Blob] image/jpeg true", "IMAGE/JPEG: [object Blob] image/jpeg true",
                "image/gif: [object Blob] image/png true", "x/y: [object Blob] image/png true",
                "null: [object Blob] image/png true"})
    public void toBlobTypes() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function create(width, height) {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = width;\n"
            + "    canvas.height = height;\n"
            + "    canvas.getContext('2d').fillRect(0, 0, width, height);\n"
            + "    return canvas;\n"
            + "  }\n"
            + "\n"
            + "  function desc(blob) {\n"
            + "    return blob === null ? 'null' : blob.toString() + ' ' + blob.type + ' ' + (blob.size > 0);\n"
            + "  }\n"
            + "\n"
            + "\n"
            + "  function next(types) {\n"
            + "    if (types.length > 0) {\n"
            + "      create(5, 5).toBlob(function(blob) {\n"
            + "        log(types[0] + ': ' + desc(blob));\n"
            + "        next(types.slice(1));\n"
            + "      }, types[0]);\n"
            + "    }\n"
            + "  }\n"
            + "\n"
            + "  function test() {\n"
            + "    next([undefined, 'image/png', 'image/jpeg', 'IMAGE/JPEG', 'image/gif', 'x/y', null]);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "null"})
    public void toBlobSize0() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function create(width, height) {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = width;\n"
            + "    canvas.height = height;\n"
            + "    canvas.getContext('2d').fillRect(0, 0, width, height);\n"
            + "    return canvas;\n"
            + "  }\n"
            + "\n"
            + "  function desc(blob) {\n"
            + "    return blob === null ? 'null' : blob.toString() + ' ' + blob.type + ' ' + (blob.size > 0);\n"
            + "  }\n"
            + "\n"
            + "\n"
            + "  function test() {\n"
            + "    create(0, 0).toBlob(function(blob) {\n"
            + "      log(desc(blob));\n"
            + "      create(5, 0).toBlob(function(blob) {\n"
            + "        log(desc(blob));\n"
            + "      }, 'image/jpeg');\n"
            + "    });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Blob] image/png true")
    public void toBlobWithoutContext() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function create(width, height) {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = width;\n"
            + "    canvas.height = height;\n"
            + "    canvas.getContext('2d').fillRect(0, 0, width, height);\n"
            + "    return canvas;\n"
            + "  }\n"
            + "\n"
            + "  function desc(blob) {\n"
            + "    return blob === null ? 'null' : blob.toString() + ' ' + blob.type + ' ' + (blob.size > 0);\n"
            + "  }\n"
            + "\n"
            + "\n"
            + "  function test() {\n"
            + "    document.createElement('canvas').toBlob(function(blob) { log(desc(blob)); });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"result undefined", "callback undefined 1"})
    public void toBlobIsAsync() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function create(width, height) {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = width;\n"
            + "    canvas.height = height;\n"
            + "    canvas.getContext('2d').fillRect(0, 0, width, height);\n"
            + "    return canvas;\n"
            + "  }\n"
            + "\n"
            + "  function desc(blob) {\n"
            + "    return blob === null ? 'null' : blob.toString() + ' ' + blob.type + ' ' + (blob.size > 0);\n"
            + "  }\n"
            + "\n"
            + "\n"
            + "  function test() {\n"
            + "    var res = create(5, 5).toBlob(function(blob) {\n"
            + "      'use strict';\n"
            + "      log('callback ' + this + ' ' + arguments.length);\n"
            + "    });\n"
            + "    log('result ' + res);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true"})
    public void toBlobSnapshot() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function create(width, height) {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = width;\n"
            + "    canvas.height = height;\n"
            + "    canvas.getContext('2d').fillRect(0, 0, width, height);\n"
            + "    return canvas;\n"
            + "  }\n"
            + "\n"
            + "  function desc(blob) {\n"
            + "    return blob === null ? 'null' : blob.toString() + ' ' + blob.type + ' ' + (blob.size > 0);\n"
            + "  }\n"
            + "\n"
            + "\n"
            + "  function test() {\n"
            + "    var canvas = create(5, 5);\n"
            + "    var url = canvas.toDataURL();\n"
            + "    canvas.toBlob(function(blob) {\n"
            + "      log(canvas.toDataURL() === url);\n"
            + "      var reader = new FileReader();\n"
            + "      reader.onload = function() { log(reader.result === url); };\n"
            + "      reader.readAsDataURL(blob);\n"
            + "    });\n"
            + "    canvas.getContext('2d').clearRect(0, 0, 5, 5);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void toBlobQuality() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function create(width, height) {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = width;\n"
            + "    canvas.height = height;\n"
            + "    canvas.getContext('2d').fillRect(0, 0, width, height);\n"
            + "    return canvas;\n"
            + "  }\n"
            + "\n"
            + "  function desc(blob) {\n"
            + "    return blob === null ? 'null' : blob.toString() + ' ' + blob.type + ' ' + (blob.size > 0);\n"
            + "  }\n"
            + "\n"
            + "\n"
            + "  function test() {\n"
            + "    var canvas = create(50, 50);\n"
            + "    var ctx = canvas.getContext('2d');\n"
            + "    for (var i = 0; i < 50; i++) {\n"
            + "      ctx.fillStyle = 'rgb(' + i * 5 + ',' + (255 - i * 5) + ',99)';\n"
            + "      ctx.fillRect(i, i % 7, 3, 50);\n"
            + "    }\n"
            + "    canvas.toBlob(function(low) {\n"
            + "      canvas.toBlob(function(blob) {\n"
            + "        log(low.size < blob.size);\n"
            + "      }, 'image/jpeg');\n"
            + "    }, 'image/jpeg', 0.1);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        final WebDriver driver = loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, driver, getExpectedAlerts());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError", "TypeError", "TypeError", "TypeError", "TypeError"})
    public void toBlobInvalidCallback() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function create(width, height) {\n"
            + "    var canvas = document.createElement('canvas');\n"
            + "    canvas.width = width;\n"
            + "    canvas.height = height;\n"
            + "    canvas.getContext('2d').fillRect(0, 0, width, height);\n"
            + "    return canvas;\n"
            + "  }\n"
            + "\n"
            + "  function desc(blob) {\n"
            + "    return blob === null ? 'null' : blob.toString() + ' ' + blob.type + ' ' + (blob.size > 0);\n"
            + "  }\n"
            + "\n"
            + "\n"
            + "  function test() {\n"
            + "    var canvas = create(5, 5);\n"
            + "    try {\n"
            + "      canvas.toBlob();\n"
            + "      log('no error');\n"
            + "    } catch(e) { log(e.name); }\n"
            + "\n"
            + "    for (var callback of [undefined, null, 5, 'a', {}]) {\n"
            + "      try {\n"
            + "        canvas.toBlob(callback);\n"
            + "        log('no error');\n"
            + "      } catch(e) { log(e.name); }\n"
            + "    }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
