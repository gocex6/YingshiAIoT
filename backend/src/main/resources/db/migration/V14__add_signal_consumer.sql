CREATE TABLE ezviz_signal_consumer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    consumer_name VARCHAR(20) NOT NULL,
    consumer_id VARCHAR(64) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_used_at DATETIME,
    CONSTRAINT uk_consumer_name UNIQUE (consumer_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
