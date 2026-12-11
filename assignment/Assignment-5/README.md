# Assignment 5 — SQL and Database

## Requirements Implemented
1. **Schema Design (`sql/01_schema.sql`):** `Student`, `Course`, and `Enrollment` tables with `PRIMARY KEY`, `FOREIGN KEY` (`ON DELETE RESTRICT`), `UNIQUE` (`email`, `(student_id, course_id)`), and `CHECK` constraints.
2. **Seed Data (`sql/02_seed.sql`):** 12 student records (including 2 unenrolled students), 6 course records, and 16 enrollment records with grades.
3. **SELECT Filtering (`sql/03_queries_joins_transactions.sql`):** Queries using `WHERE`, `IN`, `BETWEEN`, and `LIKE`.
4. **Joins (`sql/03_queries_joins_transactions.sql`):** `INNER JOIN` (enrolled student-course rows) and `LEFT JOIN` (all students including unenrolled students).
5. **Course-Wise Aggregation (`sql/03_queries_joins_transactions.sql`):** `GROUP BY`, `HAVING COUNT(...) >= 2`, `COUNT()`, and `AVG()`.
6. **Transactions (`sql/03_queries_joins_transactions.sql`):** `START TRANSACTION` / `COMMIT` persisting a new enrollment and `START TRANSACTION` / `ROLLBACK` reverting an accidental course fee update.

## Structure
```text
Assignment-5/
├── sql/
│   ├── 01_schema.sql
│   ├── 02_seed.sql
│   └── 03_queries_joins_transactions.sql
├── src/test/java/assignment5/
│   └── Assignment5SqlTest.java
├── ONE-PAGE-EXPLANATION.md
├── README.md
├── sample-output.txt
├── pom.xml
└── .gitignore
```

## Verification
```powershell
mvn clean test
```
Observed output is saved in [`sample-output.txt`](./sample-output.txt).
