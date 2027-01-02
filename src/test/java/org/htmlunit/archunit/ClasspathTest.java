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
package org.htmlunit.archunit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URL;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Makes sure that some libraries do not come back as (transitive) dependency.
 *
 * @author Ronald Brill
 */
public class ClasspathTest {

    /**
     * The classes of the package org.w3c.dom are part of the JDK; a second version
     * (e.g. xml-apis) is not possible if the module path is used (issue #437).
     *
     * @throws Exception if the test fails
     */
    @Test
    public void onlyOneW3cDom() throws Exception {
        final List<URL> urls = find("org/w3c/dom/Node.class");
        assertEquals(1, urls.size(), urls.toString());
        assertEquals("jrt", urls.get(0).getProtocol(), urls.toString());
    }

    /**
     * HttpClient 4 and HttpCore 4 have open CVEs (issue #1159).
     *
     * @throws Exception if the test fails
     */
    @Test
    public void noHttpClient4() throws Exception {
        List<URL> urls = find("org/apache/http/client/HttpClient.class");
        assertTrue(urls.isEmpty(), urls.toString());

        urls = find("org/apache/http/HttpEntity.class");
        assertTrue(urls.isEmpty(), urls.toString());
    }

    private static List<URL> find(final String resource) throws Exception {
        return Collections.list(ClasspathTest.class.getClassLoader().getResources(resource));
    }
}
