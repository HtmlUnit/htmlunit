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

import java.util.Map;

import org.htmlunit.SgmlPage;
import org.htmlunit.util.HtmlUtils;

/**
 * An abstract cell that provides the implementation for HtmlTableDataCell and HtmlTableHeaderCell.
 *
 * @see HtmlTableDataCell
 * @see HtmlTableHeaderCell
 *
 * @author Mike Bowler
 * @author David K. Taylor
 * @author Christian Sell
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Lai Quang Duong
 * @author Ronald Brill
 */
public abstract class HtmlTableCell extends HtmlElement {

    /**
     * Creates an instance.
     *
     * @param qualifiedName the qualified name of the element type to instantiate
     * @param page the page that this element is contained within
     * @param attributes the initial attributes
     */
    protected HtmlTableCell(final String qualifiedName, final SgmlPage page,
            final Map<String, DomAttr> attributes) {
        super(qualifiedName, page, attributes);
    }

    /**
     * Returns the column span of this cell.
     *
     * @return the value of the {@code colspan} attribute, or {@code 1} if the
     *         attribute was not specified or is invalid
     */
    public int getColumnSpan() {
        return HtmlUtils.parseNonNegativeIntegerClamped(getAttributeDirect("colspan"), 1, 1_000, 1);
    }

    /**
     * Returns the row span of this cell.
     *
     * @return the value of the {@code rowspan} attribute, or {@code 1} if the
     *         attribute was not specified or is invalid
     */
    public int getRowSpan() {
        return HtmlUtils.parseNonNegativeIntegerClamped(getAttributeDirect("rowspan"), 0, 65_534, 1);
    }

    /**
     * Returns the table row containing this cell.
     * @return the table row containing this cell
     */
    public HtmlTableRow getEnclosingRow() {
        return (HtmlTableRow) getEnclosingElement("tr");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DisplayStyle getDefaultStyleDisplay() {
        return DisplayStyle.TABLE_CELL;
    }
}
