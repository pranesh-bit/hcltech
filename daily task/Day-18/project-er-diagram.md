# Day 18 — Project ER Diagram: Insurance Policy & Claims Management System

## 1. Core Database Entities (3NF Design)

This ER model represents the six core relational tables for the **Insurance Policy & Claims Management System** (`customers`, `products`, `quotes`, `policies`, `claims`, `settlements`).

```mermaid
erDiagram
    CUSTOMERS ||--o{ QUOTES : "requests (1:N)"
    PRODUCTS ||--o{ QUOTES : "quoted_for (1:N)"
    QUOTES ||--o| POLICIES : "converts_to (1:0..1)"
    CUSTOMERS ||--o{ POLICIES : "holds (1:N)"
    PRODUCTS ||--o{ POLICIES : "insures (1:N)"
    POLICIES ||--o{ CLAIMS : "receives (1:N)"
    CLAIMS ||--o| SETTLEMENTS : "settled_by (1:0..1)"

    CUSTOMERS {
        bigint customer_id PK
        varchar full_name
        varchar email UK
        varchar phone
        datetime created_at
    }

    PRODUCTS {
        bigint product_id PK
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
        decimal premium_amount
        date start_date
        date end_date
        varchar status
    }

    CLAIMS {
        bigint claim_id PK
        varchar claim_number UK
        bigint policy_id FK
        decimal claim_amount
        decimal approved_amount
        text description
        date incident_date
        varchar status
        text decision_reason
        datetime created_at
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

## 2. Entity Relationships & Cardinalities

| Relationship | Cardinality | Enforcement Mechanism | Business Rule |
|---|---|---|---|
| `customers` $\to$ `quotes` | **1 : N** | `quotes.customer_id` FK | One customer can request many quotations. |
| `products` $\to$ `quotes` | **1 : N** | `quotes.product_id` FK | One product can appear in many quotations. |
| `quotes` $\to$ `policies` | **1 : 0..1** | `policies.quote_id` FK + `UNIQUE` | An accepted quote can issue at most one policy (prevents duplicate issuance). |
| `customers` $\to$ `policies` | **1 : N** | `policies.customer_id` FK | Enables fast direct lookup of a customer's policies; validated against `quote.customer_id`. |
| `products` $\to$ `policies` | **1 : N** | `policies.product_id` FK | Tracks product policy volume; validated against `quote.product_id`. |
| `policies` $\to$ `claims` | **1 : N** | `claims.policy_id` FK | One policy can have multiple claims over its active period. |
| `claims` $\to$ `settlements` | **1 : 0..1** | `settlements.claim_id` FK + `UNIQUE` | Only approved/partially approved claims are settled once (no duplicate payout). |

---

## 3. Key Justification & 3NF Compliance
- **Primary Keys (`PK`):** Surrogate `BIGINT AUTO_INCREMENT` keys (`customer_id`, `product_id`, `quote_id`, `policy_id`, `claim_id`, `settlement_id`) keep foreign keys compact and immutable.
- **Candidate / Unique Keys (`UK`):** `customers.email`, `policies.policy_number`, `claims.claim_number`, and `settlements.payment_reference` enforce business uniqueness.
- **3NF & Historical Snapshots:**
  - Customer details live strictly in `customers` (no name/email/phone copied onto `quotes` or `policies`).
  - `policies.sum_insured` and `policies.premium_amount` are intentional **point-in-time legal contract snapshots** so future admin updates to `products.base_premium` or `products.coverage_limit` never retroactively alter active issued policies.
  - `policies.customer_id` and `policies.product_id` are validated at issuance time to match `quotes.customer_id` and `quotes.product_id`.

Full MySQL DDL script is available in [`sql/insurance_schema_3nf.sql`](./sql/insurance_schema_3nf.sql).
