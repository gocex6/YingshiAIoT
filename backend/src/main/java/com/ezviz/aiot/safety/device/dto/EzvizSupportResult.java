package com.ezviz.aiot.safety.device.dto;

public record EzvizSupportResult(
        String model,
        String version,
        boolean supported
) {
}
