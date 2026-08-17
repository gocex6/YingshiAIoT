package com.ezviz.aiot.safety.device.service;

import com.ezviz.aiot.safety.device.dto.DeviceResponse;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;

public final class DeviceMapper {

    private DeviceMapper() {
    }

    public static DeviceResponse toResponse(DeviceEntity entity) {
        return new DeviceResponse(
                entity.getId(),
                entity.getProjectId(),
                entity.getAreaId(),
                entity.getGroupId(),
                entity.getDeviceSerial(),
                entity.getDeviceName(),
                entity.getDeviceType(),
                entity.getModel(),
                entity.getChannelCount(),
                entity.getOnlineStatus(),
                entity.getCapabilityJson(),
                entity.getLocation(),
                entity.getRemark(),
                entity.getLastOnlineAt(),
                entity.getLastOfflineAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
