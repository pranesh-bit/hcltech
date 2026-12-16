# Assignment 6 — OpenAPI / REST API Documentation

**Base URL:** `http://localhost:8085`  
**Swagger UI:** `http://localhost:8085/swagger-ui/index.html`  
**OpenAPI 3.0 Spec:** `http://localhost:8085/v3/api-docs`

---

## Endpoints Summary

| Method | Endpoint | Description | Request Body / Params | Status Codes |
|---|---|---|---|---|
| `GET` | `/api/v1/students` | List students (paginated, optional `department` filter) | `?department=&page=0&size=10` | `200 OK` |
| `GET` | `/api/v1/students/{id}` | Get student by ID | Path: `id` | `200 OK`, `404 Not Found` |
| `POST` | `/api/v1/students` | Create a new student record | `CreateStudentRequest` JSON | `201 Created`, `400`, `409` |
| `PUT` | `/api/v1/students/{id}` | Replace an existing student record | Path: `id`, `CreateStudentRequest` JSON | `200 OK`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/students/{id}` | Partially update student fields | Path: `id`, `PatchStudentRequest` JSON | `200 OK`, `400`, `404`, `409` |
| `DELETE` | `/api/v1/students/{id}` | Delete student by ID | Path: `id` | `204 No Content`, `404 Not Found` |

---

## Sample Request & Response Formats

### `POST /api/v1/students` (Request)
```json
{
  "rollNumber": "CSE2026-004",
  "fullName": "Divya Krishnan",
  "email": "divya.k@college.edu",
  "department": "CSE",
  "semester": 6,
  "cgpa": 8.95
}
```

### `201 Created` (Response)
```json
{
  "id": 4,
  "rollNumber": "CSE2026-004",
  "fullName": "Divya Krishnan",
  "email": "divya.k@college.edu",
  "department": "CSE",
  "semester": 6,
  "cgpa": 8.95,
  "active": true,
  "createdAt": "2026-12-17T09:10:00"
}
```

### `400 Bad Request` (`@Valid` Error Response)
```json
{
  "type": "https://api.college.edu/errors/validation",
  "title": "Validation Error",
  "status": 400,
  "detail": "Bean validation failed for request body",
  "instance": "/api/v1/students",
  "timestamp": "2026-12-17T09:10:05Z",
  "errors": [
    { "field": "email", "message": "Email must be valid" }
  ]
}
```
