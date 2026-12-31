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
`neko-htmlunit` (HTML parser), `htmlunit-cssparser`, `htmlunit-xpath`, and `htmlunit-csp`.
A bug may live in one of these. Fix it there, not with a workaround here.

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
- The expectations are defined with annotations, see "Annotations for the expectations" below.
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

### Annotations for the expectations

The annotations are in `org.htmlunit.junit.annotation`:

| Annotation | Content | Used for |
|------------|---------|----------|
| `@Alerts` | What a user sees in the real browser | all browsers and HtmlUnit |
| `@HtmlUnitNYI` | The current (wrong) result of HtmlUnit; "not yet implemented" | HtmlUnit only, replaces `@Alerts` |
| `@BuggyWebDriver` | The (wrong) result if the real browser is driven by WebDriver | real browsers only, replaces `@Alerts` |

- `@Alerts`: a single list, `@Alerts("x")` or `@Alerts({"x", "y"})`, if all browsers agree.
  Otherwise use `CHROME`, `EDGE`, `FF`, `FF_ESR` for the browser-specific values and
  `DEFAULT` for the others. Don't write `@Alerts(DEFAULT = "x")` without a browser-specific
  value.
- `@HtmlUnitNYI`: use it when HtmlUnit doesn't behave like the browsers yet. Keep the real
  browser values in `@Alerts`; never change `@Alerts` to match HtmlUnit. There is no
  `DEFAULT`, list every browser that differs. Remove the annotation when HtmlUnit is fixed.
- `@BuggyWebDriver`: use it when the page gives the values of `@Alerts` if a person uses the
  browser by hand, but a different result if WebDriver controls it (e.g. for clicks, keys,
  focus or window sizes). This is a problem of the driver, HtmlUnit must not simulate it.
  A single list and `DEFAULT` are possible like for `@Alerts`. Explain the reason in the
  Javadoc of the test, with a link to the driver or browser bug if there is one.
- Browsers not listed in `@HtmlUnitNYI` or `@BuggyWebDriver` use the values of `@Alerts`.
  A value identical to the one from `@Alerts` is an error, the test fails with
  "BuggyWebDriver duplicates expectations" (the same message for both annotations).
- If a real browser reports something unexpected, first find out whether the browser or the
  driver is the reason (open the page by hand), then choose the annotation.

```java
// Firefox differs only because the click is done by the driver
@Test
@Alerts({"listener 1", "microtask 1", "listener 2", "microtask 2"})
@BuggyWebDriver(
        FF = {"listener 1", "listener 2", "microtask 1", "microtask 2"},
        FF_ESR = {"listener 1", "listener 2", "microtask 1", "microtask 2"})

// Chrome and Edge differ from Firefox, HtmlUnit is wrong for Firefox
@Test
@Alerts(DEFAULT = "true",
        FF = "false",
        FF_ESR = "false")
@HtmlUnitNYI(FF = "true",
        FF_ESR = "true")
```

## JavaScript host objects

- A host class extends `HtmlUnitScriptable` (usually through `EventTarget`, `Node`,
  `HTMLElement`, ...) and is annotated with `@JsxClass`. New host classes must be added
  to `JavaScriptConfiguration`.
- Members are exposed with `@JsxConstructor`, `@JsxFunction`, `@JsxGetter`, `@JsxSetter`,
  `@JsxConstant`, `@JsxSymbol`. Restrict a member to some browsers with
  `@JsxGetter({CHROME, EDGE})` and so on.
- Every host class needs a `@JsxConstructor`. If the class has no public constructor in the
  browsers, the method does `throw JavaScriptEngine.typeErrorIllegalConstructor()`. Use
  `@JsxConstructor(requiredArguments = 1)` for the number of required arguments; this is
  also the `length` of the constructor, and calls with fewer arguments throw a TypeError.
- When the Java method name clashes with an existing Java method or starts with `is`,
  use the `_js` suffix and give the JavaScript name explicitly:
  `@JsxGetter(propertyName = "isPrimary") public boolean isPrimary_js()`.
- Browser differences that are not a whole member go into `BrowserVersionFeatures`
  (`@BrowserFeature({CHROME, EDGE})`), checked with `browserVersion.hasFeature(...)`.
  Keep the constants in lexicographic order and document each one.
