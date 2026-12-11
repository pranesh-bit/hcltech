-- Day 22: Bank Transfer Transactions (COMMIT, Forced Failure ROLLBACK, SAVEPOINT, FOR UPDATE)

-- 1. Successful Bank Transfer (Alice -> Bob: 5,000.00) with COMMIT
START TRANSACTION;
UPDATE accounts SET balance = balance - 5000.00 WHERE account_id = 1;
UPDATE accounts SET balance = balance + 5000.00 WHERE account_id = 2;
INSERT INTO transfer_ledger (from_account_id, to_account_id, amount, status)
VALUES (1, 2, 5000.00, 'COMMITTED');
COMMIT;

-- 2. Forced Failure Mid-Transfer with ROLLBACK (Alice debited 10,000 -> failure -> ROLLBACK restores 45,000)
START TRANSACTION;
UPDATE accounts SET balance = balance - 10000.00 WHERE account_id = 1;
-- Simulated error before crediting Bob:
ROLLBACK;

-- 3. SAVEPOINT Partial Rollback Demonstration (keep Bob -> Charlie 2,000, undo bonus credit)
START TRANSACTION;
UPDATE accounts SET balance = balance - 2000.00 WHERE account_id = 2;
UPDATE accounts SET balance = balance + 2000.00 WHERE account_id = 3;
SAVEPOINT sp_after_transfer;
UPDATE accounts SET balance = balance + 99999.00 WHERE account_id = 3;
ROLLBACK TO SAVEPOINT sp_after_transfer;
COMMIT;

-- 4. Two-Session Pessimistic Locking Pattern (Prevents Lost Update)
-- Session A & Session B both run:
--   START TRANSACTION;
--   SELECT balance FROM accounts WHERE account_id = 1 FOR UPDATE;
--   UPDATE accounts SET balance = balance - 1000.00 WHERE account_id = 1;
--   COMMIT;
SELECT account_id, account_holder, balance FROM accounts ORDER BY account_id;
