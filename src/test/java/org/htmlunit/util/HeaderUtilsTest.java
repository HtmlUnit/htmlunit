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
package org.htmlunit.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.htmlunit.HttpHeader;
import org.htmlunit.WebResponse;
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
}
