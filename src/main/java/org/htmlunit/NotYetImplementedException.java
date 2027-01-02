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

/**
 * Thrown if a method is not yet implemented for some reason
 * but at least available from js.
 *
 * @author Ronald Brill
 *
 * @deprecated as of version 6.0.0; this is no longer used by HtmlUnit
 */
@Deprecated(since = "6.0.0", forRemoval = true)
public class NotYetImplementedException extends RuntimeException {

    /**
     * Creates a new instance.
     * @param method the not yet implemented method
     */
    public NotYetImplementedException(final String method) {
        super("Method '" + method + "' is not yet implemented.");
    }
}
