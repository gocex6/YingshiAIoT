UPDATE sys_user SET password_hash = '{bcrypt}$2a$10$91qb0YqDa4Njr.II1Smif.Zy4oCCgjRxtimE/5BtJtE4oGTXhY0hm' WHERE username = 'admin';
UPDATE sys_user SET password_hash = '{bcrypt}$2a$10$91qb0YqDa4Njr.II1Smif.Zy4oCCgjRxtimE/5BtJtE4oGTXhY0hm' WHERE username = 'safety.zhang';
UPDATE sys_user SET password_hash = '{bcrypt}$2a$10$91qb0YqDa4Njr.II1Smif.Zy4oCCgjRxtimE/5BtJtE4oGTXhY0hm' WHERE username = 'leader.li';
UPDATE sys_user SET password_hash = '{bcrypt}$2a$10$91qb0YqDa4Njr.II1Smif.Zy4oCCgjRxtimE/5BtJtE4oGTXhY0hm' WHERE username = 'supervisor.wang';

INSERT INTO sys_permission (permission_code, permission_name, resource_type)
VALUES
('ezviz:token:refresh', 'Refresh EZVIZ token', 'API'),
('ezviz:alarm_mapping:manage', 'Manage EZVIZ alarm type mappings', 'API')
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, p.id FROM sys_permission p
WHERE p.permission_code IN ('ezviz:token:refresh', 'ezviz:alarm_mapping:manage')
ON DUPLICATE KEY UPDATE role_id = role_id;

INSERT INTO ezviz_alarm_type_mapping (external_type, external_name, mapped_event_type, alarm_level, source_version)
VALUES
('HELMET', 'Helmet detection', 'HELMET', 'IMPORTANT', 'P0_DEFAULT'),
('SAFETY_HELMET', 'Safety helmet detection', 'HELMET', 'IMPORTANT', 'P0_DEFAULT'),
('NO_HELMET', 'No helmet', 'HELMET', 'IMPORTANT', 'P0_DEFAULT'),
('REFLECTIVE_VEST', 'Reflective vest detection', 'REFLECTIVE_VEST', 'IMPORTANT', 'P0_DEFAULT'),
('NO_REFLECTIVE_VEST', 'No reflective vest', 'REFLECTIVE_VEST', 'IMPORTANT', 'P0_DEFAULT'),
('SMOKE', 'Smoke detection', 'SMOKE_FIRE', 'CRITICAL', 'P0_DEFAULT'),
('FIRE', 'Fire detection', 'SMOKE_FIRE', 'CRITICAL', 'P0_DEFAULT'),
('SMOKE_FIRE', 'Smoke or fire detection', 'SMOKE_FIRE', 'CRITICAL', 'P0_DEFAULT'),
('AREA_INTRUSION', 'Area intrusion', 'AREA_INTRUSION', 'IMPORTANT', 'P0_DEFAULT'),
('INTRUSION', 'Intrusion detection', 'AREA_INTRUSION', 'IMPORTANT', 'P0_DEFAULT'),
('PERSON', 'Person detection', 'PERSON', 'NORMAL', 'P0_DEFAULT')
ON DUPLICATE KEY UPDATE
    external_name = VALUES(external_name),
    mapped_event_type = VALUES(mapped_event_type),
    alarm_level = VALUES(alarm_level),
    enabled = 1,
    source_version = VALUES(source_version);
