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
package org.htmlunit.javascript.host.abort;

import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * The JavaScript object {@code AbortController}.
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/AbortController">MDN Documentation</a>
 * @author Ronald Brill
 */
@JsxClass
public class AbortController extends HtmlUnitScriptable {

    private AbortSignal signal_;

    /**
     * JavaScript constructor.
     */
    @JsxConstructor
    public void jsConstructor() {
        signal_ = AbortSignal.newSignal(this);
    }

    /**
     * Returns the {@link AbortSignal} associated with this controller.
     * @return the {@link AbortSignal}
     */
    @JsxGetter
    public AbortSignal getSignal() {
        return signal_;
    }

    /**
     * Aborts an asynchronous operation before it has completed. This is able to abort fetch requests,
     * consumption of any response bodies, and streams.
     *
     * @param reason the reason (an {@code AbortError} if {@code undefined})
     */
    @JsxFunction(length = 0)
    public void abort(final Object reason) {
        signal_.signalAbort(reason);
    }
}
