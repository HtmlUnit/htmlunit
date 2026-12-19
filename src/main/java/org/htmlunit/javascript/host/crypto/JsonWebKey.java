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
package org.htmlunit.javascript.host.crypto;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.corejs.javascript.typedarrays.NativeArrayBuffer;
import org.htmlunit.corejs.javascript.typedarrays.NativeArrayBufferView;
import org.htmlunit.javascript.JavaScriptEngine;

/**
 * Internal helper for the JSON Web Key format (JWK) of {@link SubtleCrypto}.
 *
 * @author Ronald Brill
 * @see <a href="https://w3c.github.io/webcrypto/#JsonWebKey-dictionary">JsonWebKey dictionary</a>
 * @see <a href="https://www.rfc-editor.org/rfc/rfc7517">RFC 7517 - JSON Web Key (JWK)</a>
 */
final class JsonWebKey {

    private JsonWebKey() {
        // utility class
    }

    /**
     * Converts the key data of importKey() into a JsonWebKey dictionary.
     *
     * @param keyData the key data
     * @return the dictionary
     */
    static Scriptable from(final Object keyData) {
        if (!(keyData instanceof Scriptable dictionary)
                || keyData instanceof NativeArrayBuffer || keyData instanceof NativeArrayBufferView) {
            throw JavaScriptEngine.typeError("The provided value is not of type 'JsonWebKey'.");
        }
        return dictionary;
    }

    /**
     * Returns a string member of the dictionary.
     *
     * @param jwk the dictionary
     * @param name the name of the member
     * @return the value or {@code null} if the member is not present
     */
    static String getString(final Scriptable jwk, final String name) {
        final Object value = ScriptableObject.getProperty(jwk, name);
        if (value == Scriptable.NOT_FOUND || JavaScriptEngine.isUndefined(value)) {
            return null;
        }
        return JavaScriptEngine.toString(value);
    }

    /**
     * Returns a base64url encoded member of the dictionary.
     *
     * @param jwk the dictionary
     * @param name the name of the member
     * @return the decoded value
     * @throws SubtleCrypto.DataException if the member is not present or not base64url encoded
     */
    static byte[] getBytes(final Scriptable jwk, final String name) {
        final String value = getString(jwk, name);
        if (value == null) {
            throw new SubtleCrypto.DataException("The JWK member '" + name + "' is missing");
        }
        try {
            return Base64.getUrlDecoder().decode(value);
        }
        catch (final IllegalArgumentException e) {
            throw new SubtleCrypto.DataException("The JWK member '" + name + "' is not base64url encoded");
        }
    }

    /**
     * Returns a base64url encoded unsigned integer member of the dictionary.
     *
     * @param jwk the dictionary
     * @param name the name of the member
     * @return the value
     */
    static BigInteger getUnsigned(final Scriptable jwk, final String name) {
        return new BigInteger(1, getBytes(jwk, name));
    }

    /**
     * Checks the members kty, use, key_ops and ext of the key.
     *
     * @param jwk the dictionary
     * @param kty the expected key type
     * @param use the expected public key use ('sig' or 'enc')
     * @param usages the requested usages
     * @param isExtractable whether the key should be extractable
     */
    static void checkCommon(final Scriptable jwk, final String kty, final String use,
            final Collection<String> usages, final boolean isExtractable) {
        if (!kty.equals(getString(jwk, "kty"))) {
            throw new SubtleCrypto.DataException("The JWK member 'kty' has to be '" + kty + "'");
        }

        final String jwkUse = getString(jwk, "use");
        if (!usages.isEmpty() && jwkUse != null && !use.equals(jwkUse)) {
            throw new SubtleCrypto.DataException("The JWK member 'use' has to be '" + use + "'");
        }

        final Object keyOps = ScriptableObject.getProperty(jwk, "key_ops");
        if (keyOps != Scriptable.NOT_FOUND && !JavaScriptEngine.isUndefined(keyOps)) {
            final List<String> operations = toList(keyOps);
            if (new HashSet<>(operations).size() != operations.size()) {
                throw new SubtleCrypto.DataException("The JWK member 'key_ops' contains duplicates");
            }
            if (!operations.containsAll(usages)) {
                throw new SubtleCrypto.DataException("The JWK member 'key_ops' does not contain the usages");
            }
        }

        final Object ext = ScriptableObject.getProperty(jwk, "ext");
        if (ext != Scriptable.NOT_FOUND && !JavaScriptEngine.isUndefined(ext)
                && !JavaScriptEngine.toBoolean(ext) && isExtractable) {
            throw new SubtleCrypto.DataException("The JWK is not extractable");
        }
    }

