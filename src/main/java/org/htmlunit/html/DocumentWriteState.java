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

import java.io.IOException;
import java.io.Serializable;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.StringWebResponse;
import org.htmlunit.WebClient;
import org.htmlunit.WebWindow;
import org.htmlunit.javascript.AbstractJavaScriptEngine;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.PostponedAction;
import org.htmlunit.javascript.host.html.HTMLIFrameElement;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * The state of the dynamic markup insertion (<code>document.open()</code>, <code>document.write()</code>,
 * <code>document.writeln()</code> and <code>document.close()</code>) of an {@link HtmlPage}.
 * <p>
 * The names follow the spec:
 * </p>
 * <ul>
 *   <li><b>insertion point</b> - defined while the parser executes a script or if
 *       a script-created parser is active (document.open() was called)</li>
 *   <li><b>script nesting level</b> - number of scripts currently executed by the parser</li>
 *   <li><b>ignore-destructive-writes counter</b> - number of external scripts currently executed that
 *       are not parser-blocking (async, defer, dynamically added); without insertion point their
 *       writes are ignored</li>
 *   <li><b>pending parsing-blocking script</b> - an external script written by document.write(); the parser
 *       has to wait until this script was executed</li>
 *   <li><b>script-created parser</b> - created by document.open() (explicit or implicit); HtmlUnit buffers the
 *       content until document.close() is called</li>
 * </ul>
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/dynamic-markup-insertion.html">
 *     HTML spec - dynamic markup insertion</a>
 *
 * @author Ronald Brill
 */
public class DocumentWriteState implements Serializable {

    private static final Log LOG = LogFactory.getLog(DocumentWriteState.class);

    private enum ParsingStatus { OUTSIDE, START, IN_NAME, INSIDE, IN_STRING, IN_COMMENT }

    private final HtmlPage page_;

    /** Content written but not parsed so far (incomplete content or content for the script-created parser). */
    private final StringBuilder buffer_ = new StringBuilder();

    private boolean scriptCreatedParser_;
    private boolean implicitCloseScheduled_;

    private int scriptNestingLevel_;
    private int ignoreDestructiveWritesCounter_;

    private transient PostponedAction parsingBlockingScript_;
    private transient List<PostponedAction> blockedByParsingBlockingScript_;
    private transient List<PostponedAction> writtenAsyncScripts_;

    /**
     * Ctor.
     * @param page the page
     */
    public DocumentWriteState(final HtmlPage page) {
        page_ = page;
    }

    /**
     * Returns {@code true} if a script-created parser (document.open()) is active.
     * @return {@code true} if a script-created parser (document.open()) is active
     */
    public boolean isScriptCreatedParserActive() {
        return scriptCreatedParser_;
    }

    /**
     * Returns {@code true} if the insertion point is defined.
     * @return {@code true} if the insertion point is defined
     */
    public boolean isInsertionPointDefined() {
        if (scriptCreatedParser_) {
            return true;
        }
        // HtmlUnit executes some of the scripts that are not parser-blocking (e.g. dynamically added external
        // scripts) synchronously from within a script executed by the parser; for these
        // the insertion point is undefined
        return scriptNestingLevel_ > 0 && ignoreDestructiveWritesCounter_ == 0 && page_.isBeingParsed();
    }

    /**
     * Has to be called by the parser before executing a script.
     * @see #leaveParserScript()
     */
    public void enterParserScript() {
        scriptNestingLevel_++;
    }

    /**
     * Has to be called by the parser after executing a script.
     * @see #enterParserScript()
     */
    public void leaveParserScript() {
        if (scriptNestingLevel_ > 0) {
            scriptNestingLevel_--;
        }
    }

    /**
     * Has to be called before executing an external script that is not
     * parser-blocking (async, defer, dynamically added).
     * @see #decrementIgnoreDestructiveWritesCounter()
     */
    public void incrementIgnoreDestructiveWritesCounter() {
        ignoreDestructiveWritesCounter_++;
    }

    /**
     * Has to be called after executing an external script that is not
     * parser-blocking (async, defer, dynamically added).
     * @see #incrementIgnoreDestructiveWritesCounter()
     */
    public void decrementIgnoreDestructiveWritesCounter() {
        if (ignoreDestructiveWritesCounter_ > 0) {
            ignoreDestructiveWritesCounter_--;
        }
    }

