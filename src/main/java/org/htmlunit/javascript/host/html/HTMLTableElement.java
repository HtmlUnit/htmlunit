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
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlTable;
import org.htmlunit.html.HtmlTableBody;
import org.htmlunit.html.HtmlTableFooter;
import org.htmlunit.html.HtmlTableHeader;
import org.htmlunit.html.HtmlTableRow;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.dom.Node;

/**
 * The JavaScript object {@code HTMLTableElement}.
 *
 * @author David D. Kilzer
 * @author Mike Bowler
 * @author Daniel Gredler
 * @author Chris Erskine
 * @author Marc Guillemot
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 * @author Eduardo Afonso
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlTable.class)
public class HTMLTableElement extends HTMLElement {

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the table's caption element, or {@code null} if none exists. If more than one
     * caption is declared in the table, this method returns the first one.
     * @return the table's caption element
     */
    @JsxGetter
    public HtmlUnitScriptable getCaption() {
        final List<HtmlElement> captions = getDomNodeOrDie().getStaticElementsByTagName("caption");
        if (captions.isEmpty()) {
            return null;
        }
        return getScriptableFor(captions.get(0));
    }

    /**
     * Sets the caption.
     * @param o the caption
     */
    @JsxSetter
    public void setCaption(final Object o) {
        if (!(o instanceof HTMLTableCaptionElement caption)) {
            throw JavaScriptEngine.typeError("Not a caption");
        }

        // remove old caption (if any)
        deleteCaption();

        getDomNodeOrDie().appendChild(caption.getDomNodeOrDie());
    }

    /**
     * Returns the table's tfoot element, or {@code null} if none exists. If more than one
     * tfoot is declared in the table, this method returns the first one.
     * @return the table's tfoot element
     */
    @JsxGetter
    public HtmlUnitScriptable getTFoot() {
        final List<HtmlElement> tfoots = getDomNodeOrDie().getStaticElementsByTagName("tfoot");
        if (tfoots.isEmpty()) {
            return null;
        }
        return getScriptableFor(tfoots.get(0));
    }

    /**
     * Sets the tFoot.
     * @param o the tFoot
     */
    @JsxSetter
    public void setTFoot(final Object o) {
        if (!(o instanceof HTMLTableSectionElement element
            && "TFOOT".equals(element.getTagName()))) {
            throw JavaScriptEngine.typeError("Not a tFoot");
        }

        // remove old caption (if any)
        deleteTFoot();

        getDomNodeOrDie().appendChild(element.getDomNodeOrDie());
    }

    /**
     * Returns the table's thead element, or {@code null} if none exists. If more than one
     * thead is declared in the table, this method returns the first one.
     * @return the table's thead element
     */
    @JsxGetter
    public HtmlUnitScriptable getTHead() {
        final List<HtmlElement> theads = getDomNodeOrDie().getStaticElementsByTagName("thead");
        if (theads.isEmpty()) {
            return null;
        }
        return getScriptableFor(theads.get(0));
    }

    /**
     * Sets the {@code tHead}.
     * @param o the {@code tHead}
     */
    @JsxSetter
    public void setTHead(final Object o) {
        if (!(o instanceof HTMLTableSectionElement element
            && "THEAD".equals(element.getTagName()))) {
            throw JavaScriptEngine.typeError("Not a tHead");
        }

        // remove old caption (if any)
        deleteTHead();

        getDomNodeOrDie().appendChild(element.getDomNodeOrDie());
    }

    /**
     * Returns the tbody's in the table.
     * @return the tbody's in the table
     */
    @JsxGetter
    public HtmlUnitScriptable getTBodies() {
        final HtmlTable table = (HtmlTable) getDomNodeOrDie();
        final HTMLCollection bodies = new HTMLCollection(table, false);
        bodies.setElementsSupplier((Supplier<List<DomNode>> & Serializable) () -> new ArrayList<>(table.getBodies()));
        return bodies;
    }

    /**
     * If this table does not have a caption, this method creates an empty table caption,
     * adds it to the table and then returns it. If one or more captions already exist,
     * this method returns the first existing caption.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/createCaption">MDN Documentation</a>
     * @return a newly added caption if no caption exists, or the first existing caption
     */
    @JsxFunction
    public HtmlUnitScriptable createCaption() {
        return getScriptableFor(getDomNodeOrDie().appendChildIfNoneExists("caption"));
    }

    /**
     * If this table does not have a tfoot element, this method creates an empty tfoot
     * element, adds it to the table and then returns it. If this table already has a
     * tfoot element, this method returns the existing tfoot element.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/createTFoot">MDN Documentation</a>
     * @return a newly added tfoot element if none exists, or the first existing tfoot element
     */
    @JsxFunction
    public HtmlUnitScriptable createTFoot() {
        return getScriptableFor(getDomNodeOrDie().appendChildIfNoneExists("tfoot"));
    }

    /**
     * If this table does not have a tbody element, this method creates an empty tbody
     * element, adds it to the table and then returns it. If this table already has a
     * tbody element, this method returns the existing tbody element.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/createTBody">MDN Documentation</a>
     * @return a newly added tbody element if none exists, or the first existing tbody element
     */
    @JsxFunction
    public HtmlUnitScriptable createTBody() {
        return getScriptableFor(getDomNodeOrDie().appendChildIfNoneExists("tbody"));
    }

    /**
     * If this table does not have a thead element, this method creates an empty
     * thead element, adds it to the table and then returns it. If this table
     * already has a thead element, this method returns the existing thead element.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/createTHead">MDN Documentation</a>
     * @return a newly added thead element if none exists, or the first existing thead element
     */
    @JsxFunction
    public HtmlUnitScriptable createTHead() {
        return getScriptableFor(getDomNodeOrDie().appendChildIfNoneExists("thead"));
    }

    /**
     * Deletes this table's caption. If the table has multiple captions, this method
     * deletes only the first caption. If this table does not have any captions, this
     * method does nothing.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/deleteCaption">MDN Documentation</a>
     */
    @JsxFunction
    public void deleteCaption() {
        getDomNodeOrDie().removeChild("caption", 0);
    }

    /**
     * Deletes this table's tfoot element. If the table has multiple tfoot elements, this
     * method deletes only the first tfoot element. If this table does not have any tfoot
     * elements, this method does nothing.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/deleteTFoot">MDN Documentation</a>
     */
    @JsxFunction
    public void deleteTFoot() {
        getDomNodeOrDie().removeChild("tfoot", 0);
    }

    /**
     * Deletes this table's thead element. If the table has multiple thead elements, this
     * method deletes only the first thead element. If this table does not have any thead
     * elements, this method does nothing.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/deleteTHead">MDN Documentation</a>
     */
    @JsxFunction
    public void deleteTHead() {
        getDomNodeOrDie().removeChild("thead", 0);
    }

    /**
     * Inserts a new row at the specified index in the element's row collection. If the index
     * is -1 or there is no index specified, then the row is appended at the end of the
     * element's row collection.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/insertRow">MDN Documentation</a>
     * @param index specifies where to insert the row in the row's collection.
     *        The default value is -1, which appends the new row to the end of the rows collection
     * @return the newly-created row
     */
    @JsxFunction(length = 0)
    public HtmlUnitScriptable insertRow(final Object index) {
        return insertRow(HTMLTableElement.toInsertIndex(this, index, getRows().getLength()));
    }

    /**
     * Inserts a new row at the given position.
     * @param index the index where the row should be inserted (0 &lt;= index &lt;= nbRows)
     * @return the inserted row
     */
    public HtmlUnitScriptable insertRow(final int index) {
        final HtmlTable table = (HtmlTable) getDomNodeOrDie();
        final HtmlPage page = (HtmlPage) table.getPage();
        final List<DomNode> rows = getRows(table);
        final DomElement newRow = page.createElement("tr");
        if (rows.isEmpty()) {
            final List<HtmlTableBody> bodies = table.getBodies();
            if (bodies.isEmpty()) {
                final DomElement body = page.createElement("tbody");
                body.appendChild(newRow);
                table.appendChild(body);
            }
            else {
                bodies.get(bodies.size() - 1).appendChild(newRow);
            }
        }
        else if (index >= rows.size()) {
            rows.get(rows.size() - 1).getParentNode().appendChild(newRow);
        }
        else {
            rows.get(index).insertBefore(newRow);
        }
        return getScriptableFor(newRow);
    }

    /**
     * Returns the {@code width} property.
     * @return the {@code width} property
     */
    @JsxGetter(propertyName = "width")
    public String getWidth_js() {
        return getDomNodeOrDie().getAttributeDirect("width");
    }

    /**
     * Sets the {@code width} property.
     * @param width the {@code width} property value
     */
    @JsxSetter(propertyName = "width")
    public void setWidth_js(final String width) {
        getDomNodeOrDie().setAttribute("width", width);
    }

    /**
     * Returns the {@code cellSpacing} property.
     * @return the {@code cellSpacing} property
     */
    @JsxGetter
    public String getCellSpacing() {
        return getDomNodeOrDie().getAttributeDirect("cellspacing");
    }

    /**
     * Sets the {@code cellSpacing} property.
     * @param cellSpacing the {@code cellSpacing} property value
     */
    @JsxSetter
    public void setCellSpacing(final String cellSpacing) {
        getDomNodeOrDie().setAttribute("cellspacing", cellSpacing);
    }

    /**
     * Returns the {@code cellPadding} property.
     * @return the {@code cellPadding} property
     */
    @JsxGetter
    public String getCellPadding() {
        return getDomNodeOrDie().getAttributeDirect("cellpadding");
    }

    /**
     * Sets the {@code cellPadding} property.
     * @param cellPadding the {@code cellPadding} property value
     */
    @JsxSetter
    public void setCellPadding(final String cellPadding) {
        getDomNodeOrDie().setAttribute("cellpadding", cellPadding);
    }

    /**
     * Gets the {@code border} property.
     * @return the {@code border} property
     */
    @JsxGetter
    public String getBorder() {
        return getDomNodeOrDie().getAttributeDirect("border");
    }

    /**
     * Sets the {@code border} property.
     * @param border the {@code border} property value
     */
    @JsxSetter
    public void setBorder(final String border) {
        getDomNodeOrDie().setAttribute("border", border);
    }

    /**
     * Returns the value of the {@code bgColor} property.
     * @return the value of the {@code bgColor} property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement#bgcolor">MDN Documentation</a>
     */
    @JsxGetter
    public String getBgColor() {
        return getDomNodeOrDie().getAttribute("bgColor");
    }

    /**
     * Sets the value of the {@code bgColor} property.
     * @param bgColor the value of the {@code bgColor} property
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement#bgcolor">MDN Documentation</a>
     */
    @JsxSetter
    public void setBgColor(final String bgColor) {
        setColorAttribute("bgColor", bgColor);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node appendChild(final Object childObject) {
        final Node appendedChild = super.appendChild(childObject);
        getDomNodeOrDie().getPage().clearComputedStyles(getDomNodeOrDie());
        return appendedChild;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Node removeChild(final Object childObject) {
        final Node removedChild = super.removeChild(childObject);
        getDomNodeOrDie().getPage().clearComputedStyles(getDomNodeOrDie());
        return removedChild;
    }

    /**
     * Gets the {@code summary} property.
     * @return the {@code summary} property
     */
    @JsxGetter
    public String getSummary() {
        return getDomNodeOrDie().getAttributeDirect("summary");
    }

    /**
     * Sets the {@code summary} property.
     * @param summary the {@code summary} property value
     */
    @JsxSetter
    public void setSummary(final String summary) {
        setAttribute("summary", summary);
    }

    /**
     * Gets the {@code rules} property.
     * @return the {@code rules} property
     */
    @JsxGetter
    public String getRules() {
        return getDomNodeOrDie().getAttributeDirect("rules");
    }

    /**
     * Sets the {@code rules} property.
     * @param rules the {@code rules} property value
     */
    @JsxSetter
    public void setRules(final String rules) {
        setAttribute("rules", rules);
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
     * JavaScript function {@code deleteRow}; the index is required.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments (the index)
     * @param function the function
     */
    @JsxFunction(functionName = "deleteRow")
    public static void jsDeleteRow(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof HTMLTableElement table)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }
        if (args.length < 1) {
            throw JavaScriptEngine.typeError("Failed to execute 'deleteRow' on 'HTMLTableElement': "
                    + "1 argument required, but only 0 present.");
        }
        table.deleteRow(JavaScriptEngine.toInt32(args[0]));
    }

    /**
     * Deletes the row at the specified index.
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/deleteRow">MDN Documentation</a>
     * @param rowIndex the zero-based index of the row to delete
     */
    public void deleteRow(final int rowIndex) {
        HTMLTableElement.deleteRow(this, getRows(), rowIndex);
    }

    /**
     * Returns the rows in the element.
     * @return the rows in the element
     */
    @JsxGetter
    public HTMLCollection getRows() {
        final HtmlTable table = (HtmlTable) getDomNodeOrDie();
        final HTMLCollection rows = new HTMLCollection(table, false);
        rows.setElementsSupplier((Supplier<List<DomNode>> & Serializable) () -> getRows(table));
        return rows;
    }

    /**
     * Returns the rows of the given table in the order of the {@code rows} property: first the rows of all headers,
     * then the rows of the table itself and of all bodies, and at the end the rows of all footers.
     * @param table the table
     * @return the rows
     * @see <a href="https://html.spec.whatwg.org/multipage/tables.html#dom-table-rows">HTML Standard</a>
     */
    static List<DomNode> getRows(final HtmlTable table) {
        final List<DomNode> rows = new ArrayList<>();
        final List<DomNode> footerRows = new ArrayList<>();
        int headerRowCount = 0;
        for (final DomNode child : table.getChildren()) {
            if (child instanceof HtmlTableRow) {
                rows.add(child);
            }
            else if (child instanceof HtmlTableHeader) {
                final List<DomNode> headerRows = new ArrayList<>();
                addChildRows(child, headerRows);
                rows.addAll(headerRowCount, headerRows);
                headerRowCount += headerRows.size();
            }
            else if (child instanceof HtmlTableBody) {
                addChildRows(child, rows);
            }
            else if (child instanceof HtmlTableFooter) {
                addChildRows(child, footerRows);
            }
        }
        rows.addAll(footerRows);
        return rows;
    }

    /**
     * Adds all rows that are children of the given section to the list.
     * @param section the header, body, or footer
     * @param rows the list to be filled
     */
    private static void addChildRows(final DomNode section, final List<DomNode> rows) {
        for (final DomNode child : section.getChildren()) {
            if (child instanceof HtmlTableRow) {
                rows.add(child);
            }
        }
    }

    /**
     * Returns the {@code frame} property.
     *
     * @return the value of the {@code frame} attribute
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLTableElement/frame">MDN Documentation</a>
     */
    @JsxGetter
    public String getFrame() {
        return getDomNodeOrDie().getAttributeDirect("frame");
    }

    /**
     * Sets the {@code frame} property.
     *
     * @param frame the new value
     */
    @JsxSetter
    public void setFrame(final String frame) {
        getDomNodeOrDie().setAttribute("frame", frame);
    }

    /**
     * Converts the argument of {@code insertRow()}.
     *
     * @param element the table or the table section
     * @param index the argument; undefined and -1 select the position after the last row
     * @param rowCount the number of rows
     * @return the index, a number from zero to rowCount
     */
    static int toInsertIndex(final HTMLElement element, final Object index, final int rowCount) {
        final int rowIndex = JavaScriptEngine.isUndefined(index) ? -1 : JavaScriptEngine.toInt32(index);
        if (rowIndex == -1) {
            return rowCount;
        }

        if (rowIndex < 0 || rowIndex > rowCount) {
            throw JavaScriptEngine.asJavaScriptException(
                    element.getWindow(),
                    "Index or size is negative or greater than the allowed amount "
                            + "(index: " + rowIndex + ", " + rowCount + " rows)",
                    DOMException.INDEX_SIZE_ERR);
        }
        return rowIndex;
    }

    /**
     * Implementation of {@code deleteRow()} for the table and the table sections.
     *
     * @param element the table or the table section
     * @param rows the rows of the element
     * @param rowIndex the index of the row to delete; -1 selects the last row
     */
    static void deleteRow(final HTMLElement element, final HTMLCollection rows, final int rowIndex) {
        final int rowCount = rows.getLength();
        if (rowIndex == -1 && rowCount == 0) {
            return;
        }

        final int index = rowIndex == -1 ? rowCount - 1 : rowIndex;
        if (index < 0 || index >= rowCount) {
            throw JavaScriptEngine.asJavaScriptException(
                    element.getWindow(),
                    "Index or size is negative or greater than the allowed amount",
                    DOMException.INDEX_SIZE_ERR);
        }

        final HtmlUnitScriptable row = (HtmlUnitScriptable) rows.item(Integer.valueOf(index));
        row.getDomNodeOrDie().remove();
    }
}
