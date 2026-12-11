-- Assignment 5 Tasks 3, 4, 5 & 6: SELECT Filtering, Joins, Course-Wise Aggregation, and Transactions

-- Task 3A (WHERE): Retrieve students in the Computer Science department
SELECT student_id, student_name, department, email
FROM Student
WHERE department = 'Computer Science'
ORDER BY student_id;

-- Task 3B (IN): Retrieve students in Computer Science or Information Technology
SELECT student_id, student_name, department
FROM Student
WHERE department IN ('Computer Science', 'Information Technology')
ORDER BY department, student_id;

-- Task 3C (BETWEEN): Retrieve courses with fee between 5,000 and 18,000
SELECT course_id, course_name, category, course_fee
FROM Course
WHERE course_fee BETWEEN 5000.00 AND 18000.00
ORDER BY course_fee ASC;

-- Task 3D (LIKE): Retrieve students whose names start with 'A'
SELECT student_id, student_name, department
FROM Student
WHERE student_name LIKE 'A%'
ORDER BY student_name;

-- Task 4A (INNER JOIN): Display enrolled student-course details
SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       e.enrollment_date,
       e.grade_score,
       e.status
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_id;

-- Task 4B (LEFT JOIN): Display all students including those with zero enrollments
SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       e.status
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_id;

-- Task 5 (GROUP BY, HAVING, COUNT, AVG): Course-wise enrollment & average score report (courses with >= 2 enrollments)
SELECT c.course_id,
       c.course_name,
       c.category,
       COUNT(e.enrollment_id) AS enrollment_count,
       ROUND(AVG(e.grade_score), 2) AS average_score
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category
HAVING COUNT(e.enrollment_id) >= 2
ORDER BY enrollment_count DESC, average_score DESC;

-- Task 6A (COMMIT): Enroll student 11 (Harsh Vardhan) into course 105 and commit permanently
START TRANSACTION;
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, grade_score, status)
VALUES (1017, 11, 105, '2026-02-05', 83.00, 'ACTIVE');
COMMIT;

-- Task 6B (ROLLBACK): Update course 101 fee accidentally inside a transaction, then roll back
START TRANSACTION;
UPDATE Course
SET course_fee = 1.00
WHERE course_id = 101;
ROLLBACK;
