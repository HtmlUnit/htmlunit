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
package org.htmlunit.javascript.host.event;

import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF_ESR;

import java.util.ArrayList;
import java.util.List;

import org.htmlunit.ScriptResult;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.html.DomNode;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.HtmlUnitScriptableProxy;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;

/**
 * JavaScript host object for {@code Event}.
 *
 * @author Chris Eldredge
 * @author Mike Bowler
 * @author Chris Erskine
 * @author Marc Guillemot
 * @author Daniel Gredler
 * @author Brad Murray
 * @author Ahmed Ashour
 * @author Rob Di Marco
 * @author Ronald Brill
 * @author Frank Danek
 * @author Atsushi Nakagawa
 * @author Thorsten Wendelmuth
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Event">MDN Documentation</a>
 */
@JsxClass
public class Event extends HtmlUnitScriptable {

    /**
     * Key to place the event's target in the Context's scope during event processing
     * to compute node coordinates compatible with those of the event.
     */
    protected static final String KEY_CURRENT_EVENT = "Event#current";

    /** The submit event type, triggered by {@code onsubmit} event handlers. */
    public static final String TYPE_SUBMIT = "submit";

    /** The change event type, triggered by {@code onchange} event handlers. */
    public static final String TYPE_CHANGE = "change";

    /** The load event type, triggered by {@code onload} event handlers. */
    public static final String TYPE_LOAD = "load";

    /** The unload event type, triggered by {@code onunload} event handlers. */
    public static final String TYPE_UNLOAD = "unload";

    /** The popstate event type, triggered by {@code onpopstate} event handlers. */
    public static final String TYPE_POPSTATE = "popstate";

    /** The focus event type, triggered by {@code onfocus} event handlers. */
    public static final String TYPE_FOCUS = "focus";

    /** The focus in event type, triggered by {@code onfocusin} event handlers. */
    public static final String TYPE_FOCUS_IN = "focusin";

    /** The focus out event type, triggered by {@code onfocusout} event handlers. */
    public static final String TYPE_FOCUS_OUT = "focusout";

    /** The blur event type, triggered by {@code onblur} event handlers. */
    public static final String TYPE_BLUR = "blur";

    /** The key down event type, triggered by {@code onkeydown} event handlers. */
    public static final String TYPE_KEY_DOWN = "keydown";

    /** The key press event type, triggered by {@code onkeypress} event handlers. */
    public static final String TYPE_KEY_PRESS = "keypress";

    /** The input event type, triggered by {@code oninput} event handlers. */
    public static final String TYPE_INPUT = "input";

    /** The key up event type, triggered by {@code onkeyup} event handlers. */
    public static final String TYPE_KEY_UP = "keyup";

    /** The reset event type, triggered by {@code onreset} event handlers. */
    public static final String TYPE_RESET = "reset";

    /** The beforeunload event type, triggered by {@code onbeforeunload} event handlers. */
    public static final String TYPE_BEFORE_UNLOAD = "beforeunload";

    /** Triggered after the DOM has loaded but before images etc. */
    public static final String TYPE_DOM_DOCUMENT_LOADED = "DOMContentLoaded";

    /** The event type triggered by {@code onpropertychange} event handlers. */
    public static final String TYPE_PROPERTY_CHANGE = "propertychange";

    /** The event type triggered by {@code onhashchange} event handlers. */
    public static final String TYPE_HASH_CHANGE = "hashchange";

    /** The event type triggered by {@code onreadystatechange} event handlers. */
    public static final String TYPE_READY_STATE_CHANGE = "readystatechange";

    /** The event type triggered by {@code onerror} event handlers. */
    public static final String TYPE_ERROR = "error";

    /** The message event type, triggered by postMessage. */
    public static final String TYPE_MESSAGE = "message";

    /** The close event type, triggered by {@code onclose} event handlers. */
    public static final String TYPE_CLOSE = "close";

    /** The open event type, triggered by {@code onopen} event handlers. */
    public static final String TYPE_OPEN = "open";

    /** The load start event type, triggered by {@code onloadstart} event handlers. */
    public static final String TYPE_LOAD_START = "loadstart";

    /** The load end event type, triggered by {@code onloadend} event handlers. */
    public static final String TYPE_LOAD_END = "loadend";

    /** The progress event type, triggered by {@code onprogress} event handlers. */
    public static final String TYPE_PROGRESS = "progress";

    /** The abort event type, triggered by {@code onabort} event handlers. */
    public static final String TYPE_ABORT = "abort";

    /** The timeout event type, triggered by {@code ontimeout} event handlers. */
    public static final String TYPE_TIMEOUT = "timeout";

    /** The scroll event type, triggered by {@code onscroll} event handlers. */
    public static final String TYPE_SCROLL = "scroll";

    /** The scrollend event type, triggered by {@code onscrollend} event handlers. */
    public static final String TYPE_SCROLLEND = "scrollend";

    /** The search event type, triggered by {@code onsearch} event handlers. */
    public static final String TYPE_SEARCH = "search";

    /** The dragend event type, triggered by {@code dragend} event handlers. */
    public static final String TYPE_DRAGEND = "dragend";

