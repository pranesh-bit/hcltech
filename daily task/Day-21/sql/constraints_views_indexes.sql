-- Day 21: Composite Indexing, EXPLAIN Before/After, Views, and Cascading Deletes

-- 1. EXPLAIN BEFORE composite index on orders(status, order_date) -> performs tableScan
EXPLAIN SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'COMPLETED' AND order_date >= '2026-03-01'
ORDER BY order_date DESC;

-- 2. Create composite B-tree index & unique index on product_name
CREATE INDEX idx_orders_status_date ON orders (status, order_date);
CREATE UNIQUE INDEX uq_products_name ON products (product_name);

-- 3. EXPLAIN AFTER composite index -> uses IDX_ORDERS_STATUS_DATE
EXPLAIN SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'COMPLETED' AND order_date >= '2026-03-01'
ORDER BY order_date DESC;

-- 4. Reporting & Security View (hides raw customer email PII)
CREATE OR REPLACE VIEW vw_customer_order_summary AS
SELECT c.customer_id,
       c.customer_name,
       c.city,
       COUNT(DISTINCT o.order_id) AS total_orders,
       COALESCE(SUM(oi.line_total), 0.00) AS total_spend
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
LEFT JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.customer_name, c.city;

CREATE OR REPLACE VIEW vw_category_revenue_report AS
SELECT cat.category_name,
       COUNT(DISTINCT o.order_id) AS completed_orders,
       COALESCE(SUM(oi.line_total), 0.00) AS total_revenue
FROM categories cat
LEFT JOIN products p ON cat.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o ON oi.order_id = o.order_id AND o.status = 'COMPLETED'
GROUP BY cat.category_id, cat.category_name;

SELECT * FROM vw_customer_order_summary ORDER BY total_spend DESC;
SELECT * FROM vw_category_revenue_report ORDER BY total_revenue DESC;
