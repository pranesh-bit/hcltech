# Day 27 — REST Design Principles & API Design Review

## 1. Key REST Principles Applied
- **Resources as plural nouns, never verbs** (`/api/v1/books`, not `/getBooks`).
- **Proper HTTP method semantics:**
  - `GET`: Safe & idempotent read (`200 OK` / `404 Not Found`)
  - `POST`: Non-idempotent resource creation or state workflow trigger (`201 Created` + `Location` header)
  - `PUT`: Idempotent full replacement (`200 OK`)
  - `PATCH`: Partial update or controlled state transition (`200 OK`)
  - `DELETE`: Idempotent removal / deactivation (`204 No Content`)
- **Proper status codes:** `200`, `201`, `204`, `400` (Validation), `401`/`403` (Auth), `404` (Not Found), `409` (Conflict/Duplicate), `422` (Domain Business Rule Violation), `500` (Server Error).
- **Statelessness & Versioning:** Versioned URL prefix (`/api/v1`), zero server-side HTTP session state, HATEOAS awareness via `Location` headers and structured error links (`ProblemDetail` `type` URIs).

---

## 2. Lab Part A — School Library REST API Design

| Resource | Method | URI | Request Body / Query | Response Body | Status Codes | Safe / Idempotent |
|---|---|---|---|---|---|---|
| Books | `GET` | `/api/v1/books` | `?category=&available=&page=0&size=20` | Page of `BookResponse` | `200` | Yes / Yes |
| Book | `GET` | `/api/v1/books/{isbnOrId}` | — | `BookResponse` | `200`, `404` | Yes / Yes |
| Book | `POST` | `/api/v1/books` | `CreateBookRequest` | `BookResponse` + `Location` | `201`, `400`, `409` | No / No |
| Book | `PUT` | `/api/v1/books/{bookId}` | `UpdateBookRequest` | `BookResponse` | `200`, `400`, `404` | No / Yes |
| Book | `PATCH` | `/api/v1/books/{bookId}` | `PatchBookRequest` (e.g. `copiesAvailable`) | `BookResponse` | `200`, `400`, `404` | No / Yes |
| Book | `DELETE` | `/api/v1/books/{bookId}` | — | Empty | `204`, `404`, `422` (if active loans) | No / Yes |
| Members | `POST` | `/api/v1/members` | `CreateMemberRequest` | `MemberResponse` + `Location` | `201`, `400`, `409` | No / No |
| Member Loans | `GET` | `/api/v1/members/{memberId}/loans` | `?status=ACTIVE` | List of `LoanResponse` | `200`, `404` | Yes / Yes |
| Borrow Book | `POST` | `/api/v1/loans` | `CreateLoanRequest(memberId, bookId, dueDate)` | `LoanResponse` + `Location` | `201`, `404`, `422` (no copies available) | No / No |
| Return Book | `PATCH` | `/api/v1/loans/{loanId}/return` | Optional `{returnDate}` | `LoanResponse` (`RETURNED`) | `200`, `404`, `422` (already returned) | No / No |

---

## 3. Lab Part B — Critique & Fix of 10 Badly Designed Endpoints

| # | Bad Endpoint | Design Flaws | Corrected REST Endpoint |
|---:|---|---|---|
| 1 | `GET /deleteBook?id=5` | Uses safe `GET` to mutate/delete state (browsers/crawlers can trigger deletes!), verb in URL, query param instead of path ID | `DELETE /api/v1/books/5` (`204 No Content` / `404`) |
| 2 | `POST /getAllBooks` | Uses `POST` for a read-only query (`POST` is non-cacheable & signals creation), verb `getAll` in path | `GET /api/v1/books?page=0&size=20` (`200 OK`) |
| 3 | `GET /createMember?name=Aarav` | Mutates data via `GET` and passes payload in query string | `POST /api/v1/members` with JSON body (`201 Created` + `Location`) |
| 4 | `POST /book/update/12` | Verb `update` in path, singular noun `book`, wrong HTTP verb (`POST` instead of `PUT`/`PATCH`) | `PUT /api/v1/books/12` or `PATCH /api/v1/books/12` (`200 OK`) |
| 5 | `GET /api/borrowBook?member=3&book=9` | Action verb in path, mutates state with `GET`, ignores loan as a resource | `POST /api/v1/loans` with `{"memberId": 3, "bookId": 9}` (`201 Created`) |
| 6 | `DELETE /api/v1/loans` | Bulk `DELETE` on collection without target ID risks wiping all records | `DELETE /api/v1/loans/{loanId}` (`204`) or `PATCH /api/v1/loans/{loanId}/return` (`200`) |
| 7 | `POST /api/v1/members/searchByEmail` | Verb `searchByEmail` as a `POST` action for simple filtering | `GET /api/v1/members?email=a@b.com` (`200 OK`) |
| 8 | `GET /api/v1/book/10/loan` (returns 200 `"Book not found"`) | Singular nouns, returns HTTP `200 OK` wrapping an error string instead of proper status code | `GET /api/v1/books/10/loans` returning `404 Not Found` (`ProblemDetail`) when book missing |
| 9 | `PUT /api/v1/books/5/copies` returning full entity list | Partial single-field update mapped weirdly and returning unrelated collection | `PATCH /api/v1/books/5` with `{"copiesAvailable": 4}` returning updated `BookResponse` (`200`) |
| 10 | `GET /v1/return_book_now/77` | Unversioned/inconsistent naming (`snake_case` + imperative phrase) + `GET` mutation | `PATCH /api/v1/loans/77/return` (`200 OK`) |

---

## 4. Project Deliverable
See [`project/docs/API_DESIGN_TABLE.md`](../../project/docs/API_DESIGN_TABLE.md) for the complete API design table covering all 6 modules + Reports of our **Insurance Policy & Claims Management System**.
