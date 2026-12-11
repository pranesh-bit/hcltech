-- Task 10: Create a VIEW displaying student name, course name, enrollment date, and payment status
-- Uses ROW_NUMBER() so multiple payment retry attempts never produce duplicate enrollment rows
CREATE OR REPLACE VIEW vw_student_course_payment_summary AS
SELECT s.student_name,
       c.course_name,
       e.enrollment_date,
       COALESCE(p.payment_status, 'UNPAID') AS payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c ON e.course_id = c.course_id
LEFT JOIN (
    SELECT enrollment_id,
           payment_status,
           ROW_NUMBER() OVER (
               PARTITION BY enrollment_id
               ORDER BY payment_date DESC, payment_id DESC
           ) AS attempt_rank
    FROM Payment
) p ON e.enrollment_id = p.enrollment_id AND p.attempt_rank = 1;

SELECT student_name, course_name, enrollment_date, payment_status
FROM vw_student_course_payment_summary
ORDER BY student_name, course_name;

-- Task 11: Create an INDEX to improve student enrollment search performance
CREATE INDEX idx_enrollment_student_course ON Enrollment (student_id, course_id);

EXPLAIN SELECT enrollment_id, student_id, course_id, enrollment_date, status
FROM Enrollment
WHERE student_id = 1;