    /** The invalid event type, triggered by {@code invalid} event handlers. */
    public static final String TYPE_INVALID = "invalid";

    /** The pointerout event type, triggered by {@code pointerout} event handlers. */
    public static final String TYPE_POINTEROUT = "pointerout";

    /** The ratechange event type, triggered by {@code ratechange} event handlers. */
    public static final String TYPE_RATECHANGE = "ratechange";

    /** The animationiteration event type, triggered by {@code animationiteration} event handlers. */
    public static final String TYPE_ANIMATIONITERATION = "animationiteration";

    /** The canplaythrough event type, triggered by {@code canplaythrough} event handlers. */
    public static final String TYPE_CANPLAYTHROUGH = "canplaythrough";

    /** The cancel event type, triggered by {@code cancel} event handlers. */
    public static final String TYPE_CANCEL = "cancel";

    /** The pointerenter event type, triggered by {@code pointerenter} event handlers. */
    public static final String TYPE_POINTERENTER = "pointerenter";

    /** The select event type, triggered by {@code select} event handlers. */
    public static final String TYPE_SELECT = "select";

    /** The auxclick event type, triggered by {@code auxclick} event handlers. */
    public static final String TYPE_AUXCLICK = "auxclick";

    /** The webkitanimationstart event type, triggered by {@code webkitanimationstart} event handlers. */
    public static final String TYPE_WEBANIMATIONSTART = "webkitanimationstart";

    /** The drag event type, triggered by {@code drag} event handlers. */
    public static final String TYPE_DRAG = "drag";

    /** The seeked event type, triggered by {@code seeked} event handlers. */
    public static final String TYPE_SEEKED = "seeked";

    /** The offline event type, triggered by {@code offline} event handlers. */
    public static final String TYPE_OFFLINE = "offline";

    /** The deviceorientation event type, triggered by {@code deviceorientation} event handlers. */
    public static final String TYPE_DEVICEORIENTATION = "deviceorientation";

    /** The beforetoggle event type, triggered by {@code beforetoggle} event handlers. */
    public static final String TYPE_BEFORETOGGLE = "beforetoggle";

    /** The toggle event type, triggered by {@code toggle} event handlers. */
    public static final String TYPE_TOGGLE = "toggle";

    /** The play event type, triggered by {@code play} event handlers. */
    public static final String TYPE_PLAY = "play";

    /** The loadedmetadata event type, triggered by {@code loadedmetadata} event handlers. */
    public static final String TYPE_LOADEDMETADATA = "loadedmetadata";

    /** The pointermove event type, triggered by {@code pointermove} event handlers. */
    public static final String TYPE_POINTERMOVE = "pointermove";

    /** The lostpointercapture event type, triggered by {@code lostpointercapture} event handlers. */
    public static final String TYPE_LOSTPOINTERCAPTURE = "lostpointercapture";

    /** The pointerover event type, triggered by {@code pointerover} event handlers. */
    public static final String TYPE_POINTEROVER = "pointerover";

    /** The animationcancel event type, triggered by {@code animationcancel} event handlers. */
    public static final String TYPE_ANIMATIONCANCEL = "animationcancel";

    /** The animationend event type, triggered by {@code animationend} event handlers. */
    public static final String TYPE_ANIMATIONEND = "animationend";

    /** The dragenter event type, triggered by {@code dragenter} event handlers. */
    public static final String TYPE_DRAGENTER = "dragenter";

    /** The afterprint event type, triggered by {@code afterprint} event handlers. */
    public static final String TYPE_AFTERPRINT = "afterprint";

    /** The mozfullscreenerror event type, triggered by {@code mozfullscreenerror} event handlers. */
    public static final String TYPE_MOZFULLSCREENERROR = "mozfullscreenerror";

    /** The mouseleave event type, triggered by {@code mouseleave} event handlers. */
    public static final String TYPE_MOUSELEAVE = "mouseleave";

    /** The mousewheel event type, triggered by {@code mousewheel} event handlers. */
    public static final String TYPE_MOUSEWHEEL = "mousewheel";

    /** The seeking event type, triggered by {@code seeking} event handlers. */
    public static final String TYPE_SEEKING = "seeking";

    /** The cuechange event type, triggered by {@code cuechange} event handlers. */
    public static final String TYPE_CUECHANGE = "cuechange";

    /** The pageshow event type, triggered by {@code pageshow} event handlers. */
    public static final String TYPE_PAGESHOW = "pageshow";

    /** The mozfullscreenchange event type, triggered by {@code mozfullscreenchange} event handlers. */
    public static final String TYPE_MOZFULLSCREENCHANGE = "mozfullscreenchange";

    /** The durationchange event type, triggered by {@code durationchange} event handlers. */
    public static final String TYPE_DURATIONCHANGE = "durationchange";

    /** The playing event type, triggered by {@code playing} event handlers. */
    public static final String TYPE_PLAYING = "playing";

    /** The ended event type, triggered by {@code ended} event handlers. */
    public static final String TYPE_ENDED = "ended";

    /** The loadeddata event type, triggered by {@code loadeddata} event handlers. */
    public static final String TYPE_LOADEDDATA = "loadeddata";

    /** The unhandledrejection event type, triggered by {@code unhandledrejection} event handlers. */
    public static final String TYPE_UNHANDLEDREJECTION = "unhandledrejection";

