# Insurance Policy & Claims Management System (JFS-22)

An enterprise Java & Spring Boot REST platform implementing **only Modules 1–6** of the training curriculum for comprehensive insurance operations: product catalog management, itemized quotes (18% GST), policy issuance, installment schedules, multi-stage claim workflow state machine, coverage limit protection, settlements, SQL 3NF reporting, and OpenAPI 3.0 REST APIs.

---

## 📌 Implemented Curriculum Scope (Modules 1 – 6)

| Module | Topics Implemented in `project/` | Key Project Artifacts |
|---|---|---|
| **1. Core Java Fundamentals** | JVM/JDK, constants/arrays, control flow, OOP & encapsulation, inheritance/polymorphism, checked/unchecked exceptions, `List`/`Set`/`Map`/`TreeMap`/`PriorityQueue`, generics & wildcards, memory hygiene | `InsuranceConstants`, `BaseEntity`, `User` hierarchy, `InsurableProduct` hierarchy, `Policy`, `InsuranceClaim`, `ClaimStatus`, `com.insurance.exception.*`, `Repository<T>` / `InMemoryRepository<T>`, `PolicyIssuanceService`, `ClaimProcessingService` |
| **2. Modern Java (8–21)** | Functional interfaces (`Predicate`, `Function`, `Consumer`, `Supplier`), method references, Streams & `Collectors`, `Optional`, `java.time` (IST/UTC), `CompletableFuture`, `record`, `sealed interface`, pattern-matching `switch`, text blocks, `List.of`/`Set.of`/`Map.of` | `ProductCatalogFilterService`, `InsuranceAnalyticsService`, `PolicyTermCalculatorService`, `InsuranceAsyncWorkflowService`, `PolicySummaryRecord`, `ClaimWorkflowState`, `InsuranceModernApiService` |
| **3. Version Control – Git** | `.gitignore`, conventional commits, branching & conflict-free repository hygiene | `.gitignore`, clean commit history on `main` |
| **4. Build Tools, IDE & Debugging** | Apache Maven POM, compiler `--release 21`, dependency scopes, `dev`/`prod` Maven & Spring profiles, stack-trace & AI review discipline | `pom.xml`, `application-dev.yml`, `application-prod.yml`, `docs/AI_USAGE.md` |
| **5. SQL & Database** | 3NF ER model, DDL/DML CRUD (`≥ 20` rows per main table), `JOIN` (`INNER`, `LEFT`, `RIGHT`, `UNION`) + `GROUP BY`/`HAVING` 5 business reports, `CHECK`/FK cascading constraints, composite indexes, reporting views, ACID `START TRANSACTION`/`COMMIT`/`ROLLBACK` | `docs/ER_DIAGRAM.md`, `sql/schema.sql`, `sql/seed.sql`, `sql/queries.sql`, `sql/reports.sql`, `sql/constraints_views_indexes.sql`, `sql/transactions.sql` |
| **6. Spring Boot & REST API Development** | Spring Core IoC, constructor DI, `@Configuration`/`@Bean`, `@Scope("prototype")`, `@PostConstruct`/`@PreDestroy`, Spring Boot YAML profiles, REST verbs (`GET`/`POST`/`PUT`/`PATCH`/`DELETE`), status codes (`201`+`Location`, `200`, `204`, `400`, `404`, `409`, `422`), content negotiation (JSON/XML), `@Valid` + custom `@ValidPolicyNumber`, `@RestControllerAdvice` + RFC 7807 `ProblemDetail`, OpenAPI 3.0 / Swagger UI, Spring Data JPA (`@Entity`, `JpaRepository`, `JOIN FETCH`, `Pageable`, `@Transactional`, `@Version`) | `InsurancePlatformApplication`, `InsuranceBeanConfig`, `com.insurance.jpa.*`, `com.insurance.api.*`, `src/main/resources/application*.yml` |

---

## 🚀 Build, Run & Test

### Run All Unit, SQL & Spring Boot Integration Tests
```powershell
cd project
mvn clean test
```

### Run the Spring Boot REST API (`dev` profile with H2 MySQL-mode DB)
```powershell
cd project
mvn spring-boot:run
```
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI 3.0 JSON:** `http://localhost:8080/v3/api-docs`
- **Core REST Endpoints:**
  - `GET/POST/PUT/PATCH/DELETE /api/v1/products`
  - `GET/POST /api/v1/customers` & `GET /api/v1/customers/{id}/policies`
  - `POST /api/v1/quotes` & `POST /api/v1/quotes/{quoteCode}/accept`
  - `POST /api/v1/policies` & `GET /api/v1/policies/{policyNumber}/installments`
  - `GET/POST /api/v1/claims`, `PATCH /api/v1/claims/{claimNumber}/stage`, `POST /api/v1/claims/{claimNumber}/approve|reject|settle`
  - `GET /api/v1/reports/claims-ratio`

### Run the Standalone Core Java Console Demo
```powershell
cd project
mvn test-compile exec:java -Dexec.mainClass=com.insurance.app.InsuranceSystemApplication
```
