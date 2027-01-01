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

import static org.htmlunit.BrowserVersionFeatures.JS_EVENT_KEYBOARD_CTOR_WHICH;
import static org.htmlunit.BrowserVersionFeatures.KEYBOARD_EVENT_OEM_KEY_CODES;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF;
import static org.htmlunit.javascript.configuration.SupportedBrowser.FF_ESR;

import java.util.HashMap;
import java.util.Map;

import org.htmlunit.Page;
import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.Function;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.html.DomNode;
import org.htmlunit.javascript.JavaScriptEngine;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;

/**
 * JavaScript host object for {@code KeyboardEvent}.
 *
 * @author Ahmed Ashour
 * @author Frank Danek
 * @author Ronald Brill
 * @author Joerg Werner
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/KeyboardEvent">MDN Documentation</a>
 */
@JsxClass
public class KeyboardEvent extends UIEvent {

    /** Constant for {@code DOM_KEY_LOCATION_STANDARD}. */
    @JsxConstant
    public static final int DOM_KEY_LOCATION_STANDARD = 0;

    /** Constant for {@code DOM_KEY_LOCATION_LEFT}. */
    @JsxConstant
    public static final int DOM_KEY_LOCATION_LEFT = 1;

    /** Constant for {@code DOM_KEY_LOCATION_RIGHT}. */
    @JsxConstant
    public static final int DOM_KEY_LOCATION_RIGHT = 2;

    /** Constant for {@code DOM_KEY_LOCATION_NUMPAD}. */
    @JsxConstant
    public static final int DOM_KEY_LOCATION_NUMPAD = 3;

