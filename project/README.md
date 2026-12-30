# Insurance Policy & Claims Management System – Backend MVP

A beginner-friendly **Modular Monolith** Spring Boot backend implementing **Modules 1–8** across the six core modules of an Insurance Policy & Claims Management System, secured with **Spring Security + Stateless JWT** and verified with **JUnit 5, Mockito, MockMvc, Testcontainers, and JaCoCo**:

1. **Authentication & RBAC** (`ADMIN`, `CLAIMS_OFFICER`, `POLICYHOLDER`)
2. **Customer Management**
3. **Insurance Product Management**
4. **Quote Management**
5. **Policy Management**
6. **Claims Management**
7. **Settlement Management**

---

## Technology Stack

- **Java:** 21
- **Framework:** Spring Boot 3.3.4 (`web`, `data-jpa`, `validation`, `security`)
- **Security:** Spring Security 6, BCrypt password hashing, HMAC-SHA256 JWT (`jjwt` 0.12.6), JPA-persisted refresh token rotation
- **Build & Quality:** Apache Maven, JUnit 5, Mockito, MockMvc, Testcontainers (MySQL), JaCoCo, SonarQube (`sonar-project.properties`)
- **Database:** MySQL (`insurance_management`) for local development, H2 (`test` profile) for automated tests
- **API Documentation:** Springdoc OpenAPI / Swagger UI (`springdoc-openapi-starter-webmvc-ui` 2.6.0) with `BearerAuth` JWT support

---

## Architecture

The application runs as **one Spring Boot monolith connected to one MySQL database** using a standard layered architecture inside each module:

```text
REST Controller (@RestController, DTOs, @Valid)
       ↓
Service Layer (@Service, @Transactional, Business Rules)
       ↓
Repository Layer (Spring Data JpaRepository)
       ↓
MySQL Database (insurance_management)
```

### Package Overview

- `com.insurance.InsurancePlatformApplication` — Spring Boot application entry point.
- `com.insurance.api.controller` — REST controllers (`CustomerController`, `ProductController`, `QuoteAndPolicyController`, `ClaimController`, `SettlementController`, `ReportController`).
- `com.insurance.api.dto` — Request and response Java records (`CustomerDtos`, `ProductDtos`, `PolicyDtos`, `ClaimDtos`). Entities are never returned directly from controllers.
- `com.insurance.api.exception` — `GlobalExceptionHandler` (`@RestControllerAdvice` returning consistent RFC 7807 `ProblemDetail` JSON).
- `com.insurance.jpa.entity` — JPA entities (`CustomerEntity`, `ProductEntity`, `QuoteEntity`, `PolicyEntity`, `ClaimEntity`, `SettlementEntity`).
- `com.insurance.jpa.repository` — Spring Data JPA repositories.
- `com.insurance.jpa.service` — `ProductCatalogJpaService`, `PremiumCalculator`, `PolicyLifecycleJpaService`, `ClaimWorkflowJpaService`.
- `com.insurance.config` — `InsuranceBeanConfig`, `OpenApiConfig`, and `ProductDataInitializer` (`CommandLineRunner` seeding 3 starter products only if `products` is empty).
- `com.insurance.model`, `com.insurance.service`, `com.insurance.app` — Standalone Core Java OOP console reference kept for learning alongside the JPA backend.

---

## Key Business Rules Implemented

- **Customer:** Mandatory `fullName`, valid unique `email`, `phone`, optional `address`. Deleting a customer with existing quotes or policies is blocked.
- **Product:** Types `HEALTH`, `MOTOR`, `LIFE`; `basePremium > 0` and `coverageLimit > 0`; `DELETE` soft-deactivates products (`active = false`) instead of physically deleting referenced rows; inactive products cannot be quoted.
- **Quote:** Accepts `customerId`, `productCode`, `requestedSumInsured`. Validates `0 < requestedSumInsured <= coverageLimit`, computes `quotedPremium = basePremium * (requestedSumInsured / coverageLimit)` using `BigDecimal`, sets 30-day validity (`GENERATED -> ACCEPTED` / `EXPIRED`).
- **Policy:** `@Transactional` issuance from an `ACCEPTED`, non-expired quote only (at most 1 policy per quote). Copies `requestedSumInsured` and `quotedPremium` from the quote, generates unique `policyNumber`, defaults to 1-year coverage (`startDate` to `startDate + 1 year`), simulates payment immediately, and supports cancellation.
- **Claim:** Submitted against an `ACTIVE` policy within `[startDate, endDate]`, `claimAmount > 0`, and `claimAmount <= remainingCoverage` (`sumInsured - total approved/settled claims`). Follows the state machine:
  ```text
  SUBMITTED -> UNDER_REVIEW -> APPROVED / REJECTED -> SETTLED
  ```
  Approving deducts `approvedAmount` from remaining coverage; rejecting requires a mandatory reason.
- **Settlement:** `@Transactional` payout allowed only once for `APPROVED` claims; records `amountPaid = approvedAmount`, `paymentDate`, `paymentReference`, `status = COMPLETED`, and updates the claim status to `SETTLED`.

---

## MySQL Database Setup

1. Ensure MySQL Server is running locally on port `3306`.
2. Create the database in MySQL Workbench or the `mysql` CLI:

```sql
CREATE DATABASE IF NOT EXISTS insurance_management;
```

3. Set environment variables for your MySQL credentials (do not hardcode credentials into source files):

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

