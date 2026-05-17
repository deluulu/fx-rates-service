# spring-observability-service

A Spring Boot 3 microservice demonstrating production-grade observability: distributed tracing, structured JSON logging, and Prometheus metrics — all wired together out of the box.

## What it does

Exposes a single endpoint that fetches the live exchange rate between two currencies from the [Frankfurter API](https://api.frankfurter.dev), while emitting a full observability signal for every request.

```
GET /rates/{base}/{quote}
```

**Example**

```bash
curl http://localhost:8080/rates/USD/EUR
```

```json
{
  "base": "USD",
  "quote": "EUR",
  "rate": 0.9123,
  "fetchedAt": "2026-05-17T10:42:01.123Z"
}
```

---

## Observability stack

| Signal | Tool | Where to see it |
|---|---|---|
| Distributed tracing | Micrometer + Brave → Zipkin | `http://localhost:9411` |
| Metrics | Micrometer → Prometheus → Grafana | `http://localhost:9090` / `http://localhost:3000` |
| Structured logs | Logback + Logstash encoder | stdout (JSON) |

### Trace hierarchy

Every request produces two spans under a single trace ID:

```
GET /rates/USD/EUR
│
└── Trace: 4bf92f3577b34da6a3ce929d0e0e4736
    │
    ├── Span A: http.server              ← auto-created by Spring / Brave
    │   (full HTTP request lifetime)
    │
    ├── Span B: exchange.rate.lookup     ← Observation in ExchangeRateService
    │   (service method scope)
    │
    └── Span C: frankfurter.rate.fetch   ← @Observed on FrankfurterClient
        (outbound HTTP call scope)
```

### Log format

Each log line is a JSON object. The three trace context fields (`traceId`, `spanId`, `correlationId`) are injected automatically from MDC — no manual log argument needed.

```json
{
  "timestamp": "2026-05-17T10:42:01.123Z",
  "level": "INFO",
  "logger": "c.e.o.service.ExchangeRateService",
  "thread": "http-nio-8080-exec-1",
  "message": "Exchange rate lookup started base=USD quote=EUR",
  "traceId": "4bf92f3577b34da6a3ce929d0e0e4736",
  "spanId": "00f067aa0ba902b7",
  "correlationId": "a3c1d9e0-4b3f-4b3f-8b3f-4b3f4b3f4b3f",
  "service": "exchange-rate-service"
}
```

### Request headers

| Header | Behaviour |
|---|---|
| `X-Trace-Id` | If present, used as the trace ID; otherwise Micrometer's trace ID is used |
| `X-Correlation-ID` | If present, forwarded as-is; otherwise a UUID is generated |

Both headers are echoed back in the response.

---

## Running locally

### Prerequisites

- Java 21
- Docker + Docker Compose
- Maven 3.9+

### Run the full stack

```bash
mvn package -q
docker compose up --build
```

| Service | URL |
|---|---|
| Exchange rate API | `http://localhost:8080/rates/USD/EUR` |
| Zipkin UI | `http://localhost:9411` |
| Prometheus | `http://localhost:9090` |
| Grafana | `http://localhost:3000` (admin / admin) |

### Run the app only (no Docker)

```bash
mvn spring-boot:run
```

Traces are sent to `http://localhost:9411` by default. Start Zipkin separately if you want to visualise them:

```bash
docker run -p 9411:9411 openzipkin/zipkin
```

---

## Actuator endpoints

| Endpoint | Description |
|---|---|
| `/actuator/health` | Liveness / readiness |
| `/actuator/metrics` | All Micrometer metrics |
| `/actuator/prometheus` | Prometheus scrape target |

---

## Project structure

```
src/main/java/com/example/observability/
├── ObservabilityApplication.java
├── client/
│   └── FrankfurterClient.java      # @Observed outbound HTTP client
├── config/
│   └── ObservabilityConfig.java    # Registers ObservedAspect
├── filter/
│   └── ObservabilityFilter.java    # Injects traceId/spanId/correlationId into MDC
├── model/
│   ├── ExchangeRate.java
│   └── FrankfurterResponse.java
├── resource/
│   └── ExchangeRateController.java
└── service/
    └── ExchangeRateService.java    # Manual Observation with tags
```