    /** Constant for {@code DOM_VK_CANCEL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CANCEL = 3;

    /** Constant for {@code DOM_VK_HELP}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_HELP = 6;

    /** Constant for {@code DOM_VK_BACK_SPACE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_BACK_SPACE = 8;

    /** Constant for {@code DOM_VK_TAB}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_TAB = 9;

    /** Constant for {@code DOM_VK_CLEAR}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CLEAR = 12;

    /** Constant for {@code DOM_VK_RETURN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_RETURN = 13;

    /** Constant for {@code DOM_VK_SHIFT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SHIFT = 16;

    /** Constant for {@code DOM_VK_CONTROL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CONTROL = 17;

    /** Constant for {@code DOM_VK_ALT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_ALT = 18;

    /** Constant for {@code DOM_VK_PAUSE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PAUSE = 19;

    /** Constant for {@code DOM_VK_CAPS_LOCK}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CAPS_LOCK = 20;

    /** Constant for {@code DOM_VK_HANGUL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_HANGUL = 21;

    /** Constant for {@code DOM_VK_KANA}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_KANA = 21;

    /** Constant for {@code DOM_VK_EISU}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_EISU = 22;

    /** Constant for {@code DOM_VK_FINAL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_FINAL = 24;

    /** Constant for {@code DOM_VK_JUNJA}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_JUNJA = 23;

    /** Constant for {@code DOM_VK_HANJA}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_HANJA = 25;

    /** Constant for {@code DOM_VK_KANJI}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_KANJI = 25;

    /** Constant for {@code DOM_VK_ESCAPE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_ESCAPE = 27;

    /** Constant for {@code DOM_VK_CONVERT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CONVERT = 28;

    /** Constant for {@code DOM_VK_NONCONVERT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NONCONVERT = 29;

    /** Constant for {@code DOM_VK_ACCEPT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_ACCEPT = 30;

    /** Constant for {@code DOM_VK_MODECHANGE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_MODECHANGE = 31;

    /** Constant for {@code DOM_VK_SPACE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SPACE = 32;

    /** Constant for {@code DOM_VK_PAGE_UP}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PAGE_UP = 33;

    /** Constant for {@code DOM_VK_PAGE_DOWN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PAGE_DOWN = 34;

    /** Constant for {@code DOM_VK_END}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_END = 35;

    /** Constant for {@code DOM_VK_HOME}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_HOME = 36;

    /** Constant for {@code DOM_VK_LEFT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_LEFT = 37;

    /** Constant for {@code DOM_VK_UP}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_UP = 38;

    /** Constant for {@code DOM_VK_RIGHT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_RIGHT = 39;

    /** Constant for {@code DOM_VK_SELECT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SELECT = 41;

    /** Constant for {@code DOM_VK_DOWN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_DOWN = 40;

    /** Constant for {@code DOM_VK_PRINT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PRINT = 42;

    /** Constant for {@code DOM_VK_EXECUTE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_EXECUTE = 43;

    /** Constant for {@code DOM_VK_PRINTSCREEN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PRINTSCREEN = 44;

    /** Constant for {@code DOM_VK_INSERT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_INSERT = 45;

    /** Constant for {@code DOM_VK_DELETE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_DELETE = 46;

    /** Constant for {@code DOM_VK_0}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_0 = 48;

    /** Constant for {@code DOM_VK_1}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_1 = 49;

    /** Constant for {@code DOM_VK_2}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_2 = 50;

    /** Constant for {@code DOM_VK_3}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_3 = 51;

    /** Constant for {@code DOM_VK_4}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_4 = 52;

    /** Constant for {@code DOM_VK_5}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_5 = 53;

    /** Constant for {@code DOM_VK_6}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_6 = 54;

    /** Constant for {@code DOM_VK_7}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_7 = 55;

    /** Constant for {@code DOM_VK_8}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_8 = 56;

    /** Constant for {@code DOM_VK_9}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_9 = 57;

    /** Constant for {@code DOM_VK_COLON}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_COLON = 58;

    /** Constant for {@code DOM_VK_SEMICOLON}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SEMICOLON = 59;

    /** Constant for {@code DOM_VK_LESS_THAN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_LESS_THAN = 60;

    /** Constant for {@code DOM_VK_EQUALS}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_EQUALS = 61;

    /** Constant for {@code DOM_VK_GREATER_THAN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_GREATER_THAN = 62;

    /** Constant for {@code DOM_VK_QUESTION_MARK}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_QUESTION_MARK = 63;

    /** Constant for {@code DOM_VK_AT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_AT = 64;

    /** Constant for {@code DOM_VK_A}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_A = 65;

    /** Constant for {@code DOM_VK_B}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_B = 66;

    /** Constant for {@code DOM_VK_C}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_C = 67;

    /** Constant for {@code DOM_VK_D}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_D = 68;

    /** Constant for {@code DOM_VK_E}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_E = 69;

    /** Constant for {@code DOM_VK_F}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F = 70;

    /** Constant for {@code DOM_VK_G}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_G = 71;

    /** Constant for {@code DOM_VK_H}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_H = 72;

    /** Constant for {@code DOM_VK_I}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_I = 73;

    /** Constant for {@code DOM_VK_J}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_J = 74;

    /** Constant for {@code DOM_VK_K}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_K = 75;

    /** Constant for {@code DOM_VK_L}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_L = 76;

    /** Constant for {@code DOM_VK_M}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_M = 77;

    /** Constant for {@code DOM_VK_N}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_N = 78;

    /** Constant for {@code DOM_VK_O}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_O = 79;

    /** Constant for {@code DOM_VK_P}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_P = 80;

    /** Constant for {@code DOM_VK_Q}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_Q = 81;

    /** Constant for {@code DOM_VK_R}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_R = 82;

    /** Constant for {@code DOM_VK_S}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_S = 83;

    /** Constant for {@code DOM_VK_T}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_T = 84;

    /** Constant for {@code DOM_VK_U}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_U = 85;

    /** Constant for {@code DOM_VK_V}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_V = 86;

    /** Constant for {@code DOM_VK_W}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_W = 87;

    /** Constant for {@code DOM_VK_X}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_X = 88;

    /** Constant for {@code DOM_VK_Y}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_Y = 89;

    /** Constant for {@code DOM_VK_Z}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_Z = 90;

    /** Constant for {@code DOM_VK_WIN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN = 91;

    /** Constant for {@code DOM_VK_CONTEXT_MENU}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CONTEXT_MENU = 93;

    /** Constant for {@code DOM_VK_SLEEP}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SLEEP = 95;

    /** Constant for {@code DOM_VK_NUMPAD0}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD0 = 96;

    /** Constant for {@code DOM_VK_NUMPAD1}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD1 = 97;

    /** Constant for {@code DOM_VK_NUMPAD2}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD2 = 98;

    /** Constant for {@code DOM_VK_NUMPAD3}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD3 = 99;

    /** Constant for {@code DOM_VK_NUMPAD4}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD4 = 100;

    /** Constant for {@code DOM_VK_NUMPAD5}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD5 = 101;

    /** Constant for {@code DOM_VK_NUMPAD6}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD6 = 102;

    /** Constant for {@code DOM_VK_NUMPAD7}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD7 = 103;

    /** Constant for {@code DOM_VK_NUMPAD8}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD8 = 104;

    /** Constant for {@code DOM_VK_NUMPAD9}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUMPAD9 = 105;

    /** Constant for {@code DOM_VK_MULTIPLY}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_MULTIPLY = 106;

    /** Constant for {@code DOM_VK_ADD}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_ADD = 107;

    /** Constant for {@code DOM_VK_SEPARATOR}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SEPARATOR = 108;

    /** Constant for {@code DOM_VK_SUBTRACT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SUBTRACT = 109;

    /** Constant for {@code DOM_VK_DECIMAL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_DECIMAL = 110;

    /** Constant for {@code DOM_VK_DIVIDE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_DIVIDE = 111;

    /** Constant for {@code DOM_VK_F1}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F1 = 112;

    /** Constant for {@code DOM_VK_F2}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F2 = 113;

    /** Constant for {@code DOM_VK_F3}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F3 = 114;

    /** Constant for {@code DOM_VK_F4}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F4 = 115;

    /** Constant for {@code DOM_VK_F5}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F5 = 116;

    /** Constant for {@code DOM_VK_F6}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F6 = 117;

    /** Constant for {@code DOM_VK_F7}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F7 = 118;

    /** Constant for {@code DOM_VK_F8}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F8 = 119;

    /** Constant for {@code DOM_VK_F9}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F9 = 120;

    /** Constant for {@code DOM_VK_F10}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F10 = 121;

    /** Constant for {@code DOM_VK_F11}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F11 = 122;

    /** Constant for {@code DOM_VK_F12}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F12 = 123;

    /** Constant for {@code DOM_VK_F13}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F13 = 124;

    /** Constant for {@code DOM_VK_F14}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F14 = 125;

    /** Constant for {@code DOM_VK_F15}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F15 = 126;

    /** Constant for {@code DOM_VK_F16}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F16 = 127;

    /** Constant for {@code DOM_VK_F17}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F17 = 128;

    /** Constant for {@code DOM_VK_F18}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F18 = 129;

    /** Constant for {@code DOM_VK_F19}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F19 = 130;

    /** Constant for {@code DOM_VK_F20}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F20 = 131;

    /** Constant for {@code DOM_VK_F21}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F21 = 132;

    /** Constant for {@code DOM_VK_F22}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F22 = 133;

    /** Constant for {@code DOM_VK_F23}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F23 = 134;

    /** Constant for {@code DOM_VK_F24}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_F24 = 135;

    /** Constant for {@code DOM_VK_NUM_LOCK}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_NUM_LOCK = 144;

    /** Constant for {@code DOM_VK_SCROLL_LOCK}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SCROLL_LOCK = 145;

    /** Constant for {@code DOM_VK_WIN_OEM_FJ_JISHO}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_FJ_JISHO = 146;

    /** Constant for {@code DOM_VK_WIN_OEM_FJ_MASSHOU}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_FJ_MASSHOU = 147;

    /** Constant for {@code DOM_VK_WIN_OEM_FJ_TOUROKU}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_FJ_TOUROKU = 148;

    /** Constant for {@code DOM_VK_WIN_OEM_FJ_LOYA}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_FJ_LOYA = 149;

    /** Constant for {@code DOM_VK_WIN_OEM_FJ_ROYA}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_FJ_ROYA = 150;

    /** Constant for {@code DOM_VK_CIRCUMFLEX}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CIRCUMFLEX = 160;

    /** Constant for {@code DOM_VK_EXCLAMATION}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_EXCLAMATION = 161;

    /** Constant for {@code DOM_VK_DOUBLE_QUOTE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_DOUBLE_QUOTE = 162;

    /** Constant for {@code DOM_VK_HASH}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_HASH = 163;

    /** Constant for {@code DOM_VK_DOLLAR}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_DOLLAR = 164;

    /** Constant for {@code DOM_VK_PERCENT}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PERCENT = 165;

    /** Constant for {@code DOM_VK_AMPERSAND}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_AMPERSAND = 166;

    /** Constant for {@code DOM_VK_UNDERSCORE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_UNDERSCORE = 167;

    /** Constant for {@code DOM_VK_OPEN_PAREN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_OPEN_PAREN = 168;

    /** Constant for {@code DOM_VK_CLOSE_PAREN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CLOSE_PAREN = 169;

    /** Constant for {@code DOM_VK_ASTERISK}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_ASTERISK = 170;

    /** Constant for {@code DOM_VK_PLUS}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PLUS = 171;

    /** Constant for {@code DOM_VK_PIPE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PIPE = 172;

    /** Constant for {@code DOM_VK_HYPHEN_MINUS}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_HYPHEN_MINUS = 173;

    /** Constant for {@code DOM_VK_OPEN_CURLY_BRACKET}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_OPEN_CURLY_BRACKET = 174;

    /** Constant for {@code DOM_VK_CLOSE_CURLY_BRACKET}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CLOSE_CURLY_BRACKET = 175;

    /** Constant for {@code DOM_VK_TILDE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_TILDE = 176;

    /** Constant for {@code DOM_VK_VOLUME_MUTE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_VOLUME_MUTE = 181;

    /** Constant for {@code DOM_VK_VOLUME_DOWN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_VOLUME_DOWN = 182;

    /** Constant for {@code DOM_VK_VOLUME_UP}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_VOLUME_UP = 183;

    /** Constant for {@code DOM_VK_COMMA}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_COMMA = 188;

    /** Constant for {@code DOM_VK_PERIOD}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PERIOD = 190;

    /** Constant for {@code DOM_VK_SLASH}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_SLASH = 191;

    /** Constant for {@code DOM_VK_BACK_QUOTE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_BACK_QUOTE = 192;

    /** Constant for {@code DOM_VK_OPEN_BRACKET}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_OPEN_BRACKET = 219;

    /** Constant for {@code DOM_VK_BACK_SLASH}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_BACK_SLASH = 220;

    /** Constant for {@code DOM_VK_CLOSE_BRACKET}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CLOSE_BRACKET = 221;

    /** Constant for {@code DOM_VK_QUOTE}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_QUOTE = 222;

    /** Constant for {@code DOM_VK_META}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_META = 224;

    /** Constant for {@code DOM_VK_ALTGR}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_ALTGR = 225;

    /** Constant for {@code DOM_VK_WIN_ICO_HELP}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_ICO_HELP = 227;

    /** Constant for {@code DOM_VK_WIN_ICO_00}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_ICO_00 = 228;

    /** Constant for {@code DOM_VK_PROCESSKEY}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PROCESSKEY = 229;

    /** Constant for {@code DOM_VK_WIN_ICO_CLEAR}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_ICO_CLEAR = 230;

    /** Constant for {@code DOM_VK_WIN_OEM_RESET}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_RESET = 233;

    /** Constant for {@code DOM_VK_WIN_OEM_JUMP}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_JUMP = 234;

    /** Constant for {@code DOM_VK_WIN_OEM_PA1}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_PA1 = 235;

    /** Constant for {@code DOM_VK_WIN_OEM_PA2}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_PA2 = 236;

    /** Constant for {@code DOM_VK_WIN_OEM_PA3}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_PA3 = 237;

    /** Constant for {@code DOM_VK_WIN_OEM_WSCTRL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_WSCTRL = 238;

    /** Constant for {@code DOM_VK_WIN_OEM_CUSEL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_CUSEL = 239;

    /** Constant for {@code DOM_VK_WIN_OEM_ATTN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_ATTN = 240;

    /** Constant for {@code DOM_VK_WIN_OEM_FINISH}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_FINISH = 241;

    /** Constant for {@code DOM_VK_WIN_OEM_COPY}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_COPY = 242;

    /** Constant for {@code DOM_VK_WIN_OEM_AUTO}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_AUTO = 243;

    /** Constant for {@code DOM_VK_WIN_OEM_ENLW}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_ENLW = 244;

    /** Constant for {@code DOM_VK_WIN_OEM_BACKTAB}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_BACKTAB = 245;

    /** Constant for {@code DOM_VK_ATTN}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_ATTN = 246;

    /** Constant for {@code DOM_VK_CRSEL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_CRSEL = 247;

    /** Constant for {@code DOM_VK_EXSEL}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_EXSEL = 248;

    /** Constant for {@code DOM_VK_EREOF}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_EREOF = 249;

    /** Constant for {@code DOM_VK_PLAY}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PLAY = 250;

    /** Constant for {@code DOM_VK_ZOOM}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_ZOOM = 251;

    /** Constant for {@code DOM_VK_PA1}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_PA1 = 253;

    /** Constant for {@code DOM_VK_WIN_OEM_CLEAR}. */
    @JsxConstant({FF, FF_ESR})
    public static final int DOM_VK_WIN_OEM_CLEAR = 254;

