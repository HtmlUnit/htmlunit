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
package org.htmlunit.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.htmlunit.HttpHeader;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.htmlunit.WebResponseData;
import org.htmlunit.util.mocks.WebResponseMock;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link HeaderUtils}.
 *
 * @author Ronald Brill
 */
public class HeaderUtilsTest {

    /**
     * Creates a response with the given {@code Cache-Control} header.
     *
     * @param cacheControl the value of the header or {@code null} for a response without this header
     * @return the response
     */
    private static WebResponse response(final String cacheControl) {
        final Map<String, String> headers = new HashMap<>();
        if (cacheControl != null) {
            headers.put(HttpHeader.CACHE_CONTROL, cacheControl);
        }
        return new WebResponseMock(null, headers);
    }

    /**
     * Test {@code max-age}: a simple value.
     */
    @Test
    public void maxAge() {
        assertEquals(600, HeaderUtils.maxAge(response("max-age=600")));
    }

    /**
     * Test {@code max-age}: zero.
     */
    @Test
    public void maxAgeZero() {
        assertEquals(0, HeaderUtils.maxAge(response("max-age=0")));
    }

    /**
     * Test {@code max-age}: more directives before and after.
     */
    @Test
    public void maxAgeMoreDirectives() {
        assertEquals(600, HeaderUtils.maxAge(response("public, max-age=600, must-revalidate")));
    }

    /**
     * Test {@code max-age}: no header at all.
     */
    @Test
    public void maxAgeNoHeader() {
        assertEquals(0, HeaderUtils.maxAge(response(null)));
    }

    /**
     * Test {@code max-age}: the header has only other directives.
     */
    @Test
    public void maxAgeMissing() {
        assertEquals(0, HeaderUtils.maxAge(response("public, s-maxage=600")));
    }

    /**
     * Test {@code max-age}: the directive has no value.
     */
    @Test
    public void maxAgeNoValue() {
        assertEquals(0, HeaderUtils.maxAge(response("max-age")));
    }

    /**
     * Test {@code max-age}: the value is not a number.
     */
    @Test
    public void maxAgeInvalid() {
        assertEquals(0, HeaderUtils.maxAge(response("max-age=abc")));
    }

    /**
     * Test {@code max-age}: negative values are not valid.
     */
    @Test
    public void maxAgeNegative() {
        assertEquals(0, HeaderUtils.maxAge(response("max-age=-1")));
    }

    /**
     * Test {@code max-age}: one second below the limit.
     */
    @Test
    public void maxAgeBelowLimit() {
        assertEquals(2_147_483_647L, HeaderUtils.maxAge(response("max-age=2147483647")));
    }

    /**
     * Test {@code max-age}: exactly the limit.
     */
    @Test
    public void maxAgeLimit() {
        assertEquals(2_147_483_648L, HeaderUtils.maxAge(response("max-age=2147483648")));
    }

    /**
     * Test {@code max-age}: one second above the limit.
     */
    @Test
    public void maxAgeAboveLimit() {
        assertEquals(2_147_483_648L, HeaderUtils.maxAge(response("max-age=2147483649")));
    }

    /**
     * Test {@code max-age}: this fits into a long, but not if converted into milliseconds.
     */
    @Test
    public void maxAgeTooLargeForMillis() {
        assertEquals(2_147_483_648L, HeaderUtils.maxAge(response("max-age=9999999999999999")));
    }

    /**
     * Test {@code max-age}: this does not fit into a long.
     */
    @Test
    public void maxAgeTooLargeForLong() {
        assertEquals(2_147_483_648L, HeaderUtils.maxAge(response("max-age=99999999999999999999")));
    }

    /**
     * Test {@code s-maxage}: a simple value.
     */
    @Test
    public void sMaxage() {
        assertEquals(600, HeaderUtils.sMaxage(response("s-maxage=600")));
    }

    /**
     * Test {@code s-maxage}: zero.
     */
    @Test
    public void sMaxageZero() {
        assertEquals(0, HeaderUtils.sMaxage(response("s-maxage=0")));
    }

    /**
     * Test {@code s-maxage}: more directives before and after.
     */
    @Test
    public void sMaxageMoreDirectives() {
        assertEquals(600, HeaderUtils.sMaxage(response("public, s-maxage=600, must-revalidate")));
    }

    /**
     * Test {@code s-maxage}: no header at all.
     */
    @Test
    public void sMaxageNoHeader() {
        assertEquals(0, HeaderUtils.sMaxage(response(null)));
    }

