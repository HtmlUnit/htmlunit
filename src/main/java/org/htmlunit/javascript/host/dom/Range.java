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

import java.util.HashSet;

import org.apache.commons.logging.LogFactory;
import org.htmlunit.BrowserVersion;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.WebWindow;
import org.htmlunit.css.ComputedCssStyleDeclaration;
import org.htmlunit.html.DomCharacterData;
import org.htmlunit.html.DomDocumentFragment;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomText;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.impl.SimpleRange;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.host.DOMRect;
import org.htmlunit.javascript.host.DOMRectList;
import org.htmlunit.javascript.host.html.HTMLElement;

/**
 * The JavaScript object that represents a Range.
 *
 * @see <a href="http://www.xulplanet.com/references/objref/Range.html">XULPlanet</a>
 * @see <a href="http://www.w3.org/TR/DOM-Level-2-Traversal-Range/ranges.html">DOM-Level-2-Traversal-Range</a>
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Daniel Gredler
 * @author James Phillpotts
 * @author Ronald Brill
 * @author Claniel (github.com/Claniel)
 */
@JsxClass
public class Range extends AbstractRange {

    /** Comparison mode for compareBoundaryPoints. */
    @JsxConstant
    public static final int START_TO_START = 0;

    /** Comparison mode for compareBoundaryPoints. */
    @JsxConstant
    public static final int START_TO_END = 1;

    /** Comparison mode for compareBoundaryPoints. */
    @JsxConstant
    public static final int END_TO_END = 2;

    /** Comparison mode for compareBoundaryPoints. */
    @JsxConstant
    public static final int END_TO_START = 3;

    /**
     * Creates an instance.
     */
    public Range() {
        super();
    }

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Creates a new instance.
     * @param document the HTML document creating the range
     */
    public Range(final Document document) {
        super(document, document, 0, 0);
    }

    Range(final SimpleRange simpleRange) {
        super(simpleRange.getStartContainer().getScriptableObject(),
                simpleRange.getEndContainer().getScriptableObject(),
                simpleRange.getStartOffset(),
                simpleRange.getEndOffset());
    }

    /**
     * Sets the attributes describing the start of a Range.
     * @param refNode the reference node
     * @param offset the offset value within the node
     */
    @JsxFunction
    public void setStart(final Node refNode, final int offset) {
        if (refNode == null) {
            throw JavaScriptEngine.reportRuntimeError("It is illegal to call Range.setStart() with a null node.");
        }
        internSetStart(refNode, offset);
    }

    /**
     * Sets the start of the range to be after the node.
     * @param refNode the reference node
     */
    @JsxFunction
    public void setStartAfter(final Node refNode) {
        if (refNode == null) {
            throw JavaScriptEngine.reportRuntimeError("It is illegal to call Range.setStartAfter() with a null node.");
        }
        internSetStart(refNode.getParent(), getPositionInContainer(refNode) + 1);
    }

    /**
     * Sets the start of the range to be before the node.
     * @param refNode the reference node
     */
    @JsxFunction
    public void setStartBefore(final Node refNode) {
        if (refNode == null) {
            throw JavaScriptEngine.reportRuntimeError("It is illegal to call Range.setStartBefore() with a null node.");
        }
        internSetStart(refNode.getParent(), getPositionInContainer(refNode));
    }

    /**
     * Sets the start; the range is collapsed if the new start is behind the end (or in a different tree).
     */
    private void internSetStart(final Node container, final int offset) {
        internSetStartContainer(container);
        internSetStartOffset(offset);

        if (!isStartBeforeOrEqualEnd()) {
            internSetEndContainer(container);
            internSetEndOffset(offset);
        }
    }

    /**
     * Sets the end; the range is collapsed if the new end is before the start (or in a different tree).
     */
    private void internSetEnd(final Node container, final int offset) {
        internSetEndContainer(container);
        internSetEndOffset(offset);

        if (!isStartBeforeOrEqualEnd()) {
            internSetStartContainer(container);
            internSetStartOffset(offset);
        }
    }

    private boolean isStartBeforeOrEqualEnd() {
        final Node start = internGetStartContainer();
        final Node end = internGetEndContainer();
        return start != null && end != null
                && getRoot(start) == getRoot(end)
                && comparePositions(start, internGetStartOffset(), end, internGetEndOffset()) <= 0;
    }

    private static Node getRoot(final Node node) {
        Node root = node;
        for (Node parent = root.getParent(); parent != null; parent = root.getParent()) {
            root = parent;
        }
        return root;
    }

