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

import static org.htmlunit.javascript.configuration.SupportedBrowser.CHROME;
import static org.htmlunit.javascript.configuration.SupportedBrowser.EDGE;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.NativePromise;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.HtmlMedia;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;
import org.htmlunit.javascript.host.dom.DOMException;
import org.htmlunit.javascript.host.dom.Node;
import org.htmlunit.javascript.host.media.MediaError;
import org.htmlunit.javascript.host.media.TimeRanges;

/**
 * The JavaScript object {@code HTMLMediaElement}.
 *
 * @author Ahmed Ashour
 * @author Ronald Brill
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement">MDN Documentation</a>
 */
@JsxClass
public class HTMLMediaElement extends HTMLElement {

    /**
     * No information is available about the media resource.
     */
    @JsxConstant
    public static final int HAVE_NOTHING = 0;

    /**
     * Enough of the media resource has been retrieved that the metadata attributes are initialized.
     * Seeking will no longer raise an exception.
     */
    @JsxConstant
    public static final int HAVE_METADATA = 1;

    /**
     * Data is available for the current playback position, but not enough to actually play more than one frame.
     */
    @JsxConstant
    public static final int HAVE_CURRENT_DATA = 2;

    /**
     * Data for the current playback position as well as for at least a little bit of time
     * into the future is available (in other words, at least two frames of video, for example).
     */
    @JsxConstant
    public static final int HAVE_FUTURE_DATA = 3;

    /**
     * Enough data is available—and the download rate is high enough—that the media
     * can be played through to the end without interruption.
     */
    @JsxConstant
    public static final int HAVE_ENOUGH_DATA = 4;

    /** There is no data yet. */
    @JsxConstant
    public static final int NETWORK_EMPTY = 0;

    /** Network is idle. */
    @JsxConstant
    public static final int NETWORK_IDLE = 1;

    /** The media is loading. */
    @JsxConstant
    public static final int NETWORK_LOADING = 2;

    /** There is no source. */
    @JsxConstant
    public static final int NETWORK_NO_SOURCE = 3;

    private static final double MIN_PLAYBACK_RATE = 0.0625;
    private static final double MAX_PLAYBACK_RATE = 16;

    private double volume_ = 1;
    private double playbackRate_ = 1;
    private double defaultPlaybackRate_ = 1;
    private double currentTime_;
    private boolean preservesPitch_ = true;

    /**
     * JavaScript constructor.
     */
    @Override
    @JsxConstructor
    public void jsConstructor() {
        super.jsConstructor();
    }

