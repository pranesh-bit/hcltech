# Day 31 — API Documentation (OpenAPI 3.0 & Swagger UI)

## 1. Objective
Document the Books API using `springdoc-openapi-starter-webmvc-ui`, enrich DTOs and controllers with `@Tag`, `@Operation`, `@ApiResponse`, and `@Schema(example = ...)`, and export & validate `openapi.json`.

## 2. Deliverables
- **Annotated Controller & DTOs:** [`OpenApiBookController.java`](./src/main/java/com/hcl/day31/controller/OpenApiBookController.java), [`BookDtos.java`](./src/main/java/com/hcl/day31/dto/BookDtos.java)
- **Exported & Validated OpenAPI 3.0 Spec:** [`openapi.json`](./openapi.json)
- **Validation Test:** [`Day31OpenApiTest.java`](./src/test/java/com/hcl/day31/Day31OpenApiTest.java)
- **Swagger UI URL (when running):** `http://localhost:8089/swagger-ui/index.html` (`/v3/api-docs`)
- **Project Deliverable:** Enriched `@Schema` examples & ProblemDetail error responses in [`project/`](../../project/README.md) and exported [`project/docs/openapi.json`](../../project/docs/openapi.json).

## 3. Run & Export Spec
```powershell
mvn clean test
```
