package com.ezviz.aiot.safety.video.dto;

public record VideoPointResponse(
        Long pointId,
        String pointName,
        Long deviceId,
        String deviceSerial,
        String deviceName,
        Integer channelNo,
        String areaName,
        String onlineStatus,
        String riskType
) {
}
