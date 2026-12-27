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
package org.htmlunit.javascript.host.dom;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomText;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * A JavaScript object for {@code Text}.
 *
 * @author David K. Taylor
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Chuck Dumont
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Text">MDN Documentation</a>
 */
@JsxClass(domClass = DomText.class)
public class Text extends CharacterData {

    /**
     * JavaScript constructor.
     *
     * @param data the optional data
     */
    @JsxConstructor
    public void jsConstructor(final Object data) {
        initNode(DomText::new, data);
    }

    /**
     * Splits this node into two nodes at the given offset.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments (the offset)
     * @param function the function
     * @return the new node, the next sibling of this node
     * @see <a href="https://dom.spec.whatwg.org/#dom-text-splittext">DOM Standard - splitText()</a>
     */
    @JsxFunction
    public static HtmlUnitScriptable splitText(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        final Text node = (Text) getThis(thisObj, args, 1, "splitText");
        final int offset = node.toOffset(args[0], "splitText");
        return node.getScriptableFor(((DomText) node.getDomNodeOrDie()).splitText(offset));
    }

    /**
     * Returns the {@code wholeText} property.
     * @return the {@code wholeText} property
     */
    @JsxGetter
    public String getWholeText() {
        return ((DomText) getDomNodeOrDie()).getWholeText();
    }
}
