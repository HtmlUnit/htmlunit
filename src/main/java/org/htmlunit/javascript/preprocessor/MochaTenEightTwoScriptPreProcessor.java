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
package org.htmlunit.javascript.preprocessor;

import org.htmlunit.ScriptPreProcessor;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlPage;

/**
 * A {@link ScriptPreProcessor} implementation that applies compatibility patches to
 * the browser build (mocha.js) of the mocha 10.8.2 JavaScript test framework.
 * <p>
 * The JavaScript engine htmlunit-corejs (Rhino) does not support classes,
 * async functions and spread in function call arguments so far.
 * This preprocessor rewrites
 * </p>
 * <ul>
 *   <li>the spread call <code>createInvalidLegacyPluginError(...args)</code>
 *       into <code>createInvalidLegacyPluginError.apply(null, args)</code></li>
 *   <li>the class <code>Runner</code> into a constructor function</li>
 *   <li>the async functions <code>Runner.runAsync</code>, <code>Mocha.runGlobalSetup</code>,
 *       <code>Mocha.runGlobalTeardown</code>, <code>Mocha._runGlobalFixtures</code>
 *       and the async arrow function inside of <code>Mocha.run</code>
 *       into functions returning promises</li>
 * </ul>
 * <p>
 * The class can be chained with other {@link ScriptPreProcessor} instances via its constructor.
 * </p>
 * <p>
 * <b>Usage Example:</b>
 * </p>
 * <pre>
 * try (WebClient webClient = new WebClient()) {
 *     webClient.setScriptPreProcessor(new MochaTenEightTwoScriptPreProcessor());
 *     // use webClient as needed
 * }
 * </pre>
 *
 * @author Ronald Brill
 * @see ScriptPreProcessor
 */
public class MochaTenEightTwoScriptPreProcessor implements ScriptPreProcessor {

