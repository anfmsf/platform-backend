#!/usr/bin/env bash
#
# Start Docker infra + run all app services locally.
# Also supports stop/status for local services.
#
# Usage:
#   scripts/run-local-stack.sh up
#   scripts/run-local-stack.sh status
#   scripts/run-local-stack.sh stop
#

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$ROOT_DIR"

PIDS_DIR=".run/pids"
LOGS_DIR=".run/logs"

SERVICES=(
  "api-gateway"
  "auth-service"
  "user-service"
  "provider-service"
  "catalog-service"
  "booking-service"
  "payment-service"
  "review-service"
  "notification-service"
)

JWT_SECRET_DEFAULT="your-256-bit-secret-key-for-production-change-this"
EUREKA_URI_DEFAULT="http://localhost:8761/eureka/"

mkdir -p "$PIDS_DIR" "$LOGS_DIR"

start_infra() {
  echo "==> Starting infrastructure in Docker"
  "$SCRIPT_DIR/start-infra.sh"
}

is_running_pid() {
  local pid="$1"
  kill -0 "$pid" 2>/dev/null
}

start_service() {
  local svc="$1"
  local pid_file="$PIDS_DIR/$svc.pid"
  local log_file="$LOGS_DIR/$svc.log"

  if [[ -f "$pid_file" ]]; then
    local old_pid
    old_pid="$(cat "$pid_file" 2>/dev/null || true)"
    if [[ -n "$old_pid" ]] && is_running_pid "$old_pid"; then
      echo "  - $svc already running (pid=$old_pid)"
      return
    fi
    rm -f "$pid_file"
  fi

  echo "  - starting $svc (log: $log_file)"
  nohup env \
    EUREKA_URI="${EUREKA_URI:-$EUREKA_URI_DEFAULT}" \
    JWT_SECRET="${JWT_SECRET:-$JWT_SECRET_DEFAULT}" \
    mvn -pl "$svc" spring-boot:run \
    >"$log_file" 2>&1 &
  echo $! >"$pid_file"
}

stop_service() {
  local svc="$1"
  local pid_file="$PIDS_DIR/$svc.pid"

  if [[ ! -f "$pid_file" ]]; then
    echo "  - $svc not running (no pid file)"
    return
  fi

  local pid
  pid="$(cat "$pid_file" 2>/dev/null || true)"
  if [[ -z "$pid" ]]; then
    rm -f "$pid_file"
    echo "  - $svc pid file empty; removed"
    return
  fi

  if is_running_pid "$pid"; then
    echo "  - stopping $svc (pid=$pid)"
    kill "$pid" 2>/dev/null || true
    sleep 1
    if is_running_pid "$pid"; then
      echo "    force killing $svc (pid=$pid)"
      kill -9 "$pid" 2>/dev/null || true
    fi
  else
    echo "  - $svc not running (stale pid=$pid)"
  fi

  rm -f "$pid_file"
}

status_service() {
  local svc="$1"
  local pid_file="$PIDS_DIR/$svc.pid"
  local log_file="$LOGS_DIR/$svc.log"

  if [[ -f "$pid_file" ]]; then
    local pid
    pid="$(cat "$pid_file" 2>/dev/null || true)"
    if [[ -n "$pid" ]] && is_running_pid "$pid"; then
      echo "  - $svc: RUNNING (pid=$pid, log=$log_file)"
      return
    fi
    echo "  - $svc: NOT RUNNING (stale pid file)"
    return
  fi

  echo "  - $svc: NOT RUNNING"
}

cmd="${1:-up}"

case "$cmd" in
  up)
    start_infra
    echo "==> Starting app services locally"
    for svc in "${SERVICES[@]}"; do
      start_service "$svc"
    done
    echo
    echo "Done. Check status with:"
    echo "  scripts/run-local-stack.sh status"
    echo "Logs directory:"
    echo "  $ROOT_DIR/$LOGS_DIR"
    ;;
  stop)
    echo "==> Stopping local app services"
    for svc in "${SERVICES[@]}"; do
      stop_service "$svc"
    done
    echo "Done."
    ;;
  status)
    echo "==> Local app services status"
    for svc in "${SERVICES[@]}"; do
      status_service "$svc"
    done
    ;;
  *)
    echo "Unknown command: $cmd"
    echo "Usage: scripts/run-local-stack.sh [up|stop|status]"
    exit 1
    ;;
esac
