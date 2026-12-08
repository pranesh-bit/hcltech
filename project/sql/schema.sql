-- Project Database Schema (Day 19): Insurance Policy & Claims Management System (JFS-22)
-- 3NF MySQL 8.0 DDL covering all Core DB Entities:
-- customer, nominee, product, quote, policy, premium, claim, claim_document, claim_stage, settlement

CREATE TABLE customers (
    customer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    government_id VARCHAR(50) NOT NULL UNIQUE,
    city VARCHAR(60) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE products (
    product_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(30) NOT NULL UNIQUE,
    product_name VARCHAR(150) NOT NULL,
    product_type VARCHAR(30) NOT NULL,
    description TEXT,
    coverage_limit DECIMAL(15, 2) NOT NULL,
    base_premium DECIMAL(15, 2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE quotes (
    quote_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quote_code VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quoted_premium DECIMAL(15, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    valid_until DATETIME NOT NULL,
    CONSTRAINT fk_quotes_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    CONSTRAINT fk_quotes_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE policies (
    policy_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_number VARCHAR(50) NOT NULL UNIQUE,
    quote_id BIGINT NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sum_insured DECIMAL(15, 2) NOT NULL,
    remaining_coverage DECIMAL(15, 2) NOT NULL,
    premium_amount DECIMAL(15, 2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    CONSTRAINT fk_policies_quote FOREIGN KEY (quote_id) REFERENCES quotes(quote_id),
    CONSTRAINT fk_policies_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    CONSTRAINT fk_policies_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE nominees (
    nominee_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_id BIGINT NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    relationship VARCHAR(40) NOT NULL,
    share_percentage DECIMAL(5, 2) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    CONSTRAINT fk_nominees_policy FOREIGN KEY (policy_id) REFERENCES policies(policy_id)
);

CREATE TABLE premium_installments (
    installment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_id BIGINT NOT NULL,
    installment_number INT NOT NULL,
    due_date DATE NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    payment_reference VARCHAR(100) UNIQUE,
    paid_at DATETIME,
    CONSTRAINT fk_installments_policy FOREIGN KEY (policy_id) REFERENCES policies(policy_id),
    CONSTRAINT uq_policy_installment UNIQUE (policy_id, installment_number)
);

CREATE TABLE claims (
    claim_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_number VARCHAR(50) NOT NULL UNIQUE,
    policy_id BIGINT NOT NULL,
    claim_amount DECIMAL(15, 2) NOT NULL,
    approved_amount DECIMAL(15, 2),
    description TEXT NOT NULL,
    incident_date DATE NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    decision_reason TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_claims_policy FOREIGN KEY (policy_id) REFERENCES policies(policy_id)
);

CREATE TABLE claim_documents (
    document_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_documents_claim FOREIGN KEY (claim_id) REFERENCES claims(claim_id)
);

CREATE TABLE claim_stages (
    stage_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    from_status VARCHAR(30),
    to_status VARCHAR(30) NOT NULL,
    officer_name VARCHAR(100) NOT NULL,
    remarks VARCHAR(255),
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stages_claim FOREIGN KEY (claim_id) REFERENCES claims(claim_id)
);

CREATE TABLE settlements (
    settlement_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_id BIGINT NOT NULL UNIQUE,
    amount_paid DECIMAL(15, 2) NOT NULL,
    payment_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_reference VARCHAR(100) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL,
    CONSTRAINT fk_settlements_claim FOREIGN KEY (claim_id) REFERENCES claims(claim_id)
);
