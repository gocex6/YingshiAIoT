package com.ezviz.aiot.safety.video.dto;

import java.time.LocalDateTime;

public record AccessCodeSessionResponse(
        Long pointId,
        String accessCodeStatus,
        LocalDateTime expiresAt
) {
}
