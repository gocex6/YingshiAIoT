-- V17: Strip ROLE_ prefix from role codes to use business role codes
UPDATE sys_role SET role_code = 'ADMIN' WHERE role_code = 'ROLE_ADMIN';
UPDATE sys_role SET role_code = 'SAFETY_OFFICER' WHERE role_code = 'ROLE_SAFETY_OFFICER';
UPDATE sys_role SET role_code = 'TEAM_LEADER' WHERE role_code = 'ROLE_TEAM_LEADER';
UPDATE sys_role SET role_code = 'SUPERVISOR' WHERE role_code = 'ROLE_SUPERVISOR';
