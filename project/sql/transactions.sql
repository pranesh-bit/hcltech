-- Module 5: ACID Transactions, Concurrency Locking & Rollback Safety
-- Demonstrates atomic claim approval + remaining_coverage deduction (NFR-3)

-- Scenario A: Atomic Claim Approval + Policy Coverage Deduction (COMMIT)
START TRANSACTION;
SELECT policy_id, remaining_coverage
FROM policies
WHERE policy_number = 'POL-HLT-1004'
FOR UPDATE;

UPDATE claims
SET status = 'SETTLED'
WHERE claim_number = 'CLM-2021' AND status = 'APPROVED';

INSERT INTO settlements (settlement_id, claim_id, amount_paid, payment_reference, status)
VALUES (21, 21, 60000.00, 'SET-PAY-9021', 'SUCCESS');

UPDATE policies
SET remaining_coverage = remaining_coverage - 60000.00
WHERE policy_number = 'POL-HLT-1004' AND remaining_coverage >= 60000.00;
COMMIT;

-- Scenario B: Forced Rollback preserving data consistency when coverage check fails
START TRANSACTION;
UPDATE policies
SET remaining_coverage = remaining_coverage - 10000.00
WHERE policy_number = 'POL-HLT-1001';
-- Simulated downstream failure -> ROLLBACK restores exact pre-transaction state
ROLLBACK;