    /**
     * Compares two boundary points of the same tree.
     * @return -1, 0, or 1 if the first point is before, equal to, or after the second one
     *
     * @see <a href="https://dom.spec.whatwg.org/#concept-range-bp-position">DOM Standard</a>
     */
    private static int comparePositions(final Node node, final int offset,
            final Node otherNode, final int otherOffset) {
        if (node == otherNode) {
            return Integer.compare(offset, otherOffset);
        }

        final int position = node.compareDocumentPosition(otherNode);
        if ((position & Node.DOCUMENT_POSITION_CONTAINED_BY) != 0) {
            return getPositionInContainer(getChildContaining(node, otherNode)) < offset ? 1 : -1;
        }
        if ((position & Node.DOCUMENT_POSITION_CONTAINS) != 0) {
            return getPositionInContainer(getChildContaining(otherNode, node)) < otherOffset ? -1 : 1;
        }
        return (position & Node.DOCUMENT_POSITION_PRECEDING) != 0 ? 1 : -1;
    }

    private static Node getChildContaining(final Node ancestor, final Node node) {
        Node child = node;
        while (child.getParent() != ancestor) {
            child = child.getParent();
        }
        return child;
    }

    private static int getPositionInContainer(final Node refNode) {
        int i = 0;
        Node node = refNode;
        while (node.getPreviousSibling() != null) {
            node = node.getPreviousSibling();
            i++;
        }
        return i;
    }

    /**
     * Sets the attributes describing the end of a Range.
     * @param refNode the reference node
     * @param offset the offset value within the node
     */
    @JsxFunction
    public void setEnd(final Node refNode, final int offset) {
        if (refNode == null) {
            throw JavaScriptEngine.reportRuntimeError("It is illegal to call Range.setEnd() with a null node.");
        }
        internSetEnd(refNode, offset);
    }

    /**
     * Sets the end of the range to be after the node.
     * @param refNode the reference node
     */
    @JsxFunction
    public void setEndAfter(final Node refNode) {
        if (refNode == null) {
            throw JavaScriptEngine.reportRuntimeError("It is illegal to call Range.setEndAfter() with a null node.");
        }
        internSetEnd(refNode.getParent(), getPositionInContainer(refNode) + 1);
    }

    /**
     * Sets the end of the range to be before the node.
     * @param refNode the reference node
     */
    @JsxFunction
    public void setEndBefore(final Node refNode) {
        if (refNode == null) {
            throw JavaScriptEngine.reportRuntimeError("It is illegal to call Range.setEndBefore() with a null node.");
        }
        internSetEnd(refNode.getParent(), getPositionInContainer(refNode));
    }

    /**
     * Select the contents within a node.
     * @param refNode Node to select from
     */
    @JsxFunction
    public void selectNodeContents(final Node refNode) {
        internSetStartContainer(refNode);
        internSetStartOffset(0);
        internSetEndContainer(refNode);
        if (refNode.getDomNodeOrDie() instanceof DomCharacterData characterData) {
            internSetEndOffset(characterData.getLength());
        }
        else {
            internSetEndOffset(refNode.getChildNodes().getLength());
        }
    }

    /**
     * Selects a node and its contents.
     * @param refNode the node to select
     */
    @JsxFunction
    public void selectNode(final Node refNode) {
        setStartBefore(refNode);
        setEndAfter(refNode);
    }

    /**
     * Collapse a Range onto one of its boundaries.
     * @param toStart if {@code true}, collapses the Range onto its start; else collapses it onto its end
     */
    @JsxFunction
    public void collapse(final boolean toStart) {
        if (toStart) {
            internSetEndContainer(internGetStartContainer());
            internSetEndOffset(internGetStartOffset());
        }
        else {
            internSetStartContainer(internGetEndContainer());
            internSetStartOffset(internGetEndOffset());
        }
    }

