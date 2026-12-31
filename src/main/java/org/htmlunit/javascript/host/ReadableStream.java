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
package org.htmlunit.javascript.host;

import java.util.Arrays;

import org.htmlunit.corejs.javascript.NativePromise;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * JavaScript host object for {@code ReadableStream}.
 *
 * <p>Only streams with a fixed content (e.g. the stream of a blob) are supported; a stream created
 * from a script never provides any data.</p>
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ReadableStream">MDN Documentation</a>
 */
@JsxClass
public class ReadableStream extends HtmlUnitScriptable {

    /** The size of the chunks used by the browsers. */
    private static final int CHUNK_SIZE = 65_536;

    /** {@code null} if this stream never provides data. */
    private byte[] content_;
    private int position_;
    private ReadableStreamDefaultReader reader_;

    /**
     * Creates an instance of this object.
     */
    @JsxConstructor
    public void jsConstructor() {
        // nothing to do
    }

    /**
     * Creates a new stream providing the given content.
     *
     * @param parent the object to get the scope from
     * @param content the content
     * @return the new stream
     */
    public static ReadableStream create(final HtmlUnitScriptable parent, final byte[] content) {
        final ReadableStream stream = new ReadableStream();
        stream.setParentScope(parent.getParentScope());
        stream.setPrototype(parent.getPrototype(ReadableStream.class));
        stream.content_ = content;
        return stream;
    }

    /**
     * Returns whether this stream is locked to a reader.
     * @return {@code true} if this stream is locked
     */
    @JsxGetter
    public boolean isLocked() {
        return reader_ != null;
    }

    /**
     * Creates a reader and locks this stream to it.
     *
     * @param options the options; the mode 'byob' is not supported
     * @return the new reader
     */
    @JsxFunction(length = 0)
    public ReadableStreamDefaultReader getReader(final Object options) {
        if (options instanceof Scriptable scriptable) {
            final Object mode = ScriptableObject.getProperty(scriptable, "mode");
            if (mode != Scriptable.NOT_FOUND && !JavaScriptEngine.isUndefined(mode)) {
                throw JavaScriptEngine.typeError("Failed to execute 'getReader' on 'ReadableStream': "
                        + "The mode '" + JavaScriptEngine.toString(mode) + "' is not supported.");
            }
        }

        final ReadableStreamDefaultReader reader = new ReadableStreamDefaultReader();
        reader.setParentScope(getParentScope());
        reader.setPrototype(getPrototype(ReadableStreamDefaultReader.class));
        reader.acquire(this, "execute 'getReader' on 'ReadableStream'");
        return reader;
    }

    /**
     * Cancels this stream; the remaining data are dropped.
     *
     * @param reason the reason
     * @return a promise
     */
    @JsxFunction(length = 0)
    public NativePromise cancel(final Object reason) {
        if (isLocked()) {
            return setupRejectedPromise(() -> JavaScriptEngine.toErrorObject(
                    JavaScriptEngine.typeError("Failed to execute 'cancel' on 'ReadableStream': "
                                                + "Cannot cancel a locked stream"), getParentScope()));
        }
        return cancelImpl();
    }

    NativePromise cancelImpl() {
        content_ = new byte[0];
        position_ = 0;
        if (reader_ != null) {
            reader_.streamClosed();
        }
        return setupPromise(() -> JavaScriptEngine.UNDEFINED);
    }

    void setReader(final ReadableStreamDefaultReader reader) {
        reader_ = reader;
    }

    /**
     * Returns whether there are no more data.
     * @return {@code true} if everything was read
     */
    boolean isClosed() {
        return content_ != null && position_ >= content_.length;
    }

    /**
     * Returns whether there will be data (or the end) sometimes.
     * @return {@code false} if a read has to wait forever
     */
    boolean hasSource() {
        return content_ != null;
    }

    /**
     * Returns the next chunk.
     * @return the bytes or {@code null} if this stream is closed
     */
    byte[] nextChunk() {
        if (isClosed()) {
            return null;
        }
        final int end = Math.min(position_ + CHUNK_SIZE, content_.length);
        final byte[] chunk = Arrays.copyOfRange(content_, position_, end);
        position_ = end;
        return chunk;
    }
}
