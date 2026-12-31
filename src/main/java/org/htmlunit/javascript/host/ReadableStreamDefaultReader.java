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

import org.htmlunit.corejs.javascript.BaseFunction;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.NativePromise;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * JavaScript host object for {@code ReadableStreamDefaultReader}.
 *
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ReadableStreamDefaultReader">MDN Documentation</a>
 */
@JsxClass
public class ReadableStreamDefaultReader extends HtmlUnitScriptable {

    private static final String RELEASED = "This readable stream reader has been released and cannot be used to ";

    /** {@code null} if released. */
    private ReadableStream stream_;

    private NativePromise closed_;
    /** The functions to settle {@link #closed_}; {@code null} if already settled. */
    private Function resolveClosed_;
    private Function rejectClosed_;

    /**
     * Creates an instance of this object.
     * @param stream the stream to read from
     */
    @JsxConstructor(requiredArguments = 1)
    public void jsConstructor(final Object stream) {
        if (!(stream instanceof ReadableStream)) {
            throw JavaScriptEngine.typeError("Failed to construct 'ReadableStreamDefaultReader': "
                    + "parameter 1 is not of type 'ReadableStream'.");
        }
        acquire((ReadableStream) stream, "construct 'ReadableStreamDefaultReader'");
    }

    void acquire(final ReadableStream stream, final String action) {
        if (stream.isLocked()) {
            throw JavaScriptEngine.typeError("Failed to " + action + ": ReadableStreamDefaultReader constructor "
                    + "can only accept readable streams that are not yet locked to a reader");
        }
        stream_ = stream;
        stream_.setReader(this);
    }

    /**
     * Returns a promise for the next chunk.
     * @return a promise for an object with the properties done and value
     */
    @JsxFunction
    public NativePromise read() {
        if (stream_ == null) {
            return rejectWithTypeError("Failed to execute 'read' on "
                    + "'ReadableStreamDefaultReader': " + RELEASED + "read from its previous owner stream");
        }
        if (!stream_.hasSource()) {
            return newPendingPromise(false);
        }

        final byte[] chunk = stream_.nextChunk();
        final Scriptable result = JavaScriptEngine.newObject(getParentScope());
        result.put("done", result, chunk == null);
        result.put("value", result, chunk == null
                                        ? JavaScriptEngine.UNDEFINED
                                        : JavaScriptEngine.newUint8Array(getParentScope(), chunk));
        final NativePromise promise = setupPromise(() -> result);
        if (resolveClosed_ != null && stream_.isClosed()) {
            // resolved by another promise; like in the browsers, the callbacks for this read are called first
            settleClosed(resolveClosed_, setupPromise(() -> JavaScriptEngine.UNDEFINED));
        }
        return promise;
    }

    /**
     * Cancels the stream; the remaining data are dropped.
     *
     * @param reason the reason
     * @return a promise
     */
    @JsxFunction(length = 0)
    public NativePromise cancel(final Object reason) {
        if (stream_ == null) {
            return rejectWithTypeError("Failed to execute 'cancel' on "
                    + "'ReadableStreamDefaultReader': " + RELEASED + "cancel its previous owner stream");
        }
        return stream_.cancelImpl();
    }

    /**
     * Releases the lock on the stream.
     */
    @JsxFunction
    public void releaseLock() {
        if (stream_ == null) {
            return;
        }
        stream_.setReader(null);
        stream_ = null;

        if (rejectClosed_ == null) {
            // not requested or already resolved
            closed_ = null;
        }
        else {
            settleClosed(rejectClosed_, JavaScriptEngine.toErrorObject(
                    JavaScriptEngine.typeError(RELEASED + "monitor the stream's state"), getParentScope()));
        }
    }

    /**
     * Returns a promise that is resolved if the stream is closed.
     * @return the promise
     */
    @JsxGetter
    public NativePromise getClosed() {
        if (closed_ == null) {
            if (stream_ == null) {
                closed_ = rejectWithTypeError(RELEASED + "monitor the stream's state");
            }
            else if (stream_.isClosed()) {
                closed_ = setupPromise(() -> JavaScriptEngine.UNDEFINED);
            }
            else {
                closed_ = newPendingPromise(true);
            }
        }
        return closed_;
    }

    void streamClosed() {
        if (resolveClosed_ != null) {
            settleClosed(resolveClosed_, JavaScriptEngine.UNDEFINED);
        }
    }

    private void settleClosed(final Function function, final Object value) {
        resolveClosed_ = null;
        rejectClosed_ = null;
        function.call(Context.getCurrentContext(), getParentScope(), this, new Object[] {value});
    }

    private NativePromise rejectWithTypeError(final String message) {
        return setupRejectedPromise(() -> JavaScriptEngine.toErrorObject(
                JavaScriptEngine.typeError(message), getParentScope()));
    }

    private NativePromise newPendingPromise(final boolean forClosed) {
        final BaseFunction executor = new BaseFunction(getParentScope()) {
            @Override
            public Object call(final Context cx, final Object nt, final VarScope scope,
                    final Object thisObj, final Object[] args) {
                if (forClosed) {
                    resolveClosed_ = (Function) args[0];
                    rejectClosed_ = (Function) args[1];
                }
                return JavaScriptEngine.UNDEFINED;
            }
        };
        return (NativePromise) JavaScriptEngine.newObject(getParentScope(), "Promise", new Object[] {executor});
    }
}
