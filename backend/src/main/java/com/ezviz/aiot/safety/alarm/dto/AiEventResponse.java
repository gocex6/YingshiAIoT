package com.ezviz.aiot.safety.alarm.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AiEventResponse(
        Long id,
        String eventNo,
        String eventType,
        BigDecimal confidence,
        LocalDateTime eventTime,
        String normalizedStatus,
        String deviceName,
        String deviceSerial,
        String pointName,
        String areaName
) {
}
