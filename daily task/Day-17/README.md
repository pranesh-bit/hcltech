# Day 17 — Java 9–21 Features & Modern APIs

## 1. Objective
Apply modern Java 9–21 language features and APIs in both the **Shape & Invoice Lab** (`ModernJavaLab.java`) and the **Insurance Policy & Claims Management System** Concept Hook:
- **Records (with compact constructor validation):** `Circle`, `Rectangle`, `Triangle`, and `PolicySummaryRecord`.
- **Sealed Interfaces with `permits`:** `Shape` and `ClaimWorkflowState` (`Submitted`, `UnderReview`, `Approved`, `PartiallyApproved`, `Rejected`, `Settled`).
- **Pattern Matching for `switch` & `instanceof`:** Exhaustive type-pattern `switch` expressions in `ShapeAndInvoiceLab.calculateArea()` and `InsuranceModernApiService.summarizeClaimState()` / `canProceedToSettlement()`.
- **Text Blocks (`"""`):** Clean multi-line invoice and claim decision notification email templates.
- **Immutable Factory Collections (`List.of`, `Set.of`, `Map.of`):** Demonstrates `UnsupportedOperationException` on mutation attempts.
- **Modern `String` Methods & `var`:** Uses `strip()`, `isBlank()`, `lines()`, `repeat()`, and idiomatic `var` for local variables.

---

## 2. Directory Structure
```text
Day-17/
├── pom.xml
├── run.bat
├── README.md
├── .gitignore
├── src/
│   └── com/
│       └── insurance/
│           └── modernjava/
│               ├── ModernJavaLab.java
│               ├── shape/
│               │   ├── Shape.java
│               │   ├── Circle.java
│               │   ├── Rectangle.java
│               │   ├── Triangle.java
│               │   └── ShapeAndInvoiceLab.java
│               └── insurance/
│                   ├── PolicySummaryRecord.java
│                   ├── ClaimWorkflowState.java
│                   └── InsuranceModernApiService.java
└── test/
    └── com/
        └── insurance/
            └── modernjava/
                └── ModernJavaLabTest.java
```

---

## 3. Compilation, Test & Execution
Requires Java 21+ (`--release 21`):
```powershell
mvn test
mvn exec:java
```
Or via `run.bat` (`run.bat` / `run.bat --test`).

---

## 4. Observed Output & Verification
- **Shape & Invoice Lab (`ModernJavaLab`):**
  - `Circle (r=5.00) -> area=78.54`
  - `Rectangle (4.00 x 6.00) -> area=24.00`
  - `Triangle (b=3.00, h=8.00) -> area=12.00`
  - `List.of("HEALTH", "MOTOR", "LIFE").add("TRAVEL")` threw `UnsupportedOperationException`.
  - `lines().map(String::strip).filter(line -> !line.isBlank())` cleaned multi-line input to `[POL-HLT-1001, POL-MOT-1002]`.
- **Insurance Concept Hook:**
  - `PolicySummaryRecord` normalized and validated policy DTO fields in a compact constructor.
  - Sealed `ClaimWorkflowState` + pattern-matching `switch` evaluated `PartiallyApproved` (`Settlement Eligible? true`) and rendered the text-block email notification.
- **Unit Tests (`mvn test`):** `4` tests run, `0` failures, `0` errors, `0` skipped (`ModernJavaLabTest`).
