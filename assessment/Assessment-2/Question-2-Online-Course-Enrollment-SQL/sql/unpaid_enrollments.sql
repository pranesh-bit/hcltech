-- Task 13: Identify students who have enrolled (ACTIVE/COMPLETED) but not completed payment
SELECT s.student_id,
       s.student_name,
       s.email,
       c.course_name,
       e.enrollment_id,
       COALESCE(latest.payment_status, 'NOT_INITIATED') AS latest_payment_status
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
) latest ON e.enrollment_id = latest.enrollment_id AND latest.attempt_rank = 1
WHERE e.status IN ('ACTIVE', 'COMPLETED')
  AND NOT EXISTS (
      SELECT 1
      FROM Payment p
      WHERE p.enrollment_id = e.enrollment_id
        AND p.payment_status = 'SUCCESS'
  )
ORDER BY s.student_id, e.enrollment_id;
