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
package org.htmlunit.html;

import static org.htmlunit.util.StringUtils.toRootLowerCase;

import java.io.IOException;
import java.util.Map;

import org.htmlunit.Page;
import org.htmlunit.ScriptResult;
import org.htmlunit.SgmlPage;
import org.htmlunit.javascript.host.event.Event;
import org.htmlunit.javascript.host.event.KeyboardEvent;
import org.htmlunit.util.StringUtils;

/**
 * Wrapper for the HTML element "input".
 *
 * @author Mike Bowler
 * @author David K. Taylor
 * @author Christian Sell
 * @author Marc Guillemot
 * @author Mike Bresnahan
 * @author Daniel Gredler
 * @author Bruce Faulkner
 * @author Ahmed Ashour
 * @author Benoit Heinrich
 * @author Ronald Brill
 * @author Frank Danek
 */
public class HtmlRadioButtonInput extends HtmlInput implements LabelableElement {

    /**
     * Value to use if no specified <code>value</code> attribute.
     */
    private static final String DEFAULT_VALUE = "on";

    private boolean defaultCheckedState_;
    private boolean checkedState_;

    /** True from the state update done by a click until the click event is processed. */
    private boolean clickInProgress_;
    private boolean clickCanceled_;
    private boolean checkedBeforeClick_;
    private HtmlRadioButtonInput checkedInGroupBeforeClick_;

    /**
     * Creates an instance.
     * If no value is specified, it is set to "on" as browsers do
     * even if spec says that it is not allowed
     * (<a href="http://www.w3.org/TR/REC-html40/interact/forms.html#adef-value-INPUT">W3C</a>).
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the page that contains this element
     * @param attributes the initial attributes
     */
    HtmlRadioButtonInput(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);

        if (!isAttributeDefined(getAttributeDirect(VALUE_ATTRIBUTE))) {
            setRawValue(DEFAULT_VALUE);
        }

