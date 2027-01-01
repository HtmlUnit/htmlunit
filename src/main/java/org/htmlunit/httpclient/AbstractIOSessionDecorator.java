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
import java.util.concurrent.locks.Lock;

import org.apache.hc.core5.io.CloseMode;
import org.apache.hc.core5.reactor.Command;
import org.apache.hc.core5.reactor.IOEventHandler;
import org.apache.hc.core5.reactor.IOSession;
import org.apache.hc.core5.util.Timeout;

/**
 * Base class for an {@link IOSession} on top of a different one; everything is forwarded.
 *
 * @author Ronald Brill
 */
abstract class AbstractIOSessionDecorator implements IOSession {

    /** The decorated session. */
    private volatile IOSession session_;

    AbstractIOSessionDecorator(final IOSession session) {
        session_ = session;
    }

    /**
     * Replaces the decorated session.
     *
     * @param session the new session
     */
    protected void setSession(final IOSession session) {
        session_ = session;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int read(final ByteBuffer dst) throws IOException {
        return session_.read(dst);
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
     */
    @Override
    public void updateReadTime() {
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
