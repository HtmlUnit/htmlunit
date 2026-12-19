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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.time.Duration;
import java.util.List;

import org.htmlunit.SimpleWebTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.webauthn.Credential;
import org.htmlunit.webauthn.VirtualAuthenticator;
import org.htmlunit.webauthn.VirtualAuthenticatorOptions;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Web Authentication API with the {@link VirtualAuthenticator} of HtmlUnit.
 * These tests run only with HtmlUnit; the real browsers need the virtual authenticator of the WebDriver.
 *
 * @author Ronald Brill
 */
public class WebAuthnVirtualAuthenticatorTest extends SimpleWebTestCase {

    private static final String HELPERS =
        "  function logEx(e) { alert(e.name); }\n"
        + "  function b64(buffer) {\n"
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

    /**
     * Without an authenticator the request is rejected like in a browser after the timeout.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void createWithoutAuthenticator() throws Exception {
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"public-key", "true", "true", "[object AuthenticatorAttestationResponse]",
             "cross-platform", "usb", "-7", "16", "{}", "webauthn.create", "AQIDBA", "true", "false"})
    public void create() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        alert(c.type);\n"
            + "        alert(c instanceof PublicKeyCredential);\n"
            + "        alert(c.id == b64(c.rawId));\n"
            + "        alert(c.response);\n"
            + "        alert(c.authenticatorAttachment);\n"
            + "        alert(c.response.getTransports());\n"
            + "        alert(c.response.getPublicKeyAlgorithm());\n"
            + "        alert(c.rawId.byteLength);\n"
            + "        alert(JSON.stringify(c.getClientExtensionResults()));\n"
            + "        var clientData = JSON.parse(new TextDecoder().decode(c.response.clientDataJSON));\n"
            + "        alert(clientData.type);\n"
            + "        alert(clientData.challenge);\n"
            + "        alert(clientData.origin == location.origin);\n"
            + "        alert(clientData.crossOrigin);\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true"})
    public void createSameObjects() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        alert(c.rawId === c.rawId);\n"
            + "        alert(c.response === c.response);\n"
            + "        alert(c.response.attestationObject === c.response.attestationObject);\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * The flags are user present (1) and attested credential data (64);
     * the signature counter starts with 1 like in Chrome.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "65", "1", "true"})
    public void createAuthenticatorData() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var data = new Uint8Array(c.response.getAuthenticatorData());\n"
            + "        var host = new TextEncoder().encode(location.hostname);\n"
            + "        crypto.subtle.digest('SHA-256', host).then(function(hash) {\n"
            + "          alert(b64(hash) == b64(data.slice(0, 32)));\n"
            + "          alert(data[32]);\n"
            + "          alert(data[33] + data[34] + data[35] + data[36]);\n"
            + "          var idLength = data[53] * 256 + data[54];\n"
            + "          alert(b64(data.slice(55, 55 + idLength)) == c.id);\n"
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
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var spki = c.response.getPublicKey();\n"
            + "        alert(spki.byteLength);\n"
            + "        var algorithm = { name: 'ECDSA', namedCurve: 'P-256' };\n"
            + "        crypto.subtle.importKey('spki', spki, algorithm, true, ['verify'])\n"
            + "          .then(function(key) { alert(key.type == 'public'); }).catch(logEx);\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"platform", "internal"})
    public void createPlatformAuthenticator() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setTransport(VirtualAuthenticatorOptions.Transport.INTERNAL));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { authenticatorAttachment: 'platform' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) {\n"
            + "        alert(c.authenticatorAttachment);\n"
            + "        alert(c.response.getTransports());\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void createPlatformAttachmentNoPlatformAuthenticator() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { authenticatorAttachment: 'platform' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("platform")
    public void createSecondAuthenticatorUsed() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setTransport(VirtualAuthenticatorOptions.Transport.INTERNAL));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { authenticatorAttachment: 'platform' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert(c.authenticatorAttachment); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-257")
    public void createRs256() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.pubKeyCredParams = [{ type: 'public-key', alg: -999 }, { type: 'public-key', alg: -257 },\n"
            + "                                { type: 'public-key', alg: -7 }];\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert(c.response.getPublicKeyAlgorithm()); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-8")
    public void createEdDsa() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.pubKeyCredParams = [{ type: 'public-key', alg: -8 }];\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert(c.response.getPublicKeyAlgorithm()); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("-7")
    public void createEmptyPubKeyCredParams() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.pubKeyCredParams = [];\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert(c.response.getPublicKeyAlgorithm()); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError")
    public void createUnsupportedAlgorithm() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.pubKeyCredParams = [{ type: 'public-key', alg: -999 }];\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void createU2fRs256() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setProtocol(VirtualAuthenticatorOptions.Protocol.U2F));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.pubKeyCredParams = [{ type: 'public-key', alg: -257 }];\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("InvalidStateError")
    public void createExcludeCredentials() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var options = creationOptions();\n"
            + "        options.excludeCredentials = [{ type: 'public-key', id: c.rawId }];\n"
            + "        return navigator.credentials.create({ publicKey: options });\n"
            + "      })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("created")
    public void createExcludeCredentialsUnknown() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.excludeCredentials = [{ type: 'public-key', id: new Uint8Array([1, 2, 3]) }];\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void createUserNotConsenting() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setIsUserConsenting(false));
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * The authenticator does not support resident credentials.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void createResidentKeyRequired() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { residentKey: 'required' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void createRequireResidentKey() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { requireResidentKey: true };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void createUserVerificationRequired() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { userVerification: 'required' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * The flags contain user present (1) and user verified (4).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("5")
    public void createUserVerified() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setHasUserVerification(true)
                    .setIsUserVerified(true));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { userVerification: 'required' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) {\n"
            + "        alert(new Uint8Array(c.response.getAuthenticatorData())[32] & 5);\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void createUserVerificationFailed() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setHasUserVerification(true));
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createMissingChallenge() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    delete options.challenge;\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createMissingRp() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    delete options.rp;\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createMissingUserName() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    delete options.user.name;\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createMissingPubKeyCredParams() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    delete options.pubKeyCredParams;\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createChallengeNotBuffer() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.challenge = 'abc';\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createUserIdTooLong() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.user.id = new Uint8Array(65);\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createUserIdEmpty() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.user.id = new Uint8Array(0);\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void createPublicKeyNotObject() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: 7 })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("created")
    public void createRpId() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.rp.id = 'localhost';\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void createRpIdOtherDomain() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = creationOptions();\n"
            + "    options.rp.id = 'example.com';\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("created")
    public void createUserHandleStored() throws Exception {
        final VirtualAuthenticator authenticator = getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions().setHasResidentKey(true));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { residentKey: 'required' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);

        final List<Credential> credentials = authenticator.getCredentials();
        assertEquals(1, credentials.size());
        assertTrue(credentials.get(0).isResidentCredential());
        assertEquals("localhost", credentials.get(0).getRpId());
        assertArrayEquals(new byte[] {5, 6, 7, 8}, credentials.get(0).getUserHandle());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void getWithoutAuthenticator() throws Exception {
        final String js =
            "    navigator.credentials.get({ publicKey: requestOptions() })\n"
            + "      .then(function(c) { alert('got'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "[object AuthenticatorAssertionResponse]", "cross-platform", "null", "true",
             "webauthn.get", "CQgHBg", "true", "false"})
    public void get() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(c.rawId) }).then(function(a) {\n"
            + "          alert(a.id == c.id);\n"
            + "          alert(a.response);\n"
            + "          alert(a.authenticatorAttachment);\n"
            + "          alert(a.response.userHandle);\n"
            + "          alert(a.response.signature.byteLength > 0);\n"
            + "          var clientData = JSON.parse(new TextDecoder().decode(a.response.clientDataJSON));\n"
            + "          alert(clientData.type);\n"
            + "          alert(clientData.challenge);\n"
            + "          alert(clientData.origin == location.origin);\n"
            + "          alert(clientData.crossOrigin);\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * The signature counter is incremented for each assertion.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1", "2", "3"})
    public void getAuthenticatorData() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(c.rawId) }).then(function(a) {\n"
            + "          var data = new Uint8Array(a.response.authenticatorData);\n"
            + "          alert(data[32]);\n"
            + "          alert(data[36]);\n"
            + "          return navigator.credentials.get({ publicKey: requestOptions(c.rawId) });\n"
            + "        }).then(function(a) {\n"
            + "          alert(new Uint8Array(a.response.authenticatorData)[36]);\n"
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
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(c.rawId) }).then(function(a) {\n"
            + "          return crypto.subtle.importKey('spki', c.response.getPublicKey(),\n"
            + "              { name: 'ECDSA', namedCurve: 'P-256' }, true, ['verify'])\n"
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
            + "      }).then(function(valid) { alert(valid); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "BQYHCA"})
    public void getDiscoverable() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setHasResidentKey(true));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { residentKey: 'required' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions() }).then(function(a) {\n"
            + "          alert(a.id == c.id);\n"
            + "          alert(b64(a.response.userHandle));\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("BQYHCA")
    public void getResidentKeyPreferred() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setHasResidentKey(true));
        final String js =
            "    var options = creationOptions();\n"
            + "    options.authenticatorSelection = { residentKey: 'preferred' };\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions() }).then(function(a) {\n"
            + "          alert(b64(a.response.userHandle));\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void getNonDiscoverableWithoutAllowCredentials() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setHasResidentKey(true));
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions() });\n"
            + "      }).then(function(a) { alert('got'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void getUnknownCredential() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(new Uint8Array([1, 2, 3])) });\n"
            + "      }).then(function(a) { alert('got'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("SecurityError")
    public void getOtherRpId() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var options = requestOptions(c.rawId);\n"
            + "        options.rpId = 'example.com';\n"
            + "        return navigator.credentials.get({ publicKey: options });\n"
            + "      }).then(function(a) { alert('got'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void getMissingChallenge() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.get({ publicKey: {} })\n"
            + "      .then(function(a) { alert('got'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotAllowedError")
    public void getUserVerificationRequired() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var options = requestOptions(c.rawId);\n"
            + "        options.userVerification = 'required';\n"
            + "        return navigator.credentials.get({ publicKey: options });\n"
            + "      }).then(function(a) { alert('got'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError")
    public void getConditionalMediation() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setHasResidentKey(true));
        final String js =
            "    navigator.credentials.get({ publicKey: requestOptions(), mediation: 'conditional' })\n"
            + "      .then(function(a) { alert('got'); }).catch(logEx);\n";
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
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        var json = c.toJSON();\n"
            + "        alert(Object.keys(json));\n"
            + "        alert(Object.keys(json.response));\n"
            + "        alert(json.id == c.id && json.rawId == c.id);\n"
            + "        alert(json.response.clientDataJSON == b64(c.response.clientDataJSON));\n"
            + "        alert(json.response.publicKeyAlgorithm);\n"
            + "        alert(json.response.transports);\n"
            + "        alert(JSON.parse(JSON.stringify(c)).type);\n"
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
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    navigator.credentials.create({ publicKey: creationOptions() })\n"
            + "      .then(function(c) {\n"
            + "        return navigator.credentials.get({ publicKey: requestOptions(c.rawId) }).then(function(a) {\n"
            + "          var json = a.toJSON();\n"
            + "          alert(Object.keys(json));\n"
            + "          alert(Object.keys(json.response));\n"
            + "          alert(json.response.signature == b64(a.response.signature));\n"
            + "        });\n"
            + "      }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object ArrayBuffer]", "3", "[object ArrayBuffer]", "4", "[object ArrayBuffer]",
             "HtmlUnit", "-7", "created"})
    public void parseCreationOptionsFromJSON() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
        final String js =
            "    var options = PublicKeyCredential.parseCreationOptionsFromJSON({\n"
            + "        challenge: 'AQID', rp: { name: 'HtmlUnit' },\n"
            + "        user: { id: 'BQYHCA', name: 'joe', displayName: 'Joe' },\n"
            + "        pubKeyCredParams: [{ type: 'public-key', alg: -7 }],\n"
            + "        excludeCredentials: [{ type: 'public-key', id: 'AQ' }] });\n"
            + "    alert(options.challenge);\n"
            + "    alert(options.challenge.byteLength);\n"
            + "    alert(options.user.id);\n"
            + "    alert(options.user.id.byteLength);\n"
            + "    alert(options.excludeCredentials[0].id);\n"
            + "    alert(options.rp.name);\n"
            + "    alert(options.pubKeyCredParams[0].alg);\n"
            + "    navigator.credentials.create({ publicKey: options })\n"
            + "      .then(function(c) { alert('created'); }).catch(logEx);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void parseCreationOptionsFromJSONMissingChallenge() throws Exception {
        final String js =
            "    PublicKeyCredential.parseCreationOptionsFromJSON({ rp: { name: 'HtmlUnit' },\n"
            + "        user: { id: 'BQYHCA', name: 'joe', displayName: 'Joe' }, pubKeyCredParams: [] });\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("EncodingError")
    public void parseCreationOptionsFromJSONInvalidBase64() throws Exception {
        final String js =
            "    PublicKeyCredential.parseCreationOptionsFromJSON({ challenge: '+/+/', rp: { name: 'HtmlUnit' },\n"
            + "        user: { id: 'BQYHCA', name: 'joe', displayName: 'Joe' }, pubKeyCredParams: [] });\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void parseCreationOptionsFromJSONNoObject() throws Exception {
        final String js =
            "    PublicKeyCredential.parseCreationOptionsFromJSON('test');\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object ArrayBuffer]", "3", "[object ArrayBuffer]", "localhost"})
    public void parseRequestOptionsFromJSON() throws Exception {
        final String js =
            "    var options = PublicKeyCredential.parseRequestOptionsFromJSON({\n"
            + "        challenge: 'AQID', rpId: 'localhost', allowCredentials: [{ type: 'public-key', id: 'AQ' }] });\n"
            + "    alert(options.challenge);\n"
            + "    alert(options.challenge.byteLength);\n"
            + "    alert(options.allowCredentials[0].id);\n"
            + "    alert(options.rpId);\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void parseRequestOptionsFromJSONMissingChallenge() throws Exception {
        final String js =
            "    PublicKeyCredential.parseRequestOptionsFromJSON({});\n";
        test(js);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void jsonRoundTrip() throws Exception {
        getWebClientWithMockWebConnection()
                .addVirtualAuthenticator(new VirtualAuthenticatorOptions());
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
            + "      }).then(function(a) { alert(a instanceof PublicKeyCredential); }).catch(logEx);\n";
        test(js);
    }

    private void test(final String js) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + HELPERS
            + "  function test() {\n"
            + "    try {\n"
            + js
            + "    } catch(e) { logEx(e); }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'></body></html>";

        loadPageWithAlerts(html, URL_FIRST, Duration.ofSeconds(2));
    }
}