    /**
     * Determines whether the specified media type can be played back.
     * @param context the context
     * @param scope the scope
     * @param thisObj this object
     * @param args the arguments
     * @param function the function
     * @return "probably", "maybe", or ""
     */
    @JsxFunction
    public static String canPlayType(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof HTMLMediaElement htmlMedia)) {
            throw JavaScriptEngine.reportRuntimeError(
                    "HTMLMediaElement.canPlayType() failed - this is not a HTMLMediaElement");
        }

        if (args.length == 0) {
            throw JavaScriptEngine.typeError(
                    "HTMLMediaElement.canPlayType(): At least 1 argument required, but only 0 passed.");
        }

        return htmlMedia.getBrowserVersion().canPlayType(JavaScriptEngine.toString(args[0]));
    }

    /**
     * Begins playback of the media.
     *
     * @return a Promise which is fulfilled when playback has been started,
     *         or is rejected if for any reason playback cannot be started
     */
    @JsxFunction
    public NativePromise play() {
        return setupRejectedPromise(() ->
                    createDOMException("HtmlUnit does not support media play().", DOMException.NOT_FOUND_ERR));
    }

    /**
     * Pauses playback of the media.
     */
    @JsxFunction
    public void pause() {
        // nothing to do
    }

    /**
     * Resets the media element to its initial state and begins the process
     * of selecting a media source and loading the media in preparation
     * for playback to begin at the beginning.
     */
    @JsxFunction
    public void load() {
        // nothing to do
    }

    /**
     * Gets the JavaScript property {@code nodeType} for the current node.
     * @return the node type
     */
    @JsxGetter
    @Override
    public int getNodeType() {
        final HtmlMedia element = (HtmlMedia) getDomNodeOrNull();
        if (element == null) {
            return Node.ELEMENT_NODE;
        }
        return element.getNodeType();
    }

    /**
     * {@inheritDoc}
     */
    @JsxGetter
    @Override
    public String getNodeName() {
        return getNodeNameCustomize();
    }

    /**
     * Separate method to be able to override this in subclasses.
     *
     * @return the node name
     */
    protected String getNodeNameCustomize() {
        final HtmlMedia element = (HtmlMedia) getDomNodeOrNull();
        if (element == null) {
            return "MEDIA";
        }
        return element.getNodeName();
    }

    /**
     * Returns the URL of the audio to embed.
     * @return the value of the {@code src} attribute
     */
    @JsxGetter
    public String getSrc() {
        return getUrlAttribute("src");
    }

    /**
     * Sets the value of the {@code src} attribute.
     * @param src the value of the {@code src} attribute
     */
    @JsxSetter
    public void setSrc(final String src) {
        final HtmlMedia media = (HtmlMedia) getDomNodeOrDie();
        media.setSrc(src);
    }

    /**
     * Returns the absolute URL of the chosen media resource.
     * This could happen, for example, if the web server selects a
     * media file based on the resolution of the user's display.
     * The value is an empty string if the networkState property is EMPTY.
     * @return the absolute URL of the chosen media resource
     */
    @JsxGetter
    public String getCurrentSrc() {
        final HtmlMedia media = (HtmlMedia) getDomNodeOrDie();
        return media.getCurrentSrc();
    }

    /**
     * Returns the {@code autoplay} property.
     *
     * @return {@code true} if the {@code autoplay} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/autoplay">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isAutoplay() {
        return getDomNodeOrDie().hasAttribute("autoplay");
    }

    /**
     * Sets the {@code autoplay} property.
     *
     * @param autoplay the new value
     */
    @JsxSetter
    public void setAutoplay(final boolean autoplay) {
        setBooleanAttribute("autoplay", autoplay);
    }

    /**
     * Returns the {@code controls} property.
     *
     * @return {@code true} if the {@code controls} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/controls">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isControls() {
        return getDomNodeOrDie().hasAttribute("controls");
    }

    /**
     * Sets the {@code controls} property.
     *
     * @param controls the new value
     */
    @JsxSetter
    public void setControls(final boolean controls) {
        setBooleanAttribute("controls", controls);
    }

    /**
     * Returns the {@code loop} property.
     *
     * @return {@code true} if the {@code loop} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/loop">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isLoop() {
        return getDomNodeOrDie().hasAttribute("loop");
    }

    /**
     * Sets the {@code loop} property.
     *
     * @param loop the new value
     */
    @JsxSetter
    public void setLoop(final boolean loop) {
        setBooleanAttribute("loop", loop);
    }

    /**
     * Returns the {@code defaultMuted} property.
     *
     * @return {@code true} if the {@code muted} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/defaultMuted">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isDefaultMuted() {
        return getDomNodeOrDie().hasAttribute("muted");
    }

    /**
     * Sets the {@code defaultMuted} property.
     *
     * @param defaultMuted the new value
     */
    @JsxSetter
    public void setDefaultMuted(final boolean defaultMuted) {
        setBooleanAttribute("muted", defaultMuted);
    }

    /**
     * Returns the {@code muted} property.
     *
     * @return {@code true} if the audio is muted
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/muted">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isMuted() {
        return ((HtmlMedia) getDomNodeOrDie()).isMuted();
    }

    /**
     * Sets the {@code muted} property.
     *
     * @param muted the new value; this does not change the {@code muted} attribute
     */
    @JsxSetter
    public void setMuted(final boolean muted) {
        ((HtmlMedia) getDomNodeOrDie()).setMuted(muted);
    }

    /**
     * Returns the {@code preload} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/preload">MDN Documentation</a>
     */
    @JsxGetter
    public String getPreload() {
        final String preload = getKeywordAttribute("preload", "metadata", "metadata", "none", "metadata", "auto", "");
        return preload.isEmpty() ? "auto" : preload;
    }

    /**
     * Sets the {@code preload} property.
     *
     * @param preload the new value
     */
    @JsxSetter
    public void setPreload(final String preload) {
        getDomNodeOrDie().setAttribute("preload", preload);
    }

    /**
     * Returns the {@code crossOrigin} property.
     *
     * @return the normalized keyword or {@code null}
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/crossOrigin">MDN Documentation</a>
     */
    @JsxGetter
    public String getCrossOrigin() {
        return getCrossOriginAttribute();
    }

    /**
     * Sets the {@code crossOrigin} property.
     *
     * @param crossOrigin the new value; {@code null} removes the attribute
     */
    @JsxSetter
    public void setCrossOrigin(final Object crossOrigin) {
        setNullableAttribute("crossorigin", crossOrigin);
    }

    /**
     * Returns the {@code volume} property.
     *
     * @return the volume between 0 and 1
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/volume">MDN Documentation</a>
     */
    @JsxGetter
    public double getVolume() {
        return volume_;
    }

    /**
     * Sets the {@code volume} property.
     *
     * @param volume the new value; an {@code IndexSizeError} is thrown if this is not between 0 and 1
     */
    @JsxSetter
    public void setVolume(final Object volume) {
        final double newVolume = toFiniteDouble(volume);
        if (newVolume < 0 || newVolume > 1) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "The volume provided (" + newVolume + ") is outside the range [0, 1].",
                    DOMException.INDEX_SIZE_ERR);
        }
        volume_ = newVolume;
    }

    /**
     * Returns the {@code playbackRate} property.
     *
     * @return the current rate
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/playbackRate">MDN Documentation</a>
     */
    @JsxGetter
    public double getPlaybackRate() {
        return playbackRate_;
    }

    /**
     * Sets the {@code playbackRate} property.
     *
     * @param playbackRate the new value; a {@code NotSupportedError} is thrown if the rate is not supported
     */
    @JsxSetter
    public void setPlaybackRate(final Object playbackRate) {
        final double newRate = toFiniteDouble(playbackRate);
        if (newRate != 0 && (newRate < MIN_PLAYBACK_RATE || newRate > MAX_PLAYBACK_RATE)) {
            throw JavaScriptEngine.asJavaScriptException(this,
                    "The provided playback rate (" + newRate + ") is not in the supported playback range.",
                    DOMException.NOT_SUPPORTED_ERR);
        }
        playbackRate_ = newRate;
    }

    /**
     * Returns the {@code defaultPlaybackRate} property.
     *
     * @return the default rate
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/defaultPlaybackRate">MDN Documentation</a>
     */
    @JsxGetter
    public double getDefaultPlaybackRate() {
        return defaultPlaybackRate_;
    }

    /**
     * Sets the {@code defaultPlaybackRate} property.
     *
     * @param defaultPlaybackRate the new value
     */
    @JsxSetter
    public void setDefaultPlaybackRate(final Object defaultPlaybackRate) {
        final double newRate = toFiniteDouble(defaultPlaybackRate);
        // not supported values are ignored
        if (newRate == 0 || newRate >= MIN_PLAYBACK_RATE && newRate <= MAX_PLAYBACK_RATE) {
            defaultPlaybackRate_ = newRate;
        }
    }

    /**
     * Returns the {@code preservesPitch} property.
     *
     * @return {@code true} if the pitch is preserved
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/preservesPitch">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isPreservesPitch() {
        return preservesPitch_;
    }

    /**
     * Sets the {@code preservesPitch} property.
     *
     * @param preservesPitch the new value
     */
    @JsxSetter
    public void setPreservesPitch(final boolean preservesPitch) {
        preservesPitch_ = preservesPitch;
    }

    /**
     * Returns the {@code currentTime} property.
     *
     * @return the (default) playback start position in seconds
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/currentTime">MDN Documentation</a>
     */
    @JsxGetter
    public double getCurrentTime() {
        return currentTime_;
    }

    /**
     * Sets the {@code currentTime} property.
     *
     * @param currentTime the new value
     */
    @JsxSetter
    public void setCurrentTime(final Object currentTime) {
        currentTime_ = toFiniteDouble(currentTime);
    }

    /**
     * Returns the {@code duration} property.
     *
     * @return always {@code NaN} because HtmlUnit does not load media data
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/duration">MDN Documentation</a>
     */
    @JsxGetter
    public double getDuration() {
        return Double.NaN;
    }

    /**
     * Returns the {@code paused} property.
     *
     * @return always {@code true} because HtmlUnit does not support media playback
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/paused">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isPaused() {
        return true;
    }

    /**
     * Returns the {@code ended} property.
     *
     * @return always {@code false} because HtmlUnit does not support media playback
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/ended">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isEnded() {
        return false;
    }

    /**
     * Returns the {@code seeking} property.
     *
     * @return always {@code false} because HtmlUnit does not support media playback
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/seeking">MDN Documentation</a>
     */
    @JsxGetter
    public boolean isSeeking() {
        return false;
    }

    /**
     * Returns the {@code error} property.
     *
     * @return always {@code null} because HtmlUnit does not load media data
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/error">MDN Documentation</a>
     */
    @JsxGetter
    public MediaError getError() {
        return null;
    }

    /**
     * Returns the {@code networkState} property.
     *
     * @return {@link #NETWORK_EMPTY} without {@code src} attribute, otherwise {@link #NETWORK_NO_SOURCE}
     *         because HtmlUnit does not load media data
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/networkState">MDN Documentation</a>
     */
    @JsxGetter
    public int getNetworkState() {
        return getDomNodeOrDie().hasAttribute("src") ? NETWORK_NO_SOURCE : NETWORK_EMPTY;
    }

    /**
     * Returns the {@code readyState} property.
     *
     * @return always {@link #HAVE_NOTHING} because HtmlUnit does not load media data
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/readyState">MDN Documentation</a>
     */
    @JsxGetter
    public int getReadyState() {
        return HAVE_NOTHING;
    }

    /**
     * Returns the {@code buffered} property.
     *
     * @return always empty ranges because HtmlUnit does not load media data
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/buffered">MDN Documentation</a>
     */
    @JsxGetter
    public TimeRanges getBuffered() {
        return initHostObject(new TimeRanges());
    }

    /**
     * Returns the {@code played} property.
     *
     * @return always empty ranges because HtmlUnit does not load media data
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/played">MDN Documentation</a>
     */
    @JsxGetter
    public TimeRanges getPlayed() {
        return initHostObject(new TimeRanges());
    }

    /**
     * Returns the {@code seekable} property.
     *
     * @return always empty ranges because HtmlUnit does not load media data
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/seekable">MDN Documentation</a>
     */
    @JsxGetter
    public TimeRanges getSeekable() {
        return initHostObject(new TimeRanges());
    }

    /**
     * Returns the {@code disableRemotePlayback} property.
     *
     * @return {@code true} if the {@code disableremoteplayback} attribute is available
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/disableRemotePlayback">MDN Documentation</a>
     */
    @JsxGetter({CHROME, EDGE})
    public boolean isDisableRemotePlayback() {
        return getDomNodeOrDie().hasAttribute("disableremoteplayback");
    }

    /**
     * Sets the {@code disableRemotePlayback} property.
     *
     * @param disableRemotePlayback the new value
     */
    @JsxSetter({CHROME, EDGE})
    public void setDisableRemotePlayback(final boolean disableRemotePlayback) {
        setBooleanAttribute("disableremoteplayback", disableRemotePlayback);
    }

    /**
     * Returns the {@code loading} property.
     *
     * @return the normalized keyword
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/HTMLMediaElement/loading">MDN Documentation</a>
     */
    @JsxGetter({CHROME, EDGE})
    public String getLoading() {
        return getKeywordAttribute("loading", "eager", "eager", "lazy");
    }

    /**
     * Sets the {@code loading} property.
     *
     * @param loading the new value
     */
    @JsxSetter({CHROME, EDGE})
    public void setLoading(final String loading) {
        getDomNodeOrDie().setAttribute("loading", loading);
    }
}
