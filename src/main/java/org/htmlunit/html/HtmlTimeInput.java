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
package org.htmlunit.html;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.Locale;
import java.util.Map;

import org.htmlunit.BrowserVersion;
import org.htmlunit.SgmlPage;
import org.htmlunit.util.StringUtils;

/**
 * Wrapper for the HTML element "input" where type is "time".
 *
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Anton Demydenko
 * @author Ronald Brill
 */
public class HtmlTimeInput extends HtmlSelectableTextInput implements LabelableElement {

    /** A valid time string of the HTML spec, for example 14:30 or 14:30:15.123. */
    private static final DateTimeFormatter TIME_FORMATTER_ =
            new DateTimeFormatterBuilder()
                    .appendPattern("HH:mm")
                    .optionalStart()
                    .appendPattern(":ss")
                    .optionalStart()
                    .appendFraction(ChronoField.NANO_OF_SECOND, 1, 3, true)
                    .toFormatter(Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT);

    /** The text typed by the user, for example 0230PM. */
    private static final DateTimeFormatter INPUT_FORMATTER_ =
            new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("hh[:]mm[a]")
                    .parseDefaulting(ChronoField.SECOND_OF_MINUTE, 0)
                    .parseDefaulting(ChronoField.AMPM_OF_DAY, 0)
                    .toFormatter(Locale.US);
    private static final DateTimeFormatter OUTPUT_FORMATTER_ = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Creates an instance.
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the page that contains this element
     * @param attributes the initial attributes
     */
    HtmlTimeInput(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setDefaultChecked(final boolean defaultChecked) {
        // Empty.
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getValue() {
        final String raw = getRawValue();
        if (StringUtils.isBlank(raw)) {
            return "";
        }

        if (parse(raw, TIME_FORMATTER_) != null) {
            return raw;
        }

        final LocalTime typedTime = parse(raw.trim(), INPUT_FORMATTER_);
        if (typedTime != null) {
            return OUTPUT_FORMATTER_.format(typedTime);
        }
        return "";
    }

    private static LocalTime parse(final String time, final DateTimeFormatter formatter) {
        try {
            return LocalTime.parse(time, formatter);
        }
        catch (final DateTimeParseException ignored) {
            return null;
        }
    }

    private static LocalTime parse(final String time) {
        final LocalTime localTime = parse(time, TIME_FORMATTER_);
        return localTime == null ? parse(time, INPUT_FORMATTER_) : localTime;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isValid() {
        return super.isValid() && isInRange();
    }

    /**
     * Returns if the value is in the range defined by the min and max attributes. A time is periodic;
     * if max is before min, the range spans midnight (for example 21:00 to 06:00). Refer to the
     * <a href="https://html.spec.whatwg.org/multipage/input.html#has-a-reversed-range">HTML</a>
     * documentation for details.
     *
     * @return if the value is in the range
     */
    private boolean isInRange() {
        final LocalTime min = parse(getMin());
        final LocalTime max = parse(getMax());
        if (min == null && max == null) {
            return true;
        }

        final LocalTime time = parse(getRawValue());
        if (time == null) {
            return true;
        }

        final boolean minValid = min == null || !time.isBefore(min);
        final boolean maxValid = max == null || !time.isAfter(max);
        if (min != null && max != null && max.isBefore(min)) {
            return minValid || maxValid;
        }
        return minValid && maxValid;
    }

    @Override
    protected void adjustValueAfterTypeChange(final HtmlInput oldInput, final BrowserVersion browserVersion) {
        setRawValue("");
    }
}
