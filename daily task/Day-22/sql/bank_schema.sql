-- Day 22: Bank Transfer Lab Schema (ACID & Transactions)

CREATE TABLE accounts (
    account_id INT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL,
    CONSTRAINT chk_accounts_balance CHECK (balance >= 0.00)
);

CREATE TABLE transfer_ledger (
    transfer_id INT AUTO_INCREMENT PRIMARY KEY,
    from_account_id INT NOT NULL,
    to_account_id INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ledger_from FOREIGN KEY (from_account_id) REFERENCES accounts(account_id),
    CONSTRAINT fk_ledger_to FOREIGN KEY (to_account_id) REFERENCES accounts(account_id),
    CONSTRAINT chk_ledger_amount CHECK (amount > 0.00)
);
