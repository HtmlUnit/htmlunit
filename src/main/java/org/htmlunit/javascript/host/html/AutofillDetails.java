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
package org.htmlunit.javascript.host.html;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Normalizes the value of the {@code autocomplete} attribute of the form controls.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/form-control-infrastructure.html#autofill">HTML Standard</a>
 */
final class AutofillDetails {

    private static final Set<String> CONTACT_TYPES = Set.of("home", "work", "mobile", "fax", "pager");

    /** The fields allowed with a contact type. */
    private static final Set<String> CONTACT_FIELDS = Set.of(
            "tel", "tel-country-code", "tel-national", "tel-area-code", "tel-local", "tel-local-prefix",
            "tel-local-suffix", "tel-extension", "email", "impp");

    private static final Set<String> FIELDS = Set.of(
            "name", "honorific-prefix", "given-name", "additional-name", "family-name", "honorific-suffix",
            "nickname", "username", "new-password", "current-password", "one-time-code", "organization-title",
            "organization", "street-address", "address-line1", "address-line2", "address-line3",
            "address-level4", "address-level3", "address-level2", "address-level1", "country", "country-name",
            "postal-code", "cc-name", "cc-given-name", "cc-additional-name", "cc-family-name", "cc-number",
            "cc-exp", "cc-exp-month", "cc-exp-year", "cc-csc", "cc-type", "transaction-currency",
            "transaction-amount", "language", "bday", "bday-day", "bday-month", "bday-year", "sex", "url", "photo");

    /**
     * Private to avoid instantiation.
     */
    private AutofillDetails() {
        // util class
    }

    /**
     * Normalizes the value.
     *
     * @param value the value of the attribute
     * @return the normalized value or an empty string if the value is not valid
     */
    static String normalize(final String value) {
        final String[] parts = value.toLowerCase(Locale.ROOT).trim().split("[ \\t\\n\\f\\r]+");
        final List<String> tokens = new ArrayList<>(Arrays.asList(parts));
        final String normalized = String.join(" ", tokens);

        if (tokens.size() == 1 && ("on".equals(normalized) || "off".equals(normalized))) {
            return normalized;
        }

        // checked from the end, everything in front of the field name is optional
        if (tokens.size() > 1 && "webauthn".equals(tokens.get(tokens.size() - 1))) {
            tokens.remove(tokens.size() - 1);
        }

        final String field = tokens.remove(tokens.size() - 1);
        if (CONTACT_FIELDS.contains(field)) {
            if (!tokens.isEmpty() && CONTACT_TYPES.contains(tokens.get(tokens.size() - 1))) {
                tokens.remove(tokens.size() - 1);
            }
        }
        else if (!FIELDS.contains(field)) {
            return "";
        }

        if (!tokens.isEmpty()
                && ("shipping".equals(tokens.get(tokens.size() - 1))
                        || "billing".equals(tokens.get(tokens.size() - 1)))) {
            tokens.remove(tokens.size() - 1);
        }
        if (!tokens.isEmpty() && tokens.get(tokens.size() - 1).startsWith("section-")) {
            tokens.remove(tokens.size() - 1);
        }
        return tokens.isEmpty() ? normalized : "";
    }
}
