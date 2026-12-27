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

import org.apache.http.Header;
import org.apache.http.HttpClientConnection;
import org.apache.http.HttpEntity;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.RequestLine;
import org.apache.http.auth.AUTH;
import org.apache.http.entity.BasicHttpEntity;
import org.apache.http.message.BasicHttpEntityEnclosingRequest;
import org.apache.http.message.BasicHttpRequest;
import org.apache.http.message.BasicRequestLine;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpRequestExecutor;
import org.htmlunit.util.StringUtils;

/**
 * {@link HttpRequestExecutor} making sure that a read timeout is not applied twice for https, and that
 * the request line contains the original path and query.
 *
 * <p>HttpClient closes the connection after a timeout. Closing a {@link javax.net.ssl.SSLSocket} waits
 * for the close_notify of the server, limited only by the (same) socket timeout. But this server has already
 * stopped responding, therefore there is no point in waiting for the whole timeout again.</p>
 *
 * <p>HttpClient uses a {@link java.net.URI} and normalizes the path. But the browsers are sending a '%' that is not
 * part of a valid escape sequence and empty path segments without any change.</p>
 *
 * @author Ronald Brill
 */
public class HtmlUnitHttpRequestExecutor extends HttpRequestExecutor {

    /** The name of the {@link HttpContext} attribute for the path and query to be sent. */
    public static final String REQUEST_TARGET = "htmlunit.request-target";

    /** Zero is an infinite timeout. */
    private static final int CLOSE_TIMEOUT = 1;

    /**
     * {@inheritDoc}
     */
    @Override
    protected HttpResponse doSendRequest(final HttpRequest request, final HttpClientConnection conn,
            final HttpContext context) throws IOException, HttpException {
        return super.doSendRequest(replaceTarget(request, (String) context.getAttribute(REQUEST_TARGET)),
                conn, context);
    }

    /**
     * Replaces the path and the query of the request line.
     *
     * @param request the request
     * @param target the path and query or {@code null}
     * @return the given request if there is nothing to replace, otherwise a new one with the same headers and entity
     */
    private static HttpRequest replaceTarget(final HttpRequest request, final String target) {
        final RequestLine line = request.getRequestLine();
        final String uri = line.getUri();
        if (target == null
                || "CONNECT".equalsIgnoreCase(line.getMethod())
                || isDigest(request, AUTH.WWW_AUTH_RESP)
                || isDigest(request, AUTH.PROXY_AUTH_RESP)) {
            return request;
        }

        // the complete url is used for a (http) proxy
        String prefix = "";
        if (!uri.startsWith("/")) {
            final int schemeEnd = uri.indexOf("://");
            if (schemeEnd == -1) {
                return request;
            }
            final int pathStart = uri.indexOf('/', schemeEnd + 3);
            prefix = pathStart == -1 ? uri : uri.substring(0, pathStart);
        }

        final String newUri = prefix + target;
        if (newUri.equals(uri)) {
            return request;
        }

        final RequestLine newLine = new BasicRequestLine(line.getMethod(), newUri, line.getProtocolVersion());
        final HttpRequest result;
        if (request instanceof HttpEntityEnclosingRequest entityRequest) {
            final BasicHttpEntityEnclosingRequest newRequest = new BasicHttpEntityEnclosingRequest(newLine);
            newRequest.setEntity(entityRequest.getEntity());
            result = newRequest;
        }
        else {
            result = new BasicHttpRequest(newLine);
        }
        result.setHeaders(request.getAllHeaders());
        return result;
    }

    /**
     * Returns whether the header contains the response of a digest authentication; this is calculated
     * with the uri of the original request line.
     *
     * @param request the request
     * @param headerName the name of the header
     * @return {@code true} for a digest authentication
     */
    private static boolean isDigest(final HttpRequest request, final String headerName) {
        final Header header = request.getFirstHeader(headerName);
        return header != null && StringUtils.startsWithIgnoreCase(header.getValue(), "digest ");
    }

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
