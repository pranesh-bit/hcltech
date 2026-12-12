# Day 24 — Assessment 2: SQL Checkpoint

## 1. Objective
Complete the 10-question SQL Checkpoint using the 3NF **Insurance Policy & Claims Management** schema (`customers`, `products`, `quotes`, `policies`, `claims`, `settlements`):
- Normalization, PK/FK/UNIQUE/CHECK constraints, composite indexes, and reporting view (`vw_policy_claim_summary`)
- Filtering (`WHERE`, `BETWEEN`, `LIKE`, `IN`)
- `INNER JOIN` vs `LEFT JOIN` anti-joins
- `GROUP BY`, `HAVING`, `COUNT`, `SUM`, derived subqueries preventing `1:N` row inflation
- ACID transactions (`COMMIT` vs `ROLLBACK` on failure)

## 2. Files
- [`sql/schema.sql`](./sql/schema.sql) — 6-table 3NF schema, constraints, indexes, and view
- [`sql/seed.sql`](./sql/seed.sql) — Sample customers, products, quotes, policies, claims, settlements
- [`sql/queries.sql`](./sql/queries.sql) — 10 checkpoint business queries
- [`test/com/hcl/day24/Day24SqlCheckpointTest.java`](./test/com/hcl/day24/Day24SqlCheckpointTest.java) — Automated H2 verification suite

## 3. Run Verification
```powershell
mvn clean test
```
