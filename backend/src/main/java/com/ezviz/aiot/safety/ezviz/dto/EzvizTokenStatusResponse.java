package com.ezviz.aiot.safety.ezviz.dto;

import java.time.LocalDateTime;

public record EzvizTokenStatusResponse(
        String status,
        LocalDateTime expireTime,
        LocalDateTime refreshedAt,
        String message
) {
}