    /** The key code of the ';' key used by Chrome and Edge (Windows VK_OEM_1). */
    private static final int OEM_KEY_CODE_SEMICOLON = 186;

    /** The key code of the '=' key used by Chrome and Edge (Windows VK_OEM_PLUS). */
    private static final int OEM_KEY_CODE_EQUALS = 187;

    /** The key code of the '-' key used by Chrome and Edge (Windows VK_OEM_MINUS). */
    private static final int OEM_KEY_CODE_HYPHEN_MINUS = 189;

    /**
     * Maps characters to key codes for {@link #TYPE_KEY_DOWN} and {@link #TYPE_KEY_UP} events
     * where the key code differs from the character code.
     *
     * @see <a href="https://www.asquare.net/javascript/tests/KeyCode.html">Key Code Reference</a>
     */
    private static final Map<Character, Integer> KEX_CODE_MAP = new HashMap<>();

    /**
     * Maps the key codes of the special keys (the keys not typed as character) to the
     * values of the {@code key}, {@code code} and {@code location} properties.
     *
     * @see <a href="https://www.w3.org/TR/uievents-key/">UI Events KeyboardEvent key Values</a>
     * @see <a href="https://www.w3.org/TR/uievents-code/">UI Events KeyboardEvent code Values</a>
     */
    private static final Map<Integer, KeyInfo> KEY_CODE_INFO_MAP = new HashMap<>();

