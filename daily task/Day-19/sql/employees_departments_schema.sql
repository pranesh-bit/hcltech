-- Day 19 Daily Task: Employees & Departments Schema (MySQL 8.0 DDL)
-- Covers: INT, VARCHAR, DECIMAL, DATE, BOOLEAN, DATETIME, PK, FK, UNIQUE, CHECK

CREATE TABLE departments (
    dept_id INT PRIMARY KEY,
    dept_code VARCHAR(10) NOT NULL UNIQUE,
    dept_name VARCHAR(60) NOT NULL UNIQUE,
    location VARCHAR(50) NOT NULL,
    annual_budget DECIMAL(14, 2) NOT NULL
);

CREATE TABLE employees (
    emp_id INT PRIMARY KEY,
    emp_code VARCHAR(15) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE,
    dept_id INT NOT NULL,
    job_title VARCHAR(80) NOT NULL,
    salary DECIMAL(12, 2) NOT NULL,
    bonus DECIMAL(10, 2),
    hire_date DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_employees_dept FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);
