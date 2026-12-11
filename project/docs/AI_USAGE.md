# AI Integration & Review Log (Modules 1, 2, 4, 5 & 6 — Day 23 Project Deliverable)

This log documents AI-assisted code generation, review findings, and **verified corrections (≥ 2 AI Stream corrections + ≥ 2 AI SQL corrections)** applied to the **Insurance Policy & Claims Management System**:

---

## 1. AI Stream Pipeline Corrections (Module 2 / Day 23)

### Stream Correction #1 — Side-Effecting `HashMap` Mutation in Category Premium Aggregation
- **Prompt / Requirement:** Compute total annual premiums collected grouped by product category (`HEALTH`, `MOTOR`, `LIFE`), sorted descending.
- **Buggy AI Output:**
  ```java
  Map<String, Double> totals = new HashMap<>();
  policies.parallelStream().forEach(p ->
      totals.merge(p.getProductCategorySnapshot(), p.getAnnualPremium(), Double::sum));
  ```
- **Defect Diagnosed:** Mutates an external non-thread-safe `HashMap` inside `parallelStream().forEach(...)`, causing race conditions and violating Streams purity.
- **Corrected Implementation ([InsuranceAnalyticsService.java](../src/main/java/com/insurance/service/InsuranceAnalyticsService.java)):**
  ```java
  Map<String, Double> raw = policies.stream()
          .collect(Collectors.groupingBy(
                  Policy::getProductCategorySnapshot,
                  Collectors.summingDouble(Policy::getAnnualPremium)
          ));
  ```
- **Verification:** Verified in `FilterAnalyticsAndModernJavaTest` against known policy premiums (`HEALTH=20000`, `MOTOR=30000`).

### Stream Correction #2 — `Collectors.toMap` Duplicate-Key Crash & Null Handling in Top Policyholders
- **Prompt / Requirement:** Rank top policyholders by cumulative annual premium across all their issued policies.
- **Buggy AI Output:**
  ```java
  Map<String, Double> byCustomer = policies.stream()
      .collect(Collectors.toMap(p -> p.getPolicyholder().getId(), Policy::getAnnualPremium));
  ```
- **Defect Diagnosed:** Throws `IllegalStateException: Duplicate key` whenever a policyholder holds more than one policy, and loses customer name/policy count metadata.
- **Corrected Implementation ([InsuranceAnalyticsService.java](../src/main/java/com/insurance/service/InsuranceAnalyticsService.java)):**
  Grouped via `Collectors.groupingBy(p -> p.getPolicyholder().getId())`, aggregated `totalAnnualPremium` and `policyCount` into `PolicyholderPortfolio` records, and sorted with `Comparator.comparingDouble(PolicyholderPortfolio::totalAnnualPremium).reversed()`.
- **Verification:** Verified multi-policy customer aggregation in `FilterAnalyticsAndModernJavaTest`.

---

## 2. AI SQL Report Corrections (Module 5 / Day 23)

### SQL Correction #1 — Duplicate-Row Inflation in Category Claims Ratio Report
- **Prompt / Requirement (FR8):** Calculate total premiums collected, total settled claims, and claims ratio `%` per product category.
- **Buggy AI Output:**
  ```sql
  SELECT pr.product_type, SUM(p.premium_amount), SUM(s.amount_paid)
  FROM products pr
  JOIN policies p ON pr.product_id = p.product_id
  LEFT JOIN claims c ON p.policy_id = c.policy_id
  LEFT JOIN settlements s ON c.claim_id = s.claim_id
  GROUP BY pr.product_type;
  ```
- **Defect Diagnosed:** Joining `policies` (1) to `claims` (N) multiplies `p.premium_amount` by the number of claims on each policy (e.g., `POL-HLT-1001` with 2 claims counted its premium twice!).
- **Corrected Implementation ([reports.sql](../sql/reports.sql) & `vw_claims_ratio_by_category`):**
  Pre-aggregated settled claim payouts per `policy_id` in a derived subquery before joining to `policies`.
- **Verification:** Cross-checked in `SqlSchemaAndReportsTest` that `SUM(total_premiums_collected)` across categories equals `SELECT SUM(premium_amount) FROM policies` to `0.01` precision.

### SQL Correction #2 — Wrong Join Type (`INNER JOIN`) Dropping Zero-Claim Policies
- **Prompt / Requirement (FR5 / FR7):** Identify active policies with zero submitted claims for portfolio risk review.
- **Buggy AI Output:**
  ```sql
  SELECT p.policy_number, COUNT(cl.claim_id)
  FROM policies p
  INNER JOIN claims cl ON p.policy_id = cl.policy_id
  GROUP BY p.policy_number
  HAVING COUNT(cl.claim_id) = 0;
  ```
- **Defect Diagnosed:** `INNER JOIN` discards every policy with zero claims before `GROUP BY` runs, always returning 0 rows!
- **Corrected Implementation ([reports.sql](../sql/reports.sql) Report 4):**
  Used `LEFT JOIN claims cl ON p.policy_id = cl.policy_id WHERE cl.claim_id IS NULL`.
- **Verification:** Verified in `SqlSchemaAndReportsTest` returning the exact 2 zero-claim policies (`POL-LIF-1003`, `POL-LIF-1012`).

---

## 3. Modules 1, 4 & 6 AI Code Review Summary
- **OOP & Encapsulation (Module 1 & 4):** Enforced constructor preconditions, defensive unmodifiable list snapshots (`Collections.unmodifiableList`), PII email masking (`getMaskedEmail()`), and checked/unchecked domain exceptions (`CoverageLimitExceededException`, `InvalidClaimStatusTransitionException`).
- **Spring Boot & Data JPA (Module 6):** Prevented entity exposure via Java 21 `record` DTOs, avoided N+1 queries with `JOIN FETCH` + `countQuery`, enforced `@Valid` + custom `@ValidPolicyNumber`, and handled all failures uniformly with RFC 7807 `ProblemDetail` in `GlobalExceptionHandler`.
