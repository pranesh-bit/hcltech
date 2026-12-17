# Day 28 — RESTful API Development (Part 1: Books API)

## 1. Objective
Build an in-memory Spring Boot REST API demonstrating:
- `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`
- `@PathVariable`, `@RequestParam`, `@RequestBody`, and `ResponseEntity.created(location)` returning `201 Created` + `Location` header
- `204 No Content` on `DELETE`
- Separate internal model (`Book`) vs Java `record` DTOs (`CreateBookRequest`, `PatchBookRequest`, `BookResponse`) with mapping inside `BookService`

## 2. Deliverables
- **In-Memory Books API:** [`BookController.java`](./src/main/java/com/hcl/day28/controller/BookController.java), [`BookService.java`](./src/main/java/com/hcl/day28/service/BookService.java), [`BookDtos.java`](./src/main/java/com/hcl/day28/dto/BookDtos.java), [`Book.java`](./src/main/java/com/hcl/day28/model/Book.java)
- **Postman Collection:** [`Books_API_Day28.postman_collection.json`](./postman/Books_API_Day28.postman_collection.json)
- **Automated Tests:** [`BookControllerTest.java`](./src/test/java/com/hcl/day28/BookControllerTest.java)
- **Project Mapping:** Our Insurance MVP in [`project/`](../../project/README.md) implements full controllers & `record` DTOs across all six modules (`ProductController`/`ProductDtos`, `CustomerController`/`CustomerDtos`, `QuoteAndPolicyController`/`PolicyDtos`, `ClaimController`/`ClaimDtos`, `SettlementController`).

## 3. Run & Test
```powershell
mvn clean test
mvn spring-boot:run
```
