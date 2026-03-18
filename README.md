# Service Marketplace Platform — Backend

Production-grade microservices backend for an UrbanClap-style service marketplace (electrician, plumber, cleaning, construction, labour). Built with **Java 21**, **Spring Boot 3**, **PostgreSQL**, **Kafka**, **Redis**, **Eureka**, and **Spring Cloud Gateway**.

## Architecture Overview

- **API Gateway**: Spring Cloud Gateway (routing, JWT validation, rate limiting).
- **Service Discovery**: Netflix Eureka.
- **Config**: Spring Cloud Config Server.
- **Auth**: JWT (access + refresh), roles: CUSTOMER, PROVIDER, ADMIN.
- **Inter-service**: REST + OpenFeign; async: Kafka.
- **Observability**: Micrometer, Prometheus, Grafana; centralized logging-ready.
- **Resilience**: Resilience4j (circuit breaker, retry).

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for diagrams and communication flows.

## Project Structure

```
platform-backend/
├── api-gateway
├── service-discovery
├── config-server
├── auth-service
├── user-service
├── provider-service
├── catalog-service
├── booking-service
├── payment-service
├── review-service
├── notification-service
└── common-library
```

See [docs/FOLDER_STRUCTURE.md](docs/FOLDER_STRUCTURE.md) for the full tree.

## Prerequisites

- **Java 21**
- **Maven 3.9+**
- **Docker & Docker Compose** (for full stack)

## Infrastructure (install and run)

All infra (PostgreSQL, Redis, Kafka, Zookeeper, Eureka, Config Server) runs in Docker. To install Docker and bring everything up:

1. **Install Docker** (and Docker Compose) — see [docs/INFRA.md](docs/INFRA.md) for Fedora, Ubuntu, and verification.
2. **Start infra** from project root:
   ```bash
   # Option A: use the script (builds if needed, then starts all infra)
   ./scripts/start-infra.sh

   # Option B: manual — build once, then start
   mvn clean package -DskipTests
   docker compose up -d postgres redis kafka zookeeper service-discovery config-server
   ```
3. **Verify:** [Eureka](http://localhost:8761), `docker compose ps`.

Full details, health checks, and troubleshooting: **[docs/INFRA.md](docs/INFRA.md)**. **See health of every service in the browser:** [docs/HEALTH.md](docs/HEALTH.md).

## Quick Start (Local without Docker)

1. **Start infrastructure only with Docker:**
   ```bash
   docker-compose up -d postgres redis kafka zookeeper service-discovery config-server
   ```
2. **Run services from IDE or Maven:**
   - **Config-server** and **service-discovery** are already in Docker; no need to run them in the IDE.
   - Start **api-gateway** first, then **auth-service**, **user-service**, and any other service. See **[docs/RUN_FROM_IDE.md](docs/RUN_FROM_IDE.md)** for step-by-step (IntelliJ, VS Code, Eclipse).
3. **Or build and run all with Docker:**
   ```bash
   mvn clean package -DskipTests
   docker-compose up -d
   ```

## Quick Start (Full Docker Compose)

```bash
mvn clean package -DskipTests
docker-compose up -d
```

- **API Gateway**: http://localhost:8080  
- **Eureka Dashboard**: http://localhost:8761  
- **Grafana**: http://localhost:3000 (admin/admin)  
- **Prometheus**: http://localhost:9090  

## API Documentation

Base URL: `http://localhost:8080`. See [docs/API.md](docs/API.md) for endpoints, request/response examples, and pagination. **Admin panel API** (list users, manage providers, list bookings): [docs/ADMIN_API.md](docs/ADMIN_API.md) — requires JWT with role `ADMIN`. **OAuth (Google & Facebook sign-in for consumers):** [docs/OAUTH.md](docs/OAUTH.md).

## Database

Each service has its own **PostgreSQL schema**. Scripts and ER description: [docs/DATABASE.md](docs/DATABASE.md). Run schema scripts or use Flyway/Liquibase per service as needed.

## Configuration

- **Config Server** can use a Git repo or local files; default profile can point to `file://` for local.
- Per-service overrides via `application.yml` and Spring profiles (e.g. `docker`, `k8s`).

## Testing

- **Unit tests**: JUnit 5, Mockito.
- **Integration tests**: `@SpringBootTest`, **Testcontainers** for PostgreSQL (and optionally Kafka).

```bash
mvn test
```

## Deployment

- **Docker**: Each service has a `Dockerfile`; `docker-compose.yml` wires services, DBs, Kafka, Redis, Eureka, Config, Prometheus, Grafana.
- **Kubernetes**: Use the same images; add Deployments, Services, ConfigMaps/Secrets; optionally replace Eureka with K8s DNS.
- **CI/CD**: Build images, run tests (including Testcontainers), push to registry, deploy (e.g. Helm or plain manifests).

## License

Proprietary / Internal use.
