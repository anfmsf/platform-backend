# Logging (Log4j2 — production-oriented)

All backend services use **Log4j2**. Logs go to **console** (stdout) and to **rolling JSON files** on disk. This fits the standard production approach: the platform (Docker/Kubernetes) or a log shipper (Filebeat, Fluentd, etc.) collects from stdout or files and sends to a central backend (Elasticsearch, Loki, CloudWatch, etc.).

---

## 1. Log4j2 configuration

- **Config file:** `log4j2-spring.xml` (in `common-library/src/main/resources` for services that depend on it; in each module’s `src/main/resources` for api-gateway, service-discovery, config-server).
- **Appenders:**
  - **Console** — stdout with a readable pattern (timestamp, level, logger, message). Containers and orchestrators capture this.
  - **RollingFile** — JSON lines to `logs/<serviceId>.log`, rolling daily; each log line includes a **serviceId** field for filtering in your log backend.
- **Service identifier:** Set env **`LOG4J_SERVICE_ID`** (e.g. `auth-service`, `api-gateway`) so the file name and the `serviceId` field in JSON identify the service. IDE launch configs set this; in Docker/CLI set it when starting the process.
- **Log directory:** Default `./logs`. Override with **`LOG_PATH`** (e.g. `/var/log/app` in production).

---

## 2. Using the Logger in code

Use Log4j2’s `Logger` in every class where you log:

```java
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MyController {
    private static final Logger log = LogManager.getLogger(MyController.class);

    public void doSomething() {
        log.info("Doing something with id={}", id);
        log.debug("Detail: {}", detail);
        log.warn("Unexpected value: {}", value);
        log.error("Operation failed", exception);
    }
}
```

- Use **`LogManager.getLogger(ClassName.class)`** and a **static final** `Logger` per class.
- Use parameterized messages: `log.info("User {} signed up", email)` instead of string concatenation.

---

## 3. Production: collecting and viewing logs

- **Console:** In Docker/Kubernetes, stdout is captured by the runtime. Configure your platform or a sidecar/daemon to ship these logs to your central system.
- **Files:** Rolling files are under `LOG_PATH` (default `./logs`), one current file per service (e.g. `auth-service.log`), rolling daily. Use a log shipper (e.g. Filebeat, Fluentd) to tail these files and send to Elasticsearch, Loki, CloudWatch, or similar. The JSON layout and `serviceId` field work well with most backends.
- **Central backend:** Use a proper log stack (e.g. ELK, Grafana Loki, Datadog, cloud logging) for storage, search, retention, and dashboards—not a custom in-app viewer.
- **Kibana:** To ship these logs to Elasticsearch and view them in Kibana (with filters by service), see **`docs/LOGGING_KIBANA.md`**.

---

## 4. Environment variables

| Variable           | Purpose |
|--------------------|--------|
| `LOG4J_SERVICE_ID` | Service name for file naming and `serviceId` in JSON (e.g. `auth-service`). |
| `LOG_PATH`         | Directory for rolling log files. Default: `./logs`. |

---

## 5. Summary

- **Logging framework:** Log4j2 in all services.
- **Outputs:** Console (stdout) + RollingFile (JSON with `serviceId`).
- **Logger per class:** `private static final Logger log = LogManager.getLogger(MyClass.class);`
- **Production:** Rely on platform/shipper to collect stdout or files and send to your chosen log backend.
