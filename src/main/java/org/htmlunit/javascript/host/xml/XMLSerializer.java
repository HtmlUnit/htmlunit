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
package org.htmlunit.javascript.host.xml;

import org.htmlunit.html.serializer.XmlMarkupSerializer;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.host.dom.Attr;
import org.htmlunit.javascript.host.dom.Node;

/**
 * JavaScript host object for {@code XMLSerializer}.
 *
 * <p>Uses the XML serialization of {@link XmlMarkupSerializer} (like innerHTML/outerHTML
 * of XHTML and XML documents).</p>
 *
 * @author Ahmed Ashour
 * @author Darrell DeBoer
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/XMLSerializer">MDN Documentation</a>
 * @see <a href="https://w3c.github.io/DOM-Parsing/#the-xmlserializer-interface">DOM Parsing and Serialization</a>
 */
@JsxClass
public class XMLSerializer extends HtmlUnitScriptable {

    /**
     * Creates an instance of this object.
     */
    @JsxConstructor
    public void jsConstructor() {
        // nothing to do
    }

    /**
     * Serializes the subtree rooted at the specified node to a string.
     *
     * @param root the root of the subtree to serialize (may be any node, including a document)
     * @return the serialized XML string
     */
    @JsxFunction
    public String serializeToString(final Object root) {
        if (!(root instanceof Node node)) {
            throw JavaScriptEngine.typeError("Failed to execute 'serializeToString' on 'XMLSerializer': "
                    + "parameter 1 is not of type 'Node'.");
        }

        // the serialization of an attribute is the empty string
        if (node instanceof Attr) {
            return "";
        }

        return XmlMarkupSerializer.serialize(node.getDomNodeOrDie(), getBrowserVersion());
    }
}
