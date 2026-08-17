package com.ezviz.aiot.safety.alarm.dto;

import java.util.List;

public record AlarmPageResponse(
        List<AlarmSummaryResponse> items,
        int page,
        int size,
        long total
) {
}
