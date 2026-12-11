-- Assignment 5 Task 2: Insert at least 10 student records (12), 5 course records (6), and 16 enrollments

-- 12 Students (Students 11 & 12 intentionally have no enrollments for LEFT JOIN demonstration)
INSERT INTO Student (student_id, student_name, department, email, admission_date) VALUES
(1, 'Aarav Sharma', 'Computer Science', 'aarav.sharma@hcluni.edu', '2025-08-01'),
(2, 'Ananya Iyer', 'Computer Science', 'ananya.iyer@hcluni.edu', '2025-08-02'),
(3, 'Arjun Mehta', 'Electronics', 'arjun.mehta@hcluni.edu', '2025-08-03'),
(4, 'Bhavya Nair', 'Information Technology', 'bhavya.nair@hcluni.edu', '2025-08-04'),
(5, 'Chirag Patel', 'Mechanical', 'chirag.patel@hcluni.edu', '2025-08-05'),
(6, 'Divya Menon', 'Electronics', 'divya.menon@hcluni.edu', '2025-08-06'),
(7, 'Eshan Verma', 'Computer Science', 'eshan.verma@hcluni.edu', '2025-08-07'),
(8, 'Farah Khan', 'Information Technology', 'farah.khan@hcluni.edu', '2025-08-08'),
(9, 'Gauri Deshmukh', 'Mechanical', 'gauri.d@hcluni.edu', '2025-08-09'),
(10, 'Ishita Bose', 'Computer Science', 'ishita.bose@hcluni.edu', '2025-08-10'),
(11, 'Harsh Vardhan', 'Electronics', 'harsh.v@hcluni.edu', '2025-08-11'),
(12, 'Kabir Joshi', 'Information Technology', 'kabir.joshi@hcluni.edu', '2025-08-12');

-- 6 Courses
INSERT INTO Course (course_id, course_name, category, credits, course_fee) VALUES
(101, 'Core Java & Spring Boot', 'Backend', 4, 15000.00),
(102, 'Database Systems & SQL', 'Data', 4, 9500.00),
(103, 'Git & DevOps Essentials', 'Tooling', 2, 4000.00),
(104, 'Cloud Native Microservices', 'Cloud', 4, 22000.00),
(105, 'React & Modern Frontend', 'Frontend', 3, 12000.00),
(106, 'Data Structures & Algorithms', 'Core CS', 4, 10500.00);

-- 16 Enrollments
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, grade_score, status) VALUES
(1001, 1, 101, '2026-01-10', 91.50, 'COMPLETED'),
(1002, 1, 102, '2026-01-12', 88.00, 'COMPLETED'),
(1003, 2, 101, '2026-01-14', 84.00, 'ACTIVE'),
(1004, 2, 105, '2026-01-15', 79.50, 'ACTIVE'),
(1005, 3, 102, '2026-01-16', 74.00, 'ACTIVE'),
(1006, 4, 101, '2026-01-18', 93.00, 'COMPLETED'),
(1007, 4, 104, '2026-01-20', 89.00, 'ACTIVE'),
(1008, 5, 103, '2026-01-22', 71.00, 'COMPLETED'),
(1009, 6, 102, '2026-01-24', 82.50, 'ACTIVE'),
(1010, 7, 101, '2026-01-25', 95.00, 'COMPLETED'),
(1011, 7, 106, '2026-01-26', 90.00, 'ACTIVE'),
(1012, 8, 105, '2026-01-27', 85.00, 'ACTIVE'),
(1013, 8, 102, '2026-01-28', 81.00, 'ACTIVE'),
(1014, 9, 106, '2026-01-29', 76.50, 'ACTIVE'),
(1015, 10, 101, '2026-02-01', 87.50, 'ACTIVE'),
(1016, 10, 104, '2026-02-02', 86.00, 'ACTIVE');
