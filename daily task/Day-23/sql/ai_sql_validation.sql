-- Day 23 Lab: 3 Corrected AI SQL Reports on Known-Answer E-Commerce Schema

CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_ord_cust FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    item_id INT PRIMARY KEY,
    order_id INT NOT NULL,
    sku VARCHAR(30) NOT NULL,
    CONSTRAINT fk_item_ord FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

INSERT INTO customers VALUES (1, 'Alice'), (2, 'Bob'), (3, 'Charlie');
INSERT INTO orders VALUES
(101, 1, 'Electronics', 10000.00, 'PAID'),
(102, 1, 'Furniture', 15000.00, 'PAID'),
(103, 2, 'Electronics', 4000.00, 'PAID'),
(104, 2, 'Furniture', 3000.00, 'CANCELLED');
-- Order 101 has 2 items (triggers 1:N inflation if joined directly before SUM!)
INSERT INTO order_items VALUES (1, 101, 'SKU-A'), (2, 101, 'SKU-B'), (3, 102, 'SKU-C'), (4, 103, 'SKU-D');

-- Report 1 (Corrected): All customers with order counts (Charlie has 0)
-- Buggy AI used INNER JOIN which dropped Charlie!
SELECT c.customer_id, c.customer_name, COUNT(o.order_id) AS order_count
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;

-- Report 2 (Corrected): Paid categories whose total paid revenue > 5,000
-- Buggy AI put SUM(amount) > 5000 inside WHERE instead of HAVING and omitted status filter!
SELECT category, SUM(amount) AS paid_revenue
FROM orders
WHERE status = 'PAID'
GROUP BY category
HAVING SUM(amount) > 5000.00
ORDER BY paid_revenue DESC;

-- Report 3 (Corrected): Customer paid total + total item count WITHOUT 1:N SUM(amount) duplication!
-- Buggy AI joined orders -> order_items and ran SUM(o.amount), doubling Alice's 10,000 order to 20,000!
SELECT c.customer_id,
       c.customer_name,
       COALESCE(SUM(o.amount), 0.00) AS total_paid_amount,
       COALESCE(SUM(ic.item_count), 0) AS total_items
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id AND o.status = 'PAID'
LEFT JOIN (
    SELECT order_id, COUNT(*) AS item_count
    FROM order_items
    GROUP BY order_id
) ic ON o.order_id = ic.order_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;