    /**
     * Test {@code s-maxage}: the header has only other directives.
     */
    @Test
    public void sMaxageMissing() {
        assertEquals(0, HeaderUtils.sMaxage(response("public, max-age=600")));
    }

    /**
     * Test {@code s-maxage}: the directive has no value.
     */
    @Test
    public void sMaxageNoValue() {
        assertEquals(0, HeaderUtils.sMaxage(response("s-maxage")));
    }

    /**
     * Test {@code s-maxage}: the value is not a number.
     */
    @Test
    public void sMaxageInvalid() {
        assertEquals(0, HeaderUtils.sMaxage(response("s-maxage=abc")));
    }

    /**
     * Test {@code s-maxage}: negative values are not valid.
     */
    @Test
    public void sMaxageNegative() {
        assertEquals(0, HeaderUtils.sMaxage(response("s-maxage=-1")));
    }

    /**
     * Test {@code s-maxage}: one second below the limit.
     */
    @Test
    public void sMaxageBelowLimit() {
        assertEquals(2_147_483_647L, HeaderUtils.sMaxage(response("s-maxage=2147483647")));
    }

    /**
     * Test {@code s-maxage}: exactly the limit.
     */
    @Test
    public void sMaxageLimit() {
        assertEquals(2_147_483_648L, HeaderUtils.sMaxage(response("s-maxage=2147483648")));
    }

    /**
     * Test {@code s-maxage}: one second above the limit.
     */
    @Test
    public void sMaxageAboveLimit() {
        assertEquals(2_147_483_648L, HeaderUtils.sMaxage(response("s-maxage=2147483649")));
    }

    /**
     * Test {@code s-maxage}: this fits into a long, but not if converted into milliseconds.
     */
    @Test
    public void sMaxageTooLargeForMillis() {
        assertEquals(2_147_483_648L, HeaderUtils.sMaxage(response("s-maxage=9999999999999999")));
    }

    /**
     * Test {@code s-maxage}: this does not fit into a long.
     */
    @Test
    public void sMaxageTooLargeForLong() {
        assertEquals(2_147_483_648L, HeaderUtils.sMaxage(response("s-maxage=99999999999999999999")));
    }

    /**
     * Test {@code max-age}: both directives.
     */
    @Test
    public void maxAgeAndSMaxage() {
        assertEquals(600, HeaderUtils.maxAge(response("s-maxage=10, max-age=600")));
    }

    /**
     * Test {@code s-maxage}: both directives.
     */
    @Test
    public void sMaxageAndMaxAge() {
        assertEquals(10, HeaderUtils.sMaxage(response("s-maxage=10, max-age=600")));
    }

    /**
     * Test {@code max-age}: the name is case insensitive.
     */
    @Test
    public void maxAgeUpperCase() {
        assertEquals(600, HeaderUtils.maxAge(response("MAX-AGE=600")));
    }

    /**
     * Test {@code max-age}: the name is case insensitive.
     */
    @Test
    public void maxAgeMixedCase() {
        assertEquals(600, HeaderUtils.maxAge(response("Max-Age=600")));
    }

    /**
     * Test {@code max-age}: the value is quoted.
     */
    @Test
    public void maxAgeQuoted() {
        assertEquals(600, HeaderUtils.maxAge(response("max-age=\"600\"")));
    }

    /**
     * Test {@code max-age}: the value is quoted and there are more directives.
     */
    @Test
    public void maxAgeQuotedMoreDirectives() {
        assertEquals(600, HeaderUtils.maxAge(response("public, max-age=\"600\", must-revalidate")));
    }

    /**
     * Test {@code max-age}: the quoted value is empty.
     */
    @Test
    public void maxAgeQuotedEmpty() {
        assertEquals(0, HeaderUtils.maxAge(response("max-age=\"\"")));
    }

    /**
     * Test {@code max-age}: the quoted value is limited also.
     */
    @Test
    public void maxAgeQuotedTooLarge() {
        assertEquals(2_147_483_648L, HeaderUtils.maxAge(response("max-age=\"99999999999999999999\"")));
    }

    /**
     * Test {@code s-maxage}: the name is case insensitive.
     */
    @Test
    public void sMaxageUpperCase() {
        assertEquals(600, HeaderUtils.sMaxage(response("S-MAXAGE=600")));
    }

    /**
     * Test {@code s-maxage}: the name is case insensitive.
     */
    @Test
    public void sMaxageMixedCase() {
        assertEquals(600, HeaderUtils.sMaxage(response("S-MaxAge=600")));
    }

