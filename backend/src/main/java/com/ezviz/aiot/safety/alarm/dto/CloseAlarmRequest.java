package com.ezviz.aiot.safety.alarm.dto;

public record CloseAlarmRequest(
        Long operatorUserId,
        String result,
        String note
) {
}
