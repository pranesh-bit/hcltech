# Assessment 2 — Question 2: Online Course Enrollment & Analytics Management System (SQL)

## Overview
Implements the 4-table **Online Course Enrollment & Analytics Management System** in MySQL 8.0 SQL:
- **Tables (`sql/schema.sql`):** `Student`, `Course`, `Enrollment`, `Payment` with `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE` (`email`, `(student_id, course_id)`), `CHECK` constraints, and index `idx_enrollment_student_course`.
- **Seed Data (`sql/seed.sql`):** 12 students (including 2 unenrolled), 6 courses, 16 enrollments, and 15 payment records (`SUCCESS`, `PENDING`, `FAILED`, plus 1 unpaid enrollment).
- **Queries, Views & Transactions (`sql/queries.sql`):**
  1. `WHERE` department filter (`CSE`)
  2. `BETWEEN` fee range (`5000.00` to `20000.00`)
  3. `INNER JOIN` + `HAVING COUNT(*) > 1` for students in multiple courses
  4. `LEFT JOIN` displaying all students including unenrolled students
  5. `GROUP BY` + `COUNT()` course-wise enrollment report
  6. `HAVING COUNT(*) > 3` courses
  7. `SUM()` total revenue from `SUCCESS` payments
  8. `CREATE OR REPLACE VIEW vw_student_course_payment_summary`
  9. `CREATE INDEX idx_enrollment_student_course`
  10. `START TRANSACTION` / `COMMIT` and `ROLLBACK` demonstrations
  11. Query identifying students enrolled without completed payment

## Verification
```powershell
mvn clean test
```
