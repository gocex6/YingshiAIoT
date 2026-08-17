package com.ezviz.aiot.safety.device.dto;

public record EzvizDeviceItem(
        String deviceSerial,
        String deviceName,
        String deviceType,
        String model,
        String onlineStatus,
        Integer channelCount,
        String capabilityJson
) {
}
