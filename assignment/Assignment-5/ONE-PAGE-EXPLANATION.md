# Assignment 5 — One-Page Explanation (SQL & Database)

## 1. Relational Design (`01_schema.sql`)
- `Student(student_id PK, student_name, department, email UNIQUE, admission_date)`
- `Course(course_id PK, course_name UNIQUE, category, credits, course_fee)`
- `Enrollment(enrollment_id PK, student_id FK, course_id FK, enrollment_date, grade_score, status)`
- `uq_student_course` prevents a student from enrolling in the same course twice, and `ON DELETE RESTRICT` prevents deleting a referenced student or course.

## 2. Filtering & Joins (`03_queries_joins_transactions.sql`)
- **`WHERE`, `IN`, `BETWEEN`, `LIKE`:** Filters by exact department (`Computer Science`), set membership (`IN ('Computer Science', 'Information Technology')`), inclusive range (`course_fee BETWEEN 5000.00 AND 18000.00`), and prefix pattern (`student_name LIKE 'A%'`).
- **`INNER JOIN` vs `LEFT JOIN`:** `INNER JOIN` shows only the 16 active/completed enrollments, whereas `LEFT JOIN` retains all 12 students (18 rows total, showing `NULL` course fields for the 2 unenrolled students).

## 3. Course-Wise Report & ACID Transactions
- **`GROUP BY` + `HAVING` + `COUNT` + `AVG`:** Aggregates enrollments and average `grade_score` per course and filters with `HAVING COUNT(e.enrollment_id) >= 2`.
- **`COMMIT` & `ROLLBACK`:** Commits enrollment `1017` permanently (`16 -> 17` rows), then runs an accidental `UPDATE Course SET course_fee = 1.00` followed by `ROLLBACK` to verify course `101` remains `15000.00`.
