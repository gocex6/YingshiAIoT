INSERT INTO sys_user (id, username, password_hash, display_name, phone, email, user_type, status) VALUES
(1, 'admin', '{noop}admin123', '系统管理员', '13800000001', 'admin@example.local', 'ADMIN', 'ENABLED'),
(2, 'safety.zhang', '{noop}safety123', '安全员张工', '13800000002', 'safety.zhang@example.local', 'SAFETY_OFFICER', 'ENABLED'),
(3, 'leader.li', '{noop}leader123', '李班组长', '13800000003', 'leader.li@example.local', 'TEAM_LEADER', 'ENABLED'),
(4, 'supervisor.wang', '{noop}supervisor123', '王工', '13800000004', 'supervisor.wang@example.local', 'SUPERVISOR', 'ENABLED');

INSERT INTO sys_role (id, role_code, role_name, description) VALUES
(1, 'ROLE_ADMIN', '系统管理员', '拥有系统配置和全局管理权限'),
(2, 'ROLE_SAFETY_OFFICER', '安全员', '负责告警确认、派单和复核'),
(3, 'ROLE_TEAM_LEADER', '班组长', '负责整改任务反馈'),
(4, 'ROLE_SUPERVISOR', '监管人员', '查看安全态势与处置闭环');

INSERT INTO sys_permission (id, permission_code, permission_name, resource_type) VALUES
(1, 'dashboard:view', '首页看板查看', 'MENU'),
(2, 'device:manage', '设备管理', 'MENU'),
(3, 'video:view', '视频中心查看', 'MENU'),
(4, 'ai_event:view', 'AI 事件中心查看', 'MENU'),
(5, 'alarm:manage', '告警管理', 'MENU'),
(6, 'workflow:manage', '处置闭环管理', 'MENU'),
(7, 'people:manage', '人员与区域管理', 'MENU'),
(8, 'system:manage', '系统管理', 'MENU');

INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 4);

INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8),
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6), (2, 7),
(3, 1), (3, 5), (3, 6),
(4, 1), (4, 3), (4, 4), (4, 5), (4, 6);

INSERT INTO project (id, project_code, project_name, address, manager_name, status, started_at) VALUES
(1, 'XHW-P1', '星河湾一期', '示例市高新区星河湾一期工地', '王工', 'ACTIVE', '2026-01-05');

INSERT INTO construction_area (id, project_id, parent_id, area_code, area_name, risk_level, description) VALUES
(1, 1, NULL, 'MAIN', '主体施工区', 'HIGH', '主体结构作业面'),
(2, 1, 1, 'MAIN-A2', '主体施工区 A2', 'HIGH', 'A2 入口和主体作业通道'),
(3, 1, 1, 'MAIN-B1', '主体施工区 B1', 'HIGH', 'B1 区主体作业面'),
(4, 1, NULL, 'MATERIAL', '材料堆放区', 'CRITICAL', '易燃材料堆放与临时仓储'),
(5, 1, NULL, 'POWER', '配电房', 'CRITICAL', '临时用电重点区域'),
(6, 1, NULL, 'TOWER', '塔吊作业区', 'HIGH', '塔吊北侧吊装覆盖区'),
(7, 1, NULL, 'LIVING', '生活区', 'NORMAL', '生活区入口与通道');

INSERT INTO team (id, project_id, team_code, team_name, leader_name, leader_phone, status) VALUES
(1, 1, 'TEAM-CIVIL', '土建一班组', '李班组长', '13800000003', 'ACTIVE'),
(2, 1, 'TEAM-ELECTRIC', '临电运维班组', '赵班组长', '13800000005', 'ACTIVE'),
(3, 1, 'TEAM-MATERIAL', '材料管理班组', '周班组长', '13800000006', 'ACTIVE');

INSERT INTO personnel (id, project_id, team_id, user_id, personnel_no, name, phone, role_type, certificate_no, status) VALUES
(1, 1, NULL, 2, 'P-SAFE-001', '安全员张工', '13800000002', 'SAFETY_OFFICER', 'SAFE-2026-001', 'ACTIVE'),
(2, 1, 1, 3, 'P-CIVIL-001', '李班组长', '13800000003', 'TEAM_LEADER', 'TEAM-2026-001', 'ACTIVE'),
(3, 1, NULL, 4, 'P-SUP-001', '王工', '13800000004', 'SUPERVISOR', 'SUP-2026-001', 'ACTIVE');

