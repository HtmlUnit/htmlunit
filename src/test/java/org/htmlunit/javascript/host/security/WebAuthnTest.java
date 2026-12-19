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
package org.htmlunit.javascript.host.security;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;
import org.openqa.selenium.virtualauthenticator.HasVirtualAuthenticator;
import org.openqa.selenium.virtualauthenticator.VirtualAuthenticator;
import org.openqa.selenium.virtualauthenticator.VirtualAuthenticatorOptions;

/**
 * Tests for the Web Authentication API using the virtual authenticator of the WebDriver.
 * The Firefox driver does not support virtual authenticators; the tests are skipped for the real
 * Firefox (HtmlUnit runs them for all browser versions).
 *
 * @author Ronald Brill
 */
public class WebAuthnTest extends WebDriverTestCase {

    private static final String HELPERS =
        "  function b64(buffer) {\n"
        + "    var bytes = new Uint8Array(buffer);\n"
        + "    var s = '';\n"
        + "    for (var i = 0; i < bytes.length; i++) { s += String.fromCharCode(bytes[i]); }\n"
        + "    return btoa(s).replace(/\\+/g, '-').replace(/\\//g, '_').replace(/=+$/, '');\n"
        + "  }\n"
        + "  function creationOptions() {\n"
        + "    return { challenge: new Uint8Array([1, 2, 3, 4]), rp: { name: 'HtmlUnit' },\n"
        + "             user: { id: new Uint8Array([5, 6, 7, 8]), name: 'joe', displayName: 'Joe' },\n"
        + "             pubKeyCredParams: [{ type: 'public-key', alg: -7 }] };\n"
        + "  }\n"
        + "  function requestOptions(id) {\n"
        + "    var options = { challenge: new Uint8Array([9, 8, 7, 6]) };\n"
        + "    if (id) { options.allowCredentials = [{ type: 'public-key', id: id }]; }\n"
        + "    return options;\n"
        + "  }\n"
        // converts a DER encoded ECDSA signature into r | s (32 bytes each)
        + "  function derToRaw(der) {\n"
        + "    var raw = new Uint8Array(64);\n"
        + "    var pos = 2;\n"
        + "    for (var part = 0; part < 2; part++) {\n"
        + "      var length = der[pos + 1];\n"
        + "      var value = der.slice(pos + 2, pos + 2 + length);\n"
        + "      while (value.length > 32) { value = value.slice(1); }\n"
        + "      raw.set(value, part * 32 + 32 - value.length);\n"
        + "      pos += 2 + length;\n"
        + "    }\n"
        + "    return raw;\n"
        + "  }\n";

