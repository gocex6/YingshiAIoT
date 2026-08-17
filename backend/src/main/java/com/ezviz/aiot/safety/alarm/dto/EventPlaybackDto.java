package com.ezviz.aiot.safety.alarm.dto;

public record EventPlaybackDto(
        String sourceType,
        String url,
        String startTime,
        String endTime,
        Boolean cached,
        String expiresAt
) {}