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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlTable;
import org.htmlunit.html.HtmlTableBody;
import org.htmlunit.html.HtmlTableFooter;
import org.htmlunit.html.HtmlTableHeader;
import org.htmlunit.html.HtmlTableCell;
import org.htmlunit.html.HtmlTableRow;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.DOMException;

/**
 * The JavaScript object {@code HTMLTableRowElement}.
 *
 * @author Daniel Gredler
 * @author Marc Guillemot
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 * @author Eduardo Afonso
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableRowElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlTableRow.class)
public class HTMLTableRowElement extends HTMLElement {

    /** The default value of the "vAlign" property. */
    private static final String VALIGN_DEFAULT_VALUE = "top";

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the index of the row within the parent table.
     * @return the index of the row within the parent table
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableRowElement/rowIndex">MDN Documentation</a>
     */
    @JsxGetter
    public int getRowIndex() {
        final DomNode row = getDomNodeOrDie();
        DomNode parent = row.getParentNode();
        if (isTableSection(parent)) {
            parent = parent.getParentNode();
        }
        if (parent instanceof HtmlTable table) {
            return HTMLTableElement.getRows(table).indexOf(row);
        }
        return -1;
    }

    /**
     * Returns the index of the row within the enclosing thead, tbody or tfoot. If the row is a child of
     * the table this is the same as the row index.
     * @return the index of the row within the enclosing thead, tbody or tfoot
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableRowElement/sectionRowIndex">MDN Documentation</a>
     * @see <a href="http://www.w3.org/TR/2000/WD-DOM-Level-1-20000929/level-one-html.html#ID-79105901">
     *     DOM Level 1</a>
     */
    @JsxGetter
    public int getSectionRowIndex() {
        DomNode row = getDomNodeOrDie();
        final DomNode parent = row.getParentNode();
        if (parent instanceof HtmlTable) {
            return getRowIndex();
        }
        if (!isTableSection(parent)) {
            return -1;
        }
        int index = -1;
        while (row != null) {
            if (row instanceof HtmlTableRow) {
                index++;
            }
            row = row.getPreviousSibling();
        }
        return index;
    }

    /**
     * Checks for a thead, tbody, or tfoot.
     * @param node the node to check, may be {@code null}
     * @return {@code true} if the node is a thead, tbody, or tfoot
     */
    private static boolean isTableSection(final DomNode node) {
        return node instanceof HtmlTableHeader || node instanceof HtmlTableBody || node instanceof HtmlTableFooter;
    }

    /**
     * Returns the cells in the row.
     * @return the cells in the row
     */
    @JsxGetter
    public HTMLCollection getCells() {
        final HtmlTableRow row = (HtmlTableRow) getDomNodeOrDie();

        final HTMLCollection cells = new HTMLCollection(row, false);
        cells.setElementsSupplier((Supplier<List<DomNode>> & Serializable) () -> getCells(row));
        return cells;
    }

    /**
     * Returns the cells of the given row like the {@code cells} property; only the children of the row, not the
     * cells inside of a form.
     * @param row the row
     * @return the cells
     * @see <a href="https://html.spec.whatwg.org/multipage/tables.html#dom-tr-cells">HTML Standard</a>
     */
    static List<DomNode> getCells(final HtmlTableRow row) {
        final List<DomNode> cells = new ArrayList<>();
        for (final DomNode child : row.getChildren()) {
            if (child instanceof HtmlTableCell) {
                cells.add(child);
            }
        }
        return cells;
    }

    /**
     * Returns the value of the {@code bgColor} attribute.
     * @return the value of the {@code bgColor} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableRowElement#bgcolor">MDN Documentation</a>
     */
    @JsxGetter
    public String getBgColor() {
        return getDomNodeOrDie().getAttribute("bgColor");
    }

    /**
     * Sets the value of the {@code bgColor} attribute.
     * @param bgColor the value of the {@code bgColor} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableRowElement#bgcolor">MDN Documentation</a>
     */
    @JsxSetter
    public void setBgColor(final String bgColor) {
        setColorAttribute("bgColor", bgColor);
    }

    /**
     * Inserts a new cell at the specified index in the element's cells collection. If the index
     * is -1 or there is no index specified, then the cell is appended at the end of the
     * element's cells collection.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableRowElement/insertCell">MDN Documentation</a>
     * @param index specifies where to insert the cell in the 'tr'.
     *        The default value is -1, which appends the new cell to the end of the cells collection
     * @return the newly-created cell
     */
    @JsxFunction
    public HtmlUnitScriptable insertCell(final Object index) {
        int position = -1;
        if (!JavaScriptEngine.isUndefined(index)) {
            position = JavaScriptEngine.toInt32(index);
        }
        final HtmlTableRow htmlRow = (HtmlTableRow) getDomNodeOrDie();

        final List<DomNode> cells = getCells(htmlRow);
        final boolean indexValid = position >= -1 && position <= cells.size();
        if (indexValid) {
            final DomElement newCell = ((HtmlPage) htmlRow.getPage()).createElement("td");
            if (position == -1 || position == cells.size()) {
                htmlRow.appendChild(newCell);
            }
            else {
                cells.get(position).insertBefore(newCell);
            }
            return getScriptableFor(newCell);
        }
        throw JavaScriptEngine.asJavaScriptException(
                getWindow(),
                "Index or size is negative or greater than the allowed amount",
                DOMException.INDEX_SIZE_ERR);
    }

    /**
     * JavaScript function {@code deleteCell}; the index is required.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments (the index)
     * @param function the function
     */
    @JsxFunction(functionName = "deleteCell")
    public static void jsDeleteCell(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof HTMLTableRowElement row)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }
        if (args.length < 1) {
            throw JavaScriptEngine.typeError("Failed to execute 'deleteCell' on 'HTMLTableRowElement': "
                    + "1 argument required, but only 0 present.");
        }
        row.deleteCell(JavaScriptEngine.toInt32(args[0]));
    }

    /**
     * Deletes the cell at the specified index in the element's cells collection. If the index
     * is -1, then the last cell is deleted.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableRowElement/deleteCell">MDN Documentation</a>
     * @see <a href="http://www.w3.org/TR/2003/REC-DOM-Level-2-HTML-20030109/html.html#ID-11738598">W3C DOM Level2</a>
     * @param index specifies the cell to delete.
     */
    public void deleteCell(final int index) {
        int position = index;

        final HtmlTableRow htmlRow = (HtmlTableRow) getDomNodeOrDie();

        final List<DomNode> cells = getCells(htmlRow);
        final int cellCount = cells.size();
        if (position == -1) {
            if (cellCount == 0) {
                return;
            }
            position = cellCount - 1;
        }
        final boolean indexValid = position >= 0 && position < cellCount;
        if (!indexValid) {
            throw JavaScriptEngine.asJavaScriptException(
                    getWindow(),
                    "Index or size is negative or greater than the allowed amount",
                    DOMException.INDEX_SIZE_ERR);
        }

        cells.get(position).remove();
    }

    /**
     * Overwritten to throw an exception.
     * @param value the new value for replacing this node
     */
    @Override
    public void setOuterHTML(final Object value) {
        throw JavaScriptEngine.reportRuntimeError("outerHTML is read-only for tag 'tr'");
    }

    /**
     * Returns the value of the {@code align} property.
     * @return the value of the {@code align} property
     */
    @JsxGetter
    public String getAlign() {
        return getAlign(true);
    }

    /**
     * Sets the value of the {@code align} property.
     * @param align the value of the {@code align} property
     */
    @JsxSetter
    public void setAlign(final String align) {
        setAlign(align, false);
    }

    /**
     * Returns the value of the {@code vAlign} property.
     * @return the value of the {@code vAlign} property
     */
    @JsxGetter
    public String getVAlign() {
        return getVAlign(getValidVAlignValues(), VALIGN_DEFAULT_VALUE);
    }

    /**
     * Sets the value of the {@code vAlign} property.
     * @param vAlign the value of the {@code vAlign} property
     */
    @JsxSetter
    public void setVAlign(final Object vAlign) {
        setVAlign(vAlign, getValidVAlignValues());
    }

    /**
     * Returns the valid "vAlign" values for this element, depending on the browser being emulated.
     * @return the valid "vAlign" values for this element, depending on the browser being emulated
     */
    private String[] getValidVAlignValues() {
        return null;
    }

    /**
     * Returns the value of the {@code ch} property.
     * @return the value of the {@code ch} property
     */
    @Override
    @JsxGetter
    public String getCh() {
        return super.getCh();
    }

    /**
     * Sets the value of the {@code ch} property.
     * @param ch the value of the {@code ch} property
     */
    @Override
    @JsxSetter
    public void setCh(final String ch) {
        super.setCh(ch);
    }

    /**
     * Returns the value of the {@code chOff} property.
     * @return the value of the {@code chOff} property
     */
    @Override
    @JsxGetter
    public String getChOff() {
        return super.getChOff();
    }

    /**
     * Sets the value of the {@code chOff} property.
     * @param chOff the value of the {@code chOff} property
     */
    @Override
    @JsxSetter
    public void setChOff(final String chOff) {
        super.setChOff(chOff);
    }
}
