-- Module 5: Views, Composite/Unique Indexes & Constraint Verification

-- 1. Justified Composite & Lookup Indexes
CREATE INDEX idx_policies_customer_status ON policies (customer_id, status);
CREATE INDEX idx_claims_policy_status ON claims (policy_id, status);
CREATE INDEX idx_quotes_customer_status ON quotes (customer_id, status);

-- 2. Reporting View 1 (FR8): Claims Ratio by Product Category
CREATE OR REPLACE VIEW vw_claims_ratio_by_category AS
SELECT pr.product_type,
       COUNT(p.policy_id) AS total_policies,
       SUM(p.premium_amount) AS total_premiums_collected,
       COALESCE(SUM(ps.settled_payout), 0.00) AS total_claims_settled,
       ROUND((COALESCE(SUM(ps.settled_payout), 0.00) / SUM(p.premium_amount)) * 100, 2) AS claims_ratio_percent
FROM products pr
INNER JOIN policies p ON pr.product_id = p.product_id
LEFT JOIN (
    SELECT c.policy_id, SUM(s.amount_paid) AS settled_payout
    FROM claims c
    INNER JOIN settlements s ON c.claim_id = s.claim_id
    WHERE s.status = 'SUCCESS'
    GROUP BY c.policy_id
) ps ON p.policy_id = ps.policy_id
GROUP BY pr.product_type;

-- 3. Reporting View 2 (FR7): Active Policy Remaining Coverage Snapshot
CREATE OR REPLACE VIEW vw_active_policy_coverage AS
SELECT p.policy_number,
       c.full_name AS policyholder_name,
       pr.product_code,
       pr.product_type,
       p.sum_insured,
       p.remaining_coverage,
       (p.sum_insured - p.remaining_coverage) AS utilized_coverage,
       p.start_date,
       p.end_date
FROM policies p
INNER JOIN customers c ON p.customer_id = c.customer_id
INNER JOIN products pr ON p.product_id = pr.product_id
WHERE p.status = 'ACTIVE';

-- Query the views
SELECT * FROM vw_claims_ratio_by_category ORDER BY claims_ratio_percent DESC;
SELECT * FROM vw_active_policy_coverage ORDER BY policy_number ASC;
