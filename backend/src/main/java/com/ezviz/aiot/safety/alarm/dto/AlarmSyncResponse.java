package com.ezviz.aiot.safety.alarm.dto;

public record AlarmSyncResponse(
        int processed,
        int duplicates,
        int unmatched,
        int failed,
        String message
) {
}
