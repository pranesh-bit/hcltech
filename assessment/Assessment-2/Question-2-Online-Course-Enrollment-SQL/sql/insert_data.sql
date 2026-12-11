-- Seed Data: 12 Students, 6 Courses, 16 Enrollments, 16 Payment Attempts

-- 12 Students (11 & 12 have NO enrollments for LEFT JOIN testing)
INSERT INTO Student (student_id, student_name, department, email, admission_date) VALUES
(1, 'Aarav Sharma', 'CSE', 'aarav.sharma@college.edu', '2025-08-01'),
(2, 'Ananya Iyer', 'CSE', 'ananya.iyer@college.edu', '2025-08-02'),
(3, 'Arjun Mehta', 'ECE', 'arjun.mehta@college.edu', '2025-08-03'),
(4, 'Bhavya Nair', 'IT', 'bhavya.nair@college.edu', '2025-08-04'),
(5, 'Chirag Patel', 'MECH', 'chirag.patel@college.edu', '2025-08-05'),
(6, 'Divya Menon', 'ECE', 'divya.menon@college.edu', '2025-08-06'),
(7, 'Eshan Verma', 'CSE', 'eshan.verma@college.edu', '2025-08-07'),
(8, 'Farah Khan', 'IT', 'farah.khan@college.edu', '2025-08-08'),
(9, 'Gauri Deshmukh', 'MECH', 'gauri.d@college.edu', '2025-08-09'),
(10, 'Ishita Bose', 'CSE', 'ishita.bose@college.edu', '2025-08-10'),
(11, 'Harsh Vardhan', 'ECE', 'harsh.v@college.edu', '2025-08-11'),
(12, 'Kabir Joshi', 'IT', 'kabir.joshi@college.edu', '2025-08-12');

-- 6 Courses (fees < 5,000, between 5,000-20,000, and > 20,000)
INSERT INTO Course (course_id, course_name, category, course_fee) VALUES
(101, 'Core Java & Spring Boot', 'Backend Engineering', 15000.00),
(102, 'Database Design & MySQL', 'Data Engineering', 8500.00),
(103, 'Git & Agile Fundamentals', 'Developer Tools', 3500.00),
(104, 'Cloud Architecture & Microservices', 'Cloud', 24000.00),
(105, 'Full Stack Web with React', 'Frontend Engineering', 12000.00),
(106, 'Data Structures & Algorithms', 'Computer Science', 9500.00);

-- 16 Enrollments (Course 101 has 5, Course 102 has 4 -> both > 3; 6 students enrolled in multiple courses)
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
(1001, 1, 101, '2026-01-10', 'ACTIVE'),
(1002, 1, 102, '2026-01-12', 'COMPLETED'),
(1003, 2, 101, '2026-01-14', 'ACTIVE'),
(1004, 2, 105, '2026-01-15', 'ACTIVE'),
(1005, 3, 102, '2026-01-16', 'ACTIVE'),
(1006, 4, 101, '2026-01-18', 'COMPLETED'),
(1007, 4, 104, '2026-01-20', 'ACTIVE'),
(1008, 5, 103, '2026-01-22', 'COMPLETED'),
(1009, 6, 102, '2026-01-24', 'ACTIVE'),
(1010, 7, 101, '2026-01-25', 'ACTIVE'),
(1011, 7, 106, '2026-01-26', 'ACTIVE'),
(1012, 8, 105, '2026-01-27', 'ACTIVE'),
(1013, 8, 102, '2026-01-28', 'ACTIVE'),
(1014, 9, 106, '2026-01-29', 'ACTIVE'),
(1015, 10, 101, '2026-02-01', 'ACTIVE'),
(1016, 10, 104, '2026-02-02', 'ACTIVE');

-- 16 Payment Attempts:
-- Enrollment 1010 had a FAILED attempt (5016) followed by a SUCCESS retry (5010)
-- Enrollment 1011 is PENDING, Enrollment 1014 FAILED, Enrollment 1016 has NO payment row yet
INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
(5001, 1001, 15000.00, '2026-01-10', 'SUCCESS'),
(5002, 1002, 8500.00, '2026-01-12', 'SUCCESS'),
(5003, 1003, 15000.00, '2026-01-14', 'SUCCESS'),
(5004, 1004, 12000.00, '2026-01-15', 'SUCCESS'),
(5005, 1005, 8500.00, '2026-01-16', 'SUCCESS'),
(5006, 1006, 15000.00, '2026-01-18', 'SUCCESS'),
(5007, 1007, 24000.00, '2026-01-20', 'SUCCESS'),
(5008, 1008, 3500.00, '2026-01-22', 'SUCCESS'),
(5009, 1009, 8500.00, '2026-01-24', 'SUCCESS'),
(5016, 1010, 15000.00, '2026-01-25', 'FAILED'),
(5010, 1010, 15000.00, '2026-01-26', 'SUCCESS'),
(5011, 1011, 9500.00, '2026-01-26', 'PENDING'),
(5012, 1012, 12000.00, '2026-01-27', 'SUCCESS'),
(5013, 1013, 8500.00, '2026-01-28', 'SUCCESS'),
(5014, 1014, 9500.00, '2026-01-29', 'FAILED'),
(5015, 1015, 15000.00, '2026-02-01', 'SUCCESS');
