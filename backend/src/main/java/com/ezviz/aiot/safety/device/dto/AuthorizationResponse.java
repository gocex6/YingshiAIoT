package com.ezviz.aiot.safety.device.dto;

public record AuthorizationResponse(
        String deviceSerial,
        String mode,
        String status
) {}