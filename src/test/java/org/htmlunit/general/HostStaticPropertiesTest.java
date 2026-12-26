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
                + "<html><head><script>\n"
                + LOG_TEXTAREA_FUNCTION
                + "  function test() {\n"
                + "    try {\n"
                + "      process(" + className + ");\n"
                + "    } catch(e) { logEx(e); }\n"
                + "  }\n"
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
                + "</script></head>\n"
                + "<body onload='test()'>\n"
                + LOG_TEXTAREA
                + "</body></html>";

        loadPageVerifyTextArea2(html);
    }

    /**
     * Test {@code AbortController}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void abortController() throws Exception {
        test("AbortController");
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
     * Test {@code AbstractList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void abstractList() throws Exception {
        test("AbstractList");
    }

    /**
     * Test {@code AbstractRange}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void abstractRange() throws Exception {
        test("AbstractRange");
    }

    /**
     * Test {@code AbstractWorker}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void abstractWorker() throws Exception {
        test("AbstractWorker");
    }

    /**
     * Test {@code ActiveXObject}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void activeXObject() throws Exception {
        test("ActiveXObject");
    }

    /**
     * Test {@code AmbientLightSensor}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ambientLightSensor() throws Exception {
        test("AmbientLightSensor");
    }

    /**
     * Test {@code AmbientLightSensorReading}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ambientLightSensorReading() throws Exception {
        test("AmbientLightSensorReading");
    }

    /**
     * Test {@code AnalyserNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void analyserNode() throws Exception {
        test("AnalyserNode");
    }

    /**
     * Test {@code ANGLE_instanced_arrays}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void angle_instanced_arrays() throws Exception {
        test("ANGLE_instanced_arrays");
    }

    /**
     * Test {@code Animation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void animation() throws Exception {
        test("Animation");
    }

    /**
     * Test {@code AnimationEffectReadOnly}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void animationEffectReadOnly() throws Exception {
        test("AnimationEffectReadOnly");
    }

    /**
     * Test {@code AnimationEffectTiming}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void animationEffectTiming() throws Exception {
        test("AnimationEffectTiming");
    }

    /**
     * Test {@code AnimationEffectTimingProperties}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void animationEffectTimingProperties() throws Exception {
        test("AnimationEffectTimingProperties");
    }

    /**
     * Test {@code AnimationEffectTimingReadOnly}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void animationEffectTimingReadOnly() throws Exception {
        test("AnimationEffectTimingReadOnly");
    }

    /**
     * Test {@code AnimationEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void animationEvent() throws Exception {
        test("AnimationEvent");
    }

    /**
     * Test {@code AnimationPlaybackEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError",
            FF = "ReferenceError",
            FF_ESR = "ReferenceError")
    public void animationPlaybackEvent() throws Exception {
        test("AnimationPlaybackEvent");
    }

    /**
     * Test {@code AnimationPlayer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void animationPlayer() throws Exception {
        test("AnimationPlayer");
    }

    /**
     * Test {@code AnimationTimeline}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError",
            FF = "ReferenceError",
            FF_ESR = "ReferenceError")
    public void animationTimeline() throws Exception {
        test("AnimationTimeline");
    }

    /**
     * Test {@code AppBannerPromptResult}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void appBannerPromptResult() throws Exception {
        test("AppBannerPromptResult");
    }

    /**
     * Test {@code ApplicationCache}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void applicationCache() throws Exception {
        test("ApplicationCache");
    }

    /**
     * Test {@code ApplicationCacheErrorEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void applicationCacheErrorEvent() throws Exception {
        test("ApplicationCacheErrorEvent");
    }

    /**
     * Test {@code Apps.mgmt}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void apps_mgmt() throws Exception {
        test("Apps.mgmt");
    }

    /**
     * Test {@code arguments}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("callee()")
    public void arguments() throws Exception {
        test("arguments");
    }

    /**
     * Test {@code Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("from(),fromAsync(),isArray(),of()")
    @HtmlUnitNYI(CHROME = "from(),isArray(),of()",
            EDGE = "from(),isArray(),of()",
            FF = "from(),isArray(),of()",
            FF_ESR = "from(),isArray(),of()")
    public void array() throws Exception {
        test("Array");
    }

    /**
     * Test {@code ArrayBuffer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("isView()")
    public void arrayBuffer() throws Exception {
        test("ArrayBuffer");
    }

    /**
     * Test {@code ArrayBufferView}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void arrayBufferView() throws Exception {
        test("ArrayBufferView");
    }

    /**
     * Test {@code ArrayBufferViewBase}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void arrayBufferViewBase() throws Exception {
        test("ArrayBufferViewBase");
    }

    /**
     * Test {@code AsyncFunction}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void asyncFunction() throws Exception {
        test("AsyncFunction");
    }

    /**
     * Test {@code Atomics}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "add(),and(),compareExchange(),exchange(),isLockFree(),load(),notify(),or(),pause(),store(),"
                      + "sub(),wait(),waitAsync(),xor()",
            FF = "add(),and(),compareExchange(),exchange(),isLockFree(),load(),notify(),or(),pause(),store(),sub(),"
                + "wait(),waitAsync(),wake(),xor()",
            FF_ESR = "add(),and(),compareExchange(),exchange(),isLockFree(),load(),notify(),or(),pause(),store(),sub(),"
                + "wait(),waitAsync(),wake(),xor()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void atomics() throws Exception {
        test("Atomics");
    }

    /**
     * Test {@code Attr}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void attr() throws Exception {
        test("Attr");
    }

    /**
     * Test {@code Audio}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audio() throws Exception {
        test("Audio");
    }

    /**
     * Test {@code AudioBuffer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioBuffer() throws Exception {
        test("AudioBuffer");
    }

    /**
     * Test {@code AudioBufferSourceNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioBufferSourceNode() throws Exception {
        test("AudioBufferSourceNode");
    }

    /**
     * Test {@code AudioChannelManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void audioChannelManager() throws Exception {
        test("AudioChannelManager");
    }

    /**
     * Test {@code AudioContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioContext() throws Exception {
        test("AudioContext");
    }

    /**
     * Test {@code AudioDestinationNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioDestinationNode() throws Exception {
        test("AudioDestinationNode");
    }

    /**
     * Test {@code AudioListener}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioListener() throws Exception {
        test("AudioListener");
    }

    /**
     * Test {@code AudioNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioNode() throws Exception {
        test("AudioNode");
    }

    /**
     * Test {@code AudioParam}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioParam() throws Exception {
        test("AudioParam");
    }

    /**
     * Test {@code AudioProcessingEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioProcessingEvent() throws Exception {
        test("AudioProcessingEvent");
    }

    /**
     * Test {@code AudioScheduledSourceNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void audioScheduledSourceNode() throws Exception {
        test("AudioScheduledSourceNode");
    }

    /**
     * Test {@code AuthenticatorAssertionResponse}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void authenticatorAssertionResponse() throws Exception {
        test("AuthenticatorAssertionResponse");
    }

    /**
     * Test {@code AuthenticatorAttestationResponse}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void authenticatorAttestationResponse() throws Exception {
        test("AuthenticatorAttestationResponse");
    }

    /**
     * Test {@code AuthenticatorResponse}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void authenticatorResponse() throws Exception {
        test("AuthenticatorResponse");
    }

    /**
     * Test {@code AutocompleteErrorEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void autocompleteErrorEvent() throws Exception {
        test("AutocompleteErrorEvent");
    }

    /**
     * Test {@code BarProp}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void barProp() throws Exception {
        test("BarProp");
    }

    /**
     * Test {@code BaseAudioContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void baseAudioContext() throws Exception {
        test("BaseAudioContext");
    }

    /**
     * Test {@code BatteryManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void batteryManager() throws Exception {
        test("BatteryManager");
    }

    /**
     * Test {@code BeforeInstallPrompt}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void beforeInstallPrompt() throws Exception {
        test("BeforeInstallPrompt");
    }

    /**
     * Test {@code BeforeInstallPromptEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void beforeInstallPromptEvent() throws Exception {
        test("BeforeInstallPromptEvent");
    }

    /**
     * Test {@code BeforeUnloadEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void beforeUnloadEvent() throws Exception {
        test("BeforeUnloadEvent");
    }

    /**
     * Test {@code BigInt}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("asIntN(),asUintN()")
    public void bigInt() throws Exception {
        test("BigInt");
    }

    /**
     * Test {@code BiquadFilterNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void biquadFilterNode() throws Exception {
        test("BiquadFilterNode");
    }

    /**
     * Test {@code Blob}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void blob() throws Exception {
        test("Blob");
    }

    /**
     * Test {@code BlobBuilder}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void blobBuilder() throws Exception {
        test("BlobBuilder");
    }

    /**
     * Test {@code BlobEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void blobEvent() throws Exception {
        test("BlobEvent");
    }

    /**
     * Test {@code Bluetooth}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError")
    public void bluetooth() throws Exception {
        test("Bluetooth");
    }

    /**
     * Test {@code BluetoothAdapter}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void bluetoothAdapter() throws Exception {
        test("BluetoothAdapter");
    }

    /**
     * Test {@code BluetoothAdvertisingData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void bluetoothAdvertisingData() throws Exception {
        test("BluetoothAdvertisingData");
    }

    /**
     * Test {@code BluetoothCharacteristicProperties}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError")
    public void bluetoothCharacteristicProperties() throws Exception {
        test("BluetoothCharacteristicProperties");
    }

    /**
     * Test {@code BluetoothDevice}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError")
    public void bluetoothDevice() throws Exception {
        test("BluetoothDevice");
    }

    /**
     * Test {@code BluetoothDeviceEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void bluetoothDeviceEvent() throws Exception {
        test("BluetoothDeviceEvent");
    }

    /**
     * Test {@code BluetoothGATTRemoteServer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void bluetoothGATTRemoteServer() throws Exception {
        test("BluetoothGATTRemoteServer");
    }

    /**
     * Test {@code BluetoothGATTService}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void bluetoothGATTService() throws Exception {
        test("BluetoothGATTService");
    }

    /**
     * Test {@code BluetoothManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void bluetoothManager() throws Exception {
        test("BluetoothManager");
    }

    /**
     * Test {@code BluetoothRemoteGATTCharacteristic}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError")
    public void bluetoothRemoteGATTCharacteristic() throws Exception {
        test("BluetoothRemoteGATTCharacteristic");
    }

    /**
     * Test {@code BluetoothRemoteGATTServer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError")
    public void bluetoothRemoteGATTServer() throws Exception {
        test("BluetoothRemoteGATTServer");
    }

    /**
     * Test {@code BluetoothStatusChangedEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void bluetoothStatusChangedEvent() throws Exception {
        test("BluetoothStatusChangedEvent");
    }

    /**
     * Test {@code Body}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void body() throws Exception {
        test("Body");
    }

    /**
     * Test {@code BoxObject}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void boxObject() throws Exception {
        test("BoxObject");
    }

    /**
     * Test {@code BroadcastChannel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void broadcastChannel() throws Exception {
        test("BroadcastChannel");
    }

    /**
     * Test {@code BudgetService}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void budgetService() throws Exception {
        test("BudgetService");
    }

    /**
     * Test {@code BudgetState}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void budgetState() throws Exception {
        test("BudgetState");
    }

    /**
     * Test {@code BufferSource}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void bufferSource() throws Exception {
        test("BufferSource");
    }

    /**
     * Test {@code ByteString}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void byteString() throws Exception {
        test("ByteString");
    }

    /**
     * Test {@code Cache}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cache() throws Exception {
        test("Cache");
    }

    /**
     * Test {@code CacheStorage}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cacheStorage() throws Exception {
        test("CacheStorage");
    }

    /**
     * Test {@code CallEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void callEvent() throws Exception {
        test("CallEvent");
    }

    /**
     * Test {@code CameraCapabilities}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cameraCapabilities() throws Exception {
        test("CameraCapabilities");
    }

    /**
     * Test {@code CameraControl}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cameraControl() throws Exception {
        test("CameraControl");
    }

    /**
     * Test {@code CameraManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cameraManager() throws Exception {
        test("CameraManager");
    }

    /**
     * Test {@code CanvasCaptureMediaStream}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void canvasCaptureMediaStream() throws Exception {
        test("CanvasCaptureMediaStream");
    }

    /**
     * Test {@code CanvasCaptureMediaStreamTrack}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void canvasCaptureMediaStreamTrack() throws Exception {
        test("CanvasCaptureMediaStreamTrack");
    }

    /**
     * Test {@code CanvasGradient}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void canvasGradient() throws Exception {
        test("CanvasGradient");
    }

    /**
     * Test {@code CanvasImageSource}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void canvasImageSource() throws Exception {
        test("CanvasImageSource");
    }

    /**
     * Test {@code CanvasPattern}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void canvasPattern() throws Exception {
        test("CanvasPattern");
    }

    /**
     * Test {@code CanvasRenderingContext2D}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void canvasRenderingContext2D() throws Exception {
        test("CanvasRenderingContext2D");
    }

    /**
     * Test {@code CaretPosition}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void caretPosition() throws Exception {
        test("CaretPosition");
    }

    /**
     * Test {@code CDATASection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cdataSection() throws Exception {
        test("CDATASection");
    }

    /**
     * Test {@code ChannelMergerNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void channelMergerNode() throws Exception {
        test("ChannelMergerNode");
    }

    /**
     * Test {@code ChannelSplitterNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void channelSplitterNode() throws Exception {
        test("ChannelSplitterNode");
    }

    /**
     * Test {@code CharacterData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void characterData() throws Exception {
        test("CharacterData");
    }

    /**
     * Test {@code CharacterDataImpl}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void characterDataImpl() throws Exception {
        test("CharacterDataImpl");
    }

    /**
     * Test {@code ChildNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void childNode() throws Exception {
        test("ChildNode");
    }

    /**
     * Test {@code ChromeWorker}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void chromeWorker() throws Exception {
        test("ChromeWorker");
    }

    /**
     * Test {@code Client}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void client() throws Exception {
        test("Client");
    }

    /**
     * Test {@code Clients}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void clients() throws Exception {
        test("Clients");
    }

    /**
     * Test {@code ClipboardData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void clipboardData() throws Exception {
        test("ClipboardData");
    }

    /**
     * Test {@code ClipboardEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void clipboardEvent() throws Exception {
        test("ClipboardEvent");
    }

    /**
     * Test {@code CloseEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void closeEvent() throws Exception {
        test("CloseEvent");
    }

    /**
     * Test {@code Comment}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void comment() throws Exception {
        test("Comment");
    }

    /**
     * Test {@code CompositionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void compositionEvent() throws Exception {
        test("CompositionEvent");
    }

    /**
     * Test {@code ComputedCSSStyleDeclaration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void computedCSSStyleDeclaration() throws Exception {
        test("ComputedCSSStyleDeclaration");
    }

    /**
     * Test {@code Connection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void connection() throws Exception {
        test("Connection");
    }

    /**
     * Test {@code Console}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void console() throws Exception {
        test("Console");
    }

    /**
     * Test {@code ConstantSourceNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void constantSourceNode() throws Exception {
        test("ConstantSourceNode");
    }

    /**
     * Test {@code ConstrainBoolean}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void constrainBoolean() throws Exception {
        test("ConstrainBoolean");
    }

    /**
     * Test {@code ConstrainDOMString}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void constrainDOMString() throws Exception {
        test("ConstrainDOMString");
    }

    /**
     * Test {@code ConstrainDouble}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void constrainDouble() throws Exception {
        test("ConstrainDouble");
    }

    /**
     * Test {@code ConstrainLong}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void constrainLong() throws Exception {
        test("ConstrainLong");
    }

    /**
     * Test {@code ContactManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void contactManager() throws Exception {
        test("ContactManager");
    }

    /**
     * Test {@code ConvolverNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void convolverNode() throws Exception {
        test("ConvolverNode");
    }

    /**
     * Test {@code Coordinates}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void coordinates() throws Exception {
        test("Coordinates");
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
     * Test {@code CredentialsContainer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void credentialsContainer() throws Exception {
        test("CredentialsContainer");
    }

    /**
     * Test {@code Crypto}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void crypto() throws Exception {
        test("Crypto");
    }

    /**
     * Test {@code CryptoKey}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cryptoKey() throws Exception {
        test("CryptoKey");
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
            FF = "cap(),ch(),cm(),cqb(),cqh(),cqi(),cqmax(),cqmin(),cqw(),deg(),dpcm(),dpi(),dppx(),dvb(),"
                + "dvh(),dvi(),dvmax(),dvmin(),dvw(),em(),escape(),ex(),fr(),grad(),highlights[GCE],Hz(),"
                + "ic(),in(),kHz(),lh(),lvb(),lvh(),lvi(),lvmax(),lvmin(),lvw(),mm(),ms(),number(),pc(),"
                + "percent(),pt(),px(),Q(),rad(),rcap(),rch(),registerProperty(),rem(),rex(),ric(),rlh(),"
                + "s(),supports(),svb(),svh(),svi(),svmax(),svmin(),svw(),turn(),vb(),vh(),vi(),vmax(),"
                + "vmin(),vw()",
            FF_ESR = "escape(),highlights[GCE],registerProperty(),supports()")
    @HtmlUnitNYI(CHROME = "escape(),supports()",
            EDGE = "escape(),supports()",
            FF = "escape(),supports()",
            FF_ESR = "escape(),supports()")
    public void css() throws Exception {
        test("CSS");
    }

    /**
     * Test {@code CSS2Properties}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void css2Properties() throws Exception {
        test("CSS2Properties");
    }

    /**
     * Test {@code CSSCharsetRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cssCharsetRule() throws Exception {
        test("CSSCharsetRule");
    }

    /**
     * Test {@code CSSConditionRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssConditionRule() throws Exception {
        test("CSSConditionRule");
    }

    /**
     * Test {@code CSSCounterStyleRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssCounterStyleRule() throws Exception {
        test("CSSCounterStyleRule");
    }

    /**
     * Test {@code CSSFontFaceRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssFontFaceRule() throws Exception {
        test("CSSFontFaceRule");
    }

    /**
     * Test {@code CSSGroupingRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssGroupingRule() throws Exception {
        test("CSSGroupingRule");
    }

    /**
     * Test {@code CSSImportRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssImportRule() throws Exception {
        test("CSSImportRule");
    }

    /**
     * Test {@code CSSKeyframeRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssKeyframeRule() throws Exception {
        test("CSSKeyframeRule");
    }

    /**
     * Test {@code CSSKeyframesRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssKeyframesRule() throws Exception {
        test("CSSKeyframesRule");
    }

    /**
     * Test {@code CSSMatrix}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cssMatrix() throws Exception {
        test("CSSMatrix");
    }

    /**
     * Test {@code CSSMediaRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssMediaRule() throws Exception {
        test("CSSMediaRule");
    }

    /**
     * Test {@code CSSNamespaceRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssNamespaceRule() throws Exception {
        test("CSSNamespaceRule");
    }

    /**
     * Test {@code CSSPageDescriptors}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    @HtmlUnitNYI(FF = "ReferenceError",
            FF_ESR = "ReferenceError")
    public void cssPageDescriptors() throws Exception {
        test("CSSPageDescriptors");
    }

    /**
     * Test {@code CSSPageRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssPageRule() throws Exception {
        test("CSSPageRule");
    }

    /**
     * Test {@code CSSPrimitiveValue}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cssPrimitiveValue() throws Exception {
        test("CSSPrimitiveValue");
    }

    /**
     * Test {@code CSSRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssRule() throws Exception {
        test("CSSRule");
    }

    /**
     * Test {@code CSSRuleList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssRuleList() throws Exception {
        test("CSSRuleList");
    }

    /**
     * Test {@code CSSStyleDeclaration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssStyleDeclaration() throws Exception {
        test("CSSStyleDeclaration");
    }

    /**
     * Test {@code CSSStyleProperties}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void cssStyleProperties() throws Exception {
        test("CSSStyleProperties");
    }

    /**
     * Test {@code CSSStyleRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssStyleRule() throws Exception {
        test("CSSStyleRule");
    }

    /**
     * Test {@code CSSStyleSheet}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssStyleSheet() throws Exception {
        test("CSSStyleSheet");
    }

    /**
     * Test {@code CSSSupportsRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void cssSupportsRule() throws Exception {
        test("CSSSupportsRule");
    }

    /**
     * Test {@code CSSUnknownRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cssUnknownRule() throws Exception {
        test("CSSUnknownRule");
    }

    /**
     * Test {@code CSSValue}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cssValue() throws Exception {
        test("CSSValue");
    }

    /**
     * Test {@code CSSValueList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cssValueList() throws Exception {
        test("CSSValueList");
    }

    /**
     * Test {@code CSSViewportRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void cssViewportRule() throws Exception {
        test("CSSViewportRule");
    }

    /**
     * Test {@code CustomElementRegistry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void customElementRegistry() throws Exception {
        test("CustomElementRegistry");
    }

    /**
     * Test {@code CustomEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void customEvent() throws Exception {
        test("CustomEvent");
    }

    /**
     * Test {@code DataStore}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void dataStore() throws Exception {
        test("DataStore");
    }

    /**
     * Test {@code DataStoreChangeEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void dataStoreChangeEvent() throws Exception {
        test("DataStoreChangeEvent");
    }

    /**
     * Test {@code DataStoreCursor}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void dataStoreCursor() throws Exception {
        test("DataStoreCursor");
    }

    /**
     * Test {@code DataStoreTask}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void dataStoreTask() throws Exception {
        test("DataStoreTask");
    }

    /**
     * Test {@code DataTransfer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void dataTransfer() throws Exception {
        test("DataTransfer");
    }

    /**
     * Test {@code DataTransferItem}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void dataTransferItem() throws Exception {
        test("DataTransferItem");
    }

    /**
     * Test {@code DataTransferItemList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void dataTransferItemList() throws Exception {
        test("DataTransferItemList");
    }

    /**
     * Test {@code DataView}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void dataView() throws Exception {
        test("DataView");
    }

    /**
     * Test {@code Date}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("now(),parse(),UTC()")
    public void date() throws Exception {
        test("Date");
    }

    /**
     * Test {@code decodeURI}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void decodeURI() throws Exception {
        test("decodeURI");
    }

    /**
     * Test {@code decodeURIComponent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void decodeURIComponent() throws Exception {
        test("decodeURIComponent");
    }

    /**
     * Test {@code DedicatedWorkerGlobalScope}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void dedicatedWorkerGlobalScope() throws Exception {
        test("DedicatedWorkerGlobalScope");
    }

    /**
     * Test {@code DelayNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void delayNode() throws Exception {
        test("DelayNode");
    }

    /**
     * Test {@code DeviceAcceleration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void deviceAcceleration() throws Exception {
        test("DeviceAcceleration");
    }

    /**
     * Test {@code DeviceLightEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void deviceLightEvent() throws Exception {
        test("DeviceLightEvent");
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
     * Test {@code DeviceProximityEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void deviceProximityEvent() throws Exception {
        test("DeviceProximityEvent");
    }

    /**
     * Test {@code DeviceRotationRate}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void deviceRotationRate() throws Exception {
        test("DeviceRotationRate");
    }

    /**
     * Test {@code DeviceStorage}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void deviceStorage() throws Exception {
        test("DeviceStorage");
    }

    /**
     * Test {@code DeviceStorageChangeEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void deviceStorageChangeEvent() throws Exception {
        test("DeviceStorageChangeEvent");
    }

    /**
     * Test {@code DirectoryEntry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void directoryEntry() throws Exception {
        test("DirectoryEntry");
    }

    /**
     * Test {@code DirectoryEntrySync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void directoryEntrySync() throws Exception {
        test("DirectoryEntrySync");
    }

    /**
     * Test {@code DirectoryReader}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void directoryReader() throws Exception {
        test("DirectoryReader");
    }

    /**
     * Test {@code DirectoryReaderSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void directoryReaderSync() throws Exception {
        test("DirectoryReaderSync");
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
     * Test {@code DocumentFragment}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void documentFragment() throws Exception {
        test("DocumentFragment");
    }

    /**
     * Test {@code DocumentOrShadowRoot}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void documentOrShadowRoot() throws Exception {
        test("DocumentOrShadowRoot");
    }

    /**
     * Test {@code DocumentTimeline}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError",
            FF = "ReferenceError",
            FF_ESR = "ReferenceError")
    public void documentTimeline() throws Exception {
        test("DocumentTimeline");
    }

    /**
     * Test {@code DocumentTouch}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void documentTouch() throws Exception {
        test("DocumentTouch");
    }

    /**
     * Test {@code DocumentType}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void documentType() throws Exception {
        test("DocumentType");
    }

    /**
     * Test {@code DOMApplication}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domApplication() throws Exception {
        test("DOMApplication");
    }

    /**
     * Test {@code DOMApplicationsManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domApplicationsManager() throws Exception {
        test("DOMApplicationsManager");
    }

    /**
     * Test {@code DOMApplicationsRegistry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domApplicationsRegistry() throws Exception {
        test("DOMApplicationsRegistry");
    }

    /**
     * Test {@code DOMConfiguration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domConfiguration() throws Exception {
        test("DOMConfiguration");
    }

    /**
     * Test {@code DOMCursor}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domCursor() throws Exception {
        test("DOMCursor");
    }

    /**
     * Test {@code DOMError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void domError() throws Exception {
        test("DOMError");
    }

    /**
     * Test {@code DOMErrorHandler}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domErrorHandler() throws Exception {
        test("DOMErrorHandler");
    }

    /**
     * Test {@code DOMException}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void domException() throws Exception {
        test("DOMException");
    }

    /**
     * Test {@code DOMHighResTimeStamp}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domHighResTimeStamp() throws Exception {
        test("DOMHighResTimeStamp");
    }

    /**
     * Test {@code DOMImplementation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void domImplementation() throws Exception {
        test("DOMImplementation");
    }

    /**
     * Test {@code DOMImplementationList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domImplementationList() throws Exception {
        test("DOMImplementationList");
    }

    /**
     * Test {@code DOMImplementationRegistry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domImplementationRegistry() throws Exception {
        test("DOMImplementationRegistry");
    }

    /**
     * Test {@code DOMImplementationSource}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domImplementationSource() throws Exception {
        test("DOMImplementationSource");
    }

    /**
     * Test {@code DOMLocator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domLocator() throws Exception {
        test("DOMLocator");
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
     * Test {@code DOMObject}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domObject() throws Exception {
        test("DOMObject");
    }

    /**
     * Test {@code DOMParser}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void domParser() throws Exception {
        test("DOMParser");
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
     * Test {@code DOMRectList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void domRectList() throws Exception {
        test("DOMRectList");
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
     * Test {@code DOMRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domRequest() throws Exception {
        test("DOMRequest");
    }

    /**
     * Test {@code DOMSettableTokenList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domSettableTokenList() throws Exception {
        test("DOMSettableTokenList");
    }

    /**
     * Test {@code DOMString}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domString() throws Exception {
        test("DOMString");
    }

    /**
     * Test {@code DOMStringList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void domStringList() throws Exception {
        test("DOMStringList");
    }

    /**
     * Test {@code DOMStringMap}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void domStringMap() throws Exception {
        test("DOMStringMap");
    }

    /**
     * Test {@code DOMTimeStamp}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domTimeStamp() throws Exception {
        test("DOMTimeStamp");
    }

    /**
     * Test {@code DOMTokenList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void domTokenList() throws Exception {
        test("DOMTokenList");
    }

    /**
     * Test {@code DOMUserData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void domUserData() throws Exception {
        test("DOMUserData");
    }

    /**
     * Test {@code DoubleRange}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void doubleRange() throws Exception {
        test("DoubleRange");
    }

    /**
     * Test {@code DragEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void dragEvent() throws Exception {
        test("DragEvent");
    }

    /**
     * Test {@code DynamicsCompressorNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void dynamicsCompressorNode() throws Exception {
        test("DynamicsCompressorNode");
    }

    /**
     * Test {@code Element}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void element() throws Exception {
        test("Element");
    }

    /**
     * Test {@code ElementTraversal}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void elementTraversal() throws Exception {
        test("ElementTraversal");
    }

    /**
     * Test {@code encodeURI}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void encodeURI() throws Exception {
        test("encodeURI");
    }

    /**
     * Test {@code encodeURIComponent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void encodeURIComponent() throws Exception {
        test("encodeURIComponent");
    }

    /**
     * Test {@code Entity}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void entity() throws Exception {
        test("Entity");
    }

    /**
     * Test {@code EntityReference}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void entityReference() throws Exception {
        test("EntityReference");
    }

    /**
     * Test {@code Entry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void entry() throws Exception {
        test("Entry");
    }

    /**
     * Test {@code EntrySync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void entrySync() throws Exception {
        test("EntrySync");
    }

    /**
     * Test {@code Enumerator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void enumerator() throws Exception {
        test("Enumerator");
    }

    /**
     * Test {@code Error}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("captureStackTrace(),isError()")
    @HtmlUnitNYI(CHROME = "captureStackTrace(),isError(),prepareStackTrace[WCE]",
            EDGE = "captureStackTrace(),isError(),prepareStackTrace[WCE]",
            FF = "captureStackTrace(),isError(),prepareStackTrace[WCE]",
            FF_ESR = "captureStackTrace(),isError(),prepareStackTrace[WCE]")
    public void error() throws Exception {
        test("Error");
    }

    /**
     * Test {@code ErrorEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void errorEvent() throws Exception {
        test("ErrorEvent");
    }

    /**
     * Test {@code escape}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void escape() throws Exception {
        test("escape");
    }

    /**
     * Test {@code eval}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void eval() throws Exception {
        test("eval");
    }

    /**
     * Test {@code EvalError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void evalError() throws Exception {
        test("EvalError");
    }

    /**
     * Test {@code Event}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void event() throws Exception {
        test("Event");
    }

    /**
     * Test {@code EventListener}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void eventListener() throws Exception {
        test("EventListener");
    }

    /**
     * Test {@code EventNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void eventNode() throws Exception {
        test("EventNode");
    }

    /**
     * Test {@code EventSource}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void eventSource() throws Exception {
        test("EventSource");
    }

    /**
     * Test {@code EventTarget}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void eventTarget() throws Exception {
        test("EventTarget");
    }

    /**
     * Test {@code EXT_blend_minmax}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ext_blend_minmax() throws Exception {
        test("EXT_blend_minmax");
    }

    /**
     * Test {@code EXT_color_buffer_float}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ext_color_buffer_float() throws Exception {
        test("EXT_color_buffer_float");
    }

    /**
     * Test {@code EXT_color_buffer_half_float}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ext_color_buffer_half_float() throws Exception {
        test("EXT_color_buffer_half_float");
    }

    /**
     * Test {@code EXT_disjoint_timer_query}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ext_disjoint_timer_query() throws Exception {
        test("EXT_disjoint_timer_query");
    }

    /**
     * Test {@code EXT_frag_depth}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ext_frag_depth() throws Exception {
        test("EXT_frag_depth");
    }

    /**
     * Test {@code EXT_shader_texture_lod}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ext_shader_texture_lod() throws Exception {
        test("EXT_shader_texture_lod");
    }

    /**
     * Test {@code EXT_sRGB}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ext_sRGB() throws Exception {
        test("EXT_sRGB");
    }

    /**
     * Test {@code EXT_texture_filter_anisotropic}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void ext_texture_filter_anisotropic() throws Exception {
        test("EXT_texture_filter_anisotropic");
    }

    /**
     * Test {@code ExtendableEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void extendableEvent() throws Exception {
        test("ExtendableEvent");
    }

    /**
     * Test {@code ExtendableMessageEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void extendableMessageEvent() throws Exception {
        test("ExtendableMessageEvent");
    }

    /**
     * Test {@code External}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void external() throws Exception {
        test("External");
    }

    /**
     * Test {@code FederatedCredential}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void federatedCredential() throws Exception {
        test("FederatedCredential");
    }

    /**
     * Test {@code FetchEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fetchEvent() throws Exception {
        test("FetchEvent");
    }

    /**
     * Test {@code File}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void file() throws Exception {
        test("File");
    }

    /**
     * Test {@code FileEntry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileEntry() throws Exception {
        test("FileEntry");
    }

    /**
     * Test {@code FileEntrySync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileEntrySync() throws Exception {
        test("FileEntrySync");
    }

    /**
     * Test {@code FileError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileError() throws Exception {
        test("FileError");
    }

    /**
     * Test {@code FileException}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileException() throws Exception {
        test("FileException");
    }

    /**
     * Test {@code FileHandle}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileHandle() throws Exception {
        test("FileHandle");
    }

    /**
     * Test {@code FileList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void fileList() throws Exception {
        test("FileList");
    }

    /**
     * Test {@code FileReader}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void fileReader() throws Exception {
        test("FileReader");
    }

    /**
     * Test {@code FileReaderSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileReaderSync() throws Exception {
        test("FileReaderSync");
    }

    /**
     * Test {@code FileRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileRequest() throws Exception {
        test("FileRequest");
    }

    /**
     * Test {@code FileSystem}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void fileSystem() throws Exception {
        test("FileSystem");
    }

    /**
     * Test {@code FileSystemDirectoryEntry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void fileSystemDirectoryEntry() throws Exception {
        test("FileSystemDirectoryEntry");
    }

    /**
     * Test {@code FileSystemDirectoryReader}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void fileSystemDirectoryReader() throws Exception {
        test("FileSystemDirectoryReader");
    }

    /**
     * Test {@code FileSystemEntry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void fileSystemEntry() throws Exception {
        test("FileSystemEntry");
    }

    /**
     * Test {@code FileSystemFileEntry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void fileSystemFileEntry() throws Exception {
        test("FileSystemFileEntry");
    }

    /**
     * Test {@code FileSystemFlags}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileSystemFlags() throws Exception {
        test("FileSystemFlags");
    }

    /**
     * Test {@code FileSystemSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fileSystemSync() throws Exception {
        test("FileSystemSync");
    }

    /**
     * Test {@code Float32Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void float32Array() throws Exception {
        test("Float32Array");
    }

    /**
     * Test {@code Float64Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void float64Array() throws Exception {
        test("Float64Array");
    }

    /**
     * Test {@code FMRadio}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void fMRadio() throws Exception {
        test("FMRadio");
    }

    /**
     * Test {@code FocusEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void focusEvent() throws Exception {
        test("FocusEvent");
    }

    /**
     * Test {@code FontFace}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void fontFace() throws Exception {
        test("FontFace");
    }

    /**
     * Test {@code FontFaceSet}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void fontFaceSet() throws Exception {
        test("FontFaceSet");
    }

    /**
     * Test {@code FormChild}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void formChild() throws Exception {
        test("FormChild");
    }

    /**
     * Test {@code FormData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void formData() throws Exception {
        test("FormData");
    }

    /**
     * Test {@code FormField}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void formField() throws Exception {
        test("FormField");
    }

    /**
     * Test {@code Function}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void function() throws Exception {
        test("Function");
    }

    /**
     * Test {@code GainNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void gainNode() throws Exception {
        test("GainNode");
    }

    /**
     * Test {@code Gamepad}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void gamepad() throws Exception {
        test("Gamepad");
    }

    /**
     * Test {@code GamepadButton}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void gamepadButton() throws Exception {
        test("GamepadButton");
    }

    /**
     * Test {@code GamepadEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void gamepadEvent() throws Exception {
        test("GamepadEvent");
    }

    /**
     * Test {@code Generator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void generator() throws Exception {
        test("Generator");
    }

    /**
     * Test {@code GeneratorFunction}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void generatorFunction() throws Exception {
        test("GeneratorFunction");
    }

    /**
     * Test {@code Geolocation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void geolocation() throws Exception {
        test("Geolocation");
    }

    /**
     * Test {@code GeolocationCoordinates}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void geolocationCoordinates() throws Exception {
        test("GeolocationCoordinates");
    }

    /**
     * Test {@code GeolocationPosition}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void geolocationPosition() throws Exception {
        test("GeolocationPosition");
    }

    /**
     * Test {@code GeolocationPositionError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void geolocationPositionError() throws Exception {
        test("GeolocationPositionError");
    }

    /**
     * Test {@code GestureEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void gestureEvent() throws Exception {
        test("GestureEvent");
    }

    /**
     * Test {@code global}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void global() throws Exception {
        test("global");
    }

    /**
     * Test {@code GlobalEventHandlers}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void globalEventHandlers() throws Exception {
        test("GlobalEventHandlers");
    }

    /**
     * Test {@code GlobalFetch}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void globalFetch() throws Exception {
        test("GlobalFetch");
    }

    /**
     * Test {@code HashChangeEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void hashChangeEvent() throws Exception {
        test("HashChangeEvent");
    }

    /**
     * Test {@code Headers}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void headers() throws Exception {
        test("Headers");
    }

    /**
     * Test {@code History}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void history() throws Exception {
        test("History");
    }

    /**
     * Test {@code HMDVRDevice}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void hMDVRDevice() throws Exception {
        test("HMDVRDevice");
    }

    /**
     * Test {@code HTMLAllCollection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlAllCollection() throws Exception {
        test("HTMLAllCollection");
    }

    /**
     * Test {@code HTMLAnchorElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlAnchorElement() throws Exception {
        test("HTMLAnchorElement");
    }

    /**
     * Test {@code HTMLAppletElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlAppletElement() throws Exception {
        test("HTMLAppletElement");
    }

    /**
     * Test {@code HTMLAreaElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlAreaElement() throws Exception {
        test("HTMLAreaElement");
    }

    /**
     * Test {@code HTMLAudioElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlAudioElement() throws Exception {
        test("HTMLAudioElement");
    }

    /**
     * Test {@code HTMLBaseElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlBaseElement() throws Exception {
        test("HTMLBaseElement");
    }

    /**
     * Test {@code HTMLBaseFontElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlBaseFontElement() throws Exception {
        test("HTMLBaseFontElement");
    }

    /**
     * Test {@code HTMLBGSoundElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlBGSoundElement() throws Exception {
        test("HTMLBGSoundElement");
    }

    /**
     * Test {@code HTMLBlockElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlBlockElement() throws Exception {
        test("HTMLBlockElement");
    }

    /**
     * Test {@code HTMLBlockQuoteElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlBlockQuoteElement() throws Exception {
        test("HTMLBlockQuoteElement");
    }

    /**
     * Test {@code HTMLBodyElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlBodyElement() throws Exception {
        test("HTMLBodyElement");
    }

    /**
     * Test {@code HTMLBRElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlBRElement() throws Exception {
        test("HTMLBRElement");
    }

    /**
     * Test {@code HTMLButtonElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlButtonElement() throws Exception {
        test("HTMLButtonElement");
    }

    /**
     * Test {@code HTMLCanvasElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlCanvasElement() throws Exception {
        test("HTMLCanvasElement");
    }

    /**
     * Test {@code HTMLCollection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlCollection() throws Exception {
        test("HTMLCollection");
    }

    /**
     * Test {@code HTMLCommentElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlCommentElement() throws Exception {
        test("HTMLCommentElement");
    }

    /**
     * Test {@code HTMLContentElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlContentElement() throws Exception {
        test("HTMLContentElement");
    }

    /**
     * Test {@code HTMLDataElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlDataElement() throws Exception {
        test("HTMLDataElement");
    }

    /**
     * Test {@code HTMLDataListElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlDataListElement() throws Exception {
        test("HTMLDataListElement");
    }

    /**
     * Test {@code HTMLDDElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlDDElement() throws Exception {
        test("HTMLDDElement");
    }

    /**
     * Test {@code HTMLDefinitionDescriptionElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlDefinitionDescriptionElement() throws Exception {
        test("HTMLDefinitionDescriptionElement");
    }

    /**
     * Test {@code HTMLDefinitionTermElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlDefinitionTermElement() throws Exception {
        test("HTMLDefinitionTermElement");
    }

    /**
     * Test {@code HTMLDetailsElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlDetailsElement() throws Exception {
        test("HTMLDetailsElement");
    }

    /**
     * Test {@code HTMLDialogElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlDialogElement() throws Exception {
        test("HTMLDialogElement");
    }

    /**
     * Test {@code HTMLDirectoryElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlDirectoryElement() throws Exception {
        test("HTMLDirectoryElement");
    }

    /**
     * Test {@code HTMLDivElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlDivElement() throws Exception {
        test("HTMLDivElement");
    }

    /**
     * Test {@code HTMLDListElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlDListElement() throws Exception {
        test("HTMLDListElement");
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
     * Test {@code HTMLDTElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlDTElement() throws Exception {
        test("HTMLDTElement");
    }

    /**
     * Test {@code HTMLElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlElement() throws Exception {
        test("HTMLElement");
    }

    /**
     * Test {@code HTMLEmbedElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlEmbedElement() throws Exception {
        test("HTMLEmbedElement");
    }

    /**
     * Test {@code HTMLFieldSetElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlFieldSetElement() throws Exception {
        test("HTMLFieldSetElement");
    }

    /**
     * Test {@code HTMLFontElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlFontElement() throws Exception {
        test("HTMLFontElement");
    }

    /**
     * Test {@code HTMLFormControlsCollection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlFormControlsCollection() throws Exception {
        test("HTMLFormControlsCollection");
    }

    /**
     * Test {@code HTMLFormElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlFormElement() throws Exception {
        test("HTMLFormElement");
    }

    /**
     * Test {@code HTMLFrameElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlFrameElement() throws Exception {
        test("HTMLFrameElement");
    }

    /**
     * Test {@code HTMLFrameSetElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlFrameSetElement() throws Exception {
        test("HTMLFrameSetElement");
    }

    /**
     * Test {@code HTMLGenericElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlGenericElement() throws Exception {
        test("HTMLGenericElement");
    }

    /**
     * Test {@code HTMLHeadElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlHeadElement() throws Exception {
        test("HTMLHeadElement");
    }

    /**
     * Test {@code HTMLHeadingElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlHeadingElement() throws Exception {
        test("HTMLHeadingElement");
    }

    /**
     * Test {@code HTMLHRElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlHRElement() throws Exception {
        test("HTMLHRElement");
    }

    /**
     * Test {@code HTMLHtmlElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlHtmlElement() throws Exception {
        test("HTMLHtmlElement");
    }

    /**
     * Test {@code HTMLHyperlinkElementUtils}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlHyperlinkElementUtils() throws Exception {
        test("HTMLHyperlinkElementUtils");
    }

    /**
     * Test {@code HTMLIFrameElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlIFrameElement() throws Exception {
        test("HTMLIFrameElement");
    }

    /**
     * Test {@code HTMLImageElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlImageElement() throws Exception {
        test("HTMLImageElement");
    }

    /**
     * Test {@code HTMLInlineQuotationElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlInlineQuotationElement() throws Exception {
        test("HTMLInlineQuotationElement");
    }

    /**
     * Test {@code HTMLInputElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlInputElement() throws Exception {
        test("HTMLInputElement");
    }

    /**
     * Test {@code HTMLIsIndexElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlIsIndexElement() throws Exception {
        test("HTMLIsIndexElement");
    }

    /**
     * Test {@code HTMLKeygenElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlKeygenElement() throws Exception {
        test("HTMLKeygenElement");
    }

    /**
     * Test {@code HTMLLabelElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlLabelElement() throws Exception {
        test("HTMLLabelElement");
    }

    /**
     * Test {@code HTMLLegendElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlLegendElement() throws Exception {
        test("HTMLLegendElement");
    }

    /**
     * Test {@code HTMLLIElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlLIElement() throws Exception {
        test("HTMLLIElement");
    }

    /**
     * Test {@code HTMLLinkElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlLinkElement() throws Exception {
        test("HTMLLinkElement");
    }

    /**
     * Test {@code HTMLListElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlListElement() throws Exception {
        test("HTMLListElement");
    }

    /**
     * Test {@code HTMLMapElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlMapElement() throws Exception {
        test("HTMLMapElement");
    }

    /**
     * Test {@code HTMLMarqueeElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlMarqueeElement() throws Exception {
        test("HTMLMarqueeElement");
    }

    /**
     * Test {@code HTMLMediaElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlMediaElement() throws Exception {
        test("HTMLMediaElement");
    }

    /**
     * Test {@code HTMLMenuElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlMenuElement() throws Exception {
        test("HTMLMenuElement");
    }

    /**
     * Test {@code HTMLMenuItemElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlMenuItemElement() throws Exception {
        test("HTMLMenuItemElement");
    }

    /**
     * Test {@code HTMLMetaElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlMetaElement() throws Exception {
        test("HTMLMetaElement");
    }

    /**
     * Test {@code HTMLMeterElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlMeterElement() throws Exception {
        test("HTMLMeterElement");
    }

    /**
     * Test {@code HTMLModElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlModElement() throws Exception {
        test("HTMLModElement");
    }

    /**
     * Test {@code HTMLNextIdElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlNextIdElement() throws Exception {
        test("HTMLNextIdElement");
    }

    /**
     * Test {@code HTMLNoShowElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlNoShowElement() throws Exception {
        test("HTMLNoShowElement");
    }

    /**
     * Test {@code HTMLObjectElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlObjectElement() throws Exception {
        test("HTMLObjectElement");
    }

    /**
     * Test {@code HTMLOListElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlOListElement() throws Exception {
        test("HTMLOListElement");
    }

    /**
     * Test {@code HTMLOptGroupElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlOptGroupElement() throws Exception {
        test("HTMLOptGroupElement");
    }

    /**
     * Test {@code HTMLOptionElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlOptionElement() throws Exception {
        test("HTMLOptionElement");
    }

    /**
     * Test {@code HTMLOptionsCollection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlOptionsCollection() throws Exception {
        test("HTMLOptionsCollection");
    }

    /**
     * Test {@code HTMLOutputElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlOutputElement() throws Exception {
        test("HTMLOutputElement");
    }

    /**
     * Test {@code HTMLParagraphElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlParagraphElement() throws Exception {
        test("HTMLParagraphElement");
    }

    /**
     * Test {@code HTMLParamElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlParamElement() throws Exception {
        test("HTMLParamElement");
    }

    /**
     * Test {@code HTMLPhraseElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlPhraseElement() throws Exception {
        test("HTMLPhraseElement");
    }

    /**
     * Test {@code HTMLPictureElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlPictureElement() throws Exception {
        test("HTMLPictureElement");
    }

    /**
     * Test {@code HTMLPreElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlPreElement() throws Exception {
        test("HTMLPreElement");
    }

    /**
     * Test {@code HTMLProgressElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlProgressElement() throws Exception {
        test("HTMLProgressElement");
    }

    /**
     * Test {@code HTMLQuoteElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlQuoteElement() throws Exception {
        test("HTMLQuoteElement");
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
     * Test {@code HTMLSelectElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlSelectElement() throws Exception {
        test("HTMLSelectElement");
    }

    /**
     * Test {@code HTMLShadowElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlShadowElement() throws Exception {
        test("HTMLShadowElement");
    }

    /**
     * Test {@code HTMLSlotElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlSlotElement() throws Exception {
        test("HTMLSlotElement");
    }

    /**
     * Test {@code HTMLSourceElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlSourceElement() throws Exception {
        test("HTMLSourceElement");
    }

    /**
     * Test {@code HTMLSpanElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlSpanElement() throws Exception {
        test("HTMLSpanElement");
    }

    /**
     * Test {@code HTMLStyleElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlStyleElement() throws Exception {
        test("HTMLStyleElement");
    }

    /**
     * Test {@code HTMLTableCaptionElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTableCaptionElement() throws Exception {
        test("HTMLTableCaptionElement");
    }

    /**
     * Test {@code HTMLTableCellElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTableCellElement() throws Exception {
        test("HTMLTableCellElement");
    }

    /**
     * Test {@code HTMLTableColElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTableColElement() throws Exception {
        test("HTMLTableColElement");
    }

    /**
     * Test {@code HTMLTableComponent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlTableComponent() throws Exception {
        test("HTMLTableComponent");
    }

    /**
     * Test {@code HTMLTableDataCellElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlTableDataCellElement() throws Exception {
        test("HTMLTableDataCellElement");
    }

    /**
     * Test {@code HTMLTableElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTableElement() throws Exception {
        test("HTMLTableElement");
    }

    /**
     * Test {@code HTMLTableHeaderCellElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlTableHeaderCellElement() throws Exception {
        test("HTMLTableHeaderCellElement");
    }

    /**
     * Test {@code HTMLTableRowElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTableRowElement() throws Exception {
        test("HTMLTableRowElement");
    }

    /**
     * Test {@code HTMLTableSectionElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTableSectionElement() throws Exception {
        test("HTMLTableSectionElement");
    }

    /**
     * Test {@code HTMLTemplateElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTemplateElement() throws Exception {
        test("HTMLTemplateElement");
    }

    /**
     * Test {@code HTMLTextAreaElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTextAreaElement() throws Exception {
        test("HTMLTextAreaElement");
    }

    /**
     * Test {@code HTMLTextElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlTextElement() throws Exception {
        test("HTMLTextElement");
    }

    /**
     * Test {@code HTMLTimeElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTimeElement() throws Exception {
        test("HTMLTimeElement");
    }

    /**
     * Test {@code HTMLTitleElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTitleElement() throws Exception {
        test("HTMLTitleElement");
    }

    /**
     * Test {@code HTMLTrackElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlTrackElement() throws Exception {
        test("HTMLTrackElement");
    }

    /**
     * Test {@code HTMLUListElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlUListElement() throws Exception {
        test("HTMLUListElement");
    }

    /**
     * Test {@code HTMLUnknownElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlUnknownElement() throws Exception {
        test("HTMLUnknownElement");
    }

    /**
     * Test {@code HTMLVideoElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void htmlVideoElement() throws Exception {
        test("HTMLVideoElement");
    }

    /**
     * Test {@code HTMLWBRElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void htmlWBRElement() throws Exception {
        test("HTMLWBRElement");
    }

    /**
     * Test {@code IDBCursor}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbCursor() throws Exception {
        test("IDBCursor");
    }

    /**
     * Test {@code IDBCursorSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbCursorSync() throws Exception {
        test("IDBCursorSync");
    }

    /**
     * Test {@code IDBCursorWithValue}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbCursorWithValue() throws Exception {
        test("IDBCursorWithValue");
    }

    /**
     * Test {@code IDBDatabase}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbDatabase() throws Exception {
        test("IDBDatabase");
    }

    /**
     * Test {@code IDBDatabaseException}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbDatabaseException() throws Exception {
        test("IDBDatabaseException");
    }

    /**
     * Test {@code IDBDatabaseSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbDatabaseSync() throws Exception {
        test("IDBDatabaseSync");
    }

    /**
     * Test {@code IDBEnvironment}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbEnvironment() throws Exception {
        test("IDBEnvironment");
    }

    /**
     * Test {@code IDBEnvironmentSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbEnvironmentSync() throws Exception {
        test("IDBEnvironmentSync");
    }

    /**
     * Test {@code IDBFactory}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbFactory() throws Exception {
        test("IDBFactory");
    }

    /**
     * Test {@code IDBFactorySync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbFactorySync() throws Exception {
        test("IDBFactorySync");
    }

    /**
     * Test {@code IDBIndex}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbIndex() throws Exception {
        test("IDBIndex");
    }

    /**
     * Test {@code IDBIndexSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbIndexSync() throws Exception {
        test("IDBIndexSync");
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
     * Test {@code IDBLocaleAwareKeyRange}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbLocaleAwareKeyRange() throws Exception {
        test("IDBLocaleAwareKeyRange");
    }

    /**
     * Test {@code IDBMutableFile}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbMutableFile() throws Exception {
        test("IDBMutableFile");
    }

    /**
     * Test {@code IDBObjectStore}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbObjectStore() throws Exception {
        test("IDBObjectStore");
    }

    /**
     * Test {@code IDBObjectStoreSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbObjectStoreSync() throws Exception {
        test("IDBObjectStoreSync");
    }

    /**
     * Test {@code IDBOpenDBRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbOpenDBRequest() throws Exception {
        test("IDBOpenDBRequest");
    }

    /**
     * Test {@code IDBRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbRequest() throws Exception {
        test("IDBRequest");
    }

    /**
     * Test {@code IDBTransaction}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbTransaction() throws Exception {
        test("IDBTransaction");
    }

    /**
     * Test {@code IDBTransactionSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbTransactionSync() throws Exception {
        test("IDBTransactionSync");
    }

    /**
     * Test {@code IDBVersionChangeEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idbVersionChangeEvent() throws Exception {
        test("IDBVersionChangeEvent");
    }

    /**
     * Test {@code IDBVersionChangeRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void idbVersionChangeRequest() throws Exception {
        test("IDBVersionChangeRequest");
    }

    /**
     * Test {@code IdentityManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void identityManager() throws Exception {
        test("IdentityManager");
    }

    /**
     * Test {@code IdleDeadline}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void idleDeadline() throws Exception {
        test("IdleDeadline");
    }

    /**
     * Test {@code IIRFilterNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void iirFilterNode() throws Exception {
        test("IIRFilterNode");
    }

    /**
     * Test {@code Image}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void image() throws Exception {
        test("Image");
    }

    /**
     * Test {@code ImageBitmap}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void imageBitmap() throws Exception {
        test("ImageBitmap");
    }

    /**
     * Test {@code ImageBitmapFactories}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void imageBitmapFactories() throws Exception {
        test("ImageBitmapFactories");
    }

    /**
     * Test {@code ImageBitmapRenderingContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void imageBitmapRenderingContext() throws Exception {
        test("ImageBitmapRenderingContext");
    }

    /**
     * Test {@code ImageData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void imageData() throws Exception {
        test("ImageData");
    }

    /**
     * Test {@code Index}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void index() throws Exception {
        test("Index");
    }

    /**
     * Test {@code IndexedDB}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void indexedDB() throws Exception {
        test("IndexedDB");
    }

    /**
     * Test {@code Infinity}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void infinity() throws Exception {
        test("Infinity");
    }

    /**
     * Test {@code InputDeviceCapabilities}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void inputDeviceCapabilities() throws Exception {
        test("InputDeviceCapabilities");
    }

    /**
     * Test {@code InputEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void inputEvent() throws Exception {
        test("InputEvent");
    }

    /**
     * Test {@code InputMethodContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void inputMethodContext() throws Exception {
        test("InputMethodContext");
    }

    /**
     * Test {@code InstallEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void installEvent() throws Exception {
        test("InstallEvent");
    }

    /**
     * Test {@code InstallTrigger}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "TypeError",
            FF_ESR = "TypeError")
    public void installTrigger() throws Exception {
        test("InstallTrigger");
    }

    /**
     * Test {@code InstallTriggerImpl}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void installTriggerImpl() throws Exception {
        test("InstallTriggerImpl");
    }

    /**
     * Test {@code Int16Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void int16Array() throws Exception {
        test("Int16Array");
    }

    /**
     * Test {@code Int32Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void int32Array() throws Exception {
        test("Int32Array");
    }

    /**
     * Test {@code Int8Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void int8Array() throws Exception {
        test("Int8Array");
    }

    /**
     * Test {@code InternalError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void internalError() throws Exception {
        test("InternalError");
    }

    /**
     * Test {@code IntersectionObserver}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void intersectionObserver() throws Exception {
        test("IntersectionObserver");
    }

    /**
     * Test {@code IntersectionObserverEntry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void intersectionObserverEntry() throws Exception {
        test("IntersectionObserverEntry");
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
    public void intl_Collator() throws Exception {
        test("Intl.Collator");
    }

    /**
     * Test {@code Intl.DateTimeFormat}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("supportedLocalesOf()")
    public void intl_DateTimeFormat() throws Exception {
        test("Intl.DateTimeFormat");
    }

    /**
     * Test {@code Intl.Locale}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void intl_Locale() throws Exception {
        test("Intl.Locale");
    }

    /**
     * Test {@code Intl.NumberFormat}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("supportedLocalesOf()")
    public void intl_NumberFormat() throws Exception {
        test("Intl.NumberFormat");
    }

    /**
     * Test {@code Intl.v8BreakIterator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "supportedLocalesOf()",
            FF = "TypeError",
            FF_ESR = "TypeError")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void intl_v8BreakIterator() throws Exception {
        test("Intl.v8BreakIterator");
    }

    /**
     * Test {@code isFinite}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void isFinite() throws Exception {
        test("isFinite");
    }

    /**
     * Test {@code isNaN}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void isNaN() throws Exception {
        test("isNaN");
    }

    /**
     * Test {@code Iterator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("concat(),from(),zip(),zipKeyed()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-",
            FF = "-",
            FF_ESR = "-")
    public void iterator() throws Exception {
        test("Iterator");
    }

    /**
     * Test {@code JSON}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("isRawJSON(),parse(),rawJSON(),stringify()")
    @HtmlUnitNYI(CHROME = "parse(),stringify(),toSource[]",
            EDGE = "parse(),stringify(),toSource[]",
            FF = "parse(),stringify(),toSource[]",
            FF_ESR = "parse(),stringify(),toSource[]")
    public void json() throws Exception {
        test("JSON");
    }

    /**
     * Test {@code KeyboardEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void keyboardEvent() throws Exception {
        test("KeyboardEvent");
    }

    /**
     * Test {@code KeyframeEffect}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void keyframeEffect() throws Exception {
        test("KeyframeEffect");
    }

    /**
     * Test {@code KeyframeEffectReadOnly}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void keyframeEffectReadOnly() throws Exception {
        test("KeyframeEffectReadOnly");
    }

    /**
     * Test {@code L10n}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n() throws Exception {
        test("L10n");
    }

    /**
     * Test {@code L10n.formatValue}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n_formatValue() throws Exception {
        test("L10n.formatValue");
    }

    /**
     * Test {@code L10n.get}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n_get() throws Exception {
        test("L10n.get");
    }

    /**
     * Test {@code L10n.language.code}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n_language_code() throws Exception {
        test("L10n.language.code");
    }

    /**
     * Test {@code L10n.language.direction}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n_language_direction() throws Exception {
        test("L10n.language.direction");
    }

    /**
     * Test {@code L10n.once}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n_once() throws Exception {
        test("L10n.once");
    }

    /**
     * Test {@code L10n.ready}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n_ready() throws Exception {
        test("L10n.ready");
    }

    /**
     * Test {@code L10n.readyState}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n_readyState() throws Exception {
        test("L10n.readyState");
    }

    /**
     * Test {@code L10n.setAttributes}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void l10n_setAttributes() throws Exception {
        test("L10n.setAttributes");
    }

    /**
     * Test {@code LinkStyle}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void linkStyle() throws Exception {
        test("LinkStyle");
    }

    /**
     * Test {@code LocalFileSystem}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void localFileSystem() throws Exception {
        test("LocalFileSystem");
    }

    /**
     * Test {@code LocalFileSystemSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void localFileSystemSync() throws Exception {
        test("LocalFileSystemSync");
    }

    /**
     * Test {@code LocalMediaStream}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void localMediaStream() throws Exception {
        test("LocalMediaStream");
    }

    /**
     * Test {@code Location}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void location() throws Exception {
        test("Location");
    }

    /**
     * Test {@code LockedFile}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void lockedFile() throws Exception {
        test("LockedFile");
    }

    /**
     * Test {@code LongRange}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void longRange() throws Exception {
        test("LongRange");
    }

    /**
     * Test {@code Map}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("groupBy()")
    public void map() throws Exception {
        test("Map");
    }

    /**
     * Test {@code Math}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abs(),acos(),acosh(),asin(),asinh(),atan(),atan2(),atanh(),cbrt(),ceil(),clz32(),cos(),"
            + "cosh(),exp(),expm1(),f16round(),floor(),fround(),hypot(),imul(),log(),log10(),log1p(),"
            + "log2(),max(),min(),pow(),random(),round(),sign(),sin(),sinh(),sqrt(),sumPrecise(),tan(),"
            + "tanh(),trunc()")
    @HtmlUnitNYI(CHROME = "abs(),acos(),acosh(),asin(),asinh(),atan(),atan2(),atanh(),cbrt(),ceil(),clz32(),cos(),"
                + "cosh(),exp(),expm1(),f16round(),floor(),fround(),hypot(),imul(),log(),log10(),log1p(),"
                + "log2(),max(),min(),pow(),random(),round(),sign(),sin(),sinh(),sqrt(),tan(),tanh(),"
                + "toSource[],trunc()",
            EDGE = "abs(),acos(),acosh(),asin(),asinh(),atan(),atan2(),atanh(),cbrt(),ceil(),clz32(),cos(),"
                + "cosh(),exp(),expm1(),f16round(),floor(),fround(),hypot(),imul(),log(),log10(),log1p(),"
                + "log2(),max(),min(),pow(),random(),round(),sign(),sin(),sinh(),sqrt(),tan(),tanh(),"
                + "toSource[],trunc()",
            FF = "abs(),acos(),acosh(),asin(),asinh(),atan(),atan2(),atanh(),cbrt(),ceil(),clz32(),cos(),"
                + "cosh(),exp(),expm1(),f16round(),floor(),fround(),hypot(),imul(),log(),log10(),log1p(),"
                + "log2(),max(),min(),pow(),random(),round(),sign(),sin(),sinh(),sqrt(),tan(),tanh(),"
                + "toSource[],trunc()",
            FF_ESR = "abs(),acos(),acosh(),asin(),asinh(),atan(),atan2(),atanh(),cbrt(),ceil(),clz32(),cos(),"
                + "cosh(),exp(),expm1(),f16round(),floor(),fround(),hypot(),imul(),log(),log10(),log1p(),"
                + "log2(),max(),min(),pow(),random(),round(),sign(),sin(),sinh(),sqrt(),tan(),tanh(),"
                + "toSource[],trunc()")
    public void math() throws Exception {
        test("Math");
    }

    /**
     * Test {@code MediaDeviceInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaDeviceInfo() throws Exception {
        test("MediaDeviceInfo");
    }

    /**
     * Test {@code MediaDevices}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaDevices() throws Exception {
        test("MediaDevices");
    }

    /**
     * Test {@code MediaElementAudioSourceNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaElementAudioSourceNode() throws Exception {
        test("MediaElementAudioSourceNode");
    }

    /**
     * Test {@code MediaEncryptedEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaEncryptedEvent() throws Exception {
        test("MediaEncryptedEvent");
    }

    /**
     * Test {@code MediaError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaError() throws Exception {
        test("MediaError");
    }

    /**
     * Test {@code MediaKeyError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void mediaKeyError() throws Exception {
        test("MediaKeyError");
    }

    /**
     * Test {@code MediaKeyEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mediaKeyEvent() throws Exception {
        test("MediaKeyEvent");
    }

    /**
     * Test {@code MediaKeyMessageEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaKeyMessageEvent() throws Exception {
        test("MediaKeyMessageEvent");
    }

    /**
     * Test {@code MediaKeys}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaKeys() throws Exception {
        test("MediaKeys");
    }

    /**
     * Test {@code MediaKeySession}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaKeySession() throws Exception {
        test("MediaKeySession");
    }

    /**
     * Test {@code MediaKeyStatusMap}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaKeyStatusMap() throws Exception {
        test("MediaKeyStatusMap");
    }

    /**
     * Test {@code MediaKeySystemAccess}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaKeySystemAccess() throws Exception {
        test("MediaKeySystemAccess");
    }

    /**
     * Test {@code MediaKeySystemConfiguration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mediaKeySystemConfiguration() throws Exception {
        test("MediaKeySystemConfiguration");
    }

    /**
     * Test {@code MediaList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaList() throws Exception {
        test("MediaList");
    }

    /**
     * Test {@code MediaQueryList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaQueryList() throws Exception {
        test("MediaQueryList");
    }

    /**
     * Test {@code MediaQueryListEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaQueryListEvent() throws Exception {
        test("MediaQueryListEvent");
    }

    /**
     * Test {@code MediaQueryListListener}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mediaQueryListListener() throws Exception {
        test("MediaQueryListListener");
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
     * Test {@code MediaStream}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaStream() throws Exception {
        test("MediaStream");
    }

    /**
     * Test {@code MediaStreamAudioDestinationNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaStreamAudioDestinationNode() throws Exception {
        test("MediaStreamAudioDestinationNode");
    }

    /**
     * Test {@code MediaStreamAudioSourceNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaStreamAudioSourceNode() throws Exception {
        test("MediaStreamAudioSourceNode");
    }

    /**
     * Test {@code MediaStreamConstraints}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mediaStreamConstraints() throws Exception {
        test("MediaStreamConstraints");
    }

    /**
     * Test {@code MediaStreamEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaStreamEvent() throws Exception {
        test("MediaStreamEvent");
    }

    /**
     * Test {@code MediaStreamTrack}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaStreamTrack() throws Exception {
        test("MediaStreamTrack");
    }

    /**
     * Test {@code MediaStreamTrackEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mediaStreamTrackEvent() throws Exception {
        test("MediaStreamTrackEvent");
    }

    /**
     * Test {@code MediaTrackConstraints}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mediaTrackConstraints() throws Exception {
        test("MediaTrackConstraints");
    }

    /**
     * Test {@code MediaTrackSettings}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mediaTrackSettings() throws Exception {
        test("MediaTrackSettings");
    }

    /**
     * Test {@code MediaTrackSupportedConstraints}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mediaTrackSupportedConstraints() throws Exception {
        test("MediaTrackSupportedConstraints");
    }

    /**
     * Test {@code MessageChannel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void messageChannel() throws Exception {
        test("MessageChannel");
    }

    /**
     * Test {@code MessageEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void messageEvent() throws Exception {
        test("MessageEvent");
    }

    /**
     * Test {@code MessagePort}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void messagePort() throws Exception {
        test("MessagePort");
    }

    /**
     * Test {@code Metadata}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void metadata() throws Exception {
        test("Metadata");
    }

    /**
     * Test {@code MIDIAccess}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void midiAccess() throws Exception {
        test("MIDIAccess");
    }

    /**
     * Test {@code MIDIConnectionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void midiConnectionEvent() throws Exception {
        test("MIDIConnectionEvent");
    }

    /**
     * Test {@code MIDIInput}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void midiInput() throws Exception {
        test("MIDIInput");
    }

    /**
     * Test {@code MIDIInputMap}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void midiInputMap() throws Exception {
        test("MIDIInputMap");
    }

    /**
     * Test {@code MIDIMessageEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void midiMessageEvent() throws Exception {
        test("MIDIMessageEvent");
    }

    /**
     * Test {@code MIDIOutput}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void midiOutput() throws Exception {
        test("MIDIOutput");
    }

    /**
     * Test {@code MIDIOutputMap}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void midiOutputMap() throws Exception {
        test("MIDIOutputMap");
    }

    /**
     * Test {@code MIDIPort}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void midiPort() throws Exception {
        test("MIDIPort");
    }

    /**
     * Test {@code MimeType}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mimeType() throws Exception {
        test("MimeType");
    }

    /**
     * Test {@code MimeTypeArray}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mimeTypeArray() throws Exception {
        test("MimeTypeArray");
    }

    /**
     * Test {@code MouseEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mouseEvent() throws Exception {
        test("MouseEvent");
    }

    /**
     * Test {@code MouseScrollEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void mouseScrollEvent() throws Exception {
        test("MouseScrollEvent");
    }

    /**
     * Test {@code MouseWheelEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mouseWheelEvent() throws Exception {
        test("MouseWheelEvent");
    }

    /**
     * Test {@code MozActivity}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozActivity() throws Exception {
        test("MozActivity");
    }

    /**
     * Test {@code MozActivityOptions}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozActivityOptions() throws Exception {
        test("MozActivityOptions");
    }

    /**
     * Test {@code MozActivityRequestHandler}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozActivityRequestHandler() throws Exception {
        test("MozActivityRequestHandler");
    }

    /**
     * Test {@code MozAlarmsManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozAlarmsManager() throws Exception {
        test("MozAlarmsManager");
    }

    /**
     * Test {@code MozContact}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozContact() throws Exception {
        test("MozContact");
    }

    /**
     * Test {@code MozContactChangeEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozContactChangeEvent() throws Exception {
        test("MozContactChangeEvent");
    }

    /**
     * Test {@code MozCSSKeyframesRule}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozCSSKeyframesRule() throws Exception {
        test("MozCSSKeyframesRule");
    }

    /**
     * Test {@code MozIccManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozIccManager() throws Exception {
        test("MozIccManager");
    }

    /**
     * Test {@code MozMmsEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMmsEvent() throws Exception {
        test("MozMmsEvent");
    }

    /**
     * Test {@code MozMmsMessage}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMmsMessage() throws Exception {
        test("MozMmsMessage");
    }

    /**
     * Test {@code MozMobileCellInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMobileCellInfo() throws Exception {
        test("MozMobileCellInfo");
    }

    /**
     * Test {@code MozMobileCFInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMobileCFInfo() throws Exception {
        test("MozMobileCFInfo");
    }

    /**
     * Test {@code MozMobileConnection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMobileConnection() throws Exception {
        test("MozMobileConnection");
    }

    /**
     * Test {@code MozMobileConnectionInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMobileConnectionInfo() throws Exception {
        test("MozMobileConnectionInfo");
    }

    /**
     * Test {@code MozMobileICCInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMobileICCInfo() throws Exception {
        test("MozMobileICCInfo");
    }

    /**
     * Test {@code MozMobileMessageManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMobileMessageManager() throws Exception {
        test("MozMobileMessageManager");
    }

    /**
     * Test {@code MozMobileMessageThread}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMobileMessageThread() throws Exception {
        test("MozMobileMessageThread");
    }

    /**
     * Test {@code MozMobileNetworkInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozMobileNetworkInfo() throws Exception {
        test("MozMobileNetworkInfo");
    }

    /**
     * Test {@code MozNDEFRecord}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozNDEFRecord() throws Exception {
        test("MozNDEFRecord");
    }

    /**
     * Test {@code MozNetworkStats}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozNetworkStats() throws Exception {
        test("MozNetworkStats");
    }

    /**
     * Test {@code MozNetworkStatsData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozNetworkStatsData() throws Exception {
        test("MozNetworkStatsData");
    }

    /**
     * Test {@code MozNetworkStatsManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozNetworkStatsManager() throws Exception {
        test("MozNetworkStatsManager");
    }

    /**
     * Test {@code MozNFC}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozNFC() throws Exception {
        test("MozNFC");
    }

    /**
     * Test {@code MozNFCPeer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozNFCPeer() throws Exception {
        test("MozNFCPeer");
    }

    /**
     * Test {@code MozNFCTag}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozNFCTag() throws Exception {
        test("MozNFCTag");
    }

    /**
     * Test {@code MozPowerManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozPowerManager() throws Exception {
        test("MozPowerManager");
    }

    /**
     * Test {@code mozRTCIceCandidate}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozRTCIceCandidate() throws Exception {
        test("mozRTCIceCandidate");
    }

    /**
     * Test {@code mozRTCPeerConnection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozRTCPeerConnection() throws Exception {
        test("mozRTCPeerConnection");
    }

    /**
     * Test {@code mozRTCSessionDescription}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozRTCSessionDescription() throws Exception {
        test("mozRTCSessionDescription");
    }

    /**
     * Test {@code MozSettingsEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozSettingsEvent() throws Exception {
        test("MozSettingsEvent");
    }

    /**
     * Test {@code MozSmsEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozSmsEvent() throws Exception {
        test("MozSmsEvent");
    }

    /**
     * Test {@code MozSmsFilter}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozSmsFilter() throws Exception {
        test("MozSmsFilter");
    }

    /**
     * Test {@code MozSmsManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozSmsManager() throws Exception {
        test("MozSmsManager");
    }

    /**
     * Test {@code MozSmsMessage}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozSmsMessage() throws Exception {
        test("MozSmsMessage");
    }

    /**
     * Test {@code MozSmsSegmentInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozSmsSegmentInfo() throws Exception {
        test("MozSmsSegmentInfo");
    }

    /**
     * Test {@code MozSocial}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozSocial() throws Exception {
        test("MozSocial");
    }

    /**
     * Test {@code MozTimeManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozTimeManager() throws Exception {
        test("MozTimeManager");
    }

    /**
     * Test {@code MozVoicemail}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozVoicemail() throws Exception {
        test("MozVoicemail");
    }

    /**
     * Test {@code MozVoicemailEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozVoicemailEvent() throws Exception {
        test("MozVoicemailEvent");
    }

    /**
     * Test {@code MozVoicemailStatus}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozVoicemailStatus() throws Exception {
        test("MozVoicemailStatus");
    }

    /**
     * Test {@code MozWifiConnectionInfoEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozWifiConnectionInfoEvent() throws Exception {
        test("MozWifiConnectionInfoEvent");
    }

    /**
     * Test {@code MozWifiP2pGroupOwner}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozWifiP2pGroupOwner() throws Exception {
        test("MozWifiP2pGroupOwner");
    }

    /**
     * Test {@code MozWifiP2pManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozWifiP2pManager() throws Exception {
        test("MozWifiP2pManager");
    }

    /**
     * Test {@code MozWifiStatusChangeEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mozWifiStatusChangeEvent() throws Exception {
        test("MozWifiStatusChangeEvent");
    }

    /**
     * Test {@code MSCurrentStyleCSSProperties}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void msCurrentStyleCSSProperties() throws Exception {
        test("MSCurrentStyleCSSProperties");
    }

    /**
     * Test {@code MSGestureEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void msGestureEvent() throws Exception {
        test("MSGestureEvent");
    }

    /**
     * Test {@code MSStyleCSSProperties}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void msStyleCSSProperties() throws Exception {
        test("MSStyleCSSProperties");
    }

    /**
     * Test {@code MutationEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void mutationEvent() throws Exception {
        test("MutationEvent");
    }

    /**
     * Test {@code MutationObserver}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mutationObserver() throws Exception {
        test("MutationObserver");
    }

    /**
     * Test {@code MutationRecord}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void mutationRecord() throws Exception {
        test("MutationRecord");
    }

    /**
     * Test {@code NamedNodeMap}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void namedNodeMap() throws Exception {
        test("NamedNodeMap");
    }

    /**
     * Test {@code NameList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void nameList() throws Exception {
        test("NameList");
    }

    /**
     * Test {@code Namespace}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void namespace() throws Exception {
        test("Namespace");
    }

    /**
     * Test {@code NamespaceCollection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void namespaceCollection() throws Exception {
        test("NamespaceCollection");
    }

    /**
     * Test {@code NaN}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void naN() throws Exception {
        test("NaN");
    }

    /**
     * Test {@code NativeXPathNSResolver}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void nativeXPathNSResolver() throws Exception {
        test("NativeXPathNSResolver");
    }

    /**
     * Test {@code Navigator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void navigator() throws Exception {
        test("Navigator");
    }

    /**
     * Test {@code NavigatorConcurrentHardware}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void navigatorConcurrentHardware() throws Exception {
        test("NavigatorConcurrentHardware");
    }

    /**
     * Test {@code NavigatorGeolocation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void navigatorGeolocation() throws Exception {
        test("NavigatorGeolocation");
    }

    /**
     * Test {@code NavigatorID}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void navigatorID() throws Exception {
        test("NavigatorID");
    }

    /**
     * Test {@code NavigatorLanguage}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void navigatorLanguage() throws Exception {
        test("NavigatorLanguage");
    }

    /**
     * Test {@code NavigatorOnLine}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void navigatorOnLine() throws Exception {
        test("NavigatorOnLine");
    }

    /**
     * Test {@code NavigatorPlugins}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void navigatorPlugins() throws Exception {
        test("NavigatorPlugins");
    }

    /**
     * Test {@code NavigatorStorage}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void navigatorStorage() throws Exception {
        test("NavigatorStorage");
    }

    /**
     * Test {@code NetworkInformation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void networkInformation() throws Exception {
        test("NetworkInformation");
    }

    /**
     * Test {@code Node}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void node() throws Exception {
        test("Node");
    }

    /**
     * Test {@code NodeFilter}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void nodeFilter() throws Exception {
        test("NodeFilter");
    }

    /**
     * Test {@code NodeIterator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void nodeIterator() throws Exception {
        test("NodeIterator");
    }

    /**
     * Test {@code NodeList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void nodeList() throws Exception {
        test("NodeList");
    }

    /**
     * Test {@code NonDocumentTypeChildNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void nonDocumentTypeChildNode() throws Exception {
        test("NonDocumentTypeChildNode");
    }

    /**
     * Test {@code Notation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void notation() throws Exception {
        test("Notation");
    }

    /**
     * Test {@code Notification}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("maxActions[GCE],permission[GCE],requestPermission()")
    @HtmlUnitNYI(CHROME = "permission[GCE],requestPermission()",
            EDGE = "permission[GCE],requestPermission()",
            FF = "permission[GCE],requestPermission()",
            FF_ESR = "permission[GCE],requestPermission()")
    public void notification() throws Exception {
        test("Notification");
    }

    /**
     * Test {@code NotificationEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void notificationEvent() throws Exception {
        test("NotificationEvent");
    }

    /**
     * Test {@code NotifyAudioAvailableEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void notifyAudioAvailableEvent() throws Exception {
        test("NotifyAudioAvailableEvent");
    }

    /**
     * Test {@code Number}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("isFinite(),isInteger(),isNaN(),isSafeInteger(),parseFloat(),parseInt()")
    public void number() throws Exception {
        test("Number");
    }

    /**
     * Test {@code Object}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("assign(),create(),defineProperties(),defineProperty(),entries(),freeze(),fromEntries(),"
            + "getOwnPropertyDescriptor(),getOwnPropertyDescriptors(),getOwnPropertyNames(),"
            + "getOwnPropertySymbols(),getPrototypeOf(),groupBy(),hasOwn(),is(),isExtensible(),isFrozen(),"
            + "isSealed(),keys(),preventExtensions(),seal(),setPrototypeOf(),values()")
    public void object() throws Exception {
        test("Object");
    }

    /**
     * Test {@code OES_element_index_uint}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void oes_element_index_uint() throws Exception {
        test("OES_element_index_uint");
    }

    /**
     * Test {@code OES_standard_derivatives}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void oes_standard_derivatives() throws Exception {
        test("OES_standard_derivatives");
    }

    /**
     * Test {@code OES_texture_float}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void oes_texture_float() throws Exception {
        test("OES_texture_float");
    }

    /**
     * Test {@code OES_texture_float_linear}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void oes_texture_float_linear() throws Exception {
        test("OES_texture_float_linear");
    }

    /**
     * Test {@code OES_texture_half_float}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void oes_texture_half_float() throws Exception {
        test("OES_texture_half_float");
    }

    /**
     * Test {@code OES_texture_half_float_linear}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void oes_texture_half_float_linear() throws Exception {
        test("OES_texture_half_float_linear");
    }

    /**
     * Test {@code OES_vertex_array_object}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void oes_vertex_array_object() throws Exception {
        test("OES_vertex_array_object");
    }

    /**
     * Test {@code OfflineAudioCompletionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void offlineAudioCompletionEvent() throws Exception {
        test("OfflineAudioCompletionEvent");
    }

    /**
     * Test {@code OfflineAudioContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void offlineAudioContext() throws Exception {
        test("OfflineAudioContext");
    }

    /**
     * Test {@code OfflineResourceList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void offlineResourceList() throws Exception {
        test("OfflineResourceList");
    }

    /**
     * Test {@code OffscreenCanvas}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError",
            FF = "ReferenceError",
            FF_ESR = "ReferenceError")
    public void offscreenCanvas() throws Exception {
        test("OffscreenCanvas");
    }

    /**
     * Test {@code Option}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void option() throws Exception {
        test("Option");
    }

    /**
     * Test {@code OscillatorNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void oscillatorNode() throws Exception {
        test("OscillatorNode");
    }

    /**
     * Test {@code OverflowEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void overflowEvent() throws Exception {
        test("OverflowEvent");
    }

    /**
     * Test {@code PageTransitionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void pageTransitionEvent() throws Exception {
        test("PageTransitionEvent");
    }

    /**
     * Test {@code PannerNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void pannerNode() throws Exception {
        test("PannerNode");
    }

    /**
     * Test {@code ParallelArray}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void parallelArray() throws Exception {
        test("ParallelArray");
    }

    /**
     * Test {@code ParentNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void parentNode() throws Exception {
        test("ParentNode");
    }

    /**
     * Test {@code parseFloat}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void parseFloat() throws Exception {
        test("parseFloat");
    }

    /**
     * Test {@code parseInt}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void parseInt() throws Exception {
        test("parseInt");
    }

    /**
     * Test {@code PasswordCredential}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void passwordCredential() throws Exception {
        test("PasswordCredential");
    }

    /**
     * Test {@code Path2D}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void path2D() throws Exception {
        test("Path2D");
    }

    /**
     * Test {@code PaymentAddress}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void paymentAddress() throws Exception {
        test("PaymentAddress");
    }

    /**
     * Test {@code PaymentRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "getSecurePaymentConfirmationCapabilities(),securePaymentConfirmationAvailability()",
            EDGE = "getSecurePaymentConfirmationCapabilities(),securePaymentConfirmationAvailability()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void paymentRequest() throws Exception {
        test("PaymentRequest");
    }

    /**
     * Test {@code PaymentResponse}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void paymentResponse() throws Exception {
        test("PaymentResponse");
    }

    /**
     * Test {@code Performance}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performance() throws Exception {
        test("Performance");
    }

    /**
     * Test {@code PerformanceEntry}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performanceEntry() throws Exception {
        test("PerformanceEntry");
    }

    /**
     * Test {@code PerformanceFrameTiming}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void performanceFrameTiming() throws Exception {
        test("PerformanceFrameTiming");
    }

    /**
     * Test {@code PerformanceMark}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performanceMark() throws Exception {
        test("PerformanceMark");
    }

    /**
     * Test {@code PerformanceMeasure}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performanceMeasure() throws Exception {
        test("PerformanceMeasure");
    }

    /**
     * Test {@code PerformanceNavigation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performanceNavigation() throws Exception {
        test("PerformanceNavigation");
    }

    /**
     * Test {@code PerformanceNavigationTiming}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performanceNavigationTiming() throws Exception {
        test("PerformanceNavigationTiming");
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
     * Test {@code PerformanceObserverEntryList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performanceObserverEntryList() throws Exception {
        test("PerformanceObserverEntryList");
    }

    /**
     * Test {@code PerformanceResourceTiming}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performanceResourceTiming() throws Exception {
        test("PerformanceResourceTiming");
    }

    /**
     * Test {@code PerformanceTiming}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void performanceTiming() throws Exception {
        test("PerformanceTiming");
    }

    /**
     * Test {@code PeriodicSyncEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void periodicSyncEvent() throws Exception {
        test("PeriodicSyncEvent");
    }

    /**
     * Test {@code PeriodicSyncManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void periodicSyncManager() throws Exception {
        test("PeriodicSyncManager");
    }

    /**
     * Test {@code PeriodicSyncRegistration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void periodicSyncRegistration() throws Exception {
        test("PeriodicSyncRegistration");
    }

    /**
     * Test {@code PeriodicWave}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void periodicWave() throws Exception {
        test("PeriodicWave");
    }

    /**
     * Test {@code Permissions}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void permissions() throws Exception {
        test("Permissions");
    }

    /**
     * Test {@code PermissionSettings}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void permissionSettings() throws Exception {
        test("PermissionSettings");
    }

    /**
     * Test {@code PermissionStatus}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void permissionStatus() throws Exception {
        test("PermissionStatus");
    }

    /**
     * Test {@code Plugin}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void plugin() throws Exception {
        test("Plugin");
    }

    /**
     * Test {@code PluginArray}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void pluginArray() throws Exception {
        test("PluginArray");
    }

    /**
     * Test {@code Point}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void point() throws Exception {
        test("Point");
    }

    /**
     * Test {@code PointerEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void pointerEvent() throws Exception {
        test("PointerEvent");
    }

    /**
     * Test {@code PopStateEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void popStateEvent() throws Exception {
        test("PopStateEvent");
    }

    /**
     * Test {@code Popup}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void popup() throws Exception {
        test("Popup");
    }

    /**
     * Test {@code PortCollection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void portCollection() throws Exception {
        test("PortCollection");
    }

    /**
     * Test {@code Position}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void position() throws Exception {
        test("Position");
    }

    /**
     * Test {@code PositionError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void positionError() throws Exception {
        test("PositionError");
    }

    /**
     * Test {@code PositionOptions}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void positionOptions() throws Exception {
        test("PositionOptions");
    }

    /**
     * Test {@code PositionSensorVRDevice}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void positionSensorVRDevice() throws Exception {
        test("PositionSensorVRDevice");
    }

    /**
     * Test {@code PowerManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void powerManager() throws Exception {
        test("PowerManager");
    }

    /**
     * Test {@code Presentation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void presentation() throws Exception {
        test("Presentation");
    }

    /**
     * Test {@code PresentationAvailability}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void presentationAvailability() throws Exception {
        test("PresentationAvailability");
    }

    /**
     * Test {@code PresentationConnection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void presentationConnection() throws Exception {
        test("PresentationConnection");
    }

    /**
     * Test {@code PresentationConnectionAvailableEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void presentationConnectionAvailableEvent() throws Exception {
        test("PresentationConnectionAvailableEvent");
    }

    /**
     * Test {@code PresentationConnectionClosedEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void presentationConnectionClosedEvent() throws Exception {
        test("PresentationConnectionClosedEvent");
    }

    /**
     * Test {@code PresentationConnectionCloseEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void presentationConnectionCloseEvent() throws Exception {
        test("PresentationConnectionCloseEvent");
    }

    /**
     * Test {@code PresentationConnectionList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError")
    public void presentationConnectionList() throws Exception {
        test("PresentationConnectionList");
    }

    /**
     * Test {@code PresentationReceiver}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError")
    public void presentationReceiver() throws Exception {
        test("PresentationReceiver");
    }

    /**
     * Test {@code PresentationRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void presentationRequest() throws Exception {
        test("PresentationRequest");
    }

    /**
     * Test {@code ProcessingInstruction}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void processingInstruction() throws Exception {
        test("ProcessingInstruction");
    }

    /**
     * Test {@code ProgressEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void progressEvent() throws Exception {
        test("ProgressEvent");
    }

    /**
     * Test {@code Promise}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "all(),allSettled(),any(),race(),reject(),resolve(),try(),withResolvers()",
            FF = "all(),allKeyed(),allSettled(),allSettledKeyed(),any(),race(),reject(),resolve(),try(),"
                + "withResolvers()")
    @HtmlUnitNYI(FF = "all(),allSettled(),any(),race(),reject(),resolve(),try(),withResolvers()")
    public void promise() throws Exception {
        test("Promise");
    }

    /**
     * Test {@code PromiseRejection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void promiseRejection() throws Exception {
        test("PromiseRejection");
    }

    /**
     * Test {@code PromiseRejectionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void promiseRejectionEvent() throws Exception {
        test("PromiseRejectionEvent");
    }

    /**
     * Test {@code PromiseResolver}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void promiseResolver() throws Exception {
        test("PromiseResolver");
    }

    /**
     * Test {@code Proxy}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("revocable()")
    public void proxy() throws Exception {
        test("Proxy");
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
     * Test {@code PushEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void pushEvent() throws Exception {
        test("PushEvent");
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
     * Test {@code PushMessageData}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void pushMessageData() throws Exception {
        test("PushMessageData");
    }

    /**
     * Test {@code PushRegistrationManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void pushRegistrationManager() throws Exception {
        test("PushRegistrationManager");
    }

    /**
     * Test {@code PushSubscription}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void pushSubscription() throws Exception {
        test("PushSubscription");
    }

    /**
     * Test {@code PushSubscriptionOptions}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void pushSubscriptionOptions() throws Exception {
        test("PushSubscriptionOptions");
    }

    /**
     * Test {@code RadioNodeList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void radioNodeList() throws Exception {
        test("RadioNodeList");
    }

    /**
     * Test {@code RandomSource}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void randomSource() throws Exception {
        test("RandomSource");
    }

    /**
     * Test {@code Range}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void range() throws Exception {
        test("Range");
    }

    /**
     * Test {@code RangeError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void rangeError() throws Exception {
        test("RangeError");
    }

    /**
     * Test {@code ReadableByteStream}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void readableByteStream() throws Exception {
        test("ReadableByteStream");
    }

    /**
     * Test {@code ReadableStream}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "-",
            FF = "from()",
            FF_ESR = "from()")
    @HtmlUnitNYI(FF = "-",
            FF_ESR = "-")
    public void readableStream() throws Exception {
        test("ReadableStream");
    }

    /**
     * Test {@code ReadableStreamDefaultReader}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void readableStreamDefaultReader() throws Exception {
        test("ReadableStreamDefaultReader");
    }

    /**
     * Test {@code ReferenceError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void referenceError() throws Exception {
        test("ReferenceError");
    }

    /**
     * Test {@code Reflect}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("apply(),construct(),defineProperty(),deleteProperty(),get(),getOwnPropertyDescriptor(),"
            + "getPrototypeOf(),has(),isExtensible(),ownKeys(),preventExtensions(),set(),setPrototypeOf()")
    public void reflect() throws Exception {
        test("Reflect");
    }

    /**
     * Test {@code RegExp}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "$&[GSC],$'[GSC],$+[GSC],$1[GSC],$2[GSC],$3[GSC],$4[GSC],$5[GSC],$6[GSC],$7[GSC],$8[GSC],"
                      + "$9[GSC],$_[GSC],$`[GSC],escape(),input[GSC],lastMatch[GSC],lastParen[GSC],leftContext[GSC],"
                      + "rightContext[GSC]",
            FF = "$&[G],$'[G],$+[G],$1[GE],$2[GE],$3[GE],$4[GE],$5[GE],$6[GE],$7[GE],$8[GE],$9[GE],$_[GS],$`[G],"
                + "escape(),input[GSE],lastMatch[GE],lastParen[GE],leftContext[GE],rightContext[GE]",
            FF_ESR = "$&[G],$'[G],$+[G],$1[GE],$2[GE],$3[GE],$4[GE],$5[GE],$6[GE],$7[GE],$8[GE],$9[GE],$_[GS],$`[G],"
                + "escape(),input[GSE],lastMatch[GE],lastParen[GE],leftContext[GE],rightContext[GE]")
    @HtmlUnitNYI(CHROME = "$&[GE],$'[GE],$*[GSE],$+[GE],$1[GE],$2[GE],$3[GE],$4[GE],$5[GE],$6[GE],$7[GE],$8[GE],"
                + "$9[GE],$_[GSE],$`[GE],input[GSE],lastMatch[GE],lastParen[GE],leftContext[GE],"
                + "multiline[GSE],rightContext[GE]",
            EDGE = "$&[GE],$'[GE],$*[GSE],$+[GE],$1[GE],$2[GE],$3[GE],$4[GE],$5[GE],$6[GE],$7[GE],$8[GE],"
                + "$9[GE],$_[GSE],$`[GE],input[GSE],lastMatch[GE],lastParen[GE],leftContext[GE],"
                + "multiline[GSE],rightContext[GE]",
            FF = "$&[GE],$'[GE],$*[GSE],$+[GE],$1[GE],$2[GE],$3[GE],$4[GE],$5[GE],$6[GE],$7[GE],$8[GE],"
                + "$9[GE],$_[GSE],$`[GE],input[GSE],lastMatch[GE],lastParen[GE],leftContext[GE],"
                + "multiline[GSE],rightContext[GE]",
            FF_ESR = "$&[GE],$'[GE],$*[GSE],$+[GE],$1[GE],$2[GE],$3[GE],$4[GE],$5[GE],$6[GE],$7[GE],$8[GE],"
                + "$9[GE],$_[GSE],$`[GE],input[GSE],lastMatch[GE],lastParen[GE],leftContext[GE],"
                + "multiline[GSE],rightContext[GE]")
    public void regExp() throws Exception {
        test("RegExp");
    }

    /**
     * Test {@code RemotePlayback}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void remotePlayback() throws Exception {
        test("RemotePlayback");
    }

    /**
     * Test {@code RenderingContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void renderingContext() throws Exception {
        test("RenderingContext");
    }

    /**
     * Test {@code Request}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void request() throws Exception {
        test("Request");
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
     * Test {@code RowContainer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void rowContainer() throws Exception {
        test("RowContainer");
    }

    /**
     * Test {@code RTCCertificate}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void rtcCertificate() throws Exception {
        test("RTCCertificate");
    }

    /**
     * Test {@code RTCConfiguration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void rtcConfiguration() throws Exception {
        test("RTCConfiguration");
    }

    /**
     * Test {@code RTCDataChannel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    @HtmlUnitNYI(CHROME = "ReferenceError",
            EDGE = "ReferenceError",
            FF = "ReferenceError",
            FF_ESR = "ReferenceError")
    public void rtcDataChannel() throws Exception {
        test("RTCDataChannel");
    }

    /**
     * Test {@code RTCDataChannelEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void rtcDataChannelEvent() throws Exception {
        test("RTCDataChannelEvent");
    }

    /**
     * Test {@code RTCIceCandidate}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void rtcIceCandidate() throws Exception {
        test("RTCIceCandidate");
    }

    /**
     * Test {@code RTCIceServer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void rtcIceServer() throws Exception {
        test("RTCIceServer");
    }

    /**
     * Test {@code RTCIdentityAssertion}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void rtcIdentityAssertion() throws Exception {
        test("RTCIdentityAssertion");
    }

    /**
     * Test {@code RTCIdentityErrorEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void rtcIdentityErrorEvent() throws Exception {
        test("RTCIdentityErrorEvent");
    }

    /**
     * Test {@code RTCIdentityEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void rtcIdentityEvent() throws Exception {
        test("RTCIdentityEvent");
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
     * Test {@code RTCPeerConnectionIceEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void rtcPeerConnectionIceEvent() throws Exception {
        test("RTCPeerConnectionIceEvent");
    }

    /**
     * Test {@code RTCSctpTransport}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void rtcSctpTransport() throws Exception {
        test("RTCSctpTransport");
    }

    /**
     * Test {@code RTCSessionDescription}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void rtcSessionDescription() throws Exception {
        test("RTCSessionDescription");
    }

    /**
     * Test {@code RTCSessionDescriptionCallback}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void rtcSessionDescriptionCallback() throws Exception {
        test("RTCSessionDescriptionCallback");
    }

    /**
     * Test {@code RTCStatsReport}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void rtcStatsReport() throws Exception {
        test("RTCStatsReport");
    }

    /**
     * Test {@code Screen}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void screen() throws Exception {
        test("Screen");
    }

    /**
     * Test {@code ScreenOrientation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void screenOrientation() throws Exception {
        test("ScreenOrientation");
    }

    /**
     * Test {@code ScriptProcessorNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void scriptProcessorNode() throws Exception {
        test("ScriptProcessorNode");
    }

    /**
     * Test {@code SecurityPolicyViolationEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void securityPolicyViolationEvent() throws Exception {
        test("SecurityPolicyViolationEvent");
    }

    /**
     * Test {@code Selection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void selection() throws Exception {
        test("Selection");
    }

    /**
     * Test {@code ServiceWorker}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void serviceWorker() throws Exception {
        test("ServiceWorker");
    }

    /**
     * Test {@code ServiceWorkerContainer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void serviceWorkerContainer() throws Exception {
        test("ServiceWorkerContainer");
    }

    /**
     * Test {@code ServiceWorkerGlobalScope}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void serviceWorkerGlobalScope() throws Exception {
        test("ServiceWorkerGlobalScope");
    }

    /**
     * Test {@code ServiceWorkerMessageEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void serviceWorkerMessageEvent() throws Exception {
        test("ServiceWorkerMessageEvent");
    }

    /**
     * Test {@code ServiceWorkerRegistration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void serviceWorkerRegistration() throws Exception {
        test("ServiceWorkerRegistration");
    }

    /**
     * Test {@code ServiceWorkerState}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void serviceWorkerState() throws Exception {
        test("ServiceWorkerState");
    }

    /**
     * Test {@code Set}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void set() throws Exception {
        test("Set");
    }

    /**
     * Test {@code SettingsLock}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void settingsLock() throws Exception {
        test("SettingsLock");
    }

    /**
     * Test {@code SettingsManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void settingsManager() throws Exception {
        test("SettingsManager");
    }

    /**
     * Test {@code ShadowRoot}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void shadowRoot() throws Exception {
        test("ShadowRoot");
    }

    /**
     * Test {@code SharedArrayBuffer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void sharedArrayBuffer() throws Exception {
        test("SharedArrayBuffer");
    }

    /**
     * Test {@code SharedKeyframeList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void sharedKeyframeList() throws Exception {
        test("SharedKeyframeList");
    }

    /**
     * Test {@code SharedWorker}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void sharedWorker() throws Exception {
        test("SharedWorker");
    }

    /**
     * Test {@code SharedWorkerGlobalScope}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void sharedWorkerGlobalScope() throws Exception {
        test("SharedWorkerGlobalScope");
    }

    /**
     * Test {@code SIMD}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd() throws Exception {
        test("SIMD");
    }

    /**
     * Test {@code SIMD.Bool16x8}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Bool16x8() throws Exception {
        test("SIMD.Bool16x8");
    }

    /**
     * Test {@code SIMD.Bool32x4}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Bool32x4() throws Exception {
        test("SIMD.Bool32x4");
    }

    /**
     * Test {@code SIMD.Bool64x2}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Bool64x2() throws Exception {
        test("SIMD.Bool64x2");
    }

    /**
     * Test {@code SIMD.Bool8x16}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Bool8x16() throws Exception {
        test("SIMD.Bool8x16");
    }

    /**
     * Test {@code SIMD.float32x4}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_float32x4() throws Exception {
        test("SIMD.float32x4");
    }

    /**
     * Test {@code SIMD.Float32x4}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Float32x4() throws Exception {
        test("SIMD.Float32x4");
    }

    /**
     * Test {@code SIMD.float64x2}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_float64x2() throws Exception {
        test("SIMD.float64x2");
    }

    /**
     * Test {@code SIMD.Float64x2}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Float64x2() throws Exception {
        test("SIMD.Float64x2");
    }

    /**
     * Test {@code SIMD.int16x8}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_int16x8() throws Exception {
        test("SIMD.int16x8");
    }

    /**
     * Test {@code SIMD.Int16x8}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Int16x8() throws Exception {
        test("SIMD.Int16x8");
    }

    /**
     * Test {@code SIMD.int32x4}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_int32x4() throws Exception {
        test("SIMD.int32x4");
    }

    /**
     * Test {@code SIMD.Int32x4}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Int32x4() throws Exception {
        test("SIMD.Int32x4");
    }

    /**
     * Test {@code SIMD.int8x16}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_int8x16() throws Exception {
        test("SIMD.int8x16");
    }

    /**
     * Test {@code SIMD.Int8x16}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Int8x16() throws Exception {
        test("SIMD.Int8x16");
    }

    /**
     * Test {@code SIMD.Uint16x8}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Uint16x8() throws Exception {
        test("SIMD.Uint16x8");
    }

    /**
     * Test {@code SIMD.Uint32x4}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Uint32x4() throws Exception {
        test("SIMD.Uint32x4");
    }

    /**
     * Test {@code SIMD.Uint8x16}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simd_Uint8x16() throws Exception {
        test("SIMD.Uint8x16");
    }

    /**
     * Test {@code SimpleArray}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void simpleArray() throws Exception {
        test("SimpleArray");
    }

    /**
     * Test {@code SiteBoundCredential}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void siteBoundCredential() throws Exception {
        test("SiteBoundCredential");
    }

    /**
     * Test {@code SourceBuffer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void sourceBuffer() throws Exception {
        test("SourceBuffer");
    }

    /**
     * Test {@code SourceBufferList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void sourceBufferList() throws Exception {
        test("SourceBufferList");
    }

    /**
     * Test {@code SpeechGrammar}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "-",
            FF_ESR = "ReferenceError")
    public void speechGrammar() throws Exception {
        test("SpeechGrammar");
    }

    /**
     * Test {@code SpeechGrammarList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "-",
            FF_ESR = "ReferenceError")
    public void speechGrammarList() throws Exception {
        test("SpeechGrammarList");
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
     * Test {@code SpeechRecognitionAlternative}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-")
    public void speechRecognitionAlternative() throws Exception {
        test("SpeechRecognitionAlternative");
    }

    /**
     * Test {@code SpeechRecognitionError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void speechRecognitionError() throws Exception {
        test("SpeechRecognitionError");
    }

    /**
     * Test {@code SpeechRecognitionErrorEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "-",
            FF_ESR = "ReferenceError")
    public void speechRecognitionErrorEvent() throws Exception {
        test("SpeechRecognitionErrorEvent");
    }

    /**
     * Test {@code SpeechRecognitionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "-",
            FF_ESR = "ReferenceError")
    public void speechRecognitionEvent() throws Exception {
        test("SpeechRecognitionEvent");
    }

    /**
     * Test {@code SpeechRecognitionResult}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-")
    public void speechRecognitionResult() throws Exception {
        test("SpeechRecognitionResult");
    }

    /**
     * Test {@code SpeechRecognitionResultList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-")
    public void speechRecognitionResultList() throws Exception {
        test("SpeechRecognitionResultList");
    }

    /**
     * Test {@code SpeechSynthesis}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void speechSynthesis() throws Exception {
        test("SpeechSynthesis");
    }

    /**
     * Test {@code SpeechSynthesisErrorEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void speechSynthesisErrorEvent() throws Exception {
        test("SpeechSynthesisErrorEvent");
    }

    /**
     * Test {@code SpeechSynthesisEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void speechSynthesisEvent() throws Exception {
        test("SpeechSynthesisEvent");
    }

    /**
     * Test {@code SpeechSynthesisUtterance}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void speechSynthesisUtterance() throws Exception {
        test("SpeechSynthesisUtterance");
    }

    /**
     * Test {@code SpeechSynthesisVoice}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void speechSynthesisVoice() throws Exception {
        test("SpeechSynthesisVoice");
    }

    /**
     * Test {@code StaticNodeList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void staticNodeList() throws Exception {
        test("StaticNodeList");
    }

    /**
     * Test {@code StereoPannerNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void stereoPannerNode() throws Exception {
        test("StereoPannerNode");
    }

    /**
     * Test {@code StopIteration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void stopIteration() throws Exception {
        test("StopIteration");
    }

    /**
     * Test {@code Storage}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void storage() throws Exception {
        test("Storage");
    }

    /**
     * Test {@code StorageEstimate}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void storageEstimate() throws Exception {
        test("StorageEstimate");
    }

    /**
     * Test {@code StorageEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void storageEvent() throws Exception {
        test("StorageEvent");
    }

    /**
     * Test {@code StorageManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void storageManager() throws Exception {
        test("StorageManager");
    }

    /**
     * Test {@code StorageQuota}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void storageQuota() throws Exception {
        test("StorageQuota");
    }

    /**
     * Test {@code String}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromCharCode(),fromCodePoint(),raw()")
    @HtmlUnitNYI(CHROME = "charAt(),charCodeAt(),concat(),equalsIgnoreCase(),fromCharCode(),fromCodePoint(),"
                + "indexOf(),lastIndexOf(),localeCompare(),match(),raw(),replace(),replaceAll(),search(),"
                + "slice(),split(),substr(),substring(),toLocaleLowerCase(),toLowerCase(),toUpperCase()",
            EDGE = "charAt(),charCodeAt(),concat(),equalsIgnoreCase(),fromCharCode(),fromCodePoint(),"
                + "indexOf(),lastIndexOf(),localeCompare(),match(),raw(),replace(),replaceAll(),search(),"
                + "slice(),split(),substr(),substring(),toLocaleLowerCase(),toLowerCase(),toUpperCase()",
            FF = "charAt(),charCodeAt(),concat(),equalsIgnoreCase(),fromCharCode(),fromCodePoint(),"
                + "indexOf(),lastIndexOf(),localeCompare(),match(),raw(),replace(),replaceAll(),search(),"
                + "slice(),split(),substr(),substring(),toLocaleLowerCase(),toLowerCase(),toUpperCase()",
            FF_ESR = "charAt(),charCodeAt(),concat(),equalsIgnoreCase(),fromCharCode(),fromCodePoint(),"
                + "indexOf(),lastIndexOf(),localeCompare(),match(),raw(),replace(),replaceAll(),search(),"
                + "slice(),split(),substr(),substring(),toLocaleLowerCase(),toLowerCase(),toUpperCase()")
    public void string() throws Exception {
        test("String");
    }

    /**
     * Test {@code StyleMedia}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void styleMedia() throws Exception {
        test("StyleMedia");
    }

    /**
     * Test {@code StyleSheet}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void styleSheet() throws Exception {
        test("StyleSheet");
    }

    /**
     * Test {@code StyleSheetList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void styleSheetList() throws Exception {
        test("StyleSheetList");
    }

    /**
     * Test {@code SubmitEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void submitEvent() throws Exception {
        test("SubmitEvent");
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
     * Test {@code SVGAElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAElement() throws Exception {
        test("SVGAElement");
    }

    /**
     * Test {@code SVGAltGlyphElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgAltGlyphElement() throws Exception {
        test("SVGAltGlyphElement");
    }

    /**
     * Test {@code SVGAngle}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAngle() throws Exception {
        test("SVGAngle");
    }

    /**
     * Test {@code SVGAnimateColorElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgAnimateColorElement() throws Exception {
        test("SVGAnimateColorElement");
    }

    /**
     * Test {@code SVGAnimatedAngle}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedAngle() throws Exception {
        test("SVGAnimatedAngle");
    }

    /**
     * Test {@code SVGAnimatedBoolean}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedBoolean() throws Exception {
        test("SVGAnimatedBoolean");
    }

    /**
     * Test {@code SVGAnimatedEnumeration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedEnumeration() throws Exception {
        test("SVGAnimatedEnumeration");
    }

    /**
     * Test {@code SVGAnimatedInteger}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedInteger() throws Exception {
        test("SVGAnimatedInteger");
    }

    /**
     * Test {@code SVGAnimatedLength}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedLength() throws Exception {
        test("SVGAnimatedLength");
    }

    /**
     * Test {@code SVGAnimatedLengthList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedLengthList() throws Exception {
        test("SVGAnimatedLengthList");
    }

    /**
     * Test {@code SVGAnimatedNumber}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedNumber() throws Exception {
        test("SVGAnimatedNumber");
    }

    /**
     * Test {@code SVGAnimatedNumberList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedNumberList() throws Exception {
        test("SVGAnimatedNumberList");
    }

    /**
     * Test {@code SVGAnimatedPoints}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgAnimatedPoints() throws Exception {
        test("SVGAnimatedPoints");
    }

    /**
     * Test {@code SVGAnimatedPreserveAspectRatio}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedPreserveAspectRatio() throws Exception {
        test("SVGAnimatedPreserveAspectRatio");
    }

    /**
     * Test {@code SVGAnimatedRect}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedRect() throws Exception {
        test("SVGAnimatedRect");
    }

    /**
     * Test {@code SVGAnimatedString}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedString() throws Exception {
        test("SVGAnimatedString");
    }

    /**
     * Test {@code SVGAnimatedTransformList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimatedTransformList() throws Exception {
        test("SVGAnimatedTransformList");
    }

    /**
     * Test {@code SVGAnimateElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimateElement() throws Exception {
        test("SVGAnimateElement");
    }

    /**
     * Test {@code SVGAnimateMotionElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimateMotionElement() throws Exception {
        test("SVGAnimateMotionElement");
    }

    /**
     * Test {@code SVGAnimateTransformElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimateTransformElement() throws Exception {
        test("SVGAnimateTransformElement");
    }

    /**
     * Test {@code SVGAnimationElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgAnimationElement() throws Exception {
        test("SVGAnimationElement");
    }

    /**
     * Test {@code SVGCircleElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgCircleElement() throws Exception {
        test("SVGCircleElement");
    }

    /**
     * Test {@code SVGClipPathElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgClipPathElement() throws Exception {
        test("SVGClipPathElement");
    }

    /**
     * Test {@code SVGComponentTransferFunctionElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgComponentTransferFunctionElement() throws Exception {
        test("SVGComponentTransferFunctionElement");
    }

    /**
     * Test {@code SVGCursorElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgCursorElement() throws Exception {
        test("SVGCursorElement");
    }

    /**
     * Test {@code SVGDefsElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgDefsElement() throws Exception {
        test("SVGDefsElement");
    }

    /**
     * Test {@code SVGDescElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgDescElement() throws Exception {
        test("SVGDescElement");
    }

    /**
     * Test {@code SVGDiscardElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgDiscardElement() throws Exception {
        test("SVGDiscardElement");
    }

    /**
     * Test {@code SVGDocument}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgDocument() throws Exception {
        test("SVGDocument");
    }

    /**
     * Test {@code SVGElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgElement() throws Exception {
        test("SVGElement");
    }

    /**
     * Test {@code SVGEllipseElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgEllipseElement() throws Exception {
        test("SVGEllipseElement");
    }

    /**
     * Test {@code SVGEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgEvent() throws Exception {
        test("SVGEvent");
    }

    /**
     * Test {@code SVGFEBlendElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEBlendElement() throws Exception {
        test("SVGFEBlendElement");
    }

    /**
     * Test {@code SVGFEColorMatrixElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEColorMatrixElement() throws Exception {
        test("SVGFEColorMatrixElement");
    }

    /**
     * Test {@code SVGFEComponentTransferElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEComponentTransferElement() throws Exception {
        test("SVGFEComponentTransferElement");
    }

    /**
     * Test {@code SVGFECompositeElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFECompositeElement() throws Exception {
        test("SVGFECompositeElement");
    }

    /**
     * Test {@code SVGFEConvolveMatrixElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEConvolveMatrixElement() throws Exception {
        test("SVGFEConvolveMatrixElement");
    }

    /**
     * Test {@code SVGFEDiffuseLightingElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEDiffuseLightingElement() throws Exception {
        test("SVGFEDiffuseLightingElement");
    }

    /**
     * Test {@code SVGFEDisplacementMapElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEDisplacementMapElement() throws Exception {
        test("SVGFEDisplacementMapElement");
    }

    /**
     * Test {@code SVGFEDistantLightElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEDistantLightElement() throws Exception {
        test("SVGFEDistantLightElement");
    }

    /**
     * Test {@code SVGFEDropShadowElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEDropShadowElement() throws Exception {
        test("SVGFEDropShadowElement");
    }

    /**
     * Test {@code SVGFEFloodElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEFloodElement() throws Exception {
        test("SVGFEFloodElement");
    }

    /**
     * Test {@code SVGFEFuncAElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEFuncAElement() throws Exception {
        test("SVGFEFuncAElement");
    }

    /**
     * Test {@code SVGFEFuncBElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEFuncBElement() throws Exception {
        test("SVGFEFuncBElement");
    }

    /**
     * Test {@code SVGFEFuncGElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEFuncGElement() throws Exception {
        test("SVGFEFuncGElement");
    }

    /**
     * Test {@code SVGFEFuncRElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEFuncRElement() throws Exception {
        test("SVGFEFuncRElement");
    }

    /**
     * Test {@code SVGFEGaussianBlurElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEGaussianBlurElement() throws Exception {
        test("SVGFEGaussianBlurElement");
    }

    /**
     * Test {@code SVGFEImageElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEImageElement() throws Exception {
        test("SVGFEImageElement");
    }

    /**
     * Test {@code SVGFEMergeElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEMergeElement() throws Exception {
        test("SVGFEMergeElement");
    }

    /**
     * Test {@code SVGFEMergeNodeElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEMergeNodeElement() throws Exception {
        test("SVGFEMergeNodeElement");
    }

    /**
     * Test {@code SVGFEMorphologyElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEMorphologyElement() throws Exception {
        test("SVGFEMorphologyElement");
    }

    /**
     * Test {@code SVGFEOffsetElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEOffsetElement() throws Exception {
        test("SVGFEOffsetElement");
    }

    /**
     * Test {@code SVGFEPointLightElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFEPointLightElement() throws Exception {
        test("SVGFEPointLightElement");
    }

    /**
     * Test {@code SVGFESpecularLightingElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFESpecularLightingElement() throws Exception {
        test("SVGFESpecularLightingElement");
    }

    /**
     * Test {@code SVGFESpotLightElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFESpotLightElement() throws Exception {
        test("SVGFESpotLightElement");
    }

    /**
     * Test {@code SVGFETileElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFETileElement() throws Exception {
        test("SVGFETileElement");
    }

    /**
     * Test {@code SVGFETurbulenceElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFETurbulenceElement() throws Exception {
        test("SVGFETurbulenceElement");
    }

    /**
     * Test {@code SVGFilterElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgFilterElement() throws Exception {
        test("SVGFilterElement");
    }

    /**
     * Test {@code SVGFontElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgFontElement() throws Exception {
        test("SVGFontElement");
    }

    /**
     * Test {@code SVGFontFaceElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgFontFaceElement() throws Exception {
        test("SVGFontFaceElement");
    }

    /**
     * Test {@code SVGFontFaceFormatElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgFontFaceFormatElement() throws Exception {
        test("SVGFontFaceFormatElement");
    }

    /**
     * Test {@code SVGFontFaceNameElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgFontFaceNameElement() throws Exception {
        test("SVGFontFaceNameElement");
    }

    /**
     * Test {@code SVGFontFaceSrcElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgFontFaceSrcElement() throws Exception {
        test("SVGFontFaceSrcElement");
    }

    /**
     * Test {@code SVGFontFaceUriElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgFontFaceUriElement() throws Exception {
        test("SVGFontFaceUriElement");
    }

    /**
     * Test {@code SVGForeignObjectElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgForeignObjectElement() throws Exception {
        test("SVGForeignObjectElement");
    }

    /**
     * Test {@code SVGGElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgGElement() throws Exception {
        test("SVGGElement");
    }

    /**
     * Test {@code SVGGeometryElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgGeometryElement() throws Exception {
        test("SVGGeometryElement");
    }

    /**
     * Test {@code SVGGlyphElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgGlyphElement() throws Exception {
        test("SVGGlyphElement");
    }

    /**
     * Test {@code SVGGradientElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgGradientElement() throws Exception {
        test("SVGGradientElement");
    }

    /**
     * Test {@code SVGGraphicsElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgGraphicsElement() throws Exception {
        test("SVGGraphicsElement");
    }

    /**
     * Test {@code SVGHKernElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgHKernElement() throws Exception {
        test("SVGHKernElement");
    }

    /**
     * Test {@code SVGImageElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgImageElement() throws Exception {
        test("SVGImageElement");
    }

    /**
     * Test {@code SVGLength}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgLength() throws Exception {
        test("SVGLength");
    }

    /**
     * Test {@code SVGLengthList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgLengthList() throws Exception {
        test("SVGLengthList");
    }

    /**
     * Test {@code SVGLinearGradientElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgLinearGradientElement() throws Exception {
        test("SVGLinearGradientElement");
    }

    /**
     * Test {@code SVGLineElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgLineElement() throws Exception {
        test("SVGLineElement");
    }

    /**
     * Test {@code SVGMarkerElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgMarkerElement() throws Exception {
        test("SVGMarkerElement");
    }

    /**
     * Test {@code SVGMaskElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgMaskElement() throws Exception {
        test("SVGMaskElement");
    }

    /**
     * Test {@code SVGMatrix}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgMatrix() throws Exception {
        test("SVGMatrix");
    }

    /**
     * Test {@code SVGMetadataElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgMetadataElement() throws Exception {
        test("SVGMetadataElement");
    }

    /**
     * Test {@code SVGMissingGlyphElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgMissingGlyphElement() throws Exception {
        test("SVGMissingGlyphElement");
    }

    /**
     * Test {@code SVGMPathElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgMPathElement() throws Exception {
        test("SVGMPathElement");
    }

    /**
     * Test {@code SVGNumber}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgNumber() throws Exception {
        test("SVGNumber");
    }

    /**
     * Test {@code SVGNumberList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgNumberList() throws Exception {
        test("SVGNumberList");
    }

    /**
     * Test {@code SVGPathElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgPathElement() throws Exception {
        test("SVGPathElement");
    }

    /**
     * Test {@code SVGPathSeg}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSeg() throws Exception {
        test("SVGPathSeg");
    }

    /**
     * Test {@code SVGPathSegArcAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegArcAbs() throws Exception {
        test("SVGPathSegArcAbs");
    }

    /**
     * Test {@code SVGPathSegArcRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegArcRel() throws Exception {
        test("SVGPathSegArcRel");
    }

    /**
     * Test {@code SVGPathSegClosePath}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegClosePath() throws Exception {
        test("SVGPathSegClosePath");
    }

    /**
     * Test {@code SVGPathSegCurvetoCubicAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegCurvetoCubicAbs() throws Exception {
        test("SVGPathSegCurvetoCubicAbs");
    }

    /**
     * Test {@code SVGPathSegCurvetoCubicRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegCurvetoCubicRel() throws Exception {
        test("SVGPathSegCurvetoCubicRel");
    }

    /**
     * Test {@code SVGPathSegCurvetoCubicSmoothAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegCurvetoCubicSmoothAbs() throws Exception {
        test("SVGPathSegCurvetoCubicSmoothAbs");
    }

    /**
     * Test {@code SVGPathSegCurvetoCubicSmoothRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegCurvetoCubicSmoothRel() throws Exception {
        test("SVGPathSegCurvetoCubicSmoothRel");
    }

    /**
     * Test {@code SVGPathSegCurvetoQuadraticAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegCurvetoQuadraticAbs() throws Exception {
        test("SVGPathSegCurvetoQuadraticAbs");
    }

    /**
     * Test {@code SVGPathSegCurvetoQuadraticRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegCurvetoQuadraticRel() throws Exception {
        test("SVGPathSegCurvetoQuadraticRel");
    }

    /**
     * Test {@code SVGPathSegCurvetoQuadraticSmoothAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegCurvetoQuadraticSmoothAbs() throws Exception {
        test("SVGPathSegCurvetoQuadraticSmoothAbs");
    }

    /**
     * Test {@code SVGPathSegCurvetoQuadraticSmoothRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegCurvetoQuadraticSmoothRel() throws Exception {
        test("SVGPathSegCurvetoQuadraticSmoothRel");
    }

    /**
     * Test {@code SVGPathSegLinetoAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegLinetoAbs() throws Exception {
        test("SVGPathSegLinetoAbs");
    }

    /**
     * Test {@code SVGPathSegLinetoHorizontalAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegLinetoHorizontalAbs() throws Exception {
        test("SVGPathSegLinetoHorizontalAbs");
    }

    /**
     * Test {@code SVGPathSegLinetoHorizontalRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegLinetoHorizontalRel() throws Exception {
        test("SVGPathSegLinetoHorizontalRel");
    }

    /**
     * Test {@code SVGPathSegLinetoRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegLinetoRel() throws Exception {
        test("SVGPathSegLinetoRel");
    }

    /**
     * Test {@code SVGPathSegLinetoVerticalAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegLinetoVerticalAbs() throws Exception {
        test("SVGPathSegLinetoVerticalAbs");
    }

    /**
     * Test {@code SVGPathSegLinetoVerticalRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegLinetoVerticalRel() throws Exception {
        test("SVGPathSegLinetoVerticalRel");
    }

    /**
     * Test {@code SVGPathSegList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegList() throws Exception {
        test("SVGPathSegList");
    }

    /**
     * Test {@code SVGPathSegMovetoAbs}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegMovetoAbs() throws Exception {
        test("SVGPathSegMovetoAbs");
    }

    /**
     * Test {@code SVGPathSegMovetoRel}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgPathSegMovetoRel() throws Exception {
        test("SVGPathSegMovetoRel");
    }

    /**
     * Test {@code SVGPatternElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgPatternElement() throws Exception {
        test("SVGPatternElement");
    }

    /**
     * Test {@code SVGPoint}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgPoint() throws Exception {
        test("SVGPoint");
    }

    /**
     * Test {@code SVGPointList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgPointList() throws Exception {
        test("SVGPointList");
    }

    /**
     * Test {@code SVGPolygonElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgPolygonElement() throws Exception {
        test("SVGPolygonElement");
    }

    /**
     * Test {@code SVGPolylineElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgPolylineElement() throws Exception {
        test("SVGPolylineElement");
    }

    /**
     * Test {@code SVGPreserveAspectRatio}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgPreserveAspectRatio() throws Exception {
        test("SVGPreserveAspectRatio");
    }

    /**
     * Test {@code SVGRadialGradientElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgRadialGradientElement() throws Exception {
        test("SVGRadialGradientElement");
    }

    /**
     * Test {@code SVGRect}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgRect() throws Exception {
        test("SVGRect");
    }

    /**
     * Test {@code SVGRectElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgRectElement() throws Exception {
        test("SVGRectElement");
    }

    /**
     * Test {@code SVGRenderingIntent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgRenderingIntent() throws Exception {
        test("SVGRenderingIntent");
    }

    /**
     * Test {@code SVGScriptElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgScriptElement() throws Exception {
        test("SVGScriptElement");
    }

    /**
     * Test {@code SVGSetElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgSetElement() throws Exception {
        test("SVGSetElement");
    }

    /**
     * Test {@code SVGStopElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgStopElement() throws Exception {
        test("SVGStopElement");
    }

    /**
     * Test {@code SVGStringList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgStringList() throws Exception {
        test("SVGStringList");
    }

    /**
     * Test {@code SVGStylable}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgStylable() throws Exception {
        test("SVGStylable");
    }

    /**
     * Test {@code SVGStyleElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgStyleElement() throws Exception {
        test("SVGStyleElement");
    }

    /**
     * Test {@code SVGSVGElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgSVGElement() throws Exception {
        test("SVGSVGElement");
    }

    /**
     * Test {@code SVGSwitchElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgSwitchElement() throws Exception {
        test("SVGSwitchElement");
    }

    /**
     * Test {@code SVGSymbolElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgSymbolElement() throws Exception {
        test("SVGSymbolElement");
    }

    /**
     * Test {@code SVGTests}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgTests() throws Exception {
        test("SVGTests");
    }

    /**
     * Test {@code SVGTextContentElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgTextContentElement() throws Exception {
        test("SVGTextContentElement");
    }

    /**
     * Test {@code SVGTextElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgTextElement() throws Exception {
        test("SVGTextElement");
    }

    /**
     * Test {@code SVGTextPathElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgTextPathElement() throws Exception {
        test("SVGTextPathElement");
    }

    /**
     * Test {@code SVGTextPositioningElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgTextPositioningElement() throws Exception {
        test("SVGTextPositioningElement");
    }

    /**
     * Test {@code SVGTitleElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgTitleElement() throws Exception {
        test("SVGTitleElement");
    }

    /**
     * Test {@code SVGTransform}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgTransform() throws Exception {
        test("SVGTransform");
    }

    /**
     * Test {@code SVGTransformable}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgTransformable() throws Exception {
        test("SVGTransformable");
    }

    /**
     * Test {@code SVGTransformList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgTransformList() throws Exception {
        test("SVGTransformList");
    }

    /**
     * Test {@code SVGTRefElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgTRefElement() throws Exception {
        test("SVGTRefElement");
    }

    /**
     * Test {@code SVGTSpanElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgTSpanElement() throws Exception {
        test("SVGTSpanElement");
    }

    /**
     * Test {@code SVGUnitTypes}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgUnitTypes() throws Exception {
        test("SVGUnitTypes");
    }

    /**
     * Test {@code SVGUseElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgUseElement() throws Exception {
        test("SVGUseElement");
    }

    /**
     * Test {@code SVGViewElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void svgViewElement() throws Exception {
        test("SVGViewElement");
    }

    /**
     * Test {@code SVGViewSpec}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgViewSpec() throws Exception {
        test("SVGViewSpec");
    }

    /**
     * Test {@code SVGVKernElement}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgVKernElement() throws Exception {
        test("SVGVKernElement");
    }

    /**
     * Test {@code SVGZoomEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void svgZoomEvent() throws Exception {
        test("SVGZoomEvent");
    }

    /**
     * Test {@code Symbol}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("asyncDispose[],asyncIterator[],dispose[],for(),hasInstance[],isConcatSpreadable[],"
            + "iterator[],keyFor(),match[],matchAll[],replace[],search[],species[],split[],toPrimitive[],"
            + "toStringTag[],unscopables[]")
    @HtmlUnitNYI(CHROME = "for(),hasInstance[],isConcatSpreadable[],isRegExp[],iterator[],keyFor(),match[],"
                + "matchAll[],replace[],search[],species[],split[],toPrimitive[],toStringTag[],"
                + "unscopables[]",
            EDGE = "for(),hasInstance[],isConcatSpreadable[],isRegExp[],iterator[],keyFor(),match[],"
                + "matchAll[],replace[],search[],species[],split[],toPrimitive[],toStringTag[],"
                + "unscopables[]",
            FF = "for(),hasInstance[],isConcatSpreadable[],isRegExp[],iterator[],keyFor(),match[],"
                + "matchAll[],replace[],search[],species[],split[],toPrimitive[],toStringTag[],"
                + "unscopables[]",
            FF_ESR = "for(),hasInstance[],isConcatSpreadable[],isRegExp[],iterator[],keyFor(),match[],"
                + "matchAll[],replace[],search[],species[],split[],toPrimitive[],toStringTag[],"
                + "unscopables[]")
    public void symbol() throws Exception {
        test("Symbol");
    }

    /**
     * Test {@code SyncEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void syncEvent() throws Exception {
        test("SyncEvent");
    }

    /**
     * Test {@code SyncManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void syncManager() throws Exception {
        test("SyncManager");
    }

    /**
     * Test {@code SyncRegistration}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void syncRegistration() throws Exception {
        test("SyncRegistration");
    }

    /**
     * Test {@code SyntaxError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void syntaxError() throws Exception {
        test("SyntaxError");
    }

    /**
     * Test {@code TCPServerSocket}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void tcpServerSocket() throws Exception {
        test("TCPServerSocket");
    }

    /**
     * Test {@code TCPSocket}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void tcpSocket() throws Exception {
        test("TCPSocket");
    }

    /**
     * Test {@code Telephony}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void telephony() throws Exception {
        test("Telephony");
    }

    /**
     * Test {@code TelephonyCall}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void telephonyCall() throws Exception {
        test("TelephonyCall");
    }

    /**
     * Test {@code TelephonyCallGroup}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void telephonyCallGroup() throws Exception {
        test("TelephonyCallGroup");
    }

    /**
     * Test {@code Text}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void text() throws Exception {
        test("Text");
    }

    /**
     * Test {@code TextDecoder}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void textDecoder() throws Exception {
        test("TextDecoder");
    }

    /**
     * Test {@code TextEncoder}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void textEncoder() throws Exception {
        test("TextEncoder");
    }

    /**
     * Test {@code TextEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void textEvent() throws Exception {
        test("TextEvent");
    }

    /**
     * Test {@code TextMetrics}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void textMetrics() throws Exception {
        test("TextMetrics");
    }

    /**
     * Test {@code TextRange}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void textRange() throws Exception {
        test("TextRange");
    }

    /**
     * Test {@code TextTrack}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void textTrack() throws Exception {
        test("TextTrack");
    }

    /**
     * Test {@code TextTrackCue}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void textTrackCue() throws Exception {
        test("TextTrackCue");
    }

    /**
     * Test {@code TextTrackCueList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void textTrackCueList() throws Exception {
        test("TextTrackCueList");
    }

    /**
     * Test {@code TextTrackList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void textTrackList() throws Exception {
        test("TextTrackList");
    }

    /**
     * Test {@code TimeEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void timeEvent() throws Exception {
        test("TimeEvent");
    }

    /**
     * Test {@code TimeRanges}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void timeRanges() throws Exception {
        test("TimeRanges");
    }

    /**
     * Test {@code ToggleEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void toggleEvent() throws Exception {
        test("ToggleEvent");
    }

    /**
     * Test {@code Touch}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void touch() throws Exception {
        test("Touch");
    }

    /**
     * Test {@code TouchEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void touchEvent() throws Exception {
        test("TouchEvent");
    }

    /**
     * Test {@code TouchList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void touchList() throws Exception {
        test("TouchList");
    }

    /**
     * Test {@code TrackDefault}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void trackDefault() throws Exception {
        test("TrackDefault");
    }

    /**
     * Test {@code TrackDefaultList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void trackDefaultList() throws Exception {
        test("TrackDefaultList");
    }

    /**
     * Test {@code TrackEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void trackEvent() throws Exception {
        test("TrackEvent");
    }

    /**
     * Test {@code Transferable}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void transferable() throws Exception {
        test("Transferable");
    }

    /**
     * Test {@code TransitionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void transitionEvent() throws Exception {
        test("TransitionEvent");
    }

    /**
     * Test {@code TreeWalker}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void treeWalker() throws Exception {
        test("TreeWalker");
    }

    /**
     * Test {@code TypedArray}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void typedArray() throws Exception {
        test("TypedArray");
    }

    /**
     * Test {@code TypeError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void typeError() throws Exception {
        test("TypeError");
    }

    /**
     * Test {@code TypeInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void typeInfo() throws Exception {
        test("TypeInfo");
    }

    /**
     * Test {@code UDPSocket}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void uDPSocket() throws Exception {
        test("UDPSocket");
    }

    /**
     * Test {@code UIEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void uiEvent() throws Exception {
        test("UIEvent");
    }

    /**
     * Test {@code Uint16Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void uint16Array() throws Exception {
        test("Uint16Array");
    }

    /**
     * Test {@code Uint32Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void uint32Array() throws Exception {
        test("Uint32Array");
    }

    /**
     * Test {@code Uint8Array}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromBase64(),fromHex()")
    public void uint8Array() throws Exception {
        test("Uint8Array");
    }

    /**
     * Test {@code Uint8ClampedArray}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void uint8ClampedArray() throws Exception {
        test("Uint8ClampedArray");
    }

    /**
     * Test {@code undefined}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void undefined() throws Exception {
        test("undefined");
    }

    /**
     * Test {@code unescape}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void unescape() throws Exception {
        test("unescape");
    }

    /**
     * Test {@code uneval}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void uneval() throws Exception {
        test("uneval");
    }

    /**
     * Test {@code URIError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void uriError() throws Exception {
        test("URIError");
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
     * Test {@code URLSearchParams}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void urlSearchParams() throws Exception {
        test("URLSearchParams");
    }

    /**
     * Test {@code URLUtils}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void urlUtils() throws Exception {
        test("URLUtils");
    }

    /**
     * Test {@code URLUtilsReadOnly}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void urlUtilsReadOnly() throws Exception {
        test("URLUtilsReadOnly");
    }

    /**
     * Test {@code UserDataHandler}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void userDataHandler() throws Exception {
        test("UserDataHandler");
    }

    /**
     * Test {@code UserProximityEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void userProximityEvent() throws Exception {
        test("UserProximityEvent");
    }

    /**
     * Test {@code USVString}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void uSVString() throws Exception {
        test("USVString");
    }

    /**
     * Test {@code ValidityState}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void validityState() throws Exception {
        test("ValidityState");
    }

    /**
     * Test {@code VideoPlaybackQuality}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void videoPlaybackQuality() throws Exception {
        test("VideoPlaybackQuality");
    }

    /**
     * Test {@code VRDevice}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrDevice() throws Exception {
        test("VRDevice");
    }

    /**
     * Test {@code VRDisplay}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrDisplay() throws Exception {
        test("VRDisplay");
    }

    /**
     * Test {@code VRDisplayCapabilities}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrDisplayCapabilities() throws Exception {
        test("VRDisplayCapabilities");
    }

    /**
     * Test {@code VREyeParameters}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrEyeParameters() throws Exception {
        test("VREyeParameters");
    }

    /**
     * Test {@code VRFieldOfView}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrFieldOfView() throws Exception {
        test("VRFieldOfView");
    }

    /**
     * Test {@code VRFieldOfViewReadOnly}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrFieldOfViewReadOnly() throws Exception {
        test("VRFieldOfViewReadOnly");
    }

    /**
     * Test {@code VRLayer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrLayer() throws Exception {
        test("VRLayer");
    }

    /**
     * Test {@code VRPose}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrPose() throws Exception {
        test("VRPose");
    }

    /**
     * Test {@code VRPositionState}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrPositionState() throws Exception {
        test("VRPositionState");
    }

    /**
     * Test {@code VRStageParameters}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void vrStageParameters() throws Exception {
        test("VRStageParameters");
    }

    /**
     * Test {@code VTTCue}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void vTTCue() throws Exception {
        test("VTTCue");
    }

    /**
     * Test {@code WaveShaperNode}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void waveShaperNode() throws Exception {
        test("WaveShaperNode");
    }

    /**
     * Test {@code WeakMap}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void weakMap() throws Exception {
        test("WeakMap");
    }

    /**
     * Test {@code WeakSet}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void weakSet() throws Exception {
        test("WeakSet");
    }

    /**
     * Test {@code WebGL}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL() throws Exception {
        test("WebGL");
    }

    /**
     * Test {@code WEBGL_color_buffer_float}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_color_buffer_float() throws Exception {
        test("WEBGL_color_buffer_float");
    }

    /**
     * Test {@code WEBGL_compressed_texture_atc}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_compressed_texture_atc() throws Exception {
        test("WEBGL_compressed_texture_atc");
    }

    /**
     * Test {@code WEBGL_compressed_texture_es3}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_compressed_texture_es3() throws Exception {
        test("WEBGL_compressed_texture_es3");
    }

    /**
     * Test {@code WEBGL_compressed_texture_etc}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void wEBGL_compressed_texture_etc() throws Exception {
        test("WEBGL_compressed_texture_etc");
    }

    /**
     * Test {@code WEBGL_compressed_texture_etc1}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_compressed_texture_etc1() throws Exception {
        test("WEBGL_compressed_texture_etc1");
    }

    /**
     * Test {@code WEBGL_compressed_texture_pvrtc}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_compressed_texture_pvrtc() throws Exception {
        test("WEBGL_compressed_texture_pvrtc");
    }

    /**
     * Test {@code WEBGL_compressed_texture_s3tc}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_compressed_texture_s3tc() throws Exception {
        test("WEBGL_compressed_texture_s3tc");
    }

    /**
     * Test {@code WEBGL_debug_renderer_info}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_debug_renderer_info() throws Exception {
        test("WEBGL_debug_renderer_info");
    }

    /**
     * Test {@code WEBGL_debug_shaders}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_debug_shaders() throws Exception {
        test("WEBGL_debug_shaders");
    }

    /**
     * Test {@code WEBGL_depth_texture}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_depth_texture() throws Exception {
        test("WEBGL_depth_texture");
    }

    /**
     * Test {@code WEBGL_draw_buffers}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_draw_buffers() throws Exception {
        test("WEBGL_draw_buffers");
    }

    /**
     * Test {@code WEBGL_lose_context}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGL_lose_context() throws Exception {
        test("WEBGL_lose_context");
    }

    /**
     * Test {@code WebGL2RenderingContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGL2RenderingContext() throws Exception {
        test("WebGL2RenderingContext");
    }

    /**
     * Test {@code WebGLActiveInfo}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLActiveInfo() throws Exception {
        test("WebGLActiveInfo");
    }

    /**
     * Test {@code WebGLBuffer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLBuffer() throws Exception {
        test("WebGLBuffer");
    }

    /**
     * Test {@code WebGLContextEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLContextEvent() throws Exception {
        test("WebGLContextEvent");
    }

    /**
     * Test {@code WebGLFramebuffer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLFramebuffer() throws Exception {
        test("WebGLFramebuffer");
    }

    /**
     * Test {@code WebGLProgram}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLProgram() throws Exception {
        test("WebGLProgram");
    }

    /**
     * Test {@code WebGLQuery}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLQuery() throws Exception {
        test("WebGLQuery");
    }

    /**
     * Test {@code WebGLRenderbuffer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLRenderbuffer() throws Exception {
        test("WebGLRenderbuffer");
    }

    /**
     * Test {@code WebGLRenderingContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLRenderingContext() throws Exception {
        test("WebGLRenderingContext");
    }

    /**
     * Test {@code WebGLSampler}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLSampler() throws Exception {
        test("WebGLSampler");
    }

    /**
     * Test {@code WebGLShader}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLShader() throws Exception {
        test("WebGLShader");
    }

    /**
     * Test {@code WebGLShaderPrecisionFormat}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLShaderPrecisionFormat() throws Exception {
        test("WebGLShaderPrecisionFormat");
    }

    /**
     * Test {@code WebGLSync}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLSync() throws Exception {
        test("WebGLSync");
    }

    /**
     * Test {@code WebGLTexture}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLTexture() throws Exception {
        test("WebGLTexture");
    }

    /**
     * Test {@code WebGLTimerQueryEXT}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGLTimerQueryEXT() throws Exception {
        test("WebGLTimerQueryEXT");
    }

    /**
     * Test {@code WebGLTransformFeedback}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLTransformFeedback() throws Exception {
        test("WebGLTransformFeedback");
    }

    /**
     * Test {@code WebGLUniformLocation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLUniformLocation() throws Exception {
        test("WebGLUniformLocation");
    }

    /**
     * Test {@code WebGLVertexArrayObject}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webGLVertexArrayObject() throws Exception {
        test("WebGLVertexArrayObject");
    }

    /**
     * Test {@code WebGLVertexArrayObjectOES}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webGLVertexArrayObjectOES() throws Exception {
        test("WebGLVertexArrayObjectOES");
    }

    /**
     * Test {@code WebKitAnimationEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webKitAnimationEvent() throws Exception {
        test("WebKitAnimationEvent");
    }

    /**
     * Test {@code webkitAudioContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitAudioContext() throws Exception {
        test("webkitAudioContext");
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
     * Test {@code webkitIDBCursor}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitIDBCursor() throws Exception {
        test("webkitIDBCursor");
    }

    /**
     * Test {@code webkitIDBDatabase}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitIDBDatabase() throws Exception {
        test("webkitIDBDatabase");
    }

    /**
     * Test {@code webkitIDBFactory}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitIDBFactory() throws Exception {
        test("webkitIDBFactory");
    }

    /**
     * Test {@code webkitIDBIndex}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitIDBIndex() throws Exception {
        test("webkitIDBIndex");
    }

    /**
     * Test {@code webkitIDBKeyRange}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitIDBKeyRange() throws Exception {
        test("webkitIDBKeyRange");
    }

    /**
     * Test {@code webkitIDBObjectStore}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitIDBObjectStore() throws Exception {
        test("webkitIDBObjectStore");
    }

    /**
     * Test {@code webkitIDBRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitIDBRequest() throws Exception {
        test("webkitIDBRequest");
    }

    /**
     * Test {@code webkitIDBTransaction}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitIDBTransaction() throws Exception {
        test("webkitIDBTransaction");
    }

    /**
     * Test {@code webkitMediaStream}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void webkitMediaStream() throws Exception {
        test("webkitMediaStream");
    }

    /**
     * Test {@code WebKitMutationObserver}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    public void webKitMutationObserver() throws Exception {
        test("WebKitMutationObserver");
    }

    /**
     * Test {@code webkitOfflineAudioContext}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitOfflineAudioContext() throws Exception {
        test("webkitOfflineAudioContext");
    }

    /**
     * Test {@code webkitRTCPeerConnection}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "cancelDiagnosticLogging(),generateCertificate(),startDiagnosticLogging(),"
                + "stopDiagnosticLogging()",
            EDGE = "cancelDiagnosticLogging(),generateCertificate(),startDiagnosticLogging(),"
                + "stopDiagnosticLogging()")
    @HtmlUnitNYI(CHROME = "-",
            EDGE = "-")
    public void webkitRTCPeerConnection() throws Exception {
        test("webkitRTCPeerConnection");
    }

    /**
     * Test {@code webkitRTCSessionDescription}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webkitRTCSessionDescription() throws Exception {
        test("webkitRTCSessionDescription");
    }

    /**
     * Test {@code webkitSpeechGrammar}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "-",
            FF_ESR = "ReferenceError")
    public void webkitSpeechGrammar() throws Exception {
        test("webkitSpeechGrammar");
    }

    /**
     * Test {@code webkitSpeechGrammarList}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "-",
            FF_ESR = "ReferenceError")
    public void webkitSpeechGrammarList() throws Exception {
        test("webkitSpeechGrammarList");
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
            EDGE = "-")
    public void webkitSpeechRecognition() throws Exception {
        test("webkitSpeechRecognition");
    }

    /**
     * Test {@code webkitSpeechRecognitionError}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(FF = "-")
    public void webkitSpeechRecognitionError() throws Exception {
        test("webkitSpeechRecognitionError");
    }

    /**
     * Test {@code webkitSpeechRecognitionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            CHROME = "-",
            EDGE = "-")
    @HtmlUnitNYI(FF = "-")
    public void webkitSpeechRecognitionEvent() throws Exception {
        test("webkitSpeechRecognitionEvent");
    }

    /**
     * Test {@code WebKitTransitionEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webKitTransitionEvent() throws Exception {
        test("WebKitTransitionEvent");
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

    /**
     * Test {@code WebSMS}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webSMS() throws Exception {
        test("WebSMS");
    }

    /**
     * Test {@code WebSocket}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void webSocket() throws Exception {
        test("WebSocket");
    }

    /**
     * Test {@code WebSockets}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webSockets() throws Exception {
        test("WebSockets");
    }

    /**
     * Test {@code WebVTT}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void webVTT() throws Exception {
        test("WebVTT");
    }

    /**
     * Test {@code WheelEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void wheelEvent() throws Exception {
        test("WheelEvent");
    }

    /**
     * Test {@code WifiManager}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void wifiManager() throws Exception {
        test("WifiManager");
    }

    /**
     * Test {@code Window}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void window() throws Exception {
        test("Window");
    }

    /**
     * Test {@code WindowBase64}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void windowBase64() throws Exception {
        test("WindowBase64");
    }

    /**
     * Test {@code WindowClient}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void windowClient() throws Exception {
        test("WindowClient");
    }

    /**
     * Test {@code WindowEventHandlers}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void windowEventHandlers() throws Exception {
        test("WindowEventHandlers");
    }

    /**
     * Test {@code WindowEventHandlers.onbeforeprint}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void windowEventHandlers_onbeforeprint() throws Exception {
        test("WindowEventHandlers.onbeforeprint");
    }

    /**
     * Test {@code WindowOrWorkerGlobalScope}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void windowOrWorkerGlobalScope() throws Exception {
        test("WindowOrWorkerGlobalScope");
    }

    /**
     * Test {@code WindowProperties}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void windowProperties() throws Exception {
        test("WindowProperties");
    }

    /**
     * Test {@code WindowTimers}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void windowTimers() throws Exception {
        test("WindowTimers");
    }

    /**
     * Test {@code Worker}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void worker() throws Exception {
        test("Worker");
    }

    /**
     * Test {@code WorkerGlobalScope}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void workerGlobalScope() throws Exception {
        test("WorkerGlobalScope");
    }

    /**
     * Test {@code WorkerLocation}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void workerLocation() throws Exception {
        test("WorkerLocation");
    }

    /**
     * Test {@code WorkerNavigator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void workerNavigator() throws Exception {
        test("WorkerNavigator");
    }

    /**
     * Test {@code XDomainRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void xDomainRequest() throws Exception {
        test("XDomainRequest");
    }

    /**
     * Test {@code XMLDocument}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void xmlDocument() throws Exception {
        test("XMLDocument");
    }

    /**
     * Test {@code XMLHttpRequest}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void xmlHttpRequest() throws Exception {
        test("XMLHttpRequest");
    }

    /**
     * Test {@code XMLHttpRequestEventTarget}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void xmlHttpRequestEventTarget() throws Exception {
        test("XMLHttpRequestEventTarget");
    }

    /**
     * Test {@code XMLHttpRequestProgressEvent}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void xmlHttpRequestProgressEvent() throws Exception {
        test("XMLHttpRequestProgressEvent");
    }

    /**
     * Test {@code XMLHttpRequestUpload}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void xmlHttpRequestUpload() throws Exception {
        test("XMLHttpRequestUpload");
    }

    /**
     * Test {@code XMLSerializer}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void xmlSerializer() throws Exception {
        test("XMLSerializer");
    }

    /**
     * Test {@code XPathEvaluator}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void xPathEvaluator() throws Exception {
        test("XPathEvaluator");
    }

    /**
     * Test {@code XPathExpression}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void xPathExpression() throws Exception {
        test("XPathExpression");
    }

    /**
     * Test {@code XPathNSResolver}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void xPathNSResolver() throws Exception {
        test("XPathNSResolver");
    }

    /**
     * Test {@code XPathResult}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-")
    public void xPathResult() throws Exception {
        test("XPathResult");
    }

    /**
     * Test {@code XSLTemplate}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("ReferenceError")
    public void xsltemplate() throws Exception {
        test("XSLTemplate");
    }

    /**
     * Test {@code XSLTProcessor}.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = "ReferenceError",
            FF = "-",
            FF_ESR = "-")
    public void xsltProcessor() throws Exception {
        test("XSLTProcessor");
    }
}
