-- Schema pour BadWallet API

-- Table users
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL UNIQUE,
    profile_picture_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table wallets
CREATE TABLE IF NOT EXISTS wallets (
    id BIGSERIAL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    currency VARCHAR(3) DEFAULT 'XOF',
    balance DECIMAL(19, 4) DEFAULT 0.0,
    profile_picture_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Table wallet_events (Event Store)
CREATE TABLE IF NOT EXISTS wallet_events (
    id BIGSERIAL PRIMARY KEY,
    wallet_id BIGINT NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    amount DECIMAL(19, 4) NOT NULL,
    fees DECIMAL(19, 4) DEFAULT 0.0,
    metadata VARCHAR(1000),
    status VARCHAR(20) DEFAULT 'SUCCESS',
    description VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE
);

-- Indices pour performance
CREATE INDEX idx_wallets_phone_number ON wallets(phone_number);
CREATE INDEX idx_wallets_code ON wallets(code);
CREATE INDEX idx_wallets_user_id ON wallets(user_id);
CREATE INDEX idx_wallet_events_wallet_id ON wallet_events(wallet_id);
CREATE INDEX idx_wallet_events_created_at ON wallet_events(created_at);

-- Table transaction_logs
CREATE TABLE IF NOT EXISTS transaction_logs (
    id BIGSERIAL PRIMARY KEY,
    wallet_id BIGINT,
    external_service VARCHAR(100) NOT NULL,
    request_data TEXT,
    response_data TEXT,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE
);
