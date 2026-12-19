# Day 30 — Validation & Error Handling

## 1. Objective
Add strict input validation and centralized RFC 7807 `ProblemDetail` error handling to the Books API:
- Standard Bean Validation constraints (`@NotBlank`, `@Email`, `@Size`, `@Positive`, `@Min`, `@Max`)
- Custom **`@ValidIsbn`** constraint + `IsbnValidator` validating ISBN-10 / ISBN-13 formats
- `@RestControllerAdvice` (`GlobalExceptionHandler`) returning `400`, `404`, `409`, `500` `ProblemDetail` responses (never returning `500` on invalid input)

## 2. Deliverables
- [`ValidIsbn.java`](./src/main/java/com/hcl/day30/validation/ValidIsbn.java) & [`IsbnValidator.java`](./src/main/java/com/hcl/day30/validation/IsbnValidator.java)
- [`GlobalExceptionHandler.java`](./src/main/java/com/hcl/day30/exception/GlobalExceptionHandler.java)
- [`ERROR_RESPONSE_SAMPLES.md`](./ERROR_RESPONSE_SAMPLES.md)
- [`Day30ValidationTest.java`](./src/test/java/com/hcl/day30/Day30ValidationTest.java)
- **Project Mapping:** [`project/`](../../project/README.md) validates every request DTO, implements custom `@ValidPolicyNumber` (`PolicyNumberValidator.java`), and handles all exceptions via `GlobalExceptionHandler` returning RFC 7807 `ProblemDetail` (`400` validation & bad enum/JSON, `404`, `409`, `422`, `500`).

## 3. Run & Test
```powershell
mvn clean test
```
