UPDATE sys_user
SET display_name = CASE username
    WHEN 'admin' THEN '系统管理员'
    WHEN 'safety.zhang' THEN '安全员张工'
    WHEN 'leader.li' THEN '李班组长'
    WHEN 'supervisor.wang' THEN '王工'
    ELSE display_name
END
WHERE username IN ('admin', 'safety.zhang', 'leader.li', 'supervisor.wang');

UPDATE sys_role
SET role_name = CASE role_code
    WHEN 'ROLE_ADMIN' THEN '系统管理员'
    WHEN 'ROLE_SAFETY_OFFICER' THEN '安全员'
    WHEN 'ROLE_TEAM_LEADER' THEN '班组长'
    WHEN 'ROLE_SUPERVISOR' THEN '监管人员'
    ELSE role_name
END,
description = CASE role_code
    WHEN 'ROLE_ADMIN' THEN '拥有系统配置和全局管理权限'
    WHEN 'ROLE_SAFETY_OFFICER' THEN '负责告警确认、派单和复核'
    WHEN 'ROLE_TEAM_LEADER' THEN '负责整改任务反馈'
    WHEN 'ROLE_SUPERVISOR' THEN '查看安全态势与处置闭环'
    ELSE description
END
WHERE role_code IN ('ROLE_ADMIN', 'ROLE_SAFETY_OFFICER', 'ROLE_TEAM_LEADER', 'ROLE_SUPERVISOR');

UPDATE sys_permission
SET permission_name = CASE permission_code
    WHEN 'dashboard:view' THEN '首页看板查看'
    WHEN 'device:manage' THEN '设备管理'
    WHEN 'video:view' THEN '视频中心查看'
    WHEN 'ai_event:view' THEN 'AI 事件中心查看'
    WHEN 'alarm:manage' THEN '告警管理'
    WHEN 'workflow:manage' THEN '处置闭环管理'
    WHEN 'people:manage' THEN '人员与区域管理'
    WHEN 'system:manage' THEN '系统管理'
    ELSE permission_name
END
WHERE permission_code IN ('dashboard:view', 'device:manage', 'video:view', 'ai_event:view', 'alarm:manage', 'workflow:manage', 'people:manage', 'system:manage');

UPDATE project
SET project_name = '星河湾一期',
    address = '示例市高新区星河湾一期工地',
    manager_name = '王工'
WHERE project_code = 'XHW-P1';

UPDATE construction_area
SET area_name = CASE area_code
    WHEN 'MAIN' THEN '主体施工区'
    WHEN 'MAIN-A2' THEN '主体施工区 A2'
    WHEN 'MAIN-B1' THEN '主体施工区 B1'
    WHEN 'MATERIAL' THEN '材料堆放区'
    WHEN 'POWER' THEN '配电房'
    WHEN 'TOWER' THEN '塔吊作业区'
    WHEN 'LIVING' THEN '生活区'
    ELSE area_name
END,
description = CASE area_code
    WHEN 'MAIN' THEN '主体结构作业面'
    WHEN 'MAIN-A2' THEN 'A2 入口和主体作业通道'
    WHEN 'MAIN-B1' THEN 'B1 区主体作业面'
    WHEN 'MATERIAL' THEN '易燃材料堆放与临时仓储'
    WHEN 'POWER' THEN '临时用电重点区域'
    WHEN 'TOWER' THEN '塔吊北侧吊装覆盖区'
    WHEN 'LIVING' THEN '生活区入口与通道'
    ELSE description
END
WHERE area_code IN ('MAIN', 'MAIN-A2', 'MAIN-B1', 'MATERIAL', 'POWER', 'TOWER', 'LIVING');

UPDATE team
SET team_name = CASE team_code
    WHEN 'TEAM-CIVIL' THEN '土建一班组'
    WHEN 'TEAM-ELECTRIC' THEN '临电运维班组'
    WHEN 'TEAM-MATERIAL' THEN '材料管理班组'
    ELSE team_name
END,
leader_name = CASE team_code
    WHEN 'TEAM-CIVIL' THEN '李班组长'
    WHEN 'TEAM-ELECTRIC' THEN '赵班组长'
    WHEN 'TEAM-MATERIAL' THEN '周班组长'
    ELSE leader_name
END
WHERE team_code IN ('TEAM-CIVIL', 'TEAM-ELECTRIC', 'TEAM-MATERIAL');

UPDATE personnel
SET name = CASE personnel_no
    WHEN 'P-SAFE-001' THEN '安全员张工'
    WHEN 'P-CIVIL-001' THEN '李班组长'
    WHEN 'P-SUP-001' THEN '王工'
    ELSE name
