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
import java.util.Map;

/**
 * The options of a {@link VirtualAuthenticator}; this follows the
 * {@code VirtualAuthenticatorOptions} of Selenium WebDriver.
 *
 * @author Ronald Brill
 * @see <a href="https://www.w3.org/TR/webauthn-3/#sctn-automation-add-virtual-authenticator">
 *      Web Authentication - Add Virtual Authenticator</a>
 */
public class VirtualAuthenticatorOptions implements Serializable {

    /**
     * The protocol of the authenticator.
     */
    public enum Protocol {
        /** CTAP2. */
        CTAP2("ctap2"),
        /** CTAP1/U2F (only ES256, no resident credentials, no user verification). */
        U2F("ctap1/u2f");

        private final String id_;

        Protocol(final String id) {
            id_ = id;
        }

        /**
         * Returns the id used by the WebDriver protocol.
         * @return the id
         */
        public String getId() {
            return id_;
        }
    }

    /**
     * The transport of the authenticator.
     */
    public enum Transport {
        /** Bluetooth Low Energy. */
        BLE("ble"),
        /** A platform authenticator (e.g. Windows Hello or Touch ID). */
        INTERNAL("internal"),
        /** NFC. */
        NFC("nfc"),
        /** USB. */
        USB("usb");

        private final String id_;

        Transport(final String id) {
            id_ = id;
        }

        /**
         * Returns the id used by the WebDriver protocol and the WebAuthn transports.
         * @return the id
         */
        public String getId() {
            return id_;
        }
    }

    private Protocol protocol_ = Protocol.CTAP2;
    private Transport transport_ = Transport.USB;
    private boolean hasResidentKey_;
    private boolean hasUserVerification_;
    private boolean isUserConsenting_ = true;
    private boolean isUserVerified_;

    /**
     * Sets the protocol (default is {@link Protocol#CTAP2}).
     * @param protocol the protocol
     * @return this
     */
    public VirtualAuthenticatorOptions setProtocol(final Protocol protocol) {
        protocol_ = protocol;
        return this;
    }

    /**
     * Returns the protocol.
     * @return the protocol
     */
    public Protocol getProtocol() {
        return protocol_;
    }

    /**
     * Sets the transport (default is {@link Transport#USB}).
     * @param transport the transport
     * @return this
     */
    public VirtualAuthenticatorOptions setTransport(final Transport transport) {
        transport_ = transport;
        return this;
    }

    /**
     * Returns the transport.
     * @return the transport
     */
    public Transport getTransport() {
        return transport_;
    }

    /**
     * Sets whether the authenticator supports resident (discoverable) credentials (default is false).
     * @param hasResidentKey the new value
     * @return this
     */
    public VirtualAuthenticatorOptions setHasResidentKey(final boolean hasResidentKey) {
        hasResidentKey_ = hasResidentKey;
        return this;
    }

    /**
     * Returns whether the authenticator supports resident (discoverable) credentials.
     * @return whether the authenticator supports resident credentials
     */
    public boolean hasResidentKey() {
        return hasResidentKey_;
    }

    /**
     * Sets whether the authenticator supports user verification (e.g. a PIN or a fingerprint; default is false).
     * @param hasUserVerification the new value
     * @return this
     */
    public VirtualAuthenticatorOptions setHasUserVerification(final boolean hasUserVerification) {
        hasUserVerification_ = hasUserVerification;
        return this;
    }

    /**
     * Returns whether the authenticator supports user verification.
     * @return whether the authenticator supports user verification
     */
    public boolean hasUserVerification() {
        return hasUserVerification_;
    }

    /**
     * Sets whether the user consents to operations (the test of user presence succeeds; default is true).
     * @param isUserConsenting the new value
     * @return this
     */
    public VirtualAuthenticatorOptions setIsUserConsenting(final boolean isUserConsenting) {
        isUserConsenting_ = isUserConsenting;
        return this;
    }

    /**
     * Returns whether the user consents to operations.
     * @return whether the user consents
     */
    public boolean isUserConsenting() {
        return isUserConsenting_;
    }

    /**
     * Sets whether the user verification succeeds (only used if the authenticator
     * has user verification; default is false).
     * @param isUserVerified the new value
     * @return this
     */
    public VirtualAuthenticatorOptions setIsUserVerified(final boolean isUserVerified) {
        isUserVerified_ = isUserVerified;
        return this;
    }

    /**
     * Returns whether the user verification succeeds.
     * @return whether the user verification succeeds
     */
    public boolean isUserVerified() {
        return isUserVerified_;
    }

    /**
     * Returns the options as used by the WebDriver protocol.
     * @return the options as map
     */
    public Map<String, Object> toMap() {
        return Map.of(
                "protocol", protocol_.getId(),
                "transport", transport_.getId(),
                "hasResidentKey", hasResidentKey_,
                "hasUserVerification", hasUserVerification_,
                "isUserConsenting", isUserConsenting_,
                "isUserVerified", isUserVerified_);
    }

    /**
     * Returns a copy of these options.
     * @return the copy
     */
    VirtualAuthenticatorOptions copy() {
        return new VirtualAuthenticatorOptions()
                .setProtocol(protocol_)
                .setTransport(transport_)
                .setHasResidentKey(hasResidentKey_)
                .setHasUserVerification(hasUserVerification_)
                .setIsUserConsenting(isUserConsenting_)
                .setIsUserVerified(isUserVerified_);
    }
}
