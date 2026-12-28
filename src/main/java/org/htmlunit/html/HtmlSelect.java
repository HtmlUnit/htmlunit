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
package org.htmlunit.html;

import static org.htmlunit.BrowserVersionFeatures.HTMLSELECT_ATTRIBUTE_CHANGE_SELECTS_DEFAULT;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.htmlunit.ElementNotFoundException;
import org.htmlunit.Page;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebAssert;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.MouseEvent;
import org.htmlunit.util.HtmlUtils;
import org.htmlunit.util.NameValuePair;
import org.htmlunit.util.StringUtils;

/**
 * Wrapper for the HTML element "select".
 *
 * @author Mike Bowler
 * @author Mike J. Bresnahan
 * @author David K. Taylor
 * @author Christian Sell
 * @author David D. Kilzer
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 * @author Lai Quang Duong
 * @author Eduardo Afonso
 */
public class HtmlSelect extends HtmlElement implements DisabledElement, SubmittableElement,
                LabelableElement, ValidatableHtmlElement {

    /** The HTML tag represented by this element. */
    public static final String TAG_NAME = "select";

    /** The index of the HtmlOption which was last selected. */
    private int lastSelectedIndex_ = -1;
    private String customValidity_;

    /**
     * Creates an instance.
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the page that contains this element
     * @param attributes the initial attributes
     */
    HtmlSelect(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);
    }

    /**
     * Updates the selection if the inserted node is an option of a select or contains options of a select.
     * If there are selected options, the last one of them is the new selection (if only one option can be
     * selected); otherwise the default option is selected if needed.
     *
     * @param node the inserted node
     */
    static void onNodeInserted(final DomNode node) {
        final HtmlSelect select = getSelectOfOptions(node, node.getParentNode());
        if (select == null || select.isMultipleSelectEnabled()) {
            return;
        }

        HtmlOption lastSelected = null;
        if (node instanceof HtmlOption option) {
            lastSelected = option.isSelected() ? option : null;
        }
        else {
            for (final HtmlElement element : node.getHtmlElementDescendants()) {
                if (element instanceof HtmlOption option && option.isSelected()) {
                    lastSelected = option;
                }
            }
        }

        if (lastSelected == null) {
            select.selectDefaultOption();
        }
        else {
            select.setOnlySelected(lastSelected, true);
        }
    }

    /**
     * Selects the default option if needed, if the removed node was an option of a select or contains
     * options of a select.
     *
     * @param node the removed node
     * @param exParent the former parent of the node
     */
    static void onNodeRemoved(final DomNode node, final DomNode exParent) {
        final HtmlSelect select = getSelectOfOptions(node, exParent);
        if (select != null) {
            select.selectDefaultOption();
        }
    }

    /**
     * Returns the select the options of a node are part of. This is called for every inserted or removed
     * node; therefore all the nodes that are not related to a select are sorted out first.
     *
     * @param node the node
     * @param parent the (former) parent of the node
     * @return the select or {@code null} if the node is no option (and contains no option) of a select
     */
    private static HtmlSelect getSelectOfOptions(final DomNode node, final DomNode parent) {
        if (!(node instanceof HtmlOption)) {
            if (!(parent instanceof HtmlSelect) && !(parent instanceof HtmlOptionGroup)
                    || !containsOption(node)) {
                return null;
            }
        }

        DomNode ancestor = parent;
        while (ancestor != null) {
            if (ancestor instanceof HtmlSelect select) {
                return select;
            }
            ancestor = ancestor.getParentNode();
        }
        return null;
    }

    /**
     * Checks for options inside of a node.
     *
     * @param node the node
     * @return {@code true} if at least one descendant of the node is an option
     */
    private static boolean containsOption(final DomNode node) {
        for (final HtmlElement element : node.getHtmlElementDescendants()) {
            if (element instanceof HtmlOption) {
                return true;
            }
        }
        return false;
    }

    /**
     * Selects the first option that is not disabled if no option is selected, the size is 1 or less,
     * and this isn't a multiple selection input.
     *
     * @see <a href="https://html.spec.whatwg.org/#selectedness-setting-algorithm">HTML Standard -
     *        selectedness setting algorithm</a>
     */
    void selectDefaultOption() {
        if (getSize() > 1 || isMultipleSelectEnabled()) {
            return;
        }

        HtmlOption firstEnabled = null;
        for (final HtmlElement element : getHtmlElementDescendants()) {
            if (element instanceof HtmlOption option) {
                if (option.isSelected()) {
                    return;
                }
                if (firstEnabled == null && !option.isDisabledOption()) {
                    firstEnabled = option;
                }
            }
        }

        if (firstEnabled != null) {
            firstEnabled.setSelectedInternal(true);
        }
    }

    /**
     * {@inheritDoc}
     * Changing the size can require a default selection.
     */
    @Override
    protected void setAttributeNS(final String namespaceURI, final String qualifiedName,
            final String attributeValue, final boolean notifyAttributeChangeListeners,
            final boolean notifyMutationObservers) {
        final int oldSize = getSize();
        super.setAttributeNS(namespaceURI, qualifiedName, attributeValue,
                notifyAttributeChangeListeners, notifyMutationObservers);
        onSizeChanged(oldSize);
    }

    /**
     * {@inheritDoc}
     * If multiple options can no longer be selected, only the first one of the selected options stays selected.
     */
    @Override
    public void removeAttribute(final String attributeName) {
        final int oldSize = getSize();
        final List<HtmlOption> selected = isMultipleSelectEnabled() ? getSelectedOptions() : null;
        super.removeAttribute(attributeName);
        onSizeChanged(oldSize);

        if (selected != null && !isMultipleSelectEnabled()) {
            if (selected.isEmpty()) {
                selectDefaultOption();
            }
            else {
                setOnlySelected(selected.get(0), true);
            }
        }
    }

    /**
     * Updates the selection if the size was changed.
     *
     * @param oldSize the former size
     */
    private void onSizeChanged(final int oldSize) {
        if (oldSize != getSize()) {
            onAttributeChanged();
        }
    }

    /**
     * Called if the change of an attribute makes a default selection possible. Only some browsers update the
     * selection in this case.
     */
    void onAttributeChanged() {
        if (getPage().getWebClient().getBrowserVersion().hasFeature(HTMLSELECT_ATTRIBUTE_CHANGE_SELECTS_DEFAULT)) {
            selectDefaultOption();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean handles(final Event event) {
        if (event instanceof MouseEvent) {
            return true;
        }

        return super.handles(event);
    }

    /**
     * <p>Returns all the currently selected options. The following special
     * conditions can occur if the element is in single select mode:</p>
     * <ul>
     *   <li>if multiple options are erroneously selected, the last one is returned</li>
     *   <li>if no options are selected, an empty list is returned</li>
     * </ul>
     *
     * @return the currently selected options
     */
    public List<HtmlOption> getSelectedOptions() {
        final List<HtmlOption> result;
        if (isMultipleSelectEnabled()) {
            // Multiple selections possible.
            result = new ArrayList<>();
            for (final HtmlElement element : getHtmlElementDescendants()) {
                if (element instanceof HtmlOption option && option.isSelected()) {
                    result.add(option);
                }
            }
        }
        else {
            // Only a single selection is possible.
            result = new ArrayList<>(1);
            HtmlOption lastSelected = null;
            for (final HtmlElement element : getHtmlElementDescendants()) {
                if (element instanceof HtmlOption option) {
                    if (option.isSelected()) {
                        lastSelected = option;
                    }
                }
            }
            if (lastSelected != null) {
                result.add(lastSelected);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Returns all the options in this select element.
     * @return all the options in this select element
     */
    public List<HtmlOption> getOptions() {
        return Collections.unmodifiableList(getStaticElementsByTagName("option"));
    }

    /**
     * Returns the indexed option.
     *
     * @param index the index
     * @return the option specified by the index
     */
    public HtmlOption getOption(final int index) {
        return this.<HtmlOption>getStaticElementsByTagName("option").get(index);
    }

    /**
     * Returns the number of options.
     * @return the number of options
     */
    public int getOptionSize() {
        return getStaticElementsByTagName("option").size();
    }

    /**
     * Remove options by reducing the "length" property. This has no
     * effect if the length is set to the same or greater.
     * @param newLength the new length property value
     */
    public void setOptionSize(final int newLength) {
        final List<HtmlElement> elementList = getStaticElementsByTagName("option");

        for (int i = elementList.size() - 1; i >= newLength; i--) {
            elementList.get(i).remove();
        }
    }

    /**
     * Remove an option at the given index. This is a no-op (no exception thrown)
     * if no option exists at the given index.
     * @param index the index of the option to remove
     */
    public void removeOption(final int index) {
        final Iterator<HtmlElement> iterator = getHtmlElementDescendants().iterator();
        int i = 0;
        while (iterator.hasNext()) {
            final DomElement element = iterator.next();
            if (element instanceof HtmlOption) {
                if (i == index) {
                    element.remove();
                    return;
                }
                i++;
            }
        }
    }

    /**
     * Replace an option at the given index with a new option. This is a no-op
     * (no exception thrown) if no option exists at the given index.
     * @param index the index of the option to remove
     * @param newOption the new option to replace to indexed option
     */
    public void replaceOption(final int index, final HtmlOption newOption) {
        final Iterator<HtmlElement> iterator = getHtmlElementDescendants().iterator();
        int i = 0;
        while (iterator.hasNext()) {
            final DomElement element = iterator.next();
            if (element instanceof HtmlOption) {
                if (i == index) {
                    element.replace(newOption);
                    return;
                }
                i++;
            }
        }
    }

    /**
     * Add a new option at the end.
     * @param newOption the new option to add
     */
    public void appendOption(final HtmlOption newOption) {
        appendChild(newOption);
    }

    /**
     * Sets the "selected" state of the specified option. If this "select" element
     * is single-select, then calling this method will deselect all other options.
     * <p>
     * Only options that are actually in the document may be selected.
     * </p>
     *
     * @param <P> the page type
     * @param optionValue the value of the option that is to change
     * @param isSelected true if the option is to become selected
     * @return the page contained in the current window as returned
     *         by {@link org.htmlunit.WebClient#getCurrentWindow()}
     */
    public <P extends Page> P setSelectedAttribute(final String optionValue, final boolean isSelected) {
        return setSelectedAttribute(optionValue, isSelected, true);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the "selected" state of the specified option. If this "select" element
     * is single-select, then calling this method will deselect all other options.
     * <p>
     * Only options that are actually in the document may be selected.
     * </p>
     *
     * @param <P> the page type
     * @param optionValue the value of the option that is to change
     * @param isSelected true if the option is to become selected
     * @param invokeOnFocus whether to set focus or not.
     * @return the page contained in the current window as returned
     *         by {@link org.htmlunit.WebClient#getCurrentWindow()}
     */
    @SuppressWarnings("unchecked")
    public <P extends Page> P setSelectedAttribute(final String optionValue,
            final boolean isSelected, final boolean invokeOnFocus) {
        try {
            final HtmlOption selected = getOptionByValue(optionValue);
            return setSelectedAttribute(selected, isSelected, invokeOnFocus, true, false, true);
        }
        catch (final ElementNotFoundException e) {
            for (final HtmlOption o : getSelectedOptions()) {
                o.setSelected(false);
            }
            return (P) getPage();
        }
    }

    /**
     * Sets the "selected" state of the specified option. If this "select" element
     * is single-select, then calling this method will deselect all other options.
     * <p>
     * Only options that are actually in the document may be selected.
     * </p>
     *
     * @param <P> the page type
     * @param selectedOption the option that is to change
     * @param isSelected true if the option is to become selected
     * @return the page contained in the current window as returned
     *         by {@link org.htmlunit.WebClient#getCurrentWindow()}
     */
    public <P extends Page> P setSelectedAttribute(final HtmlOption selectedOption, final boolean isSelected) {
        return setSelectedAttribute(selectedOption, isSelected, true, true, false, true);
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets the "selected" state of the specified option. If this "select" element
     * is single-select, then calling this method will deselect all other options.
     * <p>
     * Only options that are actually in the document may be selected.
     * </p>
     *
     * @param <P> the page type
     * @param selectedOption the option that is to change
     * @param isSelected true if the option is to become selected
     * @param invokeOnFocus whether to set focus or not.
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param isClick is mouse clicked
     * @return the page contained in the current window as returned
     *         by {@link org.htmlunit.WebClient#getCurrentWindow()}
     */
    @SuppressWarnings("unchecked")
    public <P extends Page> P setSelectedAttribute(final HtmlOption selectedOption, final boolean isSelected,
        final boolean invokeOnFocus, final boolean shiftKey, final boolean ctrlKey, final boolean isClick) {
        if (isSelected && invokeOnFocus) {
            ((HtmlPage) getPage()).setFocusedElement(this);
        }

        final boolean changeSelectedState = selectedOption.isSelected() != isSelected;

        if (changeSelectedState) {
            doSelectOption(selectedOption, isSelected, shiftKey, ctrlKey, isClick);
            HtmlInput.executeOnChangeHandlerIfAppropriate(this);
        }

        return (P) getPage().getWebClient().getCurrentWindow().getEnclosedPage();
    }

    private void doSelectOption(final HtmlOption selectedOption,
            final boolean isSelected, final boolean shiftKey, final boolean ctrlKey, final boolean isClick) {
        // caution the HtmlOption may have been created from js and therefore the select now need
        // to "know" that it is selected
        if (isMultipleSelectEnabled()) {
            selectedOption.setSelectedInternal(isSelected);
            if (isClick && !ctrlKey) {
                if (!shiftKey) {
                    setOnlySelected(selectedOption, isSelected);
                    lastSelectedIndex_ = getOptions().indexOf(selectedOption);
                }
                else if (isSelected && lastSelectedIndex_ != -1) {
                    final List<HtmlOption> options = getOptions();
                    final int newIndex = options.indexOf(selectedOption);
                    for (int i = 0; i < options.size(); i++) {
                        options.get(i).setSelectedInternal(isBetween(i, lastSelectedIndex_, newIndex));
                    }
                }
            }
        }
        else {
            setOnlySelected(selectedOption, isSelected);
        }
    }

    /**
     * Sets the given {@link HtmlOption} as the only selected one.
     * @param selectedOption the selected {@link HtmlOption}
     * @param isSelected whether selected or not
     */
    void setOnlySelected(final HtmlOption selectedOption, final boolean isSelected) {
        for (final HtmlOption option : getOptions()) {
            option.setSelectedInternal(option == selectedOption && isSelected);
        }
    }

    private static boolean isBetween(final int number, final int min, final int max) {
        return max > min ? number >= min && number <= max : number >= max && number <= min;
    }

    /**
     * {@inheritDoc}
     * Disabled options (or options inside of a disabled optgroup) are not submitted, even if they are selected.
     */
    @Override
    public NameValuePair[] getSubmitNameValuePairs() {
        final String name = getNameAttribute();

        final List<NameValuePair> pairs = new ArrayList<>();
        for (final HtmlOption option : getSelectedOptions()) {
            if (!option.isDisabled()) {
                pairs.add(new NameValuePair(name, option.getValueAttribute()));
            }
        }
        return pairs.toArray(new NameValuePair[0]);
    }

    /**
     * Indicates if this select is submittable.
     * @return {@code false} if not
     */
    boolean isValidForSubmission() {
        return getOptionSize() > 0;
    }

    /**
     * Returns the value of this element to what it was at the time the page was loaded.
     */
    @Override
    public void reset() {
        for (final HtmlOption option : getOptions()) {
            option.reset();
        }
        selectDefaultOption();
    }

    /**
     * {@inheritDoc}
     * @see SubmittableElement#setDefaultValue(String)
     */
    @Override
    public void setDefaultValue(final String defaultValue) {
        setSelectedAttribute(defaultValue, true);
    }

    /**
     * {@inheritDoc}
     * @see SubmittableElement#setDefaultValue(String)
     */
    @Override
    public String getDefaultValue() {
        final List<HtmlOption> options = getSelectedOptions();
        if (options.isEmpty()) {
            return "";
        }
        return options.get(0).getValueAttribute();
    }

    /**
     * {@inheritDoc}
     * This implementation is empty; only checkboxes and radio buttons
     * really care what the default checked value is.
     * @see SubmittableElement#setDefaultChecked(boolean)
     * @see HtmlRadioButtonInput#setDefaultChecked(boolean)
     * @see HtmlCheckBoxInput#setDefaultChecked(boolean)
     */
    @Override
    public void setDefaultChecked(final boolean defaultChecked) {
        // Empty.
    }

    /**
     * {@inheritDoc}
     * This implementation returns {@code false}; only checkboxes and
     * radio buttons really care what the default checked value is.
     * @see SubmittableElement#isDefaultChecked()
     * @see HtmlRadioButtonInput#isDefaultChecked()
     * @see HtmlCheckBoxInput#isDefaultChecked()
     */
    @Override
    public boolean isDefaultChecked() {
        return false;
    }

    /**
     * Returns {@code true} if this select is using "multiple select".
     * @return {@code true} if this select is using "multiple select"
     */
    public boolean isMultipleSelectEnabled() {
        return isAttributeDefined(getAttributeDirect("multiple"));
    }

    /**
     * Returns the {@link HtmlOption} object that corresponds to the specified value.
     *
     * @param value the value to search by
     * @return the {@link HtmlOption} object that corresponds to the specified value
     * @throws ElementNotFoundException If a particular element could not be found in the DOM model
     */
    public HtmlOption getOptionByValue(final String value) throws ElementNotFoundException {
        WebAssert.notNull(VALUE_ATTRIBUTE, value);
        for (final HtmlOption option : getOptions()) {
            if (option.getValueAttribute().equals(value)) {
                return option;
            }
        }
        throw new ElementNotFoundException("option", VALUE_ATTRIBUTE, value);
    }

    /**
     * Returns the {@link HtmlOption} object that has the specified text.
     *
     * @param text the text to search by
     * @return the {@link HtmlOption} object that has the specified text
     * @throws ElementNotFoundException If a particular element could not be found in the DOM model
     */
    public HtmlOption getOptionByText(final String text) throws ElementNotFoundException {
        WebAssert.notNull("text", text);
        for (final HtmlOption option : getOptions()) {
            if (option.getText().equals(text)) {
                return option;
            }
        }
        throw new ElementNotFoundException("option", "text", text);
    }

    /**
     * Returns the value of the attribute {@code name}. Refer to the <a
     * href="http://www.w3.org/TR/html401/">HTML 4.01</a> documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code name} or an empty string if that attribute isn't defined
     */
    public final String getNameAttribute() {
        return getAttributeDirect(NAME_ATTRIBUTE);
    }

    /**
     * Returns the value of the attribute {@code size}. Refer to the <a
     * href="http://www.w3.org/TR/html401/">HTML 4.01</a> documentation for
     * details on the use of this attribute.
     *
     * @return the value of the attribute {@code size} or an empty string if that attribute isn't defined
     */
    public final String getSizeAttribute() {
        return getAttributeDirect("size");
    }

    /**
     * Returns the size or 0 if not defined or not convertable to int.
     * NOTE: this currently diverges from the HTML specification, which defines
     * the default {@code size} IDL value as 1 for a single select and 4 for a
     * multiple select.
     *
     * @return the size or 0 if not defined or not convertable to int
     */
    public final int getSize() {
        return HtmlUtils.parseNonNegativeInteger(getSizeAttribute(), 0);
    }

    /**
     * Returns the value of the attribute {@code multiple}. Refer to the <a
     * href="http://www.w3.org/TR/html401/">HTML 4.01</a> documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code multiple} or an empty string if that attribute isn't defined
     */
    public final String getMultipleAttribute() {
        return getAttributeDirect("multiple");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final String getDisabledAttribute() {
        return getAttributeDirect(ATTRIBUTE_DISABLED);
    }

    /**
     * Returns the value of the attribute {@code tabindex}. Refer to the <a
     * href="http://www.w3.org/TR/html401/">HTML 4.01</a> documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code tabindex} or an empty string if that attribute isn't defined
     */
    public final String getTabIndexAttribute() {
        return getAttributeDirect("tabindex");
    }

    /**
     * Returns the value of the attribute {@code onfocus}. Refer to the <a
     * href="http://www.w3.org/TR/html401/">HTML 4.01</a> documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code onfocus} or an empty string if that attribute isn't defined
     */
    public final String getOnFocusAttribute() {
        return getAttributeDirect("onfocus");
    }

    /**
     * Returns the value of the attribute {@code onblur}. Refer to the <a
     * href="http://www.w3.org/TR/html401/">HTML 4.01</a> documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code onblur} or an empty string if that attribute isn't defined
     */
    public final String getOnBlurAttribute() {
        return getAttributeDirect("onblur");
    }

    /**
     * Returns the value of the attribute {@code onchange}. Refer to the <a
     * href="http://www.w3.org/TR/html401/">HTML 4.01</a> documentation for details on the use of this attribute.
     *
     * @return the value of the attribute {@code onchange} or an empty string if that attribute isn't defined
     */
    public final String getOnChangeAttribute() {
        return getAttributeDirect("onchange");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DisplayStyle getDefaultStyleDisplay() {
        return DisplayStyle.INLINE_BLOCK;
    }

    /**
     * Returns the value of the {@code selectedIndex} property.
     * @return the selectedIndex property
     */
    public int getSelectedIndex() {
        final List<HtmlOption> selectedOptions = getSelectedOptions();
        if (selectedOptions.isEmpty()) {
            return -1;
        }
        final List<HtmlOption> allOptions = getOptions();
        return allOptions.indexOf(selectedOptions.get(0));
    }

    /**
     * Sets the value of the {@code selectedIndex} property. Any previously selected
     * options are always deselected first; if {@code index} is negative or is out of
     * range for the current number of options, the result is that nothing is selected.
     * @param index the new value
     */
    public void setSelectedIndex(final int index) {
        for (final HtmlOption itemToUnSelect : getSelectedOptions()) {
            setSelectedAttribute(itemToUnSelect, false);
        }
        if (index < 0) {
            return;
        }

        final List<HtmlOption> allOptions = getOptions();

        if (index < allOptions.size()) {
            final HtmlOption itemToSelect = allOptions.get(index);
            setSelectedAttribute(itemToSelect, true, false, true, false, true);
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Resets the selectedIndex if needed.
     */
    public void ensureSelectedIndex() {
        if (getOptionSize() == 0) {
            setSelectedIndex(-1);
        }
        else {
            selectDefaultOption();
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * @param option the option to search for
     * @return the index of the provided option or zero if not found. CAUTION: this is
     *     ambiguous with an option that is genuinely found at index zero; callers cannot
     *     distinguish "not found" from "found as the first option" from the return value alone
     */
    public int indexOf(final HtmlOption option) {
        if (option == null) {
            return 0;
        }

        int index = 0;
        for (final HtmlElement element : getHtmlElementDescendants()) {
            if (element instanceof HtmlOption) {
                if (option == element) {
                    return index;
                }
                index++;
            }
        }
        return 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isRequiredSupported() {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean willValidate() {
        return !isDisabled() && !isInsideDatalist();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCustomValidity() {
        return customValidity_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setCustomValidity(final String message) {
        customValidity_ = message;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isValid() {
        return isValidValidityState();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isCustomErrorValidityState() {
        return !StringUtils.isEmptyOrNull(customValidity_);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isValidValidityState() {
        return !isCustomErrorValidityState()
                && !isValueMissingValidityState();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isValueMissingValidityState() {
        if (!isAttributeDefined(getAttributeDirect(ATTRIBUTE_REQUIRED))) {
            return false;
        }

        final List<HtmlOption> selected = getSelectedOptions();
        if (selected.isEmpty()) {
            return true;
        }

        // per spec, this only applies to single-selection selects; a multi-select
        // or size>1 select with at least one option selected is never "missing"
        if (!isMultipleSelectEnabled() && getSize() <= 1) {
            final List<HtmlOption> options = getOptions();
            // the placeholder is the first option with an empty value, but not inside of an optgroup
            return !options.isEmpty()
                    && selected.size() == 1
                    && selected.get(0) == options.get(0)
                    && selected.get(0).getParentNode() == this
                    && selected.get(0).getValueAttribute().isEmpty();
        }

        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getValueMissingMessage() {
        return "Please select an item in the list.";
    }
}
