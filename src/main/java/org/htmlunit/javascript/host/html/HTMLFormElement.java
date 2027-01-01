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

import static org.htmlunit.BrowserVersionFeatures.JS_FORM_DISPATCHEVENT_SUBMITS;
import static org.htmlunit.BrowserVersionFeatures.JS_LEGACY_NAMED_PROPERTIES_PERMANENT;

import java.io.Serializable;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.htmlunit.FormEncodingType;
import org.htmlunit.WebAssert;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlAttributeChangeEvent;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlImage;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.SubmittableElement;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.configuration.JsxSymbol;
import org.htmlunit.javascript.host.dom.AbstractList.EffectOnCache;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.dom.DOMTokenList;
import org.htmlunit.javascript.host.dom.RadioNodeList;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.util.MimeType;

/**
 * A JavaScript object {@code HTMLFormElement}.
 *
 * @author Mike Bowler
 * @author Daniel Gredler
 * @author Kent Tong
 * @author Chris Erskine
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Sudhan Moghe
 * @author Ronald Brill
 * @author Frank Danek
 * @author Lai Quang Duong
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFormElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlForm.class)
public class HTMLFormElement extends HTMLElement implements Function {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the value of the property {@code name}.
     * @return the value of this property
     */
    @JsxGetter
    @Override
    public String getName() {
        return getHtmlForm().getNameAttribute();
    }

    /**
     * Sets the value of the property {@code name}.
     * @param name the new value
     */
    @JsxSetter
    @Override
    public void setName(final String name) {
        getHtmlForm().setNameAttribute(name);
    }

    /**
     * Returns the value of the property {@code elements}.
     * @return the value of this property
     */
    @JsxGetter
    public HTMLFormControlsCollection getElements() {
        final HtmlForm htmlForm = getHtmlForm();

        final HTMLFormControlsCollection elements = new HTMLFormControlsCollection(htmlForm, false) {
            @Override
            protected Object getWithPreemption(final String name) {
                final List<HtmlElement> elementsForName = findElements(name);
                if (elementsForName.isEmpty()) {
                    return NOT_FOUND;
                }
                if (elementsForName.size() == 1) {
                    return getScriptableFor(elementsForName.get(0));
                }

                final List<DomNode> nodes = new ArrayList<>(elementsForName);
                final RadioNodeList nodeList = new RadioNodeList(getHtmlForm(), nodes);
                nodeList.setElementsSupplier(
                        (Supplier<List<DomNode>> & Serializable) () -> new ArrayList<>(findElements(name)));
                return nodeList;
            }
        };

        elements.setElementsSupplier(
                (Supplier<List<DomNode>> & Serializable)
                () -> {
                    final DomNode domNode = getDomNodeOrNull();
                    if (domNode == null) {
                        return new ArrayList<>();
                    }
                    return new ArrayList<>(((HtmlForm) domNode).getElementsJS());
                });

        elements.setEffectOnCacheFunction(
                (java.util.function.Function<HtmlAttributeChangeEvent, EffectOnCache> & Serializable)
                event -> EffectOnCache.NONE);

        return elements;
    }

    /**
     * Returns the {@code Symbol.iterator} function that allows iterating over the form's elements.
     * @return the Iterator symbol
     */
    @JsxSymbol
    public Scriptable iterator() {
        return getElements().iterator();
    }

    /**
     * Returns the value of the property {@code length}.
     * Does not count input {@code type=image} elements
     * (<a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFormElement/length">MDN doc</a>)
     * @return the value of this property
     */
    @JsxGetter
    public int getLength() {
        return getElements().getLength();
    }

    /**
     * Returns the value of the property {@code action}.
     * @return the value of this property
     */
    @JsxGetter
    public String getAction() {
        final String action = getHtmlForm().getActionAttribute();

        try {
            final HtmlPage page = (HtmlPage) getHtmlForm().getPage();
            return serializeUrl(page, page.getFullyQualifiedUrl(action));
        }
        catch (final MalformedURLException ignored) {
            // nothing, return action attribute
        }
        return action;
    }

    /**
     * Sets the value of the property {@code action}.
     * @param action the new value
     */
    @JsxSetter
    public void setAction(final String action) {
        WebAssert.notNull("action", action);
        getHtmlForm().setActionAttribute(action);
    }

    /**
     * Returns the value of the property {@code method}.
     * @return the value of this property
     */
    @JsxGetter
    public String getMethod() {
        return getKeywordAttribute("method", "get", "get", "get", "post", "dialog");
    }

    /**
     * Sets the value of the property {@code method}.
     * @param method the new value
     */
    @JsxSetter
    public void setMethod(final String method) {
        WebAssert.notNull("method", method);
        getHtmlForm().setMethodAttribute(method);
    }

    /**
     * Returns the value of the property {@code target}.
     * @return the value of this property
     */
    @JsxGetter
    public String getTarget() {
        return getHtmlForm().getTargetAttribute();
    }

    /**
     * Sets the value of the property {@code target}.
     * @param target the new value
     */
    @JsxSetter
    public void setTarget(final String target) {
        WebAssert.notNull("target", target);
        getHtmlForm().setTargetAttribute(target);
    }

    /**
     * Returns the value of the property {@code rel}.
     * @return the value of this property
     */
    @JsxGetter
    public String getRel() {
        return getHtmlForm().getRelAttribute();
    }

    /**
     * Sets the value of the property {@code rel}.
     * @param rel the new value
     */
    @JsxSetter
    public void setRel(final String rel) {
        getHtmlForm().setAttribute("rel", rel);
    }

    /**
     * Returns the {@code relList} attribute.
     * @return the {@code relList} attribute
     */
    @JsxGetter
    public DOMTokenList getRelList() {
        return getTokenList("rel");
    }

    /**
     * Sets the {@code relList} attribute.
     * @param rel the {@code relList} attribute value
     */
    @JsxSetter
    public void setRelList(final Object rel) {
        if (JavaScriptEngine.isUndefined(rel)) {
            setRel("undefined");
            return;
        }
        setRel(JavaScriptEngine.toString(rel));
    }

    /**
     * Returns the value of the property {@code enctype}.
     * @return the value of this property
     */
    @JsxGetter
    public String getEnctype() {
        final String defaultValue = FormEncodingType.URL_ENCODED.getName();
        return getKeywordAttribute("enctype", defaultValue, defaultValue,
                defaultValue, FormEncodingType.MULTIPART.getName(), MimeType.TEXT_PLAIN);
    }

    /**
     * Sets the value of the property {@code enctype}.
     * @param enctype the new value
     */
    @JsxSetter
    public void setEnctype(final String enctype) {
        WebAssert.notNull("encoding", enctype);
        getHtmlForm().setEnctypeAttribute(enctype);
    }

    /**
     * Returns the value of the property {@code encoding}.
     * @return the value of this property
     */
    @JsxGetter
    public String getEncoding() {
        return getEnctype();
    }

    /**
     * Sets the value of the property {@code encoding}.
     * @param encoding the new value
     */
    @JsxSetter
    public void setEncoding(final String encoding) {
        setEnctype(encoding);
    }

    /**
     * Returns the {@link HtmlForm} associated with this element.
     * @return the associated HtmlForm
     */
    public HtmlForm getHtmlForm() {
        return (HtmlForm) getDomNodeOrDie();
    }

    /**
     * Submits the form (at the end of the current script execution).
     */
    @JsxFunction
    public void submit() {
        getHtmlForm().submit(null);
    }

    /**
     * Submits the form like a click on the specified submit button. In contrast to {@link #submit()} the
     * form is validated and the submit event is fired.
     *
     * @param submitter the submit button whose attributes describe the method
     *        by which the form is to be submitted. This may be either an &lt;input&gt; element whose type
     *        attribute is submit or image, or a &lt;button&gt; element whose type attribute is submit.
     *        If this is omitted or {@code null}, the form is submitted without a submitter.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFormElement/requestSubmit">MDN
     *     Documentation</a>
     */
    @JsxFunction(length = 0)
    public void requestSubmit(final Object submitter) {
        if (submitter == null || JavaScriptEngine.isUndefined(submitter)) {
            getHtmlForm().requestSubmit(null);
            return;
        }

        if (!isSubmitButton(submitter)) {
            throw JavaScriptEngine.typeError(
                    "Failed to execute 'requestSubmit' on 'HTMLFormElement': "
                    + "The specified element is not a submit button.");
        }

        final HTMLElement submitButton = (HTMLElement) submitter;
        if (submitButton.getForm() != this) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "Failed to execute 'requestSubmit' on 'HTMLFormElement': "
                    + "The specified element is not owned by this form element.",
                    DOMException.NOT_FOUND_ERR);
        }

        getHtmlForm().requestSubmit((SubmittableElement) submitButton.getDomNodeOrDie());
    }

    /**
     * Returns whether the given object is a submit button.
     *
     * @param object the object to check
     * @return {@code true} if this is a submit button
     * @see <a href="https://html.spec.whatwg.org/multipage/forms.html#concept-submit-button">HTML Standard</a>
     */
    private static boolean isSubmitButton(final Object object) {
        if (object instanceof HTMLButtonElement button) {
            return "submit".equals(button.getType());
        }
        if (object instanceof HTMLInputElement input) {
            return "submit".equals(input.getType()) || "image".equals(input.getType());
        }
        return false;
    }

    /**
     * Resets this form.
     */
    @JsxFunction
    public void reset() {
        getHtmlForm().reset();
    }

    /**
     * Overridden to allow the retrieval of certain form elements by ID or name.
     * @see <a href="https://html.spec.whatwg.org/multipage/forms.html#dom-form-nameditem">
     *     HTML spec - form named item</a>
     *
     * @param name {@inheritDoc}
     * @return {@inheritDoc}
     */
    @Override
    protected Object getWithPreemption(final String name) {
        if (getDomNodeOrNull() == null) {
            return NOT_FOUND;
        }
        final List<HtmlElement> elements = findElements(name);

        if (elements.isEmpty()) {
            final HtmlElement element = getHtmlForm().getNamedElement(name);
            return element != null ? getScriptableFor(element) : NOT_FOUND;
        }
        if (elements.size() == 1) {
            final HtmlElement element = elements.get(0);
            getHtmlForm().registerPastName(name, element);
            return getScriptableFor(element);
        }
        final List<DomNode> nodes = new ArrayList<>(elements);

        final RadioNodeList nodeList = new RadioNodeList(getHtmlForm(), nodes);
        nodeList.setElementsSupplier(
                (Supplier<List<DomNode>> & Serializable)
                () -> new ArrayList<>(findElements(name)));
        return nodeList;
    }

    /**
     * Overridden to allow the retrieval of certain form elements by ID or name.
     *
     * @param name {@inheritDoc}
     * @param start {@inheritDoc}
     * @return {@inheritDoc}
     */
    @Override
    public boolean has(final String name, final Scriptable start) {
        if (super.has(name, start)) {
            return true;
        }

        return findFirstElement(name) != null;
    }

    /**
     * Overridden to allow the retrieval of certain form elements by ID or name.
     *
     * @param cx {@inheritDoc}
     * @param id {@inheritDoc}
     * @return {@inheritDoc}
     */
    @Override
    protected DescriptorInfo getOwnPropertyDescriptor(final Context cx, final Object id) {
        final DescriptorInfo descInfo = super.getOwnPropertyDescriptor(cx, id);
        if (descInfo != null) {
            return descInfo;
        }

        if (id instanceof CharSequence) {
            final HtmlElement element = findFirstElement(id.toString());
            if (element != null) {
                return ScriptableObject.buildDataDescriptor(element.getScriptableObject(),
                                            ScriptableObject.READONLY | ScriptableObject.DONTENUM);
            }
        }

        return null;
    }

    /**
     * Overridden because in some browsers the named properties can't be deleted.
     * {@inheritDoc}
     */
    @Override
    protected boolean isPermanent(final String name) {
        return getDomNodeOrNull() != null
                && getBrowserVersion().hasFeature(JS_LEGACY_NAMED_PROPERTIES_PERMANENT)
                && (findFirstElement(name) != null || getHtmlForm().getNamedElement(name) != null);
    }

    List<HtmlElement> findElements(final String name) {
        final List<HtmlElement> elements = new ArrayList<>();
        final HtmlForm form = (HtmlForm) getDomNodeOrNull();
        if (form == null || hasNoElementWithIdOrName(form, name)) {
            return elements;
        }

        for (final HtmlElement element : form.getElementsJS()) {
            if (name.equals(element.getId())
                    || name.equals(element.getAttributeDirect(DomElement.NAME_ATTRIBUTE))) {
                elements.add(element);
            }
        }

        // If no form fields are found, browsers are able to find img elements by ID or name.
        if (elements.isEmpty()) {
            for (final DomNode node : form.getHtmlElementDescendants()) {
                if (node instanceof HtmlImage img) {
                    if (name.equals(img.getId()) || name.equals(img.getNameAttribute())) {
                        elements.add(img);
                    }
                }
            }
        }

        return elements;
    }

    /**
     * The named properties of a form are looked up for every property access that is not
     * an own property (this includes all the properties of the prototype); searching all
     * the form elements (and the document because of the form attribute) every time is
     * expensive. For a form attached to the page the id/name index of the page is used to
     * check (cheap) if there is any element with this id or name at all.
     *
     * @param form the form
     * @param name the id or name
     * @return {@code true} if there is definitely no element with this id or name
     */
    private static boolean hasNoElementWithIdOrName(final HtmlForm form, final String name) {
        return form.isAttachedToPage()
                && form.getPage() instanceof HtmlPage page
                && !page.hasElementWithIdOrName(name);
    }

    private HtmlElement findFirstElement(final String name) {
        final HtmlForm form = (HtmlForm) getDomNodeOrNull();
        if (form == null || hasNoElementWithIdOrName(form, name)) {
            return null;
        }

        for (final HtmlElement node : form.getElementsJS()) {
            if (name.equals(node.getId())
                    || name.equals(node.getAttributeDirect(DomElement.NAME_ATTRIBUTE))) {
                return node;
            }
        }

        // If no form fields are found, browsers are able to find img elements by ID or name.
        for (final DomNode node : form.getHtmlElementDescendants()) {
            if (node instanceof HtmlImage img) {
                if (name.equals(img.getId()) || name.equals(img.getNameAttribute())) {
                    return img;
                }
            }
        }

        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected int getIndexedPropertyCount() {
        if (getDomNodeOrNull() == null) {
            return 0;
        }
        return getLength();
    }

    /**
     * Returns the specified indexed property.
     * @param index the index of the property
     * @param start the scriptable object that was originally queried for this property
     * @return the property
     */
    @Override
    public Object get(final int index, final Scriptable start) {
        if (getDomNodeOrNull() == null) {
            return NOT_FOUND; // typically for the prototype
        }
        return getElements().get(index, ((HTMLFormElement) start).getElements());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object call(final Context cx, final VarScope scope, final Object thisObj, final Object[] args) {
        throw JavaScriptEngine.typeError("Not a function.");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Scriptable construct(final Context cx, final Object nt, final VarScope scope, final Object[] args) {
        throw JavaScriptEngine.typeError("Not a function.");
    }

    @Override
    public boolean dispatchEvent(final Event event) {
        final boolean result = super.dispatchEvent(event);

        // the submit is the default action of the event; nothing to do if canceled
        if (result
                && Event.TYPE_SUBMIT.equals(event.getType())
                && getBrowserVersion().hasFeature(JS_FORM_DISPATCHEVENT_SUBMITS)) {
            submit();
        }
        return result;
    }

    /**
     * Checks whether the element has any constraints and whether it satisfies them.
     * <p>
     * NOTE: this deliberately does NOT go through each control's JS peer/host
     * object -- the org.htmlunit.html (DOM) layer is not permitted to reach
     * back up into org.htmlunit.javascript.host.*. Instead,
     * {@link ValidatableHTMLElement#doCheckValidity(HtmlElement)} operates
     * purely on the Java HtmlElement side, firing the 'invalid' event directly
     * via the element itself; this still reaches any 'invalid' listeners
     * attached via addEventListener, since event dispatch doesn't require
     * going through a specific JS peer to notify listeners.
     * </p>
     * @return {@code true} if every one of the form's validatable controls is valid
     */
    @JsxFunction
    public boolean checkValidity() {
        boolean allValid = true;
        for (final HtmlElement element : ((HtmlForm) getDomNodeOrDie()).getFormElements()) {
            final boolean elementValid = ValidatableHTMLElement.doCheckValidity(element);
            allValid = allValid && elementValid;
        }
        return allValid;
    }

    /**
     * Performs the same validity checking steps as the checkValidity() method; in addition
     * the first invalid control (in tree order) whose 'invalid' event was not canceled gets the focus.
     * @return {@code true} if every one of the form's validatable controls is valid
     */
    @JsxFunction
    public boolean reportValidity() {
        return ValidatableHTMLElement.doReportValidity(((HtmlForm) getDomNodeOrDie()).getFormElements());
    }

    /**
     * Returns the value of the property {@code novalidate}.
     * @return the value of this property
     */
    @JsxGetter
    public boolean isNoValidate() {
        return getHtmlForm().isNoValidate();
    }

    /**
     * Sets the value of the property {@code novalidate}.
     * @param value the new value
     */
    @JsxSetter
    public void setNoValidate(final boolean value) {
        getHtmlForm().setNoValidate(value);
    }

    /**
     * Returns the {@code acceptCharset} property.
     *
     * @return the value of the {@code accept-charset} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFormElement/acceptCharset">MDN Documentation</a>
     */
    @JsxGetter
    public String getAcceptCharset() {
        return getDomNodeOrDie().getAttributeDirect("accept-charset");
    }

    /**
     * Sets the {@code acceptCharset} property.
     *
     * @param acceptCharset the new value
     */
    @JsxSetter
    public void setAcceptCharset(final String acceptCharset) {
        getDomNodeOrDie().setAttribute("accept-charset", acceptCharset);
    }

    /**
     * Returns the {@code autocomplete} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLFormElement/autocomplete">MDN Documentation</a>
     */
    @JsxGetter
    public String getAutocomplete() {
        return getKeywordAttribute("autocomplete", "on", "on", "off");
    }

    /**
     * Sets the {@code autocomplete} property.
     *
     * @param autocomplete the new value
     */
    @JsxSetter
    public void setAutocomplete(final String autocomplete) {
        getDomNodeOrDie().setAttribute("autocomplete", autocomplete);
    }
}