END
WHERE personnel_no IN ('P-SAFE-001', 'P-CIVIL-001', 'P-SUP-001');

UPDATE electronic_fence
SET fence_name = CASE fence_code
    WHEN 'FENCE-POWER-001' THEN '配电房电子围栏'
    WHEN 'FENCE-MATERIAL-001' THEN '材料区烟火重点围栏'
    ELSE fence_name
END
WHERE fence_code IN ('FENCE-POWER-001', 'FENCE-MATERIAL-001');

UPDATE device_group
SET group_name = CASE group_code
    WHEN 'GROUP-MAIN' THEN '主体施工区设备组'
    WHEN 'GROUP-MATERIAL' THEN '材料区设备组'
    WHEN 'GROUP-POWER' THEN '配电房设备组'
    WHEN 'GROUP-LIVING' THEN '生活区设备组'
    ELSE group_name
END,
description = CASE group_code
    WHEN 'GROUP-MAIN' THEN '主体施工区摄像机与通道'
    WHEN 'GROUP-MATERIAL' THEN '材料堆放区烟火识别设备'
    WHEN 'GROUP-POWER' THEN '配电房区域入侵设备'
    WHEN 'GROUP-LIVING' THEN '生活区出入口设备'
    ELSE description
END
WHERE group_code IN ('GROUP-MAIN', 'GROUP-MATERIAL', 'GROUP-POWER', 'GROUP-LIVING');

UPDATE ezviz_device
SET device_name = CASE device_serial
    WHEN 'YS-A2-001' THEN 'A2 入口枪机'
    WHEN 'YS-M-009' THEN '材料区球机'
    WHEN 'YS-P-016' THEN '配电房枪机'
    WHEN 'YS-T-021' THEN '塔吊北侧'
    WHEN 'YS-L-006' THEN '生活区入口'
    ELSE device_name
END,
remark = CASE device_serial
    WHEN 'YS-A2-001' THEN '主体施工区入口'
    WHEN 'YS-M-009' THEN '材料堆放区重点点位'
    WHEN 'YS-P-016' THEN '配电房门口'
    WHEN 'YS-T-021' THEN '塔吊北侧吊装区'
    WHEN 'YS-L-006' THEN '生活区入口'
    ELSE remark
END
WHERE device_serial IN ('YS-A2-001', 'YS-M-009', 'YS-P-016', 'YS-T-021', 'YS-L-006');

UPDATE camera_point
SET point_name = CASE point_code
    WHEN 'POINT-A2-ENTRY' THEN 'A2 入口'
    WHEN 'POINT-MATERIAL' THEN '材料堆放区球机'
    WHEN 'POINT-POWER' THEN '配电房门口'
    WHEN 'POINT-TOWER-N' THEN '塔吊北侧'
    WHEN 'POINT-LIVING-ENTRY' THEN '生活区入口'
    ELSE point_name
END,
install_location = CASE point_code
    WHEN 'POINT-A2-ENTRY' THEN '主体施工区 A2 入口立杆'
    WHEN 'POINT-MATERIAL' THEN '材料区西侧立杆'
    WHEN 'POINT-POWER' THEN '配电房正门上方'
    WHEN 'POINT-TOWER-N' THEN '塔吊北侧作业面'
    WHEN 'POINT-LIVING-ENTRY' THEN '生活区入口岗亭'
    ELSE install_location
END
WHERE point_code IN ('POINT-A2-ENTRY', 'POINT-MATERIAL', 'POINT-POWER', 'POINT-TOWER-N', 'POINT-LIVING-ENTRY');

UPDATE ai_policy
SET policy_name = CASE policy_code
    WHEN 'POLICY-HELMET' THEN '安全帽检测'
    WHEN 'POLICY-VEST' THEN '反光衣识别'
    WHEN 'POLICY-FIRE' THEN '烟火识别'
    WHEN 'POLICY-INTRUSION' THEN '区域入侵'
    ELSE policy_name
END
WHERE policy_code IN ('POLICY-HELMET', 'POLICY-VEST', 'POLICY-FIRE', 'POLICY-INTRUSION');

UPDATE alarm_rule
SET rule_name = CASE rule_code
    WHEN 'RULE-HELMET' THEN '未佩戴安全帽告警'
    WHEN 'RULE-VEST' THEN '反光衣违规告警'
    WHEN 'RULE-FIRE' THEN '烟火风险告警'
    WHEN 'RULE-INTRUSION' THEN '区域入侵告警'
    ELSE rule_name
