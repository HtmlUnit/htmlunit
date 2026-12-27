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

import static org.htmlunit.BrowserVersionFeatures.JS_SCRIPT_SUPPORTS_SPECULATIONRULES;
import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomText;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlScript;
import org.htmlunit.html.ScriptElement;
import org.htmlunit.html.ScriptElementSupport;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.configuration.JsxStaticFunction;
import org.htmlunit.javascript.host.dom.DOMTokenList;
import org.htmlunit.javascript.host.dom.Node;

/**
 * The JavaScript object that represents an {@code HTMLScriptElement}.
 *
 * @author Daniel Gredler
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlScript.class)
public class HTMLScriptElement extends HTMLElement {

    private DOMTokenList blocking_;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns whether the browser supports the given type of script.
     *
     * @param cx the current context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments (the type)
     * @param funObj the function
     * @return {@code true} if the type is supported
     *
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/supports_static">
     *     MDN Documentation</a>
     */
    @JsxStaticFunction
    public static boolean supports(final Context cx, final VarScope scope, final Scriptable thisObj,
            final Object[] args, final Function funObj) {
        if (args.length < 1) {
            throw JavaScriptEngine.typeError("Failed to execute 'supports' on 'HTMLScriptElement': "
                    + "1 argument required, but only 0 present.");
        }

        return switch (JavaScriptEngine.toString(args[0])) {
            case "classic", "module", "importmap" -> true;
            case "speculationrules", "webbundle" ->
                getWindow(funObj).getBrowserVersion().hasFeature(JS_SCRIPT_SUPPORTS_SPECULATIONRULES);
            default -> false;
        };
    }

    /**
     * Returns the {@code src} property.
     * @return the {@code src} property
     */
    @JsxGetter
    public String getSrc() {
        return getUrlAttribute("src");
    }

    /**
     * Sets the {@code src} property.
     * @param src the {@code src} property value
     */
    @JsxSetter
    public void setSrc(final String src) {
        getDomNodeOrDie().setAttribute(DomElement.SRC_ATTRIBUTE, src);
    }

    /**
     * Returns the {@code text} property.
     * @return the {@code text} property
     */
    @JsxGetter
    public String getText() {
        final StringBuilder scriptCode = new StringBuilder();
        for (final DomNode node : getDomNodeOrDie().getChildren()) {
            if (node instanceof DomText domText) {
                scriptCode.append(domText.getData());
            }
        }
        return scriptCode.toString();
    }

    /**
     * Sets the {@code text} property.
     * @param text the {@code text} property value
     */
    @JsxSetter
    public void setText(final String text) {
        final HtmlElement htmlElement = getDomNodeOrDie();
        htmlElement.removeAllChildren();
        final DomNode textChild = new DomText(htmlElement.getPage(), text);
        htmlElement.appendChild(textChild);

        ScriptElementSupport.executeScriptIfNeeded((ScriptElement) htmlElement, false, false);
    }

    /**
     * Returns the {@code type} property.
     * @return the {@code type} property
     */
    @JsxGetter
    public String getType() {
        return getDomNodeOrDie().getAttributeDirect(DomElement.TYPE_ATTRIBUTE);
    }

    /**
     * Sets the {@code type} property.
     * @param type the {@code type} property value
     */
    @JsxSetter
    public void setType(final String type) {
        getDomNodeOrDie().setAttribute(DomElement.TYPE_ATTRIBUTE, type);
    }

    /**
     * Overwritten for special handling.
     *
     * @param childObject the node to add to this node
     * @return the newly added child node
     */
    @Override
    public Node appendChild(final Object childObject) {
        final HtmlElement tmpScript = getDomNodeOrDie();
        final boolean wasEmpty = tmpScript.getFirstChild() == null;
        final Node node = super.appendChild(childObject);

        if (wasEmpty) {
            ScriptElementSupport.executeScriptIfNeeded((ScriptElement) tmpScript, false, false);
        }
        return node;
    }

    /**
     * Returns the {@code async} property.
     * @return the {@code async} property
     */
    @JsxGetter
    public boolean isAsync() {
        return getDomNodeOrDie().hasAttribute("async");
    }

    /**
     * Sets the {@code async} property.
     * @param async the {@code async} property value
     */
    @JsxSetter
    public void setAsync(final boolean async) {
        if (async) {
            getDomNodeOrDie().setAttribute("async", "");
        }
        else {
            getDomNodeOrDie().removeAttribute("async");
        }
    }

    /**
     * Returns the {@code charset} property.
     *
     * @return the value of the {@code charset} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/charset">MDN Documentation</a>
     */
    @JsxGetter
    public String getCharset() {
        return getDomNodeOrDie().getAttributeDirect("charset");
    }

    /**
     * Sets the {@code charset} property.
     *
     * @param charset the new value
     */
    @JsxSetter
    public void setCharset(final String charset) {
        getDomNodeOrDie().setAttribute("charset", charset);
    }

    /**
     * Returns the {@code event} property.
     *
     * @return the value of the {@code event} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/event">MDN Documentation</a>
     */
    @JsxGetter
    public String getEvent() {
        return getDomNodeOrDie().getAttributeDirect("event");
    }

    /**
     * Sets the {@code event} property.
     *
     * @param event the new value
     */
    @JsxSetter
    public void setEvent(final String event) {
        getDomNodeOrDie().setAttribute("event", event);
    }

    /**
     * Returns the {@code htmlFor} property.
     *
     * @return the value of the {@code for} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/htmlFor">MDN Documentation</a>
     */
    @JsxGetter
    public String getHtmlFor() {
        return getDomNodeOrDie().getAttributeDirect("for");
    }

    /**
     * Sets the {@code htmlFor} property.
     *
     * @param htmlFor the new value
     */
    @JsxSetter
    public void setHtmlFor(final String htmlFor) {
        getDomNodeOrDie().setAttribute("for", htmlFor);
    }

    /**
     * Returns the {@code integrity} property.
     *
     * @return the value of the {@code integrity} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/integrity">MDN Documentation</a>
     */
    @JsxGetter
    public String getIntegrity() {
        return getDomNodeOrDie().getAttributeDirect("integrity");
    }

    /**
     * Sets the {@code integrity} property.
     *
     * @param integrity the new value
     */
    @JsxSetter
    public void setIntegrity(final String integrity) {
        getDomNodeOrDie().setAttribute("integrity", integrity);
    }

    /**
     * Returns the {@code defer} property.
     *
     * @return {@code true} if the {@code defer} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/defer">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isDefer() {
        return getDomNodeOrDie().hasAttribute("defer");
    }

    /**
     * Sets the {@code defer} property.
     *
     * @param defer the new value
     */
    @JsxSetter
    public void setDefer(final boolean defer) {
        setBooleanAttribute("defer", defer);
    }

    /**
     * Returns the {@code noModule} property.
     *
     * @return {@code true} if the {@code nomodule} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/noModule">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isNoModule() {
        return getDomNodeOrDie().hasAttribute("nomodule");
    }

    /**
     * Sets the {@code noModule} property.
     *
     * @param noModule the new value
     */
    @JsxSetter
    public void setNoModule(final boolean noModule) {
        setBooleanAttribute("nomodule", noModule);
    }

    /**
     * Returns the {@code crossOrigin} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/crossOrigin">MDN Documentation</a>
     */
    @JsxGetter
    public String getCrossOrigin() {
        return getCrossOriginAttribute();
    }

    /**
     * Sets the {@code crossOrigin} property.
     *
     * @param crossOrigin the new value
     */
    @JsxSetter
    public void setCrossOrigin(final Object crossOrigin) {
        setNullableAttribute("crossorigin", crossOrigin);
    }

    /**
     * Returns the {@code fetchPriority} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/fetchPriority">MDN Documentation</a>
     */
    @JsxGetter
    public String getFetchPriority() {
        return getKeywordAttribute("fetchpriority", "auto", "auto", "high", "low");
    }

    /**
     * Sets the {@code fetchPriority} property.
     *
     * @param fetchPriority the new value
     */
    @JsxSetter
    public void setFetchPriority(final String fetchPriority) {
        getDomNodeOrDie().setAttribute("fetchpriority", fetchPriority);
    }

    /**
     * Returns the {@code referrerPolicy} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/referrerPolicy">MDN Documentation</a>
     */
    @JsxGetter
    public String getReferrerPolicy() {
        return getReferrerPolicyAttribute();
    }

    /**
     * Sets the {@code referrerPolicy} property.
     *
     * @param referrerPolicy the new value
     */
    @JsxSetter
    public void setReferrerPolicy(final Object referrerPolicy) {
        setNullableAttribute("referrerpolicy", referrerPolicy);
    }

    /**
     * Returns the {@code blocking} property.
     *
     * @return the live list with the tokens of the {@code blocking} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLScriptElement/blocking">MDN Documentation</a>
     */
    @JsxGetter({CHROME, EDGE, FF})
    public DOMTokenList getBlocking() {
        if (blocking_ == null) {
            blocking_ = new DOMTokenList(this, "blocking");
        }
        return blocking_;
    }

    /**
     * Sets the {@code blocking} property; like in the browsers this sets the attribute.
     *
     * @param blocking the new value
     */
    @JsxSetter({CHROME, EDGE, FF})
    public void setBlocking(final Object blocking) {
        getDomNodeOrDie().setAttribute("blocking", JavaScriptEngine.toString(blocking));
    }
}
