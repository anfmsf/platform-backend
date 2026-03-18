# Service health in the browser

You can check each service’s health and see which ones are registered in one place (Eureka).

---

## 1. One place: Eureka dashboard

**URL:** [http://localhost:8761](http://localhost:8761)

- Shows all **registered** applications and instances.
- Indicates **UP/DOWN** from heartbeats.
- Use this to see at a glance which services are up.

Start **service-discovery** first, then start the rest. After each service starts, it appears on the Eureka page.

---

## 2. Per-service health (Actuator)

Each service exposes Spring Boot Actuator health. Open these in the browser (or use `curl`).

| Service           | Health URL |
|-------------------|------------|
| **API Gateway**   | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) |
| **Auth Service**  | [http://localhost:8082/auth/actuator/health](http://localhost:8082/auth/actuator/health) |
| **User Service**  | [http://localhost:8081/actuator/health](http://localhost:8081/actuator/health) |
| **Provider Service** | [http://localhost:8084/actuator/health](http://localhost:8084/actuator/health) |
| **Catalog Service**  | [http://localhost:8083/actuator/health](http://localhost:8083/actuator/health) |
| **Booking Service**  | [http://localhost:8085/actuator/health](http://localhost:8085/actuator/health) |
| **Payment Service**  | [http://localhost:8086/actuator/health](http://localhost:8086/actuator/health) |
| **Review Service**   | [http://localhost:8087/actuator/health](http://localhost:8087/actuator/health) |
| **Notification Service** | [http://localhost:8088/actuator/health](http://localhost:8088/actuator/health) |
| **Service Discovery (Eureka)** | [http://localhost:8761/actuator/health](http://localhost:8761/actuator/health) |
| **Config Server**  | [http://localhost:8888/actuator/health](http://localhost:8888/actuator/health) |

**Note:** Auth service uses context path `/auth`, so its health path is `/auth/actuator/health` on port 8082.

### Example response

```json
{"status":"UP"}
```

With `show-details: when_authorized` (or `when_authenticated`), you may see more detail (e.g. DB, disk) when the request is authorized.

---

## 3. Quick checklist

1. Open **http://localhost:8761** and confirm which services are registered.
2. Open any **Health URL** above to confirm that specific service responds with `"status":"UP"`.

If a service is not on Eureka or returns non-UP, check that it’s running and that its config points to the same Eureka URL (`http://localhost:8761/eureka/` when running locally).
