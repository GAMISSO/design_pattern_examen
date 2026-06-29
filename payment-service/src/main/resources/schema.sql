-- ===============================
-- Schema SQL pour Payment Service
-- ===============================

-- Table : unite_paiement
CREATE TABLE IF NOT EXISTS unite_paiement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(50) NOT NULL UNIQUE,
    total_amount DECIMAL(19, 2) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table : facture_ism
CREATE TABLE IF NOT EXISTS facture_ism (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) NOT NULL UNIQUE,
    wallet_code VARCHAR(50) NOT NULL,
    service_name VARCHAR(50),
    amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    month_year VARCHAR(7) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_ism_service_name (service_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table : facture_woyafal
CREATE TABLE IF NOT EXISTS facture_woyafal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) NOT NULL UNIQUE,
    wallet_code VARCHAR(50) NOT NULL,
    service_name VARCHAR(50),
    amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    month_year VARCHAR(7) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_woyafal_service_name (service_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table : transaction
CREATE TABLE IF NOT EXISTS transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    wallet_code VARCHAR(50) NOT NULL,
    service_name VARCHAR(50),
    reference VARCHAR(50),
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    message VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_transaction_service_name (service_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Créer les index pour les requêtes fréquentes
CREATE INDEX IF NOT EXISTS idx_facture_ism_wallet_code ON facture_ism(wallet_code);
CREATE INDEX IF NOT EXISTS idx_facture_ism_status ON facture_ism(status);
CREATE INDEX IF NOT EXISTS idx_facture_ism_month_year ON facture_ism(month_year);

CREATE INDEX IF NOT EXISTS idx_facture_woyafal_wallet_code ON facture_woyafal(wallet_code);
CREATE INDEX IF NOT EXISTS idx_facture_woyafal_status ON facture_woyafal(status);
CREATE INDEX IF NOT EXISTS idx_facture_woyafal_month_year ON facture_woyafal(month_year);

CREATE INDEX IF NOT EXISTS idx_transaction_wallet_code ON transaction(wallet_code);
CREATE INDEX IF NOT EXISTS idx_transaction_status ON transaction(status);
CREATE INDEX IF NOT EXISTS idx_transaction_created_at ON transaction(created_at);

-- Insertion des services de paiement par défaut
INSERT IGNORE INTO unite_paiement (service_name, total_amount) VALUES
('ISM', 0),
('WOYAFAL', 0),
('RAPIDO', 0);
