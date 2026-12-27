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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * Removes everything not part of the default configuration of the HTML Sanitizer API: comments, processing
 * instructions, all elements not listed here (including the content), all attributes not listed here, and
 * links with a {@code javascript:} url.
 *
 * @see <a href="https://wicg.github.io/sanitizer-api/#built-in-safe-default-configuration">
 *     HTML Sanitizer API - Built-in Safe Default Configuration</a>
 *
 * @author Ronald Brill
 */
public final class HtmlSanitizer {

    private static final String MATH = "math";

    // the names of the elements, optional followed by a colon and the names of the attributes
    private static final Map<String, Set<String>> HTML_ELEMENTS = parse(
            "a:href,hreflang,type abbr address article aside b bdi bdo blockquote:cite body br caption cite "
            + "code col:span colgroup:span data:value dd del:cite,datetime dfn div dl dt em figcaption figure "
            + "footer h1 h2 h3 h4 h5 h6 head header hgroup hr html i ins:cite,datetime kbd li:value main mark "
            + "menu nav ol:reversed,start,type p pre q rp rt ruby s samp search section small span strong sub sup "
            + "table tbody td:colspan,headers,rowspan tfoot th:abbr,colspan,headers,rowspan,scope thead "
            + "time:datetime title tr u ul var wbr");

    private static final Map<String, Set<String>> SVG_ELEMENTS = parse(
            "a:href,hreflang,type circle:cx,cy,pathLength,r defs desc ellipse:cx,cy,pathLength,rx,ry "
            + "foreignObject:height,width,x,y g line:pathLength,x1,x2,y1,y2 "
            + "marker:markerHeight,markerUnits,markerWidth,orient,preserveAspectRatio,refX,refY,viewBox metadata "
            + "path:d,pathLength polygon:pathLength,points polyline:pathLength,points "
            + "rect:height,pathLength,rx,ry,width,x,y svg:height,preserveAspectRatio,viewBox,width,x,y "
            + "text:dx,dy,lengthAdjust,rotate,textLength,x,y "
            + "textPath:lengthAdjust,method,path,side,spacing,startOffset,textLength title "
            + "tspan:dx,dy,lengthAdjust,rotate,textLength,x,y");

    private static final Map<String, Set<String>> MATHML_ELEMENTS = parse(
            "math merror mfrac mi mmultiscripts mn "
            + "mo:fence,form,largeop,lspace,maxsize,minsize,movablelimits,rspace,separator,stretchy,symmetric "
            + "mover:accent mpadded:depth,height,lspace,voffset,width mphantom mprescripts mroot mrow ms "
            + "mspace:depth,height,width msqrt mstyle msub msubsup msup mtable mtd:columnspan,rowspan mtext mtr "
            + "munder:accentunder munderover:accent,accentunder semantics");

    // the attributes supported by all elements
    private static final Set<String> GLOBAL_ATTRIBUTES = Set.of((
            "alignment-baseline baseline-shift clip-path clip-rule color color-interpolation cursor dir "
            + "direction display displaystyle dominant-baseline fill fill-opacity fill-rule font-family font-size "
            + "font-size-adjust font-stretch font-style font-variant font-weight lang letter-spacing marker-end "
            + "marker-mid marker-start mathbackground mathcolor mathsize opacity paint-order pointer-events "
            + "scriptlevel shape-rendering stop-color stop-opacity stroke stroke-dasharray stroke-dashoffset "
            + "stroke-linecap stroke-linejoin stroke-miterlimit stroke-opacity stroke-width text-anchor "
            + "text-decoration text-overflow text-rendering title transform transform-origin unicode-bidi "
            + "vector-effect visibility white-space word-spacing writing-mode").split(" "));

    /**
     * Utility class, hide constructor.
     */
    private HtmlSanitizer() {
        // utility class
    }

    /**
     * Parses the definition of the elements; all names are converted to lower case because
     * the parser does this also for the attributes of svg elements.
     *
     * @param definition the definition
     * @return the names of the attributes for every element
     */
    private static Map<String, Set<String>> parse(final String definition) {
        final Map<String, Set<String>> result = new HashMap<>();
        for (final String element : definition.toLowerCase(Locale.ROOT).split(" ")) {
            final String[] parts = element.split(":");
            result.put(parts[0], parts.length == 1 ? Set.of() : new HashSet<>(List.of(parts[1].split(","))));
        }
        return result;
    }

    /**
     * Sanitizes all descendants of the given node.
     *
     * @param node the node, e.g. a page
     */
    public static void sanitize(final DomNode node) {
        sanitize(node, false);
    }

    private static void sanitize(final DomNode node, final boolean insideMath) {
        DomNode next = node.getFirstChild();
        while (next != null) {
            final DomNode child = next;
            next = child.getNextSibling();

            if (child instanceof DomElement element) {
                final String name = element.getLocalName().toLowerCase(Locale.ROOT);
                // the parser does not support the MathML namespace
                final boolean math = insideMath || MATH.equals(name);
                final Set<String> attributes = getElements(element, math).get(name);
                if (attributes == null) {
                    element.remove();
                }
                else {
                    sanitizeAttributes(element, attributes);
                    sanitize(element, math);
                }
            }
            else if (child instanceof DomComment || child instanceof DomProcessingInstruction) {
                child.remove();
            }
        }
    }

    private static Map<String, Set<String>> getElements(final DomElement element, final boolean math) {
        if (Html.SVG_NAMESPACE.equals(element.getNamespaceURI())) {
            return SVG_ELEMENTS;
        }
        return math ? MATHML_ELEMENTS : HTML_ELEMENTS;
    }

    private static void sanitizeAttributes(final DomElement element, final Set<String> allowed) {
        for (final DomAttr attribute : new ArrayList<>(element.getAttributesMap().values())) {
            final String name = attribute.getName().toLowerCase(Locale.ROOT);
            if (attribute.getNamespaceURI() != null
                    || !GLOBAL_ATTRIBUTES.contains(name) && !allowed.contains(name)
                    || "href".equals(name) && isJavaScriptUrl(attribute.getValue())) {
                element.removeAttribute(attribute.getName());
            }
        }
    }

    /**
     * Returns whether the url starts with {@code javascript:}; like the url parser of the browsers this
     * ignores leading control characters and spaces, and all tabs and line breaks.
     *
     * @param url the url
     * @return {@code true} if this is a javascript url
     */
    private static boolean isJavaScriptUrl(final String url) {
        int start = 0;
        while (start < url.length() && url.charAt(start) <= ' ') {
            start++;
        }
        return url.substring(start).replaceAll("[\\t\\n\\r]", "").toLowerCase(Locale.ROOT)
                    .startsWith("javascript:");
    }
}
