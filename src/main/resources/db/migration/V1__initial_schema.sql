
CREATE TABLE custumer (
    id BIGINT NOT NULL,
    cpf VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE custumer_seq (
    next_val BIGINT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO custumer_seq (next_val) VALUES (1);


CREATE TABLE account (
    id BIGINT NOT NULL,
    account_number VARCHAR(255) NOT NULL,
    account_type VARCHAR(255) DEFAULT NULL,
    balance DECIMAL(38,2) NOT NULL,
    status VARCHAR(255) DEFAULT NULL,
    customer_id BIGINT DEFAULT NULL,
    reconciliation_opening_balance DECIMAL(19,2) DEFAULT NULL,
    reconciliation_started_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_account_customer (customer_id),
    CONSTRAINT fk_account_customer
        FOREIGN KEY (customer_id) REFERENCES custumer(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE account_seq (
    next_val BIGINT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO account_seq (next_val) VALUES (1);


CREATE TABLE app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    password VARCHAR(255) NOT NULL,
    username VARCHAR(255) NOT NULL,
    customer_id BIGINT DEFAULT NULL,
    role VARCHAR(255) NOT NULL DEFAULT 'CUSTOMER',
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_users_username (username),
    UNIQUE KEY uk_app_users_customer (customer_id),
    CONSTRAINT fk_app_users_customer
        FOREIGN KEY (customer_id) REFERENCES custumer(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    action VARCHAR(50) NOT NULL,
    actor_id BIGINT DEFAULT NULL,
    actor_username VARCHAR(100) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    resource_id VARCHAR(100) DEFAULT NULL,
    resource_type VARCHAR(50) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE transfers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    amount DECIMAL(38,2) DEFAULT NULL,
    date DATETIME(6) DEFAULT NULL,
    status VARCHAR(255) DEFAULT NULL,
    source_account_id BIGINT DEFAULT NULL,
    target_account_id BIGINT DEFAULT NULL,
    idempotency_key VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_transfers_idempotency_key (idempotency_key),
    KEY idx_transfers_source_account (source_account_id),
    KEY idx_transfers_target_account (target_account_id),
    CONSTRAINT fk_transfers_source_account
        FOREIGN KEY (source_account_id) REFERENCES account(id),
    CONSTRAINT fk_transfers_target_account
        FOREIGN KEY (target_account_id) REFERENCES account(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE loans (
    id BIGINT NOT NULL AUTO_INCREMENT,
    amount DECIMAL(38,2) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    installments INT DEFAULT NULL,
    interest_rate DECIMAL(38,2) DEFAULT NULL,
    status VARCHAR(255) DEFAULT NULL,
    account_id BIGINT DEFAULT NULL,
    customer_id BIGINT DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_loans_account (account_id),
    KEY idx_loans_customer (customer_id),
    CONSTRAINT fk_loans_account
        FOREIGN KEY (account_id) REFERENCES account(id),
    CONSTRAINT fk_loans_customer
        FOREIGN KEY (customer_id) REFERENCES custumer(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE ledger_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    amount DECIMAL(19,2) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    type ENUM('CREDIT','DEBIT') NOT NULL,
    account_id BIGINT NOT NULL,
    transfer_id BIGINT DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ledger_transfer_type (transfer_id, type),
    KEY idx_ledger_account (account_id),
    CONSTRAINT fk_ledger_account
        FOREIGN KEY (account_id) REFERENCES account(id),
    CONSTRAINT fk_ledger_transfer
        FOREIGN KEY (transfer_id) REFERENCES transfers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
