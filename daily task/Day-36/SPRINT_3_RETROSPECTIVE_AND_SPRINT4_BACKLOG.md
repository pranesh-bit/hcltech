# Sprint 3 Retrospective & Sprint 4 Plan

## Sprint 3 Retrospective
- **What Went Well:**
  - Clean modular monolith (`controller -> service -> repository -> entity`) stayed beginner-friendly while supporting full MySQL persistence.
  - RFC 7807 `ProblemDetail` (`GlobalExceptionHandler`) eliminated generic `500` errors on bad enums, Bean Validation errors, and duplicate keys.
  - Integration tests (`InsuranceRestApiIntegrationTest`) automated the full 6-module lifecycle cleanly.
- **What to Improve:**
  - Endpoints lacked role-based access control before Sprint 4 (`ADMIN`, `CLAIMS_OFFICER`, `POLICYHOLDER`).
  - Need automated unit coverage metrics (JaCoCo) and stricter static quality checks before merging PRs.
- **Action Items for Sprint 4:**
  - Enforce stateless JWT + refresh-token rotation + BCrypt authentication (Days 37–38).
  - Add SLF4J correlation-ID diagnostic logging and SOLID/Strategy cleanups (Assignments 9–10).

## Sprint 4 Backlog
1. `AUTH-01`: Add `UserAccountEntity` (`BCryptPasswordEncoder`) + `SecurityFilterChain` RBAC (`ADMIN`, `CLAIMS_OFFICER`, `POLICYHOLDER`).
2. `AUTH-02`: Implement `JwtService` + `OncePerRequestFilter` + `RefreshTokenEntity` rotation and logout revocation.
3. `QUAL-01`: Expand Mockito unit suites + parameterized boundary tests + JaCoCo reporting.
4. `OPS-01`: Add `MDC` correlation ID logging filter and log sanitization audit.
