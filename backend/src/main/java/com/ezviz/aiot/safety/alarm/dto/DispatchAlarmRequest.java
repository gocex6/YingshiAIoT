package com.ezviz.aiot.safety.alarm.dto;

public record DispatchAlarmRequest(
        Long assignedTeamId,
        Long assigneeUserId,
        Long operatorUserId,
        String note
) {
}
