CREATE TABLE IF NOT EXISTS employee_details (
    employee_id VARCHAR(20) PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    employee_phone_number VARCHAR(15) NOT NULL UNIQUE,
    employee_address VARCHAR(255) NOT NULL
    );

CREATE TABLE IF NOT EXISTS employee_credentials (
    employee_id VARCHAR(20) PRIMARY KEY,
    emp_password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_STAFF',
    FOREIGN KEY (employee_id) REFERENCES employee_details(employee_id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS branch_registry (
    city VARCHAR(50) NOT NULL,
    region VARCHAR(50) NOT NULL,
    branch_code VARCHAR(4) NOT NULL,
    PRIMARY KEY (city, region),
    CONSTRAINT unique_branch_code UNIQUE (branch_code)
    );

CREATE TABLE IF NOT EXISTS client_details (
    account_number VARCHAR(15) PRIMARY KEY,
    client_name VARCHAR(100) NOT NULL,
    client_phone_number VARCHAR(15) NOT NULL,
    client_address VARCHAR(255) NOT NULL,
    acc_type VARCHAR(20) NOT NULL,
    balance_amount DECIMAL(15,2) NOT NULL,
    created_by VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES employee_details(employee_id) ON DELETE SET NULL
    );

CREATE TABLE IF NOT EXISTS client_credentials (
    account_number VARCHAR(15) PRIMARY KEY,
    client_password_hash VARCHAR(255) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
    FOREIGN KEY (account_number) REFERENCES client_details(account_number) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS transaction_ledger (
    id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(15) NOT NULL,
    transaction_details VARCHAR(255) NOT NULL,
    send_to VARCHAR(15) DEFAULT NULL,
    receive_from VARCHAR(15) DEFAULT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES client_details(account_number) ON DELETE CASCADE
    );