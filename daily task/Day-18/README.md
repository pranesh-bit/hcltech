# Day 18 — Relational Database Concepts (Keys, Normalization 1NF–3NF & ER Modeling)

## 1. Objective
Master core relational database design principles:
- Tables, **Primary Keys**, **Candidate Keys**, and **Foreign Keys**.
- Relationship cardinalities: **`1:1`**, **`1:N`**, and **`M:N`** (resolved with junction tables).
- Step-by-step normalization (**`1NF` $\to$ `2NF` $\to$ `3NF`**) eliminating insertion, update, and deletion anomalies.
- Choosing between **RDBMS** and **NoSQL**.
- Applying 3NF + ER modeling to both the **`college_registrations` workshop** and the **Insurance Policy & Claims Management System**.

---

## 2. Directory Structure
```text
Day-18/
├── README.md
├── normalisation-worksheet.md
├── project-er-diagram.md
└── sql/
    ├── college_registrations_3nf.sql
    └── insurance_schema_3nf.sql
```

---

## 3. Core RDBMS Concepts Summary

### Keys
- **Candidate Key:** Any minimal column (or column set) that uniquely identifies a row (e.g., `customer_id`, `email` in `customers`).
- **Primary Key (`PK`):** The chosen candidate key used as the table's main identifier (`NOT NULL`, `UNIQUE`).
- **Foreign Key (`FK`):** Column(s) referencing a primary/unique key in another table to enforce referential integrity.

### Relationship Cardinalities
- **`1:1` (or `1:0..1`):** Implemented with a `FOREIGN KEY` + `UNIQUE` constraint (e.g., `quotes` $\to$ `policies`, `claims` $\to$ `settlements`).
- **`1:N`:** Implemented with a `FOREIGN KEY` on the "many" side (e.g., `customers` $\to$ `quotes`, `policies` $\to$ `claims`).
- **`M:N`:** Resolved via a **junction table** carrying foreign keys to both tables (e.g., `registration_courses(reg_id, course_code)`).

### Normalization Checklist (`1NF` $\to$ `2NF` $\to$ `3NF`)
1. **1NF:** Atomic cell values, no repeating/comma-separated groups, unique primary key.
2. **2NF:** In 1NF + no **partial dependencies** (non-key columns depend on the *entire* primary key, not just part of a composite key).
3. **3NF:** In 2NF + no **transitive dependencies** (non-key columns depend *only* on the primary key, not on another non-key column).

### When to Use RDBMS vs. NoSQL
- **Use RDBMS (MySQL / PostgreSQL):** Structured relational data, strict foreign-key integrity, ACID transactions (financial payouts, insurance policies/claims, inventory), and complex SQL joins/reporting.
- **Use NoSQL (MongoDB / Redis / DynamoDB):** Schema-flexible documents, massive horizontal write scaling, key-value caching/session stores, or unstructured event logs.

---

## 4. Deliverables
- **Normalisation Worksheet (`college_registrations` UNF $\to$ 3NF + ER Diagram):** [`normalisation-worksheet.md`](./normalisation-worksheet.md)
- **Project ER Diagram (Insurance Policy & Claims Management System):** [`project-er-diagram.md`](./project-er-diagram.md)
- **MySQL 3NF Schemas:**
  - [`sql/college_registrations_3nf.sql`](./sql/college_registrations_3nf.sql)
  - [`sql/insurance_schema_3nf.sql`](./sql/insurance_schema_3nf.sql)