    /**
     * Returns the deepest common ancestor container of the Range's two boundary points.
     * @return the deepest common ancestor container of the Range's two boundary points
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getCommonAncestorContainer() {
        final HashSet<Node> startAncestors = new HashSet<>();
        Node ancestor = internGetStartContainer();
        while (ancestor != null) {
            startAncestors.add(ancestor);
            ancestor = ancestor.getParent();
        }

        ancestor = internGetEndContainer();
        while (ancestor != null) {
            if (startAncestors.contains(ancestor)) {
                return ancestor;
            }
            ancestor = ancestor.getParent();
        }

        return JavaScriptEngine.UNDEFINED;
    }

    /**
     * Parses an HTML snippet.
     * @param valueAsString text that contains text and tags to be converted to a document fragment
     * @return a document fragment
     * @see <a href="https://developer.mozilla.org/en-US/docs/DOM/range.createContextualFragment">Mozilla
     *     documentation</a>
     */
    @JsxFunction
    public HtmlUnitScriptable createContextualFragment(final String valueAsString) {
        final SgmlPage page = internGetStartContainer().getDomNodeOrDie().getPage();
        final DomDocumentFragment fragment = new DomDocumentFragment(page);
        try {
            final WebClient webClient = page.getWebClient();
            webClient.getPageCreator().getHtmlParser()
                    .parseFragment(webClient, fragment,
                            internGetStartContainer().getDomNodeOrDie(), valueAsString, false);
        }
        catch (final Exception e) {
            LogFactory.getLog(Range.class).error("Unexpected exception occurred in createContextualFragment", e);
            throw JavaScriptEngine.reportRuntimeError("Unexpected exception occurred in createContextualFragment: "
                    + e.getMessage(), e);
        }

        return fragment.getScriptableObject();
    }

