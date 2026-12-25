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
package org.htmlunit.javascript.host.html;

import org.htmlunit.html.HtmlTemplate;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.DocumentFragment;

/**
 * The JavaScript object {@code HTMLTemplateElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTemplateElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlTemplate.class)
public class HTMLTemplateElement extends HTMLElement {

    private DocumentFragment content_;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the value of the {@code content} property.
     * @return the value of the {@code content} property
     */
    @JsxGetter
    public DocumentFragment getContent() {
        if (content_ == null) {
            final DocumentFragment result = initHostObject(new DocumentFragment());
            result.setDomNode(((HtmlTemplate) getDomNodeOrDie()).getContent());
            content_ = result;
        }
        return content_;
    }

    /**
     * Returns the {@code shadowRootClonable} property.
     *
     * @return {@code true} if the {@code shadowrootclonable} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTemplateElement/shadowRootClonable">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isShadowRootClonable() {
        return getDomNodeOrDie().hasAttribute("shadowrootclonable");
    }

    /**
     * Sets the {@code shadowRootClonable} property.
     *
     * @param shadowRootClonable the new value
     */
    @JsxSetter
    public void setShadowRootClonable(final boolean shadowRootClonable) {
        setBooleanAttribute("shadowrootclonable", shadowRootClonable);
    }

    /**
     * Returns the {@code shadowRootDelegatesFocus} property.
     *
     * @return {@code true} if the {@code shadowrootdelegatesfocus} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTemplateElement/shadowRootDelegatesFocus">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isShadowRootDelegatesFocus() {
        return getDomNodeOrDie().hasAttribute("shadowrootdelegatesfocus");
    }

    /**
     * Sets the {@code shadowRootDelegatesFocus} property.
     *
     * @param shadowRootDelegatesFocus the new value
     */
    @JsxSetter
    public void setShadowRootDelegatesFocus(final boolean shadowRootDelegatesFocus) {
        setBooleanAttribute("shadowrootdelegatesfocus", shadowRootDelegatesFocus);
    }

    /**
     * Returns the {@code shadowRootSerializable} property.
     *
     * @return {@code true} if the {@code shadowrootserializable} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTemplateElement/shadowRootSerializable">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isShadowRootSerializable() {
        return getDomNodeOrDie().hasAttribute("shadowrootserializable");
    }

    /**
     * Sets the {@code shadowRootSerializable} property.
     *
     * @param shadowRootSerializable the new value
     */
    @JsxSetter
    public void setShadowRootSerializable(final boolean shadowRootSerializable) {
        setBooleanAttribute("shadowrootserializable", shadowRootSerializable);
    }

    /**
     * Returns the {@code shadowRootMode} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTemplateElement/shadowRootMode">MDN Documentation</a>
     */
    @JsxGetter
    public String getShadowRootMode() {
        return getKeywordAttribute("shadowrootmode", "", "", "open", "closed");
    }

    /**
     * Sets the {@code shadowRootMode} property.
     *
     * @param shadowRootMode the new value
     */
    @JsxSetter
    public void setShadowRootMode(final String shadowRootMode) {
        getDomNodeOrDie().setAttribute("shadowrootmode", shadowRootMode);
    }
}