- A host object created in Java needs a parent scope and a prototype, otherwise
  JavaScript can't use it. Use `initHostObject()`:
  `return initHostObject(new DOMRect(x, y, width, height));` (or `owner.initHostObject(...)`
  outside a host class). `ArchitectureTest.hostObjectsAreInitialized` fails for created
  host objects without this setup.
- Adding or removing a JS member changes the generated expectations in
  `org.htmlunit.general` (e.g. `ElementOwnPropertiesTest`). Update them. The static members
  (`@JsxStaticFunction`, `@JsxStaticGetter`) are only visible in `HostStaticPropertiesTest`.
- A new `@JsxClass` class needs entries in the tests of `org.htmlunit.general`:
  - `HostClassNameTest`, `HostTypeOfTest`, `HostStaticPropertiesTest`, `HostConstructorTest`,
    `DedicatedWorkerGlobalScopeClassNameTest` and `DedicatedWorkerGlobalScopeTypeOfTest`:
    one test per class with the same name in all six files (`Architecture2Test` checks
    this, `HostTestsTest` checks the first four for missing classes). Insert it at the same
    position as in `HostClassNameTest`. In `HostStaticPropertiesTest` a class without static
    members has the expectation `"-"`, a class not available in a browser `"ReferenceError"`.
    `HostConstructorTest` calls the constructor without an argument (usually `"TypeError"`).
  - `ElementPropertiesTest`, `ElementOwnPropertiesTest` and `ElementOwnPropertySymbolsTest`:
    one test per class with the same name in all three files. Use an instance
    (`testString("", "navigator.credentials")`); if there is no instance without async
    code or user interaction, use the prototype
    (`testString("", "PublicKeyCredential.prototype")`).
  - `HostClassScopeTest`, `HostConstantsTest` and the huge tests
    (`huge/CtorPrototypeTest`, `huge/HostParentOf*Test`) run all configured classes with a
    default expectation; add a `_ClassName` method (sorted case insensitive) only where
    the browsers differ from the default. For `HostParentOf*Test` (the file is chosen by
    the first letter of the parent, e.g. `HostParentOfDTest` for D and E) this is always
    the class with itself (`"true/false"`), the direct parent (`"true/true"`) and every
    other ancestor (`"true/false"`); for `CtorPrototypeTest` every class with a parent
    class (`"false"`). `HostParentOf.data()` takes at most 101 parents per file; split
    the file if a letter range gets more classes.
  - Don't run the whole package (`org.htmlunit.general.*Test`) - the huge tests take
    hours; run single classes or methods.

## Threads and the script lock

The user-facing description is `src/site/xdoc/threads-howto.xml`; keep it in sync when
changing any of this.

- Two threads run JavaScript for a `WebClient`: the caller's thread (`getPage()`, `click()`,
  `executeJavaScript()`, ...) and the JS executor (`DefaultJavaScriptExecutor`, one thread
  per `WebClient`), which runs the jobs of all windows one after the other.
