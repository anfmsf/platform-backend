# Development Setup (New Laptop)

Use this guide to set up a fresh machine for developing the platform backend (and optional frontend) with:

- **Infrastructure in Docker**
- **Application services run locally from IDE/terminal**

---

## 1) Required Applications (Host Machine)

### Core tools

| Tool | Required Version | Why |
|---|---|---|
| Git | latest stable | Clone and manage repository |
| Java JDK | **21** | Backend runtime/compile target (`pom.xml`) |
| Maven | **3.9+** | Build and run Spring Boot services |
| Docker Engine | latest stable | Run infra and optional full stack |
| Docker Compose | plugin/standalone | Orchestrate infra containers |

### Recommended tools

| Tool | Required? | Why |
|---|---|---|
| IntelliJ IDEA / Cursor / VS Code (Java) | Recommended | Local service development |
| Postman / Insomnia | Optional | API testing |
| psql client | Optional | Postgres debugging |
| redis-cli | Optional | Redis debugging |
| jq | Optional | Pretty-print API responses |

### Optional (if working on frontend `platform-web`)

| Tool | Required Version |
|---|---|
| Node.js | 20 LTS or newer |
| npm | bundled with Node |

---

## 2) Infrastructure Stack Used by This Project

These run from `docker-compose.yml`:

| Component | Port(s) | Image/Source |
|---|---|---|
| PostgreSQL | 5432 | `postgres:16-alpine` |
| Redis | 6379 | `redis:7-alpine` |
| Zookeeper | 2181 | `confluentinc/cp-zookeeper:7.5.0` |
| Kafka | 9092, 29092 | `confluentinc/cp-kafka:7.5.0` |
| Service Discovery (Eureka) | 8761 | built from `service-discovery/` |
| Config Server | 8888 | built from `config-server/` |

---

## 3) Backend Service Modules

Local app services you run from IDE/terminal:

- `api-gateway` (8080)
- `auth-service` (8082)
- `user-service` (8081)
- `provider-service` (8084)
- `catalog-service` (8083)
- `booking-service` (8085)
- `payment-service` (8086)
- `review-service` (8087)
- `notification-service` (8088)

Supporting module:

- `common-library` (shared DTOs/exceptions/utilities)

---

## 4) Install Commands (Linux)

> Use equivalents for macOS/Windows where needed.

### Fedora/RHEL

```bash
sudo dnf install -y git java-21-openjdk java-21-openjdk-devel maven docker docker-compose-plugin
sudo systemctl enable --now docker
sudo usermod -aG docker $USER
```

Log out/in after adding docker group.

### Ubuntu/Debian (Java/Maven/Git)

```bash
sudo apt-get update
sudo apt-get install -y git openjdk-21-jdk maven ca-certificates curl
```

Install Docker + Compose plugin using Docker’s official repository (see `docs/INFRA.md`).

---

## 5) Verify Installed Toolchain

```bash
git --version
java -version
mvn -version
docker --version
docker compose version
```

Expected Java major version: **21**.

---

## 6) Clone and Build Repository

```bash
cd ~/dev
git clone <your-repo-url> platform-backend
cd platform-backend
mvn -DskipTests clean package
```

### One-command automated setup (recommended for AI-assisted setup)

From the `platform-backend` root:

```bash
chmod +x scripts/setup-dev-machine.sh
./scripts/setup-dev-machine.sh --with-web
```

Useful flags:

- `--with-web` - also run `npm install` for `platform-web` (defaults to `~/dev/platform-web`)
- `--skip-install` - skip OS package installation and only do project setup
- `--start-local` - also run `scripts/run-local-stack.sh up` after infra is ready

If your frontend repo is in a different location, set:

```bash
PLATFORM_WEB_DIR=/custom/path/platform-web ./scripts/setup-dev-machine.sh --with-web
```

---

## 7) Start Infra in Docker

### Recommended

```bash
./scripts/start-infra.sh
```

### Manual equivalent

```bash
docker compose up -d postgres redis zookeeper kafka service-discovery config-server
```

Verify:

```bash
docker compose ps
```

---

## 8) Run All App Services Locally

Use script:

```bash
scripts/run-local-stack.sh up
scripts/run-local-stack.sh status
```

Stop local app services:

```bash
scripts/run-local-stack.sh stop
```

Logs and PIDs:

- logs: `.run/logs/`
- pid files: `.run/pids/`

---

## 9) Required Runtime Env Vars (Local Services)

Defaults work for most cases, but keep these aligned:

| Variable | Typical Value | Notes |
|---|---|---|
| `EUREKA_URI` | `http://localhost:8761/eureka/` | Must match running Eureka |
| `JWT_SECRET` | same value in auth + gateway | Required so gateway can parse auth tokens and inject `X-Auth-Id` |
| `POSTGRES_*` | localhost defaults | Needed by DB-backed services |
| `REDIS_*` | localhost defaults | Needed by services using Redis |
| `KAFKA_BOOTSTRAP` | `localhost:9092` (local) / `kafka:29092` (docker net) | Depends on where service runs |

---

## 10) Smoke-Test URLs

- Eureka: [http://localhost:8761](http://localhost:8761)
- Config Server health: [http://localhost:8888/actuator/health](http://localhost:8888/actuator/health)
- Gateway health: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

Example API:

```bash
curl -s http://localhost:8080/catalog/categories
```

---

## 11) Common Setup Issues

- **Port already in use**: stop conflicting local process/container.
- **Service not in Eureka**: check `EUREKA_URI` and service logs.
- **Provider profile `X-Auth-Id` missing**: frontend must call via gateway (`:8080`), and `JWT_SECRET` must match between auth and gateway.
- **Docker permission denied**: re-login after `usermod -aG docker`.
- **Config-server container exits (`no main manifest attribute`)**: rebuild project jar and image.
- **Kafka `NodeExistsException`**: restart zookeeper+kafka pair.

---

## 12) Useful Existing Docs

- Infra setup: `docs/INFRA.md`
- Run from IDE: `docs/RUN_FROM_IDE.md`
- API samples: `docs/EXAMPLE_APIS_TO_TEST.md`
- Auth/OAuth: `docs/OAUTH.md`