    /**
     * Maps the characters to the value of the {@code code} property
     * (the physical key on a US keyboard); letters and digits are calculated.
     */
    private static final Map<Character, String> CHAR_CODE_MAP = new HashMap<>();

    /*
     * Standard properties
     */

    /** The key value of the key represented by the event. */
    private String key_ = "";

    /** The code value of the physical key represented by the event. */
    private String code_ = "";

    /** The location of the key on the keyboard or other input device. See DOM_KEY_LOCATION_* constants. */
    private int location_;

    /** Whether or not the "meta" key was pressed during the firing of the event. */
    private boolean metaKey_;

    /** Whether the key is being held down such that it is automatically repeating. */
    private boolean repeat_;

    /** Whether the event is fired after the compositionstart and before the compositionend events. */
    private boolean isComposing_;

    /*
     * Deprecated properties
     */

    /** The Unicode reference number of the key. */
    private int charCode_;

    /** The unmodified value of the pressed key. This is usually the same as keyCode. */
    private int which_;

    static {
        KEX_CODE_MAP.put('`', DOM_VK_BACK_QUOTE);
        KEX_CODE_MAP.put('~', DOM_VK_BACK_QUOTE);
        KEX_CODE_MAP.put('!', DOM_VK_1);
        KEX_CODE_MAP.put('@', DOM_VK_2);
        KEX_CODE_MAP.put('#', DOM_VK_3);
        KEX_CODE_MAP.put('$', DOM_VK_4);
        KEX_CODE_MAP.put('%', DOM_VK_5);
        KEX_CODE_MAP.put('^', DOM_VK_6);
        KEX_CODE_MAP.put('&', DOM_VK_7);
        KEX_CODE_MAP.put('*', DOM_VK_8);
        KEX_CODE_MAP.put('(', DOM_VK_9);
        KEX_CODE_MAP.put(')', DOM_VK_0);
        //Chrome/IE 189
        KEX_CODE_MAP.put('-', DOM_VK_HYPHEN_MINUS);
        KEX_CODE_MAP.put('_', DOM_VK_HYPHEN_MINUS);
        //Chrome/IE 187
        KEX_CODE_MAP.put('+', DOM_VK_EQUALS);
        KEX_CODE_MAP.put('[', DOM_VK_OPEN_BRACKET);
        KEX_CODE_MAP.put('{', DOM_VK_OPEN_BRACKET);
        KEX_CODE_MAP.put(']', DOM_VK_CLOSE_BRACKET);
        KEX_CODE_MAP.put('}', DOM_VK_CLOSE_BRACKET);
        //Chrome/IE 186
        KEX_CODE_MAP.put(':', DOM_VK_SEMICOLON);
        KEX_CODE_MAP.put('\'', DOM_VK_QUOTE);
        KEX_CODE_MAP.put('"', DOM_VK_QUOTE);
        KEX_CODE_MAP.put(',', DOM_VK_COMMA);
        KEX_CODE_MAP.put('<', DOM_VK_COMMA);
        KEX_CODE_MAP.put('.', DOM_VK_PERIOD);
        KEX_CODE_MAP.put('>', DOM_VK_PERIOD);
        KEX_CODE_MAP.put('/', DOM_VK_SLASH);
        KEX_CODE_MAP.put('?', DOM_VK_SLASH);
        KEX_CODE_MAP.put('\\', DOM_VK_BACK_SLASH);
        KEX_CODE_MAP.put('|', DOM_VK_BACK_SLASH);
    }

