# Sanitized Log Extract & Production Monitoring Checklist — Assignment 9

## 1. Log Level Strategy

| Event | SLF4J Level | Rationale | Correlation ID |
|---|---|---|---|
| Application startup (`Assignment9LoggingApplication`) | `INFO` | Confirms service name and bound port during deployment rollouts. | `[corr=SYSTEM]` |
| Normal request lifecycle & completion (`CorrelationIdFilter`, `OnboardingService`) | `INFO` | Traces HTTP method, path, status code, and latency without secrets. | `[corr=<uuid>]` |
| Bean Validation / duplicate / invalid client input (`SanitizedErrorLoggerAdvice`) | `WARN` | Client error (`4xx`) that does not indicate server outage; logs failed **field names only**, never rejected values. | `[corr=<uuid>]` |
| Downstream ledger or unhandled server exception (`SanitizedErrorLoggerAdvice`) | `ERROR` | Actionable `5xx` fault requiring alert escalation; includes exception stack trace + correlation ID. | `[corr=<uuid>]` |

---

## 2. Sensitive Data Sanitization Audit

| Risk Item | Unsafe Anti-Pattern | Safe Implemented Behavior |
|---|---|---|
| Passwords | `log.info("Registering user={} pass={}", u, password)` | Password is **never** passed to SLF4J (`OnboardingService` logs `username` only). |
| JWT / Bearer Tokens | Logging `Authorization` request header | `CorrelationIdFilter` logs only `method`, `URI`, `status`, and `durationMs`. |
| PII / Rejected Payloads | `log.warn("Bad payload: {}", ex.getBindingResult())` | Extracts only `FieldError::getField` names (`failedFields=[username, password]`). |

Verified automatically in `LoggingAndCorrelationIntegrationTest` via `assertFalse(logs.contains("SecretPass@99"))` and `assertFalse(logs.contains("top-secret-jwt-value"))`.

---

## 3. Sample Sanitized Log Extract

```text
INFO  [corr=SYSTEM] c.h.a.Assignment9LoggingApplication - Application started name=assignment9-logging-monitoring port=8089
INFO  [corr=corr-req-1001] c.h.a.service.OnboardingService - Processing onboarding request for username=pranesh.user
INFO  [corr=corr-req-1001] c.h.a.service.OnboardingService - Onboarding succeeded for username=pranesh.user
INFO  [corr=corr-req-1001] c.h.a.logging.CorrelationIdFilter - HTTP POST /api/v1/accounts completed status=201 durationMs=28
WARN  [corr=corr-req-1002] c.h.a.c.OnboardingController$SanitizedErrorLoggerAdvice - Validation failed on fields=[username, password]
INFO  [corr=corr-req-1002] c.h.a.logging.CorrelationIdFilter - HTTP POST /api/v1/accounts completed status=400 durationMs=11
INFO  [corr=corr-req-1003] c.h.a.service.OnboardingService - Processing onboarding request for username=arun.user
ERROR [corr=corr-req-1003] c.h.a.c.OnboardingController$SanitizedErrorLoggerAdvice - Service failure encountered during request processing
java.lang.IllegalStateException: Downstream identity ledger unavailable
	at com.hcl.assignment9.service.OnboardingService.register(OnboardingService.java:20)
INFO  [corr=corr-req-1003] c.h.a.logging.CorrelationIdFilter - HTTP POST /api/v1/accounts completed status=500 durationMs=9
```

---

## 4. Production Monitoring Checklist

### A. Availability
- [ ] Expose `/actuator/health` (with readiness & liveness probes configured in load balancer / container orchestrator).
- [ ] Verify database connectivity (`db` health indicator) and synthetic uptime checks every 30–60s.
- [ ] Alert on non-200 health checks or sustained instance restarts.

### B. Latency
- [ ] Track `p50`, `p95`, and `p99` HTTP request durations (`http.server.requests` via Actuator/Micrometer) per endpoint.
- [ ] Capture request `durationMs` in `CorrelationIdFilter` and set alert thresholds (e.g., `p95 > 500ms` sustained over 5 min).
- [ ] Monitor DB query execution time (`spring.jpa.properties.hibernate.session.events.log.LOG_QUERIES_SLOWER_THAN_MS`).

### C. Errors
- [ ] Alert immediately on `5xx` error-rate spikes (e.g., `> 1%` of traffic over 5 minutes).
- [ ] Track `4xx` spikes (`401`/`403` brute-force probes or `400` broken client rollouts).
- [ ] Aggregate `ERROR` logs by `[corr=...]` in central log storage (ELK / Grafana Loki) for single-click trace lookup.

### D. Resource Use
- [ ] Monitor JVM heap usage (`jvm.memory.used`), GC pause duration (`jvm.gc.pause`), and thread pool saturation (Tomcat worker threads).
- [ ] Monitor HikariCP connection pool metrics (`hikaricp.connections.active` vs `max`, `hikaricp.connections.pending`) to catch connection leaks early.
- [ ] Track host CPU, memory, and disk space (plus log rotation retention limits in Logback) so logs never fill the disk.
