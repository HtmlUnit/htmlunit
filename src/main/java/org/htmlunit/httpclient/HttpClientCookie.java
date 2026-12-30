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

import java.time.Instant;
import java.util.Date;

import org.htmlunit.http.Cookie;

/**
 * Wrapper for {@link org.apache.hc.client5.http.cookie.Cookie}.
 *
 * @author Ronald Brill
 */
public class HttpClientCookie extends Cookie {

    private final org.apache.hc.client5.http.cookie.Cookie httpClientCookie_;

    /**
     * Creates a new HtmlUnit cookie from the HttpClient cookie provided.
     * @param clientCookie the HttpClient cookie
     */
    public HttpClientCookie(final org.apache.hc.client5.http.cookie.Cookie clientCookie) {
        // just use this ctor but in fact we will overwrite by setting the httpClient Cookie
        super(clientCookie.getDomain(), clientCookie.getName(),
                clientCookie.getValue(), clientCookie.getPath(),
                toDate(clientCookie.getExpiryInstant()), clientCookie.isSecure(),
                clientCookie.getAttribute("httponly") != null, clientCookie.getAttribute("samesite"));

        httpClientCookie_ = clientCookie;
    }

    /**
     * Returns the underlying HttpClient representation of this cookie.
     *
     * @return the corresponding HttpClient {@link org.apache.hc.client5.http.cookie.Cookie}
     */
    public org.apache.hc.client5.http.cookie.Cookie getHttpClientCookie() {
        return httpClientCookie_;
    }

    private static Date toDate(final Instant instant) {
        return instant == null ? null : Date.from(instant);
    }
}