    /** The suspend event type, triggered by {@code suspend} event handlers. */
    public static final String TYPE_SUSPEND = "suspend";

    /** The waiting event type, triggered by {@code waiting} event handlers. */
    public static final String TYPE_WAITING = "waiting";

    /** The canplay event type, triggered by {@code canplay} event handlers. */
    public static final String TYPE_CANPLAY = "canplay";

    /** The languagechange event type, triggered by {@code languagechange} event handlers. */
    public static final String TYPE_LANGUAGECHANGE = "languagechange";

    /** The emptied event type, triggered by {@code emptied} event handlers. */
    public static final String TYPE_EMPTIED = "emptied";

    /** The rejectionhandled event type, triggered by {@code rejectionhandled} event handlers. */
    public static final String TYPE_REJECTIONHANDLED = "rejectionhandled";

    /** The pointercancel event type, triggered by {@code pointercancel} event handlers. */
    public static final String TYPE_POINTERCANCEL = "pointercancel";

    /** The resize event type, triggered by {@code resize} event handlers. */
    public static final String TYPE_RESIZE = "resize";

    /** The pause event type, triggered by {@code pause} event handlers. */
    public static final String TYPE_PAUSE = "pause";

    /** The pointerup event type, triggered by {@code pointerup} event handlers. */
    public static final String TYPE_POINTERUP = "pointerup";

    /** The wheel event type, triggered by {@code wheel} event handlers. */
    public static final String TYPE_WHEEL = "wheel";

    /** The pointerleave event type, triggered by {@code pointerleave} event handlers. */
    public static final String TYPE_POINTERLEAVE = "pointerleave";

    /** The beforeprint event type, triggered by {@code beforeprint} event handlers. */
    public static final String TYPE_BEFOREPRINT = "beforeprint";

    /** The storage event type, triggered by {@code storage} event handlers. */
    public static final String TYPE_STORAGE = "storage";

    /** The animationstart event type, triggered by {@code animationstart} event handlers. */
    public static final String TYPE_ANIMATIONSTART = "animationstart";

    /** The timeupdate event type, triggered by {@code timeupdate} event handlers. */
    public static final String TYPE_TIMEUPDATE = "timeupdate";

    /** The pagehide event type, triggered by {@code pagehide} event handlers. */
    public static final String TYPE_PAGEHIDE = "pagehide";

    /** The pagereveal event type, triggered by {@code pagereveal} event handlers. */
    public static final String TYPE_PAGEREVEAL = "pagereveal";

    /** The pageswap event type, triggered by {@code pageswap} event handlers. */
    public static final String TYPE_PAGESWAP = "pageswap";

    /** The webkitanimationiteration event type, triggered by {@code webkitanimationiteration} event handlers. */
    public static final String TYPE_WEBKITANIMATIONITERATION = "webkitanimationiteration";

    /** The dragover event type, triggered by {@code dragover} event handlers. */
    public static final String TYPE_DRAGOVER = "dragover";

    /** The online event type, triggered by {@code online} event handlers. */
    public static final String TYPE_ONLINE = "online";

    /** The volumechange event type, triggered by {@code volumechange} event handlers. */
    public static final String TYPE_VOLUMECHANGE = "volumechange";

    /** The gotpointercapture event type, triggered by {@code gotpointercapture} event handlers. */
    public static final String TYPE_GOTPOINTERCAPTURE = "gotpointercapture";

    /** The webkittransitionend event type, triggered by {@code webkittransitionend} event handlers. */
    public static final String TYPE_WEBKITTRANSITIONEND = "webkittransitionend";

    /** The webkitanimationend event type, triggered by {@code webkitanimationend} event handlers. */
    public static final String TYPE_WEBKITANIMATIONEND = "webkitanimationend";

    /** The devicemotion event type, triggered by {@code devicemotion} event handlers. */
    public static final String TYPE_DEVICEMOTION = "devicemotion";

    /** The stalled event type, triggered by {@code stalled} event handlers. */
    public static final String TYPE_STALLED = "stalled";

    /** The mouseenter event type, triggered by {@code mouseenter} event handlers. */
    public static final String TYPE_MOUSEENTER = "mouseenter";

    /**
     * The mouseenter event type.
     *
     * @deprecated as of version 6.0.0; use {@link #TYPE_MOUSEENTER} instead
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public static final String TYPE_MOUDEENTER = TYPE_MOUSEENTER;

    /** The dragleave event type, triggered by {@code dragleave} event handlers. */
    public static final String TYPE_DRAGLEAVE = "dragleave";

    /** The pointerdown event type, triggered by {@code pointerdown} event handlers. */
    public static final String TYPE_POINTERDOWN = "pointerdown";

    /** The drop event type, triggered by {@code drop} event handlers. */
    public static final String TYPE_DROP = "drop";

    /** The dragstart event type, triggered by {@code dragstart} event handlers. */
    public static final String TYPE_DRAGSTART = "dragstart";

    /** The transitionend event type, triggered by {@code transitionend} event handlers. */
    public static final String TYPE_TRANSITIONEND = "transitionend";

