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
package org.htmlunit;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

/**
 * Tests for the default logger of the {@link WebConsole}.
 *
 * @author Ronald Brill
 */
public class WebConsoleTest extends SimpleWebTestCase {

    private final Logger logger_ = (Logger) LoggerFactory.getLogger(WebConsole.class);
    private ListAppender<ILoggingEvent> appender_;
    private Level originalLevel_;

    /**
     * Captures the log messages.
     */
    @BeforeEach
    public void addAppender() {
        appender_ = new ListAppender<>();
        appender_.start();
        logger_.addAppender(appender_);
        // no output on the console
        logger_.setAdditive(false);
        originalLevel_ = logger_.getLevel();
        logger_.setLevel(Level.TRACE);
    }

    /**
     * Removes the appender and restores the level.
     */
    @AfterEach
    public void removeAppender() {
        logger_.setLevel(originalLevel_);
        logger_.setAdditive(true);
        logger_.detachAppender(appender_);
        appender_.stop();
    }

    /**
     * The messages are not always strings, and '{}' is not a placeholder.
     */
    @Test
    public void defaultLogger() {
        final WebConsole.Logger logger = new WebConsole().getLogger();
        logger.trace("trace {}");
        logger.debug(new StringBuilder("debug"));
        logger.info(Integer.valueOf(7));
        logger.warn(null);
        logger.error("error");

        final List<String> messages = appender_.list.stream()
                .map(e -> e.getLevel() + " " + e.getFormattedMessage())
                .toList();
        assertEquals(List.of("TRACE trace {}", "DEBUG debug", "INFO 7", "WARN null", "ERROR error"), messages);
    }

    /**
     * The levels of the logging framework are used.
     */
    @Test
    public void defaultLoggerLevel() {
        final WebConsole.Logger logger = new WebConsole().getLogger();
        logger_.setLevel(Level.WARN);

        assertFalse(logger.isTraceEnabled());
        assertFalse(logger.isDebugEnabled());
        assertFalse(logger.isInfoEnabled());
        assertTrue(logger.isWarnEnabled());
        assertTrue(logger.isErrorEnabled());
    }
}
