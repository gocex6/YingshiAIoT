-- Phase 1 tables: channel, ptz_preset, alarm_raw, event_clip
CREATE TABLE ezviz_channel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_id BIGINT NOT NULL,
    channel_no INT NOT NULL,
    channel_name VARCHAR(120),
    channel_status VARCHAR(24) NOT NULL DEFAULT 'UNKNOWN',
    external_channel_id VARCHAR(120),
    ptz_capable BOOLEAN NOT NULL DEFAULT FALSE,
    encrypt_capable BOOLEAN NOT NULL DEFAULT FALSE,
    capture_capable BOOLEAN NOT NULL DEFAULT FALSE,
    last_sync_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_channel_device_no UNIQUE (device_id, channel_no),
    CONSTRAINT fk_channel_device FOREIGN KEY (device_id) REFERENCES ezviz_device(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE ezviz_ptz_preset (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    point_id BIGINT NOT NULL,
    preset_index INT NOT NULL,
    preset_name VARCHAR(80) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_ptz_preset_point_index UNIQUE (point_id, preset_index),
    CONSTRAINT fk_ptz_preset_point FOREIGN KEY (point_id) REFERENCES camera_point(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE ezviz_alarm_raw (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    alarm_id BIGINT,
    source_type VARCHAR(24) NOT NULL DEFAULT 'WEBHOOK',
    raw_payload JSON NOT NULL,
    raw_hash VARCHAR(64),
    received_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alarm_raw_alarm FOREIGN KEY (alarm_id) REFERENCES alarm(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE ezviz_event_clip (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    alarm_id BIGINT NOT NULL,
    device_serial VARCHAR(80) NOT NULL,
    channel_no INT NOT NULL,
    source_type VARCHAR(24) NOT NULL DEFAULT 'CLOUD',
    clip_url VARCHAR(500),
    thumbnail_url VARCHAR(500),
    started_at DATETIME NOT NULL,
    ended_at DATETIME NOT NULL,
    cached BOOLEAN NOT NULL DEFAULT FALSE,
    expires_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_event_clip_alarm FOREIGN KEY (alarm_id) REFERENCES alarm(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_channel_device_status ON ezviz_channel(device_id, channel_status);
CREATE INDEX idx_alarm_raw_alarm ON ezviz_alarm_raw(alarm_id);
CREATE INDEX idx_alarm_raw_source ON ezviz_alarm_raw(source_type, received_at);
CREATE INDEX idx_event_clip_alarm ON ezviz_event_clip(alarm_id);
