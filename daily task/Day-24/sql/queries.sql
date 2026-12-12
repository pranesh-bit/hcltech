-- Day 24: Assessment 2 - 10 Business SQL Checkpoint Queries

-- Q1 (WHERE + BETWEEN): Active products with coverage limit between 500,000 and 1,500,000
SELECT product_code, product_name, product_type, coverage_limit, base_premium
FROM products
WHERE active = TRUE AND coverage_limit BETWEEN 500000.00 AND 1500000.00
ORDER BY base_premium ASC;

-- Q2 (LIKE + IN): Policyholders whose name starts with 'A' or 'P' AND live in Bengaluru/Kochi/Chennai
SELECT customer_id, full_name, email, address
FROM customers
WHERE (full_name LIKE 'A%' OR full_name LIKE 'P%')
  AND address IN ('Bengaluru', 'Kochi', 'Chennai')
ORDER BY full_name ASC;

-- Q3 (INNER JOIN): Customer policy portfolio summary with product & quote code
SELECT p.policy_number, c.full_name, pr.product_code, pr.product_type, q.quote_code, p.sum_insured, p.premium_amount, p.status
FROM policies p
INNER JOIN customers c ON p.customer_id = c.customer_id
INNER JOIN products pr ON p.product_id = pr.product_id
INNER JOIN quotes q ON p.quote_id = q.quote_id
ORDER BY p.policy_id;

-- Q4 (LEFT JOIN): Customers with ZERO issued policies
SELECT c.customer_id, c.full_name, c.email
FROM customers c
LEFT JOIN policies p ON c.customer_id = p.customer_id
WHERE p.policy_id IS NULL;

-- Q5 (GROUP BY + COUNT + SUM): Product category wise policy count and premium collected
SELECT pr.product_type, COUNT(p.policy_id) AS policy_count, SUM(p.premium_amount) AS total_premiums
FROM products pr
INNER JOIN policies p ON pr.product_id = p.product_id
GROUP BY pr.product_type
ORDER BY total_premiums DESC;

-- Q6 (GROUP BY + HAVING): Policies having 2 or more submitted claims
SELECT p.policy_number, COUNT(cl.claim_id) AS claim_count, SUM(cl.claim_amount) AS total_claimed
FROM policies p
INNER JOIN claims cl ON p.policy_id = cl.policy_id
GROUP BY p.policy_number
HAVING COUNT(cl.claim_id) >= 2
ORDER BY claim_count DESC;

-- Q7 (Subquery + Aggregation): Compute remaining coverage per active policy from approved/settled claims
SELECT
    p.policy_number,
    p.sum_insured,
    COALESCE((
        SELECT SUM(cl.approved_amount)
        FROM claims cl
        WHERE cl.policy_id = p.policy_id
          AND cl.status IN ('APPROVED', 'SETTLED')
    ), 0.00) AS utilized_coverage,
    p.sum_insured - COALESCE((
        SELECT SUM(cl.approved_amount)
        FROM claims cl
        WHERE cl.policy_id = p.policy_id
          AND cl.status IN ('APPROVED', 'SETTLED')
    ), 0.00) AS computed_remaining_coverage
FROM policies p
WHERE p.status = 'ACTIVE'
ORDER BY p.policy_number;

-- Q8 (LEFT JOIN Anti-Join): Approved claims awaiting settlement (not yet present in settlements)
SELECT cl.claim_number, p.policy_number, cl.approved_amount, cl.decision_reason
FROM claims cl
INNER JOIN policies p ON cl.policy_id = p.policy_id
LEFT JOIN settlements s ON cl.claim_id = s.claim_id
WHERE cl.status = 'APPROVED' AND s.settlement_id IS NULL;

-- Q9 (Derived Subquery Avoids 1:N Inflation): Category claims ratio %
SELECT
    pr.product_type,
    COUNT(p.policy_id) AS policy_count,
    SUM(p.premium_amount) AS total_premiums,
    COALESCE(SUM(settled_per_policy.settled_amount), 0.00) AS total_settled,
    ROUND(COALESCE(SUM(settled_per_policy.settled_amount), 0.00) * 100.0 / SUM(p.premium_amount), 2) AS claims_ratio_percent
FROM products pr
INNER JOIN policies p ON pr.product_id = p.product_id
LEFT JOIN (
    SELECT cl.policy_id, SUM(s.amount_paid) AS settled_amount
    FROM claims cl
    INNER JOIN settlements s ON cl.claim_id = s.claim_id
    WHERE s.status = 'COMPLETED'
    GROUP BY cl.policy_id
) settled_per_policy ON p.policy_id = settled_per_policy.policy_id
GROUP BY pr.product_type
ORDER BY pr.product_type;

-- Q10 (VIEW Query + ACID Transaction): Query reporting view & demonstrate COMMIT/ROLLBACK
SELECT policy_number, customer_name, product_type, remaining_coverage, policy_status
FROM vw_policy_claim_summary
ORDER BY policy_number;