INSERT INTO electronic_fence (id, project_id, area_id, fence_code, fence_name, risk_type, geometry_json, status) VALUES
(1, 1, 5, 'FENCE-POWER-001', '配电房电子围栏', 'AREA_INTRUSION', JSON_OBJECT('type', 'polygon', 'points', JSON_ARRAY(JSON_ARRAY(0, 0), JSON_ARRAY(100, 0), JSON_ARRAY(100, 80), JSON_ARRAY(0, 80))), 'ENABLED'),
(2, 1, 4, 'FENCE-MATERIAL-001', '材料区烟火重点围栏', 'SMOKE_FIRE', JSON_OBJECT('type', 'polygon', 'points', JSON_ARRAY(JSON_ARRAY(10, 10), JSON_ARRAY(120, 10), JSON_ARRAY(120, 90), JSON_ARRAY(10, 90))), 'ENABLED');

INSERT INTO device_group (id, project_id, parent_id, group_code, group_name, description) VALUES
(1, 1, NULL, 'GROUP-MAIN', '主体施工区设备组', '主体施工区摄像机与通道'),
(2, 1, NULL, 'GROUP-MATERIAL', '材料区设备组', '材料堆放区烟火识别设备'),
(3, 1, NULL, 'GROUP-POWER', '配电房设备组', '配电房区域入侵设备'),
(4, 1, NULL, 'GROUP-LIVING', '生活区设备组', '生活区出入口设备');

INSERT INTO ezviz_device (id, project_id, area_id, group_id, device_serial, device_name, device_type, model, channel_count, online_status, capability_json, last_online_at, last_offline_at, remark) VALUES
(1, 1, 2, 1, 'YS-A2-001', 'A2 入口枪机', 'CAMERA', 'EZVIZ-C6C', 1, 'ONLINE', JSON_ARRAY('HELMET', 'REFLECTIVE_VEST', 'PREVIEW', 'PLAYBACK'), '2026-05-07 08:00:00', NULL, '主体施工区入口'),
(2, 1, 4, 2, 'YS-M-009', '材料区球机', 'PTZ_CAMERA', 'EZVIZ-C8W', 1, 'ONLINE', JSON_ARRAY('SMOKE_FIRE', 'AREA_INTRUSION', 'PREVIEW', 'PLAYBACK'), '2026-05-07 08:00:00', NULL, '材料堆放区重点点位'),
(3, 1, 5, 3, 'YS-P-016', '配电房枪机', 'CAMERA', 'EZVIZ-C6N', 1, 'OFFLINE', JSON_ARRAY('AREA_INTRUSION', 'PREVIEW', 'PLAYBACK'), '2026-05-07 09:48:00', '2026-05-07 14:11:00', '配电房门口'),
(4, 1, 6, 1, 'YS-T-021', '塔吊北侧', 'CAMERA', 'EZVIZ-C6C', 1, 'ONLINE', JSON_ARRAY('HELMET', 'PREVIEW', 'PLAYBACK'), '2026-05-07 08:00:00', NULL, '塔吊北侧吊装区'),
(5, 1, 7, 4, 'YS-L-006', '生活区入口', 'CAMERA', 'EZVIZ-C6C', 1, 'ONLINE', JSON_ARRAY('PERSON', 'PREVIEW', 'PLAYBACK'), '2026-05-07 08:00:00', NULL, '生活区入口');

INSERT INTO camera_point (id, project_id, area_id, device_id, point_code, point_name, channel_no, install_location, risk_type, status) VALUES
(1, 1, 2, 1, 'POINT-A2-ENTRY', 'A2 入口', 1, '主体施工区 A2 入口立杆', 'PERSON_SAFETY', 'ENABLED'),
(2, 1, 4, 2, 'POINT-MATERIAL', '材料堆放区球机', 1, '材料区西侧立杆', 'SMOKE_FIRE', 'ENABLED'),
(3, 1, 5, 3, 'POINT-POWER', '配电房门口', 1, '配电房正门上方', 'AREA_INTRUSION', 'MAINTENANCE'),
(4, 1, 6, 4, 'POINT-TOWER-N', '塔吊北侧', 1, '塔吊北侧作业面', 'PERSON_SAFETY', 'ENABLED'),
(5, 1, 7, 5, 'POINT-LIVING-ENTRY', '生活区入口', 1, '生活区入口岗亭', 'PERSON', 'ENABLED');

INSERT INTO ai_policy (id, project_id, policy_code, policy_name, detect_type, threshold, alarm_level, schedule_json, cooldown_seconds, status) VALUES
(1, 1, 'POLICY-HELMET', '安全帽检测', 'HELMET', 0.8500, 'IMPORTANT', JSON_OBJECT('mode', 'all_day'), 300, 'ENABLED'),
(2, 1, 'POLICY-VEST', '反光衣识别', 'REFLECTIVE_VEST', 0.8000, 'IMPORTANT', JSON_OBJECT('mode', 'all_day'), 300, 'ENABLED'),
(3, 1, 'POLICY-FIRE', '烟火识别', 'SMOKE_FIRE', 0.8200, 'CRITICAL', JSON_OBJECT('mode', 'all_day'), 120, 'ENABLED'),
(4, 1, 'POLICY-INTRUSION', '区域入侵', 'AREA_INTRUSION', 0.7800, 'IMPORTANT', JSON_OBJECT('mode', 'night', 'start', '19:00', 'end', '06:00'), 300, 'ENABLED');

