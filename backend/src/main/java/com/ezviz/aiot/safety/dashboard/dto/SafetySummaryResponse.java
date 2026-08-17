package com.ezviz.aiot.safety.dashboard.dto;

public record SafetySummaryResponse(
        long pendingCount,
        long processedCount,
        long overdueCount,
        long todayAlarmCount,
        double deviceOnlineRate,
        long onlineDeviceCount,
        long totalDeviceCount
) {
}
