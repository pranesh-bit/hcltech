# Sprint 3 Swagger Live Demo Script & Interview Q&A

**Live URL:** `http://localhost:8080/swagger-ui/index.html` (`OpenAPI JSON`: `/v3/api-docs`, spec snapshot in `project/docs/openapi.json`).

## 5-Minute Live Flow Demoed
1. **Products (`GET /api/v1/products`, `POST /api/v1/products`):** Showed seeded Health/Motor/Life plans, `201 Created + Location`, XML `Accept: application/xml` negotiation, and `400 ProblemDetail` on invalid `productType`.
2. **Customers (`POST /api/v1/customers`):** Created customer (`201`) and demonstrated `409 Conflict` on duplicate email.
3. **Quotes (`POST /api/v1/quotes` -> `PATCH /api/v1/quotes/{id}/accept`):** Verified `BigDecimal` proportional premium (`basePremium * requestedSumInsured / coverageLimit`) and 30-day `validUntil`.
4. **Policies (`POST /api/v1/policies/issue/{quoteId}`):** Issued `ACTIVE` 1-year policy (`201`) and showed `409` on duplicate issuance from the same quote.
5. **Claims & Settlements (`POST /api/v1/claims` -> `/review` -> `/approve` -> `POST /api/v1/settlements/{claimId}`):** Moved `SUBMITTED -> UNDER_REVIEW -> APPROVED -> SETTLED` (`COMPLETED` payout) and demonstrated `422` when exceeding remaining coverage.

## Demo Q&A Notes
- **Q1: How do you prevent infinite recursion or leaking internal DB columns in REST responses?**  
  Controllers strictly accept and return Java `record` DTOs (`CustomerDtos`, `PolicyDtos`, `ClaimDtos`), never JPA entities.
- **Q2: Why does `@Transactional` protect `approveClaim` and `settleClaim`?**  
  `approveClaim` deducts `remainingCoverage` on `PolicyEntity` while updating `ClaimEntity` atomically (`rollbackFor = Exception.class`); `settleClaim` persists `SettlementEntity` and sets `ClaimStatus.SETTLED` in one transaction so partial payouts cannot exist.
