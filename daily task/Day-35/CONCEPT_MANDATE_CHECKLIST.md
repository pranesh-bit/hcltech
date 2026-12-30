# Concept Mandate Verification (Rows 5–6) — Insurance Service 1

| Mandate Area | Requirement | Verified Implementation in `project/` | Status |
|---|---|---|---|
| **Module 5 — SQL** | 3NF schema, PK/FK/UNIQUE/CHECK constraints, reporting views, indexes, transactions (`COMMIT`/`ROLLBACK`) | `project/sql/schema.sql`, `seed.sql`, `queries.sql`, `reports.sql`, `constraints_views_indexes.sql`, `transactions.sql` (verified via `SqlSchemaAndReportsTest`) | Pass |
| **Module 6 — Spring Core** | Constructor DI only, bean scopes (`@Scope("prototype")` + `@PostConstruct`/`@PreDestroy`), profiles (`dev`/`prod`/`test`) | `InsuranceBeanConfig` (`LifecycleRegistry`, `ReferenceTokenGenerator`), `application.yml`, `application-prod.yml`, `application-test.yml` | Pass |
| **Module 6 — REST Design** | Plural nouns `/api/v1/...`, HTTP verbs (`GET`/`POST`/`PUT`/`PATCH`/`DELETE`), `201 + Location`, `204`, `Page<T>` pagination, JSON/XML content negotiation | `CustomerController`, `ProductController`, `QuoteAndPolicyController` | Pass |
| **Module 6 — Validation & Errors** | `@Valid`, Jakarta Bean Validation, custom validator, `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` (`400`/`404`/`409`/`422`) | `@ValidPolicyNumber` + `GlobalExceptionHandler` | Pass |
| **Module 6 — OpenAPI / Swagger** | Springdoc OpenAPI UI at `/swagger-ui/index.html` and exported spec | `@Operation`, `@ApiResponse`, `@Schema` examples + `project/docs/openapi.json` | Pass |
| **Module 6 — Spring Data JPA** | Derived queries, fetch joins (`N+1` avoided), `Pageable`, `@Transactional` multi-step flows | `CustomerJpaRepository`, `ProductJpaRepository`, `QuoteJpaRepository`, `PolicyJpaRepository`, `PolicyLifecycleJpaService` | Pass |
