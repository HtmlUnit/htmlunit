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
package org.htmlunit.archunit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import java.lang.reflect.Executable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

import org.apache.commons.lang3.StringUtils;
import org.htmlunit.corejs.javascript.Scriptable;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.configuration.JsxAnyReturnType;
import org.htmlunit.javascript.configuration.JsxClass;
import org.htmlunit.javascript.configuration.JsxClasses;
import org.htmlunit.javascript.configuration.JsxConstant;
import org.htmlunit.javascript.configuration.JsxConstructor;
import org.htmlunit.javascript.configuration.JsxFunction;
import org.htmlunit.javascript.configuration.JsxGetter;
import org.htmlunit.javascript.configuration.JsxSetter;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaCodeUnit;
import com.tngtech.archunit.core.domain.JavaConstructorCall;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.domain.Source;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.GeneralCodingRules;

/**
 * Architecture tests.
 *
 * @author Ronald Brill
 */
@AnalyzeClasses(packages = "org.htmlunit", importOptions = ImportOption.DoNotIncludeTests.class)
public class ArchitectureTest {

    /**
     * Utility classes should be placed in 'org.htmlunit.util'.
     */
    @ArchTest
    public static final ArchRule utilsPackageRule = classes()
        .that().haveNameMatching(".*Util.?")

        .and().doNotHaveFullyQualifiedName("org.htmlunit.cssparser.util.ParserUtils")
        .and().doNotHaveFullyQualifiedName("org.htmlunit.http.HttpUtils")
        .and().doNotHaveFullyQualifiedName("org.htmlunit.util.brotli.Utils")

        .and().doNotHaveFullyQualifiedName("org.htmlunit.javascript.host.html.HTMLHyperlinkElementUtils")


        .and().doNotHaveFullyQualifiedName("org.htmlunit.platform.font.AwtFontUtil")
        .and().doNotHaveFullyQualifiedName("org.htmlunit.platform.font.FontUtil")
        .and().doNotHaveFullyQualifiedName("org.htmlunit.platform.font.NoOpFontUtil")

        .and().doNotHaveFullyQualifiedName("org.htmlunit.csp.Utils")
        .and().doNotHaveFullyQualifiedName("org.htmlunit.cyberneko.util.StringUtils")

        .and().resideOutsideOfPackage("org.htmlunit.corejs..")

        .should().resideInAPackage("org.htmlunit.util");

    /**
     * Do not use awt if not really needed (because not available on android).
     */
    @ArchTest
    public static final ArchRule awtPackageRule = noClasses()
        .that()
            .resideOutsideOfPackage("org.htmlunit.platform..")
            .and().resideOutsideOfPackage("org.htmlunit.corejs.javascript.tools..")
        .should().dependOnClassesThat().resideInAnyPackage("java.awt..");

    /**
     * Do not call our own deprecated methods (this includes core-js, neko, cssparser, ...);
     * the deprecated methods itself are allowed to do this.
     */
    @ArchTest
    public static final ArchRule deprecatedMethodsRule = noClasses()
        .that(new DescribedPredicate<JavaClass>("are part of this project") {
            @Override
            public boolean test(final JavaClass clazz) {
                // the classes of the libraries are loaded from a jar
                return clazz.getSource().map(source -> "file".equals(source.getUri().getScheme())).orElse(false);
            }
        })
        .should().callCodeUnitWhere(new DescribedPredicate<JavaCall<?>>("the HtmlUnit method is deprecated") {
            @Override
            public boolean test(final JavaCall<?> call) {
                return call.getTargetOwner().getPackageName().startsWith("org.htmlunit")
                        && call.getTarget().resolveMember().map(this::isDeprecated).orElse(false)
                        && !isDeprecated(call.getOrigin());
            }

            private boolean isDeprecated(final JavaCodeUnit codeUnit) {
                return codeUnit.isAnnotatedWith(Deprecated.class)
                        || codeUnit.getOwner().isAnnotatedWith(Deprecated.class);
            }
        });