INSERT INTO ai_policy_point (policy_id, point_id) VALUES
(1, 1), (1, 4), (2, 1), (2, 4), (3, 2), (4, 2), (4, 3);

INSERT INTO alarm_rule (id, project_id, rule_code, rule_name, event_type, alarm_level, push_channels, cooldown_seconds, status) VALUES
(1, 1, 'RULE-HELMET', '未佩戴安全帽告警', 'HELMET', 'IMPORTANT', JSON_ARRAY('WEB'), 300, 'ENABLED'),
(2, 1, 'RULE-VEST', '反光衣违规告警', 'REFLECTIVE_VEST', 'IMPORTANT', JSON_ARRAY('WEB'), 300, 'ENABLED'),
(3, 1, 'RULE-FIRE', '烟火风险告警', 'SMOKE_FIRE', 'CRITICAL', JSON_ARRAY('WEB'), 120, 'ENABLED'),
(4, 1, 'RULE-INTRUSION', '区域入侵告警', 'AREA_INTRUSION', 'IMPORTANT', JSON_ARRAY('WEB'), 300, 'ENABLED');

INSERT INTO ai_event (id, project_id, area_id, device_id, point_id, policy_id, event_no, event_type, confidence, event_time, normalized_status, raw_payload) VALUES
(1, 1, 2, 1, 1, 1, 'EVT-20260507-0001', 'HELMET', 0.9100, '2026-05-07 14:23:16', 'ALARMED', JSON_OBJECT('source', 'demo', 'label', '未佩戴安全帽')),
(2, 1, 4, 2, 2, 3, 'EVT-20260507-0002', 'SMOKE_FIRE', 0.8800, '2026-05-07 13:52:09', 'ALARMED', JSON_OBJECT('source', 'demo', 'label', '烟火识别')),
(3, 1, 5, 3, 3, 4, 'EVT-20260507-0003', 'AREA_INTRUSION', 0.8600, '2026-05-07 11:17:02', 'CLOSED', JSON_OBJECT('source', 'demo', 'label', '区域入侵')),
(4, 1, 3, 1, 1, 2, 'EVT-20260507-0004', 'REFLECTIVE_VEST', 0.7900, '2026-05-07 10:42:31', 'ALARMED', JSON_OBJECT('source', 'demo', 'label', '反光衣违规'));

INSERT INTO event_evidence (event_id, evidence_type, evidence_url, thumbnail_url, bbox_json, source) VALUES
(1, 'SNAPSHOT', 'https://example.local/evidence/helmet-0001.jpg', 'https://example.local/evidence/helmet-0001-thumb.jpg', JSON_ARRAY(JSON_OBJECT('x', 320, 'y', 180, 'w', 120, 'h', 160)), 'EZVIZ'),
(2, 'SNAPSHOT', 'https://example.local/evidence/fire-0002.jpg', 'https://example.local/evidence/fire-0002-thumb.jpg', JSON_ARRAY(JSON_OBJECT('x', 410, 'y', 210, 'w', 160, 'h', 130)), 'EZVIZ'),
(2, 'VIDEO_CLIP', 'https://example.local/evidence/fire-0002.mp4', NULL, NULL, 'EZVIZ'),
(3, 'SNAPSHOT', 'https://example.local/evidence/intrusion-0003.jpg', 'https://example.local/evidence/intrusion-0003-thumb.jpg', JSON_ARRAY(JSON_OBJECT('x', 220, 'y', 150, 'w', 110, 'h', 210)), 'EZVIZ');

INSERT INTO alarm (id, project_id, area_id, device_id, point_id, event_id, rule_id, owner_user_id, alarm_no, alarm_type, alarm_level, alarm_title, alarm_status, occurred_at, confirmed_at, closed_at) VALUES
(1, 1, 4, 2, 2, 2, 3, 2, 'ALM-20260507-0001', 'SMOKE_FIRE', 'CRITICAL', '材料堆放区疑似烟火风险', 'PENDING_CONFIRM', '2026-05-07 13:52:09', NULL, NULL),
(2, 1, 2, 1, 1, 1, 1, 2, 'ALM-20260507-0002', 'HELMET', 'IMPORTANT', '主体施工区 A2 未佩戴安全帽', 'PROCESSING', '2026-05-07 14:23:16', '2026-05-07 14:25:00', NULL),
(3, 1, 5, 3, 3, 3, 4, 4, 'ALM-20260507-0003', 'AREA_INTRUSION', 'IMPORTANT', '配电房区域入侵', 'PENDING_REVIEW', '2026-05-07 11:17:02', '2026-05-07 11:20:00', NULL),
(4, 1, 3, 1, 1, 4, 2, 2, 'ALM-20260507-0004', 'REFLECTIVE_VEST', 'NORMAL', 'B1 区反光衣违规', 'CLOSED', '2026-05-07 10:42:31', '2026-05-07 10:45:00', '2026-05-07 12:10:00');