END
WHERE rule_code IN ('RULE-HELMET', 'RULE-VEST', 'RULE-FIRE', 'RULE-INTRUSION');

UPDATE ai_event
SET raw_payload = CASE event_no
    WHEN 'EVT-20260507-0001' THEN JSON_OBJECT('source', 'demo', 'label', '未佩戴安全帽')
    WHEN 'EVT-20260507-0002' THEN JSON_OBJECT('source', 'demo', 'label', '烟火识别')
    WHEN 'EVT-20260507-0003' THEN JSON_OBJECT('source', 'demo', 'label', '区域入侵')
    WHEN 'EVT-20260507-0004' THEN JSON_OBJECT('source', 'demo', 'label', '反光衣违规')
    ELSE raw_payload
END
WHERE event_no IN ('EVT-20260507-0001', 'EVT-20260507-0002', 'EVT-20260507-0003', 'EVT-20260507-0004');

UPDATE alarm
SET alarm_title = CASE alarm_no
    WHEN 'ALM-20260507-0001' THEN '材料堆放区疑似烟火风险'
    WHEN 'ALM-20260507-0002' THEN '主体施工区 A2 未佩戴安全帽'
    WHEN 'ALM-20260507-0003' THEN '配电房区域入侵'
    WHEN 'ALM-20260507-0004' THEN 'B1 区反光衣违规'
    ELSE alarm_title
END
WHERE alarm_no IN ('ALM-20260507-0001', 'ALM-20260507-0002', 'ALM-20260507-0003', 'ALM-20260507-0004');

UPDATE disposal_task
SET task_title = CASE task_no
    WHEN 'TASK-20260507-0001' THEN '材料堆放区疑似烟火风险确认'
    WHEN 'TASK-20260507-0002' THEN '主体施工区 A2 安全帽整改'
    WHEN 'TASK-20260507-0003' THEN '配电房区域入侵复核'
    WHEN 'TASK-20260507-0004' THEN 'B1 区反光衣违规整改'
    ELSE task_title
END
WHERE task_no IN ('TASK-20260507-0001', 'TASK-20260507-0002', 'TASK-20260507-0003', 'TASK-20260507-0004');

UPDATE disposal_log
SET action_note = CASE
    WHEN alarm_id = 1 AND action_type = 'GENERATED' THEN 'AI 事件触发告警并生成待确认任务'
    WHEN alarm_id = 2 AND action_type = 'GENERATED' THEN 'AI 事件触发告警并生成处置任务'
    WHEN alarm_id = 2 AND action_type = 'CONFIRMED' THEN '安全员确认告警有效'
    WHEN alarm_id = 2 AND action_type = 'DISPATCHED' THEN '派发给土建一班组整改'
    WHEN alarm_id = 3 AND action_type = 'CONFIRMED' THEN '安全员确认配电房入侵告警有效'
    WHEN alarm_id = 3 AND action_type = 'FEEDBACK' THEN '班组已检查配电房门禁并反馈'
    WHEN alarm_id = 4 AND action_type = 'CLOSED' THEN '复核通过并关闭告警'
    ELSE action_note
END
WHERE alarm_id IN (1, 2, 3, 4);

UPDATE notification_message
SET title = CASE alarm_id
    WHEN 1 THEN '紧急：材料区烟火疑似'
    WHEN 2 THEN '重要：A2 入口未戴安全帽'
    WHEN 3 THEN '流程：整改任务待复核'
    ELSE title
END,
content = CASE alarm_id
    WHEN 1 THEN '材料堆放区球机识别到疑似烟火风险，请立即确认。'
    WHEN 2 THEN 'A2 入口枪机识别到未佩戴安全帽行为。'
    WHEN 3 THEN '配电房区域入侵整改任务已反馈，等待复核。'
    ELSE content
END
WHERE alarm_id IN (1, 2, 3);

UPDATE operation_log
SET module_name = CASE operation_type
    WHEN 'SEED_INIT' THEN '系统管理'
    WHEN 'CONFIRM_ALARM' THEN '告警管理'
    WHEN 'DISPATCH_TASK' THEN '处置闭环'
    ELSE module_name
END,
operation_desc = CASE operation_type
    WHEN 'SEED_INIT' THEN '初始化智慧工地 AIoT 演示数据'
    WHEN 'CONFIRM_ALARM' THEN '确认主体施工区 A2 未佩戴安全帽告警有效'
    WHEN 'DISPATCH_TASK' THEN '派发主体施工区 A2 安全帽整改任务'
    ELSE operation_desc
END
WHERE operation_type IN ('SEED_INIT', 'CONFIRM_ALARM', 'DISPATCH_TASK');
