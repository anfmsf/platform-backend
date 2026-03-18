# Run services from the IDE

Use this when infrastructure (Postgres, Redis, Kafka, Eureka, Config Server) is already running in Docker and you want to run the API Gateway and application services from your IDE for development.

## Prerequisites

- Infrastructure is up:  
  `docker compose up -d postgres redis zookeeper kafka service-discovery config-server`
- No extra env vars are required; defaults use `localhost` (Postgres 5432, Redis 6379, Eureka 8761, Kafka 9092).

---

## Run order

1. **Config Server** and **Service Discovery (Eureka)** — already running in Docker; no need to run them in the IDE.
2. **API Gateway** — run this first so you can call all APIs through one port.
3. **Application services** — start any of these in any order (they register with Eureka):
   - auth-service, user-service, provider-service, catalog-service  
   - booking-service, payment-service, review-service, notification-service  

   **Auth-service:** Starts without Google/Facebook OAuth by default (email/password and JWT work). To enable OAuth, set run config env `SPRING_PROFILES_ACTIVE=oauth` and set `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` (see `docs/OAUTH.md`).

---

## Cursor (VS Code–based)

Cursor uses the same Java support as VS Code. Use the **Extension Pack for Java** (or at least **Language Support for Java** and **Debugger for Java**).

1. **Open** the `platform-backend` folder: **File → Open Folder** and select the repo root (the folder that contains `pom.xml`).
2. **Wait for the workspace to load** — the Java extension will load the Maven project. Check the status bar for “Loading…” and wait until it finishes.
3. **Run a service** (use any of these):
   - **Run panel (recommended):** Open **Run and Debug** (sidebar icon or `Ctrl+Shift+D`). In the dropdown at the top, choose a service (e.g. **API Gateway**, **Auth Service**). Press **F5** or click the green play button. No need for the inline Run link in the editor.
   - **From the editor:** If you see a **Run | Debug** link above `public static void main` in an `*Application.java` file, click **Run** (or **Debug**), or press **F5**. If prompted, choose **Java**.
   - **From terminal:** See step 5 below.
4. **Run more services:** Start another configuration from the Run panel (same dropdown, pick another service and run), or open another module's `*Application.java` and run from there. Each runs in its own process. Use **View → Terminal** (or split terminals) to see logs for each.
5. **Optional — run from terminal:**  
   `Ctrl+` ` to open the integrated terminal, then:
   ```bash
   cd ~/dev/platform-backend
   mvn spring-boot:run -pl api-gateway
   ```
   Open a second terminal and run another module, e.g. `mvn spring-boot:run -pl auth-service`.

**Quick test:** Run **GatewayApplication** and **AuthServiceApplication**, then open http://localhost:8080 and http://localhost:8761.

---

## IntelliJ IDEA

1. **Open** the `platform-backend` root as a Maven project (File → Open → select the folder with `pom.xml`).
2. **Run a service:** open the main class, then Run (green play) or Debug.
   - **API Gateway:** `api-gateway` → `com.marketplace.platform.gateway.GatewayApplication`
   - **Auth:** `auth-service` → `com.marketplace.platform.auth.AuthServiceApplication`
   - **User:** `user-service` → `com.marketplace.platform.user.UserServiceApplication`
   - **Provider:** `provider-service` → `com.marketplace.platform.provider.ProviderServiceApplication`
   - **Catalog:** `catalog-service` → `com.marketplace.platform.catalog.CatalogServiceApplication`
   - **Booking:** `booking-service` → `com.marketplace.platform.booking.BookingServiceApplication`
   - **Payment:** `payment-service` → `com.marketplace.platform.payment.PaymentServiceApplication`
   - **Review:** `review-service` → `com.marketplace.platform.review.ReviewServiceApplication`
   - **Notification:** `notification-service` → `com.marketplace.platform.notification.NotificationServiceApplication`
3. **Run multiple at once:** Run → Edit Configurations → add an “Application” config for each main class (or use “Compound” to start several).

---

## VS Code (Java Extension Pack)

1. **Open** the `platform-backend` folder (File → Open Folder).
2. **Run a service:** open the `*Application.java` file, then click “Run” above `public static void main` or use Run → Start Debugging (F5). Choose “Java” when asked.
3. **Run another service:** open another module’s main class and run it in a new terminal/debug session (each service runs in its own process).

---

## Eclipse

1. **Import** as Maven project: File → Import → Maven → Existing Maven Projects → select `platform-backend`.
2. **Run a service:** right‑click the project (e.g. `api-gateway`) → Run As → Java Application. If multiple mains exist, pick the `*Application` class.
3. **Run more services:** repeat from other modules (e.g. `auth-service`, `user-service`).

---

## Ports (when running from IDE)

| Service           | Port |
|-------------------|------|
| API Gateway       | 8080 |
| Auth              | 8082 |
| User              | 8081 |
| Catalog           | 8083 |
| Provider          | 8084 |
| Booking           | 8085 |
| Payment           | 8086 |
| Review            | 8087 |
| Notification      | 8088 |

Use the **API Gateway** for all requests: **http://localhost:8080** (e.g. `http://localhost:8080/auth/...`, `http://localhost:8080/users/...`).

