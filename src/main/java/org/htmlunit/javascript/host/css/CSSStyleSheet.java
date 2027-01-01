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
package org.htmlunit.javascript.host.css;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.css.CssStyleSheet;
import org.htmlunit.cssparser.dom.AbstractCSSRuleImpl;
import org.htmlunit.cssparser.dom.CSSCharsetRuleImpl;
import org.htmlunit.cssparser.dom.CSSRuleListImpl;
import org.htmlunit.cssparser.parser.InputSource;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.host.html.HTMLElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.DOMException;

/**
 * A JavaScript object for {@code CSSStyleSheet}.
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/CSSStyleSheet">MDN Documentation</a>
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Guy Burton
 * @author Frank Danek
 * @author Carsten Steul
 */
@JsxClass
public class CSSStyleSheet extends StyleSheet {

    private static final Logger LOG = LoggerFactory.getLogger(CSSStyleSheet.class);

    /** The parsed stylesheet which this host object wraps. */
    private CssStyleSheet styleSheet_;

    /** The collection of rules defined in this style sheet. */
    private CSSRuleList cssRules_;
    private List<Integer> cssRulesIndexFix_;

    /** The import rule importing this stylesheet (if any). */
    private CSSImportRule ownerRule_;

    /**
     * Creates a new empty stylesheet.
     */
    public CSSStyleSheet() {
        super(null);
        styleSheet_ = new CssStyleSheet(null, (InputSource) null, null);
    }

    /**
     * Creates a new empty stylesheet.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        styleSheet_ = new CssStyleSheet(null, (InputSource) null, null);
    }

    /**
     * Creates a new stylesheet representing the CSS stylesheet for the specified input source.
     * @param element the owning node
     * @param source the input source which contains the CSS stylesheet which this stylesheet host object represents
     * @param uri this stylesheet's URI (used to resolved contained @import rules)
     */
    public CSSStyleSheet(final HTMLElement element, final InputSource source, final String uri) {
        super(element);

        setParentScope(getTopLevelScope(element.getParentScope()));
        setPrototype(getPrototype(CSSStyleSheet.class));

        styleSheet_ = new CssStyleSheet(element.getDomNodeOrDie(), source, uri);
    }

    /**
     * Creates a new stylesheet representing the CSS stylesheet for the specified input source.
     * @param element the owning node
     * @param styleSheet the source which contains the CSS stylesheet which this stylesheet host object represents
     * @param uri this stylesheet's URI (used to resolved contained @import rules)
     */
    public CSSStyleSheet(final HTMLElement element, final String styleSheet, final String uri) {
        super(element);

        CssStyleSheet css = null;
        try (InputSource source = new InputSource(new StringReader(styleSheet))) {
            css = new CssStyleSheet(element.getDomNodeOrDie(), source, uri);
        }
        catch (final IOException e) {
            LOG.error(e.getMessage(), e);
        }

        setParentScope(element.getParentScope());
        setPrototype(getPrototype(CSSStyleSheet.class));

        styleSheet_ = css;
    }

    /**
     * Creates a new stylesheet representing the specified CSS stylesheet.
     * @param element the owning node
     * @param parentScope the parent scope
     * @param cssStyleSheet the CSS stylesheet which this stylesheet host object represents
     */
    public CSSStyleSheet(final HTMLElement element, final VarScope parentScope,
            final CssStyleSheet cssStyleSheet) {
        super(element);

        setParentScope(parentScope);
        setPrototype(getPrototype(CSSStyleSheet.class));
        styleSheet_ = cssStyleSheet;
    }

    /**
     * Returns the wrapped stylesheet.
     * @return the wrapped stylesheet
     */
    @Override
    public CssStyleSheet getCssStyleSheet() {
        return styleSheet_;
    }

    /**
     * Returns the import rule importing this stylesheet.
     * @return the import rule or {@code null}
     */
    @JsxGetter
    public CSSImportRule getOwnerRule() {
        return ownerRule_;
    }

