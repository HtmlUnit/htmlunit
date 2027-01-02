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
package org.htmlunit.javascript.host.intl;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Locale}.
 *
 * @author Lai Quang Duong
 * @author Ronald Brill
 */
public class LocaleTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"en", "undefined", "undefined", "en", "en",
             "zh", "undefined", "Hant", "zh-Hant", "zh-Hant",
             "zh", "TW", "Hant", "zh-Hant-TW", "zh-Hant-TW",
             "ja", "JP", "undefined", "ja-JP", "ja-JP",
             "en", "US", "undefined", "en-US", "en-US",
             "ja-JP"})
    public void construction() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    function check(l) { log(l.language); log(l.region); log(l.script); log(l.baseName); log(l.toString()); }\n"
            + "    check(new Intl.Locale('en'));\n"
            + "    check(new Intl.Locale('zh-Hant'));\n"
            + "    check(new Intl.Locale('zh-Hant-TW'));\n"
            + "    check(new Intl.Locale('ja-JP'));\n"
            + "    check(new Intl.Locale('EN-US'));\n"
            + "    log(new Intl.Locale(new Intl.Locale('ja-JP')).toString());\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "RangeError", "RangeError", "RangeError",
             "invalid", "en-US", "RangeError", "RangeError"})
    public void constructorErrors() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function tryLocale(tag) { try { log(new Intl.Locale(tag).toString()); } catch(e) { logEx(e) } }\n"
            + "  function test() {\n"
            + "    try { new Intl.Locale(); } catch(e) { logEx(e) }\n"
            + "    tryLocale('123');\n"
            + "    tryLocale('');\n"
            + "    tryLocale('a');\n"
            + "    tryLocale('invalid');\n"
            + "    tryLocale(['en-US']);\n"
            + "    tryLocale([]);\n"
            + "    tryLocale(['en-US', 'fr']);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined", "undefined", "undefined", "undefined", "false",
             "buddhist", "emoji", "latn", "h23", "lower", "true",
             "ja", "JP", "Jpan", "japanese", "h12", "ja-Jpan-JP",
             "de", "phonebk", "de-u-co-phonebk",
             "th", "TH", "thai", "th-TH-u-nu-thai",
             "en", "upper", "en-u-kf-upper"})
    public void extensions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    function check(l) { log(l.calendar); log(l.collation); log(l.numberingSystem); log(l.hourCycle); log(l.caseFirst); log(l.numeric); }\n"
            + "    check(new Intl.Locale('en-US'));\n"
            + "    check(new Intl.Locale('en-US-u-ca-buddhist-co-emoji-nu-latn-hc-h23-kf-lower-kn-true'));\n"
            + "    var l = new Intl.Locale('ja-Jpan-JP-u-ca-japanese-hc-h12');\n"
            + "    log(l.language); log(l.region); log(l.script);\n"
            + "    log(l.calendar); log(l.hourCycle); log(l.baseName);\n"
            + "    var co = new Intl.Locale('de-u-co-phonebk');\n"
            + "    log(co.language); log(co.collation); log(co.toString());\n"
            + "    var nu = new Intl.Locale('th-TH-u-nu-thai');\n"
            + "    log(nu.language); log(nu.region); log(nu.numberingSystem); log(nu.toString());\n"
            + "    var kf = new Intl.Locale('en-u-kf-upper');\n"
            + "    log(kf.language); log(kf.caseFirst); log(kf.toString());\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"en", "true", "en-u-kn",
             "false", "en-u-kn-false",
             "false", "en-u-kn-false"})
    @HtmlUnitNYI(CHROME = {"en", "true", "en-u-kn-true",
                           "false", "en-u-kn-false",
                           "false", "en-u-kn-false"},
            EDGE = {"en", "true", "en-u-kn-true",
                    "false", "en-u-kn-false",
                    "false", "en-u-kn-false"},
            FF = {"en", "true", "en-u-kn-true",
                  "false", "en-u-kn-false",
                  "false", "en-u-kn-false"},
            FF_ESR = {"en", "true", "en-u-kn-true",
                      "false", "en-u-kn-false",
                      "false", "en-u-kn-false"})
    public void numeric() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var l = new Intl.Locale('en-u-kn-true');\n"
            + "    log(l.language); log(l.numeric); log(l.toString());\n"
            + "    var l1 = new Intl.Locale('en-u-kn-false');\n"
            + "    log(l1.numeric); log(l1.toString());\n"
            + "    var l2 = new Intl.Locale('en', {numeric: false});\n"
            + "    log(l2.numeric); log(l2.toString());\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"en", "RU", "Cyrl", "buddhist", "zhuyin", "thai", "h11", "true",
             "en", "CA", "en-CA",
             "en", "GB", "en-GB",
             "islamic", "en-US-u-ca-islamic",
             "buddhist", "en-US-u-ca-buddhist"})
    public void optionsOverride() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var l = new Intl.Locale('fr-Latn-CA', {\n"
            + "      language: 'en', script: 'Cyrl', region: 'RU',\n"
            + "      calendar: 'buddhist', collation: 'zhuyin',\n"
            + "      numberingSystem: 'thai', hourCycle: 'h11',\n"
            + "      numeric: true\n"
            + "    });\n"
            + "    log(l.language); log(l.region); log(l.script);\n"
            + "    log(l.calendar); log(l.collation); log(l.numberingSystem);\n"
            + "    log(l.hourCycle); log(l.numeric);\n"
            + "    var l1 = new Intl.Locale('fr-CA', {language: 'en'});\n"
            + "    log(l1.language); log(l1.region); log(l1.toString());\n"
            + "    var l2 = new Intl.Locale('en-US', {region: 'GB'});\n"
            + "    log(l2.language); log(l2.region); log(l2.toString());\n"
            + "    var l3 = new Intl.Locale('en-US', {calendar: 'islamic'});\n"
            + "    log(l3.calendar); log(l3.toString());\n"
            + "    var l4 = new Intl.Locale('en-US-u-ca-gregory', {calendar: 'buddhist'});\n"
            + "    log(l4.calendar); log(l4.toString());\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"RangeError", "RangeError", "RangeError", "RangeError", "RangeError"})
    public void invalidOptions() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    try { new Intl.Locale('en', {language: '123'}); } catch(e) { logEx(e) }\n"
            + "    try { new Intl.Locale('en', {region: 'TOOLONG'}); } catch(e) { logEx(e) }\n"
            + "    try { new Intl.Locale('en', {script: 'X'}); } catch(e) { logEx(e) }\n"
            + "    try { new Intl.Locale('en', {hourCycle: 'invalid'}); } catch(e) { logEx(e) }\n"
            + "    try { new Intl.Locale('en', {caseFirst: 'invalid'}); } catch(e) { logEx(e) }\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"ja-Jpan-JP-u-ca-japanese-hc-h12",
             "xja-Jpan-JP-u-ca-japanese-hc-h12",
             "ja-u-ca-japanese-hc-h12",
             "ja-Jpan-JP-u-ca-japanese-hc-h12",
             "ja-Jpan-JP"})
    public void minimizeMaximize() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var l = new Intl.Locale('ja-Jpan-JP-u-ca-japanese-hc-h12');\n"
            + "    log(l.toString());\n"
            + "    log('x' + l);\n"
            + "    log(l.minimize().toString());\n"
            + "    log(new Intl.Locale('ja-u-ca-japanese-hc-h12').maximize().toString());\n"
            + "    log(l.baseName);\n"
            + "  }\n"
            + "</script>\n"
            + "</head><body onload='test()'>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"en en-Latn-US en", "de de-Latn-DE de", "pt pt-Latn-BR pt", "fr fr-Latn-FR fr",
                "es es-Latn-ES es", "ja ja-Jpan-JP ja", "zh zh-Hans-CN zh", "ar ar-Arab-EG ar",
                "sr sr-Cyrl-RS sr", "fil fil-Latn-PH fil", "xx xx xx"})
    public void maximizeMinimizeLanguage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "['en', 'de', 'pt', 'fr', 'es', 'ja', 'zh', 'ar', 'sr', 'fil', 'xx'].forEach(function(tag) {\n"
            + "  var l = new Intl.Locale(tag);\n"
            + "  log(tag + ' ' + l.maximize() + ' ' + l.minimize());\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"zh-TW zh-Hant-TW zh-TW", "zh-Hant zh-Hant-TW zh-TW", "zh-Hant-TW zh-Hant-TW zh-TW",
                "zh-Hans-CN zh-Hans-CN zh", "sr-ME sr-Latn-ME sr-ME", "sr-Latn sr-Latn-RS sr-Latn",
                "sr-Latn-RS sr-Latn-RS sr-Latn", "en-GB en-Latn-GB en-GB", "en-Latn-GB en-Latn-GB en-GB",
                "en-Latn-US en-Latn-US en", "en-Shaw en-Shaw-GB en-Shaw",
                "en-Cyrl-GB en-Cyrl-GB en-Cyrl-GB", "es-419 es-Latn-419 es-419", "xx-Latn xx-Latn xx-Latn",
                "xx-US xx-US xx-US"})
    public void maximizeMinimizeScriptRegion() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "['zh-TW', 'zh-Hant', 'zh-Hant-TW', 'zh-Hans-CN', 'sr-ME', 'sr-Latn', 'sr-Latn-RS',\n"
            + " 'en-GB', 'en-Latn-GB', 'en-Latn-US', 'en-Shaw', 'en-Cyrl-GB', 'es-419', 'xx-Latn', 'xx-US'].forEach(function(tag) {\n"
            + "  var l = new Intl.Locale(tag);\n"
            + "  log(tag + ' ' + l.maximize() + ' ' + l.minimize());\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"und en-Latn-US en", "und-US en-Latn-US en", "und-Latn en-Latn-US en",
                "und-Cyrl ru-Cyrl-RU ru", "und-TW zh-Hant-TW zh-TW", "und-Latn-DE de-Latn-DE de"})
    public void maximizeMinimizeUndefinedLanguage() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "['und', 'und-US', 'und-Latn', 'und-Cyrl', 'und-TW', 'und-Latn-DE'].forEach(function(tag) {\n"
            + "  var l = new Intl.Locale(tag);\n"
            + "  log(tag + ' ' + l.maximize() + ' ' + l.minimize());\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"de-1996 de-Latn-DE-1996 de-1996",
                "de-Latn-DE-1996-u-co-phonebk de-Latn-DE-1996-u-co-phonebk de-1996-u-co-phonebk",
                "en-u-ca-gregory en-Latn-US-u-ca-gregory en-u-ca-gregory",
                "en-US-x-priv en-Latn-US-x-priv en-x-priv", "en-t-de en-Latn-US-t-de en-t-de"})
    public void maximizeMinimizeVariantExtension() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "['de-1996', 'de-Latn-DE-1996-u-co-phonebk', 'en-u-ca-gregory', 'en-US-x-priv', 'en-t-de'].forEach(function(tag) {\n"
            + "  var l = new Intl.Locale(tag);\n"
            + "  log(tag + ' ' + l.maximize() + ' ' + l.minimize());\n"
            + "});\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"zh Hant TW roc zh-Hant-TW", "zh undefined undefined zh", "true", "false",
                "zh-TW-u-ca-roc"})
    public void maximizeMinimizeProperties() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "var l = new Intl.Locale('zh-TW-u-ca-roc');\n"
            + "var max = l.maximize();\n"
            + "log(max.language + ' ' + max.script + ' ' + max.region + ' ' + max.calendar + ' ' + max.baseName);\n"
            + "var min = new Intl.Locale('zh-Hans-CN').minimize();\n"
            + "log(min.language + ' ' + min.script + ' ' + min.region + ' ' + min.baseName);\n"
            + "log(max instanceof Intl.Locale);\n"
            + "log(max === l);\n"
            + "log(l.toString());\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