    private static List<String> toList(final Object value) {
        if (!(value instanceof Scriptable array)) {
            throw JavaScriptEngine.typeError("The JWK member 'key_ops' is not a sequence");
        }
        final Object lengthValue = ScriptableObject.getProperty(array, "length");
        if (lengthValue == Scriptable.NOT_FOUND) {
            throw JavaScriptEngine.typeError("The JWK member 'key_ops' is not a sequence");
        }
        final int length = (int) JavaScriptEngine.toNumber(lengthValue);
        final List<String> result = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            result.add(JavaScriptEngine.toString(ScriptableObject.getProperty(array, i)));
        }
        return result;
    }

    /**
     * Creates a new JsonWebKey dictionary for exportKey().
     *
     * @param scope the scope
     * @param kty the key type
     * @return the new dictionary
     */
    static Scriptable create(final VarScope scope, final String kty) {
        final Scriptable jwk = JavaScriptEngine.newObject(scope);
        ScriptableObject.putProperty(jwk, "kty", kty);
        return jwk;
    }

    /**
     * Adds the members key_ops and ext.
     *
     * @param scope the scope
     * @param jwk the dictionary
     * @param usages the usages of the key
     * @param isExtractable whether the key is extractable
     */
    static void finish(final VarScope scope, final Scriptable jwk, final Set<String> usages,
            final boolean isExtractable) {
        ScriptableObject.putProperty(jwk, "key_ops", JavaScriptEngine.newArray(scope, usages.toArray()));
        ScriptableObject.putProperty(jwk, "ext", isExtractable);
    }

    /**
     * Adds a base64url encoded member.
     *
     * @param jwk the dictionary
     * @param name the name of the member
     * @param value the value
     */
    static void putBytes(final Scriptable jwk, final String name, final byte[] value) {
        ScriptableObject.putProperty(jwk, name, Base64.getUrlEncoder().withoutPadding().encodeToString(value));
    }

    /**
     * Adds a base64url encoded unsigned integer member (without leading zero bytes).
     *
     * @param jwk the dictionary
     * @param name the name of the member
     * @param value the value
     */
    static void putUnsigned(final Scriptable jwk, final String name, final BigInteger value) {
        putBytes(jwk, name, SubtleCrypto.toUnsignedBytes(value));
    }

    /**
     * Adds a base64url encoded unsigned integer member with the given length (with leading zero bytes);
     * used for the coordinates and the private key of EC keys.
     *
     * @param jwk the dictionary
     * @param name the name of the member
     * @param value the value
     * @param length the length in bytes
     */
    static void putUnsigned(final Scriptable jwk, final String name, final BigInteger value, final int length) {
        putBytes(jwk, name, toFixedLength(value, length));
    }

    /**
     * Returns the unsigned big-endian bytes of the value with the given length.
     *
     * @param value the value
     * @param length the length in bytes
     * @return the bytes
     */
    static byte[] toFixedLength(final BigInteger value, final int length) {
        final byte[] bytes = SubtleCrypto.toUnsignedBytes(value);
        final byte[] result = new byte[length];
        System.arraycopy(bytes, 0, result, length - bytes.length, bytes.length);
        return result;
    }
}
