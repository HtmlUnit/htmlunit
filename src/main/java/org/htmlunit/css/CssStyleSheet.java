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
package org.htmlunit.css;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.htmlunit.BrowserVersionFeatures.HTMLLINK_CHECK_TYPE_FOR_STYLESHEET;
import static org.htmlunit.html.DomElement.isAttributeDefined;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Serializable;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.htmlunit.BrowserVersion;
import org.htmlunit.Cache;
import org.htmlunit.DocumentOrigin;
import org.htmlunit.FailingHttpStatusCodeException;
import org.htmlunit.Page;
import org.htmlunit.SgmlPage;
import org.htmlunit.WebClient;
import org.htmlunit.WebClient.PooledCSS3Parser;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.htmlunit.WebWindow;
import org.htmlunit.cssparser.dom.AbstractCSSRuleImpl;
import org.htmlunit.cssparser.dom.CSSImportRuleImpl;
import org.htmlunit.cssparser.dom.CSSMediaRuleImpl;
import org.htmlunit.cssparser.dom.CSSRuleListImpl;
import org.htmlunit.cssparser.dom.CSSStyleDeclarationImpl;
import org.htmlunit.cssparser.dom.CSSStyleRuleImpl;
import org.htmlunit.cssparser.dom.CSSStyleSheetImpl;
import org.htmlunit.cssparser.dom.CSSValueImpl;
import org.htmlunit.cssparser.dom.CSSValueImpl.CSSPrimitiveValueType;
import org.htmlunit.cssparser.dom.MediaListImpl;
import org.htmlunit.cssparser.dom.Property;
import org.htmlunit.cssparser.parser.CSSErrorHandler;
import org.htmlunit.cssparser.parser.CSSException;
import org.htmlunit.cssparser.parser.CSSOMParser;
import org.htmlunit.cssparser.parser.InputSource;
import org.htmlunit.cssparser.parser.LexicalUnit;
import org.htmlunit.cssparser.parser.condition.AttributeCondition;
import org.htmlunit.cssparser.parser.condition.Condition;
import org.htmlunit.cssparser.parser.condition.Condition.ConditionType;
import org.htmlunit.cssparser.parser.condition.HasPseudoClassCondition;
import org.htmlunit.cssparser.parser.condition.IsPseudoClassCondition;
import org.htmlunit.cssparser.parser.condition.NotPseudoClassCondition;
import org.htmlunit.cssparser.parser.condition.NthPseudoClassCondition;
import org.htmlunit.cssparser.parser.condition.NthPseudoClassCondition.NthType;
import org.htmlunit.cssparser.parser.condition.WherePseudoClassCondition;
import org.htmlunit.cssparser.parser.media.MediaQuery;
import org.htmlunit.cssparser.parser.media.RangeMediaFeature;
import org.htmlunit.cssparser.parser.selector.ChildSelector;
import org.htmlunit.cssparser.parser.selector.DescendantSelector;
import org.htmlunit.cssparser.parser.selector.DirectAdjacentSelector;
import org.htmlunit.cssparser.parser.selector.ElementSelector;
import org.htmlunit.cssparser.parser.selector.GeneralAdjacentSelector;
import org.htmlunit.cssparser.parser.selector.PseudoElementSelector;
import org.htmlunit.cssparser.parser.selector.RelativeSelector;
import org.htmlunit.cssparser.parser.selector.Selector;
import org.htmlunit.cssparser.parser.selector.Selector.SelectorType;
import org.htmlunit.cssparser.parser.selector.SelectorList;
import org.htmlunit.cssparser.parser.selector.SimpleSelector;
import org.htmlunit.html.DisabledElement;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomText;
import org.htmlunit.html.HtmlCheckBoxInput;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlLink;
import org.htmlunit.html.HtmlOption;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlProgress;
import org.htmlunit.html.HtmlRadioButtonInput;
import org.htmlunit.html.HtmlStyle;
import org.htmlunit.html.HtmlTextArea;
import org.htmlunit.html.ValidatableHtmlElement;
import org.htmlunit.html.csp.ContentSecurityPolicy;
import org.htmlunit.javascript.host.css.MediaList;
import org.htmlunit.javascript.host.fetch.CorsLoader;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.StringUtils;
import org.htmlunit.util.UrlUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A css StyleSheet.
 *
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Guy Burton
 * @author Frank Danek
 * @author Carsten Steul
 * @author Sven Strickroth
 * @author Ashutosh Panda
 */
public class CssStyleSheet implements Serializable {

    /** "none". */
    public static final String NONE = "none";
    /** "auto". */
    public static final String AUTO = "auto";
    /** "static". */
    public static final String STATIC = "static";
    /** "inherit". */
    public static final String INHERIT = "inherit";
    /** "initial". */
    public static final String INITIAL = "initial";
    /** "unset". */
    public static final String UNSET = "unset";
    /** "revert". */
    public static final String REVERT = "revert";
    /** "revert-layer". */
    public static final String REVERT_LAYER = "revert-layer";
    /** "relative". */
    public static final String RELATIVE = "relative";
    /** "fixed". */
    public static final String FIXED = "fixed";
    /** "absolute". */
    public static final String ABSOLUTE = "absolute";
    /** "repeat". */
    public static final String REPEAT = "repeat";
    /** "block". */
    public static final String BLOCK = "block";
    /** "inline". */
    public static final String INLINE = "inline";
    /** "scroll". */
    public static final String SCROLL = "scroll";

    private static final Logger LOG = LoggerFactory.getLogger(CssStyleSheet.class);

    private static final Pattern UNESCAPE_SELECTOR = Pattern.compile("\\\\([\\[\\].:])");

    /** The parsed stylesheet which this host object wraps. */
    private CSSStyleSheetImpl wrapped_;

    /** True if the parsed stylesheet is stored in the cache and maybe used by other style sheets also. */
    private boolean shared_;

    /** The HTML element which owns this stylesheet. */
    private final HtmlElement owner_;

    /** The CSS import rules and their corresponding stylesheets. */
    private final Map<CSSImportRuleImpl, CssStyleSheet> imports_ = new HashMap<>();

    /** True if this (imported) style sheet was not loaded because of the Content-Security-Policy. */
    private boolean blockedByContentSecurityPolicy_;

    /** False if the response this style sheet was built from was not CORS-same-origin. */
    private boolean originClean_ = true;

    /** cache parsed media strings. */
    private static final Map<String, MediaListImpl> MEDIA = Collections.synchronizedMap(new HashMap<>(100));

    /** This stylesheet's URI (used to resolved contained @import rules). */
    private final String uri_;

    private boolean enabled_ = true;

    /** Cache for the split declarations of the rules. */
    private transient Map<CSSStyleDeclarationImpl, CssRuleDeclarations> declarations_;

    /**
     * Set of CSS2 pseudo class names.
     */
    public static final Set<String> CSS2_PSEUDO_CLASSES;

    private static final Set<String> CSS3_PSEUDO_CLASSES;

    /**
     * Set of CSS4 pseudo class names.
     */
    public static final Set<String> CSS4_PSEUDO_CLASSES;

    /** The media features usable in a range context, but ignored because there is no support so far. */
    private static final Set<String> NOT_SUPPORTED_RANGE_FEATURES = Set.of("aspect-ratio", "device-aspect-ratio",
            "color", "color-index", "monochrome", "horizontal-viewport-segments", "vertical-viewport-segments");

    static {
        CSS2_PSEUDO_CLASSES = Set.of("link", "visited", "hover", "active", "focus", "lang", "first-child");

        final Set<String> css3 = new HashSet<>(Arrays.asList(
                "checked", "disabled", "enabled", "indeterminate", "root", "target", "not()",
                "nth-child()", "nth-last-child()", "nth-of-type()", "nth-last-of-type()",
                "last-child", "first-of-type", "last-of-type", "only-child", "only-of-type", "empty",
                "optional", "required", "valid", "invalid"));
        css3.addAll(CSS2_PSEUDO_CLASSES);
        CSS3_PSEUDO_CLASSES = Collections.unmodifiableSet(css3);

        final Set<String> css4 = new HashSet<>(Arrays.asList(
                // only what is supported at the moment
                "focus-within", "focus-visible", "popover-open", "scope"));
        css4.addAll(CSS3_PSEUDO_CLASSES);
        CSS4_PSEUDO_CLASSES = Collections.unmodifiableSet(css4);
    }

    /**
     * Creates a new stylesheet representing the CSS stylesheet for the specified input source.
     * @param element the owning node
     * @param source the input source which contains the CSS stylesheet which this stylesheet host object represents
     * @param uri this stylesheet's URI (used to resolved contained @import rules)
     */
    public CssStyleSheet(final HtmlElement element, final InputSource source, final String uri) {
        if (source == null) {
            wrapped_ = new CSSStyleSheetImpl();
        }
        else {
            source.setURI(uri);
            wrapped_ = parseCSS(source, element.getPage().getWebClient());
        }
        uri_ = uri;
        owner_ = element;
    }

    /**
     * Creates a new stylesheet representing the CSS stylesheet for the specified input source.
     * @param element the owning node
     * @param styleSheet the source which contains the CSS stylesheet which this stylesheet host object represents
     * @param uri this stylesheet's URI (used to resolved contained @import rules)
     */
    public CssStyleSheet(final HtmlElement element, final String styleSheet, final String uri) {
        CSSStyleSheetImpl css = null;
        try (InputSource source = new InputSource(new StringReader(styleSheet))) {
            source.setURI(uri);
            css = parseCSS(source, element.getPage().getWebClient());
        }
        catch (final IOException e) {
            LOG.error(e.getMessage(), e);
        }

        wrapped_ = css;
        uri_ = uri;
        owner_ = element;
    }