INSERT INTO disposal_task (id, project_id, alarm_id, assigned_team_id, assignee_user_id, task_no, task_title, task_status, due_at, finished_at, review_user_id, review_result) VALUES
(1, 1, 1, 3, 3, 'TASK-20260507-0001', '材料堆放区疑似烟火风险确认', 'PENDING_CONFIRM', '2026-05-07 14:22:09', NULL, 2, NULL),
(2, 1, 2, 1, 3, 'TASK-20260507-0002', '主体施工区 A2 安全帽整改', 'PROCESSING', '2026-05-07 15:23:16', NULL, 2, NULL),
(3, 1, 3, 2, 3, 'TASK-20260507-0003', '配电房区域入侵复核', 'PENDING_REVIEW', '2026-05-07 12:17:02', '2026-05-07 11:55:00', 2, NULL),
(4, 1, 4, 1, 3, 'TASK-20260507-0004', 'B1 区反光衣违规整改', 'CLOSED', '2026-05-07 11:42:31', '2026-05-07 11:30:00', 2, 'PASS');

INSERT INTO disposal_log (task_id, alarm_id, operator_user_id, action_type, action_note, attachment_json, operated_at) VALUES
(1, 1, NULL, 'GENERATED', 'AI 事件触发告警并生成待确认任务', NULL, '2026-05-07 13:52:09'),
(2, 2, NULL, 'GENERATED', 'AI 事件触发告警并生成处置任务', NULL, '2026-05-07 14:23:16'),
(2, 2, 2, 'CONFIRMED', '安全员确认告警有效', NULL, '2026-05-07 14:25:00'),
(2, 2, 2, 'DISPATCHED', '派发给土建一班组整改', NULL, '2026-05-07 14:28:00'),
(3, 3, 2, 'CONFIRMED', '安全员确认配电房入侵告警有效', NULL, '2026-05-07 11:20:00'),
(3, 3, 3, 'FEEDBACK', '班组已检查配电房门禁并反馈', JSON_ARRAY('https://example.local/workflow/power-feedback.jpg'), '2026-05-07 11:55:00'),
(4, 4, 2, 'CLOSED', '复核通过并关闭告警', NULL, '2026-05-07 12:10:00');

INSERT INTO video_playback_record (project_id, device_id, point_id, alarm_id, record_type, started_at, ended_at, playback_url) VALUES
(1, 1, 1, 2, 'EVENT_CLIP', '2026-05-07 14:20:00', '2026-05-07 14:30:00', 'https://example.local/playback/helmet-0001.m3u8'),
(1, 2, 2, 1, 'EVENT_CLIP', '2026-05-07 13:49:00', '2026-05-07 13:58:00', 'https://example.local/playback/fire-0002.m3u8'),
(1, 1, 1, NULL, 'MANUAL_QUERY', '2026-05-07 14:00:00', '2026-05-07 15:00:00', 'https://example.local/playback/manual-a2.m3u8');

INSERT INTO notification_message (project_id, alarm_id, receiver_user_id, channel, title, content, send_status, sent_at, read_at) VALUES
(1, 1, 2, 'WEB', '紧急：材料区烟火疑似', '材料堆放区球机识别到疑似烟火风险，请立即确认。', 'SENT', '2026-05-07 13:52:12', NULL),
(1, 2, 2, 'WEB', '重要：A2 入口未戴安全帽', 'A2 入口枪机识别到未佩戴安全帽行为。', 'READ', '2026-05-07 14:23:20', '2026-05-07 14:24:00'),
(1, 3, 4, 'WEB', '流程：整改任务待复核', '配电房区域入侵整改任务已反馈，等待复核。', 'SENT', '2026-05-07 11:55:05', NULL);

INSERT INTO operation_log (project_id, operator_user_id, module_name, operation_type, operation_desc, request_ip, result_status, operated_at) VALUES
(1, 1, '系统管理', 'SEED_INIT', '初始化智慧工地 AIoT 演示数据', '127.0.0.1', 'SUCCESS', '2026-05-07 08:00:00'),
(1, 2, '告警管理', 'CONFIRM_ALARM', '确认主体施工区 A2 未佩戴安全帽告警有效', '127.0.0.1', 'SUCCESS', '2026-05-07 14:25:00'),
(1, 2, '处置闭环', 'DISPATCH_TASK', '派发主体施工区 A2 安全帽整改任务', '127.0.0.1', 'SUCCESS', '2026-05-07 14:28:00');
