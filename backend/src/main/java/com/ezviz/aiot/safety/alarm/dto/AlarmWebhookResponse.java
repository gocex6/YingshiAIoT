package com.ezviz.aiot.safety.alarm.dto;

public record AlarmWebhookResponse(
        boolean accepted,
        String status,
        Long alarmId,
        String message
) {
}
