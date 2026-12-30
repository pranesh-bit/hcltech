# One-Page Explanation — Assignment 9: Logging and Monitoring

- **SLF4J + Logback (`logback-spring.xml`):** Configured structured pattern including `[corr=%X{correlationId:-SYSTEM}]` across console output.
- **Correlation ID (`CorrelationIdFilter`):** `OncePerRequestFilter` reads `X-Correlation-Id` (or generates a UUID), stores it in SLF4J `MDC`, echoes it in the response header, logs method/URI/status/duration, and clears `MDC` in `finally`.
- **Log Levels (`INFO`, `WARN`, `ERROR`):** Startup and happy paths use `INFO`; Bean Validation/business rejection uses `WARN` with failed field names only; server failures use `ERROR` with stack trace + correlation ID.
- **Sanitization Proof:** Passwords, `Bearer` tokens, and raw PII are excluded from all logs; verified programmatically via `OutputCaptureExtension` in `LoggingAndCorrelationIntegrationTest`.
- **Monitoring Checklist:** Covers Availability (`/actuator/health`), Latency (`p95`/`p99` & slow SQL), Errors (`4xx`/`5xx` alerts & `ERROR` aggregation), and Resource Use (JVM heap, GC, HikariCP, CPU/disk/log rotation) in [SAMPLE_SANITIZED_LOGS_AND_MONITORING.md](./SAMPLE_SANITIZED_LOGS_AND_MONITORING.md).
