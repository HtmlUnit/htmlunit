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
package org.htmlunit.httpclient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.IOException;
import java.net.BindException;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.NoRouteToHostException;
import java.net.SocketException;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HtmlUnitConnectionOperator}.
 *
 * @author Ronald Brill
 */
public class HtmlUnitConnectionOperatorTest {

    /**
     * The exception of Java NIO if there is no route.
     */
    @Test
    public void toConnectExceptionSocketException() {
        final Exception cause = new SocketException("Network is unreachable");

        final Exception exception = HtmlUnitConnectionOperator.toConnectException(cause, null);
        assertSame(ConnectException.class, exception.getClass());
        assertEquals("Network is unreachable", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    /**
     * The more specific ones are not changed.
     */
    @Test
    public void toConnectExceptionUnchanged() {
        for (final Exception cause : new Exception[] {new ConnectException(), new NoRouteToHostException(),
            new IOException(), new IllegalStateException()}) {
            assertSame(cause, HtmlUnitConnectionOperator.toConnectException(cause, null));
        }
    }

    /**
     * The remote address is not reachable if there is no local address to bind to.
     */
    @Test
    public void toConnectExceptionBindException() {
        final Exception cause = new BindException("Cannot assign requested address: getsockopt");

        final Exception exception = HtmlUnitConnectionOperator.toConnectException(cause, null);
        assertSame(ConnectException.class, exception.getClass());
        assertEquals("Cannot assign requested address: getsockopt", exception.getMessage());
        assertSame(cause, exception.getCause());

        // maybe the local address is wrong
        assertSame(cause, HtmlUnitConnectionOperator.toConnectException(cause, new InetSocketAddress(0)));
    }
}
