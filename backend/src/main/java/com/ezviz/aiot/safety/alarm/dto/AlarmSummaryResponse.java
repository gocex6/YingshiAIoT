package com.ezviz.aiot.safety.alarm.dto;

import java.time.LocalDateTime;

public record AlarmSummaryResponse(
        Long id,
        String alarmNo,
        LocalDateTime occurredAt,
        Long deviceId,
        String deviceName,
        String deviceSerial,
        String location,
        String areaName,
        String alarmType,
        String alarmLevel,
        String alarmStatus
) {
}