    /**
     * Creates a new stylesheet representing the specified CSS stylesheet.
     * @param element the owning node
     * @param wrapped the CSS stylesheet which this stylesheet host object represents
     * @param uri this stylesheet's URI (used to resolved contained @import rules)
     */
    public CssStyleSheet(final HtmlElement element, final CSSStyleSheetImpl wrapped, final String uri) {
        wrapped_ = wrapped;
        uri_ = uri;
        owner_ = element;
    }

    /**
     * Returns the wrapped stylesheet.
     * @return the wrapped stylesheet
     */
    public CSSStyleSheetImpl getWrappedSheet() {
        return wrapped_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Marks the parsed stylesheet as shared: it is stored in the cache, and maybe other style sheets
     * with the same source are using it too. A script never changes a shared stylesheet,
     * see {@link #ensureNotShared()}.
     * A stylesheet with imports is not shareable, because the imported stylesheets depend on the page.
     *
     * @return {@code true} if the parsed stylesheet can be shared
     */
    public boolean share() {
        for (final AbstractCSSRuleImpl rule : wrapped_.getCssRules().getRules()) {
            if (rule instanceof CSSImportRuleImpl) {
                return false;
            }
        }
        shared_ = true;
        return true;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Replaces a shared parsed stylesheet by an own copy. This has to be called before
     * the rules are changed or passed to a script (that is able to change them).
     */
    public void ensureNotShared() {
        if (shared_) {
            wrapped_ = SerializationUtils.clone(wrapped_);
            declarations_ = null;
            shared_ = false;
        }
    }

    /**
     * Returns this stylesheet's URI (used to resolved contained @import rules).
     * For inline styles this is the page uri.
     * @return this stylesheet's URI (used to resolved contained @import rules)
     */
    public String getUri() {
        return uri_;
    }

    /**
     * Returns whether the rules of this stylesheet may be read by script (the origin-clean flag
     * of the CSSOM). The flag is set for stylesheets of the page itself ({@code <style>} elements,
     * constructed stylesheets) and for stylesheets loaded from a response that is CORS-same-origin.
     *
     * @return {@code true} if the rules of this stylesheet may be read by script
     * @see <a href="https://drafts.csswg.org/cssom/#concept-css-style-sheet-origin-clean-flag">
     *     CSSOM - origin-clean flag</a>
     */
    public boolean isOriginClean() {
        return originClean_;
    }

    /**
     * Returns {@code true} if this stylesheet is enabled.
     * @return {@code true} if this stylesheet is enabled
     */
    public boolean isEnabled() {
        return enabled_;
    }

    /**
     * Sets whether this sheet is enabled or not.
     * @param enabled enabled or not
     */
    public void setEnabled(final boolean enabled) {
        enabled_ = enabled;
    }

    /**
     * A style sheet already loaded by the page.
     *
     * @param styleSheet the parsed (and shared) style sheet
     * @param uri the uri of the style sheet
     * @param originClean the origin-clean flag
     */
    private record LoadedStyleSheet(CSSStyleSheetImpl styleSheet, String uri, boolean originClean) {
    }

    /**
     * Returns the style sheet if this was already loaded by the page and the page is still loading.
     *
     * @param page the page
     * @param element the owner of the style sheet
     * @param link the link or {@code null} for an import
     * @param request the request for the style sheet
     * @return the style sheet or {@code null} if this has to be loaded
     */
    private static CssStyleSheet getLoadedStyleSheet(final HtmlPage page, final HtmlElement element,
            final HtmlLink link, final WebRequest request) {
        // the policy has to be checked for every use
        if (page.getContentSecurityPolicy() == null
                && page.getLoadedResource(getLoadedKey(link, request)) instanceof LoadedStyleSheet loaded) {
            final CssStyleSheet styleSheet = new CssStyleSheet(element, loaded.styleSheet(), loaded.uri());
            styleSheet.share();
            styleSheet.originClean_ = loaded.originClean();
            return styleSheet;
        }
        return null;
    }

    /**
     * Returns the key of a style sheet loaded by the page; a request with CORS is a different one.
     *
     * @param link the link or {@code null} for an import
     * @param request the request for the style sheet
     * @return the key
     */
    private static String getLoadedKey(final HtmlLink link, final WebRequest request) {
        final String crossOrigin = link != null && link.hasAttribute("crossorigin")
                                        ? "cors-" + link.getAttributeDirect("crossorigin") : "no-cors";
        return "css " + UrlUtils.normalize(request.getUrl()) + ' ' + crossOrigin
                + ' ' + request.getDefaultResponseContentCharset().name();
    }

    /**
     * Loads the stylesheet at the specified link or href.
     * @param element the parent DOM element
     * @param link the stylesheet's link (maybe {@code null} if a <code>url</code> is specified)
     * @param url the stylesheet's url (maybe {@code null} if a <code>link</code> is specified)
     * @return the loaded stylesheet
     */
    public static CssStyleSheet loadStylesheet(final HtmlElement element, final HtmlLink link, final String url) {
        final HtmlPage page = (HtmlPage) element.getPage();
        String uri = page.getUrl().toExternalForm();
        try {
            // Retrieve the associated content and respect client settings regarding failing HTTP status codes.
            final WebRequest request;
            final WebResponse response;
            final WebClient client = page.getWebClient();

            // Origin-clean flag: the response is no longer CORS-same-origin as soon as one url of the
            // redirect chain has another origin than the page - also if the chain returns to the origin
            // of the page (same -> other -> same). The request url and the final url are known
            // afterwards, the redirect targets in between are only visible here; therefore this filter
            // records them. It never blocks a redirect.
            // The origin of a sandboxed document is opaque.
            final DocumentOrigin origin = DocumentOrigin.of(page);
            final boolean[] crossOriginRedirect = {false};
            final Predicate<URL> trackingFilter = redirectUrl -> {
                if (!origin.isSameOriginRequest(redirectUrl)) {
                    crossOriginRedirect[0] = true;
                }
                return true;
            };

            if (link == null) {
                // Use href.
                final BrowserVersion browser = client.getBrowserVersion();
                request = new WebRequest(new URL(url), browser.getCssAcceptHeader(), browser.getAcceptEncodingHeader());

                // like the browsers, a page not loaded from a file is not allowed to load a local file
                if (!page.isLocalResourceAccessAllowed(request.getUrl())) {
                    client.getIncorrectnessListener().notify("Not allowed to load local resource: " + url, page);
                    return new CssStyleSheet(element, "", url);
                }

                request.setRefererHeader(page.getUrl());
                request.setReferrerPolicy(page.getReferrerPolicy());
                // https://www.w3.org/TR/css-syntax-3/#input-byte-stream
                request.setDefaultResponseContentCharset(UTF_8);

                if (page.getContentSecurityPolicy() != null) {
                    // like the browsers, redirects are checked (and upgraded) also;
                    // the request has only one filter, both checks are combined
                    final URL importUrl = request.getUrl();
                    ContentSecurityPolicy.upgradeInsecureRedirects(page, request);
                    request.setRedirectFilter(trackingFilter.and(
                        redirectUrl -> ContentSecurityPolicy.allowsExternalStyle(page, null, redirectUrl, importUrl)));
                }
                else {
                    request.setRedirectFilter(trackingFilter);
                }

                final CssStyleSheet loaded = getLoadedStyleSheet(page, element, link, request);
                if (loaded != null) {
                    return loaded;
                }

                response = client.loadWebResponse(request);
                if (response == null) {
                    // redirect blocked by the Content-Security-Policy
                    final CssStyleSheet blocked = new CssStyleSheet(element, "", url);
                    blocked.blockedByContentSecurityPolicy_ = true;
                    return blocked;
                }
            }
            else {
                // Use link.
                request = link.getWebRequest();

                final String type = link.getTypeAttribute();
                if (client.getBrowserVersion().hasFeature(HTMLLINK_CHECK_TYPE_FOR_STYLESHEET)) {
                    if (StringUtils.isNotBlank(type) && !MimeType.TEXT_CSS.equals(type)) {
                        return new CssStyleSheet(element, "", uri);
                    }
                }

                if (request.getCharset() != null) {
                    request.setDefaultResponseContentCharset(request.getCharset());
                }
                else {
                    // https://www.w3.org/TR/css-syntax-3/#input-byte-stream
                    request.setDefaultResponseContentCharset(UTF_8);
                }
                request.setRedirectFilter(trackingFilter);

                final CssStyleSheet loaded = getLoadedStyleSheet(page, element, link, request);
                if (loaded != null) {
                    link.styleSheetLoaded();
                    return loaded;
                }

                response = link.getWebResponse(true, request, true, type);
                if (response == null) {
                    return new CssStyleSheet(element, "", uri);
                }
            }

            final boolean originClean = isCorsSameOrigin(link, response, origin, request.getUrl(),
                                                        crossOriginRedirect[0]);

            uri = response.getWebRequest().getUrl().toExternalForm();

            // maybe the style sheet was already parsed; the result depends on the charset
            // (at least the one from the request is not part of the response)
            final Cache cache = client.getCache();
            final String cacheVariant = request.getDefaultResponseContentCharset().name();
            final CSSStyleSheetImpl fromCache =
                    cache.getCachedContent(response, CSSStyleSheetImpl.class, cacheVariant);
            if (fromCache != null) {
                final CssStyleSheet cached = new CssStyleSheet(element, fromCache, uri);
                cached.share();
                cached.originClean_ = originClean;
                page.putLoadedResource(getLoadedKey(link, request), response,
                        new LoadedStyleSheet(fromCache, uri, originClean));
                response.cleanUp();
                return cached;
            }

            client.printContentIfNecessary(response);
            client.throwFailingHttpStatusCodeExceptionIfNecessary(response);
            // CSS content must have downloaded OK; go ahead and build the corresponding stylesheet.

            // like the browsers, a content that can't be decoded is a network error;
            // the content of an error page is not a style sheet
            if (!response.isSuccess() || response.isContentEncodingError()) {
                return new CssStyleSheet(element, "", uri);
            }

            final CssStyleSheet sheet;
            final String contentType = response.getContentType();
            if (StringUtils.isEmptyOrNull(contentType) || MimeType.TEXT_CSS.equals(contentType)) {
                try (InputStream in = response.getContentAsStreamWithBomIfApplicable()) {
                    if (in == null) {
                        if (LOG.isWarnEnabled()) {
                            LOG.warn("Loading stylesheet for url '" + uri + "' returns empty responseData");
                        }
                        return new CssStyleSheet(element, "", uri);
                    }

                    final Charset cssEncoding2 = response.getContentCharset();
                    try (InputSource source = new InputSource(new InputStreamReader(in, cssEncoding2))) {
                        source.setURI(uri);
                        sheet = new CssStyleSheet(element, source, uri);
                    }
                }
            }
            else {
                sheet = new CssStyleSheet(element, "", uri);
            }
            sheet.originClean_ = originClean;

            // cache the style sheet
            if (sheet.share()) {
                cache.cacheContent(response, CSSStyleSheetImpl.class, cacheVariant, sheet.getWrappedSheet());
                page.putLoadedResource(getLoadedKey(link, request), response,
                        new LoadedStyleSheet(sheet.getWrappedSheet(), uri, originClean));
            }
            response.cleanUp();

            return sheet;
        }
        catch (final FailingHttpStatusCodeException e) {
            // Got a 404 response or something like that; behave nicely.
            if (LOG.isErrorEnabled()) {
                LOG.error("Exception loading " + uri, e);
            }
            return new CssStyleSheet(element, "", uri);
        }
        catch (final IOException e) {
            // Got a basic IO error; behave nicely.
            if (LOG.isErrorEnabled()) {
                LOG.error("IOException loading " + uri, e);
            }
            return new CssStyleSheet(element, "", uri);
        }
    }

    /**
     * Determines whether the response a stylesheet was built from is CORS-same-origin; the rules of a
     * stylesheet that is not CORS-same-origin are not readable from script (see {@link #isOriginClean()}).
     * The response is CORS-same-origin if the request url, all redirect targets and the final url have
     * the origin of the page. With a crossorigin attribute a cross-origin response has to pass the
     * CORS check instead.
     *
     * @param link the link of the stylesheet ({@code null} for an {@code @import})
     * @param response the response
     * @param origin the origin of the page
     * @param requestUrl the url of the stylesheet request
     * @param crossOriginRedirect whether one of the redirect targets has another origin than the page
     * @return {@code true} if the response is CORS-same-origin
     */
    private static boolean isCorsSameOrigin(final HtmlLink link, final WebResponse response,
            final DocumentOrigin origin, final URL requestUrl, final boolean crossOriginRedirect) {
        if (!crossOriginRedirect
                && origin.isSameOriginRequest(requestUrl)
                && origin.isSameOriginRequest(response.getWebRequest().getUrl())) {
            return true;
        }

        if (link == null || !link.hasAttribute("crossorigin")) {
            // no-cors mode: the response is opaque
            return false;
        }

        // cors mode: a response passing the CORS check is CORS-same-origin
        return CorsLoader.getCorsFailure(response, origin.serialize(),
                "use-credentials".equalsIgnoreCase(link.getAttributeDirect("crossorigin"))) == null;
    }

    /**
     * Returns {@code true} if the specified selector selects the specified element.
     *
     * @param browserVersion the browser version
     * @param selector the selector to test
     * @param element the element to test
     * @param pseudoElement the pseudo element to match, (can be {@code null})
     * @param scope the context scope node used for evaluating relative selectors like :scope
     * @param fromQuerySelectorAll whether this is called from {@link DomNode#querySelectorAll(String, DomNode)}
     * @param throwOnSyntax throw exception if the selector syntax is incorrect
     * @return {@code true} if it does apply, {@code false} if it doesn't apply
     */
    public static boolean selects(final BrowserVersion browserVersion,
            final DomElement element,
            final Selector selector,
            final String pseudoElement,
            final DomNode scope,
            final boolean fromQuerySelectorAll,
            final boolean throwOnSyntax) {
        switch (selector.getSelectorType()) {
            case ELEMENT_NODE_SELECTOR:
                final ElementSelector es = (ElementSelector) selector;

                final String name;
                final String elementName;
                if (element.getPage().hasCaseSensitiveTagNames()) {
                    name = es.getLocalName();
                    elementName = element.getLocalName();
                }
                else {
                    name = es.getLocalNameLowerCase();
                    elementName = element.getLowercaseName();
                }

                if (name == null || name.equals(elementName)) {
                    final List<Condition> conditions = es.getConditions();
                    if (conditions != null) {
                        for (final Condition condition : conditions) {
                            if (!selects(browserVersion, element, condition,
                                    scope, fromQuerySelectorAll, throwOnSyntax)) {
                                return false;
                            }
                        }
                    }
                    return true;
                }

                return false;

            case CHILD_SELECTOR:
                final DomNode parentNode = element.getParentNode();
                if (parentNode == element.getPage()) {
                    return false;
                }
                if (!(parentNode instanceof DomElement)) {
                    return false; // for instance parent is a DocumentFragment
                }
                final ChildSelector cs = (ChildSelector) selector;
                return selects(browserVersion, element, cs.getSimpleSelector(), pseudoElement,
                            scope, fromQuerySelectorAll, throwOnSyntax)
                    && selects(browserVersion, (DomElement) parentNode, cs.getAncestorSelector(),
                            pseudoElement, scope, fromQuerySelectorAll, throwOnSyntax);

            case DESCENDANT_SELECTOR:
                final DescendantSelector ds = (DescendantSelector) selector;
                final SimpleSelector simpleSelector = ds.getSimpleSelector();
                if (selects(browserVersion, element, simpleSelector, pseudoElement,
                            scope, fromQuerySelectorAll, throwOnSyntax)) {
                    DomNode ancestor = element;
                    if (simpleSelector.getSelectorType() != SelectorType.PSEUDO_ELEMENT_SELECTOR) {
                        ancestor = ancestor.getParentNode();
                    }
                    final Selector dsAncestorSelector = ds.getAncestorSelector();
                    while (ancestor instanceof DomElement) {
                        if (selects(browserVersion, (DomElement) ancestor, dsAncestorSelector, pseudoElement,
                                scope, fromQuerySelectorAll, throwOnSyntax)) {
                            return true;
                        }
                        ancestor = ancestor.getParentNode();
                    }
                }
                return false;

            case DIRECT_ADJACENT_SELECTOR:
                final DirectAdjacentSelector das = (DirectAdjacentSelector) selector;
                if (selects(browserVersion, element, das.getSimpleSelector(), pseudoElement,
                            scope, fromQuerySelectorAll, throwOnSyntax)) {
                    DomNode prev = element.getPreviousSibling();
                    while (prev != null && !(prev instanceof DomElement)) {
                        prev = prev.getPreviousSibling();
                    }
                    return prev != null
                            && selects(browserVersion, (DomElement) prev, das.getSelector(),
                                    pseudoElement, scope, fromQuerySelectorAll, throwOnSyntax);
                }
                return false;

            case GENERAL_ADJACENT_SELECTOR:
                final GeneralAdjacentSelector gas = (GeneralAdjacentSelector) selector;
                if (selects(browserVersion, element, gas.getSimpleSelector(), pseudoElement,
                            scope, fromQuerySelectorAll, throwOnSyntax)) {
                    for (DomNode prev1 = element.getPreviousSibling(); prev1 != null;
                                                        prev1 = prev1.getPreviousSibling()) {
                        if (prev1 instanceof DomElement domElement
                            && selects(browserVersion, domElement, gas.getSelector(),
                                    pseudoElement, scope, fromQuerySelectorAll, throwOnSyntax)) {
                            return true;
                        }
                    }
                }
                return false;
            case PSEUDO_ELEMENT_SELECTOR:
                if (pseudoElement != null && pseudoElement.length() != 0 && pseudoElement.charAt(0) == ':') {
                    final String pseudoName = ((PseudoElementSelector) selector).getLocalName();
                    return pseudoName.equalsIgnoreCase(pseudoElement.substring(1));
                }
                return false;

            case RELATIVE_SELECTOR:
                final RelativeSelector rs = (RelativeSelector) selector;

                switch (rs.getCombinator()) {
                    case DESCENDANT_COMBINATOR:
                        for (final DomElement descendant : element.getDomElementDescendants()) {
                            if (selects(browserVersion, descendant, rs.getSelector(), pseudoElement,
                                            scope, fromQuerySelectorAll, throwOnSyntax)) {
                                return true;
                            }
                        }
                        return false;

                    case CHILD_COMBINATOR:
                        for (final DomElement child : element.getChildElements()) {
                            if (selects(browserVersion, child, rs.getSelector(), pseudoElement,
                                            scope, fromQuerySelectorAll, throwOnSyntax)) {
                                return true;
                            }
                        }
                        return false;

                    case NEXT_SIBLING_COMBINATOR:
                        final DomElement nextSibling = element.getNextElementSibling();
                        return nextSibling != null && selects(browserVersion, nextSibling,
                                                                rs.getSelector(), pseudoElement,
                                                                scope, fromQuerySelectorAll, throwOnSyntax);

                    case SUBSEQUENT_SIBLING_COMBINATOR:
                        for (DomNode n = element.getNextSibling(); n != null; n = n.getNextSibling()) {
                            if (n instanceof DomElement domElement
                                    && selects(browserVersion, domElement, rs.getSelector(), pseudoElement,
                                                scope, fromQuerySelectorAll, throwOnSyntax)) {
                                return true;
                            }
                        }
                        return false;

                    default:
                        if (LOG.isErrorEnabled()) {
                            LOG.error("Unknown CSS combinator '" + rs.getCombinator() + "'.");
                        }
                        return false;
                }

            default:
                if (LOG.isErrorEnabled()) {
                    LOG.error("Unknown CSS selector type '" + selector.getSelectorType() + "'.");
                }
                return false;
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Returns {@code true} if the specified condition selects the specified element.
     *
     * @param browserVersion the browser version
     * @param condition the condition to test
     * @param element the element to test
     * @param scope the context scope node used for evaluating relative selectors like :scope
     * @param fromQuerySelectorAll whether this is called from {@link DomNode#querySelectorAll(String)}
     * @param throwOnSyntax throw exception if the selector syntax is incorrect
     * @return {@code true} if it does apply, {@code false} if it doesn't apply
     */
    static boolean selects(final BrowserVersion browserVersion,
            final DomElement element,
            final Condition condition,
            final DomNode scope,
            final boolean fromQuerySelectorAll, final boolean throwOnSyntax) {

        switch (condition.getConditionType()) {
            case ID_CONDITION:
                return condition.getValue().equals(element.getId());

            case CLASS_CONDITION:
                String v3 = condition.getValue();
                if (v3.indexOf('\\') > -1) {
                    v3 = UNESCAPE_SELECTOR.matcher(v3).replaceAll("$1");
                }
                final String a3 = element.getAttributeDirect("class");
                return matchesWhitespaceSeparated(v3, a3);

            case ATTRIBUTE_CONDITION:
                final AttributeCondition attributeCondition = (AttributeCondition) condition;
                String value = attributeCondition.getValue();
                if (value != null) {
                    if (value.indexOf('\\') > -1) {
                        value = UNESCAPE_SELECTOR.matcher(value).replaceAll("$1");
                    }
                    final String name = attributeCondition.getLocalName();
                    final String attrValue = element.getAttribute(name);
                    if (attributeCondition.isCaseInSensitive() || DomElement.TYPE_ATTRIBUTE.equals(name)) {
                        return isAttributeDefined(attrValue) && attrValue.equalsIgnoreCase(value);
                    }
                    return isAttributeDefined(attrValue) && attrValue.equals(value);
                }
                return element.hasAttribute(condition.getLocalName());

            case PREFIX_ATTRIBUTE_CONDITION:
                final AttributeCondition prefixAttributeCondition = (AttributeCondition) condition;
                final String prefixValue = prefixAttributeCondition.getValue();
                if (prefixAttributeCondition.isCaseInSensitive()) {
                    return !StringUtils.isEmptyString(prefixValue)
                            && StringUtils.startsWithIgnoreCase(
                                    element.getAttribute(prefixAttributeCondition.getLocalName()), prefixValue);
                }
                return !StringUtils.isEmptyString(prefixValue)
                        && element.getAttribute(prefixAttributeCondition.getLocalName()).startsWith(prefixValue);

            case SUFFIX_ATTRIBUTE_CONDITION:
                final AttributeCondition suffixAttributeCondition = (AttributeCondition) condition;
                final String suffixValue = suffixAttributeCondition.getValue();
                if (suffixAttributeCondition.isCaseInSensitive()) {
                    return !StringUtils.isEmptyString(suffixValue)
                            && StringUtils.endsWithIgnoreCase(
                                    element.getAttribute(suffixAttributeCondition.getLocalName()), suffixValue);
                }
                return !StringUtils.isEmptyString(suffixValue)
                        && element.getAttribute(suffixAttributeCondition.getLocalName()).endsWith(suffixValue);

            case SUBSTRING_ATTRIBUTE_CONDITION:
                final AttributeCondition substringAttributeCondition = (AttributeCondition) condition;
                final String substringValue = substringAttributeCondition.getValue();
                if (substringAttributeCondition.isCaseInSensitive()) {
                    return !StringUtils.isEmptyString(substringValue)
                            && StringUtils.containsIgnoreCase(
                                    element.getAttribute(substringAttributeCondition.getLocalName()), substringValue);
                }
                return !StringUtils.isEmptyString(substringValue)
                        && element.getAttribute(substringAttributeCondition.getLocalName()).contains(substringValue);

            case BEGIN_HYPHEN_ATTRIBUTE_CONDITION:
                final AttributeCondition beginHyphenAttributeCondition = (AttributeCondition) condition;
                final String v = beginHyphenAttributeCondition.getValue();
                final String a = element.getAttribute(beginHyphenAttributeCondition.getLocalName());
                if (beginHyphenAttributeCondition.isCaseInSensitive()) {
                    return matchesHyphenSeparated(
                            StringUtils.toRootLowerCase(v),
                            StringUtils.toRootLowerCase(a));
                }
                return matchesHyphenSeparated(v, a);

            case ONE_OF_ATTRIBUTE_CONDITION:
                final AttributeCondition oneOfAttributeCondition = (AttributeCondition) condition;
                final String v2 = oneOfAttributeCondition.getValue();
                final String a2 = element.getAttribute(oneOfAttributeCondition.getLocalName());
                if (oneOfAttributeCondition.isCaseInSensitive()) {
                    return matchesWhitespaceSeparated(
                            StringUtils.toRootLowerCase(v2),
                            StringUtils.toRootLowerCase(a2));
                }
                return matchesWhitespaceSeparated(v2, a2);

            case LANG_CONDITION:
                final String lcLang = condition.getValue();
                final int lcLangLength = lcLang.length();
                for (DomNode node = element; node instanceof HtmlElement; node = node.getParentNode()) {
                    final String nodeLang = ((HtmlElement) node).getAttributeDirect("lang");
                    if (isAttributeDefined(nodeLang)) {
                        // "en", "en-GB" should be matched by "en" but not "english"
                        return nodeLang.startsWith(lcLang)
                            && (nodeLang.length() == lcLangLength || '-' == nodeLang.charAt(lcLangLength));
                    }
                }
                return false;

            case NOT_PSEUDO_CLASS_CONDITION:
                return !selectsAny(browserVersion, element, ((NotPseudoClassCondition) condition).getSelectors(),
                                    scope, fromQuerySelectorAll, throwOnSyntax);

            case IS_PSEUDO_CLASS_CONDITION:
                return selectsAny(browserVersion, element, ((IsPseudoClassCondition) condition).getSelectors(),
                                    scope, fromQuerySelectorAll, throwOnSyntax);

            case WHERE_PSEUDO_CLASS_CONDITION:
                // same as is
                return selectsAny(browserVersion, element, ((WherePseudoClassCondition) condition).getSelectors(),
                                    scope, fromQuerySelectorAll, throwOnSyntax);

            case HAS_PSEUDO_CLASS_CONDITION:
                return selectsAny(browserVersion, element, ((HasPseudoClassCondition) condition).getSelectors(),
                                    scope, fromQuerySelectorAll, throwOnSyntax);

            case NTH_PSEUDO_CLASS_CONDITION:
                return selectsNth(browserVersion, element, (NthPseudoClassCondition) condition,
                                    scope, fromQuerySelectorAll, throwOnSyntax);

            case PSEUDO_CLASS_CONDITION:
                return selectsPseudoClass(browserVersion, element, condition, scope);

            case NESTING_CONDITION:
                // nested rules are not supported, and outside of a nested rule '&' is the same as ':scope'
                return isScope(element, scope);

            default:
                if (LOG.isErrorEnabled()) {
                    LOG.error("Unknown CSS condition type '" + condition.getConditionType() + "'.");
                }
                return false;
        }
    }

    /**
     * Checks one of the nth-xxx() pseudo-classes; the position of the element is determined
     * by counting the siblings (of the same type and/or matching the optional 'of S' selectors).
     *
     * @param browserVersion the browser version
     * @param element the element to test
     * @param condition the nth condition
     * @param scope the context scope node used for evaluating relative selectors like :scope
     * @param fromQuerySelectorAll whether this is called from {@link DomNode#querySelectorAll(String)}
     * @param throwOnSyntax throw exception if the selector syntax is incorrect
     * @return {@code true} if the condition applies
     */
    private static boolean selectsNth(final BrowserVersion browserVersion,
            final DomElement element,
            final NthPseudoClassCondition condition,
            final DomNode scope,
            final boolean fromQuerySelectorAll, final boolean throwOnSyntax) {
        final SelectorList ofSelectors = condition.getSelectors();
        if (ofSelectors != null
                && !selectsAny(browserVersion, element, ofSelectors, scope, fromQuerySelectorAll, throwOnSyntax)) {
            return false;
        }

        final NthType type = condition.getType();
        final String nodeName = element.getNodeName();
        int position = 0;
        for (DomNode n = element; n != null; n = type.isFromEnd() ? n.getNextSibling() : n.getPreviousSibling()) {
            if (n instanceof DomElement sibling
                    && (!type.isOfType() || nodeName.equals(sibling.getNodeName()))
                    && (ofSelectors == null || selectsAny(browserVersion, sibling, ofSelectors,
                                                    scope, fromQuerySelectorAll, throwOnSyntax))) {
                position++;
            }
        }
        return condition.matches(position);
    }

    /**
     * Returns true if the element is matched by at least one of the selectors.
     *
     * @param browserVersion the browser version
     * @param element the element to test
     * @param selectors the selectors
     * @param scope the context scope node used for evaluating relative selectors like :scope
     * @param fromQuerySelectorAll whether this is called from {@link DomNode#querySelectorAll(String)}
     * @param throwOnSyntax throw exception if the selector syntax is incorrect
     * @return {@code true} if at least one selector applies
     */
    private static boolean selectsAny(final BrowserVersion browserVersion,
            final DomElement element,
            final SelectorList selectors,
            final DomNode scope,
            final boolean fromQuerySelectorAll, final boolean throwOnSyntax) {
        for (final Selector selector : selectors) {
            if (selects(browserVersion, element, selector, null, scope, fromQuerySelectorAll, throwOnSyntax)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesHyphenSeparated(final String condition, final String attribute) {
        final int conditionLength = condition.length();
        if (conditionLength < 1) {
            if (isAttributeDefined(attribute)) {
                final int attribLength = attribute.length();
                return attribLength == 0 || '-' == attribute.charAt(0);
            }
            return false;
        }

        final int attribLength = attribute.length();
        if (attribLength < conditionLength) {
            return false;
        }
        if (attribLength > conditionLength) {
            return '-' == attribute.charAt(conditionLength)
                    && attribute.startsWith(condition);
        }
        return attribute.equals(condition);
    }

    private static boolean matchesWhitespaceSeparated(final String condition, final String attribute) {
        final int conditionLength = condition.length();
        if (conditionLength < 1) {
            return false;
        }

        final int attribLength = attribute.length();
        if (attribLength < conditionLength) {
            return false;
        }

        int pos = attribute.indexOf(condition);
        while (pos != -1) {
            if (pos > 0 && !Character.isWhitespace(attribute.charAt(pos - 1))) {
                pos = attribute.indexOf(condition, pos + 1);
            }
            else {
                final int lastPos = pos + condition.length();
                if (lastPos >= attribLength || Character.isWhitespace(attribute.charAt(lastPos))) {
                    return true;
                }
                pos = attribute.indexOf(condition, pos + 1);
            }
        }

        return false;
    }

    /**
     * Determines whether the element is the scoping root.
     *
     * @param element the element to test
     * @param scope the context scope node or {@code null}
     * @return {@code true} if the element is the scope, or the document element if there is no scope
     */
    private static boolean isScope(final DomElement element, final DomNode scope) {
        return element == (scope == null ? element.getPage().getDocumentElement() : scope);
    }

    private static boolean isIndeterminate(final DomElement element) {
        if (element instanceof HtmlCheckBoxInput checkBox) {
            return checkBox.isIndeterminate();
        }
        if (element instanceof HtmlProgress) {
            return !element.hasAttribute("value");
        }
        if (element instanceof HtmlRadioButtonInput radio) {
            // no button of the group is checked
            if (radio.isChecked()) {
                return false;
            }
            final String name = radio.getNameAttribute();
            if (StringUtils.isEmptyOrNull(name)) {
                return true;
            }

            DomNode root = radio;
            while (root.getParentNode() != null) {
                root = root.getParentNode();
            }
            for (final DomNode node : root.getDescendants()) {
                if (node instanceof HtmlRadioButtonInput other
                        && other.isChecked()
                        && name.equals(other.getNameAttribute())
                        && other.getEnclosingForm() == radio.getEnclosingForm()) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    private static boolean selectsPseudoClass(
            final BrowserVersion browserVersion,
            final DomElement element,
            final Condition condition,
            final DomNode scope) {
        final String value = StringUtils.toRootLowerCase(condition.getValue());
        switch (value) {
            case "root":
                return element == element.getPage().getDocumentElement();

            case "enabled":
                return element instanceof DisabledElement de && !de.isDisabled();

            case "disabled":
                return element instanceof DisabledElement de && de.isDisabled();

            case "focus":
                final HtmlPage htmlPage = element.getHtmlPageOrNull();
                if (htmlPage != null) {
                    final DomElement focus = htmlPage.getFocusedElement();
                    return element == focus;
                }
                return false;

            case "focus-within":
                final HtmlPage htmlPage2 = element.getHtmlPageOrNull();
                if (htmlPage2 != null) {
                    final DomElement focus = htmlPage2.getFocusedElement();
                    return element == focus || element.isAncestorOf(focus);
                }
                return false;

            case "focus-visible":
                final HtmlPage htmlPage3 = element.getHtmlPageOrNull();
                if (htmlPage3 != null) {
                    final DomElement focus = htmlPage3.getFocusedElement();
                    return element == focus
                            && ((element instanceof HtmlInput hi && !hi.isReadOnly())
                                || (element instanceof HtmlTextArea hta && !hta.isReadOnly()));
                }
                return false;

            case "scope":
                return isScope(element, scope);

            case "indeterminate":
                return isIndeterminate(element);

            case "popover-open":
                return element instanceof HtmlElement he && he.isPopoverOpen();

            case "checked":
                return (element instanceof HtmlCheckBoxInput hcbi && hcbi.isChecked())
                        || (element instanceof HtmlRadioButtonInput hrbi && hrbi.isChecked())
                                || (element instanceof HtmlOption ho && ho.isSelected());

            case "required":
                return element instanceof HtmlElement he && he.isRequired();

            case "optional":
                return element instanceof HtmlElement he && he.isOptional();

            case "first-child":
                for (DomNode n = element.getPreviousSibling(); n != null; n = n.getPreviousSibling()) {
                    if (n instanceof DomElement) {
                        return false;
                    }
                }
                return true;

            case "last-child":
                for (DomNode n = element.getNextSibling(); n != null; n = n.getNextSibling()) {
                    if (n instanceof DomElement) {
                        return false;
                    }
                }
                return true;

            case "first-of-type":
                final String firstType = element.getNodeName();
                for (DomNode n = element.getPreviousSibling(); n != null; n = n.getPreviousSibling()) {
                    if (n instanceof DomElement && n.getNodeName().equals(firstType)) {
                        return false;
                    }
                }
                return true;

            case "last-of-type":
                final String lastType = element.getNodeName();
                for (DomNode n = element.getNextSibling(); n != null; n = n.getNextSibling()) {
                    if (n instanceof DomElement && n.getNodeName().equals(lastType)) {
                        return false;
                    }
                }
                return true;

            case "only-child":
                for (DomNode n = element.getPreviousSibling(); n != null; n = n.getPreviousSibling()) {
                    if (n instanceof DomElement) {
                        return false;
                    }
                }
                for (DomNode n = element.getNextSibling(); n != null; n = n.getNextSibling()) {
                    if (n instanceof DomElement) {
                        return false;
                    }
                }
                return true;

            case "only-of-type":
                final String type = element.getNodeName();
                for (DomNode n = element.getPreviousSibling(); n != null; n = n.getPreviousSibling()) {
                    if (n instanceof DomElement && n.getNodeName().equals(type)) {
                        return false;
                    }
                }
                for (DomNode n = element.getNextSibling(); n != null; n = n.getNextSibling()) {
                    if (n instanceof DomElement && n.getNodeName().equals(type)) {
                        return false;
                    }
                }
                return true;

            case "valid":
                if (element instanceof ValidatableHtmlElement validatable) {
                    return validatable.willValidate()
                                && ((HtmlElement) validatable).isValid();
                }
                else if (element instanceof HtmlForm form) {
                    return form.isValid();
                }
                return false;

            case "invalid":
                if (element instanceof ValidatableHtmlElement validatable) {
                    return validatable.willValidate()
                                && !((HtmlElement) validatable).isValid();
                }
                else if (element instanceof HtmlForm form) {
                    return !form.isValid();
                }
                return false;

            case "empty":
                return isEmpty(element);

            case "target":
                final String ref = element.getPage().getUrl().getRef();
                return StringUtils.isNotBlank(ref) && ref.equals(element.getId());

            case "hover":
                return element.isMouseOver();

            case "placeholder-shown":
                return element instanceof HtmlInput hi
                        && StringUtils.isEmptyOrNull(hi.getValue())
                        && !StringUtils.isEmptyOrNull(hi.getPlaceholder());

            default:
                return false;
        }
    }

    private static boolean isEmpty(final DomElement element) {
        for (DomNode n = element.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof DomElement || n instanceof DomText) {
                return false;
            }
        }
        return true;
    }

    /**
     * Parses the CSS at the specified input source. If anything at all goes wrong, this method
     * returns an empty stylesheet.
     *
     * @param source the source from which to retrieve the CSS to be parsed
     * @param client the client
     * @return the stylesheet parsed from the specified input source
     */
    private static CSSStyleSheetImpl parseCSS(final InputSource source, final WebClient client) {
        CSSStyleSheetImpl ss;

        // use a pooled parser, if any available to avoid expensive recreation
        try (PooledCSS3Parser pooledParser = client.getCSS3Parser()) {
            final CSSErrorHandler errorHandler = client.getCssErrorHandler();
            final CSSOMParser parser = new CSSOMParser(pooledParser);
            parser.setErrorHandler(errorHandler);
            ss = parser.parseStyleSheet(source, null);
        }
        catch (final Throwable ex) {
            if (LOG.isErrorEnabled()) {
                LOG.error("Error parsing CSS from '" + toString(source) + "': " + ex.getMessage(), ex);
            }
            ss = new CSSStyleSheetImpl();
        }
        return ss;
    }

    /**
     * Parses the given media string. If anything at all goes wrong, this
     * method returns an empty MediaList list.
     *
     * @param mediaString the source from which to retrieve the media to be parsed
     * @param webClient the {@link WebClient} to be used
     * @return the media parsed from the specified input source
     */
    public static MediaListImpl parseMedia(final String mediaString, final WebClient webClient) {
        return MEDIA.computeIfAbsent(mediaString, s -> {
            // get us a pooled parser for efficiency because a new parser is expensive
            try (PooledCSS3Parser pooledParser = webClient.getCSS3Parser()) {
                final CSSOMParser parser = new CSSOMParser(pooledParser);
                parser.setErrorHandler(webClient.getCssErrorHandler());

                return new MediaListImpl(parser.parseMedia(mediaString));
            }
            catch (final Exception e) {
                if (LOG.isErrorEnabled()) {
                    LOG.error("Error parsing CSS media from '" + mediaString + "': " + e.getMessage(), e);
                }
            }

            return new MediaListImpl(null);
        });
    }

    /**
     * Returns the contents of the specified input source, ignoring any {@link IOException}s.
     * @param source the input source from which to read
     * @return the contents of the specified input source, or an empty string if an {@link IOException} occurs
     */
    private static String toString(final InputSource source) {
        try {
            final Reader reader = source.getReader();
            if (null != reader) {
                // try to reset to produce some output
                if (reader instanceof StringReader sr) {
                    sr.reset();
                }
                return IOUtils.toString(reader);
            }
            return "";
        }
        catch (final IOException e) {
            LOG.error(e.getMessage(), e);
            return "";
        }
    }

    /**
     * Validates the list of selectors.
     * @param selectorList the selectors
     * @param domNode the dom node the query should work on
     *
     * @throws CSSException if a selector is invalid
     */
    public static void validateSelectors(final SelectorList selectorList, final DomNode domNode) throws CSSException {
        for (final Selector selector : selectorList) {
            if (!isValidSelector(selector, domNode)) {
                throw new CSSException("Invalid selector: " + selector, null);
            }
        }
    }

    private static boolean isValidSelector(final Selector selector, final DomNode domNode) {
        switch (selector.getSelectorType()) {
            case ELEMENT_NODE_SELECTOR:
                final List<Condition> conditions = ((ElementSelector) selector).getConditions();
                if (conditions != null) {
                    for (final Condition condition : conditions) {
                        if (!isValidCondition(condition, domNode)) {
                            return false;
                        }
                    }
                }
                return true;
            case DESCENDANT_SELECTOR:
                final DescendantSelector ds = (DescendantSelector) selector;
                return isValidSelector(ds.getAncestorSelector(), domNode)
                        && isValidSelector(ds.getSimpleSelector(), domNode);
            case CHILD_SELECTOR:
                final ChildSelector cs = (ChildSelector) selector;
                return isValidSelector(cs.getAncestorSelector(), domNode)
                        && isValidSelector(cs.getSimpleSelector(), domNode);
            case DIRECT_ADJACENT_SELECTOR:
                final DirectAdjacentSelector das = (DirectAdjacentSelector) selector;
                return isValidSelector(das.getSelector(), domNode)
                        && isValidSelector(das.getSimpleSelector(), domNode);
            case GENERAL_ADJACENT_SELECTOR:
                final GeneralAdjacentSelector gas = (GeneralAdjacentSelector) selector;
                return isValidSelector(gas.getSelector(), domNode)
                        && isValidSelector(gas.getSimpleSelector(), domNode);
            case PSEUDO_ELEMENT_SELECTOR:
                // as of now (4.17) the htmlunit-cssparser accepts only supported selectors
                // if ("first-line".equals(s)
                //         || "first-letter".equals(s)
                //         || "before".equals(s)
                //         || "after".equals(s))
                //     {
                //         return new PseudoElementSelector(s, locator, doubleColon);
                //     }
                return true;
            case RELATIVE_SELECTOR:
                final RelativeSelector rs = (RelativeSelector) selector;
                return isValidSelector(rs.getSelector(), domNode);
            default:
                if (LOG.isWarnEnabled()) {
                    LOG.warn("Unhandled CSS selector type '"
                                + selector.getSelectorType() + "'. Accepting it silently.");
                }
                return true; // at least in a first time to break less stuff
        }
    }

    private static boolean isValidSelectors(final SelectorList selectors, final DomNode domNode) {
        for (final Selector selector : selectors) {
            if (!isValidSelector(selector, domNode)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isValidCondition(final Condition condition, final DomNode domNode) {
        switch (condition.getConditionType()) {
            case ATTRIBUTE_CONDITION:
            case ID_CONDITION:
            case LANG_CONDITION:
            case ONE_OF_ATTRIBUTE_CONDITION:
            case BEGIN_HYPHEN_ATTRIBUTE_CONDITION:
            case CLASS_CONDITION:
            case PREFIX_ATTRIBUTE_CONDITION:
            case SUBSTRING_ATTRIBUTE_CONDITION:
            case SUFFIX_ATTRIBUTE_CONDITION:
            case NESTING_CONDITION:
                return true;
            case NOT_PSEUDO_CLASS_CONDITION:
                return isValidSelectors(((NotPseudoClassCondition) condition).getSelectors(), domNode);
            case IS_PSEUDO_CLASS_CONDITION:
                return isValidSelectors(((IsPseudoClassCondition) condition).getSelectors(), domNode);
            case WHERE_PSEUDO_CLASS_CONDITION:
                return isValidSelectors(((WherePseudoClassCondition) condition).getSelectors(), domNode);
            case HAS_PSEUDO_CLASS_CONDITION:
                return isValidSelectors(((HasPseudoClassCondition) condition).getSelectors(), domNode);
            case NTH_PSEUDO_CLASS_CONDITION:
                // the An+B argument is already checked by the parser; only the optional 'of S' list is left
                final SelectorList nthSelectors = ((NthPseudoClassCondition) condition).getSelectors();
                return nthSelectors == null || isValidSelectors(nthSelectors, domNode);
            case PSEUDO_CLASS_CONDITION:
                String value = condition.getValue();
                if (value.endsWith(")")) {
                    if (value.endsWith("()")) {
                        return false;
                    }
                    value = value.substring(0, value.indexOf('(') + 1) + ')';
                }

                value = StringUtils.toRootLowerCase(value);
                if ("placeholder-shown".equals(value)) {
                    return true;
                }

                return CSS4_PSEUDO_CLASSES.contains(value);
            default:
                if (LOG.isWarnEnabled()) {
                    LOG.warn("Unhandled CSS condition type '"
                                + condition.getConditionType() + "'. Accepting it silently.");
                }
                return true;
        }
    }

    /**
     * Returns the {@link CssStyleSheet} imported by this rule.
     *
     * @param importRule the {@link CSSImportRuleImpl} that imports the {@link CssStyleSheet}
     * @return the {@link CssStyleSheet} imported by this rule
     */
    public CssStyleSheet getImportedStyleSheet(final CSSImportRuleImpl importRule) {
        CssStyleSheet sheet = imports_.get(importRule);
        if (sheet == null) {
            String url = UrlUtils.resolveUrl(getUri(), importRule.getHref());
            if (owner_ == null || !(owner_.getPage() instanceof HtmlPage page)) {
                // nothing to load from; e.g. a constructed stylesheet
                sheet = new CssStyleSheet(owner_, new CSSStyleSheetImpl(), url);
            }
            else {
                // upgrade-insecure-requests of the Content-Security-Policy
                final URL resolvedUrl = UrlUtils.toUrlSafe(url);
                final URL upgradedUrl = ContentSecurityPolicy.upgradeInsecureRequest(page, resolvedUrl);
                if (upgradedUrl != resolvedUrl) {
                    url = upgradedUrl.toExternalForm();
                }

                if (ContentSecurityPolicy.allowsExternalStyle(page, null, upgradedUrl)) {
                    sheet = loadStylesheet(owner_, null, url);
                }
                else {
                    sheet = new CssStyleSheet(owner_, new CSSStyleSheetImpl(), url);
                    sheet.blockedByContentSecurityPolicy_ = true;
                }
            }
            imports_.put(importRule, sheet);
        }
        return sheet;
    }

    /**
     * Loads all imported style sheets (including nested imports) like the browsers do before
     * the load event of the link element is fired.
     *
     * @return {@code false} if at least one import was blocked by the Content-Security-Policy
     */
    public boolean loadImports() {
        return loadImports(new HashSet<>());
    }

    private boolean loadImports(final Set<String> alreadyProcessing) {
        boolean allowed = true;
        for (final AbstractCSSRuleImpl rule : wrapped_.getCssRules().getRules()) {
            if (rule instanceof CSSImportRuleImpl importRule) {
                final CssStyleSheet sheet = getImportedStyleSheet(importRule);
                if (sheet.blockedByContentSecurityPolicy_) {
                    allowed = false;
                }
                else if (alreadyProcessing.add(sheet.getUri()) && !sheet.loadImports(alreadyProcessing)) {
                    allowed = false;
                }
            }
        }
        return allowed;
    }

    /**
     * Returns {@code true} if this stylesheet is active, based on the media types it is associated with (if any).
     * @return {@code true} if this stylesheet is active, based on the media types it is associated with (if any)
     */
    public boolean isActive() {
        final String media;
        if (owner_ instanceof HtmlStyle style) {
            media = style.getMediaAttribute();
        }
        else if (owner_ instanceof HtmlLink link) {
            media = link.getMediaAttribute();
        }
        else {
            return true;
        }

        if (StringUtils.isBlank(media)) {
            return true;
        }

        final WebWindow webWindow = owner_.getPage().getEnclosingWindow();
        final MediaListImpl mediaList = parseMedia(media, webWindow.getWebClient());
        return isActive(mediaList, webWindow);
    }

    /**
     * Returns whether the specified {@link MediaList} is active or not.
     * @param mediaList the media list
     * @param webWindow the {@link WebWindow} for some basic data
     * @return whether the specified {@link MediaList} is active or not
     */
    public static boolean isActive(final MediaListImpl mediaList, final WebWindow webWindow) {
        if (mediaList.getLength() == 0) {
            return true;
        }

        final int length = mediaList.getLength();
        for (int i = 0; i < length; i++) {
            final MediaQuery mediaQuery = mediaList.mediaQuery(i);
            boolean isActive = isActive(mediaQuery, webWindow);
            if (mediaQuery.isNot()) {
                isActive = !isActive;
            }
            if (isActive) {
                return true;
            }
        }
        return false;
    }

    private static boolean isActive(final MediaQuery mediaQuery, final WebWindow webWindow) {
        final String mediaType = mediaQuery.getMedia();
        if ("screen".equalsIgnoreCase(mediaType) || "all".equalsIgnoreCase(mediaType)) {
            for (final Property property : mediaQuery.getProperties()) {
                if (property instanceof RangeMediaFeature range) {
                    if (!isActive(range, webWindow)) {
                        return false;
                    }
                    continue;
                }

                final double val;
                switch (property.getName()) {
                    case "width":
                    case "height":
                    case "device-width":
                    case "device-height":
                        final double size = featureValue(property.getName(), webWindow);
                        // without a value the size has to be different from zero
                        if (property.getValue() == null ? size == 0
                                : size != rangeValue(property.getName(), property.getValue(), webWindow)) {
                            return false;
                        }
                        break;

                    case "max-width":
                        val = pixelValue(property.getValue(), webWindow);
                        if (val == -1 || val < webWindow.getInnerWidth()) {
                            return false;
                        }
                        break;

                    case "min-width":
                        val = pixelValue(property.getValue(), webWindow);
                        if (val == -1 || val > webWindow.getInnerWidth()) {
                            return false;
                        }
                        break;

                    case "max-device-width":
                        val = pixelValue(property.getValue(), webWindow);
                        if (val == -1 || val < webWindow.getScreen().getWidth()) {
                            return false;
                        }
                        break;

                    case "min-device-width":
                        val = pixelValue(property.getValue(), webWindow);
                        if (val == -1 || val > webWindow.getScreen().getWidth()) {
                            return false;
                        }
                        break;

                    case "max-height":
                        val = pixelValue(property.getValue(), webWindow);
                        if (val == -1 || val < webWindow.getInnerHeight()) {
                            return false;
                        }
                        break;

                    case "min-height":
                        val = pixelValue(property.getValue(), webWindow);
                        if (val == -1 || val > webWindow.getInnerHeight()) {
                            return false;
                        }
                        break;

                    case "max-device-height":
                        val = pixelValue(property.getValue(), webWindow);
                        if (val == -1 || val < webWindow.getScreen().getHeight()) {
                            return false;
                        }
                        break;

                    case "min-device-height":
                        val = pixelValue(property.getValue(), webWindow);
                        if (val == -1 || val > webWindow.getScreen().getHeight()) {
                            return false;
                        }
                        break;

                    case "resolution":
                        final CSSValueImpl propValue = property.getValue();
                        val = resolutionValue(propValue);
                        if (propValue == null) {
                            return true;
                        }
                        if (val == -1 || Math.round(val) != webWindow.getScreen().getDeviceXDPI()) {
                            return false;
                        }
                        break;

                    case "max-resolution":
                        val = resolutionValue(property.getValue());
                        if (val == -1 || val < webWindow.getScreen().getDeviceXDPI()) {
                            return false;
                        }
                        break;

                    case "min-resolution":
                        val = resolutionValue(property.getValue());
                        if (val == -1 || val > webWindow.getScreen().getDeviceXDPI()) {
                            return false;
                        }
                        break;

                    case "orientation":
                        final CSSValueImpl cssValue = property.getValue();
                        if (cssValue == null) {
                            LOG.warn("CSSValue is null not supported for feature 'orientation'");
                            return true;
                        }

                        final String orient = cssValue.getCssText();
                        if ("portrait".equals(orient)) {
                            if (webWindow.getInnerWidth() > webWindow.getInnerHeight()) {
                                return false;
                            }
                        }
                        else if ("landscape".equals(orient)) {
                            if (webWindow.getInnerWidth() < webWindow.getInnerHeight()) {
                                return false;
                            }
                        }
                        else {
                            if (LOG.isWarnEnabled()) {
                                LOG.warn("CSSValue '" + property.getValue().getCssText()
                                            + "' not supported for feature 'orientation'.");
                            }
                            return false;
                        }
                        break;

                    default:
                }
            }
            return true;
        }
        else if ("print".equalsIgnoreCase(mediaType)) {
            final Page page = webWindow.getEnclosedPage();
            if (page instanceof SgmlPage sgmlPage) {
                return sgmlPage.isPrinting();
            }
        }
        return false;
    }

    /**
     * Evaluates a media feature in a range context, e.g. {@code (width < 740px)}.
     *
     * @param range the media feature
     * @param webWindow the window
     * @return {@code true} if the value of the window is inside of the range
     */
    private static boolean isActive(final RangeMediaFeature range, final WebWindow webWindow) {
        final String name = StringUtils.toRootLowerCase(range.getName());
        final double value = featureValue(name, webWindow);
        if (value == -1) {
            // like for all other features that are not supported
            return NOT_SUPPORTED_RANGE_FEATURES.contains(name);
        }

        if (range.getLeftOperator() != null) {
            final double left = rangeValue(name, range.getLeftValue(), webWindow);
            if (left == -1 || !range.getLeftOperator().matches(left, value)) {
                return false;
            }
        }
        if (range.getRightOperator() != null) {
            final double right = rangeValue(name, range.getRightValue(), webWindow);
            return right != -1 && range.getRightOperator().matches(value, right);
        }
        return true;
    }

    private static double featureValue(final String name, final WebWindow webWindow) {
        return switch (name) {
            case "width" -> webWindow.getInnerWidth();
            case "height" -> webWindow.getInnerHeight();
            case "device-width" -> webWindow.getScreen().getWidth();
            case "device-height" -> webWindow.getScreen().getHeight();
            case "resolution" -> webWindow.getScreen().getDeviceXDPI();
            default -> -1;
        };
    }

    private static double rangeValue(final String name, final CSSValueImpl value, final WebWindow webWindow) {
        if ("resolution".equals(name)) {
            return resolutionValue(value);
        }
        // zero is the only length without a unit
        if (CSSPrimitiveValueType.CSS_NUMBER == value.getPrimitiveType() && value.getDoubleValue() == 0) {
            return 0;
        }
        return pixelValue(value, webWindow);
    }

    @SuppressWarnings("PMD.UselessParentheses")
    private static double pixelValue(final CSSValueImpl cssValue, final WebWindow webWindow) {
        if (cssValue == null) {
            LOG.warn("CSSValue is null but has to be a 'px', 'em', '%', 'ex', 'ch', "
                    + "'vw', 'vh', 'vmin', 'vmax', 'dvw', 'dvh', 'dvmin', 'dvmax', "
                    + "'lvw', 'lvh', 'lvmin', 'lvmax', 'svw', 'svh', 'svmin', 'svmax', "
                    + "'rem', 'mm', 'cm', 'Q', or 'pt' value.");
            return -1;
        }

        final LexicalUnit.LexicalUnitType luType = cssValue.getLexicalUnitType();
        if (luType != null) {
            final int dpi;

            switch (luType) {
                case PIXEL:
                    return cssValue.getDoubleValue();
                case EM:
                    // hard coded default for the moment 16px = 1 em
                    return 16f * cssValue.getDoubleValue();
                case PERCENTAGE:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case EX:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case CH:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case VW:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case VH:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case VMIN:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case VMAX:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case DVW:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case DVH:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case DVMIN:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case DVMAX:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case LVW:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case LVH:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case LVMIN:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case LVMAX:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case SVW:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case SVH:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case SVMIN:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case SVMAX:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case REM:
                    // hard coded default for the moment 16px = 100%
                    return 0.16f * cssValue.getDoubleValue();
                case MILLIMETER:
                    dpi = webWindow.getScreen().getDeviceXDPI();
                    return (dpi / 25.4f) * cssValue.getDoubleValue();
                case QUARTER:
                    // One quarter of a millimeter. 1Q = 1/40th of 1cm.
                    dpi = webWindow.getScreen().getDeviceXDPI();
                    return ((dpi / 25.4f) * cssValue.getDoubleValue()) / 4d;
                case CENTIMETER:
                    dpi = webWindow.getScreen().getDeviceXDPI();
                    return (dpi / 2.54f) * cssValue.getDoubleValue();
                case POINT:
                    dpi = webWindow.getScreen().getDeviceXDPI();
                    return (dpi / 72f) * cssValue.getDoubleValue();
                case FUNCTION_CALC:
                case FUNCTION_MIN:
                case FUNCTION_MAX:
                case FUNCTION_CLAMP:
                    // hard coded default for the moment 16px = 100%
                    final Double value = CssMathFunctionEvaluator.evaluate(cssValue.getCssText(),
                            webWindow.getWebClient(), () -> 16);
                    if (value != null) {
                        return value;
                    }
                    break;
                default:
                    break;
            }
        }
        if (LOG.isWarnEnabled()) {
            LOG.warn("CSSValue '" + cssValue.getCssText()
                        + "' has to be a 'px', 'em', '%', 'ex', 'ch', "
                        + "'vw', 'vh', 'vmin', 'vmax', 'dvw', 'dvh', 'dvmin', 'dvmax', "
                        + "'lvw', 'lvh', 'lvmin', 'lvmax', 'svw', 'svh', 'svmin', 'svmax', "
                        + "'rem', 'mm', 'cm', 'Q', or 'pt' value.");
        }
        return -1;
    }

    private static double resolutionValue(final CSSValueImpl cssValue) {
        if (cssValue == null) {
            LOG.warn("CSSValue is null but has to be a 'dpi', 'dpcm', or 'dppx' value.");
            return -1;
        }

        if (cssValue.getPrimitiveType() == CSSPrimitiveValueType.CSS_DIMENSION) {
            final String text = cssValue.getCssText();
            if (text.endsWith("dpi")) {
                return cssValue.getDoubleValue();
            }
            if (text.endsWith("dpcm")) {
                return 2.54f * cssValue.getDoubleValue();
            }
            if (text.endsWith("dppx")) {
                return 96 * cssValue.getDoubleValue();
            }
            // 'x' is an alias for 'dppx'
            if (text.endsWith("x")) {
                return 96 * cssValue.getDoubleValue();
            }
        }

        if (LOG.isWarnEnabled()) {
            LOG.warn("CSSValue '" + cssValue.getCssText() + "' has to be a 'dpi', 'dpcm', 'dppx' or 'x' value.");
        }
        return -1;
    }

    /**
     * Modifies the specified style object by adding any style rules which apply to the specified
     * element.
     *
     * @param style the style to modify
     * @param element the element to which style rules must apply in order for them to be added to
     *        the specified style
     * @param pseudoElement a string specifying the pseudo-element to match (maybe {@code null})
     * @param scope the context scope node used for evaluating relative selectors like :scope
     */
    public void modifyIfNecessary(final ComputedCssStyleDeclaration style,
            final DomElement element,
            final String pseudoElement,
            final DomNode scope) {

        final BrowserVersion browser = element.getPage().getWebClient().getBrowserVersion();
        final List<CSSStyleSheetImpl.SelectorEntry> matchingRules =
                selects(getRuleIndex(), browser, element, pseudoElement, scope, false);
        for (final CSSStyleSheetImpl.SelectorEntry entry : matchingRules) {
            style.applyStyle(getDeclarations(entry.getRule().getStyle(), browser, element),
                                entry.getSelector().getSelectorSpecificity());
        }
    }

    private Collection<StyleElement> getDeclarations(final CSSStyleDeclarationImpl declaration,
                final BrowserVersion browserVersion, final DomElement element) {
        if (declarations_ == null) {
            declarations_ = new IdentityHashMap<>();
        }
        CssRuleDeclarations declarations = declarations_.get(declaration);
        if (declarations == null || !declarations.isUpToDate(declaration)) {
            final boolean quirks = element.getPage() instanceof HtmlPage page && page.isQuirksMode();
            declarations = new CssRuleDeclarations(declaration, browserVersion, quirks);
            declarations_.put(declaration, declarations);
        }
        return declarations.getElements();
    }

    private CSSStyleSheetImpl.CSSStyleSheetRuleIndex getRuleIndex() {
        final CSSStyleSheetImpl styleSheet = getWrappedSheet();
        CSSStyleSheetImpl.CSSStyleSheetRuleIndex index = styleSheet.getRuleIndex();

        if (index == null) {
            index = new CSSStyleSheetImpl.CSSStyleSheetRuleIndex();
            final CSSRuleListImpl ruleList = styleSheet.getCssRules();
            index(index, ruleList, new HashSet<>());

            styleSheet.setRuleIndex(index);
            declarations_ = null;
        }
        return index;
    }

    private void index(final CSSStyleSheetImpl.CSSStyleSheetRuleIndex index, final CSSRuleListImpl ruleList,
            final Set<String> alreadyProcessing) {

        for (final AbstractCSSRuleImpl rule : ruleList.getRules()) {
            if (rule instanceof CSSStyleRuleImpl styleRule) {
                final SelectorList selectors = styleRule.getSelectors();
                for (final Selector selector : selectors) {
                    final SimpleSelector simpleSel = selector.getSimpleSelector();
                    if (SelectorType.ELEMENT_NODE_SELECTOR == simpleSel.getSelectorType()) {
                        final ElementSelector es = (ElementSelector) simpleSel;
                        boolean wasClass = false;
                        final List<Condition> conds = es.getConditions();
                        if (conds != null && conds.size() == 1) {
                            final Condition c = conds.get(0);
                            if (ConditionType.CLASS_CONDITION == c.getConditionType()) {
                                index.addClassSelector(es, c.getValue(), selector, styleRule);
                                wasClass = true;
                            }
                        }
                        if (!wasClass) {
                            index.addElementSelector(es, selector, styleRule);
                        }
                    }
                    else {
                        index.addOtherSelector(selector, styleRule);
                    }
                }
            }
            else if (rule instanceof CSSImportRuleImpl importRule) {

                final CssStyleSheet sheet = getImportedStyleSheet(importRule);

                if (!alreadyProcessing.contains(sheet.getUri())) {
                    final CSSRuleListImpl sheetRuleList = sheet.getWrappedSheet().getCssRules();
                    alreadyProcessing.add(sheet.getUri());

                    final MediaListImpl mediaList = importRule.getMedia();
                    if (mediaList.getLength() == 0 && index.getMediaList().getLength() == 0) {
                        index(index, sheetRuleList, alreadyProcessing);
                    }
                    else {
                        index(index.addMedia(mediaList), sheetRuleList, alreadyProcessing);
                    }
                }
            }
            else if (rule instanceof CSSMediaRuleImpl mediaRule) {
                final MediaListImpl mediaList = mediaRule.getMediaList();
                if (mediaList.getLength() == 0 && index.getMediaList().getLength() == 0) {
                    index(index, mediaRule.getCssRules(), alreadyProcessing);
                }
                else {
                    index(index.addMedia(mediaList), mediaRule.getCssRules(), alreadyProcessing);
                }
            }
        }
    }

    private List<CSSStyleSheetImpl.SelectorEntry> selects(
                            final CSSStyleSheetImpl.CSSStyleSheetRuleIndex index,
                            final BrowserVersion browserVersion,
                            final DomElement element,
                            final String pseudoElement,
                            final DomNode scope,
                            final boolean fromQuerySelectorAll) {

        final List<CSSStyleSheetImpl.SelectorEntry> matchingRules = new ArrayList<>();

        if (isActive(index.getMediaList(), element.getPage().getEnclosingWindow())) {
            final String elementName = element.getLowercaseName();
            final String[] classes = StringUtils.splitAtJavaWhitespace(
                                                            element.getAttributeDirect("class"));
            final Iterator<CSSStyleSheetImpl.SelectorEntry> iter =
                    index.getSelectorEntriesIteratorFor(elementName, classes);

            CSSStyleSheetImpl.SelectorEntry entry = iter.next();
            while (null != entry) {
                if (selects(browserVersion, element, entry.getSelector(),
                            pseudoElement, scope, fromQuerySelectorAll, false)) {
                    matchingRules.add(entry);
                }
                entry = iter.next();
            }

            for (final CSSStyleSheetImpl.CSSStyleSheetRuleIndex child : index.getChildren()) {
                matchingRules.addAll(selects(child, browserVersion,
                                                    element, pseudoElement, scope, fromQuerySelectorAll));
            }
        }

        return matchingRules;
    }
}
