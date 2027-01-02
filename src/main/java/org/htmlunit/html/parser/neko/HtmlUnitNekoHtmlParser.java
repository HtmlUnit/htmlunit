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

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.htmlunit.Page;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.WebResponse;
import org.htmlunit.cyberneko.HTMLScanner;
import org.htmlunit.cyberneko.HTMLTagBalancer;
import org.htmlunit.cyberneko.xerces.xni.QName;
import org.htmlunit.cyberneko.xerces.xni.XNIException;
import org.htmlunit.cyberneko.xerces.xni.parser.XMLInputSource;
import org.htmlunit.html.DefaultElementFactory;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.ElementFactory;
import org.htmlunit.html.Html;
import org.htmlunit.html.HtmlBody;
import org.htmlunit.html.HtmlCaption;
import org.htmlunit.html.HtmlHead;
import org.htmlunit.html.HtmlHtml;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSelect;
import org.htmlunit.html.HtmlSvg;
import org.htmlunit.html.HtmlTableCell;
import org.htmlunit.html.HtmlTemplate;
import org.htmlunit.html.HtmlUnknownElement;
import org.htmlunit.html.UnknownElementFactory;
import org.htmlunit.html.XHtmlPage;
import org.htmlunit.html.parser.HTMLParser;
import org.htmlunit.html.parser.HTMLParserDOMBuilder;
import org.htmlunit.svg.SvgElement;
import org.htmlunit.svg.SvgElementFactory;
import org.htmlunit.util.StringUtils;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 * <p>SAX parser implementation that uses the NekoHTML {@link org.htmlunit.cyberneko.HTMLConfiguration}
 * to parse HTML into a HtmlUnit-specific DOM (HU-DOM) tree.</p>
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
 */
public final class HtmlUnitNekoHtmlParser implements HTMLParser {

    /**
     * The SVG factory.
     */
    public static final SvgElementFactory SVG_FACTORY = new SvgElementFactory();

    /**
     * The html elements with an influence on the content of a fragment: tables, forms, select, template,
     * and raw text.
     */
    private static final Set<String> CONTEXT_ELEMENTS = Set.of(
            "form", "select", "template", "frameset",
            "title", "textarea", "style", "script", "iframe", "noembed", "noframes", "noscript", "xmp", "plaintext");

    /** The parts of a table, only used if the context itself is one of them. */
    private static final Set<String> TABLE_CONTEXT_ELEMENTS = Set.of(
            "table", "tbody", "thead", "tfoot", "tr", "colgroup");

    private static final Map<String, ElementFactory> ELEMENT_FACTORIES = new ConcurrentHashMap<>();

