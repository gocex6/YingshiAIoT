package com.ezviz.aiot.safety.dashboard.dto;

public record AlarmTrendResponse(
        String date,
        long alarmCount,
        long criticalCount,
        long processedCount
) {
}
