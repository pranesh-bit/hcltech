# Day 29 — RESTful API Development (Part 2: Content Negotiation, PATCH & Nested Resources)

## 1. Objective
Extend the Books API from Day 28 with:
- **Content Negotiation (`JSON` and `XML`)** via the `Accept` header using `jackson-dataformat-xml` (`produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE}`)
- **Partial Updates (`PATCH /api/v1/books/{id}`)** modifying only supplied fields while preserving existing values
- **Nested Resources (`GET /api/v1/authors/{authorId}/books`)** scoped cleanly under `/api/v1/authors`

## 2. Deliverables
- [`BookAndAuthorController.java`](./src/main/java/com/hcl/day29/controller/BookAndAuthorController.java)
- [`Books_API_Day29.postman_collection.json`](./postman/Books_API_Day29.postman_collection.json)
- [`Day29BooksPart2Test.java`](./src/test/java/com/hcl/day29/Day29BooksPart2Test.java)
- **Project Mapping:** [`project/`](../../project/README.md) already implements JSON/XML content negotiation (`ProductController`, `ReportController`), `PATCH` endpoints (`ProductController`, `QuoteAndPolicyController`, `ClaimController`), and nested resources (`/api/v1/customers/{customerId}/policies` and `/api/v1/customers/{customerId}/quotes`).

## 3. Run & Test
```powershell
mvn clean test
mvn spring-boot:run
```
