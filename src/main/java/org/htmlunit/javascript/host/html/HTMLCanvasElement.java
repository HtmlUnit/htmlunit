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

import java.util.Base64;

import org.htmlunit.Page;
import org.htmlunit.WebWindow;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.html.HtmlCanvas;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.background.BackgroundJavaScriptFactory;
import org.htmlunit.javascript.background.JavaScriptJob;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.canvas.CanvasRenderingContext2D;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.file.Blob;
import org.htmlunit.protocol.data.DataURLConnection;
import org.htmlunit.util.HtmlUtils;
import org.htmlunit.util.MimeType;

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

    /** The quality used if there is no (valid) one. */
    public static final double DEFAULT_QUALITY = 0.92;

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
        return HtmlUtils.parseNonNegativeInteger(getDomNodeOrDie().getAttributeDirect("width"), 300);
    }

    /**
     * Sets the {@code width} property.
     * @param width the {@code width} property value
     */
    @JsxSetter
    public void setWidth(final int width) {
        setUnsignedIntAttribute("width", width, 300);
    }

    /**
     * Returns the {@code height} property.
     * @return the {@code height} property
     */
    @JsxGetter
    public int getHeight() {
        return HtmlUtils.parseNonNegativeInteger(getDomNodeOrDie().getAttributeDirect("height"), 150);
    }

    /**
     * Sets the {@code height} property.
     * @param height the {@code height} property value
     */
    @JsxSetter
    public void setHeight(final int height) {
        setUnsignedIntAttribute("height", height, 150);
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
     * The supported types are png and jpeg; like in the browsers png is used for all the others.
     * @param type the type (optional)
     * @param quality the quality (optional, a number between 0 and 1)
     * @return the data URL
     */
    @JsxFunction(length = 0)
    public String toDataURL(final Object type, final Object quality) {
        checkOriginClean("toDataURL");

        if (getWidth() == 0 || getHeight() == 0) {
            return "data:,";
        }

        final String mimeType = toImageType(type);
        if (context2d_ == null && MimeType.IMAGE_PNG.equals(mimeType)
                && getWidth() == 300 && getHeight() == 150) {
            return emptyPng();
        }

        final byte[] image = encode(mimeType, toQuality(quality));
        return DataURLConnection.DATA_PREFIX + mimeType + ";base64,"
                + (image == null ? "" : Base64.getEncoder().encodeToString(image));
    }

    /**
     * Creates a {@link Blob} with the image of the canvas; the callback is called asynchronously.
     * The callback gets {@code null} if the canvas has no pixels.
     * @param callback the function called with the blob
     * @param type the type (optional), see {@link #toDataURL(Object, Object)}
     * @param quality the quality (optional, a number between 0 and 1)
     */
    @JsxFunction(length = 1)
    public void toBlob(final Object callback, final Object type, final Object quality) {
        if (!(callback instanceof Function function)) {
            throw JavaScriptEngine.typeError(
                    "Failed to execute 'toBlob' on 'HTMLCanvasElement': parameter 1 is not of type 'Function'.");
        }
        final String mimeType = toImageType(type);
        checkOriginClean("toBlob");

        // the content of the canvas might be changed before the callback is called
        final byte[] image;
        if (getWidth() == 0 || getHeight() == 0) {
            image = null;
        }
        else {
            image = encode(mimeType, toQuality(quality));
        }

        final WebWindow webWindow = getWindow().getWebWindow();
        final Page page = webWindow.getEnclosedPage();
        final JavaScriptJob job = BackgroundJavaScriptFactory.theFactory().createJavaScriptJob(0, null,
            () -> {
                if (webWindow.getWebClient().getJavaScriptEngine() instanceof JavaScriptEngine engine
                        && page instanceof HtmlPage htmlPage) {
                    final Blob blob = image == null ? null : initHostObject(new Blob(image, mimeType));
                    engine.callFunction(htmlPage, function, function.getDeclarationScope(),
                            JavaScriptEngine.UNDEFINED, new Object[] {blob});
                }
            });
        webWindow.getJobManager().addJob(job, page);
    }

    private void checkOriginClean(final String functionName) {
        if (!originClean_) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "Failed to execute '" + functionName
                    + "' on 'HTMLCanvasElement': Tainted canvases may not be exported.",
                    DOMException.SECURITY_ERR);
        }
    }

    private static String toImageType(final Object type) {
        if (!JavaScriptEngine.isUndefined(type)
                && MimeType.IMAGE_JPEG.equalsIgnoreCase(JavaScriptEngine.toString(type))) {
            return MimeType.IMAGE_JPEG;
        }
        return MimeType.IMAGE_PNG;
    }

    private static double toQuality(final Object quality) {
        // only numbers are supported, there is no conversion
        if (quality instanceof Number number) {
            final double value = number.doubleValue();
            if (value >= 0 && value <= 1) {
                return value;
            }
        }
        return DEFAULT_QUALITY;
    }

    private byte[] encode(final String mimeType, final double quality) {
        // a canvas without a context is transparent; getContext() is still possible afterwards
        if (context2d_ == null) {
            final CanvasRenderingContext2D context = initHostObject(new CanvasRenderingContext2D(this));
            return context.encode(mimeType, quality);
        }
        return context2d_.encode(mimeType, quality);
    }

    // the image of a canvas (300x150) without a context, the same bytes as in the browsers
    private String emptyPng() {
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
