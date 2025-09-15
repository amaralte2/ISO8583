CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    correlation_id VARCHAR(255) NOT NULL,
    message_type VARCHAR(10) NOT NULL,
    mti VARCHAR(4),
    pan VARCHAR(19),
    processing_code VARCHAR(6),
    amount BIGINT,
    stan VARCHAR(6),
    rrn VARCHAR(12),
    authorization_code VARCHAR(6),
    response_code VARCHAR(2),
    terminal_id VARCHAR(15),
    auth_status VARCHAR(20) DEFAULT 'PENDING',
    capture_status VARCHAR(20) DEFAULT 'PENDING',
    raw_message TEXT,
    created_at TIMESTAMP
);
