package com.ezviz.aiot.safety.device.dto;

public record EzvizCameraItem(
        String deviceSerial,
        Integer channelNo,
        String channelName,
        String channelStatus,
        String externalChannelId
) {
}
