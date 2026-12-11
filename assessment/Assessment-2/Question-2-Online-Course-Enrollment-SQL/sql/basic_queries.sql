-- Task 3: Retrieve students belonging to a particular department using WHERE
SELECT student_id, student_name, department, email, admission_date
FROM Student
WHERE department = 'CSE'
ORDER BY student_id;

-- Task 4: Display courses with fees between 5,000 and 20,000 using BETWEEN
SELECT course_id, course_name, category, course_fee
FROM Course
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee ASC, course_id ASC;
