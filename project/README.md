# Insurance Policy & Claims Management System

A robust, enterprise-grade Java web application for comprehensive insurance operations: insurance product catalog management, transparent quote calculations, policy issuance, premium installment schedules, multi-stage claims workflow state machine, claims officer assessment, coverage verification, and executive management reporting.

---

## 📌 Project Architecture & Domain Modules

The platform is designed around a modular monolithic architecture with clean separation of concerns:

| Module | Core Responsibilities | Target Service Layer |
| :--- | :--- | :--- |
| **M1. Authentication & Users** | User authentication, JWT tokens, RBAC (Admin, Agent, Claims Officer, Policyholder) | `auth-service` |
| **M2. Product Catalog & Quotes** | Insurance products (Health, Motor, Life), pricing rules, and itemized quotes | `policy-service` |
| **M3. Policy Management** | Quote conversion, policy issuance, coverage snapshots, renewals | `policy-service` |
| **M4. Premiums & Payments** | Installment schedules, payment processing, simulated payment outcomes | `policy-service` |
| **M5. Claims Processing** | Claim intake, incident validation, multi-stage workflow transitions | `claim-service` |
| **M6. Document Management** | Secure document upload, verification, metadata storage, access control | `claim-service` |
| **M7. Settlement Management** | Payout authorization, financial transactions, settlement auditing | `claim-service` |
| **M8. Reports & Analytics** | Portfolio KPIs, simplified claims ratio, and category distribution | `reporting-service` |

---

## 👥 User Roles & Permissions

- **ADMIN:** Manages user role assignments, configures insurance products and coverage limits, views claims ratio analytics, and reviews audit logs.
- **AGENT:** Maintains customer profiles, generates insurance quotes with transparent demonstration formulas, and issues policies upon payment confirmation.
- **POLICYHOLDER:** Browses products, views issued policies and installment schedules, submits claims with incident details and documents, and tracks claim status.
- **CLAIMS_OFFICER:** Verifies submitted claims, assesses eligible amounts, checks contractual coverage limits, approves or rejects claims with mandatory reasons, and authorizes settlements.

---

## 🎯 Functional Requirements (FR1 – FR8)

- **FR1:** Admin manages insurance products across Health, Motor, and Life categories.
- **FR2:** Agent generates itemized quotes based on risk parameters and applicant inputs.
- **FR3:** System converts quotes to active policies with unique policy numbers.
- **FR4:** Policyholder views premium installment schedules and executes simulated payments.
- **FR5:** Policyholder submits insurance claims against active policies with incident documentation.
- **FR6:** Claims Officer verifies claims, assesses damages, and records decisions through valid workflow states.
- **FR7:** Policyholder tracks real-time claim status while system strictly enforces remaining sum insured limits.
- **FR8:** Admin inspects financial reports, claims summaries, and claims ratios.

---

## 🛡️ Non-Functional Requirements (NFRs)

- **NFR-1 (Reference Uniqueness):** Policy numbers (`POL-...`) and Claim references (`CLM-...`) are globally unique across the system, enforced using Java `Set` data structures and database unique constraints.
- **NFR-2 (Workflow State Integrity):** State transitions strictly adhere to the defined state machine (`SUBMITTED` → `UNDER_VERIFICATION` → `UNDER_ASSESSMENT` → `PENDING_DECISION` → `APPROVED` / `REJECTED` → `SETTLED`). Illegal transitions throw domain exceptions.
- **NFR-3 (Coverage Limit Protection):** Claim payouts cannot exceed remaining contractual sum insured coverage.
- **NFR-4 (Historical Snapshot Preservation):** Modifying catalog product rates never retroactively mutates existing issued policies.

---

## 🗓️ 20-Day Training Roadmap & Project Integration

