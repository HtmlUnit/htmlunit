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
package org.htmlunit.javascript.host.intl;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Adds and removes the likely subtags of a locale using the data from the
 * Unicode Common Locale Data Repository (CLDR).
 *
 * @author Ronald Brill
 *
 * @see <a href="https://www.unicode.org/reports/tr35/#Likely_Subtags">UTS #35 - Likely Subtags</a>
 */
final class LikelySubtags {

    private static final String RESOURCE = "likelySubtags.properties";
    private static final String UNDEFINED_LANGUAGE = "und";

    /** Loads the data at the first usage. */
    private static final class Data {
        private static final Properties SUBTAGS = load();

        private static Properties load() {
            final Properties properties = new Properties();
            try (InputStream in = LikelySubtags.class.getResourceAsStream(RESOURCE);
                    Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
            return properties;
        }
    }

    /**
     * Private ctor to keep Checkstyle happy.
     */
    private LikelySubtags() {
    }

    /**
     * Adds the missing language, script, and region. Variants and extensions are not changed.
     *
     * @param locale the locale
     * @return the locale with the likely subtags or the unchanged locale if there is no data for the language
     */
    static java.util.Locale maximize(final java.util.Locale locale) {
        final String language = locale.getLanguage().isEmpty() ? UNDEFINED_LANGUAGE : locale.getLanguage();
        final String script = locale.getScript();
        final String region = locale.getCountry();

        if (!UNDEFINED_LANGUAGE.equals(language) && !script.isEmpty() && !region.isEmpty()) {
            return locale;
        }

        String likely = null;
        if (!script.isEmpty() && !region.isEmpty()) {
            likely = Data.SUBTAGS.getProperty(language + '-' + script + '-' + region);
        }
        if (likely == null && !script.isEmpty()) {
            likely = Data.SUBTAGS.getProperty(language + '-' + script);
        }
        if (likely == null && !region.isEmpty()) {
            likely = Data.SUBTAGS.getProperty(language + '-' + region);
        }
        if (likely == null) {
            likely = Data.SUBTAGS.getProperty(language);
        }
        if (likely == null) {
            return locale;
        }

        // always language-script-region
        final String[] subtags = likely.split("-");
        return withSubtags(locale,
                UNDEFINED_LANGUAGE.equals(language) ? subtags[0] : language,
                script.isEmpty() ? subtags[1] : script,
                region.isEmpty() ? subtags[2] : region);
    }

    /**
     * Removes the script and the region if {@link #maximize(java.util.Locale)} adds the same again.
     * Variants and extensions are not changed.
     *
     * @param locale the locale
     * @return the shortest locale with the same likely subtags
     */
    static java.util.Locale minimize(final java.util.Locale locale) {
        final java.util.Locale max = maximize(locale);
        final String language = max.getLanguage();

        java.util.Locale candidate = withSubtags(max, language, "", "");
        if (max.equals(maximize(candidate))) {
            return candidate;
        }
        candidate = withSubtags(max, language, "", max.getCountry());
        if (max.equals(maximize(candidate))) {
            return candidate;
        }
        candidate = withSubtags(max, language, max.getScript(), "");
        if (max.equals(maximize(candidate))) {
            return candidate;
        }
        return max;
    }

    private static java.util.Locale withSubtags(final java.util.Locale locale,
            final String language, final String script, final String region) {
        return new java.util.Locale.Builder()
                .setLocale(locale)
                .setLanguage(language)
                .setScript(script)
                .setRegion(region)
                .build();
    }
}
