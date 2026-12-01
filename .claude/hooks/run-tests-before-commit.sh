#!/usr/bin/env bash

cd "${CLAUDE_PROJECT_DIR:-$(dirname "$0")/../..}" || exit 2

APP_URL="http://localhost:8080/api/tasks"
LOG_DIR="target/pre-commit"
mkdir -p "$LOG_DIR"

app_is_up() {
  [ "$(curl -s -o /dev/null -w '%{http_code}' "$APP_URL")" = "200" ]
}

stop_started_app() {
  local pid
  pid=$(netstat -ano | grep ':8080 ' | grep LISTENING | awk '{print $NF}' | head -n 1)
  if [ -n "$pid" ]; then
    taskkill //F //T //PID "$pid" > /dev/null 2>&1
  fi
  if [ -n "$APP_PID" ]; then
    kill "$APP_PID" > /dev/null 2>&1
  fi
}

report_failure() {
  local name="$1" log="$2"
  {
    echo "Commit blocked: $name failed. Fix the failures or ask the user before committing."
    grep -E 'Tests run:|FAIL|ERROR' "$log" | tail -n 40
    echo "Full log: $log"
  } >&2
}

if ! mvn -q test > "$LOG_DIR/unit-api.log" 2>&1; then
  report_failure "Unit and API tests (mvn test)" "$LOG_DIR/unit-api.log"
  exit 2
fi

STARTED_APP=false
if ! app_is_up; then
  mvn spring-boot:run > "$LOG_DIR/app.log" 2>&1 &
  APP_PID=$!
  STARTED_APP=true
  for _ in $(seq 1 180); do
    app_is_up && break
    if ! kill -0 "$APP_PID" 2> /dev/null; then
      break
    fi
    sleep 1
  done
  if ! app_is_up; then
    echo "Commit blocked: E2E tests could not be run because the app did not start. See $LOG_DIR/app.log. Ask the user before committing." >&2
    stop_started_app
    exit 2
  fi
fi

mvn -q test -Pe2e > "$LOG_DIR/e2e.log" 2>&1
E2E_STATUS=$?

if [ "$STARTED_APP" = true ]; then
  stop_started_app
fi

if [ $E2E_STATUS -ne 0 ]; then
  report_failure "E2E tests (mvn test -Pe2e)" "$LOG_DIR/e2e.log"
  exit 2
fi

echo "All unit, API and E2E tests passed."
exit 0
