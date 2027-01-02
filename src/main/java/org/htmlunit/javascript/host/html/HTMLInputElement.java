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

import static org.htmlunit.BrowserVersionFeatures.HTMLELEMENT_POPOVER_TARGET_ACTION_EMPTY;
import static org.htmlunit.BrowserVersionFeatures.JS_INPUT_NUMBER_DOT_AT_END_IS_DOUBLE;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF_ESR;

import java.io.IOException;
import java.math.BigDecimal;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlCheckBoxInput;
import org.htmlunit.html.HtmlDataList;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlFileInput;
import org.htmlunit.html.HtmlImageInput;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlNumberInput;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlRadioButtonInput;
import org.htmlunit.html.HtmlTextInput;
import org.htmlunit.html.impl.SelectableTextInput;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.dom.DOMRectList;
import org.htmlunit.javascript.host.dom.NodeList;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.file.FileList;
import org.htmlunit.util.HtmlUtils;
import org.htmlunit.util.StringUtils;

/**
 * The JavaScript object for {@link HtmlInput}.
 *
 * @author Mike Bowler
 * @author Christian Sell
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Daniel Gredler
 * @author Ronald Brill
 * @author Frank Danek
 * @author Anton Demydenko
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlInput.class)
public class HTMLInputElement extends HTMLElement {

    /** "Live" labels collection; has to be a member to have equality (==) working. */
    private NodeList labels_;

    private String selectionDirection_ = TextControlSelection.FORWARD;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the {@code type} property.
     * @return the {@code type} property
     */
    @JsxGetter
    public String getType() {
        return getDomNodeOrDie().getType();
    }

    /**
     * Sets the value of the attribute {@code type}.
     * Note: this replaces the DOM node with a new one.
     * @param newType the new type to set
     */
    @JsxSetter
    public void setType(final String newType) {
        getDomNodeOrDie().changeType(newType, false);
    }

    /**
     * Sets the value of the JavaScript attribute {@code value}.
     *
     * @param newValue the new value
     */
    @JsxSetter
    @Override
    public void setValue(final Object newValue) {
        selectionDirection_ = TextControlSelection.FORWARD;

        if (newValue == null) {
            getDomNodeOrDie().setValue("");
            getDomNodeOrDie().valueModifiedByJavascript();
            return;
        }

        final String val = JavaScriptEngine.toString(newValue);
        if ("file".equals(getType())) {
            if (!StringUtils.isEmptyOrNull(val)) {
                throw JavaScriptEngine.asJavaScriptException(
                        getWindow(),
                        "Failed to set the 'value' property on 'HTMLInputElement'.",
                        DOMException.INVALID_STATE_ERR);
            }
            return;
        }

        getDomNodeOrDie().setValue(val);
        getDomNodeOrDie().valueModifiedByJavascript();
    }

    /**
     * Sets the checked property. Although this property is defined in Input it
     * doesn't make any sense for inputs other than checkbox and radio. This
     * implementation does nothing. The implementations in Checkbox and Radio
     * actually do the work.
     *
     * @param checked {@code true} if this input should have the {@code checked} attribute set
     */
    @JsxSetter
    public void setChecked(final boolean checked) {
        getDomNodeOrDie().setChecked(checked);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public HtmlInput getDomNodeOrDie() {
        return (HtmlInput) super.getDomNodeOrDie();
    }

    /**
     * Returns the value of the checked property. Although this property is
     * defined in Input it doesn't make any sense for inputs other than
     * checkbox and radio. This implementation does nothing. The
     * implementations in Checkbox and Radio actually do the work.
     *
     * @return the checked property
     */
    @JsxGetter
    public boolean isChecked() {
        return getDomNodeOrDie().isChecked();
    }

    /**
     * Select this element.
     */
    @JsxFunction
    public void select() {
        selectionDirection_ = TextControlSelection.FORWARD;
        final HtmlInput input = getDomNodeOrDie();
        if (input instanceof HtmlTextInput textInput) {
            textInput.select();
        }
        // currently nothing for other input types
    }

    /**
     * Returns the input's default value, used if the containing form gets reset.
     * @return the input's default value, used if the containing form gets reset
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/defaultValue">MDN Documentation</a>
     */
    @JsxGetter
    public String getDefaultValue() {
        return getDomNodeOrDie().getDefaultValue();
    }

    /**
     * Sets the input's default value, used if the containing form gets reset.
     * @param defaultValue the input's default value, used if the containing form gets reset
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/defaultValue">MDN Documentation</a>
     */
    @JsxSetter
    public void setDefaultValue(final String defaultValue) {
        getDomNodeOrDie().setDefaultValue(defaultValue);
    }

    /**
     * Returns the input's default checked value, used if the containing form gets reset.
     * @return the input's default checked value, used if the containing form gets reset
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/defaultChecked">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isDefaultChecked() {
        return getDomNodeOrDie().isDefaultChecked();
    }

    /**
     * Sets the input's default checked value, used if the containing form gets reset.
     * @param defaultChecked the input's default checked value, used if the containing form gets reset
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/defaultChecked">MDN Documentation</a>
     */
    @JsxSetter
    public void setDefaultChecked(final boolean defaultChecked) {
        getDomNodeOrDie().setDefaultChecked(defaultChecked);
    }

    /**
     * Gets the value of {@code textLength} attribute.
     * @return the text length
     */
    @JsxGetter({FF, FF_ESR})
    public int getTextLength() {
        return getValue().length();
    }

    /**
     * Gets the value of {@code selectionStart} attribute.
     * @return the selection start
     */
    @JsxGetter
    public Integer getSelectionStart() {
        final DomNode dom = getDomNodeOrDie();
        if (dom instanceof SelectableTextInput input) {
            if ("number".equals(getType())) {
                return null;
            }

            return input.getSelectionStart();
        }

        return null;
    }

    /**
     * Sets the value of {@code selectionStart} attribute.
     * @param start selection start
     */
    @JsxSetter
    public void setSelectionStart(final int start) {
        final DomNode dom = getDomNodeOrDie();
        if (dom instanceof SelectableTextInput input) {
            if ("number".equals(getType())) {
                throw JavaScriptEngine.asJavaScriptException(
                        getWindow(),
                        "Failed to set the 'selectionStart' property"
                                + "from 'HTMLInputElement': "
                                + "The input element's type ('number') does not support selection.",
                        DOMException.INVALID_STATE_ERR);
            }

            input.setSelectionStart(start);
            return;
        }

        throw JavaScriptEngine.asJavaScriptException(
                getWindow(),
                "Failed to set the 'selectionStart' property from 'HTMLInputElement': "
                        + "The input element's type (" + getType() + ") does not support selection.",
                DOMException.INVALID_STATE_ERR);
    }

    /**
     * Gets the value of {@code selectionEnd} attribute.
     * @return the selection end
     */
    @JsxGetter
    public Integer getSelectionEnd() {
        final DomNode dom = getDomNodeOrDie();
        if (dom instanceof SelectableTextInput input) {
            if ("number".equals(getType())) {
                return null;
            }

            return input.getSelectionEnd();
        }

        return null;
    }

    /**
     * Sets the value of {@code selectionEnd} attribute.
     * @param end selection end
     */
    @JsxSetter
    public void setSelectionEnd(final int end) {
        final DomNode dom = getDomNodeOrDie();
        if (dom instanceof SelectableTextInput input) {
            if ("number".equals(getType())) {
                throw JavaScriptEngine.asJavaScriptException(
                        getWindow(),
                        "Failed to set the 'selectionEnd' property"
                                + "from 'HTMLInputElement': "
                                + "The input element's type ('number') does not support selection.",
                        DOMException.INVALID_STATE_ERR);
            }

            input.setSelectionEnd(end);
            return;
        }

        throw JavaScriptEngine.asJavaScriptException(
                getWindow(),
                "Failed to set the 'selectionEnd' property from 'HTMLInputElement': "
                        + "The input element's type (" + getType() + ") does not support selection.",
                DOMException.INVALID_STATE_ERR);
    }

    /**
     * Gets the max length.
     * @return the max length
     */
    @JsxGetter
    public int getMaxLength() {
        final String attrValue = getDomNodeOrDie().getAttribute("maxLength");
        return HtmlUtils.parseNonNegativeInteger(attrValue, -1);
    }

    /**
     * Sets the value of {@code maxLength} attribute.
     * @param length the new value
     */
    @JsxSetter
    public void setMaxLength(final int length) {
        setNonNegativeIntAttribute("maxlength", length);
    }

    /**
     * Gets the {@code minLength}.
     * @return the {@code minLength}
     */
    @JsxGetter
    public int getMinLength() {
        final String attrValue = getDomNodeOrDie().getAttribute("minLength");
        return HtmlUtils.parseNonNegativeInteger(attrValue, -1);
    }

    /**
     * Sets the value of {@code minLength} attribute.
     * @param length the new value
     */
    @JsxSetter
    public void setMinLength(final int length) {
        setNonNegativeIntAttribute("minlength", length);
    }

    /**
     * Gets the {@code min} property.
     * @return the {@code min} property
     */
    @JsxGetter
    public String getMin() {
        return getDomNodeOrDie().getAttributeDirect("min");
    }

    /**
     * Sets the {@code min} property.
     * @param min the {@code min} property value
     */
    @JsxSetter
    public void setMin(final String min) {
        getDomNodeOrDie().setAttribute("min", min);
    }

    /**
     * Gets the {@code max} property.
     * @return the {@code max} property
     */
    @JsxGetter
    public String getMax() {
        return getDomNodeOrDie().getAttributeDirect("max");
    }

    /**
     * Sets the {@code max} property.
     * @param max the {@code max} property value
     */
    @JsxSetter
    public void setMax(final String max) {
        getDomNodeOrDie().setAttribute("max", max);
    }

    /**
     * Gets the {@code step} property.
     * @return the {@code step} property
     */
    @JsxGetter
    public String getStep() {
        return getDomNodeOrDie().getAttributeDirect("step");
    }

    /**
     * Sets the {@code step} property.
     * @param step the {@code step} property value
     */
    @JsxSetter
    public void setStep(final String step) {
        getDomNodeOrDie().setAttribute("step", step);
    }

    /**
     * Gets the value of {@code readOnly} attribute.
     * @return the readOnly attribute
     */
    @JsxGetter
    public boolean isReadOnly() {
        return getDomNodeOrDie().isReadOnly();
    }

    /**
     * Sets the value of {@code readOnly} attribute.
     * @param readOnly the new value
     */
    @JsxSetter
    public void setReadOnly(final boolean readOnly) {
        getDomNodeOrDie().setReadOnly(readOnly);
    }

    /**
     * Sets the selected portion of this input element.
     * @param start the index of the first character to select
     * @param end the index of the character after the selection
     * @param direction the direction of the selection (optional)
     */
    @JsxFunction(length = 2)
    public void setSelectionRange(final int start, final int end, final Object direction) {
        setSelectionStart(start);
        setSelectionEnd(end);
        selectionDirection_ = TextControlSelection.toDirection(direction);
    }

    /**
     * Returns the direction of the selection.
     *
     * @return {@code forward} or {@code backward};
     *         {@code null} if this type of input does not support selections
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/selectionDirection">MDN Documentation</a>
     */
    @JsxGetter
    public String getSelectionDirection() {
        if (!isSelectionSupported()) {
            return null;
        }
        return selectionDirection_;
    }

    /**
     * Sets the direction of the selection.
     *
     * @param direction the new direction
     */
    @JsxSetter
    public void setSelectionDirection(final String direction) {
        checkSelectionSupported("set the 'selectionDirection' property");
        selectionDirection_ = TextControlSelection.toDirection(direction);
    }

    /**
     * Replaces a range of the text; without a range the currently selected text is replaced.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method
     * @param function the function
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/setRangeText">MDN Documentation</a>
     */
    @JsxFunction
    public static void setRangeText(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof HTMLInputElement input)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }

        if (args.length != 0 && args.length != 2) {
            input.checkSelectionSupported("execute 'setRangeText'");
        }
        TextControlSelection.setRangeText(input, "HTMLInputElement",
                (SelectableTextInput) input.getDomNodeOrDie(), args);
        input.getDomNodeOrDie().valueModifiedByJavascript();
        input.selectionDirection_ = TextControlSelection.FORWARD;
    }

    private boolean isSelectionSupported() {
        return switch (getType()) {
            case "text", "search", "url", "tel", "password" -> true;
            default -> false;
        };
    }

    private void checkSelectionSupported(final String operation) {
        if (!isSelectionSupported()) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    "Failed to " + operation + " on 'HTMLInputElement': "
                            + "The input element's type ('" + getType() + "') does not support selection.",
                    DOMException.INVALID_STATE_ERR);
        }
    }

    /**
     * Returns the value of the {@code alt} property.
     * @return the value of the {@code alt} property
     */
    @JsxGetter
    public String getAlt() {
        return getDomNodeOrDie().getAttributeDirect("alt");
    }

    /**
     * Sets the value of the {@code alt} property.
     * @param alt the {@code alt} property value
     */
    @JsxSetter
    public void setAlt(final String alt) {
        getDomNodeOrDie().setAttribute("alt", alt);
    }

    /**
     * Returns the value of the {@code align} property.
     * @return the value of the {@code align} property
     */
    @JsxGetter
    public String getAlign() {
        return getDomNodeOrDie().getAttributeDirect("align");
    }

    /**
     * Sets the value of the {@code align} property.
     * @param align the value of the {@code align} property
     */
    @JsxSetter
    public void setAlign(final String align) {
        getDomNodeOrDie().setAttribute("align", align);
    }

    /**
     * Returns the value of the {@code src} attribute.
     * @return the value of the {@code src} attribute
     */
    @JsxGetter
    public String getSrc() {
        return getUrlAttribute("src");
    }

    /**
     * Sets the value of the {@code src} attribute.
     * @param src the new value
     */
    @JsxSetter
    public void setSrc(final String src) {
        getDomNodeOrDie().setSrcAttribute(src);
    }

    /**
     * Returns the value of the JavaScript attribute {@code value}.
     *
     * @return the value of this attribute
     */
    @JsxGetter
    @Override
    public String getValue() {
        final HtmlInput htmlInput = getDomNodeOrDie();

        if (htmlInput instanceof HtmlNumberInput) {
            final String valueAttr = htmlInput.getValue();
            if (!valueAttr.isEmpty()) {
                if (org.htmlunit.util.StringUtils.equalsChar('-', valueAttr)
                        || org.htmlunit.util.StringUtils.equalsChar('+', valueAttr)) {
                    return "";
                }

                final int lastPos = valueAttr.length() - 1;
                if (lastPos >= 0 && valueAttr.charAt(lastPos) == '.') {
                    if (htmlInput.hasFeature(JS_INPUT_NUMBER_DOT_AT_END_IS_DOUBLE)) {
                        return "";
                    }
                }
                try {
                    Double.parseDouble(valueAttr);
                }
                catch (final NumberFormatException e) {
                    return "";
                }
            }
        }

        return htmlInput.getValue();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAttribute(final String attributeName) {
        final String superAttribute = super.getAttribute(attributeName);
        if (DomElement.VALUE_ATTRIBUTE.equalsIgnoreCase(attributeName)) {
            if ((superAttribute == null || !superAttribute.isEmpty())
                    && getDefaultValue().isEmpty()) {
                return null;
            }
            if (!"file".equals(getType())) {
                return getDefaultValue();
            }
        }
        return superAttribute;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void click() throws IOException {
        final HtmlInput domNode = getDomNodeOrDie();
        final boolean originalState = domNode.isChecked();

        // the click event of the click() method is not trusted
        domNode.click(false, false, false, false, false, true, false, false);

        final boolean newState = domNode.isChecked();

        if (originalState != newState
                && (domNode instanceof HtmlRadioButtonInput || domNode instanceof HtmlCheckBoxInput)) {
            // the input and change events of the state change are fired by the browser (trusted)
            final Event inputEvent = new Event(domNode, Event.TYPE_INPUT);
            inputEvent.setCancelable(false);
            domNode.fireEvent(inputEvent);
            domNode.fireEvent(Event.TYPE_CHANGE);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isEndTagForbidden() {
        return true;
    }

    /**
     * Returns the {@code required} property.
     * @return the {@code required} property
     */
    @JsxGetter
    public boolean isRequired() {
        return getDomNodeOrDie().isRequired();
    }

    /**
     * Sets the {@code required} property.
     * @param required the new value
     */
    @JsxSetter
    public void setRequired(final boolean required) {
        getDomNodeOrDie().setRequired(required);
    }

    /**
     * Returns the {@code size} attribute.
     * @return the {@code size} attribute
     */
    @JsxGetter
    public int getSize() {
        return HtmlUtils.parsePositiveInteger(getDomNodeOrDie().getSize(), 20);
    }

    /**
     * Sets the {@code size} attribute.
     * @param size the new {@code size} value
     */
    @JsxSetter
    public void setSize(final int size) {
        if (size == 0) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "The value provided for 'size' is 0, which is an invalid size.",
                    DOMException.INDEX_SIZE_ERR);
        }
        setPositiveIntAttribute("size", size, 20);
    }

    /**
     * Returns the {@code accept} attribute.
     * @return the {@code accept} attribute
     */
    @JsxGetter
    public String getAccept() {
        return getDomNodeOrDie().getAccept();
    }

    /**
     * Sets the {@code accept} attribute.
     * @param accept the new {@code accept} value
     */
    @JsxSetter
    public void setAccept(final String accept) {
        getDomNodeOrDie().setAccept(accept);
    }

    /**
     * Returns the {@code autocomplete} attribute.
     * @return the {@code autocomplete} attribute
     */
    @JsxGetter
    public String getAutocomplete() {
        return AutofillDetails.normalize(getDomNodeOrDie().getAutocomplete());
    }

    /**
     * Sets the {@code autocomplete} attribute.
     * @param autocomplete the new {@code autocomplete} value
     */
    @JsxSetter
    public void setAutocomplete(final String autocomplete) {
        getDomNodeOrDie().setAutocomplete(autocomplete);
    }

    /**
     * Returns the {@code files} property.
     * @return the {@code files} property
     */
    @JsxGetter
    public FileList getFiles() {
        final HtmlInput htmlInput = getDomNodeOrDie();
        if (htmlInput instanceof HtmlFileInput input) {
            return initHostObject(new FileList(input.getFiles()));
        }
        return null;
    }

    /**
     * Returns the {@code placeholder} attribute.
     * @return the {@code placeholder} attribute
     */
    @JsxGetter
    public String getPlaceholder() {
        return getDomNodeOrDie().getPlaceholder();
    }

    /**
     * Sets the {@code placeholder} attribute.
     * @param placeholder the new {@code placeholder} value
     */
    @JsxSetter
    public void setPlaceholder(final String placeholder) {
        getDomNodeOrDie().setPlaceholder(placeholder);
    }

    /**
     * Returns the {@code width} property.
     * @return the {@code width} property; always 0 if this is not an image button
     */
    @JsxGetter
    public int getWidth() {
        if (getDomNodeOrDie() instanceof HtmlImageInput) {
            return HtmlUtils.parseNonNegativeInteger(getDomNodeOrDie().getAttributeDirect("width"), 0);
        }
        return 0;
    }

    /**
     * Sets the {@code width} property.
     * @param width the {@code width} property value
     */
    @JsxSetter
    public void setWidth(final int width) {
        setUnsignedIntAttribute("width", width, 0);
    }

    /**
     * Returns the {@code height} property.
     * @return the {@code height} property; always 0 if this is not an image button
     */
    @JsxGetter
    public int getHeight() {
        if (getDomNodeOrDie() instanceof HtmlImageInput) {
            return HtmlUtils.parseNonNegativeInteger(getDomNodeOrDie().getAttributeDirect("height"), 0);
        }
        return 0;
    }

    /**
     * Sets the {@code height} property.
     * @param height the {@code height} property value
     */
    @JsxSetter
    public void setHeight(final int height) {
        setUnsignedIntAttribute("height", height, 0);
    }

    /**
     * Returns the indeterminate state of the check box.
     *
     * @return the indeterminate state
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/indeterminate">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isIndeterminate() {
        return getDomNodeOrDie().isIndeterminate();
    }

    /**
     * Sets the indeterminate state of the check box.
     *
     * @param indeterminate the new state
     */
    @JsxSetter
    public void setIndeterminate(final boolean indeterminate) {
        getDomNodeOrDie().setIndeterminate(indeterminate);
    }

    /**
     * Returns the {@code datalist} element the {@code list} attribute points to.
     *
     * @return the element or {@code null} if there is no such datalist
     *         or this type of input does not support suggestions
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/list">MDN Documentation</a>
     */
    @JsxGetter
    public HTMLDataListElement getList() {
        final HtmlInput input = getDomNodeOrDie();
        switch (getType()) {
            case "hidden", "checkbox", "radio", "file", "submit", "image", "reset", "button", "password":
                return null;
            default:
        }

        final String listId = input.getAttributeDirect("list");
        if (!org.htmlunit.util.StringUtils.isEmptyOrNull(listId)
                && input.isAttachedToPage()
                && input.getPage() instanceof HtmlPage page
                && page.getElementById(listId) instanceof HtmlDataList dataList) {
            return dataList.getScriptableObject();
        }
        return null;
    }

    /**
     * Returns the value as number.
     *
     * @return the number or {@code NaN} if there is no valid value or this type of input has no numeric value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/valueAsNumber">MDN Documentation</a>
     */
    @JsxGetter
    public double getValueAsNumber() {
        final InputValueConverter converter = InputValueConverter.forType(getType());
        final BigDecimal value = converter == null ? null : converter.parse(getValue());
        return value == null ? Double.NaN : value.doubleValue();
    }

    /**
     * Sets the value from the given number.
     *
     * @param newValue the number, {@code NaN} clears the value
     */
    @JsxSetter
    public void setValueAsNumber(final double newValue) {
        final String prefix = "Failed to set the 'valueAsNumber' property on 'HTMLInputElement': ";
        if (Double.isInfinite(newValue)) {
            throw JavaScriptEngine.typeError(prefix + "The value provided is infinite.");
        }

        final InputValueConverter converter = InputValueConverter.forType(getType());
        if (converter == null) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    prefix + "This input element does not support Number values.",
                    DOMException.INVALID_STATE_ERR);
        }
        setValue(Double.isNaN(newValue) ? "" : converter.format(BigDecimal.valueOf(newValue)));
    }

    /**
     * Returns the value as date.
     *
     * @return the date or {@code null} if there is no valid value or this type of input has no date value
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/valueAsDate">MDN Documentation</a>
     */
    @JsxGetter
    public Scriptable getValueAsDate() {
        final InputValueConverter converter = InputValueConverter.forType(getType());
        if (converter == null || !converter.isDateSupported()) {
            return null;
        }
        final BigDecimal value = converter.parse(getValue());
        if (value == null) {
            return null;
        }
        return JavaScriptEngine.newObject(getParentScope(), "Date",
                new Object[] {Double.valueOf(converter.toDateMillis(value))});
    }

    /**
     * Sets the value from the given date.
     *
     * @param newValue the date, {@code null} clears the value
     */
    @JsxSetter
    public void setValueAsDate(final Object newValue) {
        final String prefix = "Failed to set the 'valueAsDate' property on 'HTMLInputElement': ";
        double millis = Double.NaN;
        if (newValue != null && !JavaScriptEngine.isUndefined(newValue)) {
            if (!(newValue instanceof Scriptable date) || !"Date".equals(date.getClassName())) {
                throw JavaScriptEngine.typeError(prefix + "Failed to convert value to 'object'.");
            }
            millis = JavaScriptEngine.toNumber(date);
        }

        final InputValueConverter converter = InputValueConverter.forType(getType());
        if (converter == null || !converter.isDateSupported()) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    prefix + "This input element does not support Date values.",
                    DOMException.INVALID_STATE_ERR);
        }
        setValue(Double.isNaN(millis) ? "" : converter.format(converter.fromDateMillis((long) millis)));
    }

    /**
     * Increments the value by the given number of steps.
     *
     * @param count the number of steps (default 1)
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/stepUp">MDN Documentation</a>
     */
    @JsxFunction(length = 0)
    public void stepUp(final Object count) {
        step("stepUp", JavaScriptEngine.isUndefined(count) ? 1 : JavaScriptEngine.toInt32(count));
    }

    /**
     * Decrements the value by the given number of steps.
     *
     * @param count the number of steps (default 1)
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/stepDown">MDN Documentation</a>
     */
    @JsxFunction(length = 0)
    public void stepDown(final Object count) {
        step("stepDown", JavaScriptEngine.isUndefined(count) ? -1 : -JavaScriptEngine.toInt32(count));
    }

    private void step(final String method, final int count) {
        final InputValueConverter converter = InputValueConverter.forType(getType());
        final String step = getStep().trim();

        String problem = null;
        if (converter == null) {
            problem = "This form element is not steppable.";
        }
        else if ("any".equalsIgnoreCase(step)) {
            problem = "This form element does not have an allowed value step.";
        }
        if (problem != null) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    "Failed to execute '" + method + "' on 'HTMLInputElement': " + problem,
                    DOMException.INVALID_STATE_ERR);
        }

        final String newValue = converter.step(getValue(), getMin(), getMax(), step, getDefaultValue(), count);
        if (newValue != null) {
            setValue(newValue);
        }
    }

    /**
     * Returns the labels associated with the element.
     * @return the labels associated with the element
     */
    @JsxGetter
    public NodeList getLabels() {
        if (labels_ == null) {
            labels_ = new LabelsNodeList(getDomNodeOrDie());
        }
        return labels_;
    }

    /**
     * Checks whether the element has any constraints and whether it satisfies them.
     * @return {@code true} if the element is valid
     */
    @JsxFunction
    public boolean checkValidity() {
        return ValidatableHTMLElement.doCheckValidity(getDomNodeOrDie());
    }

    /**
     * Performs the same validity checking steps as the checkValidity() method.
     * @return {@code true} if the element is valid
     */
    @JsxFunction
    public boolean reportValidity() {
        return ValidatableHTMLElement.doReportValidity(getDomNodeOrDie());
    }

    /**
     * Returns the message describing why the element's value fails constraint
     * validation, or "" if it's valid or barred from validation.
     * @return the validation message
     */
    @JsxGetter
    public String getValidationMessage() {
        return ValidatableHTMLElement.getValidationMessage(getDomNodeOrDie());
    }

    /**
     * {@inheritDoc}
     */
    @JsxGetter
    @Override
    public String getName() {
        return super.getName();
    }

    /**
     * {@inheritDoc}
     */
    @JsxSetter
    @Override
    public void setName(final String newName) {
        super.setName(newName);
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxGetter
    public boolean isDisabled() {
        return super.isDisabled();
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxSetter
    public void setDisabled(final boolean disabled) {
        super.setDisabled(disabled);
    }

    /**
     * {@inheritDoc}
     */
    @JsxGetter
    @Override
    public HTMLFormElement getForm() {
        return super.getForm();
    }

    /**
     * Returns a {@link ValidityState} object representing the validity states of this element.
     * @return a {@link ValidityState} object representing the validity states of this element
     */
    @JsxGetter
    public ValidityState getValidity() {
        final ValidityState validityState = initHostObject(new ValidityState());
        validityState.setDomNode(getDomNodeOrDie());
        return validityState;
    }

    /**
     * Returns whether the element is a candidate for constraint validation.
     * @return whether the element is a candidate for constraint validation
     */
    @JsxGetter
    public boolean isWillValidate() {
        return getDomNodeOrDie().willValidate();
    }

    /**
     * Sets the custom validity message for the element to the specified message.
     * @param message the new message
     */
    @JsxFunction
    public void setCustomValidity(final String message) {
        getDomNodeOrDie().setCustomValidity(message);
    }

    /**
     * Returns the value of the property {@code formnovalidate}.
     * @return the value of this property
     */
    @JsxGetter
    public boolean isFormNoValidate() {
        return getDomNodeOrDie().isFormNoValidate();
    }

    /**
     * Sets the value of the property {@code formnovalidate}.
     * @param value the new value
     */
    @JsxSetter
    public void setFormNoValidate(final boolean value) {
        getDomNodeOrDie().setFormNoValidate(value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DOMRectList getClientRects() {
        if ("hidden".equals(getType())) {
            final DOMRectList rectList = new DOMRectList();
            rectList.setParentScope(getTopLevelScope(getParentScope()));
            rectList.setPrototype(getPrototype(rectList.getClass()));

            return rectList;
        }

        return super.getClientRects();
    }

    /**
     * Returns the {@code dirName} property.
     *
     * @return the value of the {@code dirname} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/dirName">MDN Documentation</a>
     */
    @JsxGetter
    public String getDirName() {
        return getDomNodeOrDie().getAttributeDirect("dirname");
    }

    /**
     * Sets the {@code dirName} property.
     *
     * @param dirName the new value
     */
    @JsxSetter
    public void setDirName(final String dirName) {
        getDomNodeOrDie().setAttribute("dirname", dirName);
    }

    /**
     * Returns the {@code formTarget} property.
     *
     * @return the value of the {@code formtarget} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/formTarget">MDN Documentation</a>
     */
    @JsxGetter
    public String getFormTarget() {
        return getDomNodeOrDie().getAttributeDirect("formtarget");
    }

    /**
     * Sets the {@code formTarget} property.
     *
     * @param formTarget the new value
     */
    @JsxSetter
    public void setFormTarget(final String formTarget) {
        getDomNodeOrDie().setAttribute("formtarget", formTarget);
    }

    /**
     * Returns the {@code pattern} property.
     *
     * @return the value of the {@code pattern} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/pattern">MDN Documentation</a>
     */
    @JsxGetter
    public String getPattern() {
        return getDomNodeOrDie().getAttributeDirect("pattern");
    }

    /**
     * Sets the {@code pattern} property.
     *
     * @param pattern the new value
     */
    @JsxSetter
    public void setPattern(final String pattern) {
        getDomNodeOrDie().setAttribute("pattern", pattern);
    }

    /**
     * Returns the {@code useMap} property.
     *
     * @return the value of the {@code usemap} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/useMap">MDN Documentation</a>
     */
    @JsxGetter
    public String getUseMap() {
        return getDomNodeOrDie().getAttributeDirect("usemap");
    }

    /**
     * Sets the {@code useMap} property.
     *
     * @param useMap the new value
     */
    @JsxSetter
    public void setUseMap(final String useMap) {
        getDomNodeOrDie().setAttribute("usemap", useMap);
    }

    /**
     * Returns the {@code multiple} property.
     *
     * @return {@code true} if the {@code multiple} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/multiple">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isMultiple() {
        return getDomNodeOrDie().hasAttribute("multiple");
    }

    /**
     * Sets the {@code multiple} property.
     *
     * @param multiple the new value
     */
    @JsxSetter
    public void setMultiple(final boolean multiple) {
        setBooleanAttribute("multiple", multiple);
    }

    /**
     * Returns the {@code webkitdirectory} property.
     *
     * @return {@code true} if the {@code webkitdirectory} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/webkitdirectory">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isWebkitdirectory() {
        return getDomNodeOrDie().hasAttribute("webkitdirectory");
    }

    /**
     * Sets the {@code webkitdirectory} property.
     *
     * @param webkitdirectory the new value
     */
    @JsxSetter
    public void setWebkitdirectory(final boolean webkitdirectory) {
        setBooleanAttribute("webkitdirectory", webkitdirectory);
    }

    /**
     * Returns the {@code formAction} property.
     *
     * @return the absolute url
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/formAction">MDN Documentation</a>
     */
    @JsxGetter
    public String getFormAction() {
        return getFormActionAttribute();
    }

    /**
     * Sets the {@code formAction} property.
     *
     * @param formAction the new value
     */
    @JsxSetter
    public void setFormAction(final String formAction) {
        getDomNodeOrDie().setAttribute("formaction", formAction);
    }

    /**
     * Returns the {@code formEnctype} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/formEnctype">MDN Documentation</a>
     */
    @JsxGetter
    public String getFormEnctype() {
        return getKeywordAttribute("formenctype", "", "application/x-www-form-urlencoded",
                "multipart/form-data", "text/plain");
    }

    /**
     * Sets the {@code formEnctype} property.
     *
     * @param formEnctype the new value
     */
    @JsxSetter
    public void setFormEnctype(final String formEnctype) {
        getDomNodeOrDie().setAttribute("formenctype", formEnctype);
    }

    /**
     * Returns the {@code formMethod} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/formMethod">MDN Documentation</a>
     */
    @JsxGetter
    public String getFormMethod() {
        return getKeywordAttribute("formmethod", "", "get", "post", "dialog");
    }

    /**
     * Sets the {@code formMethod} property.
     *
     * @param formMethod the new value
     */
    @JsxSetter
    public void setFormMethod(final String formMethod) {
        getDomNodeOrDie().setAttribute("formmethod", formMethod);
    }

    /**
     * Returns the {@code popoverTargetAction} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/popoverTargetAction">MDN Documentation</a>
     */
    @JsxGetter
    public String getPopoverTargetAction() {
        final String missingValue =
                getBrowserVersion().hasFeature(HTMLELEMENT_POPOVER_TARGET_ACTION_EMPTY) ? "" : "toggle";
        return getKeywordAttribute("popovertargetaction", missingValue, "toggle", "show", "hide");
    }

    /**
     * Sets the {@code popoverTargetAction} property.
     *
     * @param popoverTargetAction the new value
     */
    @JsxSetter
    public void setPopoverTargetAction(final String popoverTargetAction) {
        getDomNodeOrDie().setAttribute("popovertargetaction", popoverTargetAction);
    }

    /**
     * Returns the popover controlled by this element.
     *
     * @return the element or {@code null}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/popoverTargetElement">MDN Documentation</a>
     */
    @JsxGetter
    public HTMLElement getPopoverTargetElement() {
        final HtmlElement target = getDomNodeOrDie().getPopoverTargetElement();
        return target == null ? null : target.getScriptableObject();
    }

    /**
     * Sets the popover controlled by this element.
     *
     * @param element the element or {@code null}
     */
    @JsxSetter
    public void setPopoverTargetElement(final Object element) {
        HtmlElement target = null;
        if (element != null && !JavaScriptEngine.isUndefined(element)) {
            if (!(element instanceof HTMLElement htmlElement)) {
                throw JavaScriptEngine.typeError(
                        "Failed to set the 'popoverTargetElement' property on 'HTMLInputElement': "
                                + "Failed to convert value to 'Element'.");
            }
            target = htmlElement.getDomNodeOrDie();
        }
        getDomNodeOrDie().setPopoverTargetElement(target);
    }
}
