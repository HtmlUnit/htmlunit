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

import java.io.IOException;
import java.util.Iterator;

import org.apache.hc.client5.http.auth.AuthExchange;
import org.apache.hc.client5.http.auth.ChallengeType;
import org.apache.hc.client5.http.auth.CredentialsProvider;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.DefaultAuthenticationStrategy;
import org.apache.hc.client5.http.impl.auth.AuthenticationHandler;
import org.apache.hc.client5.http.protocol.HttpClientContext;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.HttpRequest;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.HttpVersion;
import org.apache.hc.core5.http.Method;
import org.apache.hc.core5.http.message.BasicHttpRequest;
import org.apache.hc.core5.http.message.MessageSupport;
import org.htmlunit.HttpHeader;

/**
 * The requests and responses required to open a tunnel through a http(s) proxy ({@code CONNECT}), including
 * the authentication. This does not do any I/O.
 *
 * @author Ronald Brill
 */
public final class HtmlUnitProxyTunnel {

    /** The maximum size of the content of a response that is skipped to reuse the connection. */
    private static final long MAX_CONTENT_LENGTH = 1024 * 1024;

    private final HttpHost proxy_;
    private final HttpHost target_;
    private final String authority_;
    private final String userAgent_;

    private final AuthenticationHandler authenticationHandler_ = new AuthenticationHandler();
    private final AuthExchange authExchange_ = new AuthExchange();
    private final HttpClientContext context_ = HttpClientContext.create();

    /**
     * What to do after a response.
     */
    public enum Result {
        /** The tunnel is open. */
        ESTABLISHED,
        /** Skip the content of the response and send a new request using the same connection. */
        SEND_AGAIN,
        /** Send a new request using a new connection. */
        RECONNECT
    }

    /**
     * Ctor.
     *
     * @param proxy the proxy
     * @param target the server
     * @param authority the encoded host and the port of the server
     * @param userAgent the user agent
     * @param credentialsProvider the credentials for the proxy
     */
    public HtmlUnitProxyTunnel(final HttpHost proxy, final HttpHost target, final String authority,
            final String userAgent, final CredentialsProvider credentialsProvider) {
        proxy_ = proxy;
        target_ = target;
        authority_ = authority;
        userAgent_ = userAgent;

        context_.setCredentialsProvider(credentialsProvider);
        context_.setAuthSchemeRegistry(HtmlUnitAuthSchemes.createRegistry());
        context_.setRequestConfig(RequestConfig.custom()
                .setProxyPreferredAuthSchemes(HtmlUnitAuthSchemes.PREFERRED).build());
    }

    /**
     * Returns the proxy.
     *
     * @return the proxy
     */
    public HttpHost getProxy() {
        return proxy_;
    }

    /**
     * Creates the head of the next request; the headers have the same order as in Chrome.
     *
     * @return the head
     */
    public String createRequest() {
        final HttpRequest request = new BasicHttpRequest(Method.CONNECT, target_, authority_);
        authenticationHandler_.addAuthResponse(proxy_, ChallengeType.PROXY, request, authExchange_, context_);

        final StringBuilder head = new StringBuilder(256)
                .append("CONNECT ").append(authority_).append(" HTTP/1.1\r\n")
                .append("Host: ").append(authority_).append("\r\n")
                .append("Proxy-Connection: keep-alive\r\n")
                .append("User-Agent: ").append(userAgent_).append("\r\n");
        for (final Header header : request.getHeaders(HttpHeaders.PROXY_AUTHORIZATION)) {
            head.append(header.getName()).append(": ").append(header.getValue()).append("\r\n");
        }
        return head.append("\r\n").toString();
    }

    /**
     * Processes the response of the proxy.
     *
     * @param response the response
     * @return what to do next
     * @throws IOException if there is no tunnel
     */
    public Result processResponse(final HttpResponse response) throws IOException {
        final int status = response.getCode();
        if (status >= HttpStatus.SC_OK && status < HttpStatus.SC_REDIRECTION) {
            return Result.ESTABLISHED;
        }

        try {
            if (authenticationHandler_.isChallenged(proxy_, ChallengeType.PROXY, response, authExchange_, context_)
                    && authenticationHandler_.handleResponse(proxy_, ChallengeType.PROXY, response,
                            DefaultAuthenticationStrategy.INSTANCE, authExchange_, context_)) {
                return getContentLength(response) == -1 ? Result.RECONNECT : Result.SEND_AGAIN;
            }
        }
        catch (final HttpException e) {
            throw new IOException("The authentication for the proxy '" + proxy_ + "' failed.", e);
        }
        throw new IOException("The proxy '" + proxy_ + "' does not open a tunnel to '" + authority_
                                + "': " + status + " " + response.getReasonPhrase());
    }

    /**
     * Returns the length of the content.
     *
     * @param response the response
     * @return the length or -1 if the connection can't be used for another request
     */
    public static long getContentLength(final HttpResponse response) {
        if (response.getVersion() != null && response.getVersion().lessEquals(HttpVersion.HTTP_1_0)
                || hasCloseToken(response, HttpHeader.CONNECTION) || hasCloseToken(response, "Proxy-Connection")
                || response.containsHeader("Transfer-Encoding")) {
            return -1;
        }

        final Header[] headers = response.getHeaders(HttpHeader.CONTENT_LENGTH);
        if (headers.length != 1) {
            return -1;
        }
        try {
            final long length = Long.parseLong(headers[0].getValue().trim());
            return length < 0 || length > MAX_CONTENT_LENGTH ? -1 : length;
        }
        catch (final NumberFormatException e) {
            return -1;
        }
    }

    private static boolean hasCloseToken(final HttpResponse response, final String name) {
        for (final Iterator<String> tokens = MessageSupport.iterateTokens(response, name); tokens.hasNext();) {
            if ("close".equalsIgnoreCase(tokens.next())) {
                return true;
            }
        }
        return false;
    }
}
