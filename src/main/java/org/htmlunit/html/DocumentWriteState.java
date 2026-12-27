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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.WebClient;
import org.htmlunit.WebWindow;
import org.htmlunit.html.parser.HTMLParserDOMBuilder;
import org.htmlunit.javascript.PostponedAction;
import org.htmlunit.javascript.host.Window;
import org.htmlunit.javascript.host.event.EventTarget;
import org.htmlunit.util.UrlUtils;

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
 *   <li><b>script-created parser</b> - created by document.open() (explicit or implicit); the content
 *       is parsed by write() and the document ends with document.close()</li>
 * </ul>
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/dynamic-markup-insertion.html">
 *     HTML spec - dynamic markup insertion</a>
 *
 * @author Ronald Brill
 */
public class DocumentWriteState implements Serializable {

    private static final Log LOG = LogFactory.getLog(DocumentWriteState.class);

    private final HtmlPage page_;

    /** The script-created parser (document.open()), {@code null} if not open. */
    private transient HTMLParserDOMBuilder.ScriptCreatedParser scriptCreatedParser_;

    private int scriptNestingLevel_;

    /**
     * The insertions into the content of the parser; one for each script executed by the parser
     * (entries are {@code null} as long as the script has not written something).
     */
    private transient List<HTMLParserDOMBuilder.Insertion> insertions_;
    private int ignoreDestructiveWritesCounter_;

    private transient PostponedAction parsingBlockingScript_;
    private transient List<PostponedAction> blockedByParsingBlockingScript_;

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
        return scriptCreatedParser_ != null;
    }

    /**
     * Returns {@code true} if the insertion point is defined.
     * @return {@code true} if the insertion point is defined
     */
    public boolean isInsertionPointDefined() {
        if (scriptCreatedParser_ != null) {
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
        if (insertions_ == null) {
            insertions_ = new ArrayList<>();
        }
        insertions_.add(null);
    }

    /**
     * Has to be called by the parser after executing a script.
     * @see #enterParserScript()
     */
    public void leaveParserScript() {
        if (scriptNestingLevel_ > 0) {
            scriptNestingLevel_--;
        }
        if (insertions_ != null && !insertions_.isEmpty()) {
            final HTMLParserDOMBuilder.Insertion insertion = insertions_.remove(insertions_.size() - 1);
            if (insertion != null) {
                // the parser continues with the incomplete rest followed by the remaining content
                insertion.finish();
            }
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
                open();
            }
        }

        if (LOG.isDebugEnabled()) {
            LOG.debug("write: " + content);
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

        if (scriptCreatedParser_ != null) {
            scriptCreatedParser_.write(content);
            return;
        }

        final HTMLParserDOMBuilder builder = page_.getDOMBuilder();
        if (builder == null) {
            LOG.warn("write: no parser available; content ignored");
            return;
        }

        if (scriptNestingLevel_ == 0 || insertions_ == null || insertions_.isEmpty()) {
            final HTMLParserDOMBuilder.Insertion insertion = builder.startInsertion();
            insertion.write(content);
            insertion.finish();
            return;
        }

        final int last = insertions_.size() - 1;
        HTMLParserDOMBuilder.Insertion insertion = insertions_.get(last);
        if (insertion == null) {
            insertion = builder.startInsertion();
            insertions_.set(last, insertion);
        }
        insertion.write(content);
    }

    /**
     * The 'document open steps': removes all nodes and event listeners of the page and starts a
     * script-created parser; the page (and the document) is kept.
     * @return {@code false} if the call is ignored because the page is parsed
     * @see <a href="https://html.spec.whatwg.org/multipage/dynamic-markup-insertion.html#document-open-steps">
     *     HTML spec - document open steps</a>
     */
    public boolean open() {
        // Any open() invocations are ignored during the parsing stage, because write() and
        // writeln() invocations will directly append content to the current insertion point.
        if (page_.isBeingParsed()) {
            LOG.warn("Ignoring call to open() during the parsing stage.");
            return false;
        }

        if (scriptCreatedParser_ != null) {
            // the open document is replaced
            LOG.debug("open() called when document is already open.");
            scriptCreatedParser_ = null;
        }

        // like the browsers, document.open() removes all event listeners and handlers
        // of the document, all its nodes and the window
        for (final DomNode node : page_.getDescendants()) {
            if (node.getScriptableObjectIfCreated() instanceof EventTarget target) {
                target.removeAllEventListeners();
            }
        }
        if (page_.getScriptableObjectIfCreated() instanceof EventTarget document) {
            document.removeAllEventListeners();
        }
        final WebWindow webWindow = page_.getEnclosingWindow();
        if (webWindow != null && webWindow.getScriptableObject() instanceof Window window) {
            window.removeAllEventListeners();
        }

        if (webWindow instanceof FrameWindow frameWindow) {
            // stop the (pending) navigations of the frame
            frameWindow.getFrameElement().abortPendingNavigations();

            if (UrlUtils.ABOUT_BLANK.equals(page_.getUrl().toExternalForm())) {
                final URL enclosingUrl = frameWindow.getEnclosingPage().getUrl();
                page_.getWebResponse().getWebRequest().setUrl(enclosingUrl);
            }
        }

        page_.resetForDocumentOpen();

        final WebClient webClient = page_.getWebClient();
        try {
            scriptCreatedParser_ = webClient.getPageCreator().getHtmlParser()
                                        .startScriptCreatedParser(webClient, page_);
        }
        catch (final IOException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    /**
     * The 'document.close()' steps; ends the script-created parser and runs 'the end' of the
     * parsing (DOMContentLoaded and load events).
     * @throws IOException if an IO problem occurs
     */
    public void close() throws IOException {
        if (scriptCreatedParser_ == null) {
            LOG.debug("close() called when document is not open.");
            return;
        }

        final HTMLParserDOMBuilder.ScriptCreatedParser parser = scriptCreatedParser_;
        scriptCreatedParser_ = null;
        parser.close();

        // nothing to load if there is no window (e.g. created by DOMParser)
        if (page_.getEnclosingWindow() != null) {
            page_.initialize();
        }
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
}