        defaultCheckedState_ = hasAttribute(ATTRIBUTE_CHECKED);
        checkedState_ = defaultCheckedState_;
    }

    /**
     * Returns {@code true} if this element is currently selected.
     * @return {@code true} if this element is currently selected
     */
    @Override
    public boolean isChecked() {
        return checkedState_;
    }

    /**
     * {@inheritDoc}
     * @see SubmittableElement#reset()
     */
    @Override
    public void reset() {
        setChecked(defaultCheckedState_);
    }

    void setCheckedInternal(final boolean isChecked) {
        checkedState_ = isChecked;
    }

    /**
     * Sets the {@code checked} attribute.
     *
     * @param isChecked true if this element is to be selected
     * @return the page that occupies this window after setting checked status
     *         It may be the same window, or it may be a freshly loaded one.
     */
    @Override
    public Page setChecked(final boolean isChecked) {
        Page page = getPage();

        final boolean changed = isChecked() != isChecked;
        checkedState_ = isChecked;
        if (isChecked) {
            updateRadioButtonSelection(page);
        }

        if (changed) {
            final ScriptResult scriptResult = fireEvent(Event.TYPE_CHANGE);
            if (scriptResult != null && page != null) {
                page = page.getEnclosingWindow().getWebClient().getCurrentWindow().getEnclosedPage();
            }
        }
        return page;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void doType(final int keyCode, final boolean lastType) throws IOException {
        if (keyCode == KeyboardEvent.DOM_VK_SPACE) {
            click();
            return;
        }

        super.doType(keyCode, lastType);
    }

    /**
     * Override of default clickAction that makes this radio button the selected
     * one when it is clicked.
     * {@inheritDoc}
     *
     * @throws IOException if an IO error occurred
     */
    @Override
    protected boolean doClickStateUpdate(final boolean shiftKey, final boolean ctrlKey) throws IOException {
        final boolean changed = !isChecked();
        clickInProgress_ = true;
        clickCanceled_ = false;
        checkedBeforeClick_ = isChecked();
        checkedInGroupBeforeClick_ = getCheckedInGroup();

        updateRadioButtonSelection(getPage());

        super.doClickStateUpdate(shiftKey, ctrlKey);
        return changed;
    }

    /**
     * Updates radio selection within form context or page scope.
     */
    private void updateRadioButtonSelection(final Page page) {
        // a radio button without a name (or with an empty name) is not part of a group
        if (StringUtils.isEmptyOrNull(getNameAttribute())) {
            setCheckedInternal(true);
            return;
        }

        final HtmlForm form = getEnclosingForm();
        if (form != null) {
            form.setCheckedRadioButton(this);
        }
        else if (page != null && page.isHtmlPage()) {
            setCheckedForPage((HtmlPage) page);
        }
    }

    /**
     * Select the specified radio button in the page (outside any &lt;form&gt;).
     */
    private void setCheckedForPage(final HtmlPage htmlPage) {
        final String name = getNameAttribute();
        for (final DomElement htmlElement : getElementsWithSameName(htmlPage, name)) {
            if (htmlElement instanceof HtmlRadioButtonInput radioInput) {
                if (name.equals(radioInput.getNameAttribute())
                        && radioInput.getEnclosingForm() == null) {
                    radioInput.setCheckedInternal(radioInput == this);
                }
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected ScriptResult doClickFireClickEvent(final Event event) {
        try {
            return super.doClickFireClickEvent(event);
        }
        finally {
            clickInProgress_ = false;
            checkedInGroupBeforeClick_ = null;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void doClickFireChangeEvent() {
        if (clickCanceled_) {
            return;
        }
        executeOnInputAndChangeHandlerIfAppropriate(this);
    }

    /**
     * Restores the state of the group if the click event is canceled; canceled events of other types
     * (e.g. mousedown) do not change the state.
     * {@inheritDoc}
     */
    @Override
    protected void preventDefault() {
        if (!clickInProgress_) {
            return;
        }

        clickCanceled_ = true;
        checkedState_ = checkedBeforeClick_;
        if (!checkedBeforeClick_ && checkedInGroupBeforeClick_ != null) {
            checkedInGroupBeforeClick_.setCheckedInternal(true);
        }
    }

    /**
     * Returns the checked radio button of the group this radio button belongs to.
     *
     * @return the checked radio button or {@code null} if there is none
     */
    private HtmlRadioButtonInput getCheckedInGroup() {
        final String name = getNameAttribute();
        if (isChecked() || StringUtils.isEmptyOrNull(name)) {
            return isChecked() ? this : null;
        }

        final HtmlForm form = getEnclosingForm();
        for (final DomElement htmlElement : getGroupCandidates(name)) {
            if (htmlElement instanceof HtmlRadioButtonInput radioInput
                    && radioInput.isChecked()
                    && name.equals(radioInput.getNameAttribute())
                    && radioInput.getEnclosingForm() == form) {
                return radioInput;
            }
        }
        return null;
    }

    /**
     * {@inheritDoc}
     * Also sets the value to the new default value.
     * @see SubmittableElement#setDefaultValue(String)
     */
    @Override
    public void setDefaultValue(final String defaultValue) {
        super.setDefaultValue(defaultValue);
        setValue(defaultValue);
    }

    /**
     * {@inheritDoc}
     * Also sets the default value.
     */
    @Override
    public void setValue(final String newValue) {
        super.setValue(newValue);
        super.setDefaultValue(newValue);
    }

    /**
     * {@inheritDoc}
     * @see SubmittableElement#setDefaultChecked(boolean)
     */
    @Override
    public void setDefaultChecked(final boolean defaultChecked) {
        defaultCheckedState_ = defaultChecked;
        setChecked(isDefaultChecked());
    }

    /**
     * {@inheritDoc}
     * @see SubmittableElement#isDefaultChecked()
     */
    @Override
    public boolean isDefaultChecked() {
        return defaultCheckedState_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean isStateUpdateFirst() {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void onAddedToPage() {
        super.onAddedToPage();
        setChecked(isChecked());
    }

    @Override
    protected Object getInternalValue() {
        return isChecked();
    }

    @Override
    void handleFocusLostValueChanged() {
        // ignore
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void setAttributeNS(final String namespaceURI, final String qualifiedName, final String attributeValue,
            final boolean notifyAttributeChangeListeners, final boolean notifyMutationObservers) {
        final String qualifiedNameLC = toRootLowerCase(qualifiedName);

        if (VALUE_ATTRIBUTE.equals(qualifiedNameLC)) {
            super.setAttributeNS(namespaceURI, qualifiedNameLC, attributeValue, notifyAttributeChangeListeners,
                    notifyMutationObservers);
            setRawValue(attributeValue);
            return;
        }

        if (ATTRIBUTE_CHECKED.equals(qualifiedNameLC)) {
            checkedState_ = true;
        }
        super.setAttributeNS(namespaceURI, qualifiedNameLC, attributeValue, notifyAttributeChangeListeners,
                notifyMutationObservers);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean propagateClickStateUpdateToParent() {
        return false;
    }

    /**
     * {@inheritDoc}
     * <p>If one radio button of the group is required and none is checked, the value is missing
     * for all radio buttons of the group.</p>
     */
    @Override
    public boolean isValueMissingValidityState() {
        final String name = getNameAttribute();
        if (isChecked() || StringUtils.isEmptyOrNull(name)) {
            // without a name the radio button is not part of a group
            return false;
        }

        final HtmlForm form = getEnclosingForm();
        // this radio button is not part of the candidates if it has no parent
        boolean required = isRequired();

        for (final DomElement htmlElement : getGroupCandidates(name)) {
            if (htmlElement instanceof HtmlRadioButtonInput radioInput
                    && name.equals(radioInput.getNameAttribute())
                    && radioInput.getEnclosingForm() == form) {
                if (radioInput.isChecked()) {
                    return false;
                }
                required = required || radioInput.isRequired();
            }
        }
        return required;
    }

    /**
     * Returns the candidates for the radio buttons with the given name; the name index of
     * the page is used if possible (this is much faster than checking the whole document).
     * The caller has still to check the name (and the type) of the returned elements.
     *
     * @param page the page
     * @param name the name
     * @return the candidates
     */
    private Iterable<? extends DomElement> getElementsWithSameName(final SgmlPage page, final String name) {
        if (isAttachedToPage() && page instanceof HtmlPage htmlPage && !StringUtils.isEmptyOrNull(name)) {
            return htmlPage.getElementsByName(name);
        }
        return page.getHtmlElementDescendants();
    }

    /**
     * Returns the candidates for the radio button group of this element; only the elements of the
     * same tree are returned. This works also if this element is not attached to the page.
     *
     * @param name the name of the group
     * @return the candidates
     */
    private Iterable<? extends DomElement> getGroupCandidates(final String name) {
        if (isAttachedToPage() && getPage() instanceof HtmlPage) {
            return getElementsWithSameName(getPage(), name);
        }

        DomNode root = this;
        while (root.getParentNode() != null) {
            root = root.getParentNode();
        }
        return root.getHtmlElementDescendants();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    void takeOverChecked(final boolean checked) {
        checkedState_ = checked;
        if (checked) {
            // only one of the group
            updateRadioButtonSelection(getPage());
        }
    }
}
