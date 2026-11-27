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
import java.util.Base64;
import java.util.List;

import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.host.dom.DOMException;

/**
 * The JSON serialization of the Web Authentication API
 * ({@code toJSON()}, {@code parseCreationOptionsFromJSON()} and {@code parseRequestOptionsFromJSON()}).
 *
 * @author Ronald Brill
 * @see <a href="https://www.w3.org/TR/webauthn-3/#sctn-parseCreationOptionsFromJSON">
 *      Deserialize Registration ceremony options</a>
 */
final class WebAuthnJson {

    private static final String CHALLENGE = "challenge";

    private WebAuthnJson() {
        // util class
    }

    /**
     * Encodes the bytes as base64url without padding.
     * @param data the bytes
     * @return the encoded string
     */
    static String base64Url(final byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    /**
     * Puts the property if the value is not {@code null}.
     * @param json the object
     * @param name the property name
     * @param value the value
     */
    static void put(final Scriptable json, final String name, final Object value) {
        if (value != null) {
            ScriptableObject.putProperty(json, name, value);
        }
    }

    /**
     * Implementation of {@code PublicKeyCredential.parseCreationOptionsFromJSON()}.
     * @param scope the scope
     * @param errorScriptable the scriptable used to create DOMExceptions
     * @param options the PublicKeyCredentialCreationOptionsJSON
     * @return the PublicKeyCredentialCreationOptions
     */
    static Scriptable parseCreationOptions(final VarScope scope, final HtmlUnitScriptable errorScriptable,
            final Object options) {
        final String method = "parseCreationOptionsFromJSON";
        final String type = "PublicKeyCredentialCreationOptionsJSON";
        final Scriptable json = toDictionary(options, method, type);

        // check the required members in the order of the dictionary
        final Scriptable rp = requiredDictionary(json, "rp", method, type);
        final Scriptable user = requiredDictionary(json, "user", method, type);
        required(json, CHALLENGE, method, type);
        required(json, "pubKeyCredParams", method, type);
        required(user, "id", method, "PublicKeyCredentialUserEntityJSON");
        required(rp, "name", method, "PublicKeyCredentialRpEntity");

        final Scriptable result = (Scriptable) copy(scope, json);
        decode(scope, errorScriptable, result, CHALLENGE, method);
        decode(scope, errorScriptable, (Scriptable) ScriptableObject.getProperty(result, "user"), "id", method);
        decodeDescriptors(scope, errorScriptable, result, "excludeCredentials", method);
        return result;
    }

    /**
     * Implementation of {@code PublicKeyCredential.parseRequestOptionsFromJSON()}.
     * @param scope the scope
     * @param errorScriptable the scriptable used to create DOMExceptions
     * @param options the PublicKeyCredentialRequestOptionsJSON
     * @return the PublicKeyCredentialRequestOptions
     */
    static Scriptable parseRequestOptions(final VarScope scope, final HtmlUnitScriptable errorScriptable,
            final Object options) {
        final String method = "parseRequestOptionsFromJSON";
        final String type = "PublicKeyCredentialRequestOptionsJSON";
        final Scriptable json = toDictionary(options, method, type);
        required(json, CHALLENGE, method, type);

        final Scriptable result = (Scriptable) copy(scope, json);
        decode(scope, errorScriptable, result, CHALLENGE, method);
        decodeDescriptors(scope, errorScriptable, result, "allowCredentials", method);
        return result;
    }

    private static String failed(final String method) {
        return "Failed to execute '" + method + "' on 'PublicKeyCredential': ";
    }

    private static Scriptable toDictionary(final Object options, final String method, final String type) {
        if (options instanceof Scriptable dictionary && !(options instanceof List<?>)) {
            return dictionary;
        }
        throw JavaScriptEngine.typeError(failed(method)
                + "parameter 1 is not of type '" + type + "'.");
    }

    private static Scriptable requiredDictionary(final Scriptable json, final String name, final String method,
            final String type) {
        final Object value = required(json, name, method, type);
        if (value instanceof Scriptable dictionary) {
            return dictionary;
        }
        throw JavaScriptEngine.typeError(failed(method)
                + "Failed to read the '" + name + "' property from '" + type
                + "': The provided value is not of type 'dictionary'.");
    }

    private static Object required(final Scriptable json, final String name, final String method,
            final String type) {
        final Object value = WebAuthnClient.member(json, name);
        if (value == null) {
            throw JavaScriptEngine.typeError(failed(method)
                    + "Failed to read the '" + name + "' property from '" + type + "': Required member is undefined.");
        }
        return value;
    }

    /**
     * Replaces the base64url encoded member by an ArrayBuffer.
     */
    private static void decode(final VarScope scope, final HtmlUnitScriptable errorScriptable,
            final Scriptable dictionary, final String name, final String method) {
        final Object value = WebAuthnClient.member(dictionary, name);
        if (value == null) {
            return;
        }

        final byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(JavaScriptEngine.toString(value));
        }
        catch (final IllegalArgumentException e) {
            throw JavaScriptEngine.asJavaScriptException(errorScriptable,
                    failed(method) + "'" + name
                            + "' contains invalid base64url data.",
                    DOMException.ENCODING_ERR, e);
        }
        ScriptableObject.putProperty(dictionary, name, ArrayBuffers.create(scope, bytes));
    }

    private static void decodeDescriptors(final VarScope scope, final HtmlUnitScriptable errorScriptable,
            final Scriptable dictionary, final String name, final String method) {
        if (WebAuthnClient.member(dictionary, name) instanceof List<?> descriptors) {
            for (final Object descriptor : descriptors) {
                if (descriptor instanceof Scriptable descriptorDictionary) {
                    decode(scope, errorScriptable, descriptorDictionary, "id", method);
                }
            }
        }
    }

    /**
     * Creates a deep copy of plain objects and arrays.
     * @param scope the scope
     * @param value the value
     * @return the copy
     */
    private static Object copy(final VarScope scope, final Object value) {
        if (value instanceof List<?> list) {
            final List<Object> items = new ArrayList<>(list.size());
            for (final Object item : list) {
                items.add(copy(scope, item));
            }
            return JavaScriptEngine.newArray(scope, items.toArray());
        }
        if (value instanceof Scriptable dictionary && ArrayBuffers.toBytes(value) == null
                && !(value instanceof Function)) {
            final Scriptable result = JavaScriptEngine.newObject(scope);
            for (final Object id : dictionary.getIds()) {
                if (id instanceof String name) {
                    ScriptableObject.putProperty(result, name,
                            copy(scope, ScriptableObject.getProperty(dictionary, name)));
                }
            }
            return result;
        }
        return value;
    }
}
