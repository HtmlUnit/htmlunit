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

import java.io.Serializable;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * A credential (a private key) held by a {@link VirtualAuthenticator}; this follows the
 * {@code Credential} of Selenium WebDriver.
 *
 * @author Ronald Brill
 * @see <a href="https://www.w3.org/TR/webauthn-3/#credential-parameters">Web Authentication - Credential Parameters</a>
 */
public final class Credential implements Serializable {

    private final byte[] id_;
    private final boolean isResidentCredential_;
    private final String rpId_;
    private final byte[] privateKey_;
    private final byte[] userHandle_;
    private final int signCount_;

    private Credential(final byte[] id, final boolean isResidentCredential, final String rpId,
            final byte[] privateKey, final byte[] userHandle, final int signCount) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        if (privateKey == null) {
            throw new IllegalArgumentException("Private key must not be null");
        }
        id_ = id.clone();
        isResidentCredential_ = isResidentCredential;
        rpId_ = rpId;
        privateKey_ = privateKey.clone();
        userHandle_ = userHandle == null ? null : userHandle.clone();
        signCount_ = signCount;
    }

    /**
     * Creates a non resident (server side) credential.
     * @param id the credential id
     * @param rpId the relying party id (e.g. {@code example.com})
     * @param privateKey the private key (PKCS #8; EC P-256, RSA or Ed25519)
     * @param signCount the initial value of the signature counter
     * @return the credential
     */
    public static Credential createNonResidentCredential(final byte[] id, final String rpId,
            final PKCS8EncodedKeySpec privateKey, final int signCount) {
        return new Credential(id, false, requireRpId(rpId), privateKey.getEncoded(), null, signCount);
    }

    /**
     * Creates a resident (discoverable) credential.
     * @param id the credential id
     * @param rpId the relying party id (e.g. {@code example.com})
     * @param privateKey the private key (PKCS #8; EC P-256, RSA or Ed25519)
     * @param userHandle the user handle (the {@code user.id} of the registration)
     * @param signCount the initial value of the signature counter
     * @return the credential
     */
    public static Credential createResidentCredential(final byte[] id, final String rpId,
            final PKCS8EncodedKeySpec privateKey, final byte[] userHandle, final int signCount) {
        if (userHandle == null) {
            throw new IllegalArgumentException("User handle must not be null");
        }
        return new Credential(id, true, requireRpId(rpId), privateKey.getEncoded(), userHandle, signCount);
    }

    /**
     * Creates a credential from the map used by the WebDriver protocol.
     * @param map the map
     * @return the credential
     */
    public static Credential fromMap(final Map<String, Object> map) {
        final Base64.Decoder decoder = Base64.getUrlDecoder();
        final Object userHandle = map.get("userHandle");
        return new Credential(
                decoder.decode((String) map.get("credentialId")),
                (Boolean) map.get("isResidentCredential"),
                (String) map.get("rpId"),
                decoder.decode((String) map.get("privateKey")),
                userHandle == null ? null : decoder.decode((String) userHandle),
                ((Number) map.get("signCount")).intValue());
    }

    private static String requireRpId(final String rpId) {
        if (rpId == null) {
            throw new IllegalArgumentException("rpId must not be null");
        }
        return rpId;
    }

    /**
     * Returns a copy of this credential with the given signature counter.
     * @param signCount the new value of the signature counter
     * @return the copy
     */
    Credential withSignCount(final int signCount) {
        return new Credential(id_, isResidentCredential_, rpId_, privateKey_, userHandle_, signCount);
    }

    /**
     * Returns the credential id.
     * @return a copy of the credential id
     */
    public byte[] getId() {
        return id_.clone();
    }

    /**
     * Returns the credential id as base64url (the {@code id} of the {@code PublicKeyCredential}).
     * @return the credential id as base64url without padding
     */
    public String getIdAsBase64Url() {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(id_);
    }

    /**
     * Returns whether this is a resident (discoverable) credential.
     * @return whether this is a resident credential
     */
    public boolean isResidentCredential() {
        return isResidentCredential_;
    }

    /**
     * Returns the relying party id.
     * @return the relying party id
     */
    public String getRpId() {
        return rpId_;
    }

    /**
     * Returns the private key.
     * @return the private key (PKCS #8)
     */
    public PKCS8EncodedKeySpec getPrivateKey() {
        return new PKCS8EncodedKeySpec(privateKey_);
    }

    /**
     * Returns the user handle.
     * @return a copy of the user handle or {@code null} for a non resident credential
     */
    @SuppressWarnings("PMD.ReturnEmptyCollectionRatherThanNull") // like Selenium; null means no user handle
    public byte[] getUserHandle() {
        return userHandle_ == null ? null : userHandle_.clone();
    }

    /**
     * Returns the signature counter.
     * @return the signature counter
     */
    public int getSignCount() {
        return signCount_;
    }

    /**
     * Returns the credential as used by the WebDriver protocol.
     * @return the credential as map
     */
    @SuppressWarnings("PMD.UseConcurrentHashMap") // local map, no concurrent access
    public Map<String, Object> toMap() {
        final Base64.Encoder encoder = Base64.getUrlEncoder();
        final Map<String, Object> map = new HashMap<>();
        map.put("credentialId", encoder.encodeToString(id_));
        map.put("isResidentCredential", isResidentCredential_);
        map.put("rpId", rpId_);
        map.put("privateKey", encoder.encodeToString(privateKey_));
        map.put("signCount", signCount_);
        if (userHandle_ != null) {
            map.put("userHandle", encoder.encodeToString(userHandle_));
        }
        return map;
    }
}
