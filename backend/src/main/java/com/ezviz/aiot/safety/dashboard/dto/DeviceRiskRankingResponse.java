package com.ezviz.aiot.safety.dashboard.dto;

public record DeviceRiskRankingResponse(
        int rank,
        Long deviceId,
        String deviceName,
        String areaName,
        long alarmCount,
        long pendingCount,
        String highestLevel,
        String lastAlarmTime
) {
}
