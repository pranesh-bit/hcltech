# Day 20 — Joins & Aggregations (`INNER`, `LEFT`, `RIGHT`, `FULL`/`UNION`, `GROUP BY`, `HAVING`)

## 1. Objective
Master relational SQL joins and grouped reporting in MySQL:
- **Join Types:** `INNER JOIN`, `LEFT JOIN` (including anti-join `IS NULL`), `RIGHT JOIN`, `FULL OUTER JOIN` emulation via `UNION`, and **Self Joins**.
- **Aggregations:** `COUNT(*)` vs. `COUNT(col)`, `SUM`, `AVG`, `GROUP BY`, `WHERE` (pre-group filter) vs. `HAVING` (post-group filter).
- **Join Safety:** Avoiding duplicate-row inflation in 1:N aggregations via `COUNT(DISTINCT ...)` and pre-aggregated subqueries.

---

## 2. Deliverables
- [`sql/ecommerce_schema.sql`](./sql/ecommerce_schema.sql) — `categories`, `suppliers`, `products`, `customers`, `orders`, `order_items`, `employees` (self-referencing `manager_id`).
- [`sql/ecommerce_seed.sql`](./sql/ecommerce_seed.sql) — E-commerce & staff sample dataset with unmatched customers, unmatched suppliers/products, and an org tree.
- [`sql/joins.sql`](./sql/joins.sql) — 10 reporting queries covering all join types, `GROUP BY`/`HAVING`, and `COUNT(*)` vs `COUNT(col)`.
- [`test/com/hcl/day20/Day20JoinsAggregationsTest.java`](./test/com/hcl/day20/Day20JoinsAggregationsTest.java) — Automated JUnit 5 + H2 (`MODE=MySQL`) verification of all 10 queries and row counts.

---

## 3. Running Verification
```powershell
mvn test
```
