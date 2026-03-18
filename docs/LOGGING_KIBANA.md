# Showing platform logs in Kibana

Your services write **JSON logs** (with a **serviceId** field) to rolling files under `LOG_PATH` (default `./logs`). To view them in **Kibana**, ship those files into **Elasticsearch** with **Filebeat**, then use Kibana to search and filter by service.

---

## 1. Pipeline overview

```
[Auth, User, Provider, ...]  →  logs/auth-service.log, logs/user-service.log, ...
         ↓
    Filebeat (tails files, parses JSON, adds fields)
         ↓
    Elasticsearch (stores and indexes)
         ↓
    Kibana (Discover, dashboards; filter by serviceId)
```

You need **Elasticsearch** and **Kibana** running, plus **Filebeat** configured to read your log files and send to Elasticsearch.

---

## 2. Run Elasticsearch and Kibana

**Option A — Docker Compose (local/dev)**

Add (or use) an `elasticsearch` and `kibana` service. Example:

```yaml
# Example snippet for docker-compose (add to your stack or run separately)
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.11.0
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
      - "ES_JAVA_OPTS=-Xms512m -Xmx512m"
    ports:
      - "9200:9200"
    volumes:
      - esdata:/usr/share/elasticsearch/data

  kibana:
    image: docker.elastic.co/kibana/kibana:8.11.0
    ports:
      - "5601:5601"
    depends_on:
      - elasticsearch

volumes:
  esdata: {}
```

Then: `docker compose up -d elasticsearch kibana`.  
- Elasticsearch: **http://localhost:9200**  
- Kibana: **http://localhost:5601**

**Option B — Elastic Cloud / self‑hosted**

Use your existing Elasticsearch and Kibana URLs. You’ll need the **host(s)** and, if security is on, **user/password** or **API key** for Filebeat and for Kibana.

---

## 3. Install and configure Filebeat

**Install**

- **Linux (deb/rpm):** [Install Filebeat](https://www.elastic.co/guide/en/beats/filebeat/current/filebeat-installation-configuration.html).  
- **macOS:** `brew install filebeat`  
- Or use the [Filebeat Docker image](https://www.elastic.co/guide/en/beats/filebeat/current/running-on-docker.html) and mount your log dir and config.

**Configure Filebeat to read your JSON logs and send to Elasticsearch**

1. **Log paths**  
   Point Filebeat at the directory where your apps write logs. Each service writes to e.g. `logs/auth-service.log`, `logs/user-service.log`. Use one `filebeat.inputs` block that covers all of them (e.g. `logs/*.log` or the equivalent under `LOG_PATH`).

2. **JSON parsing**  
   Your Log4j2 RollingFile appender writes **one JSON object per line** (JSON lines). Filebeat should decode that so `serviceId`, `level`, `message`, `loggerName`, etc. become fields in Elasticsearch.

3. **Elasticsearch output**  
   Set `output.elasticsearch` to your Elasticsearch URL and, if needed, credentials.

**Example `filebeat.yml` (minimal)**

Adjust paths and hosts to your environment.

```yaml
# Filebeat 8.x – adjust paths and ES host to your setup

filebeat.inputs:
  - type: filestream
    id: platform-logs
    enabled: true
    paths:
      - /path/to/your/logs/*.log   # e.g. /home/faizan/dev/platform-backend/logs/*.log
    parsers:
      - ndjson:
          target: ""
          overwrite_keys: true
    fields:
      log_source: platform-backend
    fields_under_root: true

# If Elasticsearch has security enabled, add host and credentials
output.elasticsearch:
  hosts: ["localhost:9200"]
  # username: "elastic"
  # password: "your-password"
  index: "platform-logs-%{+yyyy.MM.dd}"

setup.ilm.enabled: false
setup.template.name: "platform-logs"
setup.template.pattern: "platform-logs-*"
```

- **`paths`:** Must be the real path where your apps write (e.g. `LOG_PATH` or `./logs` resolved to an absolute path).  
- **`ndjson`:** Treats each line as JSON and merges keys into the event (so `serviceId`, `level`, `message` become top-level fields).  
- **`index`:** Writes to a daily index `platform-logs-YYYY.MM.dd` so you can create a Kibana index pattern `platform-logs-*`.

If your log lines are not valid NDJSON (e.g. extra text), use a **JSON** or **decode_json_fields** processor instead of (or in addition to) `ndjson` so the main log body is parsed as JSON.

**Run Filebeat**

```bash
sudo filebeat -e -c filebeat.yml
```

(or run via systemd / Docker if you use it). Filebeat will tail the files and send events to Elasticsearch.

---

## 4. Kibana: index pattern and viewing by service

1. **Open Kibana**  
   e.g. http://localhost:5601

2. **Create an index pattern**  
   - Go to **Stack Management** → **Index patterns** (or **Data Views** in newer Kibana).  
   - Create a pattern that matches the Filebeat index, e.g. **`platform-logs-*`**.  
   - Choose a timestamp field (e.g. `@timestamp` or the field your Filebeat/Log4j2 use for time).  
   - Save.

3. **View logs in Discover**  
   - Open **Discover** and select the **platform-logs-*** data view.  
   - You should see log events with fields such as **`serviceId`**, **`level`**, **`message`**, **`loggerName`**, **`threadName`**.

4. **Filter by service**  
   - In the filter bar, add a filter, e.g. **`serviceId` is auth-service** (or **user-service**, **api-gateway**, etc.).  
   - You can also use the **Fields** list to add **serviceId** and **level** as columns and sort/filter by them.

5. **Useful columns**  
   Add **serviceId**, **level**, **message**, **loggerName**, and timestamp so you can quickly see which service produced each log and at what level.

---

## 5. Optional: Docker Compose with Filebeat

If you run your apps in Docker and write logs to a volume, you can run Filebeat in the same Compose stack and mount the same volume so Filebeat sees the log files. Example idea:

```yaml
  filebeat:
    image: docker.elastic.co/beats/filebeat:8.11.0
    user: root
    volumes:
      - ./filebeat.yml:/usr/share/filebeat/filebeat.yml:ro
      - ./logs:/logs:ro   # same path your apps write to
    command: filebeat -e -strict.perms=false
    depends_on:
      - elasticsearch
```

Your apps must write to `./logs` (or the path you mount), and `filebeat.yml`’s `paths` must match (e.g. `/logs/*.log`).

---

## 6. Summary

| Step | What to do |
|------|------------|
| 1 | Run Elasticsearch and Kibana (Docker, Cloud, or self-hosted). |
| 2 | Configure Filebeat: `paths` = your `LOG_PATH` (e.g. `logs/*.log`), NDJSON parser so `serviceId`/`level`/`message` become fields, `output.elasticsearch` to your ES. |
| 3 | Run Filebeat so it tails the log files and sends to Elasticsearch. |
| 4 | In Kibana, create index pattern `platform-logs-*` and use **Discover**; filter by **serviceId** to see logs per service. |

Your Log4j2 **serviceId** and JSON layout are already set up; Filebeat + Elasticsearch + Kibana give you a single place to view and filter logs from all services.
