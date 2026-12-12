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

import java.io.IOException;

import org.apache.commons.logging.LogFactory;
import org.htmlunit.WebClient;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomShadowRoot;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.Element;
import org.htmlunit.util.StringUtils;
import org.xml.sax.SAXException;

/**
 * A JavaScript object for {@code ShadowRoot}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ShadowRoot">MDN Documentation</a>
 * @see <a href="https://dom.spec.whatwg.org/#interface-shadowroot">DOM Standard - ShadowRoot</a>
 */
@JsxClass(domClass = DomShadowRoot.class)
public class ShadowRoot extends DocumentFragment {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DomShadowRoot getDomNodeOrDie() {
        return (DomShadowRoot) super.getDomNodeOrDie();
    }

    /**
     * Returns the mode.
     * @return the mode ('open' or 'closed')
     */
    @JsxGetter
    public String getMode() {
        return getDomNodeOrDie().getMode();
    }

    /**
     * Returns the host.
     * @return the host
     */
    @JsxGetter
    public Element getHost() {
        return getDomNodeOrDie().getHost().getScriptableObject();
    }

    /**
     * Returns the delegatesFocus flag.
     * @return the delegatesFocus flag
     */
    @JsxGetter
    public boolean isDelegatesFocus() {
        return getDomNodeOrDie().isDelegatesFocus();
    }

    /**
     * Returns the slotAssignment.
     * @return the slotAssignment ('named' or 'manual')
     */
    @JsxGetter
    public String getSlotAssignment() {
        return getDomNodeOrDie().getSlotAssignment();
    }

    /**
     * Returns the clonable flag.
     * @return the clonable flag
     */
    @JsxGetter
    public boolean isClonable() {
        return getDomNodeOrDie().isClonable();
    }

    /**
     * Returns the serializable flag.
     * @return the serializable flag
     */
    @JsxGetter
    public boolean isSerializable() {
        return getDomNodeOrDie().isSerializable();
    }

    /**
     * Returns the element with the focus inside this shadow tree (retargeted).
     * @return the active element or {@code null}
     */
    @JsxGetter
    public Element getActiveElement() {
        final DomShadowRoot shadowRoot = getDomNodeOrDie();
        if (!(shadowRoot.getPage() instanceof HtmlPage page)) {
            return null;
        }
        final DomElement focused = page.getFocusedElement();
        if (focused == null) {
            return null;
        }
        final DomNode retargeted = DomNode.retarget(focused, shadowRoot);
        if (retargeted != null && retargeted.getRootNode(false) == shadowRoot) {
            return retargeted.getScriptableObject();
        }
        return null;
    }

    /**
     * Returns the innerHTML.
     * @return the innerHTML
     */
    @JsxGetter
    public String getInnerHTML() {
        return getHost().getInnerHTMLOfShadowRoot(getDomNodeOrDie(), null);
    }

    /**
     * Replaces the children with the parsed HTML.
     * @param value the HTML
     */
    @JsxSetter
    public void setInnerHTML(final Object value) {
        final DomShadowRoot shadowRoot = getDomNodeOrDie();
        shadowRoot.removeAllChildren();

        if (value == null) {
            return;
        }
        final String html = JavaScriptEngine.toString(value);
        if (StringUtils.isEmptyString(html)) {
            return;
        }

        final WebClient webClient = shadowRoot.getPage().getWebClient();
        try {
            webClient.getPageCreator().getHtmlParser()
                .parseFragment(webClient, shadowRoot, shadowRoot.getHost(), html, false);
        }
        catch (final IOException | SAXException e) {
            LogFactory.getLog(ShadowRoot.class).error("Unexpected exception occurred while parsing HTML snippet", e);
            throw JavaScriptEngine.reportRuntimeError("Unexpected exception occurred while parsing HTML snippet: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Returns the contents of this shadow root as HTML.
     *
     * @param options the options (serializableShadowRoots, shadowRoots)
     * @return the contents of this shadow root as HTML
     */
    @JsxFunction
    public String getHTML(final Object options) {
        return getHost().getInnerHTMLOfShadowRoot(getDomNodeOrDie(), options);
    }

    /**
     * Replaces the children with the parsed HTML.
     * @param value the HTML
     */
    @JsxFunction
    public void setHTMLUnsafe(final Object value) {
        setInnerHTML(value);
    }

    /**
     * Returns the {@code onslotchange} event handler.
     * @return the {@code onslotchange} event handler
     */
    @JsxGetter
    public Function getOnslotchange() {
        return getEventHandler("slotchange");
    }

    /**
     * Sets the {@code onslotchange} event handler.
     * @param slotchange the {@code onslotchange} event handler
     */
    @JsxSetter
    public void setOnslotchange(final Object slotchange) {
        setEventHandler("slotchange", slotchange);
    }
}
