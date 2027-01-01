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
package org.htmlunit.html.parser;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for the structure created from malformed html.
 *
 * @author Ronald Brill
 */
public class HTMLParser7Test extends WebDriverTestCase {

    private void testBody(final String content) throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head></head><body><div id='d'>" + content + "</div><script>\n"
                + LOG_TITLE_FUNCTION
                + "log(document.getElementById('d').innerHTML);\n"
                + "</script></body></html>";
        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("x<table><tbody><tr><td>1</td></tr></tbody></table>")
    public void tableText() throws Exception {
        testBody("<table><tr><td>1</td></tr>x</table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("xy<table><tbody><tr><td>1</td></tr></tbody><tfoot></tfoot></table>")
    public void tableSectionText() throws Exception {
        testBody("<table><tbody>x<tr><td>1</td></tr></tbody><tfoot>y</tfoot></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("xy<table><tbody><tr><td>1</td></tr></tbody></table>")
    public void tableRowText() throws Exception {
        testBody("<table><tr>x<td>1</td>y</tr></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("x<table><colgroup><col></colgroup></table>")
    public void tableColumnGroupText() throws Exception {
        testBody("<table><colgroup><col>x</colgroup></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<i>x</i><table><colgroup><col></colgroup></table>")
    public void tableColumnGroupElement() throws Exception {
        testBody("<table><colgroup><col><i>x</i></colgroup></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<b>1</b>x<i>2</i><table><tbody><tr></tr></tbody></table>")
    public void tableElementText() throws Exception {
        testBody("<table><b>1</b>x<tr><i>2</i></table>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<table><tbody><tr><script></script><style></style><template></template><input type=\"hidden\"></tr></tbody></table>")
    public void tableAllowed() throws Exception {
        testBody("<table><tr><script></script><style></style><template></template><input type=\"hidden\"></tr></table>");
    }

    /**
     * There is no table, the text is added to the template.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<template><tbody><tr></tr></tbody>x</template>")
    public void templateTableSection() throws Exception {
        testBody("<template><tbody>x<tr></tr></tbody></template>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<table><template><tr></tr>x</template></table>")
    public void templateInsideTable() throws Exception {
        testBody("<table><template><tr>x</tr></template></table>");
    }

    /**
     * Nothing is added to the form after the end tag.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<form><div>12</div></form>3<p>4</p>")
    public void formEndInsideElement() throws Exception {
        testBody("<form><div>1</form>2</div>3<p>4</p>");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<form><div></div></form><!--c-->")
    public void formEndInsideElementComment() throws Exception {
        testBody("<form><div></form></div><!--c-->");
    }

    /**
     * The table hides the form, the end tag has no effect for the structure.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("<form><table><tbody><tr><td>1</td></tr></tbody></table>2</form>")
    public void formEndInsideTable() throws Exception {
        testBody("<form><table><tr><td></form>1</td></tr></table>2");
    }
}
