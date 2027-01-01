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
package org.htmlunit;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.htmlunit.util.UrlUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link WebClient#selectProxies(URL)}.
 *
 * @author Ronald Brill
 */
public class WebClientSelectProxiesTest extends SimpleWebTestCase {

    private static final List<ProxyServer> DIRECT = List.of(ProxyServer.DIRECT);

    /** All the properties used by the default selector; the tests have to be independent of the environment. */
    private static final List<String> PROPERTIES = List.of("http.proxyHost", "http.proxyPort",
            "https.proxyHost", "https.proxyPort", "http.nonProxyHosts", "socksProxyHost", "socksProxyPort");

    private static List<ProxyServer> proxy(final String host, final int port, final boolean socks) {
        return List.of(new ProxyServer(host, port, null, socks));
    }

    private void assertProxies(final List<ProxyServer> expected, final String url) throws Exception {
        assertEquals(expected, getWebClient().selectProxies(UrlUtils.toUrlUnsafe(url)));
    }

    private void assertSystemProxy(final List<ProxyServer> expected, final String url,
            final String... properties) throws Exception {
        final Map<String, String> oldProperties = new HashMap<>();
        for (final String name : PROPERTIES) {
            oldProperties.put(name, System.clearProperty(name));
        }
        for (int i = 0; i < properties.length; i += 2) {
            System.setProperty(properties[i], properties[i + 1]);
        }
        try {
            getWebClient().getOptions().setUseSystemProxyProperties(true);
            assertProxies(expected, url);
        }
        finally {
            oldProperties.forEach((key, value) -> {
                if (value == null) {
                    System.clearProperty(key);
                }
                else {
                    System.setProperty(key, value);
                }
            });
        }
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void noProxyHttp() throws Exception {
        assertProxies(DIRECT, "http://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void configHttp() throws Exception {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("proxy", 8080, null));
        assertProxies(proxy("proxy", 8080, false), "http://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void noProxyHttps() throws Exception {
        assertProxies(DIRECT, "https://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void configHttps() throws Exception {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("proxy", 8080, null));
        assertProxies(proxy("proxy", 8080, false), "https://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void noProxyWs() throws Exception {
        assertProxies(DIRECT, "ws://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void configWs() throws Exception {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("proxy", 8080, null));
        assertProxies(proxy("proxy", 8080, false), "ws://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void noProxyWss() throws Exception {
        assertProxies(DIRECT, "wss://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void configWss() throws Exception {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("proxy", 8080, null));
        assertProxies(proxy("proxy", 8080, false), "wss://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void configScheme() throws Exception {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("proxy", 8080, "https"));
        assertProxies(List.of(new ProxyServer("proxy", 8080, "https", false)), "wss://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void configSocks() throws Exception {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("proxy", 1080, null, true));
        assertProxies(proxy("proxy", 1080, true), "wss://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void configBypass() throws Exception {
        getWebClient().getOptions().setProxyConfig(new ProxyConfig("proxy", 8080, null));
        getWebClient().getOptions().getProxyConfig().addHostsToProxyBypass("example");
        assertProxies(DIRECT, "wss://www.example.com/");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemHttp() throws Exception {
        assertSystemProxy(proxy("httpProxy", 8081, false), "http://www.example.com/",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081",
                "https.proxyHost", "httpsProxy", "https.proxyPort", "8082");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemHttps() throws Exception {
        assertSystemProxy(proxy("httpsProxy", 8082, false), "https://www.example.com/",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081",
                "https.proxyHost", "httpsProxy", "https.proxyPort", "8082");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemWs() throws Exception {
        assertSystemProxy(proxy("httpsProxy", 8082, false), "ws://www.example.com/",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081",
                "https.proxyHost", "httpsProxy", "https.proxyPort", "8082");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemWss() throws Exception {
        assertSystemProxy(proxy("httpsProxy", 8082, false), "wss://www.example.com/",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081",
                "https.proxyHost", "httpsProxy", "https.proxyPort", "8082");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemWsHttpProxyOnly() throws Exception {
        assertSystemProxy(proxy("httpProxy", 8081, false), "ws://www.example.com/",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemWssHttpProxyOnly() throws Exception {
        assertSystemProxy(proxy("httpProxy", 8081, false), "wss://www.example.com/",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemHttpsHttpProxyOnly() throws Exception {
        assertSystemProxy(DIRECT, "https://www.example.com/",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemWsNonProxyHosts() throws Exception {
        assertSystemProxy(DIRECT, "ws://www.example.com/",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081",
                "https.proxyHost", "httpsProxy", "https.proxyPort", "8082",
                "http.nonProxyHosts", "*.example.com");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemWsSocks() throws Exception {
        assertSystemProxy(proxy("socksProxy", 1080, true), "ws://www.example.com/",
                "socksProxyHost", "socksProxy");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    public void systemWsQuery() throws Exception {
        assertSystemProxy(proxy("httpsProxy", 8082, false), "ws://www.example.com/chat?a=%C3%A4&b=c",
                "http.proxyHost", "httpProxy", "http.proxyPort", "8081",
                "https.proxyHost", "httpsProxy", "https.proxyPort", "8082");
    }
}