    /** The deviceorientationabsolute event type, triggered by {@code deviceorientationabsolute} event handlers. */
    public static final String TYPE_DEVICEORIENTATIONABSOLUTE = "deviceorientationabsolute";

    /** The beforecopy event type, triggered by {@code beforecopy} event handlers. */
    public static final String TYPE_BEFORECOPY = "beforecopy";

    /** The beforecut event type, triggered by {@code beforecut} event handlers. */
    public static final String TYPE_BEFORECUT = "beforecut";

    /** The beforepaste event type, triggered by {@code beforepaste} event handlers. */
    public static final String TYPE_BEFOREPASTE = "beforepaste";

    /** The selectstart event type, triggered by {@code selectstart} event handlers. */
    public static final String TYPE_SELECTSTART = "selectstart";

    /** The webkitfullscreenchange event type, triggered by {@code webkitfullscreenchange} event handlers. */
    public static final String TYPE_WEBKITFULLSCREENCHANGE = "webkitfullscreenchange";

    /** The webkitfullscreenerror event type, triggered by {@code webkitfullscreenerror} event handlers. */
    public static final String TYPE_WEBKITFULLSCREENERROR = "webkitfullscreenerror";

    /** The copy event type, triggered by {@code copy} event handlers. */
    public static final String TYPE_COPY = "copy";

    /** The cut event type, triggered by {@code cut} event handlers. */
    public static final String TYPE_CUT = "cut";

    /** The paste event type, triggered by {@code paste} event handlers. */
    public static final String TYPE_PASTE = "paste";

    /** The messageerror event type, triggered by {@code onmessageerror} event handlers. */
    public static final String TYPE_ONMESSAGEERROR = "onmessageerror";

    /** The pointerlockchange event type, triggered by {@code pointerlockchange} event handlers. */
    public static final String TYPE_POINTERLOCKCHANGE = "pointerlockchange";

    /** The pointerlockerror event type, triggered by {@code pointerlockerror} event handlers. */
    public static final String TYPE_POINTERLOCKERROR = "pointerlockerror";

    /** The selectionchange event type, triggered by {@code selectionchange} event handlers. */
    public static final String TYPE_SELECTIONCHANGE = "selectionchange";

    /** The afterscriptexecute event type, triggered by {@code afterscriptexecute} event handlers. */
    public static final String TYPE_AFTERSCRIPTEXECUTE = "afterscriptexecute";

    /** The beforescriptexecute event type, triggered by {@code beforescriptexecute} event handlers. */
    public static final String TYPE_BEFORESCRIPTEXECUTE = "beforescriptexecute";

    /** The transitioncancel event type, triggered by {@code ontransitioncancel} event handlers. */
    public static final String TYPE_ONTRANSITIONCANCEL = "ontransitioncancel";

    /** The transitionend event type, triggered by {@code ontransitionend} event handlers. */
    public static final String TYPE_ONTRANSITIONEND = "ontransitionend";

    /** The transitionrun event type, triggered by {@code ontransitionrun} event handlers. */
    public static final String TYPE_ONTRANSITIONRUN = "ontransitionrun";

    /** The transitionstart event type, triggered by {@code ontransitionstart} event handlers. */
    public static final String TYPE_ONTRANSITIONSTART = "ontransitionstart";

    /** The gamepadconnected event type, triggered by {@code ongamepadconnected} event handlers. */
    public static final String TYPE_GAMEPAD_CONNECTED = "ongamepadconnected";

    /** The gamepaddisconnected event type, triggered by {@code ongamepaddisconnected} event handlers. */
    public static final String TYPE_GAMEPAD_DISCONNECTED = "ongamepaddisconnected";

    /** No event phase. */
    @JsxConstant
    public static final int NONE = 0;

    /** The first event phase: the capturing phase. */
    @JsxConstant
    public static final int CAPTURING_PHASE = 1;

    /** The second event phase: at the event target. */
    @JsxConstant
    public static final int AT_TARGET = 2;

    /** The third (and final) event phase: the bubbling phase. */
    @JsxConstant
    public static final int BUBBLING_PHASE = 3;

    /** Constant. */
    @JsxConstant({FF, FF_ESR})
    public static final int ALT_MASK = 0x1;

    /** Constant. */
    @JsxConstant({FF, FF_ESR})
    public static final int CONTROL_MASK = 0x2;

    /** Constant. */
    @JsxConstant({FF, FF_ESR})
    public static final int SHIFT_MASK = 0x4;

    /** Constant. */
    @JsxConstant({FF, FF_ESR})
    public static final int META_MASK = 0x8;

    private EventTarget target_;       // The target, also available as srcElement.
    private Scriptable currentTarget_; // Changes during event capturing and bubbling.
    private String type_ = "";         // The event type.
    private int keyCode_;              // Key code for a keypress
    private boolean shiftKey_;
    private boolean ctrlKey_;
    private boolean altKey_;
    private String propertyName_;
    private boolean stopPropagation_;
    private boolean stopImmediatePropagation_;
    private boolean preventDefault_;
    private boolean inPassiveListener_;

    /**
     * The current event phase. This is a W3C standard attribute. One of {@link #NONE},
     * {@link #CAPTURING_PHASE}, {@link #AT_TARGET} or {@link #BUBBLING_PHASE}.
     */
    private int eventPhase_;