---

## Monitoring logs

- **Services run from the IDE (Cursor / VS Code / IntelliJ)**  
  Logs go to that run’s **console**: the **Run and Debug** (or **Run**) panel for the selected configuration, or the **Terminal** tab when you use `mvn spring-boot:run -pl <module>`. Each service run has its own console; switch the dropdown or tab to see a different service.

- **Log files**  
  When running from IDE or CLI, rolling JSON logs are written under `./logs/` (or `LOG_PATH`) per service (e.g. `auth-service.log`). See `docs/LOGGING.md`.

- **Services run in Docker**  
  From the repo root:
  ```bash
  docker compose logs -f                    # all services, follow
  docker compose logs -f api-gateway        # one service, follow
  docker compose logs --tail=200 auth-service   # last 200 lines, no follow
  ```

- **More verbose logs**  
  Set log level via env or `application.yml`, e.g. `logging.level.root=INFO` and `logging.level.com.marketplace=DEBUG`, or at runtime:  
  `SPRING_PROFILES_ACTIVE=dev` if you add a profile that sets `logging.level` in a profile-specific config.

---

## Optional: minimal set for a quick test

1. Start **API Gateway** (8080).
2. Start **auth-service** (8082) and **user-service** (8081).
3. Call the API at `http://localhost:8080` and check **Eureka**: http://localhost:8761.

---

## Troubleshooting

- **No "Run" or "Debug" link above `main` in Cursor/VS Code**  
  Use the **Run and Debug** panel instead: `Ctrl+Shift+D` (or Run → Start Debugging). Select a service from the dropdown (e.g. **API Gateway**) and press **F5**. This repo includes a `.vscode/launch.json` with all services. If the dropdown is empty, ensure **Extension Pack for Java** (or **Debugger for Java**) is installed and the workspace has finished loading (status bar).

- **“Connection refused” to Postgres / Redis / Eureka**  
  Ensure infra is running: `docker compose ps`. All of postgres, redis, service-discovery (eureka), kafka should be Up.

- **“Connection to localhost:5432 refused” even though Postgres is in Docker**  
  The Postgres container may be running **without** port 5432 published to the host. Check with `docker ps`: if the **PORTS** column for `marketplace-postgres` is empty, the host has nothing listening on 5432.  
  **Why it happens:** `docker compose up -d` does not change an existing container. If the container was created earlier (e.g. before `ports` were in the compose file, or with another compose file), it keeps running with the old config. Compose only applies the current `docker-compose.yml` when it *creates* a new container.  
  **Fix:** Force-recreate so a new container is created with the current config (from the project root):
  ```bash
  docker compose up -d --force-recreate postgres
  ```
  Then run `docker ps` and confirm you see `0.0.0.0:5432->5432/tcp` for `marketplace-postgres`. If the PORTS column is still empty, run `docker compose down postgres` then `docker compose up -d postgres` from the repo root. After that, services started from the IDE can connect to `localhost:5432`.  
  **How to prevent:** (1) Always start infra from this repo root: `cd ~/dev/platform-backend` then `docker compose up -d ...`. (2) After changing `docker-compose.yml` (e.g. ports, env), run `docker compose up -d --force-recreate <service>` for the services you changed so existing containers are replaced with the new config.

- **Service doesn’t appear in Eureka**  
  Wait a few seconds after startup, then refresh http://localhost:8761. Ensure the app’s `application.yml` has `eureka.client.service-url.defaultZone` (default is `http://localhost:8761/eureka/`).

- **Port already in use**  
  Another process (or another run) is using that port. Stop the other process or the duplicate run of that service.