    static {
        final DefaultElementFactory defaultElementFactory = new DefaultElementFactory();
        for (final String tagName : DefaultElementFactory.SUPPORTED_TAGS_) {
            ELEMENT_FACTORIES.put(tagName, defaultElementFactory);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void parseFragment(final WebClient webClient, final DomNode parent, final DomNode context,
            final String source, final boolean createdByJavascript)
        throws SAXException, IOException {
        final Page page = parent.getPage();
        if (!(page instanceof HtmlPage htmlPage)) {
            return;
        }
        final URL url = htmlPage.getUrl();

        final HtmlUnitNekoDOMBuilder domBuilder =
                new HtmlUnitNekoDOMBuilder(this, webClient, parent, context, url, source, createdByJavascript);
        domBuilder.setFeature("http://cyberneko.org/html/features/balance-tags/document-fragment", true);

        final boolean xhtml = page instanceof XHtmlPage;
        final boolean selfClosing = xhtml || webClient.getOptions().isHtmlFragmentSelfClosingTagsAllowed();
        domBuilder.setFeature(HTMLScanner.ALLOW_SELFCLOSING_TAGS, selfClosing);
        domBuilder.setFeature(HTMLScanner.ALLOW_SELFCLOSING_IFRAME, selfClosing);
        domBuilder.setFeature(HTMLScanner.ALLOW_SELFCLOSING_SCRIPT, xhtml);

        // a table does not close a p in quirks mode
        domBuilder.setFeature(HTMLTagBalancer.FRAGMENT_QUIRKS_MODE, htmlPage.isQuirksMode());

        domBuilder.setProperty(HTMLTagBalancer.FRAGMENT_CONTEXT_STACK, createContextStack(context));

        final XMLInputSource in = new XMLInputSource(null, url.toString(), null, new StringReader(source), null);

        htmlPage.registerParsingStart();
        htmlPage.registerSnippetParsingStart();
        try {
            domBuilder.parse(in);
        }
        finally {
            htmlPage.registerParsingEnd();
            htmlPage.registerSnippetParsingEnd();
        }
    }

    /**
     * Creates the open elements around the fragment. In the browsers the elements around the fragment are not open,
     * e.g. a {@code p} or {@code a} inside of the fragment never closes the one outside. Therefore, only the elements
     * with an influence on the content are part of this.
     *
     * @param context the context node of the fragment
     * @return the names, starting with {@code html}
     * @see <a href="https://html.spec.whatwg.org/multipage/parsing.html#parsing-html-fragments">
     *      HTML Living Standard - Parsing HTML fragments</a>
     */
    private static QName[] createContextStack(final DomNode context) {
        final LinkedList<QName> stack = new LinkedList<>();
        String section = HtmlBody.TAG_NAME;
        final boolean isTableContext = TABLE_CONTEXT_ELEMENTS.contains(context.getNodeName());

        DomNode node = context;
        while (node != null && node.getNodeType() != Node.DOCUMENT_NODE) {
            final String name = node.getNodeName();
            if (HtmlHead.TAG_NAME.equals(name)) {
                section = name;
            }
            else if (CONTEXT_ELEMENTS.contains(name)
                        // a select around the context does not matter
                        && (node == context || !(node instanceof HtmlSelect))
                    || isTableContext && TABLE_CONTEXT_ELEMENTS.contains(name)
                    || isSvg(node)
                    // MathML
                    || node instanceof HtmlUnknownElement) {
                stack.addFirst(createQName(name));
            }

            // the content is parsed like the content of the body, the table around does not matter
            if (node instanceof HtmlTableCell || node instanceof HtmlCaption || node instanceof HtmlTemplate) {
                break;
            }
            node = node.getParentNode();
        }

        // an svg element without the svg around
        if (isSvg(context) && stack.stream().noneMatch(name -> "svg".equals(name.getLocalpart()))) {
            stack.addFirst(createQName("svg"));
        }
        stack.addFirst(createQName(section));
        stack.addFirst(createQName(HtmlHtml.TAG_NAME));
        return stack.toArray(new QName[0]);
    }

    private static boolean isSvg(final DomNode node) {
        return node instanceof HtmlSvg || node instanceof SvgElement;
    }

    /**
     * Creates the name of an element of the fragment context; the parser needs the raw name also (e.g. if an
     * element of the context has to be closed and reopened).
     *
     * @param name the name of the element
     * @return the {@link QName}
     */
    private static QName createQName(final String name) {
        return new QName(null, name, name, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public HTMLParserDOMBuilder.ScriptCreatedParser startScriptCreatedParser(final WebClient webClient,
            final HtmlPage page) throws IOException {
        final URL url = page.getUrl();
        final HtmlUnitNekoDOMBuilder domBuilder =
                new HtmlUnitNekoDOMBuilder(this, webClient, page, page, url, null, false);
        return domBuilder.startScriptCreatedParser();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void parse(final WebClient webClient, final WebResponse webResponse, final HtmlPage page,
            final boolean xhtml, final boolean createdByJavascript) throws IOException {
        final URL url = webResponse.getWebRequest().getUrl();
        final HtmlUnitNekoDOMBuilder domBuilder =
                new HtmlUnitNekoDOMBuilder(this, webClient, page, page, url, null, createdByJavascript);

        final Charset charset = webResponse.getContentCharset();
        // The charset is certain so ignore any others found in the document
        domBuilder.setFeature(HTMLScanner.IGNORE_SPECIFIED_CHARSET, !webResponse.wasContentCharsetTentative());

        // xml content is different
        if (xhtml) {
            domBuilder.setFeature(HTMLScanner.ALLOW_SELFCLOSING_TAGS, true);
            domBuilder.setFeature(HTMLScanner.ALLOW_SELFCLOSING_IFRAME, true);
            domBuilder.setFeature(HTMLScanner.ALLOW_SELFCLOSING_SCRIPT, true);

            domBuilder.setFeature(HTMLScanner.SCRIPT_STRIP_CDATA_DELIMS, true);
            domBuilder.setFeature(HTMLScanner.STYLE_STRIP_CDATA_DELIMS, true);
            domBuilder.setFeature(HTMLScanner.CDATA_SECTIONS, true);
            domBuilder.setFeature(HTMLScanner.CDATA_EARLY_CLOSING, false);
        }

        try (InputStream content = webResponse.getContentAsStream()) {
            final String encoding = charset.name();
            final XMLInputSource in = new XMLInputSource(null, url.toString(), null, content, encoding);

            page.registerParsingStart();
            try {
                domBuilder.parse(in);
            }
            catch (final XNIException e) {
                // extract enclosed exception
                final Throwable origin = extractNestedException(e);
                throw new RuntimeException("Failed parsing content from " + url, origin);
            }
        }
        finally {
            page.registerParsingEnd();
        }
    }

    /**
     * Extract nested exception within an XNIException.
     *
     * @param e the original XNIException
     * @return the cause exception
     */
    static Throwable extractNestedException(final Throwable e) {
        Throwable originalException;
        Throwable cause = e;
        do {
            originalException = cause;

            if (cause instanceof XNIException) {
                cause = cause.getCause();
            }
            else {
                cause = null;
            }
        }
        while (cause != null);

        return originalException;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ElementFactory getSvgFactory() {
        return SVG_FACTORY;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ElementFactory getFactory(final String tagName) {
        final ElementFactory result = ELEMENT_FACTORIES.get(tagName);

        if (result != null) {
            return result;
        }
        return UnknownElementFactory.INSTANCE;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Returns the pre-registered element factory corresponding to the specified tag, or an UnknownElementFactory.
     * @param page the page
     * @param namespaceURI the namespace URI
     * @param qualifiedName the qualified name
     * @param insideSvg is the node inside an SVG node or not
     * @param svgSupport true if called from javascript createElementNS
     * @return the pre-registered element factory corresponding to the specified tag, or an UnknownElementFactory
     */
    @Override
    public ElementFactory getElementFactory(final SgmlPage page, final String namespaceURI,
            final String qualifiedName, final boolean insideSvg, final boolean svgSupport) {
        if (insideSvg) {
            return SVG_FACTORY;
        }

        if (namespaceURI == null || namespaceURI.isEmpty()
            || Html.XHTML_NAMESPACE.equals(namespaceURI)
            || Html.SVG_NAMESPACE.equals(namespaceURI)
            || !qualifiedName.contains(":")) {

            String tagName = qualifiedName;
            final int index = tagName.indexOf(':');
            if (index == -1) {
                tagName = StringUtils.toRootLowerCase(tagName);
            }
            else {
                tagName = tagName.substring(index + 1);
            }
            final ElementFactory factory;
            if (svgSupport && !"svg".equals(tagName) && Html.SVG_NAMESPACE.equals(namespaceURI)) {
                factory = SVG_FACTORY;
            }
            else {
                factory = ELEMENT_FACTORIES.get(tagName);
            }

            if (factory != null) {
                return factory;
            }
        }
        return UnknownElementFactory.INSTANCE;
    }
}
