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

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

import org.htmlunit.WebClient;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.webauthn.AuthenticatorException;
import org.htmlunit.webauthn.VirtualAuthenticator;

/**
 * The client side of the Web Authentication API: validates the options of
 * {@code navigator.credentials.create()} and {@code navigator.credentials.get()},
 * builds the client data and asks the virtual authenticators of the {@link WebClient}.
 *
 * @author Ronald Brill
 * @see <a href="https://www.w3.org/TR/webauthn-3/#sctn-createCredential">Create a New Credential</a>
 * @see <a href="https://www.w3.org/TR/webauthn-3/#sctn-getAssertion">Use an Existing Credential</a>
 */
final class WebAuthnClient {

    /** Used as code of a {@link RequestException} for a TypeError. */
    static final int TYPE_ERROR = -1;

    private static final String REQUIRED = "Required member is undefined.";
    private static final String PREFERRED = "preferred";
    private static final String USER_ENTITY = "PublicKeyCredentialUserEntity";
    private static final String PUBLIC_KEY_TYPE = "public-key";

    private static final List<Long> DEFAULT_ALGORITHMS = List.of(-7L, -257L);

    private final Window window_;
    private final String method_;
    private final String origin_;
    private final String host_;

    private WebAuthnClient(final Window window, final String method) throws RequestException {
        window_ = window;
        method_ = method;

        final URL url = window.getWebWindow().getEnclosedPage().getUrl();
        host_ = url.getHost().toLowerCase(Locale.ROOT);
        origin_ = window.getLocation().getOrigin();

        if (!isPotentiallyTrustworthy(url.getProtocol(), host_)) {
            throw new RequestException(DOMException.SECURITY_ERR, "The operation is insecure.");
        }
    }

    /**
     * Creates a new credential.
     * @param window the window
     * @param publicKey the PublicKeyCredentialCreationOptions
     * @return the new credential
     * @throws RequestException in case of error
     */
    static PublicKeyCredential create(final Window window, final Scriptable publicKey) throws RequestException {
        return new WebAuthnClient(window, "create").create(publicKey);
    }

    /**
     * Requests an assertion.
     * @param window the window
     * @param publicKey the PublicKeyCredentialRequestOptions
     * @return the credential
     * @throws RequestException in case of error
     */
    static PublicKeyCredential get(final Window window, final Scriptable publicKey) throws RequestException {
        return new WebAuthnClient(window, "get").get(publicKey);
    }

