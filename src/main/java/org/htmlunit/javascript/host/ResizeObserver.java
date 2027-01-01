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
package org.htmlunit.javascript.host;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.htmlunit.Page;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.css.ComputedCssStyleDeclaration;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlCanvas;
import org.htmlunit.html.HtmlEmbed;
import org.htmlunit.html.HtmlImage;
import org.htmlunit.html.HtmlInlineFrame;
import org.htmlunit.html.HtmlMedia;
import org.htmlunit.html.HtmlObject;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.background.BackgroundJavaScriptFactory;
import org.htmlunit.javascript.background.JavaScriptJob;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.host.dom.DOMRectReadOnly;

/**
 * A JavaScript object for {@code ResizeObserver}.
 *
 * <p>There is no rendering in HtmlUnit; the sizes are checked only once after a call of
 * {@link #observe(Object, Object)}. This reports the new target and all other targets with a different size.
 * If the size is changed later, this is not reported until another element is observed.</p>
 *
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/ResizeObserver">MDN Documentation</a>
 * @see <a href="https://drafts.csswg.org/resize-observer/">Resize Observer</a>
 */
@JsxClass
public class ResizeObserver extends HtmlUnitScriptable {

    private static final String CONTENT_BOX = "content-box";
    private static final String BORDER_BOX = "border-box";
    private static final String DEVICE_PIXEL_CONTENT_BOX = "device-pixel-content-box";

    private Function callback_;
    /** The observed elements in the order of the calls of observe(). */
    private final Map<Element, Observation> observations_ = new LinkedHashMap<>();
    private boolean checkPending_;

    /**
     * An observed element with the last reported size.
     */
    private static final class Observation {
        private final String box_;
        private boolean reported_;
        private double width_;
        private double height_;

        Observation(final String box) {
            box_ = box;
        }

        /**
         * Stores the size.
         *
         * @param sizes the current sizes
         * @return {@code true} if this size is not already reported
         */
        boolean update(final Sizes sizes) {
            final double width = BORDER_BOX.equals(box_) ? sizes.borderWidth() : sizes.width();
            final double height = BORDER_BOX.equals(box_) ? sizes.borderHeight() : sizes.height();
            if (reported_ && width == width_ && height == height_) {
                return false;
            }
            reported_ = true;
            width_ = width;
            height_ = height;
            return true;
        }
    }

    /**
     * The sizes of an element.
     *
     * @param left the left padding
     * @param top the top padding
     * @param width the width of the content box
     * @param height the height of the content box
     * @param borderWidth the width of the border box
     * @param borderHeight the height of the border box
     */
    private record Sizes(double left, double top, double width, double height,
                            double borderWidth, double borderHeight) {
        private static final Sizes EMPTY = new Sizes(0, 0, 0, 0, 0, 0);
    }

    /**
     * JavaScript constructor.
     *
     * @param callback the function called with the changed sizes
     */
    @JsxConstructor(requiredArguments = 1)
    public void jsConstructor(final Object callback) {
        if (!(callback instanceof Function function)) {
            throw JavaScriptEngine.typeError(
                    "Failed to construct 'ResizeObserver': parameter 1 is not of type 'Function'.");
        }
        callback_ = function;
    }

    /**
     * Starts observing the element.
     *
     * @param target the element
     * @param options the options; the property {@code box} is the box to observe ({@code content-box},
     *        {@code border-box}, or {@code device-pixel-content-box})
     */
    @JsxFunction(length = 1)
    public void observe(final Object target, final Object options) {
        final Element element = toElement(target, "observe");
        final String box = toBox(options);

        final Observation current = observations_.get(element);
        if (current != null) {
            if (current.box_.equals(box)) {
                return;
            }
            // the element is now the last one
            observations_.remove(element);
        }
        observations_.put(element, new Observation(box));
        scheduleCheck();
    }

    /**
     * Stops observing the element.
     *
     * @param target the element
     */
    @JsxFunction
    public void unobserve(final Object target) {
        observations_.remove(toElement(target, "unobserve"));
    }

    /**
     * Stops observing all elements.
     */
    @JsxFunction
    public void disconnect() {
        observations_.clear();
    }

    private static Element toElement(final Object target, final String functionName) {
        if (target instanceof Element element) {
            return element;
        }
        throw JavaScriptEngine.typeError("Failed to execute '" + functionName
                + "' on 'ResizeObserver': parameter 1 is not of type 'Element'.");
    }