    static {
        addKey(DOM_VK_CANCEL, "Cancel", "");
        addKey(DOM_VK_HELP, "Help", "Help");
        addKey(DOM_VK_BACK_SPACE, "Backspace", "Backspace");
        addKey(DOM_VK_TAB, "Tab", "Tab");
        addKey(DOM_VK_CLEAR, "Clear", "NumpadClear");
        addKey(DOM_VK_RETURN, "Enter", "Enter");
        addKey(DOM_VK_SHIFT, "Shift", "ShiftLeft", DOM_KEY_LOCATION_LEFT);
        addKey(DOM_VK_CONTROL, "Control", "ControlLeft", DOM_KEY_LOCATION_LEFT);
        addKey(DOM_VK_ALT, "Alt", "AltLeft", DOM_KEY_LOCATION_LEFT);
        addKey(DOM_VK_PAUSE, "Pause", "Pause");
        addKey(DOM_VK_CAPS_LOCK, "CapsLock", "CapsLock");
        addKey(DOM_VK_ESCAPE, "Escape", "Escape");
        addKey(DOM_VK_CONVERT, "Convert", "Convert");
        addKey(DOM_VK_NONCONVERT, "NonConvert", "NonConvert");
        addKey(DOM_VK_SPACE, " ", "Space");
        addKey(DOM_VK_PAGE_UP, "PageUp", "PageUp");
        addKey(DOM_VK_PAGE_DOWN, "PageDown", "PageDown");
        addKey(DOM_VK_END, "End", "End");
        addKey(DOM_VK_HOME, "Home", "Home");
        addKey(DOM_VK_LEFT, "ArrowLeft", "ArrowLeft");
        addKey(DOM_VK_UP, "ArrowUp", "ArrowUp");
        addKey(DOM_VK_RIGHT, "ArrowRight", "ArrowRight");
        addKey(DOM_VK_DOWN, "ArrowDown", "ArrowDown");
        addKey(DOM_VK_SELECT, "Select", "Select");
        addKey(DOM_VK_PRINT, "Print", "");
        addKey(DOM_VK_EXECUTE, "Execute", "");
        addKey(DOM_VK_PRINTSCREEN, "PrintScreen", "PrintScreen");
        addKey(DOM_VK_INSERT, "Insert", "Insert");
        addKey(DOM_VK_DELETE, "Delete", "Delete");
        addKey(DOM_VK_WIN, "Meta", "MetaLeft", DOM_KEY_LOCATION_LEFT);
        addKey(DOM_VK_CONTEXT_MENU, "ContextMenu", "ContextMenu");
        addKey(DOM_VK_SLEEP, "Standby", "Sleep");

        for (int i = 0; i <= 9; i++) {
            addKey(DOM_VK_NUMPAD0 + i, Integer.toString(i), "Numpad" + i, DOM_KEY_LOCATION_NUMPAD);
        }
        addKey(DOM_VK_MULTIPLY, "*", "NumpadMultiply", DOM_KEY_LOCATION_NUMPAD);
        addKey(DOM_VK_ADD, "+", "NumpadAdd", DOM_KEY_LOCATION_NUMPAD);
        addKey(DOM_VK_SEPARATOR, ",", "NumpadComma", DOM_KEY_LOCATION_NUMPAD);
        addKey(DOM_VK_SUBTRACT, "-", "NumpadSubtract", DOM_KEY_LOCATION_NUMPAD);
        addKey(DOM_VK_DECIMAL, ".", "NumpadDecimal", DOM_KEY_LOCATION_NUMPAD);
        addKey(DOM_VK_DIVIDE, "/", "NumpadDivide", DOM_KEY_LOCATION_NUMPAD);

        for (int i = 1; i <= 24; i++) {
            addKey(DOM_VK_F1 + i - 1, "F" + i, "F" + i);
        }

        addKey(DOM_VK_NUM_LOCK, "NumLock", "NumLock");
        addKey(DOM_VK_SCROLL_LOCK, "ScrollLock", "ScrollLock");
        addKey(DOM_VK_VOLUME_MUTE, "AudioVolumeMute", "AudioVolumeMute");
        addKey(DOM_VK_VOLUME_DOWN, "AudioVolumeDown", "AudioVolumeDown");
        addKey(DOM_VK_VOLUME_UP, "AudioVolumeUp", "AudioVolumeUp");
        addKey(DOM_VK_META, "Meta", "MetaLeft", DOM_KEY_LOCATION_LEFT);
        addKey(DOM_VK_ALTGR, "AltGraph", "AltRight", DOM_KEY_LOCATION_RIGHT);
        addKey(DOM_VK_PROCESSKEY, "Process", "");
        addKey(DOM_VK_ATTN, "Attn", "");
        addKey(DOM_VK_CRSEL, "CrSel", "");
        addKey(DOM_VK_EXSEL, "ExSel", "");
        addKey(DOM_VK_EREOF, "EraseEof", "");
        addKey(DOM_VK_PLAY, "Play", "");
        addKey(DOM_VK_ZOOM, "ZoomToggle", "");

        // the punctuation keys
        addPunctuation(DOM_VK_SEMICOLON, ';', ':', "Semicolon");
        addPunctuation(DOM_VK_EQUALS, '=', '+', "Equal");
        addPunctuation(DOM_VK_HYPHEN_MINUS, '-', '_', "Minus");
        addPunctuation(OEM_KEY_CODE_SEMICOLON, ';', ':', "Semicolon");
        addPunctuation(OEM_KEY_CODE_EQUALS, '=', '+', "Equal");
        addPunctuation(OEM_KEY_CODE_HYPHEN_MINUS, '-', '_', "Minus");
        addPunctuation(DOM_VK_COMMA, ',', '<', "Comma");
        addPunctuation(DOM_VK_PERIOD, '.', '>', "Period");
        addPunctuation(DOM_VK_SLASH, '/', '?', "Slash");
        addPunctuation(DOM_VK_BACK_QUOTE, '`', '~', "Backquote");
        addPunctuation(DOM_VK_OPEN_BRACKET, '[', '{', "BracketLeft");
        addPunctuation(DOM_VK_BACK_SLASH, '\\', '|', "Backslash");
        addPunctuation(DOM_VK_CLOSE_BRACKET, ']', '}', "BracketRight");
        addPunctuation(DOM_VK_QUOTE, '\'', '"', "Quote");

        final String shiftedDigits = ")!@#$%^&*(";
        for (int i = 0; i <= 9; i++) {
            CHAR_CODE_MAP.put((char) ('0' + i), "Digit" + i);
            CHAR_CODE_MAP.put(shiftedDigits.charAt(i), "Digit" + i);
        }
        CHAR_CODE_MAP.put(' ', "Space");
        CHAR_CODE_MAP.put('\n', "Enter");
        CHAR_CODE_MAP.put('\r', "Enter");
        CHAR_CODE_MAP.put('\t', "Tab");
        CHAR_CODE_MAP.put('\b', "Backspace");
    }

    private static void addKey(final int keyCode, final String key, final String code) {
        addKey(keyCode, key, code, DOM_KEY_LOCATION_STANDARD);
    }

    private static void addKey(final int keyCode, final String key, final String code, final int location) {
        KEY_CODE_INFO_MAP.put(keyCode, new KeyInfo(key, key, code, location));
    }

    private static void addPunctuation(final int keyCode, final char key, final char shiftedKey, final String code) {
        KEY_CODE_INFO_MAP.put(keyCode,
                new KeyInfo(String.valueOf(key), String.valueOf(shiftedKey), code, DOM_KEY_LOCATION_STANDARD));
        CHAR_CODE_MAP.put(key, code);
        CHAR_CODE_MAP.put(shiftedKey, code);
    }

