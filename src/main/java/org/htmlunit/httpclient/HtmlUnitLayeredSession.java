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

import org.apache.hc.core5.reactor.Command;
import org.apache.hc.core5.reactor.IOEventHandler;
import org.apache.hc.core5.reactor.IOSession;

/**
 * The TLS session of a connection, supports a second TLS session inside of the first one. The data channel of
 * HttpCore (5.5.1) can start TLS only once, but this is not sufficient for a https page and a https proxy.
 *
 * <p>The data channel sends the events to the handler of the first session, the decrypted data is the input of
 * the second one. Everything sent by the data channel has to start with the second one.</p>
 *
 * @author Ronald Brill
 */
final class HtmlUnitLayeredSession extends AbstractIOSessionDecorator {

    private final IOSession outerSession_;

    /**
     * Ctor.
     *
     * @param session the TLS session
     */
    HtmlUnitLayeredSession(final IOSession session) {
        super(session);
        outerSession_ = session;
    }

    /**
     * {@inheritDoc}
     * The events are always processed by the first session.
     */
    @Override
    public IOEventHandler getHandler() {
        return outerSession_.getHandler();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void enqueue(final Command command, final Command.Priority priority) {
        if (command instanceof StartTls startTls) {
            final HtmlUnitTlsLayer layer = new HtmlUnitTlsLayer(outerSession_, startTls.handler());
            startTls.starter().start(layer);
            setSession(layer.getTlsSession());
            return;
        }
        super.enqueue(command, priority);
    }

    /**
     * The command to start the second TLS session. There is no other way to reach this session, because
     * the data channel does not provide access to it. This is done immediately, the command is never in the queue.
     *
     * @param handler the handler for the decrypted data
     * @param starter starts TLS
     */
    record StartTls(IOEventHandler handler, Starter starter) implements Command {
        /**
         * {@inheritDoc}
         */
        @Override
        public boolean cancel() {
            return false;
        }
    }

    /**
     * Starts TLS.
     */
    @FunctionalInterface
    interface Starter {
        /**
         * Starts TLS.
         *
         * @param layer the layer to use
         */
        void start(HtmlUnitTlsLayer layer);
    }
}
