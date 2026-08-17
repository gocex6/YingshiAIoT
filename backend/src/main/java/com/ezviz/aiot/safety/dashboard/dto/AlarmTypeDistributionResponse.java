package com.ezviz.aiot.safety.dashboard.dto;

public record AlarmTypeDistributionResponse(
        String alarmType,
        String alarmTypeName,
        long count,
        double ratio
) {
}
