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
package org.htmlunit.xml;

import java.io.Serializable;
import java.util.Locale;

import org.htmlunit.SgmlPage;
import org.htmlunit.html.DomDocumentType;
import org.htmlunit.util.StringUtils;
import org.w3c.dom.DOMException;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Node;

/**
 * The {@link DOMImplementation} of a page.
 *
 * @author Ronald Brill
 */
public class DomImplementation implements DOMImplementation, Serializable {

    private final SgmlPage page_;

    /**
     * Creates an instance.
     * @param page the page this implementation is from
     */
    public DomImplementation(final SgmlPage page) {
        super();
        page_ = page;
    }

    /**
     * Returns whether the feature is supported. These are 'Core' (2.0 and 3.0) and 'XML' (1.0, 2.0 and 3.0).
     *
     * @param feature the name of the feature (case-insensitive), a leading '+' is ignored
     * @param version the version; {@code null} or an empty string for any version
     * @return {@code true} if the feature is supported
     */
    public static boolean isFeatureSupported(final String feature, final String version) {
        if (feature == null) {
            return false;
        }

        final boolean anyVersion = StringUtils.isEmptyOrNull(version);
        final boolean version2Or3 = "2.0".equals(version) || "3.0".equals(version);
        final String name = feature.startsWith("+") ? feature.substring(1) : feature;
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "core" -> anyVersion || version2Or3;
            case "xml" -> anyVersion || version2Or3 || "1.0".equals(version);
            default -> false;
        };
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasFeature(final String feature, final String version) {
        return isFeatureSupported(feature, version);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object getFeature(final String feature, final String version) {
        return isFeatureSupported(feature, version) ? this : null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DocumentType createDocumentType(final String qualifiedName, final String publicId,
            final String systemId) throws DOMException {
        if (StringUtils.isEmptyOrNull(qualifiedName)
                || qualifiedName.indexOf('>') != -1
                || qualifiedName.chars().anyMatch(Character::isWhitespace)) {
            throw new DOMException(DOMException.INVALID_CHARACTER_ERR,
                    "createDocumentType: invalid name '" + qualifiedName + "'");
        }
        return new DomDocumentType(page_, qualifiedName, publicId, systemId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public XmlPage createDocument(final String namespaceURI, final String qualifiedName, final DocumentType doctype)
            throws DOMException {
        final DomDocumentType domDoctype;
        if (doctype == null) {
            domDoctype = null;
        }
        else if (doctype instanceof DomDocumentType type && type.getParentNode() == null) {
            domDoctype = type;
        }
        else {
            throw new DOMException(DOMException.WRONG_DOCUMENT_ERR,
                    "createDocument: the document type is already used or from a different implementation.");
        }

        final boolean noName = StringUtils.isEmptyOrNull(qualifiedName);
        if (noName && !StringUtils.isEmptyOrNull(namespaceURI)) {
            throw new DOMException(DOMException.NAMESPACE_ERR, "createDocument: namespace without a name.");
        }

        final XmlPage page = new XmlPage((Node) null, page_.getEnclosingWindow());
        // done first, this checks the namespace also
        final Node root = noName ? null : page.createRootElement(namespaceURI, qualifiedName);
        if (domDoctype != null) {
            domDoctype.processImportTree(page);
            page.appendChild(domDoctype);
            page.setDocumentType(domDoctype);
        }
        if (root != null) {
            page.appendChild(root);
        }
        return page;
    }
}
