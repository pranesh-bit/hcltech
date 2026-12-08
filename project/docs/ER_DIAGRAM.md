# Project ER Diagram — Insurance Policy & Claims Management System (3NF)

## 1. Core Relational Schema Overview

This ER model defines the normalized 3NF relational database schema for the **Insurance Policy & Claims Management System** (`customers`, `products`, `quotes`, `policies`, `premium_installments`, `claims`, `claim_documents`, `settlements`).

```mermaid
erDiagram
    CUSTOMERS ||--o{ QUOTES : "requests (1:N)"
    PRODUCTS ||--o{ QUOTES : "quoted_for (1:N)"
    QUOTES ||--o| POLICIES : "converts_to (1:0..1)"
    CUSTOMERS ||--o{ POLICIES : "holds (1:N)"
    PRODUCTS ||--o{ POLICIES : "insures (1:N)"
    POLICIES ||--o{ PREMIUM_INSTALLMENTS : "billed_by (1:N)"
    POLICIES ||--o{ CLAIMS : "receives (1:N)"
    CLAIMS ||--o{ CLAIM_DOCUMENTS : "supported_by (1:N)"
    CLAIMS ||--o| SETTLEMENTS : "settled_by (1:0..1)"

    CUSTOMERS {
        bigint customer_id PK
        varchar full_name
        varchar email UK
        varchar phone
        varchar government_id
        varchar address
        datetime created_at
    }

    PRODUCTS {
        bigint product_id PK
        varchar product_code UK
        varchar product_name
        varchar product_type
        text description
        decimal coverage_limit
        decimal base_premium
        boolean active
    }

    QUOTES {
        bigint quote_id PK
        bigint customer_id FK
        bigint product_id FK
        decimal quoted_premium
        varchar status
        datetime created_at
        datetime valid_until
    }

    POLICIES {
        bigint policy_id PK
        varchar policy_number UK
        bigint quote_id FK,UK
        bigint customer_id FK
        bigint product_id FK
        decimal sum_insured
        decimal remaining_coverage
        decimal premium_amount
        date start_date
        date end_date
        varchar status
    }

    PREMIUM_INSTALLMENTS {
        bigint installment_id PK
        bigint policy_id FK
        int installment_number
        date due_date
        decimal amount
        varchar status
        varchar payment_reference UK
        datetime paid_at
    }

    CLAIMS {
        bigint claim_id PK
        varchar claim_number UK
        bigint policy_id FK
        decimal claim_amount
        decimal approved_amount
        text description
        date incident_date
        varchar priority
        varchar status
        text decision_reason
        datetime created_at
    }

    CLAIM_DOCUMENTS {
        bigint document_id PK
        bigint claim_id FK
        varchar original_filename
        varchar document_type
        bigint file_size_bytes
        datetime uploaded_at
    }

    SETTLEMENTS {
        bigint settlement_id PK
        bigint claim_id FK,UK
        decimal amount_paid
        datetime payment_date
        varchar payment_reference UK
        varchar status
    }
```

---

## 2. Cardinalities & 3NF Integrity Rules

| Relationship | Cardinality | Enforcement Mechanism | Business Rule |
|---|---|---|---|
| `customers` -> `quotes` | **1 : N** | `quotes.customer_id` FK | One customer can request multiple quotations. |
| `products` -> `quotes` | **1 : N** | `quotes.product_id` FK | One product can be quoted many times. |
| `quotes` -> `policies` | **1 : 0..1** | `policies.quote_id` FK + `UNIQUE` | Prevents issuing more than one policy from a quote. |
| `policies` -> `premium_installments` | **1 : N** | `premium_installments.policy_id` FK + `(policy_id, installment_number)` UK | Tracks Annual / Quarterly / Monthly installment payments. |
| `policies` -> `claims` | **1 : N** | `claims.policy_id` FK | Active policy can receive multiple claims up to `remaining_coverage`. |
| `claims` -> `claim_documents` | **1 : N** | `claim_documents.claim_id` FK | Stores metadata for incident reports, medical bills, FIRs. |
| `claims` -> `settlements` | **1 : 0..1** | `settlements.claim_id` FK + `UNIQUE` | Guarantees duplicate-free claim payout settlement. |

Full MySQL DDL script: [`sql/insurance_schema_3nf.sql`](../sql/insurance_schema_3nf.sql).
