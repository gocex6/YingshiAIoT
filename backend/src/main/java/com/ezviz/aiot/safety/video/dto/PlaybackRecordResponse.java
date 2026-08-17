package com.ezviz.aiot.safety.video.dto;

import java.time.LocalDateTime;

public record PlaybackRecordResponse(
        Long id,
        Long pointId,
        String pointName,
        String deviceName,
        String deviceSerial,
        String recordType,
        LocalDateTime startedAt,
        LocalDateTime endedAt,
        String playbackUrl
) {
}
