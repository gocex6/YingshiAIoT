package com.ezviz.aiot.safety.video.dto;

public record PtzActionResponse(
        Long pointId,
        String command,
        String message
) {
}
