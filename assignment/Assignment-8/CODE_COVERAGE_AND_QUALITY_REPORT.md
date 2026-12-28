# Code Coverage & Code-Quality Scan Report — Assignment 8

## 1. Test Execution Summary (`mvn clean test`)

| Test Suite | Scope | Tests Run | Failures | Errors | Skipped |
|---|---|---:|---:|---:|---:|
| `GradeCalculatorUnitTest` | Unit + `@ParameterizedTest` boundaries (`0, 49, 50, 74, 75, 100`) & invalid inputs (`-1, -50, 101, 200`) | 11 | 0 | 0 | 0 |
| `StudentRecordServiceMockitoTest` | `@Mock StudentRepository`, `@Captor`, `verify(..., never())` | 6 | 0 | 0 | 0 |
| `StudentApiIntegrationTest` | `@SpringBootTest` + `MockMvc` full REST CRUD & `ProblemDetail` error paths | 2 | 0 | 0 | 0 |
| **Total** | | **19** | **0** | **0** | **0** |

---

## 2. JaCoCo `0.8.13` Code Coverage Results

Generated at `target/site/jacoco/index.html` and `target/site/jacoco/jacoco.xml`:

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| **Instruction** | 463 | 501 | **92.4%** |
| **Branch** | 20 | 20 | **100.0%** |
| **Line** | 116 | 128 | **90.6%** |
| **Complexity** | 49 | 55 | **89.1%** |
| **Method** | 39 | 45 | **86.7%** |
| **Class** | 11 | 11 | **100.0%** |

### Per-Class Line Coverage Highlights
- `GradeCalculator`: `11/11` lines (`100%`)
- `StudentRecordService`: `44/44` lines (`100%`)
- `StudentController`: `14/14` lines (`100%`)
- `DuplicateStudentException`, `StudentNotFoundException`, DTO records: `100%`
- Uncovered lines (`12` total): `Assignment8Application.main()` (`2` lines), `GlobalExceptionHandler.handleIllegalArgument()` (`4` lines — guarded upstream by Bean Validation `@Min`/`@Max`), and unused JPA setters on `StudentEntity` (`6` lines).

---

## 3. What Code Coverage DOES and DOES NOT Prove

### What Code Coverage Proves
1. **Execution reachability:** Confirms which bytecode instructions, lines, methods, and decision branches were executed at least once during the test suite (`100%` of `20/20` branches in this build).
2. **Dead/untested branch detection:** Quickly highlights `if`/`else` paths, exception handlers, or fallback branches that have **zero** automated test coverage.
3. **Regression signal for newly added logic:** Prevents new business rules from merging completely unexecuted.

### What Code Coverage Does NOT Prove
1. **Absence of logic or specification bugs:** If `PASS_THRESHOLD` were mistakenly coded as `51` instead of `50` and a test only checked `60`, line/branch coverage would still read `100%`. That is why explicit **boundary parameterized tests** (`49` vs `50`, `74` vs `75`) are essential.
2. **Assertion quality:** A test calling a method without verifying return values, entity mutations, or repository side effects still registers as covered (`100%` coverage with weak assertions is a false sense of security).
3. **Mocked dependency correctness:** `StudentRecordServiceMockitoTest` covers service logic with a mocked `StudentRepository`, which does **not** prove Spring Data JPA queries, unique DB constraints, or Hibernate mappings work at runtime—only `StudentApiIntegrationTest` proves those.
4. **Concurrency, performance, and security:** Coverage metrics cannot detect race conditions, SQL N+1 bottlenecks, memory leaks, or missing authorization checks.

---

## 4. Code-Quality Scan Results & Severity Classification

### Tools Executed Locally
1. **PMD `7.3.0`** (`mvn pmd:pmd`, output `target/pmd.xml`): **0 violations** across `src/main/java`.
2. **SpotBugs `4.8.6`** (`mvn spotbugs:spotbugs`, effort `Max`, threshold `Low`, output `target/spotbugsXml.xml`): Analyzed `13` compiled classes (`238` NCSS lines across `7` packages) and reported **1 finding**:
   - **Rule / ID:** `EI_EXPOSE_REP2` (`CWE-374`, category `MALICIOUS_CODE`, SpotBugs Priority `2` / Medium)
   - **Location:** `StudentController.<init>(StudentRecordService)` (`StudentController.java:32`)
   - **Detail:** Constructor stores a reference to `StudentRecordService` directly in `this.studentRecordService`.
   - **Triage & Classification:** **Info / Acceptable False Positive in Spring DI.** Spring controllers receive stateless singleton service beans via constructor injection by design; defensive copying of a Spring-managed `@Service` would break proxy/DI wiring.
3. **SonarQube Configuration (`sonar-project.properties`):** Included so a local SonarQube instance (`http://localhost:9000`, currently offline during this run) can ingest `target/site/jacoco/jacoco.xml` directly via `mvn verify sonar:sonar`.

### Severity Classification Framework (Applied Across Scans)

| Severity Tier | Tool Mapping (SonarQube / SpotBugs / PMD) | Meaning & Action SLA | Assignment 8 Findings |
|---|---|---|---|
| **Critical / Blocker** | SpotBugs Priority 1 Security / Sonar Blocker | Exploitable vulnerability, data corruption, crash, null dereference in hot path — **block build & fix immediately**. | **0** |
| **High / Major** | SpotBugs Priority 1 Correctness / PMD P1–P2 | Likely bug, resource leak, broken equality/concurrency, swallowed exception — **fix before merge**. | **0** |
| **Medium / Minor** | SpotBugs Priority 2 (`Rank 18`) / PMD P3 | Potential maintainability or defensive-copy warning (`EI_EXPOSE_REP2` on `StudentController`) — **triage & fix or document rationale**. | **1** (`EI_EXPOSE_REP2` triaged as Spring DI false positive) |
| **Low / Info** | SpotBugs Priority 3 / PMD P4–P5 / Style | Minor stylistic convention or readability suggestion — **clean up opportunistically**. | **0** |