    /**
     * Whether or not the event bubbles. The value of this attribute depends on the event type. Most
     * event types do bubble, so this is {@code true} by default; event types which do not bubble should
     * overwrite this value in their constructors.
     */
    private boolean bubbles_ = true;

    /**
     * Whether or not the event can be canceled. The value of this attribute depends on the event type.
     * The more common event types are cancelable, so this is {@code true} by default; event types which
     * cannot be canceled should overwrite this value in their constructors.
     */
    private boolean cancelable_ = true;

    /**
     * The time at which the event was created.
     */
    private final long timeStamp_ = System.currentTimeMillis();

    /**
     * Whether the event was fired by the user agent (HtmlUnit); events created by a script
     * (constructor, document.createEvent()) and events dispatched by a script are not trusted.
     */
    private boolean isTrusted_ = true;

    /** Whether or not the event crosses the boundary of a shadow tree. */
    private boolean composed_;

    /** {@code false} for an event created by document.createEvent() until one of the init functions is called. */
    private boolean initialized_ = true;

    /** The event targets this event is dispatched to; {@code null} if the event is not dispatched at the moment. */
    private List<EventTarget> propagationPath_;

    /**
     * Creates a new event instance.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     */
    public Event(final DomNode domNode, final String type) {
        this(domNode.getScriptableObject(), type);

        composed_ = TYPE_INPUT.equals(type)
                || TYPE_FOCUS.equals(type)
                || TYPE_BLUR.equals(type)
                || TYPE_FOCUS_IN.equals(type)
                || TYPE_FOCUS_OUT.equals(type);
        setDomNode(domNode, false);
    }

    /**
     * Creates a new event instance.
     *
     * @param target the event target
     * @param type the event type
     */
    public Event(final EventTarget target, final String type) {
        this(type);

        target_ = target;
        currentTarget_ = target;

        setParentScope(target.getParentScope());
        setPrototype(getPrototype(getClass()));

        if (TYPE_CHANGE.equals(type)) {
            cancelable_ = false;
        }
        else if (TYPE_LOAD.equals(type)
                    || TYPE_CLOSE.equals(type)) {
            bubbles_ = false;
            cancelable_ = false;
        }
        else if (TYPE_ERROR.equals(type)) {
            // https://www.w3.org/TR/DOM-Level-3-Events/#event-type-error
            bubbles_ = false;
        }
        else if (
                TYPE_FOCUS_IN.equals(type)
                || TYPE_FOCUS_OUT.equals(type)) {
            cancelable_ = false;
        }
        else if (
                TYPE_FOCUS.equals(type)
                || TYPE_BLUR.equals(type)
                || TYPE_BEFOREPRINT.equals(type)
                || TYPE_AFTERPRINT.equals(type)) {
            bubbles_ = false;
            cancelable_ = false;
        }
    }

    /**
     * Creates a new event instance.
     *
     * @param type the event type
     */
    public Event(final String type) {
        super();
        type_ = type;
    }

    /**
     * Creates a new {@link #TYPE_PROPERTY_CHANGE} event for the given DOM node.
     *
     * @param domNode the DOM node that triggered the event
     * @param propertyName the property name that was changed
     * @return the new Event object
     *
     * @deprecated as of version 6.0.0; this is no longer used by HtmlUnit
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public static Event createPropertyChangeEvent(final DomNode domNode, final String propertyName) {
        final Event event = new Event(domNode, TYPE_PROPERTY_CHANGE);
        event.propertyName_ = propertyName;
        return event;
    }

    /**
     * Default constructor used to build the prototype.
     */
    public Event() {
        super();
    }

    /**
     * Called whenever an event is created using {@code Document.createEvent(..)}.
     * This method is called after the parent scope was set so you are able to access the browser version.
     * The event has to be initialized (see {@link #initEvent(String, boolean, boolean)}) before it can be dispatched.
     */
    public void eventCreated() {
        initialized_ = false;
        setBubbles(false);
        setCancelable(false);
    }

    /**
     * Creates an instance of this event.
     *
     * @param type the event type
     * @param details the event details (optional)
     */
    @JsxConstructor(requiredArguments = 1)
    public void jsConstructor(final String type, final ScriptableObject details) {
        isTrusted_ = false;

        boolean bubbles = false;
        boolean cancelable = false;

        if (details != null && !JavaScriptEngine.isUndefined(details)) {
            bubbles = JavaScriptEngine.toBoolean(details.get("bubbles"));
            cancelable  = JavaScriptEngine.toBoolean(details.get("cancelable"));
            composed_ = JavaScriptEngine.toBoolean(details.get("composed"));
        }
        initEvent(type, bubbles, cancelable);
    }

    /**
     * Called when the event starts being fired.
     */
    @SuppressWarnings("unchecked")
    public void startFire() {
        final Context context = Context.getCurrentContext();
        ArrayList<Event> events = (ArrayList<Event>) context.getThreadLocal(KEY_CURRENT_EVENT);
        if (events == null) {
            events = new ArrayList<>();
            context.putThreadLocal(KEY_CURRENT_EVENT, events);
        }
        events.add(this);
    }

