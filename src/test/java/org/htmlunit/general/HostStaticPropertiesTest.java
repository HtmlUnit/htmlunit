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
package org.htmlunit.general;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests all static functions and properties of the host objects (e.g. {@code URL.canParse()}).
 * These are properties of the constructor and therefore not part of {@link ElementPropertiesTest}
 * (properties of an instance) and {@link ElementOwnPropertiesTest} (properties of the prototype).
 * The constants are checked by {@link HostConstantsTest}.
 *
 * @author Ronald Brill
 */
public class HostStaticPropertiesTest extends WebDriverTestCase {

    /**
     * Logs all static functions and properties of the given object.
     *
     * @param className the name of the constructor or namespace object
     * @throws Exception if the test fails
     */
    private void test(final String className) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body>\n"
                + LOG_TEXTAREA
                + "<script>\n"
                + LOG_TEXTAREA_FUNCTION
                + "  try {\n"
                + "    process(" + className + ");\n"
                + "  } catch(e) { logEx(e); }\n"
                + "\n"
                + "  function process(object) {\n"
                + "    var ignored = ['length', 'name', 'prototype', 'arguments', 'arity', 'caller'];\n"
                + "    var all = [];\n"
                + "    var props = Object.getOwnPropertyNames(object);\n"
                + "    for (var i = 0; i < props.length; i++) {\n"
                + "      var property = props[i];\n"
                + "      if (ignored.indexOf(property) > -1) {\n"
                + "        continue;\n"
                + "      }\n"
                + "\n"
                + "      var desc = Object.getOwnPropertyDescriptor(object, property);\n"
                + "      if (desc.get === undefined && typeof desc.value == 'number') {\n"
                + "        // constants are checked by HostConstantsTest\n"
                + "        continue;\n"
                + "      }\n"
                + "\n"
                + "      if (desc.get === undefined && typeof desc.value == 'function') {\n"
                + "        all.push(property + '()');\n"
                + "      } else {\n"
                + "        property += '[';\n"
                + "        if (desc.get != undefined) property += 'G';\n"
                + "        if (desc.set != undefined) property += 'S';\n"
                + "        if (desc.writable) property += 'W';\n"
                + "        if (desc.configurable) property += 'C';\n"
                + "        if (desc.enumerable) property += 'E';\n"
                + "        property += ']';\n"
                + "        all.push(property);\n"
                + "      }\n"
                + "    }\n"
                + "    all.sort(sortFunction);\n"
                + "    log(all.length == 0 ? '-' : all);\n"
                + "  }\n"
                + "  function sortFunction(s1, s2) {\n"
                + "    var s1lc = s1.toLowerCase();\n"
                + "    var s2lc = s2.toLowerCase();\n"
                + "    if (s1lc > s2lc) { return 1; }\n"
                + "    if (s1lc < s2lc) { return -1; }\n"
                + "    return s1 > s2 ? 1 : -1;\n"
                + "  }\n"
                + "</script>\n"
                + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * Test {@code AbortSignal}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abort(),any(),timeout()")
    public void abortSignal() throws Exception {
        test("AbortSignal");
    }

