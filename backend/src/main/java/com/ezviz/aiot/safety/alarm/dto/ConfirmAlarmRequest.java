package com.ezviz.aiot.safety.alarm.dto;

public record ConfirmAlarmRequest(
        Long operatorUserId,
        String note
) {
}
