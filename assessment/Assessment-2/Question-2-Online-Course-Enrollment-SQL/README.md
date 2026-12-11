# Online Course Enrollment and Analytics Management System

## Project Overview
A MySQL 8.0 relational database application developed to manage student registrations, course offerings, enrollment records, payment retries, views, indexes, and ACID transactions.

## Technologies Used
- MySQL 8.0 / Relational SQL
- H2 (`MODE=MySQL`) + JUnit 5 for automated SQL script verification

## Project Structure
```text
Question-2-Online-Course-Enrollment-SQL/
├── sql/
│   ├── create_tables.sql          # DDL: 4 normalized tables + PK, FK, UNIQUE, CHECK constraints
│   ├── insert_data.sql            # Seed: 12 students, 6 courses, 16 enrollments, 16 payment attempts
│   ├── basic_queries.sql          # WHERE department filter & BETWEEN fee range
│   ├── joins_and_subqueries.sql   # INNER JOIN multi-course students & LEFT JOIN all students
│   ├── aggregations.sql           # GROUP BY + COUNT(), HAVING > 3, SUM() revenue
│   ├── views_and_indexes.sql      # ROW_NUMBER() payment summary VIEW, INDEX & EXPLAIN
│   ├── transactions.sql           # START TRANSACTION, COMMIT & ROLLBACK demonstrations
│   └── unpaid_enrollments.sql     # NOT EXISTS + ROW_NUMBER() tracking unpaid enrollments
├── test/com/assessment2/sql/
│   └── CourseEnrollmentSqlTest.java
├── Query-Output.txt
├── pom.xml
├── README.md
└── .gitignore
```

## Database Tables

| Table | Description |
|---|---|
| `Student` | Stores student details, unique email, department, and admission date. |
| `Course` | Maintains course names, categories, and positive course fees. |
| `Enrollment` | Links students and courses (`uq_student_course`), enrollment date, and status. |
| `Payment` | Tracks `1:N` payment attempts (`SUCCESS`, `PENDING`, `FAILED`) per enrollment. |

## SQL Concepts Demonstrated

| Concept | Implementation |
|---|---|
| DDL & Constraints | `CREATE TABLE`, `PRIMARY KEY`, `FOREIGN KEY` (`ON DELETE RESTRICT`/`CASCADE`), `UNIQUE`, `CHECK`, `NOT NULL` |
| DML & Filtering | Multi-row `INSERT`, `UPDATE`, `WHERE`, `BETWEEN` |
| Joins & Window Functions | `INNER JOIN`, `LEFT JOIN`, `NOT EXISTS`, `ROW_NUMBER() OVER (PARTITION BY ...)` |
| Grouping & Aggregation | `GROUP BY`, `HAVING COUNT(...) > 3`, `COUNT(DISTINCT ...)`, `SUM()` |
| Views & Indexing | `CREATE OR REPLACE VIEW vw_student_course_payment_summary`, `CREATE INDEX idx_enrollment_student_course`, `EXPLAIN` |
| Transactions (ACID) | `START TRANSACTION`, `COMMIT`, and `ROLLBACK` with post-transaction verification queries |

## Verification & Saved Output
Run automated verification against H2 (`MODE=MySQL`):
```powershell
mvn clean test
```
Saved query execution output is available in [`Query-Output.txt`](./Query-Output.txt).
