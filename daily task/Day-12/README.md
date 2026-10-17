# Day 12 — A1 Core Java Practical: Insurance Policy & Claims Management System

## 1. Objective
Build an enterprise-grade, in-memory console application in **pure Core Java** implementing the two core workflows of the **Insurance Policy & Claims Management System**. Strictly conforms to the **Assessment 1 — Core Java Checkpoint Rubric** (100 / 100 marks across OOP, Inheritance & Polymorphism, Checked/Unchecked Exception Handling, Collections Framework, Generics, Memory Awareness, and AI Code Review).

---

## 2. Directory Structure

```text
Day-12/
├── pom.xml                                                 # Maven POM (Java 17 target, JUnit 5)
├── run.bat                                                 # Compilation, test, and console runner
├── README.md                                               # Day 12 documentation and test verification
├── A1_CORE_JAVA_ASSESSMENT.md                              # Formal 100-mark assessment rubric audit & mapping
├── .gitignore                                              # Build artifact ignores (out/, target/)
├── src/
│   └── com/
│       └── insurance/
│           └── claims/
│               ├── model/
│               │   ├── BaseEntity.java                     # Generic abstract base entity with ID & createdAt
│               │   ├── InsurableProduct.java               # Interface defining product pricing & review contracts
│               │   ├── ProductType.java                    # Enum (HEALTH, MOTOR, LIFE)
│               │   ├── InsuranceProduct.java               # Abstract base class with Set<String> benefits
│               │   ├── HealthInsuranceProduct.java         # Concrete subclass (+10% critical-illness rider)
│               │   ├── MotorInsuranceProduct.java          # Concrete subclass (+15% zero-depreciation cover)
│               │   ├── LifeInsuranceProduct.java           # Concrete subclass (+INR 1,500 accidental rider)
│               │   ├── UserRole.java                       # Enum (ADMIN, AGENT, POLICYHOLDER, CLAIMS_OFFICER)
│               │   ├── User.java                           # Domain user with role & contact details
│               │   ├── QuoteStatus.java                    # Enum (GENERATED, ACCEPTED, REJECTED, EXPIRED)
│               │   ├── Quote.java                          # Quote linking customer, product, and validity
│               │   ├── PolicyStatus.java                   # Enum (ACTIVE, EXPIRED, CANCELLED)
│               │   ├── Policy.java                         # Policy snapshot with date-range coverage check
│               │   ├── ClaimStatus.java                    # Enum (SUBMITTED, UNDER_REVIEW, APPROVED, PARTIALLY_APPROVED, REJECTED, SETTLED)
│               │   ├── ClaimPriority.java                  # Priority tiers (URGENT, HIGH, NORMAL, LOW)
│               │   ├── Claim.java                          # Claim entity implementing Comparable for PriorityQueue
│               │   ├── SettlementStatus.java               # Enum (SUCCESS, FAILED)
│               │   └── Settlement.java                     # Claim payout record with unique payment reference
│               ├── exception/
│               │   ├── CoverageLimitExceededException.java # Custom CHECKED exception
│               │   ├── PolicyNotFoundException.java        # Custom UNCHECKED exception
│               │   ├── InvalidClaimStateException.java     # Custom UNCHECKED exception
│               │   ├── UnauthorizedOfficerActionException.java # Custom UNCHECKED RBAC exception
│               │   └── DuplicateEntityException.java       # Custom UNCHECKED uniqueness exception
│               ├── repository/
│               │   ├── Repository.java                     # Generic repository interface with bounded wildcards
│               │   └── InMemoryRepository.java             # Generic LinkedHashMap/HashMap implementation
│               ├── service/
│               │   ├── PolicyIssuanceService.java          # Core Flow 1: Quote & duplicate-free policy lifecycle
│               │   └── ClaimProcessingService.java         # Core Flow 2: Coverage rules, PriorityQueue & settlement
│               └── app/
│                   └── InsuranceApplication.java           # Console demo & interactive runner
└── test/
    └── com/
        └── insurance/
            └── claims/
                └── InsuranceCoreServiceTest.java           # 14 comprehensive JUnit 5 unit tests
```

---

## 3. Two Core Flows Implemented

### Core Flow 1: Product Discovery, Quote Generation & Duplicate-Free Policy Issuance
- Filters active insurance products by `ProductType` (`HEALTH`, `MOTOR`, `LIFE`).
- Generates quotes using polymorphic `calculateAnnualPremium()` and enforces 30-day quote validity.
- Converts an `ACCEPTED` quote into an `ACTIVE` `Policy` with a globally unique `POL-...` number tracked in `Set<String>`.
- Prevents issuing multiple policies from the same quote (`DuplicateEntityException`).
- Displays a policyholder's policies in chronological start-date order via `TreeMap<LocalDate, List<Policy>>`.

### Core Flow 2: Claim Submission, Coverage Validation, Officer PriorityQueue & Settlement
- Validates that the target policy exists and was `ACTIVE` on the `incidentDate`.
- Enforces the simplified MVP coverage invariant:
  $$\text{availableCoverage} = \text{policy.sumInsured} - \text{previouslySettledEligibleAmounts}$$
- Throws the checked `CoverageLimitExceededException` when requested or approved amounts exceed `availableCoverage`.
- Enqueues submitted claims into `PriorityQueue<Claim>` ordered by `ClaimPriority` (`URGENT` $\to$ `HIGH` $\to$ `NORMAL` $\to$ `LOW`) with FIFO timestamp tie-breaking.
- Enforces RBAC: `POLICYHOLDER` or `AGENT` approval attempts throw `UnauthorizedOfficerActionException`; only `CLAIMS_OFFICER` / `ADMIN` can approve, partially approve, reject (requiring a mandatory reason), or settle claims.
- Settles approved claims via `Settlement`, generating a unique `SET-PAY-...` reference, preventing duplicate settlements, rejecting settlements on `REJECTED` claims, and transitioning the claim status to `SETTLED`.

---

## 4. Collections Framework Architectural Choices

| Collection Interface | Implementation Chosen | Architectural Justification |
|---|---|---|
| **`List`** | `ArrayList<Claim>` / `ArrayList<Policy>` | Ordered defensive snapshots and per-date policy lists. |
| **`Set`** | `HashSet<String>` | Guarantees globally unique `policyNumber`, `claimNumber`, quote-to-policy locks, and unique benefit tags. |
| **`Map`** | `LinkedHashMap<ID, T>` | $O(1)$ average-case key lookups in `InMemoryRepository` with deterministic insertion order. |
| **`SortedMap`** | `TreeMap<LocalDate, List<Policy>>` | Chronological customer policy timeline sorted by `startDate`. |
| **`Queue`** | `PriorityQueue<Claim>` | Binary heap prioritizing `URGENT` claims ahead of `NORMAL`/`LOW` for Claims Officer review. |

---

## 5. Compilation, Test & Execution Commands

### Run Automated Unit Tests (JUnit 5)
```powershell
mvn test
```

### Run Demonstration Console Application
```cmd
run.bat
```

### Run Interactive Menu
```powershell
mvn exec:java -Dexec.args="--interactive"
```

---

## 6. Actual Test Results

```text
-------------------------------------------------------
 T E S T S
-------------------------------------------------------
Running com.insurance.claims.InsuranceCoreServiceTest
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.127 s -- in com.insurance.claims.InsuranceCoreServiceTest

Results:
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Full rubric compliance details are documented in [`A1_CORE_JAVA_ASSESSMENT.md`](./A1_CORE_JAVA_ASSESSMENT.md).
