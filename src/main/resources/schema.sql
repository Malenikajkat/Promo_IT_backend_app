-- Пользователи
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ADMIN'))
);

-- Конфигурация OTP
CREATE TABLE otp_config (
    id SERIAL PRIMARY KEY CHECK (id = 1),
    code_length INT NOT NULL DEFAULT 6,
    expiry_seconds INT NOT NULL DEFAULT 300
);
INSERT INTO otp_config (id, code_length, expiry_seconds) VALUES (1, 6, 300);

-- OTP-коды
CREATE TABLE otp_codes (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(id) ON DELETE CASCADE,
    code VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'EXPIRED', 'USED')),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP NOT NULL,
    operation_id VARCHAR(100)
);