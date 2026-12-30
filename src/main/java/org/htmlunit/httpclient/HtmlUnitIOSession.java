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
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;
import java.nio.channels.SelectionKey;
import java.util.concurrent.locks.Lock;

import org.apache.hc.core5.io.CloseMode;
import org.apache.hc.core5.reactor.Command;
import org.apache.hc.core5.reactor.IOEventHandler;
import org.apache.hc.core5.reactor.IOSession;
import org.apache.hc.core5.reactor.ssl.SSLIOSession;
import org.apache.hc.core5.util.Timeout;

/**
 * {@link IOSession} reporting the end of the stream with a separate event.
 *
 * <p>If the server closes the connection in the middle of a chunked response, HtmlUnit uses the content received
 * so far. But HttpCore (5.5.1) drops the last part of the content if the end of the
 * stream is detected together with this content.</p>
 *
 * @author Ronald Brill
 */
public final class HtmlUnitIOSession implements IOSession {

    private final IOSession session_;
    /** Whether some data was read for the current event. */
    private boolean dataRead_;

    private HtmlUnitIOSession(final IOSession session) {
        session_ = session;
    }

    /**
     * Decorates the session.
     *
     * @param session the session
     * @return the decorated session; TLS sessions are not decorated because they already work this way
     */
    public static IOSession decorate(final IOSession session) {
        return session instanceof SSLIOSession ? session : new HtmlUnitIOSession(session);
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
     */
    @Override
    public int write(final ByteBuffer src) throws IOException {
        return session_.write(src);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getId() {
        return session_.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public IOEventHandler getHandler() {
        return session_.getHandler();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void upgrade(final IOEventHandler handler) {
        session_.upgrade(handler);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Lock getLock() {
        return session_.getLock();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void enqueue(final Command command, final Command.Priority priority) {
        session_.enqueue(command, priority);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasCommands() {
        return session_.hasCommands();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getPendingCommandCount() {
        return session_.getPendingCommandCount();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Command poll() {
        return session_.poll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ByteChannel channel() {
        return session_.channel();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SocketAddress getRemoteAddress() {
        return session_.getRemoteAddress();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SocketAddress getLocalAddress() {
        return session_.getLocalAddress();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getEventMask() {
        return session_.getEventMask();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setEventMask(final int ops) {
        session_.setEventMask(ops);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setEvent(final int op) {
        session_.setEvent(op);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clearEvent(final int op) {
        session_.clearEvent(op);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void close() {
        session_.close();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void close(final CloseMode closeMode) {
        session_.close(closeMode);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Status getStatus() {
        return session_.getStatus();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isOpen() {
        return session_.isOpen();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Timeout getSocketTimeout() {
        return session_.getSocketTimeout();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setSocketTimeout(final Timeout timeout) {
        session_.setSocketTimeout(timeout);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getInitiationTime() {
        return session_.getInitiationTime();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getLastReadTime() {
        return session_.getLastReadTime();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getLastWriteTime() {
        return session_.getLastWriteTime();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getLastEventTime() {
        return session_.getLastEventTime();
    }

    /**
     * {@inheritDoc}
     * This is called by HttpCore at the start of every read event.
     */
    @Override
    public void updateReadTime() {
        dataRead_ = false;
        session_.updateReadTime();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateWriteTime() {
        session_.updateWriteTime();
    }
}
