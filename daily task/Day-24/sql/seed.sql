-- Day 24: Assessment 2 - Seed Dataset

INSERT INTO products (product_code, product_name, product_type, description, coverage_limit, base_premium, active) VALUES
('HLT-STD-500', 'Health Shield Standard', 'HEALTH', 'Standard hospitalization plan', 500000.00, 10000.00, TRUE),
('HLT-FAM-10L', 'Family Health Floater', 'HEALTH', 'Family floater health plan', 1000000.00, 18000.00, TRUE),
('MTR-COMP-10L', 'Motor Drive Comprehensive', 'MOTOR', 'Comprehensive vehicle cover', 1000000.00, 15000.00, TRUE),
('LIF-TERM-50L', 'Life Secure Term Plan', 'LIFE', 'Pure term life protection', 5000000.00, 25000.00, TRUE),
('MTR-OLD-3L', 'Legacy Two-Wheeler Plan', 'MOTOR', 'Inactive legacy plan', 300000.00, 4500.00, FALSE);

INSERT INTO customers (full_name, email, phone, address, created_at) VALUES
('Aarav Sharma', 'aarav.sharma@example.com', '9876543210', 'Bengaluru', '2026-09-25 10:00:00'),
('Priya Nair', 'priya.nair@example.com', '9845011223', 'Kochi', '2026-10-10 11:15:00'),
('Karthik Subramanian', 'karthik.s@example.com', '9444012345', 'Chennai', '2026-10-15 09:30:00'),
('Sneha Patel', 'sneha.patel@example.com', '9825098765', 'Ahmedabad', '2026-11-01 14:20:00'),
('Rohan Kulkarni', 'rohan.k@example.com', '9765432109', 'Pune', '2026-12-10 16:45:00');

INSERT INTO quotes (quote_code, customer_id, product_id, sum_insured, quoted_premium, status, valid_until) VALUES
('QUO-1001', 1, 1, 250000.00, 5000.00, 'ACCEPTED', '2027-01-28 10:00:00'),
('QUO-1002', 2, 3, 600000.00, 9000.00, 'ACCEPTED', '2027-01-28 11:00:00'),
('QUO-1003', 3, 4, 3000000.00, 15000.00, 'ACCEPTED', '2027-01-20 12:00:00'),
('QUO-1004', 4, 2, 500000.00, 9000.00, 'ACCEPTED', '2027-01-09 15:00:00'),
('QUO-1005', 1, 3, 400000.00, 6000.00, 'ACCEPTED', '2027-01-13 09:00:00'),
('QUO-1006', 2, 1, 200000.00, 4000.00, 'EXPIRED', '2026-10-31 09:00:00');

INSERT INTO policies (policy_number, quote_id, customer_id, product_id, sum_insured, remaining_coverage, premium_amount, start_date, end_date, status) VALUES
('POL-HLT-1001', 1, 1, 1, 250000.00, 150000.00, 5000.00, '2026-10-01', '2027-10-01', 'ACTIVE'),
('POL-MOT-1002', 2, 2, 3, 600000.00, 570000.00, 9000.00, '2026-11-01', '2027-11-01', 'ACTIVE'),
('POL-LIF-1003', 3, 3, 4, 3000000.00, 3000000.00, 15000.00, '2025-01-01', '2026-01-01', 'EXPIRED'),
('POL-HLT-1004', 4, 4, 2, 500000.00, 500000.00, 9000.00, '2026-12-01', '2027-12-01', 'ACTIVE'),
('POL-MOT-1005', 5, 1, 3, 400000.00, 400000.00, 6000.00, '2026-12-10', '2027-12-10', 'ACTIVE');

INSERT INTO claims (claim_number, policy_id, claim_amount, approved_amount, description, incident_date, priority, status, decision_reason) VALUES
('CLM-1001', 1, 50000.00, 40000.00, 'Appendectomy hospitalization', '2026-11-10', 'URGENT', 'SETTLED', 'Approved minus deductible'),
('CLM-1002', 1, 65000.00, 60000.00, 'Cardiac diagnostic', '2026-12-01', 'HIGH', 'APPROVED', 'Approved minus consumables'),
('CLM-1003', 1, 12000.00, 0.00, 'Cosmetic dental', '2026-11-20', 'NORMAL', 'REJECTED', 'Excluded cosmetic procedure'),
('CLM-1004', 2, 35000.00, 30000.00, 'Front bumper repair', '2026-12-05', 'NORMAL', 'SETTLED', 'Verified garage invoice'),
('CLM-1005', 2, 18000.00, NULL, 'Windshield crack', '2026-12-10', 'LOW', 'UNDER_REVIEW', NULL),
('CLM-1006', 4, 22000.00, NULL, 'Diagnostic admission', '2026-12-14', 'HIGH', 'SUBMITTED', NULL);

INSERT INTO settlements (claim_id, amount_paid, payment_date, payment_reference, status) VALUES
(1, 40000.00, '2026-11-15 14:30:00', 'SET-PAY-1001', 'COMPLETED'),
(4, 30000.00, '2026-12-08 11:00:00', 'SET-PAY-1002', 'COMPLETED');
