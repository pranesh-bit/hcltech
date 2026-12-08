-- Day 20 Daily Task: 10 Joins & Aggregations Reporting Questions

-- Q1: Customers with NO orders (LEFT JOIN + IS NULL)
SELECT c.customer_id, c.customer_name, c.email, c.city
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- Q2: Revenue per category for COMPLETED orders (INNER JOIN + GROUP BY + SUM)
SELECT cat.category_name,
       COUNT(DISTINCT o.order_id) AS completed_orders,
       SUM(oi.quantity) AS total_units_sold,
       SUM(oi.line_total) AS total_revenue
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.status = 'COMPLETED'
GROUP BY cat.category_id, cat.category_name
ORDER BY total_revenue DESC;

-- Q3: Categories with average order-item value > 15,000 (GROUP BY + HAVING)
SELECT cat.category_name,
       COUNT(oi.order_item_id) AS item_lines,
       AVG(oi.line_total) AS avg_line_amount
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
GROUP BY cat.category_id, cat.category_name
HAVING AVG(oi.line_total) > 15000.00
ORDER BY avg_line_amount DESC;

-- Q4: Employee-Manager pairs using a Self Join (LEFT JOIN preserves top-level VP)
SELECT e.emp_id,
       e.emp_name AS employee_name,
       e.role_title,
       COALESCE(m.emp_name, 'TOP_LEVEL_EXECUTIVE') AS manager_name
FROM employees e
LEFT JOIN employees m ON e.manager_id = m.emp_id
ORDER BY e.emp_id;

-- Q5: Full list of products and suppliers (MySQL FULL OUTER JOIN emulation via UNION)
SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
FROM products p
LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id
UNION
SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
FROM products p
RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id
ORDER BY product_id, supplier_id;

-- Q6: COUNT(*) vs COUNT(col) demonstration on employees (NULL manager_id excluded by COUNT(col))
SELECT COUNT(*) AS total_employees,
       COUNT(manager_id) AS employees_with_manager,
       COUNT(*) - COUNT(manager_id) AS top_level_executives
FROM employees;

-- Q7: Customer spend summary filtering COMPLETED orders (WHERE) and big spenders (HAVING)
SELECT c.customer_id,
       c.customer_name,
       COUNT(DISTINCT o.order_id) AS completed_order_count,
       SUM(oi.line_total) AS total_spend
FROM customers c
INNER JOIN orders o ON c.customer_id = o.customer_id
INNER JOIN order_items oi ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED'
GROUP BY c.customer_id, c.customer_name
HAVING SUM(oi.line_total) >= 30000.00
ORDER BY total_spend DESC;

-- Q8: Products never ordered (LEFT JOIN + IS NULL)
SELECT p.product_id, p.product_name, p.unit_price
FROM products p
LEFT JOIN order_items oi ON p.product_id = oi.product_id
WHERE oi.order_item_id IS NULL
ORDER BY p.product_id;

-- Q9: Supplier catalog summary using RIGHT JOIN (retains suppliers with 0 products)
SELECT s.supplier_id,
       s.supplier_name,
       s.city,
       COUNT(p.product_id) AS supplied_product_count
FROM products p
RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id
GROUP BY s.supplier_id, s.supplier_name, s.city
ORDER BY supplied_product_count DESC, s.supplier_id ASC;

-- Q10: Per-customer order & spend totals without duplicate-row inflation from order_items
SELECT c.customer_id,
       c.customer_name,
       COUNT(DISTINCT o.order_id) AS total_orders,
       COALESCE(SUM(oi.line_total), 0.00) AS total_billed_amount
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
LEFT JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;
