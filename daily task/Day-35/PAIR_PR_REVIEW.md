# Pair PR Code Review Log — Service 1 (`day-35: project-build-day`)

## Review Checklist & Findings Resolved

| PR Comment # | File / Component | Reviewer Feedback | Resolution Applied |
|---:|---|---|---|
| **1** | `GlobalExceptionHandler` | Sending `"productType": "insurance"` (lowercase invalid enum) returned HTTP `500` instead of `400`. | Added `handleUnreadableBody(HttpMessageNotReadableException)` returning `400 Bad Request` `ProblemDetail` listing allowed enum values (`HEALTH, MOTOR, LIFE`). |
| **2** | `PolicyLifecycleJpaService` | Policy issuance creates a row copying quote values; needed guarantee one quote cannot issue two policies under concurrent retries. | Enforced unique FK `quote_id` (`Quote 1:0..1 Policy`), checked `policyRepository.existsByQuote_Id`, and wrapped `issuePolicyByQuoteIdOrCode` in `@Transactional`. |
| **3** | `CustomerController` / `PolicyController` | Unbounded `findAll()` could return huge lists in production. | Switched list endpoints to `Page<...>` with `@PageableDefault(size = 10)` and `Page` DTO mapping. |
| **4** | `PremiumCalculator` | Monetary ratios must avoid binary floating-point drift. | Used `BigDecimal` (`INTERMEDIATE_SCALE = 8`, `CURRENCY_SCALE = 2`, `RoundingMode.HALF_UP`) with explicit positive & ceiling validation. |
| **5** | `ProductController` | Deleting referenced products violates FK integrity. | Implemented soft deactivation (`active = false`) instead of physical `DELETE` when referenced. |

**Sign-off:** All Concept Mandate rows 5–6 checks verified via `InsuranceRestApiIntegrationTest` and `PolicyLifecycleMockitoTest`.
