# Day 16 — Concurrency Essentials (`Callable`, `Future` & `CompletableFuture`)

## 1. Objective
Explore asynchronous programming in Java using **`ExecutorService` + `Callable`/`Future`** and **`CompletableFuture`** (`supplyAsync`, `thenApply`, `thenCombine`, `allOf`, `exceptionally`), compare sequential vs. concurrent execution timings on I/O-bound supplier calls, and apply `CompletableFuture` to the **Insurance Policy & Claims Management System** Concept Hook.

---

## 2. Directory Structure
```text
Day-16/
├── pom.xml
├── run.bat
├── README.md
├── .gitignore
├── src/
│   └── com/
│       └── insurance/
│           └── concurrency/
│               ├── model/
│               │   ├── SupplierQuote.java
│               │   ├── AggregationReport.java
│               │   ├── ClaimEligibilityResult.java
│               │   └── NotificationDeliveryResult.java
│               ├── service/
│               │   ├── PriceAggregator.java
│               │   └── InsuranceAsyncWorkflowService.java
│               └── app/
│                   └── ConcurrencyDemoApplication.java
└── test/
    └── com/
        └── insurance/
            └── concurrency/
                └── ConcurrencyEssentialsTest.java
```

---

## 3. Key Concepts & When to Use Async
- **Threads vs. Executors:** Managing raw `Thread` instances per request does not scale; `ExecutorService` reuses a bounded thread pool.
- **`Runnable` vs. `Callable<T>`:** `Runnable` returns `void` and cannot throw checked exceptions; `Callable<T>` returns a value `T` and yields a `Future<T>` whose `.get()` blocks until completion.
- **`CompletableFuture` Pipeline:**
  - `supplyAsync(supplier, executor)` starts non-blocking work on a dedicated pool.
  - `thenApply(...)` transforms the result asynchronously without blocking.
  - `thenCombine(...)` merges two independent async results (used for parallel policy-active + remaining-coverage verification).
  - `allOf(...)` coordinates multiple independent tasks (3 supplier calls / bulk notifications).
  - `exceptionally(...)` recovers from a single supplier/SMTP failure with a safe fallback instead of failing the entire batch.
- **When Async Helps vs. Hurts:** Async significantly speeds up **I/O-bound** waiting (network calls, external APIs, email gateways), whereas pure **CPU-bound** trivial operations gain little or incur thread-scheduling overhead.

---

## 4. Compilation, Test & Execution
```powershell
mvn test
mvn exec:java
```
Or via `run.bat` (`run.bat` / `run.bat --test`).

---

## 5. Observed Output & Verification
- **Price Aggregator Timing Comparison** (3 simulated slow suppliers: `1100 ms`, `1600 ms`, `1300 ms`):
  - `Sequential`: `4005 ms`
  - `ExecutorService + Callable`: `1603 ms`
  - `CompletableFuture.allOf`: `1608 ms`
- **Failure Handling (`exceptionally`):** When `Supplier-Beta` threw `IllegalStateException: Timeout / 503`, `PriceAggregator` recorded a fallback quote (`Fallback=true`) and selected `Supplier-Gamma (INR 1425.00)` without crashing.
- **Insurance Concept Hook (`InsuranceAsyncWorkflowService`):**
  - Parallel claim eligibility (`thenCombine` on `POL-HLT-1001`, 350 ms I/O per check) completed in `355 ms` (`ELIGIBLE: Policy active and requested amount within INR 380000.00`).
  - Bulk notifications (`allOf` + `exceptionally`) delivered valid emails and marked simulated SMTP timeout as `Queued for retry`.
- **Unit Tests (`mvn test`):** `4` tests run, `0` failures, `0` errors, `0` skipped (`ConcurrencyEssentialsTest`).
