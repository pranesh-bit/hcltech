# Assignment 9 — Logging and Monitoring

Spring Boot 3.3.4 application demonstrating SLF4J + Logback structured logging, `X-Correlation-Id` MDC tracing, severity level selection (`INFO` / `WARN` / `ERROR`), log sanitization, Spring Boot Actuator health/metrics, and a production monitoring checklist.

## Deliverables
- [SAMPLE_SANITIZED_LOGS_AND_MONITORING.md](./SAMPLE_SANITIZED_LOGS_AND_MONITORING.md) — Sample sanitized log extract + full Availability, Latency, Errors & Resource checklist.
- [ONE-PAGE-EXPLANATION.md](./ONE-PAGE-EXPLANATION.md) — Architecture & verification summary.
- [sample-output.txt](./sample-output.txt) — Captured Maven test + SLF4J output.

## Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn clean test
```
