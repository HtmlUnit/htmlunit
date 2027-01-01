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

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.NativeConsole;
import org.htmlunit.corejs.javascript.NativeConsole.ConsolePrinter;
import org.htmlunit.corejs.javascript.NativeConsole.Level;
import org.htmlunit.corejs.javascript.ScriptStackElement;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.host.dom.DOMException;
import org.slf4j.LoggerFactory;

/**
 * This class can be used to print messages to the logger. The first parameter
 * can be a message-object containing format specifiers such as ("%o", "%s",
 * "%d", "%i", "%f"). The logging methods are null-safe, so if the number of
 * format specifiers and the numbers of parameters don't match, no exception is thrown.
 * <p>
 * The default logger uses Apache Commons Logging.
 * </p>
 *
 * @author Andrea Martino
 * @author Ronald Brill
 */
public class WebConsole implements ConsolePrinter, Serializable {

    private static final org.slf4j.Logger LOG = LoggerFactory.getLogger(WebConsole.class);

    private transient Logger logger_ = new DefaultLogger(LOG);

    /**
     * A simple logging interface abstracting logging APIs.
     */
    public interface Logger {

        /**
         * Is trace logging currently enabled?.
         * <p>
         * Call this method to prevent having to perform expensive operations
         * (for example, <code>String</code> concatenation)
         * when the log level is more than trace.
         * </p>
         *
         * @return true if trace is enabled in the underlying logger.
         */
        boolean isTraceEnabled();

        /**
         * Logs a message with trace log level.
         *
         * @param message log this message
         */
        void trace(Object message);

        /**
         * Is debug logging currently enabled?.
         * <p>
         * Call this method to prevent having to perform expensive operations
         * (for example, <code>String</code> concatenation)
         * when the log level is more than debug.
         * </p>
         *
         * @return true if debug is enabled in the underlying logger.
         */
        boolean isDebugEnabled();

        /**
         * Logs a message with debug log level.
         *
         * @param message log this message
         */
        void debug(Object message);

        /**
         * Is info logging currently enabled?.
         * <p>
         * Call this method to prevent having to perform expensive operations
         * (for example, <code>String</code> concatenation)
         * when the log level is more than info.
         * </p>
         *
         * @return true if info is enabled in the underlying logger.
         */
        boolean isInfoEnabled();

        /**
         * Logs a message with info log level.
         *
         * @param message log this message
         */
        void info(Object message);

        /**
         * Is warn logging currently enabled?.
         * <p>
         * Call this method to prevent having to perform expensive operations
         * (for example, <code>String</code> concatenation)
         * when the log level is more than warn.
         * </p>
         *
         * @return true if warn is enabled in the underlying logger.
         */
        boolean isWarnEnabled();

        /**
         * Logs a message with warn log level.
         *
         * @param message log this message
         */
        void warn(Object message);

        /**
         * Is error logging currently enabled?.
         * <p>
         * Call this method to prevent having to perform expensive operations
         * (for example, <code>String</code> concatenation)
         * when the log level is more than error.
         * </p>
         *
         * @return true if error is enabled in the underlying logger.
         */
        boolean isErrorEnabled();

        /**
         * Logs a message with error log level.
         *
         * @param message log this message
         */
        void error(Object message);
    }

    /**
     * Sets the Logger_.
     * @param logger the logger
     */
    public void setLogger(final Logger logger) {
        logger_ = logger;
    }

    /**
     * Returns the current Logger.
     * @return the logger
     */
    public Logger getLogger() {
        return logger_;
    }

    @Override
    public void print(final Context cx, final VarScope scope, final Level level,
            final Object[] args, final ScriptStackElement[] stack) {
        switch (level) {
            case TRACE -> {
                if (logger_.isInfoEnabled()) {
                    String msg = format(cx, scope, args);
                    if (stack != null) {
                        final StringBuilder scriptStack = new StringBuilder();
                        scriptStack.append(msg);

                        for (final ScriptStackElement scriptStackElement : stack) {
                            if (scriptStack.length() > 0) {
                                scriptStack.append('\n');
                            }
                            scriptStack.append(scriptStackElement);
                        }

                        msg = scriptStack.toString();
                    }
                    logger_.info(msg);
                }
            }
            case DEBUG -> {
                if (logger_.isDebugEnabled()) {
                    logger_.debug(format(cx, scope, args));
                }
            }
            case INFO -> {
                if (logger_.isInfoEnabled()) {
                    logger_.info(format(cx, scope, args));
                }
            }
            case WARN -> {
                if (logger_.isWarnEnabled()) {
                    logger_.warn(format(cx, scope, args));
                }
            }
            case ERROR -> {
                if (logger_.isErrorEnabled()) {
                    logger_.error(format(cx, scope, args));
                }
            }
            default -> { /* skip */ }
        }
    }

    private static String format(final Context cx, final VarScope scope, final Object[] args) {
        // a DOMException has no enumerable properties, this is shown like an Error
        final Object[] formatArgs = args.clone();
        for (int i = 0; i < formatArgs.length; i++) {
            if (formatArgs[i] instanceof DOMException exception) {
                formatArgs[i] = toString(exception);
            }
        }
        final String msg = NativeConsole.format(cx, scope, formatArgs);
        return msg.replaceAll("\\r?\\n", "\n");
    }

    private static String toString(final DOMException exception) {
        final String text = exception.jsToString();
        final Object stack = ScriptableObject.getProperty(exception, "stack");
        if (!(stack instanceof CharSequence) || stack.toString().isEmpty()) {
            return text;
        }

        final String stackText = stack.toString();
        return stackText.startsWith(text) ? stackText : text + '\n' + stackText;
    }

    private void readObject(final ObjectInputStream ois) throws ClassNotFoundException, IOException {
        ois.defaultReadObject();
        setLogger(new DefaultLogger(LOG));
    }

    /**
     * This class is the default logger used by WebConsole.
     */
    private static class DefaultLogger implements Logger {

        private final org.slf4j.Logger webConsoleLogger_;

        /**
         * Ctor.
         */
        DefaultLogger(final org.slf4j.Logger logger) {
            webConsoleLogger_ = logger;
        }

        @Override
        public boolean isTraceEnabled() {
            return webConsoleLogger_.isTraceEnabled();
        }

        @Override
        public void trace(final Object message) {
            webConsoleLogger_.trace(String.valueOf(message));
        }

        @Override
        public boolean isDebugEnabled() {
            return webConsoleLogger_.isDebugEnabled();
        }

        @Override
        public void debug(final Object message) {
            webConsoleLogger_.debug(String.valueOf(message));
        }

        @Override
        public boolean isInfoEnabled() {
            return webConsoleLogger_.isInfoEnabled();
        }

        @Override
        public void info(final Object message) {
            webConsoleLogger_.info(String.valueOf(message));
        }

        @Override
        public boolean isWarnEnabled() {
            return webConsoleLogger_.isWarnEnabled();
        }

        @Override
        public void warn(final Object message) {
            webConsoleLogger_.warn(String.valueOf(message));
        }

        @Override
        public boolean isErrorEnabled() {
            return webConsoleLogger_.isErrorEnabled();
        }

        @Override
        public void error(final Object message) {
            webConsoleLogger_.error(String.valueOf(message));
        }
    }
}
