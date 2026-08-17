CREATE TABLE ai_rule_bindings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    policy_id BIGINT NOT NULL,
    target_type VARCHAR(24) NOT NULL,
    target_id BIGINT NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'ENABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_ai_rule_binding UNIQUE (policy_id, target_type, target_id),
    CONSTRAINT ck_ai_rule_binding_target CHECK (target_type IN ('DEVICE', 'AREA')),
    CONSTRAINT ck_ai_rule_binding_status CHECK (status IN ('ENABLED', 'DISABLED')),
    CONSTRAINT fk_ai_rule_binding_policy FOREIGN KEY (policy_id) REFERENCES ai_policy(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE handle_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    alarm_id BIGINT NOT NULL,
    task_id BIGINT,
    action_type VARCHAR(40) NOT NULL,
    from_status VARCHAR(24),
    to_status VARCHAR(24),
    operator_user_id BIGINT,
    handle_note VARCHAR(500),
    attachment_json JSON,
    handled_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT ck_handle_action CHECK (action_type IN ('CONFIRMED', 'DISPATCHED', 'FEEDBACK', 'CLOSED', 'FALSE_POSITIVE')),
    CONSTRAINT fk_handle_alarm FOREIGN KEY (alarm_id) REFERENCES alarm(id),
    CONSTRAINT fk_handle_task FOREIGN KEY (task_id) REFERENCES disposal_task(id),
    CONSTRAINT fk_handle_operator FOREIGN KEY (operator_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT,
    module_name VARCHAR(80) NOT NULL,
    operation_type VARCHAR(60) NOT NULL,
    operation_desc VARCHAR(500) NOT NULL,
    operator_user_id BIGINT,
    request_payload JSON,
    result_status VARCHAR(24) NOT NULL DEFAULT 'SUCCESS',
    audited_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT ck_audit_result CHECK (result_status IN ('SUCCESS', 'FAILED')),
    CONSTRAINT fk_audit_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_audit_operator FOREIGN KEY (operator_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO ai_rule_bindings (policy_id, target_type, target_id, status)
SELECT app.policy_id, 'DEVICE', cp.device_id, 'ENABLED'
FROM ai_policy_point app
JOIN camera_point cp ON cp.id = app.point_id
WHERE cp.deleted_at IS NULL
ON DUPLICATE KEY UPDATE status = VALUES(status);

CREATE INDEX idx_ai_rule_bindings_policy ON ai_rule_bindings(policy_id, status);
CREATE INDEX idx_ai_rule_bindings_target ON ai_rule_bindings(target_type, target_id);
CREATE INDEX idx_handle_records_alarm ON handle_records(alarm_id, handled_at);
CREATE INDEX idx_audit_logs_project_time ON audit_logs(project_id, audited_at);
