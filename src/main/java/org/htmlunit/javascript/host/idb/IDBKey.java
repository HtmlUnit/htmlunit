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
package org.htmlunit.javascript.host.idb;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import org.htmlunit.corejs.javascript.NativeArray;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.corejs.javascript.typedarrays.NativeArrayBuffer;
import org.htmlunit.corejs.javascript.typedarrays.NativeArrayBufferView;
import org.htmlunit.javascript.JavaScriptEngine;

/**
 * A key as defined by the Indexed Database API: a number, a date, a string, binary data, or an array of keys.
 * This class is immutable.
 *
 * @see <a href="https://w3c.github.io/IndexedDB/#key-construct">Indexed Database API - Keys</a>
 *
 * @author Ronald Brill
 */
final class IDBKey implements Comparable<IDBKey>, Serializable {

    /** The types of the keys; keys of different types are compared by the position in this list. */
    private enum Type {
        /** A number (but not NaN). */
        NUMBER,
        /** A valid date. */
        DATE,
        /** A string. */
        STRING,
        /** The bytes of an ArrayBuffer or of a view. */
        BINARY,
        /** An array of keys. */
        ARRAY
    }

    private final Type type_;

    // the value of the numbers and dates
    private final double number_;
    private final String string_;
    private final byte[] bytes_;
    private final List<IDBKey> keys_;

    /**
     * Creates a new instance; only the parameter for the type is used.
     *
     * @param type the type
     * @param number the value of a number or a date
     * @param string the value of a string
     * @param bytes the value of binary data
     * @param keys the members of an array
     */
    private IDBKey(final Type type, final double number, final String string, final byte[] bytes,
                    final List<IDBKey> keys) {
        type_ = type;
        number_ = number;
        string_ = string;
        bytes_ = bytes;
        keys_ = keys;
    }

    /**
     * Converts the javascript value to a key.
     *
     * @param value the value
     * @return the key or {@code null} if the value is not a valid key
     *
     * @see <a href="https://w3c.github.io/IndexedDB/#convert-value-to-key">Convert a value to a key</a>
     */
    static IDBKey fromValue(final Object value) {
        return fromValue(value, Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    /**
     * Converts the javascript value to a key.
     *
     * @param value the value
     * @param parents the arrays containing this value, an array containing itself is not a valid key
     * @return the key or {@code null} if the value is not a valid key
     */
    private static IDBKey fromValue(final Object value, final Set<Object> parents) {
        if (value instanceof Number number && !(number instanceof BigInteger)) {
            return fromNumber(Type.NUMBER, number.doubleValue());
        }
        if (value instanceof CharSequence) {
            return new IDBKey(Type.STRING, 0, value.toString(), null, null);
        }
        if (value instanceof NativeArrayBuffer buffer) {
            return fromBytes(buffer, 0, buffer.getLength());
        }
        if (value instanceof NativeArrayBufferView view) {
            return fromBytes(view.getBuffer(), view.getByteOffset(), view.getByteLength());
        }
        if (value instanceof ScriptableObject object && "Date".equals(object.getClassName())) {
            return fromNumber(Type.DATE, JavaScriptEngine.toNumber(object));
        }
        if (value instanceof NativeArray array) {
            return fromArray(array, parents);
        }
        return null;
    }

    private static IDBKey fromNumber(final Type type, final double number) {
        return Double.isNaN(number) ? null : new IDBKey(type, number, null, null, null);
    }

    private static IDBKey fromBytes(final NativeArrayBuffer buffer, final int offset, final int length) {
        final byte[] bytes = new byte[length];
        buffer.getByteBuffer().position(offset).get(bytes);
        return new IDBKey(Type.BINARY, 0, null, bytes, null);
    }

    private static IDBKey fromArray(final NativeArray array, final Set<Object> parents) {
        if (!parents.add(array)) {
            return null;
        }

        final List<IDBKey> keys = new ArrayList<>();
        for (int i = 0; i < array.getLength(); i++) {
            // only own properties, a hole is not a valid key
            final IDBKey key = array.has(i, array) ? fromValue(array.get(i, array), parents) : null;
            if (key == null) {
                return null;
            }
            keys.add(key);
        }

        parents.remove(array);
        return new IDBKey(Type.ARRAY, 0, null, null, keys);
    }

    /**
     * Converts this key to a javascript value; every call creates a new object (if the value is an object).
     *
     * @param scope the scope for the created objects
     * @return the value
     *
     * @see <a href="https://w3c.github.io/IndexedDB/#convert-key-to-value">Convert a key to a value</a>
     */
    Object toValue(final VarScope scope) {
        switch (type_) {
            case NUMBER:
                return number_;
            case STRING:
                return string_;
            case DATE:
                return JavaScriptEngine.newObject(scope, "Date", new Object[] {number_});
            case BINARY:
                final NativeArrayBuffer buffer = new NativeArrayBuffer(bytes_.length);
                buffer.getByteBuffer().put(bytes_);
                buffer.setParentScope(scope);
                buffer.setPrototype(ScriptableObject.getClassPrototype(scope, buffer.getClassName()));
                return buffer;
            default:
                final Scriptable array = JavaScriptEngine.newArray(scope, keys_.size());
                for (int i = 0; i < keys_.size(); i++) {
                    array.put(i, array, keys_.get(i).toValue(scope));
                }
                return array;
        }
    }

    /**
     * {@inheritDoc}
     *
     * @see <a href="https://w3c.github.io/IndexedDB/#compare-two-keys">Compare two keys</a>
     */
    @Override
    public int compareTo(final IDBKey other) {
        if (type_ != other.type_) {
            return type_.compareTo(other.type_);
        }

        switch (type_) {
            case STRING:
                return string_.compareTo(other.string_);
            case BINARY:
                return Arrays.compareUnsigned(bytes_, other.bytes_);
            case ARRAY:
                final int length = Math.min(keys_.size(), other.keys_.size());
                for (int i = 0; i < length; i++) {
                    final int result = keys_.get(i).compareTo(other.keys_.get(i));
                    if (result != 0) {
                        return result;
                    }
                }
                return Integer.compare(keys_.size(), other.keys_.size());
            default:
                // 0 and -0 are the same key
                if (number_ == other.number_) {
                    return 0;
                }
                return number_ < other.number_ ? -1 : 1;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(final Object obj) {
        return obj instanceof IDBKey other && compareTo(other) == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        // adding 0 converts -0 to 0
        return Arrays.deepHashCode(new Object[] {type_.ordinal(), number_ + 0d, string_, bytes_, keys_});
    }
}
