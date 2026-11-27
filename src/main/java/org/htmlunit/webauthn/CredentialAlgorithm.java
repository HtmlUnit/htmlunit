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

import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The COSE algorithms supported by the {@link VirtualAuthenticator}.
 *
 * @author Ronald Brill
 * @see <a href="https://www.iana.org/assignments/cose/cose.xhtml#algorithms">COSE Algorithms</a>
 */
enum CredentialAlgorithm {

    /** ECDSA with P-256 and SHA-256. */
    ES256(-7, "EC", "SHA256withECDSA"),

    /** EdDSA with Ed25519. */
    EDDSA(-8, "Ed25519", "Ed25519"),

    /** RSASSA-PKCS1-v1_5 with SHA-256. */
    RS256(-257, "RSA", "SHA256withRSA");

    private static final int P256_FIELD_SIZE = 256;
    private static final int ED25519_KEY_LENGTH = 32;

    private final long coseId_;
    private final String keyAlgorithm_;
    private final String signatureAlgorithm_;

    CredentialAlgorithm(final long coseId, final String keyAlgorithm, final String signatureAlgorithm) {
        coseId_ = coseId;
        keyAlgorithm_ = keyAlgorithm;
        signatureAlgorithm_ = signatureAlgorithm;
    }

    /**
     * Returns the COSE algorithm identifier.
     * @return the COSE algorithm identifier
     */
    long getCoseId() {
        return coseId_;
    }

    /**
     * Returns the algorithm for the given COSE algorithm identifier.
     * @param coseId the COSE algorithm identifier
     * @return the algorithm or {@code null} if not supported
     */
    static CredentialAlgorithm of(final long coseId) {
        for (final CredentialAlgorithm algorithm : values()) {
            if (algorithm.coseId_ == coseId) {
                return algorithm;
            }
        }
        return null;
    }

    /**
     * Generates a new key pair.
     * @return the key pair
     * @throws GeneralSecurityException in case of error
     */
    KeyPair generateKeyPair() throws GeneralSecurityException {
        final KeyPairGenerator generator = KeyPairGenerator.getInstance(keyAlgorithm_);
        if (this == ES256) {
            generator.initialize(new ECGenParameterSpec("secp256r1"));
        }
        else if (this == RS256) {
            generator.initialize(2048);
        }
        return generator.generateKeyPair();
    }

    /**
     * Signs the data.
     * @param privateKey the private key
     * @param data the data
     * @return the signature (DER for ES256)
     * @throws GeneralSecurityException in case of error
     */
    byte[] sign(final PrivateKey privateKey, final byte[] data) throws GeneralSecurityException {
        final Signature signature = Signature.getInstance(signatureAlgorithm_);
        signature.initSign(privateKey);
        signature.update(data);
        return signature.sign();
    }

    /**
     * Encodes the public key as COSE_Key (CBOR).
     * @param publicKey the public key
     * @return the encoded key
     */
    @SuppressWarnings("PMD.UseConcurrentHashMap") // local map, no concurrent access
    byte[] toCoseKey(final PublicKey publicKey) {
        final Map<Object, Object> key = new LinkedHashMap<>();
        switch (this) {
            case ES256: {
                final ECPublicKey ecKey = (ECPublicKey) publicKey;
                key.put(1, 2); // kty: EC2
                key.put(3, coseId_);
                key.put(-1, 1); // crv: P-256
                key.put(-2, toUnsigned(ecKey.getW().getAffineX(), 32));
                key.put(-3, toUnsigned(ecKey.getW().getAffineY(), 32));
                break;
            }
            case EDDSA: {
                // the raw key is the end of the X.509 (SubjectPublicKeyInfo) encoding
                final byte[] encoded = publicKey.getEncoded();
                key.put(1, 1); // kty: OKP
                key.put(3, coseId_);
                key.put(-1, 6); // crv: Ed25519
                key.put(-2, Arrays.copyOfRange(encoded, encoded.length - ED25519_KEY_LENGTH, encoded.length));
                break;
            }
            default: {
                final RSAPublicKey rsaKey = (RSAPublicKey) publicKey;
                key.put(1, 3); // kty: RSA
                key.put(3, coseId_);
                key.put(-1, toUnsigned(rsaKey.getModulus(), 0));
                key.put(-2, toUnsigned(rsaKey.getPublicExponent(), 0));
                break;
            }
        }
        return CborEncoder.encode(key);
    }

    /**
     * Determines the algorithm of an imported private key.
     * @param privateKey the private key (PKCS #8)
     * @return the algorithm and the key
     * @throws IllegalArgumentException if the key is not supported
     */
    static Map.Entry<CredentialAlgorithm, PrivateKey> ofPrivateKey(final PKCS8EncodedKeySpec privateKey) {
        for (final CredentialAlgorithm algorithm : values()) {
            try {
                final PrivateKey key = KeyFactory.getInstance(algorithm.keyAlgorithm_).generatePrivate(privateKey);
                if (key instanceof ECPrivateKey ecKey
                        && ecKey.getParams().getCurve().getField().getFieldSize() != P256_FIELD_SIZE) {
                    throw new IllegalArgumentException("Only EC keys on the P-256 curve are supported");
                }
                return Map.entry(algorithm, key);
            }
            catch (final GeneralSecurityException ignored) {
                // try the next algorithm
            }
        }
        throw new IllegalArgumentException("Unsupported private key; supported are EC (P-256), Ed25519 and RSA keys");
    }

    private static byte[] toUnsigned(final BigInteger value, final int length) {
        byte[] bytes = value.toByteArray();
        // remove the sign byte
        if (bytes.length > 1 && bytes[0] == 0) {
            bytes = Arrays.copyOfRange(bytes, 1, bytes.length);
        }
        if (length > bytes.length) {
            final byte[] padded = new byte[length];
            System.arraycopy(bytes, 0, padded, length - bytes.length, bytes.length);
            return padded;
        }
        return bytes;
    }
}
