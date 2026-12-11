-- Task 12: Transaction COMMIT & ROLLBACK Demonstrations

-- A. COMMIT: Record a successful payment for Enrollment 1016 and commit permanently
START TRANSACTION;
INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (5017, 1016, 24000.00, '2026-02-03', 'SUCCESS');
COMMIT;

-- Verify committed payment persists
SELECT payment_id, enrollment_id, amount, payment_status
FROM Payment
WHERE payment_id = 5017;

-- B. ROLLBACK: Stage an accidental fee update, inspect it, and roll it back cleanly
START TRANSACTION;
UPDATE Course
SET course_fee = 1.00
WHERE course_id = 101;
ROLLBACK;

-- Verify original course fee (15000.00) remains intact
SELECT course_id, course_name, course_fee
FROM Course
WHERE course_id = 101;