    private static final String[][] PATCHES = {
        // spread in function call arguments
        {"    return createInvalidLegacyPluginError(...args);\n",
         "    return createInvalidLegacyPluginError.apply(null, args);\n"},

        // class Runner extends EventEmitter
        {"  class Runner extends EventEmitter {\n",
         "  "},
        {"    constructor(suite, opts = {}) {\n"
                + "      super();\n",
         "  var Runner = function (suite, opts) {\n"
                + "      if (opts === undefined) { opts = {}; }\n"
                + "      EventEmitter.call(this);\n"},
        {"    }\n"
                + "  }\n"
                + "\n"
                + "  /**\n"
                + "   * Wrapper for setImmediate",
         "    };\n"
                + "  Object.setPrototypeOf(Runner.prototype, EventEmitter.prototype);\n"
                + "  Object.setPrototypeOf(Runner, EventEmitter);\n"
                + "\n"
                + "  /**\n"
                + "   * Wrapper for setImmediate"},

        // Runner.prototype.runAsync
        {"  Runner.prototype.runAsync = async function runAsync(opts = {}) {\n",
         "  Runner.prototype.runAsync = function runAsync(opts = {}) {\n"},

        // the async arrow function inside of Mocha.prototype.run
        {"    const runAsync = async runner => {\n"
                + "      const context =\n"
                + "        this.options.enableGlobalSetup && this.hasGlobalSetupFixtures()\n"
                + "          ? await this.runGlobalSetup(runner)\n"
                + "          : {};\n"
                + "      const failureCount = await runner.runAsync({\n"
                + "        files: this.files,\n"
                + "        options\n"
                + "      });\n"
                + "      if (this.options.enableGlobalTeardown && this.hasGlobalTeardownFixtures()) {\n"
                + "        await this.runGlobalTeardown(runner, {context});\n"
                + "      }\n"
                + "      return failureCount;\n"
                + "    };\n",
         "    const runAsync = runner => {\n"
                + "      const runIt = context => runner.runAsync({\n"
                + "        files: this.files,\n"
                + "        options\n"
                + "      }).then(failureCount => {\n"
                + "        if (this.options.enableGlobalTeardown && this.hasGlobalTeardownFixtures()) {\n"
                + "          return this.runGlobalTeardown(runner, {context}).then(() => failureCount);\n"
                + "        }\n"
                + "        return failureCount;\n"
                + "      });\n"
                + "      if (this.options.enableGlobalSetup && this.hasGlobalSetupFixtures()) {\n"
                + "        return this.runGlobalSetup(runner).then(runIt);\n"
                + "      }\n"
                + "      return runIt({});\n"
                + "    };\n"},

        // Mocha.prototype.runGlobalSetup
        {"  Mocha.prototype.runGlobalSetup = async function runGlobalSetup(context = {}) {\n"
                + "    const {globalSetup} = this.options;\n"
                + "    if (globalSetup && globalSetup.length) {\n"
                + "      debug('run(): global setup starting');\n"
                + "      await this._runGlobalFixtures(globalSetup, context);\n"
                + "      debug('run(): global setup complete');\n"
                + "    }\n"
                + "    return context;\n"
                + "  };\n",
         "  Mocha.prototype.runGlobalSetup = function runGlobalSetup(context = {}) {\n"
                + "    const {globalSetup} = this.options;\n"
                + "    if (globalSetup && globalSetup.length) {\n"
                + "      debug('run(): global setup starting');\n"
                + "      return this._runGlobalFixtures(globalSetup, context).then(() => {\n"
                + "        debug('run(): global setup complete');\n"
                + "        return context;\n"
                + "      });\n"
                + "    }\n"
                + "    return Promise.resolve(context);\n"
                + "  };\n"},

        // Mocha.prototype.runGlobalTeardown
        {"  Mocha.prototype.runGlobalTeardown = async function runGlobalTeardown(\n"
                + "    context = {}\n"
                + "  ) {\n"
                + "    const {globalTeardown} = this.options;\n"
                + "    if (globalTeardown && globalTeardown.length) {\n"
                + "      debug('run(): global teardown starting');\n"
                + "      await this._runGlobalFixtures(globalTeardown, context);\n"
                + "    }\n"
                + "    debug('run(): global teardown complete');\n"
                + "    return context;\n"
                + "  };\n",
         "  Mocha.prototype.runGlobalTeardown = function runGlobalTeardown(\n"
                + "    context = {}\n"
                + "  ) {\n"
                + "    const {globalTeardown} = this.options;\n"
                + "    let result = Promise.resolve();\n"
                + "    if (globalTeardown && globalTeardown.length) {\n"
                + "      debug('run(): global teardown starting');\n"
                + "      result = this._runGlobalFixtures(globalTeardown, context);\n"
                + "    }\n"
                + "    return result.then(() => {\n"
                + "      debug('run(): global teardown complete');\n"
                + "      return context;\n"
                + "    });\n"
                + "  };\n"},

        // Mocha.prototype._runGlobalFixtures
        {"  Mocha.prototype._runGlobalFixtures = async function _runGlobalFixtures(\n"
                + "    fixtureFns = [],\n"
                + "    context = {}\n"
                + "  ) {\n"
                + "    for await (const fixtureFn of fixtureFns) {\n"
                + "      await fixtureFn.call(context);\n"
                + "    }\n"
                + "    return context;\n"
                + "  };\n",
         "  Mocha.prototype._runGlobalFixtures = function _runGlobalFixtures(\n"
                + "    fixtureFns = [],\n"
                + "    context = {}\n"
                + "  ) {\n"
                + "    return fixtureFns.reduce(\n"
                + "      (promise, fixtureFn) => promise.then(() => fixtureFn.call(context)),\n"
                + "      Promise.resolve()\n"
                + "    ).then(() => context);\n"
                + "  };\n"}
    };

    private final ScriptPreProcessor nextScriptPreProcessor_;

    /**
     * Ctor.
     */
    public MochaTenEightTwoScriptPreProcessor() {
        nextScriptPreProcessor_ = null;
    }

    /**
     * Ctor.
     * @param nextScriptPreProcessor the next {@link ScriptPreProcessor}
     */
    public MochaTenEightTwoScriptPreProcessor(final ScriptPreProcessor nextScriptPreProcessor) {
        nextScriptPreProcessor_ = nextScriptPreProcessor;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String preProcess(final HtmlPage htmlPage, final String sourceCode, final String sourceName,
            final int lineNumber, final HtmlElement htmlElement) {

        String patchedSourceCode = sourceCode;

        if (sourceName.contains("/mocha.js") && !sourceName.contains("/mocha.js#")
                && sourceCode.startsWith("// mocha@10.8.2 ")) {
            // the file might be checked out with windows line endings
            final boolean crlf = sourceCode.contains("\r\n");
            for (final String[] patch : PATCHES) {
                if (crlf) {
                    patchedSourceCode = patchedSourceCode.replace(
                            patch[0].replace("\n", "\r\n"), patch[1].replace("\n", "\r\n"));
                }
                else {
                    patchedSourceCode = patchedSourceCode.replace(patch[0], patch[1]);
                }
            }
        }

        if (nextScriptPreProcessor_ != null) {
            return nextScriptPreProcessor_.preProcess(htmlPage, patchedSourceCode, sourceName, lineNumber, htmlElement);
        }

        return patchedSourceCode;
    }
}
