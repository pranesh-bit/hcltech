# Error Response Samples — Day 30 (RFC 7807 `ProblemDetail`)

## 1. `400 Bad Request` — `@Valid` + Custom `@ValidIsbn` Failure
```json
{
  "type": "https://books.api/errors/validation",
  "title": "Validation Error",
  "status": 400,
  "detail": "Validation failed for request payload",
  "instance": "/api/v1/books",
  "timestamp": "2026-12-19T17:30:00Z",
  "errors": [
    { "field": "isbn", "message": "ISBN must be a valid ISBN-10 or ISBN-13 format (e.g. 978-0134685991)" },
    { "field": "title", "message": "Title must be 2-150 characters" },
    { "field": "publisherEmail", "message": "Publisher email must be valid" },
    { "field": "price", "message": "Price must be greater than zero" }
  ]
}
```

## 2. `404 Not Found` — Missing Book Resource
```json
{
  "type": "https://books.api/errors/not-found",
  "title": "Book Not Found",
  "status": 404,
  "detail": "Book not found with id: 999",
  "instance": "/api/v1/books/999",
  "timestamp": "2026-12-19T17:30:02Z"
}
```

## 3. `409 Conflict` — Duplicate ISBN
```json
{
  "type": "https://books.api/errors/conflict",
  "title": "Duplicate Resource",
  "status": 409,
  "detail": "ISBN already exists: 978-0134685991",
  "instance": "/api/v1/books",
  "timestamp": "2026-12-19T17:30:05Z"
}
```