    private PublicKeyCredential create(final Scriptable options) throws RequestException {
        final String context = "Failed to read the 'publicKey' property from 'CredentialCreationOptions': ";
        final String optionsType = "PublicKeyCredentialCreationOptions";

        final Scriptable rp = requiredDictionary(options, "rp", optionsType, "PublicKeyCredentialRpEntity", context);
        requiredString(rp, "name", "PublicKeyCredentialRpEntity", context + readError("rp", optionsType));
        final String rpId = rpId(optionalString(rp, "id"));

        final Scriptable user = requiredDictionary(options, "user", optionsType, USER_ENTITY,
                context);
        final String userContext = context + readError("user", optionsType);
        final byte[] userId = requiredBuffer(user, "id", USER_ENTITY, userContext);
        requiredString(user, "name", USER_ENTITY, userContext);
        requiredString(user, "displayName", USER_ENTITY, userContext);
        if (userId.length < 1 || userId.length > 64) {
            throw typeError("The `user.id` attribute must be between 1 and 64 bytes long.");
        }

        final byte[] challenge = requiredBuffer(options, "challenge", optionsType, context);
        final List<Long> algorithms = algorithms(options, context + readError("pubKeyCredParams", optionsType));
        final List<byte[]> excludeCredentials = credentialDescriptors(options, "excludeCredentials",
                context + readError("excludeCredentials", optionsType));

        String attachment = null;
        String residentKey = null;
        boolean requireResidentKey = false;
        String userVerification = PREFERRED;
        final Object selection = member(options, "authenticatorSelection");
        if (selection instanceof Scriptable selectionDictionary) {
            attachment = optionalString(selectionDictionary, "authenticatorAttachment");
            residentKey = optionalString(selectionDictionary, "residentKey");
            final Object require = member(selectionDictionary, "requireResidentKey");
            requireResidentKey = require != null && JavaScriptEngine.toBoolean(require);
            userVerification = defaultString(optionalString(selectionDictionary, "userVerification"), PREFERRED);
        }
        // residentKey replaces requireResidentKey
        final boolean residentRequired = residentKey == null ? requireResidentKey : "required".equals(residentKey);
        final boolean residentPreferred = PREFERRED.equals(residentKey);

        final byte[] clientDataJSON = clientDataJSON("webauthn.create", challenge);

        VirtualAuthenticator authenticator = null;
        Long algorithm = null;
        for (final VirtualAuthenticator candidate : getWebClient().getVirtualAuthenticators()) {
            if (matchesAttachment(candidate, attachment)
                    && (!residentRequired || candidate.supportsResidentKeys())
                    && (!"required".equals(userVerification) || candidate.supportsUserVerification())) {
                algorithm = candidate.selectAlgorithm(algorithms);
                if (algorithm != null) {
                    authenticator = candidate;
                    break;
                }
            }
        }
        if (authenticator == null) {
            // a browser waits for an authenticator until the timeout
            throw notAllowed();
        }

        final boolean resident = residentRequired || residentPreferred && authenticator.supportsResidentKeys();
        final VirtualAuthenticator.Attestation attestation;
        try {
            attestation = authenticator.makeCredential(VirtualAuthenticator.sha256(clientDataJSON), rpId,
                    userId, algorithm, resident, userVerification, excludeCredentials);
        }
        catch (final AuthenticatorException e) {
            throw toRequestException(e);
        }

        final AuthenticatorAttestationResponse response =
                initHostObject(new AuthenticatorAttestationResponse(), AuthenticatorAttestationResponse.class);
        response.init(clientDataJSON, attestation.attestationObject(), attestation.authenticatorData(),
                attestation.publicKey(), attestation.algorithm(), attestation.transports());

        final PublicKeyCredential credential = initHostObject(new PublicKeyCredential(), PublicKeyCredential.class);
        credential.init(attestation.credentialId(), response, attachment(authenticator));
        return credential;
    }

    private PublicKeyCredential get(final Scriptable options) throws RequestException {
        final String context = "Failed to read the 'publicKey' property from 'CredentialRequestOptions': ";
        final String optionsType = "PublicKeyCredentialRequestOptions";

        final byte[] challenge = requiredBuffer(options, "challenge", optionsType, context);
        final String rpId = rpId(optionalString(options, "rpId"));
        final List<byte[]> allowCredentials = credentialDescriptors(options, "allowCredentials",
                context + readError("allowCredentials", optionsType));
        final String userVerification = defaultString(optionalString(options, "userVerification"), PREFERRED);

        final byte[] clientDataJSON = clientDataJSON("webauthn.get", challenge);

        VirtualAuthenticator authenticator = null;
        org.htmlunit.webauthn.Credential selected = null;
        for (final VirtualAuthenticator candidate : getWebClient().getVirtualAuthenticators()) {
            if (!"required".equals(userVerification) || candidate.supportsUserVerification()) {
                final List<org.htmlunit.webauthn.Credential> credentials =
                        candidate.findCredentials(rpId, allowCredentials);
                if (!credentials.isEmpty()) {
                    authenticator = candidate;
                    selected = credentials.get(0);
                    break;
                }
            }
        }
        if (authenticator == null) {
            // a browser waits for an authenticator with a matching credential until the timeout
            throw notAllowed();
        }

        final VirtualAuthenticator.Assertion assertion;
        try {
            assertion = authenticator.getAssertion(VirtualAuthenticator.sha256(clientDataJSON), rpId,
                    selected.getId(), userVerification);
        }
        catch (final AuthenticatorException e) {
            throw toRequestException(e);
        }

        final AuthenticatorAssertionResponse response =
                initHostObject(new AuthenticatorAssertionResponse(), AuthenticatorAssertionResponse.class);
        response.init(clientDataJSON, assertion.authenticatorData(), assertion.signature(), assertion.userHandle());

        final PublicKeyCredential credential = initHostObject(new PublicKeyCredential(), PublicKeyCredential.class);
        credential.init(assertion.credentialId(), response, attachment(authenticator));
        return credential;
    }

    private WebClient getWebClient() {
        return window_.getWebWindow().getWebClient();
    }

