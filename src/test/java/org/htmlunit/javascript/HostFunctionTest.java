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
package org.htmlunit.javascript;

import java.net.URL;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.util.MimeType;
import org.junit.jupiter.api.Test;

/**
 * Tests for the property {@code length} of the functions of the host objects ({@link HostFunction}).
 *
 * @author Ronald Brill
 */
public class HostFunctionTest extends WebDriverTestCase {

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after 0", "append 0", "before 0", "closest 1", "getAttribute 1", "getAttributeNS 2",
             "getAttributeNames 0", "getAttributeNode 1", "getAttributeNodeNS 2", "getBoundingClientRect 0",
             "getClientRects 0", "getElementsByClassName 1", "getElementsByTagName 1", "getElementsByTagNameNS 2",
             "getHTML 0", "hasAttribute 1", "hasAttributeNS 2", "hasAttributes 0", "insertAdjacentElement 2",
             "insertAdjacentHTML 2", "insertAdjacentText 2", "matches 1", "moveBefore 2", "prepend 0",
             "querySelector 1", "querySelectorAll 1", "remove 0", "removeAttribute 1", "removeAttributeNS 2",
             "removeAttributeNode 1", "replaceChildren 0", "replaceWith 0", "scroll 0", "scrollBy 0",
             "scrollIntoView 0", "scrollTo 0", "setAttribute 2", "setAttributeNS 3", "setAttributeNode 1",
             "setAttributeNodeNS 1", "toggleAttribute 1", "webkitMatchesSelector 1"})
    public void element() throws Exception {
        functionLength("Element.prototype", "after", "append", "before", "closest", "getAttribute", "getAttributeNS",
                "getAttributeNames", "getAttributeNode", "getAttributeNodeNS", "getBoundingClientRect",
                "getClientRects", "getElementsByClassName", "getElementsByTagName", "getElementsByTagNameNS",
                "getHTML", "hasAttribute", "hasAttributeNS", "hasAttributes", "insertAdjacentElement",
                "insertAdjacentHTML", "insertAdjacentText", "matches", "moveBefore", "prepend", "querySelector",
                "querySelectorAll", "remove", "removeAttribute", "removeAttributeNS", "removeAttributeNode",
                "replaceChildren", "replaceWith", "scroll", "scrollBy", "scrollIntoView", "scrollTo", "setAttribute",
                "setAttributeNS", "setAttributeNode", "setAttributeNodeNS", "toggleAttribute", "webkitMatchesSelector");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("load 1")
    public void fontFaceSet() throws Exception {
        functionLength("FontFaceSet.prototype", "load");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"back 0", "forward 0", "go 0", "pushState 2", "replaceState 2"})
    public void history() throws Exception {
        functionLength("History.prototype", "back", "forward", "go", "pushState", "replaceState");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"close 0", "postMessage 1", "start 0"})
    public void messagePort() throws Exception {
        functionLength("MessagePort.prototype", "close", "postMessage", "start");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"javaEnabled 0", "sendBeacon 1"})
    public void navigator() throws Exception {
        functionLength("Navigator.prototype", "javaEnabled", "sendBeacon");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"disconnect 0", "observe 0", "takeRecords 0"})
    public void performanceObserver() throws Exception {
        functionLength("PerformanceObserver.prototype", "disconnect", "observe", "takeRecords");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"item 1", "namedItem 1", "refresh 0"})
    public void pluginArray() throws Exception {
        functionLength("PluginArray.prototype", "item", "namedItem", "refresh");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cancel 0", "getReader 0"})
    public void readableStream() throws Exception {
        functionLength("ReadableStream.prototype", "cancel", "getReader");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cancel 0", "read 0", "releaseLock 0"})
    public void readableStreamDefaultReader() throws Exception {
        functionLength("ReadableStreamDefaultReader.prototype", "cancel", "read", "releaseLock");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"clear 0", "getItem 1", "key 1", "removeItem 1", "setItem 2"})
    public void storage() throws Exception {
        functionLength("Storage.prototype", "clear", "getItem", "key", "removeItem", "setItem");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("decode 0")
    public void textDecoder() throws Exception {
        functionLength("TextDecoder.prototype", "decode");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("encode 0")
    public void textEncoder() throws Exception {
        functionLength("TextEncoder.prototype", "encode");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"append 2", "delete 1", "entries 0", "forEach 1", "get 1", "getAll 1", "has 1", "keys 0", "set 2",
             "toString 0", "values 0"})
    public void urlSearchParams() throws Exception {
        functionLength("URLSearchParams.prototype", "append", "delete", "entries", "forEach", "get", "getAll", "has",
                "keys", "set", "toString", "values");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"close 0", "send 1"})
    public void webSocket() throws Exception {
        functionLength("WebSocket.prototype", "close", "send");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"alert 0", "atob 1", "blur 0", "btoa 1", "cancelAnimationFrame 1", "captureEvents 0", "clearInterval 0",
             "clearTimeout 0", "close 0", "confirm 0", "decodeURI 1", "decodeURIComponent 1", "encodeURI 1",
             "encodeURIComponent 1", "escape 1", "eval 1", "fetch 1", "find 0", "focus 0", "getComputedStyle 1",
             "getSelection 0", "isFinite 1", "isNaN 1", "matchMedia 1", "moveBy 2", "moveTo 2", "open 0",
             "parseFloat 1", "parseInt 2", "postMessage 1", "print 0", "prompt 0", "queueMicrotask 1",
             "releaseEvents 0", "requestAnimationFrame 1", "resizeBy 2", "resizeTo 2", "scroll 0", "scrollBy 0",
             "scrollTo 0", "setInterval 1", "setTimeout 1", "stop 0", "unescape 1", "webkitURL 1"})
    public void window() throws Exception {
        functionLength("window", "alert", "atob", "blur", "btoa", "cancelAnimationFrame", "captureEvents",
                "clearInterval", "clearTimeout", "close", "confirm", "decodeURI", "decodeURIComponent", "encodeURI",
                "encodeURIComponent", "escape", "eval", "fetch", "find", "focus", "getComputedStyle", "getSelection",
                "isFinite", "isNaN", "matchMedia", "moveBy", "moveTo", "open", "parseFloat", "parseInt",
                "postMessage", "print", "prompt", "queueMicrotask", "releaseEvents", "requestAnimationFrame",
                "resizeBy", "resizeTo", "scroll", "scrollBy", "scrollTo", "setInterval", "setTimeout", "stop",
                "unescape", "webkitURL");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("abort 0")
    public void abortController() throws Exception {
        functionLength("AbortController.prototype", "abort");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("throwIfAborted 0")
    public void abortSignal() throws Exception {
        functionLength("AbortSignal.prototype", "throwIfAborted");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"abort 0", "any 1", "timeout 1"})
    public void abortSignalStatic() throws Exception {
        functionLength("AbortSignal", "abort", "any", "timeout");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"arc 5", "arcTo 5", "beginPath 0", "bezierCurveTo 6", "clearRect 4", "clip 0", "closePath 0",
             "createImageData 1", "createLinearGradient 4", "createPattern 2", "createRadialGradient 6",
             "drawImage 3", "ellipse 7", "fill 0", "fillRect 4", "fillText 3", "getImageData 4", "getLineDash 0",
             "isPointInPath 2", "isPointInStroke 2", "lineTo 2", "measureText 1", "moveTo 2", "putImageData 3",
             "quadraticCurveTo 4", "rect 4", "restore 0", "rotate 1", "roundRect 4", "save 0", "scale 2",
             "setLineDash 1", "setTransform 0", "stroke 0", "strokeRect 4", "strokeText 3", "transform 6",
             "translate 2"})
    public void canvasRenderingContext2D() throws Exception {
        functionLength("CanvasRenderingContext2D.prototype", "arc", "arcTo", "beginPath", "bezierCurveTo",
                "clearRect", "clip", "closePath", "createImageData", "createLinearGradient", "createPattern",
                "createRadialGradient", "drawImage", "ellipse", "fill", "fillRect", "fillText", "getImageData",
                "getLineDash", "isPointInPath", "isPointInStroke", "lineTo", "measureText", "moveTo", "putImageData",
                "quadraticCurveTo", "rect", "restore", "rotate", "roundRect", "save", "scale", "setLineDash",
                "setTransform", "stroke", "strokeRect", "strokeText", "transform", "translate");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"addPath 1", "arc 5", "arcTo 5", "bezierCurveTo 6", "closePath 0", "ellipse 7", "lineTo 2", "moveTo 2",
             "quadraticCurveTo 4", "rect 4", "roundRect 4"})
    public void path2D() throws Exception {
        functionLength("Path2D.prototype", "addPath", "arc", "arcTo", "bezierCurveTo", "closePath", "ellipse",
                "lineTo", "moveTo", "quadraticCurveTo", "rect", "roundRect");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"decrypt 3", "deriveBits 2", "deriveKey 5", "digest 2", "encrypt 3", "exportKey 2", "generateKey 3",
             "importKey 5", "sign 3", "unwrapKey 7", "verify 4", "wrapKey 4"})
    public void subtleCrypto() throws Exception {
        functionLength("SubtleCrypto.prototype", "decrypt", "deriveBits", "deriveKey", "digest", "encrypt",
                "exportKey", "generateKey", "importKey", "sign", "unwrapKey", "verify", "wrapKey");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"deleteRule 1", "insertRule 1"})
    public void cssGroupingRule() throws Exception {
        functionLength("CSSGroupingRule.prototype", "deleteRule", "insertRule");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"getPropertyPriority 1", "getPropertyValue 1", "item 1", "removeProperty 1", "setProperty 2"})
    public void cssStyleDeclaration() throws Exception {
        functionLength("CSSStyleDeclaration.prototype", "getPropertyPriority", "getPropertyValue", "item",
                "removeProperty", "setProperty");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"addRule 0", "deleteRule 1", "insertRule 1", "removeRule 0"})
    public void cssStyleSheet() throws Exception {
        functionLength("CSSStyleSheet.prototype", "addRule", "deleteRule", "insertRule", "removeRule");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after 0", "appendData 1", "before 0", "deleteData 2", "insertData 2", "remove 0", "replaceData 3",
             "replaceWith 0", "substringData 2"})
    public void characterData() throws Exception {
        functionLength("CharacterData.prototype", "after", "appendData", "before", "deleteData", "insertData",
                "remove", "replaceData", "replaceWith", "substringData");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"createDocument 2", "createDocumentType 3", "createHTMLDocument 0", "hasFeature 0"})
    public void domImplementation() throws Exception {
        functionLength("DOMImplementation.prototype", "createDocument", "createDocumentType", "createHTMLDocument",
                "hasFeature");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"invertSelf 0", "multiplySelf 0", "preMultiplySelf 0", "rotateAxisAngleSelf 0",
             "rotateFromVectorSelf 0", "rotateSelf 0", "scale3dSelf 0", "scaleSelf 0", "setMatrixValue 1",
             "skewXSelf 0", "skewYSelf 0", "translateSelf 0"})
    public void domMatrix() throws Exception {
        functionLength("DOMMatrix.prototype", "invertSelf", "multiplySelf", "preMultiplySelf", "rotateAxisAngleSelf",
                "rotateFromVectorSelf", "rotateSelf", "scale3dSelf", "scaleSelf", "setMatrixValue", "skewXSelf",
                "skewYSelf", "translateSelf");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"fromFloat32Array 1", "fromFloat64Array 1", "fromMatrix 0"})
    public void domMatrixStatic() throws Exception {
        functionLength("DOMMatrix", "fromFloat32Array", "fromFloat64Array", "fromMatrix");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"flipX 0", "flipY 0", "inverse 0", "multiply 0", "rotate 0", "rotateAxisAngle 0", "rotateFromVector 0",
             "scale 0", "scale3d 0", "scaleNonUniform 0", "skewX 0", "skewY 0", "toFloat32Array 0",
             "toFloat64Array 0", "toJSON 0", "toString 0", "transformPoint 0", "translate 0"})
    public void domMatrixReadOnly() throws Exception {
        functionLength("DOMMatrixReadOnly.prototype", "flipX", "flipY", "inverse", "multiply", "rotate",
                "rotateAxisAngle", "rotateFromVector", "scale", "scale3d", "scaleNonUniform", "skewX", "skewY",
                "toFloat32Array", "toFloat64Array", "toJSON", "toString", "transformPoint", "translate");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"fromFloat32Array 1", "fromFloat64Array 1", "fromMatrix 0"})
    public void domMatrixReadOnlyStatic() throws Exception {
        functionLength("DOMMatrixReadOnly", "fromFloat32Array", "fromFloat64Array", "fromMatrix");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromPoint 0")
    public void domPointStatic() throws Exception {
        functionLength("DOMPoint", "fromPoint");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("toJSON 0")
    public void domPointReadOnly() throws Exception {
        functionLength("DOMPointReadOnly.prototype", "toJSON");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromPoint 0")
    public void domPointReadOnlyStatic() throws Exception {
        functionLength("DOMPointReadOnly", "fromPoint");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromRect 0")
    public void domRectStatic() throws Exception {
        functionLength("DOMRect", "fromRect");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("toJSON 0")
    public void domRectReadOnly() throws Exception {
        functionLength("DOMRectReadOnly.prototype", "toJSON");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("fromRect 0")
    public void domRectReadOnlyStatic() throws Exception {
        functionLength("DOMRectReadOnly", "fromRect");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"add 0", "contains 1", "entries 0", "forEach 1", "item 1", "keys 0", "remove 0", "replace 2",
             "supports 1", "toString 0", "toggle 1", "values 0"})
    public void domTokenList() throws Exception {
        functionLength("DOMTokenList.prototype", "add", "contains", "entries", "forEach", "item", "keys", "remove",
                "replace", "supports", "toString", "toggle", "values");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"adoptNode 1", "append 0", "captureEvents 0", "clear 0", "close 0", "createAttribute 1",
             "createCDATASection 1", "createComment 1", "createDocumentFragment 0", "createElement 1",
             "createElementNS 2", "createEvent 1", "createExpression 1", "createNSResolver 1",
             "createNodeIterator 1", "createProcessingInstruction 2", "createRange 0", "createTextNode 1",
             "createTreeWalker 1", "elementFromPoint 2", "evaluate 2", "execCommand 1", "getElementById 1",
             "getElementsByClassName 1", "getElementsByName 1", "getElementsByTagName 1", "getElementsByTagNameNS 2",
             "getSelection 0", "hasFocus 0", "importNode 1", "moveBefore 2", "open 0", "prepend 0",
             "queryCommandEnabled 1", "queryCommandSupported 1", "querySelector 1", "querySelectorAll 1",
             "releaseEvents 0", "replaceChildren 0", "write 0", "writeln 0"})
    public void document() throws Exception {
        functionLength("Document.prototype", "adoptNode", "append", "captureEvents", "clear", "close",
                "createAttribute", "createCDATASection", "createComment", "createDocumentFragment", "createElement",
                "createElementNS", "createEvent", "createExpression", "createNSResolver", "createNodeIterator",
                "createProcessingInstruction", "createRange", "createTextNode", "createTreeWalker",
                "elementFromPoint", "evaluate", "execCommand", "getElementById", "getElementsByClassName",
                "getElementsByName", "getElementsByTagName", "getElementsByTagNameNS", "getSelection", "hasFocus",
                "importNode", "moveBefore", "open", "prepend", "queryCommandEnabled", "queryCommandSupported",
                "querySelector", "querySelectorAll", "releaseEvents", "replaceChildren", "write", "writeln");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"append 0", "getElementById 1", "moveBefore 2", "prepend 0", "querySelector 1", "querySelectorAll 1",
             "replaceChildren 0"})
    public void documentFragment() throws Exception {
        functionLength("DocumentFragment.prototype", "append", "getElementById", "moveBefore", "prepend",
                "querySelector", "querySelectorAll", "replaceChildren");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"after 0", "before 0", "remove 0", "replaceWith 0"})
    public void documentType() throws Exception {
        functionLength("DocumentType.prototype", "after", "before", "remove", "replaceWith");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"disconnect 0", "observe 1", "takeRecords 0"})
    public void mutationObserver() throws Exception {
        functionLength("MutationObserver.prototype", "disconnect", "observe", "takeRecords");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"appendChild 1", "cloneNode 0", "compareDocumentPosition 1", "contains 1", "getRootNode 0",
             "hasChildNodes 0", "insertBefore 2", "isDefaultNamespace 1", "isEqualNode 1", "isSameNode 1",
             "lookupNamespaceURI 1", "lookupPrefix 1", "normalize 0", "removeChild 1", "replaceChild 2"})
    public void node() throws Exception {
        functionLength("Node.prototype", "appendChild", "cloneNode", "compareDocumentPosition", "contains",
                "getRootNode", "hasChildNodes", "insertBefore", "isDefaultNamespace", "isEqualNode", "isSameNode",
                "lookupNamespaceURI", "lookupPrefix", "normalize", "removeChild", "replaceChild");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"entries 0", "forEach 1", "item 1", "keys 0", "values 0"})
    public void nodeList() throws Exception {
        functionLength("NodeList.prototype", "entries", "forEach", "item", "keys", "values");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"cloneContents 0", "cloneRange 0", "collapse 0", "compareBoundaryPoints 2", "comparePoint 2",
             "createContextualFragment 1", "deleteContents 0", "detach 0", "extractContents 0",
             "getBoundingClientRect 0", "getClientRects 0", "insertNode 1", "intersectsNode 1", "isPointInRange 2",
             "selectNode 1", "selectNodeContents 1", "setEnd 2", "setEndAfter 1", "setEndBefore 1", "setStart 2",
             "setStartAfter 1", "setStartBefore 1", "surroundContents 1", "toString 0"})
    public void range() throws Exception {
        functionLength("Range.prototype", "cloneContents", "cloneRange", "collapse", "compareBoundaryPoints",
                "comparePoint", "createContextualFragment", "deleteContents", "detach", "extractContents",
                "getBoundingClientRect", "getClientRects", "insertNode", "intersectsNode", "isPointInRange",
                "selectNode", "selectNodeContents", "setEnd", "setEndAfter", "setEndBefore", "setStart",
                "setStartAfter", "setStartBefore", "surroundContents", "toString");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"addRange 1", "collapse 1", "collapseToEnd 0", "collapseToStart 0", "empty 0", "extend 1",
             "getRangeAt 1", "removeAllRanges 0", "removeRange 1", "selectAllChildren 1", "toString 0"})
    public void selection() throws Exception {
        functionLength("Selection.prototype", "addRange", "collapse", "collapseToEnd", "collapseToStart", "empty",
                "extend", "getRangeAt", "removeAllRanges", "removeRange", "selectAllChildren", "toString");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"createExpression 1", "createNSResolver 1", "evaluate 2"})
    public void xPathEvaluator() throws Exception {
        functionLength("XPathEvaluator.prototype", "createExpression", "createNSResolver", "evaluate");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("evaluate 1")
    public void xPathExpression() throws Exception {
        functionLength("XPathExpression.prototype", "evaluate");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("initCustomEvent 1")
    public void customEvent() throws Exception {
        functionLength("CustomEvent.prototype", "initCustomEvent");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"composedPath 0", "initEvent 1", "preventDefault 0", "stopImmediatePropagation 0", "stopPropagation 0"})
    public void event() throws Exception {
        functionLength("Event.prototype", "composedPath", "initEvent", "preventDefault", "stopImmediatePropagation",
                "stopPropagation");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"addEventListener 2", "dispatchEvent 1", "removeEventListener 2"})
    public void eventTarget() throws Exception {
        functionLength("EventTarget.prototype", "addEventListener", "dispatchEvent", "removeEventListener");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"getModifierState 1", "initKeyboardEvent 1"})
    public void keyboardEvent() throws Exception {
        functionLength("KeyboardEvent.prototype", "getModifierState", "initKeyboardEvent");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("initMessageEvent 1")
    public void messageEvent() throws Exception {
        functionLength("MessageEvent.prototype", "initMessageEvent");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"getModifierState 1", "initMouseEvent 1"})
    public void mouseEvent() throws Exception {
        functionLength("MouseEvent.prototype", "getModifierState", "initMouseEvent");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("initUIEvent 1")
    public void uiEvent() throws Exception {
        functionLength("UIEvent.prototype", "initUIEvent");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"append 2", "delete 1", "entries 0", "forEach 1", "get 1", "getSetCookie 0", "has 1", "keys 0", "set 2",
             "values 0"})
    public void headers() throws Exception {
        functionLength("Headers.prototype", "append", "delete", "entries", "forEach", "get", "getSetCookie", "has",
                "keys", "set", "values");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"arrayBuffer 0", "blob 0", "bytes 0", "clone 0", "formData 0", "json 0", "text 0"})
    public void response() throws Exception {
        functionLength("Response.prototype", "arrayBuffer", "blob", "bytes", "clone", "formData", "json", "text");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"error 0", "json 1", "redirect 1"})
    public void responseStatic() throws Exception {
        functionLength("Response", "error", "json", "redirect");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"arrayBuffer 0", "slice 0", "stream 0", "text 0"})
    public void blob() throws Exception {
        functionLength("Blob.prototype", "arrayBuffer", "slice", "stream", "text");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"readAsArrayBuffer 1", "readAsDataURL 1", "readAsText 1"})
    public void fileReader() throws Exception {
        functionLength("FileReader.prototype", "readAsArrayBuffer", "readAsDataURL", "readAsText");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"clearWatch 1", "getCurrentPosition 1", "watchPosition 1"})
    public void geolocation() throws Exception {
        functionLength("Geolocation.prototype", "clearWatch", "getCurrentPosition", "watchPosition");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"item 0", "namedItem 1"})
    public void htmlAllCollection() throws Exception {
        functionLength("HTMLAllCollection.prototype", "item", "namedItem");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"getContext 1", "toBlob 1", "toDataURL 0"})
    public void htmlCanvasElement() throws Exception {
        functionLength("HTMLCanvasElement.prototype", "getContext", "toBlob", "toDataURL");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"close 0", "show 0", "showModal 0"})
    public void htmlDialogElement() throws Exception {
        functionLength("HTMLDialogElement.prototype", "close", "show", "showModal");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"blur 0", "click 0", "focus 0", "hidePopover 0", "showPopover 0", "togglePopover 0"})
    public void htmlElement() throws Exception {
        functionLength("HTMLElement.prototype", "blur", "click", "focus", "hidePopover", "showPopover",
                "togglePopover");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"checkValidity 0", "reportValidity 0", "requestSubmit 0", "reset 0", "submit 0"})
    public void htmlFormElement() throws Exception {
        functionLength("HTMLFormElement.prototype", "checkValidity", "reportValidity", "requestSubmit", "reset",
                "submit");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"checkValidity 0", "reportValidity 0", "select 0", "setCustomValidity 1", "setRangeText 1",
             "setSelectionRange 2", "stepDown 0", "stepUp 0"})
    public void htmlInputElement() throws Exception {
        functionLength("HTMLInputElement.prototype", "checkValidity", "reportValidity", "select",
                "setCustomValidity", "setRangeText", "setSelectionRange", "stepDown", "stepUp");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"add 1", "item 1", "remove 1"})
    public void htmlOptionsCollection() throws Exception {
        functionLength("HTMLOptionsCollection.prototype", "add", "item", "remove");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"add 1", "checkValidity 0", "item 1", "namedItem 1", "remove 0", "reportValidity 0",
             "setCustomValidity 1"})
    public void htmlSelectElement() throws Exception {
        functionLength("HTMLSelectElement.prototype", "add", "checkValidity", "item", "namedItem", "remove",
                "reportValidity", "setCustomValidity");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"createCaption 0", "createTBody 0", "createTHead 0", "deleteCaption 0", "deleteRow 1", "deleteTHead 0",
             "insertRow 0"})
    public void htmlTableElement() throws Exception {
        functionLength("HTMLTableElement.prototype", "createCaption", "createTBody", "createTHead", "deleteCaption",
                "deleteRow", "deleteTHead", "insertRow");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"deleteCell 1", "insertCell 0"})
    public void htmlTableRowElement() throws Exception {
        functionLength("HTMLTableRowElement.prototype", "deleteCell", "insertCell");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"deleteRow 1", "insertRow 0"})
    public void htmlTableSectionElement() throws Exception {
        functionLength("HTMLTableSectionElement.prototype", "deleteRow", "insertRow");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"checkValidity 0", "reportValidity 0", "select 0", "setCustomValidity 1", "setRangeText 1",
             "setSelectionRange 2"})
    public void htmlTextAreaElement() throws Exception {
        functionLength("HTMLTextAreaElement.prototype", "checkValidity", "reportValidity", "select",
                "setCustomValidity", "setRangeText", "setSelectionRange");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("includes 1")
    public void idbKeyRange() throws Exception {
        functionLength("IDBKeyRange.prototype", "includes");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"bound 2", "lowerBound 1", "only 1", "upperBound 1"})
    public void idbKeyRangeStatic() throws Exception {
        functionLength("IDBKeyRange", "bound", "lowerBound", "only", "upperBound");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("connect 1")
    public void audioNode() throws Exception {
        functionLength("AudioNode.prototype", "connect");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"createBuffer 3", "createBufferSource 0", "createGain 0", "decodeAudioData 1"})
    public void baseAudioContext() throws Exception {
        functionLength("BaseAudioContext.prototype", "createBuffer", "createBufferSource", "createGain",
                "decodeAudioData");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"getEntries 0", "getEntriesByName 1", "getEntriesByType 1", "now 0"})
    public void performance() throws Exception {
        functionLength("Performance.prototype", "getEntries", "getEntriesByName", "getEntriesByType", "now");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"create 0", "get 0", "preventSilentAccess 0", "store 1"})
    public void credentialsContainer() throws Exception {
        functionLength("CredentialsContainer.prototype", "create", "get", "preventSilentAccess", "store");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"getClientExtensionResults 0", "toJSON 0"})
    public void publicKeyCredential() throws Exception {
        functionLength("PublicKeyCredential.prototype", "getClientExtensionResults", "toJSON");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"isConditionalMediationAvailable 0", "isUserVerifyingPlatformAuthenticatorAvailable 0",
             "parseCreationOptionsFromJSON 1", "parseRequestOptionsFromJSON 1"})
    public void publicKeyCredentialStatic() throws Exception {
        functionLength("PublicKeyCredential", "isConditionalMediationAvailable",
                "isUserVerifyingPlatformAuthenticatorAvailable", "parseCreationOptionsFromJSON",
                "parseRequestOptionsFromJSON");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"append 2", "delete 1", "entries 0", "forEach 1", "get 1", "getAll 1", "has 1", "keys 0", "set 2",
             "values 0"})
    public void formData() throws Exception {
        functionLength("FormData.prototype", "append", "delete", "entries", "forEach", "get", "getAll", "has",
                "keys", "set", "values");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"abort 0", "getAllResponseHeaders 0", "getResponseHeader 1", "open 2", "overrideMimeType 1", "send 0",
             "setRequestHeader 2"})
    public void xmlHttpRequest() throws Exception {
        functionLength("XMLHttpRequest.prototype", "abort", "getAllResponseHeaders", "getResponseHeader", "open",
                "overrideMimeType", "send", "setRequestHeader");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"assign 1", "reload 0", "replace 1", "toString 0"})
    public void locationObject() throws Exception {
        functionLength("location", "assign", "reload", "replace", "toString");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "false", "false", "true"})
    public void lengthDescriptor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head><body><script>\n"
            + "  var d = Object.getOwnPropertyDescriptor(Node.prototype.insertBefore, 'length');\n"
            + "  log(d.value);\n"
            + "  log(d.writable);\n"
            + "  log(d.enumerable);\n"
            + "  log(d.configurable);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "2", "<b></b><i></i>"})
    public void optionalArgumentsStillPassed() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head><body><script>\n"
            + "  var e = document.createElement('p');\n"
            + "  log(e.append.length);\n"
            + "  e.append(document.createElement('b'), document.createElement('i'));\n"
            + "  log(e.childNodes.length);\n"
            + "  log(e.innerHTML);\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"fetch 1", "importScripts 0", "postMessage 1", "setInterval 1", "setTimeout 1"})
    public void worker() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var worker = new Worker('worker.js');\n"
            + "  worker.onmessage = function(e) { e.data.forEach(function(l) { log(l); }); };\n"
            + "</script></body></html>";

        final String js = "var names = ['fetch', 'importScripts', 'postMessage', 'setInterval', 'setTimeout'];\n"
            + "postMessage(names.map(function(n) { return n + ' ' + self[n].length; }));\n";
        getMockWebConnection().setResponse(new URL(URL_FIRST, "worker.js"), js, MimeType.TEXT_JAVASCRIPT);

        loadPage2(html);
        verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
    }

    /**
     * Logs the length of the functions.
     *
     * @param object the object the functions are defined for
     * @param functions the names of the functions
     * @throws Exception if the test fails
     */
    private void functionLength(final String object, final String... functions) throws Exception {
        final String names = Arrays.stream(functions).map(n -> "'" + n + "'").collect(Collectors.joining(", "));
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "</script></head><body><script>\n"
            + "  [" + names + "].forEach(function(n) { log(n + ' ' + " + object + "[n].length); });\n"
            + "</script></body></html>";

        loadPageVerifyTitle2(html);
    }
}