    /**
     * The values of the {@code key}, {@code code} and {@code location} properties
     * of the events for a key code.
     *
     * @param key the key value
     * @param shiftedKey the key value if the shift key is pressed
     * @param code the code value (the physical key on a US keyboard)
     * @param location the location (see DOM_KEY_LOCATION_* constants)
     */
    private record KeyInfo(String key, String shiftedKey, String code, int location) {
    }

    /**
     * Creates a new keyboard event instance.
     */
    public KeyboardEvent() {
        super();
    }

    /**
     * Creates a new keyboard event instance for a character key.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     * @param character the character associated with the event
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     */
    public KeyboardEvent(final DomNode domNode, final String type, final char character,
            final boolean shiftKey, final boolean ctrlKey, final boolean altKey) {
        this(domNode, type, character, shiftKey, ctrlKey, altKey, false);
    }

    /**
     * Creates a new keyboard event instance for a character key.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     * @param character the character associated with the event
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     * @param metaKey {@code true} if META is pressed
     */
    public KeyboardEvent(final DomNode domNode, final String type, final char character,
            final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final boolean metaKey) {
        super(domNode, type);

        setShiftKey(shiftKey);
        setCtrlKey(ctrlKey);
        setAltKey(altKey);
        setMetaKey(metaKey);

        if ('\n' == character) {
            setKeyCode(DOM_VK_RETURN);
            charCode_ = DOM_VK_RETURN;
            which_ = DOM_VK_RETURN;
            key_ = "Enter";
            code_ = "Enter";
            return;
        }

        final int keyCode;
        if (Event.TYPE_KEY_PRESS.equals(getType())) {
            keyCode = Integer.valueOf(character);
        }
        else {
            keyCode = Integer.valueOf(charToKeyCode(character, hasOemKeyCodes(domNode)));
        }
        setKeyCode(keyCode);
        if (Event.TYPE_KEY_PRESS.equals(getType())) {
            charCode_ = character;
        }
        which_ = charCode_ == 0 ? keyCode : Integer.valueOf(charCode_);

        key_ = determineKey(character, shiftKey);
        code_ = determineCode(character);
    }

    /**
     * Creates a new keyboard event instance for a key code.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     * @param keyCode the key code associated with the event
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     */
    public KeyboardEvent(final DomNode domNode, final String type, final int keyCode,
            final boolean shiftKey, final boolean ctrlKey, final boolean altKey) {
        this(domNode, type, keyCode, -1, shiftKey, ctrlKey, altKey, false);
    }

    /**
     * Creates a new keyboard event instance for a key code.
     *
     * @param domNode the DOM node that triggered the event
     * @param type the event type
     * @param keyCode the key code associated with the event
     * @param location the location of the key (e.g. {@link #DOM_KEY_LOCATION_RIGHT} for the right
     *        shift key) or a negative value for the default location of the key code
     * @param shiftKey {@code true} if SHIFT is pressed
     * @param ctrlKey {@code true} if CTRL is pressed
     * @param altKey {@code true} if ALT is pressed
     * @param metaKey {@code true} if META is pressed
     */
    public KeyboardEvent(final DomNode domNode, final String type, final int keyCode, final int location,
            final boolean shiftKey, final boolean ctrlKey, final boolean altKey, final boolean metaKey) {
        super(domNode, type);

        if (isAmbiguousKeyCode(keyCode)) {
            throw new IllegalArgumentException("Please use the 'char' constructor instead of int");
        }

        // all supported browsers report the windows key code for the meta key
        final int browserKeyCode = keyCode == DOM_VK_META ? DOM_VK_WIN : keyCode;
        final int charCode = getCharCode(keyCode);
        if (Event.TYPE_KEY_PRESS.equals(getType())) {
            // the keypress event of a character key reports the character code
            setKeyCode(charCode == 0 ? browserKeyCode : charCode);
            charCode_ = charCode;
            which_ = charCode;
        }
        else {
            setKeyCode(browserKeyCode);
            which_ = browserKeyCode;
        }
        setShiftKey(shiftKey);
        setCtrlKey(ctrlKey);
        setAltKey(altKey);

        final KeyInfo info = KEY_CODE_INFO_MAP.get(keyCode);
        if (info == null) {
            key_ = "Unidentified";
            code_ = "";
        }
        else {
            key_ = shiftKey ? info.shiftedKey() : info.key();
            code_ = info.code();
            location_ = info.location();
        }
        setMetaKey(metaKey);

        if (location >= 0 && location != location_) {
            location_ = location;
            // e.g. ShiftLeft -> ShiftRight
            if (location == DOM_KEY_LOCATION_RIGHT && code_.endsWith("Left")) {
                code_ = code_.substring(0, code_.length() - "Left".length()) + "Right";
            }
            else if (location == DOM_KEY_LOCATION_LEFT && code_.endsWith("Right")) {
                code_ = code_.substring(0, code_.length() - "Right".length()) + "Left";
            }
        }
    }

    /**
     * Returns whether the specified character requires the {@code SHIFT} key to be pressed.
     *
     * @param ch the character to check
     * @param shiftKey whether the shift key is currently pressed
     * @return {@code true} if the character requires the {@code SHIFT} key
     */
    public static boolean isShiftNeeded(final char ch, final boolean shiftKey) {
        return "~!@#$%^&*()_+{}:\"<>?|".indexOf(ch) != -1
                || (!shiftKey && ch >= 'A' && ch <= 'Z');
    }

    /**
     * Returns whether the given key code is ambiguous (i.e. could represent either upper or lower case).
     * Key codes in the ranges {@code DOM_VK_0}–{@code DOM_VK_9} and {@code DOM_VK_A}–{@code DOM_VK_Z}
     * are considered ambiguous; the character constructor should be used instead.
     */
    private static boolean isAmbiguousKeyCode(final int keyCode) {
        return (keyCode >= DOM_VK_0 && keyCode <= DOM_VK_9) || (keyCode >= DOM_VK_A && keyCode <= DOM_VK_Z);
    }

