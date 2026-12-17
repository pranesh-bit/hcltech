# Insurance Policy & Claims MVP — Complete REST API Design Table (Day 27)

All endpoints follow `/api/v1` URI versioning, plural resource naming, DTO-only boundaries (no raw JPA entities returned), stateless requests, Jakarta Bean Validation (`@Valid`), and standardized RFC 7807 `ProblemDetail` error responses (`400`, `404`, `409`, `422`, `500`).

---

## 1. Module 1 — Customers (`/api/v1/customers`)

| Operation | Method | URL | Request Body / Params | Response DTO | Status Codes | Safe / Idempotent |
|---|---|---|---|---|---|---|
| Register customer | `POST` | `/api/v1/customers` | `CreateCustomerRequest(fullName, email, phone, address)` | `CustomerResponse` + `Location` | `201`, `400`, `409` (duplicate email) | No / No |
| List customers | `GET` | `/api/v1/customers` | `?page=0&size=10&sort=id` | `Page<CustomerResponse>` | `200` | Yes / Yes |
| Get customer by ID | `GET` | `/api/v1/customers/{customerId}` | Path: `customerId` | `CustomerResponse` | `200`, `404` | Yes / Yes |
| Update customer | `PUT` | `/api/v1/customers/{customerId}` | Path: `customerId`, Body: `CreateCustomerRequest` | `CustomerResponse` | `200`, `400`, `404`, `409` | No / Yes |
| Delete customer | `DELETE` | `/api/v1/customers/{customerId}` | Path: `customerId` | Empty | `204`, `404`, `422` (has quotes/policies) | No / Yes |
| Customer quotes | `GET` | `/api/v1/customers/{customerId}/quotes` | Path: `customerId` | `List<QuoteResponse>` | `200`, `404` | Yes / Yes |
| Customer policies | `GET` | `/api/v1/customers/{customerId}/policies` | Path: `customerId`, `?page=0&size=10` | `Page<PolicyResponse>` | `200`, `404` | Yes / Yes |

---

## 2. Module 2 — Insurance Products (`/api/v1/products`)

| Operation | Method | URL | Request Body / Params | Response DTO | Status Codes | Safe / Idempotent |
|---|---|---|---|---|---|---|
| List active products | `GET` | `/api/v1/products` | `?type=HEALTH\|MOTOR\|LIFE&page=0&size=10` | `Page<ProductResponse>` (JSON/XML) | `200` | Yes / Yes |
| Filter by type | `GET` | `/api/v1/products/type/{type}` | Path: `type` | `Page<ProductResponse>` (JSON/XML) | `200`, `400` | Yes / Yes |
| Get product by ID or code | `GET` | `/api/v1/products/{idOrCode}` | Path: `idOrCode` | `ProductResponse` (JSON/XML) | `200`, `404` | Yes / Yes |
| Create product | `POST` | `/api/v1/products` | `CreateProductRequest` | `ProductResponse` + `Location` | `201`, `400`, `409` | No / No |
| Replace product | `PUT` | `/api/v1/products/{idOrCode}` | Path: `idOrCode`, Body: `CreateProductRequest` | `ProductResponse` | `200`, `400`, `404` | No / Yes |
| Partial update product | `PATCH` | `/api/v1/products/{idOrCode}` | Path: `idOrCode`, Body: `PatchProductRequest` | `ProductResponse` | `200`, `400`, `404` | No / Yes |
| Deactivate product | `DELETE` | `/api/v1/products/{idOrCode}` | Path: `idOrCode` | Empty (soft-sets `active=false`) | `204`, `404` | No / Yes |

---

## 3. Module 3 & Module 4 — Quotes & Policies (`/api/v1/quotes`, `/api/v1/policies`)

