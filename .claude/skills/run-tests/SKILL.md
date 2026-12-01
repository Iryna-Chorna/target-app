---
name: run-tests
description: Run all target-app tests (unit, API and E2E), starting the app first if it is not running. Use before every commit, and when asked to run, check or verify the tests.
---

# Run tests (target-app)

Run both steps. Report the result of each.

## 1. Unit and API tests

Run `mvn test`. The default surefire config excludes `**/e2e/**`.

## 2. E2E tests

The E2E tests need the app running at `app.url` from `src/test/resources/local.properties` (default `http://localhost:8080`).

1. Check whether the app is up: `curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/tasks` should return `200`.
2. If it is not running, start it in the background with `mvn spring-boot:run`. Then poll the check until it returns `200`. Do not use a fixed sleep.
3. Run `mvn test -Pe2e`. This profile runs only the E2E tests, in parallel with 4 threads.
4. If you started the app, stop it after the tests finish. If it was already running, leave it running.

## Report Portal

- Results are sent to Report Portal (`https://reportportal.epam.com`, project `iryna_chorna_personal`) only when the `RP_API_KEY` env variable is set. It activates the `reportportal` Maven profile, which sets `rp.enable=true`.
- Launches: `target-app-unit-api` (`mvn test`) and `target-app-e2e` (`mvn test -Pe2e`). E2E launches include Selenide steps and a screenshot on failure.
- Without the key, the tests run locally only. Never write the key to a file or commit it.

## Results

- If a test fails, show the failing test names and the error. Fix the failure or report it. Do not commit with failing tests.
- If the environment blocks local sockets or the browser, say clearly which tests could not be run. Do not report them as passed.
