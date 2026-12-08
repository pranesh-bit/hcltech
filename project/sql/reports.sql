-- Project Business Reports (Day 20): 5 JOIN + GROUP BY / HAVING Reports aligned to FR1-FR8

-- Report 1 (FR8): Claims Ratio & Financial Summary by Product Category
-- Uses pre-aggregated subqueries per policy so 1:N claims do NOT duplicate policy premiums!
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
GROUP BY pr.product_type
HAVING SUM(p.premium_amount) > 0
ORDER BY claims_ratio_percent DESC;

-- Report 2 (FR1 & FR2): Quote-to-Policy Conversion Funnel by Product
SELECT pr.product_code,
       pr.product_name,
       pr.product_type,
       COUNT(q.quote_id) AS total_quotes,
       COUNT(p.policy_id) AS issued_policies,
       ROUND((COUNT(p.policy_id) * 100.0) / COUNT(q.quote_id), 2) AS conversion_rate_percent
FROM products pr
INNER JOIN quotes q ON pr.product_id = q.product_id
LEFT JOIN policies p ON q.quote_id = p.quote_id
GROUP BY pr.product_id, pr.product_code, pr.product_name, pr.product_type
HAVING COUNT(q.quote_id) >= 1
ORDER BY total_quotes DESC, pr.product_code ASC;

-- Report 3 (FR4): Policyholders with Pending or Overdue Premium Installments
SELECT c.customer_id,
       c.full_name,
       p.policy_number,
       COUNT(pi.installment_id) AS unpaid_installments,
       SUM(pi.amount) AS outstanding_amount
FROM customers c
INNER JOIN policies p ON c.customer_id = p.customer_id
INNER JOIN premium_installments pi ON p.policy_id = pi.policy_id
WHERE pi.status IN ('PENDING', 'OVERDUE')
GROUP BY c.customer_id, c.full_name, p.policy_number
HAVING SUM(pi.amount) > 0
ORDER BY outstanding_amount DESC, c.customer_id ASC;

-- Report 4 (FR5 & FR7): Policies with Zero Claims (LEFT JOIN + IS NULL)
SELECT p.policy_number,
       c.full_name AS policyholder_name,
       pr.product_name,
       p.sum_insured,
       p.status
FROM policies p
INNER JOIN customers c ON p.customer_id = c.customer_id
INNER JOIN products pr ON p.product_id = pr.product_id
LEFT JOIN claims cl ON p.policy_id = cl.policy_id
WHERE cl.claim_id IS NULL
ORDER BY p.policy_number ASC;

-- Report 5 (FR6): Claim Workflow Stage & Payout Summary by Claim Status
SELECT cl.status AS claim_status,
       COUNT(cl.claim_id) AS claim_count,
       SUM(cl.claim_amount) AS total_requested_amount,
       COALESCE(SUM(s.amount_paid), 0.00) AS total_settled_payout,
       ROUND(AVG(cl.claim_amount), 2) AS avg_requested_amount
FROM claims cl
LEFT JOIN settlements s ON cl.claim_id = s.claim_id
GROUP BY cl.status
HAVING COUNT(cl.claim_id) >= 1
ORDER BY claim_count DESC, cl.status ASC;
