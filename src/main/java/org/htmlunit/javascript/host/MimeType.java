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

import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * JavaScript host object for {@code MimeType}.
 *
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/MimeType">MDN Documentation</a>
 */
@JsxClass
public class MimeType extends HtmlUnitScriptable {

    private String description_;
    private String suffixes_;
    private String type_;
    private Plugin enabledPlugin_;

    /**
     * Creates an instance.
     */
    public MimeType() {
        super();
    }

    /**
     * Creates an instance of this object.
     */
    @JsxConstructor
    public void jsConstructor() {
        throw JavaScriptEngine.typeErrorIllegalConstructor();
    }

    /**
     * Creates an instance with the given properties.
     *
     * @param type the MIME type string
     * @param description the human-readable description
     * @param suffixes the file suffixes associated with this MIME type
     * @param plugin the plugin that handles this MIME type
     */
    public MimeType(final String type, final String description, final String suffixes, final Plugin plugin) {
        super();
        type_ = type;
        description_ = description;
        suffixes_ = suffixes;
        enabledPlugin_ = plugin;
    }

    /**
     * Returns the MIME type's description.
     *
     * @return the description
     */
    @JsxGetter
    public String getDescription() {
        return description_;
    }

    /**
     * Returns the file suffixes associated with this MIME type.
     *
     * @return the suffixes
     */
    @JsxGetter
    public String getSuffixes() {
        return suffixes_;
    }

    /**
     * Returns the MIME type string.
     *
     * @return the MIME type
     */
    @JsxGetter
    public String getType() {
        return type_;
    }

    /**
     * Returns the plugin that handles this MIME type.
     *
     * @return the enabled plugin
     */
    @JsxGetter
    public Plugin getEnabledPlugin() {
        return enabledPlugin_;
    }
}