    /**
     * Called when the event being fired ends.
     */
    @SuppressWarnings("unchecked")
    public void endFire() {
        final Context context = Context.getCurrentContext();
        final ArrayList<Event> events = (ArrayList<Event>) context.getThreadLocal(KEY_CURRENT_EVENT);
        if (events != null && !events.isEmpty()) {
            events.remove(events.size() - 1);
        }
    }

    /**
     * Returns the object that fired the event; this is always the same as {@link #getTarget()}.
     *
     * @return the object that fired the event
     * @see <a href="https://dom.spec.whatwg.org/#dom-event-srcelement">DOM Standard - srcElement</a>
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getSrcElement() {
        return getTarget();
    }

    /**
     * Sets the object that fired the event.
     *
     * @param srcElement the object that fired the event
     * @deprecated as of version 6.0.0; use {@link #setTarget(EventTarget)} instead
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public void setSrcElement(final Object srcElement) {
        target_ = srcElement instanceof EventTarget target ? target : null;
    }

    /**
     * Returns the event target to which the event was originally dispatched.
     *
     * @return the event target to which the event was originally dispatched
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getTarget() {
        return target_;
    }

    /**
     * Sets the event target.
     *
     * @param target the event target
     */
    public void setTarget(final EventTarget target) {
        target_ = target;
    }

    /**
     * Returns the event target whose event listeners are currently being processed.
     * This is useful during event capturing and event bubbling.
     *
     * @return the current event target
     */
    @JsxGetter
    public Scriptable getCurrentTarget() {
        return currentTarget_;
    }

    /**
     * Sets the current target.
     *
     * @param target the new current target
     */
    public void setCurrentTarget(final Scriptable target) {
        currentTarget_ = target;
    }

    /**
     * Returns the event type.
     *
     * @return the event type
     */
    @JsxGetter
    public String getType() {
        return type_;
    }

    /**
     * Sets the event type.
     *
     * @param type the event type
     */
    public void setType(final String type) {
        type_ = type;
    }

    /**
     * Sets the event type.
     *
     * @param eventType the event type
     *
     * @deprecated as of version 6.0.0; use {@link #setType(String)} instead
     */
    @Deprecated(since = "6.0.0", forRemoval = true)
    public void setEventType(final String eventType) {
        type_ = eventType;
    }

    /**
     * Returns the time at which this event was created.
     *
     * @return the time at which this event was created
     */
    @JsxGetter
    public long getTimeStamp() {
        return timeStamp_;
    }

    /**
     * Sets the key code.
     *
     * @param keyCode the virtual key code value of the key which was depressed, otherwise zero
     */
    protected void setKeyCode(final int keyCode) {
        keyCode_ = keyCode;
    }

    /**
     * Returns the key code associated with the event.
     *
     * @return the key code associated with the event
     */
    public int getKeyCode() {
        return keyCode_;
    }

    /**
     * Returns whether the {@code SHIFT} key was pressed during this event.
     *
     * @return {@code true} if {@code SHIFT} was pressed
     */
    public boolean isShiftKey() {
        return shiftKey_;
    }

    /**
     * Sets whether the {@code SHIFT} key is pressed.
     *
     * @param shiftKey {@code true} if {@code SHIFT} is pressed
     */
    protected void setShiftKey(final boolean shiftKey) {
        shiftKey_ = shiftKey;
    }

    /**
     * Returns whether the {@code CTRL} key was pressed during this event.
     *
     * @return {@code true} if {@code CTRL} was pressed
     */
    public boolean isCtrlKey() {
        return ctrlKey_;
    }

    /**
     * Sets whether the {@code CTRL} key is pressed.
     *
     * @param ctrlKey {@code true} if {@code CTRL} is pressed
     */
    protected void setCtrlKey(final boolean ctrlKey) {
        ctrlKey_ = ctrlKey;
    }

    /**
     * Returns whether the {@code ALT} key was pressed during this event.
     *
     * @return {@code true} if {@code ALT} was pressed
     */
    public boolean isAltKey() {
        return altKey_;
    }

    /**
     * Sets whether the {@code ALT} key is pressed.
     *
     * @param altKey {@code true} if {@code ALT} is pressed
     */
    protected void setAltKey(final boolean altKey) {
        altKey_ = altKey;
    }

    /**
     * Returns the current event phase for the event.
     *
     * @return the current event phase
     */
    @JsxGetter
    public int getEventPhase() {
        return eventPhase_;
    }

    /**
     * Sets the current event phase. Must be one of {@link #CAPTURING_PHASE}, {@link #AT_TARGET} or
     * {@link #BUBBLING_PHASE}.
     *
     * @param phase the phase the event is in
     */
    public void setEventPhase(final int phase) {
        if (phase != CAPTURING_PHASE && phase != AT_TARGET && phase != BUBBLING_PHASE) {
            throw new IllegalArgumentException("Illegal phase specified: " + phase);
        }
        eventPhase_ = phase;
    }

