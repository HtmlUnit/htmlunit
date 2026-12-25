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

import org.htmlunit.html.impl.SelectableTextInput;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.host.dom.DOMException;

/**
 * The parts of the text control selection API, shared by {@link HTMLInputElement} and {@link HTMLTextAreaElement}.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/form-control-infrastructure.html#textFieldSelection">
 *      HTML Standard</a>
 */
final class TextControlSelection {

    /** The default selection direction. */
    static final String FORWARD = "forward";

    private static final String BACKWARD = "backward";

    /**
     * Private to avoid instantiation.
     */
    private TextControlSelection() {
        // util class
    }

    /**
     * Returns the selection direction for the value provided by a script. Selections without a direction
     * are only supported on macOS; everywhere else {@code none} is the same as {@code forward}.
     *
     * @param direction the value from the script
     * @return the direction
     */
    static String toDirection(final Object direction) {
        return BACKWARD.equals(JavaScriptEngine.toString(direction)) ? BACKWARD : FORWARD;
    }

    /**
     * Replaces a range of the text.
     *
     * @param element the host object of the control
     * @param className the class name for the error messages
     * @param input the control
     * @param args the arguments of the {@code setRangeText()} call
     */
    static void setRangeText(final HtmlUnitScriptable element, final String className,
            final SelectableTextInput input, final Object[] args) {
        final String prefix = "Failed to execute 'setRangeText' on '" + className + "': ";
        if (args.length == 0) {
            throw JavaScriptEngine.typeError(prefix + "1 argument required, but only 0 present.");
        }
        if (args.length == 2) {
            throw JavaScriptEngine.typeError(prefix + "Overload resolution failed.");
        }

        final String replacement = JavaScriptEngine.toString(args[0]);
        int selectionStart = input.getSelectionStart();
        int selectionEnd = input.getSelectionEnd();

        long rangeStart = selectionStart;
        long rangeEnd = selectionEnd;
        String mode = "preserve";
        if (args.length > 2) {
            rangeStart = JavaScriptEngine.toInt32(args[1]) & 0xFFFF_FFFFL;
            rangeEnd = JavaScriptEngine.toInt32(args[2]) & 0xFFFF_FFFFL;
            if (args.length > 3 && !JavaScriptEngine.isUndefined(args[3])) {
                mode = JavaScriptEngine.toString(args[3]);
            }
        }

        switch (mode) {
            case "select", "start", "end", "preserve":
                break;
            default:
                throw JavaScriptEngine.typeError(prefix + "The provided value '" + mode
                        + "' is not a valid enum value of type SelectionMode.");
        }

        if (rangeStart > rangeEnd) {
            throw JavaScriptEngine.asJavaScriptException(element,
                    prefix + "The provided start value (" + rangeStart
                    + ") is larger than the provided end value (" + rangeEnd + ").",
                    DOMException.INDEX_SIZE_ERR);
        }

        final String text = input.getText();
        final int start = (int) Math.min(rangeStart, text.length());
        final int end = (int) Math.min(rangeEnd, text.length());
        final int newEnd = start + replacement.length();

        input.setText(text.substring(0, start) + replacement + text.substring(end));

        switch (mode) {
            case "select":
                selectionStart = start;
                selectionEnd = newEnd;
                break;
            case "start":
                selectionStart = start;
                selectionEnd = start;
                break;
            case "end":
                selectionStart = newEnd;
                selectionEnd = newEnd;
                break;
            default:
                final int delta = newEnd - end;
                if (selectionStart > end) {
                    selectionStart += delta;
                }
                else if (selectionStart > start) {
                    selectionStart = start;
                }

                if (selectionEnd > end) {
                    selectionEnd += delta;
                }
                else if (selectionEnd > start) {
                    selectionEnd = newEnd;
                }
        }
        input.setSelectionStart(selectionStart);
        input.setSelectionEnd(selectionEnd);
    }
}
