-- Project CRUD & Filtering Queries (Day 19): Insurance Policy & Claims Management System

-- Q1: Active insurance products with coverage BETWEEN 500,000 and 2,000,000
SELECT product_code, product_name, product_type, coverage_limit, base_premium
FROM products
WHERE active = TRUE AND coverage_limit BETWEEN 500000.00 AND 2000000.00
ORDER BY base_premium ASC;

-- Q2: Policyholders whose names start with 'A' or 'P' (LIKE)
SELECT customer_id, full_name, email, city
FROM customers
WHERE full_name LIKE 'A%' OR full_name LIKE 'P%'
ORDER BY full_name ASC;

-- Q3: High-priority claims (priority IN ('URGENT', 'HIGH')) not yet settled
SELECT claim_number, policy_id, claim_amount, priority, status
FROM claims
WHERE priority IN ('URGENT', 'HIGH') AND status <> 'SETTLED'
ORDER BY claim_amount DESC;

-- Q4: Unpaid installments (payment_reference IS NULL)
SELECT installment_id, policy_id, installment_number, due_date, amount, status
FROM premium_installments
WHERE payment_reference IS NULL
ORDER BY due_date ASC;

-- Q5: Top 5 largest claim settlements
SELECT settlement_id, claim_id, amount_paid, payment_reference, status
FROM settlements
ORDER BY amount_paid DESC
LIMIT 5;

-- Safe transactional update with explicit WHERE (rolled back in verification script)
START TRANSACTION;
UPDATE policies
SET status = 'EXPIRED'
WHERE end_date < '2026-02-01' AND status = 'ACTIVE';
ROLLBACK;
