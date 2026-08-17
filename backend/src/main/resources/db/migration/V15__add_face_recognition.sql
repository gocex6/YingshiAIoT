CREATE TABLE face_collection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    collection_id VARCHAR(64) NOT NULL,
    collection_name VARCHAR(128) NOT NULL,
    collection_desc VARCHAR(256),
    project_id BIGINT NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_face_collection_id UNIQUE (collection_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE face_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    collection_id VARCHAR(64) NOT NULL,
    personnel_id BIGINT,
    face_id VARCHAR(64) NOT NULL,
    name VARCHAR(80),
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    INDEX idx_face_record_collection (collection_id),
    INDEX idx_face_record_personnel (personnel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
