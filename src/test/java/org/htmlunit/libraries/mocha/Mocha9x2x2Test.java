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
package org.htmlunit.libraries.mocha;

import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for <a href="https://mochajs.org/">Mocha</a> 9.2.2
 * (the last version that does not use classes).
 *
 * @author Ronald Brill
 */
public class Mocha9x2x2Test extends MochaTestBase {

    /**
     * {@inheritDoc}
     */
    @Override
    protected String getVersion() {
        return "9.2.2";
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite passes",
            "fail suite fails: boom",
            "pass suite nested passes",
            "end 3 tests, 2 passes, 1 failures, 0 pending"})
    public void passAndFail() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('passes', function() {});\n"
                + "    it('fails', function() { throw new Error('boom'); });\n"
                + "    describe('nested', function() {\n"
                + "      it('passes', function() {});\n"
                + "    });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"before outer",
            "beforeEach outer",
            "t1",
            "pass outer t1",
            "afterEach outer",
            "before inner",
            "beforeEach outer",
            "beforeEach inner",
            "t2",
            "pass outer inner t2",
            "afterEach inner",
            "afterEach outer",
            "after inner",
            "after outer",
            "end 2 tests, 2 passes, 0 failures, 0 pending"})
    public void hooksOrder() throws Exception {
        runSpecs("'bdd'",
                "  describe('outer', function() {\n"
                + "    before(function() { log('before outer'); });\n"
                + "    after(function() { log('after outer'); });\n"
                + "    beforeEach(function() { log('beforeEach outer'); });\n"
                + "    afterEach(function() { log('afterEach outer'); });\n"
                + "    it('t1', function() { log('t1'); });\n"
                + "    describe('inner', function() {\n"
                + "      before(function() { log('before inner'); });\n"
                + "      after(function() { log('after inner'); });\n"
                + "      beforeEach(function() { log('beforeEach inner'); });\n"
                + "      afterEach(function() { log('afterEach inner'); });\n"
                + "      it('t2', function() { log('t2'); });\n"
                + "    });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite sees the context",
            "end 1 tests, 1 passes, 0 failures, 0 pending"})
    public void sharedContext() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    beforeEach(function() { this.value = 42; });\n"
                + "    it('sees the context', function() {\n"
                + "      if (this.value !== 42) { throw new Error('value ' + this.value); }\n"
                + "    });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"fail suite \"before each\" hook for \"t1\": hook",
            "pass other t3",
            "end 1 tests, 1 passes, 1 failures, 0 pending"})
    public void beforeEachHookFails() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    beforeEach(function() { throw new Error('hook'); });\n"
                + "    it('t1', function() {});\n"
                + "    it('t2', function() {});\n"
                + "  });\n"
                + "  describe('other', function() {\n"
                + "    it('t3', function() {});\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite done",
            "fail suite done with error: async boom",
            "end 2 tests, 1 passes, 1 failures, 0 pending"})
    public void asyncDone() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('done', function(done) { setTimeout(function() { done(); }, 10); });\n"
                + "    it('done with error', function(done) {\n"
                + "      setTimeout(function() { done(new Error('async boom')); }, 10);\n"
                + "    });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite twice",
            "fail suite twice: ERR_MOCHA_MULTIPLE_DONE",
            "end 1 tests, 1 passes, 1 failures, 0 pending"})
    public void asyncDoneCalledTwice() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('twice', function(done) { done(); done(); });\n"
                + "  });\n");
    }

    /**
     * Mocha reports uncaught errors using window.onerror; the message
     * is the first parameter of the handler.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts(DEFAULT = {"fail suite throws later: Uncaught Error: uncaught boom (http://localhost:22222/:47)",
                       "pass suite next",
                       "end 2 tests, 1 passes, 1 failures, 0 pending"},
            FF = {"fail suite throws later: Error: uncaught boom (http://localhost:22222/:47)",
                  "pass suite next",
                  "end 2 tests, 1 passes, 1 failures, 0 pending"},
            FF_ESR = {"fail suite throws later: Error: uncaught boom (http://localhost:22222/:47)",
                      "pass suite next",
                      "end 2 tests, 1 passes, 1 failures, 0 pending"})
    @HtmlUnitNYI(
            CHROME = {"fail suite throws later: uncaught exception: Error: uncaught boom "
                            + "(script in http://localhost:22222/ from (43, 9) to (52, 10)#47) "
                            + "(http://localhost:22222/:47)",
                      "pass suite next",
                      "end 2 tests, 1 passes, 1 failures, 0 pending"},
            EDGE = {"fail suite throws later: uncaught exception: Error: uncaught boom "
                            + "(script in http://localhost:22222/ from (43, 9) to (52, 10)#47) "
                            + "(http://localhost:22222/:47)",
                    "pass suite next",
                    "end 2 tests, 1 passes, 1 failures, 0 pending"},
            FF = {"fail suite throws later: uncaught exception: Error: uncaught boom "
                            + "(script in http://localhost:22222/ from (43, 9) to (52, 10)#47) "
                            + "(http://localhost:22222/:47)",
                  "pass suite next",
                  "end 2 tests, 1 passes, 1 failures, 0 pending"},
            FF_ESR = {"fail suite throws later: uncaught exception: Error: uncaught boom "
                            + "(script in http://localhost:22222/ from (43, 9) to (52, 10)#47) "
                            + "(http://localhost:22222/:47)",
                      "pass suite next",
                      "end 2 tests, 1 passes, 1 failures, 0 pending"})
    public void asyncUncaughtError() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('throws later', function(done) {\n"
                + "      setTimeout(function() { throw new Error('uncaught boom'); }, 10);\n"
                + "    });\n"
                + "    it('next', function() {});\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite resolves",
            "fail suite rejects: rejected",
            "fail suite rejects without reason: Promise rejected with no or falsy reason",
            "end 3 tests, 1 passes, 2 failures, 0 pending"})
    public void promise() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('resolves', function() {\n"
                + "      return new Promise(function(resolve) { setTimeout(resolve, 10); });\n"
                + "    });\n"
                + "    it('rejects', function() {\n"
                + "      return Promise.reject(new Error('rejected'));\n"
                + "    });\n"
                + "    it('rejects without reason', function() {\n"
                + "      return Promise.reject();\n"
                + "    });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"fail suite never done: ERR_MOCHA_TIMEOUT",
            "pass suite slow but ok",
            "end 2 tests, 1 passes, 1 failures, 0 pending"})
    public void timeout() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('never done', function(done) { this.timeout(100); });\n"
                + "    it('slow but ok', function(done) {\n"
                + "      this.timeout(1000);\n"
                + "      setTimeout(done, 200);\n"
                + "    });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pending suite no function",
            "pending suite skipped",
            "pending suite xit",
            "pass suite runs",
            "pending skipped suite t1",
            "end 5 tests, 1 passes, 0 failures, 4 pending"})
    public void pending() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('no function');\n"
                + "    it.skip('skipped', function() { throw new Error('should not run'); });\n"
                + "    xit('xit', function() { throw new Error('should not run'); });\n"
                + "    it('runs', function() {});\n"
                + "  });\n"
                + "  describe.skip('skipped suite', function() {\n"
                + "    it('t1', function() { throw new Error('should not run'); });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pending suite skips itself",
            "pass suite runs",
            "pending skipped in before t1",
            "pending skipped in before t2",
            "end 4 tests, 1 passes, 0 failures, 3 pending"})
    public void skipAtRuntime() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('skips itself', function() { this.skip(); throw new Error('not reached'); });\n"
                + "    it('runs', function() {});\n"
                + "  });\n"
                + "  describe('skipped in before', function() {\n"
                + "    before(function() { this.skip(); });\n"
                + "    it('t1', function() {});\n"
                + "    it('t2', function() {});\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite only",
            "pass only suite t2",
            "end 2 tests, 2 passes, 0 failures, 0 pending"})
    public void only() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('t1', function() {});\n"
                + "    it.only('only', function() {});\n"
                + "  });\n"
                + "  describe.only('only suite', function() {\n"
                + "    it('t2', function() {});\n"
                + "  });\n"
                + "  describe('other', function() {\n"
                + "    it('t3', function() {});\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"try 1",
            "try 2",
            "try 3",
            "pass suite flaky",
            "fail suite always fails: again",
            "end 2 tests, 1 passes, 1 failures, 0 pending"})
    public void retries() throws Exception {
        runSpecs("'bdd'",
                "  var count = 0;\n"
                + "  describe('suite', function() {\n"
                + "    it('flaky', function() {\n"
                + "      this.retries(3);\n"
                + "      count++;\n"
                + "      log('try ' + count);\n"
                + "      if (count < 3) { throw new Error('try ' + count); }\n"
                + "    });\n"
                + "    it('always fails', function() {\n"
                + "      this.retries(1);\n"
                + "      throw new Error('again');\n"
                + "    });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite does match",
            "pass suite match again",
            "end 2 tests, 2 passes, 0 failures, 0 pending"})
    public void grep() throws Exception {
        runSpecs("{ ui: 'bdd', grep: 'match' }",
                "  describe('suite', function() {\n"
                + "    it('does match', function() {});\n"
                + "    it('does not', function() {});\n"
                + "    it('match again', function() {});\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite does not",
            "end 1 tests, 1 passes, 0 failures, 0 pending"})
    public void grepInvert() throws Exception {
        runSpecs("{ ui: 'bdd', grep: 'match', invert: true }",
                "  describe('suite', function() {\n"
                + "    it('does match', function() {});\n"
                + "    it('does not', function() {});\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite t1",
            "fail suite t2: stop",
            "end 2 tests, 1 passes, 1 failures, 0 pending"})
    public void bail() throws Exception {
        runSpecs("{ ui: 'bdd', bail: true }",
                "  describe('suite', function() {\n"
                + "    it('t1', function() {});\n"
                + "    it('t2', function() { throw new Error('stop'); });\n"
                + "    it('t3', function() {});\n"
                + "  });\n");
    }

    /**
     * Mocha compares the properties of the global object before and after each test.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite clean",
            "pass suite leaks",
            "fail suite leaks: global leak(s) detected: 'myLeakedGlobal'",
            "pass suite clean again",
            "end 3 tests, 3 passes, 1 failures, 0 pending"})
    public void checkLeaks() throws Exception {
        runSpecs("{ ui: 'bdd', checkLeaks: true }",
                "  describe('suite', function() {\n"
                + "    it('clean', function() {});\n"
                + "    it('leaks', function() { window.myLeakedGlobal = 1; });\n"
                + "    it('clean again', function() {});\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite allowed",
            "end 1 tests, 1 passes, 0 failures, 0 pending"})
    public void checkLeaksAllowed() throws Exception {
        runSpecs("{ ui: 'bdd', checkLeaks: true, globals: ['myAllowedGlobal'] }",
                "  describe('suite', function() {\n"
                + "    it('allowed', function() { window.myAllowedGlobal = 1; });\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"suiteSetup",
            "setup",
            "t1",
            "pass suite t1",
            "teardown",
            "pending suite skipped",
            "suiteTeardown",
            "end 2 tests, 1 passes, 0 failures, 1 pending"})
    public void tdd() throws Exception {
        runSpecs("'tdd'",
                "  suite('suite', function() {\n"
                + "    suiteSetup(function() { log('suiteSetup'); });\n"
                + "    suiteTeardown(function() { log('suiteTeardown'); });\n"
                + "    setup(function() { log('setup'); });\n"
                + "    teardown(function() { log('teardown'); });\n"
                + "    test('t1', function() { log('t1'); });\n"
                + "    test.skip('skipped', function() {});\n"
                + "  });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"before",
            "beforeEach",
            "t1",
            "pass first t1",
            "fail second t2: t2 fails",
            "end 2 tests, 1 passes, 1 failures, 0 pending"})
    public void qunit() throws Exception {
        runSpecs("'qunit'",
                "  suite('first');\n"
                + "  before(function() { log('before'); });\n"
                + "  beforeEach(function() { log('beforeEach'); });\n"
                + "  test('t1', function() { log('t1'); });\n"
                + "  suite('second');\n"
                + "  test('t2', function() { throw new Error('t2 fails'); });\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"define",
            "pass suite t1",
            "end 1 tests, 1 passes, 0 failures, 0 pending"})
    public void delay() throws Exception {
        runSpecs("{ ui: 'bdd', delay: true }",
                "  setTimeout(function() {\n"
                + "    log('define');\n"
                + "    describe('suite', function() {\n"
                + "      it('t1', function() {});\n"
                + "    });\n"
                + "    run();\n"
                + "  }, 10);\n");
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"pass suite t1",
            "fail suite t2: boom",
            "end 2 tests, 1 passes, 1 failures, 0 pending",
            "callback 1"})
    public void runCallback() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('t1', function() {});\n"
                + "    it('t2', function() { throw new Error('boom'); });\n"
                + "  });\n",
                "  logRunner(mocha.run(function(failures) { log('callback ' + failures); }));\n");
    }

    /**
     * Checks the html reporter output.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"1",
            "1",
            "true",
            "javascript:void(0);",
            "javascript:void(0);"})
    public void htmlReporterStats() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite', function() {\n"
                + "    it('t1', function() {});\n"
                + "    it('t2', function() { throw new Error('boom'); });\n"
                + "    it('t3');\n"
                + "  });\n",
                "  var runner = mocha.run();\n"
                + "  runner.on('end', function() {\n"
                + "    var stats = document.getElementById('mocha-stats');\n"
                + "    log(stats.querySelector('.passes em').textContent);\n"
                + "    log(stats.querySelector('.failures em').textContent);\n"
                + "    log(/^\\d+(\\.\\d+)?$/.test(stats.querySelector('.duration em').textContent));\n"
                + "    log(stats.querySelector('.passes a').getAttribute('href'));\n"
                + "    log(stats.querySelector('.failures a').getAttribute('href'));\n"
                + "  });\n");
    }

    /**
     * Checks the html reporter output.
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"suite suite <b> /?grep=suite%20%3Cb%3E",
             "suite nested /?grep=suite%20%3Cb%3E%20nested",
             "test pass t1",
             "test fail t2 ",
             "test pass pending t3",
             "test pass t4",
             "0"})
    public void htmlReporterReport() throws Exception {
        runSpecs("'bdd'",
                "  describe('suite <b>', function() {\n"
                + "    it('t1', function() {});\n"
                + "    it('t2', function() { throw new Error('boom'); });\n"
                + "    it('t3');\n"
                + "    describe('nested', function() {\n"
                + "      it('t4', function() {});\n"
                + "    });\n"
                + "  });\n",
                "  var runner = mocha.run();\n"
                + "  runner.on('end', function() {\n"
                + "    var report = document.getElementById('mocha-report');\n"
                + "    var suites = report.querySelectorAll('li.suite');\n"
                + "    for (var i = 0; i < suites.length; i++) {\n"
                + "      log('suite ' + suites[i].querySelector('h1').textContent\n"
                + "          + ' ' + suites[i].querySelector('h1 a').getAttribute('href'));\n"
                + "    }\n"
                + "    var tests = report.querySelectorAll('li.test');\n"
                + "    for (var i = 0; i < tests.length; i++) {\n"
                + "      log(tests[i].className.replace(/ (fast|medium|slow)/, '')"
                        + " + ' ' + tests[i].querySelector('h2').firstChild.nodeValue);\n"
                + "    }\n"
                + "    log(report.querySelector('li.test.fail pre.error').textContent.indexOf('Error: boom'));\n"
                + "  });\n");
    }
}
