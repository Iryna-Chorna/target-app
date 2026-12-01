---
name: e2e-test-creation
description: Create or extend Selenide E2E tests for target-app (Task Manager) following the project's Page Object, naming and style conventions, and keep the FEATURES.md test check-list in sync. Use when asked to add, change or review an E2E test, page object method or test-data helper.
---

# E2E test creation (target-app)

## Stack and layout

- Selenide (latest stable), JUnit 5, RestAssured (latest stable) for test data. Maven, Java 21, Spring Boot 3.3.x.
- Report Portal: `agent-java-junit5` is registered for all tests through JUnit extension autodetection (`junit-platform.properties` + `META-INF/services`). Settings are in `src/test/resources/reportportal.properties`. `BaseE2ETest` adds `ReportPortalSelenideEventListener` in `@BeforeEach`, because `SelenideLogger` listeners are per thread. See the `run-tests` skill for how to enable reporting.
- Everything lives in `src/test/java/com/example/app/e2e`:
  - `e2e/config/TestConfig` reads `src/test/resources/local.properties` (`app.url`, `browser`, `browser.headless`). Never hard-code the URL.
  - `e2e/base/BaseE2ETest` sets `Configuration.baseUrl/browser/headless` in `@BeforeAll`, provides `uniqueTitle(base)` (records the title for the test), and in `@AfterEach` calls `TaskApi.deleteTasksByTitles(ownTitles)` and `Selenide.closeWebDriver()`.
  - `e2e/client/TaskApi` prepares and cleans data through REST (`createTask`, `markTaskDone`, `deleteTasksByTitles`, `deleteAllTasks` for `@Isolated` classes only). Methods are static and stateless.
  - `e2e/pages/TaskListPage` is the Page Object. Add new pages in `e2e/pages/`.
  - One test class per feature, in `e2e/tests/`: `<Feature>E2ETest extends BaseE2ETest` (`TaskListE2ETest`, `CreateTaskE2ETest`, ...).
- E2E tests are excluded from the default `mvn test` (surefire excludes `**/e2e/**`) and run with the `e2e` profile: `mvn test -Pe2e`, with the app running (`mvn spring-boot:run`).
- Dependency versions: before adding or bumping Selenide or RestAssured, check Maven Central for the latest stable release (ignore RC/beta). RestAssured 6.x needs Groovy 5, so `pom.xml` overrides `rest-assured.version` and `groovy.version`. Keep these aligned.
- E2E tests run in parallel (4 threads, configured in the `e2e` profile of `pom.xml` through JUnit `configurationParameters`). All tests share one app and one in-memory database, so every test must be independent: unique titles from `uniqueTitle(..)`, assertions only on its own titles, and cleanup only of its own tasks. A test that needs the whole server to be empty (such as "No tasks yet.") is annotated `@Isolated` so it runs alone after the parallel tests.

## Workflow

1. Read `FEATURES.md`, section 1.1 "Test check-list". Pick the case; its feature ID (F-01..F-05) goes in the `@DisplayName`.
2. Look for an existing page method, locator or `TaskApi` helper before adding one.
3. Write the test, then compile: `mvn -q test-compile`.
4. Update the **Auto-test** cell of the matching test-case row in the check-list (an HTML table, one `<tr>` per test case; the Feature cell uses `rowspan`), replacing "To be implemented" with `<code>ClassName.methodName</code>`. The **Type** column is E2E or API. Edit only the check-list table, never the Features table above it.
5. Run the tests if the environment allows (`mvn test -Pe2e`). If local sockets are blocked (sandbox), say clearly that the tests compiled but were not run.
6. Commit only when asked. Do not commit on `master`; use a branch. Write a short explanatory message.

## Test conventions

- Name: `@DisplayName("F-0X: <behaviour>")` plus a descriptive method name (`addsUncheckedTask`, `rejectsBlankTitle`).
- Each test creates the data it needs (through `TaskApi`, with titles from `uniqueTitle(..)`) and does not depend on other tests or on the order of execution. Never assert on the whole list unless the test is `@Isolated`.
- Test body reads as one fluent Page Object chain: `new TaskListPage().open()....`.
- A string literal used more than once in a test method goes into a local variable (`String title = "Buy milk";`). With several, use descriptive names (`deletedTitle`, `keptTitle`).
- No nested calls where one call's result is an argument of another: use separate statements (`long taskId = TaskApi.createTask(title); TaskApi.markTaskDone(taskId);`). Fluent DSL matcher arguments (Selenide `exactText(..)`, `cssValue(..)`, `findBy(text(..))`) are allowed.
- Use the Stream API instead of `for` loops where a loop would be needed (`ids.forEach(TaskApi::deleteTask)`); prefer a library condition over a hand-written loop (`CollectionCondition.exactTextsCaseSensitiveInAnyOrder(titles)`; the list order is not guaranteed by the app).
- Extract duplicated lines into private methods (the whole line, including the assertion).
- Do not write comments (Javadoc or inline). The exception is when the user explicitly asks for an explanation on a specific method.

## Page Object conventions

- Public methods return `this` so calls chain. Names: actions are verbs (`addTask`, `markDone`, `deleteTask`), checks start with `should` (`shouldHaveTasks`, `shouldBeDone`, `shouldShowError`).
- Locators use `data-testid` selectors (see FEATURES.md section 4).
- Single-element locators that are used once sit inline in the field initializer: `private final SelenideElement addButton = $("[data-testid='add-task']");`.
- Locators used for collections or inside other elements are `private static final String` constants named `<ELEMENT>_<TYPE>_LOCATOR`: `TASK_ITEM_LOCATOR`, `TASK_TITLE_LOCATOR`, `TASK_DONE_CHECKBOX_LOCATOR`, `TASK_DELETE_BUTTON_LOCATOR`. Use the same suffix for new ones and include the element type when it isn't obvious from the name.
- Check the strikethrough via the computed style: `cssValue("text-decoration-line", "line-through")`.
- Open the page with `Selenide.open("/")` (relative path; the base URL comes from `local.properties`). Do not statically import `open` into a class that has its own `open()` method.
- Simulating a failed request (no fault-injection in the app): override `window.fetch` in the open page so POSTs resolve with HTTP 500 (`simulateCreateFailure()`). Call it after `open()`. No cleanup is needed because the browser is closed after each test.

## TaskApi conventions

- RestAssured with a request spec built per call from `TestConfig.appUrl()`, JSON content type. Assert status codes on every call (201 create, 200 patch/list, 204 delete) so setup failures are loud.
- Method names include the entity: `createTask`, `markTaskDone`, `deleteTasksByTitles`. Cleanup must delete only the rows a test created, never the whole list. The exception is an `@Isolated` class that needs a known list state: it calls `deleteAllTasks()` in its own `@BeforeEach`.

## Pitfalls seen in this project

- Selenide 7: `cssValue(..)` returns `WebElementCondition`, not `Condition`.
- The list item text includes the "Delete" button label. Finding a row by title (`task(title)`, `findBy(text(title))`) works on the whole row because `text(..)` is a substring match. Exact title comparisons (`shouldHaveExactlyTasks`, `exactText(..)`) must go through `TASK_TITLE_LOCATOR`, not the whole row.
- The Bash tool may reject multi-line scripts that create several files; use the Write/Edit tools for file changes.
- Do not rewrite `FEATURES.md` with a script that matches rows by `startswith('| F-01 ')`: it matches the Features table, not the check-list.