    /**
     * Do not use org.apache.commons.lang3.StringUtils.isEmpty(CharSequence).
     */
    @ArchTest
    public static final ArchRule apacheStringUtilsIsEmptyRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.StringUtils.class, "isEmpty", CharSequence.class);

    /**
     * Do not use org.apache.commons.lang3.StringUtils.isBlank(CharSequence).
     */
    @ArchTest
    public static final ArchRule apacheStringUtilsIsBlankRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.StringUtils.class, "isBlank", CharSequence.class);

    /**
     * Do not use org.apache.commons.lang3.StringUtils.isNotBlank(CharSequence).
     */
    @ArchTest
    public static final ArchRule apacheStringUtilsIsNotBlankRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.StringUtils.class, "isNotBlank", CharSequence.class);

    /**
     * Do not use org.apache.commons.lang3.StringUtils.toRootLowerCase(String).
     */
    @ArchTest
    public static final ArchRule apacheStringUtilstoRootLowerCaseRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.StringUtils.class, "toRootLowerCase", String.class);

    /**
     * Do not use org.apache.commons.lang3.StringUtils.substringBefore(String, string).
     */
    @ArchTest
    public static final ArchRule apacheStringUtilsSubstringBeforeRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.StringUtils.class, "substringBefore", String.class, String.class);

    /**
     * Do not use org.apache.commons.lang3.StringUtils.isNotEmpty(String).
     */
    @ArchTest
    public static final ArchRule apacheStringUtilsIsNotEmptyRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.math.NumberUtils.class, "toInt", String.class, Integer.class);

    /**
     * Do not use org.apache.commons.lang3.Strings.startsWith(CharSequence, CharSequence).
     */
    @ArchTest
    public static final ArchRule apacheStringsStartsWithRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.Strings.class, "startsWith", CharSequence.class, CharSequence.class);

    /**
     * Do not use org.apache.commons.lang3.Strings.endsWith(CharSequence, CharSequence).
     */
    @ArchTest
    public static final ArchRule apacheStringsEndsWithRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.Strings.class, "endsWith", CharSequence.class, CharSequence.class);

    /**
     * Do not use org.apache.commons.lang3.Strings.contains(CharSequence, CharSequence).
     */
    @ArchTest
    public static final ArchRule apacheStringsContainsRule = noClasses()
        .should().callMethod(org.apache.commons.lang3.Strings.class, "contains", CharSequence.class, CharSequence.class);

    /**
     * Do not use org.apache.commons.lang3.builder.HashCodeBuilder.
     */
    @ArchTest
    public static final ArchRule apacheHashCodeBuilderRule = noClasses()
            .should().dependOnClassesThat().haveFullyQualifiedName("org.apache.commons.lang3.builder.HashCodeBuilder");

    /**
     * Do not use org.apache.commons.lang3.math.NumberUtils.
     */
    @ArchTest
    public static final ArchRule apacheNumberUtilsRule = noClasses()
        .should().dependOnClassesThat().haveFullyQualifiedName("org.apache.commons.lang3.math.NumberUtils");

    /**
     * JsxClasses are always in the javascript package.
     */
    @ArchTest
    public static final ArchRule jsxClassAnnotationPackages = classes()
            .that().areAnnotatedWith(JsxClass.class)
            .should().resideInAPackage("..javascript..");

    /**
     * Every JsxConstant should be public static final.
     * <p>
     * AbstractJavaScriptConfiguration.process(ClassConfiguration, String, SupportedBrowser)
     * stores the value.
     */
    @ArchTest
    public static final ArchRule jsxConstant = fields()
            .that().areAnnotatedWith(JsxConstant.class)
            .should().haveModifier(JavaModifier.PUBLIC)
            .andShould().haveModifier(JavaModifier.STATIC)
            .andShould().haveModifier(JavaModifier.FINAL);

    /**
     * Every JsxConstant should be a string, int, or long.
     */
    @ArchTest
    public static final ArchRule jsxConstantType = fields()
            .that().areAnnotatedWith(JsxConstant.class)
            .should().haveRawType(String.class)
            .orShould().haveRawType("int")
            .orShould().haveRawType("long");

    /**
     * JsxGetter/Setter/Functions are always in the javascript package.
     */
    @ArchTest
    public static final ArchRule jsxAnnotationPackages = methods()
            .that().areAnnotatedWith(JsxGetter.class)
                    .or().areAnnotatedWith(JsxSetter.class)
                    .or().areAnnotatedWith(JsxFunction.class)
                    .or().areAnnotatedWith(JsxConstructor.class)
                    .or().areAnnotatedWith(JsxConstant.class)
            .should().beDeclaredInClassesThat().resideInAPackage("..javascript..");

    /**
     * JsxGetter/Setter/Functions only valid in classes annotated as JsxClass.
     */
    @ArchTest
    public static final ArchRule jsxAnnotationJsxClass = methods()
            .that().areAnnotatedWith(JsxGetter.class)
                    .or().areAnnotatedWith(JsxSetter.class)
                    .or().areAnnotatedWith(JsxFunction.class)
                    .or().areAnnotatedWith(JsxConstructor.class)
                    .or().areAnnotatedWith(JsxConstant.class)
            .should().beDeclaredInClassesThat().areAnnotatedWith(JsxClass.class)
            .orShould().beDeclaredInClassesThat().areAnnotatedWith(JsxClasses.class);

    private static final DescribedPredicate<? super JavaClass> isAssignableToScriptable =
            new DescribedPredicate<>("@is not assignable to Scriptable") {
                @Override
                public boolean test(final JavaClass javaClass) {
                    // we have to build a more complex implemenation because
                    // javaClass.isAssignableTo(Scriptable.class);
                    // checks also all superclasses
                    // Therefore we have to switch back to the real java class.
                    try {
                        if (javaClass.isPrimitive()) {
                            return false;
                        }

                        return Scriptable.class.isAssignableFrom(Class.forName(javaClass.getFullName()));
                    }
                    catch (final ClassNotFoundException e) {
                        throw new RuntimeException(e.getMessage(), e);
                    }
                }
            };

    /**
     * JsxGetter should only return Scriptable's (or Java types JavaScript can use directly);
     * getters with an 'any' or union type return {@code Object} and are marked with {@link JsxAnyReturnType}.
     */
    @ArchTest
    public static final ArchRule jsxGetterReturnType = methods()
            .that()
                .areAnnotatedWith(JsxGetter.class)
                .and().areNotAnnotatedWith(JsxAnyReturnType.class)
                // javac copies the annotations to the bridge method of a getter overriding one with
                // another return type (e.g. String getValue() overriding Object getValue())
                .and().doNotHaveModifier(JavaModifier.BRIDGE)
            .should().haveRawReturnType(String.class)
            .orShould().haveRawReturnType("int")
            .orShould().haveRawReturnType(Integer.class)
            .orShould().haveRawReturnType("long")
            .orShould().haveRawReturnType("double")
            .orShould().haveRawReturnType(Double.class)
            .orShould().haveRawReturnType("boolean")
            .orShould().haveRawReturnType(isAssignableToScriptable);

    /**
     * {@link JsxAnyReturnType} is only used for methods with the return type {@code Object}.
     */
    @ArchTest
    public static final ArchRule jsxAnyReturnType = methods()
            .that()
                .areAnnotatedWith(JsxAnyReturnType.class)
                .and().doNotHaveModifier(JavaModifier.BRIDGE)
            .should().haveRawReturnType(Object.class);

    /**
     * {@link JsxAnyReturnType} is only used for JsxGetter's and JsxFunction's.
     */
    @ArchTest
    public static final ArchRule jsxAnyReturnTypeUsage = methods()
            .that()
                .areAnnotatedWith(JsxAnyReturnType.class)
            .should().beAnnotatedWith(JsxGetter.class)
            .orShould().beAnnotatedWith(JsxFunction.class);

    /**
     * JsxSetter should only return void.
     */
    @ArchTest
    public static final ArchRule jsxSetterReturnType = methods()
            .that()
                .areAnnotatedWith(JsxSetter.class)
            .should().haveRawReturnType("void");

    /**
     * JsxFunctions should only return Scriptable's (or Java types JavaScript can use directly);
     * functions with an 'any' or union type return {@code Object} and are marked with {@link JsxAnyReturnType}.
     */
    @ArchTest
    public static final ArchRule jsxFunctionReturnType = methods()
            .that()
                .areAnnotatedWith(JsxFunction.class)
                .and().areNotAnnotatedWith(JsxAnyReturnType.class)
                // see jsxGetterReturnType
                .and().doNotHaveModifier(JavaModifier.BRIDGE)
            .should().haveRawReturnType(String.class)
            .orShould().haveRawReturnType("int")
            .orShould().haveRawReturnType("long")
            .orShould().haveRawReturnType("double")
            .orShould().haveRawReturnType("boolean")
            .orShould().haveRawReturnType("void")
            .orShould().haveRawReturnType(isAssignableToScriptable);

    /**
     * JsxConstructor should not used for constructors.
     */
    @ArchTest
    public static final ArchRule jsxAnnotationJsxConstructor = constructors()
            .should().notBeAnnotatedWith(JsxConstructor.class);

    /**
     * JsxConstructor should have name jsConstructor.
     */
    @ArchTest
    public static final ArchRule jsxAnnotationJsxConstructorNaming = methods()
            .that().areAnnotatedWith(JsxConstructor.class)
            .should().haveName("jsConstructor");

    /**
     * JsxGetter/Setter/Functions should not use a short as parameter.
     */
    @ArchTest
    public static final ArchRule jsxAnnotationParameterType = methods()
            .that().areAnnotatedWith(JsxGetter.class)
                    .or().areAnnotatedWith(JsxSetter.class)
                    .or().areAnnotatedWith(JsxFunction.class)
            .should().notHaveRawParameterTypes("short")
            .andShould().notHaveRawParameterTypes("float");

    /**
     * Every JsxGetter has to be named get... or is....
     */
    @ArchTest
    public static final ArchRule jsxGetterAnnotationStartsWithGet = methods()
            .that().areAnnotatedWith(JsxGetter.class)
            .should().haveNameStartingWith("get")
            .orShould().haveNameStartingWith("is");

    private static final DescribedPredicate<JavaMethod> haveJsxGetterWithNonDefaultPropertyName =
            new DescribedPredicate<>("@JsxGetter has a non default propertyName") {
                @Override
                public boolean test(final JavaMethod method) {
                    return StringUtils.isNotEmpty(method.getAnnotationOfType(JsxGetter.class).propertyName());
                }
            };

    /**
     * Every JsxGetter with propertyName defined has to end in '_js'.
     */
    @ArchTest
    public static final ArchRule jsxGetterAnnotationPostfix = methods()
            .that().areAnnotatedWith(JsxGetter.class)
            .and(haveJsxGetterWithNonDefaultPropertyName)
            .should().haveNameEndingWith("_js");

    /**
     * Every JsxGetter has to be named get... or is....
     */
    @ArchTest
    public static final ArchRule jsxSetterAnnotationStartsWithSet = methods()
            .that().areAnnotatedWith(JsxSetter.class)
            .should().haveNameStartingWith("set");

    private static final DescribedPredicate<JavaMethod> haveJsxSetterWithNonDefaultPropertyName =
            new DescribedPredicate<>("@JsxSetter has a non default propertyName") {
                @Override
                public boolean test(final JavaMethod method) {
                    return StringUtils.isNotEmpty(method.getAnnotationOfType(JsxSetter.class).propertyName());
                }
            };

    /**
     * Every JsxSetter with propertyName defined has to end in '_js'.
     */
    @ArchTest
    public static final ArchRule jsxSetterAnnotationPostfix = methods()
            .that().areAnnotatedWith(JsxSetter.class)
            .and(haveJsxSetterWithNonDefaultPropertyName)
            .should().haveNameEndingWith("_js");

    private static final ArchCondition<JavaMethod> hasMatchingGetter =
            new ArchCondition<>("every @JsxSetter needs a matching @JsxGetter") {
                @Override
                public void check(final JavaMethod method, final ConditionEvents events) {
                    String getterName = "g" + method.getName().substring(1);
                    if (method.getOwner().tryGetMethod(getterName).isPresent()) {
                        return;
                    }

                    getterName = "is" + method.getName().substring(3);
                    if (method.getOwner().tryGetMethod(getterName).isPresent()) {
                        return;
                    }

                    events.add(SimpleConditionEvent.violated(method,
                            "No matching JsxGetter found for " + method.getFullName()));
                }
            };

    /**
     * Every @JsxSetter needs a matching @JsxGetter.
     */
    @ArchTest
    public static final ArchRule setterNeedsMatchingGetter = methods()
            .that().areAnnotatedWith(JsxSetter.class)
            .should(hasMatchingGetter);

    /**
     * Do not overwrite toString for javascript, use jsToString and define the
     * functionName in the @JsxFunction annotation.
     */
    @ArchTest
    public static final ArchRule jsToString = methods()
            .that().areAnnotatedWith(JsxFunction.class)
            .should().haveNameNotMatching("toString");

    /**
     * Make sure to not use java.lang.reflect.Executable.
     */
    @ArchTest
    public static final ArchRule android7Executable = noClasses()
            .should().dependOnClassesThat().haveFullyQualifiedName(Executable.class.getName());

    /**
     * Make sure to not use {@link ThreadLocal#withInitial(java.util.function.Supplier)}.
     */
    @ArchTest
    public static final ArchRule android7ThreadLocalWithInitial = noClasses()
            .should().callMethod(ThreadLocal.class, "withInitial", Supplier.class);

    /**
     * Make sure to not use org.w3c.dom.traversal.TreeWalker.
     */
    @ArchTest
    public static final ArchRule androidTreeWalker = noClasses()
            .that()
                .doNotHaveFullyQualifiedName("org.htmlunit.html.HtmlDomTreeWalker")
                .and().doNotHaveFullyQualifiedName("org.htmlunit.platform.dom.traversal.DomTreeWalker")
                .and().doNotHaveFullyQualifiedName("org.htmlunit.SgmlPage")
            .should().dependOnClassesThat().haveFullyQualifiedName("org.w3c.dom.traversal.TreeWalker");

    /**
     * Make sure to not use org.w3c.dom.traversal.DocumentTraversal.
     */
    @ArchTest
    public static final ArchRule androidDocumentTraversal = noClasses()
            .should().dependOnClassesThat().haveFullyQualifiedName("org.w3c.dom.traversal.DocumentTraversal");

    /**
     * Make sure to not use javax.imageio.
     */
    @ArchTest
    public static final ArchRule androidRanges = noClasses()
        .should().dependOnClassesThat().resideInAnyPackage("org.w3c.dom.ranges..");


    /**
     * Make sure to not use javax.imageio.
     */
    @ArchTest
    public static final ArchRule androidImageio = noClasses()
         .that()
            .doNotHaveFullyQualifiedName("org.htmlunit.platform.image.ImageIOImageData")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.platform.image.ImageIOImageData$ImageIOImageDataCleaningAction")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.platform.canvas.rendering.AwtRenderingBackend")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.platform.canvas.rendering.AwtRenderingBackend")
        .should().dependOnClassesThat().resideInAnyPackage("javax.imageio..");

    /**
     * Make sure to not use Xerces.
     */
    @ArchTest
    public static final ArchRule xerces = noClasses()
        .that()
            .doNotHaveFullyQualifiedName("org.htmlunit.platform.util.XmlUtilsXercesHelper")
        .should().dependOnClassesThat().resideInAnyPackage("org.apache.xerces..");

    /**
     * Make sure to not use jdk - Xerces.
     */
    @ArchTest
    public static final ArchRule jdkXerces = noClasses()
        .that()
            .doNotHaveFullyQualifiedName("org.htmlunit.platform.util.XmlUtilsSunXercesHelper")
        .should().dependOnClassesThat().resideInAnyPackage("com.sun.org.apache.xerces..");

    /**
     * Make sure the httpclient is only accessed from the adapter classes.
     */
    @ArchTest
    public static final ArchRule httpClient = noClasses()
        .that()
            .doNotHaveFullyQualifiedName("org.htmlunit.HttpWebConnection")
            .and().areNotInnerClasses()
            .and().areNotMemberClasses()

            .and().doNotHaveFullyQualifiedName("org.htmlunit.WebClient")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.WebRequest")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.DefaultCredentialsProvider")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.websocket.WebSocketConnection")

            .and().resideOutsideOfPackage("org.htmlunit.httpclient..")
        .should().dependOnClassesThat().resideInAnyPackage("org.apache.hc..");

    /**
     * Make sure the HttpWebConnection is the only entry into the HttpClient adapter.
     */
    @ArchTest
    public static final ArchRule httpWebConnection = noClasses()
        .that()
            .doNotHaveFullyQualifiedName("org.htmlunit.HttpWebConnection")
            .and().areNotInnerClasses()
            .and().areNotMemberClasses()

            .and().doNotHaveFullyQualifiedName("org.htmlunit.WebClient")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.WebRequest")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.DefaultCredentialsProvider")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.websocket.WebSocketConnection")

            .and().resideOutsideOfPackage("org.htmlunit.httpclient..")
        .should().dependOnClassesThat().resideInAnyPackage("org.htmlunit.httpclient..");

    /**
     * Do not use core-js dependencies outside of the adapter.
     */
    @ArchTest
    public static final ArchRule corejsPackageRule = noClasses()
        .that()
            .doNotHaveFullyQualifiedName("org.htmlunit.WebConsole")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.WebConsole$1")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.ScriptException")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.DomElement")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.HtmlDialog")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.HtmlDialog$1")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.HtmlInput")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.HtmlPage")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.util.WebClientUtils")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.csp.ContentSecurityPolicy")

            .and().resideOutsideOfPackage("org.htmlunit.javascript..")

            .and().resideOutsideOfPackage("org.htmlunit.corejs..")
        .should().dependOnClassesThat().resideInAnyPackage("org.htmlunit.corejs..");

    /**
     * Do not use core-js ScriptRuntime outside of the JavaScriptEngine.
     */
    @ArchTest
    public static final ArchRule corejsScriptRuntimeRule = noClasses()
        .that()
            .doNotHaveFullyQualifiedName("org.htmlunit.javascript.host.URLSearchParams")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.javascript.host.fetch.Headers")

            .and().doNotHaveFullyQualifiedName("org.htmlunit.javascript.HtmlUnitContextFactory")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.javascript.JavaScriptEngine")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.javascript.JavaScriptEngine$2")
            .and().resideOutsideOfPackage("org.htmlunit.corejs..")

        .should().dependOnClassesThat().haveFullyQualifiedName("org.htmlunit.corejs.javascript.ScriptRuntime");

    /**
     * Do not use core-js org.htmlunit.corejs.javascript.Undefined.instance directly.
     */
    @ArchTest
    public static final ArchRule corejsUndefinedRule = noClasses()
        .that()
            .doNotHaveFullyQualifiedName("org.htmlunit.javascript.JavaScriptEngine")
            .and().resideOutsideOfPackage("org.htmlunit.corejs..")

        .should().dependOnClassesThat().haveFullyQualifiedName("org.htmlunit.corejs.javascript.Undefined");

    /**
     * Do not use core-js Context.toBoolean().
     */
    @ArchTest
    public static final ArchRule corejsContextToBooleanRule = noClasses()
        .that()
            .resideOutsideOfPackage("org.htmlunit.corejs..")

        .should().callMethod(org.htmlunit.corejs.javascript.Context.class, "toBoolean", Object.class);

    /**
     * Do not use core-js Context.toNumber().
     */
    @ArchTest
    public static final ArchRule corejsContextToNumberRule = noClasses()
        .that()
            .resideOutsideOfPackage("org.htmlunit.corejs..")

        .should().callMethod(org.htmlunit.corejs.javascript.Context.class, "toNumber", Object.class);

    /**
     * Do not use core-js Context.toString().
     */
    @ArchTest
    public static final ArchRule corejsContextToStringRule = noClasses()
        .that()
            .resideOutsideOfPackage("org.htmlunit.corejs..")

        .should().callMethod(org.htmlunit.corejs.javascript.Context.class, "toString", Object.class);

    /**
     * Do not use core-js ScriptRuntime outside of the JavaScriptEngine.
     */
    @ArchTest
    public static final ArchRule javaScriptEngineRule = noClasses()
        .that()
            .resideOutsideOfPackage("org.htmlunit.javascript..")

            .and().doNotHaveFullyQualifiedName("org.htmlunit.WebClient")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.ScriptResult")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.DomElement")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.HtmlPage")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.util.DebuggingWebConnection")
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.csp.ContentSecurityPolicy")

        .should().dependOnClassesThat().haveFullyQualifiedName("org.htmlunit.javascript.JavaScriptEngine");

    /**
     * Do not use the old HttpClient 4 (issue #1159).
     */
    @ArchTest
    public static final ArchRule httpClient4PackageRule = noClasses()
        .should().dependOnClassesThat().resideInAnyPackage("org.apache.http..");

    /**
     * Do not use jetty.
     */
    @ArchTest
    public static final ArchRule jettyPackageRule = noClasses()
        .should().dependOnClassesThat().resideInAnyPackage("org.eclipse.jetty..");

    /**
     * Some methods should not be used.
     */
    @ArchTest
    public static final ArchRule forbidObjectsRequireNonNull = noClasses()
        .that()
            .resideOutsideOfPackage("org.htmlunit.corejs..")
            .and().resideOutsideOfPackage("org.htmlunit.cyberneko..")

            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.DomNode") // strange but reports method fireAddition() on jenkins
            .and().doNotHaveFullyQualifiedName("org.htmlunit.html.HtmlPage") // strange but reports method notifyNodeAdded() on jenkins

        .should().callMethod(Objects.class, "requireNonNull", Object.class); // Objects.requireNonNull(Object) is forbidden, always add a message

    /**
     * The classes of HtmlUnit itself. The dependencies in the 'org.htmlunit' package (core-js, neko,
     * cssparser, xpath, csp) are imported from their jars.
     */
    private static final DescribedPredicate<JavaClass> HTMLUNIT_CLASSES = DescribedPredicate.describe(
            "are HtmlUnit classes",
            javaClass -> {
                final Source source = javaClass.getSource().orElse(null);
                return source != null && !"jar".equals(source.getUri().getScheme());
            });

    /**
     * A library does not log through java.util.logging.
     */
    @ArchTest
    public static final ArchRule noJavaUtilLogging = noClasses()
        .that(HTMLUNIT_CLASSES)
        .should(GeneralCodingRules.USE_JAVA_UTIL_LOGGING);

    /**
     * A library does not end the JVM.
     */
    @ArchTest
    public static final ArchRule noSystemExit = noClasses()
        .that(HTMLUNIT_CLASSES)
        .should().callMethod(System.class, "exit", int.class)
        .orShould().callMethod(Runtime.class, "exit", int.class)
        .orShould().callMethod(Runtime.class, "halt", int.class);

    /**
     * Public static fields are constants.
     */
    @ArchTest
    public static final ArchRule publicStaticFieldsAreFinal = fields()
        .that().areStatic()
            .and().arePublic()
            .and().areDeclaredInClassesThat(HTMLUNIT_CLASSES)
        .should().beFinal();

    /**
     * Class.newInstance() is deprecated since Java 9 and passes checked exceptions of the constructor through.
     */
    @ArchTest
    public static final ArchRule noClassNewInstance = noClasses()
        .that(HTMLUNIT_CLASSES)
        .should().callMethod(Class.class, "newInstance")
        .because("use getDeclaredConstructor().newInstance()");

    /**
     * Code units that create host objects which are not initialized there; the object
     * is either initialized by the caller or never handed to JavaScript.
     */
    private static final Set<String> HOST_OBJECT_INIT_EXCEPTIONS = Set.of(
            // factories, the caller (DataTransferItemList) initializes the item
            "org.htmlunit.javascript.host.draganddrop.DataTransferItem.buildStringItem",
            "org.htmlunit.javascript.host.draganddrop.DataTransferItem.buildFileItem",

            // the files are initialized by FileList.setParentScope()
            "org.htmlunit.javascript.host.file.FileList.<init>",

            // the URL is only used internally
            "org.htmlunit.javascript.host.URLSearchParams.jsConstructor",

            // matrices used internally for the calculations
            "org.htmlunit.javascript.host.dom.DOMMatrixReadOnly.translateSelfInternal",
            "org.htmlunit.javascript.host.dom.DOMMatrixReadOnly.scaleSelfInternal",
            "org.htmlunit.javascript.host.dom.DOMMatrixReadOnly.skewXSelfInternal",
            "org.htmlunit.javascript.host.dom.DOMMatrixReadOnly.skewYSelfInternal",
            "org.htmlunit.javascript.host.dom.DOMMatrixReadOnly.createRotation",
            "org.htmlunit.javascript.host.dom.DOMMatrixReadOnly.fromMatrixInit",
            "org.htmlunit.javascript.host.dom.DOMMatrixReadOnly.fromTypedArray",
            "org.htmlunit.javascript.host.dom.DOMMatrixTransformListParser.parse",
            "org.htmlunit.javascript.host.dom.DOMMatrixTransformListParser.apply");

    private static final String SET_PROTOTYPE = "setPrototype";
    private static final String SET_PARENT_SCOPE = "setParentScope";

    /**
     * Host objects created by HtmlUnit have to get a parent scope and a prototype; otherwise JavaScript
     * can't use them (no methods, no properties, e.g. {@code name} is undefined).
     * The rule checks that every code unit creating a host object calls
     * {@code setPrototype()} and {@code setParentScope()}, directly, in a called method or
     * in the constructor of the created object.
     * This does not prove that the calls are made for the same object, but finds the forgotten cases.
     */
    @ArchTest
    public static final ArchRule hostObjectsAreInitialized = classes()
        .that(HTMLUNIT_CLASSES)
        .should(new ArchCondition<JavaClass>("initialize the created host objects (parent scope and prototype)") {
            private final Map<JavaCodeUnit, Set<String>> initCalls_ = new HashMap<>();

            @Override
            public void check(final JavaClass javaClass, final ConditionEvents events) {
                for (final JavaCodeUnit codeUnit : javaClass.getCodeUnits()) {
                    if (HOST_OBJECT_INIT_EXCEPTIONS.contains(javaClass.getName() + "." + codeUnit.getName())) {
                        continue;
                    }

                    for (final JavaConstructorCall call : codeUnit.getConstructorCallsFromSelf()) {
                        final JavaClass created = call.getTargetOwner();
                        if (!created.isAssignableTo(HtmlUnitScriptable.class)) {
                            continue;
                        }
                        // super(...) and this(...)
                        if (codeUnit.isConstructor() && javaClass.isAssignableTo(created.getName())) {
                            continue;
                        }
                        // rhino initializes the object returned by a static jsConstructor
                        if (codeUnit.isAnnotatedWith(JsxConstructor.class)
                                && codeUnit.getModifiers().contains(JavaModifier.STATIC)
                                && created.equals(javaClass)) {
                            continue;
                        }

                        final Set<String> calls = new HashSet<>(initCalls(codeUnit));
                        call.getTarget().resolveMember().ifPresent(ctor -> calls.addAll(initCalls(ctor)));

                        final List<String> missing = new ArrayList<>();
                        if (!calls.contains(SET_PROTOTYPE)) {
                            missing.add(SET_PROTOTYPE + "()");
                        }
                        if (!calls.contains(SET_PARENT_SCOPE)) {
                            missing.add(SET_PARENT_SCOPE + "()");
                        }
                        if (!missing.isEmpty()) {
                            final String message = String.format("%s creates %s but does not call %s",
                                    call.getDescription(), created.getSimpleName(), String.join(" and ", missing));
                            events.add(SimpleConditionEvent.violated(call, message));
                        }
                    }
                }
            }

            /**
             * Collects the initialization methods called by the code unit,
             * including the ones called by other HtmlUnit methods (up to ten levels).
             * This is a breadth-first search because the result must not depend on the order of the classes.
             */
            private Set<String> initCalls(final JavaCodeUnit codeUnit) {
                final Set<String> cached = initCalls_.get(codeUnit);
                if (cached != null) {
                    return cached;
                }

                final Set<String> result = new HashSet<>();
                final Set<JavaCodeUnit> visited = new HashSet<>(Set.of(codeUnit));
                List<JavaCodeUnit> level = List.of(codeUnit);
                for (int depth = 0; depth <= 10 && !level.isEmpty() && result.size() < 2; depth++) {
                    final List<JavaCodeUnit> nextLevel = new ArrayList<>();
                    for (final JavaCodeUnit current : level) {
                        for (final JavaCall<?> call : current.getCallsFromSelf()) {
                            final String name = call.getName();
                            if (SET_PROTOTYPE.equals(name) || SET_PARENT_SCOPE.equals(name)) {
                                result.add(name);
                            }
                            else if (call.getTargetOwner().getPackageName().startsWith("org.htmlunit")) {
                                call.getTarget().resolveMember()
                                    .filter(visited::add)
                                    .ifPresent(nextLevel::add);
                            }
                        }
                    }
                    level = nextLevel;
                }
                initCalls_.put(codeUnit, result);
                return result;
            }
        });
}