    /**
     * Test {@code Credential}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "isConditionalMediationAvailable()",
            FF = "-",
            FF_ESR = "-")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void credential() throws Exception {
        test("Credential");
    }

    /**
     * Test {@code CSS}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "cap(),ch(),cm(),cqb(),cqh(),cqi(),cqmax(),cqmin(),cqw(),deg(),dpcm(),dpi(),dppx(),dvb(),"
                    + "dvh(),dvi(),dvmax(),dvmin(),dvw(),em(),escape(),ex(),fr(),grad(),highlights[GCE],Hz(),"
                    + "ic(),in(),kHz(),lh(),lvb(),lvh(),lvi(),lvmax(),lvmin(),lvw(),mm(),ms(),number(),"
                    + "paintWorklet[GCE],pc(),percent(),pt(),px(),Q(),rad(),rcap(),rch(),registerProperty(),"
                    + "rem(),rex(),ric(),rlh(),s(),supports(),svb(),svh(),svi(),svmax(),svmin(),svw(),turn(),"
                    + "vb(),vh(),vi(),vmax(),vmin(),vw(),x()",
            FF = "cap(),ch(),cm(),cqb(),cqh(),cqi(),cqmax(),cqmin(),cqw(),deg(),dpcm(),dpi(),dppx(),dvb(),dvh(),"
                + "dvi(),dvmax(),dvmin(),dvw(),em(),escape(),ex(),fr(),grad(),highlights[GCE],Hz(),ic(),in(),kHz(),"
                + "lh(),lvb(),lvh(),lvi(),lvmax(),lvmin(),lvw(),mm(),ms(),number(),pc(),percent(),pt(),px(),Q(),"
                + "rad(),rcap(),rch(),registerProperty(),rem(),rex(),ric(),rlh(),s(),supports(),svb(),svh(),svi(),"
                + "svmax(),svmin(),svw(),turn(),vb(),vh(),vi(),vmax(),vmin(),vw()",
            FF_ESR = "escape(),highlights[GCE],registerProperty(),supports()")
    @HtmlUnitNYI(CHROME = "escape(),supports()",
            EDGE = "escape(),supports()",
            FF = "escape(),supports()",
            FF_ESR = "escape(),supports()")
    public void css() throws Exception {
        test("CSS");
    }

    /**
     * Test {@code DeviceMotionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "requestPermission()",
            FF = "-",
            FF_ESR = "-")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void deviceMotionEvent() throws Exception {
        test("DeviceMotionEvent");
    }

    /**
     * Test {@code DeviceOrientationEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "requestPermission()",
            FF = "-",
            FF_ESR = "-")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void deviceOrientationEvent() throws Exception {
        test("DeviceOrientationEvent");
    }

    /**
     * Test {@code Document}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("parseHTML(),parseHTMLUnsafe()")
    @HtmlUnitNYI(CHROME = "parseHTMLUnsafe()",
            EDGE = "parseHTMLUnsafe()",
            FF = "parseHTMLUnsafe()",
            FF_ESR = "parseHTMLUnsafe()")
    public void document() throws Exception {
        test("Document");
    }

    /**
     * Test {@code DOMMatrix}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromFloat32Array(),fromFloat64Array(),fromMatrix()")
    public void domMatrix() throws Exception {
        test("DOMMatrix");
    }

    /**
     * Test {@code DOMMatrixReadOnly}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromFloat32Array(),fromFloat64Array(),fromMatrix()")
    public void domMatrixReadOnly() throws Exception {
        test("DOMMatrixReadOnly");
    }

    /**
     * Test {@code DOMPoint}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromPoint()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void domPoint() throws Exception {
        test("DOMPoint");
    }

    /**
     * Test {@code DOMPointReadOnly}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromPoint()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void domPointReadOnly() throws Exception {
        test("DOMPointReadOnly");
    }

    /**
     * Test {@code DOMRect}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromRect()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void domRect() throws Exception {
        test("DOMRect");
    }

    /**
     * Test {@code DOMRectReadOnly}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromRect()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void domRectReadOnly() throws Exception {
        test("DOMRectReadOnly");
    }

    /**
     * Test {@code HTMLDocument}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    @HtmlUnitNYI(CHROME = "parseHTMLUnsafe()",
            EDGE = "parseHTMLUnsafe()",
            FF = "parseHTMLUnsafe()",
            FF_ESR = "parseHTMLUnsafe()")
    public void htmlDocument() throws Exception {
        test("HTMLDocument");
    }

    /**
     * Test {@code HTMLScriptElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("supports()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void htmlScriptElement() throws Exception {
        test("HTMLScriptElement");
    }

    /**
     * Test {@code IDBKeyRange}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("bound(),lowerBound(),only(),upperBound()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void idbKeyRange() throws Exception {
        test("IDBKeyRange");
    }

    /**
     * Test {@code Intl}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "Collator(),DateTimeFormat(),DisplayNames(),DurationFormat(),getCanonicalLocales(),"
                    + "ListFormat(),Locale(),NumberFormat(),PluralRules(),RelativeTimeFormat(),Segmenter(),"
                    + "supportedValuesOf(),v8BreakIterator()",
            FF = "Collator(),DateTimeFormat(),DisplayNames(),DurationFormat(),getCanonicalLocales(),"
                    + "ListFormat(),Locale(),NumberFormat(),PluralRules(),RelativeTimeFormat(),Segmenter(),"
                    + "supportedValuesOf()",
            FF_ESR = "Collator(),DateTimeFormat(),DisplayNames(),DurationFormat(),getCanonicalLocales(),"
                    + "ListFormat(),Locale(),NumberFormat(),PluralRules(),RelativeTimeFormat(),Segmenter(),"
                    + "supportedValuesOf()")
    @HtmlUnitNYI(CHROME = "Collator(),DateTimeFormat(),getCanonicalLocales(),Locale(),NumberFormat(),"
                    + "v8BreakIterator()",
            EDGE = "Collator(),DateTimeFormat(),getCanonicalLocales(),Locale(),NumberFormat(),"
                    + "v8BreakIterator()",
            FF = "Collator(),DateTimeFormat(),getCanonicalLocales(),Locale(),NumberFormat()",
            FF_ESR = "Collator(),DateTimeFormat(),getCanonicalLocales(),Locale(),NumberFormat()")
    public void intl() throws Exception {
        test("Intl");
    }

    /**
     * Test {@code Intl.Collator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("supportedLocalesOf()")
    public void intlCollator() throws Exception {
        test("Intl.Collator");
    }

    /**
     * Test {@code Intl.DateTimeFormat}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("supportedLocalesOf()")
    public void intlDateTimeFormat() throws Exception {
        test("Intl.DateTimeFormat");
    }

    /**
     * Test {@code Intl.NumberFormat}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("supportedLocalesOf()")
    public void intlNumberFormat() throws Exception {
        test("Intl.NumberFormat");
    }

    /**
     * Test {@code MediaRecorder}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("isTypeSupported()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void mediaRecorder() throws Exception {
        test("MediaRecorder");
    }

    /**
     * Test {@code MediaSource}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "canConstructInDedicatedWorker[GCE],isTypeSupported()",
            FF = "isTypeSupported()",
            FF_ESR = "isTypeSupported()")
    @HtmlUnitNYI(CHROME = "isTypeSupported()",
            EDGE = "isTypeSupported()")
    public void mediaSource() throws Exception {
        test("MediaSource");
    }

    /**
     * Test {@code Notification}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "maxActions[GCE],permission[GCE],requestPermission()",
            FF = "maxActions[GCE],permission[GCE],requestPermission()",
            FF_ESR = "maxActions[GCE],permission[GCE],requestPermission()")
    @HtmlUnitNYI(CHROME = "permission[GCE],requestPermission()",
            EDGE = "permission[GCE],requestPermission()")
    public void notification() throws Exception {
        test("Notification");
    }

    /**
     * Test {@code PaymentRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "getSecurePaymentConfirmationCapabilities(),securePaymentConfirmationAvailability()",
            FF = "ReferenceError",
            FF_ESR = "ReferenceError")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void paymentRequest() throws Exception {
        test("PaymentRequest");
    }

    /**
     * Test {@code PerformanceObserver}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("supportedEntryTypes[GCE]")
    public void performanceObserver() throws Exception {
        test("PerformanceObserver");
    }

    /**
     * Test {@code PublicKeyCredential}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "getClientCapabilities(),isConditionalMediationAvailable(),"
                      + "isUserVerifyingPlatformAuthenticatorAvailable(),parseCreationOptionsFromJSON(),"
                      + "parseRequestOptionsFromJSON(),signalAllAcceptedCredentials(),signalCurrentUserDetails(),"
                      + "signalUnknownCredential()",
            FF = "getClientCapabilities(),isConditionalMediationAvailable(),"
                + "isUserVerifyingPlatformAuthenticatorAvailable(),parseCreationOptionsFromJSON(),"
                + "parseRequestOptionsFromJSON()",
            FF_ESR = "getClientCapabilities(),isConditionalMediationAvailable(),"
                + "isUserVerifyingPlatformAuthenticatorAvailable(),parseCreationOptionsFromJSON(),"
                + "parseRequestOptionsFromJSON()")
    @HtmlUnitNYI(CHROME = "isConditionalMediationAvailable(),isUserVerifyingPlatformAuthenticatorAvailable(),"
                    + "parseCreationOptionsFromJSON(),parseRequestOptionsFromJSON()",
            EDGE = "isConditionalMediationAvailable(),isUserVerifyingPlatformAuthenticatorAvailable(),"
                    + "parseCreationOptionsFromJSON(),parseRequestOptionsFromJSON()",
            FF = "isConditionalMediationAvailable(),isUserVerifyingPlatformAuthenticatorAvailable(),"
                    + "parseCreationOptionsFromJSON(),parseRequestOptionsFromJSON()",
            FF_ESR = "isConditionalMediationAvailable(),isUserVerifyingPlatformAuthenticatorAvailable(),"
                    + "parseCreationOptionsFromJSON(),parseRequestOptionsFromJSON()")
    public void publicKeyCredential() throws Exception {
        test("PublicKeyCredential");
    }

    /**
     * Test {@code PushManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("supportedContentEncodings[GCE]")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void pushManager() throws Exception {
        test("PushManager");
    }

    /**
     * Test {@code Response}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("error(),json(),redirect()")
    public void response() throws Exception {
        test("Response");
    }

    /**
     * Test {@code RTCPeerConnection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "cancelDiagnosticLogging(),generateCertificate(),startDiagnosticLogging(),"
                    + "stopDiagnosticLogging()",
            FF = "generateCertificate()",
            FF_ESR = "generateCertificate()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void rtcPeerConnection() throws Exception {
        test("RTCPeerConnection");
    }

    /**
     * Test {@code SpeechRecognition}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "available(),install()",
            FF_ESR = "ReferenceError")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-")
    public void speechRecognition() throws Exception {
        test("SpeechRecognition");
    }

    /**
     * Test {@code SubtleCrypto}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "supports()",
            FF = "-",
            FF_ESR = "-")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void subtleCrypto() throws Exception {
        test("SubtleCrypto");
    }

    /**
     * Test {@code URL}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("canParse(),createObjectURL(),parse(),revokeObjectURL()")
    public void url() throws Exception {
        test("URL");
    }

    /**
     * Test {@code WebKitCSSMatrix}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromFloat32Array(),fromFloat64Array(),fromMatrix()")
    public void webKitCSSMatrix() throws Exception {
        test("WebKitCSSMatrix");
    }

    /**
     * Test {@code webkitRTCPeerConnection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "cancelDiagnosticLogging(),generateCertificate(),startDiagnosticLogging(),"
                    + "stopDiagnosticLogging()",
            FF = "ReferenceError",
            FF_ESR = "ReferenceError")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void webkitRTCPeerConnection() throws Exception {
        test("webkitRTCPeerConnection");
    }

    /**
     * Test {@code webkitSpeechRecognition}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "available(),install()",
            FF = "-",
            FF_ESR = "ReferenceError")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-")
    public void webkitSpeechRecognition() throws Exception {
        test("webkitSpeechRecognition");
    }

    /**
     * Test {@code webkitURL}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("canParse(),createObjectURL(),parse(),revokeObjectURL()")
    public void webkitURL() throws Exception {
        test("webkitURL");
    }
}
