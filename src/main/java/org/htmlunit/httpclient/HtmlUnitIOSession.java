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
package org.htmlunit.httpclient;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;

import org.apache.hc.core5.reactor.IOSession;
import org.apache.hc.core5.reactor.ssl.SSLIOSession;

/**
 * {@link IOSession} reporting the end of the stream with a separate event.
 *
 * <p>If the server closes the connection in the middle of a chunked response, HtmlUnit uses the content received
 * so far. But HttpCore (5.5.1) drops the last part of the content if the end of the
 * stream is detected together with this content.</p>
 *
 * @author Ronald Brill
 */
public final class HtmlUnitIOSession extends AbstractIOSessionDecorator {

    /** Whether some data was read for the current event. */
    private boolean dataRead_;

    private HtmlUnitIOSession(final IOSession session) {
        super(session);
    }

    /**
     * Decorates the session.
     *
     * @param session the session
     * @return the decorated session; TLS sessions already work this way, they are able to start TLS a second time
     */
    public static IOSession decorate(final IOSession session) {
        return session instanceof SSLIOSession ? new HtmlUnitLayeredSession(session) : new HtmlUnitIOSession(session);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int read(final ByteBuffer dst) throws IOException {
        final int count = session_.read(dst);
        if (count == -1 && dataRead_) {
            // there is another event because the channel stays readable
            session_.setEvent(SelectionKey.OP_READ);
            return 0;
        }
        if (count > 0) {
            dataRead_ = true;
        }
        return count;
    }

    /**
     * {@inheritDoc}
     * This is called by HttpCore at the start of every read event.
     */
    @Override
    public void updateReadTime() {
        dataRead_ = false;
        super.updateReadTime();
    }
}
