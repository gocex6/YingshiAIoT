package com.ezviz.aiot.safety.device.dto;

import java.time.LocalDateTime;

public record DeviceResponse(
        Long id,
        Long projectId,
        Long areaId,
        Long groupId,
        String deviceSerial,
        String deviceName,
        String deviceType,
        String model,
        Integer channelCount,
        String onlineStatus,
        String capabilityJson,
        String location,
        String remark,
        LocalDateTime lastOnlineAt,
        LocalDateTime lastOfflineAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
