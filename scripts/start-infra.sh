#!/usr/bin/env bash
# Start all platform-backend infrastructure in Docker.
# Run from project root or from scripts/ (will cd to root).
# See docs/INFRA.md for full install and verify steps.

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$ROOT_DIR"

# Infra services: external first, then discovery and config (need build)
INFRA_SERVICES="postgres redis zookeeper kafka service-discovery config-server"

# --- Check Docker ---
if ! command -v docker &>/dev/null; then
  echo "Error: Docker is not installed or not in PATH. See docs/INFRA.md for install steps."
  exit 1
fi

if ! docker info &>/dev/null; then
  echo "Error: Docker daemon is not running. Start it (e.g. sudo systemctl start docker)."
  exit 1
fi

# --- Resolve Compose command ---
COMPOSE_CMD=""
if docker compose version &>/dev/null 2>&1; then
  COMPOSE_CMD="docker compose"
elif command -v docker-compose &>/dev/null; then
  COMPOSE_CMD="docker-compose"
else
  echo "Error: Neither 'docker compose' nor 'docker-compose' found. Install Docker Compose. See docs/INFRA.md."
  exit 1
fi

echo "Using: $COMPOSE_CMD"
echo "Project root: $ROOT_DIR"
echo ""

# --- Build JARs if needed for service-discovery and config-server ---
if [[ ! -f service-discovery/target/service-discovery-1.0.0-SNAPSHOT.jar ]] || \
   [[ ! -f config-server/target/config-server-1.0.0-SNAPSHOT.jar ]]; then
  echo "Building service-discovery and config-server JARs (required for Docker)..."
  mvn clean package -DskipTests -q
  echo "Build done."
  echo ""
fi

# --- Start infra ---
echo "Starting infrastructure: $INFRA_SERVICES"
$COMPOSE_CMD up -d $INFRA_SERVICES

echo ""
echo "Waiting for containers to be up..."
sleep 5
$COMPOSE_CMD ps

echo ""
echo "--- Infrastructure is up ---"
echo "  PostgreSQL:    localhost:5432 (user: postgres, db: marketplace)"
echo "  Redis:         localhost:6379"
echo "  Kafka:         localhost:9092 (internal: 29092)"
echo "  Eureka:        http://localhost:8761"
echo "  Config Server: http://localhost:8888"
echo ""
echo "Next: run API Gateway and other services from IDE or: $COMPOSE_CMD up -d"
echo "Full details: docs/INFRA.md"
