# Day 19 — CRUD Operations (`CREATE`, `INSERT`, `UPDATE`, `DELETE`, `SELECT`)

## 1. Objective
Master SQL DDL & DML fundamentals in MySQL:
- **DDL vs. DML:** Designing normalized tables (`INT`, `VARCHAR`, `DECIMAL`, `DATE`, `BOOLEAN`, `DATETIME`, `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`).
- **Multi-Row `INSERT`:** Seeding 6 departments and 30 employees (including intentional `NULL` emails/bonuses for `IS NULL` filtering).
- **Filtering & Sorting (`SELECT`):** `WHERE`, `IN`, `NOT IN`, `BETWEEN`, `LIKE`, `IS NULL`, `IS NOT NULL`, `ORDER BY`, `LIMIT`, `OFFSET`.
- **Safe `UPDATE` & `DELETE`:** Always guarding mutations with an explicit `WHERE` clause inside `START TRANSACTION` / `ROLLBACK` / `COMMIT` (running `UPDATE` or `DELETE` without `WHERE` mutates/wipes every row in the table).

---

## 2. Deliverables
- [`sql/employees_departments_schema.sql`](./sql/employees_departments_schema.sql) — `departments` & `employees` DDL.
- [`sql/employees_departments_seed.sql`](./sql/employees_departments_seed.sql) — 6 departments + 30 employee records.
- [`sql/queries.sql`](./sql/queries.sql) — 12 filtering/sorting queries + safe transactional `UPDATE`/`DELETE` demonstrations.
- [`test/com/hcl/day19/Day19CrudSqlTest.java`](./test/com/hcl/day19/Day19CrudSqlTest.java) — Automated JUnit 5 + H2 (`MODE=MySQL`) test verifying all scripts execute cleanly from scratch.

---

## 3. Running Verification
```powershell
mvn test
```
