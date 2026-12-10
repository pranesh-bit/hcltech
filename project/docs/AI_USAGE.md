# AI Integration & Review Log (Modules 1, 2, 4, 5 & 6)

This log documents how AI-assisted code generation and review practices from Modules 1–6 were applied and verified in the **Insurance Policy & Claims Management System**:

## 1. Module 1 & 4 — OOP & Debugging Review
- **Boilerplate Review:** Replaced raw public mutable fields and unchecked setters with constructor preconditions, defensive unmodifiable list copies (`Collections.unmodifiableList`), and PII email masking (`getMaskedEmail()`).
- **Stack Trace & State Guarding:** Verified custom checked (`CoverageLimitExceededException`) vs. unchecked (`InvalidClaimStatusTransitionException`, `DuplicateEntityException`) exceptions prevent silent coverage over-payouts or state machine skips.

## 2. Module 2 — Functional & Stream Pipeline Verification
- **Side-Effect Free Collectors:** Replaced imperative accumulators in analytics with pure `Collectors.groupingBy`, `Collectors.partitioningBy`, `Collectors.averagingDouble`, and `Collectors.joining` pipelines verified by `FilterAnalyticsAndModernJavaTest`.

## 3. Module 5 — SQL Join & Aggregation Validation
- **Duplicate-Row Inflation Fix:** When joining `policies` (1) to `claims` (N) and `settlements` (0..1) in `sql/reports.sql` and `vw_claims_ratio_by_category`, direct `SUM(p.premium_amount)` across joined claim rows would multiply policy premiums by the number of claims. Resolved by pre-aggregating settled payouts per `policy_id` in a derived subquery before joining back to `policies`, cross-checked in `SqlSchemaAndReportsTest` against `SELECT SUM(premium_amount) FROM policies`.

## 4. Module 6 — REST Controller, DTO & JPA Review
- **Entity Exposure Prevention:** Controllers never return JPA `@Entity` objects (`PolicyEntity`, `ClaimEntity`) directly; all endpoints accept/return immutable Java 21 `record` DTOs (`ProductDtos`, `PolicyDtos`, `ClaimDtos`).
- **N+1 Query Prevention:** `PolicyJpaRepository`, `QuoteJpaRepository`, and `ClaimJpaRepository` use explicit `JOIN FETCH` queries with `countQuery` for `Pageable` pagination.
- **RFC 7807 Error Handling & Validation:** All request DTOs enforce Bean Validation constraints (`@NotBlank`, `@Positive`, `@Email`, custom `@ValidPolicyNumber`) handled uniformly by `GlobalExceptionHandler` returning `ProblemDetail`.
