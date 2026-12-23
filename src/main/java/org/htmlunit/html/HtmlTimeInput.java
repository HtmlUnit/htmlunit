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

import java.math.BigDecimal;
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
 * @author Felipe Rocha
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

    /** The default step of a time input (seconds). */
    private static final BigDecimal DEFAULT_STEP_SECONDS = BigDecimal.valueOf(60);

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
     * Returns the time of a valid time string (used for the attributes min, max and value).
     * @param time the attribute value
     * @return the time or {@code null}
     */
    private static LocalTime parseTimeString(final String time) {
        return parse(time, TIME_FORMATTER_);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasRangeUnderflowValidityState() {
        return super.hasRangeUnderflowValidityState() || isOutOfRange(true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasRangeOverflowValidityState() {
        return super.hasRangeOverflowValidityState() || isOutOfRange(false);
    }

    /**
     * Checks the value against the range defined by the min and max attributes. A time is periodic;
     * if max is before min (a reversed range, for example 21:00 to 06:00), a value outside of the range
     * is suffering from an underflow and from an overflow. Refer to the
     * <a href="https://html.spec.whatwg.org/multipage/input.html#has-a-reversed-range">HTML</a>
     * documentation for details.
     *
     * @param underflow whether to check the underflow (min) or the overflow (max)
     * @return if the value is out of the range
     */
    private boolean isOutOfRange(final boolean underflow) {
        final LocalTime time = parse(getRawValue());
        if (time == null) {
            return false;
        }

        final LocalTime min = parseTimeString(getMin());
        final LocalTime max = parseTimeString(getMax());
        if (min != null && max != null && max.isBefore(min)) {
            return time.isBefore(min) && time.isAfter(max);
        }
        if (underflow) {
            return min != null && time.isBefore(min);
        }
        return max != null && time.isAfter(max);
    }

    /**
     * {@inheritDoc}
     * The default step is 60 seconds, 'any' disables the check; the step base is the min attribute,
     * the value attribute or 0 (midnight).
     */
    @Override
    public boolean isStepMismatchValidityState() {
        if (super.isStepMismatchValidityState()) {
            return true;
        }

        final LocalTime time = parse(getRawValue());
        if (time == null) {
            return false;
        }

        final String stepAttribute = getStep().trim();
        if ("any".equalsIgnoreCase(stepAttribute)) {
            return false;
        }
        BigDecimal step = DEFAULT_STEP_SECONDS;
        try {
            final BigDecimal parsed = new BigDecimal(stepAttribute);
            if (parsed.signum() > 0) {
                step = parsed;
            }
        }
        catch (final NumberFormatException e) {
            // use the default
        }

        LocalTime base = parseTimeString(getMin());
        if (base == null) {
            base = parseTimeString(getAttributeDirect(VALUE_ATTRIBUTE));
        }
        final BigDecimal baseMillis = base == null ? BigDecimal.ZERO : toMillis(base);

        final BigDecimal stepMillis = step.movePointRight(3);
        return toMillis(time).subtract(baseMillis).remainder(stepMillis).signum() != 0;
    }

    private static BigDecimal toMillis(final LocalTime time) {
        return BigDecimal.valueOf(time.toNanoOfDay()).movePointLeft(6);
    }

    @Override
    protected void adjustValueAfterTypeChange(final HtmlInput oldInput, final BrowserVersion browserVersion) {
        setRawValue("");
    }
}