    /**
     * The 'document.write()' steps.
     * @param content the content to write
     * @see <a href="https://html.spec.whatwg.org/multipage/dynamic-markup-insertion.html#document-write-steps">
     *     HTML spec - document write steps</a>
     */
    public void write(final String content) {
        if (!isInsertionPointDefined()) {
            if (ignoreDestructiveWritesCounter_ > 0) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("write: ignored, called from an external script that is not parser-blocking: "
                                + content);
                }
                return;
            }

            if (page_.isBeingParsed()) {
                // NYI: the spec opens a new document (e.g. write() from an event handler while
                // the page is parsed); we insert the content
                LOG.debug("write: no insertion point while parsing; content is inserted");
            }
            else {
                // implicit document.open()
                scriptCreatedParser_ = true;
            }
        }

        if (LOG.isDebugEnabled()) {
            LOG.debug("write: " + content);
        }

        if (scriptCreatedParser_) {
            // the content is parsed when the document gets closed
            buffer_.append(content);
            scheduleImplicitClose();
            return;
        }

        if (parsingBlockingScript_ != null) {
            // the parser is blocked by an external script, real browsers
            // insert this content after the script
            LOG.debug("write: parser blocked by an external script; content postponed");
            addBlockedByParsingBlockingScript(new PostponedAction(page_, "DocumentWriteState.write") {
                @Override
                public void execute() {
                    write(content);
                }
            });
            return;
        }

        buffer_.append(content);
        final String bufferedContent = buffer_.toString();
        if (!canAlreadyBeParsed(bufferedContent)) {
            LOG.debug("write: not enough content to parse it now");
            return;
        }

        buffer_.setLength(0);
        page_.writeInParsedStream(bufferedContent);
    }

    /**
     * The 'document open steps'.
     * @return {@code false} if the call is ignored because the page is parsed
     */
    public boolean open() {
        // Any open() invocations are ignored during the parsing stage, because write() and
        // writeln() invocations will directly append content to the current insertion point.
        if (page_.isBeingParsed()) {
            LOG.warn("Ignoring call to open() during the parsing stage.");
            return false;
        }

        if (scriptCreatedParser_) {
            LOG.warn("Function open() called when document is already open.");
        }
        scriptCreatedParser_ = true;
        return true;
    }

    /**
     * The 'document.close()' steps; parses the content written since the document was opened
     * and replaces the page.
     * @throws IOException if an IO problem occurs
     */
    public void close() throws IOException {
        if (!scriptCreatedParser_) {
            LOG.warn("close() called when document is not open.");
            return;
        }

        final URL url = page_.getUrl();
        final StringWebResponse webResponse = new StringWebResponse(buffer_.toString(), url);
        webResponse.setFromJavascript(true);
        scriptCreatedParser_ = false;
        buffer_.setLength(0);

        final WebClient webClient = page_.getWebClient();
        final WebWindow window = page_.getEnclosingWindow();
        // reset isAttachedToPageDuringOnload_ to trigger the onload event for chrome also
        if (window instanceof FrameWindow frameWindow) {
            final BaseFrameElement frame = frameWindow.getFrameElement();
            final HtmlUnitScriptable scriptable = frame.getScriptableObject();
            if (scriptable instanceof HTMLIFrameElement element) {
                element.onRefresh();
            }
        }
        webClient.loadWebResponseInto(webResponse, window);
    }

    /**
     * Closes the document if a script-created parser is active.
     * @throws IOException if an IO problem occurs
     */
    public void closeIfScriptCreatedParserActive() throws IOException {
        if (scriptCreatedParser_) {
            close();
        }
    }

    private void scheduleImplicitClose() {
        if (implicitCloseScheduled_) {
            return;
        }

        implicitCloseScheduled_ = true;
        final WebWindow enclosingWindow = page_.getEnclosingWindow();
        page_.getWebClient().getJavaScriptEngine().addPostponedAction(
                new PostponedAction(page_, "DocumentWriteState.scheduleImplicitClose") {
                    @Override
                    public void execute() throws Exception {
                        if (buffer_.length() != 0) {
                            close();
                        }
                        implicitCloseScheduled_ = false;
                    }

                    @Override
                    public boolean isStillAlive() {
                        return !enclosingWindow.isClosed();
                    }
                });
    }

    /**
     * Registers an external script written by <code>document.write()</code>. This script blocks the parser
     * until it is executed; the content written and the inline scripts written in the meantime are
     * processed after this script.
     *
     * @param scriptAction the action executing the script
     * @return the action to be used (as postponed action) instead of the given one
     */
    public PostponedAction registerParsingBlockingScript(final PostponedAction scriptAction) {
        final PostponedAction action = new PostponedAction(page_, scriptAction.toString()) {
            private boolean executed_;

            @Override
            public void execute() throws Exception {
                if (executed_) {
                    return;
                }
                executed_ = true;

                if (parsingBlockingScript_ == this) {
                    parsingBlockingScript_ = null;
                }
                enterParserScript();
                try {
                    scriptAction.execute();
                }
                finally {
                    leaveParserScript();
                    processBlockedByParsingBlockingScript();
                }
            }

            @Override
            public boolean isStillAlive() {
                return scriptAction.isStillAlive();
            }
        };

        if (parsingBlockingScript_ == null) {
            parsingBlockingScript_ = action;
        }
        else {
            // already blocked by another script; execute this one later
            addBlockedByParsingBlockingScript(action);
        }
        return action;
    }

    /**
     * Registers the execution of an inline script written by <code>document.write()</code>. If the parser is
     * blocked by an external script (see {@link #registerParsingBlockingScript(PostponedAction)}) the
     * execution is postponed until this script was executed.
     *
     * @param scriptAction the action executing the script
     * @return {@code true} if the execution is postponed; {@code false} if the caller has to execute the script
     */
    public boolean postponeIfParserBlocked(final PostponedAction scriptAction) {
        if (parsingBlockingScript_ == null) {
            return false;
        }
        addBlockedByParsingBlockingScript(scriptAction);
        return true;
    }

    private void addBlockedByParsingBlockingScript(final PostponedAction action) {
        if (blockedByParsingBlockingScript_ == null) {
            blockedByParsingBlockingScript_ = new ArrayList<>();
        }
        blockedByParsingBlockingScript_.add(action);
    }

    private void processBlockedByParsingBlockingScript() throws Exception {
        if (blockedByParsingBlockingScript_ == null) {
            if (parsingBlockingScript_ != null) {
                parsingBlockingScript_.execute();
            }
            return;
        }
        final List<PostponedAction> actions = blockedByParsingBlockingScript_;
        blockedByParsingBlockingScript_ = null;

        for (final PostponedAction action : actions) {
            if (parsingBlockingScript_ != null) {
                // the processed content contains a new external script;
                // this one has to be executed first
                // (this processes the content queued behind this script)
                parsingBlockingScript_.execute();
            }
            if (action.isStillAlive()) {
                action.execute();
            }
        }

        if (parsingBlockingScript_ != null) {
            parsingBlockingScript_.execute();
        }
    }

    /**
     * Registers the execution of an async external script written by <code>document.write()</code>.
     * Real browsers continue parsing the document while the script is downloaded; therefore the
     * execution has to be scheduled after the script calling <code>document.write()</code> is finished.
     * The action is handed over to the JavaScript engine by {@link #scheduleWrittenAsyncScripts()}.
     *
     * @param action the action executing the async script
     */
    public void addWrittenAsyncScript(final PostponedAction action) {
        if (writtenAsyncScripts_ == null) {
            writtenAsyncScripts_ = new ArrayList<>();
        }
        writtenAsyncScripts_.add(action);
    }

    /**
     * Hands over all async scripts registered by {@link #addWrittenAsyncScript(PostponedAction)}
     * to the JavaScript engine (as postponed actions). This is called by the parser before the
     * next script is executed and when the parsing is done.
     */
    public void scheduleWrittenAsyncScripts() {
        if (writtenAsyncScripts_ == null || writtenAsyncScripts_.isEmpty()) {
            return;
        }

        final List<PostponedAction> actions = writtenAsyncScripts_;
        writtenAsyncScripts_ = null;

        final WebClient webClient = page_.getWebClient();
        if (!webClient.isJavaScriptEnabled()) {
            return;
        }

        final AbstractJavaScriptEngine<?> engine = webClient.getJavaScriptEngine();
        for (final PostponedAction action : actions) {
            engine.addPostponedAction(action);
        }
    }

    /**
     * Indicates if the content is a well-formed HTML snippet that can already be parsed to be added to the DOM.
     *
     * @param content the HTML snippet
     * @return {@code false} if it is not well-formed
     */
    static boolean canAlreadyBeParsed(final String content) {
        // all <script> must have their </script> because the parser doesn't close automatically this tag
        // All tags must be complete, that is from '<' to '>'.
        ParsingStatus tagState = ParsingStatus.OUTSIDE;
        int tagNameBeginIndex = 0;
        int scriptTagCount = 0;
        boolean tagIsOpen = true;
        char stringBoundary = 0;
        boolean stringSkipNextChar = false;
        int index = 0;
        char openingQuote = 0;
        for (final char currentChar : content.toCharArray()) {
            switch (tagState) {
                case OUTSIDE:
                    if (currentChar == '<') {
                        tagState = ParsingStatus.START;
                        tagIsOpen = true;
                    }
                    else if (scriptTagCount > 0 && (currentChar == '\'' || currentChar == '"')) {
                        tagState = ParsingStatus.IN_STRING;
                        stringBoundary = currentChar;
                        stringSkipNextChar = false;
                    }
                    break;
                case START:
                    if (currentChar == '!' && scriptTagCount == 0 && content.startsWith("!--", index)) {
                        // comments have to be complete
                        tagState = ParsingStatus.IN_COMMENT;
                        break;
                    }
                    if (currentChar == '/') {
                        tagIsOpen = false;
                        tagNameBeginIndex = index + 1;
                    }
                    else {
                        tagNameBeginIndex = index;
                    }
                    tagState = ParsingStatus.IN_NAME;
                    break;
                case IN_NAME:
                    if (Character.isWhitespace(currentChar) || currentChar == '>') {
                        final String tagName = content.substring(tagNameBeginIndex, index);
                        if ("script".equalsIgnoreCase(tagName)) {
                            if (tagIsOpen) {
                                scriptTagCount++;
                            }
                            else if (scriptTagCount > 0) {
                                // Ignore extra close tags for now. Let the parser deal with them.
                                scriptTagCount--;
                            }
                        }
                        if (currentChar == '>') {
                            tagState = ParsingStatus.OUTSIDE;
                        }
                        else {
                            tagState = ParsingStatus.INSIDE;
                        }
                    }
                    else if (!Character.isLetter(currentChar)) {
                        tagState = ParsingStatus.OUTSIDE;
                    }
                    break;
                case INSIDE:
                    if (currentChar == openingQuote) {
                        openingQuote = 0;
                    }
                    else if (openingQuote == 0) {
                        if (currentChar == '\'' || currentChar == '"') {
                            openingQuote = currentChar;
                        }
                        else if (currentChar == '>' && openingQuote == 0) {
                            tagState = ParsingStatus.OUTSIDE;
                        }
                    }
                    break;
                case IN_COMMENT:
                    if (currentChar == '>'
                            && content.charAt(index - 1) == '-' && content.charAt(index - 2) == '-') {
                        tagState = ParsingStatus.OUTSIDE;
                    }
                    break;
                case IN_STRING:
                    if (stringSkipNextChar) {
                        stringSkipNextChar = false;
                    }
                    else {
                        if (currentChar == stringBoundary) {
                            tagState = ParsingStatus.OUTSIDE;
                        }
                        else if (currentChar == '\\') {
                            stringSkipNextChar = true;
                        }
                    }
                    break;
                default:
                    // nothing
            }
            index++;
        }
        if (scriptTagCount > 0 || tagState != ParsingStatus.OUTSIDE) {
            if (LOG.isDebugEnabled()) {
                final StringBuilder message = new StringBuilder()
                    .append("canAlreadyBeParsed() returns false for content: '")
                    .append(StringUtils.abbreviateMiddle(content, ".", 100))
                    .append("' (scriptTagCount: ")
                        .append(scriptTagCount)
                    .append(" tagState: ")
                        .append(tagState)
                    .append(')');
                LOG.debug(message.toString());
            }
            return false;
        }

        return true;
    }
}