    private final List<Runnable> cleanup_ = new ArrayList<>();

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"public-key", "true", "true", "[object AuthenticatorAttestationResponse]",
             "cross-platform", "usb", "-7", "{}", "webauthn.create", "AQIDBA", "true", "false"})
    public void create() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        log(c.type);\n"
            + "        log(c instanceof PublicKeyCredential);\n"
            + "        log(c.id == b64(c.rawId));\n"
            + "        log(c.response);\n"
            + "        log(c.authenticatorAttachment);\n"
            + "        log(c.response.getTransports());\n"
            + "        log(c.response.getPublicKeyAlgorithm());\n"
            + "        log(JSON.stringify(c.getClientExtensionResults()));\n"
            + "        var clientData = JSON.parse(new TextDecoder().decode(c.response.clientDataJSON));\n"
            + "        log(clientData.type);\n"
            + "        log(clientData.challenge);\n"
            + "        log(clientData.origin == location.origin);\n"
            + "        log(clientData.crossOrigin);\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * The flags are user present (1) and attested credential data (64).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "65", "true"})
    public void createAuthenticatorData() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var data = new Uint8Array(c.response.getAuthenticatorData());\n"
            + "        var host = new TextEncoder().encode(location.hostname);\n"
            + "        return crypto.subtle.digest('SHA-256', host).then(function(hash) {\n"
            + "          log(b64(hash) == b64(data.slice(0, 32)));\n"
            + "          log(data[32]);\n"
            + "          var idLength = data[53] * 256 + data[54];\n"
            + "          log(b64(data.slice(55, 55 + idLength)) == c.id);\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"91", "true"})
    public void createPublicKey() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var spki = c.response.getPublicKey();\n"
            + "        log(spki.byteLength);\n"
            + "        var algorithm = { name: 'ECDSA', namedCurve: 'P-256' };\n"
            + "        return crypto.subtle.importKey('spki', spki, algorithm, true, ['verify'])\n"
            + "          .then(function(key) { log(key.type == 'public'); });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"platform", "internal"})
    public void createPlatformAuthenticator() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                .setTransport(VirtualAuthenticatorOptions.Transport.INTERNAL));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { authenticatorAttachment: 'platform' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) {\n"
            + "        log(c.authenticatorAttachment);\n"
            + "        log(c.response.getTransports());\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * The signature counter of the registration.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("1")
    public void createSignCount() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var data = new Uint8Array(c.response.getAuthenticatorData());\n"
            + "        log(new DataView(data.buffer).getUint32(33));\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-257")
    public void createRs256() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.pubKeyCredParams = [{ type: 'public-key', alg: -257 }];\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { log(c.response.getPublicKeyAlgorithm()); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError/DOMException")
    public void createExcludeCredentials() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var options = creationOptions();\n"
            + "        options.excludeCredentials = [{ type: 'public-key', id: c.rawId }];\n"
            + "        return navigator.credentials.create({ publicKey: options });\n"
            + "      })\n"
            + "      .then(function(c) { log('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * A real browser waits until the timeout if the user does not consent; the request is
     * aborted after 500ms. HtmlUnit rejects the request at once.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("AbortError/DOMException")
    @HtmlUnitNYI(CHROME = "NotAllowedError/DOMException",
            EDGE = "NotAllowedError/DOMException",
            FF = "NotAllowedError/DOMException",
            FF_ESR = "NotAllowedError/DOMException")
    public void createUserNotConsenting() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                .setIsUserConsenting(false));
        final String js =
            "    var controller = new AbortController();\n"
            + "    navigator.credentials.create({ publicKey: creationOptions(), signal: controller.signal })\n"
            + "      .then(function(c) { log('created'); }).catch(logEx);\n"
            + "    setTimeout(function() { controller.abort(); }, 500);\n";
        test(js);
    }

    /**
     * The flags contain user present (1) and user verified (4).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("5")
    public void createUserVerified() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                .setHasUserVerification(true)
                .setIsUserVerified(true));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { userVerification: 'required' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) {\n"
            + "        log(new Uint8Array(c.response.getAuthenticatorData())[32] & 5);\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError/DOMException")
    public void createRpIdOtherDomain() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.rp.id = 'example.com';\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { log('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "[object AuthenticatorAssertionResponse]", "cross-platform", "null", "true",
             "webauthn.get", "CQgHBg", "true", "false"})
    public void get() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(c.rawId) }).then(function(a) {\n"
            + "          log(a.id == c.id);\n"
            + "          log(a.response);\n"
            + "          log(a.authenticatorAttachment);\n"
            + "          log(a.response.userHandle);\n"
            + "          log(a.response.signature.byteLength > 0);\n"
            + "          var clientData = JSON.parse(new TextDecoder().decode(a.response.clientDataJSON));\n"
            + "          log(clientData.type);\n"
            + "          log(clientData.challenge);\n"
            + "          log(clientData.origin == location.origin);\n"
            + "          log(clientData.crossOrigin);\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * The flags are user present (1); the signature counter is incremented for each assertion.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "1"})
    public void getSignCount() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var count;\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(c.rawId) }).then(function(a) {\n"
            + "          var data = new Uint8Array(a.response.authenticatorData);\n"
            + "          log(data[32]);\n"
            + "          count = new DataView(data.buffer).getUint32(33);\n"
            + "          return navigator.credentials.get({ publicKey: requestOptions(c.rawId) });\n"
            + "        }).then(function(a) {\n"
            + "          var data = new Uint8Array(a.response.authenticatorData);\n"
            + "          log(new DataView(data.buffer).getUint32(33) - count);\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * The signature is verified with WebCrypto (which expects the raw format, not DER).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void getSignature() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(c.rawId) }).then(function(a) {\n"
            + "          var algorithm = { name: 'ECDSA', namedCurve: 'P-256' };\n"
            + "          var spki = c.response.getPublicKey();\n"
            + "          return crypto.subtle.importKey('spki', spki, algorithm, true, ['verify'])\n"
            + "            .then(function(key) {\n"
            + "              return crypto.subtle.digest('SHA-256', a.response.clientDataJSON).then(function(hash) {\n"
            + "                var authData = new Uint8Array(a.response.authenticatorData);\n"
            + "                var signed = new Uint8Array(authData.length + 32);\n"
            + "                signed.set(authData);\n"
            + "                signed.set(new Uint8Array(hash), authData.length);\n"
            + "                return crypto.subtle.verify({ name: 'ECDSA', hash: 'SHA-256' }, key,\n"
            + "                    derToRaw(new Uint8Array(a.response.signature)), signed);\n"
            + "              });\n"
            + "            });\n"
            + "        });\n"
            + "      }).then(function(valid) { log(valid); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "BQYHCA"})
    public void getDiscoverable() throws Exception {
        // Chrome needs user verification for a discoverable credential
        addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                .setHasResidentKey(true)
                .setHasUserVerification(true)
                .setIsUserVerified(true));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { residentKey: 'required' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions() }).then(function(a) {\n"
            + "          log(a.id == c.id);\n"
            + "          log(b64(a.response.userHandle));\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError/DOMException")
    public void getOtherRpId() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var options = requestOptions(c.rawId);\n"
            + "        options.rpId = 'example.com';\n"
            + "        return navigator.credentials.get({ publicKey: options });\n"
            + "      }).then(function(a) { log('got'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"authenticatorAttachment,clientExtensionResults,id,rawId,response,type",
             "attestationObject,authenticatorData,clientDataJSON,publicKey,publicKeyAlgorithm,transports",
             "true", "true", "-7", "usb", "public-key"})
    public void toJSONRegistration() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var json = c.toJSON();\n"
            + "        log(Object.keys(json));\n"
            + "        log(Object.keys(json.response));\n"
            + "        log(json.id == c.id && json.rawId == c.id);\n"
            + "        log(json.response.clientDataJSON == b64(c.response.clientDataJSON));\n"
            + "        log(json.response.publicKeyAlgorithm);\n"
            + "        log(json.response.transports);\n"
            + "        log(JSON.parse(JSON.stringify(c)).type);\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"authenticatorAttachment,clientExtensionResults,id,rawId,response,type",
             "authenticatorData,clientDataJSON,signature", "true"})
    public void toJSONAuthentication() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(c.rawId) }).then(function(a) {\n"
            + "          var json = a.toJSON();\n"
            + "          log(Object.keys(json));\n"
            + "          log(Object.keys(json.response));\n"
            + "          log(json.response.signature == b64(a.response.signature));\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void jsonRoundTrip() throws Exception {
        addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var json = { challenge: 'AQIDBA', rp: { name: 'HtmlUnit' },\n"
            + "        user: { id: 'BQYHCA', name: 'joe', displayName: 'Joe' },\n"
            + "        pubKeyCredParams: [{ type: 'public-key', alg: -7 }] };\n"
            + "    var options = PublicKeyCredential.parseCreationOptionsFromJSON(json);\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) {\n"
            + "        var request = PublicKeyCredential.parseRequestOptionsFromJSON(\n"
            + "            { challenge: 'CQgHBg', allowCredentials: [{ type: 'public-key', id: c.toJSON().id }] });\n"
            + "        return navigator.credentials.get({ publicKey: request });\n"
            + "      }).then(function(a) { log(a instanceof PublicKeyCredential); }).catch(logEx);\n";
        test(js);
    }

    /**
     * Adds a virtual authenticator to the driver; removed after the test.
     * @param options the options
     */
    private void addVirtualAuthenticator(final VirtualAuthenticatorOptions options) {
        final WebDriver driver = getWebDriver();
        Assumptions.assumeFalse(getBrowserVersion().isFirefox() && !(driver instanceof HtmlUnitDriver),
                "The Firefox driver does not support virtual authenticators");

        if (driver instanceof HasVirtualAuthenticator hasVirtualAuthenticator) {
            final VirtualAuthenticator authenticator = hasVirtualAuthenticator.addVirtualAuthenticator(options);
            cleanup_.add(() -> hasVirtualAuthenticator.removeVirtualAuthenticator(authenticator));
            return;
        }

        // HtmlUnitDriver versions without HasVirtualAuthenticator
        final org.htmlunit.WebClient webClient = ((HtmlUnitDriver) driver).getWebClient();
        final org.htmlunit.webauthn.VirtualAuthenticator authenticator =
                webClient.addVirtualAuthenticator(toHtmlUnit(options));
        cleanup_.add(() -> webClient.removeVirtualAuthenticator(authenticator));
    }

    private static org.htmlunit.webauthn.VirtualAuthenticatorOptions toHtmlUnit(
            final VirtualAuthenticatorOptions options) {
        final Map<String, Object> map = options.toMap();
        final org.htmlunit.webauthn.VirtualAuthenticatorOptions result =
                new org.htmlunit.webauthn.VirtualAuthenticatorOptions();
        for (final org.htmlunit.webauthn.VirtualAuthenticatorOptions.Protocol protocol
                : org.htmlunit.webauthn.VirtualAuthenticatorOptions.Protocol.values()) {
            if (protocol.getId().equals(map.get("protocol"))) {
                result.setProtocol(protocol);
            }
        }
        for (final org.htmlunit.webauthn.VirtualAuthenticatorOptions.Transport transport
                : org.htmlunit.webauthn.VirtualAuthenticatorOptions.Transport.values()) {
            if (transport.getId().equals(map.get("transport"))) {
                result.setTransport(transport);
            }
        }
        return result
                .setHasResidentKey(Boolean.TRUE.equals(map.get("hasResidentKey")))
                .setHasUserVerification(Boolean.TRUE.equals(map.get("hasUserVerification")))
                .setIsUserConsenting(Boolean.TRUE.equals(map.get("isUserConsenting")))
                .setIsUserVerified(Boolean.TRUE.equals(map.get("isUserVerified")));
    }

    /**
     * Removes the virtual authenticators added by the test.
     */
    @AfterEach
    public void removeVirtualAuthenticators() {
        for (final Runnable runnable : cleanup_) {
            runnable.run();
        }
        cleanup_.clear();
    }

    private void test(final String js) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TEXTAREA_FUNCTION
            + HELPERS
            + "  function test() {\n"
            + "    try {\n"
            + js
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + LOG_TEXTAREA
            + "</body></html>";

        loadPageVerifyTextArea2(html);
    }
}