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
package org.htmlunit.html.parser.neko;

import static org.htmlunit.BrowserVersionFeatures.HTML_PROCESSING_INSTRUCTION;
import static org.htmlunit.BrowserVersionFeatures.JS_SCRIPT_IN_TEMPLATE_EXECUTED_ON_ATTACH;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import org.htmlunit.WebClient;
import org.htmlunit.cyberneko.HTMLConfiguration;
import org.htmlunit.cyberneko.HTMLElements;
import org.htmlunit.cyberneko.HTMLScanner;
import org.htmlunit.cyberneko.HTMLTagBalancer;
import org.htmlunit.cyberneko.HTMLTagBalancingListener;
import org.htmlunit.cyberneko.xerces.parsers.AbstractXMLDocumentParser;
import org.htmlunit.cyberneko.xerces.xni.Augmentations;
import org.htmlunit.cyberneko.xerces.xni.NamespaceContext;
import org.htmlunit.cyberneko.xerces.xni.QName;
import org.htmlunit.cyberneko.xerces.xni.XMLAttributes;
import org.htmlunit.cyberneko.xerces.xni.XMLLocator;
import org.htmlunit.cyberneko.xerces.xni.XMLString;
import org.htmlunit.cyberneko.xerces.xni.XNIException;
import org.htmlunit.cyberneko.xerces.xni.parser.XMLInputSource;
import org.htmlunit.html.DomCDataSection;
import org.htmlunit.html.DomComment;
import org.htmlunit.html.DomDocumentType;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomProcessingInstruction;
import org.htmlunit.html.DomText;
import org.htmlunit.html.ElementFactory;
import org.htmlunit.html.Html;
import org.htmlunit.html.HtmlBody;
import org.htmlunit.html.HtmlCaption;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlHiddenInput;
import org.htmlunit.html.HtmlOption;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlScript;
import org.htmlunit.html.HtmlStyle;
import org.htmlunit.html.HtmlSvg;
import org.htmlunit.html.HtmlTable;
import org.htmlunit.html.HtmlTableCell;
import org.htmlunit.html.HtmlTableColumn;
import org.htmlunit.html.HtmlTableColumnGroup;
import org.htmlunit.html.HtmlTableRow;
import org.htmlunit.html.HtmlTemplate;
import org.htmlunit.html.ScriptElement;
import org.htmlunit.html.SubmittableElement;
import org.htmlunit.html.TableRowGroup;
import org.htmlunit.html.UnknownElementFactory;
import org.htmlunit.html.XHtmlPage;
import org.htmlunit.html.parser.HTMLParser;
import org.htmlunit.html.parser.HTMLParserDOMBuilder;
import org.htmlunit.html.parser.HTMLParserListener;
import org.htmlunit.javascript.host.html.HTMLBodyElement;
import org.htmlunit.svg.SvgDesc;
import org.htmlunit.svg.SvgElement;
import org.htmlunit.svg.SvgElementFactory;
import org.htmlunit.svg.SvgForeignObject;
import org.htmlunit.svg.SvgTitle;
import org.htmlunit.util.StringUtils;
import org.w3c.dom.Node;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * The parser and DOM builder. This class consumes the events of the neko parser to build the page DOM.
 * The parser (the tag balancer) is responsible for the structure, this class only has to move the nodes not allowed
 * inside of a table.
 *
 * @author Christian Sell
 * @author David K. Taylor
 * @author Chris Erskine
 * @author Ahmed Ashour
 * @author Marc Guillemot
 * @author Ethan Glasser-Camp
 * @author Sudhan Moghe
 * @author Ronald Brill
 * @author Frank Danek
 * @author Carsten Steul
 * @author Ronny Shapiro
 * @author Atsushi Nakagawa
 */
