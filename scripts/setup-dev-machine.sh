#!/usr/bin/env bash
#
# Automated setup for a new Linux development machine.
# Installs required tools, prepares backend, and optionally prepares platform-web.
#
# Usage:
#   scripts/setup-dev-machine.sh
#   scripts/setup-dev-machine.sh --with-web
#   scripts/setup-dev-machine.sh --skip-install
#   scripts/setup-dev-machine.sh --start-local
#

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$ROOT_DIR"

WITH_WEB=false
SKIP_INSTALL=false
START_LOCAL=false

for arg in "$@"; do
  case "$arg" in
    --with-web) WITH_WEB=true ;;
    --skip-install) SKIP_INSTALL=true ;;
    --start-local) START_LOCAL=true ;;
    -h|--help)
      echo "Usage: scripts/setup-dev-machine.sh [--with-web] [--skip-install] [--start-local]"
      exit 0
      ;;
    *)
      echo "Unknown argument: $arg"
      echo "Use --help for usage."
      exit 1
      ;;
  esac
done

log() { echo "[setup] $*"; }
warn() { echo "[setup][warn] $*" >&2; }

require_cmd() {
  local cmd="$1"
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "[setup][error] Missing command: $cmd"
    exit 1
  fi
}

install_tools_dnf() {
  log "Installing tools via dnf (Java 21, Maven, Docker, gh, Node.js)..."
  sudo dnf install -y \
    git curl jq \
    java-21-openjdk java-21-openjdk-devel \
    maven \
    docker docker-compose-plugin \
    gh \
    nodejs npm
}

install_tools_apt() {
  log "Installing tools via apt (Java 21, Maven, Docker, gh, Node.js)..."
  sudo apt-get update
  sudo apt-get install -y \
    git curl jq ca-certificates gnupg lsb-release \
    openjdk-21-jdk \
    maven \
    docker.io docker-compose-v2 \
    gh \
    nodejs npm
}

enable_docker() {
  log "Enabling Docker service..."
  sudo systemctl enable --now docker
  if id -nG "$USER" | tr ' ' '\n' | rg -x "docker" >/dev/null 2>&1; then
    log "User '$USER' already in docker group."
  else
    log "Adding '$USER' to docker group..."
    sudo usermod -aG docker "$USER"
    warn "Log out and back in for docker group changes to take effect."
  fi
}

install_tools() {
  if [[ "$SKIP_INSTALL" == "true" ]]; then
    log "Skipping tool installation (--skip-install)."
    return
  fi

  if command -v dnf >/dev/null 2>&1; then
    install_tools_dnf
  elif command -v apt-get >/dev/null 2>&1; then
    install_tools_apt
  else
    echo "[setup][error] Unsupported package manager. Use Fedora/RHEL (dnf) or Ubuntu/Debian (apt-get)."
    exit 1
  fi

  enable_docker
}

verify_toolchain() {
  log "Verifying toolchain..."
  require_cmd git
  require_cmd java
  require_cmd mvn
  require_cmd docker
  require_cmd gh

  git --version
  java -version
  mvn -version | sed -n '1,2p'
  docker --version
  docker compose version
  gh --version | sed -n '1p'
}

build_backend() {
  log "Building backend modules..."
  mvn -DskipTests clean package
}

start_infra() {
  log "Starting infrastructure containers..."
  "$SCRIPT_DIR/start-infra.sh"
}

prepare_web() {
  local web_dir
  web_dir="${PLATFORM_WEB_DIR:-$HOME/dev/platform-web}"

  if [[ ! -d "$web_dir" ]]; then
    warn "platform-web not found at '$web_dir'. Skipping web preparation."
    warn "Set PLATFORM_WEB_DIR to a custom path if needed."
    return
  fi

  log "Preparing platform-web at '$web_dir'..."
  (cd "$web_dir" && npm install)
}

print_next_steps() {
  echo
  log "Setup complete."
  echo
  echo "Next steps:"
  echo "  1) If you were newly added to docker group, log out/in."
  echo "  2) Start backend services locally:"
  echo "       scripts/run-local-stack.sh up"
  echo "  3) In platform-web repo, run:"
  echo "       ./scripts/run-web.sh"
  echo
  echo "Health checks:"
  echo "  - Eureka:        http://localhost:8761"
  echo "  - Config server: http://localhost:8888/actuator/health"
  echo "  - Gateway:       http://localhost:8080/actuator/health"
  echo "  - Web UI:        http://localhost:3000"
}

main() {
  install_tools
  verify_toolchain
  build_backend
  start_infra

  if [[ "$WITH_WEB" == "true" ]]; then
    prepare_web
  fi

  if [[ "$START_LOCAL" == "true" ]]; then
    log "Starting all backend app services locally..."
    "$SCRIPT_DIR/run-local-stack.sh" up
  fi

  print_next_steps
}

main "$@"
