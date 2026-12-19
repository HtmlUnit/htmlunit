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

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.htmlunit.webauthn.VirtualAuthenticatorOptions.Protocol;
import org.htmlunit.webauthn.VirtualAuthenticatorOptions.Transport;

/**
 * A virtual WebAuthn authenticator (e.g. a security key or a platform authenticator).
 * Use {@link org.htmlunit.WebClient#addVirtualAuthenticator(VirtualAuthenticatorOptions)} to attach it
 * to a client; {@code navigator.credentials.create()} and {@code navigator.credentials.get()} use the
 * attached authenticators. The API follows the {@code VirtualAuthenticator} of Selenium WebDriver.
 * <p>All credentials use the attestation format {@code none}.</p>
 *
 * @author Ronald Brill
 * @see <a href="https://www.w3.org/TR/webauthn-3/#sctn-automation">Web Authentication - WebDriver Extension</a>
 */
@SuppressWarnings("PMD.AvoidSynchronizedAtMethodLevel") // the whole state is guarded by the instance
public final class VirtualAuthenticator implements Serializable {

    /** User present. */
    private static final int FLAG_UP = 0x01;
    /** User verified. */
    private static final int FLAG_UV = 0x04;
    /** Attested credential data included. */
    private static final int FLAG_AT = 0x40;

    private static final int CREDENTIAL_ID_LENGTH = 16;
    /** The attestation format none uses an all zero AAGUID. */
    private static final byte[] AAGUID = new byte[16];

    private static final SecureRandom RANDOM = new SecureRandom();

    private final String id_ = UUID.randomUUID().toString();
    private final VirtualAuthenticatorOptions options_;
    private final List<Credential> credentials_ = new ArrayList<>();
    private boolean userVerified_;

    /**
     * Creates a new authenticator.
     * @param options the options
     */
    public VirtualAuthenticator(final VirtualAuthenticatorOptions options) {
        options_ = options.copy();
        userVerified_ = options.isUserVerified();
    }

    /**
     * Returns the id of this authenticator.
     * @return the id
     */
    public String getId() {
        return id_;
    }

    /**
     * Returns the options of this authenticator.
     * @return a copy of the options
     */
    public synchronized VirtualAuthenticatorOptions getOptions() {
        return options_.copy().setIsUserVerified(userVerified_);
    }

    /**
     * Adds a credential; a credential with the same id is replaced.
     * @param credential the credential
     * @throws IllegalArgumentException if the private key is not supported
     */
    public synchronized void addCredential(final Credential credential) {
        // validate the key
        CredentialAlgorithm.ofPrivateKey(credential.getPrivateKey());
        if (credential.isResidentCredential() && !supportsResidentKeys()) {
            throw new IllegalArgumentException("The authenticator does not support resident credentials");
        }

        removeCredential(credential.getId());
        credentials_.add(credential);
    }

    /**
     * Returns the credentials of this authenticator.
     * @return a copy of the list of credentials
     */
    public synchronized List<Credential> getCredentials() {
        return new ArrayList<>(credentials_);
    }

    /**
     * Removes the credential with the given id.
     * @param credentialId the credential id
     */
    public synchronized void removeCredential(final byte[] credentialId) {
        credentials_.removeIf(c -> Arrays.equals(c.getId(), credentialId));
    }

    /**
     * Removes the credential with the given id.
     * @param credentialId the credential id as base64url
     */
    public void removeCredential(final String credentialId) {
        removeCredential(Base64.getUrlDecoder().decode(credentialId));
    }

    /**
     * Removes all credentials.
     */
    public synchronized void removeAllCredentials() {
        credentials_.clear();
    }

