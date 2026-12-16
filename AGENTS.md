# AGENTS.md

Guidance for AI coding agents (and humans) working on HtmlUnit.

HtmlUnit is a GUI-less browser for Java programs. It models HTML documents and runs their
JavaScript, emulating real browsers (Chrome, Edge, Firefox, Firefox ESR). The guiding
principle for every change: **HtmlUnit has to behave like the real browsers do**. The
specs (WHATWG, W3C, ECMAScript, Fetch, ...) help, but when a spec and the browsers
disagree, the browsers win.

## Project layout

| Path | Content |
|------|---------|
| `src/main/java/org/htmlunit` | `WebClient`, `WebClientOptions`, `BrowserVersion`, `BrowserVersionFeatures`, connections, cookies, pages |
| `src/main/java/org/htmlunit/html` | The DOM side: `HtmlPage`, `HtmlElement` and one class per element (`HtmlInput`, `HtmlForm`, ...) |
| `src/main/java/org/htmlunit/javascript` | The JavaScript engine glue (`JavaScriptEngine`, `HtmlUnitScriptable`) |
| `src/main/java/org/htmlunit/javascript/host` | The JavaScript host objects (`Window`, `Node`, `HTMLElement`, `XMLHttpRequest`, events, ...) |
| `src/main/java/org/htmlunit/javascript/configuration` | `@Jsx*` annotations and `JavaScriptConfiguration` (the list of all host classes) |
| `src/main/java/org/htmlunit/css`, `.../xpath`, `.../util` | CSS support, XPath support, helpers (`UrlUtils`, `StringUtils`, ...) |
| `src/test/java/org/htmlunit` | Tests; the package structure mirrors `src/main` |
| `src/test/java/org/htmlunit/general` | Generated, browser-wide tests (own properties, typeof, constants, ...) |
| `src/test/java/org/htmlunit/libraries` | Test suites of JS libraries (jQuery, htmx, Prototype, YUI, ...) |
| `src/test/resources/libraries` | The library files used by these suites |
| `src/changes/changes.xml` | The change log |
| `src/site/xdoc` | The web site and documentation (`codingConventions.xml`, `migration.xml`, ...) |

HtmlUnit depends on sibling projects of the HtmlUnit organisation:
`htmlunit-core-js` (the JavaScript engine, a repackaged fork of Rhino),
`neko-htmlunit` (HTML parser), `htmlunit-cssparser`, `htmlunit-xpath`, `htmlunit-csp`
and `htmlunit-websocket-client`. A bug may live in one of these. Fix it there, not with
a workaround here.

## Build and test

Requirements: Java 17 (the code base is compiled with `release` 17; don't use newer
language features), Maven 3.

```bash
mvn compile test-compile                     # build
mvn test -Dtest=HTMLFormElementTest          # one test class
mvn test -Dtest='HTMLFormElementTest#reportValidity*'   # some test methods
mvn test -DwithoutLibsHuge                   # all tests except library, huge and encoding suites
mvn checkstyle:check                         # checkstyle (checkstyle.xml)
mvn pmd:check                                # PMD (pmd-ruleset.xml)
mvn test -Dtest=org.htmlunit.CodeStyleTest   # additional style checks (see below)
mvn test -Dtest=org.htmlunit.archunit.ArchitectureTest
```

The full test suite is very large (tens of thousands of tests, run once per browser
version) and takes hours. Run the classes related to your change plus the style
checks, not everything.

Some tests depend on the environment and can fail locally without a bug in HtmlUnit:
tests that need DNS or special host names in the hosts file (cookie, CSP and
`isSecureContext` tests), tests that depend on the time zone or the time of day, and
tests with tight timing windows. Check whether a failure also happens without your
change before you chase it.

## Writing tests

Every change needs tests. Most tests are **WebDriver tests**: they extend
`WebDriverTestCase` and run the same HTML page in HtmlUnit and, if configured, in real
browsers. The expectations therefore describe what real browsers do.

```java
@Test
@Alerts({"hello", "origin: []", "source: null"})
public void messageEventOrigin() throws Exception {
    final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  var channel = new MessageChannel();\n"
            + "  channel.port2.onmessage = function(e) {\n"
            + "    log(e.data);\n"
            + "  };\n"
            + "  channel.port1.postMessage('hello');\n"
            + "</script></head><body></body></html>";

    loadPage2(html);
    verifyTitle2(DEFAULT_WAIT_TIME, getWebDriver(), getExpectedAlerts());
}
```

- Output is collected with the `log()` function from `LOG_TITLE_FUNCTION` (or
  `LOG_TEXTAREA_FUNCTION` for long output) and verified with `loadPageVerifyTitle2`,
  `verifyTitle2`, `loadPageVerifyTextArea2` and friends. Don't use `alert()` in new tests.
