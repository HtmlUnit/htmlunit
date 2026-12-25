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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.util.Locale;

import org.htmlunit.javascript.JavaScriptEngine;

/**
 * Converts the values of the numeric and the date/time input types from and to numbers.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/input.html#the-input-element">HTML Standard</a>
 */
enum InputValueConverter {

    /** Type number. */
    NUMBER(1, 1, 0) {
        @Override
        BigDecimal parseValue(final String value) {
            return new BigDecimal(value);
        }

        @Override
        String formatValue(final BigDecimal value, final boolean withSeconds) {
            return JavaScriptEngine.toString(value.doubleValue());
        }
    },

    /** Type range. */
    RANGE(1, 1, 0) {
        @Override
        BigDecimal parseValue(final String value) {
            return new BigDecimal(value);
        }

        @Override
        String formatValue(final BigDecimal value, final boolean withSeconds) {
            return JavaScriptEngine.toString(value.doubleValue());
        }
    },

    /** Type date. */
    DATE(1, InputValueConverter.MILLIS_PER_DAY, 0) {
        @Override
        BigDecimal parseValue(final String value) {
            return BigDecimal.valueOf(toMillis(LocalDate.parse(value)));
        }

        @Override
        String formatValue(final BigDecimal value, final boolean withSeconds) {
            return toDateTime(value).toLocalDate().toString();
        }
    },

    /** Type month. */
    MONTH(1, 1, 0) {
        @Override
        BigDecimal parseValue(final String value) {
            final YearMonth month = YearMonth.parse(value);
            return BigDecimal.valueOf((month.getYear() - 1970) * 12L + month.getMonthValue() - 1);
        }

        @Override
        String formatValue(final BigDecimal value, final boolean withSeconds) {
            return YearMonth.of(1970, 1).plusMonths(floor(value)).toString();
        }

        @Override
        long toDateMillis(final BigDecimal value) {
            return toMillis(YearMonth.of(1970, 1).plusMonths(floor(value)).atDay(1));
        }

        @Override
        BigDecimal fromDateMillis(final long millis) {
            return parseValue(YearMonth.from(toDateTime(BigDecimal.valueOf(millis))).toString());
        }
    },

    /** Type week; the first week starts on Monday, 1969-12-29. */
    WEEK(1, 7 * InputValueConverter.MILLIS_PER_DAY, -3 * InputValueConverter.MILLIS_PER_DAY) {
        @Override
        BigDecimal parseValue(final String value) {
            return BigDecimal.valueOf(toMillis(LocalDate.parse(value + "-1", DateTimeFormatter.ISO_WEEK_DATE)));
        }

        @Override
        String formatValue(final BigDecimal value, final boolean withSeconds) {
            final LocalDate date = toDateTime(value).toLocalDate();
            return String.format(Locale.ROOT, "%04d-W%02d",
                    date.get(IsoFields.WEEK_BASED_YEAR), date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
        }
    },

    /** Type time. */
    TIME(60, 1000, 0) {
        @Override
        BigDecimal parseValue(final String value) {
            return BigDecimal.valueOf(LocalTime.parse(value).toNanoOfDay() / NANOS_PER_MILLI);
        }

        @Override
        String formatValue(final BigDecimal value, final boolean withSeconds) {
            final long millis = Math.floorMod(floor(value), MILLIS_PER_DAY);
            return formatTime(LocalTime.ofNanoOfDay(millis * NANOS_PER_MILLI), withSeconds);
        }
    },

    /** Type datetime-local. */
    DATETIME_LOCAL(60, 1000, 0) {
        @Override
        BigDecimal parseValue(final String value) {
            return BigDecimal.valueOf(LocalDateTime.parse(value).toInstant(ZoneOffset.UTC).toEpochMilli());
        }

        @Override
        String formatValue(final BigDecimal value, final boolean withSeconds) {
            final LocalDateTime dateTime = toDateTime(value);
            return dateTime.toLocalDate() + "T" + formatTime(dateTime.toLocalTime(), false);
        }
    };

    private static final long MILLIS_PER_DAY = 86_400_000;
    private static final long NANOS_PER_MILLI = 1_000_000;

    /** The biggest time value of a JavaScript date. */
    private static final BigDecimal MAX_DATE_MILLIS = BigDecimal.valueOf(8_640_000_000_000_000L);

    private final BigDecimal defaultStep_;
    private final BigDecimal stepScale_;
    private final BigDecimal defaultStepBase_;

    InputValueConverter(final long defaultStep, final long stepScale, final long defaultStepBase) {
        defaultStep_ = BigDecimal.valueOf(defaultStep);
        stepScale_ = BigDecimal.valueOf(stepScale);
        defaultStepBase_ = BigDecimal.valueOf(defaultStepBase);
    }

    /**
     * Returns the converter for the given input type.
     *
     * @param type the input type
     * @return the converter or {@code null} if there is no numeric representation for this type
     */
    static InputValueConverter forType(final String type) {
        return switch (type) {
            case "number" -> NUMBER;
            case "range" -> RANGE;
            case "date" -> DATE;
            case "month" -> MONTH;
            case "week" -> WEEK;
            case "time" -> TIME;
            case "datetime-local" -> DATETIME_LOCAL;
            default -> null;
        };
    }

    abstract BigDecimal parseValue(String value);

    abstract String formatValue(BigDecimal value, boolean withSeconds);

    /**
     * Returns whether the type has a representation as date.
     *
     * @return {@code true} for the types date, month, week, and time
     */
    boolean isDateSupported() {
        return this == DATE || this == MONTH || this == WEEK || this == TIME;
    }

    long toDateMillis(final BigDecimal value) {
        return value.longValue();
    }

    BigDecimal fromDateMillis(final long millis) {
        return BigDecimal.valueOf(millis);
    }

    /**
     * Converts the string into a number.
     *
     * @param value the string
     * @return the number or {@code null} if the string is not valid for this type
     */
    BigDecimal parse(final String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return parseValue(value);
        }
        catch (final DateTimeException | NumberFormatException ignored) {
            return null;
        }
    }

