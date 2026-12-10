-- Assessment 2 Question 2: Required SQL Queries, View & Transaction Demonstrations

-- Task 3: Retrieve students belonging to a particular department using WHERE
SELECT student_id, student_name, department, email, admission_date
FROM Student
WHERE department = 'CSE'
ORDER BY student_id;

-- Task 4: Display courses with fees between 5,000 and 20,000 using BETWEEN
SELECT course_id, course_name, category, course_fee
FROM Course
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee ASC;

-- Task 5: Retrieve students enrolled in multiple courses using INNER JOIN
SELECT s.student_id,
       s.student_name,
       s.department,
       COUNT(e.enrollment_id) AS enrolled_courses_count
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name, s.department
HAVING COUNT(e.enrollment_id) > 1
ORDER BY enrolled_courses_count DESC, s.student_id ASC;

-- Task 6: Display all students, including those who have not enrolled in any course, using LEFT JOIN
SELECT s.student_id,
       s.student_name,
       s.department,
       e.enrollment_id,
       c.course_name,
       e.enrollment_date
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c ON e.course_id = c.course_id
ORDER BY s.student_id ASC, e.enrollment_id ASC;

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
ORDER BY enrollment_count DESC;

-- Task 9: Calculate total revenue collected from successful payments using SUM()
SELECT SUM(amount) AS total_successful_revenue
FROM Payment
WHERE payment_status = 'SUCCESS';

-- Task 10: Create a VIEW displaying student name, course name, enrollment date, and payment status
CREATE OR REPLACE VIEW vw_student_course_payment_summary AS
SELECT s.student_name,
       c.course_name,
       e.enrollment_date,
       COALESCE(p.payment_status, 'UNPAID') AS payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id;

-- Task 13: Identify students who have enrolled but not completed payment (PENDING, FAILED, or no payment record)
SELECT s.student_id,
       s.student_name,
       s.email,
       c.course_name,
       e.enrollment_id,
       COALESCE(p.payment_status, 'NOT_INITIATED') AS payment_status
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id
WHERE p.payment_id IS NULL OR p.payment_status <> 'SUCCESS'
ORDER BY s.student_id, e.enrollment_id;

-- Task 12A: Transaction COMMIT demonstration (complete payment for Enrollment 1016)
START TRANSACTION;
INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (5016, 1016, 24000.00, '2026-02-03', 'SUCCESS');
COMMIT;

-- Task 12B: Transaction ROLLBACK demonstration (revert accidental fee modification)
START TRANSACTION;
UPDATE Course
SET course_fee = 1.00
WHERE course_id = 101;
ROLLBACK;
