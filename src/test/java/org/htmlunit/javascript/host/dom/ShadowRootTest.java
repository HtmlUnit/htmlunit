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
package org.htmlunit.javascript.host.dom;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ShadowRoot} and the shadow DOM support in general.
 *
 * @author Ronald Brill
 */
public class ShadowRootTest extends WebDriverTestCase {

    /**
     * Element.attachShadow() with mode open.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"[object ShadowRoot]", "open", "true", "true", "true", "true"})
    public void attachShadowOpen() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  log(s);\n"
            + "  log(s.mode);\n"
            + "  log(s.host === host);\n"
            + "  log(host.shadowRoot === s);\n"
            + "  log(s instanceof DocumentFragment);\n"
            + "  log(s.nodeName == '#document-fragment');\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Element.attachShadow() with mode closed; shadowRoot is null.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"closed", "null", "true"})
    public void attachShadowClosed() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'closed'});\n"
            + "  log(s.mode);\n"
            + "  log(host.shadowRoot);\n"
            + "  log(s.host === host);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The default values of the ShadowRoot properties.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "named", "false", "false"})
    public void attachShadowDefaults() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  log(s.delegatesFocus);\n"
            + "  log(s.slotAssignment);\n"
            + "  log(s.clonable);\n"
            + "  log(s.serializable);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The ShadowRoot properties from the init dictionary.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "manual", "true", "true"})
    public void attachShadowInit() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open', delegatesFocus: true,\n"
            + "      slotAssignment: 'manual', clonable: true, serializable: true});\n"
            + "  log(s.delegatesFocus);\n"
            + "  log(s.slotAssignment);\n"
            + "  log(s.clonable);\n"
            + "  log(s.serializable);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * A second attachShadow() call fails.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "NotSupportedError/DOMException"})
    public void attachShadowTwice() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  log(host.attachShadow({mode: 'open'}).mode);\n"
            + "  host.attachShadow({mode: 'open'});\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * An input can't be a shadow host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("NotSupportedError/DOMException")
    public void attachShadowInvalidHost() throws Exception {
        final String script =
            "  document.createElement('input').attachShadow({mode: 'open'});\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * An element with a valid custom element name can be a shadow host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("open")
    public void attachShadowCustomElementName() throws Exception {
        final String script =
            "  log(document.createElement('my-element').attachShadow({mode: 'open'}).mode);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The mode is required.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void attachShadowWithoutMode() throws Exception {
        final String script =
            "  document.getElementById('host').attachShadow({});\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Only 'open' and 'closed' are valid modes.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void attachShadowInvalidMode() throws Exception {
        final String script =
            "  document.getElementById('host').attachShadow({mode: 'foo'});\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The init dictionary is required.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("TypeError")
    public void attachShadowWithoutArgument() throws Exception {
        final String script =
            "  document.getElementById('host').attachShadow();\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The innerHTML of the shadow root; the light DOM is not changed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<b id=\"b1\">x</b>", "1", "B", "null", "1", "light"})
    public void innerHTML() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b id=\"b1\">x</b>';\n"
            + "  log(s.innerHTML);\n"
            + "  log(s.childNodes.length);\n"
            + "  log(s.getElementById('b1').tagName);\n"
            + "  log(document.getElementById('b1'));\n"
            + "  log(host.childNodes.length);\n"
            + "  log(host.innerHTML.indexOf('b1') < 0 ? 'light' : 'shadow');\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The document does not find elements inside of the shadow tree.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "0", "B", "1"})
    public void querySelector() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b class=\"inner\">x</b>';\n"
            + "  log(document.querySelector('.inner'));\n"
            + "  log(document.getElementsByTagName('b').length);\n"
            + "  log(s.querySelector('.inner').tagName);\n"
            + "  log(s.querySelectorAll('b').length);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * ShadowRoot.getElementById() finds all descendants.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("I")
    public void getElementByIdNested() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b><i id=\"deep\">x</i></b>';\n"
            + "  log(s.getElementById('deep').tagName);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Node.getRootNode() with and without composed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true", "true"})
    public void getRootNode() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var b = s.firstChild;\n"
            + "  log(b.getRootNode() === s);\n"
            + "  log(b.getRootNode({composed: true}) === document);\n"
            + "  log(s.getRootNode() === s);\n"
            + "  log(host.getRootNode() === document);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Node.isConnected for nodes inside of a shadow tree.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "false", "true"})
    public void isConnected() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  log(s.firstChild.isConnected);\n"
            + "  var detached = document.createElement('div');\n"
            + "  var s2 = detached.attachShadow({mode: 'open'});\n"
            + "  s2.innerHTML = '<b>x</b>';\n"
            + "  log(s2.firstChild.isConnected);\n"
            + "  document.body.appendChild(detached);\n"
            + "  log(s2.firstChild.isConnected);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * A script appended to a connected shadow tree is executed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("executed")
    public void scriptInsideShadowRoot() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  var script = document.createElement('script');\n"
            + "  script.text = 'log(\"executed\");';\n"
            + "  s.appendChild(script);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * A click inside of the shadow tree is retargeted to the host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inner B B", "root B B", "host DIV DIV", "body DIV DIV"})
    public void clickRetargeting() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var b = s.firstChild;\n"
            + "  function handler(name) {\n"
            + "    return function(e) { log(name + ' ' + e.target.nodeName + ' ' + e.srcElement.nodeName); };\n"
            + "  }\n"
            + "  b.addEventListener('click', handler('inner'));\n"
            + "  s.addEventListener('click', handler('root'));\n"
            + "  host.addEventListener('click', handler('host'));\n"
            + "  document.body.addEventListener('click', handler('body'));\n"
            + "  b.click();\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * A not composed event does not leave the shadow tree.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inner", "root"})
    public void eventNotComposed() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var b = s.firstChild;\n"
            + "  b.addEventListener('foo', function(e) { log('inner'); });\n"
            + "  s.addEventListener('foo', function(e) { log('root'); });\n"
            + "  host.addEventListener('foo', function(e) { log('host'); });\n"
            + "  document.addEventListener('foo', function(e) { log('document'); });\n"
            + "  b.dispatchEvent(new Event('foo', {bubbles: true}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * A composed event leaves the shadow tree.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inner B", "root B", "host DIV", "document DIV"})
    public void eventComposed() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var b = s.firstChild;\n"
            + "  b.addEventListener('foo', function(e) { log('inner ' + e.target.nodeName); });\n"
            + "  s.addEventListener('foo', function(e) { log('root ' + e.target.nodeName); });\n"
            + "  host.addEventListener('foo', function(e) { log('host ' + e.target.nodeName); });\n"
            + "  document.addEventListener('foo', function(e) { log('document ' + e.target.nodeName); });\n"
            + "  b.dispatchEvent(new Event('foo', {bubbles: true, composed: true}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * A composed event that does not bubble is still fired at the host (at target).
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"inner 2", "host 2"})
    public void eventComposedNotBubbling() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var b = s.firstChild;\n"
            + "  b.addEventListener('foo', function(e) { log('inner ' + e.eventPhase); });\n"
            + "  s.addEventListener('foo', function(e) { log('root ' + e.eventPhase); });\n"
            + "  host.addEventListener('foo', function(e) { log('host ' + e.eventPhase); });\n"
            + "  document.addEventListener('foo', function(e) { log('document ' + e.eventPhase); });\n"
            + "  b.dispatchEvent(new Event('foo', {composed: true}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The capturing listeners for a composed event.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"document 1 DIV", "host 2 DIV", "root 1 B", "inner 2 B"})
    public void eventComposedCapture() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var b = s.firstChild;\n"
            + "  function handler(name) {\n"
            + "    return function(e) { log(name + ' ' + e.eventPhase + ' ' + e.target.nodeName); };\n"
            + "  }\n"
            + "  document.addEventListener('foo', handler('document'), true);\n"
            + "  host.addEventListener('foo', handler('host'), true);\n"
            + "  s.addEventListener('foo', handler('root'), true);\n"
            + "  b.addEventListener('foo', handler('inner'), true);\n"
            + "  b.dispatchEvent(new Event('foo', {composed: true}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The composed property of events.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"false", "true", "false", "true"})
    public void eventComposedProperty() throws Exception {
        final String script =
            "  log(new Event('foo').composed);\n"
            + "  log(new Event('foo', {composed: true}).composed);\n"
            + "  var e = document.createEvent('Event');\n"
            + "  e.initEvent('foo', true, true);\n"
            + "  log(e.composed);\n"
            + "  log(new CustomEvent('foo', {composed: true}).composed);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The click event fired by the browser is composed.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("true")
    public void clickComposed() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  host.addEventListener('click', function(e) { log(e.composed); });\n"
            + "  host.click();\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The target is cleared after the dispatch of an event that stays inside of the shadow tree.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "0"})
    public void eventTargetAfterDispatchNotComposed() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var e = new Event('foo', {bubbles: true});\n"
            + "  s.firstChild.dispatchEvent(e);\n"
            + "  log(e.target);\n"
            + "  log(e.composedPath().length);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The target after the dispatch of a composed event is the host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("DIV")
    public void eventTargetAfterDispatchComposed() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var e = new Event('foo', {bubbles: true, composed: true});\n"
            + "  s.firstChild.dispatchEvent(e);\n"
            + "  log(e.target.nodeName);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Event.composedPath() for an open shadow tree.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("B,#document-fragment,DIV,BODY,HTML,#document,[object Window]")
    public void composedPathOpen() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  function name(n) { return n.nodeName || ('' + n); }\n"
            + "  document.body.addEventListener('foo', function(e) { log(e.composedPath().map(name).join()); });\n"
            + "  s.firstChild.dispatchEvent(new Event('foo', {bubbles: true, composed: true}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Event.composedPath() hides the nodes of a closed shadow tree.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"B,#document-fragment,DIV,BODY,HTML,#document,[object Window]", "DIV,BODY,HTML,#document,[object Window]"})
    public void composedPathClosed() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'closed'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  function name(n) { return n.nodeName || ('' + n); }\n"
            + "  s.firstChild.addEventListener('foo', function(e) { log(e.composedPath().map(name).join()); });\n"
            + "  document.body.addEventListener('foo', function(e) { log(e.composedPath().map(name).join()); });\n"
            + "  s.firstChild.dispatchEvent(new Event('foo', {bubbles: true, composed: true}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Event.composedPath() for an event that does not leave the shadow tree.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("B,#document-fragment")
    public void composedPathNotComposed() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  function name(n) { return n.nodeName || ('' + n); }\n"
            + "  s.addEventListener('foo', function(e) { log(e.composedPath().map(name).join()); });\n"
            + "  s.firstChild.dispatchEvent(new Event('foo', {bubbles: true}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * An event fired at a slotted node propagates through the slot.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"slot SPAN", "root SPAN", "host SPAN"})
    public void eventFromLightDomThroughSlot() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<div><slot></slot></div>';\n"
            + "  s.querySelector('slot').addEventListener('foo', function(e) { log('slot ' + e.target.nodeName); });\n"
            + "  s.addEventListener('foo', function(e) { log('root ' + e.target.nodeName); });\n"
            + "  host.addEventListener('foo', function(e) { log('host ' + e.target.nodeName); });\n"
            + "  document.getElementById('light').dispatchEvent(new Event('foo', {bubbles: true}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The default slot gets all nodes without a slot attribute.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"2", "1", "SPAN", "true", "true"})
    public void slotDefault() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  host.appendChild(document.createTextNode('text'));\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<slot></slot>';\n"
            + "  var slot = s.firstChild;\n"
            + "  log(slot.assignedNodes().length);\n"
            + "  log(slot.assignedElements().length);\n"
            + "  log(slot.assignedElements()[0].tagName);\n"
            + "  log(document.getElementById('light').assignedSlot === slot);\n"
            + "  log(host.lastChild.assignedSlot === slot);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Named slots.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"n1", "1", "I", "0", "", "x"})
    public void slotNamed() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var i = document.createElement('i');\n"
            + "  i.slot = 'n1';\n"
            + "  host.appendChild(i);\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<slot name=\"n1\"></slot><slot name=\"n2\"></slot>';\n"
            + "  log(i.slot);\n"
            + "  log(s.firstChild.assignedNodes().length);\n"
            + "  log(s.firstChild.assignedNodes()[0].tagName);\n"
            + "  log(s.lastChild.assignedNodes().length);\n"
            + "  log(document.getElementById('light').slot);\n"
            + "  s.lastChild.name = 'x';\n"
            + "  log(s.lastChild.name);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * A node without matching slot is not assigned.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "0"})
    public void slotNotAssigned() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<slot name=\"other\"></slot>';\n"
            + "  log(document.getElementById('light').assignedSlot);\n"
            + "  log(s.firstChild.assignedNodes().length);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The assignedSlot is null for slots in closed shadow trees.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "1"})
    public void slotClosedAssignedSlot() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'closed'});\n"
            + "  s.innerHTML = '<slot></slot>';\n"
            + "  log(document.getElementById('light').assignedSlot);\n"
            + "  log(s.firstChild.assignedNodes().length);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The assignedNodes() with flatten returns the fallback content.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "fallback"})
    public void slotFallbackFlatten() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<slot name=\"none\">fallback</slot>';\n"
            + "  var slot = s.firstChild;\n"
            + "  log(slot.assignedNodes().length);\n"
            + "  log(slot.assignedNodes({flatten: true}).length);\n"
            + "  log(slot.assignedNodes({flatten: true})[0].data);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Manual slot assignment with HTMLSlotElement.assign().
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"0", "1", "SLOT", "0", "1"})
    public void slotManualAssignment() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open', slotAssignment: 'manual'});\n"
            + "  s.innerHTML = '<slot></slot><slot></slot>';\n"
            + "  var light = document.getElementById('light');\n"
            + "  log(s.firstChild.assignedNodes().length);\n"
            + "  s.firstChild.assign(light);\n"
            + "  log(s.firstChild.assignedNodes().length);\n"
            + "  log(light.assignedSlot.nodeName);\n"
            + "  s.lastChild.assign(light);\n"
            + "  log(s.firstChild.assignedNodes().length);\n"
            + "  log(s.lastChild.assignedNodes().length);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The active element inside of a shadow tree is retargeted to the host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"DIV", "INPUT", "null"})
    public void activeElement() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<input id=\"inp\">';\n"
            + "  s.firstChild.focus();\n"
            + "  log(document.activeElement.nodeName);\n"
            + "  log(s.activeElement.nodeName);\n"
            + "  log(document.createElement('div').attachShadow({mode: 'open'}).activeElement);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Element.getHTML() with and without serializableShadowRoots.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<span id=\"light\">light</span>",
             "<template shadowrootmode=\"open\""
                + " shadowrootserializable=\"\"><b>x</b></template><span"
                + " id=\"light\">light</span>",
             "<b>x</b>"})
    public void getHTML() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open', serializable: true});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  log(host.getHTML());\n"
            + "  log(host.getHTML({serializableShadowRoots: true}));\n"
            + "  log(s.getHTML());\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Element.getHTML() with explicit shadowRoots.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"<span id=\"light\">light</span>",
             "<template shadowrootmode=\"closed\"><b>x</b></template><span"
                + " id=\"light\">light</span>"})
    public void getHTMLShadowRoots() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'closed'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  log(host.getHTML({serializableShadowRoots: true}));\n"
            + "  log(host.getHTML({shadowRoots: [s]}));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * A clonable shadow root is cloned with the host.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "<b>x</b>"})
    public void cloneNodeClonable() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  log(host.cloneNode(true).shadowRoot);\n"
            + "  var host2 = document.createElement('div');\n"
            + "  host2.attachShadow({mode: 'open', clonable: true}).innerHTML = '<b>x</b>';\n"
            + "  log(host2.cloneNode(false).shadowRoot.innerHTML);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Declarative shadow DOM.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"open", "<b>shadow</b>", "light", "1", "false"})
    public void declarativeShadowRoot() throws Exception {
        final String script =
            "  var host = document.getElementById('dsd');\n"
            + "  log(host.shadowRoot.mode);\n"
            + "  log(host.shadowRoot.innerHTML);\n"
            + "  log(host.innerHTML);\n"
            + "  log(host.childNodes.length);\n"
            + "  log(host.shadowRoot.serializable);\n";
        test("<div id='dsd'><template"
                + " shadowrootmode='open'><b>shadow</b></template>light</div>", script);
    }

    /**
     * Declarative shadow DOM with all the attributes.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "true", "true"})
    public void declarativeShadowRootAttributes() throws Exception {
        final String script =
            "  var s = document.getElementById('dsd').shadowRoot;\n"
            + "  log(s.delegatesFocus);\n"
            + "  log(s.clonable);\n"
            + "  log(s.serializable);\n";
        test("<div id='dsd'><template shadowrootmode='open'"
                + " shadowrootdelegatesfocus shadowrootclonable"
                + " shadowrootserializable><b>shadow</b></template></div>", script);
    }

    /**
     * A closed declarative shadow root can be taken over by attachShadow().
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "closed", "0"})
    public void declarativeShadowRootClosed() throws Exception {
        final String script =
            "  var host = document.getElementById('dsd');\n"
            + "  log(host.shadowRoot);\n"
            + "  var s = host.attachShadow({mode: 'closed'});\n"
            + "  log(s.mode);\n"
            + "  log(s.childNodes.length);\n";
        test("<div id='dsd'><template"
                + " shadowrootmode='closed'><b>shadow</b></template></div>", script);
    }

    /**
     * A template with an invalid shadowrootmode stays a template.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "TEMPLATE"})
    public void declarativeShadowRootInvalidMode() throws Exception {
        final String script =
            "  var host = document.getElementById('dsd');\n"
            + "  log(host.shadowRoot);\n"
            + "  log(host.firstChild.nodeName);\n";
        test("<div id='dsd'><template"
                + " shadowrootmode='foo'><b>shadow</b></template></div>", script);
    }

    /**
     * Setting innerHTML does not create declarative shadow roots.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"null", "TEMPLATE"})
    public void declarativeShadowRootInnerHTML() throws Exception {
        final String script =
            "  var host = document.createElement('div');\n"
            + "  host.innerHTML = '<div><template shadowrootmode=\"open\"><b>x</b></template></div>';\n"
            + "  log(host.firstChild.shadowRoot);\n"
            + "  log(host.firstChild.firstChild.nodeName);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The innerText of the host contains only slotted light DOM nodes.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "light"})
    public void innerTextHost() throws Exception {
        final String script =
            "  var host = document.getElementById('host');\n"
            + "  var s = host.attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<i>shadow</i>';\n"
            + "  log(host.innerText);\n"
            + "  s.innerHTML = 'before<slot></slot>after';\n"
            + "  log(host.innerText);\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * Element.slot reflects the slot attribute.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"", "abc", "abc"})
    public void slotProperty() throws Exception {
        final String script =
            "  var e = document.createElement('div');\n"
            + "  log(e.slot);\n"
            + "  e.slot = 'abc';\n"
            + "  log(e.slot);\n"
            + "  log(e.getAttribute('slot'));\n";
        test("<div id='host'><span id='light'>light</span></div>", script);
    }

    /**
     * The styles of the document do not apply inside of the shadow tree. (NYI)
     * @throws Exception if the test fails
     */
    @Test
    @Alerts("rgb(0, 0, 255)")
    public void shadowRootStyleIsolation() throws Exception {
        final String script =
            "  var s = document.getElementById('host').attachShadow({mode: 'open'});\n"
            + "  s.innerHTML = '<b>x</b>';\n"
            + "  var b = s.firstChild;\n"
            + "  log(getComputedStyle(b).color);\n";
        test("<style>b { color: red; } #host { color: blue; }</style><div"
                + " id='host'><span id='light'>light</span></div>", script);
    }

    private void test(final String body, final String script) throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head></head><body>\n"
            + body + "\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  try {\n"
            + script
            + "  } catch(e) { logEx(e); }\n"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }
}