    /**
     * Sets whether the user verification succeeds.
     * @param verified the new value
     */
    public synchronized void setUserVerified(final boolean verified) {
        userVerified_ = verified;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Returns whether this is a platform authenticator (transport internal).
     * @return whether this is a platform authenticator
     */
    public boolean isPlatformAuthenticator() {
        return options_.getTransport() == Transport.INTERNAL;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Returns whether this authenticator supports resident (discoverable) credentials.
     * @return whether resident credentials are supported
     */
    public boolean supportsResidentKeys() {
        return options_.getProtocol() == Protocol.CTAP2 && options_.hasResidentKey();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Returns whether this authenticator supports user verification.
     * @return whether user verification is supported
     */
    public boolean supportsUserVerification() {
        return options_.getProtocol() == Protocol.CTAP2 && options_.hasUserVerification();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Returns the first of the given algorithms supported by this authenticator.
     * @param algorithms the COSE algorithm identifiers in the order of preference
     * @return the algorithm or {@code null} if none is supported
     */
    public Long selectAlgorithm(final List<Long> algorithms) {
        for (final Long algorithm : algorithms) {
            final CredentialAlgorithm credentialAlgorithm = CredentialAlgorithm.of(algorithm);
            if (credentialAlgorithm != null
                    && (options_.getProtocol() == Protocol.CTAP2 || credentialAlgorithm == CredentialAlgorithm.ES256)) {
                return algorithm;
            }
        }
        return null;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Returns whether the given COSE algorithm is supported by HtmlUnit at all.
     * @param algorithm the COSE algorithm identifier
     * @return whether the algorithm is supported
     */
    public static boolean isSupportedAlgorithm(final long algorithm) {
        return CredentialAlgorithm.of(algorithm) != null;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Returns the credentials usable for an assertion.
     * @param rpId the relying party id
     * @param allowCredentials the ids of the allowed credentials; if empty, the resident credentials are used
     * @return the credentials (the most recently added first)
     */
    public synchronized List<Credential> findCredentials(final String rpId, final List<byte[]> allowCredentials) {
        final List<Credential> result = new ArrayList<>();
        for (int i = credentials_.size() - 1; i >= 0; i--) {
            final Credential credential = credentials_.get(i);
            if (!rpId.equals(credential.getRpId())) {
                continue;
            }
            if (allowCredentials.isEmpty()) {
                if (credential.isResidentCredential()) {
                    result.add(credential);
                }
            }
            else if (contains(allowCredentials, credential.getId())) {
                result.add(credential);
            }
        }
        return result;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Creates a new credential (authenticatorMakeCredential).
     * @param clientDataHash the SHA-256 hash of the client data
     * @param rpId the relying party id
     * @param userHandle the user handle
     * @param algorithm the COSE algorithm identifier (see {@link #selectAlgorithm(List)})
     * @param residentKey whether a resident credential should be created
     * @param userVerification the user verification requirement ({@code required}, {@code preferred}
     *        or {@code discouraged})
     * @param excludeCredentials the ids of credentials that must not be present
     * @return the result
     * @throws AuthenticatorException if the operation failed
     */
    public synchronized Attestation makeCredential(final byte[] clientDataHash, final String rpId,
            final byte[] userHandle, final long algorithm, final boolean residentKey, final String userVerification,
            final List<byte[]> excludeCredentials) throws AuthenticatorException {
        checkUserPresence();

        for (final Credential credential : credentials_) {
            if (rpId.equals(credential.getRpId()) && contains(excludeCredentials, credential.getId())) {
                throw new AuthenticatorException(AuthenticatorException.Reason.INVALID_STATE,
                        "The user attempted to register an authenticator that contains one "
                        + "of the credentials already registered with the relying party.");
            }
        }

        final boolean userVerified = verifyUser(userVerification);

        final CredentialAlgorithm credentialAlgorithm = CredentialAlgorithm.of(algorithm);
        final KeyPair keyPair;
        try {
            keyPair = credentialAlgorithm.generateKeyPair();
        }
        catch (final GeneralSecurityException e) {
            throw new IllegalStateException("Key generation failed", e);
        }

        final byte[] credentialId = new byte[CREDENTIAL_ID_LENGTH];
        RANDOM.nextBytes(credentialId);

        // like the virtual authenticator of Chrome, the registration already counts as first use
        final PKCS8EncodedKeySpec privateKey = new PKCS8EncodedKeySpec(keyPair.getPrivate().getEncoded());
        final Credential credential = residentKey
                ? Credential.createResidentCredential(credentialId, rpId, privateKey, userHandle, 1)
                : Credential.createNonResidentCredential(credentialId, rpId, privateKey, 1);
        credentials_.add(credential);

        // attested credential data: aaguid | credential id length | credential id | public key
        final ByteArrayOutputStream attestedCredentialData = new ByteArrayOutputStream();
        attestedCredentialData.writeBytes(AAGUID);
        attestedCredentialData.write(credentialId.length >> 8 & 0xFF);
        attestedCredentialData.write(credentialId.length & 0xFF);
        attestedCredentialData.writeBytes(credentialId);
        attestedCredentialData.writeBytes(credentialAlgorithm.toCoseKey(keyPair.getPublic()));

        final int flags = FLAG_UP | (userVerified ? FLAG_UV : 0) | FLAG_AT;
        final byte[] authenticatorData = authenticatorData(rpId, flags, credential.getSignCount(),
                attestedCredentialData.toByteArray());

        final Map<String, Object> attestationObject = Map.of(
                "fmt", "none",
                "attStmt", Map.of(),
                "authData", authenticatorData);

        return new Attestation(credentialId, authenticatorData, CborEncoder.encode(attestationObject),
                keyPair.getPublic().getEncoded(), algorithm, List.of(options_.getTransport().getId()));
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Creates an assertion (authenticatorGetAssertion).
     * @param clientDataHash the SHA-256 hash of the client data
     * @param rpId the relying party id
     * @param credentialId the id of the credential to use (see {@link #findCredentials(String, List)})
     * @param userVerification the user verification requirement ({@code required}, {@code preferred}
     *        or {@code discouraged})
     * @return the result
     * @throws AuthenticatorException if the operation failed
     */
    public synchronized Assertion getAssertion(final byte[] clientDataHash, final String rpId,
            final byte[] credentialId, final String userVerification) throws AuthenticatorException {
        checkUserPresence();
        final boolean userVerified = verifyUser(userVerification);

        int index = -1;
        for (int i = 0; i < credentials_.size(); i++) {
            if (Arrays.equals(credentials_.get(i).getId(), credentialId)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            throw new AuthenticatorException(AuthenticatorException.Reason.NOT_ALLOWED, "Unknown credential.");
        }

        final Credential credential = credentials_.get(index).withSignCount(credentials_.get(index).getSignCount() + 1);
        credentials_.set(index, credential);

        final int flags = FLAG_UP | (userVerified ? FLAG_UV : 0);
        final byte[] authenticatorData = authenticatorData(rpId, flags, credential.getSignCount(), null);

        final Map.Entry<CredentialAlgorithm, PrivateKey> key =
                CredentialAlgorithm.ofPrivateKey(credential.getPrivateKey());
        final byte[] signature;
        try {
            final byte[] signedData = new byte[authenticatorData.length + clientDataHash.length];
            System.arraycopy(authenticatorData, 0, signedData, 0, authenticatorData.length);
            System.arraycopy(clientDataHash, 0, signedData, authenticatorData.length, clientDataHash.length);
            signature = key.getKey().sign(key.getValue(), signedData);
        }
        catch (final GeneralSecurityException e) {
            throw new IllegalStateException("Signing failed", e);
        }

        return new Assertion(credential.getId(), authenticatorData, signature,
                credential.isResidentCredential() ? credential.getUserHandle() : null);
    }

    private void checkUserPresence() throws AuthenticatorException {
        if (!options_.isUserConsenting()) {
            throw new AuthenticatorException(AuthenticatorException.Reason.NOT_ALLOWED,
                    "The user did not consent.");
        }
    }

    /**
     * Performs the user verification.
     * @param userVerification the user verification requirement
     * @return whether the user was verified
     * @throws AuthenticatorException if the verification is required but failed
     */
    private boolean verifyUser(final String userVerification) throws AuthenticatorException {
        if ("discouraged".equals(userVerification) || !supportsUserVerification()) {
            if ("required".equals(userVerification)) {
                throw new AuthenticatorException(AuthenticatorException.Reason.NOT_ALLOWED,
                        "The authenticator does not support user verification.");
            }
            return false;
        }

        // the authenticator performs the user verification if it is able to
        if (!userVerified_) {
            throw new AuthenticatorException(AuthenticatorException.Reason.NOT_ALLOWED,
                    "The user verification failed.");
        }
        return true;
    }

    private static byte[] authenticatorData(final String rpId, final int flags, final int signCount,
            final byte[] attestedCredentialData) {
        final ByteArrayOutputStream data = new ByteArrayOutputStream();
        data.writeBytes(sha256(rpId.getBytes(StandardCharsets.UTF_8)));
        data.write(flags);
        data.write(signCount >>> 24 & 0xFF);
        data.write(signCount >>> 16 & 0xFF);
        data.write(signCount >>> 8 & 0xFF);
        data.write(signCount & 0xFF);
        if (attestedCredentialData != null) {
            data.writeBytes(attestedCredentialData);
        }
        return data.toByteArray();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Calculates the SHA-256 hash.
     * @param data the data
     * @return the hash
     */
    public static byte[] sha256(final byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        }
        catch (final NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean contains(final List<byte[]> ids, final byte[] id) {
        for (final byte[] candidate : ids) {
            if (Arrays.equals(candidate, id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * The result of {@link VirtualAuthenticator#makeCredential}.
     *
     * @param credentialId the credential id
     * @param authenticatorData the authenticator data
     * @param attestationObject the CBOR encoded attestation object
     * @param publicKey the DER encoded SubjectPublicKeyInfo of the new credential
     * @param algorithm the COSE algorithm identifier
     * @param transports the transports of the authenticator
     */
    public record Attestation(byte[] credentialId, byte[] authenticatorData, byte[] attestationObject,
            byte[] publicKey, long algorithm, List<String> transports) {
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * The result of {@link VirtualAuthenticator#getAssertion}.
     *
     * @param credentialId the credential id
     * @param authenticatorData the authenticator data
     * @param signature the signature
     * @param userHandle the user handle (only for resident credentials)
     */
    public record Assertion(byte[] credentialId, byte[] authenticatorData, byte[] signature, byte[] userHandle) {
    }
}
