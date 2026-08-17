-- Phase 4: cloud AI event table
CREATE TABLE cloud_ai_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    device_id BIGINT,
    point_id BIGINT,
    event_type VARCHAR(40) NOT NULL,
    service_type VARCHAR(40) NOT NULL,
    confidence DECIMAL(5,4),
    event_time DATETIME NOT NULL,
    source_url VARCHAR(500),
    raw_payload JSON,
    normalized_status VARCHAR(24) NOT NULL DEFAULT 'DETECTED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cloud_ai_device FOREIGN KEY (device_id) REFERENCES ezviz_device(id),
    CONSTRAINT fk_cloud_ai_point FOREIGN KEY (point_id) REFERENCES camera_point(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_cloud_ai_project ON cloud_ai_event(project_id, event_type);
CREATE INDEX idx_cloud_ai_time ON cloud_ai_event(event_time);
