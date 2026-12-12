-- Day 24: Assessment 2 - SQL Checkpoint Schema (Insurance Policy & Claims 3NF)

CREATE TABLE customers (
    customer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    address VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE products (
    product_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(30) NOT NULL UNIQUE,
    product_name VARCHAR(150) NOT NULL,
    product_type VARCHAR(30) NOT NULL CHECK (product_type IN ('HEALTH', 'MOTOR', 'LIFE')),
    description VARCHAR(500),
    coverage_limit DECIMAL(15,2) NOT NULL CHECK (coverage_limit > 0),
    base_premium DECIMAL(15,2) NOT NULL CHECK (base_premium > 0),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE quotes (
    quote_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quote_code VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sum_insured DECIMAL(15,2) NOT NULL CHECK (sum_insured > 0),
    quoted_premium DECIMAL(15,2) NOT NULL CHECK (quoted_premium > 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('GENERATED', 'ACCEPTED', 'EXPIRED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    valid_until TIMESTAMP NOT NULL,
    CONSTRAINT fk_quotes_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE RESTRICT,
    CONSTRAINT fk_quotes_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE RESTRICT
);

CREATE TABLE policies (
    policy_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_number VARCHAR(50) NOT NULL UNIQUE,
    quote_id BIGINT NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sum_insured DECIMAL(15,2) NOT NULL CHECK (sum_insured > 0),
    remaining_coverage DECIMAL(15,2) NOT NULL CHECK (remaining_coverage >= 0),
    premium_amount DECIMAL(15,2) NOT NULL CHECK (premium_amount > 0),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'EXPIRED', 'CANCELLED')),
    CONSTRAINT chk_policy_dates CHECK (end_date >= start_date),
    CONSTRAINT fk_policies_quote FOREIGN KEY (quote_id) REFERENCES quotes(quote_id) ON DELETE RESTRICT,
    CONSTRAINT fk_policies_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE RESTRICT,
    CONSTRAINT fk_policies_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE RESTRICT
);

CREATE TABLE claims (
    claim_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_number VARCHAR(50) NOT NULL UNIQUE,
    policy_id BIGINT NOT NULL,
    claim_amount DECIMAL(15,2) NOT NULL CHECK (claim_amount > 0),
    approved_amount DECIMAL(15,2) CHECK (approved_amount IS NULL OR approved_amount >= 0),
    description VARCHAR(500) NOT NULL,
    incident_date DATE NOT NULL,
    priority VARCHAR(20) NOT NULL CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT')),
    status VARCHAR(20) NOT NULL CHECK (status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'SETTLED')),
    decision_reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_claims_policy FOREIGN KEY (policy_id) REFERENCES policies(policy_id) ON DELETE RESTRICT
);

CREATE TABLE settlements (
    settlement_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_id BIGINT NOT NULL UNIQUE,
    amount_paid DECIMAL(15,2) NOT NULL CHECK (amount_paid > 0),
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_reference VARCHAR(100) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL CHECK (status IN ('COMPLETED', 'FAILED')),
    CONSTRAINT fk_settlements_claim FOREIGN KEY (claim_id) REFERENCES claims(claim_id) ON DELETE RESTRICT
);

CREATE INDEX idx_policies_customer_status ON policies(customer_id, status);
CREATE INDEX idx_claims_policy_status ON claims(policy_id, status);

CREATE VIEW vw_policy_claim_summary AS
SELECT
    p.policy_number,
    c.full_name AS customer_name,
    pr.product_type,
    p.sum_insured,
    p.remaining_coverage,
    p.premium_amount,
    p.status AS policy_status
FROM policies p
JOIN customers c ON p.customer_id = c.customer_id
JOIN products pr ON p.product_id = pr.product_id;