    /**
     * Converts a Java character to its corresponding key code.
     *
     * @param c the character to convert
     * @param oemKeyCodes whether to use the key codes of Chrome/Edge for the ';', '=' and '-' keys
     * @return the corresponding key code
     * @see <a href="https://www.w3.org/TR/DOM-Level-3-Events/#dom-keyboard-event-key-algorithm">DOM 3 Events</a>
     */
    private static int charToKeyCode(final char c, final boolean oemKeyCodes) {
        if (c >= 'a' && c <= 'z') {
            return 'A' + c - 'a';
        }

        if (oemKeyCodes) {
            final int oemKeyCode = switch (c) {
                case ';', ':' -> OEM_KEY_CODE_SEMICOLON;
                case '=', '+' -> OEM_KEY_CODE_EQUALS;
                case '-', '_' -> OEM_KEY_CODE_HYPHEN_MINUS;
                default -> 0;
            };
            if (oemKeyCode != 0) {
                return oemKeyCode;
            }
        }

        final Integer i = KEX_CODE_MAP.get(c);
        if (i != null) {
            return i;
        }
        return c;
    }

    /**
     * Returns whether the browser of the page of the given node uses the key codes
     * 186, 187 and 189 for the ';', '=' and '-' keys.
     *
     * @param domNode the node the event is fired for
     * @return whether to use these key codes
     */
    private static boolean hasOemKeyCodes(final DomNode domNode) {
        if (domNode == null) {
            return false;
        }
        final Page page = domNode.getPage();
        return page != null
                && page.getEnclosingWindow().getWebClient().getBrowserVersion()
                        .hasFeature(KEYBOARD_EVENT_OEM_KEY_CODES);
    }

    /**
     * Returns the code of the character produced by the key with the given key code
     * (e.g. the numpad keys); this is the {@code charCode} of the keypress event.
     *
     * @param keyCode the key code
     * @return the character code or {@code 0} if the key does not produce a character
     */
    public static int getCharCode(final int keyCode) {
        if (keyCode == DOM_VK_RETURN) {
            return DOM_VK_RETURN;
        }
        final KeyInfo info = KEY_CODE_INFO_MAP.get(keyCode);
        if (info != null && info.key().length() == 1) {
            return info.key().charAt(0);
        }
        return 0;
    }

    /**
     * Returns whether the key with the given key code produces a character; only
     * these keys fire a {@code keypress} event.
     *
     * @param keyCode the key code
     * @return {@code true} if the key produces a character
     */
    public static boolean isCharacterKey(final int keyCode) {
        return getCharCode(keyCode) != 0;
    }

    /**
     * Determines the value of the {@code key} property for a typed character.
     *
     * @param character the typed character
     * @param shiftKey whether the shift key is pressed
     * @return the key value
     */
    private static String determineKey(final char character, final boolean shiftKey) {
        return switch (character) {
            case '\n', '\r' -> "Enter";
            case '\t' -> "Tab";
            case '\b' -> "Backspace";
            default -> {
                if (shiftKey && character >= 'a' && character <= 'z') {
                    yield String.valueOf(Character.toUpperCase(character));
                }
                yield String.valueOf(character);
            }
        };
    }

    /**
     * Determines the value of the {@code code} property (the physical key on a US keyboard)
     * for a typed character.
     *
     * @param character the typed character
     * @return the code value or an empty string if there is no key for this character
     */
    private static String determineCode(final char character) {
        if (character >= 'a' && character <= 'z') {
            return "Key" + Character.toUpperCase(character);
        }
        if (character >= 'A' && character <= 'Z') {
            return "Key" + character;
        }

        final String code = CHAR_CODE_MAP.get(character);
        if (code == null) {
            return "";
        }
        return code;
    }

    /**
     * Creates an instance of this event.
     *
     * @param type the event type
     * @param details the event details (optional)
     */
    @JsxConstructor(requiredArguments = 1)
    @Override
    public void jsConstructor(final String type, final ScriptableObject details) {
        super.jsConstructor(type, details);

        if (details != null && !JavaScriptEngine.isUndefined(details)) {

            final Object key = details.get("key", details);
            if (!isMissingOrUndefined(key)) {
                setKey(JavaScriptEngine.toString(key));
            }

            final Object code = details.get("code", details);
            if (!isMissingOrUndefined(code)) {
                setCode(JavaScriptEngine.toString(code));
            }

            final Object location = details.get("location", details);
            if (!isMissingOrUndefined(location)) {
                setLocation(JavaScriptEngine.toInt32(location));
            }

            final Object ctrlKey = details.get("ctrlKey", details);
            if (!isMissingOrUndefined(ctrlKey)) {
                setCtrlKey(JavaScriptEngine.toBoolean(ctrlKey));
            }

            final Object shiftKey = details.get("shiftKey", details);
            if (!isMissingOrUndefined(shiftKey)) {
                setShiftKey(JavaScriptEngine.toBoolean(shiftKey));
            }

            final Object altKey = details.get("altKey", details);
            if (!isMissingOrUndefined(altKey)) {
                setAltKey(JavaScriptEngine.toBoolean(altKey));
            }

            final Object metaKey = details.get("metaKey", details);
            if (!isMissingOrUndefined(metaKey)) {
                setMetaKey(JavaScriptEngine.toBoolean(metaKey));
            }

            final Object repeat = details.get("repeat", details);
            if (!isMissingOrUndefined(repeat)) {
                setRepeat(JavaScriptEngine.toBoolean(repeat));
            }

            final Object isComposing = details.get("isComposing", details);
            if (!isMissingOrUndefined(isComposing)) {
                setIsComposing(JavaScriptEngine.toBoolean(isComposing));
            }

            final Object charCode = details.get("charCode", details);
            if (!isMissingOrUndefined(charCode)) {
                setCharCode(JavaScriptEngine.toInt32(charCode));
            }

            final Object keyCode = details.get("keyCode", details);
            if (!isMissingOrUndefined(keyCode)) {
                setKeyCode(JavaScriptEngine.toInt32(keyCode));
            }

            if (getBrowserVersion().hasFeature(JS_EVENT_KEYBOARD_CTOR_WHICH)) {
                final Object which = details.get("which", details);
                if (!isMissingOrUndefined(which)) {
                    setWhich(JavaScriptEngine.toInt32(which));
                }
            }
        }
    }

