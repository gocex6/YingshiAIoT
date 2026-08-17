package com.ezviz.aiot.safety.alarm.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AlarmDetailResponse(
        Long id,
        String alarmNo,
        String alarmTitle,
        String alarmType,
        String alarmLevel,
        String alarmStatus,
        LocalDateTime occurredAt,
        Long deviceId,
        String deviceName,
        String deviceSerial,
        Long pointId,
        String pointName,
        String location,
        String areaName,
        BigDecimal confidence,
        String rawPayload,
        List<AlarmEvidenceResponse> evidences,
        List<DisposalLogResponse> disposalLogs
) {
}