    /**
     * Converts the number into a value for this type.
     *
     * @param value the number
     * @return the value or an empty string if the number is out of range
     */
    String format(final BigDecimal value) {
        return format(value, false);
    }

    private String format(final BigDecimal value, final boolean withSeconds) {
        if (this != NUMBER && this != RANGE) {
            final BigDecimal max = this == MONTH ? BigDecimal.valueOf((275_760 - 1970) * 12L + 8) : MAX_DATE_MILLIS;
            if (value.abs().compareTo(max) > 0) {
                return "";
            }
        }
        return formatValue(value, withSeconds);
    }

    /**
     * Implements {@code stepUp()} and {@code stepDown()}.
     *
     * @param value the current value
     * @param min the min attribute
     * @param max the max attribute
     * @param stepAttribute the step attribute
     * @param defaultValue the value attribute
     * @param count the number of steps, negative for {@code stepDown()}
     * @return the new value or {@code null} if there is no change
     */
    String step(final String value, final String min, final String max, final String stepAttribute,
            final String defaultValue, final int count) {
        final BigDecimal step = getStep(stepAttribute);

        BigDecimal minimum = parse(min);
        BigDecimal maximum = parse(max);

        BigDecimal base = minimum;
        if (base == null) {
            base = parse(defaultValue);
        }
        if (base == null) {
            base = defaultStepBase_;
        }

        if (this == RANGE) {
            minimum = minimum == null ? BigDecimal.ZERO : minimum;
            maximum = maximum == null ? BigDecimal.valueOf(100) : maximum;
        }
        else if (this == TIME) {
            minimum = minimum == null ? BigDecimal.ZERO : minimum;
            maximum = maximum == null ? BigDecimal.valueOf(MILLIS_PER_DAY - 1) : maximum;
        }

        BigDecimal current = parse(value);
        if (current == null) {
            current = BigDecimal.ZERO;
        }

        if (count == 0
                || minimum != null && maximum != null && minimum.compareTo(maximum) > 0
                || count < 0 && minimum != null && current.compareTo(minimum) < 0
                || count > 0 && maximum != null && current.compareTo(maximum) > 0) {
            return null;
        }

        // a value not matching the step is moved to the next matching one, this counts as first step
        int steps = count;
        final BigDecimal aligned = align(current, base, step, count > 0 ? RoundingMode.CEILING : RoundingMode.FLOOR);
        if (aligned.compareTo(current) != 0) {
            steps -= Integer.signum(count);
        }

        BigDecimal result = aligned.add(step.multiply(BigDecimal.valueOf(steps)));
        if (minimum != null && result.compareTo(minimum) < 0) {
            result = align(minimum, base, step, RoundingMode.CEILING);
        }
        if (maximum != null && result.compareTo(maximum) > 0) {
            result = align(maximum, base, step, RoundingMode.FLOOR);
        }

        final boolean withSeconds = this == TIME && step.remainder(BigDecimal.valueOf(60_000)).signum() != 0;
        return format(result, withSeconds);
    }

    private static BigDecimal align(final BigDecimal value, final BigDecimal base,
            final BigDecimal step, final RoundingMode roundingMode) {
        return value.subtract(base).divide(step, 0, roundingMode).multiply(step).add(base);
    }

    private BigDecimal getStep(final String stepAttribute) {
        try {
            BigDecimal step = new BigDecimal(stepAttribute);
            if (step.signum() > 0) {
                if (this == DATE || this == MONTH || this == WEEK) {
                    step = step.setScale(0, RoundingMode.HALF_UP).max(BigDecimal.ONE);
                }
                return step.multiply(stepScale_);
            }
        }
        catch (final NumberFormatException ignored) {
            // use the default
        }
        return defaultStep_.multiply(stepScale_);
    }

    private static long floor(final BigDecimal value) {
        return value.setScale(0, RoundingMode.FLOOR).longValue();
    }

    private static long toMillis(final LocalDate date) {
        return date.toEpochDay() * MILLIS_PER_DAY;
    }

    private static LocalDateTime toDateTime(final BigDecimal millis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(floor(millis)), ZoneOffset.UTC);
    }

    private static String formatTime(final LocalTime time, final boolean withSeconds) {
        final String pattern;
        if (time.getNano() != 0) {
            pattern = "HH:mm:ss.SSS";
        }
        else if (withSeconds || time.getSecond() != 0) {
            pattern = "HH:mm:ss";
        }
        else {
            pattern = "HH:mm";
        }
        return DateTimeFormatter.ofPattern(pattern, Locale.ROOT).format(time);
    }
}
