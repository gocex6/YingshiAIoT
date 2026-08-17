package com.ezviz.aiot.safety.common;

public record ApiErrorResponse(
        String code,
        String message,
        String traceId
) {
}