Hibernate uses `spring.jpa.hibernate.ddl-auto=update` in `src/main/resources/application.yml` so tables (`customers`, `products`, `quotes`, `policies`, `claims`, `settlements`) are created and preserved across restarts.

---

## Running & Testing the Application

### Run Automated Tests (uses in-memory H2 `test` profile)

```powershell
cd project
mvn clean test
```

### Run the Spring Boot Backend (connects to MySQL `insurance_management`)

```powershell
cd project
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

### Swagger UI & OpenAPI URLs

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI 3.0 JSON:** `http://localhost:8080/v3/api-docs`

---

## Main API Endpoints

- **Authentication & JWT (Public):**
  - `POST /api/v1/auth/register`
  - `POST /api/v1/auth/login` (Test accounts seeded at startup: `admin`/`admin123`, `officer`/`officer123`, `customer`/`customer123`)
  - `POST /api/v1/auth/refresh` (rotates refresh token)
  - `POST /api/v1/auth/logout` (revokes refresh token)
  - `GET /api/v1/auth/me` (requires Bearer JWT)
- **Customers:**
  - `POST /api/v1/customers`
  - `GET /api/v1/customers`
  - `GET /api/v1/customers/{customerId}`
  - `PUT /api/v1/customers/{customerId}`
  - `DELETE /api/v1/customers/{customerId}`
  - `GET /api/v1/customers/{customerId}/quotes`
  - `GET /api/v1/customers/{customerId}/policies`
- **Products:**
  - `POST /api/v1/products`
  - `GET /api/v1/products`
  - `GET /api/v1/products/type/{type}`
  - `GET /api/v1/products/{idOrCode}`
  - `PUT /api/v1/products/{idOrCode}`
  - `PATCH /api/v1/products/{idOrCode}`
  - `DELETE /api/v1/products/{idOrCode}`
- **Quotes & Policies:**
  - `POST /api/v1/quotes`
  - `GET /api/v1/quotes`
  - `GET /api/v1/quotes/{quoteIdOrCode}`
  - `GET /api/v1/quotes/customer/{customerId}`
  - `PATCH /api/v1/quotes/{quoteIdOrCode}/accept`
  - `POST /api/v1/policies/issue/{quoteIdOrCode}` (or `POST /api/v1/policies`)
  - `GET /api/v1/policies`
  - `GET /api/v1/policies/{policyIdOrNumber}`
  - `GET /api/v1/policies/customer/{customerId}`
  - `PATCH /api/v1/policies/{policyIdOrNumber}/cancel`
- **Claims:**
  - `POST /api/v1/claims`
  - `GET /api/v1/claims`
  - `GET /api/v1/claims/{claimIdOrNumber}`
  - `GET /api/v1/claims/policy/{policyIdOrNumber}`
  - `PATCH /api/v1/claims/{claimIdOrNumber}/review`
  - `PATCH /api/v1/claims/{claimIdOrNumber}/approve`
  - `PATCH /api/v1/claims/{claimIdOrNumber}/reject`
- **Settlements:**
  - `POST /api/v1/settlements/{claimIdOrNumber}`
  - `GET /api/v1/settlements`
  - `GET /api/v1/settlements/{settlementId}`
  - `GET /api/v1/settlements/claim/{claimIdOrNumber}`

---

## Step-by-Step Swagger UI Test Flow

1. Open `http://localhost:8080/swagger-ui/index.html`.
2. **Authenticate:** Call `POST /api/v1/auth/login` with `{"username": "admin", "password": "admin123"}`, copy `accessToken`, click **Authorize** at the top-right of Swagger UI, and paste the token.
3. **View starter products:** `GET /api/v1/products` (seeded automatically with `HLT-STD-500`, `MTR-COMP-10L`, `LIF-TERM-50L`).
4. **Register a customer:** `POST /api/v1/customers`:
   ```json
   {
     "fullName": "Aarav Sharma",
     "email": "aarav.sharma@example.com",
     "phone": "9876543210",
     "address": "42 MG Road, Bengaluru"
   }
   ```
4. **Generate a quote:** `POST /api/v1/quotes`:
   ```json
   {
     "customerId": 1,
     "productCode": "HLT-STD-500",
     "requestedSumInsured": 250000.00
   }
   ```
   *(Expected `quotedPremium`: `10000 * (250000 / 500000) = 5000.00`)*
5. **Accept the quote:** `PATCH /api/v1/quotes/{quoteCode}/accept`.
6. **Issue a policy:** `POST /api/v1/policies/issue/{quoteCode}`.
7. **Submit a claim:** `POST /api/v1/claims`:
   ```json
   {
     "policyNumber": "<POLICY_NUMBER>",
     "claimAmount": 50000.00,
     "description": "Hospitalization expenses",
     "incidentDate": "2026-12-16",
     "priority": "NORMAL"
   }
   ```
8. **Review claim (`UNDER_REVIEW`):** `PATCH /api/v1/claims/{claimNumber}/review`.
9. **Approve claim (`APPROVED`):** `PATCH /api/v1/claims/{claimNumber}/approve`:
   ```json
   {
     "approvedAmount": 45000.00,
     "reason": "Approved after standard deductible"
   }
   ```
10. **Settle claim (`COMPLETED` / `SETTLED`):** `POST /api/v1/settlements/{claimNumber}`.
11. **Verify settlement & claim status:** `GET /api/v1/settlements/claim/{claimNumber}` and `GET /api/v1/claims/{claimNumber}`.
