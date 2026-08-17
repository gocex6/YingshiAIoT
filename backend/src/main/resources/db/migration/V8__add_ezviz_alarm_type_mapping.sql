CREATE TABLE ezviz_alarm_type_mapping (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    external_type VARCHAR(120) NOT NULL,
    external_name VARCHAR(120) NOT NULL,
    mapped_event_type VARCHAR(40) NOT NULL,
    alarm_level VARCHAR(24) NOT NULL DEFAULT 'IMPORTANT',
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    source_version VARCHAR(80),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_ezviz_alarm_type_external UNIQUE (external_type),
    CONSTRAINT ck_ezviz_alarm_mapping_type CHECK (mapped_event_type IN ('HELMET', 'REFLECTIVE_VEST', 'SMOKE_FIRE', 'AREA_INTRUSION', 'PERSON')),
    CONSTRAINT ck_ezviz_alarm_mapping_level CHECK (alarm_level IN ('CRITICAL', 'IMPORTANT', 'NORMAL'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE alarm_events DROP CHECK ck_alarm_event_status;
ALTER TABLE alarm_events
    ADD CONSTRAINT ck_alarm_event_status CHECK (process_status IN ('RECEIVED', 'PROCESSED', 'DUPLICATE', 'UNMATCHED', 'UNMATCHED_CHANNEL', 'UNMAPPED', 'FAILED'));
