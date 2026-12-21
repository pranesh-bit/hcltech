# Assignment 7 — Spring Security and JWT

A stateless Spring Boot 3.3.4 + Spring Security 6 application implementing JWT authentication (`jjwt` 0.12.6) and role-based authorization for **`STUDENT`** and **`ADMIN`** roles.

## Test Credentials Only
| Username | Password | Roles |
|---|---|---|
| `student` | `student123` | `ROLE_STUDENT` |
| `admin` | `admin123` | `ROLE_ADMIN` |

## Endpoints
| Method | Endpoint | Access Rule | Expected Status |
|---|---|---|---|
| `GET` | `/api/public/health` | Public (`permitAll`) | `200 OK` |
| `POST` | `/api/auth/login` | Public (`permitAll`) | `200 OK` / `401` |
| `GET` | `/api/student/profile` | `STUDENT` or `ADMIN` | `200 OK` / `401` |
| `GET` | `/api/student/grades` | `STUDENT` or `ADMIN` | `200 OK` / `401` |
| `GET` | `/api/admin/audit` | `ADMIN` only | `200 OK` / `403` / `401` |
| `POST` | `/api/admin/students` | `ADMIN` only | `201 Created` / `403` / `401` |

## Deliverables
- [Security Flow Diagram, JWT Theory & Sample Config Review](./SECURITY_FLOW_AND_REVIEW.md)
- [Security Review Checklist & Architecture Summary](./ONE-PAGE-EXPLANATION.md)
- [SecurityConfig](./src/main/java/com/hcl/assignment7/security/SecurityConfig.java), [JwtService](./src/main/java/com/hcl/assignment7/security/JwtService.java), [JwtAuthenticationFilter](./src/main/java/com/hcl/assignment7/security/JwtAuthenticationFilter.java)
- [Integration Tests](./src/test/java/com/hcl/assignment7/SecurityJwtIntegrationTest.java) & [Endpoint Test Evidence](./sample-output.txt)

## Run & Verify
```powershell
mvn clean test
```
