-- ===============================
-- Schema SQL pour Payment Service
-- ===============================

-- Table : unite_paiement
CREATE TABLE IF NOT EXISTS unite_paiement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    wallet_code VARCHAR(50) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    service_provider VARCHAR(50) NOT NULL,
    period VARCHAR(20) NOT NULL,
    month INT NOT NULL,
    year INT NOT NULL,
    total_amount DECIMAL(19, 2) NOT NULL,
    paid_amount DECIMAL(19, 2) NOT NULL,
    remaining_amount DECIMAL(19, 2) DEFAULT 0,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    facture_count INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table : factures_ism
CREATE TABLE IF NOT EXISTS factures_ism (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) NOT NULL UNIQUE,
    wallet_code VARCHAR(50) NOT NULL,
    student_id VARCHAR(50) NOT NULL,
    description VARCHAR(100) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    month VARCHAR(10) NOT NULL,
    year VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP NULL,
    INDEX idx_ism_wallet_code (wallet_code),
    INDEX idx_ism_status (status),
    INDEX idx_ism_month_year (month, year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table : factures_woyafal
CREATE TABLE IF NOT EXISTS factures_woyafal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) NOT NULL UNIQUE,
    wallet_code VARCHAR(50) NOT NULL,
    customer_id VARCHAR(50) NOT NULL,
    meter_number VARCHAR(50) NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    description VARCHAR(100) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    period VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP NULL,
    INDEX idx_woyafal_wallet_code (wallet_code),
    INDEX idx_woyafal_status (status),
    INDEX idx_woyafal_period (period)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table : transactions
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    wallet_code VARCHAR(50) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    transaction_ref VARCHAR(50) NOT NULL UNIQUE,
    payment_type VARCHAR(30) NOT NULL,
    facture_name VARCHAR(50) NOT NULL,
    facture_reference VARCHAR(50) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    description VARCHAR(500),
    error_message VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    INDEX idx_transaction_wallet_code (wallet_code),
    INDEX idx_transaction_status (status),
    INDEX idx_transaction_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertion des services de paiement par défaut
INSERT IGNORE INTO unite_paiement (wallet_code, phone_number, service_provider, period, month, year, total_amount, paid_amount, remaining_amount, payment_status, facture_count) VALUES
('WALLET-SEED', '0000000000', 'ISM', '2026-06', 6, 2026, 0, 0, 0, 'UNPAID', 0);
