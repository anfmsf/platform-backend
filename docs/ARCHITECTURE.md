# Service Marketplace Platform — System Architecture

## 1. High-Level Architecture Diagram

```
                                    ┌─────────────────────────────────────────────────────────────┐
                                    │                    EXTERNAL CLIENTS                         │
                                    │         Mobile Apps (Android/iOS)  │  Web (Next.js)          │
                                    └─────────────────────────┬───────────────────────────────────┘
                                                              │ HTTPS
                                                              ▼
┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│                                          API GATEWAY (Spring Cloud Gateway)                                           │
│                              Routing │ Rate Limiting │ JWT Validation │ CORS                                          │
└─────────────────────────┬───────────────────────────────────────────────────────────────────────────────────────────┘
                          │
        ┌─────────────────┼─────────────────┬─────────────────┬─────────────────┬─────────────────┬─────────────────┐
        ▼                 ▼                 ▼                 ▼                 ▼                 ▼                 ▼
┌───────────────┐ ┌───────────────┐ ┌───────────────┐ ┌───────────────┐ ┌───────────────┐ ┌───────────────┐ ┌───────────────┐
│ Auth Service  │ │ User Service  │ │Provider Svc   │ │ Catalog Svc   │ │ Booking Svc   │ │ Payment Svc   │ │ Review Svc    │
│ (JWT, Roles)  │ │ (Profiles)    │ │ (Providers)   │ │ (Categories)  │ │ (Bookings)    │ │ (Payments)    │ │ (Ratings)     │
└───────┬───────┘ └───────┬───────┘ └───────┬───────┘ └───────┬───────┘ └───────┬───────┘ └───────┬───────┘ └───────┬───────┘
        │                 │                 │                 │                 │                 │                 │
        └─────────────────┴─────────────────┴────────┬────────┴─────────────────┴─────────────────┴─────────────────┘
                                                      │
                                                      ▼
                                            ┌───────────────┐
                                            │ Notification  │
                                            │   Service     │
                                            └───────┬───────┘
                                                    │
┌───────────────────────────────────────────────────┼───────────────────────────────────────────────────────────────┐
│                    EUREKA (Service Discovery)      │                    KAFKA (Async Events)                         │
└───────────────────────────────────────────────────┼───────────────────────────────────────────────────────────────┘
                                                    │
┌───────────────────────────────────────────────────┼───────────────────────────────────────────────────────────────┐
│              CONFIG SERVER (Spring Cloud Config)   │   REDIS (Cache/Sessions)   │   POSTGRESQL (Per-Service DB)     │
└───────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘
```

## 2. Service Communication

| From Service   | To Service     | Protocol        | Purpose |
|----------------|----------------|-----------------|---------|
| API Gateway    | All services   | HTTP/REST       | Route requests, validate JWT |
| API Gateway    | Auth Service   | HTTP            | Login, signup, token refresh |
| Booking        | User           | Feign (REST)    | Get customer/profile |
| Booking        | Provider       | Feign (REST)    | Get provider, availability |
| Booking        | Catalog        | Feign (REST)    | Get service details, pricing |
| Booking        | Payment        | Feign (REST)    | Initiate/capture payment |
| Booking        | Notification   | Kafka event     | Booking created/confirmed |
| Payment        | Notification   | Kafka event     | Payment success/failed |
| All services   | Eureka         | HTTP (heartbeat)| Register, discover instances |
| All services   | Config Server  | HTTP            | Bootstrap configuration |

## 3. Data Flow Examples

### Booking Creation
1. Client → API Gateway → Booking Service (with JWT).
2. Booking Service validates JWT (via Gateway or Auth), then:
   - Feign: User Service (customer exists, address).
   - Feign: Catalog Service (service exists, price).
   - Feign: Provider Service (assign/provider availability).
3. Booking Service persists booking (state: REQUESTED).
4. Booking Service publishes `BookingCreated` to Kafka.
5. Notification Service consumes event → sends email/SMS/push.
6. Client can later call Payment Service to pay; Payment publishes `PaymentCompleted` → Notification.

### Authentication
1. Client → API Gateway → Auth Service: `POST /auth/login`.
2. Auth Service validates credentials, issues JWT (access + refresh).
3. Subsequent requests: Client sends `Authorization: Bearer <access_token>`; API Gateway validates JWT and forwards to target service.

## 4. Technology Mapping

| Component           | Technology |
|---------------------|------------|
| API Gateway         | Spring Cloud Gateway |
| Service Discovery   | Netflix Eureka |
| Config              | Spring Cloud Config Server |
| Auth                | Spring Security, JWT (jjwt), OAuth2 |
| Inter-service REST  | OpenFeign, RestTemplate |
| Async Messaging     | Apache Kafka |
| Cache               | Redis |
| DB                  | PostgreSQL (one schema per service) |
| Resilience          | Resilience4j (circuit breaker, retry) |
| Observability       | Micrometer, Prometheus, Grafana, centralized logging (e.g. ELK or Loki) |

## 5. Security Model

- **JWT**: Access token (short-lived), refresh token (longer-lived).
- **Roles**: `CUSTOMER`, `PROVIDER`, `ADMIN` — enforced at Gateway and/or each service.
- **Endpoints**: Public (login, signup, catalog browse); protected by role (e.g. `POST /bookings` → CUSTOMER; provider APIs → PROVIDER; admin APIs → ADMIN).

## 6. Deployment Topology

- **Local**: Docker Compose — all services + PostgreSQL, Kafka, Redis, Eureka, Config Server, Prometheus, Grafana.
- **Production**: Kubernetes-ready (each service as Deployment + Service); Config from Git or K8s ConfigMaps; Eureka or K8s DNS for discovery.
- **CI/CD**: Dockerfiles per service; pipeline can build images, run tests (Testcontainers), push to registry, deploy to K8s.

## 7. Nginx as API Gateway (Alternative)

For production, Nginx can sit in front of Spring Cloud Gateway for:
- TLS termination
- DDoS/rate limiting at edge
- Static asset serving

Request path: **Client → Nginx (TLS, rate limit) → Spring Cloud Gateway (JWT, routing) → Microservices.**

This document is the single source of truth for the system architecture; ER diagrams, API specs, and deployment details are in companion docs.
