-- V19: Add CUSTOMER role + clean demo data for mid-term review
-- Customer role: view-only access to core features (video, AI events, alarms, workflow)
-- No access to device management, people management, or system settings

ALTER TABLE sys_user DROP CHECK ck_sys_user_type;
ALTER TABLE sys_user ADD CONSTRAINT ck_sys_user_type CHECK (user_type IN ('ADMIN', 'SAFETY_OFFICER', 'TEAM_LEADER', 'SUPERVISOR', 'CUSTOMER'));

INSERT INTO sys_role (id, role_code, role_name, description) VALUES
(5, 'CUSTOMER', '客户', '客户账号，可查看视频、AI事件、告警与处置闭环，无系统管理权限');

INSERT INTO sys_user (id, username, password_hash, display_name, phone, email, user_type, status) VALUES
(5, 'customer', '{noop}customer123', '客户账号', '13900000001', 'customer@example.local', 'CUSTOMER', 'ENABLED');

INSERT INTO sys_user_role (user_id, role_id) VALUES (5, 5);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 5, p.id FROM sys_permission p
WHERE p.permission_code IN ('dashboard:view', 'video:view', 'ai_event:view', 'alarm:manage', 'workflow:manage');

-- Clean up simulated demo data for a clean mid-term review presentation
DELETE FROM event_evidence WHERE event_id IN (SELECT id FROM ai_event WHERE raw_payload->>'$.source' = 'demo');
DELETE FROM ai_event WHERE raw_payload->>'$.source' = 'demo';
DELETE FROM disposal_log WHERE task_id IN (SELECT id FROM disposal_task);
DELETE FROM disposal_task;
DELETE FROM notification_message;
DELETE FROM video_playback_record;
DELETE FROM alarm;
DELETE FROM operation_log;