    private <T extends ScriptableObject> T initHostObject(final T object,
            final Class<? extends org.htmlunit.javascript.HtmlUnitScriptable> type) {
        object.setParentScope(window_.getParentScope());
        object.setPrototype(window_.getPrototype(type));
        return object;
    }

    /**
     * Returns the relying party id; the effective domain if not given.
     * @param rpId the given id or {@code null}
     * @return the relying party id
     * @throws RequestException if the id is not valid for the current origin
     */
    private String rpId(final String rpId) throws RequestException {
        if (isIpAddress(host_)) {
            throw new RequestException(DOMException.SECURITY_ERR, "This is an invalid domain.");
        }
        if (rpId == null) {
            return host_;
        }

        final String id = rpId.toLowerCase(Locale.ROOT);
        final boolean suffix = host_.equals(id) || host_.endsWith("." + id);
        if (!suffix || !host_.equals(id) && isPublicSuffix(id)) {
            throw new RequestException(DOMException.SECURITY_ERR,
                    "The relying party ID is not a registrable domain suffix of, nor equal to the current domain.");
        }
        return id;
    }

    /**
     * Simplified check for a public suffix (the public suffix list is not used):
     * a relying party id that differs from the host has to contain a dot.
     * @param domain the domain
     * @return whether the domain is treated as public suffix
     */
    private static boolean isPublicSuffix(final String domain) {
        return domain.indexOf('.') < 0;
    }

