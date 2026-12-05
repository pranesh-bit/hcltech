# Day 18 — Normalisation Workshop: `college_registrations` (UNF to 3NF)

## 1. Starting Unnormalized Table (UNF)

Assume a college office stores everything inside one flat spreadsheet named **`college_registrations`**:

| reg_id | student_id | student_name | student_email | student_phone | dept_code | dept_name | courses_list | faculty_list | fee_amounts | total_fee |
|---|---|---|---|---|---|---|---|---|---|---|
| R01 | S101 | Aarav Sharma | aarav@college.edu | 9845011111 | CSE | Computer Science | CS101:DBMS, CS102:OS | Dr. Rao, Prof. Nair | 5000, 4500 | 9500 |
| R02 | S102 | Diya Nair | diya@college.edu | 9845022222 | ECE | Electronics | EC201:Signals | Dr. Menon | 4800 | 4800 |
| R03 | S101 | Aarav Sharma | aarav@college.edu | 9845011111 | CSE | Computer Science | CS103:Networks | Dr. Rao | 5200 | 5200 |

### Anomalies Present in the Flat Table
1. **Insertion Anomaly:** Cannot add a new course (e.g., `CS104: Java`) or faculty member unless a student registers for it.
2. **Update Anomaly:** If `Aarav Sharma` changes his phone number or `Dr. Rao` changes office/email, multiple rows must be updated; missing one creates inconsistent data.
3. **Deletion Anomaly:** Deleting `R02` (`Diya Nair`) permanently erases all knowledge of course `EC201: Signals`, its fee (`4800`), and faculty `Dr. Menon`.

---

## 2. First Normal Form (1NF) — Atomic Values & No Repeating Groups

### Rules Applied
- Eliminate multi-valued / comma-separated columns (`courses_list`, `faculty_list`, `fee_amounts`).
- Ensure every cell holds a single atomic value and every row is uniquely identifiable.
- **Primary Key:** Composite key `(reg_id, course_code)` (or surrogate `registration_line_id`).

| reg_id | course_code | student_id | student_name | student_email | student_phone | dept_code | dept_name | course_title | course_fee | faculty_id | faculty_name | reg_date |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| R01 | CS101 | S101 | Aarav Sharma | aarav@college.edu | 9845011111 | CSE | Computer Science | DBMS | 5000 | F01 | Dr. Rao | 2026-08-01 |
| R01 | CS102 | S101 | Aarav Sharma | aarav@college.edu | 9845011111 | CSE | Computer Science | OS | 4500 | F02 | Prof. Nair | 2026-08-01 |
| R02 | EC201 | S102 | Diya Nair | diya@college.edu | 9845022222 | ECE | Electronics | Signals | 4800 | F03 | Dr. Menon | 2026-08-02 |
| R03 | CS103 | S101 | Aarav Sharma | aarav@college.edu | 9845011111 | CSE | Computer Science | Networks | 5200 | F01 | Dr. Rao | 2026-08-05 |

*(Remaining issue: partial dependencies on `reg_id` and `course_code`, plus transitive dependencies.)*

---

## 3. Second Normal Form (2NF) — Remove Partial Dependencies

### Rules Applied
- Already in 1NF.
- Every non-key attribute must depend on the **entire** composite primary key `(reg_id, course_code)`, not just part of it:
  - `student_id`, `student_name`, `student_email`, `student_phone`, `dept_code`, `dept_name`, `reg_date` depend **only on `reg_id`** (not on `course_code`).
  - `course_title`, `course_fee`, `faculty_id`, `faculty_name` depend **only on `course_code`** (not on `reg_id`).

### Decomposed Tables (2NF)
1. **`registrations`**(`reg_id` PK, `student_id`, `student_name`, `student_email`, `student_phone`, `dept_code`, `dept_name`, `reg_date`)
2. **`courses`**(`course_code` PK, `course_title`, `course_fee`, `faculty_id`, `faculty_name`)
3. **`registration_courses`**(`reg_id` PK/FK, `course_code` PK/FK, `fee_charged`) — *M:N junction table!*

*(Remaining issue: transitive dependencies! In `registrations`, `reg_id -> student_id -> student_name, student_email, dept_code -> dept_name`. In `courses`, `course_code -> faculty_id -> faculty_name`.)*

---

## 4. Third Normal Form (3NF) — Remove Transitive Dependencies

### Rules Applied
- Already in 2NF.
- Every non-key attribute must depend **only on the primary key** ("the key, the whole key, and nothing but the key"):
  - Extract `departments` (`dept_code -> dept_name`) out of `students`.
  - Extract `students` (`student_id -> student_name, student_email, student_phone, dept_code`) out of `registrations`.
  - Extract `faculty` (`faculty_id -> faculty_name, faculty_email, dept_code`) out of `courses`.

### Final 3NF Tables & Key Justifications

| Table | Primary Key (PK) | Candidate Keys | Foreign Keys (FK) | Justification |
|---|---|---|---|---|
| **`departments`** | `dept_code` | `dept_code`, `dept_name` (UNIQUE) | — | Prevents repeating `dept_name` on every student/faculty row. |
| **`students`** | `student_id` | `student_id`, `student_email` (UNIQUE) | `dept_code` -> `departments(dept_code)` | Stores each student once (`1:N` from `departments`). `student_email` is a natural candidate key. |
| **`faculty`** | `faculty_id` | `faculty_id`, `faculty_email` (UNIQUE) | `dept_code` -> `departments(dept_code)` | Stores each instructor once (`1:N` from `departments`). |
| **`courses`** | `course_code` | `course_code` | `faculty_id` -> `faculty(faculty_id)` | Stores course catalog and standard `course_fee` independently of student registrations. |
| **`registrations`** | `reg_id` | `reg_id` | `student_id` -> `students(student_id)` | Represents one registration header per student term (`1:N` from `students`). |
| **`registration_courses`** | `(reg_id, course_code)` | `(reg_id, course_code)` | `reg_id` -> `registrations(reg_id)`, `course_code` -> `courses(course_code)` | Junction table resolving `M:N` between `registrations` and `courses`; stores `fee_charged` snapshot at enrollment time. |

---

## 5. `college_registrations` 3NF ER Diagram

```mermaid
erDiagram
    DEPARTMENTS ||--o{ STUDENTS : "enrolls"
    DEPARTMENTS ||--o{ FACULTY : "employs"
    FACULTY ||--o{ COURSES : "teaches"
    STUDENTS ||--o{ REGISTRATIONS : "submits"
    REGISTRATIONS ||--|{ REGISTRATION_COURSES : "includes"
    COURSES ||--o{ REGISTRATION_COURSES : "listed_in"

    DEPARTMENTS {
        varchar dept_code PK
        varchar dept_name UK
    }

    STUDENTS {
        varchar student_id PK
        varchar student_name
        varchar student_email UK
        varchar student_phone
        varchar dept_code FK
    }

    FACULTY {
        varchar faculty_id PK
        varchar faculty_name
        varchar faculty_email UK
        varchar dept_code FK
    }

    COURSES {
        varchar course_code PK
        varchar course_title
        decimal course_fee
        varchar faculty_id FK
    }

    REGISTRATIONS {
        varchar reg_id PK
        varchar student_id FK
        date reg_date
    }

    REGISTRATION_COURSES {
        varchar reg_id PK,FK
        varchar course_code PK,FK
        decimal fee_charged
    }
```

SQL implementation is available in [`sql/college_registrations_3nf.sql`](./sql/college_registrations_3nf.sql).
