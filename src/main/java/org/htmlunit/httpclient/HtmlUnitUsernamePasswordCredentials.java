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

import java.util.Objects;

import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;

/**
 * Extension of {@link UsernamePasswordCredentials} to avoid direct references spread around.
 * The authentication schemes of HttpClient (e.g. basic and digest) only support
 * {@link UsernamePasswordCredentials}.
 *
 * @author Ronald Brill
 * @author Lai Quang Duong
 */
public class HtmlUnitUsernamePasswordCredentials extends UsernamePasswordCredentials {

    /**
     * The constructor with the username and password arguments.
     *
     * @param userName the user name
     * @param password the password
     */
    public HtmlUnitUsernamePasswordCredentials(final String userName, final char[] password) {
        super(userName, password);
    }

    @Override
    public int hashCode() {
        return getUserPrincipal().hashCode();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof HtmlUnitUsernamePasswordCredentials that) {
            if (Objects.equals(this.getUserPrincipal(), that.getUserPrincipal())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return getUserPrincipal().toString();
    }
}
