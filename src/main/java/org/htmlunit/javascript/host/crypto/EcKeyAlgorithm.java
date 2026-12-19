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

import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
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
     * Returns whether the given parameters of an EC key are the ones of the named curve
     * of this algorithm.
     *
     * @param keyParams the parameters of the key
     * @return true if the key belongs to the named curve
     */
    boolean isCurveOf(final ECParameterSpec keyParams) {
        try {
            final AlgorithmParameters parameters = AlgorithmParameters.getInstance("EC");
            parameters.init(new ECGenParameterSpec(getJavaCurveName()));
            final ECParameterSpec curve = parameters.getParameterSpec(ECParameterSpec.class);
            return curve.getCurve().equals(keyParams.getCurve())
                    && curve.getGenerator().equals(keyParams.getGenerator())
                    && curve.getOrder().equals(keyParams.getOrder())
                    && curve.getCofactor() == keyParams.getCofactor();
        }
        catch (final GeneralSecurityException e) {
            return false;
        }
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
