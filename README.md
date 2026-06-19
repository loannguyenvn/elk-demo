# ELK Stack Demo — Book Service

A minimal local observability project demonstrating structured JSON logging with the ELK stack.

```
Spring Boot App → Logstash (TCP:5000) → Elasticsearch (9200) → Kibana (5601)
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Docker | 24+ |
| Docker Compose | v2 (built into Docker Desktop) |

No Java or Gradle installation required — the Dockerfile handles everything.

---

## Start Everything

```bash
docker compose up --build
```

First run takes ~3–5 minutes (Gradle dependency download + image pulls).

Wait for all four services to be healthy:

```
✔ elasticsearch  healthy
✔ logstash       started
✔ kibana         started
✔ book-service   started
```

---

## Service URLs

| Service | URL |
|---------|-----|
| Book API | http://localhost:8080/books |
| Actuator health | http://localhost:8080/actuator/health |
| Elasticsearch | http://localhost:9200 |
| Kibana | http://localhost:5601 |

---

## API Testing (Task 9 Validation)

### Generate INFO logs

```bash
# List all books (pre-seeded with 2 books)
curl http://localhost:8080/books

# Get a specific book
curl http://localhost:8080/books/1

# Create a new book → 201 Created + INFO log
curl -X POST http://localhost:8080/books \
  -H "Content-Type: application/json" \
  -d '{"title": "Domain-Driven Design", "author": "Eric Evans"}'

# Delete a book
curl -X DELETE http://localhost:8080/books/1
```

### Generate ERROR logs

```bash
# Book not found → 404 + ERROR log
curl http://localhost:8080/books/999

# Missing title → 400 + ERROR log
curl -X POST http://localhost:8080/books \
  -H "Content-Type: application/json" \
  -d '{"title": "", "author": "Someone"}'
```

---

## Kibana Setup (First Time)

1. Open http://localhost:5601
2. Navigate to **Stack Management → Index Patterns** (or **Data Views** in newer versions)
3. Click **Create index pattern**
4. Enter: `spring-logs-*`
5. Select `@timestamp` as the time field
6. Click **Create index pattern**
7. Go to **Discover** and select the `spring-logs-*` pattern

You should see JSON log events with fields like:
- `level` — INFO or ERROR
- `message` — log message
- `requestId` — unique UUID per HTTP request (trace a request across multiple log lines)
- `httpMethod`, `httpPath`, `httpStatus` — HTTP metadata
- `durationMs` — request duration
- `application` — "book-service"
- `environment` — "local"

### Useful Kibana Filters

```
level : "ERROR"                   → all error logs
httpStatus : 404                  → all 404 responses
durationMs > 100                  → slow requests
requestId : "<paste-a-uuid>"      → trace a single request
```

---

## Watch Logstash in Real Time

```bash
# See log events as they arrive at Logstash
docker compose logs -f logstash
```

Each event prints as a Ruby debug hash. If you see events here but NOT in Kibana, the issue is between Logstash and Elasticsearch.

---

## Architecture Notes

### Why TCP instead of a log file?

Sending logs over TCP means no shared filesystem is needed between the app container and Logstash. The app maintains a persistent TCP connection; logs arrive in near real-time.

### Why JSON logs?

Plain text logs require Grok patterns to parse. JSON logs are self-describing — Logstash can index every field directly without regex patterns. Search `durationMs > 500` just works.

### Why MDC for requestId?

MDC (Mapped Diagnostic Context) is a thread-local store. `logstash-logback-encoder` automatically includes all MDC entries as top-level JSON fields. You get `requestId` on every log line without manually passing it to every `log.info()` call.

### Index naming (`spring-logs-yyyy.MM.dd`)

Daily indices make log retention easy: delete indices older than N days by name pattern. This is the standard Elasticsearch ILM (Index Lifecycle Management) pattern.

---

## Tear Down

```bash
# Stop containers, keep volumes (logs persist)
docker compose down

# Stop AND delete all data
docker compose down -v
```

---

## Project Structure

```
elk-demo/
├── docker-compose.yml              # All 4 services, network, volumes
├── app/
│   ├── Dockerfile                  # Multi-stage: build with Gradle, run with JRE
│   ├── build.gradle                # Dependencies incl. logstash-logback-encoder
│   ├── settings.gradle
│   └── src/main/
│       ├── java/com/example/bookservice/
│       │   ├── BookServiceApplication.java   # Entry point
│       │   ├── controller/BookController.java
│       │   ├── service/BookService.java       # In-memory ConcurrentHashMap store
│       │   ├── model/Book.java
│       │   ├── exception/
│       │   │   ├── BookNotFoundException.java
│       │   │   └── GlobalExceptionHandler.java   # Centralised ERROR logging
│       │   └── filter/RequestLoggingFilter.java  # MDC requestId injection
│       └── resources/
│           ├── application.yml               # Port, actuator config
│           └── logback-spring.xml            # TCP → Logstash JSON appender
└── logstash/
    └── pipeline/
        └── logstash.conf                     # Input TCP → Filter → Output ES
```