    /**
     * Returns the {@code isTrusted} property: whether the event was fired by the user agent
     * (and not created or dispatched by a script).
     *
     * @return the {@code isTrusted} property
     */
    @JsxGetter
    public boolean isIsTrusted() {
        return isTrusted_;
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * Sets whether the event is trusted; events created or dispatched by a script are not trusted.
     *
     * @param isTrusted whether the event is trusted
     */
    public void setIsTrusted(final boolean isTrusted) {
        isTrusted_ = isTrusted;
    }

    /**
     * Returns whether this event bubbles.
     *
     * @return {@code true} if this event bubbles
     */
    @JsxGetter
    public boolean isBubbles() {
        return bubbles_;
    }

    /**
     * Sets whether this event bubbles.
     *
     * @param bubbles {@code true} if this event should bubble
     */
    public void setBubbles(final boolean bubbles) {
        bubbles_ = bubbles;
    }

    /**
     * Returns whether this event can be canceled.
     *
     * @return {@code true} if this event can be canceled
     */
    @JsxGetter
    public boolean isCancelable() {
        return cancelable_;
    }

    /**
     * Sets whether this event can be canceled.
     *
     * @param cancelable {@code true} if this event can be canceled
     */
    public void setCancelable(final boolean cancelable) {
        cancelable_ = cancelable;
    }

    /**
     * Returns {@code true} if both {@code cancelable} is {@code true} and {@code preventDefault()} has been
     * called for this event, otherwise returns {@code false}.
     *
     * @return {@code true} if this event has been cancelled
     */
    @JsxGetter
    public boolean isDefaultPrevented() {
        return cancelable_ && preventDefault_;
    }

    /**
     * Returns whether event propagation is stopped.
     *
     * @return {@code true} if event propagation is stopped
     */
    @JsxGetter
    public boolean isCancelBubble() {
        return stopPropagation_;
    }

    /**
     * Stops the event from propagating if the value is {@code true}; {@code false} has no effect.
     *
     * @param newValue {@code true} to stop event propagation
     * @see <a href="https://dom.spec.whatwg.org/#dom-event-cancelbubble">DOM Standard - cancelBubble</a>
     */
    @JsxSetter
    public void setCancelBubble(final boolean newValue) {
        if (newValue) {
            stopPropagation();
        }
    }

    /**
     * Returns whether this event is dispatched at the moment.
     *
     * @return {@code true} if the event is dispatched at the moment
     */
    boolean isDispatched() {
        return propagationPath_ != null;
    }

    /**
     * Returns whether this event is initialized; this is required to dispatch the event.
     *
     * @return {@code true} if the event is initialized
     */
    boolean isInitialized() {
        return initialized_;
    }

    /**
     * Called at the end of the dispatch; there is no phase, no current target, and no path any more.
     * The target is not changed.
     *
     * @see <a href="https://dom.spec.whatwg.org/#concept-event-dispatch">DOM Standard - dispatch</a>
     */
    void endDispatch() {
        propagationPath_ = null;
        eventPhase_ = NONE;
        currentTarget_ = null;
    }

    /**
     * Resets the flags set by {@link #stopPropagation()} and {@link #stopImmediatePropagation()}. This is done
     * at the end of the dispatch; the event can be dispatched again.
     */
    void resetPropagationFlags() {
        stopPropagation_ = false;
        stopImmediatePropagation_ = false;
    }

    /**
     * Stops the event from propagating.
     */
    @JsxFunction
    public void stopPropagation() {
        stopPropagation_ = true;
    }

    /**
     * Returns whether event propagation is stopped.
     *
     * @return {@code true} if propagation is stopped
     */
    public boolean isPropagationStopped() {
        return stopPropagation_;
    }

    /**
     * Prevents other listeners of the same event from being called.
     */
    @JsxFunction
    public void stopImmediatePropagation() {
        stopImmediatePropagation_ = true;
        stopPropagation();
    }

    /**
     * Returns whether immediate event propagation is stopped.
     *
     * @return {@code true} if immediate propagation is stopped
     */
    public boolean isImmediatePropagationStopped() {
        return stopImmediatePropagation_;
    }

    /**
     * Handles the return values of property handlers.
     *
     * @param returnValue the return value returned by the property handler
     */
    void handlePropertyHandlerReturnValue(final Object returnValue) {
        if (Boolean.FALSE.equals(returnValue)) {
            preventDefault();
        }
    }

    /**
     * Returns the property name associated with the event.
     *
     * @return the property name associated with the event
     */
    public String getPropertyName() {
        return propertyName_;
    }

    /**
     * Initializes this event; the flags set by {@link #stopPropagation()}, {@link #stopImmediatePropagation()},
     * and {@link #preventDefault()} are reset. This does nothing while the event is dispatched.
     *
     * @param type the event type
     * @param bubbles whether or not the event should bubble
     * @param cancelable whether or not the event should be cancelable
     * @see <a href="https://dom.spec.whatwg.org/#dom-event-initevent">DOM Standard - initEvent()</a>
     */
    @JsxFunction(length = 1)
    public void initEvent(final String type, final boolean bubbles, final boolean cancelable) {
        if (isDispatched()) {
            return;
        }

        initialized_ = true;
        resetPropagationFlags();
        preventDefault_ = false;

        type_ = type;
        bubbles_ = bubbles;
        cancelable_ = cancelable;
    }

    /**
     * Cancels the event if it is cancelable, preventing the default action associated with it.
     * Calling this method for a non-cancelable event has no effect.
     */
    @JsxFunction
    public void preventDefault() {
        // preventDefault() has no effect in a passive listener
        if (isCancelable() && !inPassiveListener_) {
            preventDefault_ = true;
        }
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     * Marks that a passive listener is running (preventDefault() and returnValue = false have no effect).
     *
     * @param inPassiveListener the new state
     */
    public void setInPassiveListener(final boolean inPassiveListener) {
        inPassiveListener_ = inPassiveListener;
    }

    /**
     * Returns {@code true} if this event has been aborted via {@code preventDefault()} in
     * standards-compliant browsers.
     *
     * @param result the event handler result (if {@code false}, the event is considered aborted)
     * @return {@code true} if this event has been aborted
     */
    public boolean isAborted(final ScriptResult result) {
        return ScriptResult.isFalse(result) || preventDefault_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder(40);
        builder.append("Event ")
            .append(getType())
            .append(" (Current Target: ")
            .append(currentTarget_)
            .append(");");
        return builder.toString();
    }

    /**
     * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
     *
     * If we click on a label, we have to simulate a click on the element referenced by the {@code for} attribute.
     * To support this for special events, this method can be overridden.
     *
     * @return {@code false} in this default implementation
     */
    public boolean processLabelAfterBubbling() {
        return false;
    }

    /**
     * Returns the return value property.
     *
     * @return the return value
     */
    @JsxGetter
    @JsxAnyReturnType
    public Object getReturnValue() {
        return !preventDefault_;
    }

    /**
     * Sets the return value property.
     *
     * @param newValue the new return value
     */
    @JsxSetter
    public void setReturnValue(final Object newValue) {
        if (isCancelable() && !inPassiveListener_) {
            final boolean bool = !JavaScriptEngine.toBoolean(newValue);
            if (bool) {
                preventDefault_ = bool;
            }
        }
    }

    /**
     * Returns the {@code composed} property.
     *
     * @return {@code false} as the default implementation
     */
    @JsxGetter
    public boolean isComposed() {
        return composed_;
    }

    /**
     * Sets the composed flag.
     *
     * @param composed the new value
     */
    public void setComposed(final boolean composed) {
        composed_ = composed;
    }

    /**
     * Converts the value of a {@code relatedTarget} into an event target.
     *
     * @param value the value from the script
     * @param message the message of the TypeError if the value is not an event target
     * @return the event target or {@code null}
     */
    protected static EventTarget toEventTarget(final Object value, final String message) {
        if (isNullMissingOrUndefined(value)) {
            return null;
        }
        // window and document are proxied
        final Object target = value instanceof HtmlUnitScriptableProxy<?> proxy ? proxy.getDelegee() : value;
        if (target instanceof EventTarget eventTarget) {
            return eventTarget;
        }
        throw JavaScriptEngine.typeError(message);
    }

    /**
     * Reads the {@code relatedTarget} from the event init dictionary.
     *
     * @param details the event init dictionary (optional)
     * @param className the name of the event class
     * @return the related target or {@code null}
     */
    protected static EventTarget readRelatedTarget(final ScriptableObject details, final String className) {
        if (details == null || JavaScriptEngine.isUndefined(details)) {
            return null;
        }
        return toEventTarget(ScriptableObject.getProperty(details, "relatedTarget"),
                "Failed to construct '" + className + "': Failed to read the 'relatedTarget' property from '"
                    + className + "Init': Failed to convert value to 'EventTarget'.");
    }

    /**
     * Returns the event targets this event is dispatched to; the first one is the innermost.
     *
     * @return a new array with the event targets; empty if the event is not dispatched at the moment
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/Event/composedPath">MDN Documentation</a>
     */
    @JsxFunction
    public Scriptable composedPath() {
        if (propagationPath_ == null) {
            return JavaScriptEngine.newArray(getParentScope(), 0);
        }
        return JavaScriptEngine.newArray(getParentScope(), propagationPath_.toArray());
    }

    /**
     * Sets the event targets this event is dispatched to.
     *
     * @param propagationPath the event targets, starting with the innermost one;
     *        {@code null} if the dispatching is done
     */
    void setPropagationPath(final List<EventTarget> propagationPath) {
        propagationPath_ = propagationPath;
    }

    /**
     * Returns whether the given value indicates a missing or undefined property.
     *
     * @param value the value to check
     * @return {@code true} if the value is missing or undefined
     */
    protected static boolean isMissingOrUndefined(final Object value) {
        return value == Scriptable.NOT_FOUND || JavaScriptEngine.isUndefined(value);
    }

    /**
     * Returns whether the given value is {@code null}, missing, or undefined.
     *
     * @param value the value to check
     * @return {@code true} if the value is {@code null}, missing, or undefined
     */
    protected static boolean isNullMissingOrUndefined(final Object value) {
        return value == null || value == Scriptable.NOT_FOUND || JavaScriptEngine.isUndefined(value);
    }

    /**
     * Overridden because isTrusted is 'LegacyUnforgeable'.
     * {@inheritDoc}
     */
    @Override
    protected boolean isPermanent(final String name) {
        return "isTrusted".equals(name);
    }
}