    /**
     * Sets the import rule importing this stylesheet.
     * @param ownerRule the import rule
     */
    void setOwnerRule(final CSSImportRule ownerRule) {
        ownerRule_ = ownerRule;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CSSStyleSheet getParentStyleSheet() {
        if (ownerRule_ == null) {
            return null;
        }
        return ownerRule_.getParentStyleSheet();
    }

    /**
     * Retrieves the collection of rules defined in this style sheet.
     * @return the collection of rules defined in this style sheet
     */
    @JsxGetter
    public CSSRuleList getRules() {
        checkOriginClean("read the 'rules' property from");
        return getCssRules();
    }

    /**
     * Returns the collection of rules defined in this style sheet.
     * @return the collection of rules defined in this style sheet
     */
    @JsxGetter
    public CSSRuleList getCssRules() {
        checkOriginClean("read the 'cssRules' property from");
        initCssRules();
        return cssRules_;
    }

    /**
     * Inserts a new rule.
     * @param rule the CSS rule
     * @param position the position at which to insert the rule
     * @see <a href="http://www.w3.org/TR/DOM-Level-2-Style/css.html#CSS-CSSStyleSheet">DOM level 2</a>
     * @return the position of the inserted rule
     */
    @JsxFunction(length = 1)
    public int insertRule(final String rule, final int position) {
        checkOriginClean("execute 'insertRule' on");
        try {
            initCssRules();
            getCssStyleSheet().getWrappedSheet().insertRule(rule, fixIndex(position));
            refreshCssRules();
            clearComputedStyles();
            return position;
        }
        catch (final DOMException e) {
            // in case of error try with an empty rule
            final int pos = rule.indexOf('{');
            if (pos > -1) {
                final String newRule = rule.substring(0, pos) + "{}";
                try {
                    getCssStyleSheet().getWrappedSheet().insertRule(newRule, fixIndex(position));
                    refreshCssRules();
                    clearComputedStyles();
                    return position;
                }
                catch (final DOMException ex) {
                    // keep the original problem
                    ex.addSuppressed(e);
                    throw JavaScriptEngine.asJavaScriptException(getWindow(), ex.getMessage(), ex.code, ex);
                }
            }
            throw JavaScriptEngine.asJavaScriptException(getWindow(), e.getMessage(), e.code, e);
        }
    }

    private void refreshCssRules() {
        if (cssRules_ == null) {
            return;
        }

        cssRules_.clearRules();
        cssRulesIndexFix_.clear();

        final CSSRuleListImpl ruleList = getCssStyleSheet().getWrappedSheet().getCssRules();
        final List<AbstractCSSRuleImpl> rules = ruleList.getRules();
        int pos = 0;
        for (final AbstractCSSRuleImpl rule : rules) {
            if (rule instanceof CSSCharsetRuleImpl) {
                cssRulesIndexFix_.add(pos);
                continue;
            }

            final CSSRule cssRule = CSSRule.create(this, rule);
            if (cssRule == null) {
                cssRulesIndexFix_.add(pos);
            }
            else {
                cssRules_.addRule(cssRule);
            }
            pos++;
        }

        // reset our index also
        getCssStyleSheet().getWrappedSheet().resetRuleIndex();
    }

    private int fixIndex(final int index) {
        int fixed = index;
        for (final int fix : cssRulesIndexFix_) {
            if (fix > fixed) {
                return fixed;
            }
            fixed++;
        }
        return fixed;
    }

    /**
     * Deletes an existing rule.
     * @param position the position of the rule to be deleted
     * @see <a href="http://www.w3.org/TR/DOM-Level-2-Style/css.html#CSS-CSSStyleSheet">DOM level 2</a>
     */
    @JsxFunction
    public void deleteRule(final int position) {
        checkOriginClean("execute 'deleteRule' on");
        try {
            initCssRules();
            getCssStyleSheet().getWrappedSheet().deleteRule(fixIndex(position));
            refreshCssRules();
            clearComputedStyles();
        }
        catch (final DOMException e) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(), e.getMessage(), e.code, e);
        }
    }

    /**
     * Adds a new rule.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/CSSStyleSheet/addRule">MDN Documentation</a>
     * @param selector the selector name
     * @param rule the rule
     * @return always -1
     */
    @JsxFunction(length = 0)
    public int addRule(final String selector, final String rule) {
        checkOriginClean("execute 'addRule' on");
        String completeRule = selector + " {" + rule + "}";
        try {
            initCssRules();
            getCssStyleSheet().getWrappedSheet().insertRule(completeRule,
                    getCssStyleSheet().getWrappedSheet().getCssRules().getLength());
            refreshCssRules();
            clearComputedStyles();
        }
        catch (final DOMException e) {
            // in case of error try with an empty rule
            completeRule = selector + " {}";
            try {
                getCssStyleSheet().getWrappedSheet().insertRule(completeRule,
                        getCssStyleSheet().getWrappedSheet().getCssRules().getLength());
                refreshCssRules();
                clearComputedStyles();
            }
            catch (final DOMException ex) {
                // keep the original problem
                ex.addSuppressed(e);
                throw JavaScriptEngine.asJavaScriptException(getWindow(), ex.getMessage(), ex.code, ex);
            }
        }
        return -1;
    }

    /**
     * Deletes an existing rule.
     * @param position the position of the rule to be deleted
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/CSSStyleSheet/removeRule">MDN Documentation</a>
     */
    @JsxFunction(length = 0)
    public void removeRule(final int position) {
        checkOriginClean("execute 'removeRule' on");
        try {
            initCssRules();
            getCssStyleSheet().getWrappedSheet().deleteRule(fixIndex(position));
            refreshCssRules();
            clearComputedStyles();
        }
        catch (final DOMException e) {
            throw JavaScriptEngine.throwAsScriptRuntimeEx(e);
        }
    }

    /**
     * Returns this stylesheet's URI (used to resolved contained @import rules).
     * For inline styles this is the page uri.
     * @return this stylesheet's URI (used to resolved contained @import rules)
     */
    @Override
    public String getUri() {
        return getCssStyleSheet().getUri();
    }

    /**
     * The rules of a stylesheet that was not loaded from a CORS-same-origin response are not
     * accessible from script (the origin-clean flag of the CSSOM).
     *
     * @param action the action to report in the error message
     * @see <a href="https://drafts.csswg.org/cssom/#dom-cssstylesheet-cssrules">CSSOM - cssRules</a>
     */
    private void checkOriginClean(final String action) {
        if (!getCssStyleSheet().isOriginClean()) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "Failed to " + action + " 'CSSStyleSheet': Cannot access rules",
                    org.htmlunit.javascript.host.dom.DOMException.SECURITY_ERR);
        }
    }

    private void initCssRules() {
        if (cssRules_ == null) {
            // from now on the script is able to change the rules
            getCssStyleSheet().ensureNotShared();

            cssRules_ = new CSSRuleList(this);
            cssRulesIndexFix_ = new ArrayList<>();
            refreshCssRules();
        }
    }
}
