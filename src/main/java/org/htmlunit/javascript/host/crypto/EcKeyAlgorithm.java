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
package org.htmlunit.javascript.host.crypto;

import java.math.BigInteger;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.spec.ECFieldFp;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.util.Map;
import java.util.Set;

import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.VarScope;
import org.htmlunit.javascript.JavaScriptEngine;

/**
 * Internal helper representing EC key algorithm parameters.
 * Used by {@link SubtleCrypto} for ECDSA and ECDH key operations.
 *
 * @author Lai Quang Duong
 * @author Ronald Brill
 */
final class EcKeyAlgorithm implements KeyAlgorithm {

    static final Set<String> SUPPORTED_NAMES = Set.of("ECDSA", "ECDH");

    private static final Map<String, String> CURVE_TO_JCA = Map.of(
            "P-256", "secp256r1",
            "P-384", "secp384r1",
            "P-521", "secp521r1"
    );

    private final String name_;
    private final String namedCurve_;

    EcKeyAlgorithm(final String name, final String namedCurve) {
        if (!SUPPORTED_NAMES.contains(name)) {
            throw new UnsupportedOperationException("EC " + name);
        }
        name_ = name;

        if (!CURVE_TO_JCA.containsKey(namedCurve)) {
            throw new UnsupportedOperationException("EC curve " + namedCurve);
        }
        namedCurve_ = namedCurve;
    }

    /**
     * Parses EC key algorithm parameters from a JS object.
     *
     * @param keyGenParams the JS algorithm parameters object
     * @return the parsed EcKeyAlgorithm
     */
    static EcKeyAlgorithm from(final Scriptable keyGenParams) {
        final String name = SubtleCrypto.resolveAlgorithmName(keyGenParams);

        final String namedCurve = JavaScriptEngine.toString(SubtleCrypto.getRequiredMember(keyGenParams, "namedCurve"));
        return new EcKeyAlgorithm(name, namedCurve);
    }

    static boolean isSupported(final String name) {
        return SUPPORTED_NAMES.contains(name);
    }

    @Override
    public String getName() {
        return name_;
    }

    String getNamedCurve() {
        return namedCurve_;
    }

    /**
     * Returns the JCA curve name (e.g. "secp256r1" for "P-256").
     *
     * @return the JCA curve name (e.g. "secp256r1" for "P-256")
     */
    String getJavaCurveName() {
        return CURVE_TO_JCA.get(namedCurve_);
    }

    /**
     * Returns the parameters of the named curve.
     *
     * @return the parameters of the named curve
     */
    ECParameterSpec getParameterSpec() {
        try {
            final AlgorithmParameters parameters = AlgorithmParameters.getInstance("EC");
            parameters.init(new ECGenParameterSpec(getJavaCurveName()));
            return parameters.getParameterSpec(ECParameterSpec.class);
        }
        catch (final GeneralSecurityException e) {
            throw new UnsupportedOperationException("EC curve " + namedCurve_);
        }
    }

    /**
     * Returns the length of a coordinate (and of the private key) in bytes;
     * 32 for P-256, 48 for P-384 and 66 for P-521.
     *
     * @return the length of a coordinate in bytes
     */
    int getCoordinateLength() {
        return (getParameterSpec().getCurve().getField().getFieldSize() + 7) / 8;
    }

    /**
     * Returns whether the given parameters of an EC key are the ones of the named curve
     * of this algorithm.
     *
     * @param keyParams the parameters of the key
     * @return true if the key belongs to the named curve
     */
    boolean isCurveOf(final ECParameterSpec keyParams) {
        final ECParameterSpec curve = getParameterSpec();
        return curve.getCurve().equals(keyParams.getCurve())
                && curve.getGenerator().equals(keyParams.getGenerator())
                && curve.getOrder().equals(keyParams.getOrder())
                && curve.getCofactor() == keyParams.getCofactor();
    }

    /**
     * Returns whether the point is on the curve (y^2 = x^3 + ax + b mod p).
     *
     * @param spec the curve
     * @param point the point
     * @return true if the point is on the curve
     */
    static boolean isOnCurve(final ECParameterSpec spec, final ECPoint point) {
        if (ECPoint.POINT_INFINITY.equals(point)) {
            return false;
        }
        final BigInteger p = ((ECFieldFp) spec.getCurve().getField()).getP();
        final BigInteger x = point.getAffineX();
        final BigInteger y = point.getAffineY();
        if (x.signum() < 0 || x.compareTo(p) >= 0 || y.signum() < 0 || y.compareTo(p) >= 0) {
            return false;
        }
        final BigInteger left = y.multiply(y).mod(p);
        final BigInteger right = x.pow(3).add(spec.getCurve().getA().multiply(x)).add(spec.getCurve().getB()).mod(p);
        return left.equals(right);
    }

    /**
     * Returns k * G, the public point of the private key k; the JCA has no API for this.
     *
     * @param spec the curve
     * @param k the private key
     * @return the public point
     */
    static ECPoint publicPoint(final ECParameterSpec spec, final BigInteger k) {
        final BigInteger p = ((ECFieldFp) spec.getCurve().getField()).getP();
        final BigInteger a = spec.getCurve().getA();
        final ECPoint generator = spec.getGenerator();

        ECPoint result = ECPoint.POINT_INFINITY;
        for (int i = k.bitLength() - 1; i >= 0; i--) {
            result = add(result, result, p, a);
            if (k.testBit(i)) {
                result = add(result, generator, p, a);
            }
        }
        return result;
    }

    private static ECPoint add(final ECPoint first, final ECPoint second, final BigInteger p, final BigInteger a) {
        if (ECPoint.POINT_INFINITY.equals(first)) {
            return second;
        }
        if (ECPoint.POINT_INFINITY.equals(second)) {
            return first;
        }

        final BigInteger x1 = first.getAffineX();
        final BigInteger y1 = first.getAffineY();
        final BigInteger x2 = second.getAffineX();
        final BigInteger y2 = second.getAffineY();

        final BigInteger lambda;
        if (x1.equals(x2)) {
            if (y1.add(y2).mod(p).signum() == 0) {
                return ECPoint.POINT_INFINITY;
            }
            // point doubling
            lambda = x1.multiply(x1).multiply(BigInteger.valueOf(3)).add(a)
                    .multiply(y1.shiftLeft(1).modInverse(p)).mod(p);
        }
        else {
            lambda = y2.subtract(y1).multiply(x2.subtract(x1).modInverse(p)).mod(p);
        }

        final BigInteger x3 = lambda.multiply(lambda).subtract(x1).subtract(x2).mod(p);
        final BigInteger y3 = lambda.multiply(x1.subtract(x3)).subtract(y1).mod(p);
        return new ECPoint(x3, y3);
    }

    /**
     * Converts to a JS object matching the {@code EcKeyAlgorithm} dictionary:
     * {@code {name: "ECDSA", namedCurve: "P-256"}}.
     *
     * @param scope the JS scope for prototype/parent setup
     * @return the JS algorithm object
     */
    @Override
    public Scriptable toScriptableObject(final VarScope scope) {
        final Scriptable algorithm = JavaScriptEngine.newObject(scope);
        ScriptableObject.putProperty(algorithm, "name", getName());
        ScriptableObject.putProperty(algorithm, "namedCurve", getNamedCurve());
        return algorithm;
    }
}