    /**
     * Test {@code s-maxage}: the value is quoted.
     */
    @Test
    public void sMaxageQuoted() {
        assertEquals(600, HeaderUtils.sMaxage(response("s-maxage=\"600\"")));
    }

    /**
     * Test {@code s-maxage}: the value is quoted and there are more directives.
     */
    @Test
    public void sMaxageQuotedMoreDirectives() {
        assertEquals(600, HeaderUtils.sMaxage(response("public, s-maxage=\"600\", must-revalidate")));
    }

    /**
     * Test {@code s-maxage}: the quoted value is empty.
     */
    @Test
    public void sMaxageQuotedEmpty() {
        assertEquals(0, HeaderUtils.sMaxage(response("s-maxage=\"\"")));
    }

    /**
     * Test {@code s-maxage}: the quoted value is limited also.
     */
    @Test
    public void sMaxageQuotedTooLarge() {
        assertEquals(2_147_483_648L, HeaderUtils.sMaxage(response("s-maxage=\"99999999999999999999\"")));
    }

    /**
     * The names of the directives have to match.
     */
    @Test
    public void containsOtherName() {
        final WebResponse response = responseWith("Cache-Control", "x-no-store, x-no-cache, x-max-age=4");
        assertFalse(HeaderUtils.containsNoStore(response));
        assertFalse(HeaderUtils.containsNoCache(response));
        assertFalse(HeaderUtils.containsMaxAge(response));
        assertEquals(0, HeaderUtils.maxAge(response));
    }

    /**
     * There can be more than one header.
     */
    @Test
    public void moreHeaders() {
        final WebResponse response = responseWith("Cache-Control", "public", "cache-control", "no-cache, max-age=4");
        assertTrue(HeaderUtils.containsPublic(response));
        assertTrue(HeaderUtils.containsNoCache(response));
        assertEquals(4, HeaderUtils.maxAge(response));
    }

    /**
     * The first one is used.
     */
    @Test
    public void maxAgeTwice() {
        assertEquals(4, HeaderUtils.maxAge(responseWith("Cache-Control", "max-age=4, max-age=8")));
    }

    /**
     * A directive is not found inside of a quoted value.
     */
    @Test
    public void quotedValue() {
        final WebResponse response = responseWith("Cache-Control", "private=\"a, no-store\", max-age=4");
        assertTrue(HeaderUtils.containsPrivate(response));
        assertFalse(HeaderUtils.containsNoStore(response));
        assertEquals(4, HeaderUtils.maxAge(response));
    }

    /**
     * Test for {@link HeaderUtils#containsMustRevalidate(WebResponse)}.
     */
    @Test
    public void containsMustRevalidate() {
        assertTrue(HeaderUtils.containsMustRevalidate(responseWith("Cache-Control", "public, Must-Revalidate")));
        assertFalse(HeaderUtils.containsMustRevalidate(responseWith("Cache-Control", "proxy-revalidate")));
        assertFalse(HeaderUtils.containsMustRevalidate(responseWith()));
    }

    /**
     * Test for {@link HeaderUtils#age(WebResponse)}.
     */
    @Test
    public void age() {
        assertEquals(17, HeaderUtils.age(responseWith("Age", "17")));
        assertEquals(0, HeaderUtils.age(responseWith()));
        assertEquals(0, HeaderUtils.age(responseWith("Age", "-17")));
        assertEquals(0, HeaderUtils.age(responseWith("Age", "old")));
        assertEquals(2147483648L, HeaderUtils.age(responseWith("Age", "99999999999999999999")));
    }

    /**
     * Test for {@link HeaderUtils#getHeaderTokens(WebResponse, String)}.
     */
    @Test
    public void getHeaderTokens() {
        assertEquals(List.of(), HeaderUtils.getHeaderTokens(responseWith(), "Vary"));
        assertEquals(List.of(), HeaderUtils.getHeaderTokens(responseWith("Vary", " , "), "Vary"));
        assertEquals(List.of("Accept", "Origin", "*"),
                HeaderUtils.getHeaderTokens(responseWith("vary", "Accept,, Origin ", "Vary", "*"), "Vary"));
        assertEquals(List.of("a=\"b, c\"", "d"),
                HeaderUtils.getHeaderTokens(responseWith("X-Test", "a=\"b, c\", d"), "X-Test"));
    }

    private static WebResponse responseWith(final String... namesAndValues) {
        final List<NameValuePair> headers = new ArrayList<>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            headers.add(new NameValuePair(namesAndValues[i], namesAndValues[i + 1]));
        }
        return new WebResponse(new WebResponseData(new byte[0], 200, "OK", headers), (WebRequest) null, 0);
    }
}
