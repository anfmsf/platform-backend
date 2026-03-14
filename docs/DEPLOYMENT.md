# Deployment Instructions

## Local development (without Docker for services)

1. **Start infrastructure with Docker:**
   ```bash
   docker-compose up -d postgres redis zookeeper kafka service-discovery config-server
   ```
2. **Create database and schemas:** PostgreSQL will have database `marketplace`; each service's Flyway will create its schema on first run.
3. **Run from IDE or Maven (in order):**
   - Config Server (optional if not using remote config): `cd config-server && mvn spring-boot:run`
   - Service Discovery: `cd service-discovery && mvn spring-boot:run`
   - API Gateway: `cd api-gateway && mvn spring-boot:run`
   - Auth Service: `cd auth-service && mvn spring-boot:run`
   - User, Provider, Catalog, Booking, Payment, Review, Notification services as needed.
4. **Or build and run all from root:**
   ```bash
   mvn clean package -DskipTests
   java -jar service-discovery/target/service-discovery-1.0.0-SNAPSHOT.jar &
   java -jar config-server/target/config-server-1.0.0-SNAPSHOT.jar &
   java -jar api-gateway/target/api-gateway-1.0.0-SNAPSHOT.jar &
   java -jar auth-service/target/auth-service-1.0.0-SNAPSHOT.jar &
   # ... etc.
   ```

## Full stack with Docker Compose

1. **Build all JARs from project root:**
   ```bash
   cd /home/faizan/platform-backend
   mvn clean package -DskipTests
   ```
2. **Build and start all containers:**
   ```bash
   docker-compose up -d --build
   ```
3. **Wait for services to be healthy** (Eureka, then others). Check Eureka: http://localhost:8761
4. **API Gateway:** http://localhost:8080  
   - Example: `curl http://localhost:8080/auth/login` (POST with JSON body).

## Port summary

| Service           | Port |
|-------------------|------|
| API Gateway        | 8080 |
| User Service       | 8081 |
| Auth Service       | 8082 |
| Catalog Service    | 8083 |
| Provider Service   | 8084 |
| Booking Service    | 8085 |
| Payment Service    | 8086 |
| Review Service     | 8087 |
| Notification Svc   | 8088 |
| Eureka             | 8761 |
| Config Server      | 8888 |
| Prometheus         | 9090 |
| Grafana            | 3000 |

## Kubernetes (outline)

- Build images and push to your registry (e.g. `docker build -t your-registry/auth-service:1.0 -f auth-service/Dockerfile .` after `mvn package`).
- Deploy infrastructure (PostgreSQL, Kafka, Redis, Eureka or use K8s DNS) via Helm or manifests.
- Deploy each service as a `Deployment` and `Service`; use `ConfigMap`/`Secret` for DB and Kafka settings.
- Expose API Gateway via `Ingress` or `LoadBalancer`.
- Optionally replace Eureka with Kubernetes service discovery (services call each other by K8s service name).

## CI/CD (outline)

- Pipeline: checkout → `mvn clean package -DskipTests` (with Testcontainers for integration tests) → build Docker images → push to registry → deploy to K8s (e.g. `kubectl set image` or Helm upgrade).
- Use a build tool (Jenkins, GitHub Actions, GitLab CI) to run the above on commit or tag.
