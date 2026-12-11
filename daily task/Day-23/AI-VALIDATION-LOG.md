# Day 23 — AI Validation Log (3 Stream Pipelines + 3 SQL Reports)

## Part A — Modern Java Stream Pipelines Verified

| # | Requirement | Buggy AI Output Defect | Corrected Pipeline | Known-Answer Verification |
|---|---|---|---|---|
| **1** | Paid revenue per category | Mutated an external `HashMap` inside `parallelStream().forEach(...)` (race condition + side effects) | Pure `Collectors.groupingBy(OrderLine::category, TreeMap::new, Collectors.summingDouble(OrderLine::amount))` | `Books` absent (unpaid), `Electronics = 25000.0`, `Furniture = 18000.0` |
| **2** | Total spend per customer | Used `Collectors.toMap(OrderLine::customer, OrderLine::amount)` without a merge function -> threw `IllegalStateException: Duplicate key Alice` | Added `Double::sum` merge function + `TreeMap::new` | `Alice = 20000.0`, `Bob = 23000.0`, `Charlie = 1500.0` |
| **3** | Partition paid vs. unpaid order IDs | Mutated two external `ArrayList`s inside `.peek()` | Declarative `Collectors.partitioningBy(OrderLine::paid, Collectors.mapping(OrderLine::orderId, Collectors.toUnmodifiableList()))` | `true -> [ORD-1, ORD-2, ORD-3, ORD-5]`, `false -> [ORD-4]` |

---

## Part B — SQL Reports Verified

| # | Report Requirement | Common AI SQL Error | Corrected SQL | Known-Answer Verification |
|---|---|---|---|---|
| **1** | All customers + order counts (including 0-order customers) | Used `INNER JOIN`, silently dropping `Charlie` (0 orders) | Used `LEFT JOIN` + `GROUP BY c.customer_id, c.customer_name` | 3 rows (`Alice=2`, `Bob=2`, `Charlie=0`) |
| **2** | Paid categories with revenue > 5,000 | Put aggregate `SUM(amount) > 5000` in `WHERE` (syntax error) and forgot `WHERE status = 'PAID'` | Put row filter in `WHERE status = 'PAID'` and aggregate filter in `HAVING SUM(amount) > 5000.00` | 2 rows (`Furniture=15000`, `Electronics=14000`) |
| **3** | Customer paid total + item count | Joined `orders` (1) to `order_items` (N) directly and computed `SUM(o.amount)`, double-counting `ORD-101` (`10000 -> 20000`) | Pre-aggregated `order_items` per `order_id` in a derived subquery before joining | `Alice = 25000.00` (3 items), `Bob = 4000.00` (1 item), `Charlie = 0.00` (0 items) |
