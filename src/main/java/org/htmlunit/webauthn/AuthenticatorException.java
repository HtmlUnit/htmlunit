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

/**
 * Thrown by the {@link VirtualAuthenticator} if an operation fails.
 *
 * @author Ronald Brill
 */
public class AuthenticatorException extends Exception {

    /**
     * The reasons; the client reports them as DOMException.
     */
    public enum Reason {
        /** The user did not consent or the user verification failed (NotAllowedError). */
        NOT_ALLOWED,
        /** The authenticator already contains an excluded credential (InvalidStateError). */
        INVALID_STATE
    }

    private final Reason reason_;

    /**
     * Ctor.
     * @param reason the reason
     * @param message the message
     */
    public AuthenticatorException(final Reason reason, final String message) {
        super(message);
        reason_ = reason;
    }

    /**
     * Returns the reason.
     * @return the reason
     */
    public Reason getReason() {
        return reason_;
    }
}
