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

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;

import org.apache.http.HttpClientConnection;
import org.apache.http.HttpEntity;
import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.entity.BasicHttpEntity;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpRequestExecutor;

/**
 * {@link HttpRequestExecutor} making sure that a read timeout is not applied twice for https.
 *
 * <p>HttpClient closes the connection after a timeout. Closing a {@link javax.net.ssl.SSLSocket} waits
 * for the close_notify of the server, limited only by the (same) socket timeout. But this server has already
 * stopped responding, therefore there is no point in waiting for the whole timeout again.</p>
 *
 * @author Ronald Brill
 */
public class HtmlUnitHttpRequestExecutor extends HttpRequestExecutor {

    /** Zero is an infinite timeout. */
    private static final int CLOSE_TIMEOUT = 1;

    /**
     * {@inheritDoc}
     */
    @Override
    protected HttpResponse doReceiveResponse(final HttpRequest request, final HttpClientConnection conn,
            final HttpContext context) throws HttpException, IOException {
        final HttpResponse response;
        try {
            response = super.doReceiveResponse(request, conn, context);
        }
        catch (final SocketTimeoutException e) {
            conn.setSocketTimeout(CLOSE_TIMEOUT);
            throw e;
        }

        // the body is read later
        final HttpEntity entity = response.getEntity();
        if (entity instanceof BasicHttpEntity basicEntity && basicEntity.getContent() != null) {
            basicEntity.setContent(new TimeoutAwareInputStream(basicEntity.getContent(), conn));
        }
        return response;
    }

    private static final class TimeoutAwareInputStream extends FilterInputStream {
        private final HttpClientConnection connection_;

        TimeoutAwareInputStream(final InputStream in, final HttpClientConnection connection) {
            super(in);
            connection_ = connection;
        }

        @Override
        public int read() throws IOException {
            try {
                return super.read();
            }
            catch (final SocketTimeoutException e) {
                connection_.setSocketTimeout(CLOSE_TIMEOUT);
                throw e;
            }
        }

        @Override
        public int read(final byte[] b, final int off, final int len) throws IOException {
            try {
                return super.read(b, off, len);
            }
            catch (final SocketTimeoutException e) {
                connection_.setSocketTimeout(CLOSE_TIMEOUT);
                throw e;
            }
        }
    }
}
