-- ============================================================================
-- ONLINE BANKING SYSTEM - DATABASE SCHEMA & INITIALIZATION SCRIPT
-- Tech Stack: MySQL 8.x
-- Project: Final Year Java Online Banking System (Portfolio Grade)
-- ============================================================================

-- Step 1: Create Database
CREATE DATABASE IF NOT EXISTS online_banking_db
  DEFAULT CHARACTER SET utf8mb4 
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE online_banking_db;

-- Step 2: Drop existing tables in reverse dependency order to avoid FK errors
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS admins;

-- ============================================================================
-- Table: admins
-- Purpose: System administrators for bank management
-- ============================================================================
CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(256) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================================
-- Table: users
-- Purpose: Customer profile details and authentication credentials
-- ============================================================================
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    address TEXT NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(256) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_user_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),
    CONSTRAINT chk_user_role CHECK (role IN ('CUSTOMER', 'ADMIN'))
) ENGINE=InnoDB;

-- ============================================================================
-- Table: accounts
-- Purpose: Bank accounts linked to registered customers
-- ============================================================================
CREATE TABLE accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(16) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    account_type VARCHAR(20) NOT NULL DEFAULT 'SAVINGS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) 
        REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_account_balance CHECK (balance >= 0.00),
    CONSTRAINT chk_account_type CHECK (account_type IN ('SAVINGS', 'CHECKING'))
) ENGINE=InnoDB;

-- ============================================================================
-- Table: transactions
-- Purpose: Audit log of all financial activities (Deposits, Withdrawals, Transfers)
-- ============================================================================
CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    transaction_ref VARCHAR(36) NOT NULL UNIQUE,
    sender_account_id INT NULL,
    receiver_account_id INT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    description VARCHAR(255) DEFAULT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tx_sender FOREIGN KEY (sender_account_id) 
        REFERENCES accounts(account_id) ON DELETE SET NULL,
    CONSTRAINT fk_tx_receiver FOREIGN KEY (receiver_account_id) 
        REFERENCES accounts(account_id) ON DELETE SET NULL,
    CONSTRAINT chk_tx_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
    CONSTRAINT chk_tx_amount CHECK (amount > 0.00)
) ENGINE=InnoDB;

-- Indexes for Query Performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_accounts_number ON accounts(account_number);
CREATE INDEX idx_accounts_user ON accounts(user_id);
CREATE INDEX idx_tx_sender ON transactions(sender_account_id);
CREATE INDEX idx_tx_receiver ON transactions(receiver_account_id);
CREATE INDEX idx_tx_timestamp ON transactions(timestamp);

-- ============================================================================
-- SAMPLE DATA INGESTION
-- ============================================================================

-- Seed Admin (Password: Admin@123 -> SHA-256)
INSERT INTO admins (username, password_hash, full_name, email) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'System Administrator', 'admin@onlinebank.com');

-- Seed Sample Customers (Password: User@123 -> SHA-256)
INSERT INTO users (full_name, email, phone, address, username, password_hash, role, status) VALUES
('John Doe', 'john.doe@example.com', '9876543210', '123 Main Street, New York, NY', 'john_doe', '53a7fd96e2e01b7a242ec46487e411b058a5e82f5b82e2195f27572d4cf605d3', 'CUSTOMER', 'ACTIVE'),
('Jane Smith', 'jane.smith@example.com', '9123456789', '456 Oak Avenue, Boston, MA', 'jane_smith', '53a7fd96e2e01b7a242ec46487e411b058a5e82f5b82e2195f27572d4cf605d3', 'CUSTOMER', 'ACTIVE');

-- Seed Sample Accounts
INSERT INTO accounts (account_number, user_id, balance, account_type) VALUES
('100000000001', 1, 5000.00, 'SAVINGS'),
('100000000002', 2, 2500.00, 'CHECKING');

-- Seed Sample Transactions
INSERT INTO transactions (transaction_ref, sender_account_id, receiver_account_id, transaction_type, amount, description) VALUES
('TXN-SEED-001', NULL, 1, 'DEPOSIT', 5000.00, 'Initial Account Seed Deposit'),
('TXN-SEED-002', NULL, 2, 'DEPOSIT', 2500.00, 'Initial Account Seed Deposit');

-- Display setup status
SELECT 'Online Banking Database initialized successfully!' AS Status;
