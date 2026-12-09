# Day 21 — Views, Indexing & Constraints

## 1. Objective
Harden the e-commerce database with full relational integrity, performance indexing, reporting/security views, and cascading delete behavior:
- **Constraints:** `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK`, `NOT NULL`, `DEFAULT`.
- **Cascading Rules:** `ON DELETE CASCADE` (`order_items -> orders`), `ON DELETE SET NULL` (`products -> suppliers`), `ON DELETE RESTRICT` (`orders -> customers`).
- **Indexing & `EXPLAIN`:** Composite index `idx_orders_status_date` + unique index `uq_products_name` with `EXPLAIN` before/after comparison proving scan elimination.
- **Views:** `vw_customer_order_summary` (hiding PII `email`) and `vw_category_revenue_report`.

## 2. Deliverables
- [`sql/schema_with_constraints.sql`](./sql/schema_with_constraints.sql)
- [`sql/seed.sql`](./sql/seed.sql)
- [`sql/constraints_views_indexes.sql`](./sql/constraints_views_indexes.sql)
- [`test/com/hcl/day21/Day21ViewsIndexingConstraintsTest.java`](./test/com/hcl/day21/Day21ViewsIndexingConstraintsTest.java)

## 3. Verification
```powershell
mvn clean test
```
