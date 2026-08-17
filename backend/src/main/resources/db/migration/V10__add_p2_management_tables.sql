ALTER TABLE construction_area
    ADD COLUMN status VARCHAR(24) NOT NULL DEFAULT 'ENABLED' AFTER description,
    ADD CONSTRAINT ck_area_status CHECK (status IN ('ENABLED', 'DISABLED'));

ALTER TABLE notification_message
    ADD COLUMN failure_reason VARCHAR(255) NULL AFTER send_status;

CREATE TABLE message_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_code VARCHAR(64) NOT NULL,
    template_name VARCHAR(120) NOT NULL,
    channel VARCHAR(24) NOT NULL,
    title_template VARCHAR(160) NOT NULL,
    content_template VARCHAR(1000) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'ENABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_message_template_code UNIQUE (template_code),
    CONSTRAINT ck_message_template_channel CHECK (channel IN ('WEB', 'SMS', 'IM')),
    CONSTRAINT ck_message_template_status CHECK (status IN ('ENABLED', 'DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_area_project_status ON construction_area(project_id, status);
CREATE INDEX idx_message_template_status ON message_template(status);

INSERT INTO message_template (template_code, template_name, channel, title_template, content_template, status)
VALUES
    ('ALARM_CREATED_WEB', '告警生成站内消息', 'WEB', '告警通知：{{alarmTitle}}', '{{pointName}} 于 {{occurredAt}} 触发 {{alarmType}} 告警，请及时确认。', 'ENABLED'),
    ('ALARM_DISPATCH_WEB', '派单通知站内消息', 'WEB', '处置任务派发：{{alarmNo}}', '{{alarmTitle}} 已派发，请按要求整改并反馈。', 'ENABLED'),
    ('ALARM_OVERDUE_WEB', '超时督办站内消息', 'WEB', '超时督办：{{alarmNo}}', '{{alarmTitle}} 已超出处置时限，请立即处理。', 'ENABLED');
