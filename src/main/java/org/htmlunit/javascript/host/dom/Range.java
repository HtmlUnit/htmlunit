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
package org.htmlunit.javascript.host.dom;

import java.util.HashSet;

import org.htmlunit.BrowserVersion;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.RhinoException;
import org.htmlunit.css.ComputedCssStyleDeclaration;
import org.htmlunit.html.DomCharacterData;
import org.htmlunit.html.DomDocumentFragment;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomText;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.ScriptElementSupport;
import org.htmlunit.html.impl.SimpleRange;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.host.html.HTMLElement;
import org.slf4j.LoggerFactory;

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
     * JavaScript constructor; the start and the end is the start of the document.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        final Document document = getWindow().getDocument();
        internSetStartContainer(document);
        internSetEndContainer(document);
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
    public void setStart(final Object refNode, final Object offset) {
        final Node container = toNode(refNode, "setStart");
        internSetStart(container, toOffset(container, offset, "setStart"));
    }

    /**
     * Sets the start of the range to be after the node.
     * @param refNode the reference node
     */
    @JsxFunction
    public void setStartAfter(final Object refNode) {
        final Node node = toNode(refNode, "setStartAfter");
        internSetStart(getParentOrDie(node, "setStartAfter"), getPositionInContainer(node) + 1);
    }

    /**
     * Sets the start of the range to be before the node.
     * @param refNode the reference node
     */
    @JsxFunction
    public void setStartBefore(final Object refNode) {
        final Node node = toNode(refNode, "setStartBefore");
        internSetStart(getParentOrDie(node, "setStartBefore"), getPositionInContainer(node));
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
    public void setEnd(final Object refNode, final Object offset) {
        final Node container = toNode(refNode, "setEnd");
        internSetEnd(container, toOffset(container, offset, "setEnd"));
    }

    /**
     * Sets the end of the range to be after the node.
     * @param refNode the reference node
     */
    @JsxFunction
    public void setEndAfter(final Object refNode) {
        final Node node = toNode(refNode, "setEndAfter");
        internSetEnd(getParentOrDie(node, "setEndAfter"), getPositionInContainer(node) + 1);
    }

    /**
     * Sets the end of the range to be before the node.
     * @param refNode the reference node
     */
    @JsxFunction
    public void setEndBefore(final Object refNode) {
        final Node node = toNode(refNode, "setEndBefore");
        internSetEnd(getParentOrDie(node, "setEndBefore"), getPositionInContainer(node));
    }

    /**
     * Select the contents within a node.
     * @param refNode Node to select from
     */
    @JsxFunction
    public void selectNodeContents(final Object refNode) {
        final Node node = toNode(refNode, "selectNodeContents");
        checkContainer(node, "selectNodeContents");
        internSetStartContainer(node);
        internSetStartOffset(0);
        internSetEndContainer(node);
        internSetEndOffset(getNodeLength(node));
    }

    /**
     * Converts the argument to a node or throws a {@code TypeError}.
     *
     * @param node the argument
     * @param functionName the name of the called function
     * @return the node
     */
    private static Node toNode(final Object node, final String functionName) {
        if (node instanceof Node result) {
            return result;
        }
        throw JavaScriptEngine.typeError("Failed to execute '" + functionName + "' on 'Range': "
                + "parameter 1 is not of type 'Node'.");
    }

    /**
     * Converts the argument to an offset inside of the node; throws an exception if the node can't be the container
     * of a range or if the offset is greater than the length of the node.
     *
     * @param container the node
     * @param offset the argument
     * @param functionName the name of the called function
     * @return the offset
     */
    private int toOffset(final Node container, final Object offset, final String functionName) {
        checkContainer(container, functionName);

        // unsigned long, a negative number is a very large one
        final long result = JavaScriptEngine.toUint32(offset);
        if (result > getNodeLength(container)) {
            throw rangeException(functionName, "The offset " + result + " is larger than the node's length ("
                    + getNodeLength(container) + ").", DOMException.INDEX_SIZE_ERR);
        }
        return (int) result;
    }

    private void checkContainer(final Node container, final String functionName) {
        if (container instanceof DocumentType) {
            throw rangeException(functionName, "The node provided is a doctype.",
                    DOMException.INVALID_NODE_TYPE_ERR);
        }
    }

    private Node getParentOrDie(final Node node, final String functionName) {
        final Node parent = node.getParent();
        if (parent == null) {
            throw rangeException(functionName, "the given Node has no parent.", DOMException.INVALID_NODE_TYPE_ERR);
        }
        return parent;
    }

    private RhinoException rangeException(final String functionName, final String message, final int type) {
        return JavaScriptEngine.asJavaScriptException(getWindow(),
                "Failed to execute '" + functionName + "' on 'Range': " + message, type);
    }

    /**
     * Returns the length of a node, the number of characters or the number of children.
     *
     * @param node the node
     * @return the length
     *
     * @see <a href="https://dom.spec.whatwg.org/#concept-node-length">DOM Standard - node length</a>
     */
    private static int getNodeLength(final Node node) {
        if (node.getDomNodeOrDie() instanceof DomCharacterData characterData) {
            return characterData.getLength();
        }
        return node.getChildNodes().getLength();
    }

    /**
     * Selects a node and its contents.
     * @param refNode the node to select
     */
    @JsxFunction
    public void selectNode(final Object refNode) {
        final Node node = toNode(refNode, "selectNode");
        final Node parent = getParentOrDie(node, "selectNode");
        final int position = getPositionInContainer(node);
        internSetStart(parent, position);
        internSetEnd(parent, position + 1);
    }

    /**
     * Collapse a Range onto one of its boundaries.
     * @param toStart if {@code true}, collapses the Range onto its start; else collapses it onto its end
     */
    @JsxFunction(length = 0)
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
            // in contrast to innerHTML, the scripts are executed if the fragment is added to the document
            ScriptElementSupport.allowExecution(fragment);
        }
        catch (final Exception e) {
            LoggerFactory.getLogger(Range.class).error("Unexpected exception occurred in createContextualFragment", e);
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
            final Runnable collapse = prepareCollapse();
            final HtmlUnitScriptable contents = getSimpleRange().extractContents().getScriptableObject();
            collapse.run();
            return contents;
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
        if (how < START_TO_START || how > END_TO_START) {
            throw rangeException("compareBoundaryPoints", "The comparison method provided must be one of "
                    + "'START_TO_START', 'START_TO_END', 'END_TO_END', or 'END_TO_START'.",
                    DOMException.NOT_SUPPORTED_ERR);
        }
        if (getRoot(internGetStartContainer()) != getRoot(sourceRange.internGetStartContainer())) {
            throw rangeException("compareBoundaryPoints",
                    "The source range is in a different document than this range.",
                    DOMException.WRONG_DOCUMENT_ERR);
        }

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
     * Compares the given position with this range.
     *
     * @param refNode the container of the position
     * @param offset the offset of the position
     * @return -1, 0, or 1 if the position is before, inside, or after the range
     *
     * @see <a href="https://dom.spec.whatwg.org/#dom-range-comparepoint">DOM Standard - comparePoint()</a>
     */
    @JsxFunction
    public int comparePoint(final Object refNode, final Object offset) {
        final Node container = toNode(refNode, "comparePoint");
        if (getRoot(container) != getRoot(internGetStartContainer())) {
            throw rangeException("comparePoint", "The node provided and the range are not in the same tree.",
                    DOMException.WRONG_DOCUMENT_ERR);
        }
        return comparePoint(container, toOffset(container, offset, "comparePoint"));
    }

    private int comparePoint(final Node container, final int offset) {
        if (comparePositions(container, offset, internGetStartContainer(), internGetStartOffset()) < 0) {
            return -1;
        }
        if (comparePositions(container, offset, internGetEndContainer(), internGetEndOffset()) > 0) {
            return 1;
        }
        return 0;
    }

    /**
     * Returns whether the given position is inside of this range.
     *
     * @param refNode the container of the position
     * @param offset the offset of the position
     * @return {@code true} if the position is inside of the range
     *
     * @see <a href="https://dom.spec.whatwg.org/#dom-range-ispointinrange">DOM Standard - isPointInRange()</a>
     */
    @JsxFunction
    public boolean isPointInRange(final Object refNode, final Object offset) {
        final Node container = toNode(refNode, "isPointInRange");
        return getRoot(container) == getRoot(internGetStartContainer())
                && comparePoint(container, toOffset(container, offset, "isPointInRange")) == 0;
    }

    /**
     * Returns whether at least a part of the node is inside of this range.
     *
     * @param refNode the node
     * @return {@code true} if the node intersects this range
     *
     * @see <a href="https://dom.spec.whatwg.org/#dom-range-intersectsnode">DOM Standard - intersectsNode()</a>
     */
    @JsxFunction
    public boolean intersectsNode(final Object refNode) {
        final Node node = toNode(refNode, "intersectsNode");
        if (getRoot(node) != getRoot(internGetStartContainer())) {
            return false;
        }
        final Node parent = node.getParent();
        if (parent == null) {
            return true;
        }

        final int offset = getPositionInContainer(node);
        return comparePositions(parent, offset, internGetEndContainer(), internGetEndOffset()) < 0
                && comparePositions(parent, offset + 1, internGetStartContainer(), internGetStartOffset()) > 0;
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
            final Runnable collapse = prepareCollapse();
            getSimpleRange().deleteContents();
            collapse.run();
        }
        catch (final IllegalStateException e) {
            throw JavaScriptEngine.reportRuntimeError(e.getMessage(), e);
        }
    }

    /**
     * Determines the position of this range after the contents is removed.
     *
     * @return the action to be executed after the contents is removed
     *
     * @see <a href="https://dom.spec.whatwg.org/#dom-range-deletecontents">DOM Standard - deleteContents()</a>
     */
    private Runnable prepareCollapse() {
        Node container = internGetStartContainer();
        int offset = internGetStartOffset();
        final Node end = internGetEndContainer();
        if (!container.contains(end)) {
            Node reference = container;
            while (reference.getParent() != null && !reference.getParent().contains(end)) {
                reference = reference.getParent();
            }
            container = reference.getParent();
            offset = getPositionInContainer(reference) + 1;
        }

        final Node newContainer = container;
        final int newOffset = offset;
        return () -> {
            internSetStartContainer(newContainer);
            internSetStartOffset(newOffset);
            internSetEndContainer(newContainer);
            internSetEndOffset(newOffset);
        };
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
        catch (final org.w3c.dom.DOMException e) {
            throw JavaScriptEngine.asJavaScriptException(getWindow(),
                    "Failed to execute 'surroundContents' on 'Range': " + e.getMessage(),
                    DOMException.INVALID_STATE_ERR, e);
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
            return initHostObject(new Range(getSimpleRange().cloneRange()));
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
        if (isWithoutWindow()) {
            return rectList;
        }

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
        if (isWithoutWindow()) {
            return initHostObject(new DOMRect(0, 0, 0, 0));
        }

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

    /**
     * Returns whether the document of this range has no window; there is no layout.
     *
     * @return {@code true} if there is no window
     */
    private boolean isWithoutWindow() {
        return getSimpleRange().getStartContainer().getPage().getEnclosingWindow() == null;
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
