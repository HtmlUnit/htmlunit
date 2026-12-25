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
package org.htmlunit.javascript.host.html;

import static org.htmlunit.BrowserVersionFeatures.JS_CANVAS_DATA_URL_CHROME_PNG;
import static org.htmlunit.BrowserVersionFeatures.JS_CANVAS_RESIZE_RESETS_ORIGIN_CLEAN;

import org.htmlunit.html.HtmlCanvas;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.canvas.CanvasRenderingContext2D;
import org.htmlunit.javascript.host.dom.DOMException;

/**
 * The JavaScript object {@code HTMLCanvasElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Frank Danek
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLCanvasElement">MDN Documentation</a>
 */
@JsxClass(domClass = HtmlCanvas.class)
public class HTMLCanvasElement extends HTMLElement {

    private CanvasRenderingContext2D context2d_;
    // false as soon as cross-origin data was drawn into the canvas; see resetBitmap()
    private boolean originClean_ = true;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Returns the {@code width} property.
     * @return the {@code width} property
     */
    @JsxGetter
    public int getWidth() {
        final String value = getDomNodeOrDie().getAttributeDirect("width");
        final Integer intValue = getValue(value);
        if (intValue != null) {
            return intValue;
        }
        return 300;
    }

    /**
     * Parses the value of a dimension attribute.
     * @param value the attribute value
     * @return the parsed value or null if there is no valid value (in the range 0 - 2147483647)
     *
     * @see <a href=
     *     "https://html.spec.whatwg.org/multipage/common-microsyntaxes.html#rules-for-parsing-non-negative-integers">
     *     HTML Living Standard - Rules for parsing non-negative integers</a>
     */
    static Integer getValue(final String value) {
        final int length = value.length();
        int index = 0;
        while (index < length && " \t\n\f\r".indexOf(value.charAt(index)) != -1) {
            index++;
        }

        boolean negative = false;
        if (index < length && (value.charAt(index) == '-' || value.charAt(index) == '+')) {
            negative = value.charAt(index) == '-';
            index++;
        }

        final int start = index;
        long result = 0;
        while (index < length && value.charAt(index) >= '0' && value.charAt(index) <= '9') {
            result = result * 10 + value.charAt(index) - '0';
            if (result > Integer.MAX_VALUE) {
                return null;
            }
            index++;
        }

        if (index == start || negative && result != 0) {
            return null;
        }
        return (int) result;
    }

    /**
     * Sets the {@code width} property.
     * @param width the {@code width} property value
     */
    @JsxSetter
    public void setWidth(final int width) {
        // values greater than 2147483647 are negative here
        getDomNodeOrDie().setAttribute("width", Integer.toString(width < 0 ? 300 : width));
    }

    /**
     * Returns the {@code height} property.
     * @return the {@code height} property
     */
    @JsxGetter
    public int getHeight() {
        final String value = getDomNodeOrDie().getAttributeDirect("height");
        final Integer intValue = getValue(value);
        if (intValue != null) {
            return intValue;
        }
        return 150;
    }

    /**
     * Sets the {@code height} property.
     * @param height the {@code height} property value
     */
    @JsxSetter
    public void setHeight(final int height) {
        // values greater than 2147483647 are negative here
        getDomNodeOrDie().setAttribute("height", Integer.toString(height < 0 ? 150 : height));
    }

    /**
     * Resets the bitmap after the width or height attribute was set (also to the current value).
     * Like the browsers, the bitmap is cleared and the drawing state of the context is reset.
     * <p>Chrome and Edge reset the origin-clean flag also; there is no cross-origin content
     * left. Firefox keeps the flag. Resetting the flag without clearing the bitmap would make
     * the old (cross-origin) content readable again, therefore both are done here.</p>
     */
    public void resetBitmap() {
        if (context2d_ != null) {
            context2d_.resetBitmap();
        }
        if (getBrowserVersion().hasFeature(JS_CANVAS_RESIZE_RESETS_ORIGIN_CLEAN)) {
            originClean_ = true;
        }
    }

