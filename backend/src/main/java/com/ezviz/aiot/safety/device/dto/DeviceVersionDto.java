package com.ezviz.aiot.safety.device.dto;

public record DeviceVersionDto(
        String deviceSerial,
        String currentVersion,
        String latestVersion
) {}