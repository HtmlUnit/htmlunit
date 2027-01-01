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
package org.htmlunit;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ProxyConfig}.
 *
 * @author Ronald Brill
 */
public class ProxyConfigTest extends SimpleWebTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void scheme() throws Exception {
        final ProxyConfig proxyConfig = new ProxyConfig("proxy", 8080, null);
        proxyConfig.setProxyScheme("https");
        assertEquals("https", proxyConfig.getProxyScheme());
        assertEquals(8080, proxyConfig.getProxyPort());

        final MockWebConnection connection = new MockWebConnection();
        connection.setDefaultResponse(DOCTYPE_HTML + "<html></html>");
        getWebClient().setWebConnection(connection);
        getWebClient().getOptions().setProxyConfig(proxyConfig);
        getWebClient().getPage(URL_FIRST);
        assertEquals("https", connection.getLastWebRequest().getProxyScheme());
        assertEquals(8080, connection.getLastWebRequest().getProxyPort());
    }

    /**
     * The old method with the wrong name.
     */
    @Test
    @SuppressWarnings("deprecation")
    public void schemeDeprecated() {
        final ProxyConfig proxyConfig = new ProxyConfig("proxy", 8080, null);
        proxyConfig.setProxyPort("https");
        assertEquals("https", proxyConfig.getProxyScheme());
        assertEquals(8080, proxyConfig.getProxyPort());
    }
}