| Day | Core Topics | Daily Hands-on Task | Project Integration |
| :---: | :--- | :--- | :--- |
| **Day 1** | Java Platform Basics (JDK, JRE, JVM) & Agile/Scrum | `PlatformInfo.java` | 8 User Stories, Story Points (44 SP), and DoD in [BACKLOG_USER_STORIES.md](docs/BACKLOG_USER_STORIES.md). |
| **Day 2** | Language Fundamentals & Git Essentials | `MonthlyUsageAnalyser.java` | `.gitignore`, project architecture, and `InsuranceConstants.java` business rules with 2D sample data arrays. |
| **Day 3** | Control Flow & Apache Maven Fundamentals | `AtmSimulator.java` | Java 21 `pom.xml`, dev/prod profiles, `exec-maven-plugin`, and console application runner. |
| **Day 4** | OOP Concepts, Encapsulation, IDE & Debugging | `BankAccount.java` | Encapsulated domain models (`Policyholder`, `InsuranceProduct`, `Policy`, `InsuranceClaim`). |
| **Day 5** | Inheritance, Polymorphism & Git Collaboration | `PaymentSystem.java` | `BaseEntity`, User role hierarchy (`Admin`, `Agent`, `ClaimsOfficer`, `Policyholder`), `InsurableProduct` & category subclasses. |
| **Day 6** | Exception Handling & AI-Assisted Debugging | `OrderProcessor.java` | Custom `com.insurance.exception` package (`CoverageLimitExceededException`, `InvalidClaimStatusTransitionException`, etc.). |
| **Day 7** | Collections Framework (Part 1 - List, Set, Queue) | `LibraryWaitlist.java` | `Set` uniqueness locks, `PriorityQueue<InsuranceClaim>` officer queue, and FR1–FR4 `PolicyIssuanceService`. |
| **Day 8** | Collections Framework (Part 2 - Map Interface & Analytics) | `TransactionFrequencyAnalyzer.java` | `LinkedHashMap` repositories, `TreeMap` chronological policy timeline, 9-state `ClaimStatus` machine, FR5–FR8 services. |
| **Day 9** | Generics, Bounded Wildcards & Repository Pattern | `InMemoryRepository.java` | Generic `Repository<T extends BaseEntity>` and `InMemoryRepository<T>` with PECS wildcards. |
| **Day 10** | JVM Memory, `StringBuilder` & Resource Safety | `HeapMemoryDemo.java` | Defensive memory hygiene, safe resource handling, and value equality across models & services. |
| **Day 11** | Prompt Engineering & Service Hardening | `StudentService.java` | Unmodifiable collection snapshots, `Objects.requireNonNull` preconditions, duplicate guards, PII email masking. |
| **Day 12** | A1 Core Java Practical (Insurance Claims & Policies) | `PolicyIssuanceService.java` & `ClaimProcessingService.java` | Full end-to-end Quote → Policy → Installment → Claim → Assessment → Settlement lifecycle. |
| **Day 13** | Functional Interfaces & Method References | `ProductFilterService.java` | `ProductCatalogFilterService` with composable `Predicate`s, `Function.andThen` pipelines, `Consumer`, `Supplier`. |
| **Day 14** | Java Streams, Collectors & Parallel Benchmark | `SalesAnalyticsService.java` | `InsuranceAnalyticsService` for FR8 KPIs (`groupingBy`, `partitioningBy`, `averagingDouble`, `joining`, claims ratio, parallel actuarial scoring). |
| **Day 15** | `java.time` & Null-Safe `Optional` Lookups | `SubscriptionCalculator.java` | `PolicyTermCalculatorService` for IST/UTC conversions, renewal grace windows, and `Optional` lookups (`orElseThrow`). |
| **Day 16** | Concurrency (`Callable`, `Future`, `CompletableFuture`) | `InsuranceAsyncWorkflowService.java` | `InsuranceAsyncWorkflowService` using `thenCombine` for parallel claim eligibility and `allOf` + `exceptionally` for bulk notifications. |
| **Day 17** | Java 9–21 Modern APIs (Records, Sealed, Switch, Text Blocks) | `ModernJavaLab.java` | `PolicySummaryRecord`, sealed `ClaimWorkflowState`, exhaustive pattern-matching `switch`, text-block notifications, immutable factory collections. |
| **Day 18** | Relational Database Modeling (1NF–3NF & ER Diagrams) | `insurance_schema_3nf.sql` | Normalized 3NF MySQL DDL in [sql/insurance_schema_3nf.sql](sql/insurance_schema_3nf.sql) and [docs/ER_DIAGRAM.md](docs/ER_DIAGRAM.md). |
| **Day 19** | SQL CRUD Operations (`CREATE`, `INSERT`, `UPDATE`, `DELETE`, `SELECT`) | `employees_departments_schema.sql` & `queries.sql` | Complete 10-table [sql/schema.sql](sql/schema.sql), [sql/seed.sql](sql/seed.sql) (≥ 20 rows per main table), and [sql/queries.sql](sql/queries.sql). |
| **Day 20** | SQL Joins & Aggregations (`JOIN`, `UNION`, `GROUP BY`, `HAVING`) | `ecommerce_schema.sql` & `joins.sql` | 5 FR-aligned business reports with `JOIN` + `GROUP BY`/`HAVING` in [sql/reports.sql](sql/reports.sql) verified against duplicate-row inflation. |

---

## 🚀 Build, Test & Execution

### Project Commands (Maven, Java 21+)
```powershell
cd project
mvn test        # Run all 16 automated JUnit 5 tests (Core Java + SQL schema/reports)
mvn exec:java   # Run integrated console platform demonstration
```

### Observed Test Results
```text
Running com.insurance.ClaimProcessingServiceTest
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
Running com.insurance.FilterAnalyticsAndModernJavaTest
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
Running com.insurance.PolicyIssuanceServiceTest
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
Running com.insurance.SqlSchemaAndReportsTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0

Results:
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
```

---

## 📂 Daily Task Execution (Standalone Labs)

Each daily hands-on task can be independently compiled and run from its respective directory:

```bash
# Day 01: Platform Info
cd "daily task/Day-01" && javac PlatformInfo.java && java PlatformInfo

# Day 02: Monthly Usage Analyser
cd "daily task/Day-02" && javac MonthlyUsageAnalyser.java && java MonthlyUsageAnalyser

# Day 03: ATM Simulator
cd "daily task/Day-03" && javac AtmSimulator.java && java AtmSimulator

# Day 04: Bank Account
cd "daily task/Day-04" && javac BankAccount.java && java BankAccount

# Day 05: Payment System
cd "daily task/Day-05" && javac PaymentSystem.java && java PaymentSystem

# Day 06: Order Processor
cd "daily task/Day-06" && javac OrderProcessor.java && java OrderProcessor

# Day 07: Library Waitlist
cd "daily task/Day-07" && javac LibraryWaitlist.java && java LibraryWaitlist

# Day 08: Transaction Frequency Analyzer
cd "daily task/Day-08" && javac TransactionFrequencyAnalyzer.java && java TransactionFrequencyAnalyzer
```
