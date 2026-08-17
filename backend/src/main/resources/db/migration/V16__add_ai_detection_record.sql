CREATE TABLE ai_detection_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    detection_type VARCHAR(32) NOT NULL COMMENT 'fire_smoke / helmet / vest',
    project_id BIGINT NOT NULL,
    device_serial VARCHAR(64) COMMENT '设备序列号',
    image_url VARCHAR(512) COMMENT '检测图片地址',
    result_json JSON COMMENT '萤石返回的原始检测结果JSON',
    violation_count INT DEFAULT 0 COMMENT '违规/检测目标数量',
    status VARCHAR(24) NOT NULL DEFAULT 'PROCESSED',
    detected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_detection_type_time (detection_type, detected_at),
    INDEX idx_detection_project (project_id),
    INDEX idx_detection_device (device_serial)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
