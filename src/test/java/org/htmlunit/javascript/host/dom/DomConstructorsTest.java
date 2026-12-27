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

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for the constructors of the DOM classes; most of them can't be called by a script.
 *
 * @author Ronald Brill
 */
public class DomConstructorsTest extends WebDriverTestCase {

    /**
     * The constructor of Attr.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void attr() throws Exception {
        test("  try {\n"
                + "    log(new Attr());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of CDATASection.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void cdataSection() throws Exception {
        test("  try {\n"
                + "    log(new CDATASection());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of CharacterData.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void characterData() throws Exception {
        test("  try {\n"
                + "    log(new CharacterData());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of DOMImplementation.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void domImplementation() throws Exception {
        test("  try {\n"
                + "    log(new DOMImplementation());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of DOMStringMap.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void domStringMap() throws Exception {
        test("  try {\n"
                + "    log(new DOMStringMap());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of DOMTokenList.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void domTokenList() throws Exception {
        test("  try {\n"
                + "    log(new DOMTokenList());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of DocumentType.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void documentType() throws Exception {
        test("  try {\n"
                + "    log(new DocumentType());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of Element.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void element() throws Exception {
        test("  try {\n"
                + "    log(new Element());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of HTMLElement.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void htmlElement() throws Exception {
        test("  try {\n"
                + "    log(new HTMLElement());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of HTMLDivElement.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void htmlDivElement() throws Exception {
        test("  try {\n"
                + "    log(new HTMLDivElement());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of IdleDeadline.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void idleDeadline() throws Exception {
        test("  try {\n"
                + "    log(new IdleDeadline());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of MutationObserver.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void mutationObserver() throws Exception {
        test("  try {\n"
                + "    log(new MutationObserver());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of MutationRecord.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void mutationRecord() throws Exception {
        test("  try {\n"
                + "    log(new MutationRecord());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of Node.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void node() throws Exception {
        test("  try {\n"
                + "    log(new Node());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of NodeIterator.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void nodeIterator() throws Exception {
        test("  try {\n"
                + "    log(new NodeIterator());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of NodeList.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void nodeList() throws Exception {
        test("  try {\n"
                + "    log(new NodeList());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of ProcessingInstruction.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void processingInstruction() throws Exception {
        test("  try {\n"
                + "    log(new ProcessingInstruction());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of RadioNodeList.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void radioNodeList() throws Exception {
        test("  try {\n"
                + "    log(new RadioNodeList());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of Selection.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void selection() throws Exception {
        test("  try {\n"
                + "    log(new Selection());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of ShadowRoot.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void shadowRoot() throws Exception {
        test("  try {\n"
                + "    log(new ShadowRoot());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of TreeWalker.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void treeWalker() throws Exception {
        test("  try {\n"
                + "    log(new TreeWalker());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of XPathExpression.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void xpathExpression() throws Exception {
        test("  try {\n"
                + "    log(new XPathExpression());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of XPathResult.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void xpathResult() throws Exception {
        test("  try {\n"
                + "    log(new XPathResult());\n"
                + "  } catch(e) { logEx(e); }\n");
    }

    /**
     * The constructor of Text.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Text]")
    public void text() throws Exception {
        test("  log(Object.prototype.toString.call(new Text()));\n");
    }

    /**
     * The constructor of Comment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object Comment]")
    public void comment() throws Exception {
        test("  log(Object.prototype.toString.call(new Comment()));\n");
    }

    /**
     * The constructor of DocumentFragment.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DocumentFragment]")
    public void documentFragment() throws Exception {
        test("  log(Object.prototype.toString.call(new DocumentFragment()));\n");
    }

    /**
     * The constructor of Audio.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLAudioElement]")
    public void audio() throws Exception {
        test("  log(new Audio());\n");
    }

    /**
     * The constructor of Image.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLImageElement]")
    public void image() throws Exception {
        test("  log(Object.prototype.toString.call(new Image()));\n");
    }

    /**
     * The constructor of Option.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object HTMLOptionElement]")
    public void option() throws Exception {
        test("  log(Object.prototype.toString.call(new Option()));\n");
    }

    /**
     * The constructor of EventTarget.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object EventTarget]")
    public void eventTarget() throws Exception {
        test("  log(Object.prototype.toString.call(new EventTarget()));\n");
    }

    /**
     * The constructor of DOMParser.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object DOMParser]")
    public void domParser() throws Exception {
        test("  log(Object.prototype.toString.call(new DOMParser()));\n");
    }

    /**
     * The constructor of XPathEvaluator.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("[object XPathEvaluator]")
    public void xpathEvaluator() throws Exception {
        test("  log(Object.prototype.toString.call(new XPathEvaluator()));\n");
    }

    /**
     * The url is optional, the element is not part of the page.
     *
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"AUDIO", "test.mp3", "auto", "null", "true"})
    public void audioWithUrl() throws Exception {
        test("  var audio = new Audio('test.mp3');\n"
                + "  log(audio.tagName);\n"
                + "  log(audio.getAttribute('src'));\n"
                + "  log(audio.preload);\n"
                + "  log(audio.parentNode);\n"
                + "  log(audio instanceof HTMLAudioElement);\n");
    }

    /**
     * Executes the script and verifies the log.
     *
     * @param script the script to execute
     * @throws Exception if the test fails
     */
    private void test(final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + script
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
