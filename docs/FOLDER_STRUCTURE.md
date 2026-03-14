# Project Folder Structure

```
platform-backend/
├── pom.xml                          # Parent POM (Java 21, Spring Boot 3.2, dependency management)
├── README.md
├── docker-compose.yml
├── scripts/
│   └── start-infra.sh               # Start all infra in Docker (see docs/INFRA.md)
├── docs/
│   ├── ARCHITECTURE.md               # System architecture and communication
│   ├── DATABASE.md                   # ER and schema per service
│   ├── FOLDER_STRUCTURE.md           # This file
│   ├── RUN_FROM_IDE.md               # How to run services from IntelliJ / VS Code / Eclipse
│   └── API.md                        # REST API reference
│
├── common-library/
│   ├── pom.xml
│   └── src/main/java/com/marketplace/platform/common/
│       ├── dto/
│       ├── exception/
│       └── util/
│
├── api-gateway/
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../gateway/
│       └── resources/application.yml
│
├── service-discovery/
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../discovery/
│       └── resources/application.yml
│
├── config-server/
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../config/
│       └── resources/application.yml
│
├── auth-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/com/marketplace/platform/auth/
│       │   ├── AuthServiceApplication.java
│       │   ├── adapter/in/web/       # Controllers
│       │   ├── adapter/out/persistence/  # JPA entities, repositories
│       │   ├── application/         # Use cases (services)
│       │   ├── domain/              # Domain models (optional)
│       │   └── config/             # Security, JWT config
│       └── resources/
│           ├── application.yml
│           └── db/migration/        # Flyway/Liquibase optional
│
├── user-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/marketplace/platform/user/
│       ├── UserServiceApplication.java
│       ├── adapter/in/web/
│       ├── adapter/out/persistence/
│       ├── application/
│       └── config/
│
├── provider-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/marketplace/platform/provider/
│       ├── ProviderServiceApplication.java
│       ├── adapter/in/web/
│       ├── adapter/out/persistence/
│       ├── application/
│       └── config/
│
├── catalog-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/marketplace/platform/catalog/
│       ├── CatalogServiceApplication.java
│       ├── adapter/in/web/
│       ├── adapter/out/persistence/
│       ├── application/
│       └── config/
│
├── booking-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/marketplace/platform/booking/
│       ├── BookingServiceApplication.java
│       ├── adapter/in/web/
│       ├── adapter/out/persistence/
│       ├── application/
│       ├── config/
│       └── client/                  # Feign clients
│
├── payment-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/marketplace/platform/payment/
│       ├── PaymentServiceApplication.java
│       ├── adapter/in/web/
│       ├── adapter/out/persistence/
│       ├── application/
│       └── config/
│
├── review-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/marketplace/platform/review/
│       ├── ReviewServiceApplication.java
│       ├── adapter/in/web/
│       ├── adapter/out/persistence/
│       ├── application/
│       └── config/
│
└── notification-service/
    ├── pom.xml
    ├── Dockerfile
    └── src/main/java/com/marketplace/platform/notification/
        ├── NotificationServiceApplication.java
        ├── adapter/in/web/
        ├── adapter/out/persistence/
        ├── application/
        ├── config/
        └── consumer/               # Kafka consumers
```

## Layer Conventions (Hexagonal / Clean)

- **adapter/in/web**: REST controllers, DTOs (request/response).
- **adapter/out/persistence**: JPA entities, Spring Data repositories.
- **application**: Application services (use cases), orchestration.
- **domain**: Pure domain entities and logic (optional, where beneficial).
- **config**: Security, Feign, Kafka, Redis, etc.
