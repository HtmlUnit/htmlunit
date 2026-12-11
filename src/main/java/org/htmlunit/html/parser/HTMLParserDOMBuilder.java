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
package org.htmlunit.html.parser;

import java.io.IOException;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * <p>Interface for the parser.</p>
 *
 * @author Christian Sell
 * @author David K. Taylor
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Ethan Glasser-Camp
 * @author Sudhan Moghe
 * @author Ronald Brill
 * @author Frank Danek
 * @author Carsten Steul
 */
public interface HTMLParserDOMBuilder {

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Starts the insertion of content (e.g. written by <code>document.write()</code>) at the current
     * position of the parser (the 'insertion point').
     *
     * @return the insertion
     */
    Insertion startInsertion();

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Content inserted at the current position of the parser.
     */
    interface Insertion {

        /**
         * Parses the given content (together with the incomplete rest of the previous calls) as far
         * as possible and adds it to the DOM. Incomplete markup at the end (e.g. <code>&lt;a href='</code>)
         * is processed together with the content of the next call.
         *
         * @param html the HTML content to insert
         */
        void write(String html);

        /**
         * Ends the insertion; the parser continues with the incomplete rest followed
         * by the remaining content of the document.
         */
        void finish();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * A script-created parser (<code>document.open()</code>): the content is passed by
     * {@link #write(String)} (<code>document.write()</code>), {@link #close()} ends the document
     * (<code>document.close()</code>).
     */
    interface ScriptCreatedParser {

        /**
         * Parses the given content (together with the incomplete rest of the previous calls) as far
         * as possible and adds it to the DOM.
         *
         * @param html the HTML content to add
         */
        void write(String html);

        /**
         * Ends the document; the incomplete rest is parsed and all open elements are closed.
         *
         * @throws IOException in case of error
         */
        void close() throws IOException;
    }
}
