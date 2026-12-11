-- Task 5: Retrieve students enrolled in multiple courses using INNER JOIN
SELECT s.student_id,
       s.student_name,
       s.department,
       COUNT(DISTINCT e.course_id) AS enrolled_courses_count
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name, s.department
HAVING COUNT(DISTINCT e.course_id) > 1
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
