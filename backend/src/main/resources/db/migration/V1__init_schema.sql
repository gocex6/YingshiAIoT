CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(80) NOT NULL,
    phone VARCHAR(32),
    email VARCHAR(120),
    user_type VARCHAR(32) NOT NULL DEFAULT 'ADMIN',
    status VARCHAR(24) NOT NULL DEFAULT 'ENABLED',
    last_login_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_sys_user_username UNIQUE (username),
    CONSTRAINT ck_sys_user_status CHECK (status IN ('ENABLED', 'DISABLED', 'LOCKED')),
    CONSTRAINT ck_sys_user_type CHECK (user_type IN ('ADMIN', 'SAFETY_OFFICER', 'TEAM_LEADER', 'SUPERVISOR'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_code VARCHAR(64) NOT NULL,
    role_name VARCHAR(80) NOT NULL,
    description VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_sys_role_code UNIQUE (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    permission_code VARCHAR(100) NOT NULL,
    permission_name VARCHAR(100) NOT NULL,
    resource_type VARCHAR(32) NOT NULL DEFAULT 'MENU',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_sys_permission_code UNIQUE (permission_code),
    CONSTRAINT ck_sys_permission_resource_type CHECK (resource_type IN ('MENU', 'BUTTON', 'API'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_user_role UNIQUE (user_id, role_id),
    CONSTRAINT fk_sys_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_sys_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_role_permission UNIQUE (role_id, permission_id),
    CONSTRAINT fk_sys_role_permission_role FOREIGN KEY (role_id) REFERENCES sys_role(id),
    CONSTRAINT fk_sys_role_permission_permission FOREIGN KEY (permission_id) REFERENCES sys_permission(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_code VARCHAR(64) NOT NULL,
    project_name VARCHAR(120) NOT NULL,
    address VARCHAR(255),
    manager_name VARCHAR(80),
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    started_at DATE,
    ended_at DATE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_project_code UNIQUE (project_code),
    CONSTRAINT ck_project_status CHECK (status IN ('ACTIVE', 'PAUSED', 'FINISHED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE construction_area (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    parent_id BIGINT,
    area_code VARCHAR(64) NOT NULL,
    area_name VARCHAR(120) NOT NULL,
    risk_level VARCHAR(24) NOT NULL DEFAULT 'NORMAL',
    description VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_area_project_code UNIQUE (project_id, area_code),
    CONSTRAINT ck_area_risk_level CHECK (risk_level IN ('LOW', 'NORMAL', 'HIGH', 'CRITICAL')),
    CONSTRAINT fk_area_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_area_parent FOREIGN KEY (parent_id) REFERENCES construction_area(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE team (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    team_code VARCHAR(64) NOT NULL,
    team_name VARCHAR(120) NOT NULL,
    leader_name VARCHAR(80),
    leader_phone VARCHAR(32),
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_team_project_code UNIQUE (project_id, team_code),
    CONSTRAINT ck_team_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT fk_team_project FOREIGN KEY (project_id) REFERENCES project(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE personnel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    team_id BIGINT,
    user_id BIGINT,
    personnel_no VARCHAR(64) NOT NULL,
    name VARCHAR(80) NOT NULL,
    phone VARCHAR(32),
    role_type VARCHAR(40) NOT NULL,
    certificate_no VARCHAR(80),
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_personnel_project_no UNIQUE (project_id, personnel_no),
    CONSTRAINT ck_personnel_status CHECK (status IN ('ACTIVE', 'LEFT', 'SUSPENDED')),
    CONSTRAINT fk_personnel_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_personnel_team FOREIGN KEY (team_id) REFERENCES team(id),
    CONSTRAINT fk_personnel_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE electronic_fence (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    area_id BIGINT NOT NULL,
    fence_code VARCHAR(64) NOT NULL,
    fence_name VARCHAR(120) NOT NULL,
    risk_type VARCHAR(40) NOT NULL,
    geometry_json JSON NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'ENABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_fence_project_code UNIQUE (project_id, fence_code),
    CONSTRAINT ck_fence_status CHECK (status IN ('ENABLED', 'DISABLED')),
    CONSTRAINT fk_fence_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_fence_area FOREIGN KEY (area_id) REFERENCES construction_area(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE device_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    parent_id BIGINT,
    group_code VARCHAR(64) NOT NULL,
    group_name VARCHAR(120) NOT NULL,
    description VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_device_group_project_code UNIQUE (project_id, group_code),
    CONSTRAINT fk_device_group_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_device_group_parent FOREIGN KEY (parent_id) REFERENCES device_group(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE ezviz_device (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    area_id BIGINT,
    group_id BIGINT,
    device_serial VARCHAR(80) NOT NULL,
    device_name VARCHAR(120) NOT NULL,
    device_type VARCHAR(40) NOT NULL,
    model VARCHAR(80),
    channel_count INT NOT NULL DEFAULT 1,
    online_status VARCHAR(24) NOT NULL DEFAULT 'UNKNOWN',
    capability_json JSON,
    last_online_at DATETIME,
    last_offline_at DATETIME,
    remark VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_ezviz_device_serial UNIQUE (device_serial),
    CONSTRAINT ck_ezviz_device_type CHECK (device_type IN ('CAMERA', 'PTZ_CAMERA', 'NVR_CHANNEL')),
    CONSTRAINT ck_ezviz_device_online CHECK (online_status IN ('ONLINE', 'OFFLINE', 'UNKNOWN')),
    CONSTRAINT fk_device_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_device_area FOREIGN KEY (area_id) REFERENCES construction_area(id),
    CONSTRAINT fk_device_group FOREIGN KEY (group_id) REFERENCES device_group(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE camera_point (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    area_id BIGINT NOT NULL,
    device_id BIGINT NOT NULL,
    point_code VARCHAR(64) NOT NULL,
    point_name VARCHAR(120) NOT NULL,
    channel_no INT NOT NULL DEFAULT 1,
    install_location VARCHAR(255),
    risk_type VARCHAR(40) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'ENABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_camera_point_project_code UNIQUE (project_id, point_code),
    CONSTRAINT ck_camera_point_status CHECK (status IN ('ENABLED', 'DISABLED', 'MAINTENANCE')),
    CONSTRAINT fk_camera_point_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_camera_point_area FOREIGN KEY (area_id) REFERENCES construction_area(id),
    CONSTRAINT fk_camera_point_device FOREIGN KEY (device_id) REFERENCES ezviz_device(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE ai_policy (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    policy_code VARCHAR(64) NOT NULL,
    policy_name VARCHAR(120) NOT NULL,
    detect_type VARCHAR(40) NOT NULL,
    threshold DECIMAL(5,4) NOT NULL DEFAULT 0.8000,
    alarm_level VARCHAR(24) NOT NULL DEFAULT 'IMPORTANT',
    schedule_json JSON,
    cooldown_seconds INT NOT NULL DEFAULT 300,
    status VARCHAR(24) NOT NULL DEFAULT 'ENABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_ai_policy_project_code UNIQUE (project_id, policy_code),
    CONSTRAINT ck_ai_policy_type CHECK (detect_type IN ('HELMET', 'REFLECTIVE_VEST', 'SMOKE_FIRE', 'AREA_INTRUSION', 'PERSON')),
    CONSTRAINT ck_ai_policy_level CHECK (alarm_level IN ('CRITICAL', 'IMPORTANT', 'NORMAL')),
    CONSTRAINT ck_ai_policy_status CHECK (status IN ('ENABLED', 'DISABLED')),
    CONSTRAINT fk_ai_policy_project FOREIGN KEY (project_id) REFERENCES project(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE ai_policy_point (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    policy_id BIGINT NOT NULL,
    point_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_ai_policy_point UNIQUE (policy_id, point_id),
    CONSTRAINT fk_ai_policy_point_policy FOREIGN KEY (policy_id) REFERENCES ai_policy(id),
    CONSTRAINT fk_ai_policy_point_point FOREIGN KEY (point_id) REFERENCES camera_point(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE ai_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    area_id BIGINT NOT NULL,
    device_id BIGINT NOT NULL,
    point_id BIGINT,
    policy_id BIGINT,
    event_no VARCHAR(80) NOT NULL,
    event_type VARCHAR(40) NOT NULL,
    confidence DECIMAL(5,4) NOT NULL,
    event_time DATETIME NOT NULL,
    normalized_status VARCHAR(24) NOT NULL DEFAULT 'NEW',
    raw_payload JSON,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_ai_event_no UNIQUE (event_no),
    CONSTRAINT ck_ai_event_type CHECK (event_type IN ('HELMET', 'REFLECTIVE_VEST', 'SMOKE_FIRE', 'AREA_INTRUSION', 'PERSON')),
    CONSTRAINT ck_ai_event_status CHECK (normalized_status IN ('NEW', 'ALARMED', 'IGNORED', 'CLOSED')),
    CONSTRAINT fk_ai_event_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_ai_event_area FOREIGN KEY (area_id) REFERENCES construction_area(id),
    CONSTRAINT fk_ai_event_device FOREIGN KEY (device_id) REFERENCES ezviz_device(id),
    CONSTRAINT fk_ai_event_point FOREIGN KEY (point_id) REFERENCES camera_point(id),
    CONSTRAINT fk_ai_event_policy FOREIGN KEY (policy_id) REFERENCES ai_policy(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE event_evidence (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    evidence_type VARCHAR(24) NOT NULL,
    evidence_url VARCHAR(500) NOT NULL,
    thumbnail_url VARCHAR(500),
    bbox_json JSON,
    source VARCHAR(40) NOT NULL DEFAULT 'EZVIZ',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT ck_evidence_type CHECK (evidence_type IN ('SNAPSHOT', 'VIDEO_CLIP')),
    CONSTRAINT fk_event_evidence_event FOREIGN KEY (event_id) REFERENCES ai_event(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE alarm_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    rule_code VARCHAR(64) NOT NULL,
    rule_name VARCHAR(120) NOT NULL,
    event_type VARCHAR(40) NOT NULL,
    alarm_level VARCHAR(24) NOT NULL,
    push_channels JSON,
    cooldown_seconds INT NOT NULL DEFAULT 300,
    status VARCHAR(24) NOT NULL DEFAULT 'ENABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_alarm_rule_project_code UNIQUE (project_id, rule_code),
    CONSTRAINT ck_alarm_rule_level CHECK (alarm_level IN ('CRITICAL', 'IMPORTANT', 'NORMAL')),
    CONSTRAINT ck_alarm_rule_status CHECK (status IN ('ENABLED', 'DISABLED')),
    CONSTRAINT fk_alarm_rule_project FOREIGN KEY (project_id) REFERENCES project(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE alarm (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    area_id BIGINT NOT NULL,
    device_id BIGINT NOT NULL,
    point_id BIGINT,
    event_id BIGINT,
    rule_id BIGINT,
    owner_user_id BIGINT,
    alarm_no VARCHAR(80) NOT NULL,
    alarm_type VARCHAR(40) NOT NULL,
    alarm_level VARCHAR(24) NOT NULL,
    alarm_title VARCHAR(160) NOT NULL,
    alarm_status VARCHAR(24) NOT NULL DEFAULT 'PENDING_CONFIRM',
    occurred_at DATETIME NOT NULL,
    confirmed_at DATETIME,
    closed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_alarm_no UNIQUE (alarm_no),
    CONSTRAINT ck_alarm_level CHECK (alarm_level IN ('CRITICAL', 'IMPORTANT', 'NORMAL')),
    CONSTRAINT ck_alarm_status CHECK (alarm_status IN ('PENDING_CONFIRM', 'PROCESSING', 'PENDING_REVIEW', 'CLOSED', 'FALSE_POSITIVE')),
    CONSTRAINT fk_alarm_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_alarm_area FOREIGN KEY (area_id) REFERENCES construction_area(id),
    CONSTRAINT fk_alarm_device FOREIGN KEY (device_id) REFERENCES ezviz_device(id),
    CONSTRAINT fk_alarm_point FOREIGN KEY (point_id) REFERENCES camera_point(id),
    CONSTRAINT fk_alarm_event FOREIGN KEY (event_id) REFERENCES ai_event(id),
    CONSTRAINT fk_alarm_rule FOREIGN KEY (rule_id) REFERENCES alarm_rule(id),
    CONSTRAINT fk_alarm_owner FOREIGN KEY (owner_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE disposal_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    alarm_id BIGINT NOT NULL,
    assigned_team_id BIGINT,
    assignee_user_id BIGINT,
    task_no VARCHAR(80) NOT NULL,
    task_title VARCHAR(160) NOT NULL,
    task_status VARCHAR(24) NOT NULL DEFAULT 'PENDING_CONFIRM',
    due_at DATETIME,
    finished_at DATETIME,
    review_user_id BIGINT,
    review_result VARCHAR(24),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT uk_disposal_task_no UNIQUE (task_no),
    CONSTRAINT ck_disposal_task_status CHECK (task_status IN ('PENDING_CONFIRM', 'PROCESSING', 'PENDING_REVIEW', 'CLOSED', 'FALSE_POSITIVE')),
    CONSTRAINT ck_disposal_review_result CHECK (review_result IS NULL OR review_result IN ('PASS', 'REJECT')),
    CONSTRAINT fk_disposal_task_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_disposal_task_alarm FOREIGN KEY (alarm_id) REFERENCES alarm(id),
    CONSTRAINT fk_disposal_task_team FOREIGN KEY (assigned_team_id) REFERENCES team(id),
    CONSTRAINT fk_disposal_task_assignee FOREIGN KEY (assignee_user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_disposal_task_review_user FOREIGN KEY (review_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE disposal_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    alarm_id BIGINT NOT NULL,
    operator_user_id BIGINT,
    action_type VARCHAR(40) NOT NULL,
    action_note VARCHAR(500),
    attachment_json JSON,
    operated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT ck_disposal_log_action CHECK (action_type IN ('GENERATED', 'CONFIRMED', 'FALSE_POSITIVE', 'DISPATCHED', 'FEEDBACK', 'REVIEWED', 'CLOSED')),
    CONSTRAINT fk_disposal_log_task FOREIGN KEY (task_id) REFERENCES disposal_task(id),
    CONSTRAINT fk_disposal_log_alarm FOREIGN KEY (alarm_id) REFERENCES alarm(id),
    CONSTRAINT fk_disposal_log_operator FOREIGN KEY (operator_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE video_playback_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    device_id BIGINT NOT NULL,
    point_id BIGINT,
    alarm_id BIGINT,
    record_type VARCHAR(24) NOT NULL DEFAULT 'MANUAL_QUERY',
    started_at DATETIME NOT NULL,
    ended_at DATETIME NOT NULL,
    playback_url VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT ck_video_record_type CHECK (record_type IN ('MANUAL_QUERY', 'EVENT_CLIP')),
    CONSTRAINT fk_video_record_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_video_record_device FOREIGN KEY (device_id) REFERENCES ezviz_device(id),
    CONSTRAINT fk_video_record_point FOREIGN KEY (point_id) REFERENCES camera_point(id),
    CONSTRAINT fk_video_record_alarm FOREIGN KEY (alarm_id) REFERENCES alarm(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE notification_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    alarm_id BIGINT,
    receiver_user_id BIGINT,
    channel VARCHAR(24) NOT NULL,
    title VARCHAR(160) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    send_status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    sent_at DATETIME,
    read_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT ck_notification_channel CHECK (channel IN ('WEB', 'SMS', 'IM')),
    CONSTRAINT ck_notification_status CHECK (send_status IN ('PENDING', 'SENT', 'FAILED', 'READ')),
    CONSTRAINT fk_notification_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_notification_alarm FOREIGN KEY (alarm_id) REFERENCES alarm(id),
    CONSTRAINT fk_notification_receiver FOREIGN KEY (receiver_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT,
    operator_user_id BIGINT,
    module_name VARCHAR(80) NOT NULL,
    operation_type VARCHAR(60) NOT NULL,
    operation_desc VARCHAR(500) NOT NULL,
    request_ip VARCHAR(64),
    result_status VARCHAR(24) NOT NULL DEFAULT 'SUCCESS',
    operated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME,
    CONSTRAINT ck_operation_result CHECK (result_status IN ('SUCCESS', 'FAILED')),
    CONSTRAINT fk_operation_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_operation_operator FOREIGN KEY (operator_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_area_project ON construction_area(project_id);
CREATE INDEX idx_team_project ON team(project_id);
CREATE INDEX idx_personnel_project_team ON personnel(project_id, team_id);
CREATE INDEX idx_device_project_area ON ezviz_device(project_id, area_id);
CREATE INDEX idx_device_online_status ON ezviz_device(online_status);
CREATE INDEX idx_camera_point_area ON camera_point(area_id);
CREATE INDEX idx_ai_policy_type_status ON ai_policy(detect_type, status);
CREATE INDEX idx_ai_event_project_time ON ai_event(project_id, event_time);
CREATE INDEX idx_ai_event_type_status ON ai_event(event_type, normalized_status);
CREATE INDEX idx_alarm_project_status ON alarm(project_id, alarm_status);
CREATE INDEX idx_alarm_level_time ON alarm(alarm_level, occurred_at);
CREATE INDEX idx_alarm_area_time ON alarm(area_id, occurred_at);
CREATE INDEX idx_disposal_task_status ON disposal_task(task_status);
CREATE INDEX idx_disposal_task_alarm ON disposal_task(alarm_id);
CREATE INDEX idx_disposal_log_task_time ON disposal_log(task_id, operated_at);
CREATE INDEX idx_video_record_device_time ON video_playback_record(device_id, started_at);
CREATE INDEX idx_notification_receiver_status ON notification_message(receiver_user_id, send_status);
CREATE INDEX idx_operation_operator_time ON operation_log(operator_user_id, operated_at);
