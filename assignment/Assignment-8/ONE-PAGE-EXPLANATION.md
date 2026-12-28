# One-Page Summary — Assignment 8: Backend Testing and Code Quality

## Implemented Stack & Architecture
- **Stack:** Java 21, Spring Boot `3.3.4` (Web, Spring Data JPA, Validation, H2, Spring Boot Test), JUnit 5, Mockito, MockMvc, JaCoCo `0.8.13`, PMD `7.3.0`, SpotBugs `4.8.6`.
- **Application Flow:** `StudentController` (`/api/v1/students`) -> `StudentRecordService` -> `GradeCalculator` + `StudentRepository` (`StudentEntity`), with `GlobalExceptionHandler` returning RFC 7807 `ProblemDetail`.

## Requirement-to-Artifact Mapping
1. **JUnit 5 Unit Tests:** `GradeCalculatorUnitTest` tests `calculateGrade(int)` and `isPassing(int)` logic plus band threshold constants.
2. **Parameterized Boundary Tests:** `@ParameterizedTest` + `@CsvSource` tests exact boundaries `0` (`FAIL`), `49` (`FAIL`), `50` (`PASS`), `74` (`PASS`), `75` (`DISTINCTION`), `100` (`DISTINCTION`), and `@ValueSource` tests invalid marks `-1, -50, 101, 200`.
3. **Mockito Repository Verification:** `StudentRecordServiceMockitoTest` mocks `StudentRepository`, verifies `ArgumentCaptor<StudentEntity>` state on save/update, and asserts `verify(studentRepository, never()).save(...)` / `deleteById(...)` on error paths.
4. **MockMvc Integration Test:** `StudentApiIntegrationTest` boots `@SpringBootTest` + `@AutoConfigureMockMvc` and verifies `POST` (`201`, `400`, `409`), `GET` (`200`, `404`), `PATCH` (`200`), and `DELETE` (`204`).
5. **Code Coverage (JaCoCo `0.8.13`):** **19/19 tests passing** (`0` failures, `0` skipped); **92.4% instructions**, **100% branches (20/20)**, **90.6% lines (116/128)**, with `100%` line coverage on `GradeCalculator`, `StudentRecordService`, and `StudentController`. Report explains why coverage proves execution reachability rather than assertion completeness or runtime SQL behavior.
6. **Code-Quality Scan & Severity Triage:** PMD `7.3.0` reported **0 violations**; SpotBugs `4.8.6` reported **1 Priority 2 (Medium)** finding (`EI_EXPOSE_REP2` on Spring constructor injection in `StudentController`), triaged as an expected Spring DI pattern with **0** Critical/High findings.