    private static String toBox(final Object options) {
        if (options instanceof Scriptable scriptable) {
            final Object value = ScriptableObject.getProperty(scriptable, "box");
            if (value != Scriptable.NOT_FOUND && !JavaScriptEngine.isUndefined(value)) {
                final String box = JavaScriptEngine.toString(value);
                if (!CONTENT_BOX.equals(box) && !BORDER_BOX.equals(box) && !DEVICE_PIXEL_CONTENT_BOX.equals(box)) {
                    throw JavaScriptEngine.typeError("Failed to execute 'observe' on 'ResizeObserver': "
                            + "The provided value '" + box
                            + "' is not a valid enum value of type ResizeObserverBoxOptions.");
                }
                return box;
            }
        }
        else if (options != null && !JavaScriptEngine.isUndefined(options)) {
            throw JavaScriptEngine.typeError("Failed to execute 'observe' on 'ResizeObserver': "
                    + "The provided value is not of type 'ResizeObserverOptions'.");
        }
        return CONTENT_BOX;
    }

    /**
     * The browsers check the sizes when the page is rendered; this is always after the current script.
     */
    private void scheduleCheck() {
        if (checkPending_) {
            return;
        }

        checkPending_ = true;
        final WebWindow webWindow = getWindow().getWebWindow();
        final Page page = webWindow.getEnclosedPage();
        final JavaScriptJob job = BackgroundJavaScriptFactory.theFactory().createJavaScriptJob(0, null,
            () -> {
                if (webWindow.getWebClient().getJavaScriptEngine() instanceof JavaScriptEngine engine
                        && page instanceof HtmlPage htmlPage) {
                    final List<Object> entries;
                    // not in the middle of a running script
                    synchronized (htmlPage.getScriptLock()) {
                        checkPending_ = false;
                        entries = collectEntries();
                    }
                    if (!entries.isEmpty()) {
                        engine.callFunction(htmlPage, callback_, callback_.getDeclarationScope(), this,
                                new Object[] {JavaScriptEngine.newArray(getParentScope(), entries.toArray()), this});
                    }
                }
            });
        webWindow.getJobManager().addJob(job, page);
    }

    /**
     * Checks the sizes of all observed elements.
     *
     * @return the entries for the elements with a size not reported so far
     */
    private List<Object> collectEntries() {
        final List<Object> entries = new ArrayList<>();
        for (final Map.Entry<Element, Observation> observed : observations_.entrySet()) {
            final Sizes sizes = getSizes(observed.getKey());
            if (observed.getValue().update(sizes)) {
                entries.add(createEntry(observed.getKey(), sizes));
            }
        }
        return entries;
    }

    private ResizeObserverEntry createEntry(final Element target, final Sizes sizes) {
        final int ratio = getWindow().getDevicePixelRatio();
        return initHostObject(new ResizeObserverEntry(target,
                initHostObject(new DOMRectReadOnly(sizes.left(), sizes.top(), sizes.width(), sizes.height())),
                createSize(sizes.borderWidth(), sizes.borderHeight()),
                createSize(sizes.width(), sizes.height()),
                createSize(sizes.width() * ratio, sizes.height() * ratio)));
    }

    private Scriptable createSize(final double width, final double height) {
        final ResizeObserverSize size = initHostObject(new ResizeObserverSize(width, height));
        return JavaScriptEngine.newFrozenArray(getParentScope(), new Object[] {size});
    }

    private Sizes getSizes(final Element element) {
        final DomElement domElement = element.getDomNodeOrDie();
        if (!domElement.isAttachedToPage()) {
            return Sizes.EMPTY;
        }

        final WebWindow webWindow = getWindow().getWebWindow();
        for (DomNode node = domElement; node instanceof DomElement e; node = node.getParentNode()) {
            if ("none".equals(webWindow.getComputedStyle(e, null).getDisplay())) {
                return Sizes.EMPTY;
            }
        }

        final ComputedCssStyleDeclaration style = webWindow.getComputedStyle(domElement, null);
        if ("inline".equals(style.getDisplay()) && !isReplacedElement(domElement)) {
            return Sizes.EMPTY;
        }

        return new Sizes(style.getPaddingLeftValue(), style.getPaddingTopValue(),
                style.getCalculatedWidth(false, false), style.getCalculatedHeight(false, false),
                style.getCalculatedWidth(true, true), style.getCalculatedHeight(true, true));
    }

    private static boolean isReplacedElement(final DomElement element) {
        return element instanceof HtmlImage || element instanceof HtmlCanvas || element instanceof HtmlInlineFrame
                || element instanceof HtmlMedia || element instanceof HtmlObject || element instanceof HtmlEmbed;
    }
}