- `@Alerts` holds the expected values. Use `DEFAULT` when all browsers agree, and
  `CHROME`, `EDGE`, `FF`, `FF_ESR` for browser-specific values. A single value is written
  `@Alerts("x")`, not `@Alerts(DEFAULT = "x")`.
- When HtmlUnit doesn't behave like the browsers yet, keep the real browser values in
  `@Alerts` and add the current HtmlUnit result with `@HtmlUnitNYI(CHROME = ..., FF = ...)`.
  Never change `@Alerts` to match HtmlUnit.
- Real browser runs need a `test.properties` file in the project root (see the Javadoc of
  `WebDriverTestCase`). Agents usually don't have real browsers: when you can't verify
  the expectations, say so clearly so a maintainer can check them with real browsers.
- One test per case: prefer several small, focused test methods over one big test that
  checks many things.
- Tests must be deterministic. Don't depend on the time of day, the time zone, the order
  of a hash map or a short sleep. For asynchronous code, wait for the result
  (`verifyTitle2(DEFAULT_WAIT_TIME, ...)`) instead of checking too early.
- Servlets for server behaviour (redirects, slow responses, headers) are registered with
  `startWebServer(...)`; for simple cases use `getMockWebConnection()`.
- Tests that only test the Java API (no page behaviour) can extend `SimpleWebTestCase` or
  be plain JUnit tests.

## JavaScript host objects

- A host class extends `HtmlUnitScriptable` (usually through `EventTarget`, `Node`,
  `HTMLElement`, ...) and is annotated with `@JsxClass`. New host classes must be added
  to `JavaScriptConfiguration`.
- Members are exposed with `@JsxConstructor`, `@JsxFunction`, `@JsxGetter`, `@JsxSetter`,
  `@JsxConstant`, `@JsxSymbol`. Restrict a member to some browsers with
  `@JsxGetter({CHROME, EDGE})` and so on.
- When the Java method name clashes with an existing Java method or starts with `is`,
  use the `_js` suffix and give the JavaScript name explicitly:
  `@JsxGetter(propertyName = "isPrimary") public boolean isPrimary_js()`.
- Browser differences that are not a whole member go into `BrowserVersionFeatures`
  (`@BrowserFeature({CHROME, EDGE})`), checked with `browserVersion.hasFeature(...)`.
  Keep the constants in lexicographic order and document each one.
- Adding or removing a JS member changes the generated expectations in
  `org.htmlunit.general` (e.g. `ElementOwnPropertiesTest`). Update them.

## Code style

Checkstyle, PMD, `CodeStyleTest` and `ArchitectureTest` enforce most of these; the CI
fails on violations. See also `src/site/xdoc/codingConventions.xml`.

- Every file starts with the Apache license header with the current year
  (`Copyright (c) 2002-2026 Gargoyle Software Inc.`).
- Four spaces, no tabs, lines of at most 120 characters, no wildcard imports.
- `final` for parameters, local variables, fields and classes wherever possible.
- Member fields end with an underscore (`isPrimary_`); static constants are upper case.
- No abbreviations in names (only `e` in catch blocks and `i` for loop indexes).
- Complete Javadoc for all classes and non-private members. The first sentence starts with
  an upper case letter. Class Javadoc has `@author` tags, and they come last.
- No empty line right after an opening `{`, no two empty lines in a row.
- Use the HtmlUnit helpers in `org.htmlunit.util.StringUtils` (`isEmptyString`,
  `isEmptyOrNull`, ...) instead of `org.apache.commons.lang3.StringUtils.isEmpty`, and
  follow the other rules in `ArchitectureTest` (e.g. no `ThreadLocal.withInitial`).
- Don't use `Optional`.
- Suppress a PMD warning only when it is really wrong, on the narrowest element, with a
  reason: `@SuppressWarnings("PMD.RuleName") // reason`.
- Keep public API compatible. Deprecate before removing (see the coding conventions).

## Change log

Every user-visible change (fix, new feature, API change, dependency update) gets an entry
in `src/changes/changes.xml`, at the top of the open release section (the one whose date
is still `xxxx xx, ...`):

```xml
<action type="fix" dev="rbri">
    XMLHttpRequest: the timeout now also applies to slow responses.
</action>
```

`type` is `add`, `update`, `fix` or `remove`. Contributions are credited with
`due-to="Name"`. Pure refactorings and test-only changes don't need an entry.

## Commits and pull requests

- Keep commits focused: one topic per commit. Separate refactorings from behaviour changes.
- The commit message starts with a short summary line, followed by a description of what
  changed and why.
- Before you submit, run the tests of the changed areas, checkstyle, PMD and
  `CodeStyleTest`. Remove scratch files and temporary tests first, since the style checks
  scan the whole source tree.
- Don't commit local changes to `pom.xml` (e.g. switched snapshot versions) or
  `test.properties`.
- Pull requests go to https://github.com/HtmlUnit/htmlunit.