- All scripts run while holding the script lock, **one lock per `WebClient`**
  (`WebClient.getScriptLock()`, also returned by `SgmlPage.getScriptLock()` for every page).
  Scripts of one page can run code in other pages (frames, parent, opener); with one lock
  per page two threads could take them in a different order (#915). Don't introduce
  locks per page or per window again.
- Run JavaScript only through the `JavaScriptEngine` (`execute()`, `callFunction()`, ...);
  it takes the lock. Never `synchronized (page)`; always `page.getScriptLock()`.
- Background work that runs script code is a job of the window
  (`webWindow.getJobManager().addJob(job, page)`, jobs created with
  `BackgroundJavaScriptFactory`). Work that has to run right after the current script
  (e.g. `postMessage()`) is a `PostponedAction` (`jsEngine.addPostponedAction()`).
  Don't start threads for script work.
- Code running in another thread (network, WebSocket) must not change state that scripts
  can observe without holding the script lock. Do the slow part (the request) without the
  lock and only the state changes and events with it; see `XMLHttpRequest.doSend()`.
- Never wait while holding the lock: not for jobs (`waitForJobs...()`), not for the
  network, not for another thread. The JS executor needs the lock to finish its job, so
  such a wait runs into its timeout or deadlocks. `WebWindowImpl.waitForRunningJob()`
  checks `Thread.holdsLock(page.getScriptLock())` for this reason.
- The lock is a Java monitor and therefore reentrant; a script calling Java calling a
  script in the same thread is fine.
- Handlers (`AlertHandler`, `ConfirmHandler`, `WebConsole`, ...) are called in the thread
  of the script, often the JS executor while it holds the lock.
- Testing concurrency: the test module can't use `java.lang.management` (module system).
  Run the concurrent part in a daemon thread, `join()` it with a timeout and fail with the
  stack traces of the blocked threads (`Thread.getAllStackTraces()`); see
  `JavaScriptEngineTest.noDeadlockScriptsInFrameAndParent`. Check that the test fails
  without the fix.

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

## Documentation diagrams

The site pages (`src/site/xdoc`) use hand-written SVG diagrams. All diagrams share one
look; follow these rules for new or changed diagrams.

Files and embedding:

- Store the file as `src/site/resources/images/<topic>/<name>.svg` (e.g. `images/frames/`).
- Embed it in its own paragraph with an `alt` text that describes the content (not just
  the title) and a flexible width:
  `<p><img src="images/<topic>/<name>.svg" alt="..." style="max-width: 100%;"/></p>`
- Plain SVG only: no scripts, no external fonts or images, no CSS classes.

Canvas and text:

- `width="820"` with a matching `viewBox`; the first element is a white background
  `<rect width="820" height="..." fill="#ffffff"/>`. Keep a margin of about 20px.
- Font `font-family="Helvetica, Arial, sans-serif"` on the root element; text 11–14px.
- Code (class names in code context, method calls, urls, policies) uses
  `font-family="Courier New, monospace"`, 11–12px.
- Normal text `#333`, secondary text `#555`, small hints `#666`/`#777`.

Roles and colors (use the role, not a new color):

| Role | Fill | Stroke | Text | Shape |
|------|------|--------|------|-------|
| Window (`WebWindow`, `TopLevelWindow`, `FrameWindow`) | `#eef5fc` | `#2f6fb0`, width 2 | label `#1f4f80` bold 13–14px | rx 8–10 |
| Page (`HtmlPage`, other pages) | `#ffffff` | `#9a9a9a` | title `#333` bold 13px, url `#555` monospace | rx 6 |
| Element / element class | `#fff4e6` | `#d9822b` (width 2 for base classes) | `#8a4b0f` | rx 4 |
| Component / class / actor (`WebClient`, `Cache`, server, ...) | `#f1f3f5` | `#6c757d` | `#333`, name bold | rx 5–10 |
| Replaceable by your own implementation | like component | dashed `6,4` | | |
| Your code / code snippet / policy value | `#f7f7f7` | `#cfcfcf` | `#222` monospace | rx 4–8 |
| Note | `#fffbe6` | `#c9b458` | `#333` 11px | rx 4 |
| Old, stale or missing item | `#f4f4f4` | `#b0b0b0`, dashed `6,4` | `#888` | |
| Section band (e.g. "Login") | `#f4f4f4` | none | `#333` bold 13px | rx 4 |

Status colors: ok / works `✓` `#2e7d32`, error / does not work `✗` `#c62828`, warning
text `#a33`. Highlighted time spans (timelines): fill `#cfe0f2`, stroke `#2f6fb0`.

Arrows and markers:

- Lines `#444`, `stroke-width="1.5"` (tree lines 1.2), with one shared marker:
  `<marker id="arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7"
  orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#444"/></marker>`.
- Solid arrows for calls and the main flow; dashed arrows (`5,4`) for results, upward
  relations (e.g. `getParentWindow()`) and secondary paths. Label arrows with the method
  name in monospace 10–11px.
- Numbered steps: `<circle r="10" fill="#2f6fb0"/>` with a white bold 11px number.
- Sequence diagrams: lane headers at the top, dashed grey lifelines (`#bbb`, `3,3`).

Legend: add a legend row at the bottom (18×14 swatches with a 12px label) for every role
used in the diagram, unless the diagram is self-explaining (e.g. a timeline).

Content:

- Show facts that are true for the code: check class names, method names, return values
  and the order of steps against the source or a test; use measured values for timings.
- Use the same names as the text of the page and short, realistic sample urls
  (`https://www.example.com/...`).
- Keep the diagram focused on what the section explains; leave out details that need a
  long explanation.

Checks before committing:

- Render the file (`rsvg-convert -o /tmp/x.png x.svg`) and look at the result: no text
  outside its box, no overlapping lines or labels, nothing cut off at the edges.
- Parse the SVG and the changed page as XML (e.g. with Python `xml.dom.minidom`).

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
