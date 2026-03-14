# Infrastructure — Install and Run

This document ensures all infrastructure for the platform backend is installed and running correctly.

## What runs as infrastructure

| Component          | Role                    | Port(s)   | Image / Build              |
|-------------------|-------------------------|-----------|----------------------------|
| **PostgreSQL**    | Primary database        | 5432      | `postgres:16-alpine`       |
| **Redis**         | Cache, sessions         | 6379      | `redis:7-alpine`           |
| **Zookeeper**     | Kafka coordination      | 2181      | `confluentinc/cp-zookeeper:7.5.0` |
| **Kafka**         | Message broker          | 9092, 29092 | `confluentinc/cp-kafka:7.5.0`   |
| **Service Discovery** (Eureka) | Service registry | 8761 | Built from `service-discovery/` |
| **Config Server** | Central config          | 8888      | Built from `config-server/`     |

Everything is run via **Docker**; no need to install PostgreSQL, Redis, or Kafka on the host.

---

## 1. Install Docker

You need Docker (and Docker Compose) on your machine.

### Fedora / RHEL

```bash
# Docker Engine and Compose plugin
sudo dnf install -y docker docker-compose-plugin

# Start and enable Docker
sudo systemctl start docker
sudo systemctl enable docker

# Optional: run without sudo (log out and back in after)
sudo usermod -aG docker $USER
```

### Ubuntu / Debian

```bash
# Docker Engine and Compose plugin
sudo apt-get update
sudo apt-get install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

sudo systemctl start docker
sudo systemctl enable docker
sudo usermod -aG docker $USER   # then log out and back in
```

### Verify

```bash
docker --version
docker compose version
# or, if using standalone: docker-compose --version
```

---

## 2. Start infrastructure

All commands below are run from the **project root** (`platform-backend/`).

### Option A — External infra only (no build)

Use this when you will run **service-discovery** and **config-server** from your IDE. Only databases and Kafka run in Docker.

```bash
cd /path/to/platform-backend

# Use either:
docker compose up -d postgres redis zookeeper kafka
# or:
docker-compose up -d postgres redis zookeeper kafka
```

### Option B — Full infra including Eureka and Config Server (recommended)

Eureka and Config Server run in Docker too. You must **build the project once** so their JARs exist.

```bash
cd /path/to/platform-backend

# 1. Build JARs for service-discovery and config-server
mvn clean package -DskipTests

# 2. Start all infra (builds/pulls images and starts containers)
docker compose up -d postgres redis zookeeper kafka service-discovery config-server
# or:
docker-compose up -d postgres redis zookeeper kafka service-discovery config-server
```

### Using the script

From project root:

```bash
chmod +x scripts/start-infra.sh
./scripts/start-infra.sh
```

The script detects `docker compose` vs `docker-compose`, optionally builds if needed, and starts the same set of services as Option B.

---

## 3. Verify everything is running

### List containers

```bash
docker compose ps
# or: docker-compose ps
```

All listed services should be **Up** (and **healthy** where healthchecks exist).

### Quick health checks

| Service           | Check |
|-------------------|--------|
| PostgreSQL        | `docker exec marketplace-postgres pg_isready -U postgres` → `accepting connections` |
| Redis             | `docker exec marketplace-redis redis-cli ping` → `PONG` |
| Kafka             | Connect on `localhost:9092` (e.g. with a Kafka client or UI) |
| Eureka            | Open http://localhost:8761 — dashboard should load |
| Config Server     | http://localhost:8888/actuator/health (if actuator is exposed) |

### Eureka dashboard

- **URL:** http://localhost:8761  
- You should see the Eureka UI. Registered applications appear after you start the API Gateway and other Spring Boot services.

---

## 4. Stop infrastructure

```bash
docker compose down
# or: docker-compose down
```

To remove data volumes as well (resets Postgres data, etc.):

```bash
docker compose down -v
```

---

## 5. Troubleshooting

- **Port already in use**  
  Another process is using a port (e.g. 5432, 6379, 8761). Stop that process or change the port mapping in `docker-compose.yml`.

- **`service-discovery` or `config-server` won’t start (e.g. marketplace-eureka exited 1)**  
  Build the project first so the JARs exist: `mvn clean package -DskipTests`. Rebuild the image without cache: `docker compose build --no-cache service-discovery`, then `docker compose up -d ...` again. To see why the container exited, run: `docker compose logs service-discovery`.

- **Compose command not found**  
  Install the Compose plugin (`docker compose`) or standalone `docker-compose` as in section 1.

- **Permission denied (e.g. /var/run/docker.sock)**  
  Add your user to the `docker` group: `sudo usermod -aG docker $USER`, then log out and back in.

---

## Summary

1. **Install:** Docker + Docker Compose (see section 1).  
2. **Run:** From `platform-backend/`, build once (`mvn clean package -DskipTests`), then start infra with `docker compose up -d postgres redis zookeeper kafka service-discovery config-server` (or use `scripts/start-infra.sh`).  
3. **Verify:** `docker compose ps`, Eureka at http://localhost:8761, and the checks in section 3.
