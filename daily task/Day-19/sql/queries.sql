-- Day 19 Daily Task: 12 Filtering/Sorting Queries & Safe Transactional Updates

-- Q1: Employees earning salary BETWEEN 80,000 AND 120,000 ordered descending
SELECT emp_id, emp_code, full_name, dept_id, salary
FROM employees
WHERE salary BETWEEN 80000.00 AND 120000.00
ORDER BY salary DESC, emp_id ASC;

-- Q2: Employees whose names start with 'A' (LIKE 'A%')
SELECT emp_id, full_name, job_title, salary
FROM employees
WHERE full_name LIKE 'A%'
ORDER BY full_name ASC;

-- Q3: Employees in Engineering (10), Claims Operations (40), or Underwriting (50) using IN
SELECT emp_id, full_name, dept_id, job_title, salary
FROM employees
WHERE dept_id IN (10, 40, 50)
ORDER BY dept_id ASC, salary DESC;

-- Q4: Employees missing an email address (IS NULL)
SELECT emp_id, emp_code, full_name, dept_id
FROM employees
WHERE email IS NULL
ORDER BY emp_id ASC;

-- Q5: Employees with a non-null bonus (IS NOT NULL) sorted by bonus descending, top 5
SELECT emp_id, full_name, salary, bonus
FROM employees
WHERE bonus IS NOT NULL
ORDER BY bonus DESC, emp_id ASC
LIMIT 5;

-- Q6: Inactive employees (active = FALSE)
SELECT emp_id, full_name, dept_id, hire_date
FROM employees
WHERE active = FALSE
ORDER BY emp_id ASC;

-- Q7: Top 5 highest-paid active employees using ORDER BY + LIMIT
SELECT emp_id, full_name, job_title, salary
FROM employees
WHERE active = TRUE
ORDER BY salary DESC, emp_id ASC
LIMIT 5;

-- Q8: Employees hired in 2023 or later (hire_date >= '2023-01-01')
SELECT emp_id, full_name, hire_date, dept_id
FROM employees
WHERE hire_date >= '2023-01-01'
ORDER BY hire_date ASC;

-- Q9: Job titles containing 'Analyst' or 'Officer' using LIKE
SELECT emp_id, full_name, job_title, salary
FROM employees
WHERE job_title LIKE '%Analyst%' OR job_title LIKE '%Officer%'
ORDER BY emp_id ASC;

-- Q10: Employees NOT in Finance (20) or HR (30) earning > 100,000
SELECT emp_id, full_name, dept_id, salary
FROM employees
WHERE dept_id NOT IN (20, 30) AND salary > 100000.00
ORDER BY salary DESC;

-- Q11: Employees whose email belongs to '@company.com' and bonus IS NULL
SELECT emp_id, full_name, email, salary
FROM employees
WHERE email LIKE '%@company.com' AND bonus IS NULL
ORDER BY emp_id ASC;

-- Q12: Pagination example — second page of 5 employees ordered by emp_id (LIMIT 5 OFFSET 5)
SELECT emp_id, emp_code, full_name, salary
FROM employees
ORDER BY emp_id ASC
LIMIT 5 OFFSET 5;

-- Safe Transaction Practice 1: Update salary with WHERE inside a transaction and ROLLBACK
START TRANSACTION;
UPDATE employees
SET salary = salary * 1.10
WHERE dept_id = 40 AND active = TRUE;
ROLLBACK;

-- Safe Transaction Practice 2: Assign missing bonus for a specific employee and COMMIT
START TRANSACTION;
UPDATE employees
SET bonus = 4000.00
WHERE emp_id = 109 AND bonus IS NULL;
COMMIT;

-- Safe Delete Practice: Remove inactive employee only with explicit primary-key WHERE (rolled back in demo)
START TRANSACTION;
DELETE FROM employees
WHERE emp_id = 129 AND active = FALSE;
ROLLBACK;
