# Assignment 6 — Student Management REST API (Spring Boot & OpenAPI)

A layered Spring Boot 3.3.4 REST API for managing student academic records with Bean Validation (`@Valid`), centralized `@ControllerAdvice` error handling, Spring Data JPA persistence, and OpenAPI 3.0 / Swagger UI documentation.

## Tech Stack
- **Java 21**, **Spring Boot 3.3.4** (`web`, `data-jpa`, `validation`)
- **H2 Database** (in-memory `student_db` so the project runs immediately without external setup)
- **Springdoc OpenAPI / Swagger UI** (`2.6.0`)
- **JUnit 5** & **MockMvc**

## Architecture Layers
`StudentController` → `StudentService` → `StudentRepository` → `Student` Entity (`students` table)
- Requests/responses strictly use Java `record` DTOs ([StudentDtos.java](./src/main/java/com/hcl/assignment6/dto/StudentDtos.java)).
- Exceptions map uniformly to RFC 7807 `ProblemDetail` JSON in [GlobalExceptionHandler.java](./src/main/java/com/hcl/assignment6/exception/GlobalExceptionHandler.java) (`@ControllerAdvice`).

## Deliverables
- [Source Code](./src/main/java/com/hcl/assignment6)
- [API Documentation](./API_DOCUMENTATION.md)
- [Architecture Explanation](./ONE-PAGE-EXPLANATION.md)
- [Endpoint Test Evidence](./sample-output.txt)

## How to Run & Test
```powershell
mvn clean test
mvn spring-boot:run
```
- **Swagger UI:** `http://localhost:8085/swagger-ui/index.html`
- **OpenAPI JSON:** `http://localhost:8085/v3/api-docs`
