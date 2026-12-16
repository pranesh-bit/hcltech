# One-Page Architecture Explanation — Assignment 6

## Layered Responsibility Separation
1. **Controller Layer (`StudentController`):** Handles HTTP routing (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) under `/api/v1/students`, binds path/query variables, triggers Jakarta `@Valid` on incoming DTOs, and returns proper status codes (`200`, `201` + `Location`, `204`).
2. **Service Layer (`StudentService`):** Uses constructor injection (`StudentRepository`) and `@Transactional` boundaries to enforce uniqueness (`rollNumber` and `email`), apply partial updates cleanly, and convert between `Student` entities and `StudentResponse` DTOs.
3. **Repository Layer (`StudentRepository`):** Extends `JpaRepository<Student, Long>` with derived query methods (`existsByRollNumberIgnoreCase`, `existsByEmailIgnoreCase`, `findByDepartmentIgnoreCase`) and built-in `Pageable` support.
4. **Entity Layer (`Student`):** Maps the `students` table using JPA annotations (`@Entity`, `@Id`, `@GeneratedValue`, `@Column(unique = true)`), never serialized directly by controllers.
5. **DTO Layer (`StudentDtos`):** Immutable Java records (`CreateStudentRequest`, `PatchStudentRequest`, `StudentResponse`) holding Bean Validation annotations (`@NotBlank`, `@Email`, `@Min`/`@Max`, `@DecimalMin`/`@DecimalMax`) and OpenAPI `@Schema` examples.
6. **Centralized Error Handling (`GlobalExceptionHandler`):** Uses `@ControllerAdvice` to convert `MethodArgumentNotValidException` (`400`), `StudentNotFoundException` (`404`), `DuplicateStudentException` (`409`), and unexpected errors (`500`) into consistent RFC 7807 `ProblemDetail` JSON.
7. **API Documentation (`StudentConfig` + Springdoc OpenAPI):** Automatically publishes `/v3/api-docs` and interactive Swagger UI at `/swagger-ui/index.html`.