    private static boolean isIpAddress(final String host) {
        if (host.startsWith("[") || host.indexOf(':') > -1) {
            return true;
        }
        final String[] parts = host.split("\\.", -1);
        if (parts.length != 4) {
            return false;
        }
        for (final String part : parts) {
            if (part.isEmpty() || part.length() > 3 || !part.chars().allMatch(Character::isDigit)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isPotentiallyTrustworthy(final String protocol, final String host) {
        if ("https".equals(protocol)) {
            return true;
        }
        // localhost and the loopback addresses (127.0.0.0/8 and ::1)
        return "http".equals(protocol)
                && ("localhost".equals(host) || host.endsWith(".localhost")
                        || isIpAddress(host) && host.startsWith("127.")
                        || "[::1]".equals(host));
    }

    private byte[] clientDataJSON(final String type, final byte[] challenge) {
        // the members in the order used by the browsers
        final String json = "{\"type\":\"" + type + "\""
                + ",\"challenge\":\"" + Base64.getUrlEncoder().withoutPadding().encodeToString(challenge) + "\""
                + ",\"origin\":\"" + origin_.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
                + ",\"crossOrigin\":false}";
        return json.getBytes(StandardCharsets.UTF_8);
    }

    private static boolean matchesAttachment(final VirtualAuthenticator authenticator, final String attachment) {
        if ("platform".equals(attachment)) {
            return authenticator.isPlatformAuthenticator();
        }
        if ("cross-platform".equals(attachment)) {
            return !authenticator.isPlatformAuthenticator();
        }
        return true;
    }

    private static String attachment(final VirtualAuthenticator authenticator) {
        return authenticator.isPlatformAuthenticator() ? "platform" : "cross-platform";
    }

    private List<Long> algorithms(final Scriptable options, final String context) throws RequestException {
        final Object params = member(options, "pubKeyCredParams");
        if (params == null) {
            throw typeError(context + REQUIRED);
        }

        final List<Long> algorithms = new ArrayList<>();
        boolean hasParams = false;
        for (final Object param : sequence(params, context)) {
            hasParams = true;
            if (!(param instanceof Scriptable dictionary)) {
                throw typeError(context + "The provided value is not of type 'PublicKeyCredentialParameters'.");
            }
            final String type = requiredString(dictionary, "type", "PublicKeyCredentialParameters", context);
            final Object alg = member(dictionary, "alg");
            if (alg == null) {
                throw typeError(context + readError("alg", "PublicKeyCredentialParameters") + REQUIRED);
            }
            if (PUBLIC_KEY_TYPE.equals(type)) {
                algorithms.add((long) JavaScriptEngine.toNumber(alg));
            }
        }

        if (!hasParams) {
            return DEFAULT_ALGORITHMS;
        }
        boolean supported = false;
        for (final Long algorithm : algorithms) {
            supported |= VirtualAuthenticator.isSupportedAlgorithm(algorithm);
        }
        if (!supported) {
            throw new RequestException(DOMException.NOT_SUPPORTED_ERR,
                    "None of the algorithms specified in `pubKeyCredParams` are supported by this device.");
        }
        return algorithms;
    }

    private List<byte[]> credentialDescriptors(final Scriptable options, final String name, final String context)
            throws RequestException {
        final Object descriptors = member(options, name);
        final List<byte[]> ids = new ArrayList<>();
        if (descriptors == null) {
            return ids;
        }

        for (final Object descriptor : sequence(descriptors, context)) {
            if (!(descriptor instanceof Scriptable dictionary)) {
                throw typeError(context + "The provided value is not of type 'PublicKeyCredentialDescriptor'.");
            }
            final String type = requiredString(dictionary, "type", "PublicKeyCredentialDescriptor", context);
            final byte[] id = requiredBuffer(dictionary, "id", "PublicKeyCredentialDescriptor", context);
            if (PUBLIC_KEY_TYPE.equals(type)) {
                ids.add(id);
            }
        }
        return ids;
    }

    private List<?> sequence(final Object value, final String context) throws RequestException {
        if (value instanceof List<?> list) {
            return list;
        }
        throw typeError(context + "The provided value cannot be converted to a sequence.");
    }

    private Scriptable requiredDictionary(final Scriptable dictionary, final String name, final String type,
            final String memberType, final String context) throws RequestException {
        final Object value = member(dictionary, name);
        if (value == null) {
            throw typeError(context + readError(name, type) + REQUIRED);
        }
        if (!(value instanceof Scriptable result)) {
            throw typeError(context + readError(name, type) + "The provided value is not of type '"
                    + memberType + "'.");
        }
        return result;
    }

    private String requiredString(final Scriptable dictionary, final String name, final String type,
            final String context) throws RequestException {
        final Object value = member(dictionary, name);
        if (value == null) {
            throw typeError(context + readError(name, type) + REQUIRED);
        }
        return JavaScriptEngine.toString(value);
    }

    private byte[] requiredBuffer(final Scriptable dictionary, final String name, final String type,
            final String context) throws RequestException {
        final Object value = member(dictionary, name);
        if (value == null) {
            throw typeError(context + readError(name, type) + REQUIRED);
        }
        final byte[] bytes = ArrayBuffers.toBytes(value);
        if (bytes == null) {
            throw typeError(context + readError(name, type)
                    + "The provided value is not of type '(ArrayBuffer or ArrayBufferView)'.");
        }
        return bytes;
    }

    private static String optionalString(final Scriptable dictionary, final String name) {
        final Object value = member(dictionary, name);
        return value == null ? null : JavaScriptEngine.toString(value);
    }

    private static String defaultString(final String value, final String defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * Returns the member of a dictionary.
     * @param dictionary the dictionary
     * @param name the name of the member
     * @return the value or {@code null} if not present or undefined
     */
    static Object member(final Scriptable dictionary, final String name) {
        final Object value = ScriptableObject.getProperty(dictionary, name);
        if (value == Scriptable.NOT_FOUND || JavaScriptEngine.isUndefined(value)) {
            return null;
        }
        return value;
    }

    private static String readError(final String name, final String type) {
        return "Failed to read the '" + name + "' property from '" + type + "': ";
    }

    private RequestException typeError(final String message) {
        return new RequestException(TYPE_ERROR,
                "Failed to execute '" + method_ + "' on 'CredentialsContainer': " + message);
    }

    private static RequestException notAllowed() {
        return new RequestException(DOMException.NOT_ALLOWED_ERR, CredentialsContainer.NOT_ALLOWED_MESSAGE);
    }

    private static RequestException toRequestException(final AuthenticatorException e) {
        if (e.getReason() == AuthenticatorException.Reason.INVALID_STATE) {
            return new RequestException(DOMException.INVALID_STATE_ERR, e.getMessage());
        }
        return notAllowed();
    }

    /**
     * An error to be reported as rejection of the promise.
     */
    static final class RequestException extends Exception {
        private final int code_;

        /**
         * Ctor.
         * @param code the DOMException code or {@link #TYPE_ERROR}
         * @param message the message
         */
        RequestException(final int code, final String message) {
            super(message);
            code_ = code;
        }

        /**
         * Returns the DOMException code or {@link #TYPE_ERROR}.
         * @return the code
         */
        int getCode() {
            return code_;
        }
    }
}
