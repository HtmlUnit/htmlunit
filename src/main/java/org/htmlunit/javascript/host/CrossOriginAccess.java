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
package org.htmlunit.javascript.host;

import java.util.Set;

import org.htmlunit.DocumentOrigin;
import org.htmlunit.Page;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.ACallFrame;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.RhinoException;
import org.htmlunit.corejs.javascript.TopLevel;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.FrameWindow;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.dom.Document;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * The access checks for objects of other windows (realms). Like in the browsers, the window of the
 * running script (the current realm) has full access to the {@link Window} and the {@link Location}
 * of another window only if their documents are same origin-domain; otherwise only some members
 * (e.g. {@code postMessage()}, {@code location}, {@code close()}) are accessible, everything else
 * throws a SecurityError.
 *
 * <p>The window of the running script is the window of the function currently executed by the
 * interpreter; if no script is running (calls from Java) there are no restrictions.</p>
 *
 * @author Ronald Brill
 * @see <a href="https://html.spec.whatwg.org/multipage/nav-history-apis.html#cross-origin-objects">
 *     HTML Living Standard - Cross-origin objects</a>
 */
public final class CrossOriginAccess {

    /** CrossOriginProperties(Window), the members readable for every window. */
    private static final Set<String> WINDOW_READABLE = Set.of("blur", "close", "closed", "focus", "frames",
            "length", "location", "opener", "parent", "postMessage", "self", "top", "window");

    /** The only member of a cross-origin window that can be set. */
    private static final String WINDOW_WRITABLE = "location";

    /** CrossOriginProperties(Location), the method callable for every location. */
    private static final String LOCATION_READABLE = "replace";

    /** The only member of a cross-origin location that can be set. */
    private static final String LOCATION_WRITABLE = "href";

    /** Cross-origin objects are no thenables, 'then' is undefined. */
    private static final String THEN = "then";

    private CrossOriginAccess() {
        // util class
    }

    /**
     * Returns the window of the running script (the current realm).
     *
     * @return the window or {@code null} if no script of a window is running
     */
    public static Window getCurrentWindow() {
        final Context cx = Context.getCurrentContext();
        if (cx == null) {
            return null;
        }
        final ACallFrame<?, ?> frame = cx.lastInterpreterFrame;
        if (frame == null) {
            return null;
        }

        VarScope scope = frame.scope;
        while (scope != null) {
            if (scope instanceof TopLevel topLevel) {
                return topLevel.getGlobalThis() instanceof Window window ? window : null;
            }
            scope = scope.getParentScope();
        }
        return null;
    }

    /**
     * Returns whether the documents of the given windows are same origin-domain; the origin of a
     * document is opaque for sandboxed documents without 'allow-same-origin' and the origin of
     * the creator for about:blank and about:srcdoc documents. Documents of the same origin are
     * also same origin-domain if only one of them has set {@code document.domain}.
     *
     * @param accessing the window accessing
     * @param target the window accessed
     * @return true if the access is allowed
     */
    public static boolean isSameOriginDomain(final Window accessing, final Window target) {
        if (accessing == target) {
            return true;
        }

        final Page accessingPage = getPage(accessing);
        final Page targetPage = getPage(target);
        if (accessingPage == null || targetPage == null || accessingPage == targetPage) {
            // window not (yet) initialized
            return true;
        }

        final DocumentOrigin accessingOrigin = DocumentOrigin.of(accessingPage);
        final DocumentOrigin targetOrigin = DocumentOrigin.of(targetPage);
        if (accessingOrigin.isSameOrigin(targetOrigin)) {
            return true;
        }
        if (accessingOrigin.isOpaque() || targetOrigin.isOpaque()) {
            return false;
        }

        // both documents have set document.domain to the same value
        final HtmlPage accessingOriginPage = getOriginPage(accessingPage);
        final HtmlPage targetOriginPage = getOriginPage(targetPage);
        if (accessingOriginPage == null || targetOriginPage == null
                || !accessingOriginPage.getUrl().getProtocol().equals(targetOriginPage.getUrl().getProtocol())) {
            return false;
        }
        final String domain = getExplicitDomain(accessingOriginPage);
        return domain != null && domain.equals(getExplicitDomain(targetOriginPage));
    }

    /**
     * Returns whether the {@code javascript:} url of a navigation may be run in the document of
     * the given window. Like in the browsers the initiator of the navigation has to be same
     * origin-domain with the document of the navigated window; otherwise the navigation is aborted
     * and the document is left untouched (the {@link org.htmlunit.IncorrectnessListener} is notified).
     *
     * @param initiator the window starting the navigation: the window of the page of the link, form, or frame
     *        element or the window of the running script (see {@link #getCurrentWindow()});
     *        if this is no {@link Window} (a navigation started from Java) the script is run
     * @param targetWindow the window to be navigated
     * @param url the {@code javascript:} url
     * @param origin the object reported to the {@link org.htmlunit.IncorrectnessListener}
     * @return true if the script may be run
     * @see <a href="https://html.spec.whatwg.org/multipage/browsing-the-web.html#navigate-to-a-javascript:-url">
     *     HTML Living Standard - navigate to a javascript: URL</a>
     */
    public static boolean allowsJavaScriptUrl(final Object initiator, final WebWindow targetWindow,
            final String url, final Object origin) {
        final Object target = targetWindow.getScriptableObject();
        if (!(initiator instanceof Window initiatorWindow) || !(target instanceof Window window)
                || isSameOriginDomain(initiatorWindow, window)) {
            return true;
        }
        targetWindow.getWebClient().getIncorrectnessListener().notify(
                "Unsafe attempt to run the javascript: url '" + url + "' in a document of another origin.", origin);
        return false;
    }