    /**
     * Initializes the keyboard event using the DOM Level 3 Event specification.
     *
     * @param type the event type
     * @param bubbles whether the event can bubble
     * @param cancelable whether the event can be canceled
     * @param view the view to use for this event
     * @param key the value of the {@code key} attribute; defaults to {@code ""}
     * @param location the value of the {@code location} attribute; defaults to {@code 0}
     * @param ctrlKey whether the Control key is pressed
     * @param altKey whether the Alt key is pressed
     * @param shiftKey whether the Shift key is pressed
     * @param metaKey whether the Meta key is pressed
     */
    @JsxFunction(length = 1)
    public void initKeyboardEvent(
            final String type,
            final boolean bubbles,
            final boolean cancelable,
            final Object view,
            final String key,
            final int location,
            final boolean ctrlKey,
            final boolean altKey,
            final boolean shiftKey,
            final boolean metaKey) {

        if (isDispatched()) {
            return;
        }

        initUIEvent(type, bubbles, cancelable, view, 0);
        setKey(key);
        setLocation(location);
        setCtrlKey(ctrlKey);
        setAltKey(altKey);
        setShiftKey(shiftKey);
        setKeyCode(0);
        setMetaKey(metaKey);
        charCode_ = 0;
    }

    /**
     * Returns the char code associated with the event.
     *
     * @return the char code associated with the event
     */
    @JsxGetter
    public int getCharCode() {
        return charCode_;
    }

    /**
     * Sets the char code associated with the event.
     *
     * @param charCode the char code associated with the event
     */
    protected void setCharCode(final int charCode) {
        charCode_ = charCode;
    }

    /**
     * Returns the numeric key code of the key pressed, or the char code for an alphanumeric key pressed.
     *
     * @return the numeric key code or char code
     */
    @Override
    public int getWhich() {
        return which_;
    }

    /**
     * Sets the numeric key code of the key pressed, or the char code for an alphanumeric key pressed.
     *
     * @param which the key code or char code
     */
    protected void setWhich(final int which) {
        which_ = which;
    }

    /**
     * {@inheritDoc} Overridden to modify browser configurations.
     */
    @Override
    @JsxGetter
    public int getKeyCode() {
        return super.getKeyCode();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public boolean isShiftKey() {
        return super.isShiftKey();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public boolean isCtrlKey() {
        return super.isCtrlKey();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @JsxGetter
    public boolean isAltKey() {
        return super.isAltKey();
    }

    /**
     * Returns the value of the key pressed by the user.
     *
     * @return the value of the key pressed
     */
    @JsxGetter
    public String getKey() {
        return key_;
    }

    /**
     * Sets the value of the key pressed by the user.
     *
     * @param key the key value
     */
    protected void setKey(final String key) {
        key_ = key;
    }

    /**
     * Returns the physical key identifier on the keyboard.
     *
     * @return the physical key identifier
     */
    @JsxGetter
    public String getCode() {
        return code_;
    }

    /**
     * Sets the physical key identifier on the keyboard.
     *
     * @param code the physical key identifier
     */
    protected void setCode(final String code) {
        code_ = code;
    }

    /**
     * Returns whether the {@code meta} key was pressed during the event.
     *
     * @return {@code true} if the {@code meta} key was pressed
     */
    @JsxGetter
    public boolean isMetaKey() {
        return metaKey_;
    }

    /**
     * Sets whether the {@code meta} key was pressed during the event.
     *
     * @param metaKey {@code true} if the {@code meta} key was pressed
     */
    protected void setMetaKey(final boolean metaKey) {
        metaKey_ = metaKey;
    }

    /**
     * Returns the current state of the specified modifier key.
     *
     * @param context the JavaScript context
     * @param scope the scope
     * @param thisObj the scriptable
     * @param args the arguments passed into the method; the key value of the modifier
     *        (e.g. {@code Shift} or {@code Control})
     * @param function the function
     * @return {@code true} if the modifier is active
     * @see <a href="https://developer.mozilla.org/en-US/docs/Web/API/KeyboardEvent/getModifierState">MDN</a>
     */
    @JsxFunction
    public static boolean getModifierState(final Context context, final VarScope scope,
            final Scriptable thisObj, final Object[] args, final Function function) {
        if (!(thisObj instanceof KeyboardEvent event)) {
            throw JavaScriptEngine.typeError("Illegal invocation");
        }
        return getModifierState("KeyboardEvent", args,
                event.isShiftKey(), event.isCtrlKey(), event.isAltKey(), event.isMetaKey());
    }

    /**
     * Returns the location of the key on the keyboard.
     *
     * @return the key location
     */
    @JsxGetter
    public int getLocation() {
        return location_;
    }

    /**
     * Sets the location of the key on the keyboard.
     *
     * @param location the key location
     */
    protected void setLocation(final int location) {
        location_ = location;
    }

    /**
     * Returns whether the key is being held down causing auto-repeat.
     *
     * @return {@code true} if the key is being held down
     */
    @JsxGetter
    public boolean isRepeat() {
        return repeat_;
    }

    /**
     * Sets whether the key is being held down causing auto-repeat.
     *
     * @param repeat {@code true} if the key is being held down
     */
    protected void setRepeat(final boolean repeat) {
        repeat_ = repeat;
    }

    /**
     * Returns whether this event is fired after the {@code compositionstart} and before the {@code compositionend} events.
     *
     * @return {@code true} if the event is fired while composing
     */
    @JsxGetter
    public boolean getIsComposing() {
        return isComposing_;
    }

    /**
     * Sets whether this event is fired after the {@code compositionstart} and before the {@code compositionend} events.
     *
     * @param isComposing {@code true} if the event is fired while composing
     */
    protected void setIsComposing(final boolean isComposing) {
        isComposing_ = isComposing;
    }
}
