-- V18: Face recognition audit log for human-in-the-loop feedback
CREATE TABLE face_recognition_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    device_serial VARCHAR(64),
    channel_no INT DEFAULT 1,
    capture_url VARCHAR(512) COMMENT '抓拍照片URL',
    recognized_name VARCHAR(80) COMMENT '系统识别身份',
    face_id VARCHAR(64) COMMENT '萤石返回的faceId',
    similarity DECIMAL(5,4) COMMENT '匹配相似度 0-1',
    raw_response_json TEXT COMMENT '萤石原始返回',
    admin_judgment VARCHAR(16) COMMENT '管理员判定: CORRECT / INCORRECT / PENDING',
    judged_by BIGINT COMMENT '判定管理员userId',
    judged_at DATETIME COMMENT '判定时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_project_created (project_id, created_at DESC),
    INDEX idx_device (device_serial),
    INDEX idx_judgment (admin_judgment)
);
