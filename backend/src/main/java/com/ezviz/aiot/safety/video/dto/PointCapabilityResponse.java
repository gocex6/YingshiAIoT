package com.ezviz.aiot.safety.video.dto;

public record PointCapabilityResponse(
        Long pointId,
        String pointName,
        String deviceSerial,
        Integer channelNo,
        String onlineStatus,
        String channelStatus,
        String deviceType,
        boolean supportsSdkPlayback,
        boolean supportsPtz,
        boolean requiresAccessCode,
        String accessCodeStatus
) {
}
