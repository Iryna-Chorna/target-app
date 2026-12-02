#!/usr/bin/env bash

HOOK_INPUT=$(cat)
if ! printf '%s' "$HOOK_INPUT" | grep -qE 'git( +-[cC] +[^ ]+)* +commit'; then
  exit 0
fi

cd "${CLAUDE_PROJECT_DIR:-$(dirname "$0")/../..}" || exit 2

APP_URL="http://localhost:8080/api/tasks"
LOG_DIR="target/pre-commit"
mkdir -p "$LOG_DIR"

app_is_up() {
  [ "$(curl -s -o /dev/null -w '%{http_code}' "$APP_URL")" = "200" ]
}

port_listener_pid() {
  netstat -ano | grep ':8080 ' | grep LISTENING | awk '{print $NF}' | head -n 1
}

stop_started_app() {
  if [ -n "$STARTED_APP_PID" ]; then
    taskkill //F //T //PID "$STARTED_APP_PID" > /dev/null 2>&1
  fi
  if [ -n "$MVN_PID" ]; then
    kill "$MVN_PID" > /dev/null 2>&1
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

if ! app_is_up; then
  BUSY_PID=$(port_listener_pid)
  if [ -n "$BUSY_PID" ]; then
    echo "Commit blocked: E2E tests could not be run because port 8080 is in use by process $BUSY_PID, which does not answer $APP_URL with 200. Ask the user before committing." >&2
    exit 2
  fi
  mvn spring-boot:run > "$LOG_DIR/app.log" 2>&1 &
  MVN_PID=$!
  for _ in $(seq 1 180); do
    app_is_up && break
    if ! kill -0 "$MVN_PID" 2> /dev/null; then
      break
    fi
    sleep 1
  done
  if ! app_is_up; then
    echo "Commit blocked: E2E tests could not be run because the app did not start. See $LOG_DIR/app.log. Ask the user before committing." >&2
    kill "$MVN_PID" > /dev/null 2>&1
    exit 2
  fi
  STARTED_APP_PID=$(port_listener_pid)
fi

mvn -q test -Pe2e > "$LOG_DIR/e2e.log" 2>&1
E2E_STATUS=$?

stop_started_app

if [ $E2E_STATUS -ne 0 ]; then
  report_failure "E2E tests (mvn test -Pe2e)" "$LOG_DIR/e2e.log"
  exit 2
fi

echo "All unit, API and E2E tests passed."
exit 0
