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
package org.htmlunit.webauthn;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link VirtualAuthenticator} and {@link Credential} (without a browser).
 *
 * @author Ronald Brill
 */
public class VirtualAuthenticatorTest {

    private static final String RP_ID = "example.com";
    private static final byte[] USER_HANDLE = {1, 2, 3, 4};

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void makeCredentialEs256() throws Exception {
        makeCredentialAndAssert(-7, "EC", "SHA256withECDSA");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void makeCredentialEdDsa() throws Exception {
        makeCredentialAndAssert(-8, "Ed25519", "Ed25519");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void makeCredentialRs256() throws Exception {
        makeCredentialAndAssert(-257, "RSA", "SHA256withRSA");
    }

    private static void makeCredentialAndAssert(final long algorithm, final String keyAlgorithm,
            final String signatureAlgorithm) throws Exception {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(new VirtualAuthenticatorOptions());
        final byte[] clientDataHash = VirtualAuthenticator.sha256("create".getBytes(StandardCharsets.UTF_8));

        final VirtualAuthenticator.Attestation attestation = authenticator.makeCredential(clientDataHash, RP_ID,
                USER_HANDLE, algorithm, false, "preferred", List.of());
        assertEquals(algorithm, attestation.algorithm());
        assertEquals(List.of("usb"), attestation.transports());

        // rpIdHash | flags | signCount | aaguid | length | credential id | public key
        final byte[] authenticatorData = attestation.authenticatorData();
        assertArrayEquals(VirtualAuthenticator.sha256(RP_ID.getBytes(StandardCharsets.UTF_8)),
                Arrays.copyOfRange(authenticatorData, 0, 32));
        assertEquals(0x41, authenticatorData[32]);
        assertArrayEquals(new byte[] {0, 0, 0, 1}, Arrays.copyOfRange(authenticatorData, 33, 37));
        assertArrayEquals(new byte[16], Arrays.copyOfRange(authenticatorData, 37, 53));
        assertEquals(attestation.credentialId().length,
                (authenticatorData[53] & 0xFF) << 8 | authenticatorData[54] & 0xFF);
        assertArrayEquals(attestation.credentialId(),
                Arrays.copyOfRange(authenticatorData, 55, 55 + attestation.credentialId().length));

        // {"fmt": "none", "attStmt": {}, "authData": ...}
        final byte[] attestationObject = attestation.attestationObject();
        assertEquals("a363666d74646e6f6e656761747453746d74a0686175746844617461",
                hex(Arrays.copyOfRange(attestationObject, 0, 28)));

        final List<Credential> credentials = authenticator.getCredentials();
        assertEquals(1, credentials.size());
        assertFalse(credentials.get(0).isResidentCredential());
        assertEquals(RP_ID, credentials.get(0).getRpId());
        assertNull(credentials.get(0).getUserHandle());

        // the assertion verifies with the public key of the attestation
        final byte[] assertionHash = VirtualAuthenticator.sha256("get".getBytes(StandardCharsets.UTF_8));
        final VirtualAuthenticator.Assertion assertion = authenticator.getAssertion(assertionHash, RP_ID,
                attestation.credentialId(), "preferred");
        assertEquals(0x01, assertion.authenticatorData()[32]);
        assertArrayEquals(new byte[] {0, 0, 0, 2}, Arrays.copyOfRange(assertion.authenticatorData(), 33, 37));
        assertNull(assertion.userHandle());

        final PublicKey publicKey = KeyFactory.getInstance(keyAlgorithm)
                .generatePublic(new X509EncodedKeySpec(attestation.publicKey()));
        final Signature signature = Signature.getInstance(signatureAlgorithm);
        signature.initVerify(publicKey);
        signature.update(assertion.authenticatorData());
        signature.update(assertionHash);
        assertTrue(signature.verify(assertion.signature()));

        assertEquals(2, authenticator.getCredentials().get(0).getSignCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void residentCredential() throws Exception {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(
                new VirtualAuthenticatorOptions().setHasResidentKey(true));
        authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, true, "preferred", List.of());

        final List<Credential> found = authenticator.findCredentials(RP_ID, List.of());
        assertEquals(1, found.size());
        assertTrue(found.get(0).isResidentCredential());

        final VirtualAuthenticator.Assertion assertion =
                authenticator.getAssertion(new byte[32], RP_ID, found.get(0).getId(), "preferred");
        assertArrayEquals(USER_HANDLE, assertion.userHandle());

        assertTrue(authenticator.findCredentials("other.com", List.of()).isEmpty());
    }

    /**
     * Non resident credentials are only found with an allow list.
     * @throws Exception if the test fails
     */
    @Test
    public void findCredentials() throws Exception {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(new VirtualAuthenticatorOptions());
        final VirtualAuthenticator.Attestation attestation =
                authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "preferred", List.of());

        assertTrue(authenticator.findCredentials(RP_ID, List.of()).isEmpty());
        assertEquals(1, authenticator.findCredentials(RP_ID, List.of(attestation.credentialId())).size());
        assertTrue(authenticator.findCredentials(RP_ID, List.of(new byte[] {1})).isEmpty());
        assertTrue(authenticator.findCredentials("other.com", List.of(attestation.credentialId())).isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void excludeCredentials() throws Exception {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(new VirtualAuthenticatorOptions());
        final VirtualAuthenticator.Attestation attestation =
                authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "preferred", List.of());

        final AuthenticatorException e = assertThrows(AuthenticatorException.class,
                () -> authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "preferred",
                        List.of(attestation.credentialId())));
        assertEquals(AuthenticatorException.Reason.INVALID_STATE, e.getReason());

        // other relying party
        authenticator.makeCredential(new byte[32], "other.com", USER_HANDLE, -7, false, "preferred",
                List.of(attestation.credentialId()));
        assertEquals(2, authenticator.getCredentials().size());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void userNotConsenting() throws Exception {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(
                new VirtualAuthenticatorOptions().setIsUserConsenting(false));
        final AuthenticatorException e = assertThrows(AuthenticatorException.class,
                () -> authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "preferred",
                        List.of()));
        assertEquals(AuthenticatorException.Reason.NOT_ALLOWED, e.getReason());
        assertTrue(authenticator.getCredentials().isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void userVerification() throws Exception {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(
                new VirtualAuthenticatorOptions().setHasUserVerification(true));

        // user verification fails
        AuthenticatorException e = assertThrows(AuthenticatorException.class,
                () -> authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "required",
                        List.of()));
        assertEquals(AuthenticatorException.Reason.NOT_ALLOWED, e.getReason());
        e = assertThrows(AuthenticatorException.class,
                () -> authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "preferred",
                        List.of()));
        assertEquals(AuthenticatorException.Reason.NOT_ALLOWED, e.getReason());

        // discouraged: no user verification
        VirtualAuthenticator.Attestation attestation = authenticator.makeCredential(new byte[32], RP_ID,
                USER_HANDLE, -7, false, "discouraged", List.of());
        assertEquals(0x41, attestation.authenticatorData()[32]);

        authenticator.setUserVerified(true);
        assertTrue(authenticator.getOptions().isUserVerified());
        attestation = authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "required",
                List.of());
        assertEquals(0x45, attestation.authenticatorData()[32]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void userVerificationNotSupported() throws Exception {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(
                new VirtualAuthenticatorOptions().setIsUserVerified(true));
        assertFalse(authenticator.supportsUserVerification());

        final AuthenticatorException e = assertThrows(AuthenticatorException.class,
                () -> authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "required",
                        List.of()));
        assertEquals(AuthenticatorException.Reason.NOT_ALLOWED, e.getReason());

        final VirtualAuthenticator.Attestation attestation = authenticator.makeCredential(new byte[32], RP_ID,
                USER_HANDLE, -7, false, "preferred", List.of());
        assertEquals(0x41, attestation.authenticatorData()[32]);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void selectAlgorithm() throws Exception {
        final VirtualAuthenticator ctap2 = new VirtualAuthenticator(new VirtualAuthenticatorOptions());
        assertEquals(Long.valueOf(-257), ctap2.selectAlgorithm(List.of(-999L, -257L, -7L)));
        assertEquals(Long.valueOf(-8), ctap2.selectAlgorithm(List.of(-8L)));
        assertNull(ctap2.selectAlgorithm(List.of(-999L)));
        assertNull(ctap2.selectAlgorithm(List.of()));

        final VirtualAuthenticator u2f = new VirtualAuthenticator(
                new VirtualAuthenticatorOptions().setProtocol(VirtualAuthenticatorOptions.Protocol.U2F)
                    .setHasResidentKey(true).setHasUserVerification(true));
        assertEquals(Long.valueOf(-7), u2f.selectAlgorithm(List.of(-257L, -8L, -7L)));
        assertNull(u2f.selectAlgorithm(List.of(-257L)));
        assertFalse(u2f.supportsResidentKeys());
        assertFalse(u2f.supportsUserVerification());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void platformAuthenticator() throws Exception {
        assertFalse(new VirtualAuthenticator(new VirtualAuthenticatorOptions()).isPlatformAuthenticator());
        assertTrue(new VirtualAuthenticator(new VirtualAuthenticatorOptions()
                .setTransport(VirtualAuthenticatorOptions.Transport.INTERNAL)).isPlatformAuthenticator());
    }

    /**
     * An imported credential is used for assertions; the signature counter continues.
     * @throws Exception if the test fails
     */
    @Test
    public void addCredential() throws Exception {
        final KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        final KeyPair keyPair = generator.generateKeyPair();

        final byte[] id = {7, 7, 7};
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(new VirtualAuthenticatorOptions());
        authenticator.addCredential(Credential.createNonResidentCredential(id, RP_ID,
                new PKCS8EncodedKeySpec(keyPair.getPrivate().getEncoded()), 41));

        final VirtualAuthenticator.Assertion assertion =
                authenticator.getAssertion(new byte[32], RP_ID, id, "preferred");
        assertArrayEquals(new byte[] {0, 0, 0, 42}, Arrays.copyOfRange(assertion.authenticatorData(), 33, 37));

        final Signature signature = Signature.getInstance("SHA256withECDSA");
        signature.initVerify(keyPair.getPublic());
        signature.update(assertion.authenticatorData());
        signature.update(new byte[32]);
        assertTrue(signature.verify(assertion.signature()));

        // same id replaces the credential
        authenticator.addCredential(Credential.createNonResidentCredential(id, RP_ID,
                new PKCS8EncodedKeySpec(keyPair.getPrivate().getEncoded()), 0));
        assertEquals(1, authenticator.getCredentials().size());
        assertEquals(0, authenticator.getCredentials().get(0).getSignCount());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void addCredentialUnsupportedKey() throws Exception {
        final KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp384r1"));
        final PKCS8EncodedKeySpec key = new PKCS8EncodedKeySpec(generator.generateKeyPair().getPrivate().getEncoded());

        final VirtualAuthenticator authenticator = new VirtualAuthenticator(new VirtualAuthenticatorOptions());
        assertThrows(IllegalArgumentException.class,
                () -> authenticator.addCredential(Credential.createNonResidentCredential(new byte[] {1}, RP_ID,
                        key, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> authenticator.addCredential(Credential.createNonResidentCredential(new byte[] {1}, RP_ID,
                        new PKCS8EncodedKeySpec(new byte[] {1, 2, 3}), 0)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void addResidentCredentialNotSupported() throws Exception {
        final KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        final PKCS8EncodedKeySpec key = new PKCS8EncodedKeySpec(generator.generateKeyPair().getPrivate().getEncoded());

        final VirtualAuthenticator authenticator = new VirtualAuthenticator(new VirtualAuthenticatorOptions());
        assertThrows(IllegalArgumentException.class,
                () -> authenticator.addCredential(Credential.createResidentCredential(new byte[] {1}, RP_ID,
                        key, USER_HANDLE, 0)));
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void removeCredential() throws Exception {
        final VirtualAuthenticator authenticator = new VirtualAuthenticator(new VirtualAuthenticatorOptions());
        final byte[] id1 = authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "preferred",
                List.of()).credentialId();
        final byte[] id2 = authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "preferred",
                List.of()).credentialId();
        authenticator.makeCredential(new byte[32], RP_ID, USER_HANDLE, -7, false, "preferred", List.of());
        assertEquals(3, authenticator.getCredentials().size());

        authenticator.removeCredential(id1);
        assertEquals(2, authenticator.getCredentials().size());

        authenticator.removeCredential(Credential.createNonResidentCredential(id2, RP_ID,
                authenticator.getCredentials().get(0).getPrivateKey(), 0).getIdAsBase64Url());
        assertEquals(1, authenticator.getCredentials().size());

        authenticator.removeAllCredentials();
        assertTrue(authenticator.getCredentials().isEmpty());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void credentialMap() throws Exception {
        final KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        final PKCS8EncodedKeySpec key = new PKCS8EncodedKeySpec(generator.generateKeyPair().getPrivate().getEncoded());

        final Credential credential = Credential.createResidentCredential(new byte[] {1, 2}, RP_ID, key,
                USER_HANDLE, 3);
        final Credential copy = Credential.fromMap(credential.toMap());
        assertArrayEquals(credential.getId(), copy.getId());
        assertTrue(copy.isResidentCredential());
        assertEquals(RP_ID, copy.getRpId());
        assertArrayEquals(key.getEncoded(), copy.getPrivateKey().getEncoded());
        assertArrayEquals(USER_HANDLE, copy.getUserHandle());
        assertEquals(3, copy.getSignCount());
        assertEquals("AQI", copy.getIdAsBase64Url());
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void optionsMap() throws Exception {
        final VirtualAuthenticatorOptions options = new VirtualAuthenticatorOptions()
                .setProtocol(VirtualAuthenticatorOptions.Protocol.U2F)
                .setTransport(VirtualAuthenticatorOptions.Transport.NFC)
                .setHasResidentKey(true);
        assertEquals("ctap1/u2f", options.toMap().get("protocol"));
        assertEquals("nfc", options.toMap().get("transport"));
        assertEquals(Boolean.TRUE, options.toMap().get("hasResidentKey"));
        assertEquals(Boolean.FALSE, options.toMap().get("hasUserVerification"));
        assertEquals(Boolean.TRUE, options.toMap().get("isUserConsenting"));
        assertEquals(Boolean.FALSE, options.toMap().get("isUserVerified"));
    }

    private static String hex(final byte[] bytes) {
        final StringBuilder hex = new StringBuilder();
        for (final byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