| Operation | Method | URL | Request Body / Params | Response DTO | Status Codes | Safe / Idempotent |
|---|---|---|---|---|---|---|
| Generate quote | `POST` | `/api/v1/quotes` | `CreateQuoteRequest(customerId, productCode, requestedSumInsured)` | `QuoteResponse` + `Location` | `201`, `400`, `404`, `422` | No / No |
| List all quotes | `GET` | `/api/v1/quotes` | — | `List<QuoteResponse>` | `200` | Yes / Yes |
| Get quote | `GET` | `/api/v1/quotes/{quoteIdOrCode}` | Path: `quoteIdOrCode` | `QuoteResponse` | `200`, `404` | Yes / Yes |
| Quotes by customer | `GET` | `/api/v1/quotes/customer/{customerId}` | Path: `customerId` | `List<QuoteResponse>` | `200`, `404` | Yes / Yes |
| Accept quote | `PATCH` / `POST` | `/api/v1/quotes/{quoteIdOrCode}/accept` | Path: `quoteIdOrCode` | `QuoteResponse` (`ACCEPTED`) | `200`, `404`, `422` (expired/not GENERATED) | No / No |
| Issue policy (from quote ID/code) | `POST` | `/api/v1/policies/issue/{quoteIdOrCode}` | Path: `quoteIdOrCode`, Query: `?startDate=` | `PolicyResponse` + `Location` | `201`, `404`, `409` (duplicate), `422` | No / No |
| Issue policy (request body) | `POST` | `/api/v1/policies` | `IssuePolicyRequest(quoteCode, startDate)` | `PolicyResponse` + `Location` | `201`, `400`, `404`, `409`, `422` | No / No |
| List policies | `GET` | `/api/v1/policies` | `?page=0&size=10` | `Page<PolicyResponse>` | `200` | Yes / Yes |
| Get policy | `GET` | `/api/v1/policies/{policyIdOrNumber}` | Path: `policyIdOrNumber` | `PolicyResponse` | `200`, `404` | Yes / Yes |
| Policies by customer | `GET` | `/api/v1/policies/customer/{customerId}` | Path: `customerId`, `?page=0&size=10` | `Page<PolicyResponse>` | `200`, `404` | Yes / Yes |
| Cancel policy | `PATCH` | `/api/v1/policies/{policyIdOrNumber}/cancel` | Path: `policyIdOrNumber` | `PolicyResponse` (`CANCELLED`) | `200`, `404`, `422` | No / No |

---

## 4. Module 5 — Claims (`/api/v1/claims`)

| Operation | Method | URL | Request Body / Params | Response DTO | Status Codes | Safe / Idempotent |
|---|---|---|---|---|---|---|
| Submit claim | `POST` | `/api/v1/claims` | `SubmitClaimRequest` (`@ValidPolicyNumber`, `claimAmount`, `incidentDate`, `description`, `priority`) | `ClaimResponse` + `Location` | `201`, `400`, `404`, `422` | No / No |
| List claims | `GET` | `/api/v1/claims` | `?status=&page=0&size=10` | `Page<ClaimResponse>` | `200` | Yes / Yes |
| Get claim | `GET` | `/api/v1/claims/{claimIdOrNumber}` | Path: `claimIdOrNumber` | `ClaimResponse` | `200`, `404` | Yes / Yes |
| Claims by policy | `GET` | `/api/v1/claims/policy/{policyIdOrNumber}` | Path: `policyIdOrNumber`, `?page=0&size=10` | `Page<ClaimResponse>` | `200`, `404` | Yes / Yes |
| Move to under review | `PATCH` | `/api/v1/claims/{claimIdOrNumber}/review` | Path: `claimIdOrNumber` | `ClaimResponse` (`UNDER_REVIEW`) | `200`, `404`, `422` | No / No |
| Approve claim | `PATCH` / `POST` | `/api/v1/claims/{claimIdOrNumber}/approve` | `ApproveClaimRequest(approvedAmount, reason)` | `ClaimResponse` (`APPROVED`) | `200`, `400`, `404`, `422` | No / No |
| Reject claim | `PATCH` / `POST` | `/api/v1/claims/{claimIdOrNumber}/reject` | `RejectClaimRequest(reason)` | `ClaimResponse` (`REJECTED`) | `200`, `400`, `404`, `422` | No / No |

---

## 5. Module 6 & Reports (`/api/v1/settlements`, `/api/v1/reports`)

| Operation | Method | URL | Request Body / Params | Response DTO | Status Codes | Safe / Idempotent |
|---|---|---|---|---|---|---|
| Settle approved claim | `POST` | `/api/v1/settlements/{claimIdOrNumber}` | Path: `claimIdOrNumber` | `SettlementResponse` + `Location` | `201`, `404`, `409` (already settled), `422` | No / No |
| List settlements | `GET` | `/api/v1/settlements` | — | `List<SettlementResponse>` | `200` | Yes / Yes |
| Get settlement by ID | `GET` | `/api/v1/settlements/{settlementId}` | Path: `settlementId` | `SettlementResponse` | `200`, `404` | Yes / Yes |
| Get settlement by claim | `GET` | `/api/v1/settlements/claim/{claimIdOrNumber}` | Path: `claimIdOrNumber` | `SettlementResponse` | `200`, `404` | Yes / Yes |
| Claims ratio report | `GET` | `/api/v1/reports/claims-ratio` | — | `List<CategoryClaimsRatioResponse>` (JSON/XML) | `200` | Yes / Yes |
