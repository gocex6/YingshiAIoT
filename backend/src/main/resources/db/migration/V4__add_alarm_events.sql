CREATE TABLE alarm_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    source VARCHAR(24) NOT NULL,
    source_alarm_id VARCHAR(120),
    payload_hash CHAR(64) NOT NULL,
    device_serial VARCHAR(80),
    channel_no INT,
    external_alarm_type VARCHAR(120),
    mapped_event_type VARCHAR(40),
    event_time DATETIME,
    raw_payload JSON NOT NULL,
    process_status VARCHAR(24) NOT NULL DEFAULT 'RECEIVED',
    process_message VARCHAR(500),
    ai_event_id BIGINT,
    alarm_id BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_alarm_event_source_alarm UNIQUE (source, source_alarm_id),
    CONSTRAINT uk_alarm_event_source_hash UNIQUE (source, payload_hash),
    CONSTRAINT ck_alarm_event_source CHECK (source IN ('WEBHOOK', 'SYNC')),
    CONSTRAINT ck_alarm_event_status CHECK (process_status IN ('RECEIVED', 'PROCESSED', 'DUPLICATE', 'UNMATCHED', 'FAILED')),
    CONSTRAINT ck_alarm_event_type CHECK (mapped_event_type IS NULL OR mapped_event_type IN ('HELMET', 'REFLECTIVE_VEST', 'SMOKE_FIRE', 'AREA_INTRUSION', 'PERSON')),
    CONSTRAINT fk_alarm_event_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_alarm_event_ai_event FOREIGN KEY (ai_event_id) REFERENCES ai_event(id),
    CONSTRAINT fk_alarm_event_alarm FOREIGN KEY (alarm_id) REFERENCES alarm(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_alarm_events_project_status ON alarm_events(project_id, process_status);
CREATE INDEX idx_alarm_events_device_time ON alarm_events(device_serial, event_time);
