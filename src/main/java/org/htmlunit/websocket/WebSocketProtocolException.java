/*
 * Copyright (c) 2002-2027 Gargoyle Software Inc.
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
package org.htmlunit.websocket;

import java.io.IOException;

/**
 * The peer violated the protocol, the WebSocket connection has to be failed.
 *
 * @author Ronald Brill
 */
final class WebSocketProtocolException extends IOException {

    /** The status code for a protocol error. */
    static final int PROTOCOL_ERROR = 1002;
    /** The status code for data that does not match the type of the message (e.g. invalid UTF-8). */
    static final int INVALID_DATA = 1007;
    /** The status code for a message that is too big. */
    static final int MESSAGE_TOO_BIG = 1009;

    private final int statusCode_;

    /**
     * Ctor.
     *
     * @param statusCode the status code sent to the server
     * @param message the message
     */
    WebSocketProtocolException(final int statusCode, final String message) {
        super(message);
        statusCode_ = statusCode;
    }

    /**
     * Returns the status code sent to the server.
     *
     * @return the status code
     */
    int getStatusCode() {
        return statusCode_;
    }
}