final class HtmlUnitNekoDOMBuilder extends AbstractXMLDocumentParser
        implements HTMLTagBalancingListener, HTMLParserDOMBuilder {

    // shared for performance and memory efficiency; the cache on top of this is not thread safe,
    // every parser needs its own one
    private static final HTMLElements HTMLELEMENTS = new HTMLElements();

    private final HTMLParser htmlParser_;
    private final HtmlPage page_;

    private XMLLocator locator_;
    private final Deque<DomNode> stack_ = new ArrayDeque<>();

    /** Did the snippet tried to overwrite the start node. */
    private boolean snippetStartNodeOverwritten_;
    private final int initialSize_;
    private final DomNode startNode_;
    /** The context if this is a fragment, otherwise the same as the start node. */
    private final DomNode context_;
    private DomNode currentNode_;
    private final boolean createdByJavascript_;
    private final XMLString characters_ = new XMLString();
    private HtmlElement body_;
    private HtmlForm consumingForm_;
    /** The forms with an end tag that was found while some of the children were still open. */
    private final Set<HtmlForm> endedForms_ = new HashSet<>();
    /** A depth counter, not a flag: template elements can be nested. */
    private int templateDepth_;

    /**
     * Starts a script-created parser (document.open()) for the (empty) page.
     * @return the parser
     * @throws IOException in case of error
     */
    ScriptCreatedParser startScriptCreatedParser() throws IOException {
        final HTMLParserDOMBuilder oldBuilder = page_.getDOMBuilder();
        page_.setDOMBuilder(this);
        reset();
        final HTMLConfiguration configuration = (HTMLConfiguration) parserConfiguration_;
        final HTMLScanner.IncrementalEvaluation evaluation =
                configuration.startScriptCreatedParser(page_.getUrl().toString());

        return new ScriptCreatedParser() {
            @Override
            public void write(final String html) {
                page_.registerParsingStart();
                page_.registerInlineSnippetParsingStart();
                try {
                    evaluation.evaluate(html);
                }
                finally {
                    page_.registerParsingEnd();
                    page_.registerInlineSnippetParsingEnd();
                }
            }

            @Override
            public void close() throws IOException {
                page_.registerParsingStart();
                try {
                    configuration.closeScriptCreatedParser(evaluation);
                }
                finally {
                    page_.registerParsingEnd();
                    page_.setDOMBuilder(oldBuilder);
                }
            }
        };
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Insertion startInsertion() {
        final String url = page_.getWebResponse().getWebRequest().getUrl().toString();
        final HTMLScanner.IncrementalEvaluation evaluation =
                ((HTMLConfiguration) parserConfiguration_).startIncrementalEvaluation(url);

        return new Insertion() {
            @Override
            public void write(final String html) {
                page_.registerParsingStart();
                page_.registerInlineSnippetParsingStart();
                try {
                    evaluation.evaluate(html);
                }
                finally {
                    page_.registerParsingEnd();
                    page_.registerInlineSnippetParsingEnd();
                }
            }

            @Override
            public void finish() {
                evaluation.finish();
            }
        };
    }

    /**
     * Creates a new builder for parsing the specified response contents.
     * @param htmlParser the parser
     * @param webClient the client
     * @param node the location at which to insert the new content
     * @param context the node that defines how the content is parsed
     * @param url the page's URL
     * @param htmlContent the content for the error messages, may be null
     * @param createdByJavascript if true the (script) tag was created by javascript
     */
    HtmlUnitNekoDOMBuilder(final HTMLParser htmlParser, final WebClient webClient,
            final DomNode node, final DomNode context, final URL url, final String htmlContent,
            final boolean createdByJavascript) {
        super(new HTMLConfiguration(new HTMLElements.HTMLElementsWithCache(HTMLELEMENTS)));

        htmlParser_ = htmlParser;
        page_ = (HtmlPage) node.getPage();

        startNode_ = node;
        context_ = context;
        currentNode_ = node;
        for (final Node ancestor : currentNode_.getAncestors()) {
            stack_.push((DomNode) ancestor);
        }
        createdByJavascript_ = createdByJavascript;

        final HTMLParserListener listener = webClient.getHTMLParserListener();
        final boolean reportErrors = listener != null;
        if (reportErrors) {
            parserConfiguration_.setErrorHandler(new HtmlUnitNekoHTMLErrorHandler(listener, url, htmlContent));
        }

        setFeature(HTMLScanner.AUGMENTATIONS, true);
        setFeature(HTMLScanner.REPORT_ERRORS, reportErrors);
        setFeature(HTMLScanner.PARSE_NOSCRIPT_CONTENT, !webClient.isJavaScriptEnabled());
        // in xhtml only the xmlns attributes matter
        setFeature(HTMLTagBalancer.FOREIGN_NAMESPACES, !(page_ instanceof XHtmlPage));

        final int bufferSize = webClient.getOptions().getNekoReaderBufferSize();
        if (bufferSize > 0) {
            setProperty(HTMLScanner.READER_BUFFER_SIZE, bufferSize);
        }

        initialSize_ = stack_.size();
    }

    /**
     * Sets a feature of the parser.
     *
     * @param featureId the id of the feature
     * @param state the state
     */
    void setFeature(final String featureId, final boolean state) {
        parserConfiguration_.setFeature(featureId, state);
    }

    /**
     * Sets a property of the parser.
     *
     * @param propertyId the id of the property
     * @param value the value
     */
    void setProperty(final String propertyId, final Object value) {
        parserConfiguration_.setProperty(propertyId, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void startDocument(final XMLLocator locator, final String encoding,
            final NamespaceContext namespaceContext, final Augmentations augs) {
        locator_ = locator;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void startElement(final QName element, final XMLAttributes atts, final Augmentations augs) {
        if (snippetStartNodeOverwritten_) {
            snippetStartNodeOverwritten_ = false;
            return;
        }
        handleCharacters();

        final String qName = element.getRawname();
        final String tagLower = StringUtils.toRootLowerCase(element.getLocalpart());
        if (page_.isParsingHtmlSnippet()
                && ("html".equals(tagLower) || "head".equals(tagLower) || "body".equals(tagLower))) {
            // we have to push the current node on the stack to make sure
            // the endElement call is able to remove a node from the stack
            stack_.push(currentNode_);
            return;
        }

        String namespace = element.getUri();
        // Add the new node.
        if (!(page_ instanceof XHtmlPage) && Html.XHTML_NAMESPACE.equals(namespace)) {
            namespace = null;
        }

        // in html the parser reports the namespace of the svg content
        final boolean insideSvg = page_ instanceof XHtmlPage
                ? isSvgContent(currentNode_ == startNode_ ? context_ : currentNode_)
                : Html.SVG_NAMESPACE.equals(namespace) && !"svg".equals(tagLower);
        ElementFactory factory =
                htmlParser_.getElementFactory(page_, namespace, qName, insideSvg, false);

        // in xhtml (xml) the namespace decides; an svg element without the svg namespace
        // (e.g. inheriting the xhtml namespace) is an unknown html element
        if (page_ instanceof XHtmlPage
                && !insideSvg
                && "svg".equals(tagLower)
                && !Html.SVG_NAMESPACE.equals(namespace)
                && !Html.SVG_NAMESPACE.equals(atts.getValue("xmlns"))) {
            factory = UnknownElementFactory.INSTANCE;
        }

        String elementName = qName;
        if (factory == HtmlUnitNekoHtmlParser.SVG_FACTORY) {
            namespace = Html.SVG_NAMESPACE;

            // the html parser lowercases the name and restores the case of some svg names
            // (e.g. 'foreignObject'); xml (xhtml) is case sensitive
            if (!(page_ instanceof XHtmlPage)) {
                elementName = SvgElementFactory.adjustTagNameForHtmlParser(qName);
            }
        }

        final DomElement newElement = factory.createElementNS(page_, namespace, elementName, atts);
        newElement.setStartLocation(locator_.getLineNumber(), locator_.getColumnNumber());

        addNode(newElement);

        if (newElement instanceof HtmlTemplate) {
            templateDepth_++;
        }

        // Forms own elements simply by enclosing source-wise rather than DOM parent-child relationship
        // Forms without a </form> will keep consuming forever
        else if (newElement instanceof HtmlForm form) {
            consumingForm_ = form;
        }
        else if (consumingForm_ != null) {
            // If the current form enclosed a suitable element
            if (newElement instanceof SubmittableElement) {
                // Let these be owned by the form
                if (((HtmlElement) newElement).getEnclosingForm() != consumingForm_) {
                    ((HtmlElement) newElement).setOwningForm(consumingForm_);
                }
            }
        }

        if (newElement instanceof HtmlBody body) {
            body_ = body;
        }
        else if (createdByJavascript_
                && newElement instanceof ScriptElement script
                && (templateDepth_ == 0
                        || !page_.getWebClient().getBrowserVersion()
                                .hasFeature(JS_SCRIPT_IN_TEMPLATE_EXECUTED_ON_ATTACH))) {
            script.markAsCreatedByDomParser();
        }

        // scripts created by parsing a fragment (innerHTML, outerHTML, insertAdjacentHTML()...) never run, also not
        // if they are moved or cloned later; createContextualFragment() resets this
        if (newElement instanceof ScriptElement script && page_.isParsingHtmlSnippet()) {
            script.setExecuted(true);
        }

        // scripts created while parsing the document (or by document.write()) are parser-inserted;
        // scripts from innerHTML, insertAdjacentHTML(), createContextualFragment()... are not
        if (!createdByJavascript_
                && !page_.isParsingHtmlSnippet()
                && newElement instanceof ScriptElement script) {
            script.markAsParserInserted();
        }

        currentNode_ = newElement;
        stack_.push(currentNode_);
    }

    /**
     * Returns whether the children of the node are svg elements (only for xhtml).
     */
    private static boolean isSvgContent(final DomNode node) {
        return node instanceof HtmlSvg
                || node instanceof SvgElement
                    && !(node instanceof SvgForeignObject || node instanceof SvgDesc || node instanceof SvgTitle);
    }

    /**
     * Adds the new node to the current node; malformed html may require a different parent.
     *
     * @param node the new element or text
     */
    private void addNode(final DomNode node) {
        final DomNode parent = getParentForNewNode();
        if (isTableStructure(parent) && !isAllowedInTable(parent, node)) {
            insertMisplacedNode(node);
        }
        else {
            appendChild(parent, node);
        }
    }

    /**
     * Returns the parent of the next node; this is the current node, but nothing is added to a form after its end tag.
     */
    private DomNode getParentForNewNode() {
        if (currentNode_ instanceof HtmlForm form && endedForms_.contains(form) && form.getParentNode() != null) {
            return form.getParentNode();
        }
        return currentNode_;
    }

    private static boolean isTableStructure(final DomNode node) {
        return node instanceof HtmlTable
                || node instanceof HtmlTableRow
                || node instanceof TableRowGroup
                || node instanceof HtmlTableColumnGroup;
    }

    /**
     * Returns whether the node is a valid child of the table structure; the parser already takes care of
     * the right parent for the parts of the table.
     */
    private static boolean isAllowedInTable(final DomNode parent, final DomNode node) {
        if (node instanceof DomText text) {
            return StringUtils.isBlank(text.getData());
        }
        if (parent instanceof HtmlTableColumnGroup) {
            return node instanceof HtmlTableColumn || node instanceof HtmlTemplate;
        }
        return isTableStructure(node)
                || node instanceof HtmlTableCell
                || node instanceof HtmlCaption
                || node instanceof HtmlTemplate
                || node instanceof HtmlForm
                || node instanceof HtmlHiddenInput
                || node instanceof HtmlScript
                || node instanceof HtmlStyle;
    }

    /**
     * Inserts a node that is not allowed inside of a table. The node is inserted before the table. If a fragment is
     * parsed and the table is not part of the fragment, it is added at the end of the fragment and never outside
     * of the element the fragment is inserted into.
     *
     * @param node the node to insert
     * @see <a href="https://html.spec.whatwg.org/#foster-parent">HTML Standard - foster parent</a>
     */
    private void insertMisplacedNode(final DomNode node) {
        int created = stack_.size() - initialSize_;
        for (final DomNode ancestor : stack_) {
            if (created <= 0) {
                break;
            }
            if (ancestor instanceof HtmlTemplate) {
                appendChild(ancestor, node);
                return;
            }
            if (ancestor instanceof HtmlTable) {
                if (node instanceof DomText text && ancestor.getPreviousSibling() instanceof DomText previous) {
                    previous.setTextContent(previous.getData() + text.getData());
                }
                else {
                    ancestor.insertBefore(node);
                }
                return;
            }
            created--;
        }
        appendChild(startNode_, node);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void endElement(final QName element, final Augmentations augs) {
        final String tagLower = StringUtils.toRootLowerCase(element.getLocalpart());

        handleCharacters();

        if (page_.isParsingHtmlSnippet() && stack_.size() == initialSize_) {
            // e.g. a <tr> inside of a <tr>, the new one has to be ignored
            snippetStartNodeOverwritten_ = true;
            return;
        }

        // this only avoids a problem when the stack is empty here
        // but for this case we made the problem before - the balancing
        // is broken already
        if (stack_.isEmpty()) {
            return;
        }

        final DomNode previousNode = stack_.pop(); //remove currentElement from stack
        if (previousNode instanceof HtmlTemplate) {
            templateDepth_--;
        }
        previousNode.setEndLocation(locator_.getLineNumber(), locator_.getColumnNumber());

        if (previousNode instanceof HtmlOption option) {
            option.onParsed();
        }

        if ("form".equals(tagLower) && !augs.isSynthesized()) {
            // We get here if the </form> was on the same DOM tree depth as the <form> that started it,
            // otherwise HTMLTagBalancer gives us the end through ignoredEndElement()
            consumingForm_ = null;
        }

        if (!stack_.isEmpty()) {
            currentNode_ = stack_.peek();
        }

        final boolean postponed = page_.isParsingInlineHtmlSnippet();
        previousNode.onAllChildrenAddedToPage(postponed);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void characters(final XMLString text, final Augmentations augs) {
        characters_.append(text);
    }

    /**
     * Picks up the character data accumulated so far and add it to the current element as a text node.
     */
    private void handleCharacters() {
        // make the code easier to read because we remove a nesting level
        if (characters_.length() == 0) {
            return;
        }

        // Use the normal behavior: append a text node for the accumulated text.
        final String textValue = characters_.toString();
        characters_.clear();

        addNode(new DomText(page_, textValue));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void endDocument(final Augmentations augs) {
        handleCharacters();
        if (locator_ != null) {
            page_.setEndLocation(locator_.getLineNumber(), locator_.getColumnNumber());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void comment(final XMLString text, final Augmentations augs) {
        handleCharacters();
        appendChild(getParentForNewNode(), new DomComment(page_, text.toString()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void processingInstruction(final String target, final XMLString data, final Augmentations augs) {
        handleCharacters();

        final DomNode node;
        if (page_ instanceof XHtmlPage
                || page_.getWebClient().getBrowserVersion().hasFeature(HTML_PROCESSING_INSTRUCTION)) {
            node = new DomProcessingInstruction(page_, target, data.toString());
        }
        else {
            // this is a comment; the parser does not report if there was a question mark at the end
            node = new DomComment(page_, '?' + target + (data.length() == 0 ? "" : " " + data) + '?');
        }
        appendChild(getParentForNewNode(), node);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void startCDATA(final Augmentations augs) {
        handleCharacters();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void endCDATA(final Augmentations augs) {
        final String data = characters_.toString();
        characters_.clear();
        appendChild(getParentForNewNode(), new DomCDataSection(page_, data));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void doctypeDecl(final String rootElement, final String publicId, final String systemId,
            final Augmentations augs) {
        final DomDocumentType type = new DomDocumentType(page_, rootElement, publicId, systemId);
        page_.setDocumentType(type);
        page_.appendChild(type);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void ignoredEndElement(final QName element, final Augmentations augs) {
        // the end tag of the current form, but there are open elements inside of the form or the form element
        // is already closed (a form inside of a table)
        if (consumingForm_ != null && "form".equals(element.getLocalpart())) {
            consumingForm_ = null;

            // the end tag has no effect if there is a table in between
            for (final DomNode node : stack_) {
                if (node instanceof HtmlTable) {
                    break;
                }
                if (node instanceof HtmlForm form) {
                    endedForms_.add(form);
                    break;
                }
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void ignoredStartElement(final QName elem, final XMLAttributes attrs, final Augmentations augs) {
        // when multiple html/body elements are encountered, the attributes of the discarded
        // elements are used when not previously defined
        if (attrs != null && body_ != null) {
            final String lp = elem.getLocalpart();
            if (lp != null && lp.length() == 4) {
                if ("body".equalsIgnoreCase(lp)) {
                    copyAttributes(body_, attrs);
                }
                else if ("html".equalsIgnoreCase(lp)) {
                    final DomNode parent = body_.getParentNode();
                    if (parent instanceof DomElement element) {
                        copyAttributes(element, attrs);
                    }
                }
            }
        }
    }

    private static void copyAttributes(final DomElement to, final XMLAttributes attrs) {
        final int length = attrs.getLength();

        for (int i = 0; i < length; i++) {
            final String attrName = StringUtils.toRootLowerCase(attrs.getLocalName(i));
            if (to.getAttributes().getNamedItem(attrName) == null) {
                to.setAttribute(attrName, attrs.getValue(i));
                if (attrName.startsWith("on") && to.getPage().getWebClient().isJavaScriptEngineEnabled()
                        && to.getScriptableObject() instanceof HTMLBodyElement) {
                    final HTMLBodyElement jsBody = to.getScriptableObject();
                    jsBody.createEventHandlerFromAttribute(attrName, attrs.getValue(i));
                }
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void parse(final XMLInputSource inputSource) throws XNIException, IOException {
        final HTMLParserDOMBuilder oldBuilder = page_.getDOMBuilder();
        page_.setDOMBuilder(this);
        try {
            super.parse(inputSource);
        }
        finally {
            page_.setDOMBuilder(oldBuilder);
        }
    }

    private static void appendChild(final DomNode parent, final DomNode child) {
        if (parent instanceof HtmlTemplate template) {
            template.getContent().appendChild(child);
            return;
        }

        parent.appendChild(child);
    }
}