    /**
     * Returns the window of the running script if the given window is accessed by a script of
     * a window that is not same origin-domain.
     *
     * @param target the window accessed
     * @return the window of the running script or {@code null} if the access is not cross-origin
     */
    private static Window getCrossOriginAccessor(final Window target) {
        final Window current = getCurrentWindow();
        if (current == null || current == target || isSameOriginDomain(current, target)) {
            return null;
        }
        return current;
    }

    /**
     * Returns whether the window of the running script is allowed to access the given window;
     * if no script is running the given default window is used as accessing window.
     *
     * @param target the window accessed
     * @param defaultAccessing the accessing window if no script is running
     * @return true if same origin-domain
     */
    public static boolean isAccessAllowed(final Window target, final Window defaultAccessing) {
        Window current = getCurrentWindow();
        if (current == null) {
            current = defaultAccessing;
        }
        return current == null || isSameOriginDomain(current, target);
    }

    /**
     * Checks reading a property of a window.
     *
     * @param target the window
     * @param name the name of the property
     * @return {@code true} if the property is readable, {@code false} if the value is {@code undefined}
     *         ('then' of a cross-origin window)
     * @throws RhinoException (SecurityError) if not allowed
     */
    static boolean checkWindowRead(final Window target, final String name) {
        if (WINDOW_READABLE.contains(name)) {
            return true;
        }
        final Window accessor = getCrossOriginAccessor(target);
        if (accessor == null) {
            return true;
        }
        if (THEN.equals(name)) {
            return false;
        }
        // the names of the child windows (frames) are accessible
        if (isChildWindowName(target, name)) {
            return true;
        }
        throw securityError(accessor, "Failed to read a named property '" + name + "' from 'Window'");
    }

    /**
     * Checks setting a property of a window.
     *
     * @param target the window
     * @param name the name of the property
     * @throws RhinoException (SecurityError) if not allowed
     */
    static void checkWindowWrite(final Window target, final String name) {
        if (WINDOW_WRITABLE.equals(name)) {
            return;
        }
        final Window accessor = getCrossOriginAccessor(target);
        if (accessor != null) {
            throw securityError(accessor, "Failed to set a named property '" + name + "' on 'Window'");
        }
    }

    /**
     * Checks reading a property of a location.
     *
     * @param window the window of the location
     * @param name the name of the property
     * @return {@code true} if the property is readable, {@code false} if the value is {@code undefined}
     *         ('then' of a cross-origin location)
     * @throws RhinoException (SecurityError) if not allowed
     */
    static boolean checkLocationRead(final Window window, final String name) {
        if (window == null || LOCATION_READABLE.equals(name)) {
            return true;
        }
        final Window accessor = getCrossOriginAccessor(window);
        if (accessor == null) {
            return true;
        }
        if (THEN.equals(name)) {
            return false;
        }
        throw securityError(accessor, "Failed to read a named property '" + name + "' from 'Location'");
    }

    /**
     * Checks the existence check ('in', [[HasProperty]]) of a property of a location; the
     * properties that can be read or set are visible.
     *
     * @param window the window of the location
     * @param name the name of the property
     * @throws RhinoException (SecurityError) if not allowed
     */
    static void checkLocationHas(final Window window, final String name) {
        if (LOCATION_WRITABLE.equals(name)) {
            return;
        }
        checkLocationRead(window, name);
    }

    /**
     * Checks setting a property of a location.
     *
     * @param window the window of the location
     * @param name the name of the property
     * @throws RhinoException (SecurityError) if not allowed
     */
    static void checkLocationWrite(final Window window, final String name) {
        if (window == null || LOCATION_WRITABLE.equals(name)) {
            return;
        }
        final Window accessor = getCrossOriginAccessor(window);
        if (accessor != null) {
            throw securityError(accessor, "Failed to set a named property '" + name + "' on 'Location'");
        }
    }

    private static boolean isChildWindowName(final Window target, final String name) {
        if (getPage(target) instanceof HtmlPage page) {
            for (final FrameWindow frameWindow : page.getFrames()) {
                if (name.equals(frameWindow.getName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static RhinoException securityError(final Window accessor, final String message) {
        final Page page = getPage(accessor);
        final String origin = DocumentOrigin.of(page).serialize();
        return JavaScriptEngine.asJavaScriptException(accessor,
                message + ": Blocked a frame with origin \"" + origin + "\" from accessing a cross-origin frame.",
                DOMException.SECURITY_ERR);
    }

    /**
     * Returns the page of the document of the given window; this is not the page currently shown
     * in the web window if the window object belongs to a document already replaced.
     */
    private static Page getPage(final Window window) {
        final Document document = window.getDocument();
        if (document != null && document.getDomNodeOrNull() instanceof Page page) {
            return page;
        }
        return null;
    }

    private static HtmlPage getOriginPage(final Page page) {
        if (page instanceof HtmlPage htmlPage) {
            return htmlPage.getOriginPage();
        }
        return null;
    }

    private static String getExplicitDomain(final HtmlPage page) {
        if (page.getScriptableObject() instanceof Document document) {
            return document.getExplicitDomain();
        }
        return null;
    }
}
