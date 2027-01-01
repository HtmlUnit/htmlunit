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

import java.io.IOException;
import java.io.Serializable;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.NoRouteToHostException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * The proxy used for a request, selected by the {@link ProxyConfig}, the proxy auto-config script, or the
 * system properties.
 *
 * @param host the host or {@code null} for a direct connection
 * @param port the port
 * @param scheme the scheme (http/https) used to connect to the proxy itself; {@code null} defaults to http
 * @param socks whether this is a SOCKS proxy
 *
 * @author Ronald Brill
 */
public record ProxyServer(String host, int port, String scheme, boolean socks) implements Serializable {

    /** No proxy. */
    public static final ProxyServer DIRECT = new ProxyServer(null, 0, null, false);

    /**
     * Returns all the supported entries of the result of {@code FindProxyForURL()}. The browsers are using a direct
     * connection if all the entries are unknown; we do not, nobody likes to bypass the proxy by accident.
     *
     * @param value the result, a list of entries separated by semicolons
     * @return the proxies, at least one
     * @throws IOException if there are only unsupported entries
     */
    static List<ProxyServer> parse(final String value) throws IOException {
        // null and undefined are already converted to a string
        if (value.isBlank() || "null".equals(value) || "undefined".equals(value)) {
            return List.of(DIRECT);
        }

        final List<ProxyServer> proxies = new ArrayList<>();

        for (final String entry : value.split(";")) {
            if (!entry.isBlank()) {
                final ProxyServer result = parseEntry(entry.trim());
                if (result != null) {
                    proxies.add(result);
                }
            }
        }
        if (proxies.isEmpty()) {
            throw new IOException("Proxy Auto-Config: no supported proxy found in '" + value + "'");
        }
        return proxies;
    }

    /**
     * Returns whether there is no proxy.
     *
     * @return {@code true} for a direct connection
     */
    public boolean isDirect() {
        return host == null;
    }

    /**
     * Sets the proxy of the request.
     *
     * @param webRequest the request
     */
    void applyTo(final WebRequest webRequest) {
        webRequest.setProxyHost(host);
        webRequest.setProxyPort(port);
        webRequest.setProxyScheme(scheme);
        webRequest.setSocksProxy(socks);
    }

    @Override
    public String toString() {
        return isDirect() ? "DIRECT" : host + ":" + port;
    }

    /**
     * Returns whether the request failed because there was no connection to this proxy. In this case nothing was sent
     * so far and it is safe to use a different proxy, regardless of the method of the request.
     *
     * @param failure the reason of the failed request
     * @return {@code true} if the proxy is not available
     */
    public boolean isUnavailable(final IOException failure) {
        if (isDirect()) {
            return false;
        }
        if (failure instanceof ConnectException || failure instanceof NoRouteToHostException) {
            return true;
        }
        if (socks) {
            // the name of the target host is resolved by us also; a timeout might be caused by the target host
            return failure instanceof UnknownHostException && new InetSocketAddress(host, port).isUnresolved();
        }
        return failure instanceof UnknownHostException || HttpWebConnection.isConnectTimeout(failure);
    }

    /**
     * Parses a single entry.
     *
     * @param entry the entry, e.g. 'PROXY host:8080'
     * @return the proxy or {@code null} if the entry is not supported or not valid
     */
    private static ProxyServer parseEntry(final String entry) {
        final String[] parts = entry.split("\\s+");
        final String type = parts[0].toUpperCase(Locale.ROOT);
        if (parts.length == 1) {
            return "DIRECT".equals(type) ? DIRECT : null;
        }
        if (parts.length > 2) {
            return null;
        }

        return switch (type) {
            case "PROXY", "HTTP" -> parseAddress(parts[1], 80, null, false);
            case "HTTPS" -> parseAddress(parts[1], 443, "https", false);
            case "SOCKS", "SOCKS5" -> parseAddress(parts[1], 1080, null, true);
            default -> null;
        };
    }

    /**
     * Parses the address of the proxy.
     *
     * @param address the host (IPv6 addresses in brackets) and the optional port
     * @param defaultPort the port to use if there is none
     * @param scheme the scheme of the proxy
     * @param socks whether this is a SOCKS proxy
     * @return the proxy or {@code null} if the address is not valid
     */
    private static ProxyServer parseAddress(final String address, final int defaultPort,
            final String scheme, final boolean socks) {
        String host = address;
        int port = defaultPort;

        final int colon = address.lastIndexOf(':');
        if (colon > address.lastIndexOf(']')) {
            host = address.substring(0, colon);
            try {
                port = Integer.parseInt(address.substring(colon + 1));
            }
            catch (final NumberFormatException e) {
                return null;
            }
        }

        if (host.startsWith("[") && host.endsWith("]")) {
            host = host.substring(1, host.length() - 1);
        }
        if (host.isEmpty() || port < 1 || port > 65_535) {
            return null;
        }
        return new ProxyServer(host, port, scheme, socks);
    }
}
