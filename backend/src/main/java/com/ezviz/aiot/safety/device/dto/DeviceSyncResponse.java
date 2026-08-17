package com.ezviz.aiot.safety.device.dto;

public record DeviceSyncResponse(
        int created,
        int updated,
        int failed,
        int channelCreated,
        int channelUpdated,
        int channelFailed,
        String message
) {
}
