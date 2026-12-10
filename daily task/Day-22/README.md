# Day 22 — Transactions (`COMMIT`, `ROLLBACK`, `SAVEPOINT`, Isolation & `FOR UPDATE`)

## 1. Objective
Master ACID transactions and concurrency control in SQL:
- **ACID Properties:** Atomicity, Consistency, Isolation, Durability.
- **Transaction Control:** `START TRANSACTION`, `COMMIT`, `ROLLBACK`, `SAVEPOINT`, `ROLLBACK TO SAVEPOINT`.
- **Concurrency Phenomena & Isolation Levels:** Dirty read, non-repeatable read, phantom read, and lost update across `READ UNCOMMITTED`, `READ COMMITTED`, `REPEATABLE READ`, and `SERIALIZABLE`.
- **Bank Transfer Lab:** Atomic debit/credit with `COMMIT`, forced failure `ROLLBACK`, `SAVEPOINT`, and two concurrent sessions reproducing a lost update and fixing it with `SELECT ... FOR UPDATE`.

## 2. Deliverables
- [`sql/bank_schema.sql`](./sql/bank_schema.sql)
- [`sql/bank_seed.sql`](./sql/bank_seed.sql)
- [`sql/transactions.sql`](./sql/transactions.sql)
- [`test/com/hcl/day22/Day22TransactionsTest.java`](./test/com/hcl/day22/Day22TransactionsTest.java)

## 3. Verification
```powershell
mvn clean test
```
