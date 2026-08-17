package com.ezviz.aiot.safety.device.dto;

public record DeviceSupportDto(
        String model,
        String version,
        boolean isSupport
) {}