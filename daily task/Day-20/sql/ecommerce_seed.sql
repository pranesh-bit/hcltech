-- Day 20 Daily Task: E-Commerce Sample Seed Data

INSERT INTO categories (category_id, category_name) VALUES
(1, 'Electronics'),
(2, 'Furniture'),
(3, 'Accessories'),
(4, 'Office Supplies');

INSERT INTO suppliers (supplier_id, supplier_name, city) VALUES
(10, 'Apex Tech Distributors', 'Bengaluru'),
(20, 'ErgoCraft Furniture Co', 'Pune'),
(30, 'SoundWave Audio Labs', 'Mumbai'),
(40, 'Unused Stationery Partner', 'Chennai'); -- Supplier with 0 products (for RIGHT/FULL JOIN)

INSERT INTO products (product_id, product_name, category_id, supplier_id, unit_price) VALUES
(101, '4K UltraSharp Monitor', 1, 10, 28000.00),
(102, 'Thunderbolt Dock Pro', 1, 10, 12000.00),
(103, 'ErgoMesh Executive Chair', 2, 20, 18500.00),
(104, 'Standing Desk Frame', 2, 20, 24000.00),
(105, 'ANC Studio Headphones', 3, 30, 9500.00),
(106, 'USB-C Mechanical Keyboard', 3, 10, 5500.00),
(107, 'A4 Copier Paper Ream', 4, NULL, 450.00), -- Product without supplier (for LEFT/FULL JOIN)
(108, 'Webcam 1080p HD', 3, 30, 3200.00);     -- Never ordered product

INSERT INTO customers (customer_id, customer_name, email, city) VALUES
(1, 'Aarav Sharma', 'aarav@shop.com', 'Chennai'),
(2, 'Bhavya Nair', 'bhavya@shop.com', 'Bengaluru'),
(3, 'Chirag Patel', 'chirag@shop.com', 'Ahmedabad'),
(4, 'Divya Iyer', 'divya@shop.com', 'Mumbai'),
(5, 'Eshan Verma', 'eshan@shop.com', 'Delhi'),      -- No orders
(6, 'Farah Khan', 'farah@shop.com', 'Hyderabad');   -- No orders

INSERT INTO orders (order_id, customer_id, order_date, status) VALUES
(1001, 1, '2026-03-01', 'COMPLETED'),
(1002, 1, '2026-03-10', 'COMPLETED'),
(1003, 2, '2026-03-05', 'COMPLETED'),
(1004, 3, '2026-03-12', 'COMPLETED'),
(1005, 4, '2026-03-15', 'CANCELLED'),
(1006, 2, '2026-03-18', 'PENDING');

INSERT INTO order_items (order_item_id, order_id, product_id, quantity, line_total) VALUES
(1, 1001, 101, 1, 28000.00),
(2, 1001, 106, 2, 11000.00),
(3, 1002, 103, 1, 18500.00),
(4, 1003, 104, 1, 24000.00),
(5, 1003, 102, 1, 12000.00),
(6, 1004, 105, 2, 19000.00),
(7, 1005, 107, 4, 1800.00),
(8, 1006, 107, 2, 900.00);

INSERT INTO employees (emp_id, emp_name, role_title, manager_id) VALUES
(1, 'Vikram Malhotra', 'VP Operations', NULL),
(2, 'Ananya Rao', 'Engineering Manager', 1),
(3, 'Rohan Verma', 'Fulfillment Lead', 1),
(4, 'Sneha Gupta', 'Senior Software Engineer', 2),
(5, 'Kabir Joshi', 'Database Engineer', 2),
(6, 'Meera Nair', 'Warehouse Supervisor', 3);
