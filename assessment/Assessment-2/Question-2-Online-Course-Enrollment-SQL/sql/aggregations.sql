-- Task 7: Generate a course-wise enrollment report using GROUP BY and COUNT()
SELECT c.course_id,
       c.course_name,
       c.category,
       COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category
ORDER BY total_enrollments DESC, c.course_id ASC;

-- Task 8: Display courses having more than three enrollments using HAVING
SELECT c.course_id,
       c.course_name,
       COUNT(e.enrollment_id) AS enrollment_count
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3
ORDER BY enrollment_count DESC, c.course_id ASC;

-- Task 9: Calculate total revenue collected from successful payments using SUM()
SELECT COALESCE(SUM(amount), 0.00) AS total_successful_revenue
FROM Payment
WHERE payment_status = 'SUCCESS';