    /**
     * Moves this range's contents from the document tree into a document fragment.
     * @return the new document fragment containing the range contents
     */
    @JsxFunction
    public HtmlUnitScriptable extractContents() {
        try {
            return getSimpleRange().extractContents().getScriptableObject();
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Compares the boundary points of two Ranges.
     * @param how a constant describing the comparison method
     * @param sourceRange the Range to compare boundary points with this range
     * @return -1, 0, or 1, indicating whether the corresponding boundary-point of range is respectively before,
     *         equal to, or after the corresponding boundary-point of sourceRange.
     */
    @JsxFunction
    public int compareBoundaryPoints(final int how, final Range sourceRange) {
        final Node nodeForThis;
        final int offsetForThis;
        if (START_TO_START == how || END_TO_START == how) {
            nodeForThis = internGetStartContainer();
            offsetForThis = internGetStartOffset();
        }
        else {
            nodeForThis = internGetEndContainer();
            offsetForThis = internGetEndOffset();
        }

        final Node nodeForOther;
        final int offsetForOther;
        if (START_TO_END == how || START_TO_START == how) {
            nodeForOther = sourceRange.internGetStartContainer();
            offsetForOther = sourceRange.internGetStartOffset();
        }
        else {
            nodeForOther = sourceRange.internGetEndContainer();
            offsetForOther = sourceRange.internGetEndOffset();
        }

        return comparePositions(nodeForThis, offsetForThis, nodeForOther, offsetForOther);
    }

    /**
     * Returns a clone of the range in a document fragment.
     * @return a clone
     */
    @JsxFunction
    public HtmlUnitScriptable cloneContents() {
        try {
            return getSimpleRange().cloneContents().getScriptableObject();
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Deletes the contents of the range.
     */
    @JsxFunction
    public void deleteContents() {
        try {
            getSimpleRange().deleteContents();
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Inserts a new node at the beginning of the range. If the range begins at an offset, the node is split.
     * @param newNode The node to insert
     * @see <a href="https://developer.mozilla.org/en/DOM/range">https://developer.mozilla.org/en/DOM/range</a>
     */
    @JsxFunction
    public void insertNode(final Node newNode) {
        try {
            getSimpleRange().insertNode(newNode.getDomNodeOrDie());
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Surrounds the contents of the range in a new node.
     * @param newNode The node to surround the range in
     */
    @JsxFunction
    public void surroundContents(final Node newNode) {
        try {
            getSimpleRange().surroundContents(newNode.getDomNodeOrDie());
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Returns a clone of the range.
     * @return a clone of the range
     */
    @JsxFunction
    public Range cloneRange() {
        try {
            return new Range(getSimpleRange().cloneRange());
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Releases Range from use to improve performance.
     */
    @JsxFunction
    public void detach() {
        // Java garbage collection should take care of this for us
    }

    /**
     * Returns the text of the Range.
     * @return the text
     */
    @JsxFunction(functionName = "toString")
    public String jsToString() {
        try {
            return getText();
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Retrieves a collection of rectangles that describes the layout of the contents of an object
     * or range within the client. Each rectangle describes a single line.
     * @return a collection of rectangles that describes the layout of the contents
     */
    @JsxFunction
    public DOMRectList getClientRects() {
        final DOMRectList rectList = initHostObject(new DOMRectList());

        try {
            // simple impl for now
            for (final DomNode node : getSimpleRange().containedNodes()) {
                final HtmlUnitScriptable scriptable = node.getScriptableObject();
                if (scriptable instanceof HTMLElement element) {
                    final DOMRect rect = element.getBoundingClientRect();
                    initHostObject(rect);
                    rectList.add(rect);
                }
                else if (node instanceof DomText domText) {
                    final DOMRect rect = getTextNodeRect(domText);
                    if (rect != null) {
                        rectList.add(rect);
                    }
                }
            }

            return rectList;
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Returns an object that bounds the contents of the range.
     * this a rectangle enclosing the union of the bounding rectangles for all the elements in the range.
     * @return an object the bounds the contents of the range
     */
    @JsxFunction
    public DOMRect getBoundingClientRect() {
        final DOMRect rect = initHostObject(new DOMRect(Integer.MAX_VALUE, Integer.MAX_VALUE, 0, 0));

        try {
            // simple impl for now
            for (final DomNode node : getSimpleRange().containedNodes()) {
                final HtmlUnitScriptable scriptable = node.getScriptableObject();

                DOMRect childRect = null;
                if (scriptable instanceof HTMLElement element) {
                    childRect = element.getBoundingClientRect();
                }
                else if (node instanceof DomText domText) {
                    childRect = getTextNodeRect(domText);
                }

                if (childRect != null) {
                    rect.setX(Math.min(rect.getX(), childRect.getX()));
                    rect.setY(Math.min(rect.getY(), childRect.getY()));
                    rect.setWidth(Math.max(rect.getWidth(), childRect.getWidth()));
                    rect.setHeight(Math.max(rect.getHeight(), childRect.getHeight()));
                }
            }

            return rect;
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    private DOMRect getTextNodeRect(final DomText node) {
        // Text nodes have no scriptable; use to the parent element for some calculation
        final DomNode parent = node.getParentNode();
        if (!(parent instanceof HtmlElement parentHtml)) {
            return null;
        }

        final HTMLElement parentScriptable = parentHtml.getScriptableObject();
        final DOMRect parentRect = parentScriptable.getBoundingClientRect();

        final SgmlPage page = parent.getPage();
        final WebWindow webWindow = page.getEnclosingWindow();
        final ComputedCssStyleDeclaration style = webWindow.getComputedStyle((DomElement) parent, null);
        final BrowserVersion browserVersion = page.getWebClient().getBrowserVersion();

        final String fontSize = style.getFontSize();
        final int fontHeight = browserVersion.getFontHeight(fontSize);

        // Estimate the x offset of the text node's start within the parent.
        // Sum the widths of all preceding text/inline siblings to get the base offset.
        double siblingOffset = 0;
        for (final DomNode sibling : parent.getChildren()) {
            if (sibling == node) {
                break;
            }
            if (sibling instanceof DomText sibText) {
                // skip whitespace-only text nodes — they collapse to nothing in HTML
                final String visible = sibText.getVisibleText().trim();
                if (!visible.isEmpty()) {
                    siblingOffset += browserVersion.getTextWidth(visible, fontSize);
                }
            }
            else if (sibling instanceof HtmlElement siblingElement) {
                final ComputedCssStyleDeclaration sibStyle =
                        webWindow.getComputedStyle(siblingElement, null);
                siblingOffset += sibStyle.getCalculatedWidth(true, true);
            }
        }

        final boolean startIsThisNode = getSimpleRange().getStartContainer() == node;
        final boolean endIsThisNode   = getSimpleRange().getEndContainer() == node;

        final String visibleText = node.getVisibleText().trim();
        final int length = visibleText.length();

        final int startChar = startIsThisNode ? Math.min(getSimpleRange().getStartOffset(), length) : 0;
        final int endChar = endIsThisNode ? Math.min(getSimpleRange().getEndOffset(), length) : length;

        final double rectLeft  = parentRect.getX() + siblingOffset
                + browserVersion.getTextWidth(visibleText.substring(0, startChar), fontSize);
        final double rectWidth = endChar > startChar
                ? browserVersion.getTextWidth(visibleText.substring(startChar, endChar), fontSize)
                : 0;

        return initHostObject(new DOMRect(rectLeft, parentRect.getY(), rectWidth, fontHeight));
    }
}