    /**
     * Gets the context.
     * @param contextId the context id
     * @return an object that exposes an API for drawing on the canvas,
     *         or null if the given context ID is not supported
     */
    @JsxFunction
    public HtmlUnitScriptable getContext(final String contextId) {
        if ("2d".equals(contextId)) {
            if (context2d_ == null) {
                final CanvasRenderingContext2D context = initHostObject(new CanvasRenderingContext2D(this));
                context2d_ = context;
            }
            return context2d_;
        }
        return null;
    }

    /**
     * Returns the 2d rendering context of this canvas.
     * @return the context or {@code null} if no 2d context was requested so far
     */
    public CanvasRenderingContext2D getRenderingContext2D() {
        return context2d_;
    }

    /**
     * Returns the origin-clean flag of the canvas. The flag is set to false if cross-origin
     * data (e.g. an image of another origin) is drawn into the canvas; the content of such
     * a canvas can't be read back by script.
     *
     * @return the origin-clean flag
     * @see <a href="https://html.spec.whatwg.org/multipage/canvas.html#security-with-canvas-elements">
     *     HTML Living Standard - Security with canvas elements</a>
     */
    public boolean isOriginClean() {
        return originClean_;
    }

    /**
     * Sets the origin-clean flag of the canvas to false (cross-origin data was drawn into
     * the canvas). Depending on the browser, setting the size of the canvas resets the
     * flag (see {@link #resetBitmap()}).
     */
    public void setOriginCleanFalse() {
        originClean_ = false;
    }

    /**
     * Gets the data: URL representation of the canvas element.
     * Here we return an empty image.
     * @param type the type (optional)
     * @return the data URL
     */
    @JsxFunction
    public String toDataURL(final Object type) {
        if (!originClean_) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "Failed to execute 'toDataURL' on 'HTMLCanvasElement': Tainted canvases may not be exported.",
                    DOMException.SECURITY_ERR);
        }

        if (context2d_ != null) {
            final String typeInUse;
            if (JavaScriptEngine.isUndefined(type)) {
                typeInUse = null;
            }
            else {
                typeInUse = JavaScriptEngine.toString(type);
            }
            return context2d_.toDataURL(typeInUse);
        }

        if (getBrowserVersion().hasFeature(JS_CANVAS_DATA_URL_CHROME_PNG)) {
            return "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAASwAAACWCAYAAABkW7XSAAAEYklEQVR4Xu3UAQkAAAwCwdm/"
                + "9HI83BLIOdw5AgQIRAQWySkmAQIEzmB5AgIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYO"
                + "VqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1"
                + "OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamK"
                + "kEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWC"
                + "EiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCV"
                + "AwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgI"
                + "DB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg"
                + "+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbL"
                + "DxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8"
                + "gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QI"
                + "BARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAg"
                + "YyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZ"
                + "AYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDFamKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgI"
                + "GK1OVoAQIGCw/QIBARsBgZaoSlAABg+UHCBDICBisTFWCEiBgsPwAAQIZAYOVqUpQAgQMlh8gQCAjYLAyVQlKgIDB8gMECGQEDF"
                + "amKkEJEDBYfoAAgYyAwcpUJSgBAgbLDxAgkBEwWJmqBCVAwGD5AQIEMgIGK1OVoAQIGCw/QIBARsBgZaoSlACBB1YxAJfjJb2jA"
                + "AAAAElFTkSuQmCC";
        }

        return "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAASwAAACWCAYAAABkW7XSAAAAxUlEQVR4nO3BMQEAAADCoPVPbQhf"
            + "oAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
            + "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
            + "AAAAAAAAAAAAAAAAAAAAAAAAAAAOA1v9QAATX68/0AAAAASUVORK5CYII=";
    }
}
