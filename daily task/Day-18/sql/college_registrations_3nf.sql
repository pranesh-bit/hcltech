-- Day 18 Normalization Workshop: college_registrations (Final 3NF MySQL DDL)

CREATE TABLE departments (
    dept_code VARCHAR(10) PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE students (
    student_id VARCHAR(20) PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    student_email VARCHAR(150) NOT NULL UNIQUE,
    student_phone VARCHAR(15),
    dept_code VARCHAR(10) NOT NULL,
    CONSTRAINT fk_students_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE faculty (
    faculty_id VARCHAR(20) PRIMARY KEY,
    faculty_name VARCHAR(100) NOT NULL,
    faculty_email VARCHAR(150) NOT NULL UNIQUE,
    dept_code VARCHAR(10) NOT NULL,
    CONSTRAINT fk_faculty_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE courses (
    course_code VARCHAR(20) PRIMARY KEY,
    course_title VARCHAR(150) NOT NULL,
    course_fee DECIMAL(10, 2) NOT NULL,
    faculty_id VARCHAR(20) NOT NULL,
    CONSTRAINT fk_courses_faculty FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id)
);

CREATE TABLE registrations (
    reg_id VARCHAR(20) PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    reg_date DATE NOT NULL,
    CONSTRAINT fk_registrations_student FOREIGN KEY (student_id) REFERENCES students(student_id)
);

-- M:N junction table resolving registrations <-> courses
CREATE TABLE registration_courses (
    reg_id VARCHAR(20) NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    fee_charged DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (reg_id, course_code),
    CONSTRAINT fk_reg_courses_reg FOREIGN KEY (reg_id) REFERENCES registrations(reg_id),
    CONSTRAINT fk_reg_courses_course FOREIGN KEY (course_code) REFERENCES courses(course_code)
);
