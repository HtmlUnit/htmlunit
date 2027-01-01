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
package org.htmlunit.javascript.host.html;

import org.htmlunit.SgmlPage;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlAudio;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;

/**
 * The JavaScript object {@code HTMLAudioElement}.
 *
 * @author Ronald Brill
 * @author Ahmed Ashour
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLAudioElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlAudio.class)
public class HTMLAudioElement extends HTMLMediaElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * The constructor {@code Audio()}.
     *
     * @param src the optional url
     * @see <a href="https://html.spec.whatwg.org/multipage/media.html#dom-audio">HTML Standard - Audio()</a>
     */
    public void jsConstructorAudio(final Object src) {
        final SgmlPage page = (SgmlPage) getWindow().getWebWindow().getEnclosedPage();
        final DomElement audio = (DomElement) page.createElement(HtmlAudio.TAG_NAME);
        audio.setScriptableObject(this);
        setDomNode(audio);

        audio.setAttribute("preload", "auto");
        if (!JavaScriptEngine.isUndefined(src)) {
            audio.setAttribute(DomElement.SRC_ATTRIBUTE, JavaScriptEngine.toString(src));
        }
    }

    @Override
    protected String getNodeNameCustomize() {
        return "AUDIO";
    }
}
