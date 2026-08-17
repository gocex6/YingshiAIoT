package com.ezviz.aiot.safety.video.dto;

public record CaptureRequest(
        String deviceSerial,
        int channelNo,
        int quality
) {
}
